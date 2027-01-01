package com.agasmus.quranfirst

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.agasmus.quranfirst.platform.android.QuranFirstApplication
import com.agasmus.quranfirst.presentation.QuranFirstRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 26, 32)
        window.navigationBarColor = android.graphics.Color.rgb(8, 26, 32)
        val app = application as QuranFirstApplication
        setContent {
            MaterialTheme {
                QuranFirstRoot(app.container.onboardingCoordinator, lifecycle)
            }
        }
    }
}
