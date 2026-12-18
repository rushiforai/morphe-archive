package app.morphe.extension.youtube.patches.fullscreen;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutModel.ElementId;
import app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutModel.Zone;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Runtime layout engine for "Fullscreen player layout".
 * Moves and scales fullscreen player controls (Title, Channel name, Play/Pause, Prev/Next,
 * Action Bar, More Videos, Timestamp, Chapter, Cast, Autoplay, CC, Settings, Fullscreen, and
 * Morphe overlay buttons) cleanly across 7 fullscreen zones with touch-forwarding proxies and
 * zero ViewGroup reparenting crashes.
 *
 * When disabled in settings, attaches zero observers and performs no background work.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class YouTubeFullscreenLayoutHelper {

    private static final float FULLSCREEN_WIDTH_THRESHOLD = 0.72f;
    private static final float FULLSCREEN_HEIGHT_THRESHOLD = 0.70f;
    private static final float HIDDEN_Y_OFFSET = -12000f;
    private static final int MIN_BAR_TARGET_DP = 40;
    private static final int MIN_TOUCH_PROXY_DP = 42;
    private static final int ACTION_CLUSTER_GAP_DP = 36;
    private static final int ROW_SIDE_PADDING_DP = 14;
    private static final int ZONE_SAFE_GAP_DP = 10;
    private static final int TOP_ROW_OFFSET_DP = 28;
    private static final int SEEKBAR_ABOVE_OFFSET_DP = 22;
    private static final int BOTTOM_ROW_OFFSET_DP = 28;
    private static final float MIN_COMPACT_SCALE = 0.52f;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<Activity, ActivityLayoutState> STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile boolean patchIncluded;
    private static volatile boolean lifecycleRegistered;
    private static volatile WeakReference<Activity> activeActivityRef = new WeakReference<>(null);
    private static volatile YouTubeFullscreenLayoutModel activeModel = YouTubeFullscreenLayoutModel.load();
    private static volatile String lastDebugSignature = "";

    private static volatile boolean idsResolved;
    private static int idControlsLayout;
    private static int idControlsOverlayAlt;
    private static int idOverlayWrapper;
    private static int idPlayerOverlays;
    private static int idControlsOverlayAlt2;
    private static int idButtonGroupLayout;
    private static int idCollapseButton;
    private static int idVideoHeading;
    private static int idTitleAnchor;
    private static int idTitleView;
    private static int idSubtitleView;
    private static int idChannelName;
    private static int idSubtitleAlt;
    private static int idCollapsedSubtitle;
    private static int idPlayPauseTouch;
    private static int idPlayPauseBtn;
    private static int idPrevTouch;
    private static int idPrevBtn;
    private static int idNextTouch;
    private static int idNextBtn;
    private static int idAdditionalContainer;
    private static int idAdsAdditionalContainer;
    private static int idMediaRoute;
    private static int idMdxEntry;
    private static int idAutonavToggle;
    private static int idSubtitleBtn;
    private static int idOverflowBtn;
    private static int idMusicDeeplink;
    private static int idTimestampsContainer;
    private static int idCurrentTime;
    private static int idLiveLabel;
    private static int idChapterContainer;
    private static int idChapterTitle;
    private static int idQuickActionsContainer;
    private static int idQuickActionsAlt;
    private static int idRelatedVideos;
    private static int idFullscreenBtn;
    private static int idMuteBtn;
    private static int idTimeBar;
    private static int idTimeBarAlt;
    private static int idScrubBar;

    private YouTubeFullscreenLayoutHelper() {
    }

    private static final class SavedViewState {
        final float origTx;
        final float origTy;
        final float origScaleX;
        final float origScaleY;
        final float origAlpha;
        final int origVisibility;
        final int origMaxWidth;
        final boolean hasMaxWidth;
        final int origMaxLines;
        @Nullable
        final TextUtils.TruncateAt origEllipsize;

        SavedViewState(View v) {
            this.origTx = v.getTranslationX();
            this.origTy = v.getTranslationY();
            this.origScaleX = v.getScaleX();
            this.origScaleY = v.getScaleY();
            this.origAlpha = v.getAlpha();
            this.origVisibility = v.getVisibility();
            if (v instanceof TextView tv) {
                this.hasMaxWidth = true;
                this.origMaxWidth = tv.getMaxWidth();
                this.origMaxLines = tv.getMaxLines();
                this.origEllipsize = tv.getEllipsize();
            } else {
                this.hasMaxWidth = false;
                this.origMaxWidth = Integer.MAX_VALUE;
                this.origMaxLines = Integer.MAX_VALUE;
                this.origEllipsize = null;
            }
        }
    }

    private static final class SavedClipState {
        final boolean clipChildren;
        final boolean clipToPadding;

        SavedClipState(ViewGroup vg) {
            this.clipChildren = vg.getClipChildren();
            this.clipToPadding = vg.getClipToPadding();
        }
    }

    private static final class ElementTarget {
        final List<View> views = new ArrayList<>(4);
        int[] origBaseLeft = new int[8];
        int[] origBaseTop = new int[8];
        int groupW;
        int groupH;

        void ensureCapacity(int needed) {
            if (needed > origBaseLeft.length) {
                int newCap = Math.max(8, needed);
                origBaseLeft = new int[newCap];
                origBaseTop = new int[newCap];
            }
        }

        void reset() {
            views.clear();
            groupW = 0;
            groupH = 0;
        }

        boolean isValidAndShown() {
            for (int i = 0; i < views.size(); i++) {
                View v = views.get(i);
                if (v != null && v.isAttachedToWindow() && v.getVisibility() == View.VISIBLE
                        && v.getWidth() > 0 && v.getHeight() > 0) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final class ActivityLayoutState {
        final WeakReference<Activity> activityRef;
        boolean resumed;
        boolean listenersAttached;
        boolean layoutModified;
        boolean controlsWereShown;

        WeakReference<View> decorRef = new WeakReference<>(null);
        WeakReference<ViewGroup> controlsRootRef = new WeakReference<>(null);
        @Nullable
        ViewTreeObserver.OnPreDrawListener preDrawListener;
        long lastPreDrawReorderMs;

        final Map<ElementId, ElementTarget> resolved = new EnumMap<>(ElementId.class);
        final Map<View, SavedViewState> modifiedViews = new WeakHashMap<>();
        final Map<ViewGroup, SavedClipState> modifiedClips = new WeakHashMap<>();
        final List<TouchProxyView> proxyPool = new ArrayList<>();
        int activeProxyCount;

        ActivityLayoutState(Activity activity) {
            this.activityRef = new WeakReference<>(activity);
            for (ElementId id : ElementId.values()) {
                resolved.put(id, new ElementTarget());
            }
        }
    }

    private static boolean isEnabled() {
        return patchIncluded && YouTubeAddonSettings.FULLSCREEN_LAYOUT_ENABLED.get();
    }

    private static void logDebugOnce(String sig, String msg) {
        if (!sig.equals(lastDebugSignature)) {
            lastDebugSignature = sig;
            Logger.printDebug(() -> "[FullscreenLayout] " + msg);
        }
    }

    /**
     * Hooked at index 0 of YouTube's MainActivity.onCreate(Bundle) by "Fullscreen player layout".
     * Performs zero background or view work when the feature toggle is off.
     */
    public static void onFullscreenLayoutEnabled(@Nullable Activity activity) {
        try {
            patchIncluded = true;
            YouTubeAddonSettings.ensureRegisteredAndListening();
            if (activity == null) {
                return;
            }
            activeActivityRef = new WeakReference<>(activity);
            activeModel = YouTubeFullscreenLayoutModel.load();
            ensureLifecycleCallbacks(activity);
            Logger.printDebug(() -> "[FullscreenLayout] Hooked MainActivity.onCreate enabled="
                    + YouTubeAddonSettings.FULLSCREEN_LAYOUT_ENABLED.get()
                    + " customized=" + activeModel.countCustomizedItems());
            if (!YouTubeAddonSettings.FULLSCREEN_LAYOUT_ENABLED.get()) {
                return;
            }
            ActivityLayoutState state = getOrCreateState(activity);
            state.resumed = true;
            attachListenersIfNeeded(activity, state);
        } catch (Exception ex) {
            Logger.printException(() -> "onFullscreenLayoutEnabled failure", ex);
        }
    }

    /**
     * Called live by {@link YouTubeAddonSettings} or {@link YouTubeFullscreenLayoutPreference}
     * whenever the user edits layout zones, visibility, spacing, or toggles the master switch.
     */
    public static void refreshFromSettings() {
        MAIN_HANDLER.post(() -> {
            try {
                lastDebugSignature = "";
                activeModel = YouTubeFullscreenLayoutModel.load();
                if (!isEnabled()) {
                    teardownAllActivities();
                    return;
                }
                Activity activity = activeActivityRef.get();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    ActivityLayoutState state = getOrCreateState(activity);
                    state.resumed = true;
                    attachListenersIfNeeded(activity, state);
                    reorderPreDrawListenerToEnd(state);
                    syncActivity(activity, state);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeFullscreenLayoutHelper.refreshFromSettings failure", ex);
            }
        });
    }

    private static ActivityLayoutState getOrCreateState(Activity activity) {
        synchronized (STATES) {
            ActivityLayoutState st = STATES.get(activity);
            if (st == null) {
                st = new ActivityLayoutState(activity);
                STATES.put(activity, st);
            }
            return st;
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
        synchronized (YouTubeFullscreenLayoutHelper.class) {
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
                    ActivityLayoutState st = getOrCreateState(act);
                    st.resumed = true;
                    attachListenersIfNeeded(act, st);
                    MAIN_HANDLER.post(() -> {
                        if (isEnabled() && st.resumed) {
                            reorderPreDrawListenerToEnd(st);
                            syncActivity(act, st);
                        }
                    });
                }

                @Override
                public void onActivityPaused(Activity act) {
                    ActivityLayoutState st;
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
                    ActivityLayoutState st;
                    synchronized (STATES) {
                        st = STATES.remove(act);
                    }
                    if (st != null) {
                        restoreAndDetachState(st, false);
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
        synchronized (YouTubeFullscreenLayoutHelper.class) {
            if (idsResolved) {
                return;
            }
            idControlsLayout = res.getIdentifier("controls_layout", "id", pkg);
            idControlsOverlayAlt = res.getIdentifier("youtube_controls_overlay", "id", pkg);
            idOverlayWrapper = res.getIdentifier("inset_controls_overlay_wrapper", "id", pkg);
            idPlayerOverlays = res.getIdentifier("player_overlays", "id", pkg);
            idControlsOverlayAlt2 = res.getIdentifier("controls_overlay", "id", pkg);
            idButtonGroupLayout = res.getIdentifier("controls_button_group_layout", "id", pkg);
            idCollapseButton = res.getIdentifier("player_collapse_button", "id", pkg);
            idVideoHeading = res.getIdentifier("player_video_heading", "id", pkg);
            idTitleAnchor = res.getIdentifier("title_anchor", "id", pkg);
            idTitleView = res.getIdentifier("player_video_title_view", "id", pkg);
            idSubtitleView = res.getIdentifier("player_video_subtitle_view", "id", pkg);
            idChannelName = res.getIdentifier("channel_name", "id", pkg);
            idSubtitleAlt = res.getIdentifier("subtitle", "id", pkg);
            idCollapsedSubtitle = res.getIdentifier("collapsed_subtitle", "id", pkg);
            idPlayPauseTouch = res.getIdentifier("player_control_play_pause_replay_button_touch_area", "id", pkg);
            idPlayPauseBtn = res.getIdentifier("player_control_play_pause_replay_button", "id", pkg);
            idPrevTouch = res.getIdentifier("player_control_previous_button_touch_area", "id", pkg);
            idPrevBtn = res.getIdentifier("player_control_previous_button", "id", pkg);
            idNextTouch = res.getIdentifier("player_control_next_button_touch_area", "id", pkg);
            idNextBtn = res.getIdentifier("player_control_next_button", "id", pkg);
            idAdditionalContainer = res.getIdentifier("player_additional_view_container", "id", pkg);
            idAdsAdditionalContainer = res.getIdentifier("ads_additional_view_container", "id", pkg);
            idMediaRoute = res.getIdentifier("media_route_button", "id", pkg);
            idMdxEntry = res.getIdentifier("mdx_entry_point_button", "id", pkg);
            idAutonavToggle = res.getIdentifier("autonav_toggle", "id", pkg);
            idSubtitleBtn = res.getIdentifier("player_subtitle_button", "id", pkg);
            idOverflowBtn = res.getIdentifier("player_overflow_button", "id", pkg);
            idMusicDeeplink = res.getIdentifier("music_app_deeplink_button", "id", pkg);
            idTimestampsContainer = res.getIdentifier("timestamps_container", "id", pkg);
            idCurrentTime = res.getIdentifier("time_bar_current_time", "id", pkg);
            idLiveLabel = res.getIdentifier("time_bar_live_label", "id", pkg);
            idChapterContainer = res.getIdentifier("time_bar_chapter_title_container", "id", pkg);
            idChapterTitle = res.getIdentifier("time_bar_chapter_title", "id", pkg);
            idQuickActionsContainer = res.getIdentifier("quick_actions_element_container", "id", pkg);
            idQuickActionsAlt = res.getIdentifier("youtube_controls_bottom_ui_container", "id", pkg);
            idRelatedVideos = res.getIdentifier("fullscreen_related_videos", "id", pkg);
            idFullscreenBtn = res.getIdentifier("fullscreen_button", "id", pkg);
            idMuteBtn = res.getIdentifier("mute_toggle_button", "id", pkg);
            idTimeBar = res.getIdentifier("youtube_controls_time_bar", "id", pkg);
            idTimeBarAlt = res.getIdentifier("time_bar_view", "id", pkg);
            idScrubBar = res.getIdentifier("time_bar_scrub_bar", "id", pkg);
            idsResolved = true;
            Logger.printDebug(() -> "[FullscreenLayout] Resolved IDs pkg=" + pkg
                    + " controlsLayout=0x" + Integer.toHexString(idControlsLayout)
                    + " overlayAlt=0x" + Integer.toHexString(idControlsOverlayAlt)
                    + " overlayWrapper=0x" + Integer.toHexString(idOverlayWrapper)
                    + " playerOverlays=0x" + Integer.toHexString(idPlayerOverlays)
                    + " playPauseTouch=0x" + Integer.toHexString(idPlayPauseTouch)
                    + " playPauseBtn=0x" + Integer.toHexString(idPlayPauseBtn)
                    + " fsBtn=0x" + Integer.toHexString(idFullscreenBtn)
                    + " timeBar=0x" + Integer.toHexString(idTimeBar)
                    + " quickActions=0x" + Integer.toHexString(idQuickActionsContainer));
        }
    }

    private static void attachListenersIfNeeded(Activity activity, ActivityLayoutState state) {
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
        ViewTreeObserver.OnPreDrawListener listener = () -> {
            Activity act = actRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed() || !isEnabled() || !state.resumed) {
                return true;
            }
            try {
                syncActivity(act, state);
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeFullscreenLayoutHelper onPreDraw failure", ex);
            }
            return true;
        };

        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(listener);
            state.preDrawListener = listener;
            state.decorRef = new WeakReference<>(decor);
            state.listenersAttached = true;
        }
    }

    private static void reorderPreDrawListenerToEnd(ActivityLayoutState state) {
        View decor = state.decorRef.get();
        if (decor == null || state.preDrawListener == null || !decor.isAttachedToWindow()) {
            return;
        }
        try {
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnPreDrawListener(state.preDrawListener);
                vto.addOnPreDrawListener(state.preDrawListener);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void detachListeners(ActivityLayoutState state) {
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
        state.decorRef = new WeakReference<>(null);
        state.preDrawListener = null;
        state.listenersAttached = false;
    }

    private static void teardownAllActivities() {
        List<ActivityLayoutState> snapshot;
        synchronized (STATES) {
            snapshot = new ArrayList<>(STATES.values());
        }
        for (int i = 0; i < snapshot.size(); i++) {
            restoreAndDetachState(snapshot.get(i), true);
        }
    }

    private static void restoreAndDetachState(ActivityLayoutState state, boolean keepActivityState) {
        if (!keepActivityState) {
            detachListeners(state);
        } else {
            detachListeners(state);
        }
        restoreModifiedViews(state);
        state.controlsRootRef = new WeakReference<>(null);
    }

    // -------------------------------------------------------------------------
    // Main frame sync (fullscreen detection, discovery, 7-zone layout, proxies)
    // -------------------------------------------------------------------------

    private static void syncActivity(Activity activity, ActivityLayoutState state) {
        if (!isEnabled() || !state.resumed) {
            restoreModifiedViews(state);
            return;
        }
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null || !decor.isShown() || decor.getWidth() <= 0 || decor.getHeight() <= 0) {
            restoreModifiedViews(state);
            return;
        }

        ViewGroup controlsRoot = resolveControlsRoot(decor, state);
        if (controlsRoot == null || !controlsRoot.isShown()
                || controlsRoot.getWidth() <= 0 || controlsRoot.getHeight() <= 0) {
            logDebugOnce("skip_no_root_" + decor.getWidth() + "x" + decor.getHeight(),
                    "No controlsRoot found in decor="
                            + decor.getWidth() + "x" + decor.getHeight()
                            + " tree=" + dumpCompactTree(decor, 0, 2));
            restoreModifiedViews(state);
            state.controlsWereShown = false;
            return;
        }

        if (!isFullscreenPlayerActive(decor, controlsRoot)) {
            logDebugOnce("skip_not_fs_" + controlsRoot.getWidth() + "x" + controlsRoot.getHeight(),
                    "Skipped controlsRoot=" + describeView(controlsRoot)
                            + " decor=" + decor.getWidth() + "x" + decor.getHeight());
            restoreModifiedViews(state);
            state.controlsWereShown = false;
            return;
        }

        // Ensure our OnPreDrawListener runs AFTER Morphe's PlayerTopButtons & PlayerOverlayButton.
        if (!state.controlsWereShown) {
            state.controlsWereShown = true;
            decor.post(() -> reorderPreDrawListenerToEnd(state));
        }

        YouTubeFullscreenLayoutModel model = activeModel;
        if (model.isDefaultLayout() && !YouTubeAddonSettings.FULLSCREEN_LAYOUT_HIDE_CHANNEL.get()) {
            logDebugOnce("skip_default", "Layout is default & hide_channel=false; untouched");
            restoreModifiedViews(state);
            return;
        }

        resolveAllElements(controlsRoot, state);

        // If no controls are currently visible (user hid HUD), hide proxies and avoid needless work.
        if (!areAnyOverlayControlsVisible(state)) {
            logDebugOnce("hud_hidden_" + describeResolvedSummary(state),
                    "Overlay controls currently hidden/faded; resolved=" + describeResolvedSummary(state)
                            + " root=" + describeView(controlsRoot));
            hideUnusedProxies(state, 0);
            return;
        }

        logDebugOnce("applying_" + describeResolvedSummary(state),
                "Applying fullscreen layout root=" + describeView(controlsRoot)
                        + " resolved=" + describeResolvedSummary(state)
                        + " tree=" + dumpCompactTree(controlsRoot, 0, 2));

        applyFullscreenLayout(decor, controlsRoot, state, model);
    }

    private static boolean isFullscreenPlayerActive(View decor, ViewGroup controlsRoot) {
        if (!YouTubeAddonSettings.FULLSCREEN_LAYOUT_FULLSCREEN_ONLY.get()) {
            return true;
        }
        int dw = decor.getWidth();
        int dh = decor.getHeight();
        int cw = controlsRoot.getWidth();
        int ch = controlsRoot.getHeight();
        if (cw >= dw * FULLSCREEN_WIDTH_THRESHOLD && ch >= dh * FULLSCREEN_HEIGHT_THRESHOLD) {
            return true;
        }
        if (idFullscreenBtn != 0) {
            View fs = controlsRoot.findViewById(idFullscreenBtn);
            if (fs != null && (fs.isSelected() || fs.isActivated())) {
                return true;
            }
        }
        // Native YouTube renders quick actions / related videos inside the overlay only in fullscreen.
        if (findFirstShown(controlsRoot, idQuickActionsContainer, idRelatedVideos) != null) {
            return true;
        }
        return false;
    }

    private static boolean areAnyOverlayControlsVisible(ActivityLayoutState state) {
        ElementId[] checks = {
                ElementId.PLAY_PAUSE, ElementId.SETTINGS, ElementId.TITLE,
                ElementId.ACTION_BAR, ElementId.TIMESTAMP, ElementId.FULLSCREEN,
                ElementId.MORPHE_TOP, ElementId.MORE_VIDEOS
        };
        for (int i = 0; i < checks.length; i++) {
            ElementTarget target = state.resolved.get(checks[i]);
            if (target != null && target.isValidAndShown()) {
                View first = target.views.get(0);
                if (first.getAlpha() > 0.05f && first.getTranslationY() > HIDDEN_Y_OFFSET / 2f) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    private static ViewGroup resolveControlsRoot(View decor, ActivityLayoutState state) {
        ViewGroup cached = state.controlsRootRef.get();
        if (cached != null && cached.isAttachedToWindow() && cached.isShown()) {
            return cached;
        }
        // Prefer the outermost overlay wrapper first so siblings and TouchProxies cover the full player.
        int[] rootIds = {
                idOverlayWrapper,
                idControlsOverlayAlt,
                idControlsLayout,
                idPlayerOverlays,
                idControlsOverlayAlt2
        };
        ViewGroup best = null;
        int bestArea = -1;
        for (int i = 0; i < rootIds.length; i++) {
            if (rootIds[i] == 0) continue;
            View v = findBestShownById(decor, rootIds[i]);
            if (v instanceof ViewGroup vg && vg.getWidth() > 0 && vg.getHeight() > 0) {
                int area = vg.getWidth() * vg.getHeight();
                if (area > bestArea) {
                    bestArea = area;
                    best = vg;
                }
            }
        }
        if (best == null) {
            best = resolveStructuralControlsRoot(decor);
        }
        if (best != null) {
            // If a parent wrapper still represents the player overlay, ascend for full sibling reach.
            for (int step = 0; step < 2; step++) {
                ViewParent p = best.getParent();
                if (!(p instanceof ViewGroup pg)) break;
                String pName = getIdName(pg);
                if (pName.contains("overlay") || pName.contains("controls")) {
                    best = pg;
                } else {
                    break;
                }
            }
            state.controlsRootRef = new WeakReference<>(best);
            reorderPreDrawListenerToEnd(state);
            return best;
        }
        return null;
    }

    @Nullable
    private static ViewGroup resolveStructuralControlsRoot(View decor) {
        int dw = decor.getWidth();
        int dh = decor.getHeight();
        if (dw <= 0 || dh <= 0) {
            return null;
        }
        View anchor = findFirstShown(decor,
                idPlayPauseTouch, idPlayPauseBtn, idFullscreenBtn,
                idTimeBar, idTimeBarAlt, idOverflowBtn, idButtonGroupLayout);
        if (anchor == null) {
            anchor = findByClassPrefix(decor, "app.morphe.extension.youtube.videoplayer.PlayerTopButtons", 0, 16);
        }
        if (anchor == null) {
            anchor = findByContentDescWithDepth(decor, 0f, Float.MAX_VALUE, false, 16,
                    "exit fullscreen", "pause video", "play video");
        }
        if (anchor == null) {
            return null;
        }
        int minW = Math.round(dw * FULLSCREEN_WIDTH_THRESHOLD);
        int minH = Math.round(dh * FULLSCREEN_HEIGHT_THRESHOLD);
        View cur = anchor;
        for (int hop = 0; hop < 8; hop++) {
            ViewParent p = cur.getParent();
            if (!(p instanceof ViewGroup parent)) {
                break;
            }
            if (parent == decor || parent.getId() == android.R.id.content) {
                break;
            }
            if (parent.getWidth() >= minW && parent.getHeight() >= minH) {
                logDebugOnce("structural_root_" + getIdName(parent),
                        "Resolved structural controlsRoot=" + describeView(parent)
                                + " from anchor=" + describeView(anchor));
                return parent;
            }
            cur = parent;
        }
        return null;
    }

    @Nullable
    private static View findBestShownById(View root, int id) {
        if (id == 0) return null;
        if (root.getId() == id && root.isShown() && root.getWidth() > 0 && root.getHeight() > 0) {
            return root;
        }
        if (root instanceof ViewGroup vg) {
            View best = null;
            int bestArea = -1;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findBestShownById(vg.getChildAt(i), id);
                if (found != null) {
                    int area = found.getWidth() * found.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        best = found;
                    }
                }
            }
            return best;
        }
        return null;
    }

    private static void resolveAllElements(ViewGroup controlsRoot, ActivityLayoutState state) {
        for (ElementId id : ElementId.values()) {
            ElementTarget t = state.resolved.get(id);
            if (t != null) t.reset();
        }

        // Collapse
        View collapse = findFirstShown(controlsRoot, idCollapseButton);
        if (collapse == null) {
            collapse = findByContentDescHint(controlsRoot, controlsRoot.getWidth() * 0.35f,
                    controlsRoot.getHeight() * 0.30f, false, "collapse", "minimize");
        }
        setSingleTarget(state, ElementId.COLLAPSE, collapse);

        // Title & Channel Name
        resolveTitleAndChannel(controlsRoot, state);

        // Morphe Top Overlay Row (PlayerTopButtons$Row: 4K, 00, PiP, Loop, etc.)
        setSingleTarget(state, ElementId.MORPHE_TOP, findMorpheTopRow(controlsRoot));

        // Top-right Native Controls
        View cast = findFirstShown(controlsRoot, idAdditionalContainer, idMediaRoute, idMdxEntry, idAdsAdditionalContainer);
        if (cast == null) {
            cast = findByContentDescHint(controlsRoot, controlsRoot.getWidth() * 0.45f,
                    controlsRoot.getHeight() * 0.35f, true, "cast", "play on tv");
        }
        if (cast != null && cast.getWidth() > 0) {
            setSingleTarget(state, ElementId.CAST, cast);
        }
        View autoplay = findFirstShown(controlsRoot, idAutonavToggle);
        if (autoplay == null) {
            autoplay = findByContentDescHint(controlsRoot, controlsRoot.getWidth() * 0.45f,
                    controlsRoot.getHeight() * 0.35f, true, "autoplay");
        }
        setSingleTarget(state, ElementId.AUTOPLAY, autoplay);

        View captions = findFirstShown(controlsRoot, idSubtitleBtn);
        if (captions == null) {
            captions = findByContentDescHint(controlsRoot, controlsRoot.getWidth() * 0.45f,
                    controlsRoot.getHeight() * 0.35f, true, "caption", "subtitle");
        }
        setSingleTarget(state, ElementId.CAPTIONS, captions);

        View settings = findFirstShown(controlsRoot, idOverflowBtn);
        if (settings == null) {
            settings = findByContentDescHint(controlsRoot, controlsRoot.getWidth() * 0.45f,
                    controlsRoot.getHeight() * 0.35f, true, "more options", "settings");
        }
        setSingleTarget(state, ElementId.SETTINGS, settings);

        // Center Controls (Play/Pause + Prev/Next)
        View btnGroup = findBestShownById(controlsRoot, idButtonGroupLayout);
        View centerSearchRoot = btnGroup != null ? btnGroup : controlsRoot;
        View playPause = findFirstShown(centerSearchRoot, idPlayPauseTouch, idPlayPauseBtn);
        if (playPause == null) {
            playPause = findByContentDescHint(centerSearchRoot, 0f, Float.MAX_VALUE, false,
                    "play video", "pause video", "replay video", "play", "pause");
        }
        setSingleTarget(state, ElementId.PLAY_PAUSE, playPause);

        View prev = findFirstShown(centerSearchRoot, idPrevTouch, idPrevBtn);
        View next = findFirstShown(centerSearchRoot, idNextTouch, idNextBtn);
        ElementTarget pn = state.resolved.get(ElementId.PREV_NEXT);
        if (pn != null) {
            if (prev != null) pn.views.add(prev);
            if (next != null) pn.views.add(next);
        }

        // Timestamp & Chapter
        View timestamp = findFirstShown(controlsRoot, idTimestampsContainer, idLiveLabel);
        if (timestamp == null && idCurrentTime != 0) {
            View ct = findBestShownById(controlsRoot, idCurrentTime);
            if (ct != null && ct.getParent() instanceof ViewGroup) {
                timestamp = (View) ct.getParent();
            } else {
                timestamp = ct;
            }
        }
        setSingleTarget(state, ElementId.TIMESTAMP, timestamp);
        setSingleTarget(state, ElementId.CHAPTER,
                findFirstShown(controlsRoot, idChapterContainer, idChapterTitle));

        // Fullscreen & Morphe Bottom Overlay Buttons
        View fsBtn = findFirstShown(controlsRoot, idFullscreenBtn);
        if (fsBtn == null) {
            fsBtn = findByContentDescHint(controlsRoot, controlsRoot.getWidth() * 0.45f,
                    controlsRoot.getHeight(), true, "exit fullscreen", "full screen", "fullscreen");
        }
        setSingleTarget(state, ElementId.FULLSCREEN, fsBtn);
        resolveMorpheBottomButtons(fsBtn, state);

        // Quick Actions (Like..Ask) & More Videos Pill
        resolveQuickActionsAndMoreVideos(controlsRoot, state);
    }

    private static void resolveTitleAndChannel(ViewGroup controlsRoot, ActivityLayoutState state) {
        View explicitTitle = findFirstShown(controlsRoot, idTitleView, idTitleAnchor);
        View explicitChannel = findFirstShown(controlsRoot, idSubtitleView, idChannelName, idSubtitleAlt, idCollapsedSubtitle);
        View heading = findFirstShown(controlsRoot, idVideoHeading);

        List<TextView> headingTexts = new ArrayList<>(4);
        if (heading != null) {
            collectVisibleTextViews(heading, headingTexts);
        } else if (explicitTitle == null) {
            // Fallback for 21.49.x: scan top-left overlay region for visible title/channel TextViews.
            collectTopLeftHeadingTexts(controlsRoot, headingTexts);
        }

        if (explicitTitle != null && explicitTitle != heading) {
            setSingleTarget(state, ElementId.TITLE, explicitTitle);
        } else if (!headingTexts.isEmpty()) {
            // Largest TextView inside player_video_heading is the video title.
            TextView largest = headingTexts.get(0);
            for (int i = 1; i < headingTexts.size(); i++) {
                if (headingTexts.get(i).getTextSize() > largest.getTextSize()) {
                    largest = headingTexts.get(i);
                }
            }
            setSingleTarget(state, ElementId.TITLE, largest);
        } else if (heading != null) {
            setSingleTarget(state, ElementId.TITLE, heading);
        }

        View chosenTitle = state.resolved.get(ElementId.TITLE).views.isEmpty()
                ? null : state.resolved.get(ElementId.TITLE).views.get(0);

        if (explicitChannel != null && explicitChannel != chosenTitle && explicitChannel != heading) {
            setSingleTarget(state, ElementId.CHANNEL, explicitChannel);
        } else if (headingTexts.size() >= 2) {
            TextView secondary = null;
            for (int i = 0; i < headingTexts.size(); i++) {
                TextView tv = headingTexts.get(i);
                if (tv == chosenTitle || tv.getVisibility() != View.VISIBLE) continue;
                CharSequence txt = tv.getText();
                if (txt == null || txt.length() == 0) continue;
                if (secondary == null || tv.getTop() > secondary.getTop()) {
                    secondary = tv;
                }
            }
            if (secondary != null) {
                setSingleTarget(state, ElementId.CHANNEL, secondary);
            }
        }
    }

    private static void resolveMorpheBottomButtons(@Nullable View fsBtn, ActivityLayoutState state) {
        if (fsBtn == null || !(fsBtn.getParent() instanceof ViewGroup parent)) {
            return;
        }
        Resources res = fsBtn.getResources();
        int minBtnPx = dpToPx(res, 24);
        int maxBtnPx = dpToPx(res, 68);
        int fsLeft = fsBtn.getLeft();
        int fsTop = fsBtn.getTop();
        int tolPx = dpToPx(res, 18);

        ElementTarget target = state.resolved.get(ElementId.MORPHE_BOTTOM);
        if (target == null) return;

        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child == null || child == fsBtn || child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof TouchProxyView) continue;
            int id = child.getId();
            if (id != View.NO_ID && (id == idMuteBtn || id == idQuickActionsContainer
                    || id == idTimestampsContainer || id == idChapterContainer
                    || id == idTimeBar || id == idTimeBarAlt || id == idScrubBar
                    || id == idRelatedVideos)) {
                continue;
            }
            int w = child.getWidth();
            int h = child.getHeight();
            if (w >= minBtnPx && w <= maxBtnPx && h >= minBtnPx && h <= maxBtnPx
                    && Math.abs(child.getTop() - fsTop) <= tolPx
                    && child.getLeft() <= fsLeft
                    && (child instanceof ImageView || child instanceof TextView)) {
                target.views.add(child);
            }
        }
        target.views.sort(Comparator.comparingInt(View::getLeft));
    }

    private static void resolveQuickActionsAndMoreVideos(ViewGroup controlsRoot, ActivityLayoutState state) {
        View explicitRelated = findFirstShown(controlsRoot, idRelatedVideos);
        if (explicitRelated != null) {
            setSingleTarget(state, ElementId.MORE_VIDEOS, explicitRelated);
        }

        View qaContainer = findFirstShown(controlsRoot, idQuickActionsContainer);
        if (qaContainer == null && idQuickActionsAlt != 0) {
            qaContainer = findFirstShown(controlsRoot, idQuickActionsAlt);
        }
        if (qaContainer == null) {
            return;
        }

        ViewGroup rowContainer = unwrapSingleChildRow(qaContainer);
        if (rowContainer == null || rowContainer.getChildCount() == 0) {
            setSingleTarget(state, ElementId.ACTION_BAR, qaContainer);
            return;
        }

        List<View> items = new ArrayList<>(rowContainer.getChildCount());
        for (int i = 0; i < rowContainer.getChildCount(); i++) {
            View c = rowContainer.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE && c.getWidth() > 0 && c.getHeight() > 0) {
                items.add(c);
            }
        }
        if (items.isEmpty()) {
            setSingleTarget(state, ElementId.ACTION_BAR, qaContainer);
            return;
        }
        items.sort(Comparator.comparingInt(View::getLeft));

        int gapThresholdPx = dpToPx(controlsRoot.getResources(), ACTION_CLUSTER_GAP_DP);
        int controlsW = controlsRoot.getWidth();
        List<View> actionCluster = new ArrayList<>(items.size());
        List<View> relatedCluster = new ArrayList<>(2);

        for (int i = 0; i < items.size(); i++) {
            View item = items.get(i);
            boolean looksLikeMoreVideos = (idRelatedVideos != 0 && item.getId() == idRelatedVideos)
                    || containsMoreVideosHint(item);
            if (!looksLikeMoreVideos && explicitRelated == null && i > 0) {
                View prev = items.get(i - 1);
                int gap = item.getLeft() - prev.getRight();
                if (gap >= gapThresholdPx && item.getLeft() > controlsW * 0.48f) {
                    looksLikeMoreVideos = true;
                }
            }
            if (looksLikeMoreVideos && explicitRelated == null) {
                relatedCluster.add(item);
            } else {
                actionCluster.add(item);
            }
        }

        if (!actionCluster.isEmpty()) {
            state.resolved.get(ElementId.ACTION_BAR).views.addAll(actionCluster);
        } else {
            setSingleTarget(state, ElementId.ACTION_BAR, qaContainer);
        }

        if (explicitRelated == null && !relatedCluster.isEmpty()) {
            state.resolved.get(ElementId.MORE_VIDEOS).views.addAll(relatedCluster);
        }
    }

    @Nullable
    private static ViewGroup unwrapSingleChildRow(View root) {
        if (!(root instanceof ViewGroup cur)) return null;
        for (int depth = 0; depth < 3; depth++) {
            int visibleChildren = 0;
            View onlyVisible = null;
            for (int i = 0; i < cur.getChildCount(); i++) {
                View c = cur.getChildAt(i);
                if (c != null && c.getVisibility() == View.VISIBLE && c.getWidth() > 0 && c.getHeight() > 0) {
                    visibleChildren++;
                    onlyVisible = c;
                }
            }
            if (visibleChildren == 1 && onlyVisible instanceof ViewGroup next) {
                cur = next;
            } else {
                return cur;
            }
        }
        return cur;
    }

    private static boolean containsMoreVideosHint(View view) {
        CharSequence cd = view.getContentDescription();
        if (cd != null && cd.toString().toLowerCase(Locale.ROOT).contains("more video")) {
            return true;
        }
        if (view instanceof TextView tv && tv.getText() != null) {
            if (tv.getText().toString().toLowerCase(Locale.ROOT).contains("more video")) {
                return true;
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (containsMoreVideosHint(vg.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    private static View findMorpheTopRow(ViewGroup controlsRoot) {
        return findByClassPrefix(controlsRoot, "app.morphe.extension.youtube.videoplayer.PlayerTopButtons", 0, 5);
    }

    @Nullable
    private static View findByClassPrefix(View view, String prefix, int depth, int maxDepth) {
        if (view == null || depth > maxDepth) return null;
        if (view.getClass().getName().startsWith(prefix) && view.getVisibility() == View.VISIBLE) {
            return view;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findByClassPrefix(vg.getChildAt(i), prefix, depth + 1, maxDepth);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void setSingleTarget(ActivityLayoutState state, ElementId id, @Nullable View v) {
        if (v == null) return;
        ElementTarget target = state.resolved.get(id);
        if (target != null) {
            target.views.add(v);
        }
    }

    @Nullable
    private static View findFirstShown(View root, int... candidateIds) {
        for (int i = 0; i < candidateIds.length; i++) {
            int id = candidateIds[i];
            if (id == 0) continue;
            View v = findBestShownById(root, id);
            if (v != null && v.getVisibility() == View.VISIBLE) {
                return v;
            }
        }
        return null;
    }

    private static void collectVisibleTextViews(View root, List<TextView> out) {
        if (root.getVisibility() != View.VISIBLE) return;
        if (root instanceof TextView tv && tv.getWidth() > 0 && tv.getHeight() > 0) {
            out.add(tv);
            return;
        }
        if (root instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectVisibleTextViews(vg.getChildAt(i), out);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Core 7-zone geometric layout solver
    // -------------------------------------------------------------------------

    private static void applyFullscreenLayout(
            View decor,
            ViewGroup controlsRoot,
            ActivityLayoutState state,
            YouTubeFullscreenLayoutModel model
    ) {
        Resources res = decor.getResources();
        int cw = controlsRoot.getWidth();
        int ch = controlsRoot.getHeight();
        int gapPx = dpToPx(res, YouTubeAddonSettings.FULLSCREEN_LAYOUT_GAP_DP.get());
        int sidePadPx = dpToPx(res, ROW_SIDE_PADDING_DP);

        InsetsRect safeInsets = readSafeInsets(decor);
        int leftBound = safeInsets.left + sidePadPx;
        int rightBound = cw - safeInsets.right - sidePadPx;

        state.activeProxyCount = 0;
        int[] rootLoc = new int[2];
        controlsRoot.getLocationInWindow(rootLoc);

        View seekbar = findSeekbarView(controlsRoot, cw, ch, rootLoc, res);
        float topCenterY = resolveTopBandCenterY(state, safeInsets.top, res);
        float aboveCenterY = resolveAboveSeekbarCenterY(state, seekbar, ch, res);
        float bottomCenterY = resolveBottomBandCenterY(state, seekbar, safeInsets.bottom, ch, res);
        float centerBandY = resolveCenterBandY(state, topCenterY, aboveCenterY);

        boolean hideChannelShortcut = YouTubeAddonSettings.FULLSCREEN_LAYOUT_HIDE_CHANNEL.get();
        boolean compactBars = YouTubeAddonSettings.FULLSCREEN_LAYOUT_COMPACT_BAR_ICONS.get();

        // Compute base root-relative positions + unscaled bounds for every resolved target.
        for (ElementId id : ElementId.values()) {
            ElementTarget target = state.resolved.get(id);
            if (target == null || target.views.isEmpty()) continue;
            computeTargetBaseMetrics(target, rootLoc);
        }

        // Compute horizontal availability caps between left & right zones on each band
        // so moved Titles/Action Bars never collide with right-side controls.
        float topRightWidth = measureZoneTotalWidth(state, model, Zone.TOP_RIGHT, gapPx, compactBars, res);
        float aboveRightWidth = measureZoneTotalWidth(state, model, Zone.ABOVE_RIGHT, gapPx, compactBars, res);
        float bottomRightWidth = measureZoneTotalWidth(state, model, Zone.BOTTOM_RIGHT, gapPx, compactBars, res);

        int safeGap = dpToPx(res, ZONE_SAFE_GAP_DP);
        float topLeftMaxRight = topRightWidth > 0 ? rightBound - topRightWidth - safeGap : rightBound;
        float aboveLeftMaxRight = aboveRightWidth > 0 ? rightBound - aboveRightWidth - safeGap : rightBound;
        float bottomLeftMaxRight = bottomRightWidth > 0 ? rightBound - bottomRightWidth - safeGap : rightBound;

        // Place elements zone by zone
        layoutLeftZone(controlsRoot, state, model, Zone.TOP_LEFT, leftBound, topLeftMaxRight, topCenterY,
                gapPx, compactBars, hideChannelShortcut, rootLoc, res);
        layoutRightZone(controlsRoot, state, model, Zone.TOP_RIGHT, rightBound, leftBound, topCenterY,
                gapPx, compactBars, hideChannelShortcut, rootLoc, res);
        layoutCenterZone(controlsRoot, state, model, cw / 2f, centerBandY, gapPx, hideChannelShortcut, rootLoc, res);
        layoutLeftZone(controlsRoot, state, model, Zone.ABOVE_LEFT, leftBound, aboveLeftMaxRight, aboveCenterY,
                gapPx, compactBars, hideChannelShortcut, rootLoc, res);
        layoutRightZone(controlsRoot, state, model, Zone.ABOVE_RIGHT, rightBound, leftBound, aboveCenterY,
                gapPx, compactBars, hideChannelShortcut, rootLoc, res);
        layoutLeftZone(controlsRoot, state, model, Zone.BOTTOM_LEFT, leftBound, bottomLeftMaxRight, bottomCenterY,
                gapPx, compactBars, hideChannelShortcut, rootLoc, res);
        layoutRightZone(controlsRoot, state, model, Zone.BOTTOM_RIGHT, rightBound, leftBound, bottomCenterY,
                gapPx, compactBars, hideChannelShortcut, rootLoc, res);

        hideUnusedProxies(state, state.activeProxyCount);
        state.layoutModified = true;
    }

    private static float measureZoneTotalWidth(
            ActivityLayoutState state,
            YouTubeFullscreenLayoutModel model,
            Zone zone,
            int gapPx,
            boolean compactBars,
            Resources res
    ) {
        List<ElementId> items = model.getZoneElements(zone);
        float total = 0f;
        int visibleCount = 0;
        for (int i = 0; i < items.size(); i++) {
            ElementId id = items.get(i);
            if (isElementHiddenEffective(model, id)) continue;
            ElementTarget target = state.resolved.get(id);
            if (target == null || !target.isValidAndShown()) continue;
            float scale = resolveElementScale(id, target, zone, compactBars, res);
            total += target.groupW * scale;
            if (visibleCount > 0) total += gapPx;
            visibleCount++;
        }
        return total;
    }

    private static void layoutLeftZone(
            ViewGroup controlsRoot,
            ActivityLayoutState state,
            YouTubeFullscreenLayoutModel model,
            Zone zone,
            float startX,
            float maxRightX,
            float bandCenterY,
            int gapPx,
            boolean compactBars,
            boolean hideChannelShortcut,
            int[] rootLoc,
            Resources res
    ) {
        List<ElementId> items = model.getZoneElements(zone);
        boolean zoneNeedsLayout = zoneHasAnyOverride(model, zone, hideChannelShortcut);
        float cursorX = startX;

        for (int i = 0; i < items.size(); i++) {
            ElementId id = items.get(i);
            ElementTarget target = state.resolved.get(id);
            if (target == null || target.views.isEmpty()) continue;

            if (isElementHiddenEffective(model, id)) {
                applyHiddenElement(state, id, target);
                continue;
            }
            if (!target.isValidAndShown()) continue;

            float scale = resolveElementScale(id, target, zone, compactBars, res);
            float availW = Math.max(dpToPx(res, 64), maxRightX - cursorX);
            float usedW = applyTextConstraintIfNeeded(state, id, target, scale, availW, zoneNeedsLayout);

            if (zoneNeedsLayout || id.defaultZone != zone) {
                placeTargetAt(controlsRoot, state, id, target, cursorX, bandCenterY, scale,
                        zone != id.defaultZone || zoneNeedsLayout, rootLoc, res);
            } else {
                restoreUnmovedTargetIfNeeded(state, target);
            }
            cursorX += usedW + gapPx;
        }
    }

    private static void layoutRightZone(
            ViewGroup controlsRoot,
            ActivityLayoutState state,
            YouTubeFullscreenLayoutModel model,
            Zone zone,
            float rightEdgeX,
            float minLeftX,
            float bandCenterY,
            int gapPx,
            boolean compactBars,
            boolean hideChannelShortcut,
            int[] rootLoc,
            Resources res
    ) {
        List<ElementId> items = model.getZoneElements(zone);
        boolean zoneNeedsLayout = zoneHasAnyOverride(model, zone, hideChannelShortcut);
        float cursorRight = rightEdgeX;

        // Place items from right to left so the last item in the list hugs rightEdgeX.
        for (int i = items.size() - 1; i >= 0; i--) {
            ElementId id = items.get(i);
            ElementTarget target = state.resolved.get(id);
            if (target == null || target.views.isEmpty()) continue;

            if (isElementHiddenEffective(model, id)) {
                applyHiddenElement(state, id, target);
                continue;
            }
            if (!target.isValidAndShown()) continue;

            float scale = resolveElementScale(id, target, zone, compactBars, res);
            float availW = Math.max(dpToPx(res, 64), cursorRight - minLeftX);
            float usedW = applyTextConstraintIfNeeded(state, id, target, scale, availW, zoneNeedsLayout);
            float targetLeft = cursorRight - usedW;

            if (zoneNeedsLayout || id.defaultZone != zone) {
                placeTargetAt(controlsRoot, state, id, target, targetLeft, bandCenterY, scale,
                        zone != id.defaultZone || zoneNeedsLayout, rootLoc, res);
            } else {
                restoreUnmovedTargetIfNeeded(state, target);
            }
            cursorRight = targetLeft - gapPx;
        }
    }

    private static void layoutCenterZone(
            ViewGroup controlsRoot,
            ActivityLayoutState state,
            YouTubeFullscreenLayoutModel model,
            float centerX,
            float centerY,
            int gapPx,
            boolean hideChannelShortcut,
            int[] rootLoc,
            Resources res
    ) {
        List<ElementId> items = model.getZoneElements(Zone.CENTER);
        boolean zoneNeedsLayout = zoneHasAnyOverride(model, Zone.CENTER, hideChannelShortcut);
        float totalW = measureZoneTotalWidth(state, model, Zone.CENTER, gapPx, false, res);
        float cursorX = centerX - totalW / 2f;

        for (int i = 0; i < items.size(); i++) {
            ElementId id = items.get(i);
            ElementTarget target = state.resolved.get(id);
            if (target == null || target.views.isEmpty()) continue;

            if (isElementHiddenEffective(model, id)) {
                applyHiddenElement(state, id, target);
                continue;
            }
            if (!target.isValidAndShown()) continue;

            float availW = Math.max(dpToPx(res, 80), controlsRoot.getWidth() * 0.70f);
            float usedW = applyTextConstraintIfNeeded(state, id, target, 1.0f, availW, zoneNeedsLayout);

            if (zoneNeedsLayout || id.defaultZone != Zone.CENTER) {
                placeTargetAt(controlsRoot, state, id, target, cursorX, centerY, 1.0f,
                        id.defaultZone != Zone.CENTER || zoneNeedsLayout, rootLoc, res);
            } else {
                restoreUnmovedTargetIfNeeded(state, target);
            }
            cursorX += usedW + gapPx;
        }
    }

    private static boolean zoneHasAnyOverride(
            YouTubeFullscreenLayoutModel model,
            Zone zone,
            boolean hideChannelShortcut
    ) {
        List<ElementId> current = model.getZoneElements(zone);
        List<ElementId> def = YouTubeFullscreenLayoutModel.createDefault().getZoneElements(zone);
        if (current.size() != def.size()) return true;
        for (int i = 0; i < current.size(); i++) {
            ElementId id = current.get(i);
            if (id != def.get(i) || isElementHiddenEffective(model, id)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isElementHiddenEffective(YouTubeFullscreenLayoutModel model, ElementId id) {
        if (id == ElementId.CHANNEL && YouTubeAddonSettings.FULLSCREEN_LAYOUT_HIDE_CHANNEL.get()) {
            return true;
        }
        return model.isHidden(id);
    }

    private static float resolveElementScale(
            ElementId id,
            ElementTarget target,
            Zone zone,
            boolean compactBars,
            Resources res
    ) {
        if (!compactBars || !zone.isBarZone()) {
            return 1.0f;
        }
        if (id == ElementId.PLAY_PAUSE || id == ElementId.PREV_NEXT) {
            int desiredMaxPx = dpToPx(res, MIN_BAR_TARGET_DP);
            int maxDim = Math.max(1, target.groupH);
            if (maxDim > desiredMaxPx) {
                return Math.max(MIN_COMPACT_SCALE, desiredMaxPx / (float) maxDim);
            }
        }
        return 1.0f;
    }

    private static float applyTextConstraintIfNeeded(
            ActivityLayoutState state,
            ElementId id,
            ElementTarget target,
            float scale,
            float availW,
            boolean active
    ) {
        if ((id == ElementId.TITLE || id == ElementId.CHANNEL) && target.views.size() == 1) {
            View v = target.views.get(0);
            if (v instanceof TextView tv && active) {
                saveViewStateIfNeeded(state, tv);
                int maxPx = Math.max(60, Math.round(availW / Math.max(0.5f, scale)));
                if (tv.getMaxWidth() != maxPx || tv.getMaxLines() != 1) {
                    tv.setMaxWidth(maxPx);
                    tv.setMaxLines(1);
                    tv.setEllipsize(TextUtils.TruncateAt.END);
                }
                int w = tv.getWidth();
                if (w > maxPx || tv.isLayoutRequested()) {
                    tv.measure(
                            View.MeasureSpec.makeMeasureSpec(maxPx, View.MeasureSpec.AT_MOST),
                            View.MeasureSpec.makeMeasureSpec(Math.max(tv.getHeight(), 1), View.MeasureSpec.UNSPECIFIED)
                    );
                    int mw = Math.min(maxPx, tv.getMeasuredWidth());
                    int mh = Math.max(tv.getHeight(), tv.getMeasuredHeight());
                    if (mw > 0 && mw != w) {
                        tv.layout(tv.getLeft(), tv.getTop(), tv.getLeft() + mw, tv.getTop() + mh);
                        target.groupW = mw;
                        target.groupH = mh;
                    }
                }
            }
        }
        return target.groupW * scale;
    }

    private static void placeTargetAt(
            ViewGroup controlsRoot,
            ActivityLayoutState state,
            ElementId id,
            ElementTarget target,
            float targetLeftInRoot,
            float targetCenterYInRoot,
            float scale,
            boolean attachProxy,
            int[] rootLoc,
            Resources res
    ) {
        final int count = Math.min(
                target.views.size(),
                Math.min(target.origBaseLeft.length, target.origBaseTop.length)
        );
        if (count == 0) return;

        int minLeft = Integer.MAX_VALUE;
        int minTop = Integer.MAX_VALUE;
        int maxBottom = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            minLeft = Math.min(minLeft, target.origBaseLeft[i]);
            minTop = Math.min(minTop, target.origBaseTop[i]);
            maxBottom = Math.max(maxBottom, target.origBaseTop[i] + target.views.get(i).getHeight());
        }
        float groupCenterY = (minTop + maxBottom) / 2f;
        float groupW = Math.max(1f, target.groupW);
        float groupTargetCenterX = targetLeftInRoot + (groupW * scale) / 2f;
        float groupOrigCenterX = minLeft + groupW / 2f;

        float groupShiftX = groupTargetCenterX - groupOrigCenterX;
        float groupShiftY = targetCenterYInRoot - groupCenterY;

        int minTouchPx = dpToPx(res, MIN_TOUCH_PROXY_DP);

        for (int i = 0; i < count; i++) {
            View v = target.views.get(i);
            saveViewStateIfNeeded(state, v);
            ensureAncestorsUnclipped(controlsRoot, v, state);

            // Preserve original alpha/visibility if previously hidden by layout toggle.
            SavedViewState saved = state.modifiedViews.get(v);
            if (saved != null && v.getVisibility() != saved.origVisibility) {
                v.setVisibility(saved.origVisibility);
            }
            if (v.getScaleX() != scale) v.setScaleX(scale);
            if (v.getScaleY() != scale) v.setScaleY(scale);

            float vShiftX = groupShiftX;
            if (count > 1 && scale != 1.0f) {
                float vw = v.getWidth();
                float relCenter = (target.origBaseLeft[i] + vw / 2f) - groupOrigCenterX;
                vShiftX += relCenter * (scale - 1.0f);
            }

            float desiredTx = (saved != null ? saved.origTx : 0f) + vShiftX;
            float desiredTy = (saved != null ? saved.origTy : 0f) + groupShiftY;
            if (Math.abs(v.getTranslationX() - desiredTx) > 0.5f) {
                v.setTranslationX(desiredTx);
            }
            if (Math.abs(v.getTranslationY() - desiredTy) > 0.5f) {
                v.setTranslationY(desiredTy);
            }

            if (attachProxy && v.isShown() && v.getAlpha() > 0.05f) {
                float vw = Math.max(1f, v.getWidth()) * scale;
                float vh = Math.max(1f, v.getHeight()) * scale;
                float visualCenterX = target.origBaseLeft[i] + v.getWidth() / 2f + desiredTx;
                float visualCenterY = target.origBaseTop[i] + v.getHeight() / 2f + desiredTy;

                float pw = Math.max(vw, minTouchPx);
                float ph = Math.max(vh, minTouchPx);
                int pLeft = Math.round(visualCenterX - pw / 2f);
                int pTop = Math.round(visualCenterY - ph / 2f);
                int pRight = Math.round(visualCenterX + pw / 2f);
                int pBottom = Math.round(visualCenterY + ph / 2f);

                assignTouchProxy(controlsRoot, state, v, pLeft, pTop, pRight, pBottom);
            }
        }
    }

    private static void applyHiddenElement(
            ActivityLayoutState state,
            ElementId id,
            ElementTarget target
    ) {
        for (int i = 0; i < target.views.size(); i++) {
            View v = target.views.get(i);
            if (v == null) continue;
            saveViewStateIfNeeded(state, v);
            if (id == ElementId.CHANNEL) {
                if (v.getVisibility() != View.GONE) {
                    v.setVisibility(View.GONE);
                }
            } else {
                // Keep view visibility intact so YouTube fade/PlayerOverlayButton sync never breaks,
                // while shifting completely offscreen with zero alpha.
                if (v.getAlpha() != 0f) {
                    v.setAlpha(0f);
                }
                if (v.getTranslationY() > HIDDEN_Y_OFFSET / 2f) {
                    v.setTranslationY(HIDDEN_Y_OFFSET);
                }
            }
        }
    }

    private static void restoreUnmovedTargetIfNeeded(ActivityLayoutState state, ElementTarget target) {
        for (int i = 0; i < target.views.size(); i++) {
            View v = target.views.get(i);
            SavedViewState saved = state.modifiedViews.remove(v);
            if (saved != null) {
                restoreSingleView(v, saved);
            }
        }
    }

    private static void computeTargetBaseMetrics(ElementTarget target, int[] rootLoc) {
        int minL = Integer.MAX_VALUE;
        int minT = Integer.MAX_VALUE;
        int maxR = Integer.MIN_VALUE;
        int maxB = Integer.MIN_VALUE;
        int[] vLoc = new int[2];

        final int n = target.views.size();
        target.ensureCapacity(n);
        for (int i = 0; i < n; i++) {
            View v = target.views.get(i);
            if (v == null || !v.isAttachedToWindow()) continue;
            v.getLocationInWindow(vLoc);
            // Subtract current translation & pivot offset to obtain the true un-transformed root-relative box.
            float sx = v.getScaleX() != 0f ? v.getScaleX() : 1f;
            float sy = v.getScaleY() != 0f ? v.getScaleY() : 1f;
            float centerWinX = vLoc[0] + (v.getWidth() * sx) / 2f - v.getTranslationX();
            float centerWinY = vLoc[1] + (v.getHeight() * sy) / 2f - v.getTranslationY();
            int baseLeft = Math.round(centerWinX - v.getWidth() / 2f - rootLoc[0]);
            int baseTop = Math.round(centerWinY - v.getHeight() / 2f - rootLoc[1]);
            target.origBaseLeft[i] = baseLeft;
            target.origBaseTop[i] = baseTop;
            minL = Math.min(minL, baseLeft);
            minT = Math.min(minT, baseTop);
            maxR = Math.max(maxR, baseLeft + v.getWidth());
            maxB = Math.max(maxB, baseTop + v.getHeight());
        }
        target.groupW = maxR > minL ? (maxR - minL) : 0;
        target.groupH = maxB > minT ? (maxB - minT) : 0;
    }

    private static void saveViewStateIfNeeded(ActivityLayoutState state, View v) {
        if (!state.modifiedViews.containsKey(v)) {
            state.modifiedViews.put(v, new SavedViewState(v));
        }
    }

    private static void ensureAncestorsUnclipped(
            ViewGroup controlsRoot,
            View child,
            ActivityLayoutState state
    ) {
        ViewParent cur = child.getParent();
        while (cur instanceof ViewGroup vg) {
            if (!state.modifiedClips.containsKey(vg)) {
                state.modifiedClips.put(vg, new SavedClipState(vg));
            }
            if (vg.getClipChildren()) {
                vg.setClipChildren(false);
            }
            if (vg.getClipToPadding()) {
                vg.setClipToPadding(false);
            }
            if (vg == controlsRoot) {
                break;
            }
            cur = vg.getParent();
        }
    }

    private static void restoreModifiedViews(ActivityLayoutState state) {
        hideUnusedProxies(state, 0);
        if (!state.layoutModified && state.modifiedViews.isEmpty() && state.modifiedClips.isEmpty()) {
            return;
        }
        for (Map.Entry<View, SavedViewState> entry : new ArrayList<>(state.modifiedViews.entrySet())) {
            View v = entry.getKey();
            SavedViewState s = entry.getValue();
            if (v != null && s != null) {
                restoreSingleView(v, s);
            }
        }
        state.modifiedViews.clear();

        for (Map.Entry<ViewGroup, SavedClipState> entry : new ArrayList<>(state.modifiedClips.entrySet())) {
            ViewGroup vg = entry.getKey();
            SavedClipState cs = entry.getValue();
            if (vg != null && cs != null) {
                vg.setClipChildren(cs.clipChildren);
                vg.setClipToPadding(cs.clipToPadding);
            }
        }
        state.modifiedClips.clear();
        state.layoutModified = false;
    }

    private static void restoreSingleView(View v, SavedViewState s) {
        v.setTranslationX(s.origTx);
        v.setTranslationY(s.origTy);
        v.setScaleX(s.origScaleX);
        v.setScaleY(s.origScaleY);
        v.setAlpha(s.origAlpha);
        if (v.getVisibility() != s.origVisibility) {
            v.setVisibility(s.origVisibility);
        }
        if (s.hasMaxWidth && v instanceof TextView tv) {
            tv.setMaxWidth(s.origMaxWidth);
            tv.setMaxLines(s.origMaxLines > 0 ? s.origMaxLines : Integer.MAX_VALUE);
            tv.setEllipsize(s.origEllipsize);
        }
    }

    // -------------------------------------------------------------------------
    // Touch-forwarding proxies inside controlsRoot
    // -------------------------------------------------------------------------

    private static void assignTouchProxy(
            ViewGroup controlsRoot,
            ActivityLayoutState state,
            View target,
            int left,
            int top,
            int right,
            int bottom
    ) {
        int idx = state.activeProxyCount++;
        TouchProxyView proxy;
        if (idx < state.proxyPool.size()) {
            proxy = state.proxyPool.get(idx);
        } else {
            proxy = new TouchProxyView(controlsRoot.getContext());
            state.proxyPool.add(proxy);
        }
        proxy.setTarget(target);
        if (proxy.getParent() != controlsRoot) {
            if (proxy.getParent() instanceof ViewGroup oldParent) {
                oldParent.removeView(proxy);
            }
            controlsRoot.addView(proxy, new ViewGroup.LayoutParams(
                    Math.max(1, right - left),
                    Math.max(1, bottom - top)
            ));
        }
        if (proxy.getVisibility() != View.VISIBLE) {
            proxy.setVisibility(View.VISIBLE);
        }
        int w = Math.max(1, right - left);
        int h = Math.max(1, bottom - top);
        if (proxy.getLeft() != left || proxy.getTop() != top
                || proxy.getWidth() != w || proxy.getHeight() != h) {
            proxy.measure(
                    View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
            );
            proxy.layout(left, top, left + w, top + h);
        }
        if (needsBringToFront(controlsRoot, proxy)) {
            proxy.bringToFront();
        }
    }

    private static boolean needsBringToFront(ViewGroup controlsRoot, View proxy) {
        for (int i = controlsRoot.getChildCount() - 1; i >= 0; i--) {
            View child = controlsRoot.getChildAt(i);
            if (child == proxy) {
                return false;
            }
            if (!(child instanceof TouchProxyView)) {
                return true;
            }
        }
        return true;
    }

    private static void hideUnusedProxies(ActivityLayoutState state, int fromIndex) {
        for (int i = fromIndex; i < state.proxyPool.size(); i++) {
            TouchProxyView proxy = state.proxyPool.get(i);
            proxy.setTarget(null);
            if (proxy.getVisibility() != View.GONE) {
                proxy.setVisibility(View.GONE);
            }
        }
    }

    @SuppressLint("ViewConstructor")
    private static final class TouchProxyView extends View {
        private WeakReference<View> targetRef = new WeakReference<>(null);
        private boolean dispatching;

        TouchProxyView(Context context) {
            super(context);
            setClickable(true);
            setFocusable(false);
            setBackgroundColor(0x00000000);
        }

        void setTarget(@Nullable View target) {
            this.targetRef = new WeakReference<>(target);
        }

        @Override
        @SuppressLint("ClickableViewAccessibility")
        public boolean onTouchEvent(MotionEvent event) {
            if (dispatching) {
                return false;
            }
            View target = targetRef.get();
            if (target == null || !target.isAttachedToWindow()
                    || target.getVisibility() != View.VISIBLE || target.getAlpha() < 0.05f) {
                return false;
            }
            int tw = target.getWidth();
            int th = target.getHeight();
            int pw = getWidth();
            int ph = getHeight();
            if (tw <= 0 || th <= 0 || pw <= 0 || ph <= 0) {
                return false;
            }

            MotionEvent copy = MotionEvent.obtain(event);
            float lx = Math.max(1f, Math.min(tw - 1f, event.getX() * (tw / (float) pw)));
            float ly = Math.max(1f, Math.min(th - 1f, event.getY() * (th / (float) ph)));
            copy.setLocation(lx, ly);

            dispatching = true;
            boolean handled;
            try {
                handled = target.dispatchTouchEvent(copy);
                if (!handled && event.getActionMasked() == MotionEvent.ACTION_UP) {
                    handled = target.performClick();
                }
            } finally {
                dispatching = false;
                copy.recycle();
            }
            return handled || event.getActionMasked() == MotionEvent.ACTION_DOWN;
        }
    }

    // -------------------------------------------------------------------------
    // Band anchor & safe inset helpers
    // -------------------------------------------------------------------------

    private static final class InsetsRect {
        int left;
        int top;
        int right;
        int bottom;
    }

    private static InsetsRect readSafeInsets(View decor) {
        InsetsRect out = new InsetsRect();
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets == null) return out;
        out.left = insets.getSystemWindowInsetLeft();
        out.top = insets.getSystemWindowInsetTop();
        out.right = insets.getSystemWindowInsetRight();
        out.bottom = insets.getSystemWindowInsetBottom();
        if (Build.VERSION.SDK_INT >= 28) {
            DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                out.left = Math.max(out.left, cutout.getSafeInsetLeft());
                out.top = Math.max(out.top, cutout.getSafeInsetTop());
                out.right = Math.max(out.right, cutout.getSafeInsetRight());
                out.bottom = Math.max(out.bottom, cutout.getSafeInsetBottom());
            }
        }
        return out;
    }

    @Nullable
    private static View findSeekbarView(
            ViewGroup controlsRoot,
            int cw,
            int ch,
            int[] rootLoc,
            Resources res
    ) {
        View v = findFirstShown(controlsRoot, idTimeBar, idTimeBarAlt, idScrubBar);
        if (v != null && v.getWidth() >= cw * 0.45f) {
            return v;
        }
        // Fallback: wide short bar in lower half of controlsRoot, checked via window-relative Y
        // because seekbars wrapped in a bottom sub-container often report local getTop() == 0.
        int maxBarH = dpToPx(res, 56);
        View found = findWideBarRecursive(controlsRoot, cw * 0.55f, maxBarH, ch * 0.45f, rootLoc, new int[2], 0);
        if (found == null) {
            logDebugOnce("seekbar_missing_" + cw + "x" + ch,
                    "Seekbar view not found in " + cw + "x" + ch + "; using static band fallback");
        }
        return found;
    }

    @Nullable
    private static View findWideBarRecursive(
            View view,
            float minW,
            int maxH,
            float minRelTop,
            int[] rootLoc,
            int[] vLoc,
            int depth
    ) {
        if (view == null || depth > 14 || view.getVisibility() != View.VISIBLE) return null;
        if (view.getWidth() >= minW && view.getHeight() > 0 && view.getHeight() <= maxH) {
            view.getLocationInWindow(vLoc);
            if ((vLoc[1] - rootLoc[1]) >= minRelTop) {
                return view;
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findWideBarRecursive(vg.getChildAt(i), minW, maxH, minRelTop, rootLoc, vLoc, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static float resolveTopBandCenterY(ActivityLayoutState state, int topInset, Resources res) {
        int[] rootLoc = new int[2];
        ViewGroup cr = state.controlsRootRef.get();
        if (cr != null) cr.getLocationInWindow(rootLoc);

        ElementId[] nativeTop = {ElementId.SETTINGS, ElementId.CAPTIONS, ElementId.COLLAPSE, ElementId.TITLE};
        for (int i = 0; i < nativeTop.length; i++) {
            ElementTarget t = state.resolved.get(nativeTop[i]);
            if (t != null && !t.views.isEmpty()) {
                View v = t.views.get(0);
                if (v.isShown() && v.getHeight() > 0) {
                    int[] vl = new int[2];
                    v.getLocationInWindow(vl);
                    float sy = v.getScaleY() != 0f ? v.getScaleY() : 1f;
                    float origTop = vl[1] + (v.getHeight() * sy) / 2f - v.getHeight() / 2f - v.getTranslationY() - rootLoc[1];
                    return Math.max(topInset + dpToPx(res, 20), origTop + v.getHeight() / 2f);
                }
            }
        }
        return topInset + dpToPx(res, TOP_ROW_OFFSET_DP);
    }

    private static float resolveAboveSeekbarCenterY(
            ActivityLayoutState state,
            @Nullable View seekbar,
            int controlsH,
            Resources res
    ) {
        if (seekbar != null && seekbar.isShown()) {
            ViewGroup cr = state.controlsRootRef.get();
            if (cr != null) {
                int[] rl = new int[2];
                int[] sl = new int[2];
                cr.getLocationInWindow(rl);
                seekbar.getLocationInWindow(sl);
                return (sl[1] - rl[1]) - dpToPx(res, SEEKBAR_ABOVE_OFFSET_DP);
            }
        }
        return controlsH - dpToPx(res, 84);
    }

    private static float resolveBottomBandCenterY(
            ActivityLayoutState state,
            @Nullable View seekbar,
            int bottomInset,
            int controlsH,
            Resources res
    ) {
        ViewGroup cr = state.controlsRootRef.get();
        int[] rootLoc = new int[2];
        if (cr != null) cr.getLocationInWindow(rootLoc);

        ElementId[] nativeBottom = {ElementId.FULLSCREEN, ElementId.ACTION_BAR, ElementId.MORE_VIDEOS};
        for (int i = 0; i < nativeBottom.length; i++) {
            ElementTarget t = state.resolved.get(nativeBottom[i]);
            if (t != null && !t.views.isEmpty()) {
                View v = t.views.get(0);
                if (v.isShown() && v.getHeight() > 0 && v.getTranslationY() > HIDDEN_Y_OFFSET / 2f) {
                    int[] vl = new int[2];
                    v.getLocationInWindow(vl);
                    float sy = v.getScaleY() != 0f ? v.getScaleY() : 1f;
                    float origTop = vl[1] + (v.getHeight() * sy) / 2f - v.getHeight() / 2f - v.getTranslationY() - rootLoc[1];
                    return Math.min(controlsH - bottomInset - dpToPx(res, 22), origTop + v.getHeight() / 2f);
                }
            }
        }
        if (seekbar != null && seekbar.isShown() && cr != null) {
            int[] sl = new int[2];
            seekbar.getLocationInWindow(sl);
            float sbBottom = (sl[1] - rootLoc[1]) + seekbar.getHeight();
            return Math.min(controlsH - bottomInset - dpToPx(res, 24), sbBottom + dpToPx(res, BOTTOM_ROW_OFFSET_DP));
        }
        return controlsH - bottomInset - dpToPx(res, 32);
    }

    private static float resolveCenterBandY(ActivityLayoutState state, float topY, float aboveY) {
        ViewGroup cr = state.controlsRootRef.get();
        ElementTarget pp = state.resolved.get(ElementId.PLAY_PAUSE);
        if (cr != null && pp != null && !pp.views.isEmpty()) {
            View v = pp.views.get(0);
            if (v.isShown() && v.getHeight() > 0 && v.getTranslationY() > HIDDEN_Y_OFFSET / 2f) {
                int[] rl = new int[2];
                int[] vl = new int[2];
                cr.getLocationInWindow(rl);
                v.getLocationInWindow(vl);
                float sy = v.getScaleY() != 0f ? v.getScaleY() : 1f;
                float origTop = vl[1] + (v.getHeight() * sy) / 2f - v.getHeight() / 2f - v.getTranslationY() - rl[1];
                return origTop + v.getHeight() / 2f;
            }
        }
        return (topY + aboveY) / 2f;
    }

    @Nullable
    private static View findByContentDescHint(
            View searchRoot,
            float boundX,
            float maxY,
            boolean rightOfBoundX,
            String... needles
    ) {
        return findByContentDescWithDepth(searchRoot, boundX, maxY, rightOfBoundX, 7, needles);
    }

    @Nullable
    private static View findByContentDescWithDepth(
            View searchRoot,
            float boundX,
            float maxY,
            boolean rightOfBoundX,
            int maxDepth,
            String... needles
    ) {
        int[] rootLoc = new int[2];
        searchRoot.getLocationInWindow(rootLoc);
        return findByContentDescRec(searchRoot, rootLoc, boundX, maxY, rightOfBoundX, 0, maxDepth, needles);
    }

    @Nullable
    private static View findByContentDescRec(
            View view,
            int[] rootLoc,
            float boundX,
            float maxY,
            boolean rightOfBoundX,
            int depth,
            int maxDepth,
            String[] needles
    ) {
        if (view == null || depth > maxDepth || view.getVisibility() != View.VISIBLE
                || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return null;
        }
        if (view instanceof TouchProxyView) {
            return null;
        }
        CharSequence cd = view.getContentDescription();
        if (cd != null && cd.length() > 0) {
            View clickableTarget = null;
            if (view.isClickable()) {
                clickableTarget = view;
            } else if (view.getParent() instanceof View vp && vp.isClickable()) {
                clickableTarget = vp;
            }
            if (clickableTarget != null) {
                String lower = cd.toString().toLowerCase(Locale.ROOT);
                for (int i = 0; i < needles.length; i++) {
                    if (lower.contains(needles[i])) {
                        int[] vLoc = new int[2];
                        clickableTarget.getLocationInWindow(vLoc);
                        float relX = vLoc[0] - rootLoc[0] + clickableTarget.getWidth() / 2f;
                        float relY = vLoc[1] - rootLoc[1] + clickableTarget.getHeight() / 2f;
                        boolean xOk = rightOfBoundX ? (relX >= boundX) : (boundX <= 0f || relX <= boundX);
                        if (xOk && relY <= maxY) {
                            return clickableTarget;
                        }
                    }
                }
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findByContentDescRec(
                        vg.getChildAt(i), rootLoc, boundX, maxY, rightOfBoundX, depth + 1, maxDepth, needles);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static String getIdName(View v) {
        int id = v.getId();
        if (id == View.NO_ID) return "NO_ID";
        try {
            return v.getResources().getResourceEntryName(id);
        } catch (Resources.NotFoundException ignored) {
            return "0x" + Integer.toHexString(id);
        }
    }

    private static String describeView(View v) {
        return v.getClass().getSimpleName() + "(" + getIdName(v)
                + " " + v.getLeft() + "," + v.getTop() + "-" + v.getRight() + "," + v.getBottom()
                + " a=" + String.format(Locale.US, "%.2f", v.getAlpha()) + ")";
    }

    private static String describeResolvedSummary(ActivityLayoutState state) {
        StringBuilder sb = new StringBuilder();
        for (ElementId id : ElementId.values()) {
            ElementTarget t = state.resolved.get(id);
            int n = t != null ? t.views.size() : 0;
            if (n > 0) {
                if (sb.length() > 0) sb.append(',');
                sb.append(id.code).append('=').append(n);
            }
        }
        return sb.length() == 0 ? "NONE" : sb.toString();
    }

    private static String dumpCompactTree(View v, int depth, int maxDepth) {
        StringBuilder sb = new StringBuilder();
        sb.append(describeView(v));
        if (depth < maxDepth && v instanceof ViewGroup vg) {
            int limit = Math.min(vg.getChildCount(), 12);
            sb.append('[');
            for (int i = 0; i < limit; i++) {
                View c = vg.getChildAt(i);
                if (c == null || c.getVisibility() == View.GONE || c instanceof TouchProxyView) continue;
                if (sb.charAt(sb.length() - 1) != '[') sb.append(',');
                sb.append(dumpCompactTree(c, depth + 1, maxDepth));
            }
            sb.append(']');
        }
        return sb.toString();
    }

    private static void collectTopLeftHeadingTexts(ViewGroup controlsRoot, List<TextView> out) {
        int[] rootLoc = new int[2];
        controlsRoot.getLocationInWindow(rootLoc);
        float maxX = controlsRoot.getWidth() * 0.65f;
        float maxY = controlsRoot.getHeight() * 0.28f;
        collectTopLeftTextRec(controlsRoot, rootLoc, maxX, maxY, 0, out);
    }

    private static void collectTopLeftTextRec(
            View view,
            int[] rootLoc,
            float maxX,
            float maxY,
            int depth,
            List<TextView> out
    ) {
        if (view == null || depth > 7 || view.getVisibility() != View.VISIBLE
                || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return;
        }
        if (view instanceof TouchProxyView) return;
        if (view instanceof TextView tv && tv.getText() != null && tv.getText().length() > 1) {
            int[] loc = new int[2];
            tv.getLocationInWindow(loc);
            float cx = loc[0] - rootLoc[0] + tv.getWidth() / 2f;
            float cy = loc[1] - rootLoc[1] + tv.getHeight() / 2f;
            if (cx <= maxX && cy <= maxY) {
                out.add(tv);
            }
            return;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTopLeftTextRec(vg.getChildAt(i), rootLoc, maxX, maxY, depth + 1, out);
            }
        }
    }

    private static int dpToPx(@Nullable Resources res, int dp) {
        if (res == null) return dp * 2;
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, res.getDisplayMetrics()));
    }
}
