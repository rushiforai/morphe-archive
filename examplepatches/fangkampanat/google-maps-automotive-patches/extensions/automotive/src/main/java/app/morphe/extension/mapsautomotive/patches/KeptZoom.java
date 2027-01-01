package app.morphe.extension.mapsautomotive.patches;

/**
 * Keeps the zoom you set outside guidance until you tap the recenter button (patch "Zoom buttons", an owner's request).
 * <p>
 * Maps goes back to its own zoom each time its map comes back: after Home, another app or the car's camera. The zoom is
 * remembered here as you set it, with two fingers or the buttons, and Maps gets it again there. Maps shows its recenter
 * button as long as a zoom is set.
 * <p>
 * A larger pinch or a drag also moves the map, and Maps then stops following the car. As the map goes away, the place in its
 * middle is compared with where it was before you moved it. Near there, the map comes back to the car with your zoom.
 * Further away you were looking at another place: the map is left as Maps has it, and the zoom is forgotten.
 * <p>
 * It is forgotten too when Maps itself moves the map away, as for a search, or goes back to the car without it while the map
 * stays open, and when guidance starts, which has a zoom of its own. Main thread, except {@link #guidance}.
 */
@SuppressWarnings("unused")
public final class KeptZoom {
    private static final String TAG = "MorpheKeptZoom";
    /** Maps' names for the camera that follows the car, the only one that takes a zoom, and for the one left by hand. */
    private static final String FOLLOWING = "FOLLOWING", FREE = "FREE_MOVEMENT";
    /**
     * How far you may drag the map before it shows another place, in dp on the ground. About two heights of a car screen: at
     * the top of a tilted map a finger moves the ground much further than the finger goes.
     */
    private static final float DRAG = 2000;
    /**
     * A pinch closer moves the map as well, towards the fingers: they can be this many dp away from the middle. It counts for
     * at most so many times closer (three levels): a town you zoomed in to from far out is another place.
     */
    private static final float PINCH = 900, CLOSER = 8;

    /** The zoom you set last near the car, or null for Maps' own. */
    private static volatile Float zoom;
    /** The zoom named in the log. */
    private static Float logged;
    /** Identity of the map screen that got the zoom last. A new one starts without a zoom, which says nothing. */
    private static int screen;
    /** Maps' own value for the camera that follows the car, and the camera in use. */
    private static Object following, last;
    /** The middle of the map as you last touched it while it followed the car, and Maps' units in a dp then. */
    private static Object place;
    private static float placeUnits;
    /** Whether a touch is ending now, and whether the map left the car by such a touch. */
    private static boolean ending, byHand;
    /** Whether the map went away near the car after you had moved it by hand. */
    private static boolean wentNear;

    private KeptZoom() {
    }

    /** Injection point: you zoomed the map outside guidance. Called as a pinch ends, before the last finger goes up. */
    public static void set(float now) {
        if (now > 0 && !(is(last, FREE) && !byHand)) zoom = now;
    }

    /** Injection point: the first finger went down on a map with the [middle], at [units] in a dp. */
    public static void touchStarts(Object middle, float units) {
        if (!is(last, FOLLOWING)) return;
        place = middle;
        placeUnits = units;
    }

    /** Injection point: the last finger went up outside guidance. If the map moved, Maps leaves the car right after this. */
    public static void touchEnds() {
        ending = true;
    }

    /** Injection point: Maps is done with the first finger down or the last one up. */
    public static void touchDone() {
        ending = false;
    }

    /** Injection point: Maps leaves the car, because of the touch that is ending or for a place of its own. */
    public static void leaves() {
        byHand = ending && is(last, FOLLOWING);
        if (!byHand) drop("Maps shows another place");
    }

    /** Injection point: the map goes away. The place to measure from for {@link #stops}, or null if there is no need. */
    public static Object place() {
        return zoom != null && is(last, FREE) ? place : null;
    }

    /** Injection point: the map goes away with its middle [distance] units away from {@link #place}, at [units] in a dp. */
    public static void stops(float distance, float units) {
        float closer = Math.max(1, Math.min(placeUnits / units, CLOSER));
        String dp = Math.round(distance / units) + " dp away, limit " + Math.round(DRAG + PINCH * (closer - 1));
        wentNear = distance / units <= DRAG + PINCH * (closer - 1);
        if (wentNear) ReportLog.i(TAG, "still near the car, " + dp);
        else drop("another place, " + dp);
    }

    /** Injection point: a tap on the recenter button. */
    public static void forget() {
        drop("recenter button");
    }

    /** Injection point: whether Maps guides now. */
    public static void guidance(boolean on) {
        if (on) drop("guidance");
    }

    /**
     * Injection point: the map comes back with the camera [mode]. Null: leave it so. Else the zoom to use, with the camera
     * {@link #following}: you had left the car by hand, and not for another place.
     */
    public static Float returns(Object mode) {
        wentNear = false;
        if (following == null || !is(mode, FREE) || !byHand || !SafeMode.on(SafeMode.ZOOM_BUTTONS)) return null;
        return zoom;
    }

    /** Injection point: the camera for a zoom from {@link #returns}. */
    public static Object following() {
        return following;
    }

    /**
     * Injection point: the map of [controller] goes from the camera [before], or null, to [mode] without a zoom. The zoom to
     * use there, or null for Maps' own.
     */
    public static Float kept(Object controller, Object before, Object mode) {
        screen = System.identityHashCode(controller);
        if (!is(mode, FOLLOWING)) return null;
        // Back from another place, or from a search: a zoom for there is not for the car. Maps also does this as it closes a
        // screen that went away.
        if (before != null && !is(before, FOLLOWING) && !(wentNear && is(before, FREE))) drop("back from another place");
        Float now = zoom;
        if (now == null || !SafeMode.on(SafeMode.ZOOM_BUTTONS)) return null;
        if (!now.equals(logged)) {
            logged = now;
            ReportLog.i(TAG, "zoom " + now + " kept");
        }
        return now;
    }

    /** Injection point: the map of [controller] is about to use the camera [mode] with the zoom [used], null for Maps' own. */
    public static void seen(Object controller, Object mode, Float used) {
        last = mode;
        if (!is(mode, FOLLOWING)) return;
        following = mode;
        byHand = false;
        if (used == null && screen == System.identityHashCode(controller)) drop("Maps left it");
    }

    private static void drop(String reason) {
        if (zoom == null) return;
        zoom = null;
        logged = null;
        ReportLog.i(TAG, "Maps' own zoom again: " + reason);
    }

    private static boolean is(Object mode, String name) {
        return mode instanceof Enum && name.equals(((Enum<?>) mode).name());
    }
}
