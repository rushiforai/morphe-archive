package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Insets;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.DisplayCutout;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;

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
    private static final int MAX_INLINE_TOP_OFFSET_DP = 48;
    private static final int MAX_INLINE_TOP_OFFSET_VERIFIED_DP = 96;
    private static final int MAX_SLIDE_TRANSLATION_DP = 12;
    private static final int MAX_SLIDE_TRANSLATION_VERIFIED_DP = 24;
    private static final int SIBLING_ADJACENCY_TOLERANCE_DP = 14;
    private static final int SIDE_EDGE_MARGIN_DP = 40;
    private static final int TRANSIENT_SKIP_RESET_THRESHOLD = 4;
    private static final int MAX_HEIGHT_MIN_PCT = 35;
    private static final int MAX_HEIGHT_MAX_PCT = 75;

    private static final float ASPECT_16_9 = 16.0f / 9.0f;
    private static final float MAX_INLINE_SCREEN_HEIGHT_RATIO = 0.72f;
    private static final float MAX_PORTRAIT_RATIO_UNAPPLIED = 1.25f;
    private static final float MIN_VALID_RATIO = 0.75f;
    private static final float MAX_VALID_RATIO = 2.75f;
    private static final float MAX_WIDE_RATIO_CAP = 2.85f;
    private static final float MIN_SURFACE_RATIO_DIFF = 0.02f;
    private static final float DELTA_EPSILON_PX = 2.0f;
    private static final float MIN_CONTAINER_DIFF_PX = 6.0f;

    private static final String[] WATCH_ROOT_NAMES = {
            "next_gen_watch_layout",
            "next_gen_watch_layout_no_player_fragment_container",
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
    private static volatile boolean playerTypeHookSeen;
    @Nullable
    private static volatile String currentPlayerTypeName;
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
        boolean hasClipOverride;
        boolean origClipChildren;

        WeakReference<View> decorRef = new WeakReference<>(null);
        WeakReference<ViewGroup> watchRootRef = new WeakReference<>(null);
        WeakReference<View> playerViewRef = new WeakReference<>(null);
        WeakReference<View> videoSurfaceRef = new WeakReference<>(null);
        WeakReference<View> lastAutoSurfaceRef = new WeakReference<>(null);

        final List<WeakReference<View>> adjustedBelowPanels = new ArrayList<>();
        final Matrix tmpMatrix = new Matrix();
        final float[] tmpMatrixValues = new float[9];

        int lastAppliedPlayerTop = -1;
        int lastAppliedPlayerHeight = -1;
        int lastNativePlayerBottom = -1;
        int origW = -1;
        int origH = -1;
        int origLayoutParamsHeight = Integer.MIN_VALUE;
        int lastSurfaceFrameW = -1;
        int lastSurfaceFrameH = -1;
        int transientSkipCount = 0;
        float lastDetectedAutoRatio = 0f;

        @Nullable
        ViewTreeObserver.OnPreDrawListener preDrawListener;
        @Nullable
        View.OnLayoutChangeListener surfaceLayoutListener;
        @Nullable
        View.OnLayoutChangeListener playerLayoutListener;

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
            YouTubeAddonSettings.ensureRegisteredAndListening();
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
            // Never touch getWindow()/getDecorView() synchronously before super.onCreate().
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            MAIN_HANDLER.post(() -> {
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed() || !isEnabled()) {
                    return;
                }
                ActivityAspectState state = getOrCreateState(act);
                state.resumed = true;
                attachListenersIfNeeded(act, state);
                syncActivity(act, state);
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onPlayerAspectRatioEnabled failure", ex);
        }
    }

    /**
     * Optional native hook called from Morphe's PlayerType.setCurrent(PlayerType).
     * When disabled in settings, returns immediately with zero extra work.
     */
    public static void onPlayerTypeChanged(@Nullable Object playerType) {
        if (!isEnabled()) {
            return;
        }
        try {
            final String newName = (playerType instanceof Enum<?>)
                    ? ((Enum<?>) playerType).name()
                    : (playerType != null ? playerType.toString() : null);
            final String prevName = currentPlayerTypeName;
            playerTypeHookSeen = true;
            currentPlayerTypeName = newName;
            if (newName != null && newName.equals(prevName)) {
                return;
            }
            Logger.printDebug(() -> "[AspectRatio] PlayerType " + prevName + " -> " + newName);
            MAIN_HANDLER.post(() -> {
                if (!isEnabled()) {
                    return;
                }
                Activity activity = activeActivityRef.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                ActivityAspectState state = getOrCreateState(activity);
                if (!isInlineMaximizedPlayerType(newName)) {
                    resetTrackingIfPreviouslyApplied(state);
                    state.lastDetectedAutoRatio = 0f;
                    state.lastAutoSurfaceRef = new WeakReference<>(null);
                    state.lastSurfaceFrameW = -1;
                    state.lastSurfaceFrameH = -1;
                    return;
                }
                state.transientSkipCount = 0;
                state.lastDetectedAutoRatio = 0f;
                attachListenersIfNeeded(activity, state);
                syncActivity(activity, state);
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onPlayerTypeChanged failure", ex);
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
                    state.transientSkipCount = 0;
                    state.lastAppliedPlayerHeight = -1;
                    state.lastAppliedPlayerTop = -1;
                    state.origW = -1;
                    state.origH = -1;
                    state.lastDetectedAutoRatio = 0f;
                    state.lastSurfaceFrameW = -1;
                    state.lastSurfaceFrameH = -1;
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
            Logger.printDebug(() -> "[AspectRatio] Resolved IDs pkg=" + pkg
                    + " watchRoots=" + describeResolvedIds(res, pkg, WATCH_ROOT_NAMES)
                    + " playerContainers=" + describeResolvedIds(res, pkg, PLAYER_CONTAINER_NAMES));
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
        ViewTreeObserver currentVto = decor.getViewTreeObserver();
        if (state.listenersAttached
                && state.decorRef.get() == decor
                && state.preDrawListener != null
                && currentVto != null
                && currentVto.isAlive()
                && decor.isAttachedToWindow()) {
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

        View prevPlayer = state.playerViewRef.get();
        if (prevPlayer != null && state.playerLayoutListener != null) {
            prevPlayer.removeOnLayoutChangeListener(state.playerLayoutListener);
        }
        state.playerLayoutListener = null;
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
        View playerChild = state.playerViewRef.get();
        ViewGroup watchRoot = state.watchRootRef.get();
        restorePlayerOverrides(state, playerChild, requestRestoreLayout);
        if (requestRestoreLayout && watchRoot != null && watchRoot.isAttachedToWindow()) {
            watchRoot.requestLayout();
        }
        state.watchRootRef = new WeakReference<>(null);
        state.playerViewRef = new WeakReference<>(null);
        state.lastAutoSurfaceRef = new WeakReference<>(null);
        state.adjustedBelowPanels.clear();
        state.lastAppliedPlayerHeight = -1;
        state.lastAppliedPlayerTop = -1;
        state.lastNativePlayerBottom = -1;
        state.origW = -1;
        state.origH = -1;
        state.lastSurfaceFrameW = -1;
        state.lastSurfaceFrameH = -1;
        state.transientSkipCount = 0;
        state.lastDetectedAutoRatio = 0f;
    }

    private static void restorePlayerOverrides(
            ActivityAspectState state,
            @Nullable View playerChild,
            boolean requestLayout
    ) {
        if (playerChild != null) {
            if (state.origLayoutParamsHeight != Integer.MIN_VALUE) {
                ViewGroup.LayoutParams lp = playerChild.getLayoutParams();
                if (lp != null && lp.height != state.origLayoutParamsHeight) {
                    lp.height = state.origLayoutParamsHeight;
                    playerChild.setLayoutParams(lp);
                }
                state.origLayoutParamsHeight = Integer.MIN_VALUE;
            }
            if (state.hasClipOverride && playerChild instanceof ViewGroup vg) {
                vg.setClipChildren(state.origClipChildren);
                state.hasClipOverride = false;
            }
            if (requestLayout && playerChild.isAttachedToWindow()) {
                forceLayoutRecursive(playerChild, 0);
                playerChild.requestLayout();
            }
        } else {
            state.origLayoutParamsHeight = Integer.MIN_VALUE;
            state.hasClipOverride = false;
        }
    }

    private static boolean isInlineMaximizedPlayerType(@Nullable String name) {
        return name == null || "WATCH_WHILE_MAXIMIZED".equals(name);
    }

    private static boolean isExplicitlyNonInlinePlayerType() {
        if (!playerTypeHookSeen) {
            return false;
        }
        String name = currentPlayerTypeName;
        return name != null && !"WATCH_WHILE_MAXIMIZED".equals(name);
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

        if (isExplicitlyNonInlinePlayerType()) {
            logDebugOnce("skip_player_type_" + currentPlayerTypeName,
                    "Skipped: PlayerType=" + currentPlayerTypeName);
            resetTrackingIfPreviouslyApplied(state);
            return;
        }

        if (!shouldApplyForDeviceAndOrientation(activity, decor)) {
            logDebugOnce("skip_dev_orient", "Skipped: device/orientation guard decor="
                    + decor.getWidth() + "x" + decor.getHeight());
            resetTrackingIfPreviouslyApplied(state);
            return;
        }

        if (!resolveInlineWatchPair(decor, state)) {
            state.transientSkipCount++;
            if (state.transientSkipCount >= TRANSIENT_SKIP_RESET_THRESHOLD) {
                resetTrackingIfPreviouslyApplied(state);
            }
            return;
        }
        ViewGroup watchRoot = state.watchRootRef.get();
        View playerChild = state.playerViewRef.get();
        if (watchRoot == null || playerChild == null || !watchRoot.isShown() || !playerChild.isShown()) {
            resetTrackingIfPreviouslyApplied(state);
            return;
        }
        if (!isExpandedInlineWatchPlayer(watchRoot, playerChild, decor, state)) {
            state.transientSkipCount++;
            if (state.transientSkipCount >= TRANSIENT_SKIP_RESET_THRESHOLD) {
                resetTrackingIfPreviouslyApplied(state);
            }
            return;
        }
        state.transientSkipCount = 0;

        View videoSurface = findVideoSurface(playerChild);
        if (videoSurface == null) {
            videoSurface = findLargestWatchVideoSurface(watchRoot);
        }
        if (videoSurface == null || !videoSurface.isShown()
                || videoSurface.getWidth() <= 0 || videoSurface.getHeight() <= 0) {
            logDebugOnce("skip_no_surface_" + describeId(playerChild),
                    "No visible videoSurface in playerChild=" + describeView(playerChild)
                            + " watchRoot=" + describeView(watchRoot));
            return;
        }
        attachSurfaceAndPlayerListenersIfNeeded(state, videoSurface, playerChild, watchRoot);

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
        final int maxPct = clampInt(
                YouTubeAddonSettings.PLAYER_ASPECT_RATIO_MAX_HEIGHT_PCT.get(),
                MAX_HEIGHT_MIN_PCT,
                MAX_HEIGHT_MAX_PCT
        );
        final int maxAllowedH = Math.max(
                minAllowedH,
                Math.round(decor.getHeight() * (maxPct / 100.0f)) - Math.max(0, pTop)
        );
        int desiredH = clampInt(desiredRawH, minAllowedH, maxAllowedH);
        int desiredBottom = pTop + desiredH;

        int tolPx = dpToPx(res, 32);
        int minPanelH = dpToPx(res, MIN_BELOW_PANEL_HEIGHT_DP);

        int nativeDiffTol = dpToPx(res, 12);
        if (state.lastAppliedPlayerHeight < 0
                || state.origW != playerW
                || Math.abs(currentH - state.lastAppliedPlayerHeight) > nativeDiffTol) {
            state.lastNativePlayerBottom = currentBottom;
            state.origW = playerW;
            state.origH = currentH;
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
        int[] parentLoc = new int[2];
        for (int i = 0; i < belowPanels.size(); i++) {
            View panel = belowPanels.get(i);
            panel.getLocationInWindow(panelLoc);
            if (Math.abs(panelLoc[1] - desiredPlayerWinBottom) > DELTA_EPSILON_PX) {
                belowAlreadyAligned = false;
                break;
            }
            if (isTranslationPositionedPanel(panel, tolPx, minPanelH)) {
                int desiredPanelH = resolveDesiredBelowPanelHeight(
                        panel, watchRoot, decor.getHeight(), desiredPlayerWinBottom, minPanelH, parentLoc);
                if (desiredPanelH >= minPanelH && Math.abs(panel.getHeight() - desiredPanelH) > DELTA_EPSILON_PX) {
                    belowAlreadyAligned = false;
                    break;
                }
            }
        }
        if (playerAlreadyAligned && belowAlreadyAligned) {
            return;
        }

        state.applyingLayout = true;
        try {
            if (Math.abs(currentH - desiredH) > DELTA_EPSILON_PX) {
                ViewGroup.LayoutParams lp = playerChild.getLayoutParams();
                if (lp != null && lp.height > 0 && lp.height != desiredH) {
                    if (state.origLayoutParamsHeight == Integer.MIN_VALUE) {
                        state.origLayoutParamsHeight = lp.height;
                    }
                    lp.height = desiredH;
                    playerChild.setLayoutParams(lp);
                }
                if (desiredH < currentH && playerChild instanceof ViewGroup vg && !vg.getClipChildren()) {
                    if (!state.hasClipOverride) {
                        state.origClipChildren = false;
                        state.hasClipOverride = true;
                    }
                    vg.setClipChildren(true);
                }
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
                boolean needsShift = Math.abs(shiftY) > DELTA_EPSILON_PX;
                if (isTranslationPositionedPanel(panel, tolPx, minPanelH)) {
                    // Panel is translationY-positioned by NextGenWatchLayout: adjust BOTH translationY
                    // and its laid-out height so it fills flush to the bottom edge without a blank gap.
                    if (needsShift) {
                        panel.setTranslationY(panel.getTranslationY() + shiftY);
                    }
                    int desiredPanelH = resolveDesiredBelowPanelHeight(
                            panel, watchRoot, decor.getHeight(), desiredPlayerWinBottom, minPanelH, parentLoc);
                    int sWidth = panel.getWidth();
                    if (sWidth > 0 && desiredPanelH >= minPanelH
                            && Math.abs(panel.getHeight() - desiredPanelH) > DELTA_EPSILON_PX) {
                        resizePanelBounds(panel, sWidth, panel.getLeft(), panel.getTop(), panel.getRight(),
                                panel.getTop() + desiredPanelH);
                    }
                } else if (!needsShift) {
                    continue;
                } else if (panel.getParent() == watchRoot) {
                    int sLeft = panel.getLeft();
                    int sRight = panel.getRight();
                    int sBottom = panel.getBottom();
                    int sWidth = Math.max(0, sRight - sLeft);
                    int targetTop = panel.getTop() + shiftY;
                    int newPanelH = Math.max(0, sBottom - targetTop);
                    if (sWidth > 0 && newPanelH > 0) {
                        resizePanelBounds(panel, sWidth, sLeft, targetTop, sRight, sBottom);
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

    private static boolean isTranslationPositionedPanel(View panel, int tolPx, int minPanelH) {
        return panel.getTop() < tolPx && Math.abs(panel.getTranslationY()) > minPanelH * 0.25f;
    }

    private static int resolveDesiredBelowPanelHeight(
            View panel,
            ViewGroup watchRoot,
            int decorHeight,
            int desiredPlayerWinBottom,
            int minPanelH,
            int[] parentLoc
    ) {
        View container = panel.getParent() instanceof View parentView ? parentView : watchRoot;
        container.getLocationInWindow(parentLoc);
        int containerWinBottom = Math.min(decorHeight, parentLoc[1] + container.getHeight());
        int desired = containerWinBottom - desiredPlayerWinBottom;
        return desired >= minPanelH ? desired : -1;
    }

    private static void resizePanelBounds(View panel, int width, int left, int top, int right, int bottom) {
        int height = Math.max(1, bottom - top);
        forceLayoutRecursive(panel, 0);
        panel.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
        );
        panel.layout(left, top, right, top + height);
    }

    private static void forceLayoutRecursive(View v, int depth) {
        v.forceLayout();
        if (depth >= 10 || !(v instanceof ViewGroup vg)) {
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
            if (p != null) {
                if (p.getTranslationY() != 0f) {
                    p.setTranslationY(0f);
                }
                if (p.isAttachedToWindow()) {
                    forceLayoutRecursive(p, 0);
                    p.requestLayout();
                }
            }
        }
    }

    private static void resetTrackingIfPreviouslyApplied(ActivityAspectState state) {
        if (state.lastAppliedPlayerHeight >= 0 || state.origLayoutParamsHeight != Integer.MIN_VALUE
                || state.hasClipOverride) {
            restoreBelowPanelTranslations(state);
            View playerChild = state.playerViewRef.get();
            ViewGroup watchRoot = state.watchRootRef.get();
            state.lastAppliedPlayerHeight = -1;
            state.lastAppliedPlayerTop = -1;
            state.lastNativePlayerBottom = -1;
            state.origW = -1;
            state.origH = -1;
            state.transientSkipCount = 0;
            state.lastDetectedAutoRatio = 0f;
            restorePlayerOverrides(state, playerChild, true);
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

    private static int getTopSafeInsetPx(View decor) {
        int insetTop = 0;
        try {
            WindowInsets wi = decor.getRootWindowInsets();
            if (wi != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Insets insets = wi.getInsetsIgnoringVisibility(
                            WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout());
                    insetTop = Math.max(insetTop, insets.top);
                } else {
                    insetTop = Math.max(insetTop, wi.getSystemWindowInsetTop());
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        DisplayCutout cutout = wi.getDisplayCutout();
                        if (cutout != null) {
                            insetTop = Math.max(insetTop, cutout.getSafeInsetTop());
                        }
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
        Resources res = decor.getResources();
        if (res != null && insetTop <= 0) {
            final int resId = res.getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) {
                insetTop = Math.max(insetTop, res.getDimensionPixelSize(resId));
            }
        }
        return insetTop;
    }

    private static boolean isExpandedInlineWatchPlayer(
            ViewGroup watchRoot,
            View playerChild,
            View decor,
            @Nullable ActivityAspectState state
    ) {
        if (!playerChild.isShown()) {
            logDebugOnce("reject_hidden_" + describeId(playerChild),
                    "Rejected hidden playerChild=" + describeView(playerChild));
            return false;
        }
        final int pw = playerChild.getWidth();
        final int ph = playerChild.getHeight();
        final int rw = watchRoot.getWidth();
        if (pw <= 0 || ph <= 0 || rw <= 0) {
            return false;
        }

        final boolean verifiedInline = playerTypeHookSeen
                && "WATCH_WHILE_MAXIMIZED".equals(currentPlayerTypeName);
        final boolean alreadyApplied = state != null && state.lastAppliedPlayerHeight > 0
                && state.playerViewRef.get() == playerChild;
        final int checkH = (alreadyApplied && state.origH > 0) ? Math.min(ph, state.origH) : ph;

        if (checkH >= decor.getHeight() * MAX_INLINE_SCREEN_HEIGHT_RATIO
                || (!alreadyApplied && decor.getHeight() > decor.getWidth()
                        && ph > pw * MAX_PORTRAIT_RATIO_UNAPPLIED)) {
            logDebugOnce("reject_fullscreen_h_" + ph + "_" + decor.getHeight(),
                    "Rejected playerChild height for inline mode: ph=" + ph + " pw=" + pw
                            + " decorH=" + decor.getHeight() + " playerType=" + currentPlayerTypeName
                            + " player=" + describeView(playerChild) + " watchRoot=" + describeView(watchRoot));
            return false;
        }

        Resources res = decor.getResources();
        if (pw < rw * 0.45f) {
            logDebugOnce("reject_narrow_" + pw + "_" + rw,
                    "Rejected narrow playerChild: pw=" + pw + " rw=" + rw
                            + " player=" + describeView(playerChild));
            return false;
        }
        Configuration cfg = res.getConfiguration();
        final boolean tablet = cfg != null && cfg.smallestScreenWidthDp >= TABLET_MIN_WIDTH_DP;
        if (!tablet && pw < rw * 0.82f) {
            logDebugOnce("reject_phone_narrow_" + pw + "_" + rw,
                    "Rejected phone narrow playerChild: pw=" + pw + " rw=" + rw
                            + " player=" + describeView(playerChild));
            return false;
        }
        final int maxSlidePx = dpToPx(res,
                verifiedInline ? MAX_SLIDE_TRANSLATION_VERIFIED_DP : MAX_SLIDE_TRANSLATION_DP);
        if (Math.abs(watchRoot.getTranslationY()) > maxSlidePx
                || Math.abs(playerChild.getTranslationY()) > maxSlidePx) {
            logDebugOnce("reject_slide_ty_" + Math.round(watchRoot.getTranslationY())
                            + "_" + Math.round(playerChild.getTranslationY()),
                    "Rejected sliding watch transition: rootTy=" + watchRoot.getTranslationY()
                            + " playerTy=" + playerChild.getTranslationY()
                            + " playerType=" + currentPlayerTypeName);
            return false;
        }
        final int topInset = getTopSafeInsetPx(decor);
        int[] pLoc = new int[2];
        playerChild.getLocationInWindow(pLoc);
        final int maxTop = topInset + dpToPx(res,
                verifiedInline ? MAX_INLINE_TOP_OFFSET_VERIFIED_DP : MAX_INLINE_TOP_OFFSET_DP);
        if (pLoc[1] > maxTop) {
            logDebugOnce("reject_miniplayer_y_" + pLoc[1] + "_" + maxTop,
                    "Rejected miniplayer/sliding top: y=" + pLoc[1] + " maxTop=" + maxTop
                            + " topInset=" + topInset + " playerType=" + currentPlayerTypeName
                            + " player=" + describeView(playerChild));
            return false;
        }

        if (!alreadyApplied && (Math.abs(playerChild.getScaleX() - 1.0f) > 0.04f
                || Math.abs(playerChild.getScaleY() - 1.0f) > 0.04f
                || playerChild.getAlpha() < 0.9f)) {
            logDebugOnce("reject_anim_" + describeId(playerChild),
                    "Rejected animating playerChild: sx=" + playerChild.getScaleX()
                            + " sy=" + playerChild.getScaleY() + " alpha=" + playerChild.getAlpha()
                            + " player=" + describeView(playerChild));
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
        for (int level = 0; level < 4 && container != null; level++) {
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

        float detected = readVideoSurfaceAspectRatio(state, videoSurface, playerChild);
        if (detected > 0f) {
            state.lastDetectedAutoRatio = detected;
        } else if (state.lastDetectedAutoRatio > 0f) {
            detected = state.lastDetectedAutoRatio;
        }
        if (detected <= 0f) {
            return 0f;
        }
        if (!YouTubeAddonSettings.PLAYER_ASPECT_RATIO_ALLOW_TALLER.get() && detected < ASPECT_16_9) {
            return ASPECT_16_9;
        }
        return clampFloat(detected, MIN_VALID_RATIO, MAX_VALID_RATIO);
    }

    private static float readVideoSurfaceAspectRatio(
            ActivityAspectState state,
            View surface,
            View playerChild
    ) {
        final float w = surface.getWidth();
        final float h = surface.getHeight();
        if (w <= 0f || h <= 0f) {
            return 0f;
        }

        if (state.lastAutoSurfaceRef.get() != surface) {
            state.lastAutoSurfaceRef = new WeakReference<>(surface);
            state.lastDetectedAutoRatio = 0f;
            state.lastSurfaceFrameW = -1;
            state.lastSurfaceFrameH = -1;
        }

        // 1. Check SurfaceHolder buffer frame (reflects setFixedSize video dimensions).
        if (surface instanceof SurfaceView) {
            try {
                SurfaceHolder holder = ((SurfaceView) surface).getHolder();
                Rect frame = holder != null ? holder.getSurfaceFrame() : null;
                if (frame != null && frame.width() > 0 && frame.height() > 0) {
                    final int fw = frame.width();
                    final int fh = frame.height();
                    if (fw != state.lastSurfaceFrameW || fh != state.lastSurfaceFrameH) {
                        state.lastSurfaceFrameW = fw;
                        state.lastSurfaceFrameH = fh;
                        state.lastDetectedAutoRatio = 0f;
                    }
                    final float frameRatio = (float) fw / fh;
                    final float viewRatio = w / h;
                    if (Math.abs(frameRatio - viewRatio) > MIN_SURFACE_RATIO_DIFF
                            && frameRatio >= 0.3f && frameRatio <= 4.0f) {
                        logDebugOnce("auto_frame_" + fw + "x" + fh,
                                "AUTO detected SurfaceFrame ratio=" + frameRatio + " (" + fw + "x" + fh + ")");
                        return frameRatio;
                    }
                }
            } catch (RuntimeException ignored) {
            }
        }

        // Prevent feedback circularity after we resize playerChild when SurfaceView fills it.
        if (state.lastAppliedPlayerHeight > 0
                && Math.abs(playerChild.getHeight() - state.lastAppliedPlayerHeight) <= DELTA_EPSILON_PX
                && Math.abs(w - playerChild.getWidth()) <= MIN_CONTAINER_DIFF_PX
                && Math.abs(h - playerChild.getHeight()) <= MIN_CONTAINER_DIFF_PX
                && state.lastDetectedAutoRatio > 0f) {
            return state.lastDetectedAutoRatio;
        }

        // 2. Check scale / TextureView transform matrix.
        float effW = w;
        float effH = h;
        final float sx = Math.abs(surface.getScaleX());
        final float sy = Math.abs(surface.getScaleY());
        if (sx > 0.05f && sy > 0.05f && (Math.abs(sx - 1f) > 0.01f || Math.abs(sy - 1f) > 0.01f)) {
            effW *= sx;
            effH *= sy;
        } else if (surface instanceof TextureView) {
            ((TextureView) surface).getTransform(state.tmpMatrix);
            state.tmpMatrix.getValues(state.tmpMatrixValues);
            final float mx = (float) Math.hypot(
                    state.tmpMatrixValues[Matrix.MSCALE_X],
                    state.tmpMatrixValues[Matrix.MSKEW_Y]
            );
            final float my = (float) Math.hypot(
                    state.tmpMatrixValues[Matrix.MSKEW_X],
                    state.tmpMatrixValues[Matrix.MSCALE_Y]
            );
            if (mx > 0.05f && my > 0.05f) {
                effW *= mx;
                effH *= my;
            }
        }

        float ratio = effW / effH;

        // 3. Check if an inner video wrapper (e.g. MediaView / AspectRatioFrameLayout) is letterboxed
        //    or pillarboxed inside playerChild even when SurfaceView matches that wrapper.
        final float playerRatio = (playerChild.getWidth() > 0 && playerChild.getHeight() > 0)
                ? (float) playerChild.getWidth() / playerChild.getHeight()
                : 0f;
        if (playerRatio > 0f && Math.abs(ratio - playerRatio) <= MIN_SURFACE_RATIO_DIFF) {
            View cur = surface;
            for (int i = 0; i < 6 && cur != null && cur != playerChild; i++) {
                ViewParent parent = cur.getParent();
                if (!(parent instanceof View parentView) || parentView == playerChild) {
                    break;
                }
                final int vw = parentView.getWidth();
                final int vh = parentView.getHeight();
                if (vw > 0 && vh > 0
                        && (Math.abs(vw - playerChild.getWidth()) > MIN_CONTAINER_DIFF_PX
                                || Math.abs(vh - playerChild.getHeight()) > MIN_CONTAINER_DIFF_PX)) {
                    final float wrapRatio = (float) vw / vh;
                    if (wrapRatio >= 0.3f && wrapRatio <= 4.0f
                            && Math.abs(wrapRatio - playerRatio) > MIN_SURFACE_RATIO_DIFF) {
                        ratio = wrapRatio;
                        logDebugOnce("auto_wrap_" + vw + "x" + vh,
                                "AUTO detected wrapper ratio=" + wrapRatio + " view=" + describeView(parentView));
                        break;
                    }
                }
                cur = parentView;
            }
        }

        if (ratio < 0.3f || ratio > 4.0f) {
            return 0f;
        }
        return ratio;
    }

    private static void attachSurfaceAndPlayerListenersIfNeeded(
            ActivityAspectState state,
            View surface,
            View playerChild,
            ViewGroup watchRoot
    ) {
        final WeakReference<ViewGroup> rootRef = new WeakReference<>(watchRoot);
        if (state.videoSurfaceRef.get() != surface || state.surfaceLayoutListener == null) {
            View prevSurface = state.videoSurfaceRef.get();
            if (prevSurface != null && state.surfaceLayoutListener != null) {
                prevSurface.removeOnLayoutChangeListener(state.surfaceLayoutListener);
            }
            View.OnLayoutChangeListener surfaceListener = (v, l, t, r, b, ol, ot, or, ob) -> {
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
            surface.addOnLayoutChangeListener(surfaceListener);
            state.videoSurfaceRef = new WeakReference<>(surface);
            state.surfaceLayoutListener = surfaceListener;
        }

        if (state.playerViewRef.get() != playerChild || state.playerLayoutListener == null) {
            View prevPlayer = state.playerViewRef.get();
            if (prevPlayer != null && state.playerLayoutListener != null) {
                prevPlayer.removeOnLayoutChangeListener(state.playerLayoutListener);
            }
            View.OnLayoutChangeListener playerListener = (v, l, t, r, b, ol, ot, or, ob) -> {
                if ((b - t) == (ob - ot) && t == ot) {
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
            playerChild.addOnLayoutChangeListener(playerListener);
            state.playerViewRef = new WeakReference<>(playerChild);
            state.playerLayoutListener = playerListener;
        }
    }

    private static boolean resolveInlineWatchPair(View decor, ActivityAspectState state) {
        ViewGroup cachedRoot = state.watchRootRef.get();
        View cachedPlayer = state.playerViewRef.get();
        if (cachedRoot != null && cachedPlayer != null
                && cachedRoot.isAttachedToWindow() && cachedRoot.isShown()
                && cachedPlayer.getParent() == cachedRoot && cachedPlayer.isShown()) {
            return true;
        }

        ViewGroup watchRoot = resolveWatchRoot(decor, state);
        if (watchRoot != null && watchRoot.isShown() && watchRoot.getWidth() > 0 && watchRoot.getHeight() > 0) {
            View playerChild = resolveDirectPlayerChild(watchRoot, state);
            if (playerChild != null && playerChild.getHeight() < decor.getHeight() * MAX_INLINE_SCREEN_HEIGHT_RATIO) {
                updateResolvedWatchPair(state, watchRoot, playerChild);
                return true;
            }
            // If player_fragment_container is full-height, check nested playerContainerIds before
            // falling back to the structural surface walk.
            for (int i = 0; i < playerContainerIds.length; i++) {
                View inner = watchRoot.findViewById(playerContainerIds[i]);
                if (inner != null && inner.isShown()
                        && inner.getHeight() > 0
                        && inner.getHeight() < decor.getHeight() * MAX_INLINE_SCREEN_HEIGHT_RATIO
                        && inner.getParent() instanceof ViewGroup innerParent) {
                    updateResolvedWatchPair(state, innerParent, inner);
                    return true;
                }
            }
        }

        if (resolveStructuralWatchPair(decor, state)) {
            return true;
        }

        if (watchRoot == null) {
            logDebugOnce("skip_no_watchRoot_" + decor.getWidth() + "x" + decor.getHeight(),
                    "No watchRoot or structural inline player found in decor="
                            + decor.getWidth() + "x" + decor.getHeight()
                            + " playerType=" + currentPlayerTypeName);
        } else {
            logDebugOnce("skip_no_player_" + describeId(watchRoot),
                    "No valid inline playerChild in watchRoot=" + describeView(watchRoot)
                            + " playerType=" + currentPlayerTypeName
                            + " children=" + describeChildren(watchRoot));
        }
        return false;
    }

    private static void updateResolvedWatchPair(
            ActivityAspectState state,
            ViewGroup watchRoot,
            View playerChild
    ) {
        if (state.playerViewRef.get() != playerChild) {
            if (state.playerLayoutListener != null) {
                View prev = state.playerViewRef.get();
                if (prev != null) {
                    prev.removeOnLayoutChangeListener(state.playerLayoutListener);
                }
                state.playerLayoutListener = null;
            }
            state.origLayoutParamsHeight = Integer.MIN_VALUE;
            state.hasClipOverride = false;
            state.lastDetectedAutoRatio = 0f;
            state.lastSurfaceFrameW = -1;
            state.lastSurfaceFrameH = -1;
        }
        state.watchRootRef = new WeakReference<>(watchRoot);
        state.playerViewRef = new WeakReference<>(playerChild);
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
                return (ViewGroup) found;
            }
        }
        for (int i = 0; i < playerContainerIds.length; i++) {
            View pv = decor.findViewById(playerContainerIds[i]);
            if (pv != null && pv.isShown() && pv.getParent() instanceof ViewGroup) {
                return (ViewGroup) pv.getParent();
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
                    return direct;
                }
            }
        }
        for (int i = 0; i < watchRoot.getChildCount(); i++) {
            View child = watchRoot.getChildAt(i);
            if (child != null && child.isShown() && child.getWidth() > 0 && child.getHeight() > 0) {
                if (findVideoSurface(child) != null) {
                    return child;
                }
            }
        }
        return null;
    }

    private static boolean resolveStructuralWatchPair(View decor, ActivityAspectState state) {
        View surface = findLargestWatchVideoSurface(decor);
        if (surface == null) {
            return false;
        }
        int decorW = decor.getWidth();
        int decorH = decor.getHeight();
        Resources res = decor.getResources();
        int minSurfaceH = dpToPx(res, 100);
        int minBelowH = dpToPx(res, MIN_BELOW_PANEL_HEIGHT_DP);
        if (surface.getWidth() < decorW * 0.35f || surface.getHeight() < minSurfaceH) {
            return false;
        }

        View cur = surface;
        for (int hop = 0; hop < MAX_TREE_DEPTH; hop++) {
            ViewParent p = cur.getParent();
            if (!(p instanceof ViewGroup parent)) {
                break;
            }
            if (parent == decor || parent.getId() == android.R.id.content) {
                break;
            }
            if (cur.getHeight() < decorH * MAX_INLINE_SCREEN_HEIGHT_RATIO
                    && parent.getHeight() >= Math.max(cur.getHeight() + minBelowH, Math.round(decorH * 0.55f))
                    && parent.getWidth() >= decorW * 0.85f
                    && countVisibleChildren(parent) >= 2
                    && isExpandedInlineWatchPlayer(parent, cur, decor, state)) {
                updateResolvedWatchPair(state, parent, cur);
                logDebugOnce("structural_pair_" + describeId(parent) + "_" + describeId(cur),
                        "Resolved structural inline pair: watchRoot=" + describeView(parent)
                                + " playerChild=" + describeView(cur)
                                + " surface=" + describeView(surface));
                return true;
            }
            cur = parent;
        }
        return false;
    }

    @Nullable
    private static View findLargestWatchVideoSurface(View decor) {
        View[] best = new View[1];
        int[] bestArea = new int[1];
        findLargestWatchVideoSurfaceRec(decor, 0, best, bestArea);
        return best[0];
    }

    private static void findLargestWatchVideoSurfaceRec(
            View view,
            int depth,
            View[] best,
            int[] bestArea
    ) {
        if (view == null || depth > 24 || view.getVisibility() != View.VISIBLE
                || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return;
        }
        if (isExcludedSurfaceBranch(view)) {
            return;
        }
        if (view instanceof SurfaceView || view instanceof TextureView) {
            int area = view.getWidth() * view.getHeight();
            if (area > bestArea[0]) {
                bestArea[0] = area;
                best[0] = view;
            }
            return;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                findLargestWatchVideoSurfaceRec(vg.getChildAt(i), depth + 1, best, bestArea);
            }
        }
    }

    private static boolean isExcludedSurfaceBranch(View view) {
        String idName = describeId(view).toLowerCase(java.util.Locale.ROOT);
        if (idName.contains("reel") || idName.contains("shorts") || idName.contains("clip")
                || idName.contains("thumbnail") || idName.contains("scrubber")) {
            return true;
        }
        String clsName = view.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
        return clsName.contains("reel") || clsName.contains("shorts");
    }

    private static int countVisibleChildren(ViewGroup vg) {
        int count = 0;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE && c.getWidth() > 0 && c.getHeight() > 0) {
                count++;
            }
        }
        return count;
    }

    private static String describeResolvedIds(Resources res, String pkg, String[] names) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < names.length; i++) {
            if (i > 0) sb.append(", ");
            int id = res.getIdentifier(names[i], "id", pkg);
            sb.append(names[i]).append("=").append(id != 0 ? ("0x" + Integer.toHexString(id)) : "0");
        }
        sb.append("]");
        return sb.toString();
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
        View[] best = new View[1];
        int[] bestArea = new int[1];
        findLargestVideoSurfaceRecursive(root, 0, best, bestArea);
        return best[0];
    }

    private static void findLargestVideoSurfaceRecursive(
            View view,
            int depth,
            View[] best,
            int[] bestArea
    ) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() != View.VISIBLE
                || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return;
        }
        if (isExcludedSurfaceBranch(view)) {
            return;
        }
        if (view instanceof SurfaceView || view instanceof TextureView) {
            final int area = view.getWidth() * view.getHeight();
            if (area > bestArea[0]) {
                bestArea[0] = area;
                best[0] = view;
            }
            return;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                findLargestVideoSurfaceRecursive(vg.getChildAt(i), depth + 1, best, bestArea);
            }
        }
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
