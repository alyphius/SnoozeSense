# AI Model Documentation

## 1. Overview

SnoozeSense uses TensorFlow Lite for on-device sleep sound classification.

The model supports five classes:
- Snoring
- Coughing
- Talking
- Breathing
- Background

## 2. Audio Preprocessing

| Parameter | Value |
|---|---|
| Sample rate | 16,000 Hz |
| Channels | Mono |
| Format | PCM 16-bit |
| Segment duration | 3 seconds |
| Inference hop | 1.5 seconds |
| FFT size | 1,024 |
| FFT hop | 512 |
| Mel bands | 64 |
| Minimum frequency | 50 Hz |
| Maximum frequency | 8,000 Hz |

## 3. Feature Extraction

1. Capture mono audio.
2. Divide audio into 3-second segments.
3. Extract log-Mel spectrogram features.
4. Clip decibel values to [-80, 0].
5. Normalize values to [0, 1].
6. Generate input tensor `[1, 94, 64, 1]`.

## 4. Model Architecture

The documented CNN contains:
- Three convolutional blocks.
- Batch normalization.
- ReLU activation.
- Max pooling.
- Global average pooling.
- Dropout.
- Dense layer with 64 units.
- Five-class softmax output.

## 5. Android Integration

Model asset:

`android/app/src/main/assets/snoozesense_model.tflite`

The Android monitoring implementation captures audio, prepares features, and passes them to the TensorFlow Lite classifier.

A silence gate checks audio levels before inference. Extremely quiet audio is skipped to reduce false detections.

## 6. Model Configuration

Previously verified configuration:
- Input shape: `[1, 94, 64, 1]`
- Output shape: `[1, 5]`
- Sample rate: 16 kHz
- Segment duration: 3 seconds
- Inference hop: 1.5 seconds

## 7. Evaluation

Actual accuracy, precision, recall, and F1-score must be obtained from the evaluation pipeline.

Check `ml_pipeline/models/metrics.json` when available.

## 8. Known Testing Limitations

The emulator test showed:
- Microphone initialization succeeded.
- RMS was 0.0.
- Peak was 0.0.
- Inference was skipped because audio was silent.

Physical-device microphone capture and real-world classification still require verification.
