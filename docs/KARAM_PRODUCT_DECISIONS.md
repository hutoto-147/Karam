# Karam — Product Decisions (Current Authority)

## Identity
- Product name: **Karam / کارم**.
- Existing public repository: `hutoto-147/Karam`.
- Repository name and public visibility are intentionally retained at the owner's request.
- Android application ID: `com.hutoto.karam`.
- Product is an offline-first personal productivity app.

## Main navigation
1. Today
2. Tasks
3. Timeline / Calendar
4. Goals
5. Notes

Secondary destinations: Inbox, Eisenhower Matrix, Lists, Weekly Review, Insights, History, Settings, Backup, Notes Archive and Notes Trash.

## Core product model
- A task is a unit of executable work with status, importance, urgency, impact, time fields, optional project/list, optional reminder and history.
- Eisenhower quadrant is derived from Importance × Urgency. It is not a manually selected field.
- Planned At, Deadline, Expires At, Reminder and Estimated Duration are separate concepts.
- A note is independent from tasks. It may be text or checklist, may have tags, a personal color, pin/archive/trash state, and may optionally create/link a task.
- Goals contain projects; projects can contain tasks. Projects may also exist without a goal.
- Weekly Focus commitments can optionally reference a goal, project or task.
- Today sections must not duplicate the same task. Strategic slots are bounded by the user's setting.

## Personalization
- Theme: system, light, dark and custom palette (custom palette follows the system's light/dark state).
- Font family: Android system sans-serif, serif and monospace families. System accessibility font scaling remains respected.
- Independent scaling: overall text, titles and note text.
- Custom colors: accent, light/dark backgrounds and cards, light/dark text, secondary text, Q1–Q4 semantic colors and independent note colors.
- Display density: compact, normal and comfortable.
- Completed task display: faded, strike-through, both or hidden in active task lists.
- Strategic daily slots and project stagnation warning threshold are configurable.

## Technical architecture
- Native Android, Kotlin, Jetpack Compose, Material 3.
- Room/SQLite for tasks, lists, goals, projects, reminders, weekly focus, task history, notes and checklist items.
- DataStore for preferences.
- Local notifications only; no server.
- Build and tests run through GitHub Actions. Owner does not have Android Studio.
- No INTERNET permission in the application manifest.

## Explicitly out of scope for v1.0.0
- iOS app, account/login, cloud synchronization, collaboration, AI assistant, recurring tasks, file attachments and external integrations.

## Product reference
When.Do and Keep Notes are references for interaction patterns and user workflows only. Karam must retain its own visual identity and implementation.
