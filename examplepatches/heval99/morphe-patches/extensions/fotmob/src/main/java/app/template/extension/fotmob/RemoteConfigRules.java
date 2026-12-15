package app.template.extension.fotmob;

/**
 * The FotMob Remote Config booleans that Patch settings switches force, as plain data (no Android
 * calls, so it is unit tested). Each rule is: the Remote Config key, the switch that forces it, and
 * the value it is forced to while that switch is on. A key is forced only while its switch is on and
 * registered, so an unselected patch (unknown switch, answered off) leaves the key stock.
 */
final class RemoteConfigRules {
    /** key, feature id, forced value. */
    static final String[][] RULES = {
        // Match page betting insight: false makes FotMob show "not applicable".
        {"betting_insight_enabled", "fotmob.hide_betting_content", "0"},
        // Live match notification: false makes FotMob treat the feature as unavailable.
        {"android_enable_live_update_notifications", "fotmob.disable_live_match_notification", "0"},
        // FotMob+ resubscribe sheet for lapsed subscribers: false makes FotMob skip it ("not enabled").
        {"fotmobplus_show_expire_sheet", "fotmob.disable_plus_promo_popup", "0"},
    };

    private RemoteConfigRules() {
    }

    /** The switch that forces [key], or null when no rule covers it. */
    static String featureFor(String key) {
        if (key == null) return null;
        for (String[] rule : RULES) {
            if (rule[0].equals(key)) return rule[1];
        }
        return null;
    }

    /** The value (0 or 1) [key] is forced to, or -1 when no rule covers it. */
    static int valueFor(String key) {
        if (key == null) return -1;
        for (String[] rule : RULES) {
            if (rule[0].equals(key)) return Integer.parseInt(rule[2]);
        }
        return -1;
    }
}
