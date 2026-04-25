package com.example.personasdb.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad que representa una persona en la base de datos.
 * Room genera automáticamente la tabla SQLite correspondiente.
 */
@Entity(tableName = "personas")
data class Persona(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val direccion: String,
    val calle: String,
    val codigoPostal: String,
    val ciudad: String,
    val estado: String
)
