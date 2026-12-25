package dev.arch.gboardairewrite;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

/**
 * Material You (M3 Expressive) standalone settings hub for One-Tap AI Rewrite.
 * Launchable from GboardWu Patches, Rambler Enhancements, Voice Typing settings, or long-pressing ✨.
 */
public final class AiRewriteSettingsActivity extends Activity {
    public static final String ACTION_OPEN_SETTINGS = "dev.arch.gboardairewrite.OPEN_SETTINGS";

    private LinearLayout contentContainer;
    private AiRewriteTheme.Palette palette;

    static void launchFrom(Context context) {
        if (context == null) {
            return;
        }
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), AiRewriteSettingsActivity.class.getName());
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AiRewriteTheme.TopBarScaffold scaffold = AiRewriteTheme.createEdgeToEdgeScaffold(
                this,
                "One-Tap AI Rewrite",
                "Native Google AI Rewrite & Custom Prompt",
                this::finish);
        contentContainer = scaffold.contentContainer;
        setContentView(scaffold.root);
        renderContent();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderContent();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item != null && item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void renderContent() {
        if (contentContainer == null) {
            return;
        }
        palette = AiRewriteTheme.palette(this);
        contentContainer.removeAllViews();

        boolean buttonEnabled = PromptConfigStore.isButtonEnabled(this);
        boolean hapticEnabled = PromptConfigStore.isHapticFeedbackEnabled(this);
        String backend = PromptConfigStore.readRewriteBackend(this);
        int ttsSpeedPercent = PromptConfigStore.readTtsSpeedPercent(this);
        PromptConfigStore.ActivePrompt active = PromptConfigStore.resolveActivePrompt(this);
        List<PromptConfigStore.RamblerPrompt> ramblerPrompts =
                PromptConfigStore.readRamblerSavedPrompts(this);
        String style = PromptConfigStore.readRewriteStyle(this);
        boolean quickPresetsEnabled = PromptConfigStore.isQuickPresetsEnabled(this);
        boolean presetAutoSend = PromptConfigStore.isPresetAutoSendEnabled(this);
        String translateLang = PromptConfigStore.readTranslateLanguage(this);
        String autoSendMode = PromptConfigStore.readAutoSendMode(this);
        int autoSendDelayMs = PromptConfigStore.readAutoSendDelayMs(this);
        boolean autoSendOn = !PromptConfigStore.AUTO_SEND_OFF.equals(autoSendMode);

        // 1. Button & Feedback Switches
        addSwitchCard(
                AiRewriteTheme.IconType.SPARKLES,
                "Show ✨ AI Rewrite button",
                buttonEnabled
                        ? "Visible beside Gboard's microphone icon in all languages"
                        : "Hidden from keyboard header bar",
                buttonEnabled,
                AiRewriteTheme.CardPosition.TOP,
                checked -> {
                    PromptConfigStore.setButtonEnabled(this, checked);
                    OneTapRewriteButtonController.refreshVisibility();
                    renderContent();
                });
        addSwitchCard(
                AiRewriteTheme.IconType.SETTINGS,
                "Haptic vibration on tap",
                hapticEnabled
                        ? "Tactile feedback when tapping ✨, Cancel, or Undo"
                        : "Silent tap with no vibration",
                hapticEnabled,
                AiRewriteTheme.CardPosition.BOTTOM,
                checked -> {
                    PromptConfigStore.setHapticFeedbackEnabled(this, checked);
                    renderContent();
                });

        // 2. Active Prompt Summary Hero Card
        contentContainer.addView(AiRewriteTheme.sectionHeader(this, palette, "Active Prompt"));
        addInfoHeroCard(active, backend);

        // 3. Rewrite Engine & TTS Speed / Cache
        contentContainer.addView(AiRewriteTheme.sectionHeader(this, palette, "AI Rewrite Engine"));
        boolean ramblerSelected = PromptConfigStore.BACKEND_RAMBLER_TTS.equals(backend);
        addSelectableRow(
                AiRewriteTheme.IconType.SPARKLES,
                "★ Rambler Gemini v3 (Recommended)",
                "Uses Gboard's full Gemini voice-edit backend via offline TTS audio + your custom instruction (best for tone, British style, translation & length)",
                ramblerSelected,
                AiRewriteTheme.CardPosition.TOP,
                () -> {
                    PromptConfigStore.writeRewriteBackend(
                            this, PromptConfigStore.BACKEND_RAMBLER_TTS);
                    RamblerTtsAudioSynthesizer.prewarmActiveAndPresetsAsync(this);
                    renderContent();
                });
        addSelectableRow(
                AiRewriteTheme.IconType.PROMPT,
                "Google Writing Tools (Fast)",
                "Uses lightweight stylization API directly (faster, but limited support for freeform custom instructions)",
                !ramblerSelected,
                AiRewriteTheme.CardPosition.BOTTOM,
                () -> {
                    PromptConfigStore.writeRewriteBackend(
                            this, PromptConfigStore.BACKEND_WRITING_TOOLS);
                    renderContent();
                });
        addTtsSpeedAndCacheCard(ttsSpeedPercent);

        // 4. Prompt Source & Synced Rambler Prompts
        contentContainer.addView(AiRewriteTheme.sectionHeader(
                this,
                palette,
                ramblerPrompts.isEmpty()
                        ? "Prompt Selection"
                        : "Prompt Selection (" + ramblerPrompts.size() + " synced from Rambler)"));

        int totalPromptCards = 2 + ramblerPrompts.size();
        int idx = 0;

        boolean autoBritishSelected =
                PromptConfigStore.MODE_AUTO_BRITISH.equals(active.mode);
        addPromptChoiceCard(
                "Auto: British English",
                "Uses your British/UK saved Rambler prompt automatically if found, else built-in natural UK rephrase",
                autoBritishSelected,
                positionFor(idx++, totalPromptCards),
                () -> {
                    PromptConfigStore.setAutoBritishMode(this);
                    RamblerTtsAudioSynthesizer.prewarmAsync(
                            this, PromptConfigStore.resolveActivePrompt(this).instruction);
                    renderContent();
                });

        for (PromptConfigStore.RamblerPrompt rp : ramblerPrompts) {
            boolean selected = PromptConfigStore.MODE_RAMBLER_ID.equals(active.mode)
                    && rp.id.equals(active.selectedRamblerId);
            String title = rp.label.isEmpty() ? "Rambler Saved Prompt" : rp.label;
            addPromptChoiceCard(
                    "★ " + title,
                    rp.instruction,
                    selected,
                    positionFor(idx++, totalPromptCards),
                    () -> {
                        PromptConfigStore.setRamblerPromptMode(this, rp.id);
                        RamblerTtsAudioSynthesizer.prewarmAsync(this, rp.instruction);
                        renderContent();
                    });
        }

        boolean customSelected = PromptConfigStore.MODE_CUSTOM.equals(active.mode);
        String customDraft = PromptConfigStore.readCustomPromptDraft(this);
        addPromptChoiceCard(
                "Custom Prompt (tap to edit)",
                customDraft,
                customSelected,
                positionFor(idx, totalPromptCards),
                this::showCustomPromptDialog);

        // 4. Rewrite Style / Strength
        contentContainer.addView(AiRewriteTheme.sectionHeader(this, palette, "Rewrite Strength"));
        addStyleSelectorCard(style);

        // 4b. Quick Menu & Translate Customization
        contentContainer.addView(AiRewriteTheme.sectionHeader(
                this, palette, "Long-Press Menu & Quick Translate"));
        addSwitchCard(
                AiRewriteTheme.IconType.STYLE,
                "Show Quick Style preset grid",
                quickPresetsEnabled
                        ? "Shows Formal, Casual, Shorter, Longer, Emojify & Translate chips on long-press"
                        : "Hidden — long-press shows only toggles and saved prompts",
                quickPresetsEnabled,
                AiRewriteTheme.CardPosition.TOP,
                checked -> {
                    PromptConfigStore.setQuickPresetsEnabled(this, checked);
                    renderContent();
                });
        addSwitchCard(
                AiRewriteTheme.IconType.SEND,
                "Auto-send after Quick Style tap",
                presetAutoSend
                        ? "Quick Style presets follow your global Auto-Send & safety countdown settings"
                        : "Quick Style presets replace text only without auto-sending",
                presetAutoSend,
                AiRewriteTheme.CardPosition.BOTTOM,
                checked -> {
                    PromptConfigStore.setPresetAutoSendEnabled(this, checked);
                    renderContent();
                });
        addTranslateLanguageCard(translateLang);

        // 5. After Rewrite (Auto-Send / Hit Enter)
        contentContainer.addView(AiRewriteTheme.sectionHeader(
                this, palette, "After Rewrite (Auto-Send / Enter)"));
        addSwitchCard(
                AiRewriteTheme.IconType.SEND,
                "Auto-send after rewriting",
                autoSendOn
                        ? PromptConfigStore.autoSendLabel(autoSendMode)
                        : "Off — replace text only and wait for you to send",
                autoSendOn,
                AiRewriteTheme.CardPosition.TOP,
                checked -> {
                    if (checked) {
                        String preferred = PromptConfigStore.readPreferredActiveAutoSendMode(this);
                        PromptConfigStore.writeAutoSendMode(this, preferred);
                    } else {
                        PromptConfigStore.writeAutoSendMode(this, PromptConfigStore.AUTO_SEND_OFF);
                    }
                    renderContent();
                });

        addSendModeOptionCard(
                "Smart Send (Recommended)",
                "Triggers IME Send action (Signal, WhatsApp, Instagram) and falls back to Enter if needed",
                PromptConfigStore.AUTO_SEND_SMART.equals(autoSendMode),
                AiRewriteTheme.CardPosition.MIDDLE,
                () -> {
                    PromptConfigStore.writeAutoSendMode(this, PromptConfigStore.AUTO_SEND_SMART);
                    renderContent();
                });

        addSendModeOptionCard(
                "IME Send Action only",
                "Only triggers EditorInfo IME_ACTION_SEND (never sends raw Enter key)",
                PromptConfigStore.AUTO_SEND_IME_ACTION.equals(autoSendMode),
                AiRewriteTheme.CardPosition.MIDDLE,
                () -> {
                    PromptConfigStore.writeAutoSendMode(this, PromptConfigStore.AUTO_SEND_IME_ACTION);
                    renderContent();
                });

        addSendModeOptionCard(
                "Always hit Enter key",
                "Dispatches hardware-style KEYCODE_ENTER after replacing text",
                PromptConfigStore.AUTO_SEND_ENTER.equals(autoSendMode),
                AiRewriteTheme.CardPosition.BOTTOM,
                () -> {
                    PromptConfigStore.writeAutoSendMode(this, PromptConfigStore.AUTO_SEND_ENTER);
                    renderContent();
                });

        // 6. Auto-Send Safety Countdown Delay
        contentContainer.addView(AiRewriteTheme.sectionHeader(
                this, palette, "Auto-Send Safety Delay"));
        addAutoSendDelayCard(autoSendDelayMs);
    }

    private void addInfoHeroCard(PromptConfigStore.ActivePrompt active, String backend) {
        int dp14 = AiRewriteTheme.dp(this, 14);
        int dp16 = AiRewriteTheme.dp(this, 16);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp16, dp14, dp16, dp14);
        card.setBackground(AiRewriteTheme.groupedCardBackground(
                this, palette, AiRewriteTheme.CardPosition.SINGLE, false));

        TextView badge = new TextView(this);
        badge.setText(active.label);
        badge.setTextColor(palette.onAccentContainer);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badge.setPadding(AiRewriteTheme.dp(this, 10), AiRewriteTheme.dp(this, 4),
                AiRewriteTheme.dp(this, 10), AiRewriteTheme.dp(this, 4));
        badge.setBackground(AiRewriteTheme.pillBackground(
                this, palette.accentContainer, Color.TRANSPARENT, palette.pressed, 12));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.bottomMargin = AiRewriteTheme.dp(this, 8);
        card.addView(badge, badgeLp);

        TextView instrView = new TextView(this);
        instrView.setText(active.instruction);
        instrView.setTextColor(palette.primary);
        instrView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        card.addView(instrView);

        String sourceDesc = switch (active.source) {
            case "rambler_selected" -> "Source: Selected Rambler Saved Prompt";
            case "rambler_auto_british" -> "Source: Auto-matched from Rambler Saved Prompts";
            case "custom", "custom_fallback" -> "Source: Custom standalone prompt";
            default -> "Source: Built-in British English prompt (add a 'British' prompt in Rambler AI Write to sync automatically)";
        };
        TextView srcView = new TextView(this);
        srcView.setText("Engine: " + PromptConfigStore.backendLabel(backend)
                + "\n" + sourceDesc
                + "\nLast run: " + NativeRewriteBridge.readLastRunSummary());
        srcView.setTextColor(palette.secondary);
        srcView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams srcLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srcLp.topMargin = AiRewriteTheme.dp(this, 6);
        card.addView(srcView, srcLp);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        contentContainer.addView(card, cardLp);
    }

    private interface BoolConsumer {
        void onChanged(boolean value);
    }

    private void addSwitchCard(
            AiRewriteTheme.IconType iconType,
            String title,
            String summary,
            boolean initialValue,
            AiRewriteTheme.CardPosition pos,
            BoolConsumer onToggle) {
        int dp16 = AiRewriteTheme.dp(this, 16);
        int dp40 = AiRewriteTheme.dp(this, 40);
        int dp20 = AiRewriteTheme.dp(this, 20);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setMinimumHeight(AiRewriteTheme.dp(this, 68));
        card.setPadding(dp16, AiRewriteTheme.dp(this, 14), dp16, AiRewriteTheme.dp(this, 14));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(AiRewriteTheme.groupedCardBackground(this, palette, pos, false));

        FrameLayout badge = new FrameLayout(this);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(palette.accentContainer);
        badge.setBackground(circle);
        badge.addView(
                new AiRewriteTheme.VectorIconView(this, iconType, palette.onAccentContainer),
                new FrameLayout.LayoutParams(dp20, dp20, Gravity.CENTER));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(dp40, dp40);
        badgeLp.rightMargin = AiRewriteTheme.dp(this, 14);
        card.addView(badge, badgeLp);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(palette.primary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(titleView);

        TextView sumView = new TextView(this);
        sumView.setText(summary);
        sumView.setTextColor(palette.secondary);
        sumView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams sumLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sumLp.topMargin = AiRewriteTheme.dp(this, 2);
        textCol.addView(sumView, sumLp);

        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        colLp.rightMargin = AiRewriteTheme.dp(this, 12);
        card.addView(textCol, colLp);

        AiRewriteTheme.PillSwitch toggle = new AiRewriteTheme.PillSwitch(this, palette, initialValue);
        card.addView(toggle);

        card.setOnClickListener(v -> {
            boolean next = !toggle.isChecked();
            toggle.setChecked(next);
            onToggle.onChanged(next);
        });

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (pos == AiRewriteTheme.CardPosition.TOP || pos == AiRewriteTheme.CardPosition.MIDDLE) {
            cardLp.bottomMargin = AiRewriteTheme.dp(this, 3);
        }
        contentContainer.addView(card, cardLp);
    }

    private void addPromptChoiceCard(
            String title,
            String subtitle,
            boolean selected,
            AiRewriteTheme.CardPosition pos,
            Runnable onClick) {
        addSelectableRow(
                AiRewriteTheme.IconType.PROMPT, title, subtitle, selected, pos, onClick);
    }

    private void addSendModeOptionCard(
            String title,
            String subtitle,
            boolean selected,
            AiRewriteTheme.CardPosition pos,
            Runnable onClick) {
        addSelectableRow(
                AiRewriteTheme.IconType.SEND, title, subtitle, selected, pos, onClick);
    }

    private void addSelectableRow(
            AiRewriteTheme.IconType iconType,
            String title,
            String subtitle,
            boolean selected,
            AiRewriteTheme.CardPosition pos,
            Runnable onClick) {
        int dp16 = AiRewriteTheme.dp(this, 16);
        int dp12 = AiRewriteTheme.dp(this, 12);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp16, dp12, dp16, dp12);
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(AiRewriteTheme.groupedCardBackground(this, palette, pos, selected));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(selected ? palette.onAccentContainer : palette.primary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        titleView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        textCol.addView(titleView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(this);
            subView.setText(subtitle);
            subView.setTextColor(selected ? palette.onAccentContainer : palette.secondary);
            subView.setAlpha(selected ? 0.85f : 1.0f);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            subView.setMaxLines(3);
            subView.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = AiRewriteTheme.dp(this, 2);
            textCol.addView(subView, subLp);
        }

        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        colLp.rightMargin = AiRewriteTheme.dp(this, 10);
        card.addView(textCol, colLp);

        AiRewriteTheme.VectorIconView endIcon = new AiRewriteTheme.VectorIconView(
                this,
                selected ? AiRewriteTheme.IconType.CHECK : iconType,
                selected ? palette.accent : palette.secondary);
        card.addView(endIcon, new LinearLayout.LayoutParams(
                AiRewriteTheme.dp(this, 20), AiRewriteTheme.dp(this, 20)));

        card.setOnClickListener(v -> onClick.run());

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (pos == AiRewriteTheme.CardPosition.TOP || pos == AiRewriteTheme.CardPosition.MIDDLE) {
            cardLp.bottomMargin = AiRewriteTheme.dp(this, 3);
        }
        contentContainer.addView(card, cardLp);
    }

    private void addStyleSelectorCard(String activeStyle) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int dp16 = AiRewriteTheme.dp(this, 16);
        int dp12 = AiRewriteTheme.dp(this, 12);
        card.setPadding(dp16, dp12, dp16, dp12);
        card.setBackground(AiRewriteTheme.groupedCardBackground(
                this, palette, AiRewriteTheme.CardPosition.SINGLE, false));

        TextView desc = new TextView(this);
        desc.setText("Controls how strongly Google's AI Rewrite rewords vs lightly fixes grammar.");
        desc.setTextColor(palette.secondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.bottomMargin = AiRewriteTheme.dp(this, 10);
        card.addView(desc, descLp);

        LinearLayout pillRow = new LinearLayout(this);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] styles = {
                PromptConfigStore.STYLE_REPHRASE,
                PromptConfigStore.STYLE_BALANCED,
                PromptConfigStore.STYLE_LIGHT
        };
        String[] labels = {"Full Rephrase", "Balanced", "Light Polish"};
        for (int i = 0; i < styles.length; i++) {
            final String sVal = styles[i];
            boolean selected = sVal.equals(activeStyle);
            TextView pill = new TextView(this);
            pill.setText(labels[i]);
            pill.setGravity(Gravity.CENTER);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            pill.setTextColor(selected
                    ? AiRewriteTheme.contrastOnAccent(palette.accent, palette.isDark)
                    : palette.primary);
            pill.setPadding(AiRewriteTheme.dp(this, 6), AiRewriteTheme.dp(this, 10),
                    AiRewriteTheme.dp(this, 6), AiRewriteTheme.dp(this, 10));
            pill.setBackground(AiRewriteTheme.pillBackground(
                    this,
                    selected ? palette.accent : palette.surfaceAlt,
                    selected ? Color.TRANSPARENT : palette.stroke,
                    palette.pressed,
                    16));
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setOnClickListener(v -> {
                PromptConfigStore.writeRewriteStyle(this, sVal);
                renderContent();
            });
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            if (i < styles.length - 1) {
                pLp.rightMargin = AiRewriteTheme.dp(this, 8);
            }
            pillRow.addView(pill, pLp);
        }
        card.addView(pillRow);
        contentContainer.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addTranslateLanguageCard(String activeLang) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int dp16 = AiRewriteTheme.dp(this, 16);
        int dp12 = AiRewriteTheme.dp(this, 12);
        card.setPadding(dp16, dp12, dp16, dp12);
        card.setBackground(AiRewriteTheme.groupedCardBackground(
                this, palette, AiRewriteTheme.CardPosition.SINGLE, false));

        TextView desc = new TextView(this);
        desc.setText("Target language for the long-press Translate preset (pre-cached automatically for fast Rambler TTS).");
        desc.setTextColor(palette.secondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.bottomMargin = AiRewriteTheme.dp(this, 10);
        card.addView(desc, descLp);

        String[] builtIns = PromptConfigStore.TRANSLATE_LANGUAGES;
        boolean matchesBuiltIn = false;
        for (String l : builtIns) {
            if (l.equalsIgnoreCase(activeLang)) {
                matchesBuiltIn = true;
                break;
            }
        }
        String customPillLabel = matchesBuiltIn ? "Custom…" : "Custom (" + activeLang + ")";
        String[] labels = new String[builtIns.length + 1];
        System.arraycopy(builtIns, 0, labels, 0, builtIns.length);
        labels[builtIns.length] = customPillLabel;

        final int cols = 3;
        for (int r = 0; r < labels.length; r += cols) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < cols; c++) {
                int idx = r + c;
                if (idx < labels.length) {
                    boolean isCustom = (idx == builtIns.length);
                    boolean selected = isCustom
                            ? !matchesBuiltIn
                            : labels[idx].equalsIgnoreCase(activeLang);
                    TextView pill = buildSelectionPill(labels[idx], selected);
                    pill.setOnClickListener(v -> {
                        if (isCustom) {
                            showCustomLanguageDialog();
                        } else {
                            PromptConfigStore.writeTranslateLanguage(this, labels[idx]);
                            RamblerTtsAudioSynthesizer.prewarmActiveAndPresetsAsync(this);
                            renderContent();
                        }
                    });
                    LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                    if (c < cols - 1) {
                        pLp.rightMargin = AiRewriteTheme.dp(this, 8);
                    }
                    row.addView(pill, pLp);
                } else {
                    row.addView(new View(this), new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
                }
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r + cols < labels.length) {
                rowLp.bottomMargin = AiRewriteTheme.dp(this, 8);
            }
            card.addView(row, rowLp);
        }
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = AiRewriteTheme.dp(this, 8);
        contentContainer.addView(card, cardLp);
    }

    private void addAutoSendDelayCard(int activeDelayMs) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int dp16 = AiRewriteTheme.dp(this, 16);
        int dp12 = AiRewriteTheme.dp(this, 12);
        card.setPadding(dp16, dp12, dp16, dp12);
        card.setBackground(AiRewriteTheme.groupedCardBackground(
                this, palette, AiRewriteTheme.CardPosition.SINGLE, false));

        final TextView valueLabel = new TextView(this);
        valueLabel.setText("Current countdown: " + PromptConfigStore.autoSendDelayLabel(activeDelayMs)
                + " — tap Custom… for any value up to 15s.");
        valueLabel.setTextColor(palette.secondary);
        valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.bottomMargin = AiRewriteTheme.dp(this, 10);
        card.addView(valueLabel, descLp);

        // Slider: 0.0s .. 10.0s in 0.5s increments (progress 0..20)
        final SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(20);
        seekBar.setProgress(Math.min(20, Math.max(0, Math.round(activeDelayMs / 500.0f))));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser) {
                    int ms = progress * 500;
                    valueLabel.setText("Current countdown: "
                            + PromptConfigStore.autoSendDelayLabel(ms)
                            + " — tap Custom… for any value up to 15s.");
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                int ms = sb.getProgress() * 500;
                PromptConfigStore.writeAutoSendDelayMs(AiRewriteSettingsActivity.this, ms);
                renderContent();
            }
        });
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sbLp.bottomMargin = AiRewriteTheme.dp(this, 10);
        card.addView(seekBar, sbLp);

        LinearLayout pillRow = new LinearLayout(this);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        int[] delays = {0, 2000, 3000, 5000, -1};
        String[] labels = {"0s", "2.0s", "3.0s", "5.0s", "Custom…"};
        boolean matchedPreset = (activeDelayMs == 0 || activeDelayMs == 2000
                || activeDelayMs == 3000 || activeDelayMs == 5000);
        for (int i = 0; i < delays.length; i++) {
            final int dVal = delays[i];
            boolean selected = (dVal >= 0 && dVal == activeDelayMs)
                    || (dVal < 0 && !matchedPreset);
            TextView pill = buildSelectionPill(labels[i], selected);
            pill.setOnClickListener(v -> {
                if (dVal < 0) {
                    showCustomDelayDialog(activeDelayMs);
                } else {
                    PromptConfigStore.writeAutoSendDelayMs(this, dVal);
                    renderContent();
                }
            });
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            if (i < delays.length - 1) {
                pLp.rightMargin = AiRewriteTheme.dp(this, 6);
            }
            pillRow.addView(pill, pLp);
        }
        card.addView(pillRow);
        contentContainer.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addTtsSpeedAndCacheCard(int speedPercent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        int dp16 = AiRewriteTheme.dp(this, 16);
        int dp12 = AiRewriteTheme.dp(this, 12);
        card.setPadding(dp16, dp12, dp16, dp12);
        card.setBackground(AiRewriteTheme.groupedCardBackground(
                this, palette, AiRewriteTheme.CardPosition.SINGLE, false));

        int cachedCount = RamblerTtsAudioSynthesizer.countCachedFiles(this);
        TextView desc = new TextView(this);
        desc.setText(String.format(
                Locale.US,
                "Rambler voice command speed: %.2fx  •  Cached audio clips: %d",
                speedPercent / 100.0f,
                cachedCount));
        desc.setTextColor(palette.secondary);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descLp.bottomMargin = AiRewriteTheme.dp(this, 10);
        card.addView(desc, descLp);

        LinearLayout pillRow = new LinearLayout(this);
        pillRow.setOrientation(LinearLayout.HORIZONTAL);
        int[] speeds = {125, 165, 195};
        String[] labels = {"1.25x Clear", "1.65x Fast", "1.95x Ultra"};
        for (int i = 0; i < speeds.length; i++) {
            final int sVal = speeds[i];
            TextView pill = buildSelectionPill(labels[i], sVal == speedPercent);
            pill.setOnClickListener(v -> {
                PromptConfigStore.writeTtsSpeedPercent(this, sVal);
                RamblerTtsAudioSynthesizer.prewarmActiveAndPresetsAsync(this);
                renderContent();
            });
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            pLp.rightMargin = AiRewriteTheme.dp(this, 6);
            pillRow.addView(pill, pLp);
        }
        TextView clearBtn = buildSelectionPill("Clear Cache", false);
        clearBtn.setOnClickListener(v -> {
            int deleted = RamblerTtsAudioSynthesizer.clearCache(this);
            RamblerTtsAudioSynthesizer.prewarmActiveAndPresetsAsync(this);
            Toast.makeText(this, "Cleared " + deleted + " cached voice clips", Toast.LENGTH_SHORT).show();
            renderContent();
        });
        pillRow.addView(clearBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(pillRow);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = AiRewriteTheme.dp(this, 8);
        contentContainer.addView(card, cardLp);
    }

    private TextView buildSelectionPill(String label, boolean selected) {
        TextView pill = new TextView(this);
        pill.setText(label);
        pill.setGravity(Gravity.CENTER);
        pill.setSingleLine(true);
        pill.setEllipsize(TextUtils.TruncateAt.END);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        pill.setTextColor(selected
                ? AiRewriteTheme.contrastOnAccent(palette.accent, palette.isDark)
                : palette.primary);
        pill.setPadding(AiRewriteTheme.dp(this, 6), AiRewriteTheme.dp(this, 9),
                AiRewriteTheme.dp(this, 6), AiRewriteTheme.dp(this, 9));
        pill.setBackground(AiRewriteTheme.pillBackground(
                this,
                selected ? palette.accent : palette.surfaceAlt,
                selected ? Color.TRANSPARENT : palette.stroke,
                palette.pressed,
                16));
        pill.setClickable(true);
        pill.setFocusable(true);
        return pill;
    }

    private void showCustomDelayDialog(int currentDelayMs) {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = AiRewriteTheme.dp(this, 18);
        body.setPadding(pad, AiRewriteTheme.dp(this, 8), pad, AiRewriteTheme.dp(this, 4));

        final EditText input = new EditText(this);
        input.setHint("Seconds (0 to 15, e.g. 3.5 or 6)");
        input.setText(String.format(Locale.US, "%.1f", currentDelayMs / 1000.0f));
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        body.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Custom Auto-Send Delay (seconds)")
                .setView(body)
                .setPositiveButton("Save", (d, w) -> {
                    String raw = input.getText() == null ? "" : input.getText().toString().trim();
                    try {
                        float secs = Float.parseFloat(raw);
                        int ms = Math.round(secs * 1000f);
                        PromptConfigStore.writeAutoSendDelayMs(this, ms);
                        renderContent();
                    } catch (NumberFormatException err) {
                        Toast.makeText(this, "Enter a valid number (0–15)", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCustomLanguageDialog() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = AiRewriteTheme.dp(this, 18);
        body.setPadding(pad, AiRewriteTheme.dp(this, 8), pad, AiRewriteTheme.dp(this, 4));

        final EditText input = new EditText(this);
        input.setHint("e.g. Italian, Arabic, Korean, Marathi");
        input.setText(PromptConfigStore.readTranslateLanguage(this));
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        body.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Custom Translate Target Language")
                .setView(body)
                .setPositiveButton("Save", (d, w) -> {
                    String lang = input.getText() == null ? "" : input.getText().toString().trim();
                    if (lang.isEmpty()) {
                        Toast.makeText(this, "Language cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PromptConfigStore.writeTranslateLanguage(this, lang);
                    RamblerTtsAudioSynthesizer.prewarmActiveAndPresetsAsync(this);
                    renderContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCustomPromptDialog() {
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = AiRewriteTheme.dp(this, 18);
        body.setPadding(pad, AiRewriteTheme.dp(this, 8), pad, AiRewriteTheme.dp(this, 4));

        final EditText input = new EditText(this);
        input.setHint("e.g. Rephrase naturally in British English");
        input.setText(PromptConfigStore.readCustomPromptDraft(this));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(3);
        input.setMaxLines(6);
        body.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Custom AI Rewrite Prompt")
                .setView(body)
                .setPositiveButton("Save & Activate", (d, w) -> {
                    String text = input.getText() == null ? "" : input.getText().toString().trim();
                    if (text.isEmpty()) {
                        Toast.makeText(this, "Prompt cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    PromptConfigStore.setCustomPromptMode(this, text);
                    RamblerTtsAudioSynthesizer.prewarmAsync(this, text);
                    renderContent();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static AiRewriteTheme.CardPosition positionFor(int index, int total) {
        if (total <= 1) {
            return AiRewriteTheme.CardPosition.SINGLE;
        }
        if (index == 0) {
            return AiRewriteTheme.CardPosition.TOP;
        }
        if (index >= total - 1) {
            return AiRewriteTheme.CardPosition.BOTTOM;
        }
        return AiRewriteTheme.CardPosition.MIDDLE;
    }
}
