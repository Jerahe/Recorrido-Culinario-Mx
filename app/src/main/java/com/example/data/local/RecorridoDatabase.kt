package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavedRestaurantEntity::class, UserPrefsEntity::class, TriedBlogDishEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class RecorridoDatabase : RoomDatabase() {
    abstract fun recorridoDao(): RecorridoDao

    companion object {
        @Volatile
        private var INSTANCE: RecorridoDatabase? = null

        fun getInstance(context: Context): RecorridoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RecorridoDatabase::class.java,
                    "recorrido_culinario_mx.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
