<div dir="rtl">

[English](README.md) | **فارسی**

# پچ‌های JumpJump VPN (مورفی)

مجموعه پچ ماژولار برای **JumpJump VPN نسخه 3.6.5** (`app.jumpjumpvpn.jumpjumpvpn`، معماری `arm64-v8a`)، ساخته‌شده برای [Morphe Manager](https://morphe.software).

> مخزن مستقل و کامیونیتی توسعه‌داده‌شده توسط **NaxonM** — بدون وابستگی به تیم رسمی Morphe. جزئیات بیشتر در [NOTICE](NOTICE) و [LICENSE](LICENSE).

## افزودن به Morphe Manager

روی دکمه زیر بزنید یا آدرس `https://github.com/NaxonM/morphe-jumpjump-patches` را به‌صورت دستی در Morphe Manager اضافه کنید:

<p align="right">
  <a href="https://morphe.software/add-source?github=NaxonM/morphe-jumpjump-patches">
    <img src=".github/assets/add-to-morphe.svg" alt="افزودن به Morphe" height="48">
  </a>
</p>

## دانلود نسخه اصلی برنامه

نسخه **JumpJumpVPN 3.6.5** (`app.jumpjumpvpn.jumpjumpvpn`، بسته یونیورسال `.apkm`، کد نسخه `365`، اندروید 7.0 و بالاتر) را از APKMirror دانلود کنید:

- [دانلود JumpJumpVPN: Fast & Secure 3.6.5 از APKMirror](https://www.apkmirror.com/apk/soon-bodywerkz/jumpjumpvpn-fast-secure-vpn/jumpjumpvpn-fast-secure-3-6-5-release/)

> نکته: دکمه دانلود خودکار در Morphe Manager لینک را از طریق `api.morphe.software/v2/web-search` پیدا می‌کند و بسته پچ نمی‌تواند آن آدرس را مستقیماً تغییر دهد. اگر لینک خودکار به صفحه اشتباهی در APKMirror رفت، مستقیم از لینک بالا استفاده کنید.

## ویژگی‌های شاخص

- **پنجره اطلاعات ماد و بررسی آپدیت**: نمایش پنجره متمرکز و هماهنگ با طراحی JumpJump هنگام اجرا (پشتیبانی کامل RTL فارسی و عربی با سازگاری اندروید ۱۲ و ۱۳+، به‌همراه انگلیسی، روسی، ترکی و چینی) همراه با بررسی خودکار نسخه جدید از GitHub Releases و باز کردن مستقیم **Morphe Manager**.
- **نشانگر `MOD` اختصاصی صفحه اصلی**: فقط در صفحه اصلی کنار آیکون Split Tunneling ظاهر می‌شود (تشخیص صفحه با `PixelCopy` روی `FlutterSurfaceView`) و هنگام انتشار نسخه جدید پچ، سبز رنگ می‌شود. همچنین شورت‌کات‌های پویا (**Mod Info** و **GitHub Repo**) روی آیکون برنامه در لانچر اضافه شده‌اند.
- **رفع خطای کاذب اولین اجرا**: رفع باگ `sawEndTimeKey` در `isVpnUnexpectedlyDisconnected` (`XvpnCorePlugin$m1`) که پیش‌تر باعث نمایش دیالوگ خطای کاذب `oops / network fluctuations` پس از نصب تازه می‌شد.
- **بهینه‌سازی ویژه کاربران ایران**: بایپس خودکار ۴۸ اپلیکیشن ایرانی، مسیریابی مستقیم دامنه‌ها و IPهای ایران (`.ir`، `geosite:ir`، `geoip:ir`) با قوانین سبک‌شده `Chocolate4U/Iran-v2ray-rules`، مسدودسازی تبلیغات (`geosite:ads`)، تنظیم DNS دلخواه درون تانل و بایپس شبکه محلی (LAN).

## فهرست پچ‌ها (۱۵ پچ)

| پچ | هدف | پیش‌فرض | توضیحات |
|---|---|---|---|
| **Verify bypass & no timeout** | `3.6.5` (`libgojni.so`) | فعال | بازگرداندن خلاصه امضای اصلی Play Store درون `libgojni.so` (رفع خطای سرور/52004)، حذف محدودیت قطع اتصال ۹۰ دقیقه‌ای، و غیرفعال‌سازی تلمتری Go، `pprof` و Prometheus. |
| **Unlock features & strip prompts** | `3.6.5` | فعال | بازنویسی پاسخ‌های API برای حذف بنرهای VIP، پیام‌های دعوت، تبلیغات و آپدیت اجباری؛ باز کردن Split Tunneling؛ حذف محدودیت زمان اتصال صرفاً در `queryVpnEndTime`؛ و غیرفعال‌سازی تایمرهای امتیازدهی و لاگ‌های دیسک. |
| **Remove ads & telemetry** | `3.6.5` | فعال | حذف کامپوننت‌ها و مجوزهای تبلیغاتی، پرداخت، Age Signals و آنالیتیکس از مانیفست (شامل رجیسترارهای Firebase Sessions/DataTransport)؛ جعل شناسه‌های دستگاه؛ غیرفعال‌سازی AppMetrica، Play Integrity، DataTransport، Firebase و Tencent Beacon؛ حذف ثبت پلاگین‌های مرده از `GeneratedPluginRegistrant`؛ و حذف فایل‌ها، کتابخانه‌های بلااستفاده PAG و بیش از ۵۷.۹ هزار کلاس مرده تبلیغات/مدیا/Compose/Billing (فقط ~۲۵ هزار کلاس باقی می‌ماند؛ ~۳۲ مگابایت کاهش کل حجم APK). |
| **Skip onboarding screens** | `3.6.5` | فعال | مقداردهی اولیه تنظیمات در اولین اجرا برای عبور مستقیم از صفحات انتخاب زبان و رضایت‌نامه جمع‌آوری داده و ورود مستقیم به صفحه اصلی. |
| **Preset Iran bypass list** | `3.6.5` | فعال | تنظیم پیش‌فرض Split Tunneling روی حالت `Bypass VPN` با ۴۸ اپلیکیشن ایرانی منتخب (بانکی، پیام‌رسان، نقشه، تاکسی اینترنتی، فروشگاهی، استریمینگ، اپراتور و دولتی) در اولین اجرا. |
| **Bypass Iran domains & IPs** | `3.6.5` | فعال | جایگزینی `geoip.dat` و `geosite.dat` پیش‌فرض (~۲۷ مگابایت ← ۸.۳ مگابایت) با [Chocolate4U/Iran-v2ray-rules](https://github.com/Chocolate4U/Iran-v2ray-rules) (`geoip-lite` + `geosite`)، عبور مستقیم دامنه‌ها و IPهای ایران و شبکه خصوصی (`.ir`، `geosite:ir`، `geoip:ir`، `geoip:private`) و مسدودسازی تبلیغات (`geosite:ads` شامل PersianBlocker و AdGuard). |
| **Custom DNS & LAN bypass** | `3.6.5` | فعال | تنظیم DNS اصلی و جایگزین دلخواه درون تانل VPN (پیش‌فرض: AdGuard `94.140.14.14` و Cloudflare `1.1.1.1`)، علامت‌گذاری تانل به‌عنوان unmetered (اندروید ۱۰+)، بایپس ساب‌نت‌های شبکه محلی LAN (اندروید ۱۳+) و نام‌گذاری نشست به `JumpJump MOD`. |
| **Quick Settings tile** | `3.6.5` | فعال | افزودن کاشی سریع (Quick Settings) مونوکروم با نماد `J` (`JumpJump MOD`) که وضعیت واقعی VPN را نشان می‌دهد و حتی وقتی برنامه بسته است اتصال را برقرار یا قطع می‌کند. |
| **MOD version label** | `3.6.5` | فعال | افزودن پسوند `MOD` به نسخه گزارش‌شده توسط `PackageInfoPlugin` تا گوشه صفحه اصلی/تنظیمات و ردیف `Versions` به‌صورت `3.6.5 MOD` نمایش داده شود. |
| **Hide locked VIP servers** | `3.6.5` | فعال | فیلتر کردن گروه‌های سرور پولی VIP (`memberLevel > 0`) از لیست انتخاب سرور تا فقط ۱۳ گروه سرور رایگان قابل انتخاب نمایش داده شوند. |
| **Clean Home & Settings UI** | `3.6.5` (`libapp.so`) | فعال | پنهان کردن دکمه Mail در صفحه اصلی، حذف بخش `SECURITY` در تنظیمات و خلاصه‌سازی بخش `APP` به `Languages` و `Versions`. بخش `ACCOUNT` برای ورود با اکانت رایگان حفظ می‌شود. |
| **Mod info, changelog & updates** | `3.6.5` | فعال | نمایش پنجره متمرکز اطلاعات ماد هنگام اجرا، افزودن نشانگر `MOD` در صفحه اصلی، شورت‌کات‌های لانچر و بررسی خودکار نسخه جدید از GitHub Releases با باز کردن Morphe Manager. |
| **Custom package name** | `3.6.5` (`libgojni.so`) | فعال | تغییر نام پکیج برنامه (پیش‌فرض: `app.jumpjumpvpn.mod`) برای نصب هم‌زمان کنار نسخه اصلی با حفظ نام نمایشی `JumpJumpVPN`، به‌روزرسانی authorityها و intentها، و بازگرداندن نام پکیج اصلی در `libgojni.so` برای سازگاری با سرور. |
| **Custom app icon** | `3.6.5` | فعال | جایگزینی آیکون‌های کلاسیک، دایره‌ای و Adaptive لانچر با آیکون اختصاصی `J` سرمه‌ای درخشان. |
| **Hide Account section** | `3.6.5` (`libapp.so`) | غیرفعال | پنهان کردن اختیاری بخش `ACCOUNT` در تنظیمات درون `libapp.so`. اگر قصد ثبت‌نام یا ورود به اکانت رایگان را دارید این پچ را غیرفعال بگذارید. |

## بیلد محلی

نیازمند JDK 21 و Android SDK (فایل `local.properties` با مسیر `sdk.dir=...`) است:

</div>

```powershell
.\gradlew.bat generatePatchesList :patches:checkAndroidApi
```

<div dir="rtl">

خروجی شامل `patches/build/libs/patches-<version>.mpp` و `patches-list.json` خواهد بود که با D8 desugaring و AnimalSniffer روی Android API 26 اعتبارسنجی می‌شود.

## نکات فنی

- **قفل آفست‌های Native**: پچ‌های `Verify bypass & no timeout` (`libgojni.so`) و `Clean Home & Settings UI` (`libapp.so`) پیش از اعمال، بایت‌های اصلی را دقیق بررسی می‌کنند و مخصوص JumpJump VPN نسخه `3.6.5` (`arm64-v8a`) قفل شده‌اند.
- **انتشار خودکار**: ریلیزها به‌صورت خودکار از طریق `.github/workflows/release.yml` (`semantic-release`) مدیریت می‌شوند و فایل‌های `patches-bundle.json`، `patches-list.json`، `PATCHES.md` و `CHANGELOG.md` در هر نسخه به‌روز می‌شوند.

## مجوز

تحت مجوز [GNU General Public License v3.0](LICENSE) منتشر شده است.

</div>
