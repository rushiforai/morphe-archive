package app.tweakbox.extension.reddit;

import org.junit.Test;
import static org.junit.Assert.*;

public class DiagnosticTraceTest {
    @Test public void defaultAndReset() {
        DiagnosticTrace trace = new DiagnosticTrace();
        assertFalse(trace.active());
        trace.add(1, "ignored");
        trace.record(true, 10);
        trace.add(9, "late");
        trace.add(18, "button down");
        assertTrue(trace.report().endsWith("+8ms button down"));
        assertFalse(trace.report().contains("ignored"));
        assertFalse(trace.report().contains("late"));
        trace.record(false, 19);
        trace.add(20, "after");
        assertEquals("", trace.report());
        trace.record(true, 23);
        assertFalse(trace.report().contains("button"));
        assertFalse(trace.report().contains("after"));
    }

    @Test public void recentEventsStayBounded() {
        DiagnosticTrace trace = new DiagnosticTrace();
        trace.record(true, 0);
        for (int i = 0; i < 199; i++) trace.add(i, "event " + i);
        trace.add(200, new String(new char[500]).replace((char) 0, 'x') + "overflow");
        String result = trace.report();
        assertTrue(result.contains("dropped: 20"));
        assertTrue(result.contains("event 198"));
        assertFalse(result.contains("event 0"));
        assertFalse(result.contains("overflow"));
    }

    @Test public void unpatchedBridgeCannotExposeRecording() {
        assertFalse(Diagnostics.available());
        assertFalse(Diagnostics.enabled());
    }
}
