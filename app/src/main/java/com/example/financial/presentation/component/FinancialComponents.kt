package com.example.financial.presentation.component

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.financial.domain.model.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NetWorthCard(data: BalanceData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NET WORTH",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = data.netWorth,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryItem("INCOME", data.totalIncome, Color(0xFF4CAF50), Modifier.weight(1f))
                SummaryItem("EXPENSES", data.totalExpenses, Color(0xFFF44336), Modifier.weight(1f))
                SummaryItem("LIABILITIES", data.liabilities, Color(0xFFFF9800), Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "MONTHLY BUDGET",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { data.monthlyBudget },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = if (data.monthlyBudget > 0.9f) Color(0xFFF44336) else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
fun SummaryItem(label: String, amount: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AccountGroupItem(
    group: AccountGroup,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = true,
    onClick: (AccountGroup) -> Unit = {},
    onLongClick: (AccountGroup) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onClick(group) },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick(group)
                }
            ),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(group.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (group.iconUri != null) {
                    AsyncImage(
                        model = group.iconUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = group.color,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = group.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Account Group",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AccountItem(
    account: Account,
    modifier: Modifier = Modifier,
    onClick: (Account) -> Unit = {},
    onLongClick: (Account) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onClick(account) },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick(account)
                }
            ),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(account.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = account.type.icon,
                    contentDescription = null,
                    tint = account.color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = account.type.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = account.balance,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (account.balance.contains("-")) Color(0xFFF44336) else Color(0xFF4CAF50)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionItem(
    transaction: Transaction,
    currentAccountId: String? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    strikethrough: Boolean = false
) {
    val textDecoration = if (strikethrough) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
    val contentAlpha = if (strikethrough) 0.5f else 1f

    val icon = when (transaction.type) {
        TransactionType.EXPENSE -> Icons.Default.RemoveCircleOutline
        TransactionType.INCOME -> Icons.Default.AddCircleOutline
        TransactionType.TRANSFER -> Icons.Default.SwapHoriz
        TransactionType.ADJUSTMENT -> Icons.Default.Adjust
        TransactionType.EXCHANGE -> Icons.Default.Cached
        TransactionType.BUY -> Icons.Default.ArrowCircleUp
        TransactionType.SELL -> Icons.Default.ArrowCircleDown
    }

    val isOutflow = when (transaction.type) {
        TransactionType.EXPENSE, TransactionType.BUY -> true
        TransactionType.INCOME, TransactionType.SELL -> false
        TransactionType.TRANSFER -> {
            if (currentAccountId != null) {
                transaction.fromAccountId == currentAccountId
            } else {
                true
            }
        }
        TransactionType.ADJUSTMENT -> transaction.amount < 0
        else -> false
    }

    val isAdjustment = transaction.type == TransactionType.ADJUSTMENT

    val color = when {
        isAdjustment -> Color.Gray
        isOutflow -> Color(0xFFF44336)
        else -> Color(0xFF4CAF50)
    }

    val dateStr = remember(transaction.date) { formatTransactionDate(transaction.date) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null || onLongClick != null) {
                    Modifier.combinedClickable(
                        onClick = onClick ?: {},
                        onLongClick = onLongClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isAdjustment) "Balance Adjustment" else (transaction.payee ?: transaction.description ?: "Transaction"),
                style = MaterialTheme.typography.bodyLarge.copy(textDecoration = textDecoration),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = transaction.type.name.lowercase().replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = textDecoration),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
                )
                if (transaction.memo?.isNotBlank() == true) {
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = transaction.memo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (isAdjustment) {
                    String.format(Locale.getDefault(), "$%.2f", transaction.amount)
                } else {
                    (if (isOutflow) "-" else "+") + String.format(Locale.getDefault(), "$%.2f", transaction.amount)
                },
                style = MaterialTheme.typography.bodyLarge.copy(textDecoration = textDecoration),
                fontWeight = FontWeight.Bold,
                color = color.copy(alpha = contentAlpha)
            )
            Text(
                text = dateStr,
                style = MaterialTheme.typography.labelSmall.copy(textDecoration = textDecoration),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    transaction: Transaction,
    accounts: List<Account>,
    budgets: List<Budget>,
    onDismiss: () -> Unit,
    onEditClick: ((Transaction) -> Unit)? = null
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transaction Details",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (onEditClick != null) {
                    IconButton(onClick = {
                        onDismiss()
                        onEditClick(transaction)
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Transaction")
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            DetailItem("Type", transaction.type.name)
            DetailItem("Amount", String.format(Locale.getDefault(), "$%.2f", transaction.amount))
            DetailItem("Payee", transaction.payee ?: "-")
            DetailItem("Date", SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date(transaction.date)))

            val accountName = if (transaction.fromAccountId.startsWith("budget_")) "Budget Virtual"
                             else accounts.find { it.id == transaction.fromAccountId }?.name ?: "Unknown"
            DetailItem("Account", accountName)

            if (transaction.budgetId != null) {
                val budgetName = budgets.find { it.id == transaction.budgetId }?.name ?: "Unknown"
                DetailItem("Linked Budget", budgetName)
            }

            if (transaction.description?.isNotBlank() == true) {
                DetailItem("Description", transaction.description)
            }

            if (transaction.memo?.isNotBlank() == true) {
                DetailItem("Memo", transaction.memo)
            }

            DetailItem("Status", transaction.status.name)

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (onEditClick != null) {
                    Button(
                        onClick = {
                            onDismiss()
                            onEditClick(transaction)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit")
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray)
        Text(text = value, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SectionHeader(title: String, onActionClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        TextButton(onClick = onActionClick, contentPadding = PaddingValues(0.dp)) {
            Text("See All", style = MaterialTheme.typography.labelLarge)
        }
    }
}

// SimpleDateFormat is costly to construct and not thread-safe: reuse one per thread
// instead of allocating a new formatter for every list row on every composition.
private val transactionDateFormat = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue() = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
}

private fun formatTransactionDate(date: Long): String =
    transactionDateFormat.get()!!.format(Date(date))
