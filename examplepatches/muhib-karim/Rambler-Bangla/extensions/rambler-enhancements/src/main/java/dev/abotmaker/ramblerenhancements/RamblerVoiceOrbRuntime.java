package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime controller for the Rambler Bangla v40.1.0 Floating Voice Toolbar, Shrinkable Circular
 * Rambler+ Orb, GTA 5-style Radial Selection Wheel, IME Window Overlay &amp; Insets coordination,
 * live voice-level border synchronization, and Classic 4-Dots toolbar panel compaction.
 */
public final class RamblerVoiceOrbRuntime {
    private static final String TAG = "RamblerVoiceOrb";
    public static final String FLOATING_OVERLAY_TAG = "rambler_floating_voice_overlay";
    public static final int LEGACY_CUSTOMIZE_BANNER_ID = 0x7f0b020a;

    private static final long AUTO_START_DELAY_MS = 80L;
    private static final long ORB_HINT_DURATION_MS = 3200L;
    static final long BACKSPACE_CHIP_AUTO_HIDE_MS = 7000L;
    static final long BACKSPACE_CHIP_INITIAL_DELAY_MS = 340L;
    static final long BACKSPACE_CHIP_REPEAT_INTERVAL_MS = 60L;
    static final float BACKSPACE_CHIP_DIAMETER_DP = 36f;
    static final float BACKSPACE_CHIP_SHADOW_PAD_DP = 2f;
    static final long FEEDBACK_PILL_DURATION_MS = 2600L;
    static final long FEEDBACK_PILL_UNDO_DURATION_MS = 4500L;
    static final long LANGUAGE_FEEDBACK_PILL_DURATION_MS = 1500L;
    static final long IDLE_DIM_DELAY_MS = 5000L;
    static final float IDLE_DIM_ALPHA = 0.72f;
    static final float WING_IDLE_DIM_ALPHA = 0.44f;
    static final float EDGE_HANDLE_IDLE_ALPHA = 0.68f;
    public static final int EDGE_DOCK_NONE = RamblerFloatingVoiceToolbarView.EDGE_DOCK_NONE;
    public static final int EDGE_DOCK_LEFT = RamblerFloatingVoiceToolbarView.EDGE_DOCK_LEFT;
    public static final int EDGE_DOCK_RIGHT = RamblerFloatingVoiceToolbarView.EDGE_DOCK_RIGHT;
    private static final int MAX_CONSECUTIVE_PRE_DRAW_CANCELS = 3;
    private static final long[] POST_LANG_SWITCH_PASS_DELAYS_MS = {0L, 60L, 200L};
    private static final float TOUCHABLE_PADDING_DP = 4f;
    private static final long EDITOR_TAP_DEBOUNCE_MS = 120L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Rect LAST_TOUCHABLE_BOUNDS = new Rect();
    private static final java.util.ArrayList<Rect> LAST_TOUCHABLE_RECTS =
            new java.util.ArrayList<Rect>(4);

    private static WeakReference<InputMethodService> activeService =
            new WeakReference<InputMethodService>(null);
    private static volatile boolean floatingModeActive = false;
    private static volatile boolean shrunkOrbMode = false;
    private static volatile boolean radialWheelOpen = false;
    private static volatile boolean orbDragging = false;
    private static volatile boolean backspaceChipAutoActive = false;
    private static volatile boolean lastDictationCommittedInEditor = false;
    private static volatile int lastKnownSelStart = -1;
    private static volatile int lastKnownSelEnd = -1;
    private static volatile long lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
    private static volatile boolean bsWingHiding = false;
    private static volatile boolean sendWingHiding = false;
    private static volatile boolean bsWingBlooming = false;
    private static volatile boolean sendWingBlooming = false;
    private static int bsWingAnimGen = 0;
    private static int sendWingAnimGen = 0;
    private static volatile int edgeDockedSide = EDGE_DOCK_NONE;
    private static volatile float edgeDockedCenterYFrac = -1f;
    private static volatile int activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
    private static volatile int latestSpeechLevel = 0;
    private static volatile RamblerKeyboardThemeSampler.KeyboardPalette activeKeyboardPalette = null;

    private static WeakReference<View> hiddenGboardInputView = new WeakReference<View>(null);
    private static WeakReference<FrameLayout> overlayContainerRef =
            new WeakReference<FrameLayout>(null);
    private static WeakReference<RamblerFloatingVoiceToolbarView> toolbarViewRef =
            new WeakReference<RamblerFloatingVoiceToolbarView>(null);
    private static WeakReference<RamblerRadialWheelView> radialWheelRef =
            new WeakReference<RamblerRadialWheelView>(null);
    private static WeakReference<OrbBackspaceChipView> backspaceChipRef =
            new WeakReference<OrbBackspaceChipView>(null);
    private static WeakReference<OrbSendChipView> sendChipRef =
            new WeakReference<OrbSendChipView>(null);
    private static WeakReference<OrbEdgeHandleView> edgeHandleRef =
            new WeakReference<OrbEdgeHandleView>(null);
    private static WeakReference<TextView> hintPillRef = new WeakReference<TextView>(null);
    private static WeakReference<TextView> feedbackPillRef = new WeakReference<TextView>(null);
    private static WeakReference<View> observedDecorRef = new WeakReference<View>(null);
    private static View.OnLayoutChangeListener decorLayoutListener;
    private static WeakReference<View> guardedDecorRef = new WeakReference<View>(null);
    private static WeakReference<ViewTreeObserver> guardedVtoRef =
            new WeakReference<ViewTreeObserver>(null);
    private static ViewTreeObserver.OnPreDrawListener inputViewGuardListener;
    private static int consecutivePreDrawCancels = 0;

    private static Runnable pendingAutoStartRunnable;
    private static Runnable pendingHintDismissRunnable;
    private static Runnable pendingFeedbackDismissRunnable;
    private static Runnable pendingBackspaceChipHideRunnable;
    private static Runnable pendingPostEditorSyncRunnable;
    private static Runnable pendingPostStartInputRunnable;
    private static Runnable pendingPostConfigRunnable;
    private static Runnable pendingIdleDimRunnable;
    private static final java.util.ArrayList<Runnable> PENDING_LANG_SWITCH_RUNNABLES =
            new java.util.ArrayList<Runnable>(3);

    private RamblerVoiceOrbRuntime() {
    }

    static final String ACTION_IME_LANGUAGE_SETTINGS =
            "android.view.inputmethod.action.IME_LANGUAGE_SETTINGS";
    static final String GBOARD_SETTINGS_ACTIVITY =
            "com.google.android.apps.inputmethod.latin.preference.SettingsActivity";

    interface ActivityLaunchHook {
        boolean launch(Context context, Intent intent);
    }

    private static volatile ActivityLaunchHook testActivityLaunchHook = null;

    static void setActivityLaunchHookForTesting(ActivityLaunchHook hook) {
        testActivityLaunchHook = hook;
    }

    /** Clears all static runtime state between unit tests. */
    public static void resetForTesting() {
        cancelPendingAutoStart();
        cancelHintDismiss();
        cancelFeedbackPillDismiss();
        cancelBackspaceChipAutoHide();
        cancelPostEditorActionSync();
        cancelPostStartInputPass();
        cancelPostConfigRefresh();
        cancelPostLanguageSwitchPasses();
        cancelIdleDim();
        detachInputViewGuard();
        detachDecorLayoutListener();
        activeService = new WeakReference<InputMethodService>(null);
        floatingModeActive = false;
        shrunkOrbMode = false;
        radialWheelOpen = false;
        orbDragging = false;
        backspaceChipAutoActive = false;
        lastDictationCommittedInEditor = false;
        lastKnownSelStart = -1;
        lastKnownSelEnd = -1;
        lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
        bsWingHiding = false;
        sendWingHiding = false;
        bsWingBlooming = false;
        sendWingBlooming = false;
        bsWingAnimGen = 0;
        sendWingAnimGen = 0;
        edgeDockedSide = EDGE_DOCK_NONE;
        edgeDockedCenterYFrac = -1f;
        consecutivePreDrawCancels = 0;
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
        latestSpeechLevel = 0;
        activeKeyboardPalette = null;
        hiddenGboardInputView = new WeakReference<View>(null);
        overlayContainerRef = new WeakReference<FrameLayout>(null);
        toolbarViewRef = new WeakReference<RamblerFloatingVoiceToolbarView>(null);
        radialWheelRef = new WeakReference<RamblerRadialWheelView>(null);
        backspaceChipRef = new WeakReference<OrbBackspaceChipView>(null);
        sendChipRef = new WeakReference<OrbSendChipView>(null);
        edgeHandleRef = new WeakReference<OrbEdgeHandleView>(null);
        hintPillRef = new WeakReference<TextView>(null);
        feedbackPillRef = new WeakReference<TextView>(null);
        LAST_TOUCHABLE_BOUNDS.setEmpty();
        LAST_TOUCHABLE_RECTS.clear();
        testActivityLaunchHook = null;
    }

    /** Returns the currently captured Gboard {@link InputMethodService}, or {@code null}. */
    public static InputMethodService getActiveInputMethodService() {
        return activeService.get();
    }

    /**
     * Bytecode hook queried by {@code DefaultRamblerUiManager.g()} and insets handling.
     * Single volatile boolean read on the hot path.
     */
    public static boolean isFloatingModeActive() {
        return floatingModeActive;
    }

    public static boolean isShrunkOrbMode() {
        return shrunkOrbMode;
    }

    public static boolean isRadialWheelOpen() {
        return radialWheelOpen;
    }

    public static boolean isEdgeDocked() {
        return floatingModeActive && edgeDockedSide != EDGE_DOCK_NONE;
    }

    public static int getEdgeDockedSide() {
        return floatingModeActive ? edgeDockedSide : EDGE_DOCK_NONE;
    }

    public static void dockToEdge(final int side) {
        if (side != EDGE_DOCK_LEFT && side != EDGE_DOCK_RIGHT) {
            return;
        }
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                if (!floatingModeActive || tb == null) {
                    return;
                }
                Rect r = computeWidgetBoundsInOverlay(tb);
                dockToEdgeOnMain(tb.getContext(), side, r.centerY());
            }
        });
    }

    public static void undockFromEdge() {
        runOnMain(new Runnable() {
            @Override
            public void run() {
                if (!floatingModeActive || edgeDockedSide == EDGE_DOCK_NONE) {
                    return;
                }
                OrbEdgeHandleView handle = edgeHandleRef.get();
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                Context ctx = handle != null
                        ? handle.getContext()
                        : (tb != null ? tb.getContext() : activeService.get());
                int centerY = handle != null ? computeWidgetBoundsInOverlay(handle).centerY() : -1;
                undockFromEdgeOnMain(ctx, centerY);
            }
        });
    }

    public static int getActiveVoiceStage() {
        return activeVoiceStage;
    }

    public static int getLatestSpeechLevel() {
        return latestSpeechLevel;
    }

    static RamblerFloatingVoiceToolbarView getToolbarViewForTesting() {
        return toolbarViewRef.get();
    }

    static RamblerRadialWheelView getRadialWheelViewForTesting() {
        return radialWheelRef.get();
    }

    static FrameLayout getOverlayContainerForTesting() {
        return overlayContainerRef.get();
    }

    static TextView getHintPillViewForTesting() {
        return hintPillRef.get();
    }

    static TextView getFeedbackPillViewForTesting() {
        return feedbackPillRef.get();
    }

    static View getBackspaceChipViewForTesting() {
        return backspaceChipRef.get();
    }

    static View getSendChipViewForTesting() {
        return sendChipRef.get();
    }

    static View getEdgeHandleViewForTesting() {
        return edgeHandleRef.get();
    }

    static boolean triggerInputViewPreDrawGuardForTesting() {
        ViewTreeObserver.OnPreDrawListener listener = inputViewGuardListener;
        return listener == null || listener.onPreDraw();
    }

    static RamblerKeyboardThemeSampler.KeyboardPalette getActiveKeyboardPaletteForTesting() {
        return activeKeyboardPalette;
    }

    static Rect getLastTouchableBoundsForTesting() {
        return new Rect(LAST_TOUCHABLE_BOUNDS);
    }

    static List<Rect> getLastTouchableRectsForTesting() {
        java.util.ArrayList<Rect> copy = new java.util.ArrayList<Rect>(LAST_TOUCHABLE_RECTS.size());
        for (int i = 0; i < LAST_TOUCHABLE_RECTS.size(); i++) {
            copy.add(new Rect(LAST_TOUCHABLE_RECTS.get(i)));
        }
        return copy;
    }

    /**
     * Shows a sleek, keyboard-theme-matched feedback pill right above/below the Orb or Toolbar
     * for {@code 2600 ms} (or {@code 4500 ms} with a tappable {@code " · Undo"} action when
     * {@code undoAction != null}). Marshals safely to the main thread.
     */
    public static void showCommandFeedbackPill(final String label, final Runnable undoAction) {
        if (label == null || label.trim().isEmpty()) {
            return;
        }
        final String cleanLabel = label.trim();
        runOnMain(new Runnable() {
            @Override
            public void run() {
                showCommandFeedbackPillOnMain(cleanLabel, undoAction);
            }
        });
    }

    /**
     * Switches Gboard's active keyboard language by voice-command query:
     * {@code "bn"}/{@code "bangla"} (pure Bengali, non-mixed), {@code "mixed"} (Bangla/Mixed
     * transliteration), or {@code "en"}/{@code "english"}, refreshing the live badge if switched.
     */
    public static boolean switchLanguageByQuery(Context ctx, String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        Context effectiveCtx = ctx != null ? ctx : activeService.get();
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> enabled =
                RamblerVoiceOrbLanguageBridge.getEnabledLanguages(effectiveCtx);
        if (enabled.isEmpty()) {
            return false;
        }
        RamblerVoiceOrbLanguageBridge.LanguageOption match = matchLanguageOption(enabled, query);
        if (match == null) {
            return false;
        }
        if (!RamblerVoiceOrbLanguageBridge.switchTo(effectiveCtx, match)) {
            return false;
        }
        final RamblerVoiceOrbLanguageBridge.LanguageOption switchedOption = match;
        final Context finalCtx = effectiveCtx;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null && switchedOption.badge != null && !switchedOption.badge.isEmpty()) {
                    toolbar.setActiveLanguageBadge(switchedOption.badge);
                }
                OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
                if (edgeHandle != null && switchedOption.badge != null && !switchedOption.badge.isEmpty()) {
                    edgeHandle.setActiveLanguageBadge(switchedOption.badge);
                }
                if (floatingModeActive) {
                    Context uiCtx = toolbar != null ? toolbar.getContext() : finalCtx;
                    wakeOrbFromIdleDimOnMain(uiCtx);
                    enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(uiCtx);
                    showLanguageSwitchFeedbackOnMain(switchedOption);
                }
            }
        });
        return true;
    }

    /** Expands the shrunk Circular Orb back into the Full Floating Voice Toolbar on main thread. */
    public static void expandFromOrb() {
        runOnMain(new Runnable() {
            @Override
            public void run() {
                if (!floatingModeActive) {
                    return;
                }
                if (edgeDockedSide != EDGE_DOCK_NONE) {
                    OrbEdgeHandleView h = edgeHandleRef.get();
                    RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                    Context ctx = h != null ? h.getContext() : (tb != null ? tb.getContext() : activeService.get());
                    undockFromEdgeOnMain(ctx, h != null ? computeWidgetBoundsInOverlay(h).centerY() : -1);
                }
                if (!shrunkOrbMode) {
                    return;
                }
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null && toolbar.isShrunk()) {
                    expandFromOrbOnMain(toolbar.getContext(), toolbar);
                }
            }
        });
    }

    /** Shrinks the Full Floating Voice Toolbar into the Circular Rambler+ Orb on main thread. */
    public static void shrinkToOrb() {
        runOnMain(new Runnable() {
            @Override
            public void run() {
                if (!floatingModeActive) {
                    return;
                }
                if (edgeDockedSide != EDGE_DOCK_NONE) {
                    OrbEdgeHandleView h = edgeHandleRef.get();
                    RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                    Context ctx = h != null ? h.getContext() : (tb != null ? tb.getContext() : activeService.get());
                    undockFromEdgeOnMain(ctx, h != null ? computeWidgetBoundsInOverlay(h).centerY() : -1);
                }
                if (shrunkOrbMode) {
                    return;
                }
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null && !toolbar.isShrunk()) {
                    shrinkToOrbOnMain(toolbar.getContext(), toolbar);
                }
            }
        });
    }

    /** Toggles Floating Voice Toolbar mode on or off from the single quick-menu access point. */
    public static void toggleVoiceToolbarMode(Context context) {
        if (floatingModeActive) {
            exitFloatingMode();
        } else {
            enterFloatingMode(context);
        }
    }

    /** Enters Floating Voice Toolbar / Circular Orb mode inside the IME window overlay. */
    public static void enterFloatingMode(final Context context) {
        runOnMain(new Runnable() {
            @Override
            public void run() {
                enterFloatingModeOnMain(context);
            }
        });
    }

    /** Exits Floating Voice Toolbar mode and restores Gboard's full QWERTY keyboard &amp; insets. */
    public static void exitFloatingMode() {
        runOnMain(new Runnable() {
            @Override
            public void run() {
                exitFloatingModeOnMain();
            }
        });
    }

    /**
     * Captures the live {@link InputMethodService} and enforces fail-safe keyboard restoration
     * whenever the user enters a password, PIN, OTP, numeric, phone, datetime, or incognito field.
     */
    public static void onInputViewStarted(Object receiver, final EditorInfo info) {
        try {
            RamblerBluetoothAudioRuntime.onInputViewStarted();
            if (receiver instanceof InputMethodService ims) {
                activeService = new WeakReference<InputMethodService>(ims);
            }
            cancelBackspaceChipAutoHide();
            backspaceChipAutoActive = false;
            lastDictationCommittedInEditor = false;
            lastKnownSelStart = info != null ? info.initialSelStart : -1;
            lastKnownSelEnd = info != null ? info.initialSelEnd : -1;
            lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
            cancelPostEditorActionSync();
            notifyVoiceCommandEditorChangedSafely(info);
            if (!floatingModeActive) {
                return;
            }
            if (isSensitiveOrNumericEditor(info)) {
                exitFloatingMode();
                return;
            }
            final Context ctx = receiver instanceof Context c ? c : activeService.get();
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    resumeFloatingOverlayOnMain(ctx, info);
                }
            });
            // Gboard's Lphr.onStartInputView may call onCreateInputView() + setInputView(newView)
            // AFTER our index-0 hook runs (e.g. foldable switch, DPI/theme change, memory trim).
            // Post a deferred pass to re-hide any newly created InputView and sync insets.
            schedulePostStartInputPass(ctx, info);
        } catch (Throwable err) {
            logWarningSafely("onInputViewStarted failed", err);
        }
    }

    /**
     * Bytecode hook invoked from {@code InputMethodService.onUpdateSelection} so Smart Dynamic
     * Split Wings react immediately when text is entered, edited, selected, or cleared.
     */
    public static void onSelectionUpdated(
            Object receiver, final int newSelStart, final int newSelEnd) {
        if (!floatingModeActive) {
            return;
        }
        try {
            if (receiver instanceof InputMethodService ims) {
                activeService = new WeakReference<InputMethodService>(ims);
            }
            lastKnownSelStart = newSelStart;
            lastKnownSelEnd = newSelEnd;
            lastDictationCommittedInEditor = false;
            if (!shrunkOrbMode
                    || edgeDockedSide != EDGE_DOCK_NONE
                    || radialWheelOpen
                    || orbDragging
                    || activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
                return;
            }
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    onSelectionUpdatedOnMain(newSelStart, newSelEnd);
                }
            });
        } catch (Throwable err) {
            logWarningSafely("onSelectionUpdated failed", err);
        }
    }

    /**
     * Bytecode hook invoked from {@code InputMethodService.onViewClicked(boolean)} so tapping
     * the exact same cursor offset after Auto-Hide wings folded wakes and blooms the wings again.
     */
    public static void onEditorViewClicked(Object receiver, boolean focusChanged) {
        onEditorTapped(receiver);
    }

    /**
     * Bytecode hook invoked from {@code InputMethodService.onShowInputRequested(int, boolean)}
     * so custom editors/WebViews that request soft input on same-cursor taps also wake hidden wings.
     */
    public static void onShowInputRequested(Object receiver, boolean configChange) {
        if (configChange) {
            return;
        }
        onEditorTapped(receiver);
    }

    private static void onEditorTapped(Object receiver) {
        if (!floatingModeActive) {
            return;
        }
        try {
            if (receiver instanceof InputMethodService ims) {
                activeService = new WeakReference<InputMethodService>(ims);
            }
            if (!shrunkOrbMode
                    || edgeDockedSide != EDGE_DOCK_NONE
                    || radialWheelOpen
                    || orbDragging
                    || activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
                return;
            }
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    onEditorTappedOnMain();
                }
            });
        } catch (Throwable err) {
            logWarningSafely("onEditorTapped failed", err);
        }
    }

    /** Stops animations, closes any open radial wheel, and resets dictation border when input ends. */
    public static void onInputViewFinished() {
        try {
            RamblerBluetoothAudioRuntime.onInputViewClosed();
            notifyVoiceCommandEditorChangedSafely(null);
            cancelPendingAutoStart();
            cancelHintDismiss();
            cancelFeedbackPillDismiss();
            cancelIdleDim();
            activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
            latestSpeechLevel = 0;
            radialWheelOpen = false;
            orbDragging = false;
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    dismissHintPillOnMain();
                    dismissFeedbackPillOnMain();
                    OrbBackspaceChipView chip = backspaceChipRef.get();
                    if (chip != null) {
                        chip.cancelInteractions();
                    }
                    OrbSendChipView sendChip = sendChipRef.get();
                    if (sendChip != null) {
                        sendChip.cancelInteractions();
                    }
                    OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
                    if (edgeHandle != null) {
                        edgeHandle.animate().cancel();
                        edgeHandle.setAlpha(1.0f);
                        edgeHandle.cancelInteractions();
                    }
                    RamblerRadialWheelView wheel = radialWheelRef.get();
                    if (wheel != null) {
                        wheel.cancelAndDismiss();
                    }
                    RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                    if (toolbar != null) {
                        toolbar.animate().cancel();
                        toolbar.setAlpha(1.0f);
                        toolbar.cancelTransientInteractions();
                        toolbar.resetVoiceBorder();
                    }
                }
            });
        } catch (Throwable err) {
            logWarningSafely("onInputViewFinished failed", err);
        }
    }

    /** Hides the floating overlay and stops all timers/animations when the IME window hides. */
    public static void onInputWindowHidden() {
        try {
            RamblerBluetoothAudioRuntime.onInputViewClosed();
            notifyVoiceCommandEditorChangedSafely(null);
            cancelPendingAutoStart();
            cancelHintDismiss();
            cancelFeedbackPillDismiss();
            cancelBackspaceChipAutoHide();
            cancelPostEditorActionSync();
            cancelPostStartInputPass();
            cancelPostConfigRefresh();
            cancelPostLanguageSwitchPasses();
            cancelIdleDim();
            detachInputViewGuard();
            activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
            latestSpeechLevel = 0;
            radialWheelOpen = false;
            orbDragging = false;
            backspaceChipAutoActive = false;
            lastDictationCommittedInEditor = false;
            lastKnownSelStart = -1;
            lastKnownSelEnd = -1;
            lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    dismissHintPillOnMain();
                    dismissFeedbackPillOnMain();
                    hideBackspaceChipOnMain();
                    RamblerRadialWheelView wheel = radialWheelRef.get();
                    if (wheel != null) {
                        wheel.cancelAndDismiss();
                    }
                    RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                    if (toolbar != null) {
                        toolbar.animate().cancel();
                        toolbar.setAlpha(1.0f);
                        toolbar.cancelTransientInteractions();
                        toolbar.resetVoiceBorder();
                    }
                    OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
                    if (edgeHandle != null) {
                        edgeHandle.animate().cancel();
                        edgeHandle.setAlpha(1.0f);
                        edgeHandle.cancelInteractions();
                        edgeHandle.clearSystemGestureExclusion();
                    }
                    FrameLayout overlay = overlayContainerRef.get();
                    if (overlay != null) {
                        overlay.setVisibility(View.GONE);
                    }
                }
            });
        } catch (Throwable err) {
            logWarningSafely("onInputWindowHidden failed", err);
        }
    }

    /**
     * Bytecode hook invoked at the start of {@code InputMethodService.onConfigurationChanged}.
     * Re-computes safe screen bounds and re-applies persisted normalized {@code (xFrac, yFrac)}
     * coordinates on rotation, fold/unfold, or dark-mode change.
     */
    public static void onConfigurationChanged(Object service, final Configuration newConfig) {
        if (!floatingModeActive) {
            return;
        }
        try {
            if (service instanceof InputMethodService ims) {
                activeService = new WeakReference<InputMethodService>(ims);
            }
            final InputMethodService target = service instanceof InputMethodService s
                    ? s
                    : activeService.get();
            final Boolean forcedDark = extractForcedDarkMode(newConfig);
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    repositionForConfigurationChangeOnMain(target, forcedDark);
                }
            });
            // Hook runs at index 0 before Lphr.onConfigurationChanged updates resources;
            // schedule a post-super pass so dark-mode-only switches refresh cleanly too.
            schedulePostConfigRefresh(forcedDark);
        } catch (Throwable err) {
            logWarningSafely("onConfigurationChanged failed safely", err);
        }
    }

    /**
     * Bytecode hook invoked before every {@code return-void} of
     * {@code InputMethodService.onComputeInsets(Insets)}.
     *
     * <p>Returns immediately on line 1 when inactive (single volatile boolean read). While active,
     * keeps {@code contentTopInsets} and {@code visibleTopInsets} at {@code decorHeight} so the
     * underlying app NEVER resizes or jumps, and sets {@code TOUCHABLE_INSETS_REGION} tightly
     * around the floating toolbar/orb (+4dp padding) or full-screen while the GTA 5 wheel is open.</p>
     */
    public static void adjustComputeInsets(
            Object service, InputMethodService.Insets outInsets) {
        if (!floatingModeActive || outInsets == null) {
            return;
        }
        try {
            InputMethodService ims = service instanceof InputMethodService s
                    ? s
                    : activeService.get();
            FrameLayout overlay = overlayContainerRef.get();
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
            boolean dockedVisible = edgeDockedSide != EDGE_DOCK_NONE
                    && edgeHandle != null
                    && edgeHandle.getVisibility() == View.VISIBLE;
            boolean toolbarVisible = toolbar != null && toolbar.getVisibility() == View.VISIBLE;
            if (overlay == null
                    || overlay.getVisibility() != View.VISIBLE
                    || (!dockedVisible && !toolbarVisible)) {
                return;
            }
            View decorView = resolveDecorView(ims, overlay);
            if (decorView == null) {
                return;
            }
            int decorWidth = decorView.getWidth();
            if (decorWidth <= 0) {
                decorWidth = decorView.getMeasuredWidth();
            }
            int decorHeight = decorView.getHeight();
            if (decorHeight <= 0) {
                decorHeight = decorView.getMeasuredHeight();
            }
            if (decorWidth <= 0 || decorHeight <= 0) {
                return;
            }

            // Underlying app never resizes/jumps when floating toolbar/orb is active!
            // Also enforce primary Gboard InputView stays GONE if Gboard attempted to re-show it
            // (e.g. during async language switching via pib/pjz.f(0)).
            if (ims != null) {
                Dialog dlg = ims.getWindow();
                Window win = dlg != null ? dlg.getWindow() : null;
                if (win != null) {
                    hidePrimaryInputViews(win);
                }
            }
            outInsets.contentTopInsets = decorHeight;
            outInsets.visibleTopInsets = decorHeight;
            outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;

            if (radialWheelOpen) {
                LAST_TOUCHABLE_BOUNDS.set(0, 0, decorWidth, decorHeight);
                LAST_TOUCHABLE_RECTS.clear();
                LAST_TOUCHABLE_RECTS.add(new Rect(0, 0, decorWidth, decorHeight));
                if (outInsets.touchableRegion != null) {
                    outInsets.touchableRegion.set(0, 0, decorWidth, decorHeight);
                }
                return;
            }

            Context ctx = dockedVisible ? edgeHandle.getContext() : toolbar.getContext();
            int padPx = dpToPx(ctx, TOUCHABLE_PADDING_DP);
            View primaryView = dockedVisible ? edgeHandle : toolbar;
            Rect widgetRect = computeWidgetBoundsInDecor(overlay, primaryView);
            Rect primaryTouch = expandAndClampRect(widgetRect, padPx, decorWidth, decorHeight);
            if (primaryTouch.isEmpty()) {
                return;
            }

            Rect unionEnvelope = new Rect(primaryTouch);
            LAST_TOUCHABLE_RECTS.clear();
            LAST_TOUCHABLE_RECTS.add(new Rect(primaryTouch));
            if (outInsets.touchableRegion != null) {
                outInsets.touchableRegion.set(primaryTouch);
            }

            if (!dockedVisible) {
                // Union visible non-folding split wings using resting bounds (ignoring transient bloom translationX)
                // so the full 40dp outer wing edge is clickable immediately from frame 0.
                if (!bsWingHiding) {
                    unionVisibleChildIntoInsets(
                            overlay, backspaceChipRef.get(), padPx, decorWidth, decorHeight,
                            outInsets.touchableRegion, unionEnvelope, true);
                }
                if (!sendWingHiding) {
                    unionVisibleChildIntoInsets(
                            overlay, sendChipRef.get(), padPx, decorWidth, decorHeight,
                            outInsets.touchableRegion, unionEnvelope, true);
                }
                unionVisibleChildIntoInsets(
                        overlay, hintPillRef.get(), padPx, decorWidth, decorHeight,
                        outInsets.touchableRegion, unionEnvelope, false);
                unionVisibleChildIntoInsets(
                        overlay, feedbackPillRef.get(), padPx, decorWidth, decorHeight,
                        outInsets.touchableRegion, unionEnvelope, false);
            }

            LAST_TOUCHABLE_BOUNDS.set(unionEnvelope);
        } catch (Throwable err) {
            logWarningSafely("adjustComputeInsets failed safely", err);
        }
    }

    /** Voice lifecycle callback: Rambler started listening. */
    public static void onVoiceSessionStart() {
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null) {
                    Context uiCtx = toolbar.getContext();
                    if (edgeDockedSide != EDGE_DOCK_NONE) {
                        OrbEdgeHandleView h = edgeHandleRef.get();
                        undockFromEdgeOnMain(
                                uiCtx,
                                h != null ? computeWidgetBoundsInOverlay(h).centerY() : -1);
                    }
                    wakeOrbFromIdleDimOnMain(uiCtx);
                    toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING);
                    if (floatingModeActive && shrunkOrbMode && !radialWheelOpen && !orbDragging) {
                        syncBackspaceChipOnMain(uiCtx, false);
                        requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                    }
                }
            }
        });
    }

    /** Voice lifecycle callback: live microphone speech amplitude (0..100). */
    public static void onVoiceSpeechLevel(int level) {
        final int clamped = Math.max(0, Math.min(100, level));
        latestSpeechLevel = clamped;
        final boolean promoteToListening =
                (activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE && clamped > 0);
        if (promoteToListening) {
            activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;
        }
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null) {
                    if (promoteToListening
                            && toolbar.getVoiceStage() == RamblerBorderWaveformRenderer.STAGE_IDLE) {
                        Context uiCtx = toolbar.getContext();
                        if (edgeDockedSide != EDGE_DOCK_NONE) {
                            OrbEdgeHandleView h = edgeHandleRef.get();
                            undockFromEdgeOnMain(
                                    uiCtx,
                                    h != null ? computeWidgetBoundsInOverlay(h).centerY() : -1);
                        }
                        wakeOrbFromIdleDimOnMain(uiCtx);
                        toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING);
                        if (floatingModeActive && shrunkOrbMode && !radialWheelOpen && !orbDragging) {
                            syncBackspaceChipOnMain(uiCtx, false);
                            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                        }
                    }
                    toolbar.setSpeechLevel(clamped);
                }
            }
        });
    }

    /** Voice lifecycle callback: speech ended, Rambler is transcribing. */
    public static void onVoiceProcessing() {
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_PROCESSING;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null) {
                    Context uiCtx = toolbar.getContext();
                    wakeOrbFromIdleDimOnMain(uiCtx);
                    toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_PROCESSING);
                    if (floatingModeActive && shrunkOrbMode && !radialWheelOpen && !orbDragging) {
                        syncBackspaceChipOnMain(uiCtx, false);
                        requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                    }
                }
            }
        });
    }

    /** Voice lifecycle callback: Rambler session ended or aborted. */
    public static void onVoiceStop() {
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
        latestSpeechLevel = 0;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null) {
                    Context uiCtx = toolbar.getContext();
                    toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_IDLE);
                    if (floatingModeActive && shrunkOrbMode && !radialWheelOpen && !orbDragging) {
                        syncBackspaceChipOnMain(uiCtx, false);
                        requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                    }
                    scheduleIdleDimIfEligible(uiCtx);
                }
            }
        });
    }

    /** Voice lifecycle callback: dictation committed — fires celebratory 280ms border sweep! */
    public static void onDictationCommitted() {
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
        latestSpeechLevel = 0;
        lastDictationCommittedInEditor = true;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null) {
                    Context uiCtx = toolbar.getContext();
                    toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_IDLE);
                    toolbar.triggerCommitSweep();
                    wakeOrbFromIdleDimOnMain(uiCtx);
                    if (floatingModeActive && shrunkOrbMode && !radialWheelOpen && !orbDragging) {
                        syncBackspaceChipOnMain(uiCtx, true);
                        requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                    }
                    scheduleIdleDimIfEligible(uiCtx);
                }
            }
        });
    }

    /**
     * Bytecode hook for Classic 4-Dots toolbar grid compaction ({@code res/a26.xml}).
     * <ol>
     *   <li>Hides the permanent {@code "Hold and drag to customize"} banner ({@code 0x7f0b020a})
     *       or any direct {@link TextView} sibling above the {@code ScrollView}.</li>
     *   <li>Zeroes excessive top margin and trims top padding (&gt; 4dp &rarr; 2dp) on the
     *       {@code ScrollView} wrapper.</li>
     *   <li>When {@code panel.getChildCount() >= 9} (3+ rows), caps excessive vertical padding
     *       (&gt; 12dp total &rarr; 4dp top/bottom) on direct tile children so all rows fit cleanly
     *       on one screen without clipping.</li>
     * </ol>
     * Idempotent and fail-safe on detached or unexpected view hierarchies.
     */
    public static void compactLegacyAccessPointsPanel(ViewGroup panel) {
        if (panel == null) {
            return;
        }
        try {
            Context ctx = panel.getContext();
            int dp2 = dpToPx(ctx, 2f);
            int dp4 = dpToPx(ctx, 4f);
            int dp12 = dpToPx(ctx, 12f);

            ViewParent parentObj = panel.getParent();
            if (parentObj instanceof View scrollCandidate) {
                ViewGroup.LayoutParams lp = scrollCandidate.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams mlp && mlp.topMargin > 0) {
                    mlp.topMargin = 0;
                    scrollCandidate.setLayoutParams(mlp);
                }
                if (scrollCandidate.getPaddingTop() > dp4) {
                    scrollCandidate.setPadding(
                            scrollCandidate.getPaddingLeft(),
                            dp2,
                            scrollCandidate.getPaddingRight(),
                            scrollCandidate.getPaddingBottom());
                }

                ViewParent grandParentObj = scrollCandidate.getParent();
                if (grandParentObj instanceof ViewGroup container) {
                    int scrollIndex = container.indexOfChild(scrollCandidate);
                    int childCount = container.getChildCount();
                    for (int i = 0; i < childCount; i++) {
                        View sibling = container.getChildAt(i);
                        if (sibling == null || sibling == scrollCandidate) {
                            continue;
                        }
                        boolean isExactBanner = sibling.getId() == LEGACY_CUSTOMIZE_BANNER_ID;
                        boolean isTextAboveScroll = (sibling instanceof TextView)
                                && (scrollIndex < 0 || i < scrollIndex);
                        if ((isExactBanner || isTextAboveScroll)
                                && sibling.getVisibility() != View.GONE) {
                            sibling.setVisibility(View.GONE);
                        }
                    }
                }
            }

            int tileCount = panel.getChildCount();
            if (tileCount >= 9) {
                for (int i = 0; i < tileCount; i++) {
                    View tile = panel.getChildAt(i);
                    if (tile == null) {
                        continue;
                    }
                    if (tile.getPaddingTop() + tile.getPaddingBottom() > dp12) {
                        tile.setPadding(
                                tile.getPaddingLeft(),
                                dp4,
                                tile.getPaddingRight(),
                                dp4);
                    }
                }
            }
        } catch (Throwable err) {
            logWarningSafely("compactLegacyAccessPointsPanel failed safely", err);
        }
    }

    static boolean isSensitiveOrNumericEditor(EditorInfo info) {
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(info)) {
            return true;
        }
        if (info == null) {
            return true;
        }
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        if (cls == InputType.TYPE_CLASS_NUMBER
                || cls == InputType.TYPE_CLASS_PHONE
                || cls == InputType.TYPE_CLASS_DATETIME) {
            return true;
        }
        if (cls == InputType.TYPE_CLASS_TEXT) {
            int var = info.inputType & InputType.TYPE_MASK_VARIATION;
            if (var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD) {
                return true;
            }
        }
        if (info.privateImeOptions != null) {
            String lower = info.privateImeOptions.toLowerCase(Locale.US);
            if (lower.contains("otp") || lower.contains("pin") || lower.contains("password")) {
                return true;
            }
        }
        return false;
    }

    // ---- Internal Main-Thread Overlay Transitions ----

    private static void enterFloatingModeOnMain(Context context) {
        try {
            InputMethodService service = activeService.get();
            if (service == null) {
                return;
            }
            EditorInfo currentInfo = service.getCurrentInputEditorInfo();
            if (currentInfo != null && isSensitiveOrNumericEditor(currentInfo)) {
                return;
            }
            Dialog dialog = service.getWindow();
            Window window = dialog != null ? dialog.getWindow() : null;
            View decorRaw = window != null ? window.getDecorView() : null;
            if (!(decorRaw instanceof ViewGroup decorView)) {
                return;
            }
            // Prefer live IME window Context (correct theme, accent, uiMode, and display metrics
            // across foldables, DeX, multi-display, and Android 8-11).
            final Context uiCtx = resolveUiContext(decorView, service, context);

            // Sample Gboard's live InputView theme palette BEFORE hiding it!
            RamblerKeyboardThemeSampler.KeyboardPalette sampledPalette =
                    sampleKeyboardPaletteFromWindow(uiCtx, window, null, false);
            activeKeyboardPalette = sampledPalette;

            // Ensure Gboard's native collapsed voice widget mode & RAMBLER accessory mode are off.
            RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(uiCtx);
            endNativeRamblerAccessoryModeIfNeeded(uiCtx);

            // Hide Gboard's primary InputView while keeping it attached so Lflz/Lflb stay alive.
            hidePrimaryInputViews(window);

            // Remove any stale overlay with the same tag (cancel/bump any in-flight wing animations first).
            hideBackspaceChipOnMain();
            View existingOverlay = findFloatingOverlay(decorView);
            if (existingOverlay != null) {
                decorView.removeView(existingOverlay);
            }

            boolean shrunk = RamblerEnhancementsSettings.readFloatingToolbarShrunk(uiCtx);
            boolean vertical = RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL.equals(
                    RamblerEnhancementsSettings.readFloatingToolbarOrientation(uiCtx));

            FrameLayout overlay = new FrameLayout(uiCtx);
            overlay.setTag(FLOATING_OVERLAY_TAG);
            overlay.setBackgroundColor(Color.TRANSPARENT);
            overlay.setClipChildren(false);
            overlay.setClipToPadding(false);

            final RamblerFloatingVoiceToolbarView toolbar =
                    new RamblerFloatingVoiceToolbarView(uiCtx);
            toolbar.applyKeyboardPalette(sampledPalette);
            toolbar.setSideDockEnabled(RamblerEnhancementsSettings.readOrbSideDockEnabled(uiCtx));
            toolbar.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(
                    RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(uiCtx)));
            toolbar.setMode(shrunk, vertical);
            toolbar.setVoiceStage(activeVoiceStage);
            toolbar.setSpeechLevel(latestSpeechLevel);
            toolbar.setCurrentImeAction(resolveImeAction(currentInfo));

            final OrbBackspaceChipView backspaceChip = createBackspaceChip(uiCtx, sampledPalette);
            final OrbSendChipView sendChip = createSendChip(uiCtx, sampledPalette, resolveImeAction(currentInfo));
            final OrbEdgeHandleView edgeHandle = createEdgeHandle(uiCtx, sampledPalette);
            syncActiveLanguageBadge(uiCtx, toolbar, edgeHandle);

            final RamblerRadialWheelView wheel = new RamblerRadialWheelView(uiCtx);
            wheel.applyKeyboardPalette(sampledPalette);
            wheel.setListener(new RamblerRadialWheelView.Listener() {
                @Override
                public void onSectorCommitted(RamblerRadialWheelView.Sector sector) {
                    radialWheelOpen = false;
                    if (sector != null) {
                        handleWheelSectorCommittedOnMain(toolbar.getContext(), sector);
                    }
                    syncBackspaceChipOnMain(toolbar.getContext(), false);
                    scheduleIdleDimIfEligible(toolbar.getContext());
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                }

                @Override
                public void onWheelCancelled() {
                    radialWheelOpen = false;
                    syncBackspaceChipOnMain(toolbar.getContext(), false);
                    scheduleIdleDimIfEligible(toolbar.getContext());
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                }
            });

            toolbar.setListener(createToolbarListener(toolbar, wheel));

            RectF safe = computeSafeBounds(uiCtx, decorView);
            toolbar.setDragBounds(safe);
            int[] prefSize = new int[2];
            toolbar.computePreferredSizePx(prefSize);
            int[] pos = computeInitialWidgetMargins(uiCtx, shrunk, prefSize[0], prefSize[1], safe);

            FrameLayout.LayoutParams chipLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chipLp.gravity = Gravity.TOP | Gravity.LEFT;
            overlay.addView(backspaceChip, chipLp);

            FrameLayout.LayoutParams sendChipLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sendChipLp.gravity = Gravity.TOP | Gravity.LEFT;
            overlay.addView(sendChip, sendChipLp);

            FrameLayout.LayoutParams widgetLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            // Explicit LEFT (not START) so absolute pixel leftMargin aligns with touchableRegion in RTL locales!
            // Added AFTER split wings so wings literally glide out from behind the circular Orb.
            widgetLp.gravity = Gravity.TOP | Gravity.LEFT;
            widgetLp.leftMargin = pos[0];
            widgetLp.topMargin = pos[1];
            overlay.addView(toolbar, widgetLp);

            FrameLayout.LayoutParams handleLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            handleLp.gravity = Gravity.TOP | Gravity.LEFT;
            overlay.addView(edgeHandle, handleLp);

            FrameLayout.LayoutParams wheelLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            overlay.addView(wheel, wheelLp);

            ViewGroup.LayoutParams overlayLp = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            decorView.addView(overlay, overlayLp);
            overlay.setVisibility(View.VISIBLE);

            overlayContainerRef = new WeakReference<FrameLayout>(overlay);
            toolbarViewRef = new WeakReference<RamblerFloatingVoiceToolbarView>(toolbar);
            radialWheelRef = new WeakReference<RamblerRadialWheelView>(wheel);
            backspaceChipRef = new WeakReference<OrbBackspaceChipView>(backspaceChip);
            sendChipRef = new WeakReference<OrbSendChipView>(sendChip);
            edgeHandleRef = new WeakReference<OrbEdgeHandleView>(edgeHandle);

            floatingModeActive = true;
            shrunkOrbMode = shrunk;
            radialWheelOpen = false;
            orbDragging = false;
            backspaceChipAutoActive = false;
            bsWingHiding = false;
            sendWingHiding = false;
            bsWingBlooming = false;
            sendWingBlooming = false;
            edgeDockedSide = EDGE_DOCK_NONE;
            edgeDockedCenterYFrac = -1f;

            syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
            attachDecorLayoutListener(decorView);
            attachInputViewGuard(decorView);
            wakeOrbFromIdleDimOnMain(uiCtx);
            requestInsetsRelayout(service, overlay);
            scheduleAutoStartIfEnabled(uiCtx);
        } catch (Throwable err) {
            logWarningSafely("enterFloatingMode failed", err);
        }
    }

    private static void resumeFloatingOverlayOnMain(Context ctx, EditorInfo info) {
        try {
            InputMethodService service = activeService.get();
            if (service == null || !floatingModeActive) {
                return;
            }
            Dialog dialog = service.getWindow();
            Window window = dialog != null ? dialog.getWindow() : null;
            View decor = window != null ? window.getDecorView() : resolveDecorView(service, overlayContainerRef.get());
            Context uiCtx = resolveUiContext(decor, service, ctx);
            FrameLayout overlay = overlayContainerRef.get();
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (overlay == null || toolbar == null || overlay.getParent() == null) {
                enterFloatingModeOnMain(uiCtx);
                return;
            }

            // Re-sample live keyboard theme palette BEFORE hiding any recreated InputView
            RamblerKeyboardThemeSampler.KeyboardPalette sampledPalette =
                    sampleKeyboardPaletteFromWindow(uiCtx, window, null, true);
            applyPaletteToActiveOverlayViews(sampledPalette);

            hidePrimaryInputViews(window);

            overlay.setVisibility(View.VISIBLE);
            toolbar.setSideDockEnabled(RamblerEnhancementsSettings.readOrbSideDockEnabled(uiCtx));
            toolbar.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(
                    RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(uiCtx)));
            int imeAction = resolveImeAction(info);
            toolbar.setCurrentImeAction(imeAction);
            OrbSendChipView sendChip = sendChipRef.get();
            if (sendChip != null) {
                sendChip.setCurrentImeAction(imeAction);
            }
            OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
            syncActiveLanguageBadge(uiCtx, toolbar, edgeHandle);

            if (decor != null) {
                RectF safe = computeSafeBounds(uiCtx, decor);
                toolbar.setDragBounds(safe);
                applySavedPositionToWidget(uiCtx, toolbar, safe);
                attachInputViewGuard(decor);
                if (edgeDockedSide != EDGE_DOCK_NONE && edgeHandle != null) {
                    toolbar.setVisibility(View.GONE);
                    hideBackspaceChipOnMain();
                    positionEdgeHandleOnMain(uiCtx, edgeHandle, decor, safe, -1);
                    edgeHandle.setVisibility(View.VISIBLE);
                    edgeHandle.refreshSystemGestureExclusion();
                } else {
                    toolbar.setVisibility(View.VISIBLE);
                    if (edgeHandle != null) {
                        edgeHandle.clearSystemGestureExclusion();
                        edgeHandle.setVisibility(View.GONE);
                    }
                    syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
                }
            } else {
                toolbar.setVisibility(View.VISIBLE);
                syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
            }
            wakeOrbFromIdleDimOnMain(uiCtx);
            requestInsetsRelayout(service, overlay);
        } catch (Throwable err) {
            logWarningSafely("resumeFloatingOverlay failed", err);
        }
    }

    private static void exitFloatingModeOnMain() {
        try {
            cancelPendingAutoStart();
            cancelHintDismiss();
            cancelFeedbackPillDismiss();
            cancelBackspaceChipAutoHide();
            cancelPostEditorActionSync();
            cancelPostStartInputPass();
            cancelPostConfigRefresh();
            cancelPostLanguageSwitchPasses();
            cancelIdleDim();
            detachInputViewGuard();
            detachDecorLayoutListener();

            floatingModeActive = false;
            radialWheelOpen = false;
            orbDragging = false;
            backspaceChipAutoActive = false;
            lastDictationCommittedInEditor = false;
            lastKnownSelStart = -1;
            lastKnownSelEnd = -1;
            edgeDockedSide = EDGE_DOCK_NONE;
            edgeDockedCenterYFrac = -1f;
            activeKeyboardPalette = null;
            LAST_TOUCHABLE_BOUNDS.setEmpty();
            LAST_TOUCHABLE_RECTS.clear();

            dismissHintPillOnMain();
            dismissFeedbackPillOnMain();
            hideBackspaceChipOnMain();
            OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
            if (edgeHandle != null) {
                edgeHandle.animate().cancel();
                edgeHandle.setAlpha(1.0f);
                edgeHandle.cancelInteractions();
                edgeHandle.clearSystemGestureExclusion();
                edgeHandle.setVisibility(View.GONE);
            }

            RamblerRadialWheelView wheel = radialWheelRef.get();
            if (wheel != null) {
                wheel.cancelAndDismiss();
            }
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (toolbar != null) {
                toolbar.animate().cancel();
                toolbar.setAlpha(1.0f);
                toolbar.cancelTransientInteractions();
                toolbar.resetVoiceBorder();
            }
            FrameLayout overlay = overlayContainerRef.get();
            if (overlay != null) {
                overlay.setVisibility(View.GONE);
                ViewParent parent = overlay.getParent();
                if (parent instanceof ViewGroup vg) {
                    vg.removeView(overlay);
                }
            }
            overlayContainerRef = new WeakReference<FrameLayout>(null);
            toolbarViewRef = new WeakReference<RamblerFloatingVoiceToolbarView>(null);
            radialWheelRef = new WeakReference<RamblerRadialWheelView>(null);
            backspaceChipRef = new WeakReference<OrbBackspaceChipView>(null);
            sendChipRef = new WeakReference<OrbSendChipView>(null);
            edgeHandleRef = new WeakReference<OrbEdgeHandleView>(null);

            InputMethodService service = activeService.get();
            View restored = restorePrimaryInputViews(service);
            hiddenGboardInputView = new WeakReference<View>(null);

            requestInsetsRelayout(service, restored);
        } catch (Throwable err) {
            logWarningSafely("exitFloatingMode failed", err);
        }
    }

    private static RamblerFloatingVoiceToolbarView.Listener createToolbarListener(
            final RamblerFloatingVoiceToolbarView toolbar,
            final RamblerRadialWheelView wheel) {
        return new RamblerFloatingVoiceToolbarView.Listener() {
            @Override
            public void onMicClicked() {
                dismissHintPillOnMain();
                wakeOrbFromIdleDimOnMain(toolbar.getContext());
                triggerDictationToggle(toolbar.getContext());
            }

            @Override
            public void onBackspaceDeleteOne() {
                lastDictationCommittedInEditor = false;
                lastKnownSelStart = -1;
                lastKnownSelEnd = -1;
                deleteOneCharacter(activeService.get());
            }

            @Override
            public void onEnterClicked() {
                lastDictationCommittedInEditor = false;
                lastKnownSelStart = -1;
                lastKnownSelEnd = -1;
                performEnterOrEditorAction(activeService.get());
            }

            @Override
            public void onFullKeyboardClicked() {
                exitFloatingMode();
            }

            @Override
            public void onLanguageCycleClicked() {
                Context ctx = toolbar.getContext();
                wakeOrbFromIdleDimOnMain(ctx);
                RamblerVoiceOrbLanguageBridge.LanguageOption next =
                        RamblerVoiceOrbLanguageBridge.cycleNextLanguage(ctx);
                if (next != null && !next.badge.isEmpty()) {
                    toolbar.setActiveLanguageBadge(next.badge);
                    OrbEdgeHandleView handle = edgeHandleRef.get();
                    if (handle != null) {
                        handle.setActiveLanguageBadge(next.badge);
                    }
                    enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(ctx);
                    showLanguageSwitchFeedbackOnMain(next);
                } else {
                    syncActiveLanguageBadge(ctx, toolbar, edgeHandleRef.get());
                    enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(ctx);
                }
            }

            @Override
            public void onFlipOrientationClicked() {
                flipOrientationInPlaceOnMain(toolbar.getContext(), toolbar);
            }

            @Override
            public void onShrinkToOrbClicked() {
                shrinkToOrbOnMain(toolbar.getContext(), toolbar);
            }

            @Override
            public void onSettingsClicked() {
                openConfiguredSettings(toolbar.getContext());
            }

            @Override
            public void onButtonOrderChanged(int[] newOrder) {
                Context ctx = toolbar.getContext();
                String csv = RamblerEnhancementsSettings.formatToolbarButtonOrderIds(newOrder);
                boolean saved = RamblerEnhancementsSettings.writeFloatingToolbarButtonOrder(ctx, csv);
                if (saved) {
                    showCommandFeedbackPillOnMain("Toolbar order saved", null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
                } else {
                    toolbar.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(
                            RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(ctx)));
                    showCommandFeedbackPillOnMain("Could not save toolbar order", null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
                }
            }

            @Override
            public void onReorderModeChanged(boolean active) {
                if (active) {
                    showCommandFeedbackPillOnMain("Drag buttons \u00b7 tap \u2713 when done", null, 2400L);
                } else {
                    dismissFeedbackPillOnMain();
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                }
            }

            @Override
            public boolean onOpenRadialWheel(
                    int mode,
                    float anchorOverlayX,
                    float anchorOverlayY,
                    float pointerOverlayX,
                    float pointerOverlayY) {
                dismissHintPillOnMain();
                dismissFeedbackPillOnMain();
                hideBackspaceChipOnMain();
                Context ctx = toolbar.getContext();
                List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs =
                        RamblerVoiceOrbLanguageBridge.getEnabledLanguages(ctx);
                boolean includeQuickActions = (mode == RamblerRadialWheelView.MODE_ORB_WHEEL)
                        && RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(ctx);
                View decor = resolveDecorView(activeService.get(), overlayContainerRef.get());
                RectF safe = computeSafeBounds(ctx, decor);
                boolean opened = wheel.open(
                        mode, langs, anchorOverlayX, anchorOverlayY,
                        pointerOverlayX, pointerOverlayY, safe, includeQuickActions);
                if (!opened) {
                    syncBackspaceChipOnMain(ctx, false);
                    return false;
                }
                radialWheelOpen = true;
                wakeOrbFromIdleDimOnMain(ctx);
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                return true;
            }

            @Override
            public void onUpdateRadialWheelPointer(float overlayX, float overlayY) {
                wheel.updatePointer(overlayX, overlayY);
            }

            @Override
            public void onCommitRadialWheel() {
                wheel.commitAndDismiss();
            }

            @Override
            public void onCancelRadialWheel() {
                wheel.cancelAndDismiss();
            }

            @Override
            public void onDragStarted() {
                orbDragging = true;
                dismissHintPillOnMain();
                dismissFeedbackPillOnMain();
                hideBackspaceChipOnMain();
                wakeOrbFromIdleDimOnMain(toolbar.getContext());
                View decor = resolveDecorView(activeService.get(), overlayContainerRef.get());
                if (decor != null) {
                    toolbar.setDragBounds(computeSafeBounds(toolbar.getContext(), decor));
                }
            }

            @Override
            public void onDragFinished(int finalLeftPx, int finalTopPx, boolean isShrunkOrb) {
                orbDragging = false;
                commitDraggedPositionOnMain(
                        toolbar.getContext(), toolbar, finalLeftPx, finalTopPx, isShrunkOrb);
            }

            @Override
            public void onEdgeDockRequested(int side, int centerYPx, boolean isShrunkOrb) {
                orbDragging = false;
                dockToEdgeOnMain(toolbar.getContext(), side, centerYPx);
            }
        };
    }

    private static void handleWheelSectorCommittedOnMain(
            Context uiCtx, RamblerRadialWheelView.Sector sector) {
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (sector.type == RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR) {
            if (toolbar != null) {
                expandFromOrbOnMain(uiCtx, toolbar);
            }
        } else if (sector.type == RamblerRadialWheelView.TYPE_OPEN_SETTINGS) {
            openConfiguredSettings(uiCtx);
        } else if (sector.type == RamblerRadialWheelView.TYPE_ADD_LANGUAGES) {
            openGboardLanguageSettings(uiCtx);
        } else if (sector.type == RamblerRadialWheelView.TYPE_FULL_KEYBOARD) {
            exitFloatingModeOnMain();
        } else if (sector.type == RamblerRadialWheelView.ACTION_UNDO_LAST) {
            lastDictationCommittedInEditor = false;
            lastKnownSelStart = -1;
            lastKnownSelEnd = -1;
            boolean undone = false;
            try {
                undone = RamblerVoiceCommandRuntime.undoLastDictation(activeService.get());
            } catch (Throwable err) {
                logWarningSafely("Undo last dictation from radial wheel failed", err);
            }
            showCommandFeedbackPill(undone ? "\u21a9 Undid" : "Nothing to undo", null);
            schedulePostEditorActionSync(uiCtx);
        } else if (sector.type == RamblerRadialWheelView.ACTION_SEND_ENTER) {
            lastDictationCommittedInEditor = false;
            lastKnownSelStart = -1;
            lastKnownSelEnd = -1;
            InputMethodService svc = activeService.get();
            EditorInfo info = svc != null ? svc.getCurrentInputEditorInfo() : null;
            int action = resolveImeAction(info);
            performEnterOrEditorAction(svc);
            showCommandFeedbackPill(
                    action == EditorInfo.IME_ACTION_SEARCH ? "\ud83d\udd0d Search" : "\u21b5 Enter",
                    null);
            schedulePostEditorActionSync(uiCtx);
        } else if (sector.type == RamblerRadialWheelView.TYPE_LANGUAGE
                && sector.languageOption != null) {
            wakeOrbFromIdleDimOnMain(uiCtx);
            if (RamblerVoiceOrbLanguageBridge.switchTo(uiCtx, sector.languageOption)) {
                if (toolbar != null) {
                    toolbar.setActiveLanguageBadge(sector.languageOption.badge);
                }
                OrbEdgeHandleView handle = edgeHandleRef.get();
                if (handle != null) {
                    handle.setActiveLanguageBadge(sector.languageOption.badge);
                }
                enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(uiCtx);
                showLanguageSwitchFeedbackOnMain(sector.languageOption);
            } else {
                if (toolbar != null) {
                    syncActiveLanguageBadge(uiCtx, toolbar, edgeHandleRef.get());
                }
                enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(uiCtx);
            }
        }
    }

    private static void flipOrientationInPlaceOnMain(
            Context uiCtx, RamblerFloatingVoiceToolbarView toolbar) {
        if (toolbar == null || toolbar.isShrunk()) {
            return;
        }
        View decor = resolveDecorView(activeService.get(), toolbar);
        RectF safe = computeSafeBounds(uiCtx, decor);

        int[] oldPref = new int[2];
        toolbar.computePreferredSizePx(oldPref);
        int oldW = toolbar.getWidth() > 0 ? toolbar.getWidth() : oldPref[0];
        int oldH = toolbar.getHeight() > 0 ? toolbar.getHeight() : oldPref[1];
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        float centerX = lp.leftMargin + oldW * 0.5f;
        float centerY = lp.topMargin + oldH * 0.5f;

        boolean nextVertical = !toolbar.isVertical();
        RamblerEnhancementsSettings.writeFloatingToolbarOrientation(
                uiCtx,
                nextVertical
                        ? RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL
                        : RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL);
        toolbar.setMode(false, nextVertical);

        int[] newPref = new int[2];
        toolbar.computePreferredSizePx(newPref);
        int clampedLeft = clampInt(
                Math.round(centerX - newPref[0] * 0.5f),
                Math.round(safe.left),
                Math.max(Math.round(safe.left), Math.round(safe.right) - newPref[0]));
        int clampedTop = clampInt(
                Math.round(centerY - newPref[1] * 0.5f),
                Math.round(safe.top),
                Math.max(Math.round(safe.top), Math.round(safe.bottom) - newPref[1]));

        lp.leftMargin = clampedLeft;
        lp.topMargin = clampedTop;
        toolbar.setLayoutParams(lp);
        toolbar.setTranslationX(0f);
        toolbar.setTranslationY(0f);
        toolbar.setDragBounds(safe);

        persistWidgetFraction(uiCtx, clampedLeft, clampedTop, newPref[0], newPref[1], safe, false);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void shrinkToOrbOnMain(
            Context uiCtx, RamblerFloatingVoiceToolbarView toolbar) {
        if (toolbar == null || toolbar.isShrunk()) {
            return;
        }
        View decor = resolveDecorView(activeService.get(), toolbar);
        RectF safe = computeSafeBounds(uiCtx, decor);

        int[] oldPref = new int[2];
        toolbar.computePreferredSizePx(oldPref);
        int oldW = toolbar.getWidth() > 0 ? toolbar.getWidth() : oldPref[0];
        int oldH = toolbar.getHeight() > 0 ? toolbar.getHeight() : oldPref[1];
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        float toolbarCenterX = lp.leftMargin + oldW * 0.5f;
        float toolbarCenterY = lp.topMargin + oldH * 0.5f;

        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(uiCtx, true);
        shrunkOrbMode = true;
        toolbar.setMode(true, toolbar.isVertical());

        int[] orbPref = new int[2];
        toolbar.computePreferredSizePx(orbPref);
        float savedOrbX = RamblerEnhancementsSettings.readFloatingOrbXFrac(uiCtx);
        float savedOrbY = RamblerEnhancementsSettings.readFloatingOrbYFrac(uiCtx);
        int orbLeft;
        int orbTop;
        if (savedOrbX >= 0f && savedOrbY >= 0f) {
            orbLeft = marginFromFraction(savedOrbX, safe.left, safe.width(), orbPref[0]);
            orbTop = marginFromFraction(savedOrbY, safe.top, safe.height(), orbPref[1]);
        } else {
            orbLeft = clampInt(
                    Math.round(toolbarCenterX - orbPref[0] * 0.5f),
                    Math.round(safe.left),
                    Math.max(Math.round(safe.left), Math.round(safe.right) - orbPref[0]));
            orbTop = clampInt(
                    Math.round(toolbarCenterY - orbPref[1] * 0.5f),
                    Math.round(safe.top),
                    Math.max(Math.round(safe.top), Math.round(safe.bottom) - orbPref[1]));
            persistWidgetFraction(uiCtx, orbLeft, orbTop, orbPref[0], orbPref[1], safe, true);
        }

        lp.leftMargin = orbLeft;
        lp.topMargin = orbTop;
        toolbar.setLayoutParams(lp);
        toolbar.setTranslationX(0f);
        toolbar.setTranslationY(0f);
        toolbar.setDragBounds(safe);

        syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
        wakeOrbFromIdleDimOnMain(uiCtx);
        maybeShowFirstTimeOrbHintOnMain(uiCtx, orbLeft, orbTop, orbPref[0], orbPref[1], safe);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void expandFromOrbOnMain(
            Context uiCtx, RamblerFloatingVoiceToolbarView toolbar) {
        if (toolbar == null || !toolbar.isShrunk()) {
            return;
        }
        dismissHintPillOnMain();
        dismissFeedbackPillOnMain();
        cancelBackspaceChipAutoHide();
        backspaceChipAutoActive = false;
        hideBackspaceChipOnMain();
        View decor = resolveDecorView(activeService.get(), toolbar);
        RectF safe = computeSafeBounds(uiCtx, decor);

        boolean vertical = RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL.equals(
                RamblerEnhancementsSettings.readFloatingToolbarOrientation(uiCtx));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(uiCtx, false);
        shrunkOrbMode = false;
        cancelIdleDim();
        toolbar.animate().cancel();
        toolbar.setAlpha(1.0f);
        toolbar.setMode(false, vertical);

        int[] pref = new int[2];
        toolbar.computePreferredSizePx(pref);
        float xFrac = RamblerEnhancementsSettings.readFloatingToolbarXFrac(uiCtx);
        float yFrac = RamblerEnhancementsSettings.readFloatingToolbarYFrac(uiCtx);
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        lp.leftMargin = marginFromFraction(xFrac, safe.left, safe.width(), pref[0]);
        lp.topMargin = marginFromFraction(yFrac, safe.top, safe.height(), pref[1]);
        toolbar.setLayoutParams(lp);
        toolbar.setTranslationX(0f);
        toolbar.setTranslationY(0f);
        toolbar.setDragBounds(safe);

        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void commitDraggedPositionOnMain(
            Context uiCtx,
            RamblerFloatingVoiceToolbarView toolbar,
            int finalLeftPx,
            int finalTopPx,
            boolean isShrunkOrb) {
        if (toolbar == null) {
            return;
        }
        View decor = resolveDecorView(activeService.get(), toolbar);
        RectF safe = computeSafeBounds(uiCtx, decor);
        int[] pref = new int[2];
        toolbar.computePreferredSizePx(pref);
        int w = toolbar.getWidth() > 0 ? toolbar.getWidth() : pref[0];
        int h = toolbar.getHeight() > 0 ? toolbar.getHeight() : pref[1];

        int clampedLeft = clampInt(
                finalLeftPx,
                Math.round(safe.left),
                Math.max(Math.round(safe.left), Math.round(safe.right) - w));
        int clampedTop = clampInt(
                finalTopPx,
                Math.round(safe.top),
                Math.max(Math.round(safe.top), Math.round(safe.bottom) - h));
        if (isShrunkOrb && RamblerEnhancementsSettings.readOrbEdgeSnapEnabled(uiCtx)) {
            float centerX = clampedLeft + w * 0.5f;
            clampedLeft = centerX <= safe.centerX()
                    ? Math.round(safe.left)
                    : Math.max(Math.round(safe.left), Math.round(safe.right) - w);
        }

        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        lp.leftMargin = clampedLeft;
        lp.topMargin = clampedTop;
        toolbar.setLayoutParams(lp);
        toolbar.setTranslationX(0f);
        toolbar.setTranslationY(0f);
        toolbar.setDragBounds(safe);

        persistWidgetFraction(uiCtx, clampedLeft, clampedTop, w, h, safe, isShrunkOrb);
        boolean wakeAutoOnNudge = false;
        EditorTextState nudgeState = null;
        if (isShrunkOrb
                && RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(
                        RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx))) {
            boolean sendSettingOn = RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx);
            nudgeState = inspectEditorTextState(
                    activeService.get(), lastKnownSelStart, lastKnownSelEnd, false);
            wakeAutoOnNudge = nudgeState.canDelete
                    || (sendSettingOn && nudgeState.canSend)
                    || nudgeState.unknown;
        }
        syncBackspaceChipOnMain(uiCtx, wakeAutoOnNudge, lastKnownSelStart, lastKnownSelEnd, nudgeState);
        wakeOrbFromIdleDimOnMain(uiCtx);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void dockToEdgeOnMain(Context uiCtx, int side, int centerYPx) {
        if (!floatingModeActive || (side != EDGE_DOCK_LEFT && side != EDGE_DOCK_RIGHT)) {
            return;
        }
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        OrbEdgeHandleView handle = edgeHandleRef.get();
        FrameLayout overlay = overlayContainerRef.get();
        if (toolbar == null || handle == null || overlay == null) {
            return;
        }
        dismissHintPillOnMain();
        dismissFeedbackPillOnMain();
        cancelBackspaceChipAutoHide();
        backspaceChipAutoActive = false;
        hideBackspaceChipOnMain();
        RamblerRadialWheelView wheel = radialWheelRef.get();
        if (wheel != null && wheel.isWheelOpen()) {
            wheel.cancelAndDismiss();
        }
        radialWheelOpen = false;
        orbDragging = false;

        toolbar.animate().cancel();
        toolbar.cancelTransientInteractions();
        toolbar.setTranslationX(0f);
        toolbar.setTranslationY(0f);
        toolbar.setAlpha(1.0f);
        toolbar.setVisibility(View.GONE);

        edgeDockedSide = side;
        View decor = resolveDecorView(activeService.get(), overlay);
        RectF safe = computeSafeBounds(uiCtx, decor);
        handle.setSide(side);
        handle.setActiveLanguageBadge(toolbar.getActiveLanguageBadge());
        handle.setDragBounds(safe);
        positionEdgeHandleOnMain(uiCtx, handle, decor, safe, centerYPx);
        handle.animate().cancel();
        handle.setAlpha(1.0f);
        handle.setVisibility(View.VISIBLE);
        handle.refreshSystemGestureExclusion();

        wakeOrbFromIdleDimOnMain(uiCtx);
        requestInsetsRelayout(activeService.get(), overlay);
    }

    private static void undockFromEdgeOnMain(Context uiCtx, int handleCenterYPx) {
        if (!floatingModeActive || edgeDockedSide == EDGE_DOCK_NONE) {
            return;
        }
        int previousSide = edgeDockedSide;
        edgeDockedSide = EDGE_DOCK_NONE;

        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        OrbEdgeHandleView handle = edgeHandleRef.get();
        FrameLayout overlay = overlayContainerRef.get();
        if (handle != null) {
            handle.animate().cancel();
            handle.cancelInteractions();
            handle.clearSystemGestureExclusion();
            handle.setAlpha(1.0f);
            handle.setVisibility(View.GONE);
        }
        if (toolbar == null || overlay == null) {
            return;
        }

        View decor = resolveDecorView(activeService.get(), overlay);
        RectF safe = computeSafeBounds(uiCtx, decor);
        int[] pref = new int[2];
        toolbar.computePreferredSizePx(pref);
        int w = pref[0];
        int h = pref[1];
        int insetPx = dpToPx(uiCtx, shrunkOrbMode ? 48f : 10f);
        int maxLeft = Math.max(Math.round(safe.left), Math.round(safe.right) - w);
        int targetLeft;
        if (previousSide == EDGE_DOCK_LEFT) {
            targetLeft = clampInt(Math.round(safe.left) + insetPx, Math.round(safe.left), maxLeft);
        } else {
            targetLeft = clampInt(maxLeft - insetPx, Math.round(safe.left), maxLeft);
        }
        int targetCenterY = handleCenterYPx >= 0
                ? handleCenterYPx
                : Math.round(safe.top + safe.height() * (edgeDockedCenterYFrac >= 0f ? edgeDockedCenterYFrac : 0.5f));
        int targetTop = clampInt(
                Math.round(targetCenterY - h * 0.5f),
                Math.round(safe.top),
                Math.max(Math.round(safe.top), Math.round(safe.bottom) - h));

        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        lp.leftMargin = targetLeft;
        lp.topMargin = targetTop;
        toolbar.setLayoutParams(lp);
        toolbar.setTranslationX(0f);
        toolbar.setTranslationY(0f);
        toolbar.setDragBounds(safe);
        toolbar.setSideDockEnabled(RamblerEnhancementsSettings.readOrbSideDockEnabled(uiCtx));
        toolbar.animate().cancel();
        toolbar.setAlpha(1.0f);
        toolbar.setVisibility(View.VISIBLE);

        persistWidgetFraction(uiCtx, targetLeft, targetTop, w, h, safe, shrunkOrbMode);
        syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
        wakeOrbFromIdleDimOnMain(uiCtx);
        requestInsetsRelayout(activeService.get(), overlay);
    }

    private static void positionEdgeHandleOnMain(
            Context uiCtx,
            OrbEdgeHandleView handle,
            View decor,
            RectF safe,
            int preferredCenterYPx) {
        if (handle == null) {
            return;
        }
        int handleW = handle.getPreferredWidthPx();
        int handleH = handle.getPreferredHeightPx();
        int decorW = 0;
        if (decor != null) {
            decorW = decor.getWidth() > 0 ? decor.getWidth() : decor.getMeasuredWidth();
        }
        if (decorW <= 0) {
            decorW = Math.round(safe.right);
        }
        int leftMargin = edgeDockedSide == EDGE_DOCK_RIGHT
                ? Math.max(0, decorW - handleW)
                : 0;
        int minTop = Math.round(safe.top);
        int maxTop = Math.max(minTop, Math.round(safe.bottom) - handleH);
        int topMargin;
        if (preferredCenterYPx >= 0) {
            topMargin = clampInt(Math.round(preferredCenterYPx - handleH * 0.5f), minTop, maxTop);
        } else if (edgeDockedCenterYFrac >= 0f) {
            topMargin = clampInt(
                    Math.round(safe.top + safe.height() * edgeDockedCenterYFrac - handleH * 0.5f),
                    minTop,
                    maxTop);
        } else {
            topMargin = clampInt(Math.round(safe.centerY() - handleH * 0.5f), minTop, maxTop);
        }
        if (safe.height() > 1f) {
            float centerY = topMargin + handleH * 0.5f;
            edgeDockedCenterYFrac = Math.max(0f, Math.min(1f, (centerY - safe.top) / safe.height()));
        }

        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(handle);
        lp.width = handleW;
        lp.height = handleH;
        lp.leftMargin = leftMargin;
        lp.topMargin = topMargin;
        handle.setSide(edgeDockedSide);
        handle.setDragBounds(safe);
        handle.setLayoutParams(lp);
        handle.setTranslationX(0f);
        handle.setTranslationY(0f);
    }

    private static void repositionForConfigurationChangeOnMain(
            InputMethodService service, Boolean forcedDarkMode) {
        if (!floatingModeActive) {
            return;
        }
        dismissHintPillOnMain();
        dismissFeedbackPillOnMain();
        RamblerRadialWheelView wheel = radialWheelRef.get();
        if (wheel != null && wheel.isWheelOpen()) {
            wheel.cancelAndDismiss();
        }
        radialWheelOpen = false;
        orbDragging = false;
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        FrameLayout overlay = overlayContainerRef.get();
        if (toolbar == null || overlay == null) {
            return;
        }
        View decor = resolveDecorView(service, overlay);
        Context uiCtx = resolveUiContext(decor, service, toolbar.getContext());
        toolbar.cancelTransientInteractions();

        Dialog dialog = service != null ? service.getWindow() : null;
        Window window = dialog != null ? dialog.getWindow() : null;
        RamblerKeyboardThemeSampler.KeyboardPalette palette =
                sampleKeyboardPaletteFromWindow(uiCtx, window, forcedDarkMode, true);
        applyPaletteToActiveOverlayViews(palette);

        if (decor != null) {
            RectF safe = computeSafeBounds(uiCtx, decor);
            toolbar.setDragBounds(safe);
            applySavedPositionToWidget(uiCtx, toolbar, safe);
            OrbEdgeHandleView handle = edgeHandleRef.get();
            if (edgeDockedSide != EDGE_DOCK_NONE && handle != null) {
                positionEdgeHandleOnMain(uiCtx, handle, decor, safe, -1);
                handle.refreshSystemGestureExclusion();
            }
        }
        if (edgeDockedSide == EDGE_DOCK_NONE) {
            syncBackspaceChipOnMain(uiCtx, false);
        }
        requestInsetsRelayout(service, overlay);
    }

    private static void schedulePostStartInputPass(final Context ctx, final EditorInfo info) {
        cancelPostStartInputPass();
        Runnable task = new Runnable() {
            @Override
            public void run() {
                pendingPostStartInputRunnable = null;
                if (!floatingModeActive) {
                    return;
                }
                InputMethodService service = activeService.get();
                if (service == null) {
                    return;
                }
                Dialog dialog = service.getWindow();
                Window window = dialog != null ? dialog.getWindow() : null;
                if (window != null) {
                    Context uiCtx = resolveUiContext(window.getDecorView(), service, ctx);
                    RamblerKeyboardThemeSampler.KeyboardPalette refreshed =
                            sampleKeyboardPaletteFromWindow(uiCtx, window, null, true);
                    applyPaletteToActiveOverlayViews(refreshed);
                    hidePrimaryInputViews(window);
                }
                FrameLayout overlay = overlayContainerRef.get();
                if (overlay != null && overlay.getParent() != null) {
                    overlay.setVisibility(View.VISIBLE);
                    if (shrunkOrbMode && edgeDockedSide == EDGE_DOCK_NONE) {
                        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                        Context syncCtx = tb != null ? tb.getContext() : ctx;
                        syncBackspaceChipOnFocusOrTransitionOnMain(syncCtx);
                    }
                    requestInsetsRelayout(service, overlay);
                } else {
                    resumeFloatingOverlayOnMain(ctx, info);
                }
            }
        };
        pendingPostStartInputRunnable = task;
        MAIN_HANDLER.post(task);
    }

    private static void cancelPostStartInputPass() {
        Runnable r = pendingPostStartInputRunnable;
        pendingPostStartInputRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
        }
    }

    private static void schedulePostConfigRefresh(final Boolean forcedDarkMode) {
        cancelPostConfigRefresh();
        Runnable task = new Runnable() {
            @Override
            public void run() {
                pendingPostConfigRunnable = null;
                repositionForConfigurationChangeOnMain(activeService.get(), forcedDarkMode);
            }
        };
        pendingPostConfigRunnable = task;
        MAIN_HANDLER.post(task);
    }

    private static void cancelPostConfigRefresh() {
        Runnable r = pendingPostConfigRunnable;
        pendingPostConfigRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
        }
    }

    private static Boolean extractForcedDarkMode(Configuration config) {
        if (config == null) {
            return null;
        }
        int night = config.uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (night == Configuration.UI_MODE_NIGHT_YES) {
            return Boolean.TRUE;
        }
        if (night == Configuration.UI_MODE_NIGHT_NO) {
            return Boolean.FALSE;
        }
        return null;
    }

    private static Context resolveUiContext(
            View decorView, InputMethodService service, Context fallback) {
        if (decorView != null && decorView.getContext() != null) {
            return decorView.getContext();
        }
        if (service != null) {
            return service;
        }
        return fallback;
    }

    private static boolean hidePrimaryInputViews(Window window) {
        if (window == null) {
            return false;
        }
        View areaView = window.findViewById(android.R.id.inputArea);
        if (!(areaView instanceof ViewGroup inputArea)) {
            return false;
        }
        int count = inputArea.getChildCount();
        View latestHidden = null;
        boolean hidAny = false;
        for (int i = 0; i < count; i++) {
            View child = inputArea.getChildAt(i);
            if (child == null || FLOATING_OVERLAY_TAG.equals(child.getTag())) {
                continue;
            }
            if (child.getVisibility() != View.GONE) {
                child.setVisibility(View.GONE);
                latestHidden = child;
                hidAny = true;
            } else if (latestHidden == null) {
                latestHidden = child;
            }
        }
        if (latestHidden != null) {
            hiddenGboardInputView = new WeakReference<View>(latestHidden);
        }
        return hidAny;
    }

    private static View restorePrimaryInputViews(InputMethodService service) {
        View restored = null;
        if (service != null) {
            try {
                Dialog dialog = service.getWindow();
                Window window = dialog != null ? dialog.getWindow() : null;
                View areaView = window != null ? window.findViewById(android.R.id.inputArea) : null;
                if (areaView instanceof ViewGroup inputArea) {
                    int count = inputArea.getChildCount();
                    for (int i = 0; i < count; i++) {
                        View child = inputArea.getChildAt(i);
                        if (child == null || FLOATING_OVERLAY_TAG.equals(child.getTag())) {
                            continue;
                        }
                        if (child.getVisibility() != View.VISIBLE) {
                            child.setVisibility(View.VISIBLE);
                        }
                        restored = child;
                    }
                }
            } catch (Throwable ignored) {
                // Fall back to cached hidden view reference.
            }
        }
        View hidden = hiddenGboardInputView.get();
        if (hidden != null) {
            if (hidden.getVisibility() != View.VISIBLE) {
                hidden.setVisibility(View.VISIBLE);
            }
            if (restored == null) {
                restored = hidden;
            }
        }
        return restored;
    }

    private static void attachInputViewGuard(View decorView) {
        if (decorView == null) {
            return;
        }
        try {
            ViewTreeObserver currentVto = decorView.getViewTreeObserver();
            if (currentVto == null || !currentVto.isAlive()) {
                return;
            }
            ViewTreeObserver existingVto = guardedVtoRef.get();
            if (guardedDecorRef.get() == decorView
                    && inputViewGuardListener != null
                    && existingVto == currentVto
                    && existingVto.isAlive()) {
                return;
            }
            detachInputViewGuard();
            consecutivePreDrawCancels = 0;
            inputViewGuardListener = new ViewTreeObserver.OnPreDrawListener() {
                @Override
                public boolean onPreDraw() {
                    if (!floatingModeActive) {
                        consecutivePreDrawCancels = 0;
                        return true;
                    }
                    InputMethodService service = activeService.get();
                    if (service == null) {
                        consecutivePreDrawCancels = 0;
                        return true;
                    }
                    try {
                        Dialog dlg = service.getWindow();
                        Window win = dlg != null ? dlg.getWindow() : null;
                        if (win != null && hidePrimaryInputViews(win)) {
                            requestInsetsRelayout(service, overlayContainerRef.get());
                            if (consecutivePreDrawCancels < MAX_CONSECUTIVE_PRE_DRAW_CANCELS) {
                                consecutivePreDrawCancels++;
                                return false;
                            }
                        } else {
                            consecutivePreDrawCancels = 0;
                        }
                    } catch (Throwable ignored) {
                        consecutivePreDrawCancels = 0;
                    }
                    return true;
                }
            };
            currentVto.addOnPreDrawListener(inputViewGuardListener);
            guardedDecorRef = new WeakReference<View>(decorView);
            guardedVtoRef = new WeakReference<ViewTreeObserver>(currentVto);
        } catch (Throwable err) {
            logWarningSafely("attachInputViewGuard failed safely", err);
        }
    }

    private static void detachInputViewGuard() {
        View decor = guardedDecorRef.get();
        ViewTreeObserver cachedVto = guardedVtoRef.get();
        ViewTreeObserver.OnPreDrawListener listener = inputViewGuardListener;
        guardedDecorRef = new WeakReference<View>(null);
        guardedVtoRef = new WeakReference<ViewTreeObserver>(null);
        inputViewGuardListener = null;
        consecutivePreDrawCancels = 0;
        if (listener != null) {
            if (cachedVto != null) {
                try {
                    if (cachedVto.isAlive()) {
                        cachedVto.removeOnPreDrawListener(listener);
                    }
                } catch (Throwable ignored) {
                    // Safe cleanup.
                }
            }
            if (decor != null) {
                try {
                    ViewTreeObserver liveVto = decor.getViewTreeObserver();
                    if (liveVto != null && liveVto != cachedVto && liveVto.isAlive()) {
                        liveVto.removeOnPreDrawListener(listener);
                    }
                } catch (Throwable ignored) {
                    // Safe cleanup.
                }
            }
        }
    }

    /**
     * Suppresses Gboard's full keyboard after switching keyboard language in floating mode.
     * Gboard's {@code InputMethodEntryManager} loads ImeDefs asynchronously and calls
     * {@code GoogleInputMethodService.onCurrentInputMethodEntryChanged()} -> {@code pjz.f(0)}
     * ({@code InputView.setVisibility(VISIBLE)}), so we enforce both immediately and across
     * short cancellable post-passes (backed by {@link #inputViewGuardListener} for zero-frame flash).
     */
    private static void enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(final Context uiCtx) {
        if (!floatingModeActive) {
            return;
        }
        enforceHiddenPrimaryInputOnceOnMain(uiCtx);
        cancelPostLanguageSwitchPasses();
        for (int i = 0; i < POST_LANG_SWITCH_PASS_DELAYS_MS.length; i++) {
            final Runnable pass = new Runnable() {
                @Override
                public void run() {
                    PENDING_LANG_SWITCH_RUNNABLES.remove(this);
                    if (!floatingModeActive) {
                        return;
                    }
                    enforceHiddenPrimaryInputOnceOnMain(uiCtx);
                }
            };
            PENDING_LANG_SWITCH_RUNNABLES.add(pass);
            long delayMs = POST_LANG_SWITCH_PASS_DELAYS_MS[i];
            if (delayMs <= 0L) {
                MAIN_HANDLER.post(pass);
            } else {
                MAIN_HANDLER.postDelayed(pass, delayMs);
            }
        }
    }

    private static void enforceHiddenPrimaryInputOnceOnMain(Context uiCtx) {
        InputMethodService service = activeService.get();
        if (service == null || !floatingModeActive) {
            return;
        }
        try {
            if (uiCtx != null) {
                RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(uiCtx);
                endNativeRamblerAccessoryModeIfNeeded(uiCtx);
            }
            Dialog dialog = service.getWindow();
            Window window = dialog != null ? dialog.getWindow() : null;
            if (window != null) {
                hidePrimaryInputViews(window);
                View decor = window.getDecorView();
                if (decor != null) {
                    attachInputViewGuard(decor);
                }
            }
            FrameLayout overlay = overlayContainerRef.get();
            if (overlay != null && overlay.getParent() != null) {
                overlay.setVisibility(View.VISIBLE);
                requestInsetsRelayout(service, overlay);
            }
        } catch (Throwable err) {
            logWarningSafely("enforceHiddenPrimaryInputOnceOnMain failed safely", err);
        }
    }

    private static void cancelPostLanguageSwitchPasses() {
        for (int i = 0; i < PENDING_LANG_SWITCH_RUNNABLES.size(); i++) {
            MAIN_HANDLER.removeCallbacks(PENDING_LANG_SWITCH_RUNNABLES.get(i));
        }
        PENDING_LANG_SWITCH_RUNNABLES.clear();
    }

    private static void showLanguageSwitchFeedbackOnMain(
            RamblerVoiceOrbLanguageBridge.LanguageOption option) {
        if (!floatingModeActive || option == null) {
            return;
        }
        String label = formatLanguageSwitchLabel(option);
        if (label != null && !label.isEmpty()) {
            showCommandFeedbackPillOnMain(label, null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
        }
    }

    static String formatLanguageSwitchLabel(RamblerVoiceOrbLanguageBridge.LanguageOption option) {
        if (option == null) {
            return "";
        }
        String badge = option.badge == null ? "" : option.badge.trim();
        if (RamblerFloatingVoiceToolbarView.isMixedBadge(badge) || isMixedBanglaOption(option)) {
            return "MIX \u00b7 Bangla + English";
        }
        if (RamblerFloatingVoiceToolbarView.isPureBanglaBadge(badge) || isPureBanglaOption(option)) {
            return "\u09ac\u09be\u0982\u09b2\u09be \u00b7 Pure Bangla";
        }
        if (isEnglishOption(option)) {
            return "EN \u00b7 English";
        }
        String disp = option.displayName == null ? "" : option.displayName.trim();
        if (!badge.isEmpty() && !disp.isEmpty() && !badge.equalsIgnoreCase(disp)) {
            return badge + " \u00b7 " + disp;
        }
        return !disp.isEmpty() ? disp : badge;
    }

    private static void wakeOrbFromIdleDimOnMain(Context uiCtx) {
        cancelIdleDim();
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (toolbar != null) {
            toolbar.animate().cancel();
            if (toolbar.getAlpha() != 1.0f) {
                toolbar.setAlpha(1.0f);
            }
        }
        OrbBackspaceChipView bsChip = backspaceChipRef.get();
        if (bsChip != null
                && bsChip.getVisibility() == View.VISIBLE
                && !bsWingHiding
                && !bsWingBlooming
                && bsChip.getAlpha() < 0.99f) {
            bsChip.animate().cancel();
            bsChip.setAlpha(1.0f);
        }
        OrbSendChipView sendChip = sendChipRef.get();
        if (sendChip != null
                && sendChip.getVisibility() == View.VISIBLE
                && !sendWingHiding
                && !sendWingBlooming
                && sendChip.getAlpha() < 0.99f) {
            sendChip.animate().cancel();
            sendChip.setAlpha(1.0f);
        }
        OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
        if (edgeHandle != null) {
            edgeHandle.animate().cancel();
            if (edgeHandle.getAlpha() != 1.0f) {
                edgeHandle.setAlpha(1.0f);
            }
        }
        scheduleIdleDimIfEligible(uiCtx);
    }

    private static void scheduleIdleDimIfEligible(Context uiCtx) {
        cancelIdleDim();
        boolean docked = edgeDockedSide != EDGE_DOCK_NONE;
        if (!floatingModeActive
                || (!shrunkOrbMode && !docked)
                || radialWheelOpen
                || orbDragging
                || activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
            return;
        }
        if (uiCtx == null || !RamblerEnhancementsSettings.readOrbIdleDimEnabled(uiCtx)) {
            return;
        }
        final Context effectiveCtx = uiCtx;
        Runnable dimTask = new Runnable() {
            @Override
            public void run() {
                pendingIdleDimRunnable = null;
                boolean isDockedNow = edgeDockedSide != EDGE_DOCK_NONE;
                if (!floatingModeActive
                        || (!shrunkOrbMode && !isDockedNow)
                        || radialWheelOpen
                        || orbDragging
                        || activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
                    return;
                }
                boolean reduce = readReduceMotion(effectiveCtx);
                float orbDim = RamblerEnhancementsSettings.readOrbIdleDimAlpha(effectiveCtx);
                float wingDim = Math.max(0.14f, Math.min(0.90f, orbDim * 0.62f));
                float handleDim = Math.max(0.18f, Math.min(0.92f, orbDim * 0.94f));
                if (isDockedNow) {
                    OrbEdgeHandleView handle = edgeHandleRef.get();
                    if (handle == null || handle.getVisibility() != View.VISIBLE || handle.isTouchActive()) {
                        return;
                    }
                    applyDimAlpha(handle, handleDim, reduce);
                    return;
                }
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar == null
                        || toolbar.getVisibility() != View.VISIBLE
                        || toolbar.isTouchActive()) {
                    return;
                }
                applyDimAlpha(toolbar, orbDim, reduce);
                OrbBackspaceChipView bsChip = backspaceChipRef.get();
                if (bsChip != null
                        && bsChip.getVisibility() == View.VISIBLE
                        && !bsWingHiding
                        && !bsWingBlooming) {
                    applyDimAlpha(bsChip, wingDim, reduce);
                }
                OrbSendChipView sendChip = sendChipRef.get();
                if (sendChip != null
                        && sendChip.getVisibility() == View.VISIBLE
                        && !sendWingHiding
                        && !sendWingBlooming) {
                    applyDimAlpha(sendChip, wingDim, reduce);
                }
            }
        };
        pendingIdleDimRunnable = dimTask;
        MAIN_HANDLER.postDelayed(dimTask, IDLE_DIM_DELAY_MS);
    }

    private static void applyDimAlpha(View view, float targetAlpha, boolean reduceMotion) {
        if (view == null) {
            return;
        }
        if (reduceMotion) {
            view.setAlpha(targetAlpha);
        } else {
            view.animate().cancel();
            view.animate().alpha(targetAlpha).setDuration(260L).start();
        }
    }

    private static void cancelIdleDim() {
        Runnable r = pendingIdleDimRunnable;
        pendingIdleDimRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
        }
    }

    private static void maybeShowFirstTimeOrbHintOnMain(
            Context uiCtx, int orbLeft, int orbTop, int orbW, int orbH, RectF safe) {
        if (uiCtx == null || RamblerEnhancementsSettings.readFloatingOrbHintShown(uiCtx)) {
            return;
        }
        FrameLayout overlay = overlayContainerRef.get();
        if (overlay == null) {
            return;
        }
        RamblerEnhancementsSettings.writeFloatingOrbHintShown(uiCtx, true);
        dismissHintPillOnMain();

        RamblerKeyboardThemeSampler.KeyboardPalette palette = resolveCurrentPalette(uiCtx);
        TextView hint = new TextView(uiCtx);
        hint.setText("Tap to speak \u00b7 Hold for languages & actions");
        hint.setTextColor(palette.foreground);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        hint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        int hPad = dpToPx(uiCtx, 12f);
        int vPad = dpToPx(uiCtx, 7f);
        hint.setPadding(hPad, vPad, hPad, vPad);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(palette.surface);
        bg.setCornerRadius(dpToPx(uiCtx, 16f));
        bg.setStroke(dpToPx(uiCtx, 1f), palette.border);
        hint.setBackground(bg);
        hint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissHintPillOnMain();
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            }
        });

        int maxHintW = Math.max(dpToPx(uiCtx, 140f), Math.round(safe.width() - orbW - dpToPx(uiCtx, 16f)));
        hint.measure(
                View.MeasureSpec.makeMeasureSpec(maxHintW, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int hintW = hint.getMeasuredWidth();
        int hintH = hint.getMeasuredHeight();
        int gap = dpToPx(uiCtx, 8f);

        float orbCenterX = orbLeft + orbW * 0.5f;
        OrbBackspaceChipView chip = backspaceChipRef.get();
        boolean chipVisible = chip != null && chip.getVisibility() == View.VISIBLE;
        int hintLeft;
        int hintTop;
        if (chipVisible) {
            hintLeft = clampInt(
                    Math.round(orbCenterX - hintW * 0.5f),
                    Math.round(safe.left),
                    Math.max(Math.round(safe.left), Math.round(safe.right) - hintW));
            int aboveTop = orbTop - gap - hintH;
            hintTop = aboveTop >= Math.round(safe.top) ? aboveTop : (orbTop + orbH + gap);
            hintTop = clampInt(
                    hintTop,
                    Math.round(safe.top),
                    Math.max(Math.round(safe.top), Math.round(safe.bottom) - hintH));
        } else {
            if (orbCenterX <= safe.centerX()) {
                hintLeft = orbLeft + orbW + gap;
            } else {
                hintLeft = orbLeft - gap - hintW;
            }
            hintLeft = clampInt(
                    hintLeft,
                    Math.round(safe.left),
                    Math.max(Math.round(safe.left), Math.round(safe.right) - hintW));
            hintTop = clampInt(
                    Math.round(orbTop + (orbH - hintH) * 0.5f),
                    Math.round(safe.top),
                    Math.max(Math.round(safe.top), Math.round(safe.bottom) - hintH));
        }

        FrameLayout.LayoutParams hintLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.gravity = Gravity.TOP | Gravity.LEFT;
        hintLp.leftMargin = hintLeft;
        hintLp.topMargin = hintTop;

        // Add below radial wheel if wheel is last child
        RamblerRadialWheelView wheel = radialWheelRef.get();
        int wheelIdx = wheel != null ? overlay.indexOfChild(wheel) : -1;
        if (wheelIdx >= 0) {
            overlay.addView(hint, wheelIdx, hintLp);
        } else {
            overlay.addView(hint, hintLp);
        }
        hintPillRef = new WeakReference<TextView>(hint);

        Runnable dismiss = new Runnable() {
            @Override
            public void run() {
                pendingHintDismissRunnable = null;
                dismissHintPillOnMain();
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            }
        };
        pendingHintDismissRunnable = dismiss;
        MAIN_HANDLER.postDelayed(dismiss, ORB_HINT_DURATION_MS);
    }

    private static void dismissHintPillOnMain() {
        cancelHintDismiss();
        TextView hint = hintPillRef.get();
        hintPillRef = new WeakReference<TextView>(null);
        if (hint != null) {
            hint.setVisibility(View.GONE);
            ViewParent p = hint.getParent();
            if (p instanceof ViewGroup vg) {
                vg.removeView(hint);
            }
        }
    }

    private static void cancelHintDismiss() {
        Runnable r = pendingHintDismissRunnable;
        pendingHintDismissRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
        }
    }

    // ---- Command Feedback Pill, Contextual Backspace Satellite Chip, & Theme Sampling ----

    private static void showCommandFeedbackPillOnMain(final String label, final Runnable undoAction) {
        long durationMs = undoAction != null ? FEEDBACK_PILL_UNDO_DURATION_MS : FEEDBACK_PILL_DURATION_MS;
        showCommandFeedbackPillOnMain(label, undoAction, durationMs);
    }

    private static void showCommandFeedbackPillOnMain(
            final String label, final Runnable undoAction, long durationMs) {
        FrameLayout overlay = overlayContainerRef.get();
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (!floatingModeActive || overlay == null || toolbar == null
                || overlay.getParent() == null || overlay.getVisibility() != View.VISIBLE) {
            return;
        }
        dismissFeedbackPillOnMain();

        Context uiCtx = toolbar.getContext();
        View decor = resolveDecorView(activeService.get(), overlay);
        RectF safe = computeSafeBounds(uiCtx, decor);
        RamblerKeyboardThemeSampler.KeyboardPalette palette = resolveCurrentPalette(uiCtx);

        TextView pill = new TextView(uiCtx);
        if (undoAction != null) {
            String fullText = label + " \u00b7 Undo";
            SpannableString spannable = new SpannableString(fullText);
            int undoStart = fullText.length() - 4;
            int undoColor = RamblerKeyboardThemeSampler.contrastRatio(palette.accent, palette.surface) >= 3.0
                    ? palette.accent
                    : palette.foreground;
            spannable.setSpan(
                    new ForegroundColorSpan(undoColor),
                    undoStart,
                    fullText.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            pill.setText(spannable);
        } else {
            pill.setText(label);
        }
        pill.setTextColor(palette.foreground);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
        pill.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        int hPad = dpToPx(uiCtx, 13f);
        int vPad = dpToPx(uiCtx, 7.5f);
        pill.setPadding(hPad, vPad, hPad, vPad);
        pill.setElevation(dpToPx(uiCtx, 4f));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(palette.surface);
        bg.setCornerRadius(dpToPx(uiCtx, 18f));
        bg.setStroke(dpToPx(uiCtx, 1f), palette.border);
        pill.setBackground(bg);

        final AtomicBoolean invoked = new AtomicBoolean(false);
        pill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (undoAction != null && invoked.compareAndSet(false, true)) {
                    try {
                        undoAction.run();
                    } catch (Throwable err) {
                        logWarningSafely("Feedback pill undo action failed", err);
                    }
                }
                dismissFeedbackPillOnMain();
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            }
        });

        int maxPillW = Math.max(dpToPx(uiCtx, 120f), Math.round(safe.width() - dpToPx(uiCtx, 16f)));
        pill.measure(
                View.MeasureSpec.makeMeasureSpec(maxPillW, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int pillW = pill.getMeasuredWidth();
        int pillH = pill.getMeasuredHeight();
        int gap = dpToPx(uiCtx, 6f);

        Rect widgetInOverlay = computeWidgetBoundsInOverlay(toolbar);
        int pillLeft = clampInt(
                Math.round(widgetInOverlay.centerX() - pillW * 0.5f),
                Math.round(safe.left),
                Math.max(Math.round(safe.left), Math.round(safe.right) - pillW));
        int pillTop;
        if (widgetInOverlay.top - gap - pillH >= Math.round(safe.top)) {
            pillTop = widgetInOverlay.top - gap - pillH;
        } else {
            pillTop = widgetInOverlay.bottom + gap;
        }
        pillTop = clampInt(
                pillTop,
                Math.round(safe.top),
                Math.max(Math.round(safe.top), Math.round(safe.bottom) - pillH));

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.gravity = Gravity.TOP | Gravity.LEFT;
        pillLp.leftMargin = pillLeft;
        pillLp.topMargin = pillTop;

        RamblerRadialWheelView wheel = radialWheelRef.get();
        int wheelIdx = wheel != null ? overlay.indexOfChild(wheel) : -1;
        if (wheelIdx >= 0) {
            overlay.addView(pill, wheelIdx, pillLp);
        } else {
            overlay.addView(pill, pillLp);
        }
        feedbackPillRef = new WeakReference<TextView>(pill);

        Runnable dismiss = new Runnable() {
            @Override
            public void run() {
                pendingFeedbackDismissRunnable = null;
                dismissFeedbackPillOnMain();
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            }
        };
        pendingFeedbackDismissRunnable = dismiss;
        MAIN_HANDLER.postDelayed(dismiss, durationMs);
        requestInsetsRelayout(activeService.get(), overlay);
    }

    private static void dismissFeedbackPillOnMain() {
        cancelFeedbackPillDismiss();
        TextView pill = feedbackPillRef.get();
        feedbackPillRef = new WeakReference<TextView>(null);
        if (pill != null) {
            pill.setVisibility(View.GONE);
            ViewParent p = pill.getParent();
            if (p instanceof ViewGroup vg) {
                vg.removeView(pill);
            }
        }
    }

    private static void cancelFeedbackPillDismiss() {
        Runnable r = pendingFeedbackDismissRunnable;
        pendingFeedbackDismissRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
        }
    }

    private static OrbBackspaceChipView createBackspaceChip(
            final Context uiCtx, RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        OrbBackspaceChipView chip = new OrbBackspaceChipView(uiCtx);
        chip.applyKeyboardPalette(palette);
        chip.setVisibility(View.GONE);
        chip.setListener(new OrbBackspaceChipView.Listener() {
            @Override
            public void onDeleteOne() {
                lastDictationCommittedInEditor = false;
                lastKnownSelStart = -1;
                lastKnownSelEnd = -1;
                deleteOneCharacter(activeService.get());
            }

            @Override
            public void onInteractionStart() {
                cancelBackspaceChipAutoHide();
                cancelPostEditorActionSync();
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                wakeOrbFromIdleDimOnMain(tb != null ? tb.getContext() : uiCtx);
            }

            @Override
            public void onInteractionEnd() {
                if (!floatingModeActive
                        || !shrunkOrbMode
                        || edgeDockedSide != EDGE_DOCK_NONE
                        || radialWheelOpen
                        || orbDragging) {
                    return;
                }
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                Context ctx = tb != null ? tb.getContext() : uiCtx;
                String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(ctx);
                if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)) {
                    syncBackspaceChipOnMain(ctx, false, -1, -1, null);
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                    schedulePostEditorActionSync(ctx);
                    scheduleIdleDimIfEligible(ctx);
                } else if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)
                        && backspaceChipAutoActive) {
                    EditorTextState state = inspectEditorTextState(
                            activeService.get(), -1, -1, false);
                    if (!state.unknown && !state.canDelete && !state.canSend) {
                        backspaceChipAutoActive = false;
                        syncBackspaceChipOnMain(ctx, false, -1, -1, state);
                        requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                        scheduleIdleDimIfEligible(ctx);
                    } else {
                        scheduleBackspaceChipAutoHide();
                        schedulePostEditorActionSync(ctx);
                    }
                } else {
                    scheduleIdleDimIfEligible(ctx);
                }
            }
        });
        return chip;
    }

    private static OrbSendChipView createSendChip(
            final Context uiCtx,
            RamblerKeyboardThemeSampler.KeyboardPalette palette,
            int initialImeAction) {
        OrbSendChipView chip = new OrbSendChipView(uiCtx);
        chip.applyKeyboardPalette(palette);
        chip.setCurrentImeAction(initialImeAction);
        chip.setVisibility(View.GONE);
        chip.setListener(new OrbSendChipView.Listener() {
            @Override
            public void onInteractionStart() {
                cancelBackspaceChipAutoHide();
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                wakeOrbFromIdleDimOnMain(tb != null ? tb.getContext() : uiCtx);
            }

            @Override
            public void onInteractionCancelled() {
                if (!floatingModeActive
                || !shrunkOrbMode
                || edgeDockedSide != EDGE_DOCK_NONE
                || radialWheelOpen
                || orbDragging) {
                    return;
                }
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                Context ctx = tb != null ? tb.getContext() : uiCtx;
                String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(ctx);
                if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)
                        && backspaceChipAutoActive) {
                    scheduleBackspaceChipAutoHide();
                } else {
                    scheduleIdleDimIfEligible(ctx);
                }
            }

            @Override
            public void onSendTapped() {
                InputMethodService service = activeService.get();
                EditorInfo info = service != null ? service.getCurrentInputEditorInfo() : null;
                int action = resolveImeAction(info);
                performEnterOrEditorAction(service);
                String feedback = (action == EditorInfo.IME_ACTION_SEARCH)
                        ? "\ud83d\udd0d Search"
                        : "\u21b5 Enter";
                showCommandFeedbackPillOnMain(feedback, null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                Context ctx = tb != null ? tb.getContext() : uiCtx;
                lastDictationCommittedInEditor = false;
                lastKnownSelStart = -1;
                lastKnownSelEnd = -1;
                String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(ctx);
                if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)) {
                    cancelBackspaceChipAutoHide();
                    backspaceChipAutoActive = false;
                    hideBackspaceChipOnMain();
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                } else if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)) {
                    syncBackspaceChipOnMain(ctx, false);
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                    schedulePostEditorActionSync(ctx);
                }
                wakeOrbFromIdleDimOnMain(ctx);
            }
        });
        return chip;
    }

    static final class EditorTextState {
        final boolean canDelete;
        final boolean canSend;
        final boolean unknown;

        EditorTextState(boolean canDelete, boolean canSend, boolean unknown) {
            this.canDelete = canDelete;
            this.canSend = canSend;
            this.unknown = unknown;
        }
    }

    static EditorTextState inspectEditorTextState(
            InputMethodService service,
            int hintSelStart,
            int hintSelEnd,
            boolean treatCommitMemoryAsText) {
        boolean hasSelectionHint = hintSelStart >= 0 && hintSelEnd >= 0 && hintSelStart != hintSelEnd;
        boolean collapsedHintKnown = hintSelStart >= 0 && hintSelStart == hintSelEnd;
        boolean hasBeforeHint = hintSelStart > 0;
        InputConnection ic = null;
        if (service != null) {
            try {
                ic = service.getCurrentInputConnection();
            } catch (Throwable ignored) {
                ic = null;
            }
        }
        if (ic == null) {
            if (hasSelectionHint || hasBeforeHint || (treatCommitMemoryAsText && lastDictationCommittedInEditor)) {
                return new EditorTextState(true, true, false);
            }
            return new EditorTextState(false, false, false);
        }
        CharSequence selected = null;
        if (!collapsedHintKnown) {
            try {
                selected = ic.getSelectedText(0);
            } catch (Throwable ignored) {
                selected = null;
            }
            if (selected != null && selected.length() > 0) {
                return new EditorTextState(true, true, false);
            }
        }
        CharSequence before = null;
        try {
            before = ic.getTextBeforeCursor(1, 0);
        } catch (Throwable ignored) {
            before = null;
        }
        if (before != null && before.length() > 0) {
            // Fast path: 1 Binder IPC on common typing hot path (both canDelete and canSend are true).
            return new EditorTextState(true, true, false);
        }
        CharSequence after = null;
        try {
            after = ic.getTextAfterCursor(1, 0);
        } catch (Throwable ignored) {
            after = null;
        }
        if (before == null && after == null) {
            if (hasSelectionHint || hasBeforeHint || (treatCommitMemoryAsText && lastDictationCommittedInEditor)) {
                return new EditorTextState(true, true, false);
            }
            return new EditorTextState(false, false, true);
        }
        // When the live InputConnection returns non-null before-cursor text (""), trust it over
        // any cached selection hint so deleting to empty folds immediately without waiting for IPC lag.
        boolean hasBefore = (before == null) && (hasSelectionHint || hasBeforeHint);
        boolean hasAfter = (after != null && after.length() > 0);
        if (!hasBefore && !hasAfter && treatCommitMemoryAsText && lastDictationCommittedInEditor) {
            return new EditorTextState(true, true, false);
        }
        return new EditorTextState(hasBefore, hasBefore || hasAfter, false);
    }

    private static boolean isBackspaceChipTouchActive() {
        OrbBackspaceChipView bsChip = backspaceChipRef.get();
        return bsChip != null && bsChip.isTouchActive();
    }

    private static void onSelectionUpdatedOnMain(int newSelStart, int newSelEnd) {
        if (!floatingModeActive
                || !shrunkOrbMode
                || edgeDockedSide != EDGE_DOCK_NONE
                || radialWheelOpen
                || orbDragging
                || activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
            return;
        }
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (toolbar == null) {
            return;
        }
        Context uiCtx = toolbar.getContext();
        String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
        if (!RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)
                && !RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)) {
            return;
        }
        // Defer folding while user's thumb is actively holding the Backspace wing.
        if (isBackspaceChipTouchActive()) {
            return;
        }
        OrbBackspaceChipView bsChip = backspaceChipRef.get();
        OrbSendChipView sendChip = sendChipRef.get();
        boolean prevBs = bsChip != null && bsChip.getVisibility() == View.VISIBLE && !bsWingHiding;
        boolean prevSend = sendChip != null && sendChip.getVisibility() == View.VISIBLE && !sendWingHiding;

        EditorTextState state = inspectEditorTextState(activeService.get(), newSelStart, newSelEnd, false);
        boolean sendSettingOn = RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx);
        boolean wakeAuto = RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)
                && (state.canDelete || (sendSettingOn && state.canSend));
        if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)
                && !state.unknown
                && !state.canDelete
                && !(sendSettingOn && state.canSend)) {
            cancelBackspaceChipAutoHide();
            backspaceChipAutoActive = false;
        }
        syncBackspaceChipOnMain(uiCtx, wakeAuto, newSelStart, newSelEnd, state);

        boolean nowBs = bsChip != null && bsChip.getVisibility() == View.VISIBLE && !bsWingHiding;
        boolean nowSend = sendChip != null && sendChip.getVisibility() == View.VISIBLE && !sendWingHiding;
        if (prevBs != nowBs || prevSend != nowSend) {
            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            if ((!prevBs && nowBs) || (!prevSend && nowSend)) {
                wakeOrbFromIdleDimOnMain(uiCtx);
            } else if (!nowBs && !nowSend) {
                scheduleIdleDimIfEligible(uiCtx);
            }
        }
    }

    private static void onEditorTappedOnMain() {
        if (!floatingModeActive
                || !shrunkOrbMode
                || edgeDockedSide != EDGE_DOCK_NONE
                || radialWheelOpen
                || orbDragging
                || activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
            return;
        }
        FrameLayout overlay = overlayContainerRef.get();
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (overlay == null
                || overlay.getVisibility() != View.VISIBLE
                || toolbar == null
                || toolbar.getVisibility() != View.VISIBLE) {
            return;
        }
        Context uiCtx = toolbar.getContext();
        String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
        if (!RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)
                && !RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)) {
            return;
        }
        if (isBackspaceChipTouchActive()) {
            return;
        }
        OrbBackspaceChipView bsChip = backspaceChipRef.get();
        OrbSendChipView sendChip = sendChipRef.get();
        boolean prevBs = bsChip != null && bsChip.getVisibility() == View.VISIBLE && !bsWingHiding;
        boolean prevSend = sendChip != null && sendChip.getVisibility() == View.VISIBLE && !sendWingHiding;

        long nowMs = SystemClock.uptimeMillis();
        if ((prevBs || prevSend)
                && lastEditorTapWakeUptimeMs != Long.MIN_VALUE
                && nowMs >= lastEditorTapWakeUptimeMs
                && (nowMs - lastEditorTapWakeUptimeMs) < EDITOR_TAP_DEBOUNCE_MS) {
            return;
        }

        EditorTextState state = inspectEditorTextState(
                activeService.get(), lastKnownSelStart, lastKnownSelEnd, false);
        boolean sendSettingOn = RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx);
        boolean hasEligibleWing = state.canDelete || (sendSettingOn && state.canSend);
        boolean wakeAuto = RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)
                && (hasEligibleWing || state.unknown);

        if (wakeAuto || hasEligibleWing) {
            lastEditorTapWakeUptimeMs = nowMs;
            syncBackspaceChipOnMain(uiCtx, wakeAuto, lastKnownSelStart, lastKnownSelEnd, state);
            boolean nowBs = bsChip != null && bsChip.getVisibility() == View.VISIBLE && !bsWingHiding;
            boolean nowSend = sendChip != null && sendChip.getVisibility() == View.VISIBLE && !sendWingHiding;
            if (prevBs != nowBs || prevSend != nowSend) {
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            }
            if (nowBs || nowSend) {
                wakeOrbFromIdleDimOnMain(uiCtx);
            }
        }
    }

    private static void schedulePostEditorActionSync(final Context ctx) {
        cancelPostEditorActionSync();
        Runnable task = new Runnable() {
            @Override
            public void run() {
                pendingPostEditorSyncRunnable = null;
                if (!floatingModeActive
                        || !shrunkOrbMode
                        || edgeDockedSide != EDGE_DOCK_NONE
                        || radialWheelOpen
                        || orbDragging
                        || isBackspaceChipTouchActive()
                        || activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
                    return;
                }
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                Context uiCtx = tb != null ? tb.getContext() : ctx;
                if (uiCtx == null) {
                    return;
                }
                String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
                if (!RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)
                        && !RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)) {
                    return;
                }
                EditorTextState state = inspectEditorTextState(activeService.get(), -1, -1, false);
                if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)) {
                    boolean sendSettingOn = RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx);
                    if (!state.unknown && !state.canDelete && !(sendSettingOn && state.canSend)) {
                        cancelBackspaceChipAutoHide();
                        backspaceChipAutoActive = false;
                    }
                }
                syncBackspaceChipOnMain(uiCtx, false, -1, -1, state);
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                scheduleIdleDimIfEligible(uiCtx);
            }
        };
        pendingPostEditorSyncRunnable = task;
        MAIN_HANDLER.postDelayed(task, 90L);
    }

    private static void cancelPostEditorActionSync() {
        Runnable r = pendingPostEditorSyncRunnable;
        pendingPostEditorSyncRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
        }
    }

    /**
     * Immediately applies the persisted Floating Voice Toolbar button order to any live overlay.
     */
    public static void refreshToolbarButtonOrderFromSettings(Context context) {
        if (context == null || !floatingModeActive) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                if (tb != null && floatingModeActive) {
                    tb.exitReorderMode();
                    tb.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(
                            RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(appCtx)));
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                }
            }
        });
    }

    /**
     * Refreshes the active Orb idle-dim alpha/timer after changing the Dim Level slider in Settings.
     */
    public static void refreshIdleDimFromSettings(Context context) {
        if (context == null || !floatingModeActive) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                if (floatingModeActive) {
                    wakeOrbFromIdleDimOnMain(appCtx);
                }
            }
        });
    }

    /**
     * Syncs split wings on focus/transition: in default {@code auto} (Auto-hide) mode, if the
     * focused editor already has known text (e.g. a draft or search query), blooms the relevant
     * wings for 7s so the user can edit/send immediately; on empty boxes stays a clean single Orb.
     */
    private static void syncBackspaceChipOnFocusOrTransitionOnMain(Context uiCtx) {
        if (uiCtx != null
                && floatingModeActive
                && shrunkOrbMode
                && edgeDockedSide == EDGE_DOCK_NONE
                && activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE
                && RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(
                        RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx))) {
            EditorTextState state = inspectEditorTextState(
                    activeService.get(), lastKnownSelStart, lastKnownSelEnd, true);
            boolean sendSettingOn = RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx);
            boolean wake = !state.unknown
                    && (state.canDelete || (sendSettingOn && state.canSend));
            syncBackspaceChipOnMain(uiCtx, wake, lastKnownSelStart, lastKnownSelEnd, state);
            return;
        }
        syncBackspaceChipOnMain(uiCtx, false);
    }

    private static void syncBackspaceChipOnMain(Context uiCtx, boolean triggerAutoShow) {
        syncBackspaceChipOnMain(uiCtx, triggerAutoShow, lastKnownSelStart, lastKnownSelEnd, null);
    }

    private static void syncBackspaceChipOnMain(
            Context uiCtx,
            boolean triggerAutoShow,
            int hintSelStart,
            int hintSelEnd,
            EditorTextState precomputedState) {
        OrbBackspaceChipView chip = backspaceChipRef.get();
        OrbSendChipView sendChip = sendChipRef.get();
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        FrameLayout overlay = overlayContainerRef.get();
        if (chip == null || toolbar == null || overlay == null) {
            return;
        }
        if (!floatingModeActive
                || !shrunkOrbMode
                || edgeDockedSide != EDGE_DOCK_NONE
                || radialWheelOpen
                || orbDragging) {
            hideBackspaceChipOnMain();
            return;
        }

        String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
        if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF.equals(mode)) {
            cancelBackspaceChipAutoHide();
            backspaceChipAutoActive = false;
            hideBackspaceChipOnMain();
            return;
        }

        boolean sendSettingOn = sendChip != null && RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx);
        boolean reduceMotion = readReduceMotion(uiCtx);
        boolean showBackspace;
        boolean showSend;

        if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS.equals(mode)) {
            cancelBackspaceChipAutoHide();
            showBackspace = true;
            showSend = sendSettingOn;
        } else if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)) {
            cancelBackspaceChipAutoHide();
            if (activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
                showBackspace = false;
                showSend = false;
            } else {
                EditorTextState state = precomputedState != null
                        ? precomputedState
                        : inspectEditorTextState(activeService.get(), hintSelStart, hintSelEnd, true);
                if (state.unknown) {
                    // Quirky app (e.g. terminal / custom WebView) refuses text queries: never strand user.
                    showBackspace = true;
                    showSend = sendSettingOn;
                } else {
                    showBackspace = state.canDelete;
                    showSend = sendSettingOn && state.canSend;
                }
            }
        } else {
            // Smart + auto-hide when idle ("auto")
            if (activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
                cancelBackspaceChipAutoHide();
                backspaceChipAutoActive = false;
                showBackspace = false;
                showSend = false;
            } else {
                if (triggerAutoShow) {
                    backspaceChipAutoActive = true;
                    scheduleBackspaceChipAutoHide();
                    wakeOrbFromIdleDimOnMain(uiCtx);
                }
                if (!backspaceChipAutoActive) {
                    showBackspace = false;
                    showSend = false;
                } else {
                    EditorTextState state = precomputedState != null
                            ? precomputedState
                            : inspectEditorTextState(activeService.get(), hintSelStart, hintSelEnd, true);
                    if (state.unknown || lastDictationCommittedInEditor) {
                        showBackspace = true;
                        showSend = sendSettingOn;
                    } else {
                        showBackspace = state.canDelete;
                        showSend = sendSettingOn && state.canSend;
                        if (!showBackspace && !showSend) {
                            cancelBackspaceChipAutoHide();
                            backspaceChipAutoActive = false;
                        }
                    }
                }
            }
        }

        if (!showBackspace && !showSend) {
            foldWingViewOnMain(chip, true, reduceMotion);
            if (sendChip != null) {
                foldWingViewOnMain(sendChip, false, reduceMotion);
            }
            return;
        }

        View decor = resolveDecorView(activeService.get(), overlay);
        RectF safe = computeSafeBounds(uiCtx, decor);
        if (showSend && sendChip != null) {
            InputMethodService ims = activeService.get();
            EditorInfo liveInfo = ims != null ? ims.getCurrentInputEditorInfo() : null;
            if (liveInfo != null) {
                sendChip.setCurrentImeAction(resolveImeAction(liveInfo));
            }
        }
        if (showBackspace && showSend) {
            positionTwinSatelliteChipsOnMain(uiCtx, toolbar, chip, sendChip, safe);
        } else if (showBackspace) {
            positionBackspaceChipOnMain(uiCtx, toolbar, chip, safe);
        } else {
            positionSendChipOnlyOnMain(uiCtx, toolbar, sendChip, safe);
        }

        if (showBackspace) {
            showWingViewOnMain(chip, true, reduceMotion);
        } else {
            foldWingViewOnMain(chip, true, reduceMotion);
        }
        if (showSend) {
            showWingViewOnMain(sendChip, false, reduceMotion);
        } else if (sendChip != null) {
            foldWingViewOnMain(sendChip, false, reduceMotion);
        }
    }

    private static void showWingViewOnMain(final View wing, final boolean isLeftWing, boolean reduceMotion) {
        if (wing == null) {
            return;
        }
        boolean wasVisibleAndActive = wing.getVisibility() == View.VISIBLE
                && (isLeftWing ? !bsWingHiding : !sendWingHiding);
        boolean isBlooming = isLeftWing ? bsWingBlooming : sendWingBlooming;
        boolean canAnimate = !reduceMotion && wing.isAttachedToWindow();

        if (wasVisibleAndActive && isBlooming) {
            if (canAnimate) {
                // Let the in-flight bloom glide finish cleanly (avoid cancelling at alpha ~0 on rapid typing/resume!).
                return;
            }
            if (isLeftWing) {
                bsWingBlooming = false;
                bsWingAnimGen++;
            } else {
                sendWingBlooming = false;
                sendWingAnimGen++;
            }
            wing.animate().cancel();
            wing.setTranslationX(0f);
            wing.setScaleX(1f);
            wing.setScaleY(1f);
            wing.setAlpha(1f);
            return;
        }

        if (wasVisibleAndActive) {
            // Already settled and visible: preserve any gentle idle-dim alpha transition while ensuring resting geometry.
            if (wing.getTranslationX() != 0f) {
                wing.setTranslationX(0f);
            }
            if (wing.getScaleX() != 1f || wing.getScaleY() != 1f) {
                wing.setScaleX(1f);
                wing.setScaleY(1f);
            }
            if (wing.getAlpha() < 0.05f) {
                wing.animate().cancel();
                wing.setAlpha(1f);
            }
            return;
        }

        final int gen;
        if (isLeftWing) {
            bsWingHiding = false;
            gen = ++bsWingAnimGen;
        } else {
            sendWingHiding = false;
            gen = ++sendWingAnimGen;
        }
        wing.setVisibility(View.VISIBLE);
        if (canAnimate) {
            int size = wing.getWidth() > 0 ? wing.getWidth() : dpToPx(wing.getContext(), 40f);
            float startDx = isLeftWing ? (size * 0.45f) : (-size * 0.45f);
            if (isLeftWing) {
                bsWingBlooming = true;
            } else {
                sendWingBlooming = true;
            }
            wing.animate().cancel();
            wing.setTranslationX(startDx);
            wing.setScaleX(0.68f);
            wing.setScaleY(0.68f);
            wing.setAlpha(0f);
            wing.animate()
                    .translationX(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(isLeftWing ? 165L : 180L)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (isLeftWing) {
                                if (bsWingAnimGen == gen) {
                                    bsWingBlooming = false;
                                }
                            } else if (sendWingAnimGen == gen) {
                                sendWingBlooming = false;
                            }
                            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                        }
                    })
                    .start();
        } else {
            if (isLeftWing) {
                bsWingBlooming = false;
            } else {
                sendWingBlooming = false;
            }
            wing.animate().cancel();
            wing.setTranslationX(0f);
            wing.setScaleX(1f);
            wing.setScaleY(1f);
            wing.setAlpha(1f);
        }
    }

    private static void foldWingViewOnMain(final View wing, final boolean isLeftWing, boolean reduceMotion) {
        if (wing == null) {
            return;
        }
        if (wing instanceof OrbBackspaceChipView bs) {
            bs.cancelInteractions();
        } else if (wing instanceof OrbSendChipView sc) {
            sc.cancelInteractions();
        }
        if (wing.getVisibility() != View.VISIBLE) {
            if (isLeftWing) {
                bsWingHiding = false;
                bsWingBlooming = false;
            } else {
                sendWingHiding = false;
                sendWingBlooming = false;
            }
            wing.animate().cancel();
            wing.setTranslationX(0f);
            wing.setScaleX(1f);
            wing.setScaleY(1f);
            wing.setAlpha(1f);
            return;
        }
        boolean canAnimate = !reduceMotion && wing.isAttachedToWindow();
        final int gen;
        if (isLeftWing) {
            if (bsWingHiding && canAnimate) {
                return;
            }
            bsWingHiding = true;
            bsWingBlooming = false;
            gen = ++bsWingAnimGen;
        } else {
            if (sendWingHiding && canAnimate) {
                return;
            }
            sendWingHiding = true;
            sendWingBlooming = false;
            gen = ++sendWingAnimGen;
        }
        if (!canAnimate) {
            wing.animate().cancel();
            wing.setTranslationX(0f);
            wing.setScaleX(1f);
            wing.setScaleY(1f);
            wing.setAlpha(1f);
            wing.setVisibility(View.GONE);
            if (isLeftWing) {
                bsWingHiding = false;
            } else {
                sendWingHiding = false;
            }
            return;
        }
        int size = wing.getWidth() > 0 ? wing.getWidth() : dpToPx(wing.getContext(), 40f);
        float endDx = isLeftWing ? (size * 0.42f) : (-size * 0.42f);
        wing.animate().cancel();
        wing.animate()
                .translationX(endDx)
                .scaleX(0.68f)
                .scaleY(0.68f)
                .alpha(0f)
                .setDuration(130L)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        boolean stale = isLeftWing ? (bsWingAnimGen != gen) : (sendWingAnimGen != gen);
                        if (stale) {
                            return;
                        }
                        if (isLeftWing) {
                            bsWingHiding = false;
                        } else {
                            sendWingHiding = false;
                        }
                        wing.setVisibility(View.GONE);
                        wing.setTranslationX(0f);
                        wing.setScaleX(1f);
                        wing.setScaleY(1f);
                        wing.setAlpha(1f);
                    }
                })
                .start();
    }

    /**
     * Split-wings positioning: places {@code ⌫} on the LEFT side of the Circular Orb and
     * {@code ➤} (Send/Search/Enter) on the RIGHT side (`[ ⌫ ] ( 🎙️ ) [ ➤ ]`) so Backspace
     * and Send sit on opposite sides with zero mis-tap risk. When parked flush against the
     * left or right screen wall, the wall-side wing lifts neatly to 10–11 o'clock ({@code ⌫})
     * or 1–2 o'clock ({@code ➤}) — keeping {@code ⌫} always left and {@code ➤} always right
     * with zero off-screen clipping.
     */
    private static void positionTwinSatelliteChipsOnMain(
            Context uiCtx,
            RamblerFloatingVoiceToolbarView orb,
            OrbBackspaceChipView backspaceChip,
            OrbSendChipView sendChip,
            RectF safe) {
        Rect orbRect = computeWidgetBoundsInOverlay(orb);
        int chipSize = backspaceChip.getPreferredSizePx();
        int safeLeft = Math.round(safe.left);
        int safeTop = Math.round(safe.top);
        int safeRight = Math.round(safe.right);
        int safeBottom = Math.round(safe.bottom);
        int maxLeft = Math.max(safeLeft, safeRight - chipSize);
        int maxTop = Math.max(safeTop, safeBottom - chipSize);
        int centerTop = clampInt(
                Math.round(orbRect.centerY() - chipSize * 0.5f),
                safeTop,
                maxTop);
        int diagOverlap = dpToPx(uiCtx, 2f);
        int diagTop = (orbRect.top - chipSize + diagOverlap >= safeTop)
                ? (orbRect.top - chipSize + diagOverlap)
                : clampInt(orbRect.bottom - diagOverlap, safeTop, maxTop);

        int bsLeft;
        int bsTop;
        if (orbRect.left - chipSize >= safeLeft) {
            // Open space on LEFT -> true horizontal left wing (9 o'clock)
            bsLeft = orbRect.left - chipSize;
            bsTop = centerTop;
        } else {
            // Parked near LEFT wall -> lift ⌫ cleanly to 10-11 o'clock (still strictly left!)
            bsLeft = clampInt(safeLeft, safeLeft, maxLeft);
            bsTop = diagTop;
        }

        int sendLeft;
        int sendTop;
        if (orbRect.right + chipSize <= safeRight) {
            // Open space on RIGHT -> true horizontal right wing (3 o'clock)
            sendLeft = orbRect.right;
            sendTop = centerTop;
        } else {
            // Parked near RIGHT wall -> lift ➤ cleanly to 1-2 o'clock (still strictly right!)
            sendLeft = maxLeft;
            sendTop = diagTop;
        }

        FrameLayout.LayoutParams bsLp = ensureWidgetLayoutParams(backspaceChip);
        bsLp.width = chipSize;
        bsLp.height = chipSize;
        bsLp.leftMargin = bsLeft;
        bsLp.topMargin = bsTop;
        backspaceChip.setLayoutParams(bsLp);

        FrameLayout.LayoutParams sendLp = ensureWidgetLayoutParams(sendChip);
        sendLp.width = chipSize;
        sendLp.height = chipSize;
        sendLp.leftMargin = sendLeft;
        sendLp.topMargin = sendTop;
        sendChip.setLayoutParams(sendLp);
    }

    private static void positionBackspaceChipOnMain(
            Context uiCtx,
            RamblerFloatingVoiceToolbarView orb,
            OrbBackspaceChipView chip,
            RectF safe) {
        Rect orbRect = computeWidgetBoundsInOverlay(orb);
        int chipSize = chip.getPreferredSizePx();
        int safeLeft = Math.round(safe.left);
        int safeTop = Math.round(safe.top);
        int safeRight = Math.round(safe.right);
        int safeBottom = Math.round(safe.bottom);
        int maxLeft = Math.max(safeLeft, safeRight - chipSize);
        int maxTop = Math.max(safeTop, safeBottom - chipSize);

        int chipLeft;
        int chipTop;
        if (orbRect.left - chipSize >= safeLeft) {
            // Prefer LEFT wing so Backspace stays consistently on the left side
            chipLeft = orbRect.left - chipSize;
            chipTop = clampInt(Math.round(orbRect.centerY() - chipSize * 0.5f), safeTop, maxTop);
        } else {
            // Parked flush against left wall -> lift to 10-11 o'clock above (or below if near top)
            int diagOverlap = dpToPx(uiCtx, 2f);
            chipLeft = clampInt(safeLeft, safeLeft, maxLeft);
            chipTop = (orbRect.top - chipSize + diagOverlap >= safeTop)
                    ? (orbRect.top - chipSize + diagOverlap)
                    : clampInt(orbRect.bottom - diagOverlap, safeTop, maxTop);
        }

        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(chip);
        lp.width = chipSize;
        lp.height = chipSize;
        lp.leftMargin = chipLeft;
        lp.topMargin = chipTop;
        chip.setLayoutParams(lp);
    }

    private static void positionSendChipOnlyOnMain(
            Context uiCtx,
            RamblerFloatingVoiceToolbarView orb,
            OrbSendChipView sendChip,
            RectF safe) {
        if (sendChip == null) {
            return;
        }
        Rect orbRect = computeWidgetBoundsInOverlay(orb);
        int chipSize = sendChip.getPreferredSizePx();
        int safeLeft = Math.round(safe.left);
        int safeTop = Math.round(safe.top);
        int safeRight = Math.round(safe.right);
        int safeBottom = Math.round(safe.bottom);
        int maxLeft = Math.max(safeLeft, safeRight - chipSize);
        int maxTop = Math.max(safeTop, safeBottom - chipSize);

        int sendLeft;
        int sendTop;
        if (orbRect.right + chipSize <= safeRight) {
            // Open space on RIGHT -> true horizontal right wing (3 o'clock)
            sendLeft = orbRect.right;
            sendTop = clampInt(Math.round(orbRect.centerY() - chipSize * 0.5f), safeTop, maxTop);
        } else {
            // Parked flush against right wall -> lift ➤ cleanly to 1-2 o'clock (still strictly right!)
            int diagOverlap = dpToPx(uiCtx, 2f);
            sendLeft = maxLeft;
            sendTop = (orbRect.top - chipSize + diagOverlap >= safeTop)
                    ? (orbRect.top - chipSize + diagOverlap)
                    : clampInt(orbRect.bottom - diagOverlap, safeTop, maxTop);
        }

        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(sendChip);
        lp.width = chipSize;
        lp.height = chipSize;
        lp.leftMargin = sendLeft;
        lp.topMargin = sendTop;
        sendChip.setLayoutParams(lp);
    }

    private static void hideBackspaceChipOnMain() {
        bsWingAnimGen++;
        sendWingAnimGen++;
        bsWingHiding = false;
        sendWingHiding = false;
        bsWingBlooming = false;
        sendWingBlooming = false;
        OrbBackspaceChipView chip = backspaceChipRef.get();
        if (chip != null) {
            chip.animate().cancel();
            chip.cancelInteractions();
            chip.setTranslationX(0f);
            chip.setScaleX(1f);
            chip.setScaleY(1f);
            chip.setAlpha(1f);
            chip.setVisibility(View.GONE);
        }
        OrbSendChipView sendChip = sendChipRef.get();
        if (sendChip != null) {
            sendChip.animate().cancel();
            sendChip.cancelInteractions();
            sendChip.setTranslationX(0f);
            sendChip.setScaleX(1f);
            sendChip.setScaleY(1f);
            sendChip.setAlpha(1f);
            sendChip.setVisibility(View.GONE);
        }
    }

    private static void scheduleBackspaceChipAutoHide() {
        cancelBackspaceChipAutoHide();
        Runnable hideTask = new Runnable() {
            @Override
            public void run() {
                pendingBackspaceChipHideRunnable = null;
                backspaceChipAutoActive = false;
                hideBackspaceChipOnMain();
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
                if (tb != null) {
                    scheduleIdleDimIfEligible(tb.getContext());
                }
            }
        };
        pendingBackspaceChipHideRunnable = hideTask;
        MAIN_HANDLER.postDelayed(hideTask, BACKSPACE_CHIP_AUTO_HIDE_MS);
    }

    private static void cancelBackspaceChipAutoHide() {
        Runnable r = pendingBackspaceChipHideRunnable;
        pendingBackspaceChipHideRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
        }
    }

    private static RamblerKeyboardThemeSampler.KeyboardPalette sampleKeyboardPaletteFromWindow(
            Context uiCtx, Window window, Boolean forcedDarkMode, boolean allowHiddenRoot) {
        View primaryInput = findPrimaryInputView(window);
        return RamblerKeyboardThemeSampler.sampleFromInputView(
                uiCtx, primaryInput, forcedDarkMode, allowHiddenRoot);
    }

    private static View findPrimaryInputView(Window window) {
        if (window != null) {
            View areaView = window.findViewById(android.R.id.inputArea);
            if (areaView instanceof ViewGroup inputArea) {
                View fallback = null;
                int count = inputArea.getChildCount();
                for (int i = 0; i < count; i++) {
                    View child = inputArea.getChildAt(i);
                    if (child == null || FLOATING_OVERLAY_TAG.equals(child.getTag())) {
                        continue;
                    }
                    if (child.getVisibility() == View.VISIBLE) {
                        return child;
                    }
                    if (fallback == null) {
                        fallback = child;
                    }
                }
                if (fallback != null) {
                    return fallback;
                }
            }
        }
        return hiddenGboardInputView.get();
    }

    private static void applyPaletteToActiveOverlayViews(
            RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        if (palette == null) {
            return;
        }
        activeKeyboardPalette = palette;
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (toolbar != null) {
            toolbar.applyKeyboardPalette(palette);
        }
        RamblerRadialWheelView wheel = radialWheelRef.get();
        if (wheel != null) {
            wheel.applyKeyboardPalette(palette);
        }
        OrbBackspaceChipView chip = backspaceChipRef.get();
        if (chip != null) {
            chip.applyKeyboardPalette(palette);
        }
        OrbSendChipView sendChip = sendChipRef.get();
        if (sendChip != null) {
            sendChip.applyKeyboardPalette(palette);
        }
        OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
        if (edgeHandle != null) {
            edgeHandle.applyKeyboardPalette(palette);
        }
    }

    private static RamblerKeyboardThemeSampler.KeyboardPalette resolveCurrentPalette(Context ctx) {
        RamblerKeyboardThemeSampler.KeyboardPalette cached = activeKeyboardPalette;
        if (cached != null) {
            return cached;
        }
        return RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
    }

    private static RamblerVoiceOrbLanguageBridge.LanguageOption matchLanguageOption(
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> enabled, String rawQuery) {
        String q = rawQuery.trim().toLowerCase(Locale.US);
        boolean wantMixed = q.equals("mixed")
                || q.contains("mixed")
                || q.contains("banglish")
                || q.contains("translit")
                || q.contains("phonetic")
                || q.contains("abc");
        boolean wantBangla = !wantMixed && (q.equals("bn")
                || q.equals("bn-bd")
                || q.equals("bn-in")
                || q.equals("bangla")
                || q.equals("bengali")
                || q.contains("\u09ac\u09be\u0982\u09b2\u09be"));
        boolean wantEnglish = !wantMixed && !wantBangla && (q.equals("en")
                || q.startsWith("en-")
                || q.equals("english")
                || q.equals("us")
                || q.equals("uk"));

        if (wantMixed) {
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : enabled) {
                if (opt != null && isMixedBanglaOption(opt)) {
                    return opt;
                }
            }
            return null;
        }
        if (wantBangla) {
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : enabled) {
                if (opt != null && isPureBanglaOption(opt)) {
                    return opt;
                }
            }
            return null;
        }
        if (wantEnglish) {
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : enabled) {
                if (opt != null && isEnglishOption(opt)) {
                    return opt;
                }
            }
            return null;
        }

        // Generic fallback match by tag, badge, or display name
        for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : enabled) {
            if (opt == null) {
                continue;
            }
            String tag = opt.languageTag.toLowerCase(Locale.US).replace('_', '-');
            String badge = opt.badge.toLowerCase(Locale.US);
            String disp = opt.displayName.toLowerCase(Locale.US);
            if (tag.equals(q) || tag.startsWith(q + "-") || badge.equals(q) || disp.contains(q)) {
                return opt;
            }
        }
        return null;
    }

    private static boolean isMixedBanglaOption(RamblerVoiceOrbLanguageBridge.LanguageOption opt) {
        String loc = opt.languageTag.toLowerCase(Locale.US).replace('_', '-');
        String lay = opt.layoutId.toLowerCase(Locale.US);
        String disp = opt.displayName.toLowerCase(Locale.US);
        boolean isBanglaFamily = loc.equals("bn")
                || loc.startsWith("bn-")
                || lay.contains("bengali")
                || lay.contains("bangla");
        return opt.badge.contains("\u2192")
                || disp.contains("mixed")
                || disp.contains("\u2192")
                || lay.contains("transliteration")
                || lay.contains("translit")
                || lay.contains("bengali_latin")
                || lay.contains("bangla_latin")
                || lay.contains("phonetic")
                || loc.equals("bn-xu")
                || loc.startsWith("bn-xu-")
                || loc.equals("bn-xa")
                || loc.startsWith("bn-xa-")
                || (isBanglaFamily && (loc.contains("-latn")
                        || lay.equals("qwerty")
                        || lay.contains("|qwerty")
                        || lay.contains("qwerty|")));
    }

    private static boolean isPureBanglaOption(RamblerVoiceOrbLanguageBridge.LanguageOption opt) {
        if (isMixedBanglaOption(opt)) {
            return false;
        }
        String loc = opt.languageTag.toLowerCase(Locale.US).replace('_', '-');
        String lay = opt.layoutId.toLowerCase(Locale.US);
        return loc.equals("bn")
                || loc.startsWith("bn-")
                || lay.contains("bengali")
                || lay.contains("bangla")
                || opt.badge.contains("\u09ac\u09be\u0982");
    }

    private static boolean isEnglishOption(RamblerVoiceOrbLanguageBridge.LanguageOption opt) {
        String loc = opt.languageTag.toLowerCase(Locale.US).replace('_', '-');
        String disp = opt.displayName.toLowerCase(Locale.US);
        return loc.equals("en")
                || loc.startsWith("en-")
                || "EN".equalsIgnoreCase(opt.badge)
                || "US".equalsIgnoreCase(opt.badge)
                || "UK".equalsIgnoreCase(opt.badge)
                || disp.contains("english");
    }

    private static void notifyVoiceCommandEditorChangedSafely(EditorInfo info) {
        try {
            RamblerVoiceCommandRuntime.onEditorFieldChanged(info);
        } catch (Throwable ignored) {
            // Voice command field tracking must never disrupt input startup or teardown.
        }
    }

    // ---- Dictation, InputConnection, & Native Mode Bridge Helpers ----

    static Intent buildOpenGboardMainSettingsIntent(Context context) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        if (context != null && context.getPackageName() != null) {
            intent.setClassName(context.getPackageName(), GBOARD_SETTINGS_ACTIVITY);
        }
        // Omit FLAG_ACTIVITY_SINGLE_TOP so Android recreates SettingsActivity at Gboard Settings Home
        // even if it was previously parked on a sub-screen (e.g. Languages after using "+ Langs").
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return intent;
    }

    static Intent buildOpenRamblerEnhancementsHubIntent(Context context) {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return intent;
    }

    static Intent buildOpenRamblerOrbSettingsIntent(Context context) {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class);
        intent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_VOICE_ORB);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return intent;
    }

    static Intent buildOpenConfiguredSettingsIntent(Context context) {
        String target = RamblerEnhancementsSettings.readOrbSettingsTarget(context);
        if (RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS.equals(target)) {
            return buildOpenRamblerEnhancementsHubIntent(context);
        }
        if (RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB.equals(target)) {
            return buildOpenRamblerOrbSettingsIntent(context);
        }
        return buildOpenGboardMainSettingsIntent(context);
    }

    static boolean openConfiguredSettings(Context context) {
        Context launchCtx = context != null ? context : activeService.get();
        if (launchCtx == null) {
            return false;
        }
        try {
            Intent intent = buildOpenConfiguredSettingsIntent(launchCtx);
            ActivityLaunchHook hook = testActivityLaunchHook;
            if (hook != null) {
                return hook.launch(launchCtx, intent);
            }
            try {
                launchCtx.startActivity(intent);
                return true;
            } catch (Throwable primaryErr) {
                // Fail-safe fallback if Gboard's SettingsActivity cannot be resolved in an exotic host
                if (!RamblerEnhancementsActivity.class.getName().equals(
                        intent.getComponent() != null ? intent.getComponent().getClassName() : null)) {
                    launchCtx.startActivity(buildOpenRamblerEnhancementsHubIntent(launchCtx));
                    return true;
                }
                throw primaryErr;
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to open configured Settings destination", err);
            return false;
        }
    }

    static Intent buildOpenGboardLanguageSettingsIntent(Context context) {
        Intent intent = new Intent(ACTION_IME_LANGUAGE_SETTINGS);
        if (context != null && context.getPackageName() != null) {
            intent.setClassName(context.getPackageName(), GBOARD_SETTINGS_ACTIVITY);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return intent;
    }

    static boolean openRamblerOrbSettings(Context context) {
        Context launchCtx = context != null ? context : activeService.get();
        if (launchCtx == null) {
            return false;
        }
        try {
            Intent intent = buildOpenRamblerOrbSettingsIntent(launchCtx);
            ActivityLaunchHook hook = testActivityLaunchHook;
            if (hook != null) {
                return hook.launch(launchCtx, intent);
            }
            launchCtx.startActivity(intent);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to open Rambler Orb Settings", err);
            return false;
        }
    }

    static boolean openGboardLanguageSettings(Context context) {
        Context launchCtx = context != null ? context : activeService.get();
        if (launchCtx == null) {
            return false;
        }
        try {
            Intent intent = buildOpenGboardLanguageSettingsIntent(launchCtx);
            ActivityLaunchHook hook = testActivityLaunchHook;
            if (hook != null) {
                return hook.launch(launchCtx, intent);
            }
            try {
                launchCtx.startActivity(intent);
                return true;
            } catch (Throwable primaryErr) {
                // Fallback: open Gboard Settings root if OEM/version rejects IME_LANGUAGE_SETTINGS
                Intent fallback = new Intent();
                if (launchCtx.getPackageName() != null) {
                    fallback.setClassName(launchCtx.getPackageName(), GBOARD_SETTINGS_ACTIVITY);
                }
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                launchCtx.startActivity(fallback);
                return true;
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to open Gboard Language Settings", err);
            return false;
        }
    }

    static void triggerDictationToggle(Context ctx) {
        try {
            if (ctx != null && RamblerEnhancementsSettings.readDirectAsrEnabled(ctx)) {
                InputMethodService liveIms = activeService.get();
                if (liveIms != null) {
                    RamblerDirectAsrController.Config directCfg =
                            RamblerEnhancementsSettings.buildDirectAsrControllerConfig(ctx);
                    RamblerDirectAsrController.toggleOrStart(ctx, liveIms, directCfg);
                    return;
                }
            }
            RamblerSpacebarTrigger.toggleRamblerDictation(ctx);
        } catch (Throwable err) {
            logWarningSafely("Failed to trigger dictation toggle from floating toolbar", err);
        }
    }

    static void deleteOneCharacter(InputMethodService service) {
        if (service == null) {
            return;
        }
        try {
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) {
                return;
            }
            CharSequence selected = ic.getSelectedText(0);
            if (selected != null && selected.length() > 0) {
                ic.commitText("", 1);
            } else if (!ic.deleteSurroundingTextInCodePoints(1, 0)) {
                ic.deleteSurroundingText(1, 0);
            }
        } catch (Throwable err) {
            logWarningSafely("Backspace action failed", err);
        }
    }

    static void performEnterOrEditorAction(InputMethodService service) {
        if (service == null) {
            return;
        }
        try {
            InputConnection ic = service.getCurrentInputConnection();
            if (ic == null) {
                return;
            }
            EditorInfo info = service.getCurrentInputEditorInfo();
            int action = resolveImeAction(info);
            boolean noEnterAction = info != null
                    && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
            if (!noEnterAction
                    && action != EditorInfo.IME_ACTION_NONE
                    && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                ic.performEditorAction(action);
            } else {
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
        } catch (Throwable err) {
            logWarningSafely("Enter/Send action failed", err);
        }
    }

    private static int resolveImeAction(EditorInfo info) {
        if (info == null) {
            return EditorInfo.IME_ACTION_NONE;
        }
        if ((info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            return EditorInfo.IME_ACTION_NONE;
        }
        return info.imeOptions & EditorInfo.IME_MASK_ACTION;
    }

    private static void scheduleAutoStartIfEnabled(final Context ctx) {
        cancelPendingAutoStart();
        if (ctx == null || !RamblerEnhancementsSettings.readFloatingToolbarAutoStart(ctx)) {
            return;
        }
        if (RamblerDirectAsrController.isActive()
                || RamblerSpacebarTrigger.isRamblerDictationActive(ctx)) {
            return;
        }
        Runnable task = new Runnable() {
            @Override
            public void run() {
                pendingAutoStartRunnable = null;
                if (!floatingModeActive) {
                    return;
                }
                if (!RamblerDirectAsrController.isActive()
                        && !RamblerSpacebarTrigger.isRamblerDictationActive(ctx)) {
                    triggerDictationToggle(ctx);
                }
            }
        };
        pendingAutoStartRunnable = task;
        MAIN_HANDLER.postDelayed(task, AUTO_START_DELAY_MS);
    }

    private static void cancelPendingAutoStart() {
        Runnable r = pendingAutoStartRunnable;
        pendingAutoStartRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
        }
    }

    /** Safely ends Gboard's native RAMBLER accessory mode if active so no native bottom widget spawns. */
    private static void endNativeRamblerAccessoryModeIfNeeded(Context ctx) {
        String notifClassName = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS;
        String isRamblerMethodName = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD;
        String endRamblerMethodName = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD;
        if (notifClassName == null || notifClassName.isEmpty()
                || isRamblerMethodName == null || isRamblerMethodName.isEmpty()
                || endRamblerMethodName == null || endRamblerMethodName.isEmpty()) {
            return;
        }
        try {
            ClassLoader loader = (ctx != null && ctx.getClassLoader() != null)
                    ? ctx.getClassLoader()
                    : RamblerVoiceOrbRuntime.class.getClassLoader();
            Class<?> notifClass = Class.forName(notifClassName, false, loader);
            Method isRambler = notifClass.getDeclaredMethod(isRamblerMethodName);
            isRambler.setAccessible(true);
            Object active = isRambler.invoke(null);
            if (Boolean.TRUE.equals(active)) {
                Method endRambler = notifClass.getDeclaredMethod(endRamblerMethodName);
                endRambler.setAccessible(true);
                endRambler.invoke(null);
            }
        } catch (Throwable ignored) {
            // Optional Gboard internal bridge; fail-safe outside Gboard process.
        }
    }

    private static void syncActiveLanguageBadge(
            Context ctx,
            RamblerFloatingVoiceToolbarView toolbar,
            OrbEdgeHandleView edgeHandle) {
        if (toolbar == null && edgeHandle == null) {
            return;
        }
        String resolvedBadge = null;
        RamblerVoiceOrbLanguageBridge.LanguageOption active =
                RamblerVoiceOrbLanguageBridge.getActiveLanguage(ctx);
        if (active != null && !active.badge.isEmpty()) {
            resolvedBadge = active.badge;
        } else {
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> enabled =
                    RamblerVoiceOrbLanguageBridge.getEnabledLanguages(ctx);
            if (!enabled.isEmpty() && !enabled.get(0).badge.isEmpty()) {
                resolvedBadge = enabled.get(0).badge;
            }
        }
        if (resolvedBadge != null) {
            if (toolbar != null) {
                toolbar.setActiveLanguageBadge(resolvedBadge);
            }
            if (edgeHandle != null) {
                edgeHandle.setActiveLanguageBadge(resolvedBadge);
            }
        }
    }

    // ---- Layout, Bounds, & Safe Area Helpers ----

    private static void attachDecorLayoutListener(View decorView) {
        detachDecorLayoutListener();
        if (decorView == null) {
            return;
        }
        decorLayoutListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v,
                    int left,
                    int top,
                    int right,
                    int bottom,
                    int oldLeft,
                    int oldTop,
                    int oldRight,
                    int oldBottom) {
                if (!floatingModeActive) {
                    return;
                }
                int newW = right - left;
                int newH = bottom - top;
                int oldW = oldRight - oldLeft;
                int oldH = oldBottom - oldTop;
                if (newW == oldW && newH == oldH) {
                    return;
                }
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null) {
                    Context ctx = resolveUiContext(v, activeService.get(), toolbar.getContext());
                    RectF safe = computeSafeBounds(ctx, v);
                    toolbar.setDragBounds(safe);
                    applySavedPositionToWidget(ctx, toolbar, safe);
                    OrbEdgeHandleView handle = edgeHandleRef.get();
                    if (edgeDockedSide != EDGE_DOCK_NONE && handle != null) {
                        positionEdgeHandleOnMain(ctx, handle, v, safe, -1);
                        handle.refreshSystemGestureExclusion();
                    } else {
                        syncBackspaceChipOnMain(ctx, false);
                    }
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                }
            }
        };
        decorView.addOnLayoutChangeListener(decorLayoutListener);
        observedDecorRef = new WeakReference<View>(decorView);
    }

    private static void detachDecorLayoutListener() {
        View decor = observedDecorRef.get();
        View.OnLayoutChangeListener listener = decorLayoutListener;
        observedDecorRef = new WeakReference<View>(null);
        decorLayoutListener = null;
        if (decor != null && listener != null) {
            try {
                decor.removeOnLayoutChangeListener(listener);
            } catch (Throwable ignored) {
                // Safe cleanup.
            }
        }
    }

    private static void applySavedPositionToWidget(
            Context uiCtx, RamblerFloatingVoiceToolbarView toolbar, RectF safe) {
        int[] pref = new int[2];
        toolbar.computePreferredSizePx(pref);
        int[] pos = computeInitialWidgetMargins(uiCtx, toolbar.isShrunk(), pref[0], pref[1], safe);
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        lp.leftMargin = pos[0];
        lp.topMargin = pos[1];
        toolbar.setLayoutParams(lp);
        toolbar.setTranslationX(0f);
        toolbar.setTranslationY(0f);
    }

    private static int[] computeInitialWidgetMargins(
            Context uiCtx, boolean shrunk, int widgetW, int widgetH, RectF safe) {
        float xFrac;
        float yFrac;
        if (shrunk) {
            xFrac = RamblerEnhancementsSettings.readFloatingOrbXFrac(uiCtx);
            yFrac = RamblerEnhancementsSettings.readFloatingOrbYFrac(uiCtx);
            if (xFrac < 0f || yFrac < 0f) {
                xFrac = RamblerEnhancementsSettings.readFloatingToolbarXFrac(uiCtx);
                yFrac = RamblerEnhancementsSettings.readFloatingToolbarYFrac(uiCtx);
            }
        } else {
            xFrac = RamblerEnhancementsSettings.readFloatingToolbarXFrac(uiCtx);
            yFrac = RamblerEnhancementsSettings.readFloatingToolbarYFrac(uiCtx);
        }
        return new int[] {
                marginFromFraction(xFrac, safe.left, safe.width(), widgetW),
                marginFromFraction(yFrac, safe.top, safe.height(), widgetH)
        };
    }

    private static int marginFromFraction(
            float frac, float safeStart, float safeSpan, int widgetSize) {
        float avail = Math.max(0f, safeSpan - widgetSize);
        float clampedFrac = Math.max(0f, Math.min(1f, frac));
        return Math.round(safeStart + clampedFrac * avail);
    }

    private static void persistWidgetFraction(
            Context uiCtx,
            int leftPx,
            int topPx,
            int widgetW,
            int widgetH,
            RectF safe,
            boolean isShrunkOrb) {
        float availX = Math.max(0f, safe.width() - widgetW);
        float availY = Math.max(0f, safe.height() - widgetH);
        float xFrac = availX > 1f ? Math.max(0f, Math.min(1f, (leftPx - safe.left) / availX)) : 0.5f;
        float yFrac = availY > 1f ? Math.max(0f, Math.min(1f, (topPx - safe.top) / availY)) : 0.5f;
        if (isShrunkOrb) {
            RamblerEnhancementsSettings.writeFloatingOrbPosition(uiCtx, xFrac, yFrac);
        } else {
            RamblerEnhancementsSettings.writeFloatingToolbarPosition(uiCtx, xFrac, yFrac);
        }
    }

    static RectF computeSafeBounds(Context ctx, View decorView) {
        int width = 0;
        int height = 0;
        if (decorView != null) {
            width = decorView.getWidth() > 0 ? decorView.getWidth() : decorView.getMeasuredWidth();
            height = decorView.getHeight() > 0 ? decorView.getHeight() : decorView.getMeasuredHeight();
        }
        if ((width <= 0 || height <= 0) && ctx != null && ctx.getResources() != null) {
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            if (width <= 0) {
                width = dm.widthPixels;
            }
            if (height <= 0) {
                height = dm.heightPixels;
            }
        }
        if (width <= 0) {
            width = dpToPx(ctx, 360f);
        }
        if (height <= 0) {
            height = dpToPx(ctx, 640f);
        }

        int insetLeft = dpToPx(ctx, 4f);
        int insetTop = dpToPx(ctx, 24f);
        int insetRight = dpToPx(ctx, 4f);
        int insetBottom = dpToPx(ctx, 20f);

        if (decorView != null) {
            try {
                WindowInsets wi = decorView.getRootWindowInsets();
                if (wi != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        int[] sys = Api30InsetsHelper.readSystemAndCutoutInsets(wi);
                        insetLeft = Math.max(insetLeft, sys[0]);
                        insetTop = Math.max(insetTop, sys[1]);
                        insetRight = Math.max(insetRight, sys[2]);
                        insetBottom = Math.max(insetBottom, sys[3]);
                    } else {
                        @SuppressWarnings("deprecation")
                        int sysL = wi.getSystemWindowInsetLeft();
                        @SuppressWarnings("deprecation")
                        int sysT = wi.getSystemWindowInsetTop();
                        @SuppressWarnings("deprecation")
                        int sysR = wi.getSystemWindowInsetRight();
                        @SuppressWarnings("deprecation")
                        int sysB = wi.getSystemWindowInsetBottom();
                        insetLeft = Math.max(insetLeft, sysL);
                        insetTop = Math.max(insetTop, sysT);
                        insetRight = Math.max(insetRight, sysR);
                        insetBottom = Math.max(insetBottom, sysB);
                    }
                }
            } catch (Throwable ignored) {
                // Keep safe fallback insets.
            }
        }

        float left = Math.min(insetLeft, width * 0.25f);
        float top = Math.min(insetTop, height * 0.25f);
        float right = Math.max(left + 1f, width - Math.min(insetRight, width * 0.25f));
        float bottom = Math.max(top + 1f, height - Math.min(insetBottom, height * 0.25f));
        return new RectF(left, top, right, bottom);
    }

    private static Rect computeWidgetBoundsInOverlay(View widget) {
        int prefW;
        int prefH;
        if (widget instanceof RamblerFloatingVoiceToolbarView toolbar) {
            int[] pref = new int[2];
            toolbar.computePreferredSizePx(pref);
            prefW = pref[0];
            prefH = pref[1];
        } else if (widget instanceof OrbEdgeHandleView handle) {
            prefW = handle.getPreferredWidthPx();
            prefH = handle.getPreferredHeightPx();
        } else {
            prefW = widget.getMeasuredWidth();
            prefH = widget.getMeasuredHeight();
        }
        boolean layoutPending = widget.isLayoutRequested();
        int w = (!layoutPending && widget.getWidth() > 0) ? widget.getWidth() : prefW;
        int h = (!layoutPending && widget.getHeight() > 0) ? widget.getHeight() : prefH;

        int tx = Math.round(widget.getTranslationX());
        int ty = Math.round(widget.getTranslationY());
        int childLeft;
        int childTop;
        ViewGroup.LayoutParams rawLp = widget.getLayoutParams();
        if (rawLp instanceof ViewGroup.MarginLayoutParams mlp) {
            childLeft = mlp.leftMargin;
            childTop = mlp.topMargin;
        } else {
            childLeft = widget.getLeft();
            childTop = widget.getTop();
        }
        int left = childLeft + tx;
        int top = childTop + ty;
        return new Rect(left, top, left + w, top + h);
    }

    private static Rect computeWidgetBoundsInDecor(FrameLayout overlay, View widget) {
        Rect inOverlay = computeWidgetBoundsInOverlay(widget);
        inOverlay.offset(overlay.getLeft(), overlay.getTop());
        return inOverlay;
    }

    private static Rect computeChildBoundsInDecor(
            FrameLayout overlay, View child, boolean ignoreTranslation) {
        boolean layoutPending = child.isLayoutRequested();
        int w = (!layoutPending && child.getWidth() > 0) ? child.getWidth() : child.getMeasuredWidth();
        int h = (!layoutPending && child.getHeight() > 0) ? child.getHeight() : child.getMeasuredHeight();
        ViewGroup.LayoutParams rawLp = child.getLayoutParams();
        if (w <= 0 && rawLp != null && rawLp.width > 0) {
            w = rawLp.width;
        }
        if (h <= 0 && rawLp != null && rawLp.height > 0) {
            h = rawLp.height;
        }
        if (w <= 0 || h <= 0) {
            return new Rect();
        }
        int left = overlay.getLeft();
        int top = overlay.getTop();
        if (rawLp instanceof ViewGroup.MarginLayoutParams mlp
                && (layoutPending || (child.getLeft() == 0 && child.getTop() == 0
                        && (mlp.leftMargin != 0 || mlp.topMargin != 0)))) {
            left += mlp.leftMargin;
            top += mlp.topMargin;
        } else {
            left += child.getLeft();
            top += child.getTop();
        }
        if (!ignoreTranslation) {
            left += Math.round(child.getTranslationX());
            top += Math.round(child.getTranslationY());
        }
        return new Rect(left, top, left + w, top + h);
    }

    private static Rect expandAndClampRect(Rect raw, int padPx, int maxW, int maxH) {
        if (raw == null || raw.isEmpty()) {
            return new Rect();
        }
        int l = Math.max(0, raw.left - padPx);
        int t = Math.max(0, raw.top - padPx);
        int r = Math.min(maxW, raw.right + padPx);
        int b = Math.min(maxH, raw.bottom + padPx);
        if (r <= l || b <= t) {
            return new Rect();
        }
        return new Rect(l, t, r, b);
    }

    private static void unionVisibleChildIntoInsets(
            FrameLayout overlay,
            View child,
            int padPx,
            int decorWidth,
            int decorHeight,
            Region touchableRegion,
            Rect unionEnvelope,
            boolean ignoreTranslation) {
        if (child == null || child.getVisibility() != View.VISIBLE) {
            return;
        }
        Rect childRect = computeChildBoundsInDecor(overlay, child, ignoreTranslation);
        Rect expanded = expandAndClampRect(childRect, padPx, decorWidth, decorHeight);
        if (expanded.isEmpty()) {
            return;
        }
        if (touchableRegion != null) {
            touchableRegion.op(expanded, Region.Op.UNION);
        }
        LAST_TOUCHABLE_RECTS.add(new Rect(expanded));
        unionEnvelope.union(expanded);
    }

    private static boolean readReduceMotion(Context context) {
        if (context == null) {
            return false;
        }
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f);
            return scale <= 0.01f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static FrameLayout.LayoutParams ensureWidgetLayoutParams(View widget) {
        ViewGroup.LayoutParams existing = widget.getLayoutParams();
        if (existing instanceof FrameLayout.LayoutParams flp) {
            flp.gravity = Gravity.TOP | Gravity.LEFT;
            return flp;
        }
        FrameLayout.LayoutParams created = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        created.gravity = Gravity.TOP | Gravity.LEFT;
        return created;
    }

    private static View findFloatingOverlay(ViewGroup decorView) {
        int count = decorView.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = decorView.getChildAt(i);
            if (child != null && FLOATING_OVERLAY_TAG.equals(child.getTag())) {
                return child;
            }
        }
        return null;
    }

    private static View resolveDecorView(InputMethodService service, View fallbackView) {
        if (service != null) {
            try {
                Dialog dialog = service.getWindow();
                Window window = dialog != null ? dialog.getWindow() : null;
                if (window != null && window.getDecorView() != null) {
                    return window.getDecorView();
                }
            } catch (Throwable ignored) {
                // Fall back to view root.
            }
        }
        return fallbackView != null ? fallbackView.getRootView() : null;
    }

    private static void requestInsetsRelayout(InputMethodService service, View view) {
        try {
            if (view != null) {
                view.requestLayout();
                ViewParent parent = view.getParent();
                if (parent instanceof View pv) {
                    pv.requestLayout();
                }
            }
            View decor = resolveDecorView(service, view);
            if (decor != null) {
                decor.requestLayout();
            }
        } catch (Throwable ignored) {
            // Safe layout trigger.
        }
    }

    private static boolean isDarkMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int dpToPx(Context context, float dp) {
        if (context == null || context.getResources() == null) {
            return Math.round(dp * 2f);
        }
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
    }

    private static void runOnMain(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            MAIN_HANDLER.post(action);
        }
    }

    private static void logWarningSafely(String message, Throwable err) {
        try {
            Log.w(TAG, message, err);
        } catch (Throwable ignored) {
            // Never disrupt Gboard.
        }
    }

    /**
     * Sleek 36dp circular satellite backspace chip docked beside the shrunk Circular Orb.
     * Supports single tap (+ light haptic) and press-and-hold rapid delete (340ms initial, 60ms repeat)
     * with zero per-frame allocations in {@link #onDraw(Canvas)}.
     */
    static final class OrbBackspaceChipView extends View {
        interface Listener {
            void onDeleteOne();

            void onInteractionStart();

            void onInteractionEnd();
        }

        private final float density;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path iconPath = new Path();

        private RamblerKeyboardThemeSampler.KeyboardPalette palette;
        private Listener listener;
        private boolean touchActive = false;
        private boolean pressed = false;
        private boolean didRepeat = false;

        private final Runnable repeatRunnable = new Runnable() {
            @Override
            public void run() {
                if (!touchActive || !pressed) {
                    return;
                }
                didRepeat = true;
                Listener current = listener;
                if (current != null) {
                    current.onDeleteOne();
                }
                handler.postDelayed(this, BACKSPACE_CHIP_REPEAT_INTERVAL_MS);
            }
        };

        OrbBackspaceChipView(Context context) {
            super(context);
            float d = (context != null && context.getResources() != null)
                    ? context.getResources().getDisplayMetrics().density
                    : 2.0f;
            this.density = d > 0f ? d : 2.0f;
            this.palette = RamblerKeyboardThemeSampler.fallbackPalette(context, null);

            shadowPaint.setStyle(Paint.Style.FILL);
            surfacePaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dp(1.0f));
            iconStrokePaint.setStyle(Paint.Style.STROKE);
            iconStrokePaint.setStrokeCap(Paint.Cap.ROUND);
            iconStrokePaint.setStrokeJoin(Paint.Join.ROUND);

            setClickable(true);
            setFocusable(true);
            setContentDescription("Delete character");
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette next) {
            this.palette = next != null
                    ? next
                    : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null);
            invalidate();
        }

        RamblerKeyboardThemeSampler.KeyboardPalette getKeyboardPaletteForTesting() {
            return palette;
        }

        int getPreferredSizePx() {
            return Math.round(dp(BACKSPACE_CHIP_DIAMETER_DP + BACKSPACE_CHIP_SHADOW_PAD_DP * 2f));
        }

        boolean isTouchActive() {
            return touchActive;
        }

        void cancelInteractions() {
            handler.removeCallbacks(repeatRunnable);
            touchActive = false;
            pressed = false;
            didRepeat = false;
            invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int size = getPreferredSizePx();
            setMeasuredDimension(
                    resolveSize(size, widthMeasureSpec),
                    resolveSize(size, heightMeasureSpec));
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            cancelInteractions();
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event == null) {
                return false;
            }
            int action = event.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    handler.removeCallbacks(repeatRunnable);
                    touchActive = true;
                    pressed = true;
                    didRepeat = false;
                    try {
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    } catch (Throwable ignored) {
                        // Haptics optional.
                    }
                    if (listener != null) {
                        listener.onInteractionStart();
                    }
                    handler.postDelayed(repeatRunnable, BACKSPACE_CHIP_INITIAL_DELAY_MS);
                    invalidate();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!touchActive) {
                        return false;
                    }
                    float cx = getWidth() * 0.5f;
                    float cy = getHeight() * 0.5f;
                    float maxDist = Math.max(dp(26f), getWidth() * 0.85f);
                    float dx = event.getX() - cx;
                    float dy = event.getY() - cy;
                    if (dx * dx + dy * dy > maxDist * maxDist) {
                        handler.removeCallbacks(repeatRunnable);
                        if (pressed) {
                            pressed = false;
                            invalidate();
                        }
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!touchActive) {
                        return false;
                    }
                    handler.removeCallbacks(repeatRunnable);
                    boolean shouldTap = pressed && !didRepeat;
                    touchActive = false;
                    pressed = false;
                    didRepeat = false;
                    invalidate();
                    if (shouldTap) {
                        performClick();
                        if (listener != null) {
                            listener.onDeleteOne();
                        }
                    }
                    if (listener != null) {
                        listener.onInteractionEnd();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    if (!touchActive) {
                        return false;
                    }
                    cancelInteractions();
                    if (listener != null) {
                        listener.onInteractionEnd();
                    }
                    return true;
                default:
                    return touchActive;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 4 || h <= 4) {
                return;
            }
            RamblerKeyboardThemeSampler.KeyboardPalette p = palette != null
                    ? palette
                    : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null);

            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float r = Math.min(dp(BACKSPACE_CHIP_DIAMETER_DP * 0.5f), Math.min(w, h) * 0.5f - dp(1.5f));
            if (r <= 2f) {
                return;
            }

            // Soft elevation drop shadow
            shadowPaint.setColor(p.dark ? 0x52000000 : 0x24000000);
            canvas.drawCircle(cx, cy + dp(1.6f), r + dp(0.6f), shadowPaint);

            // Surface circle
            int fill = pressed ? blendChipColor(p.surface, p.accent, 0.24f) : p.surface;
            surfacePaint.setColor(fill);
            canvas.drawCircle(cx, cy, r, surfacePaint);

            // Subtle hairline border
            borderPaint.setColor(p.border);
            canvas.drawCircle(cx, cy, r, borderPaint);

            // Crisp vector backspace icon
            float iconSize = dp(7.6f);
            iconStrokePaint.setColor(p.foreground);
            iconStrokePaint.setStrokeWidth(dp(1.5f));

            float left = cx - iconSize * 0.92f;
            float midLeft = cx - iconSize * 0.38f;
            float right = cx + iconSize * 0.88f;
            float top = cy - iconSize * 0.62f;
            float bot = cy + iconSize * 0.62f;

            iconPath.reset();
            iconPath.moveTo(midLeft, top);
            iconPath.lineTo(right, top);
            iconPath.lineTo(right, bot);
            iconPath.lineTo(midLeft, bot);
            iconPath.lineTo(left, cy);
            iconPath.close();
            canvas.drawPath(iconPath, iconStrokePaint);

            float xCx = cx + iconSize * 0.22f;
            float xr = iconSize * 0.25f;
            canvas.drawLine(xCx - xr, cy - xr, xCx + xr, cy + xr, iconStrokePaint);
            canvas.drawLine(xCx + xr, cy - xr, xCx - xr, cy + xr, iconStrokePaint);
        }

        private float dp(float value) {
            return value * density;
        }

        private static int blendChipColor(int base, int overlay, float ratio) {
            float t = Math.max(0f, Math.min(1f, ratio));
            int a = Color.alpha(base);
            int r = Math.round(Color.red(base) * (1f - t) + Color.red(overlay) * t);
            int g = Math.round(Color.green(base) * (1f - t) + Color.green(overlay) * t);
            int b = Math.round(Color.blue(base) * (1f - t) + Color.blue(overlay) * t);
            return Color.argb(a, r, g, b);
        }
    }

    /**
     * Sleek 36dp circular satellite Send / Search / Enter chip paired below {@link OrbBackspaceChipView}
     * so users can submit dictated messages or searches in 1 tap without opening the full keyboard.
     */
    static final class OrbSendChipView extends View {
        interface Listener {
            void onInteractionStart();

            void onInteractionCancelled();

            void onSendTapped();
        }

        private final float density;
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path iconPath = new Path();

        private RamblerKeyboardThemeSampler.KeyboardPalette palette;
        private Listener listener;
        private int currentImeAction = EditorInfo.IME_ACTION_NONE;
        private boolean touchActive = false;
        private boolean pressed = false;

        OrbSendChipView(Context context) {
            super(context);
            float d = (context != null && context.getResources() != null)
                    ? context.getResources().getDisplayMetrics().density
                    : 2.0f;
            this.density = d > 0f ? d : 2.0f;
            this.palette = RamblerKeyboardThemeSampler.fallbackPalette(context, null);

            shadowPaint.setStyle(Paint.Style.FILL);
            surfacePaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dp(1.0f));
            iconStrokePaint.setStyle(Paint.Style.STROKE);
            iconStrokePaint.setStrokeCap(Paint.Cap.ROUND);
            iconStrokePaint.setStrokeJoin(Paint.Join.ROUND);
            iconFillPaint.setStyle(Paint.Style.FILL);

            setClickable(true);
            setFocusable(true);
            setContentDescription("Enter");
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette next) {
            this.palette = next != null
                    ? next
                    : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null);
            invalidate();
        }

        void setCurrentImeAction(int imeAction) {
            if (this.currentImeAction != imeAction) {
                this.currentImeAction = imeAction;
                invalidate();
            }
        }

        int getCurrentImeActionForTesting() {
            return currentImeAction;
        }

        int getPreferredSizePx() {
            return Math.round(dp(BACKSPACE_CHIP_DIAMETER_DP + BACKSPACE_CHIP_SHADOW_PAD_DP * 2f));
        }

        void cancelInteractions() {
            touchActive = false;
            pressed = false;
            invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int size = getPreferredSizePx();
            setMeasuredDimension(
                    resolveSize(size, widthMeasureSpec),
                    resolveSize(size, heightMeasureSpec));
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            cancelInteractions();
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event == null) {
                return false;
            }
            int action = event.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    touchActive = true;
                    pressed = true;
                    try {
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    } catch (Throwable ignored) {
                        // Haptics optional.
                    }
                    if (listener != null) {
                        listener.onInteractionStart();
                    }
                    invalidate();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!touchActive) {
                        return false;
                    }
                    float cx = getWidth() * 0.5f;
                    float cy = getHeight() * 0.5f;
                    float maxDist = Math.max(dp(26f), getWidth() * 0.85f);
                    float dx = event.getX() - cx;
                    float dy = event.getY() - cy;
                    if (dx * dx + dy * dy > maxDist * maxDist && pressed) {
                        pressed = false;
                        invalidate();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!touchActive) {
                        return false;
                    }
                    boolean shouldTap = pressed;
                    touchActive = false;
                    pressed = false;
                    invalidate();
                    if (shouldTap) {
                        performClick();
                        if (listener != null) {
                            listener.onSendTapped();
                        }
                    } else if (listener != null) {
                        listener.onInteractionCancelled();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    if (!touchActive) {
                        return false;
                    }
                    cancelInteractions();
                    if (listener != null) {
                        listener.onInteractionCancelled();
                    }
                    return true;
                default:
                    return touchActive;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 4 || h <= 4) {
                return;
            }
            RamblerKeyboardThemeSampler.KeyboardPalette p = palette != null
                    ? palette
                    : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null);

            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float r = Math.min(dp(BACKSPACE_CHIP_DIAMETER_DP * 0.5f), Math.min(w, h) * 0.5f - dp(1.5f));
            if (r <= 2f) {
                return;
            }

            shadowPaint.setColor(p.dark ? 0x52000000 : 0x24000000);
            canvas.drawCircle(cx, cy + dp(1.6f), r + dp(0.6f), shadowPaint);

            int fill = pressed
                    ? OrbBackspaceChipView.blendChipColor(p.accent, p.surface, 0.20f)
                    : p.accent;
            surfacePaint.setColor(fill);
            canvas.drawCircle(cx, cy, r, surfacePaint);

            borderPaint.setColor(p.border);
            canvas.drawCircle(cx, cy, r, borderPaint);

            float iconSize = dp(7.6f);
            int fg = p.onAccent;
            iconStrokePaint.setColor(fg);
            iconStrokePaint.setStrokeWidth(dp(1.65f));
            iconFillPaint.setColor(fg);

            if (currentImeAction == EditorInfo.IME_ACTION_SEARCH) {
                float gr = iconSize * 0.48f;
                float gx = cx - iconSize * 0.14f;
                float gy = cy - iconSize * 0.14f;
                canvas.drawCircle(gx, gy, gr, iconStrokePaint);
                canvas.drawLine(
                        gx + gr * 0.72f, gy + gr * 0.72f,
                        cx + iconSize * 0.72f, cy + iconSize * 0.72f,
                        iconStrokePaint);
                return;
            }

            // Crisp Enter return arrow (matches toolbar Enter button; never mislabeled as Send)
            float right = cx + iconSize * 0.62f;
            float left = cx - iconSize * 0.62f;
            float top = cy - iconSize * 0.46f;
            float midY = cy + iconSize * 0.16f;
            float head = iconSize * 0.32f;

            iconPath.reset();
            iconPath.moveTo(right, top);
            iconPath.lineTo(right, midY);
            iconPath.lineTo(left, midY);
            canvas.drawPath(iconPath, iconStrokePaint);

            iconPath.reset();
            iconPath.moveTo(left + head, midY - head);
            iconPath.lineTo(left, midY);
            iconPath.lineTo(left + head, midY + head);
            canvas.drawPath(iconPath, iconStrokePaint);
        }

        private float dp(float value) {
            return value * density;
        }
    }

    private static OrbEdgeHandleView createEdgeHandle(
            final Context uiCtx,
            RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        final OrbEdgeHandleView handle = new OrbEdgeHandleView(uiCtx);
        handle.applyKeyboardPalette(palette);
        handle.setVisibility(View.GONE);
        handle.setListener(new OrbEdgeHandleView.Listener() {
            @Override
            public void onInteractionStart() {
                wakeOrbFromIdleDimOnMain(handle.getContext());
            }

            @Override
            public void onUndockRequested(int centerYPx) {
                undockFromEdgeOnMain(handle.getContext(), centerYPx);
            }

            @Override
            public void onVerticalRepositioned(int finalTopPx, int centerYPx) {
                FrameLayout overlay = overlayContainerRef.get();
                View decor = resolveDecorView(activeService.get(), overlay);
                RectF safe = computeSafeBounds(handle.getContext(), decor);
                int minTop = Math.round(safe.top);
                int maxTop = Math.max(minTop, Math.round(safe.bottom) - handle.getPreferredHeightPx());
                int clampedTop = clampInt(finalTopPx, minTop, maxTop);
                FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(handle);
                lp.topMargin = clampedTop;
                handle.setLayoutParams(lp);
                handle.setTranslationY(0f);
                if (safe.height() > 1f) {
                    float cY = clampedTop + handle.getPreferredHeightPx() * 0.5f;
                    edgeDockedCenterYFrac = Math.max(0f, Math.min(1f, (cY - safe.top) / safe.height()));
                }
                handle.refreshSystemGestureExclusion();
                wakeOrbFromIdleDimOnMain(handle.getContext());
                requestInsetsRelayout(activeService.get(), overlay);
            }
        });
        return handle;
    }

    /**
     * Sleek side-edge docked handle tab (Samsung Edge Panel / Game Turbo style) that hugs
     * either the left or right screen bezel when the user pushes or flicks the Orb or Floating
     * Voice Toolbar into the screen edge. Supports tap/swipe-inward to reopen, vertical drag
     * along the bezel, color-coded {@code EN}/{@code বাংলা}/{@code MIX} accent indicator, and
     * API 29+ {@code setSystemGestureExclusionRects} so Android Back swipe does not hijack it.
     */
    static final class OrbEdgeHandleView extends View {
        static final float HANDLE_TOUCH_WIDTH_DP = 28f;
        static final float HANDLE_TOUCH_HEIGHT_DP = 76f;
        static final float HANDLE_VISUAL_WIDTH_DP = 14f;
        static final float HANDLE_VISUAL_HEIGHT_DP = 62f;
        private static final float INWARD_SWIPE_DP = 18f;

        interface Listener {
            void onInteractionStart();

            void onUndockRequested(int centerYPx);

            void onVerticalRepositioned(int finalTopPx, int centerYPx);
        }

        private final float density;
        private final int touchSlop;
        private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chevronPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path pillPath = new Path();
        private final Path chevronPath = new Path();
        private final RectF pillRect = new RectF();
        private final RectF dragBounds = new RectF();
        private final float[] cornerRadii = new float[8];

        private RamblerKeyboardThemeSampler.KeyboardPalette palette;
        private String activeLanguageBadge = "EN";
        private int side = EDGE_DOCK_RIGHT;
        private Listener listener;

        private boolean touchActive = false;
        private boolean pressed = false;
        private boolean draggingVertically = false;
        private boolean swipedInward = false;
        private float downRawX = 0f;
        private float downRawY = 0f;
        private int startTopMargin = 0;

        OrbEdgeHandleView(Context context) {
            super(context);
            float d = (context != null && context.getResources() != null)
                    ? context.getResources().getDisplayMetrics().density
                    : 2.0f;
            this.density = d > 0f ? d : 2.0f;
            int slop = Math.round(8f * this.density);
            if (context != null) {
                try {
                    slop = ViewConfiguration.get(context).getScaledTouchSlop();
                } catch (Throwable ignored) {
                    // Use fallback slop.
                }
            }
            this.touchSlop = Math.max(4, slop);
            this.palette = RamblerKeyboardThemeSampler.fallbackPalette(context, null);

            shadowPaint.setStyle(Paint.Style.FILL);
            surfacePaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dp(1.0f));
            accentPaint.setStyle(Paint.Style.FILL);
            chevronPaint.setStyle(Paint.Style.STROKE);
            chevronPaint.setStrokeCap(Paint.Cap.ROUND);
            chevronPaint.setStrokeJoin(Paint.Join.ROUND);
            chevronPaint.setStrokeWidth(dp(1.45f));

            setClickable(true);
            setFocusable(true);
            setContentDescription("Rambler docked handle. Tap or swipe in to open.");
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        void setSide(int side) {
            int next = (side == EDGE_DOCK_LEFT) ? EDGE_DOCK_LEFT : EDGE_DOCK_RIGHT;
            if (this.side != next) {
                this.side = next;
                invalidate();
            }
        }

        int getSide() {
            return side;
        }

        void setActiveLanguageBadge(String badge) {
            String next = badge == null ? "EN" : badge.trim();
            if (!next.equals(this.activeLanguageBadge)) {
                this.activeLanguageBadge = next;
                invalidate();
            }
        }

        void setDragBounds(RectF bounds) {
            if (bounds != null) {
                dragBounds.set(bounds);
            } else {
                dragBounds.setEmpty();
            }
        }

        void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette next) {
            this.palette = next != null
                    ? next
                    : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null);
            invalidate();
        }

        boolean isTouchActive() {
            return touchActive;
        }

        int getPreferredWidthPx() {
            return Math.round(dp(HANDLE_TOUCH_WIDTH_DP));
        }

        int getPreferredHeightPx() {
            return Math.round(dp(HANDLE_TOUCH_HEIGHT_DP));
        }

        void cancelInteractions() {
            touchActive = false;
            pressed = false;
            draggingVertically = false;
            swipedInward = false;
            setTranslationY(0f);
            invalidate();
        }

        void refreshSystemGestureExclusion() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                int w = getWidth() > 0 ? getWidth() : getPreferredWidthPx();
                int h = getHeight() > 0 ? getHeight() : getPreferredHeightPx();
                if (getVisibility() == View.VISIBLE && w > 0 && h > 0) {
                    Api29GestureExclusionHelper.setExclusionRect(this, new Rect(0, 0, w, h));
                } else {
                    Api29GestureExclusionHelper.clearExclusion(this);
                }
            }
        }

        void clearSystemGestureExclusion() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Api29GestureExclusionHelper.clearExclusion(this);
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(
                    resolveSize(getPreferredWidthPx(), widthMeasureSpec),
                    resolveSize(getPreferredHeightPx(), heightMeasureSpec));
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            super.onLayout(changed, left, top, right, bottom);
            if (getVisibility() == View.VISIBLE) {
                refreshSystemGestureExclusion();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            cancelInteractions();
            clearSystemGestureExclusion();
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event == null) {
                return false;
            }
            int action = event.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    touchActive = true;
                    pressed = true;
                    draggingVertically = false;
                    swipedInward = false;
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    startTopMargin = currentTopMargin();
                    if (listener != null) {
                        listener.onInteractionStart();
                    }
                    invalidate();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!touchActive) {
                        return false;
                    }
                    float dx = event.getRawX() - downRawX;
                    float dy = event.getRawY() - downRawY;
                    float inwardPx = dp(INWARD_SWIPE_DP);
                    boolean pulledInward = (side == EDGE_DOCK_LEFT && dx >= inwardPx)
                            || (side == EDGE_DOCK_RIGHT && dx <= -inwardPx);
                    if (!draggingVertically && pulledInward && Math.abs(dx) >= Math.abs(dy) * 1.15f) {
                        touchActive = false;
                        pressed = false;
                        swipedInward = true;
                        setTranslationY(0f);
                        invalidate();
                        fireTapHaptic();
                        if (listener != null) {
                            listener.onUndockRequested(startTopMargin + getPreferredHeightPx() / 2);
                        }
                        return true;
                    }
                    if (!draggingVertically
                            && Math.abs(dy) >= touchSlop
                            && Math.abs(dy) > Math.abs(dx)) {
                        draggingVertically = true;
                    }
                    if (draggingVertically) {
                        int effH = getHeight() > 0 ? getHeight() : getPreferredHeightPx();
                        float targetTop = startTopMargin + dy;
                        if (!dragBounds.isEmpty()) {
                            float maxTop = Math.max(dragBounds.top, dragBounds.bottom - effH);
                            targetTop = Math.max(dragBounds.top, Math.min(maxTop, targetTop));
                        }
                        setTranslationY(targetTop - startTopMargin);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!touchActive) {
                        return false;
                    }
                    boolean wasDrag = draggingVertically;
                    boolean wasSwiped = swipedInward;
                    int finalTop = Math.round(startTopMargin + getTranslationY());
                    touchActive = false;
                    pressed = false;
                    draggingVertically = false;
                    swipedInward = false;
                    invalidate();
                    if (wasDrag) {
                        if (listener != null) {
                            listener.onVerticalRepositioned(
                                    finalTop, finalTop + getPreferredHeightPx() / 2);
                        }
                    } else if (!wasSwiped) {
                        performClick();
                        fireTapHaptic();
                        if (listener != null) {
                            listener.onUndockRequested(startTopMargin + getPreferredHeightPx() / 2);
                        }
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    if (!touchActive) {
                        return false;
                    }
                    cancelInteractions();
                    return true;
                default:
                    return touchActive;
            }
        }

        private int currentTopMargin() {
            ViewGroup.LayoutParams lp = getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams mlp) {
                return mlp.topMargin;
            }
            return getTop();
        }

        private void fireTapHaptic() {
            try {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            } catch (Throwable ignored) {
                // Haptics optional.
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 4 || h <= 4) {
                return;
            }
            RamblerKeyboardThemeSampler.KeyboardPalette p = palette != null
                    ? palette
                    : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null);

            float visW = Math.min(dp(HANDLE_VISUAL_WIDTH_DP), w - dp(2f));
            float visH = Math.min(dp(HANDLE_VISUAL_HEIGHT_DP), h - dp(4f));
            float top = (h - visH) * 0.5f;
            float bottom = top + visH;
            float left = (side == EDGE_DOCK_LEFT) ? 0f : (w - visW);
            float right = left + visW;
            float rad = dp(11f);

            if (side == EDGE_DOCK_LEFT) {
                cornerRadii[0] = 0f;
                cornerRadii[1] = 0f;
                cornerRadii[2] = rad;
                cornerRadii[3] = rad;
                cornerRadii[4] = rad;
                cornerRadii[5] = rad;
                cornerRadii[6] = 0f;
                cornerRadii[7] = 0f;
            } else {
                cornerRadii[0] = rad;
                cornerRadii[1] = rad;
                cornerRadii[2] = 0f;
                cornerRadii[3] = 0f;
                cornerRadii[4] = 0f;
                cornerRadii[5] = 0f;
                cornerRadii[6] = rad;
                cornerRadii[7] = rad;
            }

            // Soft bezel shadow
            pillRect.set(
                    left + (side == EDGE_DOCK_LEFT ? 0f : -dp(1.2f)),
                    top + dp(1.2f),
                    right + (side == EDGE_DOCK_LEFT ? dp(1.2f) : 0f),
                    bottom + dp(1.6f));
            pillPath.reset();
            pillPath.addRoundRect(pillRect, cornerRadii, Path.Direction.CW);
            shadowPaint.setColor(p.dark ? 0x55000000 : 0x26000000);
            canvas.drawPath(pillPath, shadowPaint);

            // Surface tab pill
            pillRect.set(left, top, right, bottom);
            pillPath.reset();
            pillPath.addRoundRect(pillRect, cornerRadii, Path.Direction.CW);
            int baseFill = pressed
                    ? OrbBackspaceChipView.blendChipColor(p.surface, p.accent, 0.24f)
                    : p.surface;
            surfacePaint.setColor((baseFill & 0x00FFFFFF) | (0xE6 << 24));
            canvas.drawPath(pillPath, surfacePaint);

            borderPaint.setColor(p.border);
            canvas.drawPath(pillPath, borderPaint);

            // Color-coded language mode bar (amber MIX / emerald বাংলা / theme accent EN)
            int modeTint = RamblerFloatingVoiceToolbarView.resolveLanguageModeTint(activeLanguageBadge);
            int barColor = modeTint != 0 ? modeTint : p.accent;
            accentPaint.setColor(barColor);
            float barW = dp(3.0f);
            float barH = visH * 0.44f;
            float barCx = (side == EDGE_DOCK_LEFT) ? (left + visW * 0.36f) : (right - visW * 0.36f);
            float barCy = (top + bottom) * 0.5f;
            canvas.drawRoundRect(
                    barCx - barW * 0.5f,
                    barCy - barH * 0.5f,
                    barCx + barW * 0.5f,
                    barCy + barH * 0.5f,
                    barW * 0.5f,
                    barW * 0.5f,
                    accentPaint);

            // Subtle inward pull chevron
            chevronPaint.setColor((p.foreground & 0x00FFFFFF) | (0xAA << 24));
            float chevCx = (side == EDGE_DOCK_LEFT) ? (left + visW * 0.72f) : (right - visW * 0.72f);
            float chevHalfH = dp(4.2f);
            float chevHalfW = dp(2.2f);
            chevronPath.reset();
            if (side == EDGE_DOCK_LEFT) {
                chevronPath.moveTo(chevCx - chevHalfW, barCy - chevHalfH);
                chevronPath.lineTo(chevCx + chevHalfW, barCy);
                chevronPath.lineTo(chevCx - chevHalfW, barCy + chevHalfH);
            } else {
                chevronPath.moveTo(chevCx + chevHalfW, barCy - chevHalfH);
                chevronPath.lineTo(chevCx - chevHalfW, barCy);
                chevronPath.lineTo(chevCx + chevHalfW, barCy + chevHalfH);
            }
            canvas.drawPath(chevronPath, chevronPaint);
        }

        private float dp(float value) {
            return value * density;
        }
    }

    @android.annotation.TargetApi(Build.VERSION_CODES.Q)
    private static final class Api29GestureExclusionHelper {
        private Api29GestureExclusionHelper() {
        }

        static void setExclusionRect(View view, Rect rect) {
            if (view == null || rect == null) {
                return;
            }
            try {
                view.setSystemGestureExclusionRects(Collections.singletonList(rect));
            } catch (Throwable ignored) {
                // Safe fallback on OEM ROMs that restrict gesture exclusion.
            }
        }

        static void clearExclusion(View view) {
            if (view == null) {
                return;
            }
            try {
                view.setSystemGestureExclusionRects(Collections.emptyList());
            } catch (Throwable ignored) {
                // Safe fallback.
            }
        }
    }

    @android.annotation.TargetApi(Build.VERSION_CODES.R)
    private static final class Api30InsetsHelper {
        private Api30InsetsHelper() {
        }

        static int[] readSystemAndCutoutInsets(WindowInsets wi) {
            android.graphics.Insets sys = wi.getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return new int[] {sys.left, sys.top, sys.right, sys.bottom};
        }
    }
}
