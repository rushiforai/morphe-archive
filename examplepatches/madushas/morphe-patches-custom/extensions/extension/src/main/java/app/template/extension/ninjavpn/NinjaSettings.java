package app.template.extension.ninjavpn;

import app.template.extension.shared.settings.Setting;

/** Typed Ninja VPN Morphe preferences. Keys are stable and shared by UI and hooks. */
public final class NinjaSettings {
    /** Legacy single-favourite key; migrated into {@link #FAVOURITE_COUNTRIES}. */
    public static final String FAVOURITE_COUNTRY = "ninjavpn_favourite_country";
    /** Ordered comma-separated ISO codes. */
    public static final String FAVOURITE_COUNTRIES = "ninjavpn_favourite_countries";
    /** Comma-separated ISO codes hidden from the home server list. */
    public static final String HIDDEN_COUNTRIES = "ninjavpn_hidden_countries";
    /** Master switch for the star/hide buttons on native server rows. */
    public static final String NATIVE_CONTROLS = "ninjavpn_native_server_controls";
    /** Hides servers whose edge manifest entry is marked premium/Pro. */
    public static final String HIDE_PRO_SERVERS = "ninjavpn_hide_pro_servers";

    private NinjaSettings() {
    }

    public static Setting<?>[] definitions() {
        return new Setting<?>[] {
                new Setting<>(FAVOURITE_COUNTRY, String.class, "", "", true),
                new Setting<>(FAVOURITE_COUNTRIES, String.class, "", "", true),
                new Setting<>(HIDDEN_COUNTRIES, String.class, "", "", true),
                // default true (patch works out of the box), stock false (paused = stock UI).
                new Setting<>(NATIVE_CONTROLS, Boolean.class, true, false, true),
                new Setting<>(HIDE_PRO_SERVERS, Boolean.class, true, false, true),
        };
    }
}
