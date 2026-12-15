/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketApexCreativeSuiteTest.java
// Java / JUnit 4 / Unit tests for LocketApexCreativeSuite (Color Pop HSL, 4 Skin Tones,
// 7 VIP Polaroid Frames, Safe Cache Pruner, Friend EXIF Organizer, Widget Night Battery Guard,
// and real Android 2.4.1 Remote Config flags).

package app.zaxor.extension.locket;

import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class LocketApexCreativeSuiteTest {

    @Test
    public void colorPopSelective_keepsTargetHueAndDesaturatesOtherHues() {
        int pureRed = 0xFFFF0000;   // hue 0
        int pureBlue = 0xFF0000FF;  // hue 240
        // Keep red (0 deg, +/-25 deg): red stays red, blue turns grayscale
        assertEquals(pureRed, LocketApexCreativeSuite.applyColorPopPixel(pureRed, 0f, 25f, 1.0f));
        int grayBlue = LocketApexCreativeSuite.applyColorPopPixel(pureBlue, 0f, 25f, 1.0f);
        assertNotEquals(pureBlue, grayBlue);
        int r = (grayBlue >>> 16) & 0xFF;
        int g = (grayBlue >>> 8) & 0xFF;
        int b = grayBlue & 0xFF;
        assertEquals(r, g);
        assertEquals(g, b);
    }

    @Test
    public void skinTonePresets_blendSmoothlyFromIdentity() {
        float[] zero = LocketApexCreativeSuite.buildSkinToneMatrix(LocketApexCreativeSuite.TONE_K_BEAUTY, 0f);
        assertEquals(1.0f, zero[0], 0.001f);
        assertEquals(0.0f, zero[4], 0.001f);

        float[] fullKb = LocketApexCreativeSuite.buildSkinToneMatrix(LocketApexCreativeSuite.TONE_K_BEAUTY, 1f);
        assertTrue(fullKb[0] > 1.0f);
        assertTrue(fullKb[4] > 0f);

        float[] fullHk = LocketApexCreativeSuite.buildSkinToneMatrix(LocketApexCreativeSuite.TONE_HONG_KONG_1997, 1f);
        assertTrue(fullHk[6] > 1.0f);
    }

    @Test
    public void vipFrames_resolveAllSevenBadgesAndAccentColors() {
        assertEquals("🌸 20-10", LocketApexCreativeSuite.resolveVipFrameBadgeText(LocketApexCreativeSuite.FRAME_20_10));
        assertEquals("👑 VIP GOLD", LocketApexCreativeSuite.resolveVipFrameBadgeText(LocketApexCreativeSuite.FRAME_ROYAL_GOLD));
        assertEquals("🎃 HALLOWEEN", LocketApexCreativeSuite.resolveVipFrameBadgeText(LocketApexCreativeSuite.FRAME_HALLOWEEN));
        assertEquals("🎄 NOEL", LocketApexCreativeSuite.resolveVipFrameBadgeText(LocketApexCreativeSuite.FRAME_CHRISTMAS));
        assertEquals("💖 VALENTINE", LocketApexCreativeSuite.resolveVipFrameBadgeText(LocketApexCreativeSuite.FRAME_VALENTINE));
        assertEquals("⚡ CYBERPUNK", LocketApexCreativeSuite.resolveVipFrameBadgeText(LocketApexCreativeSuite.FRAME_CYBERPUNK));
        assertEquals("🥮 TRUNG THU", LocketApexCreativeSuite.resolveVipFrameBadgeText(LocketApexCreativeSuite.FRAME_MIDAUTUMN));
        assertEquals(0xFFFFD700, LocketApexCreativeSuite.resolveVipFrameAccentColor(LocketApexCreativeSuite.FRAME_ROYAL_GOLD));
    }

    @Test
    public void friendSubdirAndExifComment_sanitizePathsCleanly() {
        assertEquals("Locket/Anh Tú", LocketApexCreativeSuite.resolveFriendArchiveSubdir("Anh Tú"));
        assertEquals("Locket/a_b_c", LocketApexCreativeSuite.resolveFriendArchiveSubdir("a/b:c"));
        String exif = LocketApexCreativeSuite.buildExifUserComment("Tú", "Cà phê tối", 1765730000000L);
        assertTrue(exif.startsWith("From: Tú | Cà phê tối | "));
    }

    @Test
    public void widgetNightBatteryGuard_activatesAtNightOrLowBatteryOnly() {
        assertFalse(LocketApexCreativeSuite.isWidgetNightSleepActive(3, 80, false));
        assertTrue(LocketApexCreativeSuite.isWidgetNightSleepActive(2, 80, true));
        assertTrue(LocketApexCreativeSuite.isWidgetNightSleepActive(14, 10, true));
        assertFalse(LocketApexCreativeSuite.isWidgetNightSleepActive(14, 65, true));
    }

    @Test
    public void safeCachePruner_deletesOldTempFilesAndPreservesVaults() throws Exception {
        File tmp = new File(System.getProperty("java.io.tmpdir"), "locket_cache_test_" + System.nanoTime());
        assertTrue(tmp.mkdirs());
        try {
            File oldImg = new File(tmp, "old_thumb.jpg");
            File vaultFile = new File(tmp, "secret_vault.dat");
            try (FileOutputStream fos = new FileOutputStream(oldImg)) { fos.write(new byte[128]); }
            try (FileOutputStream fos = new FileOutputStream(vaultFile)) { fos.write(new byte[128]); }
            long oldTime = System.currentTimeMillis() - (20L * 86_400_000L);
            assertTrue(oldImg.setLastModified(oldTime));
            assertTrue(vaultFile.setLastModified(oldTime));

            long freed = LocketApexCreativeSuite.pruneDirectoryRecursive(tmp, System.currentTimeMillis() - (7L * 86_400_000L), 0);
            assertEquals(128L, freed);
            assertFalse(oldImg.exists());
            assertTrue(vaultFile.exists());
        } finally {
            for (File f : tmp.listFiles()) { f.delete(); }
            tmp.delete();
        }
    }

    @Test
    public void realAndroid241ExtraKeys_resolveWhenActive() {
        LocketNative223ConfigBridge.FeatureGate allOn = f -> true;
        assertEquals("0.0", LocketNative223ConfigBridge.resolveOverrideWithGate("sentry_sample_rate", "1.0", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("streak_visualization", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("color_palette", "false", allOn));
        assertTrue(LocketNative223ConfigBridge.resolveOverrideWithGate("streak_config", "{}", allOn).contains("\"enable_streak_record\":true"));
        assertTrue(LocketNative223ConfigBridge.resolveOverrideWithGate("streak_config", "{}", allOn).contains("\"minimum_display_count\":0"));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("rewind_2026_predictions", "false", allOn));
        assertEquals("99", LocketNative223ConfigBridge.resolveOverrideWithGate("groups_user_limit", "20", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("android_notification_preferences", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("android_locket_views_enabled", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("android_view_count_enabled", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("android_video_gallery_upload_enabled", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("android_private_posting_enabled", "false", allOn));
        assertEquals("true", LocketNative223ConfigBridge.resolveOverrideWithGate("custom_widget_frame_upload_enabled", "false", allOn));
        assertEquals("🖼️ CUSTOM FRAME", LocketApexCreativeSuite.resolveVipFrameBadgeText(LocketApexCreativeSuite.FRAME_CUSTOM_UPLOAD));
        // Native 2.4.1 adaptive long-video bitrate keeps 15s-60s clips under Firebase Storage's 6 MiB rule.
        assertEquals(4_000_000, LocketVideoHelper.resolveNativeLongVideoBitrate(8_000L));
        int br16 = LocketVideoHelper.resolveNativeLongVideoBitrate(16_000L);
        int br60 = LocketVideoHelper.resolveNativeLongVideoBitrate(60_000L);
        assertTrue("16s bitrate should stay < 2.8 Mbps so file < 6 MiB, got " + br16, br16 >= 1_500_000 && br16 <= 2_700_000);
        assertTrue("60s bitrate should stay < 750 kbps so file < 6 MiB, got " + br60, br60 >= 480_000 && br60 <= 750_000);
        // Native 2.4.1 Apple Music / Live Music payload bridge returns null safely when feature is off.
        assertEquals(null, LocketLiveMusicReader.resolveNative241TrackPayload());
    }
}
