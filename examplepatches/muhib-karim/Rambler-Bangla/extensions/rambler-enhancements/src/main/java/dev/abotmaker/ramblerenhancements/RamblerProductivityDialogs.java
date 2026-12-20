package dev.abotmaker.ramblerenhancements;

import android.app.*;
import android.content.*;
import android.text.InputType;
import android.widget.*;
import java.util.*;
import java.util.function.*;

/** Section &amp; dialog builders for Productivity: Voice Actions, Snippets, Find &amp; Replace, Word Browser &amp; Duration pickers. */
final class RamblerProductivityDialogs {
    interface SnippetConsumer { void accept(RamblerTextPipeline.SnippetRule rule); }
    interface ReplaceRuleConsumer { void accept(RamblerTextPipeline.ReplaceRule rule); }
    interface IntConsumer { void accept(int value); }
    interface WordRemoveHandler { void remove(String word, Runnable onRemoved); }

    private static final int[] DURATION_PRESETS = {0, 120, 180, 300, 600, 900, 1800, -1}, AUTO_STOP_PRESETS = {0, 3, 5, -1};
    private static final String[] DURATION_LABELS = {"Gboard default", "2 minutes (120s)", "3 minutes (180s)", "5 minutes (300s)", "10 minutes (600s)", "15 minutes (900s)", "30 minutes (1800s)", "Custom duration\u2026"};

    private RamblerProductivityDialogs() {}

    static void buildSection(RamblerEnhancementsActivity act, LinearLayout c, Map<String, String> labels, Runnable onRefresh) {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        RamblerUiFactory.addSectionHeader(act, c, "Hands-free voice actions", pal);
        addVoiceSuffixSetting(act, c, "Voice send suffix", "Say a trigger phrase at the end of a dictation (e.g. \"pls send the link, hit send\") to strip it, insert the message, and tap Send automatically. Only fires in fields with a Send button.",
                RamblerEnhancementsSettings::readVoiceSendEnabled, RamblerEnhancementsSettings::writeVoiceSendEnabled,
                "Send trigger phrases", RamblerEnhancementsSettings::readVoiceSendTriggers, RamblerEnhancementsSettings::writeVoiceSendTriggers,
                "Voice send triggers", "Comma-separated end phrases (e.g. hit send, send it)", "Saved send triggers.", onRefresh);
        addVoiceSuffixSetting(act, c, "Voice search suffix", "Say a trigger phrase at the end of a query (e.g. \"weather in tokyo, hit search\") to submit automatically in Search fields.",
                RamblerEnhancementsSettings::readVoiceSearchEnabled, RamblerEnhancementsSettings::writeVoiceSearchEnabled,
                "Search trigger phrases", RamblerEnhancementsSettings::readVoiceSearchTriggers, RamblerEnhancementsSettings::writeVoiceSearchTriggers,
                "Voice search triggers", "Comma-separated end phrases (e.g. hit search, search it)", "Saved search triggers.", onRefresh);
        boolean spokenEdit = RamblerEnhancementsSettings.readSpokenEditCommandsEnabled(act);
        RamblerUiFactory.addBool(act, c, "Spoken edit commands", "Applies inline voice editing phrases like \"new line\", \"new paragraph\", \"scratch that\", \"delete last word\", and \"undo\" cleanly inside committed text.",
                x -> spokenEdit, RamblerEnhancementsSettings::writeSpokenEditCommandsEnabled, onRefresh);
        if (spokenEdit) RamblerUiFactory.addBool(act, c, "Bangla spoken edit aliases", "Also recognize Bengali spoken edit phrases (e.g. \"\u09a8\u09a4\u09c1\u09a8 \u09b2\u09be\u0987\u09a8\", \"\u09a8\u09a4\u09c1\u09a8 \u09aa\u09cd\u09af\u09be\u09b0\u09be\", \"\u09b6\u09c7\u09b7\u09c7\u09b0 \u09b6\u09ac\u09cd\u09a6 \u09ae\u09c1\u099b\u09cb\", \"\u09ae\u09c1\u099b\u09c7 \u09a6\u09be\u0993\").",
                RamblerEnhancementsSettings::readSpokenEditBanglaAliases, RamblerEnhancementsSettings::writeSpokenEditBanglaAliases, onRefresh);

        RamblerUiFactory.addSectionHeader(act, c, "Search bars", pal);
        RamblerUiFactory.addBool(act, c, "Auto-strip period in search bars", "Automatically removes a trailing period when dictating into Search bars and browser address bars (preserves abbreviations like \"Dr.\" or \"e.g.\").",
                RamblerEnhancementsSettings::readSearchStripTrailingPeriod, RamblerEnhancementsSettings::writeSearchStripTrailingPeriod, onRefresh);
        boolean autoSearch = RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(act);
        Set<String> asApps = RamblerEnhancementsSettings.readAutoSearchApps(act);
        Runnable openAsPicker = () -> act.withInstalledApps((apps, map) -> RamblerAppRuleDialogs.showAppPickerDialog(act, "Auto-search apps",
                "Dictation automatically submits Search bars (and browser address bars) only in the apps you select here.", RamblerEnhancementsSettings.readAutoSearchApps(act), apps, picked -> {
                    RamblerEnhancementsSettings.writeAutoSearchApps(act, picked);
                    RamblerUiFactory.toast(act, picked.isEmpty() ? "Cleared auto-search apps." : "Auto-search enabled for " + picked.size() + " app(s)."); onRefresh.run();
                }));
        RamblerUiFactory.addToggleRow(act, c, "Auto-search on commit", null,
                "Immediately submits the search right after dictation finishes in your selected apps (no need to tap Search or say \"hit search\"). Only fires in Search bars and browser address bars.",
                autoSearch, ch -> { RamblerEnhancementsSettings.writeAutoSearchOnCommitEnabled(act, ch); onRefresh.run(); if (ch && RamblerEnhancementsSettings.readAutoSearchApps(act).isEmpty()) openAsPicker.run(); });
        if (autoSearch || !asApps.isEmpty()) RamblerUiFactory.addSettingsRow(act, c, "Apps for auto-search",
                asApps.isEmpty() ? "No apps selected yet — tap to pick apps (e.g. Chrome, YouTube, Play Store, Settings)." : RamblerCustomInstructionRules.formatPackageList(asApps, labels, 4),
                asApps.isEmpty() ? "Select apps" : RamblerUiFactory.plural(asApps.size(), "app", "apps"), true, openAsPicker);

        RamblerUiFactory.addSectionHeader(act, c, "Spoken voice snippets", pal);
        List<RamblerTextPipeline.SnippetRule> snippets = RamblerTextPipeline.readSnippets(act);
        for (RamblerTextPipeline.SnippetRule s : snippets) RamblerUiFactory.addSettingsRow(act, c, "\"" + s.trigger + "\"", "\u2192 " + RamblerUiFactory.truncate(s.expansion, 80), s.enabled ? "Snippet" : "Paused", true, () -> editSnippet(act, s, onRefresh));
        RamblerUiFactory.addSettingsRow(act, c, "+ Add spoken voice snippet", "Expand a spoken dictation phrase deterministically into an exact email, URL, handle, or template.", snippets.size() + " saved", true, () -> editSnippet(act, null, onRefresh));

        RamblerUiFactory.addSectionHeader(act, c, "Find & replace", pal);
        List<RamblerTextPipeline.ReplaceRule> reps = RamblerTextPipeline.readReplaceRules(act);
        for (RamblerTextPipeline.ReplaceRule r : reps) {
            String meta = "\u2192 " + (r.replace.isEmpty() ? "(delete)" : r.replace) + (r.regex ? " \u00b7 Regex" : (r.wholeWord ? " \u00b7 Whole word" : ""))
                    + (r.caseSensitive ? " \u00b7 Case" : "") + (r.packages.isEmpty() ? "" : (" \u00b7 " + RamblerCustomInstructionRules.formatPackageList(r.packages, labels, 2)));
            RamblerUiFactory.addSettingsRow(act, c, "Replace \"" + r.find + "\"", meta, r.enabled ? "Active" : "Paused", true, () -> editReplaceRule(act, r, onRefresh));
        }
        RamblerUiFactory.addSettingsRow(act, c, "+ Add find & replace rule", "Automatically fix recurring misspellings or formatting (plain text or regex, global or per-app).", reps.size() + " saved", true, () -> editReplaceRule(act, null, onRefresh));
    }

    private static void addVoiceSuffixSetting(RamblerEnhancementsActivity act, LinearLayout c, String tTitle, String tSum, Predicate<Context> r, BiConsumer<Context, Boolean> w,
            String pTitle, Function<Context, String> pRead, BiConsumer<Context, String> pWrite, String dlgTitle, String dlgHint, String savedMsg, Runnable onRefresh) {
        boolean on = r.test(act); RamblerUiFactory.addBool(act, c, tTitle, tSum, x -> on, w, onRefresh);
        if (on) {
            String tr = pRead.apply(act);
            RamblerUiFactory.addSettingsRow(act, c, pTitle, tr.isEmpty() ? "No triggers configured (comma-separated)." : tr, "Edit", true,
                    () -> RamblerUiFactory.showTextInputDialog(act, dlgTitle, dlgHint, tr, false, false, val -> { pWrite.accept(act, val); RamblerUiFactory.toast(act, savedMsg); onRefresh.run(); }));
        }
    }
    private static void editSnippet(RamblerEnhancementsActivity act, RamblerTextPipeline.SnippetRule snip, Runnable onRefresh) {
        showSnippetEditorDialog(act, snip, saved -> { RamblerTextPipeline.upsertSnippet(act, saved); RamblerUiFactory.toast(act, snip == null ? "Added snippet." : "Saved snippet."); onRefresh.run(); },
                snip == null ? null : () -> { RamblerTextPipeline.deleteSnippet(act, snip.id); RamblerUiFactory.toast(act, "Deleted snippet."); onRefresh.run(); });
    }
    private static void editReplaceRule(RamblerEnhancementsActivity act, RamblerTextPipeline.ReplaceRule rule, Runnable onRefresh) {
        act.withInstalledApps((apps, map) -> showReplaceRuleEditorDialog(act, rule, apps, map,
                saved -> { RamblerTextPipeline.upsertReplaceRule(act, saved); RamblerUiFactory.toast(act, rule == null ? "Added replace rule." : "Saved replace rule."); onRefresh.run(); },
                rule == null ? null : () -> { RamblerTextPipeline.deleteReplaceRule(act, rule.id); RamblerUiFactory.toast(act, "Deleted replace rule."); onRefresh.run(); }));
    }

    static void showSnippetEditorDialog(Activity activity, RamblerTextPipeline.SnippetRule existing, SnippetConsumer onSave, Runnable onDelete) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        String id = existing != null ? existing.id : ("snip_" + System.currentTimeMillis());
        LinearLayout box = RamblerUiFactory.col(activity, 20, 12, 20, 6);
        box.addView(RamblerUiFactory.fieldLabel(activity, "Spoken trigger phrase", pal));
        EditText triggerIn = RamblerUiFactory.singleLineInput(activity, "e.g. my email", existing == null ? "" : existing.trigger, 0, null);
        box.addView(triggerIn, RamblerUiFactory.matchWrap());
        box.addView(RamblerUiFactory.fieldLabel(activity, "Exact expansion text", pal), RamblerUiFactory.matchWrap(activity, 12, 0));
        EditText expIn = RamblerUiFactory.multiLineInput(activity, "e.g. alex@example.com or https://...", existing == null ? "" : existing.expansion,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, 2, 6);
        box.addView(expIn, RamblerUiFactory.matchWrap());
        CheckBox enBox = RamblerUiFactory.checkBox(activity, "Enabled", 0f, pal.primary, existing == null || existing.enabled);
        box.addView(enBox, RamblerUiFactory.matchWrap(activity, 8, 0));
        RamblerUiFactory.showValidatedDialog(activity, existing == null ? "Add voice snippet" : "Edit voice snippet", box,
                "Save", existing != null ? "Delete" : null, onDelete, d -> {
                    String trig = RamblerUiFactory.trimmedTextOf(triggerIn), exp = RamblerUiFactory.rawTextOf(expIn);
                    if (trig.isEmpty()) return fail(activity, "Enter a spoken trigger phrase.", Toast.LENGTH_SHORT);
                    if (exp.isEmpty()) return fail(activity, "Enter replacement text.", Toast.LENGTH_SHORT);
                    onSave.accept(new RamblerTextPipeline.SnippetRule(id, trig, exp, enBox.isChecked())); return true;
                });
    }

    static void showReplaceRuleEditorDialog(Activity activity, RamblerTextPipeline.ReplaceRule existing,
            List<RamblerCustomInstructionRules.AppEntry> installedApps, Map<String, String> labelMap, ReplaceRuleConsumer onSave, Runnable onDelete) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        String id = existing != null ? existing.id : ("rep_" + System.currentTimeMillis());
        LinkedHashSet<String> scoped = new LinkedHashSet<>(existing != null ? existing.packages : Collections.emptyList());
        LinearLayout box = RamblerUiFactory.col(activity, 20, 12, 20, 6);
        int plain = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
        box.addView(RamblerUiFactory.fieldLabel(activity, "Find text (or regex)", pal));
        EditText findIn = RamblerUiFactory.singleLineInput(activity, "e.g. g board", existing == null ? "" : existing.find, plain, null); box.addView(findIn, RamblerUiFactory.matchWrap());
        box.addView(RamblerUiFactory.fieldLabel(activity, "Replace with", pal), RamblerUiFactory.matchWrap(activity, 12, 0));
        EditText replIn = RamblerUiFactory.singleLineInput(activity, "e.g. Gboard (leave empty to remove)", existing == null ? "" : existing.replace, plain, null); box.addView(replIn, RamblerUiFactory.matchWrap());
        CheckBox rxBox = RamblerUiFactory.checkBox(activity, "Use regular expression (regex)", 13f, pal.primary, existing != null && existing.regex),
                caseBox = RamblerUiFactory.checkBox(activity, "Case-sensitive", 13f, pal.primary, existing != null && existing.caseSensitive),
                wwBox = RamblerUiFactory.checkBox(activity, "Whole word only (plain text)", 13f, pal.primary, existing != null && existing.wholeWord),
                enBox = RamblerUiFactory.checkBox(activity, "Enabled", 13f, pal.primary, existing == null || existing.enabled);
        Runnable syncWw = () -> { boolean p = !rxBox.isChecked(); wwBox.setEnabled(p); wwBox.setAlpha(p ? 1f : 0.45f); };
        syncWw.run(); rxBox.setOnCheckedChangeListener((ig, ch) -> syncWw.run());
        box.addView(rxBox, RamblerUiFactory.matchWrap(activity, 8, 0));
        box.addView(caseBox, RamblerUiFactory.matchWrap()); box.addView(wwBox, RamblerUiFactory.matchWrap()); box.addView(enBox, RamblerUiFactory.matchWrap());

        box.addView(RamblerUiFactory.fieldLabel(activity, "App scope (optional)", pal), RamblerUiFactory.matchWrap(activity, 10, 0));
        TextView scopeRow = RamblerUiFactory.text(activity, "", 13f, pal.secondary, false);
        scopeRow.setPadding(RamblerUiFactory.dp(activity, 12), RamblerUiFactory.dp(activity, 10), RamblerUiFactory.dp(activity, 12), RamblerUiFactory.dp(activity, 10));
        scopeRow.setBackground(RamblerWaveformDialogs.tileBackground(activity, false)); scopeRow.setClickable(true); scopeRow.setFocusable(true);
        Runnable syncScope = () -> {
            if (scoped.isEmpty()) { scopeRow.setText("All apps (tap to restrict to specific apps)"); scopeRow.setTextColor(pal.secondary); }
            else { scopeRow.setText(scoped.size() + " app(s): " + RamblerCustomInstructionRules.formatPackageList(scoped, labelMap, 4)); scopeRow.setTextColor(pal.primary); }
        };
        syncScope.run();
        scopeRow.setOnClickListener(v -> RamblerAppRuleDialogs.showAppPickerDialog(activity, "Scope rule to apps",
                "Leave unchecked for all apps, or choose specific apps for this find & replace rule.", scoped, installedApps,
                picked -> { scoped.clear(); scoped.addAll(picked); syncScope.run(); }));
        box.addView(scopeRow, RamblerUiFactory.matchWrap(activity, 4, 0));
        RamblerUiFactory.showValidatedDialog(activity, existing == null ? "Add find & replace rule" : "Edit find & replace rule",
                RamblerUiFactory.wrapScroll(activity, box), "Save", existing != null ? "Delete" : null, onDelete, d -> {
                    String find = RamblerUiFactory.rawTextOf(findIn), repl = RamblerUiFactory.rawTextOf(replIn);
                    if (find.isEmpty()) return fail(activity, "Enter text or pattern to find.", Toast.LENGTH_SHORT);
                    boolean isRx = rxBox.isChecked(); String err = RamblerTextPipeline.validateReplaceRulePattern(find, repl, isRx);
                    if (err != null && !err.isEmpty()) return fail(activity, err, Toast.LENGTH_LONG);
                    onSave.accept(new RamblerTextPipeline.ReplaceRule(id, find, repl, isRx, caseBox.isChecked(), !isRx && wwBox.isChecked(), scoped, enBox.isChecked())); return true;
                });
    }

    static void showSessionDurationDialog(Activity act, int cur, IntConsumer onSelect) {
        showSecondsChoiceDialog(act, "Max dictation session duration", DURATION_PRESETS, DURATION_LABELS,
                "Custom session duration (seconds)", "Seconds (30\u20133600, e.g. 600 for 10 min)", cur, cur > 0,
                RamblerEnhancementsSettings.MIN_CUSTOM_SESSION_SECONDS, RamblerEnhancementsSettings.MAX_CUSTOM_SESSION_SECONDS, "Enter between 30 and 3600 seconds.", cur, onSelect);
    }
    static void showRamblerAutoStopDialog(Activity act, int cur, IntConsumer onSelect) {
        boolean matched = indexOfPreset(AUTO_STOP_PRESETS, cur) < AUTO_STOP_PRESETS.length - 1;
        String[] labels = {"Off (Gboard default)", "3 seconds", "5 seconds", (!matched && cur > 0) ? ("Custom (" + cur + "s)\u2026") : "Custom (1\u201359 seconds)\u2026"};
        showSecondsChoiceDialog(act, "Rambler auto-stop (silence timeout)", AUTO_STOP_PRESETS, labels,
                "Custom silence auto-stop (seconds)", "Seconds of silence (1\u201359, e.g. 10)", (!matched && cur > 0) ? cur : 10, true,
                RamblerEnhancementsSettings.MIN_RAMBLER_AUTO_STOP_SECONDS, RamblerEnhancementsSettings.MAX_RAMBLER_AUTO_STOP_SECONDS, "Enter between 1 and 59 seconds.", cur, onSelect);
    }
    private static void showSecondsChoiceDialog(Activity act, String title, int[] presets, String[] labels, String cTitle, String cHint,
            int cInit, boolean prefill, int minS, int maxS, String rangeErr, int curSec, IntConsumer onSelect) {
        if (!RamblerUiFactory.isUsable(act)) return;
        RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle(title)
                .setSingleChoiceItems(labels, indexOfPreset(presets, curSec), (d, which) -> {
                    d.dismiss(); int chosen = presets[which];
                    if (chosen == -1) RamblerUiFactory.showNumberInputDialog(act, cTitle, cHint, cInit, prefill, minS, maxS, rangeErr, "Enter a valid number of seconds.", onSelect::accept);
                    else onSelect.accept(chosen);
                }).setNegativeButton("Cancel", null));
    }

    static void showWordBrowserDialog(Activity act, List<String> initialWords, WordRemoveHandler onRemove) {
        if (!RamblerUiFactory.isUsable(act)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        List<String> words = new ArrayList<>(initialWords); Collections.sort(words, String.CASE_INSENSITIVE_ORDER);
        LinearLayout root = RamblerUiFactory.col(act, 16, 10, 16, 4), listBox = RamblerUiFactory.col(act);
        EditText search = RamblerUiFactory.singleLineInput(act, "Search " + words.size() + " stored words\u2026", null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        root.addView(search, RamblerUiFactory.matchWrap());
        root.addView(RamblerUiFactory.text(act, "Tap Remove next to any word to delete it from MUSE_STATS.", 11f, pal.secondary, false), RamblerUiFactory.matchWrap(act, 4, 8));
        root.addView(RamblerUiFactory.wrapScroll(act, listBox), RamblerUiFactory.matchHeight(act, 340));
        AlertDialog[] dlgRef = new AlertDialog[1]; Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            String q = RamblerUiFactory.trimmedTextOf(search).toLowerCase(Locale.ROOT); listBox.removeAllViews(); int shown = 0;
            for (String w : words) {
                if (!q.isEmpty() && !w.toLowerCase(Locale.ROOT).contains(q)) continue;
                shown++;
                LinearLayout row = RamblerUiFactory.rowCenter(act, 12, 9, 12, 9); row.setBackground(RamblerWaveformDialogs.tileBackground(act, false));
                row.addView(RamblerUiFactory.text(act, w, 14f, pal.primary, false), RamblerUiFactory.weight1());
                row.addView(RamblerUiFactory.linkAction(act, "Remove", 12f, pal.accent, 10, 4, 2, 4, () -> onRemove.remove(w, () -> {
                    words.remove(w); if (dlgRef[0] != null) dlgRef[0].setTitle("Stored words (" + words.size() + ")"); rebuild[0].run();
                })));
                listBox.addView(row, RamblerUiFactory.matchWrap(act, 0, 6));
            }
            if (shown == 0) listBox.addView(RamblerUiFactory.emptyMessage(act, words.isEmpty() ? "No words stored." : "No matching words.", pal));
        };
        RamblerUiFactory.onTextChanged(search, s -> rebuild[0].run()); rebuild[0].run();
        AlertDialog dialog = new AlertDialog.Builder(act).setTitle("Stored words (" + words.size() + ")").setView(root).setPositiveButton("Done", null).create();
        dlgRef[0] = dialog; RamblerEnhancementsActivity.showTrackedDialog(act, dialog);
    }

    static void copyToClipboard(Context ctx, String text) {
        try { ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE); if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Rambler dictation", text)); } catch (Throwable ignored) {}
    }
    private static boolean fail(Context ctx, String m, int len) { Toast.makeText(ctx, m, len).show(); return false; }
    private static int indexOfPreset(int[] presets, int cur) { for (int i = 0; i < presets.length - 1; i++) if (presets[i] == cur) return i; return presets.length - 1; }
}
