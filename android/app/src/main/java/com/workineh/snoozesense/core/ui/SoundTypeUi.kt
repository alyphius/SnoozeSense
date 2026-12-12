package com.workineh.snoozesense.core.ui

import androidx.compose.ui.graphics.Color
import com.workineh.snoozesense.core.ui.theme.SoundBackground
import com.workineh.snoozesense.core.ui.theme.SoundBreathing
import com.workineh.snoozesense.core.ui.theme.SoundCoughing
import com.workineh.snoozesense.core.ui.theme.SoundSnoring
import com.workineh.snoozesense.core.ui.theme.SoundTalking
import com.workineh.snoozesense.domain.model.SoundType

fun SoundType.label(): String = when (this) {
    SoundType.SNORING -> "Snoring"
    SoundType.COUGHING -> "Coughing"
    SoundType.TALKING -> "Talking"
    SoundType.BREATHING -> "Breathing"
    SoundType.BACKGROUND -> "Background"
    SoundType.UNCERTAIN -> "Uncertain"
}

fun SoundType.color(): Color = when (this) {
    SoundType.SNORING -> SoundSnoring
    SoundType.COUGHING -> SoundCoughing
    SoundType.TALKING -> SoundTalking
    SoundType.BREATHING -> SoundBreathing
    SoundType.BACKGROUND, SoundType.UNCERTAIN -> SoundBackground
}
