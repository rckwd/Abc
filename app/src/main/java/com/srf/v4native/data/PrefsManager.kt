package com.srf.v4native.data

import android.content.Context

val SUPPORTED_COURIERS = listOf(
    "SPX", "J&T", "JNE", "LEX ID", "Lion Parcel", "Paxel",
    "ID Express", "SiCepat", "Anteraja", "Ninja", "Pos", "Lainnya"
)

val DEFAULT_COURIER_SPOKEN = mapOf(
    "SPX" to "es pe eks",
    "J&T" to "je en te",
    "JNE" to "je en e",
    "LEX ID" to "lex aidi",
    "Lion Parcel" to "lion parcel",
    "Paxel" to "paxel",
    "ID Express" to "ai di ekspres",
    "SiCepat" to "si cepat",
    "Anteraja" to "anter aja",
    "Ninja" to "ninja",
    "Pos" to "pos",
    "Lainnya" to "ekspedisi tidak di kenal"
)

data class AppSettings(
    val appUrl: String = "",
    val apiKey: String = "",
    val deviceName: String = "HP-PACKING",
    val lastUpdated: String = "-",
    val themeMode: String = "Dark", // "Light", "Dark", "System"
    val accentColor: String = "Biru", // "Biru", "Hijau"
    val fontScaleMode: String = "Normal", // legacy
    val uiScalePercent: Int = 100, // 65..125 (density + fontScale)
    val showStatsStrip: Boolean = true,
    val vibrateIntensity: String = "Sedang", // "Rendah", "Sedang", "Tinggi"
    val autoSyncEnabled: Boolean = true,
    val autoPullOnOpen: Boolean = true,
    val autoPushOnOnline: Boolean = false,
    val autoPullKirim: Boolean = false,
    val autoPushKirim: Boolean = false,
    val autoPullRetur: Boolean = false,
    val autoPushRetur: Boolean = false,
    val syncIntervalMinutes: Int = 5,
    val soundEnabled: Boolean = true,
    val soundVolume: Int = 85, // 0..100
    val soundMode: String = "FREQ", // "FREQ" atau "FILE"
    val okFreqHz: Int = 1800,
    val okDurationMs: Int = 120,
    val dupFreqHz: Int = 420,
    val dupDurationMs: Int = 280,
    val okAudioUri: String = "",
    val okAudioName: String = "",
    val dupAudioUri: String = "",
    val dupAudioName: String = "",
    // Audio HUD / Robot opsional (pilih MP3 manual, 0 file ditanam di APK)
    val gateAudioEnabled: Boolean = true,
    val gateAudioUri: String = "",
    val gateAudioName: String = "",
    val panelOpenAudioEnabled: Boolean = true,
    val panelOpenAudioUri: String = "",
    val panelOpenAudioName: String = "",
    val panelCloseAudioEnabled: Boolean = true,
    val panelCloseAudioUri: String = "",
    val panelCloseAudioName: String = "",
    // Resi batal yang sudah pernah discan/ditolak (biar list Batal Hari Ini bersih)
    val seenBatalResis: Set<String> = emptySet(),
    // Peringatan & Template TTS Editable
    val multiQtyAlertEnabled: Boolean = true,
    val multiQtyTtsTemplate: String = "cek {kurir} berisi {qty}",
    val batalTtsTemplate: String = "paket dibatalkan, tarik paketnya",
    val doubleScanTtsTemplate: String = "resi sudah discan",
    val returBatalTtsTemplate: String = "paket batal sudah kembali, cek isi paket",
    val returRtsTtsTemplate: String = "paket er te es sudah diterima, cek isi paket",
    val returPembeliTtsTemplate: String = "paket retur sudah diterima, cek isi paket",
    // Notifikasi Suara Ekspedisi (12 ekspedisi config.js)
    val courierSoundEnabled: Boolean = true,
    val courierSoundMode: String = "BEEP_TTS", // "TTS", "FREQ", "BEEP_TTS", "FILE"
    val courierSpoken: Map<String, String> = DEFAULT_COURIER_SPOKEN,
    val courierAudioUris: Map<String, String> = emptyMap(),
    val courierAudioNames: Map<String, String> = emptyMap(),
    val vibrateEnabled: Boolean = true,
    val allowShopee: Boolean = true,
    val allowTikTok: Boolean = true,
    val allowLazada: Boolean = true,
    val filterBlockUnknown: Boolean = false,
    val filterApplyRetur: Boolean = false,
    val emergencyMode: Boolean = false
)

class PrefsManager(context: Context) {
    private val prefs = context.getSharedPreferences("srf_v4_native_prefs", Context.MODE_PRIVATE)

    private fun courierKey(c: String): String =
        c.lowercase().replace(" ", "_").replace("&", "n")

    fun load(): AppSettings {
        val uris = mutableMapOf<String, String>()
        val names = mutableMapOf<String, String>()
        val spoken = mutableMapOf<String, String>()
        SUPPORTED_COURIERS.forEach { c ->
            val key = courierKey(c)
            val u = prefs.getString("courier_uri_$key", "") ?: ""
            val n = prefs.getString("courier_name_$key", "") ?: ""
            val sp = prefs.getString("courier_spoken_$key", DEFAULT_COURIER_SPOKEN[c].orEmpty()) ?: ""
            if (u.isNotBlank()) uris[c] = u
            if (n.isNotBlank()) names[c] = n
            spoken[c] = sp.ifBlank { DEFAULT_COURIER_SPOKEN[c].orEmpty() }
        }
        return AppSettings(
            appUrl = prefs.getString("app_url", "") ?: "",
            apiKey = prefs.getString("api_key", "") ?: "",
            deviceName = prefs.getString("device_name", "HP-PACKING") ?: "HP-PACKING",
            lastUpdated = prefs.getString("last_updated", "-") ?: "-",
            themeMode = prefs.getString("theme_mode_se", "Dark") ?: "Dark",
            accentColor = prefs.getString("accent_color", "Biru") ?: "Biru",
            fontScaleMode = prefs.getString("font_scale_mode", "Normal") ?: "Normal",
            uiScalePercent = prefs.getInt("ui_scale_percent", 100).coerceIn(65, 125),
            showStatsStrip = prefs.getBoolean("show_stats_strip", true),
            vibrateIntensity = prefs.getString("vibrate_intensity", "Sedang") ?: "Sedang",
            autoSyncEnabled = prefs.getBoolean("auto_sync_enabled", true),
            autoPullOnOpen = prefs.getBoolean("auto_pull_on_open", true),
            autoPushOnOnline = prefs.getBoolean("auto_push_on_online", false),
            autoPullKirim = prefs.getBoolean("auto_pull_kirim", false),
            autoPushKirim = prefs.getBoolean("auto_push_kirim", false),
            autoPullRetur = prefs.getBoolean("auto_pull_retur", false),
            autoPushRetur = prefs.getBoolean("auto_push_retur", false),
            syncIntervalMinutes = prefs.getInt("sync_interval_minutes", 5).coerceIn(1, 60),
            soundEnabled = prefs.getBoolean("sound_enabled", true),
            soundVolume = prefs.getInt("sound_volume", 85).coerceIn(0, 100),
            soundMode = prefs.getString("sound_mode", "FREQ") ?: "FREQ",
            okFreqHz = prefs.getInt("ok_freq_hz", 1800).coerceIn(400, 3500),
            okDurationMs = prefs.getInt("ok_duration_ms", 120).coerceIn(50, 500),
            dupFreqHz = prefs.getInt("dup_freq_hz", 420).coerceIn(150, 1200),
            dupDurationMs = prefs.getInt("dup_duration_ms", 280).coerceIn(80, 800),
            okAudioUri = prefs.getString("ok_audio_uri", "") ?: "",
            okAudioName = prefs.getString("ok_audio_name", "") ?: "",
            dupAudioUri = prefs.getString("dup_audio_uri", "") ?: "",
            dupAudioName = prefs.getString("dup_audio_name", "") ?: "",
            gateAudioEnabled = prefs.getBoolean("gate_audio_enabled", true),
            gateAudioUri = prefs.getString("gate_audio_uri", "") ?: "",
            gateAudioName = prefs.getString("gate_audio_name", "") ?: "",
            panelOpenAudioEnabled = prefs.getBoolean("panel_open_audio_enabled", true),
            panelOpenAudioUri = prefs.getString("panel_open_audio_uri", "") ?: "",
            panelOpenAudioName = prefs.getString("panel_open_audio_name", "") ?: "",
            panelCloseAudioEnabled = prefs.getBoolean("panel_close_audio_enabled", true),
            panelCloseAudioUri = prefs.getString("panel_close_audio_uri", "") ?: "",
            panelCloseAudioName = prefs.getString("panel_close_audio_name", "") ?: "",
            seenBatalResis = (prefs.getStringSet("seen_batal_resis", emptySet()) ?: emptySet()).toSet(),
            multiQtyAlertEnabled = prefs.getBoolean("multi_qty_alert_enabled", true),
            multiQtyTtsTemplate = prefs.getString("multi_qty_tts", "cek {kurir} berisi {qty}") ?: "cek {kurir} berisi {qty}",
            batalTtsTemplate = prefs.getString("batal_tts", "paket dibatalkan, tarik paketnya") ?: "paket dibatalkan, tarik paketnya",
            doubleScanTtsTemplate = prefs.getString("double_scan_tts", "resi sudah discan") ?: "resi sudah discan",
            returBatalTtsTemplate = prefs.getString("retur_batal_tts", "paket batal sudah kembali, cek isi paket") ?: "paket batal sudah kembali, cek isi paket",
            returRtsTtsTemplate = prefs.getString("retur_rts_tts", "paket er te es sudah diterima, cek isi paket") ?: "paket er te es sudah diterima, cek isi paket",
            returPembeliTtsTemplate = prefs.getString("retur_pembeli_tts", "paket retur sudah diterima, cek isi paket") ?: "paket retur sudah diterima, cek isi paket",
            courierSoundEnabled = prefs.getBoolean("courier_sound_enabled", true),
            courierSoundMode = prefs.getString("courier_sound_mode", "BEEP_TTS") ?: "BEEP_TTS",
            courierSpoken = spoken,
            courierAudioUris = uris,
            courierAudioNames = names,
            vibrateEnabled = prefs.getBoolean("vibrate_enabled", true),
            allowShopee = prefs.getBoolean("allow_shopee", true),
            allowTikTok = prefs.getBoolean("allow_tiktok", true),
            allowLazada = prefs.getBoolean("allow_lazada", true),
            filterBlockUnknown = prefs.getBoolean("filter_block_unknown", false),
            filterApplyRetur = prefs.getBoolean("filter_apply_retur", false),
            emergencyMode = prefs.getBoolean("emergency_mode", false)
        )
    }

    fun save(s: AppSettings) {
        val ed = prefs.edit()
            .putString("app_url", s.appUrl.trim())
            .putString("api_key", s.apiKey.trim())
            .putString("device_name", s.deviceName.trim().ifEmpty { "HP-PACKING" })
            .putString("last_updated", s.lastUpdated)
            .putString("theme_mode_se", s.themeMode)
            .putString("accent_color", s.accentColor)
            .putString("font_scale_mode", s.fontScaleMode)
            .putInt("ui_scale_percent", s.uiScalePercent.coerceIn(65, 125))
            .putBoolean("show_stats_strip", s.showStatsStrip)
            .putString("vibrate_intensity", s.vibrateIntensity)
            .putBoolean("auto_sync_enabled", s.autoSyncEnabled)
            .putBoolean("auto_pull_on_open", s.autoPullOnOpen)
            .putBoolean("auto_push_on_online", s.autoPushOnOnline)
            .putBoolean("auto_pull_kirim", s.autoPullKirim)
            .putBoolean("auto_push_kirim", s.autoPushKirim)
            .putBoolean("auto_pull_retur", s.autoPullRetur)
            .putBoolean("auto_push_retur", s.autoPushRetur)
            .putInt("sync_interval_minutes", s.syncIntervalMinutes.coerceIn(1, 60))
            .putBoolean("sound_enabled", s.soundEnabled)
            .putInt("sound_volume", s.soundVolume.coerceIn(0, 100))
            .putString("sound_mode", s.soundMode)
            .putInt("ok_freq_hz", s.okFreqHz.coerceIn(400, 3500))
            .putInt("ok_duration_ms", s.okDurationMs.coerceIn(50, 500))
            .putInt("dup_freq_hz", s.dupFreqHz.coerceIn(150, 1200))
            .putInt("dup_duration_ms", s.dupDurationMs.coerceIn(80, 800))
            .putString("ok_audio_uri", s.okAudioUri)
            .putString("ok_audio_name", s.okAudioName)
            .putString("dup_audio_uri", s.dupAudioUri)
            .putString("dup_audio_name", s.dupAudioName)
            .putBoolean("gate_audio_enabled", s.gateAudioEnabled)
            .putString("gate_audio_uri", s.gateAudioUri)
            .putString("gate_audio_name", s.gateAudioName)
            .putBoolean("panel_open_audio_enabled", s.panelOpenAudioEnabled)
            .putString("panel_open_audio_uri", s.panelOpenAudioUri)
            .putString("panel_open_audio_name", s.panelOpenAudioName)
            .putBoolean("panel_close_audio_enabled", s.panelCloseAudioEnabled)
            .putString("panel_close_audio_uri", s.panelCloseAudioUri)
            .putString("panel_close_audio_name", s.panelCloseAudioName)
            .putStringSet("seen_batal_resis", s.seenBatalResis)
            .putBoolean("multi_qty_alert_enabled", s.multiQtyAlertEnabled)
            .putString("multi_qty_tts", s.multiQtyTtsTemplate)
            .putString("batal_tts", s.batalTtsTemplate)
            .putString("double_scan_tts", s.doubleScanTtsTemplate)
            .putString("retur_batal_tts", s.returBatalTtsTemplate)
            .putString("retur_rts_tts", s.returRtsTtsTemplate)
            .putString("retur_pembeli_tts", s.returPembeliTtsTemplate)
            .putBoolean("courier_sound_enabled", s.courierSoundEnabled)
            .putString("courier_sound_mode", s.courierSoundMode)
            .putBoolean("vibrate_enabled", s.vibrateEnabled)
            .putBoolean("allow_shopee", s.allowShopee)
            .putBoolean("allow_tiktok", s.allowTikTok)
            .putBoolean("allow_lazada", s.allowLazada)
            .putBoolean("filter_block_unknown", s.filterBlockUnknown)
            .putBoolean("filter_apply_retur", s.filterApplyRetur)
            .putBoolean("emergency_mode", s.emergencyMode)

        SUPPORTED_COURIERS.forEach { c ->
            val key = courierKey(c)
            ed.putString("courier_uri_$key", s.courierAudioUris[c].orEmpty())
            ed.putString("courier_name_$key", s.courierAudioNames[c].orEmpty())
            ed.putString("courier_spoken_$key", s.courierSpoken[c].orEmpty().ifBlank { DEFAULT_COURIER_SPOKEN[c].orEmpty() })
        }
        ed.apply()
    }
}
