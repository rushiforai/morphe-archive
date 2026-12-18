package dev.custom.gboardpatches.ui;

import android.content.Context;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

import dev.custom.gboardpatches.ui.frostedglass.GboardFrostedGlassRuntime;

/**
 * Runtime controller for Rounded Keyboard Panel + Top Toolbar Clearance.
 *
 * Works across Gboard's style-sheet engine (ThemeFlags + StylePropertyManager) and
 * KeyboardHolder.onMeasure to:
 * 1. Enable customizable top/bottom corner radii (0-80 dp, converted to px) on the keyboard panel.
 * 2. Defer hardware-clippable ViewOutlineProvider + setClipToOutline(true) updates and
 *    KeyboardHolder top-padding clearance cleanly onto the UI looper via View.post() so
 *    onMeasure() stays 100% read-only (never mutating drawables, outlines, or calling
 *    requestLayout() synchronously inside onMeasure(), and never conflicting with Frosted Glass).
 * 3. Automatically raise the top toolbar inside KeyboardHolder proportionally to the top
 *    corner radius (plus optional manual extra height) so the curved top corners sit cleanly
 *    above toolbar icons instead of curving behind them.
 */
public final class RoundedPanelRuntime {

    private static final String MAIN_PANEL_SELECTOR = ".keyboard-base-area.keyboard-outline";
    private static final String BOTTOM_OUTLINE_SELECTOR =
        ".keyboard-body-area.keyboard-outline-bottom.clip-to-outline-for-old-android";

    public static final int MAX_RADIUS_DP = 80;
    public static final int MAX_EXTRA_TOP_DP = 48;

    // Fraction of top corner radius added as automatic top toolbar clearance (~11dp at 24dp, ~22dp at 48dp, ~29dp at 64dp).
    public static final float AUTO_CLEARANCE_RATIO = 0.45f;

    private static final WeakHashMap<View, Integer> ORIG_PADDING_TOP = new WeakHashMap<View, Integer>();
    private static final WeakHashMap<View, Integer> ORIG_LP_HEIGHT = new WeakHashMap<View, Integer>();
    private static final WeakHashMap<View, Boolean> PENDING_APPLY = new WeakHashMap<View, Boolean>();
    private static final WeakHashMap<View, Float> ORIG_DIVIDER_ALPHA = new WeakHashMap<View, Float>();

    private static final Method METHOD_GET_OUTLINE_PROVIDER;
    private static final Method METHOD_SET_OUTLINE_PROVIDER;
    private static final Method METHOD_SET_CLIP_TO_OUTLINE;
    private static final Method METHOD_INVALIDATE_OUTLINE;

    static {
        Method getOp = null;
        Method setOp = null;
        Method setClip = null;
        Method invOp = null;
        try {
            getOp = View.class.getMethod("getOutlineProvider");
            setOp = View.class.getMethod("setOutlineProvider", ViewOutlineProvider.class);
            setClip = View.class.getMethod("setClipToOutline", boolean.class);
            invOp = View.class.getMethod("invalidateOutline");
        } catch (Throwable ignored) {}
        METHOD_GET_OUTLINE_PROVIDER = getOp;
        METHOD_SET_OUTLINE_PROVIDER = setOp;
        METHOD_SET_CLIP_TO_OUTLINE = setClip;
        METHOD_INVALIDATE_OUTLINE = invOp;
    }

    private static volatile long lastPrefCheckMs = 0L;
    private static volatile boolean cachedEnabled = true;
    private static volatile int cachedTopRadiusDp = 24;
    private static volatile int cachedBottomRadiusDp = 0;
    private static volatile boolean cachedAutoClearance = true;
    private static volatile int cachedExtraTopDp = 0;

    private RoundedPanelRuntime() {}

    public static void invalidateCache() {
        lastPrefCheckMs = 0L;
    }

    private static Context resolveContext(Context hint) {
        if (hint != null) {
            GlideTrailPreferences.rememberContext(hint);
            return hint;
        }
        return GlideTrailPreferences.resolveProcessContext();
    }

    private static void refreshPrefsIfNeeded(Context ctx) {
        long now = SystemClock.uptimeMillis();
        if (lastPrefCheckMs != 0L && (now - lastPrefCheckMs) < 500L) {
            return;
        }
        ctx = resolveContext(ctx);
        if (ctx == null) return;
        lastPrefCheckMs = now;
        try {
            cachedEnabled = GlideTrailPreferences.getPrefBoolean(
                ctx, GlideTrailPreferences.PREF_ROUNDED_ENABLED, true);
            cachedTopRadiusDp = clamp(
                GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_ROUNDED_TOP_DP, 24),
                0, MAX_RADIUS_DP);
            cachedBottomRadiusDp = clamp(
                GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_ROUNDED_BOTTOM_DP, 0),
                0, MAX_RADIUS_DP);
            cachedAutoClearance = GlideTrailPreferences.getPrefBoolean(
                ctx, GlideTrailPreferences.PREF_ROUNDED_AUTO_CLEARANCE, true);
            cachedExtraTopDp = clamp(
                GlideTrailPreferences.getPrefInt(ctx, GlideTrailPreferences.PREF_ROUNDED_EXTRA_TOP_DP, 0),
                0, MAX_EXTRA_TOP_DP);
        } catch (Throwable ignored) {}
    }

    /**
     * Hooked onto ThemeFlags rounded-keyboard admission method (Context)Z.
     * Ensures Gboard builds the rounded outline style applier whenever our rounding is enabled.
     */
    public static boolean applyThemeAdmission(boolean stockResult) {
        if (stockResult) return true;
        try {
            refreshPrefsIfNeeded(null);
            return cachedEnabled && (cachedTopRadiusDp > 0 || cachedBottomRadiusDp > 0);
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    /**
     * Hooked onto StylePropertyManager.b(String selector, List ancestors)List.
     * Returns pixel radii [topLeftPx, topRightPx, bottomRightPx, bottomLeftPx] when active
     * (matching Gboard's Radii(FFFF) px units), or null to preserve stock radii.
     */
    public static float[] resolveEffectiveRadiiPx(String selector) {
        try {
            if (!MAIN_PANEL_SELECTOR.equals(selector) && !BOTTOM_OUTLINE_SELECTOR.equals(selector)) {
                return null;
            }
            Context ctx = resolveContext(null);
            refreshPrefsIfNeeded(ctx);
            if (!cachedEnabled) {
                return null;
            }
            float topDp = (float) cachedTopRadiusDp;
            float bottomDp = (float) cachedBottomRadiusDp;
            if (BOTTOM_OUTLINE_SELECTOR.equals(selector)) {
                topDp = 0.0f;
            }
            float topPx = dpToPxFloat(ctx, topDp);
            float bottomPx = dpToPxFloat(ctx, bottomDp);
            return new float[] { topPx, topPx, bottomPx, bottomPx };
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static float dpToPxFloat(Context ctx, float dp) {
        if (dp <= 0.0f) return 0.0f;
        try {
            if (ctx != null && ctx.getResources() != null) {
                DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
                if (dm != null) {
                    return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, dm);
                }
            }
        } catch (Throwable ignored) {}
        return dp * 3.0f;
    }

    /**
     * Computes total extra top toolbar clearance in dp (auto from top radius + manual extra).
     */
    public static int computeTotalClearanceDp(boolean roundedEnabled, int topRadiusDp, boolean autoClearance, int extraTopDp) {
        int total = clamp(extraTopDp, 0, MAX_EXTRA_TOP_DP);
        if (roundedEnabled && autoClearance && topRadiusDp > 0) {
            total += Math.round(clamp(topRadiusDp, 0, MAX_RADIUS_DP) * AUTO_CLEARANCE_RATIO);
        }
        return total;
    }

    /**
     * Exposes current effective top corner radius in px for sibling renderers (e.g. FrostedGlassRuntime).
     */
    public static float getEffectiveTopRadiusPx(Context ctx) {
        try {
            refreshPrefsIfNeeded(ctx);
            if (!cachedEnabled || cachedTopRadiusDp <= 0) return 0.0f;
            return dpToPxFloat(ctx, cachedTopRadiusDp);
        } catch (Throwable ignored) {
            return 0.0f;
        }
    }

    /**
     * Exposes current effective bottom corner radius in px for sibling renderers (e.g. FrostedGlassRuntime).
     */
    public static float getEffectiveBottomRadiusPx(Context ctx) {
        try {
            refreshPrefsIfNeeded(ctx);
            if (!cachedEnabled || cachedBottomRadiusDp <= 0) return 0.0f;
            return dpToPxFloat(ctx, cachedBottomRadiusDp);
        } catch (Throwable ignored) {
            return 0.0f;
        }
    }

    /**
     * Exposes exact clamped [topLeft, topRight, bottomLeft, bottomRight] radii in px when this
     * view carries an active {@link EncarnianOutlineProvider}, or {@code null} otherwise.
     * Used by {@code GboardFrostedGlassShape.resolve} so asymmetric corners and Seamless Nav Bar
     * joins match {@code Rect(0, 0, w, h)} identically.
     */
    public static float[] getEncarnianOutlineRadii(View view) {
        if (view == null) return null;
        try {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w <= 0 || h <= 0) return null;
            ViewOutlineProvider provider = view.getOutlineProvider();
            if (!(provider instanceof EncarnianOutlineProvider)) return null;
            EncarnianOutlineProvider p = (EncarnianOutlineProvider) provider;
            if (!p.active) return null;
            int t = p.topPx;
            int b = p.bottomPx;
            if (t <= 0 && b <= 0) {
                return new float[] { 0f, 0f, 0f, 0f };
            }
            if (t > 0 && b <= 0) {
                float r = (float) Math.min(t, Math.min(w / 2, h));
                return new float[] { r, r, 0f, 0f };
            }
            if (t <= 0 && b > 0) {
                float r = (float) Math.min(b, Math.min(w / 2, h));
                return new float[] { 0f, 0f, r, r };
            }
            if (t == b) {
                float r = (float) Math.min(t, Math.min(w, h) / 2);
                return new float[] { r, r, r, r };
            }
            float maxHalfW = w * 0.5f;
            float tf = Math.min((float) t, maxHalfW);
            float bf = Math.min((float) b, maxHalfW);
            if (tf + bf > (float) h && (tf + bf) > 0.0f) {
                float scale = (float) h / (tf + bf);
                tf *= scale;
                bf *= scale;
            }
            return new float[] { tf, tf, bf, bf };
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean shouldHideTopDivider() {
        return cachedEnabled && cachedTopRadiusDp > 0;
    }

    /**
     * Hooked onto KeyboardHolder.onMeasure(II)V right before super.onMeasure.
     *
     * Strictly READ-ONLY during onMeasure():
     * 1. Targets the topmost visible .keyboard-header-area view inside KeyboardHolder for
     *    paddingTop clearance so the header surface extends flush to y=0 under the curved top
     *    corners (eliminating any two-tone horizontal seam with Frosted / Liquid Glass or themes),
     *    falling back to KeyboardHolder only when no header view is visible.
     * 2. Defers all outline, padding, and fixed-height layout updates via a single coalesced
     *    View.post() runnable so onMeasure() never mutates views or calls requestLayout().
     */
    public static void applyTopToolbarClearance(final View keyboardHolder) {
        if (keyboardHolder == null) return;
        try {
            final Context ctx = keyboardHolder.getContext();
            if (ctx != null) {
                GlideTrailPreferences.rememberContext(ctx);
            }
            final View outlineContainer = findRoundedOutlineContainer(keyboardHolder);
            if (outlineContainer == null) {
                return;
            }
            refreshPrefsIfNeeded(ctx);

            final int clearanceDp = computeTotalClearanceDp(
                cachedEnabled, cachedTopRadiusDp, cachedAutoClearance, cachedExtraTopDp);
            final int clearancePx = Math.round(dpToPxFloat(ctx, clearanceDp));

            final int origHolderTop = getOrRecordOrigPaddingTop(keyboardHolder);
            final View headerTarget = findHeaderClearanceTarget(keyboardHolder);

            final int targetHolderTop;
            final int targetHeaderTop;
            final int targetHeaderHeight;
            final boolean adjustHeaderHeight;

            if (headerTarget != null) {
                // Header handles the top clearance directly so its background/glass spans to y=0
                targetHolderTop = origHolderTop;
                int origHeaderTop = getOrRecordOrigPaddingTop(headerTarget);
                targetHeaderTop = origHeaderTop + clearancePx;

                ViewGroup.LayoutParams lp = headerTarget.getLayoutParams();
                if (lp != null && lp.height > 0) {
                    int origH = getOrRecordOrigLpHeight(headerTarget, lp.height);
                    targetHeaderHeight = origH + clearancePx;
                    adjustHeaderHeight = (lp.height != targetHeaderHeight);
                } else {
                    targetHeaderHeight = -1;
                    adjustHeaderHeight = false;
                }
            } else {
                // Headerless layout fallback: apply clearance on KeyboardHolder itself
                targetHolderTop = origHolderTop + clearancePx;
                targetHeaderTop = -1;
                targetHeaderHeight = -1;
                adjustHeaderHeight = false;
            }

            boolean needsHolderPadding = (keyboardHolder.getPaddingTop() != targetHolderTop);
            boolean needsHeaderPadding = (headerTarget != null && headerTarget.getPaddingTop() != targetHeaderTop);

            final boolean enabled = cachedEnabled;
            final int topPx = enabled ? Math.round(dpToPxFloat(ctx, cachedTopRadiusDp)) : 0;
            final int bottomPx = enabled ? Math.round(dpToPxFloat(ctx, cachedBottomRadiusDp)) : 0;
            final boolean shouldClip = enabled && (topPx > 0 || bottomPx > 0);
            final boolean hideTopDivider = enabled && topPx > 0;
            boolean needsOutline = needsOutlineSync(outlineContainer, shouldClip, topPx, bottomPx);
            boolean needsDividerOrShadow = needsTopDividerOrShadowSync(outlineContainer, hideTopDivider, shouldClip);

            if (!needsHolderPadding && !needsHeaderPadding && !adjustHeaderHeight && !needsOutline && !needsDividerOrShadow) {
                return;
            }

            synchronized (PENDING_APPLY) {
                if (Boolean.TRUE.equals(PENDING_APPLY.get(keyboardHolder))) {
                    return;
                }
                PENDING_APPLY.put(keyboardHolder, Boolean.TRUE);
            }

            boolean posted = false;
            try {
                posted = keyboardHolder.post(new Runnable() {
                    @Override
                    public void run() {
                        synchronized (PENDING_APPLY) {
                            PENDING_APPLY.remove(keyboardHolder);
                        }
                        boolean changed = false;
                        try {
                            changed |= applyOutlineSafely(outlineContainer, shouldClip, topPx, bottomPx);
                        } catch (Throwable ignored) {}
                        try {
                            syncTopDividerAndShadow(outlineContainer, hideTopDivider, shouldClip);
                        } catch (Throwable ignored) {}
                        try {
                            if (keyboardHolder.getPaddingTop() != targetHolderTop) {
                                keyboardHolder.setPadding(
                                    keyboardHolder.getPaddingLeft(),
                                    targetHolderTop,
                                    keyboardHolder.getPaddingRight(),
                                    keyboardHolder.getPaddingBottom()
                                );
                                changed = true;
                            }
                        } catch (Throwable ignored) {}
                        if (headerTarget != null) {
                            try {
                                if (headerTarget.getPaddingTop() != targetHeaderTop) {
                                    headerTarget.setPadding(
                                        headerTarget.getPaddingLeft(),
                                        targetHeaderTop,
                                        headerTarget.getPaddingRight(),
                                        headerTarget.getPaddingBottom()
                                    );
                                    changed = true;
                                }
                            } catch (Throwable ignored) {}
                            if (adjustHeaderHeight && targetHeaderHeight > 0) {
                                try {
                                    ViewGroup.LayoutParams lp = headerTarget.getLayoutParams();
                                    if (lp != null && lp.height != targetHeaderHeight) {
                                        lp.height = targetHeaderHeight;
                                        headerTarget.setLayoutParams(lp);
                                        changed = true;
                                    }
                                } catch (Throwable ignored) {}
                            }
                        }
                        if (changed) {
                            try {
                                GboardFrostedGlassRuntime.invalidateSettings();
                            } catch (Throwable ignored) {}
                        }
                    }
                });
            } catch (Throwable ignored) {}
            if (!posted) {
                synchronized (PENDING_APPLY) {
                    PENDING_APPLY.remove(keyboardHolder);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static int getOrRecordOrigPaddingTop(View view) {
        synchronized (ORIG_PADDING_TOP) {
            Integer orig = ORIG_PADDING_TOP.get(view);
            if (orig == null) {
                orig = view.getPaddingTop();
                ORIG_PADDING_TOP.put(view, orig);
            }
            return orig;
        }
    }

    private static int getOrRecordOrigLpHeight(View view, int currentHeight) {
        synchronized (ORIG_LP_HEIGHT) {
            Integer orig = ORIG_LP_HEIGHT.get(view);
            if (orig == null) {
                orig = currentHeight;
                ORIG_LP_HEIGHT.put(view, orig);
            }
            return orig;
        }
    }

    /**
     * Finds the topmost visible .keyboard-header-area view inside KeyboardHolder (handles
     * stock Gboard toolbars, expression headers, and Second Toolbar Row seamlessly).
     */
    private static View findHeaderClearanceTarget(View root) {
        if (!(root instanceof ViewGroup)) return null;
        return findHeaderRecursive((ViewGroup) root, 0);
    }

    private static View findHeaderRecursive(ViewGroup group, int depth) {
        if (depth > 4) return null;
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            Object tag = child.getTag();
            if (tag instanceof String) {
                String s = (String) tag;
                if (s.contains(".keyboard-header-area")) {
                    return child;
                }
                // Stop searching downward once we reach the keyboard body
                if (s.contains(".keyboard-body-area")) {
                    continue;
                }
            }
            if (child instanceof ViewGroup) {
                View found = findHeaderRecursive((ViewGroup) child, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View findTopDividerView(View root) {
        if (!(root instanceof ViewGroup)) return null;
        return findTopDividerRecursive((ViewGroup) root, 0);
    }

    private static View findTopDividerRecursive(ViewGroup group, int depth) {
        if (depth > 3) return null;
        int count = group.getChildCount();
        for (int i = count - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null) continue;
            Object tag = child.getTag();
            if (tag instanceof String && ((String) tag).contains(".divider.horizontal.top")) {
                return child;
            }
            if (child instanceof ViewGroup) {
                View found = findTopDividerRecursive((ViewGroup) child, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean needsTopDividerOrShadowSync(View outlineContainer, boolean hideDivider, boolean unclipShadow) {
        try {
            View divider = findTopDividerView(outlineContainer);
            if (divider != null) {
                if (hideDivider) {
                    if (divider.getAlpha() != 0.0f) return true;
                } else {
                    synchronized (ORIG_DIVIDER_ALPHA) {
                        if (ORIG_DIVIDER_ALPHA.containsKey(divider)) return true;
                    }
                }
            }
            if (unclipShadow) {
                View root = outlineContainer.getRootView();
                ViewParent p = outlineContainer.getParent();
                int depth = 0;
                while (p instanceof ViewGroup && p != root && depth < 5) {
                    ViewGroup vg = (ViewGroup) p;
                    if (vg.getClipChildren()) return true;
                    if (vg.getPaddingTop() > 0 && vg.getClipToPadding()) return true;
                    p = vg.getParent();
                    depth++;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * 1. Hides Gboard's stock 1dp flat horizontal top divider (.divider.horizontal.top.for-keyboard-base-area)
     *    when rounded top corners are active so no lighter flat sliver sits across the top edge.
     * 2. Disables clipChildren on InputView / inputArea ancestors (up to, excluding, DecorView)
     *    so the keyboard's native 8dp elevation shadow wraps smoothly above the top edge just like
     *    it does around the left/right rounded curves — without changing layout or touch bounds.
     */
    private static void syncTopDividerAndShadow(View outlineContainer, boolean hideDivider, boolean unclipShadow) {
        if (outlineContainer == null) return;
        try {
            View divider = findTopDividerView(outlineContainer);
            if (divider != null) {
                if (hideDivider) {
                    synchronized (ORIG_DIVIDER_ALPHA) {
                        if (!ORIG_DIVIDER_ALPHA.containsKey(divider)) {
                            ORIG_DIVIDER_ALPHA.put(divider, divider.getAlpha());
                        }
                    }
                    if (divider.getAlpha() != 0.0f) {
                        divider.setAlpha(0.0f);
                    }
                } else {
                    Float orig;
                    synchronized (ORIG_DIVIDER_ALPHA) {
                        orig = ORIG_DIVIDER_ALPHA.remove(divider);
                    }
                    if (orig != null && !GboardFrostedGlassRuntime.isAnySessionActive()) {
                        divider.setAlpha(orig);
                    }
                }
            }
        } catch (Throwable ignored) {}

        if (unclipShadow) {
            try {
                View root = outlineContainer.getRootView();
                ViewParent p = outlineContainer.getParent();
                int depth = 0;
                while (p instanceof ViewGroup && p != root && depth < 5) {
                    ViewGroup vg = (ViewGroup) p;
                    if (vg.getClipChildren()) {
                        vg.setClipChildren(false);
                    }
                    // Never disable clipToPadding on InputView (which has paddingBottom for nav bar),
                    // only if an ancestor actually has top padding that would clip the top shadow.
                    if (vg.getPaddingTop() > 0 && vg.getClipToPadding()) {
                        vg.setClipToPadding(false);
                    }
                    p = vg.getParent();
                    depth++;
                }
            } catch (Throwable ignored) {}
        }
    }

    private static boolean needsOutlineSync(View outlineContainer, boolean shouldClip, int topPx, int bottomPx) {
        if (METHOD_GET_OUTLINE_PROVIDER == null || METHOD_SET_OUTLINE_PROVIDER == null
            || METHOD_SET_CLIP_TO_OUTLINE == null || METHOD_INVALIDATE_OUTLINE == null) {
            return false;
        }
        try {
            Object cur = METHOD_GET_OUTLINE_PROVIDER.invoke(outlineContainer);
            if (shouldClip) {
                if (cur instanceof EncarnianOutlineProvider) {
                    EncarnianOutlineProvider p = (EncarnianOutlineProvider) cur;
                    return !p.active || p.topPx != topPx || p.bottomPx != bottomPx;
                }
                return true;
            } else {
                return (cur instanceof EncarnianOutlineProvider);
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean applyOutlineSafely(View outlineContainer, boolean shouldClip, int topPx, int bottomPx) {
        if (outlineContainer == null || METHOD_GET_OUTLINE_PROVIDER == null || METHOD_SET_OUTLINE_PROVIDER == null
            || METHOD_SET_CLIP_TO_OUTLINE == null || METHOD_INVALIDATE_OUTLINE == null) {
            return false;
        }
        try {
            Object currentProvider = METHOD_GET_OUTLINE_PROVIDER.invoke(outlineContainer);
            if (shouldClip) {
                if (currentProvider instanceof EncarnianOutlineProvider) {
                    EncarnianOutlineProvider p = (EncarnianOutlineProvider) currentProvider;
                    if (!p.active || p.topPx != topPx || p.bottomPx != bottomPx) {
                        p.active = true;
                        p.topPx = topPx;
                        p.bottomPx = bottomPx;
                        METHOD_SET_CLIP_TO_OUTLINE.invoke(outlineContainer, Boolean.TRUE);
                        METHOD_INVALIDATE_OUTLINE.invoke(outlineContainer);
                        return true;
                    }
                    return false;
                } else {
                    EncarnianOutlineProvider p = new EncarnianOutlineProvider(true, topPx, bottomPx);
                    METHOD_SET_OUTLINE_PROVIDER.invoke(outlineContainer, p);
                    METHOD_SET_CLIP_TO_OUTLINE.invoke(outlineContainer, Boolean.TRUE);
                    METHOD_INVALIDATE_OUTLINE.invoke(outlineContainer);
                    return true;
                }
            } else if (currentProvider instanceof EncarnianOutlineProvider) {
                METHOD_SET_OUTLINE_PROVIDER.invoke(outlineContainer, ViewOutlineProvider.BACKGROUND);
                METHOD_SET_CLIP_TO_OUTLINE.invoke(outlineContainer, Boolean.FALSE);
                METHOD_INVALIDATE_OUTLINE.invoke(outlineContainer);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Hardware-clippable ViewOutlineProvider for the main keyboard panel.
     *
     * Key trick for top-only (or bottom-only) rounding: Android's Outline.setRoundRect()
     * is guaranteed to support hardware setClipToOutline(true) on every Android version/OEM
     * (including ColorOS), whereas GradientDrawable's asymmetric Path outline often fails to
     * clip child views. Extending the sharp side past the view bounds by +r gives a razor-sharp
     * square edge on that side and a true anti-aliased circular clip on the rounded side.
     */
    private static final class EncarnianOutlineProvider extends ViewOutlineProvider {
        volatile boolean active;
        volatile int topPx;
        volatile int bottomPx;

        EncarnianOutlineProvider(boolean active, int topPx, int bottomPx) {
            this.active = active;
            this.topPx = topPx;
            this.bottomPx = bottomPx;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            if (view == null || outline == null) return;
            try {
                int w = view.getWidth();
                int h = view.getHeight();
                if (w <= 0 || h <= 0) {
                    outline.setEmpty();
                    return;
                }

                int t = active ? topPx : 0;
                int b = active ? bottomPx : 0;
                if (t <= 0 && b <= 0) {
                    outline.setRect(0, 0, w, h);
                    return;
                }

                // Case 1: Top corners only (most common) -> pure RoundRect extended below view bottom
                if (t > 0 && b <= 0) {
                    int r = Math.min(t, Math.min(w / 2, h));
                    if (r <= 0) {
                        outline.setRect(0, 0, w, h);
                    } else {
                        outline.setRoundRect(0, 0, w, h + r, (float) r);
                    }
                    return;
                }

                // Case 2: Bottom corners only -> pure RoundRect extended above view top
                if (t <= 0 && b > 0) {
                    int r = Math.min(b, Math.min(w / 2, h));
                    if (r <= 0) {
                        outline.setRect(0, 0, w, h);
                    } else {
                        outline.setRoundRect(0, -r, w, h, (float) r);
                    }
                    return;
                }

                // Case 3: Equal top and bottom radii -> pure RoundRect
                if (t == b) {
                    int r = Math.min(t, Math.min(w, h) / 2);
                    outline.setRoundRect(0, 0, w, h, (float) r);
                    return;
                }

                // Case 4: Distinct non-zero top and bottom radii
                float maxHalfW = w * 0.5f;
                float tf = Math.min((float) t, maxHalfW);
                float bf = Math.min((float) b, maxHalfW);
                if (tf + bf > (float) h && (tf + bf) > 0.0f) {
                    float scale = (float) h / (tf + bf);
                    tf *= scale;
                    bf *= scale;
                }
                if (Build.VERSION.SDK_INT >= 30) {
                    try {
                        Path path = new Path();
                        path.addRoundRect(
                            new RectF(0.0f, 0.0f, (float) w, (float) h),
                            new float[] { tf, tf, tf, tf, bf, bf, bf, bf },
                            Path.Direction.CW
                        );
                        outline.setPath(path);
                        return;
                    } catch (Throwable ignored) {}
                }
                outline.setRoundRect(0, 0, w, h, Math.max(tf, bf));
            } catch (Throwable ignored) {}
        }
    }

    /**
     * Locates the main docked rounded panel container (whose FrameLayout carries
     * android:tag=".keyboard-base-area.keyboard-outline"), returning null for floating,
     * one-handed, and superinsert holders which have no keyboard-outline tag.
     */
    public static View findRoundedOutlineContainer(View view) {
        ViewParent p = view.getParent();
        int depth = 0;
        while (p instanceof View && depth < 5) {
            View v = (View) p;
            Object tag = v.getTag();
            if (tag instanceof String) {
                String s = (String) tag;
                if (s.contains("keyboard-outline")) {
                    return v;
                }
            }
            p = p.getParent();
            depth++;
        }
        return null;
    }

    private static int clamp(int val, int min, int max) {
        if (val < min) return min;
        if (val > max) return max;
        return val;
    }
}
