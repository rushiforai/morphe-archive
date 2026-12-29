package app.template.extension.extension;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RouteCartCardTest {
    @Test
    public void aisleLabelJoinsZoneAndAisle() {
        assertEquals("A35", RouteCartCard.aisleLabel("A", "35"));
        assertEquals("A35", RouteCartCard.aisleLabel("", "A35"));
        assertEquals("AP11", RouteCartCard.aisleLabel("AP", "AP11"));
        assertEquals("AP11", RouteCartCard.aisleLabel("ap", "11"));
        assertEquals("B", RouteCartCard.aisleLabel("B", null));
    }

    @Test
    public void parsesWalmartAisleText() {
        assertArrayEquals(new String[]{"35", "15"}, RouteCartCard.parseAisleLocation("Aisle 35 \u00B7 Section 15"));
        assertArrayEquals(new String[]{"A35", "15"}, RouteCartCard.parseAisleLocation("Aisle A35, Section 15"));
        assertArrayEquals(new String[]{"A35", "15"}, RouteCartCard.parseAisleLocation("A35 - 15"));
        assertArrayEquals(new String[]{"", ""}, RouteCartCard.parseAisleLocation(null));
    }

    @Test
    public void segmentColors() {
        assertEquals(0xFF0053E2, RouteCartCard.segmentColor(true, true));
        assertEquals(0xFF2A8703, RouteCartCard.segmentColor(true, false));
        assertEquals(0xFFE3E4E6, RouteCartCard.segmentColor(false, false));
    }

    @Test
    public void formatsCountdown() {
        assertEquals("0:30", RouteCartCard.formatSeconds(29_400));
        assertEquals("0:01", RouteCartCard.formatSeconds(1));
        assertEquals("0:00", RouteCartCard.formatSeconds(0));
        assertEquals("1:05", RouteCartCard.formatSeconds(65_000));
    }
}
