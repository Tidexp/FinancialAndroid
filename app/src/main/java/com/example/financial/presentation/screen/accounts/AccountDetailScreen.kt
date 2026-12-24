package com.example.financial.presentation.screen.accounts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.financial.domain.model.*
import com.example.financial.presentation.component.TransactionDetailSheet
import com.example.financial.presentation.component.TransactionItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailScreen(
    account: Account,
    groupName: String?,
    transactions: List<Transaction> = emptyList(),
    allAccounts: List<Account> = emptyList(),
    allBudgets: List<Budget> = emptyList(),
    onBackClick: () -> Unit,
    onDeleteClick: (Account) -> Unit,
    onNavigateToTransaction: (type: String) -> Unit,
    onEditTransactionClick: (transactionId: String) -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<Transaction?>(null) }
    val sortedTransactions = remember(transactions) {
        transactions.sortedByDescending { it.date }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Account Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToTransaction("Expense") }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = account.color.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            account.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            account.type.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            account.balance,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = account.color
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Column {
                        DetailItem(Icons.Default.Layers, "Group", groupName ?: "None")
                        DetailDivider()

                        when (account.type) {
                            AccountType.CREDIT -> {
                                DetailItem(Icons.Default.CreditCard, "Credit Limit", account.creditLimit ?: "N/A")
                                DetailDivider()
                                DetailItem(
                                    Icons.Default.SyncAlt,
                                    "Statement Close Day",
                                    account.statementCloseDay ?: "N/A"
                                )
                            }
                            AccountType.LOAN -> {
                                DetailItem(Icons.Default.Money, "Principal", account.principalAmount ?: "N/A")
                                DetailDivider()
                                DetailItem(Icons.Default.Percent, "APR", account.apr ?: "N/A")
                            }
                            AccountType.INVESTMENT -> {
                                DetailItem(Icons.Default.CalendarToday, "As of Date", account.asOfDate ?: "N/A")
                            }
                            AccountType.FOREX -> {
                                DetailItem(Icons.Default.CurrencyExchange, "Currency", account.currency ?: "N/A")
                            }
                            else -> Unit
                        }

                        if (account.additionalInfo?.isNotBlank() == true) {
                            DetailDivider()
                            DetailItem(Icons.AutoMirrored.Filled.Notes, "Notes", account.additionalInfo)
                        }
                    }
                }
            }

            if (sortedTransactions.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Transaction History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                itemsIndexed(
                    items = sortedTransactions,
                    key = { _, transaction -> transaction.id },
                    contentType = { _, _ -> "transaction" }
                ) { index, transaction ->
                    val isFirst = index == 0
                    val isLast = index == sortedTransactions.lastIndex
                    val shape = RoundedCornerShape(
                        topStart = if (isFirst) 12.dp else 0.dp,
                        topEnd = if (isFirst) 12.dp else 0.dp,
                        bottomStart = if (isLast) 12.dp else 0.dp,
                        bottomEnd = if (isLast) 12.dp else 0.dp
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = shape,
                        color = Color.White
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            TransactionItem(
                                transaction = transaction,
                                currentAccountId = account.id,
                                onClick = { selectedTransaction = transaction }
                            )
                            if (!isLast) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = Color.LightGray.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No transactions yet", color = Color.Gray)
                    }
                }
            }
        }

        selectedTransaction?.let { transaction ->
            TransactionDetailSheet(
                transaction = transaction,
                accounts = allAccounts,
                budgets = allBudgets,
                onDismiss = { selectedTransaction = null },
                onEditClick = { tx -> onEditTransactionClick(tx.id) }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Account") },
                text = { Text("Are you sure you want to delete '${account.name}'? This action cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteClick(account)
                            showDeleteDialog = false
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun DetailItem(icon: ImageVector, label: String, value: String) {
    ListItem(
        leadingContent = { Icon(icon, contentDescription = null, tint = Color.Gray) },
        headlineContent = { Text(label, color = Color.Gray) },
        trailingContent = { Text(value, fontWeight = FontWeight.Medium) }
    )
}

@Composable
fun DetailDivider() {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
}
