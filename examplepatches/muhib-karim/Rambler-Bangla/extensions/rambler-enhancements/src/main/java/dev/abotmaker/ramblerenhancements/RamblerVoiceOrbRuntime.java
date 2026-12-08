package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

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
    private static final float TOUCHABLE_PADDING_DP = 4f;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Rect LAST_TOUCHABLE_BOUNDS = new Rect();

    private static WeakReference<InputMethodService> activeService =
            new WeakReference<InputMethodService>(null);
    private static volatile boolean floatingModeActive = false;
    private static volatile boolean shrunkOrbMode = false;
    private static volatile boolean radialWheelOpen = false;
    private static volatile int activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
    private static volatile int latestSpeechLevel = 0;

    private static WeakReference<View> hiddenGboardInputView = new WeakReference<View>(null);
    private static WeakReference<FrameLayout> overlayContainerRef =
            new WeakReference<FrameLayout>(null);
    private static WeakReference<RamblerFloatingVoiceToolbarView> toolbarViewRef =
            new WeakReference<RamblerFloatingVoiceToolbarView>(null);
    private static WeakReference<RamblerRadialWheelView> radialWheelRef =
            new WeakReference<RamblerRadialWheelView>(null);
    private static WeakReference<TextView> hintPillRef = new WeakReference<TextView>(null);
    private static WeakReference<View> observedDecorRef = new WeakReference<View>(null);
    private static View.OnLayoutChangeListener decorLayoutListener;

    private static Runnable pendingAutoStartRunnable;
    private static Runnable pendingHintDismissRunnable;
    private static Runnable pendingPostStartInputRunnable;
    private static Runnable pendingPostConfigRunnable;

    private RamblerVoiceOrbRuntime() {
    }

    /** Clears all static runtime state between unit tests. */
    public static void resetForTesting() {
        cancelPendingAutoStart();
        cancelHintDismiss();
        cancelPostStartInputPass();
        cancelPostConfigRefresh();
        detachDecorLayoutListener();
        activeService = new WeakReference<InputMethodService>(null);
        floatingModeActive = false;
        shrunkOrbMode = false;
        radialWheelOpen = false;
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
        latestSpeechLevel = 0;
        hiddenGboardInputView = new WeakReference<View>(null);
        overlayContainerRef = new WeakReference<FrameLayout>(null);
        toolbarViewRef = new WeakReference<RamblerFloatingVoiceToolbarView>(null);
        radialWheelRef = new WeakReference<RamblerRadialWheelView>(null);
        hintPillRef = new WeakReference<TextView>(null);
        LAST_TOUCHABLE_BOUNDS.setEmpty();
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

    static Rect getLastTouchableBoundsForTesting() {
        return new Rect(LAST_TOUCHABLE_BOUNDS);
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
            if (receiver instanceof InputMethodService ims) {
                activeService = new WeakReference<InputMethodService>(ims);
            }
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

    /** Stops animations, closes any open radial wheel, and resets dictation border when input ends. */
    public static void onInputViewFinished() {
        try {
            cancelPendingAutoStart();
            cancelHintDismiss();
            activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
            latestSpeechLevel = 0;
            radialWheelOpen = false;
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    dismissHintPillOnMain();
                    RamblerRadialWheelView wheel = radialWheelRef.get();
                    if (wheel != null) {
                        wheel.cancelAndDismiss();
                    }
                    RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                    if (toolbar != null) {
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
            cancelPendingAutoStart();
            cancelHintDismiss();
            cancelPostStartInputPass();
            cancelPostConfigRefresh();
            activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
            latestSpeechLevel = 0;
            radialWheelOpen = false;
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    dismissHintPillOnMain();
                    RamblerRadialWheelView wheel = radialWheelRef.get();
                    if (wheel != null) {
                        wheel.cancelAndDismiss();
                    }
                    RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                    if (toolbar != null) {
                        toolbar.cancelTransientInteractions();
                        toolbar.resetVoiceBorder();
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
            if (overlay == null
                    || overlay.getVisibility() != View.VISIBLE
                    || toolbar == null
                    || toolbar.getVisibility() != View.VISIBLE) {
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
            outInsets.contentTopInsets = decorHeight;
            outInsets.visibleTopInsets = decorHeight;
            outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;

            if (radialWheelOpen) {
                LAST_TOUCHABLE_BOUNDS.set(0, 0, decorWidth, decorHeight);
                if (outInsets.touchableRegion != null) {
                    outInsets.touchableRegion.set(0, 0, decorWidth, decorHeight);
                }
                return;
            }

            Context ctx = toolbar.getContext();
            int padPx = dpToPx(ctx, TOUCHABLE_PADDING_DP);
            Rect widgetRect = computeWidgetBoundsInDecor(overlay, toolbar);
            int left = Math.max(0, widgetRect.left - padPx);
            int top = Math.max(0, widgetRect.top - padPx);
            int right = Math.min(decorWidth, widgetRect.right + padPx);
            int bottom = Math.min(decorHeight, widgetRect.bottom + padPx);

            TextView hint = hintPillRef.get();
            if (hint != null && hint.getVisibility() == View.VISIBLE) {
                Rect hintRect = computeChildBoundsInDecor(overlay, hint);
                if (!hintRect.isEmpty()) {
                    left = Math.min(left, Math.max(0, hintRect.left - padPx));
                    top = Math.min(top, Math.max(0, hintRect.top - padPx));
                    right = Math.max(right, Math.min(decorWidth, hintRect.right + padPx));
                    bottom = Math.max(bottom, Math.min(decorHeight, hintRect.bottom + padPx));
                }
            }

            if (right <= left || bottom <= top) {
                return;
            }
            LAST_TOUCHABLE_BOUNDS.set(left, top, right, bottom);
            if (outInsets.touchableRegion != null) {
                outInsets.touchableRegion.set(left, top, right, bottom);
            }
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
                    toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING);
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
                        toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_LISTENING);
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
                    toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_PROCESSING);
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
                    toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_IDLE);
                }
            }
        });
    }

    /** Voice lifecycle callback: dictation committed — fires celebratory 280ms border sweep! */
    public static void onDictationCommitted() {
        activeVoiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
        latestSpeechLevel = 0;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
                if (toolbar != null) {
                    toolbar.setVoiceStage(RamblerBorderWaveformRenderer.STAGE_IDLE);
                    toolbar.triggerCommitSweep();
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

            // Ensure Gboard's native collapsed voice widget mode & RAMBLER accessory mode are off.
            RamblerVoiceOrbLanguageBridge.exitNativeVoiceToolbar(uiCtx);
            endNativeRamblerAccessoryModeIfNeeded(uiCtx);

            // Hide Gboard's primary InputView while keeping it attached so Lflz/Lflb stay alive.
            hidePrimaryInputViews(window);

            // Remove any stale overlay with the same tag.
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
            toolbar.setMode(shrunk, vertical);
            toolbar.setVoiceStage(activeVoiceStage);
            toolbar.setSpeechLevel(latestSpeechLevel);
            toolbar.setCurrentImeAction(resolveImeAction(currentInfo));
            syncActiveLanguageBadge(uiCtx, toolbar);

            final RamblerRadialWheelView wheel = new RamblerRadialWheelView(uiCtx);
            wheel.setListener(new RamblerRadialWheelView.Listener() {
                @Override
                public void onSectorCommitted(RamblerRadialWheelView.Sector sector) {
                    radialWheelOpen = false;
                    if (sector != null) {
                        handleWheelSectorCommittedOnMain(toolbar.getContext(), sector);
                    }
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                }

                @Override
                public void onWheelCancelled() {
                    radialWheelOpen = false;
                    requestInsetsRelayout(activeService.get(), overlayContainerRef.get());
                }
            });

            toolbar.setListener(createToolbarListener(toolbar, wheel));

            RectF safe = computeSafeBounds(uiCtx, decorView);
            toolbar.setDragBounds(safe);
            int[] prefSize = new int[2];
            toolbar.computePreferredSizePx(prefSize);
            int[] pos = computeInitialWidgetMargins(uiCtx, shrunk, prefSize[0], prefSize[1], safe);

            FrameLayout.LayoutParams widgetLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            // Explicit LEFT (not START) so absolute pixel leftMargin aligns with touchableRegion in RTL locales!
            widgetLp.gravity = Gravity.TOP | Gravity.LEFT;
            widgetLp.leftMargin = pos[0];
            widgetLp.topMargin = pos[1];
            overlay.addView(toolbar, widgetLp);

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

            floatingModeActive = true;
            shrunkOrbMode = shrunk;
            radialWheelOpen = false;

            attachDecorLayoutListener(decorView);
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

            hidePrimaryInputViews(window);

            overlay.setVisibility(View.VISIBLE);
            toolbar.setVisibility(View.VISIBLE);
            toolbar.refreshTheme();
            toolbar.setCurrentImeAction(resolveImeAction(info));
            syncActiveLanguageBadge(uiCtx, toolbar);

            if (decor != null) {
                RectF safe = computeSafeBounds(uiCtx, decor);
                toolbar.setDragBounds(safe);
                applySavedPositionToWidget(uiCtx, toolbar, safe);
            }
            requestInsetsRelayout(service, overlay);
        } catch (Throwable err) {
            logWarningSafely("resumeFloatingOverlay failed", err);
        }
    }

    private static void exitFloatingModeOnMain() {
        try {
            cancelPendingAutoStart();
            cancelHintDismiss();
            cancelPostStartInputPass();
            cancelPostConfigRefresh();
            detachDecorLayoutListener();

            floatingModeActive = false;
            radialWheelOpen = false;
            LAST_TOUCHABLE_BOUNDS.setEmpty();

            dismissHintPillOnMain();

            RamblerRadialWheelView wheel = radialWheelRef.get();
            if (wheel != null) {
                wheel.cancelAndDismiss();
            }
            RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
            if (toolbar != null) {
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

            View hidden = hiddenGboardInputView.get();
            if (hidden != null) {
                hidden.setVisibility(View.VISIBLE);
            }
            hiddenGboardInputView = new WeakReference<View>(null);

            InputMethodService service = activeService.get();
            requestInsetsRelayout(service, hidden);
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
                triggerDictationToggle(toolbar.getContext());
            }

            @Override
            public void onBackspaceDeleteOne() {
                deleteOneCharacter(activeService.get());
            }

            @Override
            public void onEnterClicked() {
                performEnterOrEditorAction(activeService.get());
            }

            @Override
            public void onFullKeyboardClicked() {
                exitFloatingMode();
            }

            @Override
            public void onLanguageCycleClicked() {
                Context ctx = toolbar.getContext();
                RamblerVoiceOrbLanguageBridge.LanguageOption next =
                        RamblerVoiceOrbLanguageBridge.cycleNextLanguage(ctx);
                if (next != null && !next.badge.isEmpty()) {
                    toolbar.setActiveLanguageBadge(next.badge);
                } else {
                    syncActiveLanguageBadge(ctx, toolbar);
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
            public boolean onOpenRadialWheel(
                    int mode,
                    float anchorOverlayX,
                    float anchorOverlayY,
                    float pointerOverlayX,
                    float pointerOverlayY) {
                dismissHintPillOnMain();
                Context ctx = toolbar.getContext();
                List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs =
                        RamblerVoiceOrbLanguageBridge.getEnabledLanguages(ctx);
                if (mode == RamblerRadialWheelView.MODE_LANGUAGES_ONLY && langs.isEmpty()) {
                    return false;
                }
                View decor = resolveDecorView(activeService.get(), overlayContainerRef.get());
                RectF safe = computeSafeBounds(ctx, decor);
                boolean opened = wheel.open(
                        mode, langs, anchorOverlayX, anchorOverlayY,
                        pointerOverlayX, pointerOverlayY, safe);
                if (!opened) {
                    return false;
                }
                radialWheelOpen = true;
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
                dismissHintPillOnMain();
                View decor = resolveDecorView(activeService.get(), overlayContainerRef.get());
                if (decor != null) {
                    toolbar.setDragBounds(computeSafeBounds(toolbar.getContext(), decor));
                }
            }

            @Override
            public void onDragFinished(int finalLeftPx, int finalTopPx, boolean isShrunkOrb) {
                commitDraggedPositionOnMain(
                        toolbar.getContext(), toolbar, finalLeftPx, finalTopPx, isShrunkOrb);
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
        } else if (sector.type == RamblerRadialWheelView.TYPE_FULL_KEYBOARD) {
            exitFloatingModeOnMain();
        } else if (sector.type == RamblerRadialWheelView.TYPE_LANGUAGE
                && sector.languageOption != null) {
            if (RamblerVoiceOrbLanguageBridge.switchTo(uiCtx, sector.languageOption)) {
                if (toolbar != null) {
                    toolbar.setActiveLanguageBadge(sector.languageOption.badge);
                }
            } else if (toolbar != null) {
                syncActiveLanguageBadge(uiCtx, toolbar);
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

        maybeShowFirstTimeOrbHintOnMain(uiCtx, orbLeft, orbTop, orbPref[0], orbPref[1], safe);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void expandFromOrbOnMain(
            Context uiCtx, RamblerFloatingVoiceToolbarView toolbar) {
        if (toolbar == null || !toolbar.isShrunk()) {
            return;
        }
        dismissHintPillOnMain();
        View decor = resolveDecorView(activeService.get(), toolbar);
        RectF safe = computeSafeBounds(uiCtx, decor);

        boolean vertical = RamblerEnhancementsSettings.FLOATING_ORIENTATION_VERTICAL.equals(
                RamblerEnhancementsSettings.readFloatingToolbarOrientation(uiCtx));
        RamblerEnhancementsSettings.writeFloatingToolbarShrunk(uiCtx, false);
        shrunkOrbMode = false;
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

        FrameLayout.LayoutParams lp = ensureWidgetLayoutParams(toolbar);
        lp.leftMargin = clampedLeft;
        lp.topMargin = clampedTop;
        toolbar.setLayoutParams(lp);
        toolbar.setTranslationX(0f);
        toolbar.setTranslationY(0f);
        toolbar.setDragBounds(safe);

        persistWidgetFraction(uiCtx, clampedLeft, clampedTop, w, h, safe, isShrunkOrb);
        requestInsetsRelayout(activeService.get(), toolbar);
    }

    private static void repositionForConfigurationChangeOnMain(
            InputMethodService service, Boolean forcedDarkMode) {
        if (!floatingModeActive) {
            return;
        }
        dismissHintPillOnMain();
        RamblerRadialWheelView wheel = radialWheelRef.get();
        if (wheel != null && wheel.isWheelOpen()) {
            wheel.cancelAndDismiss();
        }
        radialWheelOpen = false;
        RamblerFloatingVoiceToolbarView toolbar = toolbarViewRef.get();
        FrameLayout overlay = overlayContainerRef.get();
        if (toolbar == null || overlay == null) {
            return;
        }
        View decor = resolveDecorView(service, overlay);
        Context uiCtx = resolveUiContext(decor, service, toolbar.getContext());
        toolbar.cancelTransientInteractions();
        toolbar.refreshTheme(forcedDarkMode);
        if (wheel != null) {
            wheel.refreshTheme(forcedDarkMode);
        }
        if (decor != null) {
            RectF safe = computeSafeBounds(uiCtx, decor);
            toolbar.setDragBounds(safe);
            applySavedPositionToWidget(uiCtx, toolbar, safe);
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
                    hidePrimaryInputViews(window);
                }
                FrameLayout overlay = overlayContainerRef.get();
                if (overlay != null && overlay.getParent() != null) {
                    overlay.setVisibility(View.VISIBLE);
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

    private static void hidePrimaryInputViews(Window window) {
        if (window == null) {
            return;
        }
        View areaView = window.findViewById(android.R.id.inputArea);
        if (!(areaView instanceof ViewGroup inputArea)) {
            return;
        }
        int count = inputArea.getChildCount();
        View latestHidden = null;
        for (int i = 0; i < count; i++) {
            View child = inputArea.getChildAt(i);
            if (child == null || FLOATING_OVERLAY_TAG.equals(child.getTag())) {
                continue;
            }
            if (child.getVisibility() != View.GONE) {
                child.setVisibility(View.GONE);
                latestHidden = child;
            } else if (latestHidden == null) {
                latestHidden = child;
            }
        }
        if (latestHidden != null) {
            hiddenGboardInputView = new WeakReference<View>(latestHidden);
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

        boolean dark = isDarkMode(uiCtx);
        TextView hint = new TextView(uiCtx);
        hint.setText("Hold orb for languages & expand");
        hint.setTextColor(dark ? 0xFFF1F3F6 : 0xFF1A1D24);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        hint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        int hPad = dpToPx(uiCtx, 12f);
        int vPad = dpToPx(uiCtx, 7f);
        hint.setPadding(hPad, vPad, hPad, vPad);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0xEE1E2025 : 0xF5FFFFFF);
        bg.setCornerRadius(dpToPx(uiCtx, 16f));
        bg.setStroke(dpToPx(uiCtx, 1f), dark ? 0x38FFFFFF : 0x24000000);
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
        int hintLeft;
        if (orbCenterX <= safe.centerX()) {
            hintLeft = orbLeft + orbW + gap;
        } else {
            hintLeft = orbLeft - gap - hintW;
        }
        hintLeft = clampInt(
                hintLeft,
                Math.round(safe.left),
                Math.max(Math.round(safe.left), Math.round(safe.right) - hintW));
        int hintTop = clampInt(
                Math.round(orbTop + (orbH - hintH) * 0.5f),
                Math.round(safe.top),
                Math.max(Math.round(safe.top), Math.round(safe.bottom) - hintH));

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

    // ---- Dictation, InputConnection, & Native Mode Bridge Helpers ----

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
            } else {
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
            Context ctx, RamblerFloatingVoiceToolbarView toolbar) {
        if (toolbar == null) {
            return;
        }
        RamblerVoiceOrbLanguageBridge.LanguageOption active =
                RamblerVoiceOrbLanguageBridge.getActiveLanguage(ctx);
        if (active != null && !active.badge.isEmpty()) {
            toolbar.setActiveLanguageBadge(active.badge);
            return;
        }
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> enabled =
                RamblerVoiceOrbLanguageBridge.getEnabledLanguages(ctx);
        if (!enabled.isEmpty() && !enabled.get(0).badge.isEmpty()) {
            toolbar.setActiveLanguageBadge(enabled.get(0).badge);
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

    private static Rect computeWidgetBoundsInDecor(
            FrameLayout overlay, RamblerFloatingVoiceToolbarView toolbar) {
        int[] pref = new int[2];
        toolbar.computePreferredSizePx(pref);
        boolean layoutPending = toolbar.isLayoutRequested();
        int w = (!layoutPending && toolbar.getWidth() > 0) ? toolbar.getWidth() : pref[0];
        int h = (!layoutPending && toolbar.getHeight() > 0) ? toolbar.getHeight() : pref[1];

        int tx = Math.round(toolbar.getTranslationX());
        int ty = Math.round(toolbar.getTranslationY());
        int baseLeft = overlay.getLeft();
        int baseTop = overlay.getTop();
        int childLeft;
        int childTop;
        ViewGroup.LayoutParams rawLp = toolbar.getLayoutParams();
        if (rawLp instanceof ViewGroup.MarginLayoutParams mlp) {
            childLeft = mlp.leftMargin;
            childTop = mlp.topMargin;
        } else {
            childLeft = toolbar.getLeft();
            childTop = toolbar.getTop();
        }
        int left = baseLeft + childLeft + tx;
        int top = baseTop + childTop + ty;
        return new Rect(left, top, left + w, top + h);
    }

    private static Rect computeChildBoundsInDecor(FrameLayout overlay, View child) {
        int w = child.getWidth() > 0 ? child.getWidth() : child.getMeasuredWidth();
        int h = child.getHeight() > 0 ? child.getHeight() : child.getMeasuredHeight();
        if (w <= 0 || h <= 0) {
            return new Rect();
        }
        int left = overlay.getLeft();
        int top = overlay.getTop();
        ViewGroup.LayoutParams rawLp = child.getLayoutParams();
        if (rawLp instanceof ViewGroup.MarginLayoutParams mlp
                && child.getLeft() == 0
                && child.getTop() == 0
                && (mlp.leftMargin != 0 || mlp.topMargin != 0)) {
            left += mlp.leftMargin;
            top += mlp.topMargin;
        } else {
            left += child.getLeft();
            top += child.getTop();
        }
        return new Rect(left, top, left + w, top + h);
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
