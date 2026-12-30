package app.southstar21.extension.reddit.bar;

import android.util.Log;

import java.util.IdentityHashMap;
import java.util.Map;

import app.southstar21.extension.reddit.Bridge;
import app.southstar21.extension.reddit.RedditHooks;

/**
 * Reddit's own bar, which goes on running while ours is there: see-through and far below the screen, out of
 * sight, of touches' way and of TalkBack's. One Compose state says so, so it's back as it was the moment
 * that is false.
 */
final class StockBar {
    /** How far below, in px. More than any screen is high, and little enough for a float to be exact. */
    static final float BELOW = 100_000f;

    /** Whether Reddit's bar is away, a Compose state of a Boolean. Null as long as this start has none of ours. */
    private static Object away;
    /** The height pages keep free, a Compose state of a Float in dp. */
    private static Object height;
    /** The bar's place on the screen as Compose last told it. */
    private static Object coordinates;
    /** Each modifier Reddit gives its bar with ours on, and those we made. Reddit has one or two of them. */
    private static final Map<Object, Object> wrapped = new IdentityHashMap<>();
    private static final int MOST_WRAPPED = 32;

    private StockBar() {
    }

    /** Before Reddit composes anything. A state made during that couldn't be read outside of it yet. */
    static void takeAway(float heightDp) {
        if (away != null) return;
        height = Bridge.newState(heightDp);
        away = Bridge.newState(Boolean.TRUE);
    }

    /** Puts Reddit's bar back where it was, or away again. */
    static void setAway(boolean gone) {
        if (away != null && isAway() != gone) Bridge.writeState(away, gone);
    }

    static boolean isAway() {
        return away != null && Boolean.TRUE.equals(Bridge.readState(away));
    }

    /** The height of ours, which pages keep free while Reddit's bar is away. */
    static float heightDp() {
        return (Float) Bridge.readState(height);
    }

    static void setHeightDp(float dp) {
        if (height != null && (Float) Bridge.readState(height) != dp) Bridge.writeState(height, dp);
    }

    /**
     * The modifier for the bar in place of {@code theirs}. The same for the same one, or Compose would
     * lay the bar out anew each time; and one of ours stays as it is, since Reddit passes it in again.
     */
    static Object modifier(Object theirs) {
        if (away == null) return theirs;
        Object ours = wrapped.get(theirs);
        if (ours != null) return ours;
        if (wrapped.size() >= MOST_WRAPPED) wrapped.clear();
        Object added = Bridge.layer(Bridge.positioned(Bridge.emptyModifier(), StockBar::placed), StockBar::setUp);
        ours = Bridge.then(theirs, added);
        wrapped.put(theirs, ours);
        wrapped.put(ours, ours);
        return ours;
    }

    private static Object placed(Object at) {
        coordinates = at;
        return null;
    }

    private static Object setUp(Object layer) {
        try {
            boolean gone = isAway();
            Bridge.setAlpha(layer, gone ? 0f : 1f);
            Bridge.setTranslationY(layer, gone ? BELOW : 0f);
        } catch (Throwable t) {
            Log.e(RedditHooks.TAG, "Reddit's bar can't be moved", t);
        }
        return null;
    }

    /** The bar's place in the activity in front. */
    static Object place() {
        return coordinates;
    }

    static void setPlace(Object place) {
        coordinates = place;
    }

    /** Whether the page on screen has the bar. */
    static boolean isThere() {
        return coordinates != null && Bridge.isAttached(coordinates);
    }

    /** The bar's lower edge from the top of Compose, in px, as if it hadn't been moved. Only while it's there. */
    static float bottom() {
        return bottom(Bridge.toRoot(coordinates, 0L), Bridge.size(coordinates));
    }

    static int height() {
        return (int) Bridge.size(coordinates);
    }

    static float bottom(long offset, long size) {
        float top = Float.intBitsToFloat((int) offset);
        if (top >= BELOW / 2) top -= BELOW;
        return top + (int) size;
    }
}
