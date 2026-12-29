package app.voidhack.extension.applemusic.menus;

import java.util.function.Consumer;

final class BottomBarMinimizePolicy<T> {
    enum State { EXPANDED, MINIMIZED }

    private State state = State.EXPANDED;
    private boolean enabled = true;
    private boolean miniPlayerVisible;
    private boolean sheetCollapsed = true;
    private final Consumer<Runnable> postLyrics;
    private Runnable pendingLyrics;
    private boolean resumePosted;
    private float distance;
    private T active;
    private T left;
    private T right;

    BottomBarMinimizePolicy(Consumer<Runnable> postLyrics) {
        this.postLyrics = postLyrics;
    }

    private static final int FULL_SETTLE_MS = 380;

    static int settleDuration(int dy, float progress) {
        if (dy == 0) return 0;
        float remaining = dy < 0 ? 1f - progress : progress;
        return Math.round(FULL_SETTLE_MS * (float) Math.sqrt(remaining));
    }

    // Critically damped sheet travel, fitted to the artwork's 100/220 ms half/90% marks.
    private static final float RATE = 18f * FULL_SETTLE_MS / 1000f;
    private static final float END = response(RATE);

    static float settleProgress(float fraction) {
        return response(RATE * fraction) / END;
    }

    private static float response(float t) {
        return (float) (1d - (1d + t) * Math.exp(-t));
    }

    State state() { return state; }
    T leftTab() { return left; }
    T rightTab() { return right; }

    // Only live menu items are passed here. Identity changes when the app rebuilds its tabs.
    boolean updateTabs(T selected, T fixed, T search) {
        T nextLeft = fixed != null ? fixed : selected;
        T nextRight = search == selected || search == nextLeft ? null : search;
        if (active == selected && left == nextLeft && right == nextRight) return false;
        active = selected;
        left = nextLeft;
        right = nextRight;
        expand();
        return true;
    }

    private boolean collapsedPlayerVisible() {
        return enabled && miniPlayerVisible && sheetCollapsed;
    }

    boolean canMinimize() { return active != null && collapsedPlayerVisible(); }
    boolean sheetCollapsed() { return sheetCollapsed; }

    boolean shouldPauseBackground(float alpha, boolean hidden) {
        return enabled && sheetCollapsed && (miniPlayerVisible || hidden) && alpha == 0f;
    }

    boolean deferLyrics(Runnable tick) {
        if (!enabled || !sheetCollapsed || (!miniPlayerVisible && pendingLyrics == null)) {
            discardLyrics();
            return false;
        }
        pendingLyrics = tick;
        return true;
    }

    void discardLyrics() { pendingLyrics = null; }

    private void leaveMiniPlayer() {
        // The sheet can hide the mini-player without changing its destination on dismissal.
        distance = 0f;
        if (pendingLyrics == null || resumePosted) return;
        resumePosted = true;
        postLyrics.accept(() -> {
            resumePosted = false;
            if (enabled && sheetCollapsed) return;
            Runnable tick = pendingLyrics;
            pendingLyrics = null;
            if (tick != null) tick.run();
        });
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            expand();
            leaveMiniPlayer();
        }
    }

    void setMiniPlayerVisible(boolean visible) {
        miniPlayerVisible = visible;
        if (!visible && sheetCollapsed) expand();
    }

    boolean setSheetCollapsed(boolean collapsed) {
        if (sheetCollapsed == collapsed) return false;
        sheetCollapsed = collapsed;
        if (!collapsed) leaveMiniPlayer();
        return true;
    }

    void expand() {
        state = State.EXPANDED;
        distance = 0f;
    }

    void onScrollSourceHidden() {
        distance = 0f;
    }

    void onScroll(float deltaDp, boolean atTop) {
        if (!canMinimize()) return;
        if (atTop) {
            expand();
        } else if (state == State.EXPANDED) {
            distance = Math.max(0f, distance + deltaDp);
            if (distance >= 48f) {
                state = State.MINIMIZED;
                distance = 0f;
            }
        } else {
            distance = Math.max(0f, distance - deltaDp);
            if (distance >= 32f) expand();
        }
    }
}
