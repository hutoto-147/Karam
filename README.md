# Focus Task — Foundation Preview 0.1.0 (V2.4.2)

این بسته، اسکلت آزمایشی پروژه است؛ محصول کامل نیست و هنوز کامپایل موفق آن در GitHub Actions تأیید نشده است.

## روش کار پروژه

- سیستم‌عامل توسعه: Windows 11
- IDE اجباری: ندارد؛ Android Studio لازم نیست.
- مدیریت سورس: GitHub Desktop + GitHub Private Repository
- ساخت APK: GitHub Actions
- ابزار محلی لازم برای این مرحله: فقط GitHub Desktop و مرورگر
- JDK، Android SDK و Gradle روی کامپیوتر کاربر نصب نمی‌شوند؛ روی GitHub-hosted runner آماده می‌شوند.

## شروع سریع در Windows 11

1. GitHub Desktop را از https://desktop.github.com دانلود و نصب کنید.
2. GitHub Desktop را باز کنید و با حساب GitHub وارد شوید. اگر حساب ندارید، ابتدا در https://github.com/signup حساب بسازید.
3. فایل `Focus_Task_Foundation_V2_4_2.zip` را دانلود و در File Explorer روی آن راست‌کلیک کنید: `Extract All...`.
4. GitHub Desktop: `File > New repository...`
   - Name: `focus-task`
   - Local path: یک پوشه والد مانند `Documents\GitHub` را انتخاب کنید.
   - Git ignore: `None`
   - License: `None`
   - گزینه Initialize this repository with a README را فعال نکنید؛ بسته خودش README دارد.
   - روی `Create repository` کلیک کنید.
5. در File Explorer، وارد پوشه استخراج‌شده ZIP شوید. همه محتویات داخل آن را انتخاب و Copy کنید؛ خود فایل ZIP را کپی نکنید.
6. وارد پوشه محلی مخزن تازه‌ساخته‌شده شوید (GitHub Desktop: `Repository > Show in Explorer`) و محتویات را Paste کنید. پوشه `.git` را حذف یا جایگزین نکنید. پوشه `.github` و فایل `.github/workflows/android-ci.yml` باید منتقل شوند.
7. به GitHub Desktop برگردید. در تب `Changes` باید فایل‌های پروژه دیده شوند. در صورت ندیدن فایل‌ها، مطمئن شوید محتویات را در ریشه مخزن کپی کرده‌اید.
8. در کادر Summary بنویسید `Add Focus Task foundation V2.4.2` و روی `Commit to main` کلیک کنید.
9. روی `Publish repository` کلیک کنید. گزینه `Keep this code private` را حتماً فعال کنید و سپس Publish را بزنید.
10. صفحه مخزن را در GitHub باز کنید و وجود این مسیرها را بررسی کنید:
    - `.github/workflows/android-ci.yml`
    - `app/`
    - `docs/`
    - `CLAUDE.md`
    - `README.md`

## اجرای اولین ساخت APK

1. در صفحه مخزن GitHub، تب `Actions` را باز کنید.
2. اگر GitHub پیام فعال‌کردن Actions نشان داد، `Enable Actions` را انتخاب کنید.
3. چون Workflow با Push به شاخه `main` فعال می‌شود، احتمالاً ساخت خودکار شروع شده است. اگر شروع نشده:
   - در ستون سمت چپ `Android CI - Foundation Preview` را انتخاب کنید.
   - `Run workflow` را بزنید.
   - Branch را روی `main` بگذارید و اجرای Workflow را تأیید کنید.
4. روی اجرای جدید کلیک کنید و منتظر پایان کار بمانید.
5. در صورت موفقیت، در بخش `Artifacts` این موارد را دریافت کنید:
   - `focus-task-preview-apk`
   - `gradle-wrapper`
   - `test-lint-reports` (گزارش تست و Lint)

## بعد از اولین اجرا: ثبت Gradle Wrapper در مخزن

Workflow در اجرای اول، فایل‌های رسمی Gradle Wrapper را می‌سازد و Artifact جداگانه‌ای به نام `gradle-wrapper` می‌دهد.

1. Artifact `gradle-wrapper` را دانلود و Extract کنید.
2. این فایل‌ها را در ریشه مخزن و مسیرهای متناظرشان کپی کنید:
   - `gradlew` در ریشه
   - `gradlew.bat` در ریشه
   - `gradle/wrapper/gradle-wrapper.jar`
   - `gradle/wrapper/gradle-wrapper.properties`
3. در GitHub Desktop این چهار فایل جدید باید در `Changes` دیده شوند.
4. Commit با پیام `Add verified Gradle Wrapper` و سپس `Push origin` را انجام دهید.
5. Push باعث اجرای دوباره CI می‌شود. این بار باید از Wrapper ثبت‌شده در مخزن استفاده شود.

## دریافت و نصب APK

1. در اجرای موفق Workflow، Artifact `focus-task-preview-apk` را دانلود کنید.
2. ZIP آن را Extract کنید.
3. فایل `app-debug.apk` را پیدا کنید و به یک گوشی Android منتقل کنید.
4. فایل را روی گوشی باز کنید و در صورت درخواست، اجازه نصب برنامه از همان منبع (مثلاً Files) را فعال کنید.
5. اگر گوشی پیام ناسازگاری امضا داد و نسخه پیش‌نمایش قبلاً نصب بوده، این نسخه آزمایشی را حذف و دوباره نصب کنید. این پیش‌نمایش برای نگهداری داده واقعی نیست.

**مهم:** APK روی iPhone نصب نمی‌شود. برای تست نصب واقعی به گوشی Android نیاز دارید. می‌توانیم تست CI را روی GitHub ادامه دهیم، اما نصب APK روی آیفون ممکن نیست.

## تست دستی نسخه پیش‌نمایش

- برنامه را باز کنید و هر پنج تب را لمس کنید.
- وارد تنظیمات شوید.
- تم روشن، تاریک و مطابق سیستم را امتحان کنید.
- اندازه قلم را تغییر دهید و Apply را بزنید.
- برنامه را ببندید و دوباره باز کنید و ماندگاری تنظیمات را بررسی کنید.
- این نسخه هنوز CRUD واقعی برای تسک و یادداشت ندارد؛ داده واقعی وارد نکنید.

## اگر ساخت قرمز شد

1. در `Actions` روی اجرای قرمز کلیک کنید.
2. مرحله‌ای که با علامت قرمز مشخص شده را باز کنید.
3. نام Step و متن خطا را کپی کنید یا از همان صفحه اسکرین‌شات بفرستید.
4. فایل‌های کلید خصوصی، رمزها، Tokenها یا Secrets را ارسال نکنید.

تا وقتی این تست اولیه موفق نشده و شناسه نهایی برنامه و سیاست امضای نسخه پایدار مشخص نشده‌اند، وارد ساخت CRUD و نگهداری داده واقعی نمی‌شویم.

## امنیت و نسخه نهایی

- مخزن را Private نگه دارید.
- هیچ کلید امضا، رمز، Token یا فایل پشتیبان واقعی را در GitHub Commit نکنید.
- `applicationId` فعلی فقط `com.focustask.preview` و مخصوص پیش‌نمایش است.
- برای نسخه پایدار باید شناسه منحصربه‌فرد، کلید امضای متعلق به مالک، GitHub Secrets و افزایش `versionCode` تعیین شود.
- کلید امضا باید خارج از مخزن نگهداری و به‌صورت امن پشتیبان‌گیری شود.
- این بسته در محیط تولیدکننده کامپایل نشده است؛ فقط اجرای واقعی GitHub Actions نتیجه قطعی ساخت را مشخص می‌کند.
