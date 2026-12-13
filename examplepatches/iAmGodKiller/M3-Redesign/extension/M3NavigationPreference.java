package app.morphe.extension.music.patches.miniplayer;

import android.content.Context;
import android.content.res.ColorStateList;
import android.preference.Preference;
import android.preference.PreferenceManager;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.shared.settings.preference.SettingPreference;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;

/**
 * Native Morphe dual-slider preference for paired M3 Redesign geometry/glass controls:
 * - Navigation bar corner roundness (Outer + Inner roundness)
 * - Navigation bar opacity & blur (Opacity + Blur radius)
 * - Search button opacity & blur (Opacity + Blur radius)
 */
@SuppressWarnings({"unused", "deprecation"})
public class M3NavigationPreference extends Preference implements SettingPreference {

    private static final int ROUNDNESS_MIN_PCT = 0;
    private static final int ROUNDNESS_MAX_PCT = 100;
    private static final int OPACITY_MIN_PCT = 20;
    private static final int OPACITY_MAX_PCT = 100;
    private static final int BLUR_MIN_DP = 0;
    private static final int BLUR_MAX_DP = 40;

    private static final float HEADER_TEXT_SIZE_SP = 14f;
    private static final float VALUE_TEXT_SIZE_SP = 15f;
    private static final float BOUND_TEXT_SIZE_SP = 13f;
    private static final float HINT_TEXT_SIZE_SP = 12.5f;
    private static final float HINT_ALPHA = 0.72f;

    private static final class DualSliderSpec {
        final IntegerSetting firstSetting;
        final String firstLabel;
        final int firstMin;
        final int firstMax;
        final String firstUnit;

        final IntegerSetting secondSetting;
        final String secondLabel;
        final int secondMin;
        final int secondMax;
        final String secondUnit;

        final String hint;

        DualSliderSpec(
                IntegerSetting firstSetting,
                String firstLabel,
                int firstMin,
                int firstMax,
                String firstUnit,
                IntegerSetting secondSetting,
                String secondLabel,
                int secondMin,
                int secondMax,
                String secondUnit,
                String hint
        ) {
            this.firstSetting = firstSetting;
            this.firstLabel = firstLabel;
            this.firstMin = firstMin;
            this.firstMax = firstMax;
            this.firstUnit = firstUnit;
            this.secondSetting = secondSetting;
            this.secondLabel = secondLabel;
            this.secondMin = secondMin;
            this.secondMax = secondMax;
            this.secondUnit = secondUnit;
            this.hint = hint;
        }
    }

    public M3NavigationPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public M3NavigationPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public M3NavigationPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public M3NavigationPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setPersistent(false);
        setSelectable(true);
    }

    @Override
    protected void onAttachedToHierarchy(PreferenceManager preferenceManager) {
        super.onAttachedToHierarchy(preferenceManager);
        updateFromSetting();
    }

    @Override
    public void updateFromSetting() {
        try {
            DualSliderSpec spec = resolveSpec(getKey());
            if (spec == null) {
                return;
            }
            final int firstVal = clamp(spec.firstSetting.get(), spec.firstMin, spec.firstMax);
            final int secondVal = clamp(spec.secondSetting.get(), spec.secondMin, spec.secondMax);
            setSummary(spec.firstLabel + ": " + formatValue(firstVal, spec.firstUnit)
                    + "  |  " + spec.secondLabel + ": " + formatValue(secondVal, spec.secondUnit));
            setEnabled(spec.firstSetting.isAvailable() && spec.secondSetting.isAvailable());
        } catch (Exception ex) {
            Logger.printException(() -> "M3NavigationPreference.updateFromSetting failure", ex);
        }
    }

    @Override
    protected void onClick() {
        try {
            Context context = getContext();
            DualSliderSpec spec = resolveSpec(getKey());
            if (context == null || spec == null) {
                return;
            }
            showDualSliderDialog(context, spec);
        } catch (Exception ex) {
            Logger.printException(() -> "M3NavigationPreference.onClick failure", ex);
        }
    }

    private void showDualSliderDialog(Context context, DualSliderSpec spec) {
        TypedValue tv = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.colorAccent, tv, true);
        final int colorAccent = tv.data;
        final int fg = ThemeUtils.getAppForegroundColor();

        final int initialFirst = clamp(spec.firstSetting.get(), spec.firstMin, spec.firstMax);
        final int initialSecond = clamp(spec.secondSetting.get(), spec.secondMin, spec.secondMax);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, Dim.dp8, 0, Dim.dp8);

        SliderControls firstControls = addSliderSection(
                context,
                container,
                spec.firstLabel,
                spec.firstMin,
                spec.firstMax,
                initialFirst,
                spec.firstUnit,
                colorAccent,
                fg,
                false
        );

        SliderControls secondControls = addSliderSection(
                context,
                container,
                spec.secondLabel,
                spec.secondMin,
                spec.secondMax,
                initialSecond,
                spec.secondUnit,
                colorAccent,
                fg,
                true
        );

        TextView hintView = new TextView(context);
        hintView.setTextColor(fg);
        hintView.setAlpha(HINT_ALPHA);
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, HINT_TEXT_SIZE_SP);
        hintView.setText(spec.hint);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        hintParams.topMargin = Dim.dp12;
        container.addView(hintView, hintParams);

        CharSequence title = getTitle();
        new CustomDialog.Builder(context)
                .setTitle(title != null ? title.toString() : "Customize")
                .addContent(container)
                .setOkButton(() -> {
                    final int newFirst = spec.firstMin + firstControls.seekBar.getProgress();
                    final int newSecond = spec.secondMin + secondControls.seekBar.getProgress();
                    spec.firstSetting.save(newFirst);
                    spec.secondSetting.save(newSecond);
                    updateFromSetting();
                })
                .setCancelButton()
                .setNeutralButton("Reset", () -> {
                    final int defFirst = clamp(spec.firstSetting.defaultValue, spec.firstMin, spec.firstMax);
                    final int defSecond = clamp(spec.secondSetting.defaultValue, spec.secondMin, spec.secondMax);
                    firstControls.seekBar.setProgress(defFirst - spec.firstMin);
                    firstControls.valueLabel.setText(formatValue(defFirst, spec.firstUnit));
                    secondControls.seekBar.setProgress(defSecond - spec.secondMin);
                    secondControls.valueLabel.setText(formatValue(defSecond, spec.secondUnit));
                    spec.firstSetting.save(defFirst);
                    spec.secondSetting.save(defSecond);
                    updateFromSetting();
                })
                .keepOpenOnNeutralClick()
                .show();
    }

    private static final class SliderControls {
        final SeekBar seekBar;
        final TextView valueLabel;

        SliderControls(SeekBar seekBar, TextView valueLabel) {
            this.seekBar = seekBar;
            this.valueLabel = valueLabel;
        }
    }

    private static SliderControls addSliderSection(
            Context context,
            LinearLayout parent,
            String label,
            int min,
            int max,
            int initialValue,
            String unit,
            int colorAccent,
            int fg,
            boolean addTopSpacing
    ) {
        LinearLayout headerRow = new LinearLayout(context);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        if (addTopSpacing) {
            headerParams.topMargin = Dim.dp16;
        }
        headerParams.bottomMargin = Dim.dp6;

        TextView titleView = new TextView(context);
        titleView.setText(label);
        titleView.setTextColor(fg);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADER_TEXT_SIZE_SP);
        headerRow.addView(titleView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valueLabel = new TextView(context);
        valueLabel.setText(formatValue(initialValue, unit));
        valueLabel.setTextColor(colorAccent);
        valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, VALUE_TEXT_SIZE_SP);
        headerRow.addView(valueLabel, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        parent.addView(headerRow, headerParams);

        LinearLayout sliderRow = new LinearLayout(context);
        sliderRow.setOrientation(LinearLayout.HORIZONTAL);
        sliderRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView minLabel = new TextView(context);
        minLabel.setText(formatValue(min, unit));
        minLabel.setTextColor(fg);
        minLabel.setAlpha(HINT_ALPHA);
        minLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, BOUND_TEXT_SIZE_SP);
        sliderRow.addView(minLabel, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        SeekBar seekBar = new SeekBar(context);
        seekBar.setMax(max - min);
        seekBar.setProgress(initialValue - min);
        seekBar.setProgressTintList(ColorStateList.valueOf(colorAccent));
        seekBar.setThumbTintList(ColorStateList.valueOf(colorAccent));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                valueLabel.setText(formatValue(min + progress, unit));
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });

        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        barParams.setMarginStart(Dim.dp8);
        barParams.setMarginEnd(Dim.dp8);
        sliderRow.addView(seekBar, barParams);

        TextView maxLabel = new TextView(context);
        maxLabel.setText(formatValue(max, unit));
        maxLabel.setTextColor(fg);
        maxLabel.setAlpha(HINT_ALPHA);
        maxLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, BOUND_TEXT_SIZE_SP);
        sliderRow.addView(maxLabel, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        parent.addView(sliderRow, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        return new SliderControls(seekBar, valueLabel);
    }

    @Nullable
    private static DualSliderSpec resolveSpec(@Nullable String key) {
        if (key == null) {
            return null;
        }
        if (M3NavigationFilter.BAR_OUTER_ROUNDNESS_PCT.key.equals(key)) {
            return new DualSliderSpec(
                    M3NavigationFilter.BAR_OUTER_ROUNDNESS_PCT,
                    "Outer",
                    ROUNDNESS_MIN_PCT,
                    ROUNDNESS_MAX_PCT,
                    "%",
                    M3NavigationFilter.BAR_INNER_ROUNDNESS_PCT,
                    "Inner",
                    ROUNDNESS_MIN_PCT,
                    ROUNDNESS_MAX_PCT,
                    "%",
                    "Controls outer capsule edge roundness and inner split corner roundness."
            );
        }
        if (M3NavigationFilter.BAR_OPACITY_PCT.key.equals(key)) {
            return new DualSliderSpec(
                    M3NavigationFilter.BAR_OPACITY_PCT,
                    "Opacity",
                    OPACITY_MIN_PCT,
                    OPACITY_MAX_PCT,
                    "%",
                    M3NavigationFilter.BLUR_RADIUS_DP,
                    "Blur",
                    BLUR_MIN_DP,
                    BLUR_MAX_DP,
                    " dp",
                    "Adjusts frosted glass tint opacity and live backdrop blur radius for the navigation bar."
            );
        }
        if (M3NavigationFilter.SEARCH_OPACITY_PCT.key.equals(key)) {
            return new DualSliderSpec(
                    M3NavigationFilter.SEARCH_OPACITY_PCT,
                    "Opacity",
                    OPACITY_MIN_PCT,
                    OPACITY_MAX_PCT,
                    "%",
                    M3NavigationFilter.SEARCH_BLUR_RADIUS_DP,
                    "Blur",
                    BLUR_MIN_DP,
                    BLUR_MAX_DP,
                    " dp",
                    "Adjusts frosted glass tint opacity and live backdrop blur radius for the wavy search button."
            );
        }
        return null;
    }

    private static String formatValue(int value, String unit) {
        if (" dp".equals(unit) && value == 0) {
            return "Off";
        }
        return value + unit;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
