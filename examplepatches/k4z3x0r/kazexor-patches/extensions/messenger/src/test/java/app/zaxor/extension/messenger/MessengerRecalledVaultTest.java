/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.messenger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MessengerRecalledVaultTest {
    private File tempDir;

    @Before
    public void setUp() throws Exception {
        MessengerSettings.clearTestState();
        MessengerRecalledMessageKeeper.resetForTest();
        tempDir = Files.createTempDirectory("zaxor_msg_vault_test").toFile();
        MessengerRecalledVaultStore.setTestBaseDir(tempDir);
    }

    @After
    public void tearDown() {
        MessengerRecalledVaultStore.setTestBaseDir(null);
        deleteRecursive(tempDir);
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    @Test
    public void snapshotPromotesToVaultAndPersistsAcrossColdReload() {
        MessengerRecalledVaultStore.VaultEntry snap = new MessengerRecalledVaultStore.VaultEntry(
                "m_abc123", "9876543210987654", "ONE_TO_ONE:100:200", "200", "Anh Tú",
                false, MessengerRecalledVaultStore.TYPE_TEXT,
                "Tin nhắn bí mật cần lưu lại", "", "", "", 0L, 1_700_000_000_000L, 0L, "threadview");
        MessengerRecalledVaultStore.recordSnapshot(snap);
        MessengerRecalledVaultStore.flushIoForTest();

        // Found by both messageId and offlineId
        assertNotNull(MessengerRecalledVaultStore.findRecalledOrSnapshot("m_abc123", ""));
        assertNotNull(MessengerRecalledVaultStore.findRecalledOrSnapshot("", "9876543210987654"));

        // Promote to permanent Vault upon recall
        MessengerRecalledVaultStore.recordRecalled(snap.withRecalledTimestamp(1_700_000_005_000L, "threadview"));
        MessengerRecalledVaultStore.flushIoForTest();
        assertEquals(1, MessengerRecalledVaultStore.getCount());

        // Simulate cold process restart by clearing in-memory caches and reloading from disk
        MessengerRecalledVaultStore.setTestBaseDir(tempDir);
        assertEquals(1, MessengerRecalledVaultStore.getCount());
        MessengerRecalledVaultStore.VaultEntry reloaded =
                MessengerRecalledVaultStore.findRecalled("m_abc123", "");
        assertNotNull(reloaded);
        assertEquals("Anh Tú", reloaded.senderName);
        assertEquals("Tin nhắn bí mật cần lưu lại", reloaded.text);
        assertEquals(1_700_000_005_000L, reloaded.recalledTimestampMs);
    }

    @Test
    public void deduplicationMergesRicherFieldsAndEnforces500Cap() {
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                "m_dup", "111", "ONE_TO_ONE:1:2", "2", "", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "Nội dung gốc", "", "", "",
                0L, 1000L, 2000L, "notification"));
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                "m_dup", "111", "ONE_TO_ONE:1:2", "2", "Nguyễn Văn A", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "", "", "", "",
                0L, 1000L, 3000L, "threadview"));
        assertEquals(1, MessengerRecalledVaultStore.getCount());
        MessengerRecalledVaultStore.VaultEntry merged = MessengerRecalledVaultStore.findRecalled("m_dup", "");
        assertNotNull(merged);
        assertEquals("Nguyễn Văn A", merged.senderName);
        assertEquals("Nội dung gốc", merged.text);

        for (int i = 0; i < 520; i++) {
            MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                    "m_cap_" + i, "", "ONE_TO_ONE:1:2", "2", "Sender", false,
                    MessengerRecalledVaultStore.TYPE_TEXT, "msg " + i, "", "", "",
                    0L, 1000L + i, 2000L + i, "threadview"));
        }
        assertEquals(MessengerRecalledVaultStore.MAX_VAULT_ENTRIES, MessengerRecalledVaultStore.getCount());
        assertNull(MessengerRecalledVaultStore.findRecalled("m_dup", ""));
        assertNotNull(MessengerRecalledVaultStore.findRecalled("m_cap_519", ""));
    }

    @Test
    public void diacriticSearchAndCategoryFiltersWorkCorrectly() {
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                "m1", "", "t1", "1", "Nguyễn Hải", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "Đi ăn phở bò", "", "", "",
                0L, 1000L, 2000L, "threadview"));
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                "m2", "", "t1", "1", "Trần Bình", false,
                MessengerRecalledVaultStore.TYPE_PHOTO, "Ảnh du lịch Đà Lạt", "", "", "",
                0L, 1001L, 2001L, "threadview"));
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                "m3", "", "t1", "1", "Lê Cẩm", false,
                MessengerRecalledVaultStore.TYPE_AUDIO, "", "", "", "",
                12_000L, 1002L, 2002L, "threadview"));
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                "m4", "", "t1", "1", "Phạm Dũng", false,
                MessengerRecalledVaultStore.TYPE_STICKER, "Gấu cười", "", "", "",
                0L, 1003L, 2003L, "threadview"));

        List<MessengerRecalledVaultStore.VaultEntry> all =
                MessengerRecalledVaultStore.listEntries("", MessengerRecalledVaultStore.CAT_ALL);
        assertEquals(4, all.size());
        assertEquals("m4", all.get(0).messageId); // Newest recalled first

        assertEquals(1, MessengerRecalledVaultStore.listEntries("pho bo", MessengerRecalledVaultStore.CAT_TEXT).size());
        assertEquals(1, MessengerRecalledVaultStore.listEntries("da lat", MessengerRecalledVaultStore.CAT_PHOTO_VIDEO).size());
        assertEquals(1, MessengerRecalledVaultStore.listEntries("", MessengerRecalledVaultStore.CAT_VOICE).size());
        assertEquals(1, MessengerRecalledVaultStore.listEntries("gau cuoi", MessengerRecalledVaultStore.CAT_STICKER_FILE).size());
    }

    @Test
    public void localMediaArchiverCopiesMagicSniffsAndConfinesPaths() throws Exception {
        File srcJpg = new File(tempDir, "source_sample.bin");
        byte[] jpegMagic = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10, 'J', 'F', 'I', 'F', 0, 1, 1, 0};
        try (FileOutputStream fos = new FileOutputStream(srcJpg)) {
            fos.write(jpegMagic);
        }

        File archived = MessengerRecalledVaultStore.archiveUriBlocking(
                "m_img_1", MessengerRecalledVaultStore.TYPE_PHOTO, srcJpg.getAbsolutePath(), false);
        assertNotNull(archived);
        assertTrue(archived.isFile());
        assertTrue(archived.getName().endsWith(".jpg"));
        File mediaDir = MessengerRecalledVaultStore.getMediaDir(false);
        assertNotNull(mediaDir);
        assertTrue(MessengerRecalledVaultStore.isConfinedChild(mediaDir, archived));
        assertFalse(MessengerRecalledVaultStore.isConfinedChild(mediaDir, new File(mediaDir, "../escape.jpg")));
    }

    @Test
    public void unsentSnippetDetectionAndTombstoneSenderParsingCoverViEnTr() {
        assertTrue(MessengerRecalledMessageKeeper.isUnsentSnippetText("Anh Tú đã xóa một tin nhắn."));
        assertTrue(MessengerRecalledMessageKeeper.isUnsentSnippetText("Bạn đã thu hồi một tin nhắn"));
        assertTrue(MessengerRecalledMessageKeeper.isUnsentSnippetText("John unsent a message"));
        assertTrue(MessengerRecalledMessageKeeper.isUnsentSnippetText("You unsent a message"));
        assertTrue(MessengerRecalledMessageKeeper.isUnsentSnippetText("Ahmet bir mesajı geri aldı"));
        assertFalse(MessengerRecalledMessageKeeper.isUnsentSnippetText("Hôm nay đi ăn tối nhé"));

        assertEquals("Anh Tú", MessengerRecalledMessageKeeper.parseSenderFromTombstoneText("Anh Tú đã thu hồi một tin nhắn"));
        assertEquals("Alice", MessengerRecalledMessageKeeper.parseSenderFromTombstoneText("Alice unsent a message"));
        assertEquals("", MessengerRecalledMessageKeeper.parseSenderFromTombstoneText("You unsent a message"));
        assertEquals("", MessengerRecalledMessageKeeper.parseSenderFromTombstoneText("Bạn đã thu hồi một tin nhắn"));
        assertEquals("", MessengerRecalledVaultStore.sanitizeSenderName("https://scontent.fsgn2-11.fna.fbcdn.net/avatar.jpg"));
        assertEquals("Anh Tú", MessengerRecalledVaultStore.sanitizeSenderName("Anh Tú"));
    }

    @Test
    public void settingsExportNeverLeaksRecalledVaultMessages() {
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                "m_secret", "", "t1", "1", "Secret Sender", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "SUPER_PRIVATE_PAYLOAD_XYZ", "", "", "",
                0L, 1000L, 2000L, "threadview"));
        String exported = MessengerSettings.exportJson();
        assertFalse(exported.contains("SUPER_PRIVATE_PAYLOAD_XYZ"));
        assertFalse(exported.contains("Secret Sender"));
        assertTrue(exported.contains(MessengerSettings.KEY_RECALLED_BADGE));
        assertTrue(exported.contains(MessengerSettings.KEY_RECALLED_INBOX_SNIPPET));
    }

    @Test
    public void mediaMustacheBadgeCoversPhotoViewOnceVideoAudioStickerAndNeverSuppresses() {
        MessengerSettings.setLanguage("vi");
        MessengerRecalledVaultStore.VaultEntry photo = new MessengerRecalledVaultStore.VaultEntry(
                "m_p", "", "t1", "1", "Anh Tú", false,
                MessengerRecalledVaultStore.TYPE_PHOTO, "Anh Tú đã gửi một ảnh.", "", "", "", 0L, 1000L, 2000L, "threadview");
        MessengerRecalledVaultStore.VaultEntry viewOnce = new MessengerRecalledVaultStore.VaultEntry(
                "m_vo", "", "t1", "1", "Anh Tú", false,
                MessengerRecalledVaultStore.TYPE_PHOTO, "Anh Tú đã gửi một ảnh tạm thời.", "", "", "", 0L, 1000L, 2000L, "threadview");
        MessengerRecalledVaultStore.VaultEntry video = new MessengerRecalledVaultStore.VaultEntry(
                "m_v", "", "t1", "1", "Anh Tú", false,
                MessengerRecalledVaultStore.TYPE_VIDEO, "", "", "", "", 14000L, 1000L, 2000L, "threadview");
        MessengerRecalledVaultStore.VaultEntry audio = new MessengerRecalledVaultStore.VaultEntry(
                "m_a", "", "t1", "1", "Anh Tú", false,
                MessengerRecalledVaultStore.TYPE_AUDIO, "", "", "", "", 5000L, 1000L, 2000L, "threadview");

        String pBadge = MessengerRecalledMessageKeeper.formatMediaMustacheBadge(photo);
        String voBadge = MessengerRecalledMessageKeeper.formatMediaMustacheBadge(viewOnce);
        String vBadge = MessengerRecalledMessageKeeper.formatMediaMustacheBadge(video);
        String aBadge = MessengerRecalledMessageKeeper.formatMediaMustacheBadge(audio);

        assertEquals("[Đã thu hồi · Hình ảnh]", pBadge);
        assertEquals("[Đã thu hồi · Ảnh xem 1 lần]", voBadge);
        assertEquals("[Đã thu hồi · Video]", vBadge);
        assertEquals("[Đã thu hồi · Tin nhắn thoại]", aBadge);

        assertFalse(MessengerRecalledMessageKeeper.shouldSuppressMustache(voBadge, true));
        assertTrue(MessengerRecalledMessageKeeper.shouldSuppressMustache("Stock mustache text", true));
        assertFalse(MessengerRecalledMessageKeeper.shouldSuppressMustache("Stock mustache text", false));
    }

    @Test
    public void recalledMessageVaultDefaultsEnabledAndCrossMatchesOfflineIdsAndTextTombstones() {
        assertTrue(MessengerPatchFeature.RECALLED_MESSAGE_VAULT.defaultEnabled);
        MessengerSettings.markApplied(MessengerPatchFeature.RECALLED_MESSAGE_VAULT.id);
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT));

        // Cross-match when notification stored offlineId and tombstone arrives referencing it as messageId
        MessengerRecalledVaultStore.recordSnapshot(new MessengerRecalledVaultStore.VaultEntry(
                "", "7788990011223344", "ONE_TO_ONE:1:2", "2", "Hải Ngọc", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "Tin nhắn bị thu hồi từ thông báo", "", "", "",
                0L, 1000L, 0L, "notification"));
        MessengerRecalledVaultStore.VaultEntry crossHit =
                MessengerRecalledVaultStore.findRecalledOrSnapshot("7788990011223344", "");
        assertNotNull(crossHit);
        assertEquals("Tin nhắn bị thu hồi từ thông báo", crossHit.text);

        // Text-shaped tombstones must be recognized while already-badged restored text must not
        assertTrue(MessengerRecalledMessageKeeper.isTombstoneTextPayload("Bạn đã thu hồi một tin nhắn"));
        assertTrue(MessengerRecalledMessageKeeper.isTombstoneTextPayload("Alice unsent a message"));
        assertFalse(MessengerRecalledMessageKeeper.isTombstoneTextPayload("Nội dung gốc\n[Đã thu hồi]"));
        assertFalse(MessengerRecalledMessageKeeper.isTombstoneTextPayload("Hôm nay trời đẹp quá"));
    }

    @Test public void ambiguousThreadKeysNeverSharePreviews() {
        String prefix = new String(new char[180]).replace('\0', '7');
        MessengerRecalledVaultStore.recordLiveThreadSnippet(prefix + "A", "A");
        assertEquals("", MessengerRecalledVaultStore.getLastLiveThreadSnippet(prefix + "B"));
        assertEquals("", MessengerRecalledVaultStore.getLastLiveThreadSnippet(prefix));
        MessengerRecalledVaultStore.recordLiveThreadSnippet("null", "unknown");
        assertEquals("", MessengerRecalledVaultStore.getLastLiveThreadSnippet("null"));
        MessengerRecalledVaultStore.recordLiveThreadSnippet("GROUP:123", "first");
        assertEquals("", MessengerRecalledVaultStore.getLastLiveThreadSnippet("GROUP:124"));
        assertEquals("first", MessengerRecalledVaultStore.getLastLiveThreadSnippet("GROUP:123"));
    }

    @Test public void inboxCapturedRecallClaimsIntoRealMessageIdOnce() {
        String threadKey = "ONE_TO_ONE:99887766:11223344";
        String synthId = "inbox:" + threadKey + ":12345";
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                synthId, "", threadKey, "", "Alice", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "Tin nhắn bí mật ngoài inbox",
                "", "", "", 0L, 1000L, 2000L, "inbox_snippet"));

        MessengerRecalledVaultStore.VaultEntry claimed =
                MessengerRecalledVaultStore.claimInboxFallbackForThread(threadKey, "mid.$real_msg_01");
        assertNotNull(claimed);
        assertEquals("mid.$real_msg_01", claimed.messageId);
        assertEquals("Tin nhắn bí mật ngoài inbox", claimed.text);
        assertEquals("inbox_claimed", claimed.sourceLayer);

        // Must not be claimed a second time by an unrelated tombstone in the same thread
        assertNull(MessengerRecalledVaultStore.claimInboxFallbackForThread(threadKey, "mid.$other_msg_02"));
    }

    @Test
    public void crossThreadFallbackNeverClaimsWrongSenderOrSelfMismatch() {
        String threadA = "ONE_TO_ONE:100:200";
        String threadB = "ONE_TO_ONE:100:300";
        MessengerRecalledVaultStore.recordSnapshot(new MessengerRecalledVaultStore.VaultEntry(
                "notif:" + threadB + ":1", "", threadB, "300", "Person B", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "Tin nhan cua nguoi B",
                "", "", "", 0L, 1000L, 0L, "notification"));
        MessengerRecalledVaultStore.recordSnapshot(new MessengerRecalledVaultStore.VaultEntry(
                "notif:" + threadA + ":1", "", threadA, "200", "Person A", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "Tin nhan cua nguoi A",
                "", "", "", 0L, 1001L, 0L, "notification"));

        // Even if threadKey is stale (threadB), senderHint "Person A" must reject Person B and claim Person A
        MessengerRecalledVaultStore.VaultEntry claimedA =
                MessengerRecalledVaultStore.claimInboxFallbackForThread(threadB, "Person A", false, "mid.$real_a");
        assertNotNull(claimedA);
        assertEquals("Tin nhan cua nguoi A", claimedA.text);
        assertEquals("Person A", claimedA.senderName);

        // Self-recall must not claim an incoming non-self fallback
        assertNull(MessengerRecalledVaultStore.claimInboxFallbackForThread(threadB, "Person B", true, "mid.$real_self"));
    }
}
