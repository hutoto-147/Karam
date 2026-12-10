# Claude Code Instructions — Karam

You are implementing **Karam (کارم)**, an Android-native, offline-first personal task-management app.

## Read first
1. `README.md`
2. `PRODUCT_SPEC.md`
3. `DESIGN_SYSTEM.md`
4. `theme_tokens.json`
5. `IMPLEMENTATION_PLAN.md`
6. `OPEN_DECISIONS.md`

## Non-negotiable constraints
- Preserve the existing repository structure, package ID, Gradle setup, and working code unless a verified reason requires a change.
- Inspect the repository before editing. Do not assume the repo is empty or recreate it from scratch.
- Product name is Karam / کارم.
- Version 1 is Native Android with Kotlin and Jetpack Compose.
- Local-first and offline-first. No backend, login, cloud, remote API, analytics SDK, telemetry, or remote logging.
- Do not add features listed as Out of Scope in `PRODUCT_SPEC.md`.
- Do not commit personal task data, local databases, backups, signing keys, credentials, or machine-specific local configuration.
- All user-facing screens must support Persian RTL and Android dynamic font scaling.
- Use DataStore for preferences and Room for relational app data.
- UI must not call DAO directly. Use ViewModel, domain rules/use cases, and repositories.
- Quadrant and Overdue are derived values; do not persist them.
- Keep business rules pure and unit-testable.
- Use theme tokens; do not hard-code UI colors inside individual Composables.
- Keep error states recoverable and preserve user-entered data where possible.

## Decision protocol
- Items in `OPEN_DECISIONS.md` under “Confirmed” are fixed.
- Items under “Proposed Defaults” are suggestions, not confirmed owner decisions. Do not silently turn them into irreversible behavior.
- Items under “Must be decided” require a question before implementing that behavior.
- If a decision affects database schema, data loss, notification semantics, import/restore, or privacy/security, stop and ask before proceeding.

## Implementation protocol
1. Inspect repository and report its actual state: modules, package ID, Gradle/AGP/Kotlin versions, current features, build status, and existing tests.
2. Map existing code to the handoff; identify gaps without overwriting working code.
3. Implement one phase at a time from `IMPLEMENTATION_PLAN.md`.
4. Add/adjust Room migrations before changing entities.
5. Add unit tests for Quadrant, Overdue, Today ordering/deduplication, Strategic Focus, and Insights formulas.
6. Add persistence tests for DataStore settings and Room data.
7. Test notifications across permission denial, edits, cancellation, and device restart.
8. Test RTL, large font scaling, light/dark/custom themes, and contrast warnings.
9. Run tests and build. Report exact commands, results, known failures, and remaining decisions.
10. Do not claim that an APK, release, or GitHub update exists unless it was actually built/published.

## Branding
Use:
- App name: `Karam`
- Persian app name: `کارم`
- Default theme mode: System (proposed)
- Default palette: Karam Indigo (proposed)

## Quality bar
The result must be production-oriented: maintainable architecture, tested business rules, stable local persistence, accessible UI, clear empty/error states, and no hidden network dependency.
