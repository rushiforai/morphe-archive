package dev.abotmaker.ramblerenhancements;

import android.app.*;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.util.*;

/** Searchable installed-apps picker, rule editors, starter presets &amp; Custom Instructions section builder. */
final class RamblerAppRuleDialogs {
    interface PackagesConsumer { void accept(List<String> selectedPackages); }
    interface RuleConsumer { void accept(RamblerCustomInstructionRules.Rule rule); }
    interface LocaleRuleConsumer { void accept(RamblerCustomInstructionRules.LocaleRule rule); }

    private static final String[] COMMON_LOCALE_TAGS = {"bn", "bn-bd", "bn-in", "en", "en-us", "en-gb", "es", "fr", "de", "it", "pt", "pt-br", "nl", "pl", "ru", "tr", "ar", "hi", "ja", "ko", "zh-cn", "zh-tw"};
    private static final String[][] AI_PRESETS = {
            {"concise", "Concise & direct", "Remove filler words (um, uh, like) and keep sentences crisp, natural, and direct without changing meaning."},
            {"email", "Professional email", "Format dictated messages in clear, polite professional email prose with clean paragraph breaks and punctuation."},
            {"casual", "Casual chat (WhatsApp / Messenger)", "Keep tone warm, natural, and conversational for chat apps; skip stiff formality and avoid unnecessary trailing periods on short replies."},
            {"bullets", "Structured bullet notes", "When I list multiple items or steps, format them cleanly as concise bullet points."},
            {"tech", "Technical & coding terms", "Preserve technical terms, library names, camelCase identifiers, CLI flags, and version numbers accurately in English."}
    };

    private RamblerAppRuleDialogs() {}

    static void buildSection(RamblerEnhancementsActivity act, LinearLayout c, Map<String, String> labels, Runnable onRefresh) {
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(act);
        String current = RamblerMuseStatsBridge.readCustomInstruction(act).trim();
        List<RamblerCustomInstructionRules.Rule> rules = RamblerCustomInstructionRules.readRules(act);
        Set<String> disabledApps = RamblerCustomInstructionRules.readDisabledApps(act);

        RamblerUiFactory.addSectionHeader(act, c, "Default prompt", pal);
        RamblerUiFactory.addSettingsRow(act, c, "Default instruction", current.isEmpty() ? "Empty — custom instructions only run in apps matched by a rule below." : current,
                current.isEmpty() ? "Empty" : "Fallback", true, () -> RamblerUiFactory.showTextInputDialog(act, "Default custom instruction",
                        "Applied in apps without a matching rule. Leave blank to only use app rules below.", current, false, false, value -> {
                            boolean ok = RamblerMuseStatsBridge.writeCustomInstruction(act, value);
                            RamblerUiFactory.toast(act, ok ? (value.trim().isEmpty() ? "Default instruction cleared." : "Default instruction saved.") : "Could not save custom instructions.");
                            onRefresh.run();
                        }));
        RamblerUiFactory.addSettingsRow(act, c, "Quick starter presets", "Load a ready-made Rambler prompt (concise, professional email, casual chat, bullet notes, or code/tech terms).",
                "Presets", true, () -> showCustomInstructionPresetsDialog(act, onRefresh));
        if (!current.isEmpty() && rules.isEmpty()) RamblerUiFactory.addSettingsRow(act, c, "Use only in selected apps",
                "Move your current Default instruction into an app rule and pick which apps should use it (clears Default).", "Quick setup", true,
                () -> act.withInstalledApps((apps, map) -> showAppPickerDialog(act, "Choose apps for your custom instruction",
                        "Your current prompt will only be sent in these apps and cleared as Default.", Collections.emptyList(), apps, picked -> {
                            if (picked.isEmpty()) { RamblerUiFactory.toast(act, "No apps selected; Default instruction unchanged."); return; }
                            RamblerCustomInstructionRules.upsertRule(act, new RamblerCustomInstructionRules.Rule("rule_" + System.currentTimeMillis(), "Selected apps", current, picked, false));
                            RamblerMuseStatsBridge.writeCustomInstruction(act, ""); RamblerUiFactory.toast(act, "Applied custom instruction to " + picked.size() + " app(s)."); onRefresh.run();
                        })));

        RamblerUiFactory.addSectionHeader(act, c, "Per-app rules & behavior overrides", pal);
        for (RamblerCustomInstructionRules.Rule r : rules) {
            String ob = r.formatBehaviorOverrideBadges();
            RamblerUiFactory.addSettingsRow(act, c, r.displayName(), RamblerCustomInstructionRules.formatPackageList(r.packages, labels, 4)
                    + (r.combineWithDefault ? " \u00b7 +Default" : "") + (ob.isEmpty() ? "" : ("\n" + ob)) + "\n"
                    + (r.instruction.isEmpty() ? "(Behavior overrides only)" : RamblerUiFactory.truncate(r.instruction, 96)),
                    RamblerUiFactory.plural(r.packages.size(), "app", "apps"), true, () -> editAppRule(act, r, onRefresh));
        }
        RamblerUiFactory.addSettingsRow(act, c, "+ Add app rule", "Create a named custom instruction and/or behavior overrides for one or more apps.", "Add", true, () -> editAppRule(act, null, onRefresh));

        RamblerUiFactory.addSectionHeader(act, c, "Per-language rules (by keyboard locale)", pal);
        for (RamblerCustomInstructionRules.LocaleRule lr : RamblerCustomInstructionRules.readLocaleRules(act)) {
            RamblerUiFactory.addSettingsRow(act, c, lr.displayLabel(), RamblerUiFactory.truncate(lr.instruction, 96), lr.enabled ? lr.localeTag : "Paused", true, () -> editLocaleRule(act, lr, onRefresh));
        }
        RamblerUiFactory.addSettingsRow(act, c, "+ Add language rule",
                "Apply a custom instruction whenever Gboard's active keyboard matches a language tag (e.g. bn-bd, en-gb, es, de). Stacks with Default, Bangla script, and per-app rules.",
                "Add", true, () -> editLocaleRule(act, null, onRefresh));

        RamblerUiFactory.addSectionHeader(act, c, "Exclusions", pal);
        RamblerUiFactory.addSettingsRow(act, c, "Disabled apps",
                disabledApps.isEmpty() ? "Never send any custom instructions in chosen apps (overrides Default and all rules)." : RamblerCustomInstructionRules.formatPackageList(disabledApps, labels, 5),
                disabledApps.isEmpty() ? "0 apps" : RamblerUiFactory.plural(disabledApps.size(), "app", "apps"), true,
                () -> act.withInstalledApps((apps, map) -> showAppPickerDialog(act, "Disabled apps", "Custom instructions will never be sent in these apps.", disabledApps, apps, picked -> {
                    RamblerCustomInstructionRules.writeDisabledApps(act, picked);
                    RamblerUiFactory.toast(act, picked.isEmpty() ? "Cleared disabled apps." : "Disabled custom instructions in " + picked.size() + " app(s)."); onRefresh.run();
                })));
    }

    private static void editAppRule(RamblerEnhancementsActivity act, RamblerCustomInstructionRules.Rule rule, Runnable onRefresh) {
        act.withInstalledApps((apps, map) -> showRuleEditorDialog(act, rule, rule == null ? "" : null, rule == null ? "" : null, apps, map,
                saved -> { RamblerCustomInstructionRules.upsertRule(act, saved); RamblerUiFactory.toast(act, (rule == null ? "Added \"" : "Saved \"") + saved.displayName() + "\"."); onRefresh.run(); },
                rule == null ? null : () -> RamblerUiFactory.showConfirm(act, "Delete \"" + rule.displayName() + "\"?", "Apps in this rule will fall back to your Default instruction.",
                        "Confirm", () -> { RamblerCustomInstructionRules.deleteRule(act, rule.id); RamblerUiFactory.toast(act, "Deleted rule."); onRefresh.run(); })));
    }
    private static void editLocaleRule(RamblerEnhancementsActivity act, RamblerCustomInstructionRules.LocaleRule lr, Runnable onRefresh) {
        showLocaleRuleEditorDialog(act, lr,
                saved -> { RamblerCustomInstructionRules.upsertLocaleRule(act, saved, lr == null ? null : lr.localeTag); RamblerUiFactory.toast(act, (lr == null ? "Added" : "Saved") + " rule for " + saved.displayLabel() + "."); onRefresh.run(); },
                lr == null ? null : () -> { RamblerCustomInstructionRules.deleteLocaleRule(act, lr.localeTag); RamblerUiFactory.toast(act, "Deleted rule for " + lr.displayLabel() + "."); onRefresh.run(); });
    }

    static void showCustomInstructionPresetsDialog(RamblerEnhancementsActivity activity, Runnable onSaved) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        String[] vals = new String[AI_PRESETS.length], titles = new String[AI_PRESETS.length], descs = new String[AI_PRESETS.length];
        for (int i = 0; i < AI_PRESETS.length; i++) { vals[i] = AI_PRESETS[i][0]; titles[i] = AI_PRESETS[i][1]; descs[i] = AI_PRESETS[i][2]; }
        RamblerUiFactory.showStyledChoiceDialog(activity, "Rambler custom instruction presets",
                "Pick a starter prompt for Default instruction (you can customize it anytime).", vals, titles, descs, "", true, null, null, chosen -> {
                    for (String[] p : AI_PRESETS) if (p[0].equals(chosen)) {
                        boolean ok = RamblerMuseStatsBridge.writeCustomInstruction(activity, p[2]);
                        Toast.makeText(activity, ok ? ("Applied preset: " + p[1]) : "Could not save custom instructions.", Toast.LENGTH_SHORT).show();
                        if (onSaved != null) onSaved.run(); return;
                    }
                });
    }

    static void showAppPickerDialog(Activity activity, String title, String subtitle, Collection<String> initialPackages,
            List<RamblerCustomInstructionRules.AppEntry> installedApps, PackagesConsumer onConfirm) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        LinkedHashSet<String> selected = new LinkedHashSet<>();
        if (initialPackages != null) for (String pkg : initialPackages) if (pkg != null && !pkg.trim().isEmpty()) selected.add(pkg.trim());
        List<RamblerCustomInstructionRules.AppEntry> all = new ArrayList<>(); Set<String> known = new LinkedHashSet<>();
        if (installedApps != null) for (RamblerCustomInstructionRules.AppEntry e : installedApps) { all.add(e); known.add(e.packageName); }
        for (String p : selected) if (known.add(p)) all.add(new RamblerCustomInstructionRules.AppEntry(p, p));

        LinearLayout root = RamblerUiFactory.col(activity, 18, 10, 18, 4), listBox = RamblerUiFactory.col(activity);
        if (subtitle != null && !subtitle.isEmpty()) root.addView(RamblerUiFactory.text(activity, subtitle, 12f, pal.secondary, false), RamblerUiFactory.matchWrap(activity, 0, 8));
        EditText search = RamblerUiFactory.singleLineInput(activity, "Search apps or package name...", null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        root.addView(search, RamblerUiFactory.matchWrap());
        TextView countLbl = RamblerUiFactory.fieldLabel(activity, "", pal); root.addView(countLbl, RamblerUiFactory.matchWrap(activity, 6, 6));
        root.addView(RamblerUiFactory.wrapScroll(activity, listBox), RamblerUiFactory.matchHeight(activity, 320));

        Runnable rebuild = () -> {
            String q = RamblerUiFactory.trimmedTextOf(search).toLowerCase(Locale.ROOT);
            countLbl.setText(selected.size() + " app(s) selected"); listBox.removeAllViews();
            List<RamblerCustomInstructionRules.AppEntry> filtered = new ArrayList<>();
            for (RamblerCustomInstructionRules.AppEntry e : all) if (q.isEmpty() || e.label.toLowerCase(Locale.ROOT).contains(q) || e.packageName.toLowerCase(Locale.ROOT).contains(q)) filtered.add(e);
            Collections.sort(filtered, (a, b) -> { boolean as = selected.contains(a.packageName), bs = selected.contains(b.packageName); return as != bs ? (as ? -1 : 1) : a.label.compareToIgnoreCase(b.label); });
            if (filtered.isEmpty()) { listBox.addView(RamblerUiFactory.emptyMessage(activity, all.isEmpty() ? "No launcher apps returned. Tap \"+ Package\" to add a package name." : "No matching apps.", pal)); return; }
            for (RamblerCustomInstructionRules.AppEntry e : filtered) {
                LinearLayout row = RamblerUiFactory.rowCenter(activity, 4, 8, 4, 8); row.setClickable(true); row.setFocusable(true);
                CheckBox cb = new CheckBox(activity); cb.setChecked(selected.contains(e.packageName)); cb.setClickable(false); cb.setFocusable(false); row.addView(cb);
                LinearLayout tc = RamblerUiFactory.col(activity, 8, 0, 0, 0); tc.addView(RamblerUiFactory.text(activity, e.label, 14f, pal.primary, true));
                TextView pv = RamblerUiFactory.text(activity, e.packageName, 11f, pal.secondary, false); pv.setTypeface(Typeface.MONOSPACE); tc.addView(pv);
                row.addView(tc, RamblerUiFactory.weight1());
                row.setOnClickListener(v -> { boolean n = !selected.contains(e.packageName); if (n) selected.add(e.packageName); else selected.remove(e.packageName); cb.setChecked(n); countLbl.setText(selected.size() + " app(s) selected"); });
                listBox.addView(row, RamblerUiFactory.matchWrap());
            }
        };
        RamblerUiFactory.onTextChanged(search, s -> rebuild.run()); rebuild.run();
        AlertDialog dlg = new AlertDialog.Builder(activity).setTitle(title).setView(root)
                .setPositiveButton("Save", (ig, w) -> onConfirm.accept(new ArrayList<>(selected))).setNegativeButton("Cancel", null).setNeutralButton("+ Package", null).create();
        dlg.setOnShowListener(d -> {
            View nb = dlg.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (nb != null) nb.setOnClickListener(v -> showManualPackageDialog(activity, pkg -> { selected.add(pkg); if (known.add(pkg)) all.add(new RamblerCustomInstructionRules.AppEntry(pkg, pkg)); rebuild.run(); }));
        });
        RamblerEnhancementsActivity.showTrackedDialog(activity, dlg);
    }

    static void showRuleEditorDialog(Activity activity, RamblerCustomInstructionRules.Rule existing, String preName, String preInstr,
            List<RamblerCustomInstructionRules.AppEntry> installedApps, Map<String, String> labelMap, RuleConsumer onSave, Runnable onDelete) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        String ruleId = existing != null ? existing.id : ("rule_" + System.currentTimeMillis());
        LinkedHashSet<String> pkgs = new LinkedHashSet<>(existing != null ? existing.packages : Collections.emptyList());
        LinearLayout box = RamblerUiFactory.col(activity, 20, 12, 20, 6);
        box.addView(RamblerUiFactory.fieldLabel(activity, "Rule name", pal));
        EditText nameIn = RamblerUiFactory.singleLineInput(activity, "e.g. Casual lowercase", existing != null ? existing.name : (preName == null ? "" : preName), 0, null);
        box.addView(nameIn, RamblerUiFactory.matchWrap());
        box.addView(RamblerUiFactory.fieldLabel(activity, "Apps for this rule", pal), RamblerUiFactory.matchWrap(activity, 12, 0));
        TextView picker = RamblerUiFactory.text(activity, "", 13f, pal.primary, false);
        picker.setPadding(RamblerUiFactory.dp(activity, 12), RamblerUiFactory.dp(activity, 11), RamblerUiFactory.dp(activity, 12), RamblerUiFactory.dp(activity, 11));
        picker.setBackground(RamblerWaveformDialogs.tileBackground(activity, false)); picker.setClickable(true); picker.setFocusable(true);
        Runnable syncApps = () -> {
            if (pkgs.isEmpty()) { picker.setText("Tap to choose apps (0 selected)"); picker.setTextColor(pal.accent); }
            else { picker.setText(pkgs.size() + " app(s): " + RamblerCustomInstructionRules.formatPackageList(pkgs, labelMap, 5)); picker.setTextColor(pal.primary); }
        };
        syncApps.run();
        picker.setOnClickListener(v -> showAppPickerDialog(activity, "Choose apps", "This custom instruction will apply whenever you dictate in any checked app.", pkgs, installedApps,
                picked -> { pkgs.clear(); pkgs.addAll(picked); syncApps.run(); }));
        box.addView(picker, RamblerUiFactory.matchWrap(activity, 4, 0));

        box.addView(RamblerUiFactory.fieldLabel(activity, "Custom instruction (optional if using behavior overrides)", pal), RamblerUiFactory.matchWrap(activity, 12, 0));
        EditText instrIn = RamblerUiFactory.multiLineInput(activity, "Style rules applied in the selected apps...",
                existing != null ? existing.instruction : (preInstr == null ? "" : preInstr),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 3, 8);
        box.addView(instrIn, RamblerUiFactory.matchWrap());
        CheckBox combBox = RamblerUiFactory.checkBox(activity, "Combine with Default instruction (otherwise replaces Default)", 12f, pal.secondary, existing != null && existing.combineWithDefault);
        box.addView(combBox, RamblerUiFactory.matchWrap(activity, 8, 0));
        box.addView(RamblerUiFactory.fieldLabel(activity, "Per-app behavior overrides", pal), RamblerUiFactory.matchWrap(activity, 14, 4));
        int[] apOv = {existing != null ? existing.appendOnlyOverride : RamblerCustomInstructionRules.OVERRIDE_INHERIT},
                ctxOv = {existing != null ? existing.appContextOverride : RamblerCustomInstructionRules.OVERRIDE_INHERIT},
                stOv = {existing != null ? existing.stripTrailingPeriodOverride : RamblerCustomInstructionRules.OVERRIDE_INHERIT};
        box.addView(makeTriStateRow(activity, "Append-only dictation", apOv, pal));
        box.addView(makeTriStateRow(activity, "App context", ctxOv, pal));
        box.addView(makeTriStateRow(activity, "Strip trailing period", stOv, pal));
        RamblerUiFactory.showValidatedDialog(activity, existing == null ? "Add app rule" : "Edit app rule", RamblerUiFactory.wrapScroll(activity, box),
                "Save", existing != null ? "Delete" : null, onDelete, d -> {
                    String instr = RamblerUiFactory.trimmedTextOf(instrIn);
                    boolean hasOv = apOv[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT || ctxOv[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT || stOv[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT;
                    if (instr.isEmpty() && !hasOv) { Toast.makeText(activity, "Enter a custom instruction or set a behavior override.", Toast.LENGTH_SHORT).show(); return false; }
                    if (pkgs.isEmpty()) { Toast.makeText(activity, "Select at least one app.", Toast.LENGTH_SHORT).show(); return false; }
                    String name = RamblerUiFactory.trimmedTextOf(nameIn);
                    onSave.accept(new RamblerCustomInstructionRules.Rule(ruleId, name.isEmpty() ? "Selected apps" : name, instr, pkgs, combBox.isChecked(), apOv[0], ctxOv[0], stOv[0])); return true;
                });
    }

    static void showLocaleRuleEditorDialog(Activity activity, RamblerCustomInstructionRules.LocaleRule existing, LocaleRuleConsumer onSave, Runnable onDelete) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        LinearLayout box = RamblerUiFactory.col(activity, 20, 12, 20, 6);
        box.addView(RamblerUiFactory.fieldLabel(activity, "Language / locale tag (BCP-47)", pal));
        EditText tagIn = RamblerUiFactory.singleLineInput(activity, "e.g. bn-bd, en, en-gb, es, de, fr, ja", existing != null ? existing.localeTag : "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        box.addView(tagIn, RamblerUiFactory.matchWrap());
        TextView pick = RamblerUiFactory.linkAction(activity, "Pick common language\u2026", 12f, pal.accent, 12, 9, 12, 9,
                () -> showCommonLocalePicker(activity, t -> { tagIn.setText(t); tagIn.setSelection(t.length()); }));
        pick.setBackground(RamblerWaveformDialogs.tileBackground(activity, false)); box.addView(pick, RamblerUiFactory.matchWrap(activity, 4, 0));
        box.addView(RamblerUiFactory.text(activity, "Use a 2-letter language (e.g. bn, es, de) to match all variants, or a region tag (e.g. bn-bd, en-gb) to match only that variant. Stacks with Default, Bangla script, and per-app rules.", 11f, pal.secondary, false), RamblerUiFactory.matchWrap(activity, 5, 0));
        box.addView(RamblerUiFactory.fieldLabel(activity, "Instruction for this language", pal), RamblerUiFactory.matchWrap(activity, 12, 0));
        EditText instrIn = RamblerUiFactory.multiLineInput(activity, "e.g. Use British spelling and concise phrasing.", existing != null ? existing.instruction : "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 3, 8);
        box.addView(instrIn, RamblerUiFactory.matchWrap());
        CheckBox enBox = RamblerUiFactory.checkBox(activity, "Enable this language rule", 12f, pal.secondary, existing == null || existing.enabled);
        box.addView(enBox, RamblerUiFactory.matchWrap(activity, 8, 0));
        RamblerUiFactory.showValidatedDialog(activity, existing == null ? "New language rule" : "Edit language rule", RamblerUiFactory.wrapScroll(activity, box),
                "Save", existing != null ? "Delete" : null, onDelete, d -> {
                    String tag = RamblerCustomInstructionRules.normalizeLocaleTag(RamblerUiFactory.rawTextOf(tagIn)),
                            instr = RamblerCustomInstructionRules.sanitizeLocaleInstruction(RamblerUiFactory.rawTextOf(instrIn));
                    if (tag.isEmpty()) { Toast.makeText(activity, "Enter a valid language tag (e.g. bn-bd, en, en-gb, es, de).", Toast.LENGTH_SHORT).show(); return false; }
                    if (instr.isEmpty()) { Toast.makeText(activity, "Enter an instruction for this language.", Toast.LENGTH_SHORT).show(); return false; }
                    onSave.accept(new RamblerCustomInstructionRules.LocaleRule(tag, instr, enBox.isChecked())); return true;
                });
    }

    private static void showCommonLocalePicker(Activity activity, RamblerWaveformDialogs.SelectionConsumer onSelect) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        LinkedHashSet<String> tags = new LinkedHashSet<>();
        String dev = RamblerCustomInstructionRules.normalizeLocaleTag(Locale.getDefault().toLanguageTag());
        if (!dev.isEmpty()) { tags.add(dev); int dash = dev.indexOf('-'); if (dash > 0) tags.add(dev.substring(0, dash)); }
        Collections.addAll(tags, COMMON_LOCALE_TAGS);
        List<String> list = new ArrayList<>(tags); String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) { String t = list.get(i), l = RamblerCustomInstructionRules.formatLocaleDisplayLabel(t); labels[i] = l.equalsIgnoreCase(t) ? t : (l + " (" + t + ")"); }
        RamblerEnhancementsActivity.showTrackedDialog(activity, new AlertDialog.Builder(activity).setTitle("Choose language")
                .setItems(labels, (ig, w) -> { if (w >= 0 && w < list.size()) onSelect.accept(list.get(w)); }).setNegativeButton("Cancel", null));
    }

    private static View makeTriStateRow(Activity activity, String label, int[] st, RamblerWaveformDialogs.Palette pal) {
        LinearLayout[] r = {null}; TextView vv = RamblerUiFactory.text(activity, "", 12f, pal.secondary, true);
        Runnable sync = () -> { vv.setText(RamblerCustomInstructionRules.formatOverrideLabel(st[0])); vv.setTextColor(st[0] == RamblerCustomInstructionRules.OVERRIDE_INHERIT ? pal.secondary : pal.accent); };
        r[0] = RamblerUiFactory.clickableRow(activity, 12, 9, false, () -> { st[0] = (st[0] + 1) % 3; sync.run(); });
        r[0].addView(RamblerUiFactory.text(activity, label, 13f, pal.primary, false), RamblerUiFactory.weight1());
        sync.run(); r[0].addView(vv); r[0].setLayoutParams(RamblerUiFactory.matchWrap(activity, 5, 0)); return r[0];
    }

    private static void showManualPackageDialog(Activity activity, RamblerWaveformDialogs.SelectionConsumer onAdd) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        LinearLayout box = RamblerUiFactory.col(activity, 20, 10, 20, 4);
        EditText in = RamblerUiFactory.singleLineInput(activity, "com.example.app", null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        box.addView(in, RamblerUiFactory.matchWrap());
        RamblerUiFactory.showContentDialog(activity, "Add package name", box, "Add", () -> { String p = RamblerUiFactory.trimmedTextOf(in); if (!p.isEmpty()) onAdd.accept(p); }, "Cancel");
    }
}
