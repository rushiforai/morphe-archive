package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Standalone YouTube tablet-landscape watch layout patch helper (v2):
 * - Strictly active only in tablet landscape two-column watch mode (dormant on phones, portrait,
 *   fullscreen player, miniplayer, and non-watch screens).
 * - Mounts a single FrameLayout overlay on android.R.id.content (never mutating NextGenWatchLayout's
 *   child list) aligned cleanly to the left-column watch metadata area below the video player.
 * - Uses semantic child View discovery (never blind index guessing or bitmap slicing) to merge
 *   Channel info + Subscribe/Bell + Like/Dislike + a native Comment pill + Share/Ask/Save/Download/Report
 *   into ONE horizontally scrollable row.
 * - Strictly verifies the Comments teaser before auto-opening comments once per video, identifies the
 *   newly opened Comments panel structurally (works even with obfuscated class names), docks it below
 *   the merged header while keeping Related Videos visible on the right, and links scrolling from
 *   Video Title through Comments as one continuous page.
 */
@SuppressWarnings("unused")
public final class YouTubeTabletWatchLayout {

    private static final String HOST_TAG = "morphe_yt_tablet_watch_host";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, WatchState> STATES = new WeakHashMap<>();

    private static volatile boolean enabled = false;
    private static volatile boolean lifecycleRegistered = false;
    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);

    private static final String[] NON_COMMENTS_PANEL_TITLES = {
            "description",
            "ask",
            "chapters",
            "transcript",
            "live chat",
            "top chat",
            "products",
            "shopping",
            "clip",
            "playlist",
            "more videos"
    };

    private static final class WatchState {
        boolean listenersInstalled = false;
        View.OnLayoutChangeListener decorLayoutListener;
        ViewTreeObserver.OnWindowFocusChangeListener focusListener;
        ViewTreeObserver.OnPreDrawListener preDrawSyncListener;

        WeakReference<ViewGroup> leftWatchRvRef = new WeakReference<>(null);
        WeakReference<FrameLayout> contentRootRef = new WeakReference<>(null);
        WeakReference<View> cachedWatchPlayerRef = new WeakReference<>(null);
        int cachedWatchPlayerId = 0;
        boolean watchPlayerIdResolved = false;
        View.OnLayoutChangeListener leftWatchRvListener;

        YouTubeTabletWatchViews.UnifiedWatchScrollHost hostView;

        // Current bound video metadata references.
        WeakReference<View> titleItemRef = new WeakReference<>(null);
        WeakReference<View> channelItemRef = new WeakReference<>(null);
        WeakReference<View> actionsItemRef = new WeakReference<>(null);
        WeakReference<View> commentsTeaserRef = new WeakReference<>(null);
        String lastVideoSignature = "";
        String lastAutoOpenedSignature = "";
        long lastCommentsAutoClickMs = 0L;
        int commentsDockRetries = 0;

        // Snapshot of right-column RecyclerViews (Related Videos) captured before opening Comments.
        final WeakHashMap<ViewGroup, Boolean> preExistingRightRvs = new WeakHashMap<>();

        // Docked Comments Engagement Panel state (restored cleanly on teardown / orientation change).
        WeakReference<ViewGroup> engagementWrapperRef = new WeakReference<>(null);
        WeakReference<ViewGroup> dockedPanelOriginalParentRef = new WeakReference<>(null);
        WeakReference<View> dockedPanelRootRef = new WeakReference<>(null);
        WeakReference<View> dockedCommentsRvRef = new WeakReference<>(null);
        WeakReference<View> dockedCommentComposerRef = new WeakReference<>(null);
        WeakReference<View> hiddenPanelHeaderRef = new WeakReference<>(null);
        int hiddenPanelHeaderPrevVis = View.VISIBLE;
        int savedComposerOrigHeight = ViewGroup.LayoutParams.WRAP_CONTENT;
        boolean composerHeightSaved = false;
        int dockedPanelOriginalIndex = -1;
        ViewGroup.LayoutParams dockedPanelOriginalLp = null;
        View.OnLayoutChangeListener wrapperMonitorListener;
        boolean wrapperHiddenByUs = false;
        int wrapperPrevVisibility = View.VISIBLE;

        boolean activityResumed = false;
        Runnable syncRunnable;
        Runnable retryCommentsRunnable;
        Runnable headerRefreshRunnable;
        Runnable watchPollRunnable;
    }

    private YouTubeTabletWatchLayout() {
    }

    // -------------------------------------------------------------------------
    // Patch entry point
    // -------------------------------------------------------------------------

    private static boolean isActive() {
        return enabled && YouTubeAddonSettings.TABLET_WATCH_ENABLED.get();
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Tablet landscape watch layout".
     */
    public static void onTabletWatchLayoutEnabled(Activity activity) {
        enabled = true;
        if (activity == null) {
            return;
        }
        currentActivityRef = new WeakReference<>(activity);
        registerLifecycleOnce(activity);
        Logger.printDebug(() -> "TabletWatchLayout enabled=" + YouTubeAddonSettings.TABLET_WATCH_ENABLED.get());
    }

    /**
     * Re-applies or cleanly tears down the tablet landscape watch layout immediately after
     * changing any setting in Morphe -> Player -> Tablet landscape watch layout.
     */
    public static void refreshFromSettings() {
        MAIN_HANDLER.post(() -> {
            try {
                Activity act = currentActivityRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                WatchState state = getState(act);
                if (!isActive()) {
                    stopWatchPolling(state);
                    teardownWatchOverlay(state);
                    return;
                }
                // Force clean re-bind so Comment pill, header visibility, composer collapse,
                // and unified scroll mode reflect the new settings immediately.
                teardownWatchOverlay(state);
                if (isTabletLandscape(act) && state.activityResumed) {
                    startWatchPolling(act, state);
                    scheduleSync(act, state, 120L);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeTabletWatchLayout.refreshFromSettings failure", ex);
            }
        });
    }

    private static void registerLifecycleOnce(Activity activity) {
        if (lifecycleRegistered) {
            return;
        }
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (YouTubeTabletWatchLayout.class) {
            if (lifecycleRegistered) {
                return;
            }
            lifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity act, Bundle savedInstanceState) {
                    if (isTargetActivity(act)) {
                        currentActivityRef = new WeakReference<>(act);
                    }
                }

                @Override
                public void onActivityStarted(Activity act) {
                    if (isTargetActivity(act)) {
                        currentActivityRef = new WeakReference<>(act);
                        WatchState st = getState(act);
                        st.activityResumed = true;
                        attachAndSchedule(act);
                    }
                }

                @Override
                public void onActivityResumed(Activity act) {
                    if (isTargetActivity(act)) {
                        currentActivityRef = new WeakReference<>(act);
                        WatchState st = getState(act);
                        st.activityResumed = true;
                        attachAndSchedule(act);
                    }
                }

                @Override
                public void onActivityPaused(Activity act) {
                    if (isTargetActivity(act)) {
                        WatchState st;
                        synchronized (STATES) {
                            st = STATES.get(act);
                        }
                        if (st != null) {
                            st.activityResumed = false;
                            stopWatchPolling(st);
                        }
                    }
                }

                @Override
                public void onActivityStopped(Activity act) {
                    if (isTargetActivity(act)) {
                        WatchState st;
                        synchronized (STATES) {
                            st = STATES.get(act);
                        }
                        if (st != null) {
                            st.activityResumed = false;
                            stopWatchPolling(st);
                        }
                    }
                }

                @Override
                public void onActivitySaveInstanceState(Activity act, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity act) {
                    detachActivity(act);
                }
            });
        }
    }

    private static boolean isTargetActivity(Activity activity) {
        if (activity == null) {
            return false;
        }
        String name = activity.getClass().getName();
        return name.endsWith(".MainActivity")
                || name.endsWith(".WatchWhileActivity")
                || name.contains("watchwhile");
    }

    private static WatchState getState(Activity activity) {
        synchronized (STATES) {
            WatchState s = STATES.get(activity);
            if (s == null) {
                s = new WatchState();
                STATES.put(activity, s);
            }
            return s;
        }
    }

    private static void attachAndSchedule(Activity activity) {
        if (!enabled || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        WatchState state = getState(activity);
        installDecorListeners(activity, decor, state);
        if (!isActive()) {
            stopWatchPolling(state);
            teardownWatchOverlay(state);
            return;
        }
        if (isTabletLandscape(activity)) {
            startWatchPolling(activity, state);
            scheduleSync(activity, state, 160L);
        }
    }

    private static void installDecorListeners(Activity activity, final View decor, final WatchState state) {
        if (state.listenersInstalled) {
            return;
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.decorLayoutListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v,
                    int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom
            ) {
                boolean boundsChanged = (left != oldLeft || top != oldTop
                        || right != oldRight || bottom != oldBottom);
                if (!boundsChanged && state.hostView == null) {
                    // Ignore routine feed scrolling layout passes when no watch overlay is active.
                    return;
                }
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                if (!isActive() || !isTabletLandscape(act)) {
                    stopWatchPolling(state);
                    teardownWatchOverlay(state);
                    return;
                }
                if (state.activityResumed) {
                    startWatchPolling(act, state);
                }
                if (state.hostView != null && isImeOrDialogActive(act, v)) {
                    return;
                }
                scheduleSync(act, state, 140L);
            }
        };
        decor.addOnLayoutChangeListener(state.decorLayoutListener);

        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            state.focusListener = hasFocus -> {
                if (!hasFocus) {
                    return;
                }
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                if (isActive() && isTabletLandscape(act) && state.activityResumed) {
                    startWatchPolling(act, state);
                    scheduleSync(act, state, 140L);
                }
            };
            vto.addOnWindowFocusChangeListener(state.focusListener);

            // Frame-accurate O(1) visibility & bounds guard: instantly hides or repositions
            // hostView on the very first frame of swipe-to-miniplayer, fullscreen, or tab switch
            // so the overlay never lingers like a ghost for 900ms.
            state.preDrawSyncListener = () -> {
                YouTubeTabletWatchViews.UnifiedWatchScrollHost host = state.hostView;
                if (host == null) {
                    return true;
                }
                if (!isActive()) {
                    teardownWatchOverlay(state);
                    return true;
                }
                Activity act = actRef.get();
                ViewGroup leftRv = state.leftWatchRvRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed() || leftRv == null || !leftRv.isAttachedToWindow()) {
                    if (host.getVisibility() != View.GONE) {
                        host.setVisibility(View.GONE);
                    }
                    return true;
                }
                FrameLayout contentRoot = state.contentRootRef.get();
                if (contentRoot == null || !contentRoot.isAttachedToWindow()) {
                    Window w = act.getWindow();
                    View rawContent = w != null ? w.findViewById(android.R.id.content) : null;
                    if (rawContent instanceof FrameLayout) {
                        contentRoot = (FrameLayout) rawContent;
                        state.contentRootRef = new WeakReference<>(contentRoot);
                    }
                }
                if (contentRoot != null) {
                    syncHostBoundsToLeftWatchRv(host, contentRoot, leftRv);
                }
                return true;
            };
            vto.addOnPreDrawListener(state.preDrawSyncListener);
        }
        state.listenersInstalled = true;
    }

    private static void startWatchPolling(Activity activity, WatchState state) {
        if (state == null || state.watchPollRunnable != null || !isActive() || !state.activityResumed) {
            return;
        }
        WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.watchPollRunnable = new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                if (!isActive() || act == null || act.isFinishing() || act.isDestroyed() || !state.activityResumed) {
                    teardownWatchOverlay(state);
                    state.watchPollRunnable = null;
                    return;
                }
                if (!isTabletLandscape(act)) {
                    teardownWatchOverlay(state);
                    state.watchPollRunnable = null;
                    return;
                }
                syncTabletWatchLayout(act, state);
                if (state.watchPollRunnable == this && state.activityResumed) {
                    MAIN_HANDLER.postDelayed(this, state.hostView != null ? 900L : 1600L);
                }
            }
        };
        MAIN_HANDLER.postDelayed(state.watchPollRunnable, 750L);
    }

    private static void stopWatchPolling(WatchState state) {
        if (state != null && state.watchPollRunnable != null) {
            MAIN_HANDLER.removeCallbacks(state.watchPollRunnable);
            state.watchPollRunnable = null;
        }
    }

    private static void detachActivity(Activity activity) {
        if (activity == null) {
            return;
        }
        WatchState state;
        synchronized (STATES) {
            state = STATES.remove(activity);
        }
        if (state == null) {
            return;
        }
        state.activityResumed = false;
        stopWatchPolling(state);
        cancelCallbacks(state);
        teardownWatchOverlay(state);
        try {
            Window w = activity.getWindow();
            View decor = w != null ? w.peekDecorView() : null;
            if (decor != null) {
                if (state.decorLayoutListener != null) {
                    decor.removeOnLayoutChangeListener(state.decorLayoutListener);
                }
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    if (state.focusListener != null) {
                        vto.removeOnWindowFocusChangeListener(state.focusListener);
                    }
                    if (state.preDrawSyncListener != null) {
                        vto.removeOnPreDrawListener(state.preDrawSyncListener);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "detachActivity listener cleanup failed: " + ex.getMessage());
        }
    }

    private static void cancelCallbacks(WatchState state) {
        if (state == null) {
            return;
        }
        if (state.syncRunnable != null) {
            MAIN_HANDLER.removeCallbacks(state.syncRunnable);
            state.syncRunnable = null;
        }
        if (state.retryCommentsRunnable != null) {
            MAIN_HANDLER.removeCallbacks(state.retryCommentsRunnable);
            state.retryCommentsRunnable = null;
        }
        if (state.headerRefreshRunnable != null) {
            MAIN_HANDLER.removeCallbacks(state.headerRefreshRunnable);
            state.headerRefreshRunnable = null;
        }
    }

    private static void scheduleSync(Activity activity, final WatchState state, long delayMs) {
        if (state.syncRunnable != null) {
            MAIN_HANDLER.removeCallbacks(state.syncRunnable);
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.syncRunnable = new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                syncTabletWatchLayout(act, state);
            }
        };
        MAIN_HANDLER.postDelayed(state.syncRunnable, delayMs);
    }

    // -------------------------------------------------------------------------
    // Tablet landscape detection & core synchronization
    // -------------------------------------------------------------------------

    private static boolean isTabletLandscape(Activity activity) {
        if (activity == null) {
            return false;
        }
        try {
            if (YouTubeFullscreenFilter.isFloatingOrSplitMode(activity)) {
                return false;
            }
            Resources res = activity.getResources();
            if (res == null) {
                return false;
            }
            Configuration cfg = res.getConfiguration();
            DisplayMetrics dm = res.getDisplayMetrics();
            if (cfg == null || dm == null || dm.density <= 0f) {
                return false;
            }
            boolean landscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
                    || dm.widthPixels > dm.heightPixels;
            if (!landscape) {
                return false;
            }
            float minDimDp = Math.min(dm.widthPixels, dm.heightPixels) / dm.density;
            int swDp = cfg.smallestScreenWidthDp > 0 ? cfg.smallestScreenWidthDp : Math.round(minDimDp);
            float widthDp = dm.widthPixels / dm.density;
            return swDp >= 580 || widthDp >= 840f;
        } catch (Exception ex) {
            Logger.printDebug(() -> "isTabletLandscape check failed: " + ex.getMessage());
            return false;
        }
    }

    private static boolean mayHaveExpandedWatchPlayerFast(
            Activity activity,
            FrameLayout contentRoot,
            int screenW,
            int screenH,
            WatchState state
    ) {
        View cached = state.cachedWatchPlayerRef.get();
        if (cached == null || !cached.isAttachedToWindow()) {
            if (!state.watchPlayerIdResolved) {
                state.watchPlayerIdResolved = true;
                Resources res = activity.getResources();
                String pkg = activity.getPackageName();
                if (res != null && pkg != null) {
                    String[] names = {"watch_player", "player_view", "player_fragment_container"};
                    for (int i = 0; i < names.length; i++) {
                        int id = res.getIdentifier(names[i], "id", pkg);
                        if (id != 0) {
                            View candidate = contentRoot.findViewById(id);
                            if (candidate != null) {
                                state.cachedWatchPlayerId = id;
                                cached = candidate;
                                state.cachedWatchPlayerRef = new WeakReference<>(candidate);
                                break;
                            }
                        }
                    }
                }
            } else if (state.cachedWatchPlayerId != 0) {
                cached = contentRoot.findViewById(state.cachedWatchPlayerId);
                state.cachedWatchPlayerRef = new WeakReference<>(cached);
            }
        }
        if (cached == null) {
            // Unknown player ID on this YouTube build; allow full check.
            return true;
        }
        if (!cached.isShown()) {
            return false;
        }
        // In miniplayer or collapsed state the player is small; skip full tree walk while browsing feeds.
        return cached.getWidth() >= (int) (screenW * 0.35f)
                && cached.getHeight() >= (int) (screenH * 0.22f);
    }

    private static void syncTabletWatchLayout(Activity activity, WatchState state) {
        if (!isActive() || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            teardownWatchOverlay(state);
            return;
        }
        if (!isTabletLandscape(activity)) {
            teardownWatchOverlay(state);
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        View rawContent = window.findViewById(android.R.id.content);
        if (!(rawContent instanceof FrameLayout)) {
            return;
        }
        FrameLayout contentRoot = (FrameLayout) rawContent;
        state.contentRootRef = new WeakReference<>(contentRoot);
        // Never tear down an active overlay while user is typing in the comment composer / soft keyboard or viewing a modal dialog.
        if (state.hostView != null && isImeOrDialogActive(activity, contentRoot)) {
            return;
        }
        int screenW = contentRoot.getWidth();
        int screenH = contentRoot.getHeight();
        if (screenW <= 0 || screenH <= 0) {
            return;
        }
        // Fast O(1) bailout while user is browsing Home/Subscriptions/You (zero full-tree walks).
        if (state.hostView == null && !mayHaveExpandedWatchPlayerFast(activity, contentRoot, screenW, screenH, state)) {
            return;
        }
        Resources res = activity.getResources();

        // 1. Collect all visible RecyclerViews outside our host to locate leftWatchRv & right-column Related Videos.
        ArrayList<ViewGroup> allRvs = new ArrayList<>(10);
        collectVisibleRecyclerViews(contentRoot, 0, allRvs);

        ViewGroup leftWatchRv = findLeftWatchRecyclerView(allRvs, screenW, screenH, res);
        if (leftWatchRv == null) {
            teardownWatchOverlay(state);
            return;
        }

        // Verify a right-column companion list exists (confirms two-column tablet watch screen, not browse/settings).
        boolean hasRightColumn = false;
        int[] loc = new int[2];
        for (int i = 0; i < allRvs.size(); i++) {
            ViewGroup rv = allRvs.get(i);
            if (rv == leftWatchRv || !rv.isShown()) {
                continue;
            }
            rv.getLocationInWindow(loc);
            if (loc[0] >= (int) (screenW * 0.48f) && rv.getWidth() >= (int) (screenW * 0.18f)
                    && rv.getHeight() >= (int) (screenH * 0.35f)) {
                hasRightColumn = true;
                if (!hasValidDockedComments(state)
                        && (SystemClock.uptimeMillis() - state.lastCommentsAutoClickMs) > 4000L) {
                    // Snapshot Related Videos RecyclerView before auto-opening Comments.
                    state.preExistingRightRvs.put(rv, Boolean.TRUE);
                }
            }
        }
        if (!hasRightColumn && !hasValidDockedComments(state)) {
            teardownWatchOverlay(state);
            return;
        }

        // 2. Semantically identify Title, Channel, Actions row/scroller, and verified Comments teaser inside leftWatchRv.
        WatchMetaItems items = parseWatchMetaItemsSemantically(leftWatchRv, res);
        if (items == null || items.titleItem == null || items.actionsItem == null) {
            // Still binding metadata or user scrolled away; don't thrash existing host if same RV.
            if (state.hostView != null && state.leftWatchRvRef.get() != leftWatchRv) {
                teardownWatchOverlay(state);
            }
            return;
        }

        attachLeftWatchObserver(activity, leftWatchRv, state);

        // 3. Mount UnifiedWatchScrollHost on android.R.id.content (NEVER inside NextGenWatchLayout!).
        YouTubeTabletWatchViews.UnifiedWatchScrollHost host = ensureContentOverlayHost(activity, contentRoot, leftWatchRv, state);
        if (host == null) {
            return;
        }
        syncHostBoundsToLeftWatchRv(host, contentRoot, leftWatchRv);

        // 4. Bind or refresh merged header ONLY when the video changes or bound views detach (zero mid-tap rebuilds!).
        String sig = extractTitleSignature(items.titleItem, items.channelItem);
        boolean videoChanged = !sig.isEmpty() && !sig.equals(state.lastVideoSignature);
        boolean needsBind = videoChanged
                || !host.hasHeaderContent()
                || !host.areBoundTargetsAttached()
                || items.titleItem != state.titleItemRef.get()
                || items.actionsItem != state.actionsItemRef.get();

        state.titleItemRef = new WeakReference<>(items.titleItem);
        state.channelItemRef = new WeakReference<>(items.channelItem);
        state.actionsItemRef = new WeakReference<>(items.actionsItem);
        state.commentsTeaserRef = new WeakReference<>(items.commentsTeaserItem);

        if (videoChanged) {
            state.lastVideoSignature = sig;
            state.commentsDockRetries = 0;
            host.resetScrollPosition();
            // Return previous video's docked panel cleanly so the new video's comments load fresh.
            if (state.dockedPanelRootRef.get() != null) {
                undockCommentsPanel(state);
            }
        }

        if (needsBind) {
            host.bindHeader(
                    activity,
                    items,
                    new Runnable() {
                        @Override
                        public void run() {
                            onCommentButtonClicked(activity, state);
                        }
                    }
            );
            scheduleHeaderVisualRefresh(activity, state);
        } else {
            host.refreshHeaderVisuals();
        }

        // 5. Ensure non-Comments panels (Description / Ask / Chapters) remain visible on the right column if opened.
        checkWrapperForNonCommentsPanel(state);

        // 6. Auto-open Comments ONLY ONCE per video (when enabled) using the verified Comments teaser, then dock it.
        if (!hasValidDockedComments(state)) {
            if (!tryDockLiveCommentsPanel(contentRoot, allRvs, screenW, screenH, state, host)) {
                if (YouTubeAddonSettings.TABLET_WATCH_AUTO_OPEN_COMMENTS.get()
                        && items.commentsTeaserItem != null
                        && !sig.isEmpty()
                        && !sig.equals(state.lastAutoOpenedSignature)) {
                    state.lastAutoOpenedSignature = sig;
                    state.lastCommentsAutoClickMs = SystemClock.uptimeMillis();
                    state.commentsDockRetries = 0;
                    clickViewDirect(items.commentsTeaserItem);
                    scheduleCommentsDockRetry(activity, state, 300L);
                }
            }
        } else {
            host.setCommentsBodyView(
                    state.dockedPanelRootRef.get(),
                    state.dockedCommentsRvRef.get(),
                    state.dockedCommentComposerRef.get()
            );
        }
    }

    private static void scheduleCommentsDockRetry(Activity activity, final WatchState state, long delayMs) {
        if (state.retryCommentsRunnable != null) {
            MAIN_HANDLER.removeCallbacks(state.retryCommentsRunnable);
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.retryCommentsRunnable = new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed() || !isTabletLandscape(act)) {
                    return;
                }
                Window w = act.getWindow();
                View rawContent = w != null ? w.findViewById(android.R.id.content) : null;
                if (!(rawContent instanceof FrameLayout) || state.hostView == null) {
                    return;
                }
                FrameLayout contentRoot = (FrameLayout) rawContent;
                ArrayList<ViewGroup> allRvs = new ArrayList<>(8);
                collectVisibleRecyclerViews(contentRoot, 0, allRvs);
                boolean docked = tryDockLiveCommentsPanel(
                        contentRoot, allRvs, contentRoot.getWidth(), contentRoot.getHeight(), state, state.hostView
                );
                if (!docked && state.commentsDockRetries < 7) {
                    state.commentsDockRetries++;
                    MAIN_HANDLER.postDelayed(this, 350L);
                }
            }
        };
        MAIN_HANDLER.postDelayed(state.retryCommentsRunnable, delayMs);
    }

    private static void scheduleHeaderVisualRefresh(Activity activity, final WatchState state) {
        if (state.headerRefreshRunnable != null) {
            MAIN_HANDLER.removeCallbacks(state.headerRefreshRunnable);
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.headerRefreshRunnable = new Runnable() {
            @Override
            public void run() {
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed() || state.hostView == null) {
                    return;
                }
                state.hostView.refreshHeaderVisuals();
            }
        };
        MAIN_HANDLER.postDelayed(state.headerRefreshRunnable, 450L);
        MAIN_HANDLER.postDelayed(state.headerRefreshRunnable, 1100L);
    }

    private static void attachLeftWatchObserver(final Activity activity, ViewGroup leftWatchRv, final WatchState state) {
        ViewGroup prevRv = state.leftWatchRvRef.get();
        if (prevRv == leftWatchRv) {
            return;
        }
        if (prevRv != null && state.leftWatchRvListener != null) {
            try {
                prevRv.removeOnLayoutChangeListener(state.leftWatchRvListener);
            } catch (Exception ex) {
                Logger.printDebug(() -> "remove leftWatchRvListener failed: " + ex.getMessage());
            }
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        state.leftWatchRvListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v,
                    int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom
            ) {
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) {
                    return;
                }
                Window w = act.getWindow();
                View rawContent = w != null ? w.findViewById(android.R.id.content) : null;
                if (rawContent instanceof FrameLayout && state.hostView != null && v instanceof ViewGroup) {
                    syncHostBoundsToLeftWatchRv(state.hostView, (FrameLayout) rawContent, (ViewGroup) v);
                }
                scheduleSync(act, state, 140L);
            }
        };
        leftWatchRv.addOnLayoutChangeListener(state.leftWatchRvListener);
        state.leftWatchRvRef = new WeakReference<>(leftWatchRv);
    }

    private static YouTubeTabletWatchViews.UnifiedWatchScrollHost ensureContentOverlayHost(
            Activity activity,
            FrameLayout contentRoot,
            ViewGroup leftWatchRv,
            WatchState state
    ) {
        YouTubeTabletWatchViews.UnifiedWatchScrollHost host = state.hostView;
        if (host != null && host.getParent() == contentRoot && host.isAttachedToWindow()) {
            return host;
        }
        if (host != null && host.getParent() instanceof ViewGroup) {
            ((ViewGroup) host.getParent()).removeView(host);
        }

        host = new YouTubeTabletWatchViews.UnifiedWatchScrollHost(activity);
        host.setTag(HOST_TAG);
        host.setBackgroundColor(resolveWatchSurfaceColor(activity, leftWatchRv));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                Math.max(1, leftWatchRv.getWidth()),
                Math.max(1, leftWatchRv.getHeight()),
                Gravity.TOP | Gravity.START
        );
        contentRoot.addView(host, lp);
        state.hostView = host;
        return host;
    }

    private static void syncHostBoundsToLeftWatchRv(
            YouTubeTabletWatchViews.UnifiedWatchScrollHost host,
            FrameLayout contentRoot,
            ViewGroup leftWatchRv
    ) {
        if (host == null || contentRoot == null || leftWatchRv == null) {
            return;
        }
        int tw = leftWatchRv.getWidth();
        int th = leftWatchRv.getHeight();
        if (tw <= 0 || th <= 0 || !leftWatchRv.isShown()
                || getEffectiveAlpha(leftWatchRv) < 0.85f
                || Math.abs(leftWatchRv.getTranslationY()) > dpToPx(host.getResources(), 60)) {
            if (host.getVisibility() != View.GONE) {
                host.setVisibility(View.GONE);
            }
            return;
        }
        int[] contentLoc = new int[2];
        int[] rvLoc = new int[2];
        contentRoot.getLocationInWindow(contentLoc);
        leftWatchRv.getLocationInWindow(rvLoc);

        int relX = rvLoc[0] - contentLoc[0];
        int relY = rvLoc[1] - contentLoc[1];

        // Hide immediately if leftWatchRv slid off-screen (minimizing to miniplayer or entering fullscreen).
        if (relY < dpToPx(host.getResources(), 100) || relY > contentRoot.getHeight() - dpToPx(host.getResources(), 80)) {
            if (host.getVisibility() != View.GONE) {
                host.setVisibility(View.GONE);
            }
            return;
        }

        if (host.getVisibility() != View.VISIBLE) {
            host.setVisibility(View.VISIBLE);
        }

        ViewGroup.LayoutParams lp = host.getLayoutParams();
        if (lp instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
            if (flp.width != tw || flp.height != th || flp.leftMargin != relX || flp.topMargin != relY) {
                flp.width = tw;
                flp.height = th;
                flp.leftMargin = relX;
                flp.topMargin = relY;
                host.setLayoutParams(flp);
            }
        }
    }

    private static void teardownWatchOverlay(WatchState state) {
        if (state == null) {
            return;
        }
        cancelCallbacks(state);
        undockCommentsPanel(state);

        if (state.hostView != null) {
            try {
                state.hostView.detachAllLiveSlotListeners();
                ViewParent p = state.hostView.getParent();
                if (p instanceof ViewGroup) {
                    ((ViewGroup) p).removeView(state.hostView);
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "remove hostView failed: " + ex.getMessage());
            }
            state.hostView = null;
        }
        ViewGroup prevRv = state.leftWatchRvRef.get();
        if (prevRv != null && state.leftWatchRvListener != null) {
            try {
                prevRv.removeOnLayoutChangeListener(state.leftWatchRvListener);
            } catch (Exception ex) {
                Logger.printDebug(() -> "remove prevRv listener failed: " + ex.getMessage());
            }
        }
        state.leftWatchRvRef = new WeakReference<>(null);
        state.preExistingRightRvs.clear();
        state.lastVideoSignature = "";
        state.lastAutoOpenedSignature = "";
        state.commentsDockRetries = 0;
    }

    // -------------------------------------------------------------------------
    // Semantic Watch Metadata Discovery (zero blind child-index guessing!)
    // -------------------------------------------------------------------------

    private static ViewGroup findLeftWatchRecyclerView(
            ArrayList<ViewGroup> allRvs,
            int screenW,
            int screenH,
            Resources res
    ) {
        int minHeightPx = dpToPx(res, 110);
        int minPlayerTopPx = Math.max(dpToPx(res, 150), (int) (screenH * 0.22f));
        int maxTopPx = (int) (screenH * 0.80f);
        int[] loc = new int[2];

        ViewGroup best = null;
        int bestScore = -1;

        for (int i = 0; i < allRvs.size(); i++) {
            ViewGroup rv = allRvs.get(i);
            if (rv == null || !rv.isShown() || rv.getChildCount() < 1) {
                continue;
            }
            int w = rv.getWidth();
            int h = rv.getHeight();
            if (w < (int) (screenW * 0.45f) || w > (int) (screenW * 0.84f) || h < minHeightPx) {
                continue;
            }
            rv.getLocationInWindow(loc);
            int x = loc[0];
            int y = loc[1];
            if (x > (int) (screenW * 0.14f) || y < minPlayerTopPx || y > maxTopPx) {
                continue;
            }
            int score = 10;
            if (findHorizontalActionScroller(rv, res, 0) != null) {
                score += 100;
            }
            if (score > bestScore) {
                bestScore = score;
                best = rv;
            }
        }
        return best;
    }

    private static void collectVisibleRecyclerViews(View node, int depth, ArrayList<ViewGroup> out) {
        if (node == null || depth > 32 || !node.isShown()) {
            return;
        }
        if (HOST_TAG.equals(node.getTag())) {
            return;
        }
        if (node instanceof ViewGroup) {
            if (isRecyclerView(node)) {
                out.add((ViewGroup) node);
            }
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                collectVisibleRecyclerViews(vg.getChildAt(i), depth + 1, out);
            }
        }
    }

    static final class WatchMetaItems {
        View titleItem;
        View channelItem;
        View actionsItem;
        ViewGroup actionsScroller; // Optional; may equal actionsItem (or inner scroller) on Litho bars.
        View commentsTeaserItem;   // Strictly verified to be Comments teaser (nullable).
    }

    private static WatchMetaItems parseWatchMetaItemsSemantically(ViewGroup leftWatchRv, Resources res) {
        ArrayList<View> sorted = collectVerticalMetadataRows(leftWatchRv, res);
        if (sorted.size() < 2) {
            return null;
        }

        // 1. Identify the Actions row via EITHER a horizontal scroller OR semantic action keywords
        //    ("share", "like", "dislike", "save", "download", "ask", "report") — works on ALL Litho versions!
        int actionsIdx = -1;
        ViewGroup actionsScroller = null;
        for (int i = 0; i < Math.min(sorted.size(), 6); i++) {
            View item = sorted.get(i);
            ViewGroup scroller = findHorizontalActionScroller(item, res, 0);
            if (scroller != null) {
                actionsIdx = i;
                actionsScroller = scroller;
                break;
            }
        }
        if (actionsIdx < 0) {
            for (int i = 1; i < Math.min(sorted.size(), 6); i++) {
                View item = sorted.get(i);
                if (isSemanticActionButtonsRow(item, res)) {
                    actionsIdx = i;
                    actionsScroller = (item instanceof ViewGroup) ? (ViewGroup) item : null;
                    break;
                }
            }
        }
        if (actionsIdx < 0) {
            return null;
        }

        WatchMetaItems out = new WatchMetaItems();
        out.actionsItem = sorted.get(actionsIdx);
        out.actionsScroller = actionsScroller != null
                ? actionsScroller
                : (out.actionsItem instanceof ViewGroup ? (ViewGroup) out.actionsItem : null);
        out.titleItem = sorted.get(0);

        // 2. Identify the Channel row (row immediately above actionsItem when actionsIdx >= 2,
        //    or scan rows [1..actionsIdx-1] for channel/subscribe semantics).
        if (actionsIdx >= 2) {
            out.channelItem = sorted.get(actionsIdx - 1);
        } else {
            out.channelItem = null;
        }

        // 3. Strictly verify the Comments teaser below actionsItem — NEVER guess blindly!
        for (int i = actionsIdx + 1; i < Math.min(sorted.size(), actionsIdx + 5); i++) {
            View candidate = sorted.get(i);
            if (isVerifiedCommentsTeaser(candidate)) {
                out.commentsTeaserItem = candidate;
                break;
            }
        }
        return out;
    }

    private static ArrayList<View> collectVerticalMetadataRows(ViewGroup leftWatchRv, Resources res) {
        int minH = dpToPx(res, 16);
        ArrayList<View> sorted = new ArrayList<>(Math.max(4, leftWatchRv.getChildCount()));
        int count = leftWatchRv.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = leftWatchRv.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE && c.getHeight() > minH) {
                sorted.add(c);
            }
        }
        // If leftWatchRv wraps all metadata items inside a single outer container, unwrap one level.
        if (sorted.size() == 1 && sorted.get(0) instanceof ViewGroup) {
            ViewGroup single = (ViewGroup) sorted.get(0);
            ArrayList<View> inner = new ArrayList<>(single.getChildCount());
            for (int i = 0; i < single.getChildCount(); i++) {
                View c = single.getChildAt(i);
                if (c != null && c.getVisibility() == View.VISIBLE && c.getHeight() > minH) {
                    inner.add(c);
                }
            }
            if (inner.size() >= 2) {
                sorted = inner;
            }
        }
        Collections.sort(sorted, new Comparator<View>() {
            @Override
            public int compare(View a, View b) {
                return Integer.compare(a.getTop(), b.getTop());
            }
        });
        return sorted;
    }

    private static boolean isSemanticActionButtonsRow(View item, Resources res) {
        if (item == null || !item.isShown()) {
            return false;
        }
        int h = item.getHeight();
        if (h < dpToPx(res, 24) || h > dpToPx(res, 110)) {
            return false;
        }
        StringBuilder sb = new StringBuilder();
        collectTextSnippet(item, 0, sb, 220);
        String text = sb.toString().toLowerCase(Locale.US);
        if (text.contains("comments") || text.contains("subscribe") || text.contains("unsubscribe")) {
            return false;
        }
        int hits = 0;
        if (text.contains("share")) hits++;
        if (text.contains("like")) hits++;
        if (text.contains("dislike")) hits++;
        if (text.contains("save")) hits++;
        if (text.contains("download")) hits++;
        if (text.contains("report")) hits++;
        if (text.contains("ask")) hits++;
        if (text.contains("remix") || text.contains("clip") || text.contains("thanks")) hits++;
        return hits >= 2;
    }

    private static ViewGroup findHorizontalActionScroller(View node, Resources res, int depth) {
        if (node == null || depth > 10 || !node.isShown()) {
            return null;
        }
        int minH = dpToPx(res, 24);
        int maxH = dpToPx(res, 96);
        if (node instanceof HorizontalScrollView) {
            int w = node.getWidth();
            int h = node.getHeight();
            if (w > dpToPx(res, 160) && h >= minH && h <= maxH) {
                return (ViewGroup) node;
            }
        }
        if (node instanceof ViewGroup && isRecyclerView(node)) {
            int w = node.getWidth();
            int h = node.getHeight();
            if (w > dpToPx(res, 160) && h >= minH && h <= maxH && w >= h * 2
                    && ((ViewGroup) node).getChildCount() >= 2) {
                return (ViewGroup) node;
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                ViewGroup found = findHorizontalActionScroller(vg.getChildAt(i), res, depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Positively verifies a watch item is the Comments teaser card (never a channel card or sponsor card).
     */
    private static boolean isVerifiedCommentsTeaser(View item) {
        if (item == null || !item.isShown()) {
            return false;
        }
        StringBuilder sb = new StringBuilder();
        collectTextSnippet(item, 0, sb, 180);
        String text = sb.toString().toLowerCase(Locale.US);
        if (text.contains("subscribe") || text.contains("unsubscribe")) {
            return false;
        }
        return text.contains("comment") || hasCommentResourceName(item, 0);
    }

    private static String extractTitleSignature(View titleItem, View channelItem) {
        StringBuilder sb = new StringBuilder();
        collectTextSnippet(titleItem, 0, sb, 64);
        sb.append('|');
        collectTextSnippet(channelItem, 0, sb, 32);
        return sb.toString();
    }

    private static void collectTextSnippet(View node, int depth, StringBuilder sb, int maxLen) {
        if (node == null || depth > 8 || sb.length() >= maxLen) {
            return;
        }
        boolean foundDirect = false;
        if (node instanceof TextView) {
            CharSequence t = ((TextView) node).getText();
            if (t != null && t.length() > 0) {
                sb.append(t, 0, Math.min(t.length(), maxLen - sb.length())).append(' ');
                foundDirect = true;
            }
        }
        CharSequence cd = node.getContentDescription();
        if (cd != null && cd.length() > 0 && sb.length() < maxLen) {
            sb.append(cd, 0, Math.min(cd.length(), maxLen - sb.length())).append(' ');
            foundDirect = true;
        }
        // Litho ComponentHost renders text via TextDrawable (not TextView); read AccessibilityNodeInfo fallback!
        if (!foundDirect && sb.length() < maxLen) {
            appendAccessibilityText(node, sb, maxLen);
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count && sb.length() < maxLen; i++) {
                collectTextSnippet(vg.getChildAt(i), depth + 1, sb, maxLen);
            }
        }
    }

    private static void appendAccessibilityText(View node, StringBuilder sb, int maxLen) {
        AccessibilityNodeInfo info = null;
        try {
            info = node.createAccessibilityNodeInfo();
            if (info == null) {
                return;
            }
            CharSequence t = info.getText();
            if (t != null && t.length() > 0 && sb.length() < maxLen) {
                sb.append(t, 0, Math.min(t.length(), maxLen - sb.length())).append(' ');
            }
            CharSequence d = info.getContentDescription();
            if (d != null && d.length() > 0 && sb.length() < maxLen) {
                sb.append(d, 0, Math.min(d.length(), maxLen - sb.length())).append(' ');
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "appendAccessibilityText failed: " + ex.getMessage());
        } finally {
            if (info != null) {
                try {
                    info.recycle();
                } catch (Exception ex) {
                    Logger.printDebug(() -> "AccessibilityNodeInfo recycle failed: " + ex.getMessage());
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Docking YouTube's live Comments Engagement Panel (obfuscation-proof!)
    // -------------------------------------------------------------------------

    private static boolean hasValidDockedComments(WatchState state) {
        View panel = state.dockedPanelRootRef.get();
        View rv = state.dockedCommentsRvRef.get();
        return panel != null && panel.isAttachedToWindow()
                && panel.getVisibility() == View.VISIBLE
                && rv != null && rv.isAttachedToWindow()
                && rv.getVisibility() == View.VISIBLE
                && state.hostView != null
                && isDescendantOf(panel, state.hostView);
    }

    private static boolean tryDockLiveCommentsPanel(
            FrameLayout contentRoot,
            ArrayList<ViewGroup> allRvs,
            int screenW,
            int screenH,
            final WatchState state,
            YouTubeTabletWatchViews.UnifiedWatchScrollHost host
    ) {
        if (contentRoot == null || host == null) {
            return false;
        }
        ViewGroup leftWatchRv = state.leftWatchRvRef.get();
        CommentsPanelMatch match = findCommentsPanelByDiff(allRvs, leftWatchRv, screenW, screenH, state);
        if (match == null || match.panelRoot == null || match.commentsRv == null) {
            return false;
        }

        ViewParent origParent = match.panelRoot.getParent();
        if (!(origParent instanceof ViewGroup)) {
            return false;
        }
        ViewGroup origParentGroup = (ViewGroup) origParent;

        // Safety check: NEVER reparent anything that contains leftWatchRv, Related Videos, or our host.
        if (isAncestorOf(match.panelRoot, leftWatchRv) || isAncestorOf(match.panelRoot, host)) {
            return false;
        }
        for (ViewGroup relRv : state.preExistingRightRvs.keySet()) {
            if (relRv != null && isAncestorOf(match.panelRoot, relRv)) {
                return false;
            }
        }

        undockCommentsPanel(state);

        int origIndex = origParentGroup.indexOfChild(match.panelRoot);
        ViewGroup.LayoutParams origLp = match.panelRoot.getLayoutParams();

        state.engagementWrapperRef = new WeakReference<>(match.wrapperToHide);
        state.dockedPanelOriginalParentRef = new WeakReference<>(origParentGroup);
        state.dockedPanelOriginalIndex = origIndex;
        state.dockedPanelOriginalLp = origLp;
        state.dockedPanelRootRef = new WeakReference<>(match.panelRoot);
        state.dockedCommentsRvRef = new WeakReference<>(match.commentsRv);
        state.dockedCommentComposerRef = new WeakReference<>(match.composerView);

        if (YouTubeAddonSettings.TABLET_WATCH_HIDE_COMMENTS_HEADER.get()
                && match.headerToHide != null && match.headerToHide != match.commentsRv) {
            state.hiddenPanelHeaderRef = new WeakReference<>(match.headerToHide);
            state.hiddenPanelHeaderPrevVis = match.headerToHide.getVisibility();
            match.headerToHide.setVisibility(View.GONE);
        }

        if (YouTubeAddonSettings.TABLET_WATCH_COLLAPSE_COMPOSER.get()
                && match.composerView != null && match.composerView != match.commentsRv) {
            collapseComposerVisually(match.composerView, state);
        }

        try {
            match.panelRoot.animate().cancel();
            match.panelRoot.setTranslationX(0f);
            match.panelRoot.setTranslationY(0f);
            match.panelRoot.setScaleX(1f);
            match.panelRoot.setScaleY(1f);
            match.panelRoot.setAlpha(1f);
            origParentGroup.removeView(match.panelRoot);
            host.setCommentsBodyView(match.panelRoot, match.commentsRv, match.composerView);

            if (match.wrapperToHide != null
                    && !isAncestorOf(match.wrapperToHide, host)
                    && !isAncestorOf(match.wrapperToHide, leftWatchRv)) {
                boolean wrapperOwnsRelated = false;
                for (ViewGroup relRv : state.preExistingRightRvs.keySet()) {
                    if (relRv != null && isAncestorOf(match.wrapperToHide, relRv)) {
                        wrapperOwnsRelated = true;
                        break;
                    }
                }
                if (!wrapperOwnsRelated) {
                    state.wrapperPrevVisibility = match.wrapperToHide.getVisibility();
                    match.wrapperToHide.setVisibility(View.INVISIBLE);
                    state.wrapperHiddenByUs = true;
                    attachWrapperMonitor(match.wrapperToHide, state);
                }
            }
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "tryDockLiveCommentsPanel failed", ex);
            undockCommentsPanel(state);
            return false;
        }
    }

    private static final class CommentsPanelMatch {
        ViewGroup wrapperToHide;
        View panelRoot;
        View commentsRv;
        View headerToHide;
        View composerView;
    }

    /**
     * Finds the live Comments Engagement Panel without depending on obfuscated class names:
     * looks for a visible vertical RecyclerView that is NOT leftWatchRv and NOT a pre-existing
     * Related Videos RecyclerView, then walks up to the panel root right below the shared watch ancestor.
     */
    private static CommentsPanelMatch findCommentsPanelByDiff(
            ArrayList<ViewGroup> allRvs,
            ViewGroup leftWatchRv,
            int screenW,
            int screenH,
            WatchState state
    ) {
        int[] loc = new int[2];
        boolean recentlyAutoOpened = (SystemClock.uptimeMillis() - state.lastCommentsAutoClickMs) < 4500L;

        for (int i = 0; i < allRvs.size(); i++) {
            ViewGroup rv = allRvs.get(i);
            if (rv == null || rv == leftWatchRv || !rv.isShown() || isInsideOurHost(rv)) {
                continue;
            }
            if (Boolean.TRUE.equals(state.preExistingRightRvs.get(rv))) {
                continue;
            }
            // Must be a vertical scrollable comments list of reasonable size (not a horizontal chip/button bar).
            int w = rv.getWidth();
            int h = rv.getHeight();
            if (w < (int) (screenW * 0.18f) || h < (int) (screenH * 0.25f) || w > h * 3) {
                continue;
            }

            // Walk up to find the panel root right below the common ancestor with leftWatchRv / Related Videos.
            View panelRoot = findIsolatedPanelRoot(rv, leftWatchRv, state);
            if (panelRoot == null || panelRoot == rv) {
                continue;
            }

            // Never steal Description / Ask / Chapters / Transcript / Live Chat panels.
            if (hasNonCommentsHeaderTitle(panelRoot, 0)) {
                continue;
            }

            View composer = findCommentComposerView(panelRoot, rv, 0);
            boolean confirmedComments = composer != null
                    || hasCommentsHeaderTitle(panelRoot, 0)
                    || hasCommentResourceName(panelRoot, 0);

            if (!confirmedComments && recentlyAutoOpened) {
                panelRoot.getLocationInWindow(loc);
                if (loc[0] >= (int) (screenW * 0.35f)) {
                    confirmedComments = true;
                }
            }
            if (!confirmedComments) {
                continue;
            }

            CommentsPanelMatch m = new CommentsPanelMatch();
            m.commentsRv = rv;
            m.composerView = composer;
            m.panelRoot = panelRoot;
            m.wrapperToHide = resolveSafeWrapperToHide(panelRoot, leftWatchRv, state);
            m.headerToHide = findPanelHeaderBar(panelRoot, rv);
            return m;
        }
        return null;
    }

    /**
     * Walks upward from commentsRv to find the highest View container that does NOT contain
     * leftWatchRv or any Related Videos RecyclerView, then steps down 1 level if its parent is an
     * EngagementPanel wrapper so YouTube's wrapper stays attached for Description/Ask.
     */
    private static View findIsolatedPanelRoot(View commentsRv, ViewGroup leftWatchRv, WatchState state) {
        View highestIsolated = commentsRv;
        View secondHighest = commentsRv;
        ViewParent p = commentsRv.getParent();
        int steps = 0;

        while (p instanceof ViewGroup && steps < 12) {
            ViewGroup vg = (ViewGroup) p;
            if (vg.getId() == android.R.id.content) {
                break;
            }
            if (leftWatchRv != null && isAncestorOf(vg, leftWatchRv)) {
                break;
            }
            boolean touchesRelated = false;
            for (ViewGroup relRv : state.preExistingRightRvs.keySet()) {
                if (relRv != null && isAncestorOf(vg, relRv)) {
                    touchesRelated = true;
                    break;
                }
            }
            if (touchesRelated) {
                break;
            }
            secondHighest = highestIsolated;
            highestIsolated = vg;
            p = vg.getParent();
            steps++;
        }

        // Prefer secondHighest if highestIsolated is an outer wrapper holding only 1 active panel,
        // so YouTube can still inflate Description/Ask into highestIsolated later.
        if (secondHighest != commentsRv && secondHighest.getParent() == highestIsolated) {
            return secondHighest;
        }
        return highestIsolated;
    }

    private static ViewGroup resolveSafeWrapperToHide(View panelRoot, ViewGroup leftWatchRv, WatchState state) {
        ViewParent p = panelRoot.getParent();
        if (!(p instanceof ViewGroup)) {
            return null;
        }
        ViewGroup vg = (ViewGroup) p;
        if (vg.getId() == android.R.id.content || isAncestorOf(vg, leftWatchRv)) {
            return null;
        }
        for (ViewGroup relRv : state.preExistingRightRvs.keySet()) {
            if (relRv != null && isAncestorOf(vg, relRv)) {
                return null;
            }
        }
        return vg;
    }

    private static void attachWrapperMonitor(final ViewGroup wrapper, final WatchState state) {
        if (wrapper == null) {
            return;
        }
        if (state.wrapperMonitorListener != null) {
            try {
                wrapper.removeOnLayoutChangeListener(state.wrapperMonitorListener);
            } catch (Exception ex) {
                Logger.printDebug(() -> "remove wrapperMonitorListener failed: " + ex.getMessage());
            }
        }
        state.wrapperMonitorListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v,
                    int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom
            ) {
                checkWrapperForNonCommentsPanel(state);
            }
        };
        wrapper.addOnLayoutChangeListener(state.wrapperMonitorListener);
    }

    private static void checkWrapperForNonCommentsPanel(WatchState state) {
        ViewGroup wrapper = state.engagementWrapperRef.get();
        if (wrapper == null || !state.wrapperHiddenByUs) {
            return;
        }
        boolean hasOtherActiveChild = false;
        int count = wrapper.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = wrapper.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE && child.getWidth() > 0 && child.getHeight() > 40) {
                if (hasNonCommentsHeaderTitle(child, 0) || hasVisibleContentChildren(child)) {
                    hasOtherActiveChild = true;
                    break;
                }
            }
        }
        int targetVis = hasOtherActiveChild ? View.VISIBLE : View.INVISIBLE;
        if (wrapper.getVisibility() != targetVis) {
            wrapper.setVisibility(targetVis);
        }
    }

    private static boolean hasVisibleContentChildren(View v) {
        if (!(v instanceof ViewGroup)) {
            return false;
        }
        ViewGroup vg = (ViewGroup) v;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE && c.getHeight() > 40) {
                return true;
            }
        }
        return false;
    }

    private static void undockCommentsPanel(WatchState state) {
        if (state == null) {
            return;
        }
        if (state.hostView != null) {
            state.hostView.restoreCommentsRvPadding();
        }
        View hiddenHeader = state.hiddenPanelHeaderRef.get();
        if (hiddenHeader != null) {
            try {
                hiddenHeader.setVisibility(state.hiddenPanelHeaderPrevVis);
            } catch (Exception ex) {
                Logger.printDebug(() -> "restore hiddenHeader failed: " + ex.getMessage());
            }
            state.hiddenPanelHeaderRef = new WeakReference<>(null);
        }

        View composer = state.dockedCommentComposerRef.get();
        if (composer != null) {
            restoreComposerVisually(composer, state);
        }

        View panelRoot = state.dockedPanelRootRef.get();
        ViewGroup origParent = state.dockedPanelOriginalParentRef.get();
        if (panelRoot != null) {
            try {
                ViewParent currentParent = panelRoot.getParent();
                if (currentParent instanceof ViewGroup && currentParent != origParent) {
                    ((ViewGroup) currentParent).removeView(panelRoot);
                }
                if (origParent != null && origParent.isAttachedToWindow() && panelRoot.getParent() == null) {
                    int idx = Math.max(0, Math.min(state.dockedPanelOriginalIndex, origParent.getChildCount()));
                    if (state.dockedPanelOriginalLp != null) {
                        origParent.addView(panelRoot, idx, state.dockedPanelOriginalLp);
                    } else {
                        origParent.addView(panelRoot, idx);
                    }
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "undockCommentsPanel reparent failed: " + ex.getMessage());
            }
        }

        ViewGroup wrapper = state.engagementWrapperRef.get();
        if (wrapper != null) {
            try {
                if (state.wrapperMonitorListener != null) {
                    wrapper.removeOnLayoutChangeListener(state.wrapperMonitorListener);
                }
                if (state.wrapperHiddenByUs) {
                    wrapper.setVisibility(state.wrapperPrevVisibility);
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "undockCommentsPanel wrapper restore failed: " + ex.getMessage());
            }
        }

        state.wrapperHiddenByUs = false;
        state.engagementWrapperRef = new WeakReference<>(null);
        state.dockedPanelOriginalParentRef = new WeakReference<>(null);
        state.dockedPanelRootRef = new WeakReference<>(null);
        state.dockedCommentsRvRef = new WeakReference<>(null);
        state.dockedCommentComposerRef = new WeakReference<>(null);
        state.dockedPanelOriginalLp = null;
        state.dockedPanelOriginalIndex = -1;
    }

    private static View findPanelHeaderBar(View panelRoot, View commentsRv) {
        if (!(panelRoot instanceof ViewGroup)) {
            return null;
        }
        ViewGroup vg = (ViewGroup) panelRoot;
        int rvTop = getRelativeTop(commentsRv, vg);
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c == null || c == commentsRv || isAncestorOf(c, commentsRv) || !c.isShown()) {
                continue;
            }
            String idName = getResourceEntryNameSafe(c);
            if (idName.contains("header") || (c.getBottom() <= rvTop + 16 && c.getHeight() > 0 && c.getHeight() < 260)) {
                return c;
            }
        }
        return null;
    }

    private static View findCommentComposerView(View node, View commentsRv, int depth) {
        if (node == null || depth > 7 || node == commentsRv) {
            return null;
        }
        String idName = getResourceEntryNameSafe(node);
        if (idName.contains("comment_composer")
                || idName.contains("add_comment")
                || idName.contains("create_comment")
                || idName.contains("composer")) {
            return node;
        }
        if (node instanceof TextView) {
            CharSequence txt = ((TextView) node).getText();
            CharSequence hint = ((TextView) node).getHint();
            if (isCommentComposerText(txt) || isCommentComposerText(hint)) {
                return findClickableAncestor(node, 4);
            }
        }
        CharSequence cd = node.getContentDescription();
        if (isCommentComposerText(cd)) {
            return findClickableAncestor(node, 3);
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                View found = findCommentComposerView(vg.getChildAt(i), commentsRv, depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isCommentComposerText(CharSequence cs) {
        if (cs == null || cs.length() == 0) {
            return false;
        }
        String s = cs.toString().trim().toLowerCase(Locale.US);
        return s.contains("add a comment")
                || s.contains("add a public comment")
                || s.contains("comment as ")
                || s.equals("comment...");
    }

    private static boolean hasCommentsHeaderTitle(View node, int depth) {
        if (node == null || depth > 6 || !node.isShown()) {
            return false;
        }
        String s = readSingleNodeLabel(node);
        if (s.equals("comments") || s.startsWith("comments ")) {
            return true;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                if (hasCommentsHeaderTitle(vg.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hasNonCommentsHeaderTitle(View node, int depth) {
        if (node == null || depth > 5 || !node.isShown()) {
            return false;
        }
        String s = readSingleNodeLabel(node);
        if (!s.isEmpty()) {
            for (int i = 0; i < NON_COMMENTS_PANEL_TITLES.length; i++) {
                if (s.equals(NON_COMMENTS_PANEL_TITLES[i])) {
                    return true;
                }
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                if (hasNonCommentsHeaderTitle(vg.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String readSingleNodeLabel(View node) {
        if (node instanceof TextView) {
            CharSequence txt = ((TextView) node).getText();
            if (txt != null && txt.length() > 0) {
                return txt.toString().trim().toLowerCase(Locale.US);
            }
        }
        CharSequence cd = node.getContentDescription();
        if (cd != null && cd.length() > 0) {
            return cd.toString().trim().toLowerCase(Locale.US);
        }
        StringBuilder sb = new StringBuilder();
        appendAccessibilityText(node, sb, 48);
        return sb.toString().trim().toLowerCase(Locale.US);
    }

    private static boolean hasCommentResourceName(View node, int depth) {
        if (node == null || depth > 5) {
            return false;
        }
        if (getResourceEntryNameSafe(node).contains("comment")) {
            return true;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                if (hasCommentResourceName(vg.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void collapseComposerVisually(View composer, WatchState state) {
        try {
            composer.setAlpha(0f);
            ViewGroup.LayoutParams lp = composer.getLayoutParams();
            if (lp != null && lp.height != 1) {
                state.savedComposerOrigHeight = lp.height;
                state.composerHeightSaved = true;
                lp.height = 1;
                composer.setLayoutParams(lp);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "collapseComposerVisually failed: " + ex.getMessage());
        }
    }

    private static void restoreComposerVisually(View composer, WatchState state) {
        try {
            composer.setAlpha(1f);
            composer.setTranslationY(0f);
            ViewGroup.LayoutParams lp = composer.getLayoutParams();
            if (state != null && state.composerHeightSaved && lp != null) {
                lp.height = state.savedComposerOrigHeight;
                composer.setLayoutParams(lp);
                state.composerHeightSaved = false;
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "restoreComposerVisually failed: " + ex.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Merged-row Comment button action -> triggers YouTube's comment composer + keyboard
    // -------------------------------------------------------------------------

    private static void onCommentButtonClicked(final Activity activity, final WatchState state) {
        View composer = state.dockedCommentComposerRef.get();
        View panelRoot = state.dockedPanelRootRef.get();
        View commentsRv = state.dockedCommentsRvRef.get();

        if (composer == null && panelRoot != null) {
            composer = findCommentComposerView(panelRoot, commentsRv, 0);
            if (composer != null) {
                state.dockedCommentComposerRef = new WeakReference<>(composer);
            }
        }
        if (composer == null && commentsRv instanceof ViewGroup) {
            composer = findCommentComposerView(commentsRv, null, 0);
            if (composer != null) {
                state.dockedCommentComposerRef = new WeakReference<>(composer);
            }
        }

        if (composer != null && composer.isAttachedToWindow()) {
            clickViewDirect(composer);
            return;
        }

        View teaser = state.commentsTeaserRef.get();
        if (teaser != null && teaser.isAttachedToWindow()) {
            clickViewDirect(teaser);
            MAIN_HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    View p = state.dockedPanelRootRef.get();
                    View rv = state.dockedCommentsRvRef.get();
                    View c = state.dockedCommentComposerRef.get();
                    if (c == null && p != null) {
                        c = findCommentComposerView(p, rv, 0);
                    }
                    if (c == null && rv != null) {
                        c = findCommentComposerView(rv, null, 0);
                    }
                    if (c != null) {
                        clickViewDirect(c);
                    }
                }
            }, 420L);
        }
    }

    private static void clickViewDirect(View target) {
        if (target == null) {
            return;
        }
        try {
            View clickable = findFirstClickableDescendant(target, 0);
            View toClick = clickable != null ? clickable : target;
            if (toClick.performClick()) {
                return;
            }
            if (target != toClick && target.performClick()) {
                return;
            }
            long now = SystemClock.uptimeMillis();
            float cx = Math.max(1f, toClick.getWidth() * 0.5f);
            float cy = Math.max(1f, toClick.getHeight() * 0.5f);
            MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, cx, cy, 0);
            MotionEvent up = MotionEvent.obtain(now, now + 20L, MotionEvent.ACTION_UP, cx, cy, 0);
            toClick.dispatchTouchEvent(down);
            toClick.dispatchTouchEvent(up);
            down.recycle();
            up.recycle();
        } catch (Exception ex) {
            Logger.printDebug(() -> "clickViewDirect failed: " + ex.getMessage());
        }
    }

    private static View findFirstClickableDescendant(View node, int depth) {
        if (node == null || depth > 5) {
            return null;
        }
        if (node.isClickable()) {
            return node;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                View found = findFirstClickableDescendant(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View findClickableAncestor(View v, int maxSteps) {
        View cur = v;
        for (int i = 0; i < maxSteps && cur != null; i++) {
            if (cur.isClickable()) {
                return cur;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return v;
    }

    // -------------------------------------------------------------------------
    // Direct View-based Button Extraction (ZERO bitmap slicing, ZERO cropped buttons!)
    // -------------------------------------------------------------------------

    static final class ViewCluster {
        final View view;
        final int cropLeft;
        final int cropRight;
        final boolean fullTargetWidth;

        ViewCluster(View view, int cropLeft, int cropRight, boolean fullTargetWidth) {
            this.view = view;
            this.cropLeft = cropLeft;
            this.cropRight = cropRight;
            this.fullTargetWidth = fullTargetWidth;
        }
    }

    /**
     * Extracts the Channel info cluster (avatar + name + subs) and Subscribe/Unsubscribe/Bell button(s)
     * directly from real Android View bounds inside channelItem — no bitmap scanning.
     */
    static ArrayList<ViewCluster> extractChannelClusters(View channelItem, Resources res) {
        ArrayList<ViewCluster> result = new ArrayList<>(3);
        if (channelItem == null) {
            return result;
        }
        int chW = channelItem.getWidth();
        if (chW <= 0) {
            return result;
        }

        ArrayList<View> clickables = new ArrayList<>(6);
        collectNonFullWidthClickables(channelItem, channelItem, chW, res, 0, clickables);

        Collections.sort(clickables, new Comparator<View>() {
            @Override
            public int compare(View a, View b) {
                return Integer.compare(getRelativeLeft(a, channelItem), getRelativeLeft(b, channelItem));
            }
        });

        if (clickables.size() >= 2) {
            // Each clickable cluster (Channel info on left, Join/Subscribe/Bell on right) maps 1:1 to its own View!
            for (int i = 0; i < clickables.size(); i++) {
                View v = clickables.get(i);
                result.add(new ViewCluster(v, 0, v.getWidth(), true));
            }
            return result;
        }

        if (clickables.size() == 1) {
            View btn = clickables.get(0);
            int btnLeft = getRelativeLeft(btn, channelItem);
            if (btnLeft >= (int) (chW * 0.40f)) {
                // Single right-side Subscribe/Bell button; left side of channelItem holds avatar + name + subs.
                int leftContentRight = measureLeftSubtreeMaxRight(channelItem, channelItem, btnLeft, 0);
                int pad = dpToPx(res, 12);
                int estimatedRight = estimateChannelLeftContentWidth(channelItem, res);
                int targetLeftRight = leftContentRight > dpToPx(res, 40)
                        ? Math.min(btnLeft, leftContentRight + pad)
                        : Math.min(btnLeft, estimatedRight);
                result.add(new ViewCluster(channelItem, 0, Math.max(dpToPx(res, 96), targetLeftRight), false));
                result.add(new ViewCluster(btn, 0, btn.getWidth(), true));
                return result;
            }
        }

        // Litho fallback: group visible leaf View bounds separated by a wide blank middle gap (> 28dp)
        // so we remove empty horizontal whitespace without ever cutting through text or icons.
        ArrayList<int[]> leafBounds = new ArrayList<>(8);
        collectLeafHorizontalBounds(channelItem, channelItem, chW, res, 0, leafBounds);
        if (leafBounds.size() >= 2) {
            Collections.sort(leafBounds, new Comparator<int[]>() {
                @Override
                public int compare(int[] a, int[] b) {
                    return Integer.compare(a[0], b[0]);
                }
            });
            int mergeGap = dpToPx(res, 28);
            int pad = dpToPx(res, 8);
            ArrayList<int[]> merged = new ArrayList<>(3);
            int curL = leafBounds.get(0)[0];
            int curR = leafBounds.get(0)[1];
            for (int i = 1; i < leafBounds.size(); i++) {
                int[] next = leafBounds.get(i);
                if (next[0] <= curR + mergeGap) {
                    curR = Math.max(curR, next[1]);
                } else {
                    merged.add(new int[]{curL, curR});
                    curL = next[0];
                    curR = next[1];
                }
            }
            merged.add(new int[]{curL, curR});
            if (merged.size() >= 2) {
                for (int i = 0; i < merged.size(); i++) {
                    int[] seg = merged.get(i);
                    int cL = Math.max(0, seg[0] - pad);
                    int cR = Math.min(chW, seg[1] + pad);
                    if (cR - cL >= dpToPx(res, 28)) {
                        result.add(new ViewCluster(channelItem, cL, cR, false));
                    }
                }
                if (!result.isEmpty()) {
                    return result;
                }
            }
        }

        // Final safe fallback: keep the entire channel row intact without clipping anything.
        result.add(new ViewCluster(channelItem, 0, chW, true));
        return result;
    }

    private static void collectLeafHorizontalBounds(
            View node,
            View root,
            int rootWidth,
            Resources res,
            int depth,
            ArrayList<int[]> out
    ) {
        if (node == null || depth > 6 || !node.isShown()) {
            return;
        }
        int w = node.getWidth();
        int h = node.getHeight();
        if (w <= 0 || h < dpToPx(res, 12)) {
            return;
        }
        boolean isLeafContent = (node instanceof TextView || node instanceof ImageView)
                || (!(node instanceof ViewGroup) && w < (int) (rootWidth * 0.72f))
                || (node instanceof ViewGroup && ((ViewGroup) node).getChildCount() == 0 && w < (int) (rootWidth * 0.72f));
        if (node != root && isLeafContent && w < (int) (rootWidth * 0.75f)) {
            int l = getRelativeLeft(node, root);
            int r = l + w;
            if (r > l && l >= 0 && r <= rootWidth + 4) {
                out.add(new int[]{l, Math.min(rootWidth, r)});
            }
            return;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                collectLeafHorizontalBounds(vg.getChildAt(i), root, rootWidth, res, depth + 1, out);
            }
        }
    }

    private static void collectNonFullWidthClickables(
            View node,
            View root,
            int rootWidth,
            Resources res,
            int depth,
            ArrayList<View> out
    ) {
        if (node == null || depth > 6 || !node.isShown()) {
            return;
        }
        if (node != root && node.isClickable()
                && node.getWidth() >= dpToPx(res, 32)
                && node.getWidth() <= (int) (rootWidth * 0.80f)
                && node.getHeight() >= dpToPx(res, 24)) {
            out.add(node);
            return; // Keep outermost clickable cluster so we don't duplicate nested children.
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                collectNonFullWidthClickables(vg.getChildAt(i), root, rootWidth, res, depth + 1, out);
            }
        }
    }

    private static int measureLeftSubtreeMaxRight(View node, View root, int maxX, int depth) {
        if (node == null || depth > 6 || !node.isShown()) {
            return 0;
        }
        int best = 0;
        if (node != root && (node instanceof TextView || node instanceof ImageView)) {
            int l = getRelativeLeft(node, root);
            int r = l + node.getWidth();
            if (l < maxX && r <= maxX + 16) {
                best = r;
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                int sub = measureLeftSubtreeMaxRight(vg.getChildAt(i), root, maxX, depth + 1);
                if (sub > best) {
                    best = sub;
                }
            }
        }
        return best;
    }

    private static int estimateChannelLeftContentWidth(View channelItem, Resources res) {
        StringBuilder sb = new StringBuilder();
        collectTextSnippet(channelItem, 0, sb, 64);
        String raw = sb.toString()
                .replaceAll("(?i)go to channel", "")
                .replaceAll("(?i)subscribe.*", "")
                .replaceAll("(?i)unsubscribe.*", "")
                .replaceAll("(?i)current setting.*", "")
                .replaceAll("(?i)notifications.*", "")
                .trim();
        if (raw.isEmpty()) {
            return dpToPx(res, 210);
        }
        Paint measurePaint = new Paint();
        measurePaint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 15f, res.getDisplayMetrics()));
        float textW = measurePaint.measureText(raw);
        // Avatar (36dp) + left/right padding & spacing (40dp) + measured channel name & subscriber count.
        return Math.min(dpToPx(res, 320), Math.max(dpToPx(res, 140), dpToPx(res, 76) + Math.round(textW)));
    }

    /**
     * Extracts each individual action pill View (Like/Dislike, Share, Ask, Save, Download, Report...)
     * directly from YouTube's horizontal action scroller or Litho action row — every pill renders at 100% full width.
     */
    static ArrayList<View> extractActionPillViews(View actionContainer, Resources res) {
        ArrayList<View> pills = new ArrayList<>(8);
        if (!(actionContainer instanceof ViewGroup)) {
            return pills;
        }
        ViewGroup host = (ViewGroup) actionContainer;
        // Unwrap single-child wrappers (e.g. HorizontalScrollView -> LinearLayout / LithoView).
        for (int unwrap = 0; unwrap < 6; unwrap++) {
            if (host.getChildCount() == 1 && host.getChildAt(0) instanceof ViewGroup) {
                host = (ViewGroup) host.getChildAt(0);
            } else {
                break;
            }
        }

        int minW = dpToPx(res, 28);
        int minH = dpToPx(res, 22);
        int count = host.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = host.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE
                    && child.getWidth() >= minW && child.getHeight() >= minH) {
                pills.add(child);
            }
        }
        if (pills.size() < 2) {
            // Litho fallback: find outermost non-full-width clickable pill nodes arranged horizontally.
            pills.clear();
            int rootW = Math.max(1, actionContainer.getWidth());
            collectNonFullWidthClickables(actionContainer, actionContainer, rootW, res, 0, pills);
        }
        Collections.sort(pills, new Comparator<View>() {
            @Override
            public int compare(View a, View b) {
                return Integer.compare(getRelativeLeft(a, actionContainer), getRelativeLeft(b, actionContainer));
            }
        });
        return pills;
    }

    // Custom UI widgets extracted to YouTubeTabletWatchViews.java.

    // -------------------------------------------------------------------------
    // Shared View & Theme utilities
    // -------------------------------------------------------------------------

    private static int resolveWatchSurfaceColor(Activity activity, View reference) {
        View cur = reference;
        for (int i = 0; i < 6 && cur != null; i++) {
            Drawable bg = cur.getBackground();
            if (bg instanceof ColorDrawable) {
                int c = ((ColorDrawable) bg).getColor();
                if (Color.alpha(c) > 220) {
                    return c;
                }
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return isDarkTheme(activity) ? 0xFF0F0F0F : 0xFFFFFFFF;
    }

    static boolean isDarkTheme(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static boolean isImeOrDialogActive(Activity activity, View anchor) {
        if (activity == null) {
            return false;
        }
        try {
            if (!activity.hasWindowFocus()) {
                return true;
            }
            View focus = activity.getCurrentFocus();
            if (focus instanceof EditText) {
                return true;
            }
            if (Build.VERSION.SDK_INT >= 30 && anchor != null) {
                WindowInsets insets = anchor.getRootWindowInsets();
                if (insets != null && insets.isVisible(WindowInsets.Type.ime())) {
                    return true;
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "isImeOrDialogActive check failed: " + ex.getMessage());
        }
        return false;
    }

    private static float getEffectiveAlpha(View v) {
        float alpha = 1f;
        View cur = v;
        int steps = 0;
        while (cur != null && steps < 12) {
            alpha *= cur.getAlpha();
            if (alpha < 0.05f) {
                return alpha;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
            steps++;
        }
        return alpha;
    }

    private static boolean isRecyclerView(View v) {
        if (v == null) {
            return false;
        }
        Class<?> cls = v.getClass();
        for (int depth = 0; depth < 6 && cls != null && cls != ViewGroup.class && cls != Object.class; depth++) {
            String name = cls.getName();
            if (name.contains("RecyclerView")) {
                return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    private static boolean isInsideOurHost(View v) {
        ViewParent p = v.getParent();
        while (p instanceof View) {
            if (HOST_TAG.equals(((View) p).getTag())) {
                return true;
            }
            p = p.getParent();
        }
        return false;
    }

    private static boolean isDescendantOf(View child, View potentialAncestor) {
        if (child == null || potentialAncestor == null) {
            return false;
        }
        ViewParent p = child.getParent();
        while (p instanceof View) {
            if (p == potentialAncestor) {
                return true;
            }
            p = p.getParent();
        }
        return false;
    }

    private static boolean isAncestorOf(View potentialAncestor, View child) {
        return potentialAncestor == child || isDescendantOf(child, potentialAncestor);
    }

    private static int getRelativeLeft(View child, View ancestor) {
        int left = 0;
        View cur = child;
        while (cur != null && cur != ancestor) {
            left += cur.getLeft();
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return left;
    }

    private static int getRelativeTop(View child, View ancestor) {
        int top = 0;
        View cur = child;
        while (cur != null && cur != ancestor) {
            top += cur.getTop();
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return top;
    }

    private static String getResourceEntryNameSafe(View v) {
        if (v == null) {
            return "";
        }
        int id = v.getId();
        if (id == View.NO_ID || id == 0) {
            return "";
        }
        try {
            Resources res = v.getResources();
            if (res != null) {
                String name = res.getResourceEntryName(id);
                return name != null ? name.toLowerCase(Locale.US) : "";
            }
        } catch (Resources.NotFoundException ex) {
            return "";
        } catch (Exception ex) {
            Logger.printDebug(() -> "getResourceEntryNameSafe failed: " + ex.getMessage());
        }
        return "";
    }

    static int dpToPx(Resources res, int dp) {
        if (res == null) {
            return dp * 2;
        }
        return Math.round(dp * res.getDisplayMetrics().density);
    }
}
