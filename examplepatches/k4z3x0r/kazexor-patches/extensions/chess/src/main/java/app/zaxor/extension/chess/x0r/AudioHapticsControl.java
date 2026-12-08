package app.zaxor.extension.chess.x0r;

import android.content.SharedPreferences;
import android.media.SoundPool;

import app.zaxor.extension.chess.Features;

/**
 * Independent software move-sound volume scaler (0%–100% Quiet Study Mode) and
 * Move Haptics kill-switch without altering Android system media or vibration settings.
 */
public final class AudioHapticsControl {
    public static final String PREF_SOUND_VOLUME = "x0r_sound_volume_pct";

    private AudioHapticsControl() {}

    public static boolean audioControlEnabled() {
        return Features.audioControlPatched() && Features.isEnabled(Features.AUDIO_CONTROL);
    }

    public static int soundVolumePercent() {
        SharedPreferences p = Features.preferences();
        return clamp(p == null ? 100 : p.getInt(PREF_SOUND_VOLUME, 100), 0, 100);
    }

    public static void setSoundVolumePercent(int pct) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_SOUND_VOLUME, clamp(pct, 0, 100)).apply();
    }

    /** Direct 1-for-1 drop-in wrapper for SoundPool.play(...) — zero register clobbering. */
    public static int play(SoundPool pool, int soundId, float leftVolume, float rightVolume, int priority, int loop, float rate) {
        if (pool == null) return 0;
        float lv = scaleVolume(leftVolume);
        float rv = scaleVolume(rightVolume);
        if (lv <= 0f && rv <= 0f) return 0;
        int customStream = SoundPacks.tryPlay(soundId, lv, rv);
        if (customStream != 0) return customStream;
        return pool.play(soundId, lv, rv, priority, loop, rate);
    }

    /** Called right before SoundPool.play(...) to scale left/right channel gain cleanly. */
    public static float scaleVolume(float originalVolume) {
        if (!audioControlEnabled()) return originalVolume;
        return scaleVolumeWithPercent(originalVolume, soundVolumePercent());
    }

    public static float scaleVolumeWithPercent(float originalVolume, int percent) {
        float clamped = Math.max(0f, Math.min(1f, originalVolume));
        float factor = clamp(percent, 0, 100) / 100f;
        return clamped * factor;
    }

    /** Called at the start of HapticsPlayer.d(s0) — true skips vibration completely. */
    public static boolean isHapticsDisabled() {
        return Features.hapticControlPatched() && Features.isEnabled(Features.HAPTIC_CONTROL);
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
