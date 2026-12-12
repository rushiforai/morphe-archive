import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.EntrySnapshot;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionSnapshot;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState;
import app.morphe.extension.shared.patches.toolkit.FooterAction;
import app.morphe.extension.shared.patches.toolkit.Pill;
import app.morphe.extension.shared.patches.toolkit.QueueControl;
import app.morphe.extension.shared.patches.toolkit.QueueControls;
import app.morphe.extension.shared.patches.toolkit.QueueFilter;
import app.morphe.extension.shared.patches.toolkit.QueueRowStatus;
import app.morphe.extension.shared.patches.toolkit.QueueScreen;
import app.morphe.extension.shared.patches.toolkit.RowStatus;
import app.morphe.extension.shared.patches.toolkit.RowTone;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.UploadState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class QueueScreenTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static SessionSnapshot snapshot(SessionState state, int total, int pending, int active, int done,
                                            int failed, long downloaded, long estimated) {
        return new SessionSnapshot(state, true, "", total, pending, active, done, failed, 0,
                downloaded, estimated, 0.0, 0L, Collections.emptyList());
    }

    private static Entry entry(Step... events) {
        MediaItem item = new MediaItem("dk", "mk", "A.jpg", 1000L, 1000L, 0L, "", 0L, 0, 0, 0L,
                false, false, false, "image/jpeg", 0.0, 0.0, "");
        Entry e = new Entry(item, "dk");
        return EntrySteps.walk(e, events);
    }

    private static final Step[] PUBLISHED = {Step.START, Step.DOWNLOADED};
    private static final Step[] VERIFYING = {Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY};
    private static final Step[] CONFIRMED = {Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY, Step.VERIFY_CONFIRMED};
    private static final Step[] TRASHED = {Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY,
            Step.VERIFY_CONFIRMED, Step.TRASH_CONFIRMED};
    private static final Step[] ORIGINAL_GONE = {Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY,
            Step.VERIFY_CONFIRMED, Step.ORIGINAL_GONE};
    private static final Step[] COPY_DELETED = {Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY,
            Step.VERIFY_CONFIRMED, Step.COPY_DELETED};
    private static final Step[] BOTH_GONE = {Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY, Step.BOTH_GONE};

    private static Entry entryIn(Step[] path) {
        return entry(path);
    }

    private static List<String> keysOf(List<EntrySnapshot> rows) {
        List<String> out = new ArrayList<>();
        for (EntrySnapshot r : rows) out.add(r.kind.name());
        return out;
    }

    private static FooterAction control(QueueControl control) {
        return new FooterAction.Control(control);
    }

    public static void main(String[] args) {
        // Every state, with and without work left: Pause and Resume are never offered together, and
        // nothing is offered once nothing is left.
        for (SessionState state : SessionState.values()) {
            check(QueueControls.available(state, 0).isEmpty(), state + " with nothing left offers no controls");
            Set<QueueControl> expected = switch (state) {
                case RUNNING, COMPLETED -> EnumSet.of(QueueControl.PAUSE, QueueControl.CANCEL);
                case PAUSED -> EnumSet.of(QueueControl.RESUME, QueueControl.CANCEL);
                case IDLE, CANCELLED -> EnumSet.noneOf(QueueControl.class);
            };
            check(QueueControls.available(state, 3).equals(expected),
                    state + " with work left offers " + expected + ", got " + QueueControls.available(state, 3));
        }

        QueueScreen running = QueueScreen.forSession(snapshot(SessionState.RUNNING, 10, 3, 1, 5, 1, 500L, 1000L), Pill.ACTIVE);
        check(running.getFooter().equals(Arrays.asList(control(QueueControl.PAUSE), control(QueueControl.CANCEL))),
                "A running export offers Pause and Cancel, got " + running.getFooter());
        check(running.getHubRemaining() == 4 && !running.getHubPaused(), "Running hub shows pending plus active");
        check("Downloading • 10 total items".equals(running.getSubtitle()), "Subtitle: " + running.getSubtitle());
        check(running.getProgressPermille() == 500, "500 of 1000 bytes is 500 permille");
        check("All (10)".equals(running.getPills().get(0).getLabel())
                        && "Active (1)".equals(running.getPills().get(1).getLabel())
                        && "Pending (3)".equals(running.getPills().get(2).getLabel())
                        && "Done (5)".equals(running.getPills().get(3).getLabel())
                        && "Failed (1)".equals(running.getPills().get(4).getLabel()),
                "Pill labels carry their counts");
        check(!running.getPills().get(0).getSelected() && running.getPills().get(1).getSelected(),
                "Only the selected pill is marked");
        check(running.getSummary().startsWith("1 active • 3 pending • 5 done • 1 failed\n"),
                "Summary lead line: " + running.getSummary());

        QueueScreen paused = QueueScreen.forSession(snapshot(SessionState.PAUSED, 10, 4, 0, 5, 1, 0L, 1000L), Pill.ALL);
        check(paused.getFooter().equals(Arrays.asList(FooterAction.RetryFailed.INSTANCE,
                        control(QueueControl.RESUME), control(QueueControl.CANCEL))),
                "A paused export with failures offers Retry, Resume and Cancel, got " + paused.getFooter());
        check(paused.getHubPaused() && paused.getHubRemaining() == 4, "Paused hub shows what is left");

        QueueScreen completed = QueueScreen.forSession(snapshot(SessionState.COMPLETED, 10, 0, 0, 8, 2, 1000L, 1000L), Pill.ALL);
        check(completed.getFooter().equals(Collections.singletonList(FooterAction.RetryFailed.INSTANCE)),
                "A finished export with failures offers only Retry");
        QueueScreen offloading = QueueScreen.forSession(snapshot(SessionState.COMPLETED, 10, 0, 2, 8, 0, 1000L, 1000L), Pill.ALL);
        check(offloading.getFooter().equals(Arrays.asList(control(QueueControl.PAUSE), control(QueueControl.CANCEL))),
                "Finished downloads with Safe Offload work left still offer Pause and Cancel, got "
                        + offloading.getFooter());
        check(completed.getHubRemaining() == 0 && "Completed • 10 total items".equals(completed.getSubtitle()),
                "Finished hub shows nothing remaining");

        QueueScreen idle = QueueScreen.forSession(snapshot(SessionState.IDLE, 0, 0, 0, 0, 0, 0L, 0L), Pill.ALL);
        check("Idle • 0 total items".equals(idle.getSubtitle()) && idle.getFooter().isEmpty(),
                "An empty idle queue says Idle and offers nothing");
        QueueScreen cancelled = QueueScreen.forSession(snapshot(SessionState.CANCELLED, 3, 3, 0, 0, 0, 0L, 10L), Pill.ALL);
        check(cancelled.getSubtitle().startsWith("Cancelled"), "A cancelled queue with items says Cancelled");
        check(QueueScreen.forSession(snapshot(SessionState.RUNNING, 1, 0, 1, 0, 0, 5000L, 1000L), Pill.ALL)
                .getProgressPermille() == 1000, "Progress never passes 1000 permille");

        List<EntrySnapshot> all = new ArrayList<>();
        for (Step[] path : new Step[][]{{}, {Step.START}, PUBLISHED, VERIFYING, CONFIRMED, TRASHED,
                ORIGINAL_GONE, COPY_DELETED, BOTH_GONE, {Step.START, Step.FAIL}}) {
            all.add(new EntrySnapshot(entryIn(path)));
        }
        check(QueueFilter.select(all, Pill.ALL).size() == 10, "All shows every item");
        check(keysOf(QueueFilter.select(all, Pill.ACTIVE)).equals(Arrays.asList("ACTIVE", "VERIFYING", "CONFIRMED")),
                "Active shows downloads and items waiting on their upload");
        check(keysOf(QueueFilter.select(all, Pill.PENDING)).equals(Collections.singletonList("PENDING")), "Pending");
        check(keysOf(QueueFilter.select(all, Pill.DONE)).equals(Arrays.asList("PUBLISHED", "TRASHED",
                        "ORIGINAL_GONE", "COPY_DELETED", "BOTH_GONE")),
                "Done shows saved and trashed items, and items deleted outside Morphe");
        check(keysOf(QueueFilter.select(all, Pill.FAILED)).equals(Collections.singletonList("FAILED")), "Failed");

        Entry waiting = entryIn(VERIFYING);
        waiting.uploadChecked(UploadState.REQUESTED);
        RowStatus uploading = QueueRowStatus.describe(new EntrySnapshot(waiting));
        check("Uploading".equals(uploading.getText()) && uploading.getTone() == RowTone.PRIMARY,
                "A verifying item shows its upload state");
        RowStatus saved = QueueRowStatus.describe(new EntrySnapshot(entryIn(PUBLISHED)));
        check("Saved to device".equals(saved.getText()) && saved.getTone() == RowTone.SUCCESS,
                "A published item with no re-upload is simply saved");
        check("Uploaded • original trashed".equals(QueueRowStatus.describe(new EntrySnapshot(entryIn(TRASHED))).getText()),
                "A trashed item says its original is gone");
        RowStatus originalGone = QueueRowStatus.describe(new EntrySnapshot(entryIn(ORIGINAL_GONE)));
        check("Uploaded • original already gone".equals(originalGone.getText()) && originalGone.getTone() == RowTone.SUCCESS,
                "An item whose original the user deleted says so, as a success");
        RowStatus copyDeleted = QueueRowStatus.describe(new EntrySnapshot(entryIn(COPY_DELETED)));
        check("Copy deleted • original kept".equals(copyDeleted.getText()) && copyDeleted.getTone() == RowTone.DANGER,
                "An item whose copy the user deleted keeps its original, and says so");
        RowStatus bothGone = QueueRowStatus.describe(new EntrySnapshot(entryIn(BOTH_GONE)));
        check("Deleted outside Morphe".equals(bothGone.getText()) && bothGone.getTone() == RowTone.SECONDARY,
                "An item deleted entirely by hand says so");
        Entry failed = entry(Step.START);
        failed.fail("HTTP 500");
        RowStatus failedStatus = QueueRowStatus.describe(new EntrySnapshot(failed));
        check("Failed: HTTP 500".equals(failedStatus.getText()) && failedStatus.getTone() == RowTone.DANGER,
                "A failed item shows its error");
        check("Queued".equals(QueueRowStatus.describe(new EntrySnapshot(entry())).getText()), "A fresh item is queued");
        Entry partial = entry();
        partial.progressed(2048L);
        check(QueueRowStatus.describe(new EntrySnapshot(partial)).getText().startsWith("Paused ("),
                "A partly downloaded pending item reads as paused");

        System.out.println("Passed " + checks + " queue screen checks.");
    }
}
