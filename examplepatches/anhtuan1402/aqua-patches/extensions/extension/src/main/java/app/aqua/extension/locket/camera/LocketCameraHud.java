package app.aqua.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.aqua.extension.locket.settings.LocketSettings;
import app.aqua.extension.locket.settings.LocketSettingsPage;

/**
 * iOS-inspired Camera HUD for Locket 2.5.2:
 * - Mounted inside the CameraX preview. Viewer pages must draw above the entire camera UI.
 * - Top-center Timer pill (Off / 3s / 5s / 10s)
 * - Bottom-right compact floating filter button (matches Photo/Video toggle)
 * - Expandable inline retro camera-icon carousel (✕ | [cameras...] | 🎞)
 * - Dark Bottom Sheet drawer ("Kho Filter & Photobooth") with visual frame thumbnails
 */
@SuppressWarnings("unused")
public final class LocketCameraHud {

    private static final float VIEWFINDER_CORNER_RATIO = 0.135f;
    private static final ViewOutlineProvider VIEWFINDER_OUTLINE_PROVIDER = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w <= 0 || h <= 0) return;
            float rad = Math.min(w, h) * VIEWFINDER_CORNER_RATIO;
            outline.setRoundRect(0, 0, w, h, rad);
        }
    };

    private static final Object HUD_ROOT_TAG = new Object();
    private static final Object CAROUSEL_HOST_TAG = new Object();
    private static final Object HUD_TAG = new Object();
    private static final Object TIMER_TAG = new Object();
    private static final Object COUNTDOWN_TAG = new Object();
    private static final Object GRID_TAG = new Object();
    private static final Object FRAME_OVERLAY_TAG = new Object();
    private static final Object ANIM_OVERLAY_TAG = new Object();
    private static final int OBSERVER_TAG_KEY = 0x51A07E01;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // Zero-allocation scratch buffers for 120fps OnPreDraw HUD position tracking
    private static final int[] TMP_CONTENT_LOC = new int[2];
    private static final int[] TMP_PV_LOC = new int[2];
    private static final Rect TMP_VIS_RECT = new Rect();

    private static final class ButtonMetrics {
        int topBtnSize;
        int topMargin;
        int topSideMargin;
        int bottomBtnSize;
        int bottomMargin;
        int bottomSideMargin;
        String cacheKey;
    }

    private static final ButtonMetrics METRICS = new ButtonMetrics();
    private static WeakReference<Activity> installedActivity = new WeakReference<>(null);
    private static boolean carouselExpanded;
    private static boolean carouselAnimating;
    private static boolean refreshScheduled;
    private static int savedCarouselScrollX;
    private static int savedSheetScrollY;
    private static String lastTimerState;
    private static String lastHudState;
    private static String lastFrameOverlayState;
    private static String lastElingoCategory = null;
    private static int lastElingoShotFilter = 0;
    private static long lastCameraScreenCheckMs;
    private static boolean lastCameraScreenActive;
    private static WeakReference<ViewGroup> checkedPreview = new WeakReference<>(null);

    // Retro camera body colors for the inline carousel icons (all 31 iOS/Film presets)
    private static final int[] CAMERA_BODY_COLORS = {
        0xFFF2F2F5, // Original
        0xFFE8A866, // CPM35
        0xFFC0CAD8, // Cybershot
        0xFFD9B2A9, // Digicam IXUS
        0xFF28282E, // GRD Street
        0xFFD89A5B, // Classic U
        0xFFCBE6E2, // Inst C
        0xFF8E9A74, // 135 SR
        0xFF5FA87C, // FQS R
        0xFF3E6978, // NT16 Cinema
        0xFFFFB7CE, // Hồng Phấn
        0xFFA8D8F0, // Soda Hàn Quốc
        0xFFEAC8D8, // Paris Mộng Mơ
        0xFF424248, // Tokyo B&W
        0xFF7B2CBF, // Cyberpunk
        0xFFFFD166, // Kodak Gold
        0xFF2B6CB0, // Fuji Classic
        0xFF232328, // Noir B&W
        0xFFF4A261, // Golden Hour
        0xFF4A6FA5, // Blue Hour
        0xFFF48FB1, // CCD / Y2K
        0xFFE8D5F2, // Soft Glow
        0xFF1E293B, // Fisheye
        0xFF3A3A40, // Leica M6
        0xFF4CAF50, // FunSaver
        0xFFEDE7DC, // Polaroid 600
        0xFFB2DFDB, // Instax Mini 12
        0xFFE0A96D, // Portra 400
        0xFF264653, // CineStill 800T
        0xFF6D4C41, // Super 8
        0xFF37474F, // VHS
    };

    private LocketCameraHud() { }

    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        installedActivity = new WeakReference<>(activity);
        attachObserver(activity);
        MAIN.postDelayed(() -> refreshHud(activity), 400L);
        MAIN.postDelayed(() -> refreshHud(activity), 1200L);
        MAIN.postDelayed(() -> refreshHud(activity), 2400L);
    }

    public static void onResume(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        installedActivity = new WeakReference<>(activity);
        attachObserver(activity);
        MAIN.postDelayed(() -> refreshHud(activity), 250L);
        MAIN.postDelayed(() -> refreshHud(activity), 900L);
    }

    public static void collapseCarousel() {
        carouselExpanded = false;
        carouselAnimating = false;
        lastHudState = null;
        Activity activity = installedActivity.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (Looper.myLooper() == Looper.getMainLooper()) {
            removeCarouselHost(activity);
        } else {
            MAIN.post(() -> removeCarouselHost(activity));
        }
    }

    public static boolean isCarouselExpanded() {
        return carouselExpanded;
    }

    static void clipToViewfinderCorners(View view) {
        if (view == null) return;
        view.setClipToOutline(true);
        view.setOutlineProvider(VIEWFINDER_OUTLINE_PROVIDER);
    }

    private static void attachObserver(Activity activity) {
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof ViewGroup)) return;
        if (content.getTag(OBSERVER_TAG_KEY) != null) return;
        content.setTag(OBSERVER_TAG_KEY, Boolean.TRUE);
        ViewTreeObserver vto = content.getViewTreeObserver();
        // Synchronous 120fps RenderNode translation tracking right before every draw frame!
        vto.addOnPreDrawListener(() -> {
            syncHudPositionFast(activity);
            return true;
        });
        vto.addOnGlobalLayoutListener(() -> scheduleRefresh(activity));
    }

    private static void scheduleRefresh(Activity activity) {
        if (refreshScheduled || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        refreshScheduled = true;
        MAIN.postDelayed(() -> {
            refreshScheduled = false;
            refreshHud(activity);
        }, 120L);
    }

    // Only a PreviewView supplied by the CameraX hook may own the camera controls.
    // Compose can keep a preview mounted behind a viewer even when isShown() is true.
    private static ViewGroup cameraPreview(Activity activity) {
        ViewGroup preview = LocketPreviewWarp.getActivePreviewView();
        if (preview == null || activity.getWindow() == null
                || preview.getRootView() != activity.getWindow().getDecorView()) return null;
        return preview;
    }

    private static boolean visibleCamera(ViewGroup preview) {
        if (!preview.isShown() || preview.getWidth() <= 0 || preview.getHeight() <= 0) return false;
        for (View v = preview; v != null; v = v.getParent() instanceof View
                ? (View) v.getParent() : null) {
            if (v.getAlpha() <= 0.01f) return false;
        }
        return hasCameraSurface(preview) && preview.getGlobalVisibleRect(TMP_VIS_RECT)
            && TMP_VIS_RECT.width() >= preview.getWidth() * 0.9f
            && TMP_VIS_RECT.height() >= preview.getHeight() * 0.9f;
    }

    private static boolean hasCameraSurface(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child.getTag() == HUD_ROOT_TAG || child.getVisibility() != View.VISIBLE
                    || child.getAlpha() <= 0.01f) continue;
            if (child instanceof android.view.TextureView
                    && ((android.view.TextureView) child).isAvailable()) return true;
            if (child instanceof android.view.SurfaceView) {
                android.view.Surface surface = ((android.view.SurfaceView) child).getHolder().getSurface();
                if (surface != null && surface.isValid()) return true;
            }
            if (child instanceof ViewGroup && hasCameraSurface((ViewGroup) child)) return true;
        }
        return false;
    }

    private static void syncHudPositionFast(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View contentView = activity.findViewById(android.R.id.content);
        ViewGroup content = (contentView instanceof ViewGroup) ? (ViewGroup) contentView : null;
        ViewGroup preview = cameraPreview(activity);
        if (preview == null) {
            removeCarouselHost(content);
            restoreBrightness(activity);
            return;
        }
        View hud = findByTag(preview, HUD_ROOT_TAG);
        if (hud == null) {
            removeCarouselHost(content);
            // CameraX can replace all PreviewView children when switching lenses.
            if (visibleCamera(preview)) scheduleRefresh(activity);
            return;
        }
        if (content == null) return;
        preview.getLocationOnScreen(TMP_PV_LOC);
        boolean visible = visibleCamera(preview) && isCameraScreenActiveFast(activity,
                content, preview, TMP_PV_LOC[1] + preview.getHeight());
        if (!visible) {
            if (hud.getVisibility() != View.GONE) {
                hud.setBackground(null);
                hud.setVisibility(View.GONE);
                restoreBrightness(activity);
            }
            if (carouselExpanded || findByTag(content, CAROUSEL_HOST_TAG) != null) {
                collapseCarousel();
                removeCarouselHost(content);
            }
            return;
        }
        if (hud.getVisibility() != View.VISIBLE) {
            if (!carouselExpanded) {
                removeCarouselHost(content);
            }
            // Populate controls again before showing a reused camera.
            scheduleRefresh(activity);
            return;
        }
        View carouselHost = findByTag(content, CAROUSEL_HOST_TAG);
        if (!carouselExpanded && carouselHost != null) {
            content.removeView(carouselHost);
            carouselHost = null;
        }
        boolean pbActive = LocketPhotobooth.isSessionActive();
        if (carouselHost != null || pbActive) {
            content.getLocationOnScreen(TMP_CONTENT_LOC);
            int relLeft = TMP_PV_LOC[0] - TMP_CONTENT_LOC[0];
            int relTop = TMP_PV_LOC[1] - TMP_CONTENT_LOC[1];
            int pvW = preview.getWidth();
            int pvH = preview.getHeight();
            if (carouselHost != null) {
                syncCarouselHostPositionFast(carouselHost, relLeft, relTop, pvW, pvH);
            }
            if (pbActive) {
                LocketPhotobooth.syncOverlayPositionFast(relLeft, relTop, pvW, pvH);
            }
        }
    }

    public static void refreshHud(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            attachObserver(activity);

            View contentView = activity.findViewById(android.R.id.content);
            if (!(contentView instanceof ViewGroup)) return;
            ViewGroup content = (ViewGroup) contentView;

            ViewGroup preview = cameraPreview(activity);
            if (preview == null) {
                removeCarouselHost(content);
                return;
            }
            FrameLayout hudRoot = ensureHudRoot(activity, preview);
            int[] pvLoc = new int[2];
            preview.getLocationOnScreen(pvLoc);
            int pvW = preview.getWidth();
            int pvH = preview.getHeight();
            lastCameraScreenActive = visibleCamera(preview)
                && hasCameraShutterInCompose(activity, content, pvLoc[1] + pvH);
            checkedPreview = new WeakReference<>(preview);
            lastCameraScreenCheckMs = android.os.SystemClock.uptimeMillis();
            if (!lastCameraScreenActive) {
                hudRoot.setBackground(null);
                hudRoot.setVisibility(View.GONE);
                collapseCarousel();
                removeCarouselHost(content);
                restoreBrightness(activity);
                return;
            }
            applyBrightnessBoost(activity);
            boolean pbActive = LocketPhotobooth.isSessionActive();
            if (preview.getChildAt(preview.getChildCount() - 1) != hudRoot) hudRoot.bringToFront();
            hudRoot.setVisibility(View.VISIBLE);
            measureNativeButtonMetrics(activity, content, preview, pvLoc[0], pvLoc[1], pvW, pvH);
            LocketPreviewWarp.applyLiveEffect(preview);
            ensureLiveFrameOverlay(activity, hudRoot, pbActive);
            ensureLiveAnimatedOverlay(activity, hudRoot, pbActive);
            ensureGridOverlay(hudRoot);
            ensureTimerPill(activity, hudRoot, pbActive);
            ensureHudControl(activity, content, preview, hudRoot, pbActive);
            if (pbActive) {
                LocketPhotobooth.syncOverlayWithPreview(activity, preview);
            }
        });
    }

    /**
     * Dynamically aligns our Timer and Filter buttons to Locket's native top-left Flash
     * and bottom-left Photo/Video buttons (reading Compose Semantics bounds when available,
     * falling back to symmetric 44dp/16dp concentric defaults).
     */
    private static void measureNativeButtonMetrics(
        Activity activity,
        ViewGroup content,
        ViewGroup preview,
        int pvLeft,
        int pvTop,
        int pvW,
        int pvH
    ) {
        String key = pvW + "x" + pvH;
        if (key.equals(METRICS.cacheKey) && METRICS.topBtnSize > 0) {
            return;
        }
        // Calibrated symmetric defaults matching Locket 2.4.1 Compose viewfinder
        METRICS.topBtnSize = dp(activity, 44);
        METRICS.topMargin = dp(activity, 16);
        METRICS.topSideMargin = dp(activity, 16);
        METRICS.bottomBtnSize = dp(activity, 42);
        METRICS.bottomMargin = dp(activity, 16);
        METRICS.bottomSideMargin = dp(activity, 16);
        METRICS.cacheKey = key;

        try {
            View composeView = findComposeView(content);
            if (composeView == null) return;
            AccessibilityNodeProvider provider = composeView.getAccessibilityNodeProvider();
            if (provider == null) return;
            AccessibilityNodeInfo root = provider.createAccessibilityNodeInfo(
                AccessibilityNodeProvider.HOST_VIEW_ID);
            if (root == null) return;

            Rect pvRect = new Rect(pvLeft, pvTop, pvLeft + pvW, pvTop + pvH);
            Rect bestTopLeft = null;
            Rect bestBottomLeft = null;
            List<AccessibilityNodeInfo> queue = new ArrayList<>();
            queue.add(root);
            int visited = 0;
            int minBtn = dp(activity, 28);
            int maxBtn = dp(activity, 64);

            while (!queue.isEmpty() && visited < 110) {
                AccessibilityNodeInfo node = queue.remove(0);
                visited++;
                if (node == null) continue;
                try {
                    Rect b = new Rect();
                    node.getBoundsInScreen(b);
                    int bw = b.width();
                    int bh = b.height();
                    if (bw >= minBtn && bw <= maxBtn && bh >= minBtn && bh <= maxBtn
                            && pvRect.contains(b.centerX(), b.centerY())
                            && (node.isClickable() || node.getContentDescription() != null)) {
                        int cx = b.centerX() - pvLeft;
                        int cy = b.centerY() - pvTop;
                        if (cx < pvW / 3 && cy < pvH / 4) {
                            if (bestTopLeft == null || b.left < bestTopLeft.left) {
                                bestTopLeft = new Rect(b);
                            }
                        } else if (cx < pvW / 3 && cy > pvH * 3 / 4) {
                            if (bestBottomLeft == null || b.bottom > bestBottomLeft.bottom) {
                                bestBottomLeft = new Rect(b);
                            }
                        }
                    }
                    int count = node.getChildCount();
                    for (int i = 0; i < count && visited + queue.size() < 120; i++) {
                        AccessibilityNodeInfo child = node.getChild(i);
                        if (child != null) queue.add(child);
                    }
                } finally {
                    node.recycle();
                }
            }
            for (AccessibilityNodeInfo rem : queue) {
                if (rem != null) rem.recycle();
            }

            if (bestTopLeft != null) {
                int sz = Math.max(dp(activity, 38), Math.min(dp(activity, 48), bestTopLeft.height()));
                int tm = Math.max(dp(activity, 10), Math.min(dp(activity, 30), bestTopLeft.top - pvTop));
                int sm = Math.max(dp(activity, 10), Math.min(dp(activity, 30), bestTopLeft.left - pvLeft));
                METRICS.topBtnSize = sz;
                METRICS.topMargin = tm;
                METRICS.topSideMargin = sm;
                METRICS.bottomSideMargin = sm;
            }
            if (bestBottomLeft != null) {
                int sz = Math.max(dp(activity, 36), Math.min(dp(activity, 46), bestBottomLeft.height()));
                int bm = Math.max(dp(activity, 10), Math.min(dp(activity, 30), (pvTop + pvH) - bestBottomLeft.bottom));
                int sm = Math.max(dp(activity, 10), Math.min(dp(activity, 30), bestBottomLeft.left - pvLeft));
                METRICS.bottomBtnSize = sz;
                METRICS.bottomMargin = bm;
                METRICS.bottomSideMargin = sm;
            }
            lastTimerState = null;
            lastHudState = null;
        } catch (Throwable ignored) {
        }
    }

    private static boolean isCameraScreenActiveFast(Activity activity, ViewGroup content, ViewGroup preview, int previewBottomScreenY) {
        long now = android.os.SystemClock.uptimeMillis();
        if (checkedPreview.get() == preview && now - lastCameraScreenCheckMs < 100L) {
            return lastCameraScreenActive;
        }
        checkedPreview = new WeakReference<>(preview);
        lastCameraScreenCheckMs = now;
        lastCameraScreenActive = hasCameraShutterInCompose(activity, content, previewBottomScreenY);
        return lastCameraScreenActive;
    }

    /**
     * Ensures the Camera HUD only appears on Locket's live camera screen (where the bottom-center
     * circular shutter button is visible below the viewfinder) and stays hidden on the Photo Viewer
     * opened from home-screen widgets or History.
     */
    private static boolean hasCameraShutterInCompose(
        Activity activity,
        ViewGroup content,
        int previewBottomScreenY
    ) {
        try {
            View composeView = findComposeView(content);
            if (composeView == null) return true;
            AccessibilityNodeProvider provider = composeView.getAccessibilityNodeProvider();
            if (provider == null) return true;
            AccessibilityNodeInfo root = provider.createAccessibilityNodeInfo(
                AccessibilityNodeProvider.HOST_VIEW_ID);
            if (root == null) return true;

            int screenW = activity.getResources().getDisplayMetrics().widthPixels;
            int minShutter = dp(activity, 60);
            int maxShutter = dp(activity, 114);
            int centerTol = dp(activity, 28);
            int minTopY = previewBottomScreenY - dp(activity, 12);

            List<AccessibilityNodeInfo> queue = new ArrayList<>();
            queue.add(root);
            int visited = 0;
            boolean foundShutter = false;
            boolean replyField = false;
            int belowButtons = 0;
            while (!queue.isEmpty() && visited < 120) {
                AccessibilityNodeInfo node = queue.remove(0);
                visited++;
                if (node == null) continue;
                try {
                    if (node.isVisibleToUser() && node.isEditable()) {
                        Rect editor = new Rect();
                        node.getBoundsInScreen(editor);
                        if (editor.top >= minTopY) replyField = true;
                    }
                    if (node.isVisibleToUser() && node.isClickable()) {
                        Rect b = new Rect();
                        node.getBoundsInScreen(b);
                        int bw = b.width();
                        int bh = b.height();
                        if (b.top >= minTopY && bw > 0 && bh > 0) belowButtons++;
                        if (bw >= minShutter && bw <= maxShutter
                                && bh >= minShutter && bh <= maxShutter
                                && Math.abs(bw - bh) <= dp(activity, 18)
                                && b.top >= minTopY
                                && Math.abs(b.centerX() - screenW / 2) <= centerTol) {
                            foundShutter = true;
                        }
                    }
                    int count = node.getChildCount();
                    for (int i = 0; i < count && visited + queue.size() < 120; i++) {
                        AccessibilityNodeInfo child = node.getChild(i);
                        if (child != null) queue.add(child);
                    }
                } finally {
                    node.recycle();
                }
            }
            for (AccessibilityNodeInfo rem : queue) {
                if (rem != null) rem.recycle();
            }
            // A reaction strip must not be mistaken for the shutter. On builds
            // without exposed semantics the preview itself still clips/owns the HUD.
            return !replyField && belowButtons < 7 && (foundShutter || belowButtons == 0);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static View findComposeView(ViewGroup group) {
        if (group == null || group.getTag() == HUD_ROOT_TAG || group.getTag() == CAROUSEL_HOST_TAG) return null;
        if (group.getClass().getName().contains("AndroidComposeView")) return group;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) {
                View found = findComposeView((ViewGroup) child);
                if (found != null) return found;
            }
        }
        return null;
    }

    static boolean isPreviewVisiblyOnScreen(ViewGroup preview) {
        if (!preview.isAttachedToWindow() || !preview.isShown()
                || preview.getWidth() <= 0 || preview.getHeight() <= 0) {
            return false;
        }
        Rect vis = new Rect();
        if (!preview.getGlobalVisibleRect(vis)) {
            return false;
        }
        return vis.width() >= preview.getWidth() / 3
            && vis.height() >= preview.getHeight() / 3;
    }

    private static FrameLayout ensureHudRoot(Activity activity, ViewGroup preview) {
        View existing = findByTag(preview, HUD_ROOT_TAG);
        if (existing instanceof FrameLayout) {
            return (FrameLayout) existing;
        }
        FrameLayout hudRoot = new FrameLayout(activity);
        hudRoot.setTag(HUD_ROOT_TAG);
        hudRoot.setClickable(false);
        hudRoot.setFocusable(false);
        hudRoot.setVisibility(View.GONE);
        clipToViewfinderCorners(hudRoot);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        preview.addView(hudRoot, lp);
        lastTimerState = null;
        lastHudState = null;
        lastFrameOverlayState = null;
        return hudRoot;
    }

    /**
     * Lightweight viewfinder-clipped overlay mounted directly on android.R.id.content ONLY while
     * the inline filter carousel is expanded, so the opaque filter capsule renders above Locket's
     * Compose bottom buttons (Photo/Video & Zoom) at the exact same bottom row without jumping.
     */
    private static FrameLayout ensureCarouselHost(Activity activity, ViewGroup content, ViewGroup preview) {
        View existing = findByTag(content, CAROUSEL_HOST_TAG);
        FrameLayout host;
        if (existing instanceof FrameLayout) {
            host = (FrameLayout) existing;
        } else {
            if (existing != null) content.removeView(existing);
            host = new FrameLayout(activity);
            host.setTag(CAROUSEL_HOST_TAG);
            host.setClickable(false);
            host.setFocusable(false);
            clipToViewfinderCorners(host);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                Math.max(1, preview.getWidth()), Math.max(1, preview.getHeight()));
            lp.gravity = Gravity.TOP | Gravity.START;
            content.addView(host, lp);
        }
        content.getLocationOnScreen(TMP_CONTENT_LOC);
        preview.getLocationOnScreen(TMP_PV_LOC);
        syncCarouselHostPositionFast(host,
            TMP_PV_LOC[0] - TMP_CONTENT_LOC[0],
            TMP_PV_LOC[1] - TMP_CONTENT_LOC[1],
            preview.getWidth(),
            preview.getHeight());
        if (host.getVisibility() != View.VISIBLE) {
            host.setVisibility(View.VISIBLE);
        }
        if (content.getChildAt(content.getChildCount() - 1) != host) {
            host.bringToFront();
        }
        return host;
    }

    private static void syncCarouselHostPositionFast(View host, int relLeft, int relTop, int pvW, int pvH) {
        if (host == null || host.getParent() == null || pvW <= 0 || pvH <= 0) return;
        if (host.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) host.getLayoutParams();
            if (flp.width != pvW || flp.height != pvH || flp.leftMargin != 0 || flp.topMargin != 0) {
                flp.gravity = Gravity.TOP | Gravity.START;
                flp.width = pvW;
                flp.height = pvH;
                flp.leftMargin = 0;
                flp.topMargin = 0;
                host.setLayoutParams(flp);
            }
        }
        if (host.getTranslationX() != relLeft) host.setTranslationX(relLeft);
        if (host.getTranslationY() != relTop) host.setTranslationY(relTop);
    }

    private static void removeCarouselHost(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View content = activity.findViewById(android.R.id.content);
        if (content instanceof ViewGroup) {
            removeCarouselHost((ViewGroup) content);
        }
    }

    private static void removeCarouselHost(ViewGroup content) {
        if (content == null) return;
        View existing = findByTag(content, CAROUSEL_HOST_TAG);
        if (existing != null) {
            content.removeView(existing);
        }
    }

    static ViewGroup findPreviewView(Activity activity) {
        ViewGroup tracked = LocketPreviewWarp.getActivePreviewView();
        if (tracked != null && isPreviewVisiblyOnScreen(tracked)) return tracked;
        if (activity == null) return null;
        View root = activity.findViewById(android.R.id.content);
        if (!(root instanceof ViewGroup)) return null;
        ViewGroup scanned = scanForPreview((ViewGroup) root);
        return scanned != null ? scanned : tracked;
    }

    private static ViewGroup scanForPreview(ViewGroup group) {
        if (group.getTag() == HUD_ROOT_TAG || group.getTag() == CAROUSEL_HOST_TAG) return null;
        String name = group.getClass().getName();
        if ((name.contains("PreviewView") || hasSurfaceProviderMethod(group))
                && group.getVisibility() == View.VISIBLE && group.getWidth() > 0) {
            return group;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) {
                ViewGroup found = scanForPreview((ViewGroup) child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean hasSurfaceProviderMethod(ViewGroup group) {
        try {
            group.getClass().getMethod("getSurfaceProvider");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static WeakReference<Window> boosted = new WeakReference<>(null);
    private static float priorBrightness;

    private static void restoreBrightness(Activity activity) {
        Window window = boosted.get();
        if (window == null || activity.getWindow() != window) return;
        boosted.clear();
        WindowManager.LayoutParams lp = window.getAttributes();
        if (lp.screenBrightness == 1f) {
            lp.screenBrightness = priorBrightness;
            window.setAttributes(lp);
        }
    }

    private static void applyBrightnessBoost(Activity activity) {
        if (activity.getWindow() == null) return;
        WindowManager.LayoutParams lp = activity.getWindow().getAttributes();
        if (!LocketSettings.isBrightnessBoostEnabled()) {
            restoreBrightness(activity);
            return;
        }
        if (boosted.get() != activity.getWindow()) {
            priorBrightness = lp.screenBrightness;
            boosted = new WeakReference<>(activity.getWindow());
        }
        if (lp.screenBrightness != 1f) {
            lp.screenBrightness = 1f;
            activity.getWindow().setAttributes(lp);
        }
    }

    // A camera-local background stays behind frames and controls. It cannot be
    // composited into the stored bitmap or cover a separate photo viewer.
    static void updatePreviewTint(ViewGroup preview, String id, boolean enabled, boolean rendered) {
        View hud = findByTag(preview, HUD_ROOT_TAG);
        if (hud == null) return;
        boolean show = enabled && !rendered && preview == LocketPreviewWarp.getActivePreviewView()
            && checkedPreview.get() == preview && lastCameraScreenActive
            && hud.getVisibility() == View.VISIBLE && visibleCamera(preview)
            && !LocketPhotobooth.isSessionActive();
        if (!show) {
            if (hud.getBackground() != null) hud.setBackground(null);
            return;
        }
        LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor(id);
        int[] rgb = LocketFilmStyle.applyToPixel(preset, 200, 180, 160, 50, 50, 100, 100);
        int alpha = preset.saturation <= 0.01 ? 0x36 : 0x24;
        hud.setBackgroundColor(Color.argb(alpha, rgb[0], rgb[1], rgb[2]));
    }

    /**
     * Live transparent WebP frame overlay (Idol cutouts, mascots, magazine, REC, etc.)
     * drawn directly on top of the camera viewfinder and composited onto every captured photo.
     */
    private static void ensureLiveFrameOverlay(Activity activity, FrameLayout hudRoot, boolean pbActive) {
        View existing = findByTag(hudRoot, FRAME_OVERLAY_TAG);
        String frameId = LocketSettings.getCameraFrameId();
        boolean show = !pbActive
            && LocketSettings.cameraPatchRegistered()
            && LocketOverlayFrames.isActive(frameId);
        if (!show) {
            if (existing != null) existing.setVisibility(View.GONE);
            lastFrameOverlayState = null;
            return;
        }
        String state = LocketOverlayFrames.getOverlayStateKey(activity, frameId);
        ImageView iv;
        if (existing instanceof ImageView) {
            iv = (ImageView) existing;
            if (state.equals(lastFrameOverlayState) && iv.getVisibility() == View.VISIBLE) {
                return;
            }
        } else {
            if (existing != null) hudRoot.removeView(existing);
            iv = new ImageView(activity);
            iv.setTag(FRAME_OVERLAY_TAG);
            iv.setClickable(false);
            iv.setFocusable(false);
            iv.setScaleType(ImageView.ScaleType.FIT_XY);
            clipToViewfinderCorners(iv);
            hudRoot.addView(iv, 0,
                new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        Bitmap bmp = LocketOverlayFrames.loadFullBitmap(activity, frameId);
        if (bmp != null && !bmp.isRecycled()) {
            iv.setImageBitmap(bmp);
            iv.setVisibility(View.VISIBLE);
            lastFrameOverlayState = state;
        } else {
            iv.setVisibility(View.GONE);
            lastFrameOverlayState = null;
            // Frame is not cached on device yet -> fetch asynchronously and refresh viewfinder
            LocketOverlayFrames.loadFullBitmapAsync(activity, frameId, () -> refreshHud(activity));
        }
    }

    /**
     * Live 4-second looping animated theme overlay (Trăng Opal, Sakura, Volt, An Nhiên, Thủy Triều)
     * with optional custom signature text rendered smoothly on top of the viewfinder.
     */
    private static void ensureLiveAnimatedOverlay(Activity activity, FrameLayout hudRoot, boolean pbActive) {
        View existing = findByTag(hudRoot, ANIM_OVERLAY_TAG);
        String animId = LocketSettings.getAnimatedFrameId();
        boolean show = !pbActive
            && LocketSettings.cameraPatchRegistered()
            && LocketAnimatedFrames.isActive(animId);
        if (!show) {
            if (existing != null) existing.setVisibility(View.GONE);
            return;
        }
        LocketAnimatedFrames.AnimatedFrameView animView;
        if (existing instanceof LocketAnimatedFrames.AnimatedFrameView) {
            animView = (LocketAnimatedFrames.AnimatedFrameView) existing;
        } else {
            if (existing != null) hudRoot.removeView(existing);
            animView = new LocketAnimatedFrames.AnimatedFrameView(activity);
            animView.setTag(ANIM_OVERLAY_TAG);
            clipToViewfinderCorners(animView);
            int insertIdx = 0;
            if (findByTag(hudRoot, FRAME_OVERLAY_TAG) != null) insertIdx++;
            hudRoot.addView(animView, Math.min(insertIdx, hudRoot.getChildCount()),
                new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        animView.setVisibility(View.VISIBLE);
        animView.setThemeAndSignature(animId, LocketSettings.getFrameSignature());
    }

    private static void ensureGridOverlay(ViewGroup container) {
        View existing = findByTag(container, GRID_TAG);
        boolean show = LocketSettings.isGridOverlayEnabled();
        if (!show) {
            if (existing != null) existing.setVisibility(View.GONE);
            return;
        }
        if (existing == null) {
            GridView grid = new GridView(container.getContext());
            grid.setTag(GRID_TAG);
            grid.setClickable(false);
            grid.setFocusable(false);
            clipToViewfinderCorners(grid);
            container.addView(grid, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Top-center Timer button aligned dead-level with Locket's top-left Flash button.
     */
    private static void ensureTimerPill(Activity activity, ViewGroup container, boolean pbActive) {
        View existing = findByTag(container, TIMER_TAG);
        if (pbActive || !LocketSettings.isCameraTimerEnabled()) {
            if (existing != null) container.removeView(existing);
            lastTimerState = null;
            return;
        }

        int sec = LocketSettings.getCameraTimerSec();
        boolean armed = sec > 0;
        int btnH = METRICS.topBtnSize > 0 ? METRICS.topBtnSize : dp(activity, 44);
        int topM = METRICS.topMargin > 0 ? METRICS.topMargin : dp(activity, 16);
        String state = "center:" + sec + ":" + btnH + ":" + topM;
        if (existing != null && state.equals(lastTimerState)) {
            return;
        }
        lastTimerState = state;
        if (existing != null) container.removeView(existing);

        TextView pill = new TextView(activity);
        pill.setTag(TIMER_TAG);
        pill.setText(armed ? ("⏱ " + sec + "s") : "⏱");
        pill.setGravity(Gravity.CENTER);
        pill.setSingleLine(true);
        pill.setIncludeFontPadding(false);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, armed ? 13.5f : 17f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(armed ? 0xFF111113 : 0xFFF5F5F7);
        int hPad = armed ? dp(activity, 14) : 0;
        pill.setPadding(hPad, 0, hPad, 0);
        pill.setMinWidth(btnH);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(armed ? 0xEEFFB000 : 0x88141417);
        bg.setCornerRadius(dp(activity, 999));
        bg.setStroke(dp(activity, 1), armed ? 0xFFFFFFFF : 0x44FFFFFF);
        pill.setBackground(bg);

        pill.setOnClickListener(v -> {
            int cur = LocketSettings.getCameraTimerSec();
            int next = cur <= 0 ? 3 : (cur == 3 ? 5 : (cur == 5 ? 10 : 0));
            LocketSettings.setInt(LocketSettings.KEY_CAMERA_TIMER_SEC, next);
            refreshHud(activity);
        });

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            armed ? ViewGroup.LayoutParams.WRAP_CONTENT : btnH, btnH);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp.topMargin = topM;
        container.addView(pill, lp);
    }

    static void showCountdownView(Activity activity, int secondsLeft, Runnable onCancel) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ViewGroup preview = cameraPreview(activity);
        if (preview == null) return;
        FrameLayout hudRoot = ensureHudRoot(activity, preview);
        if (hudRoot.getVisibility() != View.VISIBLE) return;

        View existing = findByTag(hudRoot, COUNTDOWN_TAG);
        LinearLayout box;
        TextView numberTv;
        if (existing instanceof LinearLayout && ((LinearLayout) existing).getChildCount() >= 2) {
            box = (LinearLayout) existing;
            numberTv = (TextView) box.getChildAt(0);
        } else {
            if (existing != null) hudRoot.removeView(existing);
            box = new LinearLayout(activity);
            box.setTag(COUNTDOWN_TAG);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);

            numberTv = new TextView(activity);
            numberTv.setTextColor(0xFFFFFFFF);
            numberTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 68f);
            numberTv.setTypeface(Typeface.DEFAULT_BOLD);
            numberTv.setGravity(Gravity.CENTER);
            numberTv.setShadowLayer(12f, 0f, 3f, 0xBB000000);
            box.addView(numberTv);

            TextView cancelPill = new TextView(activity);
            cancelPill.setText("✕ Hủy hẹn giờ");
            cancelPill.setTextColor(0xFFF5F5F7);
            cancelPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            cancelPill.setTypeface(Typeface.DEFAULT_BOLD);
            cancelPill.setPadding(dp(activity, 14), dp(activity, 6), dp(activity, 14), dp(activity, 6));
            GradientDrawable cBg = new GradientDrawable();
            cBg.setColor(0xBB141417);
            cBg.setCornerRadius(dp(activity, 999));
            cBg.setStroke(1, 0x44FFFFFF);
            cancelPill.setBackground(cBg);
            cancelPill.setOnClickListener(v -> {
                if (onCancel != null) onCancel.run();
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.topMargin = dp(activity, 6);
            box.addView(cancelPill, cLp);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.CENTER;
            hudRoot.addView(box, lp);
        }

        numberTv.setText(String.valueOf(secondsLeft));
        numberTv.setScaleX(1.22f);
        numberTv.setScaleY(1.22f);
        numberTv.setAlpha(0.75f);
        numberTv.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(240L).start();
        box.bringToFront();
    }

    static void hideCountdownView(Activity activity) {
        if (activity == null) return;
        ViewGroup preview = cameraPreview(activity);
        if (preview == null) return;
        View hudRoot = findByTag(preview, HUD_ROOT_TAG);
        if (!(hudRoot instanceof ViewGroup)) return;
        View existing = findByTag((ViewGroup) hudRoot, COUNTDOWN_TAG);
        if (existing != null) {
            ((ViewGroup) hudRoot).removeView(existing);
        }
    }

    /**
     * Bottom-right collapsed floating button (switches to a slim frosted-glass right-edge tab
     * when a live frame is active so it never blocks frame artwork) OR expanded opaque inline
     * camera carousel (cleanly hides Locket's bottom-left Photo/Video toggle while open and
     * preserves horizontal scroll position without jumping back to index 0).
     */
    private static void ensureHudControl(
        Activity activity,
        ViewGroup content,
        ViewGroup preview,
        ViewGroup container,
        boolean pbActive
    ) {
        boolean cameraEnabled = LocketSettings.cameraPatchRegistered();
        boolean photoboothEnabled = LocketSettings.photoboothPatchRegistered();
        View existingFab = findByTag(container, HUD_TAG);
        if (pbActive || (!cameraEnabled && !photoboothEnabled)) {
            if (existingFab != null) existingFab.setVisibility(View.GONE);
            carouselExpanded = false;
            carouselAnimating = false;
            removeCarouselHost(content);
            lastHudState = null;
            return;
        }

        String activeStyle = LocketFilmStyle.presetFor(LocketSettings.getFilmStyleId()).id;
        String activeFrame = LocketSettings.getCameraFrameId();
        String activeAnim = LocketSettings.getAnimatedFrameId();
        String activeBeauty = LocketSettings.getBeautyPresetId();
        int pbCount = photoboothEnabled ? LocketSettings.getPhotoboothCount() : 0;
        boolean frameActive = cameraEnabled
            && (LocketOverlayFrames.isActive(activeFrame) || LocketAnimatedFrames.isActive(activeAnim));
        int fabSize = METRICS.bottomBtnSize > 0 ? METRICS.bottomBtnSize : dp(activity, 42);
        int fabBotM = METRICS.bottomMargin > 0 ? METRICS.bottomMargin : dp(activity, 16);
        int fabSideM = METRICS.bottomSideMargin > 0 ? METRICS.bottomSideMargin : dp(activity, 16);

        // Structural state intentionally excludes activeStyle when carousel is expanded so
        // tapping any filter updates selection in-place without resetting scroll position!
        String structuralState = cameraEnabled + ":" + photoboothEnabled + ":" + carouselExpanded
            + ":" + (carouselExpanded ? "open" : (activeStyle + "|" + activeBeauty))
            + ":" + frameActive + ":" + pbCount
            + ":" + fabSize + ":" + fabBotM + ":" + fabSideM;

        if (!carouselExpanded) {
            removeCarouselHost(content);
            if (existingFab != null && structuralState.equals(lastHudState)) {
                return;
            }
            lastHudState = structuralState;
            if (existingFab != null) {
                container.removeView(existingFab);
            }

            boolean filterActive = cameraEnabled
                && (!LocketFilmStyle.ORIGINAL_ID.equals(activeStyle)
                    || LocketBeautyEngine.isActive(activeBeauty));
            boolean anyActive = filterActive || frameActive || pbCount > 0;

            FrameLayout fab = new FrameLayout(activity);
            fab.setTag(HUD_TAG);

            if (frameActive) {
                // Slim translucent edge-docked tab on right-center so it NEVER blocks any frame corner/footer
                fab.setAlpha(0.82f);
                GradientDrawable tabBg = new GradientDrawable();
                tabBg.setColor(0x88141418);
                float rad = dp(activity, 14);
                tabBg.setCornerRadii(new float[]{rad, rad, 0f, 0f, 0f, 0f, rad, rad});
                tabBg.setStroke(dp(activity, 1), 0x38FFFFFF);
                fab.setBackground(tabBg);
                fab.setElevation(dp(activity, 4));

                FilterStackIconView icon = new FilterStackIconView(activity, false);
                FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                    dp(activity, 18), dp(activity, 18), Gravity.CENTER);
                fab.addView(icon, iconLp);

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    dp(activity, 28), dp(activity, 48));
                lp.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
                lp.rightMargin = 0;
                container.addView(fab, lp);
            } else {
                GradientDrawable fabBg = new GradientDrawable();
                fabBg.setShape(GradientDrawable.OVAL);
                fabBg.setColor(anyActive ? 0xEEFFB000 : 0x8C18181C);
                fabBg.setStroke(dp(activity, 1), anyActive ? 0xFFFFFFFF : 0x2EFFFFFF);
                fab.setBackground(fabBg);
                fab.setElevation(dp(activity, 4));

                FilterStackIconView icon = new FilterStackIconView(activity, anyActive);
                FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                    dp(activity, 22), dp(activity, 22), Gravity.CENTER);
                fab.addView(icon, iconLp);

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(fabSize, fabSize);
                lp.gravity = Gravity.BOTTOM | Gravity.END;
                lp.rightMargin = fabSideM;
                lp.bottomMargin = fabBotM;
                container.addView(fab, lp);
            }

            fab.setOnClickListener(v -> {
                if (carouselAnimating) return;
                carouselExpanded = true;
                lastHudState = null;
                refreshHud(activity);
            });
            fab.setOnLongClickListener(v -> {
                showFilterAndPhotoboothSheet(activity);
                return true;
            });
            return;
        }

        // Expanded floating opaque camera capsule: [ ✕ | cam1 cam2 cam3 ... | filter ]
        // Mounted inside CAROUSEL_HOST_TAG above AndroidComposeView at the exact same bottom row
        // as the FAB so it cleanly covers Locket's Photo/Video & Zoom buttons without jumping up.
        if (existingFab != null) {
            container.removeView(existingFab);
        }
        FrameLayout carouselHost = ensureCarouselHost(activity, content, preview);
        View existingBar = findByTag(carouselHost, HUD_TAG);
        if (existingBar instanceof LinearLayout && structuralState.equals(lastHudState)) {
            updateCarouselSelectionInPlace(activity, (LinearLayout) existingBar, activeStyle);
            return;
        }
        lastHudState = structuralState;
        if (existingBar != null) {
            carouselHost.removeView(existingBar);
        }

        LinearLayout bar = new LinearLayout(activity);
        bar.setTag(HUD_TAG);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setClickable(true);
        bar.setFocusable(true);
        bar.setElevation(dp(activity, 8));
        bar.setClipChildren(true);
        bar.setClipToPadding(true);
        int circleSize = Math.max(dp(activity, 36), Math.min(dp(activity, 40), fabSize));
        int barMinH = Math.max(dp(activity, 52), fabSize + dp(activity, 10));
        bar.setMinimumHeight(barMinH);
        bar.setPadding(dp(activity, 8), dp(activity, 6), dp(activity, 8), dp(activity, 6));
        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(0xFF16161B);
        barBg.setCornerRadius(dp(activity, 26));
        barBg.setStroke(dp(activity, 1), 0x2EFFFFFF);
        bar.setBackground(barBg);

        // Left circular close button (✕)
        TextView closeBtn = circleIconBtn(activity, "✕", false);
        closeBtn.setElevation(dp(activity, 4));
        closeBtn.setOnClickListener(v -> {
            if (carouselAnimating) return;
            carouselAnimating = true;
            bar.animate()
                .alpha(0f)
                .translationX(dp(activity, 44))
                .setDuration(200L)
                .setInterpolator(new android.view.animation.AccelerateInterpolator(1.4f))
                .withEndAction(() -> {
                    carouselAnimating = false;
                    if (carouselExpanded) {
                        carouselExpanded = false;
                        lastHudState = null;
                        removeCarouselHost(activity);
                        refreshHud(activity);
                    }
                })
                .start();
        });
        bar.addView(closeBtn, new LinearLayout.LayoutParams(circleSize, circleSize));

        // Center horizontal 3D camera icon carousel (strictly clipped inside scroll bounds so
        // scrolling icons never overlap the left ✕ button or right filter button)
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipChildren(true);
        scroll.setClipToPadding(true);
        LinearLayout items = new LinearLayout(activity);
        items.setOrientation(LinearLayout.HORIZONTAL);
        items.setGravity(Gravity.CENTER_VERTICAL);

        LocketFilmStyle.Preset[] presets = LocketFilmStyle.presets();
        for (int i = 0; i < presets.length; i++) {
            LocketFilmStyle.Preset preset = presets[i];
            boolean selected = preset.id.equals(activeStyle);
            int bodyColor = CAMERA_BODY_COLORS[i % CAMERA_BODY_COLORS.length];

            LinearLayout cell = new LinearLayout(activity);
            cell.setTag(preset.id);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(activity, 7), dp(activity, 2), dp(activity, 7), dp(activity, 2));

            MiniCameraView cam = new MiniCameraView(activity, preset.id, bodyColor, selected);
            cell.addView(cam, new LinearLayout.LayoutParams(dp(activity, 46), dp(activity, 36)));

            cell.setOnClickListener(v -> {
                savedCarouselScrollX = scroll.getScrollX();
                LocketSettings.setFilmStyleId(preset.id);
                if (LocketFilmStyle.ORIGINAL_ID.equals(preset.id)) {
                    LocketSettings.setBeautyPresetId(LocketBeautyEngine.NONE_ID);
                }
                updateCarouselSelectionInPlace(activity, bar, preset.id);
                ViewGroup activePreview = cameraPreview(activity);
                if (activePreview != null) {
                    LocketPreviewWarp.applyLiveEffect(activePreview);
                }
            });
            items.addView(cell);
        }
        scroll.addView(items);
        scroll.getViewTreeObserver().addOnScrollChangedListener(() -> {
            if (scroll.isAttachedToWindow()) {
                savedCarouselScrollX = scroll.getScrollX();
            }
        });
        if (savedCarouselScrollX > 0) {
            final int targetX = savedCarouselScrollX;
            scroll.post(() -> scroll.scrollTo(targetX, 0));
        }

        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        sLp.leftMargin = dp(activity, 8);
        sLp.rightMargin = dp(activity, 8);
        bar.addView(scroll, sLp);
        if (cameraEnabled) {
            LinearLayout.LayoutParams off = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, circleSize);
            off.rightMargin = dp(activity, 6);
            bar.addView(filterOffButton(activity, null), off);
        }

        // Right circular Filter Drawer button (stacked-cameras icon)
        FrameLayout sheetBtn = new FrameLayout(activity);
        GradientDrawable sBtnBg = new GradientDrawable();
        sBtnBg.setShape(GradientDrawable.OVAL);
        sBtnBg.setColor(0x8C18181C);
        sBtnBg.setStroke(dp(activity, 1), 0x2EFFFFFF);
        sheetBtn.setBackground(sBtnBg);
        sheetBtn.setElevation(dp(activity, 4));
        FilterStackIconView stackIcon = new FilterStackIconView(activity, false);
        sheetBtn.addView(stackIcon, new FrameLayout.LayoutParams(
            dp(activity, 21), dp(activity, 21), Gravity.CENTER));
        sheetBtn.setOnClickListener(v -> showFilterAndPhotoboothSheet(activity));
        bar.addView(sheetBtn, new LinearLayout.LayoutParams(circleSize, circleSize));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM;
        int sideInset = Math.max(dp(activity, 8), fabSideM - dp(activity, 6));
        int botInset = Math.max(dp(activity, 6), fabBotM - Math.max(dp(activity, 4), (barMinH - fabSize) / 2));
        lp.leftMargin = sideInset;
        lp.rightMargin = sideInset;
        lp.bottomMargin = botInset;
        carouselHost.addView(bar, lp);

        // Smoothly glide the filter strip out from the right button
        bar.setAlpha(0f);
        bar.setTranslationX(dp(activity, 52));
        bar.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(260L)
            .setInterpolator(new android.view.animation.PathInterpolator(0.22f, 1f, 0.36f, 1f))
            .start();
    }

    private static void disableFilters(Activity activity) {
        LocketSettings.setFilmStyleId(LocketFilmStyle.ORIGINAL_ID);
        LocketSettings.setBeautyPresetId(LocketBeautyEngine.NONE_ID);
        savedCarouselScrollX = 0;
        collapseCarousel();
        ViewGroup preview = cameraPreview(activity);
        if (preview != null) LocketPreviewWarp.applyLiveEffect(preview);
        refreshHud(activity);
    }

    private static TextView filterOffButton(Activity activity, Dialog dialog) {
        TextView button = new TextView(activity);
        button.setText(dialog == null ? "Tắt" : "Tắt filter");
        button.setContentDescription("Tắt bộ lọc màu và làm đẹp");
        button.setTextColor(0xFFFFC34A);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setPadding(dp(activity, 10), 0, dp(activity, 10), 0);
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(activity, 24));
        pill.setColor(0x20FFB000);
        pill.setStroke(dp(activity, 1), 0x44FFB000);
        button.setBackground(pill);
        button.setOnClickListener(v -> {
            if (dialog != null) dialog.dismiss();
            disableFilters(activity);
        });
        return button;
    }

    private static void updateCarouselSelectionInPlace(
        Activity activity,
        LinearLayout bar,
        String activeStyle
    ) {
        if (bar == null || bar.getChildCount() < 2) return;
        View mid = bar.getChildAt(1);
        if (!(mid instanceof HorizontalScrollView)) return;
        HorizontalScrollView scroll = (HorizontalScrollView) mid;
        if (scroll.getChildCount() == 0 || !(scroll.getChildAt(0) instanceof LinearLayout)) return;
        LinearLayout items = (LinearLayout) scroll.getChildAt(0);
        for (int i = 0; i < items.getChildCount(); i++) {
            View child = items.getChildAt(i);
            if (!(child instanceof LinearLayout)) continue;
            LinearLayout cell = (LinearLayout) child;
            boolean sel = activeStyle != null && activeStyle.equals(cell.getTag());
            if (cell.getChildCount() >= 1) {
                View camV = cell.getChildAt(0);
                if (camV instanceof MiniCameraView) {
                    ((MiniCameraView) camV).setSelectedState(sel);
                }
            }
        }
    }

    /**
     * Warm dark frosted Bottom Sheet drawer matching the iOS Locket filter picker:
     * 5-column categorized grid (Kỹ thuật số / Phim / Lấy liền / Đặc biệt) with 3D camera icons,
     * followed by Khung & Photobooth strips.
     */
    public static void showFilterAndPhotoboothSheet(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF2201A17);
        float r = dp(activity, 28);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        root.setBackground(bg);
        root.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 14), dp(activity, 16));

        // Drag handle
        View handle = new View(activity);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x55FFFFFF);
        hBg.setCornerRadius(dp(activity, 99));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(activity, 38), dp(activity, 4));
        hLp.gravity = Gravity.CENTER_HORIZONTAL;
        hLp.bottomMargin = dp(activity, 8);
        root.addView(handle, hLp);

        // Minimal top-right Aqua Settings shortcut (keeps top super clean like iOS reference)
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        TextView aquaBtn = new TextView(activity);
        aquaBtn.setText("⚙ Aqua");
        aquaBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        aquaBtn.setTypeface(Typeface.DEFAULT_BOLD);
        aquaBtn.setTextColor(0xFFFFB000);
        aquaBtn.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
        GradientDrawable aBg = new GradientDrawable();
        aBg.setColor(0x20FFB000);
        aBg.setCornerRadius(dp(activity, 999));
        aBg.setStroke(1, 0x44FFB000);
        aquaBtn.setBackground(aBg);
        aquaBtn.setOnClickListener(v -> {
            dialog.dismiss();
            LocketSettingsPage.show(activity);
        });
        if (LocketSettings.cameraPatchRegistered()) {
            header.addView(filterOffButton(activity, dialog), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 40)));
            header.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
        }
        header.addView(aquaBtn);
        root.addView(header);

        ScrollView vertical = new ScrollView(activity);
        vertical.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(activity, 2), 0, dp(activity, 10));

        if (LocketSettings.cameraPatchRegistered()) {
            String activeStyle = LocketFilmStyle.presetFor(LocketSettings.getFilmStyleId()).id;
            LocketFilmStyle.Preset[] allPresets = LocketFilmStyle.presets();

            String[][] groups = {
                {"Kỹ thuật số", LocketFilmStyle.ORIGINAL_ID, "fisheye", "digicam", "cybershot", "bw_noir", "vhs", "grd", "ccd_y2k", "cool_moody"},
                {"Phim", "funsaver", "warm_golden_hour", "cpm35", "classic_u", "film_135sr", "fqs_r", "nt16", "kodak_gold", "fuji_classic", "kx_portra400", "kx_cinestill800t", "leica_m6", "super_8", "tokyo_bw"},
                {"Lấy liền", "polaroid_600", "instax_mini_12", "inst_c"},
                {"Đặc biệt", "soft_glow", "meitu_pink", "soda_kr", "paris_dream", "cyberpunk"}
            };

            for (String[] group : groups) {
                content.addView(sheetCategoryHeader(activity, group[0]));
                List<LocketFilmStyle.Preset> groupItems = new ArrayList<>();
                for (int g = 1; g < group.length; g++) {
                    String id = group[g];
                    for (LocketFilmStyle.Preset p : allPresets) {
                        if (id.equals(p.id)) {
                            groupItems.add(p);
                            break;
                        }
                    }
                }
                addCameraGrid5Col(activity, dialog, content, groupItems, allPresets, activeStyle);
            }

            // Section 1.1: 💄 Làm đẹp & Son (Offline Portrait Beauty)
            content.addView(sectionHeader(activity, "💄 Làm đẹp & Son (Offline)"));
            content.addView(buildBeautyStrip(activity, dialog));

            // Section 1.15: 🌙 Khung động (5 chủ đề + Chữ ký)
            content.addView(buildAnimatedFramesSection(activity, dialog));

            // Section 1.18: 🖼️ Kho 323 Khung & 9 Chủ đề (Offline WebP + Photobooth)
            content.addView(buildElingoCatalogSection(activity, dialog));

            // Section 1.2: ✨ Tính Năng Locket (Live Dynamic Overlays: Thứ, Giờ, Xóa Phông, Quẻ, Tử Vi)
            String activeFrameId = LocketSettings.getCameraFrameId();
            content.addView(sectionHeader(activity, "✨ Tính Năng Locket (Live)"));
            content.addView(buildOverlayFrameStrip(
                activity, dialog, LocketOverlayFrames.CAT_FEATURE, activeFrameId, true));

            // Section 1.3: 📸 Photobooth Locket.vn (Signature Gold 4ô / v3 / 3ô / 2ô ngang / 2ô dọc / 1ô)
            if (LocketSettings.photoboothPatchRegistered()) {
                content.addView(sectionHeader(activity, "📸 Photobooth Locket.vn"));
                content.addView(buildLocketVnQuickStrip(activity, dialog, activeFrameId));
            }

            // Section 1.4: 🎀 Khung 1 Ô Trend & Cute (WebP)
            content.addView(sectionHeader(activity, "🎀 Khung 1 Ô Trend & Cute (WebP)"));
            content.addView(buildOverlayFrameStrip(
                activity, dialog, LocketOverlayFrames.CAT_LOCKET_VN, activeFrameId, false));

            // Section 1.5: 🍎 Viral iOS Locket & Dazz Frames (WebP)
            content.addView(sectionHeader(activity, "🍎 Khung iOS & Dazz Trend (WebP)"));
            content.addView(buildOverlayFrameStrip(
                activity, dialog, LocketOverlayFrames.CAT_IOS, activeFrameId, false));

            // Section 1.6: 🌟 Live WebP Idol & Photoism Frames (single-shot overlay)
            content.addView(sectionHeader(activity, "🌟 Khung chụp cùng Idol & Photoism (WebP)"));
            content.addView(buildOverlayFrameStrip(
                activity, dialog, LocketOverlayFrames.CAT_IDOL, activeFrameId, false));

            // Section 1.7: 🎀 Live WebP Mascot, Magazine & Aesthetic Frames
            content.addView(sectionHeader(activity, "🎀 Khung Linh vật, Tạp chí & Trend (WebP)"));
            content.addView(buildOverlayFrameStrip(
                activity, dialog, null, activeFrameId, false));
        }

        // Sections 2..5: Photobooth 4, 2, 3, 6 Ảnh
        if (LocketSettings.photoboothPatchRegistered()) {
            int activeCount = LocketSettings.getPhotoboothCount();
            String activeTheme = LocketSettings.getPhotoboothFrameColor();
            int[] counts = {4, 2, 3, 6};

            for (int shotCount : counts) {
                content.addView(sectionHeader(activity, "📸 Photobooth " + shotCount + " Ảnh"));
                HorizontalScrollView pbScroll = new HorizontalScrollView(activity);
                pbScroll.setHorizontalScrollBarEnabled(false);
                LinearLayout pbRow = new LinearLayout(activity);
                pbRow.setOrientation(LinearLayout.HORIZONTAL);

                for (LocketPhotobooth.FrameTheme theme : LocketPhotobooth.FRAME_THEMES) {
                    boolean selected = (activeCount == shotCount && theme.id.equals(activeTheme));
                    LinearLayout card = new LinearLayout(activity);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setGravity(Gravity.CENTER_HORIZONTAL);
                    card.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

                    int defaultLayout = shotCount == 3 ? 3 : 0;
                    View thumb = LocketPhotobooth.createFrameThumbView(
                        activity, shotCount, defaultLayout, theme, selected);
                    card.addView(thumb, new LinearLayout.LayoutParams(dp(activity, 68), dp(activity, 84)));

                    TextView lbl = new TextView(activity);
                    lbl.setText(theme.label);
                    lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                    lbl.setTextColor(selected ? 0xFFFFB000 : 0xFFE4E4E7);
                    lbl.setGravity(Gravity.CENTER);
                    lbl.setMaxLines(2);
                    lbl.setPadding(0, dp(activity, 4), 0, 0);
                    card.addView(lbl, new LinearLayout.LayoutParams(dp(activity, 72), ViewGroup.LayoutParams.WRAP_CONTENT));

                    card.setOnClickListener(v -> {
                        LocketSettings.setPhotoboothCount(shotCount);
                        LocketSettings.setInt(LocketSettings.KEY_PHOTOBOOTH_LAYOUT, defaultLayout);
                        LocketSettings.setString(LocketSettings.KEY_PHOTOBOOTH_FRAME_COLOR, theme.id);
                        dialog.dismiss();
                        refreshHud(activity);
                        LocketPhotobooth.startCaptureSession(activity, shotCount);
                    });
                    pbRow.addView(card);
                }
                pbScroll.addView(pbRow);
                content.addView(pbScroll);
            }
        }

        vertical.addView(content);
        vertical.getViewTreeObserver().addOnScrollChangedListener(() -> {
            if (vertical.isAttachedToWindow()) {
                savedSheetScrollY = vertical.getScrollY();
            }
        });
        if (savedSheetScrollY > 0) {
            final int targetY = savedSheetScrollY;
            vertical.post(() -> vertical.scrollTo(0, targetY));
        }

        int sheetHeight = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.58f);
        root.addView(vertical, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, sheetHeight));

        dialog.setContentView(root);
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawableResource(android.R.color.transparent);
            win.setGravity(Gravity.BOTTOM);
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            win.setDimAmount(0.35f);
        }
        dialog.show();
    }

    private static HorizontalScrollView buildBeautyStrip(Activity activity, Dialog parentDialog) {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String activeBeauty = LocketSettings.getBeautyPresetId();

        for (LocketBeautyEngine.Preset preset : LocketBeautyEngine.PRESETS) {
            boolean sel = preset.id.equals(activeBeauty);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

            TextView tile = new TextView(activity);
            tile.setText(preset.icon);
            tile.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
            tile.setGravity(Gravity.CENTER);
            tile.setTextColor(sel ? 0xFF111113 : 0xFFFFFFFF);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(preset.previewSwatch);
            bg.setCornerRadius(dp(activity, 14));
            bg.setStroke(dp(activity, sel ? 2 : 1), sel ? 0xFFFFB000 : 0x44FFFFFF);
            tile.setBackground(bg);
            card.addView(tile, new LinearLayout.LayoutParams(dp(activity, 60), dp(activity, 60)));

            TextView lbl = new TextView(activity);
            lbl.setText(preset.label);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            lbl.setTextColor(sel ? 0xFFFFB000 : 0xFFE4E4E7);
            if (sel) lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setGravity(Gravity.CENTER);
            lbl.setMaxLines(1);
            lbl.setPadding(0, dp(activity, 4), 0, 0);
            card.addView(lbl, new LinearLayout.LayoutParams(dp(activity, 68), ViewGroup.LayoutParams.WRAP_CONTENT));

            card.setOnClickListener(v -> {
                LocketSettings.setBeautyPresetId(preset.id);
                parentDialog.dismiss();
                refreshHud(activity);
            });
            row.addView(card);
        }
        scroll.addView(row);
        return scroll;
    }

    private static LinearLayout buildAnimatedFramesSection(Activity activity, Dialog parentDialog) {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        LinearLayout hdrRow = new LinearLayout(activity);
        hdrRow.setOrientation(LinearLayout.HORIZONTAL);
        hdrRow.setGravity(Gravity.CENTER_VERTICAL);
        hdrRow.setPadding(dp(activity, 4), dp(activity, 12), dp(activity, 4), dp(activity, 6));

        TextView title = new TextView(activity);
        title.setText("🌙 Khung động (5 chủ đề)");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFFF5F5F7);
        hdrRow.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String curSig = LocketSettings.getFrameSignature();
        TextView sigBtn = new TextView(activity);
        sigBtn.setText(curSig.isEmpty() ? "✍ Chữ ký" : ("✍ " + curSig));
        sigBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        sigBtn.setTypeface(Typeface.DEFAULT_BOLD);
        sigBtn.setTextColor(0xFFFFB000);
        sigBtn.setMaxLines(1);
        sigBtn.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
        GradientDrawable sBg = new GradientDrawable();
        sBg.setColor(0x22FFB000);
        sBg.setCornerRadius(dp(activity, 999));
        sBg.setStroke(1, 0x55FFB000);
        sigBtn.setBackground(sBg);
        sigBtn.setOnClickListener(v -> showQuickSignatureDialog(activity, parentDialog));
        hdrRow.addView(sigBtn);
        section.addView(hdrRow);

        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        String activeAnim = LocketSettings.getAnimatedFrameId();
        boolean offSel = !LocketAnimatedFrames.isActive(activeAnim);
        row.addView(buildActionFrameCard(activity, "✕", "Tắt động", offSel, 0xFF202026, () -> {
            LocketSettings.setAnimatedFrameId(LocketAnimatedFrames.NONE_ID);
            parentDialog.dismiss();
            refreshHud(activity);
        }));

        for (LocketAnimatedFrames.Theme theme : LocketAnimatedFrames.THEMES) {
            boolean sel = theme.id.equals(activeAnim);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

            View thumb = LocketAnimatedFrames.createThumbView(activity, theme, sel);
            card.addView(thumb, new LinearLayout.LayoutParams(dp(activity, 68), dp(activity, 68)));

            TextView lbl = new TextView(activity);
            lbl.setText(theme.label);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            lbl.setTextColor(sel ? 0xFFFFB000 : 0xFFE4E4E7);
            if (sel) lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setGravity(Gravity.CENTER);
            lbl.setMaxLines(1);
            lbl.setPadding(0, dp(activity, 4), 0, 0);
            card.addView(lbl, new LinearLayout.LayoutParams(dp(activity, 72), ViewGroup.LayoutParams.WRAP_CONTENT));

            card.setOnClickListener(v -> {
                String next = sel ? LocketAnimatedFrames.NONE_ID : theme.id;
                LocketSettings.setAnimatedFrameId(next);
                parentDialog.dismiss();
                refreshHud(activity);
            });
            row.addView(card);
        }
        scroll.addView(row);
        section.addView(scroll);
        return section;
    }

    private static void showQuickSignatureDialog(Activity activity, Dialog parentDialog) {
        android.widget.EditText input = new android.widget.EditText(activity);
        input.setHint("VD: @tuan.locket (để trống để tắt)");
        input.setSingleLine(true);
        input.setText(LocketSettings.getFrameSignature());
        new android.app.AlertDialog.Builder(activity)
            .setTitle("Chữ ký trên Khung động")
            .setView(input)
            .setPositiveButton("Lưu", (d, w) -> {
                String sig = input.getText() != null ? input.getText().toString().trim() : "";
                LocketSettings.setFrameSignature(sig);
                if (parentDialog != null && parentDialog.isShowing()) {
                    parentDialog.dismiss();
                }
                refreshHud(activity);
            })
            .setNeutralButton("Xóa", (d, w) -> {
                LocketSettings.setFrameSignature("");
                if (parentDialog != null && parentDialog.isShowing()) {
                    parentDialog.dismiss();
                }
                refreshHud(activity);
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    private static LinearLayout buildElingoCatalogSection(Activity activity, Dialog parentDialog) {
        LinearLayout section = new LinearLayout(activity);
        section.setOrientation(LinearLayout.VERTICAL);

        List<LocketElingoFrames.ElingoItem> allItems = LocketElingoFrames.getCatalog(activity);
        if (allItems.isEmpty()) {
            return section;
        }

        section.addView(sectionHeader(activity, "🖼️ Kho " + allItems.size() + " Khung & 9 Chủ đề (WebP)"));

        // Shot count filter row: Tất cả / 1 ô / 2 ô / 3 ô / 4 ô
        HorizontalScrollView shotScroll = new HorizontalScrollView(activity);
        shotScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout shotRow = new LinearLayout(activity);
        shotRow.setOrientation(LinearLayout.HORIZONTAL);
        shotRow.setPadding(dp(activity, 4), 0, dp(activity, 4), dp(activity, 6));

        // 9 Vietnamese category filter row
        HorizontalScrollView catScroll = new HorizontalScrollView(activity);
        catScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout catRow = new LinearLayout(activity);
        catRow.setOrientation(LinearLayout.HORIZONTAL);
        catRow.setPadding(dp(activity, 4), 0, dp(activity, 4), dp(activity, 8));

        LinearLayout gridHost = new LinearLayout(activity);
        gridHost.setOrientation(LinearLayout.VERTICAL);

        final int[] shotState = { lastElingoShotFilter };
        final String[] catState = { lastElingoCategory };
        final List<TextView> shotChips = new ArrayList<>();
        final List<TextView> catChips = new ArrayList<>();

        Runnable resetGrid = () -> {
            gridHost.removeAllViews();
            List<LocketElingoFrames.ElingoItem> filtered = LocketElingoFrames.filter(
                activity, catState[0], shotState[0]);
            if (filtered.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText("Không có khung phù hợp bộ lọc này");
                empty.setTextColor(0xFFA1A1AA);
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                empty.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 8), dp(activity, 8));
                gridHost.addView(empty);
                return;
            }

            appendElingoPage(activity, parentDialog, gridHost, filtered, 0);
        };

        Object[][] shotTabs = {
            {"Tất cả", 0}, {"1 ảnh", 1}, {"2 ảnh", 2}, {"3 ảnh", 3}, {"4 ảnh", 4}
        };
        for (Object[] tab : shotTabs) {
            String label = (String) tab[0];
            int val = (Integer) tab[1];
            TextView chip = buildFilterChip(activity, label, shotState[0] == val);
            chip.setTag(val);
            shotChips.add(chip);
            chip.setOnClickListener(v -> {
                shotState[0] = val;
                lastElingoShotFilter = val;
                for (TextView other : shotChips) {
                    styleFilterChip(activity, other, Integer.valueOf(val).equals(other.getTag()));
                }
                resetGrid.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(activity, 6);
            shotRow.addView(chip, lp);
        }
        shotScroll.addView(shotRow);
        section.addView(shotScroll);

        List<String> catNames = new ArrayList<>();
        catNames.add("Tất cả chủ đề");
        for (String c : LocketElingoFrames.CATEGORIES) {
            catNames.add(c);
        }
        for (int i = 0; i < catNames.size(); i++) {
            String label = catNames.get(i);
            String catVal = (i == 0) ? null : label;
            boolean sel = (catVal == null && catState[0] == null)
                || (catVal != null && catVal.equals(catState[0]));
            TextView chip = buildFilterChip(activity, label, sel);
            chip.setTag(catVal == null ? "__ALL__" : catVal);
            catChips.add(chip);
            chip.setOnClickListener(v -> {
                catState[0] = catVal;
                lastElingoCategory = catVal;
                String matchTag = catVal == null ? "__ALL__" : catVal;
                for (TextView other : catChips) {
                    styleFilterChip(activity, other, matchTag.equals(other.getTag()));
                }
                resetGrid.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(activity, 6);
            catRow.addView(chip, lp);
        }
        catScroll.addView(catRow);
        section.addView(catScroll);

        resetGrid.run();
        section.addView(gridHost);
        return section;
    }

    // Retain existing rows and thumbnail requests until the user changes filters.
    private static void appendElingoPage(
        Activity activity,
        Dialog parentDialog,
        LinearLayout gridHost,
        List<LocketElingoFrames.ElingoItem> filtered,
        int start
    ) {
        String activeFrameId = LocketSettings.getCameraFrameId();
        String activePbTheme = LocketSettings.getPhotoboothFrameColor();
        final int cols = 4;
        final int pageSize = cols * 6;
        int showCount = Math.min(filtered.size(), start + pageSize);
        LinearLayout row = null;
        for (int i = start; i < showCount; i++) {
            if (i % cols == 0) {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, dp(activity, 2), 0, dp(activity, 6));
                gridHost.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            LocketElingoFrames.ElingoItem item = filtered.get(i);
            boolean sel = item.isSingleShot()
                ? item.id.equals(activeFrameId)
                : item.id.equals(activePbTheme);

            LinearLayout cell = new LinearLayout(activity);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(activity, 3), dp(activity, 3), dp(activity, 3), dp(activity, 3));

            View thumb = LocketElingoFrames.createThumbTile(activity, item, sel);
            cell.addView(thumb, new LinearLayout.LayoutParams(dp(activity, 72), dp(activity, 72)));

            TextView lbl = new TextView(activity);
            lbl.setText(item.name);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            lbl.setTextColor(sel ? 0xFFFFB000 : 0xFFE4E4E7);
            if (sel) lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setGravity(Gravity.CENTER);
            lbl.setMaxLines(2);
            lbl.setPadding(0, dp(activity, 3), 0, 0);
            cell.addView(lbl, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            cell.setOnClickListener(v -> {
                if (item.isSingleShot()) {
                    String next = sel ? LocketOverlayFrames.NONE_ID : item.id;
                    LocketSettings.setCameraFrameId(next);
                    parentDialog.dismiss();
                    refreshHud(activity);
                } else if (LocketSettings.photoboothPatchRegistered()) {
                    int shots = item.shotCount();
                    LocketSettings.setPhotoboothCount(shots);
                    LocketSettings.setString(LocketSettings.KEY_PHOTOBOOTH_FRAME_COLOR, item.id);
                    LocketElingoFrames.prefetchAsync(activity, item.id);
                    parentDialog.dismiss();
                    refreshHud(activity);
                    LocketPhotobooth.startCaptureSession(activity, shots);
                }
            });
            row.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        int rem = showCount % cols;
        if (rem != 0 && row != null) {
            for (int p = rem; p < cols; p++) {
                row.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
            }
        }

        if (showCount < filtered.size()) {
            int remaining = filtered.size() - showCount;
            TextView moreBtn = new TextView(activity);
            moreBtn.setText("Xem thêm " + Math.min(pageSize, remaining) + " / còn " + remaining + " khung ▾");
            moreBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            moreBtn.setTypeface(Typeface.DEFAULT_BOLD);
            moreBtn.setTextColor(0xFFFFB000);
            moreBtn.setGravity(Gravity.CENTER);
            moreBtn.setPadding(dp(activity, 14), dp(activity, 8), dp(activity, 14), dp(activity, 8));
            GradientDrawable mBg = new GradientDrawable();
            mBg.setColor(0x22FFB000);
            mBg.setCornerRadius(dp(activity, 12));
            mBg.setStroke(1, 0x44FFB000);
            moreBtn.setBackground(mBg);
            moreBtn.setOnClickListener(v -> {
                if (v.getParent() != gridHost) return;
                gridHost.removeView(v);
                appendElingoPage(activity, parentDialog, gridHost, filtered, showCount);
            });
            LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mLp.setMargins(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 6));
            gridHost.addView(moreBtn, mLp);
        }
    }

    private static TextView buildFilterChip(Context ctx, String text, boolean active) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(ctx, 11), dp(ctx, 5), dp(ctx, 11), dp(ctx, 5));
        styleFilterChip(ctx, tv, active);
        return tv;
    }

    private static void styleFilterChip(Context ctx, TextView tv, boolean active) {
        tv.setTextColor(active ? 0xFF111113 : 0xFFE4E4E7);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(active ? 0xFFFFB000 : 0xFF26262C);
        bg.setCornerRadius(dp(ctx, 999));
        if (!active) {
            bg.setStroke(1, 0x33FFFFFF);
        }
        tv.setBackground(bg);
    }

    private static HorizontalScrollView buildLocketVnQuickStrip(
        Activity activity,
        Dialog parentDialog,
        String activeFrameId
    ) {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LocketPhotobooth.FrameTheme gold = LocketPhotobooth.themeFor("locket_vn_gold");
        LocketPhotobooth.FrameTheme v3 = LocketPhotobooth.themeFor("locket_vn_v3");
        int activeCount = LocketSettings.getPhotoboothCount();
        int activeLayout = LocketSettings.getPhotoboothLayout();
        String activeTheme = LocketSettings.getPhotoboothFrameColor();

        Object[][] presets = {
            {"Locket 4 ô", 4, 2, gold},
            {"Locket v3", 4, 2, v3},
            {"Locket 3 ô", 3, 3, gold},
            {"Locket 2 ô ngang", 2, 1, gold},
            {"Locket 2 ô dọc", 2, 4, gold},
        };
        for (Object[] p : presets) {
            String title = (String) p[0];
            int count = (Integer) p[1];
            int layout = (Integer) p[2];
            LocketPhotobooth.FrameTheme theme = (LocketPhotobooth.FrameTheme) p[3];
            boolean sel = activeCount == count && activeLayout == layout && theme.id.equals(activeTheme);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

            View thumb = LocketPhotobooth.createFrameThumbView(activity, count, layout, theme, sel);
            card.addView(thumb, new LinearLayout.LayoutParams(dp(activity, 68), dp(activity, 68)));

            TextView lbl = new TextView(activity);
            lbl.setText(title);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            lbl.setTextColor(sel ? 0xFFFFB000 : 0xFFE4E4E7);
            if (sel) lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setGravity(Gravity.CENTER);
            lbl.setMaxLines(2);
            lbl.setPadding(0, dp(activity, 4), 0, 0);
            card.addView(lbl, new LinearLayout.LayoutParams(dp(activity, 72), ViewGroup.LayoutParams.WRAP_CONTENT));

            card.setOnClickListener(v -> {
                LocketSettings.setPhotoboothCount(count);
                LocketSettings.setInt(LocketSettings.KEY_PHOTOBOOTH_LAYOUT, layout);
                LocketSettings.setString(LocketSettings.KEY_PHOTOBOOTH_FRAME_COLOR, theme.id);
                parentDialog.dismiss();
                refreshHud(activity);
                LocketPhotobooth.startCaptureSession(activity, count);
            });
            row.addView(card);
        }

        // Also include single-shot Locket 1 ô right beside the multi-shot strip!
        LocketOverlayFrames.FrameItem gold1 = LocketOverlayFrames.findById("locket_gold_1");
        if (gold1 != null) {
            boolean sel = gold1.id.equals(activeFrameId);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

            View thumb = LocketOverlayFrames.createFrameThumbTile(activity, gold1, sel);
            card.addView(thumb, new LinearLayout.LayoutParams(dp(activity, 68), dp(activity, 68)));

            TextView lbl = new TextView(activity);
            lbl.setText("Locket 1 ô");
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            lbl.setTextColor(sel ? 0xFFFFB000 : 0xFFE4E4E7);
            if (sel) lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setGravity(Gravity.CENTER);
            lbl.setMaxLines(2);
            lbl.setPadding(0, dp(activity, 4), 0, 0);
            card.addView(lbl, new LinearLayout.LayoutParams(dp(activity, 72), ViewGroup.LayoutParams.WRAP_CONTENT));

            card.setOnClickListener(v -> {
                String next = sel ? LocketOverlayFrames.NONE_ID : gold1.id;
                LocketSettings.setCameraFrameId(next);
                parentDialog.dismiss();
                refreshHud(activity);
            });
            row.addView(card);
        }

        scroll.addView(row);
        return scroll;
    }

    private static HorizontalScrollView buildOverlayFrameStrip(
        Activity activity,
        Dialog parentDialog,
        String categoryFilter,
        String activeFrameId,
        boolean includeCustomAndOff
    ) {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        if (includeCustomAndOff) {
            // Card 1: Turn off frame / feature
            boolean offSelected = !LocketOverlayFrames.isActive(activeFrameId);
            row.addView(buildActionFrameCard(activity, "✕", "Tắt khung", offSelected, 0xFF202026, () -> {
                LocketSettings.setCameraFrameId(LocketOverlayFrames.NONE_ID);
                parentDialog.dismiss();
                refreshHud(activity);
            }));
        } else if (LocketOverlayFrames.CAT_IDOL.equals(categoryFilter)
                || LocketOverlayFrames.CAT_LOCKET_VN.equals(categoryFilter)) {
            boolean customSelected = LocketOverlayFrames.CUSTOM_ID.equals(activeFrameId);
            row.addView(buildActionFrameCard(activity, "＋", "Idol riêng", customSelected, 0xFF2B2316, () -> {
                parentDialog.dismiss();
                LocketOverlayFrames.showCustomFramePicker(activity, () -> refreshHud(activity));
            }));
        }

        for (LocketOverlayFrames.FrameItem item : LocketOverlayFrames.BUILTIN_FRAMES) {
            if (categoryFilter != null) {
                if (!categoryFilter.equals(item.category)) continue;
            } else {
                if (LocketOverlayFrames.CAT_FEATURE.equals(item.category)
                        || LocketOverlayFrames.CAT_LOCKET_VN.equals(item.category)
                        || LocketOverlayFrames.CAT_IOS.equals(item.category)
                        || LocketOverlayFrames.CAT_IDOL.equals(item.category)) {
                    continue;
                }
            }
            boolean selected = item.id.equals(activeFrameId);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

            View thumb = LocketOverlayFrames.createFrameThumbTile(activity, item, selected);
            card.addView(thumb, new LinearLayout.LayoutParams(dp(activity, 68), dp(activity, 68)));

            TextView lbl = new TextView(activity);
            lbl.setText(item.label);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            lbl.setTextColor(selected ? 0xFFFFB000 : 0xFFE4E4E7);
            if (selected) lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setGravity(Gravity.CENTER);
            lbl.setMaxLines(2);
            lbl.setPadding(0, dp(activity, 4), 0, 0);
            card.addView(lbl, new LinearLayout.LayoutParams(dp(activity, 72), ViewGroup.LayoutParams.WRAP_CONTENT));

            card.setOnClickListener(v -> {
                if ("feat_love_fortune".equals(item.id) || "feat_horoscope".equals(item.id)) {
                    LocketOverlayFrames.rerollDynamicFeature(item.id);
                    LocketSettings.setCameraFrameId(item.id);
                } else {
                    String next = selected ? LocketOverlayFrames.NONE_ID : item.id;
                    LocketSettings.setCameraFrameId(next);
                }
                parentDialog.dismiss();
                refreshHud(activity);
            });
            row.addView(card);
        }

        scroll.addView(row);
        return scroll;
    }

    private static LinearLayout buildActionFrameCard(
        Activity activity,
        String icon,
        String label,
        boolean selected,
        int bgColor,
        Runnable onClick
    ) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

        TextView tile = new TextView(activity);
        tile.setText(icon);
        tile.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        tile.setTypeface(Typeface.DEFAULT_BOLD);
        tile.setGravity(Gravity.CENTER);
        tile.setTextColor(selected ? 0xFFFFB000 : 0xFFF5F5F7);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(activity, 14));
        bg.setStroke(dp(activity, selected ? 2 : 1), selected ? 0xFFFFB000 : 0x44FFFFFF);
        tile.setBackground(bg);
        card.addView(tile, new LinearLayout.LayoutParams(dp(activity, 68), dp(activity, 68)));

        TextView lbl = new TextView(activity);
        lbl.setText(label);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        lbl.setTextColor(selected ? 0xFFFFB000 : 0xFFE4E4E7);
        if (selected) lbl.setTypeface(Typeface.DEFAULT_BOLD);
        lbl.setGravity(Gravity.CENTER);
        lbl.setMaxLines(2);
        lbl.setPadding(0, dp(activity, 4), 0, 0);
        card.addView(lbl, new LinearLayout.LayoutParams(dp(activity, 72), ViewGroup.LayoutParams.WRAP_CONTENT));

        card.setOnClickListener(v -> onClick.run());
        return card;
    }

    private static TextView sheetCategoryHeader(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(0xFFFFFFFF);
        tv.setPadding(dp(ctx, 4), dp(ctx, 14), dp(ctx, 4), dp(ctx, 8));
        return tv;
    }

    private static void addCameraGrid5Col(
        Activity activity,
        Dialog dialog,
        LinearLayout parent,
        List<LocketFilmStyle.Preset> items,
        LocketFilmStyle.Preset[] allPresets,
        String activeStyle
    ) {
        final int cols = 5;
        LinearLayout row = null;
        for (int i = 0; i < items.size(); i++) {
            if (i % cols == 0) {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, dp(activity, 2), 0, dp(activity, 10));
                parent.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            LocketFilmStyle.Preset preset = items.get(i);
            int colorIdx = 0;
            for (int k = 0; k < allPresets.length; k++) {
                if (allPresets[k].id.equals(preset.id)) {
                    colorIdx = k;
                    break;
                }
            }
            int bodyColor = CAMERA_BODY_COLORS[colorIdx % CAMERA_BODY_COLORS.length];
            boolean selected = preset.id.equals(activeStyle);

            LinearLayout cell = new LinearLayout(activity);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(activity, 2), dp(activity, 2), dp(activity, 2), dp(activity, 2));

            MiniCameraView cam = new MiniCameraView(activity, preset.id, bodyColor, selected);
            cell.addView(cam, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 38)));

            TextView lbl = new TextView(activity);
            lbl.setText(preset.label);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            lbl.setTextColor(selected ? 0xFFFFB000 : 0xFFE8E8ED);
            if (selected) lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setGravity(Gravity.CENTER);
            lbl.setMaxLines(2);
            lbl.setPadding(0, dp(activity, 4), 0, 0);
            cell.addView(lbl, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            cell.setOnClickListener(v -> {
                LocketSettings.setFilmStyleId(preset.id);
                if (LocketFilmStyle.ORIGINAL_ID.equals(preset.id)) {
                    LocketSettings.setBeautyPresetId(LocketBeautyEngine.NONE_ID);
                }
                dialog.dismiss();
                refreshHud(activity);
            });
            row.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        int rem = items.size() % cols;
        if (rem != 0 && row != null) {
            for (int p = rem; p < cols; p++) {
                row.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
            }
        }
    }

    private static TextView sectionHeader(Context ctx, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(0xFFF5F5F7);
        tv.setPadding(dp(ctx, 4), dp(ctx, 12), dp(ctx, 4), dp(ctx, 6));
        return tv;
    }

    private static TextView circleIconBtn(Context ctx, String icon, boolean goldAccent) {
        TextView tv = new TextView(ctx);
        tv.setText(icon);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(goldAccent ? 0xFF111113 : 0xFFF5F5F7);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(goldAccent ? 0xEEFFB000 : 0x8C18181C);
        bg.setStroke(dp(ctx, 1), goldAccent ? 0xFFFFFFFF : 0x2EFFFFFF);
        tv.setBackground(bg);
        return tv;
    }

    private static String shortName(String full) {
        if (full == null) return "";
        int sp = full.indexOf(' ');
        if (full.length() <= 9 || sp < 0) return full;
        return full.substring(0, sp);
    }

    private static View findByTag(ViewGroup parent, Object tag) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View c = parent.getChildAt(i);
            if (c.getTag() == tag) return c;
        }
        return null;
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    /**
     * Stacked-cameras / filter drawer icon drawn on Canvas (matches Screenshot 1 right button).
     */
    private static final class FilterStackIconView extends View {
        private final boolean darkFg;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        FilterStackIconView(Context ctx, boolean darkFg) {
            super(ctx);
            this.darkFg = darkFg;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            int fg = darkFg ? 0xFF111113 : 0xFFFFFFFF;
            int bg = darkFg ? 0xFFFFB000 : 0xFF2C2C30;

            // Back stacked card outline
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.5f, w * 0.08f));
            p.setColor(fg);
            canvas.save();
            canvas.rotate(-10f, w * 0.5f, h * 0.5f);
            canvas.drawRoundRect(new RectF(w * 0.20f, h * 0.14f, w * 0.84f, h * 0.58f), w * 0.10f, w * 0.10f, p);
            canvas.restore();

            // Front camera card
            p.setStyle(Paint.Style.FILL);
            p.setColor(fg);
            RectF front = new RectF(w * 0.14f, h * 0.34f, w * 0.86f, h * 0.84f);
            canvas.drawRoundRect(front, w * 0.12f, w * 0.12f, p);

            // Inner lens ring
            p.setColor(bg);
            canvas.drawCircle(w * 0.50f, h * 0.59f, Math.min(w, h) * 0.14f, p);
            p.setColor(fg);
            canvas.drawCircle(w * 0.50f, h * 0.59f, Math.min(w, h) * 0.07f, p);
        }
    }

    /**
     * 3D-shaded retro camera / camcorder / instant / special device icon drawn on Canvas.
     */
    private static final class MiniCameraView extends View {
        private static final int SHAPE_COMPACT = 0;
        private static final int SHAPE_DISPOSABLE = 1;
        private static final int SHAPE_VHS = 2;
        private static final int SHAPE_INSTANT = 3;
        private static final int SHAPE_RETRO = 4;
        private static final int SHAPE_OFF = 5;

        private final int shape;
        private final int bodyColor;
        private boolean selected;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        MiniCameraView(Context ctx, String presetId, int bodyColor, boolean selected) {
            super(ctx);
            this.shape = resolveShape(presetId);
            this.bodyColor = bodyColor;
            this.selected = selected;
        }

        private static int resolveShape(String id) {
            if (LocketFilmStyle.ORIGINAL_ID.equals(id)) return SHAPE_OFF;
            if ("vhs".equals(id) || "super_8".equals(id) || "nt16".equals(id)) return SHAPE_VHS;
            if ("polaroid_600".equals(id) || "instax_mini_12".equals(id) || "inst_c".equals(id)) return SHAPE_INSTANT;
            if ("funsaver".equals(id) || "warm_golden_hour".equals(id)) return SHAPE_DISPOSABLE;
            if ("soft_glow".equals(id) || "cyberpunk".equals(id)) return SHAPE_RETRO;
            return SHAPE_COMPACT;
        }

        void setSelectedState(boolean selected) {
            if (this.selected != selected) {
                this.selected = selected;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float pad = Math.max(2f, w * 0.06f);

            paint.setStyle(Paint.Style.FILL);
            RectF body;

            if (shape == SHAPE_OFF) {
                float cx = w * 0.5f;
                float cy = h * 0.5f;
                float r = Math.min(w, h) * 0.42f;
                float strokeW = Math.max(2.6f, r * 0.16f);
                paint.setColor(selected ? 0x33FFB000 : 0x26FFFFFF);
                canvas.drawCircle(cx, cy, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeWidth(strokeW);
                paint.setColor(selected ? 0xFFFFB000 : 0xCCFFFFFF);
                canvas.drawCircle(cx, cy, r - strokeW * 0.5f, paint);
                float off = (r - strokeW * 0.65f) * 0.7071f;
                canvas.drawLine(cx - off, cy + off, cx + off, cy - off, paint);
                return;
            } else if (shape == SHAPE_INSTANT) {
                // Tall Polaroid / Instant camera silhouette
                body = new RectF(w * 0.16f, pad, w * 0.84f, h - pad);
                paint.setColor(bodyColor);
                canvas.drawRoundRect(body, h * 0.16f, h * 0.16f, paint);
                // Bottom photo slot
                paint.setColor(0xFF18181B);
                canvas.drawRoundRect(new RectF(w * 0.24f, h * 0.74f, w * 0.76f, h * 0.84f), 3f, 3f, paint);
                drawLens(canvas, w * 0.50f, h * 0.44f, Math.min(w, h) * 0.22f);
                // Red shutter dot
                paint.setColor(0xFFFF453A);
                canvas.drawCircle(w * 0.28f, h * 0.54f, w * 0.045f, paint);
            } else if (shape == SHAPE_VHS) {
                // Side-profile camcorder with viewfinder bump
                paint.setColor(0xFF27272A);
                canvas.drawRoundRect(new RectF(w * 0.14f, pad, w * 0.60f, h * 0.34f), 4f, 4f, paint);
                body = new RectF(pad, h * 0.22f, w - pad, h - pad);
                paint.setColor(bodyColor);
                canvas.drawRoundRect(body, h * 0.18f, h * 0.18f, paint);
                // Side screen accent
                paint.setColor(0xFF38BDF8);
                canvas.drawRoundRect(new RectF(w * 0.18f, h * 0.36f, w * 0.50f, h * 0.74f), 3f, 3f, paint);
                drawLens(canvas, w * 0.72f, h * 0.56f, Math.min(w, h) * 0.22f);
            } else if (shape == SHAPE_RETRO) {
                // Handheld / Laptop-like retro frame
                body = new RectF(w * 0.18f, pad, w * 0.82f, h - pad);
                paint.setColor(bodyColor);
                canvas.drawRoundRect(body, h * 0.16f, h * 0.16f, paint);
                paint.setColor(0xFF18181B);
                canvas.drawRoundRect(new RectF(w * 0.26f, h * 0.18f, w * 0.74f, h * 0.56f), 4f, 4f, paint);
                paint.setColor(0xFF38BDF8);
                canvas.drawRoundRect(new RectF(w * 0.30f, h * 0.22f, w * 0.70f, h * 0.52f), 2f, 2f, paint);
                // D-pad / buttons
                paint.setColor(0xFF27272A);
                canvas.drawCircle(w * 0.36f, h * 0.74f, w * 0.06f, paint);
                paint.setColor(0xFFFF453A);
                canvas.drawCircle(w * 0.64f, h * 0.72f, w * 0.045f, paint);
            } else {
                // Compact / Disposable 3D camera silhouette
                paint.setColor(0xFF27272A);
                canvas.drawRoundRect(new RectF(w * 0.22f, pad, w * 0.44f, h * 0.28f), 4f, 4f, paint);
                body = new RectF(pad, h * 0.18f, w - pad, h - pad);
                paint.setColor(bodyColor);
                canvas.drawRoundRect(body, h * 0.22f, h * 0.22f, paint);
                // Top specular highlight strip for 3D depth
                paint.setColor(0x36FFFFFF);
                canvas.drawRoundRect(new RectF(pad + 2f, h * 0.20f, w - pad - 2f, h * 0.38f), h * 0.14f, h * 0.14f, paint);
                if (shape == SHAPE_DISPOSABLE) {
                    // Bright colored accent band like Kodak/Fuji disposable
                    paint.setColor(0xCC18181B);
                    canvas.drawRect(pad, h * 0.44f, w - pad, h * 0.68f, paint);
                }
                drawLens(canvas, w * 0.50f, h * 0.55f, Math.min(w, h) * 0.26f);
                // Flash window
                paint.setColor(0xEEFFFFFF);
                canvas.drawRoundRect(new RectF(w * 0.74f, h * 0.28f, w * 0.87f, h * 0.40f), 2f, 2f, paint);
            }

            if (selected) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(3.5f);
                paint.setColor(0xFFFFB000);
                canvas.drawRoundRect(body, h * 0.20f, h * 0.20f, paint);
            }
        }

        private void drawLens(Canvas canvas, float cx, float cy, float r) {
            paint.setColor(0xFFF4F4F5);
            canvas.drawCircle(cx, cy, r * 1.10f, paint);
            paint.setColor(0xFF18181B);
            canvas.drawCircle(cx, cy, r * 0.90f, paint);
            paint.setColor(0xFF27272A);
            canvas.drawCircle(cx, cy, r * 0.62f, paint);
            paint.setColor(0xFF1D4ED8);
            canvas.drawCircle(cx, cy, r * 0.38f, paint);
            paint.setColor(0xCCFFFFFF);
            canvas.drawCircle(cx - r * 0.24f, cy - r * 0.24f, r * 0.18f, paint);
        }
    }

    private static final class GridView extends View {
        private final Paint paint = new Paint();

        GridView(Context ctx) {
            super(ctx);
            paint.setColor(0x55FFFFFF);
            paint.setStrokeWidth(2f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            canvas.drawLine(w / 3f, 0f, w / 3f, h, paint);
            canvas.drawLine(2f * w / 3f, 0f, 2f * w / 3f, h, paint);
            canvas.drawLine(0f, h / 3f, w, h / 3f, paint);
            canvas.drawLine(0f, 2f * h / 3f, w, 2f * h / 3f, paint);
        }
    }
}
