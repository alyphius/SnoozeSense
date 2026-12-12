"""Train the CNN. Usage: python -m src.training.train [--epochs 40]"""
import argparse, json
import numpy as np
import tensorflow as tf
from tensorflow.keras import layers, models, callbacks
from sklearn.utils.class_weight import compute_class_weight
from .. import config as C


def build_model(filters=(16, 32, 64), n_classes=len(C.CLASSES)):
    inp = layers.Input(shape=C.INPUT_SHAPE, name="log_mel")
    x = inp
    for f in filters:
        x = layers.Conv2D(f, 3, padding="same", use_bias=False)(x)
        x = layers.BatchNormalization()(x)
        x = layers.ReLU()(x)
        x = layers.MaxPooling2D(2)(x)
    x = layers.GlobalAveragePooling2D()(x)
    x = layers.Dropout(0.3)(x)
    x = layers.Dense(64, activation="relu")(x)
    x = layers.Dropout(0.3)(x)
    out = layers.Dense(n_classes, activation="softmax", name="probs")(x)
    return models.Model(inp, out, name="snoozesense_cnn")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--epochs", type=int, default=40)
    ap.add_argument("--batch", type=int, default=32)
    a = ap.parse_args()
    tf.keras.utils.set_random_seed(C.SEED)
    d = np.load(C.FEATURE_FILE)
    cw = compute_class_weight("balanced", classes=np.arange(len(C.CLASSES)), y=d["y_train"])
    model = build_model()
    model.compile(optimizer=tf.keras.optimizers.Adam(1e-3),
                  loss="sparse_categorical_crossentropy", metrics=["accuracy"])
    model.summary()
    C.MODEL_DIR.mkdir(exist_ok=True)
    cbs = [callbacks.EarlyStopping(patience=8, restore_best_weights=True, monitor="val_loss"),
           callbacks.ReduceLROnPlateau(patience=3, factor=0.5)]
    h = model.fit(d["X_train"], d["y_train"], validation_data=(d["X_val"], d["y_val"]),
                  epochs=a.epochs, batch_size=a.batch, class_weight=dict(enumerate(cw)), callbacks=cbs)
    model.save(C.MODEL_DIR / "snoozesense_model.keras")
    json.dump({k: [float(v) for v in vs] for k, vs in h.history.items()},
              open(C.MODEL_DIR / "history.json", "w"))
    print("saved model + history")


if __name__ == "__main__":
    main()
