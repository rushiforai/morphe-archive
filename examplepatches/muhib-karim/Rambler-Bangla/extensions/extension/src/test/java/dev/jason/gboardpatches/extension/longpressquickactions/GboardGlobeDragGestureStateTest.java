package dev.jason.gboardpatches.extension.longpressquickactions;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardGlobeDragGestureStateTest {
    private static final long GRACE_MS = 750L;
    @Test public void targetLongPressDoesNotReleaseOwnershipWhileFingerIsDown() {
        GboardGlobeDragGestureState state = new GboardGlobeDragGestureState(GRACE_MS);
        state.onTargetOwner(GboardEditingShortcutPolicy.Shortcut.SELECT_ALL); state.onTargetLongPress(); assertTrue(state.isActive());
        assertTrue(state.hasClaimedTarget()); assertSame(GboardEditingShortcutPolicy.Shortcut.SELECT_ALL, state.targetShortcut());
        assertFalse(state.expire(10_000L));
    }
    @Test public void finishTerminalAndReplayOwnTheCompleteReleaseSequence() {
        GboardGlobeDragGestureState state = new GboardGlobeDragGestureState(GRACE_MS); state.onPointerFinish(10_000L);
        assertTrue(state.isAwaitingTerminal(10_500L)); state.onTerminalConsumed(10_500L); assertTrue(state.isAwaitingReplay(11_000L));
        state.onReplayConsumed(); assertTrue(state.isComplete());
    }
    @Test public void invalidTargetIsClaimedAsNoOpAndReturningToGlobeClearsIt() {
        GboardGlobeDragGestureState state = new GboardGlobeDragGestureState(GRACE_MS); state.onTargetOwner(null); assertTrue(state.hasClaimedTarget());
        assertNull(state.targetShortcut()); state.onGlobeOwner(); assertFalse(state.hasClaimedTarget());
    }
    @Test public void finishBeforeCyrillicPointerOwnerStillAdmitsLateTargetClaim() {
        GboardGlobeDragGestureState state = new GboardGlobeDragGestureState(GRACE_MS); state.onPointerFinish(2_000L);
        assertTrue(state.isAwaitingTerminal(2_100L)); state.onTargetOwner(GboardEditingShortcutPolicy.Shortcut.SELECT_ALL);
        assertTrue(state.hasClaimedTarget()); assertSame(GboardEditingShortcutPolicy.Shortcut.SELECT_ALL, state.targetShortcut());
        assertFalse(state.canCommitClaimedTargetOnPointerFinish());
    }
    @Test public void failedActiveOwnershipWaitsForPointerFinish() {
        GboardGlobeDragGestureState state = new GboardGlobeDragGestureState(GRACE_MS); state.onFailure(1_000L); assertTrue(state.isFailedActive());
        assertTrue(state.ownsPointer()); assertFalse(state.expire(100_000L)); state.onPointerFinish(100_000L);
        assertTrue(state.isAwaitingReplay(100_500L));
    }
}
