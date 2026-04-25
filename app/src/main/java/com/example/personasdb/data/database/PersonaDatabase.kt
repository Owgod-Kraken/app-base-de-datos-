package com.example.personasdb.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.personasdb.data.model.Persona

/**
 * Base de datos Room para la aplicación.
 * Utiliza el patrón Singleton para garantizar una única instancia.
 */
@Database(entities = [Persona::class], version = 1, exportSchema = false)
abstract class PersonaDatabase : RoomDatabase() {

    abstract fun personaDao(): PersonaDao

    companion object {
        @Volatile
        private var INSTANCE: PersonaDatabase? = null

        fun getDatabase(context: Context): PersonaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PersonaDatabase::class.java,
                    "personas_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
