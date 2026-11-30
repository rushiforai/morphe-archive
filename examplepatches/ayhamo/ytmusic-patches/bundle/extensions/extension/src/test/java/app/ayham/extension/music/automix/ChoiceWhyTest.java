package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * The overview note under a blend that plays because the chosen loop mix's loop is too close or
 * passed (after ■ in Vaina Loca's loop mix, phone, 2026-11-29): it read "Blend: loop 0.2403 vs blend
 * 0.1705 (the blend needs 0.02 more)", the scores that chose the loop.
 */
public class ChoiceWhyTest {
    private static final String SCORES = "loop 0.2403 vs blend 0.1705 (the blend needs 0.02 more)";

    @Test
    public void aLoopTooCloseSaysSo() {
        assertEquals("the loop mix starts at 159.5 s, too soon from here",
                Automix.choiceWhy(new Planner.Choice(true, SCORES), false, 159.512));
        assertEquals("the loop mix starts at 159.5 s, too soon from here",
                Automix.choiceWhy(Planner.Choice.picked(true), false, 159.512));
    }

    @Test
    public void otherwiseTheChoicesOwnWhy() {
        assertEquals(SCORES, Automix.choiceWhy(new Planner.Choice(true, SCORES), true, 159.512));
        String blendWins = "loop 0.1600 vs blend 0.2000 (the blend needs 0.02 more)";
        assertEquals(blendWins, Automix.choiceWhy(new Planner.Choice(false, blendWins), false, 159.512));
    }
}
