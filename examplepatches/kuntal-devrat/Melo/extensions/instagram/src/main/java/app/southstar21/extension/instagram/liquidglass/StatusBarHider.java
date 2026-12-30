package app.southstar21.extension.instagram.liquidglass;

import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

/**
 * Hides and shows only the status bar for Hide-on-scroll.
 * <p>
 * One hide edge starts with everything at once: {@code hide()} on the bar's
 * {@link View#getWindowInsetsController()} (or the decor's, or the window's), with
 * {@code SYSTEM_UI_FLAG_FULLSCREEN} and {@code FLAG_FULLSCREEN} set alongside. If the status bar
 * still shows {@link #STEP_WAIT_MS} of frame time later, the other controller hides it too, then
 * the flags are set again, a step per wait. The edge is consumed only after {@code hide()} runs on
 * a non-null controller of an attached, focused window. A thrown call cools down for
 * {@link #COOLDOWN_MS} and may try again. Only the status bar is hidden; the swipe to show it
 * ({@code setSystemBarsBehavior}, {@code SYSTEM_UI_FLAG_IMMERSIVE_STICKY}) applies to all system
 * bars, and is put back on release.
 */
final class StatusBarHider {
    private static final long STEP_WAIT_MS = 250;
    private static final long REASSERT_GAP_MS = 250;
    private static final long REASSERT_WINDOW_MS = 3000;
    private static final int REASSERT_LIMIT = 8;
    private static final long COOLDOWN_MS = 5000;
    private static final long FREEZE_GRACE_MS = 600;

    private Window window;
    private View anchor;
    private WindowInsetsController used;
    private boolean hiddenByUs;
    /** hide() has run on an attached, focused window. Later frames only tick. */
    private boolean edgeConsumed;
    /** Ladder finished for this edge and the status bar was still visible. */
    private boolean gaveUpVisible;
    private boolean behaviorChanged;
    private final WindowInsetsController[] behaviorControllers = new WindowInsetsController[3];
    private final int[] savedBehaviors = new int[3];
    private int behaviorCount;
    private boolean sysUiTouched;
    private boolean sysUiHadFullscreen;
    private boolean sysUiHadImmersive;
    private View sysUiDecor;
    private boolean addedFullscreenFlag;
    private int step;
    private long hideRequestedAt;
    private long stepStartedAt;
    private Boolean lastVisible;
    private boolean confirmedHidden;
    /** Insets showed the bar again after a confirmed hide. Keeps pre-draw running for re-assert. */
    private boolean insetsShowLogged;
    private long lastReassertAt;
    private long reassertWindowStart;
    private int reassertCount;
    private boolean reassertStopped;
    private long cooldownUntil;
    private boolean releasing;

    /**
     * True while the header should keep the last status-bar inset: a hide is in effect
     * and the insets say the bar is gone, or the request is still inside {@link #FREEZE_GRACE_MS}.
     * False after the ladder gives up with the bar still visible.
     */
    boolean freezeForHeader() {
        if (gaveUpVisible || !hiddenByUs) return false;
        if (lastVisible != null && !lastVisible) return true;
        return hideRequestedAt != 0 && SystemClock.uptimeMillis() - hideRequestedAt < FREEZE_GRACE_MS;
    }

    /** The ladder gave up and the status bar is still shown. Drop a frozen inset immediately. */
    boolean freezeAbort() {
        return gaveUpVisible;
    }

    /** Another frame is required to finish the ladder or a re-assert. */
    boolean needsFrame() {
        if (!edgeConsumed || gaveUpVisible) return false;
        if (!confirmedHidden) return true;
        return insetsShowLogged && !reassertStopped;
    }

    /**
     * Starts a hide edge. Returns true only after {@code hide()} has run on a non-null
     * controller of an attached, focused window (or the legacy fullscreen flag on older APIs).
     * Otherwise the caller retries on a later frame.
     */
    boolean requestHide(Window window, View bar) {
        if (releasing) return false;
        long now = SystemClock.uptimeMillis();
        if (now < cooldownUntil) return false;
        if (edgeConsumed) return true;
        if (window != null) this.window = window;
        if (bar != null) this.anchor = bar;
        boolean attached = bar != null && bar.isAttachedToWindow();
        boolean focus = focused(window, bar);
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                return startLegacy(window, bar, attached, focus, now);
            }
            Pick pick = resolve(window, bar);
            if (!attached || !focus || pick.chosen == null) return false;
            hideOn(pick.chosen, bar);
            step = 1;
            stepStartedAt = now;
            hideRequestedAt = now;
            edgeConsumed = true;
            hiddenByUs = true;
            return true;
        } catch (Throwable t) {
            noteException(t);
            return false;
        }
    }

    /**
     * Keeps the status bar hidden for as long as the caller wants it hidden. A scroll edge
     * that already ran {@code hide()} still hides again if the bar is visible, and applies
     * the fullscreen flag so status icons are not left behind.
     */
    boolean holdHidden(Window window, View bar) {
        if (!hiddenByUs || !edgeConsumed) return requestHide(window, bar);
        if (window != null) this.window = window;
        if (bar != null) anchor = bar;
        try {
            Boolean visible = readVisible(anchor);
            if (!Boolean.FALSE.equals(visible)) {
                Pick pick = resolve(this.window, anchor);
                WindowInsetsController controller = used != null ? used : pick.chosen;
                if (controller != null) hideOn(controller, anchor);
            }
            // Insets can report the bar gone while a status icon is still drawn.
            applySysUi(this.window, anchor);
            applyFullscreenFlag();
            tick(anchor, this.window);
            return true;
        } catch (Throwable t) {
            noteException(t);
            return hiddenByUs;
        }
    }

    /** One pre-draw while an edge is in progress. Advances the ladder and re-asserts. */
    void tick(View bar, Window window) {
        if (releasing || !edgeConsumed) return;
        long now = SystemClock.uptimeMillis();
        if (now < cooldownUntil) return;
        if (bar != null) anchor = bar;
        if (window != null) this.window = window;
        try {
            Boolean visible = readVisible(anchor);
            if (Boolean.FALSE.equals(visible)) {
                onHidden();
                return;
            }
            // A missing inset read is not a show. Do not escalate a hide that already landed.
            if (confirmedHidden) {
                if (Boolean.TRUE.equals(visible)) {
                    if (!insetsShowLogged) insetsShowLogged = true;
                    reassert(now);
                }
                return;
            }
            if (gaveUpVisible) return;
            if (now - stepStartedAt < STEP_WAIT_MS) return;
            escalate(now);
        } catch (Throwable t) {
            noteException(t);
        }
    }

    /** Undoes every step this edge applied, then shows the status bar. */
    void release(String reason) {
        if (releasing) return;
        boolean work = hiddenByUs || behaviorChanged || sysUiTouched || addedFullscreenFlag;
        if (!work) return;
        releasing = true;
        boolean visual = hiddenByUs || behaviorChanged || sysUiTouched || addedFullscreenFlag;
        Window held = window;
        View heldView = anchor != null ? anchor : sysUiDecor;
        try {
            if (visual) {
                restoreSysUi(held, heldView);
                if (addedFullscreenFlag && held != null) {
                    held.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    addedFullscreenFlag = false;
                }
                showAndRestoreBehavior();
            }
        } catch (Throwable t) {
            noteException(t);
        } finally {
            reset();
            releasing = false;
        }
    }

    private boolean startLegacy(Window window, View bar, boolean attached, boolean focus, long now) {
        if (!attached || !focus) return false;
        applySysUi(window, bar);
        step = 3;
        stepStartedAt = now;
        hideRequestedAt = now;
        edgeConsumed = true;
        hiddenByUs = true;
        return true;
    }

    private void onHidden() {
        confirmedHidden = true;
        gaveUpVisible = false;
        insetsShowLogged = false;
    }

    private void escalate(long now) {
        if (step >= 4) {
            if (!gaveUpVisible) gaveUpVisible = true;
            return;
        }
        int next = step + 1;
        if (next == 2) stepOther(now);
        else if (next == 3) stepSysUi(now);
        else stepFlag(now);
    }

    private void stepOther(long now) {
        step = 2;
        stepStartedAt = now;
        Pick pick = resolve(window, anchor);
        WindowInsetsController other = otherController(pick);
        if (other == null) {
            stepSysUi(now);
            return;
        }
        hideOn(other, anchor);
    }

    private void stepSysUi(long now) {
        step = 3;
        stepStartedAt = now;
        applySysUi(window, anchor);
    }

    private void stepFlag(long now) {
        step = 4;
        stepStartedAt = now;
        if (window == null || !windowHostsBar()) {
            gaveUpVisible = true;
            return;
        }
        int flags = window.getAttributes().flags;
        if ((flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) == 0) {
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            addedFullscreenFlag = true;
        }
    }

    /** The resolved activity window is the one that actually contains the bar. */
    private boolean windowHostsBar() {
        if (window == null || anchor == null) return false;
        View decor = window.getDecorView();
        if (decor == null) return false;
        if (anchor.getRootView() == decor) return true;
        return anchor.getWindowToken() != null && anchor.getWindowToken().equals(decor.getWindowToken());
    }

    private void reassert(long now) {
        if (reassertStopped) return;
        if (lastReassertAt != 0 && now - lastReassertAt < REASSERT_GAP_MS) return;
        if (reassertWindowStart == 0 || now - reassertWindowStart > REASSERT_WINDOW_MS) {
            reassertWindowStart = now;
            reassertCount = 0;
        }
        if (reassertCount >= REASSERT_LIMIT) {
            reassertStopped = true;
            return;
        }
        reassertCount++;
        lastReassertAt = now;
        if (step >= 4) {
            if (window != null) {
                int flags = window.getAttributes().flags;
                if ((flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) == 0) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                    addedFullscreenFlag = true;
                }
            }
        } else if (step >= 3) {
            applySysUi(window, anchor);
        } else if (used != null) {
            ensureBehavior(used);
            used.hide(WindowInsets.Type.statusBars());
        }
    }

    private void hideOn(WindowInsetsController controller, View bar) {
        ensureBehavior(controller);
        controller.hide(WindowInsets.Type.statusBars());
        applySysUi(window, bar);
        applyFullscreenFlag();
        used = controller;
        readVisible(bar);
    }

    /** Status bar only. Navigation flags are not set. */
    private void applyFullscreenFlag() {
        if (window == null || !windowHostsBar()) return;
        int flags = window.getAttributes().flags;
        if ((flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) == 0) {
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            addedFullscreenFlag = true;
        }
    }

    private void ensureBehavior(WindowInsetsController controller) {
        if (controller == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        for (int i = 0; i < behaviorCount; i++) {
            if (behaviorControllers[i] == controller) {
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                return;
            }
        }
        int current = controller.getSystemBarsBehavior();
        controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        if (behaviorCount < behaviorControllers.length) {
            behaviorControllers[behaviorCount] = controller;
            savedBehaviors[behaviorCount] = current;
            behaviorCount++;
            behaviorChanged = true;
        }
    }

    private void showAndRestoreBehavior() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        boolean shown = false;
        WindowInsetsController fallback = used;
        if (fallback == null && anchor != null) {
            try {
                fallback = anchor.getWindowInsetsController();
            } catch (Throwable t) {
                noteException(t);
            }
        }
        WindowInsetsController[] order = new WindowInsetsController[behaviorCount + 1];
        int n = 0;
        if (fallback != null) order[n++] = fallback;
        for (int i = 0; i < behaviorCount; i++) order[n++] = behaviorControllers[i];
        for (int i = 0; i < n; i++) {
            WindowInsetsController controller = order[i];
            if (controller == null || shown) continue;
            try {
                controller.show(WindowInsets.Type.statusBars());
                shown = true;
            } catch (Throwable t) {
                noteException(t);
            }
        }
        for (int i = 0; i < behaviorCount; i++) {
            WindowInsetsController controller = behaviorControllers[i];
            if (controller == null) continue;
            try {
                controller.setSystemBarsBehavior(savedBehaviors[i]);
            } catch (Throwable t) {
                noteException(t);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private void applySysUi(Window window, View bar) {
        View decor = window != null && windowHostsBar() ? window.getDecorView() : null;
        if (decor == null && bar != null) decor = bar.getRootView();
        if (decor == null) return;
        int current = decor.getSystemUiVisibility();
        if (!sysUiTouched) {
            sysUiHadFullscreen = (current & View.SYSTEM_UI_FLAG_FULLSCREEN) != 0;
            sysUiHadImmersive = (current & View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY) != 0;
            sysUiTouched = true;
            sysUiDecor = decor;
        }
        int add = View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        if ((current & add) != add) decor.setSystemUiVisibility(current | add);
    }

    @SuppressWarnings("deprecation")
    private void restoreSysUi(Window window, View bar) {
        if (!sysUiTouched) return;
        View decor = sysUiDecor;
        if (decor == null && window != null) decor = window.getDecorView();
        if (decor == null && bar != null) decor = bar.getRootView();
        if (decor != null) {
            int clear = 0;
            if (!sysUiHadFullscreen) clear |= View.SYSTEM_UI_FLAG_FULLSCREEN;
            if (!sysUiHadImmersive) clear |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            if (clear != 0) {
                int current = decor.getSystemUiVisibility();
                decor.setSystemUiVisibility(current & ~clear);
            }
        }
        sysUiTouched = false;
        sysUiHadImmersive = false;
        sysUiDecor = null;
    }

    private Boolean readVisible(View bar) {
        if (bar == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null;
        WindowInsets insets = bar.getRootWindowInsets();
        if (insets == null) return null;
        boolean visible = insets.isVisible(WindowInsets.Type.statusBars());
        lastVisible = visible;
        return visible;
    }

    private Pick resolve(Window window, View bar) {
        Pick pick = new Pick();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return pick;
        if (bar != null) pick.bar = bar.getWindowInsetsController();
        if (window != null && window.getDecorView() != null) {
            pick.decor = window.getDecorView().getWindowInsetsController();
        }
        if (window != null) pick.window = window.getInsetsController();
        if (pick.bar != null) pick.chosen = pick.bar;
        else if (pick.decor != null) pick.chosen = pick.decor;
        else if (pick.window != null) pick.chosen = pick.window;
        return pick;
    }

    /** The first controller that is not the one {@link #hideOn} already used. */
    private WindowInsetsController otherController(Pick pick) {
        if (pick.bar != null && pick.bar != used) return pick.bar;
        if (pick.decor != null && pick.decor != used) return pick.decor;
        if (pick.window != null && pick.window != used) return pick.window;
        return null;
    }

    private static boolean focused(Window window, View bar) {
        if (window != null && window.getDecorView() != null) return window.getDecorView().hasWindowFocus();
        return bar != null && bar.hasWindowFocus();
    }

    private void noteException(Throwable t) {
        cooldownUntil = SystemClock.uptimeMillis() + COOLDOWN_MS;
    }

    private void reset() {
        hiddenByUs = false;
        edgeConsumed = false;
        gaveUpVisible = false;
        behaviorChanged = false;
        for (int i = 0; i < behaviorControllers.length; i++) behaviorControllers[i] = null;
        behaviorCount = 0;
        sysUiTouched = false;
        sysUiHadFullscreen = false;
        sysUiHadImmersive = false;
        sysUiDecor = null;
        addedFullscreenFlag = false;
        window = null;
        anchor = null;
        used = null;
        step = 0;
        hideRequestedAt = 0;
        stepStartedAt = 0;
        lastVisible = null;
        confirmedHidden = false;
        insetsShowLogged = false;
        lastReassertAt = 0;
        reassertWindowStart = 0;
        reassertCount = 0;
        reassertStopped = false;
        cooldownUntil = 0;
    }

    private static final class Pick {
        WindowInsetsController bar;
        WindowInsetsController decor;
        WindowInsetsController window;
        WindowInsetsController chosen;
    }
}
