package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** "Can Engage be used": no while on; Twitch's answer, or the suspension marker, otherwise. */
public class EngageTest extends Switches.TestCase {
    private static final Object SUSPENDED = new Object();

    @Test
    public void onTheAnswerIsNo() {
        assertEquals(Boolean.FALSE, Engage.available(Boolean.TRUE));
        assertEquals(Boolean.FALSE, Engage.available(Boolean.FALSE));
    }

    @Test
    public void aSuspensionGoesThrough() {
        assertSame(SUSPENDED, Engage.available(SUSPENDED));
        assertSame(null, Engage.available(null));
    }

    @Test
    public void offTwitchAnswers() {
        Switches.defaultsWithOff(Features.PRIVACY_ENGAGE);
        assertEquals(Boolean.TRUE, Engage.available(Boolean.TRUE));
    }

    @Test
    public void aFailureLetsTwitchAnswer() {
        Switches.truncateAt(Features.PRIVACY_ENGAGE);
        assertEquals(Boolean.TRUE, Engage.available(Boolean.TRUE));
        assertTrue(Guard.failed(Features.PRIVACY_ENGAGE));
        Switches.replace(Features.DEFAULT_ON.clone());
        assertEquals(Boolean.TRUE, Engage.available(Boolean.TRUE));
    }
}
