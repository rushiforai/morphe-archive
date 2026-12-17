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
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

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
    private static final WeakHashMap<View, Boolean> PENDING_APPLY = new WeakHashMap<View, Boolean>();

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
     * Hooked onto KeyboardHolder.onMeasure(II)V right before super.onMeasure.
     *
     * Strictly READ-ONLY during onMeasure(): checks whether KeyboardHolder's top padding or
     * .keyboard-base-area.keyboard-outline's hardware clip outline needs syncing, and if so,
     * posts a single coalesced Runnable to apply both safely after the layout pass completes.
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

            final int origTop;
            synchronized (ORIG_PADDING_TOP) {
                Integer origTopObj = ORIG_PADDING_TOP.get(keyboardHolder);
                if (origTopObj == null) {
                    origTopObj = keyboardHolder.getPaddingTop();
                    ORIG_PADDING_TOP.put(keyboardHolder, origTopObj);
                }
                origTop = origTopObj;
            }

            int clearanceDp = computeTotalClearanceDp(
                cachedEnabled, cachedTopRadiusDp, cachedAutoClearance, cachedExtraTopDp);
            final int targetTop = origTop + Math.round(dpToPxFloat(ctx, clearanceDp));
            boolean needsPadding = (keyboardHolder.getPaddingTop() != targetTop);

            final boolean enabled = cachedEnabled;
            final int topPx = enabled ? Math.round(dpToPxFloat(ctx, cachedTopRadiusDp)) : 0;
            final int bottomPx = enabled ? Math.round(dpToPxFloat(ctx, cachedBottomRadiusDp)) : 0;
            final boolean shouldClip = enabled && (topPx > 0 || bottomPx > 0);
            boolean needsOutline = needsOutlineSync(outlineContainer, shouldClip, topPx, bottomPx);

            if (!needsPadding && !needsOutline) {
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
                        try {
                            applyOutlineSafely(outlineContainer, shouldClip, topPx, bottomPx);
                        } catch (Throwable ignored) {}
                        try {
                            if (keyboardHolder.getPaddingTop() != targetTop) {
                                keyboardHolder.setPadding(
                                    keyboardHolder.getPaddingLeft(),
                                    targetTop,
                                    keyboardHolder.getPaddingRight(),
                                    keyboardHolder.getPaddingBottom()
                                );
                            }
                        } catch (Throwable ignored) {}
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

    private static void applyOutlineSafely(View outlineContainer, boolean shouldClip, int topPx, int bottomPx) {
        if (outlineContainer == null || METHOD_GET_OUTLINE_PROVIDER == null || METHOD_SET_OUTLINE_PROVIDER == null
            || METHOD_SET_CLIP_TO_OUTLINE == null || METHOD_INVALIDATE_OUTLINE == null) {
            return;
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
                    }
                } else {
                    EncarnianOutlineProvider p = new EncarnianOutlineProvider(true, topPx, bottomPx);
                    METHOD_SET_OUTLINE_PROVIDER.invoke(outlineContainer, p);
                    METHOD_SET_CLIP_TO_OUTLINE.invoke(outlineContainer, Boolean.TRUE);
                    METHOD_INVALIDATE_OUTLINE.invoke(outlineContainer);
                }
            } else if (currentProvider instanceof EncarnianOutlineProvider) {
                METHOD_SET_OUTLINE_PROVIDER.invoke(outlineContainer, ViewOutlineProvider.BACKGROUND);
                METHOD_SET_CLIP_TO_OUTLINE.invoke(outlineContainer, Boolean.FALSE);
                METHOD_INVALIDATE_OUTLINE.invoke(outlineContainer);
            }
        } catch (Throwable ignored) {}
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
    private static View findRoundedOutlineContainer(View view) {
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
