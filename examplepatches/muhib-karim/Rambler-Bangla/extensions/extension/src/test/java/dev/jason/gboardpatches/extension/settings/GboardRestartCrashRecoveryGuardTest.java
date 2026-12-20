package dev.jason.gboardpatches.extension.settings;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardRestartCrashRecoveryGuardTest {
    @Test public void prepareTemporarilyDisablesEnabledStockCleanupAndStoresMarker() {
        InMemoryPrefs stock = new InMemoryPrefs(); InMemoryPrefs patches = new InMemoryPrefs();
        stock.values.put(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY, Boolean.TRUE);
        assertTrue(GboardRestartCrashRecoveryGuard.prepare(stock, patches));
        assertEquals(Boolean.FALSE, stock.values.get(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY));
        assertEquals(Boolean.TRUE, patches.values.get(GboardRestartCrashRecoveryGuard.RESTORE_MARKER_KEY)); assertEquals(1, stock.getCommitCount());
        assertEquals(1, patches.getCommitCount());
    }
    @Test public void prepareLeavesDisabledStockCleanupUntouched() {
        InMemoryPrefs stock = new InMemoryPrefs(); InMemoryPrefs patches = new InMemoryPrefs();
        stock.values.put(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY, Boolean.FALSE);
        assertTrue(GboardRestartCrashRecoveryGuard.prepare(stock, patches));
        assertEquals(Boolean.FALSE, stock.values.get(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY));
        assertFalse(patches.values.containsKey(GboardRestartCrashRecoveryGuard.RESTORE_MARKER_KEY)); assertEquals(0, stock.getCommitCount());
        assertEquals(0, patches.getCommitCount());
    }
    @Test public void prepareCleansMarkerAndFailsWhenStockWriteFails() {
        InMemoryPrefs stock = new InMemoryPrefs(); InMemoryPrefs patches = new InMemoryPrefs();
        stock.values.put(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY, Boolean.TRUE); stock.setFailNextCommit(true);
        assertFalse(GboardRestartCrashRecoveryGuard.prepare(stock, patches));
        assertEquals(Boolean.TRUE, stock.values.get(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY));
        assertFalse(patches.values.containsKey(GboardRestartCrashRecoveryGuard.RESTORE_MARKER_KEY)); assertEquals(2, stock.getCommitCount());
        assertEquals(2, patches.getCommitCount());
    }
    @Test public void restoreEnablesStockCleanupBeforeRemovingPendingMarker() {
        InMemoryPrefs stock = new InMemoryPrefs(); InMemoryPrefs patches = new InMemoryPrefs();
        stock.values.put(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY, Boolean.FALSE);
        patches.values.put(GboardRestartCrashRecoveryGuard.RESTORE_MARKER_KEY, Boolean.TRUE);
        assertTrue(GboardRestartCrashRecoveryGuard.restoreIfPending(stock, patches));
        assertEquals(Boolean.TRUE, stock.values.get(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY));
        assertFalse(patches.values.containsKey(GboardRestartCrashRecoveryGuard.RESTORE_MARKER_KEY)); assertEquals(1, stock.getCommitCount());
        assertEquals(1, patches.getCommitCount());
    }
    @Test public void restoreRetainsMarkerWhenStockWriteFails() {
        InMemoryPrefs stock = new InMemoryPrefs(); InMemoryPrefs patches = new InMemoryPrefs();
        stock.values.put(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY, Boolean.FALSE);
        patches.values.put(GboardRestartCrashRecoveryGuard.RESTORE_MARKER_KEY, Boolean.TRUE); stock.setFailNextCommit(true);
        assertFalse(GboardRestartCrashRecoveryGuard.restoreIfPending(stock, patches));
        assertEquals(Boolean.FALSE, stock.values.get(GboardRestartCrashRecoveryGuard.STOCK_CLEAN_FLAG_KEY));
        assertEquals(Boolean.TRUE, patches.values.get(GboardRestartCrashRecoveryGuard.RESTORE_MARKER_KEY)); assertEquals(1, stock.getCommitCount());
        assertEquals(0, patches.getCommitCount());
    }
}
