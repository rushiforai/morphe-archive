package app.israel.cinema;

import android.content.Context;
import android.content.SharedPreferences;

/** The Hub's choices, saved on this device. Names and defaults follow the desktop theme. */
final class Settings {
    boolean hardHit;
    boolean bass;
    boolean camera;
    boolean grain;
    boolean ambient;
    boolean star;
    boolean spin;
    boolean intro;
    boolean graded;
    float fxIntensity;
    float hitGain;
    float cinemaTop;
    float strict;
    float starOpacity;
    float starSize;
    float spinTime;
    float tabPosition;

    private final SharedPreferences preferences;

    Settings(Context context) {
        preferences = context.getSharedPreferences("israel_cinema", Context.MODE_PRIVATE);
        read();
    }

    private void read() {
        hardHit = preferences.getBoolean("hardHit", true);
        bass = preferences.getBoolean("bass", true);
        camera = preferences.getBoolean("camera", true);
        grain = preferences.getBoolean("grain", true);
        ambient = preferences.getBoolean("ambient", true);
        star = preferences.getBoolean("star", true);
        spin = preferences.getBoolean("spin", true);
        intro = preferences.getBoolean("intro", true);
        graded = preferences.getBoolean("graded", false);
        fxIntensity = preferences.getFloat("fxIntensity", 1);
        hitGain = preferences.getFloat("hitGain", 1);
        cinemaTop = preferences.getFloat("cinemaTop", 0.08f);
        strict = preferences.getFloat("strict", 0.5f);
        starOpacity = preferences.getFloat("starOpacity", 0.5f);
        starSize = preferences.getFloat("starSize", 1);
        spinTime = preferences.getFloat("spinTime", 54);
        tabPosition = preferences.getFloat("tabPosition", 0.42f);
    }

    void save() {
        preferences.edit().putBoolean("hardHit", hardHit).putBoolean("bass", bass).putBoolean("camera", camera)
                .putBoolean("grain", grain).putBoolean("ambient", ambient).putBoolean("star", star)
                .putBoolean("spin", spin).putBoolean("intro", intro).putBoolean("graded", graded)
                .putFloat("fxIntensity", fxIntensity).putFloat("hitGain", hitGain).putFloat("cinemaTop", cinemaTop)
                .putFloat("strict", strict).putFloat("starOpacity", starOpacity).putFloat("starSize", starSize)
                .putFloat("spinTime", spinTime).putFloat("tabPosition", tabPosition).apply();
    }

    void reset() {
        preferences.edit().clear().putBoolean("welcomed", true).apply();
        read();
    }

    /** True once, the first time Spotify starts with this patch. */
    boolean firstRun() {
        if (preferences.getBoolean("welcomed", false)) return false;
        preferences.edit().putBoolean("welcomed", true).apply();
        return true;
    }
}
