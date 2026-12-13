# SnoozeSense User Manual

## 1. Introduction

SnoozeSense is an Android application designed to monitor sleep-related sounds and classify them using an on-device machine learning model.

It is intended for personal awareness and informational purposes, not medical diagnosis.

## 2. Microphone Permission

Microphone permission is required for sound monitoring.

Grant microphone permission when Android requests it.

If permission is denied, microphone capture cannot operate.

## 3. Starting Monitoring

1. Open SnoozeSense.
2. Navigate to the monitoring screen.
3. Grant microphone permission if requested.
4. Start monitoring.
5. Keep the monitoring service running during the intended monitoring period.

## 4. Sound Classification

The model supports:
- Snoring
- Coughing
- Talking
- Breathing
- Background

Predictions are machine-learning estimates and may be incorrect.

## 5. History and Events

Saved sleep sessions and sound events can be reviewed through the available history and analysis screens.

Available actions depend on the installed application version.

## 6. Troubleshooting

### No audio detected
- Check microphone permission.
- Check whether the device microphone works.
- Close other applications that may be using the microphone.
- Test on a physical Android phone if emulator audio input is unavailable.

### No sound events detected
Very quiet or silent audio is intentionally skipped before AI inference.

Try testing with a clear sound.

### Monitoring stops
Check microphone permission, notification permissions, Android battery restrictions, and foreground-service behavior.

## 7. Privacy and Safety

- Microphone permission is required.
- SnoozeSense is not a medical device.
- It does not diagnose sleep apnea.
- Classification results are not guaranteed to be accurate.
