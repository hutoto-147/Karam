# Karam — Instructions for Claude Code

## Product identity and owner constraints
- The product name is **Karam** (کارم). Do not rename it to Focus Task.
- The existing GitHub repository is `https://github.com/hutoto-147/Karam` and the owner has explicitly chosen to keep it public. Do not rename the repository or change its visibility.
- Android application ID is `com.hutoto.karam`. Treat it as stable after release; never change it casually.
- The owner uses Windows 11, GitHub web/Desktop, and GitHub Actions. The owner does **not** have Android Studio. Never require Android Studio, a local Android SDK, or local Gradle to follow the normal workflow.
- Build and test through `.github/workflows/android-ci.yml`. Keep the signed release workflow separate.
- Never put keystores, passwords, tokens, personal backups, or signing secrets in this public repository.

## Product principles
- Offline-first. No account, backend, cloud sync, analytics SDK, advertising SDK, or INTERNET permission unless the owner explicitly changes scope.
- Tasks and notes are separate first-class modules. A note can optionally create/link a task, but the note remains an independent record.
- Preserve the product framework and decisions in `docs/KARAM_PRODUCT_DECISIONS.md` and the retained design/specification documents.
- When.Do and Keep Notes are workflow references only; do not copy their branding, icons, proprietary UI, or assets.
- Persian RTL is the primary interface. Keep all important interactions usable on common Android phone sizes.
- The app must have a real launcher icon and a real, functional screen for every navigation destination.
- Do not ship placeholder screens, TODO labels, sample-only screens, or copy saying that core functionality will be added later.

## Architecture
- Kotlin + Jetpack Compose + Material 3.
- Room/SQLite for product data; DataStore for preferences.
- Repository/domain rules should remain independent of Composables where practical.
- Keep task state transitions, Eisenhower classification, Today grouping, backup validation, and date handling testable.
- Do not use destructive Room migrations. Add explicit migrations and tests when schema version changes.
- Preserve foreign-key integrity and backup/restore ordering.
- Every important state transition should be recorded in task history.

## Design system
- All screens must use `KaramTheme` and shared semantic colors.
- Theme, accent, backgrounds, cards, text colors, Q1–Q4 colors, note colors, font family, font sizes, density, and completed-task style are user settings.
- Validate HEX input and text/background contrast. Never silently store malformed colors.
- Keep note colors independent from task priority colors.
- Respect Android accessibility font scaling; custom app scaling must not suppress system scaling.
- Do not hardcode colors in screens when a semantic theme token exists.

## Data and privacy
- No personal data is sent over the network.
- Backup files include tasks, lists, goals, projects, reminders, weekly focus, history, notes, checklist items, and preferences.
- Validate backup references before replacing local data. Restore in foreign-key-safe order and use a Room transaction.
- Do not log task titles, note contents, backup JSON, passwords, or private keys.

## Engineering rules
- Do not claim a feature works until it is implemented and tested.
- Do not claim a build succeeded unless the corresponding GitHub Actions run is green.
- Before changing dependency versions, verify official compatibility for AGP, Gradle, Kotlin, Compose compiler, KSP, Room, and compileSdk.
- Do not introduce new major dependencies without a clear reason.
- Keep `.github/workflows/` buildable from a clean checkout.
- Run unit tests, lint, and APK assembly in CI for every meaningful change.
- For new Room entities, update schema export and add a migration plan.
- Keep the release keystore outside Git. Use GitHub Actions Secrets only.

## Current implementation status
See `docs/IMPLEMENTATION_STATUS.md`. The source package is a release candidate and must pass GitHub Actions and device testing before being called a verified final release.
