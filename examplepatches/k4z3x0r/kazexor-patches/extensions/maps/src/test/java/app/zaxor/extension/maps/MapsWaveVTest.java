// extensions/maps/src/test/java/app/zaxor/extension/maps/MapsWaveVTest.java
// Java / JUnit 4 / ON & OFF behavioral unit tests for all 5 Google Maps Wave V patches

package app.zaxor.extension.maps;

import android.os.PowerManager;

import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public final class MapsWaveVTest {

    @Test
    public void nightDashboardDimmer_onAndOffAndMasterPause() {
        int nightAlpha = MapsWaveVController.resolveNightHudAlpha(true, false, 22, 0);
        assertTrue("Expected night dim alpha > 60, got " + nightAlpha, nightAlpha > 60);
        assertEquals(0, MapsWaveVController.resolveNightHudAlpha(false, false, 22, 40));
        assertEquals(0, MapsWaveVController.resolveNightHudAlpha(true, true, 22, 40));
    }

    @Test
    public void navThermalGovernor_capsAtModerateAndRestoresWhenOffOrCool() {
        assertEquals(60f, MapsWaveVController.resolvePacedRefreshHz(true, false, PowerManager.THERMAL_STATUS_MODERATE, 120f), 0.01f);
        assertEquals(60f, MapsWaveVController.resolvePacedRefreshHz(true, false, PowerManager.THERMAL_STATUS_SEVERE, 120f), 0.01f);
        assertEquals(0f, MapsWaveVController.resolvePacedRefreshHz(true, false, PowerManager.THERMAL_STATUS_NONE, 120f), 0.01f);
        assertEquals(0f, MapsWaveVController.resolvePacedRefreshHz(false, false, PowerManager.THERMAL_STATUS_SEVERE, 120f), 0.01f);
        assertEquals(0f, MapsWaveVController.resolvePacedRefreshHz(true, true, PowerManager.THERMAL_STATUS_SEVERE, 120f), 0.01f);
    }

    @Test
    public void batterySaverGpsNotice_detectsPowerSaverAndLowBatteryAndClearsWhenOff() {
        assertFalse(MapsWaveVController.evaluateGpsAccuracyNotice(true, false, true, 70).isEmpty());
        assertFalse(MapsWaveVController.evaluateGpsAccuracyNotice(true, false, false, 12).isEmpty());
        assertEquals("", MapsWaveVController.evaluateGpsAccuracyNotice(true, false, false, 80));
        assertEquals("", MapsWaveVController.evaluateGpsAccuracyNotice(false, false, true, 10));
        assertEquals("", MapsWaveVController.evaluateGpsAccuracyNotice(true, true, true, 10));
    }

    @Test
    public void offlineTripNotesVault_sanitizesSerializesAndRespectsToggleAndPiiExclusion() {
        List<MapsWaveVController.TripStopNote> listOn = MapsWaveVController.addNoteToList(
                Collections.emptyList(), "Da Nang\u202E Stop\u0007", "EV Charger B2", 1700000000L, true, false);
        assertEquals(1, listOn.size());
        assertEquals("Da Nang Stop", listOn.get(0).routeTitle);
        String json = MapsWaveVController.serializeNotesJson(listOn);
        List<MapsWaveVController.TripStopNote> reparsed = MapsWaveVController.parseNotesJson(json);
        assertEquals(1, reparsed.size());
        assertEquals("EV Charger B2", reparsed.get(0).stopDetails);

        // OFF state ignores additions cleanly
        List<MapsWaveVController.TripStopNote> listOff = MapsWaveVController.addNoteToList(
                Collections.emptyList(), "Blocked Note", "Body", 1700000001L, false, false);
        assertTrue(listOff.isEmpty());

        // Vault key strictly excluded from JSON export/import PII boundary
        assertTrue(ZaxorMapsPrefs.isSensitiveKey(MapsWaveVController.KEY_TRIP_NOTES_JSON));
        Map<String, Object> parsed = ZaxorMapsPrefs.validateImportForTest(
                "{\"schema\":\"zaxor-maps-settings-v1\",\"zaxor\":{\"maps_night_dashboard_dimmer\":true,\"trip_notes_vault_json\":\"secret\"}}");
        assertNotNull(parsed);
        assertEquals(Boolean.TRUE, parsed.get("zaxor.maps_night_dashboard_dimmer"));
        assertFalse(parsed.containsKey("zaxor.trip_notes_vault_json"));
    }

    @Test
    public void highContrastTurnCards_wcagContrastAndManeuverMatchingOnOff() {
        assertTrue(MapsWaveVController.isTurnManeuverText("Turn left onto Le Loi in 200 m"));
        assertTrue(MapsWaveVController.isTurnManeuverText("Rẽ phải tại vòng xuyến"));
        assertFalse(MapsWaveVController.isTurnManeuverText("Settings"));
        double ratio = MapsWaveVController.computeContrastRatio(
                MapsWaveVController.TURN_HC_TEXT_ARGB, MapsWaveVController.TURN_HC_BG_ARGB);
        assertTrue("Expected WCAG AAA contrast >= 10:1, got " + ratio, ratio >= 10.0);

        assertEquals(MapsWaveVController.TURN_HC_TEXT_ARGB, MapsWaveVController.resolveHighContrastTurnTextColor(true, false));
        assertEquals(0, MapsWaveVController.resolveHighContrastTurnTextColor(false, false));
        assertEquals(0, MapsWaveVController.resolveHighContrastTurnTextColor(true, true));
    }
}
