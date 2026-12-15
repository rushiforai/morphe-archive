package app.morphed.extension.twitch.unlock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Servers found too slow are left alone ten minutes; the time left is said in minutes. */
public class SlowServersTest {
    @Test
    public void aSlowServerIsLeftAloneForItsTime() {
        SlowServers slow = new SlowServers();
        slow.mark("a", 0);
        assertTrue(slow.isSlow("a", 1_000));
        assertFalse(slow.isSlow("b", 1_000));
        assertEquals(SlowServers.KEPT_MS - 1_000, slow.leftMs(1_000));
        assertFalse(slow.isSlow("a", SlowServers.KEPT_MS));
        assertEquals(0, slow.leftMs(SlowServers.KEPT_MS));
    }

    @Test
    public void forgottenWhenReplacedOrCleared() {
        SlowServers slow = new SlowServers();
        slow.mark("a", 0);
        slow.mark("b", 0);
        slow.forget("a");
        assertFalse(slow.isSlow("a", 1));
        slow.clear();
        assertFalse(slow.isSlow("b", 1));
    }

    @Test
    public void minutesAreSaidPlainly() {
        assertEquals("10 minutes", QualityUnlock.minutes(SlowServers.KEPT_MS));
        assertEquals("a minute", QualityUnlock.minutes(20_000));
        assertEquals("2 minutes", QualityUnlock.minutes(100_000));
    }
}
