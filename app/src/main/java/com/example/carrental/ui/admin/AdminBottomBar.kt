package com.example.carrental.ui.admin

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.carrental.ui.navigation.Routes

@Composable
fun AdminBottomBar(
    selectedRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedRoute == Routes.ADMIN_CARS,
            onClick = { onNavigate(Routes.ADMIN_CARS) },
            icon = {
                Icon(Icons.Default.DirectionsCar, contentDescription = null)
            },
            label = { Text("Авто") }
        )

        NavigationBarItem(
            selected = selectedRoute == Routes.ADMIN_REQUESTS,
            onClick = { onNavigate(Routes.ADMIN_REQUESTS) },
            icon = {
                Icon(Icons.Default.Assignment, contentDescription = null)
            },
            label = { Text("Заявки") }
        )

        NavigationBarItem(
            selected = selectedRoute == Routes.ADMIN_RENTALS,
            onClick = { onNavigate(Routes.ADMIN_RENTALS) },
            icon = {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
            },
            label = { Text("Аренды") }
        )

        NavigationBarItem(
            selected = selectedRoute == Routes.ADMIN_USERS,
            onClick = { onNavigate(Routes.ADMIN_USERS) },
            icon = {
                Icon(Icons.Default.People, contentDescription = null)
            },
            label = { Text("Пользователи") }
        )
    }
}