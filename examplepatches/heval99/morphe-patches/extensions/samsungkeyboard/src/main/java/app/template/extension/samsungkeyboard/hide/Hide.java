// Based on bearinmindcat/morphe-patches (GPL-3.0), https://github.com/bearinmindcat/morphe-patches:
// extensions/samsungkeyboard/src/main/java/org/ungoogled/samsungkeyboard/Languages.java.
// Modified for Heval's Morphe Patches on 2026-12-20: only the list of languages waiting for a download taken,
// other hide switches added.

package app.template.extension.samsungkeyboard.hide;

import android.content.SharedPreferences;
import android.os.Build;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * The answers of the Samsung Keyboard hide patches (patches/samsungkeyboard/hide). Every answer is the keyboard's own
 * while the Patch settings switch behind it is off (or its patch was left out: an unknown switch reads as off).
 */
public final class Hide {
    static final String GALAXY_AI = "samsungkeyboard.hide_galaxy_ai";
    static final String TRANSLATE = "samsungkeyboard.hide_translate";
    static final String SAMSUNG_PASS = "samsungkeyboard.hide_samsung_pass";
    static final String STORE_LINKS = "samsungkeyboard.hide_store_links";
    static final String BITMOJI = "samsungkeyboard.hide_bitmoji";
    static final String PREDICTIVE_PROMPT = "samsungkeyboard.hide_predictive_prompt";

    /** The keyboard's list of languages still waiting for their predictive text download. */
    private static final String WAITING = "NEED_TO_DOWNLOAD_SELECTED_LANGUAGES";

    private Hide() {
    }

    /** Whether the settings row [key] is hidden (the row visibility checks answer "not shown" for it). */
    public static boolean settingsRow(String key) {
        if (key == null) return false;
        switch (key) {
            case "SETTINGS_WRITING_ASSIST":
            case "SETTINGS_DRAWING_ASSIST":
            case "SETTINGS_WRITING_ASSIST_TRANSLATION":
                return HevalSettings.isEnabled(GALAXY_AI);
            case "CONTACT_US":
                return HevalSettings.isEnabled(STORE_LINKS);
            default:
                return false;
        }
    }

    /** Whether the toolbar button [id] is dropped when the toolbar registers it. */
    public static boolean toolbarButton(String id) {
        if (id == null) return false;
        switch (id) {
            case "ai_writing":
            case "ai_expression":
                return HevalSettings.isEnabled(GALAXY_AI);
            case "translation":
            case "sogou_translation":
                return HevalSettings.isEnabled(TRANSLATE);
            case "com.samsung.android.authfw.samsungpass":
                return HevalSettings.isEnabled(SAMSUNG_PASS);
            default:
                return false;
        }
    }

    /** The region's list of toolbar apps to leave out, plus Bitmoji while its switch is on. */
    public static String toolbarAppList(String list) {
        if (!HevalSettings.isEnabled(BITMOJI)) return list;
        return (list == null ? "" : list) + ",bitmoji";
    }

    /**
     * The keyboard's reads of a string preference, from the methods that name its list of languages waiting for their
     * predictive text download. Off a Galaxy phone (where Samsung's server never delivers the download) that list reads
     * as empty while the switch is on, so the keyboard stops offering it. Every other read is passed through.
     */
    public static String waiting(SharedPreferences prefs, String key, String fallback) {
        if (WAITING.equals(key) && !"samsung".equalsIgnoreCase(Build.MANUFACTURER) && HevalSettings.isEnabled(PREDICTIVE_PROMPT)) {
            return fallback;
        }
        return prefs.getString(key, fallback);
    }
}
