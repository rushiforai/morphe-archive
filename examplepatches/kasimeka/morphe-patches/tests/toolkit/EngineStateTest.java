import app.morphe.extension.shared.patches.toolkit.EngineState;
import app.morphe.extension.shared.patches.toolkit.EngineState.Event;
import app.morphe.extension.shared.patches.toolkit.EngineState.Outcome;
import app.morphe.extension.shared.patches.toolkit.SessionPhase;
import app.morphe.extension.shared.patches.toolkit.StopRequest;

public final class EngineStateTest {
    private static int checks = 0;

    private static final EngineState IDLE = EngineState.Idle.INSTANCE;
    private static final EngineState RUNNING = EngineState.Running.INSTANCE;
    private static final EngineState WAITING = EngineState.WaitingForNetwork.INSTANCE;

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) throw new AssertionError(msg);
    }

    private static EngineState run(EngineState state, Event... events) {
        EngineState s = state;
        for (Event e : events) s = EngineState.next(s, e);
        return s;
    }

    private static void eq(Object expected, Object actual, String what) {
        check(expected.equals(actual), what + ": expected " + expected + ", got " + actual);
    }

    public static void main(String[] args) {
        Event start = Event.Start.INSTANCE;
        Event cancel = Event.Cancel.INSTANCE;
        Event replace = Event.Replace.INSTANCE;
        Event clear = Event.ClearStop.INSTANCE;
        Event lost = Event.NetworkLost.INSTANCE;
        Event back = Event.NetworkBack.INSTANCE;
        Event ended = Event.LoopEnded.INSTANCE;
        Event pause = new Event.Pause("User paused");

        // A run that ends on its own completes.
        EngineState done = run(IDLE, start, ended);
        eq(IDLE, done, "start then end");
        eq(Outcome.Completed.INSTANCE, EngineState.outcome(run(IDLE, start)), "outcome of a running loop");
        check(EngineState.statusNote(RUNNING) == null, "running has no note");

        // Start is refused while a loop runs, stopping or not.
        eq(RUNNING, run(RUNNING, start), "start while running");
        EngineState stoppingPause = run(RUNNING, pause);
        eq(new EngineState.Stopping(new StopRequest.Pause("User paused")), stoppingPause, "pause while running");
        eq(stoppingPause, run(stoppingPause, start), "start while stopping");
        check(EngineState.runsLoop(stoppingPause) && EngineState.stopRequested(stoppingPause), "stopping flags");

        // Pause: the reason is the banner and the paused phase's reason.
        EngineState paused = run(stoppingPause, ended);
        eq(new EngineState.Stopped(new StopRequest.Pause("User paused")), paused, "pause then end");
        eq(new SessionPhase.Paused("User paused"), EngineState.outcome(paused).getPhase(), "paused phase");
        eq("User paused", EngineState.statusNote(paused), "paused note");
        check(!EngineState.runsLoop(paused) && EngineState.stopRequested(paused), "stopped flags");

        // A stopped engine starts again with the stop cleared.
        eq(RUNNING, run(paused, start), "start after a pause");
        eq(IDLE, run(paused, clear), "clear after a pause");

        // Cancel wins over nothing, and a later pause replaces it (the last request stands).
        EngineState cancelling = run(RUNNING, cancel);
        eq("Cancelling...", EngineState.statusNote(cancelling), "cancelling note");
        EngineState cancelled = run(cancelling, ended);
        eq(Outcome.Cancelled.INSTANCE, EngineState.outcome(cancelled), "cancel outcome");
        eq("Export cancelled", EngineState.statusNote(cancelled), "cancelled note");
        eq(new EngineState.Stopping(new StopRequest.Pause("User paused")), run(cancelling, pause), "pause after cancel");

        // Pause and cancel with no loop are remembered until cleared.
        eq(new EngineState.Stopped(StopRequest.Cancel.INSTANCE), run(IDLE, cancel), "cancel while idle");
        eq(new EngineState.Stopped(new StopRequest.Pause("User paused")), run(IDLE, pause), "pause while idle");

        // Replace stops a running loop as a plain pause, and never overrides a pause or cancel.
        EngineState replaced = run(RUNNING, replace);
        eq(new EngineState.Stopping(StopRequest.Replace.INSTANCE), replaced, "replace while running");
        check(EngineState.statusNote(replaced) == null, "replace says nothing while stopping");
        eq(new Outcome.Paused(SessionPhase.DEFAULT_PAUSE_REASON), EngineState.outcome(replaced), "replace outcome");
        eq(cancelling, run(cancelling, replace), "replace keeps a cancel");
        eq(IDLE, run(IDLE, replace), "replace without a loop");
        eq(RUNNING, run(replaced, clear), "clear while stopping keeps the loop running");

        // The network wait is a running sub-state with its own note.
        EngineState waiting = run(RUNNING, lost);
        eq(WAITING, waiting, "network lost");
        eq("Waiting for internet connection...", EngineState.statusNote(waiting), "waiting note");
        check(EngineState.runsLoop(waiting) && !EngineState.stopRequested(waiting), "waiting flags");
        eq(RUNNING, run(waiting, back), "network back");
        eq(stoppingPause, run(stoppingPause, lost), "network lost while stopping");
        eq(new EngineState.Stopping(new StopRequest.Pause("User paused")), run(waiting, pause), "pause while waiting");
        eq(IDLE, run(waiting, ended), "end while waiting");
        eq(IDLE, run(IDLE, back, lost, ended), "network events without a loop");

        // Saved phases reload; a run cut short comes back paused.
        eq(SessionPhase.Idle.INSTANCE, SessionPhase.restored("IDLE", ""), "restored idle");
        eq(new SessionPhase.Paused("Low storage"), SessionPhase.restored("PAUSED", "Low storage"), "restored paused");
        eq(new SessionPhase.Paused(SessionPhase.DEFAULT_PAUSE_REASON), SessionPhase.restored("RUNNING", ""), "restored running");
        eq(new SessionPhase.Paused(SessionPhase.DEFAULT_PAUSE_REASON), SessionPhase.restored("bogus", null), "restored unknown");
        eq(SessionPhase.Completed.INSTANCE, SessionPhase.restored("COMPLETED", "x"), "restored completed");
        eq(SessionPhase.Cancelled.INSTANCE, SessionPhase.restored("CANCELLED", ""), "restored cancelled");

        System.out.println("Passed " + checks + " engine state checks.");
    }
}
