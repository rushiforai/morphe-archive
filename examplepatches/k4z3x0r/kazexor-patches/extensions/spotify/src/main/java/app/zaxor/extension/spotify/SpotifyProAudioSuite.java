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

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.audiofx.PresetReverb;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.net.URI;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class SpotifyProAudioSuite {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Handler UI_HANDLER = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> ACCENT_LAYOUT_LISTENERS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> TINTED_IMAGE_VIEWS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> TINTED_TEXT_VIEWS = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> TINTED_BG_VIEWS = new WeakHashMap<>();
    private static final long ACCENT_THROTTLE_MS = 350L;
    private static volatile long lastAccentSweepMs = 0L;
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

    private static volatile int cachedActiveAccent = 0xFF1DB954;
    private static volatile boolean accentRemapEnabled = false;

    public static void refreshAccentCache() {
        boolean active = SpotifySettings.isFeatureActive(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO);
        int color = active ? getActiveAccentColor() : 0xFF1DB954;
        cachedActiveAccent = color;
        accentRemapEnabled = active && color != 0xFF1DB954;
    }

    /**
     * Ultra-fast (~1ns fast-path) color remapper invoked from hooked Paint.setColor,
     * BlendModeColorFilter, PorterDuffColorFilter, Drawable.setTint, Resources.getColor,
     * and Context.getColor call sites — recoloring BOTH Jetpack Compose and XML Spotify UI live.
     */
    public static int remapSpotifyAccentColor(int color) {
        if (!accentRemapEnabled) return color;
        int target = cachedActiveAccent;
        if (target == 0xFF1DB954 || !isSpotifyGreen(color)) return color;
        return (color & 0xFF000000) | (target & 0x00FFFFFF);
    }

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
        String preset = SpotifySettings.getString(SpotifySettings.KEY_ACCENT_PRESET, "EMERALD");
        if ("MATERIAL_YOU".equalsIgnoreCase(preset)) {
            return resolveMaterialYouAccentColor(SpotifySettings.getAppContext());
        }
        return resolveAccentColor(preset);
    }

    public static int resolveMaterialYouAccentColor(Context ctx) {
        if (ctx != null && Build.VERSION.SDK_INT >= 31) {
            return Api31MaterialYouHelper.getSystemAccent1(ctx);
        }
        return 0xFF1DB954;
    }

    /** True if {@code color} belongs to Spotify's signature green accent palette (#1DB954, #1ED760, #169C46, etc.). */
    public static boolean isSpotifyGreen(int color) {
        int a = (color >>> 24) & 0xFF;
        if (a < 64) return false;
        int r = (color >>> 16) & 0xFF;
        int g = (color >>> 8) & 0xFF;
        int b = color & 0xFF;
        return g >= 120 && (g - r) >= 45 && (g - b) >= 35 && r <= 115 && b <= 155;
    }

    public static void applyAccentThemeToActivity(Activity activity) {
        refreshAccentCache();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof SpotifySettingsActivity) return;
        if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO)) return;
        final int accent = getActiveAccentColor();
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            int surfaceTint = (accent == 0xFF1DB954)
                    ? 0xFF000000
                    : Color.argb(
                            255,
                            (Color.red(accent) * 26) / 255,
                            (Color.green(accent) * 26) / 255,
                            (Color.blue(accent) * 26) / 255);
            w.setNavigationBarColor(surfaceTint);
            final View decor = w.getDecorView();
            if (decor instanceof ViewGroup) {
                final ColorStateList tint = ColorStateList.valueOf(accent);
                applyAccentToViewTree((ViewGroup) decor, accent, tint, 0);
                final WeakReference<Activity> actRef = new WeakReference<>(activity);
                Runnable delayedSweep = () -> {
                    Activity a = actRef.get();
                    if (a == null || a.isFinishing() || a.isDestroyed()) return;
                    if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO)) return;
                    Window win = a.getWindow();
                    if (win == null) return;
                    View d = win.getDecorView();
                    if (d instanceof ViewGroup) {
                        int cur = getActiveAccentColor();
                        applyAccentToViewTree((ViewGroup) d, cur, ColorStateList.valueOf(cur), 0);
                    }
                };
                UI_HANDLER.postDelayed(delayedSweep, 250L);
                UI_HANDLER.postDelayed(delayedSweep, 800L);
                attachAccentLayoutWatcher(activity, decor);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attachAccentLayoutWatcher(Activity activity, View decor) {
        synchronized (ACCENT_LAYOUT_LISTENERS) {
            if (ACCENT_LAYOUT_LISTENERS.containsKey(activity)) return;
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                long now = SystemClock.uptimeMillis();
                if (now - lastAccentSweepMs < ACCENT_THROTTLE_MS) return;
                Activity a = actRef.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) return;
                if (!SpotifySettings.isFeatureActive(SpotifyPatchFeature.CUSTOM_ACCENT_THEME_STUDIO)) return;
                int cur = getActiveAccentColor();
                if (cur == 0xFF1DB954 && TINTED_IMAGE_VIEWS.isEmpty() && TINTED_TEXT_VIEWS.isEmpty() && TINTED_BG_VIEWS.isEmpty()) {
                    return;
                }
                Window win = a.getWindow();
                if (win == null) return;
                View d = win.getDecorView();
                if (d instanceof ViewGroup) {
                    lastAccentSweepMs = now;
                    applyAccentToViewTree((ViewGroup) d, cur, ColorStateList.valueOf(cur), 0);
                }
            };
            try {
                ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnGlobalLayoutListener(listener);
                    ACCENT_LAYOUT_LISTENERS.put(activity, listener);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void applyAccentToViewTree(ViewGroup root, int accent, ColorStateList tint, int depth) {
        if (root == null || depth > 22) return;
        Object tag = root.getTag();
        if (tag instanceof String && ((String) tag).startsWith("aurora_")) return;
        int count = Math.min(root.getChildCount(), 80);
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            Object cTag = child.getTag();
            if (cTag instanceof String && ((String) cTag).startsWith("aurora_")) continue;

            if (child instanceof ProgressBar) {
                ProgressBar pb = (ProgressBar) child;
                pb.setProgressTintList(tint);
                pb.setIndeterminateTintList(tint);
                if (child instanceof SeekBar) {
                    ((SeekBar) child).setThumbTintList(tint);
                }
            } else if (child instanceof CompoundButton) {
                ((CompoundButton) child).setButtonTintList(tint);
            } else if (child instanceof ImageView) {
                ImageView iv = (ImageView) child;
                ColorStateList imgTint = iv.getImageTintList();
                boolean wasTinted = Boolean.TRUE.equals(TINTED_IMAGE_VIEWS.get(iv));
                if (wasTinted || (imgTint != null && isSpotifyGreen(imgTint.getDefaultColor()))) {
                    iv.setImageTintList(tint);
                    TINTED_IMAGE_VIEWS.put(iv, Boolean.TRUE);
                }
            } else if (child instanceof TextView) {
                TextView tv = (TextView) child;
                boolean wasTinted = Boolean.TRUE.equals(TINTED_TEXT_VIEWS.get(tv));
                if (wasTinted || isSpotifyGreen(tv.getCurrentTextColor())) {
                    tv.setTextColor(accent);
                    TINTED_TEXT_VIEWS.put(tv, Boolean.TRUE);
                }
            }

            // Background tint / solid Spotify-green pills & FABs (e.g. Play button, active chips)
            ColorStateList bgTint = child.getBackgroundTintList();
            boolean bgWasTinted = Boolean.TRUE.equals(TINTED_BG_VIEWS.get(child));
            if (bgWasTinted || (bgTint != null && isSpotifyGreen(bgTint.getDefaultColor()))) {
                child.setBackgroundTintList(tint);
                TINTED_BG_VIEWS.put(child, Boolean.TRUE);
            } else {
                Drawable bg = child.getBackground();
                if (bg instanceof ColorDrawable && isSpotifyGreen(((ColorDrawable) bg).getColor())) {
                    child.setBackgroundTintList(tint);
                    TINTED_BG_VIEWS.put(child, Boolean.TRUE);
                }
            }

            if (child instanceof ViewGroup) {
                applyAccentToViewTree((ViewGroup) child, accent, tint, depth + 1);
            }
        }
    }

    private static final class Api31MaterialYouHelper {
        private Api31MaterialYouHelper() {
        }

        static int getSystemAccent1(Context ctx) {
            try {
                return ctx.getColor(android.R.color.system_accent1_300);
            } catch (Throwable ignored) {
                try {
                    return ctx.getColor(android.R.color.system_accent1_500);
                } catch (Throwable ignored2) {
                    return 0xFF1DB954;
                }
            }
        }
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
