package io.github.wunderwungiel.patches.niagara.runtime;

import android.content.Context;
import android.content.Intent;

/**
 * Points the long press on the hourly forecast at Breezy Weather.
 *
 * Based on OpenBreezyWeatherPatch.kt from https://github.com/heval99/Heval-Morphe-Patches (GPL-3.0, commit df4d1e3).
 * Changed for this project on 2026-12-24: keeps OpenWeather if Breezy Weather is not installed.
 */
public final class WeatherApp {
    private WeatherApp() {
    }

    /** Leaves Niagara's OpenWeather intent alone if Breezy Weather is not installed. */
    public static void preferBreezy(Intent intent, Context context) {
        Intent breezy = context.getPackageManager().getLaunchIntentForPackage("org.breezyweather");
        if (breezy != null) intent.setComponent(breezy.getComponent());
    }
}
