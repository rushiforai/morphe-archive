/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * "Rename settings entry": one radio per {@link SettingsLabel#PRESETS} name plus "Custom…" with a text
 * field. Picking a radio only marks it; Save stores the name, Cancel / Back / a tap outside discard it.
 */
final class SettingsLabelDialog {
    private SettingsLabelDialog() { }

    private static final String TAG = "SettingsLabelDialog";
    private static final int ERROR_COLOR = 0xFFE5484D;

    static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onSaved) {
        new SettingsLabelDialog.State(context, darkMode, vietnamese, onSaved).open();
    }

    private static final class State {
        private final Context context;
        private final boolean dark;
        private final boolean vietnamese;
        private final Runnable onSaved;
        private final java.util.List<String> presets;
        private final int custom;
        private final int accent;
        private final RadioButton[] radios;
        private final TextView[] titles;
        /** Each title's regular typeface (Zalo or custom font), the base for the bold selected state. */
        private final Typeface[] fonts;
        private int choice;
        private Dialog dialog;
        private View field;
        private EditText input;
        private TextView error;
        private TextView count;
        private TextView save;

        State(Context context, boolean darkMode, boolean vietnamese, Runnable onSaved) {
            this.context = context;
            this.dark = darkMode;
            this.vietnamese = vietnamese;
            this.onSaved = onSaved;
            this.presets = SettingsLabel.presets(vietnamese);
            this.custom = presets.size();
            this.accent = ZaloUi.accentColor(darkMode);
            this.radios = new RadioButton[custom + 1];
            this.titles = new TextView[custom + 1];
            this.fonts = new Typeface[custom + 1];
        }

        void open() {
            String current = SettingsLabel.current(context);
            int preset = SettingsLabel.presetIndex(current, vietnamese);
            int inUse = preset >= 0 ? preset : custom;
            choice = inUse;

            dialog = new Dialog(context);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(0, dp(20), 0, dp(14));
            GradientDrawable background = new GradientDrawable();
            background.setColor(ZaloUi.dialogColor(context, dark));
            background.setCornerRadius(dp(12));
            box.setBackground(background);

            TextView heading = ZaloUi.text(context, vietnamese ? "Đổi tên mục cài đặt" : "Rename settings entry", dark);
            heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            heading.setTypeface(Typeface.create(heading.getTypeface(), Typeface.BOLD));
            heading.setPadding(dp(20), 0, dp(20), 0);
            box.addView(heading, matchWrap());
            TextView body = ZaloUi.text(context, vietnamese
                ? "Tên hiện ở dòng mục trong Cài đặt của Zalo và trên tiêu đề trang này."
                : "Shown on the entry in Zalo's Settings and as this page's title.", dark);
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            body.setTextColor(ZaloUi.secondaryText(dark));
            body.setLineSpacing(0f, 1.15f);
            body.setPadding(dp(20), 0, dp(20), 0);
            LinearLayout.LayoutParams bodyParams = matchWrap();
            bodyParams.topMargin = dp(6);
            bodyParams.bottomMargin = dp(6);
            box.addView(body, bodyParams);

            String inUseLabel = vietnamese ? "Đang dùng" : "In use";
            for (int index = 0; index < custom; index++) {
                box.addView(option(index, presets.get(index),
                    index == 0 ? (vietnamese ? "Mặc định" : "Default") : null, index == inUse ? inUseLabel : null));
            }
            box.addView(option(custom, vietnamese ? "Tùy chỉnh…" : "Custom…", null, custom == inUse ? inUseLabel : null));
            field = customField(preset >= 0 ? "" : current);
            box.addView(field, matchWrap());

            LinearLayout actions = new LinearLayout(context);
            actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            actions.setPadding(dp(20), 0, dp(20), 0);
            TextView cancel = ZaloUi.button(context, vietnamese ? "Hủy" : "Cancel", false, dark);
            cancel.setOnClickListener(view -> dialog.cancel());
            actions.addView(cancel);
            save = ZaloUi.button(context, vietnamese ? "Lưu" : "Save", true, dark);
            save.setOnClickListener(view -> save());
            LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            saveParams.leftMargin = dp(8);
            actions.addView(save, saveParams);
            LinearLayout.LayoutParams actionsParams = matchWrap();
            actionsParams.topMargin = dp(12);
            box.addView(actions, actionsParams);

            refresh();
            dialog.setContentView(box);
            Window window = dialog.getWindow();
            window.setBackgroundDrawable(new ColorDrawable(0x00000000));
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
            dialog.show();
            int width = Math.min(context.getResources().getDisplayMetrics().widthPixels - dp(48), dp(320));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        /** One radio row: the radio, the name with an optional second line, and the "In use" badge. */
        private View option(int index, String name, String note, String badge) {
            LinearLayout row = new LinearLayout(context);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(48));
            row.setPadding(dp(14), dp(4), dp(20), dp(4));
            TypedValue ripple = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)) {
                row.setBackgroundResource(ripple.resourceId);
            }
            RadioButton radio = new RadioButton(context);
            radio.setClickable(false);
            radio.setFocusable(false);
            radio.setButtonTintList(new ColorStateList(
                new int[][] { { android.R.attr.state_checked }, { } },
                new int[] { accent, ZaloUi.secondaryText(dark) }));
            row.addView(radio, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            radios[index] = radio;

            LinearLayout texts = new LinearLayout(context);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView title = ZaloUi.text(context, name, dark);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(title, matchWrap());
            titles[index] = title;
            fonts[index] = title.getTypeface();
            if (note != null) {
                TextView second = ZaloUi.text(context, note, dark);
                second.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                second.setTextColor(ZaloUi.secondaryText(dark));
                texts.addView(second, matchWrap());
            }
            LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            textsParams.leftMargin = dp(6);
            row.addView(texts, textsParams);

            if (badge != null) {
                TextView pill = ZaloUi.text(context, badge, dark);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                pill.setTextColor(accent);
                pill.setSingleLine(true);
                pill.setPadding(dp(8), dp(1), dp(8), dp(1));
                GradientDrawable fill = new GradientDrawable();
                fill.setColor((accent & 0x00FFFFFF) | 0x24000000);
                fill.setCornerRadius(dp(9));
                pill.setBackground(fill);
                LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pillParams.leftMargin = dp(8);
                row.addView(pill, pillParams);
            }
            row.setOnClickListener(view -> select(index));
            return row;
        }

        /** The text field under "Custom…", with the empty-name hint and the n/30 counter. */
        private View customField(String initial) {
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(58), 0, dp(20), dp(4));
            input = new EditText(context);
            input.setSingleLine(true);
            input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            input.setImeOptions(EditorInfo.IME_ACTION_DONE);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            input.setTextColor(ZaloUi.primaryText(context, dark));
            input.setHintTextColor(ZaloUi.secondaryText(dark));
            input.setHint(vietnamese ? "Nhập tên mới" : "Enter a new name");
            input.setBackgroundTintList(ColorStateList.valueOf(accent));
            input.setFilters(new InputFilter[] { SettingsLabelDialog::limit });
            input.setText(initial);
            input.setSelection(input.length());
            input.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }

                @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }

                @Override public void afterTextChanged(Editable text) {
                    refresh();
                }
            });
            input.setOnEditorActionListener((view, action, event) -> {
                if (action != EditorInfo.IME_ACTION_DONE) return false;
                save();
                return true;
            });
            box.addView(input, matchWrap());
            LinearLayout meta = new LinearLayout(context);
            error = ZaloUi.text(context, "", dark);
            error.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            error.setTextColor(ERROR_COLOR);
            meta.addView(error, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            count = ZaloUi.text(context, "", dark);
            count.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            count.setTextColor(ZaloUi.secondaryText(dark));
            meta.addView(count, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            box.addView(meta, matchWrap());
            return box;
        }

        private void select(int index) {
            if (choice == index) return;
            choice = index;
            refresh();
            InputMethodManager keyboard = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (index == custom) {
                input.requestFocus();
                input.setSelection(input.length());
                if (keyboard != null) input.post(() -> keyboard.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT));
            } else if (keyboard != null) {
                keyboard.hideSoftInputFromWindow(input.getWindowToken(), 0);
                input.clearFocus();
            }
        }

        /** Radios, the selected name in blue, the custom field and whether Save is allowed. */
        private void refresh() {
            for (int index = 0; index < radios.length; index++) {
                boolean selected = index == choice;
                radios[index].setChecked(selected);
                titles[index].setTextColor(selected ? accent : ZaloUi.primaryText(context, dark));
                titles[index].setTypeface(selected ? Typeface.create(fonts[index], Typeface.BOLD) : fonts[index]);
            }
            field.setVisibility(choice == custom ? View.VISIBLE : View.GONE);
            String typed = input.getText().toString();
            boolean empty = SettingsLabel.normalize(typed) == null;
            error.setText(empty ? (vietnamese ? "Nhập ít nhất 1 ký tự" : "Enter at least 1 character") : "");
            count.setText(SettingsLabel.length(typed) + "/" + SettingsLabel.MAX_LENGTH);
            boolean canSave = value() != null;
            save.setEnabled(canSave);
            save.setAlpha(canSave ? 1f : 0.4f);
        }

        /** The name Save would store, or null when "Custom…" is blank. */
        private String value() {
            return choice == custom ? SettingsLabel.normalize(input.getText().toString()) : presets.get(choice);
        }

        private void save() {
            String name = value();
            if (name == null) return;
            SettingsLabel.save(context, name);
            ZaxorLog.i(Patch.CORE, TAG, "settings label set to " + (name.equals(SettingsLabel.defaultLabel(vietnamese)) ? "default" : "custom"));
            InputMethodManager keyboard = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.hideSoftInputFromWindow(input.getWindowToken(), 0);
            dialog.dismiss();
            try {
                onSaved.run();
            } catch (RuntimeException failure) {
                ZaxorLog.e(Patch.CORE, TAG, "refresh after rename failed", failure);
            }
            Toast.makeText(context, (vietnamese ? "Đã đổi tên thành: " : "Renamed to: ") + SettingsLabel.current(context),
                Toast.LENGTH_SHORT).show();
        }

        private int dp(float value) {
            return ZaloUi.px(context, value);
        }

        private static LinearLayout.LayoutParams matchWrap() {
            return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    /**
     * Input filter: line breaks become spaces and the name stops at {@link SettingsLabel#MAX_LENGTH}
     * code points. Returns null (accept as typed) when nothing changes, keeping the keyboard's spans.
     */
    private static CharSequence limit(CharSequence source, int start, int end, android.text.Spanned dest, int dstart, int dend) {
        String piece = source.subSequence(start, end).toString();
        String oneLine = piece.replaceAll("[\\r\\n]+", " ");
        int kept = SettingsLabel.length(dest) - SettingsLabel.length(dest.subSequence(dstart, dend));
        int room = SettingsLabel.MAX_LENGTH - kept;
        if (room <= 0) return "";
        String limited = SettingsLabel.truncate(oneLine, room);
        return limited.equals(piece) ? null : limited;
    }
}
