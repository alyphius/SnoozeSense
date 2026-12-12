# SnoozeSense: AI-Powered Sleep Sound Monitoring and Analysis

Native Android app (Kotlin, Compose, Hilt, Room) plus a Python/TensorFlow pipeline for a sound classifier
(snoring, coughing, talking, breathing, background). Fully local: no backend, no cloud, no INTERNET permission.
Not a medical device: it does not diagnose sleep apnea or measure sleep stages.

## Status
| Phase | Status |
|---|---|
| 2 Project setup, theme, navigation | Code written, **needs your build check** |
| 3 Room database, repositories, Hilt, tests | Code written, **needs your build + androidTest run** |
| 4-6 Dataset prep, training, TFLite conversion | Scripts written (feature code tested); **you must run them with real data** |
| 9 (partial) Screens: Dashboard, History, Reports, Settings, theme switching | Code written from the approved design, wired to Room. **Needs your build check** |
| 7-8 Audio engine, foreground service, TFLite classifier, Monitoring screen | Not yet written |
| 9 (remaining) Onboarding, audio playback, 10-11 testing/release docs | Not yet written |

See `docs/` for architecture and database design.
