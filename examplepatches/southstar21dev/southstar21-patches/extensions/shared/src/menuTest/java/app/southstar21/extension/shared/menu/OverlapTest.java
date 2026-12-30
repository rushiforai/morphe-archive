package app.southstar21.extension.shared.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class OverlapTest {
    private static Overlap one(Overlap.State state) {
        return new Overlap("Theirs", "What").state(state, "On");
    }

    @Test
    public void onlyWhatClashesNowCounts() {
        assertEquals(1, Overlap.clashing(Arrays.asList(one(Overlap.State.CLEAR), one(Overlap.State.SETTLED),
                one(Overlap.State.CLASHING))));
        assertEquals(0, Overlap.clashing(null));
    }

    @Test
    public void allOffNeedsAnActionForEveryClash() {
        Overlap settled = one(Overlap.State.CLASHING).action("Turn off", false, () -> {
        });
        assertTrue(Overlap.allHaveAction(Arrays.asList(settled, one(Overlap.State.SETTLED))));
        assertFalse(Overlap.allHaveAction(Arrays.asList(settled, one(Overlap.State.CLASHING))));
    }
}
