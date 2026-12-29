package app.jumpjump.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Base64;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

final class ModCopy {
    static final String FLUTTER_PREFS = "FlutterSharedPreferences";
    static final String KEY_LANGUAGE_CODE = "flutter.localLanguageCode";
    static final String ENCODED_EN = "dpk=";
    private static final String ENCODED_ZH_HANS = "aZ+MSxpyMQ==";
    private static final String ENCODED_ZH_HANT = "aZ+MSxpyNg==";
    private static final int LANG_KS0 = 0x13;
    private static final int LANG_KS1 = 0xF7;
    private static final Set<String> SUPPORTED_TWO_LETTER = new HashSet<>(Arrays.asList(
            "en", "es", "ar", "hi", "fr", "pt", "ru", "bn", "de", "ja", "ko", "id",
            "nl", "it", "tr", "vi", "fa", "ur", "th", "ms", "uk", "el", "ro", "pl",
            "my", "hu", "sv", "cs", "da", "nb", "no", "hr", "fi", "tk"
    ));

    final String lang;
    final boolean rtl;
    final Locale locale;
    private final int index;

    ModCopy(Context context) {
        lang = currentLang(context);
        rtl = "fa".equals(lang) || "ar".equals(lang);
        locale = new Locale(lang);
        switch (lang) {
            case "fa": index = 1; break;
            case "ar": index = 2; break;
            case "ru": index = 3; break;
            case "tr": index = 4; break;
            case "zh": index = 5; break;
            default: index = 0;
        }
    }

    String countryName(String iso2) {
        if (iso2 == null || iso2.trim().isEmpty()) {
            return "";
        }
        try {
            String name = new Locale("", iso2.trim().toUpperCase(Locale.US)).getDisplayCountry(locale);
            return name == null ? iso2.toUpperCase(Locale.US) : name;
        } catch (Throwable ignored) {
            return iso2.toUpperCase(Locale.US);
        }
    }

    private String pick(String en, String fa, String ar, String ru, String tr, String zh) {
        return new String[]{en, fa, ar, ru, tr, zh}[index];
    }

    String text(String id) {
        switch (id) {
            case "title": return pick("Mod info", "اطلاعات مود", "معلومات التعديل", "О моде", "Mod bilgisi", "模组信息");
            case "notes": return pick("What’s new", "تازه‌ها", "ما الجديد", "Что нового", "Yenilikler", "更新内容");
            case "all": return pick("Full changelog", "تاریخچهٔ تغییرات", "سجل التغييرات", "История изменений", "Tüm değişiklikler", "完整更新日志");
            case "telegram": return pick("Telegram channel", "کانال تلگرام", "قناة تيليجرام", "Канал в Telegram", "Telegram kanalı", "Telegram 频道");
            case "telegram_short": return pick("Telegram", "تلگرام", "تيليجرام", "Telegram", "Telegram", "Telegram");
            case "telegram_cta_sub": return pick(
                    "More mods, patched APKs & quick updates",
                    "مودهای بیشتر، فایل‌های APK آماده و آپدیت‌ها",
                    "مزيد من التعديلات وملفات APK والتحديثات",
                    "Другие моды, готовые APK и обновления",
                    "Daha fazla mod, hazır APK ve güncellemeler",
                    "更多模组、预制 APK 与更新通知"
            );
            case "repo": return pick("GitHub repository", "مخزن گیت‌هاب", "مستودع GitHub", "Репозиторий GitHub", "GitHub deposu", "GitHub 仓库");
            case "installed": return pick("Installed patches", "پچ‌های نصب‌شده", "التعديلات المثبتة", "Установленные патчи", "Yüklü yamalar", "已安装的补丁");
            case "auto": return pick("Show notes after updates", "نمایش تغییرات پس از به‌روزرسانی", "عرض التغييرات بعد التحديث", "Показывать после обновлений", "Güncelleme sonrası göster", "更新后显示说明");
            case "close": return pick("Done", "بستن", "إغلاق", "Готово", "Kapat", "完成");
            case "checking": return pick("Checking for updates…", "در حال بررسی نسخهٔ جدید…", "جارٍ البحث عن تحديث…", "Проверяем обновления…", "Kontrol ediliyor…", "正在检查更新…");
            case "latest": return pick("Up to date", "به‌روز است", "محدّث", "Актуальная версия", "Güncel", "已是最新版本");
            case "check": return pick("Check again", "بررسی دوباره", "تحقق مجددًا", "Проверить снова", "Tekrar kontrol et", "重新检查");
            case "retry": return pick("Check failed · Retry", "بررسی ناموفق بود · تلاش دوباره", "تعذر التحقق · إعادة المحاولة", "Ошибка · Повторить", "Hata · Tekrar dene", "检查失败 · 重试");
            case "update": return pick("Update in Morphe", "به‌روزرسانی در Morphe", "تحديث عبر Morphe", "Обновить в Morphe", "Morphe ile güncelle", "在 Morphe 中更新");
            case "qs_connected": return pick("Connected", "متصل", "متصل", "Подключено", "Bağlandı", "已连接");
            case "qs_disconnected": return pick("Disconnected", "قطع", "غير متصل", "Отключено", "Bağlı değil", "未连接");
            case "qs_connecting": return pick("Connecting…", "در حال اتصال…", "جارٍ الاتصال…", "Подключение…", "Bağlanıyor…", "正在连接…");
            case "notif_channel": return pick("VPN status", "وضعیت VPN", "حالة VPN", "Статус VPN", "VPN durumu", "VPN 状态");
            case "notif_disconnecting": return pick("Disconnecting…", "در حال قطع…", "جارٍ الفصل…", "Отключение…", "Bağlantı kesiliyor…", "正在断开…");
            case "notif_restarting": return pick("Restarting…", "در حال راه‌اندازی مجدد…", "جارٍ إعادة التشغيل…", "Перезапуск…", "Yeniden başlatılıyor…", "正在重启…");
            case "notif_error": return pick("Connection error", "خطای اتصال", "خطأ في الاتصال", "Ошибка подключения", "Bağlantı hatası", "连接错误");
            case "notif_stop": return pick("Stop", "توقف", "إيقاف", "Стоп", "Durdur", "停止");
            case "notif_restart": return pick("Restart", "راه‌اندازی مجدد", "إعادة تشغيل", "Перезапуск", "Yeniden başlat", "重启");
            case "notif": return pick("Persistent VPN notification", "اعلان دائمی وضعیت VPN", "إشعار دائم لحالة VPN", "Постоянное уведомление VPN", "Kalıcı VPN bildirimi", "常驻 VPN 通知");
            case "routes": return pick("Iranian domains and IPs outside VPN", "دامنه‌ها و IPهای ایران خارج از VPN", "نطاقات وعناوين إيران خارج VPN", "Домены и IP Ирана вне VPN", "İran alan adları ve IP’leri VPN dışında", "伊朗域名和 IP 直连");
            case "apps": return pick("Iranian app bypass preset", "فهرست عبور مستقیم برنامه‌های ایرانی", "تجاوز التطبيقات الإيرانية", "Иранские приложения вне VPN", "İran uygulamaları için istisnalar", "伊朗应用直连预设");
            case "dns": return pick("Custom DNS and LAN access", "DNS سفارشی و دسترسی به شبکهٔ محلی", "DNS مخصص وشبكة محلية", "Свой DNS и локальная сеть", "Özel DNS ve yerel ağ", "自定义 DNS 和局域网");
            case "core": return pick("No 90-minute cutoff", "حذف محدودیت ۹۰ دقیقه‌ای", "إزالة حد ٩٠ دقيقة", "Без лимита в 90 минут", "90 dakika sınırı yok", "取消 90 分钟限制");
            case "session": return pick("Split tunneling and fewer prompts", "تفکیک ترافیک و پیام‌های کمتر", "توجيه انتقائي وتنبيهات أقل", "Раздельное туннелирование", "Bölünmüş tünel ve daha az uyarı", "分应用代理和精简提示");
            case "servers": return pick("Free server groups only", "فقط گروه‌های رایگان", "المجموعات المجانية فقط", "Только бесплатные группы", "Yalnız ücretsiz gruplar", "仅显示免费组");
            case "tile": return pick("Quick Settings tile", "کاشی تنظیمات سریع", "زر الإعدادات السريعة", "Плитка быстрых настроек", "Hızlı ayarlar kutucuğu", "快捷设置磁贴");
            case "privacy": return pick("Fewer ads and trackers", "تبلیغات و ردیاب‌های کمتر", "إعلانات وتتبع أقل", "Меньше рекламы и трекеров", "Daha az reklam ve izleyici", "减少广告和追踪");
            case "setup": return pick("Skip onboarding", "رد کردن راه‌اندازی اولیه", "تخطي الإعداد الأولي", "Пропуск настройки", "İlk kurulumu atla", "跳过首次设置");
            case "clean": return pick("Simplified Home and Settings", "خانه و تنظیمات ساده‌تر", "واجهة وإعدادات أبسط", "Упрощённый интерфейс", "Sade ana ekran ve ayarlar", "精简主页和设置");
            case "account": return pick("Hidden account section", "پنهان‌سازی بخش حساب", "إخفاء الحساب", "Скрытый раздел аккаунта", "Gizli hesap bölümü", "隐藏账户栏");
            case "label": return pick("MOD version label", "برچسب نسخهٔ MOD", "وسم إصدار MOD", "Метка MOD", "MOD sürüm etiketi", "MOD 版本标记");
            case "info": return pick("Mod info and updates", "اطلاعات و به‌روزرسانی مود", "معلومات التعديل وتحديثاته", "Сведения и обновления", "Mod bilgisi ve güncellemeler", "模组信息和更新");
            case "package": return pick("Custom package name", "نام بستهٔ سفارشی", "اسم حزمة مخصص", "Своё имя пакета", "Özel paket adı", "自定义包名");
            case "icon": return pick("Custom launcher icon", "نماد سفارشی", "أيقونة مخصصة", "Свой значок", "Özel simge", "自定义图标");
            case "perf": return pick("Low-RAM & performance tuning", "بهینه‌سازی رم و عملکرد", "تحسين الذاكرة والأداء", "Оптимизация памяти и скорости", "Düşük RAM ve performans ayarı", "低内存与性能优化");
            default: return id;
        }
    }

    static String encodeDefaultDeviceLanguage(Context ctx) {
        Locale loc = null;
        try {
            if (ctx != null && Build.VERSION.SDK_INT >= 33) {
                loc = Api33LocaleHelper.getAppLocale(ctx);
            }
        } catch (Throwable ignored) {
        }
        if (loc == null) {
            try {
                if (ctx != null) {
                    loc = ctx.getResources().getConfiguration().getLocales().get(0);
                }
            } catch (Throwable ignored) {
            }
        }
        if (loc == null) {
            loc = Locale.getDefault();
        }
        if (loc == null || loc.getLanguage() == null || loc.getLanguage().trim().isEmpty()) {
            return ENCODED_EN;
        }
        String code = normalizeLang(loc.getLanguage());
        if ("zh".equals(code)) {
            String country = loc.getCountry() == null ? "" : loc.getCountry().toUpperCase(Locale.US);
            String script = loc.getScript() == null ? "" : loc.getScript();
            if ("Hant".equalsIgnoreCase(script) || "TW".equals(country) || "HK".equals(country) || "MO".equals(country)) {
                return ENCODED_ZH_HANT;
            }
            return ENCODED_ZH_HANS;
        }
        if ("nb".equals(code) || "nn".equals(code)) {
            code = "no";
        }
        if (code.length() != 2 || !SUPPORTED_TWO_LETTER.contains(code)) {
            return ENCODED_EN;
        }
        byte[] encoded = new byte[]{
                (byte) ((code.charAt(0) & 0xFF) ^ LANG_KS0),
                (byte) ((code.charAt(1) & 0xFF) ^ LANG_KS1),
        };
        return Base64.encodeToString(encoded, Base64.NO_WRAP);
    }

    private static String decodeAppLang(Context ctx) {
        if (ctx == null) {
            return null;
        }
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(FLUTTER_PREFS, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_LANGUAGE_CODE, null);
            if (raw == null || raw.trim().isEmpty()) {
                return null;
            }
            byte[] data = Base64.decode(raw.trim(), Base64.DEFAULT);
            if (data.length < 2) {
                return null;
            }
            int c0 = (data[0] & 0xFF) ^ LANG_KS0;
            int c1 = (data[1] & 0xFF) ^ LANG_KS1;
            if (c0 < 'a' || c0 > 'z' || c1 < 'a' || c1 > 'z') {
                return null;
            }
            return normalizeLang("" + (char) c0 + (char) c1);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String normalizeLang(String raw) {
        if (raw == null) {
            return "en";
        }
        String code = raw.trim().toLowerCase(Locale.US);
        if ("in".equals(code)) return "id";
        if ("iw".equals(code)) return "he";
        if ("ji".equals(code)) return "yi";
        return code;
    }

    private static String currentLang(Context ctx) {
        String appChoice = decodeAppLang(ctx);
        if (appChoice != null) {
            return appChoice;
        }
        try {
            if (ctx != null && Build.VERSION.SDK_INT >= 33) {
                String appLang = Api33LocaleHelper.getAppLanguage(ctx);
                if (appLang != null) {
                    return normalizeLang(appLang);
                }
            }
            if (ctx != null) {
                Locale loc = ctx.getResources().getConfiguration().getLocales().get(0);
                if (loc != null && loc.getLanguage() != null) {
                    return normalizeLang(loc.getLanguage());
                }
            }
        } catch (Throwable ignored) {
        }
        return normalizeLang(Locale.getDefault().getLanguage());
    }

    private static final class Api33LocaleHelper {
        private Api33LocaleHelper() {
        }

        static Locale getAppLocale(Context ctx) {
            android.app.LocaleManager lm = ctx.getSystemService(android.app.LocaleManager.class);
            if (lm != null && !lm.getApplicationLocales().isEmpty()) {
                return lm.getApplicationLocales().get(0);
            }
            return null;
        }

        static String getAppLanguage(Context ctx) {
            Locale loc = getAppLocale(ctx);
            if (loc != null && loc.getLanguage() != null) {
                return loc.getLanguage().toLowerCase(Locale.US);
            }
            return null;
        }
    }

}
