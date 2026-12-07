package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;

/**
 * Runtime controller for the compact Rambler Voice Orb keyboard mode, IME insets coordination,
 * voice-level synchronization, and Classic 4-Dots toolbar panel compaction.
 */
public final class RamblerVoiceOrbRuntime {
    private static final String TAG = "RamblerVoiceOrb";
    public static final String ORB_BAR_TAG = "rambler_voice_orb_bar";
    public static final int LEGACY_CUSTOMIZE_BANNER_ID = 0x7f0b020a;

    private static final long AUTO_START_DELAY_MS = 80L;
    private static final long BACKSPACE_INITIAL_DELAY_MS = 380L;
    private static final long BACKSPACE_REPEAT_INTERVAL_MS = 55L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static WeakReference<InputMethodService> activeService =
            new WeakReference<InputMethodService>(null);
    private static volatile boolean orbModeActive = false;
    private static volatile boolean pickerExpanded = false;
    private static volatile int activeOrbState = RamblerVoiceOrbView.STATE_IDLE;
    private static volatile int latestSpeechLevel = 0;
    private static WeakReference<View> hiddenGboardInputView = new WeakReference<View>(null);
    private static WeakReference<View> orbBarContainer = new WeakReference<View>(null);
    private static WeakReference<RamblerVoiceOrbView> orbViewRef =
            new WeakReference<RamblerVoiceOrbView>(null);

    private static Runnable pendingAutoStartRunnable;
    private static Runnable pendingBackspaceRepeatRunnable;

    private RamblerVoiceOrbRuntime() {
    }

    /** Clears all static runtime state between unit tests. */
    public static void resetForTesting() {
        cancelPendingAutoStart();
        cancelBackspaceRepeat();
        activeService = new WeakReference<InputMethodService>(null);
        orbModeActive = false;
        pickerExpanded = false;
        activeOrbState = RamblerVoiceOrbView.STATE_IDLE;
        latestSpeechLevel = 0;
        hiddenGboardInputView = new WeakReference<View>(null);
        orbBarContainer = new WeakReference<View>(null);
        orbViewRef = new WeakReference<RamblerVoiceOrbView>(null);
    }

    public static boolean isOrbModeActive() {
        return orbModeActive;
    }

    public static boolean isPickerExpanded() {
        return pickerExpanded;
    }

    public static int getActiveOrbState() {
        return activeOrbState;
    }

    public static int getLatestSpeechLevel() {
        return latestSpeechLevel;
    }

    /** Returns the currently captured Gboard {@link InputMethodService}, or {@code null}. */
    public static InputMethodService getActiveInputMethodService() {
        return activeService.get();
    }

    static RamblerVoiceOrbView getOrbViewForTesting() {
        return orbViewRef.get();
    }

    static View getOrbBarContainerForTesting() {
        return orbBarContainer.get();
    }

    /**
     * Captures the live {@link InputMethodService} and enforces fail-safe keyboard restoration
     * whenever the user enters a password, PIN, OTP, numeric, phone, datetime, or incognito field.
     */
    public static void onInputViewStarted(Object receiver, EditorInfo info) {
        try {
            if (receiver instanceof InputMethodService ims) {
                activeService = new WeakReference<InputMethodService>(ims);
            }
            if (!orbModeActive) {
                return;
            }
            if (isSensitiveOrNumericEditor(info)) {
                exitOrbMode();
                return;
            }
            final Context ctx = receiver instanceof Context c ? c : activeService.get();
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    refreshOrbBarContent(ctx);
                }
            });
        } catch (Throwable err) {
            logWarningSafely("onInputViewStarted failed", err);
        }
    }

    /** Stops orb animations and collapses any open hold-swipe language picker when input ends. */
    public static void onInputViewFinished() {
        try {
            cancelPendingAutoStart();
            cancelBackspaceRepeat();
            activeOrbState = RamblerVoiceOrbView.STATE_IDLE;
            latestSpeechLevel = 0;
            pickerExpanded = false;
            runOnMain(new Runnable() {
                @Override
                public void run() {
                    RamblerVoiceOrbView orb = orbViewRef.get();
                    if (orb != null) {
                        orb.setOrbState(RamblerVoiceOrbView.STATE_IDLE);
                        orb.collapsePicker();
                    }
                }
            });
        } catch (Throwable err) {
            logWarningSafely("onInputViewFinished failed", err);
        }
    }

    /** Toggles between compact Voice Orb mode and Gboard's full keyboard. */
    public static void toggleOrbMode(Context context) {
        if (orbModeActive) {
            exitOrbMode();
        } else {
            enterOrbMode(context);
        }
    }

    /** Collapses Gboard's primary keyboard into the sleek compact Voice Orb bar. */
    public static void enterOrbMode(final Context context) {
        runOnMain(new Runnable() {
            @Override
            public void run() {
                enterOrbModeOnMain(context);
            }
        });
    }

    /** Hides the Voice Orb bar and restores Gboard's full keyboard view & insets. */
    public static void exitOrbMode() {
        runOnMain(new Runnable() {
            @Override
            public void run() {
                exitOrbModeOnMain();
            }
        });
    }

    private static final android.graphics.Rect LAST_TOUCHABLE_BOUNDS =
            new android.graphics.Rect();

    static android.graphics.Rect getLastTouchableBoundsForTesting() {
        return new android.graphics.Rect(LAST_TOUCHABLE_BOUNDS);
    }

    /**
     * Bytecode hook invoked at the end of {@code InputMethodService.onComputeInsets(Insets)}.
     * Keeps the entire screen above the compact Orb Bar visible and touchable while Orb Mode is
     * active; exits in a single volatile boolean check when inactive.
     */
    public static void adjustComputeInsets(
            Object service, InputMethodService.Insets outInsets) {
        if (!orbModeActive || outInsets == null) {
            return;
        }
        try {
            InputMethodService ims = service instanceof InputMethodService s
                    ? s
                    : activeService.get();
            View bar = orbBarContainer.get();
            if (bar == null || bar.getVisibility() != View.VISIBLE) {
                return;
            }
            View decorView = resolveDecorView(ims, bar);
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

            Context ctx = bar.getContext();
            int compactMinPx = dpToPx(ctx, RamblerVoiceOrbView.COMPACT_HEIGHT_DP);
            int expandedMinPx = dpToPx(ctx, RamblerVoiceOrbView.EXPANDED_HEIGHT_DP);
            int barHeight = bar.getHeight();
            if (barHeight <= 0) {
                barHeight = bar.getMeasuredHeight();
            }
            if (barHeight <= 0) {
                barHeight = pickerExpanded ? expandedMinPx : compactMinPx;
            }
            if (pickerExpanded && barHeight < expandedMinPx) {
                barHeight = expandedMinPx;
            }

            int[] loc = new int[2];
            bar.getLocationInWindow(loc);
            int barTopY;
            if (bar.getHeight() > 0 && loc[1] > 0 && loc[1] < decorHeight) {
                barTopY = loc[1];
                if (pickerExpanded && (decorHeight - barTopY) < expandedMinPx) {
                    barTopY = Math.max(0, decorHeight - expandedMinPx);
                }
            } else {
                barTopY = Math.max(0, decorHeight - barHeight);
            }
            barTopY = Math.max(0, Math.min(barTopY, decorHeight));

            outInsets.visibleTopInsets = barTopY;
            outInsets.contentTopInsets = barTopY;
            outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_REGION;
            LAST_TOUCHABLE_BOUNDS.set(0, barTopY, decorWidth, decorHeight);
            if (outInsets.touchableRegion != null) {
                outInsets.touchableRegion.set(0, barTopY, decorWidth, decorHeight);
            }
        } catch (Throwable err) {
            logWarningSafely("adjustComputeInsets failed safely", err);
        }
    }

    /** Voice lifecycle callback: Rambler started listening. */
    public static void onVoiceSessionStart() {
        activeOrbState = RamblerVoiceOrbView.STATE_LISTENING;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerVoiceOrbView orb = orbViewRef.get();
                if (orb != null) {
                    orb.setOrbState(RamblerVoiceOrbView.STATE_LISTENING);
                }
            }
        });
    }

    /** Voice lifecycle callback: live microphone speech amplitude (0..100). */
    public static void onVoiceSpeechLevel(int level) {
        final int clamped = Math.max(0, Math.min(100, level));
        latestSpeechLevel = clamped;
        final boolean promoteToListening = (activeOrbState == RamblerVoiceOrbView.STATE_IDLE && clamped > 0);
        if (promoteToListening) {
            activeOrbState = RamblerVoiceOrbView.STATE_LISTENING;
        }
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerVoiceOrbView orb = orbViewRef.get();
                if (orb != null) {
                    if (promoteToListening && orb.getOrbStateForTesting() == RamblerVoiceOrbView.STATE_IDLE) {
                        orb.setOrbState(RamblerVoiceOrbView.STATE_LISTENING);
                    }
                    orb.setSpeechLevel(clamped);
                }
            }
        });
    }

    /** Voice lifecycle callback: speech ended, Rambler is transcribing. */
    public static void onVoiceProcessing() {
        activeOrbState = RamblerVoiceOrbView.STATE_PROCESSING;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerVoiceOrbView orb = orbViewRef.get();
                if (orb != null) {
                    orb.setOrbState(RamblerVoiceOrbView.STATE_PROCESSING);
                }
            }
        });
    }

    /** Voice lifecycle callback: Rambler session ended or closed. */
    public static void onVoiceStop() {
        activeOrbState = RamblerVoiceOrbView.STATE_IDLE;
        latestSpeechLevel = 0;
        runOnMain(new Runnable() {
            @Override
            public void run() {
                RamblerVoiceOrbView orb = orbViewRef.get();
                if (orb != null) {
                    orb.setOrbState(RamblerVoiceOrbView.STATE_IDLE);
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

    // ---- Internal Main-Thread Transitions ----

    private static void enterOrbModeOnMain(Context context) {
        try {
            InputMethodService service = activeService.get();
            if (service == null) {
                return;
            }
            EditorInfo currentInfo = service.getCurrentInputEditorInfo();
            if (currentInfo != null && isSensitiveOrNumericEditor(currentInfo)) {
                return;
            }
            Context uiCtx = context != null ? context : service;
            Dialog dialog = service.getWindow();
            Window window = dialog != null ? dialog.getWindow() : null;
            View decorView = window != null ? window.getDecorView() : null;
            View areaView = window != null ? window.findViewById(android.R.id.inputArea) : null;
            if (!(areaView instanceof ViewGroup inputArea)) {
                return;
            }

            View primaryInputView = findPrimaryGboardInputView(inputArea);
            if (primaryInputView != null) {
                primaryInputView.setVisibility(View.GONE);
                hiddenGboardInputView = new WeakReference<View>(primaryInputView);
            }

            View existingBar = findOrbBar(inputArea);
            if (existingBar != null) {
                inputArea.removeView(existingBar);
            }

            FrameLayout bar = buildOrbBar(uiCtx, service);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.BOTTOM;
            inputArea.addView(bar, lp);
            bar.setVisibility(View.VISIBLE);
            orbBarContainer = new WeakReference<View>(bar);

            orbModeActive = true;
            pickerExpanded = false;

            inputArea.requestLayout();
            if (decorView != null) {
                decorView.requestLayout();
            }

            scheduleAutoStartIfEnabled(uiCtx);
        } catch (Throwable err) {
            logWarningSafely("enterOrbMode failed", err);
        }
    }

    private static void exitOrbModeOnMain() {
        try {
            cancelPendingAutoStart();
            cancelBackspaceRepeat();
            orbModeActive = false;
            pickerExpanded = false;

            RamblerVoiceOrbView orb = orbViewRef.get();
            if (orb != null) {
                orb.collapsePicker();
            }
            View bar = orbBarContainer.get();
            if (bar != null) {
                bar.setVisibility(View.GONE);
            }
            View hidden = hiddenGboardInputView.get();
            if (hidden != null) {
                hidden.setVisibility(View.VISIBLE);
            }

            InputMethodService service = activeService.get();
            requestInsetsRelayout(service, bar);
        } catch (Throwable err) {
            logWarningSafely("exitOrbMode failed", err);
        }
    }

    private static FrameLayout buildOrbBar(final Context ctx, final InputMethodService service) {
        final boolean dark = isDarkMode(ctx);
        final boolean amoled = dark && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(ctx);
        int surfaceColor = amoled ? 0xFF000000 : (dark ? 0xFF1A1C1E : 0xFFF3F5F9);
        int buttonBg = amoled ? 0xFF16181C : (dark ? 0xFF2B2E33 : 0xFFE3E7EE);
        int buttonFg = dark ? 0xFFE8EAED : 0xFF1F2329;

        FrameLayout container = new FrameLayout(ctx);
        container.setTag(ORB_BAR_TAG);
        container.setClipChildren(false);
        container.setClipToPadding(false);

        GradientDrawable surface = new GradientDrawable();
        surface.setColor(surfaceColor);
        float topRadius = dpToPx(ctx, 18f);
        surface.setCornerRadii(new float[] {
                topRadius, topRadius, topRadius, topRadius, 0f, 0f, 0f, 0f
        });
        surface.setStroke(dpToPx(ctx, 1f), dark ? 0x1FFFFFFF : 0x14000000);
        container.setBackground(surface);

        // Child 0: Full-width RamblerVoiceOrbView (bottom-center orb + top expandable picker strip)
        final RamblerVoiceOrbView orbView = new RamblerVoiceOrbView(ctx);
        orbView.setOrbState(activeOrbState);
        orbView.setSpeechLevel(latestSpeechLevel);
        syncOrbLanguages(ctx, orbView);
        orbView.setListener(new RamblerVoiceOrbView.Listener() {
            @Override
            public void onToggleDictation() {
                RamblerSpacebarTrigger.toggleRamblerDictation(ctx);
            }

            @Override
            public void onSelectLanguage(RamblerVoiceOrbLanguageBridge.LanguageOption option) {
                if (RamblerVoiceOrbLanguageBridge.switchTo(ctx, option)) {
                    orbView.setActiveBadge(option.badge);
                    syncOrbLanguages(ctx, orbView);
                }
            }

            @Override
            public void onLanguagePickerVisibilityChanged(boolean visible) {
                pickerExpanded = visible;
                requestInsetsRelayout(activeService.get(), orbBarContainer.get());
            }
        });
        FrameLayout.LayoutParams orbLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        orbLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        container.addView(orbView, orbLp);
        orbViewRef = new WeakReference<RamblerVoiceOrbView>(orbView);

        int barRowHeight = dpToPx(ctx, RamblerVoiceOrbView.COMPACT_HEIGHT_DP);
        int edgePad = dpToPx(ctx, 12f);
        int gap = dpToPx(ctx, 8f);

        // Child 1: Left compact action buttons (Expand Keyboard + Optional Native Voice Toolbar)
        LinearLayout leftRow = new LinearLayout(ctx);
        leftRow.setOrientation(LinearLayout.HORIZONTAL);
        leftRow.setGravity(Gravity.CENTER_VERTICAL);
        leftRow.setPadding(edgePad, 0, 0, 0);

        TextView expandBtn = createActionButton(
                ctx, "\u2328", "Expand full keyboard", buttonBg, buttonFg);
        expandBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exitOrbMode();
            }
        });
        leftRow.addView(expandBtn, createCircleButtonLp(ctx, 0));

        if (RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(ctx)) {
            TextView toolbarBtn = createActionButton(
                    ctx, "\u25EB", "Open native voice toolbar", buttonBg, buttonFg);
            toolbarBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    exitOrbMode();
                    RamblerVoiceOrbLanguageBridge.openNativeVoiceToolbar(ctx);
                }
            });
            leftRow.addView(toolbarBtn, createCircleButtonLp(ctx, gap));
        }

        FrameLayout.LayoutParams leftLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, barRowHeight);
        leftLp.gravity = Gravity.BOTTOM | Gravity.START;
        container.addView(leftRow, leftLp);

        // Child 2: Right compact action buttons (Backspace with hold-repeat + Send/Enter)
        if (RamblerEnhancementsSettings.readVoiceOrbActionKeys(ctx)) {
            LinearLayout rightRow = new LinearLayout(ctx);
            rightRow.setOrientation(LinearLayout.HORIZONTAL);
            rightRow.setGravity(Gravity.CENTER_VERTICAL);
            rightRow.setPadding(0, 0, edgePad, 0);

            TextView backspaceBtn = createActionButton(
                    ctx, "\u232B", "Backspace", buttonBg, buttonFg);
            wireBackspaceButton(backspaceBtn, service);
            rightRow.addView(backspaceBtn, createCircleButtonLp(ctx, 0));

            TextView sendBtn = createActionButton(
                    ctx, "\u21B5", "Send or Enter", buttonBg, buttonFg);
            sendBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    performEnterOrEditorAction(service);
                }
            });
            rightRow.addView(sendBtn, createCircleButtonLp(ctx, gap));

            FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, barRowHeight);
            rightLp.gravity = Gravity.BOTTOM | Gravity.END;
            container.addView(rightRow, rightLp);
        }

        return container;
    }

    private static TextView createActionButton(
            Context ctx, String symbol, String contentDescription, int bgColor, int fgColor) {
        TextView btn = new TextView(ctx);
        btn.setText(symbol);
        btn.setTextColor(fgColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18f);
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setContentDescription(contentDescription);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);
        btn.setBackground(circle);
        return btn;
    }

    private static LinearLayout.LayoutParams createCircleButtonLp(Context ctx, int marginStartPx) {
        int size = dpToPx(ctx, 40f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.setMarginStart(marginStartPx);
        return lp;
    }

    private static void wireBackspaceButton(
            final TextView backspaceBtn, final InputMethodService service) {
        backspaceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteOneCharacter(service);
            }
        });
        backspaceBtn.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event == null) {
                    return false;
                }
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    v.setPressed(true);
                    deleteOneCharacter(service);
                    scheduleBackspaceRepeat(service);
                    return true;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    v.setPressed(false);
                    cancelBackspaceRepeat();
                    return true;
                }
                return false;
            }
        });
    }

    private static void scheduleBackspaceRepeat(final InputMethodService service) {
        cancelBackspaceRepeat();
        Runnable repeat = new Runnable() {
            @Override
            public void run() {
                if (!orbModeActive) {
                    return;
                }
                deleteOneCharacter(service);
                MAIN_HANDLER.postDelayed(this, BACKSPACE_REPEAT_INTERVAL_MS);
            }
        };
        pendingBackspaceRepeatRunnable = repeat;
        MAIN_HANDLER.postDelayed(repeat, BACKSPACE_INITIAL_DELAY_MS);
    }

    private static void cancelBackspaceRepeat() {
        Runnable r = pendingBackspaceRepeatRunnable;
        pendingBackspaceRepeatRunnable = null;
        if (r != null) {
            MAIN_HANDLER.removeCallbacks(r);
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
            int action = info != null
                    ? (info.imeOptions & EditorInfo.IME_MASK_ACTION)
                    : EditorInfo.IME_ACTION_NONE;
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

    private static void scheduleAutoStartIfEnabled(final Context ctx) {
        cancelPendingAutoStart();
        if (ctx == null || !RamblerEnhancementsSettings.readVoiceOrbAutoStart(ctx)) {
            return;
        }
        if (RamblerSpacebarTrigger.isRamblerDictationActive(ctx)) {
            return;
        }
        Runnable task = new Runnable() {
            @Override
            public void run() {
                pendingAutoStartRunnable = null;
                if (!orbModeActive) {
                    return;
                }
                if (!RamblerSpacebarTrigger.isRamblerDictationActive(ctx)) {
                    RamblerSpacebarTrigger.toggleRamblerDictation(ctx);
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

    private static void refreshOrbBarContent(Context ctx) {
        RamblerVoiceOrbView orb = orbViewRef.get();
        if (orb == null) {
            return;
        }
        orb.refreshTheme();
        syncOrbLanguages(ctx != null ? ctx : orb.getContext(), orb);
    }

    private static void syncOrbLanguages(Context ctx, RamblerVoiceOrbView orb) {
        if (orb == null) {
            return;
        }
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> enabled =
                RamblerVoiceOrbLanguageBridge.getEnabledLanguages(ctx);
        orb.setLanguageOptions(enabled);
        RamblerVoiceOrbLanguageBridge.LanguageOption active =
                RamblerVoiceOrbLanguageBridge.getActiveLanguage(ctx);
        if (active != null && !active.badge.isEmpty()) {
            orb.setActiveBadge(active.badge);
        }
    }

    private static View findPrimaryGboardInputView(ViewGroup inputArea) {
        View fallback = null;
        int count = inputArea.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = inputArea.getChildAt(i);
            if (child == null || ORB_BAR_TAG.equals(child.getTag())) {
                continue;
            }
            if (child.getVisibility() == View.VISIBLE) {
                return child;
            }
            if (fallback == null) {
                fallback = child;
            }
        }
        return fallback;
    }

    private static View findOrbBar(ViewGroup inputArea) {
        int count = inputArea.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = inputArea.getChildAt(i);
            if (child != null && ORB_BAR_TAG.equals(child.getTag())) {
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

    private static void requestInsetsRelayout(InputMethodService service, View bar) {
        try {
            if (bar != null) {
                bar.requestLayout();
                ViewParent parent = bar.getParent();
                if (parent instanceof View pv) {
                    pv.requestLayout();
                }
            }
            View decor = resolveDecorView(service, bar);
            if (decor != null) {
                decor.requestLayout();
            }
        } catch (Throwable ignored) {
            // Safe layout trigger.
        }
    }

    private static boolean isDarkMode(Context context) {
        if (context == null) {
            return true;
        }
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static int dpToPx(Context context, float dp) {
        float density = (context != null && context.getResources() != null)
                ? context.getResources().getDisplayMetrics().density
                : 2.0f;
        if (density <= 0f) {
            density = 2.0f;
        }
        return Math.round(dp * density);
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
            // Never propagate logging errors into Gboard.
        }
    }
}
