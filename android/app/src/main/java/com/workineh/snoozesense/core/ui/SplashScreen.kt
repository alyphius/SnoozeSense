package com.workineh.snoozesense.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.workineh.snoozesense.core.ui.theme.NavyDeep
import com.workineh.snoozesense.core.ui.theme.NavySurface
import com.workineh.snoozesense.core.ui.theme.Purple
import com.workineh.snoozesense.core.ui.theme.TextMutedDark
import com.workineh.snoozesense.core.ui.theme.TextOnDark
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(1200, easing = FastOutSlowInEasing))
        delay(600)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDeep, NavySurface))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Filled.Bedtime, contentDescription = null, tint = Purple,
                modifier = Modifier
                    .size(96.dp)
                    .scale(0.6f + 0.4f * progress.value)
                    .alpha(progress.value)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "SnoozeSense", style = MaterialTheme.typography.headlineLarge,
                color = TextOnDark, modifier = Modifier.alpha(progress.value)
            )
            Text(
                "AI-powered sleep sound analysis", style = MaterialTheme.typography.bodyMedium,
                color = TextMutedDark, modifier = Modifier.alpha(progress.value)
            )
        }
    }
}
