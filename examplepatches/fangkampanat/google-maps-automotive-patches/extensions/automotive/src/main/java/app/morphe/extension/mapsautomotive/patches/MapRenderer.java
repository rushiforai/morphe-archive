package app.morphe.extension.mapsautomotive.patches;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Keeps Maps on its older map renderer (part of the core patch).
 * <p>
 * Maps has two: the older one ("Legacy Renderer" in Maps' own dump) and a newer native one ("Shared Renderer"). Google's
 * server can switch a car to the newer one, from the next start of Maps. There our vehicle models never show, as
 * Maps' code reads: it loads the car, then waits for a signal that only the older renderer gives, so the arrow stays
 * (issue #44). Our other features were tried on the older one only.
 * <p>
 * So Maps reads "older" wherever it asks for Google's switch: at start, and in its requests for Google's settings and for
 * offline maps, which say which renderer is in use. Maps itself then turns off what belongs to the newer one. Google's
 * switch stays stored, and counts in automatic safe mode.
 */
@SuppressWarnings("unused")
public final class MapRenderer {
    private static final String TAG = "MorpheMapRenderer";

    /**
     * Google's switch for the newer renderer: the one stored for this start and the server's last one. Null before Maps
     * asks. Where it is on, Maps can still take the older one: a second switch of Google's (ague.aH) makes it look the
     * graphics chip up in a list first.
     */
    private static volatile Boolean atStart, now;
    /** The one that draws, by Maps' own answer. Null before Maps asks. */
    private static volatile Boolean newer;

    private MapRenderer() {
    }

    /** Injection point: Maps reads Google's switch that was stored for this start. */
    public static boolean atStart(boolean google) {
        Boolean known = atStart;
        if (known == null || known != google) {
            atStart = google;
            ReportLog.i(TAG, "Google's switch for this start: " + name(google));
        }
        return google && SafeMode.automatic();
    }

    /** Injection point: Maps reads Google's switch in the server's settings. */
    public static boolean now(boolean google) {
        Boolean known = now;
        if (known == null || known != google) {
            now = google;
            ReportLog.i(TAG, "Google's switch from the server: " + name(google));
        }
        return google && SafeMode.automatic();
    }

    /** Injection point: Maps answers whether the newer renderer draws. */
    public static void draws(boolean newerOne) {
        Boolean known = newer;
        if (known != null && known == newerOne) return;
        newer = newerOne;
        ReportLog.i(TAG, "the " + name(newerOne) + " renderer draws");
    }

    private static String name(Boolean newerOne) {
        return newerOne == null ? null : newerOne ? "newer" : "older";
    }

    /** For the problem report (main process): "older" or "newer", null where Maps has not asked yet. */
    static JSONObject report() throws JSONException {
        return new JSONObject()
                .put("draws", orNull(name(newer)))
                .put("google_at_start", orNull(name(atStart)))
                .put("google_now", orNull(name(now)));
    }

    private static Object orNull(Object value) {
        return value != null ? value : JSONObject.NULL;
    }
}
