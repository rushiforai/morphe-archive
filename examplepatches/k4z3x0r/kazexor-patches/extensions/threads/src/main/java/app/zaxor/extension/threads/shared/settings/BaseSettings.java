/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Forked from MorpheApp/morphe-patches (GPL-3.0), by way of
 * icysymmetra/tiktok-patches-for-morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Imported carrying no notice of its own. Morphe hard forked ReVanced, so parts of
 * this file may originate there.
 */
package app.zaxor.extension.threads.shared.settings;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static app.zaxor.extension.threads.shared.settings.Setting.parent;

import app.zaxor.extension.threads.shared.Logger;

/**
 * Settings shared across multiple apps.
 * <p>
 * To ensure this class is loaded when the UI is created, app specific setting bundles should extend
 * or reference this class.
 */
public class BaseSettings {
    public static final BooleanSetting DEBUG = new BooleanSetting("morphe_debug", FALSE);
    public static final StringSetting DEBUG_LOG_FILTERS = new StringSetting("morphe_debug_log_filters", "all", false, false);
    public static final BooleanSetting CAPTURE_JAVA_CRASHES =
            new BooleanSetting("morphe_capture_java_crashes", FALSE, true);
    public static final BooleanSetting DEBUG_STACKTRACE = new BooleanSetting("morphe_debug_stacktrace", FALSE, parent(DEBUG));
    /**
     * Whether a failure inside the bundle is also put on screen while {@link #DEBUG} is on.
     * No confirmation dialog: the message it carried named a string resource this bundle does
     * not ship, and the row that now exposes the switch would have raised an empty dialog.
     */
    public static final BooleanSetting DEBUG_TOAST_ON_ERROR = new BooleanSetting("morphe_debug_toast_on_error", TRUE);

    public static final IntegerSetting CHECK_ENVIRONMENT_WARNINGS_ISSUED = new IntegerSetting("morphe_check_environment_warnings_issued", 0, true, false);

    public static final EnumSetting<AppLanguage> MORPHE_LANGUAGE = new EnumSetting<>("morphe_language", AppLanguage.DEFAULT, true, "morphe_language_user_dialog_message");

    /**
     * Use the icons declared in the preferences created during patching. If no icons or styles are declared then this setting does nothing.
     */
    public static final BooleanSetting SHOW_MENU_ICONS = new BooleanSetting("morphe_show_menu_icons", TRUE, true);

    /**
     * The first time the app was launched with no previous app data (either a clean install, or after wiping app data).
     */
    public static final LongSetting FIRST_TIME_APP_LAUNCHED = new LongSetting("morphe_last_time_app_was_launched", -1L, false, false);

    public static final StringSetting EXPERIMENTAL_APP_CONFIRMED = new StringSetting("morphe_experimental_app_target_confirmed", "", false, false);

    /**
     * Pause HushThreads: from the next start every hook a setting controls takes Threads' own
     * path, and every saved value stays as it is. Edits made at patch time have no setting to ask
     * and stay in. Left out of backups, so restoring one never pauses a phone by surprise.
     */
    public static final BooleanSetting PAUSED = new BooleanSetting("hushthreads_paused", FALSE, true, false, null, null);

    /** Set by {@link HushThreadsPause} after three starts in a row crashed within a minute. */
    public static final BooleanSetting SAFE_MODE = new BooleanSetting("hushthreads_safe_mode", FALSE, true, false, null, null);

    /**
     * Whether Got it took the About your account notice off the top of the settings. It's the
     * screen's own state: no restart, and it stays out of settings files.
     */
    public static final BooleanSetting RISK_NOTICE_DISMISSED =
            new BooleanSetting("hushthreads_risk_notice_dismissed", FALSE, false, false, null, null);

    /**
     * Whether the HushThreads settings shortcut is in the menu Threads' launcher icon shows on a
     * long press (HushFacebook#146). It's one of the ways back into the settings, so a pause leaves
     * it as it's set, and it stays out of settings files and Reset to defaults.
     */
    public static final BooleanSetting SETTINGS_SHORTCUT =
            new BooleanSetting("zaxor_threads_settings_shortcut", TRUE, false, false, null, null);

    /** Whether the HushThreads row is in Threads' own settings. Another way in, kept like {@link #SETTINGS_SHORTCUT}. */
    public static final BooleanSetting SETTINGS_ROW =
            new BooleanSetting("zaxor_threads_settings_row", TRUE, false, false, null, null);

    /** Whether a long press on the Threads logo opens the settings. Another way in, kept like {@link #SETTINGS_SHORTCUT}. */
    public static final BooleanSetting SETTINGS_LOGO_PRESS =
            new BooleanSetting("zaxor_threads_settings_logo_press", TRUE, false, false, null, null);

    static {
        // HushThreads's own state and its diagnostics, which keep working while it is paused.
        Setting.keepWhenPaused(DEBUG, DEBUG_LOG_FILTERS, CAPTURE_JAVA_CRASHES, DEBUG_STACKTRACE,
                DEBUG_TOAST_ON_ERROR, CHECK_ENVIRONMENT_WARNINGS_ISSUED, MORPHE_LANGUAGE, SHOW_MENU_ICONS,
                FIRST_TIME_APP_LAUNCHED, EXPERIMENTAL_APP_CONFIRMED, PAUSED, SAFE_MODE, RISK_NOTICE_DISMISSED,
                SETTINGS_SHORTCUT, SETTINGS_ROW, SETTINGS_LOGO_PRESS);

        final long now = System.currentTimeMillis();

        if (FIRST_TIME_APP_LAUNCHED.savedValue() < 0) {
            Logger.printInfo(() -> "First launch of installation with no prior app data");
            FIRST_TIME_APP_LAUNCHED.save(now);
        }
    }
}
