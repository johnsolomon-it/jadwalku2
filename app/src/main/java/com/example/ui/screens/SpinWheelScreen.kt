package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.SpinItemEntity
import com.example.data.SpinSetlist
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberBorder
import com.example.ui.theme.AccentAmberLight
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.AndroidBg
import com.example.ui.theme.AndroidBorder
import com.example.ui.theme.AndroidCard
import com.example.ui.theme.AndroidSurface
import com.example.ui.theme.ButtonZinc800
import com.example.ui.theme.DangerRed
import com.example.ui.theme.SpinWheelColors
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TextZinc200
import com.example.ui.theme.TextZinc400
import com.example.ui.theme.TextZinc500
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpinWheelScreen(
    items: List<SpinItemEntity>,
    setlists: List<SpinSetlist>,
    resultText: String,
    onResultChange: (String) -> Unit,
    onAddItem: (String) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onSaveSetlist: (String) -> Unit,
    onLoadSetlist: (SpinSetlist) -> Unit,
    onDeleteSetlist: (String) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val angleAnim = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var newItemText by remember { mutableStateOf("") }
    var newSetlistName by remember { mutableStateOf("") }

    fun spinNow() {
        if (isSpinning) return
        if (items.size < 2) {
            onShowToast("Minimal 2 pilihan")
            return
        }
        isSpinning = true
        onResultChange("Memutar...")
        val startAngle = angleAnim.value
        val extraDegrees = 360f * (5f + Random.nextFloat() * 3f)
        val targetAngle = startAngle + extraDegrees

        scope.launch {
            angleAnim.animateTo(
                targetValue = targetAngle,
                animationSpec = tween(
                    durationMillis = 2600,
                    // Mendekati kurva 1 - (1 - t)^3 ease-out dari HTML
                    easing = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f)
                )
            )
            val finalAngle = angleAnim.value
            val sliceDeg = 360f / items.size
            // Penunjuk berada di atas (270 derajat)
            val norm = ((270f - finalAngle) % 360f + 360f) % 360f
            val idx = floor(norm / sliceDeg).toInt().coerceIn(0, items.lastIndex)
            onResultChange("Hasil: ${items[idx].label}")
            isSpinning = false
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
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

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "Spin Wheel",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Acak pilihan & simpan setlist berbeda",
                    color = TextZinc400,
                    fontSize = 12.sp
                )
            }

            // Kartu Roda Putar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AndroidSurface,
                border = BorderStroke(1.dp, AndroidBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(228.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Segitiga penunjuk amber di bagian atas
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-6).dp)
                                .size(width = 20.dp, height = 16.dp)
                                .zIndex(2f)
                        ) {
                            val path = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width / 2f, size.height)
                                close()
                            }
                            drawPath(path, color = AccentAmber)
                        }

                        // Roda kanvas
                        SpinWheelCanvas(
                            labels = items.map { it.label },
                            rotationDeg = angleAnim.value,
                            modifier = Modifier.size(224.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = resultText,
                            color = AccentAmberLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = { spinNow() },
                        enabled = !isSpinning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_spin_now"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentAmber,
                            contentColor = TextOnAccent,
                            disabledContainerColor = AccentAmber.copy(alpha = 0.6f),
                            disabledContentColor = TextOnAccent
                        )
                    ) {
                        Text(
                            text = "Putar Roda",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Kartu Kelola Item Spin
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AndroidSurface,
                border = BorderStroke(1.dp, AndroidBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newItemText,
                            onValueChange = { newItemText = it },
                            placeholder = { Text("Tambah pilihan...", fontSize = 13.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newItemText.isNotBlank()) {
                                        onAddItem(newItemText)
                                        newItemText = ""
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("spin_item_input")
                        )

                        Button(
                            onClick = {
                                if (newItemText.isNotBlank()) {
                                    onAddItem(newItemText)
                                    newItemText = ""
                                }
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("btn_add_spin_item"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ButtonZinc800,
                                contentColor = TextWhite
                            ),
                            border = BorderStroke(1.dp, AndroidBorder),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Text("Tambah", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    if (items.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AndroidCard)
                                        .border(1.dp, AndroidBorder, RoundedCornerShape(8.dp))
                                        .padding(start = 10.dp, end = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.label,
                                        color = TextZinc200,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onRemoveItem(item.id) }
                                            .testTag("remove_spin_item_${item.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Hapus ${item.label}",
                                            tint = TextZinc500,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Kartu Setlist Tersimpan
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AndroidSurface,
                border = BorderStroke(1.dp, AndroidBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SETLIST TERSIMPAN",
                        color = TextZinc400,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newSetlistName,
                            onValueChange = { newSetlistName = it },
                            placeholder = {
                                Text(
                                    "Nama setlist (mis: Makan Siang)",
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = textFieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("spin_setlist_name_input")
                        )

                        Button(
                            onClick = {
                                onSaveSetlist(newSetlistName)
                                if (newSetlistName.isNotBlank() && items.isNotEmpty()) {
                                    newSetlistName = ""
                                }
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("btn_save_setlist"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentAmberSoft,
                                contentColor = AccentAmberLight
                            ),
                            border = BorderStroke(1.dp, AccentAmberBorder),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Text("Simpan", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (setlists.isEmpty()) {
                        Text(
                            text = "Belum ada setlist tersimpan.",
                            color = TextZinc500,
                            fontSize = 12.sp
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            setlists.forEach { setlist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AndroidCard)
                                        .border(1.dp, AndroidBorder, RoundedCornerShape(12.dp))
                                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onLoadSetlist(setlist) }
                                            .padding(vertical = 6.dp)
                                            .testTag("load_setlist_${setlist.id}")
                                    ) {
                                        Text(
                                            text = setlist.name,
                                            color = TextWhite,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${setlist.items.size} pilihan",
                                            color = TextZinc500,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onDeleteSetlist(setlist.id) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("delete_setlist_${setlist.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Hapus",
                                            color = DangerRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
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

@Composable
private fun SpinWheelCanvas(
    labels: List<String>,
    rotationDeg: Float,
    modifier: Modifier = Modifier
) {
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.White.toArgb()
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val emptyPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TextZinc400.toArgb()
            textAlign = Paint.Align.CENTER
        }
    }

    Canvas(modifier = modifier) {
        val diameter = size.minDimension
        val radius = diameter / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val wheelRadius = radius - 4.dp.toPx()
        val topLeft = Offset(center.x - wheelRadius, center.y - wheelRadius)
        val arcSize = Size(wheelRadius * 2f, wheelRadius * 2f)

        if (labels.isEmpty()) {
            drawCircle(
                color = AndroidCard,
                radius = wheelRadius,
                center = center
            )
            drawIntoCanvas { canvas ->
                emptyPaint.textSize = 13.sp.toPx()
                canvas.nativeCanvas.drawText(
                    "Tambah pilihan",
                    center.x,
                    center.y + 5.dp.toPx(),
                    emptyPaint
                )
            }
            return@Canvas
        }

        val sweepDeg = 360f / labels.size
        labels.forEachIndexed { index, label ->
            val startDeg = rotationDeg + index * sweepDeg
            val sliceColor = SpinWheelColors[index % SpinWheelColors.size]

            drawArc(
                color = sliceColor,
                startAngle = startDeg,
                sweepAngle = sweepDeg,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )
            drawArc(
                color = AndroidBg,
                startAngle = startDeg,
                sweepAngle = sweepDeg,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = 2.dp.toPx())
            )

            // Gambar teks label terputar pada sudut tengah potongan roda
            val midDeg = startDeg + sweepDeg / 2f
            drawIntoCanvas { canvas ->
                val native = canvas.nativeCanvas
                native.save()
                native.translate(center.x, center.y)
                native.rotate(midDeg)
                labelPaint.textSize = 11.5.sp.toPx()
                native.drawText(
                    label.take(14),
                    wheelRadius - 14.dp.toPx(),
                    4.dp.toPx(),
                    labelPaint
                )
                native.restore()
            }
        }
    }
}
