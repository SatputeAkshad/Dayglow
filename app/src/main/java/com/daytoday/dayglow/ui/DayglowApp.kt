package com.daytoday.dayglow.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daytoday.dayglow.data.Task

private enum class Tab(val label: String, val icon: ImageVector) {
    Today("Today", Icons.Filled.Today),
    Tasks("Tasks", Icons.Filled.Checklist),
    Upcoming("Upcoming", Icons.Filled.Event),
    Review("Review", Icons.Filled.NightsStay),
}

/** Wraps the task being edited so "new task" (null) is distinguishable from "nothing open". */
private data class EditorTarget(val task: Task?)

@Composable
fun DayglowApp(vm: DayglowViewModel) {
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val today by vm.today.collectAsStateWithLifecycle()
    val review by vm.review.collectAsStateWithLifecycle()

    val now by vm.now.collectAsStateWithLifecycle()
    val water by vm.water.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var editor by remember { mutableStateOf<EditorTarget?>(null) }

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = androidx.compose.ui.graphics.Color(0xFF111214)) {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { androidx.compose.material3.Text(t.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (tab != Tab.Review) {
                FloatingActionButton(onClick = { editor = EditorTarget(null) }) {
                    Icon(Icons.Filled.Add, contentDescription = "New task")
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (tab) {
                Tab.Today -> TodayScreen(
                    tasks, today, now, water,
                    onToggle = vm::toggle,
                    onEdit = { editor = EditorTarget(it) },
                    onQuickAdd = vm::quickAdd,
                    onDrink = vm::drink,
                    onSetGoal = vm::setWaterGoal,
                )
                Tab.Tasks -> AllTasksScreen(tasks, today, onToggle = vm::toggle, onEdit = { editor = EditorTarget(it) })
                Tab.Upcoming -> UpcomingScreen(tasks, today, onToggle = vm::toggle, onEdit = { editor = EditorTarget(it) })
                Tab.Review -> ReviewScreen(
                    tasks, today, review,
                    onToggle = vm::toggle,
                    onEdit = { editor = EditorTarget(it) },
                    onMoveToTomorrow = vm::moveToTomorrow,
                    onSaveReflection = vm::saveReflection,
                )
            }
        }
    }

    editor?.let { target ->
        TaskEditorSheet(
            initial = target.task,
            today = today,
            onDismiss = { editor = null },
            onSave = {
                vm.save(it)
                editor = null
            },
            onDelete = {
                vm.delete(it)
                editor = null
            },
        )
    }
}
