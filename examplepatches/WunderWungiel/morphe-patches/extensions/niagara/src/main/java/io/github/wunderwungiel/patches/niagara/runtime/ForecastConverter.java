package io.github.wunderwungiel.patches.niagara.runtime;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Converts an Open-Meteo forecast into the response of Niagara's own weather server.
 *
 * Based on OpenMeteoWeather.java from https://github.com/heval99/Heval-Morphe-Patches (GPL-3.0, commit df4d1e3).
 * Changed for this project on 2026-12-24: split from the request, reads Unix timestamps, keeps Niagara's
 * language and skips points without a temperature.
 */
final class ForecastConverter {
    private static final int HOURLY_POINTS = 48;
    private static final long HOUR = 3600;

    private ForecastConverter() {
    }

    /**
     * Throws if the forecast lacks data that Niagara needs. {@code now} is in epoch seconds.
     *
     * Niagara only knows OpenWeather's language codes and falls back to English for a Czech or Korean phone,
     * for example, so the texts follow {@code phoneLanguage} first.
     */
    static String convert(String body, float latitude, float longitude, String language, String phoneLanguage, long now)
        throws JSONException {
        JSONObject source = new JSONObject(body);
        ConditionTexts texts = new ConditionTexts(phoneLanguage, language);
        JSONObject forecast = new JSONObject()
            .put("current", current(source.getJSONObject("current"), texts))
            .put("minutely", new JSONArray())
            .put("hourly", hourly(source.getJSONObject("hourly"), now, texts))
            .put("daily", daily(source.getJSONObject("daily"), texts));
        return new JSONObject()
            .put("timestamp", now)
            .put("provider", "open-meteo")
            .put("lat", String.valueOf(latitude))
            .put("long", String.valueOf(longitude))
            .put("lang", language)
            .put("forecast", forecast)
            .toString();
    }

    private static JSONObject current(JSONObject current, ConditionTexts texts) throws JSONException {
        double temperature = current.getDouble("temperature_2m");
        return new JSONObject()
            .put("dt", current.getLong("time"))
            .put("temp", temperature)
            .put("feels_like", current.optDouble("apparent_temperature", temperature))
            .put("weather", conditions(current.getInt("weather_code"), current.optInt("is_day", 1) == 1, texts));
    }

    private static JSONArray hourly(JSONObject hourly, long now, ConditionTexts texts) throws JSONException {
        JSONArray times = hourly.getJSONArray("time");
        JSONArray temperatures = hourly.getJSONArray("temperature_2m");
        JSONArray feelsLike = hourly.getJSONArray("apparent_temperature");
        JSONArray rain = hourly.getJSONArray("precipitation_probability");
        JSONArray codes = hourly.getJSONArray("weather_code");
        JSONArray isDay = hourly.getJSONArray("is_day");
        JSONArray points = new JSONArray();
        for (int i = 0; i < times.length() && points.length() < HOURLY_POINTS; i++) {
            long time = times.getLong(i);
            // Open-Meteo starts at midnight, Niagara's server at the current hour.
            if (time + HOUR <= now || temperatures.isNull(i) || codes.isNull(i)) continue;
            double temperature = temperatures.getDouble(i);
            points.put(new JSONObject()
                .put("dt", time)
                .put("temp", temperature)
                .put("feels_like", feelsLike.optDouble(i, temperature))
                .put("pop", rain.optDouble(i, 0) / 100)
                .put("weather", conditions(codes.getInt(i), isDay.optInt(i, 1) == 1, texts)));
        }
        return requirePoints(points);
    }

    private static JSONArray daily(JSONObject daily, ConditionTexts texts) throws JSONException {
        JSONArray times = daily.getJSONArray("time");
        JSONArray highs = daily.getJSONArray("temperature_2m_max");
        JSONArray lows = daily.getJSONArray("temperature_2m_min");
        JSONArray sunrises = daily.getJSONArray("sunrise");
        JSONArray sunsets = daily.getJSONArray("sunset");
        JSONArray rain = daily.getJSONArray("precipitation_probability_max");
        JSONArray codes = daily.getJSONArray("weather_code");
        JSONArray points = new JSONArray();
        for (int i = 0; i < times.length(); i++) {
            if (highs.isNull(i) || lows.isNull(i) || codes.isNull(i)) continue;
            long midnight = times.getLong(i);
            double high = highs.getDouble(i);
            double low = lows.getDouble(i);
            long sunrise = sunrises.optLong(i, 0);
            long sunset = sunsets.optLong(i, 0);
            // Without a sunrise or sunset, Open-Meteo answers with midnight. Niagara shows no entry for 0.
            if (sunrise == midnight && (sunset == sunrise || sunset - sunrise >= 23 * HOUR)) sunrise = sunset = 0;
            points.put(new JSONObject()
                .put("dt", midnight + 12 * HOUR)
                .put("sunrise", sunrise)
                .put("sunset", sunset)
                // Open-Meteo has no temperatures per part of the day.
                .put("temp", new JSONObject()
                    .put("day", (high + low) / 2)
                    .put("min", low)
                    .put("max", high)
                    .put("night", low)
                    .put("eve", high)
                    .put("morn", low))
                .put("pop", rain.optDouble(i, 0) / 100)
                .put("weather", conditions(codes.getInt(i), true, texts)));
        }
        return requirePoints(points);
    }

    private static JSONArray requirePoints(JSONArray points) throws JSONException {
        if (points.length() == 0) throw new JSONException("The forecast has no usable points");
        return points;
    }

    /** Maps a WMO weather code to OpenWeather's condition id and icon, which Niagara uses, and adds the text. */
    private static JSONArray conditions(int code, boolean day, ConditionTexts texts) throws JSONException {
        switch (code) {
            case 0: return condition(800, texts.get(code), "01", day);
            case 1: return condition(801, texts.get(code), "02", day);
            case 2: return condition(802, texts.get(code), "03", day);
            case 3: return condition(804, texts.get(code), "04", day);
            case 45: case 48: return condition(741, texts.get(code), "50", day);
            case 51: return condition(300, texts.get(code), "09", day);
            case 53: return condition(301, texts.get(code), "09", day);
            case 55: return condition(302, texts.get(code), "09", day);
            case 56: case 57: return condition(511, texts.get(code), "13", day);
            case 61: return condition(500, texts.get(code), "10", day);
            case 63: return condition(501, texts.get(code), "10", day);
            case 65: return condition(502, texts.get(code), "10", day);
            case 66: case 67: return condition(511, texts.get(code), "13", day);
            case 71: case 77: return condition(600, texts.get(code), "13", day);
            case 73: return condition(601, texts.get(code), "13", day);
            case 75: return condition(602, texts.get(code), "13", day);
            case 80: return condition(520, texts.get(code), "09", day);
            case 81: return condition(521, texts.get(code), "09", day);
            case 82: return condition(522, texts.get(code), "09", day);
            case 85: return condition(620, texts.get(code), "13", day);
            case 86: return condition(622, texts.get(code), "13", day);
            case 95: return condition(211, texts.get(code), "11", day);
            case 96: return condition(201, texts.get(code), "11", day);
            case 99: return condition(202, texts.get(code), "11", day);
            default: throw new JSONException("Unknown weather code " + code);
        }
    }

    private static JSONArray condition(int id, String description, String icon, boolean day) throws JSONException {
        return new JSONArray().put(new JSONObject()
            .put("id", id)
            .put("description", description)
            .put("icon", icon + (day ? "d" : "n")));
    }
}
