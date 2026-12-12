
package com.workineh.snoozesense.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class LogMelFeatureExtractorTest {

    @Test
    fun silentAudioProducesValidFeatures() {
        val extractor = LogMelFeatureExtractor()
        val features = extractor.extract(FloatArray(48_000))

        assertEquals(6_016, features.size)
        assertTrue(features.all { it.isFinite() })
        assertTrue(features.all { it in 0f..1f })
        assertTrue(features.all { it == 0f })
    }

    @Test
    fun audioProducesCorrectFeatureDimensions() {
        val extractor = LogMelFeatureExtractor()

        val audio = FloatArray(48_000) { index ->
            (0.5 * kotlin.math.sin(
                2.0 * Math.PI * 440.0 * index / 16_000.0
            )).toFloat()
        }

        val features = extractor.extract(audio)

        assertEquals(6_016, features.size)
        assertTrue(features.all { it.isFinite() })
        assertTrue(features.all { it in 0f..1f })
    }

    @Test
    fun kotlinFeaturesMatchPythonReference() {

        val extractor = LogMelFeatureExtractor()

        // Generate the same 440 Hz signal used in Python.
        val audio = FloatArray(48_000) { index ->
            (0.5 * kotlin.math.sin(
                2.0 * Math.PI * 440.0 * index / 16_000.0
            )).toFloat()
        }

        val kotlinFeatures = extractor.extract(audio)

        // Load Python/Librosa reference features.
        val inputStream = javaClass.classLoader
            ?.getResourceAsStream("reference_features.bin")
            ?: throw AssertionError(
                "Python reference file was not found."
            )

        val bytes = inputStream.use { it.readBytes() }

        val floatBuffer = ByteBuffer.wrap(bytes)
            .order(ByteOrder.LITTLE_ENDIAN)
            .asFloatBuffer()

        val pythonFeatures = FloatArray(floatBuffer.remaining())

        floatBuffer.get(pythonFeatures)

        assertEquals(6_016, pythonFeatures.size)
        assertEquals(kotlinFeatures.size, pythonFeatures.size)

        var maximumDifference = 0.0
        var totalDifference = 0.0

        for (i in kotlinFeatures.indices) {

            val difference = kotlin.math.abs(
                kotlinFeatures[i] - pythonFeatures[i]
            ).toDouble()

            maximumDifference = maxOf(
                maximumDifference,
                difference
            )

            totalDifference += difference
        }

        val meanDifference =
            totalDifference / kotlinFeatures.size

        println("PYTHON VS KOTLIN FEATURE COMPARISON")
        println("Maximum difference: $maximumDifference")
        println("Mean difference: $meanDifference")

        // Allow a small numerical tolerance.
        assertTrue(
            "Maximum difference too large: $maximumDifference",
            maximumDifference <= 0.02
        )
    }
}
