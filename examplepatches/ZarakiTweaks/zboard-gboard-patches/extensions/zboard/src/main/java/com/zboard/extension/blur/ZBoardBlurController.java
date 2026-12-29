package com.zboard.extension.blur;

import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.Bitmap;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import com.zboard.extension.drawable.CouiPanelContourDrawable;
import com.zboard.extension.drawable.SafeBlurLayerDrawable;
import com.zboard.extension.theme.ZBoardPalette;
import com.zboard.extension.theme.ZBoardPrefs;
import com.zboard.extension.wallpaper.ZBoardWallpaperManager;

/**
 * Standalone + Coexistent Z-Board Live Cross-Window Backdrop Blur & Seamless Nav Strip Controller.
 *
 * - Standalone mode: installs software-safe BackgroundBlurDrawable via ViewRootImpl onto
 *   .keyboard-base-area, clips top corners to Z-Board squircle/rounded radius, paints
 *   seamless blurred nav strip on InputView's bottom padding, and attaches the top luminous
 *   contour rim overlay.
 * - Coexistence mode: if jasonwu1994's GboardFrostedGlassRuntime is already active on
 *   .keyboard-base-area, preserves its blur layer (preventing double-blur) and layers our
 *   Z-Board top contour rim overlay cleanly on top.
 */
public final class ZBoardBlurController {
    private static final String TAG = "ZBoardBlur";
    private static final int MAX_BLUR_FAILURES = 3;

    private static final AtomicBoolean HIDDEN_API_READY = new AtomicBoolean();
    private static final AtomicInteger BLUR_FAILURES = new AtomicInteger();

    private View blurRoot;
    private Object blurWindowToken;
    private Drawable originalRootBackground;
    private ViewOutlineProvider originalRootOutlineProvider;
    private boolean originalRootClipToOutline;
    private SafeBlurLayerDrawable compositeBackground;
    private Drawable rawBlurDrawable;
    private GradientDrawable panelTintDrawable;
    private ZBoardWallpaperManager.WallpaperDrawable wallpaperDrawable;
    private LayerDrawable wallpaperCompositeBg;
    private int appliedBlurRadius = -1;
    private float appliedTopRadius = -1f;
    private float appliedBottomRadius = -1f;
    private int appliedPanelFill = 0;
    private int appliedRootW = -1;
    private int appliedRootH = -1;
    private String appliedWallpaperKey = "";

    // Top luminous contour overlay on .keyboard-base-area
    private View contourHost;
    private CouiPanelContourDrawable panelContourOverlay;
    private final Rect contourBounds = new Rect();

    // Seamless blurred navigation bar strip in InputView's bottom padding
    private View navInputView;
    private Object navWindowToken;
    private boolean navOriginalWillNotDraw;
    private SafeBlurLayerDrawable navOverlayDrawable;
    private Drawable navRawBlurDrawable;
    private ColorDrawable navTintDrawable;
    private final Rect navBounds = new Rect();
    private int navBlurRadius = -1;
    private boolean navStripJoined;

    private boolean coexistingWithExternalBlur;
    private boolean firstCommitScheduled;

    public static void resetBlurFailures() {
        BLUR_FAILURES.set(0);
    }

    public boolean isCoexistingWithExternalBlur() {
        return coexistingWithExternalBlur;
    }

    public static boolean isCrossWindowBlurSupported(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || context == null) {
            return false;
        }
        try {
            WindowManager wm = context.getSystemService(WindowManager.class);
            return wm != null && wm.isCrossWindowBlurEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void ensureHiddenApiReady() {
        if (HIDDEN_API_READY.get()) return;
        try {
            HiddenApiBypass.addHiddenApiExemptions("L");
            HIDDEN_API_READY.set(true);
        } catch (Throwable failure) {
            Log.w(TAG, "HiddenApiBypass unavailable: " + failure.getClass().getSimpleName());
        }
    }

    public void apply(
            View inputView,
            View keyboardRoot,
            boolean isDocked,
            ZBoardPrefs.Config cfg,
            ZBoardPalette palette,
            float density) {
        if (keyboardRoot == null || !keyboardRoot.isAttachedToWindow()) {
            return;
        }
        int w = keyboardRoot.getWidth();
        int h = keyboardRoot.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        ensureHiddenApiReady();

        // Check if jasonwu1994's Frosted Glass already owns the background blur layer.
        Drawable currentBg = keyboardRoot.getBackground();
        boolean externalBlur = isExternalFrostedBackground(currentBg);
        coexistingWithExternalBlur = externalBlur;

        float configuredTopR = cfg.panelCornerDp * density;
        float topRadius = externalBlur
                ? resolveExistingTopRadius(currentBg, configuredTopR)
                : configuredTopR;

        // Clear any legacy Window-level FLAG_BLUR_BEHIND so only our clipped surface blurs.
        Window window = resolveWindow(inputView);
        if (window != null) {
            try {
                WindowManager.LayoutParams lp = window.getAttributes();
                if (lp != null && (lp.flags & WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                }
            } catch (Throwable ignored) {
            }
        }

        boolean wantBlur = cfg.effectiveBlur(keyboardRoot.getContext())
                && isCrossWindowBlurSupported(keyboardRoot.getContext())
                && BLUR_FAILURES.get() < MAX_BLUR_FAILURES;

        if (!externalBlur) {
            boolean wantNav = isDocked && cfg.seamlessNavBar && inputView != null
                    && inputView.getPaddingBottom() > 0;
            float bottomRadius = isDocked ? 0f : topRadius;

            if (wantNav && wantBlur) {
                navStripJoined = updateNavigationStrip(inputView, cfg.blurRadiusPx, palette.panelFill);
                if (navStripJoined && window != null) {
                    makeWindowNavBarTransparent(window);
                }
            } else {
                clearNavigationStrip();
                navStripJoined = false;
                if (wantNav && inputView != null && inputView.getPaddingBottom() > 0) {
                    // Solid tier seamless nav tint matching panel fill
                    updateSolidNavigationStrip(inputView, palette.panelFill);
                }
            }

            applyRootGlassBackground(keyboardRoot, wantBlur ? cfg.blurRadiusPx : 0,
                    topRadius, bottomRadius, palette.panelFill, cfg, palette.dark);
        } else {
            // Defer blur & nav strip to external Frosted Glass, clean up ours if previously installed.
            restoreRootBackgroundIfOwned();
            clearNavigationStrip();
        }

        // Apply the top panel contour rim overlay in both standalone and coexisting modes.
        updatePanelContourOverlay(keyboardRoot, w, h, topRadius, cfg, palette, density);
    }

    private void applyRootGlassBackground(
            View root,
            int blurRadiusPx,
            float topRadius,
            float bottomRadius,
            int panelFill,
            ZBoardPrefs.Config cfg,
            boolean dark) {
        Object token = root.getWindowToken();
        boolean rootChanged = (blurRoot != root)
                || (token != null && blurWindowToken != null && token != blurWindowToken)
                || (wallpaperCompositeBg != null && root.getBackground() != wallpaperCompositeBg)
                || (wallpaperCompositeBg == null && compositeBackground != null && root.getBackground() != compositeBackground);

        if (rootChanged) {
            restoreRootBackgroundIfOwned();
            blurRoot = root;
            blurWindowToken = token;
            originalRootBackground = root.getBackground();
            originalRootOutlineProvider = root.getOutlineProvider();
            originalRootClipToOutline = root.getClipToOutline();
            firstCommitScheduled = false;
        }

        // Synchronize blur/skin bounds & outline whenever layout dimensions change (e.g., ?123 switch).
        boolean dimsChanged = (appliedRootW != root.getWidth() || appliedRootH != root.getHeight());
        if (rootChanged || dimsChanged) {
            appliedRootW = root.getWidth();
            appliedRootH = root.getHeight();
        }

        // Keep root skin/wallpaper layer at base Z-order strictly behind header, keys, and emoji strip.
        if (root.getTranslationZ() != 0f) {
            root.setTranslationZ(0f);
        }

        // Check if custom wallpaper is active
        Bitmap wpBitmap = cfg.hasCustomWallpaper()
                ? ZBoardWallpaperManager.getOrLoadBitmap(cfg.wallpaperPath, cfg.wallpaperBlurRadius)
                : null;
        boolean hasWp = wpBitmap != null && !wpBitmap.isRecycled();

        // When a custom wallpaper is active, soften the panel fill slightly so the wallpaper shows through cleanly
        int effectivePanelFill = panelFill;
        if (hasWp && cfg.panelOpacity < 0) {
            int softAlpha = Math.round(Color.alpha(panelFill) * 0.42f);
            effectivePanelFill = Color.argb(softAlpha, Color.red(panelFill), Color.green(panelFill), Color.blue(panelFill));
        }

        if (panelTintDrawable == null) {
            panelTintDrawable = new GradientDrawable();
            panelTintDrawable.setShape(GradientDrawable.RECTANGLE);
        }
        if (appliedPanelFill != effectivePanelFill
                || Math.abs(appliedTopRadius - topRadius) >= 0.25f
                || Math.abs(appliedBottomRadius - bottomRadius) >= 0.25f) {
            panelTintDrawable.setColor(effectivePanelFill);
            panelTintDrawable.setCornerRadii(new float[]{
                    topRadius, topRadius,
                    topRadius, topRadius,
                    bottomRadius, bottomRadius,
                    bottomRadius, bottomRadius
            });
            appliedPanelFill = effectivePanelFill;
        }

        if (hasWp) {
            if (wallpaperDrawable == null) {
                wallpaperDrawable = new ZBoardWallpaperManager.WallpaperDrawable();
            }
            String wpKey = cfg.wallpaperPath + "|" + cfg.wallpaperBlurRadius + "|"
                    + cfg.wallpaperOpacity + "|" + cfg.wallpaperDim + "|"
                    + dark + "|" + Math.round(topRadius) + "|" + Math.round(bottomRadius);
            if (!wpKey.equals(appliedWallpaperKey)) {
                wallpaperDrawable.update(wpBitmap, cfg.wallpaperOpacity, cfg.wallpaperDim, dark, topRadius, bottomRadius);
                appliedWallpaperKey = wpKey;
            }
            Drawable blurLayer = null;
            if (blurRadiusPx > 0 && cfg.wallpaperOpacity < 98) {
                if (rawBlurDrawable == null) {
                    rawBlurDrawable = createBackgroundBlurDrawable(root, blurRadiusPx,
                            topRadius, topRadius, bottomRadius, bottomRadius);
                }
                if (rawBlurDrawable != null) {
                    if (compositeBackground == null) {
                        compositeBackground = new SafeBlurLayerDrawable(rawBlurDrawable, panelTintDrawable);
                        compositeBackground.setBlurFailureListener(err -> {
                            BLUR_FAILURES.incrementAndGet();
                            Log.w(TAG, "BackgroundBlurDrawable draw failed; falling back", err);
                            root.post(this::restoreRootBackgroundIfOwned);
                        });
                    }
                    if (appliedBlurRadius != blurRadiusPx
                            || Math.abs(appliedTopRadius - topRadius) >= 0.25f
                            || Math.abs(appliedBottomRadius - bottomRadius) >= 0.25f) {
                        configureBlurDrawable(rawBlurDrawable, blurRadiusPx,
                                topRadius, topRadius, bottomRadius, bottomRadius);
                        appliedBlurRadius = blurRadiusPx;
                    }
                    blurLayer = rawBlurDrawable;
                }
            }
            if (wallpaperCompositeBg == null
                    || (blurLayer != null && wallpaperCompositeBg.getNumberOfLayers() != 3)
                    || (blurLayer == null && wallpaperCompositeBg.getNumberOfLayers() != 2)) {
                if (blurLayer != null) {
                    wallpaperCompositeBg = new LayerDrawable(new Drawable[]{blurLayer, wallpaperDrawable, panelTintDrawable});
                } else {
                    wallpaperCompositeBg = new LayerDrawable(new Drawable[]{wallpaperDrawable, panelTintDrawable});
                }
            }
            appliedTopRadius = topRadius;
            appliedBottomRadius = bottomRadius;
            if (root.getBackground() != wallpaperCompositeBg) {
                root.setBackground(wallpaperCompositeBg);
                scheduleFirstBlurCommit(root);
            } else if (dimsChanged) {
                wallpaperCompositeBg.setBounds(0, 0, root.getWidth(), root.getHeight());
                wallpaperCompositeBg.invalidateSelf();
            }
            applyRoundedClipOutline(root, topRadius, bottomRadius);
            return;
        }

        // No custom wallpaper: clear wallpaper state
        wallpaperCompositeBg = null;
        wallpaperDrawable = null;
        appliedWallpaperKey = "";

        if (blurRadiusPx > 0) {
            if (rawBlurDrawable == null) {
                rawBlurDrawable = createBackgroundBlurDrawable(root, blurRadiusPx,
                        topRadius, topRadius, bottomRadius, bottomRadius);
            }
            if (rawBlurDrawable != null) {
                if (compositeBackground == null) {
                    compositeBackground = new SafeBlurLayerDrawable(rawBlurDrawable, panelTintDrawable);
                    compositeBackground.setBlurFailureListener(err -> {
                        BLUR_FAILURES.incrementAndGet();
                        Log.w(TAG, "BackgroundBlurDrawable draw failed; falling back", err);
                        root.post(this::restoreRootBackgroundIfOwned);
                    });
                }
                boolean blurConfigChanged = appliedBlurRadius != blurRadiusPx
                        || Math.abs(appliedTopRadius - topRadius) >= 0.25f
                        || Math.abs(appliedBottomRadius - bottomRadius) >= 0.25f;
                if (blurConfigChanged) {
                    configureBlurDrawable(rawBlurDrawable, blurRadiusPx,
                            topRadius, topRadius, bottomRadius, bottomRadius);
                    compositeBackground.setCornerRadii(topRadius, topRadius, bottomRadius, bottomRadius);
                    appliedBlurRadius = blurRadiusPx;
                    appliedTopRadius = topRadius;
                    appliedBottomRadius = bottomRadius;
                }
                if (root.getBackground() != compositeBackground) {
                    root.setBackground(compositeBackground);
                    scheduleFirstBlurCommit(root);
                } else if (blurConfigChanged || dimsChanged) {
                    compositeBackground.invalidateSelf();
                }
            } else {
                // Blur drawable unavailable on this device: apply frosted solid tint cleanly
                if (root.getBackground() != panelTintDrawable) {
                    root.setBackground(panelTintDrawable);
                }
                appliedTopRadius = topRadius;
                appliedBottomRadius = bottomRadius;
            }
        } else {
            // Solid tier: remove blur layer if active, keep rounded panel tint
            if (rawBlurDrawable != null) {
                try {
                    rawBlurDrawable.setVisible(false, false);
                } catch (Throwable ignored) {
                }
                rawBlurDrawable = null;
                compositeBackground = null;
                appliedBlurRadius = -1;
            }
            if (root.getBackground() != panelTintDrawable) {
                root.setBackground(panelTintDrawable);
            }
            appliedTopRadius = topRadius;
            appliedBottomRadius = bottomRadius;
        }

        // Clip panel children (header/body/candidates) cleanly to the rounded top panel outline
        applyRoundedClipOutline(root, topRadius, bottomRadius);
    }

    private void applyRoundedClipOutline(View root, float topRadius, float bottomRadius) {
        if (topRadius <= 0.5f && bottomRadius <= 0.5f) {
            return;
        }
        final float tr = topRadius;
        final float br = bottomRadius;
        if (!(root.getOutlineProvider() instanceof PanelClipOutlineProvider existing)
                || Math.abs(existing.topR - tr) >= 0.25f
                || Math.abs(existing.botR - br) >= 0.25f) {
            root.setOutlineProvider(new PanelClipOutlineProvider(tr, br));
            root.setClipToOutline(true);
            root.invalidateOutline();
        }
    }

    private void updatePanelContourOverlay(
            View root,
            int width,
            int height,
            float topRadius,
            ZBoardPrefs.Config cfg,
            ZBoardPalette palette,
            float density) {
        boolean showTopGlow = cfg.contourEnabled && cfg.panelTopGlowEnabled
                && (palette.panelContourLineAlpha > 0.005f || palette.panelInnerGlowAlpha > 0.005f);

        if (!showTopGlow) {
            clearPanelContourOverlay();
            return;
        }
        if (contourHost != root || panelContourOverlay == null) {
            clearPanelContourOverlay();
            contourHost = root;
            panelContourOverlay = new CouiPanelContourDrawable(density);
            contourBounds.set(0, 0, width, height);
            panelContourOverlay.setBounds(contourBounds);
            root.getOverlay().add(panelContourOverlay);
        } else if (contourBounds.width() != width || contourBounds.height() != height) {
            contourBounds.set(0, 0, width, height);
            panelContourOverlay.setBounds(contourBounds);
        }
        panelContourOverlay.updateStyle(
                topRadius,
                palette.panelContourLineAlpha,
                palette.panelInnerGlowAlpha,
                palette.dark,
                true);
    }

    private boolean updateNavigationStrip(View inputView, int blurRadiusPx, int panelFill) {
        try {
            int padBottom = inputView.getPaddingBottom();
            int w = inputView.getWidth();
            int h = inputView.getHeight();
            if (padBottom <= 0 || w <= 0 || h <= padBottom) {
                clearNavigationStrip();
                return false;
            }
            Object token = inputView.getWindowToken();
            boolean recreate = (navInputView != inputView)
                    || (token != null && navWindowToken != null && token != navWindowToken)
                    || navOverlayDrawable == null
                    || navRawBlurDrawable == null;

            Rect next = new Rect(0, h - padBottom, w, h);
            if (recreate) {
                clearNavigationStrip();
                Drawable blur = createBackgroundBlurDrawable(inputView, blurRadiusPx, 0f, 0f, 0f, 0f);
                if (blur == null) return false;
                navInputView = inputView;
                navWindowToken = token;
                navOriginalWillNotDraw = inputView.willNotDraw();
                navRawBlurDrawable = blur;
                navTintDrawable = new ColorDrawable(panelFill);
                navOverlayDrawable = new SafeBlurLayerDrawable(blur, navTintDrawable);
                navOverlayDrawable.setBlurFailureListener(err -> {
                    BLUR_FAILURES.incrementAndGet();
                    inputView.post(this::clearNavigationStrip);
                });
                navBounds.set(next);
                navOverlayDrawable.setBounds(navBounds);
                navBlurRadius = blurRadiusPx;
                inputView.getOverlay().add(navOverlayDrawable);
                scheduleFirstBlurCommit(inputView);
            }
            if (!inputView.willNotDraw()) {
                inputView.setWillNotDraw(true);
            }
            if (navTintDrawable != null && navTintDrawable.getColor() != panelFill) {
                navTintDrawable.setColor(panelFill);
                navOverlayDrawable.invalidateSelf();
            }
            if (!navBounds.equals(next)) {
                navBounds.set(next);
                navOverlayDrawable.setBounds(navBounds);
            }
            if (navBlurRadius != blurRadiusPx) {
                configureBlurDrawable(navRawBlurDrawable, blurRadiusPx, 0f, 0f, 0f, 0f);
                navBlurRadius = blurRadiusPx;
            }
            return true;
        } catch (Throwable ignored) {
            clearNavigationStrip();
            return false;
        }
    }

    private void updateSolidNavigationStrip(View inputView, int panelFill) {
        try {
            int padBottom = inputView.getPaddingBottom();
            int w = inputView.getWidth();
            int h = inputView.getHeight();
            if (padBottom <= 0 || w <= 0 || h <= padBottom) return;
            Rect next = new Rect(0, h - padBottom, w, h);
            if (navInputView != inputView || navTintDrawable == null || navOverlayDrawable != null) {
                clearNavigationStrip();
                navInputView = inputView;
                navOriginalWillNotDraw = inputView.willNotDraw();
                navTintDrawable = new ColorDrawable(panelFill);
                navBounds.set(next);
                navTintDrawable.setBounds(navBounds);
                inputView.getOverlay().add(navTintDrawable);
            }
            if (!inputView.willNotDraw()) {
                inputView.setWillNotDraw(true);
            }
            if (navTintDrawable.getColor() != panelFill) {
                navTintDrawable.setColor(panelFill);
            }
            if (!navBounds.equals(next)) {
                navBounds.set(next);
                navTintDrawable.setBounds(navBounds);
            }
        } catch (Throwable ignored) {
        }
    }

    private void makeWindowNavBarTransparent(Window window) {
        try {
            if (window.getNavigationBarColor() != Color.TRANSPARENT) {
                window.setNavigationBarColor(Color.TRANSPARENT);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.setNavigationBarContrastEnforced(false);
            }
        } catch (Throwable ignored) {
        }
    }

    private void scheduleFirstBlurCommit(View view) {
        if (firstCommitScheduled || view == null) return;
        firstCommitScheduled = true;
        view.postOnAnimation(() -> {
            firstCommitScheduled = false;
            try {
                if (view.isAttachedToWindow()) {
                    view.invalidate();
                    View rootView = view.getRootView();
                    if (rootView != null) rootView.invalidate();
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public void clearAll() {
        clearPanelContourOverlay();
        clearNavigationStrip();
        restoreRootBackgroundIfOwned();
        coexistingWithExternalBlur = false;
    }

    private void clearPanelContourOverlay() {
        if (contourHost != null && panelContourOverlay != null) {
            try {
                contourHost.getOverlay().remove(panelContourOverlay);
            } catch (Throwable ignored) {
            }
        }
        contourHost = null;
        panelContourOverlay = null;
        contourBounds.setEmpty();
    }

    private void clearNavigationStrip() {
        if (navInputView != null) {
            try {
                if (navOverlayDrawable != null) {
                    navInputView.getOverlay().remove(navOverlayDrawable);
                } else if (navTintDrawable != null) {
                    navInputView.getOverlay().remove(navTintDrawable);
                }
                navInputView.setWillNotDraw(navOriginalWillNotDraw);
                navInputView.invalidate();
            } catch (Throwable ignored) {
            }
        }
        if (navRawBlurDrawable != null) {
            try {
                navRawBlurDrawable.setVisible(false, false);
            } catch (Throwable ignored) {
            }
        }
        navInputView = null;
        navWindowToken = null;
        navOverlayDrawable = null;
        navRawBlurDrawable = null;
        navTintDrawable = null;
        navBlurRadius = -1;
        navBounds.setEmpty();
        navStripJoined = false;
    }

    private void restoreRootBackgroundIfOwned() {
        if (blurRoot != null) {
            try {
                Drawable current = blurRoot.getBackground();
                if (current == compositeBackground || current == panelTintDrawable || current == wallpaperCompositeBg) {
                    blurRoot.setBackground(originalRootBackground);
                }
                if (blurRoot.getOutlineProvider() instanceof PanelClipOutlineProvider) {
                    blurRoot.setOutlineProvider(originalRootOutlineProvider);
                    blurRoot.setClipToOutline(originalRootClipToOutline);
                    blurRoot.invalidateOutline();
                }
                blurRoot.invalidate();
            } catch (Throwable ignored) {
            }
        }
        if (rawBlurDrawable != null) {
            try {
                rawBlurDrawable.setVisible(false, false);
            } catch (Throwable ignored) {
            }
        }
        blurRoot = null;
        blurWindowToken = null;
        originalRootBackground = null;
        originalRootOutlineProvider = null;
        compositeBackground = null;
        wallpaperCompositeBg = null;
        wallpaperDrawable = null;
        rawBlurDrawable = null;
        panelTintDrawable = null;
        appliedBlurRadius = -1;
        appliedTopRadius = -1f;
        appliedBottomRadius = -1f;
        appliedPanelFill = 0;
        appliedRootW = -1;
        appliedRootH = -1;
        appliedWallpaperKey = "";
    }

    private static Drawable createBackgroundBlurDrawable(
            View target, int radiusPx, float tl, float tr, float bl, float br) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || target == null) return null;
        try {
            Method getViewRoot = View.class.getDeclaredMethod("getViewRootImpl");
            getViewRoot.setAccessible(true);
            Object viewRoot = getViewRoot.invoke(target);
            if (viewRoot == null) return null;
            Method create = viewRoot.getClass().getDeclaredMethod("createBackgroundBlurDrawable");
            create.setAccessible(true);
            Object obj = create.invoke(viewRoot);
            if (!(obj instanceof Drawable drawable)) return null;
            configureBlurDrawable(drawable, radiusPx, tl, tr, bl, br);
            drawable.setVisible(true, false);
            return drawable;
        } catch (Throwable err) {
            Log.w(TAG, "createBackgroundBlurDrawable unavailable: " + err.getClass().getSimpleName());
            return null;
        }
    }

    private static void configureBlurDrawable(
            Drawable drawable, int radiusPx, float tl, float tr, float bl, float br) {
        if (drawable == null) return;
        try {
            Method setRadius = drawable.getClass().getDeclaredMethod("setBlurRadius", int.class);
            setRadius.setAccessible(true);
            setRadius.invoke(drawable, radiusPx);
            try {
                Method setCorners = drawable.getClass().getDeclaredMethod(
                        "setCornerRadius", float.class, float.class, float.class, float.class);
                setCorners.setAccessible(true);
                setCorners.invoke(drawable, tl, tr, bl, br);
            } catch (NoSuchMethodException fallback) {
                Method setCorner = drawable.getClass().getDeclaredMethod("setCornerRadius", float.class);
                setCorner.setAccessible(true);
                setCorner.invoke(drawable, tl);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isExternalFrostedBackground(Drawable bg) {
        if (bg == null) return false;
        String name = bg.getClass().getName();
        return name.contains("GboardFrostedGlass") || name.contains("ThemeBlurBackground");
    }

    private static float resolveExistingTopRadius(Drawable bg, float fallback) {
        Drawable current = bg;
        for (int i = 0; i < 6 && current instanceof DrawableWrapper wrapper; i++) {
            current = wrapper.getDrawable();
        }
        if (current instanceof GradientDrawable gd) {
            try {
                float[] radii = gd.getCornerRadii();
                if (radii != null && radii.length >= 2 && radii[0] > 0f) {
                    return radii[0];
                }
                float r = gd.getCornerRadius();
                if (r > 0f) return r;
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }

    public static Window resolveWindow(View view) {
        if (view == null) return null;
        try {
            Context ctx = view.getContext();
            while (ctx instanceof ContextWrapper wrapper && ctx != wrapper.getBaseContext()) {
                if (ctx instanceof InputMethodService ims) {
                    Dialog dialog = ims.getWindow();
                    return dialog != null ? dialog.getWindow() : null;
                }
                ctx = wrapper.getBaseContext();
            }
            if (ctx instanceof InputMethodService ims) {
                Dialog dialog = ims.getWindow();
                return dialog != null ? dialog.getWindow() : null;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static final class PanelClipOutlineProvider extends ViewOutlineProvider {
        final float topR;
        final float botR;

        PanelClipOutlineProvider(float topR, float botR) {
            this.topR = topR;
            this.botR = botR;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w <= 0 || h <= 0) {
                outline.setEmpty();
                return;
            }
            if (Math.abs(topR - botR) < 0.5f) {
                outline.setRoundRect(0, 0, w, h, topR);
            } else if (botR <= 0.5f) {
                // Extend bottom beyond view height by topR so only top corners are rounded.
                // View clipping stays bounded by view height while top corners stay crisp!
                outline.setRoundRect(0, 0, w, h + Math.round(topR), topR);
            } else {
                outline.setRoundRect(0, 0, w, h, topR);
            }
        }
    }
}
