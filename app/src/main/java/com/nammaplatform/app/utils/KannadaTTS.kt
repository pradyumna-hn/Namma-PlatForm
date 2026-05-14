package com.nammaplatform.app.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import com.nammaplatform.app.data.model.Train
import java.util.Locale

class KannadaTTS(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ready = false
    private var pendingText: String? = null

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            Toast.makeText(appContext, "ಧ್ವನಿ ಸೇವೆ ಆರಂಭವಾಗಲಿಲ್ಲ.", Toast.LENGTH_LONG).show()
            return
        }

        val kannadaResult = tts?.setLanguage(Locale("kn", "IN"))
        if (kannadaResult == TextToSpeech.LANG_MISSING_DATA ||
            kannadaResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            // Kannada is preferred; Hindi is used only when the device has no Kannada TTS voice.
            Log.w(TAG, "Kannada TTS is not supported on this device. Falling back to Hindi.")
            tts?.setLanguage(Locale("hi", "IN"))
            Toast.makeText(appContext, "ಕನ್ನಡ ಧ್ವನಿ ಲಭ್ಯವಿಲ್ಲ. ಹಿಂದಿ ಧ್ವನಿ ಬಳಕೆಯಾಗುತ್ತಿದೆ.", Toast.LENGTH_LONG).show()
        }

        tts?.setSpeechRate(0.85f)
        tts?.setPitch(1.0f)
        ready = true
        pendingText?.let {
            speak(it, TextToSpeech.QUEUE_FLUSH)
            pendingText = null
        }
    }

    fun announceTrainArrival(train: Train, platformNo: Int) {
        val text = train.announcementKannada.ifBlank {
            buildDefaultAnnouncement(train, platformNo)
        }
        speak(text, TextToSpeech.QUEUE_FLUSH)
    }

    private fun buildDefaultAnnouncement(train: Train, platform: Int): String {
        val generalPosition = train.generalCoachPositions.firstOrNull()?.plus(1) ?: 1
        return "ಗಮನಿಸಿ. ${train.trainName} ರೈಲು $platform ನೇ ಪ್ಲಾಟ್‌ಫಾರ್ಮ್‌ಗೆ ಬರಲಿದೆ. " +
            "ಸಾಮಾನ್ಯ ಬೋಗಿ $generalPosition ನೇ ಸ್ಥಾನದಲ್ಲಿ ಇರುತ್ತದೆ."
    }

    fun announceCoachPosition(coachType: String, position: Int) {
        val coachName = when (coachType.uppercase(Locale.US)) {
            "LADIES", "ಮಹಿಳೆ" -> "ಮಹಿಳಾ ಬೋಗಿ"
            "GEN", "GENERAL", "ಸಾಮಾನ್ಯ" -> "ಸಾಮಾನ್ಯ ಬೋಗಿ"
            else -> "$coachType ಕೋಚ್"
        }
        speak("$coachName $position ನೇ ಸ್ಥಾನದಲ್ಲಿ ಇದೆ.", TextToSpeech.QUEUE_FLUSH)
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }

    private fun speak(text: String, queueMode: Int) {
        if (!ready) {
            pendingText = text
            return
        }
        tts?.speak(text, queueMode, null, "namma-platform-tts")
    }

    companion object {
        private const val TAG = "KannadaTTS"
    }
}
