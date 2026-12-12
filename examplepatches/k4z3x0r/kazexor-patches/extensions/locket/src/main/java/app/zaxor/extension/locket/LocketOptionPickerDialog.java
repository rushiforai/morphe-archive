/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketOptionPickerDialog.java
// Java / Android API 26+ / Locket-styled bottom-sheet picker for numeric presets, custom values, emojis, and log modes

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Compact Locket-styled modal sheet shown when the user taps a numeric, emoji, or logging-mode
 * option row in {@link LocketPatchesDialog}, offering one-tap presets, validated custom input,
 * per-option reset, gesture-bar/IME inset clearance, and swipe-to-dismiss.
 */
final class LocketOptionPickerDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final LocketPatchOption option;
    private final boolean logModePicker;
    private final boolean languagePicker;
    private final Runnable onValueSaved;

    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    LocketOptionPickerDialog(
            Activity activity,
            LocketTheme theme,
            LocketPatchOption option,
            Runnable onValueSaved
    ) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        this.option = option;
        this.logModePicker = false;
        this.languagePicker = false;
        this.onValueSaved = onValueSaved;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    private LocketOptionPickerDialog(
            Activity activity,
            LocketTheme theme,
            boolean languagePicker,
            Runnable onValueSaved
    ) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        this.option = null;
        this.logModePicker = !languagePicker;
        this.languagePicker = languagePicker;
        this.onValueSaved = onValueSaved;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    static LocketOptionPickerDialog forLogMode(
            Activity activity,
            LocketTheme theme,
            Runnable onValueSaved
    ) {
        return new LocketOptionPickerDialog(activity, theme, false, onValueSaved);
    }

    static LocketOptionPickerDialog forLanguage(
            Activity activity,
            LocketTheme theme,
            Runnable onValueSaved
    ) {
        return new LocketOptionPickerDialog(activity, theme, true, onValueSaved);
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(LocketTheme.COLOR_BACKDROP));
        }
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(48));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(190L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    @SuppressWarnings("deprecation")
    private static int legacyTopInset(WindowInsets insets) {
        return insets.getSystemWindowInsetTop();
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(72);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets sys = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                topInset = sys.top;
                bottomInset = sys.bottom;
            } else {
                topInset = legacyTopInset(insets);
                bottomInset = legacyBottomInset(insets);
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) sheet.getLayoutParams();
            lp.topMargin = topInset + theme.dp(48);
            sheet.setLayoutParams(lp);
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());
        dragHandle.addView(buildHeader());
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout body = new LinearLayout(hostActivity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(24));

        if (languagePicker) {
            LinearLayout langCard = ui.buildCard();
            LocketI18n.Language current = LocketPatchesSettings.getLanguage();
            for (LocketI18n.Language lang : LocketI18n.Language.values()) {
                addLanguageRow(langCard, lang, lang == current);
            }
            ui.addSection(body, LocketI18n.tr("CHỌN NGÔN NGỮ", "SELECT LANGUAGE"), langCard);
        } else if (logModePicker) {
            LinearLayout modeCard = ui.buildCard();
            LocketPatchesLogger.LogMode current = LocketPatchesSettings.getLogMode();
            for (LocketPatchesLogger.LogMode mode : LocketPatchesLogger.LogMode.values()) {
                addLogModeRow(modeCard, mode, mode == current);
            }
            ui.addSection(body, LocketI18n.tr("MỨC GHI NHẬT KÝ", "LOGGING LEVEL"), modeCard);
        } else {
            boolean matchedPreset = false;
            boolean native223Host = LocketLifecycle.isNative223Host();
            int effectiveMax = option.effectiveMaxValue(native223Host);
            LocketPatchOption.Preset[] effectivePresets = option.effectivePresets(native223Host);
            // 1. Presets card
            if (effectivePresets.length > 0) {
                LinearLayout presetCard = ui.buildCard();
                String currentRaw = option.isNumeric()
                        ? Integer.toString(Math.min(LocketPatchesSettings.getOptionInt(option), effectiveMax))
                        : LocketPatchesSettings.getOptionString(option);

                for (LocketPatchOption.Preset preset : effectivePresets) {
                    boolean selected = preset.value.equals(currentRaw);
                    if (selected) {
                        matchedPreset = true;
                    }
                    addPresetRow(presetCard, preset, selected);
                }
                ui.addSection(body, LocketI18n.tr("MẪU CÓ SẴN", "PRESETS"), presetCard);
            }

            // 2. Custom input card (numeric range, emoji text, or custom zoom stops; omitted for PRESET_CHOICE)
            if (option.isNumeric()
                    || option.type == LocketPatchOption.Type.EMOJI_TEXT
                    || option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
                LinearLayout customCard = ui.buildCard();
                customCard.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));
                String activeSuffix = matchedPreset ? "" : LocketI18n.tr(" · ĐANG DÙNG", " · ACTIVE");
                if (option.isNumeric()) {
                    buildCustomNumberSection(customCard, effectiveMax);
                    String u = LocketI18n.unitLabel(option.unit);
                    ui.addSection(
                            body,
                            LocketI18n.tr("TÙY CHỈNH", "CUSTOM") + " (" + option.minValue + "–" + effectiveMax
                                    + (u.isEmpty() ? "" : " " + u) + ")" + activeSuffix,
                            customCard
                    );
                } else if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
                    buildCustomZoomStopsSection(customCard);
                    ui.addSection(body, LocketI18n.tr("MỨC ZOOM TÙY CHỈNH (2–8)", "CUSTOM STOPS (2–8)") + activeSuffix, customCard);
                } else {
                    buildCustomEmojiSection(customCard);
                    ui.addSection(body, LocketI18n.tr("EMOJI TÙY CHỈNH (1–9)", "CUSTOM EMOJIS (1–9)") + activeSuffix, customCard);
                }
            }
        }

        scroll.addView(body);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(10));

        LinearLayout titles = new LinearLayout(hostActivity);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        titles.setPadding(0, 0, theme.dp(10), 0);

        TextView title = new TextView(hostActivity);
        title.setText(languagePicker
                ? LocketI18n.tr("Ngôn ngữ giao diện", "Interface language")
                : (logModePicker
                        ? LocketI18n.tr("Nhật ký chẩn đoán", "Diagnostic logging")
                        : LocketI18n.optionTitle(option)));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(theme.fontBold);
        titles.addView(title);

        TextView subtitle = new TextView(hostActivity);
        subtitle.setText(languagePicker
                ? app.zaxor.aurora.AuroraI18n.t(LocketI18n.isVietnamese() ? app.zaxor.aurora.AuroraI18n.LANG_VI
                        : (LocketI18n.isTurkish() ? app.zaxor.aurora.AuroraI18n.LANG_TR : app.zaxor.aurora.AuroraI18n.LANG_EN),
                        "Switch immediately between Vietnamese, Turkish, English, or System Auto",
                        "Chuyển ngay giữa Tiếng Việt, Türkçe, English hoặc Tự động theo máy",
                        "Türkçe, İngilizce, Vietnamca veya Sistem Otomatik arasında anında geçiş yapın"
                )
                : (logModePicker
                        ? LocketI18n.tr(
                                "Chọn mức lưu nhật ký lỗi & sự cố cục bộ — có tác dụng ngay lập tức",
                                "Choose how much local bug & crash info to record — takes effect immediately"
                        )
                        : LocketI18n.optionSubtitle(option)));
        subtitle.setTextColor(LocketTheme.COLOR_WHITE_60);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subtitle.setTypeface(theme.fontMedium);
        subtitle.setPadding(0, theme.dp(2), 0, 0);
        titles.addView(subtitle);

        header.addView(titles);

        if (!logModePicker && !languagePicker && LocketPatchesSettings.isOptionModified(option)) {
            TextView resetBtn = new TextView(hostActivity);
            resetBtn.setText(LocketI18n.tr("Đặt lại", "Reset"));
            resetBtn.setTextColor(LocketTheme.COLOR_GOLD_LIGHT);
            resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            resetBtn.setTypeface(theme.fontBold);
            resetBtn.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
            resetBtn.setBackground(theme.buildValueChipBackground());
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            resetLp.rightMargin = theme.dp(8);
            resetBtn.setLayoutParams(resetLp);
            resetBtn.setOnClickListener(v -> {
                LocketPatchesSettings.resetOptionToDefault(hostActivity, option);
                notifySavedAndDismiss();
            });
            header.addView(resetBtn);
        }

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(14));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);

        return header;
    }

    private void addLanguageRow(LinearLayout card, final LocketI18n.Language lang, boolean selected) {
        addPickerDivider(card);

        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> {
            LocketPatchesSettings.setLanguage(hostActivity, lang);
            app.zaxor.aurora.AuroraConfig.setLanguageMode(hostActivity, lang.id);
            notifySavedAndDismiss();
        });

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        TextView label = new TextView(hostActivity);
        label.setText(lang.pickerLabel());
        label.setTextColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
        textCol.addView(label);

        TextView desc = new TextView(hostActivity);
        desc.setText(lang.pickerDescription());
        desc.setTextColor(LocketTheme.COLOR_WHITE_60);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        desc.setTypeface(theme.fontMedium);
        desc.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(desc);

        row.addView(textCol);

        if (selected) {
            row.addView(buildSelectionIndicator());
        }

        card.addView(row);
    }

    private void addLogModeRow(LinearLayout card, final LocketPatchesLogger.LogMode mode, boolean selected) {
        addPickerDivider(card);

        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> {
            LocketPatchesSettings.setLogMode(hostActivity, mode);
            notifySavedAndDismiss();
        });

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        textCol.setPadding(0, 0, theme.dp(10), 0);

        TextView label = new TextView(hostActivity);
        label.setText(LocketI18n.logModeLabel(mode));
        label.setTextColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
        textCol.addView(label);

        TextView desc = new TextView(hostActivity);
        desc.setText(LocketI18n.logModeDescription(mode));
        desc.setTextColor(LocketTheme.COLOR_WHITE_60);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        desc.setTypeface(theme.fontMedium);
        desc.setPadding(0, theme.dp(2), 0, 0);
        textCol.addView(desc);

        row.addView(textCol);

        if (selected) {
            row.addView(buildSelectionIndicator());
        }

        card.addView(row);
    }

    private void addPresetRow(LinearLayout card, LocketPatchOption.Preset preset, boolean selected) {
        addPickerDivider(card);

        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        row.setBackground(theme.buildRowRipple());
        row.setOnClickListener(v -> {
            if (option.isNumeric()) {
                try {
                    int parsed = Integer.parseInt(preset.value);
                    LocketPatchesSettings.setOptionInt(hostActivity, option, parsed);
                } catch (NumberFormatException ignored) {
                    return;
                }
            } else if (option.type == LocketPatchOption.Type.EMOJI_TEXT
                    || option.type == LocketPatchOption.Type.PRESET_CHOICE
                    || option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
                LocketPatchesSettings.setOptionString(hostActivity, option, preset.value);
            }
            notifySavedAndDismiss();
        });

        TextView label = new TextView(hostActivity);
        label.setText(LocketI18n.presetLabel(option, preset));
        label.setTextColor(selected ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        label.setTypeface(selected ? theme.fontBold : theme.fontSemibold);
        label.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        label.setPadding(0, 0, theme.dp(10), 0);
        row.addView(label);

        if (selected) {
            row.addView(buildSelectionIndicator());
        }

        card.addView(row);
    }

    private View buildSelectionIndicator() {
        ImageView checkIcon = ui.buildTintedIcon("ic_checkmark", LocketTheme.COLOR_GOLD, theme.dp(18));
        if (checkIcon != null) {
            return checkIcon;
        }
        return ui.buildPill(LocketI18n.tr("ĐANG DÙNG", "ACTIVE"), LocketTheme.COLOR_GOLD_TINT, LocketTheme.COLOR_GOLD);
    }

    private void addPickerDivider(LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        View divider = new View(hostActivity);
        divider.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.leftMargin = theme.dp(16);
        divLp.rightMargin = theme.dp(16);
        divider.setLayoutParams(divLp);
        card.addView(divider);
    }

    private void buildCustomNumberSection(LinearLayout container, int effectiveMax) {
        LinearLayout inputRow = new LinearLayout(hostActivity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        int initialVal = Math.min(LocketPatchesSettings.getOptionInt(option), effectiveMax);
        EditText input = buildStyledInput(
                Integer.toString(initialVal),
                option.minValue + "–" + effectiveMax,
                option.minValue < 0
                        ? (InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED)
                        : InputType.TYPE_CLASS_NUMBER
        );
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputLp.rightMargin = theme.dp(10);
        input.setLayoutParams(inputLp);
        inputRow.addView(input);

        TextView saveBtn = buildSaveButton();
        inputRow.addView(saveBtn);
        container.addView(inputRow);

        TextView errorView = buildValidationLabel();
        container.addView(errorView);

        Runnable validate = () -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) {
                setError(errorView, saveBtn, LocketI18n.tr(
                        "Nhập một số từ " + option.minValue + " đến " + effectiveMax + ".",
                        "Enter a number between " + option.minValue + " and " + effectiveMax + "."
                ));
                return;
            }
            try {
                int val = Integer.parseInt(text);
                if (val < option.minValue || val > effectiveMax) {
                    setError(errorView, saveBtn, LocketI18n.tr(
                            "Giá trị phải nằm trong khoảng " + option.minValue + "–" + effectiveMax + ".",
                            "Must be between " + option.minValue + " and " + effectiveMax + "."
                    ));
                } else {
                    clearError(errorView, saveBtn);
                }
            } catch (NumberFormatException ex) {
                setError(errorView, saveBtn, LocketI18n.tr("Hãy nhập số nguyên hợp lệ.", "Enter a valid whole number."));
            }
        };

        input.addTextChangedListener(new SimpleTextWatcher(validate));
        saveBtn.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            try {
                int val = Integer.parseInt(text);
                if (val < option.minValue || val > effectiveMax) {
                    validate.run();
                    return;
                }
                LocketPatchesSettings.setOptionInt(hostActivity, option, val);
                notifySavedAndDismiss();
            } catch (NumberFormatException ex) {
                validate.run();
            }
        });
    }

    private void buildCustomEmojiSection(LinearLayout container) {
        LinearLayout inputRow = new LinearLayout(hostActivity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        EditText input = buildStyledInput(
                LocketPatchesSettings.getOptionString(option),
                LocketI18n.tr("vd: ❤️ 🔥 😂 😭 💀", "e.g. ❤️ 🔥 😂 😭 💀"),
                InputType.TYPE_CLASS_TEXT
        );
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputLp.rightMargin = theme.dp(10);
        input.setLayoutParams(inputLp);
        inputRow.addView(input);

        TextView saveBtn = buildSaveButton();
        inputRow.addView(saveBtn);
        container.addView(inputRow);

        TextView errorView = buildValidationLabel();
        container.addView(errorView);

        Runnable validate = () -> {
            String err = LocketEmojiParser.validateMessage(input.getText().toString());
            if (err != null) {
                setError(errorView, saveBtn, err);
            } else {
                clearError(errorView, saveBtn);
            }
        };

        input.addTextChangedListener(new SimpleTextWatcher(validate));
        saveBtn.setOnClickListener(v -> {
            String raw = input.getText().toString();
            String err = LocketEmojiParser.validateMessage(raw);
            if (err != null) {
                setError(errorView, saveBtn, err);
                return;
            }
            LocketPatchesSettings.setOptionString(hostActivity, option, raw);
            notifySavedAndDismiss();
        });
    }

    private void buildCustomZoomStopsSection(LinearLayout container) {
        LinearLayout inputRow = new LinearLayout(hostActivity);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);

        EditText input = buildStyledInput(
                LocketPatchesSettings.getOptionString(option),
                LocketI18n.tr("vd: 0.5, 1, 3 hoặc 0.5, 1, 2, 3", "e.g. 0.5, 1, 3 or 0.5, 1, 2, 3"),
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        );
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputLp.rightMargin = theme.dp(10);
        input.setLayoutParams(inputLp);
        inputRow.addView(input);

        TextView saveBtn = buildSaveButton();
        inputRow.addView(saveBtn);
        container.addView(inputRow);

        TextView errorView = buildValidationLabel();
        container.addView(errorView);

        Runnable validate = () -> {
            String err = LocketZoomStopsParser.validateMessage(input.getText().toString());
            if (err != null) {
                setError(errorView, saveBtn, err);
            } else {
                clearError(errorView, saveBtn);
            }
        };

        input.addTextChangedListener(new SimpleTextWatcher(validate));
        saveBtn.setOnClickListener(v -> {
            String raw = input.getText().toString();
            String err = LocketZoomStopsParser.validateMessage(raw);
            if (err != null) {
                setError(errorView, saveBtn, err);
                return;
            }
            LocketPatchesSettings.setOptionString(hostActivity, option, raw);
            notifySavedAndDismiss();
        });
    }

    private EditText buildStyledInput(String initialText, String hint, int inputType) {
        EditText input = new EditText(hostActivity);
        input.setText(initialText);
        input.setSelection(initialText.length());
        input.setHint(hint);
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTypeface(theme.fontMedium);
        input.setInputType(inputType);
        input.setSingleLine(true);
        input.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_SHEET_BG);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        input.setBackground(bg);
        return input;
    }

    private TextView buildSaveButton() {
        TextView btn = new TextView(hostActivity);
        btn.setText(LocketI18n.tr("Áp dụng", "Apply"));
        btn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(theme.fontBold);
        btn.setPadding(theme.dp(16), theme.dp(10), theme.dp(16), theme.dp(10));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{LocketTheme.COLOR_GOLD_LIGHT, LocketTheme.COLOR_GOLD}
        );
        bg.setCornerRadius(theme.dp(12));
        btn.setBackground(bg);
        return btn;
    }

    private TextView buildValidationLabel() {
        TextView label = new TextView(hostActivity);
        label.setTextColor(LocketTheme.COLOR_DANGER);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        label.setTypeface(theme.fontMedium);
        label.setPadding(theme.dp(2), theme.dp(6), theme.dp(2), 0);
        label.setVisibility(View.GONE);
        return label;
    }

    private static void setError(TextView errorView, TextView saveBtn, String message) {
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
        saveBtn.setAlpha(0.45f);
        saveBtn.setEnabled(false);
    }

    private static void clearError(TextView errorView, TextView saveBtn) {
        errorView.setVisibility(View.GONE);
        saveBtn.setAlpha(1.0f);
        saveBtn.setEnabled(true);
    }

    private void notifySavedAndDismiss() {
        if (onValueSaved != null) {
            onValueSaved.run();
        }
        dismiss();
    }

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(96);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = false;
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    float dy = event.getRawY() - dragStartRawY;
                    if (dy > theme.dp(6)) {
                        isDraggingSheet = true;
                    }
                    if (isDraggingSheet) {
                        sheetContainer.setTranslationY(Math.max(0f, dy));
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    isDraggingSheet = false;
                    if (dy >= dismissThreshold) {
                        sheetContainer.animate()
                                .translationY(sheetContainer.getHeight())
                                .alpha(0f)
                                .setDuration(170L)
                                .setInterpolator(new DecelerateInterpolator())
                                .withEndAction(this::dismiss)
                                .start();
                    } else {
                        sheetContainer.animate()
                                .translationY(0f)
                                .setDuration(170L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    return true;
                }
                default:
                    return false;
            }
        });
    }

    private static final class SimpleTextWatcher implements TextWatcher {
        private final Runnable onChange;

        SimpleTextWatcher(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            onChange.run();
        }
    }
}
