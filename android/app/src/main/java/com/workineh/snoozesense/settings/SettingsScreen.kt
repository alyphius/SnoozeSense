package com.workineh.snoozesense.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.workineh.snoozesense.core.ui.components.AppCard
import com.workineh.snoozesense.core.ui.components.ConfirmDialog
import com.workineh.snoozesense.core.ui.components.MutedText
import com.workineh.snoozesense.core.ui.components.ScreenColumn
import com.workineh.snoozesense.core.ui.theme.Danger
import com.workineh.snoozesense.domain.model.AppThemeMode

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var confirmRecordings by remember { mutableStateOf(false) }
    var confirmHistory by remember { mutableStateOf(false) }
    var threshold by remember(s.confidenceThreshold) { mutableFloatStateOf(s.confidenceThreshold) }

    ScreenColumn {
        Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold)

        AppCard {
            Text("Theme", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = s.themeMode == mode,
                        onClick = { viewModel.setTheme(mode) },
                        label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
        }

        AppCard {
            ToggleRow("Save audio", "Off by default. Audio stays on this phone only.", s.saveAudio, viewModel::setSaveAudio)
            ToggleRow("Notifications", "Shown during overnight monitoring.", s.notificationsEnabled, viewModel::setNotifications)
        }

        AppCard {
            Text("Keep recordings for", style = MaterialTheme.typography.titleMedium)
            MutedText("Older recordings are deleted automatically.")
            Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3 to "3 days", 7 to "7 days", 30 to "30 days", 0 to "Never").forEach { (days, label) ->
                    FilterChip(
                        selected = s.audioRetentionDays == days,
                        onClick = { viewModel.setRetentionDays(days) },
                        label = { Text(label) }
                    )
                }
            }
        }

        AppCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Confidence threshold", style = MaterialTheme.typography.titleMedium)
                Text("${Math.round(threshold * 100)}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            MutedText("Predictions below this are marked uncertain. Lower means more events, less certain.")
            Slider(
                value = threshold,
                onValueChange = { threshold = it },
                onValueChangeFinished = { viewModel.setThreshold(threshold) },
                valueRange = 0.3f..0.95f
            )
        }

        OutlinedButton(onClick = { confirmRecordings = true }, Modifier.fillMaxWidth()) {
            Text("Delete all recordings", color = Danger)
        }
        OutlinedButton(onClick = { confirmHistory = true }, Modifier.fillMaxWidth()) {
            Text("Clear history", color = Danger)
        }

        AppCard {
            Text("About SnoozeSense", style = MaterialTheme.typography.titleMedium)
            MutedText("Version 0.1.0 · AI-powered sleep sound monitoring and analysis.")
            MutedText("Works offline. No account, no cloud. Not a medical device: it does not diagnose sleep disorders.", Modifier.padding(top = 6.dp))
        }
    }

    if (confirmRecordings) ConfirmDialog(
        "Delete all recordings?", "All saved audio files will be permanently deleted. Session reports are kept.",
        "Delete", viewModel::deleteAllRecordings, { confirmRecordings = false }
    )
    if (confirmHistory) ConfirmDialog(
        "Clear all history?", "All sessions, events, reports and saved audio will be permanently deleted.",
        "Clear", viewModel::clearHistory, { confirmHistory = false }
    )
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            MutedText(subtitle)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
