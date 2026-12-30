package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.text.InputType;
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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dialogs for creating and editing per-app Voice Translation rules and Dynamic Templates (BYOK).
 */
final class RamblerPostDictationDialogs {
    interface TranslationRuleConsumer {
        void accept(RamblerPostDictationByok.TranslationRule rule);
    }

    interface TemplateConsumer {
        void accept(RamblerPostDictationByok.DynamicTemplate template);
    }

    interface CustomPromptConsumer {
        void accept(RamblerPostDictationByok.CustomPrompt prompt);
    }

    private static final String[] STYLE_VALUES = {
            RamblerPostDictationByok.STYLE_NATURAL,
            RamblerPostDictationByok.STYLE_CASUAL,
            RamblerPostDictationByok.STYLE_PROFESSIONAL
    };

    private static final String[] COMMON_LANGUAGES = {
            "English", "Spanish", "French", "German", "Hindi", "Portuguese",
            "Japanese", "Korean", "Chinese (Simplified)", "Arabic", "Russian", "Ukrainian"
    };

    private RamblerPostDictationDialogs() {
    }

    static String styleLabel(Activity activity, String style) {
        String norm = RamblerPostDictationByok.normalizeStyle(style);
        if (RamblerPostDictationByok.STYLE_CASUAL.equals(norm)) {
            return RamblerText.get(activity, R.string.rambler_pd_style_casual);
        }
        if (RamblerPostDictationByok.STYLE_PROFESSIONAL.equals(norm)) {
            return RamblerText.get(activity, R.string.rambler_pd_style_professional);
        }
        return RamblerText.get(activity, R.string.rambler_pd_style_natural);
    }

    static void showTranslationRuleEditorDialog(
            Activity activity,
            RamblerPostDictationByok.TranslationRule existing,
            List<RamblerCustomInstructionRules.AppEntry> installedApps,
            Map<String, String> labels,
            TranslationRuleConsumer onSave,
            Runnable onDelete) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        boolean isEdit = existing != null;

        final List<String> selectedPackages = new ArrayList<String>();
        if (isEdit) {
            selectedPackages.addAll(existing.packages);
        }
        final String[] selectedStyle = {
                isEdit ? existing.style : RamblerPostDictationByok.STYLE_NATURAL
        };

        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 4));

        TextView langLabel = fieldLabel(activity, pal,
                RamblerText.get(activity, R.string.rambler_pd_tr_lang_label));
        form.addView(langLabel);

        EditText langInput = new EditText(activity);
        langInput.setHint(RamblerText.get(activity, R.string.rambler_pd_tr_lang_hint));
        langInput.setSingleLine(true);
        langInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        if (isEdit) {
            langInput.setText(existing.targetLanguage);
        }
        RamblerUiKit.styleInput(activity, langInput);
        form.addView(langInput, matchWrap());

        // Quick language suggestion row
        android.widget.HorizontalScrollView chipScroll =
                new android.widget.HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String lang : COMMON_LANGUAGES) {
            TextView chip = RamblerUiKit.createPillButton(activity, lang, false, pal, () -> {
                langInput.setText(lang);
                langInput.setSelection(lang.length());
            });
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            chip.setPadding(dp(activity, 10), dp(activity, 5), dp(activity, 10), dp(activity, 5));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.rightMargin = dp(activity, 6);
            chipRow.addView(chip, cp);
        }
        chipScroll.addView(chipRow);
        LinearLayout.LayoutParams scLp = matchWrap();
        scLp.topMargin = dp(activity, 6);
        scLp.bottomMargin = dp(activity, 12);
        form.addView(chipScroll, scLp);

        TextView styleLabel = fieldLabel(activity, pal,
                RamblerText.get(activity, R.string.rambler_pd_tr_style_label));
        form.addView(styleLabel);

        String[] styleLabels = new String[STYLE_VALUES.length];
        for (int i = 0; i < STYLE_VALUES.length; i++) {
            styleLabels[i] = styleLabel(activity, STYLE_VALUES[i]);
        }
        RamblerUiKit.InlineChipGroup styleChips = RamblerUiKit.createInlineChoiceChips(
                activity,
                STYLE_VALUES,
                styleLabels,
                null,
                selectedStyle[0],
                chosen -> selectedStyle[0] = chosen);
        LinearLayout.LayoutParams styleLp = matchWrap();
        styleLp.bottomMargin = dp(activity, 12);
        form.addView(styleChips.view, styleLp);

        TextView appsSummary = new TextView(activity);
        appsSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        appsSummary.setTextColor(pal.secondary);
        appsSummary.setText(formatAppsScope(activity, selectedPackages, labels));
        form.addView(appsSummary, matchWrap());

        LinearLayout trIconsHolder = new LinearLayout(activity);
        trIconsHolder.setOrientation(LinearLayout.HORIZONTAL);
        form.addView(trIconsHolder, matchWrap());
        Runnable syncTrIcons = () -> {
            trIconsHolder.removeAllViews();
            LinearLayout strip = RamblerAppIconCache.createIconStrip(
                    activity, selectedPackages, labels, 5, 22);
            if (strip != null) {
                LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                sLp.topMargin = dp(activity, 5);
                trIconsHolder.addView(strip, sLp);
                trIconsHolder.setVisibility(View.VISIBLE);
            } else {
                trIconsHolder.setVisibility(View.GONE);
            }
        };
        syncTrIcons.run();

        TextView pickAppsBtn = RamblerUiKit.createPillButton(
                activity,
                RamblerText.get(activity, R.string.rambler_pd_tr_pick_apps),
                false,
                pal,
                () -> RamblerAppRuleDialogs.showAppPickerDialog(
                        activity,
                        RamblerText.get(activity, R.string.rambler_pd_tr_pick_apps_title),
                        RamblerText.get(activity, R.string.rambler_pd_tr_pick_apps_sub),
                        selectedPackages,
                        installedApps,
                        picked -> {
                            selectedPackages.clear();
                            selectedPackages.addAll(picked);
                            appsSummary.setText(formatAppsScope(activity, selectedPackages, labels));
                            syncTrIcons.run();
                        }));
        LinearLayout.LayoutParams pickLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pickLp.topMargin = dp(activity, 6);
        pickLp.bottomMargin = dp(activity, 10);
        form.addView(pickAppsBtn, pickLp);

        RamblerUiKit.DialogSwitchRow bilingualCheck = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_pd_tr_bilingual),
                isEdit && existing.bilingual,
                null);
        form.addView(bilingualCheck.view, matchWrap());

        RamblerUiKit.DialogSwitchRow enabledCheck = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_pd_common_enabled),
                !isEdit || existing.enabled,
                null);
        LinearLayout.LayoutParams trEnLp = matchWrap();
        trEnLp.topMargin = dp(activity, 8);
        form.addView(enabledCheck.view, trEnLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(form);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(
                        activity,
                        isEdit ? R.string.rambler_pd_tr_edit_title
                                : R.string.rambler_pd_tr_add_title))
                .setView(scroll)
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), null);
        if (isEdit && onDelete != null) {
            builder.setNeutralButton(
                    RamblerText.get(activity, R.string.rambler_common_delete),
                    (d, w) -> onDelete.run());
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String lang = langInput.getText().toString().trim();
            if (lang.isEmpty()) {
                Toast.makeText(
                        activity,
                        RamblerText.get(activity, R.string.rambler_pd_tr_err_no_lang),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            String id = isEdit ? existing.id : ("tr_" + System.currentTimeMillis());
            RamblerPostDictationByok.TranslationRule rule =
                    new RamblerPostDictationByok.TranslationRule(
                            id,
                            selectedPackages,
                            lang,
                            selectedStyle[0],
                            bilingualCheck.isChecked(),
                            enabledCheck.isChecked());
            onSave.accept(rule);
            dialog.dismiss();
        }));
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void showCustomPromptEditorDialog(
            Activity activity,
            RamblerPostDictationByok.CustomPrompt existing,
            List<RamblerCustomInstructionRules.AppEntry> installedApps,
            Map<String, String> labels,
            CustomPromptConsumer onSave,
            Runnable onDelete) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        boolean isEdit = existing != null;

        final List<String> selectedPackages = new ArrayList<String>();
        if (isEdit) {
            selectedPackages.addAll(existing.packages);
        }

        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 4));

        form.addView(fieldLabel(activity, pal,
                RamblerText.get(activity, R.string.rambler_pd_cp_name_label)));
        EditText nameInput = new EditText(activity);
        nameInput.setHint(RamblerText.get(activity, R.string.rambler_pd_cp_name_hint));
        nameInput.setSingleLine(true);
        if (isEdit) {
            nameInput.setText(existing.name);
        }
        RamblerUiKit.styleInput(activity, nameInput);
        form.addView(nameInput, matchWrap());

        form.addView(fieldLabel(activity, pal,
                RamblerText.get(activity, R.string.rambler_pd_cp_prompt_label)));
        EditText promptInput = new EditText(activity);
        promptInput.setHint(RamblerText.get(activity, R.string.rambler_pd_cp_prompt_hint));
        promptInput.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        promptInput.setMinLines(4);
        promptInput.setGravity(Gravity.TOP | Gravity.START);
        if (isEdit) {
            promptInput.setText(existing.prompt);
        }
        RamblerUiKit.styleInput(activity, promptInput);
        form.addView(promptInput, matchWrap());

        form.addView(fieldLabel(activity, pal,
                RamblerText.get(activity, R.string.rambler_pd_cp_trigger_label)));
        EditText triggerInput = new EditText(activity);
        triggerInput.setHint(RamblerText.get(activity, R.string.rambler_pd_cp_trigger_hint));
        triggerInput.setSingleLine(true);
        if (isEdit) {
            triggerInput.setText(existing.trigger);
        }
        RamblerUiKit.styleInput(activity, triggerInput);
        form.addView(triggerInput, matchWrap());

        TextView appsSummary = new TextView(activity);
        appsSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        appsSummary.setTextColor(pal.secondary);
        appsSummary.setText(formatAppsScope(activity, selectedPackages, labels));
        LinearLayout.LayoutParams appSumLp = matchWrap();
        appSumLp.topMargin = dp(activity, 10);
        form.addView(appsSummary, appSumLp);

        LinearLayout cpIconsHolder = new LinearLayout(activity);
        cpIconsHolder.setOrientation(LinearLayout.HORIZONTAL);
        form.addView(cpIconsHolder, matchWrap());
        Runnable syncCpIcons = () -> {
            cpIconsHolder.removeAllViews();
            LinearLayout strip = RamblerAppIconCache.createIconStrip(
                    activity, selectedPackages, labels, 5, 22);
            if (strip != null) {
                LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                sLp.topMargin = dp(activity, 5);
                cpIconsHolder.addView(strip, sLp);
                cpIconsHolder.setVisibility(View.VISIBLE);
            } else {
                cpIconsHolder.setVisibility(View.GONE);
            }
        };
        syncCpIcons.run();

        TextView pickAppsBtn = RamblerUiKit.createPillButton(
                activity,
                RamblerText.get(activity, R.string.rambler_pd_cp_pick_apps),
                false,
                pal,
                () -> RamblerAppRuleDialogs.showAppPickerDialog(
                        activity,
                        RamblerText.get(activity, R.string.rambler_pd_cp_pick_apps_title),
                        RamblerText.get(activity, R.string.rambler_pd_cp_pick_apps_sub),
                        selectedPackages,
                        installedApps,
                        picked -> {
                            selectedPackages.clear();
                            selectedPackages.addAll(picked);
                            appsSummary.setText(formatAppsScope(activity, selectedPackages, labels));
                            syncCpIcons.run();
                        }));
        LinearLayout.LayoutParams pickLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pickLp.topMargin = dp(activity, 6);
        pickLp.bottomMargin = dp(activity, 10);
        form.addView(pickAppsBtn, pickLp);

        RamblerPromptServicePicker servicePicker = new RamblerPromptServicePicker(
                activity, form, pal, isEdit ? existing.service : "");

        RamblerWritingToolsDialogs.attachPromptTester(
                activity,
                form,
                pal,
                () -> promptInput.getText() == null ? "" : promptInput.getText().toString().trim(),
                servicePicker);

        RamblerUiKit.DialogSwitchRow enabledCheck = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_pd_common_enabled),
                !isEdit || existing.enabled,
                null);
        LinearLayout.LayoutParams cpEnLp = matchWrap();
        cpEnLp.topMargin = dp(activity, 10);
        form.addView(enabledCheck.view, cpEnLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(form);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(
                        activity,
                        isEdit ? R.string.rambler_pd_cp_edit_title
                                : R.string.rambler_pd_cp_add_title))
                .setView(scroll)
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), null);
        if (isEdit && onDelete != null) {
            builder.setNeutralButton(
                    RamblerText.get(activity, R.string.rambler_common_delete),
                    (d, w) -> onDelete.run());
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String prompt = promptInput.getText().toString().trim();
            String trigger = triggerInput.getText().toString().trim();
            String name = nameInput.getText().toString().trim();
            if (prompt.isEmpty()) {
                Toast.makeText(
                        activity,
                        RamblerText.get(activity, R.string.rambler_pd_cp_err_no_prompt),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            if (!servicePicker.saveKey()) {
                return;
            }
            String id = isEdit ? existing.id : ("cp_" + System.currentTimeMillis());
            RamblerPostDictationByok.CustomPrompt cp =
                    new RamblerPostDictationByok.CustomPrompt(
                            id,
                            name.isEmpty() ? (trigger.isEmpty() ? "Custom prompt" : trigger) : name,
                            prompt,
                            trigger,
                            selectedPackages,
                            enabledCheck.isChecked(),
                            servicePicker.selected());
            onSave.accept(cp);
            dialog.dismiss();
        }));
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void showTemplateEditorDialog(
            Activity activity,
            RamblerPostDictationByok.DynamicTemplate existing,
            TemplateConsumer onSave,
            Runnable onDelete) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        boolean isEdit = existing != null;

        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 4));

        form.addView(fieldLabel(activity, pal,
                RamblerText.get(activity, R.string.rambler_pd_tpl_name_label)));
        EditText nameInput = new EditText(activity);
        nameInput.setHint(RamblerText.get(activity, R.string.rambler_pd_tpl_name_hint));
        nameInput.setSingleLine(true);
        if (isEdit) {
            nameInput.setText(existing.name);
        }
        RamblerUiKit.styleInput(activity, nameInput);
        form.addView(nameInput, matchWrap());

        form.addView(fieldLabel(activity, pal,
                RamblerText.get(activity, R.string.rambler_pd_tpl_trigger_label)));
        EditText triggerInput = new EditText(activity);
        triggerInput.setHint(RamblerText.get(activity, R.string.rambler_pd_tpl_trigger_hint));
        triggerInput.setSingleLine(true);
        if (isEdit) {
            triggerInput.setText(existing.trigger);
        }
        RamblerUiKit.styleInput(activity, triggerInput);
        form.addView(triggerInput, matchWrap());

        form.addView(fieldLabel(activity, pal,
                RamblerText.get(activity, R.string.rambler_pd_tpl_body_label)));
        EditText bodyInput = new EditText(activity);
        bodyInput.setHint(RamblerText.get(activity, R.string.rambler_pd_tpl_body_hint));
        bodyInput.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        bodyInput.setMinLines(5);
        bodyInput.setGravity(Gravity.TOP | Gravity.START);
        if (isEdit) {
            bodyInput.setText(existing.templateBody);
        }
        RamblerUiKit.styleInput(activity, bodyInput);
        form.addView(bodyInput, matchWrap());

        RamblerUiKit.DialogSwitchRow blankCheck = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_pd_tpl_keep_blank),
                !isEdit || existing.keepMissingBlank,
                null);
        LinearLayout.LayoutParams blankLp = matchWrap();
        blankLp.topMargin = dp(activity, 10);
        form.addView(blankCheck.view, blankLp);

        RamblerUiKit.DialogSwitchRow enabledCheck = RamblerUiKit.createDialogSwitchRow(
                activity,
                RamblerText.get(activity, R.string.rambler_pd_common_enabled),
                !isEdit || existing.enabled,
                null);
        LinearLayout.LayoutParams tplEnLp = matchWrap();
        tplEnLp.topMargin = dp(activity, 8);
        form.addView(enabledCheck.view, tplEnLp);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(form);

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(
                        activity,
                        isEdit ? R.string.rambler_pd_tpl_edit_title
                                : R.string.rambler_pd_tpl_add_title))
                .setView(scroll)
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), null);
        if (isEdit && onDelete != null) {
            builder.setNeutralButton(
                    RamblerText.get(activity, R.string.rambler_common_delete),
                    (d, w) -> onDelete.run());
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String trigger = triggerInput.getText().toString().trim();
            String body = bodyInput.getText().toString();
            String name = nameInput.getText().toString().trim();
            if (trigger.isEmpty() || body.trim().isEmpty()) {
                Toast.makeText(
                        activity,
                        RamblerText.get(activity, R.string.rambler_pd_tpl_err_required),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            String id = isEdit ? existing.id : ("tpl_" + System.currentTimeMillis());
            RamblerPostDictationByok.DynamicTemplate tpl =
                    new RamblerPostDictationByok.DynamicTemplate(
                            id,
                            name.isEmpty() ? trigger : name,
                            trigger,
                            body,
                            blankCheck.isChecked(),
                            enabledCheck.isChecked());
            onSave.accept(tpl);
            dialog.dismiss();
        }));
        RamblerUiKit.showM3Dialog(dialog);
    }

    static void showActionChipsPickerDialog(
            Activity activity,
            List<RamblerPostDictationByok.ActionChip> current,
            Runnable onSaved) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        final LinkedHashMap<String, RamblerPostDictationByok.ActionChip> selected =
                new LinkedHashMap<String, RamblerPostDictationByok.ActionChip>();
        if (current != null) {
            for (RamblerPostDictationByok.ActionChip chip : current) {
                if (chip != null && !chip.id.isEmpty()
                        && selected.size() < RamblerPostDictationByok.MAX_ACTION_CHIPS) {
                    selected.put(chip.id, chip);
                }
            }
        }

        final List<String> translateLanguages = new ArrayList<String>();
        for (String lang : COMMON_LANGUAGES) {
            translateLanguages.add(lang);
        }
        String defLang = RamblerEnhancementsSettings.readVoiceTranslateDefaultLang(activity);
        if (!defLang.isEmpty() && !containsIgnoreCase(translateLanguages, defLang)) {
            translateLanguages.add(0, defLang);
        }
        for (RamblerPostDictationByok.ActionChip chip : selected.values()) {
            if (RamblerPostDictationByok.ActionChip.KIND_TRANSLATE.equals(chip.kind)
                    && !containsIgnoreCase(translateLanguages, chip.value)) {
                translateLanguages.add(0, chip.value);
            }
        }

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 4));

        TextView sub = new TextView(activity);
        sub.setText(RamblerText.get(activity, R.string.rambler_pd_chips_picker_sub));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setTextColor(pal.secondary);
        root.addView(sub, matchWrap());

        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(listContainer, matchWrap());

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            listContainer.removeAllViews();

            // 1. Translate languages
            listContainer.addView(fieldLabel(
                    activity, pal, RamblerText.get(activity, R.string.rambler_pd_chips_group_translate)));
            for (String lang : translateLanguages) {
                String id = "tr_" + lang.toLowerCase(Locale.ROOT);
                RamblerPostDictationByok.ActionChip chip = new RamblerPostDictationByok.ActionChip(
                        id, RamblerPostDictationByok.ActionChip.KIND_TRANSLATE, lang, lang);
                listContainer.addView(buildChipCheckRow(activity, pal, chip, selected, renderRef[0]));
            }
            TextView addLangBtn = RamblerUiKit.createPillButton(
                    activity,
                    RamblerText.get(activity, R.string.rambler_pd_chips_add_lang),
                    false,
                    pal,
                    () -> {
                        EditText input = new EditText(activity);
                        input.setHint(RamblerText.get(activity, R.string.rambler_pd_tr_lang_hint));
                        input.setSingleLine(true);
                        input.setInputType(
                                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
                        RamblerUiKit.styleInput(activity, input);
                        LinearLayout wrap = new LinearLayout(activity);
                        wrap.setPadding(dp(activity, 20), dp(activity, 8), dp(activity, 20), 0);
                        wrap.addView(input, matchWrap());
                        AlertDialog addLangDialog = new AlertDialog.Builder(activity)
                                .setTitle(RamblerText.get(activity, R.string.rambler_pd_chips_group_translate))
                                .setView(wrap)
                                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_add), (d, w) -> {
                                    String lang = input.getText().toString().trim();
                                    if (lang.isEmpty()) {
                                        return;
                                    }
                                    if (!containsIgnoreCase(translateLanguages, lang)) {
                                        translateLanguages.add(0, lang);
                                    }
                                    String id = "tr_" + lang.toLowerCase(Locale.ROOT);
                                    if (!selected.containsKey(id)) {
                                        if (selected.size() >= RamblerPostDictationByok.MAX_ACTION_CHIPS) {
                                            Toast.makeText(
                                                    activity,
                                                    RamblerText.get(activity, R.string.rambler_pd_chips_max_toast),
                                                    Toast.LENGTH_SHORT).show();
                                        } else {
                                            selected.put(id, new RamblerPostDictationByok.ActionChip(
                                                    id,
                                                    RamblerPostDictationByok.ActionChip.KIND_TRANSLATE,
                                                    lang,
                                                    lang));
                                        }
                                    }
                                    renderRef[0].run();
                                })
                                .create();
                        RamblerUiKit.showM3Dialog(addLangDialog);
                    });
            LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            addLp.topMargin = dp(activity, 4);
            addLp.bottomMargin = dp(activity, 6);
            listContainer.addView(addLangBtn, addLp);

            // 2. Built-in quick edits
            listContainer.addView(fieldLabel(
                    activity, pal, RamblerText.get(activity, R.string.rambler_pd_chips_group_builtin)));
            for (RamblerPostDictationByok.ActionChip chip : RamblerPostDictationByok.builtInCatalog(activity)) {
                listContainer.addView(buildChipCheckRow(activity, pal, chip, selected, renderRef[0]));
            }

            // 3. Enabled custom prompts
            List<RamblerPostDictationByok.CustomPrompt> enabledPrompts =
                    new ArrayList<RamblerPostDictationByok.CustomPrompt>();
            for (RamblerPostDictationByok.CustomPrompt cp : RamblerPostDictationByok.readCustomPrompts(activity)) {
                if (cp != null && cp.enabled && !cp.prompt.isEmpty()) {
                    enabledPrompts.add(cp);
                }
            }
            if (!enabledPrompts.isEmpty()) {
                listContainer.addView(fieldLabel(
                        activity, pal, RamblerText.get(activity, R.string.rambler_pd_chips_group_custom)));
                for (RamblerPostDictationByok.CustomPrompt cp : enabledPrompts) {
                    RamblerPostDictationByok.ActionChip chip = new RamblerPostDictationByok.ActionChip(
                            "cp_" + cp.id,
                            RamblerPostDictationByok.ActionChip.KIND_CUSTOM_PROMPT,
                            cp.name,
                            cp.id);
                    listContainer.addView(buildChipCheckRow(activity, pal, chip, selected, renderRef[0]));
                }
            }
        };
        renderRef[0].run();

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(root);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(activity, R.string.rambler_pd_chips_picker_title))
                .setView(scroll)
                .setNeutralButton(RamblerText.get(activity, R.string.rambler_pd_chips_reset), null)
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), (d, w) -> {
                    RamblerPostDictationByok.writeActionChips(
                            activity, new ArrayList<RamblerPostDictationByok.ActionChip>(selected.values()));
                    Toast.makeText(
                            activity,
                            RamblerText.get(activity, R.string.rambler_pd_chips_saved),
                            Toast.LENGTH_SHORT).show();
                    if (onSaved != null) {
                        onSaved.run();
                    }
                })
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
            selected.clear();
            for (RamblerPostDictationByok.ActionChip def : RamblerPostDictationByok.defaultActionChips(activity)) {
                selected.put(def.id, def);
            }
            renderRef[0].run();
        }));
        RamblerUiKit.showM3Dialog(dialog);
    }

    private static CheckBox buildChipCheckRow(
            Activity activity,
            RamblerWaveformDialogs.Palette pal,
            RamblerPostDictationByok.ActionChip chip,
            Map<String, RamblerPostDictationByok.ActionChip> selected,
            Runnable rerender) {
        CheckBox cb = new CheckBox(activity);
        cb.setText(chip.label);
        cb.setTextColor(pal.primary);
        cb.setChecked(selected.containsKey(chip.id));
        cb.setOnClickListener(v -> {
            if (cb.isChecked()) {
                if (selected.size() >= RamblerPostDictationByok.MAX_ACTION_CHIPS) {
                    cb.setChecked(false);
                    Toast.makeText(
                            activity,
                            RamblerText.get(activity, R.string.rambler_pd_chips_max_toast),
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                selected.put(chip.id, chip);
            } else {
                selected.remove(chip.id);
            }
            if (rerender != null) {
                rerender.run();
            }
        });
        return cb;
    }

    private static boolean containsIgnoreCase(List<String> list, String value) {
        if (list == null || value == null) {
            return false;
        }
        for (String item : list) {
            if (item != null && item.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    private static String formatAppsScope(
            Activity activity, List<String> packages, Map<String, String> labels) {
        if (packages.isEmpty()) {
            return RamblerText.get(activity, R.string.rambler_pd_tr_scope_all);
        }
        return RamblerCustomInstructionRules.formatPackageList(activity, packages, labels, 3);
    }

    private static TextView fieldLabel(
            Activity activity, RamblerWaveformDialogs.Palette pal, String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(pal.secondary);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = dp(activity, 8);
        lp.bottomMargin = dp(activity, 2);
        tv.setLayoutParams(lp);
        return tv;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static int dp(Activity activity, float value) {
        float density = activity.getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }
}
