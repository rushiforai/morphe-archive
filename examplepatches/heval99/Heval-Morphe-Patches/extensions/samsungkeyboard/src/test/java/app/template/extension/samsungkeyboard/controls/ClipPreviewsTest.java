package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Locale;
import java.util.TimeZone;

/** What a hidden card says, so that two of them can be told apart. */
public class ClipPreviewsTest {
    /** 26 December 2026, 14:03:09 UTC. */
    private static final long NOW = 1798293789000L;

    private final Locale locale = Locale.getDefault();
    private final TimeZone zone = TimeZone.getDefault();

    @Before
    public void inOnePlace() {
        Locale.setDefault(Locale.UK);
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @After
    public void back() {
        Locale.setDefault(locale);
        TimeZone.setDefault(zone);
    }

    @Test
    public void aClipFromTodaySaysItsTimeToTheSecond() {
        assertEquals("Hidden text\n14:03:08", ClipPreviews.label("Hidden text", NOW - 1000, NOW));
        assertNotEquals(ClipPreviews.label("Hidden text", NOW - 1000, NOW), ClipPreviews.label("Hidden text", NOW - 2000, NOW));
    }

    @Test
    public void anOlderClipSaysTheDateToo() {
        String yesterday = ClipPreviews.label("Hidden image", NOW - 24 * 60 * 60 * 1000L, NOW);
        assertTrue(yesterday, yesterday.startsWith("Hidden image\n25/12/2026"));
        assertTrue(yesterday, yesterday.endsWith("14:03:09"));
        // The same day of another year is not today.
        assertFalse(ClipPreviews.label("Hidden text", NOW - 365L * 24 * 60 * 60 * 1000, NOW).equals("Hidden text\n14:03:09"));
    }

    @Test
    public void withoutATimeOnlyTheWordsStay() {
        assertEquals("Hidden text", ClipPreviews.label("Hidden text", 0, NOW));
        assertEquals("Hidden text", ClipPreviews.label("Hidden text", -5, NOW));
    }
}
