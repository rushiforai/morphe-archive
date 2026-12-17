/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudVisualStudio.java
// Java / Android API 26+ / Clean-Room Material You, Accent Studio, Smooth Waveform, Liquid Glass & Realtime Visualizer

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.media.audiofx.Visualizer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraReflectCache;
import app.zaxor.aurora.AuroraTokens;

public final class SoundCloudVisualStudio {

    private static final String TAG_VISUALIZER = "zaxor_sc_realtime_visualizer";
    private static final String TAG_GLASS_WIDGET = "zaxor_sc_glass_player_widget";

    private static final int[] PRESET_ACCENTS = new int[]{
            0xFFFF5500, // SoundCloud Flame
            0xFF00E5FF, // Electric Cyan
            0xFFA855F7, // Neon Violet
            0xFF10B981, // Emerald Pulse
            0xFFF43F5E, // Rose Crimson
            0xFFF59E0B  // Amber Gold
    };

    private static final String[] PRESET_NAMES_EN = new String[]{
            "SoundCloud Flame", "Electric Cyan", "Neon Violet", "Emerald Pulse", "Rose Crimson", "Amber Gold"
    };

    private static final String[] PRESET_NAMES_VI = new String[]{
            "Cam SoundCloud Gốc", "Xanh Cyan Điện", "Tím Neon", "Xanh Lục Bảo", "Đỏ Hồng Hoa", "Vàng Hổ Phách"
    };

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static Visualizer audioVisualizer;
    private static int visualizerSessionId = 0;
    private static final float[] SPECTRUM_BANDS = new float[24];
    private static final float[] SMOOTH_BANDS = new float[24];

    private SoundCloudVisualStudio() {}

    public static int resolveAccentColor(Context context) {
        if (context != null && SoundCloudSettings.isActive(SoundCloudPatchFeature.MATERIAL_YOU_THEME)
                && Build.VERSION.SDK_INT >= 31) {
            try {
                boolean isDark = (context.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                int resId = isDark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_500;
                return context.getColor(resId);
            } catch (Throwable ignored) {}
        }
        if (SoundCloudSettings.isActive(SoundCloudPatchFeature.CUSTOM_ACCENT_COLOR)) {
            return SoundCloudSettings.getCustomAccentArgb();
        }
        return SoundCloudSettings.DEFAULT_ACCENT_ARGB;
    }

    public static boolean hasDynamicAccentOverride() {
        return SoundCloudSettings.isActive(SoundCloudPatchFeature.MATERIAL_YOU_THEME)
                || SoundCloudSettings.isActive(SoundCloudPatchFeature.CUSTOM_ACCENT_COLOR);
    }

    public static void styleWaveformCanvas(Object waveformCanvas) {
        if (waveformCanvas == null) return;
        boolean smooth = SoundCloudSettings.isActive(SoundCloudPatchFeature.SMOOTH_WAVEFORM);
        boolean accent = hasDynamicAccentOverride();
        if (!smooth && !accent) return;
        try {
            Context ctx = (waveformCanvas instanceof View) ? ((View) waveformCanvas).getContext() : SoundCloudSettings.getAppContext();
            int accentColor = resolveAccentColor(ctx);
            for (String field : new String[]{"a", "b", "i"}) {
                Object pObj = AuroraReflectCache.readField(waveformCanvas, field);
                if (pObj instanceof Paint) {
                    Paint paint = (Paint) pObj;
                    if (smooth) {
                        paint.setAntiAlias(true);
                        paint.setDither(true);
                        paint.setStrokeCap(Paint.Cap.ROUND);
                        paint.setStrokeJoin(Paint.Join.ROUND);
                    }
                    if (accent && "a".equals(field)) {
                        paint.setColor(accentColor);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    public static void styleBottomTabBar(View tabBar) {
        if (tabBar == null) return;
        Context ctx = tabBar.getContext();
        if (ctx == null) return;
        boolean glass = SoundCloudSettings.isActive(SoundCloudPatchFeature.LIQUID_GLASS_TAB_BAR);
        boolean accent = hasDynamicAccentOverride();
        try {
            if (glass) {
                boolean isDark = (ctx.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                int topColor = isDark ? 0xC814161D : 0xD8F8FAFC;
                int botColor = isDark ? 0xE60B0D12 : 0xEBEEF2F6;
                int strokeColor = isDark ? 0x38FFFFFF : 0x260F172A;
                GradientDrawable bg = new GradientDrawable(
                        GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topColor, botColor});
                int radius = AuroraMotion.dp(ctx, 20);
                bg.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
                bg.setStroke(AuroraMotion.dp(ctx, 1), strokeColor);
                tabBar.setBackground(bg);
                tabBar.setElevation(AuroraMotion.dp(ctx, 10));
            }
            if (accent) {
                int accentColor = resolveAccentColor(ctx);
                boolean isDark = (ctx.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                int inactive = isDark ? 0x99CBD5E1 : 0x99475569;
                ColorStateList csl = new ColorStateList(
                        new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                        new int[]{accentColor, inactive}
                );
                AuroraReflectCache.invoke(tabBar, "setItemIconTintList",
                        new Class<?>[]{ColorStateList.class}, new Object[]{csl});
                AuroraReflectCache.invoke(tabBar, "setItemTextColor",
                        new Class<?>[]{ColorStateList.class}, new Object[]{csl});
            }
        } catch (Throwable ignored) {}
    }

    public static void styleMiniPlayerView(View miniPlayer) {
        if (miniPlayer == null || !SoundCloudSettings.isActive(SoundCloudPatchFeature.GLASS_PLAYER_WIDGET)) return;
        try {
            Context ctx = miniPlayer.getContext();
            boolean isDark = (ctx.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            int accent = resolveAccentColor(ctx);
            int tint = (accent & 0x00FFFFFF) | 0x22000000;
            int base = isDark ? 0xCC12141A : 0xDCFFFFFF;
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT, new int[]{base, blend(base, tint)});
            bg.setCornerRadius(AuroraMotion.dp(ctx, 16));
            bg.setStroke(AuroraMotion.dp(ctx, 1), isDark ? 0x33FFFFFF : 0x22000000);
            miniPlayer.setBackground(bg);
        } catch (Throwable ignored) {}
    }

    public static void syncOverlays(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof SoundCloudSettingsActivity) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;

        syncVisualizerOverlay(activity, root);
        syncGlassWidgetOverlay(activity, root);
        SoundCloudLyricsOverlay.sync(activity, root);
    }

    private static void syncVisualizerOverlay(Activity activity, ViewGroup root) {
        View existing = root.findViewWithTag(TAG_VISUALIZER);
        boolean active = SoundCloudSettings.isActive(SoundCloudPatchFeature.REALTIME_VISUALIZER)
                && activity.getClass().getName().contains("MainActivity");
        if (!active) {
            if (existing != null) root.removeView(existing);
            releaseVisualizer();
            return;
        }
        if (existing == null) {
            VisualizerStripView strip = new VisualizerStripView(activity);
            strip.setTag(TAG_VISUALIZER);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, AuroraMotion.dp(activity, 28));
            lp.gravity = Gravity.BOTTOM;
            lp.bottomMargin = AuroraMotion.dp(activity, 58);
            lp.leftMargin = AuroraMotion.dp(activity, 12);
            lp.rightMargin = AuroraMotion.dp(activity, 12);
            root.addView(strip, lp);
        } else {
            existing.invalidate();
        }
    }

    private static void syncGlassWidgetOverlay(final Activity activity, ViewGroup root) {
        View existing = root.findViewWithTag(TAG_GLASS_WIDGET);
        boolean active = SoundCloudSettings.isActive(SoundCloudPatchFeature.GLASS_PLAYER_WIDGET)
                && activity.getClass().getName().contains("MainActivity");
        if (!active) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        LinearLayout bar = new LinearLayout(activity);
        bar.setTag(TAG_GLASS_WIDGET);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        int padH = AuroraMotion.dp(activity, 12);
        int padV = AuroraMotion.dp(activity, 6);
        bar.setPadding(padH, padV, padH, padV);

        boolean isDark = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int accent = resolveAccentColor(activity);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{isDark ? 0xBA161922 : 0xD9FFFFFF, isDark ? 0xCC0D0F15 : 0xE6F1F5F9});
        bg.setCornerRadius(AuroraMotion.dp(activity, 20));
        bg.setStroke(AuroraMotion.dp(activity, 1), (accent & 0x00FFFFFF) | 0x66000000);
        bar.setBackground(bg);
        bar.setElevation(AuroraMotion.dp(activity, 8));

        TextView label = new TextView(activity);
        label.setText("X0R Glass");
        label.setTextColor(accent);
        label.setTextSize(11f);
        label.setPadding(0, 0, AuroraMotion.dp(activity, 8), 0);
        bar.addView(label);

        TextView playBtn = makeChip(activity, "⏯", isDark, v -> SoundCloudAudioStudio.togglePlayPause());
        TextView nextBtn = makeChip(activity, "⏭", isDark, v -> SoundCloudAudioStudio.skipToNext());
        TextView sleepBtn = makeChip(activity, "🌙", isDark, v -> SoundCloudAudioStudio.showStudioDialog(activity));
        bar.addView(playBtn);
        bar.addView(nextBtn);
        bar.addView(sleepBtn);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.START;
        lp.leftMargin = AuroraMotion.dp(activity, 14);
        lp.bottomMargin = AuroraMotion.dp(activity, 128);
        root.addView(bar, lp);
    }

    private static TextView makeChip(Context ctx, String text, boolean isDark, View.OnClickListener click) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(13f);
        tv.setTextColor(isDark ? 0xFFF8FAFC : 0xFF0F172A);
        int pH = AuroraMotion.dp(ctx, 8);
        int pV = AuroraMotion.dp(ctx, 4);
        tv.setPadding(pH, pV, pH, pV);
        tv.setOnClickListener(click);
        return tv;
    }

    public static void showAccentPickerDialog(final Activity activity, final Runnable onApplied) {
        if (activity == null || activity.isFinishing()) return;
        boolean vi = SoundCloudSettings.isVietnamese();
        final String[] names = vi ? PRESET_NAMES_VI : PRESET_NAMES_EN;
        AlertDialog.Builder b = new AlertDialog.Builder(activity)
                .setTitle(vi ? "🎨 Chọn Màu Nhấn Studio (Accent)" : "🎨 Choose Studio Accent Color")
                .setItems(names, (d, which) -> {
                    int color = PRESET_ACCENTS[which];
                    SoundCloudSettings.setCustomAccentArgb(color);
                    SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.CUSTOM_ACCENT_COLOR, true);
                    SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.MATERIAL_YOU_THEME, false);
                    SoundCloudRuntime.applyPolicies(activity);
                    Toast.makeText(activity, names[which], Toast.LENGTH_SHORT).show();
                    if (onApplied != null) onApplied.run();
                });
        if (Build.VERSION.SDK_INT >= 31) {
            b.setNeutralButton(vi ? "Material You (Hình nền)" : "Material You (Wallpaper)", (d, w) -> {
                SoundCloudSettings.setFeatureEnabled(SoundCloudPatchFeature.MATERIAL_YOU_THEME, true);
                SoundCloudRuntime.applyPolicies(activity);
                if (onApplied != null) onApplied.run();
            });
        }
        b.setNegativeButton(vi ? "Đóng" : "Close", null).show();
    }

    private static void ensureVisualizerAttached(Context ctx, int sessionId) {
        if (ctx == null || sessionId <= 0) return;
        if (audioVisualizer != null && visualizerSessionId == sessionId) return;
        if (ctx.checkSelfPermission("android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        releaseVisualizer();
        try {
            Visualizer v = new Visualizer(sessionId);
            int[] range = Visualizer.getCaptureSizeRange();
            v.setCaptureSize(Math.min(128, range[1]));
            v.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
                @Override
                public void onWaveFormDataCapture(Visualizer visualizer, byte[] waveform, int samplingRate) {}

                @Override
                public void onFftDataCapture(Visualizer visualizer, byte[] fft, int samplingRate) {
                    if (fft == null || fft.length < 48) return;
                    for (int i = 0; i < SPECTRUM_BANDS.length; i++) {
                        int idx = Math.min(fft.length - 2, (i + 1) * 2);
                        float re = fft[idx];
                        float im = fft[idx + 1];
                        float mag = (float) Math.hypot(re, im);
                        SPECTRUM_BANDS[i] = Math.min(1f, mag / 64f);
                    }
                }
            }, Visualizer.getMaxCaptureRate() / 2, false, true);
            v.setEnabled(true);
            audioVisualizer = v;
            visualizerSessionId = sessionId;
        } catch (Throwable ignored) {
            releaseVisualizer();
        }
    }

    private static void releaseVisualizer() {
        if (audioVisualizer != null) {
            try {
                audioVisualizer.setEnabled(false);
                audioVisualizer.release();
            } catch (Throwable ignored) {}
            audioVisualizer = null;
            visualizerSessionId = 0;
        }
    }

    private static int blend(int c1, int c2) {
        int r = (((c1 >> 16) & 0xFF) * 3 + ((c2 >> 16) & 0xFF)) / 4;
        int g = (((c1 >> 8) & 0xFF) * 3 + ((c2 >> 8) & 0xFF)) / 4;
        int b = ((c1 & 0xFF) * 3 + (c2 & 0xFF)) / 4;
        return (c1 & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    private static final class VisualizerStripView extends View {
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private float phase = 0f;
        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!isAttachedToWindow() || !SoundCloudSettings.isActive(SoundCloudPatchFeature.REALTIME_VISUALIZER)) {
                    return;
                }
                invalidate();
                MAIN_HANDLER.postDelayed(this, 33L);
            }
        };

        VisualizerStripView(Context context) {
            super(context);
            barPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            ensureVisualizerAttached(getContext(), SoundCloudAudioStudio.getActiveAudioSessionId());
            MAIN_HANDLER.removeCallbacks(tick);
            MAIN_HANDLER.post(tick);
        }

        @Override
        protected void onDetachedFromWindow() {
            MAIN_HANDLER.removeCallbacks(tick);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            boolean playing = SoundCloudAudioStudio.isPlaying();
            int accent = resolveAccentColor(getContext());
            int count = SPECTRUM_BANDS.length;
            float step = (float) w / count;
            float barW = step * 0.56f;
            float corner = barW * 0.5f;
            phase += playing ? 0.18f : 0.03f;

            barPaint.setShader(new LinearGradient(
                    0f, h, 0f, 0f,
                    (accent & 0x00FFFFFF) | 0x44000000,
                    (accent & 0x00FFFFFF) | 0xDD000000,
                    Shader.TileMode.CLAMP
            ));

            for (int i = 0; i < count; i++) {
                float target;
                if (audioVisualizer != null && playing) {
                    target = SPECTRUM_BANDS[i];
                } else if (playing) {
                    float wave = (float) Math.abs(Math.sin(phase + i * 0.45f) * Math.cos(phase * 0.6f - i * 0.25f));
                    target = 0.16f + 0.78f * wave;
                } else {
                    target = 0.08f;
                }
                SMOOTH_BANDS[i] = SMOOTH_BANDS[i] * 0.72f + target * 0.28f;
                float barH = Math.max(AuroraMotion.dp(getContext(), 3), h * SMOOTH_BANDS[i]);
                float left = i * step + (step - barW) * 0.5f;
                barRect.set(left, h - barH, left + barW, h);
                canvas.drawRoundRect(barRect, corner, corner, barPaint);
            }
        }
    }
}
