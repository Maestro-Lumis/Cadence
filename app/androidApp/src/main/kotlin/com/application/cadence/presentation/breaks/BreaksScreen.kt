package com.application.cadence.presentation.breaks

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.application.cadence.R
import com.application.cadence.core.LessonBreak
import com.application.cadence.presentation.common.MSK
import com.application.cadence.presentation.common.ScreenContainer
import com.application.cadence.presentation.common.monthGenitive
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.Instant

private data class PendingBreak(val from: LocalDate, val to: LocalDate, val lessonCount: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreaksScreen(viewModel: BreaksViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val today = remember { Clock.System.todayIn(MSK) }

    var from by remember { mutableStateOf(today) }
    var to by remember { mutableStateOf(today) }
    var picking by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<PendingBreak?>(null) }
    var toDelete by remember { mutableStateOf<LessonBreak?>(null) }

    picking?.let { which ->
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = (if (which == "from") from else to).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
        )
        DatePickerDialog(
            onDismissRequest = { picking = null },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
                        if (which == "from") {
                            from = date
                            if (to < date) to = date
                        } else {
                            to = date
                        }
                        error = null
                    }
                    picking = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { picking = null }) { Text(stringResource(R.string.cancel)) } }
        ) {
            DatePicker(state = pickerState)
        }
    }

    pending?.let { p ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.breaks_confirm_title)) },
            text = {
                Text(
                    if (p.lessonCount > 0) pluralStringResource(R.plurals.breaks_confirm_body, p.lessonCount, p.lessonCount)
                    else stringResource(R.string.breaks_confirm_body_zero)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addBreak(p.from, p.to)
                    pending = null
                }) { Text(stringResource(R.string.breaks_add)) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    toDelete?.let { b ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.breaks_delete_title)) },
            text = { Text(stringResource(R.string.breaks_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteBreak(b)
                    toDelete = null
                }) { Text(stringResource(R.string.delete), color = Color(0xFFB71C1C)) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    ScreenContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            Text(stringResource(R.string.back), modifier = Modifier.clickable { onBack() }, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.breaks_title), style = MaterialTheme.typography.titleLarge)
            Text(
                state.studentName ?: stringResource(R.string.breaks_all_students),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            if (state.breaks.isEmpty()) {
                Text(stringResource(R.string.breaks_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.breaks.forEach { b ->
                        val global = b.studentId == null && state.studentName != null
                        BreakRow(
                            label = rangeLabel(context, b.fromDate, b.toDate),
                            tag = if (global) stringResource(R.string.breaks_for_all_tag) else null,
                            onDelete = if (global) null else ({ toDelete = b })
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))

            Text(stringResource(R.string.breaks_add_title), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                DateField(stringResource(R.string.breaks_from), from, Modifier.weight(1f)) { picking = "from" }
                Spacer(Modifier.width(8.dp))
                DateField(stringResource(R.string.breaks_to), to, Modifier.weight(1f)) { picking = "to" }
            }
            Spacer(Modifier.height(8.dp))
            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }
            OutlinedButton(
                onClick = {
                    if (to < from) {
                        error = context.getString(R.string.breaks_err_range)
                    } else {
                        val f = from
                        val t = to
                        viewModel.countLessons(f, t) { count -> pending = PendingBreak(f, t, count) }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.breaks_add)) }
        }
    }
}

@Composable
private fun BreakRow(label: String, tag: String?, onDelete: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            tag?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (onDelete != null) {
            Text("✕", modifier = Modifier.clickable { onDelete() }.padding(start = 12.dp), color = Color(0xFF995A1D))
        }
    }
}

@Composable
private fun DateField(label: String, date: LocalDate, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier = modifier) {
        OutlinedTextField(
            value = date.toString(),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(modifier = Modifier.matchParentSize().clickable { onClick() })
    }
}

private fun rangeLabel(ctx: Context, from: LocalDate, to: LocalDate): String {
    fun day(d: LocalDate) = "${d.dayOfMonth} ${monthGenitive(ctx, d.monthNumber)}"
    return if (from == to) "${day(from)} ${from.year}" else "${day(from)} – ${day(to)} ${to.year}"
}
