package io.github.sabopura.violatv.fix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** Play's answer: "available" read as "not available" while on, every other answer as Play gave it. */
public class UpdatePromptsTest {
    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    @Test
    public void onAnUpdateReadsAsNone() {
        assertEquals(UpdatePrompts.NOT_AVAILABLE, UpdatePrompts.availability(UpdatePrompts.AVAILABLE));
    }

    @Test
    public void onOtherAnswersAreLeftAsTheyWere() {
        for (int answer : new int[] {0, 1, 3}) assertEquals(answer, UpdatePrompts.availability(answer));
    }

    @Test
    public void offPlaysAnswerStands() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.FIX_UPDATE_PROMPTS] = false;
        switches(values);
        assertEquals(UpdatePrompts.AVAILABLE, UpdatePrompts.availability(UpdatePrompts.AVAILABLE));
    }

    @Test
    public void aFailureLetsPlaysAnswerStand() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.FIX_UPDATE_PROMPTS));
        assertEquals(UpdatePrompts.AVAILABLE, UpdatePrompts.availability(UpdatePrompts.AVAILABLE));
        assertTrue(Guard.failed(Features.FIX_UPDATE_PROMPTS));
    }
}
