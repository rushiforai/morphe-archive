[English](README.md) · **فارسی**

<div dir="rtl">

# پچ‌های JumpJump VPN برای مورفی

مجموعه پچ‌های [Morphe](https://morphe.software) برای **JumpJump VPN** روی **اندروید ۷ به بالا (`minSdk 24`)**. این پچ‌ها قطع اتصال ۹۰ دقیقه‌ای را برمی‌دارند، تبلیغات و ردیاب‌ها و سربارهای غیر VPN را حذف می‌کنند، ترافیک ایران را مستقیم (خارج از VPN) رد می‌کنند و کنترل‌های کاربردی مثل نوتیفیکیشن دائمی شبیه v2rayNG و تایل Quick Settings اضافه می‌کنند.

[تغییرات نسخه‌ها](CHANGELOG.fa.md) · [فهرست کامل ۱۷ پچ و پیش‌فرض‌ها](PATCHES.md) · [بیلد و بررسی](CONTRIBUTING.md) · [کانال تلگرام `@naxworks`](https://t.me/naxworks)

> **نکته مهم درباره مسیر ترافیک:** به‌صورت پیش‌فرض ۴۸ اپ ایرانی (در اولین اجرا)، دامنه‌ها و IPهای ایران (روی Xray؛ پسوند `.ir` روی Sing-box) و رنج‌های شبکه داخلی/LAN **خارج از VPN** باز می‌شوند. اگر می‌خواهید کل ترافیک فقط از داخل تونل عبور کند، بخش [مسیریابی و DNS](#مسیریابی-و-dns) را ببینید.

## نسخه‌های پشتیبانی‌شده

| نسخه اصلی | کد نسخه | معماری | APK ادغام‌شده اصلی | APK پچ‌شده مورفی |
|---|---|---|---|---|
| **JumpJump VPN 3.6.6** | `366` | `arm64-v8a` | `166.12 MiB` | **`126.88 MiB`** (`-23.6%`) |
| **JumpJump VPN 3.6.6** | `366` | `armeabi-v7a` | `155.71 MiB` | **`118.01 MiB`** (`-24.2%`) |
| **JumpJump VPN 3.6.5** | `365` | `arm64-v8a` | `166.12 MiB` | **`126.88 MiB`** (`-23.6%`) |

- پکیج‌نیم اصلی `app.jumpjumpvpn.jumpjumpvpn` است و پچ **Custom package name** به‌صورت پیش‌فرض آن را به `app.jumpjumpvpn.mod` تغییر می‌دهد تا نسخه مودشده کنار نسخه اصلی نصب شود.
- اسم نمایشی هر دو اپ `JumpJumpVPN` می‌ماند مگر اینکه خودتان گزینه **App name** را عوض کنید؛ نسخه مودشده را از **آیکون سرمه‌ای J** تشخیص دهید.

## نصب سریع با Morphe Manager

1. روی دکمه زیر بزنید یا آدرس `https://github.com/NaxonM/morphe-jumpjump-patches` را به‌عنوان Source در **Morphe Manager** اضافه کنید.

   <a href="https://morphe.software/add-source?github=NaxonM/morphe-jumpjump-patches"><img src=".github/assets/add-to-morphe.svg" alt="افزودن به Morphe" height="48"></a>

2. فایل اصلی APKM را دانلود کنید (هیچ‌وقت از APK از قبل پچ‌شده به‌عنوان ورودی استفاده نکنید):
   - [JumpJump VPN نسخه 3.6.6 در APKMirror](https://www.apkmirror.com/apk/soon-bodywerkz-auto-pte-ltd/jumpjumpvpn-fast-secure/jumpjumpvpn-fast-secure-3-6-6-release/) (کد `366`، `arm64-v8a` و `armeabi-v7a`)
   - [JumpJump VPN نسخه 3.6.5 در APKMirror](https://www.apkmirror.com/apk/soon-bodywerkz/jumpjumpvpn-fast-secure-vpn/jumpjumpvpn-fast-secure-3-6-5-release/) (کد `365`، `arm64-v8a`)
3. داخل Morphe Manager پچ‌ها و تنظیمات دلخواهتان را انتخاب کنید، روی APKM اصلی اعمال کنید و خروجی را نصب کنید.
4. هنگام آپدیت به نسخه‌های بعدی، دوباره پچ‌ها را روی APKM اصلی بزنید و **حتماً از همان کلید امضا** استفاده کنید تا اندروید اپ را بدون پاک شدن تنظیمات و اطلاعات، روی نسخه قبلی نصب کند.

## امکانات و تغییرات

این مخزن **۱۷ پچ** دارد: **۱۵ پچ به‌طور پیش‌فرض روشن** و **۲ پچ خاموش** (**Hide Account section** و **Low-RAM & performance tuning**). فهرست کامل گزینه‌ها و کلیدها در [PATCHES.md](PATCHES.md) هست.

| بخش | چه چیزی تغییر می‌کند؟ |
|---|---|
| **اتصال و رفع محدودیت** | قطع اتصال خودکار ۹۰ دقیقه‌ای با حل پویای ELF و `.gopclntab` هسته Go و استاب‌های inline (بدون دستکاری `.rodata` و `GCData`) حذف می‌شود. پیام‌های VIP، دعوت به اشتراک و آپدیت اجباری برداشته می‌شوند، Split Tunneling باز می‌شود و گروه‌های قفل‌شده VIP مخفی می‌شوند. *(سرورهای پولی روی سرور قفل می‌مانند.)* |
| **اعلان دائمی وضعیت VPN** | نوتیفیکیشن بی‌صدا شبیه **v2rayNG** با نمایش کشور/شهر به زبان برنامه، IP خروجی واقعی (`ipwho.is` / `api.ipify.org`، قابل خاموش‌کردن با `lookupEgressIp`)، پروتکل فعال، تایمر اتصال و دکمه‌های **Stop / Restart** امن (لغو Callbackهای قدیمی و توقف Restart در صورت تمام‌شدن مهلت ۵ ثانیه‌ای بدون ساخت سرویس تکراری). در اندروید ۱۳+ یک‌بار مجوز `POST_NOTIFICATIONS` درخواست می‌شود. |
| **تایل Quick Settings** | کاشی بومی‌سازی‌شده **JumpJump MOD** در پنل تنظیمات سریع با وضعیت اتمی بین‌پروسه‌ای (`files/jj_vpn_state`)، بررسی سرویس خود اپ، `NetworkCallback` و جلوگیری از لمس تکراری (`1200 ms`). |
| **حریم خصوصی و سبک‌سازی** | SDKهای تبلیغات، پرداخت و تلمتری، `WorkManager`، `Room`، `EmojiCompat`، `Picasso`، `AppMetrica`، `flutter_inappwebview_android` (به‌همراه ۵ Activity مانیفست)، `video_player`، `pag` (`libpag.so`، `libffavc.so`، `libunitycoherencenative.so`)، فونت‌ها/منابع بلااستفاده، `FileLogger`، `adxServiceStart`، `apiCallLoggerStart` و لود Chromium UA در شروع برنامه حذف می‌شوند. **`62,806` از `83,026` کلاس (`-75.6%`)** با گراف وابستگی و صفر ارجاع خراب `superclass`/`interface` حذف شده‌اند. **Firebase Remote Config** (`jj_xconfig_urls`)، `webview_flutter` (کپچا/قوانین)، `share_plus`، `file_picker` (کلاس‌ها و منابع `51 KiB` فشردهٔ `org.apache.tika`) و `NOTICES.Z` عمداً حفظ شده‌اند. |
| **راه‌اندازی و ظاهر** | صفحات زبان و رضایت‌نامه اولیه رد می‌شوند و زبان اولین اجرا با زبان پیش‌فرض گوشی هماهنگ می‌شود. دکمه Mail صفحه اصلی و بخش Security تنظیمات حذف می‌شوند، پسوند `MOD` کنار نسخه نمایش داده می‌شود (مثلاً `3.6.6 MOD`) و آیکون سرمه‌ای **J** جایگزین می‌شود. |
| **تنظیمات رم پایین *(پیش‌فرض خاموش)*** | امکان فعال‌سازی Skia (`EnableImpeller=false`) برای GPUهای قدیمی‌تر. گزینه‌های `GOGC` / `GOMEMLIMIT` / `GOMAXPROCS` خالی گذاشته شده‌اند، چون `libgojni.so` در حالت Android `c-shared` (Go `1.26.12`) مقدار `envv=NULL` به `runtime.goenvs_unix()` می‌دهد و `Os.setenv` تأثیری روی Go ندارد. |

## مسیریابی و DNS

| پچ | رفتار پیش‌فرض | تفاوت Xray و Sing-box / روش تغییر |
|---|---|---|
| **Preset Iran bypass list** | در نصب تازه **۴۸ اپ ایرانی** را در `Split Tunneling → Bypass VPN` قرار می‌دهد. در آپدیت هم اگر همین حالت فعال باشد، اپ‌های جدید را بدون پاک کردن لیست دستی شما اضافه می‌کند. | از داخل اپ در **Split Tunneling → Bypass VPN** لیست را ویرایش کنید. خاموش کردن پچ، لیست ذخیره‌شده قبلی را پاک نمی‌کند. |
| **Bypass Iran domains & IPs** | فایل‌های فشرده‌شده [Iran-v2ray-rules](https://github.com/Chocolate4U/Iran-v2ray-rules) (`geosite.dat` با حجم `1.11 MiB` و `geoip.dat` با حجم `35.6 KiB`) را جایگزین می‌کند و قواعد را بدون تکرار (شامل زوج `proxy-tcp` / `proxy-udp` در Xray) تزریق می‌کند. | **Xray:** `geosite:ir`، `geoip:ir`، `geoip:private` و در صورت روشن بودن مسدودسازی تبلیغات، `geosite:ads` و `geosite:category-ads`. **Sing-box:** چون هسته JumpJump دیتابیس جغرافیایی Sing-box ندارد، فقط `.ir`، `ip_is_private` و دامنه‌های دلخواه اعمال می‌شوند. |
| **Custom DNS & LAN bypass** | DNSهای تونل را روی AdGuard (`94.140.14.14`) و Cloudflare (`1.1.1.1`) می‌گذارد (اعتبارسنجی IPv4 معتبر و رد `0/8`، `127/8`، `169.254/16`، `224/4`، `240/4` و صفرهای ابتدایی). روی اندروید ۱۰+ `setMetered(false)` را می‌گذارد و روی اندروید ۱۳+ رنج‌های `10.0.0.0/8`، `172.16.0.0/12`، `192.168.0.0/16`، `100.64.0.0/10` (CGNAT/Tailscale)، `169.254.0.0/16` و `224.0.0.0/4` را مستثنا می‌کند. | قبل از پچ، **Primary DNS** و **Secondary DNS** را عوض کنید یا برای حذف این استثناها پچ را خاموش کنید. |

اگر می‌خواهید کل ترافیک فقط از داخل VPN عبور کند، هر سه پچ بالا را خاموش کنید و لیست ذخیره‌شده `Split Tunneling` داخل اپ را هم بررسی کنید.

## دکمه MOD، شورتکات‌ها و آپدیت

در صفحه اصلی روی **MOD** بزنید یا آیکون برنامه را نگه دارید (در لانچرهای پشتیبانی‌شده) تا به **اطلاعات مود**، **کانال تلگرام (`@naxworks`)** و **مخزن گیت‌هاب** دسترسی داشته باشید. متن‌ها همگام با تغییر زبان داخل JumpJump به‌صورت زنده عوض می‌شوند (`en`, `fa`, `ar`, `ru`, `tr`, `zh`).

| نمایش نشانگر | معنی |
|---|---|
| **`MOD`** | باز کردن اطلاعات مود، یادداشت نسخه، پچ‌های نصب‌شده و لینک‌ها |
| **`MOD •`** | یادداشت تغییرات این نسخه هنوز خوانده نشده است |
| **`MOD ↑`** | نسخه جدیدتری روی GitHub Releases منتشر شده است |

- یادداشت تغییرات برای هر نسخه **فقط یک بار** خودکار باز می‌شود؛ برای باز کردن دستی، گزینه **نمایش تغییرات پس از به‌روزرسانی** را خاموش کنید.
- بررسی آپدیت از GitHub Releases انجام می‌شود، نتیجه موفق تا ۲۴ ساعت کش می‌ماند، امکان تلاش دوباره دستی دارد و اگر بررسی ناموفق شود کارت تلگرام `@naxworks` هایلایت می‌شود.

## نسخه فشرده تلگرام (`repack_deflated.py`)

بیلد پیش‌فرض مورفی فایل‌های `.so` را فشرده‌نشده نگه می‌دارد تا فضای نصب‌شده کمتر بماند. برای پخش روی تلگرام یا اینترنت موبایل، اسکریپت [scripts/repack_deflated.py](scripts/repack_deflated.py) مقدار `android:extractNativeLibs="true"` را ست می‌کند، کتابخانه‌های `.so` را با deflate فشرده می‌کند، با `zipalign -f -P 16 4` ترازبندی می‌کند، با **کلید امضای اصلی شما** امضا می‌کند (هیچ‌وقت کلید debug نمی‌سازد) و اثر انگشت SHA-256 گواهی را کنترل می‌کند.

- **مصالحه:** حجم دانلود حدود **۵۰ تا ۵۷٪ کمتر** از APK مورفی می‌شود؛ اما فضای مصرف‌شده روی گوشی بعد از نصب حدود ۴۰ مگابایت بیشتر خواهد بود.

<div dir="ltr">

```powershell
$env:JJ_KS_PASS  = "<keystore-password>"
$env:JJ_KEY_PASS = "<key-password>"

python scripts/repack_deflated.py `
  --keystore path/to/release.keystore `
  --ks-alias my-alias `
  --expected-sha256 <64-hex-cert-sha256> `
  input-morphe.apk output-telegram.apk
```

</div>

متغیرهای `JJ_KS_PATH`، `JJ_KEY_ALIAS` و `JJ_EXPECTED_CERT_SHA256` را هم می‌توانید از طریق محیط تعریف کنید. سطح فشرده‌سازی با `--level 1..9` (پیش‌فرض `6`) و نام متغیرهای رمز با `--ks-pass-env` / `--key-pass-env` قابل تغییر است.

## محدودیت‌ها و نکته‌های فنی

- **VIP سمت سرور باز نمی‌شود.** مخفی کردن گروه‌های قفل‌شده فقط لیست سرور را تمیز می‌کند و نودهای پولی همچنان نیازمند اشتراک هستند.
- **کلید امضا برای آپدیت باید یکی باشد.** اگر APK با کلید دیگری (مثلاً debug) امضا شده باشد، روی نسخه امضاشده با Morphe نصب نمی‌شود.
- **فایل `last_app.log` حین اجرای فعال اپ.** تولیدکننده این فایل کد Dart داخل `libapp.so` است و در میانه نشست از سمت Java قطع نمی‌شود؛ هوک‌های چرخه عمر فایل `files/app_log_advanced/last_app.log` را هنگام رفتن به پس‌زمینه/بستن (`onActivityStopped`/`onDestroy`) بدون polling پاک می‌کنند.
- **وضعیت metered روی اینترنت موبایل.** روی اندروید ۱۰+، `setMetered(false)` خود اینترفیس تونل را unmetered می‌کند، ولی اندروید همچنان محدودیت مصرف را از اتصال LTE زیرین به ارث می‌برد.
- **نبود دیتابیس جغرافیایی Sing-box.** قواعد کامل `geosite` و `geoip` فقط روی نودهای Xray اعمال می‌شوند و روی Sing-box فقط `.ir`، `ip_is_private` و دامنه‌های دلخواه فعال هستند.

---

پروژه مستقل جامعه کاربری توسط **NaxonM** — بدون وابستگی به تیم رسمی Morphe.
[تلگرام `@naxworks`](https://t.me/naxworks) · [انتشارهای گیت‌هاب](https://github.com/NaxonM/morphe-jumpjump-patches/releases) · [اطلاعیه](NOTICE) · [لایسنس GPLv3](LICENSE)

</div>
