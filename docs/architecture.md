# SnoozeSense Architecture

## 1. Overview

SnoozeSense is a native Android application developed using Kotlin and Jetpack Compose.

The application follows an MVVM-oriented architecture with separate presentation, data, audio, and machine-learning responsibilities.

## 2. Technology Stack

- Kotlin
- Jetpack Compose
- MVVM
- Hilt
- Room
- Kotlin Coroutines and Flow
- TensorFlow Lite

## 3. Application Layers

### Presentation Layer
Compose screens display application information and collect user interactions.

### ViewModel Layer
ViewModels manage screen state and coordinate application operations.

### Domain Layer
Contains application models and repository contracts.

### Data Layer
Provides Room database access and repository implementations.

### Audio Monitoring Layer
Responsible for:
- Microphone permission checks.
- AudioRecord initialization.
- Mono PCM audio capture.
- Audio segmentation.
- Audio-level diagnostics.
- Silence detection.

### Artificial Intelligence Layer
Prepares audio features and executes TensorFlow Lite classification.

### Persistence Layer
Room stores application data, sleep sessions, and sound events according to the implemented entities.

## 4. Audio Monitoring Workflow

1. User starts monitoring.
2. Application checks microphone permission.
3. Foreground service starts.
4. AudioRecord initializes microphone capture.
5. Audio samples are collected.
6. Audio levels are checked.
7. Silent input is skipped.
8. Valid audio is prepared for inference.
9. TensorFlow Lite generates a prediction.
10. Qualifying events can be saved.

## 5. Privacy

Microphone access requires user permission.

Do not assume audio is transmitted to a cloud service unless that functionality is explicitly implemented.

## 6. Testing

The emulator reported zero audio levels during testing. Physical-device capture requires independent verification.
