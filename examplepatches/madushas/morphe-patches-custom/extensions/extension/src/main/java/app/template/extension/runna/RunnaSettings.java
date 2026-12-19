package app.template.extension.runna;

import app.template.extension.shared.settings.Setting;

/** Typed Runna Morphe switches. Keys are stable and used by both UI and hooks. */
public final class RunnaSettings {
    public static final String PRO_UNLOCK = "runna_pro_unlock";
    public static final String EMBRACE = "runna_disable_embrace";
    public static final String ITERABLE = "runna_disable_iterable";
    public static final String APPSFLYER = "runna_disable_appsflyer";
    public static final String MIXPANEL = "runna_disable_mixpanel";
    public static final String SENTRY = "runna_disable_sentry";
    public static final String EXPO_OTA = "runna_disable_expo_ota";
    public static final String FIREBASE_ANALYTICS = "runna_firebase_analytics";
    public static final String FACEBOOK_EVENTS = "runna_facebook_events";
    public static final String INTERCOM_EVENTS = "runna_intercom_events";
    /** JSON colour table (slot → "#RRGGBB"); empty means the stock Runna palette. */
    public static final String THEME_COLORS = "runna_theme_colors";
    /** JSON overlay table (global palette + per-overlay overrides); empty means stock. */
    public static final String OVERLAY_COLORS = "runna_overlay_colors";

    private RunnaSettings() {
    }

    /**
     * The switch registry. Shared by the settings screen and the expert switch
     * control receiver so both agree on keys, defaults and stock values.
     */
    public static Setting<?>[] definitions() {
        return new Setting<?>[] {
                new Setting<>(PRO_UNLOCK, Boolean.class, true, false, true),
                new Setting<>(EMBRACE, Boolean.class, true, false, true),
                new Setting<>(ITERABLE, Boolean.class, true, false, true),
                new Setting<>(APPSFLYER, Boolean.class, true, false, true),
                new Setting<>(MIXPANEL, Boolean.class, true, false, true),
                new Setting<>(SENTRY, Boolean.class, true, false, true),
                new Setting<>(EXPO_OTA, Boolean.class, true, false, true),
                new Setting<>(FIREBASE_ANALYTICS, Boolean.class, true, false, true),
                new Setting<>(FACEBOOK_EVENTS, Boolean.class, true, false, true),
                new Setting<>(INTERCOM_EVENTS, Boolean.class, true, false, true),
                new Setting<>(THEME_COLORS, String.class, "", "", true),
                new Setting<>(OVERLAY_COLORS, String.class, "", "", true),
        };
    }
}
