# SnoozeSense Machine Learning Pipeline

This directory contains the Python pipeline for preparing audio datasets, training the sound-classification model, converting it to TensorFlow Lite, and evaluating its performance.

## 1. Supported Classes

- Snoring
- Coughing
- Talking
- Breathing
- Background

## 2. Environment Setup

Run commands from the `ml_pipeline` directory.

```powershell
pip install -r requirements.txt
```

## 3. Dataset Preparation

Download datasets yourself and verify their licenses before use or publication.

| Class | Suggested source | Notes |
|---|---|---|
| Snoring, coughing, breathing, background | ESC-50 | Small dataset; verify source licenses |
| Snoring | Kaggle or Zenodo datasets | Check individual licenses |
| Talking | LibriSpeech or Common Voice | Ensure compatible licenses and suitable samples |

ESC-50 does not provide a dedicated talking class. Add suitable speech recordings to the talking dataset before training.

## 4. Pipeline Commands

```powershell
python -m src.preprocessing.prepare_esc50 --esc50 <ESC-50-master>
python -m src.preprocessing.build_dataset --aug 2
python -m src.training.train
python -m src.conversion.convert_tflite
python -m src.evaluation.evaluate
```

Run commands only after verifying that the corresponding scripts, arguments, and dataset folders exist.

## 5. Audio Feature Configuration

| Parameter | Value |
|---|---|
| Sample rate | 16,000 Hz |
| Segment duration | 3 seconds |
| Inference hop | 1.5 seconds |
| FFT size | 1,024 |
| FFT hop | 512 |
| Mel bands | 64 |
| Frequency range | 50–8,000 Hz |
| Feature dimensions | 94 x 64 x 1 |

Features are converted to decibel values, clipped to [-80, 0], and scaled to [0, 1].

## 6. Expected Model Outputs

- `snoozesense_model.keras`
- `snoozesense_model.tflite`
- `class_labels.json`
- `model_metadata.json`
- `metrics.json`
- `confusion_matrix.png`
- `training_curves.png`

Actual output locations depend on the pipeline configuration.

## 7. Android Integration

The Android application contains:

`android/app/src/main/assets/snoozesense_model.tflite`

Keep the model, class labels, metadata, input dimensions, and preprocessing configuration consistent.

## 8. Evaluation and Limitations

Record metrics only after running the evaluation script.

A small dataset may not represent real bedroom environments. Test with consented real-world recordings before making claims about overnight classification performance.

Split data by recording source where possible to reduce data leakage.
