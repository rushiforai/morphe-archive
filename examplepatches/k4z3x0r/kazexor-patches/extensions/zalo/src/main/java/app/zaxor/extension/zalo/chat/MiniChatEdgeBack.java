/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.graphics.Insets;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;

import java.lang.ref.WeakReference;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Edge-swipe back for the open Mini Chat where the launcher keeps the back gesture.
 *
 * <p>The open Mini Chat is a touchable overlay window, and Zalo minimizes it when the window gets
 * {@code KEYCODE_BACK}. With gesture navigation the system turns an edge swipe into a back event
 * for the focused window, but HyperOS keeps the gesture for its launcher while the home screen (or
 * a home-screen folder) is the top app, so the chat never gets it and cannot be closed by swiping.
 *
 * <p>This watches swipes that start in the system gesture area at the left or right edge of the
 * open chat window. The system takes the swipes it turns into a back: the window then gets
 * {@code ACTION_CANCEL}, or (on HyperOS with an app below) no touch at all. So a back swipe the
 * window sees to its end gets no back from the system, and this delivers one at once: it closes the
 * keyboard if the keyboard was open, otherwise it sends {@code KEYCODE_BACK} to the window. For a
 * swipe the system took over, it waits a moment for the system's back and delivers one only if
 * none came. After it delivered one, a late system back reaching the window is dropped so the chat
 * does not go back twice.
 *
 * <p>Like the system, it takes a back swipe from the chat once the swipe has gone a little way
 * inward ({@value #TAKE_SLOP_FRACTION} of a touch slop, before Zalo's own swipes start): Zalo gets
 * {@code ACTION_CANCEL} and none of the rest, so the swipe does not also drag a message (swipe to
 * reply) or scroll. Taps and vertical drags at the edge stay Zalo's.
 *
 * <p>While a swipe the window gets goes on, {@link MiniChatEdgeBackIndicator} shows a back badge at
 * the edge, as the system does where it handles the swipe, and the phone ticks when the swipe
 * crosses the point where it goes back (and again if it comes back under it).
 * Without gesture navigation (no gesture area, and the settings do not say gestures) nothing
 * changes.
 *
 * <p>Some systems report no gesture area to overlay windows even with gesture navigation; then a
 * {@value #FALLBACK_EDGE_DP} dp edge is used when the navigation settings say gestures.
 */
final class MiniChatEdgeBack {
    private static final String TAG = "ChatHeadAction";

    /** Wait for the system's own back after the system took the swipe over. */
    static final long TAKEN_OVER_BACK_WAIT_MS = 400;
    /** How long a late system back is dropped after this delivered one. */
    static final long LATE_BACK_DROP_MS = 1500;
    /** Inward travel that makes a swipe the window saw to its end a back swipe. */
    static final float BACK_SWIPE_DP = 32.0f;
    /**
     * Inward travel a swipe needs before the system took it over. The system takes a swipe over
     * about a touch slop in, so the window sees only a few dp of it.
     */
    static final float TAKEN_OVER_SWIPE_DP = 2.0f;
    /** Part of a touch slop a swipe goes inward before it is taken from Zalo, as the system does. */
    static final float TAKE_SLOP_FRACTION = 0.75f;
    /** Edge width used when gesture navigation is on but the window gets no gesture area. */
    static final float FALLBACK_EDGE_DP = 24.0f;
    /** Touches this close to a side edge of the open chat are logged, to see what the window gets. */
    private static final float LOGGED_EDGE_DP = 48.0f;

    /** Width of the left and right gesture areas and height of the bottom one, in pixels. */
    interface GestureArea {
        int[] of(View window);
    }

    private static final GestureArea SYSTEM_GESTURE_AREA = MiniChatEdgeBack::systemGestureArea;
    private static GestureArea gestureArea = SYSTEM_GESTURE_AREA;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final int LEFT = 1;
    private static final int RIGHT = 2;

    private static WeakReference<View> swipeWindow = new WeakReference<>(null);
    private static int swipeEdge;
    private static float downX;
    private static float downY;
    private static float inward;
    private static float sideways;
    private static long swipeStartedAt;
    private static boolean keyboardAtStart;
    private static boolean armed;
    /** This gesture was taken from Zalo: keep the rest of it, up to its UP or CANCEL. */
    private static boolean holding;
    /** Zalo is being sent the cancel for a gesture taken from it. */
    private static boolean cancelling;
    private static MiniChatEdgeBackIndicator indicator;

    private static long lastSystemBackAt = -1;
    private static boolean sending;
    private static boolean dropLateBack;
    private static long dropLateBackUntil;
    private static String areaSource = "";

    private static Runnable pending;

    private MiniChatEdgeBack() { }

    /**
     * Every touch Zalo's Mini Chat window gets, before Zalo handles it. Returns true to keep it from
     * Zalo: the rest of a gesture taken from the chat.
     */
    static boolean onTouch(View window, MotionEvent event) {
        if (cancelling) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) holding = false;
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                startSwipe(window, event);
                break;
            case MotionEvent.ACTION_MOVE:
                if (swipeEdge != 0) {
                    track(window, event);
                    takeFromZaloIfBackSwipe(window, event);
                }
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                swipeEdge = 0;
                removeIndicator();
                break;
            case MotionEvent.ACTION_UP:
                if (swipeEdge != 0) {
                    track(window, event);
                    endSwipe(window, false);
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                if (swipeEdge != 0) endSwipe(window, true);
                break;
            default:
                break;
        }
        boolean keep = holding;
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) holding = false;
        return keep;
    }

    /** Once the swipe has gone a little way inward, cancels it for Zalo and keeps the rest. */
    private static void takeFromZaloIfBackSwipe(View window, MotionEvent event) {
        if (holding || window != swipeWindow.get()) return;
        float take = TAKE_SLOP_FRACTION * ViewConfiguration.get(window.getContext()).getScaledTouchSlop();
        if (inward < take || inward <= sideways) return;
        holding = true;
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        cancelling = true;
        try {
            window.dispatchTouchEvent(cancel);
        } finally {
            cancelling = false;
            cancel.recycle();
        }
    }

    /**
     * Every key event Zalo's Mini Chat window gets, before Zalo handles it. Returns true to drop
     * it: only a system back arriving after this already sent one for the same swipe.
     */
    static boolean onKey(View window, KeyEvent event) {
        if (event.getKeyCode() != KeyEvent.KEYCODE_BACK || sending) return false;
        if (dropLateBack) {
            if (SystemClock.uptimeMillis() <= dropLateBackUntil) {
                if (event.getAction() == KeyEvent.ACTION_UP) dropLateBack = false;
                log("Mini Chat edge swipe: dropped the system's late back");
                return true;
            }
            dropLateBack = false;
        }
        lastSystemBackAt = SystemClock.uptimeMillis();
        return false;
    }

    private static void startSwipe(View window, MotionEvent event) {
        swipeEdge = 0;
        armed = false;
        removeIndicator();
        if (!isOpenChat(window)) return;
        float x = event.getX();
        float y = event.getY();
        float density = window.getResources().getDisplayMetrics().density;
        float logged = LOGGED_EDGE_DP * density;
        boolean nearEdge = x <= logged || x >= window.getWidth() - logged;
        areaSource = "given";
        int[] area = gestureArea.of(window);
        if (area == null || (area[0] <= 0 && area[1] <= 0)) {
            if (nearEdge) {
                log("Mini Chat edge swipe: touch at " + Math.round(x) + "," + Math.round(y)
                    + " but no gesture area (" + areaSource + "), ignored");
            }
            return;
        }
        String where = Math.round(x) + "," + Math.round(y) + " in " + window.getWidth() + "x"
            + window.getHeight() + ", gesture area " + area[0] + "/" + area[1] + "/" + area[2]
            + " px (" + areaSource + ")";
        if (y >= window.getHeight() - area[2]) {
            if (nearEdge) log("Mini Chat edge swipe: touch at " + where + " is in the bottom area, ignored");
            return;
        }
        if (area[0] > 0 && x <= area[0]) {
            swipeEdge = LEFT;
        } else if (area[1] > 0 && x >= window.getWidth() - area[1]) {
            swipeEdge = RIGHT;
        } else {
            if (nearEdge) log("Mini Chat edge swipe: touch at " + where + " is outside the edge, ignored");
            return;
        }
        log("Mini Chat edge swipe: started at " + where);
        swipeWindow = new WeakReference<>(window);
        downX = x;
        downY = y;
        inward = 0;
        sideways = 0;
        swipeStartedAt = SystemClock.uptimeMillis();
        keyboardAtStart = isKeyboardVisible(window);
    }

    private static void track(View window, MotionEvent event) {
        inward = swipeEdge == LEFT ? event.getX() - downX : downX - event.getX();
        sideways = Math.abs(event.getY() - downY);
        if (window != swipeWindow.get()) return;
        float needed = BACK_SWIPE_DP * window.getResources().getDisplayMetrics().density;
        // The same test endSwipe makes for a swipe the window sees to its end.
        boolean goesBack = inward >= needed && inward > sideways;
        // Not before a touch slop: where the system handles the swipe, it takes it about there.
        int slop = ViewConfiguration.get(window.getContext()).getScaledTouchSlop();
        float shown = inward > slop && inward > sideways ? inward / needed : 0.0f;
        if (indicator == null && shown > 0.0f) indicator = new MiniChatEdgeBackIndicator(window, swipeEdge == LEFT);
        if (indicator != null) indicator.update(event.getY(), shown, goesBack);
        if (goesBack != armed) {
            armed = goesBack;
            tick(window, goesBack);
        }
    }

    private static void tick(View window, boolean goesBack) {
        int feedback;
        if (Build.VERSION.SDK_INT >= 34) {
            feedback = goesBack ? HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE
                : HapticFeedbackConstants.GESTURE_THRESHOLD_DEACTIVATE;
        } else {
            feedback = goesBack ? HapticFeedbackConstants.VIRTUAL_KEY : HapticFeedbackConstants.CLOCK_TICK;
        }
        window.performHapticFeedback(feedback);
    }

    private static void removeIndicator() {
        if (indicator != null) indicator.remove();
        indicator = null;
    }

    private static void fadeIndicator() {
        if (indicator != null) indicator.fadeOut();
        indicator = null;
    }

    private static void endSwipe(View window, boolean takenOver) {
        swipeEdge = 0;
        armed = false;
        // The system draws its own indicator for a swipe it took over.
        if (takenOver) removeIndicator();
        if (window != swipeWindow.get()) {
            removeIndicator();
            return;
        }
        float density = window.getResources().getDisplayMetrics().density;
        float needed = (takenOver ? TAKEN_OVER_SWIPE_DP : BACK_SWIPE_DP) * density;
        String travel = (takenOver ? "taken over by the system" : "ended")
            + (holding ? " (kept from Zalo)" : "") + " after "
            + Math.round(inward / density) + " dp inward, " + Math.round(sideways / density) + " dp sideways, "
            + (SystemClock.uptimeMillis() - swipeStartedAt) + " ms";
        if (inward < needed || inward <= sideways) {
            fadeIndicator();
            log("Mini Chat edge swipe: " + travel + ", not a back swipe");
            return;
        }
        final long startedAt = swipeStartedAt;
        final boolean keyboard = keyboardAtStart;
        // The chat stays open when the swipe closes the keyboard; otherwise it closes now.
        if (keyboard) {
            fadeIndicator();
        } else {
            removeIndicator();
        }
        final WeakReference<View> ref = new WeakReference<>(window);
        if (pending != null) MAIN.removeCallbacks(pending);
        pending = () -> {
            pending = null;
            deliverBack(ref.get(), startedAt, keyboard, takenOver);
        };
        if (takenOver) {
            log("Mini Chat edge swipe: " + travel + ", waiting for the system's back");
            MAIN.postDelayed(pending, TAKEN_OVER_BACK_WAIT_MS);
        } else {
            // The system did not take it, so it sends no back: deliver one once Zalo has the UP.
            log("Mini Chat edge swipe: " + travel + ", the system did not take it");
            MAIN.post(pending);
        }
    }

    private static void deliverBack(View window, long startedAt, boolean keyboard, boolean takenOver) {
        try {
            if (window == null || !isOpenChat(window)) {
                log("Mini Chat edge swipe: the chat closed by itself");
                return;
            }
            if (lastSystemBackAt >= startedAt) {
                log("Mini Chat edge swipe: the system's back arrived");
                return;
            }
            String why = takenOver ? "no back from the system" : "back swipe";
            if (keyboard) {
                // A system back closes the keyboard first; if it is already gone, something did.
                if (!isKeyboardVisible(window)) {
                    log("Mini Chat edge swipe: the keyboard closed by itself");
                    return;
                }
                InputMethodManager imm = window.getContext().getSystemService(InputMethodManager.class);
                if (imm != null) imm.hideSoftInputFromWindow(window.getWindowToken(), 0);
                dropLateBacks();
                log("Mini Chat edge swipe: " + why + ", closed the keyboard");
                return;
            }
            dropLateBacks();
            sendBack(window);
            log("Mini Chat edge swipe: " + why + ", sent back");
        } catch (Throwable error) {
            ZaxorLog.swallowedOnce(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG,
                "Mini Chat edge swipe back failed", error);
        }
    }

    private static void dropLateBacks() {
        dropLateBack = true;
        dropLateBackUntil = SystemClock.uptimeMillis() + LATE_BACK_DROP_MS;
    }

    private static void sendBack(View window) {
        long now = SystemClock.uptimeMillis();
        KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK, 0, 0,
            KeyCharacterMap.VIRTUAL_KEYBOARD, 0,
            KeyEvent.FLAG_FROM_SYSTEM | KeyEvent.FLAG_VIRTUAL_HARD_KEY, InputDevice.SOURCE_KEYBOARD);
        sending = true;
        try {
            window.dispatchKeyEvent(down);
            window.dispatchKeyEvent(KeyEvent.changeTimeRepeat(
                KeyEvent.changeAction(down, KeyEvent.ACTION_UP), SystemClock.uptimeMillis(), 0));
        } finally {
            sending = false;
        }
    }

    /** True while {@code window} is Zalo's Mini Chat window with the chat open (touchable). */
    static boolean isOpenChat(View window) {
        if (window == null || !window.isAttachedToWindow() || window.getVisibility() != View.VISIBLE) return false;
        if (!MiniChatRestMode.isHost(window)) return false;
        ViewGroup.LayoutParams raw = window.getLayoutParams();
        return raw instanceof WindowManager.LayoutParams
            && (((WindowManager.LayoutParams) raw).flags & WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) == 0;
    }

    private static boolean isKeyboardVisible(View window) {
        return Build.VERSION.SDK_INT >= 30 && Api30.isImeVisible(window);
    }

    private static int[] systemGestureArea(View window) {
        if (Build.VERSION.SDK_INT < 30) {
            areaSource = "Android " + Build.VERSION.SDK_INT;
            return null;
        }
        int[] insets = Api30.gestureInsets(window);
        int left = 0;
        int right = 0;
        int bottom = 0;
        if (insets != null) {
            left = insets[0];
            right = insets[1];
            bottom = insets[2];
        }
        if (left > 0 || right > 0) {
            areaSource = "insets";
            return new int[] { left, right, bottom };
        }
        String navigation = gestureNavigation(window);
        if (navigation == null) {
            areaSource = (insets == null ? "no insets" : "insets 0") + ", no gesture navigation in the settings";
            return null;
        }
        float density = window.getResources().getDisplayMetrics().density;
        int edge = Math.round(FALLBACK_EDGE_DP * density);
        areaSource = (insets == null ? "no insets" : "insets 0") + ", fallback for " + navigation;
        return new int[] { edge, edge, Math.max(bottom, edge) };
    }

    /** Which setting says gesture navigation is on, or null if none does (or none can be read). */
    private static String gestureNavigation(View window) {
        android.content.ContentResolver resolver = window.getContext().getContentResolver();
        try {
            if (Settings.Secure.getInt(resolver, "navigation_mode", -1) == 2) return "navigation_mode 2";
        } catch (Throwable ignored) {
            // Not readable here.
        }
        try {
            if (Settings.Global.getInt(resolver, "force_fsg_nav_bar", 0) == 1) return "force_fsg_nav_bar 1";
        } catch (Throwable ignored) {
            // Not readable here.
        }
        return null;
    }

    /** Android 11+ window insets, kept apart so older devices never load them. */
    private static final class Api30 {
        static boolean isImeVisible(View window) {
            WindowInsets insets = window.getRootWindowInsets();
            return insets != null && insets.isVisible(WindowInsets.Type.ime());
        }

        /** Left, right and bottom gesture insets in pixels, or null when the window has none. */
        static int[] gestureInsets(View window) {
            WindowInsets insets = window.getRootWindowInsets();
            if (insets == null) return null;
            Insets sides = insets.getInsets(WindowInsets.Type.systemGestures());
            Insets mandatory = insets.getInsets(WindowInsets.Type.mandatorySystemGestures());
            return new int[] { sides.left, sides.right, Math.max(sides.bottom, mandatory.bottom) };
        }
    }

    private static void log(String message) {
        ZaxorLog.d(Patch.CHAT_HEADS_INSTEAD_OF_ANDROID_BUBBLES, TAG, message);
    }

    // ---- tests -------------------------------------------------------------------------------

    static void setGestureAreaForTest(GestureArea area) {
        gestureArea = area != null ? area : SYSTEM_GESTURE_AREA;
    }

    static MiniChatEdgeBackIndicator indicatorForTest() {
        return indicator;
    }

    static void resetForTest() {
        if (pending != null) MAIN.removeCallbacks(pending);
        pending = null;
        removeIndicator();
        armed = false;
        holding = false;
        cancelling = false;
        swipeEdge = 0;
        swipeWindow = new WeakReference<>(null);
        lastSystemBackAt = -1;
        sending = false;
        dropLateBack = false;
        areaSource = "";
        gestureArea = SYSTEM_GESTURE_AREA;
    }
}
