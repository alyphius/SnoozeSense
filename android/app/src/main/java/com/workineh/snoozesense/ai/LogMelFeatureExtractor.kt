
package com.workineh.snoozesense.ai

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sin

/**
 * Converts 3 seconds of 16 kHz mono audio into the
 * 94 x 64 normalized Log-Mel features expected by SnoozeSense.
 *
 * Preprocessing settings match ml_pipeline/src/preprocessing/features.py.
 */
class LogMelFeatureExtractor {

    companion object {
        const val SAMPLE_RATE = 16_000
        const val SEGMENT_SAMPLES = 48_000
        const val SEGMENT_HOP_SAMPLES = 24_000

        private const val FFT_SIZE = 1024
        private const val FFT_HOP = 512
        private const val MEL_BANDS = 64
        private const val FRAME_COUNT = 94

        private const val F_MIN = 50.0
        private const val F_MAX = 8_000.0
        private const val DB_FLOOR = -80.0
        private const val POWER_FLOOR = 1e-10
    }

    private val window = DoubleArray(FFT_SIZE) { index ->
        // Periodic Hann window, matching librosa's default.
        0.5 - 0.5 * cos(2.0 * PI * index / FFT_SIZE)
    }

    private val melFilters = createMelFilters()

    /**
     * @param audio Exactly 48,000 mono samples, normalized to [-1, 1].
     * @return Flattened 94 x 64 features in frame-major order.
     */
    fun extract(audio: FloatArray): FloatArray {

        require(audio.size == SEGMENT_SAMPLES) {
            "Expected $SEGMENT_SAMPLES audio samples, received ${audio.size}."
        }

        val result = FloatArray(FRAME_COUNT * MEL_BANDS)

        val real = DoubleArray(FFT_SIZE)
        val imaginary = DoubleArray(FFT_SIZE)

        val powerSpectrum = DoubleArray(FFT_SIZE / 2 + 1)

        for (frame in 0 until FRAME_COUNT) {

            val frameStart = frame * FFT_HOP - FFT_SIZE / 2

            // Centered STFT with constant zero-padding.
            for (i in 0 until FFT_SIZE) {
                val audioIndex = frameStart + i

                val sample = if (
                    audioIndex >= 0 &&
                    audioIndex < audio.size
                ) {
                    audio[audioIndex].toDouble()
                } else {
                    0.0
                }

                real[i] = sample * window[i]
                imaginary[i] = 0.0
            }

            fft(real, imaginary)

            // Power spectrum: abs(FFT)^2.
            for (bin in powerSpectrum.indices) {
                val re = real[bin]
                val im = imaginary[bin]

                powerSpectrum[bin] = re * re + im * im
            }

            // Apply the Slaney-normalized Mel filterbank.
            for (mel in 0 until MEL_BANDS) {

                var energy = 0.0
                val filter = melFilters[mel]

                for (bin in powerSpectrum.indices) {
                    energy += powerSpectrum[bin] * filter[bin]
                }

                // librosa.power_to_db(ref=1.0, amin=1e-10).
                val db = 10.0 * log10(
                    max(energy, POWER_FLOOR)
                )

                val clipped = db.coerceIn(DB_FLOOR, 0.0)

                val normalized =
                    (clipped - DB_FLOOR) / (0.0 - DB_FLOOR)

                result[frame * MEL_BANDS + mel] =
                    normalized.toFloat()
            }
        }

        return result
    }

    /**
     * Builds the Slaney Mel filterbank used by librosa.
     */
    private fun createMelFilters(): Array<DoubleArray> {

        val minMel = hzToMel(F_MIN)
        val maxMel = hzToMel(F_MAX)

        val melPoints = DoubleArray(MEL_BANDS + 2) { index ->
            minMel + (maxMel - minMel) *
                    index / (MEL_BANDS + 1)
        }

        val hzPoints = melPoints.map { melToHz(it) }

        val fftFrequencies = DoubleArray(FFT_SIZE / 2 + 1) {
            it.toDouble() * SAMPLE_RATE / FFT_SIZE
        }

        return Array(MEL_BANDS) { mel ->

            val left = hzPoints[mel]
            val center = hzPoints[mel + 1]
            val right = hzPoints[mel + 2]

            DoubleArray(FFT_SIZE / 2 + 1) { bin ->

                val frequency = fftFrequencies[bin]

                val lowerSlope =
                    (frequency - left) / (center - left)

                val upperSlope =
                    (right - frequency) / (right - center)

                val triangularWeight =
                    max(0.0, minOf(lowerSlope, upperSlope))

                // Slaney area normalization.
                val normalization =
                    2.0 / (right - left)

                triangularWeight * normalization
            }
        }
    }

    /**
     * Slaney frequency-to-Mel conversion (htk = false).
     */
    private fun hzToMel(hz: Double): Double {

        val linearSpacing = 200.0 / 3.0
        val minimumLogHz = 1_000.0
        val minimumLogMel = minimumLogHz / linearSpacing
        val logStep = ln(6.4) / 27.0

        return if (hz < minimumLogHz) {
            hz / linearSpacing
        } else {
            minimumLogMel +
                    ln(hz / minimumLogHz) / logStep
        }
    }

    /**
     * Slaney Mel-to-frequency conversion (htk = false).
     */
    private fun melToHz(mel: Double): Double {

        val linearSpacing = 200.0 / 3.0
        val minimumLogHz = 1_000.0
        val minimumLogMel = minimumLogHz / linearSpacing
        val logStep = ln(6.4) / 27.0

        return if (mel < minimumLogMel) {
            mel * linearSpacing
        } else {
            minimumLogHz * exp(
                logStep * (mel - minimumLogMel)
            )
        }
    }

    /**
     * In-place radix-2 Cooley-Tukey FFT.
     */
    private fun fft(
        real: DoubleArray,
        imaginary: DoubleArray
    ) {

        val n = real.size

        // Bit-reversal permutation.
        var j = 0

        for (i in 1 until n) {

            var bit = n shr 1

            while ((j and bit) != 0) {
                j = j xor bit
                bit = bit shr 1
            }

            j = j xor bit

            if (i < j) {
                val tempReal = real[i]
                real[i] = real[j]
                real[j] = tempReal

                val tempImaginary = imaginary[i]
                imaginary[i] = imaginary[j]
                imaginary[j] = tempImaginary
            }
        }

        var length = 2

        while (length <= n) {

            val angle = -2.0 * PI / length

            val wLengthReal = cos(angle)
            val wLengthImaginary = sin(angle)

            val halfLength = length / 2

            var start = 0

            while (start < n) {

                var wReal = 1.0
                var wImaginary = 0.0

                for (k in 0 until halfLength) {

                    val even = start + k
                    val odd = even + halfLength

                    val oddReal =
                        real[odd] * wReal -
                                imaginary[odd] * wImaginary

                    val oddImaginary =
                        real[odd] * wImaginary +
                                imaginary[odd] * wReal

                    real[odd] = real[even] - oddReal
                    imaginary[odd] =
                        imaginary[even] - oddImaginary

                    real[even] += oddReal
                    imaginary[even] += oddImaginary

                    val nextWReal =
                        wReal * wLengthReal -
                                wImaginary * wLengthImaginary

                    val nextWImaginary =
                        wReal * wLengthImaginary +
                                wImaginary * wLengthReal

                    wReal = nextWReal
                    wImaginary = nextWImaginary
                }

                start += length
            }

            length = length shl 1
        }
    }
}
