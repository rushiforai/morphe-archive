package app.template.extension.mydialog;

/** Typed MyDialog Morphe switches. Keys are stable and used by both UI and hooks. */
public final class MyDialogSettings {
    public static final String APPSFLYER = "mydialog_appsflyer";
    public static final String CLEVERTAP = "mydialog_clevertap";
    public static final String FIREBASE_PERFORMANCE = "mydialog_firebase_performance";
    public static final String FIREBASE_INAPP = "mydialog_firebase_inapp";
    public static final String BEACONS = "mydialog_hardened_beacons";
    public static final String HIDDEN_FLAGS = "mydialog_hidden_flags";
    public static final String AI_FAB = "mydialog_remove_ai_fab";
    public static final String BANNERS = "mydialog_suppress_banners";
    public static final String RATING = "mydialog_suppress_rating";
    /** Theme preset name: Light (identity) / Dark / AMOLED. */
    public static final String THEME = "mydialog_theme";

    private MyDialogSettings() {
    }
}
