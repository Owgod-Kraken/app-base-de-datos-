package com.example.personasdb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.example.personasdb.tts.TextToSpeechManager
import com.example.personasdb.ui.navigation.PersonasNavGraph
import com.example.personasdb.ui.theme.PersonasDBTheme
import com.example.personasdb.viewmodel.PersonaViewModel

/**
 * Actividad principal de la aplicación PersonasDB.
 * Inicializa el ViewModel, TTS y la navegación.
 */
class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: TextToSpeechManager
    private lateinit var viewModel: PersonaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ttsManager = TextToSpeechManager(this)
        viewModel = ViewModelProvider(this)[PersonaViewModel::class.java]

        setContent {
            PersonasDBTheme {
                val navController = rememberNavController()
                PersonasNavGraph(
                    navController = navController,
                    viewModel = viewModel,
                    onSpeakClick = { persona ->
                        ttsManager.speakPersona(persona)
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        ttsManager.shutdown()
        super.onDestroy()
    }
}
