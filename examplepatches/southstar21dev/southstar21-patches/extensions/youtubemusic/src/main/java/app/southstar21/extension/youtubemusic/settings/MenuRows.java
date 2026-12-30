package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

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
    private final SettingsMenu menu;
    private final Activity activity;
    private final float density;
    private final boolean dark;

    MenuRows(SettingsMenu menu) {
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

    interface BooleanListener {
        void onChanged(boolean value);
    }

    /** A setting shown with its value only, for a kind without a plain row of its own. */
    View valueRow(Setting setting, int indent) {
        LinearLayout row = menu.settingRow(null, 22, indent);
        LinearLayout labels = menu.labels(setting.title, setting.summary, false, setting);
        String value = setting.valueText();
        // Its value in the accent, right under its name.
        if (value != null) labels.addView(Fluid.value(activity, value, pal()), 1);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        menu.attachLongPress(row, setting);
        return row;
    }

    /** A switch with its line icon, name and line under it. */
    View switchRow(BooleanSetting setting) {
        return switchRow(setting, setting.title, setting.summary, null, null, 22, 0,
                true);
    }

    /**
     * A switch: its icon, name and line under it, and the switch at the end. Tapping anywhere on
     * the row flips it.
     *
     * @param lead its icon: a thin line icon, or a patch's tile for the patch's own switch
     * @param withMenu long pressing the row opens its menu, and a dot shows while it's changed
     */
    View switchRow(BooleanSetting setting, String title, String summary, BooleanListener listener, View lead,
                   int leadDp, int indent, boolean withMenu) {
        return switchRow(setting, title, summary, listener, lead, leadDp, indent, withMenu, false);
    }

    /** @param help a "?" after the name even without its menu and dot, as on a patch's own switch */
    View switchRow(BooleanSetting setting, String title, String summary, BooleanListener listener, View lead,
                   int leadDp, int indent, boolean withMenu, boolean help) {
        LinearLayout row = menu.settingRow(lead, leadDp, indent);
        row.addView(withMenu ? menu.labels(title, summary, false, setting)
                        : help ? menu.labels(title, summary, false, setting, false) : menu.labels(title, summary, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        SpringSwitch toggle = new SpringSwitch(activity, dark, pal().accent);
        toggle.setChecked(setting.get(), false);
        toggle.setContentDescription(Tr.t(title));
        toggle.setListener(checked -> {
            setting.set(checked, activity);
            menu.restart.trackChange(setting, !checked, checked);
            menu.refreshDots(setting);
            if (listener != null) listener.onChanged(checked);
            menu.patchPages.refreshBound();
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
        if (withMenu) menu.attachLongPress(row, setting);
        return row;
    }

    /**
     * A number: a thick pill slider with the setting's icon and name inside and its value at the
     * end (tap the value to type one), its ends and the default under it (tap the default to go
     * back to it), and what it does under that.
     */
    View sliderRow(IntSetting setting, int indent) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPaddingRelative(dp(18 + indent), dp(10), dp(20), dp(10));
        ValueSlider slider = new ValueSlider(activity, p, setting, setting::format,
                null, new ValueSlider.Listener() {
            @Override
            public void moved(int value) {
                // A live one is stored as it moves, so what's drawn from it (a swatch) follows.
                if (!setting.live || value == setting.get()) return;
                setting.store(value);
                menu.patchPages.refreshPage();
            }

            @Override
            public void set(int before, int after) {
                setting.set(after, activity);
                menu.restart.trackChange(setting, before, after);
                menu.refreshDots(setting);
                menu.patchPages.refreshBound();
            }
        });
        slider.setContentDescription(Tr.t(setting.title));
        slider.setOnLongPress(() -> menu.sheets.showSettingMenu(setting));
        if (TextUtils.isEmpty(setting.help)) {
            row.addView(slider, SettingsMenu.matchWrap());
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
            row.addView(line, SettingsMenu.matchWrap());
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
    View choiceRow(ChoiceSetting setting, int indent) {
        Fluid.Palette p = pal();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, dp(12));
        LinearLayout head = menu.settingRow(null, 22, indent);
        head.setMinimumHeight(dp(52));
        head.setBackground(null);
        LinearLayout labels = menu.labels(setting.title, setting.summary, false, setting);
        // The chosen option's name in the accent, right under the setting's name.
        TextView chosen = Fluid.value(activity, setting.valueText(), p);
        labels.addView(chosen, 1);
        head.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(head);

        if (setting.colors == null && setting.labels.length <= 5) {
            Fluid.Segmented segmented = new Fluid.Segmented(activity, p, setting.labels, setting.get(), 40, 14);
            // The control says which one is chosen: not again in words under the name.
            chosen.setVisibility(View.GONE);
            segmented.setListener(index -> {
                Object before = setting.value();
                setting.set(index, activity);
                menu.restart.trackChange(setting, before, setting.value());
                menu.refreshDots(setting);
                chosen.setText(Tr.t(setting.valueText()));
                menu.patchPages.refreshBound();
            });
            LinearLayout.LayoutParams segLp = SettingsMenu.matchWrap();
            segLp.setMargins(0, dp(2), 0, 0);
            segLp.setMarginStart(dp(20 + indent));
            segLp.setMarginEnd(dp(20));
            row.addView(segmented, segLp);
            menu.attachLongPress(head, setting);
            return row;
        }

        if (setting.colors != null) {
            row.addView(swatches(setting, indent, chosen));
            menu.attachLongPress(head, setting);
            return row;
        }

        LinearLayout options = new LinearLayout(activity);
        options.setGravity(Gravity.CENTER_VERTICAL);
        options.setPaddingRelative(dp(18 + 34 + 16 + indent), 0, dp(20), 0);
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
                Object before = setting.value();
                setting.set(index, activity);
                menu.restart.trackChange(setting, before, setting.value());
                menu.refreshDots(setting);
                chosen.setText(Tr.t(setting.valueText()));
                markChoice(chips, index);
                menu.patchPages.refreshBound();
            });
            chips.add(chip);
            options.addView(chip);
        }
        markChoice(chips, setting.get());
        android.widget.HorizontalScrollView scroller = new android.widget.HorizontalScrollView(activity);
        scroller.setHorizontalScrollBarEnabled(false);
        scroller.setClipToPadding(false);
        scroller.addView(options);
        row.addView(scroller, SettingsMenu.matchWrap());
        menu.attachLongPress(head, setting);
        return row;
    }

    /**
     * The options of a choice of colors, side by side in equal columns: a swatch with its name
     * under it (see {@link SwatchRow}), as the colors can be close (several near black). Each swatch's color is worked
     * out again after every change on the page, so one drawn from other settings follows them.
     */
    private View swatches(ChoiceSetting setting, int indent, TextView chosenName) {
        Fluid.Palette p = pal();
        SwatchRow options = new SwatchRow(activity, dp(46));
        options.setPaddingRelative(dp(12 + indent), dp(4), dp(12), 0);
        List<View> chips = new ArrayList<>();
        List<TextView> names = new ArrayList<>();
        for (int i = 0; i < setting.labels.length; i++) {
            final int index = i;
            LinearLayout column = new LinearLayout(activity);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.CENTER_HORIZONTAL);
            column.setPadding(0, dp(4), 0, dp(4));
            Swatch swatch = new Swatch(setting.colors.color(i));
            swatch.setClickable(false);
            swatch.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            column.addView(swatch, new LinearLayout.LayoutParams(dp(46), dp(46)));
            TextView name = Fluid.text(activity, setting.labels[i], 12, p.sub, Fluid.MEDIUM);
            name.setGravity(Gravity.CENTER);
            name.setPadding(dp(1), dp(6), dp(1), 0);
            column.addView(name, SettingsMenu.matchWrap());
            column.setContentDescription(Tr.t(setting.labels[i]));
            column.setClickable(true);
            column.setFocusable(true);
            column.setBackground(menu.ripple());
            column.setOnClickListener(v -> {
                if (setting.get() == index) return;
                Object before = setting.value();
                setting.set(index, activity);
                menu.restart.trackChange(setting, before, setting.value());
                menu.refreshDots(setting);
                chosenName.setText(Tr.t(setting.valueText()));
                markSwatches(chips, names, index);
                menu.patchPages.refreshBound();
            });
            SettingsMenu.dipOnPress(column, swatch, SettingsMenu.PRESS_ICON);
            chips.add(swatch);
            names.add(name);
            options.add(column, name);
        }
        markSwatches(chips, names, setting.get());
        // A color drawn from other settings (a custom one) follows them, even while they slide.
        menu.patchPages.onPageChange(() -> {
            for (int i = 0; i < chips.size(); i++) ((Swatch) chips.get(i)).setColor(setting.colors.color(i));
        });
        return options;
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
            paint.setColor(0x26FFFFFF);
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
