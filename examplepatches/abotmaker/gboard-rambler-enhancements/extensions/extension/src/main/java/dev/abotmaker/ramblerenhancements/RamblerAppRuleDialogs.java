package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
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
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        LinkedHashSet<String> selected = new LinkedHashSet<String>();
        if (initialPackages != null) {
            for (String pkg : initialPackages) {
                if (pkg != null && !pkg.trim().isEmpty()) {
                    selected.add(pkg.trim());
                }
            }
        }

        // Include any already-selected packages even if not in launcher list (e.g. manual entry).
        List<RamblerCustomInstructionRules.AppEntry> allEntries =
                new ArrayList<RamblerCustomInstructionRules.AppEntry>();
        Set<String> knownPackages = new LinkedHashSet<String>();
        if (installedApps != null) {
            for (RamblerCustomInstructionRules.AppEntry entry : installedApps) {
                allEntries.add(entry);
                knownPackages.add(entry.packageName);
            }
        }
        for (String pkg : selected) {
            if (!knownPackages.contains(pkg)) {
                allEntries.add(new RamblerCustomInstructionRules.AppEntry(pkg, pkg));
                knownPackages.add(pkg);
            }
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 18), dp(activity, 10), dp(activity, 18), dp(activity, 4));

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(subtitle);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            sub.setTextColor(pal.secondary);
            LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subParams.bottomMargin = dp(activity, 8);
            root.addView(sub, subParams);
        }

        EditText searchInput = new EditText(activity);
        searchInput.setHint(RamblerText.get(activity, R.string.rambler_app_picker_search_hint));
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        RamblerUiKit.styleInput(activity, searchInput);
        root.addView(searchInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView countLabel = new TextView(activity);
        countLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        countLabel.setTypeface(Typeface.DEFAULT_BOLD);
        countLabel.setTextColor(pal.accent);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countParams.topMargin = dp(activity, 6);
        countParams.bottomMargin = dp(activity, 6);
        root.addView(countLabel, countParams);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 320));
        root.addView(scroll, scrollParams);

        Runnable rebuildList = () -> {
            String query = searchInput.getText() == null
                    ? ""
                    : searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            countLabel.setText(RamblerText.quantity(
                    activity, R.plurals.rambler_apps_count_selected, selected.size(), selected.size()));
            listContainer.removeAllViews();

            List<RamblerCustomInstructionRules.AppEntry> filtered =
                    new ArrayList<RamblerCustomInstructionRules.AppEntry>();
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
                if (aSel != bSel) {
                    return aSel ? -1 : 1;
                }
                return a.label.compareToIgnoreCase(b.label);
            });

            if (filtered.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText(RamblerText.get(
                        activity,
                        allEntries.isEmpty()
                                ? R.string.rambler_app_picker_empty_no_apps
                                : R.string.rambler_app_picker_empty_no_matches));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(activity, 4), dp(activity, 12), dp(activity, 4), dp(activity, 12));
                listContainer.addView(empty);
                return;
            }

            for (RamblerCustomInstructionRules.AppEntry entry : filtered) {
                boolean isChosen = selected.contains(entry.packageName);
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(activity, 8), dp(activity, 8), dp(activity, 10), dp(activity, 8));
                row.setBackground(RamblerWaveformDialogs.tileBackground(activity, isChosen));
                row.setClickable(true);
                row.setFocusable(true);

                CheckBox checkBox = new CheckBox(activity);
                checkBox.setChecked(isChosen);
                checkBox.setClickable(false);
                checkBox.setFocusable(false);
                row.addView(checkBox);

                ImageView appIcon = RamblerAppIconCache.createIconView(
                        activity, entry.packageName, entry.label, 32);
                LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                        dp(activity, 32), dp(activity, 32));
                iconLp.leftMargin = dp(activity, 4);
                row.addView(appIcon, iconLp);

                LinearLayout textCol = new LinearLayout(activity);
                textCol.setOrientation(LinearLayout.VERTICAL);
                textCol.setPadding(dp(activity, 10), 0, 0, 0);

                TextView labelView = new TextView(activity);
                labelView.setText(entry.label);
                labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                labelView.setTypeface(Typeface.DEFAULT_BOLD);
                labelView.setTextColor(pal.primary);
                textCol.addView(labelView);

                TextView pkgView = new TextView(activity);
                pkgView.setText(entry.packageName);
                pkgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                pkgView.setTypeface(Typeface.MONOSPACE);
                pkgView.setTextColor(pal.secondary);
                textCol.addView(pkgView);

                row.addView(textCol, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
                row.setOnClickListener(v -> {
                    boolean nowChecked = !selected.contains(entry.packageName);
                    if (nowChecked) {
                        selected.add(entry.packageName);
                    } else {
                        selected.remove(entry.packageName);
                    }
                    checkBox.setChecked(nowChecked);
                    row.setBackground(RamblerWaveformDialogs.tileBackground(activity, nowChecked));
                    countLabel.setText(RamblerText.quantity(
                            activity, R.plurals.rambler_apps_count_selected, selected.size(), selected.size()));
                });
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rowLp.bottomMargin = dp(activity, 5);
                listContainer.addView(row, rowLp);
            }
        };

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                rebuildList.run();
            }
        });
        rebuildList.run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(root)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), (ignored, which) ->
                        onConfirm.accept(new ArrayList<String>(selected)))
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .setNeutralButton(RamblerText.get(activity, R.string.rambler_app_picker_add_pkg_btn), null)
                .create();

        dialog.setOnShowListener(d -> {
            View neutralBtn = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (neutralBtn != null) {
                neutralBtn.setOnClickListener(v -> showManualPackageDialog(activity, pkg -> {
                    selected.add(pkg);
                    if (!knownPackages.contains(pkg)) {
                        allEntries.add(new RamblerCustomInstructionRules.AppEntry(pkg, pkg));
                        knownPackages.add(pkg);
                    }
                    rebuildList.run();
                }));
            }
        });
        RamblerUiKit.showM3Dialog(dialog);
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
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        String ruleId = existing != null ? existing.id : ("rule_" + System.currentTimeMillis());
        LinkedHashSet<String> chosenPackages = new LinkedHashSet<String>(
                existing != null ? existing.packages : Collections.<String>emptyList());

        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 6));
        scroll.addView(container, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView nameLabel = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_app_rule_name_label), pal);
        container.addView(nameLabel);
        EditText nameInput = new EditText(activity);
        nameInput.setHint(RamblerText.get(activity, R.string.rambler_app_rule_name_hint));
        nameInput.setSingleLine(true);
        nameInput.setText(existing != null
                ? existing.name
                : (prefillName == null ? "" : prefillName));
        RamblerUiKit.styleInput(activity, nameInput);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nameLp.topMargin = dp(activity, 5);
        container.addView(nameInput, nameLp);

        TextView appsLabel = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_app_rule_apps_label), pal);
        LinearLayout.LayoutParams appsLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        appsLabelParams.topMargin = dp(activity, 12);
        container.addView(appsLabel, appsLabelParams);

        LinearLayout appsPickerBox = new LinearLayout(activity);
        appsPickerBox.setOrientation(LinearLayout.VERTICAL);
        appsPickerBox.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        appsPickerBox.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
        appsPickerBox.setClickable(true);
        appsPickerBox.setFocusable(true);

        TextView appsPickerRow = new TextView(activity);
        appsPickerRow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        appsPickerRow.setTextColor(pal.primary);
        appsPickerBox.addView(appsPickerRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout appsIconsHolder = new LinearLayout(activity);
        appsIconsHolder.setOrientation(LinearLayout.HORIZONTAL);
        appsPickerBox.addView(appsIconsHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Runnable updateAppsLabel = () -> {
            appsIconsHolder.removeAllViews();
            if (chosenPackages.isEmpty()) {
                appsPickerRow.setText(RamblerText.get(activity, R.string.rambler_app_rule_apps_empty));
                appsPickerRow.setTextColor(pal.accent);
                appsIconsHolder.setVisibility(View.GONE);
            } else {
                appsPickerRow.setText(RamblerText.quantity(
                        activity,
                        R.plurals.rambler_apps_count_list,
                        chosenPackages.size(),
                        chosenPackages.size(),
                        RamblerCustomInstructionRules.formatPackageList(
                                activity, chosenPackages, labelMap, 5)));
                appsPickerRow.setTextColor(pal.primary);
                LinearLayout strip = RamblerAppIconCache.createIconStrip(
                        activity, new ArrayList<String>(chosenPackages), labelMap, 5, 22);
                if (strip != null) {
                    LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    sLp.topMargin = dp(activity, 7);
                    appsIconsHolder.addView(strip, sLp);
                    appsIconsHolder.setVisibility(View.VISIBLE);
                } else {
                    appsIconsHolder.setVisibility(View.GONE);
                }
            }
        };
        updateAppsLabel.run();
        appsPickerBox.setOnClickListener(v -> showAppPickerDialog(
                activity,
                RamblerText.get(activity, R.string.rambler_app_rule_apps_picker_title),
                RamblerText.get(activity, R.string.rambler_app_rule_apps_picker_subtitle),
                chosenPackages,
                installedApps,
                picked -> {
                    chosenPackages.clear();
                    chosenPackages.addAll(picked);
                    updateAppsLabel.run();
                }));
        LinearLayout.LayoutParams appsRowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        appsRowParams.topMargin = dp(activity, 5);
        container.addView(appsPickerBox, appsRowParams);

        TextView instrLabel = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_app_rule_instr_label), pal);
        LinearLayout.LayoutParams instrLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        instrLabelParams.topMargin = dp(activity, 12);
        container.addView(instrLabel, instrLabelParams);

        EditText instrInput = new EditText(activity);
        instrInput.setHint(RamblerText.get(activity, R.string.rambler_app_rule_instr_hint));
        instrInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        instrInput.setMinLines(3);
        instrInput.setMaxLines(8);
        instrInput.setGravity(Gravity.TOP | Gravity.START);
        instrInput.setText(existing != null
                ? existing.instruction
                : (prefillInstruction == null ? "" : prefillInstruction));
        RamblerUiKit.styleInput(activity, instrInput);
        LinearLayout.LayoutParams instrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        instrLp.topMargin = dp(activity, 5);
        container.addView(instrInput, instrLp);

        List<RamblerUiKit.TemplateChip> ruleTemplates = new ArrayList<RamblerUiKit.TemplateChip>();
        ruleTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_app_rule_tmpl_casual_chat),
                "Use relaxed, natural conversational phrasing. Keep replies concise and skip trailing periods on short messages."));
        ruleTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_app_rule_tmpl_work_email),
                "Write in polished, polite professional prose with clear paragraph breaks and proper punctuation."));
        ruleTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_app_rule_tmpl_bullet_notes),
                "Format ideas as concise, scannable bullet points with clear action items."));
        ruleTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_app_rule_tmpl_technical),
                "Preserve exact technical terms, camelCase identifiers, CLI flags, and file paths without altering spelling."));
        ruleTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_app_rule_tmpl_clean_concise),
                "Remove filler words, fix grammar, and keep phrasing clear and concise without changing my meaning."));
        final String[] lastAutoFilledName = {null};
        final boolean[] syncingFromTemplate = {false};
        RamblerUiKit.TemplateChipStrip templateStrip = RamblerUiKit.addStarterTemplateStrip(
                activity,
                container,
                RamblerText.get(activity, R.string.rambler_prod_starter_templates_header),
                ruleTemplates,
                chip -> {
                    syncingFromTemplate[0] = true;
                    try {
                        instrInput.setText(chip.value);
                        instrInput.setSelection(chip.value.length());
                        String currentName = nameInput.getText() == null
                                ? ""
                                : nameInput.getText().toString().trim();
                        if (shouldAutoFillRuleName(currentName, lastAutoFilledName[0], ruleTemplates)) {
                            nameInput.setText(chip.label);
                            nameInput.setSelection(chip.label.length());
                            lastAutoFilledName[0] = chip.label;
                        }
                    } finally {
                        syncingFromTemplate[0] = false;
                    }
                });
        syncMatchingTemplateSelection(templateStrip, ruleTemplates, instrInput.getText());
        nameInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!syncingFromTemplate[0]) {
                    String edited = s == null ? "" : s.toString().trim();
                    if (lastAutoFilledName[0] != null && !lastAutoFilledName[0].equalsIgnoreCase(edited)) {
                        lastAutoFilledName[0] = null;
                    }
                }
            }
        });
        instrInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!syncingFromTemplate[0]) {
                    syncMatchingTemplateSelection(templateStrip, ruleTemplates, s);
                }
            }
        });

        RamblerUiKit.DialogSwitchRow combineBox = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_app_rule_combine_checkbox),
                existing != null && existing.combineWithDefault,
                null);
        LinearLayout.LayoutParams combineParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        combineParams.topMargin = dp(activity, 10);
        container.addView(combineBox.view, combineParams);

        TextView overridesHeader = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_app_rule_overrides_header), pal);
        LinearLayout.LayoutParams overridesHeaderParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        overridesHeaderParams.topMargin = dp(activity, 14);
        overridesHeaderParams.bottomMargin = dp(activity, 4);
        container.addView(overridesHeader, overridesHeaderParams);

        final int[] appendOverride = {existing != null
                ? existing.appendOnlyOverride
                : RamblerCustomInstructionRules.OVERRIDE_INHERIT};
        final int[] appContextOverride = {existing != null
                ? existing.appContextOverride
                : RamblerCustomInstructionRules.OVERRIDE_INHERIT};
        final int[] stripPeriodOverride = {existing != null
                ? existing.stripTrailingPeriodOverride
                : RamblerCustomInstructionRules.OVERRIDE_INHERIT};

        container.addView(makeTriStateRow(
                activity,
                RamblerText.get(activity, R.string.rambler_app_rule_override_append_only),
                appendOverride,
                pal));
        container.addView(makeTriStateRow(
                activity,
                RamblerText.get(activity, R.string.rambler_app_rule_override_app_context),
                appContextOverride,
                pal));
        container.addView(makeTriStateRow(
                activity,
                RamblerText.get(activity, R.string.rambler_app_rule_override_strip_period),
                stripPeriodOverride,
                pal));

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(
                        activity,
                        existing == null
                                ? R.string.rambler_app_rule_title_add
                                : R.string.rambler_app_rule_title_edit))
                .setView(scroll)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), null)
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null);
        if (existing != null && onDelete != null) {
            builder.setNeutralButton(
                    RamblerText.get(activity, R.string.rambler_common_delete),
                    (ignored, which) -> onDelete.run());
        }
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> {
            View saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (saveBtn != null) {
                saveBtn.setOnClickListener(v -> {
                    String instr = instrInput.getText() == null
                            ? ""
                            : instrInput.getText().toString().trim();
                    boolean hasOverride =
                            appendOverride[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT
                                    || appContextOverride[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT
                                    || stripPeriodOverride[0] != RamblerCustomInstructionRules.OVERRIDE_INHERIT;
                    if (instr.isEmpty() && !hasOverride) {
                        Toast.makeText(
                                        activity,
                                        RamblerText.get(activity, R.string.rambler_app_rule_err_empty),
                                        Toast.LENGTH_SHORT)
                                .show();
                        return;
                    }
                    if (chosenPackages.isEmpty()) {
                        Toast.makeText(
                                        activity,
                                        RamblerText.get(activity, R.string.rambler_app_rule_err_no_apps),
                                        Toast.LENGTH_SHORT)
                                .show();
                        return;
                    }
                    String name = nameInput.getText() == null
                            ? ""
                            : nameInput.getText().toString().trim();
                    if (name.isEmpty()) {
                        name = RamblerText.get(activity, R.string.rambler_app_rule_default_name);
                    }
                    onSave.accept(new RamblerCustomInstructionRules.Rule(
                            ruleId,
                            name,
                            instr,
                            chosenPackages,
                            combineBox.isChecked(),
                            appendOverride[0],
                            appContextOverride[0],
                            stripPeriodOverride[0]));
                    dialog.dismiss();
                });
            }
        });
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void showLocaleRuleEditorDialog(
            Activity activity,
            RamblerCustomInstructionRules.LocaleRule existing,
            LocaleRuleConsumer onSave,
            Runnable onDelete) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 6));
        scroll.addView(container, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView tagLabel = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_locale_rule_tag_label), pal);
        container.addView(tagLabel);

        EditText tagInput = new EditText(activity);
        tagInput.setHint(RamblerText.get(activity, R.string.rambler_locale_rule_tag_hint));
        tagInput.setSingleLine(true);
        tagInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        tagInput.setText(existing != null ? existing.localeTag : "");
        RamblerUiKit.styleInput(activity, tagInput);
        LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tagLp.topMargin = dp(activity, 5);
        container.addView(tagInput, tagLp);

        TextView pickLocaleRow = new TextView(activity);
        pickLocaleRow.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 12), dp(activity, 9));
        pickLocaleRow.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
        pickLocaleRow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        pickLocaleRow.setTypeface(Typeface.DEFAULT_BOLD);
        pickLocaleRow.setTextColor(pal.accent);
        pickLocaleRow.setText(RamblerText.get(activity, R.string.rambler_locale_rule_pick_common));
        pickLocaleRow.setClickable(true);
        pickLocaleRow.setFocusable(true);
        pickLocaleRow.setOnClickListener(v -> showCommonLocalePicker(activity, chosenTag -> {
            tagInput.setText(chosenTag);
            tagInput.setSelection(chosenTag.length());
        }));
        LinearLayout.LayoutParams pickParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pickParams.topMargin = dp(activity, 4);
        container.addView(pickLocaleRow, pickParams);

        TextView tagHelp = new TextView(activity);
        tagHelp.setText(RamblerText.get(activity, R.string.rambler_locale_rule_tag_help));
        tagHelp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tagHelp.setTextColor(pal.secondary);
        LinearLayout.LayoutParams helpParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        helpParams.topMargin = dp(activity, 5);
        container.addView(tagHelp, helpParams);

        TextView instrLabel = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_locale_rule_instr_label), pal);
        LinearLayout.LayoutParams instrLabelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        instrLabelParams.topMargin = dp(activity, 12);
        container.addView(instrLabel, instrLabelParams);

        EditText instrInput = new EditText(activity);
        instrInput.setHint(RamblerText.get(activity, R.string.rambler_locale_rule_instr_hint));
        instrInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        instrInput.setMinLines(3);
        instrInput.setMaxLines(8);
        instrInput.setGravity(Gravity.TOP | Gravity.START);
        instrInput.setText(existing != null ? existing.instruction : "");
        RamblerUiKit.styleInput(activity, instrInput);
        LinearLayout.LayoutParams locInstrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        locInstrLp.topMargin = dp(activity, 5);
        container.addView(instrInput, locInstrLp);

        List<RamblerUiKit.TemplateChip> localeTemplates = new ArrayList<RamblerUiKit.TemplateChip>();
        localeTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_locale_rule_tmpl_uk),
                "en-gb|Use British English spelling (colour, organise, realise) and natural UK phrasing."));
        localeTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_locale_rule_tmpl_es),
                "es|Usa espa\u00f1ol natural e informal (tuteo), con ortograf\u00eda y acentos correctos."));
        localeTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_locale_rule_tmpl_de),
                "de|Nutze korrektes, klares Hochdeutsch mit h\u00f6flicher Sie-Anrede und sauberer Zeichensetzung."));
        localeTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_locale_rule_tmpl_fr),
                "fr|Utilise un fran\u00e7ais naturel et soign\u00e9 avec les accents et la ponctuation corrects."));
        localeTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_locale_rule_tmpl_clean),
                "|Remove filler words and keep phrasing clear, natural, and concise in this language."));
        final String[] preTemplateTag = {
                tagInput.getText() == null ? "" : tagInput.getText().toString().trim()
        };
        final String[] lastAutoFilledTag = {null};
        final boolean[] syncingLocaleTemplate = {false};
        RamblerUiKit.TemplateChipStrip localeTemplateStrip = RamblerUiKit.addStarterTemplateStrip(
                activity,
                container,
                RamblerText.get(activity, R.string.rambler_prod_starter_templates_header),
                localeTemplates,
                chip -> {
                    int sep = chip.value.indexOf('|');
                    String presetTag = sep >= 0 ? chip.value.substring(0, sep) : "";
                    String presetText = sep >= 0 ? chip.value.substring(sep + 1) : chip.value;
                    syncingLocaleTemplate[0] = true;
                    try {
                        String currentTag = tagInput.getText() == null
                                ? ""
                                : tagInput.getText().toString().trim();
                        if (!presetTag.isEmpty()) {
                            if (lastAutoFilledTag[0] == null) {
                                preTemplateTag[0] = currentTag;
                            }
                            tagInput.setText(presetTag);
                            tagInput.setSelection(presetTag.length());
                            lastAutoFilledTag[0] = presetTag;
                        } else if (lastAutoFilledTag[0] != null
                                && currentTag.equalsIgnoreCase(lastAutoFilledTag[0])) {
                            String restored = preTemplateTag[0] == null ? "" : preTemplateTag[0];
                            tagInput.setText(restored);
                            tagInput.setSelection(restored.length());
                            lastAutoFilledTag[0] = null;
                        }
                        instrInput.setText(presetText);
                        instrInput.setSelection(presetText.length());
                    } finally {
                        syncingLocaleTemplate[0] = false;
                    }
                });
        syncMatchingLocaleTemplateSelection(
                localeTemplateStrip, localeTemplates, tagInput.getText(), instrInput.getText());
        TextWatcher localeSyncWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!syncingLocaleTemplate[0]) {
                    if (s == tagInput.getText()) {
                        String editedTag = s == null ? "" : s.toString().trim();
                        if (lastAutoFilledTag[0] == null
                                || !editedTag.equalsIgnoreCase(lastAutoFilledTag[0])) {
                            preTemplateTag[0] = editedTag;
                            lastAutoFilledTag[0] = null;
                        }
                    }
                    syncMatchingLocaleTemplateSelection(
                            localeTemplateStrip, localeTemplates, tagInput.getText(), instrInput.getText());
                }
            }
        };
        tagInput.addTextChangedListener(localeSyncWatcher);
        instrInput.addTextChangedListener(localeSyncWatcher);

        RamblerUiKit.DialogSwitchRow enabledBox = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_locale_rule_enable_checkbox),
                existing == null || existing.enabled,
                null);
        LinearLayout.LayoutParams enabledParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        enabledParams.topMargin = dp(activity, 10);
        container.addView(enabledBox.view, enabledParams);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(
                        activity,
                        existing == null
                                ? R.string.rambler_locale_rule_title_add
                                : R.string.rambler_locale_rule_title_edit))
                .setView(scroll)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), null)
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null);
        if (existing != null && onDelete != null) {
            builder.setNeutralButton(
                    RamblerText.get(activity, R.string.rambler_common_delete),
                    (ignored, which) -> onDelete.run());
        }
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(ignored -> {
            View saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if (saveBtn != null) {
                saveBtn.setOnClickListener(v -> {
                    String rawTag = tagInput.getText() == null ? "" : tagInput.getText().toString();
                    String tag = RamblerCustomInstructionRules.normalizeLocaleTag(rawTag);
                    String rawInstr = instrInput.getText() == null
                            ? ""
                            : instrInput.getText().toString();
                    String instr = RamblerCustomInstructionRules.sanitizeLocaleInstruction(rawInstr);
                    if (tag.isEmpty()) {
                        Toast.makeText(
                                activity,
                                RamblerText.get(activity, R.string.rambler_locale_rule_err_tag),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (instr.isEmpty()) {
                        Toast.makeText(
                                activity,
                                RamblerText.get(activity, R.string.rambler_locale_rule_err_instr),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    onSave.accept(new RamblerCustomInstructionRules.LocaleRule(
                            tag, instr, enabledBox.isChecked()));
                    dialog.dismiss();
                });
            }
        });
        RamblerUiKit.showM3Dialog(dialog);
    }

    private static void showCommonLocalePicker(
            Activity activity, RamblerWaveformDialogs.SelectionConsumer onSelect) {
        LinkedHashSet<String> tags = new LinkedHashSet<String>();
        String deviceTag = RamblerCustomInstructionRules.normalizeLocaleTag(
                Locale.getDefault().toLanguageTag());
        if (!deviceTag.isEmpty()) {
            tags.add(deviceTag);
            int dash = deviceTag.indexOf('-');
            if (dash > 0) {
                tags.add(deviceTag.substring(0, dash));
            }
        }
        Collections.addAll(tags, COMMON_LOCALE_TAGS);
        final List<String> tagList = new ArrayList<String>(tags);
        String[] labels = new String[tagList.size()];
        for (int i = 0; i < tagList.size(); i++) {
            String tag = tagList.get(i);
            String label = RamblerCustomInstructionRules.formatLocaleDisplayLabel(activity, tag);
            labels[i] = label.equalsIgnoreCase(tag) ? tag : (label + " (" + tag + ")");
        }
        AlertDialog pickerDialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(activity, R.string.rambler_locale_rule_picker_title))
                .setItems(labels, (ignored, which) -> {
                    if (which >= 0 && which < tagList.size()) {
                        onSelect.accept(tagList.get(which));
                    }
                })
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(pickerDialog);
    }

    private static View makeTriStateRow(
            Activity activity,
            String label,
            int[] stateHolder,
            RamblerWaveformDialogs.Palette pal) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 12), dp(activity, 9));
        row.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
        row.setClickable(true);
        row.setFocusable(true);

        TextView titleView = new TextView(activity);
        titleView.setText(label);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        titleView.setTextColor(pal.primary);
        row.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView valueView = new TextView(activity);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        valueView.setTypeface(Typeface.DEFAULT_BOLD);
        Runnable syncValue = () -> {
            valueView.setText(RamblerCustomInstructionRules.formatOverrideLabel(activity, stateHolder[0]));
            valueView.setTextColor(
                    stateHolder[0] == RamblerCustomInstructionRules.OVERRIDE_INHERIT
                            ? pal.secondary
                            : pal.accent);
        };
        syncValue.run();
        row.addView(valueView);

        row.setOnClickListener(v -> {
            stateHolder[0] = (stateHolder[0] + 1) % 3;
            syncValue.run();
        });

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(activity, 5);
        row.setLayoutParams(params);
        return row;
    }

    private static void showManualPackageDialog(
            Activity activity, RamblerWaveformDialogs.SelectionConsumer onAdd) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(activity, 20), dp(activity, 10), dp(activity, 20), dp(activity, 4));

        EditText input = new EditText(activity);
        input.setHint(RamblerText.get(activity, R.string.rambler_app_picker_manual_hint));
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        RamblerUiKit.styleInput(activity, input);
        box.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        AlertDialog manualDialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(activity, R.string.rambler_app_picker_manual_title))
                .setView(box)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_add), (ignored, which) -> {
                    String pkg = input.getText() == null ? "" : input.getText().toString().trim();
                    if (!pkg.isEmpty()) {
                        onAdd.accept(pkg);
                    }
                })
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(manualDialog);
    }

    private static boolean shouldAutoFillRuleName(
            String currentName,
            String lastAutoFilledName,
            List<RamblerUiKit.TemplateChip> templates) {
        if (currentName == null || currentName.isEmpty()) {
            return true;
        }
        if (lastAutoFilledName != null && currentName.equalsIgnoreCase(lastAutoFilledName)) {
            return true;
        }
        for (RamblerUiKit.TemplateChip template : templates) {
            if (currentName.equalsIgnoreCase(template.label)) {
                return true;
            }
        }
        return false;
    }

    private static void syncMatchingTemplateSelection(
            RamblerUiKit.TemplateChipStrip strip,
            List<RamblerUiKit.TemplateChip> templates,
            CharSequence currentText) {
        String text = currentText == null ? "" : currentText.toString().trim();
        for (RamblerUiKit.TemplateChip template : templates) {
            if (text.equals(template.value)) {
                strip.setSelectedLabel(template.label);
                return;
            }
        }
        strip.clearSelection();
    }

    private static void syncMatchingLocaleTemplateSelection(
            RamblerUiKit.TemplateChipStrip strip,
            List<RamblerUiKit.TemplateChip> templates,
            CharSequence currentTagSeq,
            CharSequence currentInstrSeq) {
        String tag = currentTagSeq == null ? "" : currentTagSeq.toString().trim();
        String instr = currentInstrSeq == null ? "" : currentInstrSeq.toString().trim();
        for (RamblerUiKit.TemplateChip template : templates) {
            int sep = template.value.indexOf('|');
            String presetTag = sep >= 0 ? template.value.substring(0, sep) : "";
            String presetText = sep >= 0 ? template.value.substring(sep + 1) : template.value;
            if (instr.equals(presetText)
                    && (presetTag.isEmpty() || tag.equalsIgnoreCase(presetTag))) {
                strip.setSelectedLabel(template.label);
                return;
            }
        }
        strip.clearSelection();
    }

    private static TextView makeFieldLabel(
            Context context, String text, RamblerWaveformDialogs.Palette pal) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(pal.accent);
        return view;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
