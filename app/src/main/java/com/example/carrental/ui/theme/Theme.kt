package com.example.carrental.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CarRentalColorScheme = lightColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF2457C5),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = androidx.compose.ui.graphics.Color(0xFF52627A),
    background = androidx.compose.ui.graphics.Color(0xFFF7F8FA),
    surface = androidx.compose.ui.graphics.Color.White,
    onBackground = androidx.compose.ui.graphics.Color(0xFF171A21),
    onSurface = androidx.compose.ui.graphics.Color(0xFF171A21),
    error = androidx.compose.ui.graphics.Color(0xFFBA1A1A)
)

@Composable
fun CarRentalTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CarRentalColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
