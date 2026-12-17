/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoStudyStudio.java

package app.zaxor.extension.duolingo;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class DuolingoStudyStudio {

    public static final String ACT_FOCUS_MODE_SETTINGS =
            "com.duolingo.feature.focus.mode.settings.FocusModeSettingsActivity";
    public static final String ACT_DEBUG_ACTIVITY = "com.duolingo.debug.DebugActivity";
    public static final String ACT_DEBUG_ENTRY = "com.duolingo.debug.DebugEntryActivity";
    private static final String TAG_POMODORO_HUD = "zaxor_dl_pomodoro_hud";

    private static volatile float baselineFontScale = -1f;
    private static volatile int activeEnhancerSessionId = -1;
    private static volatile LoudnessEnhancer activeEnhancer;

    private static volatile long pomodoroEndElapsedMs = 0L;
    private static volatile long pomodoroPausedRemainingSec = 20L * 60L;
    private static volatile boolean pomodoroPaused = false;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private DuolingoStudyStudio() {}

    public static int clampScriptScalePercent(int pct) {
        return Math.max(100, Math.min(145, pct));
    }

    public static int clampGainMb(int gainMb) {
        return Math.max(300, Math.min(800, gainMb));
    }

    public static boolean isStudySessionActivityClass(String className) {
        if (className == null || className.isEmpty()) return false;
        return className.contains("SessionActivity")
                || className.contains("StoriesSessionActivity")
                || className.contains("DuoRadioSessionActivity");
    }

    public static String formatPomodoroClock(long remainingSeconds) {
        long clamped = Math.max(0L, remainingSeconds);
        long mins = clamped / 60L;
        long secs = clamped % 60L;
        return String.format(Locale.US, "\u23F1 %02d:%02d", mins, secs);
    }

    @SuppressWarnings("deprecation")
    public static void applyScriptMagnifierToActivity(Activity activity) {
        if (activity == null || activity instanceof DuolingoSettingsActivity) return;
        try {
            Resources res = activity.getResources();
            if (res == null) return;
            Configuration cfg = res.getConfiguration();
            DisplayMetrics dm = res.getDisplayMetrics();
            if (cfg == null || dm == null) return;

            if (baselineFontScale <= 0f) {
                baselineFontScale = cfg.fontScale > 0f ? cfg.fontScale : 1.0f;
            }
            boolean sessionScreen = isStudySessionActivityClass(activity.getClass().getName());
            boolean magnifyOn = sessionScreen
                    && DuolingoSettings.isActive(DuolingoPatchFeature.HIGH_CONTRAST_SCRIPT_READER);
            float desiredScale = magnifyOn
                    ? (baselineFontScale * (DuolingoSettings.getScriptScalePercent() / 100.0f))
                    : baselineFontScale;
            if (Math.abs(cfg.fontScale - desiredScale) > 0.01f) {
                Configuration updated = new Configuration(cfg);
                updated.fontScale = desiredScale;
                dm.scaledDensity = updated.fontScale * dm.density;
                res.updateConfiguration(updated, dm);
            }
        } catch (Throwable ignored) {}
    }

    public static synchronized void prepareMediaPlayerAudio(MediaPlayer player) {
        if (player == null) return;
        boolean boostSpeech = DuolingoSettings.isActive(DuolingoPatchFeature.LISTENING_CLARITY_BOOSTER);
        boolean tameFanfare = DuolingoSettings.isActive(DuolingoPatchFeature.LISTENING_VOLUME_CEILING)
                || DuolingoSettings.isActive(DuolingoPatchFeature.TAME_VICTORY_FANFARE_AUDIO);

        if (boostSpeech) {
            int sessionId = player.getAudioSessionId();
            if (sessionId > 0) {
                try {
                    if (activeEnhancer == null || activeEnhancerSessionId != sessionId) {
                        releaseEnhancerLocked();
                        activeEnhancer = new LoudnessEnhancer(sessionId);
                        activeEnhancerSessionId = sessionId;
                    }
                    activeEnhancer.setTargetGain(DuolingoSettings.getLoudnessGainMb());
                    activeEnhancer.setEnabled(true);
                } catch (Throwable ignored) {
                    releaseEnhancerLocked();
                }
            }
            if (tameFanfare) {
                try {
                    player.setVolume(0.88f, 0.88f);
                } catch (Throwable ignored) {}
            }
        } else {
            if (activeEnhancer != null) {
                releaseEnhancerLocked();
            }
            if (tameFanfare) {
                try {
                    player.setVolume(0.72f, 0.72f);
                } catch (Throwable ignored) {}
            }
        }
    }

    private static void releaseEnhancerLocked() {
        if (activeEnhancer != null) {
            try {
                activeEnhancer.setEnabled(false);
                activeEnhancer.release();
            } catch (Throwable ignored) {}
            activeEnhancer = null;
            activeEnhancerSessionId = -1;
        }
    }

    public static void resetPomodoroTimer() {
        long durationSec = DuolingoSettings.getPomodoroMinutes() * 60L;
        pomodoroPausedRemainingSec = durationSec;
        pomodoroPaused = false;
        pomodoroEndElapsedMs = SystemClock.elapsedRealtime() + (durationSec * 1000L);
    }

    private static long currentPomodoroRemainingSec() {
        if (pomodoroEndElapsedMs == 0L && !pomodoroPaused) {
            resetPomodoroTimer();
        }
        if (pomodoroPaused) {
            return Math.max(0L, pomodoroPausedRemainingSec);
        }
        long diffMs = pomodoroEndElapsedMs - SystemClock.elapsedRealtime();
        return diffMs <= 0L ? 0L : ((diffMs + 999L) / 1000L);
    }

    public static void syncPomodoroHud(final Activity activity) {
        if (activity == null || activity.getWindow() == null || activity instanceof DuolingoSettingsActivity) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        final ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_POMODORO_HUD);

        boolean eligibleScreen = activity.getClass().getName().contains("HomeActivity")
                || isStudySessionActivityClass(activity.getClass().getName());
        if (!eligibleScreen || !DuolingoSettings.isActive(DuolingoPatchFeature.STUDY_POMODORO_TIMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        final TextView chip;
        if (existing instanceof TextView) {
            chip = (TextView) existing;
        } else {
            if (existing != null) root.removeView(existing);
            chip = buildPomodoroChip(activity);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START);
            float d = activity.getResources().getDisplayMetrics().density;
            lp.topMargin = Math.round(88f * d);
            lp.leftMargin = Math.round(12f * d);
            root.addView(chip, lp);
        }
        schedulePomodoroTick(activity, chip);
    }

    private static TextView buildPomodoroChip(final Activity activity) {
        final float d = activity.getResources().getDisplayMetrics().density;
        final TextView chip = new TextView(activity);
        chip.setTag(TAG_POMODORO_HUD);
        chip.setTextColor(Color.WHITE);
        chip.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        int padH = Math.round(10f * d);
        int padV = Math.round(5f * d);
        chip.setPadding(padH, padV, padH, padV);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xDD111827);
        bg.setCornerRadius(999f);
        bg.setStroke(Math.max(1, Math.round(1.2f * d)), 0xFF58CC02);
        chip.setBackground(bg);

        final float[] drag = new float[4];
        final boolean[] moved = new boolean[]{false};
        final boolean[] longHandled = new boolean[]{false};
        final float slop = 8f * d;
        final Runnable longPress = () -> {
            if (!moved[0]) {
                longHandled[0] = true;
                show(activity);
            }
        };
        chip.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    drag[0] = ev.getRawX();
                    drag[1] = ev.getRawY();
                    drag[2] = v.getTranslationX();
                    drag[3] = v.getTranslationY();
                    moved[0] = false;
                    longHandled[0] = false;
                    MAIN_HANDLER.removeCallbacks(longPress);
                    MAIN_HANDLER.postDelayed(longPress, 450L);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - drag[0];
                    float dy = ev.getRawY() - drag[1];
                    if (Math.abs(dx) > slop || Math.abs(dy) > slop) {
                        moved[0] = true;
                        MAIN_HANDLER.removeCallbacks(longPress);
                    }
                    if (moved[0]) {
                        v.setTranslationX(drag[2] + dx);
                        v.setTranslationY(drag[3] + dy);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    MAIN_HANDLER.removeCallbacks(longPress);
                    if (!moved[0] && !longHandled[0]) {
                        toggleOrRestartPomodoro(activity, chip);
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    MAIN_HANDLER.removeCallbacks(longPress);
                    return true;
                default:
                    return false;
            }
        });
        return chip;
    }

    private static void toggleOrRestartPomodoro(Activity activity, TextView chip) {
        long rem = currentPomodoroRemainingSec();
        if (rem <= 0L) {
            resetPomodoroTimer();
        } else if (pomodoroPaused) {
            pomodoroPaused = false;
            pomodoroEndElapsedMs = SystemClock.elapsedRealtime() + (pomodoroPausedRemainingSec * 1000L);
        } else {
            pomodoroPausedRemainingSec = rem;
            pomodoroPaused = true;
        }
        schedulePomodoroTick(activity, chip);
    }

    private static void schedulePomodoroTick(final Activity activity, final TextView chip) {
        if (activity == null || chip == null || activity.isFinishing() || activity.isDestroyed()) return;
        long rem = currentPomodoroRemainingSec();
        String label = formatPomodoroClock(rem) + (pomodoroPaused ? " \u23F8" : "");
        chip.setText(label);
        if (rem <= 0L && !pomodoroPaused) {
            pomodoroPaused = true;
            pomodoroPausedRemainingSec = 0L;
            boolean vi = DuolingoSettings.isVietnamese();
            String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
            Toast.makeText(activity,
                    AuroraI18n.localize(langMode,
                            "Pomodoro study block complete! Rest your eyes for 5 minutes (tap timer to restart).",
                            "Đã hoàn thành phiên học Pomodoro! Nghỉ mắt 5 phút nhé (chạm đồng hồ để bắt đầu lại)."),
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (!pomodoroPaused && chip.isAttachedToWindow()) {
            chip.postDelayed(() -> {
                if (chip.isAttachedToWindow() && DuolingoSettings.isActive(DuolingoPatchFeature.STUDY_POMODORO_TIMER)) {
                    schedulePomodoroTick(activity, chip);
                }
            }, 1000L);
        }
    }

    public static void launchFocusModeSettings(Activity activity, boolean vi) {
        if (activity == null) return;
        String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
        try {
            Intent i = new Intent();
            i.setClassName(activity.getPackageName(), ACT_FOCUS_MODE_SETTINGS);
            activity.startActivity(i);
        } catch (Throwable ignored) {
            Toast.makeText(activity,
                    AuroraI18n.localize(langMode,
                            "Focus Mode settings screen unavailable on this build",
                            "Màn hình Focus Mode không khả dụng trên bản build này"),
                    Toast.LENGTH_SHORT).show();
        }
    }

    public static void launchDebugMenu(Activity activity, boolean vi) {
        if (activity == null) return;
        String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();
        try {
            Intent i = new Intent();
            i.setClassName(activity.getPackageName(), ACT_DEBUG_ACTIVITY);
            activity.startActivity(i);
        } catch (Throwable t1) {
            try {
                Intent i2 = new Intent();
                i2.setClassName(activity.getPackageName(), ACT_DEBUG_ENTRY);
                activity.startActivity(i2);
            } catch (Throwable t2) {
                Toast.makeText(activity,
                        AuroraI18n.localize(langMode,
                                "Duolingo DebugActivity unavailable on this build",
                                "Màn hình DebugActivity không khả dụng trên bản build này"),
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        DuolingoSettings.init(activity);

        final AuroraTokens.BrandSpec brand = DuolingoSettingsDialog.brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = DuolingoSettings.isVietnamese();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, langMode);
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "Foreign Script Magnifier (CJK / Arabic / Devanagari)",
                        "Phóng Đại Chữ Tượng Hình & Ngoại Ngữ (100%–145%)")));

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode,
                        "🔎 Lesson Script Scale: " + DuolingoSettings.getScriptScalePercent() + "% (Tap to Select)",
                        "🔎 Cỡ Chữ Trong Bài Học: " + DuolingoSettings.getScriptScalePercent() + "% (Chạm Để Chọn)"),
                1, v -> {
                    final int[] presets = new int[]{100, 115, 125, 135, 145};
                    final String[] labels = new String[]{
                            "100% (Default)", "115% (Comfortable)", "125% (Kanji / Hanzi / Arabic)",
                            "135% (Large Script)", "145% (Maximum Clarity)"
                    };
                    new AlertDialog.Builder(activity)
                            .setTitle(AuroraI18n.localize(langMode, "Select SessionActivity Script Scale", "Chọn Độ Phóng Đại Chữ Bài Học"))
                            .setItems(labels, (d, idx) -> {
                                DuolingoSettings.setScriptScalePercent(presets[idx]);
                                DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.HIGH_CONTRAST_SCRIPT_READER, presets[idx] > 100);
                                applyScriptMagnifierToActivity(activity);
                                dialog.dismiss();
                                show(activity);
                            })
                            .show();
                }));

        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "LoudnessEnhancer Speech Clarity Booster",
                        "Khuếch Đại Giọng Đọc Luyện Nghe (LoudnessEnhancer)")));

        int curDb = DuolingoSettings.getLoudnessGainMb() / 100;
        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode,
                        "🔊 Listening Speech Boost: +" + curDb + " dB (Tap to Adjust)",
                        "🔊 Mức Tăng Âm Lượng Bài Nghe: +" + curDb + " dB (Chạm Để Chỉnh)"),
                1, v -> {
                    final int[] mbPresets = new int[]{300, 450, 600, 750, 800};
                    final String[] labels = new String[]{
                            "+3.0 dB (Gentle Clarity)", "+4.5 dB (Balanced Speech)",
                            "+6.0 dB (Clear Dictation)", "+7.5 dB (Noisy Transit)", "+8.0 dB (Max Gain)"
                    };
                    new AlertDialog.Builder(activity)
                            .setTitle(AuroraI18n.localize(langMode, "Select LoudnessEnhancer Gain", "Chọn Mức Khuếch Đại Luyện Nghe"))
                            .setItems(labels, (d, idx) -> {
                                DuolingoSettings.setLoudnessGainMb(mbPresets[idx]);
                                DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.LISTENING_CLARITY_BOOSTER, true);
                                dialog.dismiss();
                                show(activity);
                            })
                            .show();
                }));

        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "Pomodoro Study Focus Timer HUD",
                        "Đồng Hồ Học Tập Tập Trung Pomodoro")));

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode,
                        "⏱ Block Length: " + DuolingoSettings.getPomodoroMinutes() + " min (Tap to Toggle 20m / 25m & Reset)",
                        "⏱ Thời Lượng Phiên Học: " + DuolingoSettings.getPomodoroMinutes() + " phút (Chạm Đổi 20p / 25p & Đặt Lại)"),
                1, v -> {
                    int next = DuolingoSettings.getPomodoroMinutes() == 20 ? 25 : 20;
                    DuolingoSettings.setPomodoroMinutes(next);
                    DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.STUDY_POMODORO_TIMER, true);
                    resetPomodoroTimer();
                    syncPomodoroHud(activity);
                    dialog.dismiss();
                    show(activity);
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "🧘 Open Native Duolingo Focus Mode Settings", "🧘 Mở Trang Cài Đặt Focus Mode Ẩn Của Duolingo"),
                1, v -> launchFocusModeSettings(activity, vi)));

        if (DuolingoSettings.isActive(DuolingoPatchFeature.ENABLE_DEBUG_MODE)) {
            content.addView(AuroraComponents.makeButton(activity, p,
                    AuroraI18n.localize(langMode, "🛠 Open Duolingo Internal Debug Menu", "🛠 Mở Menu Debug Nội Bộ Duolingo"),
                    1, v -> launchDebugMenu(activity, vi)));
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "Close Study Studio", "Đóng Trạm Học Tập"),
                1, v -> dialog.dismiss()));

        dialog.show();
    }
}
