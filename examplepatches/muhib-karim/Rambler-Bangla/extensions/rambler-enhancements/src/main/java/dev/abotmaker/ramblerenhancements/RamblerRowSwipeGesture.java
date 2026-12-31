package dev.abotmaker.ramblerenhancements;

/** Deterministic horizontal swipe gesture state machine for Gboard's 2nd, 3rd, and Spacebar rows. */
public final class RamblerRowSwipeGesture {
    public static final float TRIGGER_MIN_DP = 38f, TRIGGER_KEY_WIDTHS = 1.15f, SPACEBAR_TRIGGER_MIN_DP = 28f;
    /** AOSP LatinIME / Ridmik spacebar slide threshold: 0.8 x spacebar width. */
    public static final float SPACEBAR_TRIGGER_WIDTH_RATIO = 0.8f;
    public static final float HOLD_HORIZONTAL_RATIO = 1.8f, TRIGGER_HORIZONTAL_RATIO = 2.0f;
    public static final float SPACEBAR_HOLD_HORIZONTAL_RATIO = 1.6f, SPACEBAR_TRIGGER_HORIZONTAL_RATIO = 1.75f;
    public static final float MAX_VERTICAL_DRIFT_DP = 32f, MAX_VERTICAL_KEY_HEIGHTS = 0.9f;
    public static final long DEFAULT_LONG_PRESS_TIMEOUT_MS = 300L, MAX_SWIPE_DURATION_MS = 600L;

    public enum MoveOutcome { PASS_THROUGH, HOLD, TRIGGER_LEFT, TRIGGER_RIGHT, SWALLOW_CONSUMED }

    private static final int STATE_IDLE = 0, STATE_TRACKING = 1, STATE_HOLDING = 2, STATE_CONSUMED = 3, STATE_DISQUALIFIED = 4;

    private int state = STATE_IDLE, pointerId = -1;
    private float startX, startY, lastX, keyWidthPx, keyHeightPx, consumedSpacebarThresholdPx;
    private long downTimeMs;
    private boolean spacebarMode, spacebarRidmikFullWidth, hasLeftTouchSlop;

    public void begin(int id, float x, float y, long downTime, float keyWidth, float keyHeight) {
        startTracking(id, x, y, downTime, keyWidth, keyHeight, false);
    }

    public void beginSpacebar(int id, float x, float y, long downTime, float keyWidth, float keyHeight) {
        beginSpacebar(id, x, y, downTime, keyWidth, keyHeight, false);
    }

    public void beginSpacebar(int id, float x, float y, long downTime, float keyWidth, float keyHeight, boolean ridmikFullWidth) {
        startTracking(id, x, y, downTime, keyWidth, keyHeight, true);
        spacebarRidmikFullWidth = ridmikFullWidth;
    }

    private void startTracking(int id, float x, float y, long downTime, float keyWidth, float keyHeight, boolean spacebar) {
        reset();
        if (id < 0) return;
        state = STATE_TRACKING;
        pointerId = id;
        startX = x; startY = y; lastX = x;
        downTimeMs = downTime;
        keyWidthPx = Math.max(0f, keyWidth);
        keyHeightPx = Math.max(0f, keyHeight);
        spacebarMode = spacebar;
    }

    public boolean isSpacebarMode() { return spacebarMode; }

    public MoveOutcome onMove(int id, float x, float y, long eventTime, float density, float touchSlop, long longPressTimeout) {
        if (state == STATE_CONSUMED) {
            if (spacebarMode && spacebarRidmikFullWidth && id == pointerId) lastX = x;
            return MoveOutcome.SWALLOW_CONSUMED;
        }
        if ((state != STATE_TRACKING && state != STATE_HOLDING) || id != pointerId) return MoveOutcome.PASS_THROUGH;

        lastX = x;
        float dx = x - startX, dy = y - startY, absDx = Math.abs(dx), absDy = Math.abs(dy);
        float safeSlop = Math.max(touchSlop, 4f), safeDensity = density > 0f ? density : 1f;
        boolean withinSlop = absDx <= safeSlop && absDy <= safeSlop;

        if (eventTime > 0L && downTimeMs > 0L && eventTime >= downTimeMs) {
            long elapsed = eventTime - downTimeMs;
            long effectiveLp = longPressTimeout > 0L ? Math.min(longPressTimeout, DEFAULT_LONG_PRESS_TIMEOUT_MS) : DEFAULT_LONG_PRESS_TIMEOUT_MS;
            // Quick mode keeps the 600ms flick cap; Ridmik full-width slides may take as long as
            // the finger stays down. A stationary hold past long-press still cancels either mode.
            if (((!spacebarMode || !spacebarRidmikFullWidth) && elapsed > MAX_SWIPE_DURATION_MS)
                    || ((withinSlop || !hasLeftTouchSlop) && elapsed >= effectiveLp)) {
                disqualify(); return MoveOutcome.PASS_THROUGH;
            }
        }
        if (withinSlop) return MoveOutcome.PASS_THROUGH;
        hasLeftTouchSlop = true;

        float holdRatio = spacebarMode ? SPACEBAR_HOLD_HORIZONTAL_RATIO : HOLD_HORIZONTAL_RATIO;
        float triggerRatio = spacebarMode ? SPACEBAR_TRIGGER_HORIZONTAL_RATIO : TRIGGER_HORIZONTAL_RATIO;
        float maxVerticalDrift = Math.max(MAX_VERTICAL_DRIFT_DP * safeDensity, keyHeightPx * MAX_VERTICAL_KEY_HEIGHTS);
        if (absDy > maxVerticalDrift || (absDy > safeSlop && absDx < absDy * holdRatio)) {
            disqualify(); return MoveOutcome.PASS_THROUGH;
        }
        float triggerDistance = spacebarMode
                ? ((spacebarRidmikFullWidth && keyWidthPx > 0f)
                        ? keyWidthPx * SPACEBAR_TRIGGER_WIDTH_RATIO : SPACEBAR_TRIGGER_MIN_DP * safeDensity)
                : Math.max(TRIGGER_MIN_DP * safeDensity, keyWidthPx * TRIGGER_KEY_WIDTHS);
        if (absDx >= triggerDistance && absDx >= absDy * triggerRatio) {
            state = STATE_CONSUMED;
            if (spacebarMode && spacebarRidmikFullWidth) {
                consumedSpacebarThresholdPx = triggerDistance;
                return MoveOutcome.SWALLOW_CONSUMED;
            }
            return dx < 0f ? MoveOutcome.TRIGGER_LEFT : MoveOutcome.TRIGGER_RIGHT;
        }
        if (absDx > safeSlop && absDx >= absDy * holdRatio) {
            state = STATE_HOLDING;
            return MoveOutcome.HOLD;
        }
        return MoveOutcome.PASS_THROUGH;
    }

    public boolean isConsumed() { return state == STATE_CONSUMED; }
    /** Spacebar swipes commit the language switch on finger-up, matching Ridmik's LatinIME behaviour. */
    public boolean isSpacebarSwipeReady() {
        return spacebarMode && spacebarRidmikFullWidth && state == STATE_CONSUMED
                && Math.abs(lastX - startX) >= consumedSpacebarThresholdPx;
    }
    public int spacebarSwipeDirection() { return lastX < startX ? -1 : (lastX > startX ? 1 : 0); }
    public boolean isDisqualified() { return state == STATE_DISQUALIFIED; }
    public boolean isTrackingOrHolding() { return state == STATE_TRACKING || state == STATE_HOLDING; }
    public void disqualify() { state = STATE_DISQUALIFIED; pointerId = -1; }

    public void reset() {
        state = STATE_IDLE;
        pointerId = -1;
        startX = startY = lastX = keyWidthPx = keyHeightPx = consumedSpacebarThresholdPx = 0f;
        downTimeMs = 0L;
        spacebarMode = spacebarRidmikFullWidth = hasLeftTouchSlop = false;
    }
}
