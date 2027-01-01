package app.voidhack.extension.applemusic.smartplaylist;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistPinPolicy.*;
import static org.junit.Assert.*;

public class SmartPlaylistPinsTest {
    private static final String A = PREFIX + "a", B = PREFIX + "b", C = PREFIX + "c";

    @Test public void fnvIdsAreStableNegativeAndDistinct() {
        assertEquals(-0x2f63dc4c8601ec8cL, syntheticPid("a"));
        Set<Long> seen = new HashSet<>();
        for (int i = 0; i < 10000; i++) {
            String id = "曲" + i;
            long pid = syntheticPid(id);
            assertTrue(pid < 0 && pid != Long.MIN_VALUE);
            assertEquals(pid, syntheticPid(id));
            assertTrue(seen.add(pid));
        }
    }

    @Test public void onlyNonemptyPrefixedIdsRepresentRules() {
        assertNull(ruleIdFromPrefixed(null));
        assertNull(ruleIdFromPrefixed(PREFIX));
        assertNull(ruleIdFromPrefixed("native:" + A));
        assertEquals("a", ruleIdFromPrefixed(A));
        assertEquals(List.of("b", "a"), extractLocalOrder(Arrays.asList(null, "42", B, A, B, PREFIX)));
    }

    @Test public void limitsIncludeNativePinsButNeverBlockUnpin() {
        assertTrue(canPinMore(3, 2, false));
        assertFalse(canPinMore(4, 2, false));
        assertFalse(canPinMore(0, 7, false));
        assertTrue(canPinMore(6, 1, true));
        assertEquals(List.of("1", "2", A), mergePinned(List.of("1", "2"), List.of(A, B), 3));
        assertEquals(List.of("1", "2"), mergePinned(List.of("1", "2"), List.of(A), 2));
    }

    @Test public void onlyNativeReordersOrMembershipChangesRequirePersistence() {
        List<String> original = List.of("1", A, "2", B);
        assertTrue(hasSameNativeSequence(original, List.of(B, "1", "2", C)));
        assertTrue(hasSameNativeSequence(List.of(A), List.of()));
        assertFalse(hasSameNativeSequence(original, List.of("2", "1", A)));
        assertFalse(hasSameNativeSequence(original, List.of("1", A)));
        assertFalse(hasSameNativeSequence(original, List.of("1", "3")));
    }

    @Test public void mergeRefreshesDraggedItemsAndDropsStaleAndDuplicatePins() {
        String fresh = new String(B);
        List<String> result = mergeWithReorderedOrder(List.of(B, "1", C, B, "2"), List.of(A, fresh), id -> id);
        assertEquals(List.of(B, "1", "2", A), result);
        assertSame(fresh, result.get(0));
        assertEquals(List.of("1", A, B), mergeWithReorderedOrder(List.of("1"), List.of(A, B), id -> id));
    }

    @Test public void storeRefreshPropagatesOrderAcrossScreensAndPreservesNativeSlots() {
        assertEquals(List.of(B, "1", A, "2"), refreshPinned(List.of(A, "1", B, "2"), List.of(B, A), id -> id));
        assertEquals(List.of("1", B, "2"), refreshPinned(List.of(A, "1", B, "2"), List.of(B), id -> id));
        assertEquals(List.of("1", "2"), refreshPinned(List.of(A, "1", B, "2"), List.of(), id -> id));
    }

    @Test public void nativePinsRetainPriorityWhenRestoredPinsOverflow() {
        assertEquals(List.of(B, "1", "2", "3", "4", "5"), mergeWithReorderedOrder(
                List.of(B, A, "1", "2", "3", "4", "5"), List.of(A, B, C), id -> id));
    }

    @Test public void mixedNativeAndLocalLayoutSurvivesReloadOrder() {
        List<String> incoming = List.of("a", "b");
        List<String> local = List.of(A, B);
        assertEquals(List.of("a", A, "b", B), mergeWithLayout(incoming, local,
                List.of("native:a", A, "native:b", B), id -> id));
        assertEquals(List.of("b", B, "a", A), mergeWithLayout(incoming, local,
                List.of("native:b", B, "native:a", A), id -> id));
    }
}
