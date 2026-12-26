package app.template.extension.zalo.update;

import static org.junit.Assert.assertEquals;

import app.template.extension.zalo.update.MicroGPrompt.Kind;
import org.junit.Test;

public class MicroGPromptTest {
    @Test
    public void missing() {
        assertEquals(Kind.MISSING, MicroGPrompt.decide(false, false, null, null, null));
        assertEquals(Kind.MISSING, MicroGPrompt.decide(false, false, null, "8.0.0", null));
    }

    @Test
    public void oldIsOnlyRemindedOnceANewStableExists() {
        assertEquals(Kind.NONE, MicroGPrompt.decide(false, true, null, null, null));
        assertEquals(Kind.OLD, MicroGPrompt.decide(false, true, null, "8.0.0", null));
        assertEquals(Kind.OLD, MicroGPrompt.decide(false, true, null, "8.0.0", "8.0.0"));
    }

    @Test
    public void outdated() {
        assertEquals(Kind.OUTDATED, MicroGPrompt.decide(true, false, "8.0.0-dev.1", "8.0.0", null));
        assertEquals(Kind.OUTDATED, MicroGPrompt.decide(true, true, "8.0.0", "8.1.0", "8.0.1"));
        assertEquals(Kind.NONE, MicroGPrompt.decide(true, true, "8.0.0", "8.1.0", "8.1.0"));
        assertEquals(Kind.NONE, MicroGPrompt.decide(true, true, "8.0.0", "8.0.0", null));
        assertEquals(Kind.NONE, MicroGPrompt.decide(true, false, "8.1.0-dev.1", "8.0.0", null));
        assertEquals(Kind.NONE, MicroGPrompt.decide(true, false, null, "8.0.0", null));
        assertEquals(Kind.NONE, MicroGPrompt.decide(true, false, "8.0.0", null, null));
    }
}
