package com.example.carrental.ui.admin.users

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carrental.data.local.model.AdminUser
import com.example.carrental.domain.model.VerificationStatus
import com.example.carrental.ui.admin.AdminBottomBar
import com.example.carrental.ui.navigation.Routes
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    factory: AdminUsersViewModelFactory,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val viewModel: AdminUsersViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Пользователи") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        },
        bottomBar = {
            AdminBottomBar(
                selectedRoute = Routes.ADMIN_USERS,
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
                text = "Всего пользователей: ${state.users.size}",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::updateSearch,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Поиск пользователя") },
                placeholder = { Text("ФИО, логин или email") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedStatus == null &&
                            !state.onlyWithoutRequest,
                    onClick = { viewModel.clearFilters() },
                    label = { Text("Все") }
                )

                FilterChip(
                    selected = state.onlyWithoutRequest,
                    onClick = { viewModel.selectWithoutRequest() },
                    label = { Text("Без проверки") }
                )

                VerificationStatus.entries.forEach { status ->
                    FilterChip(
                        selected = state.selectedStatus == status,
                        onClick = { viewModel.selectStatus(status) },
                        label = { Text(statusLabel(status)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.error != null -> {
                    Text(
                        text = state.error ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                state.filteredUsers.isEmpty() -> {
                    Text(
                        text = "Пользователи не найдены",
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.filteredUsers,
                            key = { it.id }
                        ) { user ->
                            AdminUserCard(user)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUserCard(user: AdminUser) {
    val formatter = NumberFormat.getIntegerInstance(Locale("ru", "RU"))

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = user.fullName,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Логин: ${user.login}")

            if (!user.email.isNullOrBlank()) {
                Text("Email: ${user.email}")
            }

            Text(
                text = "Баланс: ${formatter.format(user.balance)} ₽",
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = "Проверка документов: " +
                        verificationLabel(user.verificationStatus),
                color = verificationColor(user.verificationStatus)
            )
        }
    }
}

private fun statusLabel(status: VerificationStatus): String {
    return when (status) {
        VerificationStatus.PENDING -> "На проверке"
        VerificationStatus.APPROVED -> "Подтверждена"
        VerificationStatus.REJECTED -> "Отклонена"
    }
}

private fun verificationLabel(status: VerificationStatus?): String {
    return status?.let { statusLabel(it) } ?: "Не подавал документы"
}

@Composable
private fun verificationColor(status: VerificationStatus?) =
    when (status) {
        VerificationStatus.PENDING -> MaterialTheme.colorScheme.tertiary
        VerificationStatus.APPROVED -> MaterialTheme.colorScheme.primary
        VerificationStatus.REJECTED -> MaterialTheme.colorScheme.error
        null -> MaterialTheme.colorScheme.secondary
    }