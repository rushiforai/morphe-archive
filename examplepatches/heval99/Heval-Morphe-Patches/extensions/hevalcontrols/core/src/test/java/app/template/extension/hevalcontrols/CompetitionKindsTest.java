package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import org.junit.Test;

/** The kinds of the "Hide competitions" lists: from the app's own fields, else from region and name. */
public class CompetitionKindsTest {
    private static String domestic(String name) {
        return CompetitionKinds.kind(null, null, null, true, "england", name).kind;
    }

    private static String between(String region, String name) {
        return CompetitionKinds.kind(null, null, null, false, region, name).kind;
    }

    @Test
    public void theAppsOwnFieldsWin() {
        assertEquals("leagues", CompetitionKinds.kind(false, "leagues", null, true, "england", "Some Cup").kind);
        assertEquals("continental", CompetitionKinds.kind(false, "continental", null, false, "europe", "World Cup of clubs").kind);
        assertEquals("national", CompetitionKinds.kind(null, null, true, false, "europe", "Baltic games").kind);
        assertEquals("continental", CompetitionKinds.kind(null, null, false, false, "europe", "Baltic Nations").kind);
    }

    @Test
    public void womenYouthAndFriendliesComeFirst() {
        assertEquals("women", CompetitionKinds.kind(true, "leagues", null, true, "england", "Super League").kind);
        assertEquals("women", domestic("Women's Super League"));
        assertEquals("women", between("europe", "UEFA Women's Champions League"));
        // The field says men, whatever the name says.
        assertEquals("leagues", CompetitionKinds.kind(false, "leagues", null, true, "usa", "Ladies Mile League").kind);
        assertEquals("youth", domestic("U18 Premier League"));
        assertEquals("youth", between("europe", "UEFA Youth League"));
        assertEquals("youth", between("international-youth", "Toulon"));
        assertEquals("friendlies", between("world", "Club Friendly Games"));
        assertEquals("friendlies", CompetitionKinds.kind(null, "friendlies", null, false, "world", "Summer Series").kind);
        assertEquals("reserves", domestic("Premier League 2"));
        assertEquals("reserves", CompetitionKinds.kind(null, null, null, true, "england-amateur", "Isthmian League").kind);
    }

    @Test
    public void namesAndRegionsDecideWithoutAField() {
        assertEquals("leagues", domestic("Premier League"));
        for (String cup : new String[] {"FA Cup", "DFB-Pokal", "Copa del Rey", "Coppa Italia", "Coupe de France", "Ta\u00e7a de Portugal", "Supercopa"}) {
            assertEquals(cup, "cups", domestic(cup));
        }
        // "Copacabana" is not a "copa".
        assertEquals("leagues", domestic("Copacabana League"));
        for (String clubs : new String[] {"UEFA Champions League", "UEFA Europa League", "FIFA Club World Cup", "CONMEBOL Libertadores"}) {
            assertEquals(clubs, "continental", between("europe", clubs));
        }
        for (String countries : new String[] {"FIFA World Cup", "UEFA Nations League", "EURO", "European Championship, Qualification",
                "Africa Cup of Nations", "Copa Am\u00e9rica", "AFC Asian Cup"}) {
            assertEquals(countries, "national", between("world", countries));
        }
    }

    @Test
    public void lowerLeaguesGoByName() {
        for (String lower : new String[] {"2. Bundesliga", "Serie B", "Ligue 2", "Segunda Divisi\u00f3n", "LaLiga 2", "Regionalliga Nord", "League One",
                "Championship", "National League", "2nd Division", "Liga 2"}) assertEquals(lower, "lower", domestic(lower));
        for (String top : new String[] {"Premier League", "Bundesliga", "Serie A", "Ligue 1", "LaLiga", "Superliga", "Eredivisie", "Liga MX", "Allsvenskan"}) {
            assertEquals(top, "leagues", domestic(top));
        }
        // The same name is the second league in one country and the first in another.
        assertEquals("lower", CompetitionKinds.kind(null, null, null, true, "denmark", "1st Division").kind);
        assertEquals("leagues", CompetitionKinds.kind(null, null, null, true, "cyprus", "1st Division").kind);
        assertEquals("leagues", CompetitionKinds.kind(null, null, null, true, "thailand", "Thai League 1").kind);
        assertEquals("leagues", CompetitionKinds.kind(null, null, null, true, "south korea", "K League 1").kind);
        assertEquals("lower", CompetitionKinds.kind(null, null, null, true, "south korea", "K League 2").kind);
        assertEquals("leagues", CompetitionKinds.kind(null, null, null, true, "switzerland", "National League").kind);
        assertEquals("leagues", domestic("County Championship"));
        assertTrue(CompetitionKinds.isLowerLeague("ENGLAND", "Sky Bet Championship"));
        assertTrue(CompetitionKinds.isLowerLeague("northern-ireland", "NIFL Championship"));
        assertTrue(CompetitionKinds.isLowerLeague(null, "Serie B"));
        assertFalse(CompetitionKinds.isLowerLeague("ENGLAND", "Premier League"));
        assertFalse(CompetitionKinds.isLowerLeague("Europe", "League Two"));
        java.util.Locale before = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(new java.util.Locale("da", "DK"));
            assertTrue(CompetitionKinds.isLowerLeague("DANMARK", "1. division"));
            assertFalse(CompetitionKinds.isLowerLeague("CYPERN", "1. division"));
        } finally {
            java.util.Locale.setDefault(before);
        }
        // The app says league, the name says which.
        assertEquals("lower", CompetitionKinds.kind(false, "leagues", null, true, "england", "Championship").kind);
        assertEquals("cups", CompetitionKinds.kind(false, "cups", null, true, "england", "National League Cup").kind);
        assertEquals("cups", domestic("National League Cup"));
        assertEquals("women", domestic("Women's Championship"));
    }

    @Test
    public void aStageOrATopLeagueIsNoLowerLeague() {
        assertFalse(CompetitionKinds.isLowerLeague("argentina", "Liga Profesional - Segunda ronda"));
        assertFalse(CompetitionKinds.isLowerLeague("uruguay", "Primera Divisi\u00f3n - Segunda fase"));
        assertFalse(CompetitionKinds.isLowerLeague("belgium", "Eerste Divisie A"));
        assertTrue(CompetitionKinds.isLowerLeague("netherlands", "Eerste Divisie"));
        assertTrue(CompetitionKinds.isLowerLeague("nederland", "Eerste Divisie"));
        assertTrue(CompetitionKinds.isLowerLeague("spain", "Primera RFEF - Group 1"));
        assertTrue(CompetitionKinds.isLowerLeague("Iran", "Azadegan League"));
        assertTrue(CompetitionKinds.isLowerLeague("spain", "Segunda RFEF - Group 1"));
        assertEquals(CompetitionKinds.LEAGUES, CompetitionKinds.kind(null, null, null, true, "belgium", "Jupiler Pro League - Play-offs").kind);
    }

    @Test
    public void regionsAreKnownBySlugAndByName() {
        for (String region : new String[] {"world", "north-and-central-america", "WORLD", "SOUTH AMERICA", "NORTH & CENTRAL AMERICA",
                "AUSTRALIA & OCEANIA", "WELT", "S\u00dcDAMERIKA", "AM\u00c9RIQUE DU SUD", "\u015aWIAT", "V\u00c4RLDEN"}) {
            assertTrue(region, CompetitionKinds.isRegion(region));
        }
        for (String country : new String[] {"SOUTH AFRICA", "AMERICAN SAMOA", "ENGLAND", "CENTRAL AFRICAN REPUBLIC", "ATP - SINGLES"}) {
            assertFalse(country, CompetitionKinds.isRegion(country));
        }
    }

    @Test
    public void toursAndGamesKeepTheirCategory() {
        assertEquals("~atp", between("atp", "Paris"));
        assertEquals("~atp - singles", between("ATP - SINGLES", "Paris"));
        // WTA is a tour of its own in the picker, not "Women".
        assertEquals("~wta", CompetitionKinds.kind(true, null, null, false, "wta", "Paris").kind);
        assertEquals("ATP", CompetitionKinds.PLAIN.groupLabel("tennis/~atp"));
        assertEquals("ATP - singles", CompetitionKinds.PLAIN.groupLabel("tennis/~atp - singles"));
        assertEquals("ITF women", CompetitionKinds.PLAIN.groupLabel("tennis/~itf-women"));
        assertEquals("Davis cup", CompetitionKinds.PLAIN.groupLabel("tennis/~davis-cup"));
        assertEquals("All of ATP", CompetitionKinds.PLAIN.wholeGroupLabel("tennis/~atp"));
    }

    @Test
    public void aLaterListOnlyImprovesTheKind() {
        CompetitionKinds.Kind guessedLeague = new CompetitionKinds.Kind("leagues", false), cup = new CompetitionKinds.Kind("cups", true),
                women = new CompetitionKinds.Kind("women", false);
        assertTrue(CompetitionKinds.better(null, guessedLeague));
        assertTrue(CompetitionKinds.better("leagues", cup));
        assertFalse(CompetitionKinds.better("cups", guessedLeague));
        assertTrue(CompetitionKinds.better("cups", women));
        assertFalse("an answer without the gender must not turn it back", CompetitionKinds.better("women", cup));
    }

    @Test
    public void namesAndOrderOfTheGroups() {
        CompetitionKinds names = CompetitionKinds.PLAIN;
        assertEquals("Football", names.groupLabel("football"));
        assertEquals("Ice hockey", names.groupLabel("ice-hockey"));
        assertEquals("MMA", names.groupLabel("mma"));
        assertEquals("Women", names.groupLabel("football/women"));
        assertEquals("All women's competitions", names.wholeGroupLabel("football/women"));
        assertNull("a sport has its own switch", names.wholeGroupLabel("football"));
        assertTrue(names.groupOrder("football") < names.groupOrder("tennis"));
        assertTrue(names.groupOrder("football/leagues") < names.groupOrder("football/women"));
        assertTrue(names.groupOrder("tennis/women") < names.groupOrder("tennis/~atp"));
        // An app with one sport has only the kinds.
        assertEquals("Women", names.groupLabel("women"));
        assertEquals("All women's competitions", names.wholeGroupLabel("women"));
        assertTrue(names.groupOrder("leagues") < names.groupOrder("women"));
    }

    @Test
    public void groupsRememberWhatTheListsSaid() {
        CompetitionGroups groups = new CompetitionGroups("no.such.list");
        assertNull(groups.of("17"));
        assertEquals("football/leagues", groups.learn("17", "football", new CompetitionKinds.Kind("leagues", false)));
        assertEquals("football/women", groups.learn("17", "football", new CompetitionKinds.Kind("women", true)));
        assertEquals("football/women", groups.learn("17", "football", new CompetitionKinds.Kind("cups", true)));
        assertEquals("women", groups.learn("9227", null, new CompetitionKinds.Kind("women", true)));

        assertFalse(groups.anyPicked(Collections.<String>emptySet()));
        assertFalse(groups.anyPicked(new HashSet<>(Collections.singletonList("17"))));
        HashSet<String> picks = new HashSet<>(Arrays.asList("8", "@football/women"));
        assertTrue(groups.isPicked(picks, "17"));
        assertFalse("the other list's kind", groups.isPicked(picks, "9227"));
        assertFalse("unknown stays", groups.isPicked(picks, "99"));
        assertFalse(groups.isPicked(picks, null));
    }
}
