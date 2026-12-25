package dev.arch.gboardairewrite;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Mounts a permanent one-tap ✨ AI Rewrite button directly beside Gboard's microphone icon
 * inside {@code keyboard_header_view_holder} across all header layouts (including English-only
 * {@code ScaledKeyboardViewInner} ConstraintLayout headers and multilingual LinearLayout headers).
 */
public final class OneTapRewriteButtonController {
    private static final String TAG = "GboardAiRewrite";
    private static final String BUTTON_TAG = "gboard_one_tap_ai_rewrite_btn";
    private static final int RETRY_MAX_ATTEMPTS = 5;
    private static final long RETRY_DELAY_MS = 100L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object ATTACH_TOKEN = new Object();
    private static final Object AUTO_SEND_TOKEN = new Object();

    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<ViewGroup> observedHeaderHolder = new WeakReference<>(null);
    private static WeakReference<FrameLayout> activeButton = new WeakReference<>(null);
    private static WeakReference<View> activePowerKey = new WeakReference<>(null);
    private static WeakReference<PopupWindow> pendingSendPopup = new WeakReference<>(null);
    private static volatile boolean pendingAutoSend = false;
    private static ViewGroup.OnHierarchyChangeListener headerHierarchyListener;
    private static View.OnLayoutChangeListener headerLayoutListener;
    private static ViewTreeObserver.OnPreDrawListener headerPreDrawListener;
    private static volatile int cachedHeaderHolderId;
    private static volatile int cachedPowerKeyId;
    private static volatile int cachedEndExtraKeyId;

    private OneTapRewriteButtonController() {
    }

    public static void onInputViewStarted(InputMethodService service, EditorInfo editorInfo) {
        activeService = new WeakReference<>(service);
        MAIN_HANDLER.removeCallbacksAndMessages(ATTACH_TOKEN);
        scheduleAttach(service, 0);
    }

    public static void ensureAttached() {
        InputMethodService service = activeService.get();
        if (service != null) {
            scheduleAttach(service, 0);
        } else {
            refreshVisibility();
        }
    }

    public static void refreshVisibility() {
        refreshAvailability();
        InputMethodService service = activeService.get();
        if (service != null) {
            MAIN_HANDLER.post(() -> attachNow(service));
        }
    }

    public static void refreshAvailability() {
        FrameLayout btn = activeButton.get();
        if (btn != null) {
            syncButtonVisibilityWithPowerKey(btn, activePowerKey.get());
            updateButtonVisualState(btn);
        }
    }

    public static void onInputEnded() {
        MAIN_HANDLER.removeCallbacksAndMessages(ATTACH_TOKEN);
        cancelPendingAutoSend();
        FrameLayout btn = activeButton.get();
        if (btn != null) {
            setLoadingState(btn, false);
        }
    }

    public static void onServiceDestroyed() {
        MAIN_HANDLER.removeCallbacksAndMessages(ATTACH_TOKEN);
        cancelPendingAutoSend();
        detachHeaderListeners();
        activeButton.clear();
        activePowerKey.clear();
        activeService.clear();
    }

    public static boolean cancelPendingAutoSend() {
        MAIN_HANDLER.removeCallbacksAndMessages(AUTO_SEND_TOKEN);
        boolean wasPending = pendingAutoSend;
        pendingAutoSend = false;
        PopupWindow popup = pendingSendPopup.get();
        pendingSendPopup = new WeakReference<>(null);
        if (popup != null) {
            try {
                if (popup.isShowing()) {
                    popup.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
        FrameLayout btn = activeButton.get();
        if (btn != null && !AiRewriteSessionManager.isRequestActive()) {
            setLoadingState(btn, false);
        }
        return wasPending;
    }

    private static void scheduleAttach(InputMethodService service, int attempt) {
        if (service == null) {
            return;
        }
        long delay = attempt == 0 ? 0L : RETRY_DELAY_MS * attempt;
        MAIN_HANDLER.postAtTime(() -> {
            if (activeService.get() != service) {
                return;
            }
            if (!attachNow(service) && attempt < RETRY_MAX_ATTEMPTS) {
                scheduleAttach(service, attempt + 1);
            }
        }, ATTACH_TOKEN, SystemClock.uptimeMillis() + delay);
    }

    private static boolean attachNow(InputMethodService service) {
        try {
            Dialog dialog = service.getWindow();
            if (dialog == null) {
                return false;
            }
            Window window = dialog.getWindow();
            if (window == null) {
                return false;
            }
            View decor = window.getDecorView();
            if (decor == null) {
                return false;
            }
            View root = decor.findViewById(android.R.id.inputArea);
            if (root == null) {
                root = decor;
            }
            ViewGroup headerHolder = findHeaderHolder(root, service);
            if (headerHolder == null) {
                return false;
            }
            ensureHeaderObservers(service, headerHolder);
            return mountIntoHeader(service, headerHolder);
        } catch (Throwable err) {
            Log.w(TAG, "attachNow failed", err);
            return false;
        }
    }

    private static void ensureHeaderObservers(InputMethodService service, ViewGroup headerHolder) {
        if (observedHeaderHolder.get() == headerHolder) {
            return;
        }
        detachHeaderListeners();
        headerHierarchyListener = new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, View child) {
                MAIN_HANDLER.post(() -> {
                    if (activeService.get() == service) {
                        mountIntoHeader(service, headerHolder);
                    }
                });
            }

            @Override
            public void onChildViewRemoved(View parent, View child) {
                MAIN_HANDLER.post(() -> {
                    if (activeService.get() == service) {
                        mountIntoHeader(service, headerHolder);
                    }
                });
            }
        };
        headerLayoutListener = (v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (activeService.get() == service) {
                FrameLayout btn = activeButton.get();
                if (btn == null || !btn.isAttachedToWindow()) {
                    mountIntoHeader(service, headerHolder);
                } else {
                    syncButtonVisibilityWithPowerKey(btn, activePowerKey.get());
                    syncButtonTint(btn, headerHolder);
                }
            }
        };
        headerPreDrawListener = () -> {
            if (activeService.get() == service) {
                FrameLayout btn = activeButton.get();
                View power = activePowerKey.get();
                if (btn != null && btn.isAttachedToWindow() && power != null) {
                    boolean enabled = PromptConfigStore.isButtonEnabled(btn.getContext());
                    boolean shouldShow = enabled && power.getVisibility() == View.VISIBLE;
                    if (shouldShow) {
                        if (btn.getAlpha() < 0.99f) {
                            btn.animate().cancel();
                            btn.setAlpha(1.0f);
                        }
                        if (btn.getVisibility() != View.VISIBLE) {
                            MAIN_HANDLER.post(() -> syncButtonVisibilityWithPowerKey(btn, power));
                        }
                    }
                }
            }
            return true;
        };
        headerHolder.setOnHierarchyChangeListener(headerHierarchyListener);
        headerHolder.addOnLayoutChangeListener(headerLayoutListener);
        ViewTreeObserver vto = headerHolder.getViewTreeObserver();
        if (vto != null && vto.isAlive()) {
            vto.addOnPreDrawListener(headerPreDrawListener);
        }
        observedHeaderHolder = new WeakReference<>(headerHolder);
    }

    private static void detachHeaderListeners() {
        ViewGroup holder = observedHeaderHolder.get();
        if (holder != null) {
            if (headerHierarchyListener != null) {
                holder.setOnHierarchyChangeListener(null);
            }
            if (headerLayoutListener != null) {
                holder.removeOnLayoutChangeListener(headerLayoutListener);
            }
            if (headerPreDrawListener != null) {
                ViewTreeObserver vto = holder.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.removeOnPreDrawListener(headerPreDrawListener);
                }
            }
        }
        observedHeaderHolder.clear();
        headerHierarchyListener = null;
        headerLayoutListener = null;
        headerPreDrawListener = null;
    }

    private static boolean mountIntoHeader(InputMethodService service, ViewGroup headerHolder) {
        int powerKeyId = resolveResourceId(service, "key_pos_header_power_key", cachedPowerKeyId);
        if (powerKeyId == 0) {
            return false;
        }
        cachedPowerKeyId = powerKeyId;
        int endExtraKeyId = resolveResourceId(
                service, "key_pos_header_end_extra_key", cachedEndExtraKeyId);
        cachedEndExtraKeyId = endExtraKeyId;

        List<View> powerKeys = new ArrayList<>();
        collectViewsById(headerHolder, powerKeyId, powerKeys);
        if (powerKeys.isEmpty()) {
            return false;
        }

        boolean mountedAny = false;
        FrameLayout preferredButton = null;
        View preferredPowerKey = null;

        for (View powerKey : powerKeys) {
            ViewParent powerParent = powerKey.getParent();
            if (!(powerParent instanceof ViewGroup container)) {
                continue;
            }
            View existing = container.findViewWithTag(BUTTON_TAG);
            FrameLayout button;
            if (existing instanceof FrameLayout existingBtn) {
                button = existingBtn;
                mountedAny = true;
            } else {
                button = buildButton(service);
                boolean mounted = mountIntoLinearStripHeader(container, powerKey, endExtraKeyId, button)
                        || mountIntoConstraintHeader(container, powerKey, endExtraKeyId, button);
                if (!mounted) {
                    continue;
                }
                mountedAny = true;
            }

            syncButtonVisibilityWithPowerKey(button, powerKey);
            syncButtonTint(button, headerHolder);
            updateButtonVisualState(button);

            if (preferredButton == null || powerKey.getVisibility() == View.VISIBLE) {
                preferredButton = button;
                preferredPowerKey = powerKey;
            }
        }

        if (preferredButton != null) {
            activeButton = new WeakReference<>(preferredButton);
            activePowerKey = new WeakReference<>(preferredPowerKey);
        }
        return mountedAny;
    }

    private static void collectViewsById(View view, int targetId, List<View> out) {
        if (view == null) {
            return;
        }
        if (view.getId() == targetId) {
            out.add(view);
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectViewsById(vg.getChildAt(i), targetId, out);
            }
        }
    }

    private static void syncButtonVisibilityWithPowerKey(FrameLayout btn, View powerKey) {
        if (btn == null) {
            return;
        }
        boolean enabled = PromptConfigStore.isButtonEnabled(btn.getContext());
        if (!enabled) {
            if (btn.getVisibility() != View.GONE) {
                btn.animate().cancel();
                btn.setVisibility(View.GONE);
            }
            return;
        }
        // Always remain VISIBLE whenever mic/header is active, defeating Gboard's fnm.aj(alpha=0, INVISIBLE)
        // pass in English-only headers while hiding cleanly if powerKey itself is hidden.
        boolean shouldShow = powerKey == null || powerKey.getVisibility() == View.VISIBLE;
        int desiredVisibility = shouldShow ? View.VISIBLE : View.INVISIBLE;
        if (btn.getVisibility() != desiredVisibility) {
            btn.animate().cancel();
            btn.setVisibility(desiredVisibility);
        }
        if (shouldShow) {
            if (btn.getAlpha() < 0.99f) {
                btn.animate().cancel();
                btn.setAlpha(1.0f);
            }
            if (btn.getTranslationY() != 0f) {
                btn.setTranslationY(0f);
            }
        }
    }

    private static boolean mountIntoLinearStripHeader(
            ViewGroup container, View powerKey, int endExtraKeyId, FrameLayout button) {
        int powerId = powerKey.getId();
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof LinearLayout strip
                    && strip.getOrientation() == LinearLayout.HORIZONTAL
                    && ((endExtraKeyId != 0 && hasConstraintToTarget(strip.getLayoutParams(), endExtraKeyId))
                            || hasConstraintToTarget(strip.getLayoutParams(), powerId))) {
                int size = resolveTouchSizePx(strip.getContext(), powerKey);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        size, ViewGroup.LayoutParams.MATCH_PARENT);
                lp.gravity = Gravity.CENTER_VERTICAL;
                strip.addView(button, lp);
                Log.i(TAG, "Mounted button into LinearLayout header strip (id="
                        + strip.getId() + ", size=" + size + ")");
                return true;
            }
        }
        return false;
    }

    private static boolean mountIntoConstraintHeader(
            ViewGroup container, View powerKey, int endExtraKeyId, FrameLayout button) {
        int powerId = powerKey.getId();
        View endExtraKey = endExtraKeyId != 0 ? container.findViewById(endExtraKeyId) : null;

        View centerStrip = findCenterStripView(container, powerId, endExtraKeyId);
        if (centerStrip == null || centerStrip instanceof LinearLayout) {
            return false;
        }

        ViewGroup.LayoutParams centerLp = centerStrip.getLayoutParams();
        Field endToStartField = endExtraKey != null
                ? findIntFieldMatching(centerLp, endExtraKeyId)
                : null;
        if (endToStartField == null) {
            endToStartField = findIntFieldMatching(centerLp, powerId);
        }
        if (endToStartField == null) {
            return false;
        }

        int targetEndAnchorId = (endExtraKey != null && endExtraKey.getVisibility() == View.VISIBLE)
                ? endExtraKeyId
                : powerId;

        ViewGroup.LayoutParams powerLp = powerKey.getLayoutParams();
        Field endToEndField = findDifferentialZeroConstraintField(powerLp, centerLp);
        if (endToEndField == null) {
            Log.w(TAG, "Unable to isolate endToEnd constraint field; skipping constraint mount");
            return false;
        }

        ViewGroup.LayoutParams buttonLp = cloneLayoutParams(powerLp);
        if (buttonLp == null) {
            return false;
        }

        buttonLp.width = resolveTouchSizePx(container.getContext(), powerKey);
        buttonLp.height = ViewGroup.LayoutParams.MATCH_PARENT;

        if (!configureConstraintButtonLayoutParams(
                buttonLp, centerLp, endToStartField, endToEndField, targetEndAnchorId, button.getId())) {
            return false;
        }

        container.addView(button, buttonLp);
        centerStrip.setLayoutParams(centerLp);
        container.requestLayout();
        Log.i(TAG, "Mounted button into ConstraintLayout header (center="
                + centerStrip.getClass().getSimpleName()
                + ", endAnchor=" + (targetEndAnchorId == powerId ? "power" : "endExtra")
                + ", endToStart=" + endToStartField.getName()
                + ", endToEnd=" + endToEndField.getName() + ")");
        return true;
    }

    static boolean configureConstraintButtonLayoutParams(
            ViewGroup.LayoutParams buttonLp,
            ViewGroup.LayoutParams centerLp,
            Field endToStartField,
            Field endToEndField,
            int targetEndAnchorId,
            int buttonId) {
        if (buttonLp == null || centerLp == null || endToStartField == null || endToEndField == null) {
            return false;
        }
        try {
            Field btnEndToStart = buttonLp.getClass().getField(endToStartField.getName());
            Field btnEndToEnd = buttonLp.getClass().getField(endToEndField.getName());
            btnEndToStart.setAccessible(true);
            btnEndToEnd.setAccessible(true);
            btnEndToStart.setInt(buttonLp, targetEndAnchorId);
            btnEndToEnd.setInt(buttonLp, -1);

            endToStartField.setAccessible(true);
            endToStartField.setInt(centerLp, buttonId);
            return true;
        } catch (Throwable err) {
            Log.w(TAG, "Failed applying constraint LP fields", err);
            return false;
        }
    }

    static Field findDifferentialZeroConstraintField(
            ViewGroup.LayoutParams powerLp, ViewGroup.LayoutParams centerLp) {
        if (powerLp == null || centerLp == null || powerLp.getClass() != centerLp.getClass()) {
            return null;
        }
        for (Field f : powerLp.getClass().getFields()) {
            if (f.getType() != int.class) {
                continue;
            }
            try {
                if (f.getInt(powerLp) == 0 && f.getInt(centerLp) == -1) {
                    return f;
                }
            } catch (Throwable ignored) {
                // Skip unreadable field.
            }
        }
        return null;
    }

    private static View findCenterStripView(ViewGroup container, int powerId, int endExtraKeyId) {
        View fallbackDivider = null;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            int id = child.getId();
            if (id == powerId || (endExtraKeyId != 0 && id == endExtraKeyId)) {
                continue;
            }
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            if (lp == null) {
                continue;
            }
            boolean anchoredToHeaderEnd = (endExtraKeyId != 0 && hasConstraintToTarget(lp, endExtraKeyId))
                    || hasConstraintToTarget(lp, powerId);
            if (!anchoredToHeaderEnd) {
                continue;
            }
            if (child.getClass() == FrameLayout.class) {
                // Plain FrameLayout in 0x7f0e0025 is only the candidate divider overlay; prefer
                // ManagedFrameLayout / LinearLayout center strip first.
                if (fallbackDivider == null) {
                    fallbackDivider = child;
                }
                continue;
            }
            return child;
        }
        return fallbackDivider;
    }

    private static boolean hasConstraintToTarget(ViewGroup.LayoutParams lp, int targetId) {
        return targetId > 0 && findIntFieldMatching(lp, targetId) != null;
    }

    static Field findIntFieldMatching(ViewGroup.LayoutParams lp, int value) {
        if (lp == null) {
            return null;
        }
        for (Field f : lp.getClass().getFields()) {
            if (f.getType() != int.class) {
                continue;
            }
            try {
                if (f.getInt(lp) == value) {
                    return f;
                }
            } catch (Throwable ignored) {
                // Skip unreadable field.
            }
        }
        return null;
    }

    private static ViewGroup.LayoutParams cloneLayoutParams(ViewGroup.LayoutParams source) {
        if (source == null) {
            return null;
        }
        try {
            Constructor<?> copyCtor = source.getClass().getConstructor(ViewGroup.LayoutParams.class);
            copyCtor.setAccessible(true);
            return (ViewGroup.LayoutParams) copyCtor.newInstance(source);
        } catch (Throwable err) {
            Log.w(TAG, "Failed cloning LayoutParams", err);
            return null;
        }
    }

    private static int resolveTouchSizePx(Context context, View powerKey) {
        int measured = powerKey.getWidth();
        if (measured > dp(context, 28) && measured < dp(context, 64)) {
            return measured;
        }
        if (powerKey.getLayoutParams() != null && powerKey.getLayoutParams().width > dp(context, 28)) {
            return powerKey.getLayoutParams().width;
        }
        return dp(context, 42);
    }

    private static FrameLayout buildButton(Context context) {
        FrameLayout btn = new FrameLayout(context);
        btn.setId(View.generateViewId());
        btn.setTag(BUTTON_TAG);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setContentDescription("AI Rewrite");

        int rippleColor = isNightMode(context)
                ? Color.argb(48, 255, 255, 255)
                : Color.argb(36, 0, 0, 0);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        btn.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask));

        SparklesIconView icon = new SparklesIconView(context);
        int iconSize = dp(context, 22);
        btn.addView(icon, new FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER));

        btn.setOnClickListener(v -> onRewriteClicked(btn));
        btn.setOnLongClickListener(v -> {
            maybePerformHaptic(v, HapticFeedbackConstants.LONG_PRESS);
            showQuickMenuDialog(btn);
            return true;
        });
        return btn;
    }

    private static void maybePerformHaptic(View view, int feedbackConstant) {
        if (view != null && PromptConfigStore.isHapticFeedbackEnabled(view.getContext())) {
            view.performHapticFeedback(feedbackConstant);
        }
    }

    private static void onRewriteClicked(FrameLayout btn) {
        maybePerformHaptic(btn, HapticFeedbackConstants.KEYBOARD_TAP);
        if (cancelPendingAutoSend()) {
            showToast(btn.getContext(), "Auto-send cancelled (text kept)");
            return;
        }
        if (AiRewriteSessionManager.isRequestActive()) {
            NativeRewriteBridge.cancelInFlight();
            setLoadingState(btn, false);
            return;
        }

        Context ctx = btn.getContext();
        PromptConfigStore.ActivePrompt prompt = PromptConfigStore.resolveActivePrompt(ctx);
        runRewriteWithInstruction(btn, prompt.instruction, true);
    }

    private static void runRewriteWithInstruction(
            FrameLayout btn, String instruction, boolean allowAutoSend) {
        if (btn == null || instruction == null || instruction.trim().isEmpty()) {
            return;
        }
        cancelPendingAutoSend();
        if (AiRewriteSessionManager.isRequestActive()) {
            NativeRewriteBridge.cancelInFlight();
        }

        AiRewriteSessionManager.CaptureResult capture = AiRewriteSessionManager.captureFullText();
        if (capture.snapshot == null) {
            showToast(btn.getContext(), capture.errorMessage);
            return;
        }

        Context ctx = btn.getContext();
        setLoadingState(btn, true);

        NativeRewriteBridge.executeRewrite(
                ctx,
                capture.snapshot,
                instruction,
                new NativeRewriteBridge.RewriteCallback() {
                    @Override
                    public void onSuccess(String rewrittenText) {
                        setLoadingState(btn, false);
                        boolean applied = AiRewriteSessionManager.applyRewriteResult(
                                capture.snapshot, rewrittenText);
                        if (!applied) {
                            showToast(ctx, "Text changed before rewrite completed");
                            return;
                        }
                        if (!allowAutoSend) {
                            return;
                        }
                        String autoSendMode = PromptConfigStore.readAutoSendMode(ctx);
                        if (!PromptConfigStore.AUTO_SEND_OFF.equals(autoSendMode)) {
                            scheduleAutoSendWithOptionalCancel(
                                    btn, capture.snapshot, autoSendMode);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        setLoadingState(btn, false);
                        showToast(ctx, message);
                    }

                    @Override
                    public void onCancelled() {
                        setLoadingState(btn, false);
                    }
                });
    }

    private static void scheduleAutoSendWithOptionalCancel(
            FrameLayout btn,
            AiRewriteSessionManager.TextSnapshot snapshot,
            String autoSendMode) {
        Context ctx = btn.getContext();
        int delayMs = PromptConfigStore.readAutoSendDelayMs(ctx);
        if (delayMs <= 0) {
            MAIN_HANDLER.postAtTime(() -> {
                pendingAutoSend = false;
                AiRewriteSessionManager.dispatchAutoSend(snapshot, autoSendMode);
            }, AUTO_SEND_TOKEN, SystemClock.uptimeMillis() + 50L);
            return;
        }

        pendingAutoSend = true;
        btn.setContentDescription("Tap to cancel auto-send");
        TextView countdownTv = showAutoSendCancelPopup(btn, delayMs);
        final long endElapsedMs = SystemClock.elapsedRealtime() + delayMs;
        final Runnable[] tickTask = new Runnable[1];
        tickTask[0] = () -> {
            if (!pendingAutoSend) {
                return;
            }
            long remainingMs = endElapsedMs - SystemClock.elapsedRealtime();
            if (remainingMs <= 0L) {
                cancelPendingAutoSend();
                AiRewriteSessionManager.dispatchAutoSend(snapshot, autoSendMode);
                return;
            }
            if (countdownTv != null) {
                countdownTv.setText(formatCountdownText(remainingMs));
            }
            long nextStep = Math.min(250L, remainingMs);
            MAIN_HANDLER.postAtTime(
                    tickTask[0], AUTO_SEND_TOKEN, SystemClock.uptimeMillis() + nextStep);
        };
        long firstStep = Math.min(250L, delayMs);
        MAIN_HANDLER.postAtTime(
                tickTask[0], AUTO_SEND_TOKEN, SystemClock.uptimeMillis() + firstStep);
    }

    private static String formatCountdownText(long remainingMs) {
        double secs = Math.max(0.1, Math.ceil(remainingMs / 100.0) / 10.0);
        return String.format(java.util.Locale.US, "Sending %.1fs · Cancel", secs);
    }

    private static TextView showAutoSendCancelPopup(FrameLayout btn, int delayMs) {
        try {
            if (btn == null || !btn.isAttachedToWindow() || btn.getWindowToken() == null) {
                return null;
            }
            Context ctx = btn.getContext();
            AiRewriteTheme.Palette pal = AiRewriteTheme.palette(ctx);

            LinearLayout chip = new LinearLayout(ctx);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setPadding(dp(ctx, 11), dp(ctx, 5), dp(ctx, 7), dp(ctx, 5));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(pal.accentContainer);
            bg.setCornerRadius(AiRewriteTheme.dpf(ctx, 18f));
            bg.setStroke(dp(ctx, 1), pal.accent);
            chip.setBackground(bg);
            chip.setElevation(AiRewriteTheme.dpf(ctx, 4f));

            TextView cancelTv = new TextView(ctx);
            cancelTv.setText(formatCountdownText(delayMs));
            cancelTv.setTextColor(pal.onAccentContainer);
            cancelTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            cancelTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            cancelTv.setClickable(true);
            cancelTv.setFocusable(true);
            cancelTv.setOnClickListener(v -> {
                maybePerformHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                cancelPendingAutoSend();
                showToast(ctx, "Auto-send cancelled");
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cLp.rightMargin = dp(ctx, 7);
            chip.addView(cancelTv, cLp);

            TextView undoTv = new TextView(ctx);
            undoTv.setText("Undo");
            undoTv.setTextColor(AiRewriteTheme.contrastOnAccent(pal.accent, pal.isDark));
            undoTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            undoTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            undoTv.setPadding(dp(ctx, 9), dp(ctx, 3), dp(ctx, 9), dp(ctx, 3));
            undoTv.setBackground(AiRewriteTheme.pillBackground(
                    ctx, pal.accent, Color.TRANSPARENT, pal.pressed, 12));
            undoTv.setClickable(true);
            undoTv.setFocusable(true);
            undoTv.setOnClickListener(v -> {
                maybePerformHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                cancelPendingAutoSend();
                AiRewriteSessionManager.UndoResult res = AiRewriteSessionManager.undoLastRewrite();
                showToast(ctx, res.ok ? "Undid rewrite & cancelled send" : res.errorMessage);
            });
            chip.addView(undoTv);

            PopupWindow popup = new PopupWindow(
                    chip,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    false);
            popup.setTouchable(true);
            popup.setOutsideTouchable(false);
            popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            pendingSendPopup = new WeakReference<>(popup);

            // Anchor inside Gboard's header strip (y >= loc[1]) so we never overlay the app's
            // input box above the keyboard while the user reads the rewritten text.
            int[] loc = new int[2];
            btn.getLocationInWindow(loc);
            int barH = btn.getHeight() > 0 ? btn.getHeight() : dp(ctx, 42);
            int yPos = Math.max(0, loc[1] + Math.max(dp(ctx, 2), (barH - dp(ctx, 32)) / 2));
            popup.showAtLocation(btn, Gravity.TOP | Gravity.START, dp(ctx, 8), yPos);
            return cancelTv;
        } catch (Throwable err) {
            Log.w(TAG, "Unable to show auto-send cancel popup", err);
            return null;
        }
    }

    private static void showQuickMenuDialog(View anchorView) {
        Context ctx = anchorView.getContext();
        IBinder token = anchorView.getWindowToken();
        if (token == null) {
            return;
        }

        AiRewriteTheme.Palette pal = AiRewriteTheme.palette(ctx);
        PromptConfigStore.ActivePrompt current = PromptConfigStore.resolveActivePrompt(ctx);
        List<PromptConfigStore.RamblerPrompt> ramblerPrompts =
                PromptConfigStore.readRamblerSavedPrompts(ctx);

        int dp8 = dp(ctx, 8);
        int dp12 = dp(ctx, 12);
        int dp14 = dp(ctx, 14);
        int dp16 = dp(ctx, 16);

        LinearLayout sheet = new LinearLayout(ctx);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp16, dp16, dp16, dp14);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(pal.background);
        sheetBg.setCornerRadius(AiRewriteTheme.dpf(ctx, 26f));
        sheetBg.setStroke(dp(ctx, 1), pal.stroke);
        sheet.setBackground(sheetBg);

        final AlertDialog[] dialogHolder = new AlertDialog[1];

        // Header row: Sparkle badge + Title + "All Settings" M3 pill button
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout badge = new FrameLayout(ctx);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(pal.accentContainer);
        badge.setBackground(circle);
        badge.addView(
                new AiRewriteTheme.VectorIconView(
                        ctx, AiRewriteTheme.IconType.SPARKLES, pal.onAccentContainer),
                new FrameLayout.LayoutParams(dp(ctx, 18), dp(ctx, 18), Gravity.CENTER));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(dp(ctx, 34), dp(ctx, 34));
        badgeLp.rightMargin = dp(ctx, 10);
        header.addView(badge, badgeLp);

        LinearLayout titleCol = new LinearLayout(ctx);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleTv = new TextView(ctx);
        titleTv.setText("One-Tap AI Rewrite");
        titleTv.setTextColor(pal.primary);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        titleTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        titleCol.addView(titleTv);

        TextView subTv = new TextView(ctx);
        String activeBackend = PromptConfigStore.readRewriteBackend(ctx);
        subTv.setText(PromptConfigStore.backendLabel(activeBackend) + " • " + current.label);
        subTv.setTextColor(pal.accent);
        subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        subTv.setSingleLine(true);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(subTv);
        header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout settingsBtn = new LinearLayout(ctx);
        settingsBtn.setOrientation(LinearLayout.HORIZONTAL);
        settingsBtn.setGravity(Gravity.CENTER_VERTICAL);
        settingsBtn.setPadding(dp12, dp(ctx, 7), dp12, dp(ctx, 7));
        settingsBtn.setBackground(AiRewriteTheme.pillBackground(
                ctx, pal.accentContainer, Color.TRANSPARENT, pal.pressed, 16));
        settingsBtn.setClickable(true);
        settingsBtn.setFocusable(true);
        settingsBtn.addView(
                new AiRewriteTheme.VectorIconView(
                        ctx, AiRewriteTheme.IconType.SETTINGS, pal.onAccentContainer),
                new LinearLayout.LayoutParams(dp(ctx, 15), dp(ctx, 15)));
        TextView settingsTv = new TextView(ctx);
        settingsTv.setText("Settings");
        settingsTv.setTextColor(pal.onAccentContainer);
        settingsTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        settingsTv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.leftMargin = dp(ctx, 5);
        settingsBtn.addView(settingsTv, stLp);
        settingsBtn.setOnClickListener(v -> {
            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
            AiRewriteSettingsActivity.launchFrom(ctx);
        });
        header.addView(settingsBtn);

        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headerLp.bottomMargin = dp12;
        sheet.addView(header, headerLp);

        // Quick Toggles Row (Auto-Send + Style Strength + Hide)
        LinearLayout togglesRow = new LinearLayout(ctx);
        togglesRow.setOrientation(LinearLayout.HORIZONTAL);

        String sendMode = PromptConfigStore.readAutoSendMode(ctx);
        boolean sendOn = !PromptConfigStore.AUTO_SEND_OFF.equals(sendMode);
        TextView sendPill = buildQuickPill(
                ctx,
                pal,
                sendOn ? "Auto-Send: ON" : "Auto-Send: OFF",
                sendOn);
        sendPill.setOnClickListener(v -> {
            String next = PromptConfigStore.toggleAutoSend(ctx);
            boolean nowOn = !PromptConfigStore.AUTO_SEND_OFF.equals(next);
            showToast(ctx, "After rewrite: " + PromptConfigStore.autoSendLabel(next));
            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
        });
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        spLp.rightMargin = dp(ctx, 6);
        togglesRow.addView(sendPill, spLp);

        String style = PromptConfigStore.readRewriteStyle(ctx);
        TextView stylePill = buildQuickPill(
                ctx, pal, PromptConfigStore.rewriteStyleLabel(style), true);
        stylePill.setOnClickListener(v -> {
            String next = PromptConfigStore.STYLE_REPHRASE.equals(style)
                    ? PromptConfigStore.STYLE_BALANCED
                    : PromptConfigStore.STYLE_BALANCED.equals(style)
                            ? PromptConfigStore.STYLE_LIGHT
                            : PromptConfigStore.STYLE_REPHRASE;
            PromptConfigStore.writeRewriteStyle(ctx, next);
            showToast(ctx, "Strength: " + PromptConfigStore.rewriteStyleLabel(next));
            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
        });
        LinearLayout.LayoutParams stpLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        stpLp.rightMargin = dp(ctx, 6);
        togglesRow.addView(stylePill, stpLp);

        TextView hidePill = buildQuickPill(ctx, pal, "Hide ✨", false);
        hidePill.setOnClickListener(v -> {
            PromptConfigStore.setButtonEnabled(ctx, false);
            refreshVisibility();
            showToast(ctx, "Hidden. Re-enable in Patches -> One-Tap AI Rewrite");
            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
        });
        togglesRow.addView(hidePill, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.bottomMargin = dp12;
        sheet.addView(togglesRow, trLp);

        // Undo Last Rewrite Banner (only shown when active field still matches last rewrite)
        AiRewriteSessionManager.LastRewriteRecord undoRecord =
                AiRewriteSessionManager.peekUndoRecord();
        if (undoRecord != null) {
            String preview = undoRecord.originalText.replaceAll("\\s+", " ").trim();
            if (preview.length() > 48) {
                preview = preview.substring(0, 48) + "…";
            }
            LinearLayout undoCard = new LinearLayout(ctx);
            undoCard.setOrientation(LinearLayout.VERTICAL);
            undoCard.setPadding(dp14, dp(ctx, 10), dp14, dp(ctx, 10));
            undoCard.setBackground(AiRewriteTheme.pillBackground(
                    ctx, pal.accentContainer, pal.accent, pal.pressed, 16));
            undoCard.setClickable(true);
            undoCard.setFocusable(true);

            TextView undoTitle = new TextView(ctx);
            undoTitle.setText("↩ Undo last rewrite");
            undoTitle.setTextColor(pal.onAccentContainer);
            undoTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            undoTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            undoCard.addView(undoTitle);

            TextView undoSub = new TextView(ctx);
            undoSub.setText("Restore: \"" + preview + "\"");
            undoSub.setTextColor(pal.onAccentContainer);
            undoSub.setAlpha(0.85f);
            undoSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            undoSub.setSingleLine(true);
            undoSub.setEllipsize(TextUtils.TruncateAt.END);
            undoCard.addView(undoSub);

            undoCard.setOnClickListener(v -> {
                cancelPendingAutoSend();
                AiRewriteSessionManager.UndoResult res =
                        AiRewriteSessionManager.undoLastRewrite();
                showToast(ctx, res.ok ? "Restored original text" : res.errorMessage);
                if (dialogHolder[0] != null) dialogHolder[0].dismiss();
            });
            LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            uLp.bottomMargin = dp12;
            sheet.addView(undoCard, uLp);
        }

        // One-Off Style Presets Grid (2 rows x 3 columns)
        List<PromptConfigStore.PresetPrompt> presets =
                PromptConfigStore.isQuickPresetsEnabled(ctx)
                        ? PromptConfigStore.readQuickPresets(ctx)
                        : java.util.Collections.emptyList();
        if (!presets.isEmpty()) {
            TextView presetLabel = new TextView(ctx);
            presetLabel.setText("Quick Style (1-tap rewrite · hold Translate to switch language)");
            presetLabel.setTextColor(pal.secondary);
            presetLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            LinearLayout.LayoutParams plLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            plLp.bottomMargin = dp(ctx, 6);
            sheet.addView(presetLabel, plLp);

            final boolean presetAutoSend = PromptConfigStore.isPresetAutoSendEnabled(ctx);
            final int cols = 3;
            for (int r = 0; r < presets.size(); r += cols) {
                LinearLayout row = new LinearLayout(ctx);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (int c = 0; c < cols; c++) {
                    int pIdx = r + c;
                    if (pIdx < presets.size()) {
                        PromptConfigStore.PresetPrompt preset = presets.get(pIdx);
                        TextView chip = buildQuickPill(ctx, pal, preset.label, false);
                        chip.setEllipsize(TextUtils.TruncateAt.END);
                        chip.setOnClickListener(v -> {
                            if (dialogHolder[0] != null) dialogHolder[0].dismiss();
                            FrameLayout targetBtn = anchorView instanceof FrameLayout
                                    ? (FrameLayout) anchorView
                                    : activeButton.get();
                            if (targetBtn != null) {
                                runRewriteWithInstruction(
                                        targetBtn, preset.instruction, presetAutoSend);
                            }
                        });
                        if ("translate".equals(preset.id)) {
                            chip.setOnLongClickListener(v -> {
                                maybePerformHaptic(v, HapticFeedbackConstants.LONG_PRESS);
                                String nextLang = PromptConfigStore.cycleTranslateLanguage(ctx);
                                chip.setText("Translate (" + nextLang + ")");
                                RamblerTtsAudioSynthesizer.prewarmActiveAndPresetsAsync(ctx);
                                showToast(ctx, "Translate language: " + nextLang);
                                return true;
                            });
                        }
                        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        if (c < cols - 1) {
                            cLp.rightMargin = dp(ctx, 6);
                        }
                        row.addView(chip, cLp);
                    } else {
                        View spacer = new View(ctx);
                        row.addView(spacer, new LinearLayout.LayoutParams(
                                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    }
                }
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rowLp.bottomMargin = (r + cols < presets.size()) ? dp(ctx, 6) : dp12;
                sheet.addView(row, rowLp);
            }
        }

        // Scrollable Prompt Cards
        ScrollView scroll = new ScrollView(ctx);
        LinearLayout listLayout = new LinearLayout(ctx);
        listLayout.setOrientation(LinearLayout.VERTICAL);

        int totalRows = 2 + ramblerPrompts.size();
        int idx = 0;

        addQuickPromptCard(
                listLayout,
                ctx,
                pal,
                "Auto: British English",
                PromptConfigStore.findBritishPrompt(ramblerPrompts) != null
                        ? "Uses your Rambler British prompt automatically"
                        : PromptConfigStore.DEFAULT_BRITISH_PROMPT,
                PromptConfigStore.MODE_AUTO_BRITISH.equals(current.mode),
                positionFor(idx++, totalRows),
                () -> {
                    PromptConfigStore.setAutoBritishMode(ctx);
                    showToast(ctx, "Active: Auto British English");
                    if (dialogHolder[0] != null) dialogHolder[0].dismiss();
                });

        for (PromptConfigStore.RamblerPrompt rp : ramblerPrompts) {
            boolean selected = PromptConfigStore.MODE_RAMBLER_ID.equals(current.mode)
                    && rp.id.equals(current.selectedRamblerId);
            String title = rp.label.isEmpty() ? rp.instruction : rp.label;
            addQuickPromptCard(
                    listLayout,
                    ctx,
                    pal,
                    "★ " + title,
                    rp.instruction,
                    selected,
                    positionFor(idx++, totalRows),
                    () -> {
                        PromptConfigStore.setRamblerPromptMode(ctx, rp.id);
                        showToast(ctx, "Selected: " + title);
                        if (dialogHolder[0] != null) dialogHolder[0].dismiss();
                    });
        }

        addQuickPromptCard(
                listLayout,
                ctx,
                pal,
                "Custom Prompt (edit…)",
                PromptConfigStore.readCustomPromptDraft(ctx),
                PromptConfigStore.MODE_CUSTOM.equals(current.mode),
                positionFor(idx, totalRows),
                () -> {
                    if (dialogHolder[0] != null) dialogHolder[0].dismiss();
                    showInlineCustomEditor(ctx, token, pal);
                });

        scroll.addView(listLayout);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, Math.min(280, 76 * Math.min(totalRows, 4))));
        sheet.addView(scroll, scLp);

        AlertDialog dialog = new AlertDialog.Builder(ctx)
                .setView(sheet)
                .create();
        dialogHolder[0] = dialog;
        Window win = dialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams lp = win.getAttributes();
            lp.token = token;
            lp.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
            lp.gravity = Gravity.BOTTOM;
            lp.y = dp8;
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            win.setAttributes(lp);
        }
        dialog.show();
    }

    private static TextView buildQuickPill(
            Context ctx, AiRewriteTheme.Palette pal, String text, boolean active) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setTextColor(active ? pal.onAccentContainer : pal.primary);
        tv.setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));
        tv.setBackground(AiRewriteTheme.pillBackground(
                ctx,
                active ? pal.accentContainer : pal.surface,
                active ? pal.accent : pal.stroke,
                pal.pressed,
                16));
        tv.setClickable(true);
        tv.setFocusable(true);
        return tv;
    }

    private static void addQuickPromptCard(
            LinearLayout parent,
            Context ctx,
            AiRewriteTheme.Palette pal,
            String title,
            String subtitle,
            boolean selected,
            AiRewriteTheme.CardPosition pos,
            Runnable onClick) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(ctx, 14), dp(ctx, 10), dp(ctx, 14), dp(ctx, 10));
        card.setBackground(AiRewriteTheme.groupedCardBackground(ctx, pal, pos, selected));
        card.setClickable(true);
        card.setFocusable(true);

        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextColor(selected ? pal.onAccentContainer : pal.primary);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        card.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView s = new TextView(ctx);
            s.setText(subtitle);
            s.setTextColor(selected ? pal.onAccentContainer : pal.secondary);
            s.setAlpha(selected ? 0.85f : 1f);
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            s.setMaxLines(2);
            s.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(s);
        }

        card.setOnClickListener(v -> onClick.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 3);
        parent.addView(card, lp);
    }

    private static void showInlineCustomEditor(
            Context ctx, IBinder token, AiRewriteTheme.Palette pal) {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(dp(ctx, 18), dp(ctx, 12), dp(ctx, 18), dp(ctx, 4));

        EditText input = new EditText(ctx);
        input.setText(PromptConfigStore.readCustomPromptDraft(ctx));
        input.setHint("Enter custom rewrite prompt...");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(2);
        input.setMaxLines(5);
        wrap.addView(input);

        AlertDialog dlg = new AlertDialog.Builder(ctx)
                .setTitle("Custom AI Rewrite Prompt")
                .setView(wrap)
                .setPositiveButton("Save & Use", (d, w) -> {
                    String text = input.getText() == null ? "" : input.getText().toString().trim();
                    if (text.isEmpty()) {
                        showToast(ctx, "Prompt cannot be empty");
                        return;
                    }
                    PromptConfigStore.setCustomPromptMode(ctx, text);
                    showToast(ctx, "Saved custom AI Rewrite prompt");
                })
                .setNegativeButton("Cancel", null)
                .create();
        Window win = dlg.getWindow();
        if (win != null) {
            WindowManager.LayoutParams lp = win.getAttributes();
            lp.token = token;
            lp.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
            win.setAttributes(lp);
        }
        dlg.show();
    }

    private static AiRewriteTheme.CardPosition positionFor(int idx, int total) {
        if (total <= 1) return AiRewriteTheme.CardPosition.SINGLE;
        if (idx == 0) return AiRewriteTheme.CardPosition.TOP;
        if (idx >= total - 1) return AiRewriteTheme.CardPosition.BOTTOM;
        return AiRewriteTheme.CardPosition.MIDDLE;
    }

    private static void setLoadingState(FrameLayout btn, boolean loading) {
        if (btn == null || btn.getChildCount() == 0) {
            return;
        }
        View child = btn.getChildAt(0);
        if (child instanceof SparklesIconView icon) {
            icon.setLoading(loading);
        }
        btn.setContentDescription(loading ? "Cancel AI Rewrite" : "AI Rewrite");
    }

    private static void updateButtonVisualState(FrameLayout btn) {
        InputMethodService service = activeService.get();
        boolean available = service != null
                && AiRewriteSessionManager.isRewriteAvailableForEditor(
                        service.getCurrentInputEditorInfo());
        btn.setAlpha(available ? 1.0f : 0.38f);
    }

    private static void syncButtonTint(FrameLayout btn, ViewGroup headerHolder) {
        if (btn == null || btn.getChildCount() == 0) {
            return;
        }
        if (!(btn.getChildAt(0) instanceof SparklesIconView icon)) {
            return;
        }
        Integer tint = findHeaderIconColor(headerHolder);
        if (tint == null) {
            tint = isNightMode(btn.getContext())
                    ? Color.parseColor("#E3E3E3")
                    : Color.parseColor("#444746");
        }
        icon.setColor(tint);
    }

    private static Integer findHeaderIconColor(View view) {
        if (view instanceof ImageView iv && iv.getVisibility() == View.VISIBLE) {
            ColorStateList list = iv.getImageTintList();
            if (list != null) {
                return list.getDefaultColor();
            }
            ColorFilter cf = iv.getColorFilter();
            if (cf instanceof PorterDuffColorFilter) {
                try {
                    Field colorField = cf.getClass().getDeclaredField("mColor");
                    colorField.setAccessible(true);
                    return colorField.getInt(cf);
                } catch (Throwable ignored) {
                    // Continue scanning.
                }
            }
            Drawable d = iv.getDrawable();
            if (d != null && d.getColorFilter() != null) {
                // Keep scanning for ColorStateList first.
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                Integer found = findHeaderIconColor(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static ViewGroup findHeaderHolder(View root, Context context) {
        int id = resolveResourceId(context, "keyboard_header_view_holder", cachedHeaderHolderId);
        if (id != 0) {
            cachedHeaderHolderId = id;
            View v = root.findViewById(id);
            if (v instanceof ViewGroup vg) {
                return vg;
            }
        }
        return null;
    }

    private static int resolveResourceId(Context context, String entryName, int cached) {
        if (cached != 0) {
            return cached;
        }
        if (context == null) {
            return 0;
        }
        int id = context.getResources().getIdentifier(entryName, "id", context.getPackageName());
        if (id == 0) {
            id = context.getResources().getIdentifier(
                    entryName, "id", "com.google.android.inputmethod.latin");
        }
        return id;
    }

    private static boolean isNightMode(Context context) {
        int mask = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    private static void showToast(Context context, String message) {
        if (context == null || message == null || message.trim().isEmpty()) {
            return;
        }
        Context app = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        MAIN_HANDLER.post(() -> Toast.makeText(app, message, Toast.LENGTH_SHORT).show());
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Crisp 24dp monochrome ✨ sparkles icon matching Gboard's header icon style. */
    private static final class SparklesIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private ValueAnimator pulseAnimator;
        private boolean loading;

        SparklesIconView(Context context) {
            super(context);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidate();
            }
        }

        void setLoading(boolean loading) {
            if (this.loading == loading) {
                return;
            }
            this.loading = loading;
            if (loading) {
                if (pulseAnimator == null) {
                    pulseAnimator = ValueAnimator.ofFloat(1.0f, 0.25f, 1.0f);
                    pulseAnimator.setDuration(900L);
                    pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
                    pulseAnimator.setInterpolator(new LinearInterpolator());
                    pulseAnimator.addUpdateListener(anim -> {
                        setAlpha((Float) anim.getAnimatedValue());
                        setRotation(anim.getAnimatedFraction() * 180f);
                    });
                }
                pulseAnimator.start();
            } else {
                if (pulseAnimator != null) {
                    pulseAnimator.cancel();
                }
                setAlpha(1.0f);
                setRotation(0f);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            if (pulseAnimator != null) {
                pulseAnimator.cancel();
            }
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            float s = Math.min(w, h) / 24.0f;
            drawStar(canvas, 10.2f * s, 12.6f * s, 6.8f * s, 2.0f * s);
            drawStar(canvas, 18.2f * s, 6.2f * s, 3.4f * s, 1.0f * s);
            drawStar(canvas, 17.8f * s, 17.8f * s, 2.4f * s, 0.75f * s);
        }

        private void drawStar(Canvas canvas, float cx, float cy, float outerR, float innerR) {
            path.reset();
            path.moveTo(cx, cy - outerR);
            path.lineTo(cx + innerR, cy - innerR);
            path.lineTo(cx + outerR, cy);
            path.lineTo(cx + innerR, cy + innerR);
            path.lineTo(cx, cy + outerR);
            path.lineTo(cx - innerR, cy + innerR);
            path.lineTo(cx - outerR, cy);
            path.lineTo(cx - innerR, cy - innerR);
            path.close();
            canvas.drawPath(path, paint);
        }
    }
}
