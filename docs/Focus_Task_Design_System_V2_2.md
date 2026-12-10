# Focus Task — Design System V2.2

**Status:** Proposed implementation baseline for owner review.  
**Source of truth:** `Focus_Task_Product_Specification_V2.md` (V2.0) and `Focus_Task_Screen_Specification_V2.md` (V2.1). This document defines presentation and appearance behavior only; it does not change product scope or resolve unrelated NEEDS DECISION items. Values and policies proposed here become binding after owner approval. Focus Task remains a working name. Examples are fictitious.

## 1. Visual direction

Modern Minimal Productivity: calm, readable, task-oriented, RTL-first. Native Android with Material 3 components, customized with semantic design tokens. Prefer flat surfaces, restrained outlines, minimal elevation, and meaningful icons. No unnecessary gradients, animations, game scores or decorative distraction. When.Do and Keep are inspiration for ease of use, not assets or layouts to copy. No new network dependency or font downloads. All settings and assets are local.

## 2. Color system

Use semantic roles rather than literal hex values inside feature composables. Light and Dark are fixed defaults. System follows Android appearance. Custom theme is proposed as two independently editable Light/Dark palettes, initialized from defaults; follows system or a user-selected light/dark variant. Switching modes never overwrites custom palettes. Dynamic wallpaper colors are not enabled automatically, to preserve user choices. Accent does not alter quadrant colors or note colors.

| Token | Light | Dark |
|---|---|---|
| background | #F5F6F8 | #15181D |
| surface / card | #FFFFFF | #232830 |
| surfaceVariant | #E9EDF2 | #303741 |
| onBackground / onSurface | #202B38 | #EDF0F5 |
| onSurfaceVariant | #5C6878 | #B6C0CD |
| primary | #486B91 | #A8C7E8 |
| onPrimary | #FFFFFF | #15181D |
| primaryContainer | #DCE9F7 | #314B65 |
| onPrimaryContainer | #243B54 | #E2EFFD |
| secondary | #527A65 | #AFD3BB |
| onSecondary | #FFFFFF | #15181D |
| outlineSubtle | #DCE2E9 | #3A424E |
| outlineInteractive | #788595 | #8794A5 |
| topBar / bottomBar | #FFFFFF | #232830 |
| onTopBar / onBottomBar | #202B38 | #EDF0F5 |
| icon | #5C6878 | #B6C0CD |
| error | #9F3030 | #FFABAB |
| errorContainer | #FBE2E2 | #512C2C |
| onErrorContainer | #752626 | #FFE2E2 |
| success | #276345 | #A9D9B9 |
| warning | #785A09 | #F0D26E |
| strategic | #514C89 | #C7BDF5 |
| delegated | #486B91 | #A8C7E8 |
| overdue | #9F3030 | #FFABAB |

Subtle outlines are decorative; controls requiring a visible border use outlineInteractive or another validated contrasting token. All actionable states (pressed, selected, focused, disabled) must be distinguishable and not rely only on color. Derive Material ColorScheme roles from defaults/custom input and validate actual foreground/background combinations, including buttons, chips, focus and selection. Dark variant is not simply a global inversion.

### 2.1 Quadrant tokens

| Meaning | Base swatch (both modes, user editable) | Light readable label | Dark readable label |
|---|---|---|---|
| Q1 Important/Urgent | #C94B4B | #9F3030 | #FFABAB |
| Q2 Important/Not urgent | #D89038 | #8A4B0B | #FFC27C |
| Q3 Not important/Urgent | #C3A03D | #785A09 | #F0D26E |
| Q4 Not important/Not urgent | #89929C | #4D5966 | #BBC5D1 |
| Unclassified | neutral outline | onSurfaceVariant | onSurfaceVariant |

Use accent strip/dot + text Q1–Q4 or meaning; base swatches are not guaranteed as text colors. Derived readable indicators must adapt when users choose custom colors. Use textual labels for status, overdue, strategic, delegation, expiry and pin. Quadrant does not encode status; Strategic does not replace Q2; pin is an ordering/visibility feature only. Never write Quadrant/Overdue to DB. For a selected task, selection style does not obscure status. Completed style does not reduce contrast below the applicable target for readable content.

### 2.2 Note palette

Persist a stable color ID for a built-in palette, or custom RGB if approved; default/null inherits card surface. Suggested palette pairs:

| ID | Light | Dark |
|---|---|---|
| default | #FFFFFF | #232830 |
| yellow | #F7E6AF | #443B23 |
| green | #DCE9D9 | #2B4032 |
| blue | #DBE7F6 | #293D56 |
| lavender | #E8DDF3 | #3B314C |
| pink | #F5DDE3 | #4D303B |
| cream | #F0E1D1 | #44382C |
| gray | #E3E5E8 | #343A42 |

Color IDs are independent of Matrix colors. Explicit note color remains associated with the note after theme switch; render the appropriate variant. Existing notes keep their color ID even when the user changes the default palette (editing palette semantics requires owner approval). Choose note foreground and secondary foreground to preserve contrast on that surface. No automatic semantic categorization by color. Checklist items are Note data, not Task data. No image, audio, drawing or attachment tools in V1.

## 3. Typography

Default proposal: bundled Vazirmatn (Persian and Latin); System option uses device fonts and fallback. Additional families only after checking redistribution licenses, actual Persian glyph coverage, weights and mixed RTL/LTR. Include license notices in About. No loading fonts from the web. Additional font selection does not imply arbitrary font-file importing in V1.

| Role | Size sp | Line height sp | Weight |
|---|---:|---:|---:|
| screenTitle | 24 | 34 | 700 |
| sectionTitle | 20 | 30 | 600 |
| taskTitle | 16 | 25 | 500 |
| taskDescription | 14 | 22 | 400 |
| noteTitle | 18 | 28 | 600 |
| noteBody | 16 | 26 | 400 |
| body | 16 | 26 | 400 |
| secondaryBody | 14 | 22 | 400 |
| time / metadata | 12 | 19 | 400 |
| buttonLabel | 14 | 22 | 500 |
| navigationLabel | 12 | 18 | 500 |
| metricValue | 28 | 38 | 600 |

### 3.1 Scaling and overrides

App-wide scale: Small 0.90, Normal 1.00, Large 1.15, Extra Large 1.30, Custom 0.85–1.60 in increments of 0.05. This is a multiplier on the selected base role; Android system font scaling remains active through Compose sp. Do not multiply fontScale manually or disable accessibility scaling. No fixed text container heights. Let text wrap, grow and scroll. Use actual font metrics and test Persian diacritics, long titles, mixed Latin, URLs and dates.

Independent optional base-size overrides: Task title 14–24sp, task description 12–22sp, note title 14–26sp, note body 14–26sp; step 1sp. Null override = default role. Each role's override replaces its base size; global scale is then applied once. Weight override: Default, Regular, Medium, Bold for editable content roles (not all headings and semantic emphasis); use supported weights and fallback. Note line-height ratio suggested 1.4–2.0 with default 1.625, applied proportionally to body size. User can reset each override. Preserve size differences between headers and body unless constrained by accessibility. Large font may change layout, not the stored text.

## 4. Spacing, shape and density

Spacing tokens: 4, 8, 12, 16, 24, 32dp; optionally 2dp for fine visual alignment only. Screen horizontal padding 16dp; vertical section gap 24dp; card padding 12dp; card-to-card gap 8dp; icon-to-text gap 8dp; dialog padding 24dp. Use logical start/end, not physical left/right, for directional layout. Respect system bars, keyboard, safe insets.

| Token / element | Default |
|---|---|
| small shape | 8dp |
| card radius | 12dp |
| dialog/sheet radius | 24dp |
| FAB radius | 16dp |
| chips | 16dp or pill |
| standard icons | 24dp |
| metadata icons | 18dp visual size, not a touch target |
| interactive target | minimum 48×48dp |
| card minimum height | 64dp; content expands |
| primary button minimum height | 48dp |
| text field minimum height | 56dp |
| FAB | 56dp; target at least 48dp |
| navigation item | 48dp minimum touch target; bar expands for font/insets |
| decorative border | 1dp |
| selected/focus outline | 2dp or distinct visible indicator |
| default card elevation | 0dp, outline |
| sheet/dialog elevation | low tonal elevation, no heavy shadow |

Density: Compact = card padding 8dp / inter-card 4dp; Normal = 12dp / 8dp; Comfortable = 16dp / 12dp. Does not change touch target minimum or typography. Custom card radius 0–24dp, step 2; optional border style none/subtle/visible (controls still need visible boundaries). Density is not a substitute for font sizing. No fixed-height card for multi-line content.

## 5. Component contract

Each component has default, pressed, selected/focused, disabled (if relevant), loading/error (if applicable), Light/Dark/Custom, RTL and large-font variants. Receive UI state and callbacks only; do not fetch Room or evaluate business eligibility inside composables. Parent screens/use cases supply derived Quadrant and overdue state. Content descriptions for icon-only actions; decorative icons are excluded from TalkBack.

| Component | Required design / behavior |
|---|---|
| AppScaffold | Top bar, contextual FAB, five bottom destinations in RTL, system insets; secondary screens Back; preserve screen state |
| AppTopBar | title, appropriate menu/back, search/settings/overflow actions; title wraps or accessible full label; no forced collisions |
| AppBottomBar | Today, Tasks, Timeline, Goals, Notes; icon + label; selected background + semantics; adapt at larger text/window sizes |
| TaskCard | checkbox, title, quadrant label/indicator, optional schedule/deadline, list/project, status/strategic/follow-up/pin, overflow; tap opens details; checkbox action distinct |
| TaskCheckbox | checked/unchecked from actual state, 48dp target, localized action/state labels; pending save guard, no fake success |
| QuadrantBadge | short textual label or Q code with accessible meaning; derived token, no color-only information |
| StatusBadge | human-readable status; not an arbitrary editable dropdown without validated transitions |
| DeadlineLabel / PlannedTimeLabel | explicit time meaning; distinct icons/labels; date-only value not falsely shown as midnight |
| OverdueIndicator | label «مهلت گذشته» with icon/color; no stored status change |
| StrategicFocusCard | goal/project, commitment, real next action, optional estimate, textual strategic marker; no synthetic task |
| DelegatedFollowUpCard | task title, person, follow-up time, status; no implied completion |
| ListCard | name, color marker, active count; overflow rename/color/order/delete with confirmed policy |
| NoteCard | title if present, text/checklist preview, color, pin, labels; variable height; accessible click; full text in editor |
| NoteEditor | title optional, text or checklist, toolbar with Pin/Color/Labels/Links/Create Task/Archive/Trash; Saving/Saved/Error; keyboard aware |
| ChecklistItem | independent checkbox, editable text, reorder/delete actions; no Task metrics |
| LabelChip / FilterChip | clear selected state, readable text, optional remove action with target minimum |
| SearchField | query, clear, results/empty state; RTL-aware, no network |
| FilterBar | scroll/wrap chips, reset, count/selected state; preserve active filters |
| CalendarDayCell | date, selected/today labels, schedule vs deadline indicators; accessible full date and counts; offer agenda alternative when cells are too small |
| TimelineModeSelector | Day/Week/Month segmented or adaptive selector; readable at large font |
| GoalCard / ProjectCard | title, target, status, counts, strategic marker and real activity warning; no false progress percentages |
| MetricCard | title, value or insufficient data, numerator/denominator context, period; no overall success score |
| PrimaryButton | high-emphasis action; fill primary/onPrimary; pressed/disabled/loading; label not replaced by unlabeled spinner |
| SecondaryButton | outlined/tonal; cancel or secondary action; no reliance on color |
| DestructiveButton | explicit consequence, error token, confirmation as required by product rules |
| FormField | label, placeholder, helper, validation; multiline wraps; errors preserved with input |
| DateTimePicker | calendar setting, date-only vs date+time, clear action; validates outside UI |
| EmptyState / ErrorState | calm factual copy, actionable retry/add, no guilt or invented feedback |
| Snackbar | transient status, Undo if applicable; accessible announcement and action; duration policy defined by product owner |
| ThemePreview / ColorPicker / FontSelector | local draft, contrast validation, role names, preview and reset; no save until Apply for appearance |

### 5.1 Task card variants

Normal, Unclassified, Q1–Q4, Strategic, Delegated, Overdue, Completed. These can overlap, not mutually exclusive categories. Keep neutral card background and a small quadrant indicator; no full red/orange card by default. Completed appearance = user-selected faded, strike-through, both or hidden in active views; History remains unaffected. Do not clip long titles; condensed preview may ellipsize noncritical metadata only, with full details available. No swipe-only actions; any reorder gesture has alternative move up/down action where practical. Manual ordering scope follows approved product rule.

### 5.2 Notes layout

Default grid two columns on normal portrait width; fallback one column/List at narrow width or large font. Larger windows may add columns based on minimum card width, not invent tablet-only features. Keep pinned group above others. Grid should preserve meaningful reading order in RTL; use variable-height cards with accessible focus order. Preview limit configurable (suggest 3/6/10 lines), editor always shows full content. Checklist preview may show remaining count. Color swatches have named selection state and border; do not rely on hue. Notes editor may use full-screen layout without bottom nav to preserve editing space. Keyboard actions and navigation must not discard unsaved text.

## 6. Appearance settings — interaction specification

Entry: Settings → Appearance. Use dedicated sections and a preview panel (sample Task, Note, primary button, navigation, metadata in Persian/Latin). Proposed uniform Apply/Cancel policy for appearance: edits apply immediately to local preview only; Apply validates and writes complete snapshot atomically to DataStore; Cancel drops draft; system Back with dirty draft asks Apply/Discard/Continue; Reset creates a default draft and requires Apply. Non-appearance simple preferences use their existing product-specific behavior, not necessarily this policy. Theme changes never reset Navigation or edit state. Preview examples are not real tasks or notes.

| Section | User controls |
|---|---|
| Theme | System / Light / Dark / Custom; Custom variant follows system or fixed variant (proposal) |
| Fonts | bundled family, global scale/presets, optional per-role size and content weight, note line spacing |
| Colors | preset default palette; editable app background, card, primary/secondary text, primary and secondary, top/bottom bar and respective text, icon, outline, Q1–Q4; Note palette separately |
| Cards | density, radius, border style |
| Completed | faded / strike-through / both / hidden |
| Preview | switch sample Task/Note/Navigation and Light/Dark; show text contrast feedback |
| Reset | reset section, role or all appearance; never delete product data |

Color picker proposed controls: swatches plus RGB/HEX entry (#RRGGBB only, opaque), reset to default for selected role, current and proposed color. Automatically derive onPrimary/onSecondary/indicator text from validated foreground candidates; if user chooses explicit foreground honor only valid values. Color changes confined to appearance roles. Validation checks all combinations affected by a change, not just the picker sample. On invalid combo show which pair is unreadable and a suggested fix; Apply disabled until resolved. Do not silently override choice or silently save a fallback. If an invalid persisted/legacy value is loaded, render safe defaults for affected roles with recoverable settings warning, preserve unrelated data. Light and Dark palettes stored separately. Backup includes appearance preferences and note color IDs, with validated versioned import.

## 7. Accessibility and RTL

Proposed minimum contrast ratios: 4.5:1 ordinary text, 3:1 large text (at least 18pt normal or 14pt bold in WCAG terms; conservatively use 4.5 for all app text where possible), 3:1 essential controls/indicators against adjacent surface. For custom colors use actual composited sRGB colors, not raw hex if opacity is involved. Relative luminance from linear sRGB channels; contrast = (Llighter+0.05)/(Ldarker+0.05). Do not equate decorative borders with actionable boundaries. For completed fade, retain legibility rather than blanket alpha. Default palette calculations: white on #486B91 = 5.54:1; #5C6878 on #F5F6F8 = 5.24:1; #EDF0F5 on #232830 = 12.97:1; #B6C0CD on #232830 = 8.05:1. Base Q2/Q3 on white are below 3:1; use readable derived label/indicator and text instead. These checks are examples, not full accessibility certification.

- 48dp minimum interactive targets; enough spacing to avoid mistaken taps; keyboard and TalkBack access.
- Native LayoutDirection.Rtl for Persian, start/end padding. Mirror directional navigation icons only; do not mirror symmetric or semantic non-directional icons. Render user content direction appropriately, isolate inline Latin and numeric dates, no manual string reversal. Numbers/dates use locale preference; stored values unchanged.
- Test system font scale 1.0, 1.3, 1.5, 2.0 and custom app scale extremes, screen widths around 320/360/412dp, larger windows and landscape. Test keyboard insets, long Persian text, English and mixed text, empty state, errors and offline. At extreme scales allow vertical layout/scroll rather than shrinking fonts. Calendar may offer agenda view for accessibility; no forced tiny hit targets.
- State semantics: checkbox selected/checked, filters selected, error announcements and save status. Icon-only button localized description. Focus order follows visual and logical reading order. No duplicated TalkBack reading from decorative icons. Reduced motion: avoid unnecessary motion and respect platform animation settings.

## 8. Layout patterns by feature

Today: header date; optional small factual counts; collapsible urgency/scheduled/strategic/follow-up/pin/optional sections. Protect strategic visibility per domain rules, not color or visual size. Task hub: four entry views (All/Inbox/Lists/Matrix); filters and sort in overflow if space narrow, one-tap Matrix access. Matrix: 4 vertical collapsible groups, no fifth quadrant; no unapproved drag or tablet dashboard. Timeline: Day/Week/Month; distinguish planned, due, follow-up in labels; month cells summarize rather than crowd. Goals: Goal/Project cards, real Next Action and Weekly Review entry; charts not gamified. Notes: separate grid/list and editor, labels/archives/trash; no Task state. Insights: use text and accessible bar/count charts where approved; do not invent denominator or charts not yet approved. History: chronological readable items. Settings: grouped navigation, search not required, clear previews and destructive confirmations. Backup: clear progress and results; no claim of success before actual save.

## 9. Theme implementation contract (proposed)

One app module, existing package structure. No dependency versions pinned by this design document. Illustrative locations:

```text
ui/theme/
  ColorTokens.kt
  TypographyTokens.kt
  SpacingTokens.kt
  ShapeTokens.kt
  DensityTokens.kt
  FocusTheme.kt
  ThemeResolver.kt
  ContrastValidator.kt
ui/components/
  TaskCard.kt
  NoteCard.kt
  AppScaffold.kt
  QuadrantBadge.kt
  ...
feature/settings/appearance/
  AppearanceScreen.kt
  AppearanceViewModel.kt
  AppearanceUiState.kt
  ThemePreview.kt
  ColorPicker.kt
  FontSelector.kt
data/preferences/
  SettingsDataStore.kt
  AppearancePreferencesMapper.kt
```

`AppearancePreferences` concept: themeMode; customVariantPolicy; fontFamilyId; scale; roleSizeOverrides; optional contentWeight; noteLineHeightRatio; lightPalette/darkPalette role overrides; quadrant color overrides; note palette defaults; density; radius; borderStyle; completedStyle. Store stable enum names/IDs (not localized labels or resource indices) and versioned serialization; validate unknown IDs/ranges, fallback safely. Note-specific color belongs to Room NoteEntity; global appearance preferences belong to DataStore. Choose exact Preferences/Proto serialization at Foundation according to prior documents; no second source of truth.

Flow: DataStore → SettingsRepository → observed StateFlow → root FocusTheme → MaterialTheme + custom semantic CompositionLocals → reusable components. `ThemeResolver` pure: settings + system dark flag → effective tokens; `ContrastValidator` pure: effective colors → violations + suggested alternative. Typography uses `sp`, Android accessibility scaling naturally; no activity-wide fontScale override. Theme preview uses a nested FocusTheme based on draft, does not write settings until Apply. Composable previews use fixture data only. No feature-specific hardcoded palette/size; platform exception values should be documented. No business logic (Today selection, Quadrant calculation, history, etc.) in theme or composables.

## 10. Acceptance and test checklist

| Test | Acceptance |
|---|---|
| Light/Dark/System | switching respects mode and persists choice; no lost draft in Task/Note editor |
| Custom variant | two palettes retained independently; theme follows proposed variant policy |
| Color picker | valid hex accepted, invalid format rejected, contrast issue names pair; no silent correction |
| Apply/Cancel/Reset | preview only before apply; cancel leaves stored data; reset only appearance; process restart confirms persistence |
| Global scale | all roles affected once, system font scaling still active |
| Per-role size | independent override, reset to baseline; other content unaffected |
| Note colors | same color ID rendered correctly across modes, contrast and independent priority colors |
| Density/radius | changes spacing/shape while keeping accessible controls |
| Completed style | presentation only; History and metrics unchanged |
| Task variants | combined Q1+Overdue+Delegated+Strategic readable; single TaskCard in Today per ID |
| RTL / mixed language | correct reading order and no reversed Latin/date strings |
| Accessibility | talkback labels, selected states, no color-only meaning; reachable actions at large font |
| Offline | fonts and theme controls work without internet |
| Backup | appearance preferences and note color IDs restored with validated compatibility |
| Design regression | component previews/screenshots for normal, large font, compact, both themes, empty/error states; compare approved snapshots |

Unit tests: token resolution, color math and invalid combinations, fallback for corrupted prefs, font scale/override bounds, theme variant selection and note color mapping. Compose tests: Apply/Cancel, labels and selection, interaction targets, large text, Back and keyboard. Manual accessibility check is still required; passing numeric contrast alone is not sufficient. This document contains no executed Android UI tests or final visual assets.

## 11. Approval gates and next handoff

Proposed defaults: Vazirmatn, System theme, Normal size/density, primary #486B91 in light, card radius 12dp; default note grid; user customization enabled. Exact font files/licenses and alternate families remain open; all palettes, dimensions and Apply/Cancel/contrast policy above are proposed design decisions. Owner approval of V2.2 can settle the design-specific NEEDS DECISION items (font default, palette, spacing, radius, elevation, typography, form/button styles, low-contrast behavior); decisions outside presentation remain open. No automatic addition of recurring tasks, subtasks, attachments, widget, AI, Cloud, accounts or network.

Next phase: Domain & Data Specification V2.3 — resolve lifecycle transition table, time/date precision, Goal/Project/Task and Note/List relations/deletion, Next Action, Today engine eligibility/priority/dedup/strategic protection, reminder scheduling, metrics, and backup schema. Foundation only after blocking decisions (including Package ID, SDK, dependency versions, privacy/backup behavior) are settled. Claude Code reads V2.0, V2.1 and V2.2, resolves conflicts explicitly, implements approved phase only, and writes tests. No claim that implementation or UI validation is complete.
