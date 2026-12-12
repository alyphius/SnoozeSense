package com.workineh.snoozesense.analysis

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.workineh.snoozesense.core.ui.color
import com.workineh.snoozesense.core.ui.components.AppCard
import com.workineh.snoozesense.core.ui.components.EmptyState
import com.workineh.snoozesense.core.ui.components.MutedText
import com.workineh.snoozesense.core.ui.components.ScreenColumn
import com.workineh.snoozesense.core.ui.components.StatCard
import com.workineh.snoozesense.core.ui.label
import com.workineh.snoozesense.core.util.formatDate
import com.workineh.snoozesense.core.util.formatDuration
import com.workineh.snoozesense.core.util.formatTimeOfDay
import com.workineh.snoozesense.domain.model.SleepSummary
import com.workineh.snoozesense.domain.model.SoundType
import com.workineh.snoozesense.export.SleepReportExporter
import java.util.Locale

private const val MAX_TIMELINE_ROWS = 60

@Composable
fun ReportScreen(
    showBack: Boolean,
    onBack: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ScreenColumn {
        if (showBack) {
            TextButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Text("Back", Modifier.padding(start = 6.dp))
            }
        }

        val session = s.session

        when {
            s.loading -> MutedText("Loading report…")

            session == null -> EmptyState(
                "No reports yet",
                "Finish a monitoring session and its report will appear here."
            )

            else -> {
                Column {
                    MutedText("Session report")
                    Text(
                        formatDate(session.startTime),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        formatDuration(session.durationSeconds),
                        "Duration",
                        Modifier.weight(1f)
                    )
                    StatCard(
                        session.totalEvents.toString(),
                        "Total events",
                        Modifier.weight(1f)
                    )
                }

                val summary = s.summary

                if (summary != null) {
                    DistributionCard(summary, s.insights)
                    ComparisonCard(summary, s.previousSummary)
                } else {
                    AppCard {
                        MutedText(s.insights.firstOrNull().orEmpty())
                    }
                }

                AppCard {
                    Text(
                        "Save, export or share",
                        style = MaterialTheme.typography.titleMedium
                    )

                    MutedText(
                        "Share this session as a readable summary or a CSV file containing every recorded event.",
                        Modifier.padding(top = 6.dp)
                    )

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val reportText = SleepReportExporter.createSummary(
                                    session = session,
                                    summary = summary,
                                    events = s.events
                                )

                                SleepReportExporter.shareText(
                                    context,
                                    reportText
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Share summary")
                        }

                        OutlinedButton(
                            onClick = {
                                val csvFile = SleepReportExporter.createCsv(
                                    context = context,
                                    session = session,
                                    events = s.events
                                )

                                SleepReportExporter.shareCsv(
                                    context = context,
                                    file = csvFile
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Share CSV")
                        }
                    }
                }

                TimelineCard(s)

                SleepReflectionCard(
                    session = session,
                    onSave = { rating, note, moodTags ->
                        viewModel.saveReflection(
                            sessionId = session.id,
                            rating = rating,
                            note = note,
                            moodTags = moodTags
                        )
                    }
                )

                MutedText(
                    "Audio observations only. SnoozeSense does not diagnose sleep apnea or any medical condition.",
                    Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

private fun SleepSummary.rows(): List<Pair<SoundType, Int>> = listOf(
    SoundType.SNORING to snoring,
    SoundType.BREATHING to breathing,
    SoundType.COUGHING to coughing,
    SoundType.TALKING to talking,
    SoundType.BACKGROUND to background
)

@Composable
private fun DistributionCard(
    summary: SleepSummary,
    insights: List<String>
) {
    val rows = summary.rows()

    AppCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Donut(rows.map { it.first.color() to it.second }, summary.total)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                insights.forEach { MutedText(it) }
            }
        }

        Column(Modifier.padding(top = 12.dp)) {
            rows.forEach { (type, count) ->
                val pct = if (summary.total == 0) {
                    0
                } else {
                    Math.round(100f * count / summary.total)
                }

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(12.dp)
                            .background(type.color(), CircleShape)
                    )

                    Text(
                        type.label(),
                        Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    )

                    Text(
                        count.toString(),
                        fontWeight = FontWeight.SemiBold
                    )

                    MutedText(
                        "$pct%",
                        Modifier.width(48.dp),
                        TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun Donut(
    values: List<Pair<Color, Int>>,
    total: Int
) {
    val track = MaterialTheme.colorScheme.outlineVariant

    Box(
        Modifier.size(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(120.dp)) {
            val stroke = 22.dp.toPx()
            val arcSize = Size(
                size.width - stroke,
                size.height - stroke
            )
            val topLeft = Offset(stroke / 2, stroke / 2)

            if (total == 0) {
                drawArc(
                    track,
                    0f,
                    360f,
                    false,
                    topLeft,
                    arcSize,
                    style = Stroke(stroke)
                )
            } else {
                var start = -90f

                values.forEach { (color, count) ->
                    if (count > 0) {
                        val sweep = 360f * count / total

                        drawArc(
                            color,
                            start,
                            sweep,
                            false,
                            topLeft,
                            arcSize,
                            style = Stroke(
                                stroke,
                                cap = StrokeCap.Butt
                            )
                        )

                        start += sweep
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                total.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            MutedText("events")
        }
    }
}

@Composable
private fun ComparisonCard(
    current: SleepSummary,
    previous: SleepSummary?
) {
    if (previous == null) return

    fun perHour(s: SleepSummary): String {
        val h = s.durationSeconds / 3600.0
        return if (h <= 0) {
            "–"
        } else {
            String.format(Locale.getDefault(), "%.1f", s.total / h)
        }
    }

    AppCard {
        Text(
            "Compared with the previous session",
            style = MaterialTheme.typography.titleMedium
        )

        Column(
            Modifier.padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MutedText("Total events: ${current.total} (previous ${previous.total})")
            MutedText("Events per hour: ${perHour(current)} (previous ${perHour(previous)})")
            MutedText("Snoring events: ${current.snoring} (previous ${previous.snoring})")
        }
    }
}

@Composable
private fun TimelineCard(s: ReportUiState) {
    AppCard {
        Text(
            "Event timeline",
            style = MaterialTheme.typography.titleMedium
        )

        if (s.events.isEmpty()) {
            MutedText(
                "No events recorded.",
                Modifier.padding(top = 6.dp)
            )
        } else {
            s.events.take(MAX_TIMELINE_ROWS).forEach { e ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .background(e.type.color(), CircleShape)
                    )

                    Text(
                        e.type.label(),
                        Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    )

                    MutedText("${Math.round(e.confidence * 100)}%")

                    MutedText(
                        formatTimeOfDay(e.startTimestamp),
                        Modifier.width(76.dp),
                        TextAlign.End
                    )
                }
            }

            if (s.events.size > MAX_TIMELINE_ROWS) {
                MutedText(
                    "Showing the first $MAX_TIMELINE_ROWS of ${s.events.size} events.",
                    Modifier.padding(top = 10.dp)
                )
            }
        }
    }
}
