package io.github.jordanwoodson.extension.shared.twitch;

import android.content.Context;
import android.content.SharedPreferences;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Default playback speed and Remember playback speed, for past broadcasts.
 *
 * Each theatre has a configuration (quality, speed, captions) that starts at 1x, and goes back to 1x when the
 * player changes to audio or chat only. The video player follows the speed in it, and the player's options show it
 * and write a picked speed to it. Lurk changes the 1x in those two places, so everything else is as if the speed
 * had been picked. Nothing reads the speed in a live stream's configuration.
 */
@SuppressWarnings("unused")
public final class TwitchSpeed {
    static final String REMEMBER = "remember_speed";
    static final String DEFAULT = "default_speed";
    private static final float NORMAL = 1f;

    /** Lurk's own state for Twitch (not user choices, which are in the settings file). */
    private static final String STATE = "lurk_twitch";
    private static final String SPEED = "speed";

    /** The speed Lurk or Twitch last put in a configuration, until a player follows it. Main thread. */
    private static Float expected;

    private TwitchSpeed() {
    }

    /** Injection point: the speed a configuration starts at or goes back to, 1x in Twitch. */
    public static float startSpeed() {
        float speed = NORMAL;
        try {
            speed = remembered();
            if (speed == 0 && Settings.isRegistered(DEFAULT)) speed = valid(Settings.getInt(DEFAULT) / 100f);
            if (speed == 0) speed = NORMAL;
        } catch (RuntimeException e) {
            Logger.d("speed: " + e);
            speed = NORMAL;
        }
        expected = speed;
        return speed;
    }

    /**
     * Injection point: the video player following a changed speed in its configuration. It is one the viewer picked,
     * unless it is the one startSpeed put there.
     */
    public static void onSpeed(Float speed) {
        try {
            boolean picked = expected == null || !expected.equals(speed);
            expected = null;
            if (Logger.debug()) Logger.d("speed: " + speed + (picked ? ", picked" : ", from the start"));
            if (!picked || speed == null || !remembers() || valid(speed) == 0) return;
            SharedPreferences state = state();
            if (state != null) state.edit().putString(SPEED, speed.toString()).apply();
        } catch (RuntimeException e) {
            Logger.d("speed: " + e);
        }
    }

    /** The speed last picked while Remember playback speed was on, 0 without one. */
    private static float remembered() {
        if (!remembers()) return 0;
        try {
            SharedPreferences state = state();
            String kept = state == null ? null : state.getString(SPEED, null);
            return kept == null ? 0 : valid(Float.parseFloat(kept));
        } catch (RuntimeException e) {
            // Storage that can't be read, or a value that isn't a speed: none remembered.
            return 0;
        }
    }

    /** A speed the player's list can have, 0 for anything else. */
    private static float valid(float speed) {
        return speed >= 0.25f && speed <= 2f ? speed : 0;
    }

    private static boolean remembers() {
        return Settings.isRegistered(REMEMBER) && Settings.isEnabled(REMEMBER);
    }

    private static SharedPreferences state() {
        Context context = Settings.appContext();
        return context == null ? null : context.getSharedPreferences(STATE, Context.MODE_PRIVATE);
    }
}
