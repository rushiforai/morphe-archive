import android.content.Context;
import app.morphe.extension.shared.patches.toolkit.CopyFile;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionSnapshot;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState;
import app.morphe.extension.shared.patches.toolkit.ExportMode;
import app.morphe.extension.shared.patches.toolkit.LibraryReading;
import app.morphe.extension.shared.patches.toolkit.LibraryState;
import app.morphe.extension.shared.patches.toolkit.OriginalPresence;
import app.morphe.extension.shared.patches.toolkit.OriginalRow;
import app.morphe.extension.shared.patches.toolkit.Presence;
import app.morphe.extension.shared.patches.toolkit.PublishedCopy;
import app.morphe.extension.shared.patches.toolkit.QueueControl;
import app.morphe.extension.shared.patches.toolkit.QueueControls;
import app.morphe.extension.shared.patches.toolkit.SessionPhase;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.TargetObservation;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

public final class ExportLedgerTest {
    private static int checks = 0;

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) throw new AssertionError(msg);
    }

    private static MediaItem item(String dedupKey, String filename, long sizeBytes, long quotaBytes, String mime) {
        return new MediaItem(
                dedupKey, "mk_" + dedupKey, filename, sizeBytes, quotaBytes,
                1700000000000L, "https://lh3.googleusercontent.com/" + dedupKey,
                0L, 1920, 1080, 0L, false, false, false, mime, 0.0, 0.0, ""
        );
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("morphe-ledger-test");
        try {
            File assets = Paths.get("extensions/shared/library/src/main/assets").toFile();
            Context ctx = new Context(tmp.toFile(), assets);
            AccountInfo acc = new AccountInfo(1, "user@example.com", "/tmp/gphotos2.db", "gaia123");

            // 1. Duplicate display filenames with distinct dedupKeys must never collide in stage dir
            ExportSessionLedger ledger = new ExportSessionLedger(ctx);
            MediaItem dupA = item("dk_alpha", "IMG_0001.jpg", 1000L, 1000L, "image/jpeg");
            MediaItem dupB = item("dk_beta", "IMG_0001.jpg", 2000L, 2000L, "image/jpeg");
            MediaItem vid = item("dk_vid", "CLIP_4K.mp4", 80L * 1024L * 1024L, 80L * 1024L * 1024L, "video/mp4");
            ledger.resetNewSession(acc, Arrays.asList(dupA, dupB, vid), ExportMode.SAFE_OFFLOAD);

            List<Entry> entries = ledger.getAllEntriesCopy();
            check(entries.size() == 3, "Expected 3 entries in ledger");
            check(!entries.get(0).stageFilename.equals(entries.get(1).stageFilename),
                    "Same filename across different dedupKeys must produce unique stageFilename hashes");
            check(entries.get(2).isLarge && !entries.get(0).isLarge,
                    "80 MB video must route to large lane; 1 KB photo must route to small lane");

            // 2. Simulate partial stage bytes on ACTIVE item and process-death reload from disk
            Entry activeEntry = entries.get(0);
            activeEntry.start();
            File stageActive = ledger.getStageFile(activeEntry);
            try (FileOutputStream fos = new FileOutputStream(stageActive)) {
                fos.write(new byte[512]);
            }
            Entry doneEntry = entries.get(1);
            doneEntry.start();
            doneEntry.published(PublishedCopy.Untagged.INSTANCE, 2000L, new File(tmp.toFile(), "done.jpg"));

            Entry failEntry = entries.get(2);
            failEntry.start();
            failEntry.retryAfter("timeout", 3);
            failEntry.start();
            failEntry.fail("HTTP 500");
            File orphanStage = new File(ledger.getStageDir(), "orphan.part");
            try (FileOutputStream fos = new FileOutputStream(orphanStage)) {
                fos.write(new byte[128]);
            }
            ledger.markDirty();
            ledger.save(true);

            ExportSessionLedger reloaded = new ExportSessionLedger(ctx);
            check(reloaded.loadFromDisk(), "Reloaded ledger should exist and have entries");
            check(reloaded.getState() == SessionState.PAUSED,
                    "Interrupted RUNNING session must reload as PAUSED, got " + reloaded.getState());
            check(reloaded.getAccount() != null
                            && reloaded.getAccount().accountId == 1
                            && "gaia123".equals(reloaded.getAccount().gaiaId),
                    "The account must survive a save and reload");
            List<Entry> rEntries = reloaded.getAllEntriesCopy();
            check(rEntries.get(0).kind() == ItemStateMachine.Kind.PENDING && rEntries.get(0).getBytesDownloaded() == 512L,
                    "ACTIVE item must recover to PENDING with bytesDownloaded matching .part file (512)");
            check(rEntries.get(1).kind() == ItemStateMachine.Kind.PUBLISHED
                            && rEntries.get(1).getCopy() == PublishedCopy.Untagged.INSTANCE
                            && Entry.UNTAGGED_NOTE.equals(rEntries.get(1).getNote()),
                    "An untagged copy and its note must survive ledger persistence");
            check(rEntries.get(2).kind() == ItemStateMachine.Kind.FAILED
                            && "HTTP 500".equals(rEntries.get(2).getFailure())
                            && rEntries.get(2).getNote() == null && rEntries.get(2).getRetryCount() == 1,
                    "A failure, and the retries before it, must survive ledger persistence");
            check(reloaded.getPublishedItemKeys().equals(Collections.singleton("dk_beta")),
                    "Published keys set mismatch");

            // 3. Stage sweep preserves PAUSED pending stage files, deletes orphans
            reloaded.sweepUnusedStageFiles();
            check(stageActive.exists(), "Valid PENDING .part file must survive sweep while PAUSED");
            check(!orphanStage.exists(), "Orphan stage file must be swept");

            // 4. Retry failed resets ONLY FAILED items
            int retried = reloaded.prepareRetryFailed();
            check(retried == 1, "Expected 1 FAILED item reset for retry");
            check(reloaded.getAllEntriesCopy().get(2).kind() == ItemStateMachine.Kind.PENDING
                            && reloaded.getAllEntriesCopy().get(2).getRetryCount() == 0
                            && reloaded.getAllEntriesCopy().get(2).getFailure() == null,
                    "Failed entry should reset to PENDING with retryCount=0");
            check(reloaded.getAllEntriesCopy().get(1).kind() == ItemStateMachine.Kind.PUBLISHED,
                    "PUBLISHED entry must remain untouched after prepareRetryFailed");

            // 5. Snapshot math & ETA sanity
            SessionSnapshot snap = reloaded.buildSnapshot("OK", 2.0);
            check(snap.totalCount == 3 && snap.doneCount == 1 && snap.pendingCount == 2 && snap.failedCount == 0,
                    "Snapshot counts mismatch: total=" + snap.totalCount + " done=" + snap.doneCount
                            + " pending=" + snap.pendingCount + " failed=" + snap.failedCount
                            + " active=" + snap.activeCount + " cloudDelete=" + reloaded.getMode());
            check(snap.etaSeconds > 0L, "ETA should be positive with pending bytes and 2.0 MB/s speed");

            // 6. Ledgers written by older builds load: -1 and "" meant "no account", pauseReason sat
            //    beside state, and createdAtMs is ignored.
            File ledgerFile = new File(new File(ctx.getFilesDir(), "morphe_toolkit"), "export_session.json");
            writeText(ledgerFile, "{\"accountId\":-1,\"accountName\":\"\",\"accountDbPath\":\"\","
                    + "\"accountGaiaId\":\"\",\"deleteFromCloudAfter\":false,\"state\":\"PAUSED\","
                    + "\"pauseReason\":\"Low storage\",\"createdAtMs\":1700000000000,\"entries\":["
                    + "{\"itemKey\":\"dk_old\",\"dedupKey\":\"dk_old\",\"filename\":\"OLD.jpg\","
                    + "\"status\":\"PENDING\"}]}");
            ExportSessionLedger old = new ExportSessionLedger(ctx);
            check(old.loadFromDisk(), "An old-format ledger must load");
            check(old.getAccount() == null, "accountId -1 with an empty name must load as no account");
            check(old.getPhase().equals(new SessionPhase.Paused("Low storage")),
                    "The old pauseReason must become the paused phase's reason, got " + old.getPhase());

            writeText(ledgerFile, "{\"accountId\":7,\"accountName\":\"a@b.c\",\"accountDbPath\":\"/db\","
                    + "\"state\":\"RUNNING\",\"pauseReason\":\"\",\"entries\":[]}");
            ExportSessionLedger oldRunning = new ExportSessionLedger(ctx);
            oldRunning.loadFromDisk();
            check(oldRunning.getAccount() != null && oldRunning.getAccount().accountId == 7
                            && "".equals(oldRunning.getAccount().gaiaId),
                    "An old account without a gaia id must load");
            check(oldRunning.getPhase().equals(new SessionPhase.Paused(SessionPhase.DEFAULT_PAUSE_REASON)),
                    "An interrupted old run must reload paused with the default reason");

            // 7. A session without an account or a pause leaves those fields out, which older
            //    builds read as "no account" and "no reason".
            ExportSessionLedger fresh = new ExportSessionLedger(ctx);
            fresh.resetNewSession(null, Collections.singletonList(dupA), ExportMode.COPY);
            String written = new String(Files.readAllBytes(ledgerFile.toPath()), "UTF-8");
            check(!written.contains("accountId") && !written.contains("pauseReason")
                            && !written.contains("createdAtMs") && written.contains("\"state\":\"RUNNING\""),
                    "Unexpected session fields: " + written);
            fresh.setPhase(new SessionPhase.Paused("Paused by user"));
            fresh.save(true);
            written = new String(Files.readAllBytes(ledgerFile.toPath()), "UTF-8");
            check(written.contains("\"pauseReason\":\"Paused by user\"") && written.contains("\"state\":\"PAUSED\""),
                    "A paused session must save its reason: " + written);

            // 7b. The pause survives a restart: the queue reloads paused, offers Resume and Cancel,
            //     and holds Safe Offload until Resume.
            ExportSessionLedger pausedAgain = new ExportSessionLedger(ctx);
            pausedAgain.loadFromDisk();
            check(pausedAgain.getPhase().equals(new SessionPhase.Paused("Paused by user")),
                    "A saved pause reloads paused, got " + pausedAgain.getPhase());
            check(QueueControls.available(pausedAgain.buildSnapshot("", 0.0)).equals(EnumSet.of(QueueControl.RESUME, QueueControl.CANCEL)),
                    "A pausedAgain paused queue offers Resume and Cancel");
            check(!SessionPhase.offloadMayRun(pausedAgain.getPhase()), "A pausedAgain paused queue holds Safe Offload");

            // 8. Items from older builds: flags on unpublished items mean nothing, 0 is an unknown
            //    size, and a FAILED item always has a failure.
            writeText(ledgerFile, "{\"state\":\"PAUSED\",\"deleteFromCloudAfter\":true,\"entries\":["
                    + "{\"itemKey\":\"p\",\"dedupKey\":\"p\",\"filename\":\"P.jpg\",\"status\":\"PENDING\","
                    + "\"expectedBytes\":0,\"error\":\"Retry 1/3: timeout\",\"usedThumbFallback\":true},"
                    + "{\"itemKey\":\"f\",\"dedupKey\":\"f\",\"filename\":\"F.jpg\",\"status\":\"FAILED\",\"error\":\"\"},"
                    + "{\"itemKey\":\"t\",\"dedupKey\":\"t\",\"filename\":\"T.jpg\",\"status\":\"PUBLISHED\","
                    + "\"usedThumbFallback\":true,\"publishedUri\":\"content://x\"},"
                    + "{\"itemKey\":\"v\",\"dedupKey\":\"v\",\"filename\":\"V.jpg\",\"status\":\"PUBLISHED\","
                    + "\"newDedupKey\":\"v2\",\"expectedBytes\":77}]}");
            ExportSessionLedger items = new ExportSessionLedger(ctx);
            items.loadFromDisk();
            check(items.getMode() == ExportMode.COPY, "Safe Offload without an account loads as a copy");
            List<Entry> loaded = items.getAllEntriesCopy();
            check(loaded.get(0).getCopy() == null && loaded.get(0).getExpectedBytes() == null
                            && "Retry 1/3: timeout".equals(loaded.get(0).getNote()) && loaded.get(0).getFailure() == null,
                    "A pending item has no copy, an unknown size and keeps its note");
            check("Unknown error".equals(loaded.get(1).getFailure()), "A FAILED item with no message still has a failure");
            check(loaded.get(2).getCopy() == PublishedCopy.Thumbnail.INSTANCE && !loaded.get(2).awaitsReupload(),
                    "A published thumbnail is never re-uploaded");
            check(loaded.get(3).kind() == ItemStateMachine.Kind.VERIFYING
                            && "v2".equals(loaded.get(3).reuploadKey())
                            && Long.valueOf(77L).equals(loaded.get(3).getExpectedBytes()),
                    "A published original with its own key resumes verifying");

            // 9. Operations keep the fields in step with the state.
            Entry op = new Entry(item("dk_op", "OP.jpg", 1000L, 1000L, "image/jpeg"), "dk_op");
            op.start();
            op.fail("HTTP 404");
            check(op.getFailure() != null && op.getNote() == null, "fail sets the failure");
            op.retryFailed();
            check(op.getFailure() == null && op.kind() == ItemStateMachine.Kind.PENDING, "retryFailed clears it");
            boolean refused = false;
            try {
                op.remark("nope");
            } catch (IllegalStateException expected) {
                refused = true;
            }
            check(refused, "A remark is only for an exported item");
            op.start();
            op.retryAfter("timeout", 3);
            check("Retry 1/3: timeout".equals(op.getNote()) && op.getRetryCount() == 1, "retryAfter counts and notes");
            op.start();
            check(op.getNote() == null, "start clears the note");
            op.published(new PublishedCopy.Original("dk_op2"), 900L, new File(tmp.toFile(), "op.jpg"));
            check(op.awaitsReupload() && op.getBytesDownloaded() == 900L
                            && Long.valueOf(1000L).equals(op.getExpectedBytes()),
                    "published keeps the known size and records the copy");

            // 10. Items settled outside Morphe, or accepted for the trash, survive a reload; older
            //     builds read them as published, and a settled item as a plain saved copy.
            ExportSessionLedger settled = new ExportSessionLedger(ctx);
            settled.resetNewSession(acc, Arrays.asList(
                    item("g_orig", "G1.jpg", 1000L, 1000L, "image/jpeg"),
                    item("g_copy", "G2.jpg", 1000L, 1000L, "image/jpeg"),
                    item("g_both", "G3.jpg", 1000L, 1000L, "image/jpeg"),
                    item("g_trashing", "G4.jpg", 1000L, 1000L, "image/jpeg"),
                    item("g_trashed", "G5.jpg", 1000L, 1000L, "image/jpeg")), ExportMode.SAFE_OFFLOAD);
            List<Entry> gone = settled.getAllEntriesCopy();
            Step[] confirmed = {Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY, Step.VERIFY_CONFIRMED};
            EntrySteps.walk(EntrySteps.walk(gone.get(0), confirmed), Step.ORIGINAL_GONE);
            EntrySteps.walk(EntrySteps.walk(gone.get(1), confirmed), Step.COPY_DELETED);
            EntrySteps.walk(gone.get(2), Step.START, Step.DOWNLOADED, Step.REQUEST_VERIFY, Step.BOTH_GONE);
            EntrySteps.walk(gone.get(3), confirmed);
            gone.get(3).observed(new TargetObservation(OriginalPresence.PRESENT, Presence.PRESENT, Presence.PRESENT,
                    new LibraryReading(LibraryState.NONE, LibraryState.NONE)));
            gone.get(3).trashAccepted(new OriginalRow.Server("srv_trashing"));
            EntrySteps.walk(EntrySteps.walk(gone.get(4), confirmed), Step.TRASH_CONFIRMED);
            SessionSnapshot settledSnap = settled.buildSnapshot("OK", 0.0);
            check(settledSnap.doneCount == 4 && settledSnap.activeCount == 1,
                    "Settled items count as done, a trash under way as active: done=" + settledSnap.doneCount);
            settled.markDirty();
            settled.save(true);
            JSONArray savedEntries = new JSONObject(new String(Files.readAllBytes(ledgerFile.toPath()), "UTF-8"))
                    .optJSONArray("entries");
            String[] outcomes = {"ORIGINAL_GONE", "COPY_DELETED", "BOTH_GONE", "TRASHING", ""};
            boolean[] verifying = {false, false, false, true, false};
            boolean[] trashedFlags = {false, false, false, false, true};
            for (int i = 0; i < outcomes.length; i++) {
                JSONObject o = savedEntries.optJSONObject(i);
                check("PUBLISHED".equals(o.optString("status", "")) && outcomes[i].equals(o.optString("outcome", ""))
                                && o.optBoolean("verifying", false) == verifying[i] && o.optBoolean("isTrashed", false) == trashedFlags[i],
                        "Item " + i + " must save the flags older builds read, plus its outcome: " + o);
                check(gone.get(i).sanitizedFilename.equals(o.optString("copyPath", "")),
                        "Item " + i + " must save where its copy is: " + o);
            }
            check("srv_trashing".equals(savedEntries.optJSONObject(3).optString("trashedKey", ""))
                            && ("server-" + gone.get(4).itemKey).equals(savedEntries.optJSONObject(4).optString("trashedKey", ""))
                            && "".equals(savedEntries.optJSONObject(0).optString("trashedKey", "")),
                    "A trash saves the server key it went by, and only a trash does");
            ExportSessionLedger settledBack = new ExportSessionLedger(ctx);
            settledBack.loadFromDisk();
            List<Entry> back = settledBack.getAllEntriesCopy();
            check(back.get(0).kind() == ItemStateMachine.Kind.ORIGINAL_GONE
                            && back.get(1).kind() == ItemStateMachine.Kind.COPY_DELETED
                            && back.get(2).kind() == ItemStateMachine.Kind.BOTH_GONE
                            && back.get(3).kind() == ItemStateMachine.Kind.TRASHING
                            && back.get(4).kind() == ItemStateMachine.Kind.TRASHED,
                    "Every settled state survives a reload");
            check(back.get(3).target().getFile().equals(new CopyFile.At(gone.get(3).sanitizedFilename)),
                    "The copy's path survives a reload");
            check(back.get(3).target().getRow().equals(new OriginalRow.Server("srv_trashing"))
                            && back.get(4).target().getRow().equals(new OriginalRow.Server("server-" + gone.get(4).itemKey)),
                    "The trashed row's server key survives a reload");

            // 11. A file written before outcomes existed loads as it did.
            writeText(ledgerFile, "{\"state\":\"PAUSED\",\"entries\":["
                    + "{\"itemKey\":\"a\",\"dedupKey\":\"a\",\"filename\":\"A.jpg\",\"status\":\"PUBLISHED\","
                    + "\"newDedupKey\":\"a2\",\"verifying\":true,\"isTrashed\":false},"
                    + "{\"itemKey\":\"b\",\"dedupKey\":\"b\",\"filename\":\"B.jpg\",\"status\":\"PUBLISHED\","
                    + "\"newDedupKey\":\"b2\",\"verifying\":true,\"isTrashed\":true},"
                    + "{\"itemKey\":\"c\",\"dedupKey\":\"c\",\"filename\":\"C.jpg\",\"status\":\"PUBLISHED\","
                    + "\"newDedupKey\":\"c2\",\"verifying\":false,\"isTrashed\":false,"
                    + "\"error\":\"Photos has not moved this original to the trash yet\"},"
                    + "{\"itemKey\":\"d\",\"dedupKey\":\"d\",\"filename\":\"D.jpg\",\"status\":\"PUBLISHED\","
                    + "\"verifying\":false,\"isTrashed\":true}]}");
            ExportSessionLedger oldFormat = new ExportSessionLedger(ctx);
            oldFormat.loadFromDisk();
            List<Entry> oldEntries = oldFormat.getAllEntriesCopy();
            check(oldEntries.get(0).kind() == ItemStateMachine.Kind.VERIFYING
                            && oldEntries.get(1).kind() == ItemStateMachine.Kind.TRASHED
                            && oldEntries.get(2).kind() == ItemStateMachine.Kind.PUBLISHED
                            && oldEntries.get(2).getNote() == null,
                    "Old flags load as before, and a stale trash note is not kept");
            check(oldEntries.get(0).target().getFile() == CopyFile.Unrecorded.INSTANCE,
                    "A copy saved before paths were recorded has none");
            check(oldEntries.get(1).target().getRow() == OriginalRow.ByDedupKey.INSTANCE,
                    "An item an older build counted trashed has no recorded row, so it is checked by its dedup key");
            check(oldEntries.get(3).kind() == ItemStateMachine.Kind.PUBLISHED,
                    "An item counted trashed with no copy key of its own cannot have been offloaded: a saved copy");
        } finally {
            Files.walk(tmp).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
        System.out.println("Passed " + checks + " export ledger checks.");
    }

    private static void writeText(File file, String text) throws Exception {
        file.getParentFile().mkdirs();
        Files.write(file.toPath(), text.getBytes("UTF-8"));
    }
}
