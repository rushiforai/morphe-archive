package app.template.extension.sofascore;

import android.os.Bundle;

import org.json.JSONObject;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * "Block promo alerts": the push rule of Sofascore's promotional notifications. A push carries its
 * payload as the JSON string "notification"; its "open" object names the screen the alert opens in
 * "target". Messages without that key (data-only pings and syncs) and every other target pass.
 */
@SuppressWarnings("unused")
public final class PromoAlerts {

    static final String FEATURE = "sofascore.block_promo_alerts";

    /** The open targets of promotional pushes: offers, surveys, challenges and campaign pages. */
    private static final String[] PROMO_TARGETS = {
        "subscriptions", "survey", "ticket-selection", "weekly-challenge-leaderboard", "fantasy-competition",
        "fantasy-competition-create", "sofascore-season", "featured-tournament", "historical-season",
        "pots-highest-rating", "pots-most-awards", "pots-top-leagues",
    };

    /**
     * Patched into FCMListenerService.onMessageReceived behind the switch: true makes the receiver
     * return before it posts anything. The message bundle is RemoteMessage's own Bundle field.
     */
    public static boolean blocksPush(Bundle message) {
        try {
            return message != null && blocksPush(message.getString("notification"));
        } catch (Throwable failure) {
            HevalSettings.reportFailure(FEATURE, failure);
            return false;
        }
    }

    /** The rule, pure: {@code json} is the push's "notification" JSON, or null when it has none. */
    static boolean blocksPush(String json) {
        if (json == null || json.isEmpty()) return false;
        try {
            JSONObject open = new JSONObject(json).optJSONObject("open");
            if (open == null) return false;
            String target = open.optString("target", "");
            for (String promo : PROMO_TARGETS) {
                if (promo.equals(target)) return true;
            }
            return false;
        } catch (Throwable failure) {
            // An unreadable payload is stock: only a push that clearly is a promotion is dropped.
            return false;
        }
    }

    private PromoAlerts() { }
}
