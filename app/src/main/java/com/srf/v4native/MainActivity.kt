package com.srf.v4native

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.srf.v4native.data.AppSettings
import com.srf.v4native.data.DEFAULT_COURIER_SPOKEN
import com.srf.v4native.data.PaketEntity
import com.srf.v4native.data.SUPPORTED_COURIERS
import com.srf.v4native.data.ScanEntity
import com.srf.v4native.data.SosEntity
import com.srf.v4native.ui.AppPopup
import com.srf.v4native.ui.BannerState
import com.srf.v4native.ui.MechaLaserOverlay
import com.srf.v4native.ui.MechaPalette
import com.srf.v4native.ui.MechaBackdrop
import com.srf.v4native.ui.MechaBevelPanel
import com.srf.v4native.ui.MechaGateIntroOverlay
import com.srf.v4native.ui.MechaHudDivider
import com.srf.v4native.ui.MechaRobotAvatar
import com.srf.v4native.ui.MechaScanCompanion
import com.srf.v4native.ui.chamferedShape
import com.srf.v4native.ui.BarcodeCameraView
import com.srf.v4native.ui.MainViewModel
import com.srf.v4native.ui.ScanFlashState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MainScreen { HOME, LAPORAN, PAKET, SCAN_KIRIM, SCAN_RETUR, SOS, SETTING }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: MainViewModel = viewModel()
            val settings by vm.settings.collectAsState()
            val isDark = when (settings.themeMode) {
                "Light" -> false
                "Dark" -> true
                else -> isSystemInDarkTheme()
            }
            val accentPrimary = if (settings.accentColor == "Hijau") Color(0xFF16A34A) else Color(0xFF2563EB)
            val accentDark = if (settings.accentColor == "Hijau") Color(0xFF22C55E) else Color(0xFF3B82F6)
            val uiScale = (settings.uiScalePercent.coerceIn(65, 125)) / 100f
            val baseDensity = LocalDensity.current
            val colorScheme = if (isDark) {
                darkColorScheme(
                    primary = MechaPalette.Green,
                    secondary = MechaPalette.Cyan,
                    background = MechaPalette.Bg,
                    surface = MechaPalette.Surface,
                    onPrimary = Color(0xFF050B14),
                    onBackground = MechaPalette.TextMain,
                    onSurface = MechaPalette.TextMain
                )
            } else {
                lightColorScheme(
                    primary = accentPrimary,
                    secondary = Color(0xFF16A34A),
                    background = Color(0xFFF4F7FB),
                    surface = Color(0xFFFFFFFF),
                    onPrimary = Color.White,
                    onBackground = Color(0xFF0F172A),
                    onSurface = Color(0xFF0F172A)
                )
            }
            val scaledDensity = Density(baseDensity.density * uiScale, fontScale = uiScale)
            CompositionLocalProvider(
                LocalDensity provides scaledDensity,
                LocalAppScaledDensity provides scaledDensity
            ) {
                MaterialTheme(colorScheme = colorScheme) {
                    SrfApp(vm = vm, isDark = isDark)
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(ms))

private fun getAppVersionInfo(context: Context): Pair<String, Long> = try {
    val pkg = context.packageManager.getPackageInfo(context.packageName, 0)
    val verName = pkg.versionName ?: "4.9-SE-r11"
    val verCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
        pkg.longVersionCode
    } else {
        @Suppress("DEPRECATION")
        pkg.versionCode.toLong()
    }
    verName to verCode
} catch (_: Exception) {
    "4.9-SE-r11" to 74L
}

private fun isBatalInDateFilter(p: PaketEntity, filter: String): Boolean {
    if (filter == "SEMUA") return true
    val ms = parseHomeDateMillis(p.tanggal) ?: p.updatedAt
    val calNow = java.util.Calendar.getInstance()
    val calItem = java.util.Calendar.getInstance().apply { timeInMillis = ms }
    val sameDay = calNow.get(java.util.Calendar.YEAR) == calItem.get(java.util.Calendar.YEAR) &&
        calNow.get(java.util.Calendar.DAY_OF_YEAR) == calItem.get(java.util.Calendar.DAY_OF_YEAR)
    return when (filter) {
        "HARI_INI" -> sameDay
        "KEMARIN" -> {
            val yest = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -1) }
            yest.get(java.util.Calendar.YEAR) == calItem.get(java.util.Calendar.YEAR) &&
                yest.get(java.util.Calendar.DAY_OF_YEAR) == calItem.get(java.util.Calendar.DAY_OF_YEAR)
        }
        "7_HARI" -> {
            val weekAgo = System.currentTimeMillis() - (7L * 24L * 60L * 60L * 1000L)
            ms >= weekAgo
        }
        else -> true
    }
}

private fun isBatalHariIniUnseen(p: PaketEntity, seen: Set<String>): Boolean =
    isBatalInDateFilter(p, "HARI_INI") && p.resi.trim().uppercase() !in seen

private fun matchMiniMp(platform: String, filter: String): Boolean {
    if (filter == "ALL") return true
    val p = platform.lowercase()
    return when (filter) {
        "SP" -> p.contains("shopee") || p == "sp"
        "TT" -> p.contains("tiktok") || p == "tt"
        "LZ" -> p.contains("lazada") || p == "lz"
        else -> true
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun formatCopySku(p: PaketEntity): String {
    fun splitParts(raw: String): List<String> =
        raw.split(Regex("[,|;\n]+"))
            .map { it.trim() }
            .filter { it.isNotBlank() && it != "-" }

    val skus = splitParts(p.sku)
    val varRaw = p.variasi.trim()
    val varSplit = if (varRaw.contains(" / ")) varRaw.split(" / ", limit = 2) else null
    val warnaList = if (varSplit != null) splitParts(varSplit[0]) else emptyList()
    val sizeList = if (varSplit != null) splitParts(varSplit[1]) else emptyList()
    val fallbackVars = if (varSplit == null && varRaw.isNotBlank() && varRaw != "-") {
        splitParts(varRaw).map { it.replace(",", " ").trim() }
    } else emptyList()

    val itemCount = maxOf(skus.size, warnaList.size, sizeList.size, fallbackVars.size)
    if (itemCount == 0) return ""

    val entries = (0 until itemCount).map { i ->
        val sku = when {
            skus.size == 1 -> skus[0]
            i < skus.size -> skus[i]
            else -> ""
        }
        val varText = if (varSplit != null) {
            listOfNotNull(warnaList.getOrNull(i), sizeList.getOrNull(i))
                .filter { it.isNotBlank() && it != "-" }
                .joinToString(" ")
        } else {
            fallbackVars.getOrNull(i).orEmpty()
        }
        sku to varText
    }.filter { it.first.isNotBlank() || it.second.isNotBlank() }

    if (entries.isEmpty()) return ""

    val distinctSkus = entries.map { it.first.lowercase() }.filter { it.isNotBlank() }.distinct()
    return if (distinctSkus.size <= 1) {
        val baseSku = entries.firstOrNull { it.first.isNotBlank() }?.first.orEmpty()
        val vars = entries.map { it.second }.filter { it.isNotBlank() }
        when {
            baseSku.isNotBlank() && vars.isNotEmpty() -> "$baseSku - ${vars.joinToString(" | ")}"
            baseSku.isNotBlank() -> baseSku
            else -> vars.joinToString(" | ")
        }
    } else {
        entries.joinToString(" | ") { (sku, varText) ->
            listOf(sku, varText).filter { it.isNotBlank() }.joinToString(" ")
        }
    }
}

private fun getFileDisplayName(context: Context, uri: Uri): String {
    runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return c.getString(idx) ?: "audio"
            }
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/') ?: "audio"
}

private fun formatDisplayDate(raw: String): String {
    val t = raw.trim()
    if (t.isBlank()) return ""
    if (t.contains("T") && (t.endsWith("Z") || t.contains("+"))) {
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (pat in patterns) {
            val parsed = runCatching {
                val sdf = SimpleDateFormat(pat, Locale.US)
                if (pat.endsWith("'Z'")) sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
                sdf.parse(t)
            }.getOrNull()
            if (parsed != null) {
                val out = SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("id", "ID"))
                out.timeZone = java.util.TimeZone.getTimeZone("Asia/Jakarta")
                return out.format(parsed)
            }
        }
    }
    return t
}

@Composable
private fun AutoTogglePill(label: String, enabled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        color = if (enabled) Color(0xFF052E16) else Color(0xFF0F172A),
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, if (enabled) Color(0xFF22C55E) else Color(0xFF1E293B)),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color(0xFFE2E8F0), fontSize = 9.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.width(5.dp))
            Surface(
                color = if (enabled) Color(0xFF16A34A) else Color(0xFF334155),
                shape = RoundedCornerShape(99.dp)
            ) {
                Text(
                    text = if (enabled) "ON" else "OFF",
                    color = Color.White,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

private fun isAlreadyReturned(p: PaketEntity, returnedResis: Set<String>): Boolean {
    val f = p.konfirmasiFisik.trim().uppercase()
    return f == "SUDAH KEMBALI" || returnedResis.contains(p.resi.uppercase())
}

private fun isBatalTidakDikirim(p: PaketEntity): Boolean {
    val f = p.konfirmasiFisik.trim().uppercase()
    return f == "-" || f == "—" || f == "–" || f == "−" || f == "TIDAK DIKIRIM" || f == "BELUM DIKIRIM"
}

private fun isActiveBatal(p: PaketEntity, returnedResis: Set<String>): Boolean {
    if (p.status != "Batal") return false
    return !isAlreadyReturned(p, returnedResis) && !isBatalTidakDikirim(p)
}

private fun platformLogoRes(platform: String): Int? = when {
    platform.contains("Shopee", ignoreCase = true) -> R.drawable.logo_shopee
    platform.contains("TikTok", ignoreCase = true) -> R.drawable.logo_tiktok
    platform.contains("Lazada", ignoreCase = true) -> R.drawable.logo_lazada
    else -> null
}

private fun courierBadgeColor(kurir: String): Color = when (kurir) {
    "SPX" -> Color(0xFFEA580C)
    "J&T" -> Color(0xFFDC2626)
    "JNE" -> Color(0xFF2563EB)
    "LEX ID" -> Color(0xFF4F46E5)
    "SiCepat" -> Color(0xFFB91C1C)
    "Anteraja" -> Color(0xFF7C3AED)
    "Lion Parcel" -> Color(0xFFD97706)
    "Paxel" -> Color(0xFF6D28D9)
    "ID Express" -> Color(0xFF0284C7)
    "Ninja" -> Color(0xFFBE123C)
    "Pos" -> Color(0xFFCA8A04)
    else -> Color(0xFF475569)
}

@Composable
private fun PlatformLogo(platform: String, sizeDp: Int = 20) {
    val res = platformLogoRes(platform)
    if (res != null) {
        Image(
            painter = painterResource(res),
            contentDescription = platform,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(5.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFF334155)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = platform.take(1).ifBlank { "?" },
                color = Color.White,
                fontSize = (sizeDp * 0.5).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CourierPill(kurir: String) {
    val label = kurir.ifBlank { "Lainnya" }
    Surface(
        color = courierBadgeColor(label),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SrfApp(vm: MainViewModel, isDark: Boolean) {
    val context = LocalContext.current
    val paketList by vm.paketList.collectAsState()
    val scanList by vm.scanList.collectAsState()
    val sosList by vm.sosList.collectAsState()
    val settings by vm.settings.collectAsState()
    val isOnline by vm.isOnline.collectAsState()
    val isSyncing by vm.isSyncing.collectAsState()
    val banner by vm.banner.collectAsState()
    val activePopup by vm.activePopup.collectAsState()
    val lastCourier by vm.lastCourier.collectAsState()
    val scanFlash by vm.scanFlash.collectAsState()

    LaunchedEffect(scanFlash?.seq) {
        if (scanFlash != null) {
            delay(1400L)
            vm.clearScanFlash()
        }
    }

    var screen by remember { mutableStateOf(MainScreen.HOME) }
    var showSyncDialog by remember { mutableStateOf(false) }
    var showGateIntro by remember { mutableStateOf(true) }
    var homeStatusFilter by remember { mutableStateOf<String?>(null) }
    var homeStatusUseAll by remember { mutableStateOf(false) }
    var homeStatusSubFilter by remember { mutableStateOf<String?>(null) }
    var homeMarketplaceFilter by remember { mutableStateOf("SEMUA") }
    var homePeriodFilter by remember { mutableStateOf("SEMUA") }
    val homeFilteredPaketList = remember(paketList, homePeriodFilter) {
        if (homePeriodFilter == "SEMUA") paketList
        else paketList.filter { inHomePeriod(it.tanggal, homePeriodFilter) }
    }

    BackHandler(enabled = screen != MainScreen.HOME) {
        screen = MainScreen.HOME
    }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPerm = granted
    }

    val ensureCamera: () -> Unit = {
        if (!hasCameraPerm) permLauncher.launch(Manifest.permission.CAMERA)
    }

    val isFullScanner = screen == MainScreen.SCAN_KIRIM || screen == MainScreen.SCAN_RETUR || screen == MainScreen.SOS

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (!isFullScanner) {
                val robotMode = if (screen == MainScreen.PAKET && scanList.none { !it.synced }) "IDLE" else "HOME"
                TopAppHeader(
                    settings = settings,
                    isOnline = isOnline,
                    isSyncing = isSyncing,
                    robotMode = robotMode,
                    onOpenSync = { showSyncDialog = true },
                    onPull = { vm.pullData() },
                    onPush = { vm.requestPushPending() }
                )
            }
        },
        bottomBar = {
            if (!isFullScanner) {
                BottomNavBar(
                    current = screen,
                    onSelect = { target ->
                        if (target == MainScreen.SCAN_KIRIM || target == MainScreen.SCAN_RETUR) ensureCamera()
                        screen = target
                    }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isFullScanner) PaddingValues(0.dp) else padding)
        ) {
            if (!isFullScanner) {
                MechaBackdrop()
            }
            Column(modifier = Modifier.fillMaxSize()) {
            if (!isFullScanner && banner != null) {
                BannerStrip(banner = banner!!, onDismiss = { vm.dismissBanner() })
            }
            when (screen) {
                MainScreen.HOME -> HomeCleanScreen(
                    paketList = paketList,
                    scanList = scanList,
                    sosCount = sosList.size,
                    settings = settings,
                    onOpenSos = {
                        ensureCamera()
                        screen = MainScreen.SOS
                    },
                    onOpenLaporan = { screen = MainScreen.LAPORAN },
                    onPullQuick = { vm.pullData(mode = "kirim") },
                    onOpenStatus = { st, sub -> homeStatusUseAll = true; homeStatusFilter = st; homeStatusSubFilter = sub }
                )
                MainScreen.LAPORAN -> HomeScreen(
                    paketList = homeFilteredPaketList,
                    allPaketList = paketList,
                    scanList = scanList,
                    sosCount = sosList.size,
                    settings = settings,
                    marketplaceFilter = homeMarketplaceFilter,
                    periodFilter = homePeriodFilter,
                    onSelectPeriod = { homePeriodFilter = it },
                    onToggleMarketplace = { mp ->
                        homeMarketplaceFilter = if (homeMarketplaceFilter == mp) "SEMUA" else mp
                    },
                    onOpenScanKirim = {
                        ensureCamera()
                        screen = MainScreen.SCAN_KIRIM
                    },
                    onOpenScanRetur = {
                        ensureCamera()
                        screen = MainScreen.SCAN_RETUR
                    },
                    onOpenSos = {
                        ensureCamera()
                        screen = MainScreen.SOS
                    },
                    onOpenStatus = { st, sub -> homeStatusUseAll = false; homeStatusFilter = st; homeStatusSubFilter = sub }
                )
                MainScreen.PAKET -> PaketScreen(
                    paketList = paketList,
                    scanList = scanList
                )
                MainScreen.SCAN_KIRIM -> ScanKirimScreen(
                    vm = vm,
                    hasCameraPerm = hasCameraPerm,
                    onRequestPerm = ensureCamera,
                    paketList = paketList,
                    scanList = scanList,
                    settings = settings,
                    isSyncing = isSyncing,
                    lastCourier = lastCourier,
                    banner = banner,
                    onBackHome = { screen = MainScreen.HOME },
                    onSwitchRetur = {
                        ensureCamera()
                        screen = MainScreen.SCAN_RETUR
                    }
                )
                MainScreen.SCAN_RETUR -> ScanReturScreen(
                    vm = vm,
                    hasCameraPerm = hasCameraPerm,
                    onRequestPerm = ensureCamera,
                    paketList = paketList,
                    scanList = scanList,
                    settings = settings,
                    isSyncing = isSyncing,
                    lastCourier = lastCourier,
                    banner = banner,
                    onBackHome = { screen = MainScreen.HOME },
                    onSwitchKirim = {
                        ensureCamera()
                        screen = MainScreen.SCAN_KIRIM
                    }
                )
                MainScreen.SOS -> SosScreen(
                    vm = vm,
                    hasCameraPerm = hasCameraPerm,
                    onRequestPerm = ensureCamera,
                    paketList = paketList,
                    scanList = scanList,
                    sosList = sosList,
                    settings = settings,
                    isSyncing = isSyncing,
                    lastCourier = lastCourier,
                    banner = banner,
                    onBackHome = { screen = MainScreen.HOME }
                )
                MainScreen.SETTING -> SettingScreen(
                    vm = vm,
                    settings = settings,
                    paketList = paketList,
                    scanList = scanList,
                    isOnline = isOnline,
                    isDark = isDark,
                    onOpenSync = { showSyncDialog = true }
                )
            }
            }
        }
    }

    if (showSyncDialog) {
        SyncConfigDialog(
            settings = settings,
            onDismiss = { showSyncDialog = false },
            onSave = { dev, url, key ->
                vm.saveSyncConfig(dev, url, key)
                showSyncDialog = false
            }
        )
    }

    if (homeStatusFilter != null) {
        val stName = homeStatusFilter!!
        val dlgList = if (homeStatusUseAll || stName in listOf("Batal", "Gagal Kirim", "Retur")) paketList else homeFilteredPaketList
        val dlgMp = if (homeStatusUseAll) "SEMUA" else homeMarketplaceFilter
        HomeStatusDialog(
            statusName = stName,
            initialSubFilter = homeStatusSubFilter,
            marketplaceFilter = dlgMp,
            paketList = dlgList,
            scanList = scanList,
            onDismiss = {
                homeStatusFilter = null
                homeStatusSubFilter = null
                homeStatusUseAll = false
            }
        )
    }

    if (activePopup != null) {
        GlobalPopupHost(
            popup = activePopup!!,
            onDismiss = { vm.dismissPopup() },
            onPullNow = {
                vm.dismissPopup()
                vm.pullData()
            },
            onConfirmPush = { jenis ->
                vm.dismissPopup()
                vm.pushPending(jenis)
            },
            onCopyText = { label, text ->
                copyToClipboard(context, label, text)
            },
            onConfirmMultiQty = { vm.confirmPendingMultiQty() },
            onDeferMultiQty = { vm.deferPendingMultiQty() }
        )
    }

    if (showGateIntro) {
        MechaGateIntroOverlay(onFinished = { showGateIntro = false }, onBootSound = { vm.feedback.playGateIntro(settings) })
    }
}

@Composable
private fun TopAppHeader(
    settings: AppSettings,
    isOnline: Boolean,
    isSyncing: Boolean,
    robotMode: String = "HOME",
    onOpenSync: () -> Unit,
    onPull: () -> Unit,
    onPush: () -> Unit
) {
    val bg = MaterialTheme.colorScheme.surface
    val isDark = bg != Color(0xFFFFFFFF)
    val fg = MaterialTheme.colorScheme.onSurface
    val sub = Color(0xFF64748B)
    val softBtn = if (isDark) MechaPalette.Card else Color(0xFFF1F5F9)
    val softBorder = if (isDark) MechaPalette.Border else Color(0xFFE2E8F0)

    Surface(color = bg, shadowElevation = 1.dp) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MechaRobotAvatar(isOnline = isOnline, mode = robotMode, sizeDp = 56.dp)
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SRF V4 SE",
                        color = if (isDark) MechaPalette.Green else fg,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        lineHeight = 16.sp
                    )
                    Text(
                        text = "Terakhir update ${settings.lastUpdated}",
                        color = sub,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color(0xFF2563EB)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Surface(
                    color = softBtn,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, softBorder),
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { onOpenSync() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Settings, contentDescription = "Sync Config", tint = fg, modifier = Modifier.size(17.dp))
                    }
                }
                if (!settings.autoSyncEnabled) {
                    Spacer(Modifier.width(5.dp))
                    Surface(
                        color = Color(0xFF065F46),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .clickable { onPull() }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 9.dp)) {
                            Text("↓ TARIK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }
                }
                Spacer(Modifier.width(5.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = Color(0xFF2563EB),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .clickable { onPush() }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                            Text("↑ PUSH", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 14.dp, bottom = 5.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isOnline) Color(0xFF16A34A) else Color(0xFFDC2626))
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isOnline) "Online" else "Offline",
                    color = if (isOnline) Color(0xFF15803D) else Color(0xFFDC2626),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun BannerStrip(banner: BannerState, onDismiss: () -> Unit) {
    val bg = if (banner.isError) Color(0xFF7F1D1D) else Color(0xFF14532D)
    val fg = if (banner.isError) Color(0xFFFECACA) else Color(0xFFBBF7D0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = banner.message,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.Default.Close,
            contentDescription = "Tutup",
            tint = fg,
            modifier = Modifier
                .size(16.dp)
                .clickable { onDismiss() }
        )
    }
}

@Composable
private fun BottomNavBar(current: MainScreen, onSelect: (MainScreen) -> Unit) {
    val bg = MaterialTheme.colorScheme.surface
    val isDark = bg != Color(0xFFFFFFFF)
    val lineCol = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)

    Surface(color = bg, shadowElevation = 6.dp) {
        Column {
            MechaHudDivider(color = MechaPalette.Green)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                NavTabItem("Home", Icons.Default.Home, current == MainScreen.HOME, isDark) { onSelect(MainScreen.HOME) }
                NavTabItem("Paket", Icons.Default.Inventory2, current == MainScreen.PAKET, isDark) { onSelect(MainScreen.PAKET) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MechaPalette.Green.copy(alpha = 0.22f))
                            .border(2.dp, MechaPalette.Green, CircleShape)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A2422))
                            .border(1.5.dp, MechaPalette.Cyan, CircleShape)
                            .clickable { onSelect(MainScreen.SCAN_KIRIM) },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_barcode_scan),
                            contentDescription = "Scan Kirim",
                            colorFilter = ColorFilter.tint(MechaPalette.Green),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("Scan Kirim", color = MechaPalette.Green, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
                NavTabItem("Scan Retur", Icons.Default.Replay, current == MainScreen.SCAN_RETUR, isDark) { onSelect(MainScreen.SCAN_RETUR) }
                NavTabItem("Setting", Icons.Default.Settings, current == MainScreen.SETTING, isDark) { onSelect(MainScreen.SETTING) }
            }
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val active = if (isDark) MechaPalette.Green else Color(0xFF2563EB)
    val idle = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val tint = if (selected) active else idle
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = tint, fontSize = 9.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun HomeCleanScreen(
    paketList: List<PaketEntity>,
    scanList: List<ScanEntity>,
    sosCount: Int,
    settings: AppSettings,
    onOpenSos: () -> Unit,
    onOpenLaporan: () -> Unit,
    onPullQuick: () -> Unit,
    onOpenStatus: (String, String?) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface != Color(0xFFFFFFFF)
    val cardBg = MaterialTheme.colorScheme.surface
    val cardBorder = if (isDark) MechaPalette.Border else Color(0xFFE2E8F0)
    val titleCol = MaterialTheme.colorScheme.onBackground
    val subCol = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val returnedResis = remember(scanList) {
        scanList.filter { it.jenis == "RETUR" }.map { it.resi.uppercase() }.toSet()
    }
    val queuedKeluarResis = remember(scanList) {
        scanList.filter { it.jenis == "KELUAR" && !it.synced }.map { it.resi.uppercase() }.toSet()
    }

    val dicetakCnt = remember(paketList, queuedKeluarResis) {
        paketList.count { it.status == "Dicetak" && it.resi.uppercase() !in queuedKeluarResis }
    }
    val siapCnt = queuedKeluarResis.size
    val scanHariIniCnt = remember(scanList) {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val d = cal.get(java.util.Calendar.DAY_OF_YEAR)
        scanList.count { sc ->
            if (sc.jenis != "KELUAR") return@count false
            val c = java.util.Calendar.getInstance().apply { timeInMillis = sc.waktu }
            c.get(java.util.Calendar.YEAR) == y && c.get(java.util.Calendar.DAY_OF_YEAR) == d
        }
    }
    val batalTidakDikirimCnt = remember(paketList, settings.seenBatalResis) {
        paketList.count { it.status == "Batal" && isBatalTidakDikirim(it) && isBatalHariIniUnseen(it, settings.seenBatalResis) }
    }
    val batalBelumCnt = remember(paketList, returnedResis) {
        paketList.count { isActiveBatal(it, returnedResis) }
    }
    val gagalBelumCnt = remember(paketList, returnedResis) {
        paketList.count { it.status == "Gagal Kirim" && !isAlreadyReturned(it, returnedResis) }
    }
    val returBelumCnt = remember(paketList, returnedResis) {
        paketList.count { it.status == "Retur" && !isAlreadyReturned(it, returnedResis) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("KERJAAN HARI INI", color = subCol, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Scan Hari Ini: $scanHariIniCnt", color = Color(0xFF16A34A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                CleanKpiCard("Belum Discan", dicetakCnt, Color(0xFFD97706), cardBg, cardBorder, subCol, Modifier.weight(1f)) {
                    onOpenStatus("Dicetak", "SEMUA")
                }
                CleanKpiCard("Update Sheet", siapCnt, Color(0xFF16A34A), cardBg, cardBorder, subCol, Modifier.weight(1f)) {
                    onOpenStatus("Siap Kirim", "SEMUA")
                }
                CleanKpiCard("Batal Sebelum Scan", batalTidakDikirimCnt, Color(0xFF64748B), cardBg, cardBorder, subCol, Modifier.weight(1f)) {
                    onOpenStatus("Batal", "TIDAK_DIKIRIM")
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("BELUM KEMBALI (SCAN RETUR)", color = subCol, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Ketuk lihat resi", color = Color(0xFFD97706), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                CleanKpiCard("Batal Sudah Discan", batalBelumCnt, Color(0xFFDC2626), cardBg, cardBorder, subCol, Modifier.weight(1f)) {
                    onOpenStatus("Batal", "BELUM")
                }
                CleanKpiCard("Gagal / RTS", gagalBelumCnt, Color(0xFFD97706), cardBg, cardBorder, subCol, Modifier.weight(1f)) {
                    onOpenStatus("Gagal Kirim", "BELUM")
                }
                CleanKpiCard("Retur", returBelumCnt, Color(0xFFEA580C), cardBg, cardBorder, subCol, Modifier.weight(1f)) {
                    onOpenStatus("Retur", "BELUM")
                }
            }
        }
        item {
            MechaBevelPanel(
                accentColor = MechaPalette.Cyan,
                cut = 12.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenLaporan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0C2A4A)),
                        contentAlignment = Alignment.Center
                    ) { Text("📊", fontSize = 17.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Laporan & Rekap Lengkap", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Shopee, TikTok, Lazada · ${paketList.size} total resi", color = MechaPalette.TextSub, fontSize = 10.5.sp)
                    }
                    Text("›", color = MechaPalette.Cyan, fontSize = 20.sp)
                }
            }
        }
        item {
            MechaBevelPanel(
                accentColor = MechaPalette.Red,
                cut = 12.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenSos
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF450A0A)),
                        contentAlignment = Alignment.Center
                    ) { Text("🚨", fontSize = 17.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode DARURAT (SOS)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            if (sosCount > 0) "Offline siap · $sosCount resi lokal" else "Scan lokal saat offline",
                            color = MechaPalette.TextSub, fontSize = 10.5.sp
                        )
                    }
                    Text("›", color = MechaPalette.Red, fontSize = 20.sp)
                }
            }
        }
        item {
            MechaBevelPanel(
                accentColor = MechaPalette.Green.copy(alpha = 0.7f),
                cut = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Tarik cepat hanya mengambil Belum Discan (Dicetak) & Batal Sebelum Scan. Tarik penuh ada di tombol atas / Laporan.",
                        color = MechaPalette.TextSub, fontSize = 10.sp, modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onPullQuick,
                        shape = chamferedShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MechaPalette.Green, contentColor = Color(0xFF04101A)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) { Text("↓ Refresh", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold) }
                }
            }
        }
    }
}

@Composable
private fun CleanKpiCard(
    label: String,
    count: Int,
    accent: Color,
    cardBg: Color,
    cardBorder: Color,
    subCol: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isDarkCard = cardBg != Color.White
    if (isDarkCard) {
        MechaBevelPanel(
            accentColor = accent,
            cut = 10.dp,
            modifier = modifier,
            onClick = onClick
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(count.toString(), color = accent, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(3.dp))
                Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f), fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    } else {
        Card(
            modifier = modifier.clickable { onClick() },
            colors = CardDefaults.cardColors(containerColor = cardBg),
            border = BorderStroke(1.dp, cardBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(count.toString(), color = accent, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(3.dp))
                Text(label, color = subCol, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    paketList: List<PaketEntity>,
    allPaketList: List<PaketEntity>,
    scanList: List<ScanEntity>,
    sosCount: Int,
    settings: AppSettings,
    marketplaceFilter: String,
    periodFilter: String,
    onSelectPeriod: (String) -> Unit,
    onToggleMarketplace: (String) -> Unit,
    onOpenScanKirim: () -> Unit,
    onOpenScanRetur: () -> Unit,
    onOpenSos: () -> Unit,
    onOpenStatus: (String, String?) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface != Color(0xFFFFFFFF)
    val cardBg = MaterialTheme.colorScheme.surface
    val cardBorder = if (isDark) MechaPalette.Border else Color(0xFFE2E8F0)
    val titleCol = MaterialTheme.colorScheme.onBackground
    val subCol = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val statusList = listOf(
        Triple("Dicetak", "🖨", Color(0xFFD97706)),
        Triple("Siap Kirim", "▶", Color(0xFF16A34A)),
        Triple("Keluar", "🚚", Color(0xFF2563EB)),
        Triple("Transit", "📦", Color(0xFF0284C7)),
        Triple("Terkirim", "✓", Color(0xFF16A34A)),
        Triple("Selesai", "🏁", Color(0xFF15803D)),
        Triple("Batal", "✕", Color(0xFF7C3AED)),
        Triple("Gagal Kirim", "⚠", Color(0xFFDC2626)),
        Triple("Retur", "↺", Color(0xFFEA580C))
    )
    val shopeeCount = paketList.count { it.platform.equals("Shopee", true) }
    val tiktokCount = paketList.count { it.platform.equals("TikTok", true) }
    val lazadaCount = paketList.count { it.platform.equals("Lazada", true) }
    val statusBaseList = remember(paketList, marketplaceFilter) {
        if (marketplaceFilter == "SEMUA") paketList
        else paketList.filter { it.platform.equals(marketplaceFilter, ignoreCase = true) }
    }
    val allBaseList = remember(allPaketList, marketplaceFilter) {
        if (marketplaceFilter == "SEMUA") allPaketList
        else allPaketList.filter { it.platform.equals(marketplaceFilter, ignoreCase = true) }
    }
    val returnedResis = remember(scanList) {
        scanList.filter { it.jenis == "RETUR" }.map { it.resi.uppercase() }.toSet()
    }
    val queuedKeluarResis = remember(scanList) {
        scanList.filter { it.jenis == "KELUAR" && !it.synced }.map { it.resi.uppercase() }.toSet()
    }
    val pendingCount = queuedKeluarResis.size
    val pendingScopedCount = remember(scanList, marketplaceFilter) {
        scanList.filter {
            it.jenis == "KELUAR" && !it.synced &&
                (marketplaceFilter == "SEMUA" || it.platform.equals(marketplaceFilter, ignoreCase = true))
        }.map { it.resi.uppercase() }.toSet().size
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        // Periode Filter (Semua / Bulan Ini / Minggu Ini / Hari Ini)
        item {
            val periods = listOf(
                "SEMUA" to "Semua",
                "BULAN" to "Bulan Ini",
                "MINGGU" to "Minggu Ini",
                "HARI" to "Hari Ini"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                periods.forEach { (key, label) ->
                    val selected = periodFilter == key
                    Surface(
                        color = if (selected) Color(0xFF2563EB) else cardBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (selected) Color(0xFF2563EB) else cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectPeriod(key) }
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else subCol,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier
                                .padding(vertical = 7.dp)
                                .wrapContentWidth(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }

        // Channel / Marketplace section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Channel / Marketplace",
                    color = titleCol,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = if (marketplaceFilter == "SEMUA") "Semua ⌄" else "$marketplaceFilter ×",
                    color = if (marketplaceFilter == "SEMUA") subCol else Color(0xFF2563EB),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        if (marketplaceFilter != "SEMUA") onToggleMarketplace(marketplaceFilter)
                    }
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MarketplaceCard("Shopee", shopeeCount, R.drawable.logo_shopee, settings.allowShopee, marketplaceFilter == "Shopee", isDark, Modifier.weight(1f)) { onToggleMarketplace("Shopee") }
                MarketplaceCard("TikTok", tiktokCount, R.drawable.logo_tiktok, settings.allowTikTok, marketplaceFilter == "TikTok", isDark, Modifier.weight(1f)) { onToggleMarketplace("TikTok") }
                MarketplaceCard("Lazada", lazadaCount, R.drawable.logo_lazada, settings.allowLazada, marketplaceFilter == "Lazada", isDark, Modifier.weight(1f)) { onToggleMarketplace("Lazada") }
            }
        }

        // Status Pengiriman 3x3 grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (marketplaceFilter == "SEMUA") "Status Pengiriman" else "Status Pengiriman · $marketplaceFilter",
                    color = titleCol,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = "${statusBaseList.size} paket",
                    color = subCol,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                statusList.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { (label, iconTxt, accent) ->
                            val cnt = when (label) {
                                "Siap Kirim" -> pendingScopedCount
                                "Dicetak" -> statusBaseList.count { it.status == "Dicetak" && it.resi.uppercase() !in queuedKeluarResis }
                                "Batal" -> allBaseList.count { it.status == "Batal" }
                                "Gagal Kirim" -> allBaseList.count { it.status == "Gagal Kirim" }
                                "Retur" -> allBaseList.count { it.status == "Retur" }
                                else -> statusBaseList.count { it.status == label }
                            }
                            val isHighlight = label == "Terkirim"
                            val tileBg = when {
                                isHighlight && !isDark -> Color(0xFFECFDF5)
                                isHighlight && isDark -> Color(0xFF064E3B)
                                else -> cardBg
                            }
                            val tileBorder = when {
                                isHighlight -> Color(0xFF22C55E)
                                else -> cardBorder
                            }
                            MechaBevelPanel(
                                accentColor = if (isHighlight) MechaPalette.Green else accent.copy(alpha = 0.78f),
                                cut = 9.dp,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenStatus(label, "SEMUA") }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(iconTxt, fontSize = 14.sp, color = accent, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = when (label) {
                                            "Dicetak" -> "Belum Discan"
                                            "Siap Kirim" -> "Update Sheet"
                                            "Keluar" -> "Diserahkan ke Ekspedisi"
                                            "Gagal Kirim" -> "Gagal / RTS"
                                            else -> label
                                        },
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = cnt.toString(),
                                        color = accent,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Mecha Mode DARURAT card
        item {
            MechaBevelPanel(
                accentColor = MechaPalette.Red,
                cut = 10.dp,
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenSos
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF450A0A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📢", fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mode DARURAT", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            text = if (sosCount > 0) "Scan lokal saat offline · $sosCount resi tersimpan" else "Scan lokal saat offline",
                            color = MechaPalette.TextSub,
                            fontSize = 10.sp
                        )
                    }
                    Text("›", color = MechaPalette.Red, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun MarketplaceCard(
    name: String,
    count: Int,
    logoRes: Int,
    enabled: Boolean,
    selected: Boolean,
    isDark: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val baseBorder = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
    val borderColor = when {
        selected -> Color(0xFF2563EB)
        !enabled -> Color(0xFFDC2626)
        else -> baseBorder
    }
    val bgColor = when {
        selected && !isDark -> Color(0xFFEFF6FF)
        selected && isDark -> Color(0xFF0C2A4A)
        else -> MaterialTheme.colorScheme.surface
    }
    val mpAccent = when {
        !enabled -> MechaPalette.Red
        selected -> MechaPalette.Green
        name == "Shopee" -> Color(0xFFFF6B35)
        name == "TikTok" -> MechaPalette.Cyan
        else -> Color(0xFFA855F7)
    }
    MechaBevelPanel(
        accentColor = mpAccent,
        cut = 10.dp,
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(logoRes),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(7.dp))
            )
            Spacer(Modifier.height(4.dp))
            Text(name, color = MechaPalette.TextSub, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = count.toString(),
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MechaPalette.Red,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (!enabled) {
                Text("OFF", color = MechaPalette.Red, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PaketScreen(paketList: List<PaketEntity>, scanList: List<ScanEntity>) {
    val isDark = MaterialTheme.colorScheme.surface != Color(0xFFFFFFFF)
    val sheetBg = if (isDark) Color(0xFF1E293B) else Color.White
    val textMain = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textSub = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerCol = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)

    val returnedResis = remember(scanList) {
        scanList.filter { it.jenis == "RETUR" }.map { it.resi.uppercase() }.toSet()
    }
    val queuedKeluar = remember(scanList) {
        scanList.filter { it.jenis == "KELUAR" && !it.synced }.distinctBy { it.resi.uppercase() }
    }
    val queuedKeluarResis = remember(queuedKeluar) {
        queuedKeluar.map { it.resi.uppercase() }.toSet()
    }
    val siapPushEntities = remember(queuedKeluar) {
        queuedKeluar.map { sc ->
            PaketEntity(
                uid = "SIAP_PUSH|${sc.resi}",
                resi = sc.resi,
                status = "Update Sheet",
                sku = sc.sku,
                variasi = sc.variasi,
                qty = sc.qty,
                toko = sc.toko,
                platform = sc.platform,
                kurir = sc.kurir,
                tanggal = formatTime(sc.waktu)
            )
        }
    }

    var search by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("BELUM_DISCAN") }
    var selectedStore by remember { mutableStateOf("SEMUA") }
    var openSheet by remember { mutableStateOf<String?>(null) } // "STATUS" | "STORE" | null

    val statusOptions = listOf(
        "SEMUA" to "Semua",
        "BELUM_DISCAN" to "Belum Discan",
        "SIAP_PUSH" to "Update Sheet",
        "BATAL_MIN" to "Batal Sebelum Scan",
        "KELUAR" to "Diserahkan ke Ekspedisi",
        "TRANSIT" to "Transit",
        "TERKIRIM" to "Terkirim",
        "SELESAI" to "Selesai",
        "BATAL" to "Batal",
        "GAGAL" to "Gagal / RTS",
        "RETUR" to "Retur"
    )

    fun listForStatus(key: String): List<PaketEntity> = when (key) {
        "SEMUA" -> paketList
        "BELUM_DISCAN" -> paketList.filter { it.status == "Dicetak" && it.resi.uppercase() !in queuedKeluarResis }
        "SIAP_PUSH" -> siapPushEntities
        "BATAL_MIN" -> paketList.filter { it.status == "Batal" && isBatalTidakDikirim(it) }
        "KELUAR" -> paketList.filter { it.status == "Keluar" }
        "TRANSIT" -> paketList.filter { it.status == "Transit" }
        "TERKIRIM" -> paketList.filter { it.status == "Terkirim" }
        "SELESAI" -> paketList.filter { it.status == "Selesai" }
        "BATAL" -> paketList.filter { it.status == "Batal" }
        "GAGAL" -> paketList.filter { it.status == "Gagal Kirim" }
        "RETUR" -> paketList.filter { it.status == "Retur" }
        else -> paketList
    }

    val inStatus = remember(paketList, siapPushEntities, queuedKeluarResis, selectedStatus) {
        listForStatus(selectedStatus)
    }
    val stores = remember(inStatus) {
        inStatus.groupingBy { it.toko.ifBlank { "Tanpa Toko" } }.eachCount()
            .entries.sortedByDescending { it.value }
    }
    val filtered = remember(inStatus, selectedStore, search) {
        val q = search.trim().lowercase()
        inStatus.filter { p ->
            val storeName = p.toko.ifBlank { "Tanpa Toko" }
            val storeOk = selectedStore == "SEMUA" || storeName == selectedStore
            val qOk = q.isEmpty() || p.resi.lowercase().contains(q) || p.sku.lowercase().contains(q) || storeName.lowercase().contains(q)
            storeOk && qOk
        }
    }
    val grouped = remember(filtered) {
        filtered.groupBy { it.toko.ifBlank { "Tanpa Toko" } }.entries.sortedByDescending { it.value.size }
    }
    val activeStatusLabel = statusOptions.firstOrNull { it.first == selectedStatus }?.second ?: "Semua"
    val activeStoreLabel = if (selectedStore == "SEMUA") "Semua Toko" else selectedStore

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
        // TikTok Seller style dropdown pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (selectedStatus != "SEMUA") (if (isDark) Color(0xFF172554) else Color(0xFFDBEAFE)) else sheetBg,
                border = BorderStroke(1.dp, if (selectedStatus != "SEMUA") Color(0xFF3B82F6) else dividerCol),
                shape = RoundedCornerShape(99.dp),
                modifier = Modifier.weight(1f, fill = false).clickable { openSheet = "STATUS" }
            ) {
                Text(
                    text = "$activeStatusLabel (${inStatus.size}) ▾",
                    color = if (selectedStatus != "SEMUA") (if (isDark) Color(0xFFBFDBFE) else Color(0xFF1D4ED8)) else textMain,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = if (selectedStore != "SEMUA") (if (isDark) Color(0xFF134E4A) else Color(0xFFCCFBF1)) else sheetBg,
                border = BorderStroke(1.dp, if (selectedStore != "SEMUA") Color(0xFF14B8A6) else dividerCol),
                shape = RoundedCornerShape(99.dp),
                modifier = Modifier.weight(1f, fill = false).clickable { openSheet = "STORE" }
            ) {
                Text(
                    text = "$activeStoreLabel ▾",
                    color = if (selectedStore != "SEMUA") (if (isDark) Color(0xFF99F6E4) else Color(0xFF0F766E)) else textMain,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Cari resi / SKU / toko...", fontSize = 13.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${filtered.size} paket", color = textSub, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(activeStatusLabel, color = Color(0xFF60A5FA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (grouped.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada paket di status $activeStatusLabel.",
                        color = textSub,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
            grouped.forEach { (store, list) ->
                item {
                    Surface(color = if (isDark) Color(0xFF1E293B) else Color(0xFFE2E8F0), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(store.uppercase(), color = textMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("${list.size} paket", color = textSub, fontSize = 11.sp)
                        }
                    }
                }
                items(list, key = { it.uid }) { p ->
                    PaketRowCard(p = p, returnedResis = returnedResis)
                }
            }
        }
    }

    if (openSheet != null) {
        val isStatusSheet = openSheet == "STATUS"
        ScaledDialog(
            onDismissRequest = { openSheet = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { openSheet = null },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    color = sheetBg,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    border = BorderStroke(1.dp, dividerCol),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                        .clickable(enabled = false) {}
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isStatusSheet) "Status pesanan" else "Pilih toko",
                                color = textMain,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            TextButton(onClick = { openSheet = null }) {
                                Text("✕", color = textSub, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                        SettingsDivider(dividerCol)
                        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                            if (isStatusSheet) {
                                items(statusOptions) { (key, lbl) ->
                                    val cnt = listForStatus(key).size
                                    val isSel = selectedStatus == key
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedStatus = key
                                                selectedStore = "SEMUA"
                                                openSheet = null
                                            }
                                            .padding(vertical = 12.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$lbl ($cnt)",
                                            color = if (isSel) Color(0xFF60A5FA) else textMain,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        )
                                        if (isSel) {
                                            Text("✓", color = Color(0xFF2DD4BF), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                        }
                                    }
                                    SettingsDivider(dividerCol.copy(alpha = 0.5f))
                                }
                            } else {
                                item {
                                    val isSel = selectedStore == "SEMUA"
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedStore = "SEMUA"; openSheet = null }
                                            .padding(vertical = 12.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Semua Toko (${inStatus.size})",
                                            color = if (isSel) Color(0xFF60A5FA) else textMain,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        )
                                        if (isSel) Text("✓", color = Color(0xFF2DD4BF), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                    }
                                    SettingsDivider(dividerCol.copy(alpha = 0.5f))
                                }
                                items(stores) { (store, cnt) ->
                                    val isSel = selectedStore == store
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedStore = store; openSheet = null }
                                            .padding(vertical = 12.dp, horizontal = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$store ($cnt)",
                                            color = if (isSel) Color(0xFF60A5FA) else textMain,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 14.sp
                                        )
                                        if (isSel) Text("✓", color = Color(0xFF2DD4BF), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                    }
                                    SettingsDivider(dividerCol.copy(alpha = 0.5f))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                if (isStatusSheet) selectedStatus = "BELUM_DISCAN"
                                selectedStore = "SEMUA"
                                openSheet = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Reset", color = textMain, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaketRowCard(p: PaketEntity, returnedResis: Set<String>) {
    val isDark = MaterialTheme.colorScheme.surface != Color(0xFFFFFFFF)
    val cardBg = if (isDark) Color(0xFF0F172A) else Color.White
    val cardBorder = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
    val textMain = if (isDark) Color.White else Color(0xFF0F172A)
    val textSub = if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
    val qtyNum = p.qty.toIntOrNull()?.coerceAtLeast(1) ?: 1
    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                PlatformLogo(p.platform, sizeDp = 20)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = p.resi,
                    color = textMain,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                CourierPill(p.kurir)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (p.status == "Batal") {
                    val (badgeTxt, badgeColor) = when {
                        isAlreadyReturned(p, returnedResis) -> "SUDAH DISCAN · KEMBALI" to Color(0xFF16A34A)
                        isBatalTidakDikirim(p) -> "BATAL SEBELUM SCAN" to Color(0xFF64748B)
                        else -> "BATAL SUDAH DISCAN" to Color(0xFFDC2626)
                    }
                    Surface(color = badgeColor, shape = RoundedCornerShape(4.dp)) {
                        Text(badgeTxt, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                    }
                } else if (p.status == "Gagal Kirim" || p.status == "Retur") {
                    val done = isAlreadyReturned(p, returnedResis)
                    Surface(color = if (done) Color(0xFF16A34A) else Color(0xFFD97706), shape = RoundedCornerShape(4.dp)) {
                        Text(
                            text = if (done) "SUDAH KEMBALI" else "BELUM KEMBALI",
                            color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                } else if (p.status.isNotBlank()) {
                    Surface(color = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0), shape = RoundedCornerShape(4.dp)) {
                        val statusBadgeTxt = when (p.status) {
                            "Dicetak" -> "Belum Discan"
                            "Keluar" -> "Diserahkan ke Ekspedisi"
                            "Gagal Kirim" -> "Gagal / RTS"
                            else -> p.status
                        }
                        Text(statusBadgeTxt, color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                    }
                }
                if (qtyNum > 1) {
                    Surface(color = Color(0xFFD97706), shape = RoundedCornerShape(4.dp)) {
                        Text("ISI $qtyNum", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                    }
                }
                Text(
                    text = listOf(p.sku, p.variasi).map { it.trim() }.filter { it.isNotBlank() && it != "-" }.joinToString(" · ").ifBlank { "-" },
                    color = textSub,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            val alasanClean = p.alasan.trim()
            if (alasanClean.isNotBlank() && alasanClean != "-") {
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = if (isDark) Color(0xFF2B1C06) else Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.5.dp, Color(0x88F59E0B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ket: $alasanClean",
                        color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            if (p.tanggal.isNotBlank() || p.toko.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = listOf(p.toko, formatDisplayDate(p.tanggal)).filter { it.isNotBlank() }.joinToString(" · "),
                    color = Color(0xFF64748B),
                    fontSize = 10.sp
                )
            }
            val ctx = LocalContext.current
            val copySkuText = remember(p.sku, p.variasi) { formatCopySku(p) }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (p.orderId.isNotBlank()) {
                    Surface(
                        color = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                        border = BorderStroke(0.5.dp, if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.clickable {
                            copyToClipboard(ctx, "ID Pesanan", p.orderId)
                            Toast.makeText(ctx, "ID disalin", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text(
                            text = "Copy ID",
                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (p.resi.isNotBlank()) {
                    Surface(
                        color = if (isDark) Color(0xFF1E293B) else Color(0xFFEFF6FF),
                        border = BorderStroke(0.5.dp, if (isDark) Color(0xFF475569) else Color(0xFF93C5FD)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.clickable {
                            copyToClipboard(ctx, "Resi", p.resi)
                            Toast.makeText(ctx, "Resi disalin", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text(
                            text = "Copy Resi",
                            color = if (isDark) Color(0xFF93C5FD) else Color(0xFF1D4ED8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (copySkuText.isNotBlank()) {
                    Surface(
                        color = if (isDark) Color(0xFF134E4A) else Color(0xFFCCFBF1),
                        border = BorderStroke(0.5.dp, Color(0xFF14B8A6)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.clickable {
                            copyToClipboard(ctx, "SKU", copySkuText)
                            Toast.makeText(ctx, "SKU disalin", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text(
                            text = "Copy SKU",
                            color = if (isDark) Color(0xFF99F6E4) else Color(0xFF0F766E),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatusDialog(
    statusName: String,
    initialSubFilter: String? = null,
    marketplaceFilter: String,
    paketList: List<PaketEntity>,
    scanList: List<ScanEntity>,
    onDismiss: () -> Unit
) {
    val returnedResis = remember(scanList) { scanList.filter { it.jenis == "RETUR" }.map { it.resi.uppercase() }.toSet() }
    val allInStatus = remember(paketList, scanList, statusName, marketplaceFilter) {
        if (statusName == "Siap Kirim") {
            scanList.filter {
                it.jenis == "KELUAR" && !it.synced &&
                    (marketplaceFilter == "SEMUA" || it.platform.equals(marketplaceFilter, ignoreCase = true))
            }.distinctBy { it.resi.uppercase() }.map { sc ->
                PaketEntity(
                    uid = "SIAP|${sc.resi}",
                    resi = sc.resi,
                    status = "Siap Kirim",
                    sku = sc.sku,
                    variasi = sc.variasi,
                    qty = sc.qty,
                    toko = sc.toko,
                    platform = sc.platform,
                    kurir = sc.kurir,
                    tanggal = formatTime(sc.waktu)
                )
            }
        } else {
            val queuedKeluarResis = scanList.filter { it.jenis == "KELUAR" && !it.synced }.map { it.resi.uppercase() }.toSet()
            paketList.filter {
                it.status == statusName &&
                    (statusName != "Dicetak" || it.resi.uppercase() !in queuedKeluarResis) &&
                    (marketplaceFilter == "SEMUA" || it.platform.equals(marketplaceFilter, ignoreCase = true))
            }
        }
    }

    var subFilter by remember(statusName, initialSubFilter) { mutableStateOf(initialSubFilter ?: if (statusName in listOf("Batal", "Gagal Kirim", "Retur")) "BELUM" else "SEMUA") } // SEMUA | BELUM | SUDAH | TIDAK_DIKIRIM
    var storeFilter by remember { mutableStateOf("SEMUA") }
    var query by remember { mutableStateOf("") }

    val afterSub = remember(allInStatus, statusName, subFilter, returnedResis) {
        when {
            statusName == "Batal" && subFilter == "BELUM" -> allInStatus.filter { isActiveBatal(it, returnedResis) }
            statusName == "Batal" && subFilter == "SUDAH" -> allInStatus.filter { isAlreadyReturned(it, returnedResis) }
            statusName == "Batal" && subFilter == "TIDAK_DIKIRIM" -> allInStatus.filter { isBatalTidakDikirim(it) }
            (statusName == "Gagal Kirim" || statusName == "Retur") && subFilter == "BELUM" -> allInStatus.filter { !isAlreadyReturned(it, returnedResis) }
            (statusName == "Gagal Kirim" || statusName == "Retur") && subFilter == "SUDAH" -> allInStatus.filter { isAlreadyReturned(it, returnedResis) }
            else -> allInStatus
        }
    }

    val stores = remember(afterSub) {
        afterSub.groupingBy { it.toko.ifBlank { "Tanpa Toko" } }.eachCount()
            .entries.sortedByDescending { it.value }
    }

    val finalList = remember(afterSub, storeFilter, query, statusName, returnedResis) {
        val q = query.trim().lowercase()
        afterSub.filter { p ->
            val st = p.toko.ifBlank { "Tanpa Toko" }
            val sOk = storeFilter == "SEMUA" || st == storeFilter
            val qOk = q.isEmpty() || p.resi.lowercase().contains(q) || p.sku.lowercase().contains(q) || st.lowercase().contains(q)
            sOk && qOk
        }.sortedWith(
            compareBy<PaketEntity> { p ->
                if (statusName == "Batal") {
                    when {
                        isActiveBatal(p, returnedResis) -> 0
                        isAlreadyReturned(p, returnedResis) -> 1
                        else -> 2
                    }
                } else 0
            }.thenBy { it.toko }
        )
    }

    val belumCnt = allInStatus.count {
        if (statusName == "Batal") isActiveBatal(it, returnedResis) else !isAlreadyReturned(it, returnedResis)
    }
    val sudahCnt = allInStatus.count { isAlreadyReturned(it, returnedResis) }
    val tidakDikirimCnt = if (statusName == "Batal") allInStatus.count { isBatalTidakDikirim(it) } else 0

    val grouped = remember(finalList) {
        finalList.groupBy { it.toko.ifBlank { "Tanpa Toko" } }.entries.sortedByDescending { it.value.size }
    }

    ScaledDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF0F172A),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF334155)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val displayStatusTitle = when (statusName) {
                            "Dicetak" -> "BELUM DISCAN"
                            "Siap Kirim" -> "UPDATE SHEET"
                            "Keluar" -> "DISERAHKAN KE EKSPEDISI"
                            "Gagal Kirim" -> "GAGAL / RTS"
                            else -> statusName.uppercase()
                        }
                        Text(
                            text = if (marketplaceFilter == "SEMUA") "$displayStatusTitle (${allInStatus.size})"
                            else "$displayStatusTitle · $marketplaceFilter (${allInStatus.size})",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        if (statusName == "Batal") {
                            Text(
                                text = "Belum: $belumCnt · Sudah: $sudahCnt · Tidak Dikirim: $tidakDikirimCnt",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp
                            )
                        } else if (statusName == "Gagal Kirim" || statusName == "Retur") {
                            Text(
                                text = "Belum: $belumCnt · Sudah: $sudahCnt",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp
                            )
                        }
                    }
                    TextButton(onClick = onDismiss) { Text("TUTUP", color = Color(0xFFCBD5E1), fontWeight = FontWeight.Bold) }
                }

                if (statusName == "Batal" || statusName == "Gagal Kirim" || statusName == "Retur") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusChipBtn("Semua (${allInStatus.size})", subFilter == "SEMUA", Color(0xFF2563EB)) { subFilter = "SEMUA"; storeFilter = "SEMUA" }
                        StatusChipBtn("Belum ($belumCnt)", subFilter == "BELUM", Color(0xFFD97706)) { subFilter = "BELUM"; storeFilter = "SEMUA" }
                        StatusChipBtn("Sudah ($sudahCnt)", subFilter == "SUDAH", Color(0xFF16A34A)) { subFilter = "SUDAH"; storeFilter = "SEMUA" }
                        if (statusName == "Batal") {
                            StatusChipBtn("Sebelum Scan ($tidakDikirimCnt)", subFilter == "TIDAK_DIKIRIM", Color(0xFF64748B)) { subFilter = "TIDAK_DIKIRIM"; storeFilter = "SEMUA" }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }

                // Horizontal scrollable store chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusChipBtn("Semua (${afterSub.size})", storeFilter == "SEMUA", Color(0xFF1D4ED8)) { storeFilter = "SEMUA" }
                    stores.forEach { (store, cnt) ->
                        StatusChipBtn("$store ($cnt)", storeFilter == store, Color(0xFF0284C7)) { storeFilter = store }
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari resi / toko / SKU...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    if (grouped.isEmpty()) {
                        item {
                            Text("Tidak ada paket di filter ini.", color = Color(0xFF94A3B8), fontSize = 12.sp, modifier = Modifier.padding(16.dp))
                        }
                    }
                    grouped.forEach { (store, list) ->
                        item {
                            Surface(color = Color(0xFF1E293B), shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(store.uppercase(), color = Color(0xFFE2E8F0), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("${list.size} paket", color = Color(0xFF94A3B8), fontSize = 10.sp)
                                }
                            }
                        }
                        items(list, key = { it.uid }) { p ->
                            PaketRowCard(p = p, returnedResis = returnedResis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChipBtn(label: String, selected: Boolean, activeColor: Color, onClick: () -> Unit) {
    Surface(
        color = if (selected) activeColor else Color(0xFF1E293B),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (selected) activeColor else Color(0xFF334155)),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color(0xFFCBD5E1),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}


private val LocalAppScaledDensity = androidx.compose.runtime.compositionLocalOf<Density?> { null }

@Composable
private fun ScaledDialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit
) {
    val sd = LocalAppScaledDensity.current ?: LocalDensity.current
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        CompositionLocalProvider(LocalDensity provides sd) {
            content()
        }
    }
}

private fun cleanVariasiText(sku: String, variasi: String): String {
    val raw = listOf(sku, variasi)
        .map { it.trim() }
        .filter { it.isNotBlank() && it != "-" }
        .joinToString(" ")
    return raw
        .replace(Regex("[/|·•_,;]+"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

private fun matchesSmartQuery(query: String, vararg fields: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    val tokens = q.split(Regex("[\\s/|·•_,;]+")).filter { it.isNotBlank() }
    if (tokens.isEmpty()) return true
    val haystack = fields.joinToString(" ").lowercase().replace(Regex("[/|·•_,;]+"), " ")
    return tokens.all { haystack.contains(it) }
}

@Composable
private fun CopyMiniBtn(
    label: String = "Copy",
    bgColor: Color = Color(0xFF334155),
    textColor: Color = Color(0xFFE2E8F0),
    onClick: () -> Unit
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(5.dp),
        border = BorderStroke(0.5.dp, Color(0xFF475569)),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SmartSearchBox(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Cari SKU / warna / size / resi..."
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0B1120), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        androidx.compose.foundation.text.BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 11.sp),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF38BDF8)),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) {
                        Text(placeholder, color = Color(0xFF64748B), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    inner()
                }
            }
        )
        if (query.isNotEmpty()) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Hapus",
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(14.dp).clickable { onQueryChange("") }
            )
        }
    }
}

@Composable
private fun BulkCopyBar(
    totalCount: Int,
    selectedCount: Int,
    selectMode: Boolean,
    onToggleSelectMode: () -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onCopyResi: () -> Unit,
    onCopyVariasi: () -> Unit,
    onCopyBoth: () -> Unit,
    showVariasi: Boolean = true
) {
    val scopeLabel = if (selectedCount > 0) "Pilihan ($selectedCount)" else "Semua ($totalCount)"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = if (selectMode) Color(0xFF2563EB) else Color(0xFF1E293B),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(0.8.dp, if (selectMode) Color(0xFF93C5FD) else Color(0xFF475569)),
            modifier = Modifier.clickable { onToggleSelectMode() }
        ) {
            Text(
                text = if (selectMode) "Pilih ON ($selectedCount)" else "Pilih",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
            )
        }
        if (selectMode) {
            CopyMiniBtn("Semua", Color(0xFF1E293B), Color(0xFF38BDF8), onSelectAll)
            if (selectedCount > 0) {
                CopyMiniBtn("Reset", Color(0xFF1E293B), Color(0xFFFCA5A5), onClearSelection)
            }
        }
        CopyMiniBtn("Copy Resi $scopeLabel", Color(0xFF1E3A5F), Color(0xFFBAE6FD), onCopyResi)
        if (showVariasi) {
            CopyMiniBtn("Copy Variasi", Color(0xFF064E3B), Color(0xFFA7F3D0), onCopyVariasi)
            CopyMiniBtn("Copy Keduanya", Color(0xFF3B0764), Color(0xFFE9D5FF), onCopyBoth)
        }
    }
}

@Composable
private fun CompactResiCopyCard(
    resi: String,
    variasiText: String,
    platform: String = "",
    kurir: String = "",
    subMeta: String = "",
    bgColor: Color = Color(0xFF1E293B),
    borderColor: Color = Color(0xFF334155),
    resiColor: Color = Color.White,
    selectMode: Boolean = false,
    selected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onCopyResi: () -> Unit,
    onCopyVariasi: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Surface(
        color = if (selected) Color(0xFF172554) else bgColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(if (selected) 1.dp else 0.6.dp, if (selected) Color(0xFF60A5FA) else borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = selectMode) { onToggleSelect() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (selectMode) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (selected) Color(0xFF2563EB) else Color(0xFF0F172A))
                        .border(1.dp, if (selected) Color(0xFF93C5FD) else Color(0xFF64748B), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            if (platform.isNotBlank()) {
                PlatformLogo(platform, 18)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = resi,
                        color = resiColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    CopyMiniBtn("Copy", Color(0xFF1E3A5F), Color(0xFFBAE6FD), onCopyResi)
                    if (kurir.isNotBlank()) CourierPill(kurir)
                    if (onDelete != null) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Hapus",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(14.dp).clickable { onDelete() }
                        )
                    }
                }
                if (variasiText.isNotBlank() || subMeta.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = variasiText.ifBlank { subMeta },
                            color = Color(0xFFCBD5E1),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (variasiText.isNotBlank() && onCopyVariasi != null) {
                            CopyMiniBtn("Copy", Color(0xFF064E3B), Color(0xFFA7F3D0), onCopyVariasi)
                        }
                    }
                    if (variasiText.isNotBlank() && subMeta.isNotBlank()) {
                        Text(subMeta, color = Color(0xFF94A3B8), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, valueColor: Color, modifier: Modifier) {
    Row(
        modifier = modifier.padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isDark = MaterialTheme.colorScheme.surface != Color(0xFFFFFFFF)
        Text(label, color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Spacer(Modifier.width(5.dp))
        Text(value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(16.dp)
            .background(if (MaterialTheme.colorScheme.surface != Color(0xFFFFFFFF)) Color(0xFF1E293B) else Color(0xFFE2E8F0))
    )
}

@Composable
private fun ScannerPillBtn(
    label: String,
    bgColor: Color,
    badgeCount: Int? = null,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = bgColor,
        shape = chamferedShape(8.dp),
        border = BorderStroke(1.2.dp, MechaPalette.Green.copy(alpha = 0.55f)),
        modifier = modifier
            .height(50.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 10.sp,
                maxLines = 2
            )
            if (badgeCount != null) {
                Spacer(Modifier.height(2.dp))
                Surface(
                    color = Color(0x44000000),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanKirimScreen(
    vm: MainViewModel,
    hasCameraPerm: Boolean,
    onRequestPerm: () -> Unit,
    paketList: List<PaketEntity>,
    scanList: List<ScanEntity>,
    settings: AppSettings,
    isSyncing: Boolean,
    lastCourier: String,
    banner: BannerState?,
    onBackHome: () -> Unit,
    onSwitchRetur: () -> Unit
) {
    var camOn by remember { mutableStateOf(true) }
    var torchOn by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf<String?>(null) }
    var manualInput by remember { mutableStateOf("") }
    var expandedPanel by remember { mutableStateOf<String?>(null) } // "DICETAK" | "SCAN_TODAY" | "BATAL" | null
    BackHandler(enabled = expandedPanel != null) {
        expandedPanel = null
        vm.feedback.playHudToggle(settings, false)
    }

    val returnedResis = remember(scanList) { scanList.filter { it.jenis == "RETUR" }.map { it.resi.uppercase() }.toSet() }
    val antreanKeluar = remember(scanList) { scanList.filter { it.jenis == "KELUAR" && !it.synced } }
    val queuedKeluarResis = remember(antreanKeluar) { antreanKeluar.map { it.resi.uppercase() }.toSet() }
    val dicetakList = remember(paketList, queuedKeluarResis) { paketList.filter { it.status == "Dicetak" && it.resi.uppercase() !in queuedKeluarResis } }
    val batalList = remember(paketList) { paketList.filter { it.status == "Batal" && isBatalTidakDikirim(it) } }
    val batalHariIniList = remember(batalList, settings.seenBatalResis) { batalList.filter { isBatalHariIniUnseen(it, settings.seenBatalResis) } }
    val riwayatKeluar = remember(scanList) { scanList.filter { it.jenis == "KELUAR" } }
    val scanHariIniList = remember(riwayatKeluar) {
        val calNow = java.util.Calendar.getInstance()
        val y = calNow.get(java.util.Calendar.YEAR)
        val d = calNow.get(java.util.Calendar.DAY_OF_YEAR)
        riwayatKeluar.filter {
            val c = java.util.Calendar.getInstance().apply { timeInMillis = it.waktu }
            c.get(java.util.Calendar.YEAR) == y && c.get(java.util.Calendar.DAY_OF_YEAR) == d
        }
    }
    val queuedOutResis = remember(antreanKeluar) { antreanKeluar.map { it.resi.uppercase() }.toSet() }
    val belumList = remember(dicetakList, queuedOutResis) { dicetakList.filter { !queuedOutResis.contains(it.resi.uppercase()) } }

    LaunchedEffect(settings.autoPullKirim) {
        while (settings.autoPullKirim) {
            vm.pullData(silent = true, mode = "kirim")
            delay(30_000L)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B1120))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            MiniTopBtn("MENU", Color(0xFF1E293B)) { onBackHome() }
            MiniTopBtn("→ RETUR", Color(0xFF1E293B)) { onSwitchRetur() }
            Text("SCAN KIRIM", color = Color(0xFF4ADE80), fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            MiniTopBtn(if (camOn) "CAM" else "OFF", if (camOn) Color(0xFF16A34A) else Color(0xFFDC2626)) { camOn = !camOn }
            MiniTopBtn("FLASH", if (torchOn) Color(0xFFD97706) else Color(0xFF1E293B)) { torchOn = !torchOn }
            MiniTopBtn(if (isSyncing) "..." else "PUSH", Color(0xFF2563EB)) { vm.requestPushPending("KELUAR") }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B1120))
                .border(0.5.dp, Color(0xFF1E293B))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AutoTogglePill("Auto Tarik", settings.autoPullKirim, Modifier.weight(1f)) {
                vm.updateSettings { it.copy(autoPullKirim = !it.autoPullKirim) }
            }
            AutoTogglePill("Auto Kirim", settings.autoPushKirim, Modifier.weight(1f)) {
                vm.updateSettings { it.copy(autoPushKirim = !it.autoPushKirim) }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .border(0.5.dp, Color(0xFF1E293B)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatCell("Tarik Data", "↓", Color(0xFF60A5FA), Modifier.weight(1f).clickable {
                vm.pullData(mode = "kirim")
            })
            StatDivider()
            StatCell("Update Sheet", antreanKeluar.size.toString(), Color(0xFFCBD5E1), Modifier.weight(1f).clickable {
                showSheet = "ANTREAN"
            })
            StatDivider()
            StatCell("Riwayat", riwayatKeluar.size.toString(), Color(0xFF4ADE80), Modifier.weight(1f).clickable {
                showSheet = "RIWAYAT"
            })
            StatDivider()
            StatCell("Manual", "+", Color(0xFFC084FC), Modifier.weight(1f).clickable {
                showSheet = "MANUAL"
            })
        }

        // Sleek floating status bar
        Surface(
            color = Color(0xFF0F172A),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (camOn && hasCameraPerm) Color(0xFF22C55E) else Color(0xFFFACC15))
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = when {
                        banner != null -> banner.message
                        !hasCameraPerm -> "Izin kamera belum aktif"
                        !camOn -> "Kamera mati, scanner siap"
                        lastCourier.isNotBlank() -> "Scanner aktif · Terakhir: $lastCourier"
                        else -> "Kamera aktif, arahkan ke barcode resi"
                    },
                    color = if (banner?.isError == true) Color(0xFFFCA5A5) else Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (banner != null) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color(0xFF94A3B8), modifier = Modifier.size(14.dp).clickable { vm.dismissBanner() })
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (camOn && hasCameraPerm) {
                BarcodeCameraView(
                    modifier = Modifier.fillMaxSize(),
                    torchEnabled = torchOn,
                    onCodeDetected = { code -> vm.handleScan(code, "KELUAR", fromCamera = true) }
                )
                val scanFlashKirim = vm.scanFlash.collectAsState().value
                val isOnlineKirim = vm.isOnline.collectAsState().value
                MechaLaserOverlay(
                    color = MechaPalette.Green,
                    modeLabel = "KIRIM",
                    isOnline = isOnlineKirim,
                    flashKind = scanFlashKirim?.kind
                )
                MechaScanCompanion(
                    isOnline = isOnlineKirim,
                    flashKind = scanFlashKirim?.kind,
                    flashTitle = scanFlashKirim?.title,
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp, top = 6.dp)
                )
                ScanFlashOverlay(flash = scanFlashKirim)
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!hasCameraPerm) {
                        Button(onClick = onRequestPerm) { Text("Izinkan Kamera") }
                    }
                }
            }
        
            androidx.compose.animation.AnimatedVisibility(
                visible = expandedPanel != null,
                enter = expandVertically(),
                exit = shrinkVertically(),
                modifier = Modifier.fillMaxSize()
            ) {
                val panelKey = expandedPanel
                val accentCol = when (panelKey) {
                    "DICETAK" -> Color(0xFF38BDF8)
                    "SCAN_TODAY" -> Color(0xFF4ADE80)
                    else -> Color(0xFFF87171)
                }
                val (pTitle, pCount, sheetKey) = when (panelKey) {
                    "DICETAK" -> Triple("BELUM DISCAN", dicetakList.size, "DICETAK")
                    "SCAN_TODAY" -> Triple("SCAN HARI INI", scanHariIniList.size, "RIWAYAT")
                    else -> Triple("DIBATALKAN HARI INI", batalHariIniList.size, "BATAL")
                }
                val ctxKirim = LocalContext.current
                var searchQuery by remember(panelKey) { mutableStateOf("") }
                var selectMode by remember(panelKey) { mutableStateOf(false) }
                var selectedIds by remember(panelKey) { mutableStateOf(setOf<String>()) }
                val filteredDicetak = remember(dicetakList, searchQuery) {
                    dicetakList.filter { matchesSmartQuery(searchQuery, it.resi, it.sku, it.variasi, it.toko, it.kurir) }
                }
                val filteredScanToday = remember(scanHariIniList, searchQuery) {
                    scanHariIniList.filter { matchesSmartQuery(searchQuery, it.resi, it.sku, it.variasi, it.toko, it.kurir) }
                }
                val filteredBatal = remember(batalHariIniList, searchQuery) {
                    batalHariIniList.filter { matchesSmartQuery(searchQuery, it.resi, it.sku, it.variasi, it.toko, it.kurir) }
                }
                val activeCount = when (panelKey) {
                    "DICETAK" -> filteredDicetak.size
                    "SCAN_TODAY" -> filteredScanToday.size
                    else -> filteredBatal.size
                }
                val pairs = when (panelKey) {
                    "DICETAK" -> filteredDicetak.map { Triple(it.uid, it.resi, cleanVariasiText(it.sku, it.variasi)) }
                    "SCAN_TODAY" -> filteredScanToday.map { Triple(it.id.toString(), it.resi, cleanVariasiText(it.sku, it.variasi)) }
                    else -> filteredBatal.map { Triple(it.uid, it.resi, cleanVariasiText(it.sku, it.variasi)) }
                }
                val targetPairs = if (selectedIds.isNotEmpty()) pairs.filter { it.first in selectedIds } else pairs
                MechaBevelPanel(
                    accentColor = accentCol,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
                    forceDark = true
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("$pTitle ($activeCount/$pCount)", color = accentCol, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "POPUP",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        expandedPanel = null
                                        showSheet = sheetKey
                                    }
                                )
                                Text(
                                    "TUTUP",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable {
                                        expandedPanel = null
                                        vm.feedback.playHudToggle(settings, false)
                                    }
                                )
                            }
                        }
                        SmartSearchBox(query = searchQuery, onQueryChange = { searchQuery = it })
                        if (pairs.isNotEmpty()) {
                            BulkCopyBar(
                                totalCount = pairs.size,
                                selectedCount = selectedIds.size,
                                selectMode = selectMode,
                                onToggleSelectMode = {
                                    selectMode = !selectMode
                                    if (!selectMode) selectedIds = emptySet()
                                },
                                onSelectAll = { selectedIds = pairs.map { it.first }.toSet() },
                                onClearSelection = { selectedIds = emptySet() },
                                onCopyResi = {
                                    copyToClipboard(ctxKirim, "Resi", targetPairs.joinToString("\n") { it.second })
                                },
                                onCopyVariasi = {
                                    copyToClipboard(ctxKirim, "Variasi", targetPairs.map { it.third }.filter { it.isNotBlank() }.joinToString("\n"))
                                },
                                onCopyBoth = {
                                    copyToClipboard(ctxKirim, "Resi & Variasi", targetPairs.joinToString("\n") { if (it.third.isNotBlank()) "${it.second} ${it.third}" else it.second })
                                }
                            )
                        }
                        if (activeCount == 0) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Tidak ada data cocok.", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                when (panelKey) {
                                    "DICETAK" -> items(filteredDicetak, key = { it.uid }) { p ->
                                        val varText = cleanVariasiText(p.sku, p.variasi)
                                        val qtyNum = p.qty.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                        CompactResiCopyCard(
                                            resi = p.resi,
                                            variasiText = varText,
                                            platform = p.platform,
                                            kurir = p.kurir,
                                            subMeta = if (qtyNum > 1) "ISI $qtyNum" else "",
                                            selectMode = selectMode,
                                            selected = p.uid in selectedIds,
                                            onToggleSelect = { selectedIds = if (p.uid in selectedIds) selectedIds - p.uid else selectedIds + p.uid },
                                            onCopyResi = { copyToClipboard(ctxKirim, "Resi", p.resi) },
                                            onCopyVariasi = { copyToClipboard(ctxKirim, "Variasi", varText) }
                                        )
                                    }
                                    "SCAN_TODAY" -> items(filteredScanToday, key = { it.id }) { s ->
                                        val keyId = s.id.toString()
                                        val varText = cleanVariasiText(s.sku, s.variasi)
                                        CompactResiCopyCard(
                                            resi = s.resi,
                                            variasiText = varText,
                                            platform = s.platform,
                                            kurir = s.kurir,
                                            subMeta = formatTime(s.waktu),
                                            selectMode = selectMode,
                                            selected = keyId in selectedIds,
                                            onToggleSelect = { selectedIds = if (keyId in selectedIds) selectedIds - keyId else selectedIds + keyId },
                                            onCopyResi = { copyToClipboard(ctxKirim, "Resi", s.resi) },
                                            onCopyVariasi = { copyToClipboard(ctxKirim, "Variasi", varText) }
                                        )
                                    }
                                    else -> items(filteredBatal, key = { it.uid }) { p ->
                                        val varText = cleanVariasiText(p.sku, p.variasi)
                                        CompactResiCopyCard(
                                            resi = p.resi,
                                            variasiText = varText,
                                            platform = p.platform,
                                            kurir = p.kurir,
                                            bgColor = Color(0xFF2B1218),
                                            borderColor = Color(0xFFEF4444),
                                            resiColor = Color(0xFFFCA5A5),
                                            selectMode = selectMode,
                                            selected = p.uid in selectedIds,
                                            onToggleSelect = { selectedIds = if (p.uid in selectedIds) selectedIds - p.uid else selectedIds + p.uid },
                                            onCopyResi = { copyToClipboard(ctxKirim, "Resi", p.resi) },
                                            onCopyVariasi = { copyToClipboard(ctxKirim, "Variasi", varText) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (settings.showStatsStrip) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF000000))
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScannerPillBtn("BELUM\nDISCAN", Color(0xFF1D4ED8), dicetakList.size, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "DICETAK") null else "DICETAK"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
                ScannerPillBtn("DIBATALKAN", Color(0xFF991B1B), batalHariIniList.size, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "BATAL") null else "BATAL"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
                ScannerPillBtn("SCAN\nHARI INI", Color(0xFF065F46), scanHariIniList.size, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "SCAN_TODAY") null else "SCAN_TODAY"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
            }
        }
    }

    when (showSheet) {
        "ANTREAN" -> ScanListDialog("UPDATE SHEET (${antreanKeluar.size})", antreanKeluar, { vm.deleteScan(it) }) { showSheet = null }
        "RIWAYAT" -> ScanListDialog("RIWAYAT EKSPEDISI (${riwayatKeluar.size})", riwayatKeluar, { vm.deleteScan(it) }) { showSheet = null }
        "DICETAK" -> SimplePaketDialog("BELUM DISCAN (${dicetakList.size})", dicetakList, returnedResis) { showSheet = null }
        "BATAL" -> SimplePaketDialog("DIBATALKAN (${batalHariIniList.size})", batalList, returnedResis, isBatalFilter = true, seenBatalResis = settings.seenBatalResis) { showSheet = null }
        "MANUAL" -> ManualInputDialog(
            title = "Input Diserahkan ke Ekspedisi",
            value = manualInput,
            onChange = { manualInput = it },
            onSubmit = {
                vm.handleScan(manualInput, "KELUAR", fromCamera = false)
                manualInput = ""
                showSheet = null
            },
            onDismiss = { showSheet = null }
        )
    }
}

@Composable
private fun ScanReturScreen(
    vm: MainViewModel,
    hasCameraPerm: Boolean,
    onRequestPerm: () -> Unit,
    paketList: List<PaketEntity>,
    scanList: List<ScanEntity>,
    settings: AppSettings,
    isSyncing: Boolean,
    lastCourier: String,
    banner: BannerState?,
    onBackHome: () -> Unit,
    onSwitchKirim: () -> Unit
) {
    var camOn by remember { mutableStateOf(true) }
    var torchOn by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf<String?>(null) }
    var manualInput by remember { mutableStateOf("") }
    var expandedPanel by remember { mutableStateOf<String?>(null) } // "RETUR" | "GAGAL" | "BATAL" | null
    BackHandler(enabled = expandedPanel != null) {
        expandedPanel = null
        vm.feedback.playHudToggle(settings, false)
    }

    val returnedResis = remember(scanList) { scanList.filter { it.jenis == "RETUR" }.map { it.resi.uppercase() }.toSet() }
    val batalList = remember(paketList, returnedResis) { paketList.filter { isActiveBatal(it, returnedResis) } }
    val gagalList = remember(paketList, returnedResis) { paketList.filter { it.status == "Gagal Kirim" && !isAlreadyReturned(it, returnedResis) } }
    val returList = remember(paketList, returnedResis) { paketList.filter { it.status == "Retur" && !isAlreadyReturned(it, returnedResis) } }
    val antreanRetur = remember(scanList) { scanList.filter { it.jenis == "RETUR" && !it.synced } }
    val riwayatRetur = remember(scanList) { scanList.filter { it.jenis == "RETUR" } }

    LaunchedEffect(settings.autoPullRetur) {
        while (settings.autoPullRetur) {
            vm.pullData(silent = true, mode = "retur")
            delay(30_000L)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B1120))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            MiniTopBtn("MENU", Color(0xFF1E293B)) { onBackHome() }
            MiniTopBtn("→ KIRIM", Color(0xFF1E293B)) { onSwitchKirim() }
            Text("SCAN RETUR", color = Color(0xFF5EEAD4), fontWeight = FontWeight.ExtraBold, fontSize = 10.5.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            MiniTopBtn(if (camOn) "CAM" else "OFF", if (camOn) Color(0xFF0F766E) else Color(0xFFDC2626)) { camOn = !camOn }
            MiniTopBtn("FLASH", if (torchOn) Color(0xFFD97706) else Color(0xFF1E293B)) { torchOn = !torchOn }
            MiniTopBtn(if (isSyncing) "..." else "PUSH", Color(0xFF2563EB)) { vm.requestPushPending("RETUR") }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B1120))
                .border(0.5.dp, Color(0xFF1E293B))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AutoTogglePill("Auto Tarik", settings.autoPullRetur, Modifier.weight(1f)) {
                vm.updateSettings { it.copy(autoPullRetur = !it.autoPullRetur) }
            }
            AutoTogglePill("Auto Kirim", settings.autoPushRetur, Modifier.weight(1f)) {
                vm.updateSettings { it.copy(autoPushRetur = !it.autoPushRetur) }
            }

        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .border(0.5.dp, Color(0xFF1E293B)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!settings.autoPullRetur) {
                StatCell("Tarik Data", "↓", Color(0xFF60A5FA), Modifier.weight(1f).clickable {
                    vm.pullData(mode = "retur")
                })
                StatDivider()
            }
            StatCell("Update Sheet", antreanRetur.size.toString(), Color(0xFFCBD5E1), Modifier.weight(1f).clickable {
                showSheet = "ANTREAN"
            })
            StatDivider()
            StatCell("Riwayat", riwayatRetur.size.toString(), Color(0xFF4ADE80), Modifier.weight(1f).clickable {
                showSheet = "RIWAYAT"
            })
            StatDivider()
            StatCell("Manual", "+", Color(0xFFC084FC), Modifier.weight(1f).clickable {
                showSheet = "MANUAL"
            })
        }

        Surface(
            color = Color(0xFF0F172A),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (camOn && hasCameraPerm) Color(0xFF14B8A6) else Color(0xFFFACC15))
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = when {
                        banner != null -> banner.message
                        !hasCameraPerm -> "Izin kamera belum aktif"
                        !camOn -> "Kamera mati, scanner retur siap"
                        lastCourier.isNotBlank() -> "Scan Retur aktif · Terakhir: $lastCourier"
                        else -> "Arahkan kamera ke barcode paket retur"
                    },
                    color = if (banner?.isError == true) Color(0xFFFCA5A5) else Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (banner != null) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color(0xFF94A3B8), modifier = Modifier.size(14.dp).clickable { vm.dismissBanner() })
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (camOn && hasCameraPerm) {
                BarcodeCameraView(
                    modifier = Modifier.fillMaxSize(),
                    torchEnabled = torchOn,
                    onCodeDetected = { code -> vm.handleScan(code, "RETUR", fromCamera = true) }
                )
                val scanFlashRetur = vm.scanFlash.collectAsState().value
                val isOnlineRetur = vm.isOnline.collectAsState().value
                MechaLaserOverlay(
                    color = MechaPalette.Cyan,
                    modeLabel = "RETUR",
                    isOnline = isOnlineRetur,
                    flashKind = scanFlashRetur?.kind
                )
                MechaScanCompanion(
                    isOnline = isOnlineRetur,
                    flashKind = scanFlashRetur?.kind,
                    flashTitle = scanFlashRetur?.title,
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp, top = 6.dp)
                )
                ScanFlashOverlay(flash = scanFlashRetur)
            } else {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!hasCameraPerm) Button(onClick = onRequestPerm) { Text("Izinkan Kamera") }
                }
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = expandedPanel != null,
                enter = expandVertically(),
                exit = shrinkVertically(),
                modifier = Modifier.fillMaxSize()
            ) {
                val panelKey = expandedPanel
                val (pTitle, pList, accentCol) = when (panelKey) {
                    "RETUR" -> Triple("RETUR PEMBELI", returList, Color(0xFFFB923C))
                    "GAGAL" -> Triple("GAGAL / RTS", gagalList, Color(0xFFFBBF24))
                    else -> Triple("BATAL SUDAH DISCAN", batalList, Color(0xFFF87171))
                }
                val ctxRetur = LocalContext.current
                var searchQuery by remember(panelKey) { mutableStateOf("") }
                var selectMode by remember(panelKey) { mutableStateOf(false) }
                var selectedIds by remember(panelKey) { mutableStateOf(setOf<String>()) }
                val filteredList = remember(pList, searchQuery) {
                    pList.filter { matchesSmartQuery(searchQuery, it.resi, it.sku, it.variasi, it.toko, it.kurir) }
                }
                val targetList = if (selectedIds.isNotEmpty()) filteredList.filter { it.uid in selectedIds } else filteredList
                MechaBevelPanel(
                    accentColor = accentCol,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
                    forceDark = true
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("$pTitle (${filteredList.size}/${pList.size})", color = accentCol, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("POPUP", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                    expandedPanel = null
                                    showSheet = panelKey
                                })
                                Text("TUTUP", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                    expandedPanel = null
                                    vm.feedback.playHudToggle(settings, false)
                                })
                            }
                        }
                        SmartSearchBox(query = searchQuery, onQueryChange = { searchQuery = it })
                        if (filteredList.isNotEmpty()) {
                            BulkCopyBar(
                                totalCount = filteredList.size,
                                selectedCount = selectedIds.size,
                                selectMode = selectMode,
                                onToggleSelectMode = {
                                    selectMode = !selectMode
                                    if (!selectMode) selectedIds = emptySet()
                                },
                                onSelectAll = { selectedIds = filteredList.map { it.uid }.toSet() },
                                onClearSelection = { selectedIds = emptySet() },
                                onCopyResi = { copyToClipboard(ctxRetur, "Resi", targetList.joinToString("\n") { it.resi }) },
                                onCopyVariasi = { copyToClipboard(ctxRetur, "Variasi", targetList.map { cleanVariasiText(it.sku, it.variasi) }.filter { it.isNotBlank() }.joinToString("\n")) },
                                onCopyBoth = { copyToClipboard(ctxRetur, "Resi & Variasi", targetList.joinToString("\n") { val v = cleanVariasiText(it.sku, it.variasi); if (v.isNotBlank()) "${it.resi} $v" else it.resi }) }
                            )
                        }
                        if (filteredList.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Tidak ada data cocok.", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                items(filteredList, key = { it.uid }) { p ->
                                    val varText = cleanVariasiText(p.sku, p.variasi)
                                    CompactResiCopyCard(
                                        resi = p.resi,
                                        variasiText = varText,
                                        platform = p.platform,
                                        kurir = p.kurir,
                                        selectMode = selectMode,
                                        selected = p.uid in selectedIds,
                                        onToggleSelect = { selectedIds = if (p.uid in selectedIds) selectedIds - p.uid else selectedIds + p.uid },
                                        onCopyResi = { copyToClipboard(ctxRetur, "Resi", p.resi) },
                                        onCopyVariasi = { copyToClipboard(ctxRetur, "Variasi", varText) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (settings.showStatsStrip) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF000000))
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScannerPillBtn("RETUR", Color(0xFFC2410C), returList.size, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "RETUR") null else "RETUR"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
                ScannerPillBtn("GAGAL / RTS", Color(0xFFB45309), gagalList.size, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "GAGAL") null else "GAGAL"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
                ScannerPillBtn("BATAL", Color(0xFF991B1B), batalList.size, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "BATAL") null else "BATAL"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
            }
        }
    }

    when (showSheet) {
        "ANTREAN" -> ScanListDialog("UPDATE SHEET RETUR (${antreanRetur.size})", antreanRetur, { vm.deleteScan(it) }) { showSheet = null }
        "RIWAYAT" -> ScanListDialog("RIWAYAT RETUR (${riwayatRetur.size})", riwayatRetur, { vm.deleteScan(it) }) { showSheet = null }
        "BATAL" -> SimplePaketDialog("BATAL SUDAH DISCAN (${batalList.size})", batalList, returnedResis) { showSheet = null }
        "GAGAL" -> SimplePaketDialog("GAGAL KIRIM / RTS (${gagalList.size})", gagalList, returnedResis) { showSheet = null }
        "RETUR" -> SimplePaketDialog("RETUR PEMBELI (${returList.size})", returList, returnedResis) { showSheet = null }
        "MANUAL" -> ManualInputDialog(
            title = "Input Retur Massal (Tanpa TTS)",
            value = manualInput,
            onChange = { manualInput = it },
            singleLine = false,
            onSubmit = {
                vm.handleManualRetur(manualInput)
                manualInput = ""
                showSheet = null
            },
            onDismiss = { showSheet = null }
        )
    }
}

@Composable
private fun SosScreen(
    vm: MainViewModel,
    hasCameraPerm: Boolean,
    onRequestPerm: () -> Unit,
    paketList: List<PaketEntity>,
    scanList: List<ScanEntity>,
    sosList: List<SosEntity>,
    settings: AppSettings,
    isSyncing: Boolean,
    lastCourier: String,
    banner: BannerState?,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    var camOn by remember { mutableStateOf(true) }
    var torchOn by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf<String?>(null) }
    var expandedPanel by remember { mutableStateOf<String?>(null) } // "DICETAK" | "SOS" | "ANTREAN" | null
    BackHandler(enabled = expandedPanel != null) {
        expandedPanel = null
        vm.feedback.playHudToggle(settings, false)
    }

    val returnedResis = remember(scanList) { scanList.filter { it.jenis == "RETUR" }.map { it.resi.uppercase() }.toSet() }
    val antreanKeluar = remember(scanList) { scanList.filter { it.jenis == "KELUAR" && !it.synced } }
    val queuedKeluarResis = remember(antreanKeluar) { antreanKeluar.map { it.resi.uppercase() }.toSet() }
    val dicetakCount = remember(paketList, queuedKeluarResis) { paketList.count { it.status == "Dicetak" && it.resi.uppercase() !in queuedKeluarResis } }
    val activeBatal = remember(paketList) { paketList.filter { it.status == "Batal" && isBatalTidakDikirim(it) } }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF000000))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF450A0A))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            MiniTopBtn("MENU", Color(0xFF1E293B)) { onBackHome() }
            Text("SRF · SOS", color = Color(0xFFFCA5A5), fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            MiniTopBtn(if (camOn) "CAM ON" else "CAM OFF", if (camOn) Color(0xFF16A34A) else Color(0xFFDC2626)) { camOn = !camOn }
            MiniTopBtn("FLASH", if (torchOn) Color(0xFFD97706) else Color(0xFF1E293B)) { torchOn = !torchOn }
            MiniTopBtn("TARIK", Color(0xFF0284C7)) { vm.pullData(mode = "kirim") }
            MiniTopBtn(if (isSyncing) "..." else "PUSH", Color(0xFF16A34A)) { vm.requestPushPending("KELUAR") }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E1B1B))
                .border(0.5.dp, Color(0xFF7F1D1D)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatCell("Tembak", "⚡", Color(0xFFFBBF24), Modifier.weight(1f).clickable {
                vm.tembakSosKeDicetak()
            })
            StatDivider()
            StatCell("SOS Lokal", sosList.size.toString(), Color(0xFFFCA5A5), Modifier.weight(1f).clickable {
                showSheet = "SOS"
            })
            StatDivider()
            StatCell("Batal (-)", activeBatal.size.toString(), Color(0xFFF87171), Modifier.weight(1f).clickable {
                showSheet = "BATAL"
            })
            StatDivider()
            StatCell("Update Sheet", antreanKeluar.size.toString(), Color(0xFF4ADE80), Modifier.weight(1f).clickable {
                showSheet = "ANTREAN"
            })
        }

        Surface(
            color = Color(0xFF2D1212),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color(0xFF7F1D1D)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                Spacer(Modifier.width(7.dp))
                Text(
                    text = banner?.message ?: "Tahap 1: Scan fisik bebas · Tahap 2: TARIK → TEMBAK",
                    color = Color(0xFFFECACA),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (banner != null) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp).clickable { vm.dismissBanner() })
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (camOn && hasCameraPerm) {
                BarcodeCameraView(
                    modifier = Modifier.fillMaxSize(),
                    torchEnabled = torchOn,
                    onCodeDetected = { code -> vm.addSosResi(code, fromCamera = true) }
                )
                val scanFlashSos = vm.scanFlash.collectAsState().value
                val isOnlineSos = vm.isOnline.collectAsState().value
                MechaLaserOverlay(
                    color = MechaPalette.Red,
                    modeLabel = "SOS OFFLINE",
                    isOnline = isOnlineSos,
                    flashKind = scanFlashSos?.kind
                )
                MechaScanCompanion(
                    isOnline = isOnlineSos,
                    flashKind = scanFlashSos?.kind,
                    flashTitle = scanFlashSos?.title,
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp, top = 6.dp)
                )
                ScanFlashOverlay(flash = scanFlashSos)
            } else {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!hasCameraPerm) Button(onClick = onRequestPerm) { Text("Izinkan Kamera") }
                }
            }
            androidx.compose.animation.AnimatedVisibility(
                visible = expandedPanel != null,
                enter = expandVertically(),
                exit = shrinkVertically(),
                modifier = Modifier.fillMaxSize()
            ) {
                val panelKey = expandedPanel
                val accentCol = when (panelKey) {
                    "DICETAK" -> Color(0xFF38BDF8)
                    "SOS" -> Color(0xFFFCA5A5)
                    else -> Color(0xFF4ADE80)
                }
                val header = when (panelKey) {
                    "DICETAK" -> "BELUM DISCAN ($dicetakCount)"
                    "SOS" -> "SOS LOKAL (${sosList.size})"
                    else -> "UPDATE SHEET (${antreanKeluar.size})"
                }
                val ctxSos = LocalContext.current
                var searchQuery by remember(panelKey) { mutableStateOf("") }
                var selectMode by remember(panelKey) { mutableStateOf(false) }
                var selectedIds by remember(panelKey) { mutableStateOf(setOf<String>()) }
                val filteredSos = remember(sosList, searchQuery) {
                    sosList.filter { matchesSmartQuery(searchQuery, it.resi, it.kurir, it.reason) }
                }
                val filteredAntrean = remember(antreanKeluar, searchQuery) {
                    antreanKeluar.filter { matchesSmartQuery(searchQuery, it.resi, it.sku, it.variasi, it.toko, it.kurir) }
                }
                MechaBevelPanel(
                    accentColor = accentCol,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
                    forceDark = true
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(header, color = accentCol, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                            Text("TUTUP", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                expandedPanel = null
                                vm.feedback.playHudToggle(settings, false)
                            })
                        }
                        when (panelKey) {
                            "SOS" -> {
                                SmartSearchBox(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Cari resi / kurir / keterangan...")
                                if (filteredSos.isNotEmpty()) {
                                    val tgt = if (selectedIds.isNotEmpty()) filteredSos.filter { it.resi in selectedIds } else filteredSos
                                    BulkCopyBar(
                                        totalCount = filteredSos.size,
                                        selectedCount = selectedIds.size,
                                        selectMode = selectMode,
                                        onToggleSelectMode = { selectMode = !selectMode; if (!selectMode) selectedIds = emptySet() },
                                        onSelectAll = { selectedIds = filteredSos.map { it.resi }.toSet() },
                                        onClearSelection = { selectedIds = emptySet() },
                                        onCopyResi = { copyToClipboard(ctxSos, "Resi SOS", tgt.joinToString("\n") { it.resi }) },
                                        onCopyVariasi = {},
                                        onCopyBoth = {},
                                        showVariasi = false
                                    )
                                }
                                if (filteredSos.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Kosong.", color = Color(0xFF94A3B8), fontSize = 12.sp) }
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        items(filteredSos, key = { it.resi }) { item ->
                                            CompactResiCopyCard(
                                                resi = item.resi,
                                                variasiText = "",
                                                platform = item.platform,
                                                kurir = item.kurir,
                                                subMeta = item.reason,
                                                bgColor = if (item.isRed) Color(0xFF2B1218) else Color(0xFF1E293B),
                                                borderColor = if (item.isRed) Color(0xFFEF4444) else Color(0xFF334155),
                                                resiColor = if (item.isRed) Color(0xFFFCA5A5) else Color.White,
                                                selectMode = selectMode,
                                                selected = item.resi in selectedIds,
                                                onToggleSelect = { selectedIds = if (item.resi in selectedIds) selectedIds - item.resi else selectedIds + item.resi },
                                                onCopyResi = { copyToClipboard(ctxSos, "Resi", item.resi) },
                                                onDelete = { vm.deleteSos(item.resi) }
                                            )
                                        }
                                    }
                                }
                            }
                            "ANTREAN" -> {
                                SmartSearchBox(query = searchQuery, onQueryChange = { searchQuery = it })
                                if (filteredAntrean.isNotEmpty()) {
                                    val tgt = if (selectedIds.isNotEmpty()) filteredAntrean.filter { it.id.toString() in selectedIds } else filteredAntrean
                                    BulkCopyBar(
                                        totalCount = filteredAntrean.size,
                                        selectedCount = selectedIds.size,
                                        selectMode = selectMode,
                                        onToggleSelectMode = { selectMode = !selectMode; if (!selectMode) selectedIds = emptySet() },
                                        onSelectAll = { selectedIds = filteredAntrean.map { it.id.toString() }.toSet() },
                                        onClearSelection = { selectedIds = emptySet() },
                                        onCopyResi = { copyToClipboard(ctxSos, "Resi", tgt.joinToString("\n") { it.resi }) },
                                        onCopyVariasi = { copyToClipboard(ctxSos, "Variasi", tgt.map { cleanVariasiText(it.sku, it.variasi) }.filter { it.isNotBlank() }.joinToString("\n")) },
                                        onCopyBoth = { copyToClipboard(ctxSos, "Resi & Variasi", tgt.joinToString("\n") { val v = cleanVariasiText(it.sku, it.variasi); if (v.isNotBlank()) "${it.resi} $v" else it.resi }) }
                                    )
                                }
                                if (filteredAntrean.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Kosong.", color = Color(0xFF94A3B8), fontSize = 12.sp) }
                                } else {
                                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        items(filteredAntrean, key = { it.id }) { s ->
                                            val keyId = s.id.toString()
                                            val varText = cleanVariasiText(s.sku, s.variasi)
                                            CompactResiCopyCard(
                                                resi = s.resi,
                                                variasiText = varText,
                                                platform = s.platform,
                                                kurir = s.kurir,
                                                subMeta = formatTime(s.waktu),
                                                selectMode = selectMode,
                                                selected = keyId in selectedIds,
                                                onToggleSelect = { selectedIds = if (keyId in selectedIds) selectedIds - keyId else selectedIds + keyId },
                                                onCopyResi = { copyToClipboard(ctxSos, "Resi", s.resi) },
                                                onCopyVariasi = { copyToClipboard(ctxSos, "Variasi", varText) }
                                            )
                                        }
                                    }
                                }
                            }
                            else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Ketuk TARIK lalu TEMBAK setelah selesai scan offline.", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        if (settings.showStatsStrip) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF000000))
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScannerPillBtn("BELUM\nDISCAN", Color(0xFF1D4ED8), dicetakCount, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "DICETAK") null else "DICETAK"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
                ScannerPillBtn("SOS\nLOKAL", Color(0xFF7F1D1D), sosList.size, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "SOS") null else "SOS"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
                ScannerPillBtn("UPDATE\nSHEET", Color(0xFF065F46), queuedKeluarResis.size, Modifier.weight(1f)) {
                    val next = if (expandedPanel == "ANTREAN") null else "ANTREAN"
                    expandedPanel = next
                    vm.feedback.playHudToggle(settings, next != null)
                }
            }
        }
    }

    when (showSheet) {
        "SOS" -> SosListDialog(
            sosList = sosList,
            onDelete = { vm.deleteSos(it) },
            onClearAll = { vm.clearSosAll() },
            onCopyRed = {
                val redText = sosList.filter { it.isRed }.joinToString("\n") { it.resi }
                copyToClipboard(context, "SOS Merah", redText)
            },
            onTembak = {
                showSheet = null
                vm.tembakSosKeDicetak()
            },
            onDismiss = { showSheet = null }
        )
        "BATAL" -> SimplePaketDialog("SOS · DIBATALKAN (${activeBatal.size})", activeBatal, returnedResis, isBatalFilter = true, seenBatalResis = settings.seenBatalResis) { showSheet = null }
        "ANTREAN" -> ScanListDialog("SOS · UPDATE SHEET (${antreanKeluar.size})", antreanKeluar, { vm.deleteScan(it) }) { showSheet = null }
    }
}

@Composable
private fun MiniTopBtn(label: String, bg: Color, onClick: () -> Unit) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SosListDialog(
    sosList: List<SosEntity>,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit,
    onCopyRed: () -> Unit,
    onTembak: () -> Unit,
    onDismiss: () -> Unit
) {
    val redCount = sosList.count { it.isRed }
    ScaledDialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = Color(0xFF0F172A),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF7F1D1D)),
            modifier = Modifier.fillMaxWidth(0.95f).heightIn(max = 600.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("DAFTAR SOS LOKAL (${sosList.size})", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    TextButton(onClick = onDismiss) { Text("TUTUP", color = Color(0xFFCBD5E1)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = onTembak, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)), modifier = Modifier.weight(1f)) {
                        Text("TEMBAK", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onCopyRed, enabled = redCount > 0, modifier = Modifier.weight(1f)) {
                        Text("SALIN MERAH ($redCount)", fontSize = 10.sp)
                    }
                    OutlinedButton(onClick = onClearAll) {
                        Text("HAPUS", color = Color(0xFFF87171), fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f, fill = false)) {
                    if (sosList.isEmpty()) {
                        item { Text("Belum ada resi di daftar SOS.", color = Color(0xFF94A3B8), fontSize = 12.sp, modifier = Modifier.padding(14.dp)) }
                    }
                    items(sosList, key = { it.resi }) { item ->
                        Surface(
                            color = if (item.isRed) Color(0xFF450A0A) else Color(0xFF1E293B),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (item.isRed) Color(0xFFEF4444) else Color(0xFF334155)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.resi, color = Color.White, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                                    Text(item.reason, color = if (item.isRed) Color(0xFFFCA5A5) else Color(0xFF94A3B8), fontSize = 10.sp)
                                }
                                CourierPill(item.kurir)
                                IconButton(onClick = { onDelete(item.resi) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScanListDialog(title: String, items: List<ScanEntity>, onDelete: (Long) -> Unit, onDismiss: () -> Unit) {
    var mpFilter by remember { mutableStateOf("ALL") }
    var courierFilter by remember { mutableStateOf("ALL") }
    val couriers = remember(items) { items.map { it.kurir.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val filtered = remember(items, mpFilter, courierFilter) {
        items.filter { s ->
            matchMiniMp(s.platform, mpFilter) && (courierFilter == "ALL" || s.kurir.equals(courierFilter, ignoreCase = true))
        }
    }
    ScaledDialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = Color(0xFF0F172A),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF334155)),
            modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 580.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    TextButton(onClick = onDismiss) { Text("TUTUP", color = Color(0xFFCBD5E1)) }
                }
                if (items.isNotEmpty()) {
                    MiniMpCourierFilters(
                        mpFilter = mpFilter,
                        onMpChange = { mpFilter = it },
                        couriers = couriers,
                        courierFilter = courierFilter,
                        onCourierChange = { courierFilter = it }
                    )
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f, fill = false)) {
                    if (filtered.isEmpty()) {
                        item { Text("Kosong.", color = Color(0xFF94A3B8), fontSize = 12.sp, modifier = Modifier.padding(16.dp)) }
                    }
                    items(filtered, key = { it.id }) { s ->
                        val skuLine = listOf(s.sku, s.variasi).map { it.trim() }.filter { it.isNotBlank() && it != "-" }.joinToString(" · ")
                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                PlatformLogo(s.platform, 18)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.resi, color = Color.White, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (skuLine.isNotBlank()) {
                                        Text(skuLine, color = Color(0xFFCBD5E1), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        text = "${formatTime(s.waktu)} · ${if (s.synced) "Terkirim" else "Antrean"} · ISI ${s.qty}",
                                        color = if (s.synced) Color(0xFF86EFAC) else Color(0xFFFDE047),
                                        fontSize = 9.5.sp
                                    )
                                }
                                CourierPill(s.kurir)
                                IconButton(onClick = { onDelete(s.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMpCourierFilters(
    mpFilter: String,
    onMpChange: (String) -> Unit,
    couriers: List<String>,
    courierFilter: String,
    onCourierChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val selAll = mpFilter == "ALL"
            Surface(
                color = if (selAll) Color(0xFF2563EB) else Color(0xFF1E293B),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (selAll) Color(0xFF60A5FA) else Color(0xFF334155)),
                modifier = Modifier.clickable { onMpChange("ALL") }
            ) {
                Text("Semua", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
            }
            listOf("SP" to "Shopee", "TT" to "TikTok", "LZ" to "Lazada").forEach { (k, platName) ->
                val sel = mpFilter == k
                Surface(
                    color = if (sel) Color(0xFF1D4ED8) else Color(0xFF1E293B),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(if (sel) 1.5.dp else 1.dp, if (sel) Color(0xFF60A5FA) else Color(0xFF334155)),
                    modifier = Modifier.clickable { onMpChange(if (sel) "ALL" else k) }
                ) {
                    Box(modifier = Modifier.padding(4.dp)) {
                        PlatformLogo(platName, sizeDp = 18)
                    }
                }
            }
        }
        if (couriers.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (listOf("ALL") + couriers).forEach { ck ->
                    val sel = courierFilter == ck
                    Surface(
                        color = if (sel) Color(0xFF065F46) else Color(0xFF1E293B),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (sel) Color(0xFF34D399) else Color(0xFF334155)),
                        modifier = Modifier.clickable { onCourierChange(ck) }
                    ) {
                        Text(
                            text = if (ck == "ALL") "Semua Ekspedisi" else ck,
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SimplePaketDialog(
    title: String,
    items: List<PaketEntity>,
    returnedResis: Set<String>,
    isBatalFilter: Boolean = false,
    seenBatalResis: Set<String> = emptySet(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var dateFilter by remember { mutableStateOf(if (isBatalFilter) "HARI_INI" else "SEMUA") }
    var mpFilter by remember { mutableStateOf("ALL") }
    var courierFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var selectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    val couriers = remember(items) { items.map { it.kurir.trim() }.filter { it.isNotBlank() }.distinct().sorted() }
    val filtered = remember(items, dateFilter, mpFilter, courierFilter, isBatalFilter, seenBatalResis, searchQuery) {
        items.filter { p ->
            val okDate = if (!isBatalFilter) true else if (dateFilter == "HARI_INI") isBatalHariIniUnseen(p, seenBatalResis) else isBatalInDateFilter(p, dateFilter)
            okDate && matchMiniMp(p.platform, mpFilter) &&
                (courierFilter == "ALL" || p.kurir.equals(courierFilter, ignoreCase = true)) &&
                matchesSmartQuery(searchQuery, p.resi, p.sku, p.variasi, p.toko, p.kurir)
        }
    }
    val targetList = if (selectedIds.isNotEmpty()) filtered.filter { it.uid in selectedIds } else filtered
    ScaledDialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = Color(0xFF0F172A),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF334155)),
            modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 620.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("$title · ${filtered.size}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    TextButton(onClick = onDismiss) { Text("TUTUP", color = Color(0xFFCBD5E1)) }
                }
                if (isBatalFilter) {
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("HARI_INI" to "Hari Ini", "KEMARIN" to "Kemarin", "7_HARI" to "7 Hari", "SEMUA" to "Semua").forEach { (k, lbl) ->
                            val sel = dateFilter == k
                            Surface(
                                color = if (sel) Color(0xFFDC2626) else Color(0xFF1E293B),
                                shape = RoundedCornerShape(99.dp),
                                border = BorderStroke(1.dp, if (sel) Color(0xFFFCA5A5) else Color(0xFF334155)),
                                modifier = Modifier.clickable { dateFilter = k }
                            ) {
                                Text(lbl, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
                SmartSearchBox(query = searchQuery, onQueryChange = { searchQuery = it })
                if (items.isNotEmpty()) {
                    MiniMpCourierFilters(
                        mpFilter = mpFilter,
                        onMpChange = { mpFilter = it },
                        couriers = couriers,
                        courierFilter = courierFilter,
                        onCourierChange = { courierFilter = it }
                    )
                }
                if (filtered.isNotEmpty()) {
                    BulkCopyBar(
                        totalCount = filtered.size,
                        selectedCount = selectedIds.size,
                        selectMode = selectMode,
                        onToggleSelectMode = { selectMode = !selectMode; if (!selectMode) selectedIds = emptySet() },
                        onSelectAll = { selectedIds = filtered.map { it.uid }.toSet() },
                        onClearSelection = { selectedIds = emptySet() },
                        onCopyResi = { copyToClipboard(context, "Resi", targetList.joinToString("\n") { it.resi }) },
                        onCopyVariasi = { copyToClipboard(context, "Variasi", targetList.map { cleanVariasiText(it.sku, it.variasi) }.filter { it.isNotBlank() }.joinToString("\n")) },
                        onCopyBoth = { copyToClipboard(context, "Resi & Variasi", targetList.joinToString("\n") { val v = cleanVariasiText(it.sku, it.variasi); if (v.isNotBlank()) "${it.resi} $v" else it.resi }) }
                    )
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f, fill = false)) {
                    if (filtered.isEmpty()) {
                        item { Text("Tidak ada paket cocok.", color = Color(0xFF94A3B8), fontSize = 12.sp, modifier = Modifier.padding(16.dp)) }
                    }
                    items(filtered, key = { it.uid }) { p ->
                        val varText = cleanVariasiText(p.sku, p.variasi)
                        val qtyNum = p.qty.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        CompactResiCopyCard(
                            resi = p.resi,
                            variasiText = varText,
                            platform = p.platform,
                            kurir = p.kurir,
                            subMeta = "${p.status.ifBlank { "-" }} · ISI $qtyNum",
                            selectMode = selectMode,
                            selected = p.uid in selectedIds,
                            onToggleSelect = { selectedIds = if (p.uid in selectedIds) selectedIds - p.uid else selectedIds + p.uid },
                            onCopyResi = { copyToClipboard(context, "Resi", p.resi) },
                            onCopyVariasi = { copyToClipboard(context, "Variasi", varText) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualInputDialog(
    title: String,
    value: String,
    onChange: (String) -> Unit,
    singleLine: Boolean = true,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = onChange,
                placeholder = { Text(if (singleLine) "Ketik/tempel nomor resi..." else "Satu resi per baris...") },
                singleLine = singleLine,
                minLines = if (singleLine) 1 else 4,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { Button(onClick = onSubmit) { Text("PROSES") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun SyncConfigDialog(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var dev by remember { mutableStateOf(settings.deviceName) }
    var url by remember { mutableStateOf(settings.appUrl) }
    var key by remember { mutableStateOf(settings.apiKey) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pengaturan Sinkronisasi", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = dev, onValueChange = { dev = it }, label = { Text("Nama HP") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL Web App (/exec)") }, singleLine = false, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("API Key (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Saat URL /exec disimpan & online, data akan otomatis ditarik.", color = Color(0xFF94A3B8), fontSize = 11.sp)
            }
        },
        confirmButton = { Button(onClick = { onSave(dev, url, key) }) { Text("SIMPAN & TARIK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun SettingScreen(
    vm: MainViewModel,
    settings: AppSettings,
    paketList: List<PaketEntity>,
    scanList: List<ScanEntity>,
    isOnline: Boolean,
    isDark: Boolean,
    onOpenSync: () -> Unit
) {
    val context = LocalContext.current
    var subPage by remember { mutableStateOf("MAIN") } // MAIN | TAMPILAN | SUARA | PERINGATAN | KURIR | MARKETPLACE | DATA
    var pickTarget by remember { mutableStateOf<String?>(null) }
    var confirmAction by remember { mutableStateOf<String?>(null) } // CACHE | RESET

    BackHandler(enabled = subPage != "MAIN") {
        subPage = "MAIN"
    }

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val name = getFileDisplayName(context, uri)
            when (val target = pickTarget) {
                "GATE" -> vm.updateSettings { it.copy(gateAudioUri = uri.toString(), gateAudioName = name) }
                "PANEL_OPEN" -> vm.updateSettings { it.copy(panelOpenAudioUri = uri.toString(), panelOpenAudioName = name) }
                "PANEL_CLOSE" -> vm.updateSettings { it.copy(panelCloseAudioUri = uri.toString(), panelCloseAudioName = name) }
                "OK" -> vm.updateSettings { it.copy(soundMode = "FILE", okAudioUri = uri.toString(), okAudioName = name) }
                "DUP" -> vm.updateSettings { it.copy(soundMode = "FILE", dupAudioUri = uri.toString(), dupAudioName = name) }
                else -> if (target != null && target.startsWith("COURIER:")) {
                    val courier = target.removePrefix("COURIER:")
                    vm.updateSettings {
                        it.copy(
                            courierAudioUris = it.courierAudioUris + (courier to uri.toString()),
                            courierAudioNames = it.courierAudioNames + (courier to name)
                        )
                    }
                }
            }
        }
    }

    val accent = MaterialTheme.colorScheme.primary
    val cardBg = MaterialTheme.colorScheme.surface
    val cardBorder = if (isDark) Color(0xFF25324B) else Color(0xFFE2E8F0)
    val dividerCol = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
    val iconBg = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
    val titleCol = MaterialTheme.colorScheme.onSurface
    val subCol = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val pendingCount = remember(scanList) { scanList.count { !it.synced } }
    val failedSyncCount = remember(scanList) { scanList.count { !it.synced && it.syncError.isNotBlank() } }
    val cacheKb = remember(paketList, scanList) { ((paketList.size * 380L) + (scanList.size * 220L)) / 1024L }
    val cacheLabel = if (cacheKb >= 1024L) String.format(Locale.US, "%.1f MB", cacheKb / 1024.0) else "$cacheKb KB"
    val activeMpCount = listOf(settings.allowShopee, settings.allowTikTok, settings.allowLazada).count { it }

    val pageTitle = when (subPage) {
        "TAMPILAN" -> "Tampilan"
        "SUARA" -> "Suara Scanner & Volume"
        "PERINGATAN" -> "Peringatan & Validasi"
        "KURIR" -> "Suara Notifikasi Ekspedisi"
        "MARKETPLACE" -> "Filter Marketplace"
        "DATA" -> "Sinkronisasi & Cache"
        else -> "Pengaturan SRF V4"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-header row
        Surface(color = cardBg, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (subPage != "MAIN") {
                    Surface(
                        color = iconBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { subPage = "MAIN" }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("‹", color = titleCol, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = pageTitle,
                    color = titleCol,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (subPage) {
                "MAIN" -> {
                    item { SettingsSectionLabel("PERSONAL", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            SettingsNavRow("🎨", "Tampilan", "${settings.themeMode} · ${settings.accentColor} · Skala ${settings.uiScalePercent}%", iconBg, titleCol, subCol) { subPage = "TAMPILAN" }
                            SettingsDivider(dividerCol)
                            SettingsNavRow("🔊", "Suara Scanner & Volume", "Vol ${settings.soundVolume}% · Audio robot opsional", iconBg, titleCol, subCol) { subPage = "SUARA" }
                            SettingsDivider(dividerCol)
                            SettingsNavRow("🛡", "Peringatan & Validasi", "Double scan, batal, retur, isi > 1", iconBg, titleCol, subCol) { subPage = "PERINGATAN" }
                            SettingsDivider(dividerCol)
                            SettingsNavRow("🚚", "Suara Notifikasi Ekspedisi", "12 kurir dan pilihan suara", iconBg, titleCol, subCol) { subPage = "KURIR" }
                            SettingsDivider(dividerCol)
                            SettingsNavRow("🏪", "Filter Marketplace", "$activeMpCount/3 aktif (Shopee, TikTok, Lazada)", iconBg, titleCol, subCol) { subPage = "MARKETPLACE" }
                        }
                    }
                    item { SettingsSectionLabel("GUDANG & DATA", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { subPage = "DATA" }
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(iconBg),
                                    contentAlignment = Alignment.Center
                                ) { Text("🔄", fontSize = 18.sp) }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Sinkronisasi & Cache", color = titleCol, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${paketList.size} resi · $pendingCount antrean · $cacheLabel", color = subCol, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Surface(
                                    color = if (isOnline) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                                    shape = RoundedCornerShape(99.dp)
                                ) {
                                    Text(
                                        text = if (isOnline) "Online" else "Offline",
                                        color = if (isOnline) Color(0xFF15803D) else Color(0xFFB91C1C),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    item { SettingsSectionLabel("TENTANG APLIKASI", subCol) }
                    item {
                        val (realVerName, realVerCode) = remember { getAppVersionInfo(context) }
                        val aboutText = "SRF V4 - Scan Resi Flow\nVersi: v$realVerName ($realVerCode)\nPerangkat: ${settings.deviceName}\nCache lokal: ${paketList.size} resi ($cacheLabel)\nStatus: ${if (isOnline) "Online" else "Offline"}"
                        SettingsGroupCard(cardBg, cardBorder) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        copyToClipboard(context, "Tentang SRF V4 SE", aboutText)
                                        Toast.makeText(context, "Info aplikasi disalin", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("SRF V4 - Scan Resi Flow", color = titleCol, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    Text("Salin", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("Versi: v$realVerName ($realVerCode)", color = subCol, fontSize = 12.sp)
                                Text("Perangkat: ${settings.deviceName}", color = subCol, fontSize = 12.sp)
                                Text("Cache lokal: ${paketList.size} resi ($cacheLabel)", color = subCol, fontSize = 12.sp)
                                Text("Status: ${if (isOnline) "Online" else "Offline"}", color = if (isOnline) Color(0xFF16A34A) else Color(0xFFDC2626), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                "TAMPILAN" -> {
                    item { SettingsSectionLabel("VISUAL APLIKASI", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Tema Aplikasi", color = titleCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Light" to "Light", "Dark" to "Dark", "System" to "Sistem").forEach { (key, lbl) ->
                                        SegmentedPill(lbl, settings.themeMode == key, accent, isDark, Modifier.weight(1f)) {
                                            vm.updateSettings { it.copy(themeMode = key) }
                                        }
                                    }
                                }
                            }
                            SettingsDivider(dividerCol)
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Warna Aksen", color = titleCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SegmentedPill("Biru", settings.accentColor == "Biru", Color(0xFF2563EB), isDark, Modifier.weight(1f)) {
                                        vm.updateSettings { it.copy(accentColor = "Biru") }
                                    }
                                    SegmentedPill("Hijau", settings.accentColor == "Hijau", Color(0xFF16A34A), isDark, Modifier.weight(1f)) {
                                        vm.updateSettings { it.copy(accentColor = "Hijau") }
                                    }
                                }
                            }
                            SettingsDivider(dividerCol)
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Skala UI (Tampilan & Huruf)", color = titleCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = accent.copy(alpha = 0.16f), shape = RoundedCornerShape(99.dp)) {
                                            Text("${settings.uiScalePercent}%", color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                        if (settings.uiScalePercent != 100) {
                                            Text(
                                                "Reset 100%",
                                                color = subCol,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.clickable { vm.updateSettings { it.copy(uiScalePercent = 100) } }
                                            )
                                        }
                                    }
                                }
                                Slider(
                                    value = settings.uiScalePercent.toFloat().coerceIn(65f, 125f),
                                    onValueChange = { v ->
                                        val snapped = (kotlin.math.round(v / 5f) * 5f).toInt().coerceIn(65, 125)
                                        vm.updateSettings { it.copy(uiScalePercent = snapped) }
                                    },
                                    valueRange = 65f..125f,
                                    steps = 11
                                )
                            }
                            SettingsDivider(dividerCol)
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                SwitchRow("Tampilan Angka Statistik di Scanner", settings.showStatsStrip) { v ->
                                    vm.updateSettings { it.copy(showStatsStrip = v) }
                                }
                            }
                        }
                    }
                    item {
                        SettingsSectionLabel("PRATINJAU STRIP SCANNER", subCol)
                        if (settings.showStatsStrip) {
                            Surface(
                                color = cardBg,
                                border = BorderStroke(1.dp, cardBorder),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatCell("Belum Discan", "34", if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7), Modifier.weight(1f))
                                    StatDivider()
                                    StatCell("Batal", "4", if (isDark) Color(0xFFF87171) else Color(0xFFDC2626), Modifier.weight(1f))
                                    StatDivider()
                                    StatCell("Belum", "22", if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706), Modifier.weight(1f))
                                }
                            }
                        } else {
                            SettingsGroupCard(cardBg, cardBorder) {
                                Text("Angka statistik disembunyikan (tampilan fokus kamera).", color = subCol, fontSize = 12.sp, modifier = Modifier.padding(14.dp))
                            }
                        }
                    }
                }

                "SUARA" -> {
                    item { SettingsSectionLabel("UTAMA & VOLUME", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                SwitchRow("Suara Scanner Utama", settings.soundEnabled) { v -> vm.updateSettings { it.copy(soundEnabled = v) } }
                            }
                            SettingsDivider(dividerCol)
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Volume Utama", color = titleCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${settings.soundVolume}%", color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                                Slider(
                                    value = settings.soundVolume.toFloat(),
                                    onValueChange = { v -> vm.updateSettings { it.copy(soundVolume = v.toInt()) } },
                                    valueRange = 0f..100f
                                )
                            }
                        }
                    }
                    item { SettingsSectionLabel("AUDIO ROBOT HUD (OPSIONAL)", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            data class HudSlot(val key: String, val label: String, val enabled: Boolean, val fileName: String, val uri: String)
                            val slots = listOf(
                                HudSlot("GATE", "Pintu Robot (Boot)", settings.gateAudioEnabled, settings.gateAudioName, settings.gateAudioUri),
                                HudSlot("PANEL_OPEN", "Panel Turun (Buka)", settings.panelOpenAudioEnabled, settings.panelOpenAudioName, settings.panelOpenAudioUri),
                                HudSlot("PANEL_CLOSE", "Panel Naik (Tutup)", settings.panelCloseAudioEnabled, settings.panelCloseAudioName, settings.panelCloseAudioUri)
                            )
                            slots.forEachIndexed { idx, slot ->
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(slot.label, color = if (slot.enabled) titleCol else subCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(
                                                if (!slot.enabled) "Nonaktif" else slot.fileName.ifBlank { "Default sintetis" },
                                                color = subCol,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Switch(
                                            checked = slot.enabled,
                                            onCheckedChange = { v ->
                                                when (slot.key) {
                                                    "GATE" -> vm.updateSettings { it.copy(gateAudioEnabled = v) }
                                                    "PANEL_OPEN" -> vm.updateSettings { it.copy(panelOpenAudioEnabled = v) }
                                                    else -> vm.updateSettings { it.copy(panelCloseAudioEnabled = v) }
                                                }
                                            }
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { pickTarget = slot.key; audioPicker.launch(arrayOf("audio/*")) },
                                            enabled = slot.enabled,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Pilih MP3", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            enabled = slot.enabled,
                                            onClick = {
                                                when (slot.key) {
                                                    "GATE" -> vm.feedback.playGateIntro(settings)
                                                    "PANEL_OPEN" -> vm.feedback.playHudToggle(settings, true)
                                                    else -> vm.feedback.playHudToggle(settings, false)
                                                }
                                            }
                                        ) {
                                            Text("Tes", fontSize = 11.sp)
                                        }
                                        if (slot.uri.isNotBlank()) {
                                            TextButton(onClick = {
                                                when (slot.key) {
                                                    "GATE" -> vm.updateSettings { it.copy(gateAudioUri = "", gateAudioName = "") }
                                                    "PANEL_OPEN" -> vm.updateSettings { it.copy(panelOpenAudioUri = "", panelOpenAudioName = "") }
                                                    else -> vm.updateSettings { it.copy(panelCloseAudioUri = "", panelCloseAudioName = "") }
                                                }
                                            }) {
                                                Text("Reset", color = Color(0xFFEF4444), fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                                if (idx < slots.lastIndex) SettingsDivider(dividerCol)
                            }
                        }
                    }
                }

                "PERINGATAN" -> {
                    item { SettingsSectionLabel("VALIDASI & KALIMAT TTS", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SwitchRow("Aktifkan Alert Paket Isi > 1", settings.multiQtyAlertEnabled) { v -> vm.updateSettings { it.copy(multiQtyAlertEnabled = v) } }
                                TtsTemplateRow("Isi > 1", settings.multiQtyTtsTemplate, { t -> vm.updateSettings { it.copy(multiQtyTtsTemplate = t) } }) {
                                    vm.feedback.playMultiQtyWarning(settings, "J&T", 2)
                                }
                                TtsTemplateRow("Batal", settings.batalTtsTemplate, { t -> vm.updateSettings { it.copy(batalTtsTemplate = t) } }) {
                                    vm.feedback.playBatalWarning(settings)
                                }
                                TtsTemplateRow("Double Scan", settings.doubleScanTtsTemplate, { t -> vm.updateSettings { it.copy(doubleScanTtsTemplate = t) } }) {
                                    vm.feedback.playDoubleScanWarning(settings)
                                }
                                TtsTemplateRow("Retur Batal", settings.returBatalTtsTemplate, { t -> vm.updateSettings { it.copy(returBatalTtsTemplate = t) } }) {
                                    vm.feedback.playReturWarning(settings, "Batal", "J&T", 1, "SKU", "")
                                }
                                TtsTemplateRow("Retur RTS/Gagal", settings.returRtsTtsTemplate, { t -> vm.updateSettings { it.copy(returRtsTtsTemplate = t) } }) {
                                    vm.feedback.playReturWarning(settings, "Gagal Kirim", "SPX", 1, "SKU", "")
                                }
                                TtsTemplateRow("Retur Pembeli", settings.returPembeliTtsTemplate, { t -> vm.updateSettings { it.copy(returPembeliTtsTemplate = t) } }) {
                                    vm.feedback.playReturWarning(settings, "Retur", "JNE", 1, "SKU", "")
                                }
                            }
                        }
                    }
                }

                "KURIR" -> {
                    item { SettingsSectionLabel("12 EKSPEDISI", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SwitchRow("Aktifkan Notif Ekspedisi", settings.courierSoundEnabled) { v -> vm.updateSettings { it.copy(courierSoundEnabled = v) } }
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("BEEP_TTS", "TTS", "FREQ", "FILE").forEach { m ->
                                        FilterChip(selected = settings.courierSoundMode == m, onClick = { vm.updateSettings { it.copy(courierSoundMode = m) } }, label = { Text(m, fontSize = 11.sp) })
                                    }
                                }
                                SUPPORTED_COURIERS.forEach { courier ->
                                    val spoken = settings.courierSpoken[courier] ?: DEFAULT_COURIER_SPOKEN[courier].orEmpty()
                                    val fileName = settings.courierAudioNames[courier].orEmpty()
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CourierPill(courier)
                                        OutlinedTextField(
                                            value = spoken,
                                            onValueChange = { txt -> vm.updateSettings { it.copy(courierSpoken = it.courierSpoken + (courier to txt)) } },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (settings.courierSoundMode == "FILE") {
                                            OutlinedButton(onClick = { pickTarget = "COURIER:$courier"; audioPicker.launch(arrayOf("audio/*")) }) {
                                                Text(fileName.ifBlank { "File" }, fontSize = 9.sp)
                                            }
                                        }
                                        TextButton(onClick = { vm.feedback.testCourier(settings, courier) }) { Text("Tes", fontSize = 11.sp) }
                                    }
                                }
                            }
                        }
                    }
                }

                "MARKETPLACE" -> {
                    item { SettingsSectionLabel("PILIH MARKETPLACE AKTIF", subCol) }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MarketplaceProCard("Shopee", R.drawable.logo_shopee, settings.allowShopee, cardBg, cardBorder, titleCol) { v -> vm.updateSettings { it.copy(allowShopee = v) } }
                            MarketplaceProCard("TikTok Shop", R.drawable.logo_tiktok, settings.allowTikTok, cardBg, cardBorder, titleCol) { v -> vm.updateSettings { it.copy(allowTikTok = v) } }
                            MarketplaceProCard("Lazada", R.drawable.logo_lazada, settings.allowLazada, cardBg, cardBorder, titleCol) { v -> vm.updateSettings { it.copy(allowLazada = v) } }
                        }
                    }
                    item { SettingsSectionLabel("ATURAN TAMBAHAN", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                SwitchRow("Tolak marketplace tidak dikenal", settings.filterBlockUnknown) { v -> vm.updateSettings { it.copy(filterBlockUnknown = v) } }
                            }
                            SettingsDivider(dividerCol)
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                SwitchRow("Terapkan filter juga di Scan Retur", settings.filterApplyRetur) { v -> vm.updateSettings { it.copy(filterApplyRetur = v) } }
                            }
                        }
                    }
                }

                "DATA" -> {
                    item { SettingsSectionLabel("RINGKASAN GUDANG", subCol) }
                    item {
                        val copyDataBlock = "Perangkat: ${settings.deviceName}\nStatus: ${if (isOnline) "Online" else "Offline"}\nResi Tersimpan: ${paketList.size}\nAntrean Lokal: $pendingCount\nGagal Sinkron: $failedSyncCount\nKapasitas Cache: $cacheLabel"
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SettingsKpiCard("Resi Tersimpan", paketList.size.toString(), accent, cardBg, cardBorder, subCol, Modifier.weight(1f).clickable {
                                    copyToClipboard(context, "Resi Tersimpan", paketList.size.toString())
                                    Toast.makeText(context, "Disalin: ${paketList.size}", Toast.LENGTH_SHORT).show()
                                })
                                SettingsKpiCard("Antrean Lokal", pendingCount.toString(), Color(0xFFD97706), cardBg, cardBorder, subCol, Modifier.weight(1f).clickable {
                                    copyToClipboard(context, "Antrean Lokal", pendingCount.toString())
                                    Toast.makeText(context, "Disalin: $pendingCount", Toast.LENGTH_SHORT).show()
                                })
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SettingsKpiCard("Gagal Sinkron", failedSyncCount.toString(), Color(0xFFDC2626), cardBg, cardBorder, subCol, Modifier.weight(1f).clickable {
                                    copyToClipboard(context, "Gagal Sinkron", failedSyncCount.toString())
                                    Toast.makeText(context, "Disalin: $failedSyncCount", Toast.LENGTH_SHORT).show()
                                })
                                SettingsKpiCard("Kapasitas Cache", cacheLabel, titleCol, cardBg, cardBorder, subCol, Modifier.weight(1f).clickable {
                                    copyToClipboard(context, "Kapasitas Cache", cacheLabel)
                                    Toast.makeText(context, "Disalin: $cacheLabel", Toast.LENGTH_SHORT).show()
                                })
                            }
                            OutlinedButton(
                                onClick = {
                                    copyToClipboard(context, "Ringkasan Data SRF V4 SE", copyDataBlock)
                                    Toast.makeText(context, "Semua ringkasan data disalin", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Salin Semua Data (Tap KPI untuk satuan)", color = accent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    item { SettingsSectionLabel("KONEKSI & SINKRONISASI", subCol) }
                    item {
                        SettingsGroupCard(cardBg, cardBorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Status Koneksi", color = titleCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Perangkat: ${settings.deviceName}", color = subCol, fontSize = 11.sp)
                                }
                                Surface(color = if (isOnline) Color(0xFFDCFCE7) else Color(0xFFFEE2E2), shape = RoundedCornerShape(99.dp)) {
                                    Text(
                                        text = if (isOnline) "Online" else "Offline",
                                        color = if (isOnline) Color(0xFF15803D) else Color(0xFFB91C1C),
                                        fontWeight = FontWeight.Bold, fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            SettingsDivider(dividerCol)
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                                SwitchRow("Sinkronisasi Otomatis", settings.autoSyncEnabled) { v -> vm.updateSettings { it.copy(autoSyncEnabled = v) } }
                            }
                            SettingsDivider(dividerCol)
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                                SwitchRow("Tarik Data Otomatis (saat buka)", settings.autoPullOnOpen) { v -> vm.updateSettings { it.copy(autoPullOnOpen = v) } }
                            }
                            SettingsDivider(dividerCol)
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                                SwitchRow("Kirim Antrean Otomatis (saat online)", settings.autoPushOnOnline) { v -> vm.updateSettings { it.copy(autoPushOnOnline = v) } }
                            }
                            SettingsDivider(dividerCol)
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Interval Sinkronisasi", color = titleCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(1, 5, 15, 30).forEach { m ->
                                        SegmentedPill("$m mnt", settings.syncIntervalMinutes == m, accent, isDark, Modifier.weight(1f)) {
                                            vm.updateSettings { it.copy(syncIntervalMinutes = m) }
                                        }
                                    }
                                }
                            }
                            SettingsDivider(dividerCol)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Terakhir Sinkronisasi", color = titleCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(settings.lastUpdated, color = subCol, fontSize = 11.sp)
                                }
                                Button(onClick = { vm.pullData() }) { Text("↓ Tarik", fontSize = 11.sp) }
                            }
                        }
                    }
                    item { SettingsSectionLabel("PEMELIHARAAN", subCol) }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onOpenSync, modifier = Modifier.fillMaxWidth()) { Text("Atur URL /exec & Nama HP") }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { confirmAction = "CACHE" }, modifier = Modifier.weight(1f)) {
                                    Text("Bersihkan Cache", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { confirmAction = "RESET" },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Reset Data Lokal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmAction != null) {
        val isReset = confirmAction == "RESET"
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            containerColor = cardBg,
            title = { Text(if (isReset) "Reset Data Lokal?" else "Bersihkan Cache?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = if (isReset) "Semua cache paket (${paketList.size}), antrean ($pendingCount), dan daftar SOS akan dihapus permanen."
                    else "Cache paket (${paketList.size} resi) akan dihapus. Antrean scan belum terkirim tetap aman.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isReset) vm.resetAllLocalData() else vm.clearPaketCache()
                        confirmAction = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isReset) Color(0xFFDC2626) else accent)
                ) { Text(if (isReset) "Ya, Reset" else "Ya, Bersihkan") }
            },
            dismissButton = { TextButton(onClick = { confirmAction = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun SettingsSectionLabel(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.6.sp,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsGroupCard(bg: Color, border: Color, content: @Composable () -> Unit) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsDivider(color: Color) {
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(color))
}

@Composable
private fun SettingsNavRow(
    emoji: String,
    title: String,
    sub: String,
    iconBg: Color,
    titleCol: Color,
    subCol: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(iconBg),
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 18.sp) }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = titleCol, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(sub, color = subCol, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text("›", color = subCol, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SegmentedPill(
    label: String,
    selected: Boolean,
    activeColor: Color,
    isDark: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) activeColor else if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) activeColor else if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp)) {
            Text(
                text = label,
                color = if (selected) Color.White else if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SoundTestRow(title: String, sub: String, titleCol: Color, subCol: Color, onTest: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = titleCol, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(sub, color = subCol, fontSize = 11.sp)
        }
        TextButton(onClick = onTest) { Text("Tes", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
    }
}

@Composable
private fun MarketplaceProCard(
    label: String,
    logoRes: Int,
    checked: Boolean,
    cardBg: Color,
    cardBorder: Color,
    titleCol: Color,
    onChange: (Boolean) -> Unit
) {
    Surface(
        color = cardBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(logoRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = titleCol, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = if (checked) "Aktif" else "Nonaktif",
                    color = if (checked) Color(0xFF16A34A) else Color(0xFFDC2626),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

@Composable
private fun SettingsKpiCard(
    label: String,
    value: String,
    valueColor: Color,
    cardBg: Color,
    cardBorder: Color,
    subCol: Color,
    modifier: Modifier
) {
    Surface(
        color = cardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, color = subCol, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Spacer(Modifier.height(3.dp))
            Text(value, color = valueColor, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun TtsTemplateRow(label: String, value: String, onChange: (String) -> Unit, onTest: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text(label, fontSize = 10.sp) },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onTest) { Text("Tes", fontSize = 11.sp) }
    }
}

@Composable
private fun ScanFlashOverlay(flash: ScanFlashState?) {
    if (flash == null) return
    val accent = when (flash.kind) {
        "ERROR" -> MechaPalette.Red
        "WARN" -> MechaPalette.Amber
        "RETUR" -> MechaPalette.Cyan
        else -> MechaPalette.Green
    }
    val robotMode = when (flash.kind) {
        "ERROR" -> "IDLE"
        else -> "HOME"
    }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xEB050B14),
            shape = chamferedShape(14.dp),
            border = BorderStroke(2.5.dp, accent),
            shadowElevation = 14.dp,
            modifier = Modifier.padding(horizontal = 22.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MechaRobotAvatar(
                    isOnline = flash.kind != "ERROR",
                    mode = robotMode,
                    sizeDp = 76.dp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = flash.title,
                    color = accent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = flash.resi,
                    color = Color(0xFFFEF08A),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (flash.sub.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = flash.sub,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun GlobalPopupHost(
    popup: AppPopup,
    onDismiss: () -> Unit,
    onPullNow: () -> Unit,
    onConfirmPush: (String?) -> Unit,
    onCopyText: (String, String) -> Unit,
    onConfirmMultiQty: () -> Unit,
    onDeferMultiQty: () -> Unit
) {
    when (popup) {
        is AppPopup.NoData -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF1E293B),
            title = { Text("BELUM ADA DATA!", color = Color(0xFFFDE047), fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    text = if (popup.source == "SOS") "Klik TARIK dulu agar data Dicetak tersedia sebelum TEMBAK." else "Data paket lokal masih kosong. Klik TARIK dulu sebelum Scan Kirim.",
                    color = Color.White, fontSize = 13.sp
                )
            },
            confirmButton = { Button(onClick = onPullNow) { Text("↓ TARIK SEKARANG") } },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Tutup", color = Color(0xFFCBD5E1)) } }
        )
        is AppPopup.BatalWarning -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF7F1D1D),
            title = { Text("PAKET DIBATALKAN!", color = Color.White, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(popup.resi, color = Color(0xFFFDE047), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("${popup.kurir} · ${popup.toko}", color = Color(0xFFFECACA), fontSize = 12.sp)
                    Text("${popup.sku} ${popup.variasi}".trim(), color = Color.White, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("TARIK PAKETNYA, JANGAN DIKIRIM!", color = Color(0xFFFDE047), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            },
            confirmButton = { Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Color.White)) { Text("OK, TARIK", color = Color(0xFF7F1D1D), fontWeight = FontWeight.Bold) } }
        )
        is AppPopup.MultiQtyWarning -> AlertDialog(
            onDismissRequest = onDeferMultiQty,
            containerColor = Color(0xFF78350F),
            title = { Text("CEK ISI PAKET (${popup.qtyNum} PCS)", color = Color(0xFFFDE047), fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Belum masuk ke sheet / antrean. Cek dulu isi paketnya:", color = Color(0xFFFDE68A), fontSize = 12.sp)
                    Text(popup.resi, color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${popup.kurir} · ${popup.toko}", color = Color(0xFFFDE68A), fontSize = 12.sp)
                    Text("${popup.sku} ${popup.variasi}".trim(), color = Color.White, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmMultiQty,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("LANJUT (MASUK SHEET)", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDeferMultiQty) {
                    Text("TUNDA DULU", color = Color(0xFFFDE047), fontWeight = FontWeight.Bold)
                }
            }
        )
        is AppPopup.DoubleScanWarning -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF7C2D12),
            title = { Text("DOUBLE SCAN!", color = Color(0xFFFED7AA), fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(popup.resi, color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Sudah discan (${popup.jenis}) pukul ${popup.prevTime}", color = Color(0xFFFED7AA), fontSize = 12.sp)
                }
            },
            confirmButton = { Button(onClick = onDismiss) { Text("OK") } }
        )
        is AppPopup.BlockedMarketplace -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF7F1D1D),
            title = { Text("FILTER MARKETPLACE", color = Color.White, fontWeight = FontWeight.ExtraBold) },
            text = { Text("${popup.reason}\nResi: ${popup.resi}", color = Color(0xFFFECACA), fontSize = 13.sp) },
            confirmButton = { Button(onClick = onDismiss) { Text("OK") } }
        )
        is AppPopup.ReturCheck -> {
            val st = popup.statusLabel.lowercase()
            val bg = when {
                st.contains("batal") -> Color(0xFF7F1D1D)
                st.contains("gagal") || st.contains("rts") -> Color(0xFF78350F)
                else -> Color(0xFF134E4A)
            }
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = bg,
                title = { Text("RETUR: ${popup.statusLabel.uppercase()}", color = Color.White, fontWeight = FontWeight.ExtraBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(popup.resi, color = Color(0xFFFDE047), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${popup.kurir} · ${popup.platform} · ISI ${popup.qtyNum}", color = Color.White, fontSize = 12.sp)
                        if (popup.sku.isNotBlank() || popup.variasi.isNotBlank()) {
                            Text("${popup.sku} ${popup.variasi}".trim(), color = Color(0xFFE2E8F0), fontSize = 12.sp)
                        }
                        if (popup.tgl.isNotBlank()) Text("Tanggal: ${popup.tgl}", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                    }
                },
                confirmButton = { Button(onClick = onDismiss) { Text("OK") } }
            )
        }
        is AppPopup.TembakResult -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF0F172A),
            title = { Text("HASIL TEMBAK SOS", color = Color.White, fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Sukses masuk Antrean: ${popup.matched.size}", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Gagal / Merah (tetap di SOS): ${popup.failed.size}", color = Color(0xFFF87171), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (popup.failed.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        popup.failed.take(15).forEach { f ->
                            Text("• ${f.resi} (${f.reason})", color = Color(0xFFFECACA), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            },
            confirmButton = {
                if (popup.failed.isNotEmpty()) {
                    Button(onClick = { onCopyText("SOS Gagal", popup.failed.joinToString("\n") { it.resi }) }) {
                        Text("SALIN MERAH")
                    }
                } else {
                    Button(onClick = onDismiss) { Text("OK") }
                }
            },
            dismissButton = { if (popup.failed.isNotEmpty()) TextButton(onClick = onDismiss) { Text("Tutup") } }
        )
        is AppPopup.SosEmpty -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Daftar SOS Kosong", fontWeight = FontWeight.Bold) },
            text = { Text(popup.message, fontSize = 13.sp) },
            confirmButton = { Button(onClick = onDismiss) { Text("OK") } }
        )
        is AppPopup.PushConfirm -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF0F172A),
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = { Text("KONFIRMASI KIRIM DATA", color = Color(0xFF38BDF8), fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${popup.count} resi siap dikirim",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Kategori: ${popup.label} · Data akan masuk ke Google Sheet.",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { onConfirmPush(popup.jenisFilter) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) { Text("KIRIM ${popup.count} RESI", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = Color(0xFFCBD5E1)) } }
        )
        is AppPopup.PushResult -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = if (popup.isError) Color(0xFF7F1D1D) else Color(0xFF14532D),
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = {
                Text(
                    text = if (popup.isError) "KIRIM GAGAL" else "TERKIRIM! ✓",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = if (popup.isError) popup.message else "${popup.sentCount} resi (${popup.jenisLabel}) berhasil masuk ke Google Sheet!",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text("OK", color = if (popup.isError) Color(0xFF7F1D1D) else Color(0xFF14532D), fontWeight = FontWeight.Bold)
                }
            }
        )
        is AppPopup.ManualReturResult -> AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF0F172A),
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = { Text("Hasil Retur Manual", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Berhasil: ${popup.okCount}", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold)
                    Text("Gagal: ${popup.failed.size}", color = Color(0xFFF87171), fontWeight = FontWeight.Bold)
                    popup.failed.take(15).forEach { f ->
                        Text("• ${f.resi} (${f.reason})", color = Color(0xFFFECACA), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            },
            confirmButton = {
                if (popup.failed.isNotEmpty()) {
                    Button(onClick = { onCopyText("Retur Gagal", popup.failed.joinToString("\n") { it.resi }) }) {
                        Text("SALIN GAGAL")
                    }
                } else {
                    Button(onClick = onDismiss) { Text("OK") }
                }
            },
            dismissButton = { if (popup.failed.isNotEmpty()) TextButton(onClick = onDismiss) { Text("Tutup") } }
        )
    }
}


private fun inHomePeriod(rawTanggal: String, period: String): Boolean {
    if (period == "SEMUA") return true
    val ms = parseHomeDateMillis(rawTanggal) ?: return false
    val calNow = java.util.Calendar.getInstance()
    val calItem = java.util.Calendar.getInstance().apply { timeInMillis = ms }
    return when (period) {
        "HARI" -> calNow.get(java.util.Calendar.YEAR) == calItem.get(java.util.Calendar.YEAR) &&
            calNow.get(java.util.Calendar.DAY_OF_YEAR) == calItem.get(java.util.Calendar.DAY_OF_YEAR)
        "MINGGU" -> {
            val start = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
                add(java.util.Calendar.DAY_OF_YEAR, -6)
            }.timeInMillis
            ms >= start
        }
        "BULAN" -> calNow.get(java.util.Calendar.YEAR) == calItem.get(java.util.Calendar.YEAR) &&
            calNow.get(java.util.Calendar.MONTH) == calItem.get(java.util.Calendar.MONTH)
        else -> true
    }
}

private fun parseHomeDateMillis(raw: String): Long? {
    val s = raw.trim()
    if (s.isEmpty()) return null
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy-MM-dd",
        "dd/MM/yyyy HH:mm:ss",
        "dd/MM/yyyy HH:mm",
        "dd/MM/yyyy",
        "dd MMM yyyy HH:mm:ss",
        "dd MMM yyyy HH:mm",
        "dd MMM yyyy"
    )
    for (p in patterns) {
        try {
            val sdf = java.text.SimpleDateFormat(p, java.util.Locale.US)
            if (p.endsWith("'Z'")) sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
            val d = sdf.parse(s)
            if (d != null) return d.time
        } catch (_: Exception) {
        }
    }
    return null
}
