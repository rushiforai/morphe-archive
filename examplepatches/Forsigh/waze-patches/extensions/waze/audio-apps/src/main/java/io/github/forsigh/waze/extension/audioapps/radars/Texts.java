package io.github.forsigh.waze.extension.audioapps.radars;

import android.content.Context;
import android.os.LocaleList;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import io.github.forsigh.waze.extension.audioapps.settings.ForsighSettings;

/**
 * Every visible string and number, in Waze's language and units. The language is the one Waze's own
 * screens use (the app's resource configuration, which follows the system or per-app language); the
 * texts come from {@link Strings}. Units follow Waze's own setting (Settings > General > Units), read
 * from Waze at runtime: imperial shows feet, miles and mph. Digits stay Latin, as in Waze's map.
 */
final class Texts {
    /** Alert-distance levels, kept so the shared strings still resolve their labels. */
    static final int LEVEL_MODERATE = 1;
    static final int LEVEL_HEAVIER = 2;


    private Texts() {
    }

    // region language

    private static volatile String cachedLang;
    private static volatile long langReadAt;

    /**
     * Language key into {@link Strings}: the locale's language, "zh_TW" for Traditional Chinese.
     * Re-read every 2 s (the card draws often; a language change shows up almost at once).
     */
    static String lang() {
        long now = System.currentTimeMillis();
        String lang = cachedLang;
        if (lang == null || now - langReadAt > 2000) {
            lang = readLang();
            cachedLang = lang;
            langReadAt = now;
        }
        return lang;
    }

    private static String readLang() {
        String chosen = panelLang();
        if (!chosen.isEmpty()) {
            return chosen;
        }
        Locale locale = locale();
        String language = locale.getLanguage();
        if ("in".equals(language)) {
            return "id"; // Android still reports Indonesian under its legacy code
        }
        if ("no".equals(language)) {
            return "nb"; // Waze's Norwegian locale carries the older code
        }
        if ("zh".equals(language)) {
            String country = locale.getCountry();
            boolean traditional = "Hant".equals(locale.getScript())
                    || "TW".equals(country) || "HK".equals(country) || "MO".equals(country);
            return traditional ? "zh_TW" : "zh";
        }
        return language;
    }

    /** The language picked in Forsigh Patches ("zh_TW" style), empty when it follows Waze. */
    private static String panelLang() {
        try {
            Context context = Contexts.app();
            return context == null ? ""
                    : ForsighSettings.text(context, ForsighSettings.KEY_PANEL_LANG, "");
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static Locale locale() {
        String chosen = panelLang();
        if (!chosen.isEmpty()) {
            return Locale.forLanguageTag(chosen.replace('_', '-'));
        }
        try {
            Context context = Contexts.app();
            if (context != null) {
                LocaleList locales = context.getResources().getConfiguration().getLocales();
                if (!locales.isEmpty()) {
                    return locales.get(0);
                }
            }
        } catch (Throwable ignored) {
            // the default below is the same in practice
        }
        return Locale.getDefault();
    }

    private static String t(String key) {
        return Strings.get(key, lang());
    }

    /** A translated pattern filled with [args]; Locale.ROOT keeps digits Latin. */
    private static String f(String key, Object... args) {
        try {
            return String.format(Locale.ROOT, t(key), args);
        } catch (Throwable broken) {
            // a bad translation never breaks the screen: English instead
            try {
                return String.format(Locale.ROOT, Strings.get(key, "en"), args);
            } catch (Throwable ignored) {
                return Strings.get(key, "en");
            }
        }
    }

    /** One decimal with the locale's separator ("1,5" in French), Latin digits. */
    private static String decimal(double value) {
        String text = String.format(Locale.ROOT, "%.1f", value);
        char separator = '.';
        try {
            separator = DecimalFormatSymbols.getInstance(locale()).getDecimalSeparator();
        } catch (Throwable ignored) {
        }
        return separator == ',' ? text.replace('.', ',') : text;
    }

    // endregion

    // region units

    private static volatile boolean imperial;
    private static volatile long unitsReadAt;
    private static volatile Method unitsGetter;
    private static volatile boolean unitsBroken;
    /** The Radarmod sheet's unit choice: {@link #UNITS_WAZE}, {@link #UNITS_METRIC} or {@link #UNITS_IMPERIAL}. */
    static volatile int unitChoice;
    static final int UNITS_WAZE = 0;
    static final int UNITS_METRIC = 1;
    static final int UNITS_IMPERIAL = 2;

    /**
     * Whether Waze shows imperial units: Waze's own units helper (`sharedui.utils.f.c()` on 5.29, a
     * static getter returning the METRIC/IMPERIAL enum, found by shape). Re-read every 30 s so a change
     * in Waze's settings shows up; metric when it cannot be read. A unit picked in the Radarmod
     * sheet wins over Waze's.
     */
    static boolean imperial() {
        int choice = unitChoice;
        if (choice != UNITS_WAZE) {
            return choice == UNITS_IMPERIAL;
        }
        long now = System.currentTimeMillis();
        if (unitsBroken || now - unitsReadAt < 30_000) {
            return imperial;
        }
        unitsReadAt = now;
        try {
            Method getter = unitsGetter;
            if (getter == null) {
                for (Method m : Class.forName("com.waze.sharedui.utils.f").getDeclaredMethods()) {
                    if (Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 0
                            && m.getReturnType().isEnum()) {
                        Object[] values = m.getReturnType().getEnumConstants();
                        boolean hasImperial = false;
                        if (values != null) {
                            for (Object v : values) {
                                hasImperial |= "IMPERIAL".equals(((Enum<?>) v).name());
                            }
                        }
                        if (hasImperial) {
                            getter = m;
                            break;
                        }
                    }
                }
                if (getter == null) {
                    unitsBroken = true;
                    return imperial = false;
                }
                getter.setAccessible(true);
                unitsGetter = getter;
            }
            Object value = getter.invoke(null);
            imperial = value instanceof Enum && "IMPERIAL".equals(((Enum<?>) value).name());
        } catch (ClassNotFoundException | SecurityException t) {
            unitsBroken = true; // not this Waze build: metric for good
            imperial = false;
        } catch (Throwable t) {
            // Waze not ready yet (the getter reads its config): keep the last answer, retry in 30 s
        }
        return imperial;
    }

    /** Metres, kilometres, feet and miles as {@link #distance} writes them. */
    static String[] distanceUnits() {
        return new String[] {t("u_m"), t("u_km"), t("u_ft"), t("u_mi")};
    }

    /** A distance as Waze shows it while driving: "820 m", "1,4 km", "530 ft", "0.4 mi". */
    static String distance(int meters) {
        meters = Math.max(0, meters);
        if (imperial()) {
            if (meters < 161) { // under 0.1 mi
                return (Math.round(meters * 3.28084 / 10.0) * 10) + " " + t("u_ft");
            }
            double miles = meters / 1609.344;
            return (miles >= 10 ? String.valueOf(Math.round(miles)) : decimal(miles)) + " " + t("u_mi");
        }
        if (meters < 1000) {
            return (meters / 10 * 10) + " " + t("u_m");
        }
        double km = meters / 1000.0;
        return (km >= 100 ? String.valueOf(Math.round(km)) : decimal(km)) + " " + t("u_km");
    }

    /** A setting value in the sheet: exact meters ("1200 m"), or feet / hundredths of a mile. */
    static String settingDistance(long meters) {
        if (!imperial()) {
            return meters + " " + t("u_m");
        }
        if (meters < 161) {
            return Math.round(meters * 3.28084) + " " + t("u_ft");
        }
        String miles = String.format(Locale.ROOT, "%.2f", meters / 1609.344);
        return (decimal(1.5).indexOf(',') >= 0 ? miles.replace('.', ',') : miles) + " " + t("u_mi");
    }

    /** A km/h value in Waze's speed unit. */
    static int speed(int kmh) {
        return imperial() ? (int) Math.round(kmh / 1.609344) : kmh;
    }

    static String speedUnit() {
        return t(imperial() ? "u_mph" : "u_kmh");
    }

    // endregion

    // region settings entries

    static String modSection() {
        return t("mod_section");
    }

    /** The Alert distances row, and its sheet's title. */
    static String rowTitle() {
        return t("ad_title");
    }

    static String subtitle() {
        return t("ad_subtitle");
    }

    /** The Radarbot row, and its sheet's title: a product name, the same in every language. */
    static String radarmenuTitle() {
        return "Radarmod";
    }

    static String radarmenuSubtitle() {
        return t("rb_row_sub");
    }

    static String radarSheetSubtitle() {
        return t("rb_subtitle");
    }

    // endregion

    // region radarmod sheet

    static String radarsTitle() {
        return t("radars_title");
    }

    static String radarsCaption() {
        return t("radars_caption");
    }

    static String onOff(boolean on) {
        return t(on ? "on" : "off");
    }

    static String unitsTitle() {
        return t("units_title");
    }

    static String unitsCaption() {
        return t("units_caption");
    }

    /** Chip label of a unit choice: "Waze", "km/h" or "mph". */
    static String unitChoiceLabel(int choice) {
        return choice == UNITS_METRIC ? t("u_kmh") : choice == UNITS_IMPERIAL ? t("u_mph") : "Waze";
    }

    // endregion

    // region alert distances sheet

    static String levelShort(int level) {
        if (level == Texts.LEVEL_MODERATE) return t("lvl_moderate");
        if (level == Texts.LEVEL_HEAVIER) return t("lvl_heavier");
        return t("lvl_standard");
    }

    /** The row's subtitle: "Moderate (×1.5)". */
    static String levelLabel(int level) {
        if (level == Texts.LEVEL_MODERATE) return levelShort(level) + " (×" + decimal(1.5) + ")";
        if (level == Texts.LEVEL_HEAVIER) return levelShort(level) + " (×" + decimal(2.5) + ")";
        return levelShort(level);
    }

    static String priorityTitle() {
        return t("prio_title");
    }

    static String priorityCaption() {
        return t("prio_caption");
    }

    static String priority(String value) {
        switch (value) {
            case "POLICE": return t("prio_police");
            case "CAMERA": return t("prio_camera");
            case "ACCIDENT": return t("prio_accident");
            case "HAZARD": return t("prio_hazard");
            case "ZONE": return t("prio_zone");
            default: return t("prio_none");
        }
    }

    static String refreshTitle() {
        return t("refresh_title");
    }

    static String refreshCaption() {
        return t("refresh_caption");
    }

    static String refresh(long ms) {
        if (ms <= 0) return "Waze (2 " + t("u_min") + ")";
        if (ms % 60000 == 0) return (ms / 60000) + " " + t("u_min");
        return (ms / 1000) + " " + t("u_s");
    }

    static String key(int index) {
        switch (index) {
            case 0: return t("prio_police");
            case 1: return t("prio_hazard");
            case 2: return t("prio_accident");
            case 3: return t("key_traffic");
            case 4: return t("key_streets");
            case 5: return t("key_highways");
            case 6: return t("key_freeways");
            case 7: return t("key_blocked");
            case 8: return t("key_between");
            case 9: return t("key_cameras");
            default: return t("key_zones");
        }
    }

    /** Under a value Waze decides (Standard level, nothing set). */
    static String wazeDecides() {
        return t("waze_value");
    }

    /** Under a value set by hand. */
    static String custom() {
        return t("custom");
    }

    /** Under a value that comes from the level. */
    static String fromLevel() {
        return t("from_level");
    }

    /** Shown once something changed. */
    static String restart() {
        return t("restart");
    }

    static String done() {
        return t("done");
    }

    // endregion

    // region banner

    /**
     * The banner's line about the other alert: "Next: police · 820 m", or "Also: …" when it is nearer
     * than the one on the banner (police holds the banner over a nearer zone).
     */
    static String nextAlert(String kind, int meters, boolean nearer) {
        String what;
        if (kind == null) {
            what = t("k_zone");
        } else {
            switch (kind) {
                case "POLICE": what = t("k_police"); break;
                case "ACCIDENT": what = t("k_crash"); break;
                case "CAMERA": what = t("k_camera"); break;
                case "TRAFFIC_INFO": what = t("k_jam"); break;
                case "BLOCKED_LANE": what = t("k_blocked"); break;
                case "CLOSURE": what = t("k_closure"); break;
                case "DANGER_ZONE": what = t("k_danger"); break;
                default: what = t("k_hazard"); break;
            }
        }
        return f(nearer ? "also" : "next", what + " · " + distance(meters));
    }

    // endregion

    // region camera card

    /**
     * The card's title for a Radarbot type letter (see {@code Radars.TYPES}) and the record's limit;
     * null: a generic camera. Letters whose meaning is not settled read as a possible check.
     */
    static String cameraTitle(String type, int limit) {
        if (type == null) return t("cam_generic");
        switch (type) {
            case "F": return t("cam_fixed");
            case "S": return t(limit > 0 ? "cam_red_speed" : "cam_red");
            case "SC": return t("cam_section");
            case "FT": return t("cam_temp");
            case "C": return t("cam_check");
            case "U": return t("cam_tunnel");
            case "ME": return t("zone_mobile");
            case "PN": return t("zone_blackspot");
            case "AR": return t("cam_access");
            case "CM": return t("cam_belt");
            default: return t("cam_possible");
        }
    }

    static String sourceRadarbot() {
        return t("src_rb");
    }

    /** The line under a map icon's tap box: where the camera comes from. */
    static String mapIconSource() {
        return t("map_source");
    }

    static String reliability(boolean precise) {
        return f("reliability", t(precise ? "rel_high" : "rel_medium"));
    }

    // endregion
}
