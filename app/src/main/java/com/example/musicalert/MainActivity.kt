package com.example.musicalert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import com.example.musicalert.ui.theme.MusicAlertTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusicAlertTheme {
                Text(text = "MusicAlert", modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
