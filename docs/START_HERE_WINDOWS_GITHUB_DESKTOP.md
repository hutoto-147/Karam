# راهنمای شروع Focus Task در Windows 11

این راهنما برای شروع از صفر نوشته شده است. در این روش Android Studio، Android SDK، JDK و Gradle روی رایانه نصب نمی‌شوند.

## پیش‌نیازها

- حساب GitHub (رایگان کافی است)
- Windows 11
- مرورگر وب
- GitHub Desktop
- فایل ZIP پروژه V2.4.2

## A. نصب GitHub Desktop

1. به https://desktop.github.com بروید.
2. نسخه Windows را دانلود و نصب کنید.
3. برنامه را باز کنید.
4. گزینه Sign in to GitHub.com را بزنید.
5. در مرورگر وارد حساب GitHub شوید و دسترسی GitHub Desktop را تأیید کنید.
6. به GitHub Desktop برگردید.

## B. آماده‌سازی فایل‌ها

1. ZIP نسخه V2.4.2 را دانلود کنید.
2. در File Explorer روی فایل ZIP راست‌کلیک کنید.
3. Extract All را انتخاب کنید.
4. مسیر استخراج را به خاطر بسپارید.
5. وارد پوشه استخراج‌شده شوید؛ باید README.md، CLAUDE.md، app، docs، gradle و .github را ببینید.

## C. ساخت مخزن محلی

1. در GitHub Desktop از منوی File گزینه New repository را بزنید.
2. Name را `focus-task` بگذارید.
3. Local path را یک پوشه والد مثل `Documents\GitHub` انتخاب کنید.
4. Git ignore را `None` انتخاب کنید.
5. License را `None` بگذارید.
6. گزینه Initialize this repository with a README را خاموش بگذارید.
7. Create repository را بزنید.

## D. کپی سورس به مخزن

1. در GitHub Desktop از Repository گزینه Show in Explorer را بزنید تا پوشه مخزن باز شود.
2. در پنجره دیگری پوشه استخراج‌شده ZIP را باز کنید.
3. همه محتویات داخل پوشه استخراج‌شده را انتخاب و Copy کنید؛ خود پوشه والد یا فایل ZIP را کپی نکنید.
4. در پوشه مخزن `focus-task` Paste کنید.
5. اگر Windows پرسید فایل‌ها جایگزین شوند، در مخزن تازه نباید فایل هم‌نامی وجود داشته باشد؛ اگر چنین پیامی دیدید، قبل از تأیید بررسی کنید که پوشه درست را باز کرده‌اید.
6. پوشه `.github` را بررسی کنید. داخل آن باید `workflows` و سپس `android-ci.yml` باشد.
7. پوشه `.git` که GitHub Desktop ساخته است نباید حذف شود.

## E. Commit و انتشار خصوصی

1. به GitHub Desktop برگردید و تب Changes را باز کنید.
2. باید فایل‌های پروژه در فهرست تغییرات دیده شوند.
3. Summary را `Add Focus Task foundation V2.4.2` وارد کنید.
4. Commit to main را بزنید.
5. Publish repository را انتخاب کنید.
6. گزینه Keep this code private را حتماً فعال کنید.
7. Publish repository را بزنید.

## F. بررسی GitHub

1. در GitHub Desktop روی View on GitHub کلیک کنید.
2. صفحه مخزن را بررسی کنید.
3. وجود پوشه `.github/workflows` و فایل `android-ci.yml` ضروری است.
4. وجود پوشه `app` و `docs` و فایل `CLAUDE.md` را هم بررسی کنید.

## G. اجرای CI و گرفتن APK

1. در صفحه مخزن، Actions را باز کنید.
2. اگر درخواست Enable Actions نمایش داده شد، آن را فعال کنید.
3. Push به main باید Workflow را اجرا کرده باشد.
4. اگر اجرا نشده، Workflow `Android CI - Foundation Preview` را از ستون سمت چپ انتخاب کنید.
5. Run workflow را بزنید و Branch برابر main را انتخاب کنید.
6. اجرای Workflow را باز کنید و صبر کنید تا پایان یابد.
7. اگر سبز شد، Artifactهای `focus-task-preview-apk` و `gradle-wrapper` را دانلود کنید.
8. اگر قرمز شد، نام Step و متن خطا را بفرستید؛ تا رفع خطا مرحله بعدی را انجام ندهید.

## H. ثبت Wrapper رسمی

1. ZIP مربوط به `gradle-wrapper` را Extract کنید.
2. `gradlew` و `gradlew.bat` را در ریشه مخزن قرار دهید.
3. فایل‌های `gradle-wrapper.jar` و `gradle-wrapper.properties` را در `gradle/wrapper/` قرار دهید.
4. در GitHub Desktop چهار فایل جدید را Commit کنید.
5. Push origin را بزنید.
6. CI دوباره اجرا می‌شود و از Wrapper ثبت‌شده استفاده می‌کند.

## I. نصب روی گوشی

APK فقط برای Android است، نه iPhone. Artifact `focus-task-preview-apk` را Extract کنید و `app-debug.apk` را روی گوشی Android نصب کنید. این نسخه پیش‌نمایش است و هنوز تسک و یادداشت واقعی ذخیره نمی‌کند.
