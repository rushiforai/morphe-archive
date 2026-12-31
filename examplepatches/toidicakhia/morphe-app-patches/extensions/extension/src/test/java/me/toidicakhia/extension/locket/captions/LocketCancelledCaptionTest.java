package me.toidicakhia.extension.locket.captions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LocketCancelledCaptionTest {
    private final LocketCancelledCaption slot = new LocketCancelledCaption();

    @Test void preservesTextOnce() {
        String text = "  café\n東京  ";
        slot.save(text);
        assertEquals(text, slot.take(""));
        assertEquals("", slot.take(""));
    }

    @Test void latestDiscardWins() {
        slot.save("first");
        slot.save("second");
        assertEquals("second", slot.take(null));
        slot.save("");
        assertEquals("", slot.take(""));
    }

    @Test void blankDiscardReplacesOldText() {
        for (String blank : new String[]{null, "", " \t\n", "\u2003\u00a0"}) {
            slot.save("old");
            slot.save(blank);
            assertNull(slot.take(null));
        }
    }

    @Test void existingTextConsumesPending() {
        slot.save("old");
        assertEquals("new", slot.take("new"));
        assertEquals("", slot.take(""));
    }

    @Test void sessionsAreIndependent() {
        slot.save("private");
        assertEquals("", new LocketCancelledCaption().take(""));
        slot.clear();
        assertNull(slot.take(null));
    }
}
