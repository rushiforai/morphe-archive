/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramAudioStudio.java
// Java / Android API 26+ / 5-Band Reels EQ, Ear Health ceiling, and API 33+ safe Noisy auto-pause

package app.zaxor.extension.instagram;

import android.annotation.TargetApi;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.media.audiofx.Equalizer;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Build;
import android.view.KeyEvent;

public final class InstagramAudioStudio {

    private static volatile boolean initialized;
    private static Equalizer equalizer;
    private static LoudnessEnhancer loudness;
    private static int activePresetIdx = 0; // 0=Flat, 1=Voice/Reels, 2=Bass Boost, 3=Night Soft

    private InstagramAudioStudio() {}

    public static void init(Context ctx) {
        if (initialized || ctx == null) return;
        initialized = true;
        Context appCtx = ctx.getApplicationContext();
        if (appCtx == null) appCtx = ctx;
        registerNoisyReceiver(appCtx);
    }

    private static void registerNoisyReceiver(final Context appCtx) {
        try {
            BroadcastReceiver rx = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent != null ? intent.getAction() : null)) {
                        if (InstagramSettings.isFeatureActive(InstagramPatchFeature.NOISY_AUTO_PAUSE)) {
                            sendPauseMediaKey(appCtx);
                        }
                    }
                }
            };
            IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            if (Build.VERSION.SDK_INT >= 33) {
                Api33ReceiverHelper.registerNotExported(appCtx, rx, filter);
            } else {
                appCtx.registerReceiver(rx, filter);
            }
        } catch (Throwable ignored) {
        }
    }

    @TargetApi(33)
    private static final class Api33ReceiverHelper {
        static void registerNotExported(Context ctx, BroadcastReceiver rx, IntentFilter filter) {
            ctx.registerReceiver(rx, filter, Context.RECEIVER_NOT_EXPORTED);
        }
    }

    public static void enforceEarHealthCeiling(Context ctx) {
        if (ctx == null || !InstagramSettings.isFeatureActive(InstagramPatchFeature.EAR_HEALTH_CEILING)) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int cap = Math.max(1, (max * InstagramSettings.getEarCeilingPercent()) / 100);
            if (cur > cap) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    public static int getActivePreset() {
        return activePresetIdx;
    }

    public static void applyEqPreset(int presetIdx) {
        activePresetIdx = Math.max(0, Math.min(3, presetIdx));
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.AUDIO_CLARITY_EQ)) {
            releaseEffects();
            return;
        }
        try {
            if (equalizer == null) {
                equalizer = new Equalizer(0, 0);
            }
            short bands = equalizer.getNumberOfBands();
            short[] gains;
            switch (activePresetIdx) {
                case 1: gains = new short[]{-100, 150, 350, 300, 100}; break; // Reels Voice Clarity
                case 2: gains = new short[]{450, 250, 0, 100, 200}; break;    // Bass Punch
                case 3: gains = new short[]{-250, -100, 100, -150, -300}; break; // Night Soft
                default: gains = new short[]{0, 0, 0, 0, 0}; break;           // Flat
            }
            for (int i = 0; i < Math.min((int) bands, gains.length); i++) {
                equalizer.setBandLevel((short) i, gains[i]);
            }
            equalizer.setEnabled(activePresetIdx != 0);

            if (loudness == null) {
                loudness = new LoudnessEnhancer(0);
            }
            loudness.setTargetGain(activePresetIdx == 1 ? 350 : 0);
            loudness.setEnabled(activePresetIdx == 1);
        } catch (Throwable ignored) {
        }
    }

    public static void releaseEffects() {
        try {
            if (equalizer != null) {
                equalizer.release();
                equalizer = null;
            }
            if (loudness != null) {
                loudness.release();
                loudness = null;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void sendPauseMediaKey(Context ctx) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
        } catch (Throwable ignored) {
        }
    }
}
