// Based on d0nj/morphe-patches (GPL-3.0), https://github.com/d0nj/morphe-patches:
// extensions/extension/src/main/java/app/d0nj/extension/niagara/OpenMeteoWeather.java.
// Modified for Heval's Morphe Patches on 2026-12-20: own cache and store handling, falls back to Niagara's
// service on every error, unit tests.

package app.template.extension.niagara;

import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;

/**
 * The forecast "Custom weather provider" serves to Niagara's weather tile: one Open-Meteo request
 * (free, no key, no account) for the place Niagara asks about, re-encoded as the response of
 * Niagara's own weather endpoint (WeatherResponse: timestamp, provider, lat, long, lang and a
 * forecast with current, minutely, hourly and daily points in OpenWeatherMap's One Call shape).
 * Niagara parses, keeps and caches it exactly as it does its server's answer.
 *
 * Called from Niagara's weather fetch coroutine, which runs on Dispatchers.IO. Returns null on any
 * failure (and on the main thread), and the patched fetch then continues with Niagara's own request.
 */
public final class OpenMeteoWeather {

    private static final String TAG = "HevalNiagaraWeather";
    private static final String ENDPOINT = "https://api.open-meteo.com/v1/forecast";
    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int READ_TIMEOUT_MS = 10_000;
    private static final int ATTEMPTS = 2;
    // One Call answers 48 hourly points from the current hour.
    private static final int HOURLY_POINTS = 48;

    private OpenMeteoWeather() {
    }

    /**
     * The patched fetch's entry point: Open-Meteo's forecast for (lat, lon), parsed and cached by
     * Niagara's own repository (its store(String, long) and the (String) cache write, named by the
     * patch). Returns the parsed result, or null when anything fails, including a parse error should a
     * newer Niagara change its response model; the fetch then continues with Niagara's own request.
     */
    public static Object forecastStored(Object repository, float lat, float lon, String storeName, String persistName) {
        String body = forecast(lat, lon);
        if (body == null) return null;
        Object parsed = storeAndPersist(repository, body, System.currentTimeMillis(), storeName, persistName);
        if (parsed == null) Log.w(TAG, "Niagara could not store the Open-Meteo forecast; using its own request");
        return parsed;
    }

    /** store(body, now) on the repository, then the cache write; null (nothing cached) if the store fails. */
    static Object storeAndPersist(Object repository, String body, long now, String storeName, String persistName) {
        Object parsed;
        try {
            parsed = method(repository.getClass(), storeName, String.class, long.class).invoke(repository, body, now);
        } catch (Throwable t) {
            return null;
        }
        if (parsed == null) return null;
        try {
            method(repository.getClass(), persistName, String.class).invoke(repository, body);
        } catch (Throwable ignored) {
            // The parsed forecast is still shown; only the cache file is not written.
        }
        return parsed;
    }

    private static java.lang.reflect.Method method(Class<?> type, String name, Class<?>... parameters) throws NoSuchMethodException {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Method m = c.getDeclaredMethod(name, parameters);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                // Look in the superclass.
            }
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    /** Niagara's weather response for (lat, lon), or null when Open-Meteo cannot be reached or read. */
    public static String forecast(float lat, float lon) {
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                Log.w(TAG, "forecast requested on the main thread; using Niagara's own request");
                return null;
            }
            String body = request(requestUrl(lat, lon));
            if (body == null) return null;
            return encode(body, lat, lon, System.currentTimeMillis() / 1000L);
        } catch (Throwable t) {
            Log.e(TAG, "Open-Meteo forecast failed", t);
            return null;
        }
    }

    static String requestUrl(float lat, float lon) {
        return ENDPOINT
            + "?latitude=" + String.format(Locale.US, "%.4f", lat)
            + "&longitude=" + String.format(Locale.US, "%.4f", lon)
            + "&current=temperature_2m,apparent_temperature,weather_code,is_day"
            + "&hourly=temperature_2m,apparent_temperature,precipitation_probability,weather_code,is_day"
            + "&daily=temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max,weather_code"
            + "&timezone=auto&forecast_days=7";
    }

    private static String request(String url) throws Exception {
        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            try {
                int status = connection.getResponseCode();
                if (status == 200) return read(connection.getInputStream());
                Log.w(TAG, "Open-Meteo answered HTTP " + status);
                // Only an overloaded server (5xx) is worth a second try.
                if (status < 500) return null;
            } finally {
                connection.disconnect();
            }
            if (attempt < ATTEMPTS) Thread.sleep(1_000L);
        }
        return null;
    }

    private static String read(InputStream stream) throws Exception {
        try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    /** Re-encodes an Open-Meteo answer as Niagara's weather response; [now] is epoch seconds. */
    static String encode(String body, float lat, float lon, long now) throws Exception {
        JSONObject source = new JSONObject(body);
        long offset = source.optLong("utc_offset_seconds", 0L);
        JSONObject forecast = new JSONObject()
            .put("current", current(source.getJSONObject("current"), offset))
            .put("minutely", new JSONArray())
            .put("hourly", hourly(source.getJSONObject("hourly"), offset, now))
            .put("daily", daily(source.getJSONObject("daily"), offset));
        return new JSONObject()
            .put("timestamp", now)
            .put("provider", "open-meteo")
            // Niagara sends and keeps the coordinates as String.valueOf(float).
            .put("lat", String.valueOf(lat))
            .put("long", String.valueOf(lon))
            .put("lang", "en")
            .put("forecast", forecast)
            .toString();
    }

    private static JSONObject current(JSONObject current, long offset) throws Exception {
        int code = current.optInt("weather_code", 0);
        return new JSONObject()
            .put("dt", epochSeconds(current.getString("time"), offset))
            .put("temp", round(current.getDouble("temperature_2m")))
            .put("feels_like", round(current.optDouble("apparent_temperature", current.getDouble("temperature_2m"))))
            .put("weather", conditions(code, current.optInt("is_day", 1) == 1));
    }

    private static JSONArray hourly(JSONObject hourly, long offset, long now) throws Exception {
        JSONArray time = hourly.getJSONArray("time");
        JSONArray temp = hourly.getJSONArray("temperature_2m");
        JSONArray feels = hourly.optJSONArray("apparent_temperature");
        JSONArray pop = hourly.optJSONArray("precipitation_probability");
        JSONArray code = hourly.optJSONArray("weather_code");
        JSONArray isDay = hourly.optJSONArray("is_day");

        JSONArray points = new JSONArray();
        for (int i = 0; i < time.length() && points.length() < HOURLY_POINTS; i++) {
            long dt = epochSeconds(time.getString(i), offset);
            // Open-Meteo starts at local midnight; One Call starts at the current hour.
            if (dt + 3600L <= now) continue;
            double t = temp.optDouble(i, 0.0);
            points.put(new JSONObject()
                .put("dt", dt)
                .put("temp", round(t))
                .put("feels_like", round(feels == null ? t : feels.optDouble(i, t)))
                .put("pop", pop == null ? 0.0 : fraction(pop.optDouble(i, 0.0)))
                .put("weather", conditions(code == null ? 0 : code.optInt(i, 0), isDay == null || isDay.optInt(i, 1) == 1)));
        }
        return points;
    }

    private static JSONArray daily(JSONObject daily, long offset) throws Exception {
        JSONArray time = daily.getJSONArray("time");
        JSONArray max = daily.getJSONArray("temperature_2m_max");
        JSONArray min = daily.getJSONArray("temperature_2m_min");
        JSONArray sunrise = daily.optJSONArray("sunrise");
        JSONArray sunset = daily.optJSONArray("sunset");
        JSONArray pop = daily.optJSONArray("precipitation_probability_max");
        JSONArray code = daily.optJSONArray("weather_code");

        JSONArray points = new JSONArray();
        for (int i = 0; i < time.length(); i++) {
            long midnight = epochSeconds(time.getString(i), offset);
            long noon = midnight + 12 * 3600L;
            double high = max.optDouble(i, 0.0);
            double low = min.optDouble(i, 0.0);
            points.put(new JSONObject()
                .put("dt", noon)
                .put("sunrise", sunrise == null ? midnight + 6 * 3600L : epochSeconds(sunrise.optString(i, ""), offset, midnight + 6 * 3600L))
                .put("sunset", sunset == null ? midnight + 18 * 3600L : epochSeconds(sunset.optString(i, ""), offset, midnight + 18 * 3600L))
                .put("temp", new JSONObject()
                    .put("day", round((high + low) / 2.0))
                    .put("min", round(low))
                    .put("max", round(high))
                    .put("night", round(low))
                    .put("eve", round(high))
                    .put("morn", round(low)))
                .put("pop", pop == null ? 0.0 : fraction(pop.optDouble(i, 0.0)))
                .put("weather", conditions(code == null ? 0 : code.optInt(i, 0), true)));
        }
        return points;
    }

    private static JSONArray conditions(int wmo, boolean day) throws Exception {
        int id = openWeatherId(wmo);
        return new JSONArray().put(new JSONObject()
            .put("id", id)
            .put("description", description(wmo))
            .put("icon", openWeatherIcon(id) + (day ? "d" : "n")));
    }

    /** OpenWeatherMap condition id for a WMO weather code (Open-Meteo's weather_code). */
    static int openWeatherId(int wmo) {
        switch (wmo) {
            case 0: return 800;
            case 1: return 801;
            case 2: return 802;
            case 3: return 804;
            case 45: case 48: return 741;
            case 51: return 300;
            case 53: return 301;
            case 55: return 302;
            case 56: case 57: return 511;
            case 61: return 500;
            case 63: return 501;
            case 65: return 502;
            case 66: case 67: return 511;
            case 71: return 600;
            case 73: return 601;
            case 75: return 602;
            case 77: return 600;
            case 80: return 520;
            case 81: return 521;
            case 82: return 522;
            case 85: return 620;
            case 86: return 622;
            case 95: return 211;
            case 96: return 201;
            case 99: return 202;
            default: return 800;
        }
    }

    /** OpenWeatherMap icon number (without the d/n suffix) for a condition id. */
    static String openWeatherIcon(int id) {
        if (id >= 200 && id < 300) return "11";
        if (id >= 300 && id < 400) return "09";
        if (id == 511) return "13";
        if (id >= 500 && id < 505) return "10";
        if (id >= 520 && id < 600) return "09";
        if (id >= 600 && id < 700) return "13";
        if (id >= 700 && id < 800) return "50";
        if (id == 800) return "01";
        if (id == 801) return "02";
        if (id == 802) return "03";
        return "04";
    }

    private static String description(int wmo) {
        switch (wmo) {
            case 0: return "clear sky";
            case 1: return "mainly clear";
            case 2: return "partly cloudy";
            case 3: return "overcast";
            case 45: case 48: return "fog";
            case 51: case 53: case 55: return "drizzle";
            case 56: case 57: return "freezing drizzle";
            case 61: case 80: return "light rain";
            case 63: case 81: return "rain";
            case 65: case 82: return "heavy rain";
            case 66: case 67: return "freezing rain";
            case 71: case 77: return "light snow";
            case 73: return "snow";
            case 75: return "heavy snow";
            case 85: case 86: return "snow showers";
            case 95: return "thunderstorm";
            case 96: case 99: return "thunderstorm with hail";
            default: return "clear sky";
        }
    }

    private static double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private static double fraction(double percent) {
        return Math.round(Math.max(0.0, Math.min(100.0, percent))) / 100.0;
    }

    /** Epoch seconds of an Open-Meteo local time ("2026-12-20T14:00" or "2026-12-20"). */
    static long epochSeconds(String local, long offset) {
        return epochSeconds(local, offset, System.currentTimeMillis() / 1000L);
    }

    private static long epochSeconds(String local, long offset, long fallback) {
        if (local == null || local.isEmpty()) return fallback;
        try {
            if (local.length() == 10) return LocalDate.parse(local).atStartOfDay().toEpochSecond(ZoneOffset.UTC) - offset;
            return LocalDateTime.parse(local).toEpochSecond(ZoneOffset.UTC) - offset;
        } catch (RuntimeException e) {
            return fallback;
        }
    }
}
