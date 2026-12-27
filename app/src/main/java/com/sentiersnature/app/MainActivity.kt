package com.sentiersnature.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sentiersnature.app.ui.Navigation
import com.sentiersnature.app.ui.theme.SentiersTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SentiersTheme {
                Navigation()
            }
        }
    }
}
