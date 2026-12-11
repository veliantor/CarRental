package com.example.carrental.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carrental.domain.model.TransactionType
import com.example.carrental.domain.repository.BalanceRepository
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    userId: Long,
    repository: BalanceRepository,
    onBack: () -> Unit
) {
    val factory = remember(userId) {
        TransactionHistoryViewModelFactory(repository, userId)
    }

    val viewModel: TransactionHistoryViewModel = viewModel(
        key = "transaction_history_$userId",
        factory = factory
    )

    val transactions by viewModel.transactions.collectAsState()

    val formatter = remember {
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("История операций") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Операций пока нет",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(transactions, key = { it.id }) { transaction ->
                    val isTopUp = transaction.type == TransactionType.TOPUP

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isTopUp) {
                                    Icons.Default.AccountBalanceWallet
                                } else {
                                    Icons.Default.DirectionsCar
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isTopUp) "Пополнение баланса" else "Оплата аренды",
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = Instant.ofEpochMilli(transaction.createdAt)
                                        .atZone(ZoneId.systemDefault())
                                        .format(formatter),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (isTopUp && transaction.method != null) {
                                    Text(
                                        text = when (transaction.method.name) {
                                            "CARD" -> "Банковская карта"
                                            "SBP" -> "СБП"
                                            "WALLET" -> "Электронный кошелёк"
                                            else -> transaction.method.name
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Text(
                                text = if (transaction.amount > 0) {
                                    "+${transaction.amount} ₽"
                                } else {
                                    "${transaction.amount} ₽"
                                },
                                color = if (transaction.amount > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}