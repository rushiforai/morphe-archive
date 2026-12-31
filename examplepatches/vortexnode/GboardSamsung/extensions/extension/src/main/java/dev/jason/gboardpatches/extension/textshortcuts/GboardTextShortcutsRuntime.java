package dev.jason.gboardpatches.extension.textshortcuts;

import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Real-time Samsung Keyboard-style case-sensitive Text Shortcuts engine:
 * - Shows a clickable Samsung-style pill in the top suggestion strip when typing a shortcut.
 * - Optional Space/punctuation auto-expand with one-tap Backspace undo.
 * - Quick overlay dialog launched directly from the Gboard Access Points grid/bar.
 */
public final class GboardTextShortcutsRuntime {
    private static final String SUGGESTION_CHIP_TAG = "gboard_text_shortcut_suggestion_chip";
    private static final long UNDO_WINDOW_MS = 6000L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile WeakReference<InputMethodService> activeServiceRef = new WeakReference<>(null);
    private static volatile WeakReference<ViewGroup> candidatesHostRef = new WeakReference<>(null);
    private static volatile boolean passwordFieldActive;
    private static volatile String lastExpandedText;
    private static volatile String lastOriginalShortcut;
    private static volatile long lastExpansionTimeMs;
    private static volatile boolean pendingQuickAddDialog;

    public static boolean consumePendingQuickAddDialog() {
        boolean pending = pendingQuickAddDialog;
        pendingQuickAddDialog = false;
        return pending;
    }

    private GboardTextShortcutsRuntime() {
    }

    public static void onInputSessionStarted(Object inputMethodService, EditorInfo editorInfo) {
        if (inputMethodService instanceof InputMethodService ims) {
            activeServiceRef = new WeakReference<>(ims);
            dev.jason.gboardpatches.extension.clipboard.GboardClipboardSearchButton
                    .maybeConsumePendingPaste(ims);
        }
        GboardTextShortcutsQuickAddOverlay.dismissIfShowing();
        passwordFieldActive = isPasswordEditor(editorInfo);
        clearUndoState();
        hideSuggestionChip();
    }

    public static void onSoftKeyBound(View softKeyView) {
        if (softKeyView == null || passwordFieldActive) {
            return;
        }
        if (activeServiceRef.get() == null) {
            InputMethodService ims = resolveInputMethodService(softKeyView.getContext());
            if (ims != null) {
                activeServiceRef = new WeakReference<>(ims);
            }
        }
        ViewGroup candidatesHost = findCandidatesAreaHost(softKeyView);
        if (candidatesHost != null) {
            candidatesHostRef = new WeakReference<>(candidatesHost);
            scheduleSuggestionRefresh();
        }
    }

    private static InputMethodService resolveInputMethodService(Context context) {
        Context current = context;
        for (int depth = 0; depth < 12 && current != null; depth++) {
            if (current instanceof InputMethodService ims) {
                return ims;
            }
            if (current instanceof ContextWrapper wrapper) {
                current = wrapper.getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    public static boolean maybeHandleInputEvent(
            InputMethodService service,
            String actionTypeName,
            String pressText,
            int selectedCode) {
        if (service == null) {
            return false;
        }
        activeServiceRef = new WeakReference<>(service);
        if (passwordFieldActive || GboardTextShortcutsQuickAddOverlay.isActive()) {
            hideSuggestionChip();
            return false;
        }
        if (actionTypeName != null && !"PRESS".equals(actionTypeName)) {
            return false;
        }
        GboardTextShortcutsSettings.Snapshot snapshot =
                GboardTextShortcutsSettings.readSnapshot(service);
        if (!snapshot.enabled || snapshot.shortcutToPhrase.isEmpty()) {
            hideSuggestionChip();
            return false;
        }

        if (lastExpandedText != null
                && SystemClock.uptimeMillis() - lastExpansionTimeMs <= UNDO_WINDOW_MS) {
            logDiag("undoWindow event action=" + actionTypeName
                    + " code=" + selectedCode
                    + " press=" + pressText
                    + " isBackspace=" + isBackspaceEvent(selectedCode, pressText));
        }

        if (isBackspaceEvent(selectedCode, pressText)) {
            if (snapshot.autoExpandsOnSpace()
                    && maybeUndoLastExpansion(service.getCurrentInputConnection())) {
                hideSuggestionChip();
                return true;
            }
            scheduleSuggestionRefresh();
            return false;
        }

        if (snapshot.autoExpandsOnSpace()) {
            String trigger = resolveTriggerText(pressText, selectedCode);
            if (trigger != null) {
                InputConnection ic = service.getCurrentInputConnection();
                if (ic != null && tryExpandBeforeCursor(ic, snapshot, trigger)) {
                    hideSuggestionChip();
                    return true;
                }
            }
        }

        // Gboard emits internal negative non-character PRESS events (e.g. -10181, press=null)
        // shortly after text commits; do not wipe the Backspace undo state for them.
        if (selectedCode < 0 && pressText == null) {
            return false;
        }

        clearUndoState();
        if (snapshot.showsSuggestionChip()) {
            scheduleSuggestionRefresh();
        } else {
            hideSuggestionChip();
        }
        return false;
    }

    private static boolean tryExpandBeforeCursor(
            InputConnection ic,
            GboardTextShortcutsSettings.Snapshot snapshot,
            String trigger) {
        try {
            if (hasActiveSelection(ic)) {
                return false;
            }
            int lookback = Math.max(snapshot.maxShortcutLength + 2, 16);
            CharSequence before = ic.getTextBeforeCursor(lookback, 0);
            String token = extractTrailingToken(before);
            if (token == null || token.isEmpty()) {
                return false;
            }
            String phrase = snapshot.shortcutToPhrase.get(token);
            if (phrase == null) {
                return false;
            }
            String replacement = phrase + trigger;
            boolean deleted = false;
            boolean replaced = false;
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                deleted = ic.deleteSurroundingText(token.length(), 0);
                if (deleted) {
                    replaced = ic.commitText(replacement, 1);
                }
            } finally {
                ic.endBatchEdit();
            }
            logDiag("expand tokenLen=" + token.length()
                    + " triggerCode=" + (trigger.isEmpty() ? -1 : (int) trigger.charAt(0))
                    + " replacementLen=" + replacement.length()
                    + " deleted=" + deleted
                    + " replaced=" + replaced);
            if (!replaced) {
                return false;
            }
            lastExpandedText = replacement;
            lastOriginalShortcut = token;
            lastExpansionTimeMs = SystemClock.uptimeMillis();
            return true;
        } catch (Throwable failure) {
            logDiag("expand failed: " + failure.getClass().getSimpleName());
            return false;
        }
    }

    private static void scheduleSuggestionRefresh() {
        MAIN_HANDLER.post(GboardTextShortcutsRuntime::refreshSuggestionChip);
    }

    public static void refreshSuggestionChip() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN_HANDLER.post(GboardTextShortcutsRuntime::refreshSuggestionChip);
            return;
        }
        InputMethodService service = activeServiceRef.get();
        ViewGroup host = candidatesHostRef.get();
        if (service == null || host == null || !host.isAttachedToWindow() || passwordFieldActive) {
            hideSuggestionChip();
            return;
        }
        GboardTextShortcutsSettings.Snapshot snapshot =
                GboardTextShortcutsSettings.readSnapshot(service);
        if (!snapshot.enabled || !snapshot.showsSuggestionChip() || snapshot.shortcutToPhrase.isEmpty()) {
            hideSuggestionChip();
            return;
        }
        InputConnection ic = service.getCurrentInputConnection();
        if (ic == null) {
            hideSuggestionChip();
            return;
        }
        CharSequence before;
        try {
            if (hasActiveSelection(ic)) {
                hideSuggestionChip();
                return;
            }
            before = ic.getTextBeforeCursor(Math.max(snapshot.maxShortcutLength + 2, 16), 0);
        } catch (Throwable ignored) {
            hideSuggestionChip();
            return;
        }
        String token = extractTrailingToken(before);
        if (token == null || token.isEmpty()) {
            hideSuggestionChip();
            return;
        }
        String phrase = snapshot.shortcutToPhrase.get(token);
        if (phrase == null) {
            hideSuggestionChip();
            return;
        }
        showSuggestionChip(service, host, token, phrase);
    }

    private static void showSuggestionChip(
            InputMethodService service, ViewGroup host, String shortcut, String phrase) {
        ViewGroup overlayParent = resolveOverlayParent(host);
        if (overlayParent == null) {
            return;
        }
        TextView chip = findChipInParent(overlayParent);
        boolean wasHidden = (chip == null || chip.getVisibility() != View.VISIBLE);
        if (chip == null) {
            chip = buildSuggestionChipView(service);
            if (overlayParent instanceof FrameLayout) {
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER);
                lp.leftMargin = dp(service, 4);
                lp.rightMargin = dp(service, 4);
                overlayParent.addView(chip, lp);
            } else {
                overlayParent.addView(chip, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
            }
        }
        setSiblingCandidatesAlpha(overlayParent, chip, 0f);
        styleSuggestionChip(chip, service, host);
        chip.setText(phrase.replace('\n', ' ').trim());
        chip.setVisibility(View.VISIBLE);
        chip.bringToFront();
        if (wasHidden) {
            chip.animate().cancel();
            chip.setAlpha(0f);
            chip.animate().alpha(1f).setDuration(140L).start();
        }
        chip.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            InputConnection ic = service.getCurrentInputConnection();
            if (ic != null) {
                try {
                    if (!hasActiveSelection(ic)) {
                        CharSequence before = ic.getTextBeforeCursor(shortcut.length(), 0);
                        if (before != null && shortcut.equals(before.toString())) {
                            ic.beginBatchEdit();
                            try {
                                ic.finishComposingText();
                                if (ic.deleteSurroundingText(shortcut.length(), 0)) {
                                    ic.commitText(phrase, 1);
                                }
                            } finally {
                                ic.endBatchEdit();
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            hideSuggestionChip();
        });
    }

    private static void hideSuggestionChip() {
        ViewGroup host = candidatesHostRef.get();
        if (host == null) {
            return;
        }
        ViewGroup overlayParent = resolveOverlayParent(host);
        if (overlayParent == null) {
            return;
        }
        TextView chip = findChipInParent(overlayParent);
        if (chip != null) {
            chip.animate().cancel();
            chip.setVisibility(View.GONE);
            setSiblingCandidatesAlpha(overlayParent, chip, 1f);
        }
    }

    private static void setSiblingCandidatesAlpha(ViewGroup parent, View chip, float alpha) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child != chip) {
                child.setAlpha(alpha);
            }
        }
    }

    private static ViewGroup resolveOverlayParent(ViewGroup candidatesHost) {
        if (candidatesHost instanceof FrameLayout) {
            return candidatesHost;
        }
        if (candidatesHost.getParent() instanceof FrameLayout parentFrame) {
            return parentFrame;
        }
        return candidatesHost;
    }

    private static TextView findChipInParent(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (SUGGESTION_CHIP_TAG.equals(child.getTag()) && child instanceof TextView tv) {
                return tv;
            }
        }
        return null;
    }

    private static TextView buildSuggestionChipView(Context context) {
        TextView chip = new TextView(context);
        chip.setTag(SUGGESTION_CHIP_TAG);
        chip.setSingleLine(true);
        chip.setEllipsize(TextUtils.TruncateAt.END);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(context, 12), dp(context, 4), dp(context, 12), dp(context, 4));
        return chip;
    }

    private static void styleSuggestionChip(TextView chip, Context context, View anchor) {
        boolean dark = isDarkTheme(context, anchor);
        boolean frosted = isFrostedGlassActive(context);
        if (frosted) {
            GradientDrawable pill = new GradientDrawable();
            pill.setShape(GradientDrawable.RECTANGLE);
            pill.setCornerRadius(dp(context, 18));
            pill.setColor(dark ? 0xB81E2026 : 0xD9FFFFFF);
            chip.setBackground(pill);
            chip.setTextColor(dark ? 0xFF7AB8FF : 0xFF0062CC);
            if (chip.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
                int vMargin = dp(context, 4);
                mlp.topMargin = vMargin;
                mlp.bottomMargin = vMargin;
                mlp.leftMargin = dp(context, 8);
                mlp.rightMargin = dp(context, 8);
            }
        } else {
            chip.setBackgroundColor(Color.TRANSPARENT);
            chip.setTextColor(dark ? 0xFF68A8FF : 0xFF0381FE);
            if (chip.getLayoutParams() instanceof ViewGroup.MarginLayoutParams mlp) {
                mlp.topMargin = 0;
                mlp.bottomMargin = 0;
                mlp.leftMargin = dp(context, 4);
                mlp.rightMargin = dp(context, 4);
            }
        }
    }

    private static boolean isFrostedGlassActive(Context context) {
        try {
            return GboardFrostedGlassSettings.readEnabled(
                    GboardPatchesSettings.openPreferences(context, GboardPatchesSettings.PREF_FILE));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static ViewGroup findCandidatesAreaHost(View softKeyView) {
        boolean isCandidate = hasTagContaining(softKeyView, ".for-candidate-key")
                || hasTagContaining(softKeyView, ".candidates-area");
        View current = softKeyView;
        ViewGroup candidateContainer = null;
        for (int depth = 0; depth < 6 && current != null; depth++) {
            if (current.getParent() instanceof ViewGroup parent) {
                if (hasTagContaining(parent, ".for-candidate-key")) {
                    isCandidate = true;
                }
                String cls = parent.getClass().getSimpleName();
                if (cls != null && cls.contains("Candidate")) {
                    isCandidate = true;
                }
                if (hasTagContaining(parent, ".candidates-area")) {
                    isCandidate = true;
                    candidateContainer = parent;
                }
                if (isCandidate && parent instanceof FrameLayout) {
                    return parent;
                }
                current = parent;
            } else {
                break;
            }
        }
        return isCandidate ? candidateContainer : null;
    }

    private static boolean hasTagContaining(View view, String fragment) {
        Object tag = view == null ? null : view.getTag();
        return tag instanceof String s && s.contains(fragment);
    }

    /**
     * Opens the quick Text Shortcuts manager dialog directly over the keyboard inside any app.
     */
    public static void showQuickOverlayDialog(Context fallbackContext) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN_HANDLER.post(() -> showQuickOverlayDialog(fallbackContext));
            return;
        }
        InputMethodService service = activeServiceRef.get();
        if (service != null && GboardTextShortcutsQuickAddOverlay.showOrToggle(service)) {
            return;
        }
        logDiag("quickAdd falling back to activity (servicePresent=" + (service != null) + ")");
        Context ctx = service != null ? service : fallbackContext;
        if (ctx == null) {
            return;
        }
        try {
            Intent intent = new Intent(ctx, GboardTextShortcutsQuickAddActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_NO_ANIMATION
                    | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
            ctx.startActivity(intent);
        } catch (Throwable ignored) {
            pendingQuickAddDialog = true;
            openFullSettings(ctx);
        }
    }

    private static void showAttachedQuickDialog(InputMethodService service, IBinder token) {
        boolean dark = (service.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int themeRes = dark
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;

        LinearLayout root = new LinearLayout(service);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(service, 16);
        root.setPadding(pad, dp(service, 10), pad, dp(service, 6));

        // Quick Add fields
        EditText shortcutInput = new EditText(service);
        shortcutInput.setSingleLine(true);
        shortcutInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        shortcutInput.setHint(text(service, R.string.gboard_text_shortcuts_field_shortcut_hint));
        root.addView(shortcutInput);

        EditText phraseInput = new EditText(service);
        phraseInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        phraseInput.setMinLines(1);
        phraseInput.setMaxLines(4);
        phraseInput.setHint(text(service, R.string.gboard_text_shortcuts_field_phrase_hint));
        root.addView(phraseInput);

        LinearLayout actionBar = new LinearLayout(service);
        actionBar.setOrientation(LinearLayout.HORIZONTAL);
        actionBar.setGravity(Gravity.END);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.topMargin = dp(service, 6);
        barLp.bottomMargin = dp(service, 8);

        Button pasteBtn = new Button(service);
        pasteBtn.setText(text(service, R.string.gboard_text_shortcuts_from_clipboard));
        pasteBtn.setOnClickListener(v -> {
            String clip = readClipboardText(service);
            if (!clip.isEmpty()) {
                phraseInput.setText(clip);
                phraseInput.setSelection(clip.length());
            }
        });
        actionBar.addView(pasteBtn);

        Button addBtn = new Button(service);
        addBtn.setText(text(service, R.string.gboard_text_shortcuts_save));
        actionBar.addView(addBtn);
        root.addView(actionBar, barLp);

        ScrollView scroll = new ScrollView(service);
        LinearLayout listContainer = new LinearLayout(service);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(service, 210));
        root.addView(scroll, scrollLp);

        AlertDialog dialog = new AlertDialog.Builder(service, themeRes)
                .setTitle(text(service, R.string.gboard_text_shortcuts_title))
                .setView(root)
                .setNeutralButton(text(service, R.string.gboard_text_shortcuts_open_settings),
                        (d, w) -> openFullSettings(service))
                .setNegativeButton(text(service, R.string.gboard_patches_dialog_cancel), null)
                .create();

        Runnable[] rebuildList = new Runnable[1];
        rebuildList[0] = () -> {
            listContainer.removeAllViews();
            List<GboardTextShortcutsSettings.Entry> entries =
                    GboardTextShortcutsSettings.readEntries(service);
            if (entries.isEmpty()) {
                TextView empty = new TextView(service);
                empty.setText(text(service, R.string.gboard_text_shortcuts_empty_summary));
                empty.setPadding(dp(service, 4), dp(service, 8), dp(service, 4), dp(service, 8));
                empty.setAlpha(0.75f);
                listContainer.addView(empty);
                return;
            }
            for (GboardTextShortcutsSettings.Entry entry : entries) {
                LinearLayout row = new LinearLayout(service);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(service, 6), dp(service, 8), dp(service, 6), dp(service, 8));

                LinearLayout textCol = new LinearLayout(service);
                textCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                TextView title = new TextView(service);
                title.setText(entry.shortcut);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                TextView sub = new TextView(service);
                sub.setText(entry.phrase.replace('\n', ' ').trim());
                sub.setSingleLine(true);
                sub.setEllipsize(TextUtils.TruncateAt.END);
                sub.setAlpha(0.75f);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                textCol.addView(title);
                textCol.addView(sub);
                textCol.setOnClickListener(v -> {
                    InputConnection ic = service.getCurrentInputConnection();
                    if (ic != null) {
                        ic.commitText(entry.phrase, 1);
                    }
                    dialog.dismiss();
                });
                row.addView(textCol, colLp);

                Button editBtn = new Button(service);
                editBtn.setText("\u270E");
                editBtn.setMinimumWidth(0);
                editBtn.setMinWidth(0);
                editBtn.setOnClickListener(v -> {
                    shortcutInput.setText(entry.shortcut);
                    phraseInput.setText(entry.phrase);
                    shortcutInput.requestFocus();
                });
                row.addView(editBtn);

                Button delBtn = new Button(service);
                delBtn.setText("\u2715");
                delBtn.setMinimumWidth(0);
                delBtn.setMinWidth(0);
                delBtn.setOnClickListener(v -> {
                    GboardTextShortcutsSettings.deleteEntry(service, entry.shortcut);
                    rebuildList[0].run();
                });
                row.addView(delBtn);

                listContainer.addView(row);
            }
        };

        addBtn.setOnClickListener(v -> {
            String s = shortcutInput.getText() == null ? "" : shortcutInput.getText().toString().trim();
            String p = phraseInput.getText() == null ? "" : phraseInput.getText().toString();
            if (GboardTextShortcutsSettings.upsertEntry(service, null, s, p)) {
                shortcutInput.setText("");
                phraseInput.setText("");
                rebuildList[0].run();
            }
        });

        rebuildList[0].run();

        Window window = dialog.getWindow();
        if (window != null) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.token = token;
            lp.type = WindowManager.LayoutParams.TYPE_APPLICATION_ATTACHED_DIALOG;
            window.setAttributes(lp);
            window.addFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        }
        dialog.show();
    }

    private static IBinder resolveImeWindowToken(InputMethodService service) {
        if (service == null || service.getWindow() == null || service.getWindow().getWindow() == null) {
            return null;
        }
        View decor = service.getWindow().getWindow().getDecorView();
        return decor != null ? decor.getWindowToken() : null;
    }

    static void openFullSettings(Context context) {
        try {
            java.util.ArrayList<String> navPath = new java.util.ArrayList<>(2);
            navPath.add("dev.jason.gboardpatches.extension.keyboard.GboardKeyboardToolsSettingsGroupFeature");
            navPath.add(GboardTextShortcutsSettingsFeature.class.getName());
            Intent intent = new Intent(context, GboardPatchesSettingsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (pendingQuickAddDialog) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            }
            intent.putStringArrayListExtra(
                    GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH, navPath);
            context.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private static String readClipboardText(Context context) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                    && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence text = cm.getPrimaryClip().getItemAt(0).coerceToText(context);
                return text == null ? "" : text.toString();
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static boolean isDarkTheme(Context context, View view) {
        TextView sample = findSampleCandidateTextView(view);
        if (sample != null) {
            int tc = sample.getCurrentTextColor();
            if (Color.alpha(tc) > 128) {
                return Color.luminance(tc) > 0.5f;
            }
        }
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static TextView findSampleCandidateTextView(View view) {
        if (view == null || SUGGESTION_CHIP_TAG.equals(view.getTag())) {
            return null;
        }
        if (view instanceof TextView tv && tv.getText() != null && tv.getText().length() > 0) {
            return tv;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findSampleCandidateTextView(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int dp(Context context, int dp) {
        return Math.max(1, Math.round(dp * context.getResources().getDisplayMetrics().density));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }

    private static boolean maybeUndoLastExpansion(InputConnection ic) {
        String expanded = lastExpandedText;
        String original = lastOriginalShortcut;
        long ts = lastExpansionTimeMs;
        clearUndoState();
        if (ic == null || expanded == null || original == null) {
            return false;
        }
        if (SystemClock.uptimeMillis() - ts > UNDO_WINDOW_MS) {
            return false;
        }
        try {
            boolean hasSelection = hasActiveSelection(ic);
            if (hasSelection) {
                logDiag("undo skip: activeSelection");
                return false;
            }
            CharSequence before = ic.getTextBeforeCursor(expanded.length(), 0);
            boolean matches = before != null && expanded.equals(before.toString());
            if (!matches) {
                logDiag("undo skip: mismatch expectedLen=" + expanded.length()
                        + " beforeLen=" + (before == null ? -1 : before.length())
                        + " expectedTail='" + tail(expanded) + "'"
                        + " beforeTail='" + (before == null ? "null" : tail(before.toString())) + "'");
                return false;
            }
            boolean deleted = false;
            boolean committed = false;
            ic.beginBatchEdit();
            try {
                ic.finishComposingText();
                deleted = ic.deleteSurroundingText(expanded.length(), 0);
                if (deleted) {
                    committed = ic.commitText(original, 1);
                }
            } finally {
                ic.endBatchEdit();
            }
            logDiag("undo deleted=" + deleted + " committed=" + committed);
            return deleted;
        } catch (Throwable failure) {
            logDiag("undo failed: " + failure.getClass().getSimpleName());
            return false;
        }
    }

    private static String tail(String text) {
        if (text == null) {
            return "";
        }
        int len = text.length();
        return len <= 8 ? text : text.substring(len - 8);
    }

    private static void logDiag(String message) {
        if (!dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.isEnabled()) {
            return;
        }
        dev.jason.gboardpatches.extension.diagnostics.GboardLogManager
                .log("TextShortcuts", message);
    }

    private static boolean hasActiveSelection(InputConnection ic) {
        CharSequence selected = ic.getSelectedText(0);
        return selected != null && selected.length() > 0;
    }

    private static void clearUndoState() {
        lastExpandedText = null;
        lastOriginalShortcut = null;
        lastExpansionTimeMs = 0L;
    }

    public static boolean isBackspaceEvent(String pressText, int selectedCode) {
        return isBackspaceEvent(selectedCode, pressText);
    }

    public static boolean isBackspaceEvent(int selectedCode, String pressText) {
        return selectedCode == KeyEvent.KEYCODE_DEL || selectedCode == -10000;
    }

    public static String resolveTriggerText(String pressText, int selectedCode) {
        if (selectedCode == KeyEvent.KEYCODE_SPACE || " ".equals(pressText)) {
            return " ";
        }
        if (pressText != null && pressText.length() == 1) {
            char c = pressText.charAt(0);
            if (c == '.' || c == ',' || c == '!' || c == '?' || c == ';' || c == ':') {
                return pressText;
            }
        }
        return null;
    }

    public static String extractTrailingToken(CharSequence textBeforeCursor) {
        if (textBeforeCursor == null || textBeforeCursor.length() == 0) {
            return null;
        }
        int end = textBeforeCursor.length();
        int start = end;
        while (start > 0 && !Character.isWhitespace(textBeforeCursor.charAt(start - 1))) {
            start--;
        }
        if (start == end) {
            return null;
        }
        return textBeforeCursor.subSequence(start, end).toString();
    }

    public static boolean isPasswordEditor(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return false;
        }
        int inputType = editorInfo.inputType;
        int clazz = inputType & InputType.TYPE_MASK_CLASS;
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        if (clazz == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
        }
        if (clazz == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }
}
