package com.daytoday.dayglow.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.daytoday.dayglow.MainActivity
import com.daytoday.dayglow.R
import com.daytoday.dayglow.data.WaterStore
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

private val SLOT_HOURS = 9..21 step 2
private const val CHANNEL = "water"

fun nextSlot(now: LocalDateTime): LocalDateTime =
    SLOT_HOURS.map { now.toLocalDate().atTime(it, 0) }.firstOrNull { it.isAfter(now) }
        ?: now.toLocalDate().plusDays(1).atTime(SLOT_HOURS.first, 0)

/** Android can deliver late, so never buzz outside waking hours. */
fun shouldNotify(goalReached: Boolean, hour: Int): Boolean = !goalReached && hour in 9..21

fun cancelWaterReminder(context: Context) = NotificationManagerCompat.from(context).cancel(1)

fun canNotify(context: Context): Boolean =
    (Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED) &&
        NotificationManagerCompat.from(context).areNotificationsEnabled() &&
        NotificationManagerCompat.from(context).getNotificationChannel(CHANNEL)?.importance !=
        NotificationManager.IMPORTANCE_NONE

/** One-shot work that re-queues itself, so reminders stay on the clock instead of drifting. */
fun scheduleWaterReminder(context: Context, policy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP) {
    val now = LocalDateTime.now()
    val request = OneTimeWorkRequestBuilder<WaterWorker>()
        .setInitialDelay(Duration.between(now, nextSlot(now)).toMillis(), TimeUnit.MILLISECONDS)
        .build()
    WorkManager.getInstance(context).enqueueUniqueWork("water-reminder", policy, request)
}

class WaterWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val context = applicationContext
        val water = WaterStore.read(context, LocalDate.now().toEpochDay())
        if (shouldNotify(water.reached, LocalDateTime.now().hour) && canNotify(context)) notify(context, water.drunkMl, water.goalMl)
        scheduleWaterReminder(context, ExistingWorkPolicy.APPEND_OR_REPLACE)
        return Result.success()
    }

    @Suppress("MissingPermission") // guarded by canNotify
    private fun notify(context: Context, drunk: Int, goal: Int) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, "Water reminders", NotificationManager.IMPORTANCE_DEFAULT),
        )
        // Reuse the running screen instead of stacking a second copy over a half-typed task.
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val open = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        NotificationManagerCompat.from(context).notify(
            1,
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_water)
                .setContentTitle("Time for a glass of water")
                .setContentText("$drunk of $goal ml so far today")
                .setContentIntent(open)
                .setAutoCancel(true)
                .build(),
        )
    }
}
