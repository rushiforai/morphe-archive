package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

/** The kinds of FotMob's leagues and hiding a whole kind. */
public class FotMobKindsTest {
    private static String kind(String code, boolean resolved, boolean female, String... names) {
        return FotMobKinds.kind(code, resolved, female, names).kind;
    }

    @Test
    public void countryCodeAndNamesDecide() {
        assertEquals("leagues", kind("ENG", true, false, "Premier League", null));
        assertEquals("cups", kind("ENG", true, false, "FA Cup", ""));
        assertEquals("women", kind("ENG", true, true, "Super League"));
        assertEquals("youth", kind("ENG", true, false, "Premier League U18"));
        assertEquals("continental", kind("INT-2", true, false, "Champions League"));
        assertEquals("national", kind("INT", true, false, "Baltic games"));
        assertEquals("friendlies", kind("INT", true, false, "Friendlies"));
        // A match list writes "INT" for both; the name has to say it.
        assertEquals("continental", kind("INT", false, false, "Champions League"));
        assertEquals("national", kind("INT", false, false, "World Cup"));
    }

    /** A match list writes "INT" for clubs and national teams: until the league is known, the label is neither. */
    @Test
    public void anUnknownInternationalLeagueIsJustInternational() {
        assertEquals("International", CountryFilter.countryLabel(null, "INT", 990020, 990021));
        assertEquals("England", CountryFilter.countryLabel(null, "ENG", 990020, 0));
        org.junit.Assert.assertNull(CountryFilter.countryLabel(null, "AAA", 990020, 0));
    }

    @Test
    public void aStageGoesByItsCompetition() {
        assertEquals("leagues", kind("DEN", true, false, CountryFilter.competitionName("Super League", "Super League Relegation Cup")));
        assertEquals("cups", kind("DEN", true, false, CountryFilter.competitionName("", "Relegation Cup")));
    }

    @Test
    public void aWholeKindHidesItsLeaguesAndTheirStages() {
        Set<String> women = new HashSet<>(Collections.singletonList("@women"));
        CompetitionFilter.learnKind(null, 990001, 0, "ENG", true, "Super League");
        CompetitionFilter.learnKind(null, 990002, 0, "ENG", false, "Premier League");
        assertTrue(CompetitionFilter.isHidden(women, 990001, 0));
        assertFalse(CompetitionFilter.isHidden(women, 990002, 0));
        assertTrue("a stage", CompetitionFilter.isHidden(women, 990010, 990001));
        CompetitionFilter.learnParent(990010, 990001);
        assertTrue("a stage named by its id only", CompetitionFilter.isHidden(women, 990010, 0));
        assertFalse("unknown stays", CompetitionFilter.isHidden(women, 990003, 0));
        assertFalse(CompetitionFilter.isHidden(Collections.singleton("990002"), 990001, 0));
    }

    @Test
    public void aKindNeedsACountry() {
        Set<String> continental = Collections.singleton("@continental"), national = Collections.singleton("@national");
        Set<String> women = Collections.singleton("@women"), leagues = Collections.singleton("@leagues");
        // The leagues list knows this one's country, the match list only says "INT".
        CountryData.learn(990101, "INT-2");
        CompetitionFilter.learnKind(null, 990101, 0, "INT", false, "Some Tournament");
        assertTrue(CompetitionFilter.isHidden(continental, 990101, 0));
        assertFalse(CompetitionFilter.isHidden(national, 990101, 0));
        CountryData.learn(990102, "ENG");
        CompetitionFilter.learnKind(null, 990102, 0, null, false, "Some League");
        assertTrue("found by its id", CompetitionFilter.isHidden(leagues, 990102, 0));
        CompetitionFilter.learnKind(null, 990103, 0, null, true, "Some League");
        CompetitionFilter.learnKind(null, 990103, 0, "", true, "Some League");
        assertFalse("no country at all", CompetitionFilter.isHidden(women, 990103, 0));
        CompetitionFilter.learnKind(null, -99, 0, "ENG", true, "Favourites");
        CompetitionFilter.learnKind(null, 0, 0, "ENG", true, "No id");
        CompetitionFilter.learnKind(null, 990104, 990105, "ENG", true, "A stage");
        assertTrue("the kind is the competition's", CompetitionFilter.isHidden(women, 990105, 0));
        assertFalse(CompetitionFilter.isHidden(women, 990104, 0));
    }
}
