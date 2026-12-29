# تغییرات نسخه‌ها

[English](CHANGELOG.md) · [راهنمای نصب](README.fa.md)

<div dir="rtl">

## ۱.۶.۰

- پشتیبانی از **JumpJump VPN نسخه 3.6.6** (کد نسخه `366`) در کنار نسخه **3.6.5** (`365`) اضافه شد.
- آفست‌های ثابت `libgojni.so` در پچ‌های **Verify bypass & no timeout** و **Custom package name** با حل پویای نمادها از طریق ELF و Go `.gopclntab` و اسکن الگوی `ProxyService.checkRunTimeRoutine` جایگزین شدند. باگ خرابی بیت‌مپ Go `GCData` (`9 → 1,117` بیت) با قرار دادن رشته‌های گواهی و نام پکیج به‌صورت inline بعد از `ret`/`bx lr` داخل `(*CertInfo).String` و `x_sdk/utils.getPackageName` برطرف شد؛ بخش‌های `.rodata`، `.data.rel.ro`، `.gopclntab`، `.noptrdata` و `.data` کاملاً دست‌نخورده می‌مانند (`gcdata bits: 9 → 9`).
- نام‌های مبهم‌شدهٔ ثابت در `vpn/service/h` در پچ‌های **Unlock features & strip prompts**، **Quick Settings tile**، **VPN status notification** و فراخوانی `stopVpn` به تشخیص پویا بر اساس امضای متد و رشته تبدیل شدند تا روی هر دو نسخه `3.6.5` و `3.6.6` کار کنند.
- پروفایل‌های تشخیص خودکار `libapp.so` برای هر دو نسخه `3.6.5` و `3.6.6` در پچ‌های **Clean Home & Settings UI** و **Hide Account section** اضافه شدند.
- توضیح پچ **MOD version label** و هدر دیالوگ **Mod info** پویا شدند تا به‌جای عدد ثابت، نسخه نصب‌شدهٔ برنامه (مثلاً `3.6.6 MOD`) را نمایش دهند.
- زبان پیش‌فرض اولین اجرا در پچ **Skip onboarding screens** به‌جای انگلیسی ثابت، با زبان گوشی هماهنگ شد و متن‌های **Mod info**، نشانگر `HomeBadge` و اعلان VPN همگام با تغییر زبان داخل برنامه به‌صورت زنده به‌روز می‌شوند.
- کارت **کانال تلگرام (`@naxworks`)** به بالای دیالوگ **Mod info** (با هایلایت خودکار هنگام خطای چک آپدیت) و شورتکات داینامیک تلگرام به آیکون لانچر اضافه شد.
- پشتیبانی از معماری **`armeabi-v7a` (۳۲ بیتی)** برای **JumpJump VPN 3.6.6** در `GoElfResolver` و پچ‌های **Verify bypass & no timeout**، **Custom package name**، **Clean Home & Settings UI** و **Hide Account section** اضافه شد (با تشخیص دو `text_base` مجزا برای جبران thunkهای LLD).
- فایل `geosite.dat` از `8.29 MiB` به `1.11 MiB` کاهش یافت (حفظ `ir`، `private`، `ads` و `category-ads`؛ حذف `CATEGORY-IR` تکراری و دسته‌های استفاده‌نشده) و مسدودسازی تبلیغات Xray به `geosite:category-ads` به‌همراه `geosite:ads` ارتقا یافت.
- `IranRoutingRewriter` برای Xray و Sing-box مقاوم‌سازی شد: تشخیص واقعی catch-all (از جمله زوج `proxy-tcp`/`proxy-udp` در Xray و افزودن به انتها هنگام نبود catch-all در Sing-box)، حذف تکرار در سطح کل قوانین، حفظ حساسیت به حروف `regexp:`، ایزوله‌سازی خطای هر نود، حفظ `IPOnDemand` و تضمین `transform(transform(config)) == transform(config)`.
- اعتبارسنجی پچ **Custom DNS & LAN bypass** به `parseCanonicalIpv4Dns` ارتقا یافت (رد آدرس‌های `0/8`، `127/8`، `169.254/16`، `224/4`، `240/4` و صفرهای ابتدایی پیش از مقایسهٔ تکراری).
- پچ اختیاری **Low-RAM & performance tuning** (`default = false`) اضافه شد؛ پیش‌فرض `GOGC`/`GOMEMLIMIT`/`GOMAXPROCS` خالی است چون Go `1.26.12` در حالت Android `c-shared` مقدار `envv=NULL` را به `runtime.goenvs_unix()` می‌دهد و `Os.setenv` بی‌اثر است. گزینهٔ `EnableImpeller=false` (Skia) اختیاری است (میانهٔ ۵ اجرا روی SD855: کاهش شروع سرد از `561` به `485 ms` و `-6` ترد، با `+19.3 MiB` RSS و `+21.8%` CPU ticks).
- پچ **VPN status notification** مقاوم‌سازی شد: گزینهٔ `lookupEgressIp` (پیش‌فرض `true`، حذف IP/شهر خام از Logcat)، و `VpnNotificationReceiver.Controller` ایمن از نظر thread (`AtomicInteger opGen` مشترک برای `Stop`/`Restart`، قفل هماهنگ دور بررسی نهایی و شروع، لغو Callbackهای منقضی، `PendingResult.finish()` دقیقاً یک‌باره و لغو Restart در timeout پنج ثانیه‌ای بدون شروع سرویس تکراری).
- کاشی **Quick Settings tile** به وضعیت اتمی بین‌پروسه‌ای (`files/jj_vpn_state` مستقل از پچ اعلان)، بررسی هم‌زمان سرویس و `TRANSPORT_VPN`، `NetworkCallback` زنده، `TileService.requestListeningState()` و debounce `1200ms` مجهز شد.
- سبک‌سازی و ایمنی بخش‌های غیر VPN: جایگزینی `WebSettings.getDefaultUserAgent` با UA ایستا، حذف `WorkManager`/`Room`/`EmojiCompat`/`Picasso`/`ActionBroadcastReceiver` و `flutter_inappwebview_android` (به‌همراه ۵ Activity مانیفست)، استاب `FirebaseAnalytics` و `Crashlytics` (افزودن `didCrashOnPreviousExecution: false` با حفظ `didReinitializeFirebaseCore` و `getPluginConstantsForFirebaseApp`) و **حفظ کامل Firebase Remote Config** (`jj_xconfig_urls`)، حفظ `webview_flutter` (کپچا/شرایط)، `share_plus` و `NOTICES.Z`، جایگزینی PNG استاب تبلیغ با PNG شفاف `68 B` (`RGBA(0,0,0,0)`)، غیرفعال‌سازی `FileLogger`، `adxServiceStart` و `apiCallLoggerStart`، ارتقای `scrubResiduals()` به `SCRUB_VERSION = 3` (پاک‌سازی `no_backup/androidx.work.workdb*` و حذف `last_app.log` در `onActivityStopped`/`onDestroy` بدون polling)، و افزودن `DexDependencyResolver` (گراف ۱۱گانهٔ وابستگی + BFS دسترس‌پذیری که ۲۰۰ کلاس از جمله `org.apache.tika` برای `file_picker` را حفظ کرد؛ ۴ فایل متادیتا/MIME مربوط به `org/apache/tika/` با حجم `51 KiB` فشرده نیز بازگردانده شد). نتیجه روی `3.6.6`: حذف `62,806` از `83,026` کلاس (`-75.6%`، ۱ DEX کمتر نسبت به `1.5.0`)، صفر ارجاع خراب `superclass`/`interface`، حجم `126.88 MiB` (`arm64`) / `118.01 MiB` (`armv7`).
- بهینه‌سازی `HomeBadge` (استفاده مجدد از بافر، اسکیپ اسکرول، `throttle` ۶۰۰ms) و رفع نمایش پیل `MOD` پس از بازگشت خودکار از `Connecting...` به صفحه متصل.
- افزودن اسکریپت `scripts/repack_deflated.py` (`extractNativeLibs=true` + فشرده‌سازی deflate-6 کتابخانه‌های `.so`، ترازبندی `zipalign -f -P 16 4`، پارسر سخت‌گیر AXML `<application>` و اجباری‌بودن `--keystore`/`--ks-alias`/`--expected-sha256` با رمزهای `env:` و بدون تولید debug keystore).

## ۱.۵.۰

- افزودن پچ **VPN status notification**: اعلان دائمی و بی‌صدای وضعیت VPN (شبیه v2rayNG) با نمایش **موقعیت مکانی بومی‌سازی‌شده (کشور/شهر در ۶ زبان)**، **IP خروجی واقعی**، پروتکل نود متصل‌شده، تایمر اتصال و دکمه‌های **توقف** و **راه‌اندازی مجدد** به‌همراه مجوز `POST_NOTIFICATIONS` در اندروید ۱۳+.
- افزودن گزینه‌های دلخواه در پچ مسیریابی: کلید مسدودسازی تبلیغات (`blockAds`)، دامنه‌های مستقیم دلخواه (`customDirectDomains`)، دامنه‌های مسدود دلخواه (`customBlockedDomains`) و جلوگیری از تزریق تکراری قواعد sing-box.
- گسترش استثناهای تونل در اندروید ۱۳+ به محدوده‌های CGNAT/Tailscale (`100.64.0.0/10`)، لینک‌لوکال (`169.254.0.0/16`) و multicast/mDNS/Cast (`224.0.0.0/4`) کنار شبکهٔ محلی.
- بومی‌سازی وضعیت کاشی تنظیمات سریع به ۶ زبان (`متصل` / `قطع` / `در حال اتصال…`).
- ادغام هوشمند اپ‌های جدید لیست ۴۸تایی ایرانی هنگام به‌روزرسانی برای کاربران حالت Bypass VPN بدون پاک کردن تغییرات دستی.
- بازطراحی پنجرهٔ اطلاعات مود همراه با آیکون‌های برداری گیت‌هاب و تلگرام، فهرست پچ‌های نصب‌شده، نمایش یک‌بارهٔ تغییرات و نشان‌های `MOD ↑` و `MOD •`.

## [1.4.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.3.1...v1.4.0) (2026-12-25)

دو سرور DNS برای تونل انتخاب کنید و در اندروید ۱۳ به بالا به شبکهٔ محلی دسترسی داشته باشید. فهرست برنامه‌های ایرانی از ۲۱ به ۴۸ رسید. قواعد جدید، دامنه‌ها و IPهای ایران و نشانی‌های خصوصی را از تونل خارج و دامنه‌های تبلیغاتی فهرست‌شده را مسدود می‌کنند.

پنجرهٔ مود به مرکز صفحه منتقل شد. حذف کتابخانه‌های اضافی و تغییر فایل‌های مسیریابی در ساخت آزمایشی حدود ۳۲ مگابایت از حجم فایل کم کرد. مشکل بسته شدن برنامه هنگام قطع اتصال و نمایش نسخه برطرف شد.

## [1.3.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.3.0...v1.3.1) (2026-12-24)

نام پیش‌فرض برنامه حفظ و اطلاعات دانلود APKM اصلاح شد.

## [1.3.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.2...v1.3.0) (2026-12-24)

نماد و نام بستهٔ سفارشی برای نصب کنار برنامهٔ اصلی اضافه شد.

## [1.2.2](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.1...v1.2.2) (2026-12-24)

هشدار اشتباه قطع اتصال در اولین اجرا برطرف شد و ظاهر دکمه و پنجرهٔ مود تغییر کرد.

## [1.2.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.2.0...v1.2.1) (2026-12-23)

نمایش دکمهٔ مود به صفحهٔ اصلی محدود و انتخابگر آزمایشی پوسته حذف شد.

## [1.2.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.3...v1.2.0) (2026-12-23)

دکمهٔ مود و چهار پوستهٔ آزمایشی اضافه شدند.

## [1.1.3](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.2...v1.1.3) (2026-12-23)

نشان به‌روزرسانی هماهنگ و پیوند افزودن به Morphe اضافه شد.

## [1.1.2](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.1...v1.1.2) (2026-12-23)

اطلاعات مود در اندروید ۱۳ به بالا از زبان انتخابی برنامه پیروی می‌کند.

## [1.1.1](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.1.0...v1.1.1) (2026-12-23)

برای به‌روزرسانی، میان‌بر Morphe Manager و امکان لمس برچسب مود اضافه شد.

## [1.1.0](https://github.com/NaxonM/morphe-jumpjump-patches/compare/v1.0.0...v1.1.0) (2026-12-23)

بررسی نسخه‌های گیت‌هاب اضافه و متن تغییرات کوتاه‌تر شد.

## 1.0.0 (2026-12-23)

اولین نسخهٔ Morphe برای JumpJump ۳.۶.۵ با تغییرات چندزبانه، میان‌برهای لانچر، کاشی تنظیمات سریع، فیلتر سرورها و امکان پنهان کردن حساب.

</div>
