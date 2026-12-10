package app.zaxor.extension.zalo.chat;

import android.view.View;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.media.MediaInfoInspector;
import app.zaxor.extension.zalo.media.StickerSaver;
import app.zaxor.extension.zalo.media.VoiceNoteTools;
import app.zaxor.extension.zalo.messages.ChatTags;
import app.zaxor.extension.zalo.messages.CleanChatList;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.SettingsReset;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.sound.PerContactSounds;
import app.zaxor.extension.zalo.ui.ChatFocusReader;

import static org.junit.Assert.*;

/**
 * Unit test suite covering all Wave 11 Zalo features (#2-#5):
 * Confirm Media/File/Voice Send Guard, Local Message Reminders & Pre-fill,
 * Media Size & Resolution Info (+ JPEG EXIF/GPS scanner), Chat Focus Reader & Quick-Jump,
 * and SettingsBackup/SettingsReset/Patch attribution parity.
 */
public class Wave11FeaturesTest {

    @Test
    public void confirmSendGuardMediaDecisionAndDescriptionsWorkCorrectly() {
        // Respects media guard toggle, guarded flag, bypass, temp unlock, and in-flight re-dispatch window.
        assertFalse(ConfirmSendGuard.shouldPromptMediaConfirmation(false, true, false, 0L, 0L, 10_000L));
        assertFalse(ConfirmSendGuard.shouldPromptMediaConfirmation(true, false, false, 0L, 0L, 10_000L));
        assertFalse(ConfirmSendGuard.shouldPromptMediaConfirmation(true, true, true, 0L, 0L, 10_000L));
        assertFalse(ConfirmSendGuard.shouldPromptMediaConfirmation(true, true, false, 20_000L, 0L, 10_000L));
        assertFalse(ConfirmSendGuard.shouldPromptMediaConfirmation(true, true, false, 0L, 12_000L, 10_000L));
        assertTrue(ConfirmSendGuard.shouldPromptMediaConfirmation(true, true, false, 9_000L, 9_500L, 10_000L));

        assertEquals("Tin nhắn thoại", ConfirmSendGuard.describeMediaPayload("voice", 1, "/tmp/v.aac", true));
        assertEquals("Voice message", ConfirmSendGuard.describeMediaPayload("voice", 1, "/tmp/v.aac", false));
        assertEquals("Tệp đính kèm (3 tệp)", ConfirmSendGuard.describeMediaPayload("file", 3, "/sdcard/a.pdf", true));
        assertEquals("Tệp: report.pdf", ConfirmSendGuard.describeMediaPayload("file", 1, "/sdcard/Downloads/report.pdf", true));
        assertEquals("Ảnh / Video (4 mục)", ConfirmSendGuard.describeMediaPayload("media", 4, "", true));
        assertEquals("Camera media: IMG_01.jpg",
            ConfirmSendGuard.describeMediaPayload("camera", 1, "/storage/\u202EIMG_01.jpg", false));

        // Non-send flag=false invocations must pass through without prompting.
        ArrayList<Object> oneItem = new ArrayList<>(Collections.singletonList("photo.jpg"));
        assertFalse(ConfirmSendGuard.interceptGallerySend(new Object(), oneItem, false));
        assertFalse(ConfirmSendGuard.interceptCameraSend(new Object(), false, new Object(), 0));

        // Cyclic object graph in payload extractor terminates cleanly via depth cap.
        ArrayList<Object> cyclic = new ArrayList<>();
        cyclic.add(cyclic);
        assertEquals("", ConfirmSendGuard.extractFirstStringFromObject(cyclic));
        assertEquals("invoice.pdf", ConfirmSendGuard.extractFirstStringFromObject(new File("/tmp/invoice.pdf")));

        // Control and Unicode Bidi characters are stripped from preview snippets.
        assertEquals("Hi secret text", ConfirmSendGuard.sanitizePreviewSnippet("Hi\n\u202Esecret\t\u0007text", 40));
    }

    @Test
    public void messageRemindersSerializeParseTtlAndSanitize() {
        MessageReminders.ReminderEntry e1 = new MessageReminders.ReminderEntry(
            "rem001", "group_12345", "Team Dev", "Gửi báo cáo tuần nhé!", 1_796_000_000_000L, false, 1_795_999_000_000L);
        MessageReminders.ReminderEntry e2 = new MessageReminders.ReminderEntry(
            "rem002", "998877", "Sếp Tú", "Đã chuyển khoản xong", 1_796_100_000_000L, true, 1_795_999_500_000L);

        String json = MessageReminders.serializeList(Arrays.asList(e1, e2));
        List<MessageReminders.ReminderEntry> parsed = MessageReminders.parseList(json);
        assertEquals(2, parsed.size());
        assertEquals("rem001", parsed.get(0).id);
        assertEquals("group_12345", parsed.get(0).convId);
        assertEquals("Team Dev", parsed.get(0).label);
        assertEquals("Gửi báo cáo tuần nhé!", parsed.get(0).text);
        assertFalse(parsed.get(0).fired);
        assertTrue(parsed.get(1).fired);

        // Corrupt JSON and invalid reminder IDs fail gracefully without throwing.
        assertTrue(MessageReminders.parseList("{invalid").isEmpty());
        assertTrue(MessageReminders.isValidReminderId("rem001"));
        assertTrue(MessageReminders.isValidReminderId("a1b2_c3-d4"));
        assertFalse(MessageReminders.isValidReminderId(null));
        assertFalse(MessageReminders.isValidReminderId(""));
        assertFalse(MessageReminders.isValidReminderId("../evil"));
        assertFalse(MessageReminders.isValidReminderId("bad id"));
        assertFalse(MessageReminders.isValidReminderId("a".repeat(65)));
        MessageReminders.ReminderEntry badIdEntry = new MessageReminders.ReminderEntry(
            "../evil", "g1", "Bad", "Nope", 1_796_000_000_000L, false, 1_795_999_000_000L);
        assertTrue(MessageReminders.parseList(MessageReminders.serializeList(Collections.singletonList(badIdEntry))).isEmpty());

        // Pending draft TTL, account isolation, and convId matching.
        assertTrue(MessageReminders.shouldConsumePendingDraft("acctA", "acctA", "g1", "g1", 1000L, 1000L + 60_000L));
        assertFalse(MessageReminders.shouldConsumePendingDraft("acctA", "acctB", "g1", "g1", 1000L, 1000L + 60_000L));
        assertFalse(MessageReminders.shouldConsumePendingDraft(null, "acctA", "g1", "g1", 1000L, 2000L));
        assertFalse(MessageReminders.shouldConsumePendingDraft("acctA", "acctA", "g1", "g2", 1000L, 1000L + 60_000L));
        assertFalse(MessageReminders.shouldConsumePendingDraft("acctA", "acctA", "g1", "g1", 1000L, 1000L + MessageReminders.PENDING_DRAFT_TTL_MS + 1L));
        assertFalse(MessageReminders.shouldConsumePendingDraft("acctA", "acctA", null, "g1", 1000L, 2000L));

        // Bidi and control-character stripping.
        assertEquals("Hello world", MessageReminders.sanitizeSnippet("Hello\n\t\u202Eworld", 40));

        // Alarm request codes stay positive and distinct.
        int rc1 = MessageReminders.alarmRequestCode("rem001");
        int rc2 = MessageReminders.alarmRequestCode("rem002");
        assertTrue(rc1 > 0);
        assertTrue(rc2 > 0);
        assertNotEquals(rc1, rc2);

        // nextMorning8Am always returns a future 08:00 timestamp.
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.DECEMBER, 7, 14, 30, 0);
        long morning = MessageReminders.nextMorning8Am(cal.getTimeInMillis());
        Calendar out = Calendar.getInstance();
        out.setTimeInMillis(morning);
        assertEquals(8, out.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, out.get(Calendar.MINUTE));
        assertTrue(morning > cal.getTimeInMillis());
    }

    @Test
    public void mediaInfoFormattersAndQualityVerdictsWork() {
        assertEquals("—", MediaInfoInspector.formatByteSize(-1L));
        assertEquals("512 B", MediaInfoInspector.formatByteSize(512L));
        assertEquals("2.5 KB", MediaInfoInspector.formatByteSize(2560L));
        assertEquals("3.50 MB", MediaInfoInspector.formatByteSize((long) (3.5 * 1024 * 1024)));
        assertEquals("12.2 MP", MediaInfoInspector.formatMegapixels(4032, 3024));
        assertEquals("", MediaInfoInspector.formatMegapixels(0, 0));
        assertEquals("0:45", MediaInfoInspector.formatDuration(45_000L));
        assertEquals("1:05:09", MediaInfoInspector.formatDuration((3600 + 5 * 60 + 9) * 1000L));

        assertEquals("Gốc / Siêu nét (Original)", MediaInfoInspector.classifyQuality(4032, 3024, 3_200_000L, false, true));
        assertEquals("High Definition (HD)", MediaInfoInspector.classifyQuality(1440, 1080, 420_000L, false, false));
        assertEquals("Compressed (Standard)", MediaInfoInspector.classifyQuality(800, 600, 95_000L, false, false));
        assertEquals("Full HD 1080p", MediaInfoInspector.classifyQuality(1920, 1080, 12_000_000L, true, false));
        assertEquals("4K Ultra HD", MediaInfoInspector.classifyQuality(3840, 2160, 45_000_000L, true, true));

        assertEquals("4032×3024 • 3.50 MB • Gốc",
            MediaInfoInspector.formatBadgeText(4032, 3024, (long) (3.5 * 1024 * 1024), false, true));
    }

    @Test
    public void mediaInfoJpegExifAndGpsScannerDetectsAllStates() throws Exception {
        // Non-JPEG header.
        assertEquals(MediaInfoInspector.EXIF_NOT_JPEG, MediaInfoInspector.inspectJpegExifStatus(new byte[] { (byte) 0x89, 'P', 'N', 'G' }));

        // Clean JPEG (SOI + APP0 + SOS).
        byte[] clean = new byte[] {
            (byte) 0xFF, (byte) 0xD8,
            (byte) 0xFF, (byte) 0xE0, 0x00, 0x04, 'J', 'F',
            (byte) 0xFF, (byte) 0xDA, 0x00, 0x02
        };
        assertEquals(MediaInfoInspector.EXIF_CLEAN, MediaInfoInspector.inspectJpegExifStatus(clean));

        // JPEG with EXIF APP1 (Little-Endian TIFF, Orientation tag 0x0112 only -> NO GPS).
        byte[] exifNoGps = buildSyntheticExifJpeg(true, 0x0112);
        assertEquals(MediaInfoInspector.EXIF_NO_GPS, MediaInfoInspector.inspectJpegExifStatus(exifNoGps));

        // JPEG with EXIF APP1 containing GPSInfo IFD pointer 0x8825 (Little-Endian AND Big-Endian).
        assertEquals(MediaInfoInspector.EXIF_HAS_GPS,
            MediaInfoInspector.inspectJpegExifStatus(buildSyntheticExifJpeg(true, 0x8825)));
        assertEquals(MediaInfoInspector.EXIF_HAS_GPS,
            MediaInfoInspector.inspectJpegExifStatus(buildSyntheticExifJpeg(false, 0x8825)));

        // Adversarial TIFF IFD offsets (signed 32-bit overflow candidates, truncated IFD, huge entry count) never throw.
        long[] hostileOffsets = { 0L, 4L, 0x7FFFFFFFL, 0x80000000L, 0xFFFFFFFFL, 128L };
        for (long off : hostileOffsets) {
            assertEquals(MediaInfoInspector.EXIF_NO_GPS,
                MediaInfoInspector.inspectJpegExifStatus(buildHostileTiffJpeg(true, off, 0xFFFF)));
            assertEquals(MediaInfoInspector.EXIF_NO_GPS,
                MediaInfoInspector.inspectJpegExifStatus(buildHostileTiffJpeg(false, off, 0xFFFF)));
        }

        // Untrusted filename sanitization removes Bidi and ISO control characters.
        assertEquals("evilname.jpg", MediaInfoInspector.sanitizeDisplayName("evil\u202E\nname\u0007.jpg", 64));
    }

    private static byte[] buildHostileTiffJpeg(boolean littleEndian, long ifdOffset, int entryCount) throws Exception {
        ByteArrayOutputStream tiff = new ByteArrayOutputStream();
        int off32 = (int) (ifdOffset & 0xFFFFFFFFL);
        if (littleEndian) {
            tiff.write(new byte[] { 'I', 'I', 0x2A, 0x00 });
            tiff.write(new byte[] {
                (byte) (off32 & 0xFF), (byte) ((off32 >>> 8) & 0xFF),
                (byte) ((off32 >>> 16) & 0xFF), (byte) ((off32 >>> 24) & 0xFF)
            });
            tiff.write(new byte[] { (byte) (entryCount & 0xFF), (byte) ((entryCount >>> 8) & 0xFF) });
        } else {
            tiff.write(new byte[] { 'M', 'M', 0x00, 0x2A });
            tiff.write(new byte[] {
                (byte) ((off32 >>> 24) & 0xFF), (byte) ((off32 >>> 16) & 0xFF),
                (byte) ((off32 >>> 8) & 0xFF), (byte) (off32 & 0xFF)
            });
            tiff.write(new byte[] { (byte) ((entryCount >>> 8) & 0xFF), (byte) (entryCount & 0xFF) });
        }
        byte[] tiffBytes = tiff.toByteArray();
        int segLen = 2 + 6 + tiffBytes.length;
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xD8 });
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xE1, (byte) ((segLen >>> 8) & 0xFF), (byte) (segLen & 0xFF) });
        jpeg.write(new byte[] { 'E', 'x', 'i', 'f', 0x00, 0x00 });
        jpeg.write(tiffBytes);
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xDA, 0x00, 0x02 });
        return jpeg.toByteArray();
    }

    private static byte[] buildSyntheticExifJpeg(boolean littleEndian, int tagId) throws Exception {
        ByteArrayOutputStream tiff = new ByteArrayOutputStream();
        if (littleEndian) {
            tiff.write(new byte[] { 'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00 }); // TIFF hdr, IFD0 @ 8
            tiff.write(new byte[] { 0x01, 0x00 }); // 1 entry
            tiff.write(new byte[] { (byte) (tagId & 0xFF), (byte) ((tagId >>> 8) & 0xFF) });
            tiff.write(new byte[] { 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x20, 0x00, 0x00, 0x00 });
        } else {
            tiff.write(new byte[] { 'M', 'M', 0x00, 0x2A, 0x00, 0x00, 0x00, 0x08 });
            tiff.write(new byte[] { 0x00, 0x01 });
            tiff.write(new byte[] { (byte) ((tagId >>> 8) & 0xFF), (byte) (tagId & 0xFF) });
            tiff.write(new byte[] { 0x00, 0x04, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x20 });
        }
        byte[] tiffBytes = tiff.toByteArray();
        int segLen = 2 + 6 + tiffBytes.length; // length(2) + "Exif\0\0"(6) + tiff
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xD8 });
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xE1, (byte) ((segLen >>> 8) & 0xFF), (byte) (segLen & 0xFF) });
        jpeg.write(new byte[] { 'E', 'x', 'i', 'f', 0x00, 0x00 });
        jpeg.write(tiffBytes);
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xDA, 0x00, 0x02 });
        return jpeg.toByteArray();
    }

    @Test
    public void chatFocusReaderComputesVisibilitiesCleanly() {
        assertEquals(View.GONE, ChatFocusReader.computeBarVisibility(true, true, View.VISIBLE));
        assertEquals(View.VISIBLE, ChatFocusReader.computeBarVisibility(true, false, View.VISIBLE));
        assertEquals(View.VISIBLE, ChatFocusReader.computeBarVisibility(false, true, View.VISIBLE));
        assertEquals(View.INVISIBLE, ChatFocusReader.computeBarVisibility(false, true, View.INVISIBLE));
    }

    @Test
    public void wave11KeysArePortableInSettingsBackupAndReset() {
        String[] portableWave11 = {
            ZaxorPrefs.SEND_GUARD_MEDIA_VOICE,
            ZaxorPrefs.LOCAL_MESSAGE_REMINDERS,
            ZaxorPrefs.MEDIA_INFO_ENABLED,
            ZaxorPrefs.MEDIA_INFO_VIEWER_BADGE,
            ZaxorPrefs.CHAT_FOCUS_READER,
            ZaxorPrefs.CHAT_FOCUS_HIDE_HEADER,
            ZaxorPrefs.CHAT_QUICK_JUMP
        };
        Map<String, Object> all = new LinkedHashMap<>();
        for (String key : portableWave11) {
            assertTrue("Wave 11 key missing from SettingsBackup: " + key, SettingsBackup.isBackupableKey(key));
            all.put(key, Boolean.TRUE);
        }
        List<String> reset = SettingsReset.keysToReset(all);
        assertEquals(portableWave11.length, reset.size());

        // Full SettingsBackup export -> parse JSON round-trip for every Wave 11 key.
        String exportedJson = SettingsBackup.exportToJson(all, "26.12.01");
        SettingsBackup.ParseResult parsed = SettingsBackup.parseBackupJson(exportedJson);
        assertTrue("SettingsBackup round-trip failed: " + parsed.error, parsed.isOk());
        assertEquals(portableWave11.length, parsed.entries.size());
        for (String key : portableWave11) {
            assertEquals("Round-trip mismatch for " + key, Boolean.TRUE, parsed.entries.get(key));
        }

        // Patch enum ID check.
        assertEquals("local-message-reminders", Patch.LOCAL_MESSAGE_REMINDERS.id);
        assertEquals("media-info", Patch.MEDIA_INFO.id);
        assertEquals("chat-focus-reader", Patch.CHAT_FOCUS_READER.id);
    }

    @Test
    public void biometricLockAccountAwareColdStartCheckFailsClosed() {
        Map<String, Object> prefs = new LinkedHashMap<>();
        prefs.put(ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS + "8490123456",
            new HashSet<>(Collections.singletonList("secret_chat")));
        prefs.put(ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS + "acctB",
            new HashSet<>(Collections.singletonList("other_chat")));

        // Cold start (activeAccount == null) with reminder's account suffix -> MUST detect locked chat!
        assertTrue(BiometricLock.isConvLockedInPrefsMap(prefs, "8490123456", null, "secret_chat"));
        // Cold start with unknown/"default" suffix -> MUST fail closed across all buckets!
        assertTrue(BiometricLock.isConvLockedInPrefsMap(prefs, "default", null, "secret_chat"));
        assertTrue(BiometricLock.isConvLockedInPrefsMap(prefs, null, null, "other_chat"));
        // Warm cross-account check for entryAccount="8490123456" while active="acctB" -> still detects locked chat!
        assertTrue(BiometricLock.isConvLockedInPrefsMap(prefs, "8490123456", "acctB", "secret_chat"));
        // Warm unlocked chat belonging to acctB does not false-positive from 8490123456's bucket.
        assertFalse(BiometricLock.isConvLockedInPrefsMap(prefs, "acctB", "acctB", "secret_chat"));
        assertFalse(BiometricLock.isConvLockedInPrefsMap(prefs, "8490123456", "8490123456", "unprotected_chat"));
    }

    @Test
    public void allChatInfoRowIdsAndMenuItemIdsAreGloballyUnique() {
        int[] chatInfoRowIds = {
            0x4e7a, // Chat heads
            0x4e7b, // MuteMentionAll
            0x4e7c, // VaultChatRow
            ContactNotes.CHAT_INFO_ROW_ID,
            MessageBookmarks.CHAT_INFO_ROW_ID,
            ChatExporter.CHAT_INFO_ROW_ID,
            ConfirmSendGuard.CHAT_INFO_ROW_ID,
            PerContactSounds.CHAT_INFO_ROW_ID,
            BiometricLock.CHAT_INFO_ROW_ID,
            MessageReminders.CHAT_INFO_ROW_ID
        };
        Set<Integer> seenRows = new HashSet<>();
        for (int id : chatInfoRowIds) {
            assertTrue("Duplicate ChatInfo row ID: 0x" + Integer.toHexString(id), seenRows.add(id));
        }

        int[] menuItemIds = {
            ChatExporter.MENU_ITEM_ID,
            ConfirmSendGuard.MENU_ITEM_ID,
            ContactNotes.MENU_ITEM_ID,
            MessageBookmarks.MENU_ITEM_ID,
            MessageReminders.MENU_ITEM_ID,
            MessageTranslator.MENU_ITEM_ID,
            ReadOnlyChats.MENU_ITEM_ID,
            MediaInfoInspector.MENU_ITEM_ID,
            StickerSaver.MENU_ITEM_ID,
            VoiceNoteTools.MENU_ITEM_ID,
            CleanChatList.MENU_ITEM_ID,
            ChatTags.MENU_ITEM_ID,
            BiometricLock.MENU_ITEM_ID,
            PerContactSounds.MENU_ITEM_ID
        };
        Set<Integer> seenMenus = new HashSet<>();
        for (int id : menuItemIds) {
            assertTrue("Duplicate Menu Item ID: 0x" + Integer.toHexString(id), seenMenus.add(id));
        }
    }
}
