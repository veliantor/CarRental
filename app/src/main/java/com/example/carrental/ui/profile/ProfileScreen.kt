
package com.example.carrental.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carrental.domain.model.VerificationStatus

@Composable
fun ProfileScreen(
    userId: Long,
    repository: com.example.carrental.domain.repository.ProfileRepository,
    onTopUp: () -> Unit,
    onTransactionHistory: () -> Unit,
    onMyRentals: () -> Unit,
    onLogout: () -> Unit
) {
    val factory = ProfileViewModelFactory(userId, repository)
    val viewModel: ProfileViewModel = viewModel(
        key = "profile_$userId",
        factory = factory
    )

    val state by viewModel.uiState.collectAsState()
    val form by viewModel.formState.collectAsState()

    if (state.isLoading || state.user == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp)
        ) {
            Text("Загрузка профиля...")
        }
        return
    }

    val user = state.user!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Мой профиль",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Баланс",
                    color = MaterialTheme.colorScheme.onPrimary
                )

                Text(
                    text = "${user.balance} ₽",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                Button(
                    onClick = onTopUp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Пополнить баланс")
                }
            }
        }

        OutlinedButton(
            onClick = onTransactionHistory,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("История операций")
        }

        OutlinedButton(
            onClick = onMyRentals,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Мои аренды")
        }

        Text(
            text = "Личные данные",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = user.login,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Логин") }
        )

        OutlinedTextField(
            value = form.lastName,
            onValueChange = viewModel::updateLastName,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Фамилия") },
            singleLine = true
        )

        OutlinedTextField(
            value = form.firstName,
            onValueChange = viewModel::updateFirstName,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Имя") },
            singleLine = true
        )

        OutlinedTextField(
            value = form.middleName,
            onValueChange = viewModel::updateMiddleName,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Отчество") },
            singleLine = true
        )

        OutlinedTextField(
            value = form.email,
            onValueChange = viewModel::updateEmail,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            singleLine = true
        )

        Button(
            onClick = viewModel::savePersonalData,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSaving
        ) {
            Text("Сохранить данные")
        }

        Text(
            text = "Проверка документов",
            style = MaterialTheme.typography.titleLarge
        )

        val verification = state.verification

        val statusText = when (verification?.status) {
            VerificationStatus.PENDING -> "Ваши документы находятся на проверке"
            VerificationStatus.APPROVED -> "Документы подтверждены"
            VerificationStatus.REJECTED -> "Вам отказано в подтверждении документов"
            null -> "Документы ещё не отправлены"
        }

        Text(
            text = statusText,
            style = MaterialTheme.typography.bodyLarge
        )

        if (verification?.status == VerificationStatus.REJECTED) {
            verification.adminComment?.let { reason ->
                Text(
                    text = "Причина отказа: $reason",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        if (
            verification?.status != VerificationStatus.PENDING &&
            verification?.status != VerificationStatus.APPROVED
        ) {
            Text(
                text = "Для аренды автомобиля необходимо подтвердить документы."
            )

            OutlinedTextField(
                value = form.passport,
                onValueChange = viewModel::updatePassport,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Серия и номер паспорта") },
                placeholder = { Text("0000 000000") },
                singleLine = true
            )

            OutlinedTextField(
                value = form.license,
                onValueChange = viewModel::updateLicense,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Номер водительского удостоверения") },
                placeholder = { Text("0000000000") },
                singleLine = true
            )

            Button(
                onClick = viewModel::submitVerification,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSaving
            ) {
                Text("Отправить документы")
            }
        }

        state.errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        state.successMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Выйти из аккаунта")
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
