package com.application.cadence.presentation.profile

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.application.cadence.R
import com.application.cadence.presentation.common.ScreenContainer

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onDebts: () -> Unit,
    onEarnings: () -> Unit,
    onBreaks: () -> Unit,
    onBackup: () -> Unit,
    onSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
    }

    ScreenContainer {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
        ) {
            Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.titleLarge)
            Text(
                "${state.studentCount} ${pluralStringResource(R.plurals.people, state.studentCount)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            HubRow(
                emoji = "💰",
                title = stringResource(R.string.profile_debts),
                subtitle = if (state.debtTotal > 0)
                    stringResource(R.string.profile_debts_summary, state.debtorCount, pluralStringResource(R.plurals.people, state.debtorCount), state.debtTotal)
                else stringResource(R.string.profile_no_debts),
                onClick = onDebts
            )
            Spacer(Modifier.height(8.dp))
            HubRow(
                emoji = "📊",
                title = stringResource(R.string.profile_earnings),
                subtitle = stringResource(R.string.profile_earnings_summary, state.earningsMonthLabel, state.earningsMonthTotal),
                onClick = onEarnings
            )
            Spacer(Modifier.height(8.dp))
            HubRow(
                emoji = "🏖️",
                title = stringResource(R.string.breaks_title),
                subtitle = stringResource(R.string.profile_breaks_subtitle),
                onClick = onBreaks
            )
            Spacer(Modifier.height(8.dp))
            HubRow(
                emoji = "💾",
                title = stringResource(R.string.profile_data),
                subtitle = stringResource(R.string.profile_data_subtitle),
                onClick = onBackup
            )
            Spacer(Modifier.height(8.dp))
            HubRow(
                emoji = "⚙️",
                title = stringResource(R.string.profile_settings),
                subtitle = stringResource(R.string.profile_settings_subtitle),
                onClick = onSettings
            )

            Spacer(Modifier.weight(1f))
            Text(
                "Cadence · $versionName",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HubRow(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(emoji, fontSize = 22.sp)
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text("›", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
