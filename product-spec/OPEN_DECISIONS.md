# Karam — Open Decisions & Proposed Defaults

این فایل تفاوت بین تصمیم‌های اعلام‌شده مالک، پیشنهادهای طراحی و مواردی را که هنوز نباید حدس زده شوند مشخص می‌کند.

## A. تصمیم‌های تأییدشده مالک
- نام اپ: **Karam / کارم**
- مخزن GitHub عمومی است: `https://github.com/hutoto-147/Karam`
- نسخه نهایی باید تنظیمات کامل Theme و Color داشته باشد.
- مشخصات محصول پایه: Android Native، Kotlin، Jetpack Compose، Local-first و Offline.

## B. پیش‌فرض‌های پیشنهادی (نیازمند تأیید مالک)
این موارد برای کامل‌کردن طراحی پیشنهاد شده‌اند؛ آن‌ها را تصمیم قطعی مالک تلقی نکنید.

| موضوع | پیشنهاد |
|---|---|
| Minimum SDK | API 26 / Android 8.0 |
| Target SDK | آخرین SDK پایدار و سازگار هنگام Build؛ مقدار دقیق در Gradle تثبیت شود |
| Package ID | اگر مخزن از قبل Package ID ندارد: `com.hutoto147.karam`؛ در غیر این صورت مقدار موجود حفظ شود |
| فونت فارسی | Vazirmatn با مجوز مناسب و فایل فونت داخل اپ |
| تم پیش‌فرض | System |
| پالت پیش‌فرض | Karam Indigo |
| Bottom Navigation | Today، Tasks، Matrix، Goals، More |
| دسترسی Inbox | تب/فیلتر در Tasks و میانبر ثبت سریع در Today |
| Undo | ۵ ثانیه؛ بازگشت به وضعیت و فیلدهای قبلی |
| Strategic Slots Per Day | ۱ |
| Stagnation threshold | ۱۴ روز |
| Search scope | عنوان + Note + نام Project |
| Completed style | Faded + Strike-through |
| تعداد Reminder برای هر Task | چند Reminder؛ مطابق مدل داده یک‌به‌چند |
| Expiration | Ask User؛ انقضای خودکار بدون تأیید انجام نشود |
| حذف Goal/Project | حذف آبشاری انجام نشود؛ ابتدا Archive یا Detach امن بررسی شود |
| Matrix در Tablet | پیشنهاد 2×2 در عرض کافی، با حفظ دسترسی‌پذیری |
| Custom theme contrast | هشدار + پیشنهاد Auto-adjust؛ تغییر رنگ بدون اطلاع انجام نشود |

## C. مواردی که پیش از پیاده‌سازی مربوطه باید تعیین تکلیف شوند
1. آیا Postpone حتماً به تاریخ/زمان جدید نیاز دارد؟
2. Task چه زمانی از POSTPONED به PLANNED برگردد؟
3. قبل از Discard تأیید گرفته شود؟
4. مدت Undo و رفتار دقیق آن در نسخه نهایی چیست؟
5. Expiration فقط با پرسش از کاربر اجرا شود یا امکان Auto Expire هم باشد؟
6. الگوریتم Progress Goal چیست؟
7. تعریف دقیق Activity برای Stagnation Warning چیست؟
8. Next Action فیلد مستقل باشد یا Task انتخاب‌شده بعدی در Project؟
9. محل دقیق Weekly Review و History در Navigation چیست؟
10. رفتار Merge یا Replace در Import Backup چیست؟
11. Backup و دیتابیس رمزگذاری شوند؟ اگر بله، روش مدیریت کلید/عبارت عبور چیست؟
12. قواعد نهایی اعتبارسنجی Planned، Deadline و Expires چیست؟
13. در صورت خاموش‌شدن اعلان کلی، Alarmهای قبلی Cancel شوند یا فقط متوقف و بعداً بازسازی شوند؟
14. فونت‌های قابل انتخاب نهایی چه باشند؟
15. مقدار دقیق SDK و Package ID پس از بررسی مخزن چیست؟

## D. قاعده اجرا
- موارد بخش A قطعی هستند.
- موارد بخش B فقط پیش‌فرض پیشنهادی‌اند.
- موارد بخش C نباید با حدس پیاده‌سازی شوند.
- پیش از تغییر Schema یا رفتار داده‌های موجود، وضعیت واقعی مخزن و دیتابیس بررسی شود.
