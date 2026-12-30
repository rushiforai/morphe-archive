package app.morphe.extension.newx.translation;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.crimera.settings.CustomScreenFragment;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.ChoiceRow;
import app.morphe.extension.crimera.ui.DialogView;
import app.morphe.extension.crimera.ui.TrayView;
import app.morphe.extension.newx.settings.NewXSettingsActivity;
import app.morphe.extension.newx.ui.Theme;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/** Settings screen that picks the post translator, target language, and excluded auto-translate languages. */
@SuppressWarnings("deprecation")
public final class TranslatorFragment extends CustomScreenFragment {
    private static final String[][] OPENAI_PRESETS = {
            {"OpenAI", "OpenAI", "https://api.openai.com/v1", "gpt-4o-mini"},
            {"DeepSeek", "DeepSeek", "https://api.deepseek.com", "deepseek-chat"},
            {"OpenRouter", "OpenRouter", "https://openrouter.ai/api/v1", "openai/gpt-4o-mini"},
            {"Gemini", "Gemini", "https://generativelanguage.googleapis.com/v1beta/openai", "gemini-2.5-flash"},
            {"Groq", "Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"},
            {"Ollama (Local)", "Ollama", "http://localhost:11434/v1", "qwen2.5:7b"},
    };
    private static final String[][] ANTHROPIC_PRESETS = {
            {"Claude Haiku 4.5", "Claude Haiku", AnthropicProvider.DEFAULT_URL, "claude-haiku-4-5"},
            {"Claude Sonnet 4.5", "Claude Sonnet", AnthropicProvider.DEFAULT_URL, "claude-sonnet-4-5"},
    };
    private static final String[][] GEMINI_PRESETS = {
            {"Gemini 2.5 Flash", "Gemini Flash", GeminiProvider.DEFAULT_URL, "gemini-2.5-flash"},
            {"Gemini 2.5 Flash-Lite", "Gemini Flash-Lite", GeminiProvider.DEFAULT_URL, "gemini-2.5-flash-lite"},
    };

    private final TranslatorConfig config = TranslatorConfig.shared();
    private LinearLayout providerRows;
    private TextView languageValue;
    private TextView excludedValue;

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        Context context = requireContext();
        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(SettingsUi.backgroundColor(context));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 0, 0, Theme.dpToPx(context, 24f));
        ScrollView scroll = new ScrollView(context);
        scroll.addView(content, new FrameLayout.LayoutParams(-1, -2));
        root.addView(scroll, matchParent());

        content.addView(
                Theme.sectionHeader(context, StringRef.str("piko_newx_translator_section_provider")),
                new LinearLayout.LayoutParams(-1, -2)
        );
        providerRows = new LinearLayout(context);
        providerRows.setOrientation(LinearLayout.VERTICAL);
        content.addView(providerRows, new LinearLayout.LayoutParams(-1, -2));

        ButtonView addButton = SettingsUi.dialogButton(
                context,
                StringRef.str("piko_newx_translator_add_custom")
        );
        addButton.setMinimumHeight(Theme.dpToPx(context, 48f));
        addButton.setOnClickListener(ignored -> showProviderTray(null));
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(-1, -2);
        addParams.setMargins(
                Theme.dpToPx(context, 12f),
                Theme.dpToPx(context, 4f),
                Theme.dpToPx(context, 12f),
                Theme.dpToPx(context, 8f)
        );
        content.addView(addButton, addParams);

        content.addView(SettingsUi.divider(context));
        content.addView(
                Theme.sectionHeader(context, StringRef.str("piko_newx_translator_section_target")),
                new LinearLayout.LayoutParams(-1, -2)
        );
        content.addView(languageRow(context), new LinearLayout.LayoutParams(-1, -2));

        content.addView(SettingsUi.divider(context));
        content.addView(
                Theme.sectionHeader(context, StringRef.str("piko_newx_translator_section_excluded")),
                new LinearLayout.LayoutParams(-1, -2)
        );
        content.addView(excludedLanguagesRow(context), new LinearLayout.LayoutParams(-1, -2));

        refresh();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        Activity activity = getActivity();
        if (activity instanceof NewXSettingsActivity settingsActivity) {
            settingsActivity.setPageTitle(StringRef.str("piko_newx_translation_translator_title"));
        }
        refresh();
    }

    private void refresh() {
        if (providerRows == null || languageValue == null || excludedValue == null || !isAdded()) return;
        Context context = requireContext();
        providerRows.removeAllViews();
        String selectedId = config.selectedId();
        for (TranslationProvider provider : config.providers()) {
            TranslatorConfig.CustomProvider custom = config.customProvider(provider.id());
            String warning = missingApiKeyWarning(custom);
            ChoiceRow row = SettingsUi.choiceRow(
                    context,
                    rowTitle(context, provider.displayName(), summaryFor(provider.id(), custom), warning),
                    provider.id().equals(selectedId),
                    false
            );
            row.setOnCheckedChangeListener(checked -> {
                if (!checked || provider.id().equals(config.selectedId())) return;
                config.select(provider.id());
                refresh();
            });
            if (custom != null) {
                row.setOnLongClickListener(ignored -> {
                    showProviderTray(custom);
                    return true;
                });
                LinearLayout wrapper = new LinearLayout(context);
                wrapper.setOrientation(LinearLayout.HORIZONTAL);
                wrapper.setGravity(Gravity.CENTER_VERTICAL);
                wrapper.addView(row, new LinearLayout.LayoutParams(0, -2, 1f));

                ButtonView editButton = SettingsUi.dialogButton(
                        context,
                        StringRef.str("piko_newx_post_option_edit")
                );
                editButton.setMinimumHeight(Theme.dpToPx(context, 48f));
                editButton.setContentDescription(
                        StringRef.str("piko_newx_translator_edit_action", custom.name)
                );
                editButton.setOnClickListener(ignored -> showProviderTray(custom));
                LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(-2, -2);
                editParams.setMarginEnd(Theme.dpToPx(context, 12f));
                wrapper.addView(editButton, editParams);

                providerRows.addView(wrapper, new LinearLayout.LayoutParams(-1, -2));
            } else {
                providerRows.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
        }
        languageValue.setText(TranslatorConfig.displayLanguageName(config.targetLanguageSetting()));
        excludedValue.setText(formatExcludedSummary(config.excludedLanguages()));
    }

    private LinearLayout languageRow(Context context) {
        LinearLayout row = clickableValueRow(context);
        row.setOnClickListener(ignored -> showLanguageTray());
        languageValue = SettingsUi.titleText(context);
        row.addView(languageValue, new LinearLayout.LayoutParams(-1, -2));
        return row;
    }

    private LinearLayout excludedLanguagesRow(Context context) {
        LinearLayout row = clickableValueRow(context);
        row.setOnClickListener(ignored -> showExcludedLanguagesTray());
        excludedValue = SettingsUi.titleText(context);
        row.addView(excludedValue, new LinearLayout.LayoutParams(-1, -2));
        TextView hint = SettingsUi.summaryText(context);
        hint.setText(StringRef.str("piko_newx_translator_excluded_summary"));
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = Theme.dpToPx(context, 2f);
        row.addView(hint, hintParams);
        return row;
    }

    private static LinearLayout clickableValueRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setMinimumHeight(Theme.dpToPx(context, 56f));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 12f),
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 16f)
        );
        SettingsUi.applyRippleBackground(row);
        row.setClickable(true);
        row.setFocusable(true);
        return row;
    }

    private static String formatExcludedSummary(Set<String> excluded) {
        if (excluded == null || excluded.isEmpty()) {
            return StringRef.str("piko_newx_translator_excluded_none");
        }
        List<String> names = new ArrayList<>(excluded.size());
        for (String tag : excluded) {
            names.add(TranslatorConfig.displayLanguageName(tag));
        }
        return TextUtils.join(", ", names);
    }

    private void showLanguageTray() {
        Context context = requireContext();
        String current = config.targetLanguageSetting();
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);

        EditText search = languageSearchInput(context);
        body.addView(search, languageSearchParams(context));

        LinearLayout options = new LinearLayout(context);
        options.setOrientation(LinearLayout.VERTICAL);
        body.addView(options, new LinearLayout.LayoutParams(-1, -2));

        TextView emptyView = emptyLanguageView(context);
        body.addView(emptyView, new LinearLayout.LayoutParams(-1, -2));

        TrayView tray = new TrayView(context)
                .setTitle(StringRef.str("piko_newx_translator_section_target"))
                .setScrollableBodyView(body);

        boolean matchedPreset = false;
        List<String[]> choices = TranslatorConfig.targetLanguageChoices();
        for (String[] choice : choices) {
            if (choice[0].equalsIgnoreCase(current)) {
                matchedPreset = true;
                break;
            }
        }

        List<LanguageOptionItem> items = new ArrayList<>(choices.size() + 1);
        if (!matchedPreset && !TextUtils.isEmpty(current)) {
            String customLabel = TranslatorConfig.displayLanguageName(current);
            ChoiceRow customRow = SettingsUi.choiceRow(context, customLabel, true, false);
            customRow.setOnCheckedChangeListener(checked -> {
                if (checked) tray.dismiss();
            });
            options.addView(customRow, new LinearLayout.LayoutParams(-1, -2));
            items.add(new LanguageOptionItem(current, customLabel, customRow));
        }

        for (String[] choice : choices) {
            boolean selected = choice[0].equalsIgnoreCase(current);
            ChoiceRow row = SettingsUi.choiceRow(context, choice[1], selected, false);
            row.setOnCheckedChangeListener(checked -> {
                if (!checked) return;
                if (!choice[0].equalsIgnoreCase(config.targetLanguageSetting())) {
                    config.setTargetLanguage(choice[0]);
                }
                tray.dismiss();
                refresh();
            });
            options.addView(row, new LinearLayout.LayoutParams(-1, -2));
            items.add(new LanguageOptionItem(choice[0], choice[1], row));
        }

        attachLanguageSearchFilter(search, items, emptyView);

        ButtonView custom = SettingsUi.sheetButton(
                context,
                StringRef.str("piko_newx_translator_custom_language_action")
        );
        custom.setOnClickListener(ignored -> {
            tray.dismiss();
            showCustomLanguageDialog();
        });
        tray.addButton(custom);
        tray.show();
    }

    private void showExcludedLanguagesTray() {
        Context context = requireContext();
        Set<String> selected = new LinkedHashSet<>(config.excludedLanguages());
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);

        EditText search = languageSearchInput(context);
        body.addView(search, languageSearchParams(context));

        LinearLayout options = new LinearLayout(context);
        options.setOrientation(LinearLayout.VERTICAL);
        body.addView(options, new LinearLayout.LayoutParams(-1, -2));

        TextView emptyView = emptyLanguageView(context);
        body.addView(emptyView, new LinearLayout.LayoutParams(-1, -2));

        TrayView tray = new TrayView(context)
                .setTitle(StringRef.str("piko_newx_translator_excluded_title"))
                .setSubtitle(StringRef.str("piko_newx_translator_excluded_summary"))
                .setScrollableBodyView(body);

        List<LanguageOptionItem> items = new ArrayList<>();
        Set<String> listedTags = new LinkedHashSet<>();
        for (String[] choice : TranslatorConfig.selectableLanguages()) {
            String tag = choice[0];
            listedTags.add(tag.toLowerCase(java.util.Locale.ROOT));
            ChoiceRow row = SettingsUi.choiceRow(
                    context,
                    choice[1],
                    TranslatorConfig.isLanguageExcluded(tag, selected),
                    true
            );
            row.setOnCheckedChangeListener(checked -> {
                if (checked) {
                    selected.add(tag);
                } else {
                    selected.removeIf(item -> TranslatorConfig.sameTranslationLanguage(item, tag));
                }
            });
            options.addView(row, new LinearLayout.LayoutParams(-1, -2));
            items.add(new LanguageOptionItem(tag, choice[1], row));
        }

        for (String extra : new ArrayList<>(selected)) {
            if (listedTags.contains(extra.toLowerCase(java.util.Locale.ROOT))) continue;
            String label = TranslatorConfig.displayLanguageName(extra);
            ChoiceRow row = SettingsUi.choiceRow(context, label, true, true);
            row.setOnCheckedChangeListener(checked -> {
                if (checked) {
                    selected.add(extra);
                } else {
                    selected.remove(extra);
                }
            });
            options.addView(row, new LinearLayout.LayoutParams(-1, -2));
            items.add(new LanguageOptionItem(extra, label, row));
        }

        attachLanguageSearchFilter(search, items, emptyView);

        ButtonView save = SettingsUi.sheetButton(context, StringRef.str("piko_newx_translator_save"));
        save.setOnClickListener(ignored -> {
            config.setExcludedLanguages(selected);
            tray.dismiss();
            refresh();
        });
        tray.addButton(save);

        ButtonView clear = new ButtonView(
                context,
                ButtonView.ButtonStyle.TONAL,
                StringRef.str("piko_newx_translator_excluded_clear")
        );
        clear.setPill(true);
        clear.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        clear.setOnClickListener(ignored -> {
            config.setExcludedLanguages(Collections.emptyList());
            tray.dismiss();
            refresh();
        });
        tray.addButton(clear);
        tray.show();
    }

    private static EditText languageSearchInput(Context context) {
        EditText input = SettingsUi.textInput(
                context,
                StringRef.str("piko_newx_translator_language_search_hint"),
                InputType.TYPE_CLASS_TEXT
        );
        input.setSingleLine(true);
        return input;
    }

    private static LinearLayout.LayoutParams languageSearchParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        int side = Theme.dpToPx(context, 24f);
        params.setMargins(side, Theme.dpToPx(context, 8f), side, Theme.dpToPx(context, 8f));
        return params;
    }

    private static TextView emptyLanguageView(Context context) {
        TextView empty = SettingsUi.summaryText(context);
        empty.setText(StringRef.str("piko_newx_translator_language_no_matches"));
        int padH = Theme.dpToPx(context, 24f);
        int padV = Theme.dpToPx(context, 16f);
        empty.setPadding(padH, padV, padH, padV);
        empty.setVisibility(View.GONE);
        return empty;
    }

    private static void attachLanguageSearchFilter(
            EditText search,
            List<LanguageOptionItem> items,
            TextView emptyView
    ) {
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s == null ? "" : s.toString().trim().toLowerCase(java.util.Locale.ROOT);
                int visibleCount = 0;
                for (LanguageOptionItem item : items) {
                    boolean matches = query.isEmpty() || item.matches(query);
                    item.row.setVisibility(matches ? View.VISIBLE : View.GONE);
                    if (matches) visibleCount++;
                }
                emptyView.setVisibility(visibleCount == 0 ? View.VISIBLE : View.GONE);
            }
        });
    }

    private static final class LanguageOptionItem {
        final String tagLower;
        final String labelLower;
        final ChoiceRow row;

        LanguageOptionItem(String tag, String label, ChoiceRow row) {
            this.tagLower = tag == null ? "" : tag.toLowerCase(java.util.Locale.ROOT);
            this.labelLower = label == null ? "" : label.toLowerCase(java.util.Locale.ROOT);
            this.row = row;
        }

        boolean matches(String queryLower) {
            return labelLower.contains(queryLower)
                    || (!tagLower.isEmpty() && tagLower.contains(queryLower));
        }
    }

    private void showCustomLanguageDialog() {
        Context context = requireContext();
        LinearLayout form = new LinearLayout(context);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(
                Theme.dpToPx(context, 24f),
                Theme.dpToPx(context, 8f),
                Theme.dpToPx(context, 24f),
                0
        );

        EditText input = SettingsUi.textInput(
                context,
                StringRef.str("piko_newx_translator_custom_language_hint"),
                InputType.TYPE_CLASS_TEXT
        );
        input.setSingleLine(true);
        String current = config.targetLanguageSetting();
        if (!TextUtils.isEmpty(current)) {
            input.setText(current);
            input.setSelection(current.length());
        }
        form.addView(input, new LinearLayout.LayoutParams(-1, -2));

        TextView feedback = SettingsUi.summaryText(context);
        feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        feedback.setPadding(0, Theme.dpToPx(context, 8f), 0, 0);
        form.addView(feedback, new LinearLayout.LayoutParams(-1, -2));

        DialogView dialog = new DialogView(context)
                .setTitle(StringRef.str("piko_newx_translator_custom_language_title"))
                .setScrollableBodyView(form);
        dialog.getDialog().setCanceledOnTouchOutside(true);

        ButtonView cancel = SettingsUi.dialogButton(
                context,
                StringRef.str("piko_newx_settings_cancel")
        );
        cancel.setOnClickListener(ignored -> dialog.dismiss());

        ButtonView save = SettingsUi.dialogButton(
                context,
                StringRef.str("piko_newx_translator_save")
        );

        Runnable updateState = () -> {
            String raw = input.getText() == null ? "" : input.getText().toString().trim();
            if (raw.isEmpty()) {
                feedback.setVisibility(View.GONE);
                save.setEnabled(false);
                return;
            }
            String normalized = TranslatorConfig.normalizeLanguage(raw);
            if (normalized == null) {
                feedback.setText(StringRef.str("piko_newx_translator_custom_language_invalid"));
                feedback.setTextColor(Theme.error(context));
                feedback.setVisibility(View.VISIBLE);
                save.setEnabled(false);
            } else {
                feedback.setText(TranslatorConfig.displayLanguageName(normalized));
                feedback.setTextColor(Theme.secondaryText(context));
                feedback.setVisibility(View.VISIBLE);
                save.setEnabled(true);
            }
        };
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateState.run();
            }
        });
        updateState.run();

        save.setOnClickListener(ignored -> {
            String normalized = TranslatorConfig.normalizeLanguage(input.getText().toString());
            if (normalized == null) {
                feedback.setText(StringRef.str("piko_newx_translator_custom_language_invalid"));
                feedback.setTextColor(Theme.error(context));
                feedback.setVisibility(View.VISIBLE);
                return;
            }
            config.setTargetLanguage(normalized);
            dialog.dismiss();
            refresh();
        });

        dialog.addButton(cancel).addButton(save).show();
    }

    private void showProviderTray(@Nullable TranslatorConfig.CustomProvider editing) {
        Context context = requireContext();
        ProviderForm form = new ProviderForm(context, editing);
        TrayView tray = new TrayView(context)
                .setTitle(StringRef.str(editing == null
                        ? "piko_newx_translator_add_title"
                        : "piko_newx_translator_edit_title"))
                .setScrollableBodyView(form.body);

        ButtonView save = SettingsUi.sheetButton(context, StringRef.str("piko_newx_translator_save"));
        save.setOnClickListener(ignored -> {
            TranslatorConfig.CustomProvider draft = form.draft();
            try {
                TranslatorConfig.CustomProvider saved = config.saveCustom(
                        draft.id,
                        draft.type,
                        draft.name,
                        draft.url,
                        draft.model,
                        draft.apiKey,
                        draft.systemPrompt
                );
                if (editing == null) config.select(saved.id);
                tray.dismiss();
                refresh();
            } catch (IllegalArgumentException exception) {
                form.showStatus(context, errorMessage(exception), true);
            }
        });
        tray.addButton(save);

        ButtonView test = new ButtonView(
                context,
                ButtonView.ButtonStyle.TONAL,
                StringRef.str("piko_newx_translator_test")
        );
        test.setPill(true);
        test.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        test.setOnClickListener(ignored -> runTest(context, tray, form, test));
        tray.addButton(test);

        if (editing != null) {
            ButtonView delete = SettingsUi.dialogButton(
                    context,
                    StringRef.str("piko_newx_translator_delete")
            );
            delete.setTextColor(Theme.error(context));
            delete.setMinimumHeight(Theme.dpToPx(context, 48f));
            delete.setOnClickListener(ignored -> confirmDeleteProvider(context, editing, tray));
            tray.addButton(delete);
        }
        tray.show();
    }

    private void confirmDeleteProvider(
            Context context,
            TranslatorConfig.CustomProvider provider,
            TrayView parentTray
    ) {
        DialogView confirm = new DialogView(context)
                .setTitle(StringRef.str("piko_newx_translator_delete_title", provider.name))
                .setSubtitle(StringRef.str("piko_newx_translator_delete_message"));
        confirm.getDialog().setCanceledOnTouchOutside(true);

        ButtonView cancel = SettingsUi.dialogButton(context, StringRef.str("piko_newx_settings_cancel"));
        cancel.setOnClickListener(ignored -> confirm.dismiss());

        ButtonView delete = SettingsUi.dialogButton(context, StringRef.str("piko_newx_translator_delete"));
        delete.setTextColor(Theme.error(context));
        delete.setOnClickListener(ignored -> {
            config.removeCustom(provider.id);
            confirm.dismiss();
            parentTray.dismiss();
            refresh();
        });
        confirm.addButton(cancel).addButton(delete).show();
    }

    /** Validates and translates a fixed phrase with the draft settings off the UI thread. */
    private void runTest(Context context, TrayView tray, ProviderForm form, ButtonView testButton) {
        TranslatorConfig.CustomProvider rawDraft = form.draft();
        TranslatorConfig.CustomProvider validated;
        try {
            validated = TranslatorConfig.validateCustom(
                    rawDraft.id,
                    rawDraft.type,
                    rawDraft.name,
                    rawDraft.url,
                    rawDraft.model,
                    rawDraft.apiKey,
                    rawDraft.systemPrompt
            );
        } catch (IllegalArgumentException exception) {
            form.showStatus(context, errorMessage(exception), true);
            return;
        }

        testButton.setEnabled(false);
        testButton.setText(StringRef.str("piko_newx_translator_testing"));
        form.clearStatus();

        Utils.runOnBackgroundThread(() -> {
            try {
                TranslationResult result = TranslatorConfig.providerFor(validated)
                        .translateText("Hola mundo", null, "en");
                Utils.runOnMainThread(() -> {
                    if (!isAdded() || !tray.isShowing()) return;
                    testButton.setEnabled(true);
                    testButton.setText(StringRef.str("piko_newx_translator_test"));
                    form.showStatus(
                            context,
                            StringRef.str("piko_newx_translator_test_ok", result.text),
                            false
                    );
                });
            } catch (Exception exception) {
                Utils.runOnMainThread(() -> {
                    if (!isAdded() || !tray.isShowing()) return;
                    testButton.setEnabled(true);
                    testButton.setText(StringRef.str("piko_newx_translator_test"));
                    form.showStatus(
                            context,
                            StringRef.str("piko_newx_translator_test_failed", errorMessage(exception)),
                            true
                    );
                });
            }
        });
    }

    @Nullable
    private static String missingApiKeyWarning(@Nullable TranslatorConfig.CustomProvider custom) {
        if (custom == null || !TextUtils.isEmpty(custom.apiKey)) return null;
        if (custom.type == TranslatorConfig.CustomType.DEEPL) {
            return StringRef.str("piko_newx_translator_missing_api_key");
        }
        if (TranslatorConfig.usesLlmFields(custom.type) && !TranslatorConfig.isLocalUrl(custom.url)) {
            return StringRef.str("piko_newx_translator_missing_api_key");
        }
        return null;
    }

    /** Provider name with its summary and optional warning on smaller secondary lines. */
    private static CharSequence rowTitle(
            Context context,
            String name,
            @Nullable String summary,
            @Nullable String warning
    ) {
        if (TextUtils.isEmpty(summary) && TextUtils.isEmpty(warning)) return name;
        SpannableStringBuilder title = new SpannableStringBuilder(name);
        if (!TextUtils.isEmpty(summary)) {
            title.append("\n");
            int start = title.length();
            title.append(summary);
            title.setSpan(new RelativeSizeSpan(0.875f), start, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            title.setSpan(
                    new ForegroundColorSpan(Theme.secondaryText(context)),
                    start,
                    title.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }
        if (!TextUtils.isEmpty(warning)) {
            title.append("\n");
            int start = title.length();
            title.append(warning);
            title.setSpan(new RelativeSizeSpan(0.875f), start, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            title.setSpan(
                    new ForegroundColorSpan(Theme.error(context)),
                    start,
                    title.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }
        return title;
    }

    @Nullable
    private static String summaryFor(String id, @Nullable TranslatorConfig.CustomProvider custom) {
        if (custom != null) return customSummary(custom);
        if (TranslatorConfig.GOOGLE_ID.equals(id)) {
            return StringRef.str("piko_newx_translator_google_summary");
        }
        if (TranslatorConfig.BING_ID.equals(id)) {
            return StringRef.str("piko_newx_translator_bing_summary");
        }
        if (TranslatorConfig.LINGVA_ID.equals(id)) {
            return StringRef.str("piko_newx_translator_lingva_summary");
        }
        if (TranslatorConfig.FXTWITTER_ID.equals(id)) {
            return StringRef.str("piko_newx_translator_fxtwitter_summary");
        }
        return null;
    }

    private static String customSummary(TranslatorConfig.CustomProvider custom) {
        StringBuilder summary = new StringBuilder(custom.type.label);
        if (!TextUtils.isEmpty(custom.url)) summary.append(" · ").append(custom.url);
        if (!TextUtils.isEmpty(custom.model)) summary.append(" · ").append(custom.model);
        return summary.toString();
    }

    private static String errorMessage(Exception exception) {
        return TextUtils.isEmpty(exception.getMessage())
                ? exception.getClass().getSimpleName()
                : exception.getMessage();
    }

    private static LinearLayout.LayoutParams fieldParams(Context context) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = Theme.dpToPx(context, 12f);
        return params;
    }

    private Context requireContext() {
        Context context = getActivity();
        if (context == null) throw new IllegalStateException("Translator activity is missing");
        return context;
    }

    private static FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(-1, -1);
    }

    /** Body of the add/edit tray: type selector, quick presets, fields, API key toggle, and custom prompt. */
    private static final class ProviderForm {
        private static final String OPENAI_URL = "https://api.openai.com/v1";
        private static final String ANTHROPIC_URL = AnthropicProvider.DEFAULT_URL;
        private static final String GEMINI_URL = GeminiProvider.DEFAULT_URL;
        private static final String DEEPLX_URL = DeepLxProvider.DEFAULT_URL;
        private static final String LIBRETRANSLATE_URL = "https://libretranslate.com";
        private static final String LINGVA_URL = LingvaProvider.DEFAULT_URL;

        final LinearLayout body;
        @Nullable private final String id;
        private final Map<TranslatorConfig.CustomType, ChoiceRow> typeRows =
                new EnumMap<>(TranslatorConfig.CustomType.class);
        private final HorizontalScrollView presetsBar;
        private final LinearLayout presetChips;
        private final EditText name;
        private final EditText url;
        private final TextView urlHint;
        private final EditText model;
        private final EditText apiKey;
        private final EditText systemPrompt;
        private final TextView systemPromptHint;
        private final TextView status;
        private TranslatorConfig.CustomType type;
        private boolean apiKeyVisible;

        ProviderForm(Context context, @Nullable TranslatorConfig.CustomProvider editing) {
            id = editing == null ? null : editing.id;
            type = editing == null ? TranslatorConfig.CustomType.OPENAI : editing.type;

            body = new LinearLayout(context);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(
                    Theme.dpToPx(context, 24f),
                    Theme.dpToPx(context, 8f),
                    Theme.dpToPx(context, 24f),
                    0
            );

            for (TranslatorConfig.CustomType option : TranslatorConfig.CustomType.values()) {
                ChoiceRow row = SettingsUi.choiceRow(context, option.label, false, false);
                row.setOnCheckedChangeListener(checked -> select(option));
                typeRows.put(option, row);
                body.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }

            presetsBar = new HorizontalScrollView(context);
            presetsBar.setHorizontalScrollBarEnabled(false);
            presetChips = new LinearLayout(context);
            presetChips.setOrientation(LinearLayout.HORIZONTAL);
            presetsBar.addView(presetChips, new FrameLayout.LayoutParams(-2, -2));
            body.addView(presetsBar, fieldParams(context));

            name = SettingsUi.textInput(
                    context,
                    StringRef.str("piko_newx_translator_field_name"),
                    InputType.TYPE_CLASS_TEXT
            );
            name.setText(editing == null ? "" : editing.name);
            body.addView(name, fieldParams(context));

            url = SettingsUi.textInput(
                    context,
                    StringRef.str("piko_newx_translator_field_url"),
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI
            );
            url.setText(editing == null ? "" : editing.url);
            body.addView(url, fieldParams(context));

            urlHint = SettingsUi.summaryText(context);
            body.addView(urlHint, fieldParams(context));

            model = SettingsUi.textInput(
                    context,
                    StringRef.str("piko_newx_translator_field_model"),
                    InputType.TYPE_CLASS_TEXT
            );
            model.setText(editing == null ? "" : editing.model);
            body.addView(model, fieldParams(context));

            apiKey = SettingsUi.textInput(
                    context,
                    StringRef.str("piko_newx_translator_field_api_key"),
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
            );
            apiKey.setTypeface(Typeface.DEFAULT);
            apiKey.setText(editing == null ? "" : editing.apiKey);

            ButtonView toggleKey = SettingsUi.dialogButton(
                    context,
                    StringRef.str("piko_newx_translator_api_key_show")
            );
            toggleKey.setMinimumHeight(Theme.dpToPx(context, 48f));
            toggleKey.setOnClickListener(ignored -> {
                apiKeyVisible = !apiKeyVisible;
                int selection = apiKey.getSelectionEnd();
                apiKey.setInputType(InputType.TYPE_CLASS_TEXT | (apiKeyVisible
                        ? InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        : InputType.TYPE_TEXT_VARIATION_PASSWORD));
                apiKey.setTypeface(Typeface.DEFAULT);
                if (selection >= 0) apiKey.setSelection(Math.min(selection, apiKey.getText().length()));
                toggleKey.setText(StringRef.str(apiKeyVisible
                        ? "piko_newx_translator_api_key_hide"
                        : "piko_newx_translator_api_key_show"));
            });

            LinearLayout keyRow = new LinearLayout(context);
            keyRow.setOrientation(LinearLayout.HORIZONTAL);
            keyRow.setGravity(Gravity.CENTER_VERTICAL);
            keyRow.addView(apiKey, new LinearLayout.LayoutParams(0, -2, 1f));
            LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(-2, -2);
            toggleParams.setMarginStart(Theme.dpToPx(context, 8f));
            keyRow.addView(toggleKey, toggleParams);
            body.addView(keyRow, fieldParams(context));

            systemPrompt = SettingsUi.textInput(
                    context,
                    StringRef.str("piko_newx_translator_field_system_prompt"),
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
            );
            systemPrompt.setMinLines(2);
            systemPrompt.setMaxLines(4);
            systemPrompt.setText(editing == null ? "" : editing.systemPrompt);
            body.addView(systemPrompt, fieldParams(context));

            systemPromptHint = SettingsUi.summaryText(context);
            systemPromptHint.setText(StringRef.str("piko_newx_translator_system_prompt_hint"));
            LinearLayout.LayoutParams promptHintParams = new LinearLayout.LayoutParams(-1, -2);
            promptHintParams.topMargin = Theme.dpToPx(context, 4f);
            body.addView(systemPromptHint, promptHintParams);

            status = SettingsUi.summaryText(context);
            status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            status.setVisibility(View.GONE);
            body.addView(status, fieldParams(context));

            applyType();
        }

        private void populatePresets(Context context, String[][] presets) {
            presetChips.removeAllViews();
            int gap = Theme.dpToPx(context, 8f);
            for (int index = 0; index < presets.length; index++) {
                String[] preset = presets[index];
                ButtonView chip = new ButtonView(context, ButtonView.ButtonStyle.TONAL, preset[0]);
                chip.setPill(true);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                chip.setOnClickListener(ignored -> {
                    name.setText(preset[1]);
                    url.setText(preset[2]);
                    model.setText(preset[3]);
                });
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
                if (index > 0) params.setMarginStart(gap);
                presetChips.addView(chip, params);
            }
        }

        void showStatus(Context context, CharSequence message, boolean isError) {
            status.setText(message);
            status.setTextColor(isError ? Theme.error(context) : Theme.primaryAccent(context));
            status.setVisibility(View.VISIBLE);
        }

        void clearStatus() {
            status.setText("");
            status.setVisibility(View.GONE);
        }

        /** Builds the save/test input. Fields the selected type does not use are blanked. */
        TranslatorConfig.CustomProvider draft() {
            boolean usesLlm = TranslatorConfig.usesLlmFields(type);
            return new TranslatorConfig.CustomProvider(
                    id,
                    type,
                    name.getText().toString(),
                    type == TranslatorConfig.CustomType.DEEPL ? "" : url.getText().toString(),
                    usesLlm ? model.getText().toString() : "",
                    apiKey.getText().toString(),
                    usesLlm ? systemPrompt.getText().toString() : ""
            );
        }

        private void select(TranslatorConfig.CustomType option) {
            type = option;
            applyType();
        }

        private void applyType() {
            for (Map.Entry<TranslatorConfig.CustomType, ChoiceRow> entry : typeRows.entrySet()) {
                entry.getValue().setChecked(entry.getKey() == type);
            }

            boolean usesLlm = TranslatorConfig.usesLlmFields(type);
            String[][] presets = presetsFor(type);
            if (presets != null) {
                populatePresets(presetChips.getContext(), presets);
                presetsBar.setVisibility(View.VISIBLE);
            } else {
                presetsBar.setVisibility(View.GONE);
            }

            // Replace an empty URL or an untouched default from any type; keep a user-edited URL.
            String defaultUrl = defaultUrl(type);
            String currentUrl = url.getText().toString();
            if (defaultUrl != null && isDefaultUrl(currentUrl)) {
                url.setText(defaultUrl);
            }
            url.setVisibility(type == TranslatorConfig.CustomType.DEEPL ? View.GONE : View.VISIBLE);

            CharSequence hint = hint(type);
            urlHint.setVisibility(hint == null ? View.GONE : View.VISIBLE);
            if (hint != null) urlHint.setText(hint);

            model.setVisibility(usesLlm ? View.VISIBLE : View.GONE);
            systemPrompt.setVisibility(usesLlm ? View.VISIBLE : View.GONE);
            systemPromptHint.setVisibility(usesLlm ? View.VISIBLE : View.GONE);
            boolean requiresKey = type == TranslatorConfig.CustomType.DEEPL
                    || type == TranslatorConfig.CustomType.ANTHROPIC
                    || type == TranslatorConfig.CustomType.GEMINI;
            apiKey.setHint(StringRef.str(requiresKey
                    ? "piko_newx_translator_field_api_key"
                    : "piko_newx_translator_field_api_key_optional"));
        }

        private static boolean isDefaultUrl(String candidate) {
            return candidate.isEmpty()
                    || candidate.equals(OPENAI_URL)
                    || candidate.equals(ANTHROPIC_URL)
                    || candidate.equals(GEMINI_URL)
                    || candidate.equals(DEEPLX_URL)
                    || candidate.equals(LIBRETRANSLATE_URL)
                    || candidate.equals(LINGVA_URL);
        }

        @Nullable
        private static String[][] presetsFor(TranslatorConfig.CustomType type) {
            return switch (type) {
                case OPENAI -> OPENAI_PRESETS;
                case ANTHROPIC -> ANTHROPIC_PRESETS;
                case GEMINI -> GEMINI_PRESETS;
                case DEEPL, DEEPLX, LIBRETRANSLATE, LINGVA -> null;
            };
        }

        @Nullable
        private static String defaultUrl(TranslatorConfig.CustomType type) {
            return switch (type) {
                case OPENAI -> OPENAI_URL;
                case ANTHROPIC -> ANTHROPIC_URL;
                case GEMINI -> GEMINI_URL;
                case DEEPL -> null;
                case DEEPLX -> DEEPLX_URL;
                case LIBRETRANSLATE -> LIBRETRANSLATE_URL;
                case LINGVA -> LINGVA_URL;
            };
        }

        @Nullable
        private static CharSequence hint(TranslatorConfig.CustomType type) {
            return switch (type) {
                case OPENAI -> StringRef.str("piko_newx_translator_openai_hint");
                case ANTHROPIC -> StringRef.str("piko_newx_translator_anthropic_hint");
                case GEMINI -> StringRef.str("piko_newx_translator_gemini_hint");
                case DEEPL -> StringRef.str("piko_newx_translator_deepl_hint");
                case DEEPLX -> StringRef.str("piko_newx_translator_deeplx_hint");
                case LIBRETRANSLATE -> null;
                case LINGVA -> StringRef.str("piko_newx_translator_lingva_hint");
            };
        }
    }
}
