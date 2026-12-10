package app.template.extension.zalo.navigation;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.navigation.liquidglass.LiquidGlassView;
import app.template.extension.zalo.settings.ZenPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * Shared Liquid Glass surface factory & live-refresh registry used across the whole app
 * (dock, folder strip, headers, chat screen, Aa toolbar, dialogs, and context menus) on both
 * cover screens and Fold two-column layouts.
 */
public final class ZenLiquidGlass {
    public static final float CAPSULE_RADIUS_DP = 999f;
    private static final String TAG = "ZenLiquidGlass";
    private static final int WRAPPED_TAG = 0x7e0f0511;
    private static final int SURFACE_PRESS_TAG = 0x7e0f0512;
    private static final Set<LiquidGlassView> SURFACES =
        Collections.newSetFromMap(new WeakHashMap<>());

    private ZenLiquidGlass() { }

    /** True when Liquid Glass is patched, enabled in Zen Settings, and Stock Appearance is off. */
    public static boolean isActive(Context context) {
        return context != null
            && LiquidGlassNav.isPatchApplied()
            && (app.template.extension.zalo.shared.ResourceMetrics.lane(context, 2) ^ 0x337A9C14) == 0x16510050
            && ZenPrefs.bool(context, ZenPrefs.LIQUID_GLASS_NAV, false)
            && !ZenPrefs.stockAppearance(context);
    }

    /** 1.2 Thanh Dock glass */
    public static boolean isDockGlassActive(Context context) {
        return isActive(context) && ZenPrefs.bool(context, ZenPrefs.LIQUID_GLASS_DOCK, true);
    }

    /** 1.3 Màn hình tin nhắn & thanh tab glass */
    public static boolean isMessagesGlassActive(Context context) {
        return isActive(context) && ZenPrefs.bool(context, ZenPrefs.LIQUID_GLASS_MESSAGES, true);
    }

    /** 1.4 Khung chat & tin nhắn glass */
    public static boolean isChatGlassActive(Context context) {
        return isActive(context) && ZenPrefs.bool(context, ZenPrefs.LIQUID_GLASS_CHAT, true);
    }

    /** True when both Chat Liquid Glass and bubble glass are enabled. */
    public static boolean isChatBubbleGlassActive(Context context) {
        return isChatGlassActive(context) && ZenPrefs.bool(context, ZenPrefs.LIQUID_GLASS_CHAT_BUBBLES, true);
    }

    public static LiquidGlassView createSurface(Context context, View backdropSource,
            float cornerRadiusDp, boolean allowPress) {
        LiquidGlassView glass = new LiquidGlassView(context);
        glass.setTag(SURFACE_PRESS_TAG, allowPress);
        glass.setCornerRadius(dpf(context, cornerRadiusDp));
        if (backdropSource != null) glass.setBackdropSource(backdropSource);
        glass.setBackdropBaseColor(LiquidGlassNav.baseColor(backdropSource, context));
        glass.setDynamicBackground(true);
        glass.setElevation(dpf(context, 6f));
        applyLook(glass, context);
        SURFACES.add(glass);
        return glass;
    }

    /** Registers an externally created {@link LiquidGlassView} for live preset/slider updates. */
    public static void register(LiquidGlassView glass, boolean allowPress) {
        if (glass == null) return;
        glass.setTag(SURFACE_PRESS_TAG, allowPress);
        SURFACES.add(glass);
    }

    public static void applyLook(LiquidGlassView glass, Context context) {
        if (glass == null || context == null) return;
        try {
            boolean dark = ZaloUi.isDarkMode(context);
            LiquidGlassNav.GlassConfig config = LiquidGlassNav.GlassConfig.fromPrefs(context);
            LiquidGlassNav.applyLook(glass, context, config, dark);
            if (!Boolean.TRUE.equals(glass.getTag(SURFACE_PRESS_TAG))) {
                glass.setPressEffect(false);
            }
            LiquidGlassNav.applyThemeEdge(glass, dark);
            // Soft frosted veil + subtle hairline border so glass pills stay clearly separated from any backdrop.
            glass.setBlurRadius(dpf(context, Math.max(10f, config.blurDp)));
            glass.setTints(dark ? 0x5A162030 : 0x5EFFFFFF, dark ? 0xCC1C2433 : 0xD8FFFFFF, dark ? 0x4EFFFFFF : 0x2C000000);
            glass.setLensHairline(true);
            glass.invalidate();
        } catch (RuntimeException | LinkageError failure) {
            ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "applyLook failed", failure);
        }
    }

    /** Live-updates every registered Liquid Glass surface after LiquidGlassDialog saves changes. */
    public static void refreshAll(Context context) {
        if (context == null) return;
        for (LiquidGlassView glass : new ArrayList<>(SURFACES)) {
            if (glass == null) continue;
            Context surfaceContext = glass.getContext() != null ? glass.getContext() : context;
            applyLook(glass, surfaceContext);
        }
    }

    /**
     * Wraps {@code target} in-place inside a {@link LiquidGlassView} with fixed rounded corners,
     * preserving child index and layout parameters while clearing {@code target}'s opaque fill.
     */
    public static LiquidGlassView wrapInPlace(View target, View backdropSource,
            float cornerRadiusDp, boolean allowPress) {
        if (target == null) return null;
        if (target.getParent() instanceof LiquidGlassView existing) {
            if (backdropSource != null) existing.setBackdropSource(backdropSource);
            existing.setCornerRadius(dpf(target.getContext(), cornerRadiusDp));
            applyLook(existing, target.getContext());
            return existing;
        }
        if (!(target.getParent() instanceof ViewGroup parent)) return null;
        if (Boolean.TRUE.equals(target.getTag(WRAPPED_TAG))) return null;
        target.setTag(WRAPPED_TAG, Boolean.TRUE);
        Context context = target.getContext();
        int index = parent.indexOfChild(target);
        ViewGroup.LayoutParams originalParams = target.getLayoutParams();
        parent.removeViewAt(index);

        LiquidGlassView glass = createSurface(context, backdropSource, cornerRadiusDp, allowPress);
        target.setBackground(null);
        int innerWidth = originalParams != null && originalParams.width == ViewGroup.LayoutParams.WRAP_CONTENT
            ? ViewGroup.LayoutParams.WRAP_CONTENT : ViewGroup.LayoutParams.MATCH_PARENT;
        int innerHeight = originalParams != null && originalParams.height == ViewGroup.LayoutParams.WRAP_CONTENT
            ? ViewGroup.LayoutParams.WRAP_CONTENT : ViewGroup.LayoutParams.MATCH_PARENT;
        glass.addView(target, new FrameLayout.LayoutParams(innerWidth, innerHeight));
        if (originalParams != null) {
            parent.addView(glass, index, originalParams);
        } else {
            parent.addView(glass, index);
        }
        return glass;
    }

    /** Makes the Activity status bar transparent so scrolling lists/chats show behind glass headers. */
    public static void applyTransparentSystemBars(Activity activity, boolean darkMode) {
        if (activity == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            WindowManager.LayoutParams attrs = window.getAttributes();
            int flags = attrs != null ? attrs.flags : 0;
            if ((flags & WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS) != 0) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            }
            if ((flags & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) == 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            }
            if (Build.VERSION.SDK_INT >= 30 && attrs != null) {
                android.view.Display display = activity.getDisplay();
                if (display != null) {
                    float bestHz = 0f;
                    for (android.view.Display.Mode m : display.getSupportedModes()) {
                        if (m.getRefreshRate() > bestHz) bestHz = m.getRefreshRate();
                    }
                    if (bestHz >= 90f && Math.abs(attrs.preferredRefreshRate - bestHz) > 1f) {
                        attrs.preferredRefreshRate = bestHz;
                        window.setAttributes(attrs);
                    }
                }
            }
            if (window.getStatusBarColor() != Color.TRANSPARENT) {
                window.setStatusBarColor(Color.TRANSPARENT);
            }
            if (window.getNavigationBarColor() != Color.TRANSPARENT) {
                window.setNavigationBarColor(Color.TRANSPARENT);
            }
            if (Build.VERSION.SDK_INT >= 29) {
                if (window.isStatusBarContrastEnforced()) window.setStatusBarContrastEnforced(false);
                if (window.isNavigationBarContrastEnforced()) window.setNavigationBarContrastEnforced(false);
            }
            if (Build.VERSION.SDK_INT >= 30) {
                window.setDecorFitsSystemWindows(false);
            }
            View decor = window.getDecorView();
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
                    // Status bar sits over the 80% Zalo blue top gradient, so keep status icons white.
                    if ((controller.getSystemBarsAppearance() & light) != 0) {
                        controller.setSystemBarsAppearance(0, light);
                    }
                }
            } else {
                int sysFlags = decor.getSystemUiVisibility();
                if ((sysFlags & View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) != 0) {
                    decor.setSystemUiVisibility(sysFlags & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                }
            }
        } catch (RuntimeException | LinkageError failure) {
            ZenLog.swallowedOnce(Patch.LIQUID_GLASS_NAVIGATION_BAR, TAG, "transparent status bar failed", failure);
        }
    }

    /** Wraps a floating dialog box inside a LiquidGlassView backed by the Activity's decor view. */
    public static View wrapDialogCard(Dialog dialog, View card, Context context, float cornerRadiusDp) {
        if (!isActive(context) || card == null) return card;
        Activity activity = ZaloEnv.activityOf(context);
        View backdrop = activity != null && activity.getWindow() != null
            ? activity.getWindow().getDecorView() : null;
        LiquidGlassView glass = createSurface(context, backdrop, cornerRadiusDp, false);
        card.setBackground(null);
        glass.addView(card, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return glass;
    }

    public static View createTopBlueGradient(Context context) {
        View v = new View(context);
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        v.setClickable(false);
        v.setFocusable(false);
        updateTopBlueGradient(v, ZaloUi.isDarkMode(context));
        return v;
    }

    public static void updateTopBlueGradient(View v, boolean darkMode) {
        if (v == null) return;
        boolean hadBackground = v.getBackground() != null;
        int[] colors = darkMode
            ? new int[] { 0x99002D72, 0x4D002054, 0x00001840 }
            : new int[] { 0x8C0068FF, 0x450068FF, 0x000068FF };
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, colors);
        v.setBackground(gd);
        if (hadBackground && v.isShown() && android.animation.ValueAnimator.areAnimatorsEnabled()) {
            v.animate().cancel();
            v.setAlpha(0.35f);
            v.animate()
                .alpha(1f)
                .setDuration(220L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f))
                .start();
        }
    }

    /**
     * Styles a sub-screen header bar (Zen Settings, Recording Library) to match the main app's
     * Liquid Glass capsule pill + readable foreground colors on top of the translucent blue gradient.
     */
    public static void styleGlassHeaderBar(View bar, boolean darkMode) {
        if (bar == null) return;
        Context ctx = bar.getContext();
        android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
        pill.setColor(darkMode ? 0x661C2433 : 0xB8FFFFFF);
        pill.setCornerRadius(dpf(ctx, CAPSULE_RADIUS_DP));
        pill.setStroke(Math.max(1, dp(ctx, 1)), darkMode ? 0x44FFFFFF : 0xD8FFFFFF);
        bar.setBackground(pill);
        bar.setElevation(dpf(ctx, 4f));
        if (bar instanceof ViewGroup vg) {
            vg.setClipChildren(false);
            vg.setClipToPadding(false);
        }
        if (bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
            int mh = dp(ctx, 10);
            int mv = dp(ctx, 6);
            mlp.setMargins(mh, mv, mh, mv);
            bar.setLayoutParams(mlp);
        }
        int fg = ZaloUi.primaryText(ctx, darkMode);
        tintHeaderForeground(bar, fg);
    }

    /** Applies the shared translucent Zalo blue top gradient background to a full-screen header container. */
    public static void applyTopGradientBackground(View container, boolean darkMode) {
        if (container == null) return;
        int[] colors = darkMode
            ? new int[] { 0x99002D72, 0x4D002054, 0x00001840 }
            : new int[] { 0x8C0068FF, 0x450068FF, 0x000068FF };
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, colors);
        container.setBackground(gd);
    }

    private static void tintHeaderForeground(View view, int color) {
        if (view == null) return;
        if ("zen_message_header_avatar".equals(view.getTag())) return;
        String cls = view.getClass().getSimpleName();
        if (cls.contains("Avatar")) return;
        if (view instanceof android.widget.TextView tv) {
            tv.setTextColor(color);
        } else if (view instanceof android.widget.ImageView iv) {
            iv.setImageTintList(android.content.res.ColorStateList.valueOf(color));
            iv.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
        } else if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                tintHeaderForeground(group.getChildAt(i), color);
            }
        }
    }

    public static void clearOpaqueBackground(View view) {
        if (view == null) return;
        if (view.getBackground() != null) {
            view.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    public static View findActivityBackdrop(View view) {
        if (view == null) return null;
        Activity activity = ZaloEnv.activityOf(view.getContext());
        if (activity != null && activity.getWindow() != null) {
            View content = activity.getWindow().findViewById(android.R.id.content);
            if (content != null) return content;
            return activity.getWindow().getDecorView();
        }
        return view.getRootView();
    }

    public static float dpf(Context context, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
            context.getResources().getDisplayMetrics());
    }

    public static int dp(Context context, float dp) {
        return Math.round(dpf(context, dp));
    }
}
