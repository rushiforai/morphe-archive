import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.LibraryReading;
import app.morphe.extension.shared.patches.toolkit.LibraryState;
import app.morphe.extension.shared.patches.toolkit.OriginalPresence;
import app.morphe.extension.shared.patches.toolkit.OriginalRow;
import app.morphe.extension.shared.patches.toolkit.Presence;
import app.morphe.extension.shared.patches.toolkit.PublishedCopy;
import app.morphe.extension.shared.patches.toolkit.TargetObservation;

import java.io.File;

/** Walks a test entry through its lifecycle with the operations the pipeline uses. */
final class EntrySteps {
    private static final LibraryReading NOTHING_TO_CARRY = new LibraryReading(LibraryState.NONE, LibraryState.NONE);

    private EntrySteps() {}

    static Entry walk(Entry e, Step... steps) {
        for (Step step : steps) step(e, step);
        return e;
    }

    private static void observe(Entry e, Presence original, Presence copy) {
        OriginalPresence seen = original == Presence.PRESENT ? OriginalPresence.PRESENT : OriginalPresence.GONE;
        e.observed(new TargetObservation(seen, copy, copy, NOTHING_TO_CARRY));
    }

    static void step(Entry e, Step step) {
        switch (step) {
            case START: e.start(); break;
            case DOWNLOADED: e.published(new PublishedCopy.Original("copy-" + e.itemKey), 0L, new File(e.sanitizedFilename)); break;
            case FAIL: e.fail("test failure"); break;
            case RETRY:
                if (e.getFailure() != null) e.retryFailed(); else e.requeue();
                break;
            case REQUEST_VERIFY: e.awaitReupload(); break;
            case VERIFY_CONFIRMED: e.reuploadConfirmed(); break;
            case TRASH_CONFIRMED:
                observe(e, Presence.PRESENT, Presence.PRESENT);
                e.trashAccepted(new OriginalRow.Server("server-" + e.itemKey));
                e.observed(new TargetObservation(OriginalPresence.TRASHED, Presence.PRESENT, Presence.PRESENT, NOTHING_TO_CARRY));
                break;
            case ORIGINAL_GONE: observe(e, Presence.GONE, Presence.PRESENT); break;
            case COPY_DELETED: observe(e, Presence.PRESENT, Presence.GONE); break;
            case BOTH_GONE: observe(e, Presence.GONE, Presence.GONE); break;
            default: throw new AssertionError(step);
        }
    }
}
