package com.example.zacky_3tic.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.zacky_3tic.data.dao.CompostDao
import com.example.zacky_3tic.data.dao.PerawatanDao
import com.example.zacky_3tic.data.entity.CompostEntity
import com.example.zacky_3tic.data.entity.PerawatanEntity

@Database(entities = [CompostEntity::class, PerawatanEntity::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun compostDao(): CompostDao
    abstract fun perawatanDao(): PerawatanDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "compost_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
