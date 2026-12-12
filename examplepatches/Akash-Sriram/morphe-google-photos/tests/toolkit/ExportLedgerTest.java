import android.content.Context;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.ItemStatus;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionSnapshot;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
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
            ledger.resetNewSession(acc, Arrays.asList(dupA, dupB, vid), true);

            List<Entry> entries = ledger.getAllEntriesCopy();
            check(entries.size() == 3, "Expected 3 entries in ledger");
            check(!entries.get(0).stageFilename.equals(entries.get(1).stageFilename),
                    "Same filename across different dedupKeys must produce unique stageFilename hashes");
            check(entries.get(2).isLarge && !entries.get(0).isLarge,
                    "80 MB video must route to large lane; 1 KB photo must route to small lane");

            // 2. Simulate partial stage bytes on ACTIVE item and process-death reload from disk
            Entry activeEntry = entries.get(0);
            activeEntry.status = ItemStatus.ACTIVE;
            File stageActive = ledger.getStageFile(activeEntry);
            try (FileOutputStream fos = new FileOutputStream(stageActive)) {
                fos.write(new byte[512]);
            }
            Entry doneEntry = entries.get(1);
            doneEntry.status = ItemStatus.PUBLISHED;
            doneEntry.bytesDownloaded = 2000L;
            doneEntry.dedupTagged = false;

            Entry failEntry = entries.get(2);
            failEntry.status = ItemStatus.FAILED;
            failEntry.retryCount = 3;
            failEntry.error = "HTTP 500";
            File orphanStage = new File(ledger.getStageDir(), "orphan.part");
            try (FileOutputStream fos = new FileOutputStream(orphanStage)) {
                fos.write(new byte[128]);
            }
            ledger.markDirty();
            ledger.save(true);

            ExportSessionLedger reloaded = new ExportSessionLedger(ctx);
            check(reloaded.loadFromDisk(), "Reloaded ledger should exist and have entries");
            check(reloaded.state == SessionState.PAUSED,
                    "Interrupted RUNNING session must reload as PAUSED, got " + reloaded.state);
            List<Entry> rEntries = reloaded.getAllEntriesCopy();
            check(rEntries.get(0).status == ItemStatus.PENDING && rEntries.get(0).bytesDownloaded == 512L,
                    "ACTIVE item must recover to PENDING with bytesDownloaded matching .part file (512)");
            check(rEntries.get(1).status == ItemStatus.PUBLISHED && !rEntries.get(1).dedupTagged,
                    "dedupTagged=false flag must survive ledger persistence");
            check(reloaded.getPublishedItemKeys().equals(Collections.singleton("dk_beta")),
                    "Published keys set mismatch");

            // 3. Stage sweep preserves PAUSED pending stage files, deletes orphans
            reloaded.sweepUnusedStageFiles();
            check(stageActive.exists(), "Valid PENDING .part file must survive sweep while PAUSED");
            check(!orphanStage.exists(), "Orphan stage file must be swept");

            // 4. Retry failed resets ONLY FAILED items
            int retried = reloaded.prepareRetryFailed();
            check(retried == 1, "Expected 1 FAILED item reset for retry");
            check(reloaded.getAllEntriesCopy().get(2).status == ItemStatus.PENDING
                            && reloaded.getAllEntriesCopy().get(2).retryCount == 0,
                    "Failed entry should reset to PENDING with retryCount=0");
            check(reloaded.getAllEntriesCopy().get(1).status == ItemStatus.PUBLISHED,
                    "PUBLISHED entry must remain untouched after prepareRetryFailed");

            // 5. Snapshot math & ETA sanity
            SessionSnapshot snap = reloaded.buildSnapshot("OK", 2.0);
            check(snap.totalCount == 3 && snap.doneCount == 1 && snap.pendingCount == 2 && snap.failedCount == 0,
                    "Snapshot counts mismatch");
            check(snap.etaSeconds > 0L, "ETA should be positive with pending bytes and 2.0 MB/s speed");
        } finally {
            Files.walk(tmp).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
        System.out.println("Passed " + checks + " export ledger checks.");
    }
}
