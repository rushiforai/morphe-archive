/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixAudioEqStudio.java
// Java / Android API 26+ / Clean-room 5-Band Parametric Audio Equalizer Studio (-12..+12 dB)

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.Locale;

/**
 * Interactive 5-Band Cinema Equalizer Studio driving {@link NetflixAudioDsp#PRESET_CUSTOM}
 * ({@code 80 Hz}, {@code 250 Hz}, {@code 1 kHz}, {@code 3.2 kHz}, {@code 10 kHz}) with
 * {@code -12 dB} to {@code +12 dB} per-band precision and 1-tap acoustic presets.
 */
@SuppressWarnings("unused")
public final class NetflixAudioEqStudio {

    public static final int BAND_COUNT = 5;
    public static final int MIN_DB = -12;
    public static final int MAX_DB = 12;
    public static final String DEFAULT_BANDS = "0,0,0,0,0";

    public static final String[] BAND_LABELS = {
            "80 Hz (Sub-Bass)",
            "250 Hz (Warmth)",
            "1 kHz (Vocal)",
            "3.2 kHz (Clarity)",
            "10 kHz (Air/Treble)",
    };

    public static final int[] PRESET_FLAT = {0, 0, 0, 0, 0};
    public static final int[] PRESET_WHISPER_VOCAL = {-4, -1, 4, 6, 2};
    public static final int[] PRESET_ANIME_OST = {3, 1, 2, 4, 5};
    public static final int[] PRESET_CINEMA_IMAX = {6, 3, 0, 2, 3};
    public static final int[] PRESET_LATE_NIGHT_SAFE = {-8, -3, 3, 4, -1};

    private NetflixAudioEqStudio() {
    }

    public static int clampDb(int db) {
        return Math.max(MIN_DB, Math.min(MAX_DB, db));
    }

    public static int[] parseBands(String raw) {
        int[] out = new int[BAND_COUNT];
        if (raw == null || raw.trim().isEmpty()) {
            return out;
        }
        String[] parts = raw.trim().split(",");
        for (int i = 0; i < BAND_COUNT && i < parts.length; i++) {
            try {
                out[i] = clampDb(Integer.parseInt(parts[i].trim()));
            } catch (NumberFormatException ignored) {
                out[i] = 0;
            }
        }
        return out;
    }

    public static String serializeBands(int[] bands) {
        StringBuilder sb = new StringBuilder(24);
        for (int i = 0; i < BAND_COUNT; i++) {
            if (i > 0) sb.append(',');
            int v = (bands != null && i < bands.length) ? clampDb(bands[i]) : 0;
            sb.append(v);
        }
        return sb.toString();
    }

    public static float[] toFloatGains(String raw) {
        int[] ints = parseBands(raw);
        float[] floats = new float[BAND_COUNT];
        for (int i = 0; i < BAND_COUNT; i++) {
            floats[i] = (float) ints[i];
        }
        return floats;
    }

    public static String formatBandDb(int db) {
        int c = clampDb(db);
        if (c > 0) return "+" + c + " dB";
        return c + " dB";
    }

    public static String formatSummary(String raw) {
        int[] b = parseBands(raw);
        return String.format(Locale.US, "%+d/%+d/%+d/%+d/%+d dB", b[0], b[1], b[2], b[3], b[4]);
    }

    public static void openEqStudioDialog(final Activity activity, final Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        if (!NetflixSettings.isApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST)) {
            return;
        }

        final int[] current = parseBands(NetflixSettings.getCustomEqBands());
        ScrollView scroll = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 14);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        TextView desc = new TextView(activity);
        desc.setText(NetflixI18n.t(
                "Bộ cân bằng 5 dải phần cứng (DynamicsProcessing API 28+, giới hạn chống rè -2 dB). Kéo thanh trượt để áp dụng trực tiếp khi đang xem phim!",
                "Hardware 5-Band Parametric EQ (DynamicsProcessing API 28+ with -2 dB anti-clipping limiter). Changes apply live during playback!"));
        desc.setTextColor(0xFFCCCCCC);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        root.addView(desc);

        final TextView[] valueViews = new TextView[BAND_COUNT];
        final SeekBar[] sliders = new SeekBar[BAND_COUNT];

        final Runnable persistAndApply = new Runnable() {
            @Override
            public void run() {
                NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true);
                NetflixSettings.setCustomEqBands(serializeBands(current));
                NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_CUSTOM);
                NetflixAudioDsp.refresh();
                if (onUpdated != null) onUpdated.run();
            }
        };

        // 1-tap acoustic preset chips
        HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout presetRow = new LinearLayout(activity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetRow.setPadding(0, dp(activity, 8), 0, dp(activity, 8));
        final String[] pNames = {
                NetflixI18n.t("Phẳng", "Flat"),
                NetflixI18n.t("Thoại rõ", "Whisper Vocal"),
                "Anime OST",
                "Cinema IMAX",
                NetflixI18n.t("Đêm khuya", "Late-Night"),
        };
        final int[][] pVals = {
                PRESET_FLAT, PRESET_WHISPER_VOCAL, PRESET_ANIME_OST, PRESET_CINEMA_IMAX, PRESET_LATE_NIGHT_SAFE
        };
        for (int i = 0; i < pNames.length; i++) {
            final int[] vals = pVals[i];
            Button btn = new Button(activity);
            btn.setText(pNames[i]);
            btn.setAllCaps(false);
            btn.setTextColor(Color.WHITE);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF282834);
            bg.setCornerRadius(dp(activity, 8));
            btn.setBackground(bg);
            btn.setMinHeight(0);
            btn.setMinimumHeight(0);
            btn.setMinWidth(0);
            btn.setMinimumWidth(0);
            btn.setPadding(dp(activity, 10), dp(activity, 6), dp(activity, 10), dp(activity, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.leftMargin = dp(activity, 6);
            btn.setLayoutParams(lp);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    for (int b = 0; b < BAND_COUNT; b++) {
                        current[b] = vals[b];
                        if (sliders[b] != null) sliders[b].setProgress(vals[b] - MIN_DB);
                        if (valueViews[b] != null) valueViews[b].setText(BAND_LABELS[b] + ": " + formatBandDb(vals[b]));
                    }
                    persistAndApply.run();
                }
            });
            presetRow.addView(btn);
        }
        hsv.addView(presetRow);
        root.addView(hsv);

        // 5 SeekBars (-12..+12 dB mapped to 0..24)
        for (int i = 0; i < BAND_COUNT; i++) {
            final int bandIdx = i;
            TextView lbl = new TextView(activity);
            lbl.setText(BAND_LABELS[i] + ": " + formatBandDb(current[i]));
            lbl.setTextColor(Color.WHITE);
            lbl.setTypeface(Typeface.DEFAULT_BOLD);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            lbl.setPadding(0, dp(activity, 6), 0, dp(activity, 2));
            valueViews[i] = lbl;
            root.addView(lbl);

            SeekBar sb = new SeekBar(activity);
            sb.setMax(MAX_DB - MIN_DB);
            sb.setProgress(current[i] - MIN_DB);
            sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    int db = clampDb(progress + MIN_DB);
                    current[bandIdx] = db;
                    valueViews[bandIdx].setText(BAND_LABELS[bandIdx] + ": " + formatBandDb(db));
                }

                @Override public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    persistAndApply.run();
                }
            });
            sliders[i] = sb;
            root.addView(sb);
        }

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Bộ cân bằng âm thanh 5-Band EQ", "5-Band Cinema Parametric EQ"))
                .setView(scroll)
                .setPositiveButton(NetflixI18n.t("Áp dụng & Đóng", "Apply & Close"), (d, w) -> persistAndApply.run())
                .setNeutralButton(NetflixI18n.t("Đặt lại 0 dB", "Reset Flat"), (d, w) -> {
                    for (int b = 0; b < BAND_COUNT; b++) current[b] = 0;
                    persistAndApply.run();
                })
                .create();
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.show();
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
