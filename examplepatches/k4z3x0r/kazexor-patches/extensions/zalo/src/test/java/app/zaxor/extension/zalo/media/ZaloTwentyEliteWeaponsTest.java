/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipFile;

import app.zaxor.extension.zalo.chat.ZaloWorkFinanceSuite;
import app.zaxor.extension.zalo.messages.ZaloProductivityFlowSuite;
import app.zaxor.extension.zalo.privacy.ZaloPrivacyDefenseSuite;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive unit test suite verifying all 20 clean-room power features distributed evenly
 * across the 50 Zalo Flagship Suites.
 */
@RunWith(RobolectricTestRunner.class)
public final class ZaloTwentyEliteWeaponsTest {

    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        ZaxorPrefs.of(ctx).edit().clear().commit();
        ZaloPrivacyDefenseSuite.setPanicBlurActive(false);
    }

    @Test
    public void feature01_hideLastMessagePreviewMasksInboxText() {
        assertEquals("Chuyển khoản 5tr nhé", ZaloPrivacyDefenseSuite.maskInboxPreviewIfEnabled(ctx, "Chuyển khoản 5tr nhé", true));
        ZaxorPrefs.of(ctx).edit().putBoolean(ZaxorPrefs.HIDE_LAST_MSG_PREVIEW, true).commit();
        String masked = ZaloPrivacyDefenseSuite.maskInboxPreviewIfEnabled(ctx, "Chuyển khoản 5tr nhé", true);
        assertTrue(masked.contains("ẩn nội dung"));
    }

    @Test
    public void feature02_shakeMagnitudeDetectsIntentionalWristShakeOnly() {
        assertFalse(ZaloPrivacyDefenseSuite.isShakeMagnitude(0f, 9.81f, 0f)); // stationary 1.0g
        assertTrue(ZaloPrivacyDefenseSuite.isShakeMagnitude(25f, 12f, 5f));   // firm wrist shake > 2.35g
    }

    @Test
    public void feature03_bankSlipOcrParserAndCsvExportWithUtf8Bom() {
        long now = 1_765_780_000_000L;
        ZaloWorkFinanceSuite.BankSlipEntry entry = ZaloWorkFinanceSuite.parseBankSlipOcr(
            "Vietcombank Chuyen khoan thanh cong 2.500.000 VND noi dung: Thanh toan don hang", now);
        assertNotNull(entry);
        assertEquals("Vietcombank", entry.bank);
        assertEquals(2_500_000L, entry.amountVnd);

        ZaloWorkFinanceSuite.recordBankSlip(ctx, entry);
        List<ZaloWorkFinanceSuite.BankSlipEntry> loaded = ZaloWorkFinanceSuite.loadBankLedger(ctx);
        assertEquals(1, loaded.size());
        String csv = ZaloWorkFinanceSuite.exportBankLedgerCsv(loaded);
        assertTrue(csv.startsWith("\uFEFFTimestamp,Bank,Amount_VND,Note"));
        assertTrue(csv.contains("2500000"));
    }

    @Test
    public void feature04_scheduledSendQueueReturnsOnlyDueDrafts() {
        long now = 1_765_780_000_000L;
        ZaloWorkFinanceSuite.addScheduledDraft(ctx, new ZaloWorkFinanceSuite.ScheduledDraft("1", "Sếp", "Báo cáo sáng", now - 10_000L));
        ZaloWorkFinanceSuite.addScheduledDraft(ctx, new ZaloWorkFinanceSuite.ScheduledDraft("2", "Bạn", "Chúc ngủ ngon", now + 60_000L));
        List<ZaloWorkFinanceSuite.ScheduledDraft> due = ZaloWorkFinanceSuite.listDueScheduledDrafts(ctx, now);
        assertEquals(1, due.size());
        assertEquals("Báo cáo sáng", due.get(0).messageText);
    }

    @Test
    public void feature05_watermarkPresetsAndDiagonalBitmapOverlay() {
        String text = ZaloMediaDocSuite.resolveWatermarkText(ctx, ZaloMediaDocSuite.WATERMARK_PRESET_SHOP, null);
        assertTrue(text.contains("SHOP"));
        Bitmap src = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        src.eraseColor(Color.WHITE);
        Bitmap out = ZaloMediaDocSuite.applyDiagonalWatermark(src, text, 110);
        assertNotNull(out);
        assertEquals(64, out.getWidth());
    }

    @Test
    public void feature06_smartGroupDigestClassifiesMessages() {
        assertEquals(ZaloProductivityFlowSuite.DIGEST_MENTION,
            ZaloProductivityFlowSuite.classifyGroupMessage("Nhờ @Tú duyệt giúp em", "Tú"));
        assertEquals(ZaloProductivityFlowSuite.DIGEST_FILE,
            ZaloProductivityFlowSuite.classifyGroupMessage("Gửi anh file hop_dong_2026.pdf", "Tú"));
        assertEquals(ZaloProductivityFlowSuite.DIGEST_LINK,
            ZaloProductivityFlowSuite.classifyGroupMessage("Xem tài liệu tại https://example.com/doc", "Tú"));
        assertEquals(ZaloProductivityFlowSuite.DIGEST_FINANCE,
            ZaloProductivityFlowSuite.classifyGroupMessage("STK 19036688999 tổng 500.000đ", "Tú"));
        assertEquals(ZaloProductivityFlowSuite.DIGEST_NONE,
            ZaloProductivityFlowSuite.classifyGroupMessage("Ok ạ", "Tú"));
    }

    @Test
    public void feature07_documentScanFilterProducesCrispHighContrastBw() {
        Bitmap src = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
        src.eraseColor(Color.rgb(210, 210, 210));
        src.setPixel(2, 2, Color.rgb(30, 30, 30));
        Bitmap scanned = ZaloMediaDocSuite.applyDocumentScanFilter(src, true);
        assertEquals(Color.WHITE, scanned.getPixel(0, 0));
        assertTrue(Color.red(scanned.getPixel(2, 2)) < 40);
    }

    @Test
    public void feature08_perChatBiometricLockUsesO1CacheAndRespectsMasterToggle() {
        ZaloPrivacyDefenseSuite.setChatLocked(ctx, "uid_secret_1", true);
        assertFalse(ZaloPrivacyDefenseSuite.isChatLocked(ctx, "uid_secret_1")); // master toggle off
        ZaxorPrefs.of(ctx).edit().putBoolean(ZaxorPrefs.PER_CHAT_BIOMETRIC_LOCK, true).commit();
        assertTrue(ZaloPrivacyDefenseSuite.isChatLocked(ctx, "uid_secret_1"));
        assertFalse(ZaloPrivacyDefenseSuite.isChatLocked(ctx, "uid_public_2"));
    }

    @Test
    public void feature09_autoEarpieceToggleDefaultsOffAndPersists() {
        assertFalse(ZaloMediaDocSuite.isAutoEarpieceEnabled(ctx));
        ZaxorPrefs.of(ctx).edit().putBoolean(ZaxorPrefs.AUTO_EARPIECE_VOICE, true).commit();
        assertTrue(ZaloMediaDocSuite.isAutoEarpieceEnabled(ctx));
    }

    @Test
    public void feature10_cellularUltraSaverDefaultsOff() {
        assertFalse(ZaloProductivityFlowSuite.isCellularUltraSaverEnabled(ctx));
        assertFalse(ZaloProductivityFlowSuite.shouldThrottleForCellularSaver(ctx));
    }

    @Test
    public void feature11_antiScamApkGuardFlagsFakeVneidAndTaxApks() {
        ZaloPrivacyDefenseSuite.FileRiskAssessment vneid = ZaloPrivacyDefenseSuite.assessIncomingFile("CapNhat_VNeID_v2.apk");
        assertTrue(vneid.dangerous);
        assertEquals(100, vneid.riskScore);

        ZaloPrivacyDefenseSuite.FileRiskAssessment cleanPdf = ZaloPrivacyDefenseSuite.assessIncomingFile("BaoCao_Thang12.pdf");
        assertFalse(cleanPdf.dangerous);
        assertEquals(0, cleanPdf.riskScore);
    }

    @Test
    public void feature12_inCallQuickMemoAppendsTimestampedNotes() {
        long now = 1_765_780_000_000L;
        ZaloProductivityFlowSuite.appendInCallMemo(ctx, "partner_01", "STK 0123456789 VCB", now);
        ZaloProductivityFlowSuite.appendInCallMemo(ctx, "partner_01", "Giao hàng Quận 1", now + 60_000L);
        String note = ZaloProductivityFlowSuite.getInCallMemo(ctx, "partner_01");
        assertTrue(note.contains("STK 0123456789 VCB"));
        assertTrue(note.contains("Giao hàng Quận 1"));
    }

    @Test
    public void feature13_smartTemplateVariablesExpandPlaceholders() {
        long now = 1_765_780_000_000L;
        String expanded = ZaloWorkFinanceSuite.expandTemplateVariables(
            "Chào {ten}, ngày {ngay} lúc {gio}, STK: {stk}", "Anh Tú", "19038888999", now);
        assertTrue(expanded.contains("Chào Anh Tú"));
        assertTrue(expanded.contains("19038888999"));
        assertFalse(expanded.contains("{ten}"));
        assertFalse(expanded.contains("{ngay}"));
    }

    @Test
    public void feature14_voiceToTranslateFormatsCleanDualLine() {
        String res = ZaloMediaDocSuite.formatVoiceTranslationResult("Hello team", "Xin chào cả nhóm");
        assertEquals("Hello team\n\u21B3 Xin chào cả nhóm", res);
    }

    @Test
    public void feature15_readingPositionPinPersistsPerConversation() {
        ZaloProductivityFlowSuite.saveReadingPin(ctx, "group_99", "Chốt phương án thiết kế Q4", 1_765_780_000_000L);
        assertEquals("Chốt phương án thiết kế Q4", ZaloProductivityFlowSuite.getReadingPinSnippet(ctx, "group_99"));
    }

    @Test
    public void feature16_seniorSafeModeAppliesAndRestoresSnapshot() {
        ZaxorPrefs.of(ctx).edit().putInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 100).commit();
        ZaloPrivacyDefenseSuite.setSeniorSafeMode(ctx, true);
        assertTrue(ZaloPrivacyDefenseSuite.isSeniorSafeModeEnabled(ctx));
        assertTrue(ZaloPrivacyDefenseSuite.isAntiScamApkGuardEnabled(ctx));
        assertEquals(135, ZaxorPrefs.of(ctx).getInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 100));

        ZaloPrivacyDefenseSuite.setSeniorSafeMode(ctx, false);
        assertFalse(ZaloPrivacyDefenseSuite.isSeniorSafeModeEnabled(ctx));
        assertEquals(100, ZaxorPrefs.of(ctx).getInt(ZaxorPrefs.APP_FONT_SCALE_PERCENT, 100));
    }

    @Test
    public void feature17_chatMediaZipArchivePackagesFilesSafelyAgainstZipSlip() throws Exception {
        assertEquals("evil.txt", ZaloMediaDocSuite.sanitizeZipEntryName("../../etc/../evil.txt"));
        File dir = new File(ctx.getCacheDir(), "zip_test_20");
        dir.mkdirs();
        File f1 = new File(dir, "invoice.txt");
        try (FileOutputStream fos = new FileOutputStream(f1)) {
            fos.write("hello".getBytes(StandardCharsets.UTF_8));
        }
        File outZip = new File(dir, "bundle.zip");
        int count = ZaloMediaDocSuite.createMediaZipArchive(Arrays.asList(f1), outZip);
        assertEquals(1, count);
        assertTrue(outZip.isFile() && outZip.length() > 0);
        try (ZipFile zf = new ZipFile(outZip)) {
            assertEquals(1, zf.size());
        }
    }

    @Test
    public void feature18_smartOcrEntitySplitExtractsPhoneEmailBankAndUrl() {
        ZaloWorkFinanceSuite.ExtractedEntities e = ZaloWorkFinanceSuite.extractOcrEntities(
            "Lien he: 0912345678 | Email: tu@kazelab.vn | STK: 190312345678 | https://kazexor.dev");
        assertEquals(1, e.phones.size());
        assertEquals("0912345678", e.phones.get(0));
        assertEquals("tu@kazelab.vn", e.emails.get(0));
        assertEquals("190312345678", e.bankAccounts.get(0));
        assertEquals("https://kazexor.dev", e.urls.get(0));
    }

    @Test
    public void feature19_contactMilestonesComputesNonNegativeCountdown() {
        long now = 1_765_780_000_000L;
        int days = ZaloWorkFinanceSuite.daysUntilMilestone(12, 25, now);
        assertTrue(days >= 0 && days <= 366);
        ZaloWorkFinanceSuite.saveMilestone(ctx, new ZaloWorkFinanceSuite.ContactMilestone("Anh Tú", "Sinh nhật", 12, 25));
    }

    @Test
    public void feature20_autoHideStaleOtpFlagsOldOtpAndOaOnly() {
        long now = 1_765_780_000_000L;
        long tenDaysAgo = now - 10L * 86_400_000L;
        long twoDaysAgo = now - 2L * 86_400_000L;
        assertTrue(ZaloProductivityFlowSuite.isStaleOtpOrPromoThread("Mã OTP của bạn là 482910", false, tenDaysAgo, now, 7));
        assertFalse(ZaloProductivityFlowSuite.isStaleOtpOrPromoThread("Mã OTP của bạn là 482910", false, twoDaysAgo, now, 7));
        assertTrue(ZaloProductivityFlowSuite.isStaleOtpOrPromoThread("Khuyến mãi cuối tuần", true, tenDaysAgo, now, 7));
        assertFalse(ZaloProductivityFlowSuite.isStaleOtpOrPromoThread("Tối nay đi ăn không?", false, tenDaysAgo, now, 7));
    }
}
