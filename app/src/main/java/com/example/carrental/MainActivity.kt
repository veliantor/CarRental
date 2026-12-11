package com.example.carrental

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.carrental.ui.navigation.AppNavigation
import com.example.carrental.ui.theme.CarRentalTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CarRentalTheme {
                AppNavigation()
            }
        }
    }
}
