package dev.electroundead.gboardvoice.tts;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import dev.electroundead.gboardvoice.VoiceSettings;

/**
 * Compact Material 3 floating bottom-sheet overlay hosted inside {@link TtsProcessTextActivity}
 * when the user taps the TTS playback notification. Provides a live {@link SeekBar}
 * (0.50x-2.00x in 0.05x steps), quick speed preset chips, and Stop without leaving the current app.
 */
public final class TtsSpeedSheet {
    public static final int MIN_PERCENT = 50;
    public static final int MAX_PERCENT = 200;
    public static final int STEP_PERCENT = 5;
    private static final int[] PRESETS = {75, 100, 125, 150, 200};

    private TtsSpeedSheet() {}

    public static int clampPercent(int percent) {
        int clamped = Math.max(MIN_PERCENT, Math.min(MAX_PERCENT, percent));
        int snapped = MIN_PERCENT + Math.round((clamped - MIN_PERCENT) / (float) STEP_PERCENT) * STEP_PERCENT;
        return Math.max(MIN_PERCENT, Math.min(MAX_PERCENT, snapped));
    }

    public static int percentToProgress(int percent) {
        return (clampPercent(percent) - MIN_PERCENT) / STEP_PERCENT;
    }

    public static int progressToPercent(int progress) {
        return clampPercent(MIN_PERCENT + progress * STEP_PERCENT);
    }

    public static View buildContentView(Activity activity, Runnable onDismiss) {
        boolean dark = isDark(activity);
        int accent = dark ? Color.parseColor("#8AB4F8") : Color.parseColor("#1A73E8");
        int onAccent = dark ? Color.parseColor("#0D1B2A") : Color.WHITE;
        int cardBg = dark ? Color.parseColor("#1A1F2B") : Color.parseColor("#F9FAFE");
        int chipBg = dark ? Color.parseColor("#252B3B") : Color.parseColor("#E8EEF9");
        int stroke = dark ? Color.parseColor("#313A4F") : Color.parseColor("#CFD8EB");
        int primaryText = dark ? Color.parseColor("#ECEFF6") : Color.parseColor("#161A22");
        int secondaryText = dark ? Color.parseColor("#9AA3B5") : Color.parseColor("#5C6678");
        int handleColor = dark ? Color.parseColor("#4A556E") : Color.parseColor("#B9C4DA");

        FrameLayout backdrop = new FrameLayout(activity);
        backdrop.setBackgroundColor(Color.parseColor("#66000000"));
        backdrop.setClickable(true);
        backdrop.setOnClickListener(v -> {
            if (onDismiss != null) onDismiss.run();
        });

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 18));
        sheet.setBackground(roundedRect(cardBg, dp(activity, 24), dp(activity, 1), stroke));
        if (Build.VERSION.SDK_INT >= 21) {
            sheet.setElevation(dp(activity, 12));
        }

        // Handle pill
        View handle = new View(activity);
        handle.setBackground(roundedRect(handleColor, dp(activity, 3), 0, 0));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(activity, 38), dp(activity, 4));
        hLp.gravity = Gravity.CENTER_HORIZONTAL;
        hLp.bottomMargin = dp(activity, 14);
        sheet.addView(handle, hLp);

        // Header row: title + engine subtitle on left, live speed pill on right
        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleCol = new LinearLayout(activity);
        titleCol.setOrientation(LinearLayout.VERTICAL);

        TextView titleTv = new TextView(activity);
        titleTv.setText("Скорость озвучки");
        titleTv.setTextColor(primaryText);
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        titleCol.addView(titleTv);

        String engineBadge = TtsBridge.activeEngineBadgeLabel(activity);
        if (engineBadge != null && !engineBadge.isEmpty()) {
            TextView subTv = new TextView(activity);
            subTv.setText(engineBadge);
            subTv.setTextColor(secondaryText);
            subTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            subTv.setSingleLine(true);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = dp(activity, 2);
            titleCol.addView(subTv, subLp);
        }
        headerRow.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int initialPct = clampPercent(VoiceSettings.getTtsSpeechRatePercent(activity));
        TextView speedBadgeTv = new TextView(activity);
        speedBadgeTv.setText(TtsMiniPlayer.formatSpeedLabel(initialPct));
        speedBadgeTv.setTextColor(onAccent);
        speedBadgeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        speedBadgeTv.setTypeface(Typeface.DEFAULT_BOLD);
        speedBadgeTv.setGravity(Gravity.CENTER);
        speedBadgeTv.setPadding(dp(activity, 14), dp(activity, 6), dp(activity, 14), dp(activity, 6));
        speedBadgeTv.setBackground(roundedRect(accent, dp(activity, 14), 0, 0));
        headerRow.addView(speedBadgeTv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.addView(headerRow);

        // SeekBar row with min/max labels
        LinearLayout sliderWrap = new LinearLayout(activity);
        sliderWrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.topMargin = dp(activity, 16);
        swLp.bottomMargin = dp(activity, 12);

        SeekBar seekBar = new SeekBar(activity);
        seekBar.setMax((MAX_PERCENT - MIN_PERCENT) / STEP_PERCENT);
        seekBar.setProgress(percentToProgress(initialPct));
        if (Build.VERSION.SDK_INT >= 21) {
            ColorStateList accentList = ColorStateList.valueOf(accent);
            seekBar.setThumbTintList(accentList);
            seekBar.setProgressTintList(accentList);
            seekBar.setProgressBackgroundTintList(ColorStateList.valueOf(stroke));
        }
        sliderWrap.addView(seekBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout scaleLabels = new LinearLayout(activity);
        scaleLabels.setOrientation(LinearLayout.HORIZONTAL);
        scaleLabels.addView(makeScaleLabel(activity, "0.5\u00d7", secondaryText, Gravity.START),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        scaleLabels.addView(makeScaleLabel(activity, "1.0\u00d7", secondaryText, Gravity.CENTER_HORIZONTAL),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        scaleLabels.addView(makeScaleLabel(activity, "2.0\u00d7", secondaryText, Gravity.END),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams slLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slLp.topMargin = dp(activity, 2);
        sliderWrap.addView(scaleLabels, slLp);
        sheet.addView(sliderWrap, swLp);

        // Quick preset chips row (0.75x | 1.0x | 1.25x | 1.5x | 2.0x)
        LinearLayout presetRow = new LinearLayout(activity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        final TextView[] presetViews = new TextView[PRESETS.length];

        Runnable refreshPresets = () -> {
            int cur = clampPercent(progressToPercent(seekBar.getProgress()));
            speedBadgeTv.setText(TtsMiniPlayer.formatSpeedLabel(cur));
            for (int i = 0; i < PRESETS.length; i++) {
                TextView tv = presetViews[i];
                if (tv == null) continue;
                boolean active = (cur == PRESETS[i]);
                tv.setTextColor(active ? onAccent : primaryText);
                tv.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                tv.setBackground(roundedRect(
                        active ? accent : chipBg, dp(activity, 12), active ? 0 : dp(activity, 1), stroke));
            }
        };

        for (int i = 0; i < PRESETS.length; i++) {
            final int pct = PRESETS[i];
            TextView chip = new TextView(activity);
            chip.setText(TtsMiniPlayer.formatSpeedLabel(pct));
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setOnClickListener(v -> {
                seekBar.setProgress(percentToProgress(pct));
                TtsBridge.setSpeedPercentAndRestart(activity, pct);
                refreshPresets.run();
            });
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, dp(activity, 36), 1f);
            if (i > 0) cLp.leftMargin = dp(activity, 6);
            presetRow.addView(chip, cLp);
            presetViews[i] = chip;
        }
        sheet.addView(presetRow);
        refreshPresets.run();

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                refreshPresets.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {}

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                int pct = progressToPercent(sb.getProgress());
                TtsBridge.setSpeedPercentAndRestart(activity, pct);
                refreshPresets.run();
            }
        });

        // Bottom actions: Stop + Done
        LinearLayout actionsRow = new LinearLayout(activity);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams aLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        aLp.topMargin = dp(activity, 16);

        int stopBg = dark ? Color.parseColor("#3B2328") : Color.parseColor("#FCE8EB");
        int stopFg = dark ? Color.parseColor("#FF8A98") : Color.parseColor("#B3261E");
        TextView stopBtn = new TextView(activity);
        stopBtn.setText("\u25a0 Стоп");
        stopBtn.setGravity(Gravity.CENTER);
        stopBtn.setTextColor(stopFg);
        stopBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        stopBtn.setTypeface(Typeface.DEFAULT_BOLD);
        stopBtn.setBackground(roundedRect(stopBg, dp(activity, 14), 0, 0));
        stopBtn.setOnClickListener(v -> {
            TtsBridge.stop();
            if (onDismiss != null) onDismiss.run();
        });
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(0, dp(activity, 44), 1f);
        sbLp.rightMargin = dp(activity, 8);
        actionsRow.addView(stopBtn, sbLp);

        TextView doneBtn = new TextView(activity);
        doneBtn.setText("Готово");
        doneBtn.setGravity(Gravity.CENTER);
        doneBtn.setTextColor(onAccent);
        doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        doneBtn.setTypeface(Typeface.DEFAULT_BOLD);
        doneBtn.setBackground(roundedRect(accent, dp(activity, 14), 0, 0));
        doneBtn.setOnClickListener(v -> {
            if (onDismiss != null) onDismiss.run();
        });
        actionsRow.addView(doneBtn, new LinearLayout.LayoutParams(0, dp(activity, 44), 1f));
        sheet.addView(actionsRow, aLp);

        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        int side = dp(activity, 12);
        sheetLp.setMargins(side, 0, side, dp(activity, 28));
        backdrop.addView(sheet, sheetLp);

        return backdrop;
    }

    private static TextView makeScaleLabel(Activity activity, String text, int color, int gravity) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tv.setGravity(gravity);
        return tv;
    }

    private static GradientDrawable roundedRect(int fill, int radiusPx, int strokePx, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(radiusPx);
        if (strokePx > 0) d.setStroke(strokePx, strokeColor);
        return d;
    }

    private static boolean isDark(Activity activity) {
        int mask = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
