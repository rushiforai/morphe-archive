package app.morphe.extension.youtube.patches.fullscreen;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutModel.ElementId;
import app.morphe.extension.youtube.patches.fullscreen.YouTubeFullscreenLayoutModel.Zone;

/**
 * Event-driven runtime layout engine for "Fullscreen player layout".
 *
 * Key design choices vs. the legacy pre-draw polling implementation:
 * - Reacts to native Morphe hooks (PlayerType, PlayerControlsVisibility, PlayerTopButtons) plus
 *   OnLayoutChangeListener on the active controlsRoot instead of polling/mutating layout every frame.
 * - Computes true untransformed base coordinates by walking getLeft()/getTop() up to controlsRoot,
 *   eliminating translation/scale/pivot drift across animations, video switches, and tablet insets.
 * - Never overrides YouTube's visibility state (except explicit user-hidden elements), stopping
 *   phantom buttons and fade-out snap-back flicker.
 * - Hosts touch-forwarding proxies inside a single dedicated FrameLayout attached to
 *   android.R.id.content using FrameLayout.LayoutParams so container passes never reset hit-boxes
 *   to (0, 0) and YouTube's ConstraintLayout/Litho hierarchy is never mutated.
 * - Performs zero background work and allocates zero observers/buffers when disabled.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class YouTubeFullscreenLayoutHelper {

    private static final float FULLSCREEN_WIDTH_THRESHOLD = 0.72f;
    private static final float FULLSCREEN_HEIGHT_THRESHOLD = 0.70f;
    private static final float MIN_VISIBLE_ALPHA = 0.08f;
    private static final float MIN_COMPACT_SCALE = 0.52f;
    private static final float TRANSFORM_EPSILON = 0.5f;
    private static final float SCALE_EPSILON = 0.005f;

    private static final int MIN_BAR_TARGET_DP = 40;
    private static final int MIN_TOUCH_PROXY_DP = 44;
    private static final int ACTION_CLUSTER_GAP_DP = 36;
    private static final int ROW_SIDE_PADDING_DP = 14;
    private static final int ZONE_SAFE_GAP_DP = 10;
    private static final int TOP_ROW_OFFSET_DP = 28;
    private static final int SEEKBAR_ABOVE_OFFSET_DP = 22;
    private static final int BOTTOM_ROW_OFFSET_DP = 28;
    private static final int MAX_MORPHE_TOP_DEPTH = 18;
    private static final int MAX_ROW_UNWRAP_DEPTH = 6;
    private static final int MAX_SEEKBAR_DEPTH = 16;
    private static final int MAX_TEXT_SCAN_DEPTH = 10;
    private static final int MAX_CONTENT_DESC_DEPTH = 10;
    private static final int MAX_STRUCTURAL_ROOT_DEPTH = 18;
    private static final int MIN_TITLE_WIDTH_DP = 64;
    private static final int MIN_CENTER_TEXT_WIDTH_DP = 80;
    private static final int SEEKBAR_MAX_HEIGHT_DP = 56;
    private static final int MIN_BOTTOM_BTN_DP = 24;
    private static final int MAX_BOTTOM_BTN_DP = 68;
    private static final int BOTTOM_BTN_ROW_TOLERANCE_DP = 18;
    private static final int TOUCH_PROXY_HOST_TAG_ID = 0x5F4D3346;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<Activity, ActivityLayoutState> STATES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile boolean patchIncluded;
    private static volatile boolean lifecycleRegistered;
    private static volatile WeakReference<Activity> activeActivityRef = new WeakReference<>(null);
    private static volatile YouTubeFullscreenLayoutModel activeModel = YouTubeFullscreenLayoutModel.load();
    private static volatile String lastPlayerTypeName = "";
    private static volatile boolean lastPlayerTypeFullscreen;
    private static volatile boolean hasNativePlayerType;
    private static volatile String lastControlsVisName = "";
    private static volatile boolean hasNativeControlsVis;
    private static volatile String lastDebugSignature = "";

    private static boolean reflectionChecked;
    @Nullable
    private static Method playerTypeGetCurrent;
    @Nullable
    private static Method controlsVisGetCurrent;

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
        final boolean origClickable;
        final boolean origLongClickable;
        final boolean hiddenByPatch;
        final boolean visibilityMutatedByPatch;
        final boolean hasMaxWidth;
        final int origMaxWidth;
        final int origMaxLines;
        @Nullable
        final TextUtils.TruncateAt origEllipsize;

        SavedViewState(View v, boolean hiddenByPatch, boolean visibilityMutated) {
            this.origTx = v.getTranslationX();
            this.origTy = v.getTranslationY();
            this.origScaleX = v.getScaleX();
            this.origScaleY = v.getScaleY();
            this.origAlpha = v.getAlpha();
            this.origVisibility = v.getVisibility();
            this.origClickable = v.isClickable();
            this.origLongClickable = v.isLongClickable();
            this.hiddenByPatch = hiddenByPatch;
            this.visibilityMutatedByPatch = visibilityMutated;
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

        SavedViewState(SavedViewState base, boolean hiddenByPatch, boolean visibilityMutated) {
            this.origTx = base.origTx;
            this.origTy = base.origTy;
            this.origScaleX = base.origScaleX;
            this.origScaleY = base.origScaleY;
            this.origAlpha = base.origAlpha;
            this.origVisibility = base.origVisibility;
            this.origClickable = base.origClickable;
            this.origLongClickable = base.origLongClickable;
            this.hiddenByPatch = hiddenByPatch;
            this.visibilityMutatedByPatch = base.visibilityMutatedByPatch || visibilityMutated;
            this.hasMaxWidth = base.hasMaxWidth;
            this.origMaxWidth = base.origMaxWidth;
            this.origMaxLines = base.origMaxLines;
            this.origEllipsize = base.origEllipsize;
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

    private static final class AppliedTransform {
        final float tx;
        final float ty;
        final float scale;
        final boolean isHidden;
        final boolean isChannelGone;

        AppliedTransform(float tx, float ty, float scale, boolean isHidden, boolean isChannelGone) {
            this.tx = tx;
            this.ty = ty;
            this.scale = scale;
            this.isHidden = isHidden;
            this.isChannelGone = isChannelGone;
        }
    }

    private static final class ElementTarget {
        final List<View> views = new ArrayList<>(4);
        int[] baseLeft = new int[8];
        int[] baseTop = new int[8];
        int[] baseW = new int[8];
        int[] baseH = new int[8];
        int groupW;
        int groupH;

        void ensureCapacity(int needed) {
            if (needed > baseLeft.length) {
                int newCap = Math.max(8, needed);
                baseLeft = new int[newCap];
                baseTop = new int[newCap];
                baseW = new int[newCap];
                baseH = new int[newCap];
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
        boolean fullscreenActive;
        boolean solvePending;
        int lastOrientation;
        int lastRootW;
        int lastRootH;

        WeakReference<View> decorRef = new WeakReference<>(null);
        WeakReference<ViewGroup> controlsRootRef = new WeakReference<>(null);
        WeakReference<FrameLayout> proxyHostRef = new WeakReference<>(null);
        @Nullable
        ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener;
        @Nullable
        ViewTreeObserver.OnPreDrawListener preDrawGuardListener;
        @Nullable
        View.OnLayoutChangeListener rootLayoutListener;

        final Map<ElementId, ElementTarget> resolved = new EnumMap<>(ElementId.class);
        final Map<View, SavedViewState> modifiedViews = new WeakHashMap<>();
        final Map<View, AppliedTransform> appliedTransforms = new WeakHashMap<>();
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

    private static void logOnce(String sig, String tag, String msg) {
        if (!sig.equals(lastDebugSignature)) {
            lastDebugSignature = sig;
            YouTubeFullscreenLayoutDiagnostics.record(tag, msg);
        }
    }

    // -------------------------------------------------------------------------
    // Patch entry points
    // -------------------------------------------------------------------------

    /**
     * Fallback 1-arg entry point hooked on MainActivity.onCreate(Bundle) when registerCount < 5.
     */
    public static void onFullscreenLayoutEnabled(@Nullable Activity activity) {
        onFullscreenLayoutEnabled(activity, YouTubeFullscreenLayoutDiagnostics.HOOK_MAIN_ON_CREATE);
    }

    /**
     * Primary entry point hooked at index 0 of YouTube's MainActivity.onCreate(Bundle).
     * Performs zero observer/buffer work when the feature toggle is off.
     */
    public static void onFullscreenLayoutEnabled(@Nullable Activity activity, int hookFlags) {
        try {
            patchIncluded = true;
            YouTubeFullscreenLayoutDiagnostics.setHookFlags(hookFlags);
            YouTubeAddonSettings.ensureRegisteredAndListening();
            if (activity == null) {
                return;
            }
            activeActivityRef = new WeakReference<>(activity);
            YouTubeFullscreenLayoutDiagnostics.setActivity(activity);
            activeModel = YouTubeFullscreenLayoutModel.load();
            ensureLifecycleCallbacks(activity);

            final boolean enabled = YouTubeAddonSettings.FULLSCREEN_LAYOUT_ENABLED.get();
            YouTubeFullscreenLayoutDiagnostics.setEnabled(enabled);
            if (!enabled) {
                return;
            }
            YouTubeFullscreenLayoutDiagnostics.record(
                    "INIT",
                    "MainActivity.onCreate hooks=0x" + Integer.toHexString(hookFlags)
                            + " customized=" + activeModel.countCustomizedItems()
            );
            ActivityLayoutState state = getOrCreateState(activity);
            state.resumed = true;
            attachDecorListenersIfNeeded(activity, state);
        } catch (Exception ex) {
            Logger.printException(() -> "onFullscreenLayoutEnabled failure", ex);
        }
    }

    /**
     * Native hook fired by Morphe's PlayerType.setCurrent(PlayerType).
     */
    public static void onPlayerTypeChanged(@Nullable Object playerType) {
        if (!isEnabled()) {
            return;
        }
        try {
            hasNativePlayerType = true;
            String name = playerType instanceof Enum<?> e ? e.name() : String.valueOf(playerType);
            boolean fs = name.contains("FULLSCREEN");
            if (playerType != null) {
                try {
                    Method m = playerType.getClass().getMethod("isMaximizedOrFullscreen");
                    if (Boolean.TRUE.equals(m.invoke(playerType)) && name.contains("FULLSCREEN")) {
                        fs = true;
                    }
                } catch (ReflectiveOperationException ignored) {
                }
            }
            lastPlayerTypeName = name;
            lastPlayerTypeFullscreen = fs;
            YouTubeFullscreenLayoutDiagnostics.setPlayerStateSummary(
                    "playerType=" + name + " fs=" + fs + " controlsVis=" + lastControlsVisName
            );
            YouTubeFullscreenLayoutDiagnostics.record("STATE", "PlayerType -> " + name + " (fs=" + fs + ")");
            scheduleActiveSolve("playerType:" + name);
        } catch (Exception ex) {
            Logger.printException(() -> "onPlayerTypeChanged failure", ex);
        }
    }

    /**
     * Native hook fired by Morphe's PlayerControlsVisibility.setFromString(String).
     */
    public static void onMorpheControlsVisibilityChanged() {
        if (!isEnabled()) {
            return;
        }
        try {
            hasNativeControlsVis = true;
            String visName = readMorpheControlsVisibilityName();
            if (!visName.equals(lastControlsVisName)) {
                lastControlsVisName = visName;
                YouTubeFullscreenLayoutDiagnostics.setPlayerStateSummary(
                        "playerType=" + lastPlayerTypeName + " fs=" + lastPlayerTypeFullscreen
                                + " controlsVis=" + visName
                );
                YouTubeFullscreenLayoutDiagnostics.record("VIS", "ControlsVisibility -> " + visName);
            }
            MAIN_HANDLER.post(() -> {
                Activity act = activeActivityRef.get();
                if (act == null || !isEnabled()) return;
                ActivityLayoutState st = getStateIfPresent(act);
                if (st == null || !st.resumed) return;
                if (isControlsHiddenByMorpheState()) {
                    setProxyHostVisible(st, false);
                } else {
                    solveActivityLayout(act, st, "controlsVis:" + visName);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onMorpheControlsVisibilityChanged failure", ex);
        }
    }

    /**
     * Native hook fired after Morphe's PlayerTopButtons.initialize(...).
     */
    public static void onMorpheOverlayUpdated() {
        if (!isEnabled()) {
            return;
        }
        try {
            YouTubeFullscreenLayoutDiagnostics.record("MORPHE", "PlayerTopButtons updated");
            scheduleActiveSolve("morpheTopButtons");
        } catch (Exception ex) {
            Logger.printException(() -> "onMorpheOverlayUpdated failure", ex);
        }
    }

    /**
     * Called live whenever the user edits layout zones, visibility, spacing, or master toggle.
     */
    public static void refreshFromSettings() {
        MAIN_HANDLER.post(() -> {
            try {
                lastDebugSignature = "";
                activeModel = YouTubeFullscreenLayoutModel.load();
                final boolean enabled = isEnabled();
                YouTubeFullscreenLayoutDiagnostics.setEnabled(enabled);
                if (!enabled) {
                    teardownAllActivities();
                    return;
                }
                Activity activity = activeActivityRef.get();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    ActivityLayoutState state = getOrCreateState(activity);
                    state.resumed = true;
                    attachDecorListenersIfNeeded(activity, state);
                    solveActivityLayout(activity, state, "settings");
                }
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeFullscreenLayoutHelper.refreshFromSettings failure", ex);
            }
        });
    }

    private static void scheduleActiveSolve(String reason) {
        Activity act = activeActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed() || !isEnabled()) {
            return;
        }
        ActivityLayoutState st = getStateIfPresent(act);
        if (st == null || !st.resumed || st.solvePending) {
            return;
        }
        st.solvePending = true;
        MAIN_HANDLER.post(() -> {
            st.solvePending = false;
            if (isEnabled() && st.resumed) {
                solveActivityLayout(act, st, reason);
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

    @Nullable
    private static ActivityLayoutState getStateIfPresent(Activity activity) {
        synchronized (STATES) {
            return STATES.get(activity);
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
                    YouTubeFullscreenLayoutDiagnostics.setActivity(act);
                    if (!isEnabled()) {
                        return;
                    }
                    ActivityLayoutState st = getOrCreateState(act);
                    st.resumed = true;
                    attachDecorListenersIfNeeded(act, st);
                    scheduleActiveSolve("resume");
                }

                @Override
                public void onActivityPaused(Activity act) {
                    ActivityLayoutState st = getStateIfPresent(act);
                    if (st != null) {
                        st.resumed = false;
                        setProxyHostVisible(st, false);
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
                        detachAndRestore(st);
                    }
                }
            });
        }
    }

    private static boolean isWatchHostActivity(Activity activity) {
        String name = activity.getClass().getName();
        return name.contains("WatchWhileActivity") || name.contains("MainActivity");
    }

    private static void ensureReflectionMethods() {
        if (reflectionChecked) {
            return;
        }
        reflectionChecked = true;
        try {
            Class<?> pt = Class.forName("app.morphe.extension.youtube.shared.PlayerType");
            playerTypeGetCurrent = pt.getMethod("getCurrent");
        } catch (ReflectiveOperationException ignored) {
        }
        try {
            Class<?> cv = Class.forName("app.morphe.extension.youtube.shared.PlayerControlsVisibility");
            controlsVisGetCurrent = cv.getMethod("getCurrent");
        } catch (ReflectiveOperationException ignored) {
        }
    }

    @Nullable
    private static Object readMorphePlayerType() {
        ensureReflectionMethods();
        if (playerTypeGetCurrent == null) {
            return null;
        }
        try {
            return playerTypeGetCurrent.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static String readMorpheControlsVisibilityName() {
        ensureReflectionMethods();
        if (controlsVisGetCurrent == null) {
            return "";
        }
        try {
            Object cur = controlsVisGetCurrent.invoke(null);
            return cur instanceof Enum<?> e ? e.name() : (cur != null ? cur.toString() : "");
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return "";
        }
    }

    private static boolean isControlsHiddenByMorpheState() {
        String vis = hasNativeControlsVis ? lastControlsVisName : readMorpheControlsVisibilityName();
        if (vis.isEmpty()) {
            return false;
        }
        return "HIDDEN".equalsIgnoreCase(vis);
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

            String summary = "overlayWrapper=" + hexId(idOverlayWrapper)
                    + " controlsOverlay=" + hexId(idControlsOverlayAlt)
                    + " controlsLayout=" + hexId(idControlsLayout)
                    + " playerOverlays=" + hexId(idPlayerOverlays)
                    + " heading=" + hexId(idVideoHeading)
                    + " title=" + hexId(idTitleView)
                    + " subtitle=" + hexId(idSubtitleView)
                    + " playPauseTouch=" + hexId(idPlayPauseTouch)
                    + " playPauseBtn=" + hexId(idPlayPauseBtn)
                    + " timeBar=" + hexId(idTimeBar)
                    + " quickActions=" + hexId(idQuickActionsContainer)
                    + " bottomUi=" + hexId(idQuickActionsAlt)
                    + " related=" + hexId(idRelatedVideos)
                    + " fsBtn=" + hexId(idFullscreenBtn)
                    + " overflow=" + hexId(idOverflowBtn);
            YouTubeFullscreenLayoutDiagnostics.setIdsSummary(summary);
            YouTubeFullscreenLayoutDiagnostics.record("IDS", summary);
        }
    }

    private static String hexId(int id) {
        return id == 0 ? "MISSING" : ("0x" + Integer.toHexString(id));
    }

    // -------------------------------------------------------------------------
    // Listener lifecycle (event-driven root tracking + light transform guard)
    // -------------------------------------------------------------------------

    private static void attachDecorListenersIfNeeded(Activity activity, ActivityLayoutState state) {
        resolveIdsOnce(activity);
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null) {
            return;
        }
        if (state.listenersAttached && state.decorRef.get() == decor) {
            return;
        }
        detachAllListeners(state);

        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        ViewTreeObserver.OnGlobalLayoutListener globalListener = () -> {
            Activity act = actRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed() || !isEnabled() || !state.resumed) {
                return;
            }
            try {
                onDecorGlobalLayout(act, state);
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeFullscreenLayoutHelper globalLayout failure", ex);
            }
        };

        // Lightweight transform-only guard: never calls measure/layout/bringToFront/setVisibility.
        ViewTreeObserver.OnPreDrawListener preDrawGuard = () -> {
            if (!state.fullscreenActive || !isEnabled() || !state.resumed || state.appliedTransforms.isEmpty()) {
                return true;
            }
            try {
                reapplyTransformGuard(state);
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeFullscreenLayoutHelper preDrawGuard failure", ex);
            }
            return true;
        };

        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnGlobalLayoutListener(globalListener);
            vto.addOnPreDrawListener(preDrawGuard);
            state.globalLayoutListener = globalListener;
            state.preDrawGuardListener = preDrawGuard;
            state.decorRef = new WeakReference<>(decor);
            state.listenersAttached = true;
        }
    }

    private static void onDecorGlobalLayout(Activity activity, ActivityLayoutState state) {
        View decor = state.decorRef.get();
        if (decor == null || !decor.isShown()) {
            return;
        }
        Configuration cfg = activity.getResources().getConfiguration();
        int orient = cfg != null ? cfg.orientation : 0;
        ViewGroup curRoot = state.controlsRootRef.get();
        boolean rootInvalid = curRoot == null
                || !curRoot.isAttachedToWindow()
                || !curRoot.isShown()
                || curRoot.getWidth() <= 0
                || curRoot.getHeight() <= 0;
        boolean geomChanged = curRoot != null
                && (curRoot.getWidth() != state.lastRootW
                || curRoot.getHeight() != state.lastRootH
                || orient != state.lastOrientation);

        if (rootInvalid || geomChanged) {
            solveActivityLayout(activity, state, rootInvalid ? "rootInvalid" : "geomChanged");
            return;
        }
        if (YouTubeFullscreenLayoutDiagnostics.isCaptureArmed() && state.fullscreenActive) {
            YouTubeFullscreenLayoutDiagnostics.captureTreeIfNeeded(curRoot, decor, true, "armedGlobal");
        }
    }

    private static void bindControlsRootListener(Activity activity, ActivityLayoutState state, ViewGroup root) {
        ViewGroup oldRoot = state.controlsRootRef.get();
        if (oldRoot == root && state.rootLayoutListener != null) {
            return;
        }
        if (oldRoot != null && state.rootLayoutListener != null) {
            oldRoot.removeOnLayoutChangeListener(state.rootLayoutListener);
        }
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or, ob) -> {
            Activity act = actRef.get();
            if (act == null || !isEnabled() || !state.resumed || state.solvePending) {
                return;
            }
            if (l != ol || t != ot || r != or || b != ob) {
                scheduleActiveSolve("rootLayoutChange");
            }
        };
        root.addOnLayoutChangeListener(listener);
        state.rootLayoutListener = listener;
        state.controlsRootRef = new WeakReference<>(root);
        YouTubeFullscreenLayoutDiagnostics.record("ROOT", "Bound controlsRoot=" + YouTubeFullscreenLayoutDiagnostics.describeView(root));
    }

    private static void detachAllListeners(ActivityLayoutState state) {
        View decor = state.decorRef.get();
        if (decor != null) {
            try {
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    if (state.globalLayoutListener != null) {
                        vto.removeOnGlobalLayoutListener(state.globalLayoutListener);
                    }
                    if (state.preDrawGuardListener != null) {
                        vto.removeOnPreDrawListener(state.preDrawGuardListener);
                    }
                }
            } catch (RuntimeException ignored) {
            }
        }
        ViewGroup root = state.controlsRootRef.get();
        if (root != null && state.rootLayoutListener != null) {
            root.removeOnLayoutChangeListener(state.rootLayoutListener);
        }
        state.decorRef = new WeakReference<>(null);
        state.globalLayoutListener = null;
        state.preDrawGuardListener = null;
        state.rootLayoutListener = null;
        state.listenersAttached = false;
    }

    private static void teardownAllActivities() {
        List<ActivityLayoutState> snapshot;
        synchronized (STATES) {
            snapshot = new ArrayList<>(STATES.values());
        }
        for (int i = 0; i < snapshot.size(); i++) {
            detachAndRestore(snapshot.get(i));
        }
    }

    private static void detachAndRestore(ActivityLayoutState state) {
        detachAllListeners(state);
        restoreModifiedViews(state);
        removeProxyHost(state);
        state.controlsRootRef = new WeakReference<>(null);
        state.fullscreenActive = false;
    }

    // -------------------------------------------------------------------------
    // Main event-driven solve pipeline
    // -------------------------------------------------------------------------

    private static void solveActivityLayout(Activity activity, ActivityLayoutState state, String reason) {
        if (!isEnabled() || !state.resumed) {
            state.fullscreenActive = false;
            restoreModifiedViews(state);
            setProxyHostVisible(state, false);
            return;
        }
        Window window = activity.getWindow();
        View decor = window != null ? window.getDecorView() : null;
        if (decor == null || !decor.isShown() || decor.getWidth() <= 0 || decor.getHeight() <= 0) {
            state.fullscreenActive = false;
            setProxyHostVisible(state, false);
            return;
        }

        ViewGroup controlsRoot = resolveControlsRoot(decor, state);
        if (controlsRoot == null || !controlsRoot.isShown()
                || controlsRoot.getWidth() <= 0 || controlsRoot.getHeight() <= 0) {
            if (state.fullscreenActive) {
                state.fullscreenActive = false;
                restoreModifiedViews(state);
                setProxyHostVisible(state, false);
            }
            logOnce("no_root_" + decor.getWidth() + "x" + decor.getHeight(), "ROOT",
                    "No controlsRoot found (reason=" + reason + " decor="
                            + decor.getWidth() + "x" + decor.getHeight() + ")");
            return;
        }

        bindControlsRootListener(activity, state, controlsRoot);
        state.lastRootW = controlsRoot.getWidth();
        state.lastRootH = controlsRoot.getHeight();
        Configuration cfg = activity.getResources().getConfiguration();
        state.lastOrientation = cfg != null ? cfg.orientation : 0;

        if (!isFullscreenPlayerActive(decor, controlsRoot)) {
            if (state.fullscreenActive) {
                state.fullscreenActive = false;
                restoreModifiedViews(state);
                setProxyHostVisible(state, false);
                YouTubeFullscreenLayoutDiagnostics.record("STATE", "Exited fullscreen (reason=" + reason + ")");
            }
            logOnce("not_fs_" + controlsRoot.getWidth() + "x" + controlsRoot.getHeight(), "SKIP",
                    "Not fullscreen root=" + YouTubeFullscreenLayoutDiagnostics.describeView(controlsRoot));
            return;
        }

        final boolean enteredFullscreen = !state.fullscreenActive;
        state.fullscreenActive = true;
        if (enteredFullscreen) {
            YouTubeFullscreenLayoutDiagnostics.record("STATE",
                    "Entered fullscreen root=" + YouTubeFullscreenLayoutDiagnostics.describeView(controlsRoot)
                            + " reason=" + reason);
        }

        YouTubeFullscreenLayoutModel model = activeModel;
        if (model.isDefaultLayout() && !YouTubeAddonSettings.FULLSCREEN_LAYOUT_HIDE_CHANNEL.get()) {
            restoreModifiedViews(state);
            setProxyHostVisible(state, false);
            YouTubeFullscreenLayoutDiagnostics.captureTreeIfNeeded(controlsRoot, decor, false, "defaultFs");
            logOnce("default_layout", "SKIP", "Layout is default & hideChannel=false");
            return;
        }

        resolveAllElements(controlsRoot, state);
        String resolvedSummary = describeResolvedSummary(state);
        YouTubeFullscreenLayoutDiagnostics.setResolvedSummary(resolvedSummary);

        // Capture exact view tree snapshot once on first fullscreen entry or whenever user arms capture.
        if (enteredFullscreen || YouTubeFullscreenLayoutDiagnostics.isCaptureArmed()) {
            YouTubeFullscreenLayoutDiagnostics.captureTreeIfNeeded(controlsRoot, decor, false, reason);
        }

        // Do NOT restore modified views when controls fade out — that caused snap-back flicker.
        // Only disable touch proxies while hidden so video taps toggle controls natively.
        if (isControlsHiddenByMorpheState() || !areAnyOverlayControlsVisible(state)) {
            setProxyHostVisible(state, false);
            logOnce("hud_hidden_" + resolvedSummary, "VIS",
                    "HUD hidden/faded; keeping transforms in place, proxies off. resolved=" + resolvedSummary);
            return;
        }

        logOnce("apply_" + resolvedSummary + "_" + controlsRoot.getWidth() + "x" + controlsRoot.getHeight(),
                "APPLY", "Applying layout reason=" + reason + " resolved=" + resolvedSummary);

        applyFullscreenLayout(activity, decor, controlsRoot, state, model);
    }

    private static boolean isFullscreenPlayerActive(View decor, ViewGroup controlsRoot) {
        if (!YouTubeAddonSettings.FULLSCREEN_LAYOUT_FULLSCREEN_ONLY.get()) {
            return true;
        }
        if (hasNativePlayerType && !lastPlayerTypeName.isEmpty()) {
            return lastPlayerTypeFullscreen;
        }
        Object pt = readMorphePlayerType();
        if (pt instanceof Enum<?> e) {
            String name = e.name();
            if (name.contains("FULLSCREEN")) {
                return true;
            }
            if (name.equals("NONE") || name.equals("MINIPLAYER") || name.equals("WATCH_WHILE_MINIMIZED")) {
                return false;
            }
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
        return findFirstShown(controlsRoot, idQuickActionsContainer, idRelatedVideos) != null;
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
                if (first.getAlpha() > MIN_VISIBLE_ALPHA) {
                    return true;
                }
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Deep, 21.49.x Phone & Tablet Overlay Discovery
    // -------------------------------------------------------------------------

    @Nullable
    private static ViewGroup resolveControlsRoot(View decor, ActivityLayoutState state) {
        ViewGroup cached = state.controlsRootRef.get();
        if (cached != null && cached.isAttachedToWindow() && cached.isShown()
                && cached.getWidth() > 0 && cached.getHeight() > 0) {
            // Re-verify cached root is still fullscreen-sized if FULLSCREEN_ONLY is enabled.
            if (!YouTubeAddonSettings.FULLSCREEN_LAYOUT_FULLSCREEN_ONLY.get()
                    || (cached.getWidth() >= decor.getWidth() * FULLSCREEN_WIDTH_THRESHOLD
                    && cached.getHeight() >= decor.getHeight() * FULLSCREEN_HEIGHT_THRESHOLD)) {
                return cached;
            }
        }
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
            for (int step = 0; step < 3; step++) {
                ViewParent p = best.getParent();
                if (!(p instanceof ViewGroup pg)) break;
                String pName = YouTubeFullscreenLayoutDiagnostics.getIdName(pg);
                if (pName.contains("overlay") || pName.contains("controls")) {
                    best = pg;
                } else {
                    break;
                }
            }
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
                idTimeBar, idTimeBarAlt, idOverflowBtn, idButtonGroupLayout,
                idQuickActionsContainer, idQuickActionsAlt);
        if (anchor == null) {
            anchor = findByClassPrefix(decor,
                    "app.morphe.extension.youtube.videoplayer.PlayerTopButtons", 0, MAX_STRUCTURAL_ROOT_DEPTH);
        }
        if (anchor == null) {
            anchor = findByContentDescWithDepth(decor, 0f, Float.MAX_VALUE, false, MAX_STRUCTURAL_ROOT_DEPTH,
                    "exit fullscreen", "pause video", "play video");
        }
        if (anchor == null) {
            return null;
        }
        int minW = Math.round(dw * FULLSCREEN_WIDTH_THRESHOLD);
        int minH = Math.round(dh * FULLSCREEN_HEIGHT_THRESHOLD);
        View cur = anchor;
        for (int hop = 0; hop < 10; hop++) {
            ViewParent p = cur.getParent();
            if (!(p instanceof ViewGroup parent)) {
                break;
            }
            if (parent == decor || parent.getId() == android.R.id.content) {
                break;
            }
            if (parent.getWidth() >= minW && parent.getHeight() >= minH) {
                return parent;
            }
            cur = parent;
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

        // Title & Channel
        resolveTitleAndChannel(controlsRoot, state);

        // Morphe Top Buttons row (deep scan for 21.49.x nested overlay wrappers)
        View morpheTop = findByClassPrefix(controlsRoot,
                "app.morphe.extension.youtube.videoplayer.PlayerTopButtons", 0, MAX_MORPHE_TOP_DEPTH);
        setSingleTarget(state, ElementId.MORPHE_TOP, morpheTop);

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

        // Center Transport Controls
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

        // Quick Actions (Action Bar) & More Videos
        resolveQuickActionsAndMoreVideos(controlsRoot, state);
    }

    private static void resolveTitleAndChannel(ViewGroup controlsRoot, ActivityLayoutState state) {
        View explicitTitle = findFirstShown(controlsRoot, idTitleView, idTitleAnchor);
        View explicitChannel = findFirstShown(controlsRoot, idSubtitleView, idChannelName, idSubtitleAlt, idCollapsedSubtitle);
        View heading = findFirstShown(controlsRoot, idVideoHeading);

        List<TextView> headingTexts = new ArrayList<>(4);
        if (heading != null) {
            collectVisibleTextViews(heading, headingTexts, 0);
        } else if (explicitTitle == null) {
            collectTopLeftHeadingTexts(controlsRoot, headingTexts);
        }

        if (explicitTitle != null && explicitTitle != heading) {
            setSingleTarget(state, ElementId.TITLE, explicitTitle);
        } else if (!headingTexts.isEmpty()) {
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

        ElementTarget titleTarget = state.resolved.get(ElementId.TITLE);
        View chosenTitle = (titleTarget != null && !titleTarget.views.isEmpty())
                ? titleTarget.views.get(0) : null;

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
        int minBtnPx = dpToPx(res, MIN_BOTTOM_BTN_DP);
        int maxBtnPx = dpToPx(res, MAX_BOTTOM_BTN_DP);
        int fsLeft = fsBtn.getLeft();
        int fsTop = fsBtn.getTop();
        int tolPx = dpToPx(res, BOTTOM_BTN_ROW_TOLERANCE_DP);

        ElementTarget target = state.resolved.get(ElementId.MORPHE_BOTTOM);
        if (target == null) return;

        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child == null || child == fsBtn || child.getVisibility() != View.VISIBLE) continue;
            if (child.getId() == TOUCH_PROXY_HOST_TAG_ID) continue;
            int id = child.getId();
            if (id != View.NO_ID && (id == idMuteBtn || id == idQuickActionsContainer
                    || id == idTimestampsContainer || id == idChapterContainer
                    || id == idTimeBar || id == idTimeBarAlt || id == idScrubBar
                    || id == idRelatedVideos)) {
                continue;
            }
            int w = child.getWidth();
            int h = child.getHeight();
            boolean isMorpheClass = child.getClass().getName().startsWith("app.morphe.");
            if (w >= minBtnPx && w <= maxBtnPx && h >= minBtnPx && h <= maxBtnPx
                    && Math.abs(child.getTop() - fsTop) <= tolPx
                    && child.getLeft() <= fsLeft
                    && (isMorpheClass || child instanceof ImageView || child instanceof TextView)) {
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

        ElementTarget ab = state.resolved.get(ElementId.ACTION_BAR);
        if (ab != null) {
            if (!actionCluster.isEmpty()) {
                ab.views.addAll(actionCluster);
            } else {
                ab.views.add(qaContainer);
            }
        }
        if (explicitRelated == null && !relatedCluster.isEmpty()) {
            ElementTarget mv = state.resolved.get(ElementId.MORE_VIDEOS);
            if (mv != null) {
                mv.views.addAll(relatedCluster);
            }
        }
    }

    @Nullable
    private static ViewGroup unwrapSingleChildRow(View root) {
        if (!(root instanceof ViewGroup cur)) return null;
        for (int depth = 0; depth < MAX_ROW_UNWRAP_DEPTH; depth++) {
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

    // -------------------------------------------------------------------------
    // Core 7-zone geometric solver (clean layout-pass coordinates)
    // -------------------------------------------------------------------------

    private static void applyFullscreenLayout(
            Activity activity,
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

        state.appliedTransforms.clear();
        state.activeProxyCount = 0;

        // Compute clean untransformed base boxes relative to controlsRoot from layout coordinates.
        for (ElementId id : ElementId.values()) {
            ElementTarget target = state.resolved.get(id);
            if (target == null || target.views.isEmpty()) continue;
            computeTargetBaseMetrics(controlsRoot, target);
        }

        View seekbar = findSeekbarView(controlsRoot, cw, ch, res);
        float topCenterY = resolveTopBandCenterY(state, controlsRoot, safeInsets.top, res);
        float aboveCenterY = resolveAboveSeekbarCenterY(controlsRoot, seekbar, ch, res);
        float bottomCenterY = resolveBottomBandCenterY(state, controlsRoot, seekbar, safeInsets.bottom, ch, res);
        float centerBandY = resolveCenterBandY(state, topCenterY, aboveCenterY);

        boolean compactBars = YouTubeAddonSettings.FULLSCREEN_LAYOUT_COMPACT_BAR_ICONS.get();

        float topRightW = measureZoneTotalWidth(state, model, Zone.TOP_RIGHT, gapPx, compactBars, res);
        float aboveRightW = measureZoneTotalWidth(state, model, Zone.ABOVE_RIGHT, gapPx, compactBars, res);
        float bottomRightW = measureZoneTotalWidth(state, model, Zone.BOTTOM_RIGHT, gapPx, compactBars, res);

        int safeGap = dpToPx(res, ZONE_SAFE_GAP_DP);
        float topLeftMaxRight = topRightW > 0 ? rightBound - topRightW - safeGap : rightBound;
        float aboveLeftMaxRight = aboveRightW > 0 ? rightBound - aboveRightW - safeGap : rightBound;
        float bottomLeftMaxRight = bottomRightW > 0 ? rightBound - bottomRightW - safeGap : rightBound;

        FrameLayout proxyHost = ensureProxyHost(activity, state);
        int hostOffsetX = 0;
        int hostOffsetY = 0;
        if (proxyHost != null) {
            int[] rootWin = new int[2];
            int[] hostWin = new int[2];
            controlsRoot.getLocationInWindow(rootWin);
            proxyHost.getLocationInWindow(hostWin);
            hostOffsetX = rootWin[0] - hostWin[0];
            hostOffsetY = rootWin[1] - hostWin[1];
        }

        layoutLeftZone(controlsRoot, proxyHost, state, model, Zone.TOP_LEFT,
                leftBound, topLeftMaxRight, topCenterY, gapPx, compactBars, hostOffsetX, hostOffsetY, res);
        layoutRightZone(controlsRoot, proxyHost, state, model, Zone.TOP_RIGHT,
                rightBound, leftBound, topCenterY, gapPx, compactBars, hostOffsetX, hostOffsetY, res);
        layoutCenterZone(controlsRoot, proxyHost, state, model,
                cw / 2f, centerBandY, gapPx, hostOffsetX, hostOffsetY, res);
        layoutLeftZone(controlsRoot, proxyHost, state, model, Zone.ABOVE_LEFT,
                leftBound, aboveLeftMaxRight, aboveCenterY, gapPx, compactBars, hostOffsetX, hostOffsetY, res);
        layoutRightZone(controlsRoot, proxyHost, state, model, Zone.ABOVE_RIGHT,
                rightBound, leftBound, aboveCenterY, gapPx, compactBars, hostOffsetX, hostOffsetY, res);
        layoutLeftZone(controlsRoot, proxyHost, state, model, Zone.BOTTOM_LEFT,
                leftBound, bottomLeftMaxRight, bottomCenterY, gapPx, compactBars, hostOffsetX, hostOffsetY, res);
        layoutRightZone(controlsRoot, proxyHost, state, model, Zone.BOTTOM_RIGHT,
                rightBound, leftBound, bottomCenterY, gapPx, compactBars, hostOffsetX, hostOffsetY, res);

        hideUnusedProxies(state, state.activeProxyCount);
        setProxyHostVisible(state, state.activeProxyCount > 0);
        state.layoutModified = true;
    }

    private static void reapplyTransformGuard(ActivityLayoutState state) {
        for (Map.Entry<View, AppliedTransform> entry : state.appliedTransforms.entrySet()) {
            View v = entry.getKey();
            AppliedTransform t = entry.getValue();
            if (v == null || !v.isAttachedToWindow()) {
                continue;
            }
            if (t.isChannelGone) {
                if (v.getVisibility() != View.GONE) {
                    v.setVisibility(View.GONE);
                }
                continue;
            }
            if (t.isHidden) {
                if (v.getAlpha() != 0f) {
                    v.setAlpha(0f);
                }
                continue;
            }
            // Transform-only enforcement: never touches visibility, alpha, measure, or layout.
            if (Math.abs(v.getTranslationX() - t.tx) > TRANSFORM_EPSILON) {
                v.setTranslationX(t.tx);
            }
            if (Math.abs(v.getTranslationY() - t.ty) > TRANSFORM_EPSILON) {
                v.setTranslationY(t.ty);
            }
            if (Math.abs(v.getScaleX() - t.scale) > SCALE_EPSILON) {
                v.setScaleX(t.scale);
            }
            if (Math.abs(v.getScaleY() - t.scale) > SCALE_EPSILON) {
                v.setScaleY(t.scale);
            }
        }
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
            @Nullable FrameLayout proxyHost,
            ActivityLayoutState state,
            YouTubeFullscreenLayoutModel model,
            Zone zone,
            float startX,
            float maxRightX,
            float bandCenterY,
            int gapPx,
            boolean compactBars,
            int hostOffsetX,
            int hostOffsetY,
            Resources res
    ) {
        List<ElementId> items = model.getZoneElements(zone);
        boolean zoneNeedsLayout = zoneHasAnyOverride(model, zone);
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
            float availW = Math.max(dpToPx(res, MIN_TITLE_WIDTH_DP), maxRightX - cursorX);
            float usedW = applyTextConstraintIfNeeded(state, id, target, scale, availW, zoneNeedsLayout);

            if (zoneNeedsLayout || id.defaultZone != zone) {
                placeTargetAt(controlsRoot, proxyHost, state, target, cursorX, bandCenterY,
                        scale, true, hostOffsetX, hostOffsetY, res);
            } else {
                restoreUnmovedTargetIfNeeded(state, target);
            }
            cursorX += usedW + gapPx;
        }
    }

    private static void layoutRightZone(
            ViewGroup controlsRoot,
            @Nullable FrameLayout proxyHost,
            ActivityLayoutState state,
            YouTubeFullscreenLayoutModel model,
            Zone zone,
            float rightEdgeX,
            float minLeftX,
            float bandCenterY,
            int gapPx,
            boolean compactBars,
            int hostOffsetX,
            int hostOffsetY,
            Resources res
    ) {
        List<ElementId> items = model.getZoneElements(zone);
        boolean zoneNeedsLayout = zoneHasAnyOverride(model, zone);
        float cursorRight = rightEdgeX;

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
            float availW = Math.max(dpToPx(res, MIN_TITLE_WIDTH_DP), cursorRight - minLeftX);
            float usedW = applyTextConstraintIfNeeded(state, id, target, scale, availW, zoneNeedsLayout);
            float targetLeft = cursorRight - usedW;

            if (zoneNeedsLayout || id.defaultZone != zone) {
                placeTargetAt(controlsRoot, proxyHost, state, target, targetLeft, bandCenterY,
                        scale, true, hostOffsetX, hostOffsetY, res);
            } else {
                restoreUnmovedTargetIfNeeded(state, target);
            }
            cursorRight = targetLeft - gapPx;
        }
    }

    private static void layoutCenterZone(
            ViewGroup controlsRoot,
            @Nullable FrameLayout proxyHost,
            ActivityLayoutState state,
            YouTubeFullscreenLayoutModel model,
            float centerX,
            float centerY,
            int gapPx,
            int hostOffsetX,
            int hostOffsetY,
            Resources res
    ) {
        List<ElementId> items = model.getZoneElements(Zone.CENTER);
        boolean zoneNeedsLayout = zoneHasAnyOverride(model, Zone.CENTER);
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

            float availW = Math.max(dpToPx(res, MIN_CENTER_TEXT_WIDTH_DP), controlsRoot.getWidth() * 0.70f);
            float usedW = applyTextConstraintIfNeeded(state, id, target, 1.0f, availW, zoneNeedsLayout);

            if (zoneNeedsLayout || id.defaultZone != Zone.CENTER) {
                placeTargetAt(controlsRoot, proxyHost, state, target, cursorX, centerY,
                        1.0f, true, hostOffsetX, hostOffsetY, res);
            } else {
                restoreUnmovedTargetIfNeeded(state, target);
            }
            cursorX += usedW + gapPx;
        }
    }

    private static boolean zoneHasAnyOverride(YouTubeFullscreenLayoutModel model, Zone zone) {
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
                saveViewStateIfNeeded(state, tv, false, false);
                int maxPx = Math.max(60, Math.round(availW / Math.max(0.5f, scale)));
                if (tv.getMaxWidth() != maxPx || tv.getMaxLines() != 1) {
                    tv.setMaxWidth(maxPx);
                    tv.setMaxLines(1);
                    tv.setEllipsize(TextUtils.TruncateAt.END);
                }
                return Math.min(target.groupW, maxPx) * scale;
            }
        }
        return target.groupW * scale;
    }

    private static void placeTargetAt(
            ViewGroup controlsRoot,
            @Nullable FrameLayout proxyHost,
            ActivityLayoutState state,
            ElementTarget target,
            float targetLeftInRoot,
            float targetCenterYInRoot,
            float scale,
            boolean attachProxy,
            int hostOffsetX,
            int hostOffsetY,
            Resources res
    ) {
        final int count = Math.min(target.views.size(), target.baseLeft.length);
        if (count == 0) return;

        int minLeft = Integer.MAX_VALUE;
        int minTop = Integer.MAX_VALUE;
        int maxBottom = Integer.MIN_VALUE;
        for (int i = 0; i < count; i++) {
            minLeft = Math.min(minLeft, target.baseLeft[i]);
            minTop = Math.min(minTop, target.baseTop[i]);
            maxBottom = Math.max(maxBottom, target.baseTop[i] + target.baseH[i]);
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
            if (v == null || !v.isAttachedToWindow()) continue;

            SavedViewState prevSaved = state.modifiedViews.get(v);
            if (prevSaved != null && prevSaved.hiddenByPatch) {
                // Element was un-hidden by user: restore original clickability/alpha/visibility once.
                restoreSingleView(v, prevSaved);
                state.modifiedViews.remove(v);
            }
            SavedViewState saved = saveViewStateIfNeeded(state, v, false, false);
            ensureAncestorsUnclipped(controlsRoot, v, state);

            // Never override YouTube's visibility here — only apply transforms.
            float vShiftX = groupShiftX;
            if (count > 1 && scale != 1.0f) {
                float relCenter = (target.baseLeft[i] + target.baseW[i] / 2f) - groupOrigCenterX;
                vShiftX += relCenter * (scale - 1.0f);
            }

            float desiredTx = saved.origTx + vShiftX;
            float desiredTy = saved.origTy + groupShiftY;

            if (Math.abs(v.getScaleX() - scale) > SCALE_EPSILON) {
                v.setScaleX(scale);
            }
            if (Math.abs(v.getScaleY() - scale) > SCALE_EPSILON) {
                v.setScaleY(scale);
            }
            if (Math.abs(v.getTranslationX() - desiredTx) > TRANSFORM_EPSILON) {
                v.setTranslationX(desiredTx);
            }
            if (Math.abs(v.getTranslationY() - desiredTy) > TRANSFORM_EPSILON) {
                v.setTranslationY(desiredTy);
            }

            state.appliedTransforms.put(v, new AppliedTransform(desiredTx, desiredTy, scale, false, false));

            if (attachProxy && proxyHost != null && v.isShown() && v.getAlpha() > MIN_VISIBLE_ALPHA) {
                float vw = Math.max(1f, target.baseW[i]) * scale;
                float vh = Math.max(1f, target.baseH[i]) * scale;
                float visualCenterX = target.baseLeft[i] + target.baseW[i] / 2f + desiredTx;
                float visualCenterY = target.baseTop[i] + target.baseH[i] / 2f + desiredTy;

                float pw = Math.max(vw, minTouchPx);
                float ph = Math.max(vh, minTouchPx);
                int pLeft = Math.round(visualCenterX - pw / 2f) + hostOffsetX;
                int pTop = Math.round(visualCenterY - ph / 2f) + hostOffsetY;
                int pWidth = Math.max(1, Math.round(pw));
                int pHeight = Math.max(1, Math.round(ph));

                assignTouchProxy(proxyHost, state, v, pLeft, pTop, pWidth, pHeight);
            }
        }
    }

    private static void applyHiddenElement(
            ActivityLayoutState state,
            ElementId id,
            ElementTarget target
    ) {
        final boolean isChannel = (id == ElementId.CHANNEL);
        for (int i = 0; i < target.views.size(); i++) {
            View v = target.views.get(i);
            if (v == null) continue;
            saveViewStateIfNeeded(state, v, true, isChannel);
            if (isChannel) {
                if (v.getVisibility() != View.GONE) {
                    v.setVisibility(View.GONE);
                }
                state.appliedTransforms.put(v, new AppliedTransform(0f, 0f, 1f, true, true));
            } else {
                // Keep view in layout without -12000f offscreen shift so coordinate math and fades stay clean.
                if (v.getAlpha() != 0f) {
                    v.setAlpha(0f);
                }
                if (v.isClickable()) {
                    v.setClickable(false);
                }
                if (v.isLongClickable()) {
                    v.setLongClickable(false);
                }
                state.appliedTransforms.put(v, new AppliedTransform(0f, 0f, 1f, true, false));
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

    // -------------------------------------------------------------------------
    // True layout-relative coordinate computation (immune to translations/scales)
    // -------------------------------------------------------------------------

    private static void computeTargetBaseMetrics(ViewGroup root, ElementTarget target) {
        int minL = Integer.MAX_VALUE;
        int minT = Integer.MAX_VALUE;
        int maxR = Integer.MIN_VALUE;
        int maxB = Integer.MIN_VALUE;
        int[] out = new int[4];

        final int n = target.views.size();
        target.ensureCapacity(n);
        for (int i = 0; i < n; i++) {
            View v = target.views.get(i);
            if (v == null || !v.isAttachedToWindow()) {
                target.baseLeft[i] = 0;
                target.baseTop[i] = 0;
                target.baseW[i] = 0;
                target.baseH[i] = 0;
                continue;
            }
            computeBaseRectInRoot(v, root, out);
            target.baseLeft[i] = out[0];
            target.baseTop[i] = out[1];
            target.baseW[i] = out[2];
            target.baseH[i] = out[3];
            minL = Math.min(minL, out[0]);
            minT = Math.min(minT, out[1]);
            maxR = Math.max(maxR, out[0] + out[2]);
            maxB = Math.max(maxB, out[1] + out[3]);
        }
        target.groupW = maxR > minL ? (maxR - minL) : 0;
        target.groupH = maxB > minT ? (maxB - minT) : 0;
    }

    private static void computeBaseRectInRoot(View view, ViewGroup root, int[] out) {
        int left = 0;
        int top = 0;
        View cur = view;
        boolean reachedRoot = false;
        while (cur != null) {
            if (cur == root) {
                reachedRoot = true;
                break;
            }
            left += cur.getLeft();
            top += cur.getTop();
            ViewParent p = cur.getParent();
            if (p instanceof View pv) {
                if (pv != root) {
                    left -= pv.getScrollX();
                    top -= pv.getScrollY();
                } else {
                    left -= pv.getScrollX();
                    top -= pv.getScrollY();
                    reachedRoot = true;
                    break;
                }
                cur = pv;
            } else {
                break;
            }
        }
        if (!reachedRoot) {
            int[] vl = new int[2];
            int[] rl = new int[2];
            view.getLocationInWindow(vl);
            root.getLocationInWindow(rl);
            left = Math.round(vl[0] - rl[0] - view.getTranslationX());
            top = Math.round(vl[1] - rl[1] - view.getTranslationY());
        }
        out[0] = left;
        out[1] = top;
        out[2] = view.getWidth();
        out[3] = view.getHeight();
    }

    private static SavedViewState saveViewStateIfNeeded(
            ActivityLayoutState state,
            View v,
            boolean hiddenByPatch,
            boolean visibilityMutated
    ) {
        SavedViewState existing = state.modifiedViews.get(v);
        if (existing != null) {
            if (hiddenByPatch && !existing.hiddenByPatch) {
                SavedViewState updated = new SavedViewState(existing, true, visibilityMutated);
                state.modifiedViews.put(v, updated);
                return updated;
            }
            if (visibilityMutated && !existing.visibilityMutatedByPatch) {
                SavedViewState updated = new SavedViewState(existing, existing.hiddenByPatch, true);
                state.modifiedViews.put(v, updated);
                return updated;
            }
            return existing;
        }
        SavedViewState created = new SavedViewState(v, hiddenByPatch, visibilityMutated);
        state.modifiedViews.put(v, created);
        return created;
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
        state.appliedTransforms.clear();
        hideUnusedProxies(state, 0);
        setProxyHostVisible(state, false);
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
        if (s.visibilityMutatedByPatch && v.getVisibility() != s.origVisibility) {
            v.setVisibility(s.origVisibility);
        }
        if (s.hiddenByPatch) {
            v.setClickable(s.origClickable);
            v.setLongClickable(s.origLongClickable);
        }
        if (s.hasMaxWidth && v instanceof TextView tv) {
            tv.setMaxWidth(s.origMaxWidth);
            tv.setMaxLines(s.origMaxLines > 0 ? s.origMaxLines : Integer.MAX_VALUE);
            tv.setEllipsize(s.origEllipsize);
        }
    }

    // -------------------------------------------------------------------------
    // Dedicated FrameLayout touch-proxy host inside android.R.id.content
    // -------------------------------------------------------------------------

    @Nullable
    private static FrameLayout ensureProxyHost(Activity activity, ActivityLayoutState state) {
        FrameLayout existing = state.proxyHostRef.get();
        if (existing != null && existing.isAttachedToWindow()) {
            return existing;
        }
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout contentFrame)) {
            return null;
        }
        FrameLayout host = new FrameLayout(activity);
        host.setId(TOUCH_PROXY_HOST_TAG_ID);
        host.setClickable(false);
        host.setFocusable(false);
        host.setClipChildren(false);
        host.setClipToPadding(false);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        contentFrame.addView(host, lp);
        state.proxyHostRef = new WeakReference<>(host);
        return host;
    }

    private static void setProxyHostVisible(ActivityLayoutState state, boolean visible) {
        FrameLayout host = state.proxyHostRef.get();
        if (host == null) return;
        int desired = visible ? View.VISIBLE : View.GONE;
        if (host.getVisibility() != desired) {
            host.setVisibility(desired);
        }
    }

    private static void removeProxyHost(ActivityLayoutState state) {
        FrameLayout host = state.proxyHostRef.get();
        if (host != null && host.getParent() instanceof ViewGroup parent) {
            parent.removeView(host);
        }
        state.proxyHostRef = new WeakReference<>(null);
        state.proxyPool.clear();
        state.activeProxyCount = 0;
    }

    private static void assignTouchProxy(
            FrameLayout proxyHost,
            ActivityLayoutState state,
            View target,
            int leftMargin,
            int topMargin,
            int width,
            int height
    ) {
        int idx = state.activeProxyCount++;
        TouchProxyView proxy;
        if (idx < state.proxyPool.size()) {
            proxy = state.proxyPool.get(idx);
        } else {
            proxy = new TouchProxyView(proxyHost.getContext(), state);
            state.proxyPool.add(proxy);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(width, height, Gravity.TOP | Gravity.LEFT);
            lp.leftMargin = leftMargin;
            lp.topMargin = topMargin;
            proxyHost.addView(proxy, lp);
        }
        proxy.setTarget(target);
        if (proxy.getParent() != proxyHost) {
            if (proxy.getParent() instanceof ViewGroup oldParent) {
                oldParent.removeView(proxy);
            }
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(width, height, Gravity.TOP | Gravity.LEFT);
            lp.leftMargin = leftMargin;
            lp.topMargin = topMargin;
            proxyHost.addView(proxy, lp);
        } else if (proxy.getLayoutParams() instanceof FrameLayout.LayoutParams lp) {
            if (lp.leftMargin != leftMargin || lp.topMargin != topMargin
                    || lp.width != width || lp.height != height) {
                lp.leftMargin = leftMargin;
                lp.topMargin = topMargin;
                lp.width = width;
                lp.height = height;
                proxy.setLayoutParams(lp);
            }
        }
        if (proxy.getVisibility() != View.VISIBLE) {
            proxy.setVisibility(View.VISIBLE);
        }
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
        private final ActivityLayoutState ownerState;
        private WeakReference<View> targetRef = new WeakReference<>(null);
        private boolean dispatching;

        TouchProxyView(Context context, ActivityLayoutState ownerState) {
            super(context);
            this.ownerState = ownerState;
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
            if (dispatching || !ownerState.fullscreenActive || isControlsHiddenByMorpheState()) {
                return false;
            }
            View target = targetRef.get();
            if (target == null || !target.isAttachedToWindow() || !target.isShown()
                    || target.getAlpha() <= MIN_VISIBLE_ALPHA) {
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
            return handled;
        }
    }

    // -------------------------------------------------------------------------
    // Band anchors & safe insets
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
    private static View findSeekbarView(ViewGroup controlsRoot, int cw, int ch, Resources res) {
        View v = findFirstShown(controlsRoot, idTimeBar, idTimeBarAlt, idScrubBar);
        if (v != null && v.getWidth() >= cw * 0.45f) {
            return v;
        }
        int maxBarH = dpToPx(res, SEEKBAR_MAX_HEIGHT_DP);
        return findWideBarRecursive(controlsRoot, controlsRoot, cw * 0.55f, maxBarH, ch * 0.45f, new int[4], 0);
    }

    @Nullable
    private static View findWideBarRecursive(
            ViewGroup root,
            View view,
            float minW,
            int maxH,
            float minRelTop,
            int[] rectOut,
            int depth
    ) {
        if (view == null || depth > MAX_SEEKBAR_DEPTH || view.getVisibility() != View.VISIBLE) return null;
        if (view.getWidth() >= minW && view.getHeight() > 0 && view.getHeight() <= maxH) {
            computeBaseRectInRoot(view, root, rectOut);
            if (rectOut[1] >= minRelTop) {
                return view;
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findWideBarRecursive(root, vg.getChildAt(i), minW, maxH, minRelTop, rectOut, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static float resolveTopBandCenterY(
            ActivityLayoutState state,
            ViewGroup root,
            int topInset,
            Resources res
    ) {
        ElementId[] nativeTop = {ElementId.SETTINGS, ElementId.CAPTIONS, ElementId.COLLAPSE, ElementId.TITLE};
        for (int i = 0; i < nativeTop.length; i++) {
            ElementTarget t = state.resolved.get(nativeTop[i]);
            if (t != null && !t.views.isEmpty() && t.baseH[0] > 0) {
                return Math.max(topInset + dpToPx(res, 20), t.baseTop[0] + t.baseH[0] / 2f);
            }
        }
        return topInset + dpToPx(res, TOP_ROW_OFFSET_DP);
    }

    private static float resolveAboveSeekbarCenterY(
            ViewGroup root,
            @Nullable View seekbar,
            int controlsH,
            Resources res
    ) {
        if (seekbar != null && seekbar.isShown()) {
            int[] rect = new int[4];
            computeBaseRectInRoot(seekbar, root, rect);
            return rect[1] - dpToPx(res, SEEKBAR_ABOVE_OFFSET_DP);
        }
        return controlsH - dpToPx(res, 84);
    }

    private static float resolveBottomBandCenterY(
            ActivityLayoutState state,
            ViewGroup root,
            @Nullable View seekbar,
            int bottomInset,
            int controlsH,
            Resources res
    ) {
        ElementId[] nativeBottom = {ElementId.FULLSCREEN, ElementId.ACTION_BAR, ElementId.MORE_VIDEOS};
        for (int i = 0; i < nativeBottom.length; i++) {
            ElementTarget t = state.resolved.get(nativeBottom[i]);
            if (t != null && !t.views.isEmpty() && t.baseH[0] > 0) {
                return Math.min(controlsH - bottomInset - dpToPx(res, 22), t.baseTop[0] + t.baseH[0] / 2f);
            }
        }
        if (seekbar != null && seekbar.isShown()) {
            int[] rect = new int[4];
            computeBaseRectInRoot(seekbar, root, rect);
            return Math.min(controlsH - bottomInset - dpToPx(res, 24),
                    rect[1] + rect[3] + dpToPx(res, BOTTOM_ROW_OFFSET_DP));
        }
        return controlsH - bottomInset - dpToPx(res, 32);
    }

    private static float resolveCenterBandY(ActivityLayoutState state, float topY, float aboveY) {
        ElementTarget pp = state.resolved.get(ElementId.PLAY_PAUSE);
        if (pp != null && !pp.views.isEmpty() && pp.baseH[0] > 0) {
            return pp.baseTop[0] + pp.baseH[0] / 2f;
        }
        return (topY + aboveY) / 2f;
    }

    // -------------------------------------------------------------------------
    // Generic tree-search helpers
    // -------------------------------------------------------------------------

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

    private static void collectVisibleTextViews(View root, List<TextView> out, int depth) {
        if (root == null || depth > MAX_TEXT_SCAN_DEPTH || root.getVisibility() != View.VISIBLE) return;
        if (root instanceof TextView tv && tv.getWidth() > 0 && tv.getHeight() > 0) {
            out.add(tv);
            return;
        }
        if (root instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectVisibleTextViews(vg.getChildAt(i), out, depth + 1);
            }
        }
    }

    private static void collectTopLeftHeadingTexts(ViewGroup controlsRoot, List<TextView> out) {
        float maxX = controlsRoot.getWidth() * 0.65f;
        float maxY = controlsRoot.getHeight() * 0.28f;
        collectTopLeftTextRec(controlsRoot, controlsRoot, maxX, maxY, new int[4], 0, out);
    }

    private static void collectTopLeftTextRec(
            ViewGroup root,
            View view,
            float maxX,
            float maxY,
            int[] rectOut,
            int depth,
            List<TextView> out
    ) {
        if (view == null || depth > MAX_TEXT_SCAN_DEPTH || view.getVisibility() != View.VISIBLE
                || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return;
        }
        if (view instanceof TextView tv && tv.getText() != null && tv.getText().length() > 1) {
            computeBaseRectInRoot(tv, root, rectOut);
            float cx = rectOut[0] + rectOut[2] / 2f;
            float cy = rectOut[1] + rectOut[3] / 2f;
            if (cx <= maxX && cy <= maxY) {
                out.add(tv);
            }
            return;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectTopLeftTextRec(root, vg.getChildAt(i), maxX, maxY, rectOut, depth + 1, out);
            }
        }
    }

    @Nullable
    private static View findByContentDescHint(
            View searchRoot,
            float boundX,
            float maxY,
            boolean rightOfBoundX,
            String... needles
    ) {
        return findByContentDescWithDepth(searchRoot, boundX, maxY, rightOfBoundX, MAX_CONTENT_DESC_DEPTH, needles);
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

    private static int dpToPx(@Nullable Resources res, int dp) {
        if (res == null) return dp * 2;
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, res.getDisplayMetrics()));
    }
}
