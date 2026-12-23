package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representasi kegiatan harian atau permanen, selaras dengan skema localStorage JadwalKu.
 * Field doneDatesSerialized menyimpan array tanggal ISO (dipisahkan koma) yang ditandai selesai.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val type: String, // "biasa" atau "permanen"
    val start: String, // format "HH:mm" atau ""
    val end: String, // format "HH:mm" atau ""
    val note: String,
    val alarm: Boolean,
    val ringtone: String, // "classic", "chime", "pulse", "device"
    val audioPath: String, // path file lokal di filesDir
    val audioName: String,
    val imagePath: String, // path file lokal di filesDir
    val doneDatesSerialized: String, // tanggal ISO dipisah koma
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "spin_items")
data class SpinItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "spin_setlists")
data class SpinSetlistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val itemsJson: String, // JSON array of strings via org.json.JSONArray
    val createdAt: Long = System.currentTimeMillis()
)
