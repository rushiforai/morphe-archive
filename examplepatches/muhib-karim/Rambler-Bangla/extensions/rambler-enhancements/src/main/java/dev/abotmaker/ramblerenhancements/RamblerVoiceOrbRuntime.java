package dev.abotmaker.ramblerenhancements;

import android.annotation.TargetApi;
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
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.DisplayMetrics;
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
import java.util.ArrayList;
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
    static final String ACTION_IME_LANGUAGE_SETTINGS =
            "android.view.inputmethod.action.IME_LANGUAGE_SETTINGS";
    static final String GBOARD_SETTINGS_ACTIVITY =
            "com.google.android.apps.inputmethod.latin.preference.SettingsActivity";

    private static final int MAX_CONSECUTIVE_PRE_DRAW_CANCELS = 3, WING_LEFT = 0, WING_RIGHT = 1;
    private static final int SLOT_AUTO_START = 0, SLOT_HINT_DISMISS = 1, SLOT_FEEDBACK_DISMISS = 2,
            SLOT_BS_AUTO_HIDE = 3, SLOT_POST_EDITOR_SYNC = 4, SLOT_POST_START_INPUT = 5,
            SLOT_POST_CONFIG = 6, SLOT_IDLE_DIM = 7;
    private static final long[] POST_LANG_SWITCH_PASS_DELAYS_MS = {0L, 60L, 200L};
    private static final float TOUCHABLE_PADDING_DP = 4f;
    private static final long EDITOR_TAP_DEBOUNCE_MS = 120L;

    private static final class WingState {
        volatile boolean hiding, blooming;
        int animGen;
        void reset(boolean bumpGen) {
            animGen = bumpGen ? animGen + 1 : 0;
            hiding = false;
            blooming = false;
        }
    }

    private static final class NativeAccessoryBridge {
        final ClassLoader loader;
        final String className, isMethodName, endMethodName;
        final Method isRamblerMethod, endRamblerMethod;
        NativeAccessoryBridge(ClassLoader loader, String className, String isMethodName,
                String endMethodName, Method isRamblerMethod, Method endRamblerMethod) {
            this.loader = loader; this.className = className;
            this.isMethodName = isMethodName; this.endMethodName = endMethodName;
            this.isRamblerMethod = isRamblerMethod; this.endRamblerMethod = endRamblerMethod;
        }
        boolean matches(ClassLoader l, String cn, String im, String em) {
            return loader == l && className.equals(cn) && isMethodName.equals(im) && endMethodName.equals(em);
        }
    }

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Rect LAST_TOUCHABLE_BOUNDS = new Rect();
    private static final ArrayList<Rect> LAST_TOUCHABLE_RECTS = new ArrayList<>(4);
    private static final Runnable[] PENDING_SLOTS = new Runnable[8];
    private static final ArrayList<Runnable> PENDING_LANG_SWITCH_RUNNABLES = new ArrayList<>(3);
    private static final WingState[] WINGS = {new WingState(), new WingState()};

    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static volatile boolean floatingModeActive, shrunkOrbMode, radialWheelOpen, orbDragging,
            backspaceChipAutoActive, lastDictationCommittedInEditor;
    private static volatile int lastKnownSelStart = -1, lastKnownSelEnd = -1,
            edgeDockedSide = EDGE_DOCK_NONE, activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE, latestSpeechLevel;
    private static volatile long lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
    private static volatile float edgeDockedCenterYFrac = -1f;
    private static volatile RamblerKeyboardThemeSampler.KeyboardPalette activeKeyboardPalette;
    private static volatile NativeAccessoryBridge cachedAccessoryBridge;

    private static WeakReference<View> hiddenGboardInputView = new WeakReference<>(null);
    private static WeakReference<FrameLayout> overlayContainerRef = new WeakReference<>(null);
    private static WeakReference<RamblerFloatingVoiceToolbarView> toolbarViewRef = new WeakReference<>(null);
    private static WeakReference<RamblerRadialWheelView> radialWheelRef = new WeakReference<>(null);
    private static WeakReference<OrbBackspaceChipView> backspaceChipRef = new WeakReference<>(null);
    private static WeakReference<OrbSendChipView> sendChipRef = new WeakReference<>(null);
    private static WeakReference<OrbEdgeHandleView> edgeHandleRef = new WeakReference<>(null);
    private static WeakReference<TextView> hintPillRef = new WeakReference<>(null);
    private static WeakReference<TextView> feedbackPillRef = new WeakReference<>(null);
    private static WeakReference<View> observedDecorRef = new WeakReference<>(null);
    private static View.OnLayoutChangeListener decorLayoutListener;
    private static WeakReference<View> guardedDecorRef = new WeakReference<>(null);
    private static WeakReference<ViewTreeObserver> guardedVtoRef = new WeakReference<>(null);
    private static ViewTreeObserver.OnPreDrawListener inputViewGuardListener;
    private static int consecutivePreDrawCancels;

    interface ActivityLaunchHook { boolean launch(Context context, Intent intent); }
    private static volatile ActivityLaunchHook testActivityLaunchHook;

    private RamblerVoiceOrbRuntime() {}

    static void setActivityLaunchHookForTesting(ActivityLaunchHook hook) { testActivityLaunchHook = hook; }

    /** Clears all static runtime state between unit tests. */
    public static void resetForTesting() {
        cancelAllPendingRunnables(); detachInputViewGuard(); detachDecorLayoutListener();
        activeService = new WeakReference<>(null);
        floatingModeActive = false; shrunkOrbMode = false; radialWheelOpen = false;
        orbDragging = false; backspaceChipAutoActive = false; clearEditorTracking();
        lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
        WINGS[WING_LEFT].reset(false); WINGS[WING_RIGHT].reset(false);
        edgeDockedSide = EDGE_DOCK_NONE; edgeDockedCenterYFrac = -1f; consecutivePreDrawCancels = 0;
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE; latestSpeechLevel = 0; activeKeyboardPalette = null;
        hiddenGboardInputView = new WeakReference<>(null); clearOverlayRefs();
        hintPillRef = new WeakReference<>(null); feedbackPillRef = new WeakReference<>(null);
        LAST_TOUCHABLE_BOUNDS.setEmpty(); LAST_TOUCHABLE_RECTS.clear();
        testActivityLaunchHook = null; cachedAccessoryBridge = null;
    }

    /** Returns the currently captured Gboard {@link InputMethodService}, or {@code null}. */
    public static InputMethodService getActiveInputMethodService() { return activeService.get(); }
    /** Bytecode hook queried by {@code DefaultRamblerUiManager.g()} and insets handling. */
    public static boolean isFloatingModeActive() { return floatingModeActive; }
    public static boolean isShrunkOrbMode() { return shrunkOrbMode; }
    public static boolean isRadialWheelOpen() { return radialWheelOpen; }
    public static boolean isEdgeDocked() { return floatingModeActive && edgeDockedSide != EDGE_DOCK_NONE; }
    public static int getEdgeDockedSide() { return floatingModeActive ? edgeDockedSide : EDGE_DOCK_NONE; }

    public static void dockToEdge(final int side) {
        if (side != EDGE_DOCK_LEFT && side != EDGE_DOCK_RIGHT) return;
        runOnMain(() -> {
            RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
            if (floatingModeActive && tb != null) dockToEdgeOnMain(tb.getContext(), side, computeWidgetBoundsInOverlay(tb).centerY());
        });
    }

    public static void undockFromEdge() { runOnMain(() -> undockEdgeIfDockedOnMain(null)); }
    public static int getActiveVoiceStage() { return activeVoiceStage; }
    public static int getLatestSpeechLevel() { return latestSpeechLevel; }
    static RamblerFloatingVoiceToolbarView getToolbarViewForTesting() { return toolbarViewRef.get(); }
    static RamblerRadialWheelView getRadialWheelViewForTesting() { return radialWheelRef.get(); }
    static FrameLayout getOverlayContainerForTesting() { return overlayContainerRef.get(); }
    static TextView getHintPillViewForTesting() { return hintPillRef.get(); }
    static TextView getFeedbackPillViewForTesting() { return feedbackPillRef.get(); }
    static View getBackspaceChipViewForTesting() { return backspaceChipRef.get(); }
    static View getSendChipViewForTesting() { return sendChipRef.get(); }
    static View getEdgeHandleViewForTesting() { return edgeHandleRef.get(); }
    static boolean triggerInputViewPreDrawGuardForTesting() {
        ViewTreeObserver.OnPreDrawListener listener = inputViewGuardListener;
        return listener == null || listener.onPreDraw();
    }
    static RamblerKeyboardThemeSampler.KeyboardPalette getActiveKeyboardPaletteForTesting() { return activeKeyboardPalette; }
    static Rect getLastTouchableBoundsForTesting() { return new Rect(LAST_TOUCHABLE_BOUNDS); }
    static List<Rect> getLastTouchableRectsForTesting() {
        ArrayList<Rect> copy = new ArrayList<>(LAST_TOUCHABLE_RECTS.size());
        for (int i = 0; i < LAST_TOUCHABLE_RECTS.size(); i++) copy.add(new Rect(LAST_TOUCHABLE_RECTS.get(i)));
        return copy;
    }

    /**
     * Shows a keyboard-theme-matched feedback pill right above/below the Orb or Toolbar
     * for {@code 2600 ms} (or {@code 4500 ms} with a tappable {@code " · Undo"} action when
     * {@code undoAction != null}). Marshals safely to the main thread.
     */
    public static void showCommandFeedbackPill(final String label, final Runnable undoAction) {
        showCommandFeedbackPill(label, undoAction != null ? "Undo" : null, undoAction);
    }

    public static void showCommandFeedbackPill(
            final String label, final String actionLabel, final Runnable action) {
        if (label == null || label.trim().isEmpty()) return;
        final String cleanLabel = label.trim();
        final String cleanAction = (action != null && actionLabel != null && !actionLabel.trim().isEmpty())
                ? actionLabel.trim() : null;
        runOnMain(() -> showCommandFeedbackPillOnMain(cleanLabel, cleanAction, action));
    }

    /**
     * Switches Gboard's active keyboard language by voice-command query:
     * {@code "bn"}/{@code "bangla"}, {@code "mixed"}, or {@code "en"}/{@code "english"}.
     */
    public static boolean switchLanguageByQuery(Context ctx, String query) {
        if (query == null || query.trim().isEmpty()) return false;
        Context effectiveCtx = ctx != null ? ctx : activeService.get();
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> enabled = RamblerVoiceOrbLanguageBridge.getEnabledLanguages(effectiveCtx);
        if (enabled.isEmpty()) return false;
        RamblerVoiceOrbLanguageBridge.LanguageOption match = matchLanguageOption(enabled, query);
        if (match == null || !RamblerVoiceOrbLanguageBridge.switchTo(effectiveCtx, match)) return false;
        final Context finalCtx = effectiveCtx;
        runOnMain(() -> {
            applyLanguageBadgeToViews(match.badge);
            if (floatingModeActive) {
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                Context uiCtx = toolbar != null ? toolbar.getContext() : finalCtx;
                wakeOrbFromIdleDimOnMain(uiCtx);
                enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(uiCtx);
                showLanguageSwitchFeedbackOnMain(match);
            }
        });
        return true;
    }

    /** Expands the shrunk Circular Orb back into the Full Floating Voice Toolbar on main thread. */
    public static void expandFromOrb() {
        runOnMain(() -> {
            if (!floatingModeActive) return;
            undockEdgeIfDockedOnMain(null);
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (shrunkOrbMode && toolbar != null && toolbar.isShrunk()) expandFromOrbOnMain(toolbar.getContext(), toolbar);
        });
    }

    /** Shrinks the Full Floating Voice Toolbar into the Circular Rambler+ Orb on main thread. */
    public static void shrinkToOrb() {
        runOnMain(() -> {
            if (!floatingModeActive) return;
            undockEdgeIfDockedOnMain(null);
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (!shrunkOrbMode && toolbar != null && !toolbar.isShrunk()) shrinkToOrbOnMain(toolbar.getContext(), toolbar);
        });
    }

    /** Toggles Floating Voice Toolbar mode on or off from the single quick-menu access point. */
    public static void toggleVoiceToolbarMode(Context context) {
        if (floatingModeActive) exitFloatingMode(); else enterFloatingMode(context);
    }

    /** Enters Floating Voice Toolbar / Circular Orb mode inside the IME window overlay. */
    public static void enterFloatingMode(final Context context) { runOnMain(() -> enterFloatingModeOnMain(context)); }
    /** Exits Floating Voice Toolbar mode and restores Gboard's full QWERTY keyboard &amp; insets. */
    public static void exitFloatingMode() { runOnMain(RamblerVoiceOrbRuntime::exitFloatingModeOnMain); }

    /**
     * Captures the live {@link InputMethodService} and enforces fail-safe keyboard restoration
     * whenever the user enters a password, PIN, OTP, numeric, phone, datetime, or incognito field.
     */
    public static void onInputViewStarted(Object receiver, final EditorInfo info) {
        try {
            RamblerBluetoothAudioRuntime.onInputViewStarted();
            captureActiveService(receiver);
            cancelSlot(SLOT_BS_AUTO_HIDE); cancelSlot(SLOT_POST_EDITOR_SYNC);
            backspaceChipAutoActive = false; lastDictationCommittedInEditor = false;
            lastKnownSelStart = info != null ? info.initialSelStart : -1;
            lastKnownSelEnd = info != null ? info.initialSelEnd : -1;
            lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
            notifyVoiceCommandEditorChangedSafely(info);
            if (!floatingModeActive) return;
            if (isSensitiveOrNumericEditor(info)) { exitFloatingMode(); return; }
            final Context ctx = receiver instanceof Context c ? c : activeService.get();
            runOnMain(() -> resumeFloatingOverlayOnMain(ctx, info));
            schedulePostStartInputPass(ctx, info);
        } catch (Throwable err) { logWarningSafely("onInputViewStarted failed", err); }
    }

    /** Bytecode hook invoked from {@code InputMethodService.onUpdateSelection}. */
    public static void onSelectionUpdated(Object receiver, final int newSelStart, final int newSelEnd) {
        if (!floatingModeActive) return;
        try {
            captureActiveService(receiver);
            lastKnownSelStart = newSelStart; lastKnownSelEnd = newSelEnd; lastDictationCommittedInEditor = false;
            if (isIdleShrunkOrbActive()) runOnMain(() -> onSelectionUpdatedOnMain(newSelStart, newSelEnd));
        } catch (Throwable err) { logWarningSafely("onSelectionUpdated failed", err); }
    }

    /** Bytecode hook invoked from {@code InputMethodService.onViewClicked(boolean)}. */
    public static void onEditorViewClicked(Object receiver, boolean focusChanged) { onEditorTapped(receiver); }
    /** Bytecode hook invoked from {@code InputMethodService.onShowInputRequested(int, boolean)}. */
    public static void onShowInputRequested(Object receiver, boolean configChange) { if (!configChange) onEditorTapped(receiver); }

    private static void onEditorTapped(Object receiver) {
        if (!floatingModeActive) return;
        try {
            captureActiveService(receiver);
            if (isIdleShrunkOrbActive()) runOnMain(RamblerVoiceOrbRuntime::onEditorTappedOnMain);
        } catch (Throwable err) { logWarningSafely("onEditorTapped failed", err); }
    }

    /** Stops animations, closes any open radial wheel, and resets dictation border when input ends. */
    public static void onInputViewFinished() { teardownInputSession(false); }
    /** Hides the floating overlay and stops all timers/animations when the IME window hides. */
    public static void onInputWindowHidden() { teardownInputSession(true); }

    private static void teardownInputSession(final boolean windowHidden) {
        try {
            RamblerBluetoothAudioRuntime.onInputViewClosed();
            notifyVoiceCommandEditorChangedSafely(null);
            cancelAllPendingRunnables();
            if (windowHidden) {
                detachInputViewGuard(); backspaceChipAutoActive = false;
                clearEditorTracking(); lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
            }
            activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE; latestSpeechLevel = 0;
            radialWheelOpen = false; orbDragging = false;
            runOnMain(() -> resetTransientOverlayViewsOnMain(windowHidden, false));
        } catch (Throwable err) {
            logWarningSafely(windowHidden ? "onInputWindowHidden failed" : "onInputViewFinished failed", err);
        }
    }

    private static void resetTransientOverlayViewsOnMain(boolean hideOverlay, boolean exiting) {
        if (hideOverlay || exiting) hideBackspaceChipOnMain();
        else {
            OrbBackspaceChipView chip = backspaceChipRef.get(); if (chip != null) chip.cancelInteractions();
            OrbSendChipView sendChip = sendChipRef.get(); if (sendChip != null) sendChip.cancelInteractions();
        }
        RamblerRadialWheelView wheel = radialWheelRef.get();
        if (wheel != null) wheel.cancelAndDismiss();
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (toolbar != null) {
            toolbar.animate().cancel(); toolbar.setAlpha(1.0f);
            toolbar.cancelTransientInteractions(); toolbar.resetVoiceBorder();
        }
        OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
        if (edgeHandle != null) {
            edgeHandle.animate().cancel(); edgeHandle.setAlpha(1.0f); edgeHandle.cancelInteractions();
            if (hideOverlay || exiting) edgeHandle.clearSystemGestureExclusion();
            if (exiting) edgeHandle.setVisibility(View.GONE);
        }
        dismissHintPillOnMain(); dismissFeedbackPillOnMain();
        if (hideOverlay || exiting) {
            FrameLayout overlay = overlayContainerRef.get();
            if (overlay != null) {
                overlay.setVisibility(View.GONE);
                if (exiting && overlay.getParent() instanceof ViewGroup vg) vg.removeView(overlay);
            }
        }
    }

    /** Bytecode hook invoked at the start of {@code InputMethodService.onConfigurationChanged}. */
    public static void onConfigurationChanged(Object service, final Configuration newConfig) {
        if (!floatingModeActive) return;
        try {
            captureActiveService(service);
            final InputMethodService target = service instanceof InputMethodService s ? s : activeService.get();
            final Boolean forcedDark = extractForcedDarkMode(newConfig);
            runOnMain(() -> repositionForConfigurationChangeOnMain(target, forcedDark));
            scheduleSlot(SLOT_POST_CONFIG, 0L, () -> repositionForConfigurationChangeOnMain(activeService.get(), forcedDark));
        } catch (Throwable err) { logWarningSafely("onConfigurationChanged failed safely", err); }
    }

    /**
     * Bytecode hook invoked before every {@code return-void} of
     * {@code InputMethodService.onComputeInsets(Insets)}.
     */
    public static void adjustComputeInsets(Object service, InputMethodService.Insets outInsets) {
        if (!floatingModeActive || outInsets == null) return;
        try {
            InputMethodService ims = service instanceof InputMethodService s ? s : activeService.get();
            FrameLayout overlay = overlayContainerRef.get();
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
            boolean dockedVisible = edgeDockedSide != EDGE_DOCK_NONE && edgeHandle != null && edgeHandle.getVisibility() == View.VISIBLE;
            boolean toolbarVisible = toolbar != null && toolbar.getVisibility() == View.VISIBLE;
            if (overlay == null || overlay.getVisibility() != View.VISIBLE || (!dockedVisible && !toolbarVisible)) return;
            View decorView = resolveDecorView(ims, overlay);
            if (decorView == null) return;
            int decorWidth = viewDim(decorView.getWidth(), decorView.getMeasuredWidth());
            int decorHeight = viewDim(decorView.getHeight(), decorView.getMeasuredHeight());
            if (decorWidth <= 0 || decorHeight <= 0) return;

            Window win = resolveWindow(ims);
            if (win != null) hidePrimaryInputViews(win);
            outInsets.contentTopInsets = decorHeight;
            outInsets.visibleTopInsets = decorHeight;
            outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;

            if (radialWheelOpen) {
                LAST_TOUCHABLE_BOUNDS.set(0, 0, decorWidth, decorHeight);
                LAST_TOUCHABLE_RECTS.clear();
                LAST_TOUCHABLE_RECTS.add(new Rect(0, 0, decorWidth, decorHeight));
                if (outInsets.touchableRegion != null) outInsets.touchableRegion.set(0, 0, decorWidth, decorHeight);
                return;
            }
            View primaryView = dockedVisible ? edgeHandle : toolbar;
            int padPx = dpToPx(primaryView.getContext(), TOUCHABLE_PADDING_DP);
            Rect primaryTouch = expandAndClampRect(computeWidgetBoundsInDecor(overlay, primaryView), padPx, decorWidth, decorHeight);
            if (primaryTouch.isEmpty()) return;

            Rect unionEnvelope = new Rect(primaryTouch);
            LAST_TOUCHABLE_RECTS.clear();
            LAST_TOUCHABLE_RECTS.add(new Rect(primaryTouch));
            if (outInsets.touchableRegion != null) outInsets.touchableRegion.set(primaryTouch);
            if (!dockedVisible) {
                if (!WINGS[WING_LEFT].hiding) unionVisibleChildIntoInsets(overlay, backspaceChipRef.get(), padPx, decorWidth, decorHeight, outInsets.touchableRegion, unionEnvelope, true);
                if (!WINGS[WING_RIGHT].hiding) unionVisibleChildIntoInsets(overlay, sendChipRef.get(), padPx, decorWidth, decorHeight, outInsets.touchableRegion, unionEnvelope, true);
                unionVisibleChildIntoInsets(overlay, hintPillRef.get(), padPx, decorWidth, decorHeight, outInsets.touchableRegion, unionEnvelope, false);
                unionVisibleChildIntoInsets(overlay, feedbackPillRef.get(), padPx, decorWidth, decorHeight, outInsets.touchableRegion, unionEnvelope, false);
            }
            LAST_TOUCHABLE_BOUNDS.set(unionEnvelope);
        } catch (Throwable err) { logWarningSafely("adjustComputeInsets failed safely", err); }
    }

    private static void postStageUpdate(int stage, boolean undock, boolean wake, boolean sweep, boolean wings, boolean dim) {
        activeVoiceStage = stage;
        if (stage == RamblerBorderWaveformRenderer.STAGE_IDLE) latestSpeechLevel = 0;
        if (sweep) lastDictationCommittedInEditor = true;
        runOnMain(() -> {
            RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
            if (tb != null) applyVoiceStageOnMain(tb, stage, undock, wake, sweep, wings, dim);
        });
    }

    /** Voice lifecycle callback: Rambler started listening. */
    public static void onVoiceSessionStart() { postStageUpdate(RamblerBorderWaveformRenderer.STAGE_LISTENING, true, true, false, false, false); }
    /** Voice lifecycle callback: speech ended, Rambler is transcribing. */
    public static void onVoiceProcessing() { postStageUpdate(RamblerBorderWaveformRenderer.STAGE_PROCESSING, false, true, false, false, false); }
    /** Voice lifecycle callback: Rambler session ended or aborted. */
    public static void onVoiceStop() { postStageUpdate(RamblerBorderWaveformRenderer.STAGE_IDLE, false, false, false, false, true); }
    /** Voice lifecycle callback: dictation committed — fires celebratory 280ms border sweep! */
    public static void onDictationCommitted() { postStageUpdate(RamblerBorderWaveformRenderer.STAGE_IDLE, false, true, true, true, true); }

    /** Voice lifecycle callback: live microphone speech amplitude (0..100). */
    public static void onVoiceSpeechLevel(int level) {
        final int clamped = RamblerWaveformPrimitives.clampInt(level, 0, 100);
        latestSpeechLevel = clamped;
        final boolean promote = activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE && clamped > 0;
        if (promote) activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;
        runOnMain(() -> {
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (toolbar != null) {
                if (promote && toolbar.getVoiceStage() == RamblerBorderWaveformRenderer.STAGE_IDLE) {
                    applyVoiceStageOnMain(toolbar, RamblerBorderWaveformRenderer.STAGE_LISTENING, true, true, false, false, false);
                }
                toolbar.setSpeechLevel(clamped);
            }
        });
    }

    private static void applyVoiceStageOnMain(
            RamblerFloatingVoiceToolbarView toolbar, int stage, boolean undockIfDocked,
            boolean wake, boolean commitSweep, boolean triggerAutoWings, boolean scheduleDim) {
        Context uiCtx = toolbar.getContext();
        if (undockIfDocked) undockEdgeIfDockedOnMain(uiCtx);
        toolbar.setVoiceStage(stage);
        if (commitSweep) toolbar.triggerCommitSweep();
        if (wake) wakeOrbFromIdleDimOnMain(uiCtx);
        if (floatingModeActive && shrunkOrbMode && !radialWheelOpen && !orbDragging) {
            syncBackspaceChipOnMain(uiCtx, triggerAutoWings);
            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
        }
        if (scheduleDim) scheduleIdleDimIfEligible(uiCtx);
    }

    /** Bytecode hook for Classic 4-Dots toolbar grid compaction ({@code res/a26.xml}). */
    public static void compactLegacyAccessPointsPanel(ViewGroup panel) {
        if (panel == null) return;
        try {
            Context ctx = panel.getContext();
            int dp2 = dpToPx(ctx, 2f), dp4 = dpToPx(ctx, 4f), dp12 = dpToPx(ctx, 12f);
            if (panel.getParent() instanceof View scrollCandidate) {
                ViewGroup.LayoutParams lp = scrollCandidate.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams mlp && mlp.topMargin > 0) {
                    mlp.topMargin = 0; scrollCandidate.setLayoutParams(mlp);
                }
                if (scrollCandidate.getPaddingTop() > dp4) {
                    scrollCandidate.setPadding(scrollCandidate.getPaddingLeft(), dp2, scrollCandidate.getPaddingRight(), scrollCandidate.getPaddingBottom());
                }
                if (scrollCandidate.getParent() instanceof ViewGroup container) {
                    int scrollIndex = container.indexOfChild(scrollCandidate);
                    for (int i = 0; i < container.getChildCount(); i++) {
                        View sibling = container.getChildAt(i);
                        if (sibling == null || sibling == scrollCandidate) continue;
                        if ((sibling.getId() == LEGACY_CUSTOMIZE_BANNER_ID || (sibling instanceof TextView && (scrollIndex < 0 || i < scrollIndex)))
                                && sibling.getVisibility() != View.GONE) sibling.setVisibility(View.GONE);
                    }
                }
            }
            int tileCount = panel.getChildCount();
            if (tileCount >= 9) {
                for (int i = 0; i < tileCount; i++) {
                    View tile = panel.getChildAt(i);
                    if (tile != null && tile.getPaddingTop() + tile.getPaddingBottom() > dp12) {
                        tile.setPadding(tile.getPaddingLeft(), dp4, tile.getPaddingRight(), dp4);
                    }
                }
            }
        } catch (Throwable err) { logWarningSafely("compactLegacyAccessPointsPanel failed safely", err); }
    }

    static boolean isSensitiveOrNumericEditor(EditorInfo info) {
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(info) || info == null) return true;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE || cls == InputType.TYPE_CLASS_DATETIME) return true;
        if (cls == InputType.TYPE_CLASS_TEXT) {
            int var = info.inputType & InputType.TYPE_MASK_VARIATION;
            if (var == InputType.TYPE_TEXT_VARIATION_PASSWORD || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD) return true;
        }
        if (info.privateImeOptions != null) {
            String lower = info.privateImeOptions.toLowerCase(Locale.US);
            if (lower.contains("otp") || lower.contains("pin") || lower.contains("password")) return true;
        }
        return false;
    }

    // ---- Internal Main-Thread Overlay Transitions ----

    private static void enterFloatingModeOnMain(Context context) {
        Window window = null; ViewGroup decorView = null; FrameLayout overlay = null;
        try {
            InputMethodService service = activeService.get();
            if (service == null) return;
            EditorInfo currentInfo = service.getCurrentInputEditorInfo();
            if (currentInfo != null && isSensitiveOrNumericEditor(currentInfo)) return;
            window = resolveWindow(service);
            View decorRaw = window != null ? window.getDecorView() : null;
            if (!(decorRaw instanceof ViewGroup dg)) return;
            decorView = dg;
            final Context uiCtx = resolveUiContext(decorView, service, context);

            RamblerKeyboardThemeSampler.KeyboardPalette sampledPalette = sampleKeyboardPaletteFromWindow(uiCtx, window, null, false);
            activeKeyboardPalette = sampledPalette;
            RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(uiCtx);
            endNativeRamblerAccessoryModeIfNeeded(uiCtx);
            hideBackspaceChipOnMain();
            View existingOverlay = findFloatingOverlay(decorView);
            if (existingOverlay != null) decorView.removeView(existingOverlay);

            boolean shrunk = RamblerEnhancementsSettings.readFloatingToolbarShrunk(uiCtx);
            boolean vertical = RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL.equals(RamblerEnhancementsSettings.readFloatingToolbarOrientation(uiCtx));

            overlay = new FrameLayout(uiCtx);
            overlay.setTag(FLOATING_OVERLAY_TAG); overlay.setBackgroundColor(Color.TRANSPARENT);
            overlay.setClipChildren(false); overlay.setClipToPadding(false);

            final RamblerFloatingVoiceToolbarView toolbar = new RamblerFloatingVoiceToolbarView(uiCtx);
            toolbar.applyKeyboardPalette(sampledPalette);
            toolbar.setSideDockEnabled(RamblerEnhancementsSettings.readOrbSideDockEnabled(uiCtx));
            toolbar.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(uiCtx)));
            toolbar.setMode(shrunk, vertical);
            toolbar.setVoiceStage(activeVoiceStage); toolbar.setSpeechLevel(latestSpeechLevel);
            int imeAction = resolveImeAction(currentInfo);
            toolbar.setCurrentImeAction(imeAction);

            final OrbBackspaceChipView backspaceChip = createBackspaceChip(uiCtx, sampledPalette);
            final OrbSendChipView sendChip = createSendChip(uiCtx, sampledPalette, imeAction);
            final OrbEdgeHandleView edgeHandle = createEdgeHandle(uiCtx, sampledPalette);
            syncActiveLanguageBadge(uiCtx, toolbar, edgeHandle);

            final RamblerRadialWheelView wheel = new RamblerRadialWheelView(uiCtx);
            wheel.applyKeyboardPalette(sampledPalette);
            wheel.setListener(new RamblerRadialWheelView.Listener() {
                @Override public void onSectorCommitted(RamblerRadialWheelView.Sector sector) {
                    radialWheelOpen = false;
                    if (sector != null) handleWheelSectorCommittedOnMain(toolbar.getContext(), sector);
                    finishWheelInteractionOnMain(toolbar.getContext());
                }
                @Override public void onWheelCancelled() { radialWheelOpen = false; finishWheelInteractionOnMain(toolbar.getContext()); }
            });
            toolbar.setListener(createToolbarListener(toolbar, wheel));

            RectF safe = computeSafeBounds(uiCtx, decorView);
            toolbar.setDragBounds(safe);
            int[] prefSize = new int[2]; toolbar.computePreferredSizePx(prefSize);
            int[] pos = computeInitialWidgetMargins(uiCtx, shrunk, prefSize[0], prefSize[1], safe);

            overlay.addView(backspaceChip, newWrapTopLeftLp(0, 0));
            overlay.addView(sendChip, newWrapTopLeftLp(0, 0));
            overlay.addView(toolbar, newWrapTopLeftLp(pos[0], pos[1]));
            overlay.addView(edgeHandle, newWrapTopLeftLp(0, 0));
            overlay.addView(wheel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            decorView.addView(overlay, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            hidePrimaryInputViews(window);
            overlay.setVisibility(View.VISIBLE);

            overlayContainerRef = new WeakReference<>(overlay); toolbarViewRef = new WeakReference<>(toolbar);
            radialWheelRef = new WeakReference<>(wheel); backspaceChipRef = new WeakReference<>(backspaceChip);
            sendChipRef = new WeakReference<>(sendChip); edgeHandleRef = new WeakReference<>(edgeHandle);

            floatingModeActive = true; shrunkOrbMode = shrunk; radialWheelOpen = false;
            orbDragging = false; backspaceChipAutoActive = false;
            WINGS[WING_LEFT].reset(false); WINGS[WING_RIGHT].reset(false);
            edgeDockedSide = EDGE_DOCK_NONE; edgeDockedCenterYFrac = -1f;

            syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
            attachDecorLayoutListener(decorView); attachInputViewGuard(decorView);
            wakeOrbFromIdleDimOnMain(uiCtx); requestInsetsRelayout(service, overlay);
            scheduleAutoStartIfEnabled(uiCtx);
        } catch (Throwable err) {
            if (decorView != null) try {
                if (overlay != null && overlay.getParent() == decorView) decorView.removeView(overlay);
                View stale = findFloatingOverlay(decorView);
                if (stale != null && stale.getParent() == decorView) decorView.removeView(stale);
            } catch (Throwable ignored) {}
            floatingModeActive = false; clearOverlayRefs();
            try { restorePrimaryInputViews(window); } catch (Throwable ignored) {}
            logWarningSafely("enterFloatingMode failed", err);
        }
    }

    private static void finishWheelInteractionOnMain(Context uiCtx) {
        syncBackspaceChipOnMain(uiCtx, false); scheduleIdleDimIfEligible(uiCtx);
        requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
    }

    private static void resumeFloatingOverlayOnMain(Context ctx, EditorInfo info) {
        try {
            InputMethodService service = activeService.get();
            if (service == null || !floatingModeActive) return;
            Window window = resolveWindow(service);
            View decor = window != null ? window.getDecorView() : resolveDecorView(service, overlayContainerRef.get());
            Context uiCtx = resolveUiContext(decor, service, ctx);
            FrameLayout overlay = overlayContainerRef.get();
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (overlay == null || toolbar == null || overlay.getParent() == null) { enterFloatingModeOnMain(uiCtx); return; }

            applyPaletteToActiveOverlayViews(sampleKeyboardPaletteFromWindow(uiCtx, window, null, true));
            hidePrimaryInputViews(window);
            overlay.setVisibility(View.VISIBLE);
            toolbar.setSideDockEnabled(RamblerEnhancementsSettings.readOrbSideDockEnabled(uiCtx));
            toolbar.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(uiCtx)));
            int imeAction = resolveImeAction(info);
            toolbar.setCurrentImeAction(imeAction);
            OrbSendChipView sendChip = sendChipRef.get();
            if (sendChip != null) sendChip.setCurrentImeAction(imeAction);
            OrbEdgeHandleView edgeHandle = edgeHandleRef.get();
            syncActiveLanguageBadge(uiCtx, toolbar, edgeHandle);

            if (decor != null) {
                repositionOverlayWidgetsOnMain(uiCtx, decor, toolbar, true);
                attachInputViewGuard(decor);
                if (edgeDockedSide == EDGE_DOCK_NONE) {
                    toolbar.setVisibility(View.VISIBLE);
                    if (edgeHandle != null) { edgeHandle.clearSystemGestureExclusion(); edgeHandle.setVisibility(View.GONE); }
                    syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
                }
            } else {
                toolbar.setVisibility(View.VISIBLE);
                syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
            }
            wakeOrbFromIdleDimOnMain(uiCtx);
            requestInsetsRelayout(service, overlay);
        } catch (Throwable err) { logWarningSafely("resumeFloatingOverlay failed", err); }
    }

    private static void exitFloatingModeOnMain() {
        try {
            cancelAllPendingRunnables(); detachInputViewGuard(); detachDecorLayoutListener();
            floatingModeActive = false; radialWheelOpen = false; orbDragging = false; backspaceChipAutoActive = false;
            clearEditorTracking(); edgeDockedSide = EDGE_DOCK_NONE; edgeDockedCenterYFrac = -1f;
            activeKeyboardPalette = null; LAST_TOUCHABLE_BOUNDS.setEmpty(); LAST_TOUCHABLE_RECTS.clear();
            resetTransientOverlayViewsOnMain(true, true);
            clearOverlayRefs();
            InputMethodService service = activeService.get();
            View restored = restorePrimaryInputViews(service);
            hiddenGboardInputView = new WeakReference<>(null);
            requestInsetsRelayout(service, restored);
        } catch (Throwable err) { logWarningSafely("exitFloatingMode failed", err); }
    }

    private static RamblerFloatingVoiceToolbarView.Listener createToolbarListener(
            final RamblerFloatingVoiceToolbarView toolbar, final RamblerRadialWheelView wheel) {
        return new RamblerFloatingVoiceToolbarView.Listener() {
            @Override public void onMicClicked() { dismissHintPillOnMain(); wakeOrbFromIdleDimOnMain(toolbar.getContext()); triggerDictationToggle(toolbar.getContext()); }
            @Override public void onBackspaceDeleteOne() { clearEditorTracking(); deleteOneCharacter(activeService.get()); }
            @Override public void onEnterClicked() { clearEditorTracking(); performEnterOrEditorAction(activeService.get()); }
            @Override public void onFullKeyboardClicked() { exitFloatingMode(); }
            @Override public void onLanguageCycleClicked() {
                Context ctx = toolbar.getContext();
                wakeOrbFromIdleDimOnMain(ctx);
                applySwitchedLanguageOnMain(ctx, toolbar, RamblerVoiceOrbLanguageBridge.cycleNextLanguage(ctx), true);
            }
            @Override public void onFlipOrientationClicked() { flipOrientationInPlaceOnMain(toolbar.getContext(), toolbar); }
            @Override public void onShrinkToOrbClicked() { shrinkToOrbOnMain(toolbar.getContext(), toolbar); }
            @Override public void onSettingsClicked() { openConfiguredSettings(toolbar.getContext()); }
            @Override public void onButtonOrderChanged(int[] newOrder) {
                Context ctx = toolbar.getContext();
                if (RamblerEnhancementsSettings.writeFloatingToolbarButtonOrder(ctx, RamblerEnhancementsSettings.formatToolbarButtonOrderIds(newOrder))) {
                    showCommandFeedbackPillOnMain("Toolbar order saved", null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
                } else {
                    toolbar.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(ctx)));
                    showCommandFeedbackPillOnMain("Could not save toolbar order", null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
                }
            }
            @Override public void onReorderModeChanged(boolean active) {
                if (active) showCommandFeedbackPillOnMain("Drag buttons \u00b7 tap \u2713 when done", null, 2400L);
                else { dismissFeedbackPillOnMain(); requestInsetsRelayout(activeService.get(), overlayContainerRef.get()); }
            }
            @Override public boolean onOpenRadialWheel(int mode, float anchorX, float anchorY, float ptrX, float ptrY) {
                dismissHintPillOnMain(); dismissFeedbackPillOnMain(); hideBackspaceChipOnMain();
                Context ctx = toolbar.getContext();
                RectF safe = computeSafeBounds(ctx, resolveDecorView(activeService.get(), overlayContainerRef.get()));
                boolean quick = mode == RamblerRadialWheelView.MODE_ORB_WHEEL && RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(ctx);
                if (!wheel.open(mode, RamblerVoiceOrbLanguageBridge.getEnabledLanguages(ctx), anchorX, anchorY, ptrX, ptrY, safe, quick)) {
                    syncBackspaceChipOnMain(ctx, false); return false;
                }
                radialWheelOpen = true; wakeOrbFromIdleDimOnMain(ctx);
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                return true;
            }
            @Override public void onUpdateRadialWheelPointer(float overlayX, float overlayY) { wheel.updatePointer(overlayX, overlayY); }
            @Override public void onCommitRadialWheel() { wheel.commitAndDismiss(); }
            @Override public void onCancelRadialWheel() { wheel.cancelAndDismiss(); }
            @Override public void onDragStarted() {
                orbDragging = true; dismissHintPillOnMain(); dismissFeedbackPillOnMain(); hideBackspaceChipOnMain();
                wakeOrbFromIdleDimOnMain(toolbar.getContext());
                View decor = resolveDecorView(activeService.get(), overlayContainerRef.get());
                if (decor != null) toolbar.setDragBounds(computeSafeBounds(toolbar.getContext(), decor));
            }
            @Override public void onDragFinished(int finalLeftPx, int finalTopPx, boolean isShrunkOrb) {
                orbDragging = false; commitDraggedPositionOnMain(toolbar.getContext(), toolbar, finalLeftPx, finalTopPx, isShrunkOrb);
            }
            @Override public void onEdgeDockRequested(int side, int centerYPx, boolean isShrunkOrb) {
                orbDragging = false; dockToEdgeOnMain(toolbar.getContext(), side, centerYPx);
            }
            @Override public void onInteractionCancelled() { orbDragging = false; scheduleIdleDimIfEligible(toolbar.getContext()); }
        };
    }

    private static void applySwitchedLanguageOnMain(
            Context ctx, RamblerFloatingVoiceToolbarView toolbar, RamblerVoiceOrbLanguageBridge.LanguageOption opt, boolean showPill) {
        if (opt != null && !opt.badge.isEmpty()) {
            applyLanguageBadgeToViews(opt.badge);
            enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(ctx);
            if (showPill) showLanguageSwitchFeedbackOnMain(opt);
        } else {
            if (toolbar != null) syncActiveLanguageBadge(ctx, toolbar, edgeHandleRef.get());
            enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(ctx);
        }
    }

    private static void handleWheelSectorCommittedOnMain(Context uiCtx, RamblerRadialWheelView.Sector sector) {
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        switch (sector.type) {
            case RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR -> { if (toolbar != null) expandFromOrbOnMain(uiCtx, toolbar); }
            case RamblerRadialWheelView.TYPE_OPEN_SETTINGS -> openConfiguredSettings(uiCtx);
            case RamblerRadialWheelView.TYPE_ADD_LANGUAGES -> openGboardLanguageSettings(uiCtx);
            case RamblerRadialWheelView.TYPE_FULL_KEYBOARD -> exitFloatingModeOnMain();
            case RamblerRadialWheelView.ACTION_UNDO_LAST -> {
                clearEditorTracking();
                boolean undone = false;
                try { undone = RamblerVoiceCommandRuntime.undoLastDictation(activeService.get()); }
                catch (Throwable err) { logWarningSafely("Undo last dictation from radial wheel failed", err); }
                showCommandFeedbackPill(undone ? "\u21a9 Undid" : "Nothing to undo", null);
                schedulePostEditorActionSync(uiCtx);
            }
            case RamblerRadialWheelView.ACTION_SEND_ENTER -> {
                clearEditorTracking();
                InputMethodService svc = activeService.get();
                int action = resolveImeAction(svc != null ? svc.getCurrentInputEditorInfo() : null);
                performEnterOrEditorAction(svc);
                showCommandFeedbackPill(action == EditorInfo.IME_ACTION_SEARCH ? "\ud83d\udd0d Search" : "\u21b5 Enter", null);
                schedulePostEditorActionSync(uiCtx);
            }
            case RamblerRadialWheelView.TYPE_LANGUAGE -> {
                if (sector.languageOption != null) {
                    wakeOrbFromIdleDimOnMain(uiCtx);
                    boolean ok = RamblerVoiceOrbLanguageBridge.switchTo(uiCtx, sector.languageOption);
                    applySwitchedLanguageOnMain(uiCtx, toolbar, ok ? sector.languageOption : null, ok);
                }
            }
            default -> {}
        }
    }

    private static void flipOrientationInPlaceOnMain(Context uiCtx, RamblerFloatingVoiceToolbarView toolbar) {
        if (toolbar == null || toolbar.isShrunk()) return;
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), toolbar));
        int[] oldPref = new int[2]; toolbar.computePreferredSizePx(oldPref);
        int oldW = viewDim(toolbar.getWidth(), oldPref[0]), oldH = viewDim(toolbar.getHeight(), oldPref[1]);
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        float centerX = lp.leftMargin + oldW * 0.5f, centerY = lp.topMargin + oldH * 0.5f;
        boolean nextVertical = !toolbar.isVertical();
        RamblerEnhancementsSettings.writeFloatingToolbarOrientation(uiCtx,
                nextVertical ? RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL : RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL);
        toolbar.setMode(false, nextVertical);
        int[] newPref = new int[2]; toolbar.computePreferredSizePx(newPref);
        int clampedLeft = clampMarginToSafe(Math.round(centerX - newPref[0] * 0.5f), safe.left, safe.right, newPref[0]);
        int clampedTop = clampMarginToSafe(Math.round(centerY - newPref[1] * 0.5f), safe.top, safe.bottom, newPref[1]);
        placeToolbarOnMain(toolbar, clampedLeft, clampedTop, safe);
        persistWidgetFraction(uiCtx, clampedLeft, clampedTop, newPref[0], newPref[1], safe, false);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void shrinkToOrbOnMain(Context uiCtx, RamblerFloatingVoiceToolbarView toolbar) {
        if (toolbar == null || toolbar.isShrunk()) return;
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), toolbar));
        int[] oldPref = new int[2]; toolbar.computePreferredSizePx(oldPref);
        int oldW = viewDim(toolbar.getWidth(), oldPref[0]), oldH = viewDim(toolbar.getHeight(), oldPref[1]);
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        float centerX = lp.leftMargin + oldW * 0.5f, centerY = lp.topMargin + oldH * 0.5f;
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(uiCtx, true);
        shrunkOrbMode = true;
        toolbar.setMode(true, toolbar.isVertical());
        int[] orbPref = new int[2]; toolbar.computePreferredSizePx(orbPref);
        float savedOrbX = RamblerEnhancementsSettings.readFloatingOrbXFrac(uiCtx), savedOrbY = RamblerEnhancementsSettings.readFloatingOrbYFrac(uiCtx);
        int orbLeft, orbTop;
        if (savedOrbX >= 0f && savedOrbY >= 0f) {
            orbLeft = marginFromFraction(savedOrbX, safe.left, safe.width(), orbPref[0]);
            orbTop = marginFromFraction(savedOrbY, safe.top, safe.height(), orbPref[1]);
        } else {
            orbLeft = clampMarginToSafe(Math.round(centerX - orbPref[0] * 0.5f), safe.left, safe.right, orbPref[0]);
            orbTop = clampMarginToSafe(Math.round(centerY - orbPref[1] * 0.5f), safe.top, safe.bottom, orbPref[1]);
            persistWidgetFraction(uiCtx, orbLeft, orbTop, orbPref[0], orbPref[1], safe, true);
        }
        placeToolbarOnMain(toolbar, orbLeft, orbTop, safe);
        syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
        wakeOrbFromIdleDimOnMain(uiCtx);
        maybeShowFirstTimeOrbHintOnMain(uiCtx, orbLeft, orbTop, orbPref[0], orbPref[1], safe);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void expandFromOrbOnMain(Context uiCtx, RamblerFloatingVoiceToolbarView toolbar) {
        if (toolbar == null || !toolbar.isShrunk()) return;
        dismissHintPillOnMain(); dismissFeedbackPillOnMain();
        cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; hideBackspaceChipOnMain();
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), toolbar));
        boolean vertical = RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL.equals(RamblerEnhancementsSettings.readFloatingToolbarOrientation(uiCtx));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(uiCtx, false); shrunkOrbMode = false;
        cancelSlot(SLOT_IDLE_DIM); toolbar.animate().cancel(); toolbar.setAlpha(1.0f); toolbar.setMode(false, vertical);
        int[] pref = new int[2]; toolbar.computePreferredSizePx(pref);
        placeToolbarOnMain(toolbar,
                marginFromFraction(RamblerEnhancementsSettings.readFloatingToolbarXFrac(uiCtx), safe.left, safe.width(), pref[0]),
                marginFromFraction(RamblerEnhancementsSettings.readFloatingToolbarYFrac(uiCtx), safe.top, safe.height(), pref[1]), safe);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void commitDraggedPositionOnMain(
            Context uiCtx, RamblerFloatingVoiceToolbarView toolbar, int finalLeftPx, int finalTopPx, boolean isShrunkOrb) {
        if (toolbar == null) return;
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), toolbar));
        int[] pref = new int[2]; toolbar.computePreferredSizePx(pref);
        int w = viewDim(toolbar.getWidth(), pref[0]), h = viewDim(toolbar.getHeight(), pref[1]);
        int clampedLeft = clampMarginToSafe(finalLeftPx, safe.left, safe.right, w);
        int clampedTop = clampMarginToSafe(finalTopPx, safe.top, safe.bottom, h);
        if (isShrunkOrb && RamblerEnhancementsSettings.readOrbEdgeSnapEnabled(uiCtx)) {
            clampedLeft = (clampedLeft + w * 0.5f) <= safe.centerX() ? Math.round(safe.left) : Math.max(Math.round(safe.left), Math.round(safe.right) - w);
        }
        placeToolbarOnMain(toolbar, clampedLeft, clampedTop, safe);
        persistWidgetFraction(uiCtx, clampedLeft, clampedTop, w, h, safe, isShrunkOrb);
        boolean wakeAuto = false; EditorTextState state = null;
        if (isShrunkOrb && RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx))) {
            state = inspectEditorTextState(activeService.get(), lastKnownSelStart, lastKnownSelEnd, false);
            wakeAuto = state.canDelete || (RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx) && state.canSend) || state.unknown;
        }
        syncBackspaceChipOnMain(uiCtx, wakeAuto, lastKnownSelStart, lastKnownSelEnd, state);
        wakeOrbFromIdleDimOnMain(uiCtx);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void dockToEdgeOnMain(Context uiCtx, int side, int centerYPx) {
        if (!floatingModeActive || (side != EDGE_DOCK_LEFT && side != EDGE_DOCK_RIGHT)) return;
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        OrbEdgeHandleView handle = edgeHandleRef.get();
        FrameLayout overlay = overlayContainerRef.get();
        if (toolbar == null || handle == null || overlay == null) return;
        dismissHintPillOnMain(); dismissFeedbackPillOnMain();
        cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; hideBackspaceChipOnMain();
        RamblerRadialWheelView wheel = radialWheelRef.get();
        if (wheel != null && wheel.isWheelOpen()) wheel.cancelAndDismiss();
        radialWheelOpen = false; orbDragging = false;
        toolbar.animate().cancel(); toolbar.cancelTransientInteractions();
        toolbar.setTranslationX(0f); toolbar.setTranslationY(0f); toolbar.setAlpha(1.0f); toolbar.setVisibility(View.GONE);
        edgeDockedSide = side;
        View decor = resolveDecorView(activeService.get(), overlay);
        RectF safe = computeSafeBounds(uiCtx, decor);
        handle.setSide(side); handle.setActiveLanguageBadge(toolbar.getActiveLanguageBadge());
        positionEdgeHandleOnMain(handle, decor, safe, centerYPx);
        handle.animate().cancel(); handle.setAlpha(1.0f); handle.setVisibility(View.VISIBLE); handle.refreshSystemGestureExclusion();
        wakeOrbFromIdleDimOnMain(uiCtx); requestInsetsRelayout(activeService.get(), overlay);
    }

    private static void undockEdgeIfDockedOnMain(Context fallbackCtx) {
        if (!floatingModeActive || edgeDockedSide == EDGE_DOCK_NONE) return;
        OrbEdgeHandleView handle = edgeHandleRef.get(); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
        Context ctx = fallbackCtx != null ? fallbackCtx : (handle != null ? handle.getContext() : (tb != null ? tb.getContext() : activeService.get()));
        undockFromEdgeOnMain(ctx, handle != null ? computeWidgetBoundsInOverlay(handle).centerY() : -1);
    }

    private static void undockFromEdgeOnMain(Context uiCtx, int handleCenterYPx) {
        if (!floatingModeActive || edgeDockedSide == EDGE_DOCK_NONE) return;
        int previousSide = edgeDockedSide; edgeDockedSide = EDGE_DOCK_NONE;
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        OrbEdgeHandleView handle = edgeHandleRef.get();
        FrameLayout overlay = overlayContainerRef.get();
        if (handle != null) {
            handle.animate().cancel(); handle.cancelInteractions(); handle.clearSystemGestureExclusion();
            handle.setAlpha(1.0f); handle.setVisibility(View.GONE);
        }
        if (toolbar == null || overlay == null) return;
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), overlay));
        int[] pref = new int[2]; toolbar.computePreferredSizePx(pref);
        int w = pref[0], h = pref[1], insetPx = dpToPx(uiCtx, shrunkOrbMode ? 48f : 10f);
        int safeLeft = Math.round(safe.left), maxLeft = Math.max(safeLeft, Math.round(safe.right) - w);
        int targetLeft = RamblerWaveformPrimitives.clampInt(previousSide == EDGE_DOCK_LEFT ? (safeLeft + insetPx) : (maxLeft - insetPx), safeLeft, maxLeft);
        int targetCenterY = handleCenterYPx >= 0 ? handleCenterYPx : Math.round(safe.top + safe.height() * (edgeDockedCenterYFrac >= 0f ? edgeDockedCenterYFrac : 0.5f));
        int targetTop = clampMarginToSafe(Math.round(targetCenterY - h * 0.5f), safe.top, safe.bottom, h);
        placeToolbarOnMain(toolbar, targetLeft, targetTop, safe);
        toolbar.setSideDockEnabled(RamblerEnhancementsSettings.readOrbSideDockEnabled(uiCtx));
        toolbar.animate().cancel(); toolbar.setAlpha(1.0f); toolbar.setVisibility(View.VISIBLE);
        persistWidgetFraction(uiCtx, targetLeft, targetTop, w, h, safe, shrunkOrbMode);
        syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx); wakeOrbFromIdleDimOnMain(uiCtx); requestInsetsRelayout(activeService.get(), overlay);
    }

    private static void positionEdgeHandleOnMain(OrbEdgeHandleView handle, View decor, RectF safe, int preferredCenterYPx) {
        if (handle == null) return;
        int handleW = handle.getPreferredWidthPx(), handleH = handle.getPreferredHeightPx();
        int decorW = decor != null ? viewDim(decor.getWidth(), decor.getMeasuredWidth()) : 0;
        if (decorW <= 0) decorW = Math.round(safe.right);
        float desiredCenterY = preferredCenterYPx >= 0 ? preferredCenterYPx
                : (edgeDockedCenterYFrac >= 0f ? (safe.top + safe.height() * edgeDockedCenterYFrac) : safe.centerY());
        int topMargin = clampMarginToSafe(Math.round(desiredCenterY - handleH * 0.5f), safe.top, safe.bottom, handleH);
        if (safe.height() > 1f) edgeDockedCenterYFrac = RamblerWaveformPrimitives.clamp((topMargin + handleH * 0.5f - safe.top) / safe.height(), 0f, 1f);
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(handle);
        lp.width = handleW; lp.height = handleH;
        lp.leftMargin = edgeDockedSide == EDGE_DOCK_RIGHT ? Math.max(0, decorW - handleW) : 0;
        lp.topMargin = topMargin;
        handle.setSide(edgeDockedSide); handle.setDragBounds(safe); handle.setLayoutParams(lp);
        handle.setTranslationX(0f); handle.setTranslationY(0f);
    }

    private static void repositionOverlayWidgetsOnMain(
            Context uiCtx, View decor, RamblerFloatingVoiceToolbarView toolbar, boolean showEdgeIfDocked) {
        RectF safe = computeSafeBounds(uiCtx, decor);
        toolbar.setDragBounds(safe);
        applySavedPositionToWidget(uiCtx, toolbar, safe);
        OrbEdgeHandleView handle = edgeHandleRef.get();
        if (edgeDockedSide != EDGE_DOCK_NONE && handle != null) {
            if (showEdgeIfDocked) { toolbar.setVisibility(View.GONE); hideBackspaceChipOnMain(); handle.setVisibility(View.VISIBLE); }
            positionEdgeHandleOnMain(handle, decor, safe, -1);
            handle.refreshSystemGestureExclusion();
        } else if (!showEdgeIfDocked) {
            syncBackspaceChipOnMain(uiCtx, false);
        }
    }

    private static void repositionForConfigurationChangeOnMain(InputMethodService service, Boolean forcedDarkMode) {
        if (!floatingModeActive) return;
        dismissHintPillOnMain(); dismissFeedbackPillOnMain();
        RamblerRadialWheelView wheel = radialWheelRef.get();
        if (wheel != null && wheel.isWheelOpen()) wheel.cancelAndDismiss();
        radialWheelOpen = false; orbDragging = false;
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get(); FrameLayout overlay = overlayContainerRef.get();
        if (toolbar == null || overlay == null) return;
        View decor = resolveDecorView(service, overlay);
        Context uiCtx = resolveUiContext(decor, service, toolbar.getContext());
        toolbar.cancelTransientInteractions();
        applyPaletteToActiveOverlayViews(sampleKeyboardPaletteFromWindow(uiCtx, resolveWindow(service), forcedDarkMode, true));
        if (decor != null) repositionOverlayWidgetsOnMain(uiCtx, decor, toolbar, false);
        if (edgeDockedSide == EDGE_DOCK_NONE) syncBackspaceChipOnMain(uiCtx, false);
        requestInsetsRelayout(service, overlay);
    }

    private static void schedulePostStartInputPass(final Context ctx, final EditorInfo info) {
        scheduleSlot(SLOT_POST_START_INPUT, 0L, () -> {
            if (!floatingModeActive) return;
            InputMethodService service = activeService.get();
            if (service == null) return;
            Window window = resolveWindow(service);
            if (window != null) {
                Context uiCtx = resolveUiContext(window.getDecorView(), service, ctx);
                applyPaletteToActiveOverlayViews(sampleKeyboardPaletteFromWindow(uiCtx, window, null, true));
                hidePrimaryInputViews(window);
            }
            FrameLayout overlay = overlayContainerRef.get();
            if (overlay != null && overlay.getParent() != null) {
                overlay.setVisibility(View.VISIBLE);
                if (shrunkOrbMode && edgeDockedSide == EDGE_DOCK_NONE) {
                    syncBackspaceChipOnFocusOrTransitionOnMain(resolveToolbarContext(ctx));
                }
                requestInsetsRelayout(service, overlay);
            } else resumeFloatingOverlayOnMain(ctx, info);
        });
    }

    private static Boolean extractForcedDarkMode(Configuration config) {
        if (config == null) return null;
        int night = config.uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night == Configuration.UI_MODE_NIGHT_YES ? Boolean.TRUE : (night == Configuration.UI_MODE_NIGHT_NO ? Boolean.FALSE : null);
    }

    private static Context resolveUiContext(View decorView, InputMethodService service, Context fallback) {
        return (decorView != null && decorView.getContext() != null) ? decorView.getContext() : (service != null ? service : fallback);
    }

    private static boolean hidePrimaryInputViews(Window window) {
        if (window == null || !(window.findViewById(android.R.id.inputArea) instanceof ViewGroup inputArea)) {
            return false;
        }
        View latestHidden = null;
        boolean hidAny = false;
        for (int i = 0; i < inputArea.getChildCount(); i++) {
            View child = inputArea.getChildAt(i);
            if (child == null || FLOATING_OVERLAY_TAG.equals(child.getTag())) continue;
            if (child.getVisibility() != View.GONE) {
                child.setVisibility(View.GONE);
                latestHidden = child;
                hidAny = true;
            } else if (latestHidden == null) {
                latestHidden = child;
            }
        }
        if (latestHidden != null) hiddenGboardInputView = new WeakReference<>(latestHidden);
        return hidAny;
    }

    private static View restorePrimaryInputViews(Window window) {
        View restored = null;
        if (window != null) {
            try {
                if (window.findViewById(android.R.id.inputArea) instanceof ViewGroup inputArea) {
                    for (int i = 0; i < inputArea.getChildCount(); i++) {
                        View child = inputArea.getChildAt(i);
                        if (child == null || FLOATING_OVERLAY_TAG.equals(child.getTag())) continue;
                        if (child.getVisibility() != View.VISIBLE) child.setVisibility(View.VISIBLE);
                        restored = child;
                    }
                }
            } catch (Throwable ignored) {}
        }
        View hidden = hiddenGboardInputView.get();
        if (hidden != null) {
            if (hidden.getVisibility() != View.VISIBLE) hidden.setVisibility(View.VISIBLE);
            if (restored == null) restored = hidden;
        }
        return restored;
    }

    private static View restorePrimaryInputViews(InputMethodService service) {
        try {
            return restorePrimaryInputViews(resolveWindow(service));
        } catch (Throwable ignored) {
            return restorePrimaryInputViews((Window) null);
        }
    }

    private static void attachInputViewGuard(View decorView) {
        if (decorView == null) return;
        try {
            ViewTreeObserver currentVto = decorView.getViewTreeObserver();
            if (currentVto == null || !currentVto.isAlive()) return;
            ViewTreeObserver existingVto = guardedVtoRef.get();
            if (guardedDecorRef.get() == decorView && inputViewGuardListener != null
                    && existingVto == currentVto && existingVto.isAlive()) {
                return;
            }
            detachInputViewGuard();
            consecutivePreDrawCancels = 0;
            inputViewGuardListener = () -> {
                InputMethodService service = activeService.get();
                if (!floatingModeActive || service == null) {
                    consecutivePreDrawCancels = 0;
                    return true;
                }
                try {
                    Window win = resolveWindow(service);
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
            };
            currentVto.addOnPreDrawListener(inputViewGuardListener);
            guardedDecorRef = new WeakReference<>(decorView);
            guardedVtoRef = new WeakReference<>(currentVto);
        } catch (Throwable err) {
            logWarningSafely("attachInputViewGuard failed safely", err);
        }
    }

    private static void detachInputViewGuard() {
        View decor = guardedDecorRef.get();
        ViewTreeObserver cachedVto = guardedVtoRef.get();
        ViewTreeObserver.OnPreDrawListener listener = inputViewGuardListener;
        guardedDecorRef = new WeakReference<>(null);
        guardedVtoRef = new WeakReference<>(null);
        inputViewGuardListener = null;
        consecutivePreDrawCancels = 0;
        if (listener == null) return;
        removePreDrawListenerSafely(cachedVto, listener);
        if (decor != null) {
            try {
                ViewTreeObserver liveVto = decor.getViewTreeObserver();
                if (liveVto != cachedVto) removePreDrawListenerSafely(liveVto, listener);
            } catch (Throwable ignored) {}
        }
    }

    private static void removePreDrawListenerSafely(ViewTreeObserver vto, ViewTreeObserver.OnPreDrawListener listener) {
        if (vto == null) return;
        try {
            if (vto.isAlive()) vto.removeOnPreDrawListener(listener);
        } catch (Throwable ignored) {}
    }

    private static void enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(final Context uiCtx) {
        if (!floatingModeActive) return;
        enforceHiddenPrimaryInputOnceOnMain(uiCtx);
        cancelPostLanguageSwitchPasses();
        for (long delayMs : POST_LANG_SWITCH_PASS_DELAYS_MS) {
            final Runnable pass = new Runnable() {
                @Override public void run() {
                    PENDING_LANG_SWITCH_RUNNABLES.remove(this);
                    if (floatingModeActive) enforceHiddenPrimaryInputOnceOnMain(uiCtx);
                }
            };
            PENDING_LANG_SWITCH_RUNNABLES.add(pass);
            if (delayMs <= 0L) MAIN_HANDLER.post(pass);
            else MAIN_HANDLER.postDelayed(pass, delayMs);
        }
    }

    private static void enforceHiddenPrimaryInputOnceOnMain(Context uiCtx) {
        InputMethodService service = activeService.get();
        if (service == null || !floatingModeActive) return;
        try {
            if (uiCtx != null) {
                RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(uiCtx);
                endNativeRamblerAccessoryModeIfNeeded(uiCtx);
            }
            Window window = resolveWindow(service);
            if (window != null) {
                hidePrimaryInputViews(window);
                View decor = window.getDecorView();
                if (decor != null) attachInputViewGuard(decor);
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

    private static void showLanguageSwitchFeedbackOnMain(RamblerVoiceOrbLanguageBridge.LanguageOption option) {
        if (!floatingModeActive || option == null) return;
        String label = formatLanguageSwitchLabel(option);
        if (!label.isEmpty()) showCommandFeedbackPillOnMain(label, null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
    }

    static String formatLanguageSwitchLabel(RamblerVoiceOrbLanguageBridge.LanguageOption option) {
        if (option == null) return "";
        String badge = option.badge == null ? "" : option.badge.trim();
        if (RamblerFloatingVoiceToolbarView.isMixedBadge(badge) || isMixedBanglaOption(option)) return "MIX \u00b7 Bangla + English";
        if (RamblerFloatingVoiceToolbarView.isPureBanglaBadge(badge) || isPureBanglaOption(option)) return "\u09ac\u09be\u0982\u09b2\u09be \u00b7 Pure Bangla";
        if (isEnglishOption(option)) return "EN \u00b7 English";
        String disp = option.displayName == null ? "" : option.displayName.trim();
        if (!badge.isEmpty() && !disp.isEmpty() && !badge.equalsIgnoreCase(disp)) return badge + " \u00b7 " + disp;
        return !disp.isEmpty() ? disp : badge;
    }

    private static void wakeOrbFromIdleDimOnMain(Context uiCtx) {
        cancelSlot(SLOT_IDLE_DIM);
        wakeViewAlpha(toolbarViewRef.get());
        wakeWingAlpha(backspaceChipRef.get(), WING_LEFT);
        wakeWingAlpha(sendChipRef.get(), WING_RIGHT);
        wakeViewAlpha(edgeHandleRef.get());
        scheduleIdleDimIfEligible(uiCtx);
    }

    private static void wakeViewAlpha(View v) {
        if (v != null) {
            v.animate().cancel();
            if (v.getAlpha() != 1.0f) v.setAlpha(1.0f);
        }
    }

    private static void wakeWingAlpha(View wing, int side) {
        WingState st = WINGS[side];
        if (wing != null && wing.getVisibility() == View.VISIBLE && !st.hiding && !st.blooming && wing.getAlpha() < 0.99f) {
            wing.animate().cancel();
            wing.setAlpha(1.0f);
        }
    }

    private static void scheduleIdleDimIfEligible(Context uiCtx) {
        cancelSlot(SLOT_IDLE_DIM);
        if (!isIdleDimEligible() || uiCtx == null || !RamblerEnhancementsSettings.readOrbIdleDimEnabled(uiCtx)) return;
        final Context effectiveCtx = uiCtx;
        scheduleSlot(SLOT_IDLE_DIM, IDLE_DIM_DELAY_MS, () -> {
            if (!isIdleDimEligible()) return;
            boolean reduce = RamblerWaveformPrimitives.isReduceMotion(effectiveCtx);
            float orbDim = RamblerEnhancementsSettings.readOrbIdleDimAlpha(effectiveCtx);
            float wingDim = RamblerWaveformPrimitives.clamp(orbDim * 0.62f, 0.14f, 0.90f);
            float handleDim = RamblerWaveformPrimitives.clamp(orbDim * 0.94f, 0.18f, 0.92f);
            if (edgeDockedSide != EDGE_DOCK_NONE) {
                OrbEdgeHandleView handle = edgeHandleRef.get();
                if (handle != null && handle.getVisibility() == View.VISIBLE && !handle.isTouchActive()) applyDimAlpha(handle, handleDim, reduce);
                return;
            }
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (toolbar == null || toolbar.getVisibility() != View.VISIBLE || toolbar.isTouchActive()) return;
            applyDimAlpha(toolbar, orbDim, reduce);
            dimWingIfSettled(backspaceChipRef.get(), WING_LEFT, wingDim, reduce);
            dimWingIfSettled(sendChipRef.get(), WING_RIGHT, wingDim, reduce);
        });
    }

    private static boolean isIdleDimEligible() {
        return floatingModeActive && (shrunkOrbMode || edgeDockedSide != EDGE_DOCK_NONE)
                && !radialWheelOpen && !orbDragging && activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE;
    }

    private static void dimWingIfSettled(View wing, int side, float alpha, boolean reduce) {
        WingState st = WINGS[side];
        if (wing != null && wing.getVisibility() == View.VISIBLE && !st.hiding && !st.blooming) applyDimAlpha(wing, alpha, reduce);
    }

    private static void applyDimAlpha(View view, float targetAlpha, boolean reduceMotion) {
        if (view == null) return;
        if (reduceMotion) {
            view.setAlpha(targetAlpha);
        } else {
            view.animate().cancel();
            view.animate().alpha(targetAlpha).setDuration(260L).start();
        }
    }

    private static void maybeShowFirstTimeOrbHintOnMain(Context uiCtx, int orbLeft, int orbTop, int orbW, int orbH, RectF safe) {
        FrameLayout overlay = overlayContainerRef.get();
        if (uiCtx == null || overlay == null || RamblerEnhancementsSettings.readFloatingOrbHintShown(uiCtx)) return;
        RamblerEnhancementsSettings.writeFloatingOrbHintShown(uiCtx, true);
        dismissHintPillOnMain();
        TextView hint = createStyledPill(uiCtx, resolveCurrentPalette(uiCtx), 12f, 12f, 7f, 16f, 0f);
        hint.setText("Tap to speak \u00b7 Hold for languages & actions");
        hint.setOnClickListener(v -> {
            dismissHintPillOnMain();
            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
        });
        int[] wh = measurePill(hint, Math.max(dpToPx(uiCtx, 140f), Math.round(safe.width() - orbW - dpToPx(uiCtx, 16f))));
        int gap = dpToPx(uiCtx, 8f);
        float orbCenterX = orbLeft + orbW * 0.5f;
        OrbBackspaceChipView chip = backspaceChipRef.get();
        int hintLeft, hintTop;
        if (chip != null && chip.getVisibility() == View.VISIBLE) {
            hintLeft = clampMarginToSafe(Math.round(orbCenterX - wh[0] * 0.5f), safe.left, safe.right, wh[0]);
            int aboveTop = orbTop - gap - wh[1];
            hintTop = clampMarginToSafe(aboveTop >= Math.round(safe.top) ? aboveTop : (orbTop + orbH + gap), safe.top, safe.bottom, wh[1]);
        } else {
            hintLeft = clampMarginToSafe(orbCenterX <= safe.centerX() ? (orbLeft + orbW + gap) : (orbLeft - gap - wh[0]), safe.left, safe.right, wh[0]);
            hintTop = clampMarginToSafe(Math.round(orbTop + (orbH - wh[1]) * 0.5f), safe.top, safe.bottom, wh[1]);
        }
        attachTimedPillOnMain(overlay, hint, hintLeft, hintTop, SLOT_HINT_DISMISS, ORB_HINT_DURATION_MS, false);
    }

    private static void dismissHintPillOnMain() { dismissPillOnMain(SLOT_HINT_DISMISS, false); }

    private static void showCommandFeedbackPillOnMain(final String label, final Runnable undoAction) {
        showCommandFeedbackPillOnMain(label, undoAction != null ? "Undo" : null, undoAction,
                undoAction != null ? FEEDBACK_PILL_UNDO_DURATION_MS : FEEDBACK_PILL_DURATION_MS);
    }

    private static void showCommandFeedbackPillOnMain(
            final String label, final String actionLabel, final Runnable action) {
        showCommandFeedbackPillOnMain(label, actionLabel, action,
                action != null ? FEEDBACK_PILL_UNDO_DURATION_MS : FEEDBACK_PILL_DURATION_MS);
    }

    private static void showCommandFeedbackPillOnMain(final String label, final Runnable undoAction, long durationMs) {
        showCommandFeedbackPillOnMain(label, undoAction != null ? "Undo" : null, undoAction, durationMs);
    }

    private static void showCommandFeedbackPillOnMain(
            final String label, final String actionLabel, final Runnable action, long durationMs) {
        FrameLayout overlay = overlayContainerRef.get();
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (!floatingModeActive || overlay == null || toolbar == null
                || overlay.getParent() == null || overlay.getVisibility() != View.VISIBLE) {
            return;
        }
        dismissFeedbackPillOnMain();
        Context uiCtx = toolbar.getContext();
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), overlay));
        RamblerKeyboardThemeSampler.KeyboardPalette palette = resolveCurrentPalette(uiCtx);
        TextView pill = createStyledPill(uiCtx, palette, 12.5f, 13f, 7.5f, 18f, 4f);
        if (action != null && actionLabel != null && !actionLabel.isEmpty()) {
            String fullText = label + " \u00b7 " + actionLabel;
            SpannableString spannable = new SpannableString(fullText);
            int actionColor = RamblerKeyboardThemeSampler.contrastRatio(palette.accent, palette.surface) >= 3.0 ? palette.accent : palette.foreground;
            spannable.setSpan(new ForegroundColorSpan(actionColor),
                    fullText.length() - actionLabel.length(), fullText.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            pill.setText(spannable);
        } else {
            pill.setText(label);
        }
        final AtomicBoolean invoked = new AtomicBoolean(false);
        pill.setOnClickListener(v -> {
            if (action != null && invoked.compareAndSet(false, true)) {
                try { action.run(); } catch (Throwable err) { logWarningSafely("Feedback pill action failed", err); }
            }
            dismissFeedbackPillOnMain();
            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
        });
        int[] wh = measurePill(pill, Math.max(dpToPx(uiCtx, 120f), Math.round(safe.width() - dpToPx(uiCtx, 16f))));
        int gap = dpToPx(uiCtx, 6f);
        Rect widgetInOverlay = computeWidgetBoundsInOverlay(toolbar);
        int pillLeft = clampMarginToSafe(Math.round(widgetInOverlay.centerX() - wh[0] * 0.5f), safe.left, safe.right, wh[0]);
        int preferredTop = (widgetInOverlay.top - gap - wh[1] >= Math.round(safe.top)) ? (widgetInOverlay.top - gap - wh[1]) : (widgetInOverlay.bottom + gap);
        attachTimedPillOnMain(overlay, pill, pillLeft, clampMarginToSafe(preferredTop, safe.top, safe.bottom, wh[1]),
                SLOT_FEEDBACK_DISMISS, durationMs, true);
        requestInsetsRelayout(activeService.get(), overlay);
    }

    private static int[] measurePill(TextView pill, int maxW) {
        pill.measure(View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        return new int[] {pill.getMeasuredWidth(), pill.getMeasuredHeight()};
    }

    private static void attachTimedPillOnMain(
            FrameLayout overlay, TextView pill, int left, int top, int slot, long durationMs, boolean isFeedback) {
        addBelowWheel(overlay, pill, newWrapTopLeftLp(left, top));
        if (isFeedback) feedbackPillRef = new WeakReference<>(pill);
        else hintPillRef = new WeakReference<>(pill);
        scheduleSlot(slot, durationMs, () -> {
            dismissPillOnMain(slot, isFeedback);
            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
        });
    }

    private static TextView createStyledPill(
            Context uiCtx, RamblerKeyboardThemeSampler.KeyboardPalette palette,
            float textDip, float hPadDip, float vPadDip, float radiusDip, float elevationDip) {
        TextView pill = new TextView(uiCtx);
        pill.setTextColor(palette.foreground);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, textDip);
        pill.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        int hPad = dpToPx(uiCtx, hPadDip), vPad = dpToPx(uiCtx, vPadDip);
        pill.setPadding(hPad, vPad, hPad, vPad);
        if (elevationDip > 0f) pill.setElevation(dpToPx(uiCtx, elevationDip));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(palette.surface);
        bg.setCornerRadius(dpToPx(uiCtx, radiusDip));
        bg.setStroke(dpToPx(uiCtx, 1f), palette.border);
        pill.setBackground(bg);
        return pill;
    }

    private static void addBelowWheel(FrameLayout overlay, View child, FrameLayout.LayoutParams lp) {
        RamblerRadialWheelView wheel = radialWheelRef.get();
        int wheelIdx = wheel != null ? overlay.indexOfChild(wheel) : -1;
        if (wheelIdx >= 0) overlay.addView(child, wheelIdx, lp);
        else overlay.addView(child, lp);
    }

    private static void dismissFeedbackPillOnMain() { dismissPillOnMain(SLOT_FEEDBACK_DISMISS, true); }

    private static void dismissPillOnMain(int slot, boolean isFeedback) {
        cancelSlot(slot);
        TextView pill = isFeedback ? feedbackPillRef.get() : hintPillRef.get();
        if (isFeedback) feedbackPillRef = new WeakReference<>(null);
        else hintPillRef = new WeakReference<>(null);
        if (pill != null) {
            pill.setVisibility(View.GONE);
            if (pill.getParent() instanceof ViewGroup vg) vg.removeView(pill);
        }
    }

    private static OrbBackspaceChipView createBackspaceChip(final Context uiCtx, RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        OrbBackspaceChipView chip = new OrbBackspaceChipView(uiCtx);
        chip.applyKeyboardPalette(palette);
        chip.setVisibility(View.GONE);
        chip.setListener(new OrbBackspaceChipView.Listener() {
            @Override public void onDeleteOne() { clearEditorTracking(); deleteOneCharacter(activeService.get()); }
            @Override public void onInteractionStart() {
                cancelSlot(SLOT_BS_AUTO_HIDE); cancelSlot(SLOT_POST_EDITOR_SYNC);
                wakeOrbFromIdleDimOnMain(resolveToolbarContext(uiCtx));
            }
            @Override public void onInteractionEnd() {
                if (!isShrunkOrbUnlocked()) return;
                Context ctx = resolveToolbarContext(uiCtx);
                String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(ctx);
                if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)) {
                    syncBackspaceChipOnMain(ctx, false, -1, -1, null);
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                    schedulePostEditorActionSync(ctx);
                    scheduleIdleDimIfEligible(ctx);
                } else if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode) && backspaceChipAutoActive) {
                    EditorTextState state = inspectEditorTextState(activeService.get(), -1, -1, false);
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
            final Context uiCtx, RamblerKeyboardThemeSampler.KeyboardPalette palette, int initialImeAction) {
        OrbSendChipView chip = new OrbSendChipView(uiCtx);
        chip.applyKeyboardPalette(palette);
        chip.setCurrentImeAction(initialImeAction);
        chip.setVisibility(View.GONE);
        chip.setListener(new OrbSendChipView.Listener() {
            @Override public void onInteractionStart() {
                cancelSlot(SLOT_BS_AUTO_HIDE); wakeOrbFromIdleDimOnMain(resolveToolbarContext(uiCtx));
            }
            @Override public void onInteractionCancelled() {
                if (!isShrunkOrbUnlocked()) return;
                Context ctx = resolveToolbarContext(uiCtx);
                if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(
                        RamblerEnhancementsSettings.readOrbBackspaceChipMode(ctx)) && backspaceChipAutoActive) {
                    scheduleBackspaceChipAutoHide();
                } else {
                    scheduleIdleDimIfEligible(ctx);
                }
            }
            @Override public void onSendTapped() {
                InputMethodService service = activeService.get();
                int action = resolveImeAction(service != null ? service.getCurrentInputEditorInfo() : null);
                performEnterOrEditorAction(service);
                showCommandFeedbackPillOnMain(action == EditorInfo.IME_ACTION_SEARCH ? "\ud83d\udd0d Search" : "\u21b5 Enter",
                        null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
                Context ctx = resolveToolbarContext(uiCtx);
                clearEditorTracking();
                String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(ctx);
                if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)) {
                    cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; hideBackspaceChipOnMain();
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
        final boolean canDelete, canSend, unknown;
        EditorTextState(boolean canDelete, boolean canSend, boolean unknown) {
            this.canDelete = canDelete; this.canSend = canSend; this.unknown = unknown;
        }
    }

    private static CharSequence safeReadIcText(InputConnection ic, int kind) {
        try {
            return switch (kind) {
                case 0 -> ic.getSelectedText(0);
                case 1 -> ic.getTextBeforeCursor(1, 0);
                default -> ic.getTextAfterCursor(1, 0);
            };
        } catch (Throwable ignored) {
            return null;
        }
    }

    static EditorTextState inspectEditorTextState(
            InputMethodService service, int hintSelStart, int hintSelEnd, boolean treatCommitMemoryAsText) {
        boolean hasSelectionHint = hintSelStart >= 0 && hintSelEnd >= 0 && hintSelStart != hintSelEnd;
        boolean collapsedHintKnown = hintSelStart >= 0 && hintSelStart == hintSelEnd;
        boolean hasBeforeHint = hintSelStart > 0;
        boolean hintOrCommit = hasSelectionHint || hasBeforeHint || (treatCommitMemoryAsText && lastDictationCommittedInEditor);
        InputConnection ic = null;
        if (service != null) {
            try { ic = service.getCurrentInputConnection(); } catch (Throwable ignored) {}
        }
        if (ic == null) return new EditorTextState(hintOrCommit, hintOrCommit, false);
        if (!collapsedHintKnown) {
            CharSequence selected = safeReadIcText(ic, 0);
            if (selected != null && selected.length() > 0) return new EditorTextState(true, true, false);
        }
        CharSequence before = safeReadIcText(ic, 1);
        if (before != null && before.length() > 0) return new EditorTextState(true, true, false);
        CharSequence after = safeReadIcText(ic, 2);
        if (before == null && after == null) return new EditorTextState(hintOrCommit, hintOrCommit, !hintOrCommit);
        boolean hasBefore = (before == null) && (hasSelectionHint || hasBeforeHint);
        boolean hasAfter = after != null && after.length() > 0;
        if (!hasBefore && !hasAfter && treatCommitMemoryAsText && lastDictationCommittedInEditor) return new EditorTextState(true, true, false);
        return new EditorTextState(hasBefore, hasBefore || hasAfter, false);
    }

    private static boolean hasEligibleWingAction(Context ctx, EditorTextState state) {
        return state.canDelete || (RamblerEnhancementsSettings.readOrbSendChipEnabled(ctx) && state.canSend);
    }

    private static boolean isBackspaceChipTouchActive() {
        OrbBackspaceChipView bsChip = backspaceChipRef.get();
        return bsChip != null && bsChip.isTouchActive();
    }

    private static void onSelectionUpdatedOnMain(int newSelStart, int newSelEnd) {
        if (!isIdleShrunkOrbActive() || isBackspaceChipTouchActive()) return;
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (toolbar == null) return;
        Context uiCtx = toolbar.getContext();
        String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
        if (!isDynamicWingMode(mode)) return;
        OrbBackspaceChipView bsChip = backspaceChipRef.get();
        OrbSendChipView sendChip = sendChipRef.get();
        boolean prevBs = isWingVisiblyActive(bsChip, WING_LEFT), prevSend = isWingVisiblyActive(sendChip, WING_RIGHT);
        EditorTextState state = inspectEditorTextState(activeService.get(), newSelStart, newSelEnd, false);
        boolean isAuto = RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode);
        boolean eligible = hasEligibleWingAction(uiCtx, state);
        if (isAuto && !state.unknown && !eligible) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; }
        syncBackspaceChipOnMain(uiCtx, isAuto && eligible, newSelStart, newSelEnd, state);
        boolean nowBs = isWingVisiblyActive(bsChip, WING_LEFT), nowSend = isWingVisiblyActive(sendChip, WING_RIGHT);
        if (prevBs != nowBs || prevSend != nowSend) {
            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            if ((!prevBs && nowBs) || (!prevSend && nowSend)) wakeOrbFromIdleDimOnMain(uiCtx);
            else if (!nowBs && !nowSend) scheduleIdleDimIfEligible(uiCtx);
        }
    }

    private static void onEditorTappedOnMain() {
        if (!isIdleShrunkOrbActive() || isBackspaceChipTouchActive()) return;
        FrameLayout overlay = overlayContainerRef.get();
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        if (overlay == null || overlay.getVisibility() != View.VISIBLE
                || toolbar == null || toolbar.getVisibility() != View.VISIBLE) return;
        Context uiCtx = toolbar.getContext();
        String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
        if (!isDynamicWingMode(mode)) return;
        OrbBackspaceChipView bsChip = backspaceChipRef.get();
        OrbSendChipView sendChip = sendChipRef.get();
        boolean prevBs = isWingVisiblyActive(bsChip, WING_LEFT), prevSend = isWingVisiblyActive(sendChip, WING_RIGHT);
        long nowMs = SystemClock.uptimeMillis();
        if ((prevBs || prevSend) && lastEditorTapWakeUptimeMs != Long.MIN_VALUE
                && nowMs >= lastEditorTapWakeUptimeMs && (nowMs - lastEditorTapWakeUptimeMs) < EDITOR_TAP_DEBOUNCE_MS) return;
        EditorTextState state = inspectEditorTextState(activeService.get(), lastKnownSelStart, lastKnownSelEnd, false);
        boolean eligible = hasEligibleWingAction(uiCtx, state);
        boolean wakeAuto = RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode) && (eligible || state.unknown);
        if (wakeAuto || eligible) {
            lastEditorTapWakeUptimeMs = nowMs;
            syncBackspaceChipOnMain(uiCtx, wakeAuto, lastKnownSelStart, lastKnownSelEnd, state);
            boolean nowBs = isWingVisiblyActive(bsChip, WING_LEFT), nowSend = isWingVisiblyActive(sendChip, WING_RIGHT);
            if (prevBs != nowBs || prevSend != nowSend) requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            if (nowBs || nowSend) wakeOrbFromIdleDimOnMain(uiCtx);
        }
    }

    private static void schedulePostEditorActionSync(final Context ctx) {
        scheduleSlot(SLOT_POST_EDITOR_SYNC, 90L, () -> {
            if (!isIdleShrunkOrbActive() || isBackspaceChipTouchActive()) return;
            Context uiCtx = resolveToolbarContext(ctx);
            if (uiCtx == null) return;
            String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
            if (!isDynamicWingMode(mode)) return;
            EditorTextState state = inspectEditorTextState(activeService.get(), -1, -1, false);
            if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode)
                    && !state.unknown && !hasEligibleWingAction(uiCtx, state)) {
                cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false;
            }
            syncBackspaceChipOnMain(uiCtx, false, -1, -1, state);
            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            scheduleIdleDimIfEligible(uiCtx);
        });
    }

    /** Immediately applies the persisted Floating Voice Toolbar button order to any live overlay. */
    public static void refreshToolbarButtonOrderFromSettings(Context context) {
        if (context == null || !floatingModeActive) return;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        runOnMain(() -> {
            RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
            if (tb != null && floatingModeActive) {
                tb.exitReorderMode();
                tb.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(
                        RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(appCtx)));
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            }
        });
    }

    /** Refreshes the active Orb idle-dim alpha/timer after changing the Dim Level slider in Settings. */
    public static void refreshIdleDimFromSettings(Context context) {
        if (context == null || !floatingModeActive) return;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        runOnMain(() -> { if (floatingModeActive) wakeOrbFromIdleDimOnMain(appCtx); });
    }

    private static void syncBackspaceChipOnFocusOrTransitionOnMain(Context uiCtx) {
        if (uiCtx != null && isIdleShrunkOrbActive()
                && RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(
                        RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx))) {
            EditorTextState state = inspectEditorTextState(activeService.get(), lastKnownSelStart, lastKnownSelEnd, true);
            syncBackspaceChipOnMain(uiCtx, !state.unknown && hasEligibleWingAction(uiCtx, state), lastKnownSelStart, lastKnownSelEnd, state);
            return;
        }
        syncBackspaceChipOnMain(uiCtx, false);
    }

    private static void syncBackspaceChipOnMain(Context uiCtx, boolean triggerAutoShow) {
        syncBackspaceChipOnMain(uiCtx, triggerAutoShow, lastKnownSelStart, lastKnownSelEnd, null);
    }

    private static void syncBackspaceChipOnMain(
            Context uiCtx, boolean triggerAutoShow, int hintSelStart, int hintSelEnd, EditorTextState precomputedState) {
        OrbBackspaceChipView chip = backspaceChipRef.get();
        OrbSendChipView sendChip = sendChipRef.get();
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        FrameLayout overlay = overlayContainerRef.get();
        if (chip == null || toolbar == null || overlay == null) return;
        if (!isShrunkOrbUnlocked()) { hideBackspaceChipOnMain(); return; }
        String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
        if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF.equals(mode)) {
            cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; hideBackspaceChipOnMain(); return;
        }
        boolean sendSettingOn = sendChip != null && RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx);
        boolean reduceMotion = RamblerWaveformPrimitives.isReduceMotion(uiCtx);
        boolean showBackspace = false, showSend = false;
        if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS.equals(mode)) {
            cancelSlot(SLOT_BS_AUTO_HIDE);
            showBackspace = true; showSend = sendSettingOn;
        } else if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)) {
            cancelSlot(SLOT_BS_AUTO_HIDE);
            if (activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE) {
                EditorTextState state = precomputedState != null ? precomputedState
                        : inspectEditorTextState(activeService.get(), hintSelStart, hintSelEnd, true);
                showBackspace = state.unknown || state.canDelete;
                showSend = sendSettingOn && (state.unknown || state.canSend);
            }
        } else if (activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) {
            cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false;
        } else {
            if (triggerAutoShow) {
                backspaceChipAutoActive = true; scheduleBackspaceChipAutoHide(); wakeOrbFromIdleDimOnMain(uiCtx);
            }
            if (backspaceChipAutoActive) {
                EditorTextState state = precomputedState != null ? precomputedState
                        : inspectEditorTextState(activeService.get(), hintSelStart, hintSelEnd, true);
                if (state.unknown || lastDictationCommittedInEditor) {
                    showBackspace = true; showSend = sendSettingOn;
                } else {
                    showBackspace = state.canDelete; showSend = sendSettingOn && state.canSend;
                    if (!showBackspace && !showSend) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; }
                }
            }
        }
        if (!showBackspace && !showSend) {
            animateWingViewOnMain(chip, WING_LEFT, false, reduceMotion);
            animateWingViewOnMain(sendChip, WING_RIGHT, false, reduceMotion);
            return;
        }
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), overlay));
        if (showSend && sendChip != null) {
            InputMethodService ims = activeService.get();
            EditorInfo liveInfo = ims != null ? ims.getCurrentInputEditorInfo() : null;
            if (liveInfo != null) sendChip.setCurrentImeAction(resolveImeAction(liveInfo));
        }
        Rect orbRect = computeWidgetBoundsInOverlay(toolbar);
        if (showBackspace) {
            positionWingChipOnMain(uiCtx, orbRect, chip, chip.getPreferredSizePx(), true, safe);
            animateWingViewOnMain(chip, WING_LEFT, true, reduceMotion);
        } else {
            animateWingViewOnMain(chip, WING_LEFT, false, reduceMotion);
        }
        if (showSend && sendChip != null) {
            positionWingChipOnMain(uiCtx, orbRect, sendChip, sendChip.getPreferredSizePx(), false, safe);
            animateWingViewOnMain(sendChip, WING_RIGHT, true, reduceMotion);
        } else {
            animateWingViewOnMain(sendChip, WING_RIGHT, false, reduceMotion);
        }
    }

    private static void animateWingViewOnMain(final View wing, final int side, final boolean show, boolean reduceMotion) {
        if (wing == null) return;
        final WingState st = WINGS[side];
        boolean isLeftWing = (side == WING_LEFT);
        boolean canAnimate = !reduceMotion && wing.isAttachedToWindow();
        if (show) {
            boolean wasVisibleAndActive = wing.getVisibility() == View.VISIBLE && !st.hiding;
            if (wasVisibleAndActive && st.blooming) {
                if (canAnimate) return;
                st.blooming = false; st.animGen++; resetWingView(wing, false);
                return;
            }
            if (wasVisibleAndActive) {
                if (wing.getTranslationX() != 0f) wing.setTranslationX(0f);
                if (wing.getScaleX() != 1f || wing.getScaleY() != 1f) { wing.setScaleX(1f); wing.setScaleY(1f); }
                if (wing.getAlpha() < 0.05f) { wing.animate().cancel(); wing.setAlpha(1f); }
                return;
            }
            st.hiding = false;
            final int gen = ++st.animGen;
            wing.setVisibility(View.VISIBLE);
            if (!canAnimate) { st.blooming = false; resetWingView(wing, false); return; }
            int size = wing.getWidth() > 0 ? wing.getWidth() : dpToPx(wing.getContext(), 40f);
            st.blooming = true;
            wing.animate().cancel();
            wing.setTranslationX((isLeftWing ? 1f : -1f) * size * 0.45f);
            wing.setScaleX(0.68f); wing.setScaleY(0.68f); wing.setAlpha(0f);
            wing.animate().translationX(0f).scaleX(1f).scaleY(1f).alpha(1f).setDuration(isLeftWing ? 165L : 180L)
                    .withEndAction(() -> {
                        if (st.animGen == gen) st.blooming = false;
                        requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                    }).start();
        } else {
            if (wing instanceof BaseOverlayControlView ctrl) ctrl.cancelInteractions();
            if (wing.getVisibility() != View.VISIBLE) { st.hiding = false; st.blooming = false; resetWingView(wing, false); return; }
            if (st.hiding && canAnimate) return;
            st.hiding = true; st.blooming = false;
            final int gen = ++st.animGen;
            if (!canAnimate) { resetWingView(wing, true); st.hiding = false; return; }
            int size = wing.getWidth() > 0 ? wing.getWidth() : dpToPx(wing.getContext(), 40f);
            wing.animate().cancel();
            wing.animate().translationX((isLeftWing ? 1f : -1f) * size * 0.42f).scaleX(0.68f).scaleY(0.68f).alpha(0f).setDuration(130L)
                    .withEndAction(() -> { if (st.animGen == gen) { st.hiding = false; resetWingView(wing, true); } }).start();
        }
    }

    private static void positionWingChipOnMain(
            Context uiCtx, Rect orbRect, View wing, int chipSize, boolean isLeftWing, RectF safe) {
        int safeLeft = Math.round(safe.left), safeTop = Math.round(safe.top),
                safeRight = Math.round(safe.right), safeBottom = Math.round(safe.bottom);
        int maxLeft = Math.max(safeLeft, safeRight - chipSize), maxTop = Math.max(safeTop, safeBottom - chipSize);
        int centerTop = RamblerWaveformPrimitives.clampInt(Math.round(orbRect.centerY() - chipSize * 0.5f), safeTop, maxTop);
        int diagOverlap = dpToPx(uiCtx, 2f);
        int diagTop = (orbRect.top - chipSize + diagOverlap >= safeTop) ? (orbRect.top - chipSize + diagOverlap)
                : RamblerWaveformPrimitives.clampInt(orbRect.bottom - diagOverlap, safeTop, maxTop);
        boolean fitsBeside = isLeftWing ? (orbRect.left - chipSize >= safeLeft) : (orbRect.right + chipSize <= safeRight);
        int left = fitsBeside ? (isLeftWing ? orbRect.left - chipSize : orbRect.right)
                : (isLeftWing ? RamblerWaveformPrimitives.clampInt(safeLeft, safeLeft, maxLeft) : maxLeft);
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(wing);
        lp.width = chipSize; lp.height = chipSize; lp.leftMargin = left; lp.topMargin = fitsBeside ? centerTop : diagTop;
        wing.setLayoutParams(lp);
    }

    private static void hideBackspaceChipOnMain() {
        WINGS[WING_LEFT].reset(true); WINGS[WING_RIGHT].reset(true);
        hideWingChip(backspaceChipRef.get()); hideWingChip(sendChipRef.get());
    }

    private static void hideWingChip(BaseOverlayControlView chip) {
        if (chip != null) { chip.cancelInteractions(); resetWingView(chip, true); }
    }

    private static void resetWingView(View wing, boolean hide) {
        wing.animate().cancel();
        wing.setTranslationX(0f); wing.setScaleX(1f); wing.setScaleY(1f); wing.setAlpha(1f);
        if (hide) wing.setVisibility(View.GONE);
    }

    private static void scheduleBackspaceChipAutoHide() {
        scheduleSlot(SLOT_BS_AUTO_HIDE, BACKSPACE_CHIP_AUTO_HIDE_MS, () -> {
            backspaceChipAutoActive = false; hideBackspaceChipOnMain();
            requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
            if (tb != null) scheduleIdleDimIfEligible(tb.getContext());
        });
    }

    private static RamblerKeyboardThemeSampler.KeyboardPalette sampleKeyboardPaletteFromWindow(
            Context uiCtx, Window window, Boolean forcedDarkMode, boolean allowHiddenRoot) {
        return RamblerKeyboardThemeSampler.sampleFromInputView(
                uiCtx, findPrimaryInputView(window), forcedDarkMode, allowHiddenRoot);
    }

    private static View findPrimaryInputView(Window window) {
        if (window != null && window.findViewById(android.R.id.inputArea) instanceof ViewGroup inputArea) {
            View fallback = null;
            for (int i = 0; i < inputArea.getChildCount(); i++) {
                View child = inputArea.getChildAt(i);
                if (child == null || FLOATING_OVERLAY_TAG.equals(child.getTag())) continue;
                if (child.getVisibility() == View.VISIBLE) return child;
                if (fallback == null) fallback = child;
            }
            if (fallback != null) return fallback;
        }
        return hiddenGboardInputView.get();
    }

    private static void applyPaletteToActiveOverlayViews(RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        if (palette == null) return;
        activeKeyboardPalette = palette;
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (tb != null) tb.applyKeyboardPalette(palette);
        RamblerRadialWheelView wheel = radialWheelRef.get(); if (wheel != null) wheel.applyKeyboardPalette(palette);
        BaseOverlayControlView ctrl;
        if ((ctrl = backspaceChipRef.get()) != null) ctrl.applyKeyboardPalette(palette);
        if ((ctrl = sendChipRef.get()) != null) ctrl.applyKeyboardPalette(palette);
        if ((ctrl = edgeHandleRef.get()) != null) ctrl.applyKeyboardPalette(palette);
    }

    private static RamblerKeyboardThemeSampler.KeyboardPalette resolveCurrentPalette(Context ctx) {
        RamblerKeyboardThemeSampler.KeyboardPalette cached = activeKeyboardPalette;
        return cached != null ? cached : RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
    }

    private static RamblerVoiceOrbLanguageBridge.LanguageOption matchLanguageOption(
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> enabled, String rawQuery) {
        String q = rawQuery.trim().toLowerCase(Locale.US);
        boolean wantMixed = q.contains("mixed") || q.contains("banglish")
                || q.contains("translit") || q.contains("phonetic") || q.contains("abc");
        boolean wantBangla = !wantMixed && (q.equals("bn") || q.equals("bn-bd") || q.equals("bn-in")
                || q.equals("bangla") || q.equals("bengali") || q.contains("\u09ac\u09be\u0982\u09b2\u09be"));
        boolean wantEnglish = !wantMixed && !wantBangla && (q.equals("en") || q.startsWith("en-")
                || q.equals("english") || q.equals("us") || q.equals("uk"));
        if (wantMixed || wantBangla || wantEnglish) {
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : enabled) {
                if (opt != null && ((wantMixed && isMixedBanglaOption(opt))
                        || (wantBangla && isPureBanglaOption(opt)) || (wantEnglish && isEnglishOption(opt)))) {
                    return opt;
                }
            }
            return null;
        }
        for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : enabled) {
            if (opt == null) continue;
            String tag = opt.languageTag.toLowerCase(Locale.US).replace('_', '-');
            if (tag.equals(q) || tag.startsWith(q + "-")
                    || opt.badge.toLowerCase(Locale.US).equals(q)
                    || opt.displayName.toLowerCase(Locale.US).contains(q)) {
                return opt;
            }
        }
        return null;
    }

    private static boolean isMixedBanglaOption(RamblerVoiceOrbLanguageBridge.LanguageOption opt) {
        String loc = opt.languageTag.toLowerCase(Locale.US).replace('_', '-');
        String lay = opt.layoutId.toLowerCase(Locale.US);
        String disp = opt.displayName.toLowerCase(Locale.US);
        boolean isBanglaFamily = loc.equals("bn") || loc.startsWith("bn-") || lay.contains("bengali") || lay.contains("bangla");
        return opt.badge.contains("\u2192") || disp.contains("mixed") || disp.contains("\u2192")
                || lay.contains("translit") || lay.contains("bengali_latin") || lay.contains("bangla_latin") || lay.contains("phonetic")
                || loc.equals("bn-xu") || loc.startsWith("bn-xu-") || loc.equals("bn-xa") || loc.startsWith("bn-xa-")
                || (isBanglaFamily && (loc.contains("-latn") || lay.equals("qwerty") || lay.contains("|qwerty") || lay.contains("qwerty|")));
    }

    private static boolean isPureBanglaOption(RamblerVoiceOrbLanguageBridge.LanguageOption opt) {
        if (isMixedBanglaOption(opt)) return false;
        String loc = opt.languageTag.toLowerCase(Locale.US).replace('_', '-');
        String lay = opt.layoutId.toLowerCase(Locale.US);
        return loc.equals("bn") || loc.startsWith("bn-") || lay.contains("bengali")
                || lay.contains("bangla") || opt.badge.contains("\u09ac\u09be\u0982");
    }

    private static boolean isEnglishOption(RamblerVoiceOrbLanguageBridge.LanguageOption opt) {
        String loc = opt.languageTag.toLowerCase(Locale.US).replace('_', '-');
        return loc.equals("en") || loc.startsWith("en-")
                || "EN".equalsIgnoreCase(opt.badge) || "US".equalsIgnoreCase(opt.badge)
                || "UK".equalsIgnoreCase(opt.badge) || opt.displayName.toLowerCase(Locale.US).contains("english");
    }

    private static void notifyVoiceCommandEditorChangedSafely(EditorInfo info) {
        try { RamblerVoiceCommandRuntime.onEditorFieldChanged(info); } catch (Throwable ignored) {}
    }

    // ---- Dictation, Settings Launch, InputConnection, & Native Bridge Helpers ----

    private interface IntentFactory { Intent create(Context ctx); }

    private static Intent buildGboardSettingsIntent(Context context, String action) {
        Intent intent = action != null ? new Intent(action) : new Intent();
        if (context != null && context.getPackageName() != null) {
            intent.setClassName(context.getPackageName(), GBOARD_SETTINGS_ACTIVITY);
        }
        // Omit SINGLE_TOP so Android recreates SettingsActivity at Home even after "+ Langs".
        return intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    }

    static Intent buildOpenGboardMainSettingsIntent(Context context) { return buildGboardSettingsIntent(context, Intent.ACTION_MAIN); }

    static Intent buildOpenRamblerEnhancementsHubIntent(Context context) {
        return new Intent(context, RamblerEnhancementsActivity.class).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    }

    static Intent buildOpenRamblerOrbSettingsIntent(Context context) {
        return buildOpenRamblerEnhancementsHubIntent(context)
                .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_VOICE_ORB);
    }

    static Intent buildOpenConfiguredSettingsIntent(Context context) {
        String target = RamblerEnhancementsSettings.readOrbSettingsTarget(context);
        if (RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS.equals(target)) return buildOpenRamblerEnhancementsHubIntent(context);
        if (RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB.equals(target)) return buildOpenRamblerOrbSettingsIntent(context);
        return buildOpenGboardMainSettingsIntent(context);
    }

    static Intent buildOpenGboardLanguageSettingsIntent(Context context) { return buildGboardSettingsIntent(context, ACTION_IME_LANGUAGE_SETTINGS); }

    static boolean openConfiguredSettings(Context context) {
        return launchSettingsIntent(context, RamblerVoiceOrbRuntime::buildOpenConfiguredSettingsIntent,
                RamblerVoiceOrbRuntime::buildOpenRamblerEnhancementsHubIntent, true, "Failed to open configured Settings destination");
    }

    static boolean openRamblerOrbSettings(Context context) {
        return launchSettingsIntent(context, RamblerVoiceOrbRuntime::buildOpenRamblerOrbSettingsIntent,
                null, false, "Failed to open Rambler Orb Settings");
    }

    static boolean openGboardLanguageSettings(Context context) {
        return launchSettingsIntent(context, RamblerVoiceOrbRuntime::buildOpenGboardLanguageSettingsIntent,
                ctx -> buildGboardSettingsIntent(ctx, null), false, "Failed to open Gboard Language Settings");
    }

    private static boolean launchSettingsIntent(
            Context context, IntentFactory primaryFactory, IntentFactory fallbackFactory,
            boolean skipFallbackIfHub, String errorMsg) {
        Context launchCtx = context != null ? context : activeService.get();
        if (launchCtx == null) return false;
        try {
            Intent intent = primaryFactory.create(launchCtx);
            ActivityLaunchHook hook = testActivityLaunchHook;
            if (hook != null) return hook.launch(launchCtx, intent);
            try {
                launchCtx.startActivity(intent);
                return true;
            } catch (Throwable primaryErr) {
                if (fallbackFactory != null) {
                    String cls = intent.getComponent() != null ? intent.getComponent().getClassName() : null;
                    if (!skipFallbackIfHub || !RamblerEnhancementsActivity.class.getName().equals(cls)) {
                        launchCtx.startActivity(fallbackFactory.create(launchCtx));
                        return true;
                    }
                }
                throw primaryErr;
            }
        } catch (Throwable err) {
            logWarningSafely(errorMsg, err);
            return false;
        }
    }

    static void triggerDictationToggle(Context ctx) {
        try {
            if (ctx != null && RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) {
                InputMethodService liveIms = activeService.get();
                if (liveIms != null) {
                    RamblerOfflineVoiceController.toggleOrStart(ctx, liveIms);
                } else {
                    RamblerOfflineVoiceController.toggleOrStartFromMic(ctx);
                }
                return;
            }
            if (ctx != null && RamblerEnhancementsSettings.readDirectAsrEnabled(ctx)) {
                InputMethodService liveIms = activeService.get();
                if (liveIms != null) {
                    RamblerDirectAsrController.toggleOrStart(ctx, liveIms, RamblerEnhancementsSettings.buildDirectAsrControllerConfig(ctx));
                    return;
                }
            }
            RamblerSpacebarTrigger.toggleRamblerDictation(ctx);
        } catch (Throwable err) {
            logWarningSafely("Failed to trigger dictation toggle from floating toolbar", err);
        }
    }

    static void deleteOneCharacter(InputMethodService service) {
        InputConnection ic = service != null ? safeInputConnection(service) : null;
        if (ic == null) return;
        try {
            CharSequence selected = ic.getSelectedText(0);
            if (selected != null && selected.length() > 0) ic.commitText("", 1);
            else if (!ic.deleteSurroundingTextInCodePoints(1, 0)) ic.deleteSurroundingText(1, 0);
        } catch (Throwable err) {
            logWarningSafely("Backspace action failed", err);
        }
    }

    static void performEnterOrEditorAction(InputMethodService service) {
        InputConnection ic = service != null ? safeInputConnection(service) : null;
        if (ic == null) return;
        try {
            EditorInfo info = service.getCurrentInputEditorInfo();
            int action = resolveImeAction(info);
            boolean noEnterAction = info != null && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
            if (!noEnterAction && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                ic.performEditorAction(action);
            } else {
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
        } catch (Throwable err) {
            logWarningSafely("Enter/Send action failed", err);
        }
    }

    private static InputConnection safeInputConnection(InputMethodService service) {
        try { return service.getCurrentInputConnection(); } catch (Throwable ignored) { return null; }
    }

    private static int resolveImeAction(EditorInfo info) {
        return (info == null || (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0)
                ? EditorInfo.IME_ACTION_NONE : (info.imeOptions & EditorInfo.IME_MASK_ACTION);
    }

    private static void scheduleAutoStartIfEnabled(final Context ctx) {
        cancelSlot(SLOT_AUTO_START);
        if (ctx == null || !RamblerEnhancementsSettings.readFloatingToolbarAutoStart(ctx)
                || RamblerDirectAsrController.isActive()
                || RamblerOfflineVoiceController.isSessionActive()
                || RamblerSpacebarTrigger.isRamblerDictationActive(ctx)) return;
        scheduleSlot(SLOT_AUTO_START, AUTO_START_DELAY_MS, () -> {
            if (floatingModeActive && !RamblerDirectAsrController.isActive()
                    && !RamblerOfflineVoiceController.isSessionActive()
                    && !RamblerSpacebarTrigger.isRamblerDictationActive(ctx)) {
                triggerDictationToggle(ctx);
            }
        });
    }

    private static NativeAccessoryBridge resolveAccessoryBridge(
            Context ctx, String notifClassName, String isMethodName, String endMethodName) {
        ClassLoader loader = (ctx != null && ctx.getClassLoader() != null)
                ? ctx.getClassLoader() : RamblerVoiceOrbRuntime.class.getClassLoader();
        NativeAccessoryBridge cached = cachedAccessoryBridge;
        if (cached != null && cached.matches(loader, notifClassName, isMethodName, endMethodName)) return cached;
        Method isM = null, endM = null;
        try {
            Class<?> notifClass = Class.forName(notifClassName, false, loader);
            isM = notifClass.getDeclaredMethod(isMethodName); isM.setAccessible(true);
            endM = notifClass.getDeclaredMethod(endMethodName); endM.setAccessible(true);
        } catch (Throwable ignored) {
            isM = null; endM = null;
        }
        cached = new NativeAccessoryBridge(loader, notifClassName, isMethodName, endMethodName, isM, endM);
        cachedAccessoryBridge = cached;
        return cached;
    }

    private static void endNativeRamblerAccessoryModeIfNeeded(Context ctx) {
        String notifClassName = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS;
        String isMethod = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD;
        String endMethod = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD;
        if (notifClassName == null || notifClassName.isEmpty() || isMethod == null || isMethod.isEmpty()
                || endMethod == null || endMethod.isEmpty()) return;
        NativeAccessoryBridge bridge = resolveAccessoryBridge(ctx, notifClassName, isMethod, endMethod);
        if (bridge.isRamblerMethod == null || bridge.endRamblerMethod == null) return;
        try {
            if (Boolean.TRUE.equals(bridge.isRamblerMethod.invoke(null))) bridge.endRamblerMethod.invoke(null);
        } catch (Throwable ignored) {}
    }

    private static void syncActiveLanguageBadge(
            Context ctx, RamblerFloatingVoiceToolbarView toolbar, OrbEdgeHandleView edgeHandle) {
        if (toolbar == null && edgeHandle == null) return;
        String resolvedBadge = null;
        RamblerVoiceOrbLanguageBridge.LanguageOption active = RamblerVoiceOrbLanguageBridge.getActiveLanguage(ctx);
        if (active != null && !active.badge.isEmpty()) resolvedBadge = active.badge;
        else {
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> enabled = RamblerVoiceOrbLanguageBridge.getEnabledLanguages(ctx);
            if (!enabled.isEmpty() && !enabled.get(0).badge.isEmpty()) resolvedBadge = enabled.get(0).badge;
        }
        if (resolvedBadge != null) {
            if (toolbar != null) toolbar.setActiveLanguageBadge(resolvedBadge);
            if (edgeHandle != null) edgeHandle.setActiveLanguageBadge(resolvedBadge);
        }
    }

    // ---- Layout, Bounds, Pending Slot, & Safe Area Helpers ----

    private static void attachDecorLayoutListener(View decorView) {
        detachDecorLayoutListener();
        if (decorView == null) return;
        decorLayoutListener = (v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (!floatingModeActive || (right - left == oldRight - oldLeft && bottom - top == oldBottom - oldTop)) return;
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (toolbar != null) {
                repositionOverlayWidgetsOnMain(resolveUiContext(v, activeService.get(), toolbar.getContext()), v, toolbar, false);
                requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
            }
        };
        decorView.addOnLayoutChangeListener(decorLayoutListener);
        observedDecorRef = new WeakReference<>(decorView);
    }

    private static void detachDecorLayoutListener() {
        View decor = observedDecorRef.get();
        View.OnLayoutChangeListener listener = decorLayoutListener;
        observedDecorRef = new WeakReference<>(null);
        decorLayoutListener = null;
        if (decor != null && listener != null) {
            try { decor.removeOnLayoutChangeListener(listener); } catch (Throwable ignored) {}
        }
    }

    private static void applySavedPositionToWidget(Context uiCtx, RamblerFloatingVoiceToolbarView toolbar, RectF safe) {
        int[] pref = new int[2];
        toolbar.computePreferredSizePx(pref);
        int[] pos = computeInitialWidgetMargins(uiCtx, toolbar.isShrunk(), pref[0], pref[1], safe);
        placeToolbarOnMain(toolbar, pos[0], pos[1], safe);
    }

    private static int[] computeInitialWidgetMargins(Context uiCtx, boolean shrunk, int widgetW, int widgetH, RectF safe) {
        float xFrac = shrunk ? RamblerEnhancementsSettings.readFloatingOrbXFrac(uiCtx) : -1f;
        float yFrac = shrunk ? RamblerEnhancementsSettings.readFloatingOrbYFrac(uiCtx) : -1f;
        if (!shrunk || xFrac < 0f || yFrac < 0f) {
            xFrac = RamblerEnhancementsSettings.readFloatingToolbarXFrac(uiCtx);
            yFrac = RamblerEnhancementsSettings.readFloatingToolbarYFrac(uiCtx);
        }
        return new int[] {
                marginFromFraction(xFrac, safe.left, safe.width(), widgetW),
                marginFromFraction(yFrac, safe.top, safe.height(), widgetH)
        };
    }

    private static int marginFromFraction(float frac, float safeStart, float safeSpan, int widgetSize) {
        return Math.round(safeStart + RamblerWaveformPrimitives.clamp(frac, 0f, 1f) * Math.max(0f, safeSpan - widgetSize));
    }

    private static void persistWidgetFraction(
            Context uiCtx, int leftPx, int topPx, int widgetW, int widgetH, RectF safe, boolean isShrunkOrb) {
        float availX = Math.max(0f, safe.width() - widgetW), availY = Math.max(0f, safe.height() - widgetH);
        float xFrac = availX > 1f ? RamblerWaveformPrimitives.clamp((leftPx - safe.left) / availX, 0f, 1f) : 0.5f;
        float yFrac = availY > 1f ? RamblerWaveformPrimitives.clamp((topPx - safe.top) / availY, 0f, 1f) : 0.5f;
        if (isShrunkOrb) RamblerEnhancementsSettings.writeFloatingOrbPosition(uiCtx, xFrac, yFrac);
        else RamblerEnhancementsSettings.writeFloatingToolbarPosition(uiCtx, xFrac, yFrac);
    }

    static RectF computeSafeBounds(Context ctx, View decorView) {
        int width = decorView != null ? viewDim(decorView.getWidth(), decorView.getMeasuredWidth()) : 0;
        int height = decorView != null ? viewDim(decorView.getHeight(), decorView.getMeasuredHeight()) : 0;
        if ((width <= 0 || height <= 0) && ctx != null && ctx.getResources() != null) {
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            if (width <= 0) width = dm.widthPixels;
            if (height <= 0) height = dm.heightPixels;
        }
        if (width <= 0) width = dpToPx(ctx, 360f);
        if (height <= 0) height = dpToPx(ctx, 640f);
        int insetL = dpToPx(ctx, 4f), insetT = dpToPx(ctx, 24f), insetR = dpToPx(ctx, 4f), insetB = dpToPx(ctx, 20f);
        if (decorView != null) {
            try {
                WindowInsets wi = decorView.getRootWindowInsets();
                if (wi != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        int[] sys = Api30InsetsHelper.readSystemAndCutoutInsets(wi);
                        insetL = Math.max(insetL, sys[0]); insetT = Math.max(insetT, sys[1]);
                        insetR = Math.max(insetR, sys[2]); insetB = Math.max(insetB, sys[3]);
                    } else {
                        @SuppressWarnings("deprecation") int sysL = wi.getSystemWindowInsetLeft();
                        @SuppressWarnings("deprecation") int sysT = wi.getSystemWindowInsetTop();
                        @SuppressWarnings("deprecation") int sysR = wi.getSystemWindowInsetRight();
                        @SuppressWarnings("deprecation") int sysB = wi.getSystemWindowInsetBottom();
                        insetL = Math.max(insetL, sysL); insetT = Math.max(insetT, sysT);
                        insetR = Math.max(insetR, sysR); insetB = Math.max(insetB, sysB);
                    }
                }
            } catch (Throwable ignored) {}
        }
        float left = Math.min(insetL, width * 0.25f), top = Math.min(insetT, height * 0.25f);
        return new RectF(left, top, Math.max(left + 1f, width - Math.min(insetR, width * 0.25f)),
                Math.max(top + 1f, height - Math.min(insetB, height * 0.25f)));
    }

    private static Rect computeWidgetBoundsInOverlay(View widget) {
        int prefW, prefH;
        if (widget instanceof RamblerFloatingVoiceToolbarView toolbar) {
            int[] pref = new int[2]; toolbar.computePreferredSizePx(pref); prefW = pref[0]; prefH = pref[1];
        } else if (widget instanceof OrbEdgeHandleView handle) {
            prefW = handle.getPreferredWidthPx(); prefH = handle.getPreferredHeightPx();
        } else {
            prefW = widget.getMeasuredWidth(); prefH = widget.getMeasuredHeight();
        }
        boolean layoutPending = widget.isLayoutRequested();
        int w = (!layoutPending && widget.getWidth() > 0) ? widget.getWidth() : prefW;
        int h = (!layoutPending && widget.getHeight() > 0) ? widget.getHeight() : prefH;
        ViewGroup.LayoutParams rawLp = widget.getLayoutParams();
        int left = (rawLp instanceof ViewGroup.MarginLayoutParams mlp ? mlp.leftMargin : widget.getLeft()) + Math.round(widget.getTranslationX());
        int top = (rawLp instanceof ViewGroup.MarginLayoutParams mlp ? mlp.topMargin : widget.getTop()) + Math.round(widget.getTranslationY());
        return new Rect(left, top, left + w, top + h);
    }

    private static Rect computeWidgetBoundsInDecor(FrameLayout overlay, View widget) {
        Rect inOverlay = computeWidgetBoundsInOverlay(widget);
        inOverlay.offset(overlay.getLeft(), overlay.getTop());
        return inOverlay;
    }

    private static Rect computeChildBoundsInDecor(FrameLayout overlay, View child, boolean ignoreTranslation) {
        boolean layoutPending = child.isLayoutRequested();
        int w = (!layoutPending && child.getWidth() > 0) ? child.getWidth() : child.getMeasuredWidth();
        int h = (!layoutPending && child.getHeight() > 0) ? child.getHeight() : child.getMeasuredHeight();
        ViewGroup.LayoutParams rawLp = child.getLayoutParams();
        if (w <= 0 && rawLp != null && rawLp.width > 0) w = rawLp.width;
        if (h <= 0 && rawLp != null && rawLp.height > 0) h = rawLp.height;
        if (w <= 0 || h <= 0) return new Rect();
        boolean useMargins = rawLp instanceof ViewGroup.MarginLayoutParams mlp
                && (layoutPending || (child.getLeft() == 0 && child.getTop() == 0 && (mlp.leftMargin != 0 || mlp.topMargin != 0)));
        int left = overlay.getLeft() + (useMargins ? ((ViewGroup.MarginLayoutParams) rawLp).leftMargin : child.getLeft());
        int top = overlay.getTop() + (useMargins ? ((ViewGroup.MarginLayoutParams) rawLp).topMargin : child.getTop());
        if (!ignoreTranslation) { left += Math.round(child.getTranslationX()); top += Math.round(child.getTranslationY()); }
        return new Rect(left, top, left + w, top + h);
    }

    private static Rect expandAndClampRect(Rect raw, int padPx, int maxW, int maxH) {
        if (raw == null || raw.isEmpty()) return new Rect();
        int l = Math.max(0, raw.left - padPx), t = Math.max(0, raw.top - padPx),
                r = Math.min(maxW, raw.right + padPx), b = Math.min(maxH, raw.bottom + padPx);
        return (r > l && b > t) ? new Rect(l, t, r, b) : new Rect();
    }

    private static void unionVisibleChildIntoInsets(
            FrameLayout overlay, View child, int padPx, int decorWidth, int decorHeight,
            Region touchableRegion, Rect unionEnvelope, boolean ignoreTranslation) {
        if (child == null || child.getVisibility() != View.VISIBLE) return;
        Rect expanded = expandAndClampRect(computeChildBoundsInDecor(overlay, child, ignoreTranslation), padPx, decorWidth, decorHeight);
        if (expanded.isEmpty()) return;
        if (touchableRegion != null) touchableRegion.op(expanded, Region.Op.UNION);
        LAST_TOUCHABLE_RECTS.add(new Rect(expanded));
        unionEnvelope.union(expanded);
    }

    private static FrameLayout.LayoutParams ensureWidgetLayoutParams(View widget) {
        if (widget.getLayoutParams() instanceof FrameLayout.LayoutParams flp) {
            flp.gravity = Gravity.TOP | Gravity.LEFT;
            return flp;
        }
        return newWrapTopLeftLp(0, 0);
    }

    private static FrameLayout.LayoutParams newWrapTopLeftLp(int left, int top) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT; lp.leftMargin = left; lp.topMargin = top;
        return lp;
    }

    private static void placeToolbarOnMain(RamblerFloatingVoiceToolbarView toolbar, int left, int top, RectF safe) {
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        lp.leftMargin = left; lp.topMargin = top;
        toolbar.setLayoutParams(lp);
        toolbar.setTranslationX(0f); toolbar.setTranslationY(0f); toolbar.setDragBounds(safe);
    }

    private static int clampMarginToSafe(int value, float safeStart, float safeEnd, int size) {
        int min = Math.round(safeStart);
        return RamblerWaveformPrimitives.clampInt(value, min, Math.max(min, Math.round(safeEnd) - size));
    }

    private static int viewDim(int actual, int measured) { return actual > 0 ? actual : measured; }

    private static View findFloatingOverlay(ViewGroup decorView) {
        for (int i = 0; i < decorView.getChildCount(); i++) {
            View child = decorView.getChildAt(i);
            if (child != null && FLOATING_OVERLAY_TAG.equals(child.getTag())) return child;
        }
        return null;
    }

    private static Window resolveWindow(InputMethodService service) {
        Dialog dialog = service != null ? service.getWindow() : null;
        return dialog != null ? dialog.getWindow() : null;
    }

    private static View resolveDecorView(InputMethodService service, View fallbackView) {
        if (service != null) {
            try {
                Window window = resolveWindow(service);
                if (window != null && window.getDecorView() != null) return window.getDecorView();
            } catch (Throwable ignored) {}
        }
        return fallbackView != null ? fallbackView.getRootView() : null;
    }

    private static void requestInsetsRelayout(InputMethodService service, View view) {
        try {
            if (view != null) {
                view.requestLayout();
                if (view.getParent() instanceof View pv) pv.requestLayout();
            }
            View decor = resolveDecorView(service, view);
            if (decor != null) decor.requestLayout();
        } catch (Throwable ignored) {}
    }

    private static void scheduleSlot(int slot, long delayMs, Runnable body) {
        cancelSlot(slot);
        Runnable task = () -> { PENDING_SLOTS[slot] = null; body.run(); };
        PENDING_SLOTS[slot] = task;
        if (delayMs <= 0L) MAIN_HANDLER.post(task);
        else MAIN_HANDLER.postDelayed(task, delayMs);
    }

    private static void cancelSlot(int slot) {
        Runnable r = PENDING_SLOTS[slot]; PENDING_SLOTS[slot] = null;
        if (r != null) MAIN_HANDLER.removeCallbacks(r);
    }

    private static void cancelAllPendingRunnables() {
        for (int i = 0; i < PENDING_SLOTS.length; i++) cancelSlot(i);
        cancelPostLanguageSwitchPasses();
    }

    private static void captureActiveService(Object receiver) {
        if (receiver instanceof InputMethodService ims) activeService = new WeakReference<>(ims);
    }

    private static void clearEditorTracking() {
        lastDictationCommittedInEditor = false; lastKnownSelStart = -1; lastKnownSelEnd = -1;
    }

    private static void clearOverlayRefs() {
        overlayContainerRef = new WeakReference<>(null); toolbarViewRef = new WeakReference<>(null);
        radialWheelRef = new WeakReference<>(null); backspaceChipRef = new WeakReference<>(null);
        sendChipRef = new WeakReference<>(null); edgeHandleRef = new WeakReference<>(null);
    }

    private static boolean isShrunkOrbUnlocked() {
        return floatingModeActive && shrunkOrbMode && edgeDockedSide == EDGE_DOCK_NONE && !radialWheelOpen && !orbDragging;
    }

    private static boolean isIdleShrunkOrbActive() {
        return isShrunkOrbUnlocked() && activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE;
    }

    private static boolean isDynamicWingMode(String mode) {
        return RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)
                || RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode);
    }

    private static boolean isWingVisiblyActive(View wing, int side) {
        return wing != null && wing.getVisibility() == View.VISIBLE && !WINGS[side].hiding;
    }

    private static Context resolveToolbarContext(Context fallback) {
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
        return tb != null ? tb.getContext() : fallback;
    }

    private static void applyLanguageBadgeToViews(String badge) {
        if (badge == null || badge.isEmpty()) return;
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (tb != null) tb.setActiveLanguageBadge(badge);
        OrbEdgeHandleView handle = edgeHandleRef.get(); if (handle != null) handle.setActiveLanguageBadge(badge);
    }

    private static int dpToPx(Context context, float dp) {
        if (context == null || context.getResources() == null) return Math.round(dp * 2f);
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
    }

    private static void runOnMain(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) action.run(); else MAIN_HANDLER.post(action);
    }

    private static void logWarningSafely(String message, Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, message, err); }

    private static void fireTapHaptic(View view) {
        try { view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); } catch (Throwable ignored) {}
    }

    // ---- Zero-Allocation Satellite Chip & Edge Handle Views ----

    private abstract static class BaseOverlayControlView extends View {
        protected final float density;
        protected final Paint shadowPaint = RamblerWaveformPrimitives.newFillPaint();
        protected final Paint surfacePaint = RamblerWaveformPrimitives.newFillPaint();
        protected final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        protected RamblerKeyboardThemeSampler.KeyboardPalette palette;
        protected boolean touchActive = false, pressed = false;

        BaseOverlayControlView(Context context, String contentDescription) {
            super(context);
            this.density = RamblerWaveformPrimitives.densityOrDefault(context, 2.0f);
            this.palette = RamblerKeyboardThemeSampler.fallbackPalette(context, null);
            this.borderPaint.setStyle(Paint.Style.STROKE);
            this.borderPaint.setStrokeWidth(dp(1.0f));
            setClickable(true); setFocusable(true); setContentDescription(contentDescription);
        }

        void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette next) {
            this.palette = next != null ? next : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null);
            invalidate();
        }

        RamblerKeyboardThemeSampler.KeyboardPalette getKeyboardPaletteForTesting() { return palette; }
        boolean isTouchActive() { return touchActive; }
        protected float dp(float value) { return value * density; }
        protected RamblerKeyboardThemeSampler.KeyboardPalette resolvePalette() {
            return palette != null ? palette : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null);
        }
        void cancelInteractions() { touchActive = false; pressed = false; invalidate(); }
        @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); cancelInteractions(); }
        @Override public boolean performClick() { return super.performClick(); }
    }

    private abstract static class BaseSatelliteChipView extends BaseOverlayControlView {
        protected final Paint iconStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
        protected final Path iconPath = new Path();

        BaseSatelliteChipView(Context context, String contentDescription) {
            super(context, contentDescription);
            this.iconStrokePaint.setStrokeWidth(dp(1.5f));
        }

        int getPreferredSizePx() { return Math.round(dp(BACKSPACE_CHIP_DIAMETER_DP + BACKSPACE_CHIP_SHADOW_PAD_DP * 2f)); }
        protected abstract void onChipDown();
        protected void onChipOutsideSlop() {}
        protected abstract void onChipUp(boolean wasPressed);
        protected abstract void onChipCancel();

        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int size = getPreferredSizePx();
            setMeasuredDimension(resolveSize(size, widthMeasureSpec), resolveSize(size, heightMeasureSpec));
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            if (event == null) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> {
                    touchActive = true; pressed = true; fireTapHaptic(this); onChipDown(); invalidate(); return true;
                }
                case MotionEvent.ACTION_MOVE -> {
                    if (!touchActive) return false;
                    float dx = event.getX() - getWidth() * 0.5f, dy = event.getY() - getHeight() * 0.5f;
                    float maxDist = Math.max(dp(26f), getWidth() * 0.85f);
                    if (dx * dx + dy * dy > maxDist * maxDist) {
                        onChipOutsideSlop();
                        if (pressed) { pressed = false; invalidate(); }
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP -> {
                    if (!touchActive) return false;
                    boolean wasPressed = pressed; touchActive = false; pressed = false; invalidate(); onChipUp(wasPressed); return true;
                }
                case MotionEvent.ACTION_CANCEL -> {
                    if (!touchActive) return false;
                    cancelInteractions(); onChipCancel(); return true;
                }
                default -> { return touchActive; }
            }
        }

        protected RamblerKeyboardThemeSampler.KeyboardPalette drawCircularBase(Canvas canvas, boolean accentFill) {
            int w = getWidth(), h = getHeight();
            if (w <= 4 || h <= 4) return null;
            float cx = w * 0.5f, cy = h * 0.5f,
                    r = Math.min(dp(BACKSPACE_CHIP_DIAMETER_DP * 0.5f), Math.min(w, h) * 0.5f - dp(1.5f));
            if (r <= 2f) return null;
            RamblerKeyboardThemeSampler.KeyboardPalette p = resolvePalette();
            shadowPaint.setColor(p.dark ? 0x52000000 : 0x24000000);
            canvas.drawCircle(cx, cy + dp(1.6f), r + dp(0.6f), shadowPaint);
            surfacePaint.setColor(accentFill
                    ? (pressed ? RamblerWaveformPrimitives.blendColor(p.accent, p.surface, 0.20f) : p.accent)
                    : (pressed ? RamblerWaveformPrimitives.blendColor(p.surface, p.accent, 0.24f) : p.surface));
            canvas.drawCircle(cx, cy, r, surfacePaint);
            borderPaint.setColor(p.border);
            canvas.drawCircle(cx, cy, r, borderPaint);
            return p;
        }
    }

    /** 36dp circular satellite backspace chip with single tap and press-and-hold rapid delete. */
    static final class OrbBackspaceChipView extends BaseSatelliteChipView {
        interface Listener { void onDeleteOne(); void onInteractionStart(); void onInteractionEnd(); }
        private final Handler handler = new Handler(Looper.getMainLooper());
        private Listener listener;
        private boolean didRepeat = false;
        private final Runnable repeatRunnable = new Runnable() {
            @Override public void run() {
                if (!touchActive || !pressed) return;
                didRepeat = true;
                if (listener != null) listener.onDeleteOne();
                handler.postDelayed(this, BACKSPACE_CHIP_REPEAT_INTERVAL_MS);
            }
        };

        OrbBackspaceChipView(Context context) { super(context, "Delete character"); }
        void setListener(Listener listener) { this.listener = listener; }

        @Override void cancelInteractions() { handler.removeCallbacks(repeatRunnable); didRepeat = false; super.cancelInteractions(); }
        @Override protected void onChipDown() {
            handler.removeCallbacks(repeatRunnable); didRepeat = false;
            if (listener != null) listener.onInteractionStart();
            handler.postDelayed(repeatRunnable, BACKSPACE_CHIP_INITIAL_DELAY_MS);
        }
        @Override protected void onChipOutsideSlop() { handler.removeCallbacks(repeatRunnable); }
        @Override protected void onChipUp(boolean wasPressed) {
            handler.removeCallbacks(repeatRunnable);
            boolean shouldTap = wasPressed && !didRepeat; didRepeat = false;
            if (shouldTap) { performClick(); if (listener != null) listener.onDeleteOne(); }
            if (listener != null) listener.onInteractionEnd();
        }
        @Override protected void onChipCancel() { if (listener != null) listener.onInteractionEnd(); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            RamblerKeyboardThemeSampler.KeyboardPalette p = drawCircularBase(canvas, false);
            if (p != null) {
                RamblerWaveformPrimitives.drawBackspaceIcon(canvas, getWidth() * 0.5f, getHeight() * 0.5f,
                        dp(7.6f), dp(1.5f), 0.62f, 0.25f, p.foreground, iconStrokePaint, iconPath);
            }
        }
    }

    /** 36dp circular satellite Send / Search / Enter chip docked opposite the Backspace chip. */
    static final class OrbSendChipView extends BaseSatelliteChipView {
        interface Listener { void onInteractionStart(); void onInteractionCancelled(); void onSendTapped(); }
        private Listener listener;
        private int currentImeAction = EditorInfo.IME_ACTION_NONE;

        OrbSendChipView(Context context) { super(context, "Enter"); }
        void setListener(Listener listener) { this.listener = listener; }
        void setCurrentImeAction(int imeAction) {
            if (this.currentImeAction != imeAction) { this.currentImeAction = imeAction; invalidate(); }
        }
        int getCurrentImeActionForTesting() { return currentImeAction; }
        @Override protected void onChipDown() { if (listener != null) listener.onInteractionStart(); }
        @Override protected void onChipUp(boolean wasPressed) {
            if (wasPressed) { performClick(); if (listener != null) listener.onSendTapped(); }
            else if (listener != null) listener.onInteractionCancelled();
        }
        @Override protected void onChipCancel() { if (listener != null) listener.onInteractionCancelled(); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            RamblerKeyboardThemeSampler.KeyboardPalette p = drawCircularBase(canvas, true);
            if (p != null) {
                RamblerWaveformPrimitives.drawEnterOrSearchIcon(canvas, getWidth() * 0.5f, getHeight() * 0.5f,
                        dp(7.2f), dp(1.65f), currentImeAction == EditorInfo.IME_ACTION_SEARCH, p.onAccent, iconStrokePaint, iconPath);
            }
        }
    }

    private static OrbEdgeHandleView createEdgeHandle(final Context uiCtx, RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        final OrbEdgeHandleView handle = new OrbEdgeHandleView(uiCtx);
        handle.applyKeyboardPalette(palette);
        handle.setVisibility(View.GONE);
        handle.setListener(new OrbEdgeHandleView.Listener() {
            @Override public void onInteractionStart() { wakeOrbFromIdleDimOnMain(handle.getContext()); }
            @Override public void onUndockRequested(int centerYPx) { undockFromEdgeOnMain(handle.getContext(), centerYPx); }
            @Override public void onVerticalRepositioned(int finalTopPx, int centerYPx) {
                FrameLayout overlay = overlayContainerRef.get();
                RectF safe = computeSafeBounds(handle.getContext(), resolveDecorView(activeService.get(), overlay));
                int clampedTop = clampMarginToSafe(finalTopPx, safe.top, safe.bottom, handle.getPreferredHeightPx());
                FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(handle);
                lp.topMargin = clampedTop; handle.setLayoutParams(lp); handle.setTranslationY(0f);
                if (safe.height() > 1f) {
                    edgeDockedCenterYFrac = RamblerWaveformPrimitives.clamp(
                            (clampedTop + handle.getPreferredHeightPx() * 0.5f - safe.top) / safe.height(), 0f, 1f);
                }
                handle.refreshSystemGestureExclusion(); wakeOrbFromIdleDimOnMain(handle.getContext());
                requestInsetsRelayout(activeService.get(), overlay);
            }
            @Override public void onInteractionCancelled() { scheduleIdleDimIfEligible(handle.getContext()); }
        });
        return handle;
    }

    /** Side-edge docked handle tab with tap/swipe-inward reopen, vertical drag, and API 29+ exclusion. */
    static final class OrbEdgeHandleView extends BaseOverlayControlView {
        static final float HANDLE_TOUCH_WIDTH_DP = 28f, HANDLE_TOUCH_HEIGHT_DP = 76f,
                HANDLE_VISUAL_WIDTH_DP = 14f, HANDLE_VISUAL_HEIGHT_DP = 62f;
        private static final float INWARD_SWIPE_DP = 18f;

        interface Listener {
            void onInteractionStart();
            void onUndockRequested(int centerYPx);
            void onVerticalRepositioned(int finalTopPx, int centerYPx);
            void onInteractionCancelled();
        }

        private final int touchSlop;
        private final Paint accentPaint = RamblerWaveformPrimitives.newFillPaint();
        private final Paint chevronPaint = RamblerWaveformPrimitives.newRoundStrokePaint();
        private final Path pillPath = new Path(), chevronPath = new Path();
        private final RectF pillRect = new RectF(), dragBounds = new RectF();
        private final Rect exclusionRect = new Rect();
        private final List<Rect> exclusionList = Collections.singletonList(exclusionRect);
        private final float[] cornerRadii = new float[8];
        private String activeLanguageBadge = "EN";
        private int side = EDGE_DOCK_RIGHT, startTopMargin = 0;
        private Listener listener;
        private boolean draggingVertically = false, swipedInward = false;
        private float downRawX = 0f, downRawY = 0f;

        OrbEdgeHandleView(Context context) {
            super(context, "Rambler docked handle. Tap or swipe in to open.");
            int slop = Math.round(8f * this.density);
            if (context != null) { try { slop = ViewConfiguration.get(context).getScaledTouchSlop(); } catch (Throwable ignored) {} }
            this.touchSlop = Math.max(4, slop);
            this.chevronPaint.setStrokeWidth(dp(1.45f));
        }

        void setListener(Listener listener) { this.listener = listener; }
        void setSide(int side) {
            int next = (side == EDGE_DOCK_LEFT) ? EDGE_DOCK_LEFT : EDGE_DOCK_RIGHT;
            if (this.side != next) { this.side = next; invalidate(); }
        }
        int getSide() { return side; }
        void setActiveLanguageBadge(String badge) {
            String next = badge == null ? "EN" : badge.trim();
            if (!next.equals(this.activeLanguageBadge)) { this.activeLanguageBadge = next; invalidate(); }
        }
        void setDragBounds(RectF bounds) { if (bounds != null) dragBounds.set(bounds); else dragBounds.setEmpty(); }
        int getPreferredWidthPx() { return Math.round(dp(HANDLE_TOUCH_WIDTH_DP)); }
        int getPreferredHeightPx() { return Math.round(dp(HANDLE_TOUCH_HEIGHT_DP)); }

        @Override void cancelInteractions() {
            draggingVertically = false; swipedInward = false; setTranslationY(0f); super.cancelInteractions();
        }

        void refreshSystemGestureExclusion() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                int w = viewDim(getWidth(), getPreferredWidthPx()), h = viewDim(getHeight(), getPreferredHeightPx());
                if (getVisibility() == View.VISIBLE && w > 0 && h > 0) {
                    exclusionRect.set(0, 0, w, h);
                    Api29GestureExclusionHelper.setExclusionRects(this, exclusionList);
                } else Api29GestureExclusionHelper.clearExclusion(this);
            }
        }

        void clearSystemGestureExclusion() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Api29GestureExclusionHelper.clearExclusion(this);
        }

        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(resolveSize(getPreferredWidthPx(), widthMeasureSpec), resolveSize(getPreferredHeightPx(), heightMeasureSpec));
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            super.onLayout(changed, left, top, right, bottom);
            if (getVisibility() == View.VISIBLE) refreshSystemGestureExclusion();
        }

        @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); clearSystemGestureExclusion(); }

        @Override public boolean onTouchEvent(MotionEvent event) {
            if (event == null) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> {
                    touchActive = true; pressed = true; draggingVertically = false; swipedInward = false;
                    downRawX = event.getRawX(); downRawY = event.getRawY();
                    startTopMargin = getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp ? mlp.topMargin : getTop();
                    if (listener != null) listener.onInteractionStart();
                    invalidate(); return true;
                }
                case MotionEvent.ACTION_MOVE -> {
                    if (!touchActive) return false;
                    float dx = event.getRawX() - downRawX, dy = event.getRawY() - downRawY, inwardPx = dp(INWARD_SWIPE_DP);
                    boolean pulledInward = (side == EDGE_DOCK_LEFT && dx >= inwardPx) || (side == EDGE_DOCK_RIGHT && dx <= -inwardPx);
                    if (!draggingVertically && pulledInward && Math.abs(dx) >= Math.abs(dy) * 1.15f) {
                        touchActive = false; pressed = false; swipedInward = true; setTranslationY(0f); invalidate(); fireTapHaptic(this);
                        if (listener != null) listener.onUndockRequested(startTopMargin + getPreferredHeightPx() / 2);
                        return true;
                    }
                    if (!draggingVertically && Math.abs(dy) >= touchSlop && Math.abs(dy) > Math.abs(dx)) draggingVertically = true;
                    if (draggingVertically) {
                        int effH = viewDim(getHeight(), getPreferredHeightPx());
                        float targetTop = startTopMargin + dy;
                        if (!dragBounds.isEmpty()) targetTop = RamblerWaveformPrimitives.clamp(targetTop, dragBounds.top, Math.max(dragBounds.top, dragBounds.bottom - effH));
                        setTranslationY(targetTop - startTopMargin);
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP -> {
                    if (!touchActive) return false;
                    boolean wasDrag = draggingVertically, wasSwiped = swipedInward;
                    int finalTop = Math.round(startTopMargin + getTranslationY());
                    touchActive = false; pressed = false; draggingVertically = false; swipedInward = false; invalidate();
                    if (wasDrag) {
                        if (listener != null) listener.onVerticalRepositioned(finalTop, finalTop + getPreferredHeightPx() / 2);
                    } else if (!wasSwiped) {
                        performClick(); fireTapHaptic(this);
                        if (listener != null) listener.onUndockRequested(startTopMargin + getPreferredHeightPx() / 2);
                    }
                    return true;
                }
                case MotionEvent.ACTION_CANCEL -> {
                    if (!touchActive) return false;
                    cancelInteractions();
                    if (listener != null) listener.onInteractionCancelled();
                    return true;
                }
                default -> { return touchActive; }
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth(), h = getHeight();
            if (w <= 4 || h <= 4) return;
            RamblerKeyboardThemeSampler.KeyboardPalette p = resolvePalette();
            boolean isLeft = side == EDGE_DOCK_LEFT;
            float visW = Math.min(dp(HANDLE_VISUAL_WIDTH_DP), w - dp(2f)), visH = Math.min(dp(HANDLE_VISUAL_HEIGHT_DP), h - dp(4f));
            float top = (h - visH) * 0.5f, bottom = top + visH, left = isLeft ? 0f : (w - visW), right = left + visW, rad = dp(11f);
            float leftR = isLeft ? 0f : rad, rightR = isLeft ? rad : 0f;
            cornerRadii[0] = cornerRadii[1] = cornerRadii[6] = cornerRadii[7] = leftR;
            cornerRadii[2] = cornerRadii[3] = cornerRadii[4] = cornerRadii[5] = rightR;

            pillRect.set(left + (isLeft ? 0f : -dp(1.2f)), top + dp(1.2f), right + (isLeft ? dp(1.2f) : 0f), bottom + dp(1.6f));
            pillPath.reset(); pillPath.addRoundRect(pillRect, cornerRadii, Path.Direction.CW);
            shadowPaint.setColor(p.dark ? 0x55000000 : 0x26000000); canvas.drawPath(pillPath, shadowPaint);

            pillRect.set(left, top, right, bottom);
            pillPath.reset(); pillPath.addRoundRect(pillRect, cornerRadii, Path.Direction.CW);
            surfacePaint.setColor(RamblerWaveformPrimitives.withAlpha(pressed ? RamblerWaveformPrimitives.blendColor(p.surface, p.accent, 0.24f) : p.surface, 0xE6));
            canvas.drawPath(pillPath, surfacePaint);
            borderPaint.setColor(p.border); canvas.drawPath(pillPath, borderPaint);

            int modeTint = RamblerFloatingVoiceToolbarView.resolveLanguageModeTint(activeLanguageBadge);
            accentPaint.setColor(modeTint != 0 ? modeTint : p.accent);
            float barW = dp(3.0f), barH = visH * 0.44f, barCx = isLeft ? (left + visW * 0.36f) : (right - visW * 0.36f), barCy = (top + bottom) * 0.5f;
            canvas.drawRoundRect(barCx - barW * 0.5f, barCy - barH * 0.5f, barCx + barW * 0.5f, barCy + barH * 0.5f, barW * 0.5f, barW * 0.5f, accentPaint);

            chevronPaint.setColor(RamblerWaveformPrimitives.withAlpha(p.foreground, 0xAA));
            float chevCx = isLeft ? (left + visW * 0.72f) : (right - visW * 0.72f), chevHalfH = dp(4.2f), chevHalfW = dp(2.2f), dir = isLeft ? 1f : -1f;
            chevronPath.reset();
            chevronPath.moveTo(chevCx - dir * chevHalfW, barCy - chevHalfH);
            chevronPath.lineTo(chevCx + dir * chevHalfW, barCy);
            chevronPath.lineTo(chevCx - dir * chevHalfW, barCy + chevHalfH);
            canvas.drawPath(chevronPath, chevronPaint);
        }
    }

    public static void dismissHexInlineMenuIfOpen() {
        HexInlineMenuView.dismiss();
    }

    public static void setExternalSpeechLevel(int level0to100) {
        onVoiceSpeechLevel(level0to100);
    }

    @TargetApi(Build.VERSION_CODES.Q)
    private static final class Api29GestureExclusionHelper {
        private Api29GestureExclusionHelper() {}
        static void setExclusionRects(View view, List<Rect> rects) {
            if (view == null || rects == null) return;
            try { view.setSystemGestureExclusionRects(rects); } catch (Throwable ignored) {}
        }
        static void clearExclusion(View view) {
            if (view == null) return;
            try { view.setSystemGestureExclusionRects(Collections.emptyList()); } catch (Throwable ignored) {}
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30InsetsHelper {
        private Api30InsetsHelper() {}
        static int[] readSystemAndCutoutInsets(WindowInsets wi) {
            android.graphics.Insets sys = wi.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return new int[] {sys.left, sys.top, sys.right, sys.bottom};
        }
    }
}
