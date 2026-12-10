# Karam — Implementation Plan

## 1. معماری
`Compose UI → ViewModel → Use Cases / Domain Rules → Repository Interfaces → Room / DataStore`

- UI مستقیماً DAO را فراخوانی نکند.
- State با Kotlin Flow / StateFlow مدیریت شود.
- Repositoryها ابتدا Local باشند.
- لایه Domain به Android UI وابسته نباشد.
- منطق Today، Quadrant و Overdue در Domain Rules مستقل و تست‌پذیر باشد.

## 2. ساختار پیشنهادی
```text
app/
  src/main/java/<package>/
    MainActivity.kt
    App.kt
    navigation/
    data/
      local/
        dao/
        entity/
        converters/
      preferences/
      repository/
      backup/
    domain/
      model/
      repository/
      usecase/
      rules/
    notifications/
    feature/
      today/
      inbox/
      tasks/
      taskdetail/
      taskedit/
      matrix/
      timeline/
      goals/
      projects/
      weeklyreview/
      insights/
      history/
      settings/
    ui/
      components/
      theme/
    util/
```

## 3. ترتیب پیاده‌سازی
### Phase 0 — Foundation
- بررسی مخزن موجود و حفظ package/Gradle فعلی
- Android project، Kotlin، Compose
- Room، DataStore
- Navigation skeleton
- Repository interfaces
- Theme architecture
- Migration infrastructure

### Phase 1 — Basic Task System
- TaskEntity و DAO
- Create / Edit Task
- Quick Capture
- Inbox
- Tasks List
- Task Detail

### Phase 2 — Status Lifecycle
- INBOX، PLANNED، IN_PROGRESS، COMPLETED، POSTPONED، DISCARDED
- Undo
- TaskHistory

### Phase 3 — Eisenhower Matrix
- Importance و Urgency
- Quadrant rules
- Matrix indicators
- Matrix screen

### Phase 4 — Delegation
- DELEGATED
- delegatedTo / delegatedAt / followUpAt
- delegation note
- follow-up display

### Phase 5 — Time Model
- plannedAt
- deadlineAt
- derived overdue
- expiresAt
- estimatedMinutes

### Phase 6 — Reminders
- ReminderEntity
- AlarmManager
- Notification
- Permission handling
- edit/cancel reminder
- restart recovery

### Phase 7 — Today Engine
- Today rules
- section ordering
- deduplication
- Pin
- Overdue / Due Today / Scheduled Today
- Delegated Follow-up
- Today Settings
- Strategic integration point

### Phase 8 — Timeline
- Day / Week / Month
- plannedAt vs deadline
- Timeline Settings

### Phase 9 — Goals & Projects
- Goal CRUD
- Project CRUD
- Task relationships
- Goal Detail / Project Detail
- Delete semantics must be confirmed first

### Phase 10 — Weekly Strategic Focus
- Weekly Review
- WeeklyFocusEntity
- strategic commitments
- targetMinutes
- Strategic Slots
- Today integration

### Phase 11 — Insights
- Completion Rate
- On-Time Rate
- Postponement / Discard / Expiration
- Strategic Follow-through
- Q2 → Q1 detection
- Stagnation Warning

### Phase 12 — Settings & Customization
- Theme modes
- Palettes and custom colors
- Font and font size
- Matrix colors
- Density
- Completed style
- Today configuration
- Timeline configuration
- Notification settings

### Phase 13 — Backup
- JSON Export / Import
- validation
- schema versioning
- Merge/Replace and encryption decisions

### Phase 14 — Polish
- Empty and Error States
- Accessibility
- RTL
- Dynamic Font Scaling
- Performance
- Tablet and Landscape sanity checks
- Visual consistency

## 4. Tests الزامی
### Domain Unit Tests
- تمام 4 حالت Quadrant
- UNSET در Importance یا Urgency → بدون Quadrant
- Overdue فقط برای Task فعال و Deadline گذشته
- Task completed/discarded/expired در Matrix فعال نباشد
- Today ordering و deduplication
- Strategic protection بدون تولید Task مصنوعی
- فرمول‌های Insights با داده‌های مرزی و داده ناکافی

### Persistence Tests
- CRUD برای Task / Goal / Project
- Room migration
- DataStore theme persistence
- Restart persistence
- Backup validation و عدم تخریب DB در فایل نامعتبر

### Notification Tests
- create / edit / cancel reminder
- جلوگیری از Fire شدن Reminder قدیمی بعد از تغییر زمان
- reschedule پس از Restart
- permission denied بدون crash

### UI Tests
- RTL
- Dynamic Font Scaling
- نمایش Labelهای Quadrant
- Theme switching
- Custom color preview و persistence
- Empty / Error states

## 5. Definition of Done
هر Phase زمانی تمام است که:
- کد در لایه درست قرار گرفته باشد.
- تست منطق کسب‌وکار نوشته و اجرا شده باشد.
- داده قبلی با Migration حفظ شود.
- UI در فارسی RTL و اندازه فونت بزرگ قابل استفاده باشد.
- در حالت Airplane Mode قابلیت مربوطه کار کند.
- خطاها پیام روشن و مسیر Recovery داشته باشند.
- قابلیت خارج از Scope اضافه نشده باشد.
