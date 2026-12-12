"""Evaluate on the held-out TEST split. Writes only measured values.
Usage: python -m src.evaluation.evaluate"""
import json, time
import numpy as np
import matplotlib; matplotlib.use("Agg")
import matplotlib.pyplot as plt
import tensorflow as tf
from sklearn.metrics import classification_report, confusion_matrix, ConfusionMatrixDisplay
from .. import config as C


def latency_ms(fn, x, runs=50):
    fn(x)
    t = []
    for _ in range(runs):
        s = time.perf_counter(); fn(x); t.append((time.perf_counter() - s) * 1000)
    return float(np.median(t))


def main():
    d = np.load(C.FEATURE_FILE)
    model = tf.keras.models.load_model(C.MODEL_DIR / "snoozesense_model.keras")
    probs = model.predict(d["X_test"], verbose=0)
    pred = probs.argmax(1)
    rep = classification_report(d["y_test"], pred, target_names=C.CLASSES, output_dict=True, zero_division=0)
    print(classification_report(d["y_test"], pred, target_names=C.CLASSES, zero_division=0))
    cm = confusion_matrix(d["y_test"], pred, labels=range(len(C.CLASSES)))
    ConfusionMatrixDisplay(cm, display_labels=C.CLASSES).plot(cmap="Blues", xticks_rotation=30)
    plt.tight_layout(); plt.savefig(C.MODEL_DIR / "confusion_matrix.png", dpi=150); plt.close()

    h = json.load(open(C.MODEL_DIR / "history.json"))
    fig, ax = plt.subplots(1, 2, figsize=(10, 4))
    ax[0].plot(h["accuracy"], label="train"); ax[0].plot(h["val_accuracy"], label="val"); ax[0].set_title("Accuracy"); ax[0].legend()
    ax[1].plot(h["loss"], label="train"); ax[1].plot(h["val_loss"], label="val"); ax[1].set_title("Loss"); ax[1].legend()
    plt.tight_layout(); plt.savefig(C.MODEL_DIR / "training_curves.png", dpi=150); plt.close()

    sample = d["X_test"][:1]
    metrics = {"test_samples": int(len(d["y_test"])), "report": rep,
               "keras_latency_ms_cpu_median": latency_ms(lambda x: model(x, training=False), sample),
               "note": "Latency measured on the machine that ran this script, NOT on Android."}
    tfl = C.MODEL_DIR / "snoozesense_model.tflite"
    if tfl.exists():
        metrics["tflite_size_kb"] = round(tfl.stat().st_size / 1024, 1)
        it = tf.lite.Interpreter(model_path=str(tfl)); it.allocate_tensors()
        i, o = it.get_input_details()[0]["index"], it.get_output_details()[0]["index"]
        def run(x): it.set_tensor(i, x); it.invoke(); return it.get_tensor(o)
        metrics["tflite_latency_ms_cpu_median"] = latency_ms(run, sample)
    json.dump(metrics, open(C.MODEL_DIR / "metrics.json", "w"), indent=2)
    print("wrote metrics.json, confusion_matrix.png, training_curves.png")


if __name__ == "__main__":
    main()
