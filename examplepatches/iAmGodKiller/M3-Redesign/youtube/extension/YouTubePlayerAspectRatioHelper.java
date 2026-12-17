package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Matrix;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Restructures YouTube's inline watch player window aspect ratio (phones and tablets) so
 * non-16:9 videos (e.g. 2:1 / 18:9, 21:9 cinema, or taller 4:3 / 1:1 videos) do not sit
 * boxed inside a rigid 16:9 frame with black letterbox bars above and below while watching
 * in portrait, and shifts the metadata/comments/Up Next panels flush to the restructured
 * player bottom edge with zero layout flash.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class YouTubePlayerAspectRatioHelper {

    private static final int TABLET_MIN_WIDTH_DP = 600;
    private static final int MAX_TREE_DEPTH = 14;
    private static final int MIN_PLAYER_HEIGHT_DP = 120;
    private static final int MIN_BELOW_PANEL_HEIGHT_DP = 100;
    private static final int MAX_MINIPLAYER_TOP_MARGIN_DP = 72;
    private static final int SIBLING_ADJACENCY_TOLERANCE_DP = 14;
    private static final int SIDE_EDGE_MARGIN_DP = 40;

    private static final float ASPECT_16_9 = 16.0f / 9.0f;
    private static final float MIN_VALID_RATIO = 0.75f;
    private static final float MAX_VALID_RATIO = 2.75f;
    private static final float MAX_WIDE_RATIO_CAP = 2.85f;
    private static final float DELTA_EPSILON_PX = 2.0f;

    private static final String[] WATCH_ROOT_NAMES = {
            "next_gen_watch_layout",
            "next_gen_watch_container",
            "watch_while_layout"
    };

    private static final String[] PLAYER_CONTAINER_NAMES = {
            "watch_player",
            "player_fragment_container",
            "player_view",
            "youtube_player_view"
    };

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<Activity, ActivityAspectState> STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile boolean patchIncluded;
    private static volatile boolean lifecycleRegistered;
    private static volatile boolean idsResolved;
    private static int[] watchRootIds = new int[0];
    private static int[] playerContainerIds = new int[0];
    private static WeakReference<Activity> activeActivityRef = new WeakReference<>(null);

    private YouTubePlayerAspectRatioHelper() {
    }

    private static final class ActivityAspectState {
        final WeakReference<Activity> activityRef;
        boolean resumed;
        boolean listenersAttached;
        boolean applyingLayout;

        WeakReference<View> decorRef = new WeakReference<>(null);
        WeakReference<ViewGroup> watchRootRef = new WeakReference<>(null);
        WeakReference<View> playerViewRef = new WeakReference<>(null);
        WeakReference<View> videoSurfaceRef = new WeakReference<>(null);

        final List<WeakReference<View>> adjustedBelowPanels = new ArrayList<>();
        final Matrix tmpMatrix = new Matrix();
        final float[] tmpMatrixValues = new float[9];

        int lastAppliedPlayerTop = -1;
        int lastAppliedPlayerHeight = -1;
        int lastNativePlayerBottom = -1;

        @Nullable
        ViewTreeObserver.OnPreDrawListener preDrawListener;
        @Nullable
        View.OnLayoutChangeListener surfaceLayoutListener;

        ActivityAspectState(Activity activity) {
            this.activityRef = new WeakReference<>(activity);
        }
    }

    private static boolean isEnabled() {
        return patchIncluded && YouTubeAddonSettings.PLAYER_ASPECT_RATIO_ENABLED.get();
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Portrait player aspect ratio".
     * When disabled in settings, attaches zero view or pre-draw listeners.
     */
    private static volatile String lastDebugSignature = "";

    private static void logDebugOnce(String signature, String message) {
        if (!signature.equals(lastDebugSignature)) {
            lastDebugSignature = signature;
            Logger.printDebug(() -> "[AspectRatio] " + message);
        }
    }

    public static void onPlayerAspectRatioEnabled(@Nullable Activity activity) {
        try {
            patchIncluded = true;
            if (activity == null) {
                return;
            }
            activeActivityRef = new WeakReference<>(activity);
            ensureLifecycleCallbacks(activity);
            Logger.printDebug(() -> "[AspectRatio] Hooked MainActivity.onCreate enabled="
                    + YouTubeAddonSettings.PLAYER_ASPECT_RATIO_ENABLED.get()
                    + " mode=" + YouTubeAddonSettings.PLAYER_ASPECT_RATIO_MODE.get());
            if (!YouTubeAddonSettings.PLAYER_ASPECT_RATIO_ENABLED.get()) {
                return;
            }
            ActivityAspectState state = getOrCreateState(activity);
            state.resumed = true;
            attachListenersIfNeeded(activity, state);
        } catch (Exception ex) {
            Logger.printException(() -> "onPlayerAspectRatioEnabled failure", ex);
        }
    }

    /**
     * Called by {@link YouTubeAddonSettings} whenever any aspect ratio setting changes live.
     */
    public static void refreshFromSettings() {
        MAIN_HANDLER.post(() -> {
            try {
                lastDebugSignature = "";
                if (!isEnabled()) {
                    teardownAllActivities();
                    return;
                }
                Activity activity = activeActivityRef.get();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    ActivityAspectState state = getOrCreateState(activity);
                    state.resumed = true;
                    state.lastAppliedPlayerHeight = -1;
                    state.lastAppliedPlayerTop = -1;
                    attachListenersIfNeeded(activity, state);
                    ViewGroup watchRoot = state.watchRootRef.get();
                    if (watchRoot != null && watchRoot.isAttachedToWindow()) {
                        watchRoot.requestLayout();
                    }
                    syncActivity(activity, state);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubePlayerAspectRatioHelper.refreshFromSettings failure", ex);
            }
        });
    }

    private static ActivityAspectState getOrCreateState(Activity activity) {
        synchronized (STATES) {
            ActivityAspectState state = STATES.get(activity);
            if (state == null) {
                state = new ActivityAspectState(activity);
                STATES.put(activity, state);
            }
            return state;
        }
    }

    private static void ensureLifecycleCallbacks(Activity activity) {
        if (lifecycleRegistered) {
            return;
        }
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (YouTubePlayerAspectRatioHelper.class) {
            if (lifecycleRegistered) {
                return;
            }
            lifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity act, @Nullable Bundle savedInstanceState) {
                }

                @Override
                public void onActivityStarted(Activity act) {
                }

                @Override
                public void onActivityResumed(Activity act) {
                    if (!isWatchHostActivity(act)) {
                        return;
                    }
                    activeActivityRef = new WeakReference<>(act);
                    if (!isEnabled()) {
                        return;
                    }
                    ActivityAspectState st = getOrCreateState(act);
                    st.resumed = true;
                    attachListenersIfNeeded(act, st);
                    MAIN_HANDLER.post(() -> {
                        if (isEnabled() && st.resumed) {
                            syncActivity(act, st);
                        }
                    });
                }

                @Override
                public void onActivityPaused(Activity act) {
                    ActivityAspectState st;
                    synchronized (STATES) {
                        st = STATES.get(act);
                    }
                    if (st != null) {
                        st.resumed = false;
                    }
                }

                @Override
                public void onActivityStopped(Activity act) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity act, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity act) {
                    ActivityAspectState st;
                    synchronized (STATES) {
                        st = STATES.remove(act);
                    }
                    if (st != null) {
                        teardownState(st, false);
                    }
                }
            });
        }
    }

    private static boolean isWatchHostActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.contains("WatchWhileActivity") || name.contains("MainActivity");
    }

    private static void resolveIdsOnce(Activity activity) {
        if (idsResolved) {
            return;
        }
        Resources res = activity.getResources();
        String pkg = activity.getPackageName();
        if (res == null || pkg == null) {
            return;
        }
        synchronized (YouTubePlayerAspectRatioHelper.class) {
            if (idsResolved) {
                return;
            }
            watchRootIds = resolveIds(res, pkg, WATCH_ROOT_NAMES);
            playerContainerIds = resolveIds(res, pkg, PLAYER_CONTAINER_NAMES);
            idsResolved = true;
        }
    }

    private static int[] resolveIds(Resources res, String pkg, String[] names) {
        int[] raw = new int[names.length];
        int count = 0;
        for (int i = 0; i < names.length; i++) {
            int id = res.getIdentifier(names[i], "id", pkg);
            if (id != 0) {
                raw[count++] = id;
            }
        }
        if (count == raw.length) {
            return raw;
        }
        int[] out = new int[count];
        System.arraycopy(raw, 0, out, 0, count);
        return out;
    }

    private static void attachListenersIfNeeded(Activity activity, ActivityAspectState state) {
        resolveIdsOnce(activity);
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null) {
            return;
        }
        if (state.listenersAttached && state.decorRef.get() == decor) {
            return;
        }
        detachListeners(state);

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        ViewTreeObserver.OnPreDrawListener preDraw = () -> {
            Activity act = actRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed() || !isEnabled() || !state.resumed) {
                return true;
            }
            if (state.applyingLayout) {
                return true;
            }
            try {
                syncActivity(act, state);
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubePlayerAspectRatioHelper onPreDraw failure", ex);
            }
            return true;
        };

        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(preDraw);
            state.preDrawListener = preDraw;
            state.decorRef = new WeakReference<>(decor);
            state.listenersAttached = true;
        }
    }

    private static void detachListeners(ActivityAspectState state) {
        View decor = state.decorRef.get();
        if (decor != null && state.preDrawListener != null) {
            try {
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(state.preDrawListener);
                }
            } catch (RuntimeException ignored) {
            }
        }
        detachSurfaceListener(state);
        state.decorRef = new WeakReference<>(null);
        state.preDrawListener = null;
        state.listenersAttached = false;
    }

    private static void detachSurfaceListener(ActivityAspectState state) {
        View prevSurface = state.videoSurfaceRef.get();
        if (prevSurface != null && state.surfaceLayoutListener != null) {
            prevSurface.removeOnLayoutChangeListener(state.surfaceLayoutListener);
        }
        state.videoSurfaceRef = new WeakReference<>(null);
        state.surfaceLayoutListener = null;
    }

    private static void teardownAllActivities() {
        List<ActivityAspectState> snapshot;
        synchronized (STATES) {
            snapshot = new ArrayList<>(STATES.values());
        }
        for (int i = 0; i < snapshot.size(); i++) {
            teardownState(snapshot.get(i), true);
        }
    }

    private static void teardownState(ActivityAspectState state, boolean requestRestoreLayout) {
        detachListeners(state);
        restoreBelowPanelTranslations(state);
        ViewGroup watchRoot = state.watchRootRef.get();
        if (requestRestoreLayout && watchRoot != null && watchRoot.isAttachedToWindow()) {
            watchRoot.requestLayout();
        }
        state.watchRootRef = new WeakReference<>(null);
        state.playerViewRef = new WeakReference<>(null);
        state.adjustedBelowPanels.clear();
        state.lastAppliedPlayerHeight = -1;
        state.lastAppliedPlayerTop = -1;
        state.lastNativePlayerBottom = -1;
    }

    // -------------------------------------------------------------------------
    // Core layout restructuring (phones + tablets, zero flicker)
    // -------------------------------------------------------------------------

    private static void syncActivity(Activity activity, ActivityAspectState state) {
        if (!isEnabled() || !state.resumed || isInPictureInPictureSafe(activity)) {
            return;
        }
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null || !decor.isShown() || decor.getWidth() <= 0 || decor.getHeight() <= 0) {
            return;
        }

        if (!shouldApplyForDeviceAndOrientation(activity, decor)) {
            logDebugOnce("skip_dev_orient", "Skipped: device/orientation guard decor="
                    + decor.getWidth() + "x" + decor.getHeight());
            resetTrackingIfPreviouslyApplied(state);
            return;
        }

        ViewGroup watchRoot = resolveWatchRoot(decor, state);
        if (watchRoot == null || !watchRoot.isShown() || watchRoot.getWidth() <= 0 || watchRoot.getHeight() <= 0) {
            logDebugOnce("skip_no_watchRoot", "No visible watchRoot found in decor="
                    + decor.getWidth() + "x" + decor.getHeight());
            resetTrackingIfPreviouslyApplied(state);
            return;
        }

        View playerChild = resolveDirectPlayerChild(watchRoot, state);
        if (playerChild == null) {
            logDebugOnce("skip_no_player_" + describeId(watchRoot),
                    "No playerChild in watchRoot=" + describeView(watchRoot)
                            + " children=" + describeChildren(watchRoot));
            resetTrackingIfPreviouslyApplied(state);
            return;
        }
        if (!isExpandedInlineWatchPlayer(watchRoot, playerChild, decor)) {
            logDebugOnce("skip_not_inline_" + playerChild.getWidth() + "x" + playerChild.getHeight(),
                    "Skipped playerChild (not inline expanded): " + describeView(playerChild)
                            + " in " + describeView(watchRoot));
            resetTrackingIfPreviouslyApplied(state);
            return;
        }

        View videoSurface = findVideoSurface(playerChild);
        if (videoSurface == null || !videoSurface.isShown()
                || videoSurface.getWidth() <= 0 || videoSurface.getHeight() <= 0) {
            logDebugOnce("skip_no_surface", "No visible videoSurface in playerChild=" + describeView(playerChild));
            return;
        }
        attachSurfaceListenerIfNeeded(state, videoSurface, watchRoot);

        float targetRatio = resolveTargetAspectRatio(state, videoSurface, playerChild);
        if (targetRatio <= 0f) {
            logDebugOnce("skip_ratio_0", "Invalid targetRatio surface=" + describeView(videoSurface));
            resetTrackingIfPreviouslyApplied(state);
            return;
        }

        Resources res = decor.getResources();
        int pLeft = playerChild.getLeft();
        int pTop = playerChild.getTop();
        int pRight = playerChild.getRight();
        int currentBottom = playerChild.getBottom();
        int playerW = pRight - pLeft;
        int currentH = currentBottom - pTop;

        int contentW = Math.max(1, playerW - playerChild.getPaddingLeft() - playerChild.getPaddingRight());
        int rawInnerH = Math.round(contentW / targetRatio);
        int desiredRawH = rawInnerH + playerChild.getPaddingTop() + playerChild.getPaddingBottom();

        int minAllowedH = Math.max(
                dpToPx(res, MIN_PLAYER_HEIGHT_DP),
                Math.round(contentW / MAX_WIDE_RATIO_CAP)
        );
        int maxPct = clampInt(YouTubeAddonSettings.PLAYER_ASPECT_RATIO_MAX_HEIGHT_PCT.get(), 35, 75);
        int maxAllowedH = Math.max(
                minAllowedH,
                Math.round(decor.getHeight() * (maxPct / 100.0f)) - Math.max(0, pTop)
        );
        int desiredH = clampInt(desiredRawH, minAllowedH, maxAllowedH);
        int desiredBottom = pTop + desiredH;

        int tolPx = dpToPx(res, 32);
        int minPanelH = dpToPx(res, MIN_BELOW_PANEL_HEIGHT_DP);

        if (state.lastAppliedPlayerHeight < 0 || currentH != state.lastAppliedPlayerHeight) {
            state.lastNativePlayerBottom = currentBottom;
        }

        int[] playerWinLoc = new int[2];
        playerChild.getLocationInWindow(playerWinLoc);
        int deltaFromNativeBottom = desiredH - (state.lastNativePlayerBottom - pTop);
        int nativePlayerWinBottom = playerWinLoc[1] + (state.lastNativePlayerBottom - pTop);
        int currentPlayerWinBottom = playerWinLoc[1] + currentH;
        int desiredPlayerWinBottom = playerWinLoc[1] + desiredH;

        List<View> belowPanels = collectBelowPlayerPanelsAcrossAncestors(
                watchRoot, playerChild, playerWinLoc[0], playerWinLoc[0] + playerW,
                nativePlayerWinBottom, currentPlayerWinBottom, desiredPlayerWinBottom, tolPx, minPanelH);

        logDebugOnce("active_" + currentH + "_" + desiredH + "_" + belowPanels.size(),
                "Applying: watchRoot=" + describeView(watchRoot)
                        + " playerChild=" + describeView(playerChild)
                        + " surface=" + describeView(videoSurface)
                        + " mode=" + YouTubeAddonSettings.PLAYER_ASPECT_RATIO_MODE.get()
                        + " ratio=" + targetRatio
                        + " h=" + currentH + "->" + desiredH
                        + " belowPanels=" + belowPanels.size()
                        + " watchChildren=" + describeChildren(watchRoot));

        if (Math.abs(currentH - desiredH) <= DELTA_EPSILON_PX && belowPanels.isEmpty()) {
            return;
        }

        boolean playerAlreadyAligned = Math.abs(currentH - desiredH) <= DELTA_EPSILON_PX
                && pTop == state.lastAppliedPlayerTop;
        boolean belowAlreadyAligned = true;
        int[] panelLoc = new int[2];
        for (int i = 0; i < belowPanels.size(); i++) {
            belowPanels.get(i).getLocationInWindow(panelLoc);
            if (Math.abs(panelLoc[1] - desiredPlayerWinBottom) > DELTA_EPSILON_PX) {
                belowAlreadyAligned = false;
                break;
            }
        }
        if (playerAlreadyAligned && belowAlreadyAligned) {
            return;
        }

        state.applyingLayout = true;
        try {
            if (Math.abs(currentH - desiredH) > DELTA_EPSILON_PX) {
                forceLayoutRecursive(playerChild, 0);
                playerChild.measure(
                        View.MeasureSpec.makeMeasureSpec(playerW, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(desiredH, View.MeasureSpec.EXACTLY)
                );
                playerChild.layout(pLeft, pTop, pRight, desiredBottom);
            }

            state.adjustedBelowPanels.clear();
            for (int i = 0; i < belowPanels.size(); i++) {
                View panel = belowPanels.get(i);
                state.adjustedBelowPanels.add(new WeakReference<>(panel));
                panel.getLocationInWindow(panelLoc);
                int shiftY = desiredPlayerWinBottom - panelLoc[1];
                if (Math.abs(shiftY) <= DELTA_EPSILON_PX) {
                    continue;
                }
                if (panel.getTop() < tolPx && Math.abs(panel.getTranslationY()) > minPanelH * 0.25f) {
                    // Panel is translationY-positioned by NextGenWatchLayout.
                    panel.setTranslationY(panel.getTranslationY() + shiftY);
                } else if (panel.getParent() == watchRoot) {
                    int sLeft = panel.getLeft();
                    int sRight = panel.getRight();
                    int sBottom = panel.getBottom();
                    int sWidth = Math.max(0, sRight - sLeft);
                    int targetTop = panel.getTop() + shiftY;
                    int newPanelH = Math.max(0, sBottom - targetTop);
                    if (sWidth > 0 && newPanelH > 0) {
                        forceLayoutRecursive(panel, 0);
                        panel.measure(
                                View.MeasureSpec.makeMeasureSpec(sWidth, View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(newPanelH, View.MeasureSpec.EXACTLY)
                        );
                        panel.layout(sLeft, targetTop, sRight, sBottom);
                    }
                } else {
                    panel.setTranslationY(panel.getTranslationY() + shiftY);
                }
            }

            state.lastAppliedPlayerTop = pTop;
            state.lastAppliedPlayerHeight = desiredH;
        } finally {
            state.applyingLayout = false;
        }
    }

    private static void forceLayoutRecursive(View v, int depth) {
        v.forceLayout();
        if (depth >= 5 || !(v instanceof ViewGroup vg)) {
            return;
        }
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() != View.GONE) {
                forceLayoutRecursive(c, depth + 1);
            }
        }
    }

    private static void restoreBelowPanelTranslations(ActivityAspectState state) {
        for (int i = 0; i < state.adjustedBelowPanels.size(); i++) {
            View p = state.adjustedBelowPanels.get(i).get();
            if (p != null && p.getTranslationY() != 0f) {
                p.setTranslationY(0f);
            }
        }
    }

    private static void resetTrackingIfPreviouslyApplied(ActivityAspectState state) {
        if (state.lastAppliedPlayerHeight >= 0) {
            restoreBelowPanelTranslations(state);
            ViewGroup watchRoot = state.watchRootRef.get();
            state.lastAppliedPlayerHeight = -1;
            state.lastAppliedPlayerTop = -1;
            state.lastNativePlayerBottom = -1;
            if (watchRoot != null && watchRoot.isAttachedToWindow()) {
                watchRoot.requestLayout();
            }
        }
    }

    private static boolean shouldApplyForDeviceAndOrientation(Activity activity, View decor) {
        Resources res = activity.getResources();
        if (res == null) {
            return false;
        }
        Configuration cfg = res.getConfiguration();
        DisplayMetrics dm = res.getDisplayMetrics();
        if (cfg == null || dm == null) {
            return false;
        }
        boolean tablet = cfg.smallestScreenWidthDp >= TABLET_MIN_WIDTH_DP;
        if (tablet && !YouTubeAddonSettings.PLAYER_ASPECT_RATIO_TABLETS.get()) {
            return false;
        }
        if (!tablet && !YouTubeAddonSettings.PLAYER_ASPECT_RATIO_MOBILE.get()) {
            return false;
        }
        if (YouTubeAddonSettings.PLAYER_ASPECT_RATIO_PORTRAIT_ONLY.get()) {
            return decor.getHeight() > decor.getWidth();
        }
        return true;
    }

    private static boolean isExpandedInlineWatchPlayer(ViewGroup watchRoot, View playerChild, View decor) {
        if (!playerChild.isShown()) {
            return false;
        }
        int pw = playerChild.getWidth();
        int ph = playerChild.getHeight();
        int rw = watchRoot.getWidth();
        if (pw <= 0 || ph <= 0 || rw <= 0) {
            return false;
        }

        if (ph >= decor.getHeight() * 0.80f) {
            return false;
        }

        Resources res = decor.getResources();
        if (pw < rw * 0.45f) {
            return false;
        }
        Configuration cfg = res.getConfiguration();
        boolean tablet = cfg != null && cfg.smallestScreenWidthDp >= TABLET_MIN_WIDTH_DP;
        if (!tablet && pw < rw * 0.82f) {
            return false;
        }
        int topInset = decor.getRootWindowInsets() != null
                ? decor.getRootWindowInsets().getSystemWindowInsetTop()
                : 0;
        int[] pLoc = new int[2];
        playerChild.getLocationInWindow(pLoc);
        if (pLoc[1] > topInset + dpToPx(res, MAX_MINIPLAYER_TOP_MARGIN_DP)) {
            return false;
        }

        if (Math.abs(playerChild.getScaleX() - 1.0f) > 0.02f
                || Math.abs(playerChild.getScaleY() - 1.0f) > 0.02f
                || playerChild.getAlpha() < 0.95f) {
            return false;
        }
        return true;
    }

    private static List<View> collectBelowPlayerPanelsAcrossAncestors(
            ViewGroup watchRoot,
            View playerChild,
            int playerWinLeft,
            int playerWinRight,
            int nativeWinBottom,
            int currentWinBottom,
            int targetWinBottom,
            int tolPx,
            int minPanelH
    ) {
        List<View> result = new ArrayList<>(4);
        int minTop = Math.min(Math.min(nativeWinBottom, currentWinBottom), targetWinBottom) - tolPx;
        int maxTop = Math.max(Math.max(nativeWinBottom, currentWinBottom), targetWinBottom) + tolPx;
        int[] loc = new int[2];

        ViewGroup container = watchRoot;
        View excludeBranch = playerChild;
        for (int level = 0; level < 3 && container != null; level++) {
            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                if (child == null || child == excludeBranch || child.getVisibility() != View.VISIBLE) {
                    continue;
                }
                if (child.getHeight() < minPanelH || child.getWidth() < (playerWinRight - playerWinLeft) * 0.25f) {
                    continue;
                }
                child.getLocationInWindow(loc);
                int cWinTop = loc[1];
                int cWinLeft = loc[0];
                int cWinRight = cWinLeft + child.getWidth();
                if (cWinTop < minTop || cWinTop > maxTop) {
                    continue;
                }
                if (cWinRight <= playerWinLeft + 4 || cWinLeft >= playerWinRight - 4) {
                    continue;
                }
                result.add(child);
            }
            excludeBranch = container;
            ViewParent p = container.getParent();
            container = p instanceof ViewGroup ? (ViewGroup) p : null;
        }
        return result;
    }

    private static float resolveTargetAspectRatio(
            ActivityAspectState state,
            View videoSurface,
            View playerChild
    ) {
        String mode = YouTubeAddonSettings.PLAYER_ASPECT_RATIO_MODE.get();
        if ("18_9".equals(mode)) return 2.0f;
        if ("195_9".equals(mode)) return 19.5f / 9.0f;
        if ("21_9".equals(mode)) return 21.0f / 9.0f;
        if ("16_10".equals(mode)) return 1.6f;
        if ("4_3".equals(mode)) return 4.0f / 3.0f;
        if ("1_1".equals(mode)) return 1.0f;

        float detected = readVideoSurfaceAspectRatio(state, videoSurface);
        if (detected <= 0f) {
            return 0f;
        }
        if (!YouTubeAddonSettings.PLAYER_ASPECT_RATIO_ALLOW_TALLER.get() && detected < ASPECT_16_9) {
            return ASPECT_16_9;
        }
        return clampFloat(detected, MIN_VALID_RATIO, MAX_VALID_RATIO);
    }

    private static float readVideoSurfaceAspectRatio(ActivityAspectState state, View surface) {
        float w = surface.getWidth();
        float h = surface.getHeight();
        if (w <= 0f || h <= 0f) {
            return 0f;
        }
        if (surface instanceof TextureView) {
            ((TextureView) surface).getTransform(state.tmpMatrix);
            state.tmpMatrix.getValues(state.tmpMatrixValues);
            float mx = (float) Math.hypot(
                    state.tmpMatrixValues[Matrix.MSCALE_X],
                    state.tmpMatrixValues[Matrix.MSKEW_Y]
            );
            float my = (float) Math.hypot(
                    state.tmpMatrixValues[Matrix.MSKEW_X],
                    state.tmpMatrixValues[Matrix.MSCALE_Y]
            );
            if (mx > 0.05f && my > 0.05f) {
                w *= mx;
                h *= my;
            }
        }
        float ratio = w / h;
        if (ratio < 0.3f || ratio > 4.0f) {
            return 0f;
        }
        return ratio;
    }

    private static void attachSurfaceListenerIfNeeded(
            ActivityAspectState state,
            View surface,
            ViewGroup watchRoot
    ) {
        if (state.videoSurfaceRef.get() == surface && state.surfaceLayoutListener != null) {
            return;
        }
        detachSurfaceListener(state);
        final WeakReference<ViewGroup> rootRef = new WeakReference<>(watchRoot);
        View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or, ob) -> {
            if ((r - l) == (or - ol) && (b - t) == (ob - ot)) {
                return;
            }
            if (!isEnabled() || state.applyingLayout) {
                return;
            }
            ViewGroup wr = rootRef.get();
            if (wr != null && wr.isAttachedToWindow()) {
                wr.postInvalidateOnAnimation();
            }
        };
        surface.addOnLayoutChangeListener(listener);
        state.videoSurfaceRef = new WeakReference<>(surface);
        state.surfaceLayoutListener = listener;
    }

    @Nullable
    private static ViewGroup resolveWatchRoot(View decor, ActivityAspectState state) {
        ViewGroup cached = state.watchRootRef.get();
        if (cached != null && cached.isAttachedToWindow() && cached.isShown()) {
            return cached;
        }
        for (int i = 0; i < watchRootIds.length; i++) {
            View found = decor.findViewById(watchRootIds[i]);
            if (found instanceof ViewGroup && found.isShown()) {
                ViewGroup root = (ViewGroup) found;
                state.watchRootRef = new WeakReference<>(root);
                return root;
            }
        }
        for (int i = 0; i < playerContainerIds.length; i++) {
            View pv = decor.findViewById(playerContainerIds[i]);
            if (pv != null && pv.isShown() && pv.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) pv.getParent();
                state.watchRootRef = new WeakReference<>(parent);
                return parent;
            }
        }
        return null;
    }

    @Nullable
    private static View resolveDirectPlayerChild(ViewGroup watchRoot, ActivityAspectState state) {
        View cached = state.playerViewRef.get();
        if (cached != null && cached.getParent() == watchRoot && cached.isShown()) {
            return cached;
        }
        for (int i = 0; i < playerContainerIds.length; i++) {
            View match = watchRoot.findViewById(playerContainerIds[i]);
            if (match != null && match.isShown()) {
                View direct = ascendToDirectChild(match, watchRoot);
                if (direct != null) {
                    state.playerViewRef = new WeakReference<>(direct);
                    return direct;
                }
            }
        }
        for (int i = 0; i < watchRoot.getChildCount(); i++) {
            View child = watchRoot.getChildAt(i);
            if (child != null && child.isShown() && child.getWidth() > 0 && child.getHeight() > 0) {
                if (findVideoSurface(child) != null) {
                    state.playerViewRef = new WeakReference<>(child);
                    return child;
                }
            }
        }
        return null;
    }

    @Nullable
    private static View ascendToDirectChild(View target, ViewGroup root) {
        View cur = target;
        while (cur != null) {
            ViewParent p = cur.getParent();
            if (p == root) {
                return cur;
            }
            cur = p instanceof View ? (View) p : null;
        }
        return null;
    }

    @Nullable
    private static View findVideoSurface(View root) {
        return findVideoSurfaceRecursive(root, 0);
    }

    @Nullable
    private static View findVideoSurfaceRecursive(View view, int depth) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() != View.VISIBLE) {
            return null;
        }
        if ((view instanceof SurfaceView || view instanceof TextureView)
                && view.getWidth() > 0 && view.getHeight() > 0) {
            return view;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findVideoSurfaceRecursive(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static String describeId(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return "NO_ID";
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Resources.NotFoundException ignored) {
            return "0x" + Integer.toHexString(id);
        }
    }

    private static String describeView(View v) {
        return v.getClass().getSimpleName() + "(" + describeId(v)
                + " " + v.getLeft() + "," + v.getTop() + "-" + v.getRight() + "," + v.getBottom()
                + " ty=" + Math.round(v.getTranslationY()) + ")";
    }

    private static String describeChildren(ViewGroup vg) {
        StringBuilder sb = new StringBuilder("[");
        int n = Math.min(vg.getChildCount(), 10);
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(", ");
            View c = vg.getChildAt(i);
            sb.append(describeView(c)).append(" vis=").append(c.getVisibility());
        }
        sb.append("]");
        return sb.toString();
    }

    private static boolean isInPictureInPictureSafe(Activity activity) {
        try {
            return activity.isInPictureInPictureMode();
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clampFloat(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int dpToPx(@Nullable Resources res, int dp) {
        if (res == null) {
            return dp * 2;
        }
        return Math.round(dp * res.getDisplayMetrics().density);
    }
}
