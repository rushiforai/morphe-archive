package app.morphe.extension.swiftkey.mods.gestures;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class GestureZoneTest {

    @Test
    public void jsonRoundtripPreservesZonesAndNormalizesFields() {
        GestureZone z1 = new GestureZone(
                1, "Left Edge", true,
                0.0f, 0.1f, 0.25f, 0.9f,
                GestureZone.ACTION_SELECT_ALL,
                GestureZone.ACTION_COPY,
                GestureZone.ACTION_PASTE
        );
        GestureZone z2 = new GestureZone(
                2, "Right Edge", false,
                0.75f, 0.2f, 1.0f, 0.8f,
                GestureZone.ACTION_UNDO,
                GestureZone.ACTION_REDO,
                GestureZone.ACTION_HIDE_KEYBOARD
        );

        String json = GestureZone.toJsonArray(Arrays.asList(z1, z2));
        List<GestureZone> restored = GestureZone.fromJsonArray(json);

        assertEquals(2, restored.size());

        GestureZone r1 = restored.get(0);
        assertEquals(1, r1.id);
        assertEquals("Left Edge", r1.name);
        assertTrue(r1.enabled);
        assertEquals(0.0f, r1.left, 0.0001f);
        assertEquals(0.1f, r1.top, 0.0001f);
        assertEquals(0.25f, r1.right, 0.0001f);
        assertEquals(0.9f, r1.bottom, 0.0001f);
        assertEquals(GestureZone.ACTION_SELECT_ALL, r1.holdAction);
        assertEquals(GestureZone.ACTION_COPY, r1.swipeUpAction);
        assertEquals(GestureZone.ACTION_PASTE, r1.swipeDownAction);

        GestureZone r2 = restored.get(1);
        assertEquals(2, r2.id);
        assertEquals("Right Edge", r2.name);
        assertFalse(r2.enabled);
        assertEquals(0.75f, r2.left, 0.0001f);
        assertEquals(0.2f, r2.top, 0.0001f);
        assertEquals(1.0f, r2.right, 0.0001f);
        assertEquals(0.8f, r2.bottom, 0.0001f);
        assertEquals(GestureZone.ACTION_UNDO, r2.holdAction);
        assertEquals(GestureZone.ACTION_REDO, r2.swipeUpAction);
        assertEquals(GestureZone.ACTION_HIDE_KEYBOARD, r2.swipeDownAction);
    }

    @Test
    public void emptyAndNullListHandling() {
        assertEquals("[]", GestureZone.toJsonArray(Collections.emptyList()));
        assertEquals("[]", GestureZone.toJsonArray(null));
        assertTrue(GestureZone.fromJsonArray("[]").isEmpty());
        assertTrue(GestureZone.fromJsonArray("").isEmpty());
        assertTrue(GestureZone.fromJsonArray("   ").isEmpty());
        assertTrue(GestureZone.fromJsonArray(null).isEmpty());
    }

    @Test
    public void malformedJsonReturnsEmptyListSafely() {
        assertTrue(GestureZone.fromJsonArray("{not an array}").isEmpty());
        assertTrue(GestureZone.fromJsonArray("[{broken json").isEmpty());
        assertTrue(GestureZone.fromJsonArray("not json at all").isEmpty());
        assertTrue(GestureZone.fromJsonArray("[123, \"str\", null]").isEmpty());
    }

    @Test
    public void allElevenActionsHaveUniqueIdsAndNonEmptyLocalizedNames() {
        assertEquals(11, GestureZone.ALL_ACTIONS.length);

        Set<String> seen = new HashSet<>();
        for (String action : GestureZone.ALL_ACTIONS) {
            assertNotNull(action);
            assertFalse(action.trim().isEmpty());
            assertTrue("Duplicate action id: " + action, seen.add(action));
            assertEquals(action, GestureZone.normalizeAction(action));

            String label = GestureZone.localizedActionName(action);
            assertNotNull("Localized name is null for " + action, label);
            assertFalse("Localized name is empty for " + action, label.trim().isEmpty());
        }

        assertEquals(GestureZone.ACTION_NONE, GestureZone.normalizeAction(null));
        assertEquals(GestureZone.ACTION_NONE, GestureZone.normalizeAction("UNKNOWN_ACTION"));
        String fallbackLabel = GestureZone.localizedActionName("UNKNOWN_ACTION");
        assertNotNull(fallbackLabel);
        assertFalse(fallbackLabel.trim().isEmpty());
    }
}
