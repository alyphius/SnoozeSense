# SnoozeSense Testing Plan

## 1. Testing Checklist

| Area | Test | Status |
|---|---|---|
| Android build | Run assembleDebug | Pending verification |
| Room database | CRUD and persistence | Pending verification |
| Foreign keys | Cascade behavior | Pending verification |
| Repository | Session and event operations | Pending verification |
| Feature extraction | Confirm 94 x 64 x 1 output | Previously checked |
| TensorFlow Lite | Model loading and inference | Implemented; verification pending |
| Model parity | Compare TFLite and Keras | Previously checked |
| Microphone permission | Granted and denied cases | Implemented; device verification pending |
| AudioRecord | Non-zero audio capture | Pending physical-device test |
| Silence protection | Silent input skips inference | Observed in emulator |
| Sound classification | Test real sounds | Pending |
| Event persistence | Verify saved predictions | Pending |
| Foreground service | Continued monitoring | Pending |
| Overnight monitoring | Long-running sessions | Pending |
| Battery | Measure battery usage | Pending |
| Recovery | Test interruptions and restarts | Pending |

## 2. Emulator Microphone Test

The emulator logs showed:
- Microphone initialization succeeded.
- RMS: 0.0.
- Peak: 0.0.
- Silent input was skipped.

The emulator audio hardware also reported a PCM preparation I/O error.

This does not establish that physical-device microphone capture is failing.

## 3. Physical Phone Test

1. Install the latest debug build.
2. Grant microphone permission.
3. Start monitoring.
4. Check RMS and peak values.
5. Test with real sounds.
6. Check classification predictions.
7. Verify that qualifying events are saved.
8. Test monitoring with the screen off.

## 4. Model Evaluation

Record actual metrics after running the evaluation script.

Do not invent accuracy or other evaluation results.

## 5. Test Records

For every test, record:
- Test date.
- Device.
- Android version.
- Test conditions.
- Expected result.
- Actual result.
- Pass or fail.
