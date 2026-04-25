package com.example.personasdb.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.personasdb.data.database.PersonaDatabase
import com.example.personasdb.data.model.Persona
import com.example.personasdb.data.repository.PersonaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Criterio de ordenamiento para la lista de personas.
 */
enum class SortCriteria {
    NOMBRE, CIUDAD
}

/**
 * ViewModel que gestiona el estado de la UI y la lógica de negocio.
 * Sigue el patrón MVVM conectando la capa de datos con la UI.
 */
class PersonaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PersonaRepository = PersonaRepository(
        PersonaDatabase.getDatabase(application).personaDao()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortCriteria = MutableStateFlow(SortCriteria.NOMBRE)
    val sortCriteria: StateFlow<SortCriteria> = _sortCriteria.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val personas: StateFlow<List<Persona>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allPersonas
            } else {
                repository.searchPersonas(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedPersona = MutableStateFlow<Persona?>(null)
    val selectedPersona: StateFlow<Persona?> = _selectedPersona.asStateFlow()

    private val _formState = MutableStateFlow(PersonaFormState())
    val formState: StateFlow<PersonaFormState> = _formState.asStateFlow()

    private val _uiEvent = Channel<UiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSortCriteriaChange(criteria: SortCriteria) {
        _sortCriteria.value = criteria
    }

    fun selectPersona(persona: Persona) {
        _selectedPersona.value = persona
    }

    fun loadPersonaForEdit(persona: Persona) {
        _formState.value = PersonaFormState(
            id = persona.id,
            nombre = persona.nombre,
            direccion = persona.direccion,
            calle = persona.calle,
            codigoPostal = persona.codigoPostal,
            ciudad = persona.ciudad,
            estado = persona.estado,
            isEditing = true
        )
    }

    fun resetForm() {
        _formState.value = PersonaFormState()
    }

    fun updateFormField(field: FormField, value: String) {
        _formState.value = when (field) {
            FormField.NOMBRE -> _formState.value.copy(nombre = value)
            FormField.DIRECCION -> _formState.value.copy(direccion = value)
            FormField.CALLE -> _formState.value.copy(calle = value)
            FormField.CODIGO_POSTAL -> _formState.value.copy(codigoPostal = value)
            FormField.CIUDAD -> _formState.value.copy(ciudad = value)
            FormField.ESTADO -> _formState.value.copy(estado = value)
        }
    }

    fun savePersona() {
        val state = _formState.value

        if (!validateForm(state)) return

        viewModelScope.launch {
            val persona = Persona(
                id = state.id,
                nombre = state.nombre.trim(),
                direccion = state.direccion.trim(),
                calle = state.calle.trim(),
                codigoPostal = state.codigoPostal.trim(),
                ciudad = state.ciudad.trim(),
                estado = state.estado.trim()
            )

            if (state.isEditing) {
                repository.update(persona)
                _uiEvent.send(UiEvent.ShowMessage("Persona actualizada correctamente"))
            } else {
                repository.insert(persona)
                _uiEvent.send(UiEvent.ShowMessage("Persona agregada correctamente"))
            }
            _uiEvent.send(UiEvent.NavigateBack)
        }
    }

    fun deletePersona(persona: Persona) {
        viewModelScope.launch {
            repository.delete(persona)
            _uiEvent.send(UiEvent.ShowMessage("Persona eliminada"))
            _uiEvent.send(UiEvent.NavigateBack)
        }
    }


    private fun validateForm(state: PersonaFormState): Boolean {
        val errors = mutableMapOf<FormField, String>()

        if (state.nombre.isBlank()) errors[FormField.NOMBRE] = "El nombre es obligatorio"
        if (state.direccion.isBlank()) errors[FormField.DIRECCION] = "La dirección es obligatoria"
        if (state.calle.isBlank()) errors[FormField.CALLE] = "La calle es obligatoria"
        if (state.codigoPostal.isBlank()) errors[FormField.CODIGO_POSTAL] = "El código postal es obligatorio"
        if (state.ciudad.isBlank()) errors[FormField.CIUDAD] = "La ciudad es obligatoria"
        if (state.estado.isBlank()) errors[FormField.ESTADO] = "El estado es obligatorio"

        _formState.value = state.copy(errors = errors)
        return errors.isEmpty()
    }

    /**
     * Obtiene las personas ordenadas según el criterio actual.
     */
    fun getSortedPersonas(personas: List<Persona>): List<Persona> {
        return when (_sortCriteria.value) {
            SortCriteria.NOMBRE -> personas.sortedBy { it.nombre.lowercase() }
            SortCriteria.CIUDAD -> personas.sortedBy { it.ciudad.lowercase() }
        }
    }
}

/**
 * Estado del formulario de persona.
 */
data class PersonaFormState(
    val id: Long = 0,
    val nombre: String = "",
    val direccion: String = "",
    val calle: String = "",
    val codigoPostal: String = "",
    val ciudad: String = "",
    val estado: String = "",
    val isEditing: Boolean = false,
    val errors: Map<FormField, String> = emptyMap()
)

/**
 * Campos del formulario para validación.
 */
enum class FormField {
    NOMBRE, DIRECCION, CALLE, CODIGO_POSTAL, CIUDAD, ESTADO
}

/**
 * Eventos de UI (navegación, mensajes).
 */
sealed class UiEvent {
    data class ShowMessage(val message: String) : UiEvent()
    data object NavigateBack : UiEvent()
}
