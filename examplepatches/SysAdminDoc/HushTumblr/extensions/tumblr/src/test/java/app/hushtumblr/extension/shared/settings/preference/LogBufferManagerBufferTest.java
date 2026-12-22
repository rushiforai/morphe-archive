package app.hushtumblr.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.DiagnosticCategory;

/** The event buffer's two bounds, the crash snapshot taken from it, and a report with no context. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public class LogBufferManagerBufferTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before @After public void empty() {
        LogBufferManager.clearLogBuffer();
        LogBufferManager.forgetClear();
    }

    @Test public void theBufferKeepsTheNewestEventsWithinBudget() {
        for (int i = 0; i < 4_000; i++) log("event #" + i + ";");
        String[] lines = LogBufferManager.snapshotForCrash(Integer.MAX_VALUE).split("\n");
        int total = 0;
        for (String line : lines) total += line.length();
        assertTrue("expected eviction below 4000 events, got " + lines.length, lines.length < 4_000);
        assertTrue("over budget: " + total, total <= 250_000);
        assertTrue("dropped too many: " + total, total + lines[0].length() > 250_000);
        int firstKept = 4_000 - lines.length;
        assertTrue(lines[0], lines[0].endsWith(" | event #" + firstKept + ";"));
        assertTrue(lines[lines.length - 1], lines[lines.length - 1].endsWith(" | event #3999;"));
    }

    @Test public void theBufferStaysWithinItsCharacterBudget() {
        String filler = "x".repeat(1_000);
        for (int i = 0; i < 300; i++) log("event #" + i + "; " + filler);
        String[] lines = LogBufferManager.snapshotForCrash(Integer.MAX_VALUE).split("\n");
        int total = 0;
        for (String line : lines) total += line.length();
        assertTrue("over budget: " + total, total <= 250_000);
        // Only as many went as had to: one more of the same size would not have fit.
        assertTrue("dropped too many: " + total, total + lines[0].length() > 250_000);
        assertTrue(lines[lines.length - 1].contains(" | event #299; "));
    }

    /** The newest events that fit, oldest first, with one character kept spare as it always was. */
    @Test public void aCrashSnapshotIsTheNewestEventsThatFitOldestFirst() {
        log("first");
        log("second");
        log("third");
        String[] lines = LogBufferManager.snapshotForCrash(Integer.MAX_VALUE).split("\n");
        assertEquals(3, lines.length);
        assertTrue(lines[0], lines[0].endsWith(" | first"));
        assertTrue(lines[2], lines[2].endsWith(" | third"));

        int lastTwo = lines[1].length() + 1 + lines[2].length();
        assertEquals(lines[1] + "\n" + lines[2], LogBufferManager.snapshotForCrash(lastTwo));
        assertEquals(lines[2], LogBufferManager.snapshotForCrash(lastTwo - 1));
        assertEquals(lines[2], LogBufferManager.snapshotForCrash(lines[2].length() + 1));
        assertEquals("", LogBufferManager.snapshotForCrash(lines[2].length()));
    }

    /** A report asked for before the host handed over its context used to stop at the app line. */
    @Test public void aReportWithNoContextStillComes() throws Exception {
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        Object saved = context.get(null);
        context.set(null, null);
        try {
            String report = LogBufferManager.buildExportText();
            assertTrue(report, report.startsWith("MORPHE DIAGNOSTIC REPORT\n"));
            assertTrue(report, report.contains("\napp: unknown "));
            assertTrue(report, report.contains("\ndebug_logging: "));
        } finally {
            context.set(null, saved);
        }
    }

    @Test public void parseFilterCategoriesSplitsTrimsAndDropsEmptyEntries() {
        assertEquals(Collections.emptySet(), LogBufferManager.parseFilterCategories(null));
        assertEquals(Collections.emptySet(), LogBufferManager.parseFilterCategories("   "));
        assertEquals(new LinkedHashSet<>(Collections.singletonList("all")),
                LogBufferManager.parseFilterCategories("all"));
        assertEquals(new LinkedHashSet<>(Arrays.asList("feed", "errors", "settings")),
                LogBufferManager.parseFilterCategories(" feed , errors, , settings , "));
    }

    private static void log(String message) {
        LogBufferManager.appendEvent(DiagnosticCategory.OTHER, "Bound", "INFO", message);
    }
}
