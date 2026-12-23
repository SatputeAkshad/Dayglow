package com.daytoday.dayglow.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.daytoday.dayglow.data.DailyReview
import com.daytoday.dayglow.data.DayglowDatabase
import com.daytoday.dayglow.data.Task
import com.daytoday.dayglow.data.WaterStore
import com.daytoday.dayglow.reminder.cancelWaterReminder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class DayglowViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = DayglowDatabase.get(app).dao()

    val tasks: StateFlow<List<Task>> = dao.observeTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Today as an epoch day; refreshed whenever the app returns to the foreground. */
    val today = MutableStateFlow(LocalDate.now().toEpochDay())

    val review: StateFlow<DailyReview?> = today
        .flatMapLatest { dao.observeReview(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val now = MutableStateFlow(LocalDateTime.now())
    val water = MutableStateFlow(WaterStore.read(app, today.value))

    fun drink(deltaMl: Int) {
        refreshDay()
        if (deltaMl > 0) cancelWaterReminder(getApplication())
        water.value = WaterStore.add(getApplication(), today.value, deltaMl)
    }

    fun setWaterGoal(goalMl: Int) {
        refreshDay()
        WaterStore.setGoal(getApplication(), goalMl)
        water.value = WaterStore.read(getApplication(), today.value)
    }

    fun refreshDay() {
        now.value = LocalDateTime.now()
        today.value = LocalDate.now().toEpochDay()
        water.value = WaterStore.read(getApplication(), today.value)
    }

    fun save(task: Task) = viewModelScope.launch {
        if (task.id == 0L) dao.insertTask(task) else dao.updateTask(task)
    }

    fun quickAdd(title: String) {
        val clean = title.trim()
        if (clean.isNotEmpty()) save(Task(title = clean, dueDay = today.value))
    }

    fun toggle(task: Task) = viewModelScope.launch {
        val nowDone = !task.isDone
        dao.updateTask(
            task.copy(
                isDone = nowDone,
                completedAt = if (nowDone) System.currentTimeMillis() else null,
            ),
        )
    }

    fun delete(task: Task) = viewModelScope.launch { dao.deleteTask(task) }

    fun moveToTomorrow(task: Task) = save(task.copy(dueDay = today.value + 1))

    fun saveReflection(text: String) = viewModelScope.launch {
        dao.upsertReview(DailyReview(day = today.value, reflection = text.trim()))
    }
}
