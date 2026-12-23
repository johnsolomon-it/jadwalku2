package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HeroTaskResult
import com.example.data.ScheduleTask
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberBorder
import com.example.ui.theme.AccentAmberLight
import com.example.ui.theme.AndroidBg
import com.example.ui.theme.AndroidBorder
import com.example.ui.theme.AndroidCard
import com.example.ui.theme.AndroidSurface
import com.example.ui.theme.StatusDoneEmerald
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextZinc300
import com.example.ui.theme.TextZinc400
import com.example.ui.theme.TextZinc500
import com.example.ui.theme.TextZinc600
import com.example.util.ScheduleDateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.ceil

@Composable
fun HomeScreen(
    heroResult: HeroTaskResult?,
    tasks: List<ScheduleTask>,
    selectedDate: String,
    calYear: Int,
    calMonth: Int,
    onHeroClick: () -> Unit,
    onDateClick: (String) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTodayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeroCard(
                    heroResult = heroResult,
                    selectedDate = selectedDate,
                    onClick = onHeroClick,
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                )
                CalendarCard(
                    tasks = tasks,
                    selectedDate = selectedDate,
                    calYear = calYear,
                    calMonth = calMonth,
                    onDateClick = onDateClick,
                    onPrevMonth = onPrevMonth,
                    onNextMonth = onNextMonth,
                    onTodayClick = onTodayClick,
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeroCard(
                    heroResult = heroResult,
                    selectedDate = selectedDate,
                    onClick = onHeroClick,
                    modifier = Modifier
                        .weight(0.44f)
                        .heightIn(min = 200.dp)
                        .fillMaxWidth()
                )
                CalendarCard(
                    tasks = tasks,
                    selectedDate = selectedDate,
                    calYear = calYear,
                    calMonth = calMonth,
                    onDateClick = onDateClick,
                    onPrevMonth = onPrevMonth,
                    onNextMonth = onNextMonth,
                    onTodayClick = onTodayClick,
                    modifier = Modifier
                        .weight(0.56f)
                        .fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun HeroCard(
    heroResult: HeroTaskResult?,
    selectedDate: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgPath = heroResult?.task?.imagePath.orEmpty()
    val bgBitmap by produceState<ImageBitmap?>(initialValue = null, bgPath) {
        value = if (bgPath.isNotBlank()) {
            withContext(Dispatchers.IO) {
                try {
                    val file = File(bgPath)
                    if (file.exists()) {
                        BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                    } else null
                } catch (_: Exception) {
                    null
                }
            }
        } else null
    }

    val statusText = heroResult?.status ?: "Kosong"
    val statusDotColor = when {
        heroResult == null -> TextZinc600
        statusText == "Selesai" -> StatusDoneEmerald
        else -> AccentAmber
    }

    val titleText = heroResult?.task?.title ?: "Tidak ada kegiatan"
    val notePreviewText = when {
        heroResult == null -> "Ketuk tanggal di kalender untuk menambah atau mengatur kegiatan."
        heroResult.task.note.isNotBlank() -> heroResult.task.note
        else -> "Ketuk kartu ini untuk menambahkan catatan."
    }
    val timeLabel = heroResult?.let { ScheduleDateUtils.formatTimeRange(it.task) } ?: "--:--"

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("hero_card"),
        shape = RoundedCornerShape(16.dp),
        color = AndroidSurface,
        border = BorderStroke(1.dp, AndroidBorder)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Layer gambar latar jika tersedia
            bgBitmap?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = "Gambar latar kartu agenda",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to AndroidBg.copy(alpha = 0.65f),
                                    0.5f to AndroidBg.copy(alpha = 0.80f),
                                    1.0f to AndroidBg.copy(alpha = 0.95f)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header tipis kartu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusDotColor)
                        )
                        Text(
                            text = statusText.uppercase(),
                            color = TextZinc300,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.3.sp
                        )
                    }
                    Text(
                        text = ScheduleDateUtils.formatHeaderDate(selectedDate),
                        color = TextZinc400,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Fokus utama: judul & catatan
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = notePreviewText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        ),
                        color = TextZinc400,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Footer bersih
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.10f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = "Waktu kegiatan",
                                tint = AccentAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = timeLabel,
                                color = TextZinc300,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (heroResult?.task?.alarm == true) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = "Alarm aktif",
                                    tint = AccentAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Catatan",
                                color = AccentAmberLight.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = AccentAmberLight.copy(alpha = 0.9f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarCard(
    tasks: List<ScheduleTask>,
    selectedDate: String,
    calYear: Int,
    calMonth: Int,
    onDateClick: (String) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTodayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monthTitle = "${ScheduleDateUtils.MONTH_NAMES_ID[calMonth]} $calYear"
    val firstDayOffset = ScheduleDateUtils.getFirstDayOffset(calYear, calMonth)
    val daysInMonth = ScheduleDateUtils.getDaysInMonth(calYear, calMonth)
    val todayIso = ScheduleDateUtils.getTodayIso()
    val totalCells = firstDayOffset + daysInMonth
    val rowCount = ceil(totalCells / 7.0).toInt().coerceAtLeast(5)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = AndroidSurface,
        border = BorderStroke(1.dp, AndroidBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            // Header bulan & kontrol navigasi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthTitle,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Tombol "Hari Ini" dengan touch target >= 48dp
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTodayClick)
                            .testTag("btn_today"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AndroidCard)
                                .border(1.dp, AndroidBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Hari Ini",
                                color = TextZinc300,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Tombol bulan sebelumnya dengan touch target >= 48dp
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onPrevMonth)
                            .testTag("btn_prev_month"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AndroidCard)
                                .border(1.dp, AndroidBorder, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Bulan sebelumnya",
                                tint = TextZinc300,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Tombol bulan berikutnya dengan touch target >= 48dp
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onNextMonth)
                            .testTag("btn_next_month"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AndroidCard)
                                .border(1.dp, AndroidBorder, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Bulan berikutnya",
                                tint = TextZinc300,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Nama hari (MIN - SAB)
            Row(modifier = Modifier.fillMaxWidth()) {
                ScheduleDateUtils.DAY_SHORT_HEADERS_ID.forEach { dayName ->
                    Text(
                        text = dayName.uppercase(),
                        color = TextZinc500,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Grid tanggal
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (row in 0 until rowCount) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - firstDayOffset + 1
                            if (dayNum < 1 || dayNum > daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val iso = ScheduleDateUtils.formatIso(calYear, calMonth, dayNum)
                                val hasTasks = ScheduleDateUtils.getTasksForDate(tasks, iso).isNotEmpty()
                                val isSelected = iso == selectedDate
                                val isToday = iso == todayIso

                                val bgColor = when {
                                    isSelected -> AccentAmber
                                    isToday -> AndroidCard
                                    else -> Color.Transparent
                                }
                                val borderColor = when {
                                    !isSelected && isToday -> AccentAmberBorder
                                    else -> Color.Transparent
                                }
                                val textColor = when {
                                    isSelected -> TextOnAccent
                                    isToday -> AccentAmberLight
                                    else -> TextZinc300
                                }
                                val dotColor = if (isSelected) TextOnAccent else AccentAmber

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(bgColor)
                                        .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                                        .clickable { onDateClick(iso) }
                                        .testTag("calendar_day_$iso"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            color = textColor,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        if (hasTasks) {
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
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
    }
}
