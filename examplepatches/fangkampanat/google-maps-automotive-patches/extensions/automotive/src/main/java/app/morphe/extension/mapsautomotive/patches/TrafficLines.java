package app.morphe.extension.mapsautomotive.patches;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keeps the traffic lines on the map when you zoom in close (part of the core patch, older map renderer).
 * <p>
 * Google's server lists the zoom levels that have traffic tiles, and Maps takes the highest one that is not above the
 * map's zoom. Close to the road, from about level 18, the lines were gone on a Dolphin and on an owner's car. So Maps
 * gets that list without the levels above {@link #CLOSEST}, for the traffic lines only: the tiles of that level stay on
 * the map from there on. Google's own list counts in automatic safe mode.
 */
@SuppressWarnings("unused")
public final class TrafficLines {
    private static final String TAG = "MorpheTrafficLines";
    /** The name of the traffic lines' tiles in Maps for cars. */
    private static final String TILES = "GMM_TRAFFIC_CAR";
    /**
     * The closest zoom level whose tiles are used. By the map's scale on the Dolphin, the lines were there at about level
     * 17.3 and gone one step closer, at about 18.3.
     */
    private static final int CLOSEST = 17;

    private static final Object GOOGLES = new Object();
    /** Google's list to the one in use, or {@link #GOOGLES} for itself. Maps makes new lists when Google's settings change. */
    private static final Map<Object, Object> used = Collections.synchronizedMap(new WeakHashMap<>());
    /** For the report: the last new list from Google, and what Maps got. Null before Maps asks. */
    private static volatile byte[] google, given;

    private TrafficLines() {
    }

    /**
     * Injection point: Maps looks up the zoom levels of [type]'s tiles, while it draws. Google's [list] holds [levels],
     * in ascending order.
     *
     * @return the list to use, or null where a shorter one has to be made from {@link #levels} and given to {@link #keep}.
     */
    public static Object list(Object list, Object type, byte[] levels) {
        if (!(type instanceof Enum) || !TILES.equals(((Enum<?>) type).name())) return list;
        Object known = used.get(list);
        if (known != null) return known == GOOGLES ? list : known;
        // Maps has no list yet.
        if (levels == null || levels.length == 0) return list;
        int kept = SafeMode.automatic() ? levels.length : kept(levels);
        boolean same = kept == 0 || kept == levels.length;
        remember(levels, same ? levels : Arrays.copyOf(levels, kept));
        if (!same) return null;
        used.put(list, GOOGLES);
        return list;
    }

    /** Injection point: the levels of the shorter list. */
    public static int[] levels(byte[] levels) {
        int[] shorter = new int[kept(levels)];
        for (int i = 0; i < shorter.length; i++) shorter[i] = levels[i];
        return shorter;
    }

    /** Injection point: [shorter] is used in place of Google's [list] from now on. */
    public static void keep(Object list, Object shorter) {
        used.put(list, shorter);
    }

    private static int kept(byte[] levels) {
        int kept = 0;
        while (kept < levels.length && levels[kept] <= CLOSEST) kept++;
        return kept;
    }

    private static void remember(byte[] levels, byte[] inUse) {
        boolean known = Arrays.equals(google, levels) && Arrays.equals(given, inUse);
        google = levels;
        given = inUse;
        if (!known) ReportLog.i(TAG, "Google's zoom levels " + Arrays.toString(levels) + ", in use " + Arrays.toString(inUse));
    }

    /** For the problem report (main process): Google's zoom levels for the traffic lines and those in use, null before Maps asks. */
    static JSONObject report() throws JSONException {
        return new JSONObject().put("google_zooms", json(google)).put("zooms_in_use", json(given));
    }

    private static Object json(byte[] levels) {
        if (levels == null) return JSONObject.NULL;
        JSONArray array = new JSONArray();
        for (byte level : levels) array.put((int) level);
        return array;
    }
}
