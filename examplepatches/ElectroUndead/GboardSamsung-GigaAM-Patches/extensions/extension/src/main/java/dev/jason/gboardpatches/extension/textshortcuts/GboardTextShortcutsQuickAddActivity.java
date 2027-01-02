package dev.jason.gboardpatches.extension.textshortcuts;

import android.app.Activity;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Lightweight translucent single-window Activity for quickly adding a Text Shortcut directly
 * over the active app from the Gboard toolbar. Using a single translucent Activity window avoids
 * the opaque black-screen flash and IME hide/show jump caused by launching full Settings.
 */
public final class GboardTextShortcutsQuickAddActivity extends Activity {
    private EditText shortcutInput;
    private boolean finishingSilently;
    private boolean imeRequestedOnFocus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        disableWindowTransition();

        boolean dark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams attrs = window.getAttributes();
            attrs.dimAmount = dark ? 0.52f : 0.36f;
            window.setAttributes(attrs);
            window.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                            | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }

        int surfaceBg = dark ? Color.parseColor("#1D1F25") : Color.parseColor("#FFFFFF");
        int surfaceStroke = dark ? Color.parseColor("#2EFFFFFF") : Color.parseColor("#1A000000");
        int textPrimary = dark ? Color.parseColor("#F1F3F4") : Color.parseColor("#191C20");
        int textSecondary = dark ? Color.parseColor("#B0B6C2") : Color.parseColor("#5A6270");
        int inputBg = dark ? Color.parseColor("#272B34") : Color.parseColor("#F2F4F8");
        int inputStroke = dark ? Color.parseColor("#3B4150") : Color.parseColor("#D5DCE6");
        int hintColor = dark ? Color.parseColor("#8890A0") : Color.parseColor("#7D8696");
        int tonalBg = dark ? Color.parseColor("#263244") : Color.parseColor("#E4EBF7");
        int tonalFg = dark ? Color.parseColor("#EDF1F7") : Color.parseColor("#141820");
        int tonalStroke = dark ? Color.parseColor("#3B4C66") : Color.parseColor("#C7D6EE");
        int cancelBg = dark ? Color.parseColor("#C62828") : Color.parseColor("#D93025");
        int saveBg = dark ? Color.parseColor("#2979FF") : Color.parseColor("#0A66FF");
        int rippleColor = dark ? Color.parseColor("#3DFFFFFF") : Color.parseColor("#26000000");

        int sidePad = dp(20);
        int vertPad = dp(16);

        FrameLayout root = new FrameLayout(this);
        root.setPadding(sidePad, vertPad, sidePad, vertPad);
        root.setOnClickListener(v -> finishSilently());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets sys = insets.getInsets(WindowInsets.Type.systemBars());
                Insets ime = insets.getInsets(WindowInsets.Type.ime());
                int bottom = Math.max(sys.bottom, ime.bottom) + vertPad;
                int top = sys.top + vertPad;
                view.setPadding(sidePad + sys.left, top, sidePad + sys.right, bottom);
                return WindowInsets.CONSUMED;
            });
        } else {
            root.setFitsSystemWindows(true);
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setFocusable(true);
        int cardPad = dp(20);
        card.setPadding(cardPad, dp(18), cardPad, dp(16));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(surfaceBg);
        cardBg.setCornerRadius(dp(26));
        cardBg.setStroke(dp(1), surfaceStroke);
        card.setBackground(cardBg);
        card.setElevation(dp(12));

        TextView titleView = new TextView(this);
        titleView.setText(text(R.string.gboard_text_shortcuts_add_title));
        titleView.setTextColor(textPrimary);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.bottomMargin = dp(14);
        card.addView(titleView, titleLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);

        TextView shortcutLabel = new TextView(this);
        shortcutLabel.setText(text(R.string.gboard_text_shortcuts_field_shortcut));
        shortcutLabel.setTextColor(textSecondary);
        shortcutLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams sLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLabelLp.bottomMargin = dp(6);
        form.addView(shortcutLabel, sLabelLp);

        shortcutInput = new EditText(this);
        shortcutInput.setSingleLine(true);
        shortcutInput.setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        shortcutInput.setHint(text(R.string.gboard_text_shortcuts_field_shortcut_hint));
        styleInput(shortcutInput, textPrimary, hintColor, inputBg, inputStroke);
        form.addView(shortcutInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView phraseLabel = new TextView(this);
        phraseLabel.setText(text(R.string.gboard_text_shortcuts_field_phrase));
        phraseLabel.setTextColor(textSecondary);
        phraseLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        LinearLayout.LayoutParams pLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLabelLp.topMargin = dp(12);
        pLabelLp.bottomMargin = dp(6);
        form.addView(phraseLabel, pLabelLp);

        EditText phraseInput = new EditText(this);
        phraseInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        phraseInput.setMinLines(2);
        phraseInput.setMaxLines(5);
        phraseInput.setGravity(Gravity.TOP | Gravity.START);
        phraseInput.setHint(text(R.string.gboard_text_shortcuts_field_phrase_hint));
        styleInput(phraseInput, textPrimary, hintColor, inputBg, inputStroke);
        form.addView(phraseInput, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int gap = dp(10);

        LinearLayout utilityRow = new LinearLayout(this);
        utilityRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams utilityRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        utilityRowLp.topMargin = dp(14);

        Button viewAllBtn = createPillButton(
                text(R.string.gboard_text_shortcuts_view_all),
                tonalBg, tonalFg, tonalStroke, rippleColor, 42);
        viewAllBtn.setOnClickListener(v -> {
            GboardTextShortcutsRuntime.openFullSettings(this);
            finishSilently();
        });
        LinearLayout.LayoutParams viewAllLp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        viewAllLp.rightMargin = gap;
        utilityRow.addView(viewAllBtn, viewAllLp);

        Button pasteBtn = createPillButton(
                text(R.string.gboard_text_shortcuts_from_clipboard),
                tonalBg, tonalFg, tonalStroke, rippleColor, 42);
        pasteBtn.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null
                        && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence clip = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
                    if (clip != null && clip.length() > 0) {
                        phraseInput.setText(clip);
                        phraseInput.setSelection(clip.length());
                    }
                }
            } catch (Throwable ignored) {
            }
        });
        utilityRow.addView(pasteBtn, new LinearLayout.LayoutParams(0, dp(42), 1f));
        form.addView(utilityRow, utilityRowLp);

        LinearLayout primaryRow = new LinearLayout(this);
        primaryRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams primaryRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        primaryRowLp.topMargin = dp(10);

        Button cancelBtn = createPillButton(
                text(R.string.gboard_patches_dialog_cancel),
                cancelBg, Color.WHITE, 0, rippleColor, 44);
        cancelBtn.setOnClickListener(v -> finishSilently());
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        cancelLp.rightMargin = gap;
        primaryRow.addView(cancelBtn, cancelLp);

        Button saveBtn = createPillButton(
                text(R.string.gboard_text_shortcuts_save),
                saveBg, Color.WHITE, 0, rippleColor, 44);
        saveBtn.setOnClickListener(v -> {
            String s = shortcutInput.getText() == null
                    ? ""
                    : shortcutInput.getText().toString().trim();
            String p = phraseInput.getText() == null ? "" : phraseInput.getText().toString();
            if (!GboardTextShortcutsSettings.isValidShortcut(s)
                    || !GboardTextShortcutsSettings.isValidPhrase(p)) {
                Toast.makeText(
                        this,
                        text(R.string.gboard_text_shortcuts_invalid),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            GboardTextShortcutsSettings.upsertEntry(this, null, s, p);
            finishSilently();
        });
        primaryRow.addView(saveBtn, new LinearLayout.LayoutParams(0, dp(44), 1f));
        form.addView(primaryRow, primaryRowLp);

        scroll.addView(form);
        card.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
        root.addView(card, cardLp);

        setContentView(root);

        shortcutInput.requestFocus();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && !imeRequestedOnFocus && shortcutInput != null) {
            imeRequestedOnFocus = true;
            shortcutInput.requestFocus();
            try {
                InputMethodManager imm =
                        (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(shortcutInput, InputMethodManager.SHOW_IMPLICIT);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (shortcutInput != null) {
            shortcutInput.requestFocus();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        finishSilently();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (!isFinishing() && !finishingSilently) {
            finishSilently();
        }
    }

    private void finishSilently() {
        if (finishingSilently) {
            return;
        }
        finishingSilently = true;
        finish();
        disableWindowTransition();
    }

    @SuppressWarnings("deprecation")
    private void disableWindowTransition() {
        try {
            overridePendingTransition(0, 0);
        } catch (Throwable ignored) {
        }
    }

    private void styleInput(
            EditText input, int textColor, int hintColor, int bgColor, int strokeColor) {
        input.setTextColor(textColor);
        input.setHintTextColor(hintColor);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(14));
        bg.setStroke(dp(1), strokeColor);
        input.setBackground(bg);
    }

    private Button createPillButton(
            String label,
            int bgColor,
            int fgColor,
            int strokeColor,
            int rippleColor,
            int heightDp) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(fgColor);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setPadding(dp(12), 0, dp(12), 0);
        button.setStateListAnimator(null);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bgColor);
        if (strokeColor != 0) {
            shape.setStroke(Math.max(1, dp(1)), strokeColor);
        }
        shape.setCornerRadius(dp(Math.max(12, heightDp / 2)));
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(rippleColor), shape, shape));
        return button;
    }

    private String text(int resId) {
        return GboardSettingsText.get(this, resId);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}
