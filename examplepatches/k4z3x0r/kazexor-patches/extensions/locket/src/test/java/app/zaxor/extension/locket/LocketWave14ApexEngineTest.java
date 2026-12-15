/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocketWave14ApexEngineTest {

    @Test
    public void galleryCompressionBitrate_scalesUnderServerBudgetAndRespectsThermalGuard() {
        assertEquals(4_000_000, LocketWave14ApexEngine.computeGalleryCompressionBitrateBps(8_000L, false));
        int normal60 = LocketWave14ApexEngine.computeGalleryCompressionBitrateBps(60_000L, false);
        int thermal60 = LocketWave14ApexEngine.computeGalleryCompressionBitrateBps(60_000L, true);
        assertTrue(normal60 >= 550_000 && normal60 <= 700_000);
        assertTrue(thermal60 < normal60 && thermal60 >= 480_000);
    }

    @Test
    public void kelvinWhiteBalance_shiftsWarmAndCoolChannels() {
        float[] neutral = LocketWave14ApexEngine.buildKelvinWhiteBalanceMatrix(5500);
        assertEquals(1.0f, neutral[0], 0.001f);
        assertEquals(1.0f, neutral[12], 0.001f);

        float[] warm = LocketWave14ApexEngine.buildKelvinWhiteBalanceMatrix(3000);
        assertTrue(warm[0] > 1.0f);
        assertTrue(warm[12] < 1.0f);

        float[] cool = LocketWave14ApexEngine.buildKelvinWhiteBalanceMatrix(8000);
        assertTrue(cool[0] < 1.0f);
        assertTrue(cool[12] > 1.0f);
    }

    @Test
    public void quietHoursDnd_handlesOvernightAndDaytimeWindows() {
        assertFalse(LocketWave14ApexEngine.isQuietHoursActive(2, 23, 7, false));
        assertTrue(LocketWave14ApexEngine.isQuietHoursActive(23, 23, 7, true));
        assertTrue(LocketWave14ApexEngine.isQuietHoursActive(3, 23, 7, true));
        assertFalse(LocketWave14ApexEngine.isQuietHoursActive(12, 23, 7, true));
        assertTrue(LocketWave14ApexEngine.isQuietHoursActive(14, 13, 15, true));
    }

    @Test
    public void utilities_formatArchiveHudBirthdayAndCornerRadius() {
        assertEquals("LocketAurora_2026-12_Archive.zip", LocketWave14ApexEngine.buildMonthlyArchiveFileName(2026, 12));
        assertEquals(0, LocketWave14ApexEngine.computeDaysUntilBirthday(100, 100, false));
        assertEquals(10, LocketWave14ApexEngine.computeDaysUntilBirthday(100, 110, false));
        assertEquals(355, LocketWave14ApexEngine.computeDaysUntilBirthday(110, 100, false));
        assertEquals(8, LocketWave14ApexEngine.clampWidgetCornerRadiusDp(2));
        assertEquals(40, LocketWave14ApexEngine.clampWidgetCornerRadiusDp(99));
        assertTrue(LocketWave14ApexEngine.formatWidgetMiniHud(1765760000000L, 26, "🌙").contains("26°C 🌙"));
        assertFalse(LocketWave14ApexEngine.getDailyPhotoPrompt(12, true).isEmpty());
        assertFalse(LocketWave14ApexEngine.getDailyPhotoPrompt(12, false).isEmpty());
    }

    @Test
    public void bilingualCaptionTranslatorHandlesCommonViAndEnPhrases() {
        assertTrue(LocketWave14ApexEngine.translateCaptionQuick("Good morning everyone").contains("Chào buổi sáng"));
        assertTrue(LocketWave14ApexEngine.translateCaptionQuick("Đi cà phê thôi").contains("Coffee"));
        assertEquals("", LocketWave14ApexEngine.translateCaptionQuick("   "));
    }

    @Test
    public void wave14GuardsReturnFalseSafelyWhenUnapplied() {
        assertFalse(LocketWave14ApexEngine.hasAnyWave14PhotoEffect());
        assertFalse(LocketWave14ApexEngine.hasAnyWave14ViewfinderOverlay());
        assertFalse(LocketWave14ApexEngine.hasAnyWave14WidgetStyling());
        assertFalse(LocketWave14ApexEngine.isQuietHoursDndActiveNow(null));
        assertFalse(LocketWave14ApexEngine.isThermalVideoThrottleActive(null));
        assertFalse(LocketWave14ApexEngine.isOnMeteredCellularForHdGuard(null));
    }
}
