package com.focuslearn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focuslearn.app.ui.navigation.FocusLearnNavHost
import com.focuslearn.app.ui.theme.FocusLearnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as FocusLearnApp).container

        setContent {
            val themeMode by container.preferences.themeMode.collectAsStateWithLifecycle()
            FocusLearnTheme(themeMode = themeMode) {
                FocusLearnNavHost(container = container)
            }
        }
    }
}
