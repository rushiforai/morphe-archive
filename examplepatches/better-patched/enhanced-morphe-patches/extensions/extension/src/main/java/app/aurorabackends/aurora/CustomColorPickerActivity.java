package app.aurorabackends.aurora;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

/**
 * LocalSend-style custom accent color picker bottom sheet with curated presets and live HEX code input.
 */
public final class CustomColorPickerActivity extends Activity {
    private static final int PRESET_COLUMNS = 5;

    private FrameLayout scrimView;
    private LinearLayout sheetView;
    private boolean dismissing;

    private boolean dark;
    private boolean amoled;
    private boolean russian;

    private int sheetBg;
    private int cardBg;
    private int cardBorder;
    private int textPrimary;
    private int textSecondary;
    private int inputBg;
    private int defaultAccentColor;

    private int currentArgb;
    private int[] presetColors;
    private String[] presetNames;
    private FrameLayout[] swatchFrames;

    private View headerPreviewDot;
    private TextView headerColorName;
    private TextView headerColorHex;
    private View hexPreviewDot;
    private EditText hexInput;
    private TextView hexErrorView;
    private TextView applyHexBtn;
    private TextView resetBtn;
    private TextView doneBtn;
    private boolean suppressWatcher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        configureWindow();

        russian = AuroraBridge.isRussian(this);
        dark = AuroraBridge.isDarkUi(this);
        amoled = AuroraBridge.isCurrentThemeAmoled();
        resolveSurfaceColors();

        presetColors = AuroraBridge.getPresetAccentColors();
        presetNames = AuroraBridge.getPresetAccentNames(this);
        currentArgb = AuroraBridge.getCustomAccentArgb();

        setContentView(buildRootView());
        updateSelectionUi(true);
        animateSheetIn();
    }

    private void configureWindow() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        );
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
        } else {
            window.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            );
        }
    }

    private void resolveSurfaceColors() {
        defaultAccentColor = resolveSystemAccent();
        if (dark) {
            sheetBg = amoled ? 0xFF0E0E0E : 0xFF1C1B1F;
            cardBg = amoled ? 0xFF17171A : 0xFF26242C;
            cardBorder = amoled ? 0xFF2A2A2E : 0xFF3A3742;
            inputBg = amoled ? 0xFF121214 : 0xFF1E1C22;
            textPrimary = 0xFFF3F3F5;
            textSecondary = 0xFFA5A5AD;
        } else {
            sheetBg = 0xFFFFFFFF;
            cardBg = 0xFFF5F6FA;
            cardBorder = 0xFFE2E4EC;
            inputBg = 0xFFF1F3F8;
            textPrimary = 0xFF1A1B20;
            textSecondary = 0xFF636671;
        }
    }

    private int resolveSystemAccent() {
        if (Build.VERSION.SDK_INT >= 31 && AuroraBridge.isDynamicColorsEnabled(this)) {
            try {
                return getColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600);
            } catch (Throwable ignored) {
                // Fall back below.
            }
        }
        return dark ? 0xFF8AB4F8 : 0xFF1A73E8;
    }

    private int activeAccentForUi() {
        return currentArgb != 0 ? currentArgb : defaultAccentColor;
    }

    private View buildRootView() {
        scrimView = new FrameLayout(this);
        scrimView.setLayoutParams(new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        scrimView.setBackgroundColor(dark ? 0xA8000000 : 0x7A000000);
        scrimView.setAlpha(0f);
        scrimView.setOnClickListener(v -> animateDismiss());

        sheetView = new LinearLayout(this);
        sheetView.setOrientation(LinearLayout.VERTICAL);
        sheetView.setClickable(true);
        sheetView.setFocusable(true);
        sheetView.setBackground(makeTopRoundedShape(sheetBg, cardBorder, 26));
        if (Build.VERSION.SDK_INT >= 21) {
            sheetView.setElevation(dp(18));
        }

        int maxWidth = dp(520);
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
            Math.min(screenWidth, maxWidth),
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        sheetLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        scrimView.addView(sheetView, sheetLp);

        scrimView.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                int navBottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                int imeBottom = insets.getInsets(WindowInsets.Type.ime()).bottom;
                bottom = Math.max(navBottom, imeBottom);
            } else {
                bottom = insets.getSystemWindowInsetBottom();
            }
            sheetView.setPadding(0, dp(10), 0, Math.max(dp(16), bottom + dp(12)));
            return insets;
        });

        // Drag handle
        View handle = new View(this);
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(40), dp(4));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.bottomMargin = dp(12);
        handle.setBackground(makeRoundedShape(dark ? 0xFF4A4A52 : 0xFFD2D4DC, 0, 2));
        sheetView.addView(handle, handleLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), 0, dp(20), dp(4));

        // Title
        TextView titleView = new TextView(this);
        titleView.setText(russian ? "Акцентный цвет" : "Accent color");
        titleView.setTextColor(textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        titleLp.bottomMargin = dp(14);
        content.addView(titleView, titleLp);

        // Live preview card
        content.addView(buildPreviewCard());

        // Presets label
        TextView presetsLabel = new TextView(this);
        presetsLabel.setText(russian ? "Готовые цвета" : "Color presets");
        presetsLabel.setTextColor(textSecondary);
        presetsLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        presetsLabel.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams presetsLabelLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        presetsLabelLp.topMargin = dp(16);
        presetsLabelLp.bottomMargin = dp(10);
        content.addView(presetsLabel, presetsLabelLp);

        // Preset color swatch grid (5 columns x 3 rows)
        content.addView(buildPresetGrid());

        // Custom HEX section
        TextView hexLabel = new TextView(this);
        hexLabel.setText(russian ? "Свой HEX-код" : "Custom HEX code");
        hexLabel.setTextColor(textSecondary);
        hexLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        hexLabel.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams hexLabelLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        hexLabelLp.topMargin = dp(16);
        hexLabelLp.bottomMargin = dp(8);
        content.addView(hexLabel, hexLabelLp);

        content.addView(buildHexInputRow());

        hexErrorView = new TextView(this);
        hexErrorView.setTextColor(0xFFEF5350);
        hexErrorView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hexErrorView.setVisibility(View.GONE);
        LinearLayout.LayoutParams errLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        errLp.topMargin = dp(6);
        content.addView(hexErrorView, errLp);

        // Bottom buttons
        content.addView(buildBottomButtons());

        scroll.addView(content);
        sheetView.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return scrimView;
    }

    private View buildPreviewCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(makeRoundedShape(cardBg, cardBorder, 16));

        headerPreviewDot = new View(this);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        dotLp.rightMargin = dp(12);
        card.addView(headerPreviewDot, dotLp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);

        headerColorName = new TextView(this);
        headerColorName.setTextColor(textPrimary);
        headerColorName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        headerColorName.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(headerColorName);

        headerColorHex = new TextView(this);
        headerColorHex.setTextColor(textSecondary);
        headerColorHex.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        texts.addView(headerColorHex);

        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private View buildPresetGrid() {
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);

        int count = presetColors.length;
        swatchFrames = new FrameLayout[count];
        int rows = (count + PRESET_COLUMNS - 1) / PRESET_COLUMNS;

        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            if (r > 0) {
                rowLp.topMargin = dp(10);
            }
            for (int c = 0; c < PRESET_COLUMNS; c++) {
                int idx = r * PRESET_COLUMNS + c;
                FrameLayout cell = new FrameLayout(this);
                LinearLayout.LayoutParams cellLp = new LinearLayout.LayoutParams(
                    0,
                    dp(50),
                    1f
                );
                if (idx < count) {
                    final int color = presetColors[idx];
                    FrameLayout swatch = new FrameLayout(this);
                    FrameLayout.LayoutParams swLp = new FrameLayout.LayoutParams(dp(44), dp(44));
                    swLp.gravity = Gravity.CENTER;
                    cell.addView(swatch, swLp);

                    TextView check = new TextView(this);
                    check.setGravity(Gravity.CENTER);
                    check.setText("\u2713");
                    check.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                    check.setTypeface(Typeface.DEFAULT_BOLD);
                    check.setTag("check");
                    swatch.addView(check, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    ));

                    swatch.setOnClickListener(v -> selectColor(color, true));
                    swatchFrames[idx] = swatch;
                }
                row.addView(cell, cellLp);
            }
            grid.addView(row, rowLp);
        }
        return grid;
    }

    private View buildHexInputRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(6), dp(8), dp(6));
        row.setBackground(makeRoundedShape(inputBg, cardBorder, 14));

        hexPreviewDot = new View(this);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(26), dp(26));
        dotLp.rightMargin = dp(10);
        row.addView(hexPreviewDot, dotLp);

        hexInput = new EditText(this);
        hexInput.setBackground(null);
        hexInput.setTextColor(textPrimary);
        hexInput.setHintTextColor(textSecondary);
        hexInput.setHint("#1E88E5");
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        hexInput.setTypeface(Typeface.MONOSPACE);
        hexInput.setSingleLine(true);
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hexInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9)});
        hexInput.setPadding(0, dp(6), dp(8), dp(6));

        hexInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                applyTypedHex();
                return true;
            }
            return false;
        });

        hexInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (suppressWatcher) {
                    return;
                }
                hexErrorView.setVisibility(View.GONE);
                Integer parsed = AuroraBridge.parseHexColor(s != null ? s.toString() : null);
                updateHexDot(parsed != null ? parsed : activeAccentForUi(), parsed != null);
            }
        });

        row.addView(hexInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        applyHexBtn = new TextView(this);
        applyHexBtn.setText(russian ? "Применить" : "Apply");
        applyHexBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        applyHexBtn.setTypeface(Typeface.DEFAULT_BOLD);
        applyHexBtn.setPadding(dp(14), dp(8), dp(14), dp(8));
        applyHexBtn.setOnClickListener(v -> applyTypedHex());
        row.addView(applyHexBtn);

        return row;
    }

    private View buildBottomButtons() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        barLp.topMargin = dp(18);

        resetBtn = new TextView(this);
        resetBtn.setText(russian ? "По умолчанию" : "Default");
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        resetBtn.setOnClickListener(v -> selectColor(0, true));
        bar.addView(resetBtn);

        View spacer = new View(this);
        bar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        doneBtn = new TextView(this);
        doneBtn.setText(russian ? "Готово" : "Done");
        doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        doneBtn.setTypeface(Typeface.DEFAULT_BOLD);
        doneBtn.setPadding(dp(22), dp(10), dp(22), dp(10));
        doneBtn.setOnClickListener(v -> animateDismiss());
        bar.addView(doneBtn);

        return bar;
    }

    private void selectColor(int argb, boolean updateEditText) {
        currentArgb = argb == 0 ? 0 : (0xFF000000 | (argb & 0xFFFFFF));
        AuroraBridge.setCustomAccentColor(this, currentArgb);
        hexErrorView.setVisibility(View.GONE);
        updateSelectionUi(updateEditText);
    }

    private void applyTypedHex() {
        hideKeyboard();
        String text = hexInput.getText() != null ? hexInput.getText().toString() : "";
        if (text.trim().isEmpty()) {
            selectColor(0, true);
            return;
        }
        Integer parsed = AuroraBridge.parseHexColor(text);
        if (parsed == null) {
            hexErrorView.setText(russian
                ? "Введите корректный HEX-цвет, например #1E88E5"
                : "Enter a valid HEX color code, e.g. #1E88E5");
            hexErrorView.setVisibility(View.VISIBLE);
            return;
        }
        selectColor(parsed, true);
    }

    private void updateSelectionUi(boolean syncEditText) {
        int activeAccent = activeAccentForUi();
        int onActive = AuroraBridge.relativeLuminance(activeAccent) > 0.36 ? 0xFF141518 : 0xFFFFFFFF;

        // Preview card
        GradientDrawable previewBg = new GradientDrawable();
        previewBg.setShape(GradientDrawable.OVAL);
        previewBg.setColor(activeAccent);
        previewBg.setStroke(dp(2), cardBorder);
        headerPreviewDot.setBackground(previewBg);

        if (currentArgb == 0) {
            headerColorName.setText(russian ? "По умолчанию" : "Default");
            headerColorHex.setText(russian
                ? "Используется системный / стандартный акцент"
                : "Using system / theme default accent");
        } else {
            String presetTitle = findPresetName(currentArgb);
            String hex = AuroraBridge.formatHexColor(currentArgb);
            headerColorName.setText(presetTitle != null ? presetTitle : (russian ? "Свой цвет" : "Custom color"));
            headerColorHex.setText(hex);
        }

        // Preset swatch rings + checkmarks
        for (int i = 0; i < swatchFrames.length; i++) {
            FrameLayout swatch = swatchFrames[i];
            if (swatch == null) {
                continue;
            }
            int color = presetColors[i];
            boolean selected = currentArgb != 0 && (currentArgb & 0xFFFFFF) == (color & 0xFFFFFF);

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(color);
            if (selected) {
                circle.setStroke(dp(3), textPrimary);
            } else {
                circle.setStroke(dp(1), dark ? 0x33FFFFFF : 0x22000000);
            }
            swatch.setBackground(makeCircleRipple(circle, color));
            swatch.setScaleX(selected ? 1.08f : 1.0f);
            swatch.setScaleY(selected ? 1.08f : 1.0f);

            TextView check = (TextView) swatch.findViewWithTag("check");
            if (check != null) {
                check.setVisibility(selected ? View.VISIBLE : View.GONE);
                check.setTextColor(AuroraBridge.relativeLuminance(color) > 0.36 ? 0xFF141518 : 0xFFFFFFFF);
            }
        }

        // Sync HEX input text
        if (syncEditText) {
            suppressWatcher = true;
            String hexText = currentArgb != 0 ? AuroraBridge.formatHexColor(currentArgb) : "";
            hexInput.setText(hexText);
            hexInput.setSelection(hexText.length());
            suppressWatcher = false;
        }
        updateHexDot(activeAccent, currentArgb != 0);

        // Action pills tinted with active accent
        GradientDrawable applyBg = makeRoundedShape(activeAccent, 0, 10);
        applyHexBtn.setBackground(makePillRipple(applyBg, activeAccent));
        applyHexBtn.setTextColor(onActive);

        GradientDrawable resetBg = makeRoundedShape(cardBg, cardBorder, 20);
        resetBtn.setBackground(makePillRipple(resetBg, activeAccent));
        resetBtn.setTextColor(currentArgb != 0 ? textPrimary : textSecondary);
        resetBtn.setAlpha(currentArgb != 0 ? 1.0f : 0.6f);

        GradientDrawable doneBg = makeRoundedShape(activeAccent, 0, 20);
        doneBtn.setBackground(makePillRipple(doneBg, activeAccent));
        doneBtn.setTextColor(onActive);
    }

    private void updateHexDot(int color, boolean isExplicit) {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(isExplicit ? color : Color.TRANSPARENT);
        dot.setStroke(dp(2), isExplicit ? cardBorder : textSecondary);
        hexPreviewDot.setBackground(dot);
    }

    private String findPresetName(int argb) {
        for (int i = 0; i < presetColors.length; i++) {
            if ((presetColors[i] & 0xFFFFFF) == (argb & 0xFFFFFF)) {
                return presetNames[i];
            }
        }
        return null;
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && hexInput != null) {
            imm.hideSoftInputFromWindow(hexInput.getWindowToken(), 0);
        }
    }

    private GradientDrawable makeRoundedShape(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(dp(radiusDp));
        gd.setColor(fillColor);
        if (strokeColor != 0) {
            gd.setStroke(dp(1), strokeColor);
        }
        return gd;
    }

    private GradientDrawable makeTopRoundedShape(int fillColor, int strokeColor, int radiusDp) {
        float r = dp(radiusDp);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        gd.setColor(fillColor);
        if (strokeColor != 0) {
            gd.setStroke(dp(1), strokeColor);
        }
        return gd;
    }

    private android.graphics.drawable.Drawable makeCircleRipple(GradientDrawable content, int color) {
        if (Build.VERSION.SDK_INT >= 21) {
            int ripple = (dark ? 0x44FFFFFF : 0x33000000);
            return new RippleDrawable(ColorStateList.valueOf(ripple), content, content);
        }
        return content;
    }

    private android.graphics.drawable.Drawable makePillRipple(GradientDrawable content, int accent) {
        if (Build.VERSION.SDK_INT >= 21) {
            int ripple = (accent & 0x00FFFFFF) | 0x33000000;
            return new RippleDrawable(ColorStateList.valueOf(ripple), content, content);
        }
        return content;
    }

    private void animateSheetIn() {
        scrimView.animate()
            .alpha(1f)
            .setDuration(200)
            .setInterpolator(new DecelerateInterpolator())
            .start();
        sheetView.setTranslationY(dp(260));
        sheetView.animate()
            .translationY(0f)
            .setDuration(230)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }

    private void animateDismiss() {
        if (dismissing) {
            return;
        }
        dismissing = true;
        hideKeyboard();
        scrimView.animate().alpha(0f).setDuration(160).start();
        sheetView.animate()
            .translationY(sheetView.getHeight() > 0 ? sheetView.getHeight() : dp(300))
            .setDuration(180)
            .withEndAction(() -> {
                finish();
                overridePendingTransition(0, 0);
            })
            .start();
    }

    @Override
    public void onBackPressed() {
        animateDismiss();
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            getResources().getDisplayMetrics()
        ));
    }
}
