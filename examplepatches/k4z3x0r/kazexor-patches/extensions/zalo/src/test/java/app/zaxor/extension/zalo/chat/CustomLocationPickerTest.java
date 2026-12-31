/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CustomLocationPickerTest {

    @Test
    public void parseCoordinatesHandlesPlainLatLng() {
        double[] coords = CustomLocationPicker.parseCoordinates("11.025630, 106.356104");
        assertNotNull(coords);
        assertEquals(11.025630, coords[0], 1e-6);
        assertEquals(106.356104, coords[1], 1e-6);
    }

    @Test
    public void parseCoordinatesHandlesNegativeAndGoogleMapsLinks() {
        double[] neg = CustomLocationPicker.parseCoordinates("-33.868820 151.209296");
        assertNotNull(neg);
        assertEquals(-33.868820, neg[0], 1e-6);
        assertEquals(151.209296, neg[1], 1e-6);

        double[] mapsAt = CustomLocationPicker.parseCoordinates("https://www.google.com/maps/@10.776889,106.700806,17z");
        assertNotNull(mapsAt);
        assertEquals(10.776889, mapsAt[0], 1e-6);
        assertEquals(106.700806, mapsAt[1], 1e-6);

        double[] mapsQ = CustomLocationPicker.parseCoordinates("https://maps.google.com/?q=21.028511,105.804817");
        assertNotNull(mapsQ);
        assertEquals(21.028511, mapsQ[0], 1e-6);
        assertEquals(105.804817, mapsQ[1], 1e-6);

        double[] geoUri = CustomLocationPicker.parseCoordinates("geo:16.054407,108.202167");
        assertNotNull(geoUri);
        assertEquals(16.054407, geoUri[0], 1e-6);
        assertEquals(108.202167, geoUri[1], 1e-6);
    }

    @Test
    public void parseCoordinatesRejectsInvalidOrZeroInputs() {
        assertNull(CustomLocationPicker.parseCoordinates(null));
        assertNull(CustomLocationPicker.parseCoordinates(""));
        assertNull(CustomLocationPicker.parseCoordinates("40 Trung Nhi, Trang Bang"));
        assertNull(CustomLocationPicker.parseCoordinates("95.123, 106.700"));
        assertNull(CustomLocationPicker.parseCoordinates("10.776, 185.000"));
        assertNull(CustomLocationPicker.parseCoordinates("0.0, 0.0"));
        assertFalse(CustomLocationPicker.isValidLatLng(Double.NaN, 106.7));
        assertFalse(CustomLocationPicker.isValidLatLng(10.7, Double.POSITIVE_INFINITY));
    }

    @Test
    public void formatCoordinatesUsesSixDecimalsInUsLocale() {
        assertEquals("11.025630, 106.356104", CustomLocationPicker.formatCoordinates(11.02563, 106.356104));
    }

    @Test
    public void bridgeDefaultsFailClosedWhenUnpatched() {
        assertFalse(CustomLocationBridge.isDispatchReady());
        assertFalse(CustomLocationBridge.isMapBridgeReady());
        assertFalse(CustomLocationBridge.dispatchLocation(null, 10.7, 106.7, "A", "B"));
        assertFalse(CustomLocationBridge.readInitialCoordinates(null, new double[2]));
        assertNull(CustomLocationBridge.createMapView(null, 10.7, 106.7));
        assertFalse(CustomLocationBridge.moveMapCamera(null, 10.7, 106.7));
        assertFalse(CustomLocationBridge.readMapCenter(null, new double[2]));
    }

    @Test
    public void buildOsmMapHtmlIncludesTilesAndBridge() {
        String html = CustomLocationPicker.buildOsmMapHtml(11.037523, 106.354905, true);
        org.junit.Assert.assertTrue(html.contains("11.037523"));
        org.junit.Assert.assertTrue(html.contains("106.354905"));
        org.junit.Assert.assertTrue(html.contains("https://tile.openstreetmap.org/"));
        org.junit.Assert.assertTrue(html.contains("window.setMapCenter"));
        org.junit.Assert.assertTrue(html.contains("KazeMap.onMoveEnd"));
    }
}
