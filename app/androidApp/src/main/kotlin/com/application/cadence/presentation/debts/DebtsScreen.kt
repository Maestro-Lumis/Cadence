package com.application.cadence.presentation.debts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.application.cadence.R
import com.application.cadence.presentation.common.ScreenContainer

@Composable
fun DebtsScreen(
    viewModel: DebtsViewModel,
    onBack: () -> Unit,
    onStudentClick: (Long) -> Unit
) {
    val debts by viewModel.uiState.collectAsState()
    var payConfirm by remember { mutableStateOf<DebtRowUi?>(null) }

    payConfirm?.let { debt ->
        AlertDialog(
            onDismissRequest = { payConfirm = null },
            title = { Text(stringResource(R.string.debts_confirm_title)) },
            text = { Text(stringResource(R.string.debts_confirm_body, debtSummary(debt))) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.markPaid(debt.studentId)
                    payConfirm = null
                }) { Text(stringResource(R.string.paid_label), color = Color(0xFF2E7D32)) }
            },
            dismissButton = {
                TextButton(onClick = { payConfirm = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    ScreenContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            Text(
                stringResource(R.string.back),
                modifier = Modifier.clickable { onBack() },
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))

            Text(stringResource(R.string.debts_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))

            if (debts.isEmpty()) {
                Text(stringResource(R.string.debts_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(debts, key = { it.studentId }) { debt ->
                        DebtRow(
                            debt = debt,
                            onOpen = { onStudentClick(debt.studentId) },
                            onPay = { payConfirm = debt }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun debtSummary(debt: DebtRowUi): String = listOfNotNull(
    debt.unpaidCount.takeIf { it > 0 }?.let { "$it ${pluralStringResource(R.plurals.lessons_count, it)}" },
    debt.unpaidWorks.takeIf { it > 0 }?.let { "$it ${pluralStringResource(R.plurals.works_count, it)}" }
).joinToString(", ")

@Composable
private fun DebtRow(debt: DebtRowUi, onOpen: () -> Unit, onPay: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFAEEDA), RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.clickable { onOpen() }) {
            Text(debt.name, style = MaterialTheme.typography.bodyMedium)
            Text(
                "${debtSummary(debt)} · с ${debt.oldestDate}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF995A1D)
            )
        }
        Text(
            stringResource(R.string.paid_label),
            modifier = Modifier
                .background(Color(0xFFE6F3E9), RoundedCornerShape(8.dp))
                .clickable { onPay() }
                .padding(vertical = 8.dp, horizontal = 12.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF2E7D32)
        )
    }
}