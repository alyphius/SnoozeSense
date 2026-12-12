import numpy as np
import tensorflow as tf
from pathlib import Path

from .. import config as C


def main():
    original_path = C.MODEL_DIR / "snoozesense_model.keras"
    test_path = C.MODEL_DIR / "snoozesense_bn_folded_test.keras"

    print("Loading original trained model...")
    original = tf.keras.models.load_model(
        original_path,
        compile=False
    )

    print("Building model without BatchNormalization...")

    new_layers = [
        tf.keras.layers.Input(shape=original.input_shape[1:])
    ]

    layer_map = {}

    for layer in original.layers:
        if isinstance(layer, tf.keras.layers.BatchNormalization):
            continue

        cloned = layer.__class__.from_config(layer.get_config())
        new_layers.append(cloned)
        layer_map[layer.name] = cloned

    folded = tf.keras.Sequential(new_layers)
    folded.build(original.input_shape)

    print("Folding BatchNormalization into Conv2D...")

    previous_conv_original = None
    previous_conv_cloned = None
    folded_count = 0

    for layer in original.layers:

        if isinstance(layer, tf.keras.layers.Conv2D):
            previous_conv_original = layer
            previous_conv_cloned = layer_map[layer.name]

        elif isinstance(layer, tf.keras.layers.BatchNormalization):

            if previous_conv_original is None:
                raise RuntimeError("BatchNormalization has no preceding Conv2D.")

            weights, bias = previous_conv_original.get_weights()

            gamma, beta, mean, variance = layer.get_weights()

            scale = gamma / np.sqrt(variance + layer.epsilon)

            folded_weights = weights * scale.reshape(
                (1, 1, 1, -1)
            )

            folded_bias = (bias - mean) * scale + beta

            previous_conv_cloned.set_weights([
                folded_weights.astype(np.float32),
                folded_bias.astype(np.float32)
            ])

            folded_count += 1

        elif isinstance(layer, tf.keras.layers.Dense):
            layer_map[layer.name].set_weights(layer.get_weights())

    print("BatchNormalization layers folded:", folded_count)

    if folded_count != 3:
        raise RuntimeError(
            f"Expected 3 folded layers, got {folded_count}"
        )

    print("Loading test data...")

    dataset = np.load(C.FEATURE_FILE)
    x_test = dataset["X_test"][:64].astype(np.float32)

    print("Comparing original and folded predictions...")

    original_predictions = original.predict(
        x_test,
        verbose=0
    )

    folded_predictions = folded.predict(
        x_test,
        verbose=0
    )

    max_diff = float(
        np.max(np.abs(original_predictions - folded_predictions))
    )

    mean_diff = float(
        np.mean(np.abs(original_predictions - folded_predictions))
    )

    print("\n========== FOLD VERIFICATION ==========")
    print("Original output:", original_predictions.shape)
    print("Folded output:", folded_predictions.shape)
    print("Maximum absolute difference:", max_diff)
    print("Mean absolute difference:", mean_diff)

    folded.save(test_path)

    print("\nFolded test model saved:", test_path)

    if max_diff > 1e-4:
        raise RuntimeError(
            "Folded model differs too much from the original."
        )

    print("\nSUCCESS: BatchNormalization folding verified.")


if __name__ == "__main__":
    main()
