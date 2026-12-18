/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/amazonmusic/src/main/java/app/zaxor/extension/amazonmusic/AmazonMusicAudioStudio.java

package app.zaxor.extension.amazonmusic;

import android.content.Context;
import android.media.AudioManager;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;

public final class AmazonMusicAudioStudio {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // 5-band presets in millibels: Flat, Bass Punch, Vocal Studio, Acoustic, Late Night, Electronic
    private static final short[][] PRESETS_MB = new short[][]{
            {0, 0, 0, 0, 0},
            {450, 260, 0, 120, 240},
            {-120, 180, 380, 260, 80},
            {150, 200, 120, 240, 180},
            {-220, 100, 180, -80, -280},
            {420, 180, -100, 220, 380}
    };

    private static volatile Equalizer equalizer;
    private static volatile BassBoost bassBoost;
    private static volatile LoudnessEnhancer loudness;
    private static volatile int activeSessionId = 0;
    private static volatile long sleepEndUptimeMs = 0L;
    private static volatile Runnable pendingSleepTick;

    private AmazonMusicAudioStudio() {}

    public static synchronized void applyDsp(int audioSessionId) {
        if (!AmazonMusicSettings.isActive(AmazonMusicPatchFeature.AUDIO_DSP_STUDIO)) {
            releaseDsp();
            return;
        }
        int session = Math.max(0, audioSessionId);
        if (session != activeSessionId) {
            releaseDsp();
            activeSessionId = session;
        }
        try {
            int preset = AmazonMusicSettings.getEqPreset();
            if (preset > 0) {
                if (equalizer == null) equalizer = new Equalizer(0, session);
                equalizer.setEnabled(true);
                short bands = equalizer.getNumberOfBands();
                short[] gains = PRESETS_MB[Math.min(preset, PRESETS_MB.length - 1)];
                for (short b = 0; b < bands; b++) {
                    short g = gains[Math.min(b, gains.length - 1)];
                    equalizer.setBandLevel(b, g);
                }
            } else if (equalizer != null) {
                equalizer.setEnabled(false);
            }
        } catch (Throwable ignored) {}

        try {
            int bass = AmazonMusicSettings.getBassStrength();
            if (bass > 0) {
                if (bassBoost == null) bassBoost = new BassBoost(0, session);
                bassBoost.setEnabled(true);
                bassBoost.setStrength((short) Math.min(1000, bass));
            } else if (bassBoost != null) {
                bassBoost.setEnabled(false);
            }
        } catch (Throwable ignored) {}

        try {
            int gainMb = AmazonMusicSettings.getLoudnessGainMb();
            if (gainMb > 0) {
                if (loudness == null) loudness = new LoudnessEnhancer(session);
                loudness.setEnabled(true);
                loudness.setTargetGain(gainMb);
            } else if (loudness != null) {
                loudness.setEnabled(false);
            }
        } catch (Throwable ignored) {}
    }

    public static synchronized void releaseDsp() {
        try { if (equalizer != null) equalizer.release(); } catch (Throwable ignored) {}
        try { if (bassBoost != null) bassBoost.release(); } catch (Throwable ignored) {}
        try { if (loudness != null) loudness.release(); } catch (Throwable ignored) {}
        equalizer = null;
        bassBoost = null;
        loudness = null;
    }

    public static void enforceVolumeCeiling(Context context) {
        if (context == null || !AmazonMusicSettings.isActive(AmazonMusicPatchFeature.EAR_HEALTH_CEILING)) return;
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int cap = Math.max(1, Math.round(max * (AmazonMusicSettings.getVolumeCeilingPct() / 100f)));
            if (cur > cap) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
            }
        } catch (Throwable ignored) {}
    }

    public static void startSleepTimer(final Context context, int minutes) {
        cancelSleepTimer();
        if (context == null || minutes <= 0) return;
        final Context appCtx = context.getApplicationContext();
        final long durationMs = minutes * 60_000L;
        sleepEndUptimeMs = SystemClock.uptimeMillis() + durationMs;
        Runnable tick = new Runnable() {
            @Override
            public void run() {
                long rem = sleepEndUptimeMs - SystemClock.uptimeMillis();
                if (rem <= 0L) {
                    sleepEndUptimeMs = 0L;
                    dispatchMediaPause(appCtx);
                    return;
                }
                if (rem <= 15_000L) {
                    try {
                        AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                        if (am != null) {
                            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                            if (cur > 1) am.setStreamVolume(AudioManager.STREAM_MUSIC, cur - 1, 0);
                        }
                    } catch (Throwable ignored) {}
                    MAIN.postDelayed(this, 2500L);
                } else {
                    MAIN.postDelayed(this, Math.min(rem - 15_000L, 10_000L));
                }
            }
        };
        pendingSleepTick = tick;
        MAIN.postDelayed(tick, Math.min(durationMs, 10_000L));
    }

    public static void cancelSleepTimer() {
        sleepEndUptimeMs = 0L;
        Runnable r = pendingSleepTick;
        if (r != null) MAIN.removeCallbacks(r);
        pendingSleepTick = null;
    }

    public static int getRemainingSleepMinutes() {
        long rem = sleepEndUptimeMs - SystemClock.uptimeMillis();
        return rem > 0L ? (int) Math.ceil(rem / 60_000.0) : 0;
    }

    private static void dispatchMediaPause(Context context) {
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
        } catch (Throwable ignored) {}
    }
}
