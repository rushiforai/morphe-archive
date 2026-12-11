package app.zaxor.extension.maps;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class MapsWaveCTest {

    @Test
    public void compassRadar_cardinals_bearing_and_distance() {
        assertEquals("N", MapsCompassRadar.cardinalLabel(0f, false));
        assertEquals("N", MapsCompassRadar.cardinalLabel(359f, false));
        assertEquals("E", MapsCompassRadar.cardinalLabel(90f, false));
        assertEquals("Đ", MapsCompassRadar.cardinalLabel(90f, true));
        assertEquals("SW", MapsCompassRadar.cardinalLabel(225f, false));

        // Hanoi Hoan Kiem -> ~1.11 km straight north (0.01 deg lat)
        double dist = MapsCompassRadar.distanceMeters(21.0285, 105.8542, 21.0385, 105.8542);
        assertTrue("Expected ~1111m, got " + dist, dist > 1050.0 && dist < 1160.0);
        double brg = MapsCompassRadar.bearingDegrees(21.0285, 105.8542, 21.0385, 105.8542);
        assertTrue("Expected bearing near 0 deg, got " + brg, brg < 1.0 || brg > 359.0);
        assertEquals("850 m", MapsCompassRadar.formatDistance(850.0));
        assertEquals("1.50 km", MapsCompassRadar.formatDistance(1500.0));
    }

    @Test
    public void gpxImporter_parsesWaypointsAndRejectsInvalidCoords() {
        String gpx = "<gpx><wpt lat=\"21.028511\" lon=\"105.854165\"><name><![CDATA[Hoan Kiem Lake]]></name></wpt>"
                + "<trkpt lat=\"10.776889\" lon=\"106.700806\"><name>Ben Thanh</name></trkpt>"
                + "<wpt lat=\"999.0\" lon=\"105.0\"><name>Invalid</name></wpt></gpx>";
        List<MapsGpxImporter.Waypoint> wps = MapsGpxImporter.parseWaypoints(gpx);
        assertEquals(2, wps.size());
        assertEquals("Hoan Kiem Lake", wps.get(0).name);
        assertEquals(21.028511, wps.get(0).lat, 1e-6);
        assertEquals("Ben Thanh", wps.get(1).name);
        assertEquals(106.700806, wps.get(1).lng, 1e-6);

        // lon-before-lat order + self-closing + ReDoS linear-time immunity on malformed 100KB input
        List<MapsGpxImporter.Waypoint> rev = MapsGpxImporter.parseWaypoints("<wpt lon=\"105.85\" lat=\"21.02\"/>");
        assertEquals(1, rev.size());
        assertEquals(21.02, rev.get(0).lat, 1e-6);

        StringBuilder evil = new StringBuilder(420_000);
        for (int i = 0; i < 80_000; i++) evil.append("<wpt>");
        long t0 = System.nanoTime();
        List<MapsGpxImporter.Waypoint> emptyRes = MapsGpxImporter.parseWaypoints(evil.toString());
        long elapsedMs = (System.nanoTime() - t0) / 1_000_000L;
        assertEquals(0, emptyRes.size());
        assertTrue("Expected linear-time GPX scan (<200ms), took " + elapsedMs + "ms", elapsedMs < 200L);
    }

    @Test
    public void screenComfort_cockpitNightVisionAndTunnelHysteresis() {
        int amber = MapsScreenComfort.dimmerColorForMode(40, MapsScreenComfort.TINT_AMBER);
        int red = MapsScreenComfort.dimmerColorForMode(40, MapsScreenComfort.TINT_COCKPIT_RED);
        int black = MapsScreenComfort.dimmerColorForMode(40, MapsScreenComfort.TINT_BLACK);
        assertNotEquals(black, amber);
        assertNotEquals(black, red);
        assertEquals(0x3A1D00, amber & 0x00FFFFFF);
        assertEquals(0x3D0402, red & 0x00FFFFFF);

        // Tunnel hysteresis: enter <= 15 lux, exit >= 45 lux
        assertTrue(MapsScreenComfort.evaluateTunnelDark(8f, false));
        assertFalse(MapsScreenComfort.evaluateTunnelDark(25f, false));
        assertTrue(MapsScreenComfort.evaluateTunnelDark(30f, true));
        assertFalse(MapsScreenComfort.evaluateTunnelDark(60f, true));
    }

    @Test
    public void installerSpoof_scopedStrictlyToOwnPackage() {
        assertTrue(MapsInstallerSpoof.shouldSpoofForPackage("com.google.android.apps.maps", "com.google.android.apps.maps"));
        assertTrue(MapsInstallerSpoof.shouldSpoofForPackage("app.zaxor.android.apps.maps", "app.zaxor.android.apps.maps"));
        assertFalse(MapsInstallerSpoof.shouldSpoofForPackage("com.other.app", "com.google.android.apps.maps"));
    }

    @Test
    public void waveG_appLockFailClosed_daytimeTint_and_rteptSupport() {
        // 1. MapsAppLock.confirmSensitiveChange must fail CLOSED when Activity is null
        final boolean[] verified = {false};
        final boolean[] denied = {false};
        MapsAppLock.confirmSensitiveChange(null, () -> verified[0] = true, () -> denied[0] = true);
        assertFalse("confirmSensitiveChange must NEVER verify on null activity", verified[0]);
        assertTrue("confirmSensitiveChange must invoke onDenied on null activity", denied[0]);

        // 2. Cockpit night-vision tint must NOT tint bright daytime when Auto Night Dimmer is ON
        assertEquals(0, MapsScreenComfort.resolveEffectiveCockpitDimPct(0, true, true, false, false, MapsScreenComfort.TINT_AMBER));
        assertEquals(38, MapsScreenComfort.resolveEffectiveCockpitDimPct(0, true, true, true, true, MapsScreenComfort.TINT_AMBER));
        assertEquals(28, MapsScreenComfort.resolveEffectiveCockpitDimPct(0, true, false, false, false, MapsScreenComfort.TINT_AMBER));

        // 3. GPX 1.1 <rtept> route points parse cleanly alongside <wpt> and <trkpt>
        List<MapsGpxImporter.Waypoint> rte = MapsGpxImporter.parseWaypoints(
                "<gpx><rte><rtept lat=\"16.047079\" lon=\"108.206230\"><name>Da Nang</name></rtept></rte></gpx>");
        assertEquals(1, rte.size());
        assertEquals("Da Nang", rte.get(0).name);
        assertEquals(16.047079, rte.get(0).lat, 1e-6);
    }
}
