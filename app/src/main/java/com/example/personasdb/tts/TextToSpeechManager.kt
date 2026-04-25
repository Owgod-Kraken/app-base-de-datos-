package com.example.personasdb.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.personasdb.data.model.Persona
import java.util.Locale

/**
 * Gestor de Text-to-Speech (TTS).
 * Encapsula la inicialización, uso y liberación del motor TTS.
 */
class TextToSpeechManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context, this)
    private var isInitialized = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("es", "MX"))
            isInitialized = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED

            if (!isInitialized) {
                tts?.setLanguage(Locale("es"))
                isInitialized = true
            }
        }
    }

    /**
     * Lee en voz alta los datos de una persona.
     */
    fun speakPersona(persona: Persona) {
        if (!isInitialized) return

        val text = buildString {
            append("Nombre: ${persona.nombre}. ")
            append("Dirección: ${persona.direccion}. ")
            append("Calle: ${persona.calle}. ")
            append("Ciudad: ${persona.ciudad}. ")
            append("Estado: ${persona.estado}. ")
            append("Código Postal: ${persona.codigoPostal}.")
        }

        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "persona_${persona.id}")
    }

    /**
     * Detiene la reproducción actual.
     */
    fun stop() {
        tts?.stop()
    }

    /**
     * Libera los recursos del motor TTS.
     * Debe llamarse al destruir la actividad.
     */
    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
