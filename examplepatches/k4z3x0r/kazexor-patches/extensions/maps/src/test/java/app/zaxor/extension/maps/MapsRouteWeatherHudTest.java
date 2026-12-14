/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Regression tests for MAP-FR-NEW-01 (10-20 km Route Weather HUD with zero fabricated data). */
public class MapsRouteWeatherHudTest {

    @Test
    public void haversineComputesAccurateRouteDistance() {
        // ~111.19 km per degree of latitude
        double km = MapsSectionControlAndWeatherEngine.haversineKm(50.0, 14.0, 50.15, 14.0);
        assertTrue("Expected ~16.7 km, got " + km, km > 16.0 && km < 17.5);
    }

    @Test
    public void refreshesAfter15KmEvenBefore20MinTtl() {
        long t0 = 1_000_000L;
        long t5m = t0 + 5L * 60L * 1000L; // 5 min later (> 90s cooldown, < 20m TTL)
        // Moved only 2 km -> should NOT refresh
        assertFalse(MapsSectionControlAndWeatherEngine.shouldRefreshRouteWeather(
                50.0, 14.0, 50.018, 14.0, t0, t5m, 15.0, true));
        // Moved ~16.7 km -> MUST refresh
        assertTrue(MapsSectionControlAndWeatherEngine.shouldRefreshRouteWeather(
                50.0, 14.0, 50.15, 14.0, t0, t5m, 15.0, true));
    }

    @Test
    public void respectsRateLimitCooldownAndMissingLocation() {
        long t0 = 1_000_000L;
        long t30s = t0 + 30_000L;
        // Within 90s cooldown even if jumped 20 km -> respect Open-Meteo rate limit
        assertFalse(MapsSectionControlAndWeatherEngine.shouldRefreshRouteWeather(
                50.0, 14.0, 50.2, 14.0, t0, t30s, 15.0, true));
        // Missing GPS coordinates -> never fabricate network fetch
        assertFalse(MapsSectionControlAndWeatherEngine.shouldRefreshRouteWeather(
                50.0, 14.0, Double.NaN, Double.NaN, 0L, t0, 15.0, false));
    }

    @Test
    public void staleDataIndicatorAppearsAfter30Minutes() {
        long t0 = 10_000_000L;
        assertEquals("☁ --", MapsSectionControlAndWeatherEngine.formatRouteWeatherLabel("", 0L, t0));
        assertEquals("⛅ 18°C", MapsSectionControlAndWeatherEngine.formatRouteWeatherLabel(
                "⛅ 18°C", t0 - 10L * 60_000L, t0));
        assertEquals("⛅ 18°C · 35m", MapsSectionControlAndWeatherEngine.formatRouteWeatherLabel(
                "⛅ 18°C", t0 - 35L * 60_000L, t0));
    }
}
