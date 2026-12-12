
package com.workineh.snoozesense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.workineh.snoozesense.core.navigation.SnoozeNavHost
import com.workineh.snoozesense.ui.theme.SnoozeSenseTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            SnoozeSenseTheme {
                SnoozeNavHost()
            }
        }
    }
}
