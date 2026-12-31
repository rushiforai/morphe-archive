package io.github.sabopura.violatv.fix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Play's answer: "available" read as "not available" while on, every other answer as Play gave it. */
public class UpdatePromptsTest extends Switches.TestCase {
    @Test
    public void onAnUpdateReadsAsNone() {
        assertEquals(UpdatePrompts.NOT_AVAILABLE, UpdatePrompts.availability(UpdatePrompts.AVAILABLE));
    }

    @Test
    public void onOtherAnswersAreLeftAsTheyWere() {
        for (int answer : new int[] {0, 1, 3}) assertEquals(answer, UpdatePrompts.availability(answer));
    }

    @Test
    public void offPlaysAnswerStands() {
        Switches.defaultsWithOff(Features.FIX_UPDATE_PROMPTS);
        assertEquals(UpdatePrompts.AVAILABLE, UpdatePrompts.availability(UpdatePrompts.AVAILABLE));
    }

    @Test
    public void aFailureLetsPlaysAnswerStand() {
        Switches.truncateAt(Features.FIX_UPDATE_PROMPTS);
        assertEquals(UpdatePrompts.AVAILABLE, UpdatePrompts.availability(UpdatePrompts.AVAILABLE));
        assertTrue(Guard.failed(Features.FIX_UPDATE_PROMPTS));
    }
}
