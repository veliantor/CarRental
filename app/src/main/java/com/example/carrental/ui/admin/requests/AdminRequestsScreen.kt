package com.example.carrental.ui.admin.requests

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.carrental.data.local.model.AdminVerificationRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.carrental.ui.admin.AdminBottomBar
import com.example.carrental.ui.navigation.Routes

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AdminRequestsScreen(
    viewModel: AdminRequestsViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedRequest by remember {
        mutableStateOf<AdminVerificationRequest?>(null)
    }

    var rejectRequest by remember {
        mutableStateOf<AdminVerificationRequest?>(null)
    }

    var rejectComment by remember {
        mutableStateOf("")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Заявки на проверку") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        },
        bottomBar = {
            AdminBottomBar(
                selectedRoute = Routes.ADMIN_REQUESTS,
                onNavigate = onNavigate
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Ожидают проверки: ${state.requests.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            state.message?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.requests.isEmpty() -> {
                    Text(
                        text = "Нет заявок, ожидающих проверки",
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.requests,
                            key = { it.id }
                        ) { request ->
                            RequestCard(
                                request = request,
                                onClick = {
                                    selectedRequest = request
                                }
                            )
                        }
                    }
                }
            }
        }
    }


    selectedRequest?.let { request ->
        AlertDialog(
            onDismissRequest = { selectedRequest = null },
            title = { Text("Проверка документов") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ФИО: ${request.fullName}")
                    Text("Логин: ${request.login}")
                    Text("Паспорт: ${request.passportSeriesNumber}")
                    Text("Водительское удостоверение: ${request.licenseNumber}")
                    Text("Дата подачи: ${formatDate(request.createdAt)}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.approve(request.id)
                        selectedRequest = null
                    }
                ) {
                    Text("Подтвердить")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            rejectRequest = request
                            rejectComment = ""
                            selectedRequest = null
                        }
                    ) {
                        Text("Отклонить")
                    }

                    TextButton(onClick = { selectedRequest = null }) {
                        Text("Закрыть")
                    }
                }
            }
        )
    }

    rejectRequest?.let { request ->
        AlertDialog(
            onDismissRequest = { rejectRequest = null },
            title = { Text("Отклонение заявки") },
            text = {
                Column {
                    Text("Укажите причину отказа:")
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = rejectComment,
                        onValueChange = { rejectComment = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Причина отклонения") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = rejectComment.isNotBlank(),
                    onClick = {
                        viewModel.reject(request.id, rejectComment)
                        rejectRequest = null
                    }
                ) {
                    Text("Отклонить")
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectRequest = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun RequestCard(
    request: AdminVerificationRequest,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = request.fullName,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Логин: ${request.login}")
            Text("Дата подачи: ${formatDate(request.createdAt)}")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Открыть документы →",
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat(
        "dd.MM.yyyy HH:mm",
        Locale.getDefault()
    ).format(Date(timestamp))
}