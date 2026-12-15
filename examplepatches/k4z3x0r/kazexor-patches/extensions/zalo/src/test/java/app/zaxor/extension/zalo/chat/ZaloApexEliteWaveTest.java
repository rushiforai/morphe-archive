package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.zalo.media.ZaloMediaEliteTools;
import app.zaxor.extension.zalo.privacy.ZaloStealthAndSafetySuite;
import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.work.ZaloWorkProductivitySuite;

public class ZaloApexEliteWaveTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Before
    public void setUp() {
        ZaloEliteChatGuards.clearCopyTrackerForTest();
        ZaloStealthAndSafetySuite.resetFlipDetectorForTest();
    }

    @Test
    public void wrongGroupAndCrossChatPasteGuardDetectsMismatchAndSensitiveWorkText() {
        ZaloEliteChatGuards.recordCopiedFromChat("chat_A", "Noi xau sep hom nay", 10_000L);

        // Cross-chat paste within 30s triggers warning
        ZaloEliteChatGuards.SendRiskVerdict cross = ZaloEliteChatGuards.evaluateSendRisk(
            "group_Work", "Noi xau sep hom nay", true, 25_000L);
        assertTrue(cross.shouldWarn);
        assertEquals("CROSS_CHAT_PASTE", cross.reasonCode);

        // Same chat paste does not trigger cross-chat warning
        ZaloEliteChatGuards.SendRiskVerdict same = ZaloEliteChatGuards.evaluateSendRisk(
            "chat_A", "Noi xau sep hom nay", false, 25_000L);
        assertFalse(same.shouldWarn);

        // Sensitive keyword in work group triggers warning even after 30s
        ZaloEliteChatGuards.SendRiskVerdict sensitive = ZaloEliteChatGuards.evaluateSendRisk(
            "group_Work", "Gửi anh mật khẩu và mã OTP nhé", true, 90_000L);
        assertTrue(sensitive.shouldWarn);
        assertEquals("SENSITIVE_IN_WORK_GROUP", sensitive.reasonCode);
    }

    @Test
    public void vnScamShieldScoresImpersonationAndUrgentLoanCombos() {
        ZaloEliteChatGuards.ScamAssessment safe = ZaloEliteChatGuards.assessScamRisk(
            "Chiều nay đi cafe không bạn ơi", false, false);
        assertEquals(ZaloEliteChatGuards.ScamLevel.SAFE, safe.level);

        ZaloEliteChatGuards.ScamAssessment crit = ZaloEliteChatGuards.assessScamRisk(
            "Em đang cần chuyển khoản gấp vào STK 19034567891234 và cài VNeID dichvucong.apk để xác thực OTP",
            true, false);
        assertEquals(ZaloEliteChatGuards.ScamLevel.CRITICAL, crit.level);
        assertTrue(crit.score >= 80);
        assertFalse(crit.reasonsVi.isEmpty());

        ZaloEliteChatGuards.ScamAssessment strangerCall = ZaloEliteChatGuards.assessScamRisk(
            "", true, true);
        assertEquals(ZaloEliteChatGuards.ScamLevel.MEDIUM, strangerCall.level);
    }

    @Test
    public void antiEditInlineDiffAndSecondBrainMarkdownClipWork() {
        String diff = ZaloEliteChatGuards.formatInlineDiff(
            "Báo giá đơn hàng 1.500k bao ship",
            "Báo giá đơn hàng 2.500k chưa ship");
        assertTrue(diff.contains("[-1.500k bao]"));
        assertTrue(diff.contains("[+2.500k chưa]"));

        String md = ZaloEliteChatGuards.buildMarkdownNote(
            "Báo giá dự án", "Anh Tú", "Nhóm Kinh Doanh",
            "Tổng chi phí 5tr5", Arrays.asList("Công Việc", "zalo"), 1_765_700_000_000L);
        assertTrue(md.startsWith("---\n"));
        assertTrue(md.contains("source: Zalo"));
        assertTrue(md.contains("  - congviec"));
        assertTrue(md.contains("# Báo giá dự án"));
        assertTrue(ZaloEliteChatGuards.buildSafeMarkdownFileName("Báo giá 2026!", 1_765_700_000_000L).endsWith(".md"));
    }

    @Test
    public void scheduledQueueDueFilterWorkDigestAndOffDutyStealthWork() {
        List<ZaloWorkProductivitySuite.ScheduledMessage> queue = Arrays.asList(
            new ZaloWorkProductivitySuite.ScheduledMessage("1", "Sếp", "Báo cáo sáng", 1000L, false),
            new ZaloWorkProductivitySuite.ScheduledMessage("2", "Vợ", "Chúc ngủ ngon", 5000L, false),
            new ZaloWorkProductivitySuite.ScheduledMessage("3", "Team", "Done", 500L, true)
        );
        List<ZaloWorkProductivitySuite.ScheduledMessage> due = ZaloWorkProductivitySuite.findDueMessages(queue, 2000L);
        assertEquals(1, due.size());
        assertEquals("1", due.get(0).id);

        List<ZaloWorkProductivitySuite.ChatSnippet> snippets = Arrays.asList(
            new ZaloWorkProductivitySuite.ChatSnippet("Khách A", "Gửi giúp anh báo giá 1tr5 gấp trước 17h?", false, 100L),
            new ZaloWorkProductivitySuite.ChatSnippet("Bạn B", "Ok em đã ck 500k", true, 200L),
            new ZaloWorkProductivitySuite.ChatSnippet("Sếp", "Xác nhận deadline giúp anh", false, 300L)
        );
        ZaloWorkProductivitySuite.WorkDigestReport report = ZaloWorkProductivitySuite.buildWorkDigest(snippets);
        assertEquals(2, report.unrepliedActionable.size());
        assertEquals(2_000_000L, report.totalVnAmountVnd);

        Set<String> workKw = new HashSet<>(Arrays.asList("cong viec", "du an", "cty"));
        assertTrue(ZaloWorkProductivitySuite.isWorkChatSuppressed(true, "Nhóm Dự Án 2026", null, workKw));
        assertFalse(ZaloWorkProductivitySuite.isWorkChatSuppressed(true, "Gia đình nhỏ", null, workKw));
        assertFalse(ZaloWorkProductivitySuite.isWorkChatSuppressed(false, "Nhóm Dự Án 2026", null, workKw));
    }

    @Test
    public void encryptedKxzArchiveRoundTripsAndSearchesDiacriticInsensitively() throws Exception {
        List<ZaloWorkProductivitySuite.ArchiveEntry> entries = Arrays.asList(
            new ZaloWorkProductivitySuite.ArchiveEntry("m1", "Kế Toán", "Lan", "Hóa đơn tiền điện tháng 12 là 1tr2", 100L),
            new ZaloWorkProductivitySuite.ArchiveEntry("m2", "Gia Đình", "Mẹ", "Tối nay về ăn cơm nhé", 200L)
        );
        String kxz = ZaloWorkProductivitySuite.encryptArchive(entries, "KazeXor#2026".toCharArray());
        assertTrue(kxz.contains("kxz-v1"));
        assertFalse(kxz.contains("Hóa đơn"));

        List<ZaloWorkProductivitySuite.ArchiveEntry> decoded =
            ZaloWorkProductivitySuite.decryptArchive(kxz, "KazeXor#2026".toCharArray());
        assertEquals(2, decoded.size());

        List<ZaloWorkProductivitySuite.ArchiveEntry> hits =
            ZaloWorkProductivitySuite.searchArchiveOffline(decoded, "hoa don dien");
        assertEquals(1, hits.size());
        assertEquals("m1", hits.get(0).id);

        try {
            ZaloWorkProductivitySuite.decryptArchive(kxz, "WrongPass".toCharArray());
            fail("Expected AEAD decryption failure on wrong passphrase");
        } catch (Exception expected) {
            assertNotNull(expected);
        }
    }

    @Test
    public void voiceSkipSilenceStorageRadarVipKeepAndSmartReceiptWork() throws Exception {
        // 1. Skip Silence trims sustained silent frames while keeping speech frames
        int sr = 16000;
        int frame = sr / 50; // 320 samples (20ms)
        short[] pcm = new short[frame * 10];
        // Frames 0..1 loud speech, 2..7 pure silence, 8..9 loud speech
        for (int i = 0; i < frame * 2; i++) pcm[i] = 5000;
        for (int i = frame * 8; i < frame * 10; i++) pcm[i] = -5000;
        short[] trimmed = ZaloMediaEliteTools.stripSilencePcm16(pcm, sr, 400.0, 1);
        assertEquals(frame * 5, trimmed.length); // 2 loud + 1 kept silent + 2 loud

        // 2. Per-Chat Storage Radar + Whitelist Purge
        File root = tmp.newFolder("zalo_cache");
        File vipDir = new File(root, "GiaDinh");
        File spamDir = new File(root, "NhomSpam");
        assertTrue(vipDir.mkdirs());
        assertTrue(spamDir.mkdirs());
        File vipFile = writeBytes(new File(vipDir, "photo.jpg"), "same-bytes-123456");
        File spam1 = writeBytes(new File(spamDir, "a.jpg"), "same-bytes-123456");
        File spam2 = writeBytes(new File(spamDir, "b.jpg"), "same-bytes-123456");
        long oldTs = 1_000_000L;
        assertTrue(vipFile.setLastModified(oldTs));
        assertTrue(spam1.setLastModified(oldTs));
        assertTrue(spam2.setLastModified(oldTs));

        Set<String> wl = Collections.singleton("giadinh");
        List<ZaloMediaEliteTools.FolderUsage> radar = ZaloMediaEliteTools.scanStorageRadar(root, wl);
        assertEquals(2, radar.size());
        assertEquals("NhomSpam", radar.get(0).name);
        assertEquals(1, radar.get(0).duplicateCount);
        assertTrue(radar.get(1).whitelisted);

        long freed = ZaloMediaEliteTools.purgeNonWhitelistedOldMedia(radar, 30, 100L * 86_400_000L);
        assertTrue(freed > 0L);
        assertTrue(vipFile.exists());
        assertFalse(spam1.exists());

        // 3. VIP Auto-Keep Sentinel
        File keepRoot = tmp.newFolder("zalo_keep");
        File doc = writeBytes(new File(root, "HopDong_2026.pdf"), "pdf-binary-content");
        assertNull(ZaloMediaEliteTools.mirrorVipMediaIfEligible(doc, "Gia Dinh", Collections.singleton("gia dinh"), keepRoot, true, false));
        File mirrored = ZaloMediaEliteTools.mirrorVipMediaIfEligible(doc, "Gia Dinh", Collections.singleton("gia dinh"), keepRoot, true, true);
        assertNotNull(mirrored);
        assertTrue(mirrored.exists());

        // 4. Smart Receipt Renamer & PDF Target-MB Scaling
        String receipt = ZaloMediaEliteTools.buildSmartReceiptFileName("Nguyễn Văn A", "Đã chuyển 1.500k", "png", 1_765_700_000_000L);
        assertTrue(receipt.endsWith("_Nguyen_Van_A_1500k.png"));
        assertTrue(ZaloMediaEliteTools.computePdfMaxSideForTargetMb(20, 2) < 1200);
        assertEquals(1600, ZaloMediaEliteTools.computePdfMaxSideForTargetMb(2, 0));
    }

    @Test
    public void streamerRedactFlipPanicCallTimersAndBackupAllowlistWork() {
        String alias = ZaloStealthAndSafetySuite.redactDisplayName("Nguyễn Hoàng Tú");
        assertTrue(alias.startsWith("User #"));
        String masked = ZaloStealthAndSafetySuite.redactSensitivePreview("Gọi 0987654321 chuyển 2.500k vào 190345678912");
        assertFalse(masked.contains("0987654321"));
        assertFalse(masked.contains("190345678912"));
        assertFalse(masked.contains("2.500k"));

        // Flip-to-lock requires face-down >= 250ms
        assertFalse(ZaloStealthAndSafetySuite.evaluateFlipPanic(-8.5f, 1000L));
        assertFalse(ZaloStealthAndSafetySuite.evaluateFlipPanic(-8.5f, 1100L));
        assertTrue(ZaloStealthAndSafetySuite.evaluateFlipPanic(-8.5f, 1300L));

        // Call haptic pacer & sleep auto-hangup
        assertFalse(ZaloStealthAndSafetySuite.shouldFireCallHapticTick(240_000L, 5, 0));
        assertTrue(ZaloStealthAndSafetySuite.shouldFireCallHapticTick(300_000L, 5, 0));
        assertFalse(ZaloStealthAndSafetySuite.shouldFireCallHapticTick(360_000L, 5, 1));
        assertTrue(ZaloStealthAndSafetySuite.shouldAutoHangupCall(3_600_000L, 60));
        assertFalse(ZaloStealthAndSafetySuite.shouldAutoHangupCall(1_800_000L, 60));

        // Backup allowlist includes portable Elite Wave keys and excludes sensitive hashes
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.WRONG_GROUP_GUARD_ENABLED));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.OFF_DUTY_WORK_STEALTH));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.SENIOR_SAFE_MODE_ACTIVE));
        assertFalse(SettingsBackup.isBackupableKey(ZaxorPrefs.SECRET_DIAL_CODE_HASH));
        assertFalse(SettingsBackup.isBackupableKey(ZaxorPrefs.SENIOR_SAFE_MODE_SNAPSHOT));
        assertTrue(ZaxorPrefs.isPauseImmuneKey(ZaxorPrefs.FLIP_TO_LOCK_PANIC));
    }

    private static File writeBytes(File f, String content) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return f;
    }
}
