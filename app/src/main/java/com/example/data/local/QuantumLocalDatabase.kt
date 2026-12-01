package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [OfflineBookEntity::class],
    version = 1,
    exportSchema = false
)
abstract class QuantumLocalDatabase : RoomDatabase() {
    abstract fun offlineBookDao(): OfflineBookDao

    companion object {
        @Volatile
        private var INSTANCE: QuantumLocalDatabase? = null

        fun getInstance(context: Context): QuantumLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuantumLocalDatabase::class.java,
                    "quantum_offline_library.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
