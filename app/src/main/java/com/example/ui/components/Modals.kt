package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.data.RingtoneType
import com.example.data.ScheduleTask
import com.example.data.TaskType
import com.example.ui.NoteFormState
import com.example.ui.TaskFormState
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberLight
import com.example.ui.theme.AndroidBg
import com.example.ui.theme.AndroidBorder
import com.example.ui.theme.AndroidCard
import com.example.ui.theme.AndroidSurface
import com.example.ui.theme.ButtonZinc700
import com.example.ui.theme.ButtonZinc800
import com.example.ui.theme.DangerRed
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextZinc200
import com.example.ui.theme.TextZinc300
import com.example.ui.theme.TextZinc400
import com.example.ui.theme.TextZinc500
import com.example.ui.theme.TextZinc600
import com.example.util.ScheduleDateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = AndroidCard,
    unfocusedContainerColor = AndroidCard,
    focusedBorderColor = AccentAmber,
    unfocusedBorderColor = AndroidBorder,
    focusedTextColor = TextWhite,
    unfocusedTextColor = TextWhite,
    focusedPlaceholderColor = TextZinc500,
    unfocusedPlaceholderColor = TextZinc500,
    cursorColor = AccentAmber
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeroNoteBottomSheet(
    title: String,
    subtitle: String,
    noteDraft: String,
    onNoteChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AndroidSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = TextZinc400,
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_hero_note")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = TextZinc400
                    )
                }
            }

            OutlinedTextField(
                value = noteDraft,
                onValueChange = onNoteChange,
                placeholder = { Text("Tulis catatan untuk kegiatan ini...", fontSize = 13.sp) },
                minLines = 5,
                maxLines = 8,
                shape = RoundedCornerShape(12.dp),
                colors = darkFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_note_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AndroidCard,
                        contentColor = TextZinc300
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Tutup", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentAmber,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_save_hero_note")
                ) {
                    Text("Simpan Catatan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayTasksBottomSheet(
    dateIso: String,
    tasks: List<ScheduleTask>,
    nowMinutes: Int,
    onDismiss: () -> Unit,
    onAddClick: () -> Unit,
    onToggleDone: (ScheduleTask) -> Unit,
    onEditClick: (ScheduleTask) -> Unit,
    onDeleteClick: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sortedTasks = remember(tasks, dateIso) {
        ScheduleDateUtils.getTasksForDate(tasks, dateIso)
            .sortedBy { ScheduleDateUtils.toMinutes(it.start) ?: 9999 }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AndroidSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .heightIn(max = 520.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ScheduleDateUtils.formatHeaderDate(dateIso),
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Atur kegiatan pada tanggal ini",
                        color = TextZinc400,
                        fontSize = 12.sp
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = onAddClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentAmber,
                            contentColor = TextOnAccent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("btn_add_from_day")
                    ) {
                        Text("+ Tambah", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup",
                            tint = TextZinc400
                        )
                    }
                }
            }

            if (sortedTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada kegiatan pada tanggal ini.",
                        color = TextZinc500,
                        fontSize = 12.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(sortedTasks, key = { it.id }) { task ->
                        val done = ScheduleDateUtils.isTaskDoneOnDate(task, dateIso, nowMinutes)
                        val meta = buildString {
                            append(ScheduleDateUtils.formatTimeRange(task))
                            append(if (task.type == TaskType.PERMANEN) " · Permanen" else " · Biasa")
                            if (task.alarm) append(" · Alarm")
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(AndroidCard)
                                .border(1.dp, AndroidBorder, RoundedCornerShape(12.dp))
                                .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Checkbox selesai dengan area sentuh 48dp
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onToggleDone(task) }
                                    .testTag("toggle_task_${task.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (done) AccentAmber else Color.Transparent)
                                        .border(
                                            1.5.dp,
                                            if (done) AccentAmber else TextZinc600,
                                            RoundedCornerShape(6.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (done) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selesai",
                                            tint = TextOnAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(top = 8.dp)
                            ) {
                                Text(
                                    text = task.title,
                                    color = if (done) TextZinc500 else TextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = meta,
                                    color = TextZinc400,
                                    fontSize = 11.sp
                                )
                                if (task.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = task.note,
                                        color = TextZinc400,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onEditClick(task) },
                                    modifier = Modifier.testTag("edit_task_${task.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Edit kegiatan",
                                        tint = TextZinc400,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteClick(task.id) },
                                    modifier = Modifier.testTag("delete_task_${task.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Hapus kegiatan",
                                        tint = TextZinc400,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFormBottomSheet(
    form: TaskFormState,
    onUpdate: ((TaskFormState) -> TaskFormState) -> Unit,
    onPickImage: (android.net.Uri) -> Unit,
    onClearImage: () -> Unit,
    onPickAudio: (android.net.Uri) -> Unit,
    onTestRingtone: (RingtoneType, String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }
    var showRingtoneMenu by remember { mutableStateOf(false) }

    // Android Photo Picker (tanpa izin penyimpanan)
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickImage(uri)
    }

    // SAF OpenDocument untuk memilih file audio lokal
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onPickAudio(uri)
    }

    // Izin runtime notifikasi untuk Android 13+ saat alarm diaktifkan
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onUpdate { it.copy(alarm = true) }
    }

    val previewBitmap by produceState<ImageBitmap?>(initialValue = null, form.imagePath) {
        value = if (form.imagePath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                try {
                    val file = File(form.imagePath)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    else null
                } catch (_: Exception) {
                    null
                }
            }
        } else null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AndroidSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (form.editingId != null) "Edit Kegiatan" else "Tambah Kegiatan",
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = TextZinc400
                    )
                }
            }

            // Nama Kegiatan
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Nama Kegiatan", color = TextZinc400, fontSize = 12.sp)
                OutlinedTextField(
                    value = form.title,
                    onValueChange = { txt -> onUpdate { it.copy(title = txt) } },
                    placeholder = { Text("Contoh: Belajar / Meeting", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = darkFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input")
                )
            }

            // Tanggal & Jenis Kegiatan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Tanggal", color = TextZinc400, fontSize = 12.sp)
                    SelectorBox(
                        text = ScheduleDateUtils.formatHeaderDate(form.date),
                        icon = Icons.Outlined.CalendarToday,
                        onClick = { showDatePicker = true },
                        modifier = Modifier.testTag("task_date_picker_btn")
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Jenis Kegiatan", color = TextZinc400, fontSize = 12.sp)
                    Box {
                        SelectorBox(
                            text = form.type.label,
                            trailingIcon = Icons.Rounded.ArrowDropDown,
                            onClick = { showTypeMenu = true },
                            modifier = Modifier.testTag("task_type_dropdown")
                        )
                        DropdownMenu(
                            expanded = showTypeMenu,
                            onDismissRequest = { showTypeMenu = false },
                            containerColor = AndroidCard
                        ) {
                            TaskType.entries.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.label, color = TextWhite) },
                                    onClick = {
                                        onUpdate { it.copy(type = type) }
                                        showTypeMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Jam Awal & Jam Akhir
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Jam Awal", color = TextZinc400, fontSize = 12.sp)
                        if (form.start.isNotBlank()) {
                            Text(
                                text = "Hapus",
                                color = TextZinc500,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { onUpdate { it.copy(start = "") } }
                            )
                        }
                    }
                    SelectorBox(
                        text = form.start.ifBlank { "--:--" },
                        icon = Icons.Outlined.Schedule,
                        onClick = { showStartTimePicker = true },
                        modifier = Modifier.testTag("task_start_time_btn")
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Jam Akhir", color = TextZinc400, fontSize = 12.sp)
                        if (form.end.isNotBlank()) {
                            Text(
                                text = "Hapus",
                                color = TextZinc500,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { onUpdate { it.copy(end = "") } }
                            )
                        }
                    }
                    SelectorBox(
                        text = form.end.ifBlank { "--:--" },
                        icon = Icons.Outlined.Schedule,
                        onClick = { showEndTimePicker = true },
                        modifier = Modifier.testTag("task_end_time_btn")
                    )
                }
            }

            // Catatan
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Catatan", color = TextZinc400, fontSize = 12.sp)
                OutlinedTextField(
                    value = form.note,
                    onValueChange = { txt -> onUpdate { it.copy(note = txt) } },
                    placeholder = { Text("Opsional...", fontSize = 13.sp) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = darkFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_note_input")
                )
            }

            // Alarm & Ringtone Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = AndroidCard,
                border = BorderStroke(1.dp, AndroidBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Aktifkan Alarm", color = TextZinc200, fontSize = 14.sp)
                        Switch(
                            checked = form.alarm,
                            onCheckedChange = { checked ->
                                if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (!granted) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        return@Switch
                                    }
                                }
                                onUpdate { it.copy(alarm = checked) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = TextOnAccent,
                                checkedTrackColor = AccentAmber,
                                uncheckedThumbColor = TextZinc400,
                                uncheckedTrackColor = AndroidSurface,
                                uncheckedBorderColor = AndroidBorder
                            ),
                            modifier = Modifier.testTag("task_alarm_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            SelectorBox(
                                text = form.ringtone.label,
                                trailingIcon = Icons.Rounded.ArrowDropDown,
                                containerColor = AndroidSurface,
                                onClick = { showRingtoneMenu = true },
                                modifier = Modifier.testTag("task_ringtone_dropdown")
                            )
                            DropdownMenu(
                                expanded = showRingtoneMenu,
                                onDismissRequest = { showRingtoneMenu = false },
                                containerColor = AndroidCard
                            ) {
                                RingtoneType.entries.forEach { rt ->
                                    DropdownMenuItem(
                                        text = { Text(rt.label, color = TextWhite) },
                                        onClick = {
                                            onUpdate { it.copy(ringtone = rt) }
                                            showRingtoneMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { onTestRingtone(form.ringtone, form.audioPath) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ButtonZinc800,
                                contentColor = AccentAmberLight
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("btn_test_ringtone"),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Text("Tes", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    if (form.ringtone == RingtoneType.DEVICE) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { audioPicker.launch(arrayOf("audio/*")) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AndroidSurface,
                                    contentColor = TextZinc200
                                ),
                                border = BorderStroke(1.dp, AndroidBorder),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_pick_audio")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AudioFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pilih Audio Device", fontSize = 12.sp)
                            }
                            if (form.audioName.isNotBlank()) {
                                Text(
                                    text = "File: ${form.audioName}",
                                    color = TextZinc500,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Gambar Latar Kartu
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = AndroidCard,
                border = BorderStroke(1.dp, AndroidBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Gambar Latar Kartu", color = TextZinc300, fontSize = 12.sp)
                        if (form.imagePath.isNotBlank()) {
                            Text(
                                text = "Hapus Gambar",
                                color = DangerRed,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .clickable(onClick = onClearImage)
                                    .padding(4.dp)
                                    .testTag("btn_clear_image")
                            )
                        }
                    }

                    previewBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp,
                            contentDescription = "Pratinjau gambar latar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }

                    Button(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ButtonZinc800,
                            contentColor = TextZinc200
                        ),
                        border = BorderStroke(1.dp, AndroidBorder),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_pick_image")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (form.imagePath.isBlank()) "Pilih Gambar" else "Ganti Gambar",
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Tombol Batal & Simpan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AndroidCard,
                        contentColor = TextZinc300
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Batal", fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentAmber,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_save_task")
                ) {
                    Text("Simpan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(form.date) {
            val (y, m, d) = ScheduleDateUtils.parseIso(form.date) ?: run {
                val c = Calendar.getInstance()
                Triple(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
            }
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(y, m, d)
            }.timeInMillis
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val c = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            val iso = ScheduleDateUtils.formatIso(
                                c.get(Calendar.YEAR),
                                c.get(Calendar.MONTH),
                                c.get(Calendar.DAY_OF_MONTH)
                            )
                            onUpdate { it.copy(date = iso) }
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", color = AccentAmber)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal", color = TextZinc300)
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showStartTimePicker) {
        SimpleTimePickerDialog(
            initialTime = form.start,
            title = "Pilih Jam Awal",
            onDismiss = { showStartTimePicker = false },
            onConfirm = { hhmm ->
                onUpdate { it.copy(start = hhmm) }
                showStartTimePicker = false
            }
        )
    }

    if (showEndTimePicker) {
        SimpleTimePickerDialog(
            initialTime = form.end,
            title = "Pilih Jam Akhir",
            onDismiss = { showEndTimePicker = false },
            onConfirm = { hhmm ->
                onUpdate { it.copy(end = hhmm) }
                showEndTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTimePickerDialog(
    initialTime: String,
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val parts = initialTime.split(":")
    val now = Calendar.getInstance()
    val initH = parts.getOrNull(0)?.toIntOrNull() ?: now.get(Calendar.HOUR_OF_DAY)
    val initM = parts.getOrNull(1)?.toIntOrNull() ?: now.get(Calendar.MINUTE)
    val state = rememberTimePickerState(
        initialHour = initH,
        initialMinute = initM,
        is24Hour = true
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AndroidSurface,
            border = BorderStroke(1.dp, AndroidBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = title,
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                TimePicker(state = state)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = TextZinc300)
                    }
                    TextButton(
                        onClick = {
                            onConfirm(
                                String.format(Locale.US, "%02d:%02d", state.hour, state.minute)
                            )
                        }
                    ) {
                        Text("Simpan", color = AccentAmber, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorBox(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    containerColor: Color = AndroidCard
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, AndroidBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextZinc400,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = text,
                color = TextWhite,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = TextZinc400,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteFormBottomSheet(
    form: NoteFormState,
    onUpdate: ((NoteFormState) -> NoteFormState) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AndroidSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (form.editingId != null) "Edit Catatan" else "Tambah Catatan",
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = TextZinc400
                    )
                }
            }

            OutlinedTextField(
                value = form.title,
                onValueChange = { txt -> onUpdate { it.copy(title = txt) } },
                placeholder = { Text("Judul catatan", fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = darkFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input")
            )

            OutlinedTextField(
                value = form.body,
                onValueChange = { txt -> onUpdate { it.copy(body = txt) } },
                placeholder = { Text("Tulis isi catatan...", fontSize = 13.sp) },
                minLines = 5,
                maxLines = 9,
                shape = RoundedCornerShape(12.dp),
                colors = darkFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_body_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AndroidCard,
                        contentColor = TextZinc300
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Batal", fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentAmber,
                        contentColor = TextOnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_save_note")
                ) {
                    Text("Simpan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
