package com.example.data

import org.json.JSONArray

enum class TaskType(val value: String, val label: String) {
    BIASA("biasa", "Biasa"),
    PERMANEN("permanen", "Permanen");

    companion object {
        fun fromValue(v: String): TaskType =
            entries.firstOrNull { it.value == v } ?: BIASA
    }
}

enum class RingtoneType(val value: String, val label: String) {
    CLASSIC("classic", "Klasik"),
    CHIME("chime", "Chime"),
    PULSE("pulse", "Pulse"),
    DEVICE("device", "Audio Device");

    companion object {
        fun fromValue(v: String): RingtoneType =
            entries.firstOrNull { it.value == v } ?: CLASSIC
    }
}

data class ScheduleTask(
    val id: String,
    val title: String,
    val date: String,
    val type: TaskType,
    val start: String,
    val end: String,
    val note: String,
    val alarm: Boolean,
    val ringtone: RingtoneType,
    val audioPath: String,
    val audioName: String,
    val imagePath: String,
    val doneDates: Set<String>,
    val createdAt: Long = System.currentTimeMillis()
)

data class NoteItem(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class SpinSetlist(
    val id: String,
    val name: String,
    val items: List<String>,
    val createdAt: Long = System.currentTimeMillis()
)

data class HeroTaskResult(
    val task: ScheduleTask,
    val status: String // "Agenda Aktif", "Berlangsung", "Berikutnya", "Selesai"
)

fun TaskEntity.toDomain(): ScheduleTask = ScheduleTask(
    id = id,
    title = title,
    date = date,
    type = TaskType.fromValue(type),
    start = start,
    end = end,
    note = note,
    alarm = alarm,
    ringtone = RingtoneType.fromValue(ringtone),
    audioPath = audioPath,
    audioName = audioName,
    imagePath = imagePath,
    doneDates = if (doneDatesSerialized.isBlank()) emptySet()
    else doneDatesSerialized.split(",").filter { it.isNotBlank() }.toSet(),
    createdAt = createdAt
)

fun ScheduleTask.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    date = date,
    type = type.value,
    start = start,
    end = end,
    note = note,
    alarm = alarm,
    ringtone = ringtone.value,
    audioPath = audioPath,
    audioName = audioName,
    imagePath = imagePath,
    doneDatesSerialized = doneDates.sorted().joinToString(","),
    createdAt = createdAt
)

fun NoteEntity.toDomain(): NoteItem = NoteItem(
    id = id,
    title = title,
    body = body,
    createdAt = createdAt
)

fun NoteItem.toEntity(): NoteEntity = NoteEntity(
    id = id,
    title = title,
    body = body,
    createdAt = createdAt
)

fun SpinSetlistEntity.toDomain(): SpinSetlist {
    val parsed = mutableListOf<String>()
    try {
        val arr = JSONArray(itemsJson)
        for (i in 0 until arr.length()) {
            parsed.add(arr.getString(i))
        }
    } catch (_: Exception) {
    }
    return SpinSetlist(
        id = id,
        name = name,
        items = parsed,
        createdAt = createdAt
    )
}

fun SpinSetlist.toEntity(): SpinSetlistEntity {
    val arr = JSONArray()
    items.forEach { arr.put(it) }
    return SpinSetlistEntity(
        id = id,
        name = name,
        itemsJson = arr.toString(),
        createdAt = createdAt
    )
}
