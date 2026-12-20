package dev.jason.gboardpatches.extension.longpressquickactions;

import java.util.Objects;

/** Terminal ownership and editor dispatch for one globe drag. */
final class GboardGlobeDragSession {
    final int id; Object tracker; final GboardGlobeDragGestureState state;
    private final ShortcutExecutor shortcutExecutor; private Object replayGestureTracker; private GboardGlobeDragPort.TargetSignal claimedTarget;

    GboardGlobeDragSession(int id, Object tracker, ShortcutExecutor executor, long graceMs) {
        this.id = id; this.tracker = tracker; this.shortcutExecutor = executor; this.state = new GboardGlobeDragGestureState(graceMs);
    }

    CommitResult commitClaimedTarget(long now) {
        CommitResult res = commitTarget(claimedTarget == null ? null : claimedTarget.shortcut, now);
        replayGestureTracker = null; return res;
    }

    boolean hasActionableClaim() { return state.canCommitClaimedTargetOnPointerFinish() && claimedTarget != null && claimedTarget.shortcut != null; }
    void onGlobeOwner() { state.onGlobeOwner(); claimedTarget = null; }
    void claimTarget(GboardGlobeDragPort.TargetSignal target) { claimedTarget = target; state.onTargetOwner(target == null ? null : target.shortcut); }

    GboardEditingShortcutPolicy.Shortcut resolveTerminalShortcut(GboardGlobeDragPort.TargetSignal terminal) {
        if (!state.hasClaimedTarget() || (claimedTarget != null && claimedTarget.shortcut == null && !claimedTarget.terminalCandidate)) {
            return terminal == null ? null : terminal.shortcut;
        }
        return sameKeyIdentity(claimedTarget, terminal) && claimedTarget != null ? claimedTarget.shortcut : null;
    }

    CommitResult commitTarget(GboardEditingShortcutPolicy.Shortcut shortcut, long now) {
        boolean ok = false; Throwable fail = null; Object termTracker = state.isActive() ? tracker : null;
        try { if (shortcut != null && shortcutExecutor != null) ok = shortcutExecutor.perform(shortcut); }
        catch (Throwable t) { fail = t; }
        finally { state.onTerminalConsumed(now); replayGestureTracker = termTracker; tracker = null; claimedTarget = null; }
        return new CommitResult(true, ok, shortcut, fail);
    }

    boolean shouldConsumeGestureReplay(Object candidate, long now) { return candidate != null && candidate == replayGestureTracker && state.isAwaitingReplay(now); }

    void onPointerFinish(Object pt, long now) {
        if (replayGestureTracker == pt) replayGestureTracker = null;
        state.onPointerFinish(now); tracker = null;
    }

    boolean retainAcrossPointerCleanup(Object pt, long now) {
        if (state.isAwaitingTerminal(now)) { tracker = null; return true; }
        if (state.isAwaitingReplay(now)) { onPointerFinish(pt, now); return true; }
        return false;
    }

    void abort() { state.onReplayConsumed(); replayGestureTracker = null; tracker = null; claimedTarget = null; }
    void failClosed(long now) { state.onFailure(now); claimedTarget = null; if (!state.isFailedActive()) { replayGestureTracker = null; tracker = null; } }

    private static boolean sameKeyIdentity(GboardGlobeDragPort.TargetSignal a, GboardGlobeDragPort.TargetSignal b) {
        if (a == null || b == null || a.keyId != b.keyId) return false;
        return ((a.metadataIdentity != null && a.metadataIdentity == b.metadataIdentity)
                || (a.claimIdentity != null && a.claimIdentity.equals(b.claimIdentity))) && Objects.equals(a.pressText, b.pressText);
    }

    interface ShortcutExecutor { boolean perform(GboardEditingShortcutPolicy.Shortcut shortcut) throws Throwable; }

    static final class CommitResult {
        final boolean consumed, actionSucceeded; final GboardEditingShortcutPolicy.Shortcut shortcut; final Throwable failure;
        CommitResult(boolean consumed, boolean actionSucceeded, GboardEditingShortcutPolicy.Shortcut shortcut, Throwable failure) {
            this.consumed = consumed; this.actionSucceeded = actionSucceeded; this.shortcut = shortcut; this.failure = failure;
        }
    }
}
