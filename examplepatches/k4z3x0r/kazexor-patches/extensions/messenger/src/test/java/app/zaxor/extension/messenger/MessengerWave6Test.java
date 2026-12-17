/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * JVM unit tests covering Mâm 1 (Edit History Vault, Per-Thread filters, Vault Lock security
 * boundaries) and Mâm 2 (Phishing &amp; Punycode Link Guard, Inline Message Translator,
 * Smart Auto-Reply &amp; Quiet Mode, Confirm before Like, MediaView HD Saver).
 */
public class MessengerWave6Test {
    @Test public void privateValuesAreRandomizedAndBoundToTheirPreference() throws Exception {
        javax.crypto.KeyGenerator generator = javax.crypto.KeyGenerator.getInstance("AES");
        generator.init(256);
        javax.crypto.SecretKey key = generator.generateKey();
        String name = MessengerSettings.KEY_SCHEDULED_QUEUE_JSON;
        String sealed = app.zaxor.aurora.AuroraSealedValues.seal(name, "private sample", key);
        assertFalse(sealed.contains("private sample"));
        assertFalse(sealed.equals(app.zaxor.aurora.AuroraSealedValues.seal(name, "private sample", key)));
        assertEquals("private sample", app.zaxor.aurora.AuroraSealedValues.open(name, sealed, key));
        assertTrue(MessengerPrivateValues.protects("msg_x0r_decoy_pin"));
        assertFalse(MessengerPrivateValues.protects(MessengerSettings.KEY_LANGUAGE));
        try {
            app.zaxor.aurora.AuroraSealedValues.open(MessengerSettings.KEY_E2EE_PINS_JSON, sealed, key);
            org.junit.Assert.fail("Mismatched preference name");
        } catch (javax.crypto.AEADBadTagException expected) {
            assertNotNull(expected);
        }
    }

    private File tempDir;

    @Before
    public void setUp() throws Exception {
        MessengerSettings.clearTestState();
        MessengerPhishingGuard.clearTestState();
        MessengerTranslatorEngine.clearTestState();
        MessengerAutoReplyEngine.clearTestState();
        MessengerWave6Helpers.clearTestState();
        MessengerRecalledMessageKeeper.resetForTest();
        tempDir = Files.createTempDirectory("zaxor_msg_wave6_test").toFile();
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
            File[] c = f.listFiles();
            if (c != null) {
                for (File x : c) deleteRecursive(x);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    @Test
    public void editHistoryChainsPersistAcrossColdReloadAndFilterPerThread() {
        MessengerSettings.setLanguage("vi");
        MessengerRecalledVaultStore.VaultEntry snap = new MessengerRecalledVaultStore.VaultEntry(
                "m_edit_1", "111222333", "ONE_TO_ONE:10:20", "20", "Anh Tú",
                false, MessengerRecalledVaultStore.TYPE_TEXT,
                "Hẹn 7h tối nhé", "", "", "", 0L, 1_700_000_000_000L, 0L, "threadview");
        MessengerRecalledVaultStore.recordSnapshot(snap);

        MessengerRecalledVaultStore.VaultEntry v2 =
                MessengerRecalledVaultStore.recordEdited(snap, "Hẹn 8h tối nhé", 1_700_000_010_000L);
        assertNotNull(v2);
        assertTrue(v2.isEdited());
        assertEquals(2, v2.editHistory.size());
        assertEquals("Hẹn 7h tối nhé", v2.originalTextBeforeEdit());

        MessengerRecalledVaultStore.VaultEntry v3 =
                MessengerRecalledVaultStore.recordEdited(v2, "Hẹn 9h tối nhé", 1_700_000_020_000L);
        assertNotNull(v3);
        assertEquals(3, v3.editHistory.size());
        assertEquals("Hẹn 7h tối nhé", v3.editHistory.get(0));
        assertEquals("Hẹn 8h tối nhé", v3.editHistory.get(1));
        assertEquals("Hẹn 9h tối nhé", v3.editHistory.get(2));
        MessengerRecalledVaultStore.flushIoForTest();

        // Add another thread entry to test per-thread filters
        MessengerRecalledVaultStore.recordRecalled(new MessengerRecalledVaultStore.VaultEntry(
                "m_other_t", "", "ONE_TO_ONE:10:99", "99", "Minh Quân",
                false, MessengerRecalledVaultStore.TYPE_TEXT,
                "Tin nhắn đã thu hồi", "", "", "", 0L, 1_700_000_005_000L, 1_700_000_006_000L, "threadview"));
        MessengerRecalledVaultStore.flushIoForTest();

        // Cold reload from disk
        MessengerRecalledVaultStore.setTestBaseDir(tempDir);
        MessengerRecalledVaultStore.VaultEntry reloaded = MessengerRecalledVaultStore.findEdited("m_edit_1", "");
        assertNotNull(reloaded);
        assertEquals(3, reloaded.editHistory.size());
        assertEquals("Hẹn 7h tối nhé", reloaded.originalTextBeforeEdit());

        // Edited category filter + search by original (now replaced) text
        assertEquals(1, MessengerRecalledVaultStore.listEntries("", MessengerRecalledVaultStore.CAT_EDITED).size());
        assertEquals(1, MessengerRecalledVaultStore.listEntries("7h toi", MessengerRecalledVaultStore.CAT_EDITED).size());

        // Per-thread filter buckets
        List<MessengerRecalledVaultStore.ThreadFilterItem> threads = MessengerRecalledVaultStore.listThreadFilters();
        assertEquals(2, threads.size());
        assertEquals(1, MessengerRecalledVaultStore.listEntries("", MessengerRecalledVaultStore.CAT_ALL, "t:ONE_TO_ONE:10:20").size());
        assertEquals(1, MessengerRecalledVaultStore.listEntries("", MessengerRecalledVaultStore.CAT_ALL, "t:ONE_TO_ONE:10:99").size());

        // Amber edited mustache badge + exact edit timestamp + original text chain
        String editBadge = MessengerRecalledMessageKeeper.formatEditedMustacheBadge(reloaded);
        assertTrue(editBadge.contains("[Đã sửa"));
        assertTrue(editBadge.contains("Tin cũ:"));
        assertTrue(editBadge.contains("Hẹn 7h tối nhé"));
        assertTrue(reloaded.editedTimestampMs > 0L);

        // Regression: sentinel offlineId ("0") must NEVER cross-match unrelated messages or cause false [Đã sửa]
        assertFalse(MessengerRecalledVaultStore.isUsableOfflineId("0"));
        assertFalse(MessengerRecalledVaultStore.isUsableOfflineId("-1"));
        assertFalse(MessengerRecalledVaultStore.isUsableOfflineId("null"));
        assertTrue(MessengerRecalledVaultStore.isUsableOfflineId("ot_71829384719283"));

        MessengerRecalledVaultStore.VaultEntry msgA = new MessengerRecalledVaultStore.VaultEntry(
                "mid.A", "0", "ONE_TO_ONE:10:20", "20", "Linh",
                false, MessengerRecalledVaultStore.TYPE_TEXT,
                "Tin nhắn A", "", "", "", 0L, 1_700_000_100_000L, 0L, "snapshot");
        MessengerRecalledVaultStore.VaultEntry msgB = new MessengerRecalledVaultStore.VaultEntry(
                "mid.B", "0", "ONE_TO_ONE:10:20", "20", "Linh",
                false, MessengerRecalledVaultStore.TYPE_TEXT,
                "Tin nhắn B", "", "", "", 0L, 1_700_000_101_000L, 0L, "snapshot");
        MessengerRecalledVaultStore.recordSnapshot(msgA);
        assertNull(MessengerRecalledVaultStore.findRecalledOrSnapshot("mid.B", "0"));
        assertFalse(MessengerRecalledVaultStore.sameMessageIdentity(msgA, msgB));
        assertTrue(MessengerRecalledVaultStore.isEquivalentTextForEdit("Xin chào\u200B  nhé\r\n", "Xin chào nhé"));
        assertFalse(MessengerRecalledVaultStore.isEquivalentTextForEdit("Hẹn 7h", "Hẹn 8h"));
        assertFalse(MessengerRecalledMessageKeeper.shouldSuppressMustache(editBadge, true));
    }

    @Test
    public void vaultLockExcludedFromExportAndPreservedAcrossReset() {
        MessengerSettings.setRecalledVaultLockEnabled(true);
        MessengerSettings.setRecalledEditHistoryEnabled(false);
        MessengerSettings.setRecalledInstantAlertEnabled(false);

        String exported = MessengerSettings.exportJson();
        assertFalse("Vault lock must NOT be exported in portable JSON",
                exported.contains(MessengerSettings.KEY_RECALLED_VAULT_LOCK));
        assertTrue(exported.contains(MessengerSettings.KEY_RECALLED_EDIT_HISTORY));
        assertTrue(exported.contains(MessengerSettings.KEY_RECALLED_INSTANT_ALERT));

        MessengerSettings.resetAllToDefaults();
        assertTrue("Vault lock must be preserved across settings reset",
                MessengerSettings.isRecalledVaultLockEnabled());
        assertTrue(MessengerSettings.isRecalledEditHistoryEnabled());

        // Crafted import cannot disable vault lock
        String crafted = "{\"schema\":\"zaxor-messenger-settings\",\"version\":1,\"settings\":{"
                + "\"msg_recalled_vault_lock\":false,\"msg_recalled_edit_history\":false}}";
        assertEquals(1, MessengerSettings.importJson(crafted));
        assertTrue(MessengerSettings.isRecalledVaultLockEnabled());
        assertFalse(MessengerSettings.isRecalledEditHistoryEnabled());
    }

    @Test
    public void phishingLinkGuardCatchesPunycodeHomographIpBrandSpoofAndPassesLegitLinks() {
        // 1. Punycode IDN
        MessengerPhishingGuard.RiskReport puny =
                MessengerPhishingGuard.analyzeUrl("https://xn--vitcombank-l4a.xyz/login");
        assertTrue(puny.isRisky());
        assertTrue(puny.score >= 75);

        // 2. Cyrillic mixed-script homograph (Cyrillic 'а' U+0430 in facebоok.com)
        MessengerPhishingGuard.RiskReport homo =
                MessengerPhishingGuard.analyzeUrl("https://f\u0430cebook.com/security");
        assertTrue(homo.isRisky());

        // 3. Raw IP + HTTP login
        MessengerPhishingGuard.RiskReport ip =
                MessengerPhishingGuard.analyzeUrl("http://192.0.2.55/verify-otp");
        assertTrue(ip.isRisky());

        // 4. Authority '@' spoof
        MessengerPhishingGuard.RiskReport atSpoof =
                MessengerPhishingGuard.analyzeUrl("https://vietcombank.com.vn@evil.top/auth");
        assertTrue(atSpoof.isRisky());

        // 5. Vietnamese bank brand impersonation wrapped inside l.facebook.com shim
        MessengerPhishingGuard.RiskReport shimPhish =
                MessengerPhishingGuard.analyzeUrl(
                        "https://l.facebook.com/l.php?u=https%3A%2F%2Fvietcombank-xacminh.xyz%2Fotp");
        assertTrue(shimPhish.isRisky());
        assertEquals("vietcombank-xacminh.xyz", shimPhish.host);

        // 6. URL shortener
        MessengerPhishingGuard.RiskReport shortener =
                MessengerPhishingGuard.analyzeUrl("https://bit.ly/free-gift-123");
        assertTrue(shortener.isRisky());

        // 7. Legitimate official links MUST pass cleanly
        assertFalse(MessengerPhishingGuard.analyzeUrl("https://www.vietcombank.com.vn/").isRisky());
        assertFalse(MessengerPhishingGuard.analyzeUrl("https://www.facebook.com/help").isRisky());
        assertFalse(MessengerPhishingGuard.analyzeUrl("https://github.com/k4z3x0r/kazexor-patches").isRisky());
        assertFalse(MessengerPhishingGuard.analyzeUrl("https://vnexpress.net/tin-tuc").isRisky());
    }

    @Test
    public void inlineTranslatorParsesJsonSegmentsAndPinsMustacheBadge() {
        String single = "[[[\"Xin chào thế giới\",\"Hello world\",null,null,10]],null,\"en\"]";
        assertEquals("Xin chào thế giới", MessengerTranslatorEngine.parseGoogleTranslateJson(single));

        String multi = "[[[\"Câu một. \",\"Sentence one. \"],[\"Câu hai!\",\"Sentence two!\"]],null,\"en\"]";
        assertEquals("Câu một. Câu hai!", MessengerTranslatorEngine.parseGoogleTranslateJson(multi));

        assertNull(MessengerTranslatorEngine.parseGoogleTranslateJson("not-json"));
        assertNull(MessengerTranslatorEngine.parseGoogleTranslateJson("[]"));

        MessengerSettings.setLanguage("vi");
        MessengerTranslatorEngine.pinTranslation("m_tr_1", "Xin chào thế giới");
        assertEquals("Xin chào thế giới", MessengerTranslatorEngine.getPinnedTranslation("m_tr_1"));
        String badge = MessengerRecalledMessageKeeper.formatTranslatedMustacheBadge("Xin chào thế giới");
        assertEquals("[Dịch: Xin chào thế giới]", badge);
        assertFalse(MessengerRecalledMessageKeeper.shouldSuppressMustache(badge, true));

        assertEquals("zh-CN", MessengerSettings.normalizeTranslateLang("zh"));
        assertEquals("ja", MessengerSettings.normalizeTranslateLang("JA"));
        assertEquals("vi", MessengerSettings.normalizeTranslateLang("unknown"));
    }

    @Test
    public void smartAutoReplyEvaluatesKeywordsQuietWrapAroundCooldownAndLoopGuard() {
        // 1. Diacritic-insensitive keyword matching & wildcard
        assertTrue(MessengerAutoReplyEngine.matchesKeywords("Có việc gấp lắm bạn ơi!", "gap, khan cap"));
        assertTrue(MessengerAutoReplyEngine.matchesKeywords("Bất kỳ tin gì", "*"));
        assertFalse(MessengerAutoReplyEngine.matchesKeywords("Chào buổi sáng", "gap, khan cap"));

        // 2. Quiet mode schedule wrapping past midnight (23:00 -> 07:00)
        assertTrue(MessengerAutoReplyEngine.isQuietModeActiveNow(1000L, 0L, true, 23 * 60, 7 * 60, 23 * 60 + 30));
        assertTrue(MessengerAutoReplyEngine.isQuietModeActiveNow(1000L, 0L, true, 23 * 60, 7 * 60, 2 * 60));
        assertFalse(MessengerAutoReplyEngine.isQuietModeActiveNow(1000L, 0L, true, 23 * 60, 7 * 60, 14 * 60));
        // Timed override active even during daytime
        assertTrue(MessengerAutoReplyEngine.isQuietModeActiveNow(1000L, 5000L, false, 23 * 60, 7 * 60, 14 * 60));

        // 3. Rule evaluation, per-thread cooldown, self block, anti-loop echo block
        long now = 1_700_000_000_000L;
        String reply = MessengerAutoReplyEngine.evaluateReply(
                true, false, "thread_A", "Alo gấp nhé", "gap", "Đang họp lát nhắn lại!", 60, now, false);
        assertEquals("Đang họp lát nhắn lại!", reply);

        // Self message blocked
        assertNull(MessengerAutoReplyEngine.evaluateReply(
                true, true, "thread_A", "Alo gấp nhé", "gap", "Đang họp lát nhắn lại!", 60, now, false));
        // Echo loop blocked
        assertNull(MessengerAutoReplyEngine.evaluateReply(
                true, false, "thread_A", "Đang họp lát nhắn lại!", "*", "Đang họp lát nhắn lại!", 60, now, true));
        // Cooldown enforced within 60s, unlocked after 61s
        MessengerAutoReplyEngine.recordCooldownForTest("thread_A", now);
        assertNull(MessengerAutoReplyEngine.evaluateReply(
                true, false, "thread_A", "Alo gấp", "gap", "Đang họp lát nhắn lại!", 60, now + 30_000L, false));
        assertNotNull(MessengerAutoReplyEngine.evaluateReply(
                true, false, "thread_A", "Alo gấp", "gap", "Đang họp lát nhắn lại!", 60, now + 61_000L, false));
    }

    @Test
    public void confirmBeforeLikeAllowOnceTokenAndHdSaverHeuristicsWork() {
        Object fakeEvent = new Object();
        assertFalse(MessengerWave6Helpers.isAllowedOnce(fakeEvent, false));
        MessengerWave6Helpers.grantAllowOnce(fakeEvent);
        assertTrue(MessengerWave6Helpers.isAllowedOnce(fakeEvent, false));
        assertTrue(MessengerWave6Helpers.isAllowedOnce(fakeEvent, true));
        assertFalse("Token must be consumed once plugin executes",
                MessengerWave6Helpers.isAllowedOnce(fakeEvent, false));

        // MediaView HD Saver URI ranking & magic sniffing
        assertTrue(MessengerMediaHdSaver.scoreCandidateUri("file:///data/media/full.mp4")
                > MessengerMediaHdSaver.scoreCandidateUri("https://cdn.fbcdn.net/thumb_s.jpg"));
        byte[] mp4 = new byte[]{0, 0, 0, 24, 'f', 't', 'y', 'p', 'm', 'p', '4', '2'};
        byte[] png = new byte[]{(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 13};
        assertEquals(".mp4", MessengerMediaHdSaver.sniffMediaExtension(mp4, ""));
        assertEquals(".png", MessengerMediaHdSaver.sniffMediaExtension(png, ""));
    }

    @Test
    public void exactMessageTimestampsFormatSecondsDualTimezoneRecalledAndPerThreadOverrides() {
        MessengerSettings.setLanguage("vi");
        MessengerSettings.markApplied(MessengerPatchFeature.EXACT_MESSAGE_TIMESTAMPS.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.EXACT_MESSAGE_TIMESTAMPS, true);

        java.util.TimeZone vn = java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh");
        java.util.TimeZone jp = java.util.TimeZone.getTimeZone("Asia/Tokyo");
        java.util.Calendar cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        cal.set(2026, java.util.Calendar.DECEMBER, 12, 21, 5, 24);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        // 2026-12-12T21:05:24Z -> 2026-12-13 04:05:24 UTC+7 (VN), 2026-12-13 06:05:24 UTC+9 (JP)
        long sentMs = cal.getTimeInMillis();
        long sameDayNowMs = sentMs + 60_000L;
        long recalledMs = sentMs + 291_000L; // +4m51s -> 04:10:15 UTC+7 / 06:10:15 UTC+9
        long nextDayNowMs = sentMs + 86_400_000L;

        // 1. Same-day exact HH:mm:ss (same timezone -> no duplicate UTC tag)
        String sameZone = MessengerTimestampHelper.formatSentBadgeWithZones(sentMs, vn, vn, sameDayNowMs);
        assertEquals("◷ 04:05:24", sameZone);
        assertTrue(MessengerTimestampHelper.containsTimestampBadge(sameZone));
        assertFalse(MessengerRecalledMessageKeeper.shouldSuppressMustache(sameZone, true));

        // 2. Same-day with different contact timezone -> shows both device and contact time
        String dualZone = MessengerTimestampHelper.formatSentBadgeWithZones(sentMs, vn, jp, sameDayNowMs);
        assertEquals("◷ 04:05:24 · UTC+9: 06:05:24", dualZone);

        // 3. Previous day -> includes dd/MM
        String prevDay = MessengerTimestampHelper.formatSentBadgeWithZones(sentMs, vn, vn, nextDayNowMs);
        assertEquals("◷ 04:05:24 · 13/12", prevDay);

        // 4. Recalled inline time -> shows both recalled HH:mm:ss and sent HH:mm:ss + contact TZ
        String recSame = MessengerTimestampHelper.formatRecalledInlineTimeWithZones(recalledMs, sentMs, vn, vn);
        assertEquals("04:10:15 · Gửi 04:05:24", recSame);

        String recDual = MessengerTimestampHelper.formatRecalledInlineTimeWithZones(recalledMs, sentMs, vn, jp);
        assertEquals("04:10:15 (UTC+9: 06:10:15) · Gửi 04:05:24", recDual);

        // 5. Vault full datetime includes exact seconds + dd/MM/yyyy + contact TZ
        String vaultDual = MessengerTimestampHelper.formatVaultFullDateTimeWithZones(recalledMs, vn, jp);
        assertEquals("04:10:15 · 13/12/2026 (UTC+9: 06:10:15)", vaultDual);

        // 6. Per-thread timezone override save, resolve, and clear + integration in media/text badges
        MessengerTimestampHelper.setThreadTimeZoneId("ONE_TO_ONE:1:2", "Asia/Tokyo");
        assertEquals("Asia/Tokyo", MessengerTimestampHelper.getThreadTimeZoneId("ONE_TO_ONE:1:2"));
        assertEquals("Asia/Tokyo", MessengerTimestampHelper.resolveDisplayTimeZone("ONE_TO_ONE:1:2").getID());
        assertEquals(1, MessengerTimestampHelper.getAllThreadTimeZones().size());

        MessengerRecalledVaultStore.VaultEntry mediaEntry = new MessengerRecalledVaultStore.VaultEntry(
                "m_ts_vid", "", "ONE_TO_ONE:1:2", "2", "Anh Tú", false,
                MessengerRecalledVaultStore.TYPE_VIDEO, "", "", "", "", 3000L, sentMs, recalledMs, "threadview");
        String mediaBadge = MessengerRecalledMessageKeeper.formatMediaMustacheBadge(mediaEntry);
        assertTrue(mediaBadge.startsWith("[Đã thu hồi · Video · "));
        assertTrue(mediaBadge.contains("Gửi "));

        // Clear thread override
        MessengerTimestampHelper.setThreadTimeZoneId("ONE_TO_ONE:1:2", "");
        assertEquals("", MessengerTimestampHelper.getThreadTimeZoneId("ONE_TO_ONE:1:2"));
        assertTrue(MessengerTimestampHelper.getAllThreadTimeZones().isEmpty());
    }

    @Test
    public void waveAHelpersEnforceEphemeralCaptureStoryFreezeFirewallAndPerChatLock() {
        MessengerWave7Helpers.clearTestState();

        // 1. Ephemeral capture respects conflict-awareness with SECURE_CHAT + View-Once replay & Vault archive
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_EPHEMERAL_CAPTURE.id);
        MessengerSettings.markApplied(MessengerPatchFeature.SECURE_CHAT.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_EPHEMERAL_CAPTURE, true);
        assertTrue(MessengerWave7Helpers.shouldSuppressCaptureNotice());
        assertTrue(MessengerWave7Helpers.shouldPreventViewOnceExpire());
        assertTrue(MessengerWave7Helpers.shouldAllowEphemeralScreenshot());
        byte[] fakeJpeg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 16, 'J', 'F', 'I', 'F', 0, 1};
        MessengerRecalledVaultStore.VaultEntry voEntry = MessengerRecalledVaultStore.archiveRawImageToVault(
                "vo_test_1", "ONE_TO_ONE:10:20", "Anh Tú", "[Ảnh xem 1 lần]", fakeJpeg, "viewonce");
        assertNotNull(voEntry);
        assertTrue(new File(voEntry.archivedPath).isFile());
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SECURE_CHAT, true);
        assertFalse("SECURE_CHAT must take precedence over ephemeral capture unlock",
                MessengerWave7Helpers.shouldAllowEphemeralScreenshot());
        assertTrue("View-Once replay protection stays active even if SECURE_CHAT is ON",
                MessengerWave7Helpers.shouldPreventViewOnceExpire());

        // 1b. Pure-JVM FLAG_SECURE clearing decision + SECURE_CHAT & AppLock conflict preservation
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SECURE_CHAT, false);
        int flagSecure = android.view.WindowManager.LayoutParams.FLAG_SECURE;
        assertTrue("must clear FLAG_SECURE when Ephemeral Capture is ON and AppLock is inactive",
                MessengerWave7Helpers.shouldClearSecureFlags(flagSecure, false));
        assertFalse("must skip relayout when FLAG_SECURE bit is not set",
                MessengerWave7Helpers.shouldClearSecureFlags(0, false));
        assertFalse("must preserve FLAG_SECURE when MessengerAppLock requires secure window",
                MessengerWave7Helpers.shouldClearSecureFlags(flagSecure, true));
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SECURE_CHAT, true);
        assertFalse("must preserve FLAG_SECURE when SECURE_CHAT is ON",
                MessengerWave7Helpers.shouldClearSecureFlags(flagSecure, false));
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SECURE_CHAT, false);
        MessengerWave7Helpers.clearEphemeralSecureFlag(null);
        MessengerWave7Helpers.restoreRecentsScreenshotIfAllowed(null);

        // 2. Story freeze only blocks AUTO_PLAY / AUTO_EXIT, never manual TAP/SWIPE
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_STORY_FREEZE_END.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_STORY_FREEZE_END, true);
        assertTrue(MessengerWave7Helpers.shouldFreezeStoryAdvance("AUTO_PLAY"));
        assertTrue(MessengerWave7Helpers.shouldFreezeStoryAdvance("AUTO_EXIT"));
        assertFalse(MessengerWave7Helpers.shouldFreezeStoryAdvance("TAP"));
        assertFalse(MessengerWave7Helpers.shouldFreezeStoryAdvance("SWIPE_NEXT"));

        // 3. Block update nags & deep telemetry firewall flags
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_BLOCK_UPDATE_NAGS.id);
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_DEEP_PRIVACY_FIREWALL.id);
        assertTrue(MessengerWave7Helpers.shouldBlockInAppUpdates());
        assertTrue(MessengerWave7Helpers.shouldBlockDeepTelemetry());

        // 4. Per-chat biometric vault lock set persistence + 30s grace window
        MessengerWave7Helpers.setThreadLocked("ONE_TO_ONE:10:20", true);
        assertTrue(MessengerWave7Helpers.isThreadLocked("ONE_TO_ONE:10:20"));
        assertFalse(MessengerWave7Helpers.isThreadLocked("ONE_TO_ONE:10:99"));
        assertFalse(MessengerWave7Helpers.isThreadWithinGrace("ONE_TO_ONE:10:20", 10_000L));
        MessengerWave7Helpers.recordThreadUnlocked("ONE_TO_ONE:10:20", 10_000L);
        assertTrue(MessengerWave7Helpers.isThreadWithinGrace("ONE_TO_ONE:10:20", 35_000L));
        assertFalse(MessengerWave7Helpers.isThreadWithinGrace("ONE_TO_ONE:10:20", 45_000L));
        // Locked threads list MUST NOT leak into portable JSON export
        String exported = MessengerSettings.exportJson();
        assertFalse(exported.contains(MessengerSettings.KEY_LOCKED_THREADS_JSON));
        MessengerWave7Helpers.setThreadLocked("ONE_TO_ONE:10:20", false);
        assertFalse(MessengerWave7Helpers.isThreadLocked("ONE_TO_ONE:10:20"));
    }

    @Test
    public void waveBAndWaveCHelpersCoverSchedulingPinsPipAntiSpinnerKeywordsAndVipRadar() {
        MessengerWave8Helpers.clearTestState();
        MessengerWave9Helpers.clearTestState();

        // Wave B: Scheduled Dispatch Queue
        MessengerWave8Helpers.ScheduledItem item = MessengerWave8Helpers.enqueueScheduledMessage(
                "ONE_TO_ONE:1:2", "Anh Tú", "Chúc mừng sinh nhật!", System.currentTimeMillis() + 600_000L);
        assertNotNull(item);
        assertEquals(1, MessengerWave8Helpers.getScheduledQueue().size());
        assertTrue(MessengerWave8Helpers.cancelScheduledMessage(item.id));
        assertTrue(MessengerWave8Helpers.getScheduledQueue().isEmpty());

        // Wave B: E2EE Pinned Message Banner store
        MessengerWave8Helpers.setPinnedMessageForThread("ONE_TO_ONE:1:2", "STK 123456789");
        assertEquals("STK 123456789", MessengerWave8Helpers.getPinnedMessageForThread("ONE_TO_ONE:1:2"));
        MessengerWave8Helpers.setPinnedMessageForThread("ONE_TO_ONE:1:2", "");
        assertEquals("", MessengerWave8Helpers.getPinnedMessageForThread("ONE_TO_ONE:1:2"));

        // Wave B: Inline Floating Video Player URL detection + Extended Story duration + Anti-Spinner
        assertTrue(MessengerWave8Helpers.isSupportedInlineVideoUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ"));
        assertTrue(MessengerWave8Helpers.isSupportedInlineVideoUrl("https://youtu.be/dQw4w9WgXcQ"));
        assertTrue(MessengerWave8Helpers.isSupportedInlineVideoUrl("https://www.tiktok.com/@demo/video/123"));
        assertFalse(MessengerWave8Helpers.isSupportedInlineVideoUrl("https://example.org/?next=youtu.be/video"));
        assertFalse(MessengerWave8Helpers.isSupportedInlineVideoUrl("https://notyoutube.com/watch?v=test"));
        assertFalse(MessengerWave8Helpers.isSupportedInlineVideoUrl("http://youtu.be/video"));
        assertFalse(MessengerWave8Helpers.isSupportedInlineVideoUrl("https://user@youtube.com/watch"));
        assertFalse(MessengerWave8Helpers.isSupportedInlineVideoUrl("https://youtube.com:9443/watch"));
        assertFalse(MessengerWave8Helpers.isSupportedInlineVideoUrl("https://example.com/article"));

        MessengerSettings.markApplied(MessengerPatchFeature.X0R_NATIVE_CAMERA_STORY.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_NATIVE_CAMERA_STORY, true);
        assertEquals(300_000L, MessengerWave8Helpers.overrideStoryMaxDurationMs(20_000L));
        assertTrue(MessengerWave8Helpers.isStuckInboxSpinnerDescription("Đang tải thêm đoạn chat"));
        assertTrue(MessengerWave8Helpers.isStuckInboxSpinnerDescription("Loading more chats"));
        assertFalse(MessengerWave8Helpers.isStuckInboxSpinnerDescription("Tin nhắn mới"));

        // Wave C: Keyword Shield (diacritic-insensitive)
        assertTrue(MessengerWave9Helpers.matchesShieldedKeywords("Cảnh báo tiết lộ kết phim!", "tiet lo, quang cao"));
        assertFalse(MessengerWave9Helpers.matchesShieldedKeywords("Chào buổi sáng", "tiet lo, quang cao"));

        // Wave C: Stranger First-Send Guard
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_STRANGER_SEND_GUARD.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_STRANGER_SEND_GUARD, true);
        assertTrue(MessengerWave9Helpers.requiresStrangerConfirmation("t_stranger_1", false));
        assertFalse(MessengerWave9Helpers.requiresStrangerConfirmation("t_stranger_1", true));
        MessengerWave9Helpers.markStrangerThreadConfirmed("t_stranger_1");
        assertFalse(MessengerWave9Helpers.requiresStrangerConfirmation("t_stranger_1", false));

        // Wave C: VIP Contact Presence Radar + 10m cooldown
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_VIP_PRESENCE_RADAR.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_VIP_PRESENCE_RADAR, true);
        MessengerWave9Helpers.setVipContact("vip_1", true);
        assertTrue(MessengerWave9Helpers.recordVipActivity("vip_1", 1_000_000L));
        assertFalse("Must suppress duplicate VIP alerts within 10m cooldown",
                MessengerWave9Helpers.recordVipActivity("vip_1", 1_100_000L));
        assertTrue("Must alert again after 10m cooldown",
                MessengerWave9Helpers.recordVipActivity("vip_1", 1_700_000L));
        MessengerWave9Helpers.setVipContact("vip_1", false);
        assertFalse(MessengerWave9Helpers.recordVipActivity("vip_1", 2_500_000L));
    }

    @Test
    public void ultraHdPhotoAndAntiDropVideoEngineRaisesCapsAndRespectsSafeLimits() throws Exception {
        MessengerSettings.markApplied(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY.id);
        MessengerSettings.markApplied(MessengerPatchFeature.ORIGINAL_VIDEO_PASSTHROUGH.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY, true);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.ORIGINAL_VIDEO_PASSTHROUGH, true);

        // 1. transcodeConfig disables UIT v1/v2 & Jarvis and raises quality/res ceilings
        java.util.Map<String, Object> cfg = new java.util.HashMap<>();
        cfg.put("ENABLE_UIT_TRANSCODING", Boolean.TRUE);
        cfg.put("ENABLE_UIT_V2", Boolean.TRUE);
        cfg.put("UIT_TRANSCODE_ENABLE_JARVIS", Boolean.TRUE);
        MessengerMediaHelpers.transcodeConfig(cfg);
        assertEquals(Boolean.FALSE, cfg.get("ENABLE_UIT_TRANSCODING"));
        assertEquals(Boolean.FALSE, cfg.get("ENABLE_UIT_V2"));
        assertEquals(Boolean.FALSE, cfg.get("UIT_TRANSCODE_ENABLE_JARVIS"));
        assertEquals(Integer.valueOf(100), cfg.get("MAX_HD_COMPRESSION_QUALITY"));
        assertEquals(Integer.valueOf(8192), cfg.get("MAX_HIGH_RES_IMAGE_SIZE"));

        // 2. PhotoQuality floor, Java fallback JPEG quality & TARGET_IMAGE_SIZE_LIMIT lift
        assertEquals(4096, MessengerMediaHelpers.photoQualityFloor(2048));
        assertEquals(6000, MessengerMediaHelpers.photoQualityFloor(6000));
        assertEquals(98, MessengerMediaHelpers.imageTranscodeQuality(80));
        java.util.Map<String, Object> photoExtras = new java.util.HashMap<>();
        photoExtras.put("TARGET_IMAGE_SIZE_LIMIT", "2400");
        photoExtras.put("IS_HD", Boolean.FALSE);
        MessengerMediaHelpers.boostPhotoTranscodeExtras(photoExtras);
        assertEquals("8192", photoExtras.get("TARGET_IMAGE_SIZE_LIMIT"));
        assertEquals(Boolean.TRUE, photoExtras.get("IS_HD"));
        // Preview thumbnails must stay untouched
        java.util.Map<String, Object> previewExtras = new java.util.HashMap<>();
        previewExtras.put("IS_PREVIEW", Boolean.TRUE);
        previewExtras.put("TARGET_IMAGE_SIZE_LIMIT", "320");
        MessengerMediaHelpers.boostPhotoTranscodeExtras(previewExtras);
        assertEquals("320", previewExtras.get("TARGET_IMAGE_SIZE_LIMIT"));

        // 3. Video passthrough safe 24.5 MB anti-drop ceiling
        assertEquals(-1, MessengerMediaHelpers.videoPassthrough(1, 24_000_000L));
        assertEquals("Oversized >24.5 MB video must fall back to HD transcode to avoid server drop",
                1, MessengerMediaHelpers.videoPassthrough(1, 26_000_000L));

        // 4. boostVideoTranscodeExtras forces IS_HD=true & clears forceTranscode for safe small MP4
        File smallMp4 = new File(tempDir, "clip.mp4");
        Files.write(smallMp4.toPath(), new byte[1024]);
        java.util.Map<String, Object> extras = new java.util.HashMap<>();
        extras.put("IS_HD", Boolean.FALSE);
        extras.put("forceTranscode", Boolean.TRUE);
        MessengerMediaHelpers.boostVideoTranscodeExtras(extras, null, smallMp4.getAbsolutePath());
        assertEquals(Boolean.TRUE, extras.get("IS_HD"));
        assertEquals(Boolean.FALSE, extras.get("forceTranscode"));
    }

    @Test
    public void storyQualityDownloaderBuildsTiersEstimatesSizesAndClassifiesUrls() {
        MessengerSettings.setLanguage("vi");
        assertEquals("0 B", MessengerStoryQualityDownloader.formatHumanSize(0L));
        assertEquals("512 B", MessengerStoryQualityDownloader.formatHumanSize(512L));
        assertEquals("256 KB", MessengerStoryQualityDownloader.formatHumanSize(256L * 1024L));
        assertEquals("2.50 MB", MessengerStoryQualityDownloader.formatHumanSize((long) (2.5 * 1024 * 1024)));

        // Photo size estimation ladder
        long orig = 2_000_000L;
        long high = MessengerStoryQualityDownloader.estimatePhotoTierBytes(orig, MessengerStoryQualityDownloader.MODE_PHOTO_HIGH);
        long compact = MessengerStoryQualityDownloader.estimatePhotoTierBytes(orig, MessengerStoryQualityDownloader.MODE_PHOTO_COMPACT);
        assertTrue(orig > high && high > compact && compact > 0L);

        // Video Story with HD + SD + Cover builds 3 distinct tiers
        java.util.List<MessengerStoryQualityDownloader.QualityOption> vidOpts =
                MessengerStoryQualityDownloader.buildQualityOptions(
                        java.util.Arrays.asList("https://video.fbcdn.net/story_hd.mp4", "https://video.fbcdn.net/story_sd.mp4"),
                        java.util.Collections.singletonList("https://scontent.fbcdn.net/cover.jpg"));
        assertEquals(3, vidOpts.size());
        assertTrue(vidOpts.get(0).isVideo);
        assertTrue(vidOpts.get(1).isVideo);
        assertFalse(vidOpts.get(2).isVideo);
        vidOpts.get(0).bytes = 6_500_000L;
        assertTrue(vidOpts.get(0).formatDisplayLine().contains("6.20 MB"));

        // Photo Story builds 3 quality tiers (Original 100%, High 90%, Compact 720p)
        java.util.List<MessengerStoryQualityDownloader.QualityOption> photoOpts =
                MessengerStoryQualityDownloader.buildQualityOptions(
                        java.util.Collections.emptyList(),
                        java.util.Collections.singletonList("https://scontent.fbcdn.net/story_full.jpg"));
        assertEquals(3, photoOpts.size());
        assertEquals(MessengerStoryQualityDownloader.MODE_ORIGINAL, photoOpts.get(0).mode);
        assertEquals(MessengerStoryQualityDownloader.MODE_PHOTO_HIGH, photoOpts.get(1).mode);
        assertEquals(MessengerStoryQualityDownloader.MODE_PHOTO_COMPACT, photoOpts.get(2).mode);
    }

    @Test
    public void waveDHelpersCoverMacrosCalcVoiceSpeedDoubleTapWallpaperAndSafeCacheCleaner() throws Exception {
        MessengerWave10Helpers.clearTestState();

        // 1. Quick Macros & inline /calc arithmetic evaluator
        MessengerWave10Helpers.putMacro("/stk", "VCB 0123456789 - NGUYEN NGOC ANH TU");
        assertEquals("VCB 0123456789 - NGUYEN NGOC ANH TU", MessengerWave10Helpers.expandSlashCommand("/stk"));
        assertEquals("250000*4 = 1,000,000", MessengerWave10Helpers.expandSlashCommand("/calc 250000*4"));
        assertEquals("10+5*2 = 20", MessengerWave10Helpers.expandSlashCommand("/calc 10+5*2"));
        assertNull("Division by zero must safely return null", MessengerWave10Helpers.expandSlashCommand("/calc 10/0"));
        MessengerWave10Helpers.removeMacro("/stk");

        // 2. Voice Speed Studio clamping (0.5x .. 3.0x)
        MessengerWave10Helpers.setVoicePlaybackSpeed(2.5f);
        assertEquals(2.5f, MessengerWave10Helpers.getVoicePlaybackSpeed(), 0.01f);
        MessengerWave10Helpers.setVoicePlaybackSpeed(9.9f);
        assertEquals(3.0f, MessengerWave10Helpers.getVoicePlaybackSpeed(), 0.01f);

        // 3. Double-Tap Gesture customization & reaction suppression
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_DOUBLE_TAP_ACTION.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_DOUBLE_TAP_ACTION, true);
        MessengerWave10Helpers.setDoubleTapMode(MessengerWave10Helpers.DOUBLE_TAP_STOCK);
        assertFalse(MessengerWave10Helpers.shouldSuppressDoubleTapReaction());
        MessengerWave10Helpers.setDoubleTapMode(MessengerWave10Helpers.DOUBLE_TAP_DISABLE);
        assertTrue(MessengerWave10Helpers.shouldSuppressDoubleTapReaction());

        // 4. Per-chat Custom Wallpaper store
        MessengerWave10Helpers.setThreadWallpaperPath("ONE_TO_ONE:1:2", "/sdcard/Pictures/bg.jpg");
        assertEquals("/sdcard/Pictures/bg.jpg", MessengerWave10Helpers.getThreadWallpaperPath("ONE_TO_ONE:1:2"));
        MessengerWave10Helpers.setThreadWallpaperPath("ONE_TO_ONE:1:2", "");
        assertEquals("", MessengerWave10Helpers.getThreadWallpaperPath("ONE_TO_ONE:1:2"));

        // 5. Smart Cache Cleaner ONLY deletes safe cache folders and NEVER touches non-cache files
        File fakeCache = new File(tempDir, "fake_cache");
        File imgScoped = new File(fakeCache, "image_scoped");
        File vaultGuard = new File(fakeCache, "do_not_delete_me.json");
        assertTrue(imgScoped.mkdirs());
        Files.write(new File(imgScoped, "junk1.jpg").toPath(), new byte[4096]);
        Files.write(new File(fakeCache, "zaxor_photo_tmp.jpg").toPath(), new byte[2048]);
        Files.write(vaultGuard.toPath(), "KEEP".getBytes());

        assertEquals(6144L, MessengerWave10Helpers.scanSafeCacheBytesInDir(fakeCache));
        long freed = MessengerWave10Helpers.cleanSafeCacheInDir(fakeCache);
        assertEquals(6144L, freed);
        assertEquals(0L, MessengerWave10Helpers.scanSafeCacheBytesInDir(fakeCache));
        assertTrue("Non-cache files MUST NEVER be deleted", vaultGuard.isFile());
    }

    @Test
    public void waveEHelpersCoverPrivateNotesRemindersAes256VaultBackupFontScaleAndAutoMute() throws Exception {
        MessengerWave11Helpers.clearTestState();

        // 1. Per-Contact Private Notes (persisted locally & never exported)
        MessengerWave11Helpers.setContactNote("ONE_TO_ONE:1:99", "Khach VIP · Size L · Sinh nhat 15/08");
        assertEquals("Khach VIP · Size L · Sinh nhat 15/08", MessengerWave11Helpers.getContactNote("ONE_TO_ONE:1:99"));
        assertEquals(1, MessengerWave11Helpers.getContactNotesCount());
        assertFalse("Private contact notes must NEVER leak into portable settings JSON",
                MessengerSettings.exportJson().contains("msg_x0r_contact_notes_json"));
        MessengerWave11Helpers.setContactNote("ONE_TO_ONE:1:99", "");
        assertEquals(0, MessengerWave11Helpers.getContactNotesCount());

        // 2. Follow-Up Reminder timestamp calculation (15m, 1h, 3h, tomorrow 08:00)
        long base = 1_700_000_000_000L;
        assertEquals(base + 15L * 60_000L, MessengerWave11Helpers.computeReminderTriggerMs(base, 0));
        assertEquals(base + 60L * 60_000L, MessengerWave11Helpers.computeReminderTriggerMs(base, 1));
        assertEquals(base + 3L * 60L * 60_000L, MessengerWave11Helpers.computeReminderTriggerMs(base, 2));
        assertTrue(MessengerWave11Helpers.computeReminderTriggerMs(base, 3) > base);

        // 3. Authenticated PBKDF2 + AES-256-GCM Vault Backup roundtrip & tamper/wrong-pass rejection
        byte[] secretVault = "{\"vault\":[{\"id\":\"m1\",\"text\":\"Tin thu hoi bi mat\"}]}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] encrypted = MessengerWave11Helpers.encryptVaultPayload(secretVault, "KazeXor#2026".toCharArray());
        assertNotNull(encrypted);
        assertTrue(encrypted.length > secretVault.length + 28);
        byte[] decrypted = MessengerWave11Helpers.decryptVaultPayload(encrypted, "KazeXor#2026".toCharArray());
        assertEquals(new String(secretVault, java.nio.charset.StandardCharsets.UTF_8),
                new String(decrypted, java.nio.charset.StandardCharsets.UTF_8));
        boolean rejectedWrongPass = false;
        try {
            MessengerWave11Helpers.decryptVaultPayload(encrypted, "WrongPass!".toCharArray());
        } catch (Exception expected) {
            rejectedWrongPass = true;
        }
        assertTrue("AES-GCM must reject wrong passphrase", rejectedWrongPass);

        // 4. Independent Messenger Font Scale clamping & Auto-Mute toggle
        MessengerWave11Helpers.setChatFontScalePct(120);
        assertEquals(120, MessengerWave11Helpers.getChatFontScalePct());
        MessengerWave11Helpers.setChatFontScalePct(999);
        assertEquals(100, MessengerWave11Helpers.getChatFontScalePct());

        MessengerSettings.markApplied(MessengerPatchFeature.X0R_AUTO_MUTE_VIDEOS.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_AUTO_MUTE_VIDEOS, true);
        assertTrue(MessengerWave11Helpers.shouldAutoMuteVideos());

        // 5. Chat Quick-Dock MUST default strictly to OFF per AGENTS.md clean-UI invariant
        assertFalse(MessengerPatchFeature.X0R_CHAT_QUICK_DOCK.defaultEnabled);
    }

    @Test
    public void waveFLeakGuardWatermarkAndHtmlEvidenceExporterWorkCleanly() {
        // 1. Sensitive Leak Guard: Luhn payment card, Vietnam 12-digit CCCD, OTP, and zero false positives
        MessengerWave12Helpers.LeakFinding card = MessengerWave12Helpers.detectSensitiveLeak("So the 4532 0151 1283 0366 nhe");
        assertNotNull(card);
        assertEquals(MessengerWave12Helpers.LEAK_CARD, card.type);
        assertTrue(card.masked.endsWith("0366"));

        MessengerWave12Helpers.LeakFinding cccd = MessengerWave12Helpers.detectSensitiveLeak("CCCD cua minh la 079203012345");
        assertNotNull(cccd);
        assertEquals(MessengerWave12Helpers.LEAK_CCCD, cccd.type);
        assertTrue(cccd.masked.contains("079******345"));

        MessengerWave12Helpers.LeakFinding otp = MessengerWave12Helpers.detectSensitiveLeak("Ma OTP giao dich la 849201");
        assertNotNull(otp);
        assertEquals(MessengerWave12Helpers.LEAK_OTP, otp.type);

        // Ordinary phone number / invalid Luhn / normal chat must NOT trigger false positive
        assertNull(MessengerWave12Helpers.detectSensitiveLeak("Alo chieu nay 18h di an pho nhe, goi 0912345678"));
        assertFalse(MessengerWave12Helpers.isValidLuhn("4532015112830367"));

        // 2. Watermark defaults & opt-in invariant (must default OFF so normal photos stay untouched)
        assertFalse(MessengerPatchFeature.X0R_PHOTO_WATERMARK.defaultEnabled);
        assertTrue(MessengerWave12Helpers.getWatermarkText().length() > 5);

        // 3. Vault HTML Evidence Exporter: XSS-safe print-ready A4 HTML generation
        MessengerRecalledVaultStore.VaultEntry sample = new MessengerRecalledVaultStore.VaultEntry(
                "m_html_1", "off_1", "t_1", "u_1", "Khach <script>alert(1)</script>", false,
                MessengerRecalledVaultStore.TYPE_TEXT, "Chuyen khoan 5.000.000d & xac nhan",
                "", "", "", 0L, 1_700_000_000_000L, 1_700_000_015_000L, "test", null);
        String html = MessengerWave12Helpers.buildVaultEvidenceHtml(
                java.util.Collections.singletonList(sample), "Bien Ban X0R");
        assertTrue(html.contains("<!DOCTYPE html>"));
        assertTrue(html.contains("@media print"));
        assertTrue(html.contains("Chuyen khoan 5.000.000d &amp; xac nhan"));
        assertFalse("Raw script tag must be HTML-escaped", html.contains("<script>alert(1)</script>"));
    }

    @Test
    public void waveGAndWaveHBrandingPrivacyAndDiagnosticsWorkCleanly() {
        // 1. Extended Meta ad-attribution URL stripper
        String dirty = "https://example.com/post?id=42&mibextid=abc&sfnsn=mo&fbclid=xyz&__cft__[0]=tok&ref=share#top";
        assertEquals("https://example.com/post?id=42#top", MessengerWave13Helpers.stripAdAttributionParams(dirty));

        // 2. Clean copy sanitizer (strips ZWSP/BOM & tracking URLs)
        assertEquals("Hello World", MessengerWave13Helpers.sanitizeCopiedText("\uFEFFHello\u200B World\u200C "));
        assertEquals("https://example.com/p", MessengerWave13Helpers.sanitizeCopiedText("\u200Bhttps://example.com/p?fbclid=123&utm_source=fb"));

        // 3. Vault retention policy validation & static packaging opt-in invariants
        MessengerSettings.setWave13VaultRetentionDays(30);
        assertEquals(30, MessengerWave13Helpers.getVaultRetentionDays());
        MessengerSettings.setWave13VaultRetentionDays(999);
        assertEquals(0, MessengerWave13Helpers.getVaultRetentionDays());
        assertFalse(MessengerPatchFeature.X0R_CUSTOM_APP_ICON.defaultEnabled);
        assertFalse(MessengerPatchFeature.X0R_CUSTOM_APP_NAME.defaultEnabled);

        // 4. Redacted zero-PII diagnostics report
        String diag = MessengerWave13Helpers.buildRedactedDiagnosticsReport();
        assertTrue(diag.contains("238"));
        assertTrue(diag.contains("Zero PII"));

        // 4d. Wave 16 (Wave N) name mask, VietQR detector & ghost quick-switch verification
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_SHOULDER_SURF_NAME_MASK.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_SHOULDER_SURF_NAME_MASK, true);
        assertFalse("Nguyen Van A".equals(MessengerWave16Helpers.maskContactNameIfEnabled("Nguyen Van A")));
        assertTrue(MessengerWave16Helpers.isVietQrPayload("00020101021238570010A00000072701270006970436"));
        assertFalse(MessengerWave16Helpers.isVietQrPayload("hello world"));

        // 4c. Wave 15 (Wave L & M) productivity, anti-scam, decoy PIN & bitrate engine verification
        assertEquals("19034567890123", MessengerWave15Helpers.extractBankOrParcelCode("Chuyen vao VCB: 19034567890123 nha"));
        assertEquals("SPXVN0123456789", MessengerWave15Helpers.extractBankOrParcelCode("Ma don SPXVN0123456789 da giao"));
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_ANTI_SCAM_DETECTOR.id);
        assertTrue(MessengerWave15Helpers.isLikelyScamMessage("Tuyen CTV viec nhe luong cao ngay 500k"));
        assertFalse(MessengerWave15Helpers.isLikelyScamMessage("Toi nay di uong tra da khong"));
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_DECOY_PIN_PANIC_MODE.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_DECOY_PIN_PANIC_MODE, true);
        MessengerSettings.putString("msg_x0r_decoy_pin", "9999");
        assertTrue(MessengerWave15Helpers.tryActivateDecoyPin("9999"));
        assertTrue(MessengerWave15Helpers.isDecoyModeActive());
        MessengerWave15Helpers.clearDecoyMode();
        assertFalse(MessengerWave15Helpers.isDecoyModeActive());
        assertTrue(MessengerWave15Helpers.computeTargetVideoBitrateKbps(60_000L, 24) >= 2000);
        assertEquals("Minh_Tu", MessengerWave15Helpers.sanitizeSenderFolderName("Minh/Tu"));
        assertEquals("1. A\n2. B", MessengerWave15Helpers.formatAsQuotedBullets("A\nB"));
        assertEquals(2, MessengerWave15Helpers.splitLongMessage("a".repeat(500), 300).size());

        // 4b. Wave 14 (Wave I/J/K) telemetry firewall & settings verification
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_BLOCK_ATTENTION_LOGGING.id);
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_BLOCK_INBOX_AD_LOGGING.id);
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_BLOCK_LIVE_CONN_LOGGING.id);
        assertTrue(MessengerWave14Helpers.shouldDropAnalyticsEvent("vpv_dwell_time_event"));
        assertTrue(MessengerWave14Helpers.shouldDropAnalyticsEvent("inbox_ad_click"));
        assertTrue(MessengerWave14Helpers.shouldDropAnalyticsEvent("mqtt_conn_state"));
        assertFalse(MessengerWave14Helpers.shouldDropAnalyticsEvent("normal_message_sent"));
        MessengerSettings.setHideIncomingTypingEnabled(true);
        assertTrue(MessengerSettings.isHideIncomingTypingEnabled());
        MessengerSettings.setHideIncomingTypingEnabled(false);
        assertFalse(MessengerSettings.isHideIncomingTypingEnabled());
        MessengerSettings.setWave14CustomPickerPkg("com.google.android.apps.photos");
        assertEquals("com.google.android.apps.photos", MessengerSettings.getWave14CustomPickerPkg());

        // 5. Meta One App Icons metadata & benefit bypass guard
        assertEquals(13, MessengerWave13Helpers.META_ONE_ICON_OPTIONS.length);
        assertFalse(MessengerWave13Helpers.shouldBypassCustomAppIconBenefit("CUSTOM_APP_ICON"));
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_META_ONE_APP_ICONS.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_META_ONE_APP_ICONS, true);
        assertTrue(MessengerWave13Helpers.shouldBypassCustomAppIconBenefit("CUSTOM_APP_ICON"));
        assertFalse(MessengerWave13Helpers.shouldBypassCustomAppIconBenefit("OTHER_BENEFIT"));
        assertTrue(MessengerWave13Helpers.shouldForceEnableAppIconKillSwitch("com.facebook.messaging.appicon.plugins.AppiconKillSwitch"));
        assertFalse(MessengerWave13Helpers.shouldForceEnableAppIconKillSwitch("com.facebook.messaging.other.KillSwitch"));

        // 6. All Hidden & Meta One Features Unlocker
        assertFalse(MessengerWave13Helpers.shouldForceEnableHiddenKillSwitch("com.facebook.messaging.quicksnap.plugins.QuicksnapKillSwitch"));
        MessengerSettings.markApplied(MessengerPatchFeature.X0R_UNLOCK_HIDDEN_FEATURES.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_UNLOCK_HIDDEN_FEATURES, true);
        assertTrue(MessengerWave13Helpers.shouldForceEnableHiddenKillSwitch("com.facebook.messaging.quicksnap.plugins.QuicksnapKillSwitch"));
        assertTrue(MessengerWave13Helpers.shouldForceEnableHiddenKillSwitch("com.facebook.messaging.accounttheme.plugins.settings.AccountthemeSettingsKillSwitch"));
        assertTrue(MessengerWave13Helpers.shouldForceEnableHiddenKillSwitch("com.facebook.messaging.cuckoo.thirdpartychats.plugins.ThirdPartyChatsKillSwitch"));
        assertTrue(MessengerWave13Helpers.shouldBypassHiddenBenefit("META_SUBS_BENEFIT_STORY_VIEWER_LIST_UPSELL"));
        assertFalse(MessengerWave13Helpers.shouldBypassHiddenBenefit("UNRELATED_BENEFIT"));

        // 7. Quicksnap Daily Vault URL filter & candidate ordering
        assertTrue(MessengerQuicksnapVault.isImageCandidateUri("https://scontent.xx.fbcdn.net/v/t1.15752-9/snap.jpg"));
        assertFalse(MessengerQuicksnapVault.isImageCandidateUri("https://video.xx.fbcdn.net/v/clip.mp4"));
        java.util.List<String> orderedQs = MessengerQuicksnapVault.orderCandidateUrls(java.util.Arrays.asList(
                "https://scontent.xx.fbcdn.net/v/snap.jpg?oh=abc",
                "file:///data/user/0/com.facebook.orca/cache/snap.jpg",
                "https://scontent.xx.fbcdn.net/v/snap.jpg?oh=abc"
        ));
        assertEquals(2, orderedQs.size());
        assertTrue("Local file URI must be tried before remote CDN", orderedQs.get(0).startsWith("file://"));
        assertEquals("https://scontent.xx.fbcdn.net/v/snap.jpg",
                MessengerQuicksnapVault.canonicalUrlKey("https://scontent.xx.fbcdn.net/v/snap.jpg?oh=abc&_nc_gid=1"));

        // 8. Recalled custom colors & animated text effects
        MessengerSettings.setRecalledBadgeHex("#38BDF8");
        MessengerSettings.setRecalledBodyHex("#A855F7");
        MessengerSettings.setRecalledCustomLabel("Bị xóa rồi");
        MessengerSettings.setRecalledFontStyle("bold_italic");
        MessengerSettings.setRecalledBadgeScalePercent(95);
        MessengerSettings.setRecalledStrikeBodyEnabled(true);
        MessengerSettings.setRecalledUnderlineBadgeEnabled(true);
        assertEquals("Bị xóa rồi", MessengerSettings.getRecalledCustomLabel());
        assertEquals("bold_italic", MessengerSettings.getRecalledFontStyle());
        assertEquals(95, MessengerSettings.getRecalledBadgeScalePercent());
        assertEquals(android.graphics.Color.parseColor("#38BDF8"), MessengerRecalledMessageKeeper.getRecalledBadgeColorInt());
        assertEquals(android.graphics.Color.parseColor("#A855F7"), MessengerRecalledMessageKeeper.getRecalledBodyColorInt());
        for (String eff : new String[]{"none", "gradient", "rainbow", "glow", "shimmer", "pulse", "pill", "fire", "ice", "matrix", "glitch_shadow"}) {
            MessengerSettings.setRecalledTextEffect(eff);
            assertEquals(eff, MessengerSettings.getRecalledTextEffect());
            assertNotNull(MessengerRecalledMessageKeeper.buildBadgedText("Test tin nhắn thu hồi"));
            assertNotNull(MessengerRecalledMessageKeeper.buildInboxRecalledSnippet("Test"));
        }
    }
}
