package app.template.extension.weathermaster;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Encodes WeatherMaster's domain {@code Weather} object as the OpenWeatherMap One Call style
 * payload Niagara Launcher deserializes (celsius, epoch seconds).
 *
 * WeatherMaster classes are read through their public Kotlin getters because extension code
 * cannot link against the app at compile time.
 */
final class WeatherPayloadBuilder {

    private static final int MAX_HOURLY = 48;
    private static final int MAX_DAILY = 8;
    private static final long HOUR_MS = 3_600_000L;
    /** Roughly Beaufort 6 (km/h). WeatherMaster has no windy condition, Niagara has a windy icon. */
    private static final double WINDY_KMH = 40.0;

    private WeatherPayloadBuilder() {
    }

    static String build(Context context, Object weather) throws Exception {
        Object location = call(weather, "getLocation");
        Object current = call(weather, "getCurrent");
        List<?> hourlySource = (List<?>) call(weather, "getHourly");
        List<?> dailySource = (List<?>) call(weather, "getDaily");
        if (location == null || current == null || hourlySource == null || dailySource == null) {
            return null;
        }

        ZoneId zone = zoneOf((String) call(location, "getTimezone"));
        long[][] sun = sunTimes(dailySource);
        long updatedMs = longOf(call(current, "getLastUpdatedInMilli"), System.currentTimeMillis());
        long updatedSeconds = updatedMs / 1000L;

        Double currentTemp = number(call(current, "getTemperature"));
        if (currentTemp == null) {
            return null;
        }
        Double currentFeels = number(call(current, "getFeelsLike"));

        JSONObject currentJson = new JSONObject()
            .put("dt", updatedSeconds)
            .put("temp", round(currentTemp))
            .put("feels_like", round(currentFeels != null ? currentFeels : currentTemp))
            .put("weather", conditions(
                context,
                call(current, "getWeatherCondition"),
                number(call(current, "getWindSpeed")),
                isDay(updatedMs, sun, zone)));

        JSONArray hourlyJson = new JSONArray();
        List<Object> hours = new ArrayList<>();
        for (Object hour : hourlySource) {
            if (longOf(call(hour, "getTime"), 0L) >= updatedMs - HOUR_MS) {
                hours.add(hour);
            }
        }
        if (hours.isEmpty()) {
            hours.addAll(hourlySource);
        }
        for (int i = 0; i < hours.size() && i < MAX_HOURLY; i++) {
            Object hour = hours.get(i);
            long timeMs = longOf(call(hour, "getTime"), 0L);
            Double temp = number(call(hour, "getTemperature"));
            if (temp == null) {
                continue;
            }
            Double pop = number(call(hour, "getPrecipitationProbability"));
            hourlyJson.put(new JSONObject()
                .put("dt", timeMs / 1000L)
                .put("temp", round(temp))
                .put("feels_like", round(temp))
                .put("pop", pop == null ? 0.0 : round(pop / 100.0))
                .put("weather", conditions(
                    context,
                    call(hour, "getWeatherCondition"),
                    number(call(hour, "getWindSpeed")),
                    isDay(timeMs, sun, zone))));
        }

        // Niagara builds its temperature curve from the current reading plus the hourly points,
        // blending between the two points around "now", and its agenda strip lists every future
        // hourly point. To hold the current reading flat until its hour is over without adding a
        // visible point: give the hourly slot of the current hour (already in the past, so the
        // strip skips it) the current reading, and place the current reading itself at the very
        // end of that hour. Between the two the curve is flat, and the next hour's forecast
        // takes over from there.
        long boundary = 0L;
        int slotIndex = -1;
        for (int i = 0; i < hourlyJson.length(); i++) {
            long dt = hourlyJson.getJSONObject(i).getLong("dt");
            if (dt > updatedSeconds) {
                boundary = dt;
                break;
            }
            slotIndex = i;
        }
        if (boundary == 0L) {
            boundary = (updatedSeconds / 3600L + 1L) * 3600L;
        }
        if (boundary - 1L > updatedSeconds) {
            if (slotIndex >= 0) {
                hourlyJson.getJSONObject(slotIndex)
                    .put("temp", currentJson.get("temp"))
                    .put("feels_like", currentJson.get("feels_like"))
                    .put("weather", currentJson.get("weather"));
            } else {
                // No hourly slot for the current hour in the data: create one.
                List<JSONObject> points = new ArrayList<>();
                points.add(new JSONObject(currentJson.toString())
                    .put("dt", boundary - 3600L)
                    .put("pop", 0.0));
                for (int i = 0; i < hourlyJson.length(); i++) {
                    points.add(hourlyJson.getJSONObject(i));
                }
                hourlyJson = new JSONArray();
                for (JSONObject point : points) {
                    hourlyJson.put(point);
                }
            }
            currentJson.put("dt", boundary - 1L);
        }

        JSONArray dailyJson = new JSONArray();
        for (int i = 0; i < dailySource.size() && i < MAX_DAILY; i++) {
            Object day = dailySource.get(i);
            long timeMs = longOf(call(day, "getTime"), 0L);
            Double min = number(call(day, "getTemperatureMin"));
            Double max = number(call(day, "getTemperatureMax"));
            if (min == null || max == null) {
                continue;
            }
            Double pop = number(call(day, "getPrecipitationProbabilityMax"));
            long sunrise = longOf(call(day, "getSunrise"), timeMs);
            long sunset = longOf(call(day, "getSunset"), timeMs);
            dailyJson.put(new JSONObject()
                .put("dt", timeMs / 1000L)
                .put("sunrise", sunrise / 1000L)
                .put("sunset", sunset / 1000L)
                .put("temp", new JSONObject()
                    .put("day", round((max + min) / 2.0))
                    .put("min", round(min))
                    .put("max", round(max))
                    .put("night", round(min))
                    .put("eve", round(max))
                    .put("morn", round(min)))
                .put("pop", pop == null ? 0.0 : round(pop / 100.0))
                .put("weather", conditions(
                    context,
                    call(day, "getWeatherCondition"),
                    number(call(day, "getWindSpeed")),
                    true)));
        }
        if (dailyJson.length() == 0) {
            return null;
        }

        return new JSONObject()
            .put("timestamp", updatedSeconds)
            .put("provider", "weathermaster")
            .put("lat", String.valueOf(number(call(location, "getLatitude"))))
            .put("long", String.valueOf(number(call(location, "getLongitude"))))
            .put("lang", "en")
            .put("forecast", new JSONObject()
                .put("current", currentJson)
                .put("minutely", new JSONArray())
                .put("hourly", hourlyJson)
                .put("daily", dailyJson))
            .toString();
    }

    // ---- Conditions -------------------------------------------------------------------------

    private static JSONArray conditions(
        Context context, Object conditionValue, Double windKmh, boolean day
    ) throws Exception {
        String condition = conditionName(conditionValue);
        int id = owmId(condition);
        boolean calm = id == 800 || id == 801 || id == 803 || id == 804;
        if (calm && windKmh != null && windKmh >= WINDY_KMH) {
            id = 771;
        }
        return new JSONArray().put(new JSONObject()
            .put("id", id)
            .put("description", label(context, conditionValue, id))
            .put("icon", day ? "d" : "n"));
    }

    /**
     * Maps WeatherMaster conditions onto the OpenWeatherMap ids Niagara supports. Niagara throws
     * for ids outside its table, so only ids it renders an icon for are emitted:
     * 211 thunderstorm, 500/501/502 light/moderate/heavy rain, 601 snow, 611 sleet, 741 fog,
     * 771 windy, 800 clear, 801 few clouds, 803 broken clouds, 804 overcast.
     */
    static int owmId(String condition) {
        switch (condition) {
            case "CLEAR_SKY":
            case "VERY_HOT":
            case "VERY_COLD":
            case "NO_CONDITION_FOUND":
                return 800;
            case "MOSTLY_CLEAR":
                return 801;
            case "PARTLY_CLOUDY":
                return 803;
            case "OVERCAST":
                return 804;
            case "LIGHT_RAIN":
                return 500;
            case "RAIN":
                return 501;
            case "HEAVY_RAIN":
                return 502;
            case "LIGHT_SNOW":
            case "SNOW":
            case "HEAVY_SNOW":
                return 601;
            case "THUNDERSTORM":
                return 211;
            case "FOG_HAZE":
                return 741;
            case "SLEET":
            case "HAIL":
            case "MIXED_PRECIPITATION":
                return 611;
            default:
                break;
        }
        // Daily composites such as CLOUDY_THEN_RAIN or SNOW_WITH_CLEAR.
        boolean rain = condition.contains("RAIN");
        boolean snow = condition.contains("SNOW");
        if (rain && snow) {
            return 611;
        }
        if (snow) {
            return 601;
        }
        if (rain) {
            return 501;
        }
        if (condition.contains("CLOUDY")) {
            return condition.contains("CLEAR") ? 801 : 803;
        }
        return 800;
    }

    /**
     * The condition name WeatherMaster itself shows, in the app's language (its
     * WeatherCondition.toLabel). Only if that cannot be read is a generic English name used.
     */
    private static String label(Context context, Object condition, int id) {
        if (context != null && condition != null) {
            try {
                Method toLabel = Class
                    .forName("com.pranshulgg.weather_master_app.core.model.weather.WeatherConditionKt")
                    .getMethod("toLabel", condition.getClass(), Context.class);
                Object label = toLabel.invoke(null, condition, context);
                if (label instanceof String && !((String) label).isEmpty()) {
                    return (String) label;
                }
            } catch (Exception ignored) {
                // Fall through to the generic name.
            }
        }
        return description(id);
    }

    private static String description(int id) {
        switch (id) {
            case 211: return "thunderstorm";
            case 500: return "light rain";
            case 501: return "moderate rain";
            case 502: return "heavy rain";
            case 601: return "snow";
            case 611: return "sleet";
            case 741: return "fog";
            case 771: return "windy";
            case 801: return "few clouds";
            case 803: return "broken clouds";
            case 804: return "overcast clouds";
            default: return "clear sky";
        }
    }

    private static String conditionName(Object condition) {
        return condition instanceof Enum ? ((Enum<?>) condition).name() : "CLEAR_SKY";
    }

    // ---- Day / night ------------------------------------------------------------------------

    private static long[][] sunTimes(List<?> daily) {
        List<long[]> times = new ArrayList<>();
        for (Object day : daily) {
            Object rise = call(day, "getSunrise");
            Object set = call(day, "getSunset");
            if (rise instanceof Number && set instanceof Number) {
                times.add(new long[] { ((Number) rise).longValue(), ((Number) set).longValue() });
            }
        }
        return times.toArray(new long[0][]);
    }

    private static boolean isDay(long timeMs, long[][] sun, ZoneId zone) {
        for (long[] window : sun) {
            if (timeMs >= window[0] && timeMs <= window[1]) {
                return true;
            }
        }
        if (sun.length > 0
            && timeMs >= sun[0][0] - 24 * HOUR_MS
            && timeMs <= sun[sun.length - 1][1] + 24 * HOUR_MS) {
            return false;
        }
        int hour = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(timeMs), zone).getHour();
        return hour >= 6 && hour < 18;
    }

    private static ZoneId zoneOf(String id) {
        try {
            return id == null ? ZoneId.systemDefault() : ZoneId.of(id);
        } catch (Exception e) {
            return ZoneId.systemDefault();
        }
    }

    // ---- Reflection and number helpers --------------------------------------------------------

    private static Object call(Object target, String getter) {
        if (target == null) {
            return null;
        }
        try {
            Method method = target.getClass().getMethod(getter);
            return method.invoke(target);
        } catch (Exception e) {
            return null;
        }
    }

    private static Double number(Object value) {
        return value instanceof Number ? ((Number) value).doubleValue() : null;
    }

    private static long longOf(Object value, long fallback) {
        return value instanceof Number ? ((Number) value).longValue() : fallback;
    }

    private static double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
