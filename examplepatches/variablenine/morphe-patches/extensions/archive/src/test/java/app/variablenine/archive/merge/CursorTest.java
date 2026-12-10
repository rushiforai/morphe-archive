package app.variablenine.archive.merge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class CursorTest {

    @Test
    public void everythingSurvivesTheTripThroughTheApp() {
        Cursor in = new Cursor("t1_abc123", 1_765_000_000L, Arrays.asList("a1", "b2"), false, true,
                Collections.singletonList("p9"));
        String text = in.encode();
        assertTrue(Cursor.isOurs(text));
        Cursor out = Cursor.decode(text);
        assertNotNull(out);
        assertEquals("t1_abc123", out.live);
        assertEquals(1_765_000_000L, out.before);
        assertEquals(Arrays.asList("a1", "b2"), out.shown);
        assertFalse(out.liveDone);
        assertTrue(out.again);
        assertEquals(Collections.singletonList("p9"), out.pinned);
    }

    @Test
    public void theStartAndTheArchiveOnlyStateSurviveToo() {
        Cursor start = Cursor.decode(Cursor.start().encode());
        assertNull(start.live);
        assertEquals(Cursor.NEWEST, start.before);
        assertTrue(start.shown.isEmpty());
        assertTrue(start.pinned.isEmpty());

        Cursor done = Cursor.decode(new Cursor(null, 5, null, true, false, null).encode());
        assertTrue(done.liveDone);
        assertEquals(5, done.before);
    }

    @Test
    public void theTextIsSafeInsideJsonAndUrls() {
        // Reddit's own cursors can hold characters that base64url must hide.
        Cursor in = new Cursor("eyJ+/=\"\\ ä", 1, null, false, false, null);
        String text = in.encode();
        assertTrue(text, text.matches("pa1:[A-Za-z0-9_-]+"));
        assertEquals("eyJ+/=\"\\ ä", Cursor.decode(text).live);
    }

    @Test
    public void cursorsOfRedditsAreNotMistakenForOurs() {
        assertFalse(Cursor.isOurs(null));
        assertFalse(Cursor.isOurs(""));
        assertFalse(Cursor.isOurs("t1_abc123"));
        assertFalse(Cursor.isOurs("eyJjYW5kaWRhdGVzIjpbXX0="));
        assertNull(Cursor.decode("t1_abc123"));
    }

    @Test
    public void aDamagedCursorIsRefusedInsteadOfGuessedAt() {
        assertNull(Cursor.decode("pa1:"));
        assertNull(Cursor.decode("pa1:!!!"));
        assertNull(Cursor.decode("pa1:bm90IGpzb24"));
        // Valid JSON, wrong types.
        String wrong = "pa1:" + java.util.Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"t\":\"soon\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        assertNull(Cursor.decode(wrong));
    }
}
