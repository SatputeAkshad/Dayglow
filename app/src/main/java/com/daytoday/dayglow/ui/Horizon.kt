package com.daytoday.dayglow.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.daytoday.dayglow.data.GLASS_ML
import com.daytoday.dayglow.data.GOAL_RANGE
import com.daytoday.dayglow.data.Task
import com.daytoday.dayglow.data.Water
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The day as a sky: the sun travels from 6:00 to 21:00, today's tasks sit along its path. */
@Composable
fun SunArc(now: LocalDateTime, dots: List<Task>) {
    val progress = ((now.hour + now.minute / 60f - 6f) / 15f).coerceIn(0f, 1f)
    val description = "Sun arc for the day, ${dots.count { it.isDone }} of ${dots.size} tasks done"
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
            .semantics { contentDescription = description },
    ) {
        val rx = size.width / 2 - 16.dp.toPx()
        val ry = size.height - 20.dp.toPx()
        fun point(f: Float): Offset {
            val a = PI * (1 - f)
            return Offset(size.width / 2 + rx * cos(a).toFloat(), size.height - ry * sin(a).toFloat())
        }
        drawArc(
            color = Horizon.Line,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(size.width / 2 - rx, size.height - ry),
            size = Size(rx * 2, ry * 2),
            style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 6.dp.toPx()))),
        )
        // Finished tasks first, so progress still shows when the arc is full.
        dots.sortedByDescending { it.isDone }.take(8).forEachIndexed { i, task ->
            val at = point((i + 1f) / (minOf(dots.size, 8) + 1))
            if (task.isDone) drawCircle(Horizon.Text, 5.dp.toPx(), at)
            else {
                drawCircle(Horizon.Canvas, 5.dp.toPx(), at)
                drawCircle(Horizon.Text, 5.dp.toPx(), at, style = Stroke(1.5.dp.toPx()))
            }
        }
        drawCircle(Horizon.Sun, 13.dp.toPx(), point(progress))
        drawLine(Horizon.Text, Offset(0f, size.height), Offset(size.width, size.height), 1.5.dp.toPx())
    }
}

/** Below the horizon: the water level rises toward the daily goal. */
@Composable
fun WaterPool(water: Water, reminderLine: String, onDrink: (Int) -> Unit, onSetGoal: (Int) -> Unit) {
    var editingGoal by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        Canvas(Modifier.matchParentSize()) {
            if (water.drunkMl > 0) {
                val top = size.height * (1 - water.fraction) + 6.dp.toPx()
                val step = 36.dp.toPx()
                val surface = Path().apply {
                    moveTo(0f, top)
                    var x = 0f
                    while (x < size.width) {
                        quadraticTo(x + step / 4, top - 6.dp.toPx(), x + step / 2, top)
                        quadraticTo(x + step * 3 / 4, top + 6.dp.toPx(), x + step, top)
                        x += step
                    }
                }
                val body = Path().apply {
                    addPath(surface)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawContext.canvas.save()
                drawContext.canvas.clipRect(0f, 0f, size.width, size.height)
                drawPath(body, Horizon.Deep)
                drawPath(surface, Horizon.Water, style = Stroke(2.dp.toPx()))
                drawContext.canvas.restore()
            }
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Row(
                Modifier.clickable(onClickLabel = "Change daily goal") { editingGoal = true },
                verticalAlignment = Alignment.Bottom,
            ) {
                Text("${water.drunkMl}", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "  of ${water.goalMl} ml",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Horizon.OnDeep,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            Text(reminderLine, style = MaterialTheme.typography.bodyMedium, color = Horizon.OnDeep)
            Row(
                Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (water.drunkMl > 0) {
                    TextButton(onClick = { onDrink(-GLASS_ML) }) { Text("Undo", color = Horizon.OnDeep) }
                }
                Button(
                    onClick = { onDrink(GLASS_ML) },
                    colors = ButtonDefaults.buttonColors(containerColor = Horizon.Water, contentColor = Color(0xFF0B2233)),
                ) { Text("+$GLASS_ML ml") }
            }
        }
    }

    if (editingGoal) {
        var draft by remember { mutableStateOf("${water.goalMl}") }
        val value = draft.toIntOrNull()
        AlertDialog(
            onDismissRequest = { editingGoal = false },
            title = { Text("Daily water goal") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.filter(Char::isDigit).take(4) },
                    label = { Text("ml, ${GOAL_RANGE.first} to ${GOAL_RANGE.last}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            },
            confirmButton = {
                TextButton(enabled = value != null && value in GOAL_RANGE, onClick = {
                    onSetGoal(value!!)
                    editingGoal = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingGoal = false }) { Text("Cancel") } },
        )
    }
}
