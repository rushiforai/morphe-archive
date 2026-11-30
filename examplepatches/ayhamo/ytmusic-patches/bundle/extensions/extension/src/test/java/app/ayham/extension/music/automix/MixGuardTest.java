package app.ayham.extension.music.automix;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** best-mix.md rule 1: Best Mix and Restore wait while a mix is built, not only once it is armed (audit of 15fd97f). */
public class MixGuardTest {

    @Test
    public void aMixBeingBuiltHoldsTheQueue() {
        int was = Automix.building;
        try {
            Automix.building = 0;
            assertFalse(QueueOrder.mixPlaying());
            // cur > B is being built: no engine yet, so mixing() is false
            Automix.building = 1;
            assertFalse(Automix.mixing());
            assertTrue(QueueOrder.mixPlaying());
            Automix.building = 0;
            assertFalse(QueueOrder.mixPlaying());
        } finally {
            Automix.building = was;
        }
    }
}
