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
    static final float SETTLE_TAU_MS = 75f;
    static final float DRAG_TAU_MS = 28f;
    static final float LIFT_TAU_MS = 60f;

    private final LiquidGlassView pill;
    private final ViewGroup tabBar;
    private final Host host;
    private final LiquidGlassView drop;
    private final boolean blurMode;
    private final int[] tabLocation = new int[2];
    private final int[] iconLocation = new int[2];
    private final int[] hostLocation = new int[2];
    static final int UNREAD_COLOR = 0xFFFF454F;
    static final int UNREAD_DIAMETER_DP = 18;
    static final int UNREAD_TEXT_DP = 10;

    static float unreadPulse() {
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return .55f;
        float phase = (SystemClock.uptimeMillis() % 2250L) / 2250f;
        return .5f - .5f * (float) Math.cos(phase * Math.PI * 2);
    }
    private android.graphics.drawable.GradientDrawable unreadBadgeFill;
    private java.lang.reflect.Field dockLabel;
    private java.lang.reflect.Field dockIconGroup;
    private final int touchSlop;
    private final float padX;
    private final float padY;
    static final float GROW_DP = 5f;

    static float stretch(float width, float travel) {
        return Math.min(width * .12f, travel * .22f);
    }

    static float growth(float lift, float liftGrow) {
        return lift * liftGrow * .45f;
    }

    static float squeeze(float pad, float stretch) {
        return Math.min(pad * .6f, stretch * .06f);
    }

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
    private int releaseTab = -1;
    private final View pager;
    private long releaseStarted;

    /** User options (see LiquidGlassNav.GlassConfig); all on by default. */
    private boolean dropEnabled = true;
    private boolean dragEnabled = true;
    private boolean pressLift = true;

    private GlassTabIndicator(LiquidGlassView pill, ViewGroup tabBar, View pager, int baseColor, boolean dark) {
        this.pill = pill;
        this.tabBar = tabBar;
        touchSlop = ViewConfiguration.get(pill.getContext()).getScaledTouchSlop();
        padX = LiquidGlassNav.dpf(pill, 6f);
        padY = LiquidGlassNav.dpf(pill, GROW_DP);
        liftGrow = LiquidGlassNav.dpf(pill, GROW_DP);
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

        blurMode = app.template.extension.zalo.settings.NezumiPrefs.softBlur(pill.getContext());
        drop = new LiquidGlassView(pill.getContext());
        this.pager = pager;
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
        setDropEnabled(blurMode || config.drop);
        setDragEnabled(blurMode || config.drag);
        setPressLift(!blurMode && config.press);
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
            scaleSelectedIcons();
            step();
        } catch (RuntimeException ignored) {
            // Geometry is best effort; never break the window's draw.
        }
        return true;
    }

    private void scaleSelectedIcons() {
        LinearLayout row = tabsRow(tabBar);
        if (row == null) return;
        int activeIconId = resourceId("iconActive");
        if (activeIconId == 0) return;
        for (int index = 0; index < row.getChildCount(); index++) {
            View icon = row.getChildAt(index).findViewById(activeIconId);
            if (icon == null || icon.getScaleX() == 1.25f) continue;
            icon.setScaleX(1.25f);
            icon.setScaleY(1.25f);
        }
    }

    private void step() {
        if (!dropEnabled) return;
        LinearLayout row = tabsRow(tabBar);
        if (row == null || pill.getVisibility() != View.VISIBLE || host.getHeight() <= 0) return;
        int count = row.getChildCount();
        if (count == 0) return;
        updateDockIcons(row);

        float slotWidth = row.getWidth() / (float) count;
        boolean compactMotion = blurMode || dragging || lift > 0.01f;
        float targetLeft;
        float targetWidth;
        if (dragging) {
            int index = tabAt(row, fingerX);
            float tabWidth = blurMode ? slotWidth : row.getChildAt(Math.max(0, index)).getWidth();
            targetWidth = tabWidth;
            float min = row.getLeft() + tabBar.getLeft();
            float max = min + row.getWidth() - targetWidth;
            targetLeft = Math.max(min, Math.min(max, fingerX - targetWidth / 2f));
        } else if (releaseTab >= 0 && releaseTab < count && holdRelease(row, slotWidth)) {
            View destination = row.getChildAt(releaseTab);
            targetWidth = blurMode ? slotWidth : width;
            float center = blurMode ? (releaseTab + .5f) * slotWidth
                : destination.getLeft() + destination.getWidth() / 2f;
            targetLeft = row.getLeft() + tabBar.getLeft() + center - targetWidth / 2f;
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
                float slotCenter = blurMode ? (index + .5f) * row.getWidth() / count
                    : child.getLeft() + child.getWidth() / 2f;
                center += extra * slotCenter;
                size += extra * child.getWidth();
            }
            if (weight <= 0f) return;
            float offset = row.getLeft() + tabBar.getLeft();
            targetWidth = blurMode ? slotWidth : size / weight;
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
        float edgeRoom = Math.max(0f, Math.min(left - rowLeft, rowRight - left - width));
        boolean pastEdge = dragging && (fingerX < rowLeft || fingerX > rowRight);
        float stretch = pastEdge ? 0f : stretch(width, travel);
        float grow = pastEdge ? 0f : growth(lift, liftGrow);
        if (compactMotion) {
            stretch = Math.min(stretch, LiquidGlassNav.dpf(pill, 4f));
            grow = Math.min(grow, LiquidGlassNav.dpf(pill, 1.25f));
            float extraWidth = stretch + 2f * grow;
            if (extraWidth > 0f) {
                float scale = Math.min(1f, 2f * edgeRoom / extraWidth);
                stretch *= scale;
                grow *= scale;
            }
        }
        float l = left + padX - stretch / 2f - grow;
        float r = left + width - padX + stretch / 2f + grow;
        float squeeze = squeeze(padY, stretch);
        float t = padY + squeeze - grow * 0.8f;
        float b = host.getHeight() - padY - squeeze + grow * 0.8f;
        // Shift the whole lens into the host rather than clipping one end of the capsule.
        float safeWidth = Math.max(0f, Math.min(host.getWidth(), r - l));
        float safeLeft = Math.max(0f, Math.min(host.getWidth() - safeWidth, (l + r - safeWidth) / 2f));
        host.place(Math.round(safeLeft), Math.round(Math.max(0f, t)),
            Math.round(safeLeft + safeWidth), Math.round(Math.min(host.getHeight(), b)));

        applyLift(lift);

        boolean moving = travel > 0.5f || Math.abs(targetWidth - width) > 0.5f || Math.abs(liftTarget - lift) > 0.01f;
        if (moving || releaseTab >= 0) pill.postInvalidateOnAnimation();
    }

    // ==================== touch ====================

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        if (!dropEnabled) return false;
        LinearLayout row = tabsRow(tabBar);
        if (row == null) return false;
        boolean handled = dragging;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touching = true;
                dragging = false;
                releaseTab = -1;
                downX = event.getX();
                fingerX = downX;
                downTab = tabAt(row, downX);
                liftTarget = pressLift ? 0.45f : 0f;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!touching) break;
                fingerX = event.getX();
                if (!dragging && dragEnabled && Math.abs(fingerX - downX) > touchSlop) dragging = true;
                if (dragging) {
                    liftTarget = 1f;
                    handled = true;
                }
                break;
            case MotionEvent.ACTION_UP:
                if (dragging) {
                    int target = tabAt(row, event.getX());
                    if (target >= 0 && row.getChildAt(target).performClick()) {
                        releaseTab = target;
                        releaseStarted = SystemClock.uptimeMillis();
                        if (!blurMode) host.sparkle();
                    }
                }
                if (touching && !dragging && tabAt(row, event.getX()) == downTab) {
                    if (!blurMode) host.sparkle();
                    if (blurMode && downTab >= 0 && downTab < row.getChildCount()) {
                        int target = downTab;
                        handled = true;
                        if (row.getChildAt(target).performClick()) {
                            releaseTab = target;
                            releaseStarted = SystemClock.uptimeMillis();
                        }
                    }
                }
                release();
                break;
            case MotionEvent.ACTION_CANCEL:
                release();
                break;
            default:
                break;
        }
        pill.postInvalidateOnAnimation();
        return handled;
    }

    private void updateDockIcons(LinearLayout row) {
        int inactiveColor = app.template.extension.zalo.ui.ZaloUi.isDarkMode(pill.getContext())
            ? android.graphics.Color.WHITE : android.graphics.Color.BLACK;
        int messages = resourceId("maintab_message");
        int badgeId = resourceId("numnotification");
        int iconId = resourceId("icon");
        View unreadBadge = null;
        row.setClipChildren(false);
        row.getLocationInWindow(hostLocation);
        int rowLeft = hostLocation[0];
        for (int index = 0; index < row.getChildCount(); index++) {
            View tab = row.getChildAt(index);
            try {
                if (dockLabel == null) {
                    dockIconGroup = tab.getClass().getField("b");
                    dockLabel = tab.getClass().getField("a");
                }
                View label = (View) dockLabel.get(tab);
                if (label.getAlpha() != 0f) label.setAlpha(0f);
                label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                View iconGroup = (View) dockIconGroup.get(tab);
                ((ViewGroup) tab).setClipChildren(false);
                View icon = tab.findViewById(iconId);
                if (blurMode && icon instanceof android.widget.ImageView) {
                    android.widget.ImageView inactive = (android.widget.ImageView) icon;
                    android.content.res.ColorStateList tint = inactive.getImageTintList();
                    if (tint == null || tint.getDefaultColor() != inactiveColor) {
                        inactive.setImageTintList(android.content.res.ColorStateList.valueOf(inactiveColor));
                    }
                }
                if (icon != null && icon.getHeight() > 0 && tab.getHeight() > 0) {
                    tab.getLocationInWindow(tabLocation);
                    icon.getLocationInWindow(iconLocation);
                    float slotCenter = blurMode ? rowLeft + (index + .5f) * row.getWidth() / row.getChildCount()
                        : tabLocation[0] + tab.getWidth() / 2f;
                    float currentCenter = iconLocation[0] + icon.getWidth() / 2f;
                    float horizontalOffset = slotCenter - currentCenter + iconGroup.getTranslationX();
                    if (Math.abs(horizontalOffset - iconGroup.getTranslationX()) >= 1f) {
                        iconGroup.setTranslationX(horizontalOffset);
                    }
                    float offset = tabLocation[1] + (tab.getHeight() - icon.getHeight()) / 2f
                        - iconLocation[1] + iconGroup.getTranslationY();
                    if (Math.abs(offset - iconGroup.getTranslationY()) >= 1f) iconGroup.setTranslationY(offset);
                }
            } catch (ReflectiveOperationException ignored) {
                // The native layout continues to work if the tab implementation changes.
            }
            if (tab.getId() == messages) unreadBadge = tab.findViewById(badgeId);
        }
        if (unreadBadge == null || !unreadBadge.isShown() || unreadBadge.getWidth() <= 0
                || !(unreadBadge instanceof android.widget.TextView)
                || android.text.TextUtils.isEmpty(((android.widget.TextView) unreadBadge).getText())) {
            host.setUnreadGlow(0f, 0f, 0f);
            return;
        }
        if (unreadBadge.getBackground() != unreadBadgeFill || unreadBadgeFill == null) {
            int left = unreadBadge.getPaddingLeft(), top = unreadBadge.getPaddingTop();
            int right = unreadBadge.getPaddingRight(), bottom = unreadBadge.getPaddingBottom();
            unreadBadgeFill = new android.graphics.drawable.GradientDrawable();
            unreadBadgeFill.setColor(UNREAD_COLOR);
            if (blurMode) unreadBadgeFill.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            else unreadBadgeFill.setCornerRadius(LiquidGlassNav.dpf(pill, 24f));
            unreadBadge.setBackground(unreadBadgeFill);
            unreadBadge.setPadding(left, top, right, bottom);
        }
        host.getLocationInWindow(hostLocation);
        unreadBadge.getLocationInWindow(iconLocation);
        android.view.ViewGroup.LayoutParams badgeSize = unreadBadge.getLayoutParams();
        int diameter = Math.round(LiquidGlassNav.dpf(pill, UNREAD_DIAMETER_DP));
        if (blurMode && badgeSize != null && (badgeSize.width != diameter || badgeSize.height != diameter)) {
            badgeSize.width = badgeSize.height = diameter;
            unreadBadge.setLayoutParams(badgeSize);
        }
        if (blurMode && unreadBadge instanceof android.widget.TextView) {
            android.widget.TextView badge = (android.widget.TextView) unreadBadge;
            float textSize = LiquidGlassNav.dpf(pill, UNREAD_TEXT_DP);
            if (badge.getTextSize() != textSize) {
                badge.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, textSize);
                badge.setGravity(android.view.Gravity.CENTER);
                badge.setIncludeFontPadding(false);
                badge.setPadding(0, 0, 0, 0);
            }
        }
        host.setUnreadGlow(iconLocation[0] - hostLocation[0] + unreadBadge.getWidth() / 2f,
            iconLocation[1] - hostLocation[1] + unreadBadge.getHeight() / 2f,
            Math.max(unreadBadge.getWidth(), unreadBadge.getHeight()) * 1.10f);
    }

    private int resourceId(String name) {
        return pill.getResources().getIdentifier(name, "id", pill.getContext().getPackageName());
    }

    private float appliedLift = -1f;

    private void applyLift(float value) {
        if (Math.abs(value - appliedLift) < 0.005f) return;
        appliedLift = value;
        if (blurMode) {
            LiquidGlassNav.applySoftBlur(drop, false);
            drop.setElevation(LiquidGlassNav.dpf(pill, 3f));
            boolean dark = app.template.extension.zalo.ui.ZaloUi.isDarkMode(pill.getContext());
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                drop.setOutlineAmbientShadowColor(dark ? 0x80000000 : 0x40334458);
                drop.setOutlineSpotShadowColor(dark ? 0xB0000000 : 0x60334458);
            }
            drop.setTints(dark ? 0xFA345A78 : 0xFFF0F8FF,
                dark ? 0xFF345A78 : 0xFFF0F8FF, dark ? 0x50C6E5FF : 0x80FFFFFF);
            return;
        }
        drop.setBlurRadius(restBlur * (1f - value));
        drop.setLens(bevel * (1f + 0.3f * value), lerp(refract, liftRefract, value), 1.2f, dispersion * (1f + 1.5f * value));
        int alpha = Math.round(lerp(restAlpha, liftAlpha, value));
        drop.setTints(alpha << 24 | tintRgb, flatTint, hairline);
    }

    private boolean holdRelease(LinearLayout row, float slotWidth) {
        long elapsed = SystemClock.uptimeMillis() - releaseStarted;
        try {
            int current = ((Number) pager.getClass().getMethod("getCurrentItem").invoke(pager)).intValue();
            if (current == releaseTab) {
                View destination = row.getChildAt(releaseTab);
                float expectedCenter = row.getLeft() + tabBar.getLeft()
                    + (blurMode ? (releaseTab + .5f) * slotWidth : destination.getLeft() + destination.getWidth() / 2f);
                int widest = 0;
                for (int index = 1; index < row.getChildCount(); index++) {
                    if (row.getChildAt(index).getWidth() > row.getChildAt(widest).getWidth()) widest = index;
                }
                if (widest == releaseTab && Math.abs(left + width / 2f - expectedCenter) <= 0.5f) {
                    releaseTab = -1;
                    return false;
                }
                if (elapsed < 1000L) return true;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Fall back to the native target if the pager cannot confirm the selection.
        }
        if (elapsed < 1000L) return true;
        releaseTab = -1;
        return false;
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
        if (blurMode && count > 0 && row.getWidth() > 0) {
            return Math.max(0, Math.min(count - 1, (int) (local * count / row.getWidth())));
        }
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

        private android.graphics.RadialGradient unreadGlow;
        private float glowX, glowY, glowRadius;
        private final android.graphics.Paint glowPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        void setUnreadGlow(float x, float y, float radius) {
            if (x == glowX && y == glowY && radius == glowRadius) return;
            glowX = x;
            glowY = y;
            glowRadius = radius;
            unreadGlow = radius > 0f ? new android.graphics.RadialGradient(x, y, radius,
                new int[]{0x80FF404F, 0x36FF404F, 0x00FF404F}, new float[]{0f, .48f, 1f},
                android.graphics.Shader.TileMode.CLAMP) : null;
            invalidate();
        }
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
            if (unreadGlow != null) {
                glowPaint.setShader(unreadGlow);
                boolean animate = android.animation.ValueAnimator.areAnimatorsEnabled();
                float pulse = unreadPulse();
                float scale = 0.90f + 0.30f * pulse;
                glowPaint.setAlpha(Math.round(34f + 221f * pulse));
                int state = canvas.save();
                canvas.scale(scale, scale, glowX, glowY);
                canvas.drawCircle(glowX, glowY, glowRadius, glowPaint);
                canvas.restoreToCount(state);
                if (animate && isShown() && hasWindowFocus()) postInvalidateDelayed(32);
            }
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
