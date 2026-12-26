package app.zaxor.extension.zalo.chat;

import android.app.Notification;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.zaxor.extension.zalo.appearance.CustomIcon;
import app.zaxor.extension.zalo.media.ExifStripper;
import app.zaxor.extension.zalo.media.StickerSaver;
import app.zaxor.extension.zalo.media.VoiceNoteTools;
import app.zaxor.extension.zalo.messages.SmartAutoReply;
import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.SettingsReset;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.sound.PerContactSounds;
import app.zaxor.extension.zalo.ui.MessageShield;

import static org.junit.Assert.*;

/**
 * Unit test suite covering all 15 Wave 10 features (#2 through #16):
 * CustomIcon v2, Always HD/Original photo quality, ExifStripper, UrlCleaner v2,
 * Inline Message Translator, Voice Note Tools, Message Bookmarks, Contact Notes,
 * Sticker/GIF Saver, Smart Auto-Reply, Offline Chat Exporter, Confirm Send Guard,
 * Per-Contact Sounds, MessageShield blur upgrades, and SettingsBackup/Reset parity.
 */
public class Wave10MegaSuiteTest {

    @Test
    public void customIconPresetsAreConsistent() throws Exception {
        java.lang.reflect.Method countM = CustomIcon.class.getDeclaredMethod("count");
        countM.setAccessible(true);
        int count = (Integer) countM.invoke(null);
        assertEquals(16, count);

        java.lang.reflect.Field customF = CustomIcon.class.getDeclaredField("CUSTOM");
        customF.setAccessible(true);
        assertEquals(11, customF.getInt(null));

        java.lang.reflect.Method nameM = CustomIcon.class.getDeclaredMethod("displayName", int.class, boolean.class);
        nameM.setAccessible(true);
        assertEquals("Đen AMOLED", nameM.invoke(null, 4, true));
        assertEquals("AMOLED Black", nameM.invoke(null, 4, false));
        assertEquals("Ngụy trang Ghi chú", nameM.invoke(null, 8, true));
        assertEquals("Stealth Notes", nameM.invoke(null, 8, false));
        assertEquals("Đen Trắng (Black)", nameM.invoke(null, 9, true));
        assertEquals("Black Classic", nameM.invoke(null, 9, false));
        assertEquals("Trắng Đen (Noir)", nameM.invoke(null, 10, true));
        assertEquals("Black Inverted", nameM.invoke(null, 10, false));
    }

    @Test
    public void photoQualityModeNormalizationPreservesLegacyDefaults() {
        assertEquals(ChatOptions.PHOTO_QUALITY_ORIGINAL, ChatOptions.normalizePhotoQualityMode(null, true));
        assertEquals(ChatOptions.PHOTO_QUALITY_DEFAULT, ChatOptions.normalizePhotoQualityMode(null, false));
        assertEquals(ChatOptions.PHOTO_QUALITY_HD, ChatOptions.normalizePhotoQualityMode("HD", false));
        assertEquals(ChatOptions.PHOTO_QUALITY_ORIGINAL, ChatOptions.normalizePhotoQualityMode(" original ", false));
        assertEquals(ChatOptions.PHOTO_QUALITY_DEFAULT, ChatOptions.normalizePhotoQualityMode("default", true));
        assertEquals(ChatOptions.PHOTO_QUALITY_ORIGINAL, ChatOptions.normalizePhotoQualityMode("bogus", true));
    }

    @Test
    public void exifStripperDropsApp1App13ComAndPreservesJpegImageData() throws Exception {
        assertTrue(ExifStripper.isSupportedImagePath("/sdcard/DCIM/IMG_001.JPG"));
        assertTrue(ExifStripper.isSupportedImagePath("/sdcard/a.jpeg"));
        assertFalse(ExifStripper.isSupportedImagePath("/sdcard/a.png"));
        assertFalse(ExifStripper.isSupportedImagePath(null));

        // Synthetic spec-compliant JPEG: SOI + APP0 + APP1(EXIF) + APP12 + COM + SOS(header + stuffed 0xFF 0x00 + RST0) + EOI + MotionPhoto MP4 tail
        ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xD8 }); // SOI
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xE0, 0x00, 0x04, 0x4A, 0x46 }); // APP0 (keep, 6 bytes)
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xE1, 0x00, 0x08, 'E', 'x', 'i', 'f', 0, 0 }); // APP1 (drop)
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xEC, 0x00, 0x04, 'D', 'u' }); // APP12 (drop)
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xFE, 0x00, 0x05, 'G', 'P', 'S' }); // COM (drop)
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x01, 0x00 }); // SOS header (6 bytes)
        jpeg.write(new byte[] { 0x11, (byte) 0xFF, 0x00, (byte) 0xFF, (byte) 0xD0, 0x33 }); // entropy + stuffed + RST0 (6 bytes)
        jpeg.write(new byte[] { (byte) 0xFF, (byte) 0xD9 }); // primary EOI (2 bytes)
        // Appended Android Motion Photo MP4 / UltraHDR gainmap payload after primary EOI (MUST be stripped!)
        jpeg.write(new byte[] { 0x00, 0x00, 0x00, 0x18, 'f', 't', 'y', 'p', 'm', 'p', '4', '2', 'G', 'P', 'S', '!' });

        byte[] stripped = ExifStripper.stripJpegMetadataSegments(jpeg.toByteArray());
        // Expected: SOI(2) + APP0(6) + SOS_hdr(6) + entropy(6) + EOI(2) = 22 bytes; zero APP1/APP12/COM/MP4 tail!
        assertEquals(22, stripped.length);
        assertEquals((byte) 0xFF, stripped[0]);
        assertEquals((byte) 0xD8, stripped[1]);
        assertEquals((byte) 0xE0, stripped[3]);
        assertEquals((byte) 0xDA, stripped[9]);
        assertEquals((byte) 0xD9, stripped[21]);
        assertFalse(new String(stripped, java.nio.charset.StandardCharsets.ISO_8859_1).contains("ftyp"));
        assertFalse(new String(stripped, java.nio.charset.StandardCharsets.ISO_8859_1).contains("Exif"));

        // Verify streaming runtime stripper produces bit-identical clean JPEG and trailing 0xFF returns untouched.
        java.io.File srcFile = java.io.File.createTempFile("zaxor_exif_src_", ".jpg");
        java.io.File dstFile = java.io.File.createTempFile("zaxor_exif_dst_", ".jpg");
        try {
            java.nio.file.Files.write(srcFile.toPath(), jpeg.toByteArray());
            assertTrue(ExifStripper.stripJpegMetadataFile(srcFile, dstFile));
            assertArrayEquals(stripped, java.nio.file.Files.readAllBytes(dstFile.toPath()));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            srcFile.delete();
            //noinspection ResultOfMethodCallIgnored
            dstFile.delete();
        }
        byte[] badTrail = new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xFF };
        assertArrayEquals(badTrail, ExifStripper.stripJpegMetadataSegments(badTrail));
    }

    @Test
    public void urlCleanerV2StripsEcommerceTrackersAndUnwrapsRedirectsSafely() {
        assertEquals(
            "https://shopee.vn/product/123/456",
            UrlCleaner.clean("https://shopee.vn/product/123/456?sp_atk=abc&xptdk=def&utm_source=zalo")
        );
        assertEquals(
            "https://x.com/user/status/999",
            UrlCleaner.clean("https://x.com/user/status/999?s=20&t=xyz123")
        );
        // Preserves ?s= on normal search/blog hosts!
        assertEquals(
            "https://blog.example.com/?s=zalo",
            UrlCleaner.clean("https://blog.example.com/?s=zalo&fbclid=abc")
        );
        // Safe redirect unwrap
        assertEquals(
            "https://vnexpress.net/tin-tuc?page=2",
            UrlCleaner.clean("https://l.facebook.com/l.php?u=https%3A%2F%2Fvnexpress.net%2Ftin-tuc%3Fpage%3D2%26fbclid%3D123&h=abc")
        );
        // Host-scoped params stay intact on unrelated sites & AppsFlyer onelink deep links.
        assertEquals(
            "https://quiz.example.com/item?qid=42&sr=2&pp=1",
            UrlCleaner.clean("https://quiz.example.com/item?qid=42&sr=2&pp=1&utm_source=zalo")
        );
        assertEquals(
            "https://www.amazon.com/dp/B001",
            UrlCleaner.clean("https://www.amazon.com/dp/B001?qid=999&sr=8-1&ref_=abc")
        );
        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            UrlCleaner.clean("https://www.youtube.com/watch?v=dQw4w9WgXcQ&pp=ygU&feature=shared")
        );
        assertEquals(
            "https://app.onelink.me/abc?af_dp=myapp%3A%2F%2Fhome",
            UrlCleaner.clean("https://app.onelink.me/abc?af_dp=myapp%3A%2F%2Fhome")
        );
        // Rejects javascript:, control-char, userinfo/backslash parser-differential, Bidi, and loopback attacks.
        String xssRedirect = "https://l.facebook.com/l.php?u=javascript%3Aalert(1)&h=abc";
        assertTrue(UrlCleaner.clean(xssRedirect).startsWith("https://l.facebook.com/"));
        String ctrlRedirect = "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%0D%0Aevil&h=abc";
        assertTrue(UrlCleaner.clean(ctrlRedirect).startsWith("https://l.facebook.com/"));
        String spoofedHost = "https://l.facebook.com:x@evil.com/l.php?u=https%3A%2F%2Fphish.example";
        assertTrue(UrlCleaner.clean(spoofedHost).startsWith("https://l.facebook.com:x@evil.com/"));
        String credTarget = "https://l.facebook.com/l.php?u=https%3A%2F%2Fbank.vn%40attacker.example%2Flogin";
        assertTrue(UrlCleaner.clean(credTarget).startsWith("https://l.facebook.com/"));
        String loopbackTarget = "https://l.facebook.com/l.php?u=http%3A%2F%2F127.0.0.1%3A8080%2Fadmin";
        assertTrue(UrlCleaner.clean(loopbackTarget).startsWith("https://l.facebook.com/"));
        String imdsTarget = "https://l.facebook.com/l.php?u=http%3A%2F%2F169.254.169.254%2Flatest";
        assertTrue(UrlCleaner.clean(imdsTarget).startsWith("https://l.facebook.com/"));
        String bidiTarget = "https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2F%E2%80%AEtxt";
        assertTrue(UrlCleaner.clean(bidiTarget).startsWith("https://l.facebook.com/"));
    }

    @Test
    public void inlineTranslatorParsesGtxJsonAndNormalizesLang() {
        String sample = "[[[\"Xin chào \",\"Hello \",null,null,10],[\"thế giới!\",\"world!\",null,null,10]],null,\"en\"]";
        MessageTranslator.TranslationResult res = MessageTranslator.parseGtxResponse(sample);
        assertNotNull(res);
        assertEquals("Xin chào thế giới!", res.text);
        assertEquals("en", res.detectedSource);

        assertNull(MessageTranslator.parseGtxResponse(""));
        assertEquals("xin chào", MessageTranslator.parseGtxResponse("[[\"xin chào\",\"en\"]]").text);
        assertNull(MessageTranslator.parseGtxResponse("not-json"));
        assertEquals("zh-CN", MessageTranslator.normalizeLang("zh-cn"));
        assertEquals("vi", MessageTranslator.normalizeLang("unknown"));
        assertTrue(MessageTranslator.isTranslatableText("Hello Zalo"));
        assertFalse(MessageTranslator.isTranslatableText("{\"internal\":\"wire\"}"));
    }

    @Test
    public void voiceNoteToolsSpeedNormalizationAndMimeDetection() {
        assertEquals(1.0f, VoiceNoteTools.normalizeSpeed(0.5f), 0.001f);
        assertEquals(1.25f, VoiceNoteTools.normalizeSpeed(1.2f), 0.001f);
        assertEquals(1.5f, VoiceNoteTools.normalizeSpeed(1.55f), 0.001f);
        assertEquals(2.0f, VoiceNoteTools.normalizeSpeed(3.0f), 0.001f);
        assertEquals("1.5x", VoiceNoteTools.formatSpeed(1.5f));
        assertEquals("aac", VoiceNoteTools.detectExtension("/cache/voice_01.aac"));
        assertEquals("audio/mpeg", VoiceNoteTools.mimeTypeForExtension("mp3"));
        assertTrue(VoiceNoteTools.isAudioFilePath("/data/zalo/voice/msg_123.m4a"));
    }

    @Test
    public void messageBookmarksRoundtripAndFiltering() {
        List<MessageBookmarks.Entry> entries = Arrays.asList(
            new MessageBookmarks.Entry("m1", "u1", "An", "STK Vietcombank 0123456789", 1000L, 2000L),
            new MessageBookmarks.Entry("m2", "group_9", "Binh", "Hop 9h sang mai", 3000L, 4000L)
        );
        String json = MessageBookmarks.serializeEntries(entries);
        List<MessageBookmarks.Entry> parsed = MessageBookmarks.parseEntries(json);
        assertEquals(2, parsed.size());
        assertEquals("STK Vietcombank 0123456789", parsed.get(0).text);

        List<MessageBookmarks.Entry> byChat = MessageBookmarks.filterEntries(parsed, "u1", "");
        assertEquals(1, byChat.size());
        assertEquals("m1", byChat.get(0).key);

        List<MessageBookmarks.Entry> byQuery = MessageBookmarks.filterEntries(parsed, null, "vietcombank");
        assertEquals(1, byQuery.size());
    }

    @Test
    public void contactNotesRoundtripAndSnippet() {
        Map<String, ContactNotes.NoteEntry> map = new LinkedHashMap<>();
        map.put("u42", new ContactNotes.NoteEntry("u42", "Khach VIP", "STK: 9999\nSinh nhat 12/12", 5000L));
        String json = ContactNotes.serializeMap(map);
        Map<String, ContactNotes.NoteEntry> parsed = ContactNotes.parseMap(json);
        assertEquals(1, parsed.size());
        assertEquals("Khach VIP", parsed.get("u42").label);
        assertEquals("STK: 9999", ContactNotes.firstLineSnippet(parsed.get("u42").text, 40));
    }

    @Test
    public void stickerSaverSsrfAllowlistAndMagicByteDetection() {
        assertTrue(StickerSaver.isAllowedAssetUrl("https://zalo-api.zadn.vn/sticker/123.webp"));
        assertTrue(StickerSaver.isAllowedAssetUrl("https://media.giphy.com/media/abc/giphy.gif"));
        assertFalse(StickerSaver.isAllowedAssetUrl("http://zalo-api.zadn.vn/sticker/123.webp")); // non-HTTPS rejected
        assertFalse(StickerSaver.isAllowedAssetUrl("https://evil.example.com/a.gif"));
        assertFalse(StickerSaver.isAllowedAssetUrl("file:///etc/passwd"));
        // Rejects parser-differential SSRF (backslash/userInfo/non-443 port/control chars)
        assertFalse(StickerSaver.isAllowedAssetUrl("https://attacker.example\\@cdn.zadn.vn/a.gif"));
        assertFalse(StickerSaver.isAllowedAssetUrl("https://user@cdn.zadn.vn/a.gif"));
        assertFalse(StickerSaver.isAllowedAssetUrl("https://cdn.zadn.vn:8443/a.gif"));
        assertFalse(StickerSaver.isAllowedAssetUrl("https://cdn.zadn.vn/a.gif\r\nX-Test: 1"));

        // Rejects path traversal & private app dirs / Zaxor vaults
        assertFalse(StickerSaver.isSafeCanonicalLocalPath("/data/user/0/com.zing.zalo/shared_prefs/zaxor_settings.xml"));
        assertFalse(StickerSaver.isSafeCanonicalLocalPath("/data/user/0/com.zing.zalo/files/zaxor_contact_notes_default.json"));
        assertFalse(StickerSaver.isSafeCanonicalLocalPath("/data/user/0/com.zing.zalo/cache/sticker/../../shared_prefs/a.xml"));
        assertFalse(VoiceNoteTools.isAudioFilePath("/data/user/0/com.zing.zalo/cache/voice/../../shared_prefs/zaxor_settings.xml"));
        assertTrue(StickerSaver.isSafeCanonicalLocalPath("/data/user/0/com.zing.zalo/cache/sticker/s1.webp"));

        byte[] gif = new byte[] { 'G', 'I', 'F', '8', '9', 'a', 0, 0, 0, 0, 0, 0 };
        byte[] webp = new byte[] { 'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P' };
        byte[] png = new byte[] { (byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 0 };
        assertEquals("gif", StickerSaver.detectExtensionFromBytes(gif, null));
        assertEquals("webp", StickerSaver.detectExtensionFromBytes(webp, null));
        assertEquals("png", StickerSaver.detectExtensionFromBytes(png, null));
        assertNull(StickerSaver.detectMagicExtension("<map><string name=\"secret\">123</string></map>".getBytes()));
    }

    @Test
    public void smartAutoReplyEligibilityCooldownAndLoopGuards() {
        long t0 = 100_000L;
        // Eligible direct message
        assertTrue(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            Notification.CATEGORY_MESSAGE, 0, -1L, t0, 30));
        // Blocked by disabled flag
        assertFalse(SmartAutoReply.shouldReply(false, false, "u123", "me999",
            Notification.CATEGORY_MESSAGE, 0, -1L, t0, 30));
        // Blocked by group when includeGroups=false, allowed when true
        assertFalse(SmartAutoReply.shouldReply(true, false, "group_77", "me999",
            Notification.CATEGORY_MESSAGE, 0, -1L, t0, 30));
        assertTrue(SmartAutoReply.shouldReply(true, true, "group_77", "me999",
            Notification.CATEGORY_MESSAGE, 0, -1L, t0, 30));
        // Blocked on self account
        assertFalse(SmartAutoReply.shouldReply(true, true, "me999", "me999",
            Notification.CATEGORY_MESSAGE, 0, -1L, t0, 30));
        // Blocked during cooldown, allowed after cooldown expires
        assertFalse(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            Notification.CATEGORY_MESSAGE, 0, t0, t0 + 10 * 60_000L, 30));
        assertTrue(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            Notification.CATEGORY_MESSAGE, 0, t0, t0 + 31 * 60_000L, 30));
        // Blocked for ongoing/group-summary/call/null-category/reaction notifications
        assertFalse(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            Notification.CATEGORY_CALL, 0, -1L, t0, 30));
        assertFalse(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            Notification.CATEGORY_MESSAGE, Notification.FLAG_GROUP_SUMMARY, -1L, t0, 30));
        assertFalse(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            null, null, 0, -1L, t0, 30));
        assertFalse(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            Notification.CATEGORY_MESSAGE, "miss_call_zalo", 0, -1L, t0, 30));
        assertTrue(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            null, "chat_1_1", 0, -1L, t0, 30));
        // Blocked on protected/locked/read-only chats & after session cap (anti-ping-pong)
        assertFalse(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            Notification.CATEGORY_MESSAGE, "chat_1_1", 0, -1L, t0, 30, 0, true));
        assertFalse(SmartAutoReply.shouldReply(true, false, "u123", "me999",
            Notification.CATEGORY_MESSAGE, "chat_1_1", 0, -1L, t0, 30,
            SmartAutoReply.MAX_REPLIES_PER_CHAT_PER_SESSION, false));
    }

    @Test
    public void chatExporterEscapesHtmlXssAndSanitizesFilenames() {
        List<ChatExporter.Record> recs = Collections.singletonList(
            new ChatExporter.Record("<script>alert(1)</script>", false, 1700000000000L, "Hi <img src=x onerror=alert(2)>")
        );
        String html = ChatExporter.renderHtml("Group <Boss>", recs);
        assertFalse(html.contains("<script>alert(1)</script>"));
        assertFalse(html.contains("<img src=x"));
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
        assertTrue(html.contains("&lt;img src=x onerror=alert(2)&gt;"));
        assertTrue(html.contains("Content-Security-Policy"));
        assertTrue(html.contains("default-src 'none'"));

        String txt = ChatExporter.renderPlainText("Team", recs);
        assertTrue(txt.contains("Team"));
        assertTrue(txt.contains("Hi <img src=x onerror=alert(2)>"));
        assertEquals("Boss_Group_1", ChatExporter.sanitizeFilename("Boss / Group: 1"));
        assertEquals("Sep_Nguyen_Duc", ChatExporter.sanitizeFilename("Sếp Nguyễn Đức!!!"));
        assertEquals("chat", ChatExporter.sanitizeFilename("...___---"));
    }

    @Test
    public void confirmSendGuardAndBlurAndPerContactHelpers() {
        assertTrue(ConfirmSendGuard.shouldPromptConfirmation(true, false, 0L, 50_000L));
        assertFalse(ConfirmSendGuard.shouldPromptConfirmation(false, false, 0L, 50_000L));
        assertFalse(ConfirmSendGuard.shouldPromptConfirmation(true, true, 0L, 50_000L));
        assertFalse(ConfirmSendGuard.shouldPromptConfirmation(true, false, 90_000L, 50_000L));
        assertTrue(ConfirmSendGuard.shouldPromptConfirmation(true, false, 90_000L, 90_000L));

        assertEquals(MessageShield.BLUR_LIGHT_DP, MessageShield.normalizeBlurDp(6));
        assertEquals(MessageShield.BLUR_MEDIUM_DP, MessageShield.normalizeBlurDp(14));
        assertEquals(MessageShield.BLUR_STRONG_DP, MessageShield.normalizeBlurDp(25));

        // Verify MessageShield auto-blur-on-resume survives screen rotation (config change) without count leak.
        MessageShield.resetLifecycleForTest(1);
        MessageShield.recordActivityStopped(true); // rotating old activity
        assertFalse(MessageShield.recordActivityStarted()); // recreated activity must NOT trigger bg resume
        MessageShield.recordActivityStopped(false); // now truly backgrounded
        assertTrue(MessageShield.recordActivityStarted()); // returning from background MUST re-engage blur!
        assertFalse(MessageShield.recordActivityStarted()); // second foreground activity must NOT re-trigger

        assertEquals("group_123", PerContactSounds.sanitizeConvId("group_123"));
        assertEquals("user_a_b", PerContactSounds.sanitizeConvId("user/a..b".replace("..", "_")));
    }

    @Test
    public void backupAndResetIncludePortableWave10KeysAndExcludePerAccountData() {
        String[] portable = {
            ZaxorPrefs.STRIP_PHOTO_EXIF, ZaxorPrefs.INLINE_TRANSLATOR, ZaxorPrefs.INLINE_TRANSLATOR_LANG,
            ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT, ZaxorPrefs.MESSAGE_BOOKMARKS, ZaxorPrefs.CONTACT_NOTES,
            ZaxorPrefs.SAVE_STICKER_GIF, ZaxorPrefs.AUTO_REPLY_GROUPS,
            ZaxorPrefs.AUTO_REPLY_COOLDOWN_MIN, ZaxorPrefs.AUTO_REPLY_MESSAGE,
            ZaxorPrefs.OFFLINE_CHAT_EXPORTER, ZaxorPrefs.DEFAULT_PHOTO_QUALITY,
            ZaxorPrefs.MESSAGE_SHIELD_BLUR_DP, ZaxorPrefs.MESSAGE_SHIELD_AUTO_RESUME,
        };
        Map<String, Object> fakePrefs = new LinkedHashMap<>();
        for (String k : portable) {
            assertTrue("Expected backupable key: " + k, SettingsBackup.isBackupableKey(k));
            fakePrefs.put(k, Boolean.TRUE);
        }
        // Per-account, device-local, and active-away keys MUST stay excluded from portable backup!
        assertFalse(SettingsBackup.isBackupableKey(ZaxorPrefs.AUTO_REPLY_ENABLED));
        assertFalse(SettingsBackup.isBackupableKey(ZaxorPrefs.SEND_GUARD_CHAT_IDS + "12345"));
        assertFalse(SettingsBackup.isBackupableKey(ZaxorPrefs.PER_CONTACT_SOUND_PREFIX + "12345"));

        // Verify backup clamping & allowlist normalization on restored Wave 10 values.
        Map<String, Object> clampInput = new LinkedHashMap<>();
        clampInput.put(ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT, 999);
        clampInput.put(ZaxorPrefs.AUTO_REPLY_COOLDOWN_MIN, 999);
        clampInput.put(ZaxorPrefs.MESSAGE_SHIELD_BLUR_DP, 999);
        clampInput.put(ZaxorPrefs.DEFAULT_PHOTO_QUALITY, "evil");
        clampInput.put(ZaxorPrefs.INLINE_TRANSLATOR_LANG, "xx");
        SettingsBackup.ParseResult parsed = SettingsBackup.parseBackupJson(SettingsBackup.exportToJson(clampInput, "1.32.0"));
        assertTrue(parsed.isOk());
        assertEquals(100, parsed.entries.get(ZaxorPrefs.VOICE_PLAYBACK_SPEED_PCT));
        assertEquals(180, parsed.entries.get(ZaxorPrefs.AUTO_REPLY_COOLDOWN_MIN));
        assertEquals(14, parsed.entries.get(ZaxorPrefs.MESSAGE_SHIELD_BLUR_DP));
        assertEquals("original", parsed.entries.get(ZaxorPrefs.DEFAULT_PHOTO_QUALITY));
        assertEquals("vi", parsed.entries.get(ZaxorPrefs.INLINE_TRANSLATOR_LANG));

        fakePrefs.put(ZaxorPrefs.AUTO_REPLY_ENABLED, Boolean.TRUE);
        List<String> resetKeys = SettingsReset.keysToReset(fakePrefs);
        assertEquals(portable.length + 1, resetKeys.size());

        // Wave G parity & security invariants
        assertTrue(ZaxorPrefs.isPauseImmuneKey(ZaxorPrefs.BIOMETRIC_LOCK_ENABLED));
        assertTrue(ZaxorPrefs.isPauseImmuneKey(ZaxorPrefs.HIDE_IN_RECENTS));
        assertTrue(ZaxorPrefs.isPauseImmuneKey(ZaxorPrefs.MASTER_PAUSE));
        assertFalse(ZaxorPrefs.isPauseImmuneKey(ZaxorPrefs.HIDE_READ_RECEIPTS));
        assertFalse(SettingsBackup.isBackupableKey(ZaxorPrefs.MASTER_PAUSE));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.LANGUAGE_OVERRIDE));
        assertEquals("vi", ZaxorPrefs.normalizeLanguageOverride(" VI "));
        assertEquals("en", ZaxorPrefs.normalizeLanguageOverride("en"));
        assertEquals("fr", ZaxorPrefs.normalizeLanguageOverride("fr"));
        assertEquals("ar", ZaxorPrefs.normalizeLanguageOverride("AR"));
        assertEquals("", ZaxorPrefs.normalizeLanguageOverride("xx-invalid"));
    }
    @Test public void slowAndIntermediateVoiceRatesRoundTrip() {
        for (float rate : new float[]{0.75f, 1.75f}) {
            assertEquals(rate, VoiceNoteTools.normalizeSpeed(rate), 0f);
            assertEquals(rate + "x", VoiceNoteTools.formatSpeed(rate));
            assertEquals(rate, VoiceNoteTools.resolveRememberedVoiceSpeedPure(true, 1f, rate), 0f);
            assertEquals(rate, VoiceNoteTools.resolveRememberedVoiceSpeedPure(true, rate, 2f), 0f);
        }
        assertEquals(1f, VoiceNoteTools.normalizeSpeed(Float.NaN), 0f);
        assertEquals(1f, VoiceNoteTools.normalizeSpeed(Float.POSITIVE_INFINITY), 0f);
    }
}
