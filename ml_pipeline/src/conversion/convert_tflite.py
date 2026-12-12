"""Keras -> TFLite, verify against Keras, write labels + metadata.
Usage: python -m src.conversion.convert_tflite"""
import json, datetime
import numpy as np
import tensorflow as tf
from .. import config as C


def main():
    model = tf.keras.models.load_model(C.MODEL_DIR / "snoozesense_model.keras")
    conv = tf.lite.TFLiteConverter.from_keras_model(model)
    tfl_bytes = conv.convert()
    path = C.MODEL_DIR / "snoozesense_model.tflite"
    path.write_bytes(tfl_bytes)

    d = np.load(C.FEATURE_FILE)
    x = d["X_test"][:64]
    it = tf.lite.Interpreter(model_path=str(path)); it.allocate_tensors()
    inp, out = it.get_input_details()[0], it.get_output_details()[0]
    print("input", inp["shape"], inp["dtype"], "output", out["shape"])
    diffs = []
    for i in range(len(x)):
        it.set_tensor(inp["index"], x[i:i + 1]); it.invoke()
        diffs.append(np.abs(it.get_tensor(out["index"]) - model.predict(x[i:i + 1], verbose=0)).max())
    max_diff = float(max(diffs))
    print("max |tflite - keras| =", max_diff)
    assert max_diff < 1e-3, "TFLite output deviates from Keras"

    json.dump(C.CLASSES, open(C.MODEL_DIR / "class_labels.json", "w"))
    json.dump({
        "model_version": "1.0.0", "created": datetime.date.today().isoformat(),
        "sample_rate": C.SAMPLE_RATE, "segment_seconds": C.SEGMENT_SECONDS,
        "n_fft": C.N_FFT, "hop_length": C.HOP_LENGTH, "n_mels": C.N_MELS, "fmin": C.FMIN, "fmax": C.FMAX,
        "db_floor": C.DB_FLOOR, "input_shape": [1, *C.INPUT_SHAPE], "classes": C.CLASSES,
        "normalization": "power_to_db(ref=1.0), clip to [-80, 0], (db+80)/80",
        "tflite_size_kb": round(len(tfl_bytes) / 1024, 1), "max_abs_diff_vs_keras": max_diff,
    }, open(C.MODEL_DIR / "model_metadata.json", "w"), indent=2)
    print("wrote tflite, class_labels.json, model_metadata.json")


if __name__ == "__main__":
    main()
