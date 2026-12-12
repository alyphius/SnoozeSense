package com.workineh.snoozesense.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.workineh.snoozesense.core.ui.components.AppCard
import com.workineh.snoozesense.core.ui.components.MutedText
import com.workineh.snoozesense.core.ui.components.ScreenColumn
import com.workineh.snoozesense.core.ui.components.StatCard
import com.workineh.snoozesense.core.ui.theme.Blue
import com.workineh.snoozesense.core.ui.theme.Purple
import com.workineh.snoozesense.core.ui.theme.PurpleDark
import com.workineh.snoozesense.core.ui.theme.SoundSnoring
import com.workineh.snoozesense.core.util.formatDateTime
import com.workineh.snoozesense.core.util.formatDuration
import com.workineh.snoozesense.domain.model.SessionStatus
import java.time.LocalTime

@Composable
fun DashboardScreen(
    onStartMonitoring: () -> Unit,
    onOpenReport: (Long) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val hour = LocalTime.now().hour
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }

    ScreenColumn {
        Column {
            MutedText(greeting)
            Text("Ready for tonight?", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }

        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(PurpleDark, Color(0xFF2F6FD1))))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    "Sounds are analysed on this phone. Nothing is uploaded.",
                    color = Color(0xFFE8EAF6), style = MaterialTheme.typography.bodyLarge
                )
                Button(
                    onClick = onStartMonitoring,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF14183A))
                ) { Text("Start monitoring", fontWeight = FontWeight.SemiBold, fontSize = 16.sp) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(formatDuration(s.totalSeconds), "Monitored", Modifier.weight(1f))
            StatCard(s.totalEvents.toString(), "Sound events", Modifier.weight(1f))
            StatCard(s.snoringEvents.toString(), "Snoring", Modifier.weight(1f), SoundSnoring)
        }

        AppCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Weekly sound activity", style = MaterialTheme.typography.titleMedium)
                MutedText("events / night")
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp).height(130.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val max = (s.weekly.maxOfOrNull { it.events } ?: 0).coerceAtLeast(1)
                s.weekly.forEach { bar ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height((6f + 90f * bar.events / max).dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.verticalGradient(listOf(Purple, Blue)))
                        )
                        MutedText(bar.label, Modifier.padding(top = 6.dp))
                    }
                }
            }
        }

        val latest = s.latestSession
        AppCard(onClick = latest?.let { { onOpenReport(it.id) } }) {
            MutedText("Latest session")
            if (latest == null) {
                Text("No sessions yet. Start monitoring to record your first night.", Modifier.padding(top = 6.dp))
            } else {
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(formatDateTime(latest.startTime), style = MaterialTheme.typography.titleMedium)
                        MutedText(
                            if (latest.status == SessionStatus.RUNNING) "In progress"
                            else formatDuration(latest.durationSeconds)
                        )
                    }
                    Text("${latest.totalEvents} events", color = SoundSnoring, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
