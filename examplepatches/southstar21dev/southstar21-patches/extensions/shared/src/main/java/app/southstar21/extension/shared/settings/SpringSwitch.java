package app.southstar21.extension.shared.settings;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Switch;

/**
 * The menu's switch, drawn by hand, in the menu's control style ({@link Fluid#glassControls()}).
 * <ul>
 *   <li>Solid: off, an outlined pill with a small grey thumb at the start; on, the pill fills with
 *   the accent and the thumb, grown to white, sits at the end.</li>
 *   <li>Glass, as on iOS 26: a 64 by 28 dp pill, grey off and in the accent on, with a white
 *   capsule thumb that swells into a clear lens of glass while it's held and as it glides, bending
 *   the track under it ({@link GlassKnob}), and springs back to white once it's let go.</li>
 *   <li>Material 3 Expressive: an outlined track whose small thumb springs over, growing and
 *   gaining a check mark as it turns on ({@link MaterialControls}).</li>
 * </ul>
 * In all of them, the thumb can be dragged from side to side: let go, it settles on the nearer side and
 * the switch flips if that's the other one. A tap flips it too. Ticks when the user flips it.
 */
public final class SpringSwitch extends View {
    public interface Listener {
        void onChanged(boolean checked);
    }


    private final float density;
    private final int onColor, offColor;
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final boolean dark;
    /** The glass style's thumb, and what's under it. */
    private final GlassKnob knob;
    private final GlassKnob.Track under = new GlassKnob.Track();
    private final MaterialControls material;
    /** What it sits on (a card, or the On bar), which the lens shows around the track. */
    private int card;
    /** 0 at rest, 1 held (a little past 1 as it springs): glass clears to a lens, Material's thumb grows. */
    private float lens;
    private boolean held;
    private ValueAnimator lensAnimator;

    private boolean checked;
    /** 0 off, 1 on. */
    private float position;
    private ValueAnimator positionAnimator;
    private Listener listener;
    /** Told whenever it's flipped, by the user or in code: what shows the switch's state elsewhere. */
    private final java.util.List<Listener> watchers = new java.util.ArrayList<>();

    public SpringSwitch(Context context, boolean dark, int onColor) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        this.onColor = onColor;
        this.offColor = dark ? 0xFF85858C : 0xFFA9A9B0;
        this.dark = dark;
        this.knob = new GlassKnob(density);
        this.material = new MaterialControls(density);
        this.card = new Fluid.Palette(dark).card;
        if (GlassKnob.needsSoftwareLayer()) setLayerType(LAYER_TYPE_SOFTWARE, null);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(2 * density);
        setClickable(true);
        setFocusable(true);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /** The color it sits on, when that isn't the card: the glass lens shows it around the track. */
    public void setBackdrop(int color) {
        card = color;
        invalidate();
    }

    /** Also tells {@code watcher} each time it's flipped, in code too (an undo, a reset). */
    public void watch(Listener watcher) {
        watchers.add(watcher);
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked, boolean animate) {
        if (positionAnimator != null) positionAnimator.cancel();
        boolean flipped = this.checked != checked;
        this.checked = checked;
        if (flipped) for (Listener w : watchers) w.onChanged(checked);
        float target = checked ? 1f : 0f;
        if (!animate || !isAttachedToWindow()) {
            position = target;
            invalidate();
            return;
        }
        positionAnimator = ValueAnimator.ofFloat(position, target);
        boolean springs = Fluid.controls(dark) == Fluid.MATERIAL;
        positionAnimator.setDuration(springs ? MaterialControls.SPRING_MS : 220);
        positionAnimator.setInterpolator(springs ? MaterialControls.SPRING : Motion.EASE);
        positionAnimator.addUpdateListener(a -> {
            position = (float) a.getAnimatedValue();
            invalidate();
        });
        // Glass: the thumb stays a lens while it glides, and turns white again once it's in place.
        positionAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (!held) setLens(false);
            }
        });
        if (Fluid.controls(dark) == Fluid.GLASS) setLens(true);
        positionAnimator.start();
    }

    /** Flips it as if tapped: animates, ticks and tells the listener. */
    public void toggle() {
        setChecked(!checked, true);
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED);
        if (listener != null) listener.onChanged(checked);
    }

    @Override
    public boolean performClick() {
        super.performClick();
        toggle();
        return true;
    }

    private float downX, downPosition;
    private boolean dragging;
    /** While dragged: which side of the middle the thumb is on, to tick as it crosses, like iOS. */
    private boolean dragSide;

    /** How far the thumb travels from off to on, in pixels. */
    private float travel() {
        int style = Fluid.controls(dark);
        if (style == Fluid.MATERIAL) return MaterialControls.SWITCH_TRAVEL * density;
        if (style == Fluid.GLASS) return (GLASS_W - (GLASS_H - GlassKnob.THUMB_H) - GlassKnob.THUMB_W) * density;
        return getWidth() - 2 * (3 + 10) * density;
    }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        if (!isEnabled()) return false;
        switch (event.getActionMasked()) {
            case android.view.MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downPosition = position;
                dragging = false;
                setPressed(true);
                hold(true);
                return true;
            case android.view.MotionEvent.ACTION_MOVE: {
                float dx = event.getX() - downX;
                if (!dragging && Math.abs(dx) > android.view.ViewConfiguration.get(getContext()).getScaledTouchSlop()) {
                    dragging = true;
                    dragSide = position >= 0.5f;
                    if (positionAnimator != null) positionAnimator.cancel();
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (dragging) {
                    if (Dims.isRtl(this)) dx = -dx;
                    position = Math.max(0f, Math.min(1f, downPosition + dx / Math.max(1f, travel())));
                    boolean side = position >= 0.5f;
                    if (side != dragSide) {
                        // Crossing the middle: the switch will land on the other side if let go now.
                        dragSide = side;
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    }
                    invalidate();
                }
                return true;
            }
            case android.view.MotionEvent.ACTION_UP:
                setPressed(false);
                if (dragging) {
                    dragging = false;
                    settle(position >= 0.5f);
                } else {
                    performClick();
                }
                hold(false);
                return true;
            case android.view.MotionEvent.ACTION_CANCEL:
                setPressed(false);
                if (dragging) {
                    dragging = false;
                    setChecked(checked, true);
                }
                hold(false);
                return true;
            default:
                return true;
        }
    }

    /**
     * Lets a dragged thumb settle on {@code on}'s side, flipping the switch if that's the other one.
     * The tick already came as it crossed the middle.
     */
    private void settle(boolean on) {
        boolean flipped = on != checked;
        setChecked(on, true);
        if (!flipped) return;
        sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED);
        if (listener != null) listener.onChanged(checked);
    }

    /**
     * As if the switch itself were held, e.g. while its row is pressed: in the glass style the
     * thumb clears to a lens, and Material's grows. The solid style doesn't change while held.
     */
    public void hold(boolean held) {
        this.held = held;
        boolean gliding = positionAnimator != null && positionAnimator.isRunning();
        // Material's thumb only grows under the finger, not while it springs over.
        setLens(held || gliding && Fluid.controls(dark) == Fluid.GLASS);
    }

    private void setLens(boolean on) {
        int style = Fluid.controls(dark);
        float target = on && style != Fluid.SOLID ? 1f : 0f;
        if (lensAnimator != null) lensAnimator.cancel();
        if (lens == target) return;
        lensAnimator = ValueAnimator.ofFloat(lens, target);
        lensAnimator.setDuration(style == Fluid.MATERIAL ? MaterialControls.SPRING_MS
                : on ? GlassKnob.SWELL_IN_MS : GlassKnob.SWELL_OUT_MS);
        lensAnimator.setInterpolator(style == Fluid.MATERIAL ? MaterialControls.SPRING : GlassKnob.SWELL);
        lensAnimator.addUpdateListener(a -> {
            lens = (float) a.getAnimatedValue();
            invalidate();
        });
        lensAnimator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // The glass one is iOS's 64 by 28, with room around it for the lens to swell into.
        measured = Fluid.controls(dark);
        if (measured == Fluid.MATERIAL) {
            setMeasuredDimension(Dims.dp(density, MaterialControls.SWITCH_W), Dims.dp(density, MaterialControls.SWITCH_H));
        } else if (measured == Fluid.GLASS) {
            setMeasuredDimension(Dims.dp(density, GLASS_W + 2 * GLASS_PAD_X), Dims.dp(density, GLASS_H + 2 * GLASS_PAD_Y));
        } else {
            setMeasuredDimension(Dims.dp(density, 46), Dims.dp(density, 26));
        }
    }

    /** The style it was last measured for: drawn in another, it would not fit its room. */
    private int measured;

    @Override
    protected void onDraw(Canvas canvas) {
        MaterialControls.Colors colors = Fluid.materialColors(dark);
        int style = colors != null ? Fluid.MATERIAL : Fluid.glassControls() ? Fluid.GLASS : Fluid.SOLID;
        if (style != measured) {
            // The style changed since it was laid out (the bar's style picked on this page): lay it
            // out again at its new size rather than draw it, and its shadow, cut off.
            requestLayout();
            return;
        }
        if (colors != null) {
            material.drawSwitch(canvas, material.resolve(colors, onColor), getWidth(), getHeight(), position, lens,
                    Dims.isRtl(this));
            return;
        }
        if (style == Fluid.GLASS) {
            drawGlass(canvas);
            return;
        }
        float w = getWidth(), h = getHeight();
        float f = Math.max(0f, Math.min(1f, position));
        float stroke = 2 * density;
        // The filled track grows in as it turns on; the outline fades with it.
        if (f > 0f) {
            trackPaint.setColor(onColor);
            trackPaint.setAlpha(Math.round(255 * f));
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, h / 2, h / 2, trackPaint);
        }
        if (f < 1f) {
            rimPaint.setColor(ColorMath.mix(offColor, onColor, f));
            rimPaint.setAlpha(Math.round(255 * (1f - f)));
            rect.set(stroke / 2, stroke / 2, w - stroke / 2, h - stroke / 2);
            canvas.drawRoundRect(rect, (h - stroke) / 2, (h - stroke) / 2, rimPaint);
        }
        // Small and grey off, larger and white on.
        float offR = 5.5f * density, onR = 10 * density;
        float r = offR + (onR - offR) * f;
        float pad = 3 * density;
        float startX = pad + onR, endX = w - pad - onR;
        float x = startX + (endX - startX) * f;
        // On is at the end: the left when laid out right to left.
        if (Dims.isRtl(this)) x = w - x;
        thumbPaint.setColor(ColorMath.mix(offColor, Color.WHITE, f));
        canvas.drawCircle(x, h / 2f, r, thumbPaint);
    }


    /** The glass style's track, its thumb at rest and swelled into a lens, and the room around it, in dp. */
    private static final float GLASS_W = 64, GLASS_H = 28;
    private static final float THUMB_W = GlassKnob.THUMB_W, THUMB_H = GlassKnob.THUMB_H;
    private static final float LENS_W = GlassKnob.LENS_W, LENS_H = GlassKnob.LENS_H;
    /**
     * The room around the track for the swelled lens and its shadow, worked out from the knob's
     * own sizes: its center at rest sits {@code inset + THUMB_W / 2} in from the track's end.
     */
    private static final float GLASS_PAD_X = (float) Math.ceil(Math.max(0f,
            GlassKnob.reachX() - ((GLASS_H - GlassKnob.THUMB_H) / 2f + GlassKnob.THUMB_W / 2f)));
    private static final float GLASS_PAD_Y = (float) Math.ceil(Math.max(0f,
            Math.max(GlassKnob.reachDown(), GlassKnob.reachUp()) - GLASS_H / 2f));

    /** The glass style: see the class comment. */
    private void drawGlass(Canvas canvas) {
        float d = density;
        float tw = GLASS_W * d, th = GLASS_H * d;
        float left = (getWidth() - tw) / 2f, top = (getHeight() - th) / 2f;
        float f = Math.max(0f, Math.min(1f, position));
        int track = ColorMath.mix(GlassKnob.trackGrey(dark), onColor, f);
        trackPaint.setColor(track);
        trackPaint.setAlpha(255);
        rect.set(left, top, left + tw, top + th);
        canvas.drawRoundRect(rect, th / 2f, th / 2f, trackPaint);

        float inset = (th - THUMB_H * d) / 2f;
        float start = left + inset + THUMB_W * d / 2f, end = left + tw - inset - THUMB_W * d / 2f;
        float cx = start + (end - start) * f;
        // On is at the end: the left when laid out right to left.
        if (Dims.isRtl(this)) cx = getWidth() - cx;
        float cy = top + th / 2f;
        float halfW = (THUMB_W + (LENS_W - THUMB_W) * lens) * d / 2f;
        float halfH = (THUMB_H + (LENS_H - THUMB_H) * lens) * d / 2f;
        under.left = left;
        under.right = left + tw;
        under.centerY = cy;
        under.half = th / 2f;
        under.fillX = 1e6f;
        under.track = track;
        under.fill = track;
        under.bg = card;
        knob.draw(canvas, cx, cy, halfW, halfH, lens, under, dark);
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return Switch.class.getName();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setCheckable(true);
        info.setChecked(checked);
    }
}
