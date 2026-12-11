package com.example.clase04.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [DestinoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class DestinoDatabase : RoomDatabase() {

    abstract fun destinoDao(): DestinoDao

    companion object {

        @Volatile
        private var INSTANCE: DestinoDatabase? = null

        fun getDatabase(context: Context): DestinoDatabase {

            return INSTANCE ?: synchronized(this) {

                val instancia = INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DestinoDatabase::class.java,
                    "viajes_pallin.db"
                ).build()

                INSTANCE = instancia

                instancia
            }
        }
    }
}
