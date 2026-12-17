// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketOverlayFallbackTest.java
// Java / JUnit 4 / Regression tests for Weather & Location overlay fallback mappers

package app.zaxor.extension.locket;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocketOverlayFallbackTest {

    // Exact WeatherConditionSchema enum values in Locket 1.247.3 (camelCase).
    private static final Set<String> VALID_WEATHER_CONDITIONS = new HashSet<>(Arrays.asList(
            "clear", "mostlyClear", "partlyCloudy", "mostlyCloudy", "cloudy",
            "foggy", "haze", "smoky", "breezy", "windy",
            "drizzle", "rain", "heavyRain", "isolatedThunderstorms", "scatteredThunderstorms",
            "strongStorms", "thunderstorms", "flurries", "snow", "heavySnow",
            "sleet", "freezingDrizzle", "freezingRain", "mixedRainAndSnow", "hail",
            "blizzard", "blowingSnow", "blowingDust", "sunShowers", "hot", "frigid",
            "hurricane", "tropicalStorm"
    ));

    private static String toCamelCase(String pascal) {
        if (pascal == null || pascal.isEmpty()) {
            return "";
        }
        return Character.toLowerCase(pascal.charAt(0)) + pascal.substring(1);
    }

    @Test
    public void metNorwaySymbolsMapToValidWeatherKitConditions() {
        assertEquals("Clear", LocketOverlayFallback.mapMetNoSymbol("clearsky_day", 0.0));
        assertEquals("Clear", LocketOverlayFallback.mapMetNoSymbol("clearsky_night", 0.0));
        assertEquals("MostlyClear", LocketOverlayFallback.mapMetNoSymbol("fair_day", 0.2));
        assertEquals("PartlyCloudy", LocketOverlayFallback.mapMetNoSymbol("partlycloudy_day", 0.4));
        assertEquals("MostlyCloudy", LocketOverlayFallback.mapMetNoSymbol("partlycloudy_night", 0.75));
        assertEquals("Cloudy", LocketOverlayFallback.mapMetNoSymbol("cloudy", 0.9));
        assertEquals("Foggy", LocketOverlayFallback.mapMetNoSymbol("fog", 0.9));
        assertEquals("Drizzle", LocketOverlayFallback.mapMetNoSymbol("lightrain", 0.8));
        assertEquals("Rain", LocketOverlayFallback.mapMetNoSymbol("rainshowers_day", 0.8));
        assertEquals("HeavyRain", LocketOverlayFallback.mapMetNoSymbol("heavyrain", 1.0));
        assertEquals("Thunderstorms", LocketOverlayFallback.mapMetNoSymbol("rainandthunder", 1.0));
        assertEquals("StrongStorms", LocketOverlayFallback.mapMetNoSymbol("heavyrainandthunder", 1.0));
        assertEquals("Sleet", LocketOverlayFallback.mapMetNoSymbol("sleetshowers_night", 0.9));
        assertEquals("Flurries", LocketOverlayFallback.mapMetNoSymbol("lightsnow", 0.8));
        assertEquals("Snow", LocketOverlayFallback.mapMetNoSymbol("snow", 0.9));
        assertEquals("HeavySnow", LocketOverlayFallback.mapMetNoSymbol("heavysnow", 1.0));

        String[] samples = {
                "clearsky_day", "fair_night", "partlycloudy_day", "partlycloudy_night",
                "cloudy", "fog", "lightrain", "rain", "heavyrain", "rainandthunder",
                "heavyrainandthunder", "sleet", "lightsnow", "snow", "heavysnow", "", null
        };
        for (String sym : samples) {
            String code = LocketOverlayFallback.mapMetNoSymbol(sym, 0.5);
            assertTrue("Invalid WeatherConditionSchema value for " + sym + ": " + code,
                    VALID_WEATHER_CONDITIONS.contains(toCamelCase(code)));
        }
    }

    @Test
    public void wwoAndWmoCodesMapToValidWeatherKitConditions() {
        int[] wwoSamples = {113, 116, 119, 122, 143, 176, 185, 200, 302, 308, 311, 317, 323, 332, 338, 350, 999};
        for (int code : wwoSamples) {
            String mapped = LocketOverlayFallback.mapWwoCode(code, 0.5);
            assertTrue("Invalid WWO mapping for " + code + ": " + mapped,
                    VALID_WEATHER_CONDITIONS.contains(toCamelCase(mapped)));
        }

        int[] wmoSamples = {0, 1, 2, 3, 45, 48, 51, 56, 61, 65, 66, 71, 73, 75, 80, 82, 95, 99, -1};
        for (int code : wmoSamples) {
            String mapped = LocketOverlayFallback.mapWmoCode(code, 0.5);
            assertTrue("Invalid WMO mapping for " + code + ": " + mapped,
                    VALID_WEATHER_CONDITIONS.contains(toCamelCase(mapped)));
        }
    }

    @Test
    public void dewPointAndDaylightHeuristicsStayPhysicallySane() {
        // 25C at 100% RH -> dew point ~= 25C
        assertEquals(25.0, LocketOverlayFallback.computeDewPointC(25.0, 100.0), 0.1);
        // 25C at 60% RH -> dew point ~= 16.7C
        assertEquals(16.7, LocketOverlayFallback.computeDewPointC(25.0, 60.0), 0.3);

        // Hanoi (~105.85E = UTC+7): 05:00 UTC == 12:00 local solar (daylight), 20:00 UTC == 03:00 local (night)
        long noonHanoiUtc = 5L * 3_600_000L;
        long threeAmHanoiUtc = 20L * 3_600_000L;
        assertTrue(LocketOverlayFallback.isDaylightHeuristic(105.8542, noonHanoiUtc));
        assertFalse(LocketOverlayFallback.isDaylightHeuristic(105.8542, threeAmHanoiUtc));
    }

    @Test
    public void unwiredSettingIsNotAdvertised() {
        LocketPatchFeature pending = LocketPatchFeature.CAPTION_BILINGUAL_TRANSLATOR;
        LocketPatchesSettings.markApplied(pending.id);
        assertFalse(LocketPatchesSettings.isApplied(pending));
    }

    @Test
    public void invalidWeatherDoesNotProduceInfiniteOrUndefinedDewPoint() {
        assertEquals(23d, LocketOverlayFallback.safeWindKmh(23d), 0d);
        assertEquals(0d, LocketOverlayFallback.safeWindKmh(Double.MAX_VALUE), 0d);
        for (double value : new double[]{Double.NaN, Double.NEGATIVE_INFINITY, -243.04, Double.MAX_VALUE}) {
            assertTrue(Double.isFinite(LocketOverlayFallback.computeDewPointC(value, value)));
        }
    }
}
