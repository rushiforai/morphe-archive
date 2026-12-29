package app.morphe.extension.newx.misc;

import android.animation.ValueAnimator;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.DecelerateInterpolator;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

import kotlin.jvm.functions.Function1;

/** Decides whether X uses its liquid-glass bottom bar. */
public final class GlassNavigationBar {
    private static final String SETTING = "newx.navigation.glass_navigation_bar";
    private static final String KEEP_EXPANDED_SETTING = "newx.navigation.glass_navigation_bar_keep_expanded";

    private static final int REPLY_BOX = 1;
    private static int replyBoxes;
    private static Object replyBoxOnScreen;
    private static volatile boolean stockHidden;

    // Measured on the bar of X: its margin, and what the patch leaves of its width.
    private static final float BAR_MARGIN = 20f;
    private static final float BAR_WIDTH_LOST = 2 * BAR_MARGIN + 14f;
    private static final float BAR_SCALE = 0.85f;
    /** Lowers the scaled bar by 3dp, onto the middle of the button. */
    private static final float ROW_PIVOT_Y = 0.5f + 3f / (62f * (1f - BAR_SCALE));
    private static final long SLIDE_MS = 260;
    /** Longer than the moment without a button while one screen replaces another. */
    private static final long SETTLE_MS = 90;

    private static Handler handler;
    private static final Runnable CENTER = () -> slideTo(1f);
    private static final Function1<Object, Object> BUTTON_SHOWN = scope -> {
        onButtonShown();
        return new GlassBarButtonGone();
    };
    private static int buttons;
    /** From 0, beside the button, to 1, in the middle of the screen. */
    private static float centered;
    private static Object centeredState;
    private static ValueAnimator slide;

    private GlassNavigationBar() {
    }

    /** Injection point: runs while a button beside the bar is composed. */
    public static void followButton(Object composer) {
        runEffect(BUTTON_SHOWN, BUTTON_SHOWN, composer);
    }

    /** Replaced by the patch. */
    public static void runEffect(Object key, Object effect, Object composer) {
    }

    private static void onButtonShown() {
        buttons++;
        handler().removeCallbacks(CENTER);
        slideTo(0f);
    }

    static void onButtonGone() {
        buttons = Math.max(0, buttons - 1);
        if (buttons == 0) settleWithoutButton();
    }

    private static Handler handler() {
        if (handler == null) handler = new Handler(Looper.getMainLooper());
        return handler;
    }

    private static void settleWithoutButton() {
        handler().removeCallbacks(CENTER);
        handler().postDelayed(CENTER, SETTLE_MS);
    }

    private static void slideTo(float target) {
        if (slide != null) slide.cancel();
        if (centered == target) return;
        slide = ValueAnimator.ofFloat(centered, target);
        slide.setDuration(SLIDE_MS);
        slide.setInterpolator(new DecelerateInterpolator(1.6f));
        slide.addUpdateListener(animator -> {
            centered = (float) animator.getAnimatedValue();
            if (centeredState != null) writeState(centeredState, centered);
        });
        slide.start();
    }

    /** The point to scale around, as a fraction of the bar's width, that puts the bar in the middle. */
    static float centerPivot(float screenWidth) {
        float full = screenWidth - BAR_WIDTH_LOST;
        float shift = (screenWidth - full * BAR_SCALE) / 2f - BAR_MARGIN;
        return Math.max(0f, Math.min(1f, shift / (full * (1f - BAR_SCALE))));
    }

    /** Compose packs the two coordinates into one long. */
    private static long currentOrigin() {
        if (centeredState == null) {
            centeredState = newState(centered);
            if (buttons == 0) settleWithoutButton();
        }
        // Read the state every time, so that Compose lays the bar out again while it slides.
        Object value = readState(centeredState);
        float progress = value instanceof Float fraction ? fraction : 0f;
        android.util.DisplayMetrics metrics = Resources.getSystem().getDisplayMetrics();
        float x = progress * centerPivot(metrics.widthPixels / metrics.density);
        return (long) Float.floatToRawIntBits(x) << 32 | Float.floatToRawIntBits(ROW_PIVOT_Y) & 0xFFFFFFFFL;
    }

    /** Injection point: receives X's own feature switch value. */
    public static boolean isEnabled(boolean stockEnabled) {
        try {
            return stockEnabled || SettingsRegistry.getBooleanOrDefault(SETTING, true);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read the glass navigation bar setting", exception);
            return stockEnabled;
        }
    }

    /** Injection point: stops the bar from collapsing to the current tab while scrolling. */
    public static boolean keepExpanded() {
        try {
            return SettingsRegistry.getBooleanOrDefault(KEEP_EXPANDED_SETTING, true);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read the glass navigation bar expansion setting", exception);
            return false;
        }
    }

    /** Injection point: the post button only shrinks along with the glass bar. */
    public static Object scalePostButton(Object modifier) {
        return isEnabled(false) ? scale(modifier) : modifier;
    }

    /** Injection point: the button sits in the bar's row whenever the bar stays expanded. */
    public static float collapsedFraction(float fraction) {
        return keepExpanded() ? 1f : fraction;
    }

    /** Injection point: sizes the bar and leaves room for the button beside it. */
    public static Object layoutBar(Object modifier) {
        return keepExpanded() ? padEnd(scaleAround(modifier, currentOrigin())) : scale(modifier);
    }

    /** Replaced by the patch. */
    public static Object scaleAround(Object modifier, long origin) {
        return modifier;
    }

    /** Replaced by the patch. */
    public static Object padEnd(Object modifier) {
        return modifier;
    }

    /** Injection point: keeps the bar's tap shield off the button beside it. */
    public static Object layoutShield(Object modifier) {
        return keepExpanded() ? padShield(modifier) : modifier;
    }

    /** Replaced by the patch. */
    public static Object padShield(Object modifier) {
        return modifier;
    }

    /** Injection point: a reply box came on screen. */
    public static void onReplyBoxShown() {
        updateReplyBoxes(1);
    }

    /** Injection point: something that registers with the bar went away. */
    public static void onDisposed(int kind) {
        if (kind == REPLY_BOX) updateReplyBoxes(-1);
    }

    /** Effects run on the main thread. A re-registration ends on the same count, so nothing flickers. */
    private static void updateReplyBoxes(int change) {
        replyBoxes = Math.max(0, replyBoxes + change);
        if (replyBoxOnScreen != null) writeState(replyBoxOnScreen, replyBoxes > 0);
    }

    /** Replaced by the patch. */
    public static Object newState(Object value) {
        return null;
    }

    /** Replaced by the patch. */
    public static Object readState(Object state) {
        return null;
    }

    /** Replaced by the patch. */
    public static void writeState(Object state, Object value) {
    }

    /** Injection point: X's own flag at the start of a composition. Runs on the main thread only. */
    public static void rememberHidden(boolean hidden) {
        stockHidden = hidden;
    }

    /** Injection point: puts X's own flag back before Compose stores it for the next composition. */
    public static boolean stockHidden() {
        return stockHidden;
    }

    /** Injection point: hides the bar while a reply box is on screen. */
    public static boolean isHidden(boolean stockHidden) {
        if (replyBoxOnScreen == null) replyBoxOnScreen = newState(replyBoxes > 0);
        // Always read the state, so that Compose knows this composition depends on it.
        boolean replyBox = Boolean.TRUE.equals(readState(replyBoxOnScreen));
        return stockHidden || (replyBox && keepExpanded());
    }

    /** The patch replaces this with a call to Compose's scale modifier. */
    public static Object scale(Object modifier) {
        return modifier;
    }
}
