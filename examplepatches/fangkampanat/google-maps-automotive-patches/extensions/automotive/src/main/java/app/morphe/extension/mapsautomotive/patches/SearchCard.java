package app.morphe.extension.mapsautomotive.patches;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * The home screen's search card opens collapsed (patch "Search card starts collapsed", off by default).
 * <p>
 * The card's state objects store {@link #startCollapsed} into their "collapsed" choice when they are made and
 * reset, so the card opens as the search box only; its chevron still expands it. False (Maps' own value) while
 * the switch is off. Decided once per process; a switch change applies after a restart.
 */
@SuppressWarnings("unused")
public final class SearchCard {
    private static final String TAG = "MorpheSearchCard";

    /** Whether this process opens the card collapsed, null before Maps made a card state. */
    private static volatile Boolean on;
    /** How often Maps made or reset a card state. */
    private static volatile int resets;

    private SearchCard() {
    }

    /** Injection point: the card state's constructor and reset. True while the feature is on. */
    public static boolean startCollapsed() {
        resets++;
        Boolean feature = on;
        if (feature == null) feature = decide();
        return feature;
    }

    private static synchronized boolean decide() {
        Boolean feature = on;
        if (feature == null) {
            try {
                feature = SafeMode.on(SafeMode.SEARCH_CARD_COLLAPSED);
            } catch (Throwable error) {
                feature = false;
                ReportLog.w(TAG, "switch not read, card as Maps opens it", error);
            }
            on = feature;
            ReportLog.i(TAG, "search card starts " + (feature ? "collapsed" : "as Maps opens it (switched off)"));
        }
        return feature;
    }

    /** For the problem report (main process): whether this process opens the card collapsed, and how often Maps reset it. */
    static JSONObject report() throws JSONException {
        Boolean feature = on;
        return new JSONObject()
                .put("on", feature != null ? feature : JSONObject.NULL)
                .put("resets", resets);
    }
}
