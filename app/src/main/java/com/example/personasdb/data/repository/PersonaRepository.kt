package com.example.personasdb.data.repository

import com.example.personasdb.data.database.PersonaDao
import com.example.personasdb.data.model.Persona
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio que abstrae el acceso a datos.
 * Actúa como intermediario entre el ViewModel y el DAO.
 */
class PersonaRepository(private val personaDao: PersonaDao) {

    val allPersonas: Flow<List<Persona>> = personaDao.getAll()

    fun getPersonaById(id: Long): Flow<Persona?> = personaDao.getById(id)

    fun searchPersonas(query: String): Flow<List<Persona>> = personaDao.search(query)

    suspend fun insert(persona: Persona): Long = personaDao.insert(persona)

    suspend fun update(persona: Persona) = personaDao.update(persona)

    suspend fun delete(persona: Persona) = personaDao.delete(persona)
}
