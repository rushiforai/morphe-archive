package app.morphe.extension.youtube.patches;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.Property;
import android.view.HapticFeedbackConstants;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.ui.glass.GlassCapsuleDrawable;
import app.morphe.extension.shared.ui.glass.LiquidGlassBar;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.NavigationBar;
import app.morphe.extension.youtube.shared.NavigationBar.NavigationButton;
import app.morphe.extension.youtube.shared.PlayerType;

/**
 * V12.52: the Liquid Glass of the navigation bar, apart from the official {@link YouTubeGlassNavigationBar}, which
 * still lays the bar out and only calls this class. The drawing is in {@link LiquidGlassBar}; here are the settings,
 * the touches, hiding on scroll and when the bar is drawn again.
 */
@SuppressWarnings("unused")
public final class LiquidGlassNavigationBar {
    /** The state of one bar, by its official drawable. Held by a listener of its view. */
    private static final Map<GlassCapsuleDrawable, WeakReference<State>> states = new WeakHashMap<>();
    /** The last bar and its view. */
    private static WeakReference<LiquidGlassBar> currentBar = new WeakReference<>(null);
    private static WeakReference<View> currentView = new WeakReference<>(null);
    private static boolean tabsWatched;

    private LiquidGlassNavigationBar() {
    }

    /** Set to true when the patch is included. */
    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false;
    }

    static boolean isActive() {
        return isPatchIncluded() && Settings.LIQUID_GLASS_ENABLED.get();
    }

    /** Blur, refraction, opacity and reflection in percent. */
    private static int[] parameters() {
        return switch (Settings.LIQUID_GLASS_PRESET.get()) {
            case CLEAR -> new int[]{16, 85, 10, 64};
            case TINTED -> new int[]{90, 45, 65, 40};
            case CUSTOM -> new int[]{
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_BLUR),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_REFRACTION),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_OPACITY),
                    SeekBarPreference.clampToRange(Settings.LIQUID_GLASS_HIGHLIGHT)};
            default -> new int[]{28, 65, 25, 50};
        };
    }

    /**
     * Called for a new bar, in place of adding the official listener, which this one calls. While Liquid Glass is off
     * only the official listener is added.
     */
    static void addPreDrawListener(View view, GlassCapsuleDrawable.Host host, GlassCapsuleDrawable glass,
                                   ViewTreeObserver.OnPreDrawListener official) {
        if (!isActive()) {
            view.getViewTreeObserver().addOnPreDrawListener(official);
            return;
        }
        final LiquidGlassBar bar = new LiquidGlassBar(view, host, glass);
        bar.configure(parameters(), Settings.LIQUID_GLASS_POWER_SAVER.get(), Settings.LIQUID_GLASS_TOUCH.get(),
                Settings.LIQUID_GLASS_QUALITY.get().ordinal());
        resetHidden();
        final State state = new State(bar);
        states.put(glass, new WeakReference<>(state));
        currentBar = new WeakReference<>(bar);
        currentView = new WeakReference<>(view);
        Log.i("LiquidGlassNavigation", "v12.52 navigation bar glass");

        watchTabs();
        watchPlayer();
        final LiquidGlassTabClip clip = new LiquidGlassTabClip();
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(@NonNull View v) {
            }

            @Override public void onViewDetachedFromWindow(@NonNull View v) {
                clip.clear();
                if (v.getBackground() == glass) state.bar.resetMotion();
                clearGesture(v);
                if (v == currentView.get()) resetHidden();
            }
        });
        view.getViewTreeObserver().addOnGlobalLayoutListener(() -> state.laidOut = true);
        view.getViewTreeObserver().addOnPreDrawListener(() -> {
            // V12.25.1: nothing to keep up to date while the bar is shrunk away.
            if (hidden >= 1f) return true;
            final boolean was = view.getBackground() == glass;
            final boolean draw = official.onPreDraw();
            final boolean is = view.getBackground() == glass;
            if (was != is) {
                if (was) resetHidden();
                bar.onAppBackgroundChanged();
            }
            if (is) bar.redrawIfStale();
            // Clip the entire render node of the bar: background, children, foreground,
            // and its own overlay. A child-only outline misses native pressed effects.
            try {
                if (is && view.isAttachedToWindow()) clip.sync(view, host, glass.getBounds());
                else clip.clear();
            } catch (Exception ex) {
                clip.clear();
                Logger.printException(() -> "Liquid Glass capsule clip failure", ex);
            }
            return draw;
        });
    }

    private static void watchTabs() {
        if (tabsWatched) return;
        tabsWatched = true;
        NavigationBar.addOnNavigationButtonChangedListener(button -> Utils.runOnMainThread(() -> {
            LiquidGlassBar bar = currentBar.get();
            if (bar != null) bar.onSelectedTabChanged();
        }));
    }

    /** @return If the capsule was drawn. If not, the official drawable draws it. */
    static boolean draw(GlassCapsuleDrawable glass, Canvas canvas, RectF capsule) {
        State state = stateOf(glass);
        if (state == null) return false;
        state.bar.draw(canvas, capsule);
        return true;
    }

    /** @return Null if the official class draws the bar. */
    @Nullable
    private static State stateOf(GlassCapsuleDrawable glass) {
        WeakReference<State> reference = states.get(glass);
        return reference == null ? null : reference.get();
    }

    /** The tint of the app over its blurred background, lighter than with the official glass. */
    static boolean lightenBlurTint(Paint tint, float opacityScale) {
        if (!isActive()) return false;
        final int alpha = tint.getAlpha();
        // Only the translucent tint, not a solid bar color.
        if (alpha > 0 && alpha < 255) {
            tint.setAlpha(Math.round(255 * GlassCapsuleDrawable.scaledAlpha(
                    Utils.isDarkModeEnabled() ? 0.18f : 0.24f, opacityScale)));
        }
        return true;
    }

    // The buttons.

    /**
     * A bar, and when its buttons were measured. V12.25.2: they are measured again after a layout of the window,
     * when another button is selected, the theme changes or the app replaces the background of a button,
     * and otherwise a few times a second. They were measured on every frame drawn in the window, while their
     * size only changes with a layout.
     */
    private static final class State {
        private static final long MAX_AGE_MILLISECONDS = 250;
        final LiquidGlassBar bar;
        boolean laidOut = true;
        private long measured;
        private boolean dark;
        private View selected;
        private List<View> buttons = Collections.emptyList();

        State(LiquidGlassBar bar) {
            this.bar = bar;
        }

        boolean isMeasureDue() {
            if (laidOut || dark != bar.getGlass().isDark() || selected != bar.getSelectedTab()
                    || SystemClock.uptimeMillis() - measured >= MAX_AGE_MILLISECONDS) return true;
            for (int i = 0, count = buttons.size(); i < count; i++) {
                if (!(buttons.get(i).getBackground() instanceof GlassCapsuleDrawable.ButtonRipple)) return true;
            }
            return false;
        }

        void measured(List<View> measuredButtons) {
            laidOut = false;
            measured = SystemClock.uptimeMillis();
            dark = bar.getGlass().isDark();
            selected = bar.getSelectedTab();
            buttons = measuredButtons;
        }
    }

    static boolean isMeasureDue(GlassCapsuleDrawable glass) {
        State state = stateOf(glass);
        return state == null || state.isMeasureDue();
    }

    /**
     * Called after the buttons were measured.
     *
     * @param appBackgrounds The backgrounds the app gave the buttons, which the official class puts back.
     * @return If the buttons have their touch feedback. If not, the official class gives it to them.
     */
    static boolean setButtonRipples(List<View> buttons, GlassCapsuleDrawable glass,
                                    Map<View, Drawable> appBackgrounds) {
        State state = stateOf(glass);
        if (state == null) return false;
        state.measured(buttons);
        final boolean dark = glass.isDark();
        for (View button : buttons) {
            Drawable background = button.getBackground();
            if (background instanceof GlassCapsuleDrawable.ButtonRipple ripple) {
                if (ripple.matches(dark)) continue;
            } else {
                appBackgrounds.put(button, background);
            }
            button.setBackground(new LiquidGlassBar.Ripple(button, state.bar, dark, isDestination(button)));
        }
        return true;
    }

    /** Only regular navigation destinations, not action buttons. */
    private static final NavigationButton[] DESTINATIONS = {NavigationButton.HOME, NavigationButton.SHORTS,
            NavigationButton.SUBSCRIPTIONS, NavigationButton.LIBRARY, NavigationButton.NOTIFICATIONS};

    private static boolean isDestination(View view) {
        for (NavigationButton button : DESTINATIONS) {
            if (YouTubeGlassNavigationBar.getTabView(button) == view) return true;
        }
        return false;
    }

    // V12.25: when the official patch hides the bar on scroll, the bar shrinks and fades away
    // instead of sliding out, and grows back when it is shown. Only the drawing is changed: the app
    // finds the touched tab from unscaled tab sizes and screen locations, so View.setScaleX()
    // would make touches select the wrong tab.
    private static final float HIDDEN_SCALE = 0.6f;
    private static final long HIDE_MILLISECONDS = 250;
    private static final Matrix hideMatrix = new Matrix();
    private static final Interpolator HIDE_INTERPOLATOR = new PathInterpolator(0.3f, 0f, 0.2f, 1f);
    /** 0 is shown at full size, 1 is gone. */
    private static float hidden;
    private static long growDrawn;
    private static WeakReference<View> hiddenContainer = new WeakReference<>(null);

    private static final Property<View, Float> HIDDEN = new Property<View, Float>(Float.class, "liquidHidden") {
        @Override public Float get(View container) {
            return hidden;
        }

        @Override public void set(View container, Float value) {
            showHidden(container, value);
        }
    };

    /**
     * A bar that was hidden one way is always shown again the same way.
     *
     * @param drawBlurAgain Draws the blurred background of the app again.
     * @param shown         Called when the bar is shown again.
     * @return Shrinks the bar away or grows it back, or null if the official patch slides it.
     */
    @Nullable
    static ObjectAnimator shrinkAnimator(View container, boolean hide, Runnable drawBlurAgain, Runnable shown) {
        if (hide) {
            if (Build.VERSION.SDK_INT < 29 || !YouTubeGlassNavigationBar.isEnabled() || !isActive()
                    || !Settings.LIQUID_GLASS_MINIMIZE.get() || container.getTranslationY() != 0f) return null;
            View view = currentView.get();
            LiquidGlassBar bar = currentBar.get();
            if (view == null || bar == null || view.getBackground() != bar.getGlass()
                    || !belongsTo(view, container)) return null;
        } else {
            if (hidden <= 0f) return null;
            LiquidGlassBar bar = currentBar.get();
            if (bar != null) bar.refresh();
            // Only if the app itself removed the hidden bar: the official patch then moves it down first, to slide it.
            container.setTranslationY(0f);
        }
        ObjectAnimator animator = ObjectAnimator.ofFloat(container, HIDDEN, hide ? 1f : 0f);
        animator.setDuration(HIDE_MILLISECONDS);
        animator.setInterpolator(HIDE_INTERPOLATOR);
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override public void onAnimationEnd(Animator animation) {
                if (cancelled) return;
                if (hide) {
                    // V12.25.1: the bar keeps its place in the layout while it is shrunk away, so the page is not laid
                    // out again in the middle of a scroll. The page is already behind the glass bar.
                    container.setVisibility(View.INVISIBLE);
                } else {
                    // Shrinking does not move the bar over the page, so its blur is drawn again only at the end.
                    drawBlurAgain.run();
                    shown.run();
                }
            }
        });
        return animator;
    }

    private static void showHidden(View container, float value) {
        if (Build.VERSION.SDK_INT < 29) return;
        final boolean growing = value > 0f && value < hidden;
        hidden = value;
        hiddenContainer = new WeakReference<>(container);
        // Shrinks a little before it fades, so the shrinking is seen.
        container.setTransitionAlpha(value <= 0.2f ? 1f : Math.max(0f, 1f - (value - 0.2f) / 0.8f));
        View view = currentView.get();
        if (view == null) return;
        final float scale = 1f - (1f - HIDDEN_SCALE) * value;
        final float pivotX = view.getWidth() / 2f;
        final float pivotY = view.getHeight() - view.getPaddingBottom();
        if (value == 0f) {
            view.setAnimationMatrix(null);
        } else {
            hideMatrix.setScale(scale, scale, pivotX, pivotY);
            view.setAnimationMatrix(hideMatrix);
        }
        LiquidGlassBar bar = currentBar.get();
        if (bar == null) return;
        bar.setVisualScale(scale, pivotX, pivotY);
        // V12.25.3: the page and the miniplayer move while the bar grows back, so the backdrop of the
        // first frame would stay dark where the miniplayer was. A few redraws, not one per frame.
        final long now = SystemClock.uptimeMillis();
        if (value == 0f || (growing && now - growDrawn >= 80L)) {
            growDrawn = now;
            bar.refresh();
        }
    }

    /** Full size at once. */
    static void resetHidden() {
        if (hidden == 0f) return;
        View container = hiddenContainer.get();
        if (container != null) showHidden(container, 0f);
        hidden = 0f;
    }

    /** V12.25.3: how far a list scrolls one way before the bar is hidden or shown. A moving finger hid and showed it. */
    static int scrollDistance(View list, int touchSlop) {
        if (!isActive() || !Settings.LIQUID_GLASS_MINIMIZE.get()) return touchSlop;
        return Math.max(touchSlop, Math.round(32f * list.getResources().getDisplayMetrics().density));
    }

    // V12.25.3: the page behind the bar is hidden, moved and shown again while the player opens, is
    // minimized or closed, and nothing draws the bar again afterwards. Three redraws after the last change.
    private static final long[] SETTLE_DELAYS = {120L, 250L, 400L};
    private static final Handler settleHandler = new Handler(Looper.getMainLooper());
    private static final Runnable SETTLE = LiquidGlassNavigationBar::settle;
    private static boolean playerWatched;
    private static PlayerType playerType = PlayerType.NONE;
    private static int settleStep;

    private static void settle() {
        View view = currentView.get();
        LiquidGlassBar bar = currentBar.get();
        if (view != null && bar != null && view.isShown() && hidden == 0f) bar.refresh();
        if (++settleStep < SETTLE_DELAYS.length) settleHandler.postDelayed(SETTLE, SETTLE_DELAYS[settleStep]);
    }

    private static void watchPlayer() {
        if (playerWatched) return;
        playerWatched = true;
        PlayerType.getOnChange().addObserver(type -> settleHandler.post(() -> {
            final PlayerType old = playerType;
            playerType = type;
            // The videos that play in the feed do not move the page.
            if (type == PlayerType.INLINE_MINIMAL || old == PlayerType.INLINE_MINIMAL) return;
            settleHandler.removeCallbacks(SETTLE);
            settleStep = 0;
            settleHandler.postDelayed(SETTLE, SETTLE_DELAYS[0]);
        }));
    }

    // Touches: the pill follows a press on a tab, and can be dragged to another tab.
    private static final int[] barLocation = new int[2], tabLocation = new int[2];
    private static WeakReference<View> gestureBar = new WeakReference<>(null);
    private static WeakReference<View> hoverTab = new WeakReference<>(null);
    private static float startX, startY, grabOffset;
    private static long startTime;
    private static boolean candidate, holding, dragging, synthetic;
    private static int gestureGeneration;

    private static void clearGesture(View bar) {
        if (gestureBar.get() != bar) return;
        candidate = false;
        dragging = false;
        holding = false;
        hoverTab.clear();
        gestureBar.clear();
        gestureGeneration++;
    }

    private static boolean belongsTo(View child, View ancestor) {
        ViewParent parent = child.getParent();
        while (parent instanceof View v) {
            if (v == ancestor) return true;
            parent = v.getParent();
        }
        return false;
    }

    private static View tabAt(View bar, float rawX, float rawY) {
        for (NavigationButton button : DESTINATIONS) {
            View tab = YouTubeGlassNavigationBar.getTabView(button);
            if (tab == null || !tab.isShown() || !tab.isEnabled() || !belongsTo(tab, bar)) continue;
            tab.getLocationOnScreen(tabLocation);
            if (rawX >= tabLocation[0] && rawX < tabLocation[0] + tab.getWidth()
                    && rawY >= tabLocation[1] && rawY < tabLocation[1] + tab.getHeight()) return tab;
        }
        return null;
    }

    private static MotionEvent cancelled(MotionEvent event) {
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        return cancel;
    }

    /**
     * @param longPressed If the touched tab was already long pressed, which opens something else.
     * @return The touch for the app: the same one, or a cancel while the pill is dragged.
     */
    static MotionEvent onTouch(MotionEvent event, boolean longPressed) {
        if (synthetic || !isActive() || !Settings.LIQUID_GLASS_TOUCH.get()) return event;
        LiquidGlassBar glass = currentBar.get();
        View bar = currentView.get();
        if (glass == null || bar == null || bar.getBackground() != glass.getGlass() || !bar.isShown()) return event;
        bar.getLocationOnScreen(barLocation);
        final float x = event.getRawX(), y = event.getRawY();
        final float barX = x - barLocation[0];
        final int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            gestureGeneration++;
            gestureBar = new WeakReference<>(bar);
            View tab = tabAt(bar, x, y), selected = glass.getSelectedTab();
            candidate = tab != null && tab == selected;
            dragging = false;
            hoverTab.clear();
            startX = x;
            startY = y;
            startTime = event.getEventTime();
            if (candidate) {
                tab.getLocationOnScreen(tabLocation);
                grabOffset = tabLocation[0] + tab.getWidth() / 2f - x;
            }
            // V12.24: only the pressed tab reacts. Create, Search and Settings keep their own feedback.
            holding = tab != null && !candidate && selected != null;
            if (holding) {
                tab.getLocationOnScreen(tabLocation);
                glass.hold(tabLocation[0] + tab.getWidth() / 2f - barLocation[0]);
            } else {
                glass.hold(Float.NaN);
            }
            if (tab != null) glass.onTouch(action, barX);
            return event;
        }
        if (gestureBar.get() != bar) return event;
        if (action == MotionEvent.ACTION_MOVE) {
            final float dx = Math.abs(x - startX), dy = Math.abs(y - startY);
            final int slop = ViewConfiguration.get(bar.getContext()).getScaledTouchSlop();
            if (holding && (dx > slop || dy > slop)) {
                // No longer a tap: the pill goes back to the selected tab.
                holding = false;
                glass.onTouch(MotionEvent.ACTION_CANCEL, barX);
            }
            if (!dragging && candidate) {
                if (longPressed || event.getEventTime() - startTime >= ViewConfiguration.getLongPressTimeout()
                        || dy > slop && dy > dx) candidate = false;
                else if (dx > slop && dx > dy * 1.2f) dragging = true;
            }
            if (!dragging) return event;
            glass.onTouch(action, barX + grabOffset);
            View hover = tabAt(bar, x, y);
            if (hover != hoverTab.get()) {
                hoverTab = new WeakReference<>(hover);
                if (hover != null && Settings.LIQUID_GLASS_HAPTIC.get()) {
                    hover.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                }
            }
            return cancelled(event);
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN) {
            final boolean dragged = dragging;
            View destination = dragged && action == MotionEvent.ACTION_UP && !longPressed ? tabAt(bar, x, y) : null;
            // A long press opens something else and does not select the tab.
            if (longPressed) glass.hold(Float.NaN);
            glass.onTouch(action, barX);
            clearGesture(bar);
            if (!dragged) return event;
            if (destination != null && destination != glass.getSelectedTab()) select(bar, destination);
            return cancelled(event);
        }
        return event;
    }

    /**
     * Runs a native tap after the original drag is cancelled. The synthetic pair must go through the bar itself,
     * which owns its tab dispatch.
     */
    private static void select(View bar, View destination) {
        final int generation = gestureGeneration;
        bar.post(() -> {
            if (generation != gestureGeneration || currentView.get() != bar || !bar.isAttachedToWindow()
                    || !destination.isShown() || !destination.isEnabled() || !belongsTo(destination, bar)) return;
            bar.getLocationOnScreen(barLocation);
            destination.getLocationOnScreen(tabLocation);
            final float x = tabLocation[0] + destination.getWidth() / 2f;
            final float y = tabLocation[1] + destination.getHeight() / 2f;
            final long now = SystemClock.uptimeMillis();
            MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
            MotionEvent up = MotionEvent.obtain(now, now, MotionEvent.ACTION_UP, x, y, 0);
            // Dispatch expects bar-local coordinates; preserve screen-space raw
            // coordinates for Morphe's own tab hit testing.
            down.offsetLocation(-barLocation[0], -barLocation[1]);
            up.offsetLocation(-barLocation[0], -barLocation[1]);
            down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
            synthetic = true;
            try {
                bar.dispatchTouchEvent(down);
                bar.dispatchTouchEvent(up);
            } catch (RuntimeException ex) {
                Logger.printException(() -> "Liquid Glass drag selection failure", ex);
            } finally {
                synthetic = false;
                down.recycle();
                up.recycle();
            }
        });
    }
}
