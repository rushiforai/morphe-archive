package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** CrashSummary: privacy-safe, bounded, ASCII, expires; the crash guard stores it in its own record. */
public class CrashSummaryTest {
    private static final long NOW = 1_800_000_000_000L;

    private static Throwable crash() {
        IllegalStateException root = new IllegalStateException("secret user text");
        root.setStackTrace(new StackTraceElement[] {
                new StackTraceElement("com.app.Foo", "bar", "Foo.java", 12) });
        RuntimeException top = new RuntimeException("wrapped secret", root);
        top.setStackTrace(new StackTraceElement[] {
                new StackTraceElement("android.view.View", "draw", "View.java", 100),
                new StackTraceElement("android.view.ViewGroup", "drawChild", "ViewGroup.java", 200),
                new StackTraceElement("com.app.Screen", "render", null, -1),
                new StackTraceElement("com.app.Other", "x", "O.java", 3),
                new StackTraceElement("app.template.extension.fotmob.glass.GlassLens", "effect", "GlassLens.java", 77) });
        return top;
    }

    @Test
    public void recordKeepsClassesAndFramesNeverMessages() {
        String record = CrashSummary.record(crash(), NOW);
        assertFalse(record.contains("secret"));
        assertTrue(record.startsWith("v1 " + NOW + " java.lang.RuntimeException java.lang.IllegalStateException "));
        assertTrue(record.endsWith("View.draw:100;ViewGroup.drawChild:200;Screen.render;ext:GlassLens.effect:77"));
        assertTrue(record.length() <= CrashSummary.MAX);
    }

    @Test
    public void describeFormatsAgeAndExpires() {
        String record = CrashSummary.record(crash(), NOW);
        assertEquals("2h ago: java.lang.RuntimeException (root java.lang.IllegalStateException) at "
                + "View.draw:100;ViewGroup.drawChild:200;Screen.render;ext:GlassLens.effect:77",
                CrashSummary.describe(record, NOW + 2 * 3_600_000L));
        assertNull(CrashSummary.describe(record, NOW + CrashSummary.MAX_AGE_MS + 1));
        assertNull(CrashSummary.describe("garbage", NOW));
        assertNull(CrashSummary.describe(null, NOW));
    }

    @Test
    public void neverThrowsAndStaysAscii() {
        assertNull(CrashSummary.record(null, NOW));
        Throwable odd = new Error("x");
        odd.setStackTrace(new StackTraceElement[] { new StackTraceElement("com.app.Ünï", "m é", null, 1) });
        String record = CrashSummary.record(odd, NOW);
        for (char c : record.toCharArray()) assertTrue(c >= 32 && c < 127);
    }

    @Test
    public void guardStoresEveryCrashInItsOwnRecord() {
        FakeRecords records = new FakeRecords();
        CrashGuard.recordCrash(records, crash(), NOW);
        assertTrue(records.read(CrashGuard.LAST_CRASH).startsWith("v1 "));
        CrashGuard.recordCrash(null, crash(), NOW); // no record store: nothing happens
    }

    @Test
    public void hookUseIsTrackedPerFeature() {
        HevalSettings.resetUseForTests();
        assertEquals("not_reached", HevalSettings.useOf("probe.feature"));
        HevalSettings.effectiveEnabled("probe.feature");
        HevalSettings.effectiveHidden("probe.feature");
        assertEquals("settings screen / diagnostics reads do not mark", "not_reached", HevalSettings.useOf("probe.feature"));
        HevalSettings.isEnabled("probe.feature");
        assertEquals("reached_off", HevalSettings.useOf("probe.feature"));
        HevalSettings.getHidden("probe.list");
        assertEquals("reached_off", HevalSettings.useOf("probe.list"));
    }

    private static final class FakeRecords implements CrashGuard.Records {
        private final java.util.Map<String, String> values = new java.util.HashMap<>();
        public String read(String name) { return values.get(name); }
        public boolean write(String name, String text) { values.put(name, text); return true; }
        public void delete(String name) { values.remove(name); }
    }
}
