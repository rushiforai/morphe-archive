package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Lightweight, theme-aware native selection dialog for QuickJS Snippets &amp; Scripts
 * ({@code showSingleChoice} and {@code showMultiChoice}).
 *
 * <p>Attaches safely to either an active {@link InputMethodService} window (using
 * {@link WindowManager.LayoutParams#TYPE_APPLICATION_ATTACHED_DIALOG}) or an {@link Activity}
 * (when testing scripts inside Settings), blocks the QuickJS worker thread until the user
 * picks or cancels, and cleanly unblocks with {@code null} if the IME hides or times out.
 */
public final class GboardScriptChoiceDialog {
    static final int MAX_OPTIONS = 100;
    static final int MAX_TITLE_CHARS = 200;
    static final int MAX_OPTION_DISPLAY_CHARS = 200;
    static final long DEFAULT_WAIT_MS = 60_000L;
    static final long MIN_WAIT_MS = 1_000L;
    static final long MAX_WAIT_MS = 120_000L;

    public interface Presenter {
        String showSingleChoice(String title, String[] options, int defaultIndex);

        String[] showMultiChoice(String title, String[] options, int[] defaultSelectedIndices);
    }

    private static final Object LOCK = new Object();
    private static volatile Presenter testPresenter;
    private static ActiveSession activeSession;

    private static final class ActiveSession {
        final Object ownerToken;
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicBoolean resolved = new AtomicBoolean(false);
        final AtomicReference<Dialog> dialogRef = new AtomicReference<>();

        ActiveSession(Object ownerToken) {
            this.ownerToken = ownerToken;
        }

        void cancelAndDismiss() {
            resolved.compareAndSet(false, true);
            latch.countDown();
            Dialog dialog = dialogRef.getAndSet(null);
            if (dialog != null) {
                postToMain(GboardTopRowSwipeUiSafety.runnable(
                        "GboardScriptChoiceDialog dismiss",
                        () -> {
                            if (dialog.isShowing()) {
                                dialog.dismiss();
                            }
                        }));
            }
        }
    }

    private GboardScriptChoiceDialog() {
    }

    public static void setPresenterForTests(Presenter presenter) {
        testPresenter = presenter;
    }

    public static void dismissActiveAndCancel() {
        ActiveSession current;
        synchronized (LOCK) {
            current = activeSession;
            activeSession = null;
        }
        if (current != null) {
            current.cancelAndDismiss();
        }
    }

    public static boolean dismissIfOwner(Object ownerToken) {
        if (ownerToken == null) {
            return false;
        }
        ActiveSession matched = null;
        synchronized (LOCK) {
            if (activeSession != null && Objects.equals(activeSession.ownerToken, ownerToken)) {
                matched = activeSession;
                activeSession = null;
            }
        }
        if (matched != null) {
            matched.cancelAndDismiss();
            return true;
        }
        return false;
    }

    static String showSingleChoiceSync(
            Context hostContext,
            String title,
            String[] rawOptions,
            int defaultIndex,
            long waitMs) {
        return showSingleChoiceSync(hostContext, title, rawOptions, defaultIndex, waitMs, null);
    }

    static String showSingleChoiceSync(
            Context hostContext,
            String title,
            String[] rawOptions,
            int defaultIndex,
            long waitMs,
            Object ownerToken) {
        String[] options = sanitizeOptions(rawOptions);
        if (options.length == 0) {
            throw new IllegalArgumentException("showSingleChoice requires a non-empty options array");
        }
        String safeTitle = sanitizeTitle(title, "Choose an option");
        int safeDefault = (defaultIndex >= 0 && defaultIndex < options.length) ? defaultIndex : -1;

        Presenter presenter = testPresenter;
        if (presenter != null) {
            return presenter.showSingleChoice(safeTitle, options, safeDefault);
        }
        if (hostContext == null || Looper.myLooper() == Looper.getMainLooper()) {
            return null;
        }

        GboardQuickJsFeature.cancelActiveToast();
        ActiveSession session = beginSession(ownerToken);
        AtomicReference<String> selectedRef = new AtomicReference<>(null);
        if (!postToMain(GboardTopRowSwipeUiSafety.runnable(
                "GboardScriptChoiceDialog showSingleChoice",
                () -> {
                    try {
                        showSingleChoiceOnMain(
                                hostContext, session, safeTitle, options, safeDefault, selectedRef);
                    } catch (Throwable failure) {
                        session.cancelAndDismiss();
                        throw failure;
                    }
                }))) {
            session.cancelAndDismiss();
            return null;
        }

        awaitSession(session, waitMs);
        return selectedRef.get();
    }

    static String[] showMultiChoiceSync(
            Context hostContext,
            String title,
            String[] rawOptions,
            int[] defaultSelectedIndices,
            long waitMs) {
        return showMultiChoiceSync(
                hostContext, title, rawOptions, defaultSelectedIndices, waitMs, null);
    }

    static String[] showMultiChoiceSync(
            Context hostContext,
            String title,
            String[] rawOptions,
            int[] defaultSelectedIndices,
            long waitMs,
            Object ownerToken) {
        String[] options = sanitizeOptions(rawOptions);
        if (options.length == 0) {
            throw new IllegalArgumentException("showMultiChoice requires a non-empty options array");
        }
        String safeTitle = sanitizeTitle(title, "Select options");
        boolean[] initialChecked = new boolean[options.length];
        List<Integer> sanitizedDefaults = new ArrayList<>();
        if (defaultSelectedIndices != null) {
            for (int index : defaultSelectedIndices) {
                if (index >= 0 && index < options.length && !initialChecked[index]) {
                    initialChecked[index] = true;
                    sanitizedDefaults.add(index);
                }
            }
        }
        int[] normalizedDefaults = new int[sanitizedDefaults.size()];
        for (int i = 0; i < sanitizedDefaults.size(); i++) {
            normalizedDefaults[i] = sanitizedDefaults.get(i);
        }

        Presenter presenter = testPresenter;
        if (presenter != null) {
            return presenter.showMultiChoice(safeTitle, options, normalizedDefaults);
        }
        if (hostContext == null || Looper.myLooper() == Looper.getMainLooper()) {
            return null;
        }

        GboardQuickJsFeature.cancelActiveToast();
        ActiveSession session = beginSession(ownerToken);
        AtomicReference<String[]> selectedRef = new AtomicReference<>(null);
        if (!postToMain(GboardTopRowSwipeUiSafety.runnable(
                "GboardScriptChoiceDialog showMultiChoice",
                () -> {
                    try {
                        showMultiChoiceOnMain(
                                hostContext, session, safeTitle, options, initialChecked, selectedRef);
                    } catch (Throwable failure) {
                        session.cancelAndDismiss();
                        throw failure;
                    }
                }))) {
            session.cancelAndDismiss();
            return null;
        }

        awaitSession(session, waitMs);
        return selectedRef.get();
    }

    private static ActiveSession beginSession(Object ownerToken) {
        ActiveSession next = new ActiveSession(ownerToken);
        ActiveSession previous;
        synchronized (LOCK) {
            previous = activeSession;
            activeSession = next;
        }
        if (previous != null) {
            previous.cancelAndDismiss();
        }
        return next;
    }

    private static void awaitSession(ActiveSession session, long waitMs) {
        long clampedWait = Math.max(MIN_WAIT_MS, Math.min(waitMs > 0L ? waitMs : DEFAULT_WAIT_MS,
                MAX_WAIT_MS));
        try {
            boolean finished = session.latch.await(clampedWait, TimeUnit.MILLISECONDS);
            if (!finished) {
                session.cancelAndDismiss();
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            session.cancelAndDismiss();
        } finally {
            synchronized (LOCK) {
                if (activeSession == session) {
                    activeSession = null;
                }
            }
        }
    }

    private static void showSingleChoiceOnMain(
            Context hostContext,
            ActiveSession session,
            String title,
            String[] options,
            int defaultIndex,
            AtomicReference<String> selectedRef) {
        if (session.resolved.get()) {
            return;
        }
        Dialog dialog = createConfiguredDialog(hostContext);
        if (dialog == null) {
            session.cancelAndDismiss();
            return;
        }
        Palette palette = Palette.from(hostContext);
        LinearLayout card = buildCardRoot(hostContext, palette);
        card.addView(buildTitleView(hostContext, palette, title));
        card.addView(buildSubtitleView(hostContext, palette, "Tap an option"));

        LinearLayout listContainer = new LinearLayout(hostContext);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        for (int index = 0; index < options.length; index++) {
            final int optionIndex = index;
            final String optionText = options[index];
            boolean isDefault = (index == defaultIndex);
            LinearLayout row = buildOptionRow(hostContext, palette, isDefault);
            View radio = buildRadioIndicator(hostContext, palette, isDefault);
            row.addView(radio);
            row.addView(buildOptionTextView(hostContext, palette, optionText, isDefault));
            row.setOnClickListener(GboardTopRowSwipeUiSafety.click(
                    "GboardScriptChoiceDialog single item",
                    view -> {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        if (session.resolved.compareAndSet(false, true)) {
                            selectedRef.set(options[optionIndex]);
                            session.latch.countDown();
                        }
                        if (dialog.isShowing()) {
                            dialog.dismiss();
                        }
                    }));
            listContainer.addView(row);
        }

        card.addView(wrapScrollable(hostContext, listContainer));

        LinearLayout footer = buildFooterRow(hostContext);
        TextView cancelButton = buildTextActionButton(hostContext, palette, "Cancel", false);
        cancelButton.setOnClickListener(GboardTopRowSwipeUiSafety.click(
                "GboardScriptChoiceDialog single cancel",
                view -> {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    if (session.resolved.compareAndSet(false, true)) {
                        selectedRef.set(null);
                        session.latch.countDown();
                    }
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }));
        footer.addView(cancelButton);
        card.addView(footer);

        attachAndShow(dialog, card, session, () -> selectedRef.set(null));
    }

    private static void showMultiChoiceOnMain(
            Context hostContext,
            ActiveSession session,
            String title,
            String[] options,
            boolean[] checked,
            AtomicReference<String[]> selectedRef) {
        if (session.resolved.get()) {
            return;
        }
        Dialog dialog = createConfiguredDialog(hostContext);
        if (dialog == null) {
            session.cancelAndDismiss();
            return;
        }
        Palette palette = Palette.from(hostContext);
        LinearLayout card = buildCardRoot(hostContext, palette);
        card.addView(buildTitleView(hostContext, palette, title));
        card.addView(buildSubtitleView(hostContext, palette, "Select one or more"));

        LinearLayout listContainer = new LinearLayout(hostContext);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        TextView confirmButton = buildTextActionButton(hostContext, palette,
                formatConfirmLabel(checked), true);

        for (int index = 0; index < options.length; index++) {
            final int optionIndex = index;
            final String optionText = options[index];
            LinearLayout row = buildOptionRow(hostContext, palette, checked[index]);
            TextView checkbox = buildCheckboxIndicator(hostContext, palette, checked[index]);
            TextView label = buildOptionTextView(hostContext, palette, optionText, checked[index]);
            row.addView(checkbox);
            row.addView(label);
            row.setOnClickListener(GboardTopRowSwipeUiSafety.click(
                    "GboardScriptChoiceDialog multi item",
                    view -> {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        checked[optionIndex] = !checked[optionIndex];
                        styleOptionRow(row, hostContext, palette, checked[optionIndex]);
                        styleCheckboxIndicator(checkbox, hostContext, palette, checked[optionIndex]);
                        label.setTextColor(checked[optionIndex]
                                ? palette.textPrimary : palette.textSecondary);
                        label.setTypeface(null,
                                checked[optionIndex] ? Typeface.BOLD : Typeface.NORMAL);
                        confirmButton.setText(formatConfirmLabel(checked));
                    }));
            listContainer.addView(row);
        }

        card.addView(wrapScrollable(hostContext, listContainer));

        LinearLayout footer = buildFooterRow(hostContext);
        TextView cancelButton = buildTextActionButton(hostContext, palette, "Cancel", false);
        cancelButton.setOnClickListener(GboardTopRowSwipeUiSafety.click(
                "GboardScriptChoiceDialog multi cancel",
                view -> {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    if (session.resolved.compareAndSet(false, true)) {
                        selectedRef.set(null);
                        session.latch.countDown();
                    }
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }));
        confirmButton.setOnClickListener(GboardTopRowSwipeUiSafety.click(
                "GboardScriptChoiceDialog multi confirm",
                view -> {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    List<String> chosen = new ArrayList<>();
                    for (int i = 0; i < options.length; i++) {
                        if (checked[i]) {
                            chosen.add(options[i]);
                        }
                    }
                    if (session.resolved.compareAndSet(false, true)) {
                        selectedRef.set(chosen.toArray(new String[0]));
                        session.latch.countDown();
                    }
                    if (dialog.isShowing()) {
                        dialog.dismiss();
                    }
                }));
        footer.addView(cancelButton);
        LinearLayout.LayoutParams confirmParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        confirmParams.leftMargin = dp(hostContext, 8);
        footer.addView(confirmButton, confirmParams);
        card.addView(footer);

        attachAndShow(dialog, card, session, () -> selectedRef.set(null));
    }

    private static void attachAndShow(
            Dialog dialog,
            View contentView,
            ActiveSession session,
            Runnable onCancel) {
        dialog.setContentView(contentView);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        dialog.setOnDismissListener(GboardTopRowSwipeUiSafety.dismiss(
                "GboardScriptChoiceDialog onDismiss",
                d -> {
                    session.dialogRef.compareAndSet(dialog, null);
                    if (session.resolved.compareAndSet(false, true)) {
                        if (onCancel != null) {
                            onCancel.run();
                        }
                        session.latch.countDown();
                    }
                }));
        session.dialogRef.set(dialog);
        if (session.resolved.get()) {
            session.dialogRef.set(null);
            return;
        }
        try {
            dialog.show();
        } catch (Throwable failure) {
            session.dialogRef.set(null);
            session.cancelAndDismiss();
        }
    }

    private static Dialog createConfiguredDialog(Context rawContext) {
        InputMethodService ime = unwrapInputMethodService(rawContext);
        Activity activity = ime == null ? unwrapActivity(rawContext) : null;
        if (ime == null && (activity == null || activity.isFinishing() || activity.isDestroyed())) {
            return null;
        }
        Context dialogContext = ime != null ? ime : activity;
        IBinder imeToken = null;
        if (ime != null) {
            Dialog imeDialog = ime.getWindow();
            Window imeWindow = imeDialog != null ? imeDialog.getWindow() : null;
            View decorView = imeWindow != null ? imeWindow.getDecorView() : null;
            imeToken = decorView != null ? decorView.getWindowToken() : null;
            if (imeToken == null) {
                return null;
            }
        }
        Dialog dialog = new Dialog(dialogContext);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = dialog.getWindow();
        if (window == null) {
            return null;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        DisplayMetrics dm = dialogContext.getResources().getDisplayMetrics();
        int maxWidth = Math.min(Math.max(dp(dialogContext, 260), dm.widthPixels - dp(dialogContext, 32)),
                dp(dialogContext, 384));
        WindowManager.LayoutParams lp = window.getAttributes();
        if (imeToken != null) {
            lp.token = imeToken;
            lp.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
            lp.flags |= WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM;
        }
        lp.width = maxWidth;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.gravity = Gravity.CENTER;
        lp.dimAmount = 0.45f;
        window.setAttributes(lp);
        return dialog;
    }

    private static LinearLayout buildCardRoot(Context context, Palette palette) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int padH = dp(context, 18);
        int padTop = dp(context, 18);
        int padBottom = dp(context, 14);
        card.setPadding(padH, padTop, padH, padBottom);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(palette.surface);
        bg.setCornerRadius(dp(context, 22));
        bg.setStroke(dp(context, 1), palette.outline);
        card.setBackground(bg);
        card.setElevation(dp(context, 12));
        return card;
    }

    private static TextView buildTitleView(Context context, Palette palette, String title) {
        TextView view = new TextView(context);
        view.setText(title);
        view.setTextColor(palette.textPrimary);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        view.setTypeface(null, Typeface.BOLD);
        view.setMaxLines(2);
        view.setEllipsize(TextUtils.TruncateAt.END);
        return view;
    }

    private static TextView buildSubtitleView(Context context, Palette palette, String subtitle) {
        TextView view = new TextView(context);
        view.setText(subtitle);
        view.setTextColor(palette.textMuted);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, 3);
        params.bottomMargin = dp(context, 12);
        view.setLayoutParams(params);
        return view;
    }

    private static ScrollView wrapScrollable(Context context, View child) {
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        int maxHeight = Math.max(dp(context, 180), Math.round(dm.heightPixels * 0.48f));
        ScrollView scrollView = new ScrollView(context) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int capped = MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST);
                super.onMeasure(widthMeasureSpec, capped);
            }
        };
        scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scrollView.addView(child, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scrollView;
    }

    private static LinearLayout buildOptionRow(Context context, Palette palette, boolean selected) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 46));
        row.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(context, 6);
        row.setLayoutParams(params);
        styleOptionRow(row, context, palette, selected);
        return row;
    }

    private static void styleOptionRow(
            LinearLayout row, Context context, Palette palette, boolean selected) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(selected ? palette.itemSelectedBg : palette.itemBg);
        shape.setCornerRadius(dp(context, 14));
        shape.setStroke(dp(context, 1), selected ? palette.accent : palette.itemBorder);
        row.setBackground(new RippleDrawable(
                ColorStateList.valueOf(palette.ripple), shape, null));
    }

    private static View buildRadioIndicator(Context context, Palette palette, boolean selected) {
        int size = dp(context, 20);
        LinearLayout outer = new LinearLayout(context);
        outer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams outerParams = new LinearLayout.LayoutParams(size, size);
        outerParams.rightMargin = dp(context, 12);
        outer.setLayoutParams(outerParams);
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColor(Color.TRANSPARENT);
        ring.setStroke(dp(context, 2), selected ? palette.accent : palette.indicatorStroke);
        outer.setBackground(ring);
        if (selected) {
            View dot = new View(context);
            int dotSize = dp(context, 10);
            dot.setLayoutParams(new LinearLayout.LayoutParams(dotSize, dotSize));
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(palette.accent);
            dot.setBackground(dotBg);
            outer.addView(dot);
        }
        return outer;
    }

    private static TextView buildCheckboxIndicator(
            Context context, Palette palette, boolean checked) {
        int size = dp(context, 20);
        TextView box = new TextView(context);
        box.setGravity(Gravity.CENTER);
        box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        box.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.rightMargin = dp(context, 12);
        box.setLayoutParams(params);
        styleCheckboxIndicator(box, context, palette, checked);
        return box;
    }

    private static void styleCheckboxIndicator(
            TextView box, Context context, Palette palette, boolean checked) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(context, 6));
        if (checked) {
            shape.setColor(palette.accent);
            shape.setStroke(dp(context, 1), palette.accent);
            box.setText("✓");
            box.setTextColor(palette.onAccent);
        } else {
            shape.setColor(Color.TRANSPARENT);
            shape.setStroke(dp(context, 2), palette.indicatorStroke);
            box.setText("");
        }
        box.setBackground(shape);
    }

    private static TextView buildOptionTextView(
            Context context, Palette palette, String text, boolean emphasized) {
        TextView view = new TextView(context);
        String display = text.length() > MAX_OPTION_DISPLAY_CHARS
                ? text.substring(0, MAX_OPTION_DISPLAY_CHARS) + "…"
                : text;
        view.setText(display);
        view.setTextColor(emphasized ? palette.textPrimary : palette.textSecondary);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        view.setTypeface(null, emphasized ? Typeface.BOLD : Typeface.NORMAL);
        view.setMaxLines(3);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return view;
    }

    private static LinearLayout buildFooterRow(Context context) {
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, 10);
        footer.setLayoutParams(params);
        return footer;
    }

    private static TextView buildTextActionButton(
            Context context, Palette palette, String label, boolean primary) {
        TextView button = new TextView(context);
        button.setText(label);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        button.setTypeface(null, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(context, 18), dp(context, 10), dp(context, 18), dp(context, 10));
        button.setClickable(true);
        button.setFocusable(true);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(context, 20));
        if (primary) {
            shape.setColor(palette.accent);
            button.setTextColor(palette.onAccent);
        } else {
            shape.setColor(Color.TRANSPARENT);
            button.setTextColor(palette.textMuted);
        }
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(palette.ripple), shape, null));
        return button;
    }

    private static String formatConfirmLabel(boolean[] checked) {
        int count = 0;
        if (checked != null) {
            for (boolean item : checked) {
                if (item) {
                    count++;
                }
            }
        }
        return count > 0 ? "Confirm (" + count + ")" : "Confirm";
    }

    static String[] sanitizeOptions(String[] rawOptions) {
        if (rawOptions == null || rawOptions.length == 0) {
            return new String[0];
        }
        int limit = Math.min(rawOptions.length, MAX_OPTIONS);
        List<String> out = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            String item = rawOptions[i];
            out.add(item != null ? item : "");
        }
        return out.toArray(new String[0]);
    }

    static String sanitizeTitle(String title, String fallback) {
        if (title == null || title.trim().isEmpty()) {
            return fallback;
        }
        String trimmed = title.trim();
        return trimmed.length() > MAX_TITLE_CHARS
                ? trimmed.substring(0, MAX_TITLE_CHARS) + "…"
                : trimmed;
    }

    private static InputMethodService unwrapInputMethodService(Context context) {
        Context current = context;
        for (int depth = 0; depth < 8 && current != null; depth++) {
            if (current instanceof InputMethodService service) {
                return service;
            }
            if (current instanceof ContextWrapper wrapper) {
                Context base = wrapper.getBaseContext();
                if (base == current) {
                    break;
                }
                current = base;
            } else {
                break;
            }
        }
        return null;
    }

    private static Activity unwrapActivity(Context context) {
        Context current = context;
        for (int depth = 0; depth < 8 && current != null; depth++) {
            if (current instanceof Activity activity) {
                return activity;
            }
            if (current instanceof ContextWrapper wrapper) {
                Context base = wrapper.getBaseContext();
                if (base == current) {
                    break;
                }
                current = base;
            } else {
                break;
            }
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static boolean postToMain(Runnable action) {
        if (action == null) {
            return false;
        }
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper == null) {
            return false;
        }
        if (Looper.myLooper() == mainLooper) {
            action.run();
            return true;
        }
        return new Handler(mainLooper).post(action);
    }

    private static final class Palette {
        final int surface;
        final int outline;
        final int textPrimary;
        final int textSecondary;
        final int textMuted;
        final int accent;
        final int onAccent;
        final int itemBg;
        final int itemSelectedBg;
        final int itemBorder;
        final int indicatorStroke;
        final int ripple;

        private Palette(int surface, int outline, int textPrimary, int textSecondary,
                int textMuted, int accent, int onAccent, int itemBg, int itemSelectedBg,
                int itemBorder, int indicatorStroke, int ripple) {
            this.surface = surface;
            this.outline = outline;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.textMuted = textMuted;
            this.accent = accent;
            this.onAccent = onAccent;
            this.itemBg = itemBg;
            this.itemSelectedBg = itemSelectedBg;
            this.itemBorder = itemBorder;
            this.indicatorStroke = indicatorStroke;
            this.ripple = ripple;
        }

        static Palette from(Context context) {
            boolean dark = (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (dark) {
                return new Palette(
                        0xFF141C2B,
                        0xFF283A56,
                        0xFFF1F5F9,
                        0xFFD6E0EE,
                        0xFF94A3B8,
                        0xFF38BDF8,
                        0xFF061322,
                        0xFF1A2538,
                        0xFF16324B,
                        0xFF26354D,
                        0xFF64748B,
                        0x3338BDF8);
            }
            return new Palette(
                    0xFFFFFFFF,
                    0xFFD8E1EC,
                    0xFF0F172A,
                    0xFF1E293B,
                    0xFF64748B,
                    0xFF1A73E8,
                    0xFFFFFFFF,
                    0xFFF4F7FB,
                    0xFFE6F0FD,
                    0xFFE2E8F0,
                    0xFF94A3B8,
                    0x221A73E8);
        }
    }
}
