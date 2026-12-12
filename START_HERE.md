# What you do (Windows)

1. Unzip to `C:\Users\<you>\Documents\SnoozeSense`.
2. Android Studio -> New Project -> Empty Activity (Compose), name SnoozeSense, package `com.workineh.snoozesense`,
   Kotlin DSL, min SDK 26, location `...\SnoozeSense\android`. Let it sync once. This creates the Gradle wrapper and launcher icons.
3. Copy this zip's `android\` contents OVER the generated project (overwrite). Delete the generated `MainActivity.kt`
   and `ui\theme\` folder in the old package location if they remain.
4. In `android\gradle\wrapper\gradle-wrapper.properties` set Gradle 8.9 (see `android\gradle\gradle-wrapper.properties.txt`).
5. File -> Sync. Gradle JDK must be 17.
6. Terminal: `cd android; .\gradlew.bat assembleDebug`, then run on a device/emulator. Expect splash -> bottom-nav scaffold.
7. Run the database tests: `.\gradlew.bat connectedDebugAndroidTest` (device/emulator running).
8. Send me the first error text if anything fails. Do not continue to Phase 7 until 6 and 7 pass.
9. ML: open `ml_pipeline\notebooks\SnoozeSense_Training.ipynb` in Google Colab and follow `ml_pipeline\README.md`.
   You must supply speech clips for `talking` and check dataset licenses.

10. After it builds, the app starts with no data, so Dashboard, History and Reports show empty states until sessions exist
    (they only appear after the audio engine from Phases 7-8 records real ones). Settings and theme switching work now.
