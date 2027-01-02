package dev.abotmaker.ramblerenhancements;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.LinearInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.List;

/**
 * Native-styled post-dictation action chip tray mounted over the center slot of Gboard's
 * keyboard toolbar header (leaving the left grid and right microphone icons visible and
 * clickable).
 *
 * <p>Colors are resolved dynamically from Gboard's active theme via
 * {@link RamblerWidgetThemeHelper#resolveToolbarChipColors(View)}, with plain text labels (only
 * the applied action has an arrow, which opens {@link RamblerChangesView}) and an opaque center mask so underlying toolbar icons never bleed
 * through.</p>
 */
final class RamblerPostDictationUndoChip {
    static final long AUTO_DISMISS_MS = 7000L;
    static final long APPLIED_HIGHLIGHT_MS = 650L;
    /** Time to read the changes before the bar closes by itself. */
    static final long CHANGES_OPEN_MS = 30_000L;
    private static final long SHOW_ANIM_MS = 140L;
    private static final long HIDE_ANIM_MS = 120L;
    private static final long THEME_REFRESH_DELAY_MS = 180L;
    private static final String CHIP_TAG = "rambler_post_ai_undo_chip";
    private static final String INNER_CAPSULE_TAG = "rambler_post_ai_undo_capsule";
    static final String COUNTDOWN_BAR_TAG = "rambler_post_ai_countdown_bar";
    static final String CUSTOM_PROMPT_BTN_TAG = "rambler_post_ai_custom_prompt_btn";
    static final String PROMPT_INPUT_TAG = "rambler_post_ai_prompt_input";
    static final String PROMPT_BACK_TAG = "rambler_post_ai_prompt_back_btn";
    static final String PROMPT_SEND_TAG = "rambler_post_ai_prompt_send_btn";
    private static final String EDIT_TEXT_ON_KEYBOARD_CLASS =
            "com.google.android.libraries.inputmethod.widgets.EditTextOnKeyboard";
    private static final String WIDGET_SOFT_KEYBOARD_VIEW_CLASS =
            "com.google.android.libraries.inputmethod.companionwidget.widget.WidgetSoftKeyboardView";

    static final class StackedHost {
        final LinearLayout holder;
        final int insertIndex;

        StackedHost(LinearLayout holder, int insertIndex) {
            this.holder = holder;
            this.insertIndex = insertIndex;
        }
    }

    interface ToggleAction {
        /**
         * Performs the editor ping-pong swap.
         *
         * @return {@code true} if the swap succeeded; {@code false} if the cursor moved or the
         *         field changed and the chip should dismiss without modifying text.
         */
        boolean run();
    }

    static final class ChipItem {
        final String id;
        final String label;
        /** The text before and after this action; null when there is nothing to show. */
        final String before;
        final String after;
        final boolean changesOpen;
        /** True for a result without a button of its own, listed only to open its changes. */
        final boolean onlyForChanges;
        /** Stays marked for as long as it is what the text box shows. */
        final boolean selected;

        ChipItem(String id, String label) {
            this(id, label, false);
        }

        ChipItem(String id, String label, boolean selected) {
            this(id, label, null, null, false, false, selected);
        }

        ChipItem(
                String id, String label, String before, String after,
                boolean changesOpen, boolean onlyForChanges) {
            this(id, label, before, after, changesOpen, onlyForChanges, false);
        }

        private ChipItem(
                String id, String label, String before, String after,
                boolean changesOpen, boolean onlyForChanges, boolean selected) {
            this.id = id;
            this.label = label == null ? "" : label;
            this.before = before;
            this.after = after;
            this.changesOpen = changesOpen;
            this.onlyForChanges = onlyForChanges;
            this.selected = selected;
        }

        boolean hasChanges() {
            return before != null && after != null;
        }
    }

    interface ActionCallback {
        void onSelectChip(String chipId);
    }

    interface PromptActionCallback {
        /** Called when user taps the right-side pencil icon; return false to abort opening. */
        boolean onOpenPrompt();
        void onSubmitPrompt(String promptText);
        void onCancelPrompt();
    }

    interface InputProviderRouter {
        boolean attach(InputMethodService service, View providerView);
        void detach(InputMethodService service);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile WeakReference<View> headerViewRef;
    private static volatile WeakReference<View> bodyViewRef;
    private static volatile WeakReference<View> ramblerHeaderRef;
    private static volatile WeakReference<View> fallbackHostRef;
    private static WeakReference<ViewGroup> activeHostRef;
    private static WeakReference<View> activeChipRef;
    private static WeakReference<View> trackedHeaderRef;
    private static View.OnLayoutChangeListener trackedHeaderLayoutListener;
    private static View.OnAttachStateChangeListener trackedHeaderAttachListener;
    private static volatile String activeBusyId;
    private static volatile boolean activeStickyMode;
    private static volatile boolean activePromptInputMode;
    private static volatile boolean inputProviderAttached;
    private static volatile boolean detachingInputProvider;
    private static WeakReference<EditText> activePromptEditRef;
    private static WeakReference<InputMethodService> routedImeServiceRef;
    private static int activeBarBg;
    private static int activeChipBg;
    private static Runnable dismissRunnable;
    private static Runnable themeRefreshRunnable;
    private static Runnable chipHighlightReleaseRunnable;
    private static WeakReference<View> activeCountdownTargetRef;
    private static CountdownHairlineView activeCountdownView;
    private static CountdownHairlineDrawable activeCountdownDrawable;
    private static ValueAnimator activeCountdownAnimator;
    private static long activeCountdownTotalMs;
    private static long activeCountdownRemainingMs;
    private static long activeCountdownStartedAtMs;
    private static boolean activeCountdownPaused;
    private static WeakReference<TextView> activeHighlightedChipRef;
    private static WeakReference<PencilGlyphView> activeHighlightedPencilRef;
    private static long activeHighlightExpireAtUptimeMs;
    private static Runnable onDismissCallback;
    private static boolean showingOriginalState;
    private static volatile InputProviderRouter inputProviderRouterOverrideForTesting;
    private static volatile Class<?> cachedImeServiceClass;
    private static volatile Method cachedSetInputProviderMethod;
    private static volatile Class<?> cachedProviderInterfaceClass;

    private RamblerPostDictationUndoChip() {
    }

    private static boolean isWidgetRoot(View view) {
        return view != null && WIDGET_SOFT_KEYBOARD_VIEW_CLASS.equals(view.getClass().getName());
    }

    static void rememberKeyboardView(View view) {
        if (view == null || isWidgetRoot(view)) {
            return;
        }
        InputMethodService ims = unwrapInputMethodService(view.getContext());
        if (ims != null) {
            RamblerPostDictationByok.rememberImeServiceFallback(ims);
        }
        float density = safeDensity(view.getContext());
        int maxHeaderH = Math.round(96f * density);
        int h = view.getHeight();
        if (h > 0 && h <= maxHeaderH) {
            headerViewRef = new WeakReference<View>(view);
        } else if (h > maxHeaderH) {
            bodyViewRef = new WeakReference<View>(view);
        } else if (fallbackHostRef == null || fallbackHostRef.get() == null) {
            fallbackHostRef = new WeakReference<View>(view);
        }
    }

    private static InputMethodService unwrapInputMethodService(Context context) {
        Context cur = context;
        int depth = 0;
        while (cur instanceof ContextWrapper && depth < 12) {
            if (cur instanceof InputMethodService ims) {
                return ims;
            }
            Context base = ((ContextWrapper) cur).getBaseContext();
            if (base == cur) {
                break;
            }
            cur = base;
            depth++;
        }
        return cur instanceof InputMethodService ims ? ims : null;
    }

    static void rememberFallbackHost(View view) {
        if (view == null) {
            return;
        }
        if (!isWidgetRoot(view)) {
            ramblerHeaderRef = new WeakReference<View>(view);
        }
        fallbackHostRef = new WeakReference<View>(view);
    }

    static void show(
            final Context context,
            final boolean initialShowingOriginal,
            final ToggleAction onToggle,
            final Runnable onDismiss) {
        if (context == null || onToggle == null) {
            return;
        }
        MAIN.post(() -> showLegacyOnMain(context, initialShowingOriginal, onToggle, onDismiss));
    }

    private static void showLegacyOnMain(
            Context context,
            boolean initialShowingOriginal,
            ToggleAction onToggle,
            Runnable onDismiss) {
        showingOriginalState = initialShowingOriginal;
        String autoLabel = initialShowingOriginal
                ? RamblerText.get(context, R.string.rambler_pd_undo_chip_ai)
                : null;
        ActionCallback callback = chipId -> {
            boolean swapped = false;
            try {
                swapped = onToggle.run();
            } catch (Throwable ignored) {
                swapped = false;
            }
            if (!swapped) {
                dismissOnMain(true, true);
                return;
            }
            showingOriginalState = !showingOriginalState;
            showLegacyOnMain(context, showingOriginalState, onToggle, onDismiss);
        };
        showActionBarOnMain(
                context,
                Collections.<ChipItem>emptyList(),
                null,
                null,
                !initialShowingOriginal,
                autoLabel,
                callback,
                onDismiss,
                true,
                null);
    }

    static void showActionBar(
            final Context context,
            final List<ChipItem> chips,
            final String activeId,
            final String busyId,
            final boolean showOriginal,
            final String autoResumeLabel,
            final ActionCallback callback,
            final Runnable onDismiss) {
        showActionBar(
                context,
                chips,
                activeId,
                busyId,
                showOriginal,
                autoResumeLabel,
                callback,
                onDismiss,
                true,
                null);
    }

    static void showActionBar(
            final Context context,
            final List<ChipItem> chips,
            final String activeId,
            final String busyId,
            final boolean showOriginal,
            final String autoResumeLabel,
            final ActionCallback callback,
            final Runnable onDismiss,
            final boolean autoDismiss) {
        showActionBar(
                context,
                chips,
                activeId,
                busyId,
                showOriginal,
                autoResumeLabel,
                callback,
                onDismiss,
                autoDismiss,
                null);
    }

    static void showActionBar(
            final Context context,
            final List<ChipItem> chips,
            final String activeId,
            final String busyId,
            final boolean showOriginal,
            final String autoResumeLabel,
            final ActionCallback callback,
            final Runnable onDismiss,
            final boolean autoDismiss,
            final PromptActionCallback customPromptCallback) {
        if (context == null || callback == null) {
            return;
        }
        activeBusyId = busyId;
        MAIN.post(() -> showActionBarOnMain(
                context,
                chips,
                activeId,
                busyId,
                showOriginal,
                autoResumeLabel,
                callback,
                onDismiss,
                autoDismiss,
                customPromptCallback));
    }

    static boolean isShowing() {
        View chip = activeChipRef != null ? activeChipRef.get() : null;
        return chip != null;
    }

    static boolean isAutoDismissScheduledForTesting() {
        return dismissRunnable != null;
    }

    static boolean isStickyModeForTesting() {
        return activeStickyMode;
    }

    static boolean isAppliedHighlightPendingForTesting() {
        return chipHighlightReleaseRunnable != null;
    }

    static boolean isPromptInputActive() {
        return activePromptInputMode;
    }

    static boolean isCountdownHairlineActiveForTesting() {
        return activeCountdownView != null || activeCountdownDrawable != null;
    }

    static boolean isCountdownPausedForTesting() {
        return activeCountdownPaused;
    }

    static float getCountdownProgressForTesting() {
        if (activeCountdownView != null) {
            return activeCountdownView.progress;
        }
        return activeCountdownDrawable != null ? activeCountdownDrawable.progress : -1f;
    }

    static void setInputProviderRouterOverrideForTesting(InputProviderRouter router) {
        inputProviderRouterOverrideForTesting = router;
    }

    static void detachInputConnectionProviderImmediately() {
        boolean wasAttached = inputProviderAttached;
        inputProviderAttached = false;
        EditText promptEdit = activePromptEditRef != null ? activePromptEditRef.get() : null;
        activePromptEditRef = null;
        if (promptEdit != null) {
            try {
                promptEdit.setActivated(false);
                promptEdit.clearFocus();
            } catch (Throwable ignored) {
                // Best-effort focus release.
            }
        }
        InputMethodService ims = routedImeServiceRef != null ? routedImeServiceRef.get() : null;
        routedImeServiceRef = null;
        if (!wasAttached) {
            if (!detachingInputProvider) {
                activePromptInputMode = false;
            }
            return;
        }
        if (ims == null) {
            ims = RamblerPostDictationByok.activeImeServiceOrNull();
        }
        detachingInputProvider = true;
        try {
            InputProviderRouter override = inputProviderRouterOverrideForTesting;
            if (override != null) {
                try {
                    override.detach(ims);
                } catch (Throwable ignored) {
                    // Safe test detach.
                }
                return;
            }
            if (ims == null) {
                return;
            }
            try {
                Method setter = resolveSetInputProviderMethod(ims.getClass(), null);
                if (setter != null) {
                    setter.invoke(ims, new Object[] {null});
                }
            } catch (Throwable ignored) {
                // Never throw into Gboard.
            }
            try {
                EditorInfo hostInfo = ims.getCurrentInputEditorInfo();
                if (hostInfo != null) {
                    RamblerTextPipeline.rememberActiveEditorInfo(hostInfo);
                    RamblerFlagRuntime.onActivePackageChanged(ims, hostInfo.packageName);
                }
            } catch (Throwable ignored) {
                // Best-effort host EditorInfo restore.
            }
        } finally {
            detachingInputProvider = false;
            activePromptInputMode = false;
        }
    }

    private static boolean attachInputConnectionProvider(
            InputMethodService ims, EditText promptInput) {
        InputProviderRouter override = inputProviderRouterOverrideForTesting;
        if (override != null) {
            boolean ok = override.attach(ims, promptInput);
            inputProviderAttached = ok;
            routedImeServiceRef = (ok && ims != null) ? new WeakReference<InputMethodService>(ims) : null;
            return ok;
        }
        if (ims == null || promptInput == null) {
            return false;
        }
        try {
            Method setter = resolveSetInputProviderMethod(ims.getClass(), promptInput.getClass());
            Class<?> iface = cachedProviderInterfaceClass;
            if (setter == null || iface == null || !iface.isInstance(promptInput)) {
                return false;
            }
            setter.invoke(ims, promptInput);
            inputProviderAttached = true;
            routedImeServiceRef = new WeakReference<InputMethodService>(ims);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Method resolveSetInputProviderMethod(Class<?> imeClass, Class<?> editClass) {
        if (imeClass == null) {
            return null;
        }
        if (cachedImeServiceClass == imeClass
                && cachedSetInputProviderMethod != null
                && cachedProviderInterfaceClass != null) {
            return cachedSetInputProviderMethod;
        }
        ClassLoader loader = imeClass.getClassLoader();
        String methodName = RamblerDynamicConfig.IME_SET_INPUT_CONNECTION_PROVIDER_METHOD;
        String ifaceName = RamblerDynamicConfig.IME_INPUT_CONNECTION_PROVIDER_CLASS;
        if (methodName != null && !methodName.isEmpty()
                && ifaceName != null && !ifaceName.isEmpty()
                && loader != null) {
            try {
                Class<?> iface = Class.forName(ifaceName, false, loader);
                Method m = imeClass.getMethod(methodName, iface);
                if (!Modifier.isStatic(m.getModifiers()) && m.getReturnType() == void.class) {
                    cachedImeServiceClass = imeClass;
                    cachedSetInputProviderMethod = m;
                    cachedProviderInterfaceClass = iface;
                    return m;
                }
            } catch (Throwable ignored) {
                // Fall through to interface scan fallback.
            }
        }
        if (editClass != null) {
            for (Class<?> iface : editClass.getInterfaces()) {
                for (Method m : imeClass.getMethods()) {
                    if (!Modifier.isStatic(m.getModifiers())
                            && m.getReturnType() == void.class
                            && m.getParameterTypes().length == 1
                            && m.getParameterTypes()[0] == iface) {
                        cachedImeServiceClass = imeClass;
                        cachedSetInputProviderMethod = m;
                        cachedProviderInterfaceClass = iface;
                        return m;
                    }
                }
            }
        }
        return null;
    }

    static void onKeyboardKeyTouchDown(View keyboardView, MotionEvent event) {
        View chip = activeChipRef != null ? activeChipRef.get() : null;
        if (chip == null || activeBusyId != null || activeStickyMode || activePromptInputMode) {
            return;
        }
        // Never pre-dismiss on toolbar header touches so toggling the Quick Actions button works cleanly.
        if (keyboardView != null) {
            if (keyboardView == pickView(headerViewRef)) {
                return;
            }
            int maxHeaderH = Math.round(96f * safeDensity(keyboardView.getContext()));
            int h = keyboardView.getHeight();
            if (h > 0 && h <= maxHeaderH) {
                return;
            }
        }
        if (event != null) {
            try {
                int[] loc = new int[2];
                chip.getLocationOnScreen(loc);
                float rx = event.getRawX();
                float ry = event.getRawY();
                if (rx >= loc[0] && rx <= loc[0] + chip.getWidth()
                        && ry >= loc[1] && ry <= loc[1] + chip.getHeight()) {
                    return;
                }
            } catch (Throwable ignored) {
                // Fall through to dismiss check.
            }
        } else if (activeHostRef != null && activeHostRef.get() == keyboardView) {
            return;
        }
        dismiss();
    }

    static void dismiss() {
        MAIN.post(() -> dismissOnMain(false, true));
    }

    static void clearForTesting() {
        detachInputConnectionProviderImmediately();
        detachingInputProvider = false;
        cancelTimer();
        cancelThemeRefresh();
        cancelChipHighlightRelease();
        clearTrackedHeaderListeners();
        activeHostRef = null;
        activeChipRef = null;
        activeBusyId = null;
        activeStickyMode = false;
        activeBarBg = 0;
        activeChipBg = 0;
        headerViewRef = null;
        bodyViewRef = null;
        ramblerHeaderRef = null;
        fallbackHostRef = null;
        onDismissCallback = null;
        showingOriginalState = false;
        inputProviderRouterOverrideForTesting = null;
        cachedImeServiceClass = null;
        cachedSetInputProviderMethod = null;
        cachedProviderInterfaceClass = null;
    }

    static View resolveToolbarHeaderView() {
        View header = pickView(headerViewRef);
        if (header != null && isValidToolbarHeader(header)) {
            return header;
        }

        View body = pickAttachedView(bodyViewRef);
        View scanRoot = findAnyAttachedRoot(bodyViewRef, ramblerHeaderRef, headerViewRef, fallbackHostRef);
        if (scanRoot != null) {
            View found = findVisibleToolbarHeader(scanRoot, body);
            if (found != null) {
                headerViewRef = new WeakReference<View>(found);
                return found;
            }
        }

        View ramblerHeader = pickAttachedView(ramblerHeaderRef);
        if (ramblerHeader != null) {
            if (isValidToolbarHeader(ramblerHeader)) {
                return ramblerHeader;
            }
            if (ramblerHeader.getParent() instanceof ViewGroup parent
                    && isValidToolbarHeader(parent)) {
                return parent;
            }
        }

        // Synthetic/test fallback only — never return bodyViewRef so chips never cover QWERTY keys.
        View fallback = pickAttachedView(fallbackHostRef);
        if (fallback != null && !isWidgetRoot(fallback) && fallback != body) {
            return fallback;
        }
        return null;
    }

    /** The topmost part of the keyboard, including the quick actions bar if it is open. */
    static View resolveKeyboardTopView() {
        View header = resolveToolbarHeaderView();
        StackedHost stacked = findKeyboardHolderHost(header);
        return stacked != null ? stacked.holder : header;
    }

    /** Where a bar can be added as part of the keyboard, so apps make room for it. */
    static StackedHost resolveStackedHost() {
        return findKeyboardHolderHost(resolveToolbarHeaderView());
    }

    private static boolean isValidToolbarHeader(View view) {
        if (view == null || !view.isAttachedToWindow() || !view.isShown() || isWidgetRoot(view)) {
            return false;
        }
        float density = safeDensity(view.getContext());
        int minH = Math.round(28f * density);
        int maxH = Math.round(96f * density);
        int h = view.getHeight();
        return view.getWidth() > 0 && h >= minH && h <= maxH;
    }

    private static View findAnyAttachedRoot(
            WeakReference<View> r1,
            WeakReference<View> r2,
            WeakReference<View> r3,
            WeakReference<View> r4) {
        View[] candidates = new View[] {
                pickAttachedView(r1),
                pickAttachedView(r2),
                pickAttachedView(r3),
                pickAttachedView(r4)
        };
        for (View v : candidates) {
            if (v != null && v.getRootView() != null) {
                return v.getRootView();
            }
        }
        return null;
    }

    static View findVisibleToolbarHeader(View root, View body) {
        float density = safeDensity(root.getContext());
        int minH = Math.round(28f * density);
        int maxH = Math.round(96f * density);
        int[] bodyLoc = new int[2];
        boolean hasBody = body != null && body.isAttachedToWindow()
                && body.getWidth() > 0 && body.getHeight() > maxH;
        if (hasBody) {
            body.getLocationInWindow(bodyLoc);
        }

        HeaderSearchResult result = new HeaderSearchResult();
        scanForToolbarHeader(root, body, hasBody, bodyLoc[1], minH, maxH, density, 0, result);
        if (result.softKeyboardHeader != null) {
            return result.softKeyboardHeader;
        }
        return result.aboveBodyHeader;
    }

    private static final class HeaderSearchResult {
        View softKeyboardHeader;
        int bestSoftDist = Integer.MAX_VALUE;
        View aboveBodyHeader;
        int bestAboveDist = Integer.MAX_VALUE;
    }

    private static void scanForToolbarHeader(
            View view,
            View body,
            boolean hasBody,
            int bodyTop,
            int minH,
            int maxH,
            float density,
            int depth,
            HeaderSearchResult result) {
        if (view == null || depth > 16 || !(view instanceof ViewGroup group)
                || view == body || CHIP_TAG.equals(view.getTag())
                || RamblerTinyAsrBar.BAR_TAG.equals(view.getTag())
                || RamblerLivePreviewOverlay.DOCKED_TAG.equals(view.getTag())) {
            return;
        }
        if (!view.isAttachedToWindow() || !view.isShown() || view.getWidth() <= 0) {
            return;
        }
        int h = view.getHeight();
        if (!isWidgetRoot(view) && h >= minH && h <= maxH) {
            String clsName = view.getClass().getName();
            int[] loc = new int[2];
            view.getLocationInWindow(loc);
            int dist = hasBody ? Math.abs(bodyTop - (loc[1] + h)) : 0;
            if (clsName.endsWith(".SoftKeyboardView")) {
                if (dist < result.bestSoftDist || result.softKeyboardHeader == null) {
                    result.softKeyboardHeader = view;
                    result.bestSoftDist = dist;
                }
            } else if (hasBody
                    && view.getWidth() >= body.getWidth() * 0.75f
                    && loc[1] + h <= bodyTop + Math.round(16f * density)
                    && loc[1] >= bodyTop - Math.round(110f * density)) {
                int gap = Math.abs(bodyTop - (loc[1] + h));
                if (gap < result.bestAboveDist || result.aboveBodyHeader == null) {
                    result.aboveBodyHeader = view;
                    result.bestAboveDist = gap;
                }
            }
        }
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            scanForToolbarHeader(
                    group.getChildAt(i), body, hasBody, bodyTop, minH, maxH, density, depth + 1, result);
        }
    }

    private static StackedHost findKeyboardHolderHost(View toolbarHeader) {
        if (toolbarHeader == null) {
            return null;
        }
        StackedHost fallback = null;
        View directChild = toolbarHeader;
        ViewParent parent = toolbarHeader.getParent();
        int depth = 0;
        while (parent instanceof View p && depth < 6) {
            if (p instanceof LinearLayout ll
                    && ll.getOrientation() == LinearLayout.VERTICAL
                    && ll.getId() != android.R.id.content) {
                int idx = Math.max(0, ll.indexOfChild(directChild));
                if (ll.getClass().getName().endsWith(".KeyboardHolder")) {
                    return new StackedHost(ll, idx);
                }
                if (fallback == null && ll.getChildCount() >= 2) {
                    fallback = new StackedHost(ll, idx);
                }
            }
            directChild = p;
            parent = p.getParent();
            depth++;
        }
        return fallback;
    }

    private static void showActionBarOnMain(
            Context context,
            List<ChipItem> chips,
            String activeId,
            String busyId,
            boolean showOriginal,
            String autoResumeLabel,
            ActionCallback callback,
            Runnable onDismiss,
            boolean autoDismiss,
            PromptActionCallback customPromptCallback) {
        detachInputConnectionProviderImmediately();
        cancelThemeRefresh();
        cancelChipHighlightRelease();
        View toolbarHeader = resolveToolbarHeaderView();
        if (toolbarHeader == null && offersLanguages(chips)) {
            // The user may have dictated without touching a key first.
            toolbarHeader = RamblerTinyAsrBar.resolveHeader();
        }
        if (toolbarHeader == null) {
            View existing = activeChipRef != null ? activeChipRef.get() : null;
            View tracked = pickAttachedView(trackedHeaderRef);
            if (existing != null && existing.isAttachedToWindow() && tracked != null) {
                toolbarHeader = tracked;
            } else {
                activeBusyId = null;
                return;
            }
        }

        final Context uiCtx = toolbarHeader.getContext() != null ? toolbarHeader.getContext() : context;
        final float density = safeDensity(uiCtx);
        final RamblerWidgetThemeHelper.ToolbarChipPalette pal =
                RamblerWidgetThemeHelper.resolveToolbarChipColors(toolbarHeader);

        StackedHost stacked = findKeyboardHolderHost(toolbarHeader);
        if (stacked != null) {
            showStackedAboveToolbar(
                    uiCtx, density, pal, toolbarHeader, stacked,
                    chips, activeId, busyId, showOriginal, autoResumeLabel, callback, onDismiss,
                    autoDismiss, customPromptCallback);
            return;
        }

        FrameLayout host = findOverlayFrame(toolbarHeader);
        if (host == null) {
            return;
        }

        FrameLayout.LayoutParams trayLp = computeTrayLayoutParams(host, toolbarHeader, density);

        LinearLayout tray = null;
        View existingChip = activeChipRef != null ? activeChipRef.get() : null;
        ViewGroup existingHost = activeHostRef != null ? activeHostRef.get() : null;
        boolean reusing = false;
        if (existingChip instanceof LinearLayout && existingHost == host && existingChip.isAttachedToWindow()) {
            tray = (LinearLayout) existingChip;
            tray.animate().cancel();
            tray.setAlpha(1f);
            tray.setLayoutParams(trayLp);
            reusing = true;
        } else {
            dismissOnMain(false, false);
            View stale = host.findViewWithTag(CHIP_TAG);
            if (stale != null) {
                host.removeView(stale);
            }
            tray = createTrayContainer(uiCtx, pal.barBg, trayLp.height);
        }

        activeBarBg = pal.barBg;
        activeChipBg = pal.chipBg;
        applyTrayBackground(tray, pal.barBg, trayLp.height);
        populateTray(
                tray, uiCtx, density, pal,
                chips, activeId, busyId, showOriginal, autoResumeLabel, callback, onDismiss,
                false, APPLIED_HIGHLIGHT_MS, customPromptCallback);

        if (!reusing) {
            tray.setAlpha(0f);
            host.addView(tray, trayLp);
            attachDetachCleanupListener(tray);
            activeHostRef = new WeakReference<ViewGroup>(host);
            activeChipRef = new WeakReference<View>(tray);

            tray.animate()
                    .alpha(1f)
                    .setDuration(SHOW_ANIM_MS)
                    .start();
        }

        activeStickyMode = !autoDismiss;
        trackToolbarHeader(toolbarHeader, host, tray, density, false);

        if (busyId != null) {
            cancelTimer();
        } else {
            if (autoDismiss) {
                long timeoutMs = RamblerEnhancementsSettings.readPostActionChipsAutoTimeoutMs(uiCtx);
                scheduleAutoDismiss(timeoutMs);
                attachCountdownHairlineIfEnabled(uiCtx, tray, pal, density, timeoutMs);
            } else {
                cancelTimer();
            }
            scheduleThemeRefresh(
                    tray, tray, trayLp.height, toolbarHeader, uiCtx, density,
                    chips, activeId, showOriginal, autoResumeLabel, callback, onDismiss,
                    false, customPromptCallback);
        }
    }

    private static boolean offersLanguages(List<ChipItem> chips) {
        if (chips != null) {
            for (ChipItem chip : chips) {
                if (chip != null && chip.id != null
                        && chip.id.startsWith(RamblerPostDictationByok.LANGUAGE_CHIP_PREFIX)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int computeStackedSideInsetPx(View toolbarHeader, float density) {
        if (toolbarHeader == null) {
            return 0;
        }
        int pad = Math.min(toolbarHeader.getPaddingLeft(), toolbarHeader.getPaddingRight());
        int margin = 0;
        if (toolbarHeader.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
            margin = Math.min(Math.max(0, mlp.leftMargin), Math.max(0, mlp.rightMargin));
        }
        return Math.max(0, Math.min(Math.round(8f * density), Math.max(pad, margin)));
    }

    private static int computeStackedCapsuleHeightPx(View toolbarHeader, float density) {
        int h = toolbarHeader != null ? toolbarHeader.getHeight() : 0;
        int minH = Math.round(42f * density);
        int maxH = Math.round(48f * density);
        if (h >= Math.round(40f * density) && h <= Math.round(54f * density)) {
            return Math.max(minH, Math.min(maxH, h - Math.round(2f * density)));
        }
        return Math.round(44f * density);
    }

    private static void showStackedAboveToolbar(
            Context uiCtx,
            float density,
            RamblerWidgetThemeHelper.ToolbarChipPalette pal,
            View toolbarHeader,
            StackedHost stacked,
            List<ChipItem> chips,
            String activeId,
            String busyId,
            boolean showOriginal,
            String autoResumeLabel,
            ActionCallback callback,
            Runnable onDismiss,
            boolean autoDismiss,
            PromptActionCallback customPromptCallback) {
        final int sideInset = computeStackedSideInsetPx(toolbarHeader, density);
        final int capsuleH = computeStackedCapsuleHeightPx(toolbarHeader, density);
        LinearLayout wrapper = null;
        LinearLayout capsule = null;
        View existingChip = activeChipRef != null ? activeChipRef.get() : null;
        ViewGroup existingHost = activeHostRef != null ? activeHostRef.get() : null;
        boolean reusing = false;
        if (existingChip instanceof LinearLayout
                && existingHost == stacked.holder
                && existingChip.isAttachedToWindow()) {
            View inner = existingChip.findViewWithTag(INNER_CAPSULE_TAG);
            if (inner instanceof LinearLayout innerLl) {
                wrapper = (LinearLayout) existingChip;
                capsule = innerLl;
                wrapper.setOrientation(LinearLayout.VERTICAL);
                wrapper.setGravity(Gravity.CENTER_HORIZONTAL);
                wrapper.animate().cancel();
                wrapper.setAlpha(1f);
                wrapper.setPadding(
                        sideInset,
                        Math.round(4f * density),
                        sideInset,
                        Math.round(2f * density));
                ViewGroup.LayoutParams capLp = capsule.getLayoutParams();
                if (capLp != null && capLp.height != capsuleH) {
                    capLp.height = capsuleH;
                    capsule.setLayoutParams(capLp);
                }
                reusing = true;
            }
        }
        if (!reusing) {
            dismissOnMain(false, false);
            RamblerLivePreviewOverlay.makeWayForQuickActions();
            View stale = stacked.holder.findViewWithTag(CHIP_TAG);
            if (stale != null) {
                stacked.holder.removeView(stale);
            }
            wrapper = new LinearLayout(uiCtx);
            wrapper.setTag(CHIP_TAG);
            wrapper.setOrientation(LinearLayout.VERTICAL);
            wrapper.setGravity(Gravity.CENTER_HORIZONTAL);
            wrapper.setPadding(
                    sideInset,
                    Math.round(4f * density),
                    sideInset,
                    Math.round(2f * density));
            wrapper.setClickable(true);
            wrapper.setFocusable(false);

            capsule = new LinearLayout(uiCtx);
            capsule.setTag(INNER_CAPSULE_TAG);
            capsule.setOrientation(LinearLayout.HORIZONTAL);
            capsule.setGravity(Gravity.CENTER_VERTICAL);
            capsule.setPadding(Math.round(6f * density), 0, Math.round(6f * density), 0);
            capsule.setElevation(0f);
            wrapper.addView(capsule, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, capsuleH));
        }

        activeBarBg = pal.stackedBarBg;
        activeChipBg = pal.stackedChipBg;
        applyTrayBackground(capsule, pal.stackedBarBg, capsuleH);
        populateTray(
                capsule, uiCtx, density, pal,
                chips, activeId, busyId, showOriginal, autoResumeLabel, callback, onDismiss,
                true, APPLIED_HIGHLIGHT_MS, customPromptCallback);
        final boolean changesOpen = showChanges(wrapper, uiCtx, density, pal, chips, busyId);

        if (!reusing) {
            wrapper.setAlpha(0f);
            int idx = Math.max(0, Math.min(stacked.insertIndex, stacked.holder.getChildCount()));
            stacked.holder.addView(wrapper, idx, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            attachDetachCleanupListener(wrapper);
            activeHostRef = new WeakReference<ViewGroup>(stacked.holder);
            activeChipRef = new WeakReference<View>(wrapper);

            wrapper.animate()
                    .alpha(1f)
                    .setDuration(SHOW_ANIM_MS)
                    .start();
        }

        activeStickyMode = !autoDismiss;
        trackToolbarHeader(toolbarHeader, stacked.holder, wrapper, density, true);

        if (busyId != null) {
            cancelTimer();
        } else {
            if (autoDismiss) {
                long timeoutMs = RamblerEnhancementsSettings.readPostActionChipsAutoTimeoutMs(uiCtx);
                if (changesOpen) {
                    clearCountdownHairline();
                    scheduleAutoDismiss(Math.max(timeoutMs, CHANGES_OPEN_MS));
                } else {
                    scheduleAutoDismiss(timeoutMs);
                    attachStackedCountdownViewIfEnabled(uiCtx, wrapper, pal, density, timeoutMs);
                }
            } else {
                cancelTimer();
            }
            scheduleThemeRefresh(
                    wrapper, capsule, capsuleH, toolbarHeader, uiCtx, density,
                    chips, activeId, showOriginal, autoResumeLabel, callback, onDismiss,
                    true, customPromptCallback);
        }
    }

    /** Puts the open changes above the bar, or removes them. Returns whether they are open. */
    private static boolean showChanges(
            LinearLayout wrapper,
            Context uiCtx,
            float density,
            RamblerWidgetThemeHelper.ToolbarChipPalette pal,
            List<ChipItem> chips,
            String busyId) {
        View old = removeChanges(wrapper);
        if (chips == null || busyId != null) {
            return false;
        }
        for (ChipItem chip : chips) {
            if (chip == null || !chip.changesOpen || !chip.hasChanges()) {
                continue;
            }
            View view = RamblerChangesView.create(
                    uiCtx, density, pal.stackedBarBg, pal.chipFg, chip.before, chip.after);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Math.round(4f * density);
            wrapper.addView(view, 0, lp);
            if (old == null) {
                view.setAlpha(0f);
                view.animate().alpha(1f).setDuration(SHOW_ANIM_MS).start();
            }
            return true;
        }
        return false;
    }

    private static View removeChanges(ViewGroup wrapper) {
        View old = wrapper.findViewWithTag(RamblerChangesView.TAG);
        if (old != null) {
            old.animate().cancel();
            wrapper.removeView(old);
        }
        return old;
    }

    private static void attachDetachCleanupListener(View rootTray) {
        rootTray.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                if (activeChipRef != null && activeChipRef.get() == v) {
                    detachInputConnectionProviderImmediately();
                    cancelTimer();
                    cancelThemeRefresh();
                    cancelChipHighlightRelease();
                    clearTrackedHeaderListeners();
                    activeChipRef = null;
                    activeHostRef = null;
                    activeBusyId = null;
                }
            }
        });
    }

    private static void trackToolbarHeader(
            View toolbarHeader, ViewGroup host, LinearLayout tray, float density, boolean isStacked) {
        clearTrackedHeaderListeners();
        View.OnLayoutChangeListener layoutListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (trackedHeaderLayoutListener != this) {
                    v.removeOnLayoutChangeListener(this);
                    return;
                }
                if (activeChipRef == null || activeChipRef.get() != tray) {
                    clearTrackedHeaderListeners();
                    return;
                }
                if (!v.isAttachedToWindow() || v.getWidth() <= 0
                        || (!v.isShown() && !(isStacked && (activePromptInputMode || activeBusyId != null)))) {
                    dismissOnMain(false, true);
                    return;
                }
                if (isStacked || !(host instanceof FrameLayout frameHost)) {
                    return;
                }
                FrameLayout.LayoutParams updated = computeTrayLayoutParams(frameHost, v, density);
                ViewGroup.LayoutParams cur = tray.getLayoutParams();
                if (!(cur instanceof FrameLayout.LayoutParams curLp)
                        || curLp.leftMargin != updated.leftMargin
                        || curLp.topMargin != updated.topMargin
                        || curLp.width != updated.width
                        || curLp.height != updated.height) {
                    tray.setLayoutParams(updated);
                    int barBg = RamblerWidgetThemeHelper.resolveToolbarChipColors(v).barBg;
                    applyTrayBackground(tray, barBg, updated.height);
                }
            }
        };
        View.OnAttachStateChangeListener attachListener = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                if (trackedHeaderAttachListener == this) {
                    dismissOnMain(false, true);
                }
            }
        };
        trackedHeaderRef = new WeakReference<View>(toolbarHeader);
        trackedHeaderLayoutListener = layoutListener;
        trackedHeaderAttachListener = attachListener;
        toolbarHeader.addOnLayoutChangeListener(layoutListener);
        toolbarHeader.addOnAttachStateChangeListener(attachListener);
    }

    private static void clearTrackedHeaderListeners() {
        View header = trackedHeaderRef != null ? trackedHeaderRef.get() : null;
        View.OnLayoutChangeListener layoutListener = trackedHeaderLayoutListener;
        View.OnAttachStateChangeListener attachListener = trackedHeaderAttachListener;
        trackedHeaderRef = null;
        trackedHeaderLayoutListener = null;
        trackedHeaderAttachListener = null;
        if (header != null) {
            if (layoutListener != null) {
                header.removeOnLayoutChangeListener(layoutListener);
            }
            if (attachListener != null) {
                header.removeOnAttachStateChangeListener(attachListener);
            }
        }
    }

    private static FrameLayout.LayoutParams computeTrayLayoutParams(
            FrameLayout host, View header, float density) {
        int[] hostLoc = new int[2];
        int[] headerLoc = new int[2];
        host.getLocationInWindow(hostLoc);
        header.getLocationInWindow(headerLoc);
        int relLeft = headerLoc[0] - hostLoc[0];
        int relTop = headerLoc[1] - hostLoc[1];
        int headerW = header.getWidth();
        int headerH = header.getHeight();

        int[] insets = new int[2];
        computeToolbarSideInsets(header, density, insets);
        int trayW = Math.max(0, headerW - insets[0] - insets[1]);
        int trayH = Math.min(
                headerH,
                Math.max(Math.round(36f * density),
                        Math.min(Math.round(44f * density), headerH - Math.round(4f * density))));
        if (trayH <= 0) {
            trayH = Math.max(Math.round(36f * density), headerH);
        }
        int trayLeft = relLeft + insets[0];
        int trayTop = relTop + Math.max(0, (headerH - trayH) / 2);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                trayW, trayH, Gravity.TOP | Gravity.LEFT);
        lp.leftMargin = trayLeft;
        lp.topMargin = trayTop;
        return lp;
    }

    static void computeToolbarSideInsets(View header, float density, int[] out) {
        int headerW = header.getWidth();
        int left = Math.round(52f * density);
        int right = Math.round(56f * density);

        int[] headerLoc = new int[2];
        header.getLocationInWindow(headerLoc);
        int minEdgeW = Math.round(32f * density);
        int maxEdgeW = Math.round(68f * density);
        int minEdgeH = Math.round(28f * density);
        int edgeSlop = Math.round(18f * density);
        int minLeftBound = Math.round(42f * density);
        int maxLeftBound = Math.round(70f * density);
        int minRightBound = Math.round(44f * density);
        int maxRightBound = Math.round(72f * density);

        if (header instanceof ViewGroup group) {
            int[] found = new int[] {left, right};
            inspectEdgeButtons(
                    group, headerLoc[0], headerW,
                    minEdgeW, maxEdgeW, minEdgeH, edgeSlop,
                    minLeftBound, maxLeftBound, minRightBound, maxRightBound,
                    0, found);
            left = Math.max(Math.round(46f * density), Math.min(Math.round(68f * density), found[0]));
            right = Math.max(Math.round(50f * density), Math.min(Math.round(72f * density), found[1]));
        }

        if (headerW - left - right < Math.round(140f * density)) {
            left = Math.round(6f * density);
            right = Math.round(6f * density);
        }
        out[0] = left;
        out[1] = right;
    }

    private static void inspectEdgeButtons(
            ViewGroup group,
            int headerWinLeft,
            int headerW,
            int minEdgeW,
            int maxEdgeW,
            int minEdgeH,
            int edgeSlop,
            int minLeftBound,
            int maxLeftBound,
            int minRightBound,
            int maxRightBound,
            int depth,
            int[] out) {
        if (depth > 5) {
            return;
        }
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || !child.isShown() || CHIP_TAG.equals(child.getTag())) {
                continue;
            }
            int cw = child.getWidth();
            int ch = child.getHeight();
            if (cw >= minEdgeW && cw <= maxEdgeW && ch >= minEdgeH) {
                int[] loc = new int[2];
                child.getLocationInWindow(loc);
                int relL = loc[0] - headerWinLeft;
                int relR = relL + cw;
                if (relL <= edgeSlop && relR >= minLeftBound && relR <= maxLeftBound) {
                    out[0] = Math.max(out[0], relR);
                }
                int distFromRight = headerW - relL;
                if (relR >= headerW - edgeSlop
                        && distFromRight >= minRightBound && distFromRight <= maxRightBound) {
                    out[1] = Math.max(out[1], distFromRight);
                }
            }
            if (child instanceof ViewGroup nested) {
                inspectEdgeButtons(
                        nested, headerWinLeft, headerW,
                        minEdgeW, maxEdgeW, minEdgeH, edgeSlop,
                        minLeftBound, maxLeftBound, minRightBound, maxRightBound,
                        depth + 1, out);
            }
        }
    }

    private static LinearLayout createTrayContainer(Context uiCtx, int barBg, int heightPx) {
        LinearLayout tray = new LinearLayout(uiCtx);
        tray.setTag(CHIP_TAG);
        tray.setOrientation(LinearLayout.HORIZONTAL);
        tray.setGravity(Gravity.CENTER_VERTICAL);
        tray.setElevation(0f);
        tray.setClickable(true);
        tray.setFocusable(false);
        applyTrayBackground(tray, barBg, heightPx);
        return tray;
    }

    private static void applyTrayBackground(LinearLayout tray, int barBg, int heightPx) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(Math.max(1f, heightPx * 0.5f));
        bg.setColor(barBg);
        tray.setBackground(bg);
    }

    private static void populateTray(
            LinearLayout tray,
            Context uiCtx,
            float density,
            RamblerWidgetThemeHelper.ToolbarChipPalette pal,
            List<ChipItem> chips,
            String activeId,
            String busyId,
            boolean showOriginal,
            String autoResumeLabel,
            ActionCallback callback,
            Runnable onDismiss,
            boolean isStacked,
            long highlightDurationMs,
            PromptActionCallback customPromptCallback) {
        final boolean anyBusy = busyId != null;
        final int idleChipBg = isStacked ? pal.stackedChipBg : pal.chipBg;
        final int chipH = Math.round(34f * density);
        final int gapPx = Math.round(6f * density);

        cancelChipHighlightRelease();
        tray.removeAllViews();
        activeBusyId = busyId;
        onDismissCallback = onDismiss;

        // Pinned circular close (×) button on the left matching Gboard's native toolbar button.
        CloseGlyphView closeBtn = new CloseGlyphView(uiCtx, idleChipBg, pal.chipFg, pal.rippleColor, density);
        closeBtn.setContentDescription(RamblerText.get(uiCtx, R.string.rambler_pd_undo_chip_dismiss));
        closeBtn.setOnClickListener(v -> dismissOnMain(true, true));
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(chipH, chipH);
        closeLp.rightMargin = gapPx;
        tray.addView(closeBtn, closeLp);

        int balancePad = customPromptCallback != null ? 0 : (isStacked ? (chipH + gapPx) : 0);
        BalanceScrollView scroll = new BalanceScrollView(uiCtx, balancePad);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setFillViewport(true);
        scroll.pausesTimerAndSwipesAway =
                RamblerEnhancementsSettings.readPostActionBarCountdown(uiCtx);

        LinearLayout itemsRow = new LinearLayout(uiCtx);
        itemsRow.setOrientation(LinearLayout.HORIZONTAL);
        itemsRow.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL);
        scroll.addView(itemsRow, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));

        if (showOriginal) {
            TextView origBtn = createChipButton(
                    uiCtx, density,
                    RamblerText.get(uiCtx, R.string.rambler_pd_undo_chip_original),
                    idleChipBg, pal.chipFg, pal.rippleColor);
            origBtn.setAlpha(anyBusy ? 0.45f : 1f);
            origBtn.setEnabled(!anyBusy);
            origBtn.setOnClickListener(v -> {
                performTick(v);
                callback.onSelectChip(null);
            });
            itemsRow.addView(origBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, chipH));
        }

        if (autoResumeLabel != null && !autoResumeLabel.isEmpty()) {
            TextView resumeBtn = createChipButton(
                    uiCtx, density, autoResumeLabel,
                    idleChipBg, pal.chipFg, pal.rippleColor);
            resumeBtn.setAlpha(anyBusy ? 0.45f : 1f);
            resumeBtn.setEnabled(!anyBusy);
            resumeBtn.setOnClickListener(v -> {
                performTick(v);
                callback.onSelectChip(RamblerPostDictationByok.AUTO_CHIP_ID);
            });
            itemsRow.addView(resumeBtn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, chipH));
        }

        if (RamblerPostDictationByok.CUSTOM_PROMPT_CHIP_ID.equals(busyId)) {
            itemsRow.addView(
                    createBusyChipPill(
                            uiCtx, density,
                            RamblerText.get(uiCtx, R.string.rambler_pd_chips_custom_label),
                            idleChipBg, pal.chipFg, pal.rippleColor),
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, chipH));
        }

        TextView highlightedChip = null;
        TextView changesChip = null;
        if (chips != null) {
            for (ChipItem chip : chips) {
                if (chip == null || chip.label.isEmpty()
                        || (chip.onlyForChanges && (!isStacked || anyBusy))) {
                    continue;
                }
                boolean isBusy = chip.id != null && chip.id.equals(busyId);
                // Only the bar above the toolbar has room to open the changes.
                boolean hasChanges = isStacked && !anyBusy && chip.hasChanges();
                boolean keepHighlight = hasChanges && chip.changesOpen;
                boolean isActive = !isBusy && (chip.selected
                        || ((highlightDurationMs > 0L || keepHighlight)
                                && chip.id != null && chip.id.equals(activeId)));
                if (isBusy) {
                    itemsRow.addView(
                            createBusyChipPill(
                                    uiCtx, density, chip.label,
                                    idleChipBg, pal.chipFg, pal.rippleColor),
                            new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, chipH));
                } else {
                    int fill = isActive ? pal.selectedChipBg : idleChipBg;
                    int fg = isActive ? pal.selectedChipFg : pal.chipFg;
                    TextView chipBtn = createChipButton(
                            uiCtx, density, chip.label, fill, fg, pal.rippleColor);
                    chipBtn.setAlpha(anyBusy ? 0.45f : 1f);
                    chipBtn.setEnabled(!anyBusy);
                    final String selectedId = chip.id;
                    chipBtn.setOnClickListener(v -> {
                        performTick(v);
                        callback.onSelectChip(selectedId);
                    });
                    if (hasChanges) {
                        changesChip = chipBtn;
                        chipBtn.setCompoundDrawablesRelativeWithIntrinsicBounds(
                                null, null,
                                new RamblerChangesView.Arrow(chipBtn, chip.changesOpen, density), null);
                        chipBtn.setCompoundDrawablePadding(Math.round(6f * density));
                        chipBtn.setContentDescription(RamblerText.format(
                                uiCtx,
                                chip.changesOpen
                                        ? R.string.rambler_pd_changes_hide_cd
                                        : R.string.rambler_pd_changes_show_cd,
                                chip.label));
                    }
                    chipBtn.setSelected(chip.selected);
                    if (isActive && !keepHighlight && !chip.selected) {
                        highlightedChip = chipBtn;
                    }
                    itemsRow.addView(chipBtn, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, chipH));
                }
            }
        }

        int childCount = itemsRow.getChildCount();
        for (int i = 0; i < childCount - 1; i++) {
            View child = itemsRow.getChildAt(i);
            if (child.getLayoutParams() instanceof LinearLayout.LayoutParams clp) {
                clp.rightMargin = gapPx;
            }
        }

        tray.addView(scroll, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        if (changesChip != null) {
            keepInView(scroll, changesChip, gapPx);
        }

        PencilGlyphView highlightedPencil = null;
        if (customPromptCallback != null) {
            boolean pencilHighlighted = !anyBusy && highlightDurationMs > 0L
                    && RamblerPostDictationByok.CUSTOM_PROMPT_CHIP_ID.equals(activeId);
            PencilGlyphView pencilBtn = new PencilGlyphView(
                    uiCtx,
                    pencilHighlighted ? pal.selectedChipBg : idleChipBg,
                    pencilHighlighted ? pal.selectedChipFg : pal.chipFg,
                    pal.rippleColor,
                    density);
            pencilBtn.setTag(CUSTOM_PROMPT_BTN_TAG);
            pencilBtn.setContentDescription(RamblerText.get(uiCtx, R.string.rambler_pd_chips_custom_cd));
            pencilBtn.setAlpha(anyBusy ? 0.45f : 1f);
            pencilBtn.setEnabled(!anyBusy);
            pencilBtn.setOnClickListener(v -> {
                performTick(v);
                if (customPromptCallback.onOpenPrompt()) {
                    showPromptInputInTray(
                            tray, uiCtx, density, pal, isStacked, customPromptCallback);
                }
            });
            LinearLayout.LayoutParams pencilLp = new LinearLayout.LayoutParams(chipH, chipH);
            pencilLp.leftMargin = gapPx;
            tray.addView(pencilBtn, pencilLp);
            if (pencilHighlighted) {
                highlightedPencil = pencilBtn;
            }
        }

        if (highlightedChip != null || highlightedPencil != null) {
            scheduleChipHighlightRelease(
                    highlightedChip, highlightedPencil,
                    idleChipBg, pal.chipFg, pal.rippleColor, density,
                    highlightDurationMs);
        }
    }

    /** A rebuilt row starts at its beginning, which could hide the arrow of an action further right. */
    private static void keepInView(HorizontalScrollView scroll, View chip, int marginPx) {
        scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (right <= left || chip.getWidth() <= 0) {
                    return;
                }
                v.removeOnLayoutChangeListener(this);
                int hidden = chip.getRight() + marginPx - (right - left);
                if (hidden > 0) {
                    scroll.scrollTo(Math.min(hidden, chip.getLeft()), 0);
                }
            }
        });
    }

    private static LinearLayout createBusyChipPill(
            Context uiCtx,
            float density,
            String label,
            int idleChipBg,
            int fgColor,
            int rippleColor) {
        LinearLayout busyPill = new LinearLayout(uiCtx);
        busyPill.setOrientation(LinearLayout.HORIZONTAL);
        busyPill.setGravity(Gravity.CENTER_VERTICAL);
        busyPill.setPadding(
                Math.round(12f * density), 0, Math.round(13f * density), 0);
        busyPill.setBackground(chipPillBg(idleChipBg, rippleColor, 999f * density));

        ProgressBar spinner = new ProgressBar(uiCtx, null, android.R.attr.progressBarStyleSmall);
        spinner.setIndeterminate(true);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(fgColor));
        int spinSize = Math.round(12f * density);
        LinearLayout.LayoutParams spinLp = new LinearLayout.LayoutParams(spinSize, spinSize);
        spinLp.rightMargin = Math.round(6f * density);
        busyPill.addView(spinner, spinLp);

        TextView busyLabel = new TextView(uiCtx);
        busyLabel.setText(label);
        busyLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        busyLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        busyLabel.setTextColor(fgColor);
        busyLabel.setSingleLine(true);
        busyPill.addView(busyLabel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        busyPill.setEnabled(false);
        return busyPill;
    }

    private static void showPromptInputInTray(
            LinearLayout tray,
            Context uiCtx,
            float density,
            RamblerWidgetThemeHelper.ToolbarChipPalette pal,
            boolean isStacked,
            PromptActionCallback customPromptCallback) {
        cancelTimer();
        cancelThemeRefresh();
        cancelChipHighlightRelease();
        activePromptInputMode = true;
        if (tray.getParent() instanceof ViewGroup wrapper) {
            removeChanges(wrapper);
        }

        final int idleChipBg = isStacked ? pal.stackedChipBg : pal.chipBg;
        final int chipH = Math.round(34f * density);
        final int gapPx = Math.round(6f * density);

        tray.removeAllViews();

        BackGlyphView backBtn = new BackGlyphView(uiCtx, idleChipBg, pal.chipFg, pal.rippleColor, density);
        backBtn.setTag(PROMPT_BACK_TAG);
        backBtn.setContentDescription(RamblerText.get(uiCtx, R.string.rambler_pd_chips_custom_back_cd));
        backBtn.setOnClickListener(v -> {
            performTick(v);
            detachInputConnectionProviderImmediately();
            customPromptCallback.onCancelPrompt();
        });
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(chipH, chipH);
        backLp.rightMargin = gapPx;
        tray.addView(backBtn, backLp);

        EditText promptInput = createPromptEditText(uiCtx);
        promptInput.setTag(PROMPT_INPUT_TAG);
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setShape(GradientDrawable.RECTANGLE);
        inputBg.setCornerRadius(999f * density);
        inputBg.setColor(idleChipBg);
        promptInput.setBackground(inputBg);
        promptInput.setSingleLine(true);
        promptInput.setMaxLines(1);
        promptInput.setHorizontallyScrolling(true);
        promptInput.setIncludeFontPadding(false);
        promptInput.setMinimumHeight(0);
        promptInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        promptInput.setTextColor(pal.chipFg);
        promptInput.setHintTextColor((pal.chipFg & 0x00FFFFFF) | 0x80000000);
        promptInput.setHint(RamblerText.get(uiCtx, R.string.rambler_pd_chips_custom_hint));
        promptInput.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        promptInput.setPadding(Math.round(12f * density), 0, Math.round(10f * density), 0);
        promptInput.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                        | InputType.TYPE_TEXT_FLAG_AUTO_CORRECT);
        promptInput.setImeOptions(EditorInfo.IME_ACTION_SEND | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        promptInput.setFocusable(true);
        promptInput.setFocusableInTouchMode(true);
        promptInput.setCursorVisible(true);
        promptInput.setText("");
        tray.addView(promptInput, new LinearLayout.LayoutParams(0, chipH, 1f));

        SendGlyphView sendBtn = new SendGlyphView(
                uiCtx, idleChipBg, pal.chipFg, idleChipBg, pal.chipFg, pal.rippleColor, density);
        sendBtn.setTag(PROMPT_SEND_TAG);
        sendBtn.setContentDescription(RamblerText.get(uiCtx, R.string.rambler_pd_chips_custom_send_cd));
        sendBtn.setReady(false);
        LinearLayout.LayoutParams sendLp = new LinearLayout.LayoutParams(chipH, chipH);
        sendLp.leftMargin = gapPx;
        tray.addView(sendBtn, sendLp);

        final boolean[] submitted = new boolean[] {false};
        Runnable submit = () -> {
            if (submitted[0]) {
                return;
            }
            CharSequence raw = promptInput.getText();
            String text = raw == null ? "" : raw.toString().trim();
            if (text.isEmpty()) {
                return;
            }
            submitted[0] = true;
            detachInputConnectionProviderImmediately();
            customPromptCallback.onSubmitPrompt(text);
        };

        promptInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                boolean ready = s != null && !s.toString().trim().isEmpty();
                sendBtn.setReady(ready);
            }
        });
        sendBtn.setOnClickListener(v -> {
            performTick(v);
            submit.run();
        });
        promptInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean matchesAction = actionId == EditorInfo.IME_ACTION_SEND
                    || actionId == EditorInfo.IME_ACTION_DONE
                    || actionId == EditorInfo.IME_ACTION_GO
                    || actionId == EditorInfo.IME_ACTION_SEARCH
                    || (actionId == EditorInfo.IME_ACTION_UNSPECIFIED
                            && event != null
                            && event.getKeyCode() == KeyEvent.KEYCODE_ENTER);
            if (!matchesAction) {
                return false;
            }
            if (event == null || event.getAction() == KeyEvent.ACTION_DOWN) {
                submit.run();
            }
            return true;
        });
        promptInput.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode != KeyEvent.KEYCODE_ENTER && keyCode != KeyEvent.KEYCODE_NUMPAD_ENTER) {
                return false;
            }
            if (event != null && event.getAction() == KeyEvent.ACTION_UP) {
                submit.run();
                return true;
            }
            CharSequence raw = promptInput.getText();
            return raw != null && !raw.toString().trim().isEmpty();
        });

        activePromptEditRef = new WeakReference<EditText>(promptInput);
        promptInput.setActivated(true);
        promptInput.requestFocus();
        InputMethodService ims = RamblerPostDictationByok.activeImeServiceOrNull();
        if (ims == null) {
            ims = unwrapInputMethodService(uiCtx);
        }
        boolean attached = attachInputConnectionProvider(ims, promptInput);
        try {
            RamblerLog.i(
                    "RamblerEnhancements",
                    "PostDictationBYOK: custom prompt open: attached=" + attached
                            + " view=" + promptInput.getClass().getSimpleName());
        } catch (Throwable ignored) {
            // Logging is optional in unit tests.
        }
    }

    private static EditText createPromptEditText(Context uiCtx) {
        ClassLoader[] loaders = new ClassLoader[] {
                uiCtx != null ? uiCtx.getClassLoader() : null,
                RamblerPostDictationUndoChip.class.getClassLoader()
        };
        for (ClassLoader loader : loaders) {
            if (loader == null) {
                continue;
            }
            try {
                Class<?> cls = Class.forName(EDIT_TEXT_ON_KEYBOARD_CLASS, false, loader);
                Object inst = cls.getConstructor(Context.class).newInstance(uiCtx);
                if (inst instanceof EditText et) {
                    return et;
                }
            } catch (Throwable ignored) {
                // Fall back to next loader or plain EditText.
            }
        }
        return new EditText(uiCtx);
    }

    private static TextView createChipButton(
            Context uiCtx,
            float density,
            String text,
            int fillColor,
            int textColor,
            int rippleColor) {
        TextView btn = new TextView(uiCtx);
        btn.setText(text);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setTextColor(textColor);
        btn.setSingleLine(true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(Math.round(13f * density), 0, Math.round(13f * density), 0);
        btn.setBackground(chipPillBg(fillColor, rippleColor, 999f * density));
        return btn;
    }

    private static void performTick(View v) {
        try {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        } catch (Throwable ignored) {
            // Haptics are optional.
        }
    }

    private static void scheduleThemeRefresh(
            View rootTray,
            LinearLayout targetCapsule,
            int targetHeight,
            View toolbarHeader,
            Context uiCtx,
            float density,
            List<ChipItem> chips,
            String activeId,
            boolean showOriginal,
            String autoResumeLabel,
            ActionCallback callback,
            Runnable onDismiss,
            boolean isStacked,
            PromptActionCallback customPromptCallback) {
        cancelThemeRefresh();
        final WeakReference<View> rootRef = new WeakReference<View>(rootTray);
        final WeakReference<LinearLayout> capsuleRef = new WeakReference<LinearLayout>(targetCapsule);
        final WeakReference<View> headerRef = new WeakReference<View>(toolbarHeader);
        themeRefreshRunnable = () -> {
            themeRefreshRunnable = null;
            View root = rootRef.get();
            LinearLayout capsule = capsuleRef.get();
            View header = headerRef.get();
            if (root == null || capsule == null || header == null
                    || activeChipRef == null || activeChipRef.get() != root
                    || !root.isAttachedToWindow()
                    || !header.isAttachedToWindow() || !header.isShown()
                    || activeBusyId != null
                    || activePromptInputMode) {
                return;
            }
            RamblerWidgetThemeHelper.ToolbarChipPalette fresh =
                    RamblerWidgetThemeHelper.resolveToolbarChipColors(header);
            int freshBar = isStacked ? fresh.stackedBarBg : fresh.barBg;
            int freshChip = isStacked ? fresh.stackedChipBg : fresh.chipBg;
            if (freshBar != activeBarBg || freshChip != activeChipBg) {
                long remainingMs = activeHighlightExpireAtUptimeMs > 0L
                        ? Math.max(0L, activeHighlightExpireAtUptimeMs - SystemClock.uptimeMillis())
                        : 0L;
                activeBarBg = freshBar;
                activeChipBg = freshChip;
                applyTrayBackground(capsule, freshBar, targetHeight);
                if (isStacked && root instanceof LinearLayout wrapper) {
                    showChanges(wrapper, uiCtx, density, fresh, chips, null);
                }
                populateTray(
                        capsule, uiCtx, density, fresh,
                        chips, activeId, null, showOriginal, autoResumeLabel,
                        callback, onDismiss, isStacked, remainingMs, customPromptCallback);
                updateActiveCountdownColors(uiCtx, fresh);
            }
        };
        MAIN.postDelayed(themeRefreshRunnable, THEME_REFRESH_DELAY_MS);
    }

    private static void scheduleChipHighlightRelease(
            TextView chipBtn,
            PencilGlyphView pencilBtn,
            int idleChipBg,
            int idleFg,
            int rippleColor,
            float density,
            long delayMs) {
        cancelChipHighlightRelease();
        if ((chipBtn == null && pencilBtn == null) || delayMs <= 0L) {
            return;
        }
        activeHighlightedChipRef = chipBtn != null ? new WeakReference<TextView>(chipBtn) : null;
        activeHighlightedPencilRef = pencilBtn != null
                ? new WeakReference<PencilGlyphView>(pencilBtn)
                : null;
        activeHighlightExpireAtUptimeMs = SystemClock.uptimeMillis() + delayMs;
        chipHighlightReleaseRunnable = () -> {
            chipHighlightReleaseRunnable = null;
            activeHighlightExpireAtUptimeMs = 0L;
            TextView target = activeHighlightedChipRef != null
                    ? activeHighlightedChipRef.get()
                    : null;
            PencilGlyphView pencilTarget = activeHighlightedPencilRef != null
                    ? activeHighlightedPencilRef.get()
                    : null;
            activeHighlightedChipRef = null;
            activeHighlightedPencilRef = null;
            if (target != null && target.isAttachedToWindow()) {
                target.setBackground(chipPillBg(idleChipBg, rippleColor, 999f * density));
                target.setTextColor(idleFg);
            }
            if (pencilTarget != null && pencilTarget.isAttachedToWindow()) {
                pencilTarget.setStyleColors(idleChipBg, idleFg, rippleColor);
            }
        };
        MAIN.postDelayed(chipHighlightReleaseRunnable, delayMs);
    }

    private static void cancelChipHighlightRelease() {
        if (chipHighlightReleaseRunnable != null) {
            MAIN.removeCallbacks(chipHighlightReleaseRunnable);
            chipHighlightReleaseRunnable = null;
        }
        activeHighlightedChipRef = null;
        activeHighlightedPencilRef = null;
        activeHighlightExpireAtUptimeMs = 0L;
    }

    private static void cancelThemeRefresh() {
        if (themeRefreshRunnable != null) {
            MAIN.removeCallbacks(themeRefreshRunnable);
            themeRefreshRunnable = null;
        }
    }

    private static void scheduleAutoDismiss(long delayMs) {
        cancelDismissRunnableOnly();
        long timeoutMs = delayMs > 0L ? delayMs : AUTO_DISMISS_MS;
        activeCountdownTotalMs = timeoutMs;
        activeCountdownRemainingMs = timeoutMs;
        activeCountdownStartedAtMs = SystemClock.uptimeMillis();
        activeCountdownPaused = false;
        dismissRunnable = () -> dismissOnMain(true, true);
        MAIN.postDelayed(dismissRunnable, timeoutMs);
    }

    private static void cancelDismissRunnableOnly() {
        if (dismissRunnable != null) {
            MAIN.removeCallbacks(dismissRunnable);
            dismissRunnable = null;
        }
    }

    private static void cancelTimer() {
        cancelDismissRunnableOnly();
        clearCountdownHairline();
        cancelThemeRefresh();
    }

    /**
     * Picks a high-contrast theme-native color for the countdown hairline across all Gboard
     * themes (Material You Dark/Light, AMOLED, Frosted Glass translucent dark/light, custom color
     * or photo themes, and mismatched System-vs-Gboard dark modes).
     */
    static int resolveCountdownColor(
            Context uiCtx, RamblerWidgetThemeHelper.ToolbarChipPalette pal) {
        boolean dark = pal != null ? pal.darkTheme : true;
        int effBg = pal != null ? (pal.barBg | 0xFF000000) : 0xFF121212;
        int polarityBg = dark ? 0xFF121212 : 0xFFF2F4F8;
        final double minContrast = 3.2;

        if (pal != null) {
            int selBg = pal.selectedChipBg | 0xFF000000;
            if (isAccentedColor(selBg)
                    && contrastRatio(selBg, effBg) >= minContrast
                    && contrastRatio(selBg, polarityBg) >= minContrast) {
                return selBg;
            }
        }
        if (uiCtx != null) {
            try {
                int themeAccent = RamblerWaveformDialogs.paletteForMode(uiCtx, dark).accent | 0xFF000000;
                if (contrastRatio(themeAccent, effBg) >= minContrast
                        && contrastRatio(themeAccent, polarityBg) >= minContrast) {
                    return themeAccent;
                }
            } catch (Throwable ignored) {
            }
        }
        if (pal != null) {
            int fg = pal.chipFg | 0xFF000000;
            if (contrastRatio(fg, effBg) >= minContrast) {
                return fg;
            }
        }
        return dark ? 0xFFE8EAED : 0xFF1F1F1F;
    }

    private static boolean isAccentedColor(int opaqueColor) {
        float[] hsv = new float[3];
        Color.colorToHSV(opaqueColor, hsv);
        return hsv[1] >= 0.15f;
    }

    private static int resolveCountdownTrackColor(int accentColor) {
        return (accentColor & 0x00FFFFFF) | 0x38000000;
    }

    private static void updateActiveCountdownColors(
            Context uiCtx, RamblerWidgetThemeHelper.ToolbarChipPalette pal) {
        if (activeCountdownView == null && activeCountdownDrawable == null) {
            return;
        }
        int accent = resolveCountdownColor(uiCtx, pal);
        int track = resolveCountdownTrackColor(accent);
        if (activeCountdownView != null) {
            activeCountdownView.updateColors(accent, track);
        }
        if (activeCountdownDrawable != null) {
            activeCountdownDrawable.updateColors(accent, track);
            View target = activeCountdownTargetRef != null ? activeCountdownTargetRef.get() : null;
            if (target != null) {
                target.invalidate();
            }
        }
    }

    private static double contrastRatio(int c1, int c2) {
        double l1 = relativeLuminance(c1);
        double l2 = relativeLuminance(c2);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    private static double relativeLuminance(int color) {
        double r = Color.red(color) / 255.0;
        double g = Color.green(color) / 255.0;
        double b = Color.blue(color) / 255.0;
        r = r <= 0.03928 ? r / 12.92 : Math.pow((r + 0.055) / 1.055, 2.4);
        g = g <= 0.03928 ? g / 12.92 : Math.pow((g + 0.055) / 1.055, 2.4);
        b = b <= 0.03928 ? b / 12.92 : Math.pow((b + 0.055) / 1.055, 2.4);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static void attachStackedCountdownViewIfEnabled(
            Context uiCtx,
            LinearLayout wrapper,
            RamblerWidgetThemeHelper.ToolbarChipPalette pal,
            float density,
            long timeoutMs) {
        clearCountdownVisual();
        if (uiCtx == null || wrapper == null
                || !RamblerEnhancementsSettings.readPostActionBarCountdown(uiCtx)) {
            return;
        }
        View staleBar = wrapper.findViewWithTag(COUNTDOWN_BAR_TAG);
        if (staleBar != null) {
            wrapper.removeView(staleBar);
        }
        long durMs = timeoutMs > 0L ? timeoutMs : AUTO_DISMISS_MS;
        int accentColor = resolveCountdownColor(uiCtx, pal);
        int trackColor = resolveCountdownTrackColor(accentColor);
        CountdownHairlineView barView = new CountdownHairlineView(uiCtx, accentColor, trackColor);
        barView.setTag(COUNTDOWN_BAR_TAG);
        int h = Math.max(3, Math.round(2.5f * density));
        int inset = Math.round(18f * density);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, h);
        lp.leftMargin = inset;
        lp.rightMargin = inset;
        lp.topMargin = Math.max(1, Math.round(2f * density));
        wrapper.addView(barView, lp);
        activeCountdownTargetRef = new WeakReference<View>(wrapper);
        activeCountdownView = barView;
        startCountdownAnimator(1.0f, durMs);
    }

    private static void attachCountdownHairlineIfEnabled(
            Context uiCtx,
            View targetView,
            RamblerWidgetThemeHelper.ToolbarChipPalette pal,
            float density,
            long timeoutMs) {
        clearCountdownVisual();
        if (uiCtx == null || targetView == null
                || !RamblerEnhancementsSettings.readPostActionBarCountdown(uiCtx)) {
            return;
        }
        long durMs = timeoutMs > 0L ? timeoutMs : AUTO_DISMISS_MS;
        int accentColor = resolveCountdownColor(uiCtx, pal);
        int trackColor = resolveCountdownTrackColor(accentColor);
        CountdownHairlineDrawable drawable = new CountdownHairlineDrawable(
                density, accentColor, trackColor);
        targetView.setWillNotDraw(false);
        activeCountdownTargetRef = new WeakReference<View>(targetView);
        activeCountdownDrawable = drawable;
        targetView.getOverlay().add(drawable);
        syncCountdownBounds(targetView, drawable);
        targetView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (activeCountdownDrawable == drawable) {
                syncCountdownBounds(v, drawable);
            }
        });
        startCountdownAnimator(1.0f, durMs);
    }

    private static void syncCountdownBounds(View target, CountdownHairlineDrawable drawable) {
        if (target == null || drawable == null) {
            return;
        }
        int w = target.getWidth();
        int h = target.getHeight();
        if (w > 0 && h > 0) {
            drawable.setBounds(0, 0, w, h);
            target.invalidate();
        }
    }

    private static void startCountdownAnimator(float startProgress, long durationMs) {
        if (activeCountdownAnimator != null) {
            activeCountdownAnimator.cancel();
            activeCountdownAnimator = null;
        }
        if ((activeCountdownView == null && activeCountdownDrawable == null) || durationMs <= 0L) {
            return;
        }
        setCountdownVisualState(startProgress, false);
        ValueAnimator anim = ValueAnimator.ofFloat(startProgress, 0f);
        anim.setDuration(durationMs);
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(a -> setCountdownVisualState((Float) a.getAnimatedValue(), false));
        anim.start();
        activeCountdownAnimator = anim;
    }

    private static void setCountdownVisualState(float progress, boolean paused) {
        if (activeCountdownView != null) {
            activeCountdownView.setState(progress, paused);
        }
        if (activeCountdownDrawable != null) {
            activeCountdownDrawable.setPaused(paused);
            activeCountdownDrawable.setProgress(progress);
            View target = activeCountdownTargetRef != null ? activeCountdownTargetRef.get() : null;
            if (target != null) {
                target.invalidate();
            }
        }
    }

    static void pauseCountdownForInteraction() {
        if (activeCountdownPaused || dismissRunnable == null) {
            return;
        }
        long elapsed = Math.max(0L, SystemClock.uptimeMillis() - activeCountdownStartedAtMs);
        activeCountdownRemainingMs = Math.max(1500L, activeCountdownRemainingMs - elapsed);
        activeCountdownPaused = true;
        cancelDismissRunnableOnly();
        if (activeCountdownAnimator != null) {
            activeCountdownAnimator.cancel();
            activeCountdownAnimator = null;
        }
        float cur = getCountdownProgressForTesting();
        setCountdownVisualState(cur >= 0f ? cur : 0.5f, true);
    }

    static void resumeCountdownAfterInteraction() {
        if (!activeCountdownPaused || activeBusyId != null || activeStickyMode || activePromptInputMode) {
            return;
        }
        long resumeMs = Math.max(2500L, activeCountdownRemainingMs);
        activeCountdownPaused = false;
        activeCountdownRemainingMs = resumeMs;
        activeCountdownStartedAtMs = SystemClock.uptimeMillis();
        cancelDismissRunnableOnly();
        dismissRunnable = () -> dismissOnMain(true, true);
        MAIN.postDelayed(dismissRunnable, resumeMs);
        if (activeCountdownView != null || activeCountdownDrawable != null) {
            float startFrac = activeCountdownTotalMs > 0L
                    ? Math.max(0.05f, Math.min(1f, (float) resumeMs / (float) activeCountdownTotalMs))
                    : 0.5f;
            startCountdownAnimator(startFrac, resumeMs);
        }
    }

    private static void clearCountdownHairline() {
        activeCountdownPaused = false;
        activeCountdownRemainingMs = 0L;
        activeCountdownStartedAtMs = 0L;
        clearCountdownVisual();
    }

    /** Removes the line only: the time that is left still counts. */
    private static void clearCountdownVisual() {
        if (activeCountdownAnimator != null) {
            try {
                activeCountdownAnimator.cancel();
            } catch (Throwable ignored) {
            }
            activeCountdownAnimator = null;
        }
        View target = activeCountdownTargetRef != null ? activeCountdownTargetRef.get() : null;
        CountdownHairlineView barView = activeCountdownView;
        CountdownHairlineDrawable drawable = activeCountdownDrawable;
        activeCountdownTargetRef = null;
        activeCountdownView = null;
        activeCountdownDrawable = null;
        if (barView != null) {
            try {
                ViewParent parent = barView.getParent();
                if (parent instanceof ViewGroup vg) {
                    vg.removeView(barView);
                }
            } catch (Throwable ignored) {
            }
        }
        if (target != null && drawable != null) {
            try {
                target.getOverlay().remove(drawable);
                target.invalidate();
            } catch (Throwable ignored) {
            }
        }
    }

    private static final class CountdownHairlineView extends View {
        private int activeColor;
        private int pausedColor;
        private int trackColor;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        float progress = 1.0f;
        private boolean paused;

        CountdownHairlineView(Context context, int activeColor, int trackColor) {
            super(context);
            paint.setStyle(Paint.Style.FILL);
            updateColors(activeColor, trackColor);
        }

        void updateColors(int activeColor, int trackColor) {
            this.activeColor = activeColor;
            this.pausedColor = (activeColor & 0x00FFFFFF) | 0x80000000;
            this.trackColor = trackColor;
            invalidate();
        }

        void setState(float value, boolean isPaused) {
            this.progress = Math.max(0f, Math.min(1f, value));
            this.paused = isPaused;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float r = h * 0.5f;
            paint.setColor(trackColor);
            rect.set(0f, 0f, w, h);
            canvas.drawRoundRect(rect, r, r, paint);
            if (progress > 0.005f) {
                paint.setColor(paused ? pausedColor : activeColor);
                rect.set(0f, 0f, w * progress, h);
                canvas.drawRoundRect(rect, r, r, paint);
            }
        }
    }

    private static final class CountdownHairlineDrawable extends Drawable {
        private final float density;
        private int activeColor;
        private int pausedColor;
        private int trackColor;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        float progress = 1.0f;
        private boolean paused;

        CountdownHairlineDrawable(float density, int activeColor, int trackColor) {
            this.density = density;
            paint.setStyle(Paint.Style.FILL);
            updateColors(activeColor, trackColor);
        }

        void updateColors(int activeColor, int trackColor) {
            this.activeColor = activeColor;
            this.pausedColor = (activeColor & 0x00FFFFFF) | 0x80000000;
            this.trackColor = trackColor;
            invalidateSelf();
        }

        void setProgress(float value) {
            this.progress = Math.max(0f, Math.min(1f, value));
            invalidateSelf();
        }

        void setPaused(boolean paused) {
            this.paused = paused;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) {
                return;
            }
            float inset = Math.min(b.width() * 0.12f, 16f * density);
            float trackW = b.width() - 2f * inset;
            if (trackW <= 4f) {
                return;
            }
            float barH = Math.max(2f, 2f * density);
            float bottom = b.bottom - Math.max(1f, 1f * density);
            float top = bottom - barH;
            float r = barH * 0.5f;

            paint.setColor(trackColor);
            rect.set(b.left + inset, top, b.right - inset, bottom);
            canvas.drawRoundRect(rect, r, r, paint);

            if (progress > 0.005f) {
                paint.setColor(paused ? pausedColor : activeColor);
                rect.set(b.left + inset, top, b.left + inset + trackW * progress, bottom);
                canvas.drawRoundRect(rect, r, r, paint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static void dismissOnMain(boolean animate, boolean notifyCallback) {
        detachInputConnectionProviderImmediately();
        detachingInputProvider = false;
        cancelTimer();
        cancelThemeRefresh();
        cancelChipHighlightRelease();
        clearTrackedHeaderListeners();
        Runnable cb = notifyCallback ? onDismissCallback : null;
        onDismissCallback = null;

        ViewGroup host = activeHostRef != null ? activeHostRef.get() : null;
        View chip = activeChipRef != null ? activeChipRef.get() : null;
        activeHostRef = null;
        activeChipRef = null;
        activeBusyId = null;
        activeStickyMode = false;

        if (chip != null && host != null) {
            if (animate) {
                final ViewGroup h = host;
                final View c = chip;
                c.animate().cancel();
                c.animate()
                        .alpha(0f)
                        .setDuration(HIDE_ANIM_MS)
                        .withEndAction(() -> {
                            try {
                                h.removeView(c);
                            } catch (Throwable ignored) {
                                // Already detached.
                            }
                        })
                        .start();
            } else {
                chip.animate().cancel();
                try {
                    host.removeView(chip);
                } catch (Throwable ignored) {
                    // Already detached.
                }
            }
        }
        if (cb != null) {
            try {
                cb.run();
            } catch (Throwable ignored) {
                // Safe callback.
            }
        }
    }

    private static View pickView(WeakReference<View> ref) {
        return ref == null ? null : ref.get();
    }

    private static View pickAttachedView(WeakReference<View> ref) {
        if (ref == null) {
            return null;
        }
        View v = ref.get();
        if (v == null || !v.isAttachedToWindow()) {
            return null;
        }
        return v;
    }

    private static FrameLayout findOverlayFrame(View anchor) {
        if (anchor == null) {
            return null;
        }
        FrameLayout best = anchor instanceof FrameLayout ? (FrameLayout) anchor : null;
        View root = anchor.getRootView();
        if (root != null) {
            View content = root.findViewById(android.R.id.content);
            if (content instanceof FrameLayout && content.isAttachedToWindow()) {
                return (FrameLayout) content;
            }
            if (root instanceof FrameLayout && root.isAttachedToWindow()) {
                return (FrameLayout) root;
            }
        }
        View cur = anchor;
        while (cur.getParent() instanceof View) {
            cur = (View) cur.getParent();
            if (cur instanceof FrameLayout) {
                best = (FrameLayout) cur;
            }
        }
        return best;
    }

    private static float safeDensity(Context ctx) {
        if (ctx == null || ctx.getResources() == null
                || ctx.getResources().getDisplayMetrics() == null) {
            return 1f;
        }
        float d = ctx.getResources().getDisplayMetrics().density;
        return d > 0f ? d : 1f;
    }

    static RippleDrawable chipPillBg(int fillColor, int rippleColor, float radiusPx) {
        GradientDrawable content = new GradientDrawable();
        content.setShape(GradientDrawable.RECTANGLE);
        content.setCornerRadius(radiusPx);
        content.setColor(fillColor);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(radiusPx);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    private static final class BalanceScrollView extends HorizontalScrollView {
        private final int balanceRightPadPx;
        private final float swipeAwayPx;
        boolean pausesTimerAndSwipesAway;
        private float downX;
        private float downY;
        private boolean swipedAway;

        BalanceScrollView(Context context, int balanceRightPadPx) {
            super(context);
            this.balanceRightPadPx = Math.max(0, balanceRightPadPx);
            swipeAwayPx = 26f * safeDensity(context);
        }

        /** Here and not in a touch listener, which never hears about touches on a button. */
        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (!pausesTimerAndSwipesAway) {
                return super.dispatchTouchEvent(event);
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                downX = event.getRawX();
                downY = event.getRawY();
                swipedAway = false;
                pauseCountdownForInteraction();
                super.dispatchTouchEvent(event);
                return true;
            }
            if (swipedAway) {
                return true;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                float dx = Math.abs(event.getRawX() - downX);
                float dy = event.getRawY() - downY;
                if (dy >= swipeAwayPx && dy > dx * 1.4f) {
                    swipedAway = true;
                    // So the button under the finger isn't pressed as well.
                    MotionEvent cancel = MotionEvent.obtain(event);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    super.dispatchTouchEvent(cancel);
                    cancel.recycle();
                    performTick(this);
                    dismissOnMain(true, true);
                    return true;
                }
            }
            boolean handled = super.dispatchTouchEvent(event);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                resumeCountdownAfterInteraction();
            }
            return handled;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            if (balanceRightPadPx > 0
                    && getChildCount() > 0
                    && getChildAt(0) instanceof LinearLayout row) {
                if (row.getPaddingRight() != 0) {
                    row.setPadding(0, 0, 0, 0);
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                int contentW = 0;
                for (int i = 0; i < row.getChildCount(); i++) {
                    View child = row.getChildAt(i);
                    if (child.getVisibility() == View.GONE) {
                        continue;
                    }
                    contentW += child.getMeasuredWidth();
                    if (child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
                        contentW += mlp.leftMargin + mlp.rightMargin;
                    }
                }
                int availW = MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
                int idealRightPad = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
                        ? 0
                        : Math.max(0, Math.min(balanceRightPadPx, availW - contentW));
                if (row.getPaddingRight() != idealRightPad) {
                    row.setPadding(0, 0, idealRightPad, 0);
                    super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                }
                return;
            }
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        }
    }

    private static final class CloseGlyphView extends View {
        private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        CloseGlyphView(Context ctx, int fillColor, int fgColor, int rippleColor, float density) {
            super(ctx);
            this.density = density;
            icon.setColor(fgColor);
            icon.setStyle(Paint.Style.STROKE);
            icon.setStrokeWidth(2f * density);
            icon.setStrokeCap(Paint.Cap.ROUND);

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(fillColor);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), circle, mask));
            setFocusable(true);
            setClickable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float arm = 5f * density;
            canvas.drawLine(cx - arm, cy - arm, cx + arm, cy + arm, icon);
            canvas.drawLine(cx + arm, cy - arm, cx - arm, cy + arm, icon);
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return "android.widget.Button";
        }
    }

    private static final class PencilGlyphView extends View {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        PencilGlyphView(Context ctx, int fillColor, int fgColor, int rippleColor, float density) {
            super(ctx);
            this.density = density;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(1.8f * density);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
            setStyleColors(fillColor, fgColor, rippleColor);
            setFocusable(true);
            setClickable(true);
        }

        void setStyleColors(int fillColor, int fgColor, int rippleColor) {
            stroke.setColor(fgColor);
            fillPaint.setColor(fgColor);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(fillColor);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), circle, mask));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float d = density;
            canvas.save();
            canvas.translate(cx, cy);
            canvas.rotate(-45f);
            float left = -4.2f * d;
            float right = 4.2f * d;
            float halfH = 2.05f * d;
            Path body = new Path();
            body.moveTo(left + 2.8f * d, -halfH);
            body.lineTo(right, -halfH);
            body.lineTo(right, halfH);
            body.lineTo(left + 2.8f * d, halfH);
            body.lineTo(left - 1.6f * d, 0f);
            body.close();
            canvas.drawPath(body, stroke);
            float collarX = right - 2.3f * d;
            canvas.drawLine(collarX, -halfH, collarX, halfH, stroke);
            Path nib = new Path();
            nib.moveTo(left + 0.6f * d, -0.95f * d);
            nib.lineTo(left + 0.6f * d, 0.95f * d);
            nib.lineTo(left - 1.6f * d, 0f);
            nib.close();
            canvas.drawPath(nib, fillPaint);
            canvas.restore();
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return "android.widget.Button";
        }
    }

    private static final class BackGlyphView extends View {
        private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        BackGlyphView(Context ctx, int fillColor, int fgColor, int rippleColor, float density) {
            super(ctx);
            this.density = density;
            icon.setColor(fgColor);
            icon.setStyle(Paint.Style.STROKE);
            icon.setStrokeWidth(2f * density);
            icon.setStrokeCap(Paint.Cap.ROUND);
            icon.setStrokeJoin(Paint.Join.ROUND);

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(fillColor);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), circle, mask));
            setFocusable(true);
            setClickable(true);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float d = density;
            canvas.drawLine(cx - 4.8f * d, cy, cx + 4.8f * d, cy, icon);
            Path chevron = new Path();
            chevron.moveTo(cx - 0.8f * d, cy - 4.2f * d);
            chevron.lineTo(cx - 4.8f * d, cy);
            chevron.lineTo(cx - 0.8f * d, cy + 4.2f * d);
            canvas.drawPath(chevron, icon);
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return "android.widget.Button";
        }
    }

    private static final class SendGlyphView extends View {
        private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final int idleBg;
        private final int idleFg;
        private final int readyBg;
        private final int readyFg;
        private final int rippleColor;

        SendGlyphView(
                Context ctx,
                int idleBg,
                int idleFg,
                int readyBg,
                int readyFg,
                int rippleColor,
                float density) {
            super(ctx);
            this.density = density;
            this.idleBg = idleBg;
            this.idleFg = idleFg;
            this.readyBg = readyBg;
            this.readyFg = readyFg;
            this.rippleColor = rippleColor;
            icon.setStyle(Paint.Style.STROKE);
            icon.setStrokeWidth(2f * density);
            icon.setStrokeCap(Paint.Cap.ROUND);
            icon.setStrokeJoin(Paint.Join.ROUND);
            setFocusable(true);
            setClickable(true);
            setReady(false);
        }

        void setReady(boolean ready) {
            icon.setColor(ready ? readyFg : idleFg);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(ready ? readyBg : idleBg);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), circle, mask));
            setEnabled(ready);
            setAlpha(ready ? 1f : 0.35f);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float d = density;
            canvas.drawLine(cx, cy - 4.8f * d, cx, cy + 4.8f * d, icon);
            Path chevron = new Path();
            chevron.moveTo(cx - 4.2f * d, cy - 0.8f * d);
            chevron.lineTo(cx, cy - 4.8f * d);
            chevron.lineTo(cx + 4.2f * d, cy - 0.8f * d);
            canvas.drawPath(chevron, icon);
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return "android.widget.Button";
        }
    }
}
