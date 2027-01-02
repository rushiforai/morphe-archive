package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.location.LocationManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SpeedCameraAlertsTest {
    private enum Mode { FREE_NAV, GUIDED_NAV }
    private enum Travel { DRIVE, WALK, TWO_WHEELER;
        @Override public String toString() { return Integer.toString(ordinal()); } }

    private final Application app = RuntimeEnvironment.getApplication();
    private final Context service = new ContextWrapper(app);

    @Before public void setUp() throws Exception {
        shadowOf(app).grantPermissions(android.Manifest.permission.ACCESS_FINE_LOCATION);
        // The bundled asset is only in a patched Maps, so start from a saved copy.
        PointsStore.forget();
        Files.write(new File(app.getFilesDir(), "tw_points.bin").toPath(), PointsTest.bundled());
    }

    @After public void tearDown() {
        SpeedCameraAlerts.sessionStopped();
        SpeedCameraAlerts.serviceDestroyed(service);
        PointsStore.forget();
    }

    private void setting(boolean cameras, boolean enforcement) throws Exception {
        java.lang.reflect.Field values = ManagerSettings.class.getDeclaredField("values");
        values.setAccessible(true);
        values.set(null, java.util.Map.of(ManagerSettings.SPEED_CAMERAS, Boolean.toString(cameras),
                ManagerSettings.TECH_ENFORCEMENT, Boolean.toString(enforcement)));
    }

    private int listeners() {
        return shadowOf((LocationManager) app.getSystemService(Context.LOCATION_SERVICE)).getRequestLocationUpdateListeners().size();
    }

    private boolean becomes(int listeners) throws InterruptedException {
        for (int i = 0; i < 100 && listeners() != listeners; i++) Thread.sleep(20);
        return listeners() == listeners;
    }

    @Test public void runsOnlyWhileGuidingACarOrMotorcycle() {
        SpeedCameraAlerts.sessionStarted(Mode.GUIDED_NAV, Travel.TWO_WHEELER);
        assertFalse("no service yet", SpeedCameraAlerts.running());
        SpeedCameraAlerts.serviceCreated(service);
        assertTrue(SpeedCameraAlerts.running());
        SpeedCameraAlerts.sessionStopped();
        assertFalse(SpeedCameraAlerts.running());
        SpeedCameraAlerts.sessionStarted(Mode.FREE_NAV, Travel.DRIVE);
        assertFalse("the map on Android Auto", SpeedCameraAlerts.running());
        SpeedCameraAlerts.sessionStarted(Mode.GUIDED_NAV, Travel.WALK);
        assertFalse(SpeedCameraAlerts.running());
        SpeedCameraAlerts.sessionStarted(Mode.GUIDED_NAV, Travel.DRIVE);
        assertTrue(SpeedCameraAlerts.running());
        SpeedCameraAlerts.serviceDestroyed(new ContextWrapper(app));
        assertTrue("an older service", SpeedCameraAlerts.running());
        SpeedCameraAlerts.serviceDestroyed(service);
        assertFalse(SpeedCameraAlerts.running());
        SpeedCameraAlerts.sessionStarted(null, "x");
        assertFalse(SpeedCameraAlerts.running());
    }

    @Test public void listensOnlyWhenSwitchedOnAndStopsAfterwards() throws Exception {
        SpeedCameraAlerts.serviceCreated(service);
        for (boolean[] on : new boolean[][] {{true, false}, {false, true}, {true, true}}) {
            setting(on[0], on[1]);
            assertEquals(0, listeners());
            SpeedCameraAlerts.sessionStarted(Mode.GUIDED_NAV, Travel.DRIVE);
            assertTrue(becomes(1));
            SpeedCameraAlerts.sessionStopped();
            assertTrue("released", becomes(0));
        }
        setting(false, false);
        SpeedCameraAlerts.sessionStarted(Mode.GUIDED_NAV, Travel.DRIVE);
        Thread.sleep(300);
        assertEquals("switched off", 0, listeners());
    }

    @Test public void keepsTheOldDataWhenTheNewLooksWrong() throws Exception {
        byte[] good = SpeedCameraDataTest.bundled();
        String all = new String(good, StandardCharsets.UTF_8);
        File kept = new File(app.getFilesDir(), "tw_speed_cameras.csv");
        assertTrue(PointsStoreTest.off(() -> SpeedCameraAlerts.accept(app, good)));
        assertEquals(good.length, kept.length());
        assertTrue(new File(app.getFilesDir(), "tw_speed_cameras.txt").length() > 0);
        byte[][] wrong = {
                new byte[0], "<html>".getBytes(StandardCharsets.UTF_8),
                all.substring(0, all.length() / 2).getBytes(StandardCharsets.UTF_8),
                all.replace(",24.", ",99.").getBytes(StandardCharsets.UTF_8),
        };
        for (byte[] w : wrong) {
            boolean taken = false;
            try {
                taken = PointsStoreTest.off(() -> SpeedCameraAlerts.accept(app, w));
            } catch (java.util.concurrent.ExecutionException expected) {
                // not the file at all
            }
            assertFalse(taken);
            assertEquals(good.length, kept.length());
        }
        assertTrue(PointsStoreTest.off(() -> SpeedCameraAlerts.cameras(app)).cameras.size() > 1900);
    }

    @Test public void checksOnceAWeek() {
        long now = 1_800_000_000_000L, day = 24 * 60 * 60_000L;
        assertTrue(SpeedCameraAlerts.due(0, now));
        assertFalse(SpeedCameraAlerts.due(now + 7 * day, now));
        assertTrue(SpeedCameraAlerts.due(now + 7 * day, now + 7 * day));
        assertTrue("the clock was set back", SpeedCameraAlerts.due(now + 7 * day, now - day));
    }

    @Test public void twoPassedTogetherAreOne() {
        assertTrue(SpeedCameraAlerts.apart(0, 500));
        assertFalse(SpeedCameraAlerts.apart(500, 500));
        assertFalse(SpeedCameraAlerts.apart(500, 2500));
        assertTrue(SpeedCameraAlerts.apart(500, 2501));
    }

    /** The first [count] sounds that were begun, in order. There is no real AudioTrack here, so none is heard. */
    private static java.util.List<String> begun(int count) throws InterruptedException {
        java.util.Set<String> all = new java.util.LinkedHashSet<>();
        for (int i = 0; i < 500 && all.size() < count; i++) {
            Thread.sleep(20);
            all.clear();
            for (org.robolectric.shadows.ShadowLog.LogItem l : org.robolectric.shadows.ShadowLog.getLogsForTag("PamogugCameras")) {
                if (l.msg.contains("sounded") || l.msg.equals("speeding")) all.add(l.msg.replaceAll("( not)? ?sounded ?", ""));
            }
        }
        return new java.util.ArrayList<>(all);
    }

    @Test public void theEndOfAZoneTheNextOneAndThenTheSpeed() throws Exception {
        setting(true, true);
        SpeedCameraAlerts.serviceCreated(service);
        SpeedCameraAlerts.sessionStarted(Mode.GUIDED_NAV, Travel.DRIVE);
        SpeedCameraAlerts.passed();
        SpeedCameraAlerts.passed();
        SpeedCameraAlerts.zoneEntered(40);
        SpeedCameraAlerts.speeding(-5, 40, 20);
        assertEquals(java.util.Arrays.asList("PASSED", "ENTERED", "speeding"), begun(3));
        SpeedCameraAlerts.speeding(0, 0, Double.NaN);
    }

    @Test public void tonesDifferAndAreShorterThanTheTimeBetweenThem() {
        java.util.Set<String> all = new java.util.HashSet<>();
        for (SpeedCameraAlerter.Sound sound : SpeedCameraAlerter.Sound.values()) {
            if (sound == SpeedCameraAlerter.Sound.NONE) continue;
            short[] pcm = SpeedCameraAlerts.tone(sound);
            assertTrue(pcm.length * 1000L / 44100 + 200 < SpeedCameraAlerter.BETWEEN_MS);
            int loudest = 0;
            for (short s : pcm) loudest = Math.max(loudest, Math.abs(s));
            assertTrue(loudest > 10000);
            assertTrue(all.add(java.util.Arrays.toString(pcm)));
        }
    }
}
