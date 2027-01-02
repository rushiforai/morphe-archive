package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Marks settings as "New" after an update, until the page they are on has been opened. Someone who
 * skips versions sees everything that was added since the one they had. A first install sees none.
 */
final class RamblerNewSettings {
    /**
     * The settings that came with each release. Add new ones here with the version they first ship
     * in, in the order they have on their page. Only for new things: not for a setting that was
     * renamed, moved or improved.
     */
    private static final Item[] ITEMS = {
            new Item(RamblerSettingsCatalog.KEY_UI_ACCENT_COLOR, null, "4.3.0-dev.1"),
            new Item("local_asr_engine", RamblerEnhancementsActivity.SECTION_LOCAL_ASR,
                    "4.3.0-dev.3"),
            new Item("local_asr_language", RamblerEnhancementsActivity.SECTION_LOCAL_ASR,
                    "4.3.0-dev.4"),
            new Item("local_asr_suggest", RamblerEnhancementsActivity.SECTION_LOCAL_ASR,
                    "4.3.0-dev.4"),
            new Item("local_asr_paragraphs", RamblerEnhancementsActivity.SECTION_LOCAL_ASR,
                    "4.3.0-dev.5"),
            new Item("local_asr_mic_swipe", RamblerEnhancementsActivity.SECTION_LOCAL_ASR,
                    "4.3.0-dev.6"),
            new Item("swap_toolbar_mic_menu", RamblerEnhancementsActivity.SECTION_BEHAVIOR,
                    "4.3.0-dev.6"),
    };

    /** The settings that stand for a page that is new as a whole. */
    private static final Set<String> NEW_PAGE_KEYS = Collections.singleton("local_asr_engine");

    static final String PREF_KEY_VERSION = "rambler_enh_new_settings_version";
    static final String PREF_KEY_NOT_OPENED = "rambler_enh_new_settings_not_opened";
    /** The last version before this was kept, for anyone whose settings don't say more. */
    private static final String OLDEST_VERSION = "4.2.0";
    private static final Pattern VERSION =
            Pattern.compile("v?(\\d{1,4})\\.(\\d{1,4})\\.(\\d{1,4})(?:-dev\\.(\\d{1,4}))?");
    private static final long UNKNOWN = -1;
    private static final int STABLE = 99_999;

    static final class Item {
        final String key;
        /** The page it is on, or null for the main page. */
        final String section;
        final String since;

        Item(String key, String section, String since) {
            this.key = key;
            this.section = section;
            this.since = since;
        }
    }

    private RamblerNewSettings() {
    }

    static Item[] items() {
        return ITEMS.clone();
    }

    /** Takes note of an update. Called each time the settings are opened. */
    static void onSettingsOpened(Context context) {
        onSettingsOpened(context, BuildConfig.PATCH_VERSION, isFirstInstall(context));
    }

    static void onSettingsOpened(Context context, String version, boolean firstInstall) {
        try {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
            long current = parse(version);
            if (prefs == null || current == UNKNOWN) {
                return;
            }
            // A test build can already have settings of the release that comes next.
            String newest = version;
            for (Item item : ITEMS) {
                if (parse(item.since) > parse(newest)) {
                    newest = item.since;
                }
            }
            String noted = prefs.getString(PREF_KEY_VERSION, null);
            // Going back to an older version and forward again shows nothing twice.
            if (noted != null && parse(noted) >= parse(newest)) {
                return;
            }
            Set<String> notOpened = new HashSet<String>(notOpened(prefs));
            if (noted != null || !firstInstall) {
                long before = parse(noted != null ? noted : versionBefore(prefs));
                for (Item item : ITEMS) {
                    if (parse(item.since) > before) {
                        notOpened.add(item.key);
                    }
                }
            }
            prefs.edit()
                    .putString(PREF_KEY_VERSION, newest)
                    .putStringSet(PREF_KEY_NOT_OPENED, notOpened)
                    .apply();
        } catch (Throwable t) {
            RamblerLog.w("RamblerNewSettings", "New settings not marked", t);
        }
    }

    /** Earlier versions didn't keep their number, but some left a setting that only they had. */
    private static String versionBefore(SharedPreferences prefs) {
        if (prefs.contains(RamblerEnhancementsSettings.PREF_KEY_VOICE_ENGINE)
                || prefs.contains(RamblerEnhancementsSettings.PREF_KEY_LOCAL_ASR_LANGUAGE)) {
            return "4.3.0-dev.3";
        }
        return prefs.contains(RamblerEnhancementsSettings.PREF_KEY_UI_ACCENT_COLOR)
                ? "4.3.0-dev.2" : OLDEST_VERSION;
    }

    static boolean isNew(Context context, String key) {
        return key != null
                && notOpened(RamblerEnhancementsSettings.preferencesOrNull(context)).contains(key);
    }

    /** The first new setting on a page that can be seen there right now, or null. */
    static String firstNewIn(Context context, String section) {
        Set<String> notOpened =
                notOpened(RamblerEnhancementsSettings.preferencesOrNull(context));
        if (section == null || notOpened.isEmpty()) {
            return null;
        }
        for (Item item : ITEMS) {
            if (section.equals(item.section) && notOpened.contains(item.key)
                    && isShown(context, item.key)) {
                return item.key;
            }
        }
        return null;
    }

    /** The row to lead to, or null when the top of the page is right: the whole page is new. */
    static String rowToShow(Context context, String section) {
        String key = firstNewIn(context, section);
        return NEW_PAGE_KEYS.contains(key == null ? "" : key) ? null : key;
    }

    /** Some settings only appear once there is something to choose. */
    private static boolean isShown(Context context, String key) {
        switch (key) {
            case "local_asr_language":
            case "local_asr_paragraphs":
                return !RamblerTinyAsrModels.installedPacks(context).isEmpty();
            case "local_asr_suggest":
                return !RamblerTinyAsrModels.spokenLanguages(context).isEmpty();
            case "local_asr_mic_swipe":
                return RamblerDynamicConfig.MIC_ICON_HOOKED;
            case "swap_toolbar_mic_menu":
                return RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        || RamblerDynamicConfig.FEATURE_LOCAL_TINYASR;
            default:
                return true;
        }
    }

    static void markOpened(Context context, String key) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        Set<String> notOpened = new HashSet<String>(notOpened(prefs));
        if (notOpened.remove(key)) {
            prefs.edit().putStringSet(PREF_KEY_NOT_OPENED, notOpened).apply();
        }
    }

    private static Set<String> notOpened(SharedPreferences prefs) {
        try {
            Set<String> keys = prefs == null ? null : prefs.getStringSet(PREF_KEY_NOT_OPENED, null);
            return keys == null ? Collections.<String>emptySet() : keys;
        } catch (ClassCastException damaged) {
            return Collections.emptySet();
        }
    }

    /** A number that is higher for a later version. A release comes after its test versions. */
    static long parse(String version) {
        Matcher parts = VERSION.matcher(version == null ? "" : version);
        if (!parts.matches()) {
            return UNKNOWN;
        }
        long number = 0;
        for (int i = 1; i <= 3; i++) {
            number = number * 10_000 + Integer.parseInt(parts.group(i));
        }
        String test = parts.group(4);
        return number * 100_000 + (test == null ? STABLE : Integer.parseInt(test));
    }

    private static boolean isFirstInstall(Context context) {
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return info.firstInstallTime == info.lastUpdateTime;
        } catch (Throwable unavailable) {
            return true;
        }
    }
}
