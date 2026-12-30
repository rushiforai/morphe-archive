package app.southstar21.extension.shared.menu;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.bar.BooleanSetting;
import app.southstar21.extension.shared.bar.ChoiceSetting;
import app.southstar21.extension.shared.bar.IntSetting;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.SpringSwitch;
import app.southstar21.extension.shared.settings.ValueSlider;
import java.util.ArrayList;
import java.util.List;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's rows for each kind of setting: switches, choices, sliders and swatches. */
@SuppressWarnings("deprecation")
final class MenuRows {
    private final PatchesMenu menu;
    private final Activity activity;
    private final float density;
    private final boolean dark;

    MenuRows(PatchesMenu menu) {
        this.menu = menu;
        this.activity = menu.activity;
        this.density = menu.density;
        this.dark = menu.dark;
    }

    private int dp(float value) {
        return menu.dp(value);
    }

    private Fluid.Palette pal() {
        return menu.pal();
    }

    /** The row of a setting, by its type, tagged for search to find. */
    View row(Setting setting) {
        View row = setting instanceof BooleanSetting ? switchRow((BooleanSetting) setting)
                : setting instanceof IntSetting ? sliderRow((IntSetting) setting) : choiceRow((ChoiceSetting) setting);
        row.setTag("setting:" + setting.key);
        return row;
    }

    /**
     * A card of settings. One that shows with a switch comes and goes with it, and one that does
     * nothing now is greyed out ({@link MenuPages#refresh}).
     */
    LinearLayout card(List<? extends Setting> settings) {
        LinearLayout card = menu.cardView();
        for (Setting setting : settings) {
            // With the line over it, so that goes too.
            LinearLayout group = new LinearLayout(activity);
            group.setOrientation(LinearLayout.VERTICAL);
            if (card.getChildCount() > 0) group.addView(menu.dividerView(22));
            group.addView(withWarning(setting, row(setting)));
            card.addView(group, PatchesMenu.matchWrap());
            menu.pageBuilders.bind(setting, group);
        }
        return card;
    }

    /** {@code row} with what the menu warns of under it, which comes and goes as other settings change. */
    View withWarning(Setting setting, View row) {
        LinearLayout both = new LinearLayout(activity);
        both.setOrientation(LinearLayout.VERTICAL);
        both.addView(row, PatchesMenu.matchWrap());
        LinearLayout line = new LinearLayout(activity);
        line.setPaddingRelative(dp(18), 0, dp(20), dp(14));
        android.widget.ImageView sign = new android.widget.ImageView(activity);
        int color = MenuPages.tone(false, dark);
        sign.setImageDrawable(MenuIcons.line("warning", color, density, 16));
        LinearLayout.LayoutParams signLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        signLp.setMarginEnd(dp(8));
        signLp.topMargin = dp(1);
        line.addView(sign, signLp);
        TextView words = Fluid.text(activity, "", 13, pal().text, Fluid.MEDIUM);
        words.setLineSpacing(0, 1.15f);
        line.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        both.addView(line, PatchesMenu.matchWrap());
        menu.pageBuilders.bindWarning(setting, line, words);
        return both;
    }

    /** A switch: its name, the line under it and the switch at the end. Tapping anywhere on the row flips it. */
    private View switchRow(BooleanSetting setting) {
        LinearLayout row = menu.settingRow(null, 22, 0);
        row.addView(menu.labels(setting.title, setting.summary, false, setting),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        SpringSwitch toggle = new SpringSwitch(activity, dark, pal().accent);
        toggle.setChecked(setting.get(), false);
        toggle.setContentDescription(Tr.t(setting.title));
        toggle.setListener(checked -> {
            setting.set(checked);
            menu.restart.trackChange(setting, !checked, checked);
            menu.pageBuilders.changed(setting);
        });
        LinearLayout.LayoutParams toggleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleLp.setMarginStart(dp(12));
        row.addView(toggle, toggleLp);
        row.setOnClickListener(v -> toggle.toggle());
        // Pressing anywhere on the row holds the knob, as if the switch itself were held.
        row.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                if (v.isEnabled()) toggle.hold(true);
            }
            else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                toggle.hold(false);
            }
            return false;
        });
        menu.attachLongPress(row, setting);
        return row;
    }

    /**
     * A number: a thick pill slider with the setting's icon and name inside and its value at the
     * end (tap the value to type one), its ends and the default under it (tap the default to go
     * back to it), and what it does under that.
     */
    private View sliderRow(IntSetting setting) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPaddingRelative(dp(18), dp(10), dp(20), dp(10));
        ValueSlider slider = new ValueSlider(activity, p, setting, value -> Values.number(setting, value),
                null, new ValueSlider.Listener() {
            @Override
            public void moved(int value) {
                // The bar follows as it moves.
                if (value != setting.get()) setting.set(value);
            }

            @Override
            public void set(int before, int after) {
                setting.set(after);
                menu.restart.trackChange(setting, before, after);
                menu.pageBuilders.changed(setting);
            }
        });
        slider.setContentDescription(Tr.t(setting.title));
        slider.setOnLongPress(() -> menu.sheets.showSettingMenu(setting));
        if (TextUtils.isEmpty(setting.help)) {
            row.addView(slider, PatchesMenu.matchWrap());
        } else {
            // What it does, beside it.
            LinearLayout line = new LinearLayout(activity);
            line.addView(slider, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            View help = menu.helpButton(setting.title, setting);
            // Level with the slider's name, on its line of words.
            LinearLayout.LayoutParams helpLp = new LinearLayout.LayoutParams(dp(40), dp(Fluid.PillSlider.WORDS_DP));
            helpLp.setMarginStart(dp(2));
            help.setLayoutParams(helpLp);
            line.addView(help);
            row.addView(line, PatchesMenu.matchWrap());
        }
        if (!TextUtils.isEmpty(setting.summary)) {
            TextView about = Fluid.text(activity, setting.summary, 14, p.sub, Typeface.DEFAULT);
            about.setLineSpacing(0, 1.15f);
            about.setPadding(0, dp(6), 0, 0);
            row.addView(about);
        }
        menu.attachLongPress(row, setting);
        return row;
    }

    /**
     * A choice: its name with the chosen option's name, then the options: a segmented control
     * when they're words (its pill can be dragged between them), or color swatches (the chosen one
     * ringed).
     */
    private View choiceRow(ChoiceSetting setting) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, dp(12));
        LinearLayout head = menu.settingRow(null, 22, 0);
        head.setMinimumHeight(dp(52));
        head.setBackground(null);
        LinearLayout labels = menu.labels(setting.title, setting.summary, false, setting);
        // The chosen option's name in the accent, right under the setting's name.
        TextView chosen = Fluid.value(activity, Values.text(setting), p);
        labels.addView(chosen, 1);
        head.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(head);

        if (setting.colors == null && setting.labels.length <= 5) {
            Fluid.Segmented segmented = new Fluid.Segmented(activity, p, setting.labels, setting.get(), 40, 14);
            // The control says which one is chosen: not again in words under the name.
            chosen.setVisibility(View.GONE);
            segmented.setListener(index -> {
                pick(setting, index);
                chosen.setText(Values.text(setting));
            });
            LinearLayout.LayoutParams segLp = PatchesMenu.matchWrap();
            segLp.setMargins(0, dp(2), 0, 0);
            segLp.setMarginStart(dp(20));
            segLp.setMarginEnd(dp(20));
            row.addView(segmented, segLp);
            menu.attachLongPress(head, setting);
            return row;
        }

        if (setting.colors != null) {
            row.addView(swatches(setting, chosen));
            menu.attachLongPress(head, setting);
            return row;
        }

        LinearLayout options = new LinearLayout(activity);
        options.setGravity(Gravity.CENTER_VERTICAL);
        options.setPaddingRelative(dp(18 + 34 + 16), 0, dp(20), 0);
        List<View> chips = new ArrayList<>();
        for (int i = 0; i < setting.labels.length; i++) {
            final int index = i;
            TextView chip = Fluid.text(activity, setting.labels[i], 14, p.text, Fluid.REGULAR);
            chip.setPadding(dp(14), dp(8), dp(14), dp(8));
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chipLp.setMarginEnd(dp(8));
            chip.setLayoutParams(chipLp);
            chip.setContentDescription(Tr.t(setting.labels[i]));
            chip.setOnClickListener(v -> {
                pick(setting, index);
                chosen.setText(Values.text(setting));
                markChoice(chips, index);
            });
            chips.add(chip);
            options.addView(chip);
        }
        markChoice(chips, setting.get());
        android.widget.HorizontalScrollView scroller = new android.widget.HorizontalScrollView(activity);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setClipToPadding(false);
        scroller.addView(options);
        row.addView(scroller, PatchesMenu.matchWrap());
        menu.attachLongPress(head, setting);
        return row;
    }

    /**
     * The options of a choice of colors, side by side: a swatch with its name under it, as the
     * colors can be close (several near black). A tap on Custom opens the color wheel.
     */
    private View swatches(ChoiceSetting setting, TextView chosenName) {
        Fluid.Palette p = pal();
        LinearLayout options = new LinearLayout(activity);
        options.setPaddingRelative(dp(12), dp(4), dp(12), 0);
        List<View> chips = new ArrayList<>();
        List<TextView> names = new ArrayList<>();
        for (int i = 0; i < setting.labels.length; i++) {
            final int index = i;
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL);
            column.setPadding(0, dp(4), 0, dp(4));
            Swatch swatch = new Swatch(swatch(setting, i));
            swatch.setClickable(false);
            swatch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            column.addView(swatch, new LinearLayout.LayoutParams(dp(46), dp(46)));
            TextView name = Fluid.text(activity, setting.labels[i], 12, p.sub, Fluid.MEDIUM);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            name.setPadding(dp(2), dp(6), dp(2), 0);
            column.addView(name, PatchesMenu.matchWrap());
            column.setContentDescription(Tr.t(setting.labels[i]));
            column.setClickable(true);
            column.setFocusable(true);
            column.setBackground(menu.ripple());
            column.setOnClickListener(v -> {
                // Its own color again: another one.
                if (setting.isCustom(index)) {
                    menu.sheets.showColorWheel(setting, () -> ((Swatch) chips.get(index)).setColor(swatch(setting, index)));
                }
                if (setting.get() == index) return;
                pick(setting, index);
                chosenName.setText(Values.text(setting));
                markSwatches(chips, names, index);
            });
            PatchesMenu.dipOnPress(column, swatch, PatchesMenu.PRESS_ICON);
            chips.add(swatch);
            names.add(name);
            options.addView(column, new LinearLayout.LayoutParams(dp(72), ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        markSwatches(chips, names, setting.get());
        // Many colors go on beyond the card's edge.
        android.widget.HorizontalScrollView scroller = new android.widget.HorizontalScrollView(activity);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setClipToPadding(false);
        scroller.addView(options);
        return scroller;
    }

    private void pick(ChoiceSetting setting, int index) {
        int before = setting.get();
        setting.set(index);
        menu.restart.trackChange(setting, before, index);
        menu.pageBuilders.changed(setting);
    }

    /** Option {@code i}'s color; one without a color of its own (the default) is the card's tone. */
    private int swatch(ChoiceSetting setting, int i) {
        int color = setting.colorAt(i);
        return color != 0 ? color | 0xFF000000 : pal().track;
    }

    private void markSwatches(List<View> swatches, List<TextView> names, int chosen) {
        markChoice(swatches, chosen);
        Fluid.Palette p = pal();
        for (int i = 0; i < names.size(); i++) {
            names.get(i).setTextColor(i == chosen ? p.text : p.sub);
            ((View) names.get(i).getParent()).setContentDescription(names.get(i).getText()
                    + (i == chosen ? Tr.t(", chosen") : ""));
        }
    }

    /**
     * A color to pick: a dot inset in its cell, ringed in the accent while it's chosen. Nothing
     * grows: the ring sits inside the cell.
     */
    private final class Swatch extends View {
        private int color;
        private boolean chosen;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        Swatch(int color) {
            super(activity);
            this.color = color;
            setClickable(true);
            setFocusable(true);
        }

        void setColor(int color) {
            if (this.color == color) return;
            this.color = color;
            invalidate();
        }

        void setChosen(boolean chosen) {
            if (this.chosen == chosen) return;
            this.chosen = chosen;
            invalidate();
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            Fluid.Palette p = pal();
            float cx = getWidth() / 2f, cy = getHeight() / 2f, outer = Math.min(cx, cy);
            float dot = outer - dp(6);
            if (chosen) {
                paint.setStyle(android.graphics.Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(p.accent);
                canvas.drawCircle(cx, cy, outer - dp(1), paint);
            }
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(color);
            canvas.drawCircle(cx, cy, dot, paint);
            // A hairline rings every swatch, so a dark one still shows on the dark card.
            float ring = Dims.hairline(density);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(ring);
            paint.setColor(dark ? 0x26FFFFFF : 0x26000000);
            canvas.drawCircle(cx, cy, dot - ring / 2f, paint);
        }
    }

    /** Rings the chosen swatch, or fills the chosen chip. */
    private void markChoice(List<View> chips, int chosen) {
        Fluid.Palette p = pal();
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
}
