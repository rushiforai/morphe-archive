/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.SettingsReset;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

public class ZaloRecalledMessageVaultTest {

    @Test
    public void defaultsAutoEnableAntiRecallBadgeAndHistoryVaultOnInstall() {
        assertTrue(ZaloRecalledMessageKeeper.DEFAULT_ENABLED);
        assertTrue(ZaloRecalledMessageKeeper.DEFAULT_BADGE_ENABLED);
        assertTrue(ZaloRecalledMessageKeeper.DEFAULT_VAULT_LOG_ENABLED);
    }

    @Test
    public void keepsOnlyIncomingRecallsWhenEnabled() {
        assertTrue(ZaloRecalledMessageKeeper.shouldKeepIncoming(true, "peer_123", "me_999"));
        assertFalse(ZaloRecalledMessageKeeper.shouldKeepIncoming(false, "peer_123", "me_999"));
        assertFalse(ZaloRecalledMessageKeeper.shouldKeepIncoming(true, "me_999", "me_999"));
        assertFalse(ZaloRecalledMessageKeeper.shouldKeepIncoming(true, "0", "me_999"));
        assertFalse(ZaloRecalledMessageKeeper.shouldKeepIncoming(true, "", "me_999"));
        assertFalse(ZaloRecalledMessageKeeper.shouldKeepIncoming(true, "peer_123", ""));
        assertFalse(ZaloRecalledMessageKeeper.shouldKeepIncoming(true, null, "me_999"));
    }

    @Test
    public void deferredBatchInterceptionRequiresDeferredFlagAndIncomingSender() {
        assertTrue(ZaloRecalledMessageKeeper.shouldInterceptDeferredBatch(true, true, "peer_1", "me_9"));
        assertFalse(ZaloRecalledMessageKeeper.shouldInterceptDeferredBatch(false, true, "peer_1", "me_9"));
        assertFalse(ZaloRecalledMessageKeeper.shouldInterceptDeferredBatch(true, false, "peer_1", "me_9"));
        assertFalse(ZaloRecalledMessageKeeper.shouldInterceptDeferredBatch(true, true, "me_9", "me_9"));
    }

    @Test
    public void formatsAndSplitsRecalledFootersCleanly() {
        String viLabel = "\u0110\u00e3 thu h\u1ed3i";
        String formatted = ZaloRecalledMessageKeeper.formatFooterString("09:15", viLabel);
        assertEquals("09:15  \u00b7  " + viLabel + " ", formatted);
        assertArrayEquals(new String[] { "09:15", viLabel },
            ZaloRecalledMessageKeeper.splitFooter(formatted, viLabel));

        String bare = ZaloRecalledMessageKeeper.formatFooterString("", "Recalled");
        assertEquals(" Recalled ", bare);
        assertArrayEquals(new String[] { "", "Recalled" },
            ZaloRecalledMessageKeeper.splitFooter(bare, "Recalled"));

        assertArrayEquals(new String[] { "14:20", "Recalled" },
            ZaloRecalledMessageKeeper.splitFooter("14:20 - Recalled", "Recalled"));

        assertNull(ZaloRecalledMessageKeeper.splitFooter("09:15", viLabel));
        assertNull(ZaloRecalledMessageKeeper.splitFooter(null, viLabel));
    }

    @Test
    public void vaultJsonRoundTripDeduplicatesCapsAndDeletes() {
        List<ZaloRecalledVaultStore.Entry> list = new ArrayList<>();
        ZaloRecalledVaultStore.Entry e1 = new ZaloRecalledVaultStore.Entry(
            "u1:g:100", 1_700_000_000_000L, 1_700_000_005_000L, "c1", "u1",
            "Nguy\u1ec5n V\u0103n A", "", 0, "Chuy\u1ec3n kho\u1ea3n 500k nh\u00e9", "", 0);
        ZaloRecalledVaultStore.Entry dup = new ZaloRecalledVaultStore.Entry(
            "u1:g:100", 1_700_000_000_000L, 1_700_000_010_000L, "c1", "u1",
            "Nguy\u1ec5n V\u0103n A", "", 0, "B\u1ea3n c\u1eadp nh\u1eadt", "", 0);
        ZaloRecalledVaultStore.Entry media = new ZaloRecalledVaultStore.Entry(
            "u2:g:101", 1_700_000_020_000L, 1_700_000_025_000L, "g9", "u2",
            "Tr\u1ea7n B", "Nh\u00f3m KazeXor", 2, "\u1ea2nh h\u00f3a \u0111\u01a1n", "/cache/img.jpg", 1);
        ZaloRecalledVaultStore.Entry third = new ZaloRecalledVaultStore.Entry(
            "u3:g:102", 1_700_000_030_000L, 1_700_000_035_000L, "c3", "u3",
            "L\u00ea C", "", 6, "", "", 2);

        list = ZaloRecalledVaultStore.addEntry(list, e1, 2);
        list = ZaloRecalledVaultStore.addEntry(list, dup, 2);
        assertEquals(1, list.size());
        assertEquals("B\u1ea3n c\u1eadp nh\u1eadt", list.get(0).text);

        list = ZaloRecalledVaultStore.addEntry(list, media, 2);
        list = ZaloRecalledVaultStore.addEntry(list, third, 2);
        assertEquals(2, list.size());
        assertEquals("u3:g:102", list.get(0).id);
        assertEquals("u2:g:101", list.get(1).id);

        String json = ZaloRecalledVaultStore.toJson(list, true);
        List<ZaloRecalledVaultStore.Entry> restored = ZaloRecalledVaultStore.fromJson(json);
        assertEquals(2, restored.size());
        assertEquals("Tr\u1ea7n B \u00b7 Nh\u00f3m KazeXor", restored.get(1).displayTitle(true));
        assertTrue(restored.get(1).isMedia());
        assertEquals("[H\u00ecnh \u1ea3nh] \u1ea2nh h\u00f3a \u0111\u01a1n", restored.get(1).displayBody(true));
        assertEquals("[Video]", restored.get(0).displayBody(true));

        List<ZaloRecalledVaultStore.Entry> afterDelete = ZaloRecalledVaultStore.removeEntryById(restored, "u3:g:102");
        assertEquals(1, afterDelete.size());
        assertEquals("u2:g:101", afterDelete.get(0).id);

        assertTrue(ZaloRecalledVaultStore.fromJson("not valid json").isEmpty());
    }

    @Test
    public void vaultDiacriticInsensitiveSearchCategoryFilterAndPlainTextExport() {
        List<ZaloRecalledVaultStore.Entry> items = Arrays.asList(
            new ZaloRecalledVaultStore.Entry("1", 1000L, 2000L, "c1", "u1",
                "Anh T\u00fa", "", 0, "L\u01b0u tin nh\u1eafn thu h\u1ed3i ngay", "", 0),
            new ZaloRecalledVaultStore.Entry("2", 3000L, 4000L, "c2", "u2",
                "Minh", "", 2, "H\u00f3a \u0111\u01a1n \u0111i\u1ec7n", "/tmp/a.jpg", 1)
        );

        assertEquals(1, ZaloRecalledVaultStore.filterEntries(items, ZaloRecalledVaultStore.CAT_TEXT, "").size());
        assertEquals(1, ZaloRecalledVaultStore.filterEntries(items, ZaloRecalledVaultStore.CAT_MEDIA, "").size());
        assertEquals(1, ZaloRecalledVaultStore.filterEntries(items, ZaloRecalledVaultStore.CAT_ALL, "luu tin nhan").size());
        assertEquals(1, ZaloRecalledVaultStore.filterEntries(items, ZaloRecalledVaultStore.CAT_ALL, "hoa don").size());

        String txt = ZaloRecalledVaultStore.renderPlainText(items, true);
        assertNotNull(txt);
        assertTrue(txt.contains("Anh T\u00fa"));
        assertTrue(txt.contains("L\u01b0u tin nh\u1eafn thu h\u1ed3i ngay"));
        assertTrue(txt.contains("[H\u00ecnh \u1ea3nh] H\u00f3a \u0111\u01a1n \u0111i\u1ec7n"));
    }

    @Test
    public void portableBackupIncludesTogglesAndExcludesLocalRecallIds() {
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.RECALLED_MESSAGE_VAULT));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.RECALLED_MESSAGE_BADGE));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.RECALLED_MESSAGE_VAULT_LOG));
        assertFalse(SettingsBackup.isBackupableKey("recalled_ids_account123"));

        Map<String, Object> prefs = new LinkedHashMap<>();
        prefs.put(ZaxorPrefs.RECALLED_MESSAGE_VAULT, true);
        prefs.put("recalled_ids_account123", java.util.Collections.singleton("hash1"));
        List<String> resettable = SettingsReset.keysToReset(prefs);
        assertTrue(resettable.contains(ZaxorPrefs.RECALLED_MESSAGE_VAULT));
        assertFalse(resettable.contains("recalled_ids_account123"));
    }

    @Test
    public void recalledMediaVaultClassifiesArchivesSurvivesSourceDeletionAndEnforcesLruCap() throws Exception {
        // Granular media kind classification
        assertEquals(ZaloRecalledVaultStore.CAT_TEXT, ZaloRecalledVaultStore.mediaKindOf(0, ""));
        assertEquals(ZaloRecalledVaultStore.CAT_PHOTO_VIDEO, ZaloRecalledVaultStore.mediaKindOf(2, "/cache/p.jpg"));
        assertEquals(ZaloRecalledVaultStore.CAT_VOICE, ZaloRecalledVaultStore.mediaKindOf(10, "/cache/v.m4a"));
        assertEquals(ZaloRecalledVaultStore.CAT_STICKER_FILE, ZaloRecalledVaultStore.mediaKindOf(15, "/cache/doc.pdf"));

        List<ZaloRecalledVaultStore.Entry> mixed = Arrays.asList(
            new ZaloRecalledVaultStore.Entry("t1", 1000L, 1000L, "c", "u", "A", "", 0, "hello", "", "", 0),
            new ZaloRecalledVaultStore.Entry("p1", 2000L, 2000L, "c", "u", "A", "", 2, "", "/x.jpg", "/a/p1.jpg", 0),
            new ZaloRecalledVaultStore.Entry("v1", 3000L, 3000L, "c", "u", "A", "", 10, "", "/v.m4a", "/a/v1.m4a", 0),
            new ZaloRecalledVaultStore.Entry("s1", 4000L, 4000L, "c", "u", "A", "", 15, "doc.pdf", "/d.pdf", "", 0)
        );
        assertEquals(1, ZaloRecalledVaultStore.filterEntries(mixed, ZaloRecalledVaultStore.CAT_PHOTO_VIDEO, "").size());
        assertEquals(1, ZaloRecalledVaultStore.filterEntries(mixed, ZaloRecalledVaultStore.CAT_VOICE, "").size());
        assertEquals(1, ZaloRecalledVaultStore.filterEntries(mixed, ZaloRecalledVaultStore.CAT_STICKER_FILE, "").size());
        assertEquals(3, ZaloRecalledVaultStore.filterEntries(mixed, ZaloRecalledVaultStore.CAT_MEDIA, "").size());

        // JSON preserves archivedMediaPath
        List<ZaloRecalledVaultStore.Entry> parsed = ZaloRecalledVaultStore.fromJson(
            ZaloRecalledVaultStore.toJson(mixed, false));
        assertEquals("/a/p1.jpg", parsed.get(1).archivedMediaPath);
        assertEquals("/a/v1.m4a", parsed.get(2).archivedMediaPath);
        assertTrue(ZaloRecalledVaultStore.isImageLike(parsed.get(1)));
        assertTrue(ZaloRecalledVaultStore.isVoiceLike(parsed.get(2)));

        // Confined archiving + source deletion survival + oversized rejection + LRU eviction
        java.io.File root = java.nio.file.Files.createTempDirectory("zaxor_rec_media_test").toFile();
        java.io.File srcDir = new java.io.File(root, "zalo_cache");
        java.io.File mediaDir = new java.io.File(root, ZaloRecalledVaultStore.MEDIA_DIR_NAME);
        assertTrue(srcDir.mkdirs());
        try {
            java.io.File img1 = new java.io.File(srcDir, "photo1.jpg");
            java.io.File img2 = new java.io.File(srcDir, "photo2.jpg");
            java.io.File tooBig = new java.io.File(srcDir, "huge.mp4");
            java.nio.file.Files.write(img1.toPath(), new byte[100]);
            java.nio.file.Files.write(img2.toPath(), new byte[100]);
            java.nio.file.Files.write(tooBig.toPath(), new byte[500]);

            // Oversized file (> maxSingleBytes=250) must be rejected
            assertNull(ZaloRecalledVaultStore.archiveMediaFileIntoDir(mediaDir, "big", tooBig, 6, 250, 1000));

            // Archive img1, then delete original -> archived copy must survive intact!
            java.io.File archived1 = ZaloRecalledVaultStore.archiveMediaFileIntoDir(mediaDir, "e1", img1, 2, 250, 150);
            assertNotNull(archived1);
            assertTrue(archived1.isFile());
            assertTrue(ZaloRecalledVaultStore.isConfinedArchivedMediaInDir(mediaDir, archived1));
            assertFalse(ZaloRecalledVaultStore.isConfinedArchivedMediaInDir(mediaDir, new java.io.File(root, "escape.jpg")));
            assertTrue(img1.delete());
            assertEquals(100L, archived1.length());
            // Make archived1 clearly older so LRU evicts it when archived2 pushes total (200) over cap (150)
            assertTrue(archived1.setLastModified(System.currentTimeMillis() - 60_000L));

            java.io.File archived2 = ZaloRecalledVaultStore.archiveMediaFileIntoDir(mediaDir, "e2", img2, 2, 250, 150);
            assertNotNull(archived2);
            assertTrue(archived2.isFile());
            assertFalse("LRU cap (150 bytes) should evict oldest archived file", archived1.exists());
        } finally {
            deleteRec(root);
        }
    }

    private static void deleteRec(java.io.File f) {
        if (f == null || !f.exists()) return;
        java.io.File[] children = f.listFiles();
        if (children != null) {
            for (java.io.File c : children) deleteRec(c);
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
