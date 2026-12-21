/*
 * Portions of this file are adapted from Kyant0/AndroidLiquidGlass
 * (https://github.com/Kyant0/AndroidLiquidGlass), Copyright 2025 Kyant, licensed under the
 * Apache License, Version 2.0 (see LICENSES/AndroidLiquidGlass-Apache-2.0.txt): the lens shader
 * (Lens.kt) and the drop's movement (LiquidBottomTabs.kt). Changed for this project: ported from
 * Kotlin and Compose to Java, Android Views and AGSL, and adjusted as noted in the comments below.
 */
package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;

import app.southstar21.extension.shared.liquidglass.GlassTouchRouter;
import app.southstar21.extension.shared.liquidglass.Spring;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.Dims;

/**
 * The iOS 26 selection "droplet", drawn in a view stacked above the tab bar.
 * <p>
 * At rest it's a soft capsule behind the selected tab. When pressed it swells within the pill
 * as clear glass; dragging glides it across the tabs (stretching with speed)
 * and releasing snaps it to the nearest tab and opens it. Plain taps, double taps and
 * long presses go to the real tab bar untouched.
 */
@SuppressLint({"NewApi", "ViewConstructor"})
final class LiquidGlassLens extends View implements GlassTouchRouter.Lens {

    final ViewGroup bar;
    /** The tabs the selection moves between: the views in YouTube Music's TabLayout. */
    final Tabs tabs;
    final LiquidGlassDrawable glass;
    private final NavbarStyle.Source styleSource;
    final float density;
    /**
     * How much taller this view is than the bar, half above it and half below, so a swollen
     * drop poking out of the bar is drawn in full whatever the parent clips.
     */
    final int extraTop;
    private final int touchSlop;

    final Spring x = new Spring(420f, 0.68f, 0.3f);
    private final Spring width = new Spring(520f, 0.75f, 0.002f);
    final Spring press = new Spring(560f, 0.62f, 0.002f);
    /** 0 = full bar, 1 = shrunk while scrolling. */
    final Spring minimize = new Spring(260f, 0.86f, 0.002f);
    /** iOS style: 1 while a finger is on the bar, for its zoom and liquid glass. */
    final Spring hold = new Spring(300f, 0.6f, 0.002f);
    /** iOS style: how far the bar follows a drag past its ends, in px; springs back with a wobble. */
    final Spring rubber = new Spring(380f, 0.55f, 0.3f);
    float appliedSwell = 1f, appliedLean = 0f;
    private long lastFrame;

    // region Southstar21 style state (after Kyant0/AndroidLiquidGlass's LiquidBottomTabs, Apache-2.0)

    /** How long a released press waits for YouTube Music to select something before going back. */
    // YouTube Music can take a few hundred ms to switch tabs (it builds the new screen first). With
    // a shorter wait the selection gave up, went back, then forward again once the switch came.
    private static final long RETURN_GRACE_NS = 700_000_000L;

    /** Whether the southstar21 style is on, read once per frame in {@link #sync()}. */
    boolean southstar21;
    /** The drop's own jelly swell, underdamped so it wobbles a little. */
    final Spring dropScaleX = new Spring(250f, 0.6f, 0.001f);
    final Spring dropScaleY = new Spring(250f, 0.7f, 0.001f);
    /** Drag velocity (bar widths per second / 10), smoothed: squashes and stretches the drop. */
    final Spring squash = new Spring(300f, 0.5f, 0.0005f);
    /** How far the finger dragged, in px: the bar leans up to 4dp that way. */
    final Spring lean = new Spring(300f, 1f, 0.5f);
    /** The glow lighting the bar from under a press on the selection. */
    final Spring glow = new Spring(300f, 0.5f, 0.002f);
    /** Deflate once the drop has (nearly) arrived where it's going. */
    boolean settleOnArrival;
    /** A tab chosen by dragging, opened once the drop has nearly arrived on it. */
    View pendingClick;
    /** When a released press goes back to the selected tab if nothing was selected; 0 = never. */
    long returnAt;
    /** Drop position minus finger position at the start of a press: drags move it relatively. */
    private float dragAnchor;
    private float dragLastX;
    /** The tab under the drop's center, for a tick each time it crosses onto another one. */
    View overTab;

    // endregion

    /** Set when this view accepted a touch-down, read by {@link TouchRouter}. */
    boolean claimedDown;

    @Override
    public boolean claimedDown() {
        return claimedDown;
    }

    @Override
    public void clearClaimedDown() {
        claimedDown = false;
    }
    boolean tracking;
    boolean dragging;
    View lastSelected;
    /**
     * How much of each tab's icon is painted, as YouTube Music shows it on the tab shown (its
     * filled icon, index 0) and on the others (index 1); NaN until seen.
     */
    final java.util.Map<View, float[]> inks = new java.util.WeakHashMap<>();
    private View dragTarget;
    /** The tab a press landed on, to tell a tap on another tab from one on the selected tab. */
    private View pressedTab;

    final RectF pill = new RectF();
    final RectF lens = new RectF();
    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);

    RuntimeShader shader;
    final LensPainter painter;
    final LensLayout layout;

    LiquidGlassLens(Context context, ViewGroup bar, Tabs tabs, LiquidGlassDrawable glass, float density,
                    NavbarStyle.Source styleSource) {
        super(context);
        this.styleSource = styleSource;
        this.bar = bar;
        this.tabs = tabs;
        this.glass = glass;
        this.density = density;
        this.extraTop = Dims.dp(density, 32);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        painter = new LensPainter(this);
        layout = new LensLayout(this);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1f, 0.8f * density));
    }

    // region Touch

    /**
     * The lens is never the touch target: it only notes that a down landed on the pill with
     * nothing covering it, then lets the event fall through to YouTube Music's real tab buttons.
     * {@link TouchRouter} drives the rest through the methods below.
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            layout.updatePill();
            claimedDown = pill.contains(event.getX(), event.getY());
        }
        return false;
    }

    /** Finger down on the pill: pop the lens towards it. */
    @Override
    public void beginPress(float localX) {
        tracking = true;
        dragging = false;
        dragTarget = null;
        pressedTab = tabAt(localX);
        returnAt = 0;
        press.target = 1f;
        if (southstar21) {
            // The drop glides onto the pressed tab and swells there; a drag then moves it by
            // as much as the finger moves, not to where the finger is.
            View tab = tabAt(localX);
            x.target = tab != null ? centerOf(tab) : clampX(localX);
            dragAnchor = x.target - localX;
            dragLastX = localX;
            settleOnArrival = false;
            pendingClick = null;
            returnAt = 0;
            layout.setDropScale(style().dropScale);
            // The glass lights up when the selection itself is pressed.
            glow.target = tab != null && tab == lastSelected ? 1f : 0f;
        } else {
            x.target = clampX(localX);
        }
        startAnimating();
    }

    /** Whether a move to {@code localX} should turn the gesture into a lens drag. */
    @Override
    public boolean shouldStartDrag(float downLocalX, float localX) {
        return Math.abs(localX - downLocalX) > touchSlop;
    }

    @Override
    public void dragTo(float localX) {
        dragging = true;
        if (southstar21) {
            x.target = clampX(dragAnchor + localX);
            lean.snap(lean.value + localX - dragLastX);
            dragLastX = localX;
            // Crossing ticks come from step(), for every move of the drop.
            startAnimating();
            return;
        }
        dragX = localX;
        followFinger();
        View target = tabAt(localX);
        // A light tick each time the droplet crosses into another tab.
        if (dragTarget != null && target != dragTarget && style().haptics) {
            performHapticFeedback(Build.VERSION.SDK_INT >= 34
                    ? HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                    : HapticFeedbackConstants.CLOCK_TICK);
        }
        dragTarget = target;
        startAnimating();
    }

    /** Finger lifted after a drag: snap onto the nearest tab and open it. */
    @Override
    public void endDrag(float localX) {
        if (southstar21) {
            // Snap to the tab nearest the drop and open it once the drop has nearly arrived, so
            // YouTube Music's page switch doesn't stutter the drop on its way. The last crossing
            // tick is the landing; no extra confirm.
            View target = tabAt(x.target);
            release();
            if (target != null) {
                x.target = centerOf(target);
                pendingClick = target;
                returnAt = 0;
            }
            return;
        }
        View target = dragTarget != null ? dragTarget : tabAt(localX);
        release();
        if (target != null) {
            x.target = centerOf(target);
            // YouTube Music is about to select it: wait for that rather than heading back.
            returnAt = target == lastSelected ? 0 : System.nanoTime() + RETURN_GRACE_NS;
            if (style().haptics) {
                performHapticFeedback(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        ? HapticFeedbackConstants.CONFIRM
                        : HapticFeedbackConstants.VIRTUAL_KEY);
            }
            target.performClick();
        }
    }

    /** Tap finished or gesture cancelled: YouTube Music handles the tap, the lens settles back. */
    @Override
    public void release() {
        tracking = false;
        dragging = false;
        if (southstar21) {
            // Stays swollen until it arrives, then deflates (see step()). If the press didn't
            // select anything, it goes back after a short grace, which a tap's selection beats.
            settleOnArrival = true;
            glow.target = 0f;
            lean.target = 0f;
            if (lastSelected != null && Math.abs(x.target - centerOf(lastSelected)) > 0.5f) {
                returnAt = System.nanoTime() + RETURN_GRACE_NS;
            }
            startAnimating();
            return;
        }
        press.target = 0f;
        // The bar springs back from a rubber band pull, with a little wobble.
        rubber.target = 0f;
        // A tap on another tab: YouTube Music is about to select it, so stay put and let sync()
        // glide there when it does; go back only if nothing was selected after a while (a long
        // press, a cancel). Otherwise glide back from under the finger to the selected tab.
        if (lastSelected != null) {
            if (pressedTab != null && pressedTab != lastSelected) {
                returnAt = System.nanoTime() + RETURN_GRACE_NS;
            } else {
                x.target = centerOf(lastSelected);
            }
        }
        startAnimating();
    }

    /**
     * Content was scrolled by a finger moving {@code dy} px (negative = content scrolls down).
     * Like iOS Instagram, scrolling down would shrink the bar and scrolling back up restore
     * it. (Off here: see NavbarStyle.shrinkOnScroll.)
     */
    @Override
    public void onContentScroll(float dy) {
        float target = dy < 0 && style().shrinkOnScroll ? 1f : 0f;
        if (minimize.target == target) return;
        minimize.target = target;
        startAnimating();
    }

    void expand() {
        if (minimize.target == 0f) return;
        minimize.target = 0f;
        startAnimating();
    }

    private View tabAt(float lensX) {
        float bx = lensX + getLeft() - bar.getLeft();
        View best = null;
        float bestDist = Float.MAX_VALUE;
        for (View child : tabs.views()) {
            if (child.getVisibility() != VISIBLE) continue;
            float dist = Math.abs(barCenterOf(child) - bx);
            if (dist < bestDist) {
                bestDist = dist;
                best = child;
            }
        }
        return best;
    }

    float centerOf(View tab) {
        return barCenterOf(tab) + bar.getLeft() - getLeft();
    }

    /** Horizontal center of a tab in the bar's coordinates, including its shrink transform. */
    static float barCenterOf(View tab) {
        return tab.getLeft() + tab.getPivotX() + (tab.getWidth() / 2f - tab.getPivotX()) * tab.getScaleX()
                + tab.getTranslationX();
    }

    /** iOS style: where the finger is during a drag, in this view's x. */
    private float dragX;

    /**
     * iOS style, during a drag: puts the capsule under the finger, kept inside the bar, and pulls
     * the bar after a finger past its ends, like iOS's rubber band. Runs on every move and every
     * frame: the bar keeps sliding between moves, and the capsule must slide with it rather
     * than stay where the bar was (it looked pulled the other way).
     */
    private void followFinger() {
        float clamped = clampX(dragX);
        // The clamp already includes the bar's current offset; add it back to get how far
        // past the bar's resting end the finger is.
        rubber.target = rubberBand(dragX - clamped + appliedLean);
        // Glides there on its spring, even on a fast swipe; applyMinimize() carries it along
        // as the bar itself moves.
        x.target = clamped;
    }

    /**
     * iOS's rubber band: how far the bar moves for a finger {@code overshoot} px past its end.
     * About 14dp at 50dp past, never more than 28dp.
     */
    private float rubberBand(float overshoot) {
        float limit = 28f * density;
        float o = Math.abs(overshoot);
        if (o < 0.5f) return 0f;
        return Math.signum(overshoot) * limit * (1f - 1f / (o * 0.55f / limit + 1f));
    }

    private float clampX(float value) {
        float half = layout.currentRestWidth() * 0.5f;
        return Math.max(pill.left + half, Math.min(pill.right - half, value));
    }

    // endregion

    // region Animation

    boolean isAnimating() {
        return returnAt != 0 || !x.isAtRest() || !press.isAtRest() || !width.isAtRest() || !minimize.isAtRest() || !hold.isAtRest()
                || !rubber.isAtRest()
                || southstar21 && (!dropScaleX.isAtRest() || !dropScaleY.isAtRest() || !squash.isAtRest()
                || !lean.isAtRest() || !glow.isAtRest() || settleOnArrival || pendingClick != null || returnAt != 0);
    }

    void startAnimating() {
        lastFrame = 0;
        postInvalidateOnAnimation();
    }

    private void step() {
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 1f / 120f : Math.min((now - lastFrame) / 1e9f, 1f / 30f);
        lastFrame = now;
        x.step(dt);
        press.step(dt);
        minimize.step(dt);
        // iOS: the bar's zoom and liquid glass follow the finger, softly and a little springy.
        hold.target = tracking && !southstar21 ? 1f : 0f;
        hold.step(dt);
        rubber.step(dt);
        if (dragging && !southstar21) followFinger();
        if (!southstar21 && returnAt != 0 && now >= returnAt) {
            // Nothing got selected: back to the selected tab.
            returnAt = 0;
            if (!tracking && lastSelected != null) x.target = centerOf(lastSelected);
        }
        if (southstar21) stepSouthstar21(dt, now);
        // Stretch along the direction of travel, like a droplet being dragged.
        width.target = 1f + Math.min(Math.abs(x.velocity) / (pill.width() * 2.2f), 0.45f);
        width.step(dt);
        if (isAnimating() || tracking) postInvalidateOnAnimation();
    }

    private void stepSouthstar21(float dt, long now) {
        float range = layout.tabRange();
        // Only a drag stretches the drop; glides and taps move it without.
        squash.target = dragging ? x.velocity / range / 10f : 0f;
        squash.step(dt);
        dropScaleX.step(dt);
        dropScaleY.step(dt);
        lean.step(dt);
        glow.step(dt);

        float distance = Math.abs(x.value - x.target);
        if (pendingClick != null) {
            int tabs = Math.max(2, layout.visibleTabCount());
            if (distance < 0.2f * range / (tabs - 1)) {
                View target = pendingClick;
                pendingClick = null;
                // Keep waiting until YouTube Music selects it, or the selected tab (still the old one
                // for a few hundred ms) pulls the drop back before the switch brings it forward.
                if (target != lastSelected) returnAt = now + RETURN_GRACE_NS;
                post(target::performClick);
            }
        }
        if (returnAt != 0 && now >= returnAt) {
            returnAt = 0;
            if (!tracking && lastSelected != null) {
                // Nothing got selected: swell, glide back and deflate there.
                x.target = centerOf(lastSelected);
                press.target = 1f;
                layout.setDropScale(style().dropScale);
                settleOnArrival = true;
                distance = Math.abs(x.value - x.target);
            }
        }
        // Deflates on arrival, also while waiting for YouTube Music to select the tab (a return
        // trip swells it again).
        if (settleOnArrival && !tracking && distance < layout.settleDistance()) {
            settleOnArrival = false;
            press.target = 0f;
            layout.setDropScale(1f);
            squash.target = 0f;
        }

        // A tick each time the drop's center crosses onto another tab, dragged or gliding.
        View over = tabAt(x.value);
        if (overTab != null && over != null && over != overTab && style().haptics) {
            performHapticFeedback(Build.VERSION.SDK_INT >= 34
                    ? HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
                    : HapticFeedbackConstants.CLOCK_TICK);
        }
        overTab = over;
    }

    // endregion

    @Override
    protected void onDraw(Canvas canvas) {
        if (bar.getVisibility() != VISIBLE || lastSelected == null && !tracking) return;
        layout.updatePill();
        if (pill.isEmpty()) return;
        step();
        if (southstar21) {
            painter.drawDrop(canvas);
            return;
        }

        float p = Math.max(0f, press.value);
        // iOS Instagram's indicator stays capsule sized: it only swells a touch while moving.
        float scale = glass.currentScale();
        // iOS Instagram's capsule sits ~4.5dp inside the bar.
        float inset = style().selectionInsetDp * density * scale;
        float maxW = pill.width() - 2 * inset;
        float maxH = pill.height() - 2 * inset;
        float restW = layout.currentRestWidth();
        float restH = pill.height() - 2 * inset;
        float pressedW = restW * 1.05f;

        // Stock iOS keeps the capsule's size and shape while it moves (it only scales with the
        // bar, which zooms in a little while pressed). With "Glass while dragging" it swells a
        // touch and stretches with speed, like a droplet.
        boolean droplet = style().glassWhileDragging;
        float stretch = droplet ? width.value : 1f;
        float grow = droplet ? Math.min(p, 1f) : 0f;
        float w = Math.min(ColorMath.lerp(restW, pressedW, grow) * stretch, maxW);
        float h = Math.min(ColorMath.lerp(restH, maxH, grow) / (float) Math.sqrt(stretch), maxH);
        float cx = Math.max(pill.left + inset + w / 2f, Math.min(pill.right - inset - w / 2f, x.value));
        float cy = pill.centerY();
        lens.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f);
        float r = h / 2f * style().roundness;

        boolean dark = glass.isDark();

        // Grey resting capsule (16% black, 21% white on dark), fading into clear glass while moving.
        // Stock iOS keeps the plain grey capsule while it's pressed and dragged. Only with
        // "Glass while dragging" on does it fade into clear glass with a rim and fringes.
        boolean glassy = style().glassWhileDragging;
        float restAlpha = glassy ? 1f - Math.min(1f, p * 1.6f) : 1f;
        if (restAlpha > 0f) {
            if (style().glassyPill) {
                painter.glassyCapsule.draw(canvas, lens, r, dark, restAlpha, density);
            } else {
                // iOS Instagram: white 21% on dark, black 16% on light.
                int a = shadeAlpha(dark, restAlpha);
                fill.setColor(dark ? Color.argb(a, 0xFF, 0xFF, 0xFF) : Color.argb(a, 0, 0, 0));
                canvas.drawRoundRect(lens, r, r, fill);
            }
        }

        if (!glassy) return;
        if (p > 0.02f && canvas.isHardwareAccelerated() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !style().lightweight()) {
            painter.drawLens(canvas, r, p, dark);
        } else if (p > 0.02f) {
            fill.setColor(dark ? Color.argb(Math.round(0x40 * p), 0xFF, 0xFF, 0xFF)
                    : Color.argb(Math.round(0xB0 * p), 0xFF, 0xFF, 0xFF));
            canvas.drawRoundRect(lens, r, r, fill);
        }

        if (p > 0.02f) {
            painter.updateLensRim(p);
            canvas.drawRoundRect(lens, r, r, rim);
        }
    }
    /**
     * The resting capsule's alpha: iOS Instagram's white 21% on dark or black 16% on light,
     * scaled by the Selection shade setting and by {@code fade}.
     */
    int shadeAlpha(boolean dark, float fade) {
        float a = (dark ? 0x36 : 0x29) * style().selectionShade * fade;
        return Math.max(0, Math.min(255, Math.round(a)));
    }
    /** The customizable values for this bar right now. */
    NavbarStyle style() {
        return styleSource.get();
    }
}
