# Karam 1.0.0 — Manual Acceptance Test Plan

## A. Installation and branding
- Install `app-debug.apk` on a supported Android phone (Android 8.0+).
- Confirm launcher label is Karam and the custom K icon appears.
- Open the app; confirm Persian RTL layout and five main navigation destinations.

## B. Tasks and Inbox
- Create a quick task. Confirm it appears in Inbox.
- Edit it and assign importance/urgency. Confirm the correct Q1/Q2/Q3/Q4 is shown.
- Set planned time, deadline, expiry, estimated duration and a project/list.
- Start, complete, undo completion, postpone, delegate and discard a task.
- Confirm history records the important transitions.
- Force-close and reopen. Confirm all task data remains.

## C. Today and Matrix
- Create tasks that match more than one Today condition (e.g. Q1 + due today + pinned).
- Confirm the same task appears only once in Today.
- Create a weekly focus commitment and a strategic task. Confirm the strategic slot respects the configured limit.
- Confirm each task is placed in the correct matrix quadrant from importance and urgency.

## D. Notes
- Create a text note and a checklist note.
- Change note colors, pin notes, edit tags and search by title/content/tag/checklist item.
- Check/uncheck checklist items and confirm persistence.
- Switch between grid and list display.
- Archive a note, restore it, move another note to trash, restore it and test permanent deletion.
- Create a task from an existing note. Confirm the note remains and the task appears in Inbox.

## E. Goals, projects and weekly review
- Create a goal and a project linked to it.
- Create a standalone project.
- Link tasks to projects.
- Create a weekly commitment linked to a goal/project/task.
- Complete a commitment and confirm the weekly status changes.
- Check stagnation warning after changing the threshold in settings.

## F. Calendar, reminders and reports
- Set planned and deadline date/time values; confirm they appear in Timeline.
- Request notification permission and schedule a future reminder.
- Reboot the phone and verify pending reminders are rescheduled.
- Check Insights and History values against the test records.

## G. Appearance and accessibility
- Test System, Light, Dark and Custom theme modes.
- Change accent, background, card, text, Q1–Q4 and note palette colors.
- Enter invalid HEX and confirm save is blocked.
- Enter low-contrast text/background colors and confirm save is blocked.
- Change overall, title and note text scales.
- Change density and completed-task display mode.
- Force-close/reopen and confirm all appearance preferences persist.

## H. Backup and restore
- Create a JSON backup.
- Create additional test records after backup.
- Restore the earlier backup and confirm data is replaced by the backup state.
- Try an invalid/unsupported JSON file and confirm the existing database is not replaced.
- Repeat on a test installation before using backup/restore on important personal data.

## I. Privacy
- Inspect the merged manifest: the app should not request INTERNET permission.
- Confirm no login or cloud account is required.
- Confirm backup is written only to the user-selected document location.
