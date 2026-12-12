package com.workineh.snoozesense.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.workineh.snoozesense.core.ui.components.EmptyState
import com.workineh.snoozesense.core.ui.components.MutedText
import com.workineh.snoozesense.core.ui.components.ScreenColumn
import com.workineh.snoozesense.core.util.formatDateTime
import com.workineh.snoozesense.core.util.formatDuration
import com.workineh.snoozesense.domain.model.SessionStatus
import com.workineh.snoozesense.domain.model.SleepSession

@Composable
fun HistoryScreen(onOpenReport: (Long) -> Unit, viewModel: HistoryViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<SleepSession?>(null) }

    ScreenColumn {
        Text("History", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HistoryFilter.entries.forEach { f ->
                FilterChip(selected = s.filter == f, onClick = { viewModel.setFilter(f) }, label = { Text(f.label) })
            }
        }
        if (s.sessions.isEmpty()) {
            EmptyState("No sessions", "Sessions you record will be listed here.")
        }
        s.sessions.forEach { session ->
            AppCard(Modifier.fillMaxWidth(), onClick = { onOpenReport(session.id) }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(formatDateTime(session.startTime), style = MaterialTheme.typography.titleMedium)
                        MutedText(
                            when (session.status) {
                                SessionStatus.RUNNING -> "In progress"
                                SessionStatus.INTERRUPTED -> "${formatDuration(session.durationSeconds)} · interrupted"
                                SessionStatus.COMPLETED -> formatDuration(session.durationSeconds)
                            } + " · ${session.totalEvents} events"
                        )
                    }
                    IconButton(onClick = { pendingDelete = session }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete session")
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        ConfirmDialog(
            title = "Delete this session?",
            message = "Its events, summary and any saved audio will be permanently deleted.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.delete(target.id) },
            onDismiss = { pendingDelete = null }
        )
    }
}
