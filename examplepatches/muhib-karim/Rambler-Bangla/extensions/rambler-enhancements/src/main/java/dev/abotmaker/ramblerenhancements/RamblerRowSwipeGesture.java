package dev.abotmaker.ramblerenhancements;

/**
 * Pure, deterministic touch-gesture state machine for horizontal left/right swipes on Gboard's
 * 2nd (A-L) and 3rd (Z-M) keyboard rows.
 *
 * <p>Key safety invariants:
 * <ul>
 *   <li>Passes {@code ACTION_DOWN} and sub-slop moves straight to Gboard (zero tap latency).</li>
 *   <li>Once movement crosses {@code touchSlop} cleanly horizontally ({@code |dx| >= 1.8 * |dy|}),
 *       enters {@link MoveOutcome#HOLD} so Gboard's Glide Typing handler never flashes a blue trail
 *       or starts composing a ghost word while the flick completes.</li>
 *   <li>Disqualifies immediately on multi-touch, vertical/diagonal strokes (preserving diagonal
 *       Glide Typing), stationary holds past long-press timeout (preserving accented popups and
 *       Long-Press Quick Actions), or slow drags past {@value #MAX_SWIPE_DURATION_MS}ms.</li>
 *   <li>Fires at most once per gesture ({@link MoveOutcome#TRIGGER_LEFT} or
 *       {@link MoveOutcome#TRIGGER_RIGHT}), then swallows remaining events cleanly until release.</li>
 * </ul>
 */
public final class RamblerRowSwipeGesture {
    public static final float TRIGGER_MIN_DP = 38f;
    public static final float TRIGGER_KEY_WIDTHS = 1.15f;
    public static final float SPACEBAR_TRIGGER_MIN_DP = 28f;
    public static final float HOLD_HORIZONTAL_RATIO = 1.8f;
    public static final float TRIGGER_HORIZONTAL_RATIO = 2.0f;
    public static final float SPACEBAR_HOLD_HORIZONTAL_RATIO = 1.6f;
    public static final float SPACEBAR_TRIGGER_HORIZONTAL_RATIO = 1.75f;
    public static final float MAX_VERTICAL_DRIFT_DP = 32f;
    public static final float MAX_VERTICAL_KEY_HEIGHTS = 0.9f;
    public static final long DEFAULT_LONG_PRESS_TIMEOUT_MS = 300L;
    public static final long MAX_SWIPE_DURATION_MS = 600L;

    public enum MoveOutcome {
        /** Forward event untouched to Gboard. */
        PASS_THROUGH,
        /** Horizontal swipe in progress past touch slop; hold event so glide trail doesn't start. */
        HOLD,
        /** Clean horizontal swipe left crossed activation threshold. */
        TRIGGER_LEFT,
        /** Clean horizontal swipe right crossed activation threshold. */
        TRIGGER_RIGHT,
        /** Gesture already fired; swallow remaining moves cleanly. */
        SWALLOW_CONSUMED
    }

    private static final int STATE_IDLE = 0;
    private static final int STATE_TRACKING = 1;
    private static final int STATE_HOLDING = 2;
    private static final int STATE_CONSUMED = 3;
    private static final int STATE_DISQUALIFIED = 4;

    private int state = STATE_IDLE;
    private int pointerId = -1;
    private float startX;
    private float startY;
    private long downTimeMs;
    private float keyWidthPx;
    private float keyHeightPx;
    private boolean spacebarMode;
    private boolean hasLeftTouchSlop;

    public void begin(int id, float x, float y, long downTime, float keyWidth, float keyHeight) {
        reset();
        if (id >= 0) {
            state = STATE_TRACKING;
            pointerId = id;
            startX = x;
            startY = y;
            downTimeMs = downTime;
            keyWidthPx = Math.max(0f, keyWidth);
            keyHeightPx = Math.max(0f, keyHeight);
            spacebarMode = false;
        }
    }

    /**
     * Starts tracking a Ridmik-style horizontal Spacebar swipe using a fixed responsive trigger
     * distance ({@value #SPACEBAR_TRIGGER_MIN_DP}dp) rather than scaling by the full Spacebar width.
     */
    public void beginSpacebar(int id, float x, float y, long downTime, float keyHeight) {
        reset();
        if (id >= 0) {
            state = STATE_TRACKING;
            pointerId = id;
            startX = x;
            startY = y;
            downTimeMs = downTime;
            keyWidthPx = 0f;
            keyHeightPx = Math.max(0f, keyHeight);
            spacebarMode = true;
        }
    }

    public boolean isSpacebarMode() {
        return spacebarMode;
    }

    public MoveOutcome onMove(
            int id,
            float x,
            float y,
            long eventTime,
            float density,
            float touchSlop,
            long longPressTimeout) {
        if (state == STATE_CONSUMED) {
            return MoveOutcome.SWALLOW_CONSUMED;
        }
        if ((state != STATE_TRACKING && state != STATE_HOLDING) || id != pointerId) {
            return MoveOutcome.PASS_THROUGH;
        }

        float dx = x - startX;
        float dy = y - startY;
        float absDx = Math.abs(dx);
        float absDy = Math.abs(dy);
        float safeSlop = Math.max(touchSlop, 4f);
        float safeDensity = density > 0f ? density : 1f;

        // 1. Time guards: protect long-press popups (accented chars / quick actions) and slow drags.
        if (eventTime > 0L && downTimeMs > 0L && eventTime >= downTimeMs) {
            long elapsed = eventTime - downTimeMs;
            long effectiveLp = longPressTimeout > 0L
                    ? Math.min(longPressTimeout, DEFAULT_LONG_PRESS_TIMEOUT_MS)
                    : DEFAULT_LONG_PRESS_TIMEOUT_MS;
            if (elapsed > MAX_SWIPE_DURATION_MS) {
                disqualify();
                return MoveOutcome.PASS_THROUGH;
            }
            boolean withinSlop = absDx <= safeSlop && absDy <= safeSlop;
            if (withinSlop) {
                if (elapsed >= effectiveLp) {
                    disqualify();
                    return MoveOutcome.PASS_THROUGH;
                }
                return MoveOutcome.PASS_THROUGH;
            }
            if (!hasLeftTouchSlop) {
                if (elapsed >= effectiveLp) {
                    disqualify();
                    return MoveOutcome.PASS_THROUGH;
                }
                hasLeftTouchSlop = true;
            }
        } else if (absDx <= safeSlop && absDy <= safeSlop) {
            return MoveOutcome.PASS_THROUGH;
        } else {
            hasLeftTouchSlop = true;
        }

        float holdRatio = spacebarMode ? SPACEBAR_HOLD_HORIZONTAL_RATIO : HOLD_HORIZONTAL_RATIO;
        float triggerRatio = spacebarMode
                ? SPACEBAR_TRIGGER_HORIZONTAL_RATIO
                : TRIGGER_HORIZONTAL_RATIO;

        // 2. Vertical drift guard: immediately hand diagonal / cross-row strokes back to Gboard.
        float maxVerticalDrift = Math.max(
                MAX_VERTICAL_DRIFT_DP * safeDensity,
                keyHeightPx * MAX_VERTICAL_KEY_HEIGHTS);
        if (absDy > maxVerticalDrift) {
            disqualify();
            return MoveOutcome.PASS_THROUGH;
        }
        if (absDy > safeSlop && absDx < absDy * holdRatio) {
            disqualify();
            return MoveOutcome.PASS_THROUGH;
        }

        // 3. Activation check: intentional horizontal flick across ~1.15+ keys (or 28dp on Spacebar).
        float triggerDistance = spacebarMode
                ? (SPACEBAR_TRIGGER_MIN_DP * safeDensity)
                : Math.max(TRIGGER_MIN_DP * safeDensity, keyWidthPx * TRIGGER_KEY_WIDTHS);
        if (absDx >= triggerDistance && absDx >= absDy * triggerRatio) {
            state = STATE_CONSUMED;
            return dx < 0f ? MoveOutcome.TRIGGER_LEFT : MoveOutcome.TRIGGER_RIGHT;
        }

        // 4. Clean horizontal move past touchSlop: hold so Glide Typing / cursor glide doesn't start.
        if (absDx > safeSlop && absDx >= absDy * holdRatio) {
            state = STATE_HOLDING;
            return MoveOutcome.HOLD;
        }

        return MoveOutcome.PASS_THROUGH;
    }

    public boolean isConsumed() {
        return state == STATE_CONSUMED;
    }

    public boolean isDisqualified() {
        return state == STATE_DISQUALIFIED;
    }

    public boolean isTrackingOrHolding() {
        return state == STATE_TRACKING || state == STATE_HOLDING;
    }

    public void disqualify() {
        state = STATE_DISQUALIFIED;
        pointerId = -1;
    }

    public void reset() {
        state = STATE_IDLE;
        pointerId = -1;
        startX = 0f;
        startY = 0f;
        downTimeMs = 0L;
        keyWidthPx = 0f;
        keyHeightPx = 0f;
        spacebarMode = false;
        hasLeftTouchSlop = false;
    }
}
