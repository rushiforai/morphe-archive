import app.morphe.extension.shared.patches.toolkit.AlbumKey;
import app.morphe.extension.shared.patches.toolkit.Carried;
import app.morphe.extension.shared.patches.toolkit.CopyFile;
import app.morphe.extension.shared.patches.toolkit.Export;
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine;
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Event;
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind;
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.State;
import app.morphe.extension.shared.patches.toolkit.LibraryReading;
import app.morphe.extension.shared.patches.toolkit.LibraryState;
import app.morphe.extension.shared.patches.toolkit.OriginalPresence;
import app.morphe.extension.shared.patches.toolkit.OriginalRow;
import app.morphe.extension.shared.patches.toolkit.Presence;
import app.morphe.extension.shared.patches.toolkit.Progress;
import app.morphe.extension.shared.patches.toolkit.PublishedCopy;
import app.morphe.extension.shared.patches.toolkit.Reupload;
import app.morphe.extension.shared.patches.toolkit.TargetObservation;
import app.morphe.extension.shared.patches.toolkit.UploadState;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ItemStateMachineTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static final Progress PROGRESS = new Progress(10L, 100L);
    private static final CopyFile FILE = new CopyFile.At("/export/copy.jpg");
    private static final Export EXPORT =
            new Export(new PublishedCopy.Original("copy"), FILE, new Progress(100L, 100L), null);
    private static final Reupload REUPLOAD = new Reupload(EXPORT, "copy");
    private static final OriginalRow ROW = new OriginalRow.Server("server-key");

    private static final LibraryReading NOTHING_TO_CARRY = new LibraryReading(LibraryState.NONE, LibraryState.NONE);
    private static final LibraryState FAVOURITE_IN_ALBUM =
            new LibraryState(true, false, Collections.singleton(new AlbumKey("album")));
    private static final LibraryReading UNCARRIED = new LibraryReading(FAVOURITE_IN_ALBUM, LibraryState.NONE);
    private static final Carried CARRIED = Carried.ifCarried(NOTHING_TO_CARRY);

    private static TargetObservation seen(OriginalPresence original, Presence copyInCloud, Presence copyOnDevice) {
        return new TargetObservation(original, copyInCloud, copyOnDevice, NOTHING_TO_CARRY);
    }

    private static final OriginalPresence OP = OriginalPresence.PRESENT;
    private static final OriginalPresence OT = OriginalPresence.TRASHED;
    private static final OriginalPresence OG = OriginalPresence.GONE;
    private static final Presence P = Presence.PRESENT;
    private static final Presence G = Presence.GONE;

    private static Map<String, State> states() {
        Map<String, State> s = new LinkedHashMap<>();
        s.put("Pending", new State.Pending(PROGRESS, 0, null));
        s.put("Downloading", new State.Downloading(PROGRESS, 0));
        s.put("Failed", new State.Failed(PROGRESS, 0, "boom"));
        s.put("Saved", new State.Saved(EXPORT));
        s.put("AwaitingUpload", new State.AwaitingUpload(REUPLOAD, UploadState.UNCHECKED));
        s.put("Confirmed", new State.Confirmed(REUPLOAD));
        s.put("CarryingOver", new State.CarryingOver(REUPLOAD, FAVOURITE_IN_ALBUM, 0));
        s.put("Cleared", new State.Cleared(REUPLOAD, CARRIED));
        s.put("Trashing", new State.Trashing(REUPLOAD, ROW));
        s.put("OriginalTrashed", new State.OriginalTrashed(REUPLOAD, ROW));
        s.put("OriginalGone", new State.OriginalGone(EXPORT));
        s.put("CopyDeleted", new State.CopyDeleted(EXPORT));
        s.put("BothGone", new State.BothGone(EXPORT));
        s.put("NotCarried", new State.NotCarried(EXPORT, FAVOURITE_IN_ALBUM));
        return s;
    }

    private static Map<String, Event> events() {
        Map<String, Event> e = new LinkedHashMap<>();
        e.put("start", Event.Start.INSTANCE);
        e.put("progressed", new Event.Progressed(20L));
        e.put("sizeKnown", new Event.SizeKnown(200L));
        e.put("downloaded", new Event.Downloaded(new PublishedCopy.Original("copy"), FILE, 100L));
        e.put("fail", new Event.Fail("timeout"));
        e.put("requeue", new Event.Requeue(5L));
        e.put("waitForConnection", new Event.WaitForConnection("offline"));
        e.put("retryAfter", new Event.RetryAfter("HTTP 500", 3));
        e.put("retryFailed", Event.RetryFailed.INSTANCE);
        e.put("awaitReupload", new Event.AwaitReupload("copy"));
        e.put("uploadSeen", new Event.UploadSeen(UploadState.QUEUED));
        e.put("verified", Event.Verified.INSTANCE);
        e.put("seenBoth", new Event.Observed(seen(OP, P, P)));
        e.put("seenBothUncarried", new Event.Observed(new TargetObservation(OP, P, P, UNCARRIED)));
        e.put("seenCopyOnlyOnDevice", new Event.Observed(seen(OP, G, P)));
        e.put("seenCopyDeleted", new Event.Observed(seen(OP, G, G)));
        e.put("seenOriginalGone", new Event.Observed(seen(OG, P, P)));
        e.put("seenBothGone", new Event.Observed(seen(OG, G, G)));
        e.put("seenOriginalTrashed", new Event.Observed(seen(OT, P, P)));
        e.put("seenTrashedCopyDeleted", new Event.Observed(seen(OT, G, G)));
        e.put("carryTried", new Event.CarryTried(3));
        e.put("trashAccepted", new Event.TrashAccepted(ROW));
        e.put("trashRejected", Event.TrashRejected.INSTANCE);
        e.put("trashUnconfirmed", Event.TrashUnconfirmed.INSTANCE);
        e.put("remark", new Event.Remark("note"));
        return e;
    }

    /** The legal transitions and the kind each reaches; every other pair must be rejected. */
    private static Map<String, Kind> table() {
        Map<String, Kind> t = new HashMap<>();
        t.put("Pending start", Kind.ACTIVE);
        t.put("Pending progressed", Kind.PENDING);
        t.put("Pending sizeKnown", Kind.PENDING);

        t.put("Downloading progressed", Kind.ACTIVE);
        t.put("Downloading sizeKnown", Kind.ACTIVE);
        t.put("Downloading downloaded", Kind.PUBLISHED);
        t.put("Downloading fail", Kind.FAILED);
        t.put("Downloading requeue", Kind.PENDING);
        t.put("Downloading waitForConnection", Kind.PENDING);
        t.put("Downloading retryAfter", Kind.PENDING);

        t.put("Failed retryFailed", Kind.PENDING);

        t.put("Saved awaitReupload", Kind.VERIFYING);
        t.put("Saved remark", Kind.PUBLISHED);

        t.put("AwaitingUpload uploadSeen", Kind.VERIFYING);
        t.put("AwaitingUpload verified", Kind.CONFIRMED);
        t.put("AwaitingUpload seenBoth", Kind.VERIFYING);
        t.put("AwaitingUpload seenBothUncarried", Kind.VERIFYING);
        t.put("AwaitingUpload seenCopyOnlyOnDevice", Kind.VERIFYING);
        t.put("AwaitingUpload seenCopyDeleted", Kind.COPY_DELETED);
        t.put("AwaitingUpload seenOriginalGone", Kind.ORIGINAL_GONE);
        t.put("AwaitingUpload seenBothGone", Kind.BOTH_GONE);
        t.put("AwaitingUpload seenOriginalTrashed", Kind.ORIGINAL_GONE);
        t.put("AwaitingUpload seenTrashedCopyDeleted", Kind.BOTH_GONE);
        t.put("AwaitingUpload remark", Kind.VERIFYING);

        for (String from : new String[]{"Confirmed", "CarryingOver", "Cleared"}) {
            t.put(from + " seenBoth", Kind.CLEARED);
            t.put(from + " seenBothUncarried", Kind.CARRYING);
            t.put(from + " seenCopyOnlyOnDevice", Kind.COPY_DELETED);
            t.put(from + " seenCopyDeleted", Kind.COPY_DELETED);
            t.put(from + " seenOriginalGone", Kind.ORIGINAL_GONE);
            t.put(from + " seenBothGone", Kind.BOTH_GONE);
            t.put(from + " seenOriginalTrashed", Kind.ORIGINAL_GONE);
            t.put(from + " seenTrashedCopyDeleted", Kind.BOTH_GONE);
        }
        t.put("Confirmed uploadSeen", Kind.CONFIRMED);
        t.put("Confirmed remark", Kind.CONFIRMED);
        t.put("CarryingOver uploadSeen", Kind.CARRYING);
        t.put("CarryingOver remark", Kind.CARRYING);
        t.put("CarryingOver carryTried", Kind.CARRYING);
        t.put("Cleared uploadSeen", Kind.CLEARED);
        t.put("Cleared remark", Kind.CLEARED);
        t.put("Cleared trashAccepted", Kind.TRASHING);
        t.put("Cleared trashRejected", Kind.CONFIRMED);

        t.put("Trashing uploadSeen", Kind.TRASHING);
        t.put("Trashing remark", Kind.TRASHING);
        // A trash in flight waits while the original is still there, and is done once it leaves.
        t.put("Trashing seenBoth", Kind.TRASHING);
        t.put("Trashing seenBothUncarried", Kind.TRASHING);
        t.put("Trashing seenCopyOnlyOnDevice", Kind.TRASHING);
        t.put("Trashing seenCopyDeleted", Kind.TRASHING);
        t.put("Trashing seenOriginalGone", Kind.TRASHED);
        t.put("Trashing seenBothGone", Kind.TRASHED);
        t.put("Trashing seenOriginalTrashed", Kind.TRASHED);
        t.put("Trashing seenTrashedCopyDeleted", Kind.TRASHED);
        t.put("Trashing trashUnconfirmed", Kind.CONFIRMED);

        // Repair: an original counted trashed but back in the library is cleared again, or kept
        // when its copy is gone.
        t.put("OriginalTrashed seenBoth", Kind.CLEARED);
        t.put("OriginalTrashed seenBothUncarried", Kind.CARRYING);
        t.put("OriginalTrashed seenCopyOnlyOnDevice", Kind.COPY_DELETED);
        t.put("OriginalTrashed seenCopyDeleted", Kind.COPY_DELETED);
        t.put("OriginalTrashed seenOriginalGone", Kind.TRASHED);
        t.put("OriginalTrashed seenBothGone", Kind.TRASHED);
        t.put("OriginalTrashed seenOriginalTrashed", Kind.TRASHED);
        t.put("OriginalTrashed seenTrashedCopyDeleted", Kind.TRASHED);

        Map<String, Kind> terminals = new HashMap<>();
        terminals.put("OriginalTrashed", Kind.TRASHED);
        terminals.put("OriginalGone", Kind.ORIGINAL_GONE);
        terminals.put("CopyDeleted", Kind.COPY_DELETED);
        terminals.put("BothGone", Kind.BOTH_GONE);
        terminals.put("NotCarried", Kind.NOT_CARRIED);
        for (Map.Entry<String, Kind> terminal : terminals.entrySet()) {
            t.put(terminal.getKey() + " uploadSeen", terminal.getValue());
            t.put(terminal.getKey() + " remark", terminal.getValue());
        }
        return t;
    }

    private static State nextOrNull(State from, Event event) {
        try {
            return ItemStateMachine.next(from, event);
        } catch (IllegalStateException rejected) {
            return null;
        }
    }

    public static void main(String[] args) {
        Map<String, State> states = states();
        Map<String, Event> events = events();
        Map<String, Kind> table = table();
        check(states.size() == State.class.getPermittedSubclasses().length, "Every state is in the table");
        check(states.size() == Kind.values().length, "Every state has its own kind");
        int legal = 0;
        for (Map.Entry<String, State> from : states.entrySet()) {
            for (Map.Entry<String, Event> event : events.entrySet()) {
                String pair = from.getKey() + " " + event.getKey();
                Kind expected = table.get(pair);
                State to = nextOrNull(from.getValue(), event.getValue());
                if (expected == null) {
                    check(to == null, pair + " must be rejected, got " + to);
                } else {
                    legal++;
                    check(to != null && ItemStateMachine.kind(to) == expected,
                            pair + " must reach " + expected + ", got " + to);
                }
            }
        }
        check(legal == table.size(), "Every row of the table names a real state and event");

        for (Map.Entry<String, State> from : states.entrySet()) {
            boolean trashable = table.containsKey(from.getKey() + " trashAccepted");
            check(trashable == from.getKey().equals("Cleared"), "Only a cleared item may go to the trash: " + from.getKey());
        }
        for (Map.Entry<String, Kind> row : table.entrySet()) {
            boolean reachesCleared = row.getValue() == Kind.CLEARED && !row.getKey().startsWith("Cleared ");
            check(!reachesCleared || row.getKey().endsWith(" seenBoth"),
                    "Only an observation of both the original and the copy clears an item: " + row.getKey());
        }

        for (Map.Entry<String, Kind> row : table.entrySet()) {
            check(row.getValue() != Kind.CLEARED || !row.getKey().endsWith(" seenBothUncarried"),
                    "A copy lacking its original's state never clears the original: " + row.getKey());
            check(!row.getKey().startsWith("CarryingOver ") || row.getValue() != Kind.TRASHING,
                    "An item carrying over is never trashed: " + row.getKey());
        }

        State carrying = ItemStateMachine.next(new State.Confirmed(REUPLOAD), new Event.Observed(new TargetObservation(OP, P, P, UNCARRIED)));
        check(carrying.equals(new State.CarryingOver(REUPLOAD, FAVOURITE_IN_ALBUM, 0)),
                "A copy lacking the favourite and album waits for them: " + carrying);
        State partly = ItemStateMachine.next(new State.CarryingOver(REUPLOAD, FAVOURITE_IN_ALBUM, 2),
                new Event.Observed(new TargetObservation(OP, P, P, new LibraryReading(FAVOURITE_IN_ALBUM,
                        new LibraryState(true, false, Collections.emptySet())))));
        check(partly.equals(new State.CarryingOver(REUPLOAD,
                        new LibraryState(false, false, Collections.singleton(new AlbumKey("album"))), 2)),
                "A re-read keeps the count of tries and narrows what is missing: " + partly);
        State tried = ItemStateMachine.next(new State.CarryingOver(REUPLOAD, FAVOURITE_IN_ALBUM, 2), new Event.CarryTried(3));
        check(tried.equals(new State.CarryingOver(REUPLOAD, FAVOURITE_IN_ALBUM, 3)), "Each try counts: " + tried);
        State gaveUp = ItemStateMachine.next(tried, new Event.CarryTried(3));
        check(gaveUp.equals(new State.NotCarried(EXPORT, FAVOURITE_IN_ALBUM)),
                "Past the limit the original is kept for good: " + gaveUp);
        check(ItemStateMachine.next(new State.CarryingOver(REUPLOAD, FAVOURITE_IN_ALBUM, 3), new Event.Observed(seen(OP, P, P)))
                        .equals(new State.Cleared(REUPLOAD, CARRIED)),
                "Once the copy shows it all, the original may be cleared");

        Event.Observed bothInCloud = new Event.Observed(seen(OP, P, G));
        check(ItemStateMachine.next(new State.Confirmed(REUPLOAD), bothInCloud).equals(new State.Cleared(REUPLOAD, CARRIED)),
                "A confirmed copy in the cloud clears its original even once off the device");

        State trashing = ItemStateMachine.next(new State.Cleared(REUPLOAD, CARRIED), new Event.TrashAccepted(ROW));
        State trashed = ItemStateMachine.next(trashing, new Event.Observed(seen(OT, P, P)));
        check(trashed.equals(new State.OriginalTrashed(REUPLOAD, ROW)),
                "A trash keeps the row it went by, to check that row later: " + trashed);
        check(ItemStateMachine.originalRowOf(trashed).equals(ROW)
                        && ItemStateMachine.originalRowOf(new State.Confirmed(REUPLOAD)) == OriginalRow.ByDedupKey.INSTANCE,
                "Before a trash the original is found by its dedup key");
        check(ItemStateMachine.next(trashed, new Event.Observed(seen(OP, P, P))).equals(new State.Cleared(REUPLOAD, CARRIED)),
                "An original back in the library is cleared for the trash again");

        State retried = ItemStateMachine.next(new State.Downloading(PROGRESS, 1), new Event.RetryAfter("HTTP 500", 3));
        check(retried.equals(new State.Pending(PROGRESS, 2, "Retry 2/3: HTTP 500")), "A retry counts and says so: " + retried);
        State requeued = ItemStateMachine.next(new State.Downloading(PROGRESS, 1), new Event.Requeue(5L));
        check(requeued.equals(new State.Pending(new Progress(5L, 100L), 1, null)), "A requeue keeps the staged bytes");
        State retriedFailed = ItemStateMachine.next(new State.Failed(PROGRESS, 2, "boom"), Event.RetryFailed.INSTANCE);
        check(retriedFailed.equals(new State.Pending(PROGRESS, 0, null)), "A manual retry starts the count again");
        State saved = ItemStateMachine.next(new State.Downloading(new Progress(0L, null), 0),
                new Event.Downloaded(PublishedCopy.Thumbnail.INSTANCE, FILE, 42L));
        check(saved.equals(new State.Saved(new Export(PublishedCopy.Thumbnail.INSTANCE, FILE, new Progress(42L, 42L), null))),
                "A finished download records its copy and size: " + saved);

        for (State state : states.values()) {
            Kind kind = ItemStateMachine.kind(state);
            boolean exported = kind != Kind.PENDING && kind != Kind.ACTIVE && kind != Kind.FAILED;
            check(ItemStateMachine.exported(state) == exported, "exported() wrong for " + kind);
        }

        System.out.println("Passed " + checks + " item state machine checks.");
    }
}
