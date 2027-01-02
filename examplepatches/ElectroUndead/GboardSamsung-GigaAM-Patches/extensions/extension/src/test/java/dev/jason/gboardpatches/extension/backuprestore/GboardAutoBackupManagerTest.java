package dev.jason.gboardpatches.extension.backuprestore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public final class GboardAutoBackupManagerTest {

    @Test
    public void normalizeScheduleRejectsUnknownValues() {
        assertEquals(GboardAutoBackupSettings.SCHEDULE_OFF,
                GboardAutoBackupSettings.normalizeSchedule(null));
        assertEquals(GboardAutoBackupSettings.SCHEDULE_OFF,
                GboardAutoBackupSettings.normalizeSchedule("hourly"));
        assertEquals(GboardAutoBackupSettings.SCHEDULE_DAILY,
                GboardAutoBackupSettings.normalizeSchedule("daily"));
        assertEquals(GboardAutoBackupSettings.SCHEDULE_WEEKLY,
                GboardAutoBackupSettings.normalizeSchedule("weekly"));
        assertEquals(GboardAutoBackupSettings.SCHEDULE_MONTHLY,
                GboardAutoBackupSettings.normalizeSchedule("monthly"));
    }

    @Test
    public void isDueRespectsScheduleFolderIntervalAndFailureBackoff() {
        String uri = "content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FGboardSamsung";
        long now = 1_800_000_000_000L;

        assertFalse(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_OFF, uri, 0L, 0L, "", now));
        assertFalse(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_DAILY, "", 0L, 0L, "", now));

        // First scheduled backup is immediately due when folder is set.
        assertTrue(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_DAILY, uri, 0L, 0L, "", now));

        // Before daily interval elapses -> not due; at daily interval -> due.
        assertFalse(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_DAILY, uri,
                now - GboardAutoBackupSettings.INTERVAL_DAILY_MS + 1_000L, 0L, "", now));
        assertTrue(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_DAILY, uri,
                now - GboardAutoBackupSettings.INTERVAL_DAILY_MS, 0L, "", now));

        // Weekly and monthly intervals.
        assertFalse(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_WEEKLY, uri,
                now - GboardAutoBackupSettings.INTERVAL_DAILY_MS * 6L, 0L, "", now));
        assertTrue(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_WEEKLY, uri,
                now - GboardAutoBackupSettings.INTERVAL_WEEKLY_MS, 0L, "", now));
        assertTrue(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_MONTHLY, uri,
                now - GboardAutoBackupSettings.INTERVAL_MONTHLY_MS, 0L, "", now));

        // Failure backoff suppresses immediate retry for 6 hours.
        assertFalse(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_DAILY, uri, 0L,
                now - GboardAutoBackupSettings.FAILURE_RETRY_BACKOFF_MS + 60_000L,
                "permission_revoked", now));
        assertTrue(GboardAutoBackupSettings.isDue(
                GboardAutoBackupSettings.SCHEDULE_DAILY, uri, 0L,
                now - GboardAutoBackupSettings.FAILURE_RETRY_BACKOFF_MS,
                "permission_revoked", now));
    }

    @Test
    public void formatFolderDisplayNameExtractsReadablePath() {
        assertEquals("Documents/GboardSamsung",
                GboardAutoBackupSettings.formatFolderDisplayName(
                        "content://com.android.externalstorage.documents/tree/primary%3ADocuments%2FGboardSamsung"));
        assertEquals("Backups/Gboard",
                GboardAutoBackupSettings.formatFolderDisplayName(
                        "content://com.android.externalstorage.documents/tree/1234-5678%3ABackups%2FGboard"));
        assertEquals("", GboardAutoBackupSettings.formatFolderDisplayName(""));
    }

    @Test
    public void selectFilesToPruneKeepsNewestThreeAndIgnoresUnrelatedFiles() {
        List<GboardAutoBackupManager.BackupFileEntry> entries = Arrays.asList(
                new GboardAutoBackupManager.BackupFileEntry("doc1", "gboard-patches-auto-backup-2026-12-20-100000.json", 100L),
                new GboardAutoBackupManager.BackupFileEntry("doc2", "gboard-patches-auto-backup-2026-12-21-100000.json", 200L),
                new GboardAutoBackupManager.BackupFileEntry("doc3", "gboard-patches-auto-backup-2026-12-22-100000.json", 300L),
                new GboardAutoBackupManager.BackupFileEntry("doc4", "gboard-patches-auto-backup-2026-12-23-100000.json", 400L),
                new GboardAutoBackupManager.BackupFileEntry("doc5", "gboard-patches-auto-backup-2026-12-24-100000.json", 500L),
                new GboardAutoBackupManager.BackupFileEntry("manual", "gboard-patches-backup.json", 50L),
                new GboardAutoBackupManager.BackupFileEntry("other", "notes.txt", 10L)
        );
        List<GboardAutoBackupManager.BackupFileEntry> pruned =
                GboardAutoBackupManager.selectFilesToPrune(entries, "doc5", 3);

        assertEquals(2, pruned.size());
        assertEquals("doc2", pruned.get(0).documentId);
        assertEquals("doc1", pruned.get(1).documentId);
    }

    @Test
    public void buildBackupFileNameUsesManagedPrefixAndJsonExtension() {
        String name = GboardAutoBackupManager.buildBackupFileName(1_798_315_200_000L);
        assertTrue(name.startsWith(GboardAutoBackupManager.FILE_PREFIX));
        assertTrue(name.endsWith(GboardAutoBackupManager.FILE_EXTENSION));
    }
}
