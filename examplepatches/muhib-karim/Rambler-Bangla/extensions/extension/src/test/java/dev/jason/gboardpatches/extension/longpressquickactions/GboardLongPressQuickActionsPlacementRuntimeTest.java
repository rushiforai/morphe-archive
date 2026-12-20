package dev.jason.gboardpatches.extension.longpressquickactions;
import org.junit.*;
import java.util.*;
import static org.junit.Assert.*;
public final class GboardLongPressQuickActionsPlacementRuntimeTest {
    @After public void clearSettings() { GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest(); }
    @Test public void placementChangeRebuildsOnceAndReusesTheMatchingCache() {
        RecordingPatcher patcher = new RecordingPatcher(); Object original = new Object(); setPlacement(true);
        Patched first = (Patched) patch(patcher, original); assertTrue(first.shortcutFirst); assertSame(original, first.original);
        assertSame(first, patch(patcher, original)); assertSame(first, patch(patcher, first)); assertEquals(1, patcher.inserted.size());
        setPlacement(false); Patched last = (Patched) patch(patcher, first); assertFalse(last.shortcutFirst); assertSame(original, last.original);
        assertSame(last, patch(patcher, original)); assertEquals(2, patcher.inserted.size()); setPlacement(true);
        Patched firstAgain = (Patched) patch(patcher, last); assertTrue(firstAgain.shortcutFirst); assertSame(original, firstAgain.original);
        assertEquals(3, patcher.inserted.size());
    }
    @Test public void disablingRestoresOriginalForEitherPlacement() {
        RecordingPatcher patcher = new RecordingPatcher(); Object original = new Object(); setPlacement(false); Object patched = patch(patcher, original);
        GboardLongPressQuickActionsRuntimeSettings.setOverrideForTest(false, false, false, true); assertSame(original, patch(patcher, patched));
        assertSame(original, patch(patcher, original)); assertEquals(1, patcher.inserted.size());
    }
    @Test public void failedInsertKeepsStockMetadataAndIsNotRetriedAfterPlacementChange() {
        RecordingPatcher patcher = new RecordingPatcher(); patcher.returnNull = true; Object original = new Object(); setPlacement(true);
        assertSame(original, patch(patcher, original)); setPlacement(false); assertSame(original, patch(patcher, original));
        assertEquals(1, patcher.inserted.size());
    }
    @Test public void patcherFailureDuringPlacementSwitchRestoresStockMetadataWithoutThrowing() {
        RecordingPatcher patcher = new RecordingPatcher(); Object original = new Object(); setPlacement(true);
        Object patchedFirst = patch(patcher, original); assertNotSame(original, patchedFirst); setPlacement(false); patcher.throwOnPatch = true;
        assertSame(original, patch(patcher, patchedFirst)); assertEquals(2, patcher.inserted.size()); assertSame(original, patch(patcher, original));
        assertEquals(2, patcher.inserted.size());
    }
    private static Object patch(RecordingPatcher patcher, Object metadata) {
        return GboardLongPressQuickActionsRuntime.maybePatchMetadataWithPatcher(metadata, patcher);
    }
    private static void setPlacement(boolean shortcutFirst) {
        GboardLongPressQuickActionsRuntimeSettings.setOverrideForTest(true, false, false, shortcutFirst);
    }
    private static final class Patched {
        final Object original; final boolean shortcutFirst;
        Patched(Object original, boolean shortcutFirst) { this.original = original; this.shortcutFirst = shortcutFirst; }
    }
    private static final class RecordingPatcher implements GboardLongPressQuickActionsRuntime.MetadataPatcher {
        final List<Boolean> inserted = new ArrayList<>(); boolean returnNull; boolean throwOnPatch;
        @Override public Object patch(Object metadata, boolean shortcutFirst) {
            inserted.add(shortcutFirst);
            if (throwOnPatch) { throw new IllegalStateException("metadata insert failed"); }
            return returnNull ? null : new Patched(metadata, shortcutFirst);
        }
    }
}
