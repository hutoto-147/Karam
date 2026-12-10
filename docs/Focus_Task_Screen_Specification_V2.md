# Focus Task — Screen Specification & User Flow V2.1

**مبنا:** `Focus_Task_Product_Specification_V2.md`، بخش‌های A تا L و پیوست سند اولیه. این فایل مکمل سند محصول است، نه جایگزین آن. محدوده مصوب V2 تغییر نمی‌کند. تمامی انتخاب‌های جزئی در این فایل، از جمله رفتارهای پیشنهادی و طرح صفحات، پیشنهاد طراحی برای تأیید مالک محصول هستند؛ [NEEDS DECISION] همچنان معتبر است. نمونه‌ها داده ساختگی صرفاً برای نمایش UI هستند. هیچ قابلیت خارج از محدوده V2 نباید پیاده‌سازی شود.

## 1. قواعد مشترک UX و Navigation

- Native Android، portrait-first، فارسی RTL، همه عملکردهای اصلی آفلاین. پنج مقصد اصلی به ترتیب از راست: Today، Tasks، Timeline، Goals، Notes. منوی اصلی: Insights، History، Settings؛ Backup در Settings. Matrix، Inbox و Lists یک لمس در Tasks؛ Projects و Weekly Review در Goals. از هر صفحه فرعی Back به والد یا موقعیت قبلی برگردد؛ تب‌ها وضعیت فیلتر و اسکرول را تا حد امکان حفظ کنند.
- FAB متناسب با مقصد: Today/Tasks افزودن Task؛ Timeline افزودن Task با تاریخ انتخابی (تاریخ پیشنهادی در فرم، نه ذخیره خودکار)؛ Goals انتخاب Goal/Project؛ Notes انتخاب TEXT/CHECKLIST یا ورود سریع به TEXT. در صفحات جزئیات عمل مرتبط و قابل تشخیص ارائه شود.
- نمایش تدریجی: عنوان اجباری تسک در Quick Capture؛ سایر اطلاعات اختیاری مطابق قواعد معتبر. فرم کامل در صفحه مجزا. یک بار لمس Card برای جزئیات؛ Checkbox تکمیل؛ منوی سه‌نقطه برای سایر اعمال. Gesture تنها راه اجرای عمل نباشد.
- هیچ اقدام مخرب بدون امکان بازیابی یا تأیید مناسب نباشد. Undo برای تکمیل طبق تصمیم نهایی. خطاهای ذخیره، مجوز، تاریخ، Backup قابل بازیابی باشند؛ متن کاربر حفظ شود. نمایش Loading/Empty/Error/Content در صفحات داده‌محور؛ خطای یک بخش نباید کل اپ را از کار بیندازد.
- همه اجزا از Theme/Design Tokens استفاده کنند. متن بلند و ترکیب فارسی/لاتین، خوانایی و TalkBack، اندازه قلم سیستم و touch target حداقل پیشنهادی 48dp. رنگ به تنهایی حامل معنا نیست.
- در صورت خروج از فرم Task با تغییر ذخیره‌نشده: پیشنهاد گزینه ذخیره/ادامه ویرایش/صرف‌نظر. Notes ذخیره خودکار دارد و رفتار خروج متفاوت است.

## 2. Route map

| مقصد | Route پیشنهادی | صفحات فرعی |
|---|---|---|
| Today | today | today/settings, task/{id}, weekly-review |
| Tasks | tasks | tasks/inbox, tasks/lists, lists/{id}, tasks/matrix, task/new, task/{id}, task/{id}/edit, task/{id}/delegate, task/{id}/postpone |
| Timeline | timeline | task/{id}, task/new?date=... |
| Goals | goals | goal/new, goal/{id}, goal/{id}/edit, projects, project/new, project/{id}, project/{id}/edit, weekly-review, weekly-focus |
| Notes | notes | note/new, note/{id}, notes/labels, notes/archive, notes/trash, note/{id}/links |
| Menu | menu | insights, history, settings |
| Settings | settings | appearance, today-focus, tasks-lists, notes, calendar, notifications, accessibility, backup, about |

Routes مفهومی هستند؛ نحوه typed navigation در Foundation تعیین شود. شناسه‌ها اعتبارسنجی شوند. بازکردن لینک به رکورد حذف‌شده باید پیام واضح بدهد، نه crash. جست‌وجوی سراسری پیشنهاد اختیاری است؛ جست‌وجوی مجزای Tasks و Notes الزامی است.

## 3. Today — صفحه شروع

**هدف:** پاسخ به «اکنون چه کارهایی نیازمند توجه‌اند؟» نه صرفاً نمایش تاریخ امروز.

- Header: عنوان، تاریخ انتخاب‌شده بر اساس تقویم، منو و تنظیمات Today. خلاصه تعداد کارهای انتخاب‌شده امروز، عقب‌افتاده، انجام‌شده امروز (فقط با تعریف شفاف و عدم شمارش تکراری؛ نمایش خلاصه پیشنهادی).
- Sections: نیازمند رسیدگی (Overdue, Due Today, Q1)، برنامه امروز (Scheduled Today)، پیشرفت راهبردی (Strategic Weekly Focus)، نیازمند پیگیری (Delegated Follow-up)، سنجاق‌شده، اختیاری. قابلیت collapse/expand؛ فیلترهای Today در تنظیمات؛ FAB ثبت سریع.
- Card: عنوان، checkbox، نوع اهمیت/فوریت یا طبقه‌بندی‌نشده، نشانه Overdue، زمان/مهلت، Project/List در صورت وجود، Impact و وضعیت واگذاری در صورت نیاز. اطلاعات فرعی بیش از حد نمایش داده نشود.
- ترتیب انتخاب مطابق V2: Overdue > Due Today > Q1 > Scheduled Today > Strategic Focus > Follow-up > Pinned > Optional. dedup با Task ID؛ اگر Task راهبردی در گروه قبلی است نشانه آن حفظ و طبق پیشنهاد V2 برای سهمیه شمرده شود. سهمیه فقط در Weekly Focus فعال و در حد کار واجد شرایط؛ Task مصنوعی ایجاد نشود. گروه‌های اختیاری نمی‌توانند سهمیه فعال را ناخواسته حذف کنند؛ اولویت دقیق تنظیمات و حفاظت در تصمیم‌های باز تثبیت شود.
- وضعیت‌های terminal از فعال حذف شوند؛ نمایش تکمیل‌شده جدا و طبق preference. Notes و Checklist Note هرگز به‌صورت خودکار به Today وارد نمی‌شوند.
- Empty: «فعلاً کاری برای رسیدگی در این نما نیست» + افزودن کار. اگر Weekly Focus بدون اقدام مناسب است، مسیر مراجعه به پروژه/مرور هفتگی، نه ساخت خودکار تسک.
- تست: کار دارای چند شرط فقط یک بار؛ Q2 راهبردی فاقد Deadline با Weekly Focus مناسب دیده شود؛ تغییر تاریخ/زمان و تنظیمات باعث محاسبه دوباره شود.

## 4. Tasks, Inbox, Lists, Matrix

### 4.1 Tasks hub
- Header: عنوان، Search، Filter، Sort، منوی بیشتر. چهار زیرنمای هم‌سطح: همه، Inbox، Lists، Matrix. FAB Task.
- نمای همه: فهرست فعال با فیلتر Status، Project، List، Quadrant، Deadline، Overdue و واگذاری؛ فیلترهای فعال قابل حذف؛ Reset filters. Search عنوان و توضیح و پروژه/لیست مطابق V2؛ نرمال‌سازی فارسی بدون دستکاری متن اصلی.
- Sort پیشنهادی: نزدیک‌ترین مهلت، زمان برنامه، اولویت، تاریخ ایجاد، عنوان، دستی. موارد بدون مهلت در انتها در sort مهلت؛ tie-break پایدار. ترتیب دستی فقط در محدوده لیست مورد تأیید، نه Today/Matrix. Empty عادی و Empty ناشی از فیلتر متفاوت باشند.
- Card actions: بازکردن، تکمیل، ویرایش، Pin، انتقال List، واگذاری، تعویق، Discard؛ عملیات متناسب با وضعیت. حذف دائمی فقط از مسیر مورد تأیید، نه یک لمس روی Active Card.

### 4.2 Quick Capture / New Task
- Bottom sheet پیشنهادی: فیلد عنوان با focus، «ثبت سریع»، «تکمیل اطلاعات». عنوان whitespace-only نامعتبر. ثبت سریع = INBOX؛ سایر فیلدها اختیاری و unset/null بر اساس مدل. پس از ذخیره یک بار، اعلان کوتاه موفقیت و امکان بازکردن جزئیات.
- در صورت ورود از List/Project/Timeline، زمینه انتخاب‌شده به کاربر نشان داده شود؛ پیشنهاد: Quick Capture رابطه List/Project را در صورت تأیید حفظ کند؛ تاریخ انتخابی Timeline فقط در فرم کامل تأیید شود. قانون پیش‌فرض رابطه/تاریخ باید پیش از کدنویسی تأیید شود.
- فرم کامل: Title؛ Priority (Importance, Urgency مستقل و Quadrant مشتق)؛ Time (Planned, Deadline, Expires, Reminders)؛ Focus (Impact, Horizon, Goal/Project, Duration)؛ Organization (List)؛ Details (Note field, Pin). فقط Title اجباری مگر الزام معتبر دیگر. ذخیره فرم جدید = PLANNED؛ ویرایش وضعیت فعلی را ناخواسته به PLANNED تغییر ندهد.
- فیلد Goal در فرم با مدل فعلی سازگار باشد: Goal از Project مشتق؛ رابطه مستقیم Task→Goal اگر نیاز است، تصمیم مدل جداگانه، نه افزودن خودسرانه ستون. متن Note داخلی Task با Notes مستقل یکی نیست.
- زمان‌ها به‌وضوح جدا؛ Date picker شمسی/میلادی، تاریخ بدون ساعت جدا از ساعت دقیق. خطای اعتبارسنجی inline؛ نمونه تضاد Deadline بعد از Expiry طبق تصمیم نهایی. Reminder permission در صورت فقدان، مانع ذخیره Task نیست.

### 4.3 Inbox
- فقط Task با INBOX؛ شمارش؛ عنوان و دکمه تنظیم Task. ثبت سریع از همین صفحه. تکمیل فرم -> PLANNED و حذف از نمای Inbox؛ امکان تکمیل مستقیم با ثبت تاریخچه و Undo طبق رفتار نهایی. هیچ Goal/Project/Quadrant اجباری نیست.

### 4.4 Lists
- صفحه مجموعه: ایجاد، تغییر نام، رنگ، ترتیب، تعداد کارهای فعال؛ کارت لیست باز می‌شود. لیست خالی معتبر. List Detail: عنوان، افزودن Task، Search/Sort/Filter، انتقال Task، مرتب‌سازی دستی در حالت اختصاصی؛ دسته بدون لیست در نمای همه در دسترس است.
- حذف List با توضیح نتیجه؛ پیشنهاد unlink و حفظ Task. تغییر List هیچ تغییری در Project، Status، Quadrant ایجاد نکند. Task در DB واحد است. تعداد Task و وضعیت های فیلتر شده واضح باشند.

### 4.5 Matrix
- چهار بخش عمودی قابل جمع‌شدن Q1–Q4، تعداد و معنای هر Quadrant: مهم/فوری، مهم/غیرفوری، غیرمهم/فوری، غیرمهم/غیرفوری. Active classified tasks فقط؛ موارد UNSET با مسیر تنظیم از Tasks/Inbox، نه Quadrant پنجم. رنگ+متن+نماد.
- ورود Card به Detail، تغییر Importance/Urgency در فرم؛ تغییر Quadrant نتیجه این فیلدهاست. drag بین Quadrantها در V1 تأیید نشده. تبلت 2×2 نیازمند تصمیم است.

## 5. Task Detail & Lifecycle

- Header: عنوان، checkbox، Edit، Pin، منو. وضعیت، Quadrant، Impact، Horizon، Project/List، Planned، Deadline، Expiry، Reminder، Duration، متن داخلی Task. در صورت واگذاری: نام، زمان واگذاری، پیگیری. لینک Notes مرتبط جدا. History رویدادهای همین Task.
- Action panel: شروع (IN_PROGRESS)، تکمیل، واگذاری، تعویق، کنارگذاشتن. فقط اعمال معتبر نسبت به Status نشان داده شوند. وضعیت مستقیم بدون validation تغییر نکند.
- Delegate form: نام فرد، زمان واگذاری خودکار، followUpAt اختیاری، توضیح. Save -> DELEGATED؛ تکمیل نیست؛ Reminder پیگیری مطابق تنظیم و مجوز. واگذاری واقعی از طریق حساب کاربری خارج از محدوده است.
- Postpone: انتخاب زمان جدید، پیش‌نمایش برنامه قبلی/جدید و Deadline مستقل. پیشنهاد زمان جدید اجباری، ثبت History، POSTPONED تا زمان مقرر؛ تصمیم باز درباره رفتار نمایش در Today و بازگشت به PLANNED. تعویق Planned نباید Deadline را خودکار تغییر دهد.
- Complete: COMPLETED + completedAt + History؛ خروج از فعال؛ Snackbar Undo (پیشنهاد 5 ثانیه، بازگشت به وضعیت قبلی و بازسازی Reminder معتبر). ثبت completion به صورت تراکنشی، جلوگیری از دوبار تیک همزمان. Discard: تأیید پیشنهادی، حفظ History. Expiry: طبق تصمیم auto/ask؛ Overdue وضعیت مستقل ذخیره‌شده نیست.
- پیش از پیاده‌سازی جدول انتقال کامل Status، سیاست Reminder پس از terminal/undo و Expiration تعیین شود. permanent delete نیازمند سیاست تاریخچه و روابط است.

## 6. Notes — مستقل

### 6.1 Home
- Header: عنوان، Search، Grid/List toggle، منوی Labels/Archive/Trash. فیلتر برچسب‌ها، گروه Pinned سپس Others. کارت: عنوان اختیاری، پیش‌نمایش متن/چک‌لیست، برچسب، رنگ، Pin. ترتیب پیشنهادی updatedAt نزولی داخل هر گروه؛ در Settings قابل انتخاب. FAB یادداشت متنی؛ گزینه Checklist در منوی افزودن یا کنار FAB.
- Empty: «یادداشتی ثبت نشده» + افزودن. Search در عنوان، متن، آیتم‌ها و Labels. Search در Archive از همان صفحه و Trash جدا؛ Active search بدون Trash. رنگ هر Note مستقل از Q1–Q4.

### 6.2 Note Editor
- Title اختیاری؛ بدنه TEXT یا آیتم‌های CHECKLIST؛ Toolbar/منوی عملیات: Pin، Color، Labels، Links، Create Task، Archive، Trash. رنگ پیش‌نمایش با متن خوانا؛ وضعیت Saving/Saved/Error. ذخیره خودکار تغییرات با debounce پیشنهادی، flush هنگام Back و حفاظت از متن هنگام خطا؛ ذخیره نهایی یادداشت کاملاً خالی ممنوع. تضمین از دست نرفتن آخرین ضربه کلید در crash ناگهانی بدون راهکار پایدار داده نشود؛ تست process death و بازگشت.
- Checklist: افزودن، ویرایش، تیک، حذف، تغییر ترتیب؛ ذخیره هر آیتم مستقل و transaction برای تغییرات چندگانه. تیک Note نه Task Complete، نه Reminder، نه Insights. تبدیل TEXT/CHECKLIST به هم قابلیت جدید و نیازمند تصمیم است.
- Label picker: ایجاد و انتخاب چند برچسب، rename در صفحه مدیریت، حذف Label بدون حذف Note. رنگ از پالت تنظیمات، بدون تغییر رنگ معنایی Tasks. Pin در همان وضعیت active/archive اعمال شود؛ Trash بر سایر نماها مقدم است.

### 6.3 Create Task from Note
1. در Editor گزینه ایجاد تسک.
2. عنوان پیشنهادی قابل ویرایش و انتخاب اختیاری بخشی از متن یا یک آیتم؛ کاربر ذخیره را صریح تأیید می‌کند.
3. Quick Capture یا فرم کامل؛ حفظ Note اصلی و ایجاد پیوند Note–Task مطابق مدل مصوب. اگر ساخت Task یا پیوند خطا خورد، نتیجه نیمه‌کاره/تکراری ایجاد نشود؛ عملیات در تراکنش مناسب.
4. امکان بازگشت به Note و دیدن Task مرتبط؛ هیچ همگام‌سازی خودکار محتوا یا وضعیت انجام بین دو موجودیت.
- Note Links: انتخاب Goal/Project/Task موجود با Search؛ unlink بدون حذف داده؛ رابطه اختیاری. حذف رکورد مقصد بر اساس سیاست FK مصوب. یادداشت مستقل هیچ Reminder ندارد؛ برای مورد عملی زمان‌دار ایجاد Task.

### 6.4 Archive / Trash
- Archive: فهرست و Search، بازکردن/بازگرداندن به اصلی؛ Trash: بازیابی، حذف دائمی با تأیید. پیشنهاد عدم حذف خودکار تا تأیید مدت نگهداری. Restore وضعیت سابق active/archive را حفظ کند؛ سیاست Pin بعد از بازیابی مشخص شود. حذف Label یا Link هیچ محتوایی را حذف نکند.

## 7. Timeline
- Header: امروز/قبلی/بعدی، انتخاب Day/Week/Month، انتخاب تاریخ، فیلتر. Calendar preference شمسی/میلادی و شروع هفته قابل تغییر.
- Day: Taskهای دارای Planned در روز و بخش تاریخ بدون ساعت، Deadline و follow-up با علامت مستقل در صورت فعال بودن نمایش مربوطه. Week: گروه روزها و تعداد؛ Month: شبکه روزها و تعداد/نشانگر؛ لمس روز -> Day یا فهرست همان روز. نمایش ساده برای موبایل؛ حالت landscape قابل استفاده.
- Task با Planned سه‌شنبه و Deadline جمعه، در سه‌شنبه کار اصلی و Deadline به شکل metadata؛ اگر نشانگر Deadline جمعه فعال است، نمای همان Task با نشان «مهلت» نه Task جدید. در Today یک بار؛ Timeline ممکن است چند رویداد متفاوت یک Task را نشان دهد. Task بدون تاریخ در Tasks باقی می‌ماند.
- افزودن از تاریخ انتخابی، فرم با تاریخ پیشنهادی؛ تغییر Planned از فرم، نه تغییر خودکار Deadline. قواعد ساعت/روز بدون ساعت، timezone/DST پیش‌نیاز پیاده‌سازی‌اند.

## 8. Goals, Projects, Weekly Focus

### 8.1 Goals hub / Detail
- Goals و Projects و Weekly Review از یک صفحه. کارت Goal: Title، Horizon، Impact، Target date، Status، هشدار رکود در صورت معیار معتبر؛ Project count. Add Goal/Project. Goal بدون Project معتبر.
- Goal form: Title، Description، Impact، Horizon، TargetDate، Status؛ enum و انتقال طبق تصمیم نهایی. Detail: اطلاعات، پروژه‌های مرتبط، تعهدهای هفته، فعالیت واقعی، Notes linked. Edit/Archive/Delete با رفتار مصوب؛ حذف Goal به‌طور پیشنهادی unlink Project.
- Project form: عنوان، توضیح، Goal اختیاری، TargetDate، Status؛ مدل strategic relevance از Goal/داده مصوب، مستقل بودن Project محفوظ. Detail: Task list، Next Action واقعی، Weekly Focus، Last Activity، Notes linked. ساخت Task زمینه پروژه را نشان دهد. حذف پروژه Task/Note را به‌طور پیش‌فرض حذف نکند (پیشنهاد).
- پیشرفت: نمایش «x از y کار انجام‌شده» به عنوان شمارش، نه ادعای تحقق x درصد هدف. درصد و تعریف activity تصمیم باز.

### 8.2 Weekly Review
1. مرور Overdue، Deadlineهای هفته، واگذاری نیازمند پیگیری.
2. مشاهده اهداف/پروژه‌های راهبردی و موارد راکد، انتخاب مواردی که این هفته باید پیش بروند.
3. برای هر تعهد: commitmentText، مرجع Goal/Project/Task اختیاری طبق قواعد رابطه نهایی، targetMinutes اختیاری، انتخاب Next Action واقعی (پیشنهاد).
4. مرور خلاصه و Save؛ ثبت WeeklyFocus برای weekStart تعریف‌شده. تغییر یا لغو تعهد با تاریخچه مناسب طبق تصمیم نهایی. نمایش تعهد فعال و تکمیل در هفته؛ targetMinutes فقط هدف است نه زمان ثبت‌شده واقعی.
5. Today Engine سهمیه راهبردی را با انتخاب کار واجد شرایط اجرا می‌کند؛ در صورت فقدان کار مناسب پیام برنامه‌ریزی، نه تسک مصنوعی.
- Weekly Review در Goals و میانبر Today پیشنهاد می‌شود. Stagnation Warning با مسیر ورود به Weekly Review. تعریف week rollover، eligibility، حداقل سهمیه، شمارش و تکمیل commitment باید پیش از فاز راهبردی تأیید شوند.

## 9. Insights & History
- Insights: فیلتر هفته/ماه/سال. بخش Execution (Completion, On-Time, Postponement, Discard, Expiration)، Strategic (تعهدها، follow-through، رکود، Q2→Q1). نمایش numerator/denominator و توضیح دوره؛ بدون مخرج معتبر درصد نمایش داده نشود. هیچ Overall Score، Streak یا آمار ساختگی. Checklist Note در آمار نیست. فرمول‌ها و تعریف بازه پیش از پیاده‌سازی تصویب و unit test شوند.
- History: رویدادهای زمان‌دار مرتب نزولی، گروه‌بندی روزها، فیلتر status/event و بازه پیشنهادی؛ بازکردن Task در صورت موجود بودن، نمایش وضعیت قدیم/جدید. Completed، Discarded و Expired قابل مشاهده؛ حذف دائمی و بازگشایی طبق سیاست نهایی. برای تغییرات وضعیت/تاریخ/واگذاری و Quadrant تاریخچه ثبت شود. تاریخچه مستقل از ظاهر Completed در Active است.

## 10. Settings

### 10.1 Appearance — صفحه اختصاصی و پیش‌نمایش
- Theme mode: System, Light, Dark, Custom. پیشنهاد Custom دارای پالت مستقل روشن/تاریک یا انتخاب یکی؛ رفتار در تغییر سیستم هنوز باز است.
- Fonts: Vazirmatn پیشنهادی، System، سایر فونت‌های دارای مجوز و بسته‌بندی آفلاین. Font scale Small/Normal/Large/Extra Large/Custom، وزن قلم، اندازه مستقل عنوان و توضیح Task، عنوان و بدنه Note، line height Note. Android font scaling حفظ شود. پیش‌نمایش عنوان، متن فارسی/لاتین، Note و Task نمونه.
- Colors: app background، card/surface، primary/secondary text، accent و secondary، top/bottom navigation، icon/outline، Q1–Q4، palette Notes. انتخاب پالت و رنگ سفارشی پیشنهادی HEX/RGB، بررسی contrast و پیش‌نمایش هر نقش. در حالت Dark رنگ متن ثابت مشکی نباشد. رنگ Note از semantic priority جداست.
- Cards: density Compact/Normal/Comfortable، گوشه و حاشیه با بازه محدود. Completed: Faded، Strike-through، Both، Hidden؛ تنظیم فقط presentation، نه تغییر داده.
- پیشنهاد interaction: تغییرها پیش‌نمایش زنده، Apply و Cancel برای مجموعه تغییرات Custom؛ تنظیم ساده ذخیره فوری یا Apply طبق تصمیم UX واحد. Reset Appearance با تأیید، فقط preferences ظاهر، نه داده. در ترکیب ناخوانا هشدار و جلوگیری از ذخیره یا پیشنهاد اصلاح (نیازمند تأیید نهایی).
- مقادیر پایه پیشنهادی: typography body 16sp، secondary 14sp، title 20sp، spacing 4/8/12/16/24/32dp، radius 12dp، elevation کم. همه نقش‌ها در theme tokens؛ کنتراست در هر تم تست شود. بازه‌ها، فونت‌های نهایی و پالت دقیق Design System بعدی تعیین می‌شوند.

### 10.2 Today & Focus
- نمایش گروه‌های Today، تعداد Strategic Slots 0–3 (پیشنهاد 1)، threshold رکود 7/14/30/Off (پیشنهاد 14)، دسترسی Weekly Review. تعامل فیلترهای Today و سهمیه فعال باید روشن باشد.

### 10.3 Tasks & Lists / Notes
- Tasks: sort پیش‌فرض، Completed Style (میانبر Appearance)، رفتار تعویق/انقضا/Undo فقط موارد قابل تنظیم مصوب. Notes: Grid/List default، sort، اندازه preview، پالت، دسترسی Label/Archive/Trash. هیچ تنظیمی به‌صورت ضمنی داده Task یا Note را حذف نکند.

### 10.4 Calendar & Notifications
- Calendar: شمسی/میلادی، شروع هفته، Day/Week/Month default، تراکم، 12/24h؛ تغییر نمایش تاریخ نباید timestamp را تغییر دهد. تغییر شروع هفته و تعهدهای قبلی نیازمند سیاست.
- Notifications: global toggle، صدای سیستم/گزینه‌های مصوب، default reminder، deadline/follow-up toggles، وضعیت permission و exact alarm، بازکردن تنظیمات سیستم. خاموش‌کردن پیشنهادی schedule را لغو ولی Reminder data را نگه دارد؛ فعال‌کردن بازیابی موارد معتبر آینده. عدم permission با پیام واضح و عدم crash. restart و تغییر زمان reconcile؛ تضمین نامحدود زمان اعلان داده نشود.

### 10.5 Accessibility / About
- خوانایی و اندازه قلم/کنتراست، دسترسی TalkBack و زبان/فرمت تاریخ؛ زبان انگلیسی کامل نیازمند تصمیم scope. About: نسخه، مجوز فونت/وابستگی‌ها، حریم خصوصی و Local-first.

## 11. Backup & Restore
- Settings → Backup & Data. Export: توضیح داده‌های شامل (همه Tasks/Lists/Notes/links/labels/checklists/goals/projects/reminders/history/weekly focus/settings)، انتخاب رمزگذاری در صورت تأیید، Android File Picker، نتیجه موفق یا خطای قابل تکرار. بدون اینترنت. هیچ ارسال خودکار به cloud.
- Import: انتخاب فایل → validation کامل نسخه و روابط و رمز در صورت وجود → خلاصه داده قابل بازیابی → تأیید Replace/Merge طبق سیاست نهایی → عملیات با staging و rollback مناسب Room/DataStore → reschedule reminders → نمایش نتیجه. فایل نامعتبر/لغو هیچ تغییر داده پایدار ایجاد نکند. پیشنهاد Replace با backup قبلی؛ Merge هنوز تصمیم باز. هشدار درباره داده حساس و فایل رمزگذاری نشده.

## 12. معیار پذیرش سراسری و تست UX

| سناریو | نتیجه |
|---|---|
| Quick Capture آفلاین | یک Task در Inbox، عنوان اجباری |
| تنظیم Task از Inbox | PLANNED، همان ID؛ Quadrant مشتق |
| کار همزمان Q1/Overdue/Pinned | Today فقط یک Card، metadata صحیح |
| Weekly Focus با Q2 واجد شرایط | سهمیه فعال محقق در حد داده؛ بدون تسک جعلی |
| انتقال Task بین Lists | پروژه و اولویت و Status ثابت |
| Note مستقل با متن فارسی | ذخیره آفلاین، بعد از restart موجود |
| Checklist Note | تیک پایدار، بدون تغییر Insights/Today |
| Create Task from Note | اصل Note محفوظ، یک Task و پیوند، عدم تکثیر |
| ویرایش Reminder | لغو alarm قبلی و ثبت جدید؛ مجوز ناکافی مانع ذخیره نیست |
| تغییر تم، قلم و رنگ | تمام صفحات هماهنگ، بعد از restart محفوظ، بدون گم‌شدن ویرایش |
| RTL، font scaling و TalkBack | عملیات ضروری بدون clipping و رنگ صرف |
| Backup خراب | هیچ تغییر داده قبلی؛ خطای روشن |
| Back / Tab switch / process death | حفظ وضعیت لازم و داده‌های ذخیره‌شده؛ پیش‌نویس تا حد ممکن قابل بازیابی |

## 13. Decision gates (قبل از فاز مربوطه)

- Design System: نقش‌های رنگ، typography و spacing دقیق، فونت‌های همراه، محدوده custom font/radius، کنتراست و رفتار Apply/Cancel، Light/Dark Custom؛ تأیید وایرفریم و route map.
- Foundation: نام/Package ID، min/target SDK، ساختار DI و navigation، شناسه‌ها و migration، سیاست privacy و Auto Backup. نسخه‌های وابستگی با محیط واقعی بررسی شوند.
- Tasks/Lists: جدول transition، undo/expiry/postpone، دامنه sort دستی، ارتباط Quick Capture از List/Project و Goal مستقیم، تاریخ بدون ساعت و validation، default reminders.
- Notes: cardinality و FK links، حفظ draft و autosave، Trash retention، ترتیب pinned/archive، سیاست حذف دائمی، محدودیت متن و حجم داده.
- Today/Timeline: تعریف دقیق eligible و active، tie-break، تعارض فیلتر و Strategic Slots، timezone و week start، optional inclusion، رفتار delegated/expired/postponed، date change.
- Goals/Weekly Focus: enum و transitions، Next Action، تعریف activity، پایان هفته و تحقق تعهد، تقدم Impact و رابطه Goal/Project. ثبت زمان واقعی خارج از محدوده تا تصمیم جداگانه.
- Insights: فرمول‌ها، cohort/denominator، حداقل داده و تاریخچه. Backup: رمزگذاری DB/فایل، Merge/Replace، rollback، سیاست حذف، validation.

## 14. تحویل به Claude Code

این فایل را همراه V2 در docs/ نگه دارید. مرحله بعد طراحی Design System و وایرفریم دقیق پیش از Foundation است. Claude Code فقط فاز تأییدشده را اجرا کند؛ ابتدا موارد NEEDS DECISION وابسته را حل کند. هیچ AI، Sync، Account، recurring tasks، subtasks، attachments، widget یا همکاری چندکاربره را بدون تأیید اضافه نکند. برای هر صفحه: UI state، navigation، event handling، use case، repository، تست و معیار پذیرش مستند شود. هیچ منطق محصولی در Composable، هیچ DAO مستقیم در UI، و هیچ destructive migration برای داده کاربر.
