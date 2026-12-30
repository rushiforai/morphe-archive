package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The list of gestures handed to the keyboard. */
public class SwipeGesturesTest {
    private static List<String> plan(Map<String, ?> picked, boolean defaults) {
        List<String> plan = new ArrayList<>();
        for (String[] gesture : SwipeGestures.plan(picked, defaults)) plan.add(String.join(" ", gesture));
        return plan;
    }

    @Test
    public void nothingPickedHandsNothingOver() {
        assertTrue(plan(Collections.emptyMap(), true).isEmpty());
        assertTrue(plan(Collections.emptyMap(), false).isEmpty());
    }

    @Test
    public void anUnknownChoiceCountsAsNone() {
        Map<String, Object> picked = new HashMap<>();
        picked.put("TWO_FINGER_LEFT", "HEADER_TOGGLE");
        picked.put("TWO_FINGER_UP", 3);
        picked.put("ONE_FINGER_UP", "COPY");
        assertTrue(plan(picked, true).isEmpty());
    }

    /** A handed over list replaces the keyboard's own two, so the ones without a choice are in it. */
    @Test
    public void theKeyboardsOwnTwoStayUntilTheyAreChanged() {
        assertEquals(List.of("TWO_FINGER LEFT UNDO", "TWO_FINGER RIGHT REDO", "TWO_FINGER UP PASTE"),
                plan(Map.of("TWO_FINGER_UP", "PASTE"), true));
        assertEquals(List.of("TWO_FINGER LEFT COPY", "TWO_FINGER RIGHT REDO", "THREE_FINGER DOWN EMOJI"),
                plan(Map.of("TWO_FINGER_LEFT", "COPY", "THREE_FINGER_DOWN", "EMOJI"), true));
    }

    /** While swipe typing is on the keyboard has no gestures of its own, and none are added. */
    @Test
    public void whereTheKeyboardHasNoneOnlyThePickedOnesAreThere() {
        assertEquals(List.of("THREE_FINGER LEFT UNDO"), plan(Map.of("THREE_FINGER_LEFT", "UNDO"), false));
        assertNull(SwipeGestures.stock("THREE_FINGER", "LEFT"));
        assertNull(SwipeGestures.stock("TWO_FINGER", "UP"));
    }

    @Test
    public void everyActionIsOfferedOnceWithItsOwnName() {
        Set<String> actions = new HashSet<>(), names = new HashSet<>();
        for (String[] action : SwipeGestures.ACTIONS) {
            assertTrue(action[0], actions.add(action[0]));
            assertTrue(action[1], names.add(action[1]));
            assertEquals(action[1], SwipeGestures.label(action[0]));
        }
        // Can hide the toolbar for good, or is missing on many phones.
        for (String left : new String[] {"HEADER_TOGGLE", "NONE", "WRITING_ASSIST", "TRANSLATION", "VOICE_INPUT"}) assertNull(SwipeGestures.label(left));
    }
}
