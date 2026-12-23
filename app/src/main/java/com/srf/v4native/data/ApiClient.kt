package com.srf.v4native.data

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

class ApiClient {
    private val gson = Gson()
    private val textPlainMedia = "text/plain; charset=UTF-8".toMediaType()
    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    // Exact real GAS contract: POST { kunci, aksi: "ambil_scanner", hari, semua }
    suspend fun pullPaketData(
        appUrl: String,
        apiKey: String,
        hari: Int = 0,
        semua: Boolean = true,
        mode: String? = null
    ): ApiResult<List<PaketEntity>> = withContext(Dispatchers.IO) {
        val url = appUrl.trim()
        if (!url.contains("/exec")) return@withContext ApiResult.Error("URL /exec belum diatur di Setting (ikon ⚙).")
        val payload = mutableMapOf<String, Any>(
            "kunci" to apiKey.trim(),
            "aksi" to "ambil_scanner",
            "hari" to hari,
            "semua" to semua
        )
        if (!mode.isNullOrBlank()) {
            payload["mode"] = mode
        }
        try {
            val req = Request.Builder()
                .url(url)
                .post(gson.toJson(payload).toRequestBody(textPlainMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    return@withContext ApiResult.Error("HTTP ${res.code}: ${body.take(120)}")
                }
                val trimmed = body.trim()
                val root = runCatching { JsonParser.parseString(trimmed) }.getOrNull()
                    ?: return@withContext ApiResult.Error("Respons bukan JSON valid (${res.code}).")
                if (root.isJsonObject && root.asJsonObject.str("status").equals("error", ignoreCase = true)) {
                    val msg = root.asJsonObject.str("message", "error", "pesan", "msg").ifBlank { "Ditolak server" }
                    return@withContext ApiResult.Error(msg)
                }
                ApiResult.Success(parsePaketResponse(root))
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal tarik data: ${e.localizedMessage ?: "error"}")
        }
    }

    // Exact real GAS contract: POST { kunci, aksi: "scan", items: [{ resi, jenis, waktu, perangkat }] }
    suspend fun pushScans(
        appUrl: String,
        apiKey: String,
        deviceName: String,
        items: List<ScanEntity>
    ): ApiResult<String> = withContext(Dispatchers.IO) {
        val url = appUrl.trim()
        if (!url.contains("/exec")) return@withContext ApiResult.Error("URL /exec belum diatur di Setting (ikon ⚙).")
        if (items.isEmpty()) return@withContext ApiResult.Success("Antrean kosong.")

        val isoFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val payload = mapOf(
            "kunci" to apiKey.trim(),
            "aksi" to "scan",
            "items" to items.take(200).map {
                mapOf(
                    "resi" to it.resi,
                    "jenis" to it.jenis,
                    "waktu" to isoFmt.format(Date(it.waktu)),
                    "perangkat" to deviceName.trim().ifBlank { "HP-PACKING" }
                )
            }
        )
        try {
            val req = Request.Builder()
                .url(url)
                .post(gson.toJson(payload).toRequestBody(textPlainMedia))
                .build()
            client.newCall(req).execute().use { res ->
                val text = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    return@withContext ApiResult.Error("HTTP ${res.code}: ${text.take(120)}")
                }
                val obj = runCatching { JsonParser.parseString(text.trim()).asJsonObject }.getOrNull()
                if (obj != null && obj.str("status").equals("error", ignoreCase = true)) {
                    val msg = obj.str("message", "error", "pesan", "msg").ifBlank { "Ditolak server" }
                    return@withContext ApiResult.Error(msg)
                }
                ApiResult.Success(text.take(100).ifBlank { "Terkirim" })
            }
        } catch (e: Exception) {
            ApiResult.Error("Gagal kirim: ${e.localizedMessage ?: "error"}")
        }
    }

    private fun parsePaketResponse(root: JsonElement): List<PaketEntity> {
        val map = LinkedHashMap<String, PaketEntity>()

        fun addFromArray(arr: JsonElement?, defaultStatus: String) {
            if (arr == null || !arr.isJsonArray) return
            arr.asJsonArray.forEach { el ->
                if (!el.isJsonObject) return@forEach
                val obj = el.asJsonObject
                val resi = obj.str("resi", "noResi", "no_resi", "orderId", "idPesanan", "tracking", "awb", "kode")
                    .trim().uppercase()
                if (resi.isBlank()) return@forEach
                val statusRaw = obj.str("status", "statusPesanan", "statusAsal", "statusPaket", "kategori")
                val finalStatus = defaultStatus.ifBlank { mapStatus(statusRaw) }
                if (finalStatus.isBlank()) return@forEach
                val uid = "$finalStatus|$resi"
                if (map.containsKey(uid)) return@forEach

                val toko = obj.str("toko", "namaToko", "nama_toko", "store", "shop")
                val rawPlat = obj.str("platform", "ch", "channel", "marketplace", "sumber")
                val rawKurir = obj.str("ekspedisi", "kurir", "courier", "shipping", "jasaKirim", "carrier", "logistik")
                val warna = obj.str("warna")
                val size = obj.str("size")
                val varCombined = listOf(warna, size).filter { it.isNotBlank() }.joinToString(" / ")
                    .ifBlank { obj.str("variasi", "variant", "warnaSize") }
                val fisik = obj.str("konfirmasiFisik", "konfirmasi_fisik", "statusFisik", "status_fisik", "konfirmasi", "fisik", "kolomK", "kolom_k", "Konfirmasi Fisik")

                map[uid] = PaketEntity(
                    uid = uid,
                    resi = resi,
                    orderId = obj.str("orderId", "idPesanan"),
                    status = finalStatus,
                    sku = obj.str("sku", "kodeProduk", "productSku"),
                    variasi = varCombined,
                    qty = obj.str("qty", "jumlah", "quantity").ifBlank { "1" },
                    toko = toko,
                    platform = detectPlatform(rawPlat, toko, resi),
                    kurir = detectCourier(rawKurir, resi),
                    tanggal = obj.str("tglUpdate", "tanggal", "waktuRetur", "tglBatal", "tanggalBatal", "waktuKeluar", "waktuPrint", "tgl"),
                    alasan = obj.str("alasan", "ket", "keterangan", "catatan"),
                    konfirmasiFisik = fisik
                )
            }
        }

        when {
            root.isJsonArray -> addFromArray(root, "")
            root.isJsonObject -> {
                val obj = root.asJsonObject
                addFromArray(obj.get("belumDicetak"), "Dicetak")
                addFromArray(obj.get("dicetak"), "Dicetak")
                addFromArray(obj.get("keluarHariIni"), "Keluar")
                addFromArray(obj.get("keluar"), "Keluar")
                addFromArray(obj.get("transit"), "Transit")
                addFromArray(obj.get("terkirim"), "Terkirim")
                addFromArray(obj.get("selesai"), "Selesai")
                addFromArray(obj.get("batal"), "Batal")
                addFromArray(obj.get("gagal"), "Gagal Kirim")
                addFromArray(obj.get("rts"), "Gagal Kirim")
                addFromArray(obj.get("returPembeli"), "Retur")
                addFromArray(obj.get("retur"), "Retur")
                addFromArray(obj.get("paket"), "")
            }
        }
        return map.values.toList()
    }

    private fun JsonObject.str(vararg keys: String): String {
        for (k in keys) {
            val el = get(k)
            if (el != null && !el.isJsonNull) {
                val s = runCatching { el.asString.trim() }.getOrDefault("")
                if (s.isNotEmpty() && !s.equals("undefined", ignoreCase = true) && !s.equals("null", ignoreCase = true)) {
                    return s
                }
            }
        }
        return ""
    }
}

fun mapStatus(raw: String): String {
    val s = raw.trim().lowercase()
    return when {
        s.isEmpty() -> ""
        s.contains("batal") || s.contains("cancel") -> "Batal"
        s.contains("gagal") || s.contains("rts") || s.contains("failed") -> "Gagal Kirim"
        s.contains("retur") || s.contains("return") -> "Retur"
        s.contains("selesai") || s.contains("complete") -> "Selesai"
        s.contains("terkirim") || s.contains("delivered") -> "Terkirim"
        s.contains("transit") -> "Transit"
        s.contains("keluar") || s.contains("diserahkan") -> "Keluar"
        s.contains("dicetak") || s.contains("cetak") || s.contains("siap kirim") -> "Dicetak"
        else -> ""
    }
}

fun detectPlatform(rawPlatform: String, toko: String = "", resi: String = ""): String {
    val p = rawPlatform.trim().lowercase()
    when {
        p.contains("shopee") || p.contains("spx") || p == "shp" -> return "Shopee"
        p.contains("tiktok") || p.contains("tokopedia") || p == "tt" || p == "tok" -> return "TikTok"
        p.contains("lazada") || p.contains("lex") || p == "lz" || p == "lzd" -> return "Lazada"
    }
    val t = toko.trim().lowercase()
    when {
        t.contains("shopee") -> return "Shopee"
        t.contains("tiktok") || t.contains("tokopedia") -> return "TikTok"
        t.contains("lazada") -> return "Lazada"
    }
    val r = resi.trim().uppercase()
    return when {
        r.startsWith("SPX") -> "Shopee"
        r.startsWith("LXAD") || r.startsWith("LEX") || r.startsWith("LZD") || r.startsWith("JZ") -> "Lazada"
        r.startsWith("TT") || r.startsWith("JY") -> "TikTok"
        else -> rawPlatform.trim()
    }
}

fun detectCourier(rawCourier: String, resi: String = ""): String {
    val c = rawCourier.trim().lowercase()
    when {
        c.contains("spx") || c.contains("shopee xpress") || c.contains("shopee express") -> return "SPX"
        c.contains("j&t") || c.contains("jnt") || c.contains("j t") -> return "J&T"
        c.contains("jne") -> return "JNE"
        c.contains("lex") || c.contains("lazada express") || c.contains("lzd") -> return "LEX ID"
        c.contains("lion") -> return "Lion Parcel"
        c.contains("paxel") -> return "Paxel"
        c.contains("id express") || c.contains("idx") || c.contains("ids") -> return "ID Express"
        c.contains("sicepat") || c.contains("si cepat") || c.contains("scp") -> return "SiCepat"
        c.contains("anteraja") || c.contains("anter aja") || c.contains("ant") -> return "Anteraja"
        c.contains("ninja") -> return "Ninja"
        c.contains("pos") -> return "Pos"
    }
    val r = resi.trim().uppercase()
    return when {
        r.startsWith("SPX") -> "SPX"
        r.startsWith("JT") || r.startsWith("JP") || r.startsWith("JX") || r.startsWith("JY") || r.startsWith("JZ") || r.startsWith("JS") -> "J&T"
        r.startsWith("JNE") || r.startsWith("TGR") -> "JNE"
        r.startsWith("LXAD") || r.startsWith("LEX") || r.startsWith("LZD") -> "LEX ID"
        r.startsWith("IDE") || r.startsWith("IDS") -> "ID Express"
        r.startsWith("NVID") || r.startsWith("NLID") || r.startsWith("NINJA") -> "Ninja"
        r.startsWith("SICEPAT") -> "SiCepat"
        r.startsWith("1000") && r.length >= 13 -> "Anteraja"
        r.matches(Regex("^00\\d{10}$")) -> "SiCepat"
        else -> rawCourier.trim().ifBlank { "Lainnya" }
    }
}
