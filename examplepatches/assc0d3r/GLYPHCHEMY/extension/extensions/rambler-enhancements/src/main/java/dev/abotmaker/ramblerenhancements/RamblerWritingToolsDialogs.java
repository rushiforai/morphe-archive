package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dialogs for creating and editing saved AI Write ("Describe your edit") custom instructions.
 */
final class RamblerWritingToolsDialogs {
    interface PromptSavedCallback {
        void onSaved(RamblerWritingToolsPrompts.SavedPrompt saved);
    }

    private RamblerWritingToolsDialogs() {
    }

    static void showPromptEditorDialog(
            Activity activity,
            RamblerWritingToolsPrompts.SavedPrompt existing,
            PromptSavedCallback onSave,
            Runnable onDelete) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        int dp = RamblerUiKit.dp(activity, 1);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp * 20, dp * 12, dp * 20, dp * 6);
        scroll.addView(container, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView labelHeader = new TextView(activity);
        labelHeader.setText(RamblerText.get(activity, R.string.rambler_wt_editor_chip_label_header));
        labelHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        labelHeader.setTypeface(Typeface.DEFAULT_BOLD);
        labelHeader.setTextColor(pal.accent);
        container.addView(labelHeader);

        EditText labelInput = new EditText(activity);
        labelInput.setHint(RamblerText.get(activity, R.string.rambler_wt_editor_chip_label_hint));
        labelInput.setSingleLine(true);
        labelInput.setText(existing == null ? "" : existing.displayLabel());
        container.addView(labelInput);

        TextView instrHeader = new TextView(activity);
        instrHeader.setText(RamblerText.get(activity, R.string.rambler_wt_editor_instr_header));
        instrHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        instrHeader.setTypeface(Typeface.DEFAULT_BOLD);
        instrHeader.setTextColor(pal.accent);
        LinearLayout.LayoutParams instrHeaderLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        instrHeaderLp.topMargin = dp * 12;
        container.addView(instrHeader, instrHeaderLp);

        EditText instrInput = new EditText(activity);
        instrInput.setHint(RamblerText.get(activity, R.string.rambler_wt_editor_instr_hint));
        instrInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        instrInput.setMinLines(3);
        instrInput.setMaxLines(7);
        instrInput.setText(existing == null ? "" : existing.instruction);
        container.addView(instrInput);

        TextView lengthNote = new TextView(activity);
        lengthNote.setTag("prompt_length_note");
        lengthNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        container.addView(lengthNote);
        showPromptLength(lengthNote, instrInput.getText(), pal);
        instrInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                showPromptLength(lengthNote, text, pal);
            }
        });

        android.widget.CheckBox showInMainCheck = new android.widget.CheckBox(activity);
        showInMainCheck.setText(RamblerText.get(activity, R.string.rambler_wt_editor_show_in_main));
        showInMainCheck.setTextColor(pal.primary);
        showInMainCheck.setChecked(existing == null || existing.showInMainPanel);
        LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        checkLp.topMargin = dp * 10;
        container.addView(showInMainCheck, checkLp);

        if (existing == null) {
            List<RamblerUiKit.TemplateChip> chips = new ArrayList<RamblerUiKit.TemplateChip>();
            for (RamblerWritingToolsPrompts.StarterTemplate tmpl
                    : RamblerWritingToolsPrompts.STARTER_TEMPLATES) {
                String lbl = tmpl.displayLabel(activity);
                String instr = tmpl.displayInstruction(activity);
                chips.add(new RamblerUiKit.TemplateChip(lbl, lbl + "|" + instr));
            }
            RamblerUiKit.addStarterTemplateStrip(
                    activity,
                    container,
                    RamblerText.get(activity, R.string.rambler_wt_editor_starter_header),
                    chips,
                    chip -> {
                        int sep = chip.value.indexOf('|');
                        String lbl = sep >= 0 ? chip.value.substring(0, sep) : chip.label;
                        String instr = sep >= 0 ? chip.value.substring(sep + 1) : chip.value;
                        labelInput.setText(lbl);
                        labelInput.setSelection(lbl.length());
                        instrInput.setText(instr);
                        instrInput.setSelection(instr.length());
                    });
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(
                        activity,
                        existing == null
                                ? R.string.rambler_wt_editor_title_add
                                : R.string.rambler_wt_editor_title_edit))
                .setView(scroll)
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), null);

        if (existing != null && onDelete != null) {
            builder.setNeutralButton(
                    RamblerText.get(activity, R.string.rambler_common_delete),
                    (d, w) -> onDelete.run());
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String instr = instrInput.getText() == null
                            ? ""
                            : instrInput.getText().toString().trim();
                    if (instr.isEmpty()) {
                        Toast.makeText(
                                activity,
                                RamblerText.get(activity, R.string.rambler_wt_editor_err_enter_instr),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (instr.length() > RamblerWritingToolsPrompts.MAX_INSTRUCTION_LENGTH) {
                        Toast.makeText(
                                activity,
                                promptTooLong(activity, instr.length()),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    String lbl = labelInput.getText() == null
                            ? ""
                            : labelInput.getText().toString().trim();
                    RamblerWritingToolsPrompts.SavedPrompt saved =
                            RamblerWritingToolsPrompts.upsertPrompt(
                                    activity,
                                    existing == null ? null : existing.id,
                                    lbl,
                                    instr,
                                    showInMainCheck.isChecked());
                    if (saved == null) {
                        Toast.makeText(
                                activity,
                                RamblerText.get(activity, R.string.rambler_ci_toast_default_err),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    dialog.dismiss();
                    if (onSave != null) {
                        onSave.onSaved(saved);
                    }
                }));
        dialog.show();
    }

    /** Says nothing about short prompts, warns about long ones and explains why one can't be saved. */
    private static void showPromptLength(
            TextView note, CharSequence text, RamblerWaveformDialogs.Palette pal) {
        int length = text == null ? 0 : text.toString().trim().length();
        boolean tooLong = length > RamblerWritingToolsPrompts.MAX_INSTRUCTION_LENGTH;
        note.setVisibility(length > RamblerWritingToolsPrompts.LONG_INSTRUCTION_LENGTH
                ? View.VISIBLE : View.GONE);
        note.setTextColor(tooLong ? 0xFFD93025 : pal.secondary);
        note.setText(tooLong
                ? promptTooLong(note.getContext(), length)
                : RamblerText.format(
                        note.getContext(),
                        R.string.rambler_wt_editor_long_note,
                        count(length),
                        count(RamblerWritingToolsPrompts.MAX_INSTRUCTION_LENGTH)));
    }

    private static String promptTooLong(Context context, int length) {
        return RamblerText.format(
                context,
                R.string.rambler_wt_editor_err_too_long,
                count(length),
                count(RamblerWritingToolsPrompts.MAX_INSTRUCTION_LENGTH));
    }

    private static String count(int characters) {
        return NumberFormat.getIntegerInstance().format(characters);
    }

    static void showByokConfigDialog(RamblerEnhancementsActivity activity, Runnable onSaved) {
        showByokConfigDialog(activity, onSaved, true);
    }

    /** {@code showEnableSwitch} is false where the page behind already has that same switch. */
    static void showByokConfigDialog(
            RamblerEnhancementsActivity activity, Runnable onSaved, boolean showEnableSwitch) {
        RamblerWaveformDialogs.Palette pal = RamblerWaveformDialogs.palette(activity);
        int dp = RamblerUiKit.dp(activity, 1);
        RamblerWritingToolsByokClient.Config current =
                RamblerWritingToolsByokClient.readConfig(activity);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp * 20, dp * 12, dp * 20, dp * 8);
        scroll.addView(container, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final String[] selectedProvider = new String[]{current.provider};
        final String[] activePresetId = new String[]{current.presetId()};
        final Map<String, String> keysByPreset = new LinkedHashMap<String, String>();
        for (RamblerWritingToolsByokClient.Preset p : RamblerWritingToolsByokClient.PRESETS) {
            keysByPreset.put(p.id, RamblerWritingToolsByokClient.readProviderApiKey(activity, p.id));
        }
        keysByPreset.put(
                RamblerWritingToolsByokClient.PRESET_ID_CUSTOM,
                RamblerWritingToolsByokClient.readProviderApiKey(
                        activity, RamblerWritingToolsByokClient.PRESET_ID_CUSTOM));
        keysByPreset.put(activePresetId[0], current.apiKey);

        TextView intro = new TextView(activity);
        intro.setText(RamblerText.get(activity, R.string.rambler_wt_byok_intro));
        intro.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        intro.setTextColor(pal.secondary);
        container.addView(intro);

        android.widget.CheckBox enableByokCheck = new android.widget.CheckBox(activity);
        enableByokCheck.setText(RamblerText.get(activity, R.string.rambler_wt_byok_enable_check));
        enableByokCheck.setTextColor(pal.primary);
        enableByokCheck.setTypeface(Typeface.DEFAULT_BOLD);
        enableByokCheck.setChecked(current.hasCredentials() ? current.enabled : true);
        LinearLayout.LayoutParams enLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        enLp.topMargin = dp * 8;
        enableByokCheck.setVisibility(showEnableSwitch ? View.VISIBLE : View.GONE);
        container.addView(enableByokCheck, enLp);

        // Fields created upfront so preset chips & format pills can update them cleanly
        EditText apiKeyInput = new EditText(activity);
        EditText baseUrlInput = new EditText(activity);
        EditText modelInput = new EditText(activity);
        TextView providerStatus = new TextView(activity);
        TextView getKeyBtn = RamblerUiKit.createPillButton(activity, "", true, pal, null);
        TextView testResult = new TextView(activity);

        final List<TextView> presetPills = new ArrayList<TextView>();
        final TextView[] formatButtons = new TextView[2]; // 0 = Gemini API, 1 = OpenAI-compatible
        final boolean[] programmaticUpdate = new boolean[]{false};

        Runnable refreshSelectionUi = () -> {
            String curUrl = baseUrlInput.getText() == null
                    ? ""
                    : baseUrlInput.getText().toString().trim();
            String detectedId = RamblerWritingToolsByokClient.presetIdFor(
                    selectedProvider[0], curUrl);
            activePresetId[0] = detectedId;
            boolean isGemini = RamblerWritingToolsByokClient.PROVIDER_GEMINI.equals(
                    selectedProvider[0]);
            for (int i = 0; i < RamblerWritingToolsByokClient.PRESETS.length; i++) {
                RamblerWritingToolsByokClient.Preset p = RamblerWritingToolsByokClient.PRESETS[i];
                RamblerUiKit.stylePillButton(
                        activity, presetPills.get(i), p.id.equals(detectedId), pal);
            }
            if (formatButtons[0] != null) {
                RamblerUiKit.stylePillButton(activity, formatButtons[0], isGemini, pal);
            }
            if (formatButtons[1] != null) {
                RamblerUiKit.stylePillButton(activity, formatButtons[1], !isGemini, pal);
            }
            providerStatus.setText(RamblerText.get(
                    activity,
                    isGemini
                            ? R.string.rambler_wt_byok_format_status_gemini
                            : R.string.rambler_wt_byok_format_status_openai));
            RamblerWritingToolsByokClient.Preset matchedPreset =
                    RamblerWritingToolsByokClient.presetFor(selectedProvider[0], curUrl);
            if (matchedPreset != null) {
                getKeyBtn.setVisibility(View.VISIBLE);
                getKeyBtn.setText(matchedPreset.displayApiKeyButtonLabel(activity));
                final String targetUrl = matchedPreset.apiKeyUrl;
                getKeyBtn.setOnClickListener(v -> openExternalUrl(activity, targetUrl));
            } else {
                getKeyBtn.setVisibility(View.GONE);
            }
        };

        Runnable stashCurrentKey = () -> {
            String keyNow = apiKeyInput.getText() == null
                    ? ""
                    : apiKeyInput.getText().toString().trim();
            keysByPreset.put(activePresetId[0], keyNow);
        };

        // Provider quick-switch presets (Groq default, Gemini, OpenRouter, OpenAI)
        TextView presetHeader = createFieldLabel(
                activity,
                RamblerText.get(activity, R.string.rambler_wt_byok_presets_header),
                pal.accent,
                dp * 12);
        container.addView(presetHeader);
        RamblerUiKit.FlowRowLayout presetRow = new RamblerUiKit.FlowRowLayout(
                activity, dp * 8, dp * 8);
        LinearLayout.LayoutParams presetRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        presetRowLp.topMargin = dp * 6;
        container.addView(presetRow, presetRowLp);

        for (int i = 0; i < RamblerWritingToolsByokClient.PRESETS.length; i++) {
            final RamblerWritingToolsByokClient.Preset preset =
                    RamblerWritingToolsByokClient.PRESETS[i];
            TextView pill = RamblerUiKit.createPillButton(
                    activity,
                    preset.displayLabel(activity),
                    preset.id.equals(activePresetId[0]),
                    pal,
                    () -> {
                        stashCurrentKey.run();
                        selectedProvider[0] = preset.provider;
                        activePresetId[0] = preset.id;
                        programmaticUpdate[0] = true;
                        try {
                            baseUrlInput.setText(preset.baseUrl);
                            modelInput.setText(preset.model);
                            String savedKey = keysByPreset.get(preset.id);
                            apiKeyInput.setText(savedKey == null ? "" : savedKey);
                        } finally {
                            programmaticUpdate[0] = false;
                        }
                        testResult.setText("");
                        refreshSelectionUi.run();
                    });
            presetPills.add(pill);
            presetRow.addView(pill);
        }

        // Format, endpoint and model sit in a fold: a preset fills all three.
        final LinearLayout advancedBox = new LinearLayout(activity);
        advancedBox.setOrientation(LinearLayout.VERTICAL);
        advancedBox.setTag("byok_advanced");

        // Provider API format row (always switchable anytime)
        TextView formatHeader = createFieldLabel(
                activity,
                RamblerText.get(activity, R.string.rambler_wt_byok_format_header),
                pal.accent,
                dp * 12);
        advancedBox.addView(formatHeader);
        LinearLayout providerRow = new LinearLayout(activity);
        providerRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams provRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        provRowLp.topMargin = dp * 6;
        advancedBox.addView(providerRow, provRowLp);

        formatButtons[0] = RamblerUiKit.createPillButton(
                activity,
                RamblerText.get(activity, R.string.rambler_wt_byok_format_gemini),
                RamblerWritingToolsByokClient.PROVIDER_GEMINI.equals(selectedProvider[0]),
                pal,
                () -> {
                    if (RamblerWritingToolsByokClient.PROVIDER_GEMINI.equals(selectedProvider[0])) {
                        refreshSelectionUi.run();
                        return;
                    }
                    stashCurrentKey.run();
                    selectedProvider[0] = RamblerWritingToolsByokClient.PROVIDER_GEMINI;
                    activePresetId[0] = RamblerWritingToolsByokClient.PRESET_ID_GEMINI;
                    programmaticUpdate[0] = true;
                    try {
                        baseUrlInput.setText(RamblerWritingToolsByokClient.DEFAULT_GEMINI_BASE_URL);
                        modelInput.setText(RamblerWritingToolsByokClient.DEFAULT_GEMINI_MODEL);
                        String savedKey = keysByPreset.get(
                                RamblerWritingToolsByokClient.PRESET_ID_GEMINI);
                        apiKeyInput.setText(savedKey == null ? "" : savedKey);
                    } finally {
                        programmaticUpdate[0] = false;
                    }
                    testResult.setText("");
                    refreshSelectionUi.run();
                });
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pillLp.rightMargin = dp * 8;
        providerRow.addView(formatButtons[0], pillLp);

        formatButtons[1] = RamblerUiKit.createPillButton(
                activity,
                RamblerText.get(activity, R.string.rambler_wt_byok_format_openai),
                RamblerWritingToolsByokClient.PROVIDER_OPENAI.equals(selectedProvider[0]),
                pal,
                () -> {
                    if (RamblerWritingToolsByokClient.PROVIDER_OPENAI.equals(selectedProvider[0])) {
                        refreshSelectionUi.run();
                        return;
                    }
                    stashCurrentKey.run();
                    selectedProvider[0] = RamblerWritingToolsByokClient.PROVIDER_OPENAI;
                    activePresetId[0] = RamblerWritingToolsByokClient.PRESET_ID_GROQ;
                    programmaticUpdate[0] = true;
                    try {
                        baseUrlInput.setText(RamblerWritingToolsByokClient.GROQ_BASE_URL);
                        modelInput.setText(RamblerWritingToolsByokClient.GROQ_DEFAULT_MODEL);
                        String savedKey = keysByPreset.get(
                                RamblerWritingToolsByokClient.PRESET_ID_GROQ);
                        apiKeyInput.setText(savedKey == null ? "" : savedKey);
                    } finally {
                        programmaticUpdate[0] = false;
                    }
                    testResult.setText("");
                    refreshSelectionUi.run();
                });
        providerRow.addView(formatButtons[1]);

        providerStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        providerStatus.setTextColor(pal.secondary);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = dp * 6;
        advancedBox.addView(providerStatus, statusLp);

        // API Key + clickable provider API key creation link
        TextView keyHeader = createFieldLabel(
                activity,
                RamblerText.get(activity, R.string.rambler_wt_byok_api_key_header),
                pal.accent,
                dp * 12);
        container.addView(keyHeader);
        apiKeyInput.setHint(RamblerText.get(activity, R.string.rambler_wt_byok_api_key_hint));
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        apiKeyInput.setText(current.apiKey);
        container.addView(apiKeyInput);

        LinearLayout keyActionRow = new LinearLayout(activity);
        keyActionRow.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams keyActionLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        keyActionLp.topMargin = dp * 4;
        container.addView(keyActionRow, keyActionLp);

        android.widget.CheckBox showKeyCheck = new android.widget.CheckBox(activity);
        showKeyCheck.setText(RamblerText.get(activity, R.string.rambler_wt_byok_show_key));
        showKeyCheck.setTextColor(pal.secondary);
        showKeyCheck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        showKeyCheck.setOnCheckedChangeListener((btn, checked) -> {
            int pos = apiKeyInput.getSelectionEnd();
            apiKeyInput.setInputType(checked
                    ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
                    : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));
            if (pos >= 0 && pos <= apiKeyInput.length()) {
                apiKeyInput.setSelection(pos);
            }
        });
        keyActionRow.addView(showKeyCheck);

        LinearLayout.LayoutParams getKeyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        getKeyLp.topMargin = dp * 6;
        keyActionRow.addView(getKeyBtn, getKeyLp);

        // Base URL
        TextView urlHeader = createFieldLabel(
                activity,
                RamblerText.get(activity, R.string.rambler_wt_byok_base_url_header),
                pal.accent,
                dp * 10);
        advancedBox.addView(urlHeader);
        baseUrlInput.setHint(RamblerWritingToolsByokClient.DEFAULT_BASE_URL);
        baseUrlInput.setSingleLine(true);
        baseUrlInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        baseUrlInput.setText(current.baseUrl);
        advancedBox.addView(baseUrlInput);

        baseUrlInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!programmaticUpdate[0]) {
                    refreshSelectionUi.run();
                }
            }
        });

        // Model name
        TextView modelHeader = createFieldLabel(
                activity,
                RamblerText.get(activity, R.string.rambler_wt_byok_model_header),
                pal.accent,
                dp * 10);
        advancedBox.addView(modelHeader);
        modelInput.setHint(RamblerWritingToolsByokClient.DEFAULT_MODEL);
        modelInput.setSingleLine(true);
        modelInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        modelInput.setText(current.model);
        advancedBox.addView(modelInput);


        // Fallback toggle
        android.widget.CheckBox fallbackCheck = new android.widget.CheckBox(activity);
        fallbackCheck.setText(RamblerText.get(activity, R.string.rambler_wt_byok_fallback_check));
        fallbackCheck.setTextColor(pal.primary);
        fallbackCheck.setChecked(current.fallbackToGboard);
        LinearLayout.LayoutParams fbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fbLp.topMargin = dp * 8;
        container.addView(fallbackCheck, fbLp);

        TextView advancedToggle = RamblerUiKit.createPillButton(activity, "", false, pal, null);
        advancedToggle.setTag("byok_advanced_toggle");
        LinearLayout.LayoutParams advToggleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        advToggleLp.topMargin = dp * 10;
        container.addView(advancedToggle, advToggleLp);
        advancedBox.setVisibility(View.GONE);
        container.addView(advancedBox);

        // Optional second service
        TextView backupHeader = createFieldLabel(
                activity,
                RamblerText.get(activity, R.string.rambler_byok_backup_header),
                pal.accent,
                dp * 12);
        advancedBox.addView(backupHeader);
        TextView backupHint = new TextView(activity);
        backupHint.setText(RamblerText.get(activity, R.string.rambler_byok_backup_hint));
        backupHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        backupHint.setTextColor(pal.secondary);
        advancedBox.addView(backupHint);

        final String[] backupId = {RamblerWritingToolsByokClient.readBackupPresetId(activity)};
        final EditText backupKeyInput = new EditText(activity);
        backupKeyInput.setTag("byok_backup_key");
        backupKeyInput.setHint(RamblerText.get(activity, R.string.rambler_wt_byok_api_key_hint));
        backupKeyInput.setSingleLine(true);
        backupKeyInput.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        final EditText backupModelInput = new EditText(activity);
        backupModelInput.setTag("byok_backup_model");
        backupModelInput.setSingleLine(true);
        backupModelInput.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);

        RamblerUiKit.FlowRowLayout backupRow = new RamblerUiKit.FlowRowLayout(
                activity, dp * 8, dp * 8);
        final List<TextView> backupPills = new ArrayList<TextView>();
        final List<String> backupIds = new ArrayList<String>();
        Runnable refreshBackupUi = () -> {
            for (int i = 0; i < backupPills.size(); i++) {
                RamblerUiKit.stylePillButton(
                        activity, backupPills.get(i), backupIds.get(i).equals(backupId[0]), pal);
            }
            int visibility = backupId[0].isEmpty() ? View.GONE : View.VISIBLE;
            backupKeyInput.setVisibility(visibility);
            backupModelInput.setVisibility(visibility);
        };
        java.util.function.BiConsumer<String, String> fillBackup = (id, model) -> {
            backupId[0] = id;
            String savedKey = keysByPreset.get(id);
            backupKeyInput.setText(savedKey == null ? "" : savedKey);
            backupModelInput.setText(model);
            refreshBackupUi.run();
        };
        backupIds.add("");
        backupPills.add(RamblerUiKit.createPillButton(
                activity,
                RamblerText.get(activity, R.string.rambler_byok_backup_off),
                false,
                pal,
                () -> fillBackup.accept("", "")));
        for (RamblerWritingToolsByokClient.Preset preset : RamblerWritingToolsByokClient.PRESETS) {
            backupIds.add(preset.id);
            backupPills.add(RamblerUiKit.createPillButton(
                    activity,
                    preset.displayLabel(activity),
                    false,
                    pal,
                    () -> fillBackup.accept(preset.id, preset.model)));
        }
        for (TextView pill : backupPills) {
            backupRow.addView(pill);
        }
        LinearLayout.LayoutParams backupRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        backupRowLp.topMargin = dp * 6;
        advancedBox.addView(backupRow, backupRowLp);
        advancedBox.addView(backupKeyInput);
        advancedBox.addView(backupModelInput);
        String savedBackupModel = RamblerWritingToolsByokClient.readBackupModel(activity);
        for (RamblerWritingToolsByokClient.Preset preset : RamblerWritingToolsByokClient.PRESETS) {
            if (preset.id.equals(backupId[0]) && savedBackupModel.isEmpty()) {
                savedBackupModel = preset.model;
            }
        }
        fillBackup.accept(backupId[0], savedBackupModel);

        // Say how much inside was changed, so a closed fold never hides it silently.
        RamblerWritingToolsByokClient.Preset savedPreset =
                RamblerWritingToolsByokClient.presetFor(current.provider, current.baseUrl);
        int advancedChanged = (savedPreset == null ? 1 : 0)
                + (savedPreset != null && !savedPreset.model.equals(current.model) ? 1 : 0)
                + (backupId[0].isEmpty() ? 0 : 1);
        String advancedLabel = RamblerText.get(activity, R.string.rambler_adv_byok);
        advancedToggle.setText(advancedChanged == 0
                ? advancedLabel
                : RamblerText.format(
                        activity, R.string.rambler_adv_byok_changed, advancedLabel, advancedChanged));
        advancedToggle.setOnClickListener(v -> advancedBox.setVisibility(
                advancedBox.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));

        // Live connection tester
        testResult.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        testResult.setTextColor(pal.secondary);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.topMargin = dp * 8;

        TextView testBtn = RamblerUiKit.createPillButton(
                activity,
                RamblerText.get(activity, R.string.rambler_wt_byok_test_btn),
                false,
                pal,
                () -> {
            String key = apiKeyInput.getText() == null ? "" : apiKeyInput.getText().toString().trim();
            String url = baseUrlInput.getText() == null ? "" : baseUrlInput.getText().toString().trim();
            String model = modelInput.getText() == null ? "" : modelInput.getText().toString().trim();
            final RamblerWritingToolsByokClient.Config probe =
                    new RamblerWritingToolsByokClient.Config(
                            true, selectedProvider[0], key, url, model, fallbackCheck.isChecked());
            testResult.setText(RamblerText.format(
                    activity, R.string.rambler_wt_byok_testing, probe.providerLabel(activity), probe.model));
            testResult.setTextColor(pal.secondary);
            Thread t = new Thread(() -> {
                final RamblerWritingToolsByokClient.CallResult res =
                        RamblerWritingToolsByokClient.testConnection(probe);
                activity.runOnUiThread(() -> {
                    if (res.success) {
                        testResult.setText(RamblerText.format(
                                activity,
                                R.string.rambler_wt_byok_connected,
                                res.elapsedMs,
                                probe.model));
                        testResult.setTextColor(pal.accent);
                    } else {
                        testResult.setText("\u2717 " + RamblerByokError.message(activity, res)
                                + "\n" + res.errorSummary);
                        testResult.setTextColor(0xFFD93025);
                    }
                });
            }, "rambler-byok-test");
            t.setDaemon(true);
            activity.askHomeNetworkPermission(probe.baseUrl, t::start);
        });
        LinearLayout.LayoutParams tbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.topMargin = dp * 10;
        container.addView(testBtn, tbLp);
        container.addView(testResult, trLp);

        refreshSelectionUi.run();

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(RamblerText.get(activity, R.string.rambler_wt_byok_title))
                .setView(scroll)
                .setNegativeButton(RamblerText.get(activity, R.string.rambler_common_cancel), null)
                .setPositiveButton(RamblerText.get(activity, R.string.rambler_common_save), null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    stashCurrentKey.run();
                    String key = apiKeyInput.getText() == null
                            ? ""
                            : apiKeyInput.getText().toString().trim();
                    String url = baseUrlInput.getText() == null
                            ? ""
                            : baseUrlInput.getText().toString().trim();
                    String model = modelInput.getText() == null
                            ? ""
                            : modelInput.getText().toString().trim();
                    String normUrl = RamblerWritingToolsByokClient.normalizeBaseUrl(
                            url, selectedProvider[0]);
                    boolean hasAuth = !key.isEmpty()
                            || RamblerWritingToolsByokClient.isLocalEndpoint(normUrl);
                    boolean nextEnabled = enableByokCheck.isChecked() && hasAuth;
                    RamblerWritingToolsByokClient.Config updated =
                            new RamblerWritingToolsByokClient.Config(
                                    nextEnabled,
                                    selectedProvider[0],
                                    key,
                                    url,
                                    model,
                                    fallbackCheck.isChecked());
                    keysByPreset.put(updated.presetId(), updated.apiKey);
                    if (!backupId[0].isEmpty()) {
                        String backupKey = backupKeyInput.getText().toString().trim();
                        int problem = backupId[0].equals(updated.presetId())
                                ? R.string.rambler_byok_backup_same
                                : (backupKey.isEmpty() ? R.string.rambler_byok_backup_no_key : 0);
                        if (problem != 0) {
                            Toast.makeText(
                                    activity,
                                    RamblerText.get(activity, problem),
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        keysByPreset.put(backupId[0], backupKey);
                    }
                    RamblerWritingToolsByokClient.writeBackup(
                            activity, backupId[0], backupModelInput.getText().toString());
                    RamblerWritingToolsByokClient.writeProviderApiKeys(activity, keysByPreset);
                    RamblerWritingToolsByokClient.writeConfig(activity, updated);
                    dialog.dismiss();
                    String toastMsg;
                    if (updated.isReady()) {
                        toastMsg = RamblerText.format(
                                activity,
                                R.string.rambler_wt_byok_toast_enabled,
                                updated.providerLabel(activity),
                                updated.model);
                    } else if (hasAuth && !enableByokCheck.isChecked()) {
                        toastMsg = RamblerText.format(
                                activity,
                                R.string.rambler_wt_byok_toast_paused,
                                updated.providerLabel(activity));
                    } else {
                        toastMsg = RamblerText.get(activity, R.string.rambler_wt_byok_toast_saved_no_key);
                    }
                    Toast.makeText(activity, toastMsg, Toast.LENGTH_SHORT).show();
                    if (onSaved != null) {
                        onSaved.run();
                    }
                    activity.askHomeNetworkPermission(updated.baseUrl, () -> { });
                }));
        dialog.show();
    }

    private static void openExternalUrl(Activity activity, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
        } catch (Throwable err) {
            Toast.makeText(
                    activity,
                    RamblerText.format(activity, R.string.rambler_wt_byok_toast_open_browser, url),
                    Toast.LENGTH_LONG).show();
        }
    }

    private static TextView createFieldLabel(
            Activity activity, String text, int color, int topMarginPx) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(color);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMarginPx;
        tv.setLayoutParams(lp);
        return tv;
    }
}
