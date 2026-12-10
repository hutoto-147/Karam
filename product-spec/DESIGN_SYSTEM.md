# Karam — Design System & Appearance
نسخه: Final handoff draft

## 1. شخصیت بصری
Karam باید آرام، مینیمال، حرفه‌ای و قابل استفاده روزانه باشد. ظاهر نباید شلوغ، کودکانه یا Gamified باشد. رنگ برای انتقال معنا استفاده شود، اما هیچ وضعیت مهمی فقط با رنگ نشان داده نشود.

## 2. نام و هویت
- Product name: `Karam`
- Persian display name: `کارم`
- Wordmark: Karam
- نام اپ در Launcher و صفحه About: کارم (Karam)

## 3. Theme Modes
در Settings → Appearance:
- System: پیروی از تم سیستم
- Light: تم روشن
- Dark: تم تاریک
- Custom: تم سفارشی با پالت انتخابی و امکان تغییر رنگ‌های اصلی

انتخاب Theme و Palette در DataStore ذخیره شود و پس از Restart باقی بماند.

## 4. پالت‌های آماده
چهار پالت اولیه پیشنهادی:
1. Karam Indigo — پیش‌فرض؛ حرفه‌ای و آرام
2. Ocean — آبی-فیروزه‌ای
3. Forest — سبز
4. Warm — آجری/گرم

رنگ‌های پس‌زمینه و متن بر اساس Light/Dark انتخاب می‌شوند؛ رنگ Accent با انتخاب Palette عوض می‌شود. مقادیر کامل در `theme_tokens.json` قرار دارد.

## 5. Semantic Colors — Eisenhower
رنگ‌های معنایی اولیه:
- Q1: خانواده قرمز
- Q2: خانواده نارنجی
- Q3: خانواده زرد/کهربایی
- Q4: خانواده خنثی/خاکستری

رنگ هر Quadrant از Appearance قابل تغییر است. هر بخش باید Label و توضیح متنی هم داشته باشد:
- Q1 — مهم و فوری
- Q2 — مهم و غیرفوری
- Q3 — غیرمهم و فوری
- Q4 — غیرمهم و غیرفوری

## 6. Custom Colors
کاربر بتواند این موارد را جداگانه تغییر دهد:
- Text Color
- Background
- Card / Surface Background
- Accent Color
- Q1 Color
- Q2 Color
- Q3 Color
- Q4 Color

ورودی رنگ باید Color Picker و ورودی HEX داشته باشد. Preview زنده قبل از ذخیره نشان داده شود. دکمه Reset to Default وجود داشته باشد.

### Accessibility Guard
اگر Text و Background کنتراست کافی نداشته باشند:
- هشدار واضح نمایش داده شود.
- گزینه Auto-adjust برای اصلاح کنتراست ارائه شود.
- رنگ انتخابی کاربر بدون اطلاع او بی‌صدا تغییر نکند.
- نسبت کنتراست پیشنهادی: حداقل 4.5:1 برای متن عادی و 3:1 برای متن بزرگ/اجزای گرافیکی مهم.

## 7. Typography
پیشنهاد پیش‌فرض:
- Persian font: Vazirmatn
- Fallback: Noto Sans Arabic / system sans-serif
- Font size modes: Small، Normal، Large، Very Large
- تمام اندازه‌ها با `sp` تعریف شوند و Android Font Scaling را رعایت کنند.

مقیاس پایه پیشنهادی:
- Caption: 12sp
- Body Small: 14sp
- Body: 16sp
- Body Large: 18sp
- Title: 20sp
- Headline: 24sp
- Display: 28sp

این مقیاس باید با Dynamic Font Scaling تست شود؛ هیچ عنوان یا دکمه مهمی نباید Clip شود.

## 8. Spacing Tokens
مقیاس 4dp:
`4, 8, 12, 16, 20, 24, 32, 40, 48`

- صفحه موبایل: padding افقی 16dp
- فاصله استاندارد بین بخش‌ها: 24dp
- فاصله داخل Card: 16dp
- فاصله بین کنترل‌های فرم: 12dp
- Touch target حداقل 48dp

## 9. Shape, Cards & Elevation
پیشنهاد اولیه:
- Task Card radius: 16dp
- Standard Button radius: 12dp
- Input radius: 12dp
- Dialog radius: 20dp
- Chip: pill
- Elevation: کم؛ مرزبندی ظریف به سایه سنگین ترجیح دارد.
- Card border: از Outline کم‌رنگ استفاده شود.

## 10. Task Card Variants
حداقل Variantها:
- Normal
- Q1 / Q2 / Q3 / Q4
- Strategic
- Delegated
- Overdue
- Completed

در صورت نیاز:
- Checkbox
- Title
- Quadrant indicator
- Planned time
- Deadline
- Strategic indicator
- Delegation indicator
- Pin

در حالت Compact اطلاعات ثانویه کمتر و در حالت Comfortable فاصله‌ها بیشتر شوند.

## 11. Density
- Compact
- Normal
- Comfortable

پیشنهاد فاصله عمودی:
- Compact: 8dp
- Normal: 12dp
- Comfortable: 16dp

## 12. Completed Style
گزینه‌ها:
- Faded
- Strike-through
- Faded + Strike-through
- Hidden

پیش‌فرض پیشنهادی: Faded + Strike-through.

## 13. Buttons & Controls
- Primary: Filled با رنگ Accent
- Secondary: Tonal یا Outlined
- Destructive: رنگ معنایی قرمز و متن روشن
- Inline Action: بدون سطح سنگین
- Task Checkbox: حداقل 48dp touch target
- انتخاب Importance/Urgency: دو گزینه روشن و قابل فهم، نه انتخاب مستقیم Q1-Q4
- Impact و Horizon: Segmented Control یا Choice Chips
- تاریخ و زمان: Picker بومی/سازگار با RTL

## 14. Settings Screen Structure
Settings:
1. Appearance
   - Theme Mode
   - Color Palette
   - Custom Colors
   - Font Family
   - Font Size
   - Task Density
   - Completed Style
2. Today / Focus
   - گروه‌های قابل نمایش
   - Strategic Slots Per Day
3. Timeline
   - نمای پیش‌فرض Day / Week / Month
4. Notifications
   - اعلان کلی
   - صدای اعلان
   - Reminder پیش‌فرض
   - Deadline Notifications
   - Delegated Follow-up Notifications
5. Task Behavior
   - رفتار Completion و Undo
   - رفتار Postpone / Expiration پس از تصمیم مالک
6. Backup & Data
   - Export
   - Import
   - Restore policy

## 15. RTL و Responsive
- Layout اصلی موبایل Portrait باشد.
- تمام ترتیب‌ها و آیکون‌های جهت‌دار RTL را رعایت کنند.
- Landscape قابل استفاده باقی بماند.
- Tablet حداقل Responsive باشد؛ Split View و Sidebar اختصاصی تا زمان تأیید مالک اضافه نشود.
- در صفحه Matrix، رنگ همراه متن و عنوان Quadrant باشد.

## 16. Design Tokens
مرجع رنگ‌ها و مقادیر اولیه در `theme_tokens.json` است. هیچ رنگی در Composableها به‌صورت پراکنده Hard-code نشود؛ همه از Theme/ColorScheme خوانده شوند.
