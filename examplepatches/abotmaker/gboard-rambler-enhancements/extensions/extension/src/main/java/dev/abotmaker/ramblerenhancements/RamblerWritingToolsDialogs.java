package dev.abotmaker.ramblerenhancements;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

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

    private static final int MAX_EXTRA_KEYS = 4;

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

        android.widget.CheckBox showInMainCheck = new android.widget.CheckBox(activity);
        showInMainCheck.setText(RamblerText.get(activity, R.string.rambler_wt_editor_show_in_main));
        showInMainCheck.setTextColor(pal.primary);
        showInMainCheck.setChecked(existing == null || existing.showInMainPanel);
        LinearLayout.LayoutParams checkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        checkLp.topMargin = dp * 10;
        container.addView(showInMainCheck, checkLp);

        RamblerPromptServicePicker servicePicker = new RamblerPromptServicePicker(
                activity, container, pal, existing == null ? "" : existing.service);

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
                    if (!servicePicker.saveKey()) {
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
                                    showInMainCheck.isChecked(),
                                    servicePicker.selected());
                    dialog.dismiss();
                    if (saved != null && onSave != null) {
                        onSave.onSaved(saved);
                    }
                }));
        dialog.show();
    }

    static void showByokConfigDialog(RamblerEnhancementsActivity activity, Runnable onSaved) {
        showByokConfigDialog(activity, onSaved, true);
    }

    /** {@code showEnableSwitch} is false where the page behind already has that same switch. */
    static void showByokConfigDialog(
            RamblerEnhancementsActivity activity, Runnable onSaved, boolean showEnableSwitch) {
        showByokConfigDialog(activity, onSaved, showEnableSwitch, null);
    }

    /** {@code feature} is turned on once the service is ready; not when the user cancels. */
    static void showByokConfigDialog(
            RamblerEnhancementsActivity activity,
            Runnable onSaved,
            boolean showEnableSwitch,
            Runnable feature) {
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
        boolean hadNoService = !current.hasCredentials();
        for (String savedKey : keysByPreset.values()) {
            hadNoService &= savedKey == null || savedKey.isEmpty();
        }
        final boolean firstService = hadNoService;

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

        final Runnable[] refreshBackupUi = new Runnable[]{() -> { }};
        final Runnable[] beforeServiceChange = new Runnable[]{() -> { }};
        final Runnable[] serviceChanged = new Runnable[]{() -> { }};
        Runnable refreshSelectionUi = () -> {
            String curUrl = baseUrlInput.getText() == null
                    ? ""
                    : baseUrlInput.getText().toString().trim();
            String detectedId = RamblerWritingToolsByokClient.presetIdFor(
                    selectedProvider[0], curUrl);
            boolean changed = !detectedId.equals(activePresetId[0]);
            if (changed) {
                beforeServiceChange[0].run();
            }
            activePresetId[0] = detectedId;
            if (changed) {
                serviceChanged[0].run();
            }
            refreshBackupUi[0].run();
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

        // More keys for the main service
        final Map<String, List<String>> extraKeysByPreset =
                new LinkedHashMap<String, List<String>>();
        for (RamblerWritingToolsByokClient.Preset p : RamblerWritingToolsByokClient.PRESETS) {
            extraKeysByPreset.put(
                    p.id, RamblerWritingToolsByokClient.readExtraKeys(activity, p.id));
        }
        final List<EditText> extraKeyInputs = new ArrayList<EditText>();
        final LinearLayout extraKeysBox = new LinearLayout(activity);
        extraKeysBox.setOrientation(LinearLayout.VERTICAL);
        final TextView extraKeysNote = new TextView(activity);
        final TextView addKeyBtn = RamblerUiKit.createPillButton(activity, "", false, pal, null);
        final android.widget.CheckBox showKeyCheck = new android.widget.CheckBox(activity);

        // Backup services, in the order they are tried
        final List<String> backupIds = new ArrayList<String>();
        final Map<String, EditText> backupKeyInputs = new LinkedHashMap<String, EditText>();
        final Map<String, EditText> backupModelInputs = new LinkedHashMap<String, EditText>();

        Runnable stashCurrentKey = () -> {
            String keyNow = apiKeyInput.getText() == null
                    ? ""
                    : apiKeyInput.getText().toString().trim();
            for (String id : backupIds) {
                keysByPreset.put(id, backupKeyInputs.get(id).getText().toString().trim());
            }
            keysByPreset.put(activePresetId[0], keyNow);
            if (extraKeysByPreset.containsKey(activePresetId[0])) {
                extraKeysByPreset.put(activePresetId[0], textsOf(extraKeyInputs));
                backupKeyInputs.get(activePresetId[0]).setText(keyNow);
            }
        };
        Runnable refreshExtraKeysUi = () -> {
            boolean listed = extraKeysByPreset.containsKey(activePresetId[0]);
            boolean hasKey = apiKeyInput.getText().toString().trim().length() > 0;
            extraKeysBox.setVisibility(listed ? View.VISIBLE : View.GONE);
            extraKeysNote.setVisibility(
                    listed && !extraKeyInputs.isEmpty() ? View.VISIBLE : View.GONE);
            addKeyBtn.setVisibility(listed && hasKey && extraKeyInputs.size() < MAX_EXTRA_KEYS
                    ? View.VISIBLE : View.GONE);
        };
        java.util.function.Function<String, EditText> addExtraKeyInput = text -> {
            EditText input = new EditText(activity);
            input.setTag("byok_extra_key_" + extraKeyInputs.size());
            input.setHint(RamblerText.get(activity, R.string.rambler_wt_byok_api_key_hint));
            input.setSingleLine(true);
            input.setInputType(keyInputType(showKeyCheck.isChecked()));
            input.setText(text);
            extraKeyInputs.add(input);
            extraKeysBox.addView(input);
            return input;
        };
        Runnable fillExtraKeys = () -> {
            extraKeyInputs.clear();
            extraKeysBox.removeAllViews();
            List<String> saved = extraKeysByPreset.get(activePresetId[0]);
            if (saved != null) {
                for (String key : saved) {
                    addExtraKeyInput.apply(key);
                }
            }
            refreshExtraKeysUi.run();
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
                            fillExtraKeys.run();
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
                        fillExtraKeys.run();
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
                        fillExtraKeys.run();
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
        apiKeyInput.setTag("byok_api_key");
        apiKeyInput.setHint(RamblerText.get(activity, R.string.rambler_wt_byok_api_key_hint));
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        apiKeyInput.setText(current.apiKey);
        container.addView(apiKeyInput);
        container.addView(extraKeysBox);
        extraKeysNote.setText(RamblerText.get(activity, R.string.rambler_byok_extra_keys_note));
        extraKeysNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        extraKeysNote.setTextColor(pal.secondary);
        container.addView(extraKeysNote);
        beforeServiceChange[0] = () -> {
            if (extraKeysByPreset.containsKey(activePresetId[0])) {
                extraKeysByPreset.put(activePresetId[0], textsOf(extraKeyInputs));
            }
        };
        serviceChanged[0] = fillExtraKeys;
        apiKeyInput.addTextChangedListener(afterChange(refreshExtraKeysUi));

        LinearLayout keyActionRow = new LinearLayout(activity);
        keyActionRow.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams keyActionLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        keyActionLp.topMargin = dp * 4;
        container.addView(keyActionRow, keyActionLp);

        addKeyBtn.setText(RamblerText.get(activity, R.string.rambler_byok_add_key));
        addKeyBtn.setTag("byok_add_key");
        addKeyBtn.setOnClickListener(v -> {
            addExtraKeyInput.apply("").requestFocus();
            refreshExtraKeysUi.run();
        });
        LinearLayout.LayoutParams addKeyLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        addKeyLp.topMargin = dp * 6;
        keyActionRow.addView(addKeyBtn, addKeyLp);

        showKeyCheck.setText(RamblerText.get(activity, R.string.rambler_wt_byok_show_key));
        showKeyCheck.setTextColor(pal.secondary);
        showKeyCheck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        showKeyCheck.setOnCheckedChangeListener((btn, checked) -> {
            int pos = apiKeyInput.getSelectionEnd();
            apiKeyInput.setInputType(keyInputType(checked));
            for (EditText input : extraKeyInputs) {
                input.setInputType(keyInputType(checked));
            }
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

        // Backup services: folded, with the current choice on the button
        TextView backupToggle = RamblerUiKit.createPillButton(activity, "", false, pal, null);
        backupToggle.setTag("byok_backup_toggle");
        LinearLayout.LayoutParams backupToggleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        backupToggleLp.topMargin = dp * 10;
        container.addView(backupToggle, backupToggleLp);
        final LinearLayout backupBox = new LinearLayout(activity);
        backupBox.setOrientation(LinearLayout.VERTICAL);
        backupBox.setTag("byok_backups");
        backupBox.setVisibility(View.GONE);
        container.addView(backupBox);
        backupToggle.setOnClickListener(v -> backupBox.setVisibility(
                backupBox.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));

        TextView backupHint = new TextView(activity);
        backupHint.setText(RamblerText.get(activity, R.string.rambler_byok_backup_hint));
        backupHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        backupHint.setTextColor(pal.secondary);
        LinearLayout.LayoutParams backupHintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        backupHintLp.topMargin = dp * 6;
        backupBox.addView(backupHint, backupHintLp);
        RamblerUiKit.FlowRowLayout backupRow = new RamblerUiKit.FlowRowLayout(
                activity, dp * 8, dp * 8);
        LinearLayout.LayoutParams backupRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        backupRowLp.topMargin = dp * 6;
        backupBox.addView(backupRow, backupRowLp);
        TextView mainIsNoBackup = new TextView(activity);
        mainIsNoBackup.setTag("byok_main_is_no_backup");
        mainIsNoBackup.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        mainIsNoBackup.setTextColor(pal.secondary);
        LinearLayout.LayoutParams mainNoteLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mainNoteLp.topMargin = dp * 6;
        backupBox.addView(mainIsNoBackup, mainNoteLp);
        LinearLayout backupFields = new LinearLayout(activity);
        backupFields.setOrientation(LinearLayout.VERTICAL);
        backupBox.addView(backupFields);

        final Map<String, TextView> backupPills = new LinkedHashMap<String, TextView>();
        for (RamblerWritingToolsByokClient.Preset preset : RamblerWritingToolsByokClient.PRESETS) {
            EditText keyInput = new EditText(activity);
            keyInput.setTag("byok_backup_key_" + preset.id);
            keyInput.setHint(RamblerText.get(activity, R.string.rambler_wt_byok_api_key_hint));
            keyInput.setSingleLine(true);
            keyInput.setInputType(keyInputType(false));
            backupKeyInputs.put(preset.id, keyInput);
            EditText backupModel = new EditText(activity);
            backupModel.setHint(RamblerText.get(activity, R.string.rambler_wt_byok_model_header));
            backupModel.setSingleLine(true);
            backupModel.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            backupModel.setText(preset.model);
            backupModelInputs.put(preset.id, backupModel);
            TextView pill = RamblerUiKit.createPillButton(activity, "", false, pal, () -> {
                stashCurrentKey.run();
                if (!backupIds.remove(preset.id)) {
                    String savedKey = keysByPreset.get(preset.id);
                    keyInput.setText(savedKey == null ? "" : savedKey);
                    backupIds.add(preset.id);
                }
                refreshBackupUi[0].run();
            });
            pill.setTag("byok_backup_" + preset.id);
            backupPills.put(preset.id, pill);
            backupRow.addView(pill);
        }
        for (RamblerWritingToolsByokClient.BackupChoice choice
                : RamblerWritingToolsByokClient.readBackups(activity)) {
            backupKeyInputs.get(choice.presetId).setText(keysByPreset.get(choice.presetId));
            if (!choice.model.isEmpty()) {
                backupModelInputs.get(choice.presetId).setText(choice.model);
            }
            backupIds.add(choice.presetId);
        }
        refreshBackupUi[0] = () -> {
            backupFields.removeAllViews();
            String mainName = RamblerWritingToolsByokClient.serviceName(activePresetId[0]);
            mainIsNoBackup.setVisibility(mainName.isEmpty() ? View.GONE : View.VISIBLE);
            mainIsNoBackup.setText(RamblerText.format(
                    activity, R.string.rambler_byok_main_is_no_backup, mainName));
            List<String> names = new ArrayList<String>();
            for (Map.Entry<String, TextView> entry : backupPills.entrySet()) {
                // The main service can't be its own backup.
                entry.getValue().setVisibility(
                        entry.getKey().equals(activePresetId[0]) ? View.GONE : View.VISIBLE);
                entry.getValue().setText(
                        RamblerWritingToolsByokClient.serviceName(entry.getKey()));
                RamblerUiKit.stylePillButton(activity, entry.getValue(), false, pal);
            }
            for (String id : backupIds) {
                if (id.equals(activePresetId[0])) {
                    continue;
                }
                String name = RamblerWritingToolsByokClient.serviceName(id);
                names.add(name);
                String numbered = names.size() + ". " + name;
                TextView pill = backupPills.get(id);
                pill.setText(numbered);
                RamblerUiKit.stylePillButton(activity, pill, true, pal);
                backupFields.addView(createFieldLabel(activity, numbered, pal.accent, dp * 10));
                backupFields.addView(backupKeyInputs.get(id));
                backupFields.addView(backupModelInputs.get(id));
            }
            backupToggle.setText(RamblerText.format(
                    activity,
                    R.string.rambler_byok_backup_header,
                    names.isEmpty()
                            ? RamblerText.get(activity, R.string.rambler_byok_backup_off)
                            : android.text.TextUtils.join(", ", names)));
        };
        fillExtraKeys.run();

        TextView advancedToggle = RamblerUiKit.createPillButton(activity, "", false, pal, null);
        advancedToggle.setTag("byok_advanced_toggle");
        LinearLayout.LayoutParams advToggleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        advToggleLp.topMargin = dp * 10;
        container.addView(advancedToggle, advToggleLp);
        advancedBox.setVisibility(View.GONE);
        container.addView(advancedBox);

        // Say how much inside was changed, so a closed fold never hides it silently.
        RamblerWritingToolsByokClient.Preset savedPreset =
                RamblerWritingToolsByokClient.presetFor(current.provider, current.baseUrl);
        int advancedChanged = (savedPreset == null ? 1 : 0)
                + (savedPreset != null && !savedPreset.model.equals(current.model) ? 1 : 0);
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
                            true, selectedProvider[0], key, url, model);
            testResult.setText(RamblerText.format(
                    activity, R.string.rambler_wt_byok_testing, probe.providerLabel(activity), probe.model));
            testResult.setTextColor(pal.secondary);
            final List<String> moreKeys =
                    extraKeysByPreset.containsKey(activePresetId[0])
                            ? textsOf(extraKeyInputs)
                            : new ArrayList<String>();
            Thread t = new Thread(() -> {
                RamblerWritingToolsByokClient.CallResult last =
                        RamblerWritingToolsByokClient.testConnection(probe);
                int tested = 1;
                for (String next : moreKeys) {
                    if (!last.success) {
                        break;
                    }
                    last = RamblerWritingToolsByokClient.testConnection(
                            new RamblerWritingToolsByokClient.Config(
                                    true, probe.provider, next, probe.baseUrl, probe.model));
                    tested++;
                }
                final RamblerWritingToolsByokClient.CallResult res = last;
                final String keyLabel = moreKeys.isEmpty()
                        ? ""
                        : RamblerText.format(activity, R.string.rambler_byok_key_number, tested)
                                + " ";
                activity.runOnUiThread(() -> {
                    if (res.success) {
                        testResult.setText(RamblerText.format(
                                activity,
                                R.string.rambler_wt_byok_connected,
                                res.elapsedMs,
                                probe.model));
                        testResult.setTextColor(pal.accent);
                    } else {
                        testResult.setText("\u2717 " + keyLabel + RamblerByokError.message(activity, res, probe)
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

        if (dialog.getWindow() != null) {
            // Keeps Save above the keyboard while the key is being typed.
            dialog.getWindow().setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    if (apiKeyInput.getText().toString().trim().isEmpty()
                            && extraKeysByPreset.containsKey(activePresetId[0])) {
                        // The first key was removed, so the next one takes its place.
                        for (EditText input : extraKeyInputs) {
                            String next = input.getText().toString().trim();
                            if (!next.isEmpty()) {
                                apiKeyInput.setText(next);
                                input.setText("");
                                break;
                            }
                        }
                    }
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
                                    model);
                    keysByPreset.put(updated.presetId(), updated.apiKey);
                    List<RamblerWritingToolsByokClient.BackupChoice> backups =
                            new ArrayList<RamblerWritingToolsByokClient.BackupChoice>();
                    for (String id : backupIds) {
                        if (id.equals(updated.presetId())) {
                            continue;
                        }
                        String savedKey = keysByPreset.get(id);
                        if (savedKey == null || savedKey.isEmpty()) {
                            Toast.makeText(
                                    activity,
                                    RamblerText.format(
                                            activity,
                                            R.string.rambler_byok_key_missing,
                                            RamblerWritingToolsByokClient.serviceName(id)),
                                    Toast.LENGTH_SHORT).show();
                            backupBox.setVisibility(View.VISIBLE);
                            backupKeyInputs.get(id).requestFocus();
                            return;
                        }
                        backups.add(new RamblerWritingToolsByokClient.BackupChoice(
                                id, backupModelInputs.get(id).getText().toString()));
                    }
                    RamblerWritingToolsByokClient.writeBackups(activity, backups);
                    for (Map.Entry<String, List<String>> entry : extraKeysByPreset.entrySet()) {
                        RamblerWritingToolsByokClient.writeExtraKeys(
                                activity, entry.getKey(), entry.getValue());
                    }
                    RamblerWritingToolsByokClient.writeProviderApiKeys(activity, keysByPreset);
                    RamblerWritingToolsByokClient.writeConfig(activity, updated);
                    dialog.dismiss();
                    if (updated.isReady() && (firstService || feature != null)) {
                        if (firstService) {
                            activity.onAiServiceAdded(updated, feature);
                        } else {
                            feature.run();
                        }
                    }
                    String toastMsg;
                    if (updated.isReady() && firstService) {
                        toastMsg = null;
                    } else if (updated.isReady()) {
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
                    if (toastMsg != null) {
                        Toast.makeText(activity, toastMsg, Toast.LENGTH_SHORT).show();
                    }
                    if (onSaved != null) {
                        onSaved.run();
                    }
                    activity.askHomeNetworkPermission(updated.baseUrl, () -> { });
                }));
        dialog.show();
    }

    static void openExternalUrl(Activity activity, String url) {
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

    private static int keyInputType(boolean visible) {
        return InputType.TYPE_CLASS_TEXT | (visible
                ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                : InputType.TYPE_TEXT_VARIATION_PASSWORD);
    }

    /** What is typed into the fields, without the empty ones. */
    private static List<String> textsOf(List<EditText> inputs) {
        List<String> texts = new ArrayList<String>();
        for (EditText input : inputs) {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                texts.add(text);
            }
        }
        return texts;
    }

    private static TextWatcher afterChange(Runnable action) {
        return new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                action.run();
            }
        };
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
