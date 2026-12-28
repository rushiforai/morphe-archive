<div align="center">

[English](README.md) · **فارسی** · [中文](README.zh.md)

![بنر Arcgon](assets/banner.png)

# 🐉 Arcgon

### رابط دنج Arc، قلب Gecko ✨

*افزونه‌های واقعی فایرفاکس، نوار تب، پاپ‌آپ شناور و تنظیمات اختصاصی هر سایت، داخل همون رابط Arc Search که عاشقش شدیم.*

![نمایش](assets/showcase.gif)

</div>

---

## 🌙 Arcgon چیه؟

Arc Search رابط خیلی خوشگلی داشت ولی موتورش خواب‌آلود بود. Arcgon همون ظاهر دنج Arc رو نگه می‌داره و موتور تب‌ها رو با **Gecko/GeckoView** (موتور فایرفاکس) عوض می‌کنه. 🦊💜

این ریپو خونه عمومی و سورس‌محور پچ‌های Morphe هست. نسخه خودت از Arc Search رو میاری و Morphe روی دستگاه خودت پچش می‌کنه. هیچ کد Arc، APK آماده یا کلید امضایی اینجا پخش نمی‌شه. 🐉✨

## 🧸 Arcgon در برابر Arc Search اصلی

| | 🌐 Arc Search اصلی | 🐉 Arcgon |
|---|---|---|
| **موتور** | Chromium WebView | **Gecko / GeckoView 162** 🦊 |
| **افزونه‌ها** | ❌ نداره | ✅ افزونه واقعی فایرفاکس با تأیید نصب |
| **تب استریپ** | ❌ | ✅ بالا یا پایین، گرد یا تخت، مخفی‌شونده |
| **پاپ‌آپ** | مسدود یا تب جدید | ✅ پنجره شناور با بستن و تمام‌صفحه |
| **تایم‌زون** | فقط سیستم | ✅ سراسری و برای هر سایت، جست‌وجو و پین و خودکار از IP |
| **ویدیو** | تمام‌صفحه ساده | ✅ تمام‌صفحه واقعی |
| **AI** | بک‌اند Arc (رفته 💤) | ✅ ارائه‌دهنده و کلید خودت |
| **پکیج** | `company.thebrowser.arc` | `company.thebrowser.arc.gecko.morphe`، کنار نسخه اصلی |

## 📸 اسکرین‌شات‌ها

<div align="center">

<img src="assets/screenshots/splash.png" width="240" alt="اسپلش Arcgon">
<img src="assets/screenshots/gecko-engine.png" width="240" alt="موتور Gecko">
<img src="assets/screenshots/settings.png" width="240" alt="تنظیمات Arcgon">

</div>

## 📦 سازگاری

- Arc Search نسخه **1.12.11**، فقط arm64-v8a، اندروید ۱۰ به بالا
- کنار Arc Search نصب می‌شه و به اپ و دیتای اصلی دست نمی‌زنه 🤍

## 🚀 چطور Arc Search رو با Morphe پچ کنیم (راهنمای کامل)

Arcgon یه APK آماده نیست. نسخه خودت از Arc Search رو با Morphe روی دستگاه خودت پچ می‌کنی، از اول تا آخر اینجوری 🐉

### ۰. چی لازم داری

- 📱 گوشی اندرویدی **arm64-v8a**، اندروید ۱۰ یا بالاتر
- 🌐 **Arc Search 1.12.11** (`company.thebrowser.arc`)، فقط همین نسخه. Arc Search دیگه ادامه نداره و از Google Play حذف شده، پس اگه نصبش نداری می‌تونی همین نسخه رو از [APKCUBE](https://apkcube.com/arc-search-find-it-faster/company.thebrowser.arc/download) بگیری. قبل دانلود چک کن نسخه‌اش **1.12.11** باشه؛ نسخه‌های دیگه پچ نمی‌شن. (ما خودمون APK آرک رو میزبانی نمی‌کنیم، اپ مال The Browser Company هست.)
- 🛠️ [Morphe Manager](https://morphe.software) روی گوشی، **یا** Morphe Desktop روی کامپیوتر (اگه رم گوشیت کمه امن‌تره، پچ کردن یه اپ حدود ۱۱۷ مگی روی گوشی ممکنه حافظه کم بیاره)
- 💾 چند صد مگ فضای خالی برای فرایند پچ

### ۱. Morphe Manager رو نصب کن

[Morphe Manager](https://morphe.software) رو دانلود و نصب کن 📲 اگه اندروید پرسید، اجازه نصب اپ‌های ناشناس رو بهش بده، آخر کار برای نصب Arcgon پچ‌شده لازمش داره.

### ۲. Arcgon رو به‌عنوان منبع پچ اضافه کن

با یه تپ: [**➕ Add Arcgon to Morphe**](https://morphe.software/add-source?github=Daaarlis/Arcgon-Morphe&name=Arcgon)

یا دستی توی Morphe Manager: **Sources → +** و این ریپو رو اضافه کن (`Daaarlis/Arcgon-Morphe`). راه سوم: باندل `.mpp` رو از **Releases** همین ریپو دانلود کن و به‌عنوان منبع محلی اضافه‌اش کن.

> ⚠️ اگه بعداً Arc Search توی لیست اپ‌ها نیومد، منبع Arcgon رو حذف کن و با لینک یک‌تپی دوباره اضافه‌اش کن؛ منبع قدیمی یا نصفه ممکنه بی‌سروصدا هیچ پچی نداشته باشه.

### ۳. Arc Search 1.12.11 رو آماده کن

- **از قبل نصبه؟** عالیه، Morphe می‌تونه همون اپ نصب‌شده رو با همه اسپلیت‌هاش پچ کنه. فقط مطمئن شو نسخه‌اش **1.12.11** هست (Settings → Apps → Arc Search).
- **نصب نیست؟** APK نسخه 1.12.11 رو از [APKCUBE](https://apkcube.com/arc-search-find-it-faster/company.thebrowser.arc/download) دانلود کن و فایلش رو نگه دار؛ قدم بعدی توی Morphe انتخابش می‌کنی. لازم نیست اول Arc اصلی رو نصب کنی.

### ۴. پچش کن ✨

1. Morphe Manager رو باز کن و **Arc Search** رو از لیست اپ‌ها انتخاب کن (یا فایل APKای که دانلود کردی رو انتخاب کن).
2. مطمئن شو نسخه‌ای که نشون می‌ده **1.12.11** هست.
3. هر **سه** پچ Arcgon رو انتخاب کن، با هم کار می‌کنن:
   - **Arcgon Gecko engine**
   - **Arcgon resources**
   - **Arcgon native libraries**
4. روی **Patch** بزن و صبر کن. یکم طول می‌کشه و باندل بزرگه (حدود ۹۹ مگ، چون کل موتور Gecko توشه)، اپ رو باز نگه دار و صفحه رو روشن.

**روی کامپیوتر:** Morphe Desktop رو باز کن، همون منبع Arcgon رو اضافه کن (یا `.mpp` رو از Releases بگیر)، APK نسخه Arc Search 1.12.11 رو انتخاب کن، همون سه پچ رو بزن، پچ کن، بعد نتیجه رو بیار روی گوشی و نصبش کن.

### ۵. Arcgon رو نصب کن

وقتی پچ تموم شد روی **Install** بزن. Arcgon با اسم **Arcgon Morphe** (`company.thebrowser.arc.gecko.morphe`) **کنار** Arc Search اصلی نصب می‌شه، به اپ اصلی و دیتاش دست نمی‌زنه و هر کدوم رو خواستی جدا حذف می‌کنی. نه تداخل امضا داره نه لازم چیزی رو اول پاک کنی 🤍

### ۶. اولین اجرا 🐉

Arcgon Morphe رو باز کن و لذت ببر: از بخش Extensions، uBlock Origin یا Dark Reader نصب کن (هر نصب تأیید می‌خواد)، تب استریپ رو توی تنظیمات امتحان کن، روی یه لینک لانگ‌پرس کن برای *Open in Pop-up*، و اگه Summarize / Browse for Me رو می‌خوای کلید ارائه‌دهنده AI خودت رو بذار.

### 🩹 رفع اشکال

- **Arc Search توی لیست Morphe نیست** ← منبع Arcgon رو حذف کن و با لینک یک‌تپی قدم ۲ دوباره اضافه‌اش کن.
- **پچ خطا می‌ده / اپ سازگار نیست** ← Arc Search تو نسخه 1.12.11 arm64 نیست. نسخه و معماری رو چک کن، فقط همون پشتیبانی می‌شه.
- **پچ کرش می‌کنه یا حافظه کم میاره** ← به‌جاش از Morphe Desktop روی کامپیوتر استفاده کن؛ همون باندل، همون نتیجه.
- **نصب بلاک شده** ← توی تنظیمات اندروید به Morphe Manager اجازه نصب اپ ناشناس بده و دوباره نصب کن.
- **بعد آپدیت باندل یه چیزی عجیبه** ← از یه Arc Search 1.12.11 تمیز دوباره پچ کن؛ Arcgon پچ‌شده رو دوباره پچ نکن.

## 💌 لایسنس

سورس پچ‌ها: **GPL-3.0**. Arc Search مال The Browser Company هست و این پروژه وابسته بهش نیست. Gecko/GeckoView مال Mozilla با MPL-2.0 هست.

<div align="center">

*🌙 ساخته‌شده با عشق، ستاره و یه دم اژدهای کوچولو 🐉*

</div>
