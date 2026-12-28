package app.zaxor.extension.photos;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class PhotosQuotaHogsTest {

    @Test
    public void noQuotaColumnMeansNoQuery() {
        assertNull(PhotosQuotaHogs.listSql(new HashSet<>(Arrays.asList("dedup_key", "state"))));
    }

    @Test
    public void queryUsesOnlyColumnsThatExist() {
        Set<String> bare = new HashSet<>(Arrays.asList("dedup_key", "quota_charged_bytes", "capture_timestamp"));
        String sql = PhotosQuotaHogs.listSql(bare);
        assertTrue(sql.contains("quota_charged_bytes > 0"));
        assertFalse(sql.contains("filename"));
        assertFalse(sql.contains("trash_timestamp"));
        Set<String> full = new HashSet<>(bare);
        full.addAll(Arrays.asList("filename", "state", "trash_timestamp"));
        assertTrue(PhotosQuotaHogs.listSql(full).contains("MAX(filename)"));
    }

    @Test
    public void reportTotalsEverythingAndNamesOnlyTheLargest() {
        List<PhotosQuotaHogs.Item> items = Arrays.asList(
                new PhotosQuotaHogs.Item("k1", "big.mp4", 3L * 1024 * 1024 * 1024, true, 2024),
                new PhotosQuotaHogs.Item("k2", "mid.jpg", 1024 * 1024, false, 2023),
                new PhotosQuotaHogs.Item("k3", "small.jpg", 1024, false, 2023));
        String text = PhotosQuotaHogs.formatReport(items, false, 2);
        assertTrue(text.contains("3 items count against your storage"));
        assertTrue(text.contains("Videos: 1"));
        assertTrue(text.contains("Photos: 2"));
        assertTrue(text.contains("big.mp4"));
        assertTrue(text.contains("mid.jpg"));
        assertFalse(text.contains("small.jpg"));
        assertTrue(text.contains("+1 more"));
        assertTrue("newest year first", text.indexOf("2024: ") > 0 && text.indexOf("2024: ") < text.indexOf("2023: "));
    }

    @Test
    public void itemsOpenByTheirMediaKey() {
        // The gateway falls back to the home screen unless the link also names the account.
        assertEquals("https://photos.google.com/link/photo?key=AF1_a-b&obfsgid=123",
                PhotosQuotaHogs.itemUrl("AF1_a-b", "123"));
        assertNull(PhotosQuotaHogs.itemUrl(null, "123"));
        assertNull(PhotosQuotaHogs.itemUrl("", "123"));
        assertNull(PhotosQuotaHogs.itemUrl("a&b=c", "123"));
        assertNull(PhotosQuotaHogs.itemUrl("AF1_a-b", null));
        assertNull(PhotosQuotaHogs.itemUrl("AF1_a-b", "1&2"));
        assertEquals(12, PhotosQuotaHogs.accountId("gphotos12.db"));
        assertEquals(-1, PhotosQuotaHogs.accountId("gphotos-shared.db"));
        Set<String> columns = new HashSet<>(Arrays.asList("dedup_key", "quota_charged_bytes", "media_key"));
        assertTrue(PhotosQuotaHogs.listSql(columns).contains("MAX(media_key)"));
        // In real libraries media_key is a "local:" placeholder; the cloud key is remote_media_key.
        columns.add("remote_media_key");
        assertTrue(PhotosQuotaHogs.listSql(columns).contains("MAX(remote_media_key)"));
    }

    @Test
    public void emptyListSaysNothingCounts() {
        assertTrue(PhotosQuotaHogs.formatReport(Collections.emptyList(), false, 2)
                .startsWith("No synced item counts against your storage."));
    }
}
