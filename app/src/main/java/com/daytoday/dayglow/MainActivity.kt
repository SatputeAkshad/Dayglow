package com.daytoday.dayglow

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.daytoday.dayglow.ui.DayglowApp
import com.daytoday.dayglow.ui.DayglowTheme
import com.daytoday.dayglow.ui.DayglowViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: DayglowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The theme is always dark, so keep system bar icons light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            DayglowTheme {
                DayglowApp(viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Roll "today" over if the app was left open past midnight.
        viewModel.refreshDay()
    }
}
