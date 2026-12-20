package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.inputmethodservice.InputMethodService;
import android.os.IBinder;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public final class GboardScriptChoiceDialog {
    static final int MAX_OPTIONS = 100, MAX_TITLE_CHARS = 200, MAX_OPTION_DISPLAY_CHARS = 200;
    static final long DEFAULT_WAIT_MS = 60_000L, MIN_WAIT_MS = 1_000L, MAX_WAIT_MS = 120_000L;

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
        ActiveSession(Object ownerToken) { this.ownerToken = ownerToken; }
        void cancelAndDismiss() {
            resolved.compareAndSet(false, true);
            latch.countDown();
            Dialog dialog = dialogRef.getAndSet(null);
            if (dialog != null) GboardTopRowUi.postToMain(GboardTopRowSwipeUiSafety.runnable("GboardScriptChoiceDialog dismiss", () -> {
                if (dialog.isShowing()) dialog.dismiss();
            }));
        }
    }

    private GboardScriptChoiceDialog() {}
    public static void setPresenterForTests(Presenter presenter) { testPresenter = presenter; }

    public static void dismissActiveAndCancel() {
        ActiveSession current;
        synchronized (LOCK) { current = activeSession; activeSession = null; }
        if (current != null) current.cancelAndDismiss();
    }

    public static boolean dismissIfOwner(Object ownerToken) {
        if (ownerToken == null) return false;
        ActiveSession matched = null;
        synchronized (LOCK) {
            if (activeSession != null && Objects.equals(activeSession.ownerToken, ownerToken)) { matched = activeSession; activeSession = null; }
        }
        if (matched != null) { matched.cancelAndDismiss(); return true; }
        return false;
    }

    static String showSingleChoiceSync(Context hostContext, String title, String[] rawOptions, int defaultIndex, long waitMs) {
        return showSingleChoiceSync(hostContext, title, rawOptions, defaultIndex, waitMs, null);
    }

    static String showSingleChoiceSync(Context hostContext, String title, String[] rawOptions, int defaultIndex, long waitMs, Object ownerToken) {
        String[] options = sanitizeOptions(rawOptions);
        if (options.length == 0) throw new IllegalArgumentException("showSingleChoice requires a non-empty options array");
        String safeTitle = sanitizeTitle(title, "Choose an option");
        int safeDefault = (defaultIndex >= 0 && defaultIndex < options.length) ? defaultIndex : -1;
        Presenter p = testPresenter;
        if (p != null) return p.showSingleChoice(safeTitle, options, safeDefault);
        return runChoiceDialogSync(hostContext, waitMs, ownerToken, new AtomicReference<>(null), (session, ref) ->
                showSingleChoiceOnMain(hostContext, session, safeTitle, options, safeDefault, ref), "GboardScriptChoiceDialog showSingleChoice");
    }

    static String[] showMultiChoiceSync(Context hostContext, String title, String[] rawOptions, int[] defaultSelectedIndices, long waitMs) {
        return showMultiChoiceSync(hostContext, title, rawOptions, defaultSelectedIndices, waitMs, null);
    }

    static String[] showMultiChoiceSync(Context hostContext, String title, String[] rawOptions, int[] defaultSelectedIndices, long waitMs, Object ownerToken) {
        String[] options = sanitizeOptions(rawOptions);
        if (options.length == 0) throw new IllegalArgumentException("showMultiChoice requires a non-empty options array");
        String safeTitle = sanitizeTitle(title, "Select options");
        boolean[] checked = new boolean[options.length];
        List<Integer> sanitizedDefaults = new ArrayList<>();
        if (defaultSelectedIndices != null) for (int idx : defaultSelectedIndices) {
            if (idx >= 0 && idx < options.length && !checked[idx]) { checked[idx] = true; sanitizedDefaults.add(idx); }
        }
        int[] normDefaults = new int[sanitizedDefaults.size()];
        for (int i = 0; i < sanitizedDefaults.size(); i++) normDefaults[i] = sanitizedDefaults.get(i);
        Presenter p = testPresenter;
        if (p != null) return p.showMultiChoice(safeTitle, options, normDefaults);
        return runChoiceDialogSync(hostContext, waitMs, ownerToken, new AtomicReference<>(null), (session, ref) ->
                showMultiChoiceOnMain(hostContext, session, safeTitle, options, checked, ref), "GboardScriptChoiceDialog showMultiChoice");
    }

    private interface MainPresenter<T> { void show(ActiveSession session, AtomicReference<T> resultRef); }

    private static <T> T runChoiceDialogSync(Context hostContext, long waitMs, Object ownerToken,
            AtomicReference<T> ref, MainPresenter<T> onMain, String opLabel) {
        if (hostContext == null || Looper.myLooper() == Looper.getMainLooper()) return null;
        GboardQuickJsFeature.cancelActiveToast();
        ActiveSession next = new ActiveSession(ownerToken), prev;
        synchronized (LOCK) { prev = activeSession; activeSession = next; }
        if (prev != null) prev.cancelAndDismiss();
        if (!GboardTopRowUi.postToMain(GboardTopRowSwipeUiSafety.runnable(opLabel, () -> {
            try { onMain.show(next, ref); } catch (Throwable f) { next.cancelAndDismiss(); throw f; }
        }))) { next.cancelAndDismiss(); return null; }
        long clamped = Math.max(MIN_WAIT_MS, Math.min(waitMs > 0L ? waitMs : DEFAULT_WAIT_MS, MAX_WAIT_MS));
        try { if (!next.latch.await(clamped, TimeUnit.MILLISECONDS)) next.cancelAndDismiss(); }
        catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); next.cancelAndDismiss(); }
        finally { synchronized (LOCK) { if (activeSession == next) activeSession = null; } }
        return ref.get();
    }

    private static void showSingleChoiceOnMain(Context ctx, ActiveSession session, String title,
            String[] options, int defaultIndex, AtomicReference<String> selectedRef) {
        ChoiceScaffold ui = createScaffold(ctx, session, title, "Tap an option");
        if (ui == null) return;
        for (int i = 0; i < options.length; i++) {
            final int idx = i; boolean def = (i == defaultIndex);
            LinearLayout row = buildOptionRow(ctx, ui.palette, def);
            row.addView(buildRadioIndicator(ctx, ui.palette, def));
            row.addView(buildOptionTextView(ctx, ui.palette, options[i], def));
            row.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardScriptChoiceDialog single item", v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                resolveAndDismiss(session, ui.dialog, () -> selectedRef.set(options[idx]));
            }));
            ui.listContainer.addView(row);
        }
        ui.cancelButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardScriptChoiceDialog single cancel", v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            resolveAndDismiss(session, ui.dialog, () -> selectedRef.set(null));
        }));
        attachAndShow(ui.dialog, ui.card, session, () -> selectedRef.set(null));
    }

    private static void showMultiChoiceOnMain(Context ctx, ActiveSession session, String title,
            String[] options, boolean[] checked, AtomicReference<String[]> selectedRef) {
        ChoiceScaffold ui = createScaffold(ctx, session, title, "Select one or more");
        if (ui == null) return;
        TextView confirmButton = buildTextActionButton(ctx, ui.palette, formatConfirmLabel(checked), true);
        for (int i = 0; i < options.length; i++) {
            final int idx = i;
            LinearLayout row = buildOptionRow(ctx, ui.palette, checked[i]);
            TextView checkbox = buildCheckboxIndicator(ctx, ui.palette, checked[i]);
            TextView label = buildOptionTextView(ctx, ui.palette, options[i], checked[i]);
            row.addView(checkbox); row.addView(label);
            row.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardScriptChoiceDialog multi item", v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                checked[idx] = !checked[idx];
                styleOptionRow(row, ctx, ui.palette, checked[idx]); styleCheckboxIndicator(checkbox, ctx, ui.palette, checked[idx]);
                label.setTextColor(checked[idx] ? ui.palette.textPrimary : ui.palette.textSecondary);
                label.setTypeface(null, checked[idx] ? Typeface.BOLD : Typeface.NORMAL);
                confirmButton.setText(formatConfirmLabel(checked));
            }));
            ui.listContainer.addView(row);
        }
        ui.cancelButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardScriptChoiceDialog multi cancel", v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            resolveAndDismiss(session, ui.dialog, () -> selectedRef.set(null));
        }));
        confirmButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardScriptChoiceDialog multi confirm", v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            List<String> chosen = new ArrayList<>();
            for (int i = 0; i < options.length; i++) if (checked[i]) chosen.add(options[i]);
            resolveAndDismiss(session, ui.dialog, () -> selectedRef.set(chosen.toArray(new String[0])));
        }));
        LinearLayout.LayoutParams cp = GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.leftMargin = dp(ctx, 8);
        ui.footer.addView(confirmButton, cp);
        attachAndShow(ui.dialog, ui.card, session, () -> selectedRef.set(null));
    }

    private static void resolveAndDismiss(ActiveSession session, Dialog dialog, Runnable setter) {
        if (session.resolved.compareAndSet(false, true)) { setter.run(); session.latch.countDown(); }
        if (dialog.isShowing()) dialog.dismiss();
    }

    private static final class ChoiceScaffold {
        final Dialog dialog; final Palette palette; final LinearLayout card, listContainer, footer; final TextView cancelButton;
        ChoiceScaffold(Dialog dialog, Palette palette, LinearLayout card, LinearLayout listContainer, LinearLayout footer, TextView cancelButton) {
            this.dialog = dialog; this.palette = palette; this.card = card;
            this.listContainer = listContainer; this.footer = footer; this.cancelButton = cancelButton;
        }
    }

    private static ChoiceScaffold createScaffold(Context ctx, ActiveSession session, String title, String subtitle) {
        if (session.resolved.get()) return null;
        Dialog dialog = createConfiguredDialog(ctx);
        if (dialog == null) { session.cancelAndDismiss(); return null; }
        Palette p = Palette.from(ctx);
        LinearLayout card = new LinearLayout(ctx); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(ctx, 18), dp(ctx, 18), dp(ctx, 18), dp(ctx, 14));
        card.setBackground(GboardTopRowUi.roundedBox(p.surface, p.outline, dp(ctx, 1), dp(ctx, 22)));
        card.setElevation(dp(ctx, 12));

        TextView tv = new TextView(ctx); tv.setText(title); tv.setTextColor(p.textPrimary);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f); tv.setTypeface(null, Typeface.BOLD);
        tv.setMaxLines(2); tv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(tv);

        TextView sv = new TextView(ctx); sv.setText(subtitle); sv.setTextColor(p.textMuted); sv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams sp = GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(ctx, 3));
        sp.bottomMargin = dp(ctx, 12); sv.setLayoutParams(sp); card.addView(sv);

        LinearLayout listContainer = new LinearLayout(ctx); listContainer.setOrientation(LinearLayout.VERTICAL);
        card.addView(wrapScrollable(ctx, listContainer));

        LinearLayout footer = new LinearLayout(ctx); footer.setOrientation(LinearLayout.HORIZONTAL); footer.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        footer.setLayoutParams(GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(ctx, 10)));
        TextView cancelButton = buildTextActionButton(ctx, p, "Cancel", false);
        footer.addView(cancelButton); card.addView(footer);
        return new ChoiceScaffold(dialog, p, card, listContainer, footer, cancelButton);
    }

    private static void attachAndShow(Dialog dialog, View contentView, ActiveSession session, Runnable onCancel) {
        dialog.setContentView(contentView); dialog.setCancelable(true); dialog.setCanceledOnTouchOutside(true);
        dialog.setOnDismissListener(GboardTopRowSwipeUiSafety.dismiss("GboardScriptChoiceDialog onDismiss", d -> {
            session.dialogRef.compareAndSet(dialog, null);
            if (session.resolved.compareAndSet(false, true)) { if (onCancel != null) onCancel.run(); session.latch.countDown(); }
        }));
        session.dialogRef.set(dialog);
        if (session.resolved.get()) { session.dialogRef.set(null); return; }
        try { dialog.show(); } catch (Throwable failure) { session.dialogRef.set(null); session.cancelAndDismiss(); }
    }

    private static Dialog createConfiguredDialog(Context rawContext) {
        InputMethodService ime = GboardTopRowUi.unwrapContext(rawContext, InputMethodService.class);
        Activity activity = ime == null ? GboardTopRowUi.unwrapContext(rawContext, Activity.class) : null;
        if (ime == null && (activity == null || activity.isFinishing() || activity.isDestroyed())) return null;
        Context dialogContext = ime != null ? ime : activity;
        IBinder imeToken = null;
        if (ime != null) {
            Dialog d = ime.getWindow(); Window w = d != null ? d.getWindow() : null; View decor = w != null ? w.getDecorView() : null;
            imeToken = decor != null ? decor.getWindowToken() : null;
            if (imeToken == null) return null;
        }
        Dialog dialog = new Dialog(dialogContext); dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = dialog.getWindow();
        if (window == null) return null;
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT)); window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        DisplayMetrics dm = dialogContext.getResources().getDisplayMetrics();
        WindowManager.LayoutParams lp = window.getAttributes();
        if (imeToken != null) {
            lp.token = imeToken; lp.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
            lp.flags |= WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM;
        }
        lp.width = Math.min(Math.max(dp(dialogContext, 260), dm.widthPixels - dp(dialogContext, 32)), dp(dialogContext, 384));
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT; lp.gravity = Gravity.CENTER; lp.dimAmount = 0.45f;
        window.setAttributes(lp);
        return dialog;
    }

    private static ScrollView wrapScrollable(Context ctx, View child) {
        int maxH = Math.max(dp(ctx, 180), Math.round(ctx.getResources().getDisplayMetrics().heightPixels * 0.48f));
        ScrollView sv = new ScrollView(ctx) {
            @Override protected void onMeasure(int wSpec, int hSpec) { super.onMeasure(wSpec, MeasureSpec.makeMeasureSpec(maxH, MeasureSpec.AT_MOST)); }
        };
        sv.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        sv.addView(child, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    private static LinearLayout buildOptionRow(Context ctx, Palette p, boolean selected) {
        LinearLayout row = new LinearLayout(ctx); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(ctx, 46)); row.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        row.setClickable(true); row.setFocusable(true);
        LinearLayout.LayoutParams lp = GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 6); row.setLayoutParams(lp);
        styleOptionRow(row, ctx, p, selected);
        return row;
    }

    private static void styleOptionRow(LinearLayout row, Context ctx, Palette p, boolean selected) {
        row.setBackground(GboardTopRowUi.ripplePill(selected ? p.itemSelectedBg : p.itemBg,
                selected ? p.accent : p.itemBorder, dp(ctx, 1), dp(ctx, 14), p.ripple));
    }

    private static View buildRadioIndicator(Context ctx, Palette p, boolean selected) {
        int size = dp(ctx, 20);
        LinearLayout outer = new LinearLayout(ctx); outer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = GboardTopRowUi.lp(size, size); lp.rightMargin = dp(ctx, 12); outer.setLayoutParams(lp);
        GradientDrawable ring = new GradientDrawable(); ring.setShape(GradientDrawable.OVAL); ring.setColor(Color.TRANSPARENT);
        ring.setStroke(dp(ctx, 2), selected ? p.accent : p.indicatorStroke); outer.setBackground(ring);
        if (selected) {
            View dot = new View(ctx); dot.setLayoutParams(GboardTopRowUi.lp(dp(ctx, 10), dp(ctx, 10)));
            GradientDrawable dotBg = new GradientDrawable(); dotBg.setShape(GradientDrawable.OVAL); dotBg.setColor(p.accent);
            dot.setBackground(dotBg); outer.addView(dot);
        }
        return outer;
    }

    private static TextView buildCheckboxIndicator(Context ctx, Palette p, boolean checked) {
        int size = dp(ctx, 20);
        TextView box = new TextView(ctx); box.setGravity(Gravity.CENTER);
        box.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); box.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams lp = GboardTopRowUi.lp(size, size); lp.rightMargin = dp(ctx, 12); box.setLayoutParams(lp);
        styleCheckboxIndicator(box, ctx, p, checked);
        return box;
    }

    private static void styleCheckboxIndicator(TextView box, Context ctx, Palette p, boolean checked) {
        GradientDrawable shape = new GradientDrawable(); shape.setCornerRadius(dp(ctx, 6));
        shape.setColor(checked ? p.accent : Color.TRANSPARENT);
        shape.setStroke(dp(ctx, checked ? 1 : 2), checked ? p.accent : p.indicatorStroke);
        box.setText(checked ? "✓" : ""); if (checked) box.setTextColor(p.onAccent); box.setBackground(shape);
    }

    private static TextView buildOptionTextView(Context ctx, Palette p, String text, boolean emphasized) {
        TextView v = new TextView(ctx);
        v.setText(text.length() > MAX_OPTION_DISPLAY_CHARS ? text.substring(0, MAX_OPTION_DISPLAY_CHARS) + "…" : text);
        v.setTextColor(emphasized ? p.textPrimary : p.textSecondary); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        v.setTypeface(null, emphasized ? Typeface.BOLD : Typeface.NORMAL); v.setMaxLines(3); v.setEllipsize(TextUtils.TruncateAt.END);
        v.setLayoutParams(GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return v;
    }

    private static TextView buildTextActionButton(Context ctx, Palette p, String label, boolean primary) {
        TextView b = new TextView(ctx); b.setText(label); b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f); b.setTypeface(null, Typeface.BOLD);
        b.setGravity(Gravity.CENTER); b.setPadding(dp(ctx, 18), dp(ctx, 10), dp(ctx, 18), dp(ctx, 10)); b.setClickable(true); b.setFocusable(true);
        b.setTextColor(primary ? p.onAccent : p.textMuted);
        b.setBackground(GboardTopRowUi.ripplePill(primary ? p.accent : Color.TRANSPARENT, Color.TRANSPARENT, 0, dp(ctx, 20), p.ripple));
        return b;
    }

    private static String formatConfirmLabel(boolean[] checked) {
        int count = 0; if (checked != null) for (boolean item : checked) if (item) count++;
        return count > 0 ? "Confirm (" + count + ")" : "Confirm";
    }

    static String[] sanitizeOptions(String[] raw) {
        if (raw == null || raw.length == 0) return new String[0];
        String[] out = new String[Math.min(raw.length, MAX_OPTIONS)];
        for (int i = 0; i < out.length; i++) out[i] = raw[i] != null ? raw[i] : "";
        return out;
    }

    static String sanitizeTitle(String title, String fallback) {
        if (title == null || title.trim().isEmpty()) return fallback;
        String t = title.trim();
        return t.length() > MAX_TITLE_CHARS ? t.substring(0, MAX_TITLE_CHARS) + "…" : t;
    }

    private static int dp(Context context, int value) { return GboardTopRowUi.dp(context, value); }

    private static final class Palette {
        final int surface, outline, textPrimary, textSecondary, textMuted, accent, onAccent, itemBg, itemSelectedBg, itemBorder, indicatorStroke, ripple;
        private Palette(int surface, int outline, int textPrimary, int textSecondary, int textMuted, int accent,
                int onAccent, int itemBg, int itemSelectedBg, int itemBorder, int indicatorStroke, int ripple) {
            this.surface = surface; this.outline = outline; this.textPrimary = textPrimary; this.textSecondary = textSecondary;
            this.textMuted = textMuted; this.accent = accent; this.onAccent = onAccent; this.itemBg = itemBg;
            this.itemSelectedBg = itemSelectedBg; this.itemBorder = itemBorder; this.indicatorStroke = indicatorStroke; this.ripple = ripple;
        }
        static Palette from(Context ctx) {
            return GboardTopRowUi.isNight(ctx)
                    ? new Palette(0xFF141C2B, 0xFF283A56, 0xFFF1F5F9, 0xFFD6E0EE, 0xFF94A3B8, 0xFF38BDF8, 0xFF061322, 0xFF1A2538, 0xFF16324B, 0xFF26354D, 0xFF64748B, 0x3338BDF8)
                    : new Palette(0xFFFFFFFF, 0xFFD8E1EC, 0xFF0F172A, 0xFF1E293B, 0xFF64748B, 0xFF1A73E8, 0xFFFFFFFF, 0xFFF4F7FB, 0xFFE6F0FD, 0xFFE2E8F0, 0xFF94A3B8, 0x221A73E8);
        }
    }
}
