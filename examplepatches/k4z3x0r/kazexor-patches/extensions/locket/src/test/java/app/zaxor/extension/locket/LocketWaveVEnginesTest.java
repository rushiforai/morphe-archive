package app.zaxor.extension.locket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class LocketWaveVEnginesTest {

    @Before
    public void setUp() {
        LocketWaveVEngines.clearHistory();
    }

    @Test
    public void seasonalHolidayCaptionsToggleCleanlyInOverlayJson() {
        String withHoliday = LocketCaptionPresets.buildOverlayItemsJson(
                false, false, "", false,
                false, false, false,
                true, true, true, true, true, true,
                true
        );
        assertTrue(withHoliday.contains("Holiday"));
        assertTrue(withHoliday.contains("caption:hol_christmas"));
        assertTrue(withHoliday.contains("caption:hol_tet"));

        String withoutHoliday = LocketCaptionPresets.buildOverlayItemsJson(
                false, false, "", false,
                false, false, false,
                true, true, true, true, true, true,
                false
        );
        assertFalse(withoutHoliday.contains("caption:hol_christmas"));
        assertFalse(withoutHoliday.contains("caption:hol_tet"));
    }

    @Test
    public void widgetBatteryThrottleRespectsPowerSaveLowBatteryManualAndToggleOff() {
        assertEquals(60, LocketWaveVEngines.resolveEffectiveWidgetIntervalMinutes(15, true, true, 80));
        assertEquals(60, LocketWaveVEngines.resolveEffectiveWidgetIntervalMinutes(10, true, false, 12));
        assertEquals(120, LocketWaveVEngines.resolveEffectiveWidgetIntervalMinutes(120, true, true, 10));
        assertEquals(15, LocketWaveVEngines.resolveEffectiveWidgetIntervalMinutes(15, true, false, 65));
        assertEquals(15, LocketWaveVEngines.resolveEffectiveWidgetIntervalMinutes(15, false, true, 5));
        assertEquals(0, LocketWaveVEngines.resolveEffectiveWidgetIntervalMinutes(0, true, true, 5));
    }

    @Test
    public void offlineCaptionAndMusicHistoryDeduplicatesAndRespectsToggle() {
        LocketWaveVEngines.recordCaption("Ignored when OFF", false);
        assertTrue(LocketWaveVEngines.getRecentCaptions().isEmpty());

        LocketWaveVEngines.recordCaption("Chiều hoàng hôn", true);
        LocketWaveVEngines.recordCaption("Cà phê sáng", true);
        LocketWaveVEngines.recordCaption("Chiều hoàng hôn", true);
        List<String> caps = LocketWaveVEngines.getRecentCaptions();
        assertEquals(2, caps.size());
        assertEquals("Chiều hoàng hôn", caps.get(0));
        assertEquals("Cà phê sáng", caps.get(1));

        LocketWaveVEngines.recordMusicTrack("Sơn Tùng M-TP", "Chúng Ta Của Tương Lai", true);
        assertEquals(1, LocketWaveVEngines.getRecentTracks().size());
        assertEquals("Chúng Ta Của Tương Lai — Sơn Tùng M-TP", LocketWaveVEngines.getRecentTracks().get(0));

        // Unified live hook recordCaptionAndMusicHistory respects ON/OFF
        LocketWaveVEngines.recordCaptionAndMusicHistory("Ignored", "Artist", "Song", false);
        assertEquals(2, LocketWaveVEngines.getRecentCaptions().size());
        assertEquals(1, LocketWaveVEngines.getRecentTracks().size());

        LocketWaveVEngines.recordCaptionAndMusicHistory("Đêm Sài Gòn", "Wren Evans", "Từng Quen", true);
        assertEquals("Đêm Sài Gòn", LocketWaveVEngines.getRecentCaptions().get(0));
        assertEquals("Từng Quen — Wren Evans", LocketWaveVEngines.getRecentTracks().get(0));

        assertEquals(0xEB090D16, LocketWaveVEngines.computeHudScrimArgb(true, true));
        assertEquals(0xD90B101B, LocketWaveVEngines.computeHudScrimArgb(true, false));
        assertEquals(0x66000000, LocketWaveVEngines.computeHudScrimArgb(false, true));
        assertEquals(0xFFFFFFFF, LocketWaveVEngines.computeHudTextArgb(true));
        assertEquals(0xE6F8FAFC, LocketWaveVEngines.computeHudTextArgb(false));

        assertTrue(LocketWaveVEngines.isCameraHudPillLabel("0.5x"));
        assertTrue(LocketWaveVEngines.isCameraHudPillLabel("3s"));
        assertTrue(LocketWaveVEngines.isCameraHudPillLabel("EV +1.0"));
        assertTrue(LocketWaveVEngines.isCameraHudPillLabel("HDR"));
        assertFalse(LocketWaveVEngines.isCameraHudPillLabel("Hello from Locket feed caption!"));
    }
}
