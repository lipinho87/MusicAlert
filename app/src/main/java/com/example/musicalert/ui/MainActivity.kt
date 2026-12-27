package com.example.musicalert.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.musicalert.di.ServiceLocator
import com.example.musicalert.notification.NotificationHelper
import com.example.musicalert.ui.theme.MusicAlertTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.init(this)

        setContent {
            MusicAlertTheme {
                MainScreen()
            }
        }
    }
}