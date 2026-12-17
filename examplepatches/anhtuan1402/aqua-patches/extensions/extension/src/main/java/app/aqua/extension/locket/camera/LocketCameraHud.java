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
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.aqua.extension.locket.settings.LocketSettings;
import app.aqua.extension.locket.settings.LocketSettingsPage;

/**
 * iOS-inspired Camera HUD for Locket 2.4.1:
 * - Mounted on android.R.id.content aligned to PreviewView's live window bounds so
 *   Locket's Compose UI layers never cover or wipe out custom HUD controls.
 * - Top-center Timer pill (Off / 3s / 5s / 10s)
 * - Top-right circular Lens / Zoom tap-to-cycle button (0.5x / 1x / 2x / 3x / 5x)
 * - Bottom-right compact floating filter button (matches Photo/Video toggle)
 * - Expandable inline retro camera-icon carousel (✕ | [cameras...] | 🎞)
 * - Dark Bottom Sheet drawer ("Kho Filter & Photobooth") with visual frame thumbnails
 */
@SuppressWarnings("unused")
public final class LocketCameraHud {

    private static final Object HUD_ROOT_TAG = new Object();
    private static final Object HUD_TAG = new Object();
    private static final Object TIMER_TAG = new Object();
    private static final Object ZOOM_TAG = new Object();
    private static final Object COUNTDOWN_TAG = new Object();
    private static final Object GRID_TAG = new Object();
    private static final Object TINT_TAG = new Object();
    private static final Object FRAME_OVERLAY_TAG = new Object();
    private static final int OBSERVER_TAG_KEY = 0x51A07E01;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    // 1x -> 0.5x -> 2x -> 3x -> 5x so 0.5x ultrawide is 1 tap away from 1x!
    private static final float[] ZOOM_STOPS = { 1.0f, 0.5f, 2.0f, 3.0f, 5.0f };
    private static final int MAX_TRACKED_ZOOM = 16;
    private static final Pattern ZOOM_RANGE_PATTERN =
        Pattern.compile("\\[\\s*([0-9]+(?:\\.[0-9]+)?)\\s*,\\s*([0-9]+(?:\\.[0-9]+)?)\\s*]");
    private static final Pattern MIN_ZOOM_TEXT_PATTERN =
        Pattern.compile("min(?:imum)?[^0-9]*([0-9]+(?:\\.[0-9]+)?)", Pattern.CASE_INSENSITIVE);
    private static final Map<Class<?>, Method> ZOOM_SETTERS = new ConcurrentHashMap<>();
    private static final ThreadLocal<Boolean> APPLYING_ZOOM = new ThreadLocal<>();
    private static final List<ZoomEntry> TRACKED_ZOOM = new ArrayList<>();

    // Zero-allocation scratch buffers for 120fps OnPreDraw HUD position tracking
    private static final int[] TMP_CONTENT_LOC = new int[2];
    private static final int[] TMP_PV_LOC = new int[2];
    private static final Rect TMP_VIS_RECT = new Rect();
    private static final Rect TMP_CLIP_RECT = new Rect();

    private static final class ZoomEntry {
        final WeakReference<Object> ref;
        volatile float minZoom = Float.NaN;
        volatile float maxZoom = Float.NaN;

        ZoomEntry(Object controller) {
            this.ref = new WeakReference<>(controller);
        }

        Object get() {
            return ref.get();
        }
    }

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
    private static volatile ZoomEntry activeZoomEntry;
    private static volatile ZoomEntry lastZoomEntry;
    private static boolean carouselExpanded;
    private static boolean refreshScheduled;
    private static int savedCarouselScrollX;
    private static int savedSheetScrollY;
    private static float activeZoomRatio = 1.0f;
    private static String lastTimerState;
    private static String lastZoomState;
    private static String lastHudState;
    private static String lastFrameOverlayState;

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
        lastHudState = null;
    }

    public static void registerZoomController(Object controller) {
        rememberZoomController(controller, false);
    }

    public static void onZoomRatioSet(Object controller, float ratio) {
        if (controller == null || Boolean.TRUE.equals(APPLYING_ZOOM.get())) {
            return;
        }
        rememberZoomController(controller, true);
        if (!Float.isNaN(ratio) && !Float.isInfinite(ratio) && ratio >= 0.3f && ratio <= 100f) {
            if (Math.abs(activeZoomRatio - ratio) >= 0.04f) {
                activeZoomRatio = ratio;
                lastZoomState = null;
                Activity act = installedActivity.get();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    MAIN.post(() -> refreshHud(act));
                }
            }
        }
    }

    private static void rememberZoomController(Object controller, boolean markActive) {
        if (controller == null) return;
        ZoomEntry entry = null;
        synchronized (TRACKED_ZOOM) {
            for (int i = TRACKED_ZOOM.size() - 1; i >= 0; i--) {
                ZoomEntry existing = TRACKED_ZOOM.get(i);
                Object inst = existing.get();
                if (inst == null) {
                    TRACKED_ZOOM.remove(i);
                    if (activeZoomEntry == existing) activeZoomEntry = null;
                    if (lastZoomEntry == existing) lastZoomEntry = null;
                    continue;
                }
                if (inst == controller) {
                    entry = existing;
                    break;
                }
            }
            if (entry == null) {
                if (TRACKED_ZOOM.size() >= MAX_TRACKED_ZOOM) {
                    TRACKED_ZOOM.remove(0);
                }
                entry = new ZoomEntry(controller);
                TRACKED_ZOOM.add(entry);
            }
        }
        lastZoomEntry = entry;
        if (markActive) {
            activeZoomEntry = entry;
        }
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

    /**
     * Zero-allocation, zero-requestLayout position sync executed synchronously inside OnPreDraw
     * so HUD buttons glide in exact 1:1 120fps GPU lockstep when swiping the camera up/down.
     */
    private static void syncHudPositionFast(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View contentView = activity.findViewById(android.R.id.content);
        if (!(contentView instanceof ViewGroup)) return;
        ViewGroup content = (ViewGroup) contentView;
        View rootView = findByTag(content, HUD_ROOT_TAG);
        if (!(rootView instanceof FrameLayout)) return;
        FrameLayout hudRoot = (FrameLayout) rootView;

        ViewGroup preview = LocketPreviewWarp.getActivePreviewView();
        if (preview == null || !preview.isAttachedToWindow() || !preview.isShown()) {
            if (hudRoot.getVisibility() != View.GONE) hudRoot.setVisibility(View.GONE);
            return;
        }
        int pvW = preview.getWidth();
        int pvH = preview.getHeight();
        if (pvW <= 0 || pvH <= 0) {
            if (hudRoot.getVisibility() != View.GONE) hudRoot.setVisibility(View.GONE);
            return;
        }

        if (!preview.getGlobalVisibleRect(TMP_VIS_RECT)
                || TMP_VIS_RECT.width() <= 8 || TMP_VIS_RECT.height() <= 8) {
            if (hudRoot.getVisibility() != View.GONE) hudRoot.setVisibility(View.GONE);
            return;
        }

        content.getLocationInWindow(TMP_CONTENT_LOC);
        preview.getLocationInWindow(TMP_PV_LOC);
        int relLeft = TMP_PV_LOC[0] - TMP_CONTENT_LOC[0];
        int relTop = TMP_PV_LOC[1] - TMP_CONTENT_LOC[1];

        ViewGroup.LayoutParams rawLp = hudRoot.getLayoutParams();
        if (rawLp instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) rawLp;
            if (flp.width != pvW || flp.height != pvH || flp.leftMargin != 0 || flp.topMargin != 0) {
                flp.width = pvW;
                flp.height = pvH;
                flp.leftMargin = 0;
                flp.topMargin = 0;
                hudRoot.setLayoutParams(flp);
            }
        }

        if (hudRoot.getTranslationX() != relLeft) hudRoot.setTranslationX(relLeft);
        if (hudRoot.getTranslationY() != relTop) hudRoot.setTranslationY(relTop);

        // Clip smoothly to visible preview bounds while swiping camera off-screen into History
        int clipL = Math.max(0, TMP_VIS_RECT.left - TMP_PV_LOC[0]);
        int clipT = Math.max(0, TMP_VIS_RECT.top - TMP_PV_LOC[1]);
        int clipR = Math.min(pvW, TMP_VIS_RECT.right - TMP_PV_LOC[0]);
        int clipB = Math.min(pvH, TMP_VIS_RECT.bottom - TMP_PV_LOC[1]);
        if (clipL > 0 || clipT > 0 || clipR < pvW || clipB < pvH) {
            TMP_CLIP_RECT.set(clipL, clipT, Math.max(clipL, clipR), Math.max(clipT, clipB));
            hudRoot.setClipBounds(TMP_CLIP_RECT);
        } else if (hudRoot.getClipBounds() != null) {
            hudRoot.setClipBounds(null);
        }

        if (hudRoot.getVisibility() != View.VISIBLE) {
            hudRoot.setVisibility(View.VISIBLE);
        }

        if (LocketPhotobooth.isSessionActive()) {
            LocketPhotobooth.syncOverlayPositionFast(relLeft, relTop, pvW, pvH);
        }
    }

    public static void refreshHud(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            attachObserver(activity);
            applyBrightnessBoost(activity);

            View contentView = activity.findViewById(android.R.id.content);
            if (!(contentView instanceof ViewGroup)) return;
            ViewGroup content = (ViewGroup) contentView;

            FrameLayout hudRoot = ensureHudRoot(activity, content);
            ViewGroup preview = findPreviewView(activity);
            if (preview == null || !isPreviewVisiblyOnScreen(preview)) {
                hudRoot.setVisibility(View.GONE);
                return;
            }

            int[] contentLoc = new int[2];
            int[] pvLoc = new int[2];
            content.getLocationInWindow(contentLoc);
            preview.getLocationInWindow(pvLoc);
            int relLeft = pvLoc[0] - contentLoc[0];
            int relTop = pvLoc[1] - contentLoc[1];
            int pvW = preview.getWidth();
            int pvH = preview.getHeight();
            if (pvW <= 0 || pvH <= 0) {
                hudRoot.setVisibility(View.GONE);
                return;
            }

            ViewGroup.LayoutParams rawLp = hudRoot.getLayoutParams();
            if (rawLp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) rawLp;
                if (flp.width != pvW || flp.height != pvH
                        || flp.leftMargin != 0 || flp.topMargin != 0) {
                    flp.width = pvW;
                    flp.height = pvH;
                    flp.leftMargin = 0;
                    flp.topMargin = 0;
                    hudRoot.setLayoutParams(flp);
                }
            }
            hudRoot.setTranslationX(relLeft);
            hudRoot.setTranslationY(relTop);
            if (hudRoot.getVisibility() != View.VISIBLE) {
                hudRoot.setVisibility(View.VISIBLE);
            }
            boolean pbActive = LocketPhotobooth.isSessionActive();
            boolean pbDeveloping = LocketPhotobooth.isDeveloping();
            if (!pbActive && content.getChildAt(content.getChildCount() - 1) != hudRoot) {
                hudRoot.bringToFront();
            }

            measureNativeButtonMetrics(activity, content, preview, pvLoc[0], pvLoc[1], pvW, pvH);
            LocketPreviewWarp.applyLiveEffect(preview);
            ensureSurfaceTintFallback(hudRoot, preview);
            ensureLiveFrameOverlay(activity, hudRoot, pbActive);
            ensureGridOverlay(hudRoot);
            ensureTimerPill(activity, hudRoot, pbActive);
            ensureZoomPill(activity, hudRoot, pbActive, pbDeveloping, pvW);
            ensureHudControl(activity, hudRoot, pbActive);
            if (pbActive) {
                LocketPhotobooth.syncOverlayWithPreview(activity, preview);
            }
        });
    }

    /**
     * Dynamically aligns our Zoom, Timer, and Filter buttons to Locket's native top-left Flash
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
            lastZoomState = null;
            lastHudState = null;
        } catch (Throwable ignored) {
        }
    }

    private static View findComposeView(ViewGroup group) {
        if (group == null || group.getTag() == HUD_ROOT_TAG) return null;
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

    private static FrameLayout ensureHudRoot(Activity activity, ViewGroup content) {
        View existing = findByTag(content, HUD_ROOT_TAG);
        if (existing instanceof FrameLayout) {
            return (FrameLayout) existing;
        }
        FrameLayout hudRoot = new FrameLayout(activity);
        hudRoot.setTag(HUD_ROOT_TAG);
        hudRoot.setClickable(false);
        hudRoot.setFocusable(false);
        hudRoot.setVisibility(View.GONE);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        content.addView(hudRoot, lp);
        lastTimerState = null;
        lastZoomState = null;
        lastHudState = null;
        lastFrameOverlayState = null;
        return hudRoot;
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
        if (group.getTag() == HUD_ROOT_TAG) return null;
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

    private static void applyBrightnessBoost(Activity activity) {
        if (activity.getWindow() == null) return;
        WindowManager.LayoutParams lp = activity.getWindow().getAttributes();
        float target = LocketSettings.isBrightnessBoostEnabled() ? 1.0f : -1.0f;
        if (Math.abs(lp.screenBrightness - target) > 0.01f) {
            lp.screenBrightness = target;
            activity.getWindow().setAttributes(lp);
        }
    }

    /**
     * When PreviewView uses SurfaceView (no TextureView child), RenderEffect cannot run
     * directly on the hardware Surface. Provide a subtle translucent tint preview without
     * ever blocking or blacking out the SurfaceView; full grading still runs on capture.
     */
    private static void ensureSurfaceTintFallback(FrameLayout hudRoot, ViewGroup preview) {
        View existing = findByTag(hudRoot, TINT_TAG);
        String activeId = LocketSettings.getFilmStyleId();
        boolean needTint = LocketSettings.cameraPatchRegistered()
            && !LocketFilmStyle.ORIGINAL_ID.equals(activeId)
            && LocketPreviewWarp.findTextureView(preview) == null;
        if (!needTint) {
            if (existing != null) existing.setVisibility(View.GONE);
            return;
        }
        if (existing == null) {
            existing = new View(hudRoot.getContext());
            existing.setTag(TINT_TAG);
            existing.setClickable(false);
            existing.setFocusable(false);
            hudRoot.addView(existing, 0, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        LocketFilmStyle.Preset preset = LocketFilmStyle.presetFor(activeId);
        int[] rgb = LocketFilmStyle.applyToPixel(preset, 200, 180, 160, 50, 50, 100, 100);
        int alpha = preset.saturation <= 0.01 ? 0x36 : 0x24;
        existing.setBackgroundColor(Color.argb(alpha, rgb[0], rgb[1], rgb[2]));
        existing.setVisibility(View.VISIBLE);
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
            iv.setClipToOutline(true);
            iv.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    float rad = Math.min(view.getWidth(), view.getHeight()) * 0.135f;
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), rad);
                }
            });
            int insertIdx = findByTag(hudRoot, TINT_TAG) != null ? 1 : 0;
            hudRoot.addView(iv, Math.min(insertIdx, hudRoot.getChildCount()),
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
        }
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
            container.addView(grid, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Top-center Timer button aligned dead-level with Flash (top-left) and Zoom (top-right).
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

    /**
     * Top-right circular Lens / Zoom button matching Flash button size & margins on top-left.
     * Single tap cycles 1x -> 0.5x -> 2x -> 3x -> 5x; long-press resets directly to 1x.
     */
    private static void ensureZoomPill(
        Activity activity,
        ViewGroup container,
        boolean pbActive,
        boolean pbDeveloping,
        int previewWidth
    ) {
        View existing = findByTag(container, ZOOM_TAG);
        if (pbDeveloping || !LocketSettings.isZoomPickerEnabled()) {
            if (existing != null) container.removeView(existing);
            lastZoomState = null;
            return;
        }

        int btnSize = METRICS.topBtnSize > 0 ? METRICS.topBtnSize : dp(activity, 44);
        int topM = METRICS.topMargin > 0 ? METRICS.topMargin : dp(activity, 16);
        int sideM = METRICS.topSideMargin > 0 ? METRICS.topSideMargin : dp(activity, 16);
        int roundedTenth = Math.round(activeZoomRatio * 10f);
        String state = "circle:" + roundedTenth + ":" + btnSize + ":" + topM + ":" + sideM;
        if (existing != null && state.equals(lastZoomState)) {
            return;
        }
        lastZoomState = state;
        if (existing != null) container.removeView(existing);

        boolean zoomed = Math.abs(activeZoomRatio - 1.0f) > 0.05f;

        TextView btn = new TextView(activity);
        btn.setTag(ZOOM_TAG);
        btn.setText(formatZoomLabel(activeZoomRatio));
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setIncludeFontPadding(false);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(zoomed ? 0xFF111113 : 0xFFF5F5F7);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(zoomed ? 0xEEFFB000 : 0x88141417);
        bg.setStroke(dp(activity, 1), zoomed ? 0xFFFFFFFF : 0x44FFFFFF);
        btn.setBackground(bg);

        btn.setOnClickListener(v -> cycleZoomRatio(activity));
        btn.setOnLongClickListener(v -> {
            applyZoomRatio(activity, 1.0f);
            return true;
        });

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(btnSize, btnSize);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.topMargin = topM;
        lp.rightMargin = sideM;
        container.addView(btn, lp);
    }

    private static String formatZoomLabel(float ratio) {
        float rounded = Math.round(ratio * 10f) / 10f;
        if (Math.abs(rounded - Math.round(rounded)) < 0.05f) {
            return Math.round(rounded) + "×";
        }
        return String.format(Locale.US, "%.1f×", rounded);
    }

    private static int nearestZoomStopIndex(float ratio) {
        if (ratio < 0.92f) {
            // Map any ultrawide ratio (0.5x / 0.6x / 0.67x) to the 0.5x stop
            for (int i = 0; i < ZOOM_STOPS.length; i++) {
                if (ZOOM_STOPS[i] < 0.9f) return i;
            }
        }
        int best = 0; // 1.0f
        float bestDiff = Float.MAX_VALUE;
        for (int i = 0; i < ZOOM_STOPS.length; i++) {
            float diff = Math.abs(ratio - ZOOM_STOPS[i]);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = i;
            }
        }
        return best;
    }

    public static void cycleZoomRatio(Activity activity) {
        int startIdx = (nearestZoomStopIndex(activeZoomRatio) + 1) % ZOOM_STOPS.length;
        tryCycleFrom(activity, startIdx, 0);
    }

    private static void tryCycleFrom(Activity activity, int stopIndex, int attempted) {
        if (attempted >= ZOOM_STOPS.length) {
            if (activity != null && !activity.isFinishing()) {
                Toast.makeText(activity, "Camera hiện tại không hỗ trợ đổi mức zoom", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        float target = ZOOM_STOPS[stopIndex];
        // For the 0.5x stop, snap immediately to hardware minZoom if known & ultrawide (< 0.98x)
        if (target < 0.99f) {
            float hwMin = detectWidestSupportedZoom();
            if (!Float.isNaN(hwMin) && hwMin >= 0.4f && hwMin < 0.98f) {
                target = Math.max(0.5f, hwMin);
            }
        }

        ZoomDispatchResult res = dispatchZoom(activity, target, true, stopIndex, attempted);
        if (res == ZoomDispatchResult.ACCEPTED) {
            activeZoomRatio = target;
            lastZoomState = null;
            refreshHud(activity);
            return;
        }
        if (res == ZoomDispatchResult.OUT_OF_RANGE) {
            if (target < 0.99f) {
                float wideApplied = tryWideFallbacks(activity, target);
                if (!Float.isNaN(wideApplied)) {
                    activeZoomRatio = wideApplied;
                    lastZoomState = null;
                    refreshHud(activity);
                    return;
                }
            }
            tryCycleFrom(activity, (stopIndex + 1) % ZOOM_STOPS.length, attempted + 1);
            return;
        }
        if (activity != null && !activity.isFinishing()) {
            Toast.makeText(activity, "Camera chưa sẵn sàng để đổi ống kính", Toast.LENGTH_SHORT).show();
        }
    }

    private static float tryWideFallbacks(Activity activity, float failedRatio) {
        float hwMin = detectWidestSupportedZoom();
        float[] probes = {
            (!Float.isNaN(hwMin) && hwMin >= 0.4f && hwMin < 0.98f) ? hwMin : Float.NaN,
            0.55f, 0.6f, 0.65f, 0.67f, 0.7f
        };
        for (float p : probes) {
            if (Float.isNaN(p) || Math.abs(p - failedRatio) < 0.02f || p >= 0.98f) continue;
            if (dispatchZoom(activity, p, false, -1, 0) == ZoomDispatchResult.ACCEPTED) {
                return p;
            }
        }
        return Float.NaN;
    }

    private static float detectWidestSupportedZoom() {
        List<ZoomEntry> candidates = orderedZoomCandidates();
        float best = Float.NaN;
        for (ZoomEntry e : candidates) {
            probeZoomStateRange(e);
            if (!Float.isNaN(e.minZoom) && e.minZoom >= 0.35f && e.minZoom < 0.98f) {
                if (Float.isNaN(best) || e.minZoom < best) {
                    best = e.minZoom;
                }
            }
        }
        return best;
    }

    public static void applyZoomRatio(Activity activity, float ratio) {
        ZoomDispatchResult res = dispatchZoom(activity, ratio, false, -1, 0);
        if (res == ZoomDispatchResult.ACCEPTED) {
            activeZoomRatio = ratio;
            lastZoomState = null;
            refreshHud(activity);
        } else if (res == ZoomDispatchResult.NO_CONTROLLER && activity != null && !activity.isFinishing()) {
            Toast.makeText(activity, "Camera chưa sẵn sàng để đổi ống kính", Toast.LENGTH_SHORT).show();
        }
    }

    private enum ZoomDispatchResult {
        ACCEPTED,
        OUT_OF_RANGE,
        NO_CONTROLLER
    }

    private static List<ZoomEntry> orderedZoomCandidates() {
        List<ZoomEntry> snapshot;
        synchronized (TRACKED_ZOOM) {
            snapshot = new ArrayList<>(TRACKED_ZOOM.size());
            for (int i = TRACKED_ZOOM.size() - 1; i >= 0; i--) {
                ZoomEntry e = TRACKED_ZOOM.get(i);
                if (e.get() == null) {
                    TRACKED_ZOOM.remove(i);
                    if (activeZoomEntry == e) activeZoomEntry = null;
                    if (lastZoomEntry == e) lastZoomEntry = null;
                } else {
                    snapshot.add(e);
                }
            }
        }
        // Prioritize most recently created/bound controller first so switching Front <-> Back
        // never gets stuck behind a stale Front camera controller with minZoom=1.0!
        List<ZoomEntry> ordered = new ArrayList<>(snapshot.size() + 2);
        addUniqueCandidate(ordered, lastZoomEntry);
        addUniqueCandidate(ordered, activeZoomEntry);
        for (ZoomEntry e : snapshot) {
            addUniqueCandidate(ordered, e);
        }
        return ordered;
    }

    private static void addUniqueCandidate(List<ZoomEntry> list, ZoomEntry candidate) {
        if (candidate == null || candidate.get() == null) return;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == candidate) return;
        }
        list.add(candidate);
    }

    private static ZoomDispatchResult dispatchZoom(
        Activity activity,
        float ratio,
        boolean cycling,
        int stopIndex,
        int attempted
    ) {
        List<ZoomEntry> candidates = orderedZoomCandidates();
        if (!candidates.isEmpty()) {
            return tryCandidates(activity, candidates, 0, ratio, cycling, stopIndex, attempted);
        }

        ViewGroup preview = findPreviewView(activity);
        if (preview != null) {
            try {
                Method getController = preview.getClass().getMethod("getController");
                Object cameraController = getController.invoke(preview);
                if (cameraController != null) {
                    Method setZoom = cameraController.getClass().getMethod("setZoomRatio", float.class);
                    Object res = setZoom.invoke(cameraController, ratio);
                    if (res instanceof Future<?>) {
                        Future<?> f = (Future<?>) res;
                        if (f.isDone()) {
                            try {
                                f.get();
                                return ZoomDispatchResult.ACCEPTED;
                            } catch (Throwable failure) {
                                return isOutOfRangeFailure(failure)
                                    ? ZoomDispatchResult.OUT_OF_RANGE
                                    : ZoomDispatchResult.NO_CONTROLLER;
                            }
                        }
                    }
                    return ZoomDispatchResult.ACCEPTED;
                }
            } catch (Throwable ignored) {
            }
        }
        return ZoomDispatchResult.NO_CONTROLLER;
    }

    private static ZoomDispatchResult tryCandidates(
        Activity activity,
        List<ZoomEntry> candidates,
        int startIndex,
        float ratio,
        boolean cycling,
        int stopIndex,
        int attempted
    ) {
        boolean sawOutOfRange = false;
        for (int i = startIndex; i < candidates.size(); i++) {
            ZoomEntry entry = candidates.get(i);
            Object ctrl = entry.get();
            if (ctrl == null) continue;
            Method setter = findZoomSetter(ctrl.getClass());
            if (setter == null) continue;

            Object res;
            APPLYING_ZOOM.set(Boolean.TRUE);
            try {
                res = setter.invoke(ctrl, ratio);
            } catch (Throwable ignored) {
                continue;
            } finally {
                APPLYING_ZOOM.remove();
            }

            if (!(res instanceof Future<?>)) {
                activeZoomEntry = entry;
                return ZoomDispatchResult.ACCEPTED;
            }

            Future<?> future = (Future<?>) res;
            if (!future.isDone()) {
                activeZoomEntry = entry;
                watchAsyncZoomFuture(activity, entry, candidates, i + 1, future, ratio, cycling, stopIndex, attempted);
                return ZoomDispatchResult.ACCEPTED;
            }

            try {
                future.get();
                activeZoomEntry = entry;
                return ZoomDispatchResult.ACCEPTED;
            } catch (Throwable failure) {
                if (isOutOfRangeFailure(failure)) {
                    parseZoomRangeInto(entry, failure);
                    sawOutOfRange = true;
                    // Keep checking other candidates! An unbound front camera validates
                    // range [1.0, 4.0] before checking active state and must not block back 0.5x!
                    continue;
                }
                if (isCameraInactiveFailure(failure)) {
                    continue;
                }
                sawOutOfRange = true;
            }
        }
        return sawOutOfRange ? ZoomDispatchResult.OUT_OF_RANGE : ZoomDispatchResult.NO_CONTROLLER;
    }

    private static void watchAsyncZoomFuture(
        Activity activity,
        ZoomEntry entry,
        List<ZoomEntry> candidates,
        int nextCandidateIdx,
        Future<?> future,
        float requestedRatio,
        boolean cycling,
        int stopIndex,
        int attempted
    ) {
        MAIN.postDelayed(() -> {
            if (!future.isDone()) return;
            try {
                future.get();
            } catch (Throwable failure) {
                if (isOutOfRangeFailure(failure)) {
                    parseZoomRangeInto(entry, failure);
                    if (nextCandidateIdx < candidates.size()) {
                        ZoomDispatchResult alt = tryCandidates(
                            activity, candidates, nextCandidateIdx, requestedRatio, cycling, stopIndex, attempted);
                        if (alt == ZoomDispatchResult.ACCEPTED) {
                            return;
                        }
                    }
                    if (cycling && stopIndex >= 0) {
                        if (requestedRatio < 0.99f) {
                            float wideApplied = tryWideFallbacks(activity, requestedRatio);
                            if (!Float.isNaN(wideApplied)) {
                                activeZoomRatio = wideApplied;
                                lastZoomState = null;
                                refreshHud(activity);
                                return;
                            }
                        }
                        tryCycleFrom(activity, (stopIndex + 1) % ZOOM_STOPS.length, attempted + 1);
                    } else if (requestedRatio < 0.99f && activity != null && !activity.isFinishing()) {
                        activeZoomRatio = 1.0f;
                        lastZoomState = null;
                        refreshHud(activity);
                    }
                } else if (isCameraInactiveFailure(failure) && nextCandidateIdx < candidates.size()) {
                    ZoomDispatchResult retry = tryCandidates(
                        activity, candidates, nextCandidateIdx, requestedRatio, cycling, stopIndex, attempted);
                    if (retry == ZoomDispatchResult.OUT_OF_RANGE && cycling && stopIndex >= 0) {
                        tryCycleFrom(activity, (stopIndex + 1) % ZOOM_STOPS.length, attempted + 1);
                    }
                }
            }
        }, 140L);
    }

    /**
     * Inspects CameraX ZoomControl / ZoomState fields via reflection to discover hardware
     * [minZoomRatio, maxZoomRatio] without triggering an exception.
     */
    private static void probeZoomStateRange(ZoomEntry entry) {
        if (entry == null || !Float.isNaN(entry.minZoom)) return;
        Object ctrl = entry.get();
        if (ctrl == null) return;
        try {
            Class<?> cls = ctrl.getClass();
            for (Field f : cls.getDeclaredFields()) {
                f.setAccessible(true);
                Object val = f.get(ctrl);
                if (val == null) continue;
                if (extractRangeFromZoomState(entry, val)) return;
                // Unwrap LiveData.getValue() if field is MutableLiveData<ZoomState>
                try {
                    Method getVal = val.getClass().getMethod("getValue");
                    Object inner = getVal.invoke(val);
                    if (inner != null && extractRangeFromZoomState(entry, inner)) return;
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean extractRangeFromZoomState(ZoomEntry entry, Object stateObj) {
        try {
            Method getMin = stateObj.getClass().getMethod("getMinZoomRatio");
            Method getMax = stateObj.getClass().getMethod("getMaxZoomRatio");
            Object minO = getMin.invoke(stateObj);
            Object maxO = getMax.invoke(stateObj);
            if (minO instanceof Float && maxO instanceof Float) {
                float min = (Float) minO;
                float max = (Float) maxO;
                if (min > 0.1f && max >= min) {
                    entry.minZoom = min;
                    entry.maxZoom = max;
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static Method findZoomSetter(Class<?> cls) {
        Method cached = ZOOM_SETTERS.get(cls);
        if (cached != null) return cached;
        Method found = null;
        try {
            found = cls.getMethod("e", float.class);
        } catch (Throwable ignored) {
            for (Method m : cls.getDeclaredMethods()) {
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 1 && params[0] == float.class
                        && m.getReturnType() != void.class) {
                    m.setAccessible(true);
                    found = m;
                    break;
                }
            }
        }
        if (found != null) {
            ZOOM_SETTERS.put(cls, found);
        }
        return found;
    }

    private static boolean isOutOfRangeFailure(Throwable t) {
        Throwable cur = t;
        for (int depth = 0; cur != null && depth < 5; depth++) {
            if (cur instanceof IllegalArgumentException) {
                return true;
            }
            String msg = cur.getMessage();
            if (msg != null) {
                String lower = msg.toLowerCase(Locale.US);
                if (lower.contains("range") || lower.contains("zoomratio")) {
                    return true;
                }
            }
            cur = cur.getCause();
        }
        return false;
    }

    private static boolean isCameraInactiveFailure(Throwable t) {
        Throwable cur = t;
        for (int depth = 0; cur != null && depth < 5; depth++) {
            String msg = cur.getMessage();
            if (msg != null) {
                String lower = msg.toLowerCase(Locale.US);
                if (lower.contains("not active") || lower.contains("closed")
                        || lower.contains("cancel") || lower.contains("disconnected")) {
                    return true;
                }
            }
            cur = cur.getCause();
        }
        return false;
    }

    private static void parseZoomRangeInto(ZoomEntry entry, Throwable t) {
        Throwable cur = t;
        for (int depth = 0; cur != null && depth < 5; depth++) {
            String msg = cur.getMessage();
            if (msg != null) {
                Matcher m = ZOOM_RANGE_PATTERN.matcher(msg);
                if (m.find()) {
                    try {
                        String g1 = m.group(1);
                        String g2 = m.group(2);
                        if (g1 != null && g2 != null) {
                            float min = Float.parseFloat(g1);
                            float max = Float.parseFloat(g2);
                            if (min > 0f && max >= min) {
                                entry.minZoom = min;
                                entry.maxZoom = max;
                                return;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
                Matcher m2 = MIN_ZOOM_TEXT_PATTERN.matcher(msg);
                if (m2.find()) {
                    try {
                        String g1 = m2.group(1);
                        if (g1 != null) {
                            float min = Float.parseFloat(g1);
                            if (min > 0.1f && min <= 2.0f) {
                                entry.minZoom = min;
                                return;
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            cur = cur.getCause();
        }
    }

    static void showCountdownView(Activity activity, int secondsLeft, Runnable onCancel) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View contentView = activity.findViewById(android.R.id.content);
        if (!(contentView instanceof ViewGroup)) return;
        FrameLayout hudRoot = ensureHudRoot(activity, (ViewGroup) contentView);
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
        View contentView = activity.findViewById(android.R.id.content);
        if (!(contentView instanceof ViewGroup)) return;
        View hudRoot = findByTag((ViewGroup) contentView, HUD_ROOT_TAG);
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
    private static void ensureHudControl(Activity activity, ViewGroup container, boolean pbActive) {
        boolean cameraEnabled = LocketSettings.cameraPatchRegistered();
        boolean photoboothEnabled = LocketSettings.photoboothPatchRegistered();
        View existing = findByTag(container, HUD_TAG);
        if (pbActive || (!cameraEnabled && !photoboothEnabled)) {
            if (existing != null) existing.setVisibility(View.GONE);
            lastHudState = null;
            return;
        }

        String activeStyle = LocketSettings.getFilmStyleId();
        String activeFrame = LocketSettings.getCameraFrameId();
        int pbCount = photoboothEnabled ? LocketSettings.getPhotoboothCount() : 0;
        boolean frameActive = cameraEnabled && LocketOverlayFrames.isActive(activeFrame);
        int fabSize = METRICS.bottomBtnSize > 0 ? METRICS.bottomBtnSize : dp(activity, 42);
        int fabBotM = METRICS.bottomMargin > 0 ? METRICS.bottomMargin : dp(activity, 16);
        int fabSideM = METRICS.bottomSideMargin > 0 ? METRICS.bottomSideMargin : dp(activity, 16);

        // Structural state intentionally excludes activeStyle when carousel is expanded so
        // tapping any filter updates selection in-place without resetting scroll position!
        String structuralState = cameraEnabled + ":" + photoboothEnabled + ":" + carouselExpanded
            + ":" + (carouselExpanded ? "open" : activeStyle) + ":" + frameActive + ":" + pbCount
            + ":" + fabSize + ":" + fabBotM + ":" + fabSideM;
        if (existing != null && structuralState.equals(lastHudState)) {
            if (carouselExpanded && existing instanceof LinearLayout) {
                updateCarouselSelectionInPlace(activity, (LinearLayout) existing, activeStyle);
            }
            return;
        }
        lastHudState = structuralState;
        if (existing != null) {
            container.removeView(existing);
        }

        if (!carouselExpanded) {
            boolean filterActive = cameraEnabled
                && !LocketFilmStyle.ORIGINAL_ID.equals(activeStyle);
            boolean anyActive = filterActive || frameActive || pbCount > 0;

            TextView fab = new TextView(activity);
            fab.setTag(HUD_TAG);
            fab.setText("✨");
            fab.setIncludeFontPadding(false);
            fab.setGravity(Gravity.CENTER);

            if (frameActive) {
                // Slim translucent edge-docked tab on right-center so it NEVER blocks any frame corner/footer
                fab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                fab.setTextColor(0xFFF5F5F7);
                fab.setAlpha(0.78f);
                GradientDrawable tabBg = new GradientDrawable();
                tabBg.setColor(0x7A141418);
                float rad = dp(activity, 14);
                tabBg.setCornerRadii(new float[]{rad, rad, 0f, 0f, 0f, 0f, rad, rad});
                tabBg.setStroke(dp(activity, 1), 0x44FFFFFF);
                fab.setBackground(tabBg);
                fab.setElevation(dp(activity, 4));

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    dp(activity, 28), dp(activity, 48));
                lp.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
                lp.rightMargin = 0;
                container.addView(fab, lp);
            } else {
                fab.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
                fab.setTextColor(anyActive ? 0xFF111113 : 0xFFF5F5F7);
                GradientDrawable fabBg = new GradientDrawable();
                fabBg.setShape(GradientDrawable.OVAL);
                fabBg.setColor(anyActive ? 0xEEFFB000 : 0x88141417);
                fabBg.setStroke(dp(activity, 1), anyActive ? 0xFFFFFFFF : 0x44FFFFFF);
                fab.setBackground(fabBg);
                fab.setElevation(dp(activity, 4));

                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(fabSize, fabSize);
                lp.gravity = Gravity.BOTTOM | Gravity.END;
                lp.rightMargin = fabSideM;
                lp.bottomMargin = fabBotM;
                container.addView(fab, lp);
            }

            fab.setOnClickListener(v -> {
                carouselExpanded = true;
                refreshHud(activity);
            });
            fab.setOnLongClickListener(v -> {
                showFilterAndPhotoboothSheet(activity);
                return true;
            });
            return;
        }

        // Expanded opaque inline camera carousel: [ ✕ ]  [ cam1 cam2 cam3 ... ]  [ 🎞 ]
        // Sized & positioned to cleanly cover/hide Locket's bottom-left Photo/Video toggle while open.
        LinearLayout bar = new LinearLayout(activity);
        bar.setTag(HUD_TAG);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setClickable(true);
        bar.setFocusable(true);
        bar.setElevation(dp(activity, 8));
        bar.setMinimumHeight(Math.max(dp(activity, 54), fabSize + dp(activity, 12)));
        bar.setPadding(dp(activity, 10), dp(activity, 7), dp(activity, 10), dp(activity, 7));
        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(0xFA121216);
        barBg.setCornerRadius(dp(activity, 26));
        barBg.setStroke(dp(activity, 1), 0x38FFFFFF);
        bar.setBackground(barBg);

        // Left close button (✕)
        TextView closeBtn = circleIconBtn(activity, "✕", false);
        closeBtn.setOnClickListener(v -> {
            carouselExpanded = false;
            refreshHud(activity);
        });
        bar.addView(closeBtn, new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 36)));

        // Center horizontal retro camera carousel
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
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
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setPadding(dp(activity, 6), dp(activity, 2), dp(activity, 6), dp(activity, 2));

            MiniCameraView cam = new MiniCameraView(activity, bodyColor, selected);
            cell.addView(cam, new LinearLayout.LayoutParams(dp(activity, 42), dp(activity, 31)));

            TextView lbl = new TextView(activity);
            lbl.setText(shortName(preset.label));
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            lbl.setTextColor(selected ? 0xFFFFB000 : 0xDDE4E4E7);
            lbl.setTypeface(selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            lbl.setSingleLine(true);
            cell.addView(lbl);

            cell.setOnClickListener(v -> {
                savedCarouselScrollX = scroll.getScrollX();
                LocketSettings.setFilmStyleId(preset.id);
                updateCarouselSelectionInPlace(activity, bar, preset.id);
                ViewGroup preview = findPreviewView(activity);
                if (preview != null) {
                    LocketPreviewWarp.applyLiveEffect(preview);
                    ensureSurfaceTintFallback((FrameLayout) container, preview);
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
        sLp.leftMargin = dp(activity, 6);
        sLp.rightMargin = dp(activity, 6);
        bar.addView(scroll, sLp);

        // Right Photobooth & Filter Sheet button
        TextView sheetBtn = circleIconBtn(activity, "🎞", true);
        sheetBtn.setOnClickListener(v -> showFilterAndPhotoboothSheet(activity));
        bar.addView(sheetBtn, new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 36)));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM;
        int sideInset = Math.max(dp(activity, 10), fabSideM - dp(activity, 6));
        int botInset = Math.max(dp(activity, 8), fabBotM - dp(activity, 6));
        lp.leftMargin = sideInset;
        lp.rightMargin = sideInset;
        lp.bottomMargin = botInset;
        container.addView(bar, lp);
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
            if (cell.getChildCount() >= 2) {
                View camV = cell.getChildAt(0);
                View lblV = cell.getChildAt(1);
                if (camV instanceof MiniCameraView) {
                    ((MiniCameraView) camV).setSelectedState(sel);
                }
                if (lblV instanceof TextView) {
                    TextView tv = (TextView) lblV;
                    tv.setTextColor(sel ? 0xFFFFB000 : 0xDDE4E4E7);
                    tv.setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                }
            }
        }
    }

    /**
     * Dark Bottom Sheet drawer ("Kho Filter & Photobooth") matching the iOS reference UI.
     */
    public static void showFilterAndPhotoboothSheet(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF5141417);
        float r = dp(activity, 26);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        root.setBackground(bg);
        root.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 18));

        // Drag handle
        View handle = new View(activity);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x55FFFFFF);
        hBg.setCornerRadius(dp(activity, 99));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(activity, 40), dp(activity, 4));
        hLp.gravity = Gravity.CENTER_HORIZONTAL;
        hLp.bottomMargin = dp(activity, 12);
        root.addView(handle, hLp);

        // Header row: Title + Aqua Settings shortcut
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(activity);
        title.setText("Kho Filter, Khung & Photobooth ♡");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        title.setTextColor(0xFFF5F5F7);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView aquaBtn = new TextView(activity);
        aquaBtn.setText("⚙ Aqua");
        aquaBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        aquaBtn.setTypeface(Typeface.DEFAULT_BOLD);
        aquaBtn.setTextColor(0xFFFFB000);
        aquaBtn.setPadding(dp(activity, 12), dp(activity, 6), dp(activity, 12), dp(activity, 6));
        GradientDrawable aBg = new GradientDrawable();
        aBg.setColor(0x22FFB000);
        aBg.setCornerRadius(dp(activity, 999));
        aBg.setStroke(1, 0x55FFB000);
        aquaBtn.setBackground(aBg);
        aquaBtn.setOnClickListener(v -> {
            dialog.dismiss();
            LocketSettingsPage.show(activity);
        });
        header.addView(aquaBtn);
        root.addView(header);

        ScrollView vertical = new ScrollView(activity);
        vertical.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(activity, 12), 0, dp(activity, 8));

        // Section 1: Film & Lens Filters horizontal strip
        if (LocketSettings.cameraPatchRegistered()) {
            content.addView(sectionHeader(activity, "✨ Filter màu & ống kính"));
            HorizontalScrollView fScroll = new HorizontalScrollView(activity);
            fScroll.setHorizontalScrollBarEnabled(false);
            LinearLayout fRow = new LinearLayout(activity);
            fRow.setOrientation(LinearLayout.HORIZONTAL);

            String activeStyle = LocketSettings.getFilmStyleId();
            for (LocketFilmStyle.Preset preset : LocketFilmStyle.presets()) {
                boolean selected = preset.id.equals(activeStyle);
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER_HORIZONTAL);
                card.setPadding(dp(activity, 4), dp(activity, 4), dp(activity, 4), dp(activity, 4));

                View tile = new View(activity);
                int[] rgb = LocketFilmStyle.applyToPixel(preset, 210, 165, 130, 50, 50, 100, 100);
                GradientDrawable tileBg = new GradientDrawable();
                tileBg.setColor(Color.rgb(rgb[0], rgb[1], rgb[2]));
                tileBg.setCornerRadius(dp(activity, 14));
                tileBg.setStroke(dp(activity, selected ? 2 : 1), selected ? 0xFFFFB000 : 0x33FFFFFF);
                tile.setBackground(tileBg);
                card.addView(tile, new LinearLayout.LayoutParams(dp(activity, 64), dp(activity, 64)));

                TextView name = new TextView(activity);
                name.setText(preset.label);
                name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                name.setTextColor(selected ? 0xFFFFB000 : 0xFFE4E4E7);
                name.setGravity(Gravity.CENTER);
                name.setMaxLines(2);
                name.setPadding(0, dp(activity, 4), 0, 0);
                card.addView(name, new LinearLayout.LayoutParams(dp(activity, 70), ViewGroup.LayoutParams.WRAP_CONTENT));

                card.setOnClickListener(v -> {
                    LocketSettings.setFilmStyleId(preset.id);
                    dialog.dismiss();
                    refreshHud(activity);
                });
                fRow.addView(card);
            }
            fScroll.addView(fRow);
            content.addView(fScroll);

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
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tv.setGravity(Gravity.CENTER);
        tv.setTextColor(goldAccent ? 0xFF111113 : 0xFFF5F5F7);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(goldAccent ? 0xEEFFB000 : 0x55FFFFFF);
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
     * Retro mini-camera icon drawn on Canvas for the viewfinder filter carousel.
     */
    private static final class MiniCameraView extends View {
        private final int bodyColor;
        private boolean selected;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        MiniCameraView(Context ctx, int bodyColor, boolean selected) {
            super(ctx);
            this.bodyColor = bodyColor;
            this.selected = selected;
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
            float pad = 3f;

            // Top shutter bump
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(bodyColor);
            canvas.drawRoundRect(new RectF(w * 0.22f, pad, w * 0.44f, h * 0.26f), 4f, 4f, paint);

            // Camera body
            RectF body = new RectF(pad, h * 0.18f, w - pad, h - pad);
            canvas.drawRoundRect(body, h * 0.22f, h * 0.22f, paint);

            // Center lens ring
            float cx = w * 0.52f;
            float cy = h * 0.56f;
            float r = Math.min(w, h) * 0.26f;
            paint.setColor(0xFF18181B);
            canvas.drawCircle(cx, cy, r, paint);
            paint.setColor(0xFF3F3F46);
            canvas.drawCircle(cx, cy, r * 0.62f, paint);
            paint.setColor(0xAAFFFFFF);
            canvas.drawCircle(cx - r * 0.22f, cy - r * 0.22f, r * 0.18f, paint);

            // Small flash window
            paint.setColor(0xDDFFFFFF);
            canvas.drawRoundRect(new RectF(w * 0.74f, h * 0.26f, w * 0.88f, h * 0.38f), 2f, 2f, paint);

            // Selection ring
            if (selected) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(3.5f);
                paint.setColor(0xFFFFB000);
                canvas.drawRoundRect(body, h * 0.22f, h * 0.22f, paint);
            }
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
