# Karam — Product Specification
نسخه: Final handoff draft  
نام محصول: **Karam (کارم)**

## 1. هدف محصول
Karam یک اپلیکیشن شخصی مدیریت کارهاست که مدیریت روزمره تسک‌ها را با ماتریس آیزنهاور و تمرکز راهبردی ترکیب می‌کند. هدف آن پاسخ به این سؤال است:

«الان باید روی چه کاری تمرکز کنم، بدون اینکه کارهای کوچک و فوری باعث شوند کارهای مهم و بلندمدت از برنامه زندگی حذف شوند؟»

اپ نباید صرفاً یک فهرست تخت از کارها باشد. باید بین اهمیت، فوریت، اثرگذاری، افق زمانی و زمان‌بندی تفاوت روشن بگذارد.

## 2. اصول غیرقابل مذاکره نسخه اول
- Android Native؛ پیاده‌سازی با Kotlin و Jetpack Compose.
- کاملاً Offline-first و Local-first.
- اطلاعات کاربر فقط روی دستگاه خودش ذخیره شود.
- بدون Backend، Cloud Database، Login، Account، Registration یا همکاری چندکاربره.
- هیچ قابلیت اصلی به اینترنت وابسته نباشد.
- هیچ داده شخصی در Source Code یا GitHub قرار نگیرد.
- بدون telemetry، remote logging و analytics SDK.
- معماری طوری باشد که Repository محلی در آینده قابل جایگزینی با پیاده‌سازی Sync باشد؛ اما Sync در نسخه اول ساخته نشود.

## 3. خارج از محدوده نسخه اول
موارد زیر بدون دستور صریح مالک اضافه نشوند:
- Backend، Cloud، Authentication و ثبت‌نام
- همگام‌سازی Google Tasks یا Google Drive
- Cloud Sync
- نسخه وب/PWA یا iOS
- تسک تکرارشونده
- پیوست فایل
- قابلیت هوش مصنوعی
- Gamification، Streak، Badge و امتیاز موفقیت کلی
- حساب کاربری برای افراد واگذارشده

## 4. مفاهیم اولویت
این مفاهیم باید مستقل باقی بمانند:

### Importance
- `IMPORTANT`
- `NOT_IMPORTANT`
- `UNSET`

### Urgency
- `URGENT`
- `NOT_URGENT`
- `UNSET`

### Impact
- `NORMAL`
- `HIGH`
- `STRATEGIC`

### Horizon
- `TODAY`
- `WEEK`
- `MONTH`
- `QUARTER`
- `YEAR`
- `LONG_TERM`

`Horizon` با `Deadline` یکی نیست. Horizon افق زمانی اثر یا برنامه کار را نشان می‌دهد؛ Deadline آخرین زمان مطلوب انجام آن است.

### محاسبه ماتریس آیزنهاور
کاربر فقط Importance و Urgency را تعیین می‌کند؛ Quadrant به‌صورت محاسباتی تعیین می‌شود و در دیتابیس ذخیره نمی‌شود.

| Importance | Urgency | Quadrant | معنی |
|---|---|---|---|
| Important | Urgent | Q1 | مهم و فوری؛ انجام بده |
| Important | Not Urgent | Q2 | مهم و غیرفوری؛ برنامه‌ریزی کن |
| Not Important | Urgent | Q3 | غیرمهم و فوری؛ تعیین تکلیف/واگذاری |
| Not Important | Not Urgent | Q4 | غیرمهم و غیرفوری؛ کنار بگذار/بعداً |

اگر Importance یا Urgency برابر `UNSET` باشد، تسک هنوز Quadrant ندارد.

## 5. چرخه وضعیت Task
وضعیت‌ها:
- `INBOX` — ثبت سریع و هنوز دسته‌بندی‌نشده
- `PLANNED` — برنامه‌ریزی‌شده
- `IN_PROGRESS` — در حال انجام
- `DELEGATED` — واگذارشده، اما ممکن است نیازمند پیگیری باشد
- `COMPLETED` — انجام‌شده
- `POSTPONED` — به زمان دیگری منتقل‌شده
- `DISCARDED` — تصمیم به انجام‌ندادن
- `EXPIRED` — اعتبار کار گذشته و دیگر موضوعیت ندارد

`OVERDUE` وضعیت ذخیره‌شده نیست. این مقدار در لحظه از روی Deadline و وضعیت فعال محاسبه می‌شود:

`deadlineAt < currentTime AND task is active`

بنابراین یک تسک می‌تواند هم‌زمان `DELEGATED`، دارای `Q1` و `Overdue` باشد.

## 6. مدل زمانی
چهار مفهوم زمانی از هم جدا هستند:
- `plannedAt`: چه زمانی قرار است روی تسک کار شود؟
- `deadlineAt`: حداکثر تا چه زمانی بهتر است کار انجام شده باشد؟
- `expiresAt`: از چه زمانی به بعد دیگر انجام تسک موضوعیت ندارد؟
- `Reminder`: چه زمانی گوشی باید به کاربر یادآوری کند؟

Reminder با Deadline یکی نیست. مثال: یادآوری ساعت ۱۰ و Deadline ساعت ۱۸.

## 7. ساخت و ثبت Task
### Quick Capture
- عنوان تنها فیلد اجباری است.
- با Save، تسک با `INBOX` ذخیره می‌شود.
- Importance، Urgency، Deadline، Project، Impact و Horizon می‌توانند خالی باشند.
- هدف، تخلیه سریع ذهن است؛ کاربر نباید مجبور به تصمیم‌گیری فوری شود.

### Complete Task Details
فرم کامل شامل:
- عنوان و یادداشت
- Importance و Urgency
- Planned At، Deadline، Reminder و Expires At
- Impact و Horizon
- Goal / Project
- Estimated Duration
- Pin

تسک ساخته‌شده از فرم کامل با وضعیت اولیه `PLANNED` ذخیره می‌شود.

### Estimated Duration
گزینه‌های اولیه: ۱۵، ۳۰، ۴۵، ۶۰ و ۱۲۰ دقیقه و مقدار سفارشی. در دیتابیس به دقیقه ذخیره شود.

## 8. Pin
Pin فقط روی نمایش و ترتیب اثر می‌گذارد و Importance، Urgency یا Quadrant را تغییر نمی‌دهد.

## 9. Delegation و Follow-up
فرم واگذاری:
- `delegatedTo`
- `delegatedAt`
- `followUpAt` اختیاری
- یادداشت واگذاری

پس از واگذاری، وضعیت `DELEGATED` می‌شود. واگذاری به معنی تکمیل نیست. اگر Follow-up وجود داشته باشد، در زمان مقرر می‌تواند در Today ظاهر شود و در صورت فعال‌بودن اعلان‌ها، یادآوری محلی دریافت کند.

## 10. Completion، Postpone، Discard و Expiration
### Completion
- `status = COMPLETED`
- `completedAt = now`
- تسک از فهرست فعال خارج و در History ثبت شود.
- Undo موقت ارائه شود.
- ظاهر Completed از Settings قابل انتخاب باشد.

### Postpone
- وضعیت `POSTPONED` شود.
- تاریخ قبلی، تاریخ جدید و زمان تعویق در History ثبت شود.
- قاعده اجباری‌بودن تاریخ جدید و زمان بازگشت به `PLANNED` نیازمند تصمیم مالک است.

### Discard
- وضعیت `DISCARDED` شود.
- از Active View خارج شود.
- در History باقی بماند.
- تأیید قبل از Discard در تصمیم‌های باز مشخص شود.

### Expiration
Deadline گذشته یعنی Overdue؛ Expiration گذشته یعنی `EXPIRED`. این دو نباید یکی شوند. رفتار نهایی Expiration باید در Settings قابل تعریف یا پیش از پیاده‌سازی تعیین شود.

## 11. Goal و Project
- Goal هدف سطح‌بالاست و می‌تواند چند Project داشته باشد.
- Goal می‌تواند بدون Project وجود داشته باشد.
- Project می‌تواند به Goal متصل باشد یا مستقل باشد.
- Project مجموعه‌ای از Taskهاست.
- Task می‌تواند بدون Goal و Project معتبر باشد.
- ساختار Goal → Project → Task اختیاری است.

### فیلدهای Goal
`id, title, description, impact, horizon, targetDate, status, createdAt, updatedAt`

### فیلدهای Project
`id, goalId?, title, description, status, targetDate?, createdAt, updatedAt`

## 12. Strategic Focus
هدف این قابلیت جلوگیری از حذف‌شدن کارهای مهم بلندمدت به دلیل نداشتن Deadline نزدیک است.

نمونه:
- تألیف کتاب تخصصی
- Importance: Important
- Urgency: Not Urgent
- Impact: Strategic
- Horizon: Year

این کار باید با وجود تسک‌های روزمره همچنان در معرض دید باقی بماند.

### Weekly Review
موارد زیر را نمایش دهد:
- Deadlineهای این هفته
- تسک‌های Overdue
- Goal/Projectهای راهبردی
- Delegated Follow-upها

سپس کاربر برای هفته پیش‌رو تعهدهای راهبردی انتخاب کند. هر تعهد می‌تواند متن Commitment و Target Minutes داشته باشد.

### Strategic Slots Per Day
گزینه‌های ۰، ۱، ۲ و ۳. اگر مقدار بیشتر از صفر باشد، Weekly Focus فعال وجود داشته باشد و تسک راهبردی واجد شرایط موجود باشد، Today باید حداقل تعداد تعیین‌شده را نمایش دهد. سیستم نباید تسک مصنوعی بسازد.

## 13. Today Engine
Today صرفاً فهرست تسک‌هایی نیست که تاریخشان امروز است. ترتیب اولیه بخش‌ها:
1. Overdue
2. Deadline Today
3. Important + Urgent
4. Scheduled Today
5. Strategic Weekly Focus
6. Delegated Follow-up
7. Pinned
8. Optional Tasks

اگر یک Task چند شرط را داشته باشد، فقط یک‌بار نمایش داده شود. ترتیب اولویت و Deduplication باید در Domain Layer پیاده‌سازی و تست شود.

گروه‌های Today از Settings قابل روشن/خاموش‌شدن باشند:
- Q1، Q2، Q3، Q4
- Overdue
- Due Today
- Pinned
- Delegated Follow-up
- Strategic Focus

## 14. صفحات و Navigation
صفحات محصول:
- Today
- Inbox
- Tasks
- Matrix
- Timeline
- Goals
- Insights
- Settings

صفحات جزئی:
- Task Detail / Edit / New Task
- Delegation
- Project Detail
- Goal Detail
- Weekly Review
- History / Completed
- Backup / Restore

تعداد Bottom Navigation باید حداکثر ۵ مورد باشد. ساختار پیشنهادی در `OPEN_DECISIONS.md` آمده و تا زمان تأیید، یک تصمیم قطعی تلقی نشود.

## 15. تعریف صفحات
### Today
صفحه اصلی و مهم‌ترین صفحه؛ باید به سؤال «الان روی چه چیزی تمرکز کنم؟» جواب دهد.

### Inbox
فهرست کارهای ثبت سریع و تنظیم‌نشده؛ ساده و بدون فشار برای تصمیم‌گیری.

### Tasks
فهرست کامل با Search، Filter و Sort. فیلترهای اولیه: Active، Delegated، Overdue، Project، Matrix و Deadline.

### Task Detail
عنوان، Quadrant، Status، Planned، Deadline، Reminder، Impact، Project، Note و Actionها:
- شروع
- واگذاری
- تعویق
- تکمیل
- کنارگذاشتن

### Matrix
چهار بخش Q1 تا Q4 با امکان Collapse/Expand در موبایل. رنگ به‌تنهایی نباید معنا را منتقل کند؛ Label و متن نیز لازم است.

### Timeline
سه نما: Day، Week و Month. Planned At و Deadline باید از نظر معنایی و بصری متفاوت باشند.

### Goals و Projects
جزئیات، پروژه‌ها، تسک‌های مرتبط، فعالیت اخیر و ارتباط با Weekly Focus.

### Insights
فقط معیارهای واقعی محاسبه‌شده از داده محلی:
- Completion Rate
- On-Time Rate
- Postponement Rate
- Discard Rate
- Expiration Rate
- Strategic Commitments
- Strategic Follow-through
- Stagnant Projects
- Q2 → Q1 transitions

هیچ Success Score کلی، Gamification یا بازخورد ساختگی تولید نشود. اگر داده کافی نیست، درصد گمراه‌کننده مثل ۰٪ نمایش داده نشود.

### History / Completed
تاریخچه براساس زمان و رویدادها؛ شامل Completed، Discarded و Postponed.

## 16. Settings
گروه‌های تنظیمات:
- Appearance
- Today / Focus
- Timeline
- Notifications
- Task Behavior
- Backup & Data

Appearance جزئیات کامل خود را در `DESIGN_SYSTEM.md` دارد.

## 17. مدل داده و ذخیره‌سازی
- Room / SQLite برای داده‌های اصلی.
- DataStore برای Settings.
- Quadrant و Overdue ذخیره نشوند؛ Derived هستند.
- UI مستقیماً با DAO کار نکند.
- UI → ViewModel → Repository → Local Data Source.
- از Kotlin Coroutines، Flow و StateFlow استفاده شود.

### TaskEntity
`id, projectId?, title, note?, importance, urgency, impact, horizon?, status, plannedAt?, deadlineAt?, expiresAt?, estimatedMinutes?, isPinned, delegatedTo?, delegatedAt?, followUpAt?, createdAt, updatedAt, completedAt?, deletedAt?`

### ReminderEntity
`id, taskId, remindAt, type, status, createdAt, sentAt?`

Types: `CUSTOM`, `BEFORE_DEADLINE`, `FOLLOW_UP`, `OVERDUE`  
Statuses: `PENDING`, `SENT`, `DISMISSED`

### WeeklyFocusEntity
`id, weekStart, goalId?, projectId?, taskId?, commitmentText, targetMinutes?, status, createdAt, completedAt?`

### TaskHistoryEntity
`id, taskId, eventType, oldValue?, newValue?, createdAt`

رویدادهای اولیه: `CREATED`, `STATUS_CHANGED`, `DEADLINE_CHANGED`, `PLANNED_TIME_CHANGED`, `POSTPONED`, `DELEGATED`, `COMPLETED`, `DISCARDED`, `EXPIRED`, `QUADRANT_CHANGED`.

## 18. معماری پیشنهادی
- Compose UI
- ViewModel
- Domain Use Cases / Rules
- Repository Interfaces
- Room / DataStore Local Data Sources

Repositoryهای پیشنهادی:
`TaskRepository`, `GoalRepository`, `ProjectRepository`, `ReminderRepository`, `WeeklyFocusRepository`, `HistoryRepository`, `SettingsRepository`, `BackupRepository`

Remote API در نسخه اول وجود ندارد.

## 19. Notifications
- Reminderها محلی هستند.
- برای زمان‌بندی دقیق از AlarmManager و برای نمایش از Android Notifications استفاده شود.
- WorkManager فقط برای کارهای پس‌زمینه قابل تعویق.
- بازبودن اپ برای دریافت Reminder لازم نباشد.
- پس از Restart یا Update سیستم، Reminderهای Pending از دیتابیس دوباره Schedule شوند.
- اگر Permission داده نشده، Task همچنان ذخیره شود، اپ Crash نکند و به کاربر توضیح داده شود که اعلان تضمین‌شده نیست.

## 20. Backup / Restore
نسخه اول:
- Export Backup
- Import Backup
- فایل JSON نسخه‌دار با `schemaVersion`
- شامل Tasks، Goals، Projects، Reminders، WeeklyFocus، TaskHistory و Settings
- محل ذخیره با Android File Picker توسط کاربر انتخاب شود.
- Backup/Restore روی Main Thread اجرا نشود.
- فایل نامعتبر نباید دیتابیس فعلی را تغییر دهد.
- Merge/Replace و رمزگذاری Backup از تصمیم‌های باز هستند.

## 21. Validation و Error Handling
- عنوان Task اجباری است.
- تاریخ و Reminder باید معتبر باشند.
- قواعد ارتباط Planned، Deadline و Expiration باید صریح و تست‌شده باشند.
- خطاهای اصلی: عنوان خالی، تاریخ نامعتبر، خطای Schedule Reminder، ردشدن Permission، خطای دیتابیس، خرابی Backup، فرمت نامعتبر و تعارض Import.
- خطا باید توضیح روشن و مسیر Recovery داشته باشد و اطلاعات ورودی کاربر تا حد ممکن حفظ شود.

## 22. Privacy و Security
- دیتابیس در App-private storage.
- عنوان و Note تسک در Production Log چاپ نشود.
- هیچ اطلاعات شخصی از دستگاه خارج نشود.
- فایل دیتابیس، Backup، Keystore و اطلاعات محلی نباید وارد Git شوند.
- Encryption دیتابیس و Backup نیازمند تصمیم صریح است.

## 23. Performance
- Queryهای Room فیلترشده و بهینه باشند.
- برای لیست‌ها از LazyColumn استفاده شود.
- کل History بدون نیاز بارگذاری نشود.
- برای Queryهای پرتکرار Index مناسب تعریف شود.
- عملیات عادی باید تقریباً فوری حس شوند.

## 24. Accessibility و RTL
- همه صفحات اصلی با فارسی RTL قابل استفاده باشند.
- Dynamic Font Scaling پشتیبانی شود.
- Touch Target مناسب باشد.
- Iconهای لازم Content Description داشته باشند.
- Checkbox semantics و Screen-reader labels رعایت شود.
- کنتراست متن و پس‌زمینه کافی باشد.
- Quadrant، Status و Warning فقط با رنگ منتقل نشوند.

## 25. Acceptance Criteria کلیدی
- Quick Capture بدون اینترنت کار کند و در Inbox ذخیره شود.
- Full Task Creation تمام فیلدهای انتخاب‌شده را ذخیره کند.
- تکمیل تسک، Status و CompletedAt را تنظیم و History را ثبت کند.
- واگذاری به معنی Completion نباشد.
- Overdue وضعیت ذخیره‌شده نباشد.
- Reminder محلی حتی در بسته‌بودن اپ کار کند؛ در نبود Permission اپ Crash نکند.
- Today تمام گروه‌های تعریف‌شده را با Deduplication نمایش دهد.
- Strategic Focus در صورت وجود شرایط، در Today محافظت شود.
- Matrix تسک‌های فعال را در Quadrant درست نمایش دهد.
- Timeline نماهای Day، Week و Month داشته باشد.
- Goal و Project مستقل از یکدیگر قابل ساخت باشند.
- Insights فقط بر اساس داده واقعی باشد.
- تنظیمات Appearance بعد از Restart باقی بماند.
- تمام قابلیت‌های اصلی با اینترنت خاموش کار کنند.
- Backup نامعتبر دیتای قبلی را خراب نکند.
- داده‌ها بعد از بستن اپ، Process Death و Restart باقی بمانند.
