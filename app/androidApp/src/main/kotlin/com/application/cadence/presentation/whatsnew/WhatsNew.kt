package com.application.cadence.presentation.whatsnew

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.application.cadence.R

data class ReleaseNote(
    val versionCode: Long,
    val titleRes: Int,
    val changeRes: List<Int>
)

val RELEASE_NOTES: List<ReleaseNote> = listOf(
    ReleaseNote(
        versionCode = 20,
        titleRes = R.string.whatsnew_v1100_title,
        changeRes = listOf(R.string.whatsnew_v1100_1, R.string.whatsnew_v1100_2)
    ),
    ReleaseNote(
        versionCode = 19,
        titleRes = R.string.whatsnew_v190_title,
        changeRes = listOf(R.string.whatsnew_v190_1, R.string.whatsnew_v190_2)
    ),
    ReleaseNote(
        versionCode = 18,
        titleRes = R.string.whatsnew_v180_title,
        changeRes = listOf(R.string.whatsnew_v180_1, R.string.whatsnew_v180_2)
    ),
    ReleaseNote(
        versionCode = 17,
        titleRes = R.string.whatsnew_v173_title,
        changeRes = listOf(R.string.whatsnew_v173_1, R.string.whatsnew_v173_2)
    ),
    ReleaseNote(
        versionCode = 16,
        titleRes = R.string.whatsnew_v172_title,
        changeRes = listOf(R.string.whatsnew_v172_1)
    ),
    ReleaseNote(
        versionCode = 14,
        titleRes = R.string.whatsnew_v170_title,
        changeRes = listOf(R.string.whatsnew_v170_1, R.string.whatsnew_v170_2, R.string.whatsnew_v170_3)
    ),
    ReleaseNote(
        versionCode = 13,
        titleRes = R.string.whatsnew_v160_title,
        changeRes = listOf(R.string.whatsnew_v160_1, R.string.whatsnew_v160_2)
    ),
    ReleaseNote(
        versionCode = 12,
        titleRes = R.string.whatsnew_v154_title,
        changeRes = listOf(R.string.whatsnew_v154_1, R.string.whatsnew_v154_2)
    ),
    ReleaseNote(
        versionCode = 11,
        titleRes = R.string.whatsnew_v153_title,
        changeRes = listOf(R.string.whatsnew_v153_1)
    ),
    ReleaseNote(
        versionCode = 10,
        titleRes = R.string.whatsnew_v152_title,
        changeRes = listOf(R.string.whatsnew_v152_1, R.string.whatsnew_v152_2)
    ),
    ReleaseNote(
        versionCode = 9,
        titleRes = R.string.whatsnew_v150_title,
        changeRes = listOf(R.string.whatsnew_v150_1, R.string.whatsnew_v150_2)
    ),
    ReleaseNote(
        versionCode = 8,
        titleRes = R.string.whatsnew_v142_title,
        changeRes = listOf(R.string.whatsnew_v142_1)
    ),
    ReleaseNote(
        versionCode = 6,
        titleRes = R.string.whatsnew_v140_title,
        changeRes = listOf(R.string.whatsnew_v140_1)
    ),
    ReleaseNote(
        versionCode = 4,
        titleRes = R.string.whatsnew_v130_title,
        changeRes = listOf(R.string.whatsnew_v130_1, R.string.whatsnew_v130_2)
    ),
    ReleaseNote(
        versionCode = 3,
        titleRes = R.string.whatsnew_v120_title,
        changeRes = listOf(R.string.whatsnew_v120_1, R.string.whatsnew_v120_2)
    ),
    ReleaseNote(
        versionCode = 2,
        titleRes = R.string.whatsnew_v110_title,
        changeRes = listOf(
            R.string.whatsnew_v110_1, R.string.whatsnew_v110_2,
            R.string.whatsnew_v110_3, R.string.whatsnew_v110_4,
            R.string.whatsnew_v110_5, R.string.whatsnew_v110_6
        )
    )
)

private const val PREFS = "cadence_prefs"
private const val KEY_SEEN_VERSION = "whats_new_seen_version"

@Composable
fun WhatsNewGate() {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(emptyList<ReleaseNote>()) }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val current = currentVersionCode(context)
        val lastSeen = prefs.getLong(KEY_SEEN_VERSION, 0L)
        if (current > lastSeen) {
            notes = if (lastSeen == 0L) {
                RELEASE_NOTES.take(1)
            } else {
                RELEASE_NOTES.filter { it.versionCode > lastSeen }.sortedByDescending { it.versionCode }
            }
            prefs.edit().putLong(KEY_SEEN_VERSION, current).apply()
        }
    }

    if (notes.isNotEmpty()) {
        WhatsNewDialog(notes) { notes = emptyList() }
    }
}

@Composable
fun WhatsNewDialog(notes: List<ReleaseNote>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ok)) } },
        title = { Text(stringResource(R.string.whatsnew_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                notes.forEach { note ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(note.titleRes), style = MaterialTheme.typography.titleSmall)
                        note.changeRes.forEach { res ->
                            Text("•  ${stringResource(res)}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    )
}

private fun currentVersionCode(context: Context): Long =
    runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode
    }.getOrDefault(0L)
