package app.voidhack.extension.applemusic.gestures;

import java.util.function.Predicate;

/** Direction locking and release thresholds in window pixels and event time. */
final class NowPlayingGesturePolicy {
    enum Action { NONE, NEXT, PREVIOUS, LYRICS, QUEUE }

    private final int slop;
    private final int lockDistance;
    private final int longPressTimeout;
    private final float distance;
    private final float flickDistance;
    private final float flickVelocity;
    private float startX, startY, lockX;
    private long startTime;
    private boolean tracks, disarmed;
    private Action upward, locked = Action.NONE;

    NowPlayingGesturePolicy(int slop, float density, int longPressTimeout) {
        this.slop = slop;
        lockDistance = Math.max(2 * slop, Math.round(16f * density));
        this.longPressTimeout = longPressTimeout;
        distance = Math.max(48f * density, 3f * slop);
        flickDistance = Math.max(32f * density, 2f * slop);
        flickVelocity = 500f * density;
    }

    static boolean outsideSystemGestures(float x, float y, int width, int height, int left, int top, int right, int bottom) {
        return x >= left && x < width - right && y >= top && y < height - bottom;
    }

    static boolean inUpwardZone(float y, int songCenterY, boolean inControls) {
        // In landscape the controls can sit beside the artwork, above the midpoint.
        return inControls || y >= songCenterY;
    }

    void start(float x, float y, long time, boolean tracks, boolean allowUp, String swipeUp) {
        startX = x;
        startY = y;
        startTime = time;
        this.tracks = tracks;
        upward = !allowUp ? Action.NONE : "lyrics".equals(swipeUp) ? Action.LYRICS
                : "queue".equals(swipeUp) ? Action.QUEUE : Action.NONE;
        locked = Action.NONE;
        disarmed = !tracks && upward == Action.NONE;
    }

    boolean claimed() { return locked != Action.NONE; }
    boolean pending() { return !disarmed && !claimed(); }

    // Physical left/right follows the finger even in RTL layouts.
    int trackDirection() { return locked == Action.NEXT ? -1 : locked == Action.PREVIOUS ? 1 : 0; }

    float dragOffset(float x, int width) {
        if (disarmed || width <= 0) return 0;
        int sign = trackDirection();
        float travel = Math.max(0, sign * (x - lockX));
        return sign * travel / (1f + travel / (.22f * width));
    }

    static float dragAlpha(float offset, int width) {
        return width <= 0 ? 1f : 1f - Math.min(.15f, Math.abs(offset) / width * .7f);
    }

    static boolean staticCover(float card, float image, float motion, float video,
                               boolean fullscreenGone, boolean videoTextureBound) {
        // The static image can fully cover an opaque video surface. Match ImmersivePolicy.media.
        boolean squareMotion = fullscreenGone && videoTextureBound;
        boolean musicVideo = video > .05f && image < .99f;
        return card >= .99f && image > .05f && motion <= .05f && !squareMotion && !musicVideo;
    }

    float exitOffset(int width) { return trackDirection() * .32f * width; }
    float enterOffset(int width) { return -trackDirection() * .24f * width; }

    // Keep consuming a claimed stream after interruption. Its native target already received CANCEL.
    void checkInput(boolean singleTouch, boolean canceled, boolean flagged) {
        if (!singleTouch || canceled || flagged) cancel();
    }

    void cancel() { disarmed = true; }

    private Action direction(float dx, float dy) {
        if (Math.abs(dx) >= 1.5f * Math.abs(dy) && tracks) return dx < 0 ? Action.NEXT : Action.PREVIOUS;
        if (-dy >= 1.5f * Math.abs(dx)) return upward;
        return Action.NONE;
    }

    /** Returns true only on the first move that takes ownership from the native target. */
    boolean move(float x, float y, long time, Predicate<Action> available) {
        if (time - startTime >= longPressTimeout) disarmed = true;
        if (!pending()) return false;
        float dx = x - startX, dy = y - startY;
        // Yield early to sheet collapse, but tolerate downward drift in a horizontal swipe.
        if (dy > slop && Math.abs(dx) < 1.5f * dy) {
            disarmed = true;
            return false;
        }
        if (Math.max(Math.abs(dx), Math.abs(dy)) < lockDistance) return false;
        Action action = direction(dx, dy);
        if (action == Action.NONE || !available.test(action)) {
            disarmed = true;
            return false;
        }
        locked = action;
        lockX = x;
        return true;
    }

    Action release(float x, float y, long time, Predicate<Action> available) {
        long elapsed = time - startTime;
        if (disarmed) return Action.NONE;
        disarmed = true;
        if (elapsed >= longPressTimeout) return Action.NONE;
        float dx = x - startX, dy = y - startY;
        Action action = direction(dx, dy);
        if (action == Action.NONE || (claimed() && action != locked)) return Action.NONE;
        float travel = Math.max(Math.abs(dx), Math.abs(dy));
        boolean flick = travel >= flickDistance && elapsed > 0 && travel * 1000f >= flickVelocity * elapsed;
        if ((travel < distance && !flick) || !available.test(action)) return Action.NONE;
        // A fast flick may first cross the threshold on UP. Only claim it if it commits.
        locked = action;
        return action;
    }
}
