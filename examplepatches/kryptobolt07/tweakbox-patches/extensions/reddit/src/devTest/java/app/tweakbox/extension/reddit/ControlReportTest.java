package app.tweakbox.extension.reddit;

import org.junit.Test;

import static app.tweakbox.extension.reddit.ControlReport.state;
import static org.junit.Assert.*;

public class ControlReportTest {
    @Test public void distinguishesGeometryFromLocalAndDelegatedActions() {
        assertEquals("empty", state(true, true, true, false, 0, 0, 0, 0));
        assertEquals("empty", state(true, true, true, false, 126, 0, 0, 0));
        assertEquals("clipped", state(true, true, true, false, 126, 126, 0, 126));
        assertEquals("hidden", state(false, false, true, false, 0, 0, 0, 0));
        assertEquals("disabled", state(true, false, true, false, 126, 126, 126, 126));
        assertEquals("no-click", state(true, true, false, false, 126, 126, 126, 126));
        assertEquals("delegated", state(true, true, false, true, 126, 126, 126, 126));
        assertEquals("ready", state(true, true, true, false, 126, 126, 100, 126));
    }

    @Test public void recoveredLayoutCannotHideEarlierFailureOrFloodTheTrace() {
        ControlReport report = new ControlReport();
        report.sample("room.search", "empty", "0x0");
        for (int i = 0; i < 1000; i++) report.sample("room.search", "ready", "126x126");
        String result = report.text();
        assertTrue(result.contains("empty 0x0"));
        assertTrue(result.contains("ready 126x126"));
        assertEquals(2, result.split("room.search").length - 1);
        for (int i = 0; i < 200; i++) report.sample("item" + i, "empty", "0x0");
        assertFalse(report.text().contains("item0 "));
        assertTrue(report.text().contains("item199 "));
    }
}
