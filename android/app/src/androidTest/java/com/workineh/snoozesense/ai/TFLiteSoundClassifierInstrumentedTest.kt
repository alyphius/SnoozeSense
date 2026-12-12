
package com.workineh.snoozesense.ai

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TFLiteSoundClassifierInstrumentedTest {

    @Test
    fun modelLoadsAndProducesValidPredictions() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val classifier = TFLiteSoundClassifier(context)

        try {
            val features = FloatArray(94 * 64)
            val probabilities = classifier.classify(features)

            assertEquals(5, probabilities.size)
            assertTrue(
                "All predictions must be finite",
                probabilities.all { it.isFinite() }
            )
            assertTrue(
                "Probabilities must be between 0 and 1",
                probabilities.all { it in 0f..1f }
            )

            val total = probabilities.sum()

            assertTrue(
                "Probability sum should be approximately 1, got $total",
                kotlin.math.abs(total - 1f) < 0.01f
            )

            Log.i("SnoozeSenseAI", "TFLITE INFERENCE SUCCESSFUL")

            TFLiteSoundClassifier.LABELS.forEachIndexed { index, label ->
                Log.i("SnoozeSenseAI", "$label = ${probabilities[index]}")
            }

            Log.i("SnoozeSenseAI", "Probability total = $total")

        } finally {
            classifier.close()
        }
    }
}
