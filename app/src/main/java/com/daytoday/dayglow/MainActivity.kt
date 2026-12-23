package com.daytoday.dayglow

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.activity.result.contract.ActivityResultContracts
import com.daytoday.dayglow.reminder.canNotify
import com.daytoday.dayglow.reminder.scheduleWaterReminder
import com.daytoday.dayglow.ui.DayglowApp
import com.daytoday.dayglow.ui.DayglowTheme
import com.daytoday.dayglow.ui.DayglowViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: DayglowViewModel by viewModels()

    private val askNotifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { viewModel.refreshDay() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The theme is always dark, so keep system bar icons light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // Keeps the sun, next-reminder time and "today" current while the app stays open.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (true) {
                    viewModel.refreshDay()
                    delay(60_000)
                }
            }
        }
        scheduleWaterReminder(this)
        if (Build.VERSION.SDK_INT >= 33 && savedInstanceState == null && !canNotify(this)) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            DayglowTheme {
                DayglowApp(viewModel)
            }
        }
    }
}
