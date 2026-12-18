package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Tablet landscape watch layout controller.
 *
 * Design principles:
 * 1. Disabled patch does nothing: when TABLET_WATCH_ENABLED is false, zero listeners or views
 *    are attached and any previously docked panel is immediately restored.
 * 2. Native-first metadata: YouTube's real left watch RecyclerView renders the video title,
 *    channel row, and action bar natively at 120Hz (zero LiveViewSlot canvas mirroring, zero
 *    Litho view slicing, full compatibility with single-row Minimal / Classic action bars).
 * 3. Proper Z-order: the Comments dock container is mounted as a sibling inside the left watch
 *    RecyclerView's own parent container (never on android.R.id.content), so bottom sheets,
 *    3-dot menus, dialogs, and fullscreen/miniplayer transitions always render above it.
 * 4. Instant EngagementPanel safety: attaches an OnHierarchyChangeListener to the Comments
 *    panel's original parent so Replies dock cleanly on top of Comments while any non-Comments
 *    panel (Description, Chapters, Transcript, Ask, etc.) immediately restores the native
 *    right-side panel wrapper on the same frame.
 * 5. Event-driven: uses debounced OnLayoutChangeListener, OnScrollChangeListener, and
 *    OnHierarchyChangeListener instead of background polling loops.
 */
@SuppressWarnings("unused")
public final class YouTubeTabletWatchLayout {

    private static final String DOCK_TAG = "morphe_yt_tablet_watch_dock_v3";

    private static final int TABLET_MIN_WIDTH_DP = 600;
    private static final int SYNC_DEBOUNCE_MS = 160;
    private static final int AUTO_OPEN_DELAY_MS = 320;
    private static final int MAX_TREE_DEPTH = 24;
    private static final int MIN_DOCK_HEIGHT_DP = 140;
    private static final int DEFAULT_DARK_SURFACE = 0xFF0F0F0F;
    private static final int DEFAULT_LIGHT_SURFACE = 0xFFFFFFFF;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<Activity, ActivityWatchState> STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile boolean patchIncluded;
    private static volatile boolean lifecycleRegistered;
    private static volatile String lastDebugSignature = "";
    private static WeakReference<Activity> activeActivityRef = new WeakReference<>(null);

    private static void logDebugOnce(String signature, String message) {
        if (!signature.equals(lastDebugSignature)) {
            lastDebugSignature = signature;
            Logger.printDebug(() -> "[TabletWatch] " + message);
        }
    }

    private static final class ActivityWatchState {
        final WeakReference<Activity> activityRef;
        boolean listenersAttached;
        boolean resumed;

        WeakReference<View> decorViewRef = new WeakReference<>(null);
        WeakReference<ViewGroup> leftWatchRvRef = new WeakReference<>(null);
        WeakReference<ViewGroup> dockParentRef = new WeakReference<>(null);
        @Nullable
        YouTubeTabletWatchViews.CommentsDockContainer dockContainer;

        // Tracked docked Comments panel (always reversible back to origParent).
        @Nullable
        View dockedCommentsRoot;
        @Nullable
        ViewGroup dockedCommentsOrigParent;
        int dockedCommentsOrigIndex = -1;
        @Nullable
        ViewGroup.LayoutParams dockedCommentsOrigLp;
        @Nullable
        View hiddenRightWrapper;
        int hiddenRightWrapperOrigVis = View.VISIBLE;
        @Nullable
        ViewGroup observedPanelContainer;
        @Nullable
        ViewGroup.OnHierarchyChangeListener panelHierarchyListener;

        // Tracked docked Replies panel layered over Comments when user opens replies.
        @Nullable
        View dockedRepliesRoot;
        @Nullable
        ViewGroup dockedRepliesOrigParent;
        int dockedRepliesOrigIndex = -1;
        @Nullable
        ViewGroup.LayoutParams dockedRepliesOrigLp;

        // Reversible UI polish views (comments header / inline composer).
        final List<View> hiddenHeaderViews = new ArrayList<>();
        final List<View> hiddenComposerViews = new ArrayList<>();
        boolean composerExpandedByUser;

        // Per-video auto-open tracking (never loops/spams clicks).
        String lastVideoSignature = "";
        boolean autoOpenAttemptedForVideo;
        boolean userClosedCommentsForVideo;

        @Nullable
        View.OnLayoutChangeListener decorLayoutListener;
        @Nullable
        View.OnScrollChangeListener leftRvScrollListener;

        final Runnable syncRunnable = this::runSyncSafe;
        final Runnable autoOpenRunnable = this::runAutoOpenSafe;

        ActivityWatchState(Activity activity) {
            this.activityRef = new WeakReference<>(activity);
        }

        private void runSyncSafe() {
            Activity activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            try {
                syncActivity(activity, this);
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeTabletWatchLayout sync failure", ex);
            }
        }

        private void runAutoOpenSafe() {
            Activity activity = activityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            try {
                attemptAutoOpenComments(activity, this);
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeTabletWatchLayout autoOpen failure", ex);
            }
        }
    }

    private YouTubeTabletWatchLayout() {
    }

    private static boolean isEnabled() {
        return patchIncluded && YouTubeAddonSettings.TABLET_WATCH_ENABLED.get();
    }

    /**
     * Injection point in MainActivity.onCreate().
     * When the setting is disabled, registers only minimal Activity reference tracking so live
     * toggling in Morphe settings works, without attaching any view/layout listeners.
     */
    public static void onTabletWatchLayoutEnabled(@Nullable Activity activity) {
        try {
            patchIncluded = true;
            if (activity == null) {
                return;
            }
            activeActivityRef = new WeakReference<>(activity);
            ensureLifecycleCallbacks(activity);
            Logger.printDebug(() -> "[TabletWatch] Hooked MainActivity.onCreate enabled="
                    + YouTubeAddonSettings.TABLET_WATCH_ENABLED.get()
                    + " tabletLandscape=" + isTabletLandscape(activity));
            if (!YouTubeAddonSettings.TABLET_WATCH_ENABLED.get()) {
                return;
            }
            ActivityWatchState state = getOrCreateState(activity);
            state.resumed = true;
            attachListenersIfNeeded(activity, state);
            scheduleSync(state, SYNC_DEBOUNCE_MS);
        } catch (Exception ex) {
            Logger.printException(() -> "onTabletWatchLayoutEnabled failure", ex);
        }
    }

    /**
     * Called by {@link YouTubeAddonSettings} whenever any tablet watch setting changes live.
     */
    public static void refreshFromSettings() {
        MAIN_HANDLER.post(() -> {
            try {
                if (!isEnabled()) {
                    teardownAllActivities();
                    return;
                }
                Activity activity = activeActivityRef.get();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    ActivityWatchState state = getOrCreateState(activity);
                    state.resumed = true;
                    attachListenersIfNeeded(activity, state);
                    // Re-apply header/composer visibility and unified scroll immediately.
                    if (state.dockedCommentsRoot != null) {
                        restorePolishViews(state);
                        applyCommentsPolish(state, state.dockedCommentsRoot);
                    }
                    scheduleSync(state, 40);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeTabletWatchLayout.refreshFromSettings failure", ex);
            }
        });
    }

    private static ActivityWatchState getOrCreateState(Activity activity) {
        synchronized (STATES) {
            ActivityWatchState state = STATES.get(activity);
            if (state == null) {
                state = new ActivityWatchState(activity);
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
        synchronized (YouTubeTabletWatchLayout.class) {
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
                    ActivityWatchState st = getOrCreateState(act);
                    st.resumed = true;
                    attachListenersIfNeeded(act, st);
                    scheduleSync(st, SYNC_DEBOUNCE_MS);
                }

                @Override
                public void onActivityPaused(Activity act) {
                    ActivityWatchState st;
                    synchronized (STATES) {
                        st = STATES.get(act);
                    }
                    if (st != null) {
                        st.resumed = false;
                        MAIN_HANDLER.removeCallbacks(st.syncRunnable);
                        MAIN_HANDLER.removeCallbacks(st.autoOpenRunnable);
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
                    ActivityWatchState st;
                    synchronized (STATES) {
                        st = STATES.remove(act);
                    }
                    if (st != null) {
                        teardownState(st);
                    }
                }
            });
        }
    }

    private static boolean isWatchHostActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.contains("WatchWhileActivity") || name.contains("MainActivity");
    }

    private static void attachListenersIfNeeded(Activity activity, ActivityWatchState state) {
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null) {
            return;
        }
        View prevDecor = state.decorViewRef.get();
        if (state.listenersAttached && prevDecor == decor) {
            return;
        }
        detachDecorListener(state);

        View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or, ob) -> {
            if (!isEnabled() || !state.resumed) {
                return;
            }
            scheduleSync(state, SYNC_DEBOUNCE_MS);
        };
        decor.addOnLayoutChangeListener(listener);
        state.decorViewRef = new WeakReference<>(decor);
        state.decorLayoutListener = listener;
        state.listenersAttached = true;
    }

    private static void detachDecorListener(ActivityWatchState state) {
        View prevDecor = state.decorViewRef.get();
        if (prevDecor != null && state.decorLayoutListener != null) {
            prevDecor.removeOnLayoutChangeListener(state.decorLayoutListener);
        }
        state.decorViewRef = new WeakReference<>(null);
        state.decorLayoutListener = null;
        state.listenersAttached = false;
    }

    private static void scheduleSync(ActivityWatchState state, long delayMs) {
        MAIN_HANDLER.removeCallbacks(state.syncRunnable);
        MAIN_HANDLER.postDelayed(state.syncRunnable, delayMs);
    }

    private static void teardownAllActivities() {
        List<ActivityWatchState> snapshot;
        synchronized (STATES) {
            snapshot = new ArrayList<>(STATES.values());
        }
        for (int i = 0; i < snapshot.size(); i++) {
            teardownState(snapshot.get(i));
        }
    }

    private static void teardownState(ActivityWatchState state) {
        MAIN_HANDLER.removeCallbacks(state.syncRunnable);
        MAIN_HANDLER.removeCallbacks(state.autoOpenRunnable);
        undockEverything(state);
        detachLeftRvScrollListener(state);
        removeDockContainer(state);
        detachDecorListener(state);
        state.lastVideoSignature = "";
        state.autoOpenAttemptedForVideo = false;
        state.userClosedCommentsForVideo = false;
        state.composerExpandedByUser = false;
    }

    // -------------------------------------------------------------------------
    // Core tablet landscape watch layout synchronization
    // -------------------------------------------------------------------------

    private static void syncActivity(Activity activity, ActivityWatchState state) {
        if (!isEnabled() || !state.resumed) {
            undockEverything(state);
            removeDockContainer(state);
            return;
        }

        if (!isTabletLandscape(activity)) {
            logDebugOnce("skip_not_tab_land", "Skipped: not tablet landscape");
            undockEverything(state);
            removeDockContainer(state);
            return;
        }

        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null || decor.getWidth() <= 0 || decor.getHeight() <= 0) {
            return;
        }

        WatchColumns columns = findTabletWatchColumns(decor);
        if (columns == null) {
            undockEverything(state);
            hideDockContainer(state);
            return;
        }

        logDebugOnce("columns_" + columns.leftScreenBounds.toShortString()
                        + "_" + columns.rightScreenBounds.toShortString(),
                "Watch columns matched left=" + columns.leftScreenBounds.toShortString()
                        + " right=" + columns.rightScreenBounds.toShortString());

        ViewGroup leftWatchRv = columns.leftWatchRv;
        attachLeftRvScrollListener(state, leftWatchRv);

        // Detect video changes cleanly via the first metadata item's text signature.
        String videoSig = readVideoSignature(leftWatchRv);
        if (!videoSig.isEmpty() && !videoSig.equals(state.lastVideoSignature)) {
            state.lastVideoSignature = videoSig;
            state.autoOpenAttemptedForVideo = false;
            state.userClosedCommentsForVideo = false;
            state.composerExpandedByUser = false;
            undockEverything(state);
        }

        // Check if YouTube currently has a non-Comments engagement panel open on the right.
        RightPanelMatch rightPanel = findRightEngagementPanel(decor, columns);
        if (rightPanel != null && !rightPanel.isComments && !rightPanel.isReplies) {
            logDebugOnce("right_other_" + getResourceEntryNameSafe(rightPanel.panelRoot),
                    "Native non-comments panel active: " + getResourceEntryNameSafe(rightPanel.panelRoot));
            // Description, Chapters, Transcript, Ask, etc. is open -> let it render natively.
            undockEverything(state);
            hideDockContainer(state);
            return;
        }

        // Verify previously docked Comments panel is still valid and not orphaned.
        if (state.dockedCommentsRoot != null) {
            if (!state.dockedCommentsRoot.isAttachedToWindow()
                    || state.dockedCommentsOrigParent == null
                    || !state.dockedCommentsOrigParent.isAttachedToWindow()) {
                undockEverything(state);
            }
        }

        // If Comments panel is newly open on the right, dock it into the left column.
        if (state.dockedCommentsRoot == null && rightPanel != null && rightPanel.isComments) {
            dockCommentsPanel(activity, state, leftWatchRv, rightPanel);
        }

        // If Comments is docked and a Replies panel just opened on the right, dock Replies on top.
        if (state.dockedCommentsRoot != null
                && state.dockedRepliesRoot == null
                && rightPanel != null
                && rightPanel.isReplies) {
            dockRepliesPanel(state, rightPanel);
        }

        if (state.dockedCommentsRoot != null) {
            updateDockGeometryAndControls(activity, state, leftWatchRv);
            return;
        }

        // Comments is not yet open. Show reopen pill (if enabled) or trigger single-shot auto-open.
        if (YouTubeAddonSettings.TABLET_WATCH_AUTO_OPEN_COMMENTS.get()
                && !state.autoOpenAttemptedForVideo
                && !state.userClosedCommentsForVideo) {
            MAIN_HANDLER.removeCallbacks(state.autoOpenRunnable);
            MAIN_HANDLER.postDelayed(state.autoOpenRunnable, AUTO_OPEN_DELAY_MS);
        }

        hideDockContainer(state);
    }

    private static void attemptAutoOpenComments(Activity activity, ActivityWatchState state) {
        if (!isEnabled() || !state.resumed || !isTabletLandscape(activity)) {
            return;
        }
        if (state.dockedCommentsRoot != null
                || state.autoOpenAttemptedForVideo
                || state.userClosedCommentsForVideo) {
            return;
        }
        ViewGroup leftWatchRv = state.leftWatchRvRef.get();
        if (leftWatchRv == null || !leftWatchRv.isAttachedToWindow()) {
            return;
        }
        View teaser = findCommentsTeaserChild(leftWatchRv);
        if (teaser == null) {
            logDebugOnce("auto_open_no_teaser_" + leftWatchRv.getChildCount(),
                    "Auto-open skipped: comments teaser not found in leftWatchRv children="
                            + leftWatchRv.getChildCount());
            return;
        }
        state.autoOpenAttemptedForVideo = true;
        logDebugOnce("auto_open_click_" + state.lastVideoSignature.hashCode(),
                "Clicking comments teaser child: " + teaser.getClass().getSimpleName());
        clickViewCleanly(teaser);
        scheduleSync(state, 240);
    }

    // -------------------------------------------------------------------------
    // Docking & reversible undocking
    // -------------------------------------------------------------------------

    private static void dockCommentsPanel(
            Activity activity,
            ActivityWatchState state,
            ViewGroup leftWatchRv,
            RightPanelMatch match
    ) {
        YouTubeTabletWatchViews.CommentsDockContainer dock = ensureDockContainer(activity, state, leftWatchRv);
        if (dock == null) {
            logDebugOnce("dock_no_parent", "Skipped docking: findSiblingOverlayParent returned null");
            return;
        }

        View panelRoot = match.panelRoot;
        ViewParent parent = panelRoot.getParent();
        if (!(parent instanceof ViewGroup)) {
            return;
        }
        ViewGroup origParent = (ViewGroup) parent;
        if (origParent == dock.getCommentsSlot()) {
            return;
        }
        final int origIndex = origParent.indexOfChild(panelRoot);
        if (origIndex < 0) {
            return;
        }

        state.dockedCommentsRoot = panelRoot;
        state.dockedCommentsOrigParent = origParent;
        state.dockedCommentsOrigIndex = origIndex;
        state.dockedCommentsOrigLp = panelRoot.getLayoutParams();
        state.hiddenRightWrapper = match.wrapperToHide;
        state.hiddenRightWrapperOrigVis = match.wrapperToHide != null
                ? match.wrapperToHide.getVisibility()
                : View.VISIBLE;

        // Reparent live Comments panel into our sibling dock container.
        origParent.removeView(panelRoot);
        panelRoot.setVisibility(View.VISIBLE);
        panelRoot.setAlpha(1f);
        panelRoot.setTranslationX(0f);
        panelRoot.setTranslationY(0f);
        dock.getCommentsSlot().removeAllViews();
        dock.getCommentsSlot().addView(panelRoot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // Make the right-side overlay wrapper invisible so Up Next remains interactive behind it.
        if (match.wrapperToHide != null && match.wrapperToHide != panelRoot) {
            match.wrapperToHide.setVisibility(View.INVISIBLE);
        }

        attachPanelHierarchyObserver(state, origParent);
        applyCommentsPolish(state, panelRoot);
        updateDockGeometryAndControls(activity, state, leftWatchRv);
        logDebugOnce("docked_" + getResourceEntryNameSafe(panelRoot),
                "Docked comments panel=" + panelRoot.getClass().getSimpleName()
                        + "(" + getResourceEntryNameSafe(panelRoot) + ") into parent="
                        + (state.dockParentRef.get() != null
                        ? state.dockParentRef.get().getClass().getSimpleName() : "null"));
    }

    private static void dockRepliesPanel(ActivityWatchState state, RightPanelMatch match) {
        YouTubeTabletWatchViews.CommentsDockContainer dock = state.dockContainer;
        if (dock == null) {
            return;
        }
        View repliesRoot = match.panelRoot;
        if (repliesRoot == state.dockedCommentsRoot) {
            return;
        }
        ViewParent parent = repliesRoot.getParent();
        if (!(parent instanceof ViewGroup)) {
            return;
        }
        ViewGroup origParent = (ViewGroup) parent;
        final int origIndex = origParent.indexOfChild(repliesRoot);
        if (origIndex < 0) {
            return;
        }

        state.dockedRepliesRoot = repliesRoot;
        state.dockedRepliesOrigParent = origParent;
        state.dockedRepliesOrigIndex = origIndex;
        state.dockedRepliesOrigLp = repliesRoot.getLayoutParams();

        origParent.removeView(repliesRoot);
        repliesRoot.setVisibility(View.VISIBLE);
        repliesRoot.setAlpha(1f);
        repliesRoot.setTranslationX(0f);
        repliesRoot.setTranslationY(0f);
        dock.getRepliesSlot().removeAllViews();
        dock.getRepliesSlot().addView(repliesRoot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        dock.getRepliesSlot().setVisibility(View.VISIBLE);
    }

    private static void undockRepliesPanel(ActivityWatchState state) {
        View repliesRoot = state.dockedRepliesRoot;
        ViewGroup origParent = state.dockedRepliesOrigParent;
        final int origIndex = state.dockedRepliesOrigIndex;
        ViewGroup.LayoutParams origLp = state.dockedRepliesOrigLp;

        state.dockedRepliesRoot = null;
        state.dockedRepliesOrigParent = null;
        state.dockedRepliesOrigIndex = -1;
        state.dockedRepliesOrigLp = null;

        YouTubeTabletWatchViews.CommentsDockContainer dock = state.dockContainer;
        if (dock != null) {
            dock.getRepliesSlot().removeAllViews();
            dock.getRepliesSlot().setVisibility(View.GONE);
        }

        if (repliesRoot != null && origParent != null && origParent.isAttachedToWindow()) {
            ViewParent curParent = repliesRoot.getParent();
            if (curParent instanceof ViewGroup) {
                ((ViewGroup) curParent).removeView(repliesRoot);
            }
            final int safeIndex = Math.max(0, Math.min(origIndex, origParent.getChildCount()));
            if (origLp != null) {
                origParent.addView(repliesRoot, safeIndex, origLp);
            } else {
                origParent.addView(repliesRoot, safeIndex);
            }
        }
    }

    private static void undockEverything(ActivityWatchState state) {
        detachPanelHierarchyObserver(state);
        undockRepliesPanel(state);
        restorePolishViews(state);

        View panelRoot = state.dockedCommentsRoot;
        ViewGroup origParent = state.dockedCommentsOrigParent;
        final int origIndex = state.dockedCommentsOrigIndex;
        ViewGroup.LayoutParams origLp = state.dockedCommentsOrigLp;
        View hiddenWrapper = state.hiddenRightWrapper;
        final int origWrapperVis = state.hiddenRightWrapperOrigVis;

        state.dockedCommentsRoot = null;
        state.dockedCommentsOrigParent = null;
        state.dockedCommentsOrigIndex = -1;
        state.dockedCommentsOrigLp = null;
        state.hiddenRightWrapper = null;
        state.hiddenRightWrapperOrigVis = View.VISIBLE;

        YouTubeTabletWatchViews.CommentsDockContainer dock = state.dockContainer;
        if (dock != null) {
            dock.getCommentsSlot().removeAllViews();
            dock.configureUnifiedScroll(null, null, false, null);
            dock.configureActionPill(false, "", null);
            dock.setVisibility(View.GONE);
        }

        if (panelRoot != null) {
            ViewParent curParent = panelRoot.getParent();
            if (curParent instanceof ViewGroup) {
                ((ViewGroup) curParent).removeView(panelRoot);
            }
            if (origParent != null && origParent.isAttachedToWindow()) {
                final int safeIndex = Math.max(0, Math.min(origIndex, origParent.getChildCount()));
                if (origLp != null) {
                    origParent.addView(panelRoot, safeIndex, origLp);
                } else {
                    origParent.addView(panelRoot, safeIndex);
                }
            }
        }

        if (hiddenWrapper != null) {
            hiddenWrapper.setVisibility(origWrapperVis);
        }
    }

    private static void attachPanelHierarchyObserver(ActivityWatchState state, ViewGroup container) {
        detachPanelHierarchyObserver(state);
        ViewGroup.OnHierarchyChangeListener listener = new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, View child) {
                if (child == null || child == state.dockedCommentsRoot || child == state.dockedRepliesRoot) {
                    return;
                }
                // Inspect immediately on the next UI frame so Description/Ask/Chapters never gets trapped.
                MAIN_HANDLER.post(() -> {
                    Activity activity = state.activityRef.get();
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    if (!child.isAttachedToWindow()) {
                        return;
                    }
                    PanelClassification cls = classifyPanelView(child);
                    if (cls == PanelClassification.REPLIES) {
                        dockRepliesPanel(state, new RightPanelMatch(child, state.hiddenRightWrapper, false, true));
                    } else if (cls != PanelClassification.COMMENTS) {
                        // A non-Comments panel opened (Description, Chapters, Ask, etc.) -> restore native right panel.
                        undockEverything(state);
                    }
                });
            }

            @Override
            public void onChildViewRemoved(View parent, View child) {
                scheduleSync(state, 80);
            }
        };
        container.setOnHierarchyChangeListener(listener);
        state.observedPanelContainer = container;
        state.panelHierarchyListener = listener;
    }

    private static void detachPanelHierarchyObserver(ActivityWatchState state) {
        if (state.observedPanelContainer != null) {
            state.observedPanelContainer.setOnHierarchyChangeListener(null);
        }
        state.observedPanelContainer = null;
        state.panelHierarchyListener = null;
    }

    // -------------------------------------------------------------------------
    // Sibling dock container creation & geometry
    // -------------------------------------------------------------------------

    @Nullable
    private static YouTubeTabletWatchViews.CommentsDockContainer ensureDockContainer(
            Activity activity,
            ActivityWatchState state,
            ViewGroup leftWatchRv
    ) {
        ViewGroup targetParent = findSiblingOverlayParent(leftWatchRv);
        if (targetParent == null) {
            return null;
        }

        YouTubeTabletWatchViews.CommentsDockContainer existing = state.dockContainer;
        ViewGroup prevParent = state.dockParentRef.get();
        if (existing != null && prevParent == targetParent && existing.getParent() == targetParent) {
            return existing;
        }

        removeDockContainer(state);

        YouTubeTabletWatchViews.CommentsDockContainer dock =
                new YouTubeTabletWatchViews.CommentsDockContainer(activity);
        dock.setTag(DOCK_TAG);
        dock.setVisibility(View.GONE);

        // Insert right after the ancestor containing leftWatchRv so bottom sheets / menus remain above.
        int insertIndex = targetParent.getChildCount();
        for (int i = 0; i < targetParent.getChildCount(); i++) {
            View child = targetParent.getChildAt(i);
            if (child == leftWatchRv || isDescendantOf(leftWatchRv, child)) {
                insertIndex = i + 1;
                break;
            }
        }
        ViewGroup.LayoutParams lp = createOverlayLayoutParams(targetParent);
        targetParent.addView(dock, insertIndex, lp);

        state.dockContainer = dock;
        state.dockParentRef = new WeakReference<>(targetParent);
        return dock;
    }

    @Nullable
    private static ViewGroup findSiblingOverlayParent(ViewGroup leftWatchRv) {
        ViewParent cur = leftWatchRv.getParent();
        int hops = 0;
        while (cur instanceof ViewGroup && hops < 6) {
            ViewGroup vg = (ViewGroup) cur;
            // Never climb up to android.R.id.content or DecorView (that would sit above bottom sheets).
            if (vg.getId() == android.R.id.content) {
                return null;
            }
            if (!(vg instanceof LinearLayout)
                    && !(vg instanceof HorizontalScrollView)
                    && !isRecyclerView(vg)) {
                return vg;
            }
            cur = vg.getParent();
            hops++;
        }
        return null;
    }

    private static ViewGroup.LayoutParams createOverlayLayoutParams(ViewGroup parent) {
        if (parent instanceof FrameLayout) {
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(0, 0);
            flp.gravity = android.view.Gravity.TOP | android.view.Gravity.START;
            return flp;
        }
        return new ViewGroup.MarginLayoutParams(0, 0);
    }

    private static void updateDockGeometryAndControls(
            Activity activity,
            ActivityWatchState state,
            ViewGroup leftWatchRv
    ) {
        YouTubeTabletWatchViews.CommentsDockContainer dock = state.dockContainer;
        ViewGroup dockParent = state.dockParentRef.get();
        if (dock == null || dockParent == null || !dock.isAttachedToWindow()) {
            return;
        }

        Rect rvInParent = getBoundsInAncestor(leftWatchRv, dockParent);
        if (rvInParent == null || rvInParent.width() <= 0 || rvInParent.height() <= 0) {
            dock.setVisibility(View.GONE);
            return;
        }

        final int metadataBottom = computeMetadataBottomInRv(leftWatchRv);
        final int minDockH = dpToPx(activity.getResources(), MIN_DOCK_HEIGHT_DP);
        final int clampedOffset = Math.max(0, Math.min(metadataBottom, Math.max(0, rvInParent.height() - minDockH)));

        final int dockLeft = rvInParent.left;
        final int dockTop = rvInParent.top + clampedOffset;
        final int dockWidth = rvInParent.width();
        final int dockHeight = Math.max(0, rvInParent.bottom - dockTop);
        if (dockHeight < minDockH / 2) {
            dock.setVisibility(View.GONE);
            return;
        }

        ViewGroup.LayoutParams lp = dock.getLayoutParams();
        boolean changed = lp.width != dockWidth || lp.height != dockHeight;
        lp.width = dockWidth;
        lp.height = dockHeight;
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            if (mlp.leftMargin != dockLeft || mlp.topMargin != dockTop) {
                mlp.leftMargin = dockLeft;
                mlp.topMargin = dockTop;
                changed = true;
            }
        }
        if (changed) {
            dock.setLayoutParams(lp);
        }
        if (dock.getWidth() > 0 && (dock.getLeft() != dockLeft || dock.getTop() != dockTop)) {
            dock.setTranslationX(dockLeft - dock.getLeft());
            dock.setTranslationY(dockTop - dock.getTop());
        } else {
            if (dock.getTranslationX() != 0f) dock.setTranslationX(0f);
            if (dock.getTranslationY() != 0f) dock.setTranslationY(0f);
        }
        if (changed && !(dockParent instanceof FrameLayout)) {
            dock.post(() -> {
                if (dock.isAttachedToWindow()) {
                    dock.setTranslationX(dockLeft - dock.getLeft());
                    dock.setTranslationY(dockTop - dock.getTop());
                }
            });
        }

        final boolean dark = isDarkTheme(activity);
        final int surfaceColor = resolveSurfaceColor(leftWatchRv, dark);
        dock.applyTheme(dark, surfaceColor);

        View commentsRv = state.dockedCommentsRoot != null
                ? findFirstRecyclerView(state.dockedCommentsRoot, 0)
                : null;
        final boolean unifiedScroll = YouTubeAddonSettings.TABLET_WATCH_UNIFIED_SCROLL.get();
        dock.configureUnifiedScroll(
                leftWatchRv,
                commentsRv,
                unifiedScroll,
                () -> updateDockGeometryAndControls(activity, state, leftWatchRv)
        );

        final boolean showPill = YouTubeAddonSettings.TABLET_WATCH_SHOW_COMMENT_PILL.get();
        if (showPill && !state.hiddenComposerViews.isEmpty() && !state.composerExpandedByUser) {
            dock.configureActionPill(true, "Comment", () -> {
                state.composerExpandedByUser = true;
                restoreComposerViews(state);
                dock.configureActionPill(false, "", null);
            });
        } else {
            dock.configureActionPill(false, "", null);
        }

        if (dock.getVisibility() != View.VISIBLE) {
            dock.setVisibility(View.VISIBLE);
        }
    }

    private static void hideDockContainer(ActivityWatchState state) {
        if (state.dockContainer != null && state.dockContainer.getVisibility() != View.GONE) {
            state.dockContainer.setVisibility(View.GONE);
        }
    }

    private static void removeDockContainer(ActivityWatchState state) {
        YouTubeTabletWatchViews.CommentsDockContainer dock = state.dockContainer;
        if (dock != null) {
            ViewParent p = dock.getParent();
            if (p instanceof ViewGroup) {
                ((ViewGroup) p).removeView(dock);
            }
        }
        state.dockContainer = null;
        state.dockParentRef = new WeakReference<>(null);
    }

    private static void attachLeftRvScrollListener(ActivityWatchState state, ViewGroup leftWatchRv) {
        ViewGroup prev = state.leftWatchRvRef.get();
        if (prev == leftWatchRv && state.leftRvScrollListener != null) {
            return;
        }
        detachLeftRvScrollListener(state);
        View.OnScrollChangeListener listener = (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (state.dockedCommentsRoot == null) {
                return;
            }
            Activity act = state.activityRef.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                updateDockGeometryAndControls(act, state, leftWatchRv);
            }
        };
        leftWatchRv.setOnScrollChangeListener(listener);
        state.leftWatchRvRef = new WeakReference<>(leftWatchRv);
        state.leftRvScrollListener = listener;
    }

    private static void detachLeftRvScrollListener(ActivityWatchState state) {
        ViewGroup prev = state.leftWatchRvRef.get();
        if (prev != null && state.leftRvScrollListener != null) {
            prev.setOnScrollChangeListener(null);
        }
        state.leftWatchRvRef = new WeakReference<>(null);
        state.leftRvScrollListener = null;
    }

    // -------------------------------------------------------------------------
    // Reversible Comments header & inline composer polish
    // -------------------------------------------------------------------------

    private static void applyCommentsPolish(ActivityWatchState state, View commentsRoot) {
        if (YouTubeAddonSettings.TABLET_WATCH_HIDE_COMMENTS_HEADER.get()) {
            View headerBar = findCommentsTitleHeader(commentsRoot);
            if (headerBar != null && headerBar.getVisibility() == View.VISIBLE) {
                headerBar.setVisibility(View.GONE);
                state.hiddenHeaderViews.add(headerBar);
            }
        }
        if (YouTubeAddonSettings.TABLET_WATCH_COLLAPSE_COMPOSER.get() && !state.composerExpandedByUser) {
            View composer = findCommentsComposerBar(commentsRoot);
            if (composer != null && composer.getVisibility() == View.VISIBLE) {
                composer.setVisibility(View.GONE);
                state.hiddenComposerViews.add(composer);
            }
        }
    }

    private static void restorePolishViews(ActivityWatchState state) {
        for (int i = 0; i < state.hiddenHeaderViews.size(); i++) {
            state.hiddenHeaderViews.get(i).setVisibility(View.VISIBLE);
        }
        state.hiddenHeaderViews.clear();
        restoreComposerViews(state);
    }

    private static void restoreComposerViews(ActivityWatchState state) {
        for (int i = 0; i < state.hiddenComposerViews.size(); i++) {
            state.hiddenComposerViews.get(i).setVisibility(View.VISIBLE);
        }
        state.hiddenComposerViews.clear();
    }

    @Nullable
    private static View findCommentsTitleHeader(View root) {
        // Look only at direct children / shallow header containers near the top of the panel.
        if (!(root instanceof ViewGroup)) {
            return null;
        }
        ViewGroup vg = (ViewGroup) root;
        for (int i = 0; i < vg.getChildCount() && i < 5; i++) {
            View child = vg.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) {
                continue;
            }
            if (isRecyclerView(child)) {
                continue;
            }
            String resName = getResourceEntryNameSafe(child);
            if (resName.contains("engagement_panel_header") || resName.contains("header_container")) {
                // Only hide if it does NOT contain the comments RecyclerView itself.
                if (findFirstRecyclerView(child, 0) == null) {
                    return child;
                }
            }
            if (child.getTop() <= dpToPx(root.getResources(), 24)
                    && child.getHeight() > 0
                    && child.getHeight() <= dpToPx(root.getResources(), 72)
                    && findFirstRecyclerView(child, 0) == null) {
                String text = collectVisibleText(child, 4).toLowerCase(Locale.US);
                if (text.contains("comments") && !text.contains("top") && !text.contains("newest")) {
                    return child;
                }
            }
        }
        return null;
    }

    @Nullable
    private static View findCommentsComposerBar(View root) {
        if (!(root instanceof ViewGroup)) {
            return null;
        }
        List<View> candidates = new ArrayList<>();
        collectComposerCandidates(root, 0, candidates);
        for (int i = 0; i < candidates.size(); i++) {
            View c = candidates.get(i);
            if (c.getVisibility() == View.VISIBLE && findFirstRecyclerView(c, 0) == null) {
                return c;
            }
        }
        return null;
    }

    private static void collectComposerCandidates(View view, int depth, List<View> out) {
        if (view == null || depth > 7 || !out.isEmpty()) {
            return;
        }
        String resName = getResourceEntryNameSafe(view);
        if (resName.contains("comment_composer") || resName.contains("composer_box")) {
            out.add(view);
            return;
        }
        if (view instanceof TextView) {
            CharSequence txt = ((TextView) view).getText();
            if (txt != null && txt.toString().toLowerCase(Locale.US).contains("add a comment")) {
                ViewParent p = view.getParent();
                out.add(p instanceof View ? (View) p : view);
                return;
            }
        }
        if (view instanceof ViewGroup && !isRecyclerView(view)) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectComposerCandidates(vg.getChildAt(i), depth + 1, out);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Watch column & engagement panel discovery (bounded, fast, zero polling)
    // -------------------------------------------------------------------------

    private static final class WatchColumns {
        final ViewGroup leftWatchRv;
        final ViewGroup rightWatchRv;
        final Rect leftScreenBounds;
        final Rect rightScreenBounds;

        WatchColumns(
                ViewGroup leftWatchRv,
                ViewGroup rightWatchRv,
                Rect leftScreenBounds,
                Rect rightScreenBounds
        ) {
            this.leftWatchRv = leftWatchRv;
            this.rightWatchRv = rightWatchRv;
            this.leftScreenBounds = leftScreenBounds;
            this.rightScreenBounds = rightScreenBounds;
        }
    }

    private enum PanelClassification {
        COMMENTS,
        REPLIES,
        OTHER
    }

    private static final class RightPanelMatch {
        final View panelRoot;
        @Nullable
        final View wrapperToHide;
        final boolean isComments;
        final boolean isReplies;

        RightPanelMatch(View panelRoot, @Nullable View wrapperToHide, boolean isComments, boolean isReplies) {
            this.panelRoot = panelRoot;
            this.wrapperToHide = wrapperToHide;
            this.isComments = isComments;
            this.isReplies = isReplies;
        }
    }

    @Nullable
    private static WatchColumns findTabletWatchColumns(View decor) {
        final int screenW = decor.getWidth();
        final int screenH = decor.getHeight();
        if (screenW <= 0 || screenH <= 0) {
            return null;
        }

        List<ViewGroup> rvs = new ArrayList<>();
        collectVisibleRecyclerViews(decor, 0, rvs);
        if (rvs.size() < 2) {
            return null;
        }

        ViewGroup bestLeft = null;
        Rect bestLeftBounds = null;
        ViewGroup bestRight = null;
        Rect bestRightBounds = null;
        final int minLeftHeight = dpToPx(decor.getResources(), 100);
        final int minRightHeight = (int) (screenH * 0.35f);

        for (int i = 0; i < rvs.size(); i++) {
            ViewGroup rv = rvs.get(i);
            if (isInsideOurDock(rv) || rv.getChildCount() == 0) {
                continue;
            }
            Rect b = getScreenBounds(rv);
            if (b.width() <= 0 || b.height() <= 0) {
                continue;
            }
            // Left metadata RecyclerView sits below the top-left 16:9 video player.
            if (b.left < screenW * 0.18f
                    && b.width() >= screenW * 0.35f
                    && b.width() <= screenW * 0.78f
                    && b.top >= screenH * 0.18f
                    && b.height() >= minLeftHeight) {
                if (bestLeft == null || b.width() * b.height() > bestLeftBounds.width() * bestLeftBounds.height()) {
                    bestLeft = rv;
                    bestLeftBounds = b;
                }
            }
        }

        if (bestLeft == null || bestLeftBounds == null) {
            logDebugOnce("no_left_col_" + rvs.size() + "_" + screenW + "x" + screenH,
                    "No left watch column in decor=" + screenW + "x" + screenH
                            + " rvs=" + describeRecyclerViews(rvs));
            return null;
        }

        final int gapTolerance = dpToPx(decor.getResources(), 32);
        for (int i = 0; i < rvs.size(); i++) {
            ViewGroup rv = rvs.get(i);
            if (rv == bestLeft || isInsideOurDock(rv)) {
                continue;
            }
            Rect b = getScreenBounds(rv);
            if (b.left >= bestLeftBounds.right - gapTolerance
                    && b.width() >= screenW * 0.20f
                    && b.height() >= minRightHeight) {
                if (bestRight == null || b.height() > bestRightBounds.height()) {
                    bestRight = rv;
                    bestRightBounds = b;
                }
            }
        }

        if (bestRight == null || bestRightBounds == null) {
            logDebugOnce("no_right_col_" + rvs.size() + "_" + bestLeftBounds.toShortString(),
                    "Found left=" + bestLeftBounds.toShortString()
                            + " but no right watch column; rvs=" + describeRecyclerViews(rvs));
            return null;
        }
        return new WatchColumns(bestLeft, bestRight, bestLeftBounds, bestRightBounds);
    }

    @Nullable
    private static RightPanelMatch findRightEngagementPanel(View decor, WatchColumns columns) {
        final int screenW = decor.getWidth();
        final int minPanelW = (int) (screenW * 0.22f);
        final int minPanelH = (int) (decor.getHeight() * 0.35f);
        final int minLeft = columns.rightScreenBounds.left - dpToPx(decor.getResources(), 40);

        List<RightPanelMatch> candidates = new ArrayList<>();
        collectEngagementPanelCandidates(decor, 0, minLeft, minPanelW, minPanelH, columns.rightWatchRv, candidates);
        if (!candidates.isEmpty()) {
            return candidates.get(candidates.size() - 1);
        }

        // Fallback: detect any visible RecyclerView layered directly over rightWatchRv.
        List<ViewGroup> rvs = new ArrayList<>();
        collectVisibleRecyclerViews(decor, 0, rvs);
        for (int i = rvs.size() - 1; i >= 0; i--) {
            ViewGroup rv = rvs.get(i);
            if (rv == columns.leftWatchRv || rv == columns.rightWatchRv || isInsideOurDock(rv)) {
                continue;
            }
            Rect b = getScreenBounds(rv);
            if (b.left >= minLeft && b.width() >= minPanelW && b.height() >= minPanelH / 2) {
                View panelRoot = ascendToRightPanelRoot(rv, minLeft, minPanelH);
                if (panelRoot != null && panelRoot != columns.rightWatchRv) {
                    PanelClassification cls = classifyPanelView(panelRoot);
                    View wrapper = findRightPanelWrapper(panelRoot, columns.rightScreenBounds.left);
                    return new RightPanelMatch(
                            panelRoot,
                            wrapper,
                            cls == PanelClassification.COMMENTS,
                            cls == PanelClassification.REPLIES
                    );
                }
            }
        }
        return null;
    }

    private static void collectEngagementPanelCandidates(
            View view,
            int depth,
            int minLeft,
            int minW,
            int minH,
            ViewGroup rightWatchRv,
            List<RightPanelMatch> out
    ) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() != View.VISIBLE || view.getAlpha() < 0.5f) {
            return;
        }
        if (DOCK_TAG.equals(view.getTag()) || view == rightWatchRv) {
            return;
        }
        String resName = getResourceEntryNameSafe(view);
        if (resName.contains("engagement_panel")) {
            Rect b = getScreenBounds(view);
            if (b.left >= minLeft && b.width() >= minW && b.height() >= minH) {
                if ((resName.contains("wrapper") || resName.contains("container")) && view instanceof ViewGroup) {
                    ViewGroup wrapper = (ViewGroup) view;
                    for (int i = wrapper.getChildCount() - 1; i >= 0; i--) {
                        View child = wrapper.getChildAt(i);
                        if (child == null || child.getVisibility() != View.VISIBLE || child.getAlpha() < 0.5f) {
                            continue;
                        }
                        if (child == rightWatchRv || isDescendantOf(rightWatchRv, child)) {
                            continue;
                        }
                        Rect cb = getScreenBounds(child);
                        if (cb.width() >= minW && cb.height() >= minH) {
                            PanelClassification cls = classifyPanelView(child);
                            out.add(new RightPanelMatch(
                                    child,
                                    wrapper,
                                    cls == PanelClassification.COMMENTS,
                                    cls == PanelClassification.REPLIES
                            ));
                            return;
                        }
                    }
                } else if (!isDescendantOf(rightWatchRv, view)) {
                    PanelClassification cls = classifyPanelView(view);
                    View wrapper = findRightPanelWrapper(view, minLeft);
                    out.add(new RightPanelMatch(
                            view,
                            wrapper,
                            cls == PanelClassification.COMMENTS,
                            cls == PanelClassification.REPLIES
                    ));
                    return;
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectEngagementPanelCandidates(vg.getChildAt(i), depth + 1, minLeft, minW, minH, rightWatchRv, out);
            }
        }
    }

    @Nullable
    private static View ascendToRightPanelRoot(View start, int minLeft, int minPanelH) {
        View cur = start;
        View best = start;
        for (int hops = 0; hops < 6; hops++) {
            ViewParent p = cur.getParent();
            if (!(p instanceof ViewGroup)) {
                break;
            }
            ViewGroup pv = (ViewGroup) p;
            if (pv.getId() == android.R.id.content) {
                break;
            }
            Rect b = getScreenBounds(pv);
            if (b.left >= minLeft && b.height() >= minPanelH) {
                String resName = getResourceEntryNameSafe(pv);
                if (resName.contains("wrapper") || resName.contains("container")) {
                    return best;
                }
                best = pv;
                cur = pv;
            } else {
                break;
            }
        }
        return best;
    }

    @Nullable
    private static View findRightPanelWrapper(View panelRoot, int rightColumnLeft) {
        View cur = panelRoot;
        View best = panelRoot;
        for (int hops = 0; hops < 4; hops++) {
            ViewParent p = cur.getParent();
            if (!(p instanceof View)) {
                break;
            }
            View pv = (View) p;
            if (pv.getId() == android.R.id.content) {
                break;
            }
            Rect b = getScreenBounds(pv);
            if (b.left >= rightColumnLeft - dpToPx(panelRoot.getResources(), 48)) {
                String resName = getResourceEntryNameSafe(pv);
                if (resName.contains("engagement_panel") || resName.contains("panel_wrapper")) {
                    best = pv;
                }
                cur = pv;
            } else {
                break;
            }
        }
        return best;
    }

    private static PanelClassification classifyPanelView(View panel) {
        View header = findCommentsTitleHeader(panel);
        String headerText = header != null ? collectVisibleText(header, 4).toLowerCase(Locale.US) : "";
        String text = collectVisibleText(panel, 6).toLowerCase(Locale.US);
        if (headerText.contains("replies") || headerText.contains("replying to")) {
            return PanelClassification.REPLIES;
        }
        if (text.contains("replying to")
                || (text.contains("back to comments") && !headerText.contains("comments"))) {
            return PanelClassification.REPLIES;
        }
        if (text.contains("description") || text.contains("chapters") || text.contains("transcript")
                || text.contains("live chat") || text.contains("ask about this video")
                || text.contains("products in this video")) {
            return PanelClassification.OTHER;
        }
        if (text.contains("comments") || text.contains("add a comment")
                || (text.contains("top") && text.contains("newest"))) {
            return PanelClassification.COMMENTS;
        }
        if (text.contains("replies")) {
            return PanelClassification.REPLIES;
        }
        return PanelClassification.OTHER;
    }

    private static int computeMetadataBottomInRv(ViewGroup leftWatchRv) {
        View teaser = findCommentsTeaserChild(leftWatchRv);
        if (teaser != null) {
            return Math.max(0, teaser.getTop());
        }
        // Fallback: sum visible metadata rows (title + channel/action bar = at most first 3 items).
        int bottom = 0;
        final int limit = Math.min(leftWatchRv.getChildCount(), 3);
        for (int i = 0; i < limit; i++) {
            View child = leftWatchRv.getChildAt(i);
            if (child != null && child.getVisibility() == View.VISIBLE) {
                bottom = Math.max(bottom, child.getBottom());
            }
        }
        return Math.max(0, bottom);
    }

    @Nullable
    private static View findCommentsTeaserChild(ViewGroup leftWatchRv) {
        final int limit = Math.min(leftWatchRv.getChildCount(), 10);
        for (int i = 1; i < limit; i++) {
            View child = leftWatchRv.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) {
                continue;
            }
            String text = collectVisibleText(child, 5).toLowerCase(Locale.US);
            if (text.contains("comments are turned off") || text.contains("comments disabled")) {
                return null;
            }
            if (text.contains("comments") || text.contains("add a comment")) {
                return child;
            }
            CharSequence cd = child.getContentDescription();
            if (cd != null && cd.toString().toLowerCase(Locale.US).contains("comments")) {
                return child;
            }
        }
        return null;
    }

    private static String readVideoSignature(ViewGroup leftWatchRv) {
        if (leftWatchRv.getChildCount() == 0) {
            return "";
        }
        View first = leftWatchRv.getChildAt(0);
        if (first == null) {
            return "";
        }
        String text = collectVisibleText(first, 4).trim();
        return text.length() > 96 ? text.substring(0, 96) : text;
    }

    private static void clickViewCleanly(View target) {
        if (target.isClickable() && target.performClick()) {
            return;
        }
        if (target instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) target;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c != null && c.getVisibility() == View.VISIBLE && c.isClickable() && c.performClick()) {
                    return;
                }
            }
        }
        target.callOnClick();
    }

    // -------------------------------------------------------------------------
    // Utility helpers
    // -------------------------------------------------------------------------

    private static void collectVisibleRecyclerViews(View view, int depth, List<ViewGroup> out) {
        if (view == null || depth > MAX_TREE_DEPTH || view.getVisibility() != View.VISIBLE || view.getAlpha() < 0.85f) {
            return;
        }
        if (DOCK_TAG.equals(view.getTag())) {
            return;
        }
        if (view instanceof ViewGroup) {
            if (isRecyclerView(view)) {
                out.add((ViewGroup) view);
                return;
            }
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectVisibleRecyclerViews(vg.getChildAt(i), depth + 1, out);
            }
        }
    }

    @Nullable
    private static View findFirstRecyclerView(View view, int depth) {
        if (view == null || depth > 8) {
            return null;
        }
        if (isRecyclerView(view)) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findFirstRecyclerView(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static String collectVisibleText(View view, int maxDepth) {
        StringBuilder sb = new StringBuilder();
        collectVisibleTextInto(view, 0, maxDepth, sb);
        return sb.toString();
    }

    private static void collectVisibleTextInto(View view, int depth, int maxDepth, StringBuilder out) {
        if (view == null || depth > maxDepth || view.getVisibility() != View.VISIBLE || out.length() > 240) {
            return;
        }
        boolean gotText = false;
        if (view instanceof TextView) {
            CharSequence txt = ((TextView) view).getText();
            if (txt != null && txt.length() > 0) {
                out.append(txt).append(' ');
                gotText = true;
            }
        }
        CharSequence cd = view.getContentDescription();
        if (cd != null && cd.length() > 0) {
            out.append(cd).append(' ');
            gotText = true;
        }
        if (!gotText && !(view instanceof TextView) && view.getClass().getName().contains("ComponentHost")) {
            AccessibilityNodeInfo node = null;
            try {
                node = view.createAccessibilityNodeInfo();
                if (node != null) {
                    CharSequence nodeText = node.getText();
                    if (nodeText != null && nodeText.length() > 0) {
                        out.append(nodeText).append(' ');
                    }
                    CharSequence nodeDesc = node.getContentDescription();
                    if (nodeDesc != null && nodeDesc.length() > 0) {
                        out.append(nodeDesc).append(' ');
                    }
                }
            } catch (Exception ex) {
                // Ignore transient accessibility errors during view recycling.
            } finally {
                if (node != null) {
                    node.recycle();
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount() && out.length() <= 240; i++) {
                collectVisibleTextInto(vg.getChildAt(i), depth + 1, maxDepth, out);
            }
        }
    }

    private static boolean isTabletLandscape(Activity activity) {
        Resources res = activity.getResources();
        if (res == null) {
            return false;
        }
        Configuration cfg = res.getConfiguration();
        DisplayMetrics dm = res.getDisplayMetrics();
        if (cfg == null || dm == null || dm.density <= 0f) {
            return false;
        }
        final int widthDp = Math.round(dm.widthPixels / dm.density);
        final int heightDp = Math.round(dm.heightPixels / dm.density);
        return dm.widthPixels > dm.heightPixels
                && (cfg.smallestScreenWidthDp >= TABLET_MIN_WIDTH_DP || widthDp >= TABLET_MIN_WIDTH_DP)
                && heightDp >= 400;
    }

    static boolean isDarkTheme(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        int uiMode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int resolveSurfaceColor(View view, boolean dark) {
        View cur = view;
        for (int hops = 0; hops < 6 && cur != null; hops++) {
            Drawable bg = cur.getBackground();
            if (bg instanceof ColorDrawable) {
                int color = ((ColorDrawable) bg).getColor();
                if (Color.alpha(color) >= 0xF0) {
                    return color;
                }
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return dark ? DEFAULT_DARK_SURFACE : DEFAULT_LIGHT_SURFACE;
    }

    private static Rect getScreenBounds(View view) {
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        return new Rect(loc[0], loc[1], loc[0] + view.getWidth(), loc[1] + view.getHeight());
    }

    @Nullable
    private static Rect getBoundsInAncestor(View view, View ancestor) {
        int[] vLoc = new int[2];
        int[] aLoc = new int[2];
        view.getLocationOnScreen(vLoc);
        ancestor.getLocationOnScreen(aLoc);
        int left = vLoc[0] - aLoc[0];
        int top = vLoc[1] - aLoc[1];
        return new Rect(left, top, left + view.getWidth(), top + view.getHeight());
    }

    private static boolean isRecyclerView(View v) {
        Class<?> cls = v.getClass();
        for (int depth = 0; depth < 6 && cls != null && cls != ViewGroup.class && cls != Object.class; depth++) {
            if (cls.getName().contains("RecyclerView")) {
                return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    private static boolean isInsideOurDock(View v) {
        View cur = v;
        while (cur != null) {
            if (DOCK_TAG.equals(cur.getTag())) {
                return true;
            }
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return false;
    }

    private static boolean isDescendantOf(View child, View potentialAncestor) {
        ViewParent p = child.getParent();
        while (p instanceof View) {
            if (p == potentialAncestor) {
                return true;
            }
            p = p.getParent();
        }
        return false;
    }

    private static String getResourceEntryNameSafe(View v) {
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
        } catch (Exception ex) {
            return "";
        }
        return "";
    }

    static int dpToPx(@Nullable Resources res, int dp) {
        if (res == null) {
            return dp * 2;
        }
        return Math.round(dp * res.getDisplayMetrics().density);
    }

    private static String describeRecyclerViews(List<ViewGroup> rvs) {
        StringBuilder sb = new StringBuilder("[");
        int limit = Math.min(rvs.size(), 8);
        for (int i = 0; i < limit; i++) {
            if (i > 0) sb.append(", ");
            ViewGroup rv = rvs.get(i);
            Rect b = getScreenBounds(rv);
            sb.append(getResourceEntryNameSafe(rv))
                    .append('(').append(b.left).append(',').append(b.top)
                    .append('-').append(b.right).append(',').append(b.bottom)
                    .append(" ch=").append(rv.getChildCount()).append(')');
        }
        sb.append(']');
        return sb.toString();
    }
}
