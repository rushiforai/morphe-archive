// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.imgur.options;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class ImgurOptionsTest {
    @Test
    public void acceptsClientIdsOfAnyLengthWithoutTheirSurroundingSpaces() {
        String longId = "a1".repeat(40);
        for (String id : new String[] {"c3713d9e7674477", "4d7e2f74f1a519c", "X", longId}) {
            assertNull(id, ImgurOptions.clientIdProblem(id));
            assertEquals(id, ImgurOptions.clientId(id));
        }
        assertNull(ImgurOptions.clientIdProblem("  c3713d9e7674477 "));
        assertEquals("c3713d9e7674477", ImgurOptions.clientId("  c3713d9e7674477 "));
        assertEquals("AbC123", ImgurOptions.clientId("\tAbC123\n"));
        // A no-break space, as a paste from a web page may bring: Kotlin's trim() dropped it.
        assertEquals("AbC123", ImgurOptions.clientId("\u00a0AbC123\u2007"));
    }

    @Test
    public void rejectsAnythingButLettersAndDigits() {
        for (String id : new String[] {null, "", "   ", "abc-def", "abc def", "abc_def", "Client-ID abc", "é1", "ａｂｃ",
            "\u00a0", "abc\u00a0def"}) {
            assertNotNull(id, ImgurOptions.clientIdProblem(id));
            assertThrows(id, IllegalArgumentException.class, () -> ImgurOptions.clientId(id));
        }
    }
}
