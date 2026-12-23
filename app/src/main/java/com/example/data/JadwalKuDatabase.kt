package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        NoteEntity::class,
        SpinItemEntity::class,
        SpinSetlistEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class JadwalKuDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun spinDao(): SpinDao

    companion object {
        @Volatile
        private var INSTANCE: JadwalKuDatabase? = null

        fun getInstance(context: Context): JadwalKuDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JadwalKuDatabase::class.java,
                    "jadwalku_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
