package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SpeedingTest {
    private final Speeding speeding = new Speeding();

    /** Seconds it sounds, driving at [kmh] past [at] with a limit of 40 from second [from] to [to]. */
    private int drive(long at, double kmh, int from, int to, long lasting) {
        int sounding = 0;
        for (int s = from; s < to; s++) {
            speeding.update(at, 40, kmh / 3.6, s * 1000L);
            if (speeding.sounds(lasting, s * 1000L)) sounding++;
        }
        return sounding;
    }

    @Test public void soundsForAsLongAsSet() {
        assertEquals(5, drive(1, 50, 0, 60, 5000));
        assertEquals(3, new SpeedingTest().drive(1, 50, 0, 60, 3000));
        assertEquals(0, new SpeedingTest().drive(1, 50, 0, 60, Speeding.OFF));
        assertEquals(60, new SpeedingTest().drive(1, 50, 0, 60, Speeding.UNTIL_SLOWER));
    }

    @Test public void onlyWhenClearlyTooFast() {
        assertEquals(0, drive(1, 44.9, 0, 30, 5000));
        assertEquals(5, drive(1, 45.5, 30, 60, 5000));
    }

    @Test public void endsWhenTheLimitIsKept() {
        assertEquals(2, drive(1, 50, 0, 2, Speeding.UNTIL_SLOWER));
        // Slower, though not enough yet.
        assertEquals(1, drive(1, 42, 2, 3, Speeding.UNTIL_SLOWER));
        assertEquals(0, drive(1, 39, 3, 10, Speeding.UNTIL_SLOWER));
    }

    @Test public void againAfterTheLimitWasKept() {
        assertEquals(5, drive(1, 50, 0, 20, 5000));
        drive(1, 38, 20, 22, 5000);
        assertEquals(5, drive(1, 50, 22, 40, 5000));
    }

    @Test public void notAllTheTimeAroundTheLimit() {
        int sounding = 0;
        for (int s = 0; s < 60; s += 4) sounding += drive(1, 50, s, s + 2, 5000) + drive(1, 39, s + 2, s + 4, 5000);
        assertTrue("" + sounding, sounding <= 12);
    }

    @Test public void onceForEachCameraInAZone() {
        assertEquals(5, drive(7, 50, 0, 30, 5000));
        assertEquals(5, drive(8, 50, 30, 60, 5000));
        assertEquals("back in the zone", 0, drive(7, 50, 60, 90, 5000));
    }

    @Test public void endsWhenTheCameraIsPassed() {
        assertEquals(20, drive(1, 50, 0, 20, Speeding.UNTIL_SLOWER));
        speeding.update(2, 40, 50 / 3.6, 20_000);
        assertFalse("the next one is right behind it", speeding.sounds(Speeding.UNTIL_SLOWER, 20_000));
        assertEquals("but counts as well", 8, drive(2, 50, 21, 30, Speeding.UNTIL_SLOWER));
        assertEquals(0, drive(0, 50, 30, 40, Speeding.UNTIL_SLOWER));
    }

    @Test public void goesOnThroughAZoneWithACameraInIt() {
        assertEquals(10, drive(-7, 50, 0, 10, Speeding.UNTIL_SLOWER));
        assertEquals(10, drive(8, 50, 10, 20, Speeding.UNTIL_SLOWER));
        assertEquals(10, drive(-7, 50, 20, 30, Speeding.UNTIL_SLOWER));
        assertEquals(0, drive(0, 50, 30, 40, Speeding.UNTIL_SLOWER));
    }

    @Test public void knowsWhetherItFollowsACamera() {
        assertFalse(speeding.follows(0));
        speeding.update(1, 40, 5, 1000);
        assertTrue(speeding.follows(4000));
        assertFalse("no news", speeding.follows(4001));
        speeding.update(0, -1, 5, 5000);
        assertFalse(speeding.follows(5000));
    }

    @Test public void nothingAheadOrNoLimitIsSilent() {
        assertEquals(0, drive(0, 90, 0, 10, 5000));
        speeding.update(1, 0, 30, 11_000);
        assertFalse(speeding.sounds(5000, 11_000));
        speeding.update(1, 40, Double.NaN, 12_000);
        assertFalse(speeding.sounds(5000, 12_000));
    }

    @Test public void endsWithTheCameraAndWithoutNews() {
        drive(1, 50, 0, 2, Speeding.UNTIL_SLOWER);
        assertTrue(speeding.sounds(Speeding.UNTIL_SLOWER, 4000));
        assertFalse(speeding.sounds(Speeding.UNTIL_SLOWER, 4001));
        assertEquals(3, drive(2, 50, 20, 23, Speeding.UNTIL_SLOWER));
        assertEquals("passed", 0, drive(0, 50, 23, 30, Speeding.UNTIL_SLOWER));
    }

    @Test public void readsTheSetting() {
        assertEquals(Speeding.OFF, Speeding.lasting("off"));
        assertEquals(10_000, Speeding.lasting("10"));
        assertEquals(Speeding.UNTIL_SLOWER, Speeding.lasting("until_slower"));
        for (String other : new String[] {null, "", "0", "-3", "900", "loud"}) assertEquals(5000, Speeding.lasting(other));
    }
}
