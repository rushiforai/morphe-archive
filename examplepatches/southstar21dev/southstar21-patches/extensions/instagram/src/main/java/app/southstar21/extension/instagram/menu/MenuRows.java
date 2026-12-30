package app.southstar21.extension.instagram.menu;

import static app.southstar21.extension.instagram.menu.SettingsMenu.squeezeOnPress;
import static app.southstar21.extension.instagram.menu.SettingsMenu.format;
import static app.southstar21.extension.instagram.menu.SettingsMenu.matchWrap;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.format.DateFormat;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.shared.settings.ValueSlider;
import java.util.ArrayList;
import java.util.List;
import app.southstar21.extension.instagram.ui.ColorWheelView;
import app.southstar21.extension.instagram.ui.LineIcons;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.ui.WheelPicker;
import app.southstar21.extension.instagram.menu.MenuRows;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.settings.ActionSetting;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.StringSetting;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's rows: one factory per kind of setting (switch, slider, choice, time, text, button) and the sheets they open. */
final class MenuRows {
    private final SettingsMenu settingsMenu;

    MenuRows(SettingsMenu settingsMenu) {
        this.settingsMenu = settingsMenu;
    }

    interface BooleanListener {
        void onChanged(boolean value);
    }

    /** How far a setting that only matters with the switch above it sits in, under that switch. */
    static final int CHILD_INDENT = 14;

    /**
     * A row inside a page that opens something: a name, and under it its status in the accent (or a
     * grey line). No icon and no arrow: the whole row is the button.
     */
    View navigationRow(String title, String summary, String status, Runnable onClick) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = new LinearLayout(settingsMenu.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(62));
        // No icon: rows inside a page are words only.
        row.setPaddingRelative(dp(18), dp(10), dp(20), dp(10));

        boolean beta = "Beta".equals(status);
        boolean hasStatus = !TextUtils.isEmpty(status) && !beta;
        LinearLayout labels = settingsMenu.labels(title, hasStatus ? null : summary, true);
        if (hasStatus) labels.addView(Fluid.value(settingsMenu.activity, status, p));
        LinearLayout.LayoutParams labelsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(labels, labelsLp);

        if (beta) {
            LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            valueLp.setMarginStart(dp(10));
            row.addView(settingsMenu.betaBadge(), valueLp);
        }

        row.setBackground(settingsMenu.ripple());
        row.setOnClickListener(v -> {
            if (!settingsMenu.animating) onClick.run();
        });
        return row;
    }

    private View actionRow(Icons.Glyph glyph, int color, String title, int titleColor, Runnable onClick) {
        LinearLayout row = settingsMenu.rowContainer(dp(56));
        row.setPaddingRelative(dp(16), dp(8), dp(18), dp(8));
        View icon = settingsMenu.iconView(glyph, color, 30);
        row.addView(icon);
        squeezeOnPress(row, icon);
        TextView label = Fluid.text(settingsMenu.activity, title, 17, titleColor, Fluid.REGULAR);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginStart(dp(14));
        row.addView(label, lp);
        row.setBackground(settingsMenu.ripple());
        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    /**
     * A setting with a value that opens a sheet: its icon, its name with the value under it in the
     * accent, and the line under that.
     */
    private LinearLayout valueRow(Setting setting, String value, int indent, Runnable onTap) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = settingsMenu.settingRow(null, 22, indent);
        LinearLayout labels = settingsMenu.labels(setting.title, setting.summary, false, setting);
        TextView text = Fluid.value(settingsMenu.activity, value, p);
        text.setTag("row_value");
        labels.addView(text, 1);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setOnClickListener(v -> onTap.run());
        settingsMenu.attachLongPress(row, setting);
        return row;
    }

    View timeRow(TimeSetting setting) {
        return timeRow(setting, 0);
    }

    View timeRow(TimeSetting setting, int indent) {
        View[] row = new View[1];
        row[0] = valueRow(setting, TimeSetting.format(setting.get()), indent,
                () -> showTimeSheet(setting.title, setting.summary, setting.get(), 0, 23, false, minutes -> {
                    int before = setting.get();
                    if (minutes == before) return;
                    setting.set(minutes);
                    settingsMenu.trackChange(setting, before, minutes);
                    settingsMenu.refreshDots(setting);
                    setRowValue(row[0], TimeSetting.format(setting.get()));
                }));
        return row[0];
    }

    /** A number that's an hour of the day: a time row whose sheet has only the hours. */
    private View hourRow(IntSetting setting, int indent) {
        View[] row = new View[1];
        row[0] = valueRow(setting, format(setting, setting.get()), indent,
                () -> showTimeSheet(setting.title, setting.summary, setting.get() * 60, setting.min, setting.max, true,
                        minutes -> {
                            int before = setting.get(), after = minutes / 60;
                            if (after == before) return;
                            setting.set(after);
                            settingsMenu.trackChange(setting, before, after);
                            settingsMenu.refreshDots(setting);
                            setRowValue(row[0], format(setting, setting.get()));
                        }));
        return row[0];
    }

    private void setRowValue(View row, String value) {
        View v = row.findViewWithTag("row_value");
        if (v instanceof TextView) ((TextView) v).setText(Tr.t(value));
    }

    View textRow(StringSetting setting) {
        return textRow(setting, 0);
    }

    /** A short text: its name, then a field right in the card to type it in, saved once you're done. */
    View textRow(StringSetting setting, int indent) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = new LinearLayout(settingsMenu.activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, dp(10));
        LinearLayout head = settingsMenu.settingRow(null, 22, indent);
        head.setMinimumHeight(dp(52));
        head.setBackground(null);
        head.addView(settingsMenu.labels(setting.title, setting.summary, false, setting),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(head);

        LinearLayout box = new LinearLayout(settingsMenu.activity);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setMinimumHeight(dp(48));
        box.setPaddingRelative(dp(18), dp(4), dp(14), dp(4));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(settingsMenu.dark ? SystemColors.TRACK_DARK : SystemColors.TRACK_LIGHT);
        shape.setCornerRadius(dp(24));
        box.setBackground(shape);
        EditText input = new EditText(settingsMenu.activity);
        input.setBackground(null);
        input.setPadding(0, dp(8), 0, dp(8));
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setTextColor(p.text);
        input.setHintTextColor(p.sub);
        input.setHint(Tr.t(setting.hint));
        input.setText(setting.get());
        input.setMaxLines(3);
        input.setHorizontallyScrolling(false);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(setting.maxLength)});
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        input.setRawInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setContentDescription(Tr.t(setting.title));
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            GradientDrawable cursor = new GradientDrawable();
            cursor.setColor(p.accent);
            cursor.setSize(dp(2), dp(20));
            input.setTextCursorDrawable(cursor);
        }
        box.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView count = Fluid.text(settingsMenu.activity, setting.get().length() + " / " + setting.maxLength, 12, p.sub,
                Typeface.DEFAULT);
        LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        countLp.setMarginStart(dp(10));
        box.addView(count, countLp);
        LinearLayout.LayoutParams boxLp = matchWrap();
        boxLp.setMargins(0, dp(2), 0, 0);
        boxLp.setMarginStart(dp(16 + indent));
        boxLp.setMarginEnd(dp(16));
        row.addView(box, boxLp);

        input.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int c, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int c) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                count.setText(s.length() + " / " + setting.maxLength);
            }
        });
        // Saved when you're done with it: Done on the keyboard, or tapping elsewhere.
        Runnable save = () -> {
            String now = input.getText().toString().trim();
            String before = setting.get();
            if (now.equals(before)) return;
            setting.set(now);
            settingsMenu.trackChange(setting, before, now);
            settingsMenu.refreshDots(setting);
        };
        input.setOnFocusChangeListener((v, has) -> {
            shape.setStroke(has ? Dims.dp(settingsMenu.density, 1.5f) : 0, p.accent);
            if (!has) {
                save.run();
                settingsMenu.searchPage.hideKeyboard(input);
            }
        });
        input.setOnEditorActionListener((v, action, event) -> {
            input.clearFocus();
            return true;
        });
        box.setOnClickListener(v -> {
            input.requestFocus();
            input.setSelection(input.getText().length());
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    settingsMenu.activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(input, 0);
        });
        settingsMenu.attachLongPress(head, setting);
        return row;
    }

    View buttonRow(ActionSetting setting) {
        return buttonRow(setting, 0);
    }

    /** A button among other settings: its icon and its name in the accent. */
    View buttonRow(ActionSetting setting, int indent) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = settingsMenu.settingRow(null, 22, indent);
        LinearLayout labels = settingsMenu.labels(setting.title, setting.summary, false);
        ((TextView) labels.getChildAt(0)).setTextColor(p.accent);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setOnClickListener(v -> runAction(setting));
        return row;
    }

    /** A group of buttons only: pills on the page, two to a line. */
    View actionButtons(List<Setting> settings) {
        LinearLayout column = new LinearLayout(settingsMenu.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        LinearLayout line = null;
        for (int i = 0; i < settings.size(); i++) {
            ActionSetting action = (ActionSetting) settings.get(i);
            boolean alone = i % 2 == 0 && i == settings.size() - 1;
            if (i % 2 == 0) {
                line = new LinearLayout(settingsMenu.activity);
                LinearLayout.LayoutParams lineLp = matchWrap();
                if (i > 0) lineLp.topMargin = dp(10);
                column.addView(line, lineLp);
            }
            TextView button = settingsMenu.pillButton(action.title, false, () -> runAction(action));
            button.setSingleLine(true);
            button.setEllipsize(TextUtils.TruncateAt.END);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            button.setPadding(dp(12), 0, dp(12), 0);
            if (!TextUtils.isEmpty(action.summary)) button.setContentDescription(Tr.t(action.title) + ". " + Tr.t(action.summary));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(alone ? ViewGroup.LayoutParams.MATCH_PARENT : 0,
                    dp(48), alone ? 0f : 1f);
            if (i % 2 == 1) lp.setMarginStart(dp(10));
            line.addView(button, lp);
        }
        return column;
    }

    private void runAction(ActionSetting setting) {
        String message = setting.action.run();
        if (message != null) Toast.makeText(settingsMenu.activity, Tr.t(message), Toast.LENGTH_SHORT).show();
    }

    /** A setting's caution: a warning sign and why, on a light orange tint. */
    private View caution(String text) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout box = new LinearLayout(settingsMenu.activity);
        box.setPaddingRelative(dp(10), dp(8), dp(12), dp(8));
        android.graphics.drawable.GradientDrawable tint = new android.graphics.drawable.GradientDrawable();
        tint.setCornerRadius(dp(14));
        tint.setColor((p.warn & 0x00FFFFFF) | 0x1F000000);
        box.setBackground(tint);
        ImageView sign = new ImageView(settingsMenu.activity);
        sign.setImageDrawable(PatchIcons.line("warning", p.warn, settingsMenu.density, 18));
        box.addView(sign, new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView why = Fluid.text(settingsMenu.activity, text, 13, p.text, Typeface.DEFAULT);
        why.setLineSpacing(0, 1.1f);
        LinearLayout.LayoutParams whyLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        whyLp.setMarginStart(dp(8));
        box.addView(why, whyLp);
        LinearLayout.LayoutParams lp = matchWrap();
        lp.topMargin = dp(8);
        box.setLayoutParams(lp);
        return box;
    }

    View switchRow(BooleanSetting setting, String title, String summary, BooleanListener listener) {
        return switchRow(setting, title, summary, listener, null, 22, 0, true);
    }

    /**
     * A switch: its icon, name and line under it, and the switch at the end. Tapping anywhere on
     * the row flips it.
     *
     * @param lead   its icon: a thin line icon, or a patch's tile for the patch's own switch
     * @param menu   long pressing the row opens its menu, and a dot shows while it's changed
     */
    View switchRow(BooleanSetting setting, String title, String summary, BooleanListener listener,
                           View lead, int leadDp, int indent, boolean menu) {
        LinearLayout row = settingsMenu.settingRow(lead, leadDp, indent);
        LinearLayout labels = settingsMenu.labels(title, summary, false, menu ? setting : null);
        if (setting.caution != null && setting.cautionWhen.getAsBoolean()) labels.addView(caution(setting.caution));
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        SpringSwitch toggle = new SpringSwitch(settingsMenu.activity, settingsMenu.dark, settingsMenu.pal().accent);
        toggle.setChecked(setting.get(), false);
        toggle.setContentDescription(Tr.t(title));
        toggle.setListener(checked -> {
            setting.set(checked);
            settingsMenu.trackChange(setting, !checked, checked);
            settingsMenu.refreshDots(setting);
            if (listener != null) listener.onChanged(checked);
        });
        LinearLayout.LayoutParams toggleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleLp.setMarginStart(dp(12));
        row.addView(toggle, toggleLp);
        row.setOnClickListener(v -> toggle.toggle());
        // Pressing anywhere on the row holds the knob, as if the switch itself were held.
        row.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) toggle.hold(true);
            else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                toggle.hold(false);
            }
            return false;
        });
        if (menu) settingsMenu.attachLongPress(row, setting);
        return row;
    }

    View sliderRow(IntSetting setting) {
        return sliderRow(setting, false);
    }

    /** @param live save while dragging, so a live preview follows the finger */
    View sliderRow(IntSetting setting, boolean live) {
        return sliderRow(setting, live, 0);
    }

    /**
     * A number: a thick pill slider with the setting's icon and name inside and its value at the
     * end (tap the value to type one), its ends and the default under it (tap the default to go
     * back to it), and what it does under that.
     */
    View sliderRow(IntSetting setting, boolean live, int indent) {
        if (":00".equals(setting.unit)) return hourRow(setting, indent);
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = new LinearLayout(settingsMenu.activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPaddingRelative(dp(18 + indent), dp(10), dp(20), dp(10));
        ValueSlider slider = new ValueSlider(settingsMenu.activity, p, setting, v -> format(setting, v),
                null, new ValueSlider.Listener() {
            @Override
            public void moved(int value) {
                if (live) setting.set(value);
            }

            @Override
            public void set(int before, int after) {
                setting.set(after);
                settingsMenu.trackChange(setting, before, after);
                settingsMenu.refreshDots(setting);
            }
        });
        slider.setContentDescription(Tr.t(setting.title));
        slider.setOnLongPress(() -> settingsMenu.sheets.showSettingMenu(row, setting));
        if (TextUtils.isEmpty(setting.help)) {
            row.addView(slider, matchWrap());
        } else {
            // What it does, beside it.
            LinearLayout line = new LinearLayout(settingsMenu.activity);
            line.addView(slider, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            View help = settingsMenu.helpButton(setting.title, setting);
            // Level with the slider's name, on its line of words.
            LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(40), dp(Fluid.PillSlider.WORDS_DP));
            helpLp.setMarginStart(dp(2));
            help.setLayoutParams(helpLp);
            line.addView(help);
            row.addView(line, matchWrap());
        }
        if (!TextUtils.isEmpty(setting.summary)) {
            TextView about = Fluid.text(settingsMenu.activity, setting.summary, 14, p.sub, Typeface.DEFAULT);
            about.setLineSpacing(0, 1.15f);
            about.setPadding(0, dp(6), 0, 0);
            row.addView(about);
        }
        settingsMenu.attachLongPress(row, setting);
        return row;
    }

    View choiceRow(ChoiceSetting setting) {
        return choiceRow(setting, 0);
    }

    /**
     * A choice: its name with the chosen option's name, then the options: color swatches (the
     * chosen one ringed), or a segmented control when they're words.
     */
    View choiceRow(ChoiceSetting setting, int indent) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = new LinearLayout(settingsMenu.activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, dp(12));
        LinearLayout head = settingsMenu.settingRow(null, 22, indent);
        head.setMinimumHeight(dp(52));
        head.setBackground(null);
        LinearLayout labels = settingsMenu.labels(setting.title, setting.summary, false, setting);
        // The chosen option's name in the accent, right under the setting's name.
        TextView chosen = Fluid.value(settingsMenu.activity, choiceLabel(setting, setting.get()), p);
        labels.addView(chosen, 1);
        head.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(head);

        if (setting.colors == null && setting.labels.length <= 5) {
            Fluid.Segmented segmented = new Fluid.Segmented(settingsMenu.activity, p, setting.labels, setting.get(), 40, 14);
            // The control says which one is chosen: not again in words beside the name.
            chosen.setVisibility(View.GONE);
            segmented.setListener(index -> {
                int before = setting.get();
                setting.set(index);
                settingsMenu.trackChange(setting, before, index);
                settingsMenu.refreshDots(setting);
                chosen.setText(Tr.t(choiceLabel(setting, index)));
            });
            LinearLayout.LayoutParams segLp = matchWrap();
            segLp.setMargins(dp(20), dp(2), dp(20), 0);
            row.addView(segmented, segLp);
            settingsMenu.attachLongPress(head, setting);
            return row;
        }

        LinearLayout options = new LinearLayout(settingsMenu.activity);
        options.setGravity(Gravity.CENTER_VERTICAL);
        options.setPaddingRelative(dp(18 + 34 + 16 + indent), 0, dp(20), 0);
        List<View> chips = new ArrayList<>();
        // Swatches shrink to fit the card, so the last one isn't left half off a sideways scroller.
        int swatch = dp(40);
        if (setting.colors != null) {
            int room = settingsMenu.activity.getResources().getDisplayMetrics().widthPixels - dp(32 + 68 + 20) - dp(indent);
            swatch = Math.max(dp(30), Math.min(swatch, room / setting.labels.length));
        }
        for (int i = 0; i < setting.labels.length; i++) {
            final int index = i;
            View chip;
            if (setting.colors != null) {
                chip = new Swatch(setting.isCustom(i) ? setting.getCustomColor() : setting.colors[i], setting.isCustom(i));
                chip.setLayoutParams(new LinearLayout.LayoutParams(swatch, swatch));
            } else {
                TextView label = Fluid.text(settingsMenu.activity, setting.labels[i], 14, p.text, Fluid.REGULAR);
                label.setPadding(dp(14), dp(8), dp(14), dp(8));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMarginEnd(dp(8));
                label.setLayoutParams(lp);
                chip = label;
            }
            chip.setContentDescription(Tr.t(setting.labels[i]));
            chip.setOnClickListener(v -> {
                if (setting.isCustom(index)) {
                    showColorPicker(setting, index, () -> {
                        refreshCustomSwatch(setting, v);
                        chosen.setText(Tr.t(choiceLabel(setting, setting.get())));
                        markChoice(setting, chips, setting.get());
                        settingsMenu.refreshDots(setting);
                    });
                    return;
                }
                int before = setting.get();
                setting.set(index);
                settingsMenu.trackChange(setting, before, index);
                settingsMenu.refreshDots(setting);
                chosen.setText(Tr.t(choiceLabel(setting, index)));
                markChoice(setting, chips, index);
                settingsMenu.refreshColors();
            });
            chips.add(chip);
            options.addView(chip);
        }
        markChoice(setting, chips, setting.get());
        android.widget.HorizontalScrollView scroller = new android.widget.HorizontalScrollView(settingsMenu.activity);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setClipToPadding(false);
        scroller.addView(options);
        row.addView(scroller, matchWrap());
        settingsMenu.attachLongPress(head, setting);
        return row;
    }

    /**
     * A color to pick: a dot inset in its cell, ringed in the accent while it's chosen. The custom
     * one is a rainbow ring around the picked color. Nothing grows: the ring sits inside the cell.
     */
    private final class Swatch extends View {
        private int color;
        private final boolean custom;
        private boolean chosen;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        Swatch(int color, boolean custom) {
            super(settingsMenu.activity);
            this.color = color;
            this.custom = custom;
            setClickable(true);
            setFocusable(true);
        }

        void setColor(int color) {
            this.color = color;
            invalidate();
        }

        void setChosen(boolean chosen) {
            if (this.chosen == chosen) return;
            this.chosen = chosen;
            invalidate();
        }

        /** The custom swatch's color wheel, made once for its size. */
        private android.graphics.Shader wheel;
        private float wheelX, wheelY;

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            Fluid.Palette p = settingsMenu.pal();
            float cx = getWidth() / 2f, cy = getHeight() / 2f, outer = Math.min(cx, cy);
            float dot = outer - dp(6);
            paint.setShader(null);
            if (chosen) {
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(p.accent);
                canvas.drawCircle(cx, cy, outer - dp(1), paint);
            }
            paint.setStyle(android.graphics.Paint.Style.FILL);
            if (custom) {
                if (wheel == null || wheelX != cx || wheelY != cy) {
                    wheelX = cx;
                    wheelY = cy;
                    wheel = new android.graphics.SweepGradient(cx, cy, new int[]{SystemColors.RED_LIGHT, 0xFFFFCC00,
                            SystemColors.GREEN_LIGHT, 0xFF32ADE6, 0xFF5856D6, SystemColors.PINK_LIGHT, SystemColors.RED_LIGHT}, null);
                }
                paint.setShader(wheel);
                canvas.drawCircle(cx, cy, dot, paint);
                paint.setShader(null);
                paint.setColor(p.card);
                canvas.drawCircle(cx, cy, dot - dp(3), paint);
                paint.setColor(color);
                canvas.drawCircle(cx, cy, dot - dp(4.5f), paint);
                return;
            }
            paint.setColor(color != 0 ? color : (settingsMenu.dark ? SystemColors.OFF_DARK : SystemColors.TRACK_LIGHT));
            canvas.drawCircle(cx, cy, dot, paint);
            // A hairline rings every swatch, so a light one shows on a light card and a dark one on a dark card.
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(Dims.hairline(settingsMenu.density));
            paint.setColor(settingsMenu.dark ? 0x26FFFFFF : 0x26000000);
            canvas.drawCircle(cx, cy, dot - Dims.hairline(settingsMenu.density) / 2f, paint);
        }
    }


    /** Rings the chosen swatch, or fills the chosen chip. */
    private void markChoice(ChoiceSetting setting, List<View> chips, int chosen) {
        Fluid.Palette p = settingsMenu.pal();
        for (int i = 0; i < chips.size(); i++) {
            View chip = chips.get(i);
            boolean on = i == chosen;
            if (chip instanceof Swatch) {
                ((Swatch) chip).setChosen(on);
            } else {
                chip.setBackground(Fluid.pill(on ? p.segPill : p.seg));
                ((TextView) chip).setTextColor(on ? p.segPillText : p.text);
            }
        }
    }

    /** The option's name, with the picked color's hex for the custom one. */
    static String choiceLabel(ChoiceSetting setting, int index) {
        if (!setting.isCustom(index)) return setting.labels[index];
        // The mark, which isn't seen, keeps the # in front in a menu that runs right to left.
        return (Tr.rtl() ? "\u200E" : "") + hex(setting.getCustomColor());
    }

    private static String hex(int color) {
        return String.format("#%06X", color & 0xFFFFFF);
    }

    private void refreshCustomSwatch(ChoiceSetting setting, View chip) {
        if (chip instanceof Swatch) ((Swatch) chip).setColor(setting.getCustomColor());
    }

    /**
     * Slides up a color wheel for {@code setting}'s custom option. The color applies live, so
     * the preview above shows it; Cancel (or a tap outside) puts back what was there before.
     *
     * @param onDone runs after the sheet closes either way, to refresh the row
     */
    private void showColorPicker(ChoiceSetting setting, int customIndex, Runnable onDone) {
        Fluid.Palette p = settingsMenu.pal();
        final int previousIndex = setting.get();
        final int previousColor = setting.getCustomColor();
        final boolean[] kept = {false};

        LinearLayout content = settingsMenu.sheets.sheetCard();
        content.addView(settingsMenu.sheets.sheetTitle("Custom color"));
        content.addView(settingsMenu.sheets.sheetText("It shows on the preview as you pick it."));

        // The color as a swatch and an editable hex code, in a field.
        LinearLayout top = new LinearLayout(settingsMenu.activity);
        top.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable fieldShape = new GradientDrawable();
        fieldShape.setColor(settingsMenu.dark ? SystemColors.TRACK_DARK : SystemColors.TRACK_LIGHT);
        fieldShape.setCornerRadius(dp(22));
        top.setBackground(fieldShape);
        top.setPaddingRelative(dp(8), 0, dp(16), 0);
        View swatch = new View(settingsMenu.activity);
        GradientDrawable swatchShape = new GradientDrawable();
        swatchShape.setShape(GradientDrawable.OVAL);
        swatchShape.setStroke(Math.max(1, dp(1)), settingsMenu.dark ? 0x29FFFFFF : 0x1F000000);
        swatch.setBackground(swatchShape);
        top.addView(swatch, new LinearLayout.LayoutParams(dp(30), dp(30)));
        EditText hexInput = new EditText(settingsMenu.activity);
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        hexInput.setTextColor(p.text);
        hexInput.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        hexInput.setTextDirection(View.TEXT_DIRECTION_LTR);
        hexInput.setSingleLine(true);
        hexInput.setBackground(null);
        hexInput.setPadding(0, 0, 0, 0);
        hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        hexInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hexInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
        hexInput.setContentDescription(Tr.t("Hex code"));
        LinearLayout.LayoutParams hexLp = new LinearLayout.LayoutParams(dp(96), ViewGroup.LayoutParams.WRAP_CONTENT);
        hexLp.setMarginStart(dp(10));
        top.addView(hexInput, hexLp);
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44));
        topLp.gravity = Gravity.CENTER_HORIZONTAL;
        topLp.topMargin = dp(14);
        content.addView(top, topLp);

        ColorWheelView wheel = new ColorWheelView(settingsMenu.activity);
        LinearLayout.LayoutParams wheelLp = matchWrap();
        wheelLp.setMargins(dp(20), dp(12), dp(20), 0);
        content.addView(wheel, wheelLp);

        ColorWheelView.BrightnessBar brightness = new ColorWheelView.BrightnessBar(settingsMenu.activity);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        barLp.setMargins(dp(20), dp(8), dp(20), 0);
        content.addView(brightness, barLp);
        wheel.attach(brightness);

        // Set while one of the wheel and the hex field updates the other, so it doesn't echo back.
        final boolean[] syncing = {false};
        wheel.setListener((color, fromUser) -> {
            swatchShape.setColor(color);
            if (!syncing[0]) {
                syncing[0] = true;
                hexInput.setText(hex(color));
                if (hexInput.hasFocus()) hexInput.setSelection(hexInput.getText().length());
                syncing[0] = false;
            }
            if (fromUser) {
                // Live, so the preview above follows the wheel.
                setting.setCustomColor(color);
                if (setting.get() != customIndex) setting.set(customIndex);
            }
        });
        hexInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (syncing[0]) return;
                String value = s.toString().trim();
                if (value.startsWith("#")) value = value.substring(1);
                if (value.length() != 6) return;
                int color;
                try {
                    color = 0xFF000000 | Integer.parseInt(value, 16);
                } catch (NumberFormatException e) {
                    return;
                }
                syncing[0] = true;
                wheel.setColor(color);
                syncing[0] = false;
                setting.setCustomColor(color);
                if (setting.get() != customIndex) setting.set(customIndex);
            }
        });
        hexInput.setOnEditorActionListener((v, action, event) -> {
            hexInput.clearFocus();
            settingsMenu.searchPage.hideKeyboard(hexInput);
            return true;
        });
        wheel.setColor(previousColor);
        if (previousIndex != customIndex) setting.set(customIndex); // show it in the preview right away

        Runnable[] close = new Runnable[1];
        content.addView(settingsMenu.sheets.sheetButtons(settingsMenu.sheets.sheetButton("Cancel", false, () -> close[0].run()),
                settingsMenu.sheets.sheetButton("Done", true, () -> {
                    kept[0] = true;
                    setting.setCustomColor(wheel.getColor());
                    setting.set(customIndex);
                    if (setting.requiresRestart) {
                        if (previousIndex != customIndex) settingsMenu.trackChange(setting, previousIndex, customIndex);
                        else if (previousColor != wheel.getColor()) settingsMenu.markRestartNeeded();
                    }
                    close[0].run();
                })));
        // A light dim, so the live preview at the top of the page stays easy to see.
        Runnable revert = () -> {
            if (!kept[0]) {
                setting.setCustomColor(previousColor);
                setting.set(previousIndex);
            }
        };
        // A theme or font change takes the sheet along: the color tried live still goes back.
        close[0] = BottomSheet.present(settingsMenu.activity, content, 0.15f, settingsMenu.dark, false, () -> {
            revert.run();
            onDone.run();
        }, revert);
    }

    private interface MinutesListener {
        void picked(int minutes);
    }

    /**
     * The sheet a time opens in: a wheel for the hour and one for the minutes on a band, quick
     * picks of the hours around it, Cancel and Done.
     *
     * @param hourOnly just the hour (from {@code minHour} to {@code maxHour}), for hour settings
     */
    private void showTimeSheet(String title, String sub, int minutes, int minHour, int maxHour, boolean hourOnly,
                               MinutesListener done) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout sheet = settingsMenu.sheets.sheetCard();
        sheet.addView(settingsMenu.sheets.sheetTitle(title));
        if (!TextUtils.isEmpty(sub)) sheet.addView(settingsMenu.sheets.sheetText(sub));

        boolean h24 = DateFormat.is24HourFormat(settingsMenu.activity);
        int count = Math.max(1, maxHour - minHour + 1);
        String[] hours = new String[count];
        for (int i = 0; i < count; i++) {
            int h = minHour + i;
            hours[i] = hourOnly ? TimeSetting.format(h * 60)
                    : h24 ? String.format(java.util.Locale.US, "%02d", h)
                    : (h % 12 == 0 ? 12 : h % 12) + (h < 12 ? " AM" : " PM");
        }
        String[] mins = new String[60];
        for (int i = 0; i < 60; i++) mins[i] = String.format(java.util.Locale.US, "%02d", i);

        FrameLayout wheels = new FrameLayout(settingsMenu.activity);
        View band = new View(settingsMenu.activity);
        band.setBackground(Fluid.pill(p.track));
        wheels.addView(band, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44), Gravity.CENTER_VERTICAL));
        LinearLayout cols = new LinearLayout(settingsMenu.activity);
        cols.setGravity(Gravity.CENTER_VERTICAL);
        int hour = Math.max(minHour, Math.min(maxHour, minutes / 60));
        WheelPicker hourWheel = new WheelPicker(settingsMenu.activity, p, hours, hour - minHour);
        hourWheel.setContentDescription(Tr.t("Hour"));
        cols.addView(hourWheel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final WheelPicker minuteWheel = hourOnly ? null : new WheelPicker(settingsMenu.activity, p, mins, minutes % 60);
        if (minuteWheel != null) {
            // With "10 PM" on the hour wheel a colon would read "10 PM : 30": only the 24-hour clock has one.
            TextView colon = Fluid.text(settingsMenu.activity, h24 ? ":" : "", 28, p.text, Fluid.BOLD);
            colon.setGravity(Gravity.CENTER);
            cols.addView(colon, new LinearLayout.LayoutParams(dp(20), ViewGroup.LayoutParams.WRAP_CONTENT));
            minuteWheel.setContentDescription(Tr.t("Minutes"));
            cols.addView(minuteWheel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        wheels.addView(cols, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL));
        LinearLayout.LayoutParams wheelsLp = matchWrap();
        wheelsLp.setMargins(dp(16), dp(10), dp(16), 0);
        sheet.addView(wheels, wheelsLp);

        if (minuteWheel != null) {
            // Quick picks: the hours around the one it's at now.
            int[] picks = new int[4];
            String[] labels = new String[4];
            for (int i = 0; i < 4; i++) {
                picks[i] = ((minutes / 60 + i - 2) % 24 + 24) % 24;
                labels[i] = TimeSetting.format(picks[i] * 60);
            }
            Fluid.Segmented quick = new Fluid.Segmented(settingsMenu.activity, p, labels, minutes % 60 == 0 ? 2 : -1, 36, 13);
            quick.setListener(index -> {
                hourWheel.setPicked(picks[index] - minHour, true);
                minuteWheel.setPicked(0, true);
            });
            // A pick stays marked only while the wheels still say it.
            WheelPicker.Listener follow = ignored -> {
                int at = -1;
                if (minuteWheel.picked() == 0) {
                    for (int i = 0; i < picks.length; i++) if (picks[i] == minHour + hourWheel.picked()) at = i;
                }
                quick.setChosen(at, true);
            };
            hourWheel.setListener(follow);
            minuteWheel.setListener(follow);
            quick.setContentDescription(Tr.t("Quick picks"));
            LinearLayout.LayoutParams quickLp = matchWrap();
            quickLp.setMargins(dp(16), dp(12), dp(16), 0);
            sheet.addView(quick, quickLp);
        }

        Runnable[] close = new Runnable[1];
        sheet.addView(settingsMenu.sheets.sheetButtons(settingsMenu.sheets.sheetButton("Cancel", false, () -> close[0].run()),
                settingsMenu.sheets.sheetButton("Done", true, () -> {
                    int picked = (minHour + hourWheel.picked()) * 60 + (minuteWheel != null ? minuteWheel.picked() : 0);
                    close[0].run();
                    done.picked(picked);
                })));
        close[0] = settingsMenu.sheets.presentSheet(sheet, settingsMenu.dark ? 0.45f : 0.3f);
    }

    private int dp(float value) {
        return settingsMenu.dp(value);
    }
}
