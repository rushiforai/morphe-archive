/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.util.Log;

/**
 * Navigation audio stream & channel router for Google Maps' MediaAlert player.
 *
 * Modes (configured via ZaxorMapsPrefs.NAV_AUDIO_CHANNEL):
 * - 0 (AUTO_BYD): Routes spoken directions to BYD DiLink's vendor navigation stream (14)
 *   on BYD head units when available; passes through unmodified on non-BYD phones.
 * - 1 (ALARM): Routes spoken directions through Android's Alarm stream so navigation
 *   volume can be adjusted independently from music/media playback.
 * - 2 (NOTIFICATION): Routes spoken directions through Android's Notification stream.
 * - 3 (VOICE_CALL): Routes spoken directions through Android's Voice Call (HFP) stream.
 * - 4 (STOCK): Always uses Google Maps' unmodified stock stream/attributes.
 */
public final class MapsAudioRouting {
    private static final String TAG = "ZaxorAudioRouting";
    public static final int CHANNEL_AUTO_BYD = 0;
    public static final int CHANNEL_ALARM = 1;
    public static final int CHANNEL_NOTIFICATION = 2;
    public static final int CHANNEL_VOICE_CALL = 3;
    public static final int CHANNEL_STOCK = 4;
    static final int STREAM_BYD_NAVI = 14;

    private MapsAudioRouting() {}

    public static void setAudioStreamType(MediaPlayer player, int fallbackStream) {
        if (!ZaxorMapsPrefs.isMasterPaused()) {
            int mode = clampChannel(ZaxorMapsPrefs.NAV_AUDIO_CHANNEL);
            int target = resolveTargetStream(mode, isBydBuild(), probeBydStreamAvailable());
            if (target >= 0) {
                try {
                    player.setAudioStreamType(target);
                    ZaxorMapsPrefs.recordHit("audio_routing.stream");
                    return;
                } catch (RuntimeException err) {
                    Log.w(TAG, "Custom audio stream " + target + " rejected; falling back to " + fallbackStream, err);
                }
            }
        }
        // Outside try/catch to preserve Maps' original exception semantics
        player.setAudioStreamType(fallbackStream);
    }

    public static void setAudioAttributes(MediaPlayer player, AudioAttributes fallbackAttributes) {
        if (!ZaxorMapsPrefs.isMasterPaused()) {
            int mode = clampChannel(ZaxorMapsPrefs.NAV_AUDIO_CHANNEL);
            AudioAttributes custom = buildAttributesForMode(mode, isBydBuild(), probeBydStreamAvailable());
            if (custom != null) {
                try {
                    player.setAudioAttributes(custom);
                    ZaxorMapsPrefs.recordHit("audio_routing.attrs");
                    return;
                } catch (RuntimeException err) {
                    Log.w(TAG, "Custom AudioAttributes for mode " + mode + " rejected; using stock", err);
                }
            }
        }
        // Outside try/catch to preserve Maps' original exception semantics
        player.setAudioAttributes(fallbackAttributes);
    }

    public static int clampChannel(int mode) {
        if (mode < CHANNEL_AUTO_BYD || mode > CHANNEL_STOCK) return CHANNEL_AUTO_BYD;
        return mode;
    }

    /** Pure-Java stream selection logic for unit testing. Returns -1 for stock pass-through. */
    static int resolveTargetStream(int mode, boolean bydBuild, boolean bydStreamAvailable) {
        switch (mode) {
            case CHANNEL_AUTO_BYD:
                return (bydBuild && bydStreamAvailable) ? STREAM_BYD_NAVI : -1;
            case CHANNEL_ALARM:
                return AudioManager.STREAM_ALARM;
            case CHANNEL_NOTIFICATION:
                return AudioManager.STREAM_NOTIFICATION;
            case CHANNEL_VOICE_CALL:
                return AudioManager.STREAM_VOICE_CALL;
            case CHANNEL_STOCK:
            default:
                return -1;
        }
    }

    private static AudioAttributes buildAttributesForMode(int mode, boolean bydBuild, boolean bydStreamAvailable) {
        try {
            switch (mode) {
                case CHANNEL_AUTO_BYD:
                    if (bydBuild && bydStreamAvailable) {
                        return new AudioAttributes.Builder()
                                .setLegacyStreamType(STREAM_BYD_NAVI)
                                .build();
                    }
                    return null;
                case CHANNEL_ALARM:
                    return new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build();
                case CHANNEL_NOTIFICATION:
                    return new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build();
                case CHANNEL_VOICE_CALL:
                    return new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build();
                case CHANNEL_STOCK:
                default:
                    return null;
            }
        } catch (RuntimeException err) {
            Log.w(TAG, "Failed to build AudioAttributes for mode=" + mode, err);
            return null;
        }
    }

    private static boolean probeBydStreamAvailable() {
        try {
            Context ctx = ZaxorMapsPrefs.getAppContext();
            if (ctx == null) return false;
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            return am != null && am.getStreamMaxVolume(STREAM_BYD_NAVI) > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isBydBuild() {
        return isBydString(Build.MANUFACTURER) || isBydString(Build.BRAND);
    }

    static boolean isBydString(String value) {
        return value != null && value.regionMatches(true, 0, "BYD", 0, 3);
    }
}
