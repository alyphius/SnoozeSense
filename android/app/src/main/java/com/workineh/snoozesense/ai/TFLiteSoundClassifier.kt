
package com.workineh.snoozesense.ai

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.Closeable
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TFLiteSoundClassifier(context: Context) : Closeable {

    companion object {
        private const val MODEL_FILE = "snoozesense_model.tflite"

        private const val INPUT_FEATURES = 94 * 64
        private const val OUTPUT_CLASSES = 5

        val LABELS = listOf(
            "snoring",
            "coughing",
            "talking",
            "breathing",
            "background"
        )
    }

    private val interpreter: Interpreter

    init {
        val modelBytes = context.applicationContext.assets
            .open(MODEL_FILE)
            .use { it.readBytes() }

        val modelBuffer = ByteBuffer
            .allocateDirect(modelBytes.size)
            .order(ByteOrder.nativeOrder())

        modelBuffer.put(modelBytes)
        modelBuffer.rewind()

        val options = Interpreter.Options().apply {
            setNumThreads(2)
        }

        interpreter = Interpreter(modelBuffer, options)

        require(
            interpreter.getInputTensor(0).shape()
                .contentEquals(intArrayOf(1, 94, 64, 1))
        ) {
            "Unexpected model input shape."
        }

        require(
            interpreter.getOutputTensor(0).shape()
                .contentEquals(intArrayOf(1, OUTPUT_CLASSES))
        ) {
            "Unexpected model output shape."
        }
    }

    /**
     * Runs inference on 94 x 64 normalized features.
     *
     * @param features A flattened array containing 94 * 64 floats.
     * @return Five class probabilities in LABELS order.
     */
    @Synchronized
    fun classify(features: FloatArray): FloatArray {

        require(features.size == INPUT_FEATURES) {
            "Expected $INPUT_FEATURES features, received ${features.size}."
        }

        val inputBuffer = ByteBuffer
            .allocateDirect(INPUT_FEATURES * 4)
            .order(ByteOrder.nativeOrder())

        for (value in features) {
            inputBuffer.putFloat(value)
        }

        inputBuffer.rewind()

        val output = Array(1) {
            FloatArray(OUTPUT_CLASSES)
        }

        interpreter.run(inputBuffer, output)

        return output[0].copyOf()
    }

    override fun close() {
        interpreter.close()
    }
}
