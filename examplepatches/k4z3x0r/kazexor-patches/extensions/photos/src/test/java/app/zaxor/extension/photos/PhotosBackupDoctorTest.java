package app.zaxor.extension.photos;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static app.zaxor.extension.photos.PhotosBackupDoctor.Reason.*;
import static org.junit.Assert.*;

public class PhotosBackupDoctorTest {

    // Persisted upload states: 0 unknown, 1 finished, 2 pending, 3 failed, 4 preview finished.

    @Test
    public void classifiesEachReason() {
        assertEquals(FOLDER_OFF, PhotosBackupDoctor.classify(null, 0, 0, false, false));
        assertEquals(NOT_QUEUED, PhotosBackupDoctor.classify(null, 0, 0, true, false));
        assertEquals(WAITING, PhotosBackupDoctor.classify(2, 0, 0, true, false));
        assertEquals(WAITING, PhotosBackupDoctor.classify(4, 0, 0, true, false));
        assertEquals(RETRYING, PhotosBackupDoctor.classify(2, 0, 3, true, false));
        assertEquals(FAILED, PhotosBackupDoctor.classify(3, 0, 0, true, false));
        assertEquals(FAILED, PhotosBackupDoctor.classify(2, 6, 1, true, false));
    }

    @Test
    public void anItemOnlyInTheQueueTableIsWaiting() {
        assertEquals(WAITING, PhotosBackupDoctor.classify(null, 0, 0, true, true));
        assertEquals("a manual upload is queued even when its folder is off",
                WAITING, PhotosBackupDoctor.classify(null, 0, 0, false, true));
        Set<String> none = new HashSet<>();
        assertFalse(PhotosBackupDoctor.listSql(none, none, none).contains("backup_queue"));
        assertTrue(PhotosBackupDoctor.listSql(none, none, new HashSet<>(Arrays.asList("in_locked_folder"))).contains("backup_queue"));
    }

    @Test
    public void finishedUploadIsNotReportedEvenWithoutCloudCopyYet() {
        assertNull(PhotosBackupDoctor.classify(1, 0, 0, true, false));
        assertNull(PhotosBackupDoctor.classify(1, 0, 0, false, false));
    }

    @Test
    public void failureCodesHaveText() {
        assertEquals("File too large", PhotosBackupDoctor.failureText(6, false));
        for (int code = 1; code <= 13; code++) {
            assertFalse("8.4 failure " + code, PhotosBackupDoctor.failureText(code, false).contains("(code"));
        }
        assertEquals("Upload failed (code 99)", PhotosBackupDoctor.failureText(99, false));
    }

    @Test
    public void listQueryUsesOnlyColumnsThatExist() {
        Set<String> bare = new HashSet<>(Arrays.asList("dedup_key", "content_uri"));
        String sql = PhotosBackupDoctor.listSql(bare, bare, bare);
        assertFalse(sql.contains("trash_timestamp"));
        assertFalse(sql.contains("l.bucket_id"));
        assertTrue(sql.contains("NOT EXISTS (SELECT 1 FROM remote_media"));
        assertTrue("files Photos has not hashed yet are not missing backups", sql.contains("NOT LIKE 'fake:%'"));
        assertTrue(sql.contains("b.in_locked_folder = 0"));
        Set<String> full = new HashSet<>(bare);
        full.addAll(Arrays.asList("state", "trash_timestamp", "bucket_id", "in_camera_folder", "folder_name"));
        assertTrue(PhotosBackupDoctor.listSql(full, bare, bare).contains("l.in_camera_folder"));
    }

    @Test
    public void anUnconfirmedUploadIsNotABackup() {
        Set<String> remote = new HashSet<>(Arrays.asList("remote_media_key", "media_key"));
        assertTrue(PhotosBackupDoctor.listSql(remote, remote, remote).contains("NOT LIKE 'local:%'"));
    }

    @Test
    public void ledgerKeepsOneEntryPerDayAndShowsTheTrend() {
        String ledger = PhotosBackupDoctor.recordDay("", 100, 9, 4);
        assertEquals("", PhotosBackupDoctor.trend(ledger, false));
        ledger = PhotosBackupDoctor.recordDay(ledger, 100, 8, 3);
        ledger = PhotosBackupDoctor.recordDay(ledger + ",broken", 103, 2, 0);
        assertEquals("100:8:3,103:2:0", ledger);
        assertEquals("Compared with 3 days ago: not backed up 8 \u2192 2, failed 3 \u2192 0\n\n",
                PhotosBackupDoctor.trend(ledger, false));
        for (int day = 104; day < 200; day++) ledger = PhotosBackupDoctor.recordDay(ledger, day, 1, 1);
        assertEquals(30, ledger.split(",").length);
    }

    @Test
    public void listIsNotCappedSoTheTotalIsReal() {
        assertFalse(PhotosBackupDoctor.listSql(new HashSet<>(), new HashSet<>(), new HashSet<>()).contains("LIMIT"));
    }

    @Test
    public void saysToCheckBackupOnlyWhenNothingIsQueued() {
        PhotosBackupDoctor.Item idle = new PhotosBackupDoctor.Item("k1", "a.jpg", NOT_QUEUED, 0);
        PhotosBackupDoctor.Item queued = new PhotosBackupDoctor.Item("k2", "b.jpg", WAITING, 0);
        assertTrue(PhotosBackupDoctor.formatReport(Collections.singletonList(idle), false, 5)
                .contains("check that Backup is on"));
        assertFalse(PhotosBackupDoctor.formatReport(Arrays.asList(idle, queued), false, 5)
                .contains("check that Backup is on"));
    }

    @Test
    public void retryOnlyTouchesFailedRows() {
        assertTrue(PhotosBackupDoctor.RETRY_SQL.contains("(state = 3 OR permanent_failure_reason > 0)"));
        assertTrue(PhotosBackupDoctor.RETRY_SQL.contains("dedup_key = ?"));
        assertTrue(PhotosBackupDoctor.RETRY_SQL.contains("in_locked_folder = 0"));
        assertTrue(PhotosBackupDoctor.CLEAR_LOCAL_FAILURE_SQL.contains("has_upload_permanently_failed = 1"));
    }

    @Test
    public void reportGroupsByReasonAndCapsNames() {
        List<PhotosBackupDoctor.Item> items = Arrays.asList(
                new PhotosBackupDoctor.Item("k1", "DCIM/a.jpg", FAILED, 6),
                new PhotosBackupDoctor.Item("k2", "b.jpg", WAITING, 0),
                new PhotosBackupDoctor.Item("k3", "c.jpg", WAITING, 0));
        String text = PhotosBackupDoctor.formatReport(items, false, 1);
        assertTrue(text.contains("3 not backed up"));
        assertTrue(text.contains("DCIM/a.jpg — File too large"));
        assertTrue(text.contains("Waiting to upload (2)"));
        assertTrue(text.contains("+1 more"));
        assertFalse(text.contains("c.jpg"));
        assertEquals("Everything on this phone is backed up.",
                PhotosBackupDoctor.formatReport(Collections.emptyList(), false, 1));
    }
}
