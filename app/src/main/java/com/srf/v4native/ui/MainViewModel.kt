package com.srf.v4native.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.srf.v4native.data.ApiClient
import com.srf.v4native.data.ApiResult
import com.srf.v4native.data.AppDatabase
import com.srf.v4native.data.AppSettings
import com.srf.v4native.data.PaketEntity
import com.srf.v4native.data.PrefsManager
import com.srf.v4native.data.ScanEntity
import com.srf.v4native.data.SosEntity
import com.srf.v4native.data.detectCourier
import com.srf.v4native.data.detectPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TembakMatchedItem(val resi: String, val kurir: String, val qty: String)
data class TembakFailedItem(val resi: String, val reason: String)
data class ManualReturFail(val resi: String, val reason: String)

sealed class AppPopup {
    data class NoData(val source: String) : AppPopup() // "SCAN_KIRIM" atau "SOS"
    data class BatalWarning(val resi: String, val kurir: String, val sku: String, val variasi: String, val toko: String) : AppPopup()
    data class MultiQtyWarning(val resi: String, val kurir: String, val qtyNum: Int, val sku: String, val variasi: String, val toko: String) : AppPopup()
    data class DoubleScanWarning(val resi: String, val kurir: String, val jenis: String, val prevTime: String) : AppPopup()
    data class BlockedMarketplace(val resi: String, val platform: String, val reason: String) : AppPopup()
    data class ReturCheck(
        val resi: String, val kurir: String, val platform: String,
        val statusLabel: String, val qtyNum: Int, val sku: String,
        val variasi: String, val toko: String, val tgl: String
    ) : AppPopup()
    data class TembakResult(val matched: List<TembakMatchedItem>, val failed: List<TembakFailedItem>) : AppPopup()
    data class SosEmpty(val message: String) : AppPopup()
    data class ManualReturResult(val okCount: Int, val failed: List<ManualReturFail>) : AppPopup()
    data class PushConfirm(val count: Int, val jenisFilter: String?, val label: String) : AppPopup()
    data class PushResult(val sentCount: Int, val jenisLabel: String, val isError: Boolean = false, val message: String = "") : AppPopup()
}

data class ScanFlashState(
    val title: String,
    val resi: String,
    val sub: String = "",
    val kind: String = "OK", // OK | WARN | ERROR | RETUR
    val seq: Long = System.currentTimeMillis()
)

data class BannerState(val message: String, val isError: Boolean = false)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.getInstance(app)
    private val paketDao = db.paketDao()
    private val scanDao = db.scanDao()
    private val sosDao = db.sosDao()
    private val prefs = PrefsManager(app)
    private val api = ApiClient()
    val feedback = FeedbackHelper(app)

    val paketList: StateFlow<List<PaketEntity>> = paketDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scanList: StateFlow<List<ScanEntity>> = scanDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sosList: StateFlow<List<SosEntity>> = sosDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _settings = MutableStateFlow(prefs.load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _isOnline = MutableStateFlow(checkOnline(app))
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private var autoPushJob: Job? = null
    private var periodicSyncJob: Job? = null
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _banner = MutableStateFlow<BannerState?>(null)
    val banner: StateFlow<BannerState?> = _banner.asStateFlow()

    private val _activePopup = MutableStateFlow<AppPopup?>(null)
    val activePopup: StateFlow<AppPopup?> = _activePopup.asStateFlow()

    private val _lastCourier = MutableStateFlow("")
    val lastCourier: StateFlow<String> = _lastCourier.asStateFlow()

    private val _scanFlash = MutableStateFlow<ScanFlashState?>(null)
    val scanFlash: StateFlow<ScanFlashState?> = _scanFlash.asStateFlow()

    fun clearScanFlash() { _scanFlash.value = null }

    private var lastScanResi = ""
    private var lastScanAt = 0L

    private val connMgr = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val netCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value = true
            val cur = _settings.value
            if (cur.autoSyncEnabled && cur.autoPushOnOnline && cur.appUrl.contains("/exec")) {
                viewModelScope.launch {
                    if (scanDao.getAllPending().isNotEmpty()) pushPending()
                }
            }
        }
        override fun onLost(network: Network) { _isOnline.value = checkOnline(getApplication()) }
    }

    init {
        runCatching {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connMgr.registerNetworkCallback(req, netCallback)
        }
        // Auto-pull saat buka app jika online dan URL /exec sudah diatur
        val cur = _settings.value
        if (_isOnline.value && cur.autoSyncEnabled && cur.autoPullOnOpen && cur.appUrl.contains("/exec")) {
            pullData(silent = true)
        }
        restartPeriodicSync()
    }

    private fun restartPeriodicSync() {
        periodicSyncJob?.cancel()
        val s = _settings.value
        if (!s.autoSyncEnabled) return
        val intervalMs = s.syncIntervalMinutes.coerceIn(1, 60) * 60_000L
        periodicSyncJob = viewModelScope.launch {
            while (true) {
                delay(intervalMs)
                val cur = _settings.value
                if (cur.autoSyncEnabled && _isOnline.value && cur.appUrl.contains("/exec") && !_isSyncing.value) {
                    pullData(silent = true, mode = "kirim")
                }
            }
        }
    }

    fun dismissBanner() { _banner.value = null }
    private var pendingMultiQtyScan: ScanEntity? = null

    fun dismissPopup() {
        if (_activePopup.value is AppPopup.MultiQtyWarning) {
            deferPendingMultiQty()
        } else {
            _activePopup.value = null
        }
    }

    fun confirmPendingMultiQty() {
        val pending = pendingMultiQtyScan
        pendingMultiQtyScan = null
        _activePopup.value = null
        if (pending == null) return
        viewModelScope.launch {
            scanDao.insert(pending)
            _lastCourier.value = pending.kurir
            _scanFlash.value = ScanFlashState("✓ ${pending.kurir}", pending.resi, "TERKONFIRMASI · ISI ${pending.qty}", "OK")
            _banner.value = BannerState("Scan ${pending.jenis} OK [${pending.kurir} · ISI ${pending.qty}]: ${pending.resi}")
            scheduleAutoPushIfEnabled(pending.jenis)
        }
    }

    fun deferPendingMultiQty() {
        val resi = pendingMultiQtyScan?.resi ?: (_activePopup.value as? AppPopup.MultiQtyWarning)?.resi.orEmpty()
        pendingMultiQtyScan = null
        _activePopup.value = null
        if (resi.isNotBlank()) {
            _scanFlash.value = ScanFlashState("DITUNDA", resi, "BELUM MASUK SHEET", "WARN")
            _banner.value = BannerState("DITUNDA (cek jumlah barang): $resi — belum masuk sheet.")
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val prev = _settings.value
        val next = transform(prev)
        _settings.value = next
        prefs.save(next)
        if (prev.autoSyncEnabled != next.autoSyncEnabled || prev.syncIntervalMinutes != next.syncIntervalMinutes) {
            restartPeriodicSync()
        }
    }

    fun saveSyncConfig(deviceName: String, appUrl: String, apiKey: String) {
        val prevUrl = _settings.value.appUrl.trim()
        val cleanDev = deviceName.trim().ifEmpty { "HP-PACKING" }
        val cleanUrl = appUrl.trim()
        val cleanKey = apiKey.trim()
        updateSettings { it.copy(deviceName = cleanDev, appUrl = cleanUrl, apiKey = cleanKey) }
        _banner.value = BannerState("Tersimpan: HP \"$cleanDev\"")
        if (cleanUrl.contains("/exec") && _isOnline.value && (cleanUrl != prevUrl || paketList.value.isEmpty())) {
            pullData()
        }
    }

    fun clearPaketCache() {
        viewModelScope.launch {
            paketDao.clearAll()
            updateSettings { it.copy(lastUpdated = "-") }
            _banner.value = BannerState("Cache paket lokal dikosongkan (antrean scan aman).")
        }
    }

    fun resetAllLocalData() {
        viewModelScope.launch {
            paketDao.clearAll()
            scanDao.clearAll()
            sosDao.clearAll()
            updateSettings { it.copy(lastUpdated = "-") }
            _banner.value = BannerState("Semua data lokal telah direset.")
        }
    }

    fun deleteScan(id: Long) {
        viewModelScope.launch { scanDao.deleteById(id) }
    }

    fun deleteSos(resi: String) {
        viewModelScope.launch { sosDao.deleteByResi(resi) }
    }

    fun clearSosAll() {
        viewModelScope.launch {
            sosDao.clearAll()
            _banner.value = BannerState("Daftar SOS lokal dikosongkan.")
        }
    }

    fun pullData(silent: Boolean = false, mode: String? = null) {
        if (_isSyncing.value) return
        val s = _settings.value
        if (!s.appUrl.contains("/exec")) {
            if (!silent) _banner.value = BannerState("Atur URL /exec dulu lewat ikon ⚙", true)
            return
        }
        if (!_isOnline.value) {
            if (!silent) _banner.value = BannerState("Sedang offline. Gunakan Mode DARURAT (SOS).", true)
            return
        }
        viewModelScope.launch {
            _isSyncing.value = true
            val isFull = mode.isNullOrBlank()
            val res = api.pullPaketData(
                appUrl = s.appUrl,
                apiKey = s.apiKey,
                hari = 0,
                semua = isFull,
                mode = mode
            )
            when (res) {
                is ApiResult.Success -> {
                    if (res.data.isEmpty()) {
                        if (!silent) {
                            _banner.value = BannerState("Server mengirim 0 data — data lokal dipertahankan.", true)
                        }
                        _isSyncing.value = false
                        return@launch
                    }
                    when (mode) {
                        "kirim" -> paketDao.syncKirimSlice(res.data)
                        "retur" -> paketDao.syncReturSlice(res.data)
                        else -> paketDao.replaceAll(res.data)
                    }
                    val hhmm = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    updateSettings { it.copy(lastUpdated = hhmm) }
                    val label = when (mode) {
                        "kirim" -> " (Kirim)"
                        "retur" -> " (Retur)"
                        else -> ""
                    }
                    if (!silent) {
                        _banner.value = BannerState("Tarik$label berhasil: ${res.data.size} resi.")
                    }
                }
                is ApiResult.Error -> {
                    if (!silent) _banner.value = BannerState(res.message, true)
                }
            }
            _isSyncing.value = false
        }
    }

    private fun scheduleAutoPushIfEnabled(jenis: String) {
        val s = _settings.value
        val enabled = when (jenis) {
            "KELUAR" -> s.autoPushKirim
            "RETUR" -> s.autoPushRetur
            else -> false
        }
        if (!enabled || !_isOnline.value || !s.appUrl.contains("/exec")) return
        autoPushJob?.cancel()
        autoPushJob = viewModelScope.launch {
            delay(2000L)
            pushPending(jenisFilter = jenis, silent = true)
        }
    }

    fun requestPushPending(jenisFilter: String? = null) {
        if (_isSyncing.value) return
        val s = _settings.value
        if (!s.appUrl.contains("/exec")) {
            _banner.value = BannerState("Atur URL /exec dulu lewat ikon ⚙", true)
            return
        }
        if (!_isOnline.value) {
            _banner.value = BannerState("Offline — antrean tetap aman di lokal.", true)
            return
        }
        viewModelScope.launch {
            val pending = if (jenisFilter == null) scanDao.getAllPending() else scanDao.getPendingByJenis(jenisFilter)
            if (pending.isEmpty()) {
                feedback.playDuplicate(s)
                _banner.value = BannerState("Tidak ada antrean untuk dikirim.", true)
                return@launch
            }
            val label = when (jenisFilter) {
                "KELUAR" -> "KELUAR"
                "RETUR" -> "RETUR"
                else -> "SEMUA ANTREAN"
            }
            _activePopup.value = AppPopup.PushConfirm(pending.size, jenisFilter, label)
        }
    }

    fun pushPending(jenisFilter: String? = null, silent: Boolean = false) {
        if (_isSyncing.value) return
        val s = _settings.value
        if (!s.appUrl.contains("/exec")) {
            _banner.value = BannerState("Atur URL /exec dulu lewat ikon ⚙", true)
            return
        }
        if (!_isOnline.value) {
            _banner.value = BannerState("Offline — antrean tetap aman di lokal.", true)
            return
        }
        viewModelScope.launch {
            val pending = if (jenisFilter == null) scanDao.getAllPending() else scanDao.getPendingByJenis(jenisFilter)
            if (pending.isEmpty()) {
                _banner.value = BannerState("Tidak ada antrean untuk dikirim.")
                return@launch
            }
            _isSyncing.value = true
            val batch = pending.take(200)
            when (val res = api.pushScans(s.appUrl, s.apiKey, s.deviceName, batch)) {
                is ApiResult.Success -> {
                    val ids = batch.map { it.id }
                    scanDao.markSynced(ids)
                    val returnedResis = batch.filter { it.jenis == "RETUR" }.map { it.resi.uppercase() }
                    if (returnedResis.isNotEmpty()) paketDao.markReturned(returnedResis)
                    val keluarResis = batch.filter { it.jenis == "KELUAR" }.map { it.resi.uppercase() }
                    if (keluarResis.isNotEmpty()) paketDao.markKeluar(keluarResis)
                    val jLabel = when (jenisFilter) {
                        "KELUAR" -> "KELUAR"
                        "RETUR" -> "RETUR"
                        else -> "SEMUA"
                    }
                    if (!silent) {
                        feedback.playPushSuccess(s, batch.size)
                        if (s.vibrateEnabled) feedback.vibrate(true, s.vibrateIntensity)
                        _activePopup.value = AppPopup.PushResult(batch.size, jLabel, isError = false, message = "${batch.size} resi berhasil dikirim ke Google Sheet.")
                    }
                    _banner.value = BannerState("Terkirim ${batch.size} resi ke Sheet!")
                }
                is ApiResult.Error -> {
                    scanDao.markError(batch.map { it.id }, res.message)
                    feedback.playDuplicate(s)
                    if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                    _banner.value = BannerState(res.message, true)
                    _activePopup.value = AppPopup.PushResult(0, jenisFilter ?: "SEMUA", isError = true, message = res.message)
                }
            }
            _isSyncing.value = false
        }
    }

    private fun checkMarketplace(platform: String, jenis: String, s: AppSettings): String? {
        val mustCheck = jenis == "KELUAR" || (jenis == "RETUR" && s.filterApplyRetur)
        if (!mustCheck) return null
        return when {
            platform == "Shopee" && !s.allowShopee -> "DITOLAK: Filter Shopee sedang mati"
            platform == "TikTok" && !s.allowTikTok -> "DITOLAK: Filter TikTok sedang mati"
            platform == "Lazada" && !s.allowLazada -> "DITOLAK: Filter Lazada sedang mati"
            platform.isBlank() && s.filterBlockUnknown -> "DITOLAK: Marketplace tidak dikenal"
            else -> null
        }
    }

    fun handleScan(rawResi: String, jenis: String, fromCamera: Boolean = false) {
        val resi = rawResi.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        val now = System.currentTimeMillis()
        if (fromCamera && resi == lastScanResi && now - lastScanAt < 3500L) return
        lastScanResi = resi
        lastScanAt = now

        val s = _settings.value
        if (jenis == "KELUAR" && paketList.value.isEmpty()) {
            feedback.playDuplicate(s)
            if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
            _banner.value = BannerState("DITOLAK: Belum ada data! Klik TARIK dulu.", true)
            _activePopup.value = AppPopup.NoData("SCAN_KIRIM")
            return
        }
        if (resi.length < 5) {
            feedback.playDuplicate(s)
            if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
            _banner.value = BannerState("Resi tidak valid (terlalu pendek).", true)
            return
        }

        viewModelScope.launch {
            val existing = scanDao.findByResiAndJenis(resi, jenis)
            if (existing != null) {
                val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(existing.waktu))
                feedback.playDoubleScanWarning(s)
                if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                _banner.value = BannerState("DOUBLE SCAN: $resi sudah discan ($jenis) pukul $timeStr", true)
                _scanFlash.value = ScanFlashState("DOUBLE SCAN!", resi, "Sudah masuk pukul $timeStr", "ERROR")
                _activePopup.value = AppPopup.DoubleScanWarning(resi, existing.kurir.ifBlank { detectCourier("", resi) }, jenis, timeStr)
                return@launch
            }

            val matches = paketDao.findAllByResi(resi)
            val cached = if (jenis == "KELUAR") {
                val cBatal = matches.firstOrNull { it.status == "Batal" }
                val cRetur = matches.firstOrNull { it.status == "Retur" || it.status == "Gagal Kirim" }
                val cDicetak = matches.firstOrNull { it.status == "Dicetak" }
                if (cBatal != null) {
                    val kurirB = detectCourier(cBatal.kurir, resi)
                    updateSettings { it.copy(seenBatalResis = it.seenBatalResis + resi.trim().uppercase()) }
                    feedback.playBatalWarning(s)
                    if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                    _banner.value = BannerState("PAKET DIBATALKAN: $resi. TARIK PAKETNYA!", true)
                    _scanFlash.value = ScanFlashState("PAKET BATAL!", resi, "TARIK PAKETNYA", "ERROR")
                    _activePopup.value = AppPopup.BatalWarning(resi, kurirB, cBatal.sku, cBatal.variasi, cBatal.toko)
                    return@launch
                }
                if (cRetur != null && cDicetak == null) {
                    feedback.playDuplicate(s)
                    if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                    _scanFlash.value = ScanFlashState("BUKAN DICETAK!", resi, "Status: ${cRetur.status}", "ERROR")
                    _banner.value = BannerState("DITOLAK: $resi berstatus ${cRetur.status} (khusus menu Scan Retur).", true)
                    return@launch
                }
                if (cDicetak == null) {
                    val other = matches.firstOrNull()
                    if (other != null) {
                        feedback.playDuplicate(s)
                        _scanFlash.value = ScanFlashState("BUKAN DICETAK!", resi, "Status: ${other.status}", "ERROR")
                        _banner.value = BannerState("DITOLAK: $resi tidak ada di Dicetak (status: ${other.status}).", true)
                    } else {
                        feedback.playUnknownWarning(s)
                        _scanFlash.value = ScanFlashState("TIDAK DIKENAL!", resi, "Tidak ada di Dicetak", "ERROR")
                        _banner.value = BannerState("DITOLAK: Resi $resi tidak ada di data Dicetak!", true)
                    }
                    if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                    return@launch
                }
                cDicetak
            } else {
                val cRet = matches.firstOrNull { it.status == "Retur" }
                    ?: matches.firstOrNull { it.status == "Gagal Kirim" }
                    ?: matches.firstOrNull { it.status == "Batal" }
                if (cRet == null) {
                    val other = matches.firstOrNull()
                    if (other != null) {
                        feedback.playDuplicate(s)
                        _scanFlash.value = ScanFlashState("BUKAN RETUR!", resi, "Status: ${other.status}", "ERROR")
                        _banner.value = BannerState("DITOLAK: $resi berstatus ${other.status} (bukan Retur/Gagal/Batal).", true)
                    } else {
                        feedback.playUnknownWarning(s)
                        _scanFlash.value = ScanFlashState("TIDAK DIKENAL!", resi, "Tidak ada di data retur", "ERROR")
                        _banner.value = BannerState("DITOLAK: Resi $resi tidak ada di data Retur!", true)
                    }
                    if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                    return@launch
                }
                val retFisik = cRet.konfirmasiFisik.trim().uppercase()
                if (retFisik == "SUDAH KEMBALI") {
                    feedback.playDuplicate(s)
                    if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                    _scanFlash.value = ScanFlashState("SUDAH KEMBALI!", resi, "Konfirmasi fisik selesai", "ERROR")
                    _banner.value = BannerState("DITOLAK: $resi sudah berstatus SUDAH KEMBALI.", true)
                    return@launch
                }
                val batalTidakDikirim = retFisik.isEmpty() || retFisik in setOf("-", "—", "–", "−", "TIDAK DIKIRIM", "BELUM DIKIRIM")
                if (cRet.status == "Batal" && batalTidakDikirim) {
                    feedback.playDuplicate(s)
                    if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                    _scanFlash.value = ScanFlashState("TIDAK DIKIRIM!", resi, "Batal (-) bukan retur", "ERROR")
                    _banner.value = BannerState("DITOLAK: $resi adalah Batal TIDAK DIKIRIM (bukan BELUM KEMBALI).", true)
                    return@launch
                }
                cRet
            }

            val kurir = detectCourier(cached.kurir, resi)
            val platform = detectPlatform(cached.platform, cached.toko, resi)

            val mpErr = checkMarketplace(platform, jenis, s)
            if (mpErr != null) {
                feedback.playDuplicate(s)
                if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                _banner.value = BannerState("$mpErr ($resi)", true)
                _activePopup.value = AppPopup.BlockedMarketplace(resi, platform, mpErr)
                return@launch
            }

            val qtyNum = cached?.qty?.toIntOrNull()?.coerceAtLeast(1) ?: 1
            val scanEntity = ScanEntity(
                resi = resi,
                jenis = jenis,
                waktu = now,
                synced = false,
                sku = cached?.sku.orEmpty(),
                variasi = cached?.variasi.orEmpty(),
                qty = qtyNum.toString(),
                toko = cached?.toko.orEmpty(),
                platform = platform,
                kurir = kurir
            )

            // Tahan dulu kalau paket KELUAR isi > 1 agar tidak langsung masuk sheet sebelum dicek
            if (jenis == "KELUAR" && qtyNum > 1 && s.multiQtyAlertEnabled) {
                pendingMultiQtyScan = scanEntity
                _scanFlash.value = ScanFlashState("ISI $qtyNum · $kurir", resi, "TUNGGU KONFIRMASI", "WARN")
                feedback.playMultiQtyWarning(s, kurir, qtyNum)
                if (s.vibrateEnabled) feedback.vibrate(true, s.vibrateIntensity)
                _activePopup.value = AppPopup.MultiQtyWarning(
                    resi, kurir, qtyNum, cached?.sku.orEmpty(), cached?.variasi.orEmpty(), cached?.toko.orEmpty()
                )
                _banner.value = BannerState("TAHAN [$kurir · ISI $qtyNum]: $resi — pilih Lanjut atau Tunda dulu.")
                return@launch
            }

            scanDao.insert(scanEntity)
            if (jenis == "RETUR" && cached != null) {
                paketDao.markReturned(listOf(resi))
            }
            _lastCourier.value = kurir

            if (jenis == "RETUR") {
                _scanFlash.value = ScanFlashState("RETUR ✓ $kurir", resi, "${cached?.status ?: "Retur"} · ISI $qtyNum", "RETUR")
                feedback.playReturWarning(s, cached?.status ?: "Retur", kurir, qtyNum, cached?.sku.orEmpty(), cached?.tanggal.orEmpty())
                if (s.vibrateEnabled) feedback.vibrate(true, s.vibrateIntensity)
                _activePopup.value = AppPopup.ReturCheck(
                    resi, kurir, platform, cached?.status ?: "Retur", qtyNum,
                    cached?.sku.orEmpty(), cached?.variasi.orEmpty(), cached?.toko.orEmpty(), cached?.tanggal.orEmpty()
                )
            } else {
                _scanFlash.value = ScanFlashState("✓ $kurir", resi, "TERDETEKSI · ISI $qtyNum", "OK")
                feedback.playOk(s, kurir)
                if (s.vibrateEnabled) feedback.vibrate(true, s.vibrateIntensity)
            }

            _banner.value = BannerState("Scan $jenis OK [$kurir · ISI $qtyNum]: $resi")
            scheduleAutoPushIfEnabled(jenis)
        }
    }

    // Scan Retur Manual: TANPA TTS!
    fun handleManualRetur(rawText: String) {
        val lines = rawText.split(Regex("[\\r\\n,;]+"))
            .map { it.trim().uppercase().replace(Regex("[^A-Z0-9]"), "") }
            .filter { it.isNotBlank() }
            .distinct()
        if (lines.isEmpty()) {
            _banner.value = BannerState("Tempel minimal 1 resi.", true)
            return
        }
        viewModelScope.launch {
            var okCount = 0
            val failed = mutableListOf<ManualReturFail>()
            val marked = mutableListOf<String>()
            val now = System.currentTimeMillis()
            for (resi in lines) {
                if (resi.length < 5) {
                    failed.add(ManualReturFail(resi, "Terlalu pendek"))
                    continue
                }
                if (scanDao.findByResiAndJenis(resi, "RETUR") != null) {
                    failed.add(ManualReturFail(resi, "Sudah pernah discan"))
                    continue
                }
                val matches = paketDao.findAllByResi(resi)
                val cached = matches.firstOrNull { it.status == "Retur" }
                    ?: matches.firstOrNull { it.status == "Gagal Kirim" }
                    ?: matches.firstOrNull { it.status == "Batal" }
                if (cached == null) {
                    failed.add(ManualReturFail(resi, "Data retur tidak ditemukan"))
                    continue
                }
                val fisik = cached.konfirmasiFisik.trim().uppercase()
                if (fisik == "SUDAH KEMBALI" || (cached.status == "Batal" && (fisik == "-" || fisik == "—"))) {
                    failed.add(ManualReturFail(resi, "Sudah kembali / tidak dikirim"))
                    continue
                }
                scanDao.insert(
                    ScanEntity(
                        resi = resi,
                        jenis = "RETUR",
                        waktu = now,
                        synced = false,
                        sku = cached.sku,
                        variasi = cached.variasi,
                        qty = cached.qty,
                        toko = cached.toko,
                        platform = cached.platform,
                        kurir = cached.kurir
                    )
                )
                marked.add(resi)
                okCount++
            }
            if (marked.isNotEmpty()) paketDao.markReturned(marked)
            _activePopup.value = AppPopup.ManualReturResult(okCount, failed)
        }
    }

    // SOS Tahap 1: Scan fisik murni tanpa butuh data awal!
    fun addSosResi(rawResi: String, fromCamera: Boolean = false) {
        val resi = rawResi.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        val now = System.currentTimeMillis()
        if (fromCamera && resi == lastScanResi && now - lastScanAt < 3000L) return
        lastScanResi = resi
        lastScanAt = now

        val s = _settings.value
        if (resi.length < 5) {
            feedback.playDuplicate(s)
            if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
            _banner.value = BannerState("Resi darurat tidak valid.", true)
            return
        }
        viewModelScope.launch {
            val existing = sosDao.findByResi(resi)
            if (existing != null) {
                val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(existing.waktu))
                feedback.playDoubleScanWarning(s)
                if (s.vibrateEnabled) feedback.vibrate(false, s.vibrateIntensity)
                _banner.value = BannerState("DOUBLE SCAN SOS: $resi sudah ada di daftar darurat.", true)
                _activePopup.value = AppPopup.DoubleScanWarning(resi, existing.kurir, "SOS LOKAL", timeStr)
                return@launch
            }
            val kurir = detectCourier("", resi)
            val platform = detectPlatform("", "", resi)
            sosDao.upsert(
                SosEntity(
                    resi = resi,
                    kurir = kurir,
                    platform = platform,
                    checked = false,
                    isRed = false,
                    reason = "Menunggu Tarik & Tembak",
                    waktu = now
                )
            )
            _lastCourier.value = kurir
            feedback.playOk(s, kurir)
            if (s.vibrateEnabled) feedback.vibrate(true, s.vibrateIntensity)
            _scanFlash.value = ScanFlashState("✓ SOS · $kurir", resi, "Masuk daftar darurat", "OK")
            _banner.value = BannerState("SOS Lokal (Tahap 1): $resi masuk tab SOS.")
        }
    }

    // SOS Tahap 2: TEMBAK ke data Dicetak lokal -> TTS netral "sukses X, gagal Y"
    fun tembakSosKeDicetak() {
        val s = _settings.value
        viewModelScope.launch {
            val items = sosDao.getAll()
            if (items.isEmpty()) {
                feedback.playDuplicate(s)
                _activePopup.value = AppPopup.SosEmpty("Scan resi fisik dulu di Mode Darurat sebelum klik TEMBAK.")
                return@launch
            }
            if (paketList.value.isEmpty()) {
                feedback.playDuplicate(s)
                _banner.value = BannerState("Belum ada data! Klik TARIK dulu, lalu TEMBAK.", true)
                _activePopup.value = AppPopup.NoData("SOS")
                return@launch
            }

            val matched = mutableListOf<TembakMatchedItem>()
            val remainingEntities = mutableListOf<SosEntity>()
            val failedItems = mutableListOf<TembakFailedItem>()
            val now = System.currentTimeMillis()

            for (item in items) {
                val matches = paketDao.findAllByResi(item.resi)
                val cachedBatal = matches.firstOrNull { it.status == "Batal" }
                val cachedDicetak = matches.firstOrNull { it.status == "Dicetak" }
                val alreadyOut = scanDao.findByResiAndJenis(item.resi, "KELUAR") != null

                if (cachedDicetak != null && cachedBatal == null && !alreadyOut) {
                    val kurir = detectCourier(cachedDicetak.kurir, item.resi)
                    val platform = detectPlatform(cachedDicetak.platform, cachedDicetak.toko, item.resi)
                    scanDao.insert(
                        ScanEntity(
                            resi = item.resi,
                            jenis = "KELUAR",
                            waktu = now,
                            synced = false,
                            sku = cachedDicetak.sku,
                            variasi = cachedDicetak.variasi,
                            qty = cachedDicetak.qty,
                            toko = cachedDicetak.toko,
                            platform = platform,
                            kurir = kurir
                        )
                    )
                    matched.add(TembakMatchedItem(item.resi, kurir, cachedDicetak.qty.ifBlank { "1" }))
                } else {
                    val reason = when {
                        alreadyOut -> "Sudah ada di Antrean Keluar"
                        cachedBatal != null -> "BATAL!"
                        matches.isEmpty() -> "Tidak ada di Dicetak lokal"
                        else -> "Status: ${matches.first().status}"
                    }
                    remainingEntities.add(item.copy(checked = true, isRed = true, reason = reason))
                    failedItems.add(TembakFailedItem(item.resi, reason))
                }
            }

            sosDao.replaceAll(remainingEntities)
            feedback.playTembakResult(s, matched.size, failedItems.size)
            _banner.value = BannerState("TEMBAK selesai: ${matched.size} sukses · ${failedItems.size} gagal.", matched.isEmpty() && failedItems.isNotEmpty())
            _activePopup.value = AppPopup.TembakResult(matched, failedItems)
        }
    }

    private fun checkOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(net) ?: return false
        return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onCleared() {
        runCatching { connMgr.unregisterNetworkCallback(netCallback) }
        feedback.release()
        super.onCleared()
    }
}
