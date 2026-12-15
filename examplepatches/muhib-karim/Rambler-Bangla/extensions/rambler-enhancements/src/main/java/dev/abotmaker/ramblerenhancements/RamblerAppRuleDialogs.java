package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.text.InputType;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Searchable installed-apps picker and rule editor dialogs for per-app Rambler custom instructions.
 */
final class RamblerAppRuleDialogs {
    interface PackagesConsumer {
        void accept(List<String> selectedPackages);
    }

    interface RuleConsumer {
        void accept(RamblerCustomInstructionRules.Rule rule);
    }

    interface LocaleRuleConsumer {
        void accept(RamblerCustomInstructionRules.LocaleRule rule);
    }

    private static final String[] COMMON_LOCALE_TAGS = {
            "bn", "bn-bd", "bn-in",
            "en", "en-us", "en-gb", "es", "fr", "de", "it", "pt", "pt-br",
            "nl", "pl", "ru", "tr", "ar", "hi", "ja", "ko", "zh-cn", "zh-tw"
    };

    private RamblerAppRuleDialogs() {
    }

    static void showAppPickerDialog(
            Activity activity,
            String title,
            String subtitle,
            Collection<String> initialPackages,
            List<RamblerCustomInstructionRules.AppEntry> installedApps,
            PackagesConsumer onConfirm) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        LinkedHashSet<String> selected = new LinkedHashSet<>();
        if (initialPackages != null) {
            for (String pkg : initialPackages) {
                if (pkg != null && !pkg.trim().isEmpty()) selected.add(pkg.trim());
            }
        }

        List<RamblerCustomInstructionRules.AppEntry> allEntries = new ArrayList<>();
        Set<String> knownPackages = new LinkedHashSet<>();
        if (installedApps != null) {
            for (RamblerCustomInstructionRules.AppEntry entry : installedApps) {
                allEntries.add(entry);
                knownPackages.add(entry.packageName);
            }
        }
        for (String pkg : selected) {
            if (knownPackages.add(pkg)) {
                allEntries.add(new RamblerCustomInstructionRules.AppEntry(pkg, pkg));
            }
        }

        LinearLayout root = RamblerUiFactory.col(activity, 18, 10, 18, 4);
        if (subtitle != null && !subtitle.isEmpty()) {
            root.addView(RamblerUiFactory.text(activity, subtitle, 12f, pal.secondary, false),
                    RamblerUiFactory.matchWrap(activity, 0, 8));
        }

        EditText searchInput = RamblerUiFactory.singleLineInput(
                activity, "Search apps or package name...", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        root.addView(searchInput, RamblerUiFactory.matchWrap());

        TextView countLabel = RamblerUiFactory.fieldLabel(activity, "", pal);
        root.addView(countLabel, RamblerUiFactory.matchWrap(activity, 6, 6));

        LinearLayout listContainer = RamblerUiFactory.col(activity);
        root.addView(RamblerUiFactory.wrapScroll(activity, listContainer), RamblerUiFactory.matchHeight(activity, 320));

        Runnable rebuildList = () -> {
            String query = RamblerUiFactory.trimmedTextOf(searchInput).toLowerCase(Locale.ROOT);
            countLabel.setText(selected.size() + " app(s) selected");
            listContainer.removeAllViews();

            List<RamblerCustomInstructionRules.AppEntry> filtered = new ArrayList<>();
            for (RamblerCustomInstructionRules.AppEntry entry : allEntries) {
                if (query.isEmpty()
                        || entry.label.toLowerCase(Locale.ROOT).contains(query)
                        || entry.packageName.toLowerCase(Locale.ROOT).contains(query)) {
                    filtered.add(entry);
                }
            }
            Collections.sort(filtered, (a, b) -> {
                boolean aSel = selected.contains(a.packageName);
                boolean bSel = selected.contains(b.packageName);
                return aSel != bSel ? (aSel ? -1 : 1) : a.label.compareToIgnoreCase(b.label);
            });

            if (filtered.isEmpty()) {
                listContainer.addView(RamblerUiFactory.emptyMessage(activity,
                        allEntries.isEmpty()
                                ? "No launcher apps returned. Tap \"+ Package\" to add a package name."
                                : "No matching apps.", pal));
                return;
            }

            for (RamblerCustomInstructionRules.AppEntry entry : filtered) {
                LinearLayout row = RamblerUiFactory.rowCenter(activity, 4, 8, 4, 8);
                row.setClickable(true);
                row.setFocusable(true);

                CheckBox checkBox = new CheckBox(activity);
                checkBox.setChecked(selected.contains(entry.packageName));
                checkBox.setClickable(false);
                checkBox.setFocusable(false);
                row.addView(checkBox);

                LinearLayout textCol = RamblerUiFactory.col(activity, 8, 0, 0, 0);
                textCol.addView(RamblerUiFactory.text(activity, entry.label, 14f, pal.primary, true));
                TextView pkgView = RamblerUiFactory.text(activity, entry.packageName, 11f, pal.secondary, false);
                pkgView.setTypeface(Typeface.MONOSPACE);
                textCol.addView(pkgView);
                row.addView(textCol, RamblerUiFactory.weight1());

                row.setOnClickListener(v -> {
                    boolean nowChecked = !selected.contains(entry.packageName);
                    if (nowChecked) selected.add(entry.packageName);
                    else selected.remove(entry.packageName);
                    checkBox.setChecked(nowChecked);
                    countLabel.setText(selected.size() + " app(s) selected");
                });
                listContainer.addView(row, RamblerUiFactory.matchWrap());
            }
        };

        RamblerUiFactory.onTextChanged(searchInput, s -> rebuildList.run());
        rebuildList.run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(root)
                .setPositiveButton("Save", (ignored, which) -> onConfirm.accept(new ArrayList<>(selected)))
                .setNegativeButton("Cancel", null)
                .setNeutralButton("+ Package", null)
                .create();
        dialog.setOnShowListener(d -> {
            View neutralBtn = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (neutralBtn != null) {
                neutralBtn.setOnClickListener(v -> showManualPackageDialog(activity, pkg -> {
                    selected.add(pkg);
                    if (knownPackages.add(pkg)) {
                        allEntries.add(new RamblerCustomInstructionRules.AppEntry(pkg, pkg));
                    }
                    rebuildList.run();
                }));
            }
        });
        RamblerEnhancementsActivity.showTrackedDialog(activity, dialog);
    }

    static void showRuleEditorDialog(
            Activity activity,
            RamblerCustomInstructionRules.Rule existing,
            String prefillName,
            String prefillInstruction,
            List<RamblerCustomInstructionRules.AppEntry> installedApps,
            Map<String, String> labelMap,
            RuleConsumer onSave,
            Runnable onDelete) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);
        String ruleId = existing != null ? existing.id : ("rule_" + System.currentTimeMillis());
        LinkedHashSet<String> chosenPackages = new LinkedHashSet<>(
                existing != null ? existing.packages : Collections.emptyList());

        LinearLayout container = RamblerUiFactory.col(activity, 20, 12, 20, 6);
        container.addView(RamblerUiFactory.fieldLabel(activity, "Rule name", pal));
        EditText nameInput = RamblerUiFactory.singleLineInput(
                activity, "e.g. Casual lowercase",
                existing != null ? existing.name : (prefillName == null ? "" : prefillName), 0, null);
        container.addView(nameInput, RamblerUiFactory.matchWrap());

        container.addView(RamblerUiFactory.fieldLabel(activity, "Apps for this rule", pal),
                RamblerUiFactory.matchWrap(activity, 12, 0));
        TextView appsPickerRow = RamblerUiFactory.text(activity, "", 13f, pal.primary, false);
        appsPickerRow.setPadding(RamblerUiFactory.dp(activity, 12), RamblerUiFactory.dp(activity, 11),
                RamblerUiFactory.dp(activity, 12), RamblerUiFactory.dp(activity, 11));
        appsPickerRow.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
        appsPickerRow.setClickable(true);
        appsPickerRow.setFocusable(true);
        Runnable updateAppsLabel = () -> {
            if (chosenPackages.isEmpty()) {
                appsPickerRow.setText("Tap to choose apps (0 selected)");
                appsPickerRow.setTextColor(pal.accent);
            } else {
                appsPickerRow.setText(chosenPackages.size() + " app(s): "
                        + RamblerCustomInstructionRules.formatPackageList(chosenPackages, labelMap, 5));
                appsPickerRow.setTextColor(pal.primary);
            }
        };
        updateAppsLabel.run();
        appsPickerRow.setOnClickListener(v -> showAppPickerDialog(
                activity, "Choose apps",
                "This custom instruction will apply whenever you dictate in any checked app.",
                chosenPackages, installedApps, picked -> {
                    chosenPackages.clear();
                    chosenPackages.addAll(picked);
                    updateAppsLabel.run();
                }));
        container.addView(appsPickerRow, RamblerUiFactory.matchWrap(activity, 4, 0));

        container.addView(RamblerUiFactory.fieldLabel(activity,
                "Custom instruction (optional if using behavior overrides)", pal),
                RamblerUiFactory.matchWrap(activity, 12, 0));
        EditText instrInput = RamblerUiFactory.multiLineInput(
                activity, "Style rules applied in the selected apps...",
                existing != null ? existing.instruction : (prefillInstruction == null ? "" : prefillInstruction),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                3, 8);
        container.addView(instrInput, RamblerUiFactory.matchWrap());

        CheckBox combineBox = RamblerUiFactory.checkBox(
                activity, "Combine with Default instruction (otherwise replaces Default)",
                12f, pal.secondary, existing != null && existing.combineWithDefault);
        container.addView(combineBox, RamblerUiFactory.matchWrap(activity, 8, 0));

        container.addView(RamblerUiFactory.fieldLabel(activity, "Per-app behavior overrides", pal),
                RamblerUiFactory.matchWrap(activity, 14, 4));
        int[] appendOverride = {existing != null ? existing.appendOnlyOverride : RamblerCustomInstructionRules.OVERRIDE_INHERIT};
        int[] appContextOverride = {existing != null ? existing.appContextOverride : RamblerCustomInstructionRules.OVERRIDE_INHERIT};
        int[] stripPeriodOverride = {existing != null ? existing.stripTrailingPeriodOverride : RamblerCustomInstructionRules.OVERRIDE_INHERIT};
        container.addView(makeTriStateRow(activity, "Append-only dictation", appendOverride, pal));
        container.addView(makeTriStateRow(activity, "App context", appContextOverride, pal));
        container.addView(makeTriStateRow(activity, "Strip trailing period", stripPeriodOverride, pal));

        RamblerUiFactory.showValidatedDialog(
                activity,
                existing == null ? "Add app rule" : "Edit app rule",
                RamblerUiFactory.wrapScroll(activity, container),
                "Save",
                existing != null ? "Delete" : null,
                onDelete,
                dialog -> {
                    String instr = RamblerUiFactory.trimmedTextOf(instrInput);
                    boolean hasOverride = appendOverride[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT
                            || appContextOverride[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT
                            || stripPeriodOverride[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT;
                    if (instr.isEmpty() && !hasOverride) {
                        Toast.makeText(activity, "Enter a custom instruction or set a behavior override.", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if (chosenPackages.isEmpty()) {
                        Toast.makeText(activity, "Select at least one app.", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    String name = RamblerUiFactory.trimmedTextOf(nameInput);
                    if (name.isEmpty()) name = "Selected apps";
                    onSave.accept(new RamblerCustomInstructionRules.Rule(
                            ruleId, name, instr, chosenPackages, combineBox.isChecked(),
                            appendOverride[0], appContextOverride[0], stripPeriodOverride[0]));
                    return true;
                });
    }

    static void showLocaleRuleEditorDialog(
            Activity activity,
            RamblerCustomInstructionRules.LocaleRule existing,
            LocaleRuleConsumer onSave,
            Runnable onDelete) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        RamblerWaveformDialogs.Palette pal = RamblerUiFactory.palette(activity);

        LinearLayout container = RamblerUiFactory.col(activity, 20, 12, 20, 6);
        container.addView(RamblerUiFactory.fieldLabel(activity, "Language / locale tag (BCP-47)", pal));
        EditText tagInput = RamblerUiFactory.singleLineInput(
                activity, "e.g. bn-bd, en, en-gb, es, de, fr, ja",
                existing != null ? existing.localeTag : "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        container.addView(tagInput, RamblerUiFactory.matchWrap());

        TextView pickLocaleRow = RamblerUiFactory.linkAction(
                activity, "Pick common language…", 12f, pal.accent, 12, 9, 12, 9,
                () -> showCommonLocalePicker(activity, chosenTag -> {
                    tagInput.setText(chosenTag);
                    tagInput.setSelection(chosenTag.length());
                }));
        pickLocaleRow.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
        container.addView(pickLocaleRow, RamblerUiFactory.matchWrap(activity, 4, 0));

        container.addView(RamblerUiFactory.text(activity,
                "Use a 2-letter language (e.g. bn, es, de) to match all variants, or a region tag (e.g. bn-bd, en-gb) to match only that variant. Stacks with Default, Bangla script, and per-app rules.",
                11f, pal.secondary, false), RamblerUiFactory.matchWrap(activity, 5, 0));

        container.addView(RamblerUiFactory.fieldLabel(activity, "Instruction for this language", pal),
                RamblerUiFactory.matchWrap(activity, 12, 0));
        EditText instrInput = RamblerUiFactory.multiLineInput(
                activity, "e.g. Use British spelling and concise phrasing.",
                existing != null ? existing.instruction : "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                3, 8);
        container.addView(instrInput, RamblerUiFactory.matchWrap());

        CheckBox enabledBox = RamblerUiFactory.checkBox(
                activity, "Enable this language rule", 12f, pal.secondary, existing == null || existing.enabled);
        container.addView(enabledBox, RamblerUiFactory.matchWrap(activity, 8, 0));

        RamblerUiFactory.showValidatedDialog(
                activity,
                existing == null ? "New language rule" : "Edit language rule",
                RamblerUiFactory.wrapScroll(activity, container),
                "Save",
                existing != null ? "Delete" : null,
                onDelete,
                dialog -> {
                    String tag = RamblerCustomInstructionRules.normalizeLocaleTag(RamblerUiFactory.rawTextOf(tagInput));
                    String instr = RamblerCustomInstructionRules.sanitizeLocaleInstruction(RamblerUiFactory.rawTextOf(instrInput));
                    if (tag.isEmpty()) {
                        Toast.makeText(activity, "Enter a valid language tag (e.g. bn-bd, en, en-gb, es, de).", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    if (instr.isEmpty()) {
                        Toast.makeText(activity, "Enter an instruction for this language.", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                    onSave.accept(new RamblerCustomInstructionRules.LocaleRule(tag, instr, enabledBox.isChecked()));
                    return true;
                });
    }

    private static void showCommonLocalePicker(
            Activity activity, RamblerWaveformDialogs.SelectionConsumer onSelect) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        LinkedHashSet<String> tags = new LinkedHashSet<>();
        String deviceTag = RamblerCustomInstructionRules.normalizeLocaleTag(Locale.getDefault().toLanguageTag());
        if (!deviceTag.isEmpty()) {
            tags.add(deviceTag);
            int dash = deviceTag.indexOf('-');
            if (dash > 0) tags.add(deviceTag.substring(0, dash));
        }
        Collections.addAll(tags, COMMON_LOCALE_TAGS);
        List<String> tagList = new ArrayList<>(tags);
        String[] labels = new String[tagList.size()];
        for (int i = 0; i < tagList.size(); i++) {
            String tag = tagList.get(i);
            String label = RamblerCustomInstructionRules.formatLocaleDisplayLabel(tag);
            labels[i] = label.equalsIgnoreCase(tag) ? tag : (label + " (" + tag + ")");
        }
        RamblerEnhancementsActivity.showTrackedDialog(activity, new AlertDialog.Builder(activity)
                .setTitle("Choose language")
                .setItems(labels, (ignored, which) -> {
                    if (which >= 0 && which < tagList.size()) onSelect.accept(tagList.get(which));
                })
                .setNegativeButton("Cancel", null));
    }

    private static View makeTriStateRow(
            Activity activity, String label, int[] stateHolder, RamblerWaveformDialogs.Palette pal) {
        LinearLayout row = RamblerUiFactory.rowCenter(activity, 12, 9, 12, 9);
        row.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
        row.setClickable(true);
        row.setFocusable(true);
        row.addView(RamblerUiFactory.text(activity, label, 13f, pal.primary, false), RamblerUiFactory.weight1());
        TextView valueView = RamblerUiFactory.text(activity, "", 12f, pal.secondary, true);
        Runnable sync = () -> {
            valueView.setText(RamblerCustomInstructionRules.formatOverrideLabel(stateHolder[0]));
            valueView.setTextColor(stateHolder[0] == RamblerCustomInstructionRules.OVERRIDE_INHERIT ? pal.secondary : pal.accent);
        };
        sync.run();
        row.addView(valueView);
        row.setOnClickListener(v -> {
            stateHolder[0] = (stateHolder[0] + 1) % 3;
            sync.run();
        });
        row.setLayoutParams(RamblerUiFactory.matchWrap(activity, 5, 0));
        return row;
    }

    private static void showManualPackageDialog(
            Activity activity, RamblerWaveformDialogs.SelectionConsumer onAdd) {
        if (!RamblerUiFactory.isUsable(activity)) return;
        LinearLayout box = RamblerUiFactory.col(activity, 20, 10, 20, 4);
        EditText input = RamblerUiFactory.singleLineInput(
                activity, "com.example.app", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        box.addView(input, RamblerUiFactory.matchWrap());
        RamblerEnhancementsActivity.showTrackedDialog(activity, new AlertDialog.Builder(activity)
                .setTitle("Add package name")
                .setView(box)
                .setPositiveButton("Add", (ignored, which) -> {
                    String pkg = RamblerUiFactory.trimmedTextOf(input);
                    if (!pkg.isEmpty()) onAdd.accept(pkg);
                })
                .setNegativeButton("Cancel", null));
    }
}
