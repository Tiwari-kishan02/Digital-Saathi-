package com.digitalsaathi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.digitalsaathi.app.data.ProgressRepository
import com.digitalsaathi.app.navigation.DigitalSaathiNavGraph
import com.digitalsaathi.app.ui.theme.DigitalSaathiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val progressRepository = remember { ProgressRepository(applicationContext) }

            DigitalSaathiTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    DigitalSaathiNavGraph(progressRepository = progressRepository)
                }
            }
        }
    }
}
