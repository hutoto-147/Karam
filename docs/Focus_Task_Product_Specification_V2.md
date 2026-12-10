# Focus Task — Product Specification & Technical Handoff V2.0

**وضعیت:** چارچوب محصول تثبیت شده برای طراحی و توسعه مرحله‌ای. نام Focus Task موقت است.  
**مبنای سند:** فایل Focus Task Product & Technical Handoff.docx، بخش‌های ۰ تا ۱۲۴، به‌همراه تصمیم‌های جدید درباره Notes، Lists و شخصی‌سازی.  
**مراجع الهام:** When.Do برای سادگی عملیات تسک؛ Keep Notes (با فرض Google Keep) برای تجربه یادداشت‌برداری. این سند ادعای آزمون عملی آن اپ‌ها را ندارد.

## A. دستور استفاده برای Claude Code

این فایل یک مرجع یکپارچه است. بخش A تا L تغییرات نسخه دوم و تصمیم‌های چارچوب محصول را مشخص می‌کند؛ متن سند اولیه بدون حذف محتوای متنی در پیوست آمده است. در تعارض‌ها، متن V2 در بخش A تا L مقدم است. هر تصمیم اجرایی که در V2 تعیین نشده و در پیوست با [NEEDS DECISION] آمده، همچنان باز است؛ قبل از پیاده‌سازی بخش مربوطه تأیید مالک محصول لازم است. پیشنهادهای فنی و مقادیر پیش‌فرض پیشنهادی نیز نباید به‌عنوان تأیید صریح مالک محصول تلقی شوند. هیچ قابلیت خارج از محدوده بدون تأیید اضافه نشود. ابتدا طراحی و قواعد، سپس توسعه و تست مرحله‌ای. 

## B. فلسفه و محدوده محصول

- محصول یک سیستم مدیریت شخصی کارها، اهداف، زمان، تمرکز و اطلاعات است. Today Engine و Strategic Protection تمایز اصلی محصول‌اند.
- Android Native، کاملاً Offline/Local-first، بدون Backend، Login، Account، Cloud، Telemetry و وابستگی شبکه در زمان اجرا. GitHub صرفاً برای کد و داده آزمایشی غیرشخصی است.
- ثبت ساده کار و یادداشت همیشه ممکن است؛ Goal، Project، List و برچسب اختیاری‌اند. قابلیت‌های پیشرفته با نمایش تدریجی ارائه شوند.
- اهمیت، فوریت، Impact، Horizon، Status، Planned At، Deadline، Expires At، Reminder و Pin مفاهیم مستقل‌اند. Quadrant و Overdue مشتق‌شده‌اند و ذخیره نمی‌شوند.
- Notes و Lists به محدوده V1 افزوده می‌شوند. همگام‌سازی، تسک تکرارشونده، زیرتسک، پیوست و تصویر/صدا، ویجت، AI، همکاری چندکاربره، iOS و Web فعلاً خارج از محدوده یا نیازمند تأیید جداگانه هستند. ثبت انبوه، Snooze و عملیات پیشرفته اعلان نیز تا تصمیم جداگانه الزامی نیستند.
- طراحی فارسی و RTL از ابتدا، قابل استفاده با متن انگلیسی، دسترس‌پذیر، بدون بازی‌سازی و امتیاز موفقیت مصنوعی.

## C. معماری اطلاعات و Navigation

نوار پایین پنج مقصد اصلی دارد: امروز (Today)، کارها (Tasks)، تقویم (Timeline)، اهداف (Goals)، یادداشت‌ها (Notes). ترتیب در RTL از راست به چپ همین است.

| مقصد | صفحات و عملیات |
|---|---|
| Today | فوری، عقب‌افتاده، برنامه امروز، پیشرفت راهبردی، پیگیری واگذاری، اختیاری، تنظیمات Today |
| Tasks | همه کارها، Inbox، Lists، Matrix، فیلتر و جست‌وجو، جزئیات، ویرایش و ایجاد |
| Timeline | روز، هفته، ماه، تفکیک Planned و Deadline |
| Goals | اهداف، پروژه‌ها، Weekly Review، Weekly Focus، جزئیات و اقدام بعدی |
| Notes | یادداشت‌ها، برچسب‌ها، سنجاق‌شده‌ها، جست‌وجو، آرشیو و سطل زباله |
| منوی اصلی | Insights، History/Completed، Settings، Backup/Restore |

دکمه افزودن متناسب با مقصد: در Notes یادداشت جدید؛ در Tasks و Today تسک جدید؛ سایر مقاصد عمل مرتبط خود را دارند. Matrix از Tasks با دسترسی مستقیم و یک لمس درون صفحه قابل دسترس باشد. جست‌وجوی سراسری پیشنهادی است؛ جست‌وجوی مستقل Tasks و Notes الزامی است.

## D. Tasks, Lists, Goals & Focus

- Task CRUD و Quick Capture (فقط عنوان اجباری، INBOX) و فرم کامل (PLANNED) مطابق سند اولیه. Lifecycle و واگذاری، تاریخچه، Undo، تعویق و انقضا طبق قواعد سند اولیه و تصمیم‌های رفتاری نهایی.
- List یک دسته‌بندی دلخواه، نه Project. مثال: شخصی، دانشگاه، خرید. یک Project نتیجه مشخص دارد؛ Goal هدف سطح بالاتر است. Task بدون هر سه معتبر است.
- پیشنهاد مدل ساده V1: هر Task می‌تواند حداکثر یک List و یک Project مستقل داشته باشد؛ عضویت همزمان در هر دو ممکن است. یک List می‌تواند چند Task داشته باشد. تغییر List موجب تغییر Project، Quadrant یا Status نمی‌شود. حذف لیست ترجیحاً فقط ارتباط را قطع کند؛ تصمیم حذف نهایی در بخش K.
- Lists: ایجاد، تغییر نام، رنگ، مشاهده کارها، انتقال کارها بین لیست‌ها و مرتب‌سازی دستی. ترتیب دستی نباید اولویت معنایی یا ترتیب Today را تغییر دهد. مرتب‌سازی دستی تنها در نمای انتخاب‌شده و با ترتیب پایدار ذخیره شود؛ قاعده دقیق محدوده مرتب‌سازی در K.
- Today: Overdue، Due Today، Q1، Scheduled Today، Strategic Weekly Focus، Delegated Follow-up، Pinned و Optional. یک Task فقط یک بار نمایش داده شود. Strategic Slots تضمین دیده‌شدن کار راهبردی واجدشرایط در صورت Weekly Focus فعال است؛ کار جعلی ایجاد نشود. اگر کار راهبردی در گروه فوری آمده، علامت راهبردی آن حفظ و برای سهمیه شمرده شود (پیشنهاد رفع تعارض).
- Weekly Review و Goals/Projects مطابق بخش‌های ۱۹ تا ۲۵ و ۳۵ تا ۳۸ سند اولیه. Next Action باید کار واقعی باشد. درصد پیشرفت و دقیقه واقعی بدون داده معتبر گزارش نشوند.
- تقویم روز/هفته/ماه، شمسی و میلادی، شروع هفته قابل تنظیم. پیشنهاد: شنبه برای حالت فارسی. ذخیره زمان مستقل از نمایش تقویم؛ تاریخ روزانه بدون ساعت با زمان دقیق یکی فرض نشود. قواعد timezone و DST و روز بدون ساعت پیش از پیاده‌سازی تعیین شوند.

## E. Notes — ماژول مستقل

### E.1 تجربه کاربر

- ساخت سریع یادداشت TEXT با عنوان اختیاری و متن؛ یا CHECKLIST با آیتم‌های قابل تیک، افزودن، ویرایش، حذف و تغییر ترتیب. یادداشت کاملاً خالی ذخیره نهایی نشود؛ پیش‌نویس هنگام خروج ناخواسته تا حد ممکن حفظ شود.
- ذخیره خودکار تغییرات، با وضعیت قابل فهم ذخیره و حفظ ورودی در صورت خطا. برگشت از ویرایشگر نباید موجب گم‌شدن متن شود.
- نمای شبکه‌ای و لیستی، سنجاق‌شده‌ها در بالا، جست‌وجوی عنوان/متن/آیتم‌های چک‌لیست و فیلتر برچسب. انتخاب رنگ یادداشت از پالت مستقل؛ رنگ Note به Q1-Q4 ارتباط ندارد.
- Label: ایجاد، تغییر نام، تخصیص چند برچسب به یک یادداشت و حذف برچسب بدون حذف یادداشت.
- آرشیو و بازگردانی: یادداشت آرشیوی از نمای اصلی خارج و همچنان در آرشیو قابل جست‌وجو باشد. سطل زباله: حذف نرم، بازیابی و حذف دائمی با تأیید. مدت نگهداری نیازمند تصمیم؛ پیشنهاد اولیه عدم حذف خودکار.
- ارتباط اختیاری با Goal/Project و Task. در صفحه جزئیات موارد مرتبط امکان مشاهده یادداشت‌های پیوندخورده وجود داشته باشد. ساخت یادداشت مستقل نیازمند هیچ رابطه‌ای نیست.
- Create Task from Note: کاربر صریحاً عنوان و در صورت تمایل بخشی از متن را انتخاب کند؛ تسک جدید طبق Quick Capture یا فرم کامل ایجاد و یادداشت اصلی حفظ شود. تغییرات بعدی Task و Note به‌طور خودکار محتوای دیگری را تغییر ندهند.
- تیک Checklist Note معادل Complete Task نیست؛ وارد Today Engine، Matrix، TaskHistory یا Insights نمی‌شود. Notes به‌طور پیش‌فرض Reminder مستقل ندارند؛ ایجاد Task برای مورد زمان‌دار مسیر پیشنهادی است.

### E.2 مدل داده پیشنهادی

| Entity | فیلدهای اصلی |
|---|---|
| ListEntity | id, title, color, sortOrder, createdAt, updatedAt |
| TaskEntity (افزوده) | listId nullable, manualOrder nullable (محدوده ترتیب باید مشخص شود) |
| NoteEntity | id, title nullable, content nullable, type TEXT/CHECKLIST, color nullable, isPinned, isArchived, createdAt, updatedAt, deletedAt nullable |
| NoteChecklistItemEntity | id, noteId, text, isChecked, sortOrder, createdAt, updatedAt |
| LabelEntity | id, name, createdAt, updatedAt |
| NoteLabelCrossRef | noteId, labelId, کلید مرکب |
| NoteTaskCrossRef | noteId, taskId, کلید مرکب |
| NoteProjectCrossRef | noteId, projectId, کلید مرکب؛ پیشنهاد |
| NoteGoalCrossRef | noteId, goalId, کلید مرکب؛ پیشنهاد |

مدل روابط پیشنهادی است و cardinality و قواعد حذف قبل از migration تثبیت شوند. حذف پیوند به معنی حذف محتوای Note یا Task نیست. داده چک‌لیست جدا از متن ذخیره شود. شناسه، FK، unique constraint و index مناسب تعیین شوند. تغییر Note و آیتم‌ها در صورت نیاز در تراکنش واحد انجام شود.

## F. Settings & Customization — ماژول اصلی محصول

### F.1 Appearance / Theme

| تنظیم | رفتار و گزینه‌ها |
|---|---|
| Theme Mode | Light / Dark / System / Custom |
| Font Family | Vazirmatn پیشنهادی، System و فونت‌های فارسی/لاتین دارای مجوز که داخل برنامه عرضه شوند |
| Font Scale | Small / Normal / Large / Extra Large / Custom؛ پیش‌نمایش زنده و هماهنگی با Android font scaling |
| Font Weight | عادی، متوسط، ضخیم در صورت پشتیبانی فونت |
| Typography | اندازه مستقل عنوان و توضیحات Task، متن و عنوان Note؛ فاصله خطوط یادداشت قابل تنظیم |
| App Background | انتخاب رنگ زمینه |
| Surface/Card Background | انتخاب رنگ کارت‌ها و سطوح |
| Text / Secondary Text | رنگ متن اصلی و ثانویه |
| Accent/Primary & Secondary | رنگ دکمه‌ها و عناصر انتخاب‌شده |
| Navigation/Top Bar | رنگ نوار بالا و پایین |
| Icon / Outline | رنگ آیکون و حاشیه |
| Card Shape | گردی و حاشیه کارت‌ها با محدوده کنترل‌شده |
| Quadrant Colors | رنگ مستقل Q1/Q2/Q3/Q4 با برچسب معنایی و نماد ثابت |
| Note Colors | پالت مستقل برای یادداشت‌ها؛ رنگ تک‌یادداشت در خود Note ذخیره شود |
| Density | Compact / Normal / Comfortable |
| Completed Style | Faded / Strike-through / Both / Hidden |
| Reset | بازگرداندن تنظیمات ظاهری به پیش‌فرض؛ بدون حذف داده شخصی |

### F.2 قواعد سیستم طراحی

- همه رنگ‌ها و typography از Design Tokens و Material 3 theme مصرف شوند؛ از hardcode در صفحه‌ها خودداری شود. تنظیمات از طریق DataStore و StateFlow در کل اپ اعمال شوند. مقادیر دقیق scale، spacing، radius و elevation پیش از توسعه Design System تثبیت شوند.
- پیش‌نمایش زنده و امکان اعمال/لغو یا بازنشانی. تنظیمات پس از خروج، process death و restart حفظ شوند. تغییر Theme نباید داده یا موقعیت ویرایش را از بین ببرد.
- پیشنهاد: پیش‌فرض System Theme، اندازه Normal، فونت Vazirmatn، رنگ اصلی #486B91، رنگ‌های معنایی Q1 #C94B4B / Q2 #D89038 / Q3 #C3A03D / Q4 #89929C. کدها رنگ پایه‌اند نه تضمین contrast در همه زمینه‌ها. رنگ متن مناسب Light/Dark برای هر تم انتخاب شود.
- از انتقال معنا فقط با رنگ جلوگیری شود؛ contrast متن و زمینه بررسی شود (پیشنهاد هدف 4.5:1 متن معمولی و 3:1 متن بزرگ و کنترل‌های ضروری). پیشنهاد رفتار: هشدار و جلوگیری از ذخیره ترکیب ناخوانا یا پیشنهاد اصلاح. touch targets و font scaling سیستم حفظ شوند. رنگ‌های سفارشی نباید accessibility را از بین ببرند.
- فونت‌ها در خود اپ بسته‌بندی شوند؛ دانلود فونت یا مجوز اینترنت به‌صورت پیش‌فرض اضافه نشود.

### F.3 سایر زیرمنوهای Settings

| زیرمنو | تنظیمات |
|---|---|
| Today & Focus | فعال/غیرفعال کردن گروه‌های نمایش، Strategic Slots روزانه، هشدار عدم پیشرفت، زمان‌بندی مرور هفتگی در صورت تأیید |
| Tasks & Lists | نمایش تکمیل‌شده، ترتیب پیش‌فرض، رفتار Undo، تعویق و انقضا طبق تصمیم‌ها |
| Notes | نمای پیش‌فرض Grid/List، ترتیب یادداشت‌ها، اندازه پیش‌نمایش و متن، پالت رنگ، رفتار آرشیو و سطل زباله |
| Calendar & Timeline | شمسی/میلادی، شروع هفته، حالت پیش‌فرض Day/Week/Month، تراکم نمایش، نمایش ساعت ۱۲/۲۴ ساعته |
| Notifications | کلید فعال‌بودن، صدا، یادآوری پیش‌فرض، مهلت، پیگیری واگذاری، وضعیت مجوز و راهنمای رفع مشکل |
| Language & Accessibility | فارسی RTL، قالب تاریخ، رعایت font scaling و کنتراست؛ زبان انگلیسی کامل نیازمند تصمیم محدوده |
| Backup & Data | Export/Import، اعتبارسنجی، نسخه فایل، رمزگذاری و merge/replace طبق تصمیم نهایی |
| About | نسخه اپ، مجوز فونت‌ها و وابستگی‌ها و توضیح حریم خصوصی |

## G. معماری فنی

Kotlin, Jetpack Compose, Material 3 سفارشی، ViewModel, Coroutines, Flow/StateFlow, Room/SQLite, DataStore, Repository, Domain Use Cases, AlarmManager, WorkManager و Git مطابق معماری سند اولیه. UI مستقیماً DAO را صدا نزند. Room منبع حقیقت داده محصول و DataStore منبع حقیقت تنظیمات است. یک ساختار package-by-feature در ماژول app برای شروع کافی است؛ اضافه‌کردن Gradle module صرفاً هنگام نیاز واقعی.

موارد افزوده: feature/notes, feature/lists, NoteRepository, ListRepository, NoteDao, ListDao, مدل‌های Domain، use caseهای Notes و Lists، NoteCard, NoteEditor, ChecklistItem, LabelChip, ListCard, ThemePreview, ColorPicker, FontSelector. طراحی Theme باید قبل از تکثیر صفحه‌ها انجام شود. Migration از ابتدا، بدون destructive fallback برای داده شخصی.

جست‌وجو آفلاین: title/note/project/list در Tasks و title/content/checklist/labels در Notes؛ جست‌وجوی فارسی بهتر است تفاوت ی/ي و ک/ك را نرمال کند، بدون تغییر محتوای اصلی. روش index/FTS بر اساس حجم داده انتخاب و تست شود.

یادآوری: مجوز اعلان و در صورت لزوم مجوز exact alarm بررسی شود؛ اگر مجوز نیست، ذخیره Task و Reminder انجام شود و وضعیت محدودیت نشان داده شود. بازسازی بعد از restart، تغییر زمان و ویرایش/حذف Reminder؛ رفتار force-stop و محدودیت سیستم عامل شفاف باشد. تضمین زمان دقیق در همه شرایط داده نشود.

## H. Backup, Data & Privacy

Backup نسخه‌بندی‌شده و آفلاین شامل Tasks، Lists، Notes، ChecklistItems، Labels، همه CrossRefها، Goals، Projects، Reminders، WeeklyFocus، TaskHistory و Settings (از جمله فونت و رنگ و تم) است. اعتبارسنجی کامل قبل از اعمال، عدم تغییر داده قبلی در فایل نامعتبر، عملیات اتمیک در حد امکان با staging/rollback برای Room و DataStore، بررسی روابط و reschedule اعلان بعد از restore موفق. Export/Import در background مناسب و از طریق فایل‌پیکر اندروید. انتخاب فایل به معنی ارسال خودکار داده نیست. سیاست Android Auto Backup و انتقال دستگاه صریحاً تنظیم شود تا داده شخصی بدون رضایت از دستگاه خارج نشود. رمزگذاری، Merge/Replace و حذف دائمی طبق K.

## I. Acceptance Criteria افزوده

| مورد | نتیجه قابل آزمون |
|---|---|
| Quick Note | یادداشت مستقل بدون Project/Task، بدون اینترنت، ذخیره خودکار و بازیابی بعد از بستن اپ |
| Checklist | تیک و ترتیب آیتم‌ها پایدار؛ آمار تسک تغییر نکند |
| Pin/Archive/Trash | هر وضعیت در نمای درست؛ بازیابی بدون از دست رفتن محتوا |
| Labels/Search | یک Note چند Label، جست‌وجوی عنوان و متن و آیتم‌ها، حذف Label بدون حذف Note |
| Create Task | ساخت صریح Task از Note، حفظ Note و ارتباط، عدم تکثیر ناخواسته |
| Lists | انتقال Task بین لیست‌ها بدون تغییر Status/Quadrant/Project؛ یک Task در DB و Today یک بار |
| Theme | تغییر فونت، سایز، رنگ، تم، تراکم و پیش‌نمایش در تمام صفحات؛ حفظ پس از restart |
| Accessibility | RTL، فونت بزرگ، برچسب معنایی اولویت، کنتراست، عدم قطع متن و دسترسی TalkBack |
| Backup | بازیابی کامل روابط و ظاهر، فایل خراب هیچ تغییر پایداری در داده فعلی ایجاد نکند |
| Offline | همه قابلیت‌های نسخه اول، شامل Notes/Lists، بدون اینترنت کار کنند |
| Strategic | Today deduplication و حفاظت از سهمیه راهبردی؛ داده ساختگی ایجاد نشود |

## J. Roadmap

1. تثبیت تصمیم‌های رفتاری و نقشه صفحات؛ wireframeهای RTL و Design System/Theme.
2. Technical Foundation: پروژه Kotlin/Compose/Room/DataStore، Navigation، Git، تست و migration.
3. Tasks & Lists: Quick Capture، Inbox، CRUD، Lifecycle، Matrix، History، واگذاری و مدل زمان.
4. Notes: Editor، Checklist، Label، Pin، Archive/Trash، جست‌وجو و ارتباط‌ها.
5. Today & Timeline: selection engine، dedup، تقویم، اعلان و permission/recovery.
6. Goals, Projects & Weekly Focus: مرور هفتگی، اقدام بعدی و Strategic Protection.
7. Insights و تکمیل Settings/Customization و Backup/Restore.
8. تست یکپارچه، آفلاین، RTL، accessibility، process death، migration و APK.

ترتیب در V2 جایگزین roadmap قدیم است؛ جزئیات فنی و معیارهای پذیرش فازهای قدیم همچنان معتبرند. اگر Theme، backup schema و روابط Notes/Lists پیش‌نیاز فاز بعد هستند، ساختارشان در Foundation آماده شود.

## K. تصمیم‌های اجرایی باز و پیشنهاد پیش‌فرض

چارچوب و امکانات بالا مبنای محصول‌اند؛ مقادیر جدول زیر پیشنهاد مهندسی برای تسریع مرحله بعد است، نه تأیید صریح تک‌تک تصمیم‌ها. شماره‌ها به فهرست ۴۶ تصمیم بخش ۱۲۲ پیوست ارجاع دارند. تصمیم‌های معماری اطلاعات (۱۰، ۱۱ و ۱۲) و وجود تنظیمات ظاهری در چارچوب V2 تعیین شده‌اند؛ پارامترهای جزئی همچنان باید هنگام فاز مربوطه تأیید شوند.

| شماره | موضوع | پیشنهاد یا تصمیم چارچوب |
|---|---|---|
| 1–4 | نام، Package ID، min/target SDK | Focus Task موقت؛ شناسه و SDK هنگام شروع پروژه بر اساس پوشش دستگاه و الزامات انتشار تعیین شود |
| 5–9 | فونت، رنگ، spacing، radius، elevation | Vazirmatn، پالت F، spacing بر پایه 4dp، radius پایه 12dp، elevation کم؛ تأیید در طراحی |
| 10–12 | Navigation، Weekly Review، History | مطابق بخش C |
| 13–14 | Undo | پیشنهاد ۵ ثانیه و بازگشت به وضعیت قبلی با تاریخچه معتبر |
| 15–16 | Postpone | پیشنهاد زمان جدید اجباری؛ بازگشت به Planned در زمان مقرر با reconcile هنگام بازشدن اپ |
| 17–18 | Discard / Expiration | پیشنهاد تأیید Discard؛ Expiration با درخواست تعیین تکلیف، قاعده عدم اشغال کارهای فعال تا تصمیم کاربر مشخص شود |
| 19–21 | Strategic Slots، Stagnation، Activity | پیشنهاد ۱ جایگاه، ۱۴ روز؛ فعالیت واقعی مثل تکمیل کار مرتبط یا ثبت تحقق تعهد، نه صرف ویرایش عنوان |
| 22–24 | Status enums | پیشنهاد Goal/Project: ACTIVE, PAUSED, COMPLETED, ARCHIVED؛ WeeklyFocus: ACTIVE, COMPLETED, CANCELLED؛ تأیید انتقال‌ها |
| 25–26 | Progress و Next Action | پیشنهاد پیشرفت به صورت شمارش تکمیل و بدون ادعای درصد واقعی نتیجه؛ Next Action یک Task واقعی |
| 27–28 | Search / Sort | جست‌وجوی گسترده در G؛ پیشنهاد مرتب‌سازی برحسب موعد، زمان برنامه، اولویت، تاریخ ایجاد، عنوان و دستی |
| 29–30 | افزودن تسک و فرم | پیشنهاد Bottom Sheet ثبت سریع و صفحه فرم کامل، فیلدهای پیشرفته جمع‌شده |
| 31–33 | تراکم تقویم، تبلت، landscape | نمایش قابل تنظیم؛ موبایل اولویت؛ تبلت 2×2 اختیاری و landscape قابل استفاده |
| 34–35 | Insights | پیشنهاد نمودار ساده و نمایش تعداد؛ نسبت فقط با مخرج معتبر؛ حداقل نمونه و تعریف مخرج قبل از کدنویسی |
| 36 | کنتراست | پیشنهاد هشدار و جلوگیری از ذخیره رنگ ناخوانا |
| 37–39 | Reminder پیش‌فرض، صدا، خاموش‌کردن اعلان | پیشنهاد بدون یادآوری خودکار، صدای سیستم؛ خاموش‌کردن global لغو schedule و حفظ داده، روشن‌کردن بازیابی موارد آینده |
| 40 | قواعد زمانی | پیشنهاد deadlineAt نباید پس از expiresAt باشد؛ Planned پس از Deadline با هشدار و پیش از Expiry؛ قواعد تاریخ بدون ساعت جدا |
| 41–43 | Backup | نام focus-task-YYYYMMDD-HHmm.json؛ پیشنهاد رمزگذاری اختیاری با فرمت نسخه‌بندی‌شده؛ Restore ابتدا Replace با هشدار/backup قبلی؛ Merge نیازمند سیاست تضاد |
| 44–45 | حذف دائمی و روابط | پیشنهاد حذف دائمی با تأیید؛ حذف Goal/Project/List به‌طور پیش‌فرض unlink کند، نه حذف Task/Note؛ تاریخچه و روابط سالم بمانند |
| 46 | Reminder UI | پشتیبانی داده از چند Reminder؛ پیشنهاد UI چند یادآوری ساده در V1 |

تصمیم‌های تکمیلی V2: تعریف خودکار/دستی Urgency (پیشنهاد دستی و نمایش Deadline مستقل)، ثبت زمان واقعی در WeeklyFocus (تا تأیید tracking، targetMinutes تنها تعهد است)، cardinality دقیق لینک‌های Note، مدت نگهداری Trash، حوزه manualOrder و ترتیب tie-break، تقویم شمسی و timezone، امنیت DB و Backup، حداقل داده Insights و فرمول هر metric، سطح پشتیبانی زبان انگلیسی، ظرفیت هدف عملکرد، و حالت Theme سفارشی هنگام تغییر System Theme. همه این موارد پیش از پیاده‌سازی بخش وابسته باید حل شوند.

## L. قانون توقف و تعریف Done

هر فاز باید محدوده مشخص، UI و business rules، معیار پذیرش، تست و migration لازم داشته باشد. ابهام blocking در همان فاز از مالک محصول پرسیده شود؛ از ساخت ویژگی‌های خارج از محدوده خودداری شود. تکمیل کارهای فوری نباید کارهای راهبردی را از توجه حذف کند؛ یادداشت‌ها نیز باید بدون ایجاد تعهد یا تغییر آمار تسک قابل نگهداری باشند. تنظیمات ظاهری باید هم آفلاین و هم پایدار و خوانا باشند.

---

# پیوست — متن سند اولیه (V1)

متن زیر از فایل Word اولیه استخراج شده است. شماره بخش‌ها، متن پاراگراف‌ها، فهرست‌ها، کدها و جدول حفظ شده‌اند؛ ظاهر و صفحه‌بندی Word به Markdown تبدیل شده است. در صورت تعارض، بخش A تا L بالاتر ملاک است.


## Focus Task — Product & Technical Handoff for Claude Code

> Document purpose: این سند مشخصات کامل محصول و معماری پیشنهادی برای پیاده‌سازی یک اپلیکیشن شخصی مدیریت تسک، آفلاین و Android-first است.

> قانون مهم برای پیاده‌سازی: هیچ قابلیت محصولی خارج از این سند اضافه نشود. هرجا [NEEDS DECISION] وجود دارد، Claude Code نباید حدس بزند و باید قبل از پیاده‌سازی آن بخش تصمیم کاربر را دریافت کند.

## 0. Scope و اصول قطعی پروژه

### پلتفرم

نسخه اول:
- Native Android
- کاملاً Offline / Local-first
- بدون Backend
- بدون Cloud Database
- بدون Login
- بدون Account
- بدون نیاز به اینترنت
- اطلاعات هر کاربر فقط روی دستگاه خودش ذخیره می‌شود
- GitHub فقط برای Source Code است و هیچ داده شخصی کاربر در GitHub ذخیره نمی‌شود

### توسعه آینده

در نسخه‌های بعدی ممکن است اتصال اختیاری به موارد زیر اضافه شود:
- Google Tasks
- Google Drive Backup
- Cloud Sync

این موارد خارج از Scope نسخه اول هستند.

معماری باید طوری باشد که اضافه‌کردن Sync در آینده نیازمند بازنویسی کل UI و Business Logic نباشد.

### نام اپ

[NEEDS DECISION: نام نهایی اپ]

در این سند صرفاً از نام موقت Focus Task استفاده می‌شود.

## 1. Product Overview

### 1.1 مسئله‌ای که اپ حل می‌کند

کاربر ممکن است همزمان انواع مختلفی از تعهدات داشته باشد:
- کارهای مقاله
- کارهای کتاب
- مدیریت کانال یا محتوای روزانه
- کارهایی که همین امروز به ذهنش رسیده‌اند
- کارهایی که این هفته Deadline دارند
- کارهای ماهانه
- کارهایی که فوری نیستند ولی برای شش ماه یا یک سال آینده و موفقیت حرفه‌ای بسیار مهم‌اند

مشکل To-Do List معمولی این است که همه این موارد را تقریباً در یک سطح نمایش می‌دهد.

هدف این محصول پاسخ به این سؤال است:

> الان باید روی چه کاری تمرکز کنم، بدون اینکه کارهای کوچک و فوری باعث شوند کارهای مهم و بلندمدت از برنامه زندگی من حذف شوند؟

## 2. Core Product Philosophy

اپ سه سیستم را با هم ترکیب می‌کند:

### 2.1 Task Management

برای مدیریت عملی کارها:
- ثبت سریع
- برنامه‌ریزی
- Deadline
- Reminder
- وضعیت انجام
- واگذاری
- تعویق
- تاریخچه

### 2.2 Eisenhower Matrix

برای تشخیص اولویت:
- Important
- Not Important
- Urgent
- Not Urgent

### 2.3 Strategic Focus

برای جلوگیری از قربانی‌شدن اهداف بلندمدت به خاطر کارهای روزمره:
- Impact
- Planning Horizon
- Goals
- Projects
- Weekly Focus
- Strategic Task visibility in Today

## 3. مفاهیم اصلی اولویت

این مفاهیم باید کاملاً از هم جدا باشند.

### Importance

آیا این کار واقعاً مهم است؟

```text
IMPORTANT
NOT_IMPORTANT
UNSET
```

### Urgency

آیا فشار زمانی فوری دارد؟

```text
URGENT
NOT_URGENT
UNSET
```

### Impact

اثر واقعی کار بر نتیجه‌های مهم فرد.

```text
NORMAL
HIGH
STRATEGIC
```

#### Strategic

کاری که ممکن است Deadline نزدیکی نداشته باشد ولی انجام یا عدم انجام آن روی یک هدف مهم بلندمدت، حرفه‌ای یا شخصی تأثیر زیادی دارد.

### Horizon

افق زمانی کار.

```text
TODAY
WEEK
MONTH
QUARTER
YEAR
LONG_TERM
```

Horizon با Deadline متفاوت است.

مثال:

```text
Goal:
تألیف کتاب تخصصی

Impact:
STRATEGIC

Horizon:
YEAR

Deadline:
اسفند
```

## 4. Eisenhower Matrix

Quadrant مستقیماً توسط کاربر انتخاب نمی‌شود.

کاربر فقط Importance و Urgency را تعیین می‌کند.

اپ Quadrant را محاسبه می‌کند.

| Importance | Urgency | Quadrant |
| --- | --- | --- |
| Important | Urgent | Q1 |
| Important | Not Urgent | Q2 |
| Not Important | Urgent | Q3 |
| Not Important | Not Urgent | Q4 |


نمای فارسی:

```text
Q1 🔴
مهم و فوری
انجام بده

Q2 🟠
مهم و غیرفوری
برنامه‌ریزی کن

Q3 🟡
غیرمهم و فوری
تعیین تکلیف / واگذار کن

Q4 ⚪
غیرمهم و غیرفوری
بعداً / کنار بگذار
```

اگر Importance یا Urgency برابر UNSET باشد، Task هنوز Quadrant ندارد.

## 5. Task Status

Status از Matrix مستقل است.

Statusهای ذخیره‌شده:

```text
INBOX
PLANNED
IN_PROGRESS
DELEGATED
COMPLETED
POSTPONED
DISCARDED
EXPIRED
```

### INBOX

Task به‌صورت سریع ثبت شده ولی هنوز دسته‌بندی نشده.

### PLANNED

Task تنظیم و برای انجام ثبت شده است.

### IN_PROGRESS

کار شروع شده است.

### DELEGATED

کار به شخص دیگری سپرده شده ولی همچنان ممکن است نیازمند پیگیری باشد.

### COMPLETED

کار انجام شده است.

### POSTPONED

کار عمداً به زمان دیگری منتقل شده است.

### DISCARDED

تصمیم گرفته شده که دیگر انجام نشود.

### EXPIRED

زمان اعتبار کار گذشته و دیگر انجام آن موضوعیت ندارد.

## 6. Overdue

OVERDUE یک Status ذخیره‌شده نیست.

به‌صورت Real-time محاسبه می‌شود:

```text
deadlineAt < currentTime
AND
Task is still active
```

بنابراین یک Task می‌تواند همزمان:

```text
Status = DELEGATED
Quadrant = Q1
Impact = STRATEGIC
Overdue = true
```

باشد.

## 7. مدل زمانی Task

چهار مفهوم زمانی جدا داریم.

### Planned At

چه زمانی قرار است روی این Task کار کنم؟

مثال:

```text
چهارشنبه 09:00
```

### Deadline

حداکثر تا چه زمانی بهتر است کار انجام شده باشد؟

بعد از Deadline، Task می‌تواند همچنان انجام شود ولی Overdue می‌شود.

### Expires At

بعد از این زمان دیگر Task موضوعیت ندارد.

مثال:

```text
ثبت‌نام رویداد تا 30 مرداد
```

### Reminder

چه زمانی گوشی باید به کاربر یادآوری کند؟

Reminder با Deadline یکی نیست.

مثال:

```text
Reminder:
10:00

Deadline:
18:00
```

## 8. Estimated Duration

Task می‌تواند زمان تقریبی موردنیاز داشته باشد.

گزینه‌های مطرح‌شده:

```text
15 دقیقه
30 دقیقه
45 دقیقه
1 ساعت
2 ساعت
Custom
```

در Database به دقیقه ذخیره شود:

```text
estimatedMinutes
```

## 9. ساخت Task

دکمه + Task باید از بخش‌های اصلی اپ به‌راحتی قابل دسترسی باشد.

مرحله اول:

```text
تسک جدید

چه کاری باید انجام شود؟

[ عنوان Task ]

[ ثبت سریع ]

[ تکمیل اطلاعات تسک ]
```

## 10. Quick Capture — ثبت سریع

اگر کاربر ثبت سریع را انتخاب کند:

```text
Title
↓
Save
↓
INBOX
```

هیچ اطلاعات دیگری اجباری نیست.

موارد زیر می‌توانند unset باشند:
- Importance
- Urgency
- Deadline
- Project
- Impact
- Horizon

هدف Inbox تخلیه سریع ذهن است.

## 11. Complete Task Details

اگر کاربر تکمیل اطلاعات تسک را انتخاب کند، وارد فرم کامل می‌شود.

فرم در چند بخش تقسیم شود.

### Priority

```text
Importance
[ مهم ] [ غیرمهم ]

Urgency
[ فوری ] [ غیرفوری ]

Result:
🔴 مهم و فوری
```

### Time

```text
Planned
Deadline
Reminder
Expires
```

### Focus

```text
Impact
Horizon
Goal / Project
Estimated Duration
```

### Details

```text
Note
Pin
```

در پایان:

```text
[ ذخیره Task ]
```

Status اولیه:

```text
PLANNED
```

## 12. Pin

Task می‌تواند Pin شود.

Pin:
- Quadrant را تغییر نمی‌دهد
- Urgency را تغییر نمی‌دهد
- Importance را تغییر نمی‌دهد
- صرفاً روی Visibility و Ordering تأثیر دارد

## 13. Delegation

کاربر می‌تواند Task را به فرد دیگری واگذار کند.

فرم:

```text
واگذار شده به:
[ نام فرد ]

زمان واگذاری:
Auto

زمان پیگیری:
[ Date ]
[ Time ]

Note:
[ ... ]

[ ثبت واگذاری ]
```

داده‌ها:

```text
delegatedTo
delegatedAt
followUpAt
```

Status:

```text
DELEGATED
```

واگذاری مساوی Completion نیست.

## 14. Delegated Follow-up

Task واگذار‌شده می‌تواند نیازمند پیگیری باشد.

مثال:

```text
👤 دریافت فایل از علی

واگذار شده:
شنبه

پیگیری:
سه‌شنبه 16:00
```

در زمان Follow-up:
- Task می‌تواند در Today ظاهر شود
- در صورت فعال بودن Notification، Reminder محلی نمایش داده شود

## 15. Completion

با تیک‌زدن Task:

```text
status = COMPLETED
completedAt = now
```

Task:
- از Active List خارج شود
- به History / Completed منتقل شود
- طبق Settings نمایش داده شود

ظاهر Completed قابل تنظیم است:

```text
فقط کمرنگ
فقط خط‌خورده
کمرنگ + خط‌خورده
مخفی
```

بعد از Completion باید Undo موقت وجود داشته باشد.

[NEEDS DECISION: مدت نمایش Undo]

[NEEDS DECISION: Undo Task را به Status قبلی برگرداند یا PLANNED؟]

## 16. Postpone

Task می‌تواند به زمان دیگری منتقل شود.

Status:

```text
POSTPONED
```

History باید ثبت کند:
- زمان قبلی
- زمان جدید
- زمان تعویق

[NEEDS DECISION: آیا Postpone الزاماً باید تاریخ جدید داشته باشد؟]

[NEEDS DECISION: Task چه زمانی دوباره از POSTPONED به PLANNED برگردد؟]

## 17. Discard

اگر تصمیم گرفته شود Task انجام نشود:

```text
status = DISCARDED
```

Task از Active View خارج می‌شود ولی History حفظ می‌شود.

[NEEDS DECISION: آیا قبل از Discard تأیید گرفته شود؟]

## 18. Expiration

Deadline و Expiration متفاوت‌اند.

```text
Deadline Passed
→ Overdue

Expiration Passed
→ EXPIRED
```

رفتار دقیق:

```text
Auto Expire
یا
Ask User
```

[NEEDS DECISION: رفتار نهایی Expiration]

## 19. Goal

Goal یک هدف سطح‌بالاست، نه Task.

مثال:

```text
🎯 تقویت جایگاه حرفه‌ای
```

فیلدها:

```text
title
description
impact
horizon
targetDate
status
```

Goal می‌تواند چند Project داشته باشد.

## 20. Project

Project مجموعه مشخصی از کارها برای رسیدن به Goal است.

مثال:

```text
Goal:
تقویت جایگاه حرفه‌ای

↓

Project:
تألیف کتاب روش تحقیق

↓

Tasks:
بازنویسی فصل دوم
اصلاح مقدمه
بررسی منابع
```

Project می‌تواند بدون Goal هم وجود داشته باشد.

Task نیز می‌تواند بدون Project باشد.

## 21. Goal → Project → Task

ساختار:

```text
GOAL
│
├── PROJECT
│   │
│   ├── TASK
│   ├── TASK
│   └── TASK
│
└── PROJECT
```

این ساختار اختیاری است.

Task معمولی مثل:

```text
خرید کابل
```

نباید نیازمند Goal یا Project باشد.

## 22. Strategic Focus

مشکل اصلی که این قابلیت حل می‌کند:

کارهای مهم بلندمدت نباید به دلیل نداشتن Deadline فوری از دید کاربر خارج شوند.

مثال:

```text
📘 تألیف کتاب

Importance:
Important

Urgency:
Not Urgent

Impact:
Strategic

Horizon:
Year
```

این Task/Project باید بتواند حتی در حضور کارهای روزمره بخشی از Focus کاربر باقی بماند.

## 23. Weekly Review

یک فرآیند مرور هفتگی وجود دارد.

نمایش:

```text
Deadlineهای این هفته
Overdueها
Strategic Goals / Projects
Delegated Follow-ups
```

سپس:

```text
این هفته روی چه چیزهایی
می‌خواهی پیشرفت کنی؟
```

مثال:

```text
☑ کتاب
☑ مقاله
☐ سایت
```

برای هر مورد:

```text
Commitment:
تکمیل بخش دوم فصل دوم

Target:
120 دقیقه
```

نتیجه در WeeklyFocus ذخیره می‌شود.

[NEEDS DECISION: Weekly Review از کدام قسمت Navigation باز شود؟]

## 24. Strategic Slots Per Day

Setting:

```text
Strategic Slots Per Day

0
1
2
3
```

هدف:

اگر Weekly Strategic Focus فعال وجود دارد، Today اجازه ندهد همه فضای توجه فرد توسط Taskهای فوری کوچک اشغال شود.

مثلاً اگر مقدار 1 باشد:

> Today حداقل یک کار Strategic قابل انجام نمایش دهد.

اگر Task مناسب وجود نداشته باشد، سیستم Task جعلی تولید نمی‌کند.

[NEEDS DECISION: مقدار Default]

## 25. Next Action

برای Projectهای بزرگ بهتر است کاربر با یک Task قابل انجام مواجه شود نه عنوان مبهم پروژه.

مثال:

```text
Project:
نوشتن کتاب

به‌جای:
«روی کتاب کار کن»

Task:
بازنویسی صفحات 35 تا 42

Estimated:
45 min
```

مفهوم Next Action قطعی است ولی مدل ذخیره‌سازی آن نهایی نشده.

[NEEDS DECISION: Next Action فیلد جدا باشد یا همان Task انتخاب‌شده بعدی Project؟]

## 26. Main Navigation

صفحات اصلی محصول:

```text
Today
Inbox
Tasks
Matrix
Timeline
Goals
Insights
Settings
```

صفحات جانبی:

```text
Task Detail
Task Edit
New Task
Delegation
Project Detail
Goal Detail
Weekly Review
History / Completed
Backup / Restore
```

هشت گزینه برای Bottom Navigation موبایل زیاد است.

[NEEDS DECISION: کدام 4 یا 5 صفحه در Bottom Navigation باشند و بقیه از چه مسیری باز شوند؟]

## 27. Today Screen

مهم‌ترین صفحه اپ.

هدف:

> الان روی چه چیزهایی باید تمرکز کنم؟

Today فقط Tasks دارای تاریخ امروز نیست.

Logic اولیه:

```text
1. Overdue
2. Deadline Today
3. Important + Urgent
4. Scheduled Today
5. Strategic Weekly Focus
6. Delegated Follow-up
7. Pinned
8. Optional Tasks
```

Task تکراری نباید در چند Section نمایش داده شود.

## 28. Today UI

ساختار پیشنهادی:

```text
امروز
سه‌شنبه 27 مرداد

────────────────────

🔥 باید امروز رسیدگی شود

🔴 تحویل گزارش
Deadline 11:00

🔴 پرداخت قبض
Overdue

────────────────────

🎯 پیشرفت راهبردی

📘 کتاب روش تحقیق

هدف هفته:
تکمیل بخش دوم

Task بعدی:
اصلاح صفحات 35 تا 42

Estimated:
45 min

────────────────────

👤 نیازمند پیگیری

دریافت فایل از علی
Follow-up 16:00

────────────────────

🟡 اگر وقت ماند

بررسی آمار کانال
مرتب‌کردن فایل‌ها
```

## 29. Today Settings

کاربر انتخاب می‌کند کدام گروه‌ها دیده شوند.

```text
☑ Q1
☑ Q2
☐ Q3
☐ Q4

☑ Overdue
☑ Due Today
☑ Pinned
☑ Delegated Follow-up
☑ Strategic Focus
```

## 30. Inbox Screen

```text
Inbox       7

مواردی که هنوز تنظیم نشده‌اند

────────────────

☐ تماس با بیمه
[ تنظیم Task ]

☐ خرید کابل
[ تنظیم Task ]

☐ بررسی قرارداد
[ تنظیم Task ]

────────────────

+ ثبت سریع
```

Inbox باید ساده و بدون فشار برای تصمیم‌گیری باشد.

## 31. Tasks Screen

نمای کامل Taskها.

```text
همه Taskها

[ Search ]

Filters:

Active
Delegated
Overdue
Project
Matrix
Deadline

Sort:
Nearest Deadline ▼

────────────────

Task Cards
```

Search Scope:

[NEEDS DECISION: فقط Title یا Title + Note + Project؟]

Sort Options کامل:

[NEEDS DECISION]

## 32. Task Detail Screen

```text
← جزئیات

☐ تماس با حسابدار

🔴 مهم و فوری

Status:
PLANNED ▼

Planned:
Today 14:00

Deadline:
Today 18:00

Reminder:
Today 13:30

Impact:
HIGH

Project:
...

Note:
...

────────────────

Actions

▶ در حال انجام

👤 واگذار شد

↪ به تعویق افتاد

✓ انجام شد

🗑 کنار گذاشته شد
```

## 33. Matrix Screen

### Android Phone

چهار Section عمودی Collapse/Expand:

```text
🔴 مهم و فوری        4 ▼
انجام بده

Task
Task

────────────────

🟠 مهم و غیرفوری     6 ▼
برنامه‌ریزی کن

Task
Task

────────────────

🟡 غیرمهم و فوری     2 ▼
تعیین تکلیف / واگذار

────────────────

⚪ غیرمهم و غیرفوری   3 ▼
بعداً / کنار بگذار
```

### Tablet

نمای 2×2 یا همان Layout عمودی:

[NEEDS DECISION]

## 34. Timeline

سه View:

```text
[ Day ] [ Week ] [ Month ]
```

### Day

Taskهای برنامه‌ریزی‌شده یک روز.

### Week

نمونه:

```text
24 تا 30 مرداد

شنبه
🔴 تحویل گزارش   10:00
🟠 خرید کتاب

یکشنبه
🟡 تماس دفتر     14:00

دوشنبه
بدون Task

سه‌شنبه
5 Task
```

### Month

نمای کلی ماه برای مشاهده حجم Taskها و تعهدات.

Planned At و Deadline باید از هم قابل تشخیص باشند.

مثال:

```text
Task:
اصلاح مقاله

Scheduled:
سه‌شنبه

Deadline:
جمعه
```

Task اصلی سه‌شنبه نمایش داده شود و Deadline جمعه به‌عنوان metadata قابل مشاهده باشد.

## 35. Goals Screen

Goal Card:

```text
🎯 انتشار کتاب تخصصی

Impact:
STRATEGIC

Horizon:
YEAR

Target:
اسفند
```

Goal Detail:
- مشخصات Goal
- Projects مربوطه
- Activity
- Strategic status
- Weekly Focus connection

Progress Percentage:

[NEEDS DECISION: الگوریتم Progress]

## 36. Project Screen

نمایش:
- Project title
- Parent Goal
- Target date
- Tasks
- Strategic relevance
- Last activity

مثال:

```text
📘 کتاب روش تحقیق

Goal:
جایگاه حرفه‌ای

Target:
اسفند

Last activity:
3 days ago
```

## 37. Stagnation Warning

اگر Goal یا Project راهبردی برای مدت مشخصی هیچ پیشرفتی نداشته باشد:

```text
⚠ 18 روز بدون پیشرفت

📘 کتاب روش تحقیق

[ برای این هفته برنامه‌ریزی کن ]
```

Setting:

```text
7 روز
14 روز
30 روز
Off
```

[NEEDS DECISION: Default threshold]

[NEEDS DECISION: دقیقاً چه رویدادی Activity محسوب شود؟]

## 38. Insights

هدف Insights بازخورد واقعی است، نه Gamification.

یک Success Score واحد تولید نشود.

### Execution Metrics

```text
Completion Rate
On-Time Rate
Postponement Rate
Discard Rate
Expiration Rate
```

### Strategic Metrics

```text
Strategic Commitments
Strategic Commitments Completed
Strategic Follow-through
Stagnant Projects
Q2 → Q1 transitions
```

نمونه:

```text
عملکرد این هفته

اجرایی
78٪ Taskها انجام شد

زمان‌بندی
61٪ به‌موقع

تعویق
14٪

راهبردی
1 از 3 تعهد انجام شد
```

نمونه Feedback:

```text
4 Task که در ابتدا
«مهم و غیرفوری» بودند
به «مهم و فوری» تبدیل شدند.
```

Time Filter:

```text
Week
Month
Year
```

Chart Types:

[NEEDS DECISION]

## 39. History / Completed

تاریخچه بر اساس زمان:

```text
Today

✓ تحویل گزارش
Completed 11:40

🗑 خرید وسیله
Discarded

↪ مطالعه مقاله
Moved to Thursday

────────────────

Yesterday

...
```

محل دقیق History در Navigation:

[NEEDS DECISION]

## 40. Settings Structure

```text
Settings
│
├── Appearance
├── Today / Focus
├── Timeline
├── Notifications
├── Task Behavior
└── Backup & Data
```

## 41. Appearance Settings

### Theme

```text
Light
Dark
System
Custom
```

### Font

انتخاب Font.

Default Font:

[NEEDS DECISION]

### Font Size

```text
Small
Normal
Large
Very Large
```

### Colors

قابل تغییر:

```text
Text Color
Background
Card Background
Accent Color

Q1 Color
Q2 Color
Q3 Color
Q4 Color
```

رنگ معنایی اولیه:

```text
Q1 → Red family
Q2 → Orange family
Q3 → Yellow family
Q4 → Neutral / Gray family
```

Hexهای دقیق:

[NEEDS DECISION]

### Task Density

```text
Compact
Normal
Comfortable
```

### Completed Style

```text
Faded
Strike-through
Faded + Strike-through
Hidden
```

## 42. Design System

### Design Principles

رابط کاربری باید:
- آرام باشد
- ساده باشد
- از شلوغی ذهنی کم کند
- برای تصمیم‌گیری سریع مناسب باشد
- رنگ را برای معنا استفاده کند ولی وابسته صرف به رنگ نباشد
- Gamified نباشد

## 43. Typography

RTL و فارسی First-class هستند.

Typography Scale دقیق:

[NEEDS DECISION]

Font Family:

[NEEDS DECISION]

تمام UI باید با Android Font Scaling سازگار باشد.

## 44. Spacing

یک Scale ثابت برای spacing استفاده شود.

مثلاً تمام Paddingها و Gapها باید از Design Tokens گرفته شوند.

Scale دقیق:

[NEEDS DECISION]

از Margin/Paddingهای تصادفی در Componentها جلوگیری شود.

## 45. Cards

TaskCard مهم‌ترین Component اپ است.

Variantها:

```text
Normal Task
Q1
Q2
Q3
Q4
Strategic
Delegated
Overdue
Completed
```

Quadrant Color نباید تنها ابزار انتقال معنا باشد.

Card باید در صورت لزوم شامل:
- Checkbox
- Title
- Quadrant indicator
- Time
- Deadline
- Strategic indicator
- Delegation indicator
- Pin

باشد.

Corner Radius:

[NEEDS DECISION]

Elevation:

[NEEDS DECISION]

Border Style:

[NEEDS DECISION]

## 46. Buttons

انواع موردنیاز:

```text
Primary Button
Secondary Button
Destructive Button
Inline Action
Task Checkbox
```

نمونه:

```text
Save
Complete Task Details
Discard
Delegate
Postpone
Complete
```

Style دقیق:

[NEEDS DECISION]

## 47. Form Components

Componentهای لازم:

```text
TextField
Multiline Note
Importance Selector
Urgency Selector
Impact Selector
Horizon Selector
Date Picker
Time Picker
Reminder Picker
Goal Selector
Project Selector
Estimated Duration Selector
Pin Toggle
```

استفاده دقیق از:
- Chips
- Radio Button
- Segmented Control

[NEEDS DECISION]

## 48. Reusable Components

حداقل:

```text
TaskCard
TaskCheckbox

QuadrantBadge
StatusBadge
ImpactBadge

OverdueIndicator
DeadlineLabel
PlannedTimeLabel

StrategicFocusCard
DelegatedFollowUpCard

GoalCard
ProjectCard

MetricCard

SearchField
FilterBar

TimelineModeSelector

SettingsSection

EmptyState
ErrorState
```

## 49. Data Model

Database:

```text
Room / SQLite
```

## 50. TaskEntity

```text
id

projectId nullable

title
note nullable

importance
urgency

impact
horizon nullable

status

plannedAt nullable
deadlineAt nullable
expiresAt nullable

estimatedMinutes nullable

isPinned

delegatedTo nullable
delegatedAt nullable
followUpAt nullable

createdAt
updatedAt
completedAt nullable

deletedAt nullable
```

Quadrant ذخیره نشود.

Overdue ذخیره نشود.

هر دو Derived هستند.

## 51. GoalEntity

```text
id

title
description

impact
horizon

targetDate nullable

status

createdAt
updatedAt
```

Goal Status Enum:

[NEEDS DECISION]

حداقل مفهوم Active / Inactive لازم است.

## 52. ProjectEntity

```text
id

goalId nullable

title
description

status

targetDate nullable

createdAt
updatedAt
```

Project Status:

[NEEDS DECISION]

## 53. ReminderEntity

```text
id

taskId

remindAt

type
status

createdAt
sentAt nullable
```

Types:

```text
CUSTOM
BEFORE_DEADLINE
FOLLOW_UP
OVERDUE
```

Statuses:

```text
PENDING
SENT
DISMISSED
```

Data Model می‌تواند Multiple Reminders را پشتیبانی کند.

UI نسخه اول:

[NEEDS DECISION: یک Reminder یا Multiple Reminder]

## 54. WeeklyFocusEntity

```text
id

weekStart

goalId nullable
projectId nullable
taskId nullable

commitmentText

targetMinutes nullable

status

createdAt
completedAt nullable
```

Status:

[NEEDS DECISION]

## 55. TaskHistoryEntity

```text
id
taskId

eventType

oldValue nullable
newValue nullable

createdAt
```

Event Types:

```text
CREATED

STATUS_CHANGED

DEADLINE_CHANGED

PLANNED_TIME_CHANGED

POSTPONED

DELEGATED

COMPLETED

DISCARDED

EXPIRED

QUADRANT_CHANGED
```

Storage format برای oldValue/newValue:

[NEEDS DECISION]

## 56. Settings Storage

Settings در Room ذخیره نشوند مگر دلیل فنی مشخصی ایجاد شود.

استفاده شود:

```text
DataStore
```

برای:
- Theme
- Font
- Colors
- Today settings
- Timeline settings
- Notifications
- Task behavior
- Strategic slots
- Stagnation threshold

## 57. Database Relationships

```text
Goal 1 → N Projects

Project 1 → N Tasks

Task 1 → N Reminders

Task 1 → N TaskHistory
```

WeeklyFocus می‌تواند به یکی از موارد زیر مرتبط باشد:

```text
Goal
Project
Task
```

Delete Cascade rules:

[NEEDS DECISION]

Claude نباید فرض کند حذف Goal باعث حذف Projects و Tasks می‌شود.

## 58. Business Rule — Quadrant

```text
if importance == UNSET
or urgency == UNSET:

    quadrant = NONE

important + urgent
→ Q1

important + not urgent
→ Q2

not important + urgent
→ Q3

not important + not urgent
→ Q4
```

## 59. Business Rule — Today Engine

Today از Query ساده Date ساخته نشود.

منطق:

```text
Overdue
↓
Due Today
↓
Q1
↓
Scheduled Today
↓
Strategic Weekly Focus
↓
Delegated Follow-up
↓
Pinned
↓
Optional
```

اگر یک Task چند شرط دارد:

فقط یک بار نمایش داده شود.

## 60. Strategic Protection Rule

```text
IF

Strategic Slots > 0

AND

Active Weekly Strategic Focus exists

AND

eligible strategic Task exists

THEN

Today must include strategic work
up to configured minimum.
```

این یکی از Core Rules اپ است.

## 61. Analytics Rules

Insights باید فقط از داده واقعی Local محاسبه شود.

هیچ Feedback ساختگی یا روان‌شناختی تولید نشود.

هیچ Success Score واحد ساخته نشود.

Metric Formulaها باید در Code مستند و Test شوند.

## 62. API Requirements

### Remote API

نسخه اول:

```text
NONE
```

هیچ Network API لازم نیست.

## 63. Internal Repository Interfaces

UI مستقیماً با DAO کار نکند.

Interfaces پیشنهادی:

```text
TaskRepository

GoalRepository

ProjectRepository

ReminderRepository

WeeklyFocusRepository

HistoryRepository

SettingsRepository

BackupRepository
```

نسخه اول همه Local هستند.

در آینده Remote implementation قابل اضافه‌شدن باشد.

## 64. State Management

Architecture:

```text
Compose UI

↓

ViewModel

↓

Repository

↓

Local Data Source

↓

Room / DataStore
```

## 65. Reactive State

استفاده پیشنهادی:

```text
Kotlin Coroutines
Flow
StateFlow
Room Flow Queries
```

Compose مستقیماً DB Query اجرا نکند.

## 66. Source of Truth

نسخه اول:

```text
Room
=
Source of Truth برای App Data
```

و:

```text
DataStore
=
Source of Truth برای Settings
```

## 67. Authentication

نسخه اول:

```text
No Authentication
No Account
No Login
No Registration
```

یک User Local روی دستگاه.

## 68. Notifications

Reminderها Local هستند.

پیشنهاد:

```text
AlarmManager
+
Android Notifications
```

برای Reminderهای زمان‌دار.

WorkManager فقط برای کارهای Background قابل تعویق/نگهداری استفاده شود.

## 69. Reminder Flow

```text
Task
↓
ReminderEntity
↓
AlarmManager
↓
Reminder Time
↓
Notification
```

باز بودن اپ ضروری نیست.

## 70. Notification Permissions

اگر Permission داده نشده:
- Task همچنان Save شود
- Reminder Data همچنان Save شود
- UI اعلام کند Notification قابل تضمین نیست
- App Crash نکند

Permission copy:

[NEEDS DECISION]

## 71. Device Restart

Reminderها باید از DB قابل بازسازی باشند.

پس اگر OS به علت Restart یا Update Schedule را پاک کرد:

App باید بتواند Pending Reminderها را دوباره Schedule کند.

## 72. Notification Settings

```text
Notifications Enabled

Notification Sound

Default Reminder

Deadline Notifications

Delegated Follow-up Notifications
```

Default Reminder:

[NEEDS DECISION]

Sound choices:

[NEEDS DECISION]

رفتار Alarmهای قبلی در صورت خاموش‌شدن Global Notification Setting:

[NEEDS DECISION]

## 73. Error States

خطاهای اصلی:
- Empty title
- Invalid date
- Reminder scheduling failure
- Notification permission denied
- Database failure
- Backup corruption
- Invalid backup format
- Import conflict

هر Error باید:
- مشخص کند چه اتفاقی افتاده
- اطلاعات واردشده کاربر را تا حد امکان حفظ کند
- Recovery action داشته باشد

## 74. Empty States

### Today

اگر چیزی برای توجه وجود ندارد:

یک Empty State آرام نمایش داده شود و Add Task در دسترس باشد.

Copy:

[NEEDS DECISION]

### Inbox

```text
Inbox خالی است
```

Copy نهایی:

[NEEDS DECISION]

### Matrix Quadrant

Quadrant بدون Task باید همچنان Label و Meaning را نشان دهد.

### Timeline

No scheduled task for selected period.

### Goals

Goals اختیاری هستند.

Empty State نباید کاربر را مجبور به ساخت Goal کند.

### Insights

اگر Data کافی نیست:

هیچ Percentage گمراه‌کننده مثل 0% نمایش داده نشود.

حداقل Data لازم:

[NEEDS DECISION]

## 75. Validation Rules

Title:

```text
required
```

Reminder:

نباید Format نامعتبر داشته باشد.

Relation بین:

```text
plannedAt
deadlineAt
expiresAt
```

قواعد نهایی:

[NEEDS DECISION]

مثلاً هنوز تصمیم قطعی نگرفته‌ایم که آیا:

```text
expiresAt < deadlineAt
```

اصلاً مجاز باشد یا نه.

Claude نباید حدس بزند.

## 76. Responsive Behavior

### Primary

Android Phone Portrait.

### Landscape

اپ باید usable باشد.

Layout اختصاصی:

[NEEDS DECISION]

### Tablet

Responsive پایه لازم است.

ولی UI مخصوص Tablet هنوز تعریف نشده.

موارد زیر نباید بدون تصمیم ساخته شوند:
- Split View
- Sidebar Navigation
- Desktop-style layout

Matrix 2×2 روی Tablet:

[NEEDS DECISION]

## 77. Accessibility

الزامات:
- Persian RTL
- Dynamic Font Scaling
- Accessible touch targets
- Content Description برای Iconهای لازم
- Checkbox semantics
- Screen-reader friendly labels
- کافی بودن Contrast
- عدم انتقال معنا صرفاً با Color

مثلاً Q1 باید:

```text
🔴
+
مهم و فوری
```

داشته باشد.

نه فقط Red background.

## 78. Custom Theme Accessibility

اگر کاربر Background و Text Color ناسازگار انتخاب کند:

رفتار:

```text
Warn
یا
Prevent
یا
Auto-adjust
```

[NEEDS DECISION]

## 79. Performance

اپ Local است و عملیات عادی باید تقریباً فوری حس شوند.

الزامات:
- Room queries فیلترشده
- LazyColumn برای Lists
- جلوگیری از Load کردن کل History بدون نیاز
- DB Index برای Queryهای پرتکرار

Candidate indices:

```text
status

deadlineAt

plannedAt

followUpAt

projectId
```

Backup/Restore روی Main Thread اجرا نشود.

Analytics سنگین روی Main Thread اجرا نشود.

Target data size:

[NEEDS DECISION]

## 80. Privacy

نسخه اول هیچ اطلاعات شخصی را از دستگاه خارج نمی‌کند.

به‌صورت پیش‌فرض:

```text
No telemetry
No analytics SDK
No remote logging
No cloud
```

هیچ‌کدام بدون تأیید اضافه نشوند.

## 81. Security

Room DB داخل App-private storage.

Database Encryption:

[NEEDS DECISION]

Task title/note در Production log چاپ نشوند.

## 82. Internet Permission

هیچ قابلیت نسخه اول به اینترنت احتیاج ندارد.

تا جای ممکن App نباید Internet Permission لازم داشته باشد.

اگر Dependency خاصی نیاز ایجاد کرد، باید قبل از اضافه‌شدن بررسی شود.

## 83. Backup & Restore

نسخه اول:

```text
Export Backup
Import Backup
```

Backup Local باشد.

فرمت مورد بحث:

```text
JSON
```

Backup شامل:
- Tasks
- Goals
- Projects
- Reminders
- WeeklyFocus
- TaskHistory
- Settings

باشد.

## 84. Backup Export Flow

```text
Settings

↓

Backup & Data

↓

Export Backup

↓

Generate backup file

↓

Android File Picker

↓

User chooses location
```

Backup filename:

[NEEDS DECISION]

Backup Encryption:

[NEEDS DECISION]

## 85. Import Flow

```text
Import Backup
↓
File Picker
↓
Validate
↓
Import
```

در صورت Invalid File:
- هیچ Data قبلی نباید خراب شود
- Partial Restore انجام نشود

Merge یا Replace:

[NEEDS DECISION]

## 86. Backup Versioning

Backup Format باید version داشته باشد.

مثلاً Conceptually:

```text
schemaVersion
```

تا Restore نسخه‌های آینده قابل مدیریت باشد.

## 87. Recommended Tech Stack

### Kotlin

برای Native Android و دسترسی مستقیم به Platform APIs.

### Jetpack Compose

برای UI declarative، state-driven و RTL-friendly.

### Room

برای داده‌های Relational Local:
- Tasks
- Goals
- Projects
- History
- Reminder

### SQLite

Storage engine زیر Room.

### DataStore

برای Preferences و Settings.

### ViewModel

برای جداکردن UI از Logic.

### Coroutines + Flow + StateFlow

برای Reactive Data.

### AlarmManager

برای Reminderهای کاربرمحور و زمان‌دار.

### Android Notifications

برای نمایش Reminder.

### WorkManager

صرفاً برای Background Workهایی که exact time لازم ندارند.

### GitHub

صرفاً Source Control.

## 88. Android SDK

Minimum Android SDK:

[NEEDS DECISION]

Target SDK:

[NEEDS DECISION if project setup requires explicit owner choice]

این تصمیم روی:
- Notification permissions
- Exact Alarm
- Device coverage

اثر دارد.

## 89. File Structure پیشنهادی

```text
app/
└── src/main/java/<package>/

    ├── MainActivity.kt
    ├── App.kt

    ├── navigation/
    │   ├── AppNavHost.kt
    │   └── Destinations.kt

    ├── data/

    │   ├── local/
    │   │   ├── AppDatabase.kt
    │   │
    │   │   ├── dao/
    │   │   │   ├── TaskDao.kt
    │   │   │   ├── GoalDao.kt
    │   │   │   ├── ProjectDao.kt
    │   │   │   ├── ReminderDao.kt
    │   │   │   ├── WeeklyFocusDao.kt
    │   │   │   └── TaskHistoryDao.kt
    │   │
    │   │   ├── entity/
    │   │   │   ├── TaskEntity.kt
    │   │   │   ├── GoalEntity.kt
    │   │   │   ├── ProjectEntity.kt
    │   │   │   ├── ReminderEntity.kt
    │   │   │   ├── WeeklyFocusEntity.kt
    │   │   │   └── TaskHistoryEntity.kt
    │   │
    │   │   └── converters/

    │   ├── preferences/
    │   │   └── SettingsDataStore.kt

    │   ├── repository/
    │   │   ├── TaskRepositoryImpl.kt
    │   │   ├── GoalRepositoryImpl.kt
    │   │   ├── ProjectRepositoryImpl.kt
    │   │   ├── ReminderRepositoryImpl.kt
    │   │   ├── WeeklyFocusRepositoryImpl.kt
    │   │   ├── HistoryRepositoryImpl.kt
    │   │   ├── SettingsRepositoryImpl.kt
    │   │   └── BackupRepositoryImpl.kt

    │   └── backup/

    ├── domain/

    │   ├── model/

    │   ├── repository/

    │   ├── usecase/
    │   │   ├── task/
    │   │   ├── today/
    │   │   ├── matrix/
    │   │   ├── timeline/
    │   │   ├── goal/
    │   │   ├── weeklyfocus/
    │   │   └── insights/

    │   └── rules/
    │       ├── QuadrantRules.kt
    │       ├── OverdueRules.kt
    │       └── TodaySelectionRules.kt

    ├── notifications/
    │   ├── ReminderScheduler.kt
    │   ├── ReminderReceiver.kt
    │   └── NotificationFactory.kt

    ├── feature/

    │   ├── today/
    │   ├── inbox/
    │   ├── tasks/
    │   ├── taskdetail/
    │   ├── taskedit/
    │   ├── matrix/
    │   ├── timeline/
    │   ├── goals/
    │   ├── projects/
    │   ├── weeklyreview/
    │   ├── insights/
    │   ├── history/
    │   └── settings/

    ├── ui/

    │   ├── components/
    │
    │   └── theme/

    └── util/
```

Claude Code می‌تواند Naming را بهبود دهد ولی Separation of Concerns حفظ شود.

## 90. MVP Implementation Order

### Phase 0 — Foundation
- Android project
- Kotlin
- Compose
- Room
- DataStore
- Navigation Skeleton
- Repository interfaces
- Theme architecture
- Migration infrastructure

### Phase 1 — Basic Task System
- TaskEntity
- Task DAO
- Create Task
- Edit Task
- Quick Capture
- Inbox
- Tasks List
- Task Detail

### Phase 2 — Status Lifecycle
- PLANNED
- IN_PROGRESS
- COMPLETED
- POSTPONED
- DISCARDED
- Undo
- TaskHistory

### Phase 3 — Eisenhower Matrix
- Importance
- Urgency
- Quadrant calculation
- Quadrant indicator
- Matrix Screen

### Phase 4 — Delegation
- DELEGATED
- delegatedTo
- delegatedAt
- followUpAt
- delegation note
- follow-up display

### Phase 5 — Time Model
- plannedAt
- deadlineAt
- overdue
- expiresAt
- estimatedMinutes

### Phase 6 — Reminders
- ReminderEntity
- AlarmManager
- Notification
- Permission handling
- Edit/cancel reminder
- Restart recovery

### Phase 7 — Today Engine
- Today rules
- Sections
- Deduplication
- Pin
- Overdue
- Due Today
- Scheduled Today
- Delegated Follow-up
- Today Settings

Strategic integration point آماده باشد.

### Phase 8 — Timeline
- Day
- Week
- Month
- plannedAt vs deadline
- Timeline Settings

### Phase 9 — Goals & Projects
- Goal CRUD
- Project CRUD
- Task relation
- Goal Detail
- Project Detail

Delete semantics قبل از پیاده‌سازی باید Resolve شود.

### Phase 10 — Weekly Strategic Focus
- Weekly Review
- WeeklyFocusEntity
- Strategic commitments
- targetMinutes
- Strategic Slots
- Today integration

### Phase 11 — Insights
- Completion Rate
- On-Time Rate
- Postponement
- Discard
- Expiration
- Strategic Follow-through
- Q2 → Q1 detection
- Stagnation Warning

### Phase 12 — Settings & Customization
- Theme
- Font
- Font size
- Colors
- Matrix colors
- Task density
- Completed style
- Today configuration
- Timeline configuration
- Notification settings

### Phase 13 — Backup
- JSON Export
- JSON Import
- Validation
- Schema Versioning

Encryption/Merge decisions قبل از اتمام این Phase گرفته شوند.

### Phase 14 — Polish
- Empty States
- Error States
- Accessibility
- RTL
- Font scaling
- Performance
- Tablet sanity check
- Landscape sanity check
- Visual consistency

## 91. Acceptance Criteria — Quick Capture

Given:

کاربر Title وارد کرده است.

When:

ثبت سریع را انتخاب می‌کند.

Then:
- Task Local ذخیره شود
- Status = INBOX
- Importance = UNSET
- Urgency = UNSET
- اینترنت لازم نباشد
- Task در Inbox دیده شود

Title خالی Save نشود.

## 92. Acceptance Criteria — Full Task Creation

Given:

Title معتبر وجود دارد.

When:

کاربر فرم کامل را تکمیل و Save می‌کند.

Then:
- تمام فیلدهای انتخاب‌شده ذخیره شوند
- Status = PLANNED
- Quadrant درست محاسبه شود
- Task در Viewهای مرتبط ظاهر شود

## 93. Acceptance Criteria — Inbox Processing

Given:

Task با Status INBOX وجود دارد.

When:

کاربر اطلاعات لازم را تکمیل می‌کند.

Then:
- از Inbox خارج شود
- PLANNED شود
- اگر Importance/Urgency مشخص است در Matrix دیده شود

## 94. Acceptance Criteria — Matrix

Mapping دقیق:

```text
Important + Urgent → Q1

Important + Not Urgent → Q2

Not Important + Urgent → Q3

Not Important + Not Urgent → Q4
```

هیچ Quadrant ناسازگار نباید ذخیره یا ساخته شود.

## 95. Acceptance Criteria — Complete

When:

Task Complete می‌شود.

Then:

```text
status = COMPLETED
completedAt != null
```

و:
- از Active View خارج شود
- History ثبت شود
- Completed Style اعمال شود
- Undo نمایش داده شود

## 96. Acceptance Criteria — Delegate

When:

Task به فردی واگذار می‌شود.

Then:

```text
status = DELEGATED
delegatedTo != null
delegatedAt != null
```

Task Completed نشود.

Follow-up در صورت وجود ذخیره شود.

## 97. Acceptance Criteria — Follow-up

Given:

Task delegated دارای followUpAt است.

When:

Follow-up فرا می‌رسد.

Then:
- Today بتواند آن را نمایش دهد
- اگر Notification فعال باشد Reminder اجرا شود

## 98. Acceptance Criteria — Deadline

Given:

Task Active و deadlineAt دارد.

When:

Deadline می‌گذرد.

Then:
- Status به OVERDUE تغییر نکند
- isOverdue به‌صورت Derived true شود
- UI Indicator نشان داده شود
- Today بتواند Task را Surface کند

## 99. Acceptance Criteria — Expiration

When:

expiresAt گذشته است.

Then:

رفتار طبق Setting نهایی Expiration اجرا شود.

این Behavior فعلاً [NEEDS DECISION] است.

## 100. Acceptance Criteria — Reminder

Given:

Reminder معتبر وجود دارد.

When:

زمان آن فرا برسد.

Then:
- Notification محلی نمایش داده شود
- باز بودن App لازم نباشد

اگر Permission وجود ندارد:
- Task همچنان ذخیره شود
- App Crash نکند
- User مطلع شود

## 101. Acceptance Criteria — Reminder Edit

اگر زمان Reminder تغییر کند:
- Alarm قبلی Cancel شود
- Alarm جدید ثبت شود
- Reminder قبلی بعداً Fire نشود

## 102. Acceptance Criteria — Today

Today باید بتواند موارد زیر را نمایش دهد:
- Overdue
- Due Today
- Q1
- Scheduled Today
- Strategic Focus
- Delegated Follow-up
- Pinned
- Optional

اگر Task چند Rule را Match کند فقط یک بار نمایش داده شود.

## 103. Acceptance Criteria — Strategic Protection

Given:
- Strategic Slots > 0
- Weekly Focus فعال وجود دارد
- Eligible strategic Task وجود دارد

Then:

Today حداقل Strategic Work تعیین‌شده را نمایش دهد.

Task مصنوعی ایجاد نشود.

## 104. Acceptance Criteria — Matrix Screen

هر Task Active Classified دقیقاً در Quadrant درست قرار بگیرد.

Completed، Discarded و Expired به‌عنوان Active Task در Matrix نمایش داده نشوند.

هر Section روی Mobile Collapse/Expand شود.

## 105. Acceptance Criteria — Timeline

کاربر بتواند:

```text
Day
Week
Month
```

را انتخاب کند.

Default از Settings خوانده شود.

Planned و Deadline به‌صورت مفهومی از هم جدا بمانند.

## 106. Acceptance Criteria — Goal

Goal بدون Project قابل ساخت باشد.

Goal fields ذخیره شوند.

هیچ Task اجباری نباشد.

## 107. Acceptance Criteria — Project

Project:
- با Goal یا بدون Goal ساخته شود
- بتواند Tasks داشته باشد

## 108. Acceptance Criteria — Standalone Task

Task بدون:

```text
Goal
Project
```

کاملاً معتبر باشد.

## 109. Acceptance Criteria — Weekly Review

Weekly Review موارد زیر را نشان دهد:
- Deadlines This Week
- Overdue
- Strategic Work
- Delegated Follow-ups

کاربر بتواند Strategic Commitments انتخاب و Save کند.

## 110. Acceptance Criteria — Weekly Focus

WeeklyFocus:
- Local ذخیره شود
- بتواند Goal/Project/Task reference داشته باشد
- commitmentText داشته باشد
- targetMinutes اختیاری داشته باشد
- در Today Strategic Logic استفاده شود

## 111. Acceptance Criteria — Insights

با Data کافی:

اپ باید Metricهای زیر را محاسبه کند:

```text
Completion Rate
On-Time Rate
Postponement Rate
Discard Rate
Expiration Rate
Strategic Follow-through
```

فرمول هر Metric باید در Code مستند و Test شود.

Success Score واحد تولید نشود.

## 112. Acceptance Criteria — Strategic Insights

اگر Data موجود است، اپ بتواند مواردی مانند:

```text
3 Strategic commitments
1 completed
```

یا:

```text
4 Q2 Tasks became Q1
```

را استخراج کند.

## 113. Acceptance Criteria — Stagnation

اگر Strategic Goal/Project طبق Threshold هیچ Activity نداشته باشد:
- Warning نمایش داده شود
- Goal/Project مشخص باشد
- مسیر برنامه‌ریزی Weekly Focus وجود داشته باشد

Activity definition هنوز [NEEDS DECISION] است.

## 114. Acceptance Criteria — Appearance

تغییر:
- Theme
- Font
- Font Size
- Colors
- Matrix Colors
- Density
- Completed Style

باید Local Persist شود و بعد از Restart باقی بماند.

## 115. Acceptance Criteria — Offline

با خاموش‌بودن کامل اینترنت:

موارد زیر باید کار کنند:

```text
Task CRUD

Inbox

Today

Matrix

Timeline

Goals

Projects

Weekly Focus

Insights

Settings

Reminder

Backup

Restore
```

هیچ Core Feature نباید Internet Required نشان دهد.

## 116. Acceptance Criteria — Backup Export

Export باید:
- بدون اینترنت کار کند
- فایل Versioned تولید کند
- Core Data + Settings را شامل شود
- Destination توسط User انتخاب شود

## 117. Acceptance Criteria — Invalid Backup

اگر Backup خراب است:
- Import انجام نشود
- DB فعلی دست‌نخورده بماند
- Error واضح نمایش داده شود

## 118. Acceptance Criteria — Persistence

بعد از:
- App Close
- Process Death
- Device Restart

داده‌های Local باقی بمانند.

Reminderهای Pending قابل Restore/Schedule باشند.

## 119. Acceptance Criteria — RTL

تمام Screenهای اصلی با Persian RTL قابل استفاده باشند.

هیچ Button یا Label مهمی در Font Size بزرگ Clip نشود.

## 120. Acceptance Criteria — Accessibility

Quadrant، Status و Warning صرفاً با Color منتقل نشوند.

Checkbox و Actions دارای Accessibility semantics باشند.

## 121. Out of Scope — Version 1

Claude Code نباید بدون دستور موارد زیر را پیاده‌سازی کند:

```text
Backend Server

Cloud Database

Authentication

Registration

Multi-user collaboration

Real user delegation accounts

Google Contacts

Google Tasks Sync

Google Drive Sync

Cloud Sync

Recurring Tasks

Attachments

AI features

Gamification

Streaks

Badges

Overall Success Score

Web/PWA Version

iOS Version
```

## 122. Open Decisions

موارد زیر قبل از پیاده‌سازی بخش مربوطه نیازمند تصمیم هستند:
- [NEEDS DECISION] نام نهایی اپ
- [NEEDS DECISION] Package ID
- [NEEDS DECISION] Minimum Android SDK
- [NEEDS DECISION] Target Android SDK در صورت نیاز
- [NEEDS DECISION] Font پیش‌فرض
- [NEEDS DECISION] Default Color Palette
- [NEEDS DECISION] Spacing Tokens
- [NEEDS DECISION] Card Radius
- [NEEDS DECISION] Elevation
- [NEEDS DECISION] Bottom Navigation composition
- [NEEDS DECISION] محل Weekly Review
- [NEEDS DECISION] محل History
- [NEEDS DECISION] Undo duration
- [NEEDS DECISION] Undo restore status
- [NEEDS DECISION] Postpone date requirement
- [NEEDS DECISION] Postponed → Planned rule
- [NEEDS DECISION] Discard confirmation
- [NEEDS DECISION] Expiration auto/ask
- [NEEDS DECISION] Strategic Slots default
- [NEEDS DECISION] Stagnation threshold default
- [NEEDS DECISION] Definition of strategic activity
- [NEEDS DECISION] Goal status enum
- [NEEDS DECISION] Project status enum
- [NEEDS DECISION] WeeklyFocus status enum
- [NEEDS DECISION] Goal/Project progress formula
- [NEEDS DECISION] Next Action implementation
- [NEEDS DECISION] Search scope
- [NEEDS DECISION] Full sort options
- [NEEDS DECISION] Add Task screen/dialog/bottom-sheet
- [NEEDS DECISION] Form collapse defaults
- [NEEDS DECISION] Timeline visual density
- [NEEDS DECISION] Tablet Matrix layout
- [NEEDS DECISION] Landscape behavior
- [NEEDS DECISION] Insights chart types
- [NEEDS DECISION] Minimum Insight dataset
- [NEEDS DECISION] Low-contrast custom theme behavior
- [NEEDS DECISION] Default Reminder
- [NEEDS DECISION] Notification sound choices
- [NEEDS DECISION] Global notification disable behavior
- [NEEDS DECISION] Deadline/Expiration validation rules
- [NEEDS DECISION] Backup filename
- [NEEDS DECISION] Backup encryption
- [NEEDS DECISION] Backup Merge vs Replace
- [NEEDS DECISION] Permanent Delete behavior
- [NEEDS DECISION] Goal/Project delete relations
- [NEEDS DECISION] Reminder UI: single vs multiple

## 123. Instructions for Claude Code

Claude Code باید پروژه را مرحله‌به‌مرحله پیاده‌سازی کند.

برای هر Phase:
- ابتدا بخش مربوطه از این سند را بخوان.
- هیچ Feature خارج از Specification اضافه نکن.
- در مورد [NEEDS DECISION] حدس نزن.
- اگر تصمیم برای Phase فعلی Blocking است، سؤال کن.
- Business Logic را داخل Composableها قرار نده.
- UI مستقیماً Room DAO را صدا نزند.
- Repository Layer حفظ شود.
- Room از ابتدا Migration Strategy داشته باشد.
- Local Database تنها Source of Truth نسخه اول باشد.
- هیچ Network Dependency محصولی اضافه نکن.
- Authentication اضافه نکن.
- Analytics/Telemetry SDK اضافه نکن.
- Persian RTL را از اولین Screen رعایت کن.
- برای Business Rules deterministic تست بنویس.

حداقل Unit Test لازم برای:

```text
Quadrant Calculation

Overdue Calculation

Today Selection

Today Deduplication

Strategic Protection Rule

Analytics Formulas

Backup Validation
```

## 124. مهم‌ترین اصل محصول

این اصل باید در تمام تصمیم‌های Product و Engineering حفظ شود:

> کارهای فوری روزانه باید جلوی چشم باشند، اما کارهای مهم و راهبردی بلندمدت نباید فقط به این دلیل که Deadline فوری ندارند از چرخه توجه کاربر حذف شوند.

هدف نهایی اپ این نیست که فقط بگوید:

> «چه کارهایی داری؟»

هدف اصلی این است که کمک کند کاربر پاسخ دهد:

> «امروز باید روی چه چیزی کار کنم تا هم تعهدات روزانه‌ام انجام شوند و هم کارهایی که آینده‌ام به آن‌ها وابسته است واقعاً جلو بروند؟»
