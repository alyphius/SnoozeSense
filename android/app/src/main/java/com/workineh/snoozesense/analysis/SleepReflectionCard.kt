
package com.workineh.snoozesense.analysis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workineh.snoozesense.core.ui.components.AppCard
import com.workineh.snoozesense.core.ui.components.MutedText
import com.workineh.snoozesense.domain.model.SleepSession

private val moodOptions = listOf(
    "Rested",
    "Tired",
    "Stressed",
    "Relaxed",
    "Caffeine",
    "Exercise",
    "Late meal",
    "Noisy room"
)

@Composable
fun SleepReflectionCard(
    session: SleepSession,
    onSave: (Int, String, List<String>) -> Unit
) {
    var rating by remember(session.id) {
        mutableStateOf(session.rating)
    }

    var note by remember(session.id) {
        mutableStateOf(session.note)
    }

    var selectedMoods by remember(session.id) {
        mutableStateOf(
            session.moodTags
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
        )
    }

    var isSaved by remember(session.id) {
        mutableStateOf(false)
    }

    AppCard {
        Text(
            "How did you sleep?",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            (1..5).forEach { value ->
                TextButton(
                    onClick = {
                        rating = value
                        isSaved = false
                    }
                ) {
                    Text(
                        text = if (value <= rating) "★" else "☆",
                        fontSize = 30.sp,
                        color = if (value <= rating) {
                            Color(0xFFFFB300)
                        } else {
                            Color.Gray
                        }
                    )
                }
            }
        }

        Text(
            when (rating) {
                1 -> "Very poor"
                2 -> "Poor"
                3 -> "Average"
                4 -> "Good"
                5 -> "Excellent"
                else -> "Rate your sleep quality from 1 to 5."
            }
        )

        Text(
            "How are you feeling?",
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 8.dp)
        )

        moodOptions.chunked(3).forEach { rowMoods ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowMoods.forEach { mood ->
                    FilterChip(
                        selected = mood in selectedMoods,
                        onClick = {
                            selectedMoods =
                                if (mood in selectedMoods) {
                                    selectedMoods - mood
                                } else {
                                    selectedMoods + mood
                                }

                            isSaved = false
                        },
                        label = {
                            Text(mood)
                        }
                    )
                }
            }
        }

        Text(
            "Sleep notes",
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 8.dp)
        )

        OutlinedTextField(
            value = note,
            onValueChange = {
                note = it
                isSaved = false
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Note (optional)")
            },
            minLines = 3,
            maxLines = 5
        )

        Button(
            onClick = {
                onSave(
                    rating,
                    note,
                    selectedMoods.toList()
                )
                isSaved = true
            },
            enabled = rating in 1..5,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isSaved) "Saved ✓"
                else "Save sleep reflection"
            )
        }
    }
}
