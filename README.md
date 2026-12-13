# SnoozeSense
## AI-Powered Sleep Sound Monitoring and Analysis

SnoozeSense is a native Android application that monitors and classifies sleep-related sounds using an on-device TensorFlow Lite model.

### Technology Stack
- Kotlin and Jetpack Compose
- MVVM architecture
- Hilt dependency injection
- Room database
- Kotlin Coroutines and Flow
- TensorFlow Lite
- Python and TensorFlow

### Supported Sound Classes
1. Snoring
2. Coughing
3. Talking
4. Breathing
5. Background

### Implementation Status

| Feature | Status |
|---|---|
| Android application structure | Implemented |
| Compose user interface | Implemented |
| MVVM architecture | Implemented |
| Dependency injection | Implemented |
| Room database | Implemented |
| Microphone permission handling | Implemented |
| AudioRecord capture | Implemented |
| Foreground monitoring service | Implemented |
| Audio-level diagnostics | Implemented |
| Silence detection | Implemented |
| TensorFlow Lite integration | Implemented |
| Sound classification pipeline | Implemented |
| Physical phone microphone test | Pending |
| Real-world sound classification test | Pending |
| Overnight monitoring test | Pending |
| Battery performance test | Pending |

Implementation does not mean that every feature has passed testing.

### Audio Configuration
- Sample rate: 16 kHz
- Channels: Mono
- Audio format: PCM 16-bit
- Segment duration: 3 seconds
- Inference hop: 1.5 seconds
- Feature dimensions: 94 x 64 x 1

### Project Documentation
- `docs/architecture.md`
- `docs/database-design.md`
- `docs/ai-model-documentation.md`
- `docs/testing-plan.md`
- `docs/user-manual.md`
- `ml_pipeline/README.md`

### Privacy and Safety
- Microphone permission is required.
- Sound classification is intended for informational purposes.
- SnoozeSense is not a medical device.
- It does not diagnose sleep apnea or measure clinical sleep stages.
