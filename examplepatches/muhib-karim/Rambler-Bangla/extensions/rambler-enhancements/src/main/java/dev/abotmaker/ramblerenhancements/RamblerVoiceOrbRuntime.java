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

/** Runtime controller for Floating Voice Toolbar, Shrinkable Orb, GTA 5 Radial Wheel, IME overlay insets, and 4-Dots compaction. */
public final class RamblerVoiceOrbRuntime {
    private static final String TAG = "RamblerVoiceOrb";
    public static final String FLOATING_OVERLAY_TAG = "rambler_floating_voice_overlay";
    public static final int LEGACY_CUSTOMIZE_BANNER_ID = 0x7f0b020a;

    private static final long AUTO_START_DELAY_MS = 80L, ORB_HINT_DURATION_MS = 3200L, EDITOR_TAP_DEBOUNCE_MS = 120L;
    static final long BACKSPACE_CHIP_AUTO_HIDE_MS = 7000L, BACKSPACE_CHIP_INITIAL_DELAY_MS = 340L, BACKSPACE_CHIP_REPEAT_INTERVAL_MS = 60L,
            FEEDBACK_PILL_DURATION_MS = 2600L, FEEDBACK_PILL_UNDO_DURATION_MS = 4500L, LANGUAGE_FEEDBACK_PILL_DURATION_MS = 1500L, IDLE_DIM_DELAY_MS = 5000L;
    static final float BACKSPACE_CHIP_DIAMETER_DP = 36f, BACKSPACE_CHIP_SHADOW_PAD_DP = 2f,
            IDLE_DIM_ALPHA = 0.72f, WING_IDLE_DIM_ALPHA = 0.44f, EDGE_HANDLE_IDLE_ALPHA = 0.68f;
    public static final int EDGE_DOCK_NONE = RamblerFloatingVoiceToolbarView.EDGE_DOCK_NONE,
            EDGE_DOCK_LEFT = RamblerFloatingVoiceToolbarView.EDGE_DOCK_LEFT, EDGE_DOCK_RIGHT = RamblerFloatingVoiceToolbarView.EDGE_DOCK_RIGHT;
    static final String ACTION_IME_LANGUAGE_SETTINGS = "android.view.inputmethod.action.IME_LANGUAGE_SETTINGS",
            GBOARD_SETTINGS_ACTIVITY = "com.google.android.apps.inputmethod.latin.preference.SettingsActivity";

    private static final int MAX_PRE_DRAW_CANCELS = 3, WING_LEFT = 0, WING_RIGHT = 1, MAX_TOUCHABLE_RECTS = 6;
    private static final int SLOT_AUTO_START = 0, SLOT_HINT_DISMISS = 1, SLOT_FEEDBACK_DISMISS = 2, SLOT_BS_AUTO_HIDE = 3,
            SLOT_POST_EDITOR_SYNC = 4, SLOT_POST_START_INPUT = 5, SLOT_POST_CONFIG = 6, SLOT_IDLE_DIM = 7;
    private static final long[] POST_LANG_SWITCH_DELAYS_MS = {0L, 60L, 200L};
    private static final float TOUCHABLE_PADDING_DP = 4f;

    private static final class WingState {
        volatile boolean hiding, blooming; int animGen;
        void reset(boolean bump) { animGen = bump ? animGen + 1 : 0; hiding = false; blooming = false; }
    }

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Rect LAST_TOUCHABLE_BOUNDS = new Rect(), TMP_WIDGET_RECT = new Rect(), TMP_PRIMARY_TOUCH = new Rect(),
            TMP_UNION_ENVELOPE = new Rect(), TMP_CHILD_RECT = new Rect(), TMP_EXPANDED_RECT = new Rect();
    private static final Rect[] TOUCHABLE_RECT_POOL = new Rect[MAX_TOUCHABLE_RECTS];
    static { for (int i = 0; i < MAX_TOUCHABLE_RECTS; i++) TOUCHABLE_RECT_POOL[i] = new Rect(); }
    private static final int[] TMP_PREF_SIZE = new int[2], TMP_INSETS = new int[4];
    private static final Runnable[] PENDING_SLOTS = new Runnable[8];
    private static final ArrayList<Runnable> PENDING_LANG_SWITCH_RUNNABLES = new ArrayList<>(3);
    private static final WingState[] WINGS = {new WingState(), new WingState()};

    private static int touchableRectCount, consecutivePreDrawCancels;
    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static volatile boolean floatingModeActive, shrunkOrbMode, radialWheelOpen, orbDragging, backspaceChipAutoActive, lastDictationCommittedInEditor;
    private static volatile int lastKnownSelStart = -1, lastKnownSelEnd = -1, edgeDockedSide = EDGE_DOCK_NONE,
            activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE, latestSpeechLevel;
    private static volatile long lastEditorTapWakeUptimeMs = Long.MIN_VALUE;
    private static volatile float edgeDockedCenterYFrac = -1f;
    private static volatile RamblerKeyboardThemeSampler.KeyboardPalette activeKeyboardPalette;
    private static WeakReference<View> hiddenGboardInputView = new WeakReference<>(null), observedDecorRef = new WeakReference<>(null), guardedDecorRef = new WeakReference<>(null);
    private static WeakReference<FrameLayout> overlayContainerRef = new WeakReference<>(null);
    private static WeakReference<RamblerFloatingVoiceToolbarView> toolbarViewRef = new WeakReference<>(null);
    private static WeakReference<RamblerRadialWheelView> radialWheelRef = new WeakReference<>(null);
    private static WeakReference<OrbBackspaceChipView> backspaceChipRef = new WeakReference<>(null);
    private static WeakReference<OrbSendChipView> sendChipRef = new WeakReference<>(null);
    private static WeakReference<OrbEdgeHandleView> edgeHandleRef = new WeakReference<>(null);
    private static WeakReference<TextView> hintPillRef = new WeakReference<>(null), feedbackPillRef = new WeakReference<>(null);
    private static View.OnLayoutChangeListener decorLayoutListener;
    private static WeakReference<ViewTreeObserver> guardedVtoRef = new WeakReference<>(null);
    private static ViewTreeObserver.OnPreDrawListener inputViewGuardListener;

    interface ActivityLaunchHook { boolean launch(Context context, Intent intent); }
    private static volatile ActivityLaunchHook testActivityLaunchHook;

    private RamblerVoiceOrbRuntime() {}
    static void setActivityLaunchHookForTesting(ActivityLaunchHook hook) { testActivityLaunchHook = hook; }

    /** Clears all static runtime state between unit tests. */
    public static void resetForTesting() {
        cancelAllPendingRunnables(); detachInputViewGuard(); detachDecorLayoutListener();
        activeService = new WeakReference<>(null); floatingModeActive = shrunkOrbMode = radialWheelOpen = orbDragging = backspaceChipAutoActive = false;
        clearEditorTracking(); lastEditorTapWakeUptimeMs = Long.MIN_VALUE; WINGS[WING_LEFT].reset(false); WINGS[WING_RIGHT].reset(false);
        edgeDockedSide = EDGE_DOCK_NONE; edgeDockedCenterYFrac = -1f; consecutivePreDrawCancels = 0;
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE; latestSpeechLevel = 0; activeKeyboardPalette = null;
        hiddenGboardInputView = new WeakReference<>(null); clearOverlayRefs(); hintPillRef = new WeakReference<>(null); feedbackPillRef = new WeakReference<>(null);
        LAST_TOUCHABLE_BOUNDS.setEmpty(); touchableRectCount = 0; testActivityLaunchHook = null;
    }

    public static InputMethodService getActiveInputMethodService() { return activeService.get(); }
    public static boolean isFloatingModeActive() { return floatingModeActive; }
    public static boolean isShrunkOrbMode() { return shrunkOrbMode; }
    public static boolean isRadialWheelOpen() { return radialWheelOpen; }
    public static boolean isEdgeDocked() { return floatingModeActive && edgeDockedSide != EDGE_DOCK_NONE; }
    public static int getEdgeDockedSide() { return floatingModeActive ? edgeDockedSide : EDGE_DOCK_NONE; }
    public static void dockToEdge(final int side) {
        if (side != EDGE_DOCK_LEFT && side != EDGE_DOCK_RIGHT) return;
        runOnMain(() -> { RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (floatingModeActive && tb != null) { computeWidgetBoundsInOverlay(tb, TMP_WIDGET_RECT); dockToEdgeOnMain(tb.getContext(), side, TMP_WIDGET_RECT.centerY()); } });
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
    static boolean triggerInputViewPreDrawGuardForTesting() { ViewTreeObserver.OnPreDrawListener l = inputViewGuardListener; return l == null || l.onPreDraw(); }
    static RamblerKeyboardThemeSampler.KeyboardPalette getActiveKeyboardPaletteForTesting() { return activeKeyboardPalette; }
    static Rect getLastTouchableBoundsForTesting() { return new Rect(LAST_TOUCHABLE_BOUNDS); }
    static List<Rect> getLastTouchableRectsForTesting() { ArrayList<Rect> r = new ArrayList<>(touchableRectCount); for (int i = 0; i < touchableRectCount; i++) r.add(new Rect(TOUCHABLE_RECT_POOL[i])); return r; }

    public static void showCommandFeedbackPill(final String l, final Runnable undo) { showCommandFeedbackPill(l, undo != null ? "Undo" : null, undo); }
    public static void showCommandFeedbackPill(final String l, final String actLbl, final Runnable act) {
        if (l == null || l.trim().isEmpty()) return;
        final String cl = l.trim(), ca = (act != null && actLbl != null && !actLbl.trim().isEmpty()) ? actLbl.trim() : null;
        runOnMain(() -> showCommandFeedbackPillOnMain(cl, ca, act, act != null ? FEEDBACK_PILL_UNDO_DURATION_MS : FEEDBACK_PILL_DURATION_MS));
    }

    public static boolean switchLanguageByQuery(Context ctx, String query) {
        if (query == null || query.trim().isEmpty()) return false;
        Context eff = ctx != null ? ctx : activeService.get();
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> en = RamblerVoiceOrbLanguageBridge.getEnabledLanguages(eff); if (en.isEmpty()) return false;
        RamblerVoiceOrbLanguageBridge.LanguageOption match = matchLanguageOption(en, query);
        if (match == null || !RamblerVoiceOrbLanguageBridge.switchTo(eff, match)) return false;
        final Context fCtx = eff;
        runOnMain(() -> {
            applyLanguageBadgeToViews(match.badge);
            if (floatingModeActive) { Context u = resolveToolbarContext(fCtx); wakeOrbFromIdleDimOnMain(u); enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(u); showLanguageSwitchFeedbackOnMain(match); }
        });
        return true;
    }

    public static void expandFromOrb() { runOnMain(() -> { if (floatingModeActive) { undockEdgeIfDockedOnMain(null); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (shrunkOrbMode && tb != null && tb.isShrunk()) expandFromOrbOnMain(tb.getContext(), tb); } }); }
    public static void shrinkToOrb() { runOnMain(() -> { if (floatingModeActive) { undockEdgeIfDockedOnMain(null); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (!shrunkOrbMode && tb != null && !tb.isShrunk()) shrinkToOrbOnMain(tb.getContext(), tb); } }); }
    public static void toggleVoiceToolbarMode(Context c) { if (floatingModeActive) exitFloatingMode(); else enterFloatingMode(c); }
    public static void enterFloatingMode(final Context c) { runOnMain(() -> enterFloatingModeOnMain(c)); }
    public static void exitFloatingMode() { runOnMain(RamblerVoiceOrbRuntime::exitFloatingModeOnMain); }

    public static void onInputViewStarted(Object receiver, final EditorInfo info) {
        try {
            RamblerBluetoothAudioRuntime.onInputViewStarted(); captureActiveService(receiver);
            cancelSlot(SLOT_BS_AUTO_HIDE); cancelSlot(SLOT_POST_EDITOR_SYNC);
            backspaceChipAutoActive = lastDictationCommittedInEditor = false;
            lastKnownSelStart = info != null ? info.initialSelStart : -1; lastKnownSelEnd = info != null ? info.initialSelEnd : -1;
            lastEditorTapWakeUptimeMs = Long.MIN_VALUE; notifyVoiceCommandEditorChangedSafely(info);
            if (!floatingModeActive) return;
            if (isSensitiveOrNumericEditor(info)) { exitFloatingMode(); return; }
            final Context ctx = receiver instanceof Context c ? c : activeService.get();
            runOnMain(() -> resumeFloatingOverlayOnMain(ctx, info)); schedulePostStartInputPass(ctx, info);
        } catch (Throwable err) { logWarningSafely("onInputViewStarted failed", err); }
    }

    public static void onSelectionUpdated(Object receiver, final int selS, final int selE) {
        if (!floatingModeActive) return;
        try {
            captureActiveService(receiver); lastKnownSelStart = selS; lastKnownSelEnd = selE; lastDictationCommittedInEditor = false;
            if (isIdleShrunkOrbActive()) runOnMain(() -> updateDynamicWingsOnMain(selS, selE, false));
        } catch (Throwable err) { logWarningSafely("onSelectionUpdated failed", err); }
    }

    public static void onEditorViewClicked(Object receiver, boolean focusChanged) { onEditorTapped(receiver); }
    public static void onShowInputRequested(Object receiver, boolean cfg) { if (!cfg) onEditorTapped(receiver); }
    private static void onEditorTapped(Object r) { if (floatingModeActive) try { captureActiveService(r); if (isIdleShrunkOrbActive()) runOnMain(() -> updateDynamicWingsOnMain(lastKnownSelStart, lastKnownSelEnd, true)); } catch (Throwable e) { logWarningSafely("onEditorTapped failed", e); } }
    public static void onInputViewFinished() { teardownInputSession(false); }
    public static void onInputWindowHidden() { teardownInputSession(true); }

    private static void teardownInputSession(final boolean hidden) {
        try {
            RamblerMicWheelRuntime.dismiss();
            RamblerBluetoothAudioRuntime.onInputViewClosed(); notifyVoiceCommandEditorChangedSafely(null); cancelAllPendingRunnables();
            if (hidden) { detachInputViewGuard(); backspaceChipAutoActive = false; clearEditorTracking(); lastEditorTapWakeUptimeMs = Long.MIN_VALUE; }
            activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE; latestSpeechLevel = 0; radialWheelOpen = orbDragging = false;
            runOnMain(() -> resetTransientOverlayViewsOnMain(hidden, false));
        } catch (Throwable err) { logWarningSafely(hidden ? "onInputWindowHidden failed" : "onInputViewFinished failed", err); }
    }

    private static void resetTransientOverlayViewsOnMain(boolean hideOv, boolean exit) {
        if (hideOv || exit) hideBackspaceChipOnMain();
        else { OrbBackspaceChipView b = backspaceChipRef.get(); if (b != null) b.cancelInteractions(); OrbSendChipView s = sendChipRef.get(); if (s != null) s.cancelInteractions(); }
        RamblerRadialWheelView w = radialWheelRef.get(); if (w != null) w.cancelAndDismiss();
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
        if (tb != null) { tb.animate().cancel(); tb.setAlpha(1f); tb.cancelTransientInteractions(); tb.resetVoiceBorder(); }
        OrbEdgeHandleView eh = edgeHandleRef.get();
        if (eh != null) { eh.animate().cancel(); eh.setAlpha(1f); eh.cancelInteractions(); if (hideOv || exit) eh.clearSystemGestureExclusion(); if (exit) eh.setVisibility(View.GONE); }
        dismissWheelAndPills(false);
        if (hideOv || exit) { FrameLayout ov = overlayContainerRef.get(); if (ov != null) { ov.setVisibility(View.GONE); if (exit && ov.getParent() instanceof ViewGroup vg) vg.removeView(ov); } }
    }

    public static void onConfigurationChanged(Object service, final Configuration newConfig) {
        if (!floatingModeActive) return;
        try {
            captureActiveService(service); final InputMethodService target = service instanceof InputMethodService s ? s : activeService.get();
            final Boolean forcedDark = extractForcedDarkMode(newConfig);
            runOnMain(() -> repositionForConfigurationChangeOnMain(target, forcedDark));
            scheduleSlot(SLOT_POST_CONFIG, 0L, () -> repositionForConfigurationChangeOnMain(activeService.get(), forcedDark));
        } catch (Throwable err) { logWarningSafely("onConfigurationChanged failed safely", err); }
    }

    private static volatile boolean clipSearchMethodsResolved;
    private static volatile Method clipSearchShowingMethod, clipSearchTopMethod;

    private static void ensureClipSearchMethods() {
        if (clipSearchMethodsResolved) return;
        synchronized (RamblerVoiceOrbRuntime.class) {
            if (clipSearchMethodsResolved) return;
            try {
                Class<?> cls = Class.forName("dev.jason.gboardpatches.extension.clipboard.GboardClipboardInlineSearch");
                clipSearchShowingMethod = cls.getMethod("isShowing", View.class);
                clipSearchTopMethod = cls.getMethod("getOverlayTopInDecor", View.class);
            } catch (Throwable ignored) {
                clipSearchShowingMethod = null;
                clipSearchTopMethod = null;
            }
            clipSearchMethodsResolved = true;
        }
    }

    private static boolean isClipboardInlineSearchShowing() {
        ensureClipSearchMethods();
        Method m = clipSearchShowingMethod;
        if (m == null) return false;
        try { return Boolean.TRUE.equals(m.invoke(null, (Object) null)); }
        catch (Throwable ignored) { return false; }
    }

    private static int clipboardInlineSearchTopInDecor(View decor) {
        ensureClipSearchMethods();
        Method m = clipSearchTopMethod;
        if (m == null) return -1;
        try {
            Object res = m.invoke(null, decor);
            return res instanceof Integer i ? i : -1;
        } catch (Throwable ignored) { return -1; }
    }

    private static boolean isAnyModalSheetShowing() {
        return HexInlineMenuView.isShowing() || RamblerVoiceTranslateSheet.isShowing()
                || RamblerBanglaAiSheet.isShowing() || RamblerMicWheelRuntime.isShowing();
    }

    /** Bytecode hook invoked before every {@code return-void} of {@code InputMethodService.onComputeInsets(Insets)}. Zero-allocation hot path. */
    public static void adjustComputeInsets(Object service, InputMethodService.Insets outInsets) {
        if (outInsets == null) return;
        if (!floatingModeActive) {
            boolean modal = isAnyModalSheetShowing();
            boolean clipSearch = !modal && isClipboardInlineSearchShowing();
            if (!modal && !clipSearch) return;
            try {
                InputMethodService ims = service instanceof InputMethodService s ? s : activeService.get();
                View decor = resolveDecorView(ims, overlayContainerRef.get()); if (decor == null) return;
                int decorW = viewDim(decor.getWidth(), decor.getMeasuredWidth()), decorH = viewDim(decor.getHeight(), decor.getMeasuredHeight());
                if (decorW <= 0 || decorH <= 0) return;
                if (modal) {
                    outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
                    LAST_TOUCHABLE_BOUNDS.set(0, 0, decorW, decorH); touchableRectCount = 1; TOUCHABLE_RECT_POOL[0].set(0, 0, decorW, decorH);
                    if (outInsets.touchableRegion != null) outInsets.touchableRegion.set(0, 0, decorW, decorH);
                    return;
                }
                int clipTop = clipboardInlineSearchTopInDecor(decor);
                if (clipTop >= 0) {
                    int kbTop = outInsets.visibleTopInsets > 0 ? outInsets.visibleTopInsets : clipTop;
                    int top = Math.max(0, Math.min(Math.min(clipTop, kbTop), decorH));
                    outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
                    LAST_TOUCHABLE_BOUNDS.set(0, top, decorW, decorH); touchableRectCount = 1; TOUCHABLE_RECT_POOL[0].set(0, top, decorW, decorH);
                    if (outInsets.touchableRegion != null) outInsets.touchableRegion.set(0, top, decorW, decorH);
                }
            } catch (Throwable err) { logWarningSafely("adjustComputeInsets (modal sheet) failed safely", err); }
            return;
        }
        try {
            InputMethodService ims = service instanceof InputMethodService s ? s : activeService.get();
            FrameLayout ov = overlayContainerRef.get(); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); OrbEdgeHandleView eh = edgeHandleRef.get();
            boolean dockedVis = edgeDockedSide != EDGE_DOCK_NONE && eh != null && eh.getVisibility() == View.VISIBLE;
            if (ov == null || ov.getVisibility() != View.VISIBLE || (!dockedVis && (tb == null || tb.getVisibility() != View.VISIBLE))) return;
            View decor = resolveDecorView(ims, ov); if (decor == null) return;
            int decorW = viewDim(decor.getWidth(), decor.getMeasuredWidth()), decorH = viewDim(decor.getHeight(), decor.getMeasuredHeight());
            if (decorW <= 0 || decorH <= 0) return;

            Window win = resolveWindow(ims); if (win != null) setPrimaryInputChildrenVisibility(win, View.GONE);
            outInsets.contentTopInsets = decorH; outInsets.visibleTopInsets = decorH; outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
            if (radialWheelOpen || isAnyModalSheetShowing()) {
                LAST_TOUCHABLE_BOUNDS.set(0, 0, decorW, decorH); touchableRectCount = 1; TOUCHABLE_RECT_POOL[0].set(0, 0, decorW, decorH);
                if (outInsets.touchableRegion != null) outInsets.touchableRegion.set(0, 0, decorW, decorH); return;
            }
            View pv = dockedVis ? eh : tb; int pad = dpToPx(pv.getContext(), TOUCHABLE_PADDING_DP);
            computeWidgetBoundsInOverlay(pv, TMP_WIDGET_RECT); TMP_WIDGET_RECT.offset(ov.getLeft(), ov.getTop());
            if (!expandAndClampRect(TMP_WIDGET_RECT, pad, decorW, decorH, TMP_PRIMARY_TOUCH)) return;
            TMP_UNION_ENVELOPE.set(TMP_PRIMARY_TOUCH); touchableRectCount = 1; TOUCHABLE_RECT_POOL[0].set(TMP_PRIMARY_TOUCH);
            if (outInsets.touchableRegion != null) outInsets.touchableRegion.set(TMP_PRIMARY_TOUCH);
            if (!dockedVis) {
                if (!WINGS[WING_LEFT].hiding) unionVisibleChildIntoInsets(ov, backspaceChipRef.get(), pad, decorW, decorH, outInsets.touchableRegion, TMP_UNION_ENVELOPE, true);
                if (!WINGS[WING_RIGHT].hiding) unionVisibleChildIntoInsets(ov, sendChipRef.get(), pad, decorW, decorH, outInsets.touchableRegion, TMP_UNION_ENVELOPE, true);
                unionVisibleChildIntoInsets(ov, hintPillRef.get(), pad, decorW, decorH, outInsets.touchableRegion, TMP_UNION_ENVELOPE, false);
                unionVisibleChildIntoInsets(ov, feedbackPillRef.get(), pad, decorW, decorH, outInsets.touchableRegion, TMP_UNION_ENVELOPE, false);
            }
            LAST_TOUCHABLE_BOUNDS.set(TMP_UNION_ENVELOPE);
        } catch (Throwable err) { logWarningSafely("adjustComputeInsets failed safely", err); }
    }

    private static void postStageUpdate(int st, boolean undock, boolean wake, boolean sweep, boolean wings, boolean dim) {
        activeVoiceStage = st; if (st == RamblerBorderWaveformRenderer.STAGE_IDLE) latestSpeechLevel = 0; if (sweep) lastDictationCommittedInEditor = true;
        runOnMain(() -> { RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (tb != null) applyVoiceStageOnMain(tb, st, undock, wake, sweep, wings, dim); });
    }
    public static void onVoiceSessionStart() { postStageUpdate(RamblerBorderWaveformRenderer.STAGE_LISTENING, true, true, false, false, false); }
    public static void onVoiceProcessing() { postStageUpdate(RamblerBorderWaveformRenderer.STAGE_PROCESSING, false, true, false, false, false); }
    public static void onVoiceStop() { postStageUpdate(RamblerBorderWaveformRenderer.STAGE_IDLE, false, false, false, false, true); }
    public static void onDictationCommitted() { postStageUpdate(RamblerBorderWaveformRenderer.STAGE_IDLE, false, true, true, true, true); }

    public static void onVoiceSpeechLevel(int level) {
        final int cl = RamblerWaveformPrimitives.clampInt(level, 0, 100); latestSpeechLevel = cl;
        final boolean promote = activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE && cl > 0;
        if (promote) activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_LISTENING;
        runOnMain(() -> {
            RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
            if (tb != null) { if (promote && tb.getVoiceStage() == RamblerBorderWaveformRenderer.STAGE_IDLE) applyVoiceStageOnMain(tb, RamblerBorderWaveformRenderer.STAGE_LISTENING, true, true, false, false, false); tb.setSpeechLevel(cl); }
        });
    }

    private static void applyVoiceStageOnMain(RamblerFloatingVoiceToolbarView tb, int stage, boolean undock, boolean wake, boolean sweep, boolean wings, boolean dim) {
        Context uiCtx = tb.getContext(); if (undock) undockEdgeIfDockedOnMain(uiCtx);
        tb.setVoiceStage(stage); if (sweep) tb.triggerCommitSweep(); if (wake) wakeOrbFromIdleDimOnMain(uiCtx);
        if (isShrunkOrbUnlocked()) { syncBackspaceChipOnMain(uiCtx, wings); relayoutOverlay(); }
        if (dim) scheduleIdleDimIfEligible(uiCtx);
    }

    /** Bytecode hook for Classic 4-Dots toolbar grid compaction ({@code res/a26.xml}). */
    public static void compactLegacyAccessPointsPanel(ViewGroup panel) {
        if (panel == null) return;
        try {
            Context c = panel.getContext(); int dp2 = dpToPx(c, 2f), dp4 = dpToPx(c, 4f), dp12 = dpToPx(c, 12f);
            if (panel.getParent() instanceof View sc) {
                if (sc.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp && mlp.topMargin > 0) { mlp.topMargin = 0; sc.setLayoutParams(mlp); }
                if (sc.getPaddingTop() > dp4) sc.setPadding(sc.getPaddingLeft(), dp2, sc.getPaddingRight(), sc.getPaddingBottom());
                if (sc.getParent() instanceof ViewGroup cg) {
                    int idx = cg.indexOfChild(sc);
                    for (int i = 0; i < cg.getChildCount(); i++) {
                        View s = cg.getChildAt(i); if (s == null || s == sc) continue;
                        if ((s.getId() == LEGACY_CUSTOMIZE_BANNER_ID || (s instanceof TextView && (idx < 0 || i < idx))) && s.getVisibility() != View.GONE) s.setVisibility(View.GONE);
                    }
                }
            }
            if (panel.getChildCount() >= 9) for (int i = 0; i < panel.getChildCount(); i++) {
                View t = panel.getChildAt(i); if (t != null && t.getPaddingTop() + t.getPaddingBottom() > dp12) t.setPadding(t.getPaddingLeft(), dp4, t.getPaddingRight(), dp4);
            }
        } catch (Throwable err) { logWarningSafely("compactLegacyAccessPointsPanel failed safely", err); }
    }

    static boolean isSensitiveOrNumericEditor(EditorInfo info) {
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(info) || info == null) return true;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS, var = info.inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE || cls == InputType.TYPE_CLASS_DATETIME) return true;
        if (cls == InputType.TYPE_CLASS_TEXT && (var == InputType.TYPE_TEXT_VARIATION_PASSWORD || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) return true;
        if (info.privateImeOptions != null) { String l = info.privateImeOptions.toLowerCase(Locale.US); return l.contains("otp") || l.contains("pin") || l.contains("password"); }
        return false;
    }

    private static void enterFloatingModeOnMain(Context context) {
        Window window = null; ViewGroup decor = null; FrameLayout overlay = null;
        try {
            InputMethodService svc = activeService.get(); if (svc == null) return;
            EditorInfo info = svc.getCurrentInputEditorInfo(); if (info != null && isSensitiveOrNumericEditor(info)) return;
            window = resolveWindow(svc); if (window == null || !(window.getDecorView() instanceof ViewGroup dg)) return;
            decor = dg; final Context uiCtx = resolveUiContext(decor, svc, context);
            RamblerKeyboardThemeSampler.KeyboardPalette palette = sampleKeyboardPaletteFromWindow(uiCtx, window, null, false); activeKeyboardPalette = palette;
            RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(uiCtx); endNativeRamblerAccessoryModeIfNeeded(uiCtx); hideBackspaceChipOnMain();
            View existing = findFloatingOverlay(decor); if (existing != null) decor.removeView(existing);

            boolean shrunk = RamblerEnhancementsSettings.readFloatingToolbarShrunk(uiCtx);
            boolean vert = RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL.equals(RamblerEnhancementsSettings.readFloatingToolbarOrientation(uiCtx));
            overlay = new FrameLayout(uiCtx); overlay.setTag(FLOATING_OVERLAY_TAG); overlay.setBackgroundColor(Color.TRANSPARENT); overlay.setClipChildren(false); overlay.setClipToPadding(false);
            final RamblerFloatingVoiceToolbarView tb = new RamblerFloatingVoiceToolbarView(uiCtx); tb.applyKeyboardPalette(palette);
            tb.setMode(shrunk, vert); tb.setVoiceStage(activeVoiceStage); tb.setSpeechLevel(latestSpeechLevel);
            final OrbBackspaceChipView bs = createBackspaceChip(uiCtx, palette);
            final OrbSendChipView sc = createSendChip(uiCtx, palette, resolveImeAction(info));
            final OrbEdgeHandleView eh = createEdgeHandle(uiCtx, palette);
            final RamblerRadialWheelView wheel = new RamblerRadialWheelView(uiCtx); wheel.applyKeyboardPalette(palette);
            wheel.setListener(new RamblerRadialWheelView.Listener() {
                @Override public void onSectorCommitted(RamblerRadialWheelView.Sector s) { radialWheelOpen = false; if (s != null) handleWheelSectorCommittedOnMain(tb.getContext(), s); finishWheelInteractionOnMain(tb.getContext()); }
                @Override public void onWheelCancelled() { radialWheelOpen = false; finishWheelInteractionOnMain(tb.getContext()); }
            });
            tb.setListener(createToolbarListener(tb, wheel)); syncToolbarAndChipsConfig(uiCtx, tb, sc, eh, info);
            RectF safe = computeSafeBounds(uiCtx, decor); tb.setDragBounds(safe); tb.computePreferredSizePx(TMP_PREF_SIZE);
            computeInitialWidgetMargins(uiCtx, shrunk, TMP_PREF_SIZE[0], TMP_PREF_SIZE[1], safe, TMP_PREF_SIZE);
            overlay.addView(bs, newWrapTopLeftLp(0, 0)); overlay.addView(sc, newWrapTopLeftLp(0, 0));
            overlay.addView(tb, newWrapTopLeftLp(TMP_PREF_SIZE[0], TMP_PREF_SIZE[1])); overlay.addView(eh, newWrapTopLeftLp(0, 0));
            overlay.addView(wheel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            decor.addView(overlay, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            setPrimaryInputChildrenVisibility(window, View.GONE); overlay.setVisibility(View.VISIBLE);

            overlayContainerRef = new WeakReference<>(overlay); toolbarViewRef = new WeakReference<>(tb); radialWheelRef = new WeakReference<>(wheel);
            backspaceChipRef = new WeakReference<>(bs); sendChipRef = new WeakReference<>(sc); edgeHandleRef = new WeakReference<>(eh);
            floatingModeActive = true; shrunkOrbMode = shrunk; radialWheelOpen = orbDragging = backspaceChipAutoActive = false;
            RamblerVoiceTranslateStripOverlay.syncIfStarted();
            WINGS[WING_LEFT].reset(false); WINGS[WING_RIGHT].reset(false); edgeDockedSide = EDGE_DOCK_NONE; edgeDockedCenterYFrac = -1f;
            syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx); attachDecorLayoutListener(decor); attachInputViewGuard(decor);
            wakeOrbFromIdleDimOnMain(uiCtx); requestInsetsRelayout(svc, overlay); scheduleAutoStartIfEnabled(uiCtx);
        } catch (Throwable err) {
            if (decor != null) try { if (overlay != null && overlay.getParent() == decor) decor.removeView(overlay); View stale = findFloatingOverlay(decor); if (stale != null && stale.getParent() == decor) decor.removeView(stale); } catch (Throwable ignored) {}
            floatingModeActive = false; clearOverlayRefs(); try { restorePrimaryInputViews(window); } catch (Throwable ignored) {}
            logWarningSafely("enterFloatingMode failed", err);
        }
    }

    private static void syncToolbarAndChipsConfig(Context uiCtx, RamblerFloatingVoiceToolbarView tb, OrbSendChipView sc, OrbEdgeHandleView eh, EditorInfo info) {
        tb.setSideDockEnabled(RamblerEnhancementsSettings.readOrbSideDockEnabled(uiCtx));
        tb.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(uiCtx)));
        int ime = resolveImeAction(info); tb.setCurrentImeAction(ime); if (sc != null) sc.setCurrentImeAction(ime); syncActiveLanguageBadge(uiCtx, tb, eh);
    }

    private static void finishWheelInteractionOnMain(Context uiCtx) { syncBackspaceChipOnMain(uiCtx, false); scheduleIdleDimIfEligible(uiCtx); relayoutOverlay(); }

    private static void resumeFloatingOverlayOnMain(Context ctx, EditorInfo info) {
        try {
            InputMethodService svc = activeService.get(); if (svc == null || !floatingModeActive) return;
            Window win = resolveWindow(svc); View decor = win != null ? win.getDecorView() : resolveDecorView(svc, overlayContainerRef.get());
            Context uiCtx = resolveUiContext(decor, svc, ctx); FrameLayout ov = overlayContainerRef.get(); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
            if (ov == null || tb == null || ov.getParent() == null) { enterFloatingModeOnMain(uiCtx); return; }
            applyPaletteToActiveOverlayViews(sampleKeyboardPaletteFromWindow(uiCtx, win, null, true));
            setPrimaryInputChildrenVisibility(win, View.GONE); ov.setVisibility(View.VISIBLE);
            syncToolbarAndChipsConfig(uiCtx, tb, sendChipRef.get(), edgeHandleRef.get(), info);
            if (decor != null) {
                repositionOverlayWidgetsOnMain(uiCtx, decor, tb, true); attachInputViewGuard(decor);
                if (edgeDockedSide == EDGE_DOCK_NONE) {
                    tb.setVisibility(View.VISIBLE); OrbEdgeHandleView eh = edgeHandleRef.get();
                    if (eh != null) { eh.clearSystemGestureExclusion(); eh.setVisibility(View.GONE); }
                    syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx);
                }
            } else { tb.setVisibility(View.VISIBLE); syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx); }
            wakeOrbFromIdleDimOnMain(uiCtx); requestInsetsRelayout(svc, ov);
        } catch (Throwable err) { logWarningSafely("resumeFloatingOverlay failed", err); }
    }

    private static void exitFloatingModeOnMain() {
        try {
            cancelAllPendingRunnables(); detachInputViewGuard(); detachDecorLayoutListener();
            floatingModeActive = radialWheelOpen = orbDragging = backspaceChipAutoActive = false;
            clearEditorTracking(); edgeDockedSide = EDGE_DOCK_NONE; edgeDockedCenterYFrac = -1f; activeKeyboardPalette = null;
            LAST_TOUCHABLE_BOUNDS.setEmpty(); touchableRectCount = 0; resetTransientOverlayViewsOnMain(true, true); clearOverlayRefs();
            InputMethodService svc = activeService.get(); View restored = restorePrimaryInputViews(svc); hiddenGboardInputView = new WeakReference<>(null);
            RamblerVoiceTranslateStripOverlay.syncIfStarted();
            requestInsetsRelayout(svc, restored); if (RamblerOfflineVoiceController.isSessionActive()) RamblerOfflineVoiceController.onFloatingModeExitedMidSession();
        } catch (Throwable err) { logWarningSafely("exitFloatingMode failed", err); }
    }

    private static RamblerFloatingVoiceToolbarView.Listener createToolbarListener(final RamblerFloatingVoiceToolbarView tb, final RamblerRadialWheelView wheel) {
        return new RamblerFloatingVoiceToolbarView.Listener() {
            @Override public void onMicClicked() { dismissPillOnMain(SLOT_HINT_DISMISS, false); wakeOrbFromIdleDimOnMain(tb.getContext()); triggerDictationToggle(tb.getContext()); }
            @Override public void onBackspaceDeleteOne() { clearEditorTracking(); deleteOneCharacter(activeService.get()); }
            @Override public void onEnterClicked() { clearEditorTracking(); performEnterOrEditorAction(activeService.get()); }
            @Override public void onFullKeyboardClicked() { exitFloatingMode(); }
            @Override public void onLanguageCycleClicked() { Context c = tb.getContext(); wakeOrbFromIdleDimOnMain(c); applySwitchedLanguageOnMain(c, tb, RamblerVoiceOrbLanguageBridge.cycleNextLanguage(c), true); }
            @Override public void onFlipOrientationClicked() { flipOrientationInPlaceOnMain(tb.getContext(), tb); }
            @Override public void onShrinkToOrbClicked() { shrinkToOrbOnMain(tb.getContext(), tb); }
            @Override public void onSettingsClicked() { openConfiguredSettings(tb.getContext()); }
            @Override public void onButtonOrderChanged(int[] order) {
                Context c = tb.getContext(); boolean ok = RamblerEnhancementsSettings.writeFloatingToolbarButtonOrder(c, RamblerEnhancementsSettings.formatToolbarButtonOrderIds(order));
                if (!ok) tb.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(c)));
                showCommandFeedbackPillOnMain(ok ? "Toolbar order saved" : "Could not save toolbar order", null, null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
            }
            @Override public void onReorderModeChanged(boolean act) { if (act) showCommandFeedbackPillOnMain("Drag buttons \u00b7 tap \u2713 when done", null, null, 2400L); else { dismissPillOnMain(SLOT_FEEDBACK_DISMISS, true); relayoutOverlay(); } }
            @Override public boolean onOpenRadialWheel(int mode, float ax, float ay, float px, float py) {
                dismissWheelAndPills(true); Context c = tb.getContext(); RectF safe = computeSafeBounds(c, resolveOverlayDecor());
                boolean opened;
                if (mode == RamblerRadialWheelView.MODE_MIC_VOICE_WHEEL) {
                    RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(c);
                    opened = wheel.openMicVoiceWheel(RamblerEnhancementsSettings.readEffectiveVoiceTypingMode(c), tCfg.enabled,
                            RamblerMicWheelRuntime.formatWheelTranslateBadge(tCfg), ax, ay, px, py, safe);
                } else if (mode == RamblerRadialWheelView.MODE_ORB_WHEEL) {
                    RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(c);
                    opened = wheel.openOrbWithVoiceControls(RamblerVoiceOrbLanguageBridge.getEnabledLanguages(c),
                            RamblerEnhancementsSettings.readRadialWheelQuickActionsEnabled(c),
                            RamblerEnhancementsSettings.readEffectiveVoiceTypingMode(c), tCfg.enabled,
                            RamblerMicWheelRuntime.formatWheelTranslateBadge(tCfg), ax, ay, px, py, safe);
                } else {
                    opened = wheel.open(mode, RamblerVoiceOrbLanguageBridge.getEnabledLanguages(c), ax, ay, px, py, safe, false);
                }
                if (!opened) { syncBackspaceChipOnMain(c, false); return false; }
                radialWheelOpen = true; wakeOrbFromIdleDimOnMain(c); relayoutOverlay(); return true;
            }
            @Override public void onUpdateRadialWheelPointer(float ox, float oy) { wheel.updatePointer(ox, oy); }
            @Override public void onCommitRadialWheel() { wheel.commitAndDismiss(); }
            @Override public void onCancelRadialWheel() { wheel.cancelAndDismiss(); }
            @Override public void onDragStarted() {
                orbDragging = true; dismissWheelAndPills(true); wakeOrbFromIdleDimOnMain(tb.getContext());
                View d = resolveOverlayDecor(); if (d != null) tb.setDragBounds(computeSafeBounds(tb.getContext(), d));
            }
            @Override public void onDragFinished(int l, int t, boolean shrunk) { orbDragging = false; commitDraggedPositionOnMain(tb.getContext(), tb, l, t, shrunk); }
            @Override public void onEdgeDockRequested(int side, int cy, boolean shrunk) { orbDragging = false; dockToEdgeOnMain(tb.getContext(), side, cy); }
            @Override public void onInteractionCancelled() { orbDragging = false; scheduleIdleDimIfEligible(tb.getContext()); }
        };
    }

    private static void applySwitchedLanguageOnMain(Context ctx, RamblerFloatingVoiceToolbarView tb, RamblerVoiceOrbLanguageBridge.LanguageOption opt, boolean showPill) {
        if (opt != null && !opt.badge.isEmpty()) { applyLanguageBadgeToViews(opt.badge); enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(ctx); if (showPill) showLanguageSwitchFeedbackOnMain(opt); }
        else { if (tb != null) syncActiveLanguageBadge(ctx, tb, edgeHandleRef.get()); enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(ctx); }
    }

    private static void handleWheelSectorCommittedOnMain(Context uiCtx, RamblerRadialWheelView.Sector s) {
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
        switch (s.type) {
            case RamblerRadialWheelView.TYPE_EXPAND_TOOLBAR -> { if (tb != null) expandFromOrbOnMain(uiCtx, tb); }
            case RamblerRadialWheelView.TYPE_OPEN_SETTINGS -> openConfiguredSettings(uiCtx);
            case RamblerRadialWheelView.TYPE_ADD_LANGUAGES -> openGboardLanguageSettings(uiCtx);
            case RamblerRadialWheelView.TYPE_FULL_KEYBOARD -> exitFloatingModeOnMain();
            case RamblerRadialWheelView.ACTION_UNDO_LAST -> {
                clearEditorTracking(); boolean undone = false;
                try { undone = RamblerVoiceCommandRuntime.undoLastDictation(activeService.get()); } catch (Throwable e) { logWarningSafely("Undo last dictation from radial wheel failed", e); }
                showCommandFeedbackPill(undone ? "\u21a9 Undid" : "Nothing to undo", null); schedulePostEditorActionSync(uiCtx);
            }
            case RamblerRadialWheelView.ACTION_SEND_ENTER -> {
                clearEditorTracking(); InputMethodService svc = activeService.get(); int act = resolveImeAction(svc != null ? svc.getCurrentInputEditorInfo() : null);
                performEnterOrEditorAction(svc); showCommandFeedbackPill(act == EditorInfo.IME_ACTION_SEARCH ? "\ud83d\udd0d Search" : "\u21b5 Enter", null); schedulePostEditorActionSync(uiCtx);
            }
            case RamblerRadialWheelView.TYPE_LANGUAGE -> { if (s.languageOption != null) { wakeOrbFromIdleDimOnMain(uiCtx); boolean ok = RamblerVoiceOrbLanguageBridge.switchTo(uiCtx, s.languageOption); applySwitchedLanguageOnMain(uiCtx, tb, ok ? s.languageOption : null, ok); } }
            case RamblerRadialWheelView.TYPE_VOICE_MODE_RAMBLER_PLUS -> RamblerMicWheelRuntime.switchVoiceMode(uiCtx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, "Rambler+");
            case RamblerRadialWheelView.TYPE_VOICE_MODE_STANDARD -> RamblerMicWheelRuntime.switchVoiceMode(uiCtx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD, "Standard");
            case RamblerRadialWheelView.TYPE_VOICE_MODE_OFFLINE -> RamblerMicWheelRuntime.switchVoiceMode(uiCtx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, "Offline (Beta)");
            case RamblerRadialWheelView.TYPE_CYCLE_VOICE_MODE -> RamblerMicWheelRuntime.cycleVoiceMode(uiCtx);
            case RamblerRadialWheelView.TYPE_TOGGLE_TRANSLATE -> showCommandFeedbackPill(RamblerMicWheelRuntime.toggleTranslateDirect(uiCtx, activeService.get()), null);
            case RamblerRadialWheelView.TYPE_VOICE_SETTINGS -> {
                if (RamblerEnhancementsSettings.isOfflineVoiceMode(uiCtx)) HexInlineMenuView.openOfflineStudio(uiCtx);
                else HexInlineMenuView.openVoiceTranslateSettings(uiCtx);
            }
            default -> {}
        }
    }

    private static void flipOrientationInPlaceOnMain(Context uiCtx, RamblerFloatingVoiceToolbarView tb) {
        if (tb != null && !tb.isShrunk()) repositionCenteredModeSwitch(uiCtx, tb, false, !tb.isVertical(), false);
    }
    private static void shrinkToOrbOnMain(Context uiCtx, RamblerFloatingVoiceToolbarView tb) {
        if (tb != null && !tb.isShrunk()) repositionCenteredModeSwitch(uiCtx, tb, true, tb.isVertical(), true);
    }
    private static void repositionCenteredModeSwitch(Context uiCtx, RamblerFloatingVoiceToolbarView tb, boolean shrunk, boolean vert, boolean toOrb) {
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), tb)); tb.computePreferredSizePx(TMP_PREF_SIZE);
        int oldW = viewDim(tb.getWidth(), TMP_PREF_SIZE[0]), oldH = viewDim(tb.getHeight(), TMP_PREF_SIZE[1]);
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(tb); float cx = lp.leftMargin + oldW * 0.5f, cy = lp.topMargin + oldH * 0.5f;
        if (toOrb) { RamblerEnhancementsSettings.writeFloatingToolbarShrunk(uiCtx, true); shrunkOrbMode = true; }
        else RamblerEnhancementsSettings.writeFloatingToolbarOrientation(uiCtx, vert ? RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL : RamblerEnhancementsSettings.FLOATING_ORIENTATION_HORIZONTAL);
        tb.setMode(shrunk, vert); tb.computePreferredSizePx(TMP_PREF_SIZE);
        float sx = toOrb ? RamblerEnhancementsSettings.readFloatingOrbXFrac(uiCtx) : -1f, sy = toOrb ? RamblerEnhancementsSettings.readFloatingOrbYFrac(uiCtx) : -1f;
        int nl, nt;
        if (toOrb && sx >= 0f && sy >= 0f) { nl = marginFromFraction(sx, safe.left, safe.width(), TMP_PREF_SIZE[0]); nt = marginFromFraction(sy, safe.top, safe.height(), TMP_PREF_SIZE[1]); }
        else { nl = clampMarginToSafe(Math.round(cx - TMP_PREF_SIZE[0] * 0.5f), safe.left, safe.right, TMP_PREF_SIZE[0]); nt = clampMarginToSafe(Math.round(cy - TMP_PREF_SIZE[1] * 0.5f), safe.top, safe.bottom, TMP_PREF_SIZE[1]); persistWidgetFraction(uiCtx, nl, nt, TMP_PREF_SIZE[0], TMP_PREF_SIZE[1], safe, toOrb); }
        placeToolbarOnMain(tb, nl, nt, safe);
        if (toOrb) { syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx); wakeOrbFromIdleDimOnMain(uiCtx); maybeShowFirstTimeOrbHintOnMain(uiCtx, nl, nt, TMP_PREF_SIZE[0], TMP_PREF_SIZE[1], safe); }
        requestInsetsRelayout(activeService.get(), tb);
    }

    private static void expandFromOrbOnMain(Context uiCtx, RamblerFloatingVoiceToolbarView tb) {
        if (tb == null || !tb.isShrunk()) return;
        dismissWheelAndPills(true); cancelSlot(SLOT_IDLE_DIM);
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), tb));
        boolean vert = RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL.equals(RamblerEnhancementsSettings.readFloatingToolbarOrientation(uiCtx));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(uiCtx, false); shrunkOrbMode = false;
        tb.animate().cancel(); tb.setAlpha(1f); tb.setMode(false, vert); tb.computePreferredSizePx(TMP_PREF_SIZE);
        placeToolbarOnMain(tb, marginFromFraction(RamblerEnhancementsSettings.readFloatingToolbarXFrac(uiCtx), safe.left, safe.width(), TMP_PREF_SIZE[0]),
                marginFromFraction(RamblerEnhancementsSettings.readFloatingToolbarYFrac(uiCtx), safe.top, safe.height(), TMP_PREF_SIZE[1]), safe);
        requestInsetsRelayout(activeService.get(), tb);
    }

    private static void commitDraggedPositionOnMain(Context uiCtx, RamblerFloatingVoiceToolbarView tb, int lPx, int tPx, boolean shrunk) {
        if (tb == null) return;
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), tb)); tb.computePreferredSizePx(TMP_PREF_SIZE);
        int w = viewDim(tb.getWidth(), TMP_PREF_SIZE[0]), h = viewDim(tb.getHeight(), TMP_PREF_SIZE[1]);
        int cl = clampMarginToSafe(lPx, safe.left, safe.right, w), ct = clampMarginToSafe(tPx, safe.top, safe.bottom, h);
        if (shrunk && RamblerEnhancementsSettings.readOrbEdgeSnapEnabled(uiCtx)) cl = (cl + w * 0.5f) <= safe.centerX() ? Math.round(safe.left) : Math.max(Math.round(safe.left), Math.round(safe.right) - w);
        placeToolbarOnMain(tb, cl, ct, safe); persistWidgetFraction(uiCtx, cl, ct, w, h, safe, shrunk);
        EditorTextState st = (shrunk && RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx)))
                ? inspectEditorTextState(activeService.get(), lastKnownSelStart, lastKnownSelEnd, false) : null;
        syncBackspaceChipOnMain(uiCtx, st != null && (hasEligibleWingAction(uiCtx, st) || st.unknown), lastKnownSelStart, lastKnownSelEnd, st);
        wakeOrbFromIdleDimOnMain(uiCtx); requestInsetsRelayout(activeService.get(), tb);
    }

    private static void dockToEdgeOnMain(Context uiCtx, int side, int centerYPx) {
        if (!floatingModeActive || (side != EDGE_DOCK_LEFT && side != EDGE_DOCK_RIGHT)) return;
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); OrbEdgeHandleView h = edgeHandleRef.get(); FrameLayout ov = overlayContainerRef.get();
        if (tb == null || h == null || ov == null) return;
        dismissWheelAndPills(true); RamblerRadialWheelView w = radialWheelRef.get(); if (w != null && w.isWheelOpen()) w.cancelAndDismiss();
        radialWheelOpen = orbDragging = false;
        tb.animate().cancel(); tb.cancelTransientInteractions(); tb.setTranslationX(0f); tb.setTranslationY(0f); tb.setAlpha(1f); tb.setVisibility(View.GONE);
        edgeDockedSide = side; View decor = resolveDecorView(activeService.get(), ov); RectF safe = computeSafeBounds(uiCtx, decor);
        h.setSide(side); h.setActiveLanguageBadge(tb.getActiveLanguageBadge()); positionEdgeHandleOnMain(h, decor, safe, centerYPx);
        h.animate().cancel(); h.setAlpha(1f); h.setVisibility(View.VISIBLE); h.refreshSystemGestureExclusion(); wakeOrbFromIdleDimOnMain(uiCtx); relayoutOverlay();
    }

    private static void undockEdgeIfDockedOnMain(Context fb) {
        if (!floatingModeActive || edgeDockedSide == EDGE_DOCK_NONE) return;
        OrbEdgeHandleView h = edgeHandleRef.get(); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
        Context c = fb != null ? fb : (h != null ? h.getContext() : (tb != null ? tb.getContext() : activeService.get()));
        int cy = -1; if (h != null) { computeWidgetBoundsInOverlay(h, TMP_WIDGET_RECT); cy = TMP_WIDGET_RECT.centerY(); }
        undockFromEdgeOnMain(c, cy);
    }

    private static void undockFromEdgeOnMain(Context uiCtx, int cyPx) {
        if (!floatingModeActive || edgeDockedSide == EDGE_DOCK_NONE) return;
        int prevSide = edgeDockedSide; edgeDockedSide = EDGE_DOCK_NONE;
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); OrbEdgeHandleView h = edgeHandleRef.get(); FrameLayout ov = overlayContainerRef.get();
        if (h != null) { h.animate().cancel(); h.cancelInteractions(); h.clearSystemGestureExclusion(); h.setAlpha(1f); h.setVisibility(View.GONE); }
        if (tb == null || ov == null) return;
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), ov)); tb.computePreferredSizePx(TMP_PREF_SIZE);
        int w = TMP_PREF_SIZE[0], hh = TMP_PREF_SIZE[1], ins = dpToPx(uiCtx, shrunkOrbMode ? 48f : 10f), sL = Math.round(safe.left), maxL = Math.max(sL, Math.round(safe.right) - w);
        int tL = RamblerWaveformPrimitives.clampInt(prevSide == EDGE_DOCK_LEFT ? (sL + ins) : (maxL - ins), sL, maxL);
        int tCy = cyPx >= 0 ? cyPx : Math.round(safe.top + safe.height() * (edgeDockedCenterYFrac >= 0f ? edgeDockedCenterYFrac : 0.5f));
        int tT = clampMarginToSafe(Math.round(tCy - hh * 0.5f), safe.top, safe.bottom, hh);
        placeToolbarOnMain(tb, tL, tT, safe); tb.setSideDockEnabled(RamblerEnhancementsSettings.readOrbSideDockEnabled(uiCtx));
        tb.animate().cancel(); tb.setAlpha(1f); tb.setVisibility(View.VISIBLE); persistWidgetFraction(uiCtx, tL, tT, w, hh, safe, shrunkOrbMode);
        syncBackspaceChipOnFocusOrTransitionOnMain(uiCtx); wakeOrbFromIdleDimOnMain(uiCtx); relayoutOverlay();
    }

    private static void positionEdgeHandleOnMain(OrbEdgeHandleView h, View decor, RectF safe, int prefCy) {
        if (h == null) return;
        int hw = h.getPreferredWidthPx(), hh = h.getPreferredHeightPx(), dw = decor != null ? viewDim(decor.getWidth(), decor.getMeasuredWidth()) : 0; if (dw <= 0) dw = Math.round(safe.right);
        float dCy = prefCy >= 0 ? prefCy : (edgeDockedCenterYFrac >= 0f ? (safe.top + safe.height() * edgeDockedCenterYFrac) : safe.centerY());
        int topM = clampMarginToSafe(Math.round(dCy - hh * 0.5f), safe.top, safe.bottom, hh);
        if (safe.height() > 1f) edgeDockedCenterYFrac = RamblerWaveformPrimitives.clamp((topM + hh * 0.5f - safe.top) / safe.height(), 0f, 1f);
        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(h); lp.width = hw; lp.height = hh;
        lp.leftMargin = computeEdgeHandleLeftMargin(edgeDockedSide, safe, dw, hw); lp.topMargin = topM;
        h.setSide(edgeDockedSide); h.setDragBounds(safe); h.setLayoutParams(lp); h.setTranslationX(0f); h.setTranslationY(0f);
    }

    static int computeEdgeHandleLeftMargin(int side, RectF safe, int decorW, int handleW) {
        int maxL = Math.max(0, decorW - handleW), raw = side == EDGE_DOCK_RIGHT ? (safe != null ? Math.round(safe.right) - handleW : decorW - handleW) : (safe != null ? Math.round(safe.left) : 0);
        return Math.max(0, Math.min(raw, maxL));
    }

    private static void repositionOverlayWidgetsOnMain(Context uiCtx, View decor, RamblerFloatingVoiceToolbarView tb, boolean showEdge) {
        RectF safe = computeSafeBounds(uiCtx, decor); tb.setDragBounds(safe); tb.computePreferredSizePx(TMP_PREF_SIZE);
        computeInitialWidgetMargins(uiCtx, tb.isShrunk(), TMP_PREF_SIZE[0], TMP_PREF_SIZE[1], safe, TMP_PREF_SIZE);
        placeToolbarOnMain(tb, TMP_PREF_SIZE[0], TMP_PREF_SIZE[1], safe);
        OrbEdgeHandleView h = edgeHandleRef.get();
        if (edgeDockedSide != EDGE_DOCK_NONE && h != null) {
            if (showEdge) { tb.setVisibility(View.GONE); hideBackspaceChipOnMain(); h.setVisibility(View.VISIBLE); }
            positionEdgeHandleOnMain(h, decor, safe, -1); h.refreshSystemGestureExclusion();
        } else if (!showEdge) syncBackspaceChipOnMain(uiCtx, false);
    }

    private static void repositionForConfigurationChangeOnMain(InputMethodService svc, Boolean forcedDark) {
        if (!floatingModeActive) return;
        dismissWheelAndPills(false); RamblerRadialWheelView w = radialWheelRef.get(); if (w != null && w.isWheelOpen()) w.cancelAndDismiss();
        radialWheelOpen = orbDragging = false;
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); FrameLayout ov = overlayContainerRef.get(); if (tb == null || ov == null) return;
        View decor = resolveDecorView(svc, ov); Context uiCtx = resolveUiContext(decor, svc, tb.getContext()); tb.cancelTransientInteractions();
        applyPaletteToActiveOverlayViews(sampleKeyboardPaletteFromWindow(uiCtx, resolveWindow(svc), forcedDark, true));
        if (decor != null) repositionOverlayWidgetsOnMain(uiCtx, decor, tb, false);
        if (edgeDockedSide == EDGE_DOCK_NONE) syncBackspaceChipOnMain(uiCtx, false);
        requestInsetsRelayout(svc, ov);
    }

    private static void schedulePostStartInputPass(final Context ctx, final EditorInfo info) {
        scheduleSlot(SLOT_POST_START_INPUT, 0L, () -> {
            if (!floatingModeActive) return; InputMethodService svc = activeService.get(); if (svc == null) return;
            Window win = resolveWindow(svc);
            if (win != null) { applyPaletteToActiveOverlayViews(sampleKeyboardPaletteFromWindow(resolveUiContext(win.getDecorView(), svc, ctx), win, null, true)); setPrimaryInputChildrenVisibility(win, View.GONE); }
            FrameLayout ov = overlayContainerRef.get();
            if (ov != null && ov.getParent() != null) { ov.setVisibility(View.VISIBLE); if (shrunkOrbMode && edgeDockedSide == EDGE_DOCK_NONE) syncBackspaceChipOnFocusOrTransitionOnMain(resolveToolbarContext(ctx)); relayoutOverlay(); }
            else resumeFloatingOverlayOnMain(ctx, info);
        });
    }

    private static Boolean extractForcedDarkMode(Configuration c) {
        if (c == null) return null; int n = c.uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return n == Configuration.UI_MODE_NIGHT_YES ? Boolean.TRUE : (n == Configuration.UI_MODE_NIGHT_NO ? Boolean.FALSE : null);
    }
    private static Context resolveUiContext(View decor, InputMethodService svc, Context fb) { return (decor != null && decor.getContext() != null) ? decor.getContext() : (svc != null ? svc : fb); }

    private static boolean setPrimaryInputChildrenVisibility(Window win, int vis) {
        if (win == null || !(win.findViewById(android.R.id.inputArea) instanceof ViewGroup ia)) return false;
        View latest = null; boolean changed = false;
        for (int i = 0; i < ia.getChildCount(); i++) {
            View ch = ia.getChildAt(i); if (ch == null || FLOATING_OVERLAY_TAG.equals(ch.getTag())) continue;
            if (ch.getVisibility() != vis) { ch.setVisibility(vis); changed = true; }
            if (vis == View.VISIBLE || latest == null) latest = ch;
        }
        if (vis == View.GONE && latest != null) hiddenGboardInputView = new WeakReference<>(latest);
        return changed;
    }

    private static View restorePrimaryInputViews(Window win) {
        View restored = null;
        if (win != null) try {
            setPrimaryInputChildrenVisibility(win, View.VISIBLE);
            if (win.findViewById(android.R.id.inputArea) instanceof ViewGroup ia) for (int i = ia.getChildCount() - 1; i >= 0; i--) { View ch = ia.getChildAt(i); if (ch != null && !FLOATING_OVERLAY_TAG.equals(ch.getTag())) { restored = ch; break; } }
        } catch (Throwable ignored) {}
        View hidden = hiddenGboardInputView.get();
        if (hidden != null) { if (hidden.getVisibility() != View.VISIBLE) hidden.setVisibility(View.VISIBLE); if (restored == null) restored = hidden; }
        return restored;
    }
    private static View restorePrimaryInputViews(InputMethodService svc) { try { return restorePrimaryInputViews(resolveWindow(svc)); } catch (Throwable ignored) { return restorePrimaryInputViews((Window) null); } }

    private static void attachInputViewGuard(View decor) {
        if (decor == null) return;
        try {
            ViewTreeObserver vto = decor.getViewTreeObserver(); if (vto == null || !vto.isAlive()) return;
            ViewTreeObserver curVto = guardedVtoRef.get();
            if (guardedDecorRef.get() == decor && inputViewGuardListener != null && curVto == vto && curVto.isAlive()) return;
            detachInputViewGuard(); consecutivePreDrawCancels = 0;
            inputViewGuardListener = () -> {
                InputMethodService svc = activeService.get(); if (!floatingModeActive || svc == null) { consecutivePreDrawCancels = 0; return true; }
                try {
                    Window win = resolveWindow(svc);
                    if (win != null && setPrimaryInputChildrenVisibility(win, View.GONE)) { relayoutOverlay(); if (consecutivePreDrawCancels < MAX_PRE_DRAW_CANCELS) { consecutivePreDrawCancels++; return false; } }
                    else consecutivePreDrawCancels = 0;
                } catch (Throwable ignored) { consecutivePreDrawCancels = 0; }
                return true;
            };
            vto.addOnPreDrawListener(inputViewGuardListener); guardedDecorRef = new WeakReference<>(decor); guardedVtoRef = new WeakReference<>(vto);
        } catch (Throwable err) { logWarningSafely("attachInputViewGuard failed safely", err); }
    }

    private static void detachInputViewGuard() {
        View decor = guardedDecorRef.get(); ViewTreeObserver cachedVto = guardedVtoRef.get(); ViewTreeObserver.OnPreDrawListener l = inputViewGuardListener;
        guardedDecorRef = new WeakReference<>(null); guardedVtoRef = new WeakReference<>(null); inputViewGuardListener = null; consecutivePreDrawCancels = 0;
        if (l == null) return; removePreDrawListenerSafely(cachedVto, l);
        if (decor != null) try { ViewTreeObserver live = decor.getViewTreeObserver(); if (live != cachedVto) removePreDrawListenerSafely(live, l); } catch (Throwable ignored) {}
    }
    private static void removePreDrawListenerSafely(ViewTreeObserver vto, ViewTreeObserver.OnPreDrawListener l) { if (vto != null) try { if (vto.isAlive()) vto.removeOnPreDrawListener(l); } catch (Throwable ignored) {} }

    private static void enforceHiddenPrimaryInputAfterLanguageSwitchOnMain(final Context uiCtx) {
        if (!floatingModeActive) return;
        enforceHiddenPrimaryInputOnceOnMain(uiCtx); cancelPostLanguageSwitchPasses();
        for (long delay : POST_LANG_SWITCH_DELAYS_MS) {
            final Runnable pass = new Runnable() { @Override public void run() { PENDING_LANG_SWITCH_RUNNABLES.remove(this); if (floatingModeActive) enforceHiddenPrimaryInputOnceOnMain(uiCtx); } };
            PENDING_LANG_SWITCH_RUNNABLES.add(pass); if (delay <= 0L) MAIN_HANDLER.post(pass); else MAIN_HANDLER.postDelayed(pass, delay);
        }
    }

    private static void enforceHiddenPrimaryInputOnceOnMain(Context uiCtx) {
        InputMethodService svc = activeService.get(); if (svc == null || !floatingModeActive) return;
        try {
            if (uiCtx != null) { RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(uiCtx); endNativeRamblerAccessoryModeIfNeeded(uiCtx); }
            Window win = resolveWindow(svc); if (win != null) { setPrimaryInputChildrenVisibility(win, View.GONE); View d = win.getDecorView(); if (d != null) attachInputViewGuard(d); }
            FrameLayout ov = overlayContainerRef.get(); if (ov != null && ov.getParent() != null) { ov.setVisibility(View.VISIBLE); requestInsetsRelayout(svc, ov); }
        } catch (Throwable err) { logWarningSafely("enforceHiddenPrimaryInputOnceOnMain failed safely", err); }
    }

    private static void cancelPostLanguageSwitchPasses() { for (int i = 0; i < PENDING_LANG_SWITCH_RUNNABLES.size(); i++) MAIN_HANDLER.removeCallbacks(PENDING_LANG_SWITCH_RUNNABLES.get(i)); PENDING_LANG_SWITCH_RUNNABLES.clear(); }
    private static void showLanguageSwitchFeedbackOnMain(RamblerVoiceOrbLanguageBridge.LanguageOption o) { if (floatingModeActive && o != null) { String l = formatLanguageSwitchLabel(o); if (!l.isEmpty()) showCommandFeedbackPillOnMain(l, null, null, LANGUAGE_FEEDBACK_PILL_DURATION_MS); } }

    static String formatLanguageSwitchLabel(RamblerVoiceOrbLanguageBridge.LanguageOption opt) {
        if (opt == null) return ""; String badge = opt.badge == null ? "" : opt.badge.trim();
        if (RamblerFloatingVoiceToolbarView.isMixedBadge(badge) || isMixedBanglaOption(opt)) return "MIX \u00b7 Bangla + English";
        if (RamblerFloatingVoiceToolbarView.isPureBanglaBadge(badge) || isPureBanglaOption(opt)) return "\u09ac\u09be\u0982\u09b2\u09be \u00b7 Pure Bangla";
        if (isEnglishOption(opt)) return "EN \u00b7 English";
        String disp = opt.displayName == null ? "" : opt.displayName.trim();
        return (!badge.isEmpty() && !disp.isEmpty() && !badge.equalsIgnoreCase(disp)) ? (badge + " \u00b7 " + disp) : (!disp.isEmpty() ? disp : badge);
    }

    private static void wakeOrbFromIdleDimOnMain(Context uiCtx) {
        cancelSlot(SLOT_IDLE_DIM); wakeViewAlpha(toolbarViewRef.get()); wakeWingAlpha(backspaceChipRef.get(), WING_LEFT);
        wakeWingAlpha(sendChipRef.get(), WING_RIGHT); wakeViewAlpha(edgeHandleRef.get()); scheduleIdleDimIfEligible(uiCtx);
    }
    private static void wakeViewAlpha(View v) { if (v != null) { v.animate().cancel(); if (v.getAlpha() != 1f) v.setAlpha(1f); } }
    private static void wakeWingAlpha(View w, int s) { if (w != null && w.getVisibility() == View.VISIBLE && !WINGS[s].hiding && !WINGS[s].blooming && w.getAlpha() < 0.99f) { w.animate().cancel(); w.setAlpha(1f); } }

    private static void scheduleIdleDimIfEligible(Context uiCtx) {
        cancelSlot(SLOT_IDLE_DIM); if (!isIdleDimEligible() || uiCtx == null || !RamblerEnhancementsSettings.readOrbIdleDimEnabled(uiCtx)) return;
        final Context eff = uiCtx;
        scheduleSlot(SLOT_IDLE_DIM, IDLE_DIM_DELAY_MS, () -> {
            if (!isIdleDimEligible()) return; boolean rm = RamblerWaveformPrimitives.isReduceMotion(eff); float od = RamblerEnhancementsSettings.readOrbIdleDimAlpha(eff);
            float wd = RamblerWaveformPrimitives.clamp(od * 0.62f, 0.14f, 0.90f), hd = RamblerWaveformPrimitives.clamp(od * 0.94f, 0.18f, 0.92f);
            if (edgeDockedSide != EDGE_DOCK_NONE) { OrbEdgeHandleView h = edgeHandleRef.get(); if (h != null && h.getVisibility() == View.VISIBLE && !h.isTouchActive()) applyDimAlpha(h, hd, rm); return; }
            RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (tb == null || tb.getVisibility() != View.VISIBLE || tb.isTouchActive()) return;
            applyDimAlpha(tb, od, rm); dimWingIfSettled(backspaceChipRef.get(), WING_LEFT, wd, rm); dimWingIfSettled(sendChipRef.get(), WING_RIGHT, wd, rm);
        });
    }

    private static boolean isIdleDimEligible() { return floatingModeActive && (shrunkOrbMode || edgeDockedSide != EDGE_DOCK_NONE) && !radialWheelOpen && !orbDragging && activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE; }
    private static void dimWingIfSettled(View w, int s, float a, boolean rm) { if (w != null && w.getVisibility() == View.VISIBLE && !WINGS[s].hiding && !WINGS[s].blooming) applyDimAlpha(w, a, rm); }
    private static void applyDimAlpha(View v, float a, boolean rm) { if (v == null) return; if (rm) v.setAlpha(a); else { v.animate().cancel(); v.animate().alpha(a).setDuration(260L).start(); } }

    private static void maybeShowFirstTimeOrbHintOnMain(Context uiCtx, int ol, int ot, int ow, int oh, RectF safe) {
        FrameLayout ov = overlayContainerRef.get(); if (uiCtx == null || ov == null || RamblerEnhancementsSettings.readFloatingOrbHintShown(uiCtx)) return;
        RamblerEnhancementsSettings.writeFloatingOrbHintShown(uiCtx, true); dismissPillOnMain(SLOT_HINT_DISMISS, false);
        TextView hint = createStyledPill(uiCtx, resolveCurrentPalette(uiCtx), 12f, 12f, 7f, 16f, 0f); hint.setText("Tap to speak \u00b7 Hold for languages & actions");
        hint.setOnClickListener(v -> { dismissPillOnMain(SLOT_HINT_DISMISS, false); relayoutOverlay(); });
        measurePill(hint, Math.max(dpToPx(uiCtx, 140f), Math.round(safe.width() - ow - dpToPx(uiCtx, 16f))), TMP_PREF_SIZE);
        int gap = dpToPx(uiCtx, 8f); float cx = ol + ow * 0.5f; OrbBackspaceChipView bs = backspaceChipRef.get(); boolean bsVis = bs != null && bs.getVisibility() == View.VISIBLE;
        int hl = clampMarginToSafe(bsVis ? Math.round(cx - TMP_PREF_SIZE[0] * 0.5f) : (cx <= safe.centerX() ? (ol + ow + gap) : (ol - gap - TMP_PREF_SIZE[0])), safe.left, safe.right, TMP_PREF_SIZE[0]);
        int ht = clampMarginToSafe(bsVis ? ((ot - gap - TMP_PREF_SIZE[1]) >= Math.round(safe.top) ? (ot - gap - TMP_PREF_SIZE[1]) : (ot + oh + gap)) : Math.round(ot + (oh - TMP_PREF_SIZE[1]) * 0.5f), safe.top, safe.bottom, TMP_PREF_SIZE[1]);
        attachTimedPillOnMain(ov, hint, hl, ht, SLOT_HINT_DISMISS, ORB_HINT_DURATION_MS, false);
    }

    private static void showCommandFeedbackPillOnMain(final String lbl, final String actLbl, final Runnable act, long dur) {
        FrameLayout ov = overlayContainerRef.get(); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
        if (!floatingModeActive || ov == null || tb == null || ov.getParent() == null || ov.getVisibility() != View.VISIBLE) return;
        dismissPillOnMain(SLOT_FEEDBACK_DISMISS, true); Context uiCtx = tb.getContext(); RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), ov));
        RamblerKeyboardThemeSampler.KeyboardPalette pal = resolveCurrentPalette(uiCtx); TextView pill = createStyledPill(uiCtx, pal, 12.5f, 13f, 7.5f, 18f, 4f);
        if (act != null && actLbl != null && !actLbl.isEmpty()) {
            String full = lbl + " \u00b7 " + actLbl; SpannableString sp = new SpannableString(full);
            sp.setSpan(new ForegroundColorSpan(RamblerKeyboardThemeSampler.contrastRatio(pal.accent, pal.surface) >= 3.0 ? pal.accent : pal.foreground), full.length() - actLbl.length(), full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            pill.setText(sp);
        } else pill.setText(lbl);
        final AtomicBoolean invoked = new AtomicBoolean(false);
        pill.setOnClickListener(v -> { if (act != null && invoked.compareAndSet(false, true)) try { act.run(); } catch (Throwable e) { logWarningSafely("Feedback pill action failed", e); } dismissPillOnMain(SLOT_FEEDBACK_DISMISS, true); relayoutOverlay(); });
        measurePill(pill, Math.max(dpToPx(uiCtx, 120f), Math.round(safe.width() - dpToPx(uiCtx, 16f))), TMP_PREF_SIZE);
        int gap = dpToPx(uiCtx, 6f); computeWidgetBoundsInOverlay(tb, TMP_WIDGET_RECT);
        int pl = clampMarginToSafe(Math.round(TMP_WIDGET_RECT.centerX() - TMP_PREF_SIZE[0] * 0.5f), safe.left, safe.right, TMP_PREF_SIZE[0]);
        int pt = clampMarginToSafe((TMP_WIDGET_RECT.top - gap - TMP_PREF_SIZE[1] >= Math.round(safe.top)) ? (TMP_WIDGET_RECT.top - gap - TMP_PREF_SIZE[1]) : (TMP_WIDGET_RECT.bottom + gap), safe.top, safe.bottom, TMP_PREF_SIZE[1]);
        attachTimedPillOnMain(ov, pill, pl, pt, SLOT_FEEDBACK_DISMISS, dur, true); requestInsetsRelayout(activeService.get(), ov);
    }

    private static void measurePill(TextView p, int maxW, int[] out) { p.measure(View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)); out[0] = p.getMeasuredWidth(); out[1] = p.getMeasuredHeight(); }
    private static void attachTimedPillOnMain(FrameLayout ov, TextView pill, int l, int t, int sl, long dur, boolean fb) {
        RamblerRadialWheelView w = radialWheelRef.get(); int wIdx = w != null ? ov.indexOfChild(w) : -1;
        FrameLayout.LayoutParams lp = newWrapTopLeftLp(l, t); if (wIdx >= 0) ov.addView(pill, wIdx, lp); else ov.addView(pill, lp);
        if (fb) feedbackPillRef = new WeakReference<>(pill); else hintPillRef = new WeakReference<>(pill);
        scheduleSlot(sl, dur, () -> { dismissPillOnMain(sl, fb); relayoutOverlay(); });
    }
    private static TextView createStyledPill(Context c, RamblerKeyboardThemeSampler.KeyboardPalette p, float tDip, float hDip, float vDip, float rDip, float elDip) {
        TextView pill = new TextView(c); pill.setTextColor(p.foreground); pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, tDip);
        pill.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD)); int hp = dpToPx(c, hDip), vp = dpToPx(c, vDip);
        pill.setPadding(hp, vp, hp, vp); if (elDip > 0f) pill.setElevation(dpToPx(c, elDip));
        GradientDrawable bg = new GradientDrawable(); bg.setColor(p.surface); bg.setCornerRadius(dpToPx(c, rDip)); bg.setStroke(dpToPx(c, 1f), p.border);
        pill.setBackground(bg); return pill;
    }
    private static void dismissPillOnMain(int sl, boolean fb) { cancelSlot(sl); TextView p = fb ? feedbackPillRef.get() : hintPillRef.get(); if (fb) feedbackPillRef = new WeakReference<>(null); else hintPillRef = new WeakReference<>(null); if (p != null) { p.setVisibility(View.GONE); if (p.getParent() instanceof ViewGroup vg) vg.removeView(p); } }
    private static void dismissWheelAndPills(boolean hideChips) { dismissPillOnMain(SLOT_HINT_DISMISS, false); dismissPillOnMain(SLOT_FEEDBACK_DISMISS, true); if (hideChips) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; hideBackspaceChipOnMain(); } }

    private static OrbBackspaceChipView createBackspaceChip(final Context uiCtx, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        OrbBackspaceChipView chip = new OrbBackspaceChipView(uiCtx); chip.applyKeyboardPalette(pal); chip.setVisibility(View.GONE);
        chip.setListener(new OrbBackspaceChipView.Listener() {
            @Override public void onDeleteOne() { clearEditorTracking(); deleteOneCharacter(activeService.get()); }
            @Override public void onInteractionStart() { cancelSlot(SLOT_BS_AUTO_HIDE); cancelSlot(SLOT_POST_EDITOR_SYNC); wakeOrbFromIdleDimOnMain(resolveToolbarContext(uiCtx)); }
            @Override public void onInteractionEnd() { handleWingEndOrSendOnMain(uiCtx, false); }
        });
        return chip;
    }

    private static OrbSendChipView createSendChip(final Context uiCtx, RamblerKeyboardThemeSampler.KeyboardPalette pal, int initAct) {
        OrbSendChipView chip = new OrbSendChipView(uiCtx); chip.applyKeyboardPalette(pal); chip.setCurrentImeAction(initAct); chip.setVisibility(View.GONE);
        chip.setListener(new OrbSendChipView.Listener() {
            @Override public void onInteractionStart() { cancelSlot(SLOT_BS_AUTO_HIDE); wakeOrbFromIdleDimOnMain(resolveToolbarContext(uiCtx)); }
            @Override public void onInteractionCancelled() { if (!isShrunkOrbUnlocked()) return; Context c = resolveToolbarContext(uiCtx); if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(RamblerEnhancementsSettings.readOrbBackspaceChipMode(c)) && backspaceChipAutoActive) scheduleBackspaceChipAutoHide(); else scheduleIdleDimIfEligible(c); }
            @Override public void onSendTapped() {
                InputMethodService svc = activeService.get(); int act = resolveImeAction(svc != null ? svc.getCurrentInputEditorInfo() : null); performEnterOrEditorAction(svc);
                showCommandFeedbackPillOnMain(act == EditorInfo.IME_ACTION_SEARCH ? "\ud83d\udd0d Search" : "\u21b5 Enter", null, null, LANGUAGE_FEEDBACK_PILL_DURATION_MS);
                handleWingEndOrSendOnMain(uiCtx, true);
            }
        });
        return chip;
    }

    private static void handleWingEndOrSendOnMain(Context uiCtx, boolean sendTapped) {
        Context c = resolveToolbarContext(uiCtx); if (sendTapped) clearEditorTracking();
        String m = RamblerEnhancementsSettings.readOrbBackspaceChipMode(c);
        boolean auto = RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(m), smart = RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(m);
        if (sendTapped) {
            if (auto) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; hideBackspaceChipOnMain(); relayoutOverlay(); }
            else if (smart) { syncBackspaceChipOnMain(c, false); relayoutOverlay(); schedulePostEditorActionSync(c); }
            wakeOrbFromIdleDimOnMain(c); return;
        }
        if (!isShrunkOrbUnlocked()) return;
        if (smart) { syncBackspaceChipOnMain(c, false, -1, -1, null); relayoutOverlay(); schedulePostEditorActionSync(c); scheduleIdleDimIfEligible(c); }
        else if (auto && backspaceChipAutoActive) {
            EditorTextState st = inspectEditorTextState(activeService.get(), -1, -1, false);
            if (!st.unknown && !st.canDelete && !st.canSend) { backspaceChipAutoActive = false; syncBackspaceChipOnMain(c, false, -1, -1, st); relayoutOverlay(); scheduleIdleDimIfEligible(c); }
            else { scheduleBackspaceChipAutoHide(); schedulePostEditorActionSync(c); }
        } else scheduleIdleDimIfEligible(c);
    }

    static final class EditorTextState { final boolean canDelete, canSend, unknown; EditorTextState(boolean d, boolean s, boolean u) { canDelete = d; canSend = s; unknown = u; } }
    private static CharSequence safeReadIcText(InputConnection ic, int k) { try { return k == 0 ? ic.getSelectedText(0) : k == 1 ? ic.getTextBeforeCursor(1, 0) : ic.getTextAfterCursor(1, 0); } catch (Throwable ignored) { return null; } }

    static EditorTextState inspectEditorTextState(InputMethodService svc, int selS, int selE, boolean commitMem) {
        boolean selHint = selS >= 0 && selE >= 0 && selS != selE, collapsed = selS >= 0 && selS == selE, beforeHint = selS > 0, hintOrCommit = selHint || beforeHint || (commitMem && lastDictationCommittedInEditor);
        InputConnection ic = safeInputConnection(svc); if (ic == null) return new EditorTextState(hintOrCommit, hintOrCommit, false);
        if (!collapsed) { CharSequence sel = safeReadIcText(ic, 0); if (sel != null && sel.length() > 0) return new EditorTextState(true, true, false); }
        CharSequence bef = safeReadIcText(ic, 1); if (bef != null && bef.length() > 0) return new EditorTextState(true, true, false);
        CharSequence aft = safeReadIcText(ic, 2); if (bef == null && aft == null) return new EditorTextState(hintOrCommit, hintOrCommit, !hintOrCommit);
        boolean hasB = (bef == null) && (selHint || beforeHint), hasA = aft != null && aft.length() > 0;
        if (!hasB && !hasA && commitMem && lastDictationCommittedInEditor) return new EditorTextState(true, true, false);
        return new EditorTextState(hasB, hasB || hasA, false);
    }

    private static boolean hasEligibleWingAction(Context c, EditorTextState s) { return s.canDelete || (RamblerEnhancementsSettings.readOrbSendChipEnabled(c) && s.canSend); }
    private static boolean isBackspaceChipTouchActive() { OrbBackspaceChipView b = backspaceChipRef.get(); return b != null && b.isTouchActive(); }

    private static void updateDynamicWingsOnMain(int selS, int selE, boolean fromTap) {
        if (!isIdleShrunkOrbActive() || isBackspaceChipTouchActive()) return;
        FrameLayout ov = overlayContainerRef.get(); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
        if (tb == null || (fromTap && (ov == null || ov.getVisibility() != View.VISIBLE || tb.getVisibility() != View.VISIBLE))) return;
        Context uiCtx = tb.getContext(); String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx); if (!isDynamicWingMode(mode)) return;
        OrbBackspaceChipView bs = backspaceChipRef.get(); OrbSendChipView sc = sendChipRef.get();
        boolean prevB = isWingVisiblyActive(bs, WING_LEFT), prevS = isWingVisiblyActive(sc, WING_RIGHT);
        long now = SystemClock.uptimeMillis();
        if (fromTap && (prevB || prevS) && lastEditorTapWakeUptimeMs != Long.MIN_VALUE && now >= lastEditorTapWakeUptimeMs && (now - lastEditorTapWakeUptimeMs) < EDITOR_TAP_DEBOUNCE_MS) return;
        EditorTextState st = inspectEditorTextState(activeService.get(), selS, selE, false);
        boolean auto = RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(mode), elig = hasEligibleWingAction(uiCtx, st), wakeAuto = auto && (elig || (fromTap && st.unknown));
        if (fromTap && !wakeAuto && !elig) return;
        if (fromTap) lastEditorTapWakeUptimeMs = now;
        else if (auto && !st.unknown && !elig) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; }
        syncBackspaceChipOnMain(uiCtx, wakeAuto, selS, selE, st);
        boolean nowB = isWingVisiblyActive(bs, WING_LEFT), nowS = isWingVisiblyActive(sc, WING_RIGHT);
        if (prevB != nowB || prevS != nowS) relayoutOverlay();
        if (nowB || nowS) { if (fromTap || (!prevB && nowB) || (!prevS && nowS)) wakeOrbFromIdleDimOnMain(uiCtx); }
        else if (!fromTap) scheduleIdleDimIfEligible(uiCtx);
    }

    private static void schedulePostEditorActionSync(final Context ctx) {
        scheduleSlot(SLOT_POST_EDITOR_SYNC, 90L, () -> {
            if (!isIdleShrunkOrbActive() || isBackspaceChipTouchActive()) return;
            Context u = resolveToolbarContext(ctx); if (u == null) return; String m = RamblerEnhancementsSettings.readOrbBackspaceChipMode(u); if (!isDynamicWingMode(m)) return;
            EditorTextState st = inspectEditorTextState(activeService.get(), -1, -1, false);
            if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(m) && !st.unknown && !hasEligibleWingAction(u, st)) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; }
            syncBackspaceChipOnMain(u, false, -1, -1, st); relayoutOverlay(); scheduleIdleDimIfEligible(u);
        });
    }

    public static void refreshToolbarButtonOrderFromSettings(Context ctx) {
        if (ctx == null || !floatingModeActive) return; final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        runOnMain(() -> { RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (tb != null && floatingModeActive) { tb.exitReorderMode(); tb.setButtonOrder(RamblerEnhancementsSettings.parseToolbarButtonOrderIds(RamblerEnhancementsSettings.readFloatingToolbarButtonOrder(app))); relayoutOverlay(); } });
    }
    public static void refreshIdleDimFromSettings(Context ctx) {
        if (ctx == null || !floatingModeActive) return; final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        runOnMain(() -> { if (floatingModeActive) wakeOrbFromIdleDimOnMain(app); });
    }

    private static void syncBackspaceChipOnFocusOrTransitionOnMain(Context uiCtx) {
        if (uiCtx != null && isIdleShrunkOrbActive() && RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx))) {
            EditorTextState st = inspectEditorTextState(activeService.get(), lastKnownSelStart, lastKnownSelEnd, true);
            syncBackspaceChipOnMain(uiCtx, !st.unknown && hasEligibleWingAction(uiCtx, st), lastKnownSelStart, lastKnownSelEnd, st); return;
        }
        syncBackspaceChipOnMain(uiCtx, false);
    }

    private static void syncBackspaceChipOnMain(Context uiCtx, boolean trig) { syncBackspaceChipOnMain(uiCtx, trig, lastKnownSelStart, lastKnownSelEnd, null); }
    private static void syncBackspaceChipOnMain(Context uiCtx, boolean triggerAuto, int selS, int selE, EditorTextState preSt) {
        OrbBackspaceChipView chip = backspaceChipRef.get(); OrbSendChipView sc = sendChipRef.get(); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); FrameLayout ov = overlayContainerRef.get();
        if (chip == null || tb == null || ov == null) return;
        if (!isShrunkOrbUnlocked()) { hideBackspaceChipOnMain(); return; }
        String mode = RamblerEnhancementsSettings.readOrbBackspaceChipMode(uiCtx);
        if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_OFF.equals(mode)) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; hideBackspaceChipOnMain(); return; }
        boolean sendOn = sc != null && RamblerEnhancementsSettings.readOrbSendChipEnabled(uiCtx), rm = RamblerWaveformPrimitives.isReduceMotion(uiCtx), showBs = false, showSend = false;
        if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_ALWAYS.equals(mode)) { cancelSlot(SLOT_BS_AUTO_HIDE); showBs = true; showSend = sendOn; }
        else if (RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(mode)) {
            cancelSlot(SLOT_BS_AUTO_HIDE);
            if (activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE) { EditorTextState st = preSt != null ? preSt : inspectEditorTextState(activeService.get(), selS, selE, true); showBs = st.unknown || st.canDelete; showSend = sendOn && (st.unknown || st.canSend); }
        } else if (activeVoiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; }
        else {
            if (triggerAuto) { backspaceChipAutoActive = true; scheduleBackspaceChipAutoHide(); wakeOrbFromIdleDimOnMain(uiCtx); }
            if (backspaceChipAutoActive) {
                EditorTextState st = preSt != null ? preSt : inspectEditorTextState(activeService.get(), selS, selE, true);
                if (st.unknown || lastDictationCommittedInEditor) { showBs = true; showSend = sendOn; }
                else { showBs = st.canDelete; showSend = sendOn && st.canSend; if (!showBs && !showSend) { cancelSlot(SLOT_BS_AUTO_HIDE); backspaceChipAutoActive = false; } }
            }
        }
        if (!showBs && !showSend) { animateWingViewOnMain(chip, WING_LEFT, false, rm); animateWingViewOnMain(sc, WING_RIGHT, false, rm); return; }
        RectF safe = computeSafeBounds(uiCtx, resolveDecorView(activeService.get(), ov));
        if (showSend && sc != null) { InputMethodService ims = activeService.get(); EditorInfo li = ims != null ? ims.getCurrentInputEditorInfo() : null; if (li != null) sc.setCurrentImeAction(resolveImeAction(li)); }
        computeWidgetBoundsInOverlay(tb, TMP_WIDGET_RECT);
        if (showBs) positionWingChipOnMain(uiCtx, TMP_WIDGET_RECT, chip, chip.getPreferredSizePx(), true, safe);
        animateWingViewOnMain(chip, WING_LEFT, showBs, rm);
        if (showSend && sc != null) positionWingChipOnMain(uiCtx, TMP_WIDGET_RECT, sc, sc.getPreferredSizePx(), false, safe);
        animateWingViewOnMain(sc, WING_RIGHT, showSend, rm);
    }

    private static void animateWingViewOnMain(final View wing, final int side, final boolean show, boolean rm) {
        if (wing == null) return; final WingState st = WINGS[side]; boolean isLeft = side == WING_LEFT, canAnim = !rm && wing.isAttachedToWindow();
        if (show) {
            if (wing.getVisibility() == View.VISIBLE && !st.hiding) {
                if (st.blooming) { if (!canAnim) { st.blooming = false; st.animGen++; resetWingView(wing, false); } return; }
                if (wing.getTranslationX() != 0f) wing.setTranslationX(0f);
                if (wing.getScaleX() != 1f || wing.getScaleY() != 1f) { wing.setScaleX(1f); wing.setScaleY(1f); }
                if (wing.getAlpha() < 0.05f) { wing.animate().cancel(); wing.setAlpha(1f); }
                return;
            }
            st.hiding = false; wing.setVisibility(View.VISIBLE);
            if (!canAnim) { st.blooming = false; resetWingView(wing, false); return; }
            final int gen = ++st.animGen, sz = wing.getWidth() > 0 ? wing.getWidth() : dpToPx(wing.getContext(), 40f);
            st.blooming = true; wing.animate().cancel(); wing.setTranslationX((isLeft ? 1f : -1f) * sz * 0.45f); wing.setScaleX(0.68f); wing.setScaleY(0.68f); wing.setAlpha(0f);
            wing.animate().translationX(0f).scaleX(1f).scaleY(1f).alpha(1f).setDuration(isLeft ? 165L : 180L).withEndAction(() -> { if (st.animGen == gen) st.blooming = false; relayoutOverlay(); }).start();
            return;
        }
        if (wing instanceof BaseOverlayControlView ctrl) ctrl.cancelInteractions();
        if (wing.getVisibility() != View.VISIBLE) { st.hiding = st.blooming = false; resetWingView(wing, false); return; }
        if (st.hiding && canAnim) return; st.hiding = true; st.blooming = false; final int gen = ++st.animGen;
        if (!canAnim) { resetWingView(wing, true); st.hiding = false; return; }
        int sz = wing.getWidth() > 0 ? wing.getWidth() : dpToPx(wing.getContext(), 40f); wing.animate().cancel();
        wing.animate().translationX((isLeft ? 1f : -1f) * sz * 0.42f).scaleX(0.68f).scaleY(0.68f).alpha(0f).setDuration(130L).withEndAction(() -> { if (st.animGen == gen) { st.hiding = false; resetWingView(wing, true); } }).start();
    }

    private static void positionWingChipOnMain(Context uiCtx, Rect orb, View wing, int sz, boolean isLeft, RectF safe) {
        int sL = Math.round(safe.left), sT = Math.round(safe.top), sR = Math.round(safe.right), sB = Math.round(safe.bottom), maxL = Math.max(sL, sR - sz), maxT = Math.max(sT, sB - sz);
        int centerT = RamblerWaveformPrimitives.clampInt(Math.round(orb.centerY() - sz * 0.5f), sT, maxT), diag = dpToPx(uiCtx, 2f);
        int diagT = (orb.top - sz + diag >= sT) ? (orb.top - sz + diag) : RamblerWaveformPrimitives.clampInt(orb.bottom - diag, sT, maxT);
        boolean fits = isLeft ? (orb.left - sz >= sL) : (orb.right + sz <= sR); FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(wing);
        lp.width = lp.height = sz; lp.leftMargin = fits ? (isLeft ? orb.left - sz : orb.right) : (isLeft ? sL : maxL); lp.topMargin = fits ? centerT : diagT; wing.setLayoutParams(lp);
    }

    private static void hideBackspaceChipOnMain() { WINGS[WING_LEFT].reset(true); WINGS[WING_RIGHT].reset(true); for (BaseOverlayControlView c : new BaseOverlayControlView[]{backspaceChipRef.get(), sendChipRef.get()}) if (c != null) { c.cancelInteractions(); resetWingView(c, true); } }
    private static void resetWingView(View w, boolean hide) { w.animate().cancel(); w.setTranslationX(0f); w.setScaleX(1f); w.setScaleY(1f); w.setAlpha(1f); if (hide) w.setVisibility(View.GONE); }
    private static void scheduleBackspaceChipAutoHide() { scheduleSlot(SLOT_BS_AUTO_HIDE, BACKSPACE_CHIP_AUTO_HIDE_MS, () -> { backspaceChipAutoActive = false; hideBackspaceChipOnMain(); relayoutOverlay(); RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (tb != null) scheduleIdleDimIfEligible(tb.getContext()); }); }

    private static RamblerKeyboardThemeSampler.KeyboardPalette sampleKeyboardPaletteFromWindow(Context uiCtx, Window win, Boolean forcedDark, boolean allowHidden) {
        View root = null;
        if (win != null && win.findViewById(android.R.id.inputArea) instanceof ViewGroup ia) {
            View fb = null;
            for (int i = 0; i < ia.getChildCount(); i++) { View ch = ia.getChildAt(i); if (ch == null || FLOATING_OVERLAY_TAG.equals(ch.getTag())) continue; if (ch.getVisibility() == View.VISIBLE) { root = ch; break; } if (fb == null) fb = ch; }
            if (root == null) root = fb;
        }
        return RamblerKeyboardThemeSampler.sampleFromInputView(uiCtx, root != null ? root : hiddenGboardInputView.get(), forcedDark, allowHidden);
    }

    private static void applyPaletteToActiveOverlayViews(RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        if (pal == null) return; activeKeyboardPalette = pal;
        RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (tb != null) tb.applyKeyboardPalette(pal);
        RamblerRadialWheelView w = radialWheelRef.get(); if (w != null) w.applyKeyboardPalette(pal);
        for (BaseOverlayControlView c : new BaseOverlayControlView[]{backspaceChipRef.get(), sendChipRef.get(), edgeHandleRef.get()}) if (c != null) c.applyKeyboardPalette(pal);
    }
    private static RamblerKeyboardThemeSampler.KeyboardPalette resolveCurrentPalette(Context c) { RamblerKeyboardThemeSampler.KeyboardPalette k = activeKeyboardPalette; return k != null ? k : RamblerKeyboardThemeSampler.fallbackPalette(c, null); }

    private static RamblerVoiceOrbLanguageBridge.LanguageOption matchLanguageOption(List<RamblerVoiceOrbLanguageBridge.LanguageOption> en, String rawQ) {
        String q = rawQ.trim().toLowerCase(Locale.US);
        boolean mixed = q.contains("mixed") || q.contains("banglish") || q.contains("translit") || q.contains("phonetic") || q.contains("abc");
        boolean bn = !mixed && (q.equals("bn") || q.equals("bn-bd") || q.equals("bn-in") || q.equals("bangla") || q.equals("bengali") || q.contains("\u09ac\u09be\u0982\u09b2\u09be"));
        boolean isEn = !mixed && !bn && (q.equals("en") || q.startsWith("en-") || q.equals("english") || q.equals("us") || q.equals("uk"));
        if (mixed || bn || isEn) { for (RamblerVoiceOrbLanguageBridge.LanguageOption o : en) if (o != null && ((mixed && isMixedBanglaOption(o)) || (bn && isPureBanglaOption(o)) || (isEn && isEnglishOption(o)))) return o; return null; }
        for (RamblerVoiceOrbLanguageBridge.LanguageOption o : en) { if (o == null) continue; String tag = o.languageTag.toLowerCase(Locale.US).replace('_', '-'); if (tag.equals(q) || tag.startsWith(q + "-") || o.badge.toLowerCase(Locale.US).equals(q) || o.displayName.toLowerCase(Locale.US).contains(q)) return o; }
        return null;
    }

    private static boolean isMixedBanglaOption(RamblerVoiceOrbLanguageBridge.LanguageOption o) {
        String loc = o.languageTag.toLowerCase(Locale.US).replace('_', '-'), lay = o.layoutId.toLowerCase(Locale.US), d = o.displayName.toLowerCase(Locale.US);
        boolean isBn = loc.equals("bn") || loc.startsWith("bn-") || lay.contains("bengali") || lay.contains("bangla");
        return o.badge.contains("\u2192") || d.contains("mixed") || d.contains("\u2192") || lay.contains("translit") || lay.contains("bengali_latin")
                || lay.contains("bangla_latin") || lay.contains("phonetic") || loc.equals("bn-xu") || loc.startsWith("bn-xu-")
                || loc.equals("bn-xa") || loc.startsWith("bn-xa-") || (isBn && (loc.contains("-latn") || lay.equals("qwerty") || lay.contains("|qwerty") || lay.contains("qwerty|")));
    }
    private static boolean isPureBanglaOption(RamblerVoiceOrbLanguageBridge.LanguageOption o) { if (isMixedBanglaOption(o)) return false; String l = o.languageTag.toLowerCase(Locale.US).replace('_', '-'), y = o.layoutId.toLowerCase(Locale.US); return l.equals("bn") || l.startsWith("bn-") || y.contains("bengali") || y.contains("bangla") || o.badge.contains("\u09ac\u09be\u0982"); }
    private static boolean isEnglishOption(RamblerVoiceOrbLanguageBridge.LanguageOption o) { String l = o.languageTag.toLowerCase(Locale.US).replace('_', '-'); return l.equals("en") || l.startsWith("en-") || "EN".equalsIgnoreCase(o.badge) || "US".equalsIgnoreCase(o.badge) || "UK".equalsIgnoreCase(o.badge) || o.displayName.toLowerCase(Locale.US).contains("english"); }

    private static void notifyVoiceCommandEditorChangedSafely(EditorInfo info) { try { RamblerVoiceCommandRuntime.onEditorFieldChanged(info); } catch (Throwable ignored) {} }
    private interface IntentFactory { Intent create(Context ctx); }
    private static Intent buildGboardSettingsIntent(Context ctx, String act) { Intent i = act != null ? new Intent(act) : new Intent(); if (ctx != null && ctx.getPackageName() != null) i.setClassName(ctx.getPackageName(), GBOARD_SETTINGS_ACTIVITY); return i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP); }
    static Intent buildOpenGboardMainSettingsIntent(Context c) { return buildGboardSettingsIntent(c, Intent.ACTION_MAIN); }
    static Intent buildOpenRamblerEnhancementsHubIntent(Context c) { return new Intent(c, RamblerEnhancementsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP); }
    static Intent buildOpenRamblerOrbSettingsIntent(Context c) { return buildOpenRamblerEnhancementsHubIntent(c).putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_VOICE_ORB); }
    static Intent buildOpenConfiguredSettingsIntent(Context c) { String t = RamblerEnhancementsSettings.readOrbSettingsTarget(c); return RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ENHANCEMENTS.equals(t) ? buildOpenRamblerEnhancementsHubIntent(c) : RamblerEnhancementsSettings.ORB_SETTINGS_TARGET_ORB.equals(t) ? buildOpenRamblerOrbSettingsIntent(c) : buildOpenGboardMainSettingsIntent(c); }
    static Intent buildOpenGboardLanguageSettingsIntent(Context c) { return buildGboardSettingsIntent(c, ACTION_IME_LANGUAGE_SETTINGS); }
    static boolean openConfiguredSettings(Context c) { return launchSettingsIntent(c, RamblerVoiceOrbRuntime::buildOpenConfiguredSettingsIntent, RamblerVoiceOrbRuntime::buildOpenRamblerEnhancementsHubIntent, true, "Failed to open configured Settings destination"); }
    static boolean openRamblerOrbSettings(Context c) { return launchSettingsIntent(c, RamblerVoiceOrbRuntime::buildOpenRamblerOrbSettingsIntent, null, false, "Failed to open Rambler Orb Settings"); }
    static boolean openGboardLanguageSettings(Context c) { return launchSettingsIntent(c, RamblerVoiceOrbRuntime::buildOpenGboardLanguageSettingsIntent, x -> buildGboardSettingsIntent(x, null), false, "Failed to open Gboard Language Settings"); }

    private static boolean launchSettingsIntent(Context c, IntentFactory prim, IntentFactory fb, boolean skipIfHub, String errMsg) {
        Context lc = c != null ? c : activeService.get(); if (lc == null) return false;
        try {
            Intent intent = prim.create(lc); ActivityLaunchHook hk = testActivityLaunchHook; if (hk != null) return hk.launch(lc, intent);
            try { lc.startActivity(intent); return true; } catch (Throwable pErr) {
                if (fb != null) { String cls = intent.getComponent() != null ? intent.getComponent().getClassName() : null; if (!skipIfHub || !RamblerEnhancementsActivity.class.getName().equals(cls)) { lc.startActivity(fb.create(lc)); return true; } }
                throw pErr;
            }
        } catch (Throwable err) { logWarningSafely(errMsg, err); return false; }
    }

    static void triggerDictationToggle(Context ctx) {
        try {
            InputMethodService ims = activeService.get();
            if (ctx != null && RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) { if (ims != null) RamblerOfflineVoiceController.toggleOrStart(ctx, ims); else RamblerOfflineVoiceController.toggleOrStartFromMic(ctx); return; }
            if (ctx != null && RamblerEnhancementsSettings.readDirectAsrEnabled(ctx) && ims != null) { RamblerDirectAsrController.toggleOrStart(ctx, ims, RamblerEnhancementsSettings.buildDirectAsrControllerConfig(ctx)); return; }
            RamblerSpacebarTrigger.toggleRamblerDictation(ctx);
        } catch (Throwable err) { logWarningSafely("Failed to trigger dictation toggle from floating toolbar", err); }
    }

    static void deleteOneCharacter(InputMethodService svc) {
        InputConnection ic = safeInputConnection(svc); if (ic == null) return;
        try { CharSequence sel = ic.getSelectedText(0); if (sel != null && sel.length() > 0) ic.commitText("", 1); else if (!ic.deleteSurroundingTextInCodePoints(1, 0)) ic.deleteSurroundingText(1, 0); }
        catch (Throwable err) { logWarningSafely("Backspace action failed", err); }
    }

    static void performEnterOrEditorAction(InputMethodService svc) {
        InputConnection ic = safeInputConnection(svc); if (ic == null) return;
        try {
            EditorInfo info = svc.getCurrentInputEditorInfo(); int act = resolveImeAction(info);
            if (info != null && (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0 && act != EditorInfo.IME_ACTION_NONE && act != EditorInfo.IME_ACTION_UNSPECIFIED) ic.performEditorAction(act);
            else { ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)); ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)); }
        } catch (Throwable err) { logWarningSafely("Enter/Send action failed", err); }
    }

    private static InputConnection safeInputConnection(InputMethodService s) { if (s == null) return null; try { return s.getCurrentInputConnection(); } catch (Throwable ignored) { return null; } }
    private static int resolveImeAction(EditorInfo i) { return (i == null || (i.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) ? EditorInfo.IME_ACTION_NONE : (i.imeOptions & EditorInfo.IME_MASK_ACTION); }
    private static void scheduleAutoStartIfEnabled(final Context ctx) { cancelSlot(SLOT_AUTO_START); if (ctx != null && RamblerEnhancementsSettings.readFloatingToolbarAutoStart(ctx) && !isDictationActive(ctx)) scheduleSlot(SLOT_AUTO_START, AUTO_START_DELAY_MS, () -> { if (floatingModeActive && !isDictationActive(ctx)) triggerDictationToggle(ctx); }); }
    private static boolean isDictationActive(Context c) { return RamblerDirectAsrController.isActive() || RamblerOfflineVoiceController.isSessionActive() || RamblerSpacebarTrigger.isRamblerDictationActive(c); }

    private static void endNativeRamblerAccessoryModeIfNeeded(Context ctx) {
        String nc = RamblerDynamicConfig.VOICE_ORB_NATIVE_TOOLBAR_CLASS, im = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD, em = RamblerDynamicConfig.VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD;
        if (nc == null || nc.isEmpty() || im == null || im.isEmpty() || em == null || em.isEmpty()) return;
        Class<?> cls = RamblerReflect.classOrNull(nc, (ctx != null && ctx.getClassLoader() != null) ? ctx.getClassLoader() : RamblerVoiceOrbRuntime.class.getClassLoader());
        Method isM = RamblerReflect.findMethod(cls, im), endM = RamblerReflect.findMethod(cls, em);
        if (isM != null && endM != null) try { if (Boolean.TRUE.equals(isM.invoke(null))) endM.invoke(null); } catch (Throwable ignored) {}
    }

    private static void syncActiveLanguageBadge(Context ctx, RamblerFloatingVoiceToolbarView tb, OrbEdgeHandleView eh) {
        if (tb == null && eh == null) return; String badge = null;
        RamblerVoiceOrbLanguageBridge.LanguageOption act = RamblerVoiceOrbLanguageBridge.getActiveLanguage(ctx);
        if (act != null && !act.badge.isEmpty()) badge = act.badge;
        else { List<RamblerVoiceOrbLanguageBridge.LanguageOption> en = RamblerVoiceOrbLanguageBridge.getEnabledLanguages(ctx); if (!en.isEmpty() && !en.get(0).badge.isEmpty()) badge = en.get(0).badge; }
        if (badge != null) { if (tb != null) tb.setActiveLanguageBadge(badge); if (eh != null) eh.setActiveLanguageBadge(badge); }
    }

    private static void attachDecorLayoutListener(View decor) {
        detachDecorLayoutListener(); if (decor == null) return;
        decorLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> {
            if (!floatingModeActive || (r - l == or - ol && b - t == ob - ot)) return; RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get();
            if (tb != null) { repositionOverlayWidgetsOnMain(resolveUiContext(v, activeService.get(), tb.getContext()), v, tb, false); relayoutOverlay(); }
        };
        decor.addOnLayoutChangeListener(decorLayoutListener); observedDecorRef = new WeakReference<>(decor);
    }
    private static void detachDecorLayoutListener() { View d = observedDecorRef.get(); View.OnLayoutChangeListener l = decorLayoutListener; observedDecorRef = new WeakReference<>(null); decorLayoutListener = null; if (d != null && l != null) try { d.removeOnLayoutChangeListener(l); } catch (Throwable ignored) {} }

    private static void computeInitialWidgetMargins(Context uiCtx, boolean shrunk, int w, int h, RectF safe, int[] out) {
        float xf = shrunk ? RamblerEnhancementsSettings.readFloatingOrbXFrac(uiCtx) : -1f, yf = shrunk ? RamblerEnhancementsSettings.readFloatingOrbYFrac(uiCtx) : -1f;
        if (!shrunk || xf < 0f || yf < 0f) { xf = RamblerEnhancementsSettings.readFloatingToolbarXFrac(uiCtx); yf = RamblerEnhancementsSettings.readFloatingToolbarYFrac(uiCtx); }
        out[0] = marginFromFraction(xf, safe.left, safe.width(), w); out[1] = marginFromFraction(yf, safe.top, safe.height(), h);
    }
    private static int marginFromFraction(float f, float st, float sp, int sz) { return Math.round(st + RamblerWaveformPrimitives.clamp(f, 0f, 1f) * Math.max(0f, sp - sz)); }
    private static void persistWidgetFraction(Context uiCtx, int l, int t, int w, int h, RectF safe, boolean shrunk) {
        float ax = Math.max(0f, safe.width() - w), ay = Math.max(0f, safe.height() - h);
        float xf = ax > 1f ? RamblerWaveformPrimitives.clamp((l - safe.left) / ax, 0f, 1f) : 0.5f, yf = ay > 1f ? RamblerWaveformPrimitives.clamp((t - safe.top) / ay, 0f, 1f) : 0.5f;
        if (shrunk) RamblerEnhancementsSettings.writeFloatingOrbPosition(uiCtx, xf, yf); else RamblerEnhancementsSettings.writeFloatingToolbarPosition(uiCtx, xf, yf);
    }

    static RectF computeSafeBounds(Context ctx, View decor) {
        int w = decor != null ? viewDim(decor.getWidth(), decor.getMeasuredWidth()) : 0, h = decor != null ? viewDim(decor.getHeight(), decor.getMeasuredHeight()) : 0;
        if ((w <= 0 || h <= 0) && ctx != null && ctx.getResources() != null) { DisplayMetrics dm = ctx.getResources().getDisplayMetrics(); if (w <= 0) w = dm.widthPixels; if (h <= 0) h = dm.heightPixels; }
        if (w <= 0) w = dpToPx(ctx, 360f); if (h <= 0) h = dpToPx(ctx, 640f);
        int iL = dpToPx(ctx, 4f), iT = dpToPx(ctx, 24f), iR = dpToPx(ctx, 4f), iB = dpToPx(ctx, 20f);
        if (decor != null) try {
            WindowInsets wi = decor.getRootWindowInsets();
            if (wi != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { Api30InsetsHelper.readSystemAndCutoutInsets(wi, TMP_INSETS); iL = Math.max(iL, TMP_INSETS[0]); iT = Math.max(iT, TMP_INSETS[1]); iR = Math.max(iR, TMP_INSETS[2]); iB = Math.max(iB, TMP_INSETS[3]); }
                else { @SuppressWarnings("deprecation") int sL = wi.getSystemWindowInsetLeft(), sT = wi.getSystemWindowInsetTop(), sR = wi.getSystemWindowInsetRight(), sB = wi.getSystemWindowInsetBottom();
                    iL = Math.max(iL, sL); iT = Math.max(iT, sT); iR = Math.max(iR, sR); iB = Math.max(iB, sB); }
            }
        } catch (Throwable ignored) {}
        float l = Math.min(iL, w * 0.25f), t = Math.min(iT, h * 0.25f);
        return new RectF(l, t, Math.max(l + 1f, w - Math.min(iR, w * 0.25f)), Math.max(t + 1f, h - Math.min(iB, h * 0.25f)));
    }

    private static void computeWidgetBoundsInOverlay(View w, Rect out) {
        int pw, ph;
        if (w instanceof RamblerFloatingVoiceToolbarView tb) { tb.computePreferredSizePx(TMP_PREF_SIZE); pw = TMP_PREF_SIZE[0]; ph = TMP_PREF_SIZE[1]; }
        else if (w instanceof OrbEdgeHandleView eh) { pw = eh.getPreferredWidthPx(); ph = eh.getPreferredHeightPx(); } else { pw = w.getMeasuredWidth(); ph = w.getMeasuredHeight(); }
        boolean lp = w.isLayoutRequested(); int ww = (!lp && w.getWidth() > 0) ? w.getWidth() : pw, hh = (!lp && w.getHeight() > 0) ? w.getHeight() : ph;
        ViewGroup.LayoutParams rlp = w.getLayoutParams();
        int l = (rlp instanceof ViewGroup.MarginLayoutParams m ? m.leftMargin : w.getLeft()) + Math.round(w.getTranslationX()), t = (rlp instanceof ViewGroup.MarginLayoutParams m ? m.topMargin : w.getTop()) + Math.round(w.getTranslationY());
        out.set(l, t, l + ww, t + hh);
    }

    private static boolean computeChildBoundsInDecor(FrameLayout ov, View ch, boolean ignT, Rect out) {
        boolean p = ch.isLayoutRequested(); int w = (!p && ch.getWidth() > 0) ? ch.getWidth() : ch.getMeasuredWidth(), h = (!p && ch.getHeight() > 0) ? ch.getHeight() : ch.getMeasuredHeight();
        ViewGroup.LayoutParams rlp = ch.getLayoutParams(); if (w <= 0 && rlp != null && rlp.width > 0) w = rlp.width; if (h <= 0 && rlp != null && rlp.height > 0) h = rlp.height;
        if (w <= 0 || h <= 0) { out.setEmpty(); return false; }
        boolean useM = rlp instanceof ViewGroup.MarginLayoutParams m && (p || (ch.getLeft() == 0 && ch.getTop() == 0 && (m.leftMargin != 0 || m.topMargin != 0)));
        int l = ov.getLeft() + (useM ? ((ViewGroup.MarginLayoutParams) rlp).leftMargin : ch.getLeft()), t = ov.getTop() + (useM ? ((ViewGroup.MarginLayoutParams) rlp).topMargin : ch.getTop());
        if (!ignT) { l += Math.round(ch.getTranslationX()); t += Math.round(ch.getTranslationY()); }
        out.set(l, t, l + w, t + h); return true;
    }

    private static boolean expandAndClampRect(Rect raw, int pad, int mw, int mh, Rect out) {
        if (raw == null || raw.isEmpty()) { out.setEmpty(); return false; }
        int l = Math.max(0, raw.left - pad), t = Math.max(0, raw.top - pad), r = Math.min(mw, raw.right + pad), b = Math.min(mh, raw.bottom + pad);
        if (r > l && b > t) { out.set(l, t, r, b); return true; } out.setEmpty(); return false;
    }

    private static void unionVisibleChildIntoInsets(FrameLayout ov, View ch, int pad, int dw, int dh, Region reg, Rect env, boolean ignT) {
        if (ch == null || ch.getVisibility() != View.VISIBLE || !computeChildBoundsInDecor(ov, ch, ignT, TMP_CHILD_RECT) || !expandAndClampRect(TMP_CHILD_RECT, pad, dw, dh, TMP_EXPANDED_RECT)) return;
        if (reg != null) reg.op(TMP_EXPANDED_RECT, Region.Op.UNION);
        if (touchableRectCount < MAX_TOUCHABLE_RECTS) TOUCHABLE_RECT_POOL[touchableRectCount++].set(TMP_EXPANDED_RECT);
        env.union(TMP_EXPANDED_RECT);
    }

    private static FrameLayout.LayoutParams ensureWidgetLayoutParams(View w) { if (w.getLayoutParams() instanceof FrameLayout.LayoutParams flp) { flp.gravity = Gravity.TOP | Gravity.LEFT; return flp; } return newWrapTopLeftLp(0, 0); }
    private static FrameLayout.LayoutParams newWrapTopLeftLp(int l, int t) { FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT); lp.gravity = Gravity.TOP | Gravity.LEFT; lp.leftMargin = l; lp.topMargin = t; return lp; }
    private static void placeToolbarOnMain(RamblerFloatingVoiceToolbarView tb, int l, int t, RectF s) { FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(tb); lp.leftMargin = l; lp.topMargin = t; tb.setLayoutParams(lp); tb.setTranslationX(0f); tb.setTranslationY(0f); tb.setDragBounds(s); }
    private static int clampMarginToSafe(int v, float s, float e, int sz) { int m = Math.round(s); return RamblerWaveformPrimitives.clampInt(v, m, Math.max(m, Math.round(e) - sz)); }
    private static int viewDim(int a, int m) { return a > 0 ? a : m; }
    private static View findFloatingOverlay(ViewGroup d) { for (int i = 0; i < d.getChildCount(); i++) { View c = d.getChildAt(i); if (c != null && FLOATING_OVERLAY_TAG.equals(c.getTag())) return c; } return null; }
    private static Window resolveWindow(InputMethodService s) { Dialog d = s != null ? s.getWindow() : null; return d != null ? d.getWindow() : null; }
    private static View resolveOverlayDecor() { return resolveDecorView(activeService.get(), overlayContainerRef.get()); }
    private static View resolveDecorView(InputMethodService s, View fb) { if (s != null) try { Window w = resolveWindow(s); if (w != null && w.getDecorView() != null) return w.getDecorView(); } catch (Throwable ignored) {} return fb != null ? fb.getRootView() : null; }
    private static void relayoutOverlay() { requestInsetsRelayout(activeService.get(), overlayContainerRef.get()); }
    private static void requestInsetsRelayout(InputMethodService s, View v) { try { if (v != null) { v.requestLayout(); if (v.getParent() instanceof View pv) pv.requestLayout(); } View d = resolveDecorView(s, v); if (d != null) d.requestLayout(); } catch (Throwable ignored) {} }
    private static void scheduleSlot(int sl, long delay, Runnable body) { cancelSlot(sl); Runnable t = () -> { PENDING_SLOTS[sl] = null; body.run(); }; PENDING_SLOTS[sl] = t; if (delay <= 0L) MAIN_HANDLER.post(t); else MAIN_HANDLER.postDelayed(t, delay); }
    private static void cancelSlot(int sl) { Runnable r = PENDING_SLOTS[sl]; PENDING_SLOTS[sl] = null; if (r != null) MAIN_HANDLER.removeCallbacks(r); }
    private static void cancelAllPendingRunnables() { for (int i = 0; i < PENDING_SLOTS.length; i++) cancelSlot(i); cancelPostLanguageSwitchPasses(); }
    private static void captureActiveService(Object r) { if (r instanceof InputMethodService ims) activeService = new WeakReference<>(ims); }
    private static void clearEditorTracking() { lastDictationCommittedInEditor = false; lastKnownSelStart = lastKnownSelEnd = -1; }
    private static void clearOverlayRefs() { overlayContainerRef = new WeakReference<>(null); toolbarViewRef = new WeakReference<>(null); radialWheelRef = new WeakReference<>(null); backspaceChipRef = new WeakReference<>(null); sendChipRef = new WeakReference<>(null); edgeHandleRef = new WeakReference<>(null); }
    private static boolean isShrunkOrbUnlocked() { return floatingModeActive && shrunkOrbMode && edgeDockedSide == EDGE_DOCK_NONE && !radialWheelOpen && !orbDragging; }
    private static boolean isIdleShrunkOrbActive() { return isShrunkOrbUnlocked() && activeVoiceStage == RamblerBorderWaveformRenderer.STAGE_IDLE; }
    private static boolean isDynamicWingMode(String m) { return RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_SMART.equals(m) || RamblerEnhancementsSettings.ORB_BACKSPACE_CHIP_AUTO.equals(m); }
    private static boolean isWingVisiblyActive(View w, int s) { return w != null && w.getVisibility() == View.VISIBLE && !WINGS[s].hiding; }
    private static Context resolveToolbarContext(Context fb) { RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); return tb != null ? tb.getContext() : fb; }
    private static void applyLanguageBadgeToViews(String b) { if (b == null || b.isEmpty()) return; RamblerFloatingVoiceToolbarView tb = toolbarViewRef.get(); if (tb != null) tb.setActiveLanguageBadge(b); OrbEdgeHandleView h = edgeHandleRef.get(); if (h != null) h.setActiveLanguageBadge(b); }
    private static int dpToPx(Context c, float dp) { return (c == null || c.getResources() == null) ? Math.round(dp * 2f) : Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, c.getResources().getDisplayMetrics())); }
    private static void runOnMain(Runnable a) { if (Looper.myLooper() == Looper.getMainLooper()) a.run(); else MAIN_HANDLER.post(a); }
    private static void logWarningSafely(String m, Throwable e) { RamblerWaveformPrimitives.logWarningSafely(TAG, m, e); }
    private static void fireTapHaptic(View v) { try { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); } catch (Throwable ignored) {} }

    private abstract static class BaseOverlayControlView extends View {
        protected final float density; protected final Paint shadowPaint = RamblerWaveformPrimitives.newFillPaint(), surfacePaint = RamblerWaveformPrimitives.newFillPaint(), borderPaint = RamblerWaveformPrimitives.newStrokePaint(0f);
        protected RamblerKeyboardThemeSampler.KeyboardPalette palette; protected boolean touchActive, pressed;
        BaseOverlayControlView(Context ctx, String desc) {
            super(ctx); density = RamblerWaveformPrimitives.densityOrDefault(ctx, 2f); palette = RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
            borderPaint.setStrokeWidth(dp(1f)); setClickable(true); setFocusable(true); setContentDescription(desc);
        }
        void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette n) { palette = n != null ? n : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null); invalidate(); }
        RamblerKeyboardThemeSampler.KeyboardPalette getKeyboardPaletteForTesting() { return palette; }
        boolean isTouchActive() { return touchActive; }
        protected float dp(float v) { return v * density; }
        protected RamblerKeyboardThemeSampler.KeyboardPalette resolvePalette() { return palette != null ? palette : RamblerKeyboardThemeSampler.fallbackPalette(getContext(), null); }
        void cancelInteractions() { touchActive = pressed = false; invalidate(); }
        @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); cancelInteractions(); }
        @Override public boolean performClick() { return super.performClick(); }
    }

    private abstract static class BaseSatelliteChipView extends BaseOverlayControlView {
        protected final Paint iconStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(); protected final Path iconPath = new Path();
        BaseSatelliteChipView(Context ctx, String desc) { super(ctx, desc); iconStrokePaint.setStrokeWidth(dp(1.5f)); }
        int getPreferredSizePx() { return Math.round(dp(BACKSPACE_CHIP_DIAMETER_DP + BACKSPACE_CHIP_SHADOW_PAD_DP * 2f)); }
        protected abstract void onChipDown(); protected void onChipOutsideSlop() {} protected abstract void onChipUp(boolean wasPressed); protected abstract void onChipCancel();
        @Override protected void onMeasure(int ws, int hs) { int sz = getPreferredSizePx(); setMeasuredDimension(resolveSize(sz, ws), resolveSize(sz, hs)); }
        @Override public boolean onTouchEvent(MotionEvent ev) {
            if (ev == null) return false;
            return switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> { touchActive = pressed = true; fireTapHaptic(this); onChipDown(); invalidate(); yield true; }
                case MotionEvent.ACTION_MOVE -> { if (!touchActive) yield false; float dx = ev.getX() - getWidth() * 0.5f, dy = ev.getY() - getHeight() * 0.5f, md = Math.max(dp(26f), getWidth() * 0.85f); if (dx * dx + dy * dy > md * md) { onChipOutsideSlop(); if (pressed) { pressed = false; invalidate(); } } yield true; }
                case MotionEvent.ACTION_UP -> { if (!touchActive) yield false; boolean wp = pressed; touchActive = pressed = false; invalidate(); onChipUp(wp); yield true; }
                case MotionEvent.ACTION_CANCEL -> { if (!touchActive) yield false; cancelInteractions(); onChipCancel(); yield true; }
                default -> touchActive;
            };
        }
        protected RamblerKeyboardThemeSampler.KeyboardPalette drawCircularBase(Canvas c, boolean accent) {
            int w = getWidth(), h = getHeight(); if (w <= 4 || h <= 4) return null;
            float cx = w * 0.5f, cy = h * 0.5f, r = Math.min(dp(BACKSPACE_CHIP_DIAMETER_DP * 0.5f), Math.min(w, h) * 0.5f - dp(1.5f)); if (r <= 2f) return null;
            RamblerKeyboardThemeSampler.KeyboardPalette p = resolvePalette(); shadowPaint.setColor(p.dark ? 0x52000000 : 0x24000000); c.drawCircle(cx, cy + dp(1.6f), r + dp(0.6f), shadowPaint);
            surfacePaint.setColor(accent ? (pressed ? RamblerWaveformPrimitives.blendColor(p.accent, p.surface, 0.20f) : p.accent) : (pressed ? RamblerWaveformPrimitives.blendColor(p.surface, p.accent, 0.24f) : p.surface));
            c.drawCircle(cx, cy, r, surfacePaint); borderPaint.setColor(p.border); c.drawCircle(cx, cy, r, borderPaint); return p;
        }
    }

    static final class OrbBackspaceChipView extends BaseSatelliteChipView {
        interface Listener { void onDeleteOne(); void onInteractionStart(); void onInteractionEnd(); }
        private final Handler handler = new Handler(Looper.getMainLooper()); private Listener listener; private boolean didRepeat;
        private final Runnable repeatRunnable = new Runnable() { @Override public void run() { if (!touchActive || !pressed) return; didRepeat = true; if (listener != null) listener.onDeleteOne(); handler.postDelayed(this, BACKSPACE_CHIP_REPEAT_INTERVAL_MS); } };
        OrbBackspaceChipView(Context c) { super(c, "Delete character"); }
        void setListener(Listener l) { listener = l; }
        @Override void cancelInteractions() { handler.removeCallbacks(repeatRunnable); didRepeat = false; super.cancelInteractions(); }
        @Override protected void onChipDown() { handler.removeCallbacks(repeatRunnable); didRepeat = false; if (listener != null) listener.onInteractionStart(); handler.postDelayed(repeatRunnable, BACKSPACE_CHIP_INITIAL_DELAY_MS); }
        @Override protected void onChipOutsideSlop() { handler.removeCallbacks(repeatRunnable); }
        @Override protected void onChipUp(boolean wp) { handler.removeCallbacks(repeatRunnable); boolean tap = wp && !didRepeat; didRepeat = false; if (tap) { performClick(); if (listener != null) listener.onDeleteOne(); } if (listener != null) listener.onInteractionEnd(); }
        @Override protected void onChipCancel() { if (listener != null) listener.onInteractionEnd(); }
        @Override protected void onDraw(Canvas c) { super.onDraw(c); RamblerKeyboardThemeSampler.KeyboardPalette p = drawCircularBase(c, false); if (p != null) RamblerWaveformPrimitives.drawBackspaceIcon(c, getWidth() * 0.5f, getHeight() * 0.5f, dp(7.6f), dp(1.5f), 0.62f, 0.25f, p.foreground, iconStrokePaint, iconPath); }
    }

    static final class OrbSendChipView extends BaseSatelliteChipView {
        interface Listener { void onInteractionStart(); void onInteractionCancelled(); void onSendTapped(); }
        private Listener listener; private int currentImeAction = EditorInfo.IME_ACTION_NONE;
        OrbSendChipView(Context c) { super(c, "Enter"); }
        void setListener(Listener l) { listener = l; }
        void setCurrentImeAction(int a) { if (currentImeAction != a) { currentImeAction = a; invalidate(); } }
        int getCurrentImeActionForTesting() { return currentImeAction; }
        @Override protected void onChipDown() { if (listener != null) listener.onInteractionStart(); }
        @Override protected void onChipUp(boolean wp) { if (wp) { performClick(); if (listener != null) listener.onSendTapped(); } else if (listener != null) listener.onInteractionCancelled(); }
        @Override protected void onChipCancel() { if (listener != null) listener.onInteractionCancelled(); }
        @Override protected void onDraw(Canvas c) { super.onDraw(c); RamblerKeyboardThemeSampler.KeyboardPalette p = drawCircularBase(c, true); if (p != null) RamblerWaveformPrimitives.drawEnterOrSearchIcon(c, getWidth() * 0.5f, getHeight() * 0.5f, dp(7.2f), dp(1.65f), currentImeAction == EditorInfo.IME_ACTION_SEARCH, p.onAccent, iconStrokePaint, iconPath); }
    }

    private static OrbEdgeHandleView createEdgeHandle(final Context uiCtx, RamblerKeyboardThemeSampler.KeyboardPalette pal) {
        final OrbEdgeHandleView h = new OrbEdgeHandleView(uiCtx); h.applyKeyboardPalette(pal); h.setVisibility(View.GONE);
        h.setListener(new OrbEdgeHandleView.Listener() {
            @Override public void onInteractionStart() { wakeOrbFromIdleDimOnMain(h.getContext()); }
            @Override public void onUndockRequested(int cy) { undockFromEdgeOnMain(h.getContext(), cy); }
            @Override public void onVerticalRepositioned(int topPx, int cy) {
                RectF safe = computeSafeBounds(h.getContext(), resolveOverlayDecor());
                int ct = clampMarginToSafe(topPx, safe.top, safe.bottom, h.getPreferredHeightPx()); FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(h);
                lp.topMargin = ct; h.setLayoutParams(lp); h.setTranslationY(0f);
                if (safe.height() > 1f) edgeDockedCenterYFrac = RamblerWaveformPrimitives.clamp((ct + h.getPreferredHeightPx() * 0.5f - safe.top) / safe.height(), 0f, 1f);
                h.refreshSystemGestureExclusion(); wakeOrbFromIdleDimOnMain(h.getContext()); relayoutOverlay();
            }
            @Override public void onInteractionCancelled() { scheduleIdleDimIfEligible(h.getContext()); }
        });
        return h;
    }

    static final class OrbEdgeHandleView extends BaseOverlayControlView {
        static final float HANDLE_TOUCH_WIDTH_DP = 28f, HANDLE_TOUCH_HEIGHT_DP = 76f, HANDLE_VISUAL_WIDTH_DP = 14f, HANDLE_VISUAL_HEIGHT_DP = 62f;
        private static final float INWARD_SWIPE_DP = 18f;
        interface Listener { void onInteractionStart(); void onUndockRequested(int centerYPx); void onVerticalRepositioned(int finalTopPx, int centerYPx); void onInteractionCancelled(); }
        private final int touchSlop;
        private final Paint accentPaint = RamblerWaveformPrimitives.newFillPaint(), chevronPaint = RamblerWaveformPrimitives.newRoundStrokePaint();
        private final Path pillPath = new Path(), chevronPath = new Path();
        private final RectF pillRect = new RectF(), dragBounds = new RectF();
        private final Rect exclusionRect = new Rect(); private final List<Rect> exclusionList = Collections.singletonList(exclusionRect);
        private final float[] cornerRadii = new float[8];
        private String activeLanguageBadge = "EN"; private int side = EDGE_DOCK_RIGHT, startTopMargin;
        private Listener listener; private boolean draggingVertically, swipedInward; private float downRawX, downRawY;

        OrbEdgeHandleView(Context c) {
            super(c, "Rambler docked handle. Tap or swipe in to open."); int slop = Math.round(8f * density);
            if (c != null) try { slop = ViewConfiguration.get(c).getScaledTouchSlop(); } catch (Throwable ignored) {}
            touchSlop = Math.max(4, slop); chevronPaint.setStrokeWidth(dp(1.45f));
        }
        void setListener(Listener l) { listener = l; }
        void setSide(int s) { int n = s == EDGE_DOCK_LEFT ? EDGE_DOCK_LEFT : EDGE_DOCK_RIGHT; if (side != n) { side = n; invalidate(); } }
        int getSide() { return side; }
        void setActiveLanguageBadge(String b) { String n = b == null ? "EN" : b.trim(); if (!n.equals(activeLanguageBadge)) { activeLanguageBadge = n; invalidate(); } }
        void setDragBounds(RectF b) { if (b != null) dragBounds.set(b); else dragBounds.setEmpty(); }
        int getPreferredWidthPx() { return Math.round(dp(HANDLE_TOUCH_WIDTH_DP)); }
        int getPreferredHeightPx() { return Math.round(dp(HANDLE_TOUCH_HEIGHT_DP)); }
        @Override void cancelInteractions() { draggingVertically = swipedInward = false; setTranslationY(0f); super.cancelInteractions(); }
        void refreshSystemGestureExclusion() { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { int w = viewDim(getWidth(), getPreferredWidthPx()), h = viewDim(getHeight(), getPreferredHeightPx()); if (getVisibility() == View.VISIBLE && w > 0 && h > 0) { exclusionRect.set(0, 0, w, h); Api29GestureExclusionHelper.setExclusionRects(this, exclusionList); } else Api29GestureExclusionHelper.clearExclusion(this); } }
        void clearSystemGestureExclusion() { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) Api29GestureExclusionHelper.clearExclusion(this); }
        @Override protected void onMeasure(int ws, int hs) { setMeasuredDimension(resolveSize(getPreferredWidthPx(), ws), resolveSize(getPreferredHeightPx(), hs)); }
        @Override protected void onLayout(boolean ch, int l, int t, int r, int b) { super.onLayout(ch, l, t, r, b); if (getVisibility() == View.VISIBLE) refreshSystemGestureExclusion(); }
        @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); clearSystemGestureExclusion(); }
        @Override public boolean onTouchEvent(MotionEvent ev) {
            if (ev == null) return false;
            return switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> { touchActive = pressed = true; draggingVertically = swipedInward = false; downRawX = ev.getRawX(); downRawY = ev.getRawY(); startTopMargin = getLayoutParams() instanceof ViewGroup.MarginLayoutParams m ? m.topMargin : getTop(); if (listener != null) listener.onInteractionStart(); invalidate(); yield true; }
                case MotionEvent.ACTION_MOVE -> {
                    if (!touchActive) yield false; float dx = ev.getRawX() - downRawX, dy = ev.getRawY() - downRawY, inPx = dp(INWARD_SWIPE_DP);
                    if (!draggingVertically && ((side == EDGE_DOCK_LEFT && dx >= inPx) || (side == EDGE_DOCK_RIGHT && dx <= -inPx)) && Math.abs(dx) >= Math.abs(dy) * 1.15f) {
                        touchActive = pressed = false; swipedInward = true; setTranslationY(0f); invalidate(); fireTapHaptic(this); if (listener != null) listener.onUndockRequested(startTopMargin + getPreferredHeightPx() / 2); yield true;
                    }
                    if (!draggingVertically && Math.abs(dy) >= touchSlop && Math.abs(dy) > Math.abs(dx)) draggingVertically = true;
                    if (draggingVertically) { int effH = viewDim(getHeight(), getPreferredHeightPx()); float tt = startTopMargin + dy; if (!dragBounds.isEmpty()) tt = RamblerWaveformPrimitives.clamp(tt, dragBounds.top, Math.max(dragBounds.top, dragBounds.bottom - effH)); setTranslationY(tt - startTopMargin); }
                    yield true;
                }
                case MotionEvent.ACTION_UP -> {
                    if (!touchActive) yield false; boolean wd = draggingVertically, ws = swipedInward; int ft = Math.round(startTopMargin + getTranslationY());
                    touchActive = pressed = draggingVertically = swipedInward = false; invalidate();
                    if (wd) { if (listener != null) listener.onVerticalRepositioned(ft, ft + getPreferredHeightPx() / 2); }
                    else if (!ws) { performClick(); fireTapHaptic(this); if (listener != null) listener.onUndockRequested(startTopMargin + getPreferredHeightPx() / 2); }
                    yield true;
                }
                case MotionEvent.ACTION_CANCEL -> { if (!touchActive) yield false; cancelInteractions(); if (listener != null) listener.onInteractionCancelled(); yield true; }
                default -> touchActive;
            };
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); int w = getWidth(), h = getHeight(); if (w <= 4 || h <= 4) return; RamblerKeyboardThemeSampler.KeyboardPalette p = resolvePalette(); boolean isLeft = side == EDGE_DOCK_LEFT;
            float vw = Math.min(dp(HANDLE_VISUAL_WIDTH_DP), w - dp(2f)), vh = Math.min(dp(HANDLE_VISUAL_HEIGHT_DP), h - dp(4f)), top = (h - vh) * 0.5f, bot = top + vh, left = isLeft ? 0f : (w - vw), right = left + vw, rad = dp(11f);
            cornerRadii[0] = cornerRadii[1] = cornerRadii[6] = cornerRadii[7] = isLeft ? 0f : rad; cornerRadii[2] = cornerRadii[3] = cornerRadii[4] = cornerRadii[5] = isLeft ? rad : 0f;
            pillRect.set(left + (isLeft ? 0f : -dp(1.2f)), top + dp(1.2f), right + (isLeft ? dp(1.2f) : 0f), bot + dp(1.6f));
            pillPath.reset(); pillPath.addRoundRect(pillRect, cornerRadii, Path.Direction.CW); shadowPaint.setColor(p.dark ? 0x55000000 : 0x26000000); c.drawPath(pillPath, shadowPaint);
            pillRect.set(left, top, right, bot); pillPath.reset(); pillPath.addRoundRect(pillRect, cornerRadii, Path.Direction.CW);
            surfacePaint.setColor(RamblerWaveformPrimitives.withAlpha(pressed ? RamblerWaveformPrimitives.blendColor(p.surface, p.accent, 0.24f) : p.surface, 0xE6)); c.drawPath(pillPath, surfacePaint);
            borderPaint.setColor(p.border); c.drawPath(pillPath, borderPaint);
            int modeTint = RamblerFloatingVoiceToolbarView.resolveLanguageModeTint(activeLanguageBadge); accentPaint.setColor(modeTint != 0 ? modeTint : p.accent);
            float bw = dp(3f), bh = vh * 0.44f, bcx = isLeft ? (left + vw * 0.36f) : (right - vw * 0.36f), bcy = (top + bot) * 0.5f;
            c.drawRoundRect(bcx - bw * 0.5f, bcy - bh * 0.5f, bcx + bw * 0.5f, bcy + bh * 0.5f, bw * 0.5f, bw * 0.5f, accentPaint);
            chevronPaint.setColor(RamblerWaveformPrimitives.withAlpha(p.foreground, 0xAA));
            float ccx = isLeft ? (left + vw * 0.72f) : (right - vw * 0.72f), chh = dp(4.2f), chw = dp(2.2f), dir = isLeft ? 1f : -1f;
            chevronPath.reset(); chevronPath.moveTo(ccx - dir * chw, bcy - chh); chevronPath.lineTo(ccx + dir * chw, bcy); chevronPath.lineTo(ccx - dir * chw, bcy + chh); c.drawPath(chevronPath, chevronPaint);
        }
    }

    public static void dismissHexInlineMenuIfOpen() { HexInlineMenuView.dismiss(); }
    public static void setExternalSpeechLevel(int level0to100) { onVoiceSpeechLevel(level0to100); }

    @TargetApi(Build.VERSION_CODES.Q)
    private static final class Api29GestureExclusionHelper {
        private Api29GestureExclusionHelper() {}
        static void setExclusionRects(View v, List<Rect> r) { if (v != null && r != null) try { v.setSystemGestureExclusionRects(r); } catch (Throwable ignored) {} }
        static void clearExclusion(View v) { if (v != null) try { v.setSystemGestureExclusionRects(Collections.emptyList()); } catch (Throwable ignored) {} }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30InsetsHelper {
        private Api30InsetsHelper() {}
        static void readSystemAndCutoutInsets(WindowInsets wi, int[] out4) { android.graphics.Insets sys = wi.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()); out4[0] = sys.left; out4[1] = sys.top; out4[2] = sys.right; out4[3] = sys.bottom; }
    }
}
