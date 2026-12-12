package com.workineh.snoozesense.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.workineh.snoozesense.domain.model.SleepSession
import com.workineh.snoozesense.domain.model.SleepSummary
import com.workineh.snoozesense.domain.model.SoundEvent
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SleepReportExporter {

    private fun date(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            .format(Date(timestamp))

    private fun csv(value: String): String =
        "\"" + value.replace("\"", "\"\"") + "\""

    fun createSummary(
        session: SleepSession,
        summary: SleepSummary?,
        events: List<SoundEvent>
    ): String {
        val counts = events.groupingBy { it.type.name }.eachCount()

        return buildString {
            appendLine("SNOOZESENSE SLEEP REPORT")
            appendLine("=======================")
            appendLine("Session ID: ${session.id}")
            appendLine("Start: ${date(session.startTime)}")
            appendLine("End: ${session.endTime?.let(::date) ?: "Not recorded"}")
            appendLine("Duration: ${session.durationSeconds} seconds")
            appendLine("Status: ${session.status}")
            appendLine("Total events: ${events.size}")
            appendLine()
            appendLine("SOUND DISTRIBUTION")
            appendLine("------------------")

            listOf(
                "SNORING",
                "COUGHING",
                "TALKING",
                "BREATHING",
                "BACKGROUND",
                "UNCERTAIN"
            ).forEach { type ->
                appendLine("$type: ${counts[type] ?: 0}")
            }

            summary?.let {
                appendLine()
                appendLine("SUMMARY TOTAL: ${it.total}")
            }

            appendLine()
            appendLine("SLEEP REFLECTION")
            appendLine("----------------")
            appendLine("Rating: ${session.rating}/5")
            appendLine("Mood tags: ${session.moodTags}")
            appendLine("Notes: ${session.note}")

            appendLine()
            appendLine("EVENT DETAILS")
            appendLine("-------------")

            events.forEachIndexed { index, event ->
                appendLine(
                    "${index + 1}. ${event.type.name} - " +
                        "${String.format(Locale.US, "%.1f", event.confidence * 100)}% - " +
                        "${date(event.startTimestamp)}"
                )
            }

            appendLine()
            appendLine("Audio observations only. This report is not a medical diagnosis.")
        }
    }

    fun createCsv(
        context: Context,
        session: SleepSession,
        events: List<SoundEvent>
    ): File {
        val directory = File(context.cacheDir, "exports").apply {
            mkdirs()
        }

        val file = File(directory, "snoozesense_session_${session.id}.csv")

        file.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.appendLine(
                "Event ID,Session ID,Sound Type,Confidence (%)," +
                    "Start Time,End Time,Duration (seconds)"
            )

            events.forEach { event ->
                val duration = (
                    (event.endTimestamp - event.startTimestamp).coerceAtLeast(0L)
                    ) / 1000.0

                writer.appendLine(
                    listOf(
                        event.id.toString(),
                        event.sessionId.toString(),
                        csv(event.type.name),
                        String.format(Locale.US, "%.2f", event.confidence * 100),
                        csv(date(event.startTimestamp)),
                        csv(date(event.endTimestamp)),
                        String.format(Locale.US, "%.3f", duration)
                    ).joinToString(",")
                )
            }
        }

        return file
    }

    fun shareText(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "SnoozeSense Sleep Report")
            putExtra(Intent.EXTRA_TEXT, text)
        }

        context.startActivity(
            Intent.createChooser(intent, "Share sleep summary")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun shareCsv(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "SnoozeSense Sleep Events")
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(intent, "Share sleep events CSV")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
