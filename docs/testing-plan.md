# Testing plan
| Area | Test | Where |
|---|---|---|
| Room CRUD, cascade, summary, recovery, retention | `RepositoryTest` (instrumented) | `app/src/androidTest` |
| Feature extraction shape | Run `features.py` check (94x64x1) | ml_pipeline |
| TFLite vs Keras parity | `convert_tflite.py` asserts max diff < 1e-3 | ml_pipeline |
| Kotlin vs Python features | Compare on the same WAV (Phase 8) | to do |
| Overnight service, battery, memory, recovery | Manual on device (Phase 10) | to do |
Record real results in this file as you run them.
