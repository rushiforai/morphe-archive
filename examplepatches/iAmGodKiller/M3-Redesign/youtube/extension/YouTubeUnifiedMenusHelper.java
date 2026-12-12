package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Layout;
import android.text.TextUtils;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.Dim;

/**
 * Unified menus for YouTube:
 * Injects player settings (Add to Morphe queue, Video effect, Quality, Playback speed,
 * Captions, Lock screen, On-the-go) and flattened 'More' options (Loop video, Ambient mode,
 * Stable volume, Sleep timer) directly into YouTube's preexisting watch action-bar three-dot
 * bottom sheet at 0ms using YouTube's own native row layout.
 *
 * Design rules:
 * - Zero custom fake bottom sheet dialogs.
 * - Zero background dialog harvesting / cloaking / reopening when opening the three-dot menu.
 * - Instant 0ms injection on attach, matching official Morphe's FlyoutUtils approach.
 */
@SuppressWarnings("unused")
public final class YouTubeUnifiedMenusHelper {

    /**
     * Added directly to YouTube's obfuscated BottomSheetBehavior by YouTubeUnifiedMenusPatch.
     */
    public interface PatchBottomSheetBehavior {
        void patch_setState(int state);
        void patch_setPeekHeight(int peekHeight, boolean animate);
        void patch_setSkipCollapsed(boolean skipCollapsed);
    }

    private static final Set<View> injectedFlyoutRoots =
            Collections.newSetFromMap(new WeakHashMap<>());

    private static final int MENU_NONE = 0;
    private static final int MENU_WATCH_OVERFLOW = 1;
    private static final int MENU_PLAYER_SETTINGS = 2;

    // On-demand native item IDs (used only if a native YouTube action hasn't been cached yet).
    private static final String ACTION_CAPTIONS = "captions";
    private static final String ACTION_LOCK_SCREEN = "lock_screen";
    private static final String ACTION_LOOP_VIDEO = "loop_video";
    private static final String ACTION_AMBIENT_MODE = "ambient_mode";
    private static final String ACTION_STABLE_VOLUME = "stable_volume";
    private static final String ACTION_SLEEP_TIMER = "sleep_timer";
    private static final String ACTION_QUALITY = "quality";
    private static final String ACTION_PLAYBACK_SPEED = "playback_speed";
    private static final String ACTION_MORE = "more";

    // Language-independent YouTube 21.x Elements protobuf tokens (verified against Morphe).
    private static final byte[] TOKEN_QUALITY =
            "quick_quality_sheet_content".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] TOKEN_SPEED =
            "playback_rate_selector_menu_sheet".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] TOKEN_CAPTIONS =
            "captions_sheet_content".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] TOKEN_LOCK_SCREEN =
            "bG9ja19tb2RlX3N0YXRlX2VudGl0eV9rZXkg".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] TOKEN_SLEEP_TIMER =
            "sleep_timer_sheet_content".getBytes(StandardCharsets.US_ASCII);
    // Field 469660771 wire type 2 (Additional settings / More submenu command in 21.x).
    private static final byte[] TAG_MORE_SETTINGS = new byte[]{
            (byte) 0x9A, (byte) 0xC6, (byte) 0xCE, (byte) 0xFF, 0x0D
    };
    // Field 456628506 wire type 2 (Ambient mode toggle command in 21.x).
    private static final byte[] TAG_AMBIENT_MODE = new byte[]{
            (byte) 0xD2, (byte) 0x91, (byte) 0xF3, (byte) 0xCD, 0x0D
    };
    // Field 449823757 wire type 2 (Stable volume toggle command in 21.x).
    private static final byte[] TAG_STABLE_VOLUME = new byte[]{
            (byte) 0xEA, (byte) 0xC0, (byte) 0xF8, (byte) 0xB3, 0x0D
    };

    private static final String[] OVERFLOW_BUTTON_ID_NAMES = {
            "player_overflow_button",
            "settings_button",
            "player_settings_button",
            "overflow_button"
    };

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final DecimalFormat SPEED_FORMAT =
            new DecimalFormat("0.0#", DecimalFormatSymbols.getInstance(Locale.US));

    private static final long COLD_TRIGGER_TIMEOUT_MS = 1100L;
    private static final long COLD_POLL_INTERVAL_MS = 35L;
    private static final long WATCH_ACTION_TAP_WINDOW_MS = 1800L;

    private static final String STATE_PREFS_NAME = "morphe_yt_unified_menus_state";
    private static final String PREF_KEY_AMBIENT_MODE = "ambient_mode";
    private static final String PREF_KEY_STABLE_VOLUME = "stable_volume";

    // Mirrored toggle states for YouTube 'More' toggles, persisted across app restarts where YouTube persists them.
    private static volatile Boolean cachedLoopVideoState = null;
    private static volatile Boolean cachedAmbientModeState = null;
    private static volatile Boolean cachedStableVolumeState = null;
    @Nullable
    private static volatile String cachedSleepTimerLabel = null;

    private static volatile boolean patchEnabled = false;
    private static volatile boolean lifecycleRegistered = false;
    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<View> playerGearButtonRef = new WeakReference<>(null);
    private static volatile long lastTouchBelowPlayerMs = 0L;

    private static final WeakHashMap<View, Boolean> hookedGearButtons = new WeakHashMap<>();

    // Passively cached stateless YouTube ElementsTapHandler instances keyed by ACTION_* for current video.
    @NonNull
    private static volatile String cachedHandlersVideoId = "";
    private static final Map<String, Object> cachedTapHandlers =
            Collections.synchronizedMap(new HashMap<>());
    private static final Map<String, Object> cachedCommands =
            Collections.synchronizedMap(new HashMap<>());
    private static volatile WeakReference<Object> cachedCommandRouterRef = new WeakReference<>(null);
    private static volatile Method cachedRouterExecuteMethod = null;

    // Reflection caches for ElementsTapHandler.
    private static volatile Class<?> cachedTapHandlerClass = null;
    private static volatile Method cachedTapInvokeMethod = null;
    private static volatile Field cachedCommandHolderField = null;
    private static volatile Method cachedCommandHolderGetter = null;
    private static volatile boolean cachedCommandFieldIsDirect = false;
    private static volatile Method cachedProtoToByteArrayMethod = null;

    // Active unified menu dialog, live inline switches, and toggle-guard window.
    private static volatile WeakReference<Dialog> activeUnifiedDialogRef = new WeakReference<>(null);
    private static final Map<String, WeakReference<Switch>> activeToggleSwitches =
            Collections.synchronizedMap(new HashMap<>());
    private static volatile long keepUnifiedMenuOpenUntilMs = 0L;

    // Lightweight single-item cold-trigger state (ONLY active when user clicks a cold item).
    @Nullable
    private static volatile String pendingColdAction = null;
    private static volatile boolean pendingColdNeedsMore = false;
    private static volatile boolean pendingColdMoreTriggered = false;
    private static volatile boolean pendingColdKeepUnifiedOpen = false;
    @Nullable
    private static volatile Boolean pendingColdDesiredState = null;
    private static volatile WeakReference<Dialog> coldTempDialogRef = new WeakReference<>(null);
    private static final List<WeakReference<Dialog>> coldTempDialogs =
            Collections.synchronizedList(new ArrayList<>());
    private static volatile WeakReference<PopupWindow> coldTempPopupRef = new WeakReference<>(null);
    @Nullable
    private static Runnable coldTimeoutRunnable = null;
    @Nullable
    private static Runnable coldPollRunnable = null;
    @Nullable
    private static Runnable coldFinishRunnable = null;
    private static volatile boolean coldActionDispatched = false;

    private YouTubeUnifiedMenusHelper() {
    }

    // =========================================================================
    // Patch entry points (called from YouTubeUnifiedMenusPatch.kt)
    // =========================================================================

    public static void onUnifiedMenusPatchEnabled(@Nullable Activity activity) {
        try {
            patchEnabled = true;
            if (activity == null) {
                return;
            }
            currentActivityRef = new WeakReference<>(activity);
            hydratePersistedToggleStates(activity);
            registerLifecycleOnce(activity);
            installWatchTouchObserver(activity);
            MAIN_HANDLER.post(YouTubeUnifiedMenusHelper::syncPortraitGearButtonVisibility);
            Logger.printDebug(() -> "UnifiedMenus enabled=" + YouTubeAddonSettings.UNIFIED_MENUS_ENABLED.get()
                    + " order=" + YouTubeAddonSettings.UNIFIED_MENUS_SECTION_ORDER.get()
                    + " includePlayer=" + YouTubeAddonSettings.UNIFIED_MENUS_INCLUDE_PLAYER.get()
                    + " flattenMore=" + YouTubeAddonSettings.UNIFIED_MENUS_FLATTEN_MORE.get()
                    + " unifyGear=" + YouTubeAddonSettings.UNIFIED_MENUS_UNIFY_PLAYER_GEAR.get());
        } catch (Exception ex) {
            Logger.printException(() -> "onUnifiedMenusPatchEnabled failure", ex);
        }
    }

    public static void refreshFromSettings() {
        MAIN_HANDLER.post(() -> {
            clearColdTriggerState();
            syncPortraitGearButtonVisibility();
        });
    }

    private static boolean isActive() {
        return patchEnabled && YouTubeAddonSettings.UNIFIED_MENUS_ENABLED.get();
    }

    /**
     * Hooked right before every return-object in BaseBottomSheetDialogFragment.onCreateDialog(Bundle).
     * Never cloaks, delays, or hijacks dialogs on normal open - simply attaches an attach listener
     * to inject native rows in place at 0ms when the watch three-dot sheet is shown.
     */
    public static void onBottomSheetDialogCreated(@Nullable Dialog dialog) {
        if (!isActive() || dialog == null) {
            return;
        }
        try {
            if (YouTubeSleepTimerHelper.isAutomationActive()) {
                return;
            }

            // If we are running a single-item cold trigger (only after the user tapped a cold row),
            // track & cloak this temporary dialog and poll its rows so both Elements and native
            // RecyclerView/ListView menus (Gear -> More -> target) work reliably.
            if (pendingColdAction != null) {
                Logger.printDebug(() -> "UnifiedMenus cold dialog created cls=" + dialog.getClass().getName()
                        + " pending=" + pendingColdAction
                        + " needsMore=" + pendingColdNeedsMore
                        + " moreTriggered=" + pendingColdMoreTriggered);
                coldTempDialogRef = new WeakReference<>(dialog);
                coldTempDialogs.add(new WeakReference<>(dialog));
                cloakTemporaryColdDialog(dialog);
                scheduleColdSheetPoll(dialog);
                return;
            }
            Logger.printDebug(() -> "UnifiedMenus dialog created cls=" + dialog.getClass().getName());

            Window window = dialog.getWindow();
            if (window == null) {
                return;
            }
            View decorView = window.getDecorView();
            decorView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(@NonNull View view) {
                    view.post(() -> tryInjectIntoFlyout(dialog, null, view, 0));
                }

                @Override
                public void onViewDetachedFromWindow(@NonNull View view) {
                    view.removeOnAttachStateChangeListener(this);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onBottomSheetDialogCreated failure", ex);
        }
    }

    /**
     * Hooked at index 0 of YouTube's BaseBottomSheetDialogFragment close method.
     * Prevents YouTube from auto-collapsing our unified menu right after an inline toggle
     * (Loop video, Ambient mode, Stable volume) is tapped.
     */
    public static boolean shouldAllowBottomSheetClose(@Nullable Object fragment) {
        if (!isActive() || fragment == null) {
            return true;
        }
        try {
            if (SystemClock.uptimeMillis() >= keepUnifiedMenuOpenUntilMs) {
                return true;
            }
            Dialog unifiedDialog = activeUnifiedDialogRef.get();
            if (unifiedDialog == null || !unifiedDialog.isShowing()) {
                return true;
            }
            boolean owns = fragmentOwnsDialog(fragment, unifiedDialog);
            Logger.printDebug(() -> "UnifiedMenus closeCheck frag=" + fragment.getClass().getName()
                    + " ownsUnified=" + owns
                    + " remMs=" + (keepUnifiedMenuOpenUntilMs - SystemClock.uptimeMillis()));
            return !owns;
        } catch (Exception ex) {
            Logger.printException(() -> "shouldAllowBottomSheetClose failure", ex);
            return true;
        }
    }

    /**
     * Hooked right before PopupWindow.setOnDismissListener(...) for landscape / tablet flyouts.
     */
    public static void onPopupWindowFlyoutCreated(@Nullable PopupWindow popupWindow) {
        if (!isActive() || popupWindow == null) {
            return;
        }
        try {
            if (YouTubeSleepTimerHelper.isAutomationActive()) {
                return;
            }
            if (pendingColdAction != null) {
                coldTempPopupRef = new WeakReference<>(popupWindow);
                return;
            }
            if (!YouTubeAddonSettings.UNIFIED_MENUS_UNIFY_PLAYER_GEAR.get()
                    || !YouTubeAddonSettings.UNIFIED_MENUS_FLATTEN_MORE.get()) {
                return;
            }

            MAIN_HANDLER.post(() -> {
                View contentView = popupWindow.getContentView();
                if (contentView == null) {
                    return;
                }
                contentView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override
                    public void onViewAttachedToWindow(@NonNull View view) {
                        view.post(() -> tryInjectIntoFlyout(null, popupWindow, view, 0));
                    }

                    @Override
                    public void onViewDetachedFromWindow(@NonNull View view) {
                        view.removeOnAttachStateChangeListener(this);
                    }
                });
                if (contentView.isAttachedToWindow()) {
                    contentView.post(() -> tryInjectIntoFlyout(null, popupWindow, contentView, 0));
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "onPopupWindowFlyoutCreated failure", ex);
        }
    }

    private static boolean isStatefulToggleAction(@NonNull String actionId) {
        return ACTION_LOOP_VIDEO.equals(actionId)
                || ACTION_AMBIENT_MODE.equals(actionId)
                || ACTION_STABLE_VOLUME.equals(actionId);
    }

    private static void syncCacheForCurrentVideo() {
        String videoId = getCurrentVideoId();
        if (!videoId.isEmpty() && !videoId.equals(cachedHandlersVideoId)) {
            cachedHandlersVideoId = videoId;
            cachedTapHandlers.clear();
            cachedCommands.clear();
            cachedLoopVideoState = null;
        }
    }

    /**
     * Hooked at the end of YouTube's ElementsTapHandler constructor.
     * Passively caches ONLY stateless sheet-opening handlers (Captions, Lock screen, Quality, Speed)
     * for the current video. Stateful toggles (Loop, Ambient, Stable volume) and More submenu
     * navigation are never cached here because YouTube bakes one-way target state into toggle
     * commands and binds handlers to the parent dialog lifecycle.
     */
    public static void onElementsTapHandlerCreated(@Nullable Object tapHandler) {
        if (!isActive() || tapHandler == null) {
            return;
        }
        if (YouTubeSleepTimerHelper.isAutomationActive()) {
            return;
        }
        try {
            byte[] cmdBytes = extractTapHandlerCommandBytes(tapHandler);
            if (cmdBytes == null || cmdBytes.length == 0) {
                return;
            }
            String actionId = matchActionIdFromCommandBytes(cmdBytes);
            if (actionId == null || isStatefulToggleAction(actionId) || ACTION_MORE.equals(actionId)) {
                return;
            }
            syncCacheForCurrentVideo();
            cachedTapHandlers.put(actionId, tapHandler);
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus tap handler inspection error: " + e.getMessage());
        }
    }

    /**
     * Hooked at index 0 of YouTube's CommandRouter executeCommand(Command, Map).
     * Passively remembers known stateless player commands + router for the current video.
     */
    public static void onCommandExecuted(
            @Nullable Object router,
            @Nullable Object command,
            @Nullable Map<?, ?> context
    ) {
        if (!isActive() || router == null || command == null) {
            return;
        }
        try {
            byte[] bytes = serializeProto(command);
            if (bytes == null || bytes.length == 0) {
                return;
            }
            String actionId = matchActionIdFromCommandBytes(bytes);
            if (actionId == null || isStatefulToggleAction(actionId) || ACTION_MORE.equals(actionId)) {
                return;
            }
            syncCacheForCurrentVideo();
            Method exec = findRouterExecuteMethod(router.getClass(), command.getClass());
            if (exec != null) {
                cachedCommands.put(actionId, command);
                cachedCommandRouterRef = new WeakReference<>(router);
                cachedRouterExecuteMethod = exec;
            }
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus command observer error: " + e.getMessage());
        }
    }

    // =========================================================================
    // 0ms In-Place Flyout Classification & Native Injection
    // =========================================================================

    private static void tryInjectIntoFlyout(
            @Nullable Dialog dialog,
            @Nullable PopupWindow popupWindow,
            @NonNull View rootView,
            int attempt
    ) {
        try {
            if (!isActive() || !rootView.isAttachedToWindow()) {
                return;
            }
            if (dialog != null && !dialog.isShowing()) {
                return;
            }
            if (popupWindow != null && !popupWindow.isShowing()) {
                return;
            }
            if (injectedFlyoutRoots.contains(rootView)) {
                return;
            }
            boolean shortsOpen = isShortsPlayerOpen();
            boolean watchMax = isWatchPageMaximized();
            if (shortsOpen || !watchMax) {
                if (attempt == 0) {
                    Logger.printDebug(() -> "UnifiedMenus skip flyout shorts=" + shortsOpen + " watchMax=" + watchMax);
                }
                return;
            }

            // Feed-card / related-video three-dot menus carry a different video ID in Morphe's FlyoutUtils.
            // Allow if empty or if it matches the currently playing video ID.
            String flyoutVid = getMorpheFlyoutVideoId();
            String currentVid = getCurrentVideoId();
            if (!flyoutVid.isEmpty() && !flyoutVid.equals(currentVid)) {
                if (attempt == 0) {
                    Logger.printDebug(() -> "UnifiedMenus skip feed flyout flyoutVid=" + flyoutVid
                            + " currentVid=" + currentVid);
                }
                return;
            }

            View appList = findMenuListView(rootView);
            if (appList == null) {
                if (attempt < 2) {
                    rootView.postDelayed(() -> tryInjectIntoFlyout(dialog, popupWindow, rootView, attempt + 1), 65L);
                } else {
                    Logger.printDebug(() -> "UnifiedMenus skip no menu list root=" + rootView.getClass().getSimpleName());
                }
                return;
            }

            List<String> rowLabels = collectRowLabels(appList);
            int menuType;
            if (rowLabels.isEmpty()) {
                if (attempt < 3) {
                    rootView.postDelayed(() -> tryInjectIntoFlyout(dialog, popupWindow, rootView, attempt + 1), 65L);
                    return;
                }
                long touchAgeMs = SystemClock.uptimeMillis() - lastTouchBelowPlayerMs;
                int childCount = appList instanceof ViewGroup vg ? vg.getChildCount() : 0;
                int listH = appList.getHeight();
                int screenH = rootView.getResources().getDisplayMetrics().heightPixels;
                boolean hasEditText = containsEditText(rootView, 0);
                boolean excludedHeader = hasExcludedSheetHeader(rootView, appList);
                if (dialog != null
                        && touchAgeMs >= 0L
                        && touchAgeMs <= WATCH_ACTION_TAP_WINDOW_MS
                        && childCount >= 1
                        && childCount <= 8
                        && listH > 0
                        && listH <= (int) (screenH * 0.55f)
                        && !hasEditText
                        && !excludedHeader) {
                    menuType = MENU_WATCH_OVERFLOW;
                    Logger.printDebug(() -> "UnifiedMenus empty-label fallback matched watch overflow"
                            + " children=" + childCount
                            + " appListH=" + listH
                            + " touchAgeMs=" + touchAgeMs);
                } else {
                    Logger.printDebug(() -> "UnifiedMenus skip empty labels"
                            + " children=" + childCount
                            + " appListH=" + listH
                            + " touchAgeMs=" + touchAgeMs
                            + " hasEditText=" + hasEditText
                            + " excludedHeader=" + excludedHeader);
                    return;
                }
            } else {
                menuType = classifyMenu(rowLabels);
                if (menuType == MENU_WATCH_OVERFLOW && hasExcludedSheetHeader(rootView, appList)) {
                    Logger.printDebug(() -> "UnifiedMenus override watch overflow due to excluded header labels=" + rowLabels);
                    menuType = MENU_NONE;
                }
                int finalMenuType = menuType;
                Logger.printDebug(() -> "UnifiedMenus flyout classified type=" + finalMenuType
                        + " labels=" + rowLabels
                        + " appList=" + appList.getClass().getName()
                        + " appListH=" + appList.getHeight()
                        + " children=" + (appList instanceof ViewGroup vg ? vg.getChildCount() : -1));
            }

            if (menuType == MENU_NONE) {
                observeLiveMoreStatesFromLabels(rootView.getContext(), rowLabels, null);
                if (dialog != null) {
                    Logger.printDebug(() -> describeSheetGeometry("NonOverflowSheet", dialog, rootView, appList));
                }
                return;
            }

            injectedFlyoutRoots.add(rootView);
            injectUnifiedRowsIntoSheet(dialog, popupWindow, rootView, appList, menuType);
        } catch (Exception ex) {
            Logger.printException(() -> "tryInjectIntoFlyout failure", ex);
        }
    }

    /**
     * Classifies a watch-page bottom sheet strictly from its already-bound row labels.
     */
    private static int classifyMenu(@NonNull List<String> rowLabels) {
        boolean hasQuality = false;
        boolean hasSpeed = false;
        boolean hasCaptions = false;
        boolean hasMore = false;
        boolean hasWatchOverflowAction = false;
        boolean hasPickerValueRow = false;
        boolean hasAllOption = false;
        boolean hasNoneOption = false;

        for (String raw : rowLabels) {
            String s = raw.toLowerCase(Locale.ROOT).trim();
            if (s.isEmpty()) {
                continue;
            }

            // Hard exclusions: never touch Subscribe/notification bell sheets, More submenu,
            // share sheets, playlist pickers, comments menus, report reason dialogs, download
            // sheets, remix sheets, membership sheets, sleep timer durations, or feed-card menus.
            if (s.contains("loop video")
                    || s.contains("ambient mode")
                    || s.contains("stable volume")
                    || s.contains("sleep timer")
                    || s.contains("unsubscribe")
                    || s.contains("personalized")
                    || s.contains("personalised")
                    || s.contains("notification")
                    || s.contains("receive all")
                    || s.equals("occasional")
                    || s.contains("cancel membership")
                    || s.contains("manage membership")
                    || s.contains("see perks")
                    || s.contains("use this sound")
                    || s.contains("edit into a short")
                    || s.contains("green screen")
                    || s.equals("collab")
                    || s.contains("remove from downloads")
                    || s.contains("delete from downloads")
                    || s.contains("pause download")
                    || s.contains("view downloads")
                    || s.contains("view channel")
                    || s.contains("go to channel")
                    || s.contains("summarize the video")
                    || s.contains("ask anything")
                    || s.contains("not interested")
                    || s.contains("don't recommend")
                    || s.contains("copy link")
                    || s.contains("quick share")
                    || s.contains("nearby share")
                    || s.contains("new playlist")
                    || s.contains("save video to")
                    || s.contains("higher picture quality")
                    || s.contains("data saver")
                    || s.contains("download quality")
                    || s.contains("remember my settings")
                    || s.contains("sexual content")
                    || s.contains("violent or repulsive")
                    || s.contains("hateful or abusive")
                    || s.contains("spam or misleading")
                    || s.contains("add a comment")
                    || s.contains("top comments")
                    || s.contains("newest first")
                    || s.contains("video chapters")
                    || s.contains("about this video")
                    || s.contains("end of video")
                    || s.contains("15 minutes")
                    || s.contains("30 minutes")
                    || s.contains("delete")
                    || s.contains("edit comment")
                    || s.equals("pin")) {
                return MENU_NONE;
            }

            if (s.equals("all") || s.startsWith("all ")) {
                hasAllOption = true;
            } else if (s.equals("none") || s.startsWith("none ")) {
                hasNoneOption = true;
            }

            if (s.equals("1080p") || s.equals("720p") || s.equals("480p") || s.equals("360p")
                    || s.equals("240p") || s.equals("144p")
                    || s.equals("0.25x") || s.equals("0.5x") || s.equals("1.5x") || s.equals("2x")) {
                hasPickerValueRow = true;
            }

            if (s.equals("quality") || s.startsWith("quality ") || s.contains("video quality")) {
                hasQuality = true;
            } else if (s.contains("playback speed")) {
                hasSpeed = true;
            } else if (s.equals("captions") || s.startsWith("captions ")) {
                hasCaptions = true;
            } else if (s.equals("more") || s.contains("additional settings")) {
                hasMore = true;
            } else if (s.equals("save")
                    || s.startsWith("save ")
                    || s.equals("report")
                    || s.startsWith("report ")
                    || s.equals("clip")
                    || s.equals("create clip")
                    || s.equals("thanks")
                    || s.equals("super thanks")
                    || s.equals("download")
                    || s.startsWith("download ")
                    || s.equals("remix")
                    || s.equals("hype")
                    || s.equals("ask")
                    || s.startsWith("ask ")
                    || s.equals("transcript")
                    || s.equals("show transcript")
                    || s.equals("help & feedback")
                    || s.equals("help and feedback")
                    || s.equals("feedback")) {
                hasWatchOverflowAction = true;
            }
        }

        // Subscribe notification-level picker (All / Personalized / None / Unsubscribe).
        if (hasAllOption && hasNoneOption) {
            return MENU_NONE;
        }

        // Player settings gear sheet (note: Quality row itself may carry a "1080p" secondary label).
        if (hasQuality && (hasSpeed || hasCaptions || hasMore)) {
            if (YouTubeAddonSettings.UNIFIED_MENUS_UNIFY_PLAYER_GEAR.get()
                    && YouTubeAddonSettings.UNIFIED_MENUS_FLATTEN_MORE.get()) {
                return MENU_PLAYER_SETTINGS;
            }
            return MENU_NONE;
        }

        // Quality or speed picker sheet without the top-level Quality/Speed menu items.
        if (hasPickerValueRow) {
            return MENU_NONE;
        }

        // Watch action-bar three-dot sheet (Save, Report, Clip, Download, Remix, Hype, Feedback, etc.).
        if (hasWatchOverflowAction && rowLabels.size() <= 16) {
            return MENU_WATCH_OVERFLOW;
        }

        // Localized non-English fallback: user just tapped the watch action bar below the video,
        // sheet has a small number of overflow rows and wasn't excluded above.
        long now = SystemClock.uptimeMillis();
        if ((now - lastTouchBelowPlayerMs) <= WATCH_ACTION_TAP_WINDOW_MS
                && rowLabels.size() >= 1
                && rowLabels.size() <= 10) {
            return MENU_WATCH_OVERFLOW;
        }

        return MENU_NONE;
    }

    private static void injectUnifiedRowsIntoSheet(
            @Nullable Dialog dialog,
            @Nullable PopupWindow popupWindow,
            @NonNull View rootView,
            @NonNull View appList,
            int menuType
    ) {
        Context context = getUiContext(rootView);
        if (context == null) {
            return;
        }

        boolean includePlayer = (menuType == MENU_WATCH_OVERFLOW)
                && YouTubeAddonSettings.UNIFIED_MENUS_INCLUDE_PLAYER.get();
        boolean includeMore = YouTubeAddonSettings.UNIFIED_MENUS_FLATTEN_MORE.get();
        if (!includePlayer && !includeMore) {
            return;
        }

        syncCacheForCurrentVideo();
        activeToggleSwitches.clear();

        NativeRowMetrics metrics = NativeRowMetrics.from(context, appList);
        Runnable dismissCurrent = () -> dismissFlyout(dialog, popupWindow);

        LinearLayout injectedSection = new LinearLayout(context);
        injectedSection.setOrientation(LinearLayout.VERTICAL);
        injectedSection.setBackground(null);

        int addedCount = 0;

        if (includePlayer) {
            int morpheTopCount = 0;

            // 1. Add to Morphe queue (only if Morphe custom queue is enabled)
            if (isMorpheCustomQueueEnabled()) {
                String videoId = getCurrentVideoId();
                if (!videoId.isEmpty()) {
                    View row = buildConsistentNativeRow(
                            context,
                            metrics,
                            resolveMorpheQueueDrawable(context),
                            resolveString(context, "morphe_queue_flyout_title", "Add to Morphe queue"),
                            null,
                            false,
                            null,
                            v -> {
                                dismissCurrent.run();
                                triggerMorpheAddToQueue(videoId);
                            }
                    );
                    injectedSection.addView(row);
                    addedCount++;
                    morpheTopCount++;
                }
            }

            // 2. Video effect (only if Morphe VideoEffectsPatch is included & enabled)
            if (isMorpheVideoEffectsAvailable()) {
                View row = buildConsistentNativeRow(
                        context,
                        metrics,
                        resolveDrawable(context, "morphe_ic_video_effect"),
                        resolveString(context, "morphe_video_effect_title", "Video effect"),
                        null,
                        false,
                        null,
                        v -> {
                            dismissCurrent.run();
                            openMorpheVideoEffectDialog(v.getContext());
                        }
                );
                injectedSection.addView(row);
                addedCount++;
                morpheTopCount++;
            }

            if (morpheTopCount > 0) {
                injectedSection.addView(createNativeDivider(context, metrics.textColor));
            }

            // 3. Quality (with live current resolution badge + chevron, e.g. "1080p >")
            String currentQuality = getCurrentQualityLabel(context);
            injectedSection.addView(buildConsistentNativeRow(
                    context,
                    metrics,
                    resolveDrawable(context,
                            "yt_outline_experimental_adjust_vd_theme_24",
                            "yt_outline_adjust_black_24"),
                    resolveString(context, "quality_title", "video_quality_quick_menu_title", "Quality"),
                    currentQuality,
                    true,
                    null,
                    v -> {
                        dismissCurrent.run();
                        if (!openMorpheVideoQualityDialog(v.getContext())) {
                            triggerNativeAction(ACTION_QUALITY, false);
                        }
                    }
            ));
            addedCount++;

            // 4. Playback speed (with live current speed badge + chevron, e.g. "1.0 >")
            String currentSpeed = getCurrentPlaybackSpeedLabel();
            injectedSection.addView(buildConsistentNativeRow(
                    context,
                    metrics,
                    resolveDrawable(context,
                            "yt_outline_experimental_play_circle_half_dashed_vd_theme_24",
                            "yt_outline_play_arrow_half_circle_black_24"),
                    resolveString(context, "playback_rate_title", "Playback speed"),
                    currentSpeed,
                    true,
                    null,
                    v -> {
                        dismissCurrent.run();
                        if (!openMorphePlaybackSpeedDialog(v.getContext())) {
                            triggerNativeAction(ACTION_PLAYBACK_SPEED, false);
                        }
                    }
            ));
            addedCount++;

            // 5. Captions (matches native YouTube row: no right chevron)
            injectedSection.addView(buildConsistentNativeRow(
                    context,
                    metrics,
                    resolveDrawable(context,
                            "yt_outline_experimental_closed_captions_vd_theme_24",
                            "yt_outline_closed_caption_black_24",
                            "quantum_ic_closed_caption_white_24"),
                    resolveString(context, "overflow_captions", "Captions"),
                    null,
                    false,
                    null,
                    v -> {
                        dismissCurrent.run();
                        triggerNativeAction(ACTION_CAPTIONS, false);
                    }
            ));
            addedCount++;

            // 6. Lock screen
            injectedSection.addView(buildConsistentNativeRow(
                    context,
                    metrics,
                    resolveDrawable(context,
                            "yt_outline_experimental_lock_vd_theme_24",
                            "yt_outline_lock_black_24"),
                    resolveString(context, "lock_screen_title", "player_lock_screen", "Lock screen"),
                    null,
                    false,
                    null,
                    v -> {
                        dismissCurrent.run();
                        triggerNativeAction(ACTION_LOCK_SCREEN, false);
                    }
            ));
            addedCount++;

            // 7. On-the-go (only if Morphe OnTheGoPatch is included)
            if (isMorpheOnTheGoAvailable()) {
                injectedSection.addView(buildConsistentNativeRow(
                        context,
                        metrics,
                        resolveDrawable(context,
                                "yt_outline_experimental_headset_vd_theme_24",
                                "yt_outline_headset_black_24"),
                        resolveString(context, "morphe_on_the_go_panel_title", "On-the-go"),
                        null,
                        false,
                        null,
                        v -> {
                            dismissCurrent.run();
                            openMorpheOnTheGoSheet();
                        }
                ));
                addedCount++;
            }
        }

        if (includeMore) {
            if (addedCount > 0) {
                injectedSection.addView(createNativeDivider(context, metrics.textColor));
            }

            // 8. Loop video (native repeat-1 icon + native pill switch - stays open in place)
            boolean loopOn = isLoopVideoEnabled();
            Switch loopSwitch = createNativeSwitch(context, loopOn);
            final boolean[] suppressLoopCallback = {false};
            loopSwitch.setTag(suppressLoopCallback);
            activeToggleSwitches.put(ACTION_LOOP_VIDEO, new WeakReference<>(loopSwitch));
            Runnable toggleLoopAction = () -> {
                final boolean newState = !loopSwitch.isChecked();
                cachedLoopVideoState = newState;
                armKeepUnifiedMenuOpen(1200L);
                setSwitchCheckedSilently(loopSwitch, newState);
                if (!setLoopVideoEnabled(newState)) {
                    triggerToggleActionKeepingMenuOpen(ACTION_LOOP_VIDEO, newState);
                }
            };
            loopSwitch.setOnCheckedChangeListener((btn, isChecked) -> {
                if (suppressLoopCallback[0]) {
                    return;
                }
                cachedLoopVideoState = isChecked;
                armKeepUnifiedMenuOpen(1200L);
                if (!setLoopVideoEnabled(isChecked)) {
                    triggerToggleActionKeepingMenuOpen(ACTION_LOOP_VIDEO, isChecked);
                }
            });
            injectedSection.addView(buildConsistentNativeRow(
                    context,
                    metrics,
                    resolveDrawable(context,
                            "yt_outline_experimental_repeat1_vd_theme_24",
                            "yt_outline_arrow_repeat_1_vd_theme_24",
                            "yt_outline_arrow_repeat_1_black_24",
                            "yt_outline_loop_black_24",
                            "morphe_loop_video_button_off"),
                    resolveString(context, "single_loop_title", "loop_video", "Loop video"),
                    null,
                    false,
                    loopSwitch,
                    v -> toggleLoopAction.run()
            ));
            addedCount++;

            // 9. Ambient mode (native pill toggle switch - stays open in place)
            boolean ambientOn = isAmbientModeEnabled(context);
            Switch ambientSwitch = createNativeSwitch(context, ambientOn);
            final boolean[] suppressAmbientCallback = {false};
            ambientSwitch.setTag(suppressAmbientCallback);
            activeToggleSwitches.put(ACTION_AMBIENT_MODE, new WeakReference<>(ambientSwitch));
            Runnable applyAmbientToggle = () -> {
                final boolean newState = !ambientSwitch.isChecked();
                setAmbientModeState(context, newState);
                armKeepUnifiedMenuOpen(2400L);
                setSwitchCheckedSilently(ambientSwitch, newState);
                triggerToggleActionKeepingMenuOpen(ACTION_AMBIENT_MODE, newState);
            };
            ambientSwitch.setOnCheckedChangeListener((btn, isChecked) -> {
                if (suppressAmbientCallback[0]) {
                    return;
                }
                setAmbientModeState(context, isChecked);
                armKeepUnifiedMenuOpen(2400L);
                triggerToggleActionKeepingMenuOpen(ACTION_AMBIENT_MODE, isChecked);
            });
            injectedSection.addView(buildConsistentNativeRow(
                    context,
                    metrics,
                    resolveDrawable(context,
                            "yt_outline_experimental_ambient_mode_vd_theme_24",
                            "yt_outline_screen_light_black_24"),
                    resolveString(context, "cinematic_lighting_title", "ambient_mode", "Ambient mode"),
                    null,
                    false,
                    ambientSwitch,
                    v -> applyAmbientToggle.run()
            ));
            addedCount++;

            // 10. Stable volume (native pill toggle switch - stays open in place)
            boolean stableOn = isStableVolumeEnabled(context);
            Switch stableSwitch = createNativeSwitch(context, stableOn);
            final boolean[] suppressStableCallback = {false};
            stableSwitch.setTag(suppressStableCallback);
            activeToggleSwitches.put(ACTION_STABLE_VOLUME, new WeakReference<>(stableSwitch));
            Runnable applyStableToggle = () -> {
                final boolean newState = !stableSwitch.isChecked();
                setStableVolumeState(context, newState);
                armKeepUnifiedMenuOpen(2400L);
                setSwitchCheckedSilently(stableSwitch, newState);
                triggerToggleActionKeepingMenuOpen(ACTION_STABLE_VOLUME, newState);
            };
            stableSwitch.setOnCheckedChangeListener((btn, isChecked) -> {
                if (suppressStableCallback[0]) {
                    return;
                }
                setStableVolumeState(context, isChecked);
                armKeepUnifiedMenuOpen(2400L);
                triggerToggleActionKeepingMenuOpen(ACTION_STABLE_VOLUME, isChecked);
            });
            injectedSection.addView(buildConsistentNativeRow(
                    context,
                    metrics,
                    resolveDrawable(context,
                            "yt_outline_experimental_stable_volume_vd_theme_24",
                            "yt_outline_volume_stable_black_24",
                            "volume_stable_24"),
                    resolveString(context, "drc_audio_title", "stable_volume", "Stable volume"),
                    null,
                    false,
                    stableSwitch,
                    v -> applyStableToggle.run()
            ));
            addedCount++;

            // 11. Sleep timer (with live secondary status badge + chevron, e.g. "Off >")
            String sleepLabel = !TextUtils.isEmpty(cachedSleepTimerLabel)
                    ? cachedSleepTimerLabel
                    : resolveString(context, "sleep_timer_off", "Off");
            injectedSection.addView(buildConsistentNativeRow(
                    context,
                    metrics,
                    resolveDrawable(context,
                            "yt_outline_experimental_sleep_timer_vd_theme_24",
                            "yt_outline_moon_z_black_24",
                            "morphe_yt_sleep_timer_button"),
                    resolveString(context, "sleep_timer_content_title", "sleep_timer", "Sleep timer"),
                    sleepLabel,
                    true,
                    null,
                    v -> {
                        dismissCurrent.run();
                        triggerNativeAction(ACTION_SLEEP_TIMER, true);
                    }
            ));
            addedCount++;
        }

        if (addedCount == 0) {
            return;
        }

        boolean putAboveExisting = (menuType == MENU_WATCH_OVERFLOW)
                && "PLAYER_FIRST".equals(YouTubeAddonSettings.UNIFIED_MENUS_SECTION_ORDER.get());

        int belowVideoHeight = (dialog != null)
                ? computeBelowVideoSheetHeight(context, rootView)
                : 0;

        mountInjectedSection(context, rootView, appList, injectedSection, metrics.textColor, putAboveExisting, belowVideoHeight);

        if (dialog != null) {
            activeUnifiedDialogRef = new WeakReference<>(dialog);
            scheduleSheetPresentation(dialog, rootView, appList, belowVideoHeight);
        }
        if (popupWindow != null && popupWindow.isShowing()) {
            try {
                popupWindow.update();
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void setSwitchCheckedSilently(@NonNull Switch sw, boolean checked) {
        Object tag = sw.getTag();
        if (tag instanceof boolean[] suppress && suppress.length > 0) {
            suppress[0] = true;
            sw.setChecked(checked);
            suppress[0] = false;
        } else {
            sw.setChecked(checked);
        }
    }

    private static void syncActiveToggleSwitch(@NonNull String actionId, boolean checked) {
        WeakReference<Switch> ref = activeToggleSwitches.get(actionId);
        Switch sw = ref != null ? ref.get() : null;
        if (sw != null && sw.isAttachedToWindow()) {
            MAIN_HANDLER.post(() -> {
                if (sw.isAttachedToWindow() && sw.isChecked() != checked) {
                    setSwitchCheckedSilently(sw, checked);
                }
            });
        }
    }

    /**
     * Parses YouTube's live More-submenu row labels (e.g. "Ambient mode Switch button is off")
     * so our inline toggle switches always mirror YouTube's real state and persist it across restarts.
     */
    private static void observeLiveMoreStatesFromLabels(
            @Nullable Context context,
            @NonNull List<String> rowLabels,
            @Nullable String skipAction
    ) {
        Context appCtx = resolveAppContext(context);
        String locLoop = appCtx != null
                ? resolveString(appCtx, "single_loop_title", "loop_video", "").toLowerCase(Locale.ROOT)
                : "";
        String locAmbient = appCtx != null
                ? resolveString(appCtx, "cinematic_lighting_title", "ambient_mode", "").toLowerCase(Locale.ROOT)
                : "";
        String locStable = appCtx != null
                ? resolveString(appCtx, "drc_audio_title", "stable_volume", "").toLowerCase(Locale.ROOT)
                : "";
        String locSleep = appCtx != null
                ? resolveString(appCtx, "sleep_timer_content_title", "sleep_timer", "").toLowerCase(Locale.ROOT)
                : "";

        for (String raw : rowLabels) {
            String lower = raw.toLowerCase(Locale.ROOT).trim();
            if (lower.isEmpty()) {
                continue;
            }
            Boolean switchState = parseSwitchStateFromLabel(lower);
            if (switchState != null) {
                if (matchesLabelPrefix(lower, "loop video", locLoop)) {
                    if (!ACTION_LOOP_VIDEO.equals(skipAction)) {
                        cachedLoopVideoState = switchState;
                        syncActiveToggleSwitch(ACTION_LOOP_VIDEO, switchState);
                    }
                } else if (matchesLabelPrefix(lower, "ambient mode", locAmbient)) {
                    if (!ACTION_AMBIENT_MODE.equals(skipAction)) {
                        setAmbientModeState(appCtx, switchState);
                        syncActiveToggleSwitch(ACTION_AMBIENT_MODE, switchState);
                    }
                } else if (matchesLabelPrefix(lower, "stable volume", locStable)) {
                    if (!ACTION_STABLE_VOLUME.equals(skipAction)) {
                        setStableVolumeState(appCtx, switchState);
                        syncActiveToggleSwitch(ACTION_STABLE_VOLUME, switchState);
                    }
                }
            } else if (lower.startsWith("sleep timer ")) {
                String val = raw.substring("sleep timer ".length()).trim();
                if (!val.isEmpty()) {
                    cachedSleepTimerLabel = val;
                }
            } else if (!locSleep.isEmpty() && lower.startsWith(locSleep + " ")) {
                String val = raw.substring(locSleep.length()).trim();
                if (!val.isEmpty()) {
                    cachedSleepTimerLabel = val;
                }
            }
        }
    }

    private static boolean matchesLabelPrefix(
            @NonNull String lowerLabel,
            @NonNull String englishPrefix,
            @NonNull String localizedPrefix
    ) {
        return lowerLabel.startsWith(englishPrefix)
                || (!localizedPrefix.isEmpty() && lowerLabel.startsWith(localizedPrefix));
    }

    @Nullable
    private static Boolean parseSwitchStateFromLabel(@NonNull String lowerLabel) {
        if (lowerLabel.contains("switch button is on") || lowerLabel.endsWith(" on")) {
            return Boolean.TRUE;
        }
        if (lowerLabel.contains("switch button is off") || lowerLabel.endsWith(" off")) {
            return Boolean.FALSE;
        }
        return null;
    }

    /**
     * Mounts the injected native rows into the preexisting sheet so both the native rows
     * (Save, Report) and our unified player settings scroll seamlessly as ONE single list.
     */
    private static void mountInjectedSection(
            @NonNull Context context,
            @NonNull View rootView,
            @NonNull View appList,
            @NonNull LinearLayout injectedSection,
            int dividerBaseColor,
            boolean putAboveExisting,
            int belowVideoHeight
    ) {
        ViewParent parent = appList.getParent();
        if (!(parent instanceof ViewGroup parentGroup)) {
            return;
        }

        View divider = createNativeDivider(context, dividerBaseColor);

        final int topPadPx = dp(context, UNIFIED_SHEET_TOP_PADDING_DP);
        final int bottomPadPx = dp(context, UNIFIED_SHEET_BOTTOM_PADDING_DP);

        // Case 0: Classic ListView - use native header/footer views so ListView never collapses.
        if (appList instanceof ListView lv) {
            LinearLayout wrapper = new LinearLayout(context);
            wrapper.setOrientation(LinearLayout.VERTICAL);
            wrapper.setBackground(null);
            if (putAboveExisting) {
                wrapper.setPadding(0, topPadPx, 0, 0);
                wrapper.addView(injectedSection, matchWrap());
                wrapper.addView(divider, dividerParams(context));
                lv.addHeaderView(wrapper, null, false);
            } else {
                wrapper.addView(divider, dividerParams(context));
                wrapper.addView(injectedSection, matchWrap());
                lv.addFooterView(wrapper, null, false);
            }
            return;
        }

        // Case 1: Morphe's FlyoutUtils already wrapped appList inside its InjectedItemsScrollView
        // (for example on the player gear sheet). Append cleanly into that same LinearLayout!
        if (parentGroup instanceof LinearLayout existingContent
                && existingContent.getOrientation() == LinearLayout.VERTICAL
                && existingContent.getParent() instanceof ScrollView) {
            if (existingContent.getPaddingTop() < topPadPx) {
                existingContent.setPadding(
                        existingContent.getPaddingLeft(),
                        topPadPx,
                        existingContent.getPaddingRight(),
                        existingContent.getPaddingBottom()
                );
            }
            int listIdx = existingContent.indexOfChild(appList);
            if (putAboveExisting && listIdx >= 0) {
                existingContent.addView(injectedSection, listIdx, matchWrap());
                existingContent.addView(divider, listIdx + 1, dividerParams(context));
            } else {
                existingContent.addView(divider, dividerParams(context));
                existingContent.addView(injectedSection, matchWrap());
            }
            return;
        }

        // Case 2: Standard watch three-dot sheet (appList is directly inside the bottom sheet container).
        int indexInParent = parentGroup.indexOfChild(appList);
        if (indexInParent < 0) {
            return;
        }

        int dragHandleHeight = getDragHandleHeight(parentGroup);
        Logger.printDebug(() -> "UnifiedMenus wrapList putAbove=" + putAboveExisting
                + " rawAppListH=" + appList.getHeight()
                + " belowVideoH=" + belowVideoHeight
                + " dragHandleH=" + dragHandleHeight
                + " parent=" + parentGroup.getClass().getName()
                + " parentBg=" + (parentGroup.getBackground() != null ? parentGroup.getBackground().getClass().getSimpleName() : "null")
                + " appList=" + appList.getClass().getName()
                + " appListBg=" + (appList.getBackground() != null ? appList.getBackground().getClass().getSimpleName() : "null")
                + " appListPad=" + appList.getPaddingLeft() + "," + appList.getPaddingTop()
                + "," + appList.getPaddingRight() + "," + appList.getPaddingBottom());

        ViewGroup.LayoutParams originalParams = appList.getLayoutParams();
        parentGroup.removeViewAt(indexInParent);

        try {
            appList.setNestedScrollingEnabled(true);
        } catch (RuntimeException ignored) {
        }

        // Trim touching vertical padding on appList so there is no dead gap between sections
        // and top breathing room below the drag handle is consistent in both section orders.
        if (putAboveExisting) {
            appList.setPadding(appList.getPaddingLeft(), 0, appList.getPaddingRight(), appList.getPaddingBottom());
        } else {
            appList.setPadding(appList.getPaddingLeft(), 0, appList.getPaddingRight(), 0);
        }
        if (parentGroup.getBackground() != null
                && appList.getBackground() instanceof android.graphics.drawable.ColorDrawable) {
            appList.setBackground(null);
        }

        int scrollMaxHeight = 0;
        if (belowVideoHeight > 0) {
            int chromeInset = Math.max(dragHandleHeight, dp(context, 16))
                    + parentGroup.getPaddingTop()
                    + parentGroup.getPaddingBottom();
            scrollMaxHeight = Math.max(dp(context, 200), belowVideoHeight - chromeInset);
        }

        ScrollView scrollView = new MaxHeightScrollView(context, scrollMaxHeight, appList);
        scrollView.setBackground(null);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scrollView.setNestedScrollingEnabled(true);
        scrollView.setFillViewport(false);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackground(null);
        content.setPadding(0, topPadPx, 0, bottomPadPx);

        LinearLayout.LayoutParams appListParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        appList.setVisibility(View.VISIBLE);

        if (putAboveExisting) {
            content.addView(injectedSection, matchWrap());
            content.addView(divider, dividerParams(context));
            content.addView(appList, appListParams);
        } else {
            content.addView(appList, appListParams);
            content.addView(divider, dividerParams(context));
            content.addView(injectedSection, matchWrap());
        }

        scrollView.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        ViewGroup.LayoutParams scrollLp = originalParams != null ? originalParams : matchWrap();
        scrollLp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        scrollLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        parentGroup.addView(scrollView, indexInParent, scrollLp);
    }

    private static final int UNIFIED_SHEET_TOP_PADDING_DP = 10;
    private static final int UNIFIED_SHEET_BOTTOM_PADDING_DP = 8;

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
    }

    private static LinearLayout.LayoutParams dividerParams(@NonNull Context context) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(context, 1))
        );
        lp.topMargin = dp(context, 4);
        lp.bottomMargin = dp(context, 4);
        return lp;
    }

    // =========================================================================
    // Uniform Native-Metric-Matched Row Builder (100% consistent + Glass-safe)
    // =========================================================================

    private static final class NativeRowMetrics {
        final int rowHeightPx;
        final int paddingStartPx;
        final int paddingEndPx;
        final int iconSizePx;
        final int iconTextGapPx;
        final float textSizePx;
        final int textColor;
        @Nullable
        final Typeface typeface;

        private NativeRowMetrics(
                int rowHeightPx,
                int paddingStartPx,
                int paddingEndPx,
                int iconSizePx,
                int iconTextGapPx,
                float textSizePx,
                int textColor,
                @Nullable Typeface typeface
        ) {
            this.rowHeightPx = rowHeightPx;
            this.paddingStartPx = paddingStartPx;
            this.paddingEndPx = paddingEndPx;
            this.iconSizePx = iconSizePx;
            this.iconTextGapPx = iconTextGapPx;
            this.textSizePx = textSizePx;
            this.textColor = textColor;
            this.typeface = typeface;
        }

        @NonNull
        static NativeRowMetrics from(@NonNull Context context, @NonNull View appList) {
            int rowHeight = dp(context, 48);
            int padStart = dp(context, 16);
            int padEnd = dp(context, 16);
            int iconSize = dp(context, 24);
            int iconTextGap = dp(context, 20);
            float textSizePx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP, 16f, context.getResources().getDisplayMetrics());
            int textColor = ThemeUtils.getAppForegroundColor();
            Typeface typeface = findFirstListItemTypeface(appList);

            if (appList instanceof ViewGroup vg) {
                int minRowH = dp(context, 44);
                int maxRowH = dp(context, 56);
                for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                    View child = vg.getChildAt(i);
                    if (child == null || child.getVisibility() != View.VISIBLE) {
                        continue;
                    }
                    int ch = child.getHeight();
                    if (ch >= minRowH && ch <= maxRowH) {
                        rowHeight = ch;
                        TextView tv = findFirstTextView(child, 0);
                        if (tv != null) {
                            float ts = tv.getTextSize();
                            float minSp = TypedValue.applyDimension(
                                    TypedValue.COMPLEX_UNIT_SP, 13f, context.getResources().getDisplayMetrics());
                            float maxSp = TypedValue.applyDimension(
                                    TypedValue.COMPLEX_UNIT_SP, 18f, context.getResources().getDisplayMetrics());
                            if (ts >= minSp && ts <= maxSp) {
                                textSizePx = ts;
                            }
                            int tc = tv.getCurrentTextColor();
                            if (Color.alpha(tc) > 128) {
                                textColor = tc;
                            }
                            if (tv.getTypeface() != null) {
                                typeface = tv.getTypeface();
                            }
                        }
                        break;
                    }
                }
            }

            return new NativeRowMetrics(
                    rowHeight,
                    padStart,
                    padEnd,
                    iconSize,
                    iconTextGap,
                    textSizePx,
                    textColor,
                    typeface
            );
        }

        @Nullable
        private static TextView findFirstTextView(@Nullable View view, int depth) {
            if (view == null || depth > 6) {
                return null;
            }
            if (view instanceof TextView tv && !TextUtils.isEmpty(tv.getText())) {
                return tv;
            }
            if (view instanceof ViewGroup vg) {
                for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                    TextView found = findFirstTextView(vg.getChildAt(i), depth + 1);
                    if (found != null) {
                        return found;
                    }
                }
            }
            return null;
        }
    }

    @NonNull
    private static View buildConsistentNativeRow(
            @NonNull Context context,
            @NonNull NativeRowMetrics metrics,
            @Nullable Drawable icon,
            @NonNull String title,
            @Nullable String secondaryText,
            boolean showChevron,
            @Nullable View endView,
            @NonNull View.OnClickListener onClick
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(null);
        row.setMinimumHeight(metrics.rowHeightPx);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                metrics.rowHeightPx
        ));
        row.setPaddingRelative(metrics.paddingStartPx, 0, metrics.paddingEndPx, 0);

        int ripple = ThemeUtils.getThemeResourceId(context, android.R.attr.selectableItemBackground);
        if (ripple != 0) {
            try {
                row.setForeground(context.getDrawable(ripple));
            } catch (RuntimeException ignored) {
            }
        }

        ImageView iconView = new ImageView(context);
        iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (icon != null) {
            Drawable d = icon.mutate();
            d.setAlpha(255);
            iconView.setImageDrawable(d);
            iconView.setImageTintList(ColorStateList.valueOf(metrics.textColor));
            iconView.setVisibility(View.VISIBLE);
        } else {
            iconView.setVisibility(View.INVISIBLE);
        }
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                metrics.iconSizePx,
                metrics.iconSizePx
        );
        iconLp.setMarginEnd(metrics.iconTextGapPx);
        row.addView(iconView, iconLp);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextColor(metrics.textColor);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_PX, metrics.textSizePx);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        if (metrics.typeface != null) {
            titleView.setTypeface(metrics.typeface);
        }
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        titleLp.setMarginEnd(dp(context, 12));
        row.addView(titleView, titleLp);

        if (endView != null) {
            LinearLayout.LayoutParams endLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            endLp.gravity = Gravity.CENTER_VERTICAL;
            row.addView(endView, endLp);
        } else {
            int mutedColor = withAlpha(metrics.textColor, 0.7f);
            if (!TextUtils.isEmpty(secondaryText)) {
                TextView secView = new TextView(context);
                secView.setText(secondaryText);
                secView.setTextColor(mutedColor);
                secView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                secView.setSingleLine(true);
                if (metrics.typeface != null) {
                    secView.setTypeface(metrics.typeface);
                }
                LinearLayout.LayoutParams secLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                if (showChevron) {
                    secLp.setMarginEnd(dp(context, 6));
                }
                row.addView(secView, secLp);
            }
            if (showChevron) {
                Drawable chevron = resolveDrawable(context,
                        "yt_outline_experimental_chevron_right_vd_theme_24",
                        "yt_outline_chevron_right_black_24",
                        "quantum_ic_chevron_right_white_24");
                if (chevron != null) {
                    ImageView chevronView = new ImageView(context);
                    Drawable cd = chevron.mutate();
                    cd.setAlpha(255);
                    chevronView.setImageDrawable(cd);
                    chevronView.setImageTintList(ColorStateList.valueOf(mutedColor));
                    chevronView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    int size = dp(context, 20);
                    row.addView(chevronView, new LinearLayout.LayoutParams(size, size));
                }
            }
        }

        row.setClickable(true);
        row.setOnClickListener(onClick);
        return row;
    }

    private static View createNativeDivider(@NonNull Context context, int baseColor) {
        View divider = new View(context);
        divider.setBackgroundColor(withAlpha(baseColor, 0.10f));
        divider.setLayoutParams(dividerParams(context));
        return divider;
    }

    private static Switch createNativeSwitch(@NonNull Context context, boolean checked) {
        Switch sw = new Switch(context);
        applyYouTubeSwitchStyle(sw, context);
        sw.setChecked(checked);
        sw.setFocusable(false);
        return sw;
    }

    /**
     * Applies YouTube's exact 40x24dp native pill switch geometry and palette
     * (identical to official Morphe CaptionMenu.applySwitchStyle).
     */
    private static void applyYouTubeSwitchStyle(@NonNull Switch toggle, @NonNull Context context) {
        final int fg = ThemeUtils.getAppForegroundColor();
        final boolean isDark = (Color.red(fg) + Color.green(fg) + Color.blue(fg)) > 382;
        final int activeTrack = isDark
                ? switchColor(context, "yt_ref_color_constants_baseline_opaque_white1_overlay10", 0xFFE6E6E6)
                : 0xFF0F0F0F;
        final int thumbColor = isDark
                ? switchColor(context, "yt_ref_color_constants_baseline_opaque_black3_overlay10", 0xFF272727)
                : 0xFFFFFFFF;
        final int inactiveTrack = isDark
                ? switchColor(context, "yt_ref_color_constants_default_grey50", 0xFF717171)
                : 0xFF909090;

        final int[][] states = {{android.R.attr.state_checked}, {}};

        int thumbSize = dp(context, 18);
        LayerDrawable thumb = new LayerDrawable(new Drawable[]{
                createSwitchPillShape(context, 18f, 18f, ColorStateList.valueOf(thumbColor))
        });
        thumb.setLayerSize(0, thumbSize, thumbSize);
        thumb.setLayerGravity(0, Gravity.CENTER);

        Drawable.ConstantState thumbState = thumb.getConstantState();
        LayerDrawable closedThumb = thumbState != null
                ? (LayerDrawable) thumbState.newDrawable().mutate()
                : thumb;
        final int closedInset = dpFloat(context, 1.5f);
        closedThumb.setLayerInset(0, closedInset, 0, -closedInset, 0);

        final boolean rtl = context.getResources().getConfiguration().getLayoutDirection()
                == View.LAYOUT_DIRECTION_RTL;
        StateListDrawable thumbStates = new StateListDrawable();
        thumbStates.addState(states[0], rtl ? closedThumb : thumb);
        thumbStates.addState(states[1], rtl ? thumb : closedThumb);

        int dp1 = dp(context, 1);
        toggle.setThumbDrawable(new InsetDrawable(thumbStates, dp1, 0, dp1, 0));
        toggle.setThumbTintList(null);

        GradientDrawable track = createSwitchPillShape(
                context,
                37f,
                22f,
                new ColorStateList(states, new int[]{activeTrack, inactiveTrack})
        );
        toggle.setTrackDrawable(new InsetDrawable(track, closedInset, dp1, closedInset, dp1));
        toggle.setTrackTintList(null);
        toggle.setSwitchMinWidth(dp(context, 40));
        toggle.setShowText(false);
    }

    private static int switchColor(@NonNull Context context, @NonNull String name, int fallback) {
        final int id = ResourceUtils.getIdentifier(ResourceType.COLOR, name);
        return id == 0 ? fallback : context.getColor(id);
    }

    private static GradientDrawable createSwitchPillShape(
            @NonNull Context context,
            float widthDp,
            float heightDp,
            @NonNull ColorStateList colors
    ) {
        GradientDrawable shape = new GradientDrawable();
        int widthPx = dpFloat(context, widthDp);
        int heightPx = dpFloat(context, heightDp);
        shape.setSize(widthPx, heightPx);
        shape.setCornerRadius(heightPx / 2f);
        shape.setColor(colors);
        return shape;
    }

    private static int dp(@NonNull Context context, int valueDp) {
        return Math.max(1, Math.round(valueDp * context.getResources().getDisplayMetrics().density));
    }

    private static int dpFloat(@NonNull Context context, float valueDp) {
        return Math.max(1, Math.round(valueDp * context.getResources().getDisplayMetrics().density));
    }

    // =========================================================================
    // Direct 0ms Morphe & Native Player Actions (via reflection)
    // =========================================================================

    private static boolean isMorpheCustomQueueEnabled() {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.patches.AddToQueuePatch");
            Method m = cls.getMethod("isCustomQueueEnabled");
            return Boolean.TRUE.equals(m.invoke(null));
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static void triggerMorpheAddToQueue(@NonNull String videoId) {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.patches.AddToQueuePatch");
            Method m = cls.getMethod("flyoutButtonClickLogic", String.class, String.class);
            m.invoke(null, "QUEUE_PLAY_LAST", videoId);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus AddToQueue trigger failed: " + e.getMessage());
        }
    }

    private static boolean isMorpheVideoEffectsAvailable() {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.shared.patches.VideoEffectsPatch");
            Method m = cls.getMethod("isPatchIncluded");
            return Boolean.TRUE.equals(m.invoke(null));
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static void openMorpheVideoEffectDialog(@NonNull Context context) {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.videoplayer.VideoEffectFlyoutButton");
            Method m = cls.getDeclaredMethod("showDialog", Context.class);
            m.setAccessible(true);
            m.invoke(null, context);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus VideoEffect trigger failed: " + e.getMessage());
        }
    }

    private static boolean isMorpheOnTheGoAvailable() {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.patches.onthego.OnTheGoPatch");
            Method m = cls.getMethod("isPatchIncluded");
            return Boolean.TRUE.equals(m.invoke(null));
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static void openMorpheOnTheGoSheet() {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.patches.onthego.OnTheGoSheet");
            Method m = cls.getDeclaredMethod("show");
            m.setAccessible(true);
            m.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus OnTheGo trigger failed: " + e.getMessage());
        }
    }

    @Nullable
    private static Drawable resolveMorpheQueueDrawable(@NonNull Context context) {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.patches.AddToQueuePatch");
            Field f = cls.getDeclaredField("queueButtonDrawable");
            f.setAccessible(true);
            Object val = f.get(null);
            if (val instanceof Drawable d) {
                Drawable.ConstantState cs = d.getConstantState();
                return cs != null ? cs.newDrawable(context.getResources()).mutate() : d.mutate();
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        try {
            Class<?> qm = Class.forName("app.morphe.extension.youtube.patches.PlaylistPatch$QueueManager");
            Object[] constants = qm.getEnumConstants();
            if (constants != null) {
                for (Object constant : constants) {
                    if (constant instanceof Enum<?> e && "OPEN_QUEUE".equals(e.name())) {
                        Field idField = qm.getField("drawableId");
                        int drawableId = idField.getInt(constant);
                        if (drawableId != 0) {
                            Drawable d = context.getDrawable(drawableId);
                            if (d != null) {
                                return d;
                            }
                        }
                        break;
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return resolveDrawable(context,
                "yt_outline_experimental_playlist_vd_theme_24",
                "yt_outline_list_play_arrow_black_24",
                "yt_outline_experimental_playlist_add_vd_theme_24",
                "morphe_ic_queue");
    }

    @Nullable
    private static String getCurrentQualityLabel(@NonNull Context context) {
        try {
            Class<?> vi = Class.forName("app.morphe.extension.youtube.patches.VideoInformation");
            Method getQuality = vi.getMethod("getCurrentQuality");
            Object quality = getQuality.invoke(null);
            if (quality != null) {
                Method getName = quality.getClass().getMethod("patch_getQualityName");
                Object name = getName.invoke(quality);
                if (name instanceof String s && !s.isEmpty()) {
                    return s;
                }
                Method getRes = quality.getClass().getMethod("patch_getResolution");
                Object resObj = getRes.invoke(quality);
                if (resObj instanceof Integer res && res > 0) {
                    return res + "p";
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return resolveString(context, "quality_auto", "Auto");
    }

    private static boolean openMorpheVideoQualityDialog(@NonNull Context context) {
        try {
            Class<?> vi = Class.forName("app.morphe.extension.youtube.patches.VideoInformation");
            Object qualities = vi.getMethod("getCurrentQualities").invoke(null);
            if (qualities == null) {
                return false;
            }
            Class<?> cls = Class.forName("app.morphe.extension.youtube.videoplayer.VideoQualityDialogButton");
            Method m = cls.getDeclaredMethod("showVideoQualityDialog", Context.class);
            m.setAccessible(true);
            m.invoke(null, context);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus direct Quality dialog unavailable: " + e.getMessage());
            return false;
        }
    }

    @NonNull
    private static String getCurrentPlaybackSpeedLabel() {
        try {
            Class<?> vi = Class.forName("app.morphe.extension.youtube.patches.VideoInformation");
            Object val = vi.getMethod("getPlaybackSpeed").invoke(null);
            if (val instanceof Float f && f > 0f) {
                return SPEED_FORMAT.format(f);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return "1.0";
    }

    private static boolean openMorphePlaybackSpeedDialog(@NonNull Context context) {
        try {
            boolean useOld = false;
            try {
                Class<?> settingsCls = Class.forName("app.morphe.extension.youtube.settings.Settings");
                Object setting = settingsCls.getField("RESTORE_OLD_SPEED_MENU").get(null);
                if (setting != null) {
                    useOld = Boolean.TRUE.equals(setting.getClass().getMethod("get").invoke(setting));
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }

            Class<?> speedCls = Class.forName(
                    "app.morphe.extension.youtube.patches.playback.speed.CustomPlaybackSpeedPatch"
            );
            if (useOld) {
                speedCls.getMethod("showOldPlaybackSpeedMenu").invoke(null);
            } else {
                speedCls.getMethod("showModernCustomPlaybackSpeedDialog", Context.class).invoke(null, context);
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus direct PlaybackSpeed dialog unavailable: " + e.getMessage());
            return false;
        }
    }

    private static boolean isLoopVideoEnabled() {
        if (cachedLoopVideoState != null) {
            return cachedLoopVideoState;
        }
        try {
            Class<?> lc = Class.forName("app.morphe.extension.youtube.patches.LoopCountPatch");
            Object res = lc.getMethod("isLoopVideoEnabled").invoke(null);
            if (res instanceof Boolean b) {
                return b;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        try {
            Class<?> settingsCls = Class.forName("app.morphe.extension.youtube.settings.Settings");
            Object setting = settingsCls.getField("LOOP_VIDEO").get(null);
            if (setting != null) {
                return Boolean.TRUE.equals(setting.getClass().getMethod("get").invoke(setting));
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return false;
    }

    private static boolean setLoopVideoEnabled(boolean enable) {
        try {
            Class<?> lc = Class.forName("app.morphe.extension.youtube.patches.LoopCountPatch");
            Method setMode = lc.getDeclaredMethod("setAppRepeatMode", int.class);
            setMode.setAccessible(true);
            Object ok = setMode.invoke(null, enable ? 2 : 0);
            Logger.printDebug(() -> "UnifiedMenus setLoopVideoEnabled(" + enable + ") LoopCountPatch=" + ok);
            if (Boolean.TRUE.equals(ok)) {
                return true;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus setLoopVideoEnabled(" + enable + ") err=" + e);
        }
        return false;
    }

    @Nullable
    private static Context resolveAppContext(@Nullable Context context) {
        Context ctx = context != null ? context : currentActivityRef.get();
        if (ctx == null) {
            return null;
        }
        Context app = ctx.getApplicationContext();
        return app != null ? app : ctx;
    }

    private static void hydratePersistedToggleStates(@NonNull Context context) {
        Boolean ambient = readPersistedToggleState(context, PREF_KEY_AMBIENT_MODE);
        if (ambient != null) {
            cachedAmbientModeState = ambient;
        }
        Boolean stable = readPersistedToggleState(context, PREF_KEY_STABLE_VOLUME);
        if (stable != null) {
            cachedStableVolumeState = stable;
        }
        Logger.printDebug(() -> "UnifiedMenus hydrated persisted states ambient=" + cachedAmbientModeState
                + " stable=" + cachedStableVolumeState);
    }

    private static void setAmbientModeState(@Nullable Context context, boolean enabled) {
        cachedAmbientModeState = enabled;
        persistToggleState(context, PREF_KEY_AMBIENT_MODE, enabled);
    }

    private static void setStableVolumeState(@Nullable Context context, boolean enabled) {
        cachedStableVolumeState = enabled;
        persistToggleState(context, PREF_KEY_STABLE_VOLUME, enabled);
    }

    private static void persistToggleState(@Nullable Context context, @NonNull String key, boolean value) {
        Context appCtx = resolveAppContext(context);
        if (appCtx == null) {
            return;
        }
        try {
            SharedPreferences prefs = appCtx.getSharedPreferences(STATE_PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(key, value).apply();
            Logger.printDebug(() -> "UnifiedMenus persisted " + key + "=" + value);
        } catch (RuntimeException ex) {
            Logger.printDebug(() -> "UnifiedMenus persistToggleState err key=" + key + " ex=" + ex);
        }
    }

    @Nullable
    private static Boolean readPersistedToggleState(@NonNull Context context, @NonNull String key) {
        Context appCtx = resolveAppContext(context);
        if (appCtx == null) {
            return null;
        }
        try {
            SharedPreferences prefs = appCtx.getSharedPreferences(STATE_PREFS_NAME, Context.MODE_PRIVATE);
            if (prefs.contains(key)) {
                return prefs.getBoolean(key, false);
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    private static boolean isMorpheBooleanSettingTrue(@NonNull String... fieldNames) {
        try {
            Class<?> settingsCls = Class.forName("app.morphe.extension.youtube.settings.Settings");
            for (String fieldName : fieldNames) {
                try {
                    Object setting = settingsCls.getField(fieldName).get(null);
                    if (setting != null && Boolean.TRUE.equals(setting.getClass().getMethod("get").invoke(setting))) {
                        return true;
                    }
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return false;
    }

    private static boolean isAmbientModeEnabled(@NonNull Context context) {
        if (isMorpheBooleanSettingTrue("DISABLE_AMBIENT_MODE")) {
            return false;
        }
        if (cachedAmbientModeState != null) {
            return cachedAmbientModeState;
        }
        Boolean persisted = readPersistedToggleState(context, PREF_KEY_AMBIENT_MODE);
        if (persisted != null) {
            cachedAmbientModeState = persisted;
            return persisted;
        }
        Boolean prefVal = readYouTubeBooleanPref(
                context,
                "cinematic_lighting_enabled",
                "ambient_mode_enabled",
                "ambient_mode"
        );
        if (prefVal != null) {
            cachedAmbientModeState = prefVal;
            return prefVal;
        }
        // YouTube enables Ambient mode by default when no explicit off state has been observed yet.
        return true;
    }

    private static boolean isStableVolumeEnabled(@NonNull Context context) {
        if (isMorpheBooleanSettingTrue("DISABLE_DRC_AUDIO", "DISABLE_STABLE_VOLUME")) {
            return false;
        }
        if (cachedStableVolumeState != null) {
            return cachedStableVolumeState;
        }
        Boolean persisted = readPersistedToggleState(context, PREF_KEY_STABLE_VOLUME);
        if (persisted != null) {
            cachedStableVolumeState = persisted;
            return persisted;
        }
        Boolean prefVal = readYouTubeBooleanPref(
                context,
                "drc_audio",
                "stable_volume_enabled",
                "stable_volume"
        );
        if (prefVal != null) {
            cachedStableVolumeState = prefVal;
            return prefVal;
        }
        // YouTube enables Stable volume by default when no explicit off state has been observed yet.
        return true;
    }

    @Nullable
    private static Boolean readYouTubeBooleanPref(@NonNull Context context, String... keys) {
        Context appCtx = resolveAppContext(context);
        if (appCtx == null) {
            return null;
        }
        String[] prefNames = {"youtube", appCtx.getPackageName() + "_preferences"};
        for (String prefName : prefNames) {
            try {
                SharedPreferences prefs = appCtx.getSharedPreferences(prefName, Context.MODE_PRIVATE);
                for (String key : keys) {
                    if (prefs.contains(key)) {
                        return prefs.getBoolean(key, false);
                    }
                }
            } catch (RuntimeException ignored) {
            }
        }
        return null;
    }

    private static boolean tryTriggerCachedActionInPlace(@NonNull String actionId) {
        if (isStatefulToggleAction(actionId) || ACTION_MORE.equals(actionId)) {
            return false;
        }
        syncCacheForCurrentVideo();
        Object cachedCmd = cachedCommands.get(actionId);
        Object router = cachedCommandRouterRef.get();
        Method exec = cachedRouterExecuteMethod;
        if (cachedCmd != null && router != null && exec != null) {
            try {
                exec.invoke(router, cachedCmd, new HashMap<String, Object>());
                Logger.printDebug(() -> "UnifiedMenus triggered cached CommandRouter action=" + actionId);
                return true;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                cachedCommands.remove(actionId);
            }
        }
        return false;
    }

    private static void armKeepUnifiedMenuOpen(long durationMs) {
        long until = SystemClock.uptimeMillis() + durationMs;
        if (until > keepUnifiedMenuOpenUntilMs) {
            keepUnifiedMenuOpenUntilMs = until;
        }
    }

    private static boolean fragmentOwnsDialog(@NonNull Object fragment, @NonNull Dialog targetDialog) {
        try {
            Method getDialog = fragment.getClass().getMethod("getDialog");
            Object d = getDialog.invoke(fragment);
            if (d == targetDialog) {
                return true;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        Class<?> cls = fragment.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                if (Dialog.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        if (f.get(fragment) == targetDialog) {
                            return true;
                        }
                    } catch (IllegalAccessException | RuntimeException ignored) {
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    private static void cloakTemporaryColdDialog(@NonNull Dialog dialog) {
        try {
            Window w = dialog.getWindow();
            if (w != null) {
                w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                w.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
                w.setDimAmount(0f);
                View decor = w.getDecorView();
                if (decor != null) {
                    decor.setAlpha(0f);
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void revealTemporaryColdDialog(@NonNull Dialog dialog) {
        try {
            Window w = dialog.getWindow();
            if (w != null) {
                w.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
                View decor = w.getDecorView();
                if (decor != null) {
                    decor.setAlpha(1f);
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void triggerToggleActionKeepingMenuOpen(@NonNull String actionId, boolean desiredState) {
        armKeepUnifiedMenuOpen(2600L);
        startColdTrigger(actionId, true, true, desiredState);
    }

    // =========================================================================
    // Direct Cached Command + Deterministic Single-Item On-Demand Trigger
    // =========================================================================

    private static void triggerNativeAction(@NonNull String actionId, boolean livesInMoreSubmenu) {
        // 1. Instant 0ms direct execution via CommandRouter for stateless sheets on the same video.
        if (tryTriggerCachedActionInPlace(actionId)) {
            return;
        }

        // 2. Cold fallback: wait 1 frame so the unified three-dot sheet is completely dismissed.
        MAIN_HANDLER.postDelayed(() -> startColdTrigger(actionId, livesInMoreSubmenu, false, null), 60L);
    }

    private static void startColdTrigger(
            @NonNull String actionId,
            boolean livesInMoreSubmenu,
            boolean keepUnifiedOpen,
            @Nullable Boolean desiredState
    ) {
        cancelPendingColdFinish();
        dismissTrackedColdTempDialogs();
        clearColdTriggerState();

        pendingColdAction = actionId;
        pendingColdNeedsMore = livesInMoreSubmenu;
        pendingColdMoreTriggered = false;
        pendingColdKeepUnifiedOpen = keepUnifiedOpen;
        pendingColdDesiredState = desiredState;
        coldActionDispatched = false;

        coldTimeoutRunnable = () -> {
            Logger.printDebug(() -> "UnifiedMenus coldTrigger TIMEOUT action=" + pendingColdAction
                    + " moreTriggered=" + pendingColdMoreTriggered);
            dismissTrackedColdTempDialogs();
            clearColdTriggerState();
        };
        MAIN_HANDLER.postDelayed(coldTimeoutRunnable, COLD_TRIGGER_TIMEOUT_MS + 900L);

        View gearBtn = findPlayerOverflowButton();
        Logger.printDebug(() -> "UnifiedMenus startColdTrigger action=" + actionId
                + " needsMore=" + livesInMoreSubmenu
                + " keepOpen=" + keepUnifiedOpen
                + " gearBtn=" + (gearBtn != null
                ? (gearBtn.getClass().getSimpleName() + " vis=" + gearBtn.getVisibility()
                + " clickable=" + gearBtn.isClickable() + " hasL=" + gearBtn.hasOnClickListeners())
                : "null"));

        if (gearBtn != null) {
            clickGearButtonNow(gearBtn);
            return;
        }

        // YouTube lazily inflates the player overlay ViewStub (including player_overflow_button)
        // only after the video surface is tapped once. Tap the player container directly on
        // MainActivity (bypasses any open bottom-sheet dialog window) and wait for gearBtn.
        View playerTarget = findPlayerSurfaceTapTarget();
        Logger.printDebug(() -> "UnifiedMenus gearBtn null; tapping playerTarget="
                + (playerTarget != null ? playerTarget.getClass().getSimpleName() : "null"));
        if (playerTarget == null) {
            clearColdTriggerState();
            return;
        }
        dispatchSyntheticTap(playerTarget);
        pollForGearButtonAndClick(actionId, 0);
    }

    private static void clickGearButtonNow(@NonNull View gearBtn) {
        int prevVis = gearBtn.getVisibility();
        float prevAlpha = gearBtn.getAlpha();
        boolean temporarilyRevealed = false;
        if (prevVis != View.VISIBLE) {
            gearBtn.setAlpha(0f);
            gearBtn.setVisibility(View.VISIBLE);
            temporarilyRevealed = true;
        }
        boolean clicked = false;
        try {
            clicked = gearBtn.performClick();
            if (!clicked) {
                clicked = gearBtn.callOnClick();
            }
            if (!clicked) {
                clicked = dispatchSyntheticTap(gearBtn);
            }
        } finally {
            if (temporarilyRevealed) {
                gearBtn.setVisibility(prevVis);
                gearBtn.setAlpha(prevAlpha);
            }
        }
        final boolean clickResult = clicked;
        Logger.printDebug(() -> "UnifiedMenus startColdTrigger gearBtn click=" + clickResult);
    }

    private static void pollForGearButtonAndClick(@NonNull String expectedAction, int attempt) {
        MAIN_HANDLER.postDelayed(() -> {
            if (!expectedAction.equals(pendingColdAction) || coldActionDispatched) {
                return;
            }
            View gearBtn = findPlayerOverflowButton();
            if (gearBtn != null) {
                Logger.printDebug(() -> "UnifiedMenus gearBtn appeared on attempt=" + attempt
                        + " cls=" + gearBtn.getClass().getSimpleName());
                clickGearButtonNow(gearBtn);
                return;
            }
            if (attempt < 14) {
                pollForGearButtonAndClick(expectedAction, attempt + 1);
            } else {
                Logger.printDebug(() -> "UnifiedMenus gearBtn never appeared after player tap");
                clearColdTriggerState();
            }
        }, 40L);
    }

    @Nullable
    private static View findPlayerSurfaceTapTarget() {
        Activity act = currentActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return null;
        }
        Resources res = act.getResources();
        String pkg = act.getPackageName();
        String[] playerIds = {
                "player_overlays",
                "watch_player",
                "player_view",
                "player_fragment_container",
                "next_gen_watch_layout"
        };
        for (String name : playerIds) {
            int id = res.getIdentifier(name, "id", pkg);
            if (id != 0) {
                View v = act.findViewById(id);
                if (v != null && v.isAttachedToWindow() && v.getWidth() > 0 && v.getHeight() > 0) {
                    return v;
                }
            }
        }
        Window w = act.getWindow();
        View decor = w != null ? w.getDecorView() : null;
        return findVideoSurfaceRecursive(decor, 0);
    }

    @Nullable
    private static View findVideoSurfaceRecursive(@Nullable View view, int depth) {
        if (view == null || depth > 14 || view.getVisibility() != View.VISIBLE) {
            return null;
        }
        if ((view instanceof android.view.SurfaceView || view instanceof android.view.TextureView)
                && view.getWidth() > 100 && view.getHeight() > 100) {
            ViewParent p = view.getParent();
            return (p instanceof View pv) ? pv : view;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                View found = findVideoSurfaceRecursive(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Polls a cloaked temporary Gear / More dialog and clicks the real laid-out native row once
     * mounted. Single deterministic path with zero mid-layout race conditions.
     */
    private static void scheduleColdSheetPoll(@NonNull Dialog dialog) {
        stopColdPoll();
        final WeakReference<Dialog> dlgRef = new WeakReference<>(dialog);
        final int[] pollCount = {0};
        final int[] moreClickPoll = {-1};
        coldPollRunnable = new Runnable() {
            @Override
            public void run() {
                String wanted = pendingColdAction;
                if (wanted == null || coldActionDispatched) {
                    stopColdPoll();
                    return;
                }
                Dialog dlg = dlgRef.get();
                if (dlg == null || !dlg.isShowing()) {
                    return;
                }
                Window w = dlg.getWindow();
                View decor = w != null ? w.getDecorView() : null;
                if (decor == null) {
                    MAIN_HANDLER.postDelayed(this, COLD_POLL_INTERVAL_MS);
                    return;
                }
                if (decor.getAlpha() > 0f) {
                    decor.setAlpha(0f);
                }
                pollCount[0]++;

                Context ctx = getUiContext(decor);
                if (ctx == null) {
                    ctx = decor.getContext();
                }

                // 1. Check if the target row itself is mounted & laid out in this sheet.
                List<String> targetLabels = getLabelsForAction(ctx, wanted);
                View targetRow = findClickableRowByLabels(decor, targetLabels);
                if (targetRow != null && targetRow.getWidth() > 0 && targetRow.getHeight() > 0) {
                    Set<String> allTexts = new LinkedHashSet<>();
                    collectTextRecursive(decor, allTexts, 0);
                    observeLiveMoreStatesFromLabels(ctx, new ArrayList<>(allTexts), wanted);

                    Set<String> rowTexts = new LinkedHashSet<>();
                    collectTextRecursive(targetRow, rowTexts, 0);
                    Boolean preToggleState = extractSwitchStateFromTexts(rowTexts);

                    Logger.printDebug(() -> "UnifiedMenus coldPoll#" + pollCount[0]
                            + " FOUND target=" + wanted
                            + " preState=" + preToggleState
                            + " size=" + targetRow.getWidth() + "x" + targetRow.getHeight()
                            + " row=" + targetRow.getClass().getName());
                    completeColdTriggerWithRowClick(dlg, targetRow, preToggleState);
                    return;
                }

                // 2. Otherwise, if target lives inside the "More" submenu, click the laid-out "More" row.
                if (pendingColdNeedsMore) {
                    boolean canClickMore = !pendingColdMoreTriggered
                            || (moreClickPoll[0] > 0 && (pollCount[0] - moreClickPoll[0]) == 6);
                    if (canClickMore) {
                        List<String> moreLabels = getLabelsForAction(ctx, ACTION_MORE);
                        View moreRow = findClickableRowByLabels(decor, moreLabels);
                        if (moreRow != null && moreRow.getWidth() > 0 && moreRow.getHeight() > 0) {
                            boolean isRetry = pendingColdMoreTriggered;
                            Logger.printDebug(() -> "UnifiedMenus coldPoll#" + pollCount[0]
                                    + (isRetry ? " RETRY" : " FOUND")
                                    + " More row=" + moreRow.getClass().getName()
                                    + " size=" + moreRow.getWidth() + "x" + moreRow.getHeight());
                            pendingColdMoreTriggered = true;
                            moreClickPoll[0] = pollCount[0];
                            clickMenuRowView(moreRow, isRetry);
                            MAIN_HANDLER.postDelayed(this, 55L);
                            return;
                        }
                    }
                    // Scroll list down once if "More" is offscreen at the bottom.
                    if (!pendingColdMoreTriggered && pollCount[0] == 4) {
                        View list = findMenuListView(decor);
                        if (list != null) {
                            list.scrollBy(0, dp(ctx, 400));
                        }
                    }
                }

                if (pollCount[0] == 1 || pollCount[0] == 6 || pollCount[0] == 16) {
                    Logger.printDebug(() -> {
                        Set<String> seen = new LinkedHashSet<>();
                        collectTextRecursive(decor, seen, 0);
                        return "UnifiedMenus coldPoll#" + pollCount[0] + " wanted=" + wanted
                                + " moreTriggered=" + pendingColdMoreTriggered + " texts=" + seen;
                    });
                }

                if (pollCount[0] < 32) {
                    MAIN_HANDLER.postDelayed(this, COLD_POLL_INTERVAL_MS);
                }
            }
        };
        MAIN_HANDLER.postDelayed(coldPollRunnable, 35L);
    }

    @Nullable
    private static Boolean extractSwitchStateFromTexts(@NonNull Set<String> texts) {
        for (String raw : texts) {
            Boolean st = parseSwitchStateFromLabel(raw.toLowerCase(Locale.ROOT).trim());
            if (st != null) {
                return st;
            }
        }
        return null;
    }

    private static void completeColdTriggerWithRowClick(
            @NonNull Dialog sourceDialog,
            @NonNull View targetRow,
            @Nullable Boolean preToggleState
    ) {
        String action = pendingColdAction;
        if (action == null || coldActionDispatched) {
            return;
        }
        final Boolean desiredState = pendingColdDesiredState;
        final boolean keepUnifiedOpen = pendingColdKeepUnifiedOpen;
        Logger.printDebug(() -> "UnifiedMenus completeColdTriggerWithRowClick action=" + action
                + " keepOpen=" + keepUnifiedOpen
                + " preState=" + preToggleState
                + " desired=" + desiredState
                + " row=" + targetRow.getClass().getName());
        coldActionDispatched = true;
        List<Dialog> tempDialogsSnapshot = snapshotColdTempDialogs();
        clearColdTriggerState();

        if (keepUnifiedOpen) {
            armKeepUnifiedMenuOpen(1200L);
        }

        Context rowCtx = targetRow.getContext();

        // If YouTube is already in the exact desired toggle state, do not click backwards.
        if (preToggleState != null
                && desiredState != null
                && isStatefulToggleAction(action)
                && preToggleState.booleanValue() == desiredState.booleanValue()) {
            Logger.printDebug(() -> "UnifiedMenus toggle already in desired state action=" + action
                    + " state=" + desiredState + "; skipping redundant click");
            recordConfirmedToggleState(rowCtx, action, desiredState);
            syncActiveToggleSwitch(action, desiredState);
            finishColdTempDialogs(sourceDialog, tempDialogsSnapshot, keepUnifiedOpen, action, 0);
            return;
        }

        // Sync and persist our open unified switch with YouTube's actual post-toggle state.
        if (isStatefulToggleAction(action)) {
            Boolean expectedPostState = preToggleState != null ? !preToggleState : desiredState;
            if (expectedPostState != null) {
                recordConfirmedToggleState(rowCtx, action, expectedPostState);
                syncActiveToggleSwitch(action, expectedPostState);
            }
        }

        clickMenuRowView(targetRow, false);
        finishColdTempDialogs(sourceDialog, tempDialogsSnapshot, keepUnifiedOpen, action, 0);
    }

    private static void recordConfirmedToggleState(
            @Nullable Context context,
            @NonNull String action,
            boolean state
    ) {
        if (ACTION_LOOP_VIDEO.equals(action)) {
            cachedLoopVideoState = state;
        } else if (ACTION_AMBIENT_MODE.equals(action)) {
            setAmbientModeState(context, state);
        } else if (ACTION_STABLE_VOLUME.equals(action)) {
            setStableVolumeState(context, state);
        }
    }

    private static void finishColdTempDialogs(
            @Nullable Dialog latestTempDlg,
            @NonNull List<Dialog> tempDialogsSnapshot,
            boolean keepUnifiedOpen,
            @NonNull String action,
            int stage
    ) {
        cancelPendingColdFinish();
        PopupWindow tempPopup = coldTempPopupRef.get();
        long delayMs;
        if (keepUnifiedOpen) {
            // Give YouTube's Litho/RxJava toggle command plenty of time to commit before cleaning up.
            delayMs = 280L;
        } else {
            delayMs = stage == 0 ? 150L : (stage == 1 ? 160L : 200L);
        }

        coldFinishRunnable = () -> {
            coldFinishRunnable = null;
            Dialog unifiedDialog = activeUnifiedDialogRef.get();

            // Always dismiss older intermediate dialogs (e.g., Gear sheet behind More sheet).
            for (Dialog d : tempDialogsSnapshot) {
                if (d == null || d == unifiedDialog || d == latestTempDlg || !d.isShowing()) {
                    continue;
                }
                try {
                    d.dismiss();
                } catch (RuntimeException ignored) {
                }
            }

            if (latestTempDlg != null && latestTempDlg != unifiedDialog && latestTempDlg.isShowing()) {
                if (!keepUnifiedOpen && isSubpickerAction(action)) {
                    if (sheetSwappedToSubpicker(latestTempDlg, action)) {
                        Logger.printDebug(() -> "UnifiedMenus revealing swapped subpicker action=" + action
                                + " stage=" + stage);
                        revealTemporaryColdDialog(latestTempDlg);
                        return;
                    }
                    if (stage < 2) {
                        finishColdTempDialogs(latestTempDlg, Collections.emptyList(), false, action, stage + 1);
                        return;
                    }
                }
                try {
                    latestTempDlg.dismiss();
                } catch (RuntimeException ignored) {
                }
            }
            if (tempPopup != null && tempPopup.isShowing()) {
                try {
                    tempPopup.dismiss();
                } catch (RuntimeException ignored) {
                }
            }
        };
        MAIN_HANDLER.postDelayed(coldFinishRunnable, delayMs);
    }

    private static boolean isSubpickerAction(@NonNull String action) {
        return ACTION_SLEEP_TIMER.equals(action)
                || ACTION_CAPTIONS.equals(action)
                || ACTION_QUALITY.equals(action)
                || ACTION_PLAYBACK_SPEED.equals(action);
    }

    private static void cancelPendingColdFinish() {
        if (coldFinishRunnable != null) {
            MAIN_HANDLER.removeCallbacks(coldFinishRunnable);
            coldFinishRunnable = null;
        }
    }

    private static boolean sheetSwappedToSubpicker(@NonNull Dialog dialog, @NonNull String action) {
        if (!ACTION_SLEEP_TIMER.equals(action)
                && !ACTION_CAPTIONS.equals(action)
                && !ACTION_QUALITY.equals(action)
                && !ACTION_PLAYBACK_SPEED.equals(action)) {
            return false;
        }
        Window w = dialog.getWindow();
        View decor = w != null ? w.getDecorView() : null;
        if (decor == null) {
            return false;
        }
        Set<String> texts = new LinkedHashSet<>();
        collectTextRecursive(decor, texts, 0);
        for (String t : texts) {
            String s = t.toLowerCase(Locale.ROOT);
            if (ACTION_SLEEP_TIMER.equals(action)
                    && (s.contains("10 minutes") || s.contains("15 minutes")
                    || s.contains("30 minutes") || s.contains("end of video"))) {
                return true;
            }
            if (ACTION_CAPTIONS.equals(action)
                    && (s.contains("turn off captions") || s.contains("auto-generated")
                    || s.contains("english"))) {
                return true;
            }
        }
        return false;
    }

    @NonNull
    private static List<String> getLabelsForAction(@NonNull Context context, @NonNull String actionId) {
        Set<String> out = new LinkedHashSet<>();
        switch (actionId) {
            case ACTION_MORE -> {
                addLower(out, resolveString(context, "additional_settings", "additional_settings_title", "more_settings", ""));
                addLower(out, resolveString(context, "more", "overflow_more_settings", ""));
                out.add("more");
                out.add("additional settings");
                out.add("more settings");
            }
            case ACTION_LOOP_VIDEO -> {
                addLower(out, resolveString(context, "single_loop_title", "loop_video", ""));
                out.add("loop video");
            }
            case ACTION_AMBIENT_MODE -> {
                addLower(out, resolveString(context, "cinematic_lighting_title", "ambient_mode", ""));
                out.add("ambient mode");
            }
            case ACTION_STABLE_VOLUME -> {
                addLower(out, resolveString(context, "drc_audio_title", "stable_volume", ""));
                out.add("stable volume");
            }
            case ACTION_SLEEP_TIMER -> {
                addLower(out, resolveString(context, "sleep_timer_content_title", "sleep_timer", ""));
                out.add("sleep timer");
            }
            case ACTION_CAPTIONS -> {
                addLower(out, resolveString(context, "overflow_captions", ""));
                out.add("captions");
            }
            case ACTION_LOCK_SCREEN -> {
                addLower(out, resolveString(context, "lock_screen_title", "player_lock_screen", ""));
                out.add("lock screen");
            }
            case ACTION_QUALITY -> {
                addLower(out, resolveString(context, "quality_title", "video_quality_quick_menu_title", ""));
                out.add("quality");
            }
            case ACTION_PLAYBACK_SPEED -> {
                addLower(out, resolveString(context, "playback_rate_title", ""));
                out.add("playback speed");
            }
            default -> {
            }
        }
        return new ArrayList<>(out);
    }

    private static void addLower(@NonNull Set<String> out, @Nullable String value) {
        if (!TextUtils.isEmpty(value)) {
            String trimmed = value.toLowerCase(Locale.ROOT).trim();
            if (!trimmed.isEmpty()) {
                out.add(trimmed);
            }
        }
    }

    @Nullable
    private static View findClickableRowByLabels(@NonNull View root, @NonNull List<String> labels) {
        if (labels.isEmpty()) {
            return null;
        }
        View list = findMenuListView(root);
        if (list instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                View row = vg.getChildAt(i);
                if (row == null || row.getVisibility() != View.VISIBLE) {
                    continue;
                }
                Set<String> texts = new LinkedHashSet<>();
                collectTextRecursive(row, texts, 0);
                if (matchesAnyLabel(texts, labels)) {
                    return row;
                }
            }
        }
        return findViewByLabelsRecursive(root, labels, 0);
    }

    @Nullable
    private static View findViewByLabelsRecursive(
            @Nullable View view,
            @NonNull List<String> labels,
            int depth
    ) {
        if (view == null || depth > 12 || view.getVisibility() != View.VISIBLE) {
            return null;
        }
        Set<String> directTexts = new LinkedHashSet<>();
        if (view instanceof TextView tv && !TextUtils.isEmpty(tv.getText())) {
            directTexts.add(tv.getText().toString().trim());
        }
        if (!TextUtils.isEmpty(view.getContentDescription())) {
            directTexts.add(view.getContentDescription().toString().trim());
        }
        if (!directTexts.isEmpty() && matchesAnyLabel(directTexts, labels)) {
            View clickable = findNearestClickableRow(view);
            return clickable != null ? clickable : view;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                View found = findViewByLabelsRecursive(vg.getChildAt(i), labels, depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean matchesAnyLabel(@NonNull Set<String> rowTexts, @NonNull List<String> targets) {
        for (String raw : rowTexts) {
            String s = raw.toLowerCase(Locale.ROOT).trim();
            if (s.isEmpty()) {
                continue;
            }
            for (String target : targets) {
                if (s.equals(target)
                        || s.startsWith(target + " ")
                        || s.startsWith(target + ",")
                        || s.startsWith(target + "\n")) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nullable
    private static View findNearestClickableRow(@NonNull View view) {
        View cur = view;
        int hops = 0;
        while (cur != null && hops < 6) {
            if (cur.getParent() instanceof AdapterView<?>) {
                return cur;
            }
            if (cur.isClickable() && cur.hasOnClickListeners()) {
                return cur;
            }
            ViewParent p = cur.getParent();
            cur = (p instanceof View v) ? v : null;
            hops++;
        }
        return null;
    }

    private static void clickMenuRowView(@NonNull View row, boolean preferPerformClick) {
        try {
            // 1. If inside a classic ListView / AdapterView, fire performItemClick directly.
            ViewParent parent = row.getParent();
            if (parent instanceof AdapterView<?> av) {
                int pos = av.getPositionForView(row);
                if (pos != AdapterView.INVALID_POSITION) {
                    long id = av.getAdapter() != null ? av.getAdapter().getItemId(pos) : 0L;
                    if (av.performItemClick(row, pos, id)) {
                        Logger.printDebug(() -> "UnifiedMenus clickMenuRowView via AdapterView pos=" + pos);
                        return;
                    }
                }
            }

            // 2. For YouTube Litho RecyclerView rows, ElementsTapHandler runs through touch dispatch
            //    (OnTouchListener + ComponentHost.dispatchTouchEvent -> performClick). Dispatch a real
            //    synthetic tap on the laid-out clickable target first so both touch and click fire.
            View clickableChild = findClickableDescendant(row, 0);
            View tapTarget = (clickableChild != null && clickableChild.getWidth() > 0 && clickableChild.getHeight() > 0)
                    ? clickableChild
                    : row;

            if (!preferPerformClick && tapTarget.getWidth() > 0 && tapTarget.getHeight() > 0) {
                boolean tapped = dispatchSyntheticTap(tapTarget);
                Logger.printDebug(() -> "UnifiedMenus clickMenuRowView via syntheticTap handled=" + tapped
                        + " target=" + tapTarget.getClass().getSimpleName()
                        + " size=" + tapTarget.getWidth() + "x" + tapTarget.getHeight());
                if (tapped) {
                    return;
                }
            }

            // 3. Explicit performClick fallbacks (row, clickable descendant, CompoundButton, ancestor).
            if (clickableChild != null && clickableChild.performClick()) {
                Logger.printDebug(() -> "UnifiedMenus clickMenuRowView via child.performClick cls="
                        + clickableChild.getClass().getSimpleName());
                return;
            }
            if (row.hasOnClickListeners() && row.performClick()) {
                Logger.printDebug(() -> "UnifiedMenus clickMenuRowView via row.performClick");
                return;
            }
            CompoundButton cb = findCompoundButton(row, 0);
            if (cb != null && cb.isEnabled() && cb.performClick()) {
                Logger.printDebug(() -> "UnifiedMenus clickMenuRowView via CompoundButton");
                return;
            }
            View clickable = findNearestClickableRow(row);
            if (clickable != null && clickable.performClick()) {
                Logger.printDebug(() -> "UnifiedMenus clickMenuRowView via ancestor.performClick");
                return;
            }
            boolean directOk = row.performClick();
            if (!directOk) {
                dispatchSyntheticTap(row);
            }
            Logger.printDebug(() -> "UnifiedMenus clickMenuRowView via fallback direct=" + directOk);
        } catch (RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus clickMenuRowView failed: " + e.getMessage());
        }
    }

    @Nullable
    private static View findClickableDescendant(@Nullable View view, int depth) {
        if (view == null || depth > 6) {
            return null;
        }
        if (depth > 0 && view.isClickable() && view.hasOnClickListeners()) {
            return view;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                View found = findClickableDescendant(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Nullable
    private static CompoundButton findCompoundButton(@Nullable View view, int depth) {
        if (view == null || depth > 5) {
            return null;
        }
        if (view instanceof CompoundButton cb) {
            return cb;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                CompoundButton found = findCompoundButton(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean dispatchSyntheticTap(@NonNull View target) {
        try {
            long downTime = SystemClock.uptimeMillis();
            float x = Math.max(1f, target.getWidth() * 0.5f);
            float y = Math.max(1f, target.getHeight() * 0.5f);
            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0);
            MotionEvent up = MotionEvent.obtain(downTime, downTime + 16L, MotionEvent.ACTION_UP, x, y, 0);
            try {
                boolean downHandled = target.dispatchTouchEvent(down);
                boolean upHandled = target.dispatchTouchEvent(up);
                return downHandled || upHandled;
            } finally {
                down.recycle();
                up.recycle();
            }
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static void stopColdPoll() {
        if (coldPollRunnable != null) {
            MAIN_HANDLER.removeCallbacks(coldPollRunnable);
            coldPollRunnable = null;
        }
    }

    @NonNull
    private static List<Dialog> snapshotColdTempDialogs() {
        List<Dialog> out = new ArrayList<>();
        synchronized (coldTempDialogs) {
            for (WeakReference<Dialog> ref : coldTempDialogs) {
                Dialog d = ref.get();
                if (d != null) {
                    out.add(d);
                }
            }
            coldTempDialogs.clear();
        }
        return out;
    }

    private static void dismissTrackedColdTempDialogs() {
        Dialog unifiedDialog = activeUnifiedDialogRef.get();
        for (Dialog d : snapshotColdTempDialogs()) {
            if (d != unifiedDialog && d.isShowing()) {
                try {
                    d.dismiss();
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    private static void clearColdTriggerState() {
        stopColdPoll();
        pendingColdAction = null;
        pendingColdNeedsMore = false;
        pendingColdMoreTriggered = false;
        pendingColdKeepUnifiedOpen = false;
        pendingColdDesiredState = null;
        coldActionDispatched = false;
        coldTempDialogRef = new WeakReference<>(null);
        coldTempDialogs.clear();
        coldTempPopupRef = new WeakReference<>(null);
        if (coldTimeoutRunnable != null) {
            MAIN_HANDLER.removeCallbacks(coldTimeoutRunnable);
            coldTimeoutRunnable = null;
        }
    }

    // =========================================================================
    // Watch-Page State, Gear Button Visibility & Touch Zone Observer
    // =========================================================================

    private static boolean isShortsPlayerOpen() {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.shared.ShortsPlayerState");
            return Boolean.TRUE.equals(cls.getMethod("isOpen").invoke(null));
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static boolean isWatchPageMaximized() {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.shared.PlayerType");
            Object current = cls.getMethod("getCurrent").invoke(null);
            if (current != null) {
                return Boolean.TRUE.equals(current.getClass().getMethod("isMaximizedOrFullscreen").invoke(current));
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        // Fallback when official Morphe's PlayerType isn't present: check if watch player gear exists & is attached.
        View gear = findPlayerOverflowButton();
        return gear != null && gear.isAttachedToWindow() && gear.getHeight() > 0;
    }

    @NonNull
    private static String getMorpheFlyoutVideoId() {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.patches.utils.FlyoutUtils");
            Object id = cls.getMethod("getFlyoutVideoId").invoke(null);
            return id instanceof String s ? s : "";
        } catch (ReflectiveOperationException | RuntimeException e) {
            return "";
        }
    }

    @NonNull
    private static String getCurrentVideoId() {
        try {
            Class<?> cls = Class.forName("app.morphe.extension.youtube.patches.VideoInformation");
            Object id = cls.getMethod("getVideoId").invoke(null);
            return id instanceof String s ? s : "";
        } catch (ReflectiveOperationException | RuntimeException e) {
            return "";
        }
    }

    private static void syncPortraitGearButtonVisibility() {
        View gear = findPlayerOverflowButton();
        if (gear == null || !gear.isAttachedToWindow()) {
            return;
        }
        boolean hideInPortrait = isActive() && YouTubeAddonSettings.UNIFIED_MENUS_HIDE_PLAYER_GEAR.get();
        boolean isPortrait = gear.getResources().getConfiguration().orientation
                != Configuration.ORIENTATION_LANDSCAPE;

        if (hideInPortrait && isPortrait) {
            if (!hookedGearButtons.containsKey(gear)) {
                hookedGearButtons.put(gear, Boolean.TRUE);
                WeakReference<View> ref = new WeakReference<>(gear);
                gear.getViewTreeObserver().addOnPreDrawListener(() -> {
                    View btn = ref.get();
                    if (btn == null || !btn.isAttachedToWindow()) {
                        return true;
                    }
                    boolean shouldHide = isActive()
                            && YouTubeAddonSettings.UNIFIED_MENUS_HIDE_PLAYER_GEAR.get()
                            && btn.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE;
                    if (shouldHide) {
                        if (btn.getVisibility() == View.VISIBLE) {
                            btn.setVisibility(View.INVISIBLE);
                        }
                        if (btn.getAlpha() != 0f) {
                            btn.setAlpha(0f);
                        }
                    }
                    return true;
                });
            }
            gear.setVisibility(View.INVISIBLE);
            gear.setAlpha(0f);
        } else if (hookedGearButtons.containsKey(gear)) {
            gear.setAlpha(1f);
            if (gear.getVisibility() == View.INVISIBLE) {
                gear.setVisibility(View.VISIBLE);
            }
        }
    }

    private static void registerLifecycleOnce(@NonNull Activity activity) {
        if (lifecycleRegistered) {
            return;
        }
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        lifecycleRegistered = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity act, @Nullable Bundle savedInstanceState) {
                if (isWatchActivity(act)) {
                    currentActivityRef = new WeakReference<>(act);
                    installWatchTouchObserver(act);
                }
            }

            @Override
            public void onActivityResumed(@NonNull Activity act) {
                if (isWatchActivity(act)) {
                    currentActivityRef = new WeakReference<>(act);
                    installWatchTouchObserver(act);
                    MAIN_HANDLER.post(YouTubeUnifiedMenusHelper::syncPortraitGearButtonVisibility);
                }
            }

            @Override public void onActivityStarted(@NonNull Activity act) {}
            @Override public void onActivityPaused(@NonNull Activity act) {}
            @Override public void onActivityStopped(@NonNull Activity act) {}
            @Override public void onActivitySaveInstanceState(@NonNull Activity act, @NonNull Bundle outState) {}
            @Override public void onActivityDestroyed(@NonNull Activity act) {}
        });
    }

    private static boolean isWatchActivity(@NonNull Activity act) {
        String name = act.getClass().getName();
        return name.contains("WatchWhileActivity") || name.contains("Shell_HomeActivity") || name.contains("MainActivity");
    }

    private static void installWatchTouchObserver(@NonNull Activity activity) {
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        Window.Callback existing = window.getCallback();
        if (existing == null || existing instanceof TouchObserverCallback) {
            return;
        }
        window.setCallback(new TouchObserverCallback(existing, activity));
    }

    private static final class TouchObserverCallback implements Window.Callback {
        private final Window.Callback delegate;
        private final WeakReference<Activity> activityRef;

        TouchObserverCallback(Window.Callback delegate, Activity activity) {
            this.delegate = delegate;
            this.activityRef = new WeakReference<>(activity);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (isActive() && event != null && event.getActionMasked() == MotionEvent.ACTION_UP) {
                Activity act = activityRef.get();
                if (act != null && act.getResources().getConfiguration().orientation
                        != Configuration.ORIENTATION_LANDSCAPE) {
                    int screenHeight = act.getResources().getDisplayMetrics().heightPixels;
                    float y = event.getRawY();
                    // Watch action bar sits below the portrait player (widened to cover tall/4:3/scrolled layouts).
                    if (y > screenHeight * 0.16f && y < screenHeight * 0.85f) {
                        if (isNonOverflowWatchTap(act, event.getRawX(), y)) {
                            lastTouchBelowPlayerMs = 0L;
                        } else {
                            lastTouchBelowPlayerMs = SystemClock.uptimeMillis();
                        }
                    }
                }
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override public boolean dispatchKeyEvent(android.view.KeyEvent event) { return delegate.dispatchKeyEvent(event); }
        @Override public boolean dispatchKeyShortcutEvent(android.view.KeyEvent event) { return delegate.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return delegate.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return delegate.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(android.view.accessibility.AccessibilityEvent event) { return delegate.dispatchPopulateAccessibilityEvent(event); }
        @Nullable @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, @NonNull android.view.Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, @Nullable View view, @NonNull android.view.Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, @NonNull android.view.Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, @NonNull android.view.MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(android.view.WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, @NonNull android.view.Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(android.view.SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Nullable @Override public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Nullable @Override public android.view.ActionMode onWindowStartingActionMode(android.view.ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(android.view.ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(android.view.ActionMode mode) { delegate.onActionModeFinished(mode); }
    }

    // =========================================================================
    // View Hierarchy & ElementsTapHandler Utilities
    // =========================================================================

    @Nullable
    private static View findMenuListView(@NonNull View root) {
        if (isListOrRecyclerView(root)) {
            return root;
        }
        if (root instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                View found = findMenuListView(vg.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean isListOrRecyclerView(@NonNull View view) {
        if (view instanceof AbsListView) {
            return true;
        }
        Class<?> cls = view.getClass();
        while (cls != null && cls != View.class) {
            if (cls.getSimpleName().equals("RecyclerView")) {
                return true;
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    @NonNull
    private static List<String> collectRowLabels(@NonNull View listView) {
        Set<String> labels = new LinkedHashSet<>();
        if (listView instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                collectTextRecursive(vg.getChildAt(i), labels, 0);
            }
        }
        return new ArrayList<>(labels);
    }

    private static final Map<Class<?>, Field[]> LITHO_FIELDS_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final int LITHO_SCAN_MAX_DEPTH = 4;
    private static final int LITHO_SCAN_MAX_BUDGET = 64;
    private static final int LITHO_ARRAY_SCAN_LIMIT = 16;
    private static final int MAX_LABEL_LENGTH = 100;

    private static void collectTextRecursive(@Nullable View view, @NonNull Set<String> out, int depth) {
        if (view == null || depth > 14 || view.getVisibility() == View.GONE) {
            return;
        }
        if (view instanceof TextView tv) {
            addCleanLabel(out, tv.getText());
        }
        addCleanLabel(out, view.getContentDescription());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            addCleanLabel(out, view.getTooltipText());
        }
        if (!(view instanceof TextView)) {
            try {
                AccessibilityNodeInfo info = view.createAccessibilityNodeInfo();
                if (info != null) {
                    addCleanLabel(out, info.getText());
                    addCleanLabel(out, info.getContentDescription());
                }
            } catch (RuntimeException ignored) {
            }
            try {
                AccessibilityNodeProvider provider = view.getAccessibilityNodeProvider();
                if (provider != null) {
                    AccessibilityNodeInfo hostNode =
                            provider.createAccessibilityNodeInfo(AccessibilityNodeProvider.HOST_VIEW_ID);
                    if (hostNode != null) {
                        addCleanLabel(out, hostNode.getText());
                        addCleanLabel(out, hostNode.getContentDescription());
                        int virtualChildren = Math.min(hostNode.getChildCount(), 8);
                        for (int i = 0; i < virtualChildren; i++) {
                            AccessibilityNodeInfo childNode = provider.createAccessibilityNodeInfo(i);
                            if (childNode != null) {
                                addCleanLabel(out, childNode.getText());
                                addCleanLabel(out, childNode.getContentDescription());
                            }
                        }
                    }
                }
            } catch (RuntimeException ignored) {
            }
            // Litho ComponentHost renders row labels directly onto Canvas via TextDrawable
            // without setting View.contentDescription on rows like Report, Clip, Download, etc.
            String clsName = view.getClass().getName();
            if (!clsName.startsWith("android.") && !clsName.startsWith("androidx.")) {
                extractLithoViewText(view, out);
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                collectTextRecursive(vg.getChildAt(i), out, depth + 1);
            }
        }
    }

    private static void extractLithoViewText(@NonNull View view, @NonNull Set<String> out) {
        try {
            // Check unobfuscated Litho ComponentHost helpers first when available.
            Class<?> cls = view.getClass();
            try {
                Method cdMethod = cls.getMethod("getContentDescriptions");
                Object res = cdMethod.invoke(view);
                if (res instanceof Collection<?> col) {
                    for (Object item : col) {
                        if (item instanceof CharSequence cs) {
                            addCleanLabel(out, cs);
                        }
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
            try {
                Method tcMethod = cls.getMethod("getTextContent");
                Object tc = tcMethod.invoke(view);
                if (tc != null) {
                    Method tiMethod = tc.getClass().getMethod("getTextItems");
                    Object items = tiMethod.invoke(tc);
                    if (items instanceof Collection<?> col) {
                        for (Object item : col) {
                            if (item instanceof CharSequence cs) {
                                addCleanLabel(out, cs);
                            }
                        }
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }

            // Obfuscation-safe object graph scan: ComponentHost -> SparseArrayCompat -> MountItem -> TextDrawable -> text/Layout.
            IdentityHashMap<Object, Boolean> visited = new IdentityHashMap<>();
            int[] budget = new int[]{LITHO_SCAN_MAX_BUDGET};
            scanLithoObjectForText(view, out, visited, budget, 0);
        } catch (RuntimeException ignored) {
        }
    }

    private static void scanLithoObjectForText(
            @Nullable Object obj,
            @NonNull Set<String> out,
            @NonNull IdentityHashMap<Object, Boolean> visited,
            @NonNull int[] budget,
            int depth
    ) {
        if (obj == null || depth > LITHO_SCAN_MAX_DEPTH || budget[0] <= 0) {
            return;
        }
        if (obj instanceof CharSequence cs) {
            addCleanLabel(out, cs);
            return;
        }
        if (obj instanceof Layout layout) {
            addCleanLabel(out, layout.getText());
            return;
        }
        if (visited.put(obj, Boolean.TRUE) != null) {
            return;
        }
        budget[0]--;

        if (obj instanceof Object[] arr) {
            int limit = Math.min(arr.length, LITHO_ARRAY_SCAN_LIMIT);
            for (int i = 0; i < limit && budget[0] > 0; i++) {
                Object elem = arr[i];
                if (elem != null && !(elem instanceof View)) {
                    scanLithoObjectForText(elem, out, visited, budget, depth);
                }
            }
            return;
        }
        if (obj instanceof SparseArray<?> sa) {
            int limit = Math.min(sa.size(), LITHO_ARRAY_SCAN_LIMIT);
            for (int i = 0; i < limit && budget[0] > 0; i++) {
                Object elem = sa.valueAt(i);
                if (elem != null && !(elem instanceof View)) {
                    scanLithoObjectForText(elem, out, visited, budget, depth);
                }
            }
            return;
        }
        if (obj instanceof Collection<?> col) {
            int count = 0;
            for (Object elem : col) {
                if (count++ >= LITHO_ARRAY_SCAN_LIMIT || budget[0] <= 0) {
                    break;
                }
                if (elem != null && !(elem instanceof View)) {
                    scanLithoObjectForText(elem, out, visited, budget, depth);
                }
            }
            return;
        }

        Class<?> cls = obj.getClass();
        if (depth > 0 && !shouldInspectLithoClass(cls)) {
            return;
        }
        Field[] fields = getCachedLithoFields(cls);
        for (Field f : fields) {
            if (budget[0] <= 0) {
                break;
            }
            try {
                Object val = f.get(obj);
                if (val == null || (depth > 0 && val instanceof View)) {
                    continue;
                }
                if (val instanceof CharSequence cs) {
                    addCleanLabel(out, cs);
                } else if (val instanceof Layout layout) {
                    addCleanLabel(out, layout.getText());
                } else if (depth < LITHO_SCAN_MAX_DEPTH && !(val instanceof View)) {
                    scanLithoObjectForText(val, out, visited, budget, depth + 1);
                }
            } catch (IllegalAccessException | RuntimeException ignored) {
            }
        }
    }

    private static boolean shouldInspectLithoClass(@NonNull Class<?> cls) {
        if (cls.isPrimitive() || cls.isEnum() || cls == String.class || cls == Class.class) {
            return false;
        }
        String name = cls.getName();
        if (Drawable.class.isAssignableFrom(cls)) {
            return !name.startsWith("android.graphics.drawable.");
        }
        if (name.contains("SparseArray")) {
            return true;
        }
        return !name.startsWith("android.")
                && !name.startsWith("androidx.")
                && !name.startsWith("java.")
                && !name.startsWith("javax.")
                && !name.startsWith("kotlin.")
                && !name.startsWith("dalvik.");
    }

    @NonNull
    private static Field[] getCachedLithoFields(@NonNull Class<?> cls) {
        Field[] cached = LITHO_FIELDS_CACHE.get(cls);
        if (cached != null) {
            return cached;
        }
        List<Field> list = new ArrayList<>();
        Class<?> cur = cls;
        while (cur != null
                && cur != Object.class
                && cur != View.class
                && cur != ViewGroup.class
                && cur != Drawable.class) {
            try {
                for (Field f : cur.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) {
                        continue;
                    }
                    Class<?> ft = f.getType();
                    if (ft.isPrimitive() || ft.isEnum()) {
                        continue;
                    }
                    String fn = ft.getName();
                    if (fn.startsWith("android.graphics.") && !Drawable.class.isAssignableFrom(ft)) {
                        continue;
                    }
                    if (fn.startsWith("android.content.")
                            || fn.startsWith("android.os.")
                            || fn.startsWith("android.view.")
                            || fn.startsWith("java.lang.Thread")
                            || fn.startsWith("java.lang.Runnable")) {
                        continue;
                    }
                    f.setAccessible(true);
                    list.add(f);
                }
            } catch (RuntimeException ignored) {
            }
            cur = cur.getSuperclass();
        }
        Field[] result = list.toArray(new Field[0]);
        LITHO_FIELDS_CACHE.put(cls, result);
        return result;
    }

    private static void addCleanLabel(@NonNull Set<String> out, @Nullable CharSequence raw) {
        if (TextUtils.isEmpty(raw)) {
            return;
        }
        String s = raw.toString().trim();
        if (s.isEmpty() || s.length() > MAX_LABEL_LENGTH) {
            return;
        }
        if (s.startsWith("http://")
                || s.startsWith("https://")
                || s.startsWith("com.")
                || s.startsWith("android.")
                || s.startsWith("androidx.")
                || s.startsWith("java.")
                || s.startsWith("0x")
                || s.contains("://")) {
            return;
        }
        boolean hasAlnum = false;
        for (int i = 0, len = s.length(); i < len; i++) {
            if (Character.isLetterOrDigit(s.charAt(i))) {
                hasAlnum = true;
                break;
            }
        }
        if (hasAlnum) {
            out.add(s);
        }
    }

    private static boolean containsEditText(@Nullable View view, int depth) {
        if (view == null || depth > 12 || view.getVisibility() == View.GONE) {
            return false;
        }
        if (view instanceof EditText) {
            return true;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                if (containsEditText(vg.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isNonOverflowWatchTap(@NonNull Activity act, float rawX, float rawY) {
        try {
            Window window = act.getWindow();
            if (window == null) {
                return false;
            }
            View hit = findDeepestHitView(window.getDecorView(), rawX, rawY, new int[2], 0);
            View cur = hit;
            for (int hops = 0; cur != null && hops < 5; hops++) {
                if (isNonOverflowControlText(cur.getContentDescription())) {
                    return true;
                }
                if (cur instanceof TextView tv && isNonOverflowControlText(tv.getText())) {
                    return true;
                }
                ViewParent p = cur.getParent();
                cur = p instanceof View v ? v : null;
            }
        } catch (RuntimeException ignored) {
        }
        return false;
    }

    @Nullable
    private static View findDeepestHitView(
            @Nullable View view,
            float rawX,
            float rawY,
            @NonNull int[] loc,
            int depth
    ) {
        if (view == null || depth > 18 || view.getVisibility() != View.VISIBLE
                || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return null;
        }
        view.getLocationOnScreen(loc);
        int left = loc[0];
        int top = loc[1];
        if (rawX < left || rawX > left + view.getWidth()
                || rawY < top || rawY > top + view.getHeight()) {
            return null;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View childHit = findDeepestHitView(vg.getChildAt(i), rawX, rawY, loc, depth + 1);
                if (childHit != null) {
                    return childHit;
                }
            }
        }
        return view;
    }

    private static boolean isNonOverflowControlText(@Nullable CharSequence raw) {
        if (TextUtils.isEmpty(raw)) {
            return false;
        }
        String s = raw.toString().toLowerCase(Locale.ROOT).trim();
        return s.contains("subscribe")
                || s.contains("unsubscribe")
                || s.contains("notification")
                || s.contains("bell")
                || s.equals("share")
                || s.startsWith("share ")
                || s.contains("comment")
                || s.equals("like")
                || s.startsWith("like ")
                || s.contains("dislike")
                || s.equals("remix")
                || s.startsWith("remix ")
                || s.equals("join")
                || s.contains("membership")
                || s.equals("hype")
                || s.contains("super thanks")
                || s.contains("channel");
    }

    private static boolean hasExcludedSheetHeader(@NonNull View rootView, @NonNull View appList) {
        Set<String> headerLabels = new LinkedHashSet<>();
        collectHeaderTextExcluding(rootView, appList, headerLabels, 0);
        for (String raw : headerLabels) {
            String s = raw.toLowerCase(Locale.ROOT).trim();
            if (s.equals("comments")
                    || s.startsWith("comments ")
                    || s.equals("description")
                    || s.equals("chapters")
                    || s.equals("transcript")
                    || s.equals("share")
                    || s.equals("live chat")
                    || s.contains("notification")
                    || s.contains("unsubscribe")
                    || s.contains("membership")
                    || s.equals("remix")
                    || s.equals("ask")
                    || s.contains("save video to")
                    || s.contains("new playlist")
                    || s.contains("report video")
                    || s.contains("download quality")
                    || s.contains("create a clip")
                    || s.contains("super thanks")
                    || s.contains("quality for current video")
                    || s.contains("playback speed")
                    || s.contains("sleep timer")
                    || s.contains("additional settings")) {
                return true;
            }
        }
        return false;
    }

    private static void collectHeaderTextExcluding(
            @Nullable View view,
            @NonNull View excluded,
            @NonNull Set<String> out,
            int depth
    ) {
        if (view == null || view == excluded || depth > 8 || view.getVisibility() == View.GONE) {
            return;
        }
        if (view instanceof TextView tv) {
            addCleanLabel(out, tv.getText());
        } else {
            String clsName = view.getClass().getName();
            if (!clsName.startsWith("android.") && !clsName.startsWith("androidx.")) {
                extractLithoViewText(view, out);
            }
        }
        addCleanLabel(out, view.getContentDescription());
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                collectHeaderTextExcluding(vg.getChildAt(i), excluded, out, depth + 1);
            }
        }
    }

    @Nullable
    private static Typeface findFirstListItemTypeface(@NonNull View listView) {
        int textId = ResourceUtils.getIdentifier(ResourceType.ID, "list_item_text");
        if (textId != 0) {
            View v = listView.findViewById(textId);
            if (v instanceof TextView tv && tv.getTypeface() != null) {
                return tv.getTypeface();
            }
        }
        return findAnyTypeface(listView, 0);
    }

    @Nullable
    private static Typeface findAnyTypeface(@Nullable View view, int depth) {
        if (view == null || depth > 6) {
            return null;
        }
        if (view instanceof TextView tv && tv.getTypeface() != null) {
            return tv.getTypeface();
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                Typeface tf = findAnyTypeface(vg.getChildAt(i), depth + 1);
                if (tf != null) {
                    return tf;
                }
            }
        }
        return null;
    }

    private static int getDragHandleHeight(@NonNull ViewGroup parent) {
        for (int i = 0, c = parent.getChildCount(); i < c; i++) {
            View child = parent.getChildAt(i);
            if (!(child instanceof ViewGroup) && child.getHeight() > 0 && child.getHeight() < Dim.dp(40)) {
                return child.getHeight();
            }
        }
        return 0;
    }

    /**
     * Exact Morphe FlyoutUtils.InjectedItemsScrollView nested-scrolling pattern:
     * bounds content height with AT_MOST(headerHeight + listMaxHeight) so YouTube's Litho
     * RecyclerView mounts and lays out all rows cleanly whether placed above or below injectedSection,
     * while forwarding nested scroll seamlessly so the whole unified sheet scrolls as one list.
     */
    private static final class MaxHeightScrollView extends ScrollView {
        private final int maxHeightPx;
        @Nullable
        private final View appList;

        MaxHeightScrollView(@NonNull Context context, int maxHeightPx, @Nullable View appList) {
            super(context);
            this.maxHeightPx = maxHeightPx;
            this.appList = appList;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            if (maxHeightPx > 0) {
                int mode = MeasureSpec.getMode(heightMeasureSpec);
                int size = MeasureSpec.getSize(heightMeasureSpec);
                if (mode == MeasureSpec.UNSPECIFIED || size > maxHeightPx) {
                    heightMeasureSpec = MeasureSpec.makeMeasureSpec(maxHeightPx, MeasureSpec.AT_MOST);
                }
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }

        @Override
        protected void measureChildWithMargins(
                View child,
                int parentWidthMeasureSpec,
                int widthUsed,
                int parentHeightMeasureSpec,
                int heightUsed
        ) {
            if (appList == null
                    || MeasureSpec.getMode(parentHeightMeasureSpec) == MeasureSpec.UNSPECIFIED
                    || !(child instanceof ViewGroup content)) {
                super.measureChildWithMargins(child, parentWidthMeasureSpec, widthUsed,
                        parentHeightMeasureSpec, heightUsed);
                return;
            }
            int contentWidthMeasureSpec = getChildMeasureSpec(parentWidthMeasureSpec,
                    getPaddingLeft() + getPaddingRight() + widthUsed, child.getLayoutParams().width);
            int childWidthMeasureSpec = MeasureSpec.makeMeasureSpec(
                    MeasureSpec.getSize(contentWidthMeasureSpec), MeasureSpec.EXACTLY);
            int unspecifiedHeightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            int otherHeight = content.getPaddingTop() + content.getPaddingBottom();
            for (int i = 0, count = content.getChildCount(); i < count; i++) {
                View contentChild = content.getChildAt(i);
                if (contentChild != appList && contentChild.getVisibility() != GONE) {
                    contentChild.measure(childWidthMeasureSpec, getChildMeasureSpec(
                            unspecifiedHeightSpec, 0, contentChild.getLayoutParams().height));
                    otherHeight += contentChild.getMeasuredHeight();
                    if (contentChild.getLayoutParams() instanceof MarginLayoutParams mlp) {
                        otherHeight += mlp.topMargin + mlp.bottomMargin;
                    }
                }
            }
            int listMaxHeight = MeasureSpec.getSize(parentHeightMeasureSpec)
                    - getPaddingTop() - getPaddingBottom() - heightUsed;
            child.measure(contentWidthMeasureSpec, MeasureSpec.makeMeasureSpec(
                    otherHeight + Math.max(listMaxHeight, 0), MeasureSpec.AT_MOST));
        }

        @Override
        public void onNestedPreScroll(View target, int dx, int dy, int[] consumed) {
            super.dispatchNestedPreScroll(dx, dy, consumed, null);
            int remainingY = dy - consumed[1];
            if (remainingY > 0) {
                int oldScrollY = getScrollY();
                scrollBy(0, remainingY);
                consumed[1] += getScrollY() - oldScrollY;
            }
        }

        @Override
        public void onNestedScroll(View target, int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed) {
            int oldScrollY = getScrollY();
            scrollBy(0, dyUnconsumed);
            int scrolledY = getScrollY() - oldScrollY;
            super.dispatchNestedScroll(0, scrolledY, 0, dyUnconsumed - scrolledY, null);
        }

        @Override
        public boolean dispatchNestedScroll(
                int dxConsumed,
                int dyConsumed,
                int dxUnconsumed,
                int dyUnconsumed,
                @Nullable int[] offsetInWindow
        ) {
            if (appList != null && dyUnconsumed > 0 && appList.canScrollVertically(1)) {
                appList.scrollBy(0, dyUnconsumed);
                dyConsumed += dyUnconsumed;
                dyUnconsumed = 0;
            }
            return super.dispatchNestedScroll(dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, offsetInWindow);
        }

        @Override
        protected void onScrollChanged(int l, int t, int oldl, int oldt) {
            super.onScrollChanged(l, t, oldl, oldt);
            if (appList != null) {
                appList.invalidate();
            }
        }
    }

    /**
     * In portrait mode, computes the exact height below the playing video (comments-panel style)
     * so the unified sheet opens flush with the bottom of the video without covering it.
     * Returns 0 in landscape mode so landscape flyouts use normal full sizing.
     */
    private static int computeBelowVideoSheetHeight(@NonNull Context context, @NonNull View rootView) {
        if (context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            return 0;
        }
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int fullHeight = getFullWindowHeight(context, rootView);
        if (screenWidth <= 0 || fullHeight <= 0) {
            return 0;
        }

        int videoBottomY = findVideoPlayerBottomY(context, screenWidth, fullHeight);
        int belowVideo = fullHeight - videoBottomY;
        int minHeight = Math.round(fullHeight * 0.42f);
        int maxHeight = Math.round(fullHeight * 0.78f);
        return Math.max(minHeight, Math.min(maxHeight, belowVideo));
    }

    private static int getFullWindowHeight(@NonNull Context context, @NonNull View rootView) {
        Activity act = currentActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            Window w = act.getWindow();
            if (w != null) {
                View decor = w.getDecorView();
                if (decor.getHeight() > 0) {
                    return decor.getHeight();
                }
            }
        }
        if (rootView.getHeight() > 0) {
            return rootView.getHeight();
        }
        return context.getResources().getDisplayMetrics().heightPixels;
    }

    private static int findVideoPlayerBottomY(@NonNull Context context, int screenWidth, int fullHeight) {
        Activity act = currentActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            Resources res = act.getResources();
            String pkg = act.getPackageName();
            String[] playerContainerIds = {
                    "next_gen_watch_player_view",
                    "player_view",
                    "watch_player",
                    "player_fragment_container",
                    "player_overlays"
            };
            for (String idName : playerContainerIds) {
                int id = res.getIdentifier(idName, "id", pkg);
                if (id == 0) {
                    continue;
                }
                View v = act.findViewById(id);
                int bottom = extractValidPlayerBottomY(v, screenWidth, fullHeight);
                if (bottom > 0) {
                    return bottom;
                }
            }

            View gearBtn = findPlayerOverflowButton();
            if (gearBtn != null) {
                ViewParent p = gearBtn.getParent();
                int hops = 0;
                while (p instanceof View v && hops < 10) {
                    int bottom = extractValidPlayerBottomY(v, screenWidth, fullHeight);
                    if (bottom > 0) {
                        return bottom;
                    }
                    p = v.getParent();
                    hops++;
                }
            }
        }

        int statusBarHeight = getStatusBarHeight(context);
        return statusBarHeight + Math.round(screenWidth * 9f / 16f);
    }

    private static int extractValidPlayerBottomY(@Nullable View view, int screenWidth, int fullHeight) {
        if (view == null || !view.isAttachedToWindow() || view.getVisibility() != View.VISIBLE) {
            return 0;
        }
        int w = view.getWidth();
        int h = view.getHeight();
        if (w < Math.round(screenWidth * 0.85f)
                || h < Math.round(screenWidth * 0.35f)
                || h > Math.round(fullHeight * 0.65f)) {
            return 0;
        }
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        if (loc[1] < 0 || loc[1] > Math.round(fullHeight * 0.25f)) {
            return 0;
        }
        return loc[1] + h;
    }

    private static int getStatusBarHeight(@NonNull Context context) {
        Resources res = context.getResources();
        int id = res.getIdentifier("status_bar_height", "dimen", "android");
        return id != 0 ? res.getDimensionPixelSize(id) : dp(context, 24);
    }

    /**
     * Adjusts YouTube's native bottom sheet panel cleanly below the playing video (portrait mode)
     * while preserving YouTube's native surface AND Morphe's Glass Menus frosted blur 100% intact:
     * - Never overwrites sheetView/card backgrounds (so Glass Menus & native themes render cleanly).
     * - Clears only window dim (never blur flags) so the video above stays at full brightness.
     * - Uses WRAP_CONTENT bounded by MaxHeightScrollView so there is zero empty black bar below
     *   the list, plus PatchBottomSheetBehavior (skipCollapsed=true, peekHeight=targetHeight,
     *   STATE_EXPANDED) for instant full open and single-swipe dismiss.
     */
    private static void scheduleSheetPresentation(
            @NonNull Dialog dialog,
            @NonNull View rootView,
            @NonNull View appList,
            int belowVideoHeight
    ) {
        Context context = getUiContext(rootView);
        if (context == null) {
            context = rootView.getContext();
        }
        View sheetView = findBottomSheetView(rootView, appList);
        int targetHeight = belowVideoHeight > 0
                ? belowVideoHeight
                : context.getResources().getDisplayMetrics().heightPixels;
        boolean glassActive = isGlassMenusActive(dialog, sheetView, appList);
        Logger.printDebug(() -> "UnifiedMenus schedulePresentation glass=" + glassActive
                + " belowVideoH=" + belowVideoHeight + " targetH=" + targetHeight);

        if (belowVideoHeight > 0) {
            clearSheetDimming(dialog, glassActive);
            applyNativeSheetBounds(sheetView, appList, belowVideoHeight, glassActive);
        }

        applyNativeBottomSheetGeometry(dialog, rootView, sheetView, appList, belowVideoHeight, targetHeight);

        rootView.post(() -> {
            if (!dialog.isShowing()) {
                return;
            }
            boolean glassNow = isGlassMenusActive(dialog, sheetView, appList);
            if (belowVideoHeight > 0) {
                clearSheetDimming(dialog, glassNow);
                applyNativeSheetBounds(sheetView, appList, belowVideoHeight, glassNow);
            }
            applyNativeBottomSheetGeometry(dialog, rootView, sheetView, appList, belowVideoHeight, targetHeight);
        });
    }

    private static boolean isGlassMenusActive(
            @NonNull Dialog dialog,
            @Nullable View sheetView,
            @NonNull View appList
    ) {
        try {
            Window w = dialog.getWindow();
            if (w != null) {
                WindowManager.LayoutParams attrs = w.getAttributes();
                if (attrs != null) {
                    if ((attrs.flags & WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0) {
                        return true;
                    }
                    if (android.os.Build.VERSION.SDK_INT >= 31 && attrs.getBlurBehindRadius() > 0) {
                        return true;
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
        try {
            View cur = sheetView;
            if (cur != null && hasGlassBackground(cur)) {
                return true;
            }
            ViewParent p = appList.getParent();
            int hops = 0;
            while (p instanceof View v && hops < 6) {
                if (hasGlassBackground(v)) {
                    return true;
                }
                if (v == sheetView) {
                    break;
                }
                p = v.getParent();
                hops++;
            }
        } catch (RuntimeException ignored) {
        }
        try {
            Class<?> settingsCls = Class.forName("app.morphe.extension.youtube.settings.Settings");
            for (Field f : settingsCls.getFields()) {
                if (!Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                String upper = f.getName().toUpperCase(Locale.ROOT);
                if (upper.contains("GLASS")
                        && (upper.contains("MENU") || upper.contains("SHEET") || upper.contains("FLYOUT"))) {
                    Object setting = f.get(null);
                    if (setting != null && Boolean.TRUE.equals(setting.getClass().getMethod("get").invoke(setting))) {
                        return true;
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
        return false;
    }

    private static boolean hasGlassBackground(@NonNull View view) {
        Drawable bg = view.getBackground();
        if (bg != null) {
            String name = bg.getClass().getName().toLowerCase(Locale.ROOT);
            if (name.contains("glass") || name.contains("blur") || name.contains("morphe")) {
                return true;
            }
        }
        return false;
    }

    private static void applyNativeSheetBounds(
            @Nullable View sheetView,
            @NonNull View appList,
            int belowVideoHeight,
            boolean glassActive
    ) {
        if (sheetView == null || belowVideoHeight <= 0) {
            return;
        }
        try {
            // Keep sheetView height WRAP_CONTENT (bounded by MaxHeightScrollView) so there is never
            // an empty black bar at the bottom, and NEVER overwrite sheetView or card backgrounds!
            ViewGroup.LayoutParams lp = sheetView.getLayoutParams();
            if (lp != null) {
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                if (!glassActive && lp instanceof ViewGroup.MarginLayoutParams mlp) {
                    mlp.leftMargin = 0;
                    mlp.rightMargin = 0;
                    mlp.bottomMargin = 0;
                }
                sheetView.setLayoutParams(lp);
            }

            // When Glass Menus is NOT active, flush out floating side/bottom margins on intermediate
            // wrappers while keeping YouTube's native sheet background drawable completely intact.
            if (!glassActive) {
                ViewParent p = appList.getParent();
                int hops = 0;
                while (p instanceof View v && v != sheetView && hops < 6) {
                    if (v instanceof ScrollView) {
                        ViewParent sp = v.getParent();
                        while (sp instanceof View card && card != sheetView && hops < 8) {
                            ViewGroup.LayoutParams clp = card.getLayoutParams();
                            if (clp instanceof ViewGroup.MarginLayoutParams cmlp) {
                                cmlp.leftMargin = 0;
                                cmlp.rightMargin = 0;
                                cmlp.bottomMargin = 0;
                                card.setLayoutParams(cmlp);
                            }
                            sp = card.getParent();
                            hops++;
                        }
                        break;
                    }
                    p = v.getParent();
                    hops++;
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void applyNativeBottomSheetGeometry(
            @NonNull Dialog dialog,
            @NonNull View rootView,
            @Nullable View sheetView,
            @NonNull View appList,
            int belowVideoHeight,
            int targetHeight
    ) {
        // 1. Primary path: R8-proof PatchBottomSheetBehavior interface injected by patch.
        PatchBottomSheetBehavior patchBehavior = findPatchBottomSheetBehavior(dialog, rootView, sheetView);
        Logger.printDebug(() -> "UnifiedMenus applyGeometry patchBehavior="
                + (patchBehavior != null ? patchBehavior.getClass().getName() : "null")
                + " belowVideoH=" + belowVideoHeight
                + " targetH=" + targetHeight
                + " " + describeSheetGeometry("UnifiedSheet", dialog, rootView, appList));
        if (patchBehavior != null) {
            try {
                // Skip collapsed state so any normal downward swipe closes cleanly without bounce-back.
                patchBehavior.patch_setSkipCollapsed(true);
                if (targetHeight > 0) {
                    patchBehavior.patch_setPeekHeight(targetHeight, false);
                }
                // BottomSheetBehavior.STATE_EXPANDED == 3
                patchBehavior.patch_setState(3);
                return;
            } catch (RuntimeException e) {
                Logger.printDebug(() -> "UnifiedMenus patchBehavior invoke err=" + e);
            }
        }

        // 2. Fallback: un-obfuscated reflection + Android framework ACTION_EXPAND.
        expandBottomSheetIfNeeded(dialog, rootView, belowVideoHeight, targetHeight);
        expandBottomSheetViaAccessibilityAction(appList, rootView);
    }

    private static String describeSheetGeometry(
            @NonNull String tag,
            @NonNull Dialog dialog,
            @NonNull View rootView,
            @NonNull View appList
    ) {
        StringBuilder sb = new StringBuilder("UnifiedMenus ").append(tag);
        View sheetView = findBottomSheetView(rootView, appList);
        Window w = dialog.getWindow();
        if (w != null) {
            WindowManager.LayoutParams wlp = w.getAttributes();
            sb.append(" winFlags=0x").append(Integer.toHexString(wlp.flags))
                    .append(" dim=").append(wlp.dimAmount)
                    .append(" winW=").append(wlp.width).append(" winH=").append(wlp.height);
        }
        if (sheetView != null) {
            ViewGroup.LayoutParams lp = sheetView.getLayoutParams();
            sb.append(" sheet=").append(sheetView.getClass().getSimpleName())
                    .append(" size=").append(sheetView.getWidth()).append("x").append(sheetView.getHeight())
                    .append(" lp=").append(lp != null ? (lp.width + "x" + lp.height) : "null");
            if (lp instanceof ViewGroup.MarginLayoutParams mlp) {
                sb.append(" margin=").append(mlp.leftMargin).append(",").append(mlp.topMargin)
                        .append(",").append(mlp.rightMargin).append(",").append(mlp.bottomMargin);
            }
            sb.append(" pad=").append(sheetView.getPaddingLeft()).append(",").append(sheetView.getPaddingTop())
                    .append(",").append(sheetView.getPaddingRight()).append(",").append(sheetView.getPaddingBottom())
                    .append(" bg=").append(sheetView.getBackground() != null ? sheetView.getBackground().getClass().getSimpleName() : "null");
            PatchBottomSheetBehavior pb = extractPatchBehaviorFromView(sheetView);
            sb.append(" hasPatchBSB=").append(pb != null);
        } else {
            sb.append(" sheet=null");
        }
        return sb.toString();
    }

    @Nullable
    private static PatchBottomSheetBehavior findPatchBottomSheetBehavior(
            @NonNull Dialog dialog,
            @NonNull View rootView,
            @Nullable View sheetView
    ) {
        PatchBottomSheetBehavior direct = extractPatchBehaviorFromView(sheetView);
        if (direct != null) {
            return direct;
        }
        Object reflected = findBottomSheetBehavior(dialog, rootView);
        if (reflected instanceof PatchBottomSheetBehavior pb) {
            return pb;
        }
        return findPatchBehaviorRecursive(rootView, 0);
    }

    @Nullable
    private static PatchBottomSheetBehavior extractPatchBehaviorFromView(@Nullable View view) {
        if (view == null) {
            return null;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp == null) {
            return null;
        }
        Class<?> cls = lp.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                try {
                    f.setAccessible(true);
                    Object val = f.get(lp);
                    if (val instanceof PatchBottomSheetBehavior pb) {
                        return pb;
                    }
                } catch (IllegalAccessException | RuntimeException ignored) {
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    @Nullable
    private static PatchBottomSheetBehavior findPatchBehaviorRecursive(@Nullable View view, int depth) {
        if (view == null || depth > 8) {
            return null;
        }
        PatchBottomSheetBehavior pb = extractPatchBehaviorFromView(view);
        if (pb != null) {
            return pb;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                PatchBottomSheetBehavior found = findPatchBehaviorRecursive(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void clearSheetDimming(@NonNull Dialog dialog, boolean glassActive) {
        if (glassActive) {
            // Preserve Morphe Glass Menus window flags and backdrop blur completely untouched.
            return;
        }
        try {
            Window window = dialog.getWindow();
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                WindowManager.LayoutParams attrs = window.getAttributes();
                if (attrs != null && attrs.dimAmount != 0f) {
                    attrs.dimAmount = 0f;
                    window.setAttributes(attrs);
                }
                window.setDimAmount(0f);
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Nullable
    private static View findBottomSheetView(@NonNull View rootView, @NonNull View appList) {
        try {
            int bsId = ResourceUtils.getIdentifier(ResourceType.ID, "design_bottom_sheet");
            if (bsId != 0) {
                View sheet = rootView.findViewById(bsId);
                if (sheet != null) {
                    return sheet;
                }
            }
            ViewParent current = appList.getParent();
            int hops = 0;
            while (current instanceof View v && hops < 12) {
                if (extractPatchBehaviorFromView(v) != null || extractBehaviorFromView(v) != null) {
                    return v;
                }
                if (v == rootView) {
                    break;
                }
                current = v.getParent();
                hops++;
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    /**
     * Expands YouTube's R8-obfuscated BottomSheetBehavior via Android's un-obfuscated
     * View.performAccessibilityAction(ACTION_EXPAND) path registered by BottomSheetBehavior.
     */
    private static void expandBottomSheetViaAccessibilityAction(
            @NonNull View appList,
            @NonNull View rootView
    ) {
        try {
            int bsId = ResourceUtils.getIdentifier(ResourceType.ID, "design_bottom_sheet");
            if (bsId != 0) {
                View sheet = rootView.findViewById(bsId);
                if (sheet != null
                        && sheet.performAccessibilityAction(AccessibilityNodeInfo.ACTION_EXPAND, null)) {
                    return;
                }
            }
            ViewParent current = appList.getParent();
            int hops = 0;
            while (current instanceof View v && hops < 12) {
                if (v.performAccessibilityAction(AccessibilityNodeInfo.ACTION_EXPAND, null)) {
                    return;
                }
                if (v == rootView) {
                    break;
                }
                current = v.getParent();
                hops++;
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void expandBottomSheetIfNeeded(
            @NonNull Dialog dialog,
            @NonNull View rootView,
            int belowVideoHeight,
            int targetHeight
    ) {
        try {
            Object behavior = findBottomSheetBehavior(dialog, rootView);
            if (behavior == null) {
                return;
            }
            invokeBehaviorMethod(behavior, "setSkipCollapsed", boolean.class, Boolean.TRUE);
            invokeBehaviorMethod(behavior, "setFitToContents", boolean.class, Boolean.TRUE);
            if (belowVideoHeight > 0) {
                invokeBehaviorMethod(behavior, "setMaxHeight", int.class, belowVideoHeight);
            }
            if (targetHeight > 0) {
                invokeBehaviorMethod(behavior, "setPeekHeight", int.class, targetHeight);
            }
            // BottomSheetBehavior.STATE_EXPANDED == 3
            invokeBehaviorMethod(behavior, "setState", int.class, 3);
        } catch (RuntimeException ignored) {
        }
    }

    @Nullable
    private static Object findBottomSheetBehavior(@NonNull Dialog dialog, @NonNull View rootView) {
        try {
            Method getBehavior = dialog.getClass().getMethod("getBehavior");
            Object b = getBehavior.invoke(dialog);
            if (b != null) {
                return b;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }

        try {
            int bsId = ResourceUtils.getIdentifier(ResourceType.ID, "design_bottom_sheet");
            View sheet = bsId != 0 ? rootView.findViewById(bsId) : null;
            Object b = extractBehaviorFromView(sheet);
            if (b != null) {
                return b;
            }
        } catch (RuntimeException ignored) {
        }

        return findBehaviorRecursive(rootView, 0);
    }

    @Nullable
    private static Object findBehaviorRecursive(@Nullable View view, int depth) {
        if (view == null || depth > 8) {
            return null;
        }
        Object b = extractBehaviorFromView(view);
        if (b != null && hasSetStateMethod(b.getClass())) {
            return b;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                Object found = findBehaviorRecursive(vg.getChildAt(i), depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Nullable
    private static Object extractBehaviorFromView(@Nullable View view) {
        if (view == null) {
            return null;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp == null) {
            return null;
        }
        try {
            Method getBehavior = lp.getClass().getMethod("getBehavior");
            return getBehavior.invoke(lp);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static boolean hasSetStateMethod(@NonNull Class<?> cls) {
        try {
            cls.getMethod("setState", int.class);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static void invokeBehaviorMethod(
            @NonNull Object behavior,
            @NonNull String name,
            @NonNull Class<?> paramType,
            @NonNull Object value
    ) {
        try {
            Method m = behavior.getClass().getMethod(name, paramType);
            m.invoke(behavior, value);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    private static void dismissFlyout(@Nullable Dialog dialog, @Nullable PopupWindow popupWindow) {
        keepUnifiedMenuOpenUntilMs = 0L;
        if (dialog != null && dialog.isShowing()) {
            try {
                dialog.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
        if (popupWindow != null && popupWindow.isShowing()) {
            try {
                popupWindow.dismiss();
            } catch (RuntimeException ignored) {
            }
        }
        try {
            Class<?> fu = Class.forName("app.morphe.extension.youtube.patches.utils.FlyoutUtils");
            fu.getMethod("dismissFlyout").invoke(null);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    @Nullable
    private static View findPlayerOverflowButton() {
        View cached = playerGearButtonRef.get();
        if (cached != null && cached.isAttachedToWindow()) {
            return cached;
        }
        Activity act = currentActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return null;
        }
        Resources res = act.getResources();
        String pkg = act.getPackageName();
        for (String name : OVERFLOW_BUTTON_ID_NAMES) {
            int id = res.getIdentifier(name, "id", pkg);
            if (id == 0) {
                continue;
            }
            View v = act.findViewById(id);
            if (v != null && v.isAttachedToWindow()) {
                playerGearButtonRef = new WeakReference<>(v);
                return v;
            }
        }
        // Fallback: look inside the player overlay region (top half of screen) for Settings / More options button.
        Window w = act.getWindow();
        View decor = w != null ? w.getDecorView() : null;
        int maxPlayerY = Math.max(dp(act, 320), act.getResources().getDisplayMetrics().heightPixels / 2);
        View byDesc = findGearByContentDescription(decor, maxPlayerY, 0);
        if (byDesc != null) {
            playerGearButtonRef = new WeakReference<>(byDesc);
            return byDesc;
        }
        return null;
    }

    @Nullable
    private static View findGearByContentDescription(@Nullable View view, int maxPlayerY, int depth) {
        if (view == null || depth > 14) {
            return null;
        }
        CharSequence cd = view.getContentDescription();
        if (!TextUtils.isEmpty(cd) && (view.isClickable() || view.hasOnClickListeners())) {
            String lower = cd.toString().toLowerCase(Locale.ROOT).trim();
            if (lower.equals("settings") || lower.equals("more options")) {
                int[] loc = new int[2];
                view.getLocationOnScreen(loc);
                if (loc[1] >= 0 && loc[1] < maxPlayerY) {
                    return view;
                }
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                View found = findGearByContentDescription(vg.getChildAt(i), maxPlayerY, depth + 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Nullable
    private static Context getUiContext(@NonNull View view) {
        Activity act = currentActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            return act;
        }
        return view.getContext();
    }

    @Nullable
    private static Drawable resolveDrawable(@NonNull Context context, String... names) {
        Resources res = context.getResources();
        String pkg = context.getPackageName();
        for (String name : names) {
            int id = res.getIdentifier(name, "drawable", pkg);
            if (id != 0) {
                try {
                    Drawable d = context.getDrawable(id);
                    if (d != null) {
                        return d;
                    }
                } catch (RuntimeException ignored) {
                }
            }
        }
        return null;
    }

    @NonNull
    private static String resolveString(@NonNull Context context, String... namesAndDefault) {
        if (namesAndDefault.length == 0) {
            return "";
        }
        String fallback = namesAndDefault[namesAndDefault.length - 1];
        Resources res = context.getResources();
        String pkg = context.getPackageName();
        for (int i = 0; i < namesAndDefault.length - 1; i++) {
            int id = res.getIdentifier(namesAndDefault[i], "string", pkg);
            if (id != 0) {
                try {
                    String s = res.getString(id);
                    if (!TextUtils.isEmpty(s)) {
                        return s;
                    }
                } catch (RuntimeException ignored) {
                }
            }
        }
        return fallback;
    }

    private static int withAlpha(int color, float alphaFraction) {
        int a = Math.max(0, Math.min(255, Math.round(255f * alphaFraction)));
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color));
    }

    // =========================================================================
    // Protobuf Token Matching & ElementsTapHandler Reflection
    // =========================================================================

    @Nullable
    private static String matchActionIdFromCommandBytes(@NonNull byte[] bytes) {
        if (containsBytes(bytes, TOKEN_SLEEP_TIMER)) return ACTION_SLEEP_TIMER;
        if (containsBytes(bytes, TAG_AMBIENT_MODE)) return ACTION_AMBIENT_MODE;
        if (containsBytes(bytes, TAG_STABLE_VOLUME)) return ACTION_STABLE_VOLUME;
        if (containsBytes(bytes, TAG_MORE_SETTINGS)) return ACTION_MORE;
        if (containsBytes(bytes, TOKEN_CAPTIONS)) return ACTION_CAPTIONS;
        if (containsBytes(bytes, TOKEN_LOCK_SCREEN)) return ACTION_LOCK_SCREEN;
        if (containsBytes(bytes, TOKEN_QUALITY)) return ACTION_QUALITY;
        if (containsBytes(bytes, TOKEN_SPEED)) return ACTION_PLAYBACK_SPEED;
        return null;
    }

    private static boolean containsBytes(@NonNull byte[] haystack, @NonNull byte[] needle) {
        if (needle.length == 0 || haystack.length < needle.length) {
            return false;
        }
        int limit = haystack.length - needle.length;
        outer:
        for (int i = 0; i <= limit; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    @Nullable
    private static byte[] extractTapHandlerCommandBytes(@NonNull Object tapHandler) {
        Class<?> cls = tapHandler.getClass();
        ensureTapHandlerReflectionCached(cls);
        Field f = cachedCommandHolderField;
        if (f == null) {
            return null;
        }
        try {
            Object holder = f.get(tapHandler);
            if (holder == null) {
                return null;
            }
            Object cmd = cachedCommandFieldIsDirect ? holder : null;
            if (cmd == null && cachedCommandHolderGetter != null) {
                cmd = cachedCommandHolderGetter.invoke(holder);
            }
            return cmd != null ? serializeProto(cmd) : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static void ensureTapHandlerReflectionCached(@NonNull Class<?> cls) {
        if (cachedTapHandlerClass == cls && cachedTapInvokeMethod != null) {
            return;
        }
        synchronized (YouTubeUnifiedMenusHelper.class) {
            if (cachedTapHandlerClass == cls && cachedTapInvokeMethod != null) {
                return;
            }
            Method tapMethod = null;
            Field holderField = null;
            Method holderGetter = null;
            boolean directCmdField = false;

            Class<?> cur = cls;
            while (cur != null && cur != Object.class && tapMethod == null) {
                for (Method m : cur.getDeclaredMethods()) {
                    if (m.getReturnType() != Void.TYPE) {
                        continue;
                    }
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 3
                            && params[0] == View.class
                            && params[2] == MotionEvent.class) {
                        m.setAccessible(true);
                        tapMethod = m;
                        break;
                    }
                }
                cur = cur.getSuperclass();
            }

            cur = cls;
            while (cur != null && cur != Object.class && holderField == null) {
                for (Field f : cur.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) {
                        continue;
                    }
                    Class<?> ft = f.getType();
                    if (ft.isPrimitive() || ft == String.class) {
                        continue;
                    }
                    if (ft.getName().endsWith("CommandOuterClass$Command")) {
                        f.setAccessible(true);
                        holderField = f;
                        directCmdField = true;
                        break;
                    }
                    Method getter = findElementsCommandGetter(ft);
                    if (getter != null) {
                        f.setAccessible(true);
                        holderField = f;
                        holderGetter = getter;
                        directCmdField = false;
                        break;
                    }
                }
                cur = cur.getSuperclass();
            }

            cachedTapInvokeMethod = tapMethod;
            cachedCommandHolderField = holderField;
            cachedCommandHolderGetter = holderGetter;
            cachedCommandFieldIsDirect = directCmdField;
            cachedTapHandlerClass = cls;
        }
    }

    @Nullable
    private static Method findElementsCommandGetter(@NonNull Class<?> holderType) {
        try {
            for (Method m : holderType.getDeclaredMethods()) {
                if (m.getParameterTypes().length == 0
                        && !Modifier.isStatic(m.getModifiers())
                        && m.getReturnType().getName().endsWith("CommandOuterClass$Command")) {
                    m.setAccessible(true);
                    return m;
                }
            }
            for (Method m : holderType.getMethods()) {
                if (m.getParameterTypes().length == 0
                        && !Modifier.isStatic(m.getModifiers())
                        && m.getReturnType().getName().endsWith("CommandOuterClass$Command")) {
                    m.setAccessible(true);
                    return m;
                }
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    private static boolean invokeElementsTapHandler(@NonNull Object tapHandler, @Nullable View anchorView) {
        try {
            ensureTapHandlerReflectionCached(tapHandler.getClass());
            Method m = cachedTapInvokeMethod;
            if (m == null) {
                return false;
            }
            View v = anchorView;
            if (v == null || !v.isAttachedToWindow()) {
                Activity act = currentActivityRef.get();
                v = (act != null && act.getWindow() != null) ? act.getWindow().getDecorView() : null;
            }
            if (v == null) {
                return false;
            }
            long now = SystemClock.uptimeMillis();
            MotionEvent ev = MotionEvent.obtain(now, now, MotionEvent.ACTION_UP, 1f, 1f, 0);
            try {
                m.invoke(tapHandler, v, null, ev);
                return true;
            } finally {
                ev.recycle();
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            Logger.printDebug(() -> "UnifiedMenus invokeElementsTapHandler failed: " + e.getMessage());
            return false;
        }
    }

    @Nullable
    private static byte[] serializeProto(@NonNull Object proto) {
        try {
            Method m = cachedProtoToByteArrayMethod;
            if (m == null || !m.getDeclaringClass().isInstance(proto)) {
                m = proto.getClass().getMethod("toByteArray");
                m.setAccessible(true);
                cachedProtoToByteArrayMethod = m;
            }
            Object res = m.invoke(proto);
            return res instanceof byte[] b ? b : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    @Nullable
    private static Method findRouterExecuteMethod(@NonNull Class<?> routerClass, @NonNull Class<?> cmdClass) {
        Method cached = cachedRouterExecuteMethod;
        if (cached != null && cached.getDeclaringClass().isAssignableFrom(routerClass)) {
            return cached;
        }
        for (Method m : routerClass.getMethods()) {
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 2
                    && m.getReturnType() == Void.TYPE
                    && params[0].isAssignableFrom(cmdClass)
                    && Map.class.isAssignableFrom(params[1])) {
                m.setAccessible(true);
                return m;
            }
        }
        return null;
    }
}
