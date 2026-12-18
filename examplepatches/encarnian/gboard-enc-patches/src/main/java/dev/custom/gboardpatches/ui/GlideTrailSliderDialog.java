package dev.custom.gboardpatches.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Interactive Slider Dialog with Light/Dark adaptive styling and live visual preview for:
 * - Trail Fade Duration (Speed): 200ms - 4000ms
 * - Trail Width & Thickness: 2dp - 40dp
 * - Trail Length & Retention: 5 - 100 points
 * - Trail Opacity: 10% - 100%
 * - Rainbow Cycle Speed: 400ms - 8000ms
 * - Backspace Repeat Haptic Interval: 0ms - 150ms
 */
public class GlideTrailSliderDialog {

    public static void show(final Context context, final Object preference, final String key) {
        if (context == null || key == null) return;

        final String title;
        final String subtitle;
        final String unit;
        final int min;
        final int max;
        final int defVal;
        final int[] presets;
        final String[] presetLabels;
        final boolean showTrailPreview;

        if (GlideTrailPreferences.PREF_SPEED_MS.equals(key)) {
            title = "Trail Fade Duration";
            subtitle = "How long the trail stays visible before fading out";
            unit = "ms";
            min = 200;
            max = 4000;
            defVal = 1000;
            presets = new int[] { 400, 750, 1000, 1500, 2000, 3000, 4000 };
            presetLabels = new String[] { "400ms (Fast)", "750ms", "1000ms (Default)", "1500ms", "2000ms (Slow)", "3000ms", "4000ms (Max)" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_WIDTH_DP.equals(key)) {
            title = "Trail Width & Thickness";
            subtitle = "Stroke thickness at the fingertip head";
            unit = "dp";
            min = 2;
            max = 40;
            defVal = 13;
            presets = new int[] { 4, 8, 13, 18, 24, 32, 40 };
            presetLabels = new String[] { "4dp (Thin)", "8dp", "13dp (Default)", "18dp", "24dp (Thick)", "32dp", "40dp (Max)" };
            showTrailPreview = true;
        } else if (GlideTrailPreferences.PREF_LENGTH_PTS.equals(key)) {
            title = "Trail Length & Retention";
            subtitle = "Number of core points before smooth tail taper begins";
            unit = "points";
            min = 5;
            max = 100;
            defVal = 20;
            presets = new int[] { 10, 20, 35, 50, 70, 100 };
            presetLabels = new String[] { "10 pts (Short)", "20 pts (Default)", "35 pts", "50 pts", "70 pts", "100 pts (Ribbon)" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_OPACITY.equals(key)) {
            title = "Trail Opacity";
            subtitle = "Visibility / transparency of the glide trail";
            unit = "%";
            min = 10;
            max = 100;
            defVal = 98;
            presets = new int[] { 25, 50, 75, 98, 100 };
            presetLabels = new String[] { "25% (Subtle)", "50% (Glass)", "75%", "98% (Default)", "100% (Solid)" };
            showTrailPreview = true;
        } else if (GlideTrailPreferences.PREF_RAINBOW_SPEED.equals(key)) {
            title = "Rainbow Cycle Speed";
            subtitle = "Time for one full 360-degree rainbow spectrum loop";
            unit = "ms";
            min = 400;
            max = 8000;
            defVal = 2200;
            presets = new int[] { 500, 1000, 2200, 4000, 6500 };
            presetLabels = new String[] { "500ms (Turbo)", "1000ms (Fast)", "2200ms (Default)", "4000ms (Chill)", "6500ms (Slow)" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_BACKSPACE_INTERVAL.equals(key)) {
            title = "Repeat Haptic Interval";
            subtitle = "Minimum time between haptic pulses while holding backspace (0 = every delete tick)";
            unit = "ms";
            min = 0;
            max = 150;
            defVal = 0;
            presets = new int[] { 0, 35, 55, 80, 110, 150 };
            presetLabels = new String[] { "0ms (Every tick)", "35ms (Crisp)", "55ms", "80ms (Relaxed)", "110ms", "150ms (Slow)" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_ROUNDED_TOP_DP.equals(key)) {
            title = "Top Corner Radius";
            subtitle = "Curvature of the keyboard panel's top corners (applies live; Auto clearance scales automatically)";
            unit = "dp";
            min = 0;
            max = 80;
            defVal = 24;
            presets = new int[] { 0, 16, 24, 32, 44, 56, 68, 80 };
            presetLabels = new String[] { "0dp (Sharp)", "16dp", "24dp (Default)", "32dp", "44dp (Curved)", "56dp (Deep)", "68dp", "80dp (Max)" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_ROUNDED_BOTTOM_DP.equals(key)) {
            title = "Bottom Corner Radius";
            subtitle = "Curvature of the keyboard panel's bottom corners (0 dp = flush with screen edge)";
            unit = "dp";
            min = 0;
            max = 80;
            defVal = 0;
            presets = new int[] { 0, 12, 24, 36, 48, 64, 80 };
            presetLabels = new String[] { "0dp (Sharp)", "12dp", "24dp", "36dp", "48dp", "64dp", "80dp" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_ROUNDED_EXTRA_TOP_DP.equals(key)) {
            title = "Extra Top Toolbar Height";
            subtitle = "Additional top padding added above toolbar icons on top of Auto clearance (works standalone too)";
            unit = "dp";
            min = 0;
            max = 48;
            defVal = 0;
            presets = new int[] { 0, 4, 8, 12, 16, 24, 36, 48 };
            presetLabels = new String[] { "+0dp (Auto)", "+4dp", "+8dp", "+12dp", "+16dp", "+24dp", "+36dp", "+48dp" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_GLASS_BLUR_STRENGTH.equals(key)) {
            title = "Blur Strength";
            subtitle = "Live Gaussian blur radius behind the keyboard (1–100 maps to 1–160 px on Android 12+)";
            unit = "";
            min = 1;
            max = 100;
            defVal = 20;
            presets = new int[] { 10, 20, 35, 50, 75, 100 };
            presetLabels = new String[] { "10 (Subtle)", "20 (Default)", "35 (Medium)", "50 (Frosted)", "75 (Deep)", "100 (Max)" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_GLASS_BG_TRANSPARENCY.equals(key)) {
            title = "Background Transparency";
            subtitle = "How see-through the keyboard panel & toolbar are (higher % = more transparent glass)";
            unit = "%";
            min = 0;
            max = 100;
            defVal = 55;
            presets = new int[] { 0, 20, 35, 55, 70, 85, 100 };
            presetLabels = new String[] { "0% (Solid)", "20%", "35%", "55% (Default)", "70% (Airy)", "85% (Crystal)", "100% (Clear)" };
            showTrailPreview = false;
        } else if (GlideTrailPreferences.PREF_GLASS_KEY_TRANSPARENCY.equals(key)) {
            title = "Keycap Transparency";
            subtitle = "How see-through individual keycaps are while keeping letters & icons crisp at 100%";
            unit = "%";
            min = 0;
            max = 100;
            defVal = 40;
            presets = new int[] { 0, 20, 40, 60, 80, 100 };
            presetLabels = new String[] { "0% (Solid)", "20%", "40% (Default)", "60% (Airy)", "80% (Glass)", "100% (Borderless)" };
            showTrailPreview = false;
        } else {
            return;
        }

        int current = GlideTrailPreferences.getPrefInt(context, key, defVal);
        if (current < min) current = min;
        if (current > max) current = max;
        final int[] activeVal = new int[] { current };

        ScrollView scrollView = new ScrollView(context);
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = UiThemeHelper.dpToPx(context, 18);
        layout.setPadding(pad, pad, pad, pad);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(layout);

        // 0. Subtitle hint
        TextView subText = new TextView(context);
        subText.setText(subtitle);
        subText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subText.setTextColor(UiThemeHelper.mutedText(context));
        subText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.bottomMargin = UiThemeHelper.dpToPx(context, 10);
        subText.setLayoutParams(subLp);
        layout.addView(subText);

        // 1. Live Numeric Value Display
        final TextView valText = new TextView(context);
        valText.setText(formatValueDisplay(key, activeVal[0], unit));
        valText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        valText.setTypeface(null, Typeface.BOLD);
        valText.setTextColor(UiThemeHelper.accentColor(context));
        valText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        valLp.bottomMargin = UiThemeHelper.dpToPx(context, 12);
        valText.setLayoutParams(valLp);
        layout.addView(valText);

        // 1b. Optional live stroke preview for width & opacity
        final ColorWheelDialog.TrailPreviewView previewView;
        if (showTrailPreview) {
            int previewColor = GlideTrailPreferences.getPrefInt(context, GlideTrailPreferences.PREF_CUSTOM_COLOR, 0);
            if (previewColor == 0) previewColor = UiThemeHelper.accentColor(context);
            int initOpacity = GlideTrailPreferences.PREF_OPACITY.equals(key)
                ? activeVal[0]
                : GlideTrailPreferences.getPrefInt(context, GlideTrailPreferences.PREF_OPACITY, 98);
            int initWidth = GlideTrailPreferences.PREF_WIDTH_DP.equals(key)
                ? activeVal[0]
                : GlideTrailPreferences.getPrefInt(context, GlideTrailPreferences.PREF_WIDTH_DP, 13);

            previewView = new ColorWheelDialog.TrailPreviewView(context, previewColor, initOpacity, initWidth);
            LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, UiThemeHelper.dpToPx(context, 56));
            pvLp.bottomMargin = UiThemeHelper.dpToPx(context, 14);
            previewView.setLayoutParams(pvLp);
            layout.addView(previewView);
        } else {
            previewView = null;
        }

        // 2. Smooth Continuous SeekBar
        final SeekBar seekBar = new SeekBar(context);
        seekBar.setMax(max - min);
        seekBar.setProgress(activeVal[0] - min);
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        seekLp.bottomMargin = UiThemeHelper.dpToPx(context, 12);
        seekBar.setLayoutParams(seekLp);
        layout.addView(seekBar);

        // 3. Min/Max Labels Row
        LinearLayout rangeRow = new LinearLayout(context);
        rangeRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView minLabel = new TextView(context);
        minLabel.setText(min + (unit.equals("%") ? "%" : " " + unit));
        minLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        minLabel.setTextColor(UiThemeHelper.mutedText(context));
        minLabel.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView maxLabel = new TextView(context);
        maxLabel.setText(max + (unit.equals("%") ? "%" : " " + unit));
        maxLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        maxLabel.setTextColor(UiThemeHelper.mutedText(context));
        maxLabel.setGravity(Gravity.RIGHT);
        maxLabel.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        rangeRow.addView(minLabel);
        rangeRow.addView(maxLabel);
        layout.addView(rangeRow);

        // 4. Quick Presets
        TextView presetHeading = new TextView(context);
        presetHeading.setText("Quick presets:");
        presetHeading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        presetHeading.setTextColor(UiThemeHelper.secondaryText(context));
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.topMargin = UiThemeHelper.dpToPx(context, 14);
        phLp.bottomMargin = UiThemeHelper.dpToPx(context, 8);
        presetHeading.setLayoutParams(phLp);
        layout.addView(presetHeading);

        HorizontalScrollView presetScroll = new HorizontalScrollView(context);
        presetScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout presetContainer = new LinearLayout(context);
        presetContainer.setOrientation(LinearLayout.HORIZONTAL);
        presetScroll.addView(presetContainer);

        final Runnable previewUpdater = new Runnable() {
            @Override
            public void run() {
                if (previewView != null) {
                    if (GlideTrailPreferences.PREF_OPACITY.equals(key)) {
                        previewView.setOpacityPct(activeVal[0]);
                    } else if (GlideTrailPreferences.PREF_WIDTH_DP.equals(key)) {
                        previewView.setWidthDp(activeVal[0]);
                    }
                }
            }
        };

        for (int i = 0; i < presets.length; i++) {
            final int pVal = presets[i];
            final String pLabel = presetLabels[i];

            Button btn = new Button(context);
            btn.setText(pLabel);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            btn.setTextColor(UiThemeHelper.chipText(context, false));
            btn.setBackground(UiThemeHelper.makePillDrawable(context, false, 14));
            int pPadH = UiThemeHelper.dpToPx(context, 12);
            int pPadV = UiThemeHelper.dpToPx(context, 4);
            btn.setPadding(pPadH, pPadV, pPadH, pPadV);

            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, UiThemeHelper.dpToPx(context, 34));
            btnLp.rightMargin = UiThemeHelper.dpToPx(context, 8);
            btn.setLayoutParams(btnLp);

            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activeVal[0] = pVal;
                    seekBar.setProgress(pVal - min);
                    valText.setText(formatValueDisplay(key, pVal, unit));
                    previewUpdater.run();
                }
            });
            presetContainer.addView(btn);
        }
        layout.addView(presetScroll);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                int calc = min + progress;
                activeVal[0] = calc;
                valText.setText(formatValueDisplay(key, calc, unit));
                previewUpdater.run();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setView(scrollView);

        builder.setPositiveButton("Apply", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int finalVal = activeVal[0];
                GlideTrailPreferences.savePrefInt(context, key, finalVal);
                GlideTrailPreferences.setSummary(preference, GlideTrailPreferences.formatSliderSummary(key, finalVal));
            }
        });

        String resetUnit = unit.equals("%") ? "%" : unit;
        builder.setNeutralButton("Reset (" + defVal + resetUnit + ")", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                GlideTrailPreferences.savePrefInt(context, key, defVal);
                GlideTrailPreferences.setSummary(preference, GlideTrailPreferences.formatSliderSummary(key, defVal));
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private static String formatValueDisplay(String key, int value, String unit) {
        if (GlideTrailPreferences.PREF_BACKSPACE_INTERVAL.equals(key) && value == 0) {
            return "0 ms (Every tick)";
        }
        if ((GlideTrailPreferences.PREF_ROUNDED_TOP_DP.equals(key) || GlideTrailPreferences.PREF_ROUNDED_BOTTOM_DP.equals(key)) && value == 0) {
            return "0 dp (Sharp)";
        }
        if (GlideTrailPreferences.PREF_ROUNDED_EXTRA_TOP_DP.equals(key)) {
            return value == 0 ? "+0 dp (Auto only)" : "+" + value + " dp";
        }
        if (GlideTrailPreferences.PREF_GLASS_BLUR_STRENGTH.equals(key)) {
            int radiusPx = dev.custom.gboardpatches.ui.frostedglass.GboardFrostedGlassSettingsRuntime.blurStrengthToRadiusPx(value);
            return value + " (~" + radiusPx + " px)";
        }
        if (unit == null || unit.length() == 0) {
            return String.valueOf(value);
        }
        if ("%".equals(unit)) {
            return value + "%";
        }
        return value + " " + unit;
    }
}
