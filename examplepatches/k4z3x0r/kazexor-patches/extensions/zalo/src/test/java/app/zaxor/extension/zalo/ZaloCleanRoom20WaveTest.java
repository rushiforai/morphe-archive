/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import app.zaxor.extension.zalo.appearance.CustomIcon;
import app.zaxor.extension.zalo.backup.MapsMicroG;
import app.zaxor.extension.zalo.call.CallVideoCapture;
import app.zaxor.extension.zalo.chat.AutoCacheJanitor;
import app.zaxor.extension.zalo.chat.ChatExporter;
import app.zaxor.extension.zalo.chat.ChatPeekPreview;
import app.zaxor.extension.zalo.chat.ChatUidInspector;
import app.zaxor.extension.zalo.chat.MessageReminders;
import app.zaxor.extension.zalo.chat.MinimalMediaButtons;
import app.zaxor.extension.zalo.chat.ProtectedChatFreedom;
import app.zaxor.extension.zalo.chat.ReactionControls;
import app.zaxor.extension.zalo.chat.ShareSheetPinnedChats;
import app.zaxor.extension.zalo.extras.ZaxorExtras;
import app.zaxor.extension.zalo.media.VoiceTranscriptTool;
import app.zaxor.extension.zalo.messages.CompactInboxLayout;
import app.zaxor.extension.zalo.messages.OfficialAccounts;
import app.zaxor.extension.zalo.navigation.LiquidGlassNav;
import app.zaxor.extension.zalo.settings.EncryptedFullBackup;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.sound.NotificationSoundGuard;
import app.zaxor.extension.zalo.ui.DualPaneFoldableLayout;

/**
 * Clean-room JVM unit tests exercising all 20 Zalo 26.12.01 flagship features
 * introduced in the 2026-12-12 clean-room wave (#1..#20).
 */
public class ZaloCleanRoom20WaveTest {

    // #1 Peek & Pop Read-Only Chat Preview
    @Test
    public void chatPeekPreviewTrimsToLatestAndFormatsCopy() {
        List<ChatExporter.Record> raw = Arrays.asList(
            new ChatExporter.Record("A", false, 1000L, "msg1"),
            new ChatExporter.Record("B", true, 2000L, "msg2"),
            new ChatExporter.Record("A", false, 3000L, "msg3"),
            new ChatExporter.Record("A", false, 4000L, "msg4")
        );
        List<ChatExporter.Record> trimmed = ChatPeekPreview.trimForPreview(raw, 2);
        assertEquals(2, trimmed.size());
        assertEquals("msg3", trimmed.get(0).body);
        assertEquals("msg4", trimmed.get(1).body);
        String copied = ChatPeekPreview.formatLatestForCopy(trimmed);
        assertEquals("msg4", copied);
    }

    // #2 Opt-in Protected Chat Capture & Copy Freedom (never lifts passcode/payment screens)
    @Test
    public void protectedChatFreedomNeverRelaxesPasscodeOrPaymentScreens() {
        assertTrue(ProtectedChatFreedom.isSensitiveAuthActivityName("com.zing.zalo.ui.PasscodeLockActivity"));
        assertTrue(ProtectedChatFreedom.isSensitiveAuthActivityName("com.zing.zalo.zpay.PaymentPinActivity"));
        assertTrue(ProtectedChatFreedom.isSensitiveAuthActivityName("com.zing.zalo.security.TwoFactorAuthActivity"));
        assertTrue(ProtectedChatFreedom.isSensitiveAuthActivityName("com.zing.zalo.wallet.BankCardActivity"));
        assertTrue(ProtectedChatFreedom.isSensitiveAuthActivityName("com.zing.zalo.auth.OtpVerifyActivity"));
        assertFalse(ProtectedChatFreedom.isSensitiveAuthActivityName("com.zing.zalo.ui.ChatActivity"));
        assertFalse(ProtectedChatFreedom.isSensitiveAuthActivityName("com.zing.zalo.ui.PhotoViewActivity"));
    }

    // #3 Per-OA Selective Block & 40+ VN Bank/EVN Allowlist
    @Test
    public void officialAccountSelectiveBlockAndVnBankAllowlist() {
        Set<String> allow = Collections.singleton("oa_trusted");
        Set<String> block = Collections.singleton("oa_spam_bank");
        List<String> customKw = Collections.singletonList("nha khoa");

        // Explicit per-OA block always wins, even over bank name
        assertTrue(OfficialAccounts.shouldSuppressOaDecision(
            false, true, true, "oa_spam_bank", "Vietcombank Promo", allow, block, customKw));
        // Explicit per-OA allowlist UID always exempted
        assertFalse(OfficialAccounts.shouldSuppressOaDecision(
            true, false, false, "oa_trusted", "Random Shop OA", allow, block, customKw));
        // Built-in VN Bank / EVN / Gov presets exempt when allowlistMode is on
        assertFalse(OfficialAccounts.shouldSuppressOaDecision(
            true, true, true, "oa_vcb", "Ngân hàng Vietcombank", Collections.emptySet(), Collections.emptySet(), customKw));
        assertFalse(OfficialAccounts.shouldSuppressOaDecision(
            true, true, true, "oa_evn", "Tổng Công ty Điện lực EVN HCMC", Collections.emptySet(), Collections.emptySet(), customKw));
        // Custom user keyword matches case-insensitively
        assertFalse(OfficialAccounts.shouldSuppressOaDecision(
            true, true, false, "oa_clinic", "Nha Khoa Sài Gòn", Collections.emptySet(), Collections.emptySet(), customKw));
        // Unrelated promo OA suppressed when global hide is active
        assertTrue(OfficialAccounts.shouldSuppressOaDecision(
            true, true, true, "oa_ads", "Siêu Sale Thời Trang 99k", Collections.emptySet(), Collections.emptySet(), customKw));
    }

    // #4 Chat Info UID Inspector
    @Test
    public void chatUidInspectorFormatsAndSanitizesUid() {
        assertEquals("1234567890", ChatUidInspector.copyableUid("  1234567890 "));
        assertEquals("", ChatUidInspector.copyableUid(null));
        String groupSub = ChatUidInspector.formatUidSubtitle("g_998877", 1, true);
        assertTrue(groupSub.contains("g_998877"));
        String dmSub = ChatUidInspector.formatUidSubtitle("445566", 0, false);
        assertTrue(dmSub.contains("445566"));
    }

    // #6 Alternate App Name Disguise Presets
    @Test
    public void customIconDisguisePresetsAreClassifiedAccurately() {
        assertFalse(CustomIcon.isDisguisePreset(0));
        assertFalse(CustomIcon.isDisguisePreset(9));  // Black Classic
        assertFalse(CustomIcon.isDisguisePreset(10)); // Black Inverted
        assertFalse(CustomIcon.isDisguisePreset(11)); // Custom
        assertTrue(CustomIcon.isDisguisePreset(12));  // Disguise Notes
        assertTrue(CustomIcon.isDisguisePreset(13));  // Disguise Calculator
        assertTrue(CustomIcon.isDisguisePreset(14));  // Disguise Calendar
        assertTrue(CustomIcon.isDisguisePreset(15));  // Disguise Custom
        assertFalse(CustomIcon.isDisguisePreset(16));
    }

    // #7 Share & Forward Sheet Pinned Chats (preserves negative headers & pin order)
    @Test
    public void shareSheetPinnedChatsPreservesNegativeHeadersAndHoistsPins() {
        List<String> items = Arrays.asList("-1", "-10", "u_alice", "u_bob", ShareSheetPinnedChats.MY_CLOUD_UID, "u_carol", "u_dave");
        LinkedHashSet<String> pinned = new LinkedHashSet<>(Arrays.asList("u_dave", "u_bob"));

        List<String> out = ShareSheetPinnedChats.reorderTargets(items, pinned, true, s -> s);
        assertEquals(
            Arrays.asList("-1", "-10", ShareSheetPinnedChats.MY_CLOUD_UID, "u_dave", "u_bob", "u_alice", "u_carol"),
            out
        );

        // With pinMyCloud=false, My Cloud stays in original relative order
        List<String> outNoCloud = ShareSheetPinnedChats.reorderTargets(items, pinned, false, s -> s);
        assertEquals(
            Arrays.asList("-1", "-10", "u_dave", "u_bob", "u_alice", ShareSheetPinnedChats.MY_CLOUD_UID, "u_carol"),
            outNoCloud
        );
    }

    // #8 On-Device Voice-to-Text PCM 16kHz Mono Resampler
    @Test
    public void voiceTranscriptResamplerDownmixesStereo48kToMono16k() {
        // 6 stereo frames at 48 kHz -> 2 mono frames at 16 kHz (4 bytes)
        byte[] stereo48k = new byte[6 * 2 * 2];
        // Write sample value 1000 on L and 3000 on R for every frame -> average 2000
        for (int i = 0; i < 6; i++) {
            int off = i * 4;
            stereo48k[off] = (byte) (1000 & 0xFF);
            stereo48k[off + 1] = (byte) ((1000 >> 8) & 0xFF);
            stereo48k[off + 2] = (byte) (3000 & 0xFF);
            stereo48k[off + 3] = (byte) ((3000 >> 8) & 0xFF);
        }
        byte[] mono16k = VoiceTranscriptTool.resampleTo16kMono(stereo48k, 48000, 2);
        assertNotNull(mono16k);
        assertEquals(4, mono16k.length);
        short s0 = (short) ((mono16k[0] & 0xFF) | ((mono16k[1] & 0xFF) << 8));
        assertEquals(2000, s0);
    }

    // #9 Offline Chat Export to .ZIP with Local Photos & XSS Escaping
    @Test
    public void chatExporterBuildsZipWithIndexHtmlAndLocalPhotos() throws Exception {
        File tmpDir = Files.createTempDirectory("zaxor_zip_test").toFile();
        try {
            File photo = new File(tmpDir, "sample_photo.jpg");
            byte[] jpegMagic = new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x01, 0x02 };
            try (FileOutputStream fos = new FileOutputStream(photo)) {
                fos.write(jpegMagic);
            }
            List<ChatExporter.Record> records = Arrays.asList(
                new ChatExporter.Record("Alice <script>alert(1)</script>", false, 1700000000000L, "Hello <b>world</b>", photo.getAbsolutePath()),
                new ChatExporter.Record("Me", true, 1700000060000L, "Check out missing file", "/nonexistent/../etc/passwd")
            );
            byte[] zipBytes = ChatExporter.buildZipArchive("Test Chat", records, 1024 * 1024);
            assertNotNull(zipBytes);
            assertTrue(zipBytes.length > 0);

            Map<String, byte[]> entries = new HashMap<>();
            try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
                ZipEntry e;
                while ((e = zis.getNextEntry()) != null) {
                    assertFalse("Zip slip path forbidden", e.getName().contains(".."));
                    entries.put(e.getName(), zis.readAllBytes());
                }
            }
            assertTrue("Missing index.html in ZIP", entries.containsKey("index.html"));
            String html = new String(entries.get("index.html"), StandardCharsets.UTF_8);
            assertFalse("Injected script tag must be escaped", html.contains("<script>alert(1)</script>"));
            assertTrue("Escaped entity must exist", html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));

            boolean hasMedia = false;
            for (String name : entries.keySet()) {
                if (name.startsWith("media/") && name.endsWith(".jpg")) {
                    assertArrayEquals(jpegMagic, entries.get(name));
                    hasMedia = true;
                }
            }
            assertTrue("Expected bundled local photo under media/", hasMedia);
        } finally {
            for (File f : tmpDir.listFiles() != null ? tmpDir.listFiles() : new File[0]) f.delete();
            tmpDir.delete();
        }
    }

    // #10 Native Extended Reaction Picker Gate & Redirect to Free Custom Emoji Picker
    @Test
    public void nativeExpandReactionRespectsHideBarAndToggle() {
        assertTrue(ReactionControls.isNativeExpandReactionActive(false, true));
        assertFalse(ReactionControls.isNativeExpandReactionActive(true, true));
        assertFalse(ReactionControls.isNativeExpandReactionActive(false, false));
        assertFalse(ReactionControls.isNativeExpandReactionActive(true, false));
        assertTrue(ReactionControls.shouldRedirectNativeExpandToCustomEmoji(false, true, true));
        assertFalse(ReactionControls.shouldRedirectNativeExpandToCustomEmoji(false, true, false));
        assertFalse(ReactionControls.shouldRedirectNativeExpandToCustomEmoji(true, true, true));
        assertFalse(ReactionControls.shouldRedirectNativeExpandToCustomEmoji(false, false, true));
    }

    // #12 Quick Scheduled Template Cards Serialization Round-Trip
    @Test
    public void messageRemindersTemplateSerializationRoundTripAndDefaults() {
        assertFalse(MessageReminders.defaultTemplates(true).isEmpty());
        assertFalse(MessageReminders.defaultTemplates(false).isEmpty());

        List<MessageReminders.TemplateItem> custom = Arrays.asList(
            new MessageReminders.TemplateItem("Báo cáo", "Gửi báo cáo tuần \"Q4\"\nLink: https://example.com", false),
            new MessageReminders.TemplateItem("Chúc ngủ ngon", "Chúc em ngủ ngon nhé!", false)
        );
        String json = MessageReminders.serializeTemplates(custom);
        List<MessageReminders.TemplateItem> parsed = MessageReminders.parseTemplates(json);
        assertEquals(2, parsed.size());
        assertEquals("Báo cáo", parsed.get(0).title);
        assertEquals("Gửi báo cáo tuần \"Q4\"\nLink: https://example.com", parsed.get(0).body);
        assertFalse(parsed.get(0).builtIn);
        assertEquals("Chúc ngủ ngon", parsed.get(1).title);
        assertTrue(MessageReminders.parseTemplates("{broken json").isEmpty());
    }

    // #13 Header Avatar Monogram Extraction & Profile Display Name JSON Parsing (Issue #114)
    @Test
    public void liquidGlassHeaderAvatarMonogramResolution() {
        assertEquals("S", LiquidGlassNav.resolveMonogram("SevenK"));
        assertEquals("T", LiquidGlassNav.resolveMonogram("Tú Kaze"));
        assertEquals("A", LiquidGlassNav.resolveMonogram("   anh_tu "));
        assertEquals("S", LiquidGlassNav.resolveMonogram("123 SevenK"));
        // Pure numeric UIDs must never leak digits like "4" onto the avatar monogram badge (#114).
        assertEquals("Z", LiquidGlassNav.resolveMonogram("987654321"));
        assertEquals("Z", LiquidGlassNav.resolveMonogram("460900200"));
        assertEquals("Z", LiquidGlassNav.resolveMonogram(""));
        assertEquals("Z", LiquidGlassNav.resolveMonogram(null));

        assertEquals("SevenK", ZaloEnv.extractDisplayNameFromProfileJson("{\"uid\":\"460900200\",\"dpn\":\"SevenK\"}"));
        assertEquals("Nguyễn Anh Tú", ZaloEnv.extractDisplayNameFromProfileJson("{\"displayName\":\"Nguy\\u1ec5n Anh T\\u00fa\"}"));
        assertNull(ZaloEnv.extractDisplayNameFromProfileJson("{\"uid\":\"460900200\"}"));
        assertNull(ZaloEnv.extractDisplayNameFromProfileJson("not json"));
    }

    // #14 Adaptive Dual-Pane Foldable Layout Width & Host Math
    @Test
    public void dualPaneFoldableWidthThresholdAndSplitRatios() {
        assertFalse(DualPaneFoldableLayout.shouldUseDualPane(412, true));
        assertFalse(DualPaneFoldableLayout.shouldUseDualPane(639, true));
        assertTrue(DualPaneFoldableLayout.shouldUseDualPane(640, true));
        assertTrue(DualPaneFoldableLayout.shouldUseDualPane(840, true));
        assertFalse(DualPaneFoldableLayout.shouldUseDualPane(840, false));

        int totalPx = 2200;
        int left = DualPaneFoldableLayout.computeLeftPaneWidthPx(totalPx, 2.5f);
        int right = DualPaneFoldableLayout.computeRightPaneWidthPx(totalPx, 2.5f);
        assertTrue("Left pane should be positive", left > 0);
        assertTrue("Right pane should be wider than left pane", right > left);
        assertEquals(totalPx, left + right);

        assertTrue(DualPaneFoldableLayout.isEligibleHostActivityName("com.zing.zalo.ui.MainTabActivity"));
        assertFalse(DualPaneFoldableLayout.isEligibleHostActivityName("com.zing.zalo.ui.LoginActivity"));
    }

    // #15 Compact Inbox Row Layout Math
    @Test
    public void compactInboxLayoutShrinksPositivePaddingSafely() {
        assertEquals(0, CompactInboxLayout.computeCompactPaddingPx(0));
        int shrunk = CompactInboxLayout.computeCompactPaddingPx(24);
        assertTrue("Expected shrunk padding strictly smaller than original", shrunk > 0 && shrunk < 24);
    }

    // #16 Hide Quick Media Heart & Share/Forward Buttons
    @Test
    public void minimalMediaButtonsForceHiddenResolution() {
        assertFalse(MinimalMediaButtons.resolveForceHidden(false, false));
        assertTrue(MinimalMediaButtons.resolveForceHidden(true, false));
        assertTrue(MinimalMediaButtons.resolveForceHidden(false, true));
        assertTrue(MinimalMediaButtons.resolveForceHidden(true, true));
    }

    // #17 Custom Google Maps API Key Bridge Priority
    @Test
    public void mapsMicroGRespectsCustomApiKeyAndExplicitPreference() {
        // Default stock key + pref on -> MicroG bridge enabled
        assertTrue(MapsMicroG.shouldUseMicroGBridge(true, false, false));
        // Custom API key baked + user did not explicitly override -> stock Maps with custom key (skip MicroG)
        assertFalse(MapsMicroG.shouldUseMicroGBridge(true, true, false));
        // Custom API key baked + user explicitly toggled MicroG ON -> honor user override
        assertTrue(MapsMicroG.shouldUseMicroGBridge(true, true, true));
        // User explicitly toggled MicroG OFF -> never bridge
        assertFalse(MapsMicroG.shouldUseMicroGBridge(false, false, true));
    }

    // #18a Notification Sound Reset Guard
    @Test
    public void notificationSoundGuardProtectsCustomTonesAndExemptsSystemChannels() {
        // Existing custom tone wiped to null or stock default -> BLOCK
        assertTrue(NotificationSoundGuard.shouldBlockSoundOverwrite(true, "zalo_msg_channel", true, true, false));
        assertTrue(NotificationSoundGuard.shouldBlockSoundOverwrite(true, "zalo_msg_channel", true, false, true));
        // Channel with NO custom sound (stock default or newly created) muted by Zalo settings -> ALLOW (#231)
        assertFalse(NotificationSoundGuard.shouldBlockSoundOverwrite(true, "chat_messages_v2", false, true, false));
        // Explicitly custom non-default sound set -> ALLOW
        assertFalse(NotificationSoundGuard.shouldBlockSoundOverwrite(true, "zalo_msg_channel", true, false, false));
        // Silent/foreground/progress/zaxor channels -> NEVER block
        assertFalse(NotificationSoundGuard.shouldBlockSoundOverwrite(true, "zaxor_call_rec", true, true, false));
        assertFalse(NotificationSoundGuard.shouldBlockSoundOverwrite(true, "download_progress", true, true, false));
        assertFalse(NotificationSoundGuard.shouldBlockSoundOverwrite(true, "foreground_sync", true, true, false));
        // Guard disabled -> NEVER block
        assertFalse(NotificationSoundGuard.shouldBlockSoundOverwrite(false, "zalo_msg_channel", true, true, false));
    }

    // #18b Remote-Only Video Call Recording PiP Gate
    @Test
    public void callVideoCaptureSkipsLocalPipWhenRemoteOnlyEnabled() {
        assertTrue(CallVideoCapture.shouldDrawLocalPip(true, false));
        assertFalse(CallVideoCapture.shouldDrawLocalPip(true, true));
        assertFalse(CallVideoCapture.shouldDrawLocalPip(false, false));
        assertFalse(CallVideoCapture.shouldDrawLocalPip(false, true));
    }

    // #18c Skip Video Re-Encode / Pass-Through Ceiling
    @Test
    public void zaxorExtrasSkipVideoReencodeCeilings() {
        assertEquals(104_857_600, ZaxorExtras.videoMaxSizeLimitBytes(104_857_600, false));
        assertEquals(524_288_000, ZaxorExtras.videoMaxSizeLimitBytes(104_857_600, true));
        assertEquals("524288000", ZaxorExtras.videoMaxSizeLimitString("104857600", true));
        assertEquals("104857600", ZaxorExtras.videoMaxSizeLimitString("104857600", false));

        assertEquals(2_000_000, ZaxorExtras.videoBitrateCap(2_000_000, false, false));
        assertEquals(8_000_000, ZaxorExtras.videoBitrateCap(2_000_000, true, false));
        assertEquals(25_000_000, ZaxorExtras.videoBitrateCap(2_000_000, true, true));

        assertEquals("veryfast", ZaxorExtras.videoPresetOverride("veryfast", false));
        assertEquals("ultrafast", ZaxorExtras.videoPresetOverride("veryfast", true));
    }

    // #19 Auto Media Cache Janitor Safety & Expiration
    @Test
    public void autoCacheJanitorDeletesExpiredCacheAndNeverTouchesDatabasesOrVaults() throws Exception {
        assertEquals(0, AutoCacheJanitor.clampRetentionDays(-5));
        assertEquals(30, AutoCacheJanitor.clampRetentionDays(30));
        assertEquals(60, AutoCacheJanitor.clampRetentionDays(60));
        assertEquals(90, AutoCacheJanitor.clampRetentionDays(90));
        assertEquals(60, AutoCacheJanitor.clampRetentionDays(45));

        assertTrue(AutoCacheJanitor.isProtectedFileName("zalo_messages.db"));
        assertTrue(AutoCacheJanitor.isProtectedFileName("vault.kxv"));
        assertTrue(AutoCacheJanitor.isProtectedFileName("backup.kxbackup"));
        assertTrue(AutoCacheJanitor.isProtectedFileName("zaxor_settings.xml"));
        assertFalse(AutoCacheJanitor.isProtectedFileName("thumb_12345.jpg"));

        File cacheDir = Files.createTempDirectory("zaxor_janitor_test").toFile();
        try {
            long now = System.currentTimeMillis();
            long fortyDaysAgo = now - 40L * 24L * 60L * 60L * 1000L;
            long fiveDaysAgo = now - 5L * 24L * 60L * 60L * 1000L;

            File oldThumb = new File(cacheDir, "old_thumb.jpg");
            File freshThumb = new File(cacheDir, "fresh_thumb.jpg");
            File oldDb = new File(cacheDir, "messages.db");
            File oldVault = new File(cacheDir, "recalled.kxv");

            Files.write(oldThumb.toPath(), new byte[4096]);
            Files.write(freshThumb.toPath(), new byte[2048]);
            Files.write(oldDb.toPath(), new byte[1024]);
            Files.write(oldVault.toPath(), new byte[1024]);

            assertTrue(oldThumb.setLastModified(fortyDaysAgo));
            assertTrue(freshThumb.setLastModified(fiveDaysAgo));
            assertTrue(oldDb.setLastModified(fortyDaysAgo));
            assertTrue(oldVault.setLastModified(fortyDaysAgo));

            // Dry-run scan finds ONLY oldThumb
            AutoCacheJanitor.SweepReport scan = AutoCacheJanitor.scanExpiredFiles(now, 30, cacheDir);
            assertEquals(1, scan.matchedFiles);
            assertEquals(4096L, scan.matchedBytes);
            assertEquals(0, scan.deletedFiles);
            assertTrue("Dry-run must not delete file", oldThumb.exists());

            // Real clean deletes ONLY oldThumb; freshThumb, oldDb, oldVault remain intact
            AutoCacheJanitor.SweepReport clean = AutoCacheJanitor.cleanExpiredFiles(now, 30, cacheDir);
            assertEquals(1, clean.deletedFiles);
            assertEquals(4096L, clean.freedBytes);
            assertFalse("Expired cache file must be removed", oldThumb.exists());
            assertTrue("Recent cache file must survive", freshThumb.exists());
            assertTrue("Protected SQLite DB must survive", oldDb.exists());
            assertTrue("Protected .kxv vault must survive", oldVault.exists());
        } finally {
            for (File f : cacheDir.listFiles() != null ? cacheDir.listFiles() : new File[0]) f.delete();
            cacheDir.delete();
        }
    }

    // #20 Encrypted Full X0R Vault Backup (.kxbackup AES-256-GCM + PBKDF2 + AAD)
    @Test
    public void encryptedFullBackupRoundTripTamperRejectionAndAllowlists() throws Exception {
        byte[] plaintext = "{\"version\":1,\"notes\":\"KazeXor Clean-Room Vault Test ❤️\"}".getBytes(StandardCharsets.UTF_8);
        char[] pass = "S3cur3-KazeXor!".toCharArray();

        byte[] env1 = EncryptedFullBackup.encryptPayload(plaintext, pass);
        byte[] env2 = EncryptedFullBackup.encryptPayload(plaintext, pass);
        assertTrue(env1.length > EncryptedFullBackup.HEADER_BYTES + 16);
        // Random salt + IV guarantees distinct ciphertexts for identical plaintext
        assertNotEquals(Arrays.toString(env1), Arrays.toString(env2));

        // Round-trip decrypt matches exact plaintext
        assertArrayEquals(plaintext, EncryptedFullBackup.decryptPayload(env1, pass));
        assertArrayEquals(plaintext, EncryptedFullBackup.decryptPayload(env2, pass));

        // Wrong passphrase MUST fail with AEADBadTagException / GeneralSecurityException
        try {
            EncryptedFullBackup.decryptPayload(env1, "WrongPassphrase!".toCharArray());
            fail("Expected GeneralSecurityException for wrong passphrase");
        } catch (GeneralSecurityException expected) {
            // pass
        }

        // Flipping a header byte (AAD-bound) MUST fail authentication
        byte[] tamperedHeader = Arrays.copyOf(env1, env1.length);
        tamperedHeader[6] ^= 0x01;
        try {
            EncryptedFullBackup.decryptPayload(tamperedHeader, pass);
            fail("Expected GeneralSecurityException for tampered AAD header");
        } catch (GeneralSecurityException expected) {
            // pass
        }

        // Flipping a ciphertext byte MUST fail GCM tag check
        byte[] tamperedBody = Arrays.copyOf(env1, env1.length);
        tamperedBody[tamperedBody.length - 1] ^= 0x80;
        try {
            EncryptedFullBackup.decryptPayload(tamperedBody, pass);
            fail("Expected GeneralSecurityException for tampered ciphertext");
        } catch (GeneralSecurityException expected) {
            // pass
        }

        // Strict filename & pref allowlists prevent path traversal & secret/PIN leakage
        assertTrue(EncryptedFullBackup.isSafeVaultFileName("zaxor_recalled_vault.json"));
        assertTrue(EncryptedFullBackup.isSafeVaultFileName("zaxor_bookmarks_v1.json"));
        assertFalse(EncryptedFullBackup.isSafeVaultFileName("../shared_prefs/zaxor_settings.xml"));
        assertFalse(EncryptedFullBackup.isSafeVaultFileName("evil.dex"));

        assertTrue(EncryptedFullBackup.isPortablePrivatePrefKey("chat_tags_assign:123"));
        assertTrue(EncryptedFullBackup.isPortablePrivatePrefKey("oa_allowlist_uids:123"));
        assertFalse(EncryptedFullBackup.isPortablePrivatePrefKey("biometric_lock_enabled"));
        assertFalse(EncryptedFullBackup.isPortablePrivatePrefKey("zaxor_kxv_pin_hash"));
        assertFalse(EncryptedFullBackup.isPortablePrivatePrefKey("zaxor_vietqr_default_account"));
    }
}
