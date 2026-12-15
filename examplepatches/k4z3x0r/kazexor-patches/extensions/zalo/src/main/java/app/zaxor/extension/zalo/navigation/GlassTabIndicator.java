/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * The liquid-glass active-tab lens ("drop") inside the compact floating dock, plus minimalist
 * iOS 26 icon-only dock centering, 1.25x selected icon scaling, crisp 18dp red unread badge, and
 * breathing {@link RadialGradient} unread glow halo.
 */
public final class GlassTabIndicator implements ViewTreeObserver.OnPreDrawListener, View.OnTouchListener {
    /** Smoothing time constants: settling after a jump, following a finger, and press lift. */
    static final float SETTLE_TAU_MS = 75f;
    static final float DRAG_TAU_MS = 28f;
    static final float LIFT_TAU_MS = 60f;
    static final float GROW_DP = 5f;
    static final float COMPACT_PAD_X_DP = 6f;
    static final float COMPACT_PAD_Y_DP = 5f;
    static final float MAX_COMPACT_DROP_WIDTH_DP = 52f;
    static final float MAX_M3_PILL_WIDTH_DP = 64f;
    static final float MAX_PAD_Y_RATIO = 0.14f;
    static final float SELECTED_ICON_SCALE = 1.15f;
    static final int UNREAD_COLOR = 0xFFFF3B47;
    static final int UNREAD_DIAMETER_DP = 16;
    static final float UNREAD_TEXT_DP = 9.5f;
    static final float UNREAD_TEXT_COMPACT_DP = 8.5f;

    private final LiquidGlassView pill;
    private final ViewGroup tabBar;
    private final View pager;
    private final Host host;
    private final LiquidGlassView drop;
    private final int touchSlop;
    private final float padX;
    private final float padY;
    private final float liftGrow;
    private final float bevel;
    private final boolean darkTheme;
    private float refract;
    private float liftRefract;
    private float restBlur;
    private float dispersion;
    private final int tintRgb;
    private int restAlpha;
    private int liftAlpha;
    private final int flatTint;
    private final int hairline;
    private boolean blurMode;

    private final int[] tabLocation = new int[2];
    private final int[] iconLocation = new int[2];
    private final int[] hostLocation = new int[2];
    private final int[] pillLocation = new int[2];
    private final int[] badgeLocation = new int[2];
    private Field dockIconGroup;
    private Field dockLabel;
    private boolean dockFieldsChecked;
    private final WeakHashMap<TextView, GradientDrawable> badgeFills = new WeakHashMap<>();
    private final WeakHashMap<TextView, Boolean> badgeDarkTheme = new WeakHashMap<>();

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
    private int lastDragTab = -1;
    private int releaseTab = -1;
    private long releaseStarted;

    /** User options (see LiquidGlassNav.GlassConfig); all on by default. */
    private boolean dropEnabled = true;
    private boolean dragEnabled = true;
    private boolean pressLift = true;
    private boolean hideTabLabels = false;

    private float appliedLift = -1f;

    private GlassTabIndicator(LiquidGlassView pill, ViewGroup tabBar, View pager, int baseColor, boolean dark) {
        this.pill = pill;
        this.tabBar = tabBar;
        this.pager = pager;
        this.darkTheme = dark;
        Context ctx = pill.getContext();
        touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        padX = LiquidGlassNav.dpf(pill, COMPACT_PAD_X_DP);
        padY = LiquidGlassNav.dpf(pill, COMPACT_PAD_Y_DP);
        liftGrow = LiquidGlassNav.dpf(pill, GROW_DP);
        bevel = LiquidGlassNav.dpf(pill, 9f);
        refract = LiquidGlassNav.dpf(pill, 6.5f);
        liftRefract = LiquidGlassNav.dpf(pill, 12f);
        restBlur = LiquidGlassNav.dpf(pill, 1.1f);
        dispersion = 0.08f;
        // Pure crystal water-drop lens: ultra-transparent pearl optical mist, zero heavy white plastic wash.
        tintRgb = 0xFFFFFF;
        restAlpha = dark ? 0x16 : 0x1E;
        liftAlpha = dark ? 0x0C : 0x10;
        flatTint = dark ? 0x34FFFFFF : 0xB8FFFFFF;
        hairline = dark ? 0x80FFFFFF : 0x3312243D;
        blurMode = ChatScreenGlass.isSoftBlurEnabled(ctx);

        drop = new LiquidGlassView(ctx);
        drop.setBackdropSource(pager);
        drop.setBackdropBaseColor(baseColor);
        drop.setDynamicBackground(true);
        drop.setPressEffect(false);
        drop.setAdaptiveLens(false);
        drop.setSaturation(155f);
        drop.setSpecular(1.18f);
        drop.setLensHairline(false);
        drop.setForeground(LiquidGlassNav.createCrystalRimDrawable(dark, true));
        drop.setElevation(0f);
        applyLift(0f);
        drop.setClickable(false);
        drop.setFocusable(false);

        host = new Host(ctx);
        host.setClickable(false);
        host.setWillNotDraw(false);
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
        applyConfig(config, false);
    }

    /**
     * Propagates live look sliders (blur, refraction, chromatic dispersion, tint) and interaction
     * toggles into the active tab droplet immediately without recreating the navigation bar.
     */
    void applyConfig(LiquidGlassNav.GlassConfig config, boolean forcePrism) {
        if (config == null) return;
        blurMode = !forcePrism && ChatScreenGlass.isSoftBlurEnabled(pill.getContext());
        restBlur = LiquidGlassNav.dpf(pill, Math.min(1.6f, Math.max(0f, config.blurDp * 0.16f)));
        refract = LiquidGlassNav.dpf(pill, Math.min(8f, Math.max(4f, config.refractDp * 0.28f)));
        liftRefract = LiquidGlassNav.dpf(pill, Math.min(14f, Math.max(8f, config.refractDp * 0.50f)));
        dispersion = Math.min(0.10f, Math.max(0f, config.dispersionValue() * 0.18f));
        int baseTint = config.tintAlpha(darkTheme);
        if (darkTheme) {
            restAlpha = Math.max(0x10, Math.min(0x22, Math.round(baseTint * 0.30f)));
            liftAlpha = Math.max(0x08, Math.round(restAlpha * 0.55f));
        } else {
            restAlpha = Math.max(0x16, Math.min(0x2E, Math.round(baseTint * 0.32f)));
            liftAlpha = Math.max(0x0E, Math.round(restAlpha * 0.55f));
        }
        drop.setElevation(0f);
        if (LiquidGlassNav.isAndroid18M3Style(pill.getContext())) {
            applyM3ActivePillLook();
        } else {
            drop.setDynamicBackground(dropEnabled);
            drop.setBackground(null);
            drop.setForeground(LiquidGlassNav.createCrystalRimDrawable(darkTheme, true));
        }
        appliedLift = -1f;
        applyLift(lift);
        setDropEnabled(config.drop);
        setDragEnabled(config.drag);
        setPressLift(config.press);
        setHideTabLabels(config.hideTabLabels);
        drop.invalidate();
        pill.postInvalidateOnAnimation();
    }

    void setHideTabLabels(boolean hide) {
        if (hideTabLabels == hide) return;
        hideTabLabels = hide;
        pill.postInvalidateOnAnimation();
    }

    void setDropEnabled(boolean enabled) {
        boolean glowActive = UnreadGlow.isEnabled(pill.getContext());
        if (dropEnabled == enabled) {
            host.setVisibility((enabled || glowActive) ? View.VISIBLE : View.GONE);
            return;
        }
        dropEnabled = enabled;
        release();
        drop.setDynamicBackground(enabled && !LiquidGlassNav.isAndroid18M3Style(pill.getContext()));
        drop.setVisibility(enabled ? View.VISIBLE : View.GONE);
        host.setVisibility((enabled || glowActive) ? View.VISIBLE : View.GONE);
        placed = false;
        pill.postInvalidateOnAnimation();
    }

    void setDragEnabled(boolean enabled) {
        if (dragEnabled == enabled) return;
        dragEnabled = enabled;
        if (!enabled && dragging) release();
        pill.postInvalidateOnAnimation();
    }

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

    // ==================== pure physics helpers ====================

    public static float stretch(float width, float travel) {
        return Math.min(width * 0.35f, travel * 0.45f);
    }

    public static float growth(float lift, float liftGrow) {
        return lift * liftGrow;
    }

    public static float squeeze(float padY, float stretchAmount) {
        return Math.min(padY * 0.6f, stretchAmount * 0.06f);
    }

    /** Computes the compact active-pill width for an icon-only dock slot, capped to avoid oversized droplets. */
    public static float computeCompactDropWidth(float slotWidth, float padX, float maxDropWidthPx) {
        if (slotWidth <= 0f || maxDropWidthPx <= 0f) return 0f;
        return Math.max(0f, Math.min(slotWidth - padX * 2f, maxDropWidthPx));
    }

    /**
     * Computes {@code [left, width]} for the compact icon-only dock active droplet, centered
     * directly on the equal-width slot center {@code (slotPosition + 0.5) * slotWidth}.
     */
    public static float[] computeCompactDropBounds(
            float rowOffset,
            float rowWidth,
            int tabCount,
            float slotPosition,
            float padX,
            float maxDropWidthPx
    ) {
        if (tabCount <= 0 || rowWidth <= 0f) return new float[] { rowOffset, 0f };
        float slotWidth = rowWidth / (float) tabCount;
        float clampedPos = Math.max(0f, Math.min(tabCount - 1, slotPosition));
        float dropWidth = computeCompactDropWidth(slotWidth, padX, maxDropWidthPx);
        float center = rowOffset + (clampedPos + 0.5f) * slotWidth;
        return new float[] { center - dropWidth / 2f, dropWidth };
    }

    /**
     * Derives the interpolated logical tab index in {@code [0, count - 1]} from Zalo's weighted
     * tab widths so the droplet glides smoothly between equal-width icon centers during transitions.
     */
    public static float resolveWeightedSlotPosition(int[] childWidths, int fallbackSelected) {
        if (childWidths == null || childWidths.length == 0) return 0f;
        int count = childWidths.length;
        int narrow = Integer.MAX_VALUE;
        for (int w : childWidths) {
            if (w < narrow) narrow = w;
        }
        float weight = 0f;
        float weightedIndex = 0f;
        // Ignore <=2px LinearLayout integer-rounding jitter across unselected equal-weight tabs.
        int roundingSlop = 2;
        for (int i = 0; i < count; i++) {
            int extra = childWidths[i] - narrow;
            if (extra <= roundingSlop) continue;
            float effective = extra - roundingSlop;
            weight += effective;
            weightedIndex += effective * i;
        }
        if (weight <= 0f) {
            return Math.max(0, Math.min(count - 1, fallbackSelected));
        }
        return Math.max(0f, Math.min(count - 1, weightedIndex / weight));
    }

    /** Caps vertical inset proportionally so both 52dp live docks and 46dp previews stay concentric. */
    public static float resolveEffectivePadY(float configuredPadY, int hostHeight) {
        if (hostHeight <= 0) return Math.max(0f, configuredPadY);
        return Math.max(0f, Math.min(configuredPadY, hostHeight * MAX_PAD_Y_RATIO));
    }

    /** Maps a local touch X coordinate onto an equal-width tab slot index in {@code [0, tabCount - 1]}. */
    public static int resolveEqualSlotTabIndex(float localX, float rowWidth, int tabCount) {
        if (tabCount <= 0) return -1;
        if (rowWidth <= 0f) return 0;
        int idx = (int) Math.floor((localX * tabCount) / rowWidth);
        return Math.max(0, Math.min(tabCount - 1, idx));
    }

    /**
     * Computes crisp proportional {@code [widthPx, heightPx]} for a dock notification badge:
     * exact circle for 1-char labels ({@code "N"}, {@code "5"}), balanced pill for 2-char
     * ({@code "5+"}, {@code "12"}), and compact stadium pill for 3+ chars ({@code "99+"}).
     */
    public static int[] computeDockBadgeSizePx(String text, float density) {
        float safeDensity = Math.max(0.5f, density);
        int height = Math.max(1, Math.round(UNREAD_DIAMETER_DP * safeDensity));
        int len = text == null ? 0 : text.trim().length();
        int widthDp = len <= 1 ? UNREAD_DIAMETER_DP : (len == 2 ? 19 : 23);
        int width = Math.max(height, Math.round(widthDp * safeDensity));
        return new int[] { width, height };
    }

    /**
     * Computes the exact anchored {@code [centerX, centerY]} for a dock tab badge nestled onto the
     * tab icon's upper-right shoulder and safely clamped within the outer glass dock capsule.
     */
    public static float[] computeDockBadgeCenter(
            float iconRight,
            float iconTop,
            float badgeWidth,
            float badgeHeight,
            float dockLeft,
            float dockTop,
            float dockRight,
            float dockBottom,
            float density
    ) {
        float safeDensity = Math.max(0.5f, density);
        float cx = iconRight - 1.5f * safeDensity;
        float cy = iconTop + 2.0f * safeDensity;
        float minX = dockLeft + badgeWidth / 2f + 2.0f * safeDensity;
        float maxX = dockRight - badgeWidth / 2f - 2.0f * safeDensity;
        if (maxX >= minX) {
            cx = Math.max(minX, Math.min(maxX, cx));
        }
        float minY = dockTop + badgeHeight / 2f + 3.0f * safeDensity;
        float maxY = dockBottom - badgeHeight / 2f - 3.0f * safeDensity;
        if (maxY >= minY) {
            cy = Math.max(minY, Math.min(maxY, cy));
        }
        return new float[] { cx, cy };
    }

    /** Smooth breathing pulse in [0, 1] over a 2.25s cosine cycle; static 0.55 when animators are disabled. */
    public static float unreadPulse() {
        boolean animEnabled = true;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                animEnabled = ValueAnimator.areAnimatorsEnabled();
            }
        } catch (Throwable ignored) { }
        if (!animEnabled) return 0.55f;
        long phase = SystemClock.uptimeMillis() % 2250L;
        double rad = (phase / 2250.0) * Math.PI * 2.0;
        return 0.5f - (float) Math.cos(rad) * 0.5f;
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
        LinearLayout row = tabsRow(tabBar);
        if (row == null || pill.getVisibility() != View.VISIBLE) return;
        int count = row.getChildCount();
        if (count == 0) return;

        scaleSelectedIcons(row);
        updateDockIcons(row);

        if (!dropEnabled || host.getHeight() <= 0) return;

        boolean compact = isIconOnlyDock(row);
        float slotWidth = row.getWidth() / (float) count;
        float rowOffset = row.getLeft() + tabBar.getLeft();
        float targetLeft;
        float targetWidth;
        if (compact) {
            boolean m3Wide = LiquidGlassNav.isAndroid18M3Style(pill.getContext());
            float maxDropW = LiquidGlassNav.dpf(pill, m3Wide ? MAX_M3_PILL_WIDTH_DP : MAX_COMPACT_DROP_WIDTH_DP);
            if (dragging) {
                targetWidth = computeCompactDropWidth(slotWidth, padX, maxDropW);
                float min = rowOffset + padX;
                float max = Math.max(min, rowOffset + row.getWidth() - padX - targetWidth);
                targetLeft = Math.max(min, Math.min(max, fingerX - targetWidth / 2f));
            } else if (releaseTab >= 0 && holdRelease(row, slotWidth)) {
                float[] bounds = computeCompactDropBounds(
                    rowOffset, row.getWidth(), count, releaseTab, padX, maxDropW);
                targetLeft = bounds[0];
                targetWidth = bounds[1];
            } else {
                int[] childWidths = new int[count];
                for (int index = 0; index < count; index++) {
                    childWidths[index] = row.getChildAt(index).getWidth();
                }
                float slotPos = resolveWeightedSlotPosition(childWidths, currentPagerItem());
                float[] bounds = computeCompactDropBounds(
                    rowOffset, row.getWidth(), count, slotPos, padX, maxDropW);
                targetLeft = bounds[0];
                targetWidth = bounds[1];
            }
        } else if (dragging) {
            int index = tabAt(row, fingerX);
            targetWidth = Math.max(slotWidth, row.getChildAt(Math.max(0, index)).getWidth());
            float min = rowOffset;
            float max = min + row.getWidth() - targetWidth;
            targetLeft = Math.max(min, Math.min(max, fingerX - targetWidth / 2f));
        } else if (releaseTab >= 0 && holdRelease(row, slotWidth)) {
            targetWidth = slotWidth;
            targetLeft = rowOffset + releaseTab * slotWidth;
        } else {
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
            if (weight <= 0f) {
                int selected = Math.max(0, Math.min(count - 1, currentPagerItem()));
                targetWidth = slotWidth;
                targetLeft = rowOffset + selected * slotWidth;
            } else {
                targetWidth = size / weight;
                targetLeft = rowOffset + center / weight - targetWidth / 2f;
            }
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

        float travel = Math.abs((targetLeft + targetWidth / 2f) - (left + width / 2f));
        float rowLeft = rowOffset;
        float rowRight = rowLeft + row.getWidth();
        float minEdgeInset = compact ? padX * 0.5f : 0f;
        float edgeRoom = Math.max(0f, Math.min(
            left - (rowLeft + minEdgeInset),
            (rowRight - minEdgeInset) - left - width));
        boolean outside = dragging && (fingerX < rowLeft || fingerX > rowRight);
        float stretchAmount = outside ? 0f : Math.min(stretch(width, travel), LiquidGlassNav.dpf(pill, 4f));
        float grow = outside ? 0f : Math.min(growth(lift, liftGrow), LiquidGlassNav.dpf(pill, 1.25f));
        float totalExpand = grow * 2f + stretchAmount;
        if (totalExpand > 0f) {
            float scale = Math.min(1f, (edgeRoom * 2f) / totalExpand);
            stretchAmount *= scale;
            grow *= scale;
        }

        float insetX = compact ? 0f : padX;
        float effectivePadY = resolveEffectivePadY(padY, host.getHeight());
        float l = left + insetX - stretchAmount / 2f - grow;
        float r = left + width - insetX + stretchAmount / 2f + grow;
        float squeezeAmount = squeeze(effectivePadY, stretchAmount);
        float t = effectivePadY + squeezeAmount - grow * 0.8f;
        float b = host.getHeight() - effectivePadY - squeezeAmount + grow * 0.8f;

        float clampedW = Math.max(0f, Math.min(host.getWidth(), r - l));
        float clampedL = Math.max(0f, Math.min(host.getWidth() - clampedW, (l + r - clampedW) / 2f));
        host.place(
            Math.round(clampedL),
            Math.round(Math.max(0f, t)),
            Math.round(clampedL + clampedW),
            Math.round(Math.min(host.getHeight(), b))
        );

        applyLift(lift);

        boolean moving = travel > 0.5f || Math.abs(targetWidth - width) > 0.5f
            || Math.abs(liftTarget - lift) > 0.01f || releaseTab >= 0;
        if (moving) pill.postInvalidateOnAnimation();
    }

    private void scaleSelectedIcons(LinearLayout row) {
        int activeId = resourceId("iconActive");
        if (activeId == 0) return;
        for (int i = 0; i < row.getChildCount(); i++) {
            View icon = row.getChildAt(i).findViewById(activeId);
            if (icon == null) continue;
            float cur = icon.getScaleX();
            if (Math.abs(cur - SELECTED_ICON_SCALE) > 0.005f) {
                float next = cur < 1.01f ? 1.08f : (cur + (SELECTED_ICON_SCALE - cur) * 0.36f);
                if (Math.abs(next - SELECTED_ICON_SCALE) < 0.008f) next = SELECTED_ICON_SCALE;
                icon.setScaleX(next);
                icon.setScaleY(next);
                if (next < SELECTED_ICON_SCALE) pill.postInvalidateOnAnimation();
            }
        }
    }

    /**
     * Minimalist iOS 26 icon-only dock: smoothly hides labels under tab icons, centers icons in
     * equal-width slots, uniformly styles & anchors every tab notification badge ({@code 5+},
     * {@code N}, {@code 99+}) with zero text drift, and centers the refined unread glow halo.
     */
    private void updateDockIcons(LinearLayout row) {
        Context ctx = pill.getContext();
        boolean dark = ZaloUi.isDarkMode(ctx, pill);
        float density = pill.getResources().getDisplayMetrics().density;
        int iconTint = dark ? Color.WHITE : Color.BLACK;
        int msgTabId = resourceId("maintab_message");
        int unreadId = resourceId("numnotification");
        int iconId = resourceId("icon");
        int activeIconId = resourceId("iconActive");

        row.setClipChildren(false);
        row.getLocationInWindow(hostLocation);
        int rowLeftWin = hostLocation[0];
        pill.getLocationInWindow(pillLocation);
        float dockLeft = pillLocation[0];
        float dockTop = pillLocation[1];
        float dockRight = dockLeft + pill.getWidth();
        float dockBottom = dockTop + pill.getHeight();
        int count = row.getChildCount();

        boolean hasMsgGlow = false;
        float msgBadgeCx = 0f;
        float msgBadgeCy = 0f;
        float msgBadgeSpan = 0f;

        for (int i = 0; i < count; i++) {
            View tab = row.getChildAt(i);
            if (tab instanceof ViewGroup) {
                ((ViewGroup) tab).setClipChildren(false);
            }
            resolveDockFieldsOnce(tab);
            View label = resolveTabLabel(tab, unreadId);
            if (hideTabLabels) {
                if (label != null) {
                    if (label.getAlpha() != 0f) label.setAlpha(0f);
                    if (label.getVisibility() != View.GONE) label.setVisibility(View.GONE);
                    label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                }
                LiquidGlassNav.applyTabLabelVisibility(tab, true);
            } else if (dropEnabled) {
                if (label != null) {
                    if (label.getAlpha() != 0f) label.setAlpha(0f);
                    label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                }
            } else if (label != null) {
                if (label.getAlpha() == 0f) label.setAlpha(1f);
            }
            View iconGroup = resolveTabIconGroup(tab);
            View icon = iconId != 0 ? tab.findViewById(iconId) : null;
            View activeIcon = activeIconId != 0 ? tab.findViewById(activeIconId) : null;
            if (blurMode && icon instanceof ImageView) {
                ImageView iv = (ImageView) icon;
                ColorStateList cur = iv.getImageTintList();
                if (cur == null || cur.getDefaultColor() != iconTint) {
                    iv.setImageTintList(ColorStateList.valueOf(iconTint));
                }
            }
            float slotCenterX = rowLeftWin + ((i + 0.5f) * row.getWidth()) / count;
            tab.getLocationInWindow(tabLocation);
            float tabCenterY = tabLocation[1] + tab.getHeight() / 2f;

            if (iconGroup != null && icon != null && icon.getHeight() > 0 && tab.getHeight() > 0) {
                icon.getLocationInWindow(iconLocation);
                float iconCenterX = iconLocation[0] + icon.getWidth() / 2f;
                float wantTx = (slotCenterX - iconCenterX) + iconGroup.getTranslationX();
                if (Math.abs(wantTx - iconGroup.getTranslationX()) >= 1f) {
                    iconGroup.setTranslationX(wantTx);
                }
                float wantTy = (tabLocation[1] + (tab.getHeight() - icon.getHeight()) / 2f - iconLocation[1])
                    + iconGroup.getTranslationY();
                if (Math.abs(wantTy - iconGroup.getTranslationY()) >= 1f) {
                    iconGroup.setTranslationY(wantTy);
                }
            }

            boolean hideRedDots = app.zaxor.extension.zalo.extras.ZaxorExtras.isDiscoveryRedDotsHidden();
            boolean isMessagesTab = (msgTabId != 0 && tab.getId() == msgTabId);
            if (hideRedDots && !isMessagesTab) {
                hideNavRedDotViews(tab, label, icon, activeIcon);
            }
            TextView badge = findTabBadgeTextView(tab, unreadId, label);
            if (badge != null && badge.isShown() && !TextUtils.isEmpty(badge.getText())) {
                String badgeStr = badge.getText().toString().trim();
                boolean isDotOrNewBadge = "N".equalsIgnoreCase(badgeStr) || "•".equals(badgeStr) || ".".equals(badgeStr);
                if (hideRedDots && (!isMessagesTab || isDotOrNewBadge)) {
                    badge.setVisibility(View.GONE);
                } else {
                    View visualIcon = (activeIcon != null && activeIcon.isShown() && activeIcon.getWidth() > 0)
                        ? activeIcon : icon;
                    float[] anchored = styleAndAnchorDockBadge(
                        badge, visualIcon, slotCenterX, tabCenterY,
                        dockLeft, dockTop, dockRight, dockBottom, density, dark);
                    if (isMessagesTab && anchored != null) {
                        hasMsgGlow = true;
                        msgBadgeCx = anchored[0];
                        msgBadgeCy = anchored[1];
                        msgBadgeSpan = anchored[2];
                    }
                }
            }
        }

        if (hasMsgGlow && UnreadGlow.isEnabled(ctx) && msgBadgeSpan > 0f) {
            host.getLocationInWindow(hostLocation);
            float cx = msgBadgeCx - hostLocation[0];
            float cy = msgBadgeCy - hostLocation[1];
            float radius = msgBadgeSpan * 0.72f;
            host.setUnreadGlow(cx, cy, radius);
        } else {
            host.setUnreadGlow(0f, 0f, 0f);
        }
    }

    private static void hideNavRedDotViews(View node, View label, View icon, View activeIcon) {
        if (node == null || node == label || node == icon || node == activeIcon) return;
        int id = node.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                String entry = node.getResources().getResourceEntryName(id).toLowerCase(java.util.Locale.ROOT);
                if (entry.contains("reddot") || entry.contains("badge_dot") || entry.contains("badge") || entry.endsWith("_dot")) {
                    if (node.getVisibility() != View.GONE) {
                        node.setVisibility(View.GONE);
                    }
                    return;
                }
            } catch (Throwable ignored) { }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                hideNavRedDotViews(vg.getChildAt(i), label, icon, activeIcon);
            }
        }
    }

    private TextView findTabBadgeTextView(View tab, int unreadId, View label) {
        if (unreadId != 0) {
            View direct = tab.findViewById(unreadId);
            if (direct instanceof TextView && direct.isShown() && !TextUtils.isEmpty(((TextView) direct).getText())) {
                return (TextView) direct;
            }
        }
        return findSecondaryBadgeTextView(tab, label);
    }

    private static TextView findSecondaryBadgeTextView(View node, View label) {
        if (node == null || node == label || node.getVisibility() != View.VISIBLE) return null;
        if (node instanceof TextView) {
            TextView tv = (TextView) node;
            CharSequence txt = tv.getText();
            if (txt != null && txt.length() > 0 && txt.length() <= 4
                    && tv.getAlpha() > 0.1f && tv.getBackground() != null) {
                return tv;
            }
            return null;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextView hit = findSecondaryBadgeTextView(vg.getChildAt(i), label);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private float[] styleAndAnchorDockBadge(
            TextView badge,
            View visualIcon,
            float slotCenterX,
            float tabCenterY,
            float dockLeft,
            float dockTop,
            float dockRight,
            float dockBottom,
            float density,
            boolean dark
    ) {
        String text = badge.getText().toString().trim();
        int[] dims = computeDockBadgeSizePx(text, density);
        int w = dims[0];
        int h = dims[1];

        GradientDrawable fill = badgeFills.get(badge);
        Boolean prevDark = badgeDarkTheme.get(badge);
        if (fill == null || badge.getBackground() != fill || prevDark == null || prevDark.booleanValue() != dark) {
            fill = new GradientDrawable();
            fill.setShape(GradientDrawable.RECTANGLE);
            fill.setColor(UNREAD_COLOR);
            fill.setCornerRadius(h / 2f);
            fill.setStroke(Math.max(1, Math.round(density * 1.0f)), dark ? 0xCC172030 : 0xF5FFFFFF);
            badge.setBackground(fill);
            badgeFills.put(badge, fill);
            badgeDarkTheme.put(badge, Boolean.valueOf(dark));
        } else {
            fill.setCornerRadius(h / 2f);
        }

        if (badge.getPaddingLeft() != 0 || badge.getPaddingTop() != 0
                || badge.getPaddingRight() != 0 || badge.getPaddingBottom() != 0) {
            badge.setPadding(0, 0, 0, 0);
        }
        if (badge.getMinWidth() != 0) badge.setMinWidth(0);
        if (badge.getMinimumWidth() != 0) badge.setMinimumWidth(0);
        if (badge.getMinHeight() != 0) badge.setMinHeight(0);
        if (badge.getMinimumHeight() != 0) badge.setMinimumHeight(0);
        if (badge.getGravity() != Gravity.CENTER) badge.setGravity(Gravity.CENTER);
        if (badge.getTextAlignment() != View.TEXT_ALIGNMENT_CENTER) {
            badge.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        }
        badge.setIncludeFontPadding(false);
        badge.setSingleLine(true);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        if (badge.getCurrentTextColor() != Color.WHITE) badge.setTextColor(Color.WHITE);

        ViewGroup.LayoutParams blp = badge.getLayoutParams();
        if (blp != null && (blp.width != w || blp.height != h)) {
            blp.width = w;
            blp.height = h;
            badge.setLayoutParams(blp);
        }

        float textPx = (text.length() >= 3 ? UNREAD_TEXT_COMPACT_DP : UNREAD_TEXT_DP) * density;
        Paint measure = new Paint(badge.getPaint());
        measure.setTypeface(Typeface.DEFAULT_BOLD);
        measure.setTextSize(textPx);
        float measured = measure.measureText(text);
        float maxTextW = Math.max(4f, w - 3.5f * density);
        if (measured > maxTextW) {
            textPx *= maxTextW / measured;
        }
        if (Math.abs(badge.getTextSize() - textPx) >= 0.25f) {
            badge.setTextSize(TypedValue.COMPLEX_UNIT_PX, textPx);
        }

        float iconHalfW = visualIcon != null && visualIcon.getWidth() > 0
            ? (visualIcon.getWidth() * visualIcon.getScaleX()) / 2f : 12f * density;
        float iconHalfH = visualIcon != null && visualIcon.getHeight() > 0
            ? (visualIcon.getHeight() * visualIcon.getScaleY()) / 2f : 12f * density;
        float[] target = computeDockBadgeCenter(
            slotCenterX + iconHalfW, tabCenterY - iconHalfH,
            w, h, dockLeft, dockTop, dockRight, dockBottom, density);

        if (badge.getWidth() > 0 && badge.getHeight() > 0) {
            badge.getLocationInWindow(badgeLocation);
            float baseCx = badgeLocation[0] + badge.getWidth() / 2f - badge.getTranslationX();
            float baseCy = badgeLocation[1] + badge.getHeight() / 2f - badge.getTranslationY();
            float wantTx = target[0] - baseCx;
            float wantTy = target[1] - baseCy;
            if (Math.abs(badge.getTranslationX() - wantTx) >= 0.5f) {
                badge.setTranslationX(wantTx);
            }
            if (Math.abs(badge.getTranslationY() - wantTy) >= 0.5f) {
                badge.setTranslationY(wantTy);
            }
        }
        return new float[] { target[0], target[1], Math.max(w, h) };
    }

    private void resolveDockFieldsOnce(View tab) {
        if (dockFieldsChecked || tab == null) return;
        dockFieldsChecked = true;
        try {
            Field iconF = tab.getClass().getField("b");
            Field labelF = tab.getClass().getField("a");
            if (View.class.isAssignableFrom(iconF.getType()) && View.class.isAssignableFrom(labelF.getType())) {
                dockIconGroup = iconF;
                dockLabel = labelF;
            }
        } catch (ReflectiveOperationException ignored) { }
    }

    private View resolveTabLabel(View tab, int unreadId) {
        if (dockLabel != null) {
            try {
                Object val = dockLabel.get(tab);
                if (val instanceof View) return (View) val;
            } catch (ReflectiveOperationException ignored) { }
        }
        if (tab instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) tab;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child instanceof TextView && child.getId() != unreadId && child.getBackground() == null) {
                    return child;
                }
            }
        }
        return null;
    }

    private View resolveTabIconGroup(View tab) {
        if (dockIconGroup != null) {
            try {
                Object val = dockIconGroup.get(tab);
                if (val instanceof View) return (View) val;
            } catch (ReflectiveOperationException ignored) { }
        }
        if (tab instanceof ViewGroup && ((ViewGroup) tab).getChildCount() > 0) {
            View first = ((ViewGroup) tab).getChildAt(0);
            if (!(first instanceof TextView)) return first;
        }
        return null;
    }

    private int currentPagerItem() {
        if (pager == null) return 0;
        try {
            Method m = pager.getClass().getMethod("getCurrentItem");
            Object res = m.invoke(pager);
            return res instanceof Number ? ((Number) res).intValue() : 0;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return 0;
        }
    }

    private boolean holdRelease(LinearLayout row, float slotWidth) {
        long elapsed = SystemClock.uptimeMillis() - releaseStarted;
        try {
            int cur = currentPagerItem();
            if (cur == releaseTab) {
                float targetCenter = row.getLeft() + tabBar.getLeft() + (releaseTab + 0.5f) * slotWidth;
                int widest = 0;
                for (int i = 1; i < row.getChildCount(); i++) {
                    if (row.getChildAt(i).getWidth() > row.getChildAt(widest).getWidth()) widest = i;
                }
                if (widest == releaseTab && Math.abs((left + width / 2f) - targetCenter) <= 0.5f) {
                    releaseTab = -1;
                    return false;
                }
                if (elapsed < 1000L) return true;
            }
        } catch (RuntimeException ignored) { }
        if (elapsed < 1000L) return true;
        releaseTab = -1;
        return false;
    }

    // ==================== touch ====================

    @Override
    public boolean onTouch(View view, MotionEvent event) {
        if (!dropEnabled) return false;
        LinearLayout row = tabsRow(tabBar);
        if (row == null) return false;
        boolean captured = dragging;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                touching = true;
                dragging = false;
                releaseTab = -1;
                downX = event.getX();
                fingerX = downX;
                downTab = tabAt(row, downX);
                lastDragTab = downTab;
                liftTarget = pressLift ? 0.45f : 0f;
                break;
            case MotionEvent.ACTION_MOVE:
                if (!touching) break;
                fingerX = event.getX();
                if (!dragging && dragEnabled && Math.abs(fingerX - downX) > touchSlop) dragging = true;
                if (dragging) {
                    int hovered = tabAt(row, fingerX);
                    if (hovered != lastDragTab && hovered >= 0) {
                        lastDragTab = hovered;
                        if (pressLift) {
                            try { pill.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                        }
                    }
                    liftTarget = 1f;
                    captured = true;
                }
                break;
            case MotionEvent.ACTION_UP:
                if (dragging) {
                    int target = tabAt(row, event.getX());
                    if (target >= 0 && row.getChildAt(target).performClick()) {
                        releaseTab = target;
                        releaseStarted = SystemClock.uptimeMillis();
                        if (pressLift) {
                            try { pill.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                        }
                    }
                } else if (touching) {
                    int target = tabAt(row, event.getX());
                    if (target == downTab && downTab >= 0 && downTab < row.getChildCount()) {
                        if (row.getChildAt(downTab).performClick()) {
                            releaseTab = downTab;
                            releaseStarted = SystemClock.uptimeMillis();
                            if (pressLift) {
                                try { pill.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) { }
                            }
                        }
                        captured = true;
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
        return captured;
    }

    private void applyM3ActivePillLook() {
        boolean dark = ZaloUi.isDarkMode(pill.getContext(), pill);
        drop.setDynamicBackground(false);
        drop.setBlurOnly(true);
        drop.setBlurRadius(0f);
        drop.setLens(0f, 0f, 1.65f, 0f);
        drop.setSaturation(100f);
        drop.setSpecular(0f);
        int pillFill = dark ? 0xFF004A77 : 0xFFC2E7FF;
        int pillStroke = dark ? 0xFF287BB2 : 0xFF8CCBF7;
        drop.setTints(pillFill, pillFill, pillStroke);
        drop.setLensHairline(true);
        drop.setForeground(null);
        GradientDrawable m3Pill = new GradientDrawable();
        m3Pill.setCornerRadius(LiquidGlassNav.dpf(pill, 999f));
        m3Pill.setColor(pillFill);
        m3Pill.setStroke(Math.max(1, LiquidGlassNav.dp(pill, 1)), pillStroke);
        drop.setBackground(m3Pill);
    }

    private void applyLift(float value) {
        if (Math.abs(value - appliedLift) < 0.005f) return;
        appliedLift = value;
        if (LiquidGlassNav.isAndroid18M3Style(pill.getContext())) {
            applyM3ActivePillLook();
            return;
        }
        if (blurMode) {
            LiquidGlassNav.applySoftBlur(drop, false);
            drop.setBlurRadius(Math.max(restBlur, LiquidGlassNav.dpf(pill, 1.8f)) * (1f - 0.40f * value));
            drop.setElevation(0f);
            boolean dark = ZaloUi.isDarkMode(pill.getContext(), pill);
            int softAlpha = Math.round(lerp(restAlpha, liftAlpha, value));
            drop.setTints(
                (softAlpha << 24) | 0x00FFFFFF,
                flatTint,
                dark ? 0x7AFFFFFF : 0x3312243D
            );
            drop.setForeground(LiquidGlassNav.createCrystalRimDrawable(dark, true));
            return;
        }
        drop.setBlurOnly(false);
        drop.setBlurRadius(restBlur * (1f - value));
        drop.setLens(bevel * (1f + 0.25f * value), lerp(refract, liftRefract, value), 1.65f, dispersion * (1f + 0.6f * value));
        drop.setSaturation(155f);
        drop.setSpecular(1.18f);
        int alpha = Math.round(lerp(restAlpha, liftAlpha, value));
        drop.setTints((alpha << 24) | tintRgb, flatTint, hairline);
    }

    private void release() {
        touching = false;
        dragging = false;
        downTab = -1;
        lastDragTab = -1;
        liftTarget = 0f;
    }

    // ==================== helpers ====================

    private int resourceId(String name) {
        Context ctx = pill.getContext();
        int id = ctx.getResources().getIdentifier(name, "id", ctx.getPackageName());
        if (id == 0 && !"com.zing.zalo".equals(ctx.getPackageName())) {
            id = ctx.getResources().getIdentifier(name, "id", "com.zing.zalo");
        }
        return id;
    }

    private static boolean isIconOnlyDock(LinearLayout row) {
        return row != null && row.getChildCount() > 0 && row.getChildAt(0) instanceof ViewGroup;
    }

    private int tabAt(LinearLayout row, float x) {
        float local = x - row.getLeft() - tabBar.getLeft();
        int count = row.getChildCount();
        if (count <= 0) return -1;
        if (isIconOnlyDock(row)) {
            return resolveEqualSlotTabIndex(local, row.getWidth(), count);
        }
        for (int index = 0; index < count; index++) {
            View child = row.getChildAt(index);
            if (local < child.getRight()) return index;
        }
        return count - 1;
    }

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

    /** Lays the active-tab glass drop at its animated rect and draws the breathing unread glow halo. */
    static final class Host extends FrameLayout {
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private RadialGradient unreadGlow;
        private float glowX;
        private float glowY;
        private float glowRadius;
        private int l;
        private int t;
        private int r;
        private int b;

        Host(Context context) {
            super(context);
        }

        void setUnreadGlow(float cx, float cy, float radius) {
            if (cx == glowX && cy == glowY && radius == glowRadius) return;
            glowX = cx;
            glowY = cy;
            glowRadius = radius;
            unreadGlow = radius > 0f
                ? new RadialGradient(
                    cx, cy, radius,
                    new int[] { 0x58FF3B47, 0x20FF3B47, 0x00FF3B47 },
                    new float[] { 0f, 0.52f, 1f },
                    Shader.TileMode.CLAMP)
                : null;
            invalidate();
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            super.dispatchDraw(canvas);
            if (unreadGlow == null) return;
            glowPaint.setShader(unreadGlow);
            boolean animEnabled = true;
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    animEnabled = ValueAnimator.areAnimatorsEnabled();
                }
            } catch (Throwable ignored) { }
            float pulse = unreadPulse();
            float scale = 0.94f + 0.16f * pulse;
            glowPaint.setAlpha(Math.round(70f + 160f * pulse));
            int save = canvas.save();
            canvas.scale(scale, scale, glowX, glowY);
            canvas.drawCircle(glowX, glowY, glowRadius, glowPaint);
            canvas.restoreToCount(save);
            if (animEnabled && isShown() && hasWindowFocus()) {
                postInvalidateDelayed(32L);
            }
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
