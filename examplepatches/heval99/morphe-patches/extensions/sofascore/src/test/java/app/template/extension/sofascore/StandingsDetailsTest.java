package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.template.extension.hevalcontrols.SettingsOn;

import org.junit.After;
import org.junit.Test;

/** "Full standings details": only the full table changes, only in football, and only while the switch is on. */
public class StandingsDetailsTest {
    /** The names of the app's table modes. */
    private enum Mode { SHORT, FULL, FORM }

    @After
    public void settingsOff() {
        SettingsOn.reset();
    }

    @Test
    public void offKeepsTheAppsValues() {
        SettingsOn.start(null, null);
        for (boolean stock : new boolean[] {true, false}) {
            assertEquals(stock, StandingsDetails.showsDifference(stock, "football"));
            for (Mode mode : Mode.values()) assertEquals(stock, StandingsDetails.showsLogos(mode, stock));
        }
        for (float scale : new float[] {0.85f, 1f, 1.3f}) assertEquals(scale, StandingsDetails.cellScale(scale, Mode.FULL), 0f);
    }

    @Test
    public void theDifferenceIsAddedInFootballOnly() {
        SettingsOn.start(null, null, StandingsDetails.FEATURE);
        for (String sport : new String[] {"football", "futsal", "minifootball"}) assertTrue(sport, StandingsDetails.showsDifference(false, sport));
        for (String sport : new String[] {"volleyball", "ice-hockey", "american-football", null}) assertFalse(sport, StandingsDetails.showsDifference(false, sport));
        assertTrue(StandingsDetails.showsDifference(true, "handball"));
    }

    @Test
    public void logosAndNarrowCellsAreForTheFullTable() {
        SettingsOn.start(null, null, StandingsDetails.FEATURE);
        assertTrue(StandingsDetails.showsLogos(Mode.FULL, false));
        assertFalse(StandingsDetails.showsLogos(Mode.SHORT, false));
        assertFalse(StandingsDetails.showsLogos(Mode.FORM, false));
        assertFalse(StandingsDetails.showsLogos(null, false));
        assertTrue(StandingsDetails.showsLogos(Mode.FORM, true));
        assertTrue(StandingsDetails.cellScale(1f, Mode.FULL) > 1f);
        assertTrue(StandingsDetails.cellScale(0.85f, Mode.FULL) > 1f);
        assertEquals(1f, StandingsDetails.cellScale(1f, Mode.SHORT), 0f);
        assertEquals(1.3f, StandingsDetails.cellScale(1.3f, Mode.FULL), 0f);
    }
}
