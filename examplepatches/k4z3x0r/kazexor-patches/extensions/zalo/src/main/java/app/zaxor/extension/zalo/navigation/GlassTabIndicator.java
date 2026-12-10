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
    static final int UNREAD_COLOR = 0xFFFF454F;
    static final int UNREAD_DIAMETER_DP = 18;
    static final int UNREAD_TEXT_DP = 10;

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
    private final float refract;
    private final float liftRefract;
    private final float restBlur;
    private final float dispersion;
    private final int tintRgb;
    private final int restAlpha;
    private final int liftAlpha;
    private final int flatTint;
    private final int hairline;
    private boolean blurMode;

    private final int[] tabLocation = new int[2];
    private final int[] iconLocation = new int[2];
    private final int[] hostLocation = new int[2];
    private Field dockIconGroup;
    private Field dockLabel;
    private boolean dockFieldsChecked;
    private GradientDrawable unreadBadgeFill;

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

    private float appliedLift = -1f;

    private GlassTabIndicator(LiquidGlassView pill, ViewGroup tabBar, View pager, int baseColor, boolean dark) {
        this.pill = pill;
        this.tabBar = tabBar;
        this.pager = pager;
        Context ctx = pill.getContext();
        touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
        padX = LiquidGlassNav.dpf(pill, 6f);
        padY = LiquidGlassNav.dpf(pill, 5f);
        liftGrow = LiquidGlassNav.dpf(pill, GROW_DP);
        bevel = LiquidGlassNav.dpf(pill, 10f);
        refract = LiquidGlassNav.dpf(pill, 3f);
        liftRefract = LiquidGlassNav.dpf(pill, 12f);
        restBlur = LiquidGlassNav.dpf(pill, 4f);
        dispersion = 0.12f;
        tintRgb = 0xFFFFFF;
        restAlpha = dark ? 0x30 : 0xA0;
        liftAlpha = dark ? 0x1C : 0x60;
        flatTint = dark ? 0x40FFFFFF : 0xC0FFFFFF;
        hairline = dark ? 0x33FFFFFF : 0x1A000000;
        blurMode = ChatScreenGlass.isSoftBlurEnabled(ctx);

        drop = new LiquidGlassView(ctx);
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
        boolean nowBlur = ChatScreenGlass.isSoftBlurEnabled(pill.getContext());
        if (nowBlur != blurMode) {
            blurMode = nowBlur;
            appliedLift = -1f;
            applyLift(lift);
        }
        setDropEnabled(config.drop);
        setDragEnabled(config.drag);
        setPressLift(config.press);
    }

    void setDropEnabled(boolean enabled) {
        boolean glowActive = UnreadGlow.isEnabled(pill.getContext());
        if (dropEnabled == enabled) {
            host.setVisibility((enabled || glowActive) ? View.VISIBLE : View.GONE);
            return;
        }
        dropEnabled = enabled;
        release();
        drop.setDynamicBackground(enabled);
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
        if (row == null || pill.getVisibility() != View.VISIBLE || host.getHeight() <= 0) return;
        int count = row.getChildCount();
        if (count == 0) return;

        scaleSelectedIcons(row);
        updateDockIcons(row);

        if (!dropEnabled) return;

        float slotWidth = row.getWidth() / (float) count;
        float rowOffset = row.getLeft() + tabBar.getLeft();
        float targetLeft;
        float targetWidth;
        if (dragging) {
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
        float edgeRoom = Math.max(0f, Math.min(left - rowLeft, rowRight - left - width));
        boolean outside = dragging && (fingerX < rowLeft || fingerX > rowRight);
        float stretchAmount = outside ? 0f : Math.min(stretch(width, travel), LiquidGlassNav.dpf(pill, 4f));
        float grow = outside ? 0f : Math.min(growth(lift, liftGrow), LiquidGlassNav.dpf(pill, 1.25f));
        float totalExpand = grow * 2f + stretchAmount;
        if (totalExpand > 0f) {
            float scale = Math.min(1f, (edgeRoom * 2f) / totalExpand);
            stretchAmount *= scale;
            grow *= scale;
        }

        float l = left + padX - stretchAmount / 2f - grow;
        float r = left + width - padX + stretchAmount / 2f + grow;
        float squeezeAmount = squeeze(padY, stretchAmount);
        float t = padY + squeezeAmount - grow * 0.8f;
        float b = host.getHeight() - padY - squeezeAmount + grow * 0.8f;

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
            if (Math.abs(cur - 1.25f) > 0.005f) {
                float next = cur < 1.01f ? 1.12f : (cur + (1.25f - cur) * 0.36f);
                if (Math.abs(next - 1.25f) < 0.008f) next = 1.25f;
                icon.setScaleX(next);
                icon.setScaleY(next);
                if (next < 1.25f) pill.postInvalidateOnAnimation();
            }
        }
    }

    /**
     * Minimalist iOS 26 icon-only dock: smoothly hides labels under tab icons, centers icons in
     * equal-width slots, and styles the Messages tab circular red unread pill + glowing halo.
     */
    private void updateDockIcons(LinearLayout row) {
        Context ctx = pill.getContext();
        boolean dark = ZaloUi.isDarkMode(ctx, pill);
        int iconTint = dark ? Color.WHITE : Color.BLACK;
        int msgTabId = resourceId("maintab_message");
        int unreadId = resourceId("numnotification");
        int iconId = resourceId("icon");

        row.setClipChildren(false);
        row.getLocationInWindow(hostLocation);
        int rowLeftWin = hostLocation[0];
        int count = row.getChildCount();
        View unreadView = null;

        for (int i = 0; i < count; i++) {
            View tab = row.getChildAt(i);
            if (tab instanceof ViewGroup) {
                ((ViewGroup) tab).setClipChildren(false);
            }
            resolveDockFieldsOnce(tab);
            View label = resolveTabLabel(tab, unreadId);
            if (label != null) {
                if (label.getAlpha() != 0f) label.setAlpha(0f);
                label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
            View iconGroup = resolveTabIconGroup(tab);
            View icon = iconId != 0 ? tab.findViewById(iconId) : null;
            if (blurMode && icon instanceof ImageView) {
                ImageView iv = (ImageView) icon;
                ColorStateList cur = iv.getImageTintList();
                if (cur == null || cur.getDefaultColor() != iconTint) {
                    iv.setImageTintList(ColorStateList.valueOf(iconTint));
                }
            }
            if (iconGroup != null && icon != null && icon.getHeight() > 0 && tab.getHeight() > 0) {
                tab.getLocationInWindow(tabLocation);
                icon.getLocationInWindow(iconLocation);
                float slotCenterX = rowLeftWin + ((i + 0.5f) * row.getWidth()) / count;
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
            if (msgTabId != 0 && tab.getId() == msgTabId && unreadId != 0) {
                unreadView = tab.findViewById(unreadId);
            }
        }

        if (unreadView == null || !unreadView.isShown() || unreadView.getWidth() <= 0
                || !(unreadView instanceof TextView)
                || TextUtils.isEmpty(((TextView) unreadView).getText())) {
            host.setUnreadGlow(0f, 0f, 0f);
            return;
        }

        TextView badge = (TextView) unreadView;
        if (unreadBadgeFill == null || badge.getBackground() != unreadBadgeFill) {
            int pl = badge.getPaddingLeft();
            int pt = badge.getPaddingTop();
            int pr = badge.getPaddingRight();
            int pb = badge.getPaddingBottom();
            unreadBadgeFill = new GradientDrawable();
            unreadBadgeFill.setColor(UNREAD_COLOR);
            unreadBadgeFill.setShape(GradientDrawable.OVAL);
            unreadBadgeFill.setStroke(Math.max(1, Math.round(LiquidGlassNav.dpf(pill, 0.75f))), 0x66FFFFFF);
            badge.setBackground(unreadBadgeFill);
            badge.setPadding(pl, pt, pr, pb);
        }
        int diameter = Math.round(LiquidGlassNav.dpf(pill, UNREAD_DIAMETER_DP));
        ViewGroup.LayoutParams blp = badge.getLayoutParams();
        if (blp != null && (blp.width != diameter || blp.height != diameter)) {
            blp.width = diameter;
            blp.height = diameter;
            badge.setLayoutParams(blp);
        }
        float textPx = LiquidGlassNav.dpf(pill, UNREAD_TEXT_DP);
        String text = badge.getText().toString();
        if (text.length() > 2) {
            Paint measure = new Paint(badge.getPaint());
            measure.setTextSize(textPx);
            float measured = measure.measureText(text);
            if (measured > diameter - 2f) {
                textPx *= (diameter - 2f) / measured;
            }
        }
        if (badge.getTextSize() != textPx) {
            badge.setTextSize(TypedValue.COMPLEX_UNIT_PX, textPx);
            badge.setGravity(Gravity.CENTER);
            badge.setIncludeFontPadding(false);
            badge.setPadding(0, 0, 0, 0);
        }

        if (UnreadGlow.isEnabled(ctx)) {
            host.getLocationInWindow(hostLocation);
            badge.getLocationInWindow(iconLocation);
            float cx = (iconLocation[0] - hostLocation[0]) + badge.getWidth() / 2f;
            float cy = (iconLocation[1] - hostLocation[1]) + badge.getHeight() / 2f;
            float radius = Math.max(badge.getWidth(), badge.getHeight()) * 1.1f;
            host.setUnreadGlow(cx, cy, radius);
        } else {
            host.setUnreadGlow(0f, 0f, 0f);
        }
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
                if (child instanceof TextView && child.getId() != unreadId) {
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

    private void applyLift(float value) {
        if (Math.abs(value - appliedLift) < 0.005f) return;
        appliedLift = value;
        if (blurMode) {
            LiquidGlassNav.applySoftBlur(drop, false);
            drop.setElevation(LiquidGlassNav.dpf(pill, 3f));
            boolean dark = ZaloUi.isDarkMode(pill.getContext(), pill);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                drop.setOutlineAmbientShadowColor(dark ? 0x80000000 : 0x40334458);
                drop.setOutlineSpotShadowColor(dark ? 0xB0000000 : 0x60334458);
            }
            drop.setTints(
                dark ? 0xFA345A78 : 0xFFF0F8FF,
                dark ? 0xFF345A78 : 0xFFF0F8FF,
                dark ? 0x50C6E5FF : 0x80FFFFFF
            );
            return;
        }
        drop.setBlurOnly(false);
        drop.setBlurRadius(restBlur * (1f - value));
        drop.setLens(bevel * (1f + 0.3f * value), lerp(refract, liftRefract, value), 1.2f, dispersion * (1f + 1.5f * value));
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
        return ctx.getResources().getIdentifier(name, "id", ctx.getPackageName());
    }

    private int tabAt(LinearLayout row, float x) {
        float local = x - row.getLeft() - tabBar.getLeft();
        int count = row.getChildCount();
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
                    new int[] { 0x81FF404F, 0x36FF404F, 0x00FF404F },
                    new float[] { 0f, 0.48f, 1f },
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
            float scale = 0.9f + 0.3f * pulse;
            glowPaint.setAlpha(Math.round(34f + 221f * pulse));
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
