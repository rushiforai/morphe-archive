package org.ungoogled.ui;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.Checkable;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.List;

/**
 * UI overlays for MobileSpeedCameras:
 *  1) Dedicated floating Radar button on the main Google Maps view (MapsActivity) using Maps' own
 *     floating button halo (Shapes.fabBackground), with long-press drag repositioning.
 *  2) Animated Visible-Map Spotlight overlay that scans the current map viewport and renders
 *     temporary pulsing red glow rings at live 60 fps projected screen coordinates (bearing + tilt
 *     aware) while passing map pan/zoom gestures straight through.
 *  3) Vertical Approach Distance Rail (NavDistanceRailView) during active navigation: a rock-solid,
 *     touch-transparent vertical distance gauge showing your vehicle chevron at 0 m, graduated
 *     horizon scale, live shrinking approach line, gliding camera target node, and secondary pips.
 *  4) Split-second full-screen crimson alert flash (RedAlertFlashView) + fixed-geometry high-contrast
 *     in-navigation warning HUD (NavAlertView), plus DebugSimRoadView in Test Live Nav simulator.
 *
 * Uses named static classes exclusively (no anonymous inner classes) for D8 compatibility.
 */
final class MobileCameraOverlay {
    private MobileCameraOverlay() {}

    private static final String KEY_BTN_X_FRAC = "mobile_radar_btn_x";
    private static final String KEY_BTN_Y_FRAC = "mobile_radar_btn_y";
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final DecelerateInterpolator DECEL_INTERP = new DecelerateInterpolator(1.6f);
    private static final UiTicker UI_TICKER = new UiTicker();
    private static final SyncRunnable TRANSIT_UI_SYNC_RUNNABLE = new SyncRunnable();
    private static final SpotlightExpireRunnable SPOTLIGHT_EXPIRE = new SpotlightExpireRunnable();
    private static final ClearWakeFlagsRunnable CLEAR_WAKE_FLAGS = new ClearWakeFlagsRunnable();
    private static final WakeMarkersRunnable WAKE_MARKERS = new WakeMarkersRunnable();
    private static boolean tickerRunning;
    private static volatile long lastCameraActivityElapsed;
    private static volatile boolean wakeMarkersPosted;

    private static WeakReference<Activity> foregroundMaps = new WeakReference<>(null);
    private static RadarFabView fabView;
    private static MapSpotlightView spotlightView;
    private static NavRoadMarkersView navRoadMarkersView;
    private static DebugSimRoadView debugSimRoadView;
    private static NavDistanceRailView navRailView;
    private static RedAlertFlashView redFlashView;
    private static NavAlertView navAlertView;
    private static MinModeTrapBannerView minModeBannerView;
    private static DebugHudView debugHudView;
    private static DebugNavBarView debugNavBarView;

    private static final long PULSE_DURATION_MS = 2_800L;
    private static final long WATCHER_GLOW_DURATION_MS = 6_200L;
    private static final long RED_FLASH_DURATION_MS = 620L;

    private static volatile boolean spotlightOpen;
    private static volatile long scanStartedElapsed;
    private static volatile long scanRevealElapsed;
    private static volatile long pulseStartElapsed;
    private static volatile long pulseEndElapsed;
    private static volatile long lastFabTapElapsed;

    // Active navigation / watcher alert & red flash state (updated on main thread)
    private static MobileSpeedCameras.MobileCamera activeAlertCam;
    private static double activeAlertDistM;
    private static boolean activeAlertOnRoute;
    private static boolean activeAlertPassed;
    private static boolean watcherAlertMode;
    private static long activeAlertShownElapsed;
    private static String dismissedAlertId;

    // Hysteresis-stabilized layout state so nav banners/rails never bounce on transient Maps UI chips
    private static int stabilizedAlertDecorW = -1, stabilizedAlertDecorH = -1;
    private static int stabilizedAlertTop = -1;
    private static int pendingAlertTop = -1;
    private static int pendingAlertTopStreak = 0;

    private static int stabilizedRailTop = -1, stabilizedRailH = -1;
    private static int pendingRailTop = -1, pendingRailH = -1;
    private static int pendingRailStreak = 0;
    private static int missingDecorTicks = 0;

    private static volatile long redFlashStartElapsed;

    static void onActivityResumed(Activity a) {
        if (a != null && MAPS_ACTIVITY.equals(a.getClass().getName())) {
            foregroundMaps = new WeakReference<>(a);
            if (MobileSpeedCameras.hasFreshWatcherWake()) {
                applyWatcherWakeWindow(a);
                long wakeElapsed = MobileSpeedCameras.watcherWakeElapsed();
                if (wakeElapsed > 0L && (SystemClock.elapsedRealtime() - wakeElapsed) < 8_000L
                        && redFlashStartElapsed < wakeElapsed) {
                    redFlashStartElapsed = SystemClock.elapsedRealtime();
                }
            }
        }
        ensureTicker();
    }

    static void onWatcherWakeTriggered() {
        MAIN.post(new WatcherWakeRunnable());
    }

    private static void applyWatcherWakeWindow(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        try {
            if (Build.VERSION.SDK_INT >= 27) {
                a.setShowWhenLocked(true);
                a.setTurnScreenOn(true);
            }
            if (a.getWindow() != null) {
                a.getWindow().addFlags(
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            MAIN.removeCallbacks(CLEAR_WAKE_FLAGS);
            MAIN.postDelayed(CLEAR_WAKE_FLAGS, 24_000L);
        } catch (Throwable ignored) {}
    }

    private static void clearWatcherWakeWindow(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        try {
            if (Build.VERSION.SDK_INT >= 27) {
                a.setShowWhenLocked(false);
                a.setTurnScreenOn(false);
            }
            if (a.getWindow() != null) {
                a.getWindow().clearFlags(
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {}
    }

    static void onActivityPaused(Activity a) {
        Activity cur = foregroundMaps.get();
        if (cur == a) {
            foregroundMaps = new WeakReference<>(null);
        }
        syncUiNow();
    }

    static boolean anyTrapFeatureActive() {
        return MobileSpeedCameras.ON
                || (Shapes.speedCamerasPatched() && (SpeedCameras.ON || SpeedCameras.MAP || SpeedCameras.FLOCK || SpeedCameras.FLOCK_MAP || SpeedCameras.FLOCK_ALERT))
                || (Shapes.wazeAlertsPatched() && (WazeAlerts.ON || WazeAlerts.MAP || WazeAlerts.CHIME));
    }

    static void onSettingsOrStateChanged() {
        if (anyTrapFeatureActive()) {
            ensureTicker();
        } else {
            MAIN.post(new SyncRunnable());
        }
    }

    static void requestTransitUiSync() {
        MAIN.removeCallbacks(TRANSIT_UI_SYNC_RUNNABLE);
        MAIN.post(TRANSIT_UI_SYNC_RUNNABLE);
        MAIN.postDelayed(TRANSIT_UI_SYNC_RUNNABLE, 180L);
    }

    /** Called when Google Maps enters or exits its 1 Hz black-and-white MinMode navigation screen. */
    static void onMinModeStateChanged() {
        if (MobileSpeedCameras.ON) {
            ensureTicker();
        } else {
            MAIN.post(new SyncRunnable());
        }
    }

    /** Called on every live map camera change so idle-paused road markers wake on the first motion frame. */
    static void notifyCameraActivity() {
        lastCameraActivityElapsed = SystemClock.elapsedRealtime();
        NavRoadMarkersView v = navRoadMarkersView;
        if (v != null && !v.running && !wakeMarkersPosted) {
            wakeMarkersPosted = true;
            MAIN.post(WAKE_MARKERS);
        }
    }

    static void onEnteredNavigation() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(new EnteredNavRunnable());
            return;
        }
        MAIN.removeCallbacks(SPOTLIGHT_EXPIRE);
        spotlightOpen = false;
        resetNavLayoutStability();
        if (navRoadMarkersView != null) {
            navRoadMarkersView.clearMarkersNow();
        }
        syncUiNow();
    }

    static void onExitedNavigation() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(new ExitedNavRunnable());
            return;
        }
        MAIN.removeCallbacks(SPOTLIGHT_EXPIRE);
        spotlightOpen = false;
        scanStartedElapsed = 0L;
        pulseStartElapsed = 0L;
        pulseEndElapsed = 0L;
        lastFabTapElapsed = 0L;
        redFlashStartElapsed = 0L;
        dismissedAlertId = null;
        resetNavLayoutStability();
        clearNavAlertOnMain();
        detachNavViews();
        if (spotlightView != null) {
            spotlightView.stopFrames();
            detachView(spotlightView);
            spotlightView = null;
        }
        syncUiNow();
        MAIN.postDelayed(new SyncRunnable(), 360L);
    }

    static void onExitedDebugNavigation() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(new ExitedDebugNavRunnable());
            return;
        }
        redFlashStartElapsed = 0L;
        dismissedAlertId = null;
        resetNavLayoutStability();
        clearNavAlertOnMain();
        detachNavViews();
        syncUiNow();
        MAIN.postDelayed(new SyncRunnable(), 180L);
    }

    private static void resetNavLayoutStability() {
        stabilizedAlertDecorW = -1;
        stabilizedAlertDecorH = -1;
        stabilizedAlertTop = -1;
        pendingAlertTop = -1;
        pendingAlertTopStreak = 0;
        stabilizedRailTop = -1;
        stabilizedRailH = -1;
        pendingRailTop = -1;
        pendingRailH = -1;
        pendingRailStreak = 0;
        missingDecorTicks = 0;
    }

    private static void scheduleSpotlightExpire(long delayMs) {
        MAIN.removeCallbacks(SPOTLIGHT_EXPIRE);
        MAIN.postDelayed(SPOTLIGHT_EXPIRE, Math.max(80L, delayMs));
    }

    static void notifyScanStarted() {
        long now = SystemClock.elapsedRealtime();
        boolean freshStart = !spotlightOpen || (now - scanStartedElapsed) > 500L;
        if (freshStart) {
            scanStartedElapsed = now;
            scanRevealElapsed = now;
            pulseStartElapsed = now;
            pulseEndElapsed = now + PULSE_DURATION_MS;
            spotlightOpen = true;
            MobileSpeedCameras.invalidateAndRefreshMapPins();
            scheduleSpotlightExpire(PULSE_DURATION_MS + 40L);
            MAIN.post(new PulseResetRunnable());
        } else {
            spotlightOpen = true;
            if (pulseEndElapsed < now + PULSE_DURATION_MS) {
                pulseEndElapsed = now + PULSE_DURATION_MS;
            }
            scheduleSpotlightExpire(pulseEndElapsed - now + 40L);
            MAIN.post(new SyncRunnable());
        }
    }

    static void notifyScanCacheHit() {
        MAIN.post(new SyncRunnable());
    }

    static void notifyScanFinished() {
        long now = SystemClock.elapsedRealtime();
        if (spotlightOpen) {
            scanRevealElapsed = now;
            pulseEndElapsed = Math.max(pulseEndElapsed, now + 2_400L);
            scheduleSpotlightExpire(pulseEndElapsed - now + 40L);
        }
        MAIN.post(new SyncRunnable());
    }

    static void notifyBackgroundPollFinished() {
        MAIN.post(new SyncRunnable());
    }

    static void triggerRedFlash() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(new RedFlashRunnable());
            return;
        }
        if (!MobileSpeedCameras.ON || !MobileSpeedCameras.NAV || !MobileSpeedCameras.isNavOrDebugActive()) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if ((now - redFlashStartElapsed) < 350L) {
            return;
        }
        redFlashStartElapsed = now;
        syncNavViews();
        if (redFlashView != null) {
            redFlashView.syncFrames();
        }
    }

    static void onPlaceSheetUpdated() {
        PlaceSheetSyncRunnable r = new PlaceSheetSyncRunnable();
        MAIN.post(r);
        MAIN.postDelayed(r, 85L);
        MAIN.postDelayed(r, 220L);
        MAIN.postDelayed(r, 460L);
    }

    static void showOrUpdateNavAlert(final MobileSpeedCameras.MobileCamera cam,
                                     final double distM,
                                     final boolean onRoute,
                                     final boolean passed) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(new NavUpdateRunnable(cam, distM, onRoute, passed));
            return;
        }
        if (cam == null) {
            clearNavAlertOnMain();
            return;
        }
        if (cam.id.equals(dismissedAlertId)) return;
        boolean isNew = activeAlertCam == null || !activeAlertCam.id.equals(cam.id);

        activeAlertCam = cam;
        activeAlertDistM = distM;
        activeAlertOnRoute = onRoute;
        activeAlertPassed = passed;
        watcherAlertMode = false;
        MobileSpeedCameras.setActiveNavAlertCamId(passed ? "" : cam.id);
        if (isNew) {
            activeAlertShownElapsed = SystemClock.elapsedRealtime();
            if (!passed && !PowerSaving.isMinModeActive()) {
                triggerRedFlash();
            }
        }
        syncNavViews();
        if (navAlertView != null) {
            navAlertView.syncFrames();
            navAlertView.invalidate();
        }
        if (minModeBannerView != null) {
            minModeBannerView.invalidate();
        }
        if (navRailView != null) {
            navRailView.syncFrames();
            navRailView.invalidate();
        }
        if (navRoadMarkersView != null) {
            navRoadMarkersView.syncFrames();
            navRoadMarkersView.invalidate();
        }
        if (debugSimRoadView != null) {
            debugSimRoadView.syncFrames();
            debugSimRoadView.invalidate();
        }
    }

    static void clearNavAlert() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(new NavClearRunnable());
            return;
        }
        clearNavAlertOnMain();
    }

    private static void clearNavAlertOnMain() {
        activeAlertCam = null;
        activeAlertPassed = false;
        watcherAlertMode = false;
        MobileSpeedCameras.setActiveNavAlertCamId("");
        if (navAlertView != null) navAlertView.stopFrames();
        detachView(navAlertView);
        navAlertView = null;
        detachView(minModeBannerView);
        minModeBannerView = null;
        if (navRailView != null) navRailView.stopFrames();
        detachView(navRailView);
        navRailView = null;
        if (debugSimRoadView != null) {
            debugSimRoadView.syncFrames();
            debugSimRoadView.invalidate();
        }
        if (redFlashView != null) {
            redFlashView.syncFrames();
        }
    }

    private static void ensureTicker() {
        if (tickerRunning) {
            MAIN.post(new SyncRunnable());
            return;
        }
        tickerRunning = true;
        MAIN.post(UI_TICKER);
    }

    private static void syncUiNow() {
        try {
            if (!MobileSpeedCameras.isNavigating() && !MobileSpeedCameras.isDebugNavActive()) {
                Activity ma = resolveMapsActivity();
                View d0 = (ma != null && ma.getWindow() != null) ? ma.getWindow().getDecorView() : null;
                if (d0 instanceof ViewGroup && d0.getWidth() > 0 && d0.getHeight() > 0 && d0.isShown()) {
                    if (MobileSpeedCameras.consumePendingStartDebugNav()) {
                        MobileSpeedCameras.startDebugNav((ViewGroup) d0);
                    }
                }
            }
            boolean nav = MobileSpeedCameras.isNavOrDebugActive();
            if (nav) {
                watcherAlertMode = false;
                if (spotlightOpen) {
                    MAIN.removeCallbacks(SPOTLIGHT_EXPIRE);
                    spotlightOpen = false;
                }
                detachMainMapViews();
                syncNavViews();
            } else {
                boolean hasWatcherWake = MobileSpeedCameras.activeWatcherWakeCam() != null;
                if (!hasWatcherWake) {
                    if (activeAlertCam != null || navAlertView != null || navRailView != null
                            || debugSimRoadView != null || redFlashView != null || debugNavBarView != null) {
                        clearNavAlertOnMain();
                        detachNavViews();
                    }
                    dismissedAlertId = null;
                } else {
                    if (navRailView != null) {
                        navRailView.stopFrames();
                        detachView(navRailView);
                        navRailView = null;
                    }
                    if (debugSimRoadView != null) {
                        debugSimRoadView.stopFrames();
                        detachView(debugSimRoadView);
                        debugSimRoadView = null;
                    }
                    if (debugNavBarView != null) {
                        detachView(debugNavBarView);
                        debugNavBarView = null;
                    }
                }
                syncMainMapViews();
            }
        } catch (Throwable t) {
            android.util.Log.w("UA", "mobile camera overlay sync", t);
        }
    }

    private static Activity resolveMapsActivity() {
        Activity cachedAct = foregroundMaps.get();
        if (cachedAct != null && !cachedAct.isFinishing() && !cachedAct.isDestroyed()) {
            View d = cachedAct.getWindow() != null ? cachedAct.getWindow().getDecorView() : null;
            if (d != null && d.isShown() && d.getWidth() > 0 && d.getHeight() > 0) return cachedAct;
        }
        List<View> roots = Shapes.rootViews();
        for (int i = roots.size() - 1; i >= 0; i--) {
            View r = roots.get(i);
            if (!(r instanceof ViewGroup) || !r.isShown()) continue;
            Context ctx = r.getContext();
            int guard = 0;
            while (ctx instanceof ContextWrapper && !(ctx instanceof Activity) && guard++ < 10) {
                ctx = ((ContextWrapper) ctx).getBaseContext();
            }
            if (ctx instanceof Activity) {
                Activity act = (Activity) ctx;
                if (!act.isFinishing() && !act.isDestroyed() && MAPS_ACTIVITY.equals(act.getClass().getName())) {
                    foregroundMaps = new WeakReference<>(act);
                    return act;
                }
            }
        }
        return null;
    }

    private static void syncMainMapViews() {
        if (!anyTrapFeatureActive()) {
            spotlightOpen = false;
            detachMainMapViews();
            return;
        }
        Activity a = resolveMapsActivity();
        if (a == null || a.isFinishing() || a.isDestroyed()) {
            detachMainMapViews();
            return;
        }
        View d0 = a.getWindow() != null ? a.getWindow().getDecorView() : null;
        if (!(d0 instanceof ViewGroup)) {
            detachMainMapViews();
            return;
        }
        ViewGroup decor = (ViewGroup) d0;
        if (decor.getWidth() <= 0 || decor.getHeight() <= 0 || !decor.isShown()) {
            return;
        }

        boolean inRoutePreview = Steer.sessionOpen() || SavedOnMap.isRouteDrawn();
        // Refresh live pull-up bottom sheet & top Directions header candidates once per tick so FAB, pins,
        // and spotlight clip smoothly behind any Explore / Search / Saved / Place / Directions sheet at full FPS.
        refreshSheetCoverCandidates(decor);
        int sheetTopScreenY = computeLiveSheetTopScreenY(decor);
        liveSheetTopScreenY = sheetTopScreenY;
        int topChromeBotScreenY = computeLiveTopChromeBottomScreenY(decor);
        liveTopChromeBottomScreenY = topChromeBotScreenY;
        int sheetTopY = sheetTopScreenY >= 0 ? Math.max(0, sheetTopScreenY - SHEET_WIN_LOC[1]) : -1;
        int topChromeBotY = topChromeBotScreenY >= 0 ? Math.max(0, topChromeBotScreenY - SHEET_WIN_LOC[1]) : -1;

        float dMain = a.getResources().getDisplayMetrics().density;
        boolean sheetRaised = sheetTopY >= 0 && sheetTopY < decor.getHeight() - Math.round(120f * dMain);
        syncPublicTransportUiState(a, decor, inRoutePreview, sheetRaised);

        if (!MobileSpeedCameras.ON) {
            spotlightOpen = false;
            detachMainMapViews();
            return;
        }

        // Hide all overlays only when typing into an input field (Search / Origin / Destination) or during Offline Area Picker
        boolean suppressAll = (decor.findFocus() instanceof EditText)
                || decor.findViewWithTag(PickerOverlay.TAG) != null
                || decor.findViewWithTag("ua_picker_overlay") != null;
        if (suppressAll) {
            stopSheetCoverWatch();
            if (fabView != null) fabView.setVisibility(View.GONE);
            if (spotlightView != null) spotlightView.setVisibility(View.GONE);
            if (navRoadMarkersView != null) {
                navRoadMarkersView.stopFrames();
                navRoadMarkersView.setVisibility(View.GONE);
            }
            return;
        }

        if (inRoutePreview) {
            SavedOnMap.refreshIfEmptyInNav();
        }

        boolean transitSuppressed = Steer.isPublicTransportSuppressed();
        if (!inRoutePreview && sheetRaised) {
            patchPlaceSheetCoordinateViews(decor);
        }

        boolean dark = isMainMapDark(a);
        boolean covered = false;
        if (MobileSpeedCameras.MAP_BUTTON && !inRoutePreview && !transitSuppressed) {
            if (fabView != null && (fabView.getParent() != decor || fabView.builtDark != dark || fabView.builtRect != Shapes.RECT)) {
                detachView(fabView);
                fabView = null;
            }
            if (fabView == null) {
                fabView = new RadarFabView(a, dark, Shapes.RECT);
                FrameLayout.LayoutParams lp = buildFabLayoutParams(a, decor, fabView.boxPx);
                decor.addView(fabView, lp);
            } else {
                updateFabMarginsIfBoundsChanged(a, decor, fabView);
            }
            // Hide button if an expanded bottom/place sheet slides up over it
            covered = isCoveredBySheet(decor, fabView);
            fabView.setVisibility(covered ? View.GONE : View.VISIBLE);
        } else if (fabView != null) {
            if (inRoutePreview || transitSuppressed) {
                fabView.stopFrames();
                fabView.setVisibility(View.GONE);
            } else {
                fabView.stopFrames();
                detachView(fabView);
                fabView = null;
            }
        }

        // Expire temporary highlight once pulseEndElapsed has passed and network scan is finished
        long now = SystemClock.elapsedRealtime();
        if (spotlightOpen && !MobileSpeedCameras.isBusy() && now >= pulseEndElapsed) {
            MAIN.removeCallbacks(SPOTLIGHT_EXPIRE);
            spotlightOpen = false;
            MobileSpeedCameras.invalidateAndRefreshMapPins();
        }

        MobileSpeedCameras.MobileCamera wakeCam = transitSuppressed ? null : MobileSpeedCameras.activeWatcherWakeCam();

        // Always keep viewport auto-prefetch and native marker panning anchor active when map traps are on;
        // only attach the 2D projected NavRoadMarkersView overlay when the user chose Overlay badges mode.
        boolean fullSheetCovered = (sheetTopY >= 0 && sheetTopY <= Math.round(decor.getHeight() * 0.14f))
                || (sheetTopY >= 0 && topChromeBotY > 0 && sheetTopY <= topChromeBotY + Math.round(8f * dMain));
        boolean wantMainMarkers = !transitSuppressed && (MobileSpeedCameras.WATCHER
                || MobileSpeedCameras.MAP
                || (inRoutePreview && MobileSpeedCameras.NAV)
                || wakeCam != null
                || !MobileSpeedCameras.activeMapCameras().isEmpty());
        if (wantMainMarkers && !fullSheetCovered) {
            MobileSpeedCameras.maybeAutoPrefetchViewport(decor);
        }
        boolean wantOverlayMarkers = wantMainMarkers && MobileSpeedCameras.useOverlayMarkers();
        if (wantOverlayMarkers) {
            if (navRoadMarkersView != null && navRoadMarkersView.getParent() != decor) {
                navRoadMarkersView.stopFrames();
                detachView(navRoadMarkersView);
                navRoadMarkersView = null;
                lastAppliedMarkerClipH = Integer.MIN_VALUE;
                lastAppliedMarkerClipTop = Integer.MIN_VALUE;
            }
            if (navRoadMarkersView == null) {
                navRoadMarkersView = new NavRoadMarkersView(decor.getContext());
                lastAppliedMarkerClipH = Integer.MIN_VALUE;
                lastAppliedMarkerClipTop = Integer.MIN_VALUE;
                FrameLayout.LayoutParams rmp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                decor.addView(navRoadMarkersView, rmp);
            }
            navRoadMarkersView.setBottomSheetTopY(sheetTopY);
            navRoadMarkersView.setTopChromeBottomY(topChromeBotY);
            navRoadMarkersView.setVisibility(View.VISIBLE);
            try { decor.bringChildToFront(navRoadMarkersView); } catch (Throwable ignored) {}
            navRoadMarkersView.syncFrames();
        } else if (navRoadMarkersView != null) {
            navRoadMarkersView.stopFrames();
            detachView(navRoadMarkersView);
            navRoadMarkersView = null;
            lastAppliedMarkerClipH = Integer.MIN_VALUE;
            lastAppliedMarkerClipTop = Integer.MIN_VALUE;
        }

        boolean watcherGlow = wakeCam != null
                && !inRoutePreview
                && !covered
                && (now - MobileSpeedCameras.watcherWakeElapsed()) < WATCHER_GLOW_DURATION_MS;

        // Refined sonar wavefront + exact-on-icon glowing pulse overlay (Overlay mode only)
        boolean needSpotlight = MobileSpeedCameras.useOverlayMarkers()
                && !transitSuppressed && !inRoutePreview && !covered && !fullSheetCovered
                && ((spotlightOpen && now < pulseEndElapsed) || watcherGlow);
        if (needSpotlight) {
            if (spotlightView != null && spotlightView.getParent() != decor) {
                spotlightView.stopFrames();
                detachView(spotlightView);
                spotlightView = null;
                lastAppliedSpotlightClipH = Integer.MIN_VALUE;
            }
            if (spotlightView == null) {
                spotlightView = new MapSpotlightView(a);
                lastAppliedSpotlightClipH = Integer.MIN_VALUE;
                FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                decor.addView(spotlightView, slp);
            }
            decor.bringChildToFront(spotlightView);
            if (fabView != null) decor.bringChildToFront(fabView);
            spotlightView.setVisibility(View.VISIBLE);
            spotlightView.startFrames();
        } else if (spotlightView != null) {
            spotlightView.stopFrames();
            detachView(spotlightView);
            spotlightView = null;
            lastAppliedSpotlightClipH = Integer.MIN_VALUE;
        } else if (fabView != null && !inRoutePreview) {
            decor.bringChildToFront(fabView);
        }

        if (navRoadMarkersView != null || spotlightView != null) {
            ensureSheetCoverWatch(decor, false);
        } else {
            stopSheetCoverWatch();
        }

        // Background Watcher Wakeup HUD banner + crimson flash when a trap triggered screen-on wakeup
        if (wakeCam != null && !wakeCam.id.equals(dismissedAlertId)) {
            boolean isNewWake = activeAlertCam == null || !wakeCam.id.equals(activeAlertCam.id) || !watcherAlertMode;
            activeAlertCam = wakeCam;
            activeAlertDistM = MobileSpeedCameras.activeWatcherWakeDistM();
            activeAlertOnRoute = false;
            activeAlertPassed = false;
            watcherAlertMode = true;
            if (isNewWake) {
                activeAlertShownElapsed = now;
                if (redFlashStartElapsed < MobileSpeedCameras.watcherWakeElapsed()) {
                    redFlashStartElapsed = now;
                }
            }
            float dd = a.getResources().getDisplayMetrics().density;
            int[] in = safeInsets(decor);
            int dw = decor.getWidth(), dh = decor.getHeight();
            int sideMargin = Math.round(10f * dd);
            boolean land = dw > dh;
            int cardW = Math.min(Math.round((land ? 432f : 404f) * dd),
                    Math.max(Math.round(250f * dd), dw - in[0] - in[2] - 2 * sideMargin));
            int cardH = Math.round((land ? 74f : 82f) * dd);
            int topMargin = in[1] + Math.round((land ? 12f : 68f) * dd);
            if (navAlertView != null && navAlertView.getParent() != decor) {
                navAlertView.stopFrames();
                detachView(navAlertView);
                navAlertView = null;
            }
            if (navAlertView == null) {
                navAlertView = new NavAlertView(a);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(cardW, cardH);
                lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                lp.topMargin = topMargin;
                decor.addView(navAlertView, lp);
                if (!MobileSpeedCameras.BATTERY_SAVER) {
                    navAlertView.setAlpha(0f);
                    navAlertView.setTranslationY(-14f * dd);
                    navAlertView.animate().alpha(1f).translationY(0f)
                            .setDuration(220L).setInterpolator(DECEL_INTERP).start();
                }
            } else {
                ViewGroup.LayoutParams rawLp = navAlertView.getLayoutParams();
                if (rawLp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) rawLp;
                    if (lp.width != cardW || lp.height != cardH || lp.topMargin != topMargin) {
                        lp.width = cardW;
                        lp.height = cardH;
                        lp.topMargin = topMargin;
                        navAlertView.setLayoutParams(lp);
                    }
                }
            }
            decor.bringChildToFront(navAlertView);
            navAlertView.syncFrames();
        } else if (watcherAlertMode) {
            clearNavAlertOnMain();
        }

        boolean needFlash = wakeCam != null
                && redFlashStartElapsed > 0L
                && (now - redFlashStartElapsed) < RED_FLASH_DURATION_MS;
        if (needFlash) {
            if (redFlashView != null && redFlashView.getParent() != decor) {
                redFlashView.stopFrames();
                detachView(redFlashView);
                redFlashView = null;
            }
            if (redFlashView == null) {
                redFlashView = new RedAlertFlashView(a);
                FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                decor.addView(redFlashView, flp);
            }
            decor.bringChildToFront(redFlashView);
            redFlashView.syncFrames();
        } else if (redFlashView != null) {
            redFlashView.stopFrames();
            detachView(redFlashView);
            redFlashView = null;
        }

        if (fabView != null && fabView.getVisibility() == View.VISIBLE) {
            fabView.syncAnimation();
        }
        syncDebugHudView(decor, covered);
    }

    private static final int[] TRANSIT_SCAN = new int[16];
    private static final int[] TRANSIT_VIEW_LOC = new int[2];
    private static final int[] TRANSIT_DECOR_LOC = new int[2];
    private static final Rect TRANSIT_NODE_RECT = new Rect();
    private static boolean nodeChildIdLookedUp;
    private static Method nodeGetChildIdMethod;
    private static Method nodeGetVirtualDescendantIdMethod;

    /**
     * Detects Directions travel-mode tab switches (Driving / Two-wheeler / Walk / Bike <-> Public Transport),
     * unambiguous Public Transport controls/itinerary screens, and Map Details' Public transport layer toggle.
     */
    private static void syncPublicTransportUiState(Activity a, ViewGroup decor, boolean inRoutePreview, boolean sheetRaised) {
        if (decor == null || decor.getWidth() <= 0 || decor.getHeight() <= 0) return;
        for (int i = 0; i < TRANSIT_SCAN.length; i++) TRANSIT_SCAN[i] = 0;
        TRANSIT_SCAN[6] = -1; // Map Details Public transport layer state: 1=on, 0=off, -1=not found
        try {
            decor.getLocationOnScreen(TRANSIT_DECOR_LOC);
            int decorLeft = TRANSIT_DECOR_LOC[0];
            int decorTop = TRANSIT_DECOR_LOC[1];
            int decorRight = decorLeft + decor.getWidth();
            int decorBottom = decorTop + decor.getHeight();
            int maxTopTabY = decorTop + Math.round(decor.getHeight() * 0.46f);
            int maxTabW = Math.round(decor.getWidth() * 0.55f);
            int maxTabH = Math.max(420, Math.round(decor.getHeight() * 0.28f));
            scanTransitViews(decor, decorLeft, decorTop, decorRight, decorBottom, maxTopTabY, maxTabW, maxTabH, sheetRaised, 0);
        } catch (Throwable ignored) {}

        boolean hasMapDetailsSheet = sheetRaised && TRANSIT_SCAN[6] >= 0
                && ((TRANSIT_SCAN[4] > 0 && TRANSIT_SCAN[5] >= 1) || TRANSIT_SCAN[5] >= 2);
        boolean hasModeBar = (TRANSIT_SCAN[1] > 0 && (TRANSIT_SCAN[0] > 0 || TRANSIT_SCAN[8] > 0))
                || (inRoutePreview && TRANSIT_SCAN[1] > 0);
        boolean allowItineraryWithoutModeBar = inRoutePreview || Steer.isRecentDirectionsTransit();
        boolean hasStrongTransitUi = !hasMapDetailsSheet
                && (TRANSIT_SCAN[13] > 0
                    || (allowItineraryWithoutModeBar && TRANSIT_SCAN[14] >= 2 && TRANSIT_SCAN[15] == 0));
        boolean inDirections = inRoutePreview || hasModeBar || hasStrongTransitUi;

        int uiModeHint = -1;
        if (hasModeBar) {
            if (TRANSIT_SCAN[3] > 0 && TRANSIT_SCAN[2] == 0 && TRANSIT_SCAN[9] == 0) {
                uiModeHint = 1;
            } else if ((TRANSIT_SCAN[2] > 0 || TRANSIT_SCAN[9] > 0) && TRANSIT_SCAN[3] == 0) {
                uiModeHint = 0;
            } else if (TRANSIT_SCAN[11] > 0 && TRANSIT_SCAN[10] == 0 && TRANSIT_SCAN[12] == 0) {
                uiModeHint = 1;
            } else if ((TRANSIT_SCAN[13] > 0 || TRANSIT_SCAN[14] >= 1) && TRANSIT_SCAN[15] == 0) {
                uiModeHint = 1;
            } else if (TRANSIT_SCAN[15] >= 1 && TRANSIT_SCAN[13] == 0 && TRANSIT_SCAN[14] == 0) {
                uiModeHint = 0;
            }
        } else if (hasStrongTransitUi) {
            uiModeHint = 1;
        } else if (inRoutePreview) {
            if (TRANSIT_SCAN[14] >= 1 && TRANSIT_SCAN[15] == 0) {
                uiModeHint = 1;
            } else if (TRANSIT_SCAN[15] >= 1 && TRANSIT_SCAN[13] == 0 && TRANSIT_SCAN[14] == 0) {
                uiModeHint = 0;
            }
        }

        int mapDetailsTransit = hasMapDetailsSheet ? TRANSIT_SCAN[6] : -1;
        Steer.syncTransitUiState(a, inDirections, uiModeHint, mapDetailsTransit);
    }

    private static void syncNavTransitUiState() {
        ViewGroup decor = Shapes.pickDecor(Shapes.rootViews());
        if (decor == null) {
            Activity a = resolveMapsActivity();
            if (a != null && a.getWindow() != null && a.getWindow().getDecorView() instanceof ViewGroup) {
                View d = a.getWindow().getDecorView();
                if (d.isShown() && d.getWidth() > 0 && d.getHeight() > 0) {
                    decor = (ViewGroup) d;
                }
            }
        }
        if (decor == null || decor.getWidth() <= 0 || decor.getHeight() <= 0 || !decor.isShown()) {
            return;
        }
        boolean hasSpeedBadge = Shapes.findSpeedBadge(decor) != null;
        for (int i = 0; i < TRANSIT_SCAN.length; i++) TRANSIT_SCAN[i] = 0;
        TRANSIT_SCAN[6] = -1;
        try {
            decor.getLocationOnScreen(TRANSIT_DECOR_LOC);
            int decorLeft = TRANSIT_DECOR_LOC[0];
            int decorTop = TRANSIT_DECOR_LOC[1];
            int decorRight = decorLeft + decor.getWidth();
            int decorBottom = decorTop + decor.getHeight();
            int maxTopTabY = decorTop + Math.round(decor.getHeight() * 0.46f);
            int maxTabW = Math.round(decor.getWidth() * 0.55f);
            int maxTabH = Math.max(420, Math.round(decor.getHeight() * 0.28f));
            scanTransitViews(decor, decorLeft, decorTop, decorRight, decorBottom, maxTopTabY, maxTabW, maxTabH, false, 0);
        } catch (Throwable ignored) {}

        if (hasSpeedBadge || (TRANSIT_SCAN[15] >= 1 && TRANSIT_SCAN[13] == 0 && TRANSIT_SCAN[14] == 0)) {
            Steer.setNavTransitMode(false);
        } else if ((TRANSIT_SCAN[13] > 0 || TRANSIT_SCAN[14] >= 2) && TRANSIT_SCAN[15] == 0) {
            Steer.setNavTransitMode(true);
        }
    }

    private static void recordTransitTexts(View v, String descLow, String textLow,
                                           int vx, int vy, int vw, int vh,
                                           int decorLeft, int decorRight,
                                           int maxTopTabY, int maxTabW, int maxTabH,
                                           boolean sheetRaised, boolean strictSelectedFromNode,
                                           boolean allowHighlightCheck, boolean allowItineraryCue) {
        boolean onScreenX = (vw <= 0) || (vx + vw > decorLeft + 4 && vx < decorRight - 4);
        if (onScreenX && vy <= maxTopTabY && vh > 0 && vh < maxTabH) {
            boolean isTransitTab = isPublicTransportTabLabel(descLow) || isPublicTransportTabLabel(textLow);
            boolean isDrivingTab = !isTransitTab && (isDrivingTabLabel(descLow) || isDrivingTabLabel(textLow));
            boolean isOtherTab = !isTransitTab && !isDrivingTab
                    && (isOtherModeTabLabel(descLow) || isOtherModeTabLabel(textLow));
            if (isTransitTab) {
                TRANSIT_SCAN[1]++;
                if (strictSelectedFromNode || (v != null && isTabStrictlySelected(v, descLow, textLow))) {
                    TRANSIT_SCAN[3]++;
                } else if (allowHighlightCheck && v != null && isTabVisuallyHighlighted(v, maxTabW, maxTabH)) {
                    TRANSIT_SCAN[11]++;
                }
            } else if (isDrivingTab) {
                TRANSIT_SCAN[0]++;
                if (strictSelectedFromNode || (v != null && isTabStrictlySelected(v, descLow, textLow))) {
                    TRANSIT_SCAN[2]++;
                } else if (allowHighlightCheck && v != null && isTabVisuallyHighlighted(v, maxTabW, maxTabH)) {
                    TRANSIT_SCAN[10]++;
                }
            } else if (isOtherTab) {
                TRANSIT_SCAN[8]++;
                if (strictSelectedFromNode || (v != null && isTabStrictlySelected(v, descLow, textLow))) {
                    TRANSIT_SCAN[9]++;
                } else if (allowHighlightCheck && v != null && isTabVisuallyHighlighted(v, maxTabW, maxTabH)) {
                    TRANSIT_SCAN[12]++;
                }
            }
        }
        if (onScreenX) {
            if (isStrongTransitControlLabel(textLow) || isStrongTransitControlLabel(descLow)) {
                TRANSIT_SCAN[13]++;
            } else if (allowItineraryCue && (isTransitItineraryCue(textLow) || isTransitItineraryCue(descLow))) {
                TRANSIT_SCAN[14]++;
            } else if (isCarExclusiveRouteCue(textLow) || isCarExclusiveRouteCue(descLow)) {
                TRANSIT_SCAN[15]++;
            }
        }
        if (sheetRaised && onScreenX) {
            if (isMapDetailsHeader(descLow) || isMapDetailsHeader(textLow)) {
                TRANSIT_SCAN[4] = 1;
            } else if (isSiblingMapLayerLabel(descLow) || isSiblingMapLayerLabel(textLow)) {
                TRANSIT_SCAN[5]++;
                if (strictSelectedFromNode || (v != null && isLayerTileSelected(v, descLow, textLow))) {
                    TRANSIT_SCAN[7]++;
                }
            } else if (isPublicTransportLayerLabel(descLow) || isPublicTransportLayerLabel(textLow)) {
                boolean on = strictSelectedFromNode || (v != null && isLayerTileSelected(v, descLow, textLow));
                if (on) {
                    TRANSIT_SCAN[6] = 1;
                } else if (TRANSIT_SCAN[6] < 0) {
                    TRANSIT_SCAN[6] = 0;
                }
            }
        }
    }

    private static void scanTransitViews(View v, int decorLeft, int decorTop, int decorRight, int decorBottom,
                                         int maxTopTabY, int maxTabW, int maxTabH,
                                         boolean sheetRaised, int depth) {
        if (v == null || depth > 48 || v.getVisibility() != View.VISIBLE) return;
        if (v == fabView || v == navRoadMarkersView || v == spotlightView
                || v == navAlertView || v == navRailView || v == redFlashView || v == debugHudView) {
            return;
        }
        if (v instanceof EditText) {
            return;
        }
        CharSequence cd = v.getContentDescription();
        CharSequence tx = (v instanceof TextView) ? ((TextView) v).getText() : null;
        String descLow = (cd != null && cd.length() > 0 && cd.length() <= 180)
                ? cd.toString().trim().toLowerCase(Locale.ROOT) : null;
        String textLow = (tx != null && tx.length() > 0 && tx.length() <= 96)
                ? tx.toString().trim().toLowerCase(Locale.ROOT) : null;

        if (descLow != null || textLow != null) {
            v.getLocationOnScreen(TRANSIT_VIEW_LOC);
            recordTransitTexts(v, descLow, textLow,
                    TRANSIT_VIEW_LOC[0], TRANSIT_VIEW_LOC[1], v.getWidth(), v.getHeight(),
                    decorLeft, decorRight, maxTopTabY, maxTabW, maxTabH,
                    sheetRaised, false, true, true);
        }

        if (!(v instanceof SurfaceView) && !(v instanceof TextureView) && !(v instanceof android.webkit.WebView)) {
            String clsLow = v.getClass().getName().toLowerCase(Locale.ROOT);
            boolean isCompose = clsLow.contains("compose");
            boolean maybeMapSurface = clsLow.contains("mapview") || clsLow.contains("exploremap") || clsLow.contains("renderer");
            if (!maybeMapSurface && (isCompose || !(v instanceof ViewGroup) || ((ViewGroup) v).getChildCount() == 0)) {
                try {
                    AccessibilityNodeProvider provider = v.getAccessibilityNodeProvider();
                    if (provider != null) {
                        int[] budget = new int[]{140};
                        HashSet<Integer> visited = new HashSet<>();
                        scanAccessibilityProvider(provider, AccessibilityNodeProvider.HOST_VIEW_ID,
                                decorLeft, decorTop, decorRight, decorBottom,
                                maxTopTabY, maxTabW, maxTabH, sheetRaised,
                                isCompose, 0, budget, visited);
                    }
                } catch (Throwable ignored) {}
            }
        }

        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = g.getChildCount();
            for (int i = 0; i < n; i++) {
                scanTransitViews(g.getChildAt(i), decorLeft, decorTop, decorRight, decorBottom,
                        maxTopTabY, maxTabW, maxTabH, sheetRaised, depth + 1);
            }
        }
    }

    private static void scanAccessibilityProvider(AccessibilityNodeProvider provider, int virtualId,
                                                  int decorLeft, int decorTop, int decorRight, int decorBottom,
                                                  int maxTopTabY, int maxTabW, int maxTabH,
                                                  boolean sheetRaised, boolean allowItineraryCue,
                                                  int depth, int[] budget, HashSet<Integer> visited) {
        if (provider == null || depth > 16 || budget[0] <= 0) return;
        budget[0]--;
        AccessibilityNodeInfo ni = null;
        int childCount = 0;
        long[] childIds = null;
        try {
            ni = provider.createAccessibilityNodeInfo(virtualId);
            if (ni == null) return;
            boolean vis = ni.isVisibleToUser();
            if (vis) {
                ni.getBoundsInScreen(TRANSIT_NODE_RECT);
                if (TRANSIT_NODE_RECT.right > decorLeft + 4 && TRANSIT_NODE_RECT.left < decorRight - 4
                        && TRANSIT_NODE_RECT.bottom > decorTop && TRANSIT_NODE_RECT.top < decorBottom) {
                    CharSequence ncd = ni.getContentDescription();
                    CharSequence ntx = ni.getText();
                    String descLow = (ncd != null && ncd.length() > 0 && ncd.length() <= 180)
                            ? ncd.toString().trim().toLowerCase(Locale.ROOT) : null;
                    String textLow = (ntx != null && ntx.length() > 0 && ntx.length() <= 96)
                            ? ntx.toString().trim().toLowerCase(Locale.ROOT) : null;
                    String stateLow = null;
                    if (Build.VERSION.SDK_INT >= 30) {
                        CharSequence nsd = ni.getStateDescription();
                        if (nsd != null && nsd.length() > 0 && nsd.length() <= 64) {
                            stateLow = nsd.toString().trim().toLowerCase(Locale.ROOT);
                        }
                    }
                    if (descLow != null || textLow != null) {
                        boolean selected = ni.isSelected() || ni.isChecked()
                                || hasExplicitSelectedWord(stateLow)
                                || hasExplicitSelectedWord(descLow)
                                || hasExplicitSelectedWord(textLow);
                        recordTransitTexts(null, descLow, textLow,
                                TRANSIT_NODE_RECT.left, TRANSIT_NODE_RECT.top,
                                TRANSIT_NODE_RECT.width(), TRANSIT_NODE_RECT.height(),
                                decorLeft, decorRight, maxTopTabY, maxTabW, maxTabH,
                                sheetRaised, selected, false, allowItineraryCue);
                    }
                }
            }
            int n = Math.min(ni.getChildCount(), 40);
            if (n > 0 && budget[0] > 0) {
                childIds = new long[n];
                for (int i = 0; i < n; i++) {
                    childIds[childCount++] = getAccessibilityChildId(ni, i);
                }
            }
        } catch (Throwable ignored) {
            return;
        } finally {
            if (ni != null) {
                try { ni.recycle(); } catch (Throwable ignored) {}
            }
        }
        if (childIds != null) {
            for (int i = 0; i < childCount && budget[0] > 0; i++) {
                int cvid = getVirtualDescendantId(childIds[i]);
                if (cvid == -1 || cvid == Integer.MAX_VALUE || !visited.add(cvid)) continue;
                scanAccessibilityProvider(provider, cvid, decorLeft, decorTop, decorRight, decorBottom,
                        maxTopTabY, maxTabW, maxTabH, sheetRaised, allowItineraryCue, depth + 1, budget, visited);
            }
        }
    }

    private static long getAccessibilityChildId(AccessibilityNodeInfo ni, int index) {
        if (!nodeChildIdLookedUp) {
            nodeChildIdLookedUp = true;
            try {
                nodeGetChildIdMethod = AccessibilityNodeInfo.class.getMethod("getChildId", int.class);
                nodeGetChildIdMethod.setAccessible(true);
            } catch (Throwable ignored) {
                nodeGetChildIdMethod = null;
            }
            try {
                nodeGetVirtualDescendantIdMethod = AccessibilityNodeInfo.class.getMethod("getVirtualDescendantId", long.class);
                nodeGetVirtualDescendantIdMethod.setAccessible(true);
            } catch (Throwable ignored) {
                nodeGetVirtualDescendantIdMethod = null;
            }
        }
        if (nodeGetChildIdMethod == null) return -1L;
        try {
            Object res = nodeGetChildIdMethod.invoke(ni, Integer.valueOf(index));
            return (res instanceof Long) ? ((Long) res).longValue() : -1L;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    private static int getVirtualDescendantId(long childId) {
        if (childId == -1L) return -1;
        if (nodeGetVirtualDescendantIdMethod != null) {
            try {
                Object res = nodeGetVirtualDescendantIdMethod.invoke(null, Long.valueOf(childId));
                if (res instanceof Integer) return ((Integer) res).intValue();
            } catch (Throwable ignored) {}
        }
        return (int) (childId >>> 32);
    }

    private static boolean hasVisiblePillFill(Drawable d, int depth) {
        if (d == null || depth > 2) return false;
        Drawable cur = d.getCurrent();
        if (cur != null && cur != d) d = cur;
        if (d instanceof RippleDrawable) {
            return false;
        }
        if (d instanceof ColorDrawable) {
            return (((ColorDrawable) d).getColor() >>> 24) >= 24;
        }
        if (d instanceof GradientDrawable) {
            ColorStateList csl = ((GradientDrawable) d).getColor();
            return csl != null && (csl.getDefaultColor() >>> 24) >= 24;
        }
        if (d instanceof LayerDrawable) {
            LayerDrawable ld = (LayerDrawable) d;
            int cnt = Math.min(4, ld.getNumberOfLayers());
            for (int i = 0; i < cnt; i++) {
                if (ld.getId(i) == android.R.id.mask) continue;
                if (hasVisiblePillFill(ld.getDrawable(i), depth + 1)) return true;
            }
        }
        if (Build.VERSION.SDK_INT >= 23 && d instanceof DrawableWrapper) {
            return hasVisiblePillFill(((DrawableWrapper) d).getDrawable(), depth + 1);
        }
        return false;
    }

    private static boolean isSingleViewVisuallyHighlighted(View v, int maxTabW, int maxTabH) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        int w = v.getWidth(), h = v.getHeight();
        if (w > 0 && h > 0 && w <= maxTabW && h <= maxTabH) {
            ColorStateList tint = v.getBackgroundTintList();
            if (tint != null) {
                int c = tint.getColorForState(v.getDrawableState(), tint.getDefaultColor());
                if ((c >>> 24) >= 24) return true;
            }
            if (hasVisiblePillFill(v.getBackground(), 0)) return true;
        }
        return false;
    }

    private static boolean hasVisuallyHighlightedSmallChild(ViewGroup vg, int maxTabW, int maxTabH, int depth) {
        if (vg == null || depth > 2) return false;
        int n = vg.getChildCount();
        if (n <= 0 || n > 4) return false;
        for (int i = 0; i < n; i++) {
            View ch = vg.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE) continue;
            if (isSingleViewVisuallyHighlighted(ch, maxTabW, maxTabH)) return true;
            if (ch instanceof ViewGroup && hasVisuallyHighlightedSmallChild((ViewGroup) ch, maxTabW, maxTabH, depth + 1)) return true;
        }
        return false;
    }

    private static boolean isTabVisuallyHighlighted(View v, int maxTabW, int maxTabH) {
        if (isSingleViewVisuallyHighlighted(v, maxTabW, maxTabH)) return true;
        if (v instanceof ViewGroup && hasVisuallyHighlightedSmallChild((ViewGroup) v, maxTabW, maxTabH, 1)) return true;
        ViewParent p = v.getParent();
        for (int up = 0; up < 2 && (p instanceof ViewGroup); up++) {
            ViewGroup pv = (ViewGroup) p;
            if (pv.getChildCount() > 4) break;
            if (isSingleViewVisuallyHighlighted(pv, maxTabW, maxTabH)) return true;
            p = pv.getParent();
        }
        return false;
    }

    private static boolean isStrongTransitControlLabel(String s) {
        if (s == null || s.isEmpty() || s.length() > 72) return false;
        return s.equals("leave now") || s.startsWith("leave now,") || s.startsWith("leave now ")
                || s.equals("jetzt starten") || s.startsWith("jetzt starten,") || s.startsWith("jetzt starten ")
                || s.equals("jetzt los") || s.startsWith("jetzt los,") || s.startsWith("jetzt los ")
                || s.equals("abfahrt") || s.startsWith("abfahrt um") || s.startsWith("abfahrt:") || s.startsWith("abfahrt ")
                || s.equals("ankunft") || s.startsWith("ankunft um") || s.startsWith("ankunft bis") || s.startsWith("ankunft:")
                || s.startsWith("depart at") || s.startsWith("depart ")
                || s.startsWith("arrive by")
                || s.equals("partir maintenant") || s.startsWith("partir à") || s.startsWith("arriver avant")
                || s.equals("salir ahora") || s.startsWith("salida a") || s.startsWith("llegar antes")
                || s.equals("parti ora") || s.startsWith("partenza alle") || s.startsWith("arrivo entro")
                || s.equals("nu vertrekken") || s.startsWith("vertrek om") || s.startsWith("aankomst om")
                || s.contains("fewer transfers") || s.contains("weniger umstiege")
                || s.contains("less walking") || s.contains("least walking")
                || s.contains("wenig fußweg") || s.contains("wenig fussweg") || s.contains("möglichst wenig fußweg")
                || s.contains("wheelchair accessible") || s.contains("rollstuhlgerecht") || s.equals("barrierefrei")
                || s.contains("transit options") || s.contains("öpnv-optionen")
                || s.contains("schedule explorer") || s.contains("zeitplan")
                || s.contains("next departures") || s.contains("nächste abfahrten")
                || s.contains("letzte verbindung")
                || s.contains("moins de correspondances") || s.contains("moins de marche")
                || s.contains("weniger overstappen") || s.contains("minder lopen")
                || s.equals("buy ticket") || s.equals("buy tickets")
                || s.equals("ticket kaufen") || s.equals("tickets kaufen");
    }

    private static boolean isTransitItineraryCue(String s) {
        if (s == null || s.isEmpty() || s.length() > 80) return false;
        return s.contains("min walk")
                || s.contains("min. zu fuß")
                || s.contains("min. zu fuss")
                || s.contains("min zu fuß")
                || s.contains("min zu fuss")
                || s.contains("min. fußweg")
                || s.contains("min fußweg")
                || s.startsWith("platform ")
                || s.startsWith("gleis ")
                || s.startsWith("bahnsteig ")
                || s.startsWith("steig ")
                || s.contains("haltestelle")
                || s.contains("nächste haltestelle")
                || s.equals("next stop") || s.startsWith("next stop:") || s.startsWith("next stop ")
                || s.startsWith("get off ") || s.contains("aussteigen")
                || s.contains("einsteigen") || s.contains("umsteigen")
                || s.contains("umstieg") || s.contains("transfers") || s.contains("transfer at")
                || s.contains("zwischenhalte")
                || s.startsWith("richtung ") || s.startsWith("toward ")
                || s.contains("s-bahn") || s.contains("u-bahn")
                || s.contains("straßenbahn") || s.contains("strassenbahn")
                || s.contains("stadtbahn") || s.contains("regionalbahn")
                || s.contains("subway") || s.contains("light rail")
                || s.contains("service run by")
                || s.contains("betrieben von")
                || s.equals("scheduled")
                || s.equals("planmäßig")
                || s.equals("pünktlich")
                || s.contains("verspätung")
                || s.contains("every ") && s.contains(" min")
                || s.contains("alle ") && s.contains(" min");
    }

    private static boolean isCarExclusiveRouteCue(String s) {
        if (s == null || s.isEmpty() || s.length() > 80) return false;
        return s.contains("fastest route")
                || s.contains("schnellste route")
                || s.contains("fuel-efficient")
                || s.contains("spritsparend")
                || s.contains("best route, usual traffic")
                || s.contains("übliche verkehrslage")
                || s.contains("avoid tolls")
                || s.contains("mautstraßen")
                || s.contains("avoid highways")
                || s.contains("autobahnen vermeiden")
                || s.contains("avoid motorways")
                || s.contains("avoid ferries");
    }

    private static boolean isSingleViewSelected(View v, boolean allowActivated) {
        if (v == null) return false;
        if (v.isSelected()) return true;
        if (allowActivated && v.isActivated()) return true;
        if (v instanceof Checkable && ((Checkable) v).isChecked()) return true;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                CharSequence sd = v.getStateDescription();
                if (sd != null && sd.length() > 0
                        && hasExplicitSelectedWord(sd.toString().trim().toLowerCase(Locale.ROOT))) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        AccessibilityNodeInfo ni = null;
        try {
            ni = v.createAccessibilityNodeInfo();
            if (ni != null) {
                if (ni.isSelected() || ni.isChecked()) return true;
                if (Build.VERSION.SDK_INT >= 30) {
                    CharSequence nsd = ni.getStateDescription();
                    if (nsd != null && nsd.length() > 0
                            && hasExplicitSelectedWord(nsd.toString().trim().toLowerCase(Locale.ROOT))) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (ni != null) {
                try { ni.recycle(); } catch (Throwable ignored) {}
            }
        }
        return false;
    }

    private static boolean hasSelectedSmallChild(ViewGroup vg, int depth) {
        if (vg == null || depth > 2) return false;
        int n = vg.getChildCount();
        if (n <= 0 || n > 4) return false;
        for (int i = 0; i < n; i++) {
            View ch = vg.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE) continue;
            if (isSingleViewSelected(ch, true)) return true;
            if (ch instanceof ViewGroup && hasSelectedSmallChild((ViewGroup) ch, depth + 1)) return true;
        }
        return false;
    }

    /**
     * Strict selection check for Directions travel-mode tabs: checks View, AccessibilityNodeInfo,
     * API 30+ stateDescription, small single-tab ancestors (<= 4 children, up to 2 levels so whole
     * tab-strip bars with 5+ items are never inspected), small direct children, and text tokens.
     */
    private static boolean isTabStrictlySelected(View v, String descLow, String textLow) {
        if (isSingleViewSelected(v, true)) return true;
        if (v instanceof ViewGroup && hasSelectedSmallChild((ViewGroup) v, 1)) return true;
        ViewParent p = v.getParent();
        for (int up = 0; up < 2 && (p instanceof ViewGroup); up++) {
            ViewGroup pv = (ViewGroup) p;
            // Only inspect compact single-tab wrappers (never the multi-tab strip container)
            if (pv.getChildCount() > 4) break;
            if (isSingleViewSelected(pv, true)) return true;
            p = pv.getParent();
        }
        return hasExplicitSelectedWord(descLow) || hasExplicitSelectedWord(textLow);
    }

    /**
     * Strict selection check for Map Details layer tiles (Public transport / ÖPNV).
     */
    private static boolean isLayerTileSelected(View v, String descLow, String textLow) {
        if (isSingleViewSelected(v, true)) return true;
        if (v instanceof ViewGroup && hasSelectedSmallChild((ViewGroup) v, 1)) return true;
        ViewParent p = v.getParent();
        for (int up = 0; up < 2 && (p instanceof ViewGroup); up++) {
            ViewGroup pv = (ViewGroup) p;
            int cn = pv.getChildCount();
            if (cn > 5) break;
            if (isSingleViewSelected(pv, true)) return true;
            for (int i = 0; i < cn; i++) {
                View sib = pv.getChildAt(i);
                if (sib == null || sib == v || sib.getVisibility() != View.VISIBLE) continue;
                if (isSingleViewSelected(sib, true)) return true;
                if (sib instanceof ViewGroup && hasSelectedSmallChild((ViewGroup) sib, 1)) return true;
            }
            p = pv.getParent();
        }
        return hasExplicitSelectedWord(descLow) || hasExplicitSelectedWord(textLow);
    }

    private static boolean hasExplicitSelectedWord(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("selected")
                || s.contains("ausgewählt")
                || s.contains("aktiviert")
                || s.contains("eingeschaltet")
                || s.contains("enabled")
                || s.contains("sélectionné")
                || s.contains("seleccionado")
                || s.contains("selezionato")
                || s.contains("geselecteerd")
                || s.contains("wybrano")
                || s.contains("checked")
                || s.equals("on") || s.endsWith(": on") || s.endsWith(", on") || s.endsWith(" on")
                || s.equals("ein") || s.endsWith(": ein") || s.endsWith(", ein") || s.endsWith(" ein")
                || s.equals("aktiv") || s.endsWith(": aktiv") || s.endsWith(", aktiv");
    }

    private static boolean isPublicTransportLabel(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("transit")
                || s.contains("public transport")
                || s.contains("public transit")
                || s.contains("mass transit")
                || s.contains("öpnv")
                || s.contains("öffentliche")
                || s.contains("öffentl.")
                || s.contains("öff.")
                || s.contains("verkehrsmittel")
                || s.contains("nahverkehr")
                || s.contains("bus & bahn")
                || s.contains("bus und bahn")
                || s.contains("bus, bahn")
                || s.contains("bus and rail")
                || s.contains("transports en commun")
                || s.contains("transporte público")
                || s.contains("trasporto pubblico")
                || s.contains("openbaar vervoer")
                || s.contains("transport publiczny")
                || s.contains("hromadná")
                || s.contains("kollektiv")
                || s.contains("tömegközlekedés")
                || s.contains("toplu taşıma")
                || s.contains("обществен")
                || s.contains("公共交通")
                || s.contains("電車")
                || s.contains("乗換")
                || s.contains("대중교통");
    }

    private static boolean isPublicTransportTabLabel(String s) {
        if (!isPublicTransportLabel(s)) return false;
        // Avoid matching street addresses or place names typed into route header fields
        if (s.contains("street") || s.contains("avenue") || s.contains("road") || s.contains("straße")
                || s.contains("strasse") || s.contains("str.") || s.contains("hotel") || s.contains("plaza")) {
            return false;
        }
        return true;
    }

    private static boolean isPublicTransportLayerLabel(String s) {
        return isPublicTransportLabel(s);
    }

    private static boolean isDrivingTabLabel(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("driving")
                || s.equals("drive")
                || s.startsWith("drive ")
                || s.startsWith("drive,")
                || s.startsWith("drive:")
                || s.contains("drive mode")
                || s.contains("two-wheeler")
                || s.contains("motorcycle")
                || s.contains("motorrad")
                || s.contains("autofahrt")
                || s.contains("mit dem auto")
                || s.equals("fahren")
                || s.startsWith("fahren ")
                || s.startsWith("fahren,")
                || s.startsWith("fahren:")
                || s.equals("auto")
                || s.startsWith("auto ")
                || s.startsWith("auto,")
                || s.startsWith("auto:")
                || s.contains("pkw")
                || s.equals("car")
                || s.startsWith("car ")
                || s.startsWith("car,")
                || s.contains("by car")
                || s.contains("voiture")
                || s.contains("coche")
                || s.contains("macchina")
                || s.contains("rijden")
                || s.contains("samochód");
    }

    private static boolean isOtherModeTabLabel(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("walking")
                || s.equals("walk")
                || s.startsWith("walk ")
                || s.startsWith("walk,")
                || s.startsWith("walk:")
                || s.contains("by foot")
                || s.contains("on foot")
                || s.contains("zu fuß")
                || s.contains("zu fuss")
                || s.contains("fußweg")
                || s.contains("bicycling")
                || s.contains("cycling")
                || s.contains("bicycle")
                || s.equals("bike")
                || s.startsWith("bike ")
                || s.startsWith("bike,")
                || s.contains("radfahren")
                || s.contains("fahrrad")
                || s.contains("mit dem rad")
                || s.contains("rideshare")
                || s.contains("ride service")
                || s.contains("fahrdienst")
                || s.contains("à pied")
                || s.contains("vélo")
                || s.contains("camminare")
                || s.contains("fietsen")
                || s.contains("lopen");
    }

    private static boolean isMapDetailsHeader(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.contains("map details")
                || s.contains("kartendetails")
                || s.contains("map type")
                || s.contains("kartentyp")
                || s.contains("détails de la carte")
                || s.contains("detalles del mapa")
                || s.contains("dettagli mappa")
                || s.contains("kaartgegevens")
                || s.contains("szczegóły mapy");
    }

    private static boolean isSiblingMapLayerLabel(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.equals("traffic") || s.startsWith("traffic,") || s.startsWith("traffic ")
                || s.equals("verkehr") || s.startsWith("verkehr,") || s.startsWith("verkehr ")
                || s.contains("verkehrslage")
                || s.contains("bicycling") || s.contains("radfahren") || s.contains("fahrrad")
                || s.contains("satellite") || s.contains("satellit")
                || s.contains("terrain") || s.contains("gelände")
                || s.contains("street view")
                || s.equals("3d") || s.equals("default") || s.equals("standard")
                || s.contains("air quality") || s.contains("luftqualität");
    }

    private static void syncNavViews() {
        if (MobileSpeedCameras.isNavigating() && !MobileSpeedCameras.isDebugNavActive() && anyTrapFeatureActive()) {
            syncNavTransitUiState();
        }
        if (!MobileSpeedCameras.ON || !MobileSpeedCameras.NAV || !MobileSpeedCameras.isNavOrDebugActive()
                || Steer.isPublicTransportSuppressed()) {
            detachNavViews();
            return;
        }

        // Google Maps 1 Hz black-and-white Power Saving navigation screen (MinModeActivity):
        // render pure OLED monochrome speed-trap pins + 1 Hz alert card inside BurnInLayout below the tap catcher.
        Activity minModeAct = !MobileSpeedCameras.isDebugNavActive() ? PowerSaving.activeMinModeActivity() : null;
        if (minModeAct != null) {
            syncMinModeNavViews(minModeAct);
            return;
        }
        if (minModeBannerView != null) {
            detachView(minModeBannerView);
            minModeBannerView = null;
        }

        ViewGroup decor = null;
        if (MobileSpeedCameras.isDebugNavActive()) {
            Activity a = resolveMapsActivity();
            if (a != null && a.getWindow() != null && a.getWindow().getDecorView() instanceof ViewGroup) {
                View d = a.getWindow().getDecorView();
                if (d.isShown() && d.getWidth() > 0 && d.getHeight() > 0) {
                    decor = (ViewGroup) d;
                }
            }
            if (decor == null) {
                MobileSpeedCameras.stopDebugNav();
                detachNavViews();
                return;
            }
        } else {
            decor = Shapes.pickDecor(Shapes.rootViews());
            if (decor == null) {
                Activity a = resolveMapsActivity();
                if (a != null && a.getWindow() != null && a.getWindow().getDecorView() instanceof ViewGroup) {
                    View d = a.getWindow().getDecorView();
                    if (d.isShown() && d.getWidth() > 0 && d.getHeight() > 0) {
                        decor = (ViewGroup) d;
                    }
                }
            }
        }
        if (decor == null || decor.getWidth() <= 0 || decor.getHeight() <= 0) {
            missingDecorTicks++;
            if (missingDecorTicks >= 4) {
                detachNavViews();
            }
            return;
        }
        missingDecorTicks = 0;

        float d = decor.getResources().getDisplayMetrics().density;
        int dw = decor.getWidth(), dh = decor.getHeight();
        if (dw != stabilizedAlertDecorW || dh != stabilizedAlertDecorH) {
            stabilizedAlertDecorW = dw;
            stabilizedAlertDecorH = dh;
            stabilizedAlertTop = -1;
            pendingAlertTop = -1;
            pendingAlertTopStreak = 0;
            stabilizedRailTop = -1;
            stabilizedRailH = -1;
            pendingRailTop = -1;
            pendingRailH = -1;
            pendingRailStreak = 0;
        }

        // 1. Test Live Navigation Simulator road backdrop OR Real-Nav Projected Speed Trap Markers
        if (MobileSpeedCameras.isDebugNavActive()) {
            if (navRoadMarkersView != null) {
                navRoadMarkersView.stopFrames();
                detachView(navRoadMarkersView);
                navRoadMarkersView = null;
            }
            if (debugSimRoadView != null && debugSimRoadView.getParent() != decor) {
                debugSimRoadView.stopFrames();
                detachView(debugSimRoadView);
                debugSimRoadView = null;
            }
            if (debugSimRoadView == null) {
                debugSimRoadView = new DebugSimRoadView(decor.getContext());
                FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                decor.addView(debugSimRoadView, slp);
            }
            debugSimRoadView.syncFrames();
        } else {
            if (debugSimRoadView != null) {
                debugSimRoadView.stopFrames();
                detachView(debugSimRoadView);
                debugSimRoadView = null;
            }
            SavedOnMap.refreshIfEmptyInNav();
            if (!(liveSheetTopScreenY >= 0 && liveSheetTopScreenY <= Math.round(dh * 0.14f))) {
                MobileSpeedCameras.maybeAutoPrefetchViewport(decor);
            }
            if (MobileSpeedCameras.useOverlayMarkers()) {
                if (navRoadMarkersView != null && navRoadMarkersView.getParent() != decor) {
                    navRoadMarkersView.stopFrames();
                    detachView(navRoadMarkersView);
                    navRoadMarkersView = null;
                    lastAppliedMarkerClipH = Integer.MIN_VALUE;
                    lastAppliedMarkerClipTop = Integer.MIN_VALUE;
                }
                if (navRoadMarkersView == null) {
                    navRoadMarkersView = new NavRoadMarkersView(decor.getContext());
                    lastAppliedMarkerClipH = Integer.MIN_VALUE;
                    lastAppliedMarkerClipTop = Integer.MIN_VALUE;
                    FrameLayout.LayoutParams rmp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                    decor.addView(navRoadMarkersView, rmp);
                }
                try { decor.bringChildToFront(navRoadMarkersView); } catch (Throwable ignored) {}
                ensureSheetCoverWatch(decor, true);
                navRoadMarkersView.syncFrames();
            } else {
                if (navRoadMarkersView != null) {
                    navRoadMarkersView.stopFrames();
                    detachView(navRoadMarkersView);
                    navRoadMarkersView = null;
                    lastAppliedMarkerClipH = Integer.MIN_VALUE;
                    lastAppliedMarkerClipTop = Integer.MIN_VALUE;
                }
                stopSheetCoverWatch();
            }
        }

        // Keep Shapes.navTiles cleanly accessible above the map markers
        if (Shapes.navTiles != null && Shapes.navTiles.getParent() == decor) {
            try { decor.bringChildToFront(Shapes.navTiles); } catch (Throwable ignored) {}
        }

        // 2. Fixed-Geometry Top Speed Trap Warning Banner HUD + Vertical Approach Distance Rail
        if (activeAlertCam != null) {
            if (navAlertView != null && navAlertView.getParent() != decor) {
                navAlertView.stopFrames();
                detachView(navAlertView);
                navAlertView = null;
            }
            int[] in = safeInsets(decor);
            int sideMargin = Math.round(10f * d);
            boolean land = dw > dh;
            int maxW = Math.round((land ? 432f : 404f) * d);
            int cardW = Math.min(maxW, Math.max(Math.round(250f * d), dw - in[0] - in[2] - 2 * sideMargin));
            int cardH = Math.round((land ? 74f : 82f) * d);
            int topMargin = computeStabilizedNavAlertTop(decor, d, cardH);

            if (navAlertView == null) {
                navAlertView = new NavAlertView(decor.getContext());
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(cardW, cardH);
                lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                lp.topMargin = topMargin;
                decor.addView(navAlertView, lp);
                if (!MobileSpeedCameras.BATTERY_SAVER) {
                    navAlertView.setAlpha(0f);
                    navAlertView.setTranslationY(-14f * d);
                    navAlertView.animate().alpha(1f).translationY(0f)
                            .setDuration(220L).setInterpolator(DECEL_INTERP).start();
                }
            } else {
                ViewGroup.LayoutParams rawLp = navAlertView.getLayoutParams();
                if (rawLp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) rawLp;
                    if (lp.width != cardW || lp.height != cardH || lp.topMargin != topMargin) {
                        lp.width = cardW;
                        lp.height = cardH;
                        lp.topMargin = topMargin;
                        navAlertView.setLayoutParams(lp);
                    }
                }
            }
            try { decor.bringChildToFront(navAlertView); } catch (Throwable ignored) {}
            navAlertView.syncFrames();

            // Vertical Approach Distance Line Rail (left side, non-overlapping, touch-transparent)
            if (navRailView != null && navRailView.getParent() != decor) {
                navRailView.stopFrames();
                detachView(navRailView);
                navRailView = null;
            }
            int[] railBounds = computeStabilizedRailBounds(decor, d, topMargin + cardH, in);
            int railLeft = in[0] + Math.round(10f * d);
            int railW = Math.round(118f * d);
            int railTop = railBounds[0];
            int railH = railBounds[1];
            if (navRailView == null) {
                navRailView = new NavDistanceRailView(decor.getContext());
                FrameLayout.LayoutParams rlp = new FrameLayout.LayoutParams(railW, railH);
                rlp.gravity = Gravity.TOP | Gravity.LEFT;
                rlp.leftMargin = railLeft;
                rlp.topMargin = railTop;
                decor.addView(navRailView, rlp);
                if (!MobileSpeedCameras.BATTERY_SAVER) {
                    navRailView.setAlpha(0f);
                    navRailView.setTranslationX(-12f * d);
                    navRailView.animate().alpha(1f).translationX(0f)
                            .setDuration(220L).setInterpolator(DECEL_INTERP).start();
                }
            } else {
                ViewGroup.LayoutParams rawLp = navRailView.getLayoutParams();
                if (rawLp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams rlp = (FrameLayout.LayoutParams) rawLp;
                    if (rlp.width != railW || rlp.height != railH || rlp.leftMargin != railLeft || rlp.topMargin != railTop) {
                        rlp.width = railW;
                        rlp.height = railH;
                        rlp.leftMargin = railLeft;
                        rlp.topMargin = railTop;
                        navRailView.setLayoutParams(rlp);
                    }
                }
            }
            try { decor.bringChildToFront(navRailView); } catch (Throwable ignored) {}
            navRailView.syncFrames();
        } else {
            if (navAlertView != null) {
                navAlertView.stopFrames();
                detachView(navAlertView);
                navAlertView = null;
            }
            if (navRailView != null) {
                navRailView.stopFrames();
                detachView(navRailView);
                navRailView = null;
            }
        }

        // 3. Interactive Test Live Navigation Control Bar (only during simulated test nav)
        if (MobileSpeedCameras.isDebugNavActive()) {
            if (debugNavBarView != null && debugNavBarView.getParent() != decor) {
                detachView(debugNavBarView);
                debugNavBarView = null;
            }
            int[] in = safeInsets(decor);
            int sideMargin = Math.round(10f * d);
            int maxW = Math.round(440f * d);
            int barW = Math.min(maxW, Math.max(Math.round(260f * d), dw - 2 * sideMargin));
            int bottomMargin = Math.max(in[3] + Math.round(28f * d), Math.round(52f * d));
            if (debugNavBarView == null) {
                debugNavBarView = new DebugNavBarView(decor.getContext());
                FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(barW, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                blp.bottomMargin = bottomMargin;
                decor.addView(debugNavBarView, blp);
            } else {
                ViewGroup.LayoutParams rawLp = debugNavBarView.getLayoutParams();
                if (rawLp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams blp = (FrameLayout.LayoutParams) rawLp;
                    if (blp.width != barW || Math.abs(blp.bottomMargin - bottomMargin) > 4) {
                        blp.width = barW;
                        blp.bottomMargin = bottomMargin;
                        debugNavBarView.setLayoutParams(blp);
                    }
                }
            }
            debugNavBarView.syncLabel();
            try { decor.bringChildToFront(debugNavBarView); } catch (Throwable ignored) {}
        } else if (debugNavBarView != null) {
            detachView(debugNavBarView);
            debugNavBarView = null;
        }

        syncDebugHudView(decor, false);

        // 4. Split-second red screen edge flash overlay (on top of view tree, 100% touch-transparent)
        long now = SystemClock.elapsedRealtime();
        boolean needFlash = redFlashStartElapsed > 0L && (now - redFlashStartElapsed) < RED_FLASH_DURATION_MS;
        if (needFlash) {
            if (redFlashView != null && redFlashView.getParent() != decor) {
                redFlashView.stopFrames();
                detachView(redFlashView);
                redFlashView = null;
            }
            if (redFlashView == null) {
                redFlashView = new RedAlertFlashView(decor.getContext());
                FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                decor.addView(redFlashView, flp);
            }
            try { decor.bringChildToFront(redFlashView); } catch (Throwable ignored) {}
            redFlashView.syncFrames();
        } else if (redFlashView != null) {
            redFlashView.stopFrames();
            detachView(redFlashView);
            redFlashView = null;
        }
    }

    private static void syncDebugHudView(ViewGroup decor, boolean covered) {
        if (!MobileSpeedCameras.ON
                || !MobileSpeedCameras.DEBUG_HUD
                || MobileSpeedCameras.isDebugNavActive()
                || decor == null
                || !decor.isShown()
                || covered) {
            if (debugHudView != null) {
                detachView(debugHudView);
                debugHudView = null;
            }
            return;
        }
        if (debugHudView != null && debugHudView.getParent() != decor) {
            detachView(debugHudView);
            debugHudView = null;
        }
        float d = decor.getResources().getDisplayMetrics().density;
        int[] in = safeInsets(decor);
        int topMargin = in[1] + Math.round(MobileSpeedCameras.isNavOrDebugActive() ? 8f * d : 66f * d);
        int leftMargin = in[0] + Math.round(10f * d);
        int maxW = Math.min(Math.round(320f * d), Math.max(Math.round(180f * d), decor.getWidth() - leftMargin - in[2] - Math.round(10f * d)));
        int h = Math.round(78f * d);
        if (debugHudView == null) {
            debugHudView = new DebugHudView(decor.getContext());
            FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(maxW, h);
            hlp.gravity = Gravity.TOP | Gravity.LEFT;
            hlp.leftMargin = leftMargin;
            hlp.topMargin = topMargin;
            decor.addView(debugHudView, hlp);
        } else {
            ViewGroup.LayoutParams rawLp = debugHudView.getLayoutParams();
            if (rawLp instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams hlp = (FrameLayout.LayoutParams) rawLp;
                if (hlp.width != maxW || Math.abs(hlp.topMargin - topMargin) > 4 || Math.abs(hlp.leftMargin - leftMargin) > 4) {
                    hlp.width = maxW;
                    hlp.leftMargin = leftMargin;
                    hlp.topMargin = topMargin;
                    debugHudView.setLayoutParams(hlp);
                }
            }
        }
        debugHudView.invalidate();
    }

    private static void syncMinModeNavViews(Activity minModeAct) {
        stopSheetCoverWatch();
        // Tear down 60 Hz full-color navigation views so MinMode stays pure 1 Hz OLED monochrome
        if (navAlertView != null) {
            navAlertView.stopFrames();
            detachView(navAlertView);
            navAlertView = null;
        }
        if (navRailView != null) {
            navRailView.stopFrames();
            detachView(navRailView);
            navRailView = null;
        }
        if (redFlashView != null) {
            redFlashView.stopFrames();
            detachView(redFlashView);
            redFlashView = null;
        }
        if (debugSimRoadView != null) {
            debugSimRoadView.stopFrames();
            detachView(debugSimRoadView);
            debugSimRoadView = null;
        }
        if (debugNavBarView != null) {
            detachView(debugNavBarView);
            debugNavBarView = null;
        }
        if (debugHudView != null) {
            detachView(debugHudView);
            debugHudView = null;
        }

        ViewGroup host = PowerSaving.findBurnInContainer(minModeAct);
        if (host == null) return;
        int hw = host.getWidth(), hh = host.getHeight();
        if (hw <= 0 || hh <= 0) {
            View decor = minModeAct.getWindow() != null ? minModeAct.getWindow().getDecorView() : null;
            if (decor != null) {
                hw = decor.getWidth();
                hh = decor.getHeight();
            }
        }
        if (hw <= 0 || hh <= 0) return;
        missingDecorTicks = 0;

        float d = host.getResources().getDisplayMetrics().density;

        // 1. Monochrome 1 Hz on-road speed trap pins over MinMode's B&W road map (Overlay mode only)
        // Inserted below gesture_detector_view (last child) so tapping anywhere still exits to full nav.
        if (MobileSpeedCameras.useOverlayMarkers()) {
            if (navRoadMarkersView != null && navRoadMarkersView.getParent() != host) {
                navRoadMarkersView.stopFrames();
                detachView(navRoadMarkersView);
                navRoadMarkersView = null;
            }
            if (navRoadMarkersView == null) {
                navRoadMarkersView = new NavRoadMarkersView(host.getContext());
                FrameLayout.LayoutParams rmp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                int at = Math.max(0, host.getChildCount() - 1);
                host.addView(navRoadMarkersView, at, rmp);
            }
            navRoadMarkersView.setClipBounds(null);
            navRoadMarkersView.setBottomSheetTopY(-1);
            navRoadMarkersView.syncFrames();
        } else if (navRoadMarkersView != null) {
            navRoadMarkersView.stopFrames();
            detachView(navRoadMarkersView);
            navRoadMarkersView = null;
        }

        // 2. Pure OLED monochrome 1 Hz approaching speed-trap card (shifts with BurnInLayout)
        if (activeAlertCam != null) {
            if (minModeBannerView != null && minModeBannerView.getParent() != host) {
                detachView(minModeBannerView);
                minModeBannerView = null;
            }
            boolean land = hw > hh;
            int sidePad = Math.round(16f * d);
            int cardW = Math.min(Math.round((land ? 390f : 360f) * d), Math.max(Math.round(230f * d), hw - 2 * sidePad));
            int cardH = Math.round((land ? 60f : 68f) * d);
            int botMargin = Math.round((PowerSaving.SPEEDOMETER ? (land ? 92f : 186f) : (land ? 82f : 114f)) * d);
            if (minModeBannerView == null) {
                minModeBannerView = new MinModeTrapBannerView(host.getContext());
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(cardW, cardH);
                lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                lp.bottomMargin = botMargin;
                int at = Math.max(0, host.getChildCount() - 1);
                host.addView(minModeBannerView, at, lp);
            } else {
                ViewGroup.LayoutParams rawLp = minModeBannerView.getLayoutParams();
                if (rawLp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) rawLp;
                    if (lp.width != cardW || lp.height != cardH || lp.bottomMargin != botMargin) {
                        lp.width = cardW;
                        lp.height = cardH;
                        lp.bottomMargin = botMargin;
                        minModeBannerView.setLayoutParams(lp);
                    }
                }
            }
            minModeBannerView.invalidate();
        } else if (minModeBannerView != null) {
            detachView(minModeBannerView);
            minModeBannerView = null;
        }
    }

    private static void detachNavViews() {
        if (navRoadMarkersView != null) {
            navRoadMarkersView.stopFrames();
            detachView(navRoadMarkersView);
            navRoadMarkersView = null;
            lastAppliedMarkerClipH = Integer.MIN_VALUE;
            lastAppliedMarkerClipTop = Integer.MIN_VALUE;
        }
        if (spotlightView == null) {
            stopSheetCoverWatch();
        }
        if (navAlertView != null) {
            navAlertView.stopFrames();
            detachView(navAlertView);
            navAlertView = null;
        }
        if (minModeBannerView != null) {
            detachView(minModeBannerView);
            minModeBannerView = null;
        }
        if (navRailView != null) {
            navRailView.stopFrames();
            detachView(navRailView);
            navRailView = null;
        }
        if (debugSimRoadView != null) {
            debugSimRoadView.stopFrames();
            detachView(debugSimRoadView);
            debugSimRoadView = null;
        }
        if (redFlashView != null) {
            redFlashView.stopFrames();
            detachView(redFlashView);
            redFlashView = null;
        }
        if (debugNavBarView != null) {
            detachView(debugNavBarView);
            debugNavBarView = null;
        }
    }

    private static int computeStabilizedNavAlertTop(ViewGroup decor, float d, int cardH) {
        int raw = computeNavAlertTopRaw(decor, d, cardH);
        if (stabilizedAlertTop < 0) {
            stabilizedAlertTop = raw;
            pendingAlertTop = -1;
            pendingAlertTopStreak = 0;
            return stabilizedAlertTop;
        }
        int hysteresis = Math.round(18f * d);
        if (Math.abs(raw - stabilizedAlertTop) < hysteresis) {
            pendingAlertTop = -1;
            pendingAlertTopStreak = 0;
            return stabilizedAlertTop;
        }
        if (pendingAlertTop >= 0 && Math.abs(raw - pendingAlertTop) < Math.round(10f * d)) {
            pendingAlertTopStreak++;
            if (pendingAlertTopStreak >= 2) {
                stabilizedAlertTop = raw;
                pendingAlertTop = -1;
                pendingAlertTopStreak = 0;
            }
        } else {
            pendingAlertTop = raw;
            pendingAlertTopStreak = 1;
        }
        return stabilizedAlertTop;
    }

    private static int computeNavAlertTopRaw(ViewGroup decor, float d, int cardH) {
        int[] insets = safeInsets(decor);
        int topInset = insets[1];
        int w = decor.getWidth(), h = decor.getHeight();
        boolean land = w > h;
        if (land) {
            int maxTop = Math.max(topInset + Math.round(8f * d), Math.round(h * 0.24f) - cardH);
            return Math.min(maxTop, topInset + Math.round(10f * d));
        }
        int[] decorLoc = new int[2];
        decor.getLocationOnScreen(decorLoc);
        // Only lock onto wide primary guidance banners (>= 72% width) so transient chips don't move HUD
        int bannerBottom = scanTopGuidanceBanner(decor, w, h, decorLoc[1], new int[2]);
        int minTop = topInset + Math.round(92f * d);
        int maxTop = Math.round(h * 0.31f);
        int target = bannerBottom > 0 ? bannerBottom + Math.round(8f * d) : topInset + Math.round(108f * d);
        return Math.max(minTop, Math.min(maxTop, target));
    }

    private static int[] computeStabilizedRailBounds(ViewGroup decor, float d, int alertBottomPx, int[] in) {
        int w = decor.getWidth(), h = decor.getHeight();
        boolean land = w > h;
        int minTop = alertBottomPx + Math.round(10f * d);
        if (land) {
            int[] decorLoc = new int[2];
            decor.getLocationOnScreen(decorLoc);
            int turnBottom = scanTopLeftTurnBanner(decor, w, h, decorLoc[1], new int[2]);
            minTop = Math.max(minTop, turnBottom > 0 ? turnBottom + Math.round(8f * d) : in[1] + Math.round(10f * d));
        }

        int maxBottom = h - in[3] - Math.round((land ? 66f : 112f) * d);
        if (debugNavBarView != null && debugNavBarView.getParent() == decor) {
            int barTop = debugNavBarView.getTop();
            int est = barTop > 0 ? barTop : (h - in[3] - Math.round(145f * d));
            maxBottom = Math.min(maxBottom, est - Math.round(10f * d));
        } else if (!land) {
            int[] winLoc = new int[2];
            decor.getLocationOnScreen(winLoc);
            if (Shapes.navTiles != null && Shapes.navTiles.getParent() == decor && Shapes.navTiles.getVisibility() == View.VISIBLE) {
                int[] tl = new int[2];
                Shapes.navTiles.getLocationOnScreen(tl);
                if (tl[0] - winLoc[0] < w * 0.45f) {
                    int relTop = tl[1] - winLoc[1];
                    if (relTop > minTop + Math.round(70f * d)) {
                        maxBottom = Math.min(maxBottom, relTop - Math.round(10f * d));
                    }
                }
            }
            View speedBadge = Shapes.findSpeedBadge(decor);
            if (speedBadge != null) {
                int[] bl = new int[2];
                speedBadge.getLocationOnScreen(bl);
                if (bl[0] - winLoc[0] < w * 0.45f) {
                    int badgeTop = bl[1] - winLoc[1];
                    if (badgeTop > minTop + Math.round(70f * d)) {
                        maxBottom = Math.min(maxBottom, badgeTop - Math.round(14f * d));
                    }
                }
            }
        }

        int minH = Math.round((land ? 112f : 136f) * d);
        int maxH = Math.round((land ? 170f : 232f) * d);
        int rawH = Math.max(minH, Math.min(maxH, maxBottom - minTop));
        int rawTop = minTop;

        if (stabilizedRailTop < 0 || stabilizedRailH <= 0) {
            stabilizedRailTop = rawTop;
            stabilizedRailH = rawH;
            return new int[]{stabilizedRailTop, stabilizedRailH};
        }

        int hyst = Math.round(18f * d);
        if (Math.abs(rawTop - stabilizedRailTop) < hyst && Math.abs(rawH - stabilizedRailH) < hyst) {
            pendingRailStreak = 0;
            return new int[]{stabilizedRailTop, stabilizedRailH};
        }
        if (pendingRailStreak > 0 && Math.abs(rawTop - pendingRailTop) < Math.round(10f * d)
                && Math.abs(rawH - pendingRailH) < Math.round(10f * d)) {
            pendingRailStreak++;
            if (pendingRailStreak >= 2) {
                stabilizedRailTop = rawTop;
                stabilizedRailH = rawH;
                pendingRailStreak = 0;
            }
        } else {
            pendingRailTop = rawTop;
            pendingRailH = rawH;
            pendingRailStreak = 1;
        }
        return new int[]{stabilizedRailTop, stabilizedRailH};
    }

    private static int scanTopLeftTurnBanner(View v, int w, int h, int winTop, int[] scratch) {
        if (isOurOverlayView(v) || v.getVisibility() != View.VISIBLE || v.getAlpha() < 0.3f) {
            return -1;
        }
        int best = -1;
        Drawable bg = v.getBackground();
        if (bg != null && paintedDrawable(bg) && v.getWidth() >= w * 0.25f && v.getWidth() <= w * 0.62f
                && v.getHeight() >= h * 0.08f && v.getHeight() <= h * 0.36f) {
            v.getLocationOnScreen(scratch);
            int relTop = scratch[1] - winTop;
            if (scratch[0] <= w * 0.15f && relTop >= 0 && relTop <= h * 0.12f) {
                best = Math.max(best, relTop + v.getHeight());
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                best = Math.max(best, scanTopLeftTurnBanner(g.getChildAt(i), w, h, winTop, scratch));
            }
        }
        return best;
    }

    private static boolean isOurOverlayView(View v) {
        return v == null || v == fabView || v == spotlightView || v == navRoadMarkersView
                || v == navRailView || v == debugSimRoadView || v == redFlashView || v == navAlertView
                || v == minModeBannerView || v == debugHudView || v == debugNavBarView || v == Shapes.navTiles;
    }

    private static int scanTopGuidanceBanner(View v, int w, int h, int winTop, int[] scratch) {
        if (isOurOverlayView(v) || v.getVisibility() != View.VISIBLE || v.getAlpha() < 0.3f) {
            return -1;
        }
        int best = -1;
        Drawable bg = v.getBackground();
        if (bg != null && paintedDrawable(bg) && v.getWidth() >= w * 0.72f
                && v.getHeight() >= h * 0.06f && v.getHeight() <= h * 0.25f) {
            v.getLocationOnScreen(scratch);
            int relTop = scratch[1] - winTop;
            if (relTop >= 0 && relTop <= h * 0.10f) {
                best = Math.max(best, relTop + v.getHeight());
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                best = Math.max(best, scanTopGuidanceBanner(g.getChildAt(i), w, h, winTop, scratch));
            }
        }
        return best;
    }

    private static final int[] SHEET_WIN_LOC = new int[2];
    private static final int[] SHEET_VIEW_LOC = new int[2];
    private static final int[] SHEET_TARGET_LOC = new int[2];
    private static final Rect SHEET_CLIP_RECT = new Rect();
    private static final List<WeakReference<View>> SHEET_COVER_VIEWS = new ArrayList<>(16);
    private static WeakReference<ViewGroup> sheetWatchDecor = new WeakReference<>(null);
    private static SheetCoverPreDrawListener sheetPreDrawListener;
    private static long lastSheetCoverScanMs = 0L;
    private static int liveSheetTopScreenY = -1;
    private static int liveTopChromeBottomScreenY = -1;
    private static int sheetTopInsetPx = 0;
    private static int lastAppliedMarkerClipH = Integer.MIN_VALUE;
    private static int lastAppliedMarkerClipTop = Integer.MIN_VALUE;
    private static int lastAppliedSpotlightClipH = Integer.MIN_VALUE;
    private static final int[] CAND_TOP = new int[28];
    private static final int[] CAND_BOT = new int[28];
    private static final int[] CAND_VIS_W = new int[28];
    private static final int[] CAND_H = new int[28];

    private static final class SheetCoverPreDrawListener implements ViewTreeObserver.OnPreDrawListener {
        @Override
        public boolean onPreDraw() {
            try {
                onSheetCoverPreDraw();
            } catch (Throwable ignored) {}
            return true;
        }
    }

    private static void ensureSheetCoverWatch(ViewGroup decor, boolean rescanNow) {
        if (decor == null || PowerSaving.isMinModeActive()) {
            stopSheetCoverWatch();
            return;
        }
        ViewGroup cur = sheetWatchDecor.get();
        if (cur != decor) {
            stopSheetCoverWatch();
            sheetPreDrawListener = new SheetCoverPreDrawListener();
            try {
                decor.getViewTreeObserver().addOnPreDrawListener(sheetPreDrawListener);
                sheetWatchDecor = new WeakReference<>(decor);
            } catch (Throwable ignored) {
                sheetPreDrawListener = null;
                sheetWatchDecor = new WeakReference<>(null);
            }
            rescanNow = true;
        }
        if (rescanNow) {
            refreshSheetCoverCandidates(decor);
        }
        applyLiveSheetClip(decor);
    }

    private static void stopSheetCoverWatch() {
        ViewGroup cur = sheetWatchDecor.get();
        if (cur != null && sheetPreDrawListener != null) {
            try {
                ViewTreeObserver vto = cur.getViewTreeObserver();
                if (vto.isAlive()) {
                    vto.removeOnPreDrawListener(sheetPreDrawListener);
                }
            } catch (Throwable ignored) {}
        }
        sheetPreDrawListener = null;
        sheetWatchDecor = new WeakReference<>(null);
        SHEET_COVER_VIEWS.clear();
        liveSheetTopScreenY = -1;
        liveTopChromeBottomScreenY = -1;
        lastAppliedMarkerClipH = Integer.MIN_VALUE;
        lastAppliedMarkerClipTop = Integer.MIN_VALUE;
        lastAppliedSpotlightClipH = Integer.MIN_VALUE;
    }

    /**
     * Fires ONLY when Android is already preparing a frame (0 idle cost).
     * Tracks pull-up sheets at 60/120 Hz and updates View.setClipBounds on the exact same frame
     * so speed trap icons stay cleanly hidden behind the rising list with zero lag.
     */
    private static void onSheetCoverPreDraw() {
        ViewGroup decor = sheetWatchDecor.get();
        if (decor == null || !decor.isAttachedToWindow()
                || PowerSaving.isMinModeActive()
                || (navRoadMarkersView == null && spotlightView == null)) {
            stopSheetCoverWatch();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if ((now - lastSheetCoverScanMs) >= 120L) {
            refreshSheetCoverCandidates(decor);
        }
        applyLiveSheetClip(decor);
    }

    private static boolean containsIdentity(ArrayList<View> list, View target) {
        if (list == null) return false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == target) return true;
        }
        return false;
    }

    private static void refreshSheetCoverCandidates(ViewGroup decor) {
        SHEET_COVER_VIEWS.clear();
        lastSheetCoverScanMs = SystemClock.elapsedRealtime();
        if (decor == null) return;
        int w = decor.getWidth(), h = decor.getHeight();
        if (w <= 0 || h <= 0) return;

        View mapSurface = findPrimaryMapSurface(decor, Math.round(w * 0.45f), Math.round(h * 0.30f));
        if (mapSurface == null) {
            mapSurface = findPrimaryMapSurfaceAny(decor);
        }
        ArrayList<View> mapAncestors = null;
        if (mapSurface != null) {
            mapAncestors = new ArrayList<>(12);
            View cur = mapSurface;
            while (cur != null) {
                mapAncestors.add(cur);
                if (cur == decor) break;
                ViewParent p = cur.getParent();
                cur = (p instanceof View) ? (View) p : null;
            }
        }
        decor.getLocationOnScreen(SHEET_WIN_LOC);
        sheetTopInsetPx = safeInsets(decor)[1];
        int minH = Math.max(12, Math.round(12f * decor.getResources().getDisplayMetrics().density));
        collectSheetCoverViews(decor, w, h, SHEET_WIN_LOC[1], minH, mapSurface, mapAncestors);
    }

    private static void collectSheetCoverViews(View v, int w, int h, int winTop, int minH,
                                               View mapSurface, ArrayList<View> mapAncestors) {
        if (v == null || isOurOverlayView(v) || v == mapSurface
                || v.getVisibility() != View.VISIBLE || v.getAlpha() < 0.5f) {
            return;
        }
        boolean isMapAncestor = containsIdentity(mapAncestors, v);
        if (!isMapAncestor) {
            Drawable bg = v.getBackground();
            if (bg != null && v.getWidth() >= w * 0.45f && v.getHeight() >= minH && paintedDrawable(bg)) {
                boolean isFallbackWindow = false;
                if (mapAncestors == null) {
                    v.getLocationOnScreen(SHEET_VIEW_LOC);
                    int relTop = SHEET_VIEW_LOC[1] - winTop;
                    isFallbackWindow = v.getParent() == null || v.getRootView() == v
                            || v.getId() == android.R.id.content
                            || (relTop <= h * 0.05f && v.getHeight() >= h * 0.90f);
                }
                if (!isFallbackWindow) {
                    SHEET_COVER_VIEWS.add(new WeakReference<>(v));
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int childCount = g.getChildCount();
            int mapChildIdx = -1;
            float mapChildZ = 0f;
            if (isMapAncestor && mapAncestors != null) {
                for (int i = 0; i < childCount; i++) {
                    View ch = g.getChildAt(i);
                    if (containsIdentity(mapAncestors, ch)) {
                        mapChildIdx = i;
                        mapChildZ = Build.VERSION.SDK_INT >= 21 ? ch.getZ() : 0f;
                        break;
                    }
                }
            }
            for (int i = 0; i < childCount; i++) {
                View ch = g.getChildAt(i);
                if (mapChildIdx >= 0 && i < mapChildIdx) {
                    float cz = Build.VERSION.SDK_INT >= 21 ? ch.getZ() : 0f;
                    if (cz <= mapChildZ) continue;
                }
                collectSheetCoverViews(ch, w, h, winTop, minH, mapSurface, mapAncestors);
            }
        }
    }

    private static boolean isEffectivelyVisible(View v, View stopAt) {
        if (v == null || !v.isShown() || v.getAlpha() < 0.5f) return false;
        ViewParent p = v.getParent();
        int guard = 0;
        while (p instanceof View && guard++ < 32) {
            View pv = (View) p;
            if (pv.getVisibility() != View.VISIBLE || pv.getAlpha() < 0.5f) return false;
            if (pv == stopAt) break;
            p = pv.getParent();
        }
        return true;
    }

    /**
     * Returns the exact live screen Y coordinate of the highest top edge of any opaque pull-up
     * bottom sheet/list covering the lower part of the map, or -1 if none.
     * Zero allocations — safe to invoke inside OnPreDrawListener at 60/120 Hz.
     */
    private static int computeLiveSheetTopScreenY(ViewGroup decor) {
        if (decor == null) return -1;
        int w = decor.getWidth(), h = decor.getHeight();
        if (w <= 0 || h <= 0) return -1;
        float d = decor.getResources().getDisplayMetrics().density;
        decor.getLocationOnScreen(SHEET_WIN_LOC);
        int winLeft = SHEET_WIN_LOC[0];
        int winTop = SHEET_WIN_LOC[1];
        int winBot = winTop + h;

        int nCand = 0;
        int sheetTop = Integer.MAX_VALUE;
        int minBottomReach = winTop + Math.round(h * 0.78f);
        int minBaseH = Math.max(Math.round(24f * d), Math.round(h * 0.05f));
        int minHeaderH = Math.round(12f * d);
        int minBaseW = Math.round(w * 0.50f);
        int minHeaderW = Math.round(w * 0.55f);
        int onScreenCutoff = winBot - Math.round(4f * d);
        int topEdgeCutoff = winTop + Math.round(4f * d);

        for (int i = 0; i < SHEET_COVER_VIEWS.size(); i++) {
            View v = SHEET_COVER_VIEWS.get(i).get();
            if (v == null || !isEffectivelyVisible(v, decor)) continue;
            int vw = v.getWidth();
            int vh = v.getHeight();
            if (vw < minBaseW || vh < minHeaderH) continue;

            v.getLocationOnScreen(SHEET_VIEW_LOC);
            int left = SHEET_VIEW_LOC[0];
            int top = SHEET_VIEW_LOC[1];
            int right = left + vw;
            int bot = top + vh;

            int visW = Math.min(winLeft + w, right) - Math.max(winLeft, left);
            if (visW < minBaseW) continue;
            if (top >= onScreenCutoff || bot <= topEdgeCutoff) continue;

            if (bot >= minBottomReach && vh >= minBaseH) {
                int clampedTop = Math.max(winTop, top);
                if (clampedTop < sheetTop) {
                    sheetTop = clampedTop;
                }
            }

            if (nCand < CAND_TOP.length) {
                CAND_TOP[nCand] = top;
                CAND_BOT[nCand] = bot;
                CAND_VIS_W[nCand] = visW;
                CAND_H[nCand] = vh;
                nCand++;
            }
        }

        if (sheetTop == Integer.MAX_VALUE) return -1;

        // Climb contiguous wide opaque headers / drag-handle bars / stacked cards touching the sheet top
        int touchTol = Math.round(6f * d);
        for (int pass = 0; pass < 4 && sheetTop > winTop; pass++) {
            int nextTop = sheetTop;
            for (int i = 0; i < nCand; i++) {
                if (CAND_VIS_W[i] >= minHeaderW && CAND_H[i] >= minHeaderH
                        && CAND_TOP[i] < nextTop
                        && CAND_BOT[i] >= sheetTop - touchTol) {
                    nextTop = Math.max(winTop, CAND_TOP[i]);
                }
            }
            if (nextTop == sheetTop) break;
            sheetTop = nextTop;
        }

        return sheetTop;
    }

    /**
     * During Directions / Route Preview, returns the live screen Y coordinate of the bottom edge of
     * Google Maps' opaque top Directions header card (Origin / Destination / travel-mode tabs) so
     * speed-trap symbols clip cleanly underneath it without overlapping the header controls.
     * Zero allocations — safe to call inside OnPreDrawListener at 60/120 Hz.
     */
    private static int computeLiveTopChromeBottomScreenY(ViewGroup decor) {
        if (decor == null || MobileSpeedCameras.isNavigating() || !Steer.sessionOpen()) return -1;
        int w = decor.getWidth(), h = decor.getHeight();
        if (w <= 0 || h <= 0) return -1;
        float d = decor.getResources().getDisplayMetrics().density;
        decor.getLocationOnScreen(SHEET_WIN_LOC);
        int winLeft = SHEET_WIN_LOC[0];
        int winTop = SHEET_WIN_LOC[1];

        int minTopW = Math.round(w * 0.65f);
        int minBarH = Math.round(22f * d);
        int maxTopStart = winTop + sheetTopInsetPx + Math.round(24f * d);
        int maxHeaderBot = winTop + Math.round(h * 0.44f);
        int maxHeaderH = Math.round(h * 0.44f);

        int nCand = 0;
        int headerBot = -1;
        for (int i = 0; i < SHEET_COVER_VIEWS.size(); i++) {
            View v = SHEET_COVER_VIEWS.get(i).get();
            if (v == null || !isEffectivelyVisible(v, decor)) continue;
            int vw = v.getWidth();
            int vh = v.getHeight();
            if (vw < minTopW || vh < minBarH || vh > maxHeaderH) continue;

            v.getLocationOnScreen(SHEET_VIEW_LOC);
            int left = SHEET_VIEW_LOC[0];
            int top = SHEET_VIEW_LOC[1];
            int right = left + vw;
            int bot = top + vh;

            int visW = Math.min(winLeft + w, right) - Math.max(winLeft, left);
            if (visW < minTopW) continue;
            if (bot > maxHeaderBot || bot <= winTop + sheetTopInsetPx + Math.round(12f * d)) continue;

            if (top <= maxTopStart) {
                if (bot > headerBot) {
                    headerBot = bot;
                }
            }
            if (nCand < CAND_TOP.length) {
                CAND_TOP[nCand] = top;
                CAND_BOT[nCand] = bot;
                CAND_VIS_W[nCand] = visW;
                CAND_H[nCand] = vh;
                nCand++;
            }
        }
        if (headerBot < 0) return -1;

        // Climb downward across contiguous wide opaque stacked bars (e.g. transport mode tab strip)
        int touchTol = Math.round(8f * d);
        for (int pass = 0; pass < 3; pass++) {
            int nextBot = headerBot;
            for (int i = 0; i < nCand; i++) {
                if (CAND_VIS_W[i] >= minTopW && CAND_H[i] >= minBarH
                        && CAND_TOP[i] <= headerBot + touchTol
                        && CAND_BOT[i] > nextBot
                        && CAND_BOT[i] <= maxHeaderBot) {
                    nextBot = CAND_BOT[i];
                }
            }
            if (nextBot == headerBot) break;
            headerBot = nextBot;
        }
        return headerBot;
    }

    private static void applyLiveSheetClip(ViewGroup decor) {
        if (decor == null || PowerSaving.isMinModeActive()) return;
        int sheetTopScreenY = computeLiveSheetTopScreenY(decor);
        liveSheetTopScreenY = sheetTopScreenY;
        int topChromeBotScreenY = computeLiveTopChromeBottomScreenY(decor);
        liveTopChromeBottomScreenY = topChromeBotScreenY;

        int winTop = SHEET_WIN_LOC[1];
        int sheetTopDecorY = sheetTopScreenY >= 0 ? Math.max(0, sheetTopScreenY - winTop) : -1;
        int topChromeBotDecorY = topChromeBotScreenY >= 0 ? Math.max(0, topChromeBotScreenY - winTop) : -1;
        float d = decor.getResources().getDisplayMetrics().density;
        boolean fullyExpanded = sheetTopDecorY >= 0 && sheetTopDecorY <= sheetTopInsetPx + Math.round(20f * d);
        if (fullyExpanded) {
            sheetTopDecorY = 0;
        }

        if (navRoadMarkersView != null && navRoadMarkersView.getParent() == decor) {
            navRoadMarkersView.setBottomSheetTopY(sheetTopDecorY);
            navRoadMarkersView.setTopChromeBottomY(topChromeBotDecorY);
            int vw = navRoadMarkersView.getWidth();
            int vh = navRoadMarkersView.getHeight();
            if (vw > 0 && vh > 0) {
                int clipTop;
                int clipH;
                if (fullyExpanded) {
                    clipTop = 0;
                    clipH = 0;
                } else if (sheetTopScreenY >= 0 || topChromeBotScreenY >= 0) {
                    navRoadMarkersView.getLocationOnScreen(SHEET_TARGET_LOC);
                    int targetTop = SHEET_TARGET_LOC[1];
                    int rawTop = topChromeBotScreenY >= 0
                            ? Math.max(0, Math.min(vh, topChromeBotScreenY - targetTop))
                            : 0;
                    int rawBot = sheetTopScreenY >= 0
                            ? Math.max(0, Math.min(vh, sheetTopScreenY - targetTop))
                            : vh;
                    if (rawBot <= rawTop + Math.round(8f * d)) {
                        clipTop = 0;
                        clipH = 0;
                    } else {
                        clipTop = rawTop;
                        clipH = rawBot;
                    }
                } else {
                    clipTop = 0;
                    clipH = -1;
                }
                int prevClipH = lastAppliedMarkerClipH;
                int prevClipTop = lastAppliedMarkerClipTop;
                if (clipH != prevClipH || clipTop != prevClipTop) {
                    lastAppliedMarkerClipH = clipH;
                    lastAppliedMarkerClipTop = clipTop;
                    if (clipH < 0) {
                        navRoadMarkersView.setClipBounds(null);
                    } else {
                        SHEET_CLIP_RECT.set(0, clipTop, vw, clipH);
                        navRoadMarkersView.setClipBounds(SHEET_CLIP_RECT);
                    }
                    // If revealing from completely hidden (0px), top Directions header moved, or primary alert needs repositioning
                    if (prevClipH == 0 && clipH != 0) {
                        navRoadMarkersView.invalidate();
                        navRoadMarkersView.syncFrames();
                    } else if (Math.abs(clipTop - prevClipTop) >= 4
                            || (navRoadMarkersView.hasPrimaryAlert && Math.abs(clipH - prevClipH) >= 4)) {
                        navRoadMarkersView.invalidate();
                    }
                }
            }
        }

        if (spotlightView != null && spotlightView.getParent() == decor) {
            int vw = spotlightView.getWidth();
            int vh = spotlightView.getHeight();
            if (vw > 0 && vh > 0) {
                int clipH;
                if (sheetTopScreenY >= 0) {
                    spotlightView.getLocationOnScreen(SHEET_TARGET_LOC);
                    clipH = Math.max(0, Math.min(vh, sheetTopScreenY - SHEET_TARGET_LOC[1]));
                } else {
                    clipH = -1;
                }
                if (clipH != lastAppliedSpotlightClipH) {
                    lastAppliedSpotlightClipH = clipH;
                    if (clipH < 0) {
                        spotlightView.setClipBounds(null);
                    } else {
                        SHEET_CLIP_RECT.set(0, 0, vw, clipH);
                        spotlightView.setClipBounds(SHEET_CLIP_RECT);
                    }
                }
            }
        }
    }

    private static boolean isCoveredBySheet(ViewGroup decor, View target) {
        if (target == null || target.getWidth() <= 0 || target.getHeight() <= 0) return false;
        int sheetY = liveSheetTopScreenY;
        if (sheetY < 0) {
            sheetY = computeLiveSheetTopScreenY(decor);
        }
        if (sheetY < 0) return false;
        target.getLocationOnScreen(SHEET_TARGET_LOC);
        int cy = SHEET_TARGET_LOC[1] + target.getHeight() / 2;
        return cy >= sheetY;
    }

    private static boolean paintedDrawable(Drawable bg) {
        if (bg == null) return false;
        if (bg instanceof ColorDrawable) {
            return (((ColorDrawable) bg).getColor() >>> 24) >= 140;
        }
        if (bg instanceof GradientDrawable) {
            if (bg.getAlpha() < 140) return false;
            if (Build.VERSION.SDK_INT >= 24) {
                GradientDrawable gd = (GradientDrawable) bg;
                int[] colors = gd.getColors();
                if (colors != null && colors.length > 0) {
                    for (int i = 0; i < colors.length; i++) {
                        if ((colors[i] >>> 24) < 140) return false;
                    }
                    return true;
                }
                ColorStateList csl = gd.getColor();
                if (csl != null) {
                    return (csl.getDefaultColor() >>> 24) >= 140;
                }
            }
            return true;
        }
        if (bg instanceof RippleDrawable) {
            RippleDrawable r = (RippleDrawable) bg;
            for (int i = 0; i < r.getNumberOfLayers(); i++) {
                if (r.getId(i) == android.R.id.mask) continue;
                Drawable layer = r.getDrawable(i);
                if (layer != null && paintedDrawable(layer)) return true;
            }
            return false;
        }
        if (bg instanceof LayerDrawable) {
            LayerDrawable ld = (LayerDrawable) bg;
            for (int i = 0; i < ld.getNumberOfLayers(); i++) {
                Drawable layer = ld.getDrawable(i);
                if (layer != null && paintedDrawable(layer)) return true;
            }
            return false;
        }
        if (Build.VERSION.SDK_INT >= 23 && bg instanceof DrawableWrapper) {
            Drawable inner = ((DrawableWrapper) bg).getDrawable();
            if (inner != null) return paintedDrawable(inner);
        }
        return bg.getAlpha() >= 140 && bg.getOpacity() != PixelFormat.TRANSPARENT;
    }

    private static boolean isMainMapDark(Context c) {
        if (Shapes.LIGHT_MAP) return false;
        if (Shapes.BLACK) return true;
        int mode = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int[] safeInsets(View decor) {
        // {left, top, right, bottom}
        int[] out = new int[]{0, 0, 0, 0};
        try {
            WindowInsets wi = decor.getRootWindowInsets();
            if (wi == null) return out;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets in = wi.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                out[0] = in.left;
                out[1] = in.top;
                out[2] = in.right;
                out[3] = in.bottom;
            } else {
                out[0] = wi.getSystemWindowInsetLeft();
                out[1] = wi.getSystemWindowInsetTop();
                out[2] = wi.getSystemWindowInsetRight();
                out[3] = wi.getSystemWindowInsetBottom();
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static FrameLayout.LayoutParams buildFabLayoutParams(Context c, ViewGroup decor, int boxPx) {
        float d = c.getResources().getDisplayMetrics().density;
        int pad = Math.round(Shapes.GLOW_DP * d);
        int[] in = safeInsets(decor);
        int w = decor.getWidth(), h = decor.getHeight();
        boolean land = w > h;

        SharedPreferences sp = c.getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE);
        float fx = sp.getFloat(KEY_BTN_X_FRAC, -1f);
        float fy = sp.getFloat(KEY_BTN_Y_FRAC, -1f);

        int defaultLeft = in[0] + Math.round((land ? 14f : 12f) * d) - pad;
        int defaultTop = in[1] + Math.round((land ? 76f : 128f) * d) - pad;

        int left = fx >= 0f ? Math.round(fx * Math.max(1, w - boxPx)) : defaultLeft;
        int top = fy >= 0f ? Math.round(fy * Math.max(1, h - boxPx)) : defaultTop;

        int minLeft = in[0] - pad;
        int maxLeft = Math.max(minLeft, w - in[2] - boxPx + pad);
        int minTop = in[1] + Math.round(56f * d) - pad;
        int maxTop = Math.max(minTop, h - in[3] - Math.round(76f * d) - boxPx + pad);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(boxPx, boxPx);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        lp.leftMargin = Math.max(minLeft, Math.min(maxLeft, left));
        lp.topMargin = Math.max(minTop, Math.min(maxTop, top));
        return lp;
    }

    private static void updateFabMarginsIfBoundsChanged(Context c, ViewGroup decor, RadarFabView fab) {
        if (fab.dragging) return;
        int w = decor.getWidth(), h = decor.getHeight();
        if (w == fab.lastDecorW && h == fab.lastDecorH) return;
        fab.lastDecorW = w;
        fab.lastDecorH = h;
        FrameLayout.LayoutParams fresh = buildFabLayoutParams(c, decor, fab.boxPx);
        fab.setLayoutParams(fresh);
    }

    private static void detachMainMapViews() {
        if (spotlightView != null) {
            spotlightView.stopFrames();
            detachView(spotlightView);
            spotlightView = null;
            lastAppliedSpotlightClipH = Integer.MIN_VALUE;
        }
        if (fabView != null) {
            fabView.stopFrames();
            detachView(fabView);
            fabView = null;
        }
        if (navRoadMarkersView != null && !MobileSpeedCameras.isNavOrDebugActive()) {
            navRoadMarkersView.stopFrames();
            detachView(navRoadMarkersView);
            navRoadMarkersView = null;
            lastAppliedMarkerClipH = Integer.MIN_VALUE;
            lastAppliedMarkerClipTop = Integer.MIN_VALUE;
        }
        if (navRoadMarkersView == null && spotlightView == null) {
            stopSheetCoverWatch();
        }
        if (debugHudView != null && !MobileSpeedCameras.isNavOrDebugActive()) {
            detachView(debugHudView);
            debugHudView = null;
        }
    }

    private static void detachView(View v) {
        if (v == null) return;
        try {
            ViewParent p = v.getParent();
            if (p instanceof ViewGroup) ((ViewGroup) p).removeView(v);
        } catch (Throwable ignored) {}
    }

    /**
     * Tapping the main-map radar button directly toggles Watcher Mode ON <-> OFF.
     * Turning it ON arms road-matched background guarding, triggers a fresh viewport scan,
     * and plays a subtle exact-on-icon glow & pulse animation on visible traps.
     */
    private static void onRadarFabTapped() {
        Activity a = resolveMapsActivity();
        ViewGroup decor = (a != null && a.getWindow() != null && a.getWindow().getDecorView() instanceof ViewGroup)
                ? (ViewGroup) a.getWindow().getDecorView()
                : null;
        Context ctx = a != null ? a : (fabView != null ? fabView.getContext() : Shapes.appContext());
        if (ctx == null) return;

        boolean arming = !MobileSpeedCameras.WATCHER;
        if (!arming) {
            MobileSpeedCameras.setWatcher(ctx, false);
            MAIN.removeCallbacks(SPOTLIGHT_EXPIRE);
            spotlightOpen = false;
            scanRevealElapsed = 0L;
            pulseStartElapsed = 0L;
            pulseEndElapsed = 0L;
            if (watcherAlertMode) {
                watcherAlertMode = false;
                clearNavAlertOnMain();
            }
            if (a != null) {
                clearWatcherWakeWindow(a);
            }
            if (spotlightView != null) {
                spotlightView.stopFrames();
            }
            if (fabView != null) {
                fabView.invalidate();
            }
            Toast.makeText(ctx, "Watcher mode off", Toast.LENGTH_SHORT).show();
            syncUiNow();
            return;
        }

        boolean hasLoc = false;
        try {
            hasLoc = ctx.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED
                    || ctx.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {}
        if (!hasLoc) {
            Toast.makeText(ctx, "Grant Location permission to Maps for Watcher mode", Toast.LENGTH_LONG).show();
            return;
        }

        MobileSpeedCameras.setWatcher(ctx, true);

        long now = SystemClock.elapsedRealtime();
        lastFabTapElapsed = now;
        scanStartedElapsed = now;
        scanRevealElapsed = now;
        pulseStartElapsed = now;
        pulseEndElapsed = now + PULSE_DURATION_MS;
        spotlightOpen = true;
        scheduleSpotlightExpire(PULSE_DURATION_MS + 40L);
        boolean needNetwork = !MobileSpeedCameras.isViewportRecentlyScanned(decor, 90_000L);
        MobileSpeedCameras.scanVisibleMap(decor, needNetwork);
        if (spotlightView != null) {
            spotlightView.resetPulse();
        }
        if (fabView != null) {
            fabView.invalidate();
        }
        Toast.makeText(ctx, "Watcher mode active", Toast.LENGTH_SHORT).show();
        syncUiNow();
        if (navRoadMarkersView != null) {
            navRoadMarkersView.forceRefreshNow();
        }
    }

    private static void patchPlaceSheetCoordinateViews(ViewGroup decor) {
        if (decor == null || !MobileSpeedCameras.ON) return;
        try {
            List<TextView> textViews = new ArrayList<>(24);
            collectVisibleTextViews(decor, textViews);
            if (textViews.isEmpty()) return;

            MobileSpeedCameras.MobileCamera activeCam = MobileSpeedCameras.activePlaceSheetCamera();
            String activeTitle = activeCam != null ? MobileSpeedCameras.label(activeCam) : null;
            boolean titleShown = false;
            boolean subtitleShown = false;

            if (activeTitle != null) {
                for (int i = 0; i < textViews.size(); i++) {
                    try {
                        CharSequence cs = textViews.get(i).getText();
                        if (cs != null && activeTitle.equals(cs.toString())) {
                            titleShown = true;
                            break;
                        }
                    } catch (Throwable ignored) {}
                }
            }

            long nowWall = System.currentTimeMillis();
            for (int i = 0; i < textViews.size(); i++) {
                TextView tv = textViews.get(i);
                try {
                    CharSequence cs = tv.getText();
                    if (cs == null || cs.length() == 0) continue;
                    String raw = cs.toString().trim();
                    if (raw.isEmpty()) continue;

                    MobileSpeedCameras.MobileCamera matched = MobileSpeedCameras.matchCameraForCoordinateText(raw);
                    if (matched == null && activeCam != null && MobileSpeedCameras.isCoordinateOrGenericPinTitle(raw)) {
                        matched = activeCam;
                    }
                    if (matched == null) continue;

                    String wantTitle = MobileSpeedCameras.label(matched);
                    String wantSub = MobileSpeedCameras.subtitle(matched, nowWall);
                    if (!titleShown) {
                        tv.setText(wantTitle);
                        titleShown = true;
                        activeCam = matched;
                    } else if (!subtitleShown && !wantTitle.equals(raw) && !wantSub.equals(raw)) {
                        tv.setText(wantSub);
                        subtitleShown = true;
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    private static void collectVisibleTextViews(View v, List<TextView> out) {
        if (isOurOverlayView(v)) {
            return;
        }
        if (v.getVisibility() != View.VISIBLE || v.getAlpha() < 0.2f) {
            return;
        }
        if (v instanceof TextView && !(v instanceof EditText) && !(v instanceof android.widget.Button)) {
            if (v.getWidth() > 0 && v.getHeight() > 0) {
                out.add((TextView) v);
            }
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int n = g.getChildCount();
            for (int i = 0; i < n; i++) {
                collectVisibleTextViews(g.getChildAt(i), out);
            }
        }
    }

    /**
     * Projects geo coordinate (lat, lng) onto screen pixel (sx, sy) with optional 3D tilt perspective.
     * out[0]=sx, out[1]=sy, out[2]=perspectiveScale, out[3]=visibleFlag (1f if in front of camera, 0f behind).
     */
    private static void projectViewportPoint(double lat, double lng,
                                             double camLat, double camLng,
                                             float zoom, float bearingDeg, float tiltDeg,
                                             float density, float pivotX, float pivotY, float focalPx,
                                             float[] out) {
        projectViewportPoint(lat, lng, camLat, camLng, zoom, bearingDeg, tiltDeg,
                density, 1.0f, pivotX, pivotY, focalPx, out);
    }

    private static void projectViewportPoint(double lat, double lng,
                                             double camLat, double camLng,
                                             float zoom, float bearingDeg, float tiltDeg,
                                             float density, float scaleMul, float pivotX, float pivotY, float focalPx,
                                             float[] out) {
        double worldPx = 256.0 * density * scaleMul * Math.pow(2.0, zoom);
        double u0 = (camLng + 180.0) / 360.0;
        double v0 = mercY(camLat);
        double du = (lng + 180.0) / 360.0 - u0;
        if (du > 0.5) du -= 1.0;
        else if (du < -0.5) du += 1.0;
        double dv = mercY(lat) - v0;
        double dx0 = du * worldPx;
        double dy0 = dv * worldPx;

        double theta = -Math.toRadians(bearingDeg);
        double cosT = Math.cos(theta), sinT = Math.sin(theta);
        double gx = dx0 * cosT - dy0 * sinT;
        double gy = dx0 * sinT + dy0 * cosT;

        if (tiltDeg < 1.2f) {
            out[0] = pivotX + (float) gx;
            out[1] = pivotY + (float) gy;
            out[2] = 1f;
            out[3] = 1f;
            return;
        }

        double alpha = Math.toRadians(Math.min(72.0f, tiltDeg));
        double sinA = Math.sin(alpha);
        double cosA = Math.cos(alpha);
        double ty = -gy; // positive = ahead along heading
        double zCam = focalPx + ty * sinA;
        if (zCam <= focalPx * 0.14) {
            out[0] = pivotX + (float) gx;
            out[1] = pivotY + (float) (gy + focalPx * 0.5);
            out[2] = 0f;
            out[3] = 0f;
            return;
        }
        float scale = (float) (focalPx / zCam);
        out[0] = pivotX + (float) (gx * scale);
        out[1] = pivotY - (float) (ty * cosA * scale);
        out[2] = scale;
        out[3] = 1f;
    }

    private static double mercY(double latDeg) {
        double clamped = Math.max(-85.0511, Math.min(85.0511, latDeg));
        return 0.5 - Math.log(Math.tan(Math.PI / 4.0 + Math.toRadians(clamped) * 0.5)) / (2.0 * Math.PI);
    }

    private static float roadPinBaseRadiusDp(boolean isPrimary, boolean isNav) {
        float base = isPrimary ? 13.5f : (isNav ? 10.8f : 9.8f);
        return base * MobileSpeedCameras.overlayMarkerScale();
    }

    private static float roadPinStemLenDp(boolean isPrimary, boolean isNav) {
        if (isNav) {
            return isPrimary ? 9.5f : 6.0f;
        }
        // Main-map & Watcher mode: compact pin height so our speed-limit roundel,
        // Google Maps' native Saved emoji pin (~10dp head center), and MapSpotlightView's
        // scan/wake red rings sit concentrically dead-center right above (sx, sy).
        return isPrimary ? 3.2f : 1.8f;
    }

    private static float roadPinHeadOffsetDp(boolean isPrimary, boolean isNav) {
        float baseR = roadPinBaseRadiusDp(isPrimary, isNav);
        float stemLen = roadPinStemLenDp(isPrimary, isNav);
        return stemLen + baseR * 0.85f;
    }

    private static final int[] SURFACE_LOC_A = new int[2];
    private static final int[] SURFACE_LOC_B = new int[2];
    private static WeakReference<View> cachedMapSurfaceRef = new WeakReference<>(null);

    /** Zero-allocation 5-tier geo-to-screen projector shared by MapSpotlightView & NavRoadMarkersView. */
    private static final class ScreenProjector {
        private final double[] affineParams = new double[9];
        private final double[] homParams = new double[11];
        private final float[] nativeXY = new float[2];

        private Object nativeCam;
        private boolean useHom, useAffine, useCtr, useVpFallback, hasTilt;
        private double ctrLat, ctrLng;
        private double worldPx, u0, v0, cosT, sinT, sinA, cosA;
        private float density, scaleMul, pivX, pivY, vpFallbackPivY, activePivY, focalPx, minPersp, maxPersp;

        void prepare(MobileSpeedCameras.MapViewport vp, Rect mapRect, float fallbackDensity,
                     boolean navFallbackPivot, float minPersp, float maxPersp) {
            this.minPersp = minPersp;
            this.maxPersp = maxPersp;
            this.nativeCam = MobileSpeedCameras.resolveNativeProjector(vp, mapRect);
            this.useHom = false;
            this.useAffine = false;
            this.useCtr = false;
            this.ctrLat = 0.0;
            this.ctrLng = 0.0;
            if (nativeCam == null) {
                if (vp.tilt >= 1.5f) {
                    useHom = MobileSpeedCameras.queryVerifiedTiltedHomography(mapRect, vp, homParams);
                } else {
                    useAffine = MobileSpeedCameras.queryVerifiedAffineGeoTransform(mapRect, vp, affineParams);
                    if (!useAffine) {
                        useHom = MobileSpeedCameras.queryVerifiedTiltedHomography(mapRect, vp, homParams);
                    }
                }
                if (!useHom && !useAffine) {
                    double[] ctrGeo = MobileSpeedCameras.queryCenterPointGeo(mapRect, 16f, vp);
                    if (ctrGeo != null) {
                        ctrLat = ctrGeo[0];
                        ctrLng = ctrGeo[1];
                        useCtr = true;
                    }
                }
            }
            this.useVpFallback = (nativeCam == null && !useHom && !useAffine && !useCtr);
            this.density = vp.density > 0f ? vp.density : fallbackDensity;
            float sm = MobileSpeedCameras.lastMeasuredScaleRatio();
            this.scaleMul = (sm < 0.42f || sm > 2.35f) ? 1.0f : sm;
            this.pivX = mapRect.exactCenterX();
            this.pivY = mapRect.exactCenterY();
            this.vpFallbackPivY = navFallbackPivot
                    ? (mapRect.top + mapRect.height() * MobileSpeedCameras.navPivotYFrac())
                    : pivY;
            this.focalPx = mapRect.height() * 1.48f;

            // Precompute Mercator scale, camera origin, and bearing/tilt trig once per frame
            // instead of per marker inside the hot projection loop.
            if (useCtr || useVpFallback) {
                double camLat = useCtr ? ctrLat : vp.lat;
                double camLng = useCtr ? ctrLng : vp.lng;
                this.activePivY = useCtr ? pivY : vpFallbackPivY;
                this.worldPx = 256.0 * density * scaleMul * Math.pow(2.0, vp.zoom);
                this.u0 = (camLng + 180.0) / 360.0;
                this.v0 = mercY(camLat);
                double theta = -Math.toRadians(vp.bearing);
                this.cosT = Math.cos(theta);
                this.sinT = Math.sin(theta);
                this.hasTilt = vp.tilt >= 1.2f;
                if (this.hasTilt) {
                    double alpha = Math.toRadians(Math.min(72.0f, vp.tilt));
                    this.sinA = Math.sin(alpha);
                    this.cosA = Math.cos(alpha);
                } else {
                    this.sinA = 0.0;
                    this.cosA = 1.0;
                }
            }

            String tier = nativeCam != null ? "nativeGts"
                    : (useHom ? "homography"
                    : (useAffine ? "affine"
                    : (useCtr ? "centerPt" : "vpFallback")));
            float diagX = useAffine ? (float) affineParams[0] : pivX;
            float diagY = useAffine ? (float) affineParams[1] : (useVpFallback ? vpFallbackPivY : pivY);
            MobileSpeedCameras.recordProjectionDiag(tier, vp.source, diagX, diagY);
        }

        /** Writes {sx, sy, persp} into outXYP (length >= 3) and returns true when projected in front of camera. */
        boolean project(double lat, double lng, float[] outXYP) {
            outXYP[2] = 1.0f;
            if (nativeCam != null && MobileSpeedCameras.projectNativeGeoToScreen(nativeCam, lat, lng, nativeXY)) {
                outXYP[0] = nativeXY[0];
                outXYP[1] = nativeXY[1];
                return true;
            }
            if (useHom && MobileSpeedCameras.projectHomography(homParams, lat, lng, nativeXY)) {
                outXYP[0] = nativeXY[0];
                outXYP[1] = nativeXY[1];
                return true;
            }
            if (useAffine) {
                double du = (lng + 180.0) / 360.0 - affineParams[2];
                if (du > 0.5) du -= 1.0; else if (du < -0.5) du += 1.0;
                double dv = mercY(lat) - affineParams[3];
                outXYP[0] = (float) (affineParams[0] + affineParams[4] * du + affineParams[5] * dv);
                outXYP[1] = (float) (affineParams[1] + affineParams[6] * du + affineParams[7] * dv);
                return true;
            }
            if (!useCtr && !useVpFallback) {
                return false;
            }
            double du = (lng + 180.0) / 360.0 - u0;
            if (du > 0.5) du -= 1.0;
            else if (du < -0.5) du += 1.0;
            double dx0 = du * worldPx;
            double dy0 = (mercY(lat) - v0) * worldPx;
            double gx = dx0 * cosT - dy0 * sinT;
            double gy = dx0 * sinT + dy0 * cosT;
            if (!hasTilt) {
                outXYP[0] = pivX + (float) gx;
                outXYP[1] = activePivY + (float) gy;
                outXYP[2] = 1.0f;
                return true;
            }
            double ty = -gy;
            double zCam = focalPx + ty * sinA;
            if (zCam <= focalPx * 0.14) {
                return false;
            }
            float scale = (float) (focalPx / zCam);
            outXYP[0] = pivX + (float) (gx * scale);
            outXYP[1] = activePivY - (float) (ty * cosA * scale);
            outXYP[2] = Math.max(minPersp, Math.min(maxPersp, scale));
            return true;
        }
    }

    private static void resolveMapSurfaceRect(ViewGroup decor, View targetView, Rect out) {
        int tw = targetView.getWidth();
        int th = targetView.getHeight();
        out.set(0, 0, tw, th);
        if (decor == null || tw <= 0 || th <= 0) return;
        int minW = Math.round(tw * 0.55f);
        int minH = Math.round(th * 0.40f);
        View best = cachedMapSurfaceRef.get();
        if (best == null || !best.isAttachedToWindow() || best.getVisibility() != View.VISIBLE
                || best.getWidth() < minW || best.getHeight() < minH || best.getRootView() != decor) {
            best = findPrimaryMapSurface(decor, minW, minH);
            cachedMapSurfaceRef = new WeakReference<>(best);
        }
        if (best != null && best.getWidth() > 0 && best.getHeight() > 0) {
            best.getLocationOnScreen(SURFACE_LOC_A);
            targetView.getLocationOnScreen(SURFACE_LOC_B);
            int l = SURFACE_LOC_A[0] - SURFACE_LOC_B[0];
            int t = SURFACE_LOC_A[1] - SURFACE_LOC_B[1];
            out.set(l, t, l + best.getWidth(), t + best.getHeight());
        }
    }

    private static View findPrimaryMapSurface(View v, int minW, int minH) {
        if (isOurOverlayView(v) || v.getVisibility() != View.VISIBLE) return null;
        if ((v instanceof SurfaceView || v instanceof TextureView)
                && v.getWidth() >= minW && v.getHeight() >= minH) {
            return v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            View best = null;
            long bestArea = 0L;
            for (int i = 0; i < g.getChildCount(); i++) {
                View cand = findPrimaryMapSurface(g.getChildAt(i), minW, minH);
                if (cand != null) {
                    long area = (long) cand.getWidth() * cand.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        best = cand;
                    }
                }
            }
            return best;
        }
        return null;
    }

    private static View findPrimaryMapSurfaceAny(View v) {
        if (v == null || isOurOverlayView(v)) return null;
        if (v instanceof SurfaceView || v instanceof TextureView) {
            return v;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            View best = null;
            long bestArea = -1L;
            for (int i = 0; i < g.getChildCount(); i++) {
                View cand = findPrimaryMapSurfaceAny(g.getChildAt(i));
                if (cand != null) {
                    long area = (long) cand.getWidth() * cand.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        best = cand;
                    }
                }
            }
            return best;
        }
        return null;
    }

    // ---- named runnables ---------------------------------------------------------------

    private static final class SyncRunnable implements Runnable {
        @Override public void run() { syncUiNow(); }
    }

    private static final class WakeMarkersRunnable implements Runnable {
        @Override public void run() {
            wakeMarkersPosted = false;
            NavRoadMarkersView v = navRoadMarkersView;
            if (v != null && v.isAttachedToWindow()) {
                v.wakeFromCameraActivity();
            }
        }
    }

    private static final class EnteredNavRunnable implements Runnable {
        @Override public void run() { onEnteredNavigation(); }
    }

    private static final class ExitedNavRunnable implements Runnable {
        @Override public void run() { onExitedNavigation(); }
    }

    private static final class ExitedDebugNavRunnable implements Runnable {
        @Override public void run() { onExitedDebugNavigation(); }
    }

    private static final class RedFlashRunnable implements Runnable {
        @Override public void run() { triggerRedFlash(); }
    }

    private static final class PlaceSheetSyncRunnable implements Runnable {
        @Override public void run() {
            try {
                Activity a = resolveMapsActivity();
                if (a != null && a.getWindow() != null && a.getWindow().getDecorView() instanceof ViewGroup) {
                    patchPlaceSheetCoordinateViews((ViewGroup) a.getWindow().getDecorView());
                }
            } catch (Throwable ignored) {}
        }
    }

    private static final class SpotlightExpireRunnable implements Runnable {
        @Override public void run() {
            if (!spotlightOpen) return;
            long now = SystemClock.elapsedRealtime();
            if (MobileSpeedCameras.isBusy()) {
                scheduleSpotlightExpire(350L);
                return;
            }
            if (now < pulseEndElapsed) {
                scheduleSpotlightExpire(pulseEndElapsed - now + 30L);
                return;
            }
            spotlightOpen = false;
            MobileSpeedCameras.invalidateAndRefreshMapPins();
            syncUiNow();
        }
    }

    private static final class PulseResetRunnable implements Runnable {
        @Override public void run() {
            syncUiNow();
            if (spotlightView != null) {
                spotlightView.resetPulse();
                spotlightView.startFrames();
            }
            if (navRoadMarkersView != null) {
                navRoadMarkersView.forceRefreshNow();
            }
            if (fabView != null) {
                fabView.syncAnimation();
            }
        }
    }

    private static final class WatcherWakeRunnable implements Runnable {
        @Override public void run() {
            if (!MobileSpeedCameras.hasFreshWatcherWake()) return;
            Activity a = resolveMapsActivity();
            if (a != null) {
                applyWatcherWakeWindow(a);
            }
            long now = SystemClock.elapsedRealtime();
            redFlashStartElapsed = now;
            syncUiNow();
            if (spotlightView != null) {
                spotlightView.startFrames();
            }
            if (navRoadMarkersView != null) {
                navRoadMarkersView.forceRefreshNow();
            }
        }
    }

    private static final class ClearWakeFlagsRunnable implements Runnable {
        @Override public void run() {
            Activity a = resolveMapsActivity();
            if (a != null) {
                clearWatcherWakeWindow(a);
            }
        }
    }

    private static final class NavUpdateRunnable implements Runnable {
        private final MobileSpeedCameras.MobileCamera cam;
        private final double distM;
        private final boolean onRoute, passed;

        NavUpdateRunnable(MobileSpeedCameras.MobileCamera cam, double distM, boolean onRoute, boolean passed) {
            this.cam = cam;
            this.distM = distM;
            this.onRoute = onRoute;
            this.passed = passed;
        }

        @Override public void run() {
            showOrUpdateNavAlert(cam, distM, onRoute, passed);
        }
    }

    private static final class NavClearRunnable implements Runnable {
        @Override public void run() { clearNavAlertOnMain(); }
    }

    private static final class DebugNavActionListener implements View.OnClickListener {
        static final int ACT_RESTART = 1;
        static final int ACT_PAUSE = 2;
        static final int ACT_SCENARIO = 3;
        static final int ACT_SLOWER = 4;
        static final int ACT_FASTER = 5;
        static final int ACT_EXIT = 6;
        private final int action;

        DebugNavActionListener(int action) {
            this.action = action;
        }

        @Override public void onClick(View v) {
            switch (action) {
                case ACT_RESTART:
                    MobileSpeedCameras.restartDebugNav();
                    break;
                case ACT_PAUSE:
                    MobileSpeedCameras.toggleDebugNavPause();
                    break;
                case ACT_SCENARIO:
                    MobileSpeedCameras.cycleDebugNavScenario();
                    break;
                case ACT_SLOWER:
                    MobileSpeedCameras.adjustDebugNavSpeed(-20f);
                    break;
                case ACT_FASTER:
                    MobileSpeedCameras.adjustDebugNavSpeed(20f);
                    break;
                case ACT_EXIT:
                    MobileSpeedCameras.stopDebugNav();
                    break;
            }
            if (debugNavBarView != null) debugNavBarView.syncLabel();
            if (debugSimRoadView != null) debugSimRoadView.invalidate();
            if (navRailView != null) navRailView.invalidate();
            if (navAlertView != null) navAlertView.invalidate();
            if (debugHudView != null) debugHudView.invalidate();
        }
    }

    private static final class UiTicker implements Runnable {
        @Override public void run() {
            boolean inMinMode = PowerSaving.isMinModeActive();
            // Resilient watchdog: never terminate active navigation during MinMode, pauses, recentering, or route overview
            // as long as Maps' nav camera controller or nav UI container is still alive.
            if (MobileSpeedCameras.isNavigating()
                    && !inMinMode
                    && (Shapes.navCamAt == 0L || (SystemClock.uptimeMillis() - Shapes.navCamAt) > 120_000L)
                    && Shapes.navShared() == null) {
                ViewGroup activeDecor = Shapes.pickDecor(Shapes.rootViews());
                if (activeDecor == null
                        || (Shapes.findNavContainer(activeDecor) == null
                            && Shapes.findSpeedBadge(activeDecor) == null
                            && Shapes.navTiles == null)) {
                    MobileSpeedCameras.navigating(false);
                }
            }
            syncUiNow();
            boolean screenOn = MobileSpeedCameras.isScreenInteractiveNow();
            boolean active = anyTrapFeatureActive()
                    && (inMinMode
                        || (screenOn && (resolveMapsActivity() != null || MobileSpeedCameras.isNavOrDebugActive() || MobileSpeedCameras.isAppForeground())));
            if (!active) {
                tickerRunning = false;
                if (navRoadMarkersView != null && !screenOn && !inMinMode) {
                    navRoadMarkersView.stopFrames();
                }
                return;
            }
            boolean saver = MobileSpeedCameras.BATTERY_SAVER;
            long delay = inMinMode
                    ? 1_000L
                    : (MobileSpeedCameras.isDebugNavActive()
                        ? 180L
                        : (MobileSpeedCameras.isNavigating()
                            ? (saver ? 850L : 550L)
                            : (MobileSpeedCameras.DEBUG_HUD ? 260L : (saver ? 1_100L : 750L))));
            MAIN.postDelayed(this, delay);
        }
    }

    // ---- 1. Dedicated Main-Map Radar Floating Action Button ----------------------------

    private static final class RadarFabView extends View implements Choreographer.FrameCallback {
        private static final float BTN_FACE_DP = 46f;
        final int boxPx;
        final boolean builtDark;
        final boolean builtRect;
        private final float d;
        private final RadarFabDrawable icon;
        private final int touchSlop;
        int lastDecorW, lastDecorH;
        boolean dragging;
        private boolean frameLoop;
        private float downRawX, downRawY;
        private int startLeft, startTop;
        private long downAtMs;
        private long tapBounceElapsed;
        private int lastDrawnStateHash = Integer.MIN_VALUE;

        RadarFabView(Context ctx, boolean dark, boolean rect) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            this.builtDark = dark;
            this.builtRect = rect;
            this.boxPx = Math.round((BTN_FACE_DP + 2f * Shapes.GLOW_DP) * d);
            this.touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();

            int surface = dark ? (Shapes.BLACK ? 0xFF000000 : 0xFF1E1F20) : 0xFFFFFFFF;
            Drawable fab = Shapes.fabBackground(ctx, surface, dark);
            if (fab != null) {
                setBackground(fab);
                setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            } else {
                GradientDrawable gd = new GradientDrawable();
                gd.setShape(GradientDrawable.RECTANGLE);
                gd.setColor(surface);
                gd.setCornerRadius(rect ? Shapes.r() : boxPx / 2f);
                setBackground(gd);
                setElevation(6f * d);
            }
            this.icon = new RadarFabDrawable(d, dark);
            setContentDescription("Toggle Watcher mode and scan speed traps");
        }

        void syncAnimation() {
            long now = SystemClock.elapsedRealtime();
            boolean busy = MobileSpeedCameras.isBusy();
            boolean armed = MobileSpeedCameras.WATCHER;
            boolean wantAnim = busy
                    || spotlightOpen
                    || now < pulseEndElapsed
                    || (now - tapBounceElapsed) < 340L;
            if (wantAnim && !frameLoop) {
                frameLoop = true;
                Choreographer.getInstance().postFrameCallback(this);
            }
            int stateHash = (armed ? 1 : 0) | (busy ? 2 : 0) | (spotlightOpen ? 4 : 0) | (now < pulseEndElapsed ? 8 : 0);
            if (wantAnim || stateHash != lastDrawnStateHash) {
                lastDrawnStateHash = stateHash;
                invalidate();
            }
        }

        void stopFrames() {
            frameLoop = false;
            try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!frameLoop || !isAttachedToWindow()) {
                frameLoop = false;
                return;
            }
            long now = SystemClock.elapsedRealtime();
            long bounceAge = now - tapBounceElapsed;
            if (!dragging) {
                if (bounceAge >= 0L && bounceAge < 320L) {
                    float t = bounceAge / 320f;
                    float s = 1f + 0.11f * (float) Math.sin(t * Math.PI * 1.5f) * (1f - t);
                    setScaleX(s);
                    setScaleY(s);
                } else if (getScaleX() != 1f) {
                    setScaleX(1f);
                    setScaleY(1f);
                }
            }
            invalidate();
            boolean keepGoing = MobileSpeedCameras.isBusy()
                    || spotlightOpen
                    || now < pulseEndElapsed
                    || (bounceAge >= 0L && bounceAge < 340L);
            if (keepGoing) {
                Choreographer.getInstance().postFrameCallback(this);
            } else {
                frameLoop = false;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            icon.setBounds(0, 0, getWidth(), getHeight());
            icon.draw(canvas);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            ViewParent p = getParent();
            if (!(p instanceof ViewGroup)) return false;
            ViewGroup decor = (ViewGroup) p;
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();

            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downRawX = e.getRawX();
                    downRawY = e.getRawY();
                    startLeft = lp.leftMargin;
                    startTop = lp.topMargin;
                    downAtMs = SystemClock.uptimeMillis();
                    dragging = false;
                    if (MobileSpeedCameras.BATTERY_SAVER) {
                        setScaleX(0.92f);
                        setScaleY(0.92f);
                    } else {
                        animate().cancel();
                        animate().scaleX(0.92f).scaleY(0.92f).setDuration(80L).setInterpolator(DECEL_INTERP).start();
                    }
                    return true;

                case MotionEvent.ACTION_MOVE: {
                    float dx = e.getRawX() - downRawX;
                    float dy = e.getRawY() - downRawY;
                    if (!dragging && (Math.hypot(dx, dy) > touchSlop * 1.4f
                            && (SystemClock.uptimeMillis() - downAtMs) >= 220L
                            || Math.hypot(dx, dy) > touchSlop * 2.8f)) {
                        dragging = true;
                        if (MobileSpeedCameras.BATTERY_SAVER) {
                            setScaleX(1.04f);
                            setScaleY(1.04f);
                        } else {
                            animate().cancel();
                            animate().scaleX(1.04f).scaleY(1.04f).setDuration(90L).setInterpolator(DECEL_INTERP).start();
                        }
                    }
                    if (dragging) {
                        int pad = Math.round(Shapes.GLOW_DP * d);
                        int[] in = safeInsets(decor);
                        int minL = in[0] - pad;
                        int maxL = Math.max(minL, decor.getWidth() - in[2] - boxPx + pad);
                        int minT = in[1] + Math.round(52f * d) - pad;
                        int maxT = Math.max(minT, decor.getHeight() - in[3] - Math.round(68f * d) - boxPx + pad);
                        lp.leftMargin = Math.max(minL, Math.min(maxL, Math.round(startLeft + dx)));
                        lp.topMargin = Math.max(minT, Math.min(maxT, Math.round(startTop + dy)));
                        setLayoutParams(lp);
                    }
                    return true;
                }

                case MotionEvent.ACTION_UP:
                    animate().cancel();
                    if (dragging) {
                        dragging = false;
                        if (MobileSpeedCameras.BATTERY_SAVER) {
                            setScaleX(1f);
                            setScaleY(1f);
                        } else {
                            animate().scaleX(1f).scaleY(1f).setDuration(110L).setInterpolator(DECEL_INTERP).start();
                        }
                        float fx = decor.getWidth() > boxPx ? (float) lp.leftMargin / (decor.getWidth() - boxPx) : 0f;
                        float fy = decor.getHeight() > boxPx ? (float) lp.topMargin / (decor.getHeight() - boxPx) : 0f;
                        getContext().getSharedPreferences(Shapes.PREFS, Context.MODE_PRIVATE)
                                .edit()
                                .putFloat(KEY_BTN_X_FRAC, Math.max(0f, Math.min(1f, fx)))
                                .putFloat(KEY_BTN_Y_FRAC, Math.max(0f, Math.min(1f, fy)))
                                .apply();
                    } else {
                        setScaleX(1f);
                        setScaleY(1f);
                        tapBounceElapsed = SystemClock.elapsedRealtime();
                        onRadarFabTapped();
                        syncAnimation();
                    }
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    if (MobileSpeedCameras.BATTERY_SAVER) {
                        setScaleX(1f);
                        setScaleY(1f);
                    } else {
                        animate().cancel();
                        animate().scaleX(1f).scaleY(1f).setDuration(100L).setInterpolator(DECEL_INTERP).start();
                    }
                    return true;
            }
            return super.onTouchEvent(e);
        }
    }

    private static final class RadarFabDrawable extends Drawable {
        private final Paint tintFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sector = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sweep = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private final float d;
        private final boolean dark;

        RadarFabDrawable(float density, boolean dark) {
            this.d = density;
            this.dark = dark;
            tintFill.setStyle(Paint.Style.FILL);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeCap(Paint.Cap.ROUND);
            sector.setStyle(Paint.Style.FILL);
            sweep.setStyle(Paint.Style.STROKE);
            sweep.setStrokeCap(Paint.Cap.ROUND);
            sweep.setStrokeWidth(2.0f * d);
            dot.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            long now = SystemClock.elapsedRealtime();
            boolean watcherArmed = MobileSpeedCameras.ON && MobileSpeedCameras.WATCHER;
            boolean pulsing = spotlightOpen && now < pulseEndElapsed;
            boolean scanning = MobileSpeedCameras.isBusy() || (now - scanStartedElapsed) < 1_050L;
            boolean activeScan = pulsing || scanning;

            int googleRed = dark ? 0xFFF28B82 : 0xFFD93025;
            int googleGreen = dark ? 0xFF81C995 : 0xFF1E8E3E;
            int idleInk = dark ? 0xFFE3E3E3 : 0xFF3C4043;

            // Subtle tonal fill inside the FAB face when Watcher is armed or scanning
            if (activeScan || watcherArmed) {
                float faceR = 17.5f * d;
                tintFill.setColor(activeScan
                        ? (dark ? 0x26F28B82 : 0x18D93025)
                        : (dark ? 0x2481C995 : 0x181E8E3E));
                if (Shapes.RECT) {
                    float cr = Math.min(Shapes.r(), faceR);
                    oval.set(cx - faceR, cy - faceR, cx + faceR, cy + faceR);
                    c.drawRoundRect(oval, cr, cr, tintFill);
                } else {
                    c.drawCircle(cx, cy, faceR, tintFill);
                }
            }

            int primary = activeScan ? googleRed : (watcherArmed ? googleGreen : idleInk);
            int secondary = activeScan
                    ? (dark ? 0xB8F28B82 : 0xB8D93025)
                    : (watcherArmed ? (dark ? 0xB881C995 : 0xB81E8E3E) : (dark ? 0x8CE3E3E3 : 0x805F6368));
            int centerDot = activeScan ? googleRed : (watcherArmed ? googleGreen : (dark ? 0xFFF28B82 : 0xFFD93025));

            float rOuter = 10.6f * d;
            float angleDeg = activeScan
                    ? ((SystemClock.uptimeMillis() % 1_050L) / 1_050f) * 360f - 90f
                    : -45f;

            // Soft trailing radar wedge while actively scanning
            if (activeScan) {
                oval.set(cx - rOuter, cy - rOuter, cx + rOuter, cy + rOuter);
                sector.setColor(dark ? 0x2DF28B82 : 0x24D93025);
                c.drawArc(oval, angleDeg - 72f, 72f, true, sector);
            }

            ring.setStrokeWidth(2.0f * d);
            ring.setColor(primary);
            oval.set(cx - rOuter, cy - rOuter, cx + rOuter, cy + rOuter);
            c.drawArc(oval, 18f, 304f, false, ring);

            float rInner = 6.0f * d;
            ring.setStrokeWidth(1.65f * d);
            ring.setColor(secondary);
            oval.set(cx - rInner, cy - rInner, cx + rInner, cy + rInner);
            c.drawArc(oval, -46f, 232f, false, ring);

            double rad = Math.toRadians(angleDeg);
            float sx = cx + (rOuter - 0.6f * d) * (float) Math.cos(rad);
            float sy = cy + (rOuter - 0.6f * d) * (float) Math.sin(rad);
            sweep.setColor(primary);
            c.drawLine(cx, cy, sx, sy, sweep);

            dot.setColor(centerDot);
            c.drawCircle(cx, cy, watcherArmed ? 2.6f * d : 2.2f * d, dot);
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // ---- 2. Refined Sonar Ripple & Exact-On-Icon Pulse Overlay -------------------------

    private static final class MapSpotlightView extends View implements Choreographer.FrameCallback {
        private static final long BTN_HALO_MS = 680L;
        private static final long ICON_PULSE_MS = 2_400L;
        private static final long WAVE_PERIOD_MS = 1_300L;

        private final float d;
        private final Paint btnHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sonarFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sonarWavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint anchorGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RadialGradient iconGlowGradient;
        private final RadialGradient sonarFillGradient;
        private final Matrix shaderMatrix = new Matrix();

        private final Rect mapRect = new Rect();
        private final ScreenProjector projector = new ScreenProjector();
        private final float[] screenXYP = new float[3];

        private boolean running;

        MapSpotlightView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;

            iconGlowGradient = new RadialGradient(
                    0f, 0f, 100f,
                    new int[]{0x96D93025, 0x52EA4335, 0x1AEA4335, 0x00D93025},
                    new float[]{0.0f, 0.38f, 0.72f, 1.0f},
                    Shader.TileMode.CLAMP);
            iconGlowPaint.setStyle(Paint.Style.FILL);
            iconGlowPaint.setShader(iconGlowGradient);

            sonarFillGradient = new RadialGradient(
                    0f, 0f, 100f,
                    new int[]{0x00D93025, 0x0AD93025, 0x24EA4335, 0x00D93025},
                    new float[]{0.0f, 0.68f, 0.94f, 1.0f},
                    Shader.TileMode.CLAMP);
            sonarFillPaint.setStyle(Paint.Style.FILL);
            sonarFillPaint.setShader(sonarFillGradient);

            sonarWavePaint.setStyle(Paint.Style.STROKE);
            btnHaloPaint.setStyle(Paint.Style.STROKE);
            iconRimPaint.setStyle(Paint.Style.STROKE);
            iconPulsePaint.setStyle(Paint.Style.STROKE);
            anchorGlowPaint.setStyle(Paint.Style.FILL);
        }

        void resetPulse() {
            invalidate();
        }

        void startFrames() {
            if (running) return;
            running = true;
            Choreographer.getInstance().postFrameCallback(this);
        }

        void stopFrames() {
            running = false;
            try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            long now = SystemClock.elapsedRealtime();
            boolean watcherActive = MobileSpeedCameras.hasFreshWatcherWake()
                    && (now - MobileSpeedCameras.watcherWakeElapsed()) < WATCHER_GLOW_DURATION_MS;
            boolean scanActive = spotlightOpen && (now < pulseEndElapsed || MobileSpeedCameras.isBusy());
            if (!running || !isAttachedToWindow() || (!scanActive && !watcherActive)) {
                running = false;
                if (!scanActive && !watcherActive) {
                    detachView(this);
                    if (spotlightView == this) spotlightView = null;
                }
                return;
            }
            invalidate();
            Choreographer.getInstance().postFrameCallback(this);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            return false;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            ViewGroup decor = getParent() instanceof ViewGroup ? (ViewGroup) getParent() : null;
            MobileSpeedCameras.MapViewport vp = MobileSpeedCameras.readMapViewportOnly(decor);
            if (vp == null) {
                vp = MobileSpeedCameras.readMapViewport(decor);
            }
            resolveMapSurfaceRect(decor, this, mapRect);

            long now = SystemClock.elapsedRealtime();
            boolean watcherActive = MobileSpeedCameras.hasFreshWatcherWake()
                    && (now - MobileSpeedCameras.watcherWakeElapsed()) < WATCHER_GLOW_DURATION_MS;
            MobileSpeedCameras.MobileCamera wakeCam = watcherActive ? MobileSpeedCameras.activeWatcherWakeCam() : null;

            float origX = (fabView != null && fabView.getVisibility() == View.VISIBLE)
                    ? (fabView.getLeft() + fabView.getWidth() * 0.5f)
                    : mapRect.exactCenterX();
            float origY = (fabView != null && fabView.getVisibility() == View.VISIBLE)
                    ? (fabView.getTop() + fabView.getHeight() * 0.5f)
                    : mapRect.exactCenterY();
            float maxDiag = (float) Math.hypot(mapRect.width(), mapRect.height());

            boolean inScanAnim = spotlightOpen && pulseStartElapsed > 0L;
            if (inScanAnim) {
                // 1) Tactile Material ripple ring expanding from the radar FAB
                if (fabView != null && fabView.getVisibility() == View.VISIBLE) {
                    long btnAge = now - pulseStartElapsed;
                    if (btnAge >= 0L && btnAge < BTN_HALO_MS) {
                        float bt = btnAge / (float) BTN_HALO_MS;
                        float bEase = 1f - (1f - bt) * (1f - bt) * (1f - bt);
                        float br = (20f + bEase * 28f) * d;
                        int ba = Math.round((1f - bt) * 140f);
                        btnHaloPaint.setStrokeWidth((1.8f - 0.8f * bt) * d);
                        btnHaloPaint.setColor((ba << 24) | 0x00D93025);
                        canvas.drawCircle(origX, origY, br, btnHaloPaint);
                    }
                }

                // 2) Silky dual radial sonar ripples emanating cleanly from the radar button
                long scanElapsedBase = scanStartedElapsed > 0L ? scanStartedElapsed : pulseStartElapsed;
                long scanAge = Math.max(0L, now - scanElapsedBase);
                long totalScanWindow = Math.max(1_800L, pulseEndElapsed - scanElapsedBase);
                if ((scanAge < totalScanWindow || MobileSpeedCameras.isBusy()) && mapRect.height() > 16) {
                    float overallEnv = 1f;
                    if (!MobileSpeedCameras.isBusy() && scanAge > totalScanWindow - 460L) {
                        overallEnv = Math.max(0f, (totalScanWindow - scanAge) / 460f);
                    }
                    float maxR = Math.min(maxDiag * 0.68f, 320f * d);
                    canvas.save();
                    canvas.clipRect(mapRect);
                    for (int waveIdx = 0; waveIdx < 2; waveIdx++) {
                        long offsetMs = waveIdx == 0 ? 0L : (WAVE_PERIOD_MS / 2L);
                        if (scanAge < offsetMs) continue;
                        float wt = ((scanAge - offsetMs) % WAVE_PERIOD_MS) / (float) WAVE_PERIOD_MS;
                        float wEase = 1f - (1f - wt) * (1f - wt) * (1f - wt);
                        float wr = 24f * d + wEase * maxR;
                        float fade = overallEnv * (1f - wt) * (waveIdx == 0 ? 1.0f : 0.72f);
                        if (fade <= 0.02f) continue;

                        if (waveIdx == 0) {
                            float sScale = Math.max(0.1f, wr / 100f);
                            shaderMatrix.setScale(sScale, sScale);
                            shaderMatrix.postTranslate(origX, origY);
                            sonarFillGradient.setLocalMatrix(shaderMatrix);
                            sonarFillPaint.setAlpha(Math.round(fade * 180f));
                            canvas.drawCircle(origX, origY, wr, sonarFillPaint);
                        }

                        int ringA = Math.round(fade * 110f);
                        if (ringA > 3) {
                            sonarWavePaint.setStrokeWidth((1.6f - 0.7f * wt) * d);
                            sonarWavePaint.setColor((ringA << 24) | 0x00EA4335);
                            canvas.drawCircle(origX, origY, wr, sonarWavePaint);
                        }
                    }
                    canvas.restore();
                }
            }

            if (vp == null) return;

            List<MobileSpeedCameras.MobileCamera> baseCams = spotlightOpen
                    ? MobileSpeedCameras.spotlightCameras(vp)
                    : Collections.emptyList();
            List<MobileSpeedCameras.MobileCamera> drawCams = baseCams;
            if (wakeCam != null) {
                boolean present = false;
                for (int i = 0; i < baseCams.size(); i++) {
                    if (wakeCam.id.equals(baseCams.get(i).id)) {
                        present = true;
                        break;
                    }
                }
                if (!present) {
                    drawCams = new ArrayList<>(baseCams.size() + 1);
                    drawCams.add(wakeCam);
                    drawCams.addAll(baseCams);
                }
            }
            if (drawCams.isEmpty()) return;

            boolean navFallback = vp.tilt >= 1.5f && MobileSpeedCameras.isNavOrDebugActive();
            projector.prepare(vp, mapRect, d, navFallback, 0.75f, 1.20f);
            float margin = 36f * d;
            long revealBase = scanRevealElapsed > 0L ? scanRevealElapsed : pulseStartElapsed;
            long scanBaseElapsed = inScanAnim ? Math.max(pulseStartElapsed, revealBase) : MobileSpeedCameras.watcherWakeElapsed();

            int drawn = 0;
            for (int i = 0; i < drawCams.size() && drawn < 48; i++) {
                MobileSpeedCameras.MobileCamera cam = drawCams.get(i);
                if (!projector.project(cam.lat, cam.lng, screenXYP)) continue;
                float sx = screenXYP[0];
                float sy = screenXYP[1];
                float persp = screenXYP[2];

                if (sx < mapRect.left - margin || sx > mapRect.right + margin
                        || sy < mapRect.top - margin || sy > mapRect.bottom + margin) {
                    continue;
                }

                boolean isWakeTarget = wakeCam != null && wakeCam.id.equals(cam.id);
                float baseR = roadPinBaseRadiusDp(isWakeTarget, false);
                float ix = sx;
                float iy = sy - roadPinHeadOffsetDp(isWakeTarget, false) * d * persp;

                float breathPhase;
                float ringPhase;
                float envAlpha;
                if (isWakeTarget) {
                    long ageW = Math.max(0L, now - MobileSpeedCameras.watcherWakeElapsed());
                    float fadeIn = (float) Math.sin(Math.min(1f, ageW / 240f) * (Math.PI * 0.5));
                    float fadeOut = ageW > (WATCHER_GLOW_DURATION_MS - 1_200L)
                            ? Math.max(0f, (WATCHER_GLOW_DURATION_MS - ageW) / 1_200f)
                            : 1f;
                    envAlpha = fadeIn * fadeOut;
                    breathPhase = (ageW % 1_350L) / 1_350f;
                    ringPhase = (ageW % 1_250L) / 1_250f;
                } else {
                    if (!inScanAnim) continue;
                    float distFromOrig = (float) Math.hypot(ix - origX, iy - origY);
                    float normDist = Math.max(0f, Math.min(1f, distFromOrig / Math.max(1f, maxDiag * 0.65f)));
                    long staggerMs = Math.min(360L, Math.round(normDist * 360f));
                    long iconAge = now - (scanBaseElapsed + staggerMs);
                    if (iconAge < 0L || iconAge >= ICON_PULSE_MS) continue;
                    float totalT = iconAge / (float) ICON_PULSE_MS;
                    float fadeIn = (float) Math.sin(Math.min(1f, iconAge / 220f) * (Math.PI * 0.5));
                    float fadeOut = (float) Math.pow(Math.max(0f, 1f - totalT), 1.25);
                    envAlpha = fadeIn * fadeOut;
                    breathPhase = (iconAge % 1_050L) / 1_050f;
                    ringPhase = (iconAge % 1_000L) / 1_000f;
                }

                if (envAlpha <= 0.02f) continue;
                drawn++;

                // Tiny grounded anchor dot at exact coordinate tip
                int tipA = Math.round(envAlpha * 115f);
                anchorGlowPaint.setColor((tipA << 24) | 0x00D93025);
                canvas.drawCircle(sx, sy, 2.0f * d * persp, anchorGlowPaint);

                // Soft radial halo breathing cleanly behind the pin head
                float breathWave = 0.5f - 0.5f * (float) Math.cos(breathPhase * Math.PI * 2.0);
                float glowR = ((isWakeTarget ? 22f : 18.5f) + 3.8f * breathWave) * d * persp;
                float gScale = Math.max(0.1f, glowR / 100f);
                shaderMatrix.setScale(gScale, gScale);
                shaderMatrix.postTranslate(ix, iy);
                iconGlowGradient.setLocalMatrix(shaderMatrix);
                iconGlowPaint.setAlpha(Math.round(envAlpha * (isWakeTarget ? 215f : 175f)));
                canvas.drawCircle(ix, iy, glowR, iconGlowPaint);

                // Crisp rim highlight concentric with the speed-limit roundel
                int rimA = Math.round(envAlpha * (105f + 85f * breathWave));
                iconRimPaint.setStrokeWidth(1.4f * d * persp);
                iconRimPaint.setColor((rimA << 24) | 0x00EA4335);
                canvas.drawCircle(ix, iy, (baseR + 0.8f) * d * persp, iconRimPaint);

                // Dual staggered cubic-out pulse rings
                float pulseStartDp = baseR + 0.4f;
                float ease1 = 1f - (1f - ringPhase) * (1f - ringPhase) * (1f - ringPhase);
                float pulseR1 = (pulseStartDp + ease1 * (isWakeTarget ? 15.5f : 12.5f)) * d * persp;
                int pulseA1 = Math.round(envAlpha * (1f - ringPhase) * (isWakeTarget ? 180f : 145f));
                if (pulseA1 > 3) {
                    iconPulsePaint.setStrokeWidth((1.65f - 0.85f * ringPhase) * d * persp);
                    iconPulsePaint.setColor((pulseA1 << 24) | 0x00D93025);
                    canvas.drawCircle(ix, iy, pulseR1, iconPulsePaint);
                }

                float phase2 = ringPhase + 0.5f;
                if (phase2 >= 1f) phase2 -= 1f;
                float ease2 = 1f - (1f - phase2) * (1f - phase2) * (1f - phase2);
                float pulseR2 = (pulseStartDp + ease2 * (isWakeTarget ? 15.5f : 12.5f)) * d * persp;
                int pulseA2 = Math.round(envAlpha * (1f - phase2) * (isWakeTarget ? 125f : 100f));
                if (pulseA2 > 3) {
                    iconPulsePaint.setStrokeWidth((1.35f - 0.7f * phase2) * d * persp);
                    iconPulsePaint.setColor((pulseA2 << 24) | 0x00EA4335);
                    canvas.drawCircle(ix, iy, pulseR2, iconPulsePaint);
                }
            }
        }
    }

    // ---- 2b. Reliable Route-Locked Navigation Road Markers Overlay --------------------

    private static final class NavRoadMarkersView extends View implements Choreographer.FrameCallback {
        private static final long REFRESH_MARKERS_MS = 260L;

        private final float d;
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint auraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint targetRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stemPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint anchorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeRing = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint distPillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint distPillStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint distPillText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint edgeArrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outerRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint clusterFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint clusterText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint.FontMetrics fm = new Paint.FontMetrics();
        private final Path edgeArrowPath = new Path();
        private final RectF distPillRect = new RectF();
        private final RectF clusterRect = new RectF();

        private static final int MAX_SLOTS = 64;
        private final int[] slotIdx = new int[MAX_SLOTS];
        private final float[] slotSx = new float[MAX_SLOTS];
        private final float[] slotSy = new float[MAX_SLOTS];
        private final float[] slotBx = new float[MAX_SLOTS];
        private final float[] slotBy = new float[MAX_SLOTS];
        private final float[] slotR = new float[MAX_SLOTS];
        private final float[] slotPersp = new float[MAX_SLOTS];
        private final int[] slotExtra = new int[MAX_SLOTS];

        private final Rect mapRect = new Rect();
        private final ScreenProjector projector = new ScreenProjector();
        private final float[] screenXYP = new float[3];

        private List<MobileSpeedCameras.NavRoadMarker> cachedMarkers = Collections.emptyList();
        private long lastRefreshMs;
        private int emptyStreak;
        private boolean running;

        NavRoadMarkersView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;

            shadowPaint.setStyle(Paint.Style.FILL);
            shadowPaint.setColor(0x2E000000);

            auraPaint.setStyle(Paint.Style.FILL);

            targetRingPaint.setStyle(Paint.Style.STROKE);

            stemPaint.setStyle(Paint.Style.STROKE);
            stemPaint.setStrokeCap(Paint.Cap.ROUND);
            stemPaint.setColor(0xCC3C4043);

            anchorPaint.setStyle(Paint.Style.FILL);

            badgeFill.setStyle(Paint.Style.FILL);
            badgeFill.setColor(0xFFFFFFFF);

            badgeRing.setStyle(Paint.Style.STROKE);

            badgeText.setColor(0xFF1F1F1F);
            badgeText.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            badgeText.setTextAlign(Paint.Align.CENTER);

            distPillBg.setStyle(Paint.Style.FILL);

            distPillStroke.setStyle(Paint.Style.STROKE);
            distPillStroke.setStrokeWidth(1.0f * d);

            distPillText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            distPillText.setTextSize(10.0f * d);
            distPillText.setTextAlign(Paint.Align.CENTER);

            edgeArrowPaint.setStyle(Paint.Style.FILL);

            outerRimPaint.setStyle(Paint.Style.STROKE);
            outerRimPaint.setStrokeWidth(0.85f * d);

            clusterFill.setStyle(Paint.Style.FILL);
            clusterText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            clusterText.setTextAlign(Paint.Align.CENTER);
        }

        private boolean isModeActive() {
            if (!MobileSpeedCameras.ON || MobileSpeedCameras.isDebugNavActive()
                    || !MobileSpeedCameras.useOverlayMarkers() || Steer.isPublicTransportSuppressed()) return false;
            if (MobileSpeedCameras.isNavigating()) return MobileSpeedCameras.NAV;
            return MobileSpeedCameras.WATCHER
                    || MobileSpeedCameras.MAP
                    || (Steer.sessionOpen() && MobileSpeedCameras.NAV)
                    || MobileSpeedCameras.activeWatcherWakeCam() != null
                    || !MobileSpeedCameras.activeMapCameras().isEmpty();
        }

        private static final long IDLE_PAUSE_MS = 420L;
        private int bottomSheetTopY = -1;
        private int topChromeBottomY = -1;
        private double lastDrawLat = Double.NaN, lastDrawLng = Double.NaN;
        private float lastDrawZoom = Float.NaN, lastDrawBearing = Float.NaN, lastDrawTilt = Float.NaN;
        private int lastDrawSheetY = -1;
        private int lastDrawTopChromeY = -1;
        private int lastDrawCount = -1;
        private int lastDrawMarkerSize = -1;
        private String lastDrawPrimaryId = "";
        private long lastVisualDirtyElapsed = 0L;
        private long lastFrameDrawElapsed = 0L;
        private boolean hasPrimaryAlert = false;
        private boolean minModeTickPosted = false;
        private final MinModeMarkerTickRunnable minModeTick = new MinModeMarkerTickRunnable(this);

        private static final class MinModeMarkerTickRunnable implements Runnable {
            private final WeakReference<NavRoadMarkersView> ref;

            MinModeMarkerTickRunnable(NavRoadMarkersView v) {
                this.ref = new WeakReference<>(v);
            }

            @Override public void run() {
                NavRoadMarkersView v = ref.get();
                if (v == null) return;
                v.minModeTickPosted = false;
                if (!v.isAttachedToWindow() || !v.isModeActive() || !PowerSaving.isMinModeActive()) return;
                v.refreshMarkersIfDue(SystemClock.elapsedRealtime());
                v.invalidate();
                v.scheduleMinModeTick();
            }
        }

        private void scheduleMinModeTick() {
            if (!minModeTickPosted) {
                minModeTickPosted = true;
                postDelayed(minModeTick, 1_000L);
            }
        }

        private void cancelMinModeTick() {
            if (minModeTickPosted) {
                minModeTickPosted = false;
                removeCallbacks(minModeTick);
            }
        }

        private ViewGroup resolveHostDecor() {
            View root = getRootView();
            if (root instanceof ViewGroup) return (ViewGroup) root;
            return getParent() instanceof ViewGroup ? (ViewGroup) getParent() : null;
        }

        void setBottomSheetTopY(int topY) {
            if (this.bottomSheetTopY != topY) {
                this.bottomSheetTopY = topY;
            }
        }

        void setTopChromeBottomY(int botY) {
            if (this.topChromeBottomY != botY) {
                this.topChromeBottomY = botY;
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            lastAppliedMarkerClipH = Integer.MIN_VALUE;
            lastAppliedMarkerClipTop = Integer.MIN_VALUE;
            if (!PowerSaving.isMinModeActive() && w > 0 && h > 0
                    && (liveSheetTopScreenY >= 0 || liveTopChromeBottomScreenY >= 0)) {
                getLocationOnScreen(SHEET_TARGET_LOC);
                int targetTop = SHEET_TARGET_LOC[1];
                int clipTop = liveTopChromeBottomScreenY >= 0
                        ? Math.max(0, Math.min(h, liveTopChromeBottomScreenY - targetTop))
                        : 0;
                int clipH = liveSheetTopScreenY >= 0
                        ? Math.max(0, Math.min(h, liveSheetTopScreenY - targetTop))
                        : h;
                if (clipH <= clipTop) {
                    clipTop = 0;
                    clipH = 0;
                }
                lastAppliedMarkerClipTop = clipTop;
                lastAppliedMarkerClipH = clipH;
                SHEET_CLIP_RECT.set(0, clipTop, w, clipH);
                setClipBounds(SHEET_CLIP_RECT);
            }
        }

        private List<MobileSpeedCameras.NavRoadMarker> queryMarkersNow() {
            ViewGroup decor = resolveHostDecor();
            MobileSpeedCameras.MapViewport vp = MobileSpeedCameras.readMapViewportOnly(decor);
            if (vp == null) vp = MobileSpeedCameras.readMapViewport(decor);
            if (MobileSpeedCameras.isNavigating()) {
                return MobileSpeedCameras.navVisibleRoadMarkers(vp, 48);
            }
            return MobileSpeedCameras.mainMapVisibleRoadMarkers(vp, 64);
        }

        private boolean refreshMarkersIfDue(long now) {
            long minInterval = PowerSaving.isMinModeActive() ? 900L : REFRESH_MARKERS_MS;
            if ((now - lastRefreshMs) < minInterval) return false;
            lastRefreshMs = now;
            List<MobileSpeedCameras.NavRoadMarker> fresh = queryMarkersNow();
            if (!fresh.isEmpty()) {
                cachedMarkers = fresh;
                emptyStreak = 0;
            } else {
                emptyStreak++;
                int clearAfter = MobileSpeedCameras.isNavigating() ? 3 : 4;
                if (emptyStreak >= clearAfter) {
                    cachedMarkers = fresh;
                }
            }
            updateMarkerChangeMeta(cachedMarkers, now);
            return true;
        }

        private void updateMarkerChangeMeta(List<MobileSpeedCameras.NavRoadMarker> list, long now) {
            boolean primary = false;
            String pId = "";
            for (int i = 0; i < list.size(); i++) {
                MobileSpeedCameras.NavRoadMarker m = list.get(i);
                if (m.isPrimaryAlert) {
                    primary = true;
                    pId = m.cam != null ? m.cam.id : "";
                    break;
                }
            }
            hasPrimaryAlert = primary;
            if (list.size() != lastDrawCount || !pId.equals(lastDrawPrimaryId)) {
                lastVisualDirtyElapsed = now;
            }
        }

        void clearMarkersNow() {
            cachedMarkers = Collections.emptyList();
            emptyStreak = 0;
            lastRefreshMs = 0L;
            hasPrimaryAlert = false;
            lastDrawCount = 0;
            lastDrawPrimaryId = "";
            stopFrames();
            invalidate();
        }

        void wakeFromCameraActivity() {
            if (!isModeActive() || cachedMarkers.isEmpty()) return;
            if (PowerSaving.isMinModeActive()) {
                // In 1 Hz MinMode, never spin up 60 Hz Choreographer
                scheduleMinModeTick();
                return;
            }
            if (lastAppliedMarkerClipH == 0) return;
            lastVisualDirtyElapsed = SystemClock.elapsedRealtime();
            if (!running) {
                running = true;
                Choreographer.getInstance().postFrameCallback(this);
            }
            invalidate();
        }

        void forceRefreshNow() {
            lastRefreshMs = 0L;
            lastVisualDirtyElapsed = SystemClock.elapsedRealtime();
            syncFrames();
            invalidate();
        }

        void syncFrames() {
            if (!isModeActive()) {
                stopFrames();
                return;
            }
            long now = SystemClock.elapsedRealtime();
            boolean refreshed = refreshMarkersIfDue(now);
            if (refreshed) {
                invalidate();
            }
            if (PowerSaving.isMinModeActive()) {
                // True 1 Hz cadence in MinMode: stop Choreographer completely and tick once per second
                if (running) {
                    running = false;
                    try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
                }
                scheduleMinModeTick();
                return;
            }
            cancelMinModeTick();
            if (lastAppliedMarkerClipH == 0) {
                if (running) {
                    running = false;
                    try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
                }
                return;
            }
            if (!cachedMarkers.isEmpty()) {
                long latestActivity = Math.max(lastVisualDirtyElapsed, lastCameraActivityElapsed);
                boolean needAnim = hasPrimaryAlert || (now - latestActivity) < IDLE_PAUSE_MS;
                if (needAnim) {
                    if (!running) {
                        running = true;
                        Choreographer.getInstance().postFrameCallback(this);
                    }
                } else if (running) {
                    running = false;
                } else if (refreshed) {
                    invalidate();
                }
            } else if (running) {
                running = false;
            }
        }

        void stopFrames() {
            running = false;
            emptyStreak = 0;
            cancelMinModeTick();
            try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!running || !isAttachedToWindow() || !isModeActive()) {
                running = false;
                return;
            }
            if (PowerSaving.isMinModeActive()) {
                running = false;
                scheduleMinModeTick();
                return;
            }
            if (lastAppliedMarkerClipH == 0) {
                running = false;
                return;
            }
            long now = SystemClock.elapsedRealtime();
            refreshMarkersIfDue(now);
            if (cachedMarkers.isEmpty()) {
                running = false;
                invalidate();
                return;
            }
            long latestActivity = Math.max(lastVisualDirtyElapsed, lastCameraActivityElapsed);
            if (!hasPrimaryAlert && (now - latestActivity) >= IDLE_PAUSE_MS) {
                // Camera and markers are completely static: pause at 0 FPS until motion or data changes
                running = false;
                return;
            }
            // In Battery saver, cap motion redraws to ~30 FPS (32 ms) instead of 60/120 FPS
            if (!MobileSpeedCameras.BATTERY_SAVER || (now - lastFrameDrawElapsed) >= 32L) {
                lastFrameDrawElapsed = now;
                invalidate();
            }
            Choreographer.getInstance().postFrameCallback(this);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            return false;
        }

        private void drawDistancePill(Canvas canvas, float cx, float cy, String text, boolean urgent,
                                      boolean dark, boolean mono, float minX, float maxX) {
            if (text == null || text.isEmpty()) return;
            float tw = distPillText.measureText(text);
            float pw = Math.max(36f * d, tw + 12f * d);
            float ph = 17.5f * d;
            float halfW = pw * 0.5f;
            float clampedX = Math.max(minX + halfW, Math.min(maxX - halfW, cx));
            distPillRect.set(clampedX - halfW, cy - ph * 0.5f, clampedX + halfW, cy + ph * 0.5f);
            float cr = Shapes.RECT ? Math.min(Shapes.r(), ph * 0.42f) : ph * 0.5f;

            if (mono) {
                // Pure OLED black-and-white chip (inverted white fill when imminent)
                if (urgent) {
                    distPillBg.setColor(0xFFFFFFFF);
                    distPillStroke.setColor(0xFFFFFFFF);
                    distPillText.setColor(0xFF000000);
                } else {
                    distPillBg.setColor(0xFF000000);
                    distPillStroke.setColor(0xFFFFFFFF);
                    distPillText.setColor(0xFFFFFFFF);
                }
            } else {
                // Soft elevation shadow
                canvas.drawRoundRect(distPillRect.left, distPillRect.top + 1.2f * d,
                        distPillRect.right, distPillRect.bottom + 1.2f * d, cr, cr, shadowPaint);

                if (urgent) {
                    distPillBg.setColor(0xFFD93025);
                    distPillStroke.setColor(0x33FFFFFF);
                    distPillText.setColor(0xFFFFFFFF);
                } else if (dark) {
                    distPillBg.setColor(Shapes.BLACK ? 0xF00A0A0A : 0xF01E2022);
                    distPillStroke.setColor(0x28FFFFFF);
                    distPillText.setColor(0xFFF1F3F4);
                } else {
                    distPillBg.setColor(0xF7FFFFFF);
                    distPillStroke.setColor(0x1F000000);
                    distPillText.setColor(0xFF1F1F1F);
                }
            }
            canvas.drawRoundRect(distPillRect, cr, cr, distPillBg);
            canvas.drawRoundRect(distPillRect, cr, cr, distPillStroke);
            distPillText.getFontMetrics(fm);
            canvas.drawText(text, clampedX, cy - (fm.ascent + fm.descent) * 0.5f, distPillText);
        }

        private void drawOffscreenEdgeBeacon(Canvas canvas, MobileSpeedCameras.NavRoadMarker mkr,
                                             MobileSpeedCameras.MapViewport vp, boolean isNav, boolean dark, boolean mono,
                                             boolean projectedOk, float sx, float sy,
                                             float pulse, float safeLeft, float safeTop,
                                             float safeRight, float safeBot) {
            float cx = (safeLeft + safeRight) * 0.5f;
            float cy = (safeTop + safeBot) * 0.5f;
            float dx, dy;
            if (projectedOk && Float.isFinite(sx) && Float.isFinite(sy)
                    && (Math.abs(sx - cx) > 2f || Math.abs(sy - cy) > 2f)) {
                dx = sx - cx;
                dy = sy - cy;
            } else {
                Location drv = MobileSpeedCameras.lastKnownDriverLocation();
                double refLat = drv != null ? drv.getLatitude() : vp.lat;
                double refLng = drv != null ? drv.getLongitude() : vp.lng;
                double dLat = Math.toRadians(mkr.cam.lat - refLat);
                double dLng = Math.toRadians(mkr.cam.lng - refLng) * Math.cos(Math.toRadians((refLat + mkr.cam.lat) * 0.5));
                double trueBrg = (Math.toDegrees(Math.atan2(dLng, dLat)) + 360.0) % 360.0;
                double relRad = Math.toRadians(trueBrg - vp.bearing);
                dx = (float) Math.sin(relRad);
                dy = (float) -Math.cos(relRad);
            }
            float len = (float) Math.hypot(dx, dy);
            if (len < 1e-4f) {
                dx = 0f;
                dy = -1f;
                len = 1f;
            }
            float ux = dx / len;
            float uy = dy / len;

            float tMax = Float.MAX_VALUE;
            if (ux > 1e-4f) tMax = Math.min(tMax, (safeRight - cx) / ux);
            else if (ux < -1e-4f) tMax = Math.min(tMax, (safeLeft - cx) / ux);
            if (uy > 1e-4f) tMax = Math.min(tMax, (safeBot - cy) / uy);
            else if (uy < -1e-4f) tMax = Math.min(tMax, (safeTop - cy) / uy);
            if (!Float.isFinite(tMax) || tMax <= 0f) tMax = 0f;

            float ex = Math.max(safeLeft, Math.min(safeRight, cx + ux * tMax));
            float ey = Math.max(safeTop, Math.min(safeBot, cy + uy * tMax));

            MobileSpeedCameras.MobileCamera cam = mkr.cam;
            boolean isPolice = cam.kind == MobileSpeedCameras.KIND_POLICE;
            int ringColor = mono ? 0xFFFFFFFF : (isPolice ? 0xFF1A73E8 : 0xFFD93025);
            float r = 13.0f * d;

            if (!mono) {
                // Soft breathing aura
                int auraA = Math.round(42f + 50f * pulse);
                auraPaint.setColor((auraA << 24) | (ringColor & 0x00FFFFFF));
                canvas.drawCircle(ex, ey, r * (1.32f + 0.30f * pulse), auraPaint);
            }

            // Crisp directional chevron pointing outward toward the off-screen trap
            float px = -uy;
            float py = ux;
            float tipDist = r + 8.5f * d;
            float baseDist = r + 1.2f * d;
            float halfBase = 5.4f * d;
            edgeArrowPath.reset();
            edgeArrowPath.moveTo(ex + ux * tipDist, ey + uy * tipDist);
            edgeArrowPath.lineTo(ex + ux * baseDist + px * halfBase, ey + uy * baseDist + py * halfBase);
            edgeArrowPath.lineTo(ex + ux * baseDist - px * halfBase, ey + uy * baseDist - py * halfBase);
            edgeArrowPath.close();
            edgeArrowPaint.setColor(ringColor);
            canvas.drawPath(edgeArrowPath, edgeArrowPaint);

            // Roundel: pure white-on-black in monochrome OLED mode, white-haloed color roundel normally
            if (!mono) {
                canvas.drawCircle(ex, ey + 1.5f * d, r + 1.8f * d, shadowPaint);
            }
            badgeFill.setColor(mono ? 0xFF000000 : 0xFFFFFFFF);
            canvas.drawCircle(ex, ey, r + 1.2f * d, badgeFill);
            badgeRing.setStrokeWidth((mono ? 2.6f : 2.8f) * d);
            badgeRing.setColor(ringColor);
            canvas.drawCircle(ex, ey, r - 1.4f * d, badgeRing);

            String glyph = cam.badgeGlyph;
            float ts = (glyph.length() >= 3 ? 9.0f : 10.8f) * d;
            badgeText.setColor(mono ? 0xFFFFFFFF : 0xFF1F1F1F);
            badgeText.setTextSize(ts);
            badgeText.getFontMetrics(fm);
            canvas.drawText(glyph, ex, ey - (fm.ascent + fm.descent) * 0.5f, badgeText);

            // Distance chip
            double liveD = isNav ? MobileSpeedCameras.getSmoothedNavAlertDistM()
                    : MobileSpeedCameras.activeWatcherWakeDistM();
            if (liveD <= 0.0) liveD = mkr.distM;
            String dLabel = formatAlertDistance(liveD);
            float pillY = (ey > safeBot - 24f * d) ? (ey - r - 12f * d) : (ey + r + 12f * d);
            drawDistancePill(canvas, ex, pillY, dLabel, liveD <= 220.0, dark, mono, mapRect.left + 8f * d, mapRect.right - 8f * d);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (!isModeActive()) return;
            if (cachedMarkers.isEmpty()) return;

            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            ViewGroup decor = resolveHostDecor();
            MobileSpeedCameras.MapViewport vp = MobileSpeedCameras.readMapViewportOnly(decor);
            if (vp == null) {
                vp = MobileSpeedCameras.readMapViewport(decor);
            }
            if (vp == null) return;

            resolveMapSurfaceRect(decor, this, mapRect);
            if (mapRect.width() <= 0 || mapRect.height() <= 0) return;

            boolean isNav = MobileSpeedCameras.isNavigating();
            boolean isRoutePreview = !isNav && Steer.sessionOpen();
            boolean inMinMode = PowerSaving.isMinModeActive();
            // When a pull-up list covers the entire map, skip drawing completely
            if (!inMinMode && lastAppliedMarkerClipH == 0) return;

            boolean mono = PowerSaving.isMonochromeMapActive(isNav);
            boolean dark = mono || (isNav ? Shapes.navDarkScheme() : isMainMapDark(getContext()));
            projector.prepare(vp, mapRect, d, isNav || vp.tilt >= 1.5f, 0.72f, 1.18f);

            // Keep full map bounds in the recorded display list so View.setClipBounds can reveal
            // and hide pins pixel-by-pixel at 60/120 FPS as any pull-up list slides up or down.
            float topClip = mapRect.top + 8f * d;
            if (!inMinMode && topChromeBottomY > 0 && topChromeBottomY < mapRect.bottom - 36f * d) {
                topClip = Math.max(topClip, topChromeBottomY + 2f * d);
            }
            float drawBot = mapRect.bottom - 12f * d;
            if (drawBot <= topClip + 32f * d) {
                topClip = mapRect.top;
                drawBot = mapRect.bottom;
            }
            float visibleBot = drawBot;
            if (!inMinMode && bottomSheetTopY >= 0) {
                visibleBot = Math.min(visibleBot, bottomSheetTopY);
            }

            long now = SystemClock.elapsedRealtime();
            String primaryIdNow = "";
            boolean primaryNow = false;
            boolean hasPreviewRouteHits = false;
            for (int i = 0; i < cachedMarkers.size(); i++) {
                MobileSpeedCameras.NavRoadMarker m = cachedMarkers.get(i);
                if (isRoutePreview && m.onRoute) {
                    hasPreviewRouteHits = true;
                }
                if (!primaryNow && m.isPrimaryAlert) {
                    primaryNow = true;
                    primaryIdNow = m.cam != null ? m.cam.id : "";
                }
            }
            hasPrimaryAlert = primaryNow;
            boolean visualChanged = Double.isNaN(lastDrawLat)
                    || Math.abs(vp.lat - lastDrawLat) > 1.5e-6
                    || Math.abs(vp.lng - lastDrawLng) > 1.5e-6
                    || Math.abs(vp.zoom - lastDrawZoom) > 0.004f
                    || Math.abs(vp.bearing - lastDrawBearing) > 0.15f
                    || Math.abs(vp.tilt - lastDrawTilt) > 0.15f
                    || bottomSheetTopY != lastDrawSheetY
                    || topChromeBottomY != lastDrawTopChromeY
                    || cachedMarkers.size() != lastDrawCount
                    || MobileSpeedCameras.MARKER_SIZE != lastDrawMarkerSize
                    || !primaryIdNow.equals(lastDrawPrimaryId);
            if (visualChanged) {
                lastDrawLat = vp.lat;
                lastDrawLng = vp.lng;
                lastDrawZoom = vp.zoom;
                lastDrawBearing = vp.bearing;
                lastDrawTilt = vp.tilt;
                lastDrawSheetY = bottomSheetTopY;
                lastDrawTopChromeY = topChromeBottomY;
                lastDrawCount = cachedMarkers.size();
                lastDrawMarkerSize = MobileSpeedCameras.MARKER_SIZE;
                lastDrawPrimaryId = primaryIdNow;
                lastVisualDirtyElapsed = now;
            }
            float pulse = mono ? 0f : (0.5f - 0.5f * (float) Math.cos(((now % 1_200L) / 1_200f) * Math.PI * 2.0));
            float ringWave = mono ? 0f : ((now % 1_350L) / 1_350f);
            float margin = 20f * d;

            // Safe inner rect for off-screen edge beacon so it never sits under top alert banner or bottom sheet
            float edgePadX = 28f * d;
            float safeLeft = mapRect.left + edgePadX;
            float safeRight = mapRect.right - edgePadX;
            float safeTop = mapRect.top + (inMinMode ? 120f : (isNav ? 72f : 64f)) * d;
            if (!inMinMode && navAlertView != null && navAlertView.getVisibility() == View.VISIBLE
                    && navAlertView.getBottom() > mapRect.top) {
                safeTop = Math.max(safeTop, navAlertView.getBottom() + 26f * d);
            }
            float safeBot = Math.min(visibleBot - 22f * d, mapRect.bottom - (inMinMode ? 185f : (isNav ? 98f : 72f)) * d);
            boolean canShowEdgeBeacon = visibleBot > topClip + 56f * d;
            if (canShowEdgeBeacon && safeBot < safeTop + 48f * d) {
                safeTop = mapRect.top + 36f * d;
                safeBot = Math.max(safeTop + 48f * d, visibleBot - 20f * d);
            }

            canvas.save();
            canvas.clipRect(mapRect.left, topClip, mapRect.right, drawBot);

            // Pass 1: Project in priority order (primary -> on-route -> nearest) and declutter overlapping heads
            int slotCount = 0;
            int offscreenPrimaryIdx = -1;
            boolean offscreenPrimaryOk = false;
            float offscreenPrimarySx = Float.NaN, offscreenPrimarySy = Float.NaN;

            int markerCount = cachedMarkers.size();
            boolean emphasizeOnRoute = isNav || (isRoutePreview && hasPreviewRouteHits);
            for (int i = 0; i < markerCount; i++) {
                MobileSpeedCameras.NavRoadMarker mkr = cachedMarkers.get(i);
                MobileSpeedCameras.MobileCamera cam = mkr.cam;
                boolean isPrimary = mkr.isPrimaryAlert;
                boolean projectedOk = projector.project(cam.lat, cam.lng, screenXYP);
                float sx = projectedOk ? screenXYP[0] : Float.NaN;
                float sy = projectedOk ? screenXYP[1] : Float.NaN;
                float persp = projectedOk ? screenXYP[2] : 1.0f;

                boolean onScreen = projectedOk
                        && sx >= mapRect.left - margin && sx <= mapRect.right + margin
                        && sy >= topClip - margin && sy <= drawBot + margin;

                if (!onScreen) {
                    if (isPrimary && canShowEdgeBeacon) {
                        offscreenPrimaryIdx = i;
                        offscreenPrimaryOk = projectedOk;
                        offscreenPrimarySx = sx;
                        offscreenPrimarySy = sy;
                    }
                    continue;
                }

                boolean isSurrounding = emphasizeOnRoute && !mkr.onRoute && !isPrimary;
                float scaleMul = isSurrounding ? (isNav ? 0.86f : 0.84f) : 1.0f;
                float r = roadPinBaseRadiusDp(isPrimary, isNav) * d * persp * scaleMul;
                float bx = sx;
                float by = sy - roadPinHeadOffsetDp(isPrimary, isNav) * d * persp * scaleMul;

                if (!isPrimary) {
                    int mergedInto = -1;
                    for (int k = 0; k < slotCount; k++) {
                        float dx = bx - slotBx[k];
                        float dy = by - slotBy[k];
                        float minSep = (r + slotR[k]) * 0.90f;
                        if (dx * dx + dy * dy < minSep * minSep) {
                            mergedInto = k;
                            break;
                        }
                    }
                    if (mergedInto >= 0) {
                        slotExtra[mergedInto]++;
                        continue;
                    }
                }

                if (slotCount < MAX_SLOTS) {
                    slotIdx[slotCount] = i;
                    slotSx[slotCount] = sx;
                    slotSy[slotCount] = sy;
                    slotBx[slotCount] = bx;
                    slotBy[slotCount] = by;
                    slotR[slotCount] = r;
                    slotPersp[slotCount] = persp;
                    slotExtra[slotCount] = 0;
                    slotCount++;
                }
            }

            float easeWave = 1f - (1f - ringWave) * (1f - ringWave) * (1f - ringWave);

            // Pass 2: Draw accepted pins in reverse priority order so closest/on-route/primary renders cleanly on top
            for (int s = slotCount - 1; s >= 0; s--) {
                MobileSpeedCameras.NavRoadMarker mkr = cachedMarkers.get(slotIdx[s]);
                MobileSpeedCameras.MobileCamera cam = mkr.cam;
                boolean isPrimary = mkr.isPrimaryAlert;
                boolean isSurroundingNav = emphasizeOnRoute && !mkr.onRoute && !isPrimary;
                float sx = slotSx[s];
                float sy = slotSy[s];
                float bx = slotBx[s];
                float by = slotBy[s];
                float r = slotR[s];
                float persp = slotPersp[s];
                float scaleMul = isSurroundingNav ? (isNav ? 0.86f : 0.84f) : 1.0f;
                int pinAlpha = isSurroundingNav ? (isNav ? 214 : 206) : 255;

                boolean isPolice = cam.kind == MobileSpeedCameras.KIND_POLICE;
                int ringColor = mono
                        ? (isSurroundingNav ? 0xFFDADCE0 : 0xFFFFFFFF)
                        : (isPolice ? 0xFF1A73E8 : 0xFFD93025);

                if (isPrimary && !mono) {
                    // Smooth cubic-out expanding ground target ring centered on the exact street coordinate (sx, sy)
                    float waveR = (5.0f + easeWave * 21.0f) * d * persp;
                    int waveA = Math.round((1f - ringWave) * (1f - ringWave) * 188f);
                    if (waveA > 6) {
                        targetRingPaint.setStrokeWidth((2.2f - 1.0f * easeWave) * d * persp);
                        targetRingPaint.setColor((waveA << 24) | (ringColor & 0x00FFFFFF));
                        canvas.drawCircle(sx, sy, waveR, targetRingPaint);
                    }
                    int auraA = Math.round(42f + 48f * pulse);
                    auraPaint.setColor((auraA << 24) | (ringColor & 0x00FFFFFF));
                    canvas.drawCircle(bx, by, r * (1.34f + 0.30f * pulse), auraPaint);
                }

                // Grounded stem + road contact point
                stemPaint.setColor(mono
                        ? (isSurroundingNav ? 0xCCDADCE0 : 0xFFFFFFFF)
                        : (dark ? 0xCCF1F3F4 : 0xCC3C4043));
                stemPaint.setAlpha(isSurroundingNav ? 176 : 204);
                stemPaint.setStrokeWidth((isPrimary ? 2.0f : 1.55f) * d * persp * scaleMul);
                canvas.drawLine(sx, sy, bx, by + r * 0.8f, stemPaint);

                badgeFill.setColor(mono ? 0xFF000000 : 0xFFFFFFFF);
                badgeFill.setAlpha(pinAlpha);
                canvas.drawCircle(sx, sy, (isPrimary ? 3.8f : 2.7f) * d * persp * scaleMul, badgeFill);
                anchorPaint.setColor(ringColor);
                anchorPaint.setAlpha(pinAlpha);
                canvas.drawCircle(sx, sy, (isPrimary ? 2.6f : 1.85f) * d * persp * scaleMul, anchorPaint);

                // Pure OLED monochrome white-on-black roundel in MinMode/B&W theme; crisp haloed color roundel normally
                if (!mono) {
                    shadowPaint.setAlpha(isSurroundingNav ? 34 : 46);
                    canvas.drawCircle(bx, by + 1.5f * d * persp * scaleMul, r + 1.8f * d * persp * scaleMul, shadowPaint);
                }
                float outerR = r + 1.15f * d * persp * scaleMul;
                canvas.drawCircle(bx, by, outerR, badgeFill);
                if (!mono) {
                    outerRimPaint.setColor(dark ? 0x38000000 : 0x26000000);
                    outerRimPaint.setAlpha(isSurroundingNav ? 34 : (dark ? 56 : 38));
                    canvas.drawCircle(bx, by, outerR, outerRimPaint);
                }
                float userScale = MobileSpeedCameras.overlayMarkerScale();
                badgeRing.setStrokeWidth((isPrimary ? (mono ? 3.1f : 2.9f) : (mono ? 2.4f : 2.3f)) * d * persp * scaleMul * userScale);
                badgeRing.setColor(ringColor);
                badgeRing.setAlpha(pinAlpha);
                canvas.drawCircle(bx, by, r - badgeRing.getStrokeWidth() * 0.5f, badgeRing);

                String glyph = cam.badgeGlyph;
                float ts = (glyph.length() >= 3 ? (isPrimary ? 9.4f : 7.8f) : (isPrimary ? 11.0f : 9.2f)) * d * persp * scaleMul * userScale;
                badgeText.setColor(mono ? 0xFFFFFFFF : 0xFF1F1F1F);
                badgeText.setAlpha(pinAlpha);
                badgeText.setTextSize(ts);
                badgeText.getFontMetrics(fm);
                float ty = by - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(glyph, bx, ty, badgeText);

                // Compact +N cluster pill when multiple nearby pins collapse cleanly at zoomed-out scales
                int extra = slotExtra[s];
                if (extra > 0) {
                    String extraLbl = extra > 9 ? "+9" : ("+" + extra);
                    float cTextSize = 7.4f * d * persp;
                    clusterText.setTextSize(cTextSize);
                    float ctw = clusterText.measureText(extraLbl);
                    float ch = 11.5f * d * persp;
                    float cw = Math.max(ch, ctw + 5.2f * d * persp);
                    float ccx = bx + r * 0.80f;
                    float ccy = by - r * 0.78f;
                    clusterRect.set(ccx - cw * 0.5f, ccy - ch * 0.5f, ccx + cw * 0.5f, ccy + ch * 0.5f);
                    float ccr = ch * 0.5f;
                    clusterFill.setColor(mono ? 0xFFFFFFFF : (dark ? 0xFFF1F3F4 : 0xFF202124));
                    clusterFill.setAlpha(pinAlpha);
                    canvas.drawRoundRect(clusterRect, ccr, ccr, clusterFill);
                    clusterText.setColor(mono ? 0xFF000000 : (dark ? 0xFF202124 : 0xFFFFFFFF));
                    clusterText.setAlpha(pinAlpha);
                    clusterText.getFontMetrics(fm);
                    canvas.drawText(extraLbl, ccx, ccy - (fm.ascent + fm.descent) * 0.5f, clusterText);
                }

                if (isPrimary) {
                    double liveD = isNav ? MobileSpeedCameras.getSmoothedNavAlertDistM()
                            : MobileSpeedCameras.activeWatcherWakeDistM();
                    if (liveD <= 0.0) liveD = mkr.distM;
                    String dLabel = formatAlertDistance(liveD);
                    float pillY = (sy + 15f * d < visibleBot - 12f * d) ? (sy + 15f * d) : (by - r - 12f * d);
                    drawDistancePill(canvas, sx, pillY, dLabel, liveD <= 220.0, dark, mono, mapRect.left + 8f * d, mapRect.right - 8f * d);
                }
            }

            if (offscreenPrimaryIdx >= 0 && offscreenPrimaryIdx < markerCount) {
                drawOffscreenEdgeBeacon(canvas, cachedMarkers.get(offscreenPrimaryIdx), vp, isNav, dark, mono,
                        offscreenPrimaryOk, offscreenPrimarySx, offscreenPrimarySy,
                        pulse, safeLeft, safeTop, safeRight, safeBot);
            }

            // Restore full paint alphas cleanly for subsequent draw calls
            shadowPaint.setAlpha(46);
            badgeFill.setAlpha(255);
            badgeRing.setAlpha(255);
            badgeText.setAlpha(255);
            anchorPaint.setAlpha(255);

            canvas.restore();
        }
    }

    // ---- 3. Vertical Approach Distance Line Rail (Real Nav + Test Nav) -----------------

    private static final class NavDistanceRailView extends View implements Choreographer.FrameCallback {
        private final float d;
        private final Paint backdropFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint backdropStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint spineMuted = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint lineGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint lineCore = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint zoneBand = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tickText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint auraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dashedHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeRing = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint badgeText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint calloutFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint calloutBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint calloutText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint carBlue = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF boxRect = new RectF();
        private final Path arrowPath = new Path();
        private final Paint.FontMetrics fm = new Paint.FontMetrics();

        private boolean running;
        private String trackedCamId = "";
        private double visualDistM = Double.NaN;
        private long lastFrameMs = 0L;
        private long lastMarkersRefreshMs = 0L;
        private List<MobileSpeedCameras.NavRoadMarker> cachedMarkers = new ArrayList<>(4);

        NavDistanceRailView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;

            backdropFill.setStyle(Paint.Style.FILL);
            backdropStroke.setStyle(Paint.Style.STROKE);
            backdropStroke.setStrokeWidth(1.0f * d);

            spineMuted.setStyle(Paint.Style.STROKE);
            spineMuted.setStrokeWidth(2.6f * d);
            spineMuted.setStrokeCap(Paint.Cap.ROUND);

            lineGlow.setStyle(Paint.Style.STROKE);
            lineGlow.setStrokeWidth(6.5f * d);
            lineGlow.setStrokeCap(Paint.Cap.ROUND);

            lineCore.setStyle(Paint.Style.STROKE);
            lineCore.setStrokeWidth(3.4f * d);
            lineCore.setStrokeCap(Paint.Cap.ROUND);

            zoneBand.setStyle(Paint.Style.FILL);

            tickPaint.setStyle(Paint.Style.STROKE);
            tickPaint.setStrokeWidth(1.0f * d);
            tickText.setTextSize(9.0f * d);
            tickText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            tickText.setTextAlign(Paint.Align.LEFT);

            auraPaint.setStyle(Paint.Style.FILL);
            dashedHalo.setStyle(Paint.Style.STROKE);
            dashedHalo.setStrokeWidth(1.4f * d);
            dashedHalo.setPathEffect(new DashPathEffect(new float[]{4.0f * d, 3.0f * d}, 0f));

            shadowPaint.setStyle(Paint.Style.FILL);
            shadowPaint.setColor(0x28000000);

            badgeFill.setStyle(Paint.Style.FILL);
            badgeFill.setColor(0xFFFFFFFF);
            badgeRing.setStyle(Paint.Style.STROKE);

            badgeText.setColor(0xFF1F1F1F);
            badgeText.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            badgeText.setTextAlign(Paint.Align.CENTER);

            calloutFill.setStyle(Paint.Style.FILL);
            calloutBorder.setStyle(Paint.Style.STROKE);
            calloutBorder.setStrokeWidth(1.0f * d);
            calloutText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            calloutText.setTextSize(11.2f * d);
            calloutText.setTextAlign(Paint.Align.CENTER);

            carBlue.setStyle(Paint.Style.FILL);
            carBlue.setColor(0xFF1A73E8);
        }

        void syncFrames() {
            boolean need = activeAlertCam != null && MobileSpeedCameras.ON
                    && MobileSpeedCameras.NAV && MobileSpeedCameras.isNavOrDebugActive();
            if (need && !running) {
                running = true;
                Choreographer.getInstance().postFrameCallback(this);
            } else if (!need && running) {
                running = false;
            }
            invalidate();
        }

        void stopFrames() {
            running = false;
            try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
        }

        private long lastRailDrawMs = 0L;

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!running || !isAttachedToWindow() || activeAlertCam == null
                    || !MobileSpeedCameras.isNavOrDebugActive()) {
                running = false;
                return;
            }
            long now = SystemClock.elapsedRealtime();
            long minStep = MobileSpeedCameras.BATTERY_SAVER
                    ? (activeAlertDistM > 300.0 ? 56L : 32L)
                    : (activeAlertDistM > 300.0 ? 32L : 0L);
            if (minStep == 0L || (now - lastRailDrawMs) >= minStep) {
                lastRailDrawMs = now;
                invalidate();
            }
            Choreographer.getInstance().postFrameCallback(this);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            return false;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            MobileSpeedCameras.MobileCamera cam = activeAlertCam;
            if (cam == null) return;
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            long now = SystemClock.elapsedRealtime();
            if ((now - lastMarkersRefreshMs) >= 320L || !cam.id.equals(trackedCamId)) {
                lastMarkersRefreshMs = now;
                cachedMarkers = MobileSpeedCameras.navUpcomingMarkers(3);
            }

            boolean exactFixed = MobileSpeedCameras.isExactStationaryCamera(cam);
            boolean showPassed = exactFixed && activeAlertPassed;
            double scaleM = Math.max(500.0, MobileSpeedCameras.getActiveWarnRailScaleM());
            double targetDistM = showPassed ? 0.0 : MobileSpeedCameras.getSmoothedNavAlertDistM();

            if (!cam.id.equals(trackedCamId) || Double.isNaN(visualDistM)) {
                trackedCamId = cam.id;
                visualDistM = targetDistM;
                lastFrameMs = now;
            } else {
                long dt = Math.max(1L, Math.min(80L, now - lastFrameMs));
                lastFrameMs = now;
                double diff = targetDistM - visualDistM;
                double maxStepM = Math.max(10.0, (Math.max(4f, MobileSpeedCameras.getCurrentNavSpeedMs()) * 2.8 + 10.0)) * (dt / 1000.0);
                double step = diff * Math.min(1.0, dt / 120.0);
                if (Math.abs(step) > maxStepM) {
                    step = Math.copySign(maxStepM, step);
                }
                visualDistM += step;
            }

            boolean dark = Shapes.navDarkScheme();
            float spineX = 21f * d;
            float topY = 18f * d;
            float baseY = h - 20f * d;
            float spanY = baseY - topY;
            if (spanY < 48f * d) return;

            float frac = showPassed ? 0f : (float) Math.max(0.0, Math.min(1.0, visualDistM / scaleM));
            float camY = baseY - frac * spanY;

            // 1. Sleek Material 3 floating rail capsule matching Google Maps' surface palette
            float capHalfW = 8.2f * d;
            float capR = Shapes.RECT ? Math.min(Shapes.r(), capHalfW) : capHalfW;
            boxRect.set(spineX - capHalfW, topY - 10f * d, spineX + capHalfW, baseY + 11f * d);
            canvas.drawRoundRect(boxRect.left, boxRect.top + 1.5f * d, boxRect.right, boxRect.bottom + 1.5f * d, capR, capR, shadowPaint);
            backdropFill.setColor(dark ? (Shapes.BLACK ? 0xEB000000 : 0xEB1E2022) : 0xF5FFFFFF);
            canvas.drawRoundRect(boxRect, capR, capR, backdropFill);
            backdropStroke.setColor(dark ? 0x26FFFFFF : 0x1A000000);
            canvas.drawRoundRect(boxRect, capR, capR, backdropStroke);

            // 2. Subtle horizon distance ticks
            int tickStepM = scaleM >= 1400.0 ? 500 : 250;
            tickPaint.setColor(dark ? 0x55BDC1C6 : 0x555F6368);
            tickText.setColor(dark ? 0xAAC4C7C5 : 0xAA5F6368);
            tickText.getFontMetrics(fm);
            float tickLabelOffset = (fm.ascent + fm.descent) * 0.5f;
            for (int m = tickStepM; m <= (int) Math.round(scaleM); m += tickStepM) {
                float tf = (float) Math.min(1.0, m / scaleM);
                float ty = baseY - tf * spanY;
                canvas.drawLine(spineX + 3.0f * d, ty, spineX + 10.5f * d, ty, tickPaint);
                if (Math.abs(ty - camY) >= 21f * d && Math.abs(ty - baseY) >= 20f * d) {
                    String lbl = m >= 1000 ? (m == 1500 ? "1.5k" : "1km") : (m + "m");
                    canvas.drawText(lbl, spineX + 13.5f * d, ty - tickLabelOffset, tickText);
                }
            }

            // 3. Clean reference spine
            spineMuted.setColor(dark ? 0x3DFFFFFF : 0x26000000);
            canvas.drawLine(spineX, topY, spineX, baseY, spineMuted);

            // 4. Soft uncertainty zone for mobile reports
            if (!exactFixed) {
                float bandR = (float) Math.min(spanY * 0.20f, Math.max(10f * d, (80.0 / scaleM) * spanY));
                float bTop = Math.max(topY - 3f * d, camY - bandR * 0.6f);
                float bBot = Math.min(baseY, camY + bandR * 0.6f);
                boxRect.set(spineX - 5.8f * d, bTop, spineX + 5.8f * d, bBot);
                zoneBand.setColor(0x2AD93025);
                canvas.drawRoundRect(boxRect, 5.8f * d, 5.8f * d, zoneBand);
            }

            // 5. Refined Google Maps colored approach line from driver up to camera
            int activeColor;
            if (showPassed) {
                activeColor = 0xFF1E8E3E;
            } else if (visualDistM <= 200.0) {
                activeColor = 0xFFD93025;
            } else if (visualDistM <= 500.0) {
                activeColor = 0xFFEA4335;
            } else {
                activeColor = 0xFFF9AB00;
            }
            if (!showPassed && camY < baseY - 2f * d) {
                int glowAlpha = visualDistM <= 200.0 ? 0x38 : 0x24;
                lineGlow.setColor((glowAlpha << 24) | (activeColor & 0x00FFFFFF));
                canvas.drawLine(spineX, baseY, spineX, camY, lineGlow);
                lineCore.setColor(activeColor);
                canvas.drawLine(spineX, baseY, spineX, camY, lineCore);
            }

            // 6. Secondary upcoming trap pip further ahead
            for (int i = 0; i < cachedMarkers.size(); i++) {
                MobileSpeedCameras.NavRoadMarker mkr = cachedMarkers.get(i);
                if (mkr.isPrimaryAlert || mkr.cam.id.equals(cam.id)) continue;
                if (mkr.distM > scaleM * 1.05 || mkr.distM <= visualDistM + 55.0) continue;
                float sf = (float) Math.max(0.0, Math.min(1.0, mkr.distM / scaleM));
                float secY = baseY - sf * spanY;
                if (Math.abs(secY - camY) < 22f * d) continue;

                float sr = 7.0f * d;
                canvas.drawCircle(spineX, secY, sr + 0.8f * d, badgeFill);
                badgeRing.setStrokeWidth(2.0f * d);
                badgeRing.setColor(0xFFF9AB00);
                canvas.drawCircle(spineX, secY, sr - 1.0f * d, badgeRing);
                String sGlyph = mkr.cam.badgeGlyph;
                badgeText.setColor(0xFF1F1F1F);
                badgeText.setTextSize((sGlyph.length() >= 3 ? 6.8f : 7.8f) * d);
                badgeText.getFontMetrics(fm);
                canvas.drawText(sGlyph, spineX, secY - (fm.ascent + fm.descent) * 0.5f, badgeText);
                break;
            }

            // 7. Primary camera roundel gliding smoothly down the rail + sleek distance callout
            float breath = 0.5f + 0.5f * (float) Math.sin((now % 920L) / 920.0 * Math.PI * 2.0);
            float nodeR = 12.2f * d;
            if (!showPassed) {
                int auraA = Math.round((visualDistM <= 200.0 ? 64f : 38f) + 46f * breath);
                auraPaint.setColor((auraA << 24) | (activeColor & 0x00FFFFFF));
                canvas.drawCircle(spineX, camY, nodeR + (3.6f + 2.0f * breath) * d, auraPaint);
                if (!exactFixed) {
                    dashedHalo.setColor(0x99EA4335);
                    canvas.drawCircle(spineX, camY, nodeR + 2.6f * d, dashedHalo);
                }
            }

            canvas.drawCircle(spineX, camY + 1.4f * d, nodeR + 1.6f * d, shadowPaint);
            canvas.drawCircle(spineX, camY, nodeR + 1.0f * d, badgeFill);
            int ringColor = showPassed
                    ? 0xFF1E8E3E
                    : (cam.kind == MobileSpeedCameras.KIND_POLICE ? 0xFF1A73E8 : 0xFFD93025);
            badgeRing.setStrokeWidth(2.9f * d);
            badgeRing.setColor(ringColor);
            canvas.drawCircle(spineX, camY, nodeR - 1.45f * d, badgeRing);

            String glyph = showPassed ? "\u2713" : cam.badgeGlyph;
            badgeText.setColor(showPassed ? 0xFF1E8E3E : 0xFF1F1F1F);
            badgeText.setTextSize((glyph.length() >= 3 ? 9.0f : 11.4f) * d);
            badgeText.getFontMetrics(fm);
            canvas.drawText(glyph, spineX, camY - (fm.ascent + fm.descent) * 0.5f, badgeText);

            // Sleek Material 3 floating distance chip
            String calloutStr = showPassed
                    ? "Passed"
                    : ((exactFixed ? "" : "~") + formatAlertDistance(visualDistM));
            float textW = calloutText.measureText(calloutStr);
            float tagH = 22f * d;
            float tagW = Math.max(52f * d, textW + 16f * d);
            float tagLeft = spineX + nodeR + 7f * d;
            if (tagLeft + tagW > w - 2f * d) {
                tagW = Math.max(40f * d, w - 2f * d - tagLeft);
            }
            boxRect.set(tagLeft, camY - tagH * 0.5f, tagLeft + tagW, camY + tagH * 0.5f);
            float tcr = Shapes.RECT ? Math.min(Shapes.r(), tagH * 0.4f) : tagH * 0.5f;
            canvas.drawRoundRect(boxRect.left, boxRect.top + 1.4f * d, boxRect.right, boxRect.bottom + 1.4f * d, tcr, tcr, shadowPaint);

            boolean imminent = !showPassed && visualDistM <= 200.0;
            if (showPassed) {
                calloutFill.setColor(0xFF1E8E3E);
                calloutBorder.setColor(0x33FFFFFF);
                calloutText.setColor(0xFFFFFFFF);
            } else if (imminent) {
                calloutFill.setColor(0xFFD93025);
                calloutBorder.setColor(0x33FFFFFF);
                calloutText.setColor(0xFFFFFFFF);
            } else if (dark) {
                calloutFill.setColor(Shapes.BLACK ? 0xF20A0A0A : 0xF21E2022);
                calloutBorder.setColor(0x28FFFFFF);
                calloutText.setColor(0xFFF1F3F4);
            } else {
                calloutFill.setColor(0xFAFFFFFF);
                calloutBorder.setColor(0x1F000000);
                calloutText.setColor(0xFF1F1F1F);
            }
            canvas.drawRoundRect(boxRect, tcr, tcr, calloutFill);
            canvas.drawRoundRect(boxRect, tcr, tcr, calloutBorder);

            calloutText.getFontMetrics(fm);
            canvas.drawText(calloutStr, boxRect.centerX(), boxRect.centerY() - (fm.ascent + fm.descent) * 0.5f, calloutText);

            // 8. Native Google Maps driver vehicle puck at baseY (0 m = YOU)
            float carR = 9.5f * d;
            canvas.drawCircle(spineX, baseY + 1.4f * d, carR + 1.2f * d, shadowPaint);
            canvas.drawCircle(spineX, baseY, carR, badgeFill);
            badgeRing.setStrokeWidth(1.0f * d);
            badgeRing.setColor(0x26000000);
            canvas.drawCircle(spineX, baseY, carR - 0.5f * d, badgeRing);

            arrowPath.reset();
            arrowPath.moveTo(spineX, baseY - 6.2f * d);
            arrowPath.lineTo(spineX + 5.0f * d, baseY + 4.8f * d);
            arrowPath.lineTo(spineX, baseY + 2.4f * d);
            arrowPath.lineTo(spineX - 5.0f * d, baseY + 4.8f * d);
            arrowPath.close();
            canvas.drawPath(arrowPath, carBlue);
        }
    }

    // ---- 3B. Simulated Test-Nav Road Preview (ONLY active during Test Live Nav) --------

    private static final class DebugSimRoadView extends View implements Choreographer.FrameCallback {
        private final float d;
        private final Paint surfaceFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint surfaceRing = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stemPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path arrowPath = new Path();
        private final float[] projOut = new float[4];

        private boolean running;
        private List<MobileSpeedCameras.NavRoadMarker> cachedMarkers = new ArrayList<>(4);

        DebugSimRoadView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            surfaceFill.setStyle(Paint.Style.FILL);
            surfaceRing.setStyle(Paint.Style.STROKE);
            stemPaint.setStyle(Paint.Style.STROKE);
            stemPaint.setStrokeCap(Paint.Cap.ROUND);
        }

        void syncFrames() {
            boolean need = MobileSpeedCameras.isDebugNavActive();
            if (need && !running) {
                running = true;
                Choreographer.getInstance().postFrameCallback(this);
            } else if (!need && running) {
                running = false;
            }
            invalidate();
        }

        void stopFrames() {
            running = false;
            try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!running || !isAttachedToWindow() || !MobileSpeedCameras.isDebugNavActive()) {
                running = false;
                return;
            }
            MobileSpeedCameras.stepDebugNavSimulation();
            cachedMarkers = MobileSpeedCameras.navUpcomingMarkers(3);
            if (debugNavBarView != null) debugNavBarView.syncLabel();
            invalidate();
            Choreographer.getInstance().postFrameCallback(this);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            return false;
        }

        @Override
        protected void onDraw(Canvas c) {
            if (!MobileSpeedCameras.isDebugNavActive()) return;
            if (cachedMarkers.isEmpty()) cachedMarkers = MobileSpeedCameras.navUpcomingMarkers(3);
            if (cachedMarkers.isEmpty()) return;

            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            ViewGroup decor = getParent() instanceof ViewGroup ? (ViewGroup) getParent() : null;
            MobileSpeedCameras.MapViewport vp = MobileSpeedCameras.readMapViewportOnly(decor);
            if (vp == null) return;

            float density = vp.density > 0f ? vp.density : d;
            float focalPx = h * 1.48f;
            float pivotX = w * 0.5f;
            float pivotY = w > h ? h * 0.54f : h * 0.58f;
            float topSafeY = stabilizedAlertTop > 0 ? stabilizedAlertTop + 98f * d : h * 0.24f;
            float bottomSafeY = h - 134f * d;

            MobileSpeedCameras.NavRoadMarker targetMarker = cachedMarkers.get(0);
            projectViewportPoint(targetMarker.cam.lat, targetMarker.cam.lng,
                    vp.lat, vp.lng, vp.zoom, vp.bearing, vp.tilt,
                    density, pivotX, pivotY, focalPx, projOut);

            float farY = topSafeY + 14f * d;
            float farX = projOut[3] > 0.5f
                    ? Math.max(w * 0.25f, Math.min(w * 0.75f, projOut[0]))
                    : pivotX;
            float nearY = Math.min(bottomSafeY - 8f * d, h * 0.72f);
            float nearX = pivotX;
            if (nearY <= farY + 40f * d) return;

            float nearHalfW = 44f * d;
            float farHalfW = 13f * d;
            long now = SystemClock.elapsedRealtime();

            arrowPath.reset();
            arrowPath.moveTo(farX - farHalfW, farY);
            arrowPath.lineTo(farX + farHalfW, farY);
            arrowPath.lineTo(nearX + nearHalfW, nearY);
            arrowPath.lineTo(nearX - nearHalfW, nearY);
            arrowPath.close();
            surfaceFill.setColor(0x9920232A);
            c.drawPath(arrowPath, surfaceFill);

            surfaceRing.setStrokeWidth(2.2f * d);
            surfaceRing.setColor(0xCC5F6368);
            c.drawLine(farX - farHalfW, farY, nearX - nearHalfW, nearY, surfaceRing);
            c.drawLine(farX + farHalfW, farY, nearX + nearHalfW, nearY, surfaceRing);

            arrowPath.reset();
            arrowPath.moveTo(farX - farHalfW * 0.62f, farY);
            arrowPath.lineTo(farX + farHalfW * 0.62f, farY);
            arrowPath.lineTo(nearX + nearHalfW * 0.62f, nearY);
            arrowPath.lineTo(nearX - nearHalfW * 0.62f, nearY);
            arrowPath.close();
            surfaceFill.setColor(0xCC1A73E8);
            c.drawPath(arrowPath, surfaceFill);

            float scrollFrac = MobileSpeedCameras.isDebugNavPaused() ? 0f : ((now % 650L) / 650f);
            stemPaint.setStrokeWidth(2.5f * d);
            stemPaint.setColor(0xDDF1F3F4);
            for (int i = 0; i < 6; i++) {
                float t0 = (i + scrollFrac) / 6f;
                float t1 = t0 + 0.08f;
                if (t0 >= 1f) continue;
                float p0 = t0 * t0;
                float p1 = Math.min(1f, t1 * t1);
                c.drawLine(farX + (nearX - farX) * p0, farY + (nearY - farY) * p0,
                        farX + (nearX - farX) * p1, farY + (nearY - farY) * p1, stemPaint);
            }

            float carY = nearY - 4f * d;
            surfaceFill.setColor(0xFFFFFFFF);
            c.drawCircle(nearX, carY, 17f * d, surfaceFill);
            arrowPath.reset();
            arrowPath.moveTo(nearX, carY - 11f * d);
            arrowPath.lineTo(nearX + 9f * d, carY + 9f * d);
            arrowPath.lineTo(nearX, carY + 5f * d);
            arrowPath.lineTo(nearX - 9f * d, carY + 9f * d);
            arrowPath.close();
            surfaceFill.setColor(0xFF1A73E8);
            c.drawPath(arrowPath, surfaceFill);
        }
    }



    // ---- 4. Split-Second Crimson Screen Flash -----------------------------------------

    private static final class RedAlertFlashView extends View implements Choreographer.FrameCallback {
        private final float d;
        private final Paint vignettePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int gradW, gradH;
        private boolean running;

        RedAlertFlashView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            vignettePaint.setStyle(Paint.Style.FILL);
            edgePaint.setStyle(Paint.Style.STROKE);
        }

        void syncFrames() {
            long now = SystemClock.elapsedRealtime();
            boolean activeFlash = redFlashStartElapsed > 0L && (now - redFlashStartElapsed) < RED_FLASH_DURATION_MS;
            if (activeFlash && !running) {
                running = true;
                Choreographer.getInstance().postFrameCallback(this);
            }
            invalidate();
        }

        void stopFrames() {
            running = false;
            try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!running || !isAttachedToWindow()) {
                running = false;
                return;
            }
            long now = SystemClock.elapsedRealtime();
            boolean activeFlash = redFlashStartElapsed > 0L && (now - redFlashStartElapsed) < RED_FLASH_DURATION_MS;
            invalidate();
            if (activeFlash) {
                Choreographer.getInstance().postFrameCallback(this);
            } else {
                running = false;
                detachView(this);
                if (redFlashView == this) redFlashView = null;
            }
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            return false;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            if (w != gradW || h != gradH) {
                gradW = w;
                gradH = h;
                float radius = (float) Math.hypot(w * 0.5f, h * 0.5f);
                vignettePaint.setShader(new RadialGradient(
                        w * 0.5f, h * 0.5f, radius,
                        new int[]{0x00D93025, 0x00D93025, 0x60D93025, 0xC8D93025},
                        new float[]{0.0f, 0.48f, 0.78f, 1.0f},
                        Shader.TileMode.CLAMP));
            }

            long now = SystemClock.elapsedRealtime();
            long age = now - redFlashStartElapsed;
            float flashWeight = 0f;
            if (redFlashStartElapsed > 0L && age >= 0L && age < RED_FLASH_DURATION_MS) {
                if (age < 75L) {
                    flashWeight = age / 75f;
                } else {
                    float t = (age - 75f) / (float) (RED_FLASH_DURATION_MS - 75L);
                    flashWeight = (float) Math.pow(Math.max(0f, 1f - t), 1.85);
                }
            }

            if (flashWeight > 0.01f) {
                vignettePaint.setAlpha(Math.round(flashWeight * 210f));
                canvas.drawRect(0f, 0f, w, h, vignettePaint);

                int borderA = Math.round(flashWeight * 200f);
                edgePaint.setStrokeWidth(5.0f * d);
                edgePaint.setColor((borderA << 24) | 0x00EA4335);
                canvas.drawRect(0f, 0f, w, h, edgePaint);
            }
        }
    }

    // ---- 5. Sleek Google Maps Material 3 Navigation & Watcher Alert Card --------------

    private static final class NavAlertView extends View implements Choreographer.FrameCallback {
        private final float d;
        private final Paint cardBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint cardBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowOuter = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowInner = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint roundelFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint roundelRing = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint roundelText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint kickerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint distPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint approxSubPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint progressTrack = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint progressFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();
        private final RectF pillRect = new RectF();
        private final RectF barRect = new RectF();
        private final Paint.FontMetrics fm = new Paint.FontMetrics();
        private final StringBuilder subBuf = new StringBuilder(64);
        private boolean animLoop;
        private long lastAlertDrawElapsed = 0L;
        private float visualProg = Float.NaN;
        private String lastProgCamId = "";
        private long lastProgFrameMs = 0L;

        NavAlertView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            cardBg.setStyle(Paint.Style.FILL);
            cardBorder.setStyle(Paint.Style.STROKE);
            cardBorder.setStrokeWidth(1.0f * d);

            shadowOuter.setStyle(Paint.Style.FILL);
            shadowOuter.setColor(0x1C000000);
            shadowInner.setStyle(Paint.Style.FILL);
            shadowInner.setColor(0x24000000);

            roundelFill.setStyle(Paint.Style.FILL);
            roundelFill.setColor(0xFFFFFFFF);
            roundelRing.setStyle(Paint.Style.STROKE);
            roundelRing.setStrokeWidth(4.0f * d);

            roundelText.setColor(0xFF1F1F1F);
            roundelText.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            roundelText.setTextAlign(Paint.Align.CENTER);

            kickerPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            kickerPaint.setTextSize(11.0f * d);

            titlePaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            titlePaint.setTextSize(15.2f * d);

            subPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
            subPaint.setTextSize(11.6f * d);

            pillFill.setStyle(Paint.Style.FILL);
            distPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            distPaint.setTextSize(15.5f * d);
            distPaint.setTextAlign(Paint.Align.CENTER);

            approxSubPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            approxSubPaint.setTextSize(8.8f * d);
            approxSubPaint.setTextAlign(Paint.Align.CENTER);

            progressTrack.setStyle(Paint.Style.FILL);
            progressFill.setStyle(Paint.Style.FILL);
        }

        void syncFrames() {
            boolean showPassed = MobileSpeedCameras.isExactStationaryCamera(activeAlertCam) && activeAlertPassed;
            boolean need = activeAlertCam != null && !showPassed;
            if (need && !animLoop) {
                animLoop = true;
                Choreographer.getInstance().postFrameCallback(this);
            }
            invalidate();
        }

        void stopFrames() {
            animLoop = false;
            try { Choreographer.getInstance().removeFrameCallback(this); } catch (Throwable ignored) {}
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            if (!animLoop || !isAttachedToWindow() || activeAlertCam == null) {
                animLoop = false;
                return;
            }
            long now = SystemClock.elapsedRealtime();
            boolean imminent = activeAlertDistM <= 220.0;
            long minStep = MobileSpeedCameras.BATTERY_SAVER
                    ? (imminent ? 32L : 140L)
                    : (imminent ? 0L : 80L);
            if (minStep == 0L || (now - lastAlertDrawElapsed) >= minStep) {
                lastAlertDrawElapsed = now;
                invalidate();
            }
            boolean showPassed = MobileSpeedCameras.isExactStationaryCamera(activeAlertCam) && activeAlertPassed;
            if (!showPassed) {
                Choreographer.getInstance().postFrameCallback(this);
            } else {
                animLoop = false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                if (activeAlertCam != null) dismissedAlertId = activeAlertCam.id;
                boolean wasWatcher = watcherAlertMode;
                MobileSpeedCameras.clearWatcherWake();
                clearNavAlertOnMain();
                if (wasWatcher) {
                    spotlightOpen = false;
                    syncUiNow();
                }
                return true;
            }
            return e.getActionMasked() == MotionEvent.ACTION_DOWN;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            MobileSpeedCameras.MobileCamera cam = activeAlertCam;
            if (cam == null) return;
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            long now = SystemClock.elapsedRealtime();
            boolean dark = watcherAlertMode ? isMainMapDark(getContext()) : Shapes.navDarkScheme();
            boolean exactFixed = MobileSpeedCameras.isExactStationaryCamera(cam);
            boolean showPassed = !watcherAlertMode && exactFixed && activeAlertPassed;
            double liveDistM = showPassed
                    ? 0.0
                    : (watcherAlertMode
                        ? MobileSpeedCameras.activeWatcherWakeDistM()
                        : MobileSpeedCameras.getSmoothedNavAlertDistM());
            double railScaleM = watcherAlertMode
                    ? Math.max(500.0, MobileSpeedCameras.activeWatcherLookaheadM())
                    : Math.max(500.0, MobileSpeedCameras.getActiveWarnRailScaleM());
            float speedMs = MobileSpeedCameras.getCurrentNavSpeedMs();
            boolean imminent = !showPassed && liveDistM <= 220.0;

            float inset = 4.0f * d;
            cardRect.set(inset, inset * 0.5f, w - inset, h - inset * 1.25f);
            float cr = Shapes.RECT ? Math.min(Shapes.r(), 16f * d) : 22f * d;

            // Layered soft ambient elevation shadow matching Google Maps' floating cards
            canvas.drawRoundRect(cardRect.left - 1f * d, cardRect.top + 3.0f * d,
                    cardRect.right + 1f * d, cardRect.bottom + 4.0f * d, cr + 1f * d, cr + 1f * d, shadowOuter);
            canvas.drawRoundRect(cardRect.left, cardRect.top + 1.5f * d,
                    cardRect.right, cardRect.bottom + 2.0f * d, cr, cr, shadowInner);

            // Clean Material 3 surface (white / neutral dark / OLED black)
            if (dark) {
                cardBg.setColor(Shapes.BLACK ? 0xF7000000 : 0xF71E2022);
            } else {
                cardBg.setColor(0xFCFFFFFF);
            }
            canvas.drawRoundRect(cardRect, cr, cr, cardBg);

            // Subtle hairline border (softly breathes Google Red only when imminent)
            if (showPassed) {
                cardBorder.setStrokeWidth(1.2f * d);
                cardBorder.setColor(dark ? 0x8081C995 : 0x661E8E3E);
            } else if (imminent) {
                float pulse = 0.5f + 0.5f * (float) Math.sin((now % 920L) / 920.0 * Math.PI * 2.0);
                int ba = Math.round(115f + 100f * pulse);
                cardBorder.setStrokeWidth(1.5f * d);
                cardBorder.setColor((ba << 24) | 0x00D93025);
            } else {
                cardBorder.setStrokeWidth(1.0f * d);
                cardBorder.setColor(dark ? 0x24FFFFFF : 0x16000000);
            }
            canvas.drawRoundRect(cardRect, cr, cr, cardBorder);

            float contentMidY = cardRect.centerY() - 2.0f * d;

            // Left: Crisp white speed-limit roundel
            float r = Math.min(20.5f * d, (cardRect.height() - 20f * d) * 0.5f);
            float rcx = cardRect.left + 13f * d + r;
            float rcy = contentMidY;
            int ringColor = showPassed
                    ? 0xFF1E8E3E
                    : (cam.kind == MobileSpeedCameras.KIND_POLICE ? 0xFF1A73E8 : 0xFFD93025);
            canvas.drawCircle(rcx, rcy + 1.0f * d, r + 0.8f * d, shadowInner);
            canvas.drawCircle(rcx, rcy, r, roundelFill);
            roundelRing.setColor(ringColor);
            canvas.drawCircle(rcx, rcy, r - 2.0f * d, roundelRing);
            String glyph = showPassed ? "\u2713" : cam.badgeGlyph;
            roundelText.setColor(showPassed ? 0xFF1E8E3E : 0xFF1F1F1F);
            roundelText.setTextSize((glyph.length() >= 3 ? 13.5f : 16.5f) * d);
            roundelText.getFontMetrics(fm);
            canvas.drawText(glyph, rcx, rcy - (fm.ascent + fm.descent) * 0.5f, roundelText);

            // Right: Sleek tonal-to-vivid Material 3 distance pill
            String distStr = showPassed
                    ? "Passed"
                    : ((exactFixed ? "" : "~") + formatAlertDistance(liveDistM));
            distPaint.setTextSize((exactFixed || showPassed) ? 15.5f * d : 14.5f * d);
            float distW = Math.round(82f * d);
            float distH = (!exactFixed && !showPassed) ? 40f * d : 36f * d;
            float pRight = cardRect.right - 12f * d;
            float pLeft = pRight - distW;
            pillRect.set(pLeft, rcy - distH * 0.5f, pRight, rcy + distH * 0.5f);
            float pcr = Shapes.RECT ? Math.min(Shapes.r(), distH * 0.36f) : distH * 0.5f;

            if (showPassed) {
                pillFill.setColor(0xFF1E8E3E);
                distPaint.setColor(0xFFFFFFFF);
            } else if (imminent) {
                pillFill.setColor(0xFFD93025);
                distPaint.setColor(0xFFFFFFFF);
                approxSubPaint.setColor(0xE6FAD2CF);
            } else if (dark) {
                pillFill.setColor(0xFF3A1D1E);
                distPaint.setColor(0xFFF6AEA9);
                approxSubPaint.setColor(0xCCF28B82);
            } else {
                pillFill.setColor(0xFFFCE8E6);
                distPaint.setColor(0xFFB31412);
                approxSubPaint.setColor(0xCCC5221F);
            }
            canvas.drawRoundRect(pillRect, pcr, pcr, pillFill);

            distPaint.getFontMetrics(fm);
            if (!exactFixed && !showPassed) {
                canvas.drawText(distStr, pillRect.centerX(), rcy - 4.5f * d - (fm.ascent + fm.descent) * 0.5f, distPaint);
                approxSubPaint.getFontMetrics(fm);
                canvas.drawText("approx.", pillRect.centerX(), rcy + 10.5f * d - (fm.ascent + fm.descent) * 0.5f, approxSubPaint);
            } else {
                canvas.drawText(distStr, pillRect.centerX(), rcy - (fm.ascent + fm.descent) * 0.5f, distPaint);
            }

            // Center text column: natural-case kicker, crisp title, quiet metadata
            float textLeft = rcx + r + 12f * d;
            float maxTextW = Math.max(48f * d, pLeft - textLeft - 10f * d);

            String kicker;
            if (showPassed) {
                kicker = "Camera passed";
                kickerPaint.setColor(dark ? 0xFF81C995 : 0xFF1E8E3E);
            } else if (watcherAlertMode) {
                kicker = "Watcher \u00B7 Road ahead";
                kickerPaint.setColor(dark ? 0xFFF28B82 : 0xFFC5221F);
            } else if (exactFixed) {
                kicker = activeAlertOnRoute ? "Fixed camera \u00B7 On route" : "Fixed camera \u00B7 Ahead";
                kickerPaint.setColor(dark ? 0xFFF28B82 : 0xFFC5221F);
            } else {
                kicker = activeAlertOnRoute ? "Mobile trap \u00B7 On route" : "Mobile trap \u00B7 Ahead";
                kickerPaint.setColor(dark ? 0xFFF28B82 : 0xFFC5221F);
            }
            kicker = ellipsize(kicker, kickerPaint, maxTextW);
            canvas.drawText(kicker, textLeft, rcy - 14.5f * d, kickerPaint);

            String title = shortKindTitle(cam.kind);
            title = ellipsize(title, titlePaint, maxTextW);
            titlePaint.setColor(dark ? 0xFFF1F3F4 : 0xFF1F1F1F);
            canvas.drawText(title, textLeft, rcy + 3.5f * d, titlePaint);

            subBuf.setLength(0);
            if (!showPassed && speedMs >= 4.0f && liveDistM >= 20.0) {
                int etaSec = Math.max(1, (int) Math.round(liveDistM / speedMs));
                subBuf.append("~").append(etaSec).append(" s");
            }
            if (cam.confirmations > 0) {
                if (subBuf.length() > 0) subBuf.append(" \u00B7 ");
                subBuf.append(cam.confirmations).append(" confirmed");
            }
            if (!cam.street.isEmpty()) {
                if (subBuf.length() > 0) subBuf.append(" \u00B7 ");
                subBuf.append(cam.street);
            }
            if (subBuf.length() == 0) subBuf.append("Tap to dismiss");
            String sub = ellipsize(subBuf.toString(), subPaint, maxTextW);
            subPaint.setColor(dark ? 0xFFBDC1C6 : 0xFF5F6368);
            canvas.drawText(sub, textLeft, rcy + 19.5f * d, subPaint);

            // Delicate bottom approach progress rail with silky exponential glide
            float targetProg = showPassed ? 1f : (float) Math.max(0.04, Math.min(1.0, 1.0 - (liveDistM / railScaleM)));
            if (!cam.id.equals(lastProgCamId) || Float.isNaN(visualProg)) {
                lastProgCamId = cam.id;
                visualProg = targetProg;
                lastProgFrameMs = now;
            } else {
                long dt = Math.max(1L, Math.min(140L, now - lastProgFrameMs));
                lastProgFrameMs = now;
                visualProg += (targetProg - visualProg) * Math.min(1f, dt / 150f);
            }
            float prog = Math.max(0.04f, Math.min(1.0f, visualProg));
            float barL = cardRect.left + 16f * d;
            float barR = cardRect.right - 16f * d;
            float barB = cardRect.bottom - 5.5f * d;
            float barT = barB - 2.5f * d;
            barRect.set(barL, barT, barR, barB);
            progressTrack.setColor(dark ? 0x1FFFFFFF : 0x14000000);
            canvas.drawRoundRect(barRect, 1.5f * d, 1.5f * d, progressTrack);
            barRect.set(barL, barT, barL + (barR - barL) * prog, barB);
            progressFill.setColor(showPassed ? 0xFF1E8E3E : (imminent ? 0xFFD93025 : 0xFFEA4335));
            canvas.drawRoundRect(barRect, 1.5f * d, 1.5f * d, progressFill);
        }
    }

    // ---- 5b. Pure OLED 1 Hz Monochrome Speed Trap Card for Google Maps MinMode ---------

    /**
     * Ultra-low-power, 100% pure black-and-white OLED speed trap card rendered inside
     * Google Maps' 1 Hz Power Saving navigation screen (MinModeActivity BurnInLayout).
     * Touch-transparent (so tapping anywhere still exits MinMode) and driven strictly at 1 Hz
     * without any Choreographer loop.
     */
    private static final class MinModeTrapBannerView extends View {
        private final float d;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint roundelRing = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint roundelText = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pillBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint distPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barTrack = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();
        private final RectF pillRect = new RectF();
        private final RectF barRect = new RectF();
        private final Paint.FontMetrics fm = new Paint.FontMetrics();
        private final StringBuilder subBuf = new StringBuilder(64);

        MinModeTrapBannerView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setColor(0xFF000000);

            borderPaint.setStyle(Paint.Style.STROKE);

            roundelRing.setStyle(Paint.Style.STROKE);
            roundelRing.setStrokeWidth(3.0f * d);
            roundelRing.setColor(0xFFFFFFFF);

            roundelText.setColor(0xFFFFFFFF);
            roundelText.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            roundelText.setTextAlign(Paint.Align.CENTER);

            titlePaint.setColor(0xFFFFFFFF);
            titlePaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            titlePaint.setTextSize(14.5f * d);

            subPaint.setColor(0xFFBDC1C6);
            subPaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL));
            subPaint.setTextSize(11.2f * d);

            pillBg.setStyle(Paint.Style.FILL);
            pillBorder.setStyle(Paint.Style.STROKE);
            pillBorder.setStrokeWidth(1.5f * d);

            distPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            distPaint.setTextSize(14.8f * d);
            distPaint.setTextAlign(Paint.Align.CENTER);

            barTrack.setStyle(Paint.Style.FILL);
            barTrack.setColor(0xFF3C4043);
            barFill.setStyle(Paint.Style.FILL);
            barFill.setColor(0xFFFFFFFF);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            return false; // Let taps pass straight through to MinModeActivity's gesture detector
        }

        @Override
        protected void onDraw(Canvas canvas) {
            MobileSpeedCameras.MobileCamera cam = activeAlertCam;
            if (cam == null) return;
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            boolean exactFixed = MobileSpeedCameras.isExactStationaryCamera(cam);
            boolean showPassed = exactFixed && activeAlertPassed;
            double liveDistM = showPassed ? 0.0 : MobileSpeedCameras.getSmoothedNavAlertDistM();
            double railScaleM = Math.max(500.0, MobileSpeedCameras.getActiveWarnRailScaleM());
            float speedMs = MobileSpeedCameras.getCurrentNavSpeedMs();
            boolean imminent = !showPassed && liveDistM <= 220.0;

            float pad = 2.0f * d;
            cardRect.set(pad, pad, w - pad, h - pad);
            float cr = Shapes.RECT ? Math.min(Shapes.r(), 14f * d) : 16f * d;

            // Pure OLED black card with high-contrast monochrome white outline
            canvas.drawRoundRect(cardRect, cr, cr, bgPaint);
            borderPaint.setStrokeWidth((imminent ? 2.4f : 1.5f) * d);
            borderPaint.setColor(showPassed ? 0xFF9AA0A6 : 0xFFFFFFFF);
            canvas.drawRoundRect(cardRect, cr, cr, borderPaint);

            float cy = cardRect.centerY() - 2.0f * d;

            // Left: Pure white-on-black speed-limit roundel
            float r = Math.min(18.5f * d, (cardRect.height() - 18f * d) * 0.5f);
            float rcx = cardRect.left + 12f * d + r;
            roundelRing.setColor(showPassed ? 0xFF9AA0A6 : 0xFFFFFFFF);
            canvas.drawCircle(rcx, cy, r - 1.5f * d, roundelRing);
            String glyph = showPassed ? "\u2713" : cam.badgeGlyph;
            roundelText.setColor(showPassed ? 0xFF9AA0A6 : 0xFFFFFFFF);
            roundelText.setTextSize((glyph.length() >= 3 ? 12.2f : 15.0f) * d);
            roundelText.getFontMetrics(fm);
            canvas.drawText(glyph, rcx, cy - (fm.ascent + fm.descent) * 0.5f, roundelText);

            // Right: High-contrast monochrome distance chip (inverted white when <= 220 m imminent)
            String distStr = showPassed
                    ? "Passed"
                    : ((exactFixed ? "" : "~") + formatAlertDistance(liveDistM));
            float pillW = Math.round(76f * d);
            float pillH = Math.round(32f * d);
            float pRight = cardRect.right - 11f * d;
            float pLeft = pRight - pillW;
            pillRect.set(pLeft, cy - pillH * 0.5f, pRight, cy + pillH * 0.5f);
            float pcr = pillH * 0.5f;

            if (imminent) {
                pillBg.setColor(0xFFFFFFFF);
                pillBorder.setColor(0xFFFFFFFF);
                distPaint.setColor(0xFF000000);
            } else {
                pillBg.setColor(0xFF000000);
                pillBorder.setColor(showPassed ? 0xFF9AA0A6 : 0xFFFFFFFF);
                distPaint.setColor(showPassed ? 0xFF9AA0A6 : 0xFFFFFFFF);
            }
            canvas.drawRoundRect(pillRect, pcr, pcr, pillBg);
            canvas.drawRoundRect(pillRect, pcr, pcr, pillBorder);
            distPaint.getFontMetrics(fm);
            canvas.drawText(distStr, pillRect.centerX(), cy - (fm.ascent + fm.descent) * 0.5f, distPaint);

            // Center: Crisp monochrome title & subtitle
            float textLeft = rcx + r + 11f * d;
            float maxTextW = Math.max(40f * d, pLeft - textLeft - 8f * d);
            String title = showPassed ? "Camera passed" : shortKindTitle(cam.kind);
            canvas.drawText(ellipsize(title, titlePaint, maxTextW), textLeft, cy - 3.5f * d, titlePaint);

            subBuf.setLength(0);
            if (!showPassed) {
                subBuf.append(activeAlertOnRoute ? "On route" : "Ahead");
                if (speedMs >= 4.0f && liveDistM >= 20.0) {
                    int etaSec = Math.max(1, (int) Math.round(liveDistM / speedMs));
                    subBuf.append(" \u00B7 ~").append(etaSec).append(" s");
                }
            }
            if (!cam.street.isEmpty()) {
                if (subBuf.length() > 0) subBuf.append(" \u00B7 ");
                subBuf.append(cam.street);
            }
            if (subBuf.length() > 0) {
                canvas.drawText(ellipsize(subBuf.toString(), subPaint, maxTextW), textLeft, cy + 13.5f * d, subPaint);
            }

            // Bottom: 2 dp monochrome progress line
            float prog = showPassed ? 1f : (float) Math.max(0.04, Math.min(1.0, 1.0 - (liveDistM / railScaleM)));
            float barL = cardRect.left + 14f * d;
            float barR = cardRect.right - 14f * d;
            float barB = cardRect.bottom - 5.0f * d;
            float barT = barB - 2.0f * d;
            barRect.set(barL, barT, barR, barB);
            canvas.drawRoundRect(barRect, 1.0f * d, 1.0f * d, barTrack);
            barRect.set(barL, barT, barL + (barR - barL) * prog, barB);
            barFill.setColor(showPassed ? 0xFF9AA0A6 : 0xFFFFFFFF);
            canvas.drawRoundRect(barRect, 1.0f * d, 1.0f * d, barFill);
        }
    }

    // ---- 6. Projection & Camera Debug HUD + Test Navigation Control Bar ---------------

    private static final class DebugHudView extends View {
        private final float d;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF cardRect = new RectF();

        DebugHudView(Context ctx) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setColor(0xE816181C);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(1.0f * d);
            borderPaint.setColor(0x2EFFFFFF);
            textPaint.setColor(0xFFE3E3E3);
            textPaint.setTypeface(Typeface.MONOSPACE);
            textPaint.setTextSize(9.8f * d);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            return false;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;

            ViewGroup decor = getParent() instanceof ViewGroup ? (ViewGroup) getParent() : null;
            MobileSpeedCameras.MapViewport vp = MobileSpeedCameras.readMapViewportOnly(decor);
            String info = MobileSpeedCameras.buildDebugHudText(
                    vp,
                    decor != null ? decor.getWidth() : w,
                    decor != null ? decor.getHeight() : h);

            float cr = Shapes.RECT ? Math.min(Shapes.r(), 10f * d) : 14f * d;
            cardRect.set(1f * d, 1f * d, w - 1f * d, h - 1f * d);
            canvas.drawRoundRect(cardRect, cr, cr, bgPaint);
            canvas.drawRoundRect(cardRect, cr, cr, borderPaint);

            String[] lines = info.split("\n");
            float padX = 10f * d;
            float lineH = 14.2f * d;
            float y = 16.5f * d;
            for (int i = 0; i < lines.length && y < h - 4f * d; i++) {
                String line = ellipsize(lines[i], textPaint, w - padX * 2f);
                canvas.drawText(line, padX, y, textPaint);
                y += lineH;
            }
        }
    }

    private static final class DebugNavBarView extends LinearLayout {
        private final TextView statusTv;
        private final TextView pauseBtn;

        DebugNavBarView(Context ctx) {
            super(ctx);
            float d = ctx.getResources().getDisplayMetrics().density;
            boolean dark = Shapes.navDarkScheme();
            setOrientation(VERTICAL);
            setClickable(true);
            setFocusable(true);
            int padH = Math.round(12f * d);
            int padV = Math.round(10f * d);
            setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setColor(dark ? (Shapes.BLACK ? 0xF5000000 : 0xF51E2022) : 0xFAFFFFFF);
            bg.setStroke(Math.max(1, Math.round(1.0f * d)), dark ? 0x26FFFFFF : 0x1A000000);
            bg.setCornerRadius(Shapes.RECT ? Math.min(Shapes.r(), 16f * d) : 22f * d);
            setBackground(bg);
            setElevation(8f * d);

            statusTv = new TextView(ctx);
            statusTv.setTextColor(dark ? 0xFFE3E3E3 : 0xFF1F1F1F);
            statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            statusTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            statusTv.setGravity(Gravity.CENTER_HORIZONTAL);
            statusTv.setPadding(0, 0, 0, Math.round(8f * d));
            addView(statusTv, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER);

            int btnBg = dark ? 0xFF2D2F33 : 0xFFF1F3F4;
            int btnFg = dark ? 0xFFE3E3E3 : 0xFF1F1F1F;
            row.addView(makeBtn(ctx, d, "Restart", btnBg, btnFg, 1.0f, DebugNavActionListener.ACT_RESTART));
            pauseBtn = makeBtn(ctx, d, "Pause", btnBg, btnFg, 1.0f, DebugNavActionListener.ACT_PAUSE);
            row.addView(pauseBtn);
            row.addView(makeBtn(ctx, d, "Trap", btnBg, btnFg, 0.9f, DebugNavActionListener.ACT_SCENARIO));
            row.addView(makeBtn(ctx, d, "-20", btnBg, btnFg, 0.8f, DebugNavActionListener.ACT_SLOWER));
            row.addView(makeBtn(ctx, d, "+20", btnBg, btnFg, 0.8f, DebugNavActionListener.ACT_FASTER));
            row.addView(makeBtn(ctx, d, "Exit", 0xFFD93025, 0xFFFFFFFF, 1.15f, DebugNavActionListener.ACT_EXIT));

            addView(row, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            syncLabel();
        }

        private static TextView makeBtn(Context ctx, float d, String label, int fillColor, int textColor, float weight, int action) {
            TextView tv = new TextView(ctx);
            tv.setText(label);
            tv.setTextColor(textColor);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.8f);
            tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(Math.round(4f * d), Math.round(9f * d), Math.round(4f * d), Math.round(9f * d));

            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.RECTANGLE);
            gd.setColor(fillColor);
            gd.setCornerRadius(Shapes.RECT ? Math.min(Shapes.r(), 10f * d) : 16f * d);
            tv.setBackground(gd);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
            int m = Math.round(3f * d);
            lp.setMargins(m, 0, m, 0);
            tv.setLayoutParams(lp);
            tv.setOnClickListener(new DebugNavActionListener(action));
            return tv;
        }

        void syncLabel() {
            statusTv.setText(MobileSpeedCameras.debugNavStatusLine());
            pauseBtn.setText(MobileSpeedCameras.isDebugNavPaused() ? "Play" : "Pause");
        }
    }

    // ---- shared formatting helpers -----------------------------------------------------

    private static String extractDigits(String vmax) {
        if (vmax == null || vmax.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vmax.length(); i++) {
            char ch = vmax.charAt(i);
            if (ch >= '0' && ch <= '9') sb.append(ch);
            else if (sb.length() > 0) break;
        }
        return sb.toString();
    }

    private static String shortBadgeCode(int kind) {
        switch (kind) {
            case MobileSpeedCameras.KIND_TRAILER: return "TRL";
            case MobileSpeedCameras.KIND_MOBILE_REDLIGHT: return "RL";
            case MobileSpeedCameras.KIND_MOBILE_DISTANCE: return "DST";
            case MobileSpeedCameras.KIND_POLICE: return "POL";
            case MobileSpeedCameras.KIND_FIXED_SPEED: return "FIX";
            default: return "CAM";
        }
    }

    private static String shortKindTitle(int kind) {
        switch (kind) {
            case MobileSpeedCameras.KIND_TRAILER: return "Enforcement trailer";
            case MobileSpeedCameras.KIND_MOBILE_REDLIGHT: return "Red-light camera";
            case MobileSpeedCameras.KIND_MOBILE_DISTANCE: return "Distance trap";
            case MobileSpeedCameras.KIND_POLICE: return "Police report";
            case MobileSpeedCameras.KIND_FIXED_SPEED: return "Fixed / section cam";
            default: return "Mobile speed trap";
        }
    }

    private static String formatAlertDistance(double meters) {
        if (meters >= 1000.0) {
            return String.format(java.util.Locale.ROOT, "%.1f km", meters / 1000.0);
        }
        int rounded = Math.max(10, (int) (Math.round(meters / 10.0) * 10L));
        return rounded + " m";
    }

    private static String ellipsize(String s, Paint p, float maxW) {
        if (p.measureText(s) <= maxW) return s;
        String ell = "…";
        int hi = s.length();
        while (hi > 1 && p.measureText(s, 0, hi) + p.measureText(ell) > maxW) {
            hi--;
        }
        return s.substring(0, hi) + ell;
    }
}
