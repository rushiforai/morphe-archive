package app.template.extension.niagara;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

public class OpenMeteoWeatherTest {

    // Copenhagen in winter: UTC+1. Local 2026-12-20T00:00 is 2026-12-19T23:00Z = 1797721200.
    private static final long MIDNIGHT = 1797721200L;
    private static final long OFFSET = 3600L;

    private static String sample() {
        StringBuilder time = new StringBuilder();
        StringBuilder temp = new StringBuilder();
        StringBuilder pop = new StringBuilder();
        StringBuilder code = new StringBuilder();
        StringBuilder day = new StringBuilder();
        for (int h = 0; h < 72; h++) {
            String sep = h == 0 ? "" : ",";
            int dayOfMonth = 20 + h / 24;
            time.append(sep).append(String.format("\"2026-12-%02dT%02d:00\"", dayOfMonth, h % 24));
            temp.append(sep).append(h % 24 - 2.04);
            pop.append(sep).append(h % 24 == 12 ? 55 : 0);
            code.append(sep).append(h % 24 == 12 ? 63 : 3);
            day.append(sep).append(h % 24 >= 8 && h % 24 < 16 ? 1 : 0);
        }
        return "{\"latitude\":55.68,\"longitude\":12.57,\"utc_offset_seconds\":3600,"
            + "\"current\":{\"time\":\"2026-12-20T10:15\",\"temperature_2m\":4.26,\"apparent_temperature\":1.04,\"weather_code\":61,\"is_day\":1},"
            + "\"hourly\":{\"time\":[" + time + "],\"temperature_2m\":[" + temp + "],\"apparent_temperature\":[" + temp
            + "],\"precipitation_probability\":[" + pop + "],\"weather_code\":[" + code + "],\"is_day\":[" + day + "]},"
            + "\"daily\":{\"time\":[\"2026-12-20\",\"2026-12-21\"],\"temperature_2m_max\":[5.5,6.0],\"temperature_2m_min\":[-1.5,0.0],"
            + "\"sunrise\":[\"2026-12-20T08:37\",\"2026-12-21T08:38\"],\"sunset\":[\"2026-12-20T15:38\",\"2026-12-21T15:39\"],"
            + "\"precipitation_probability_max\":[55,null],\"weather_code\":[63,95]}}";
    }

    @Test
    public void encodesNiagaraWeatherResponse() throws Exception {
        long now = MIDNIGHT + 10 * 3600L + 15 * 60L; // 10:15 local
        JSONObject root = new JSONObject(OpenMeteoWeather.encode(sample(), 55.6761f, 12.5683f, now));

        // WeatherResponse: timestamp (long), provider, lat, long, lang (strings), forecast.
        assertEquals(now, root.getLong("timestamp"));
        assertEquals("open-meteo", root.getString("provider"));
        assertEquals(String.valueOf(55.6761f), root.getString("lat"));
        assertEquals(String.valueOf(12.5683f), root.getString("long"));
        assertEquals("en", root.getString("lang"));
        JSONObject forecast = root.getJSONObject("forecast");
        assertEquals(0, forecast.getJSONArray("minutely").length());

        // Current: dt in epoch seconds from local time minus the UTC offset, rounded temperatures, rain.
        JSONObject current = forecast.getJSONObject("current");
        assertEquals(MIDNIGHT + 10 * 3600L + 15 * 60L, current.getLong("dt"));
        assertEquals(4.3, current.getDouble("temp"), 1e-9);
        assertEquals(1.0, current.getDouble("feels_like"), 1e-9);
        JSONObject condition = current.getJSONArray("weather").getJSONObject(0);
        assertEquals(500, condition.getInt("id"));
        assertEquals("10d", condition.getString("icon"));
        assertEquals("light rain", condition.getString("description"));

        // Hourly: starts at the current hour (10:00 local), 48 points, pop as a fraction.
        JSONArray hourly = forecast.getJSONArray("hourly");
        assertEquals(48, hourly.length());
        assertEquals(MIDNIGHT + 10 * 3600L, hourly.getJSONObject(0).getLong("dt"));
        JSONObject noon = hourly.getJSONObject(2);
        assertEquals(MIDNIGHT + 12 * 3600L, noon.getLong("dt"));
        assertEquals(0.55, noon.getDouble("pop"), 1e-9);
        assertEquals(10.0, noon.getDouble("temp"), 1e-9);
        assertEquals(501, noon.getJSONArray("weather").getJSONObject(0).getInt("id"));
        assertEquals("04n", hourly.getJSONObject(7).getJSONArray("weather").getJSONObject(0).getString("icon")); // 17:00 overcast

        // Daily: noon dt, sunrise/sunset from local time, temperatures object, missing pop is 0.
        JSONArray daily = forecast.getJSONArray("daily");
        assertEquals(2, daily.length());
        JSONObject today = daily.getJSONObject(0);
        assertEquals(MIDNIGHT + 12 * 3600L, today.getLong("dt"));
        assertEquals(MIDNIGHT + 8 * 3600L + 37 * 60L, today.getLong("sunrise"));
        assertEquals(MIDNIGHT + 15 * 3600L + 38 * 60L, today.getLong("sunset"));
        JSONObject temps = today.getJSONObject("temp");
        assertEquals(5.5, temps.getDouble("max"), 1e-9);
        assertEquals(-1.5, temps.getDouble("min"), 1e-9);
        assertEquals(2.0, temps.getDouble("day"), 1e-9);
        for (String key : new String[] {"night", "eve", "morn"}) assertTrue(temps.has(key));
        assertEquals(0.55, today.getDouble("pop"), 1e-9);
        assertEquals(0.0, daily.getJSONObject(1).getDouble("pop"), 1e-9);
        assertEquals("11d", daily.getJSONObject(1).getJSONArray("weather").getJSONObject(0).getString("icon"));
    }

    /** Stands in for Niagara's weather repository (obfuscated method names in the real app). */
    static class FakeRepository {
        String cached;
        boolean failStore;

        private Object a(String body, long now) {
            if (failStore) throw new IllegalArgumentException("schema changed");
            return "parsed:" + body + "@" + now;
        }

        private void b(String body) {
            cached = body;
        }
    }

    static class SubRepository extends FakeRepository {
    }

    @Test
    public void storesThroughTheRepositoryAndCaches() {
        FakeRepository repository = new SubRepository();
        assertEquals("parsed:{}@7", OpenMeteoWeather.storeAndPersist(repository, "{}", 7L, "a", "b"));
        assertEquals("{}", repository.cached);
    }

    @Test
    public void parseFailureFallsBackWithoutCaching() {
        FakeRepository repository = new FakeRepository();
        repository.failStore = true;
        assertEquals(null, OpenMeteoWeather.storeAndPersist(repository, "{}", 7L, "a", "b"));
        assertEquals(null, repository.cached);
        assertEquals(null, OpenMeteoWeather.storeAndPersist(repository, "{}", 7L, "missing", "b"));
    }

    @Test
    public void requestUsesDotDecimalsWithoutKey() {
        String url = OpenMeteoWeather.requestUrl(-33.8688f, 151.2093f);
        assertTrue(url, url.startsWith("https://api.open-meteo.com/v1/forecast?latitude=-33.8688&longitude=151.2093&"));
        assertTrue(url, url.contains("timezone=auto"));
        assertTrue(url, !url.contains("apikey"));
    }

    @Test
    public void mapsWmoCodesToOpenWeatherConditions() {
        assertEquals(800, OpenMeteoWeather.openWeatherId(0));
        assertEquals(804, OpenMeteoWeather.openWeatherId(3));
        assertEquals(741, OpenMeteoWeather.openWeatherId(45));
        assertEquals(602, OpenMeteoWeather.openWeatherId(75));
        assertEquals(202, OpenMeteoWeather.openWeatherId(99));
        assertEquals("01", OpenMeteoWeather.openWeatherIcon(800));
        assertEquals("50", OpenMeteoWeather.openWeatherIcon(741));
        assertEquals("13", OpenMeteoWeather.openWeatherIcon(511));
        assertEquals(MIDNIGHT, OpenMeteoWeather.epochSeconds("2026-12-20", OFFSET));
    }
}
