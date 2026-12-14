/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyProAudioSuite.java
// Java 8 / Android API 26+ / Clean-room Fisher-Yates Shuffle+, Vinyl Pitch & Reverb DSP,
// Custom Accent Theme Studio, and Personal LAN/HTTP Audio Streamer.

package app.zaxor.extension.spotify;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.audiofx.PresetReverb;

import java.net.URI;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

@SuppressWarnings("unused")
public final class SpotifyProAudioSuite {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static volatile PresetReverb presetReverb = null;
    private static volatile MediaPlayer lanPlayer = null;
    private static volatile String activeLanUrl = null;

    private SpotifyProAudioSuite() {
    }

    // ---- 1. True Random Fisher-Yates Queue Shuffler ----

    public static <T> List<T> shuffleFisherYates(List<T> input) {
        return shuffleFisherYates(input, SECURE_RANDOM);
    }

    public static <T> List<T> shuffleFisherYates(List<T> input, Random rng) {
        if (input == null || input.isEmpty()) return Collections.emptyList();
        List<T> out = new ArrayList<>(input);
        Random r = rng != null ? rng : SECURE_RANDOM;
        for (int i = out.size() - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            T tmp = out.get(i);
            out.set(i, out.get(j));
            out.set(j, tmp);
        }
        return out;
    }

    // ---- 2. Vinyl Pitch, Nightcore & Slowed+Reverb DSP ----

    public static float resolveVinylSpeedMultiplier(String preset) {
        if (preset == null) return 1.0f;
        String p = preset.trim().toUpperCase(Locale.US);
        if ("SLOWED_REVERB".equals(p)) return 0.82f;
        if ("VAPORWAVE".equals(p)) return 0.75f;
        if ("DEEP_VINYL".equals(p)) return 0.90f;
        if ("NIGHTCORE".equals(p)) return 1.25f;
        if ("HYPER_SPEED".equals(p)) return 1.40f;
        return 1.0f;
    }

    public static short resolveReverbPresetCode(String preset) {
        if (preset == null) return PresetReverb.PRESET_NONE;
        String p = preset.trim().toUpperCase(Locale.US);
        if ("SLOWED_REVERB".equals(p)) return PresetReverb.PRESET_LARGEHALL;
        if ("VAPORWAVE".equals(p)) return PresetReverb.PRESET_PLATE;
        if ("DEEP_VINYL".equals(p)) return PresetReverb.PRESET_MEDIUMROOM;
        if ("NIGHTCORE".equals(p)) return PresetReverb.PRESET_SMALLROOM;
        return PresetReverb.PRESET_NONE;
    }

    public static void applyVinylReverbFromSettings() {
        try {
            if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.VINYL_PITCH_REVERB_DSP)) {
                releaseReverb();
                return;
            }
            String preset = SpotifySettings.getString(SpotifySettings.KEY_VINYL_PRESET, "OFF");
            short code = resolveReverbPresetCode(preset);
            if (code == PresetReverb.PRESET_NONE) {
                releaseReverb();
                return;
            }
            if (presetReverb == null) {
                presetReverb = new PresetReverb(0, 0);
            }
            presetReverb.setPreset(code);
            presetReverb.setEnabled(true);
            SpotifyLogger.info("Vinyl Reverb DSP active: " + preset);
        } catch (Throwable t) {
            SpotifyLogger.warn("Vinyl Reverb DSP init skipped: " + t.getMessage());
        }
    }

    public static void releaseReverb() {
        try {
            if (presetReverb != null) {
                presetReverb.setEnabled(false);
                presetReverb.release();
                presetReverb = null;
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- 3. Custom Accent & Theme Color Studio ----

    public static int resolveAccentColor(String presetOrHex) {
        if (presetOrHex == null || presetOrHex.trim().isEmpty()) return 0xFF1DB954;
        String s = presetOrHex.trim().toUpperCase(Locale.US);
        if ("EMERALD".equals(s)) return 0xFF1DB954;
        if ("CYBER_CYAN".equals(s)) return 0xFF00E5FF;
        if ("SAKURA_ROSE".equals(s)) return 0xFFFF4D8D;
        if ("ELECTRIC_VIOLET".equals(s)) return 0xFF9B6BFF;
        if ("AMBER_GOLD".equals(s)) return 0xFFFFB300;
        if ("CRIMSON_RED".equals(s)) return 0xFFFF3B5C;
        if ("CATPPUCCIN_LAVENDER".equals(s)) return 0xFFB4BEFE;
        if (s.startsWith("#") && (s.length() == 7 || s.length() == 9)) {
            try {
                long v = Long.parseLong(s.substring(1), 16);
                return s.length() == 7 ? (int) (0xFF000000L | v) : (int) v;
            } catch (NumberFormatException ignored) {
            }
        }
        return 0xFF1DB954;
    }

    public static int getActiveAccentColor() {
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO)) {
            return 0xFF1DB954;
        }
        String custom = SpotifySettings.getString(SpotifySettings.KEY_ACCENT_CUSTOM_HEX, "");
        if (custom != null && custom.trim().startsWith("#")) {
            return resolveAccentColor(custom);
        }
        return resolveAccentColor(SpotifySettings.getString(SpotifySettings.KEY_ACCENT_PRESET, "EMERALD"));
    }

    // ---- 4. LAN & Personal Server Audio Streamer ----

    public static boolean isValidLanStreamUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return false;
        try {
            URI u = URI.create(rawUrl.trim());
            String scheme = u.getScheme();
            String host = u.getHost();
            if (scheme == null || host == null || host.isEmpty()) return false;
            return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean playLanStream(Context ctx, String url) {
        if (ctx == null || !isValidLanStreamUrl(url)) return false;
        stopLanStream();
        try {
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mp.setDataSource(url.trim());
            mp.setOnPreparedListener(MediaPlayer::start);
            mp.setOnCompletionListener(p -> stopLanStream());
            mp.setOnErrorListener((p, what, extra) -> {
                SpotifyLogger.warn("LAN stream error: what=" + what + " extra=" + extra);
                stopLanStream();
                return true;
            });
            mp.prepareAsync();
            lanPlayer = mp;
            activeLanUrl = url.trim();
            SpotifyLogger.info("LAN audio stream started");
            return true;
        } catch (Throwable t) {
            SpotifyLogger.error("LAN audio stream failed", t);
            stopLanStream();
            return false;
        }
    }

    public static void stopLanStream() {
        try {
            if (lanPlayer != null) {
                try {
                    if (lanPlayer.isPlaying()) lanPlayer.stop();
                } catch (Throwable ignored) {
                }
                lanPlayer.release();
                lanPlayer = null;
            }
            activeLanUrl = null;
        } catch (Throwable ignored) {
        }
    }

    public static boolean isLanStreamActive() {
        return lanPlayer != null && activeLanUrl != null;
    }
}
