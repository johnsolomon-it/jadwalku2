package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmReceiver
import com.example.alarm.AlarmScheduler
import com.example.alarm.RingtonePlayer
import com.example.data.HeroTaskResult
import com.example.data.JadwalKuDatabase
import com.example.data.JadwalKuRepository
import com.example.data.NoteItem
import com.example.data.RingtoneType
import com.example.data.ScheduleTask
import com.example.data.SpinItemEntity
import com.example.data.SpinSetlist
import com.example.data.TaskType
import com.example.util.ScheduleDateUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab(val label: String) {
    HOME("Beranda"),
    NOTES("Notes"),
    SPIN("Spin")
}

data class TaskFormState(
    val editingId: String? = null,
    val title: String = "",
    val date: String = ScheduleDateUtils.getTodayIso(),
    val type: TaskType = TaskType.BIASA,
    val start: String = "",
    val end: String = "",
    val note: String = "",
    val alarm: Boolean = false,
    val ringtone: RingtoneType = RingtoneType.CLASSIC,
    val audioPath: String = "",
    val audioName: String = "",
    val imagePath: String = ""
)

data class NoteFormState(
    val editingId: String? = null,
    val title: String = "",
    val body: String = ""
)

class JadwalKuViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = JadwalKuRepository(
        application.applicationContext,
        JadwalKuDatabase.getInstance(application.applicationContext)
    )
    private val ringtonePlayer = RingtonePlayer(application.applicationContext)

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val initialCal = Calendar.getInstance()
    private val _selectedDate = MutableStateFlow(ScheduleDateUtils.getTodayIso())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _calYear = MutableStateFlow(initialCal.get(Calendar.YEAR))
    val calYear: StateFlow<Int> = _calYear.asStateFlow()

    private val _calMonth = MutableStateFlow(initialCal.get(Calendar.MONTH))
    val calMonth: StateFlow<Int> = _calMonth.asStateFlow()

    // Tick setiap 15 detik untuk menyegarkan status kartu atas, sama seperti setInterval(15000)
    private val _clockTickMinutes = MutableStateFlow(ScheduleDateUtils.getCurrentMinutes())
    val clockTickMinutes: StateFlow<Int> = _clockTickMinutes.asStateFlow()

    val tasks: StateFlow<List<ScheduleTask>> = repo.tasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteItem>> = repo.notes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spinItems: StateFlow<List<SpinItemEntity>> = repo.spinItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spinSetlists: StateFlow<List<SpinSetlist>> = repo.spinSetlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val heroResult: StateFlow<HeroTaskResult?> = combine(
        tasks,
        selectedDate,
        clockTickMinutes
    ) { allTasks, dateIso, nowMin ->
        ScheduleDateUtils.getHeroTask(allTasks, dateIso, nowMin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Modal visibility & form state
    private val _showHeroNoteModal = MutableStateFlow(false)
    val showHeroNoteModal: StateFlow<Boolean> = _showHeroNoteModal.asStateFlow()

    private val _heroNoteDraft = MutableStateFlow("")
    val heroNoteDraft: StateFlow<String> = _heroNoteDraft.asStateFlow()

    private var heroNoteTargetTaskId: String? = null

    private val _showDayListModal = MutableStateFlow(false)
    val showDayListModal: StateFlow<Boolean> = _showDayListModal.asStateFlow()

    private val _taskForm = MutableStateFlow<TaskFormState?>(null)
    val taskForm: StateFlow<TaskFormState?> = _taskForm.asStateFlow()

    private val _noteForm = MutableStateFlow<NoteFormState?>(null)
    val noteForm: StateFlow<NoteFormState?> = _noteForm.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _spinResultText = MutableStateFlow("")
    val spinResultText: StateFlow<String> = _spinResultText.asStateFlow()

    init {
        AlarmReceiver.ensureChannel(application.applicationContext)
        viewModelScope.launch {
            repo.seedInitialDataIfNeeded()
        }
        viewModelScope.launch {
            while (true) {
                delay(15_000L)
                _clockTickMinutes.value = ScheduleDateUtils.getCurrentMinutes()
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // ===== CALENDAR =====
    fun prevMonth() {
        if (_calMonth.value == 0) {
            _calMonth.value = 11
            _calYear.value -= 1
        } else {
            _calMonth.value -= 1
        }
    }

    fun nextMonth() {
        if (_calMonth.value == 11) {
            _calMonth.value = 0
            _calYear.value += 1
        } else {
            _calMonth.value += 1
        }
    }

    fun goToday() {
        val now = Calendar.getInstance()
        _calYear.value = now.get(Calendar.YEAR)
        _calMonth.value = now.get(Calendar.MONTH)
        _selectedDate.value = ScheduleDateUtils.getTodayIso()
        _clockTickMinutes.value = ScheduleDateUtils.getCurrentMinutes()
    }

    fun onDateClicked(dateIso: String) {
        _selectedDate.value = dateIso
        _clockTickMinutes.value = ScheduleDateUtils.getCurrentMinutes()
        _showDayListModal.value = true
    }

    fun closeDayListModal() {
        _showDayListModal.value = false
    }

    // ===== HERO CARD NOTE MODAL =====
    fun onHeroCardClicked() {
        val hero = heroResult.value
        if (hero == null) {
            showToast("Pilih tanggal di kalender untuk menambah kegiatan")
            return
        }
        heroNoteTargetTaskId = hero.task.id
        _heroNoteDraft.value = hero.task.note
        _showHeroNoteModal.value = true
    }

    fun updateHeroNoteDraft(value: String) {
        _heroNoteDraft.value = value
    }

    fun closeHeroNoteModal() {
        _showHeroNoteModal.value = false
        heroNoteTargetTaskId = null
    }

    fun saveHeroNote() {
        val targetId = heroNoteTargetTaskId ?: return
        val draft = _heroNoteDraft.value.trim()
        viewModelScope.launch {
            val task = repo.getTaskById(targetId)
            if (task != null) {
                val updated = task.copy(note = draft)
                repo.saveTask(updated)
                if (updated.alarm) {
                    AlarmScheduler.scheduleForTask(getApplication(), updated)
                }
            }
            _showHeroNoteModal.value = false
            heroNoteTargetTaskId = null
            showToast("Catatan disimpan")
        }
    }

    // ===== TASK ACTIONS =====
    fun openAddTaskForm(defaultDate: String = _selectedDate.value) {
        _taskForm.value = TaskFormState(date = defaultDate, type = TaskType.BIASA)
    }

    fun openEditTaskForm(task: ScheduleTask) {
        _taskForm.value = TaskFormState(
            editingId = task.id,
            title = task.title,
            date = task.date,
            type = task.type,
            start = task.start,
            end = task.end,
            note = task.note,
            alarm = task.alarm,
            ringtone = task.ringtone,
            audioPath = task.audioPath,
            audioName = task.audioName,
            imagePath = task.imagePath
        )
    }

    fun updateTaskForm(transform: (TaskFormState) -> TaskFormState) {
        val current = _taskForm.value ?: return
        _taskForm.value = transform(current)
    }

    fun closeTaskForm() {
        ringtonePlayer.stop()
        _taskForm.value = null
    }

    fun testRingtone(type: RingtoneType, audioPath: String) {
        ringtonePlayer.play(type, audioPath) { err ->
            showToast(err)
        }
    }

    fun onPickTaskImage(uri: Uri) {
        viewModelScope.launch {
            val path = repo.copyImageToInternalStorage(uri)
            if (path != null) {
                updateTaskForm { it.copy(imagePath = path) }
            } else {
                showToast("Gagal memuat gambar")
            }
        }
    }

    fun clearTaskImage() {
        updateTaskForm { it.copy(imagePath = "") }
    }

    fun onPickTaskAudio(uri: Uri) {
        viewModelScope.launch {
            val result = repo.copyAudioToInternalStorage(uri)
            if (result != null) {
                val (path, name) = result
                updateTaskForm { it.copy(audioPath = path, audioName = name) }
            } else {
                showToast("Gagal memuat file audio")
            }
        }
    }

    fun saveTaskForm() {
        val form = _taskForm.value ?: return
        val trimmedTitle = form.title.trim()
        if (trimmedTitle.isEmpty()) {
            showToast("Nama kegiatan wajib diisi")
            return
        }
        ringtonePlayer.stop()

        viewModelScope.launch {
            val existing = form.editingId?.let { repo.getTaskById(it) }
            val task = ScheduleTask(
                id = form.editingId ?: "t-${System.currentTimeMillis()}",
                title = trimmedTitle,
                date = form.date.ifBlank { ScheduleDateUtils.getTodayIso() },
                type = form.type,
                start = form.start,
                end = form.end,
                note = form.note.trim(),
                alarm = form.alarm,
                ringtone = form.ringtone,
                audioPath = form.audioPath,
                audioName = form.audioName,
                imagePath = form.imagePath,
                doneDates = existing?.doneDates ?: emptySet(),
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            // Bersihkan file lama jika diganti
            if (existing != null) {
                if (existing.imagePath.isNotBlank() && existing.imagePath != task.imagePath) {
                    repo.deleteLocalFileIfOwned(existing.imagePath)
                }
                if (existing.audioPath.isNotBlank() && existing.audioPath != task.audioPath) {
                    repo.deleteLocalFileIfOwned(existing.audioPath)
                }
            }
            repo.saveTask(task)
            AlarmScheduler.scheduleForTask(getApplication(), task)
            _taskForm.value = null
            showToast(if (existing != null) "Kegiatan diperbarui" else "Kegiatan ditambahkan")
        }
    }

    fun toggleTaskDone(task: ScheduleTask, dateIso: String) {
        viewModelScope.launch {
            if (task.type == TaskType.BIASA) {
                AlarmScheduler.cancelForTask(getApplication(), task.id)
                repo.deleteTask(task.id)
                showToast("Kegiatan selesai & dihapus")
            } else {
                val updatedDates = task.doneDates.toMutableSet().apply {
                    if (contains(dateIso)) remove(dateIso) else add(dateIso)
                }
                repo.saveTask(task.copy(doneDates = updatedDates))
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            AlarmScheduler.cancelForTask(getApplication(), taskId)
            repo.deleteTask(taskId)
            showToast("Kegiatan dihapus")
        }
    }

    // ===== NOTES ACTIONS =====
    fun openAddNoteForm() {
        _noteForm.value = NoteFormState()
    }

    fun openEditNoteForm(note: NoteItem) {
        _noteForm.value = NoteFormState(
            editingId = note.id,
            title = note.title,
            body = note.body
        )
    }

    fun updateNoteForm(transform: (NoteFormState) -> NoteFormState) {
        val current = _noteForm.value ?: return
        _noteForm.value = transform(current)
    }

    fun closeNoteForm() {
        _noteForm.value = null
    }

    fun saveNoteForm() {
        val form = _noteForm.value ?: return
        val title = form.title.trim()
        if (title.isEmpty()) {
            showToast("Judul catatan wajib diisi")
            return
        }
        viewModelScope.launch {
            val isEdit = form.editingId != null
            repo.saveNote(
                NoteItem(
                    id = form.editingId ?: "n-${System.currentTimeMillis()}",
                    title = title,
                    body = form.body.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
            _noteForm.value = null
            showToast(if (isEdit) "Catatan diperbarui" else "Catatan ditambahkan")
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repo.deleteNote(id)
            showToast("Catatan dihapus")
        }
    }

    // ===== SPIN WHEEL ACTIONS =====
    fun setSpinResultText(text: String) {
        _spinResultText.value = text
    }

    fun addSpinItem(label: String) {
        val trimmed = label.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val nextOrder = (spinItems.value.maxOfOrNull { it.sortOrder } ?: -1) + 1
            repo.addSpinItem(trimmed, nextOrder)
        }
    }

    fun removeSpinItem(id: Long) {
        viewModelScope.launch {
            repo.deleteSpinItem(id)
        }
    }

    fun saveSpinSetlist(name: String) {
        val trimmed = name.trim()
        val currentLabels = spinItems.value.map { it.label }
        if (trimmed.isEmpty() || currentLabels.isEmpty()) {
            showToast("Isi nama setlist & minimal 1 pilihan")
            return
        }
        viewModelScope.launch {
            repo.saveSpinSetlist(trimmed, currentLabels)
            showToast("Setlist disimpan")
        }
    }

    fun loadSpinSetlist(setlist: SpinSetlist) {
        viewModelScope.launch {
            repo.replaceSpinItems(setlist.items)
            _spinResultText.value = ""
            showToast("Setlist \"${setlist.name}\" dimuat")
        }
    }

    fun deleteSpinSetlist(id: String) {
        viewModelScope.launch {
            repo.deleteSpinSetlist(id)
        }
    }

    override fun onCleared() {
        ringtonePlayer.stop()
        super.onCleared()
    }
}
