package dev.abotmaker.ramblerenhancements;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.Locale;

/** Live-previewed customization dialogs for the standalone Rambler Waveform settings screen. */
final class RamblerWaveformDialogs {
    private static final String TAG = "RamblerWaveform";
    private static final int COLOR_TILE_HEIGHT_DP = 132;

    private static final String[] AI_THEME_VALUES = {
            RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR,
            RamblerWaveformSettings.LISTENING_CLAUDE_SPARK,
            RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT,
            RamblerWaveformSettings.LISTENING_SIRI_AURA,
            RamblerWaveformSettings.LISTENING_LIQUID_GLASS,
    };
    private static final String[] AI_THEME_SHORT_LABELS = {
            "Perplexity", "Claude", "Gemini", "Siri Aura", "Glass",
    };
    private static final String[] CLASSIC_LISTEN_VALUES = {
            RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
            RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE,
            RamblerWaveformSettings.LISTENING_LIQUID_RIBBON,
            RamblerWaveformSettings.LISTENING_SPECTRUM_BARS,
            RamblerWaveformSettings.LISTENING_AURORA_WAVE,
            RamblerWaveformSettings.LISTENING_VOICE_FILAMENT,
            RamblerWaveformSettings.LISTENING_PARTICLE_STREAM,
            RamblerWaveformSettings.LISTENING_STOCK,
            RamblerWaveformSettings.LISTENING_STOCK_GRADIENT,
    };
    private static final String[] CLASSIC_LISTEN_SHORT_LABELS = {
            "Dot Scope", "Dot Wave", "Ribbon", "EQ Bars", "Aurora",
            "Filament", "Embers", "Stock", "Gradient",
    };
    private static final String[] CLASSIC_PROC_VALUES = {
            RamblerWaveformSettings.PROCESSING_FLOW,
            RamblerWaveformSettings.PROCESSING_PULSE,
            RamblerWaveformSettings.PROCESSING_SWEEP,
            RamblerWaveformSettings.PROCESSING_COMET_ORBIT,
            RamblerWaveformSettings.PROCESSING_THINKING_WAVE,
            RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE,
            RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER,
    };
    private static final String[] CLASSIC_PROC_SHORT_LABELS = {
            "Flow", "Pulse", "Sweep", "Orbit", "Thinking", "Ripple", "Prism",
    };

    interface SelectionConsumer { void accept(String value); }
    interface TuningConsumer { void accept(String glowLook, float dotSpacingDp, float glowIntensity, float voiceResponse); }

    private RamblerWaveformDialogs() {
    }

    static AlertDialog showAnimationChoiceDialog(
            Context context, String title, String whenCaption, String[] labels, String[] descriptions,
            String[] values, String currentValue, RamblerWaveformSettings.SettingsSnapshot baseSnapshot,
            boolean isProcessingPicker, SelectionConsumer consumer) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(context)) {
            return null;
        }
        String[] selected = {currentValue};
        HexDotScopeSimulation.Stage stage = isProcessingPicker
                ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING;

        LinearLayout container = newVertical(context, 0, 0, 0, 0);
        LinearLayout header = newVertical(context, 18, 8, 18, 6);
        RamblerWaveformPreviewView preview = addPreview(context, header,
                snapshotForAnimationChoice(baseSnapshot, selected[0], isProcessingPicker), stage, 72, 8);
        TextView activeTitle = label(context, styleLabelForValue(values, labels, selected[0]));
        activeTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        activeTitle.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams atLp = matchWrap();
        atLp.bottomMargin = dp(context, 2);
        header.addView(activeTitle, atLp);

        TextView activeDesc = label(context, styleDescForValue(values, descriptions, whenCaption, selected[0]));
        activeDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        activeDesc.setTextColor(palette(context).secondary);
        activeDesc.setMinLines(2);
        activeDesc.setMaxLines(2);
        header.addView(activeDesc, matchWrap());
        container.addView(header, matchWrap());

        LinearLayout root = newVertical(context, 18, 4, 18, 8);

        RamblerWaveformSettings.SettingsSnapshot previewInit =
                snapshotForAnimationChoice(baseSnapshot, selected[0], isProcessingPicker);
        String gridColor = isProcessingPicker
                ? previewInit.getProcessingColorValue() : previewInit.getListeningColorValue();
        String neutralGridColor = gridPreviewColorSpec(gridColor);

        addGridSectionHeader(context, root, "Full-Area Studio (15)");
        RamblerFullAreaStyleGridView styleGrid = new RamblerFullAreaStyleGridView(context);
        styleGrid.setSelectionState(
                RamblerWaveformSettings.isFullAreaStyle(selected[0]) ? selected[0] : null,
                neutralGridColor, isProcessingPicker);
        addGridView(context, root, styleGrid, 12);

        addGridSectionHeader(context, root, "AI Themes (5)");
        RamblerVisualStyleGridView aiGrid = new RamblerVisualStyleGridView(
                context, AI_THEME_VALUES, AI_THEME_SHORT_LABELS, 5, isProcessingPicker,
                "AI Themes animation style grid");
        aiGrid.setSelectionState(
                containsValue(AI_THEME_VALUES, selected[0]) ? selected[0] : null, neutralGridColor);
        addGridView(context, root, aiGrid, 12);

        String[] classicValues = isProcessingPicker ? CLASSIC_PROC_VALUES : CLASSIC_LISTEN_VALUES;
        String[] classicLabels = isProcessingPicker ? CLASSIC_PROC_SHORT_LABELS : CLASSIC_LISTEN_SHORT_LABELS;
        addGridSectionHeader(context, root, isProcessingPicker ? "Classic Visualizers (7)" : "Classic & Stock (9)");
        RamblerVisualStyleGridView classicGrid = new RamblerVisualStyleGridView(
                context, classicValues, classicLabels, isProcessingPicker ? 4 : 5, isProcessingPicker,
                "Classic animation style grid");
        classicGrid.setSelectionState(
                containsValue(classicValues, selected[0]) ? selected[0] : null, neutralGridColor);
        addGridView(context, root, classicGrid, 4);

        RamblerFullAreaStyleGridView.OnStyleSelectedListener onTilePicked = chosen -> runSafely("preview visual animation choice", () -> {
            selected[0] = chosen;
            RamblerWaveformSettings.SettingsSnapshot nextSnap =
                    snapshotForAnimationChoice(baseSnapshot, chosen, isProcessingPicker);
            String nextColor = gridPreviewColorSpec(isProcessingPicker
                    ? nextSnap.getProcessingColorValue() : nextSnap.getListeningColorValue());
            styleGrid.setSelectionState(
                    RamblerWaveformSettings.isFullAreaStyle(chosen) ? chosen : null, nextColor, isProcessingPicker);
            aiGrid.setSelectionState(containsValue(AI_THEME_VALUES, chosen) ? chosen : null, nextColor);
            classicGrid.setSelectionState(containsValue(classicValues, chosen) ? chosen : null, nextColor);
            activeTitle.setText(styleLabelForValue(values, labels, chosen));
            activeDesc.setText(styleDescForValue(values, descriptions, whenCaption, chosen));
            preview.setPreviewState(nextSnap, stage);
        });
        styleGrid.setOnStyleSelectedListener(onTilePicked);
        aiGrid.setOnStyleSelectedListener(onTilePicked);
        classicGrid.setOnStyleSelectedListener(onTilePicked);

        ScrollView scroll = new ScrollView(context);
        scroll.addView(root);
        container.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title).setView(container)
                .setPositiveButton("Save", (d, w) -> runSafely("save animation choice", () -> consumer.accept(selected[0])))
                .setNegativeButton("Cancel", null).create();
        return RamblerEnhancementsActivity.showTrackedDialog(context, dialog);
    }

    static AlertDialog showTuningDialog(
            Context context, RamblerWaveformSettings.SettingsSnapshot baseSnapshot, TuningConsumer consumer) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(context)) {
            return null;
        }
        RamblerWaveformSettings.SettingsSnapshot initial =
                baseSnapshot == null ? RamblerWaveformSettings.defaultSnapshot() : baseSnapshot;
        String[] glowLook = {initial.getGlowLook()};
        float[] dotSpacing = {initial.getDotSpacingDp()};
        float[] glowIntensity = {initial.getGlowIntensity()};
        float[] voiceResponse = {initial.getVoiceResponse()};

        LinearLayout root = newVertical(context, 18, 8, 18, 4);
        RamblerWaveformSettings.SettingsSnapshot previewBase = initial.isGboardDefault()
                ? initial.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE) : initial;
        RamblerWaveformPreviewView preview = addPreview(context, root, previewBase, HexDotScopeSimulation.Stage.RECORDING, 56, 8);
        addCaption(context, root, "Applies live to both Listening and Processing animations.", 12);

        TextView lookHeader = label(context, "Glow style");
        lookHeader.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(lookHeader);

        LinearLayout lookRow = new LinearLayout(context);
        lookRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lookRowParams = matchWrap();
        lookRowParams.topMargin = dp(context, 6);
        lookRowParams.bottomMargin = dp(context, 12);
        root.addView(lookRow, lookRowParams);

        LinearLayout stripCard = optionCard(context, "Strip trace", "Glow under lit dots and bars.",
                10, 9, 13, 11, RamblerWaveformSettings.GLOW_LOOK_STRIP.equals(glowLook[0]));
        LinearLayout iosCard = optionCard(context, "iOS halo", "Soft side edge lobes and outer halo glow.",
                10, 9, 13, 11, RamblerWaveformSettings.GLOW_LOOK_IOS_HALO.equals(glowLook[0]));
        LinearLayout.LayoutParams leftP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        leftP.setMarginEnd(dp(context, 4));
        LinearLayout.LayoutParams rightP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        rightP.setMarginStart(dp(context, 4));
        lookRow.addView(stripCard, leftP);
        lookRow.addView(iosCard, rightP);

        Runnable refreshPreview = () -> preview.setPreviewState(
                previewBase.withTuning(glowLook[0], dotSpacing[0], glowIntensity[0], voiceResponse[0]), null);
        Runnable refreshLooks = () -> {
            boolean isStrip = RamblerWaveformSettings.GLOW_LOOK_STRIP.equals(glowLook[0]);
            setCardSelected(context, stripCard, isStrip);
            setCardSelected(context, iosCard, !isStrip);
        };
        stripCard.setOnClickListener(v -> runSafely("select strip look", () -> {
            glowLook[0] = RamblerWaveformSettings.GLOW_LOOK_STRIP; refreshLooks.run(); refreshPreview.run();
        }));
        iosCard.setOnClickListener(v -> runSafely("select iOS look", () -> {
            glowLook[0] = RamblerWaveformSettings.GLOW_LOOK_IOS_HALO; refreshLooks.run(); refreshPreview.run();
        }));

        TextView spacingTitle = label(context, formatSpacing(dotSpacing[0]));
        SeekBar spacingBar = addTenthSlider(context, root, spacingTitle,
                RamblerWaveformSettings.MIN_DOT_SPACING_DP, RamblerWaveformSettings.MAX_DOT_SPACING_DP, dotSpacing[0],
                p -> {
                    dotSpacing[0] = RamblerWaveformSettings.clampDotSpacingDp(RamblerWaveformSettings.MIN_DOT_SPACING_DP + p * 0.1f);
                    spacingTitle.setText(formatSpacing(dotSpacing[0]));
                    refreshPreview.run();
                });
        TextView glowTitle = label(context, formatMultiplier("Glow", glowIntensity[0]));
        SeekBar glowBar = addTenthSlider(context, root, glowTitle,
                RamblerWaveformSettings.MIN_GLOW_INTENSITY, RamblerWaveformSettings.MAX_GLOW_INTENSITY, glowIntensity[0],
                p -> {
                    glowIntensity[0] = RamblerWaveformSettings.clampGlowIntensity(RamblerWaveformSettings.MIN_GLOW_INTENSITY + p * 0.1f);
                    glowTitle.setText(formatMultiplier("Glow", glowIntensity[0]));
                    refreshPreview.run();
                });
        TextView responseTitle = label(context, formatMultiplier("Voice response", voiceResponse[0]));
        SeekBar responseBar = addTenthSlider(context, root, responseTitle,
                RamblerWaveformSettings.MIN_VOICE_RESPONSE, RamblerWaveformSettings.MAX_VOICE_RESPONSE, voiceResponse[0],
                p -> {
                    voiceResponse[0] = RamblerWaveformSettings.clampVoiceResponse(RamblerWaveformSettings.MIN_VOICE_RESPONSE + p * 0.1f);
                    responseTitle.setText(formatMultiplier("Voice response", voiceResponse[0]));
                    refreshPreview.run();
                });

        ScrollView scroll = new ScrollView(context);
        scroll.addView(root);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Glow & motion tuning").setView(scroll)
                .setPositiveButton("Save", (d, w) -> runSafely("save tuning",
                        () -> consumer.accept(glowLook[0], dotSpacing[0], glowIntensity[0], voiceResponse[0])))
                .setNegativeButton("Cancel", null).setNeutralButton("Reset", null).create();
        dialog.setOnShowListener(ignored -> runSafely("bind reset", () ->
                dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> runSafely("reset tuning", () -> {
                    glowLook[0] = RamblerWaveformSettings.DEFAULT_GLOW_LOOK;
                    dotSpacing[0] = RamblerWaveformSettings.DEFAULT_DOT_SPACING_DP;
                    glowIntensity[0] = RamblerWaveformSettings.DEFAULT_GLOW_INTENSITY;
                    voiceResponse[0] = RamblerWaveformSettings.DEFAULT_VOICE_RESPONSE;
                    refreshLooks.run();
                    spacingBar.setProgress(Math.round((dotSpacing[0] - RamblerWaveformSettings.MIN_DOT_SPACING_DP) * 10.0f));
                    glowBar.setProgress(Math.round((glowIntensity[0] - RamblerWaveformSettings.MIN_GLOW_INTENSITY) * 10.0f));
                    responseBar.setProgress(Math.round((voiceResponse[0] - RamblerWaveformSettings.MIN_VOICE_RESPONSE) * 10.0f));
                    spacingTitle.setText(formatSpacing(dotSpacing[0]));
                    glowTitle.setText(formatMultiplier("Glow", glowIntensity[0]));
                    responseTitle.setText(formatMultiplier("Voice response", voiceResponse[0]));
                    refreshPreview.run();
                }))));
        return RamblerEnhancementsActivity.showTrackedDialog(context, dialog);
    }

    static AlertDialog showPaletteDialog(
            Context context, String title, String[] labels, String[] summaries, String[] values,
            String currentSelection, RamblerWaveformSettings.SettingsSnapshot currentSnapshot,
            boolean isProcessingSlot, Runnable customAction, SelectionConsumer consumer) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(context)) {
            return null;
        }
        LinearLayout root = newVertical(context, 12, 8, 12, 8);
        RamblerWaveformSettings.SettingsSnapshot previewSnap =
                currentSnapshot != null && currentSnapshot.isGboardDefault()
                        ? currentSnapshot.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE) : currentSnapshot;
        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(context);
        preview.setPreviewState(previewSnap, isProcessingSlot
                ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING);
        LinearLayout.LayoutParams pParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 56));
        pParams.setMargins(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 10));
        root.addView(preview, pParams);

        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(3);
        AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < values.length; i++) {
            final String value = values[i];
            boolean isCustom = RamblerWaveformSettings.COLOR_SELECTION_CUSTOM.equals(value);
            LinearLayout tile = colorTile(context, labels[i], summaries[i], value, isCustom, isProcessingSlot, value.equals(currentSelection));
            tile.setOnClickListener(view -> runSafely("select color", () -> {
                if (holder[0] != null) holder[0].dismiss();
                if (isCustom) {
                    new Handler(Looper.getMainLooper()).post(() -> runSafely("open custom color picker", customAction));
                } else {
                    consumer.accept(value);
                }
            }));
            GridLayout.LayoutParams gp = new GridLayout.LayoutParams();
            gp.width = 0;
            gp.height = dp(context, COLOR_TILE_HEIGHT_DP);
            gp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            gp.setMargins(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4));
            grid.addView(tile, gp);
        }
        root.addView(grid);

        ScrollView scroll = new ScrollView(context);
        scroll.addView(root);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title).setView(scroll).setNegativeButton("Cancel", null).create();
        holder[0] = dialog;
        return RamblerEnhancementsActivity.showTrackedDialog(context, dialog);
    }

    static AlertDialog showColorPickerDialog(
            Context context, String title, String initialValue,
            RamblerWaveformSettings.SettingsSnapshot baseSnapshot, boolean isProcessingSlot, SelectionConsumer consumer) {
        if (!RamblerEnhancementsActivity.isContextUsableForDialog(context)) {
            return null;
        }
        int initialColor = parseColorOrDefault(initialValue, isProcessingSlot);
        int[] alpha = {Color.alpha(initialColor)};
        boolean[] syncing = {false};

        LinearLayout content = newVertical(context, 24, 8, 24, 0);
        RamblerWaveformPreviewView preview = addPreview(context, content,
                snapshotWithColor(baseSnapshot, formatColor(initialColor), isProcessingSlot),
                isProcessingSlot ? HexDotScopeSimulation.Stage.PROCESSING : HexDotScopeSimulation.Stage.RECORDING, 52, 12);

        HsvColorPickerView picker = new HsvColorPickerView(context);
        picker.setColor(initialColor);
        content.addView(picker, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 224)));

        TextView opacityView = label(context, "Opacity");
        LinearLayout.LayoutParams opacityParams = matchWrap();
        opacityParams.topMargin = dp(context, 12);
        content.addView(opacityView, opacityParams);

        SeekBar alphaBar = new SeekBar(context);
        alphaBar.setMax(255);
        alphaBar.setProgress(alpha[0]);
        alphaBar.setMinimumHeight(dp(context, 48));
        content.addView(alphaBar);

        content.addView(label(context, "Hex color (#RRGGBB or #AARRGGBB)"));
        EditText input = new EditText(context);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        input.setHint("#DBD4C4");
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9)});
        input.setText(formatColor(initialColor));
        input.setSelectAllOnFocus(true);
        input.setMinimumHeight(dp(context, 48));
        content.addView(input);

        Runnable syncFromPicker = () -> runSafely("sync color picker", () -> {
            if (syncing[0]) return;
            syncing[0] = true;
            try {
                int rgb = picker.getColor();
                String hex = formatColor(Color.argb(alpha[0], Color.red(rgb), Color.green(rgb), Color.blue(rgb)));
                input.setText(hex);
                input.setSelection(input.length());
                preview.setPreviewState(snapshotWithColor(baseSnapshot, hex, isProcessingSlot), null);
            } finally {
                syncing[0] = false;
            }
        });
        picker.setListener(ignored -> syncFromPicker.run());
        alphaBar.setOnSeekBarChangeListener(new SimpleSeekBarListener(p -> { alpha[0] = p; syncFromPicker.run(); }));
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                runSafely("apply hex color", () -> {
                    if (syncing[0]) return;
                    Integer parsed = RamblerWaveformSettings.tryParseArgb(s == null ? null : s.toString());
                    if (parsed == null) return;
                    syncing[0] = true;
                    try {
                        int argb = parsed.intValue();
                        alpha[0] = Color.alpha(argb);
                        alphaBar.setProgress(alpha[0]);
                        picker.setColor(argb);
                        preview.setPreviewState(snapshotWithColor(baseSnapshot, formatColor(argb), isProcessingSlot), null);
                    } finally {
                        syncing[0] = false;
                    }
                });
            }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.addView(content);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title).setView(scroll).setPositiveButton("Save", null).setNegativeButton("Cancel", null).create();
        dialog.setOnShowListener(ignored -> runSafely("init color save button", () ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> runSafely("save custom color", () -> {
                    String normalized = RamblerWaveformSettings.tryNormalizeColorHex(input.getText().toString());
                    if (normalized == null) {
                        input.setError("Enter a 6- or 8-digit hex color (e.g. #DBD4C4)");
                        return;
                    }
                    consumer.accept(normalized);
                    dialog.dismiss();
                }))));
        return RamblerEnhancementsActivity.showTrackedDialog(context, dialog);
    }

    static RamblerWaveformSettings.SettingsSnapshot snapshotForAnimationChoice(
            RamblerWaveformSettings.SettingsSnapshot base, String value, boolean isProcessingPicker) {
        RamblerWaveformSettings.SettingsSnapshot resolved =
                base == null ? RamblerWaveformSettings.defaultSnapshot() : base;
        String currentColor = isProcessingPicker ? resolved.getProcessingColorValue() : resolved.getListeningColorValue();
        String brandColor = RamblerWaveformSettings.brandColorForStyle(value);
        if (brandColor != null && (RamblerWaveformSettings.isHexDefault(currentColor)
                || RamblerWaveformSettings.isBrandColor(currentColor))) {
            resolved = resolved.withColor(brandColor, isProcessingPicker);
        } else if (RamblerWaveformSettings.isFullAreaStyle(value)
                && RamblerWaveformSettings.isBrandColor(currentColor)) {
            resolved = resolved.withColor(RamblerWaveformSettings.COLOR_HEX_DEFAULT, isProcessingPicker);
        }
        if (isProcessingPicker) {
            if (resolved.isGboardDefault()) {
                resolved = resolved.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE);
            }
            return resolved.withProcessingStyle(value);
        }
        return resolved.withListeningStyle(value);
    }

    static String gridPreviewColorSpec(String colorSpec) {
        return RamblerWaveformSettings.isBrandColor(colorSpec)
                ? RamblerWaveformSettings.COLOR_HEX_DEFAULT
                : RamblerWaveformSettings.normalizeColorValue(colorSpec);
    }

    static Drawable colorBadgeDrawable(
            Context context, String colorValue, boolean isProcessingSlot, boolean selected) {
        String brandId = RamblerWaveformSettings.brandIdForColor(colorValue);
        if (RamblerWaveformSettings.isHexDefault(colorValue)) {
            return swatchDrawable(context,
                    isProcessingSlot ? RamblerWaveformSettings.PRESET_AGENT_BLUE : RamblerWaveformSettings.PRESET_PEARL,
                    selected);
        }
        if (RamblerWaveformSettings.isThemeAuto(colorValue)) {
            return swatchDrawable(context,
                    String.format(Locale.ROOT, "#%06X", RamblerWaveformPrimitives.resolveThemeAccent(context) & 0xFFFFFF),
                    selected);
        }
        if (brandId != null) {
            return brandSwatchDrawable(context, RamblerWaveformPrimitives.brandSpecOrGemini(brandId).swatchColors, selected);
        }
        return swatchDrawable(context, colorValue, selected);
    }

    private static void addGridSectionHeader(Context context, LinearLayout root, String title) {
        TextView header = label(context, title);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(context, 6);
        root.addView(header, lp);
    }

    private static void addGridView(Context context, LinearLayout root, View grid, int bottomMarginDp) {
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(context, bottomMarginDp);
        root.addView(grid, lp);
    }

    private static boolean containsValue(String[] values, String target) {
        if (values == null || target == null) return false;
        for (String v : values) {
            if (target.equals(v)) return true;
        }
        return false;
    }

    private static String styleLabelForValue(String[] values, String[] labels, String style) {
        if (values != null && labels != null && style != null) {
            for (int i = 0; i < values.length && i < labels.length; i++) {
                if (style.equals(values[i])) return labels[i];
            }
        }
        return style == null ? "" : style;
    }

    private static String styleDescForValue(
            String[] values, String[] descriptions, String fallback, String style) {
        if (values != null && descriptions != null && style != null) {
            for (int i = 0; i < values.length && i < descriptions.length; i++) {
                if (style.equals(values[i])) return descriptions[i];
            }
        }
        return fallback == null ? "" : fallback;
    }

    static RamblerWaveformSettings.SettingsSnapshot snapshotWithColor(
            RamblerWaveformSettings.SettingsSnapshot base, String colorHex, boolean isProcessingSlot) {
        RamblerWaveformSettings.SettingsSnapshot resolved =
                base == null ? RamblerWaveformSettings.defaultSnapshot() : base;
        if (resolved.isGboardDefault()) {
            resolved = resolved.withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE);
        }
        return resolved.withColor(colorHex, isProcessingSlot);
    }

    private static LinearLayout colorTile(
            Context context, String labelText, String summary, String value,
            boolean custom, boolean isProcessingSlot, boolean selected) {
        LinearLayout tile = newVertical(context, 8, 10, 8, 10);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setMinimumHeight(dp(context, COLOR_TILE_HEIGHT_DP));
        tile.setClickable(true);
        tile.setFocusable(true);
        setCardSelected(context, tile, selected);

        TextView swatchView = new TextView(context);
        swatchView.setGravity(Gravity.CENTER);
        swatchView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        Palette pal = palette(context);
        String brandId = RamblerWaveformSettings.brandIdForColor(value);

        if (custom && (summary == null || summary.isEmpty())) {
            swatchView.setText("+");
            swatchView.setTextColor(pal.primary);
            swatchView.setBackground(swatchDrawable(context, null, selected));
        } else if (RamblerWaveformSettings.COLOR_HEX_DEFAULT.equals(value)) {
            swatchView.setText("S");
            swatchView.setTextColor(0xFF161B22);
            swatchView.setBackground(swatchDrawable(context,
                    isProcessingSlot ? RamblerWaveformSettings.PRESET_AGENT_BLUE : RamblerWaveformSettings.PRESET_PEARL, selected));
        } else if (RamblerWaveformSettings.COLOR_THEME_AUTO.equals(value)) {
            swatchView.setText("A");
            swatchView.setTextColor(pal.primary);
            swatchView.setBackground(swatchDrawable(context, null, selected));
        } else if (brandId != null) {
            swatchView.setText(RamblerWaveformSettings.THEME_PACK_GEMINI.equals(brandId) ? "\u2726"
                    : RamblerWaveformSettings.THEME_PACK_CLAUDE.equals(brandId) ? "\u2733"
                    : RamblerWaveformSettings.THEME_PACK_PERPLEXITY.equals(brandId) ? "\u25ce" : "\u25c8");
            swatchView.setTextColor(Color.WHITE);
            swatchView.setBackground(brandSwatchDrawable(context,
                    RamblerWaveformPrimitives.brandSpecOrGemini(brandId).swatchColors, selected));
        } else {
            swatchView.setBackground(swatchDrawable(context, custom ? summary : value, selected));
        }
        tile.addView(swatchView, new LinearLayout.LayoutParams(dp(context, 48), dp(context, 48)));

        TextView titleView = label(context, labelText);
        titleView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = matchWrap();
        titleParams.topMargin = dp(context, 8);
        tile.addView(titleView, titleParams);

        TextView subView = label(context, summary == null ? "" : summary);
        subView.setGravity(Gravity.CENTER);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        subView.setTextColor(pal.secondary);
        subView.setMinLines(2);
        subView.setMaxLines(2);
        tile.addView(subView);
        return tile;
    }

    private static LinearLayout newVertical(Context ctx, int s, int t, int e, int b) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.VERTICAL);
        if ((s | t | e | b) != 0) ll.setPaddingRelative(dp(ctx, s), dp(ctx, t), dp(ctx, e), dp(ctx, b));
        return ll;
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static RamblerWaveformPreviewView addPreview(
            Context ctx, LinearLayout parent, RamblerWaveformSettings.SettingsSnapshot snap,
            HexDotScopeSimulation.Stage stage, int heightDp, int bottomMarginDp) {
        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(ctx);
        preview.setPreviewState(snap, stage);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(ctx, heightDp));
        p.bottomMargin = dp(ctx, bottomMarginDp);
        parent.addView(preview, p);
        return preview;
    }

    private static void addCaption(Context ctx, LinearLayout parent, String text, int bottomMarginDp) {
        TextView view = label(ctx, text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        view.setTextColor(palette(ctx).secondary);
        LinearLayout.LayoutParams p = matchWrap();
        p.bottomMargin = dp(ctx, bottomMarginDp);
        parent.addView(view, p);
    }

    private static LinearLayout optionCard(
            Context ctx, String title, String desc, int padH, int padV, int titleSp, int descSp, boolean selected) {
        LinearLayout card = newVertical(ctx, padH, padV, padH, padV);
        card.setClickable(true);
        card.setFocusable(true);
        setCardSelected(ctx, card, selected);
        TextView titleView = label(ctx, title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSp);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(titleView);
        TextView descView = label(ctx, desc);
        descView.setTextSize(TypedValue.COMPLEX_UNIT_SP, descSp);
        descView.setTextColor(palette(ctx).secondary);
        LinearLayout.LayoutParams p = matchWrap();
        p.topMargin = dp(ctx, 2);
        card.addView(descView, p);
        return card;
    }

    private static void setCardSelected(Context ctx, View card, boolean selected) {
        card.setSelected(selected);
        card.setBackground(tileBackground(ctx, selected));
    }

    private static SeekBar addTenthSlider(
            Context ctx, LinearLayout root, TextView titleView, float min, float max, float current,
            SimpleSeekBarListener.ProgressConsumer onChange) {
        root.addView(titleView);
        SeekBar bar = new SeekBar(ctx);
        bar.setMax(Math.round((max - min) * 10.0f));
        bar.setProgress(Math.round((current - min) * 10.0f));
        bar.setMinimumHeight(dp(ctx, 42));
        bar.setOnSeekBarChangeListener(new SimpleSeekBarListener(onChange));
        root.addView(bar);
        return bar;
    }

    private static String formatSpacing(float dpValue) { return String.format(Locale.US, "Dot spacing: %.1f dp", dpValue); }
    private static String formatMultiplier(String title, float value) { return String.format(Locale.US, "%s: %.1fx", title, value); }

    static TextView label(Context context, String text) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        view.setTextColor(palette(context).primary);
        return view;
    }

    static Drawable tileBackground(Context context, boolean selected) {
        Palette pal = palette(context);
        GradientDrawable content = new GradientDrawable();
        content.setColor(selected ? pal.selected : pal.surface);
        content.setCornerRadius(dp(context, 16));
        content.setStroke(dp(context, selected ? 2 : 1), selected ? pal.accent : pal.stroke);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(context, 16));
        return new RippleDrawable(ColorStateList.valueOf(pal.pressed), content, mask);
    }

    private static Drawable swatchDrawable(Context context, String hexValue, boolean selected) {
        Palette pal = palette(context);
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        Integer parsed = hexValue == null ? null : RamblerWaveformSettings.tryParseArgb(hexValue);
        drawable.setColor(parsed == null ? pal.surfaceAlt : parsed.intValue());
        drawable.setStroke(dp(context, selected ? 3 : 1), selected ? pal.accent : pal.stroke);
        return drawable;
    }

    private static Drawable brandSwatchDrawable(Context context, int[] colors, boolean selected) {
        Palette pal = palette(context);
        GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setStroke(dp(context, selected ? 3 : 1), selected ? pal.accent : pal.stroke);
        return drawable;
    }

    private static void runSafely(String operation, Runnable action) {
        if (action == null) return;
        try {
            action.run();
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to " + operation, throwable);
        }
    }

    private static int parseColorOrDefault(String value, boolean isProcessingSlot) {
        Integer parsed = RamblerWaveformSettings.tryParseArgb(value);
        if (parsed != null) return parsed.intValue();
        return Color.parseColor(isProcessingSlot
                ? RamblerWaveformSettings.DEFAULT_CUSTOM_PROCESSING_HEX
                : RamblerWaveformSettings.DEFAULT_CUSTOM_LISTENING_HEX);
    }

    private static String formatColor(int color) {
        return Color.alpha(color) == 255
                ? String.format(Locale.ROOT, "#%02X%02X%02X", Color.red(color), Color.green(color), Color.blue(color))
                : String.format(Locale.ROOT, "#%08X", color);
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static Palette palette(Context context) {
        return RamblerWaveformPrimitives.isDarkMode(context)
                ? new Palette(0xFF0E1117, 0xFFF3F5F8, 0xFFAAB3C0, 0xFF121821, 0xFF161B22,
                        0x1FFFFFFF, 0xFF172554, 0xFF8AB4F8, 0x1F8AB4F8)
                : new Palette(0xFFF6F7FB, 0xFF101828, 0xFF5F6B7A, 0xFFEEF3FB, Color.WHITE,
                        0x140F172A, 0xFFE8F0FE, 0xFF1A73E8, 0x141A73E8);
    }

    static final class Palette {
        final int background, primary, secondary, surfaceAlt, surface, stroke, selected, accent, pressed;

        Palette(int background, int primary, int secondary, int surfaceAlt, int surface,
                int stroke, int selected, int accent, int pressed) {
            this.background = background; this.primary = primary; this.secondary = secondary;
            this.surfaceAlt = surfaceAlt; this.surface = surface; this.stroke = stroke;
            this.selected = selected; this.accent = accent; this.pressed = pressed;
        }
    }

    private static final class SimpleSeekBarListener implements SeekBar.OnSeekBarChangeListener {
        interface ProgressConsumer { void accept(int progress); }
        private final ProgressConsumer consumer;
        SimpleSeekBarListener(ProgressConsumer consumer) { this.consumer = consumer; }
        @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            runSafely("handle slider", () -> consumer.accept(progress));
        }
        @Override public void onStartTrackingTouch(SeekBar seekBar) {}
        @Override public void onStopTrackingTouch(SeekBar seekBar) {}
    }

    private static final class HsvColorPickerView extends View {
        interface Listener { void onColorChanged(int color); }
        private static final int[] HUE_COLORS = {
                Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED
        };

        private final Paint paint = RamblerWaveformPrimitives.newFillPaint();
        private final Paint indicatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF plane = new RectF(), hue = new RectF();
        private final float density;
        private final float[] hsv = {38f, 0.11f, 0.86f}, hueScratch = {0f, 1f, 1f};
        private Shader hueShader, valueShader, planeShader;
        private int cachedHueColor = 0;
        private Listener listener;
        private boolean draggingHue, draggingPlane;

        HsvColorPickerView(Context context) {
            super(context);
            density = context.getResources().getDisplayMetrics().density;
            indicatorPaint.setStyle(Paint.Style.STROKE);
            setClickable(true);
            setFocusable(true);
            setMinimumHeight(dp(224));
        }

        void setColor(int color) { Color.colorToHSV(color, hsv); invalidate(); }
        int getColor() { return Color.HSVToColor(hsv); }
        void setListener(Listener listener) { this.listener = listener; }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(resolveSize(dp(300), widthMeasureSpec), resolveSize(dp(224), heightMeasureSpec));
        }

        @Override
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            float inset = dp(4), hueHeight = dp(44), gap = dp(14);
            plane.set(inset, inset, width - inset, Math.max(inset, height - inset - hueHeight - gap));
            hue.set(inset, plane.bottom + gap, width - inset, height - inset);
            valueShader = new LinearGradient(plane.left, plane.top, plane.left, plane.bottom,
                    Color.WHITE, Color.BLACK, Shader.TileMode.CLAMP);
            hueShader = new LinearGradient(hue.left, hue.top, hue.right, hue.top,
                    HUE_COLORS, null, Shader.TileMode.CLAMP);
            planeShader = null;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            try {
                if (valueShader == null || hueShader == null) return;
                hueScratch[0] = hsv[0];
                int hueColor = Color.HSVToColor(hueScratch);
                if (planeShader == null || cachedHueColor != hueColor) {
                    Shader sat = new LinearGradient(plane.left, plane.top, plane.right, plane.top,
                            Color.WHITE, hueColor, Shader.TileMode.CLAMP);
                    planeShader = new ComposeShader(sat, valueShader, PorterDuff.Mode.MULTIPLY);
                    cachedHueColor = hueColor;
                }
                paint.setShader(planeShader);
                canvas.drawRoundRect(plane, dp(12), dp(12), paint);
                paint.setShader(hueShader);
                canvas.drawRoundRect(hue, dp(12), dp(12), paint);
                paint.setShader(null);

                drawIndicator(canvas, plane.left + hsv[1] * plane.width(),
                        plane.top + (1f - hsv[2]) * plane.height(), dp(10));
                drawIndicator(canvas, hue.left + (hsv[0] / 360f) * hue.width(), hue.centerY(), dp(11));
            } catch (Throwable throwable) {
                paint.setShader(null);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            try {
                if (!isEnabled()) return false;
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        draggingHue = hue.contains(event.getX(), event.getY());
                        draggingPlane = plane.contains(event.getX(), event.getY());
                        if (!draggingHue && !draggingPlane) return false;
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                        update(event);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        update(event);
                        return true;
                    case MotionEvent.ACTION_UP:
                        update(event);
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                        performClick();
                        return true;
                    case MotionEvent.ACTION_CANCEL:
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                        return true;
                    default:
                        return super.onTouchEvent(event);
                }
            } catch (Throwable ignored) {
                return false;
            }
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }

        private void update(MotionEvent event) {
            if (draggingHue && hue.width() > 0.0f) {
                hsv[0] = RamblerWaveformPrimitives.clamp((event.getX() - hue.left) / hue.width(), 0f, 1f) * 360f;
            } else if (draggingPlane && plane.width() > 0.0f && plane.height() > 0.0f) {
                hsv[1] = RamblerWaveformPrimitives.clamp((event.getX() - plane.left) / plane.width(), 0f, 1f);
                hsv[2] = 1f - RamblerWaveformPrimitives.clamp((event.getY() - plane.top) / plane.height(), 0f, 1f);
            }
            invalidate();
            if (listener != null) {
                runSafely("notify color listener", () -> listener.onColorChanged(getColor()));
            }
        }

        private void drawIndicator(Canvas canvas, float x, float y, float radius) {
            indicatorPaint.setStrokeWidth(dp(4));
            indicatorPaint.setColor(Color.BLACK);
            canvas.drawCircle(x, y, radius, indicatorPaint);
            indicatorPaint.setStrokeWidth(dp(2));
            indicatorPaint.setColor(Color.WHITE);
            canvas.drawCircle(x, y, radius, indicatorPaint);
        }

        private int dp(int value) { return Math.round(value * density); }
    }
}
