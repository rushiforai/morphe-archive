/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudAudioStudio.java
// Java / Android API 26+ / Clean-room Media3 Speed & Pitch, 5-Band EQ/Bass/Loudness DSP, Logarithmic Sleep Timer & Icon Switcher

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraReflectCache;
import app.zaxor.aurora.AuroraTokens;

public final class SoundCloudAudioStudio {

    public static final String ALIAS_CLASSIC = "com.soundcloud.android.launcher.LauncherActivity";
    public static final String ALIAS_SUNSET = "com.soundcloud.android.launcher.LauncherActivitySunsetIconAlias";
    public static final String ALIAS_LAVENDER = "com.soundcloud.android.launcher.LauncherActivityLavenderIconAlias";

    private static final String MEDIA3_PLAYBACK_PARAMS = "androidx.media3.common.PlaybackParameters";
    private static final long SLEEP_FADE_WINDOW_MS = 20_000L;

    // 5-band EQ preset curves in millibels (-600 .. +600 mB across Low, Low-Mid, Mid, High-Mid, High)
    private static final short[][] EQ_PRESET_CURVES_MB = new short[][]{
            {0, 0, 0, 0, 0},             // 0: Flat Studio Reference
            {520, 280, -60, 140, 260},   // 1: Sub-Bass Club & EDM
            {260, 140, -80, -140, -220}, // 2: Warm Late-Night DJ Mix
            {-180, 120, 380, 320, 100},  // 3: Clear Vocal & Podcast
            {120, 40, 80, 300, 480}      // 4: Crisp Treble Air
    };

    private static final Object DSP_LOCK = new Object();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile WeakReference<Object> activeExoPlayer = new WeakReference<>(null);
    private static volatile int activeAudioSessionId = 0;
    private static Equalizer equalizer;
    private static BassBoost bassBoost;
    private static LoudnessEnhancer loudnessEnhancer;
    private static int attachedSessionId = 0;

    private static volatile long sleepTargetElapsedMs = 0L;
    private static final Runnable SLEEP_TICK_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            tickSleepTimer();
        }
    };

    private SoundCloudAudioStudio() {}

    public static void registerExoPlayer(Object exoPlayer) {
        if (exoPlayer == null) return;
        activeExoPlayer = new WeakReference<>(exoPlayer);
        syncPlaybackSpeedAndPitch();
    }

    public static void onAudioSessionIdChanged(Object componentListener, int audioSessionId) {
        if (componentListener != null && activeExoPlayer.get() == null) {
            Object outer = AuroraReflectCache.readField(componentListener, "this$0");
            if (outer == null) outer = AuroraReflectCache.readField(componentListener, "a");
            if (outer != null && outer.getClass().getName().contains("ExoPlayerImpl")) {
                activeExoPlayer = new WeakReference<>(outer);
            }
        }
        if (audioSessionId > 0) {
            activeAudioSessionId = audioSessionId;
            syncPlaybackSpeedAndPitch();
            syncAudioEffects();
        }
    }

    public static long getCurrentPositionMs() {
        final Object player = activeExoPlayer.get();
        if (player == null) return 0L;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            return 0L;
        }
        Object pos = AuroraReflectCache.invoke(player, "getCurrentPosition");
        if (pos instanceof Number) {
            return Math.max(0L, ((Number) pos).longValue());
        }
        return 0L;
    }

    public static int getActiveAudioSessionId() {
        return activeAudioSessionId;
    }

    public static boolean isPlaying() {
        Object player = activeExoPlayer.get();
        if (player != null && Looper.myLooper() == Looper.getMainLooper()) {
            Object p = AuroraReflectCache.invoke(player, "isPlaying");
            if (p instanceof Boolean) return (Boolean) p;
        }
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx != null) {
            try {
                AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) return am.isMusicActive();
            } catch (Throwable ignored) {}
        }
        return false;
    }

    public static void togglePlayPause() {
        MAIN_HANDLER.post(() -> {
            Object player = activeExoPlayer.get();
            if (player != null) {
                Object p = AuroraReflectCache.invoke(player, "isPlaying");
                if (Boolean.TRUE.equals(p)) {
                    AuroraReflectCache.invoke(player, "pause");
                } else {
                    AuroraReflectCache.invoke(player, "play");
                }
                return;
            }
            Context ctx = SoundCloudSettings.getAppContext();
            if (ctx != null) {
                try {
                    AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                    if (am != null) {
                        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
                        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
                    }
                } catch (Throwable ignored) {}
            }
        });
    }

    public static void skipToNext() {
        MAIN_HANDLER.post(() -> {
            Object player = activeExoPlayer.get();
            if (player != null) {
                AuroraReflectCache.invoke(player, "seekToNext");
                return;
            }
            Context ctx = SoundCloudSettings.getAppContext();
            if (ctx != null) {
                try {
                    AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                    if (am != null) {
                        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_NEXT));
                        am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_NEXT));
                    }
                } catch (Throwable ignored) {}
            }
        });
    }

    public static String[] getCurrentTrackTitleAndArtist() {
        Object player = activeExoPlayer.get();
        if (player != null && Looper.myLooper() == Looper.getMainLooper()) {
            try {
                Object meta = AuroraReflectCache.invoke(player, "getMediaMetadata");
                if (meta != null) {
                    Object title = AuroraReflectCache.readField(meta, "title");
                    Object artist = AuroraReflectCache.readField(meta, "artist");
                    String t = title != null ? title.toString().trim() : "";
                    String a = artist != null ? artist.toString().trim() : "";
                    if (!t.isEmpty()) return new String[]{t, a};
                }
            } catch (Throwable ignored) {}
        }
        return new String[]{"", ""};
    }

    public static void pauseActivePlayer() {
        MAIN_HANDLER.post(() -> {
            Object player = activeExoPlayer.get();
            if (player != null) {
                AuroraReflectCache.invoke(player, "pause");
            } else {
                Context ctx = SoundCloudSettings.getAppContext();
                if (ctx != null) {
                    try {
                        AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                        if (am != null && am.isMusicActive()) {
                            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
                            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
                        }
                    } catch (Throwable ignored) {}
                }
            }
        });
    }

    public static void syncPlaybackSpeedAndPitch() {
        MAIN_HANDLER.post(() -> {
            Object player = activeExoPlayer.get();
            if (player == null) return;
            boolean studioActive = SoundCloudSettings.isActive(SoundCloudPatchFeature.PLAYBACK_SPEED_DSP_STUDIO);
            float speed = studioActive ? (SoundCloudSettings.getPlaybackSpeedX100() / 100f) : 1.0f;
            speed = Math.max(0.5f, Math.min(2.5f, speed));
            float pitch = (studioActive && SoundCloudSettings.getPitchMode() == SoundCloudSettings.PITCH_MODE_VINYL_LINKED)
                    ? speed
                    : 1.0f;
            applyMedia3PlaybackParameters(player, speed, pitch);
        });
    }

    private static void applyMedia3PlaybackParameters(Object player, float speed, float pitch) {
        if (player == null) return;
        try {
            ClassLoader cl = player.getClass().getClassLoader();
            Class<?> paramsCls = AuroraReflectCache.findClass(cl, MEDIA3_PLAYBACK_PARAMS);
            if (paramsCls == null) return;
            Object paramsObj = AuroraReflectCache.newInstance(
                    paramsCls, new Class<?>[]{float.class, float.class}, speed, pitch);
            if (paramsObj == null) {
                paramsObj = AuroraReflectCache.newInstance(
                        paramsCls, new Class<?>[]{float.class}, speed);
            }
            if (paramsObj == null) return;
            Class<?>[] sig = new Class<?>[]{paramsCls};
            // Verified in SoundCloud 2026.12.04 REA: ExoPlayerImpl minifies setPlaybackParameters to e(PlaybackParameters)V
            if (AuroraReflectCache.findPublicMethod(player.getClass(), "setPlaybackParameters", sig) != null
                    || AuroraReflectCache.findMethod(player.getClass(), "setPlaybackParameters", sig) != null) {
                AuroraReflectCache.invoke(player, "setPlaybackParameters", sig, paramsObj);
            } else {
                AuroraReflectCache.invoke(player, "e", sig, paramsObj);
            }
        } catch (Throwable ignored) {}
    }

    public static void syncAudioEffects() {
        final int sessionId = activeAudioSessionId;
        if (sessionId <= 0) return;
        final boolean dspStudioOn = SoundCloudSettings.isActive(SoundCloudPatchFeature.PLAYBACK_SPEED_DSP_STUDIO);
        final boolean nightNormOn = SoundCloudSettings.isActive(SoundCloudPatchFeature.BASS_NIGHT_NORMALIZER);
        final int preset = dspStudioOn ? SoundCloudSettings.getEqPreset() : (nightNormOn ? 2 : 0);
        final int bassStrength = dspStudioOn ? SoundCloudSettings.getBassStrength() : (nightNormOn ? 220 : 0);
        final int loudnessMb = dspStudioOn ? SoundCloudSettings.getLoudnessGainMb() : (nightNormOn ? 250 : 0);
        final boolean wantAnyDsp = (dspStudioOn || nightNormOn)
                && (preset > 0 || bassStrength > 0 || loudnessMb > 0);

        synchronized (DSP_LOCK) {
            if (!wantAnyDsp) {
                releaseEffectsLocked();
                return;
            }
            if (attachedSessionId != sessionId) {
                releaseEffectsLocked();
                attachedSessionId = sessionId;
            }
            try {
                if (preset > 0) {
                    if (equalizer == null) {
                        equalizer = new Equalizer(0, sessionId);
                    }
                    short bands = equalizer.getNumberOfBands();
                    short[] range = equalizer.getBandLevelRange();
                    short minMb = range != null && range.length >= 2 ? range[0] : -1500;
                    short maxMb = range != null && range.length >= 2 ? range[1] : 1500;
                    short[] curve = EQ_PRESET_CURVES_MB[Math.min(preset, EQ_PRESET_CURVES_MB.length - 1)];
                    for (short b = 0; b < bands; b++) {
                        int idx = Math.min(b, curve.length - 1);
                        short target = (short) Math.max(minMb, Math.min(maxMb, curve[idx]));
                        equalizer.setBandLevel(b, target);
                    }
                    equalizer.setEnabled(true);
                } else if (equalizer != null) {
                    equalizer.setEnabled(false);
                }
            } catch (Throwable ignored) {}

            try {
                if (bassStrength > 0) {
                    if (bassBoost == null) {
                        bassBoost = new BassBoost(0, sessionId);
                    }
                    if (bassBoost.getStrengthSupported()) {
                        bassBoost.setStrength((short) Math.max(0, Math.min(1000, bassStrength)));
                    }
                    bassBoost.setEnabled(true);
                } else if (bassBoost != null) {
                    bassBoost.setEnabled(false);
                }
            } catch (Throwable ignored) {}

            try {
                if (loudnessMb > 0) {
                    if (loudnessEnhancer == null) {
                        loudnessEnhancer = new LoudnessEnhancer(sessionId);
                    }
                    loudnessEnhancer.setTargetGain(Math.max(0, Math.min(1000, loudnessMb)));
                    loudnessEnhancer.setEnabled(true);
                } else if (loudnessEnhancer != null) {
                    loudnessEnhancer.setEnabled(false);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static void releaseEffectsLocked() {
        if (equalizer != null) {
            try {
                equalizer.setEnabled(false);
                equalizer.release();
            } catch (Throwable ignored) {}
            equalizer = null;
        }
        if (bassBoost != null) {
            try {
                bassBoost.setEnabled(false);
                bassBoost.release();
            } catch (Throwable ignored) {}
            bassBoost = null;
        }
        if (loudnessEnhancer != null) {
            try {
                loudnessEnhancer.setEnabled(false);
                loudnessEnhancer.release();
            } catch (Throwable ignored) {}
            loudnessEnhancer = null;
        }
        attachedSessionId = 0;
    }

    /**
     * Pure logarithmic perceptual gain curve (`0.0f .. 1.0f`) for smooth decibel fade-out.
     */
    static float computeLogarithmicFadeGain(long remainingMs, long fadeWindowMs) {
        if (fadeWindowMs <= 0L || remainingMs >= fadeWindowMs) return 1.0f;
        if (remainingMs <= 0L) return 0.0f;
        double linear = (double) remainingMs / (double) fadeWindowMs;
        double curved = (Math.pow(10.0, linear) - 1.0) / 9.0;
        return (float) Math.max(0.0, Math.min(1.0, curved));
    }

    public static void startSleepFadeTimer(int minutes) {
        MAIN_HANDLER.removeCallbacks(SLEEP_TICK_RUNNABLE);
        if (minutes <= 0) {
            sleepTargetElapsedMs = 0L;
            setExoPlayerVolume(1.0f);
            return;
        }
        sleepTargetElapsedMs = SystemClock.elapsedRealtime() + (minutes * 60_000L);
        MAIN_HANDLER.postDelayed(SLEEP_TICK_RUNNABLE, 1000L);
    }

    public static int getRemainingSleepMinutes() {
        long target = sleepTargetElapsedMs;
        if (target <= 0L) return 0;
        long rem = target - SystemClock.elapsedRealtime();
        return rem <= 0L ? 0 : (int) Math.ceil(rem / 60_000.0);
    }

    private static void tickSleepTimer() {
        long target = sleepTargetElapsedMs;
        if (target <= 0L) return;
        long remaining = target - SystemClock.elapsedRealtime();
        if (remaining <= 0L) {
            sleepTargetElapsedMs = 0L;
            setExoPlayerVolume(0.0f);
            pauseActivePlayer();
            // Restore player volume to unity 600ms after pause so next playback starts at normal volume
            MAIN_HANDLER.postDelayed(() -> setExoPlayerVolume(1.0f), 600L);
            return;
        }
        if (remaining <= SLEEP_FADE_WINDOW_MS) {
            float gain = computeLogarithmicFadeGain(remaining, SLEEP_FADE_WINDOW_MS);
            setExoPlayerVolume(gain);
            MAIN_HANDLER.postDelayed(SLEEP_TICK_RUNNABLE, 400L);
        } else {
            MAIN_HANDLER.postDelayed(SLEEP_TICK_RUNNABLE, Math.min(5000L, remaining - SLEEP_FADE_WINDOW_MS + 200L));
        }
    }

    private static void setExoPlayerVolume(float volume) {
        Object player = activeExoPlayer.get();
        if (player == null) return;
        float clamped = Math.max(0f, Math.min(1f, volume));
        AuroraReflectCache.invoke(player, "setVolume", new Class<?>[]{float.class}, clamped);
    }

    /**
     * Switches between SoundCloud's verified built-in launcher `<activity-alias>` icons:
     * `Classic` (`LauncherActivity`), `Sunset` (`LauncherActivitySunsetIconAlias`),
     * and `Lavender` (`LauncherActivityLavenderIconAlias`).
     */
    public static boolean applyLauncherIconAlias(Context context, String aliasKey) {
        if (context == null || aliasKey == null) return false;
        String targetCls;
        if (SoundCloudSettings.ICON_SUNSET.equals(aliasKey)) {
            targetCls = ALIAS_SUNSET;
        } else if (SoundCloudSettings.ICON_LAVENDER.equals(aliasKey)) {
            targetCls = ALIAS_LAVENDER;
        } else {
            aliasKey = SoundCloudSettings.ICON_CLASSIC;
            targetCls = ALIAS_CLASSIC;
        }
        try {
            PackageManager pm = context.getPackageManager();
            String pkg = context.getPackageName();
            String[] managed = new String[]{ALIAS_CLASSIC, ALIAS_SUNSET, ALIAS_LAVENDER};
            for (String cls : managed) {
                int state = cls.equals(targetCls)
                        ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
                pm.setComponentEnabledSetting(
                        new ComponentName(pkg, cls),
                        state,
                        PackageManager.DONT_KILL_APP
                );
            }
            SoundCloudSettings.setIconAlias(aliasKey);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void showStudioDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        SoundCloudSettings.init(activity);
        final boolean vi = SoundCloudSettings.isVietnamese();
        final AuroraTokens.BrandSpec brand = SoundCloudSettingsDialog.brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, AuroraI18n.getActiveLanguageMode());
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
                vi ? "🎛️ SoundCloud Audio, DSP & Icon Studio" : "🎛️ SoundCloud Audio, DSP & Icon Studio"));

        if (SoundCloudSettings.isApplied(SoundCloudPatchFeature.PLAYBACK_SPEED_DSP_STUDIO)) {
            // 1. Speed Slider (0.50x .. 2.50x in 0.05x steps -> progress 0..40)
            final TextView speedLabel = new TextView(activity);
            speedLabel.setTextColor(p.textPrimary);
            speedLabel.setPadding(0, AuroraMotion.dp(activity, 8), 0, AuroraMotion.dp(activity, 4));
            updateSpeedLabel(speedLabel, SoundCloudSettings.getPlaybackSpeedX100(), vi);
            content.addView(speedLabel);

            SeekBar speedBar = new SeekBar(activity);
            speedBar.setMax(40);
            speedBar.setProgress((SoundCloudSettings.getPlaybackSpeedX100() - 50) / 5);
            speedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    int x100 = 50 + (progress * 5);
                    updateSpeedLabel(speedLabel, x100, vi);
                    if (fromUser) {
                        SoundCloudSettings.setPlaybackSpeedX100(x100);
                        syncPlaybackSpeedAndPitch();
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
            content.addView(speedBar);

            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "↺ Đặt lại tốc độ chuẩn 1.00x" : "↺ Reset Playback Speed to 1.00x",
                    1, v -> {
                        SoundCloudSettings.setPlaybackSpeedX100(100);
                        speedBar.setProgress(10);
                        updateSpeedLabel(speedLabel, 100, vi);
                        syncPlaybackSpeedAndPitch();
                    }));

            content.addView(AuroraComponents.makeSwitchRow(activity, p,
                    vi ? "Chế độ Đĩa than Vinyl (Slowed / Nightcore Pitch-Link)"
                            : "Analog Vinyl Pitch-Link Mode (Slowed / Nightcore)",
                    vi ? "TẮT = Giữ nguyên giọng gốc (Pitch Lock). BẬT = Cao độ đổi theo tốc độ (0.85x Slowed / 1.20x Nightcore)."
                            : "OFF = Preserve original pitch. ON = Link pitch with speed for natural Slowed & Nightcore mixes.",
                    SoundCloudSettings.getPitchMode() == SoundCloudSettings.PITCH_MODE_VINYL_LINKED,
                    (sw, checked) -> {
                        SoundCloudSettings.setPitchMode(checked
                                ? SoundCloudSettings.PITCH_MODE_VINYL_LINKED
                                : SoundCloudSettings.PITCH_MODE_LOCK);
                        syncPlaybackSpeedAndPitch();
                    }));

            // 2. 5-Band EQ Preset + Sub-Bass + Loudness Enhancer
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    vi ? "🔊 Bộ cân bằng 5 dải EQ, Sub-Bass & Chuẩn hóa DJ"
                            : "🔊 5-Band Equalizer, Sub-Bass & DJ Loudness DSP"));

            content.addView(AuroraComponents.makeButton(activity, p,
                    (vi ? "🎚️ Cấu hình EQ hiện tại: " : "🎚️ Active EQ Curve: ")
                            + formatEqPresetName(SoundCloudSettings.getEqPreset(), vi),
                    1, v -> showEqPresetPicker(activity, dialog)));

            final TextView bassLabel = new TextView(activity);
            bassLabel.setTextColor(p.textPrimary);
            bassLabel.setPadding(0, AuroraMotion.dp(activity, 8), 0, AuroraMotion.dp(activity, 4));
            bassLabel.setText((vi ? "Sub-Bass Boost: " : "Sub-Bass Boost: ")
                    + (SoundCloudSettings.getBassStrength() / 10) + "%");
            content.addView(bassLabel);

            SeekBar bassBar = new SeekBar(activity);
            bassBar.setMax(100);
            bassBar.setProgress(SoundCloudSettings.getBassStrength() / 10);
            bassBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    bassLabel.setText("Sub-Bass Boost: " + progress + "%");
                    if (fromUser) {
                        SoundCloudSettings.setBassStrength(progress * 10);
                        syncAudioEffects();
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
            content.addView(bassBar);

            final TextView loudLabel = new TextView(activity);
            loudLabel.setTextColor(p.textPrimary);
            loudLabel.setPadding(0, AuroraMotion.dp(activity, 8), 0, AuroraMotion.dp(activity, 4));
            loudLabel.setText(String.format(Locale.US,
                    vi ? "Tăng độ lớn Loudness Enhancer: +%.1f dB" : "DJ Mix Loudness Gain: +%.1f dB",
                    SoundCloudSettings.getLoudnessGainMb() / 100f));
            content.addView(loudLabel);

            SeekBar loudBar = new SeekBar(activity);
            loudBar.setMax(100);
            loudBar.setProgress(SoundCloudSettings.getLoudnessGainMb() / 10);
            loudBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    int mb = progress * 10;
                    loudLabel.setText(String.format(Locale.US,
                            vi ? "Tăng độ lớn Loudness Enhancer: +%.1f dB" : "DJ Mix Loudness Gain: +%.1f dB",
                            mb / 100f));
                    if (fromUser) {
                        SoundCloudSettings.setLoudnessGainMb(mb);
                        syncAudioEffects();
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override public void onStopTrackingTouch(SeekBar seekBar) {}
            });
            content.addView(loudBar);
        }

        // 3. Logarithmic Fade-Out Sleep Timer & Timestamp Share
        if (SoundCloudSettings.isApplied(SoundCloudPatchFeature.SLEEP_FADEOUT_TIMER)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    vi ? "🌙 Hẹn giờ ngủ giảm âm Logarit & Chia sẻ mốc thời gian"
                            : "🌙 Logarithmic Sleep Fade-Out & Timestamp Share"));
            int rem = getRemainingSleepMinutes();
            String sleepBtnText = rem > 0
                    ? (vi ? "⏱️ Đang hẹn tắt nhạc (còn ~" + rem + " phút · giảm âm 20s cuối)"
                    : "⏱️ Sleep Timer Active (~" + rem + " min left · 20s log fade)")
                    : (vi ? "⏱️ Đặt hẹn giờ tắt nhạc giảm âm êm (15–90 phút)"
                    : "⏱️ Start Logarithmic Fade-Out Sleep Timer (15–90 min)");
            content.addView(AuroraComponents.makeButton(activity, p, sleepBtnText, 1,
                    v -> showSleepTimerPicker(activity, dialog)));
        }

        if (SoundCloudSettings.isApplied(SoundCloudPatchFeature.CLEAN_TRACK_SHARE_URL)) {
            content.addView(AuroraComponents.makeSwitchRow(activity, p,
                    vi ? "Đính kèm mốc thời gian đang nghe (#t=1m23s) khi chia sẻ"
                            : "Include current playback timestamp (#t=1m23s) when sharing",
                    vi ? "Tự gắn #t=phút-giây vào link đã xóa ?si= để bạn bè nghe đúng đoạn drop."
                            : "Appends #t=mm:ss to sanitized ?si=-free links so friends jump straight to the drop.",
                    SoundCloudSettings.isIncludeTimestampOnShare(),
                    (sw, checked) -> SoundCloudSettings.setIncludeTimestampOnShare(checked)));
        }

        // 4. Built-in Classic / Sunset / Lavender Launcher Icon Switcher & Native AppFeatures Lab
        if (SoundCloudSettings.isApplied(SoundCloudPatchFeature.LAUNCHER_ICON_APPFEATURES_LAB)) {
            content.addView(AuroraComponents.makeSectionHeading(activity, p,
                    vi ? "🎨 Đổi Biểu tượng Màn hình chính & Phòng Lab Ẩn"
                            : "🎨 Launcher Icon Switcher & Native AppFeatures Lab"));
            content.addView(AuroraComponents.makeButton(activity, p,
                    (vi ? "🎨 Đổi Icon SoundCloud (Hiện tại: " : "🎨 Switch Launcher Icon (Active: ")
                            + SoundCloudSettings.getIconAlias().toUpperCase(Locale.US) + ")",
                    1, v -> showIconSwitcherPicker(activity, dialog)));

            content.addView(AuroraComponents.makeSwitchRow(activity, p,
                    vi ? "Kích hoạt cờ UX ẩn AppFeatures (Xếp bình luận hay & Liked-By)"
                            : "Enable dormant AppFeatures UX flags (Popular Comments & Liked-By)",
                    vi ? "Mở khóa các cờ UX có sẵn trong mã gốc SoundCloud 2026.12.04."
                            : "Activates verified dormant UX flags inside AppFeaturesProvider.",
                    SoundCloudSettings.isEnhancedAppFeaturesUxEnabled(),
                    (sw, checked) -> SoundCloudSettings.setEnhancedAppFeaturesUxEnabled(checked)));

            content.addView(AuroraComponents.makeButton(activity, p,
                    vi ? "🧪 Mở Bảng Cờ Gốc AppFeaturesPreferencesActivity"
                            : "🧪 Open Native AppFeaturesPreferencesActivity",
                    1, v -> launchInternalActivity(activity,
                            "com.soundcloud.android.properties.settings.AppFeaturesPreferencesActivity",
                            "com.soundcloud.android.listeners.dev.playback.PlaybackDevActivity")));
        }

        content.addView(AuroraComponents.makeButton(activity, p,
                vi ? "Đóng Phòng Thu" : "Close Audio Studio",
                0, v -> dialog.dismiss()));

        dialog.show();
    }

    private static void updateSpeedLabel(TextView tv, int speedX100, boolean vi) {
        tv.setText(String.format(Locale.US,
                vi ? "Tốc độ phát trực tiếp: %.2fx (0.50x – 2.50x)"
                        : "Live Playback Speed: %.2fx (0.50x – 2.50x)",
                speedX100 / 100f));
    }

    private static String formatEqPresetName(int preset, boolean vi) {
        switch (preset) {
            case 1: return vi ? "Sub-Bass Club & EDM" : "Sub-Bass Club & EDM";
            case 2: return vi ? "Đêm Ấm Dịu Tai (Warm Night DJ)" : "Warm Late-Night DJ Mix";
            case 3: return vi ? "Giọng Hát & Podcast Rõ Nét" : "Clear Vocal & Podcast";
            case 4: return vi ? "Treble Air Sáng Thoáng" : "Crisp Treble Air";
            default: return vi ? "Mặc định Phẳng (Flat)" : "Flat Studio Reference";
        }
    }

    private static void showEqPresetPicker(final Activity activity, final Dialog parent) {
        final boolean vi = SoundCloudSettings.isVietnamese();
        String[] items = new String[]{
                formatEqPresetName(0, vi),
                formatEqPresetName(1, vi),
                formatEqPresetName(2, vi),
                formatEqPresetName(3, vi),
                formatEqPresetName(4, vi)
        };
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Chọn cấu hình Equalizer 5 dải" : "Select 5-Band Equalizer Curve")
                .setItems(items, (d, which) -> {
                    SoundCloudSettings.setEqPreset(which);
                    syncAudioEffects();
                    parent.dismiss();
                    showStudioDialog(activity);
                })
                .show();
    }

    private static void showSleepTimerPicker(final Activity activity, final Dialog parent) {
        final boolean vi = SoundCloudSettings.isVietnamese();
        final int[] mins = new int[]{0, 15, 30, 45, 60, 90};
        String[] items = vi
                ? new String[]{"Tắt hẹn giờ ngủ", "15 phút (giảm âm êm 20s cuối)", "30 phút", "45 phút", "60 phút", "90 phút"}
                : new String[]{"Off (Cancel timer)", "15 minutes (20s logarithmic fade)", "30 minutes", "45 minutes", "60 minutes", "90 minutes"};
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Hẹn giờ tắt nhạc giảm âm Logarit" : "Logarithmic Fade-Out Sleep Timer")
                .setItems(items, (d, which) -> {
                    int chosen = mins[which];
                    startSleepFadeTimer(chosen);
                    Toast.makeText(activity,
                            chosen > 0
                                    ? (vi ? "🌙 Đã hẹn tắt nhạc sau " + chosen + " phút" : "🌙 Sleep fade timer set for " + chosen + " min")
                                    : (vi ? "Đã hủy hẹn giờ ngủ" : "Sleep timer cancelled"),
                            Toast.LENGTH_SHORT).show();
                    parent.dismiss();
                    showStudioDialog(activity);
                })
                .show();
    }

    private static void showIconSwitcherPicker(final Activity activity, final Dialog parent) {
        final boolean vi = SoundCloudSettings.isVietnamese();
        final String[] keys = new String[]{
                SoundCloudSettings.ICON_CLASSIC,
                SoundCloudSettings.ICON_SUNSET,
                SoundCloudSettings.ICON_LAVENDER
        };
        String[] labels = vi
                ? new String[]{"Classic Orange (Mặc định)", "Sunset Gradient (Hoàng hôn)", "Lavender Violet (Tím Oải hương)"}
                : new String[]{"Classic Orange (Stock)", "Sunset Gradient", "Lavender Violet"};
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Chọn biểu tượng SoundCloud" : "Select SoundCloud Launcher Icon")
                .setItems(labels, (d, which) -> {
                    boolean ok = applyLauncherIconAlias(activity, keys[which]);
                    Toast.makeText(activity,
                            ok
                                    ? (vi ? "✅ Đã chuyển sang biểu tượng " + labels[which]
                                    : "✅ Switched launcher icon to " + labels[which])
                                    : (vi ? "⚠️ Launcher từ chối đổi alias" : "⚠️ Launcher rejected icon alias update"),
                            Toast.LENGTH_SHORT).show();
                    parent.dismiss();
                    showStudioDialog(activity);
                })
                .show();
    }

    private static void launchInternalActivity(Activity activity, String... classNames) {
        for (String cls : classNames) {
            try {
                Intent i = new Intent();
                i.setClassName(activity.getPackageName(), cls);
                activity.startActivity(i);
                return;
            } catch (Throwable ignored) {}
        }
        boolean vi = SoundCloudSettings.isVietnamese();
        Toast.makeText(activity,
                vi ? "Màn hình chẩn đoán bị khóa trên bản build này"
                        : "Internal diagnostic screen restricted on this build",
                Toast.LENGTH_SHORT).show();
    }
}
