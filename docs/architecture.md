# Architecture
MVVM + Clean Architecture, single Gradle module `:app`, packages under `com.workineh.snoozesense`:
`app` (Application, Activity) · `core` (theme, navigation, shared UI) · `domain` (models, repository interfaces) ·
`data` (Room, repository implementations, Hilt modules) · `audio`, `ai` (Phases 7-8) · feature packages
`dashboard`, `monitoring`, `analysis`, `history`, `settings` (Phase 9).

Dependency rule: presentation -> domain <- data. Domain has no Android or Room imports.
Privacy: no INTERNET permission, `allowBackup=false`, audio only in private app storage, saving audio is off by default.
