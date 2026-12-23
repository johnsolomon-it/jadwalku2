package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import com.example.util.ScheduleDateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class JadwalKuRepository(
    private val context: Context,
    private val db: JadwalKuDatabase
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("jadwalku_meta_prefs", Context.MODE_PRIVATE)

    val tasks: Flow<List<ScheduleTask>> = db.taskDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val notes: Flow<List<NoteItem>> = db.noteDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val spinItems: Flow<List<SpinItemEntity>> = db.spinDao().observeItems()

    val spinSetlists: Flow<List<SpinSetlist>> = db.spinDao().observeSetlists().map { list ->
        list.map { it.toDomain() }
    }

    /**
     * Inisialisasi data awal hanya sekali saat aplikasi pertama kali dijalankan,
     * persis seperti fallback demo di jadwalku_android HTML.
     */
    suspend fun seedInitialDataIfNeeded() {
        val seeded = prefs.getBoolean("initial_seeded_v1", false)
        if (seeded) return

        if (db.taskDao().count() == 0) {
            db.taskDao().upsert(
                ScheduleTask(
                    id = "t-demo-1",
                    title = "Rutinitas Pagi",
                    date = ScheduleDateUtils.getTodayIso(),
                    type = TaskType.PERMANEN,
                    start = "06:00",
                    end = "08:00",
                    note = "Olahraga ringan, sarapan, dan cek agenda hari ini.",
                    alarm = false,
                    ringtone = RingtoneType.CLASSIC,
                    audioPath = "",
                    audioName = "",
                    imagePath = "",
                    doneDates = emptySet()
                ).toEntity()
            )
        }

        if (db.noteDao().count() == 0) {
            db.noteDao().upsert(
                NoteItem(
                    id = "n-demo-1",
                    title = "Catatan Awal",
                    body = "Ketuk catatan ini untuk mengedit atau tekan tombol + untuk menambah catatan baru."
                ).toEntity()
            )
        }

        if (db.spinDao().itemCount() == 0) {
            db.spinDao().replaceAllItems(
                listOf("Makan Padang", "Bakso", "Nasi Goreng", "Mie Ayam")
            )
        }

        prefs.edit().putBoolean("initial_seeded_v1", true).apply()
    }

    suspend fun saveTask(task: ScheduleTask) {
        db.taskDao().upsert(task.toEntity())
    }

    suspend fun deleteTask(id: String) {
        val existing = db.taskDao().findById(id)
        if (existing != null) {
            deleteLocalFileIfOwned(existing.imagePath)
            deleteLocalFileIfOwned(existing.audioPath)
        }
        db.taskDao().deleteById(id)
    }

    suspend fun getTaskById(id: String): ScheduleTask? =
        db.taskDao().findById(id)?.toDomain()

    suspend fun saveNote(note: NoteItem) {
        db.noteDao().upsert(note.toEntity())
    }

    suspend fun deleteNote(id: String) {
        db.noteDao().deleteById(id)
    }

    suspend fun addSpinItem(label: String, nextOrder: Int) {
        db.spinDao().insertItem(SpinItemEntity(label = label, sortOrder = nextOrder))
    }

    suspend fun deleteSpinItem(id: Long) {
        db.spinDao().deleteItemById(id)
    }

    suspend fun replaceSpinItems(labels: List<String>) {
        db.spinDao().replaceAllItems(labels)
    }

    suspend fun saveSpinSetlist(name: String, items: List<String>) {
        val entity = SpinSetlist(
            id = "s-${System.currentTimeMillis()}",
            name = name,
            items = items
        ).toEntity()
        db.spinDao().upsertSetlist(entity)
    }

    suspend fun deleteSpinSetlist(id: String) {
        db.spinDao().deleteSetlistById(id)
    }

    /**
     * Menyalin gambar yang dipilih lewat Android Photo Picker ke penyimpanan internal aplikasi
     * agar tetap tersedia secara permanen tanpa memerlukan izin penyimpanan luas.
     */
    suspend fun copyImageToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "card_images").apply { mkdirs() }
            val ext = context.contentResolver.getType(uri)?.substringAfter("/")?.take(5) ?: "jpg"
            val dest = File(dir, "img_${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            dest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Menyalin file audio yang dipilih lewat SAF OpenDocument ke penyimpanan internal aplikasi
     * sehingga dapat diputar untuk tes ringtone dan alarm di masa mendatang.
     */
    suspend fun copyAudioToInternalStorage(uri: Uri): Pair<String, String>? =
        withContext(Dispatchers.IO) {
            try {
                val displayName = resolveDisplayName(uri) ?: "audio_alarm"
                val dir = File(context.filesDir, "alarm_audio").apply { mkdirs() }
                val ext = displayName.substringAfterLast(".", "mp3").take(6)
                val dest = File(dir, "aud_${UUID.randomUUID()}.$ext")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@withContext null
                dest.absolutePath to displayName
            } catch (_: Exception) {
                null
            }
        }

    fun deleteLocalFileIfOwned(path: String) {
        if (path.isBlank()) return
        try {
            val file = File(path)
            if (file.canonicalPath.startsWith(context.filesDir.canonicalPath) && file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }
}
