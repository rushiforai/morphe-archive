package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dialog builders for productivity features: Voice Snippets, Find &amp; Replace rules,
 * Stored Voice Dictionary Word Browser, and Max Dictation Duration picker.
 */
final class RamblerProductivityDialogs {
    interface SnippetConsumer {
        void accept(RamblerTextPipeline.SnippetRule rule);
    }

    interface ReplaceRuleConsumer {
        void accept(RamblerTextPipeline.ReplaceRule rule);
    }

    interface IntConsumer {
        void accept(int value);
    }

    interface WordRemoveHandler {
        void remove(String word, Runnable onRemoved);
    }

    private static final int[] DURATION_PRESETS = {0, 120, 180, 300, 600, 900, 1800, -1};
    private static final String[] DURATION_LABELS = {
            "Gboard default", "2 minutes (120s)", "3 minutes (180s)", "5 minutes (300s)",
            "10 minutes (600s)", "15 minutes (900s)", "30 minutes (1800s)", "Custom duration…"
    };
    private static final int[] AUTO_STOP_PRESETS = {0, 3, 5, -1};

    private RamblerProductivityDialogs() {
    }

    static void showSnippetEditorDialog(
            Activity activity,
            RamblerTextPipeline.SnippetRule existing,
            SnippetConsumer onSave,
            Runnable onDelete) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        String id = existing != null ? existing.id : ("snip_" + System.currentTimeMillis());

        LinearLayout container = RamblerUiFactory.col(activity, 20, 12, 20, 6);
        container.addView(RamblerUiFactory.fieldLabel(activity, "Spoken trigger phrase", pal));
        EditText triggerInput = RamblerUiFactory.singleLineInput(
                activity, "e.g. my email", existing == null ? "" : existing.trigger, 0, null);
        container.addView(triggerInput, RamblerUiFactory.matchWrap());

        container.addView(RamblerUiFactory.fieldLabel(activity, "Exact expansion text", pal),
                RamblerUiFactory.matchWrap(activity, 12, 0));
        EditText expansionInput = RamblerUiFactory.multiLineInput(
                activity, "e.g. alex@example.com or https://...",
                existing == null ? "" : existing.expansion,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                2, 6);
        container.addView(expansionInput, RamblerUiFactory.matchWrap());

        CheckBox enabledBox = RamblerUiFactory.checkBox(activity, "Enabled", 0f, pal.primary, existing == null || existing.enabled);
        container.addView(enabledBox, RamblerUiFactory.matchWrap(activity, 8, 0));

        RamblerUiFactory.showValidatedDialog(
                activity,
                existing == null ? "Add voice snippet" : "Edit voice snippet",
                container,
                "Save",
                existing != null ? "Delete" : null,
                onDelete,
                dialog -> {
                    String trigger = RamblerUiFactory.trimmedTextOf(triggerInput);
                    String expansion = RamblerUiFactory.rawTextOf(expansionInput);
                    if (trigger.isEmpty()) {
                        Toast.makeText(activity, "Enter a spoken trigger phrase.", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if (expansion.isEmpty()) {
                        Toast.makeText(activity, "Enter replacement text.", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    onSave.accept(new RamblerTextPipeline.SnippetRule(id, trigger, expansion, enabledBox.isChecked()));
                    return true;
                });
    }

    static void showReplaceRuleEditorDialog(
            Activity activity,
            RamblerTextPipeline.ReplaceRule existing,
            List<RamblerCustomInstructionRules.AppEntry> installedApps,
            Map<String, String> labelMap,
            ReplaceRuleConsumer onSave,
            Runnable onDelete) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        String id = existing != null ? existing.id : ("rep_" + System.currentTimeMillis());
        LinkedHashSet<String> scopedPackages = new LinkedHashSet<>(
                existing != null ? existing.packages : Collections.emptyList());

        LinearLayout container = RamblerUiFactory.col(activity, 20, 12, 20, 6);
        int plainText = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;

        container.addView(RamblerUiFactory.fieldLabel(activity, "Find text (or regex)", pal));
        EditText findInput = RamblerUiFactory.singleLineInput(
                activity, "e.g. g board", existing == null ? "" : existing.find, plainText, null);
        container.addView(findInput, RamblerUiFactory.matchWrap());

        container.addView(RamblerUiFactory.fieldLabel(activity, "Replace with", pal),
                RamblerUiFactory.matchWrap(activity, 12, 0));
        EditText replaceInput = RamblerUiFactory.singleLineInput(
                activity, "e.g. Gboard (leave empty to remove)", existing == null ? "" : existing.replace, plainText, null);
        container.addView(replaceInput, RamblerUiFactory.matchWrap());

        CheckBox regexBox = RamblerUiFactory.checkBox(activity, "Use regular expression (regex)", 13f, pal.primary, existing != null && existing.regex);
        CheckBox caseBox = RamblerUiFactory.checkBox(activity, "Case-sensitive", 13f, pal.primary, existing != null && existing.caseSensitive);
        CheckBox wholeWordBox = RamblerUiFactory.checkBox(activity, "Whole word only (plain text)", 13f, pal.primary, existing != null && existing.wholeWord);
        CheckBox enabledBox = RamblerUiFactory.checkBox(activity, "Enabled", 13f, pal.primary, existing == null || existing.enabled);

        Runnable syncWholeWord = () -> {
            boolean plain = !regexBox.isChecked();
            wholeWordBox.setEnabled(plain);
            wholeWordBox.setAlpha(plain ? 1.0f : 0.45f);
        };
        syncWholeWord.run();
        regexBox.setOnCheckedChangeListener((ignored, checked) -> syncWholeWord.run());

        container.addView(regexBox, RamblerUiFactory.matchWrap(activity, 8, 0));
        container.addView(caseBox, RamblerUiFactory.matchWrap());
        container.addView(wholeWordBox, RamblerUiFactory.matchWrap());
        container.addView(enabledBox, RamblerUiFactory.matchWrap());

        container.addView(RamblerUiFactory.fieldLabel(activity, "App scope (optional)", pal),
                RamblerUiFactory.matchWrap(activity, 10, 0));
        TextView scopeRow = RamblerUiFactory.text(activity, "", 13f, pal.secondary, false);
        scopeRow.setPadding(RamblerUiFactory.dp(activity, 12), RamblerUiFactory.dp(activity, 10),
                RamblerUiFactory.dp(activity, 12), RamblerUiFactory.dp(activity, 10));
        scopeRow.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
        scopeRow.setClickable(true);
        scopeRow.setFocusable(true);
        Runnable syncScope = () -> {
            if (scopedPackages.isEmpty()) {
                scopeRow.setText("All apps (tap to restrict to specific apps)");
                scopeRow.setTextColor(pal.secondary);
            } else {
                scopeRow.setText(scopedPackages.size() + " app(s): "
                        + RamblerCustomInstructionRules.formatPackageList(scopedPackages, labelMap, 4));
                scopeRow.setTextColor(pal.primary);
            }
        };
        syncScope.run();
        scopeRow.setOnClickListener(v -> RamblerAppRuleDialogs.showAppPickerDialog(
                activity,
                "Scope rule to apps",
                "Leave unchecked for all apps, or choose specific apps for this find & replace rule.",
                scopedPackages,
                installedApps,
                picked -> {
                    scopedPackages.clear();
                    scopedPackages.addAll(picked);
                    syncScope.run();
                }));
        container.addView(scopeRow, RamblerUiFactory.matchWrap(activity, 4, 0));

        RamblerUiFactory.showValidatedDialog(
                activity,
                existing == null ? "Add find & replace rule" : "Edit find & replace rule",
                RamblerUiFactory.wrapScroll(activity, container),
                "Save",
                existing != null ? "Delete" : null,
                onDelete,
                dialog -> {
                    String find = RamblerUiFactory.rawTextOf(findInput);
                    String replace = RamblerUiFactory.rawTextOf(replaceInput);
                    if (find.isEmpty()) {
                        Toast.makeText(activity, "Enter text or pattern to find.", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    boolean isRegex = regexBox.isChecked();
                    String validationError = RamblerTextPipeline.validateReplaceRulePattern(find, replace, isRegex);
                    if (validationError != null && !validationError.isEmpty()) {
                        Toast.makeText(activity, validationError, Toast.LENGTH_LONG).show();
                        return false;
                    }
                    onSave.accept(new RamblerTextPipeline.ReplaceRule(
                            id, find, replace, isRegex, caseBox.isChecked(),
                            !isRegex && wholeWordBox.isChecked(), scopedPackages, enabledBox.isChecked()));
                    return true;
                });
    }

    static void showSessionDurationDialog(Activity activity, int currentSeconds, IntConsumer onSelect) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        int checked = indexOfPreset(DURATION_PRESETS, currentSeconds);
        RamblerEnhancementsActivity.showTrackedDialog(activity, new AlertDialog.Builder(activity)
                .setTitle("Max dictation session duration")
                .setSingleChoiceItems(DURATION_LABELS, checked, (dialog, which) -> {
                    dialog.dismiss();
                    int chosen = DURATION_PRESETS[which];
                    if (chosen == -1) {
                        RamblerUiFactory.showNumberInputDialog(
                                activity,
                                "Custom session duration (seconds)",
                                "Seconds (30–3600, e.g. 600 for 10 min)",
                                currentSeconds,
                                currentSeconds > 0,
                                RamblerEnhancementsSettings.MIN_CUSTOM_SESSION_SECONDS,
                                RamblerEnhancementsSettings.MAX_CUSTOM_SESSION_SECONDS,
                                "Enter between 30 and 3600 seconds.",
                                "Enter a valid number of seconds.",
                                onSelect::accept);
                    } else {
                        onSelect.accept(chosen);
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    static void showRamblerAutoStopDialog(Activity activity, int currentSeconds, IntConsumer onSelect) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        int checked = indexOfPreset(AUTO_STOP_PRESETS, currentSeconds);
        boolean matchedPreset = checked < AUTO_STOP_PRESETS.length - 1;
        String customLabel = (!matchedPreset && currentSeconds > 0)
                ? ("Custom (" + currentSeconds + "s)…")
                : "Custom (1–59 seconds)…";
        String[] labels = {"Off (Gboard default)", "3 seconds", "5 seconds", customLabel};
        RamblerEnhancementsActivity.showTrackedDialog(activity, new AlertDialog.Builder(activity)
                .setTitle("Rambler auto-stop (silence timeout)")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    int chosen = AUTO_STOP_PRESETS[which];
                    if (chosen == -1) {
                        int initial = (!matchedPreset && currentSeconds > 0) ? currentSeconds : 10;
                        RamblerUiFactory.showNumberInputDialog(
                                activity,
                                "Custom silence auto-stop (seconds)",
                                "Seconds of silence (1–59, e.g. 10)",
                                initial,
                                true,
                                RamblerEnhancementsSettings.MIN_RAMBLER_AUTO_STOP_SECONDS,
                                RamblerEnhancementsSettings.MAX_RAMBLER_AUTO_STOP_SECONDS,
                                "Enter between 1 and 59 seconds.",
                                "Enter a valid number of seconds.",
                                onSelect::accept);
                    } else {
                        onSelect.accept(chosen);
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    static void showWordBrowserDialog(
            Activity activity, List<String> initialWords, WordRemoveHandler onRemove) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        List<String> words = new ArrayList<>(initialWords);
        Collections.sort(words, String.CASE_INSENSITIVE_ORDER);

        LinearLayout root = RamblerUiFactory.col(activity, 16, 10, 16, 4);
        EditText searchInput = RamblerUiFactory.singleLineInput(
                activity, "Search " + words.size() + " stored words…", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        root.addView(searchInput, RamblerUiFactory.matchWrap());
        root.addView(
                RamblerUiFactory.text(activity, "Tap Remove next to any word to delete it from MUSE_STATS.", 11f, pal.secondary, false),
                RamblerUiFactory.matchWrap(activity, 4, 8));

        LinearLayout listBox = RamblerUiFactory.col(activity);
        ScrollView scroll = RamblerUiFactory.wrapScroll(activity, listBox);
        root.addView(scroll, RamblerUiFactory.matchHeight(activity, 340));

        AlertDialog[] dialogRef = new AlertDialog[1];
        Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = () -> {
            String query = RamblerUiFactory.trimmedTextOf(searchInput).toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            for (String word : words) {
                if (!query.isEmpty() && !word.toLowerCase(Locale.ROOT).contains(query)) continue;
                shown++;
                LinearLayout row = RamblerUiFactory.rowCenter(activity, 12, 9, 12, 9);
                row.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
                row.addView(RamblerUiFactory.text(activity, word, 14f, pal.primary, false), RamblerUiFactory.weight1());
                row.addView(RamblerUiFactory.linkAction(activity, "Remove", 12f, pal.accent, 10, 4, 2, 4,
                        () -> onRemove.remove(word, () -> {
                            words.remove(word);
                            if (dialogRef[0] != null) {
                                dialogRef[0].setTitle("Stored words (" + words.size() + ")");
                            }
                            rebuildRef[0].run();
                        })));
                listBox.addView(row, RamblerUiFactory.matchWrap(activity, 0, 6));
            }
            if (shown == 0) {
                listBox.addView(RamblerUiFactory.emptyMessage(
                        activity, words.isEmpty() ? "No words stored." : "No matching words.", pal));
            }
        };

        RamblerUiFactory.onTextChanged(searchInput, s -> rebuildRef[0].run());
        rebuildRef[0].run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Stored words (" + words.size() + ")")
                .setView(root)
                .setPositiveButton("Done", null)
                .create();
        dialogRef[0] = dialog;
        RamblerEnhancementsActivity.showTrackedDialog(activity, dialog);
    }

    static void copyToClipboard(Context context, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Rambler dictation", text));
            }
        } catch (Throwable ignored) {
        }
    }

    private static int indexOfPreset(int[] presets, int current) {
        for (int i = 0; i < presets.length - 1; i++) {
            if (presets[i] == current) return i;
        }
        return presets.length - 1;
    }
}
