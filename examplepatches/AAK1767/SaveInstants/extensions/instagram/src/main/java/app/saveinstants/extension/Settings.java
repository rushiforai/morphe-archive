/*
 * Copyright 2026 Save Instants contributors
 */
package app.saveinstants.extension;

import android.content.Context;
import android.content.SharedPreferences;

/** Preferences in a private file of Instagram's own data directory. */
public final class Settings {
    private static final String FILE = "save_instants_prefs";

    private Settings() {
    }

    private static SharedPreferences prefs() {
        Context context = Utils.getContext();
        if (context == null) throw new IllegalStateException("The application context has not arrived yet");
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static final class BoolSetting {
        private final String key;
        private final boolean fallback;

        BoolSetting(String key, boolean fallback) {
            this.key = key;
            this.fallback = fallback;
        }

        public boolean get() {
            return prefs().getBoolean(key, fallback);
        }

        public void save(boolean value) {
            prefs().edit().putBoolean(key, value).apply();
        }
    }

    public static final class StringSetting {
        private final String key;
        private final String fallback;

        StringSetting(String key, String fallback) {
            this.key = key;
            this.fallback = fallback;
        }

        public String get() {
            return prefs().getString(key, fallback);
        }

        public void save(String value) {
            prefs().edit().putString(key, value).apply();
        }
    }

    /** Capture received Instants while they are viewed. Off to start: the person turns it on. */
    public static final BoolSetting SAVE_INSTANTS = new BoolSetting("save_instants", false);

    /** Show a download button over Instagram's Instants viewer, where this Instagram build allows it. */
    public static final BoolSetting SHOW_VIEWER_BUTTON = new BoolSetting("show_viewer_button", true);

    static final BoolSetting CAMERA_GALLERY = new BoolSetting("camera_gallery", false);

    static final BoolSetting KEEP_INSTANTS_OFFLINE = new BoolSetting("keep_instants_offline", false);
    static final StringSetting OFFLINE_LIMIT_MIB = new StringSetting("offline_limit_mib", "250");

    /**
     * Comma-separated usernames (without @) to capture Instants from. Empty means everyone.
     */
    public static final StringSetting SAVE_INSTANTS_ALLOWLIST = new StringSetting("save_instants_allowlist", "");
}
