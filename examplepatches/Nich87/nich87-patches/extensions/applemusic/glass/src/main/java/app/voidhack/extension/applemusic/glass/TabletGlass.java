package app.voidhack.extension.applemusic.glass;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import app.voidhack.extension.applemusic.settings.PatchSettings;

public final class TabletGlass implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnPreDrawListener {
    private static boolean optionBlurPending;
    private static Object savedMaterialModifier;

    private final View surface;
    private final View target;
    private final LiquidGlass.Backdrop backdrop;
    private final RectF bounds = new RectF();
    private final int[] surfaceLocation = new int[2];
    private final int[] targetLocation = new int[2];
    private final float radius;
    private final float density;
    private final boolean isDrawer;
    private final boolean isOptionSurface;
    private final boolean isSearchBar;
    private ViewTreeObserver observer;
    private ViewTreeObserver targetObserver;
    private final Runnable targetFrameCommitted = this::onTargetFrameCommitted;
    private final ViewTreeObserver.OnPreDrawListener targetPreDraw = this::onTargetPreDraw;
    private int lastDx = Integer.MIN_VALUE;
    private int lastDy = Integer.MIN_VALUE;
    private boolean hostBackgroundCleared;

    private TabletGlass(View surface, View target, LiquidGlass.Backdrop backdrop, float radius,
                        float density, boolean isDrawer, boolean isOptionSurface, boolean isSearchBar) {
        this.surface = surface;
        this.target = target;
        this.backdrop = backdrop;
        this.radius = radius;
        this.density = density;
        this.isDrawer = isDrawer;
        this.isOptionSurface = isOptionSurface;
        this.isSearchBar = isSearchBar;
    }

    @SuppressWarnings("unused")
    public static View findDropdownBlurTarget(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return null;
        return LiquidGlass.find(activity.getWindow().getDecorView(), "blur_target");
    }

    @SuppressWarnings("unused")
    public static void markOptionBlur() {
        if (Build.VERSION.SDK_INT >= 33) {
            optionBlurPending = true;
        }
    }

    @SuppressWarnings("unused")
    public static void beginMaterialModifier(Object cleanModifier) {
        if (Build.VERSION.SDK_INT >= 33 && optionBlurPending) {
            savedMaterialModifier = cleanModifier;
        } else {
            savedMaterialModifier = null;
        }
    }

    @SuppressWarnings("unused")
    public static Object endMaterialModifier(Object materialModifier) {
        Object clean = savedMaterialModifier;
        savedMaterialModifier = null;
        optionBlurPending = false;
        return Build.VERSION.SDK_INT >= 33 && clean != null ? clean : materialModifier;
    }

    /**
     * Guards Apple Music's swipe-to-Play-Next / Delete decorators on horizontally padded tablet rows.
     * Returns {@code true} when the row is not displaced (preventing the Play Next icon from being
     * painted into the left margin on the final dX == 0 recover frame); otherwise clips the
     * ItemTouchHelper-saved canvas to the row's layout bounds and returns {@code false}.
     */
    @SuppressWarnings("unused")
    public static boolean prepareSwipeCanvas(View itemView, float swipeDelta, Canvas canvas) {
        if (GlassTabletPolicy.shouldSkipSwipeDraw(swipeDelta)) return true;
        if (itemView != null && canvas != null) {
            canvas.clipRect(itemView.getLeft(), itemView.getTop(),
                    itemView.getRight(), itemView.getBottom());
        }
        return false;
    }

    public static void bind(View surface, View target) {
        if (Build.VERSION.SDK_INT < 33 || surface.getId() == View.NO_ID) return;
        String name = surface.getResources().getResourceEntryName(surface.getId());
        float density = surface.getResources().getDisplayMetrics().density;
        float radius;
        boolean isDrawer = false;
        boolean isOptionSurface = false;
        boolean isSearchBar = false;
        switch (name) {
            case "drawer_blur":
                if (!PatchSettings.usesNavigationDrawer(surface.getContext())) return;
                radius = 24 * density;
                isDrawer = true;
                break;
            case "floating_search_bar_blur":
                radius = 10 * density;
                isSearchBar = true;
                break;
            case "option_button_blur":
                // Shared by circular floating buttons and DropdownMenu popups (corner_radius_xxl = 24dp).
                radius = 24 * density;
                isOptionSurface = true;
                break;
            default:
                return;
        }
        if (surface.getTag(surface.getId()) instanceof TabletGlass old) {
            old.detach();
            old.backdrop.release();
            surface.removeOnAttachStateChangeListener(old);
            surface.setTag(surface.getId(), null);
        }
        LiquidGlass.Backdrop backdrop = LiquidGlass.backdrop(target, surface);
        if (backdrop == null) return;
        // BlurView skips super.draw() when TabletGlass draws, leaving its outline drawable
        // bounds empty; disable outline clipping so the AGSL squircle and soft shadow render.
        surface.setClipToOutline(false);
        disableParentClipping(surface);
        TabletGlass glass = new TabletGlass(surface, target, backdrop, radius, density,
                isDrawer, isOptionSurface, isSearchBar);
        surface.setTag(surface.getId(), glass);
        surface.addOnAttachStateChangeListener(glass);
        if (surface.isAttachedToWindow()) glass.attach();
        if (isDrawer || isSearchBar) glass.clearHostBackground();
    }

    public static boolean draw(View surface, Canvas canvas) {
        if (surface.getId() <= 0) return false;
        Object tag = surface.getTag(surface.getId());
        if (tag instanceof GlassTopNav topNav) {
            return topNav.drawSurface(canvas);
        }
        if (!(tag instanceof TabletGlass glass)) return false;
        int w = surface.getWidth();
        int h = surface.getHeight();
        if (w <= 0 || h <= 0) return false;
        if (surface.getClipToOutline()) surface.setClipToOutline(false);
        int opacity = 255;
        if (glass.isDrawer) {
            float open = glass.drawerOpenFraction();
            if (open == 0f) return true;
            opacity = Math.round(255f * Math.min(1f, open * 6f));
            float r = Math.min(glass.radius, Math.min(w, h) / 2f);
            boolean rtl = surface.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            glass.bounds.set(rtl ? 0f : -r, 0f, rtl ? w + r : w, h);
        } else {
            glass.bounds.set(0f, 0f, w, h);
        }
        float maxRadius = Math.min(glass.bounds.width(), glass.bounds.height()) / 2f;
        float radius;
        if (glass.isOptionSurface && Math.max(w, h) <= 64f * glass.density) {
            radius = maxRadius;
        } else {
            radius = Math.min(glass.radius, maxRadius);
        }
        boolean dark = (surface.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return glass.backdrop.draw(canvas, glass.bounds, radius, dark, 0, 0, opacity);
    }

    private float drawerOpenFraction() {
        int width = surface.getWidth();
        if (width <= 0 || surface.getHeight() <= 0) return 0f;
        float open = 1f - Math.abs(surface.getTranslationX()) / width;
        return open > 0.002f ? open : 0f;
    }

    private void attach() {
        if (observer != null) return;
        observer = surface.getViewTreeObserver();
        observer.addOnPreDrawListener(this);
        if (target.isHardwareAccelerated()
                && GlassTabletPolicy.isCrossWindowHost(surface.getRootView(), target.getRootView())) {
            targetObserver = target.getViewTreeObserver();
            targetObserver.addOnPreDrawListener(targetPreDraw);
        }
        lastDx = Integer.MIN_VALUE;
        lastDy = Integer.MIN_VALUE;
        surface.setClipToOutline(false);
        disableParentClipping(surface);
        if (isDrawer || isSearchBar) clearHostBackground();
    }

    private void detach() {
        if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
        observer = null;
        if (targetObserver != null && targetObserver.isAlive()) {
            targetObserver.removeOnPreDrawListener(targetPreDraw);
            targetObserver.unregisterFrameCommitCallback(targetFrameCommitted);
        }
        targetObserver = null;
        lastDx = Integer.MIN_VALUE;
        lastDy = Integer.MIN_VALUE;
    }

    private boolean onTargetPreDraw() {
        if (targetObserver != null && surface.isShown()) {
            // A cancelled traversal can leave this one-shot callback queued for the next draw.
            targetObserver.unregisterFrameCommitCallback(targetFrameCommitted);
            targetObserver.registerFrameCommitCallback(targetFrameCommitted);
        }
        return true;
    }

    private void onTargetFrameCommitted() {
        // The popup has its own renderer. Sample after the activity submits its new backdrop.
        if (targetObserver != null && surface.isShown()) {
            surface.invalidate();
        }
    }

    private void clearHostBackground() {
        if (hostBackgroundCleared) return;
        if (isDrawer) {
            View root = surface.getRootView();
            if (root == null) return;
            View drawer = LiquidGlass.find(root, "drawer_nav_view");
            if (drawer != null) {
                drawer.setBackground(null);
                hostBackgroundCleared = true;
            }
        } else if (isSearchBar) {
            View parent = surface.getParent() instanceof View v ? v : surface.getRootView();
            if (parent == null) return;
            View bg = LiquidGlass.find(parent, "search_view_background");
            View stroke = LiquidGlass.find(parent, "search_view_background_stroke");
            View bar = LiquidGlass.find(parent, "landing_fragment_search_view");
            if (bg != null) bg.setBackground(null);
            if (stroke != null) stroke.setBackground(null);
            if (bar != null) bar.setElevation(0f);
            if (bg != null || stroke != null) hostBackgroundCleared = true;
        }
    }

    private static void disableParentClipping(View surface) {
        int depth = 0;
        for (ViewParent parent = surface.getParent();
                parent instanceof ViewGroup group && depth < 2;
                parent = parent.getParent(), depth++) {
            group.setClipChildren(false);
            group.setClipToPadding(false);
        }
    }

    @Override public boolean onPreDraw() {
        if (!surface.isShown()) return true;
        if (surface.getClipToOutline()) surface.setClipToOutline(false);
        if ((isDrawer || isSearchBar) && !hostBackgroundCleared) clearHostBackground();
        surface.getLocationOnScreen(surfaceLocation);
        target.getLocationOnScreen(targetLocation);
        int dx = surfaceLocation[0] - targetLocation[0];
        int dy = surfaceLocation[1] - targetLocation[1];
        if (dx != lastDx || dy != lastDy) {
            lastDx = dx;
            lastDy = dy;
            surface.invalidate();
        } else if (isDrawer && drawerOpenFraction() > 0f) {
            // Animated cards can update behind a stationary drawer without moving the blur target.
            backdrop.refreshIfDirty();
        }
        return true;
    }

    @Override public void onViewAttachedToWindow(View view) { attach(); }

    @Override public void onViewDetachedFromWindow(View view) {
        detach();
        backdrop.release();
    }
}
