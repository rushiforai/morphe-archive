package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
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
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Dialog builders for v1.2.0 productivity features: Voice Snippets, Find &amp; Replace rules,
 * searchable Local Dictation History viewer, and Max Dictation Duration picker.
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
    private static final int[] DURATION_LABEL_RES = {
            R.string.rambler_duration_gboard_default,
            R.string.rambler_duration_preset_2m,
            R.string.rambler_duration_preset_3m,
            R.string.rambler_duration_preset_5m,
            R.string.rambler_duration_preset_10m,
            R.string.rambler_duration_preset_15m,
            R.string.rambler_duration_preset_30m,
            R.string.rambler_duration_preset_custom
    };

    private RamblerProductivityDialogs() {
    }

    static void showSnippetEditorDialog(
            Activity activity,
            RamblerTextPipeline.SnippetRule existing,
            SnippetConsumer onSave,
            Runnable onDelete) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        String id = existing != null ? existing.id : ("snip_" + System.currentTimeMillis());

        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 6));
        scroll.addView(container, matchWrap());

        container.addView(makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_prod_snippet_trigger_label), pal));
        EditText triggerInput = new EditText(activity);
        triggerInput.setHint(RamblerText.get(activity, R.string.rambler_prod_snippet_trigger_hint));
        triggerInput.setSingleLine(true);
        triggerInput.setText(existing == null ? "" : existing.trigger);
        RamblerUiKit.styleInput(activity, triggerInput);
        LinearLayout.LayoutParams trigLp = matchWrap();
        trigLp.topMargin = dp(activity, 5);
        container.addView(triggerInput, trigLp);

        TextView expLabel = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_prod_snippet_expansion_label), pal);
        LinearLayout.LayoutParams expLabelParams = matchWrap();
        expLabelParams.topMargin = dp(activity, 12);
        container.addView(expLabel, expLabelParams);

        EditText expansionInput = new EditText(activity);
        expansionInput.setHint(RamblerText.get(activity, R.string.rambler_prod_snippet_expansion_hint));
        expansionInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        expansionInput.setMinLines(2);
        expansionInput.setMaxLines(6);
        expansionInput.setGravity(Gravity.TOP | Gravity.START);
        expansionInput.setText(existing == null ? "" : existing.expansion);
        RamblerUiKit.styleInput(activity, expansionInput);
        LinearLayout.LayoutParams expInputLp = matchWrap();
        expInputLp.topMargin = dp(activity, 5);
        container.addView(expansionInput, expInputLp);

        List<RamblerUiKit.TemplateChip> snippetTemplates = new ArrayList<RamblerUiKit.TemplateChip>();
        snippetTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_prod_snippet_tmpl_email),
                "my email|name@example.com"));
        snippetTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_prod_snippet_tmpl_phone),
                "my phone|+1 (555) 010-9999"));
        snippetTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_prod_snippet_tmpl_calendar),
                "my calendar|https://cal.com/yourname"));
        snippetTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_prod_snippet_tmpl_signoff),
                "email sign off|Best regards,\nYour Name"));
        snippetTemplates.add(new RamblerUiKit.TemplateChip(
                RamblerText.get(activity, R.string.rambler_prod_snippet_tmpl_address),
                "my address|123 Main St, City, ST 12345"));
        final String[] lastAutoFilledTrigger = {null};
        final boolean[] syncingSnippetTemplate = {false};
        RamblerUiKit.TemplateChipStrip snippetTemplateStrip = RamblerUiKit.addStarterTemplateStrip(
                activity,
                container,
                RamblerText.get(activity, R.string.rambler_prod_starter_templates_header),
                snippetTemplates,
                chip -> {
                    int sep = chip.value.indexOf('|');
                    String trig = sep >= 0 ? chip.value.substring(0, sep) : "";
                    String exp = sep >= 0 ? chip.value.substring(sep + 1) : chip.value;
                    syncingSnippetTemplate[0] = true;
                    try {
                        String currentTrig = triggerInput.getText() == null
                                ? ""
                                : triggerInput.getText().toString().trim();
                        if (shouldAutoFillSnippetTrigger(
                                currentTrig, lastAutoFilledTrigger[0], snippetTemplates)) {
                            triggerInput.setText(trig);
                            triggerInput.setSelection(trig.length());
                            lastAutoFilledTrigger[0] = trig;
                        }
                        expansionInput.setText(exp);
                        expansionInput.setSelection(exp.length());
                    } finally {
                        syncingSnippetTemplate[0] = false;
                    }
                });
        syncMatchingSnippetTemplateSelection(
                snippetTemplateStrip, snippetTemplates, expansionInput.getText());
        triggerInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!syncingSnippetTemplate[0]) {
                    String edited = s == null ? "" : s.toString().trim();
                    if (lastAutoFilledTrigger[0] != null
                            && !lastAutoFilledTrigger[0].equalsIgnoreCase(edited)) {
                        lastAutoFilledTrigger[0] = null;
                    }
                }
            }
        });
        expansionInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!syncingSnippetTemplate[0]) {
                    syncMatchingSnippetTemplateSelection(
                            snippetTemplateStrip, snippetTemplates, s);
                }
            }
        });

        RamblerUiKit.DialogSwitchRow enabledBox = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_prod_enabled_checkbox),
                existing == null || existing.enabled,
                null);
        LinearLayout.LayoutParams enParams = matchWrap();
        enParams.topMargin = dp(activity, 10);
        container.addView(enabledBox.view, enParams);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(
                        activity,
                        existing == null
                                ? R.string.rambler_prod_snippet_title_add
                                : R.string.rambler_prod_snippet_title_edit))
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
                    String trigger = triggerInput.getText() == null
                            ? ""
                            : triggerInput.getText().toString().trim();
                    String expansion = expansionInput.getText() == null
                            ? ""
                            : expansionInput.getText().toString();
                    if (trigger.isEmpty()) {
                        Toast.makeText(
                                        activity,
                                        RamblerText.get(activity, R.string.rambler_prod_snippet_err_trigger),
                                        Toast.LENGTH_SHORT)
                                .show();
                        return;
                    }
                    if (expansion.isEmpty()) {
                        Toast.makeText(
                                        activity,
                                        RamblerText.get(activity, R.string.rambler_prod_snippet_err_expansion),
                                        Toast.LENGTH_SHORT)
                                .show();
                        return;
                    }
                    onSave.accept(new RamblerTextPipeline.SnippetRule(
                            id, trigger, expansion, enabledBox.isChecked()));
                    dialog.dismiss();
                });
            }
        });
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void showReplaceRuleEditorDialog(
            Activity activity,
            RamblerTextPipeline.ReplaceRule existing,
            List<RamblerCustomInstructionRules.AppEntry> installedApps,
            Map<String, String> labelMap,
            ReplaceRuleConsumer onSave,
            Runnable onDelete) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        String id = existing != null ? existing.id : ("rep_" + System.currentTimeMillis());
        LinkedHashSet<String> scopedPackages = new LinkedHashSet<String>(
                existing != null ? existing.packages : Collections.<String>emptyList());

        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 6));
        scroll.addView(container, matchWrap());

        container.addView(makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_prod_replace_find_label), pal));
        EditText findInput = new EditText(activity);
        findInput.setHint(RamblerText.get(activity, R.string.rambler_prod_replace_find_hint));
        findInput.setSingleLine(true);
        findInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        findInput.setText(existing == null ? "" : existing.find);
        RamblerUiKit.styleInput(activity, findInput);
        LinearLayout.LayoutParams findLp = matchWrap();
        findLp.topMargin = dp(activity, 5);
        container.addView(findInput, findLp);

        TextView repLabel = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_prod_replace_with_label), pal);
        LinearLayout.LayoutParams repLabelParams = matchWrap();
        repLabelParams.topMargin = dp(activity, 12);
        container.addView(repLabel, repLabelParams);

        EditText replaceInput = new EditText(activity);
        replaceInput.setHint(RamblerText.get(activity, R.string.rambler_prod_replace_with_hint));
        replaceInput.setSingleLine(true);
        replaceInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        replaceInput.setText(existing == null ? "" : existing.replace);
        RamblerUiKit.styleInput(activity, replaceInput);
        LinearLayout.LayoutParams repInLp = matchWrap();
        repInLp.topMargin = dp(activity, 5);
        container.addView(replaceInput, repInLp);

        RamblerUiKit.DialogSwitchRow regexBox = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_prod_replace_regex_checkbox),
                existing != null && existing.regex,
                null);
        LinearLayout.LayoutParams rxParams = matchWrap();
        rxParams.topMargin = dp(activity, 8);
        LinearLayout matchingBox = new LinearLayout(activity);
        matchingBox.setOrientation(LinearLayout.VERTICAL);
        matchingBox.setTag("replace_advanced");
        matchingBox.setVisibility(View.GONE);
        int matchingChanged = (existing != null && existing.regex ? 1 : 0)
                + (existing != null && existing.caseSensitive ? 1 : 0);
        String matchingLabel = RamblerText.get(activity, R.string.rambler_adv_regex);
        TextView matchingToggle = RamblerUiKit.createPillButton(
                activity,
                matchingChanged == 0
                        ? matchingLabel
                        : RamblerText.format(
                                activity,
                                R.string.rambler_adv_byok_changed,
                                matchingLabel,
                                matchingChanged),
                false,
                pal,
                () -> matchingBox.setVisibility(matchingBox.getVisibility() == View.VISIBLE
                        ? View.GONE
                        : View.VISIBLE));
        matchingToggle.setTag("replace_advanced_toggle");
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        toggleParams.topMargin = dp(activity, 10);
        container.addView(matchingToggle, toggleParams);
        matchingBox.addView(regexBox.view, rxParams);
        container.addView(matchingBox);

        RamblerUiKit.DialogSwitchRow caseBox = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_prod_replace_case_checkbox),
                existing != null && existing.caseSensitive,
                null);
        LinearLayout.LayoutParams caseLp = matchWrap();
        caseLp.topMargin = dp(activity, 6);
        matchingBox.addView(caseBox.view, caseLp);

        RamblerUiKit.DialogSwitchRow enabledBox = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_prod_enabled_checkbox),
                existing == null || existing.enabled,
                null);
        LinearLayout.LayoutParams repEnLp = matchWrap();
        repEnLp.topMargin = dp(activity, 10);
        container.addView(enabledBox.view, repEnLp);

        TextView scopeLabel = makeFieldLabel(
                activity, RamblerText.get(activity, R.string.rambler_prod_replace_scope_label), pal);
        LinearLayout.LayoutParams scopeLabelParams = matchWrap();
        scopeLabelParams.topMargin = dp(activity, 10);
        container.addView(scopeLabel, scopeLabelParams);

        TextView scopeRow = new TextView(activity);
        scopeRow.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
        scopeRow.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
        scopeRow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        scopeRow.setClickable(true);
        scopeRow.setFocusable(true);
        Runnable syncScope = () -> {
            if (scopedPackages.isEmpty()) {
                scopeRow.setText(RamblerText.get(activity, R.string.rambler_prod_replace_scope_all));
                scopeRow.setTextColor(pal.secondary);
            } else {
                scopeRow.setText(RamblerText.quantity(
                        activity,
                        R.plurals.rambler_apps_count_list,
                        scopedPackages.size(),
                        scopedPackages.size(),
                        RamblerCustomInstructionRules.formatPackageList(
                                activity, scopedPackages, labelMap, 4)));
                scopeRow.setTextColor(pal.primary);
            }
        };
        syncScope.run();
        scopeRow.setOnClickListener(v -> RamblerAppRuleDialogs.showAppPickerDialog(
                activity,
                RamblerText.get(activity, R.string.rambler_prod_replace_scope_picker_title),
                RamblerText.get(activity, R.string.rambler_prod_replace_scope_picker_subtitle),
                scopedPackages,
                installedApps,
                picked -> {
                    scopedPackages.clear();
                    scopedPackages.addAll(picked);
                    syncScope.run();
                }));
        LinearLayout.LayoutParams scopeRowParams = matchWrap();
        scopeRowParams.topMargin = dp(activity, 4);
        container.addView(scopeRow, scopeRowParams);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(
                        activity,
                        existing == null
                                ? R.string.rambler_prod_replace_title_add
                                : R.string.rambler_prod_replace_title_edit))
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
                    String find = findInput.getText() == null ? "" : findInput.getText().toString();
                    String replace = replaceInput.getText() == null
                            ? ""
                            : replaceInput.getText().toString();
                    if (find.isEmpty()) {
                        Toast.makeText(
                                        activity,
                                        RamblerText.get(activity, R.string.rambler_prod_replace_err_find),
                                        Toast.LENGTH_SHORT)
                                .show();
                        return;
                    }
                    if (regexBox.isChecked()) {
                        try {
                            Pattern.compile(find);
                        } catch (Throwable err) {
                            Toast.makeText(
                                            activity,
                                            RamblerText.format(
                                                    activity,
                                                    R.string.rambler_prod_replace_err_regex,
                                                    err.getMessage()),
                                            Toast.LENGTH_LONG)
                                    .show();
                            return;
                        }
                    }
                    onSave.accept(new RamblerTextPipeline.ReplaceRule(
                            id,
                            find,
                            replace,
                            regexBox.isChecked(),
                            caseBox.isChecked(),
                            scopedPackages,
                            enabledBox.isChecked()));
                    dialog.dismiss();
                });
            }
        });
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void showHistoryDialog(
            Activity activity,
            Map<String, String> labelMap,
            Runnable onChanged) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        List<RamblerTextPipeline.HistoryEntry> entries =
                new ArrayList<RamblerTextPipeline.HistoryEntry>(
                        RamblerTextPipeline.readHistory(activity));

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 4));

        EditText searchInput = new EditText(activity);
        searchInput.setHint(RamblerText.get(activity, R.string.rambler_prod_history_search_hint));
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        RamblerUiKit.styleInput(activity, searchInput);
        root.addView(searchInput, matchWrap());

        TextView hintView = new TextView(activity);
        hintView.setText(RamblerText.format(
                activity, R.string.rambler_prod_history_hint, RamblerTextPipeline.MAX_HISTORY_ENTRIES));
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hintView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams hintParams = matchWrap();
        hintParams.topMargin = dp(activity, 4);
        hintParams.bottomMargin = dp(activity, 8);
        root.addView(hintView, hintParams);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listBox, matchWrap());
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 340)));

        SimpleDateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault());

        Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = () -> {
            String query = searchInput.getText() == null
                    ? ""
                    : searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            for (RamblerTextPipeline.HistoryEntry entry : entries) {
                String appName = (labelMap != null && !entry.packageName.isEmpty()
                        && labelMap.containsKey(entry.packageName))
                        ? labelMap.get(entry.packageName)
                        : (entry.packageName.isEmpty()
                                ? RamblerText.get(activity, R.string.rambler_prod_history_unknown_app)
                                : entry.packageName);
                if (!query.isEmpty()
                        && !entry.text.toLowerCase(Locale.ROOT).contains(query)
                        && !appName.toLowerCase(Locale.ROOT).contains(query)
                        && !entry.packageName.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                shown++;
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
                card.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));
                card.setClickable(true);
                card.setFocusable(true);
                card.setOnClickListener(v -> {
                    copyToClipboard(activity, entry.text);
                    Toast.makeText(
                                    activity,
                                    RamblerText.get(activity, R.string.rambler_prod_history_copied),
                                    Toast.LENGTH_SHORT)
                            .show();
                });

                LinearLayout metaRow = new LinearLayout(activity);
                metaRow.setOrientation(LinearLayout.HORIZONTAL);
                metaRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView meta = new TextView(activity);
                String ts = entry.timestampMs > 0 ? fmt.format(new Date(entry.timestampMs)) : "";
                meta.setText(ts.isEmpty() ? appName : (appName + " · " + ts));
                meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                meta.setTypeface(Typeface.DEFAULT_BOLD);
                meta.setTextColor(pal.accent);
                metaRow.addView(meta, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                TextView delBtn = new TextView(activity);
                delBtn.setText(RamblerText.get(activity, R.string.rambler_common_delete));
                delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                delBtn.setTypeface(Typeface.DEFAULT_BOLD);
                delBtn.setTextColor(pal.secondary);
                delBtn.setPadding(dp(activity, 8), dp(activity, 2), dp(activity, 2), dp(activity, 2));
                delBtn.setOnClickListener(v -> {
                    RamblerTextPipeline.deleteHistoryEntry(activity, entry.id);
                    entries.remove(entry);
                    if (onChanged != null) {
                        onChanged.run();
                    }
                    rebuildRef[0].run();
                });
                metaRow.addView(delBtn);
                card.addView(metaRow);

                TextView body = new TextView(activity);
                body.setText(entry.text);
                body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                body.setTextColor(pal.primary);
                LinearLayout.LayoutParams bodyParams = matchWrap();
                bodyParams.topMargin = dp(activity, 4);
                card.addView(body, bodyParams);

                LinearLayout.LayoutParams cardParams = matchWrap();
                cardParams.bottomMargin = dp(activity, 7);
                listBox.addView(card, cardParams);
            }
            if (shown == 0) {
                TextView empty = new TextView(activity);
                empty.setText(RamblerText.get(
                        activity,
                        entries.isEmpty()
                                ? R.string.rambler_prod_history_empty
                                : R.string.rambler_prod_history_no_matches));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(activity, 4), dp(activity, 14), dp(activity, 4), dp(activity, 14));
                listBox.addView(empty);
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
                rebuildRef[0].run();
            }
        });
        rebuildRef[0].run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.format(activity, R.string.rambler_prod_history_title, entries.size()))
                .setView(root)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_close), null)
                .setNeutralButton(RamblerText.get(activity, R.string.rambler_prod_clear_all), null)
                .create();
        dialog.setOnShowListener(d -> {
            View clearBtn = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (clearBtn != null) {
                clearBtn.setOnClickListener(v -> {
                    if (entries.isEmpty()) {
                        return;
                    }
                    new AlertDialog.Builder(activity)
                            .setTitle(RamblerText.get(activity, R.string.rambler_prod_history_clear_title))
                            .setMessage(RamblerText.quantity(
                                    activity,
                                    R.plurals.rambler_prod_history_clear_message,
                                    entries.size(),
                                    entries.size()))
                            .setPositiveButton(
                                    RamblerText.get(activity, R.string.rambler_prod_clear_action),
                                    (ignored, which) -> {
                                        RamblerTextPipeline.clearHistory(activity);
                                        entries.clear();
                                        dialog.setTitle(RamblerText.format(
                                                activity, R.string.rambler_prod_history_title, 0));
                                        if (onChanged != null) {
                                            onChanged.run();
                                        }
                                        rebuildRef[0].run();
                                    })
                            .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                            .show();
                });
            }
        });
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void showSessionDurationDialog(
            Activity activity, int currentSeconds, IntConsumer onSelect) {
        int checked = DURATION_PRESETS.length - 1;
        for (int i = 0; i < DURATION_PRESETS.length - 1; i++) {
            if (DURATION_PRESETS[i] == currentSeconds) {
                checked = i;
                break;
            }
        }
        String[] durationLabels = new String[DURATION_LABEL_RES.length];
        for (int i = 0; i < DURATION_LABEL_RES.length; i++) {
            durationLabels[i] = RamblerText.get(activity, DURATION_LABEL_RES[i]);
        }
        AlertDialog durationDialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(activity, R.string.rambler_prod_duration_title))
                .setSingleChoiceItems(durationLabels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    int chosen = DURATION_PRESETS[which];
                    if (chosen == -1) {
                        showCustomDurationDialog(activity, currentSeconds, onSelect);
                    } else {
                        onSelect.accept(chosen);
                    }
                })
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(durationDialog);
    }

    private static void showCustomDurationDialog(
            Activity activity, int currentSeconds, IntConsumer onSelect) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(activity, 20), dp(activity, 10), dp(activity, 20), dp(activity, 4));

        EditText input = new EditText(activity);
        input.setHint(RamblerText.get(activity, R.string.rambler_prod_duration_custom_hint));
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        if (currentSeconds > 0) {
            input.setText(Integer.toString(currentSeconds));
            input.setSelection(input.getText().length());
        }
        RamblerUiKit.styleInput(activity, input);
        box.addView(input, matchWrap());

        AlertDialog customDurDialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(activity, R.string.rambler_prod_duration_custom_title))
                .setView(box)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), (ignored, which) -> {
                    String raw = input.getText() == null ? "" : input.getText().toString().trim();
                    try {
                        int val = Integer.parseInt(raw);
                        if (val < RamblerEnhancementsSettings.MIN_CUSTOM_SESSION_SECONDS
                                || val > RamblerEnhancementsSettings.MAX_CUSTOM_SESSION_SECONDS) {
                            Toast.makeText(
                                            activity,
                                            RamblerText.get(activity, R.string.rambler_prod_duration_err_range),
                                            Toast.LENGTH_SHORT)
                                    .show();
                            return;
                        }
                        onSelect.accept(val);
                    } catch (NumberFormatException err) {
                        Toast.makeText(
                                        activity,
                                        RamblerText.get(activity, R.string.rambler_prod_duration_err_invalid),
                                        Toast.LENGTH_SHORT)
                                .show();
                    }
                })
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .create();
        RamblerUiKit.showM3Dialog(customDurDialog);
    }

    static void showWordBrowserDialog(
            Activity activity,
            List<String> initialWords,
            WordRemoveHandler onRemove) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        List<String> words = new ArrayList<String>(initialWords);
        Collections.sort(words, String.CASE_INSENSITIVE_ORDER);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 4));

        EditText searchInput = new EditText(activity);
        searchInput.setHint(RamblerText.format(activity, R.string.rambler_prod_words_search_hint, words.size()));
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        RamblerUiKit.styleInput(activity, searchInput);
        root.addView(searchInput, matchWrap());

        TextView hintView = new TextView(activity);
        hintView.setText(RamblerText.get(activity, R.string.rambler_prod_words_hint));
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hintView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams hintParams = matchWrap();
        hintParams.topMargin = dp(activity, 4);
        hintParams.bottomMargin = dp(activity, 8);
        root.addView(hintView, hintParams);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listBox, matchWrap());
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 340)));

        final AlertDialog[] dialogRef = new AlertDialog[1];
        Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = () -> {
            String query = searchInput.getText() == null
                    ? ""
                    : searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            listBox.removeAllViews();
            int shown = 0;
            for (String word : words) {
                if (!query.isEmpty() && !word.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                shown++;
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(activity, 12), dp(activity, 9), dp(activity, 12), dp(activity, 9));
                row.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));

                TextView label = new TextView(activity);
                label.setText(word);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                label.setTextColor(pal.primary);
                row.addView(label, new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                TextView removeBtn = new TextView(activity);
                removeBtn.setText(RamblerText.get(activity, R.string.rambler_prod_words_remove));
                removeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                removeBtn.setTypeface(Typeface.DEFAULT_BOLD);
                removeBtn.setTextColor(pal.accent);
                removeBtn.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 2), dp(activity, 4));
                removeBtn.setClickable(true);
                removeBtn.setFocusable(true);
                removeBtn.setOnClickListener(v -> onRemove.remove(word, () -> {
                    words.remove(word);
                    if (dialogRef[0] != null) {
                        dialogRef[0].setTitle(RamblerText.format(
                                activity, R.string.rambler_prod_words_title, words.size()));
                    }
                    rebuildRef[0].run();
                }));
                row.addView(removeBtn);

                LinearLayout.LayoutParams rowParams = matchWrap();
                rowParams.bottomMargin = dp(activity, 6);
                listBox.addView(row, rowParams);
            }
            if (shown == 0) {
                TextView empty = new TextView(activity);
                empty.setText(RamblerText.get(
                        activity,
                        words.isEmpty()
                                ? R.string.rambler_prod_words_empty
                                : R.string.rambler_prod_words_no_matches));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(activity, 4), dp(activity, 14), dp(activity, 4), dp(activity, 14));
                listBox.addView(empty);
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
                rebuildRef[0].run();
            }
        });
        rebuildRef[0].run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.format(activity, R.string.rambler_prod_words_title, words.size()))
                .setView(root)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_done), null)
                .create();
        dialogRef[0] = dialog;
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void showLearnedFixesDialog(Activity activity, Runnable onChanged) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16), dp(activity, 4));

        TextView hintView = new TextView(activity);
        hintView.setText(RamblerText.get(activity, R.string.rambler_prod_learned_hint));
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hintView.setTextColor(pal.secondary);
        LinearLayout.LayoutParams hintParams = matchWrap();
        hintParams.bottomMargin = dp(activity, 8);
        root.addView(hintView, hintParams);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listBox, matchWrap());
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 360)));

        final AlertDialog[] dialogRef = new AlertDialog[1];
        Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = () -> {
            listBox.removeAllViews();
            List<RamblerLearnedFixes.FixRecord> allRecords =
                    RamblerLearnedFixes.readRecords(activity);
            List<RamblerLearnedFixes.FixRecord> learnedList =
                    RamblerLearnedFixes.learned(allRecords);
            List<RamblerLearnedFixes.FixRecord> trackingList =
                    RamblerLearnedFixes.tracking(allRecords);
            java.util.Set<String> disabledIds = RamblerLearnedFixes.readDisabledIds(activity);
            int activeCount = RamblerLearnedFixes.active(learnedList, disabledIds).size();

            if (dialogRef[0] != null) {
                dialogRef[0].setTitle(activeCount > 0
                        ? RamblerText.format(activity, R.string.rambler_prod_learned_title_active, activeCount)
                        : RamblerText.get(activity, R.string.rambler_prod_learned_title));
            }

            if (learnedList.isEmpty() && trackingList.isEmpty()) {
                TextView empty = new TextView(activity);
                empty.setText(RamblerText.get(activity, R.string.rambler_prod_learned_empty));
                empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                empty.setTextColor(pal.secondary);
                empty.setPadding(dp(activity, 4), dp(activity, 18), dp(activity, 4), dp(activity, 18));
                listBox.addView(empty);
                return;
            }

            if (!learnedList.isEmpty()) {
                TextView section = makeFieldLabel(
                        activity,
                        RamblerText.format(
                                activity, R.string.rambler_prod_learned_section_active, learnedList.size()),
                        pal);
                LinearLayout.LayoutParams secParams = matchWrap();
                secParams.bottomMargin = dp(activity, 6);
                listBox.addView(section, secParams);

                for (RamblerLearnedFixes.FixRecord fix : learnedList) {
                    String fixId = fix.id();
                    boolean isPaused = disabledIds.contains(fixId);

                    LinearLayout card = new LinearLayout(activity);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
                    card.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));

                    LinearLayout topRow = new LinearLayout(activity);
                    topRow.setOrientation(LinearLayout.HORIZONTAL);
                    topRow.setGravity(Gravity.CENTER_VERTICAL);

                    TextView pairView = new TextView(activity);
                    pairView.setText("\"" + fix.heard + "\" \u2192 \"" + fix.meant + "\"");
                    pairView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                    pairView.setTypeface(Typeface.DEFAULT_BOLD);
                    pairView.setTextColor(isPaused ? pal.secondary : pal.primary);
                    topRow.addView(pairView, new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                    TextView countBadge = new TextView(activity);
                    countBadge.setText(isPaused
                            ? RamblerText.format(
                                    activity, R.string.rambler_prod_learned_badge_paused, fix.count)
                            : ("\u00D7" + fix.count));
                    countBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                    countBadge.setTypeface(Typeface.DEFAULT_BOLD);
                    countBadge.setTextColor(isPaused ? pal.secondary : pal.accent);
                    topRow.addView(countBadge);
                    card.addView(topRow);

                    LinearLayout actions = new LinearLayout(activity);
                    actions.setOrientation(LinearLayout.HORIZONTAL);
                    actions.setGravity(Gravity.END);
                    LinearLayout.LayoutParams actParams = matchWrap();
                    actParams.topMargin = dp(activity, 6);

                    TextView toggleBtn = new TextView(activity);
                    toggleBtn.setText(RamblerText.get(
                            activity,
                            isPaused
                                    ? R.string.rambler_prod_learned_resume
                                    : R.string.rambler_prod_learned_pause));
                    toggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    toggleBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    toggleBtn.setTextColor(pal.accent);
                    toggleBtn.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 8), dp(activity, 4));
                    toggleBtn.setClickable(true);
                    toggleBtn.setFocusable(true);
                    toggleBtn.setOnClickListener(v -> {
                        RamblerLearnedFixes.setFixDisabled(activity, fixId, !isPaused);
                        if (onChanged != null) {
                            onChanged.run();
                        }
                        rebuildRef[0].run();
                    });
                    actions.addView(toggleBtn);

                    TextView deleteBtn = new TextView(activity);
                    deleteBtn.setText(RamblerText.get(activity, R.string.rambler_common_delete));
                    deleteBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    deleteBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    deleteBtn.setTextColor(pal.secondary);
                    deleteBtn.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 2), dp(activity, 4));
                    deleteBtn.setClickable(true);
                    deleteBtn.setFocusable(true);
                    deleteBtn.setOnClickListener(v -> {
                        RamblerLearnedFixes.deleteRecord(activity, fixId);
                        if (onChanged != null) {
                            onChanged.run();
                        }
                        rebuildRef[0].run();
                    });
                    actions.addView(deleteBtn);
                    card.addView(actions, actParams);

                    LinearLayout.LayoutParams cardParams = matchWrap();
                    cardParams.bottomMargin = dp(activity, 7);
                    listBox.addView(card, cardParams);
                }
            }

            if (!trackingList.isEmpty()) {
                TextView section = makeFieldLabel(
                        activity,
                        RamblerText.format(
                                activity, R.string.rambler_prod_learned_section_tracking, trackingList.size()),
                        pal);
                LinearLayout.LayoutParams secParams = matchWrap();
                secParams.topMargin = learnedList.isEmpty() ? 0 : dp(activity, 10);
                secParams.bottomMargin = dp(activity, 6);
                listBox.addView(section, secParams);

                for (RamblerLearnedFixes.FixRecord fix : trackingList) {
                    String fixId = fix.id();

                    LinearLayout card = new LinearLayout(activity);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(dp(activity, 12), dp(activity, 10), dp(activity, 12), dp(activity, 10));
                    card.setBackground(RamblerWaveformDialogs.tileBackground(activity, false));

                    TextView pairView = new TextView(activity);
                    pairView.setText("\"" + fix.heard + "\" \u2192 \"" + fix.meant + "\"");
                    pairView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                    pairView.setTypeface(Typeface.DEFAULT_BOLD);
                    pairView.setTextColor(pal.primary);
                    card.addView(pairView);

                    TextView subView = new TextView(activity);
                    subView.setText(RamblerText.get(activity, R.string.rambler_prod_learned_tracking_subtitle));
                    subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                    subView.setTextColor(pal.secondary);
                    LinearLayout.LayoutParams subParams = matchWrap();
                    subParams.topMargin = dp(activity, 2);
                    card.addView(subView, subParams);

                    LinearLayout actions = new LinearLayout(activity);
                    actions.setOrientation(LinearLayout.HORIZONTAL);
                    actions.setGravity(Gravity.END);
                    LinearLayout.LayoutParams actParams = matchWrap();
                    actParams.topMargin = dp(activity, 6);

                    TextView learnBtn = new TextView(activity);
                    learnBtn.setText(RamblerText.get(activity, R.string.rambler_prod_learned_learn_now));
                    learnBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    learnBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    learnBtn.setTextColor(pal.accent);
                    learnBtn.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 8), dp(activity, 4));
                    learnBtn.setClickable(true);
                    learnBtn.setFocusable(true);
                    learnBtn.setOnClickListener(v -> {
                        RamblerLearnedFixes.promoteRecordNow(
                                activity, fixId, System.currentTimeMillis());
                        Toast.makeText(
                                        activity,
                                        RamblerText.format(
                                                activity,
                                                R.string.rambler_prod_learned_toast_promoted,
                                                fix.heard,
                                                fix.meant),
                                        Toast.LENGTH_SHORT)
                                .show();
                        if (onChanged != null) {
                            onChanged.run();
                        }
                        rebuildRef[0].run();
                    });
                    actions.addView(learnBtn);

                    TextView dismissBtn = new TextView(activity);
                    dismissBtn.setText(RamblerText.get(activity, R.string.rambler_prod_learned_dismiss));
                    dismissBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                    dismissBtn.setTypeface(Typeface.DEFAULT_BOLD);
                    dismissBtn.setTextColor(pal.secondary);
                    dismissBtn.setPadding(dp(activity, 8), dp(activity, 4), dp(activity, 2), dp(activity, 4));
                    dismissBtn.setClickable(true);
                    dismissBtn.setFocusable(true);
                    dismissBtn.setOnClickListener(v -> {
                        RamblerLearnedFixes.deleteRecord(activity, fixId);
                        if (onChanged != null) {
                            onChanged.run();
                        }
                        rebuildRef[0].run();
                    });
                    actions.addView(dismissBtn);
                    card.addView(actions, actParams);

                    LinearLayout.LayoutParams cardParams = matchWrap();
                    cardParams.bottomMargin = dp(activity, 7);
                    listBox.addView(card, cardParams);
                }
            }
        };

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(activity, R.string.rambler_prod_learned_title))
                .setView(root)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_done), null)
                .setNeutralButton(RamblerText.get(activity, R.string.rambler_prod_clear_all), null)
                .create();
        dialogRef[0] = dialog;
        rebuildRef[0].run();
        dialog.setOnShowListener(d -> {
            View clearBtn = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
            if (clearBtn != null) {
                clearBtn.setOnClickListener(v -> {
                    if (RamblerLearnedFixes.readRecords(activity).isEmpty()) {
                        return;
                    }
                    new AlertDialog.Builder(activity)
                            .setTitle(RamblerText.get(activity, R.string.rambler_prod_learned_clear_title))
                            .setMessage(RamblerText.get(activity, R.string.rambler_prod_learned_clear_message))
                            .setPositiveButton(
                                    RamblerText.get(activity, R.string.rambler_prod_clear_action),
                                    (ignored, which) -> {
                                        RamblerLearnedFixes.clearAll(activity);
                                        if (onChanged != null) {
                                            onChanged.run();
                                        }
                                        rebuildRef[0].run();
                                    })
                            .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                            .show();
                });
            }
        });
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void copyToClipboard(Context context, String text) {
        try {
            ClipboardManager cm =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(
                        RamblerText.get(context, R.string.rambler_prod_clipboard_label), text));
            }
        } catch (Throwable ignored) {
            // Safe no-op in headless tests.
        }
    }

    private static boolean shouldAutoFillSnippetTrigger(
            String currentTrigger,
            String lastAutoFilledTrigger,
            List<RamblerUiKit.TemplateChip> templates) {
        if (currentTrigger == null || currentTrigger.isEmpty()) {
            return true;
        }
        if (lastAutoFilledTrigger != null && currentTrigger.equalsIgnoreCase(lastAutoFilledTrigger)) {
            return true;
        }
        for (RamblerUiKit.TemplateChip template : templates) {
            int sep = template.value.indexOf('|');
            if (sep > 0) {
                String presetTrig = template.value.substring(0, sep);
                if (currentTrigger.equalsIgnoreCase(presetTrig)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void syncMatchingSnippetTemplateSelection(
            RamblerUiKit.TemplateChipStrip strip,
            List<RamblerUiKit.TemplateChip> templates,
            CharSequence currentExpansionSeq) {
        String exp = currentExpansionSeq == null ? "" : currentExpansionSeq.toString();
        for (RamblerUiKit.TemplateChip template : templates) {
            int sep = template.value.indexOf('|');
            String presetExp = sep >= 0 ? template.value.substring(sep + 1) : template.value;
            if (exp.equals(presetExp)) {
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

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }
}
