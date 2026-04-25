package com.example.personasdb.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.personasdb.data.model.Persona
import com.example.personasdb.ui.screens.PersonaDetailScreen
import com.example.personasdb.ui.screens.PersonaFormScreen
import com.example.personasdb.ui.screens.PersonaListScreen
import com.example.personasdb.viewmodel.PersonaViewModel

/**
 * Rutas de navegación de la aplicación.
 */
object Routes {
    const val PERSONA_LIST = "persona_list"
    const val PERSONA_FORM = "persona_form"
    const val PERSONA_DETAIL = "persona_detail"
}

/**
 * Grafo de navegación principal.
 * Define las pantallas y las transiciones entre ellas.
 */
@Composable
fun PersonasNavGraph(
    navController: NavHostController,
    viewModel: PersonaViewModel,
    onSpeakClick: (Persona) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Routes.PERSONA_LIST
    ) {
        composable(Routes.PERSONA_LIST) {
            PersonaListScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(Routes.PERSONA_FORM) },
                onPersonaClick = { navController.navigate(Routes.PERSONA_DETAIL) },
                onEditClick = { navController.navigate(Routes.PERSONA_FORM) }
            )
        }

        composable(Routes.PERSONA_FORM) {
            PersonaFormScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PERSONA_DETAIL) {
            PersonaDetailScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { navController.navigate(Routes.PERSONA_FORM) },
                onSpeakClick = onSpeakClick
            )
        }
    }
}
