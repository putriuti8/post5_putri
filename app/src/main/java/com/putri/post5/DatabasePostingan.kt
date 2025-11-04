package com.putri.post5.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Postingan::class], version = 2)
abstract class DatabasePostingan : RoomDatabase() {
    abstract fun postinganDao(): PostinganDao

    companion object {
        @Volatile
        private var INSTANCE: DatabasePostingan? = null

        fun getDatabase(context: Context): DatabasePostingan {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabasePostingan::class.java,
                    "db_postingan"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
