package dev.abotmaker.ramblerenhancements;

/**
 * Deterministic horizontal swipe gesture state machine for Gboard's 2nd (A-L), 3rd (Z-M),
 * and Spacebar keyboard rows.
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
        PASS_THROUGH, HOLD, TRIGGER_LEFT, TRIGGER_RIGHT, SWALLOW_CONSUMED
    }

    private static final int STATE_IDLE = 0, STATE_TRACKING = 1, STATE_HOLDING = 2,
            STATE_CONSUMED = 3, STATE_DISQUALIFIED = 4;

    private int state = STATE_IDLE;
    private int pointerId = -1;
    private float startX, startY, keyWidthPx, keyHeightPx;
    private long downTimeMs;
    private boolean spacebarMode, hasLeftTouchSlop;

    public void begin(int id, float x, float y, long downTime, float keyWidth, float keyHeight) {
        startTracking(id, x, y, downTime, keyWidth, keyHeight, false);
    }

    /** Starts tracking a Ridmik-style horizontal Spacebar swipe using a fixed dp threshold. */
    public void beginSpacebar(int id, float x, float y, long downTime, float keyHeight) {
        startTracking(id, x, y, downTime, 0f, keyHeight, true);
    }

    private void startTracking(
            int id, float x, float y, long downTime, float keyWidth, float keyHeight, boolean spacebar) {
        reset();
        if (id < 0) return;
        state = STATE_TRACKING;
        pointerId = id;
        startX = x;
        startY = y;
        downTimeMs = downTime;
        keyWidthPx = Math.max(0f, keyWidth);
        keyHeightPx = Math.max(0f, keyHeight);
        spacebarMode = spacebar;
    }

    public boolean isSpacebarMode() { return spacebarMode; }

    public MoveOutcome onMove(int id, float x, float y, long eventTime,
            float density, float touchSlop, long longPressTimeout) {
        if (state == STATE_CONSUMED) return MoveOutcome.SWALLOW_CONSUMED;
        if ((state != STATE_TRACKING && state != STATE_HOLDING) || id != pointerId) {
            return MoveOutcome.PASS_THROUGH;
        }

        float dx = x - startX, dy = y - startY;
        float absDx = Math.abs(dx), absDy = Math.abs(dy);
        float safeSlop = Math.max(touchSlop, 4f);
        float safeDensity = density > 0f ? density : 1f;
        boolean withinSlop = absDx <= safeSlop && absDy <= safeSlop;

        // 1. Time guards: protect long-press popups and slow drags.
        if (eventTime > 0L && downTimeMs > 0L && eventTime >= downTimeMs) {
            long elapsed = eventTime - downTimeMs;
            long effectiveLp = longPressTimeout > 0L
                    ? Math.min(longPressTimeout, DEFAULT_LONG_PRESS_TIMEOUT_MS)
                    : DEFAULT_LONG_PRESS_TIMEOUT_MS;
            if (elapsed > MAX_SWIPE_DURATION_MS
                    || ((withinSlop || !hasLeftTouchSlop) && elapsed >= effectiveLp)) {
                return disqualifyAndPass();
            }
        }
        if (withinSlop) return MoveOutcome.PASS_THROUGH;
        hasLeftTouchSlop = true;

        float holdRatio = spacebarMode ? SPACEBAR_HOLD_HORIZONTAL_RATIO : HOLD_HORIZONTAL_RATIO;
        float triggerRatio = spacebarMode ? SPACEBAR_TRIGGER_HORIZONTAL_RATIO : TRIGGER_HORIZONTAL_RATIO;

        // 2. Vertical drift guard: hand diagonal / cross-row strokes back to Gboard.
        float maxVerticalDrift = Math.max(MAX_VERTICAL_DRIFT_DP * safeDensity,
                keyHeightPx * MAX_VERTICAL_KEY_HEIGHTS);
        if (absDy > maxVerticalDrift || (absDy > safeSlop && absDx < absDy * holdRatio)) {
            return disqualifyAndPass();
        }

        // 3. Activation check: intentional horizontal flick.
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

    private MoveOutcome disqualifyAndPass() {
        disqualify();
        return MoveOutcome.PASS_THROUGH;
    }

    public boolean isConsumed() { return state == STATE_CONSUMED; }
    public boolean isDisqualified() { return state == STATE_DISQUALIFIED; }
    public boolean isTrackingOrHolding() { return state == STATE_TRACKING || state == STATE_HOLDING; }

    public void disqualify() {
        state = STATE_DISQUALIFIED;
        pointerId = -1;
    }

    public void reset() {
        state = STATE_IDLE;
        pointerId = -1;
        startX = startY = keyWidthPx = keyHeightPx = 0f;
        downTimeMs = 0L;
        spacebarMode = hasLeftTouchSlop = false;
    }
}
