package com.srf.v4native.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import com.srf.v4native.data.AppSettings
import com.srf.v4native.data.DEFAULT_COURIER_SPOKEN
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

class FeedbackHelper(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val mainHandler = Handler(Looper.getMainLooper())

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("id", "ID"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val fbRes = tts?.setLanguage(Locale.getDefault())
                    ttsReady = fbRes != TextToSpeech.LANG_MISSING_DATA && fbRes != TextToSpeech.LANG_NOT_SUPPORTED
                } else {
                    ttsReady = true
                }
            }
        }
    }

    private fun courierFreq(courier: String): Int = when (courier) {
        "SPX" -> 2200
        "J&T" -> 1350
        "JNE" -> 980
        "LEX ID" -> 760
        "Lion Parcel" -> 1650
        "Paxel" -> 2000
        "ID Express" -> 1550
        "SiCepat" -> 1750
        "Anteraja" -> 2600
        "Ninja" -> 1150
        "Pos" -> 880
        else -> 1800
    }

    fun spokenForCourier(settings: AppSettings, courier: String): String {
        val custom = settings.courierSpoken[courier].orEmpty().trim()
        if (custom.isNotBlank()) return custom
        return DEFAULT_COURIER_SPOKEN[courier] ?: courier.ifBlank { "berhasil" }
    }

    fun playOk(settings: AppSettings, courier: String = "") {
        if (!settings.soundEnabled) return
        val hasCourier = courier.isNotBlank()
        if (settings.courierSoundEnabled && hasCourier) {
            when (settings.courierSoundMode) {
                "FILE" -> {
                    val uri = settings.courierAudioUris[courier].orEmpty()
                    if (uri.isNotBlank() && playUri(uri, settings.soundVolume)) return
                    playFrequency(courierFreq(courier), settings.okDurationMs, settings.soundVolume)
                }
                "FREQ" -> playFrequency(courierFreq(courier), settings.okDurationMs + 50, settings.soundVolume)
                "BEEP_TTS" -> {
                    playBaseOk(settings)
                    mainHandler.postDelayed({ speak(spokenForCourier(settings, courier), settings.soundVolume) }, 160L)
                }
                else -> speak(spokenForCourier(settings, courier), settings.soundVolume)
            }
            return
        }
        playBaseOk(settings)
    }

    fun playNeutralOk(settings: AppSettings) {
        if (!settings.soundEnabled) return
        playBaseOk(settings)
    }

    fun playPushSuccess(settings: AppSettings, count: Int) {
        if (!settings.soundEnabled) return
        playFrequency(1600, 95, settings.soundVolume)
        mainHandler.postDelayed({ playFrequency(2100, 120, settings.soundVolume) }, 115L)
        mainHandler.postDelayed({
            speak("$count resi berhasil dikirim", settings.soundVolume)
        }, 250L)
    }

    fun playTembakResult(settings: AppSettings, matched: Int, failed: Int) {
        if (!settings.soundEnabled) return
        if (matched > 0) playBaseOk(settings) else playDuplicate(settings)
        mainHandler.postDelayed({
            speak("sukses $matched, gagal $failed", settings.soundVolume)
        }, 180L)
    }

    fun playBaseOk(settings: AppSettings) {
        if (!settings.soundEnabled) return
        if (settings.soundMode == "FILE" && settings.okAudioUri.isNotBlank()) {
            val played = playUri(settings.okAudioUri, settings.soundVolume)
            if (!played) playFrequency(settings.okFreqHz, settings.okDurationMs, settings.soundVolume)
        } else {
            playFrequency(settings.okFreqHz, settings.okDurationMs, settings.soundVolume)
        }
    }

    fun playDuplicate(settings: AppSettings) {
        if (!settings.soundEnabled) return
        if (settings.soundMode == "FILE" && settings.dupAudioUri.isNotBlank()) {
            val played = playUri(settings.dupAudioUri, settings.soundVolume)
            if (!played) playFrequency(settings.dupFreqHz, settings.dupDurationMs, settings.soundVolume)
        } else {
            playFrequency(settings.dupFreqHz, settings.dupDurationMs, settings.soundVolume)
        }
    }

    fun playMultiQtyWarning(settings: AppSettings, courier: String, qtyNum: Int) {
        if (!settings.soundEnabled) return
        playFrequency(1500, 120, settings.soundVolume)
        mainHandler.postDelayed({ playFrequency(1950, 160, settings.soundVolume) }, 140L)
        val kSpoken = spokenForCourier(settings, courier)
        val qtyWord = qtyToWord(qtyNum)
        val msg = settings.multiQtyTtsTemplate
            .replace("{kurir}", kSpoken, ignoreCase = true)
            .replace("{qty}", qtyWord, ignoreCase = true)
            .trim()
        if (msg.isNotBlank()) {
            mainHandler.postDelayed({ speak(msg, settings.soundVolume) }, 280L)
        }
    }

    fun playUnknownWarning(settings: AppSettings) {
        if (!settings.soundEnabled) return
        playDuplicate(settings)
        mainHandler.postDelayed({ speak("resi tidak dikenal", settings.soundVolume) }, 220L)
    }

    fun playBatalWarning(settings: AppSettings) {
        if (!settings.soundEnabled) return
        playDuplicate(settings)
        val msg = settings.batalTtsTemplate.trim().ifBlank { "paket dibatalkan, tarik paketnya" }
        mainHandler.postDelayed({ speak(msg, settings.soundVolume) }, 220L)
    }

    fun playDoubleScanWarning(settings: AppSettings) {
        if (!settings.soundEnabled) return
        playDuplicate(settings)
        val msg = settings.doubleScanTtsTemplate.trim().ifBlank { "resi sudah discan" }
        mainHandler.postDelayed({ speak(msg, settings.soundVolume) }, 220L)
    }

    fun playReturWarning(settings: AppSettings, statusLabel: String, courier: String, qtyNum: Int, sku: String, tgl: String) {
        if (!settings.soundEnabled) return
        playFrequency(if (qtyNum > 1) 1500 else settings.okFreqHz, settings.okDurationMs, settings.soundVolume)
        val st = statusLabel.lowercase()
        val tpl = when {
            st.contains("batal") -> settings.returBatalTtsTemplate
            st.contains("gagal") || st.contains("rts") -> settings.returRtsTtsTemplate
            else -> settings.returPembeliTtsTemplate
        }
        val msg = tpl
            .replace("{tgl}", tgl.ifBlank { "hari ini" }, ignoreCase = true)
            .replace("{kurir}", spokenForCourier(settings, courier), ignoreCase = true)
            .replace("{qty}", qtyToWord(qtyNum), ignoreCase = true)
            .replace("{sku}", sku, ignoreCase = true)
            .trim()
        if (msg.isNotBlank()) {
            mainHandler.postDelayed({ speak(msg, settings.soundVolume) }, 200L)
        }
    }

    fun testCourier(settings: AppSettings, courier: String) {
        val forced = settings.copy(soundEnabled = true, courierSoundEnabled = true)
        playOk(forced, courier)
    }

    fun speak(text: String, volumePercent: Int = 85) {
        if (!ttsReady || text.isBlank()) return
        val vol = (volumePercent.coerceIn(0, 100) / 100f)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, vol)
        }
        runCatching {
            tts?.setSpeechRate(1.06f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "srf_${System.currentTimeMillis()}")
        }
    }

    fun playFrequency(freqHz: Int, durationMs: Int, volumePercent: Int = 85) {
        val safeFreq = freqHz.coerceIn(100, 6000)
        val safeDur = durationMs.coerceIn(40, 1500)
        val volScale = (volumePercent.coerceIn(0, 100) / 100.0) * 0.85
        Thread {
            runCatching {
                val sampleRate = 44100
                val numSamples = (sampleRate * safeDur) / 1000
                val buffer = ShortArray(numSamples)
                val fadeSamples = minOf(numSamples / 10, 220)
                for (i in 0 until numSamples) {
                    val env = when {
                        i < fadeSamples -> i.toDouble() / fadeSamples
                        i > numSamples - fadeSamples -> (numSamples - i).toDouble() / fadeSamples
                        else -> 1.0
                    }
                    val angle = 2.0 * PI * i * safeFreq / sampleRate
                    buffer[i] = (sin(angle) * env * Short.MAX_VALUE * volScale).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(safeDur.toLong() + 40L)
                track.stop()
                track.release()
            }
        }.start()
    }

    private fun playUri(uriString: String, volumePercent: Int): Boolean {
        val vol = (volumePercent.coerceIn(0, 100) / 100f)
        return runCatching {
            mediaPlayer?.release()
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            mp.setVolume(vol, vol)
            mp.setDataSource(context, Uri.parse(uriString))
            mp.setOnCompletionListener {
                it.release()
                if (mediaPlayer === it) mediaPlayer = null
            }
            mp.prepare()
            mp.start()
            mediaPlayer = mp
            true
        }.getOrDefault(false)
    }

    fun playUnknownResi(settings: AppSettings) {
        if (!settings.soundEnabled) return
        playFrequency(520, 200, settings.soundVolume)
        mainHandler.postDelayed({ speak("resi tidak dikenal", settings.soundVolume) }, 220L)
    }

    fun playGateIntro(settings: AppSettings) {
        if (!settings.soundEnabled || !settings.gateAudioEnabled) return
        if (settings.gateAudioUri.isNotBlank()) {
            val played = playUri(settings.gateAudioUri, settings.soundVolume)
            if (played) return
        }
        // Fallback ringan sintetis (tanpa MP3 ditanam)
        playFrequency(180, 140, (settings.soundVolume * 0.55f).toInt().coerceIn(5, 100))
        mainHandler.postDelayed({
            playFrequency(320, 150, (settings.soundVolume * 0.6f).toInt().coerceIn(5, 100))
        }, 160L)
        mainHandler.postDelayed({
            playFrequency(880, 90, (settings.soundVolume * 0.65f).toInt().coerceIn(5, 100))
        }, 980L)
    }

    fun playHudToggle(settings: AppSettings, open: Boolean) {
        if (!settings.soundEnabled) return
        if (open && !settings.panelOpenAudioEnabled) return
        if (!open && !settings.panelCloseAudioEnabled) return
        val uri = if (open) settings.panelOpenAudioUri else settings.panelCloseAudioUri
        if (uri.isNotBlank()) {
            val played = playUri(uri, settings.soundVolume)
            if (played) return
        }
        if (open) {
            playFrequency(280, 35, (settings.soundVolume * 0.5f).toInt().coerceIn(5, 100))
            mainHandler.postDelayed({
                playFrequency(720, 45, (settings.soundVolume * 0.55f).toInt().coerceIn(5, 100))
            }, 34L)
        } else {
            playFrequency(620, 30, (settings.soundVolume * 0.45f).toInt().coerceIn(5, 100))
            mainHandler.postDelayed({
                playFrequency(240, 40, (settings.soundVolume * 0.45f).toInt().coerceIn(5, 100))
            }, 30L)
        }
    }

    fun vibrate(ok: Boolean, intensity: String = "Sedang") {
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        val (ms, amp) = when (intensity) {
            "Rendah" -> (if (ok) 40L else 110L) to 70
            "Tinggi" -> (if (ok) 95L else 260L) to 255
            else -> (if (ok) 65L else 185L) to 155
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(ms, amp))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(ms)
        }
    }

    private fun qtyToWord(qty: Int): String = when (qty) {
        1 -> "satu"
        2 -> "dua"
        3 -> "tiga"
        4 -> "empat"
        5 -> "lima"
        else -> qty.toString()
    }

    fun release() {
        runCatching {
            mediaPlayer?.release()
            mediaPlayer = null
        }
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
        }
    }
}
