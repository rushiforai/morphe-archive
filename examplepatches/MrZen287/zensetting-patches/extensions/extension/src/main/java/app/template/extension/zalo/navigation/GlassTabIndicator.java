package app.template.extension.zalo.navigation;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;

/**
 * The liquid-glass "drop" under the selected tab: a second, clearer lens inside the pill.
 *
 * <p>It follows CustomMainTab's selection progress (the selected tab is wider, and its width tracks
 * the pager scroll), so it slides with a page swipe and glides over after a tab tap, with a stretch
 * while it travels. It can also be dragged along the pill with a finger; letting go over another
 * tab selects that tab. Geometry is read from the live tab views every frame, so nothing in Zalo's
 * tab bar is modified.
 *
 * <p>Any tab bar works that holds a LinearLayout of tab views where the selected tab is wider than
 * the rest (the extra width is the selection weight) and a tab's {@code performClick} selects it;
 * the customize dialog's preview uses a drawn stand-in bar.
 */
final class GlassTabIndicator implements ViewTreeObserver.OnPreDrawListener, View.OnTouchListener {
    /** Smoothing time constants: settling after a jump, and following a finger. */
    private static final float SETTLE_TAU_MS = 75f;
    private static final float DRAG_TAU_MS = 28f;
    private static final float LIFT_TAU_MS = 60f;

    private final LiquidGlassView pill;
    private final ViewGroup tabBar;
    private final Host host;
    private final LiquidGlassView drop;
    private final int touchSlop;
    private final float padX;
    private final float padY;
    private final float liftGrow;
    private final float bevel;
    private final float refract;
    private final float liftRefract;
    private final float restBlur;
    private final float dispersion;
    private final int tintRgb;
    private final int restAlpha;
    private final int liftAlpha;
    private final int flatTint;
    private final int hairline;

    private ViewTreeObserver observer;
    private boolean placed;
    private long lastFrame;
    private float left;
    private float width;
    private float lift;
    private float liftTarget;

    private boolean touching;
    private boolean dragging;
    private float downX;
    private float fingerX;
    private int downTab = -1;

    /** User options (see LiquidGlassNav.GlassConfig); all on by default. */
    private boolean dropEnabled = true;
    private boolean dragEnabled = true;
    private boolean pressLift = true;

    private GlassTabIndicator(LiquidGlassView pill, ViewGroup tabBar, View pager, int baseColor, boolean dark) {
        this.pill = pill;
        this.tabBar = tabBar;
        touchSlop = ViewConfiguration.get(pill.getContext()).getScaledTouchSlop();
        padX = LiquidGlassNav.dpf(pill, 6f);
        padY = LiquidGlassNav.dpf(pill, 5f);
        liftGrow = LiquidGlassNav.dpf(pill, 5f);
        // At rest the drop is a soft, slightly brighter capsule that keeps the label legible; held
        // or dragged it clears up and bends harder, the way iOS lifts its selection drop.
        bevel = LiquidGlassNav.dpf(pill, 10f);
        refract = LiquidGlassNav.dpf(pill, 3f);
        liftRefract = LiquidGlassNav.dpf(pill, 12f);
        restBlur = LiquidGlassNav.dpf(pill, 4f);
        dispersion = 0.12f;
        // Dark: a faint white glaze. Light: milky white with a hairline; a dark tint there turns the
        // drop into a muddy grey block over photos.
        tintRgb = 0xFFFFFF;
        restAlpha = dark ? 0x30 : 0xA0;
        liftAlpha = dark ? 0x1C : 0x60;
        flatTint = dark ? 0x40FFFFFF : 0xC0FFFFFF;
        hairline = dark ? 0x33FFFFFF : 0x1A000000;

        drop = new LiquidGlassView(pill.getContext());
        drop.setBackdropSource(pager);
        drop.setBackdropBaseColor(baseColor);
        drop.setDynamicBackground(true);
        drop.setPressEffect(false);
        drop.setAdaptiveLens(false);
        drop.setSaturation(170f);
        drop.setLensHairline(!dark);
        if (!dark) drop.setElevation(LiquidGlassNav.dpf(pill, 1.5f));
        applyLift(0f);
        drop.setClickable(false);
        drop.setFocusable(false);

        host = new Host(pill.getContext());
        host.setClickable(false);
        host.addView(drop, new FrameLayout.LayoutParams(0, 0));
    }

    /** Puts the drop behind the tab bar inside {@code pill}; returns null if the bar has no tabs row. */
    static GlassTabIndicator attach(LiquidGlassView pill, ViewGroup tabBar, View pager, int baseColor, boolean dark) {
        if (tabsRow(tabBar) == null) return null;
        GlassTabIndicator indicator = new GlassTabIndicator(pill, tabBar, pager, baseColor, dark);
        pill.addView(indicator.host, 0, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pill.setTouchObserver(indicator);
        pill.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
                indicator.register();
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                indicator.unregister();
            }
        });
        if (pill.isAttachedToWindow()) indicator.register();
        return indicator;
    }

    void applyConfig(LiquidGlassNav.GlassConfig config) {
        setDropEnabled(config.drop);
        setDragEnabled(config.drag);
        setPressLift(config.press);
    }

    /** Off: the drop is hidden and touches are ignored (the tabs still get them). */
    void setDropEnabled(boolean enabled) {
        if (dropEnabled == enabled) return;
        dropEnabled = enabled;
        release();
        drop.setDynamicBackground(enabled);
        host.setVisibility(enabled ? View.VISIBLE : View.GONE);
        // Snap to the selected tab when it comes back instead of gliding from where it was hidden.
        placed = false;
        pill.postInvalidateOnAnimation();
    }

    /** Off: a press still lifts the drop, but it does not follow the finger or select on release. */
    void setDragEnabled(boolean enabled) {
        if (dragEnabled == enabled) return;
        dragEnabled = enabled;
        if (!enabled && dragging) release();
        pill.postInvalidateOnAnimation();
    }

    /** Off: touching the bar does not lift the drop (a drag, when enabled, still does). */
    void setPressLift(boolean enabled) {
        if (pressLift == enabled) return;
        pressLift = enabled;
        if (!enabled && touching && !dragging) liftTarget = 0f;
        pill.postInvalidateOnAnimation();
    }

    private void register() {
        ViewTreeObserver current = pill.getViewTreeObserver();
        if (observer == current || !current.isAlive()) return;
        unregister();
        current.addOnPreDrawListener(this);
        observer = current;
        placed = false;
    }

    private void unregister() {
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
        observer = null;
    }

    // ==================== per frame ====================

    @Override
    public boolean onPreDraw() {
        try {
            step();
        } catch (RuntimeException ignored) {
            // Geometry is best effort; never break the window's draw.
        }
        return true;
    }

    private void step() {
        if (!dropEnabled) return;
        LinearLayout row = tabsRow(tabBar);
        if (row == null || pill.getVisibility() != View.VISIBLE || host.getHeight() <= 0) return;
        int count = row.getChildCount();
        if (count == 0) return;

        float targetLeft;
        float targetWidth;
        if (dragging) {
            int index = tabAt(row, fingerX);
            float tabWidth = row.getChildAt(Math.max(0, index)).getWidth();
            targetWidth = tabWidth;
            float min = row.getLeft() + tabBar.getLeft();
            float max = min + row.getWidth() - targetWidth;
            targetLeft = Math.max(min, Math.min(max, fingerX - targetWidth / 2f));
        } else {
            // CustomMainTab widens the selected tab (TabMainView.setProgess: width = narrow +
            // (wide - narrow) * progress) and drives the progress from the pager's scroll, so the
            // extra width of each tab is its selection weight, mid-swipe included.
            int narrow = Integer.MAX_VALUE;
            for (int index = 0; index < count; index++) narrow = Math.min(narrow, row.getChildAt(index).getWidth());
            float weight = 0f;
            float center = 0f;
            float size = 0f;
            for (int index = 0; index < count; index++) {
                View child = row.getChildAt(index);
                float extra = child.getWidth() - narrow;
                if (extra <= 0f) continue;
                weight += extra;
                center += extra * (child.getLeft() + child.getWidth() / 2f);
                size += extra * child.getWidth();
            }
            if (weight <= 0f) return;
            float offset = row.getLeft() + tabBar.getLeft();
            targetWidth = size / weight;
            targetLeft = offset + center / weight - targetWidth / 2f;
        }
        if (targetWidth <= 0f) return;

        long now = SystemClock.uptimeMillis();
        float dt = placed ? Math.max(1f, Math.min(48f, now - lastFrame)) : 0f;
        lastFrame = now;
        if (!placed) {
            left = targetLeft;
            width = targetWidth;
            lift = liftTarget;
            placed = true;
        } else {
            float k = 1f - (float) Math.exp(-dt / (dragging ? DRAG_TAU_MS : SETTLE_TAU_MS));
            left += (targetLeft - left) * k;
            width += (targetWidth - width) * k;
            lift += (liftTarget - lift) * (1f - (float) Math.exp(-dt / LIFT_TAU_MS));
        }

        // Liquid stretch: the drop lengthens and thins while it still has distance to cover.
        float travel = Math.abs((targetLeft + targetWidth / 2f) - (left + width / 2f));
        float rowLeft = row.getLeft() + tabBar.getLeft();
        float rowRight = rowLeft + row.getWidth();
        boolean pastEdge = dragging && (fingerX < rowLeft || fingerX > rowRight);
        float stretch = pastEdge ? 0f : Math.min(width * 0.12f, travel * 0.22f);
        float grow = pastEdge ? 0f : lift * liftGrow * 0.45f;
        float l = left + padX - stretch / 2f - grow;
        float r = left + width - padX + stretch / 2f + grow;
        float squeeze = Math.min(padY * 0.6f, stretch * 0.06f);
        float t = padY + squeeze - grow * 0.8f;
        float b = host.getHeight() - padY - squeeze + grow * 0.8f;
        // Shift the whole lens into the host rather than clipping one end of the capsule.
        float safeWidth = Math.max(0f, Math.min(host.getWidth(), r - l));
        float safeLeft = Math.max(0f, Math.min(host.getWidth() - safeWidth, (l + r - safeWidth) / 2f));
        host.place(Math.round(safeLeft), Math.round(Math.max(0f, t)),
            Math.round(safeLeft + safeWidth), Math.round(Math.min(host.getHeight(), b)));

        applyLift(lift);

        boolean moving = travel > 0.5f || Math.abs(targetWidth - width) > 0.5f || Math.abs(liftTarget - lift) > 0.01f;
        if (moving) pill.postInvalidateOnAnimation();
    }

    // ==================== touch ====================

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        if (!dropEnabled) return false;
        LinearLayout row = tabsRow(tabBar);
        if (row == null) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touching = true;
                dragging = false;
                downX = event.getX();
                fingerX = downX;
                downTab = tabAt(row, downX);
                liftTarget = pressLift ? 0.45f : 0f;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!touching) break;
                fingerX = event.getX();
                if (!dragging && dragEnabled && Math.abs(fingerX - downX) > touchSlop) dragging = true;
                if (dragging) liftTarget = 1f;
                break;
            case MotionEvent.ACTION_UP:
                if (dragging) {
                    int target = tabAt(row, event.getX());
                    // Released over another tab: that tab's own click was cancelled when the
                    // finger left the first one, so select it here. Over the same tab, its
                    // normal click fires by itself.
                    if (target >= 0 && target != downTab && row.getChildAt(target).performClick()) host.sparkle();
                }
                if (touching && !dragging && tabAt(row, event.getX()) == downTab) host.sparkle();
                release();
                break;
            case MotionEvent.ACTION_CANCEL:
                release();
                break;
            default:
                break;
        }
        pill.postInvalidateOnAnimation();
        return false;
    }

    private float appliedLift = -1f;

    private void applyLift(float value) {
        if (Math.abs(value - appliedLift) < 0.005f) return;
        appliedLift = value;
        drop.setBlurRadius(restBlur * (1f - value));
        drop.setLens(bevel * (1f + 0.3f * value), lerp(refract, liftRefract, value), 1.2f, dispersion * (1f + 1.5f * value));
        int alpha = Math.round(lerp(restAlpha, liftAlpha, value));
        drop.setTints(alpha << 24 | tintRgb, flatTint, hairline);
    }

    private void release() {
        touching = false;
        dragging = false;
        downTab = -1;
        liftTarget = 0f;
    }

    // ==================== helpers ====================

    /** Index of the tab under {@code x} (pill coordinates), clamped to the row. */
    private int tabAt(LinearLayout row, float x) {
        float local = x - row.getLeft() - tabBar.getLeft();
        int count = row.getChildCount();
        for (int index = 0; index < count; index++) {
            View child = row.getChildAt(index);
            if (local < child.getRight()) return index;
        }
        return count - 1;
    }

    /** CustomMainTab holds a RevealView and the LinearLayout of TabMainViews. */
    private static LinearLayout tabsRow(ViewGroup tabBar) {
        for (int index = 0; index < tabBar.getChildCount(); index++) {
            View child = tabBar.getChildAt(index);
            if (child instanceof LinearLayout) return (LinearLayout) child;
        }
        return null;
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** Lays its single child at a rectangle the indicator moves every frame. */
    static final class Host extends FrameLayout {
        private int l;
        private int t;
        private int r;
        private int b;

        private long sparkleStart = -1;
        private final android.graphics.Paint sparklePaint = new android.graphics.Paint(3);
        private final android.graphics.Path star = new android.graphics.Path();

        void sparkle() {
            if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
            sparkleStart = SystemClock.uptimeMillis();
            postInvalidateOnAnimation();
        }

        @Override protected void dispatchDraw(android.graphics.Canvas canvas) {
            super.dispatchDraw(canvas);
            if (sparkleStart < 0) return;
            long elapsed = SystemClock.uptimeMillis() - sparkleStart;
            if (elapsed >= 3000) {
                sparkleStart = -1;
                return;
            }
            float density = getResources().getDisplayMetrics().density;
            for (int index = 0; index < 3; index++) {
                float pulse = (float) (0.45 + 0.55 * Math.pow(Math.sin((elapsed + 130 * index) / 180.0), 2));
                float size = (index == 1 ? 5 : 4) * density * pulse;
                float x = l + (r - l) * (0.16f + 0.34f * index);
                float y = t + (b - t) * (index == 1 ? 0.78f : 0.22f);
                star.reset();
                star.moveTo(x, y - size);
                star.quadTo(x + size * .2f, y - size * .2f, x + size, y);
                star.quadTo(x + size * .2f, y + size * .2f, x, y + size);
                star.quadTo(x - size * .2f, y + size * .2f, x - size, y);
                star.quadTo(x - size * .2f, y - size * .2f, x, y - size);
                star.close();
                sparklePaint.setColor(index == 1 ? 0xFFFFBE24 : 0xFFFFDA63);
                sparklePaint.setAlpha((int) (255 * pulse * Math.min(1f, (3000 - elapsed) / 240f)));
                canvas.drawPath(star, sparklePaint);
            }
            postInvalidateOnAnimation();
        }

        Host(android.content.Context context) {
            super(context);
        }

        void place(int left, int top, int right, int bottom) {
            if (left == l && top == t && right == r && bottom == b) return;
            l = left;
            t = top;
            r = right;
            b = bottom;
            if (getChildCount() > 0) {
                View child = getChildAt(0);
                int w = Math.max(0, r - l);
                int h = Math.max(0, b - t);
                child.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
                child.layout(l, t, l + w, t + h);
            }
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            if (getChildCount() == 0) return;
            View child = getChildAt(0);
            int w = Math.max(0, r - l);
            int h = Math.max(0, b - t);
            child.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
            child.layout(l, t, l + w, t + h);
        }
    }
}
