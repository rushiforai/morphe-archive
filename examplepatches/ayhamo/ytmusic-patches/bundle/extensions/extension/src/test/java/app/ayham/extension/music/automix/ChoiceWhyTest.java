package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** The overview's note on why the loop mix or the blend plays (after ■ in Vaina Loca's loop mix, phone, 2026-11-29). */
public class ChoiceWhyTest {
    @Test
    public void aLoopTooCloseSaysSo() {
        assertEquals("the loop mix starts at 159.5 s, too soon from here", Automix.choiceWhy(false, false, 159.512));
        assertEquals("the loop mix starts at 159.5 s, too soon from here", Automix.choiceWhy(true, false, 159.512));
    }

    @Test
    public void aLoopThatPlaysOnlySaysItWasPicked() {
        assertEquals("Loop picked for these two", Automix.choiceWhy(true, true, 159.512));
        assertNull(Automix.choiceWhy(false, true, 159.512));
    }
}
