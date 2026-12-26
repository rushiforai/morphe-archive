package io.github.xxlc.extension.grok;

import java.util.WeakHashMap;

/**
 * Persistent pinch-to-zoom, bounded panning, and double-tap reset state machine for the
 * Imagine media viewer ({@code Ljc/q0;}). Keyed weakly by the per-page zoom state object so
 * gesture state is reclaimed automatically when a media page leaves composition.
 */
public final class MediaZoomHelper {
    public static final int ACTION_PASS = 0;
    public static final int ACTION_CONSUME_ONLY = 1;
    public static final int ACTION_APPLY = 2;

    private static final float MIN_SCALE = 1.0f;
    private static final float MAX_SCALE = 5.0f;
    private static final float ZOOMED_EPSILON = 1.01f;
    private static final float SNAP_RESET_THRESHOLD = 1.02f;
    private static final long TAP_MAX_DURATION_MS = 300L;
    private static final long DOUBLE_TAP_TIMEOUT_MS = 350L;
    private static final float MIN_DOUBLE_TAP_SLOP_PX = 180.0f;
    private static final long OFFSET_UNSPECIFIED_MASK = 0x7fffffff7fffffffL;
    private static final long OFFSET_UNSPECIFIED_BITS = 0x7fc000007fc00000L;

    private static final WeakHashMap<Object, Session> SESSIONS = new WeakHashMap<>();

    private MediaZoomHelper() {}

    private static final class Session {
        long downTimeMs;
        long lastEventTimeMs;
        float downX;
        float downY;
        float maxMoveSq;
        int maxPointers;
        float accumulatedZoom = 1.0f;
        float frameZoom = 1.0f;
        boolean activeGesture;
        boolean wasZoomedAtDown;
        boolean lastTapValid;
        long lastTapUpTimeMs;
        float lastTapX;
        float lastTapY;
        float outScale = 1.0f;
        long outOffset;
    }

    private static Session getOrCreate(Object key) {
        Session session = SESSIONS.get(key);
        if (session == null) {
            session = new Session();
            SESSIONS.put(key, session);
        }
        return session;
    }

    /**
     * Called right after {@code awaitFirstDown} completes.
     *
     * @return {@code true} if the media is already zoomed in, indicating the caller should
     *     consume the initial down event so outer click/tap modifiers do not toggle chrome.
     */
    public static synchronized boolean onDown(
            Object key,
            long downTimeMs,
            long downPos,
            boolean isZoomed,
            float currentScale
    ) {
        if (key == null) return false;
        Session s = getOrCreate(key);
        s.downTimeMs = downTimeMs;
        s.lastEventTimeMs = downTimeMs;
        s.downX = unpackX(downPos);
        s.downY = unpackY(downPos);
        s.maxMoveSq = 0.0f;
        s.maxPointers = 1;
        s.accumulatedZoom = 1.0f;
        s.frameZoom = 1.0f;
        s.activeGesture = false;
        s.wasZoomedAtDown = isZoomed && currentScale > ZOOMED_EPSILON;
        return s.wasZoomedAtDown;
    }

    /**
     * Processes one {@code PointerEventPass.Main} event and decides whether to pass it through
     * ({@link #ACTION_PASS}), consume it without transforming ({@link #ACTION_CONSUME_ONLY}),
     * or apply a scale/pan update ({@link #ACTION_APPLY}).
     */
    public static synchronized int onPointerEvent(
            Object key,
            int pressedCount,
            long firstPos,
            long eventTimeMs,
            float zoomChange,
            float centroidSize,
            float touchSlop
    ) {
        if (key == null) return ACTION_PASS;
        Session s = getOrCreate(key);
        if (eventTimeMs > 0L) {
            s.lastEventTimeMs = eventTimeMs;
        }
        if (pressedCount > s.maxPointers) {
            s.maxPointers = pressedCount;
        }

        if (!s.activeGesture) {
            if (!isUnspecified(firstPos)) {
                float dx = unpackX(firstPos) - s.downX;
                float dy = unpackY(firstPos) - s.downY;
                float distSq = dx * dx + dy * dy;
                if (distSq > s.maxMoveSq) {
                    s.maxMoveSq = distSq;
                }
            }

            if (s.wasZoomedAtDown) {
                if (pressedCount >= 2) {
                    s.activeGesture = true;
                    s.lastTapValid = false;
                    s.frameZoom = sanitizeZoom(zoomChange);
                } else if (pressedCount == 1 && s.maxMoveSq > touchSlop * touchSlop) {
                    s.activeGesture = true;
                    s.lastTapValid = false;
                    s.frameZoom = 1.0f;
                } else {
                    return ACTION_CONSUME_ONLY;
                }
            } else {
                float z = sanitizeZoom(zoomChange);
                s.accumulatedZoom *= z;
                float zoomMotion = Math.abs(1.0f - s.accumulatedZoom) * (centroidSize * 2.0f);
                if (pressedCount >= 2 && zoomMotion > touchSlop) {
                    s.activeGesture = true;
                    s.lastTapValid = false;
                    s.frameZoom = s.accumulatedZoom;
                } else {
                    return ACTION_PASS;
                }
            }
        } else {
            s.frameZoom = pressedCount >= 2 ? sanitizeZoom(zoomChange) : 1.0f;
        }

        return pressedCount > 0 ? ACTION_APPLY : ACTION_CONSUME_ONLY;
    }

    /**
     * Computes the next scale and viewport-clamped translation offset (TransformOrigin 0,0).
     *
     * @return {@code true} when valid results were stored and should be written to {@code Ljc/q0;}.
     */
    public static synchronized boolean computeTransform(
            Object key,
            float currentScale,
            long currentOffset,
            long centroid,
            long pan,
            long viewportSize
    ) {
        if (key == null || isUnspecified(centroid)) return false;
        Session s = SESSIONS.get(key);
        if (s == null) return false;

        float oldScale = currentScale >= MIN_SCALE ? currentScale : MIN_SCALE;
        float newScale = clamp(oldScale * s.frameZoom, MIN_SCALE, MAX_SCALE);
        float ratio = newScale / oldScale;

        float cx = unpackX(centroid);
        float cy = unpackY(centroid);
        float px = isUnspecified(pan) ? 0.0f : unpackX(pan);
        float py = isUnspecified(pan) ? 0.0f : unpackY(pan);
        float ox = unpackX(currentOffset);
        float oy = unpackY(currentOffset);

        float nx = cx - ratio * (cx - ox) + ratio * px;
        float ny = cy - ratio * (cy - oy) + ratio * py;

        int vw = (int) (viewportSize >> 32);
        int vh = (int) viewportSize;
        if (vw > 0) {
            float minX = vw * (1.0f - newScale);
            nx = clamp(nx, minX, 0.0f);
        }
        if (vh > 0) {
            float minY = vh * (1.0f - newScale);
            ny = clamp(ny, minY, 0.0f);
        }

        s.outScale = newScale;
        s.outOffset = packOffset(nx, ny);
        return true;
    }

    public static synchronized float getResultScale(Object key) {
        Session s = key != null ? SESSIONS.get(key) : null;
        return s != null ? s.outScale : MIN_SCALE;
    }

    public static synchronized long getResultOffset(Object key) {
        Session s = key != null ? SESSIONS.get(key) : null;
        return s != null ? s.outOffset : 0L;
    }

    public static boolean isScaleZoomed(float scale) {
        return scale > ZOOMED_EPSILON;
    }

    /**
     * Called when all pointers are lifted at the end of a gesture.
     *
     * @return {@code true} if the zoom state should reset back to 1x (either pinched back down
     *     to ~1x or double-tapped while zoomed); {@code false} to keep the current zoom state.
     */
    public static synchronized boolean onGestureEnd(Object key, float finalScale, float touchSlop) {
        if (key == null) return finalScale <= SNAP_RESET_THRESHOLD;
        Session s = SESSIONS.get(key);
        if (s == null) return finalScale <= SNAP_RESET_THRESHOLD;

        if (s.activeGesture) {
            s.lastTapValid = false;
            return finalScale <= SNAP_RESET_THRESHOLD;
        }

        if (s.wasZoomedAtDown) {
            long duration = s.lastEventTimeMs - s.downTimeMs;
            boolean isCleanTap = s.maxPointers == 1
                    && duration >= 0L
                    && duration <= TAP_MAX_DURATION_MS
                    && s.maxMoveSq <= touchSlop * touchSlop;
            if (isCleanTap) {
                float doubleTapSlop = Math.max(touchSlop * 8.0f, MIN_DOUBLE_TAP_SLOP_PX);
                float dtx = s.downX - s.lastTapX;
                float dty = s.downY - s.lastTapY;
                long gap = s.downTimeMs - s.lastTapUpTimeMs;
                boolean isDoubleTap = s.lastTapValid
                        && gap >= 0L
                        && gap <= DOUBLE_TAP_TIMEOUT_MS
                        && (dtx * dtx + dty * dty) <= doubleTapSlop * doubleTapSlop;
                if (isDoubleTap) {
                    s.lastTapValid = false;
                    return true;
                }
                s.lastTapValid = true;
                s.lastTapUpTimeMs = s.lastEventTimeMs;
                s.lastTapX = s.downX;
                s.lastTapY = s.downY;
                return false;
            }
            s.lastTapValid = false;
            return finalScale <= SNAP_RESET_THRESHOLD;
        }

        s.lastTapValid = false;
        return false;
    }

    /**
     * Clears transient tap/gesture tracking when zoom is reset externally (e.g., Back button or
     * coroutine cancellation on page disposal).
     */
    public static synchronized void onReset(Object key) {
        if (key == null) return;
        Session s = SESSIONS.get(key);
        if (s != null) {
            s.lastTapValid = false;
            s.activeGesture = false;
            s.wasZoomedAtDown = false;
            s.accumulatedZoom = 1.0f;
            s.frameZoom = 1.0f;
        }
    }

    private static float sanitizeZoom(float zoom) {
        if (Float.isNaN(zoom) || Float.isInfinite(zoom) || zoom <= 0.0f) {
            return 1.0f;
        }
        return zoom;
    }

    private static boolean isUnspecified(long packedOffset) {
        return (packedOffset & OFFSET_UNSPECIFIED_MASK) == OFFSET_UNSPECIFIED_BITS;
    }

    private static float unpackX(long packedOffset) {
        return Float.intBitsToFloat((int) (packedOffset >> 32));
    }

    private static float unpackY(long packedOffset) {
        return Float.intBitsToFloat((int) packedOffset);
    }

    private static long packOffset(float x, float y) {
        long hi = ((long) Float.floatToRawIntBits(x)) << 32;
        long lo = ((long) Float.floatToRawIntBits(y)) & 0xffffffffL;
        return hi | lo;
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
