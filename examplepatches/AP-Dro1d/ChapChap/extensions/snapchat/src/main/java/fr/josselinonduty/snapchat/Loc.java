package fr.josselinonduty.snapchat;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.util.Log;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime English / Turkish localization for the ChapChap panel.
 * Static UI strings are mapped through the generated TrStrings table; dynamic strings use a
 * small set of pattern rules. Language is stored in Prefs.APP_LANGUAGE (0 = English, 1 = Turkish).
 */
public final class Loc {
    public static final String PREF_KEY = Prefs.APP_LANGUAGE;
    public static final int LANG_EN = 0;
    public static final int LANG_TR = 1;
    /** Native names shown in the language picker; never translated. */
    public static final String[] OPTION_LABELS = {"English", "Türkçe"};
    public static final String[] CODES = {"en", "tr"};

    private static volatile Map<String, String> dict;

    private static final Pattern HIDE_QUOTED_LABELS = Pattern.compile("^Hide \u201C(.+)\u201D labels$");
    private static final Pattern HIDE_QUOTED = Pattern.compile("^Hide \u201C(.+)\u201D$");
    private static final Pattern ACTIVE_FRACTION = Pattern.compile("^(\\d+) of (\\d+) active$");
    private static final Pattern PAUSED_KEPT = Pattern.compile("^Paused \u00B7 (\\d+) preferences kept$");
    private static final Pattern CATEGORY_ACTIVE = Pattern.compile("^(\\d+) of (\\d+) active \u00B7 (.+)$");
    private static final Pattern COUNT_CONTROLS_HIDDEN = Pattern.compile("^(\\d+) controls hidden$");
    private static final Pattern SAVED_COUNT = Pattern.compile("^(\\d+) kept \u00B7 (\\d+) deleted locally$");
    private static final Pattern TAP_TO = Pattern.compile("^Tap to (enable|disable)$");
    private static final Pattern RESULTS_COUNT = Pattern.compile("^RESULTS \u00B7 (\\d+)$");
    private static final Pattern BLURB_RATIO = Pattern.compile("^(.+) \u00B7 (\\d+)/(\\d+)$");
    private static final Pattern PAUSED_DETAIL = Pattern.compile("^(\\d+) saved preferences are kept; visibility filters are suspended until Resume\\.$");
    private static final Pattern REMOVE_JUMP = Pattern.compile("^(\\d+) controls hidden \u00B7 visibility rules by screen$");
    private static final Pattern LOCAL_COPIES = Pattern.compile("^Local copies \u00B7 (\\d+) favourites$");
    private static final Pattern RESET_DEFAULT = Pattern.compile("^Reset (.+) to default$");
    private static final Pattern MESSAGES_KEPT = Pattern.compile("^(\\d+) messages kept$");
    private static final Pattern DELETED_KEPT = Pattern.compile("^(\\d+) deleted messages kept, saved on this phone\\.$");
    private static final Pattern PENDING_REMINDERS = Pattern.compile("^(\\d+) pending local reminder\\(s\\):$");
    private static final Pattern NO_JUMP = Pattern.compile("^No Quick Jump matches \"(.+)\"$");
    private static final Pattern PRESETS_RATIO = Pattern.compile("^(\\d+) built-in \u00B7 (\\d+) custom \u00B7 (\\d+) of (\\d+) active$");
    private static final Pattern ACTIVE_SHOWN = Pattern.compile("^(\\d+) of (\\d+) active \u00B7 (\\d+) shown$");
    private static final Pattern NO_FEATURES = Pattern.compile("^No features match \"(.+)\"$");
    private static final Pattern HIDDEN_CATALOGUE = Pattern.compile("^(\\d+) hidden from the catalogue$");
    private static final Pattern REMOVE_HEADER = Pattern.compile("^(\\d+) of (\\d+) optional controls hidden$");
    private static final Pattern REMOVE_SCREEN = Pattern.compile("^(\\d+) hidden \u00B7 (\\d+) mapped eligible rules$");
    private static final Pattern NO_RULES = Pattern.compile("^No visibility rules match \"(.+)\"$");
    private static final Pattern SPOTLIGHT_COUNTS = Pattern.compile("^Posted (\\d+) \u00B7 Seen (\\d+) videos$");
    private static final Pattern COOLDOWN = Pattern.compile("^Cooldown: (\\d+)s per chat$");
    private static final Pattern PRIVATE_NOTES = Pattern.compile("^(\\d+) private notes? on this account$");
    private static final Pattern IDS = Pattern.compile("^(\\d+) ID\\(s\\): (.+)$");
    private static final Pattern STYLE_REMOVE = Pattern.compile("^(\\d+) hidden of (\\d+) optional controls \u00B7 244 visibility rules by screen$");
    private static final Pattern RULE_ROW = Pattern.compile("^(Hidden|Shown) \u00B7 label \u201C(.+)\u201D \u00B7 (prefix|exact) \u00B7 (.+)$");
    private static final Pattern EVERY_H = Pattern.compile("^Every (\\d+) h$");
    private static final Pattern DAILY = Pattern.compile("^Daily (\\d\\d:\\d\\d)$");
    private static final Pattern NEXT_TRIGGER = Pattern.compile("^Next \\((.+)\\): (.+?)( \\(inexact \u2014 allow exact alarms\\))?$");
    private static final Pattern LAST_RUN = Pattern.compile("^Last run: (.+)$");
    private static final Pattern NEXT_RUN = Pattern.compile("^Next run: (.+) \\(every (\\d+) min\\)$");
    private static final Pattern LAST_UPLOAD = Pattern.compile("^Last upload: (.+)$");

    private Loc() {}

    public static boolean turkish() {
        try {
            return Prefs.getIntRaw(PREF_KEY, LANG_EN) == LANG_TR;
        } catch (Throwable t) {
            return false;
        }
    }

    public static Locale locale() {
        return turkish() ? Locale.forLanguageTag("tr") : Locale.US;
    }

    public static String languageCode() {
        return turkish() ? "tr" : "en";
    }

    public static String languageLabel() {
        return OPTION_LABELS[turkish() ? LANG_TR : LANG_EN];
    }

    /**
     * Applies the selected language to Snapchat itself so native screens use Snapchat's bundled
     * resources (split_config.tr / en). Android 13+ uses the framework per-app LocaleManager; older
     * releases fall back to process default locale + application Resources configuration.
     */
    public static void syncAppLocale(Context context) {
        if (context == null) return;
        // Only act when the App language patch option (or an in-app choice) is present;
        // otherwise Snapchat's own locale stays under system control.
        if (!Prefs.hasLanguageChoice()) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        final String tag = turkish() ? "tr" : "en";
        boolean applied = false;
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                applied = Api33.apply(app, tag);
            } catch (Throwable t) {
                Log.w("ChapChapLocale", "LocaleManager failed for " + tag + ": " + t);
            }
        }
        if (!applied) applyLegacyLocale(app, tag);
    }

    private static void applyLegacyLocale(Context app, String tag) {
        try {
            Locale target = "tr".equals(tag) ? Locale.forLanguageTag("tr") : Locale.forLanguageTag("en");
            Locale.setDefault(target);
            Resources res = app.getResources();
            Configuration cfg = new Configuration(res.getConfiguration());
            cfg.setLocale(target);
            res.updateConfiguration(cfg, res.getDisplayMetrics());
            Log.i("ChapChapLocale", "Legacy locale applied: " + tag);
        } catch (Throwable t) {
            Log.w("ChapChapLocale", "Legacy locale failed: " + t);
        }
    }

    private static final class Api33 {
        static boolean apply(Context app, String tag) {
            android.app.LocaleManager lm = (android.app.LocaleManager) app.getSystemService(Context.LOCALE_SERVICE);
            if (lm == null) return false;
            android.os.LocaleList current = lm.getApplicationLocales();
            String cur = current == null || current.isEmpty() ? "" : current.toLanguageTags();
            if (tag.equalsIgnoreCase(cur) || cur.toLowerCase(Locale.ROOT).startsWith(tag + "-")) {
                Log.i("ChapChapLocale", "Per-app locale already " + tag);
                return true;
            }
            lm.setApplicationLocales(android.os.LocaleList.forLanguageTags(tag));
            Log.i("ChapChapLocale", "Per-app locale set to " + tag + " (was " + cur + ")");
            return true;
        }
    }

    /** Uppercase using Turkish dotted-I rules when Turkish is selected. */
    public static String upper(CharSequence s) {
        String raw = t(s);
        return raw == null ? "" : raw.toUpperCase(locale());
    }

    public static String t(CharSequence s) {
        if (s == null) return null;
        String raw = s.toString();
        if (raw.isEmpty() || !turkish()) return raw;
        Map<String, String> map = dict();
        String hit = map.get(raw);
        if (hit != null) return hit;
        String pat = pattern(raw, map);
        return pat != null ? pat : raw;
    }

    public static String t(String s) {
        return t((CharSequence) s);
    }

    public static CharSequence[] arr(CharSequence[] items) {
        if (items == null) return null;
        CharSequence[] out = new CharSequence[items.length];
        for (int i = 0; i < items.length; i++) out[i] = t(items[i]);
        return out;
    }

    public static String[] arr(String[] items) {
        if (items == null) return null;
        String[] out = new String[items.length];
        for (int i = 0; i < items.length; i++) out[i] = t(items[i]);
        return out;
    }

    /** Count + noun; English pluralizes, Turkish keeps the singular noun after a number. */
    public static String count(int n, String singular, String plural) {
        if (!turkish()) return n + " " + (n == 1 ? singular : plural);
        return n + " " + t(singular);
    }

    private static Map<String, String> dict() {
        Map<String, String> m = dict;
        if (m != null) return m;
        synchronized (Loc.class) {
            if (dict == null) {
                HashMap<String, String> load = new HashMap<>(8192);
                try {
                    TrStrings.fill(load);
                } catch (Throwable ignored) {
                }
                dict = load;
            }
            return dict;
        }
    }

    private static String pattern(String raw, Map<String, String> map) {
        Matcher m = HIDE_QUOTED_LABELS.matcher(raw);
        if (m.matches()) return "\u201C" + m.group(1) + "\u201D etiketlerini gizle";
        m = HIDE_QUOTED.matcher(raw);
        if (m.matches()) return "\u201C" + m.group(1) + "\u201D \u00F6\u011Fesini gizle";
        m = ACTIVE_FRACTION.matcher(raw);
        if (m.matches()) return m.group(1) + " / " + m.group(2) + " etkin";
        m = PAUSED_KEPT.matcher(raw);
        if (m.matches()) return "Duraklat\u0131ld\u0131 \u00B7 " + m.group(1) + " tercih korunuyor";
        m = CATEGORY_ACTIVE.matcher(raw);
        if (m.matches()) {
            String tail = map.get(m.group(3));
            return m.group(1) + " / " + m.group(2) + " etkin \u00B7 " + (tail != null ? tail : m.group(3));
        }
        m = COUNT_CONTROLS_HIDDEN.matcher(raw);
        if (m.matches()) return m.group(1) + " kontrol gizli";
        m = SAVED_COUNT.matcher(raw);
        if (m.matches()) return m.group(1) + " sakland\u0131 \u00B7 " + m.group(2) + " yerel olarak silindi";
        m = TAP_TO.matcher(raw);
        if (m.matches()) return "enable".equals(m.group(1)) ? "Etkinle\u015Ftirmek i\u00E7in dokun" : "Devre d\u0131\u015F\u0131 b\u0131rakmak i\u00E7in dokun";
        m = RESULTS_COUNT.matcher(raw);
        if (m.matches()) return "SONU\u00C7LAR \u00B7 " + m.group(1);
        m = BLURB_RATIO.matcher(raw);
        if (m.matches()) {
            String head = map.get(m.group(1));
            return (head != null ? head : m.group(1)) + " \u00B7 " + m.group(2) + "/" + m.group(3);
        }
        m = PAUSED_DETAIL.matcher(raw);
        if (m.matches()) return m.group(1) + " kay\u0131tl\u0131 tercih korunuyor; g\u00F6r\u00FCn\u00FCrl\u00FCk filtreleri Devam ettir'e kadar ask\u0131ya al\u0131nd\u0131.";
        m = REMOVE_JUMP.matcher(raw);
        if (m.matches()) return m.group(1) + " kontrol gizli \u00B7 ekrana g\u00F6re g\u00F6r\u00FCn\u00FCrl\u00FCk kurallar\u0131";
        m = LOCAL_COPIES.matcher(raw);
        if (m.matches()) return "Yerel kopyalar \u00B7 " + m.group(1) + " favori";
        m = RESET_DEFAULT.matcher(raw);
        if (m.matches()) {
            String title = map.get(m.group(1));
            return (title != null ? title : m.group(1)) + " varsay\u0131lana s\u0131f\u0131rland\u0131";
        }
        m = MESSAGES_KEPT.matcher(raw);
        if (m.matches()) return m.group(1) + " mesaj sakland\u0131";
        m = DELETED_KEPT.matcher(raw);
        if (m.matches()) return m.group(1) + " silinen mesaj sakland\u0131, bu telefonda tutuluyor.";
        m = PENDING_REMINDERS.matcher(raw);
        if (m.matches()) return m.group(1) + " bekleyen yerel hat\u0131rlat\u0131c\u0131:";
        m = NO_JUMP.matcher(raw);
        if (m.matches()) return "H\u0131zl\u0131 atlamada \"" + m.group(1) + "\" i\u00E7in e\u015Fle\u015Fme yok";
        m = PRESETS_RATIO.matcher(raw);
        if (m.matches()) return m.group(1) + " yerle\u015Fik \u00B7 " + m.group(2) + " \u00F6zel \u00B7 " + m.group(3) + " / " + m.group(4) + " etkin";
        m = ACTIVE_SHOWN.matcher(raw);
        if (m.matches()) return m.group(1) + " / " + m.group(2) + " etkin \u00B7 " + m.group(3) + " g\u00F6steriliyor";
        m = NO_FEATURES.matcher(raw);
        if (m.matches()) return "\"" + m.group(1) + "\" ile e\u015Fle\u015Fen \u00F6zellik yok";
        m = HIDDEN_CATALOGUE.matcher(raw);
        if (m.matches()) return m.group(1) + " \u00F6\u011Fe katalogdan gizlendi";
        m = REMOVE_HEADER.matcher(raw);
        if (m.matches()) return m.group(2) + " iste\u011Fe ba\u011Fl\u0131 kontrolden " + m.group(1) + " tanesi gizli";
        m = REMOVE_SCREEN.matcher(raw);
        if (m.matches()) return m.group(1) + " gizli \u00B7 " + m.group(2) + " e\u015Fle\u015Fen uygun kural";
        m = NO_RULES.matcher(raw);
        if (m.matches()) return "\"" + m.group(1) + "\" ile e\u015Fle\u015Fen g\u00F6r\u00FCn\u00FCrl\u00FCk kural\u0131 yok";
        m = SPOTLIGHT_COUNTS.matcher(raw);
        if (m.matches()) return "G\u00F6nderilen " + m.group(1) + " \u00B7 G\u00F6r\u00FClen " + m.group(2) + " video";
        m = COOLDOWN.matcher(raw);
        if (m.matches()) return "Sohbet ba\u015F\u0131na bekleme: " + m.group(1) + " sn";
        m = PRIVATE_NOTES.matcher(raw);
        if (m.matches()) return m.group(1) + " bu hesapta \u00F6zel not";
        m = IDS.matcher(raw);
        if (m.matches()) return m.group(1) + " kimlik: " + m.group(2);
        m = STYLE_REMOVE.matcher(raw);
        if (m.matches()) return m.group(2) + " iste\u011Fe ba\u011Fl\u0131 kontrolden " + m.group(1) + " gizli \u00B7 ekrana g\u00F6re 244 g\u00F6r\u00FCn\u00FCrl\u00FCk kural\u0131";
        m = RULE_ROW.matcher(raw);
        if (m.matches()) {
            String state = "Hidden".equals(m.group(1)) ? "Gizli" : "G\u00F6r\u00FCn\u00FCr";
            String mode = "prefix".equals(m.group(3)) ? "\u00F6nek" : "tam";
            return state + " \u00B7 etiket \u201C" + m.group(2) + "\u201D \u00B7 " + mode + " \u00B7 " + m.group(4);
        }
        m = EVERY_H.matcher(raw);
        if (m.matches()) return "Her " + m.group(1) + " saat";
        m = DAILY.matcher(raw);
        if (m.matches()) return "G\u00FCnl\u00FCk " + m.group(1);
        m = NEXT_TRIGGER.matcher(raw);
        if (m.matches()) return "Sonraki (" + m.group(1) + "): " + m.group(2) + (m.group(3) != null ? " (kesin de\u011Fil \u2014 kesin alarmlara izin ver)" : "");
        m = LAST_RUN.matcher(raw);
        if (m.matches()) return "Son \u00E7al\u0131\u015Ft\u0131rma: " + ("never".equalsIgnoreCase(m.group(1).trim()) ? "hen\u00FCz yok" : m.group(1));
        m = NEXT_RUN.matcher(raw);
        if (m.matches()) return "Sonraki \u00E7al\u0131\u015Ft\u0131rma: " + m.group(1) + " (her " + m.group(2) + " dk)";
        m = LAST_UPLOAD.matcher(raw);
        if (m.matches()) return "Son y\u00FCkleme: " + m.group(1);
        return null;
    }
}
