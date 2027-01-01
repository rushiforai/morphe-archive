/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.gnav;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import org.junit.jupiter.api.Test;

class GnavRouteFallbackTest {

    @Test
    void buildsDrivingUrlWithLonLatOrderAndGeoJsonGeometry() {
        String url = GnavRouteFallback.buildOsrmUrl(
                "https://routing.openstreetmap.de",
                "CAR",
                37.7749,
                -122.4194,
                37.78,
                -122.42,
                1);
        assertEquals(
                "https://routing.openstreetmap.de/routed-car/route/v1/driving/"
                        + "-122.419400,37.774900;-122.420000,37.780000"
                        + "?overview=full&geometries=geojson&steps=true",
                url);
    }

    @Test
    void mapsProfilesAndAddsClampedAlternatives() {
        assertEquals("/routed-bike", GnavRouteFallback.profilePath("BICYCLE"));
        assertEquals("/routed-foot", GnavRouteFallback.profilePath("FOOT"));
        assertEquals("/routed-car", GnavRouteFallback.profilePath("MOTORCYCLE"));
        assertEquals("/routed-car", GnavRouteFallback.profilePath("CAR"));

        String url = GnavRouteFallback.buildOsrmUrl(
                "https://router.project-osrm.org",
                "BICYCLE",
                10.0,
                20.0,
                11.0,
                21.0,
                9);
        assertTrue(url.endsWith("&alternatives=3"));
    }

    @Test
    void validatesOsrmPayloadCodeAndRoutes() {
        assertTrue(GnavRouteFallback.isUsableOsrmPayload("{\"code\":\"Ok\",\"routes\":[{}]}"));
        assertFalse(GnavRouteFallback.isUsableOsrmPayload("{\"code\":\"Ok\",\"routes\":[]}"));
        assertFalse(GnavRouteFallback.isUsableOsrmPayload("{\"code\":\"NoRoute\",\"routes\":[]}"));
        assertFalse(GnavRouteFallback.isUsableOsrmPayload("not-json"));
        assertFalse(GnavRouteFallback.isUsableOsrmPayload(null));
    }

    @Test
    void fetchReturnsNullWithoutRememberedRequest() {
        assertNull(GnavRouteFallback.fetchOsrmRouteJson());
    }

    @Test
    void trafficValidationIsNotBypassedBeforeAnyFallback() {
        assertFalse(GnavRouteFallback.shouldBypassTrafficValidation(null));
        assertFalse(GnavRouteFallback.shouldBypassTrafficValidation(new Object()));
    }

    @Test
    void trafficValidationBypassIsScopedToFallbackRouteInstances() {
        Object fallbackRoute = new Object();
        Object accountRoute = new Object();
        GnavRouteFallback.rememberFallbackRoutes(Collections.singletonList(fallbackRoute));

        assertTrue(GnavRouteFallback.shouldBypassTrafficValidation(fallbackRoute));
        assertFalse(GnavRouteFallback.shouldBypassTrafficValidation(accountRoute));

        // A newer route request for the same thread must not clear an existing fallback route.
        GnavRouteFallback.remember(21.0, 105.8, 21.03, 105.83, "CAR", 1);
        assertTrue(GnavRouteFallback.shouldBypassTrafficValidation(fallbackRoute));
        assertFalse(GnavRouteFallback.shouldBypassTrafficValidation(accountRoute));
    }
}
