/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 */

package app.morphe.extension.youtube.holdgesture;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class LauncherSlotsTest {
    private static final List<String> FIVE = List.of("lock", "loop", "frame", "later", "link");

    @Test
    public void onlyTheSlotsInUseAreOffered() {
        assertEquals(List.of("lock", "loop", "frame", "later"), LauncherSlots.resolve(FIVE, 4, a -> true));
        assertEquals(FIVE, LauncherSlots.resolve(FIVE, 5, a -> true));
    }

    @Test
    public void theCountIsKeptBetweenTheFewestAndTheMostSlots() {
        assertEquals(List.of("lock", "loop", "frame"), LauncherSlots.resolve(FIVE, 0, a -> true));
        assertEquals(List.of("lock", "loop", "frame"), LauncherSlots.resolve(FIVE, 2, a -> true));
        assertEquals(FIVE, LauncherSlots.resolve(FIVE, 9, a -> true));
    }

    @Test
    public void anActionThatCannotRunLeavesItsSlotEmpty() {
        // The third and fourth slots are what is left, and no other slot takes their place.
        assertEquals(List.of("lock", "frame", "later"),
                LauncherSlots.resolve(FIVE, 4, a -> !a.equals("loop")));
    }

    @Test
    public void anActionInTwoSlotsIsShownOnce() {
        final List<String> slots = List.of("lock", "loop", "lock", "loop", "link");
        assertEquals(List.of("lock", "loop", "link"), LauncherSlots.resolve(slots, 5, a -> true));
    }

    @Test
    public void nothingIsOfferedWhenNothingCanRun() {
        assertEquals(List.of(), LauncherSlots.resolve(FIVE, 5, a -> false));
    }

    @Test
    public void fewerSettingsThanSlotsAreNotAnError() {
        assertEquals(List.of("lock", "loop"), LauncherSlots.resolve(List.of("lock", "loop"), 5, a -> true));
        assertEquals(Arrays.asList("lock"), LauncherSlots.resolve(Arrays.asList("lock", null, null), 4, a -> true));
    }

    @Test
    public void theChoicesKeepWhatTheSlotIsSetTo() {
        final Set<String> available = Set.of("lock", "frame", "link");
        assertEquals(List.of("lock", "frame", "link"), LauncherSlots.choices(FIVE, "frame", available::contains));
        // A slot that is set to an action that cannot run still shows it as the picked one.
        assertEquals(List.of("lock", "loop", "frame", "link"),
                LauncherSlots.choices(FIVE, "loop", available::contains));
    }
}
