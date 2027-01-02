package tw.maps;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RoadReportsTest {
    @Test public void aMessageIsWrittenAsMapsReadsIt() {
        assertArrayEquals(new byte[] {8, 4, 18, 2, 'O', 'K'}, RoadReports.bytes(new Object[] {1, 4, 2, "OK"}));
        // One inside of another, and a text of more than 127 bytes, whose length takes two.
        assertArrayEquals(new byte[] {18, 2, 8, 4}, RoadReports.bytes(new Object[] {2, new byte[] {8, 4}}));
        byte[] is = RoadReports.bytes(new Object[] {3, "測".repeat(50)});
        assertEquals(153, is.length);
        assertArrayEquals(new byte[] {26, (byte) (150 & 127 | 128), 1}, java.util.Arrays.copyOf(is, 3));
    }

    @Test public void theWayDrivenIsStillKnownAtALight() {
        assertEquals(90, RoadReports.towards(90, 10, 0), 0);
        assertEquals(10, RoadReports.towards(Double.NaN, 10, 60_000), 0);
        assertEquals(Double.NaN, RoadReports.towards(Double.NaN, 10, 600_000), 0);
        assertEquals(Double.NaN, RoadReports.towards(Double.NaN, Double.NaN, Long.MAX_VALUE), 0);
    }

    @Test public void theKindsAreThoseOfTheServer() {
        assertEquals(RoadReports.Kind.BOTH, RoadReports.Kind.of("both"));
        assertEquals("speed,red,both", RoadReports.Kind.SPEED.word + "," + RoadReports.Kind.RED.word + "," + RoadReports.Kind.BOTH.word);
        assertNull(RoadReports.Kind.of("trap"));
    }
}
