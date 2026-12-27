package io.github.wunderwungiel.patches.niagara.runtime;

import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/**
 * Requests the forecast for Niagara's weather tile from Open-Meteo, which needs no account or key.
 *
 * Based on OpenMeteoWeather.java from https://github.com/heval99/Heval-Morphe-Patches (GPL-3.0, commit df4d1e3).
 * Changed for this project on 2026-12-24: sends rounded coordinates and leaves parsing and caching to Niagara.
 */
public final class OpenMeteo {
    private static final String TAG = "NiagaraOpenMeteo";

    private OpenMeteo() {
    }

    /** Returns the forecast in the format of Niagara's server, or null to let Niagara send its own request. */
    @Nullable
    public static String forecast(float latitude, float longitude, String language) {
        if (Looper.myLooper() == Looper.getMainLooper()) return null;
        try {
            String body = request(latitude, longitude);
            return ForecastConverter.convert(body, latitude, longitude, language, Locale.getDefault().toLanguageTag(),
                System.currentTimeMillis() / 1000);
        } catch (Exception e) {
            // The message could contain the location.
            Log.w(TAG, "No Open-Meteo forecast: " + e.getClass().getSimpleName());
            return null;
        }
    }

    private static String request(float latitude, float longitude) throws IOException, InterruptedException {
        // Two decimals are about 1 km, which is finer than most weather models.
        String url = String.format(Locale.ROOT, "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f"
            + "&current=temperature_2m,apparent_temperature,weather_code,is_day"
            + "&hourly=temperature_2m,apparent_temperature,precipitation_probability,weather_code,is_day"
            + "&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max,weather_code"
            + "&timeformat=unixtime&timezone=auto&forecast_days=7", latitude, longitude);
        String body = read(url);
        if (body == null) {
            Thread.sleep(1_000);
            body = read(url);
        }
        if (body == null) throw new IOException("Server error");
        return body;
    }

    /** Returns null on a server error, which is worth a second try. */
    @Nullable
    private static String read(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(5_000);
            connection.setReadTimeout(10_000);
            int status = connection.getResponseCode();
            if (status >= 500) return null;
            if (status != 200) throw new IOException("Unexpected response");
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int count; (count = in.read(buffer)) != -1; ) out.write(buffer, 0, count);
                return out.toString("UTF-8");
            }
        } finally {
            connection.disconnect();
        }
    }
}
