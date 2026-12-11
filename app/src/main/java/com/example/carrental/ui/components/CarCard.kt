package com.example.carrental.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.carrental.domain.model.Car
import com.example.carrental.domain.model.DriveType
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CarCard(
    car: Car,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            CarPhoto(
                photoPath = car.photoPath,
                contentDescription = car.fullName
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${formatPrice(car.pricePerDay)} ₽ / день",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = car.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = driveTypeName(car.driveType),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "${car.horsepower} л.с.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Text(
                    text = "${car.year} год",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatPrice(price: Long): String {
    return NumberFormat.getIntegerInstance(Locale("ru", "RU"))
        .format(price)
}

fun driveTypeName(driveType: DriveType): String {
    return when (driveType) {
        DriveType.FWD -> "Передний привод"
        DriveType.RWD -> "Задний привод"
        DriveType.AWD -> "Полный привод"
    }
}