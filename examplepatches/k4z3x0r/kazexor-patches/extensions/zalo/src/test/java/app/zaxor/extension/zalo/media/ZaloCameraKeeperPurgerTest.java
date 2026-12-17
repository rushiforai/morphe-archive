/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

@RunWith(RobolectricTestRunner.class)
public class ZaloCameraKeeperPurgerTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    // -------------------------------------------------------------------------
    // CameraQualityEngine
    // -------------------------------------------------------------------------

    @Test
    public void resolvesJpegQualityPerMode() {
        assertEquals(80, CameraQualityEngine.resolveJpegQuality(CameraQualityEngine.MODE_OFF, 80));
        assertEquals(95, CameraQualityEngine.resolveJpegQuality(CameraQualityEngine.MODE_HIGH, 80));
        assertEquals(98, CameraQualityEngine.resolveJpegQuality(CameraQualityEngine.MODE_HIGH, 98));
        assertEquals(100, CameraQualityEngine.resolveJpegQuality(CameraQualityEngine.MODE_PRO, 75));
        assertEquals(82, CameraQualityEngine.resolveJpegQuality(99, 82));
    }

    @Test
    public void upgradesPhotoQualityJsonConfigCleanly() throws Exception {
        String stock = "{\"chat\":{\"chat_normal_jpeg_quality\":0.75,\"chat_hd_jpeg_quality\":0.85,"
            + "\"photo_hd_from_camera\":0,\"extra_flag\":42},\"feed\":{\"normal_jpeg_quality\":0.7},"
            + "\"story\":{\"hd_jpeg_quality\":0.8},\"jpegQuality\":80}";

        assertEquals(stock, CameraQualityEngine.upgradeQualityConfigJson(stock, CameraQualityEngine.MODE_OFF));

        String highJson = CameraQualityEngine.upgradeQualityConfigJson(stock, CameraQualityEngine.MODE_HIGH);
        JSONObject high = new JSONObject(highJson);
        assertEquals(0.95, high.getJSONObject("chat").getDouble("chat_normal_jpeg_quality"), 0.001);
        assertEquals(0.95, high.getJSONObject("chat").getDouble("chat_hd_jpeg_quality"), 0.001);
        assertEquals(1, high.getJSONObject("chat").getInt("photo_hd_from_camera"));
        assertEquals(42, high.getJSONObject("chat").getInt("extra_flag"));
        assertEquals(0.95, high.getJSONObject("feed").getDouble("normal_jpeg_quality"), 0.001);
        assertEquals(0.95, high.getJSONObject("story").getDouble("hd_jpeg_quality"), 0.001);
        assertEquals(95, high.getInt("jpegQuality"));

        String proJson = CameraQualityEngine.upgradeQualityConfigJson(stock, CameraQualityEngine.MODE_PRO);
        JSONObject pro = new JSONObject(proJson);
        assertEquals(1.0, pro.getJSONObject("chat").getDouble("chat_hd_jpeg_quality"), 0.001);
        assertEquals(100, pro.getInt("jpegQuality"));
    }

    // -------------------------------------------------------------------------
    // ChatFileKeeper
    // -------------------------------------------------------------------------

    @Test
    public void filtersEligibleFileNamesProperly() {
        assertTrue(ChatFileKeeper.isEligibleFileName("HopDong_2026.pdf", true));
        assertTrue(ChatFileKeeper.isEligibleFileName("BaoGia.XLSX", true));
        assertTrue(ChatFileKeeper.isEligibleFileName("backup.zip", true));
        assertFalse(ChatFileKeeper.isEligibleFileName("thumb_123.jpg", true));
        assertTrue(ChatFileKeeper.isEligibleFileName("thumb_123.jpg", false));
        assertFalse(ChatFileKeeper.isEligibleFileName("zalo.db", false));
        assertFalse(ChatFileKeeper.isEligibleFileName("partial.tmp", false));
    }

    @Test
    public void vaultChecksWholePathComponents() throws Exception {
        File vault = tmp.newFolder("ZaloFileKeeper");
        File sibling = tmp.newFolder("ZaloFileKeeperExtra");
        File src = new File(sibling, "report.pdf");
        byte[] data = "test document".getBytes(StandardCharsets.UTF_8);
        writeBytes(src, data);
        File archived = ChatFileKeeper.archiveFile(src, vault, 50, true);
        assertNotNull(archived);
        assertEquals(vault.getCanonicalFile(), archived.getCanonicalFile().getParentFile());
        org.junit.Assert.assertArrayEquals(data, java.nio.file.Files.readAllBytes(archived.toPath()));
        assertTrue(src.isFile());
        assertEquals(archived, ChatFileKeeper.archiveFile(archived, vault, 50, true));
        assertEquals(1, ChatFileKeeper.listArchivedFiles(vault).size());
    }

    @Test
    public void archivesAndDeduplicatesChatDocuments() throws Exception {
        File vaultDir = tmp.newFolder("ZaloFileKeeper");
        File src1 = tmp.newFile("invoice_2026.pdf");
        writeBytes(src1, "PDF-DATA-1234567890".getBytes(StandardCharsets.UTF_8));

        File archived1 = ChatFileKeeper.archiveFile(src1, vaultDir, 50, true);
        assertNotNull(archived1);
        assertTrue(archived1.isFile());
        assertEquals("invoice_2026.pdf", ChatFileKeeper.stripVaultPrefix(archived1.getName()));

        // Archiving an identical file again must deduplicate to the same vault file.
        File srcDup = tmp.newFile("invoice_copy.pdf");
        writeBytes(srcDup, "PDF-DATA-1234567890".getBytes(StandardCharsets.UTF_8));
        File archived2 = ChatFileKeeper.archiveFile(srcDup, vaultDir, 50, true);
        assertEquals(archived1.getAbsolutePath(), archived2.getAbsolutePath());
        assertEquals(1, ChatFileKeeper.listArchivedFiles(vaultDir).size());

        // Non-document skipped when docsOnly=true
        File jpg = tmp.newFile("photo.jpg");
        writeBytes(jpg, "JPG-BYTES".getBytes(StandardCharsets.UTF_8));
        assertNull(ChatFileKeeper.archiveFile(jpg, vaultDir, 50, true));
    }

    // -------------------------------------------------------------------------
    // ChatMediaPurger
    // -------------------------------------------------------------------------

    @Test
    public void plansAndExecutesScopedPerChatPurgeSafely() throws Exception {
        File cacheRoot = tmp.newFolder("cache");
        File chatDir = new File(cacheRoot, "chat_998877");
        assertTrue(chatDir.mkdirs());
        File otherDir = new File(cacheRoot, "chat_112233");
        assertTrue(otherDir.mkdirs());
        File keeperDir = new File(chatDir, "ZaloFileKeeper");
        assertTrue(keeperDir.mkdirs());

        File photo = new File(chatDir, "img_01.jpg");
        File pdf = new File(chatDir, "report.pdf");
        File db = new File(chatDir, "messages.db");
        File keptDoc = new File(keeperDir, "important.pdf");
        File otherPhoto = new File(otherDir, "other.jpg");

        writeBytes(photo, "1234567890".getBytes(StandardCharsets.UTF_8));
        writeBytes(pdf, "123456789012345".getBytes(StandardCharsets.UTF_8));
        writeBytes(db, "SQLITE".getBytes(StandardCharsets.UTF_8));
        writeBytes(keptDoc, "KEEPME".getBytes(StandardCharsets.UTF_8));
        writeBytes(otherPhoto, "OTHER".getBytes(StandardCharsets.UTF_8));

        long now = System.currentTimeMillis();
        ChatMediaPurger.PurgePlan mediaPlan = ChatMediaPurger.planPurge(
            Collections.singletonList(cacheRoot), "998877", ChatMediaPurger.SCOPE_PHOTOS_VIDEOS, now);
        assertEquals(1, mediaPlan.targets.size());
        assertEquals(10L, mediaPlan.totalBytes);

        long freed = ChatMediaPurger.executePurge(mediaPlan);
        assertEquals(10L, freed);
        assertFalse(photo.exists());
        assertTrue(pdf.exists());
        assertTrue(db.exists());
        assertTrue(keptDoc.exists());
        assertTrue(otherPhoto.exists());

        // Purge all remaining media for 998877 must still protect .db and ZaloFileKeeper.
        ChatMediaPurger.PurgePlan allPlan = ChatMediaPurger.planPurge(
            Collections.singletonList(cacheRoot), "998877", ChatMediaPurger.SCOPE_ALL_MEDIA, now);
        assertEquals(1, allPlan.targets.size());
        assertEquals(15L, ChatMediaPurger.executePurge(allPlan));
        assertFalse(pdf.exists());
        assertTrue(db.exists());
        assertTrue(keptDoc.exists());
        assertTrue(otherPhoto.exists());
    }

    @Test
    public void resolvesPerChatStealthOverridesAccurately() {
        assertTrue(app.zaxor.extension.zalo.chat.PerChatStealthRules.resolveEffectiveStealth(
            app.zaxor.extension.zalo.chat.PerChatStealthRules.MODE_DEFAULT, true));
        assertFalse(app.zaxor.extension.zalo.chat.PerChatStealthRules.resolveEffectiveStealth(
            app.zaxor.extension.zalo.chat.PerChatStealthRules.MODE_DEFAULT, false));
        assertTrue(app.zaxor.extension.zalo.chat.PerChatStealthRules.resolveEffectiveStealth(
            app.zaxor.extension.zalo.chat.PerChatStealthRules.MODE_ALWAYS_STEALTH, false));
        assertFalse(app.zaxor.extension.zalo.chat.PerChatStealthRules.resolveEffectiveStealth(
            app.zaxor.extension.zalo.chat.PerChatStealthRules.MODE_ALWAYS_VISIBLE, true));
    }

    @Test
    public void enforcesFifoVaultQuotaAndFastFingerprint() throws Exception {
        File vaultDir = tmp.newFolder("QuotaVault");
        File f1 = new File(vaultDir, "20261201_aaaaaaaa_old.pdf");
        File f2 = new File(vaultDir, "20261202_bbbbbbbb_mid.pdf");
        File f3 = new File(vaultDir, "20261203_cccccccc_new.pdf");
        writeBytes(f1, new byte[100]);
        writeBytes(f2, new byte[100]);
        writeBytes(f3, new byte[100]);
        assertTrue(f1.setLastModified(1000L));
        assertTrue(f2.setLastModified(2000L));
        assertTrue(f3.setLastModified(3000L));

        int evicted = ChatFileKeeper.enforceVaultQuota(vaultDir, 220L);
        assertEquals(1, evicted);
        assertFalse(f1.exists());
        assertTrue(f2.exists());
        assertTrue(f3.exists());

        String fp = ChatFileKeeper.computeFastFingerprint(f3);
        assertNotNull(fp);
        assertEquals(64, fp.length());
    }

    @Test
    public void appliesDualIos27AndAndroid18M3DesignPresets() {
        app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig ios =
            app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig.defaults();
        ios.applyPreset(app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig.PRESET_IOS27_RC);
        assertEquals(24, ios.refractDp);
        assertEquals(100, ios.dispersion);

        app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig m3 =
            app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig.defaults();
        m3.applyPreset(app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig.PRESET_ANDROID18_M3);
        assertEquals(0, m3.refractDp);
        assertEquals(0, m3.dispersion);
        assertEquals(78, m3.tintLight);
        assertEquals(72, m3.tintDark);
    }

    private static void writeBytes(File f, byte[] data) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(data);
        }
    }
}
