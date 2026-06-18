package com.vku.learnverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vku.learnverse.ui.theme.LearnverseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LearnverseTheme(
                darkTheme = false,
                dynamicColor = false
            ) {
                LearnVerseApp()
            }
        }
    }
}
