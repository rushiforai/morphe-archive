/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-17 from hxreborn/morphe-patches (commit 51cd782),
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/NavigationBarPage.java and
 * NavigationBarRows.java: package renamed; built with plain framework views for the Heval Controls
 * Patch settings screen (a page row opens it through create(Activity, Runnable, Runnable)) instead
 * of hxreborn's patches menu; the restart reminder is a note with a Restart now action; translated
 * strings and icons removed.
 * 2026-12-18: a Preset row (Default, iOS, Clear, Solid and My preset), Style and Tint colour
 * choices, Refraction, Shine and Grain sliders, a Rounded ends switch and a three-way Labels row.
 * 2026-12-18: a Behaviour group with the Hide on scroll switch.
 * 2026-12-18: the Search button switch and its side, where the app has a search screen (#279), with
 * a hint when the live bar had no room for the button.
 * 2026-12-19: slider rows offset by the setting's smallest position.
 * 2026-12-23: takes the colours of the Patch settings screen (create with a colour array) and draws its
 * switches, sliders and rows like that screen; without them it keeps the app theme's colours.
 * 2026-12-25: where the bar is drawn solid (GlassUnits.drawsSolid, #278) Style is greyed out on Tinted and the
 * Preset dialog lists only the presets that work without blur.
 */
package app.template.extension.truecaller.glass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/**
 * The "Navigation bar" page of Patch settings: a live preview of the floating bar and its glass,
 * labels, selection and size settings, saved in the app's own preferences file (see
 * {@link FloatingBarSetting#PREFERENCES}). The bar reads them when it is created, so changes apply
 * after a restart.
 */
@SuppressWarnings("unused")
public final class NavigationBarPage {

    static final String TITLE = "Navigation bar";

    static final String NOTE = "Changes here apply after a restart.";

    static final String RESET_TITLE = "Reset navigation bar";

    static final String RESET_QUESTION = "Reset navigation bar settings?";

    private static final int INSET_DP = 16;

    private final Activity activity;

    private final Runnable close;

    private final Runnable restart;

    private final int textColor;

    private final int secondaryColor;

    private final int accentColor;

    private final int cardColor;

    /** The Patch settings screen's colours (see {@link #create(Activity, Runnable, Runnable, int[])}), or null. */
    private final int[] hostColors;

    /** Null below FloatingNavigationBar.MIN_SDK, where the floating bar is never installed. */
    private final GlassPreview preview;

    private final LinearLayout settingsColumn;

    private final Map<SelectionSetting, LinearLayout> dependentRows = new EnumMap<>(SelectionSetting.class);

    /** The sliders that need the Frosted style, greyed out while the style is Tinted. */
    private final List<SliderRow> frostedRows = new ArrayList<>();

    private TextView presetSummary;

    /** One slider row's views, kept to grey it out. */
    private static final class SliderRow {
        final SliderSetting slider;

        final LinearLayout row;

        final SeekBar bar;

        final TextView description;

        SliderRow(SliderSetting slider, LinearLayout row, SeekBar bar, TextView description) {
            this.slider = slider;
            this.row = row;
            this.bar = bar;
            this.description = description;
        }
    }

    private NavigationBarPage(Activity activity, Runnable close, Runnable restart, int[] hostColors) {
        this.activity = activity;
        this.close = close;
        this.restart = restart;
        this.hostColors = hostColors != null && hostColors.length >= HOST_COLORS ? hostColors : null;
        final TypedArray colors = activity.obtainStyledAttributes(new int[] { android.R.attr.textColorPrimary,
                android.R.attr.textColorSecondary, android.R.attr.colorAccent, android.R.attr.colorBackground });
        try {
            if (this.hostColors != null) {
                this.textColor = this.hostColors[TEXT];
                this.secondaryColor = this.hostColors[SECONDARY];
                this.accentColor = this.hostColors[ACCENT];
                this.cardColor = this.hostColors[SURFACE];
            } else {
                this.textColor = colors.getColor(0, Color.BLACK);
                this.secondaryColor = colors.getColor(1, Color.DKGRAY);
                this.accentColor = colors.getColor(2, 0xFF1A73E8);
                this.cardColor = blend(colors.getColor(3, Color.WHITE), this.textColor, 0.06f);
            }
        } finally {
            colors.recycle();
        }
        this.preview = Build.VERSION.SDK_INT >= FloatingNavigationBar.MIN_SDK ? new GlassPreview(activity, this.cardColor, this.textColor) : null;
        this.settingsColumn = column();
    }

    /**
     * Called by the Patch settings screen (HevalControlsActivity.openPage) through reflection.
     *
     * @param close returns to the Patch settings screen
     * @param restart restarts the app
     */
    public static View create(Activity activity, Runnable close, Runnable restart) {
        return create(activity, close, restart, null);
    }

    /** Positions in the colour array, the order HevalControlsActivity.pageColors writes. */
    private static final int BACKGROUND = 0, SURFACE = 1, SURFACE_VARIANT = 2, TEXT = 3, SECONDARY = 4, ACCENT = 5,
            ON_ACCENT = 6, OUTLINE = 7, HOST_COLORS = 8;

    /** The same page in the colours of the Patch settings screen; null keeps the app theme's colours. */
    public static View create(Activity activity, Runnable close, Runnable restart, int[] hostColors) {
        return new NavigationBarPage(activity, close, restart, hostColors).build();
    }

    private View build() {
        final LinearLayout page = column();
        page.addView(appBar());
        final int inset = dp(INSET_DP);
        final LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewParams.setMargins(inset, 0, inset, dp(8));
        if (this.preview != null) {
            page.addView(this.preview, previewParams);
        } else {
            page.addView(text("The floating navigation bar needs Android " + FloatingNavigationBar.MIN_ANDROID + " or later.", 14, this.secondaryColor,
                    false), previewParams);
        }
        this.settingsColumn.setPadding(inset, 0, inset, dp(24));
        showSettings();
        final ScrollView scroll = new ScrollView(this.activity);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.addView(this.settingsColumn, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return page;
    }

    private View appBar() {
        final LinearLayout bar = new LinearLayout(this.activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(dp(56));
        bar.setPadding(dp(4), 0, dp(INSET_DP), 0);
        final TextView back = text("\u2190", 22, this.textColor, false);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setClickable(true);
        back.setFocusable(true);
        back.setOnClickListener((view) -> this.close.run());
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        final TextView title = text(TITLE, 20, this.textColor, this.hostColors == null);
        heading(title);
        final LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.setMarginStart(dp(8));
        bar.addView(title, titleParams);
        return bar;
    }

    private void showSettings() {
        this.settingsColumn.removeAllViews();
        this.frostedRows.clear();
        this.settingsColumn.addView(note());
        final LinearLayout look = card();
        this.presetSummary = choiceRow(look, "Preset", "Sets the glass, edge, labels and size at once",
                GlassPreset.summary(this.activity), (view) -> showPresets());
        this.settingsColumn.addView(look);

        final LinearLayout glass = card();
        if (GlassUnits.drawsSolid()) {
            solidStyleRow(glass);
        } else {
            addChoice(glass, GlassChoice.STYLE);
        }
        addChoice(glass, GlassChoice.TINT);
        for (GlassSetting slider : Arrays.asList(GlassSetting.BLUR_RADIUS, GlassSetting.OPACITY,
                GlassSetting.REFRACTION)) {
            sliderRow(glass, slider);
        }
        this.settingsColumn.addView(sectionHeader("Glass"));
        this.settingsColumn.addView(glass);

        final LinearLayout edge = card();
        sliderRow(edge, GlassSetting.SHINE);
        sliderRow(edge, GlassSetting.GRAIN);
        sliderRow(edge, FloatingBarSetting.EDGE);
        switchRow(edge, GlassChoice.ROUND_ENDS.title(), GlassChoice.ROUND_ENDS.description(),
                GlassChoice.hasRoundEnds(this.activity), true, (round) -> GlassChoice.ROUND_ENDS.write(this.activity,
                        GlassChoice.ROUND_ENDS.valueAt(round ? 0 : 1)));
        this.settingsColumn.addView(sectionHeader("Edge and shine"));
        this.settingsColumn.addView(edge);
        showFrostedAvailability();

        final LinearLayout labels = card();
        final LabelsMode[] modes = LabelsMode.values();
        choiceRow(labels, "Labels", "Shows the tab names under the icons",
                LABELS_MODE_TITLES[LabelsSetting.mode(this.activity).ordinal()],
                (view) -> pick("Labels", LABELS_MODE_TITLES, LabelsSetting.mode(this.activity).ordinal(), (which) -> {
                    LabelsSetting.setMode(this.activity, modes[which]);
                    ((TextView) view.findViewWithTag(VALUE_TAG)).setText(LABELS_MODE_TITLES[which]);
                    stateDescription(view, LABELS_MODE_TITLES[which]);
                }));
        this.settingsColumn.addView(sectionHeader("Labels"));
        this.settingsColumn.addView(labels);
        addSelectionRows();
        addSliders("Size", new ArrayList<>(FloatingBarSetting.sizeSettings()));
        addBehaviourRows();
        this.settingsColumn.addView(resetButton());
    }

    /** The Behaviour switches and the search button side (not part of any preset). */
    private void addBehaviourRows() {
        final LinearLayout group = card();
        for (BehaviourSetting behaviour : BehaviourSetting.values()) {
            if (!behaviour.isAvailable()) {
                continue;
            }
            switchRow(group, behaviour.title(), behaviourDescription(behaviour), behaviour.isEnabled(this.activity),
                    true, (enabled) -> behaviour.setEnabled(this.activity, enabled));
            if (behaviour == BehaviourSetting.SEARCH_BUTTON) {
                addChoice(group, GlassChoice.SEARCH_SIDE);
            }
        }
        this.settingsColumn.addView(sectionHeader("Behaviour"));
        this.settingsColumn.addView(group);
    }

    /** Shown under the Search button switch when the live bar had no room for the button. */
    static final String SEARCH_NO_ROOM = "Hidden now: not enough room beside the bar. Try fewer tabs or Labels off";

    private String behaviourDescription(BehaviourSetting behaviour) {
        if (behaviour == BehaviourSetting.SEARCH_BUTTON && behaviour.isEnabled(this.activity)
                && Build.VERSION.SDK_INT >= FloatingNavigationBar.MIN_SDK && FloatingNavigationView.searchButtonHasNoRoom()) {
            return SEARCH_NO_ROOM;
        }
        return behaviour.description();
    }

    private View note() {
        final LinearLayout row = new LinearLayout(this.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(4));
        row.addView(text(NOTE, 14, this.secondaryColor, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView restartNow = text("Restart now", 14, this.accentColor, true);
        restartNow.setPadding(dp(12), dp(12), 0, dp(12));
        restartNow.setClickable(true);
        restartNow.setFocusable(true);
        restartNow.setOnClickListener((view) -> this.restart.run());
        row.addView(restartNow);
        return row;
    }

    private void addSelectionRows() {
        final LinearLayout group = card();
        this.dependentRows.clear();
        for (SelectionSetting selection : SelectionSetting.values()) {
            if (!selection.isSupported()) {
                switchRow(group, selection.title(), selection.description(), false, false, (enabled) -> {
                });
                continue;
            }
            final LinearLayout row = switchRow(group, selection.title(), selection.description(),
                    selection.isEnabled(this.activity), true, (enabled) -> saveSelection(selection, enabled));
            if (selection.requiredSetting() != null) {
                this.dependentRows.put(selection, row);
                showAvailability(selection, row, selection.requiredSetting().isActive(this.activity));
            }
        }
        this.settingsColumn.addView(sectionHeader("Selection"));
        this.settingsColumn.addView(group);
    }

    private void saveSelection(SelectionSetting selection, boolean enabled) {
        selection.setEnabled(this.activity, enabled);
        for (Map.Entry<SelectionSetting, LinearLayout> dependent : this.dependentRows.entrySet()) {
            if (dependent.getKey().requiredSetting() == selection) {
                showAvailability(dependent.getKey(), dependent.getValue(), selection.isActive(this.activity));
            }
        }
    }

    /** A setting that needs another one is greyed out, with "Requires ..." as its description. */
    private void showAvailability(SelectionSetting selection, LinearLayout row, boolean available) {
        final LinearLayout labels = (LinearLayout) row.getChildAt(0);
        final TextView description = (TextView) labels.getChildAt(1);
        description.setText(available ? selection.description() : selection.requirement());
        final View toggle = row.getChildAt(1);
        toggle.setEnabled(available);
        row.setEnabled(available);
        row.setAlpha(available ? 1f : 0.5f);
    }

    private void addSliders(String title, List<SliderSetting> sliders) {
        final LinearLayout group = card();
        for (SliderSetting slider : sliders) {
            sliderRow(group, slider);
        }
        this.settingsColumn.addView(sectionHeader(title));
        this.settingsColumn.addView(group);
    }

    /** Titles of the Labels row, in LabelsMode order. */
    static final String[] LABELS_MODE_TITLES = { "Always", "Selected tab only", "Off" };

    private static final String VALUE_TAG = "value";

    interface ChoiceListener {
        void onPicked(int which);
    }

    /** A row with a title, a description and the current value; a tap runs the click listener. */
    private TextView choiceRow(LinearLayout group, String title, String description, String value,
            View.OnClickListener click) {
        final LinearLayout row = new LinearLayout(this.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setMinimumHeight(dp(56));
        final LinearLayout labels = column();
        labels.addView(text(title, 16, this.textColor, false));
        labels.addView(text(description, 13, this.secondaryColor, false));
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView shown = text(value, 14, this.accentColor, true);
        shown.setTag(VALUE_TAG);
        final LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        valueParams.setMarginStart(dp(12));
        row.addView(shown, valueParams);
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(title);
        stateDescription(row, value);
        row.setOnClickListener(click);
        group.addView(row);
        return shown;
    }

    private void addChoice(LinearLayout group, GlassChoice choice) {
        final String[] labels = choice.labels();
        choiceRow(group, choice.title(), choice.description(), choice.label(choice.read(this.activity)),
                (view) -> pick(choice.title(), labels, choice.indexOf(choice.read(this.activity)), (which) -> {
                    choice.write(this.activity, choice.valueAt(which));
                    ((TextView) view.findViewWithTag(VALUE_TAG)).setText(labels[which]);
                    stateDescription(view, labels[which]);
                    if (choice == GlassChoice.STYLE) {
                        showFrostedAvailability();
                    }
                }));
    }

    /** The Style row where Android has no blur: always Tinted, greyed out, with the reason. */
    private void solidStyleRow(LinearLayout group) {
        final TextView value = choiceRow(group, GlassChoice.STYLE.title(), GlassChoice.SOLID_REQUIREMENT,
                GlassChoice.STYLE.label(GlassChoice.TINTED), null);
        final View row = (View) value.getParent();
        row.setClickable(false);
        row.setEnabled(false);
        row.setAlpha(0.5f);
    }

    /** A single-choice dialog; picking an entry saves it through the listener and updates the preview. */
    private void pick(String title, String[] entries, int checked, ChoiceListener listener) {
        new AlertDialog.Builder(this.activity)
                .setTitle(title)
                .setSingleChoiceItems(entries, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (which != checked) {
                        listener.onPicked(which);
                        updatePreview();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** The Preset dialog: the presets, My preset when saved, and a button to save or remove My preset. */
    private void showPresets() {
        final Map<String, String> mine = GlassPreset.myPreset(this.activity);
        final String current = GlassPreset.summary(this.activity);
        final List<GlassPreset> offered = GlassPreset.offered();
        final List<String> titles = GlassPreset.titles();
        if (mine != null) {
            titles.add(GlassPreset.MY_PRESET_TITLE);
        }
        final boolean currentIsMine = GlassPreset.MY_PRESET_TITLE.equals(current);
        final AlertDialog.Builder dialog = new AlertDialog.Builder(this.activity)
                .setTitle("Preset")
                .setSingleChoiceItems(titles.toArray(new String[0]), titles.indexOf(current), (shown, which) -> {
                    shown.dismiss();
                    if (which < offered.size()) {
                        offered.get(which).apply(this.activity);
                    } else if (mine != null) {
                        GlassPreset.apply(this.activity, mine);
                    }
                    showSettings();
                    updatePreview();
                })
                .setNegativeButton(android.R.string.cancel, null);
        if (currentIsMine) {
            dialog.setNeutralButton("Remove My preset", (shown, which) -> {
                GlassPreset.removeMyPreset(this.activity);
                updatePreview();
            });
        } else {
            dialog.setNeutralButton("Save as My preset", (shown, which) -> {
                GlassPreset.saveMyPreset(this.activity);
                updatePreview();
            });
        }
        dialog.show();
    }

    /** Greys out the sliders that need the Frosted style while it is Tinted. */
    private void showFrostedAvailability() {
        final boolean frosted = GlassChoice.isFrosted(this.activity);
        for (SliderRow row : this.frostedRows) {
            final boolean available = frosted && row.slider.isSupported();
            row.bar.setEnabled(available);
            row.row.setAlpha(available ? 1f : 0.5f);
            row.description.setText(!row.slider.isSupported() || frosted ? row.slider.description()
                    : GlassSetting.FROSTED_REQUIREMENT);
        }
    }

    private void sliderRow(LinearLayout group, SliderSetting slider) {
        final LinearLayout row = column();
        row.setPadding(dp(16), dp(12), dp(16), dp(8));
        final LinearLayout top = new LinearLayout(this.activity);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(text(slider.title(), 16, this.textColor, false),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final int start = slider.read(this.activity);
        final TextView value = text(slider.label(start), 14, this.accentColor, true);
        top.addView(value);
        row.addView(top);
        final TextView description = text(slider.description(), 13, this.secondaryColor, false);
        row.addView(description);
        final SeekBar bar = new SeekBar(this.activity);
        if (this.hostColors != null) {
            bar.setProgressTintList(ColorStateList.valueOf(this.accentColor));
            bar.setThumbTintList(ColorStateList.valueOf(this.accentColor));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(this.hostColors[OUTLINE]));
        }
        bar.setMax(slider.max() - slider.min());
        bar.setProgress(start - slider.min());
        bar.setEnabled(slider.isSupported());
        bar.setContentDescription(slider.title());
        stateDescription(bar, slider.label(start));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                final int position = progress + slider.min();
                slider.write(NavigationBarPage.this.activity, position);
                value.setText(slider.label(position));
                stateDescription(seekBar, slider.label(position));
                updatePreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        row.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        if (!slider.isSupported()) {
            row.setAlpha(0.5f);
        }
        if (slider instanceof GlassSetting glass && glass.needsFrosted()) {
            this.frostedRows.add(new SliderRow(slider, row, bar, description));
        }
        group.addView(row);
    }

    interface SwitchChangeListener {
        void onChanged(boolean checked);
    }

    private LinearLayout switchRow(LinearLayout group, String title, String description, boolean checked,
            boolean supported, SwitchChangeListener listener) {
        final LinearLayout row = new LinearLayout(this.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setMinimumHeight(dp(56));
        final LinearLayout labels = column();
        labels.addView(text(title, 16, this.textColor, false));
        labels.addView(text(description, 13, this.secondaryColor, false));
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final Switch toggle = new Switch(this.activity);
        if (this.hostColors != null) {
            styleSwitch(toggle);
        }
        toggle.setChecked(checked);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        final LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.setMarginStart(dp(12));
        row.addView(toggle, toggleParams);
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(title);
        stateDescription(row, checked ? "On" : "Off");
        if (supported) {
            row.setOnClickListener((view) -> {
                if (!row.isEnabled()) {
                    return;
                }
                final boolean now = !toggle.isChecked();
                toggle.setChecked(now);
                stateDescription(row, now ? "On" : "Off");
                listener.onChanged(now);
                updatePreview();
            });
        } else {
            toggle.setEnabled(false);
            row.setEnabled(false);
            row.setAlpha(0.5f);
        }
        group.addView(row);
        return row;
    }

    /** The 52 x 32 dp switch with a check mark of the Patch settings screen. */
    private void styleSwitch(Switch toggle) {
        final int[] on = { android.R.attr.state_checked };
        final int[] off = {};
        final StateListDrawable thumbs = new StateListDrawable();
        thumbs.addState(on, new SwitchThumb(12, this.hostColors[ON_ACCENT], this.accentColor));
        thumbs.addState(off, new SwitchThumb(8, this.hostColors[OUTLINE], 0));
        final StateListDrawable tracks = new StateListDrawable();
        tracks.addState(on, track(this.accentColor, this.accentColor));
        tracks.addState(off, track(this.hostColors[SURFACE_VARIANT], this.hostColors[OUTLINE]));
        toggle.setShowText(false);
        toggle.setSplitTrack(false);
        toggle.setSwitchMinWidth(dp(52));
        toggle.setThumbTintList(null);
        toggle.setTrackTintList(null);
        toggle.setThumbDrawable(thumbs);
        toggle.setTrackDrawable(tracks);
    }

    private GradientDrawable track(int fill, int border) {
        final GradientDrawable track = new GradientDrawable();
        track.setColor(fill);
        track.setCornerRadius(dp(16));
        track.setStroke(dp(2), border);
        track.setSize(dp(52), dp(32));
        return track;
    }

    /** A circle in a 32 dp square, with a check mark unless {@code mark} is 0. */
    private final class SwitchThumb extends Drawable {
        private final int radiusDp;

        private final int face;

        private final int mark;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SwitchThumb(int radiusDp, int face, int mark) {
            this.radiusDp = radiusDp;
            this.face = face;
            this.mark = mark;
        }

        @Override
        public void draw(Canvas canvas) {
            final float x = getBounds().exactCenterX();
            final float y = getBounds().exactCenterY();
            final float unit = NavigationBarPage.this.activity.getResources().getDisplayMetrics().density;
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(this.face);
            canvas.drawCircle(x, y, this.radiusDp * unit, this.paint);
            if (this.mark == 0) {
                return;
            }
            final Path check = new Path();
            check.moveTo(x - 4.5f * unit, y + 0.2f * unit);
            check.lineTo(x - 1.5f * unit, y + 3.2f * unit);
            check.lineTo(x + 4.5f * unit, y - 3.2f * unit);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(1.5f * unit);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            this.paint.setColor(this.mark);
            canvas.drawPath(check, this.paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return dp(32);
        }

        @Override
        public int getIntrinsicHeight() {
            return dp(32);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private View resetButton() {
        final TextView reset = text(RESET_TITLE, 16, this.accentColor, true);
        reset.setGravity(Gravity.CENTER);
        reset.setMinHeight(dp(48));
        reset.setClickable(true);
        reset.setFocusable(true);
        final GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(24));
        shape.setStroke(Math.max(1, dp(1)), this.accentColor);
        reset.setBackground(shape);
        reset.setOnClickListener((view) -> new AlertDialog.Builder(this.activity)
                .setTitle(RESET_QUESTION)
                .setMessage("The navigation bar goes back to how it looks by default.")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Reset", (dialog, which) -> reset())
                .show());
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(24);
        reset.setLayoutParams(params);
        return reset;
    }

    /** Puts every Navigation bar value back to its default; other app settings are kept. */
    static void resetAll(Context context) {
        for (GlassSetting slider : GlassSetting.values()) {
            slider.write(context, slider.defaultValue());
        }
        for (FloatingBarSetting slider : FloatingBarSetting.values()) {
            slider.write(context, slider.defaultValue());
        }
        for (GlassChoice choice : GlassChoice.values()) {
            choice.write(context, choice.defaultValue());
        }
        LabelsSetting.reset(context);
        for (SelectionSetting selection : SelectionSetting.values()) {
            selection.setEnabled(context, selection.isEnabledByDefault());
        }
        for (BehaviourSetting behaviour : BehaviourSetting.values()) {
            behaviour.setEnabled(context, behaviour.isEnabledByDefault());
        }
    }

    private void reset() {
        resetAll(this.activity);
        showSettings();
        updatePreview();
    }

    private void updatePreview() {
        if (this.presetSummary != null) {
            final String summary = GlassPreset.summary(this.activity);
            this.presetSummary.setText(summary);
            stateDescription((View) this.presetSummary.getParent(), summary);
        }
        if (this.preview != null) {
            this.preview.update();
        }
    }

    private static void heading(View view) {
        if (Build.VERSION.SDK_INT >= 28) {
            view.setAccessibilityHeading(true);
        }
    }

    private static void stateDescription(View view, String state) {
        if (Build.VERSION.SDK_INT >= 30) {
            view.setStateDescription(state);
        }
    }

    private TextView sectionHeader(String title) {
        final TextView header = text(title, 14, this.accentColor, true);
        header.setPadding(dp(4), dp(20), 0, dp(8));
        heading(header);
        return header;
    }

    private LinearLayout card() {
        final LinearLayout card = column();
        final GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(dp(this.hostColors != null ? 22 : 16));
        shape.setColor(this.cardColor);
        card.setBackground(shape);
        if (this.hostColors != null) {
            // Rows read as separate tiles, like on the Patch settings screen.
            final GradientDrawable gap = new GradientDrawable();
            gap.setColor(this.hostColors[BACKGROUND]);
            gap.setSize(0, dp(2));
            card.setDividerDrawable(gap);
            card.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
        }
        card.setClipToOutline(true);
        return card;
    }

    private LinearLayout column() {
        final LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        final TextView text = new TextView(this.activity);
        text.setText(value);
        text.setTextSize(sizeSp);
        text.setTextColor(color);
        if (bold) {
            // Medium by weight, not by family name: named lookups belong to the app's own font patch.
            text.setTypeface(this.hostColors != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? Typeface.create(Typeface.DEFAULT, 500, false) : Typeface.DEFAULT_BOLD);
        }
        return text;
    }

    private int dp(int value) {
        return Math.round(value * this.activity.getResources().getDisplayMetrics().density);
    }

    /** {@code base} with {@code amount} of {@code over} mixed in, opaque. */
    static int blend(int base, int over, float amount) {
        final float keep = 1f - amount;
        return Color.rgb(Math.round(Color.red(base) * keep + Color.red(over) * amount),
                Math.round(Color.green(base) * keep + Color.green(over) * amount),
                Math.round(Color.blue(base) * keep + Color.blue(over) * amount));
    }

}
