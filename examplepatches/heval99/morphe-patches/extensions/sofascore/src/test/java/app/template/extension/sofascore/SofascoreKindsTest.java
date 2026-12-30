package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import org.junit.Test;

import app.template.extension.hevalcontrols.CompetitionKinds;

/** Sofascore's own type fields, icons and the date feed's rows of ids. */
public class SofascoreKindsTest {
    @Test
    public void bothTypeFieldsAreRead() {
        assertEquals("leagues", SofascoreKinds.own("domestic-league", "CUP", true));
        assertEquals("cups", SofascoreKinds.own("domestic-cup", null, true));
        assertEquals("continental", SofascoreKinds.own("international-cup", "CUP", false));
        assertEquals("national", SofascoreKinds.own("national", null, false));
        assertEquals("cups", SofascoreKinds.own(null, "CUP", true));
        assertNull("a cup between countries can be clubs or national teams", SofascoreKinds.own(null, "CUP", false));
        assertNull("nearly everything is a LEAGUE", SofascoreKinds.own(null, "LEAGUE", true));
        assertEquals("friendlies", SofascoreKinds.own("international-cup", "FRIENDLY", false));
        assertNull(SofascoreKinds.own("something-new", null, true));
    }

    @Test
    public void sportsHaveTheAppsIcons() {
        assertEquals("app:ic_sport_menu_ice_hockey", SofascoreKinds.INSTANCE.groupIcon("ice-hockey"));
        assertEquals("app:ic_futsal_24", SofascoreKinds.INSTANCE.groupIcon("futsal"));
        assertNull(SofascoreKinds.INSTANCE.groupIcon("football/women"));
    }

    @Test
    public void aRowOfIdsGoesWithItsKinds() {
        HashSet<String> women = new HashSet<>(Collections.singletonList("@football/women"));
        assertFalse("unknown stays", CompetitionFilter.allHidden(Collections.singletonList(987654), women));
        CompetitionFilter.GROUPS.learn("987654", "football", new CompetitionKinds.Kind("women", true));
        CompetitionFilter.GROUPS.learn("987655", "football", new CompetitionKinds.Kind("leagues", true));
        assertTrue(CompetitionFilter.allHidden(Collections.singletonList(987654), women));
        assertFalse(CompetitionFilter.allHidden(Arrays.asList(987654, 987655), women));
    }
}
