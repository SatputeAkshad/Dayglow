package com.daytoday.dayglow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.daytoday.dayglow.data.DailyReview
import com.daytoday.dayglow.data.Task
import com.daytoday.dayglow.data.Water
import com.daytoday.dayglow.reminder.canNotify
import com.daytoday.dayglow.reminder.nextSlot
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDateTime

private val ListPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp)

private val openTaskOrder = compareByDescending<Task> { it.priority }
    .thenBy { it.dueDay ?: Long.MAX_VALUE }
    .thenBy { it.createdAt }

// ───────────────────────── Today ─────────────────────────

@Composable
fun TodayScreen(
    tasks: List<Task>,
    today: Long,
    now: LocalDateTime,
    water: Water,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onQuickAdd: (String) -> Unit,
    onDrink: (Int) -> Unit,
    onSetGoal: (Int) -> Unit,
) {
    // Everything open that is due today or earlier, most important first.
    val actionable = tasks.filter { !it.isDone && it.dueDay != null && it.dueDay <= today }.sortedWith(openTaskOrder)
    val doneToday = tasks.filter { it.isDone && it.completedAt?.let(::epochDayOf) == today }
    val undated = tasks.count { !it.isDone && it.dueDay == null }

    var draft by rememberSaveable { mutableStateOf("") }
    val submit = {
        onQuickAdd(draft)
        draft = ""
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = ListPadding) {
        item {
            val left = actionable.size
            Column(Modifier.padding(top = 24.dp, bottom = 8.dp)) {
                Text(headerDate(today), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    when {
                        left > 0 -> "$left thing${if (left == 1) "" else "s"} left today"
                        doneToday.isNotEmpty() -> "All done for today"
                        else -> "A clear day"
                    },
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            SunArc(now, actionable + doneToday)
            val context = LocalContext.current
            val reminderLine = when {
                water.reached -> "Goal reached"
                !canNotify(context) -> "Notifications are off"
                else -> nextSlot(now).let {
                    "Next reminder ${if (it.toLocalDate() == now.toLocalDate()) "" else "tomorrow "}${it.hour}:00"
                }
            }
            WaterPool(water, reminderLine, onDrink, onSetGoal)
        }
        item {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Add a task for today") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                trailingIcon = {
                    IconButton(onClick = { submit() }, enabled = draft.isNotBlank()) {
                        Icon(Icons.Filled.Add, contentDescription = "Add task")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )
        }

        if (actionable.isNotEmpty()) {
            item { SectionHeader("To do") }
            items(actionable, key = { "open-${it.id}" }) { task ->
                TaskRow(task, today, onToggle = { onToggle(task) }, onClick = { onEdit(task) })
            }
        }
        if (doneToday.isNotEmpty()) {
            item { SectionHeader("Done today") }
            items(doneToday, key = { "done-${it.id}" }) { task ->
                TaskRow(task, today, onToggle = { onToggle(task) }, onClick = { onEdit(task) }, showDue = false)
            }
        }
        if (undated > 0) {
            item {
                Text(
                    "$undated task${if (undated == 1) "" else "s"} without a date live in the Tasks tab.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 20.dp),
                )
            }
        }
    }
}

// ───────────────────────── All tasks ─────────────────────────

private enum class TaskFilter(val label: String) { Open("Open"), Done("Done"), All("All") }

@Composable
fun AllTasksScreen(
    tasks: List<Task>,
    today: Long,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(TaskFilter.Open) }
    val shown = when (filter) {
        TaskFilter.Open -> tasks.filter { !it.isDone }.sortedWith(openTaskOrder)
        TaskFilter.Done -> tasks.filter { it.isDone }.sortedByDescending { it.completedAt ?: 0L }
        TaskFilter.All -> tasks.sortedWith(compareBy<Task> { it.isDone }.then(openTaskOrder))
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = ListPadding) {
        item { ScreenTitle(title = "Tasks", subtitle = "${tasks.count { !it.isDone }} open") }
        item {
            Row(
                Modifier.padding(top = 14.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskFilter.entries.forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f.label) })
                }
            }
        }
        if (shown.isEmpty()) {
            item {
                EmptyState(
                    title = if (filter == TaskFilter.Done) "Nothing finished yet" else "No tasks here",
                    body = if (filter == TaskFilter.Done) "Completed tasks will collect here."
                    else "Tap + to capture your first task.",
                )
            }
        }
        items(shown, key = { it.id }) { task ->
            TaskRow(task, today, onToggle = { onToggle(task) }, onClick = { onEdit(task) })
        }
    }
}

// ───────────────────────── Upcoming ─────────────────────────

@Composable
fun UpcomingScreen(
    tasks: List<Task>,
    today: Long,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
) {
    val open = tasks.filter { !it.isDone && it.dueDay != null }
    val overdue = open.filter { it.dueDay!! < today }.sortedWith(openTaskOrder)
    val byDay = open.filter { it.dueDay!! >= today }.groupBy { it.dueDay!! }.toSortedMap()

    LazyColumn(Modifier.fillMaxSize(), contentPadding = ListPadding) {
        item { ScreenTitle(title = "Upcoming", subtitle = "Deadlines and dates") }
        if (overdue.isEmpty() && byDay.isEmpty()) {
            item {
                EmptyState(
                    title = "Nothing on the horizon",
                    body = "Tasks with a due date show up here, grouped by day.",
                )
            }
        }
        if (overdue.isNotEmpty()) {
            item { SectionHeader("Overdue") }
            items(overdue, key = { "over-${it.id}" }) { task ->
                TaskRow(task, today, onToggle = { onToggle(task) }, onClick = { onEdit(task) })
            }
        }
        byDay.forEach { (day, dayTasks) ->
            item(key = "head-$day") {
                SectionHeader(if (day - today <= 1) "${dayLabel(day, today)} · ${headerDate(day)}" else headerDate(day))
            }
            items(dayTasks.sortedWith(openTaskOrder), key = { "up-${it.id}" }) { task ->
                TaskRow(task, today, onToggle = { onToggle(task) }, onClick = { onEdit(task) }, showDue = false)
            }
        }
    }
}

// ───────────────────────── Daily review ─────────────────────────

@Composable
fun ReviewScreen(
    tasks: List<Task>,
    today: Long,
    review: DailyReview?,
    onToggle: (Task) -> Unit,
    onEdit: (Task) -> Unit,
    onMoveToTomorrow: (Task) -> Unit,
    onSaveReflection: (String) -> Unit,
) {
    val completed = tasks.filter { it.isDone && it.completedAt?.let(::epochDayOf) == today }
    val stillOpen = tasks.filter { !it.isDone && it.dueDay != null && it.dueDay <= today }.sortedWith(openTaskOrder)
    val savedText = review?.reflection.orEmpty()
    var reflection by rememberSaveable(savedText) { mutableStateOf(savedText) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = ListPadding) {
        item { ScreenTitle(title = "Daily review", subtitle = headerDate(today)) }
        item {
            Text(
                "${completed.size} completed · ${stillOpen.size} still open",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 8.dp),
            )
        }

        if (completed.isNotEmpty()) {
            item { SectionHeader("Completed") }
            items(completed, key = { "c-${it.id}" }) { task ->
                TaskRow(task, today, onToggle = { onToggle(task) }, onClick = { onEdit(task) }, showDue = false)
            }
        }
        if (stillOpen.isNotEmpty()) {
            item { SectionHeader("Still open") }
            items(stillOpen, key = { "o-${it.id}" }) { task ->
                TaskRow(
                    task, today,
                    onToggle = { onToggle(task) },
                    onClick = { onEdit(task) },
                    trailing = {
                        TextButton(onClick = { onMoveToTomorrow(task) }) { Text("Tomorrow") }
                    },
                )
            }
        }
        if (completed.isEmpty() && stillOpen.isEmpty()) {
            item {
                EmptyState(
                    title = "Nothing to review yet",
                    body = "Finish a task or two and today's summary will appear here.",
                )
            }
        }

        item { SectionHeader("Reflection") }
        item {
            OutlinedTextField(
                value = reflection,
                onValueChange = { reflection = it },
                placeholder = { Text("How did today go?") },
                minLines = 3,
                maxLines = 6,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Button(
                onClick = { onSaveReflection(reflection) },
                enabled = reflection.trim() != savedText,
                modifier = Modifier.padding(top = 12.dp),
            ) { Text(if (savedText.isEmpty()) "Save reflection" else "Update reflection") }
        }
    }
}
