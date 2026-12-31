package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class EaseGlareTest {
    @Test
    public void theShadeReachesEveryTargetWithoutGoingPastIt() {
        for (int from = 0; from <= 255; from++)
            for (int target = 0; target <= 255; target++) {
                int at = from;
                for (int step = 0; step < 100 && at != target; step++) {
                    int next = PlayerScreen.easeGlare(at, target);
                    assertTrue(from + " to " + target + ": past it at " + next,
                            next >= Math.min(at, target) && next <= Math.max(at, target));
                    at = next;
                }
                assertEquals("from " + from, target, at);
            }
    }
}
