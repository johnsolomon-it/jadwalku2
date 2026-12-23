package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.JadwalKuViewModel
import com.example.ui.components.DayTasksBottomSheet
import com.example.ui.components.HeroNoteBottomSheet
import com.example.ui.components.NoteFormBottomSheet
import com.example.ui.components.TaskFormBottomSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.SpinWheelScreen
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AndroidBg
import com.example.ui.theme.AndroidBorder
import com.example.ui.theme.AndroidSurface
import com.example.ui.theme.ButtonZinc700
import com.example.ui.theme.ButtonZinc800
import com.example.ui.theme.JadwalKuTheme
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextZinc400
import com.example.util.ScheduleDateUtils
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#0D0D10")),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.parseColor("#141418"))
        )
        setContent {
            JadwalKuTheme {
                JadwalKuApp()
            }
        }
    }
}

@Composable
fun JadwalKuApp(
    viewModel: JadwalKuViewModel = viewModel()
) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val calYear by viewModel.calYear.collectAsStateWithLifecycle()
    val calMonth by viewModel.calMonth.collectAsStateWithLifecycle()
    val clockTickMinutes by viewModel.clockTickMinutes.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val spinItems by viewModel.spinItems.collectAsStateWithLifecycle()
    val spinSetlists by viewModel.spinSetlists.collectAsStateWithLifecycle()
    val heroResult by viewModel.heroResult.collectAsStateWithLifecycle()
    val showHeroNoteModal by viewModel.showHeroNoteModal.collectAsStateWithLifecycle()
    val heroNoteDraft by viewModel.heroNoteDraft.collectAsStateWithLifecycle()
    val showDayListModal by viewModel.showDayListModal.collectAsStateWithLifecycle()
    val taskForm by viewModel.taskForm.collectAsStateWithLifecycle()
    val noteForm by viewModel.noteForm.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val spinResultText by viewModel.spinResultText.collectAsStateWithLifecycle()

    // Auto-dismiss pill toast setelah 2.2 detik (persis seperti __toastTimer di HTML)
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2200L)
            viewModel.clearToast()
        }
    }

    // Perilaku tombol Back Android: tutup tab sekunder kembali ke Beranda
    BackHandler(enabled = activeTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AndroidBg)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                NavigationRail(
                    containerColor = AndroidSurface,
                    contentColor = TextZinc400,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    AppTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = tabIcon(tab),
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = AccentAmber,
                                selectedTextColor = AccentAmber,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = TextZinc400,
                                unselectedTextColor = TextZinc400
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
                VerticalDivider(color = AndroidBorder, thickness = 1.dp)
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = AndroidBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                floatingActionButton = {
                    if (activeTab != AppTab.SPIN) {
                        FloatingActionButton(
                            onClick = {
                                if (activeTab == AppTab.NOTES) viewModel.openAddNoteForm()
                                else viewModel.openAddTaskForm(selectedDate)
                            },
                            containerColor = AccentAmber,
                            contentColor = TextOnAccent,
                            shape = RoundedCornerShape(16.dp),
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 6.dp
                            ),
                            modifier = Modifier
                                .size(56.dp)
                                .then(
                                    if (useNavRail) Modifier.navigationBarsPadding()
                                    else Modifier
                                )
                                .testTag("fab_add")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Tambah",
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useNavRail) {
                        BottomNavBar(
                            activeTab = activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .statusBarsPadding()
                ) {
                    when (activeTab) {
                        AppTab.HOME -> HomeScreen(
                            heroResult = heroResult,
                            tasks = tasks,
                            selectedDate = selectedDate,
                            calYear = calYear,
                            calMonth = calMonth,
                            onHeroClick = viewModel::onHeroCardClicked,
                            onDateClick = viewModel::onDateClicked,
                            onPrevMonth = viewModel::prevMonth,
                            onNextMonth = viewModel::nextMonth,
                            onTodayClick = viewModel::goToday
                        )

                        AppTab.NOTES -> NotesScreen(
                            notes = notes,
                            onNoteClick = viewModel::openEditNoteForm,
                            onDeleteNote = viewModel::deleteNote
                        )

                        AppTab.SPIN -> SpinWheelScreen(
                            items = spinItems,
                            setlists = spinSetlists,
                            resultText = spinResultText,
                            onResultChange = viewModel::setSpinResultText,
                            onAddItem = viewModel::addSpinItem,
                            onRemoveItem = viewModel::removeSpinItem,
                            onSaveSetlist = viewModel::saveSpinSetlist,
                            onLoadSetlist = viewModel::loadSpinSetlist,
                            onDeleteSetlist = viewModel::deleteSpinSetlist,
                            onShowToast = viewModel::showToast
                        )
                    }
                }
            }
        }

        // Toast mengambang di bagian atas layar, selaras dengan #toast HTML
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = ButtonZinc800,
                border = BorderStroke(1.dp, ButtonZinc700),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = toastMessage.orEmpty(),
                    color = TextWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }

    // Modal 1: Catatan Kartu Atas
    if (showHeroNoteModal) {
        val currentHero = heroResult
        HeroNoteBottomSheet(
            title = currentHero?.task?.title ?: "Catatan Kegiatan",
            subtitle = currentHero?.let {
                "${ScheduleDateUtils.formatHeaderDate(selectedDate)} · ${ScheduleDateUtils.formatTimeRange(it.task)}"
            }.orEmpty(),
            noteDraft = heroNoteDraft,
            onNoteChange = viewModel::updateHeroNoteDraft,
            onDismiss = viewModel::closeHeroNoteModal,
            onSave = viewModel::saveHeroNote
        )
    }

    // Modal 2: Daftar Kegiatan Harian
    if (showDayListModal) {
        DayTasksBottomSheet(
            dateIso = selectedDate,
            tasks = tasks,
            nowMinutes = clockTickMinutes,
            onDismiss = viewModel::closeDayListModal,
            onAddClick = { viewModel.openAddTaskForm(selectedDate) },
            onToggleDone = { task -> viewModel.toggleTaskDone(task, selectedDate) },
            onEditClick = { task -> viewModel.openEditTaskForm(task) },
            onDeleteClick = viewModel::deleteTask
        )
    }

    // Modal 3: Tambah / Edit Kegiatan
    taskForm?.let { form ->
        TaskFormBottomSheet(
            form = form,
            onUpdate = viewModel::updateTaskForm,
            onPickImage = viewModel::onPickTaskImage,
            onClearImage = viewModel::clearTaskImage,
            onPickAudio = viewModel::onPickTaskAudio,
            onTestRingtone = viewModel::testRingtone,
            onDismiss = viewModel::closeTaskForm,
            onSave = viewModel::saveTaskForm
        )
    }

    // Modal 4: Tambah / Edit Catatan
    noteForm?.let { form ->
        NoteFormBottomSheet(
            form = form,
            onUpdate = viewModel::updateNoteForm,
            onDismiss = viewModel::closeNoteForm,
            onSave = viewModel::saveNoteForm
        )
    }
}

@Composable
private fun BottomNavBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    Surface(
        color = AndroidSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = AndroidBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val active = tab == activeTab
                    val tint = if (active) AccentAmber else TextZinc400
                    Surface(
                        onClick = { onSelectTab(tab) },
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("nav_tab_${tab.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tabIcon(tab),
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = tab.label,
                                color = tint,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab): ImageVector = when (tab) {
    AppTab.HOME -> Icons.Outlined.CalendarMonth
    AppTab.NOTES -> Icons.Outlined.Description
    AppTab.SPIN -> Icons.Outlined.PieChart
}
