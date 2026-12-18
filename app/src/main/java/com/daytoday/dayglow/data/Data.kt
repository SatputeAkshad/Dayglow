package com.daytoday.dayglow.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Priority levels stored in [Task.priority]. */
object Priority {
    const val NONE = 0
    const val LOW = 1
    const val MEDIUM = 2
    const val HIGH = 3
}

/**
 * A single task. [dueDay] is a local-date epoch day (LocalDate.toEpochDay) so
 * "today" comparisons never depend on time zones or clock times.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueDay: Long? = null,
    val priority: Int = Priority.NONE,
    val isDone: Boolean = false,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
)

/** One end-of-day reflection per day, keyed by epoch day. */
@Entity(tableName = "daily_reviews")
data class DailyReview(
    @PrimaryKey val day: Long,
    val reflection: String,
)

@Dao
interface DayglowDao {
    @Query("SELECT * FROM tasks")
    fun observeTasks(): Flow<List<Task>>

    @Insert
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("SELECT * FROM daily_reviews WHERE day = :day")
    fun observeReview(day: Long): Flow<DailyReview?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReview(review: DailyReview)
}

@Database(entities = [Task::class, DailyReview::class], version = 1, exportSchema = false)
abstract class DayglowDatabase : RoomDatabase() {
    abstract fun dao(): DayglowDao

    companion object {
        @Volatile
        private var instance: DayglowDatabase? = null

        fun get(context: Context): DayglowDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DayglowDatabase::class.java,
                    "dayglow.db",
                ).build().also { instance = it }
            }
    }
}
