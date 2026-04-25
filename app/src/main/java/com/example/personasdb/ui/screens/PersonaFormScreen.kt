package com.example.personasdb.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MarkunreadMailbox
import androidx.compose.material.icons.filled.Signpost
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.personasdb.viewmodel.FormField
import com.example.personasdb.viewmodel.PersonaViewModel
import com.example.personasdb.viewmodel.UiEvent

/**
 * Pantalla de formulario para agregar o editar una persona.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaFormScreen(
    viewModel: PersonaViewModel,
    onNavigateBack: () -> Unit
) {
    val formState by viewModel.formState.collectAsState()
    val uiEvent by viewModel.uiEvent.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    LaunchedEffect(uiEvent) {
        when (val event = uiEvent) {
            is UiEvent.ShowMessage -> {
                snackbarHostState.showSnackbar(event.message)
                viewModel.clearEvent()
            }
            is UiEvent.NavigateBack -> {
                viewModel.clearEvent()
                onNavigateBack()
            }
            null -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(if (formState.isEditing) "Editar persona" else "Nueva persona")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = formState.nombre,
                onValueChange = { viewModel.updateFormField(FormField.NOMBRE, it) },
                label = { Text("Nombre completo") },
                leadingIcon = {
                    Icon(Icons.Default.Badge, contentDescription = null)
                },
                isError = formState.errors.containsKey(FormField.NOMBRE),
                supportingText = formState.errors[FormField.NOMBRE]?.let { error ->
                    { Text(error, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.direccion,
                onValueChange = { viewModel.updateFormField(FormField.DIRECCION, it) },
                label = { Text("Dirección") },
                leadingIcon = {
                    Icon(Icons.Default.Home, contentDescription = null)
                },
                isError = formState.errors.containsKey(FormField.DIRECCION),
                supportingText = formState.errors[FormField.DIRECCION]?.let { error ->
                    { Text(error, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.calle,
                onValueChange = { viewModel.updateFormField(FormField.CALLE, it) },
                label = { Text("Calle") },
                leadingIcon = {
                    Icon(Icons.Default.Signpost, contentDescription = null)
                },
                isError = formState.errors.containsKey(FormField.CALLE),
                supportingText = formState.errors[FormField.CALLE]?.let { error ->
                    { Text(error, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.codigoPostal,
                onValueChange = { viewModel.updateFormField(FormField.CODIGO_POSTAL, it) },
                label = { Text("Código postal") },
                leadingIcon = {
                    Icon(Icons.Default.MarkunreadMailbox, contentDescription = null)
                },
                isError = formState.errors.containsKey(FormField.CODIGO_POSTAL),
                supportingText = formState.errors[FormField.CODIGO_POSTAL]?.let { error ->
                    { Text(error, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.ciudad,
                onValueChange = { viewModel.updateFormField(FormField.CIUDAD, it) },
                label = { Text("Ciudad") },
                leadingIcon = {
                    Icon(Icons.Default.LocationCity, contentDescription = null)
                },
                isError = formState.errors.containsKey(FormField.CIUDAD),
                supportingText = formState.errors[FormField.CIUDAD]?.let { error ->
                    { Text(error, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formState.estado,
                onValueChange = { viewModel.updateFormField(FormField.ESTADO, it) },
                label = { Text("Estado") },
                leadingIcon = {
                    Icon(Icons.Default.Map, contentDescription = null)
                },
                isError = formState.errors.containsKey(FormField.ESTADO),
                supportingText = formState.errors[FormField.ESTADO]?.let { error ->
                    { Text(error, color = MaterialTheme.colorScheme.error) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        viewModel.savePersona()
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { viewModel.savePersona() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (formState.isEditing) "Actualizar" else "Guardar",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
