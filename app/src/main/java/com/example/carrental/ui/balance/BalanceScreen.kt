
package com.example.carrental.ui.balance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carrental.domain.model.PaymentMethod

@Composable
fun BalanceScreen(
    userId: Long,
    repository: com.example.carrental.domain.repository.BalanceRepository,
    onBack: () -> Unit
) {
    val factory = BalanceViewModelFactory(userId, repository)
    val viewModel: BalanceViewModel = viewModel(
        key = "balance_$userId",
        factory = factory
    )

    val state by viewModel.uiState.collectAsState()
    val balance by viewModel.balance.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Пополнение баланса",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Текущий баланс",
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "$balance ₽",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Text(
            text = "Способ пополнения",
            style = MaterialTheme.typography.titleMedium
        )

        Column {
            PaymentMethod.entries.forEach { method ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.selectedMethod == method,
                        onClick = { viewModel.selectMethod(method) }
                    )

                    Text(
                        text = when (method) {
                            PaymentMethod.CARD -> "Банковская карта"
                            PaymentMethod.SBP -> "СБП"
                            PaymentMethod.WALLET -> "Электронный кошелёк"
                        }
                    )
                }
            }
        }

        Text(
            text = "Выберите сумму",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(500, 1000, 3000, 5000).forEach { amount ->
                FilterChip(
                    selected = state.amount == amount.toString(),
                    onClick = { viewModel.updateAmount(amount.toString()) },
                    label = { Text("$amount ₽") }
                )
            }
        }

        OutlinedTextField(
            value = state.amount,
            onValueChange = viewModel::updateAmount,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Своя сумма") },
            suffix = { Text("₽") },
            singleLine = true
        )

        Text(
            text = "Минимум 100 ₽, максимум 100 000 ₽",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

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

        Button(
            onClick = viewModel::topUp,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = !state.isLoading
        ) {
            Text(if (state.isLoading) "Обработка..." else "Пополнить")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Назад")
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
