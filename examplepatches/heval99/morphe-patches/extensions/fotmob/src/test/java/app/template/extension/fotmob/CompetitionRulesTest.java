package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.fotmob.models.League;
import com.fotmob.models.LeagueMatches;
import com.fotmob.models.LiveMatches;
import com.fotmob.models.Match;
import com.fotmob.models.Match.MatchStatus;
import com.fotmob.models.Team;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

import app.template.extension.hevalcontrols.CountryPicks;
import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.SettingsOn;

/** Competition types, own words and finished matches, on stand-ins for FotMob's models (src/test/java/com/fotmob). */
public class CompetitionRulesTest {
    private static final Set<String> NOTHING = Collections.emptySet();
    private static final CountryData.Favourites NO_FAVOURITES = CountryData.Favourites.NONE;

    private static CompetitionRules types(boolean women, boolean youth, boolean reserves) {
        return new CompetitionRules(women, youth, reserves, false, false, null, false);
    }

    private static CompetitionRules word(final String word) {
        return new CompetitionRules(false, false, false, false, false, new CompetitionRules.Words() {
            @Override
            public boolean match(String name) {
                return name.contains(word);
            }
        }, false);
    }

    private static final CompetitionRules FINISHED = new CompetitionRules(false, false, false, false, false, null, true);

    private static long at(int dayOffset, int hour) {
        Calendar day = Calendar.getInstance();
        day.set(2026, Calendar.DECEMBER, 24, hour, 0, 0);
        day.set(Calendar.MILLISECOND, 0);
        day.add(Calendar.DAY_OF_YEAR, dayOffset);
        return day.getTimeInMillis();
    }

    private static final long NOW = at(0, 18);

    private static Match match(int home, int away, String gender, MatchStatus status, long kickoff) {
        return new Match(new Team(home, gender), new Team(away, gender), status, new Date(kickoff));
    }

    private static LeagueMatches group(League league, Object... matches) {
        return new LeagueMatches(Collator.getInstance(), league, new ArrayList<>(Arrays.asList(matches)), 7);
    }

    private static LiveMatches live(Object... groups) {
        return new LiveMatches(new ArrayList<>(Arrays.asList(groups)));
    }

    private static Object filter(LiveMatches matches, CompetitionRules rules, CountryData.Favourites favourites) throws Exception {
        return CountryFilter.filterLiveMatches(null, matches, CountryPicks.NONE, NOTHING, rules, favourites, NOW);
    }

    private static CountryData.Favourites favourites(Integer league, Integer team) {
        return new CountryData.Favourites(league == null ? Collections.<Integer>emptySet() : Collections.singleton(league),
                team == null ? Collections.<Integer>emptySet() : Collections.singleton(team));
    }

    @Test
    public void nothingOnIsStock() throws Exception {
        assertFalse(CompetitionRules.NONE.any() || CompetitionRules.NONE.finished);
        LiveMatches matches = live(group(new League(1, "Women's Cup"), match(1, 2, "female", MatchStatus.Finished, at(0, 12))));
        assertSame(matches, filter(matches, CompetitionRules.NONE, NO_FAVOURITES));
        assertFalse("a word rule alone is a competition rule", FINISHED.any());
        assertTrue(word("x").any());
    }

    @Test
    public void womenByMarkOrName() throws Exception {
        LeagueMatches byTeams = group(new League(1, "Division 1"), match(1, 2, "female", MatchStatus.NotStarted, NOW));
        LeagueMatches byName = group(new League(2, "Frauen-Bundesliga"), match(3, 4, null, MatchStatus.NotStarted, NOW));
        LeagueMatches men = group(new League(3, "Division 1"), match(5, 6, "male", MatchStatus.NotStarted, NOW));
        LiveMatches result = (LiveMatches) filter(live(byTeams, byName, men), types(true, false, false), NO_FAVOURITES);
        assertEquals(Collections.<Object>singletonList(men), result.leagueMatches);

        League marked = new League(4, "Division 1");
        marked.female = true;
        League other = new League(5, "Division 1");
        List<?> leagues = Arrays.asList(marked, other);
        assertEquals(Collections.singletonList(other), CountryFilter.filterLeagues(null, leagues, CountryPicks.NONE, NOTHING,
                types(true, false, false), NO_FAVOURITES));
        assertSame("other rules do not ask the mark", leagues, CountryFilter.filterLeagues(null, leagues, CountryPicks.NONE, NOTHING,
                types(false, true, true), NO_FAVOURITES));
    }

    @Test
    public void youthAndReservesByNameAlsoOfTheParent() {
        String[] none = new String[0];
        assertTrue(types(false, true, false).hides(false, null, new String[] {"EURO U21 Qualification", null}, none));
        assertTrue(types(false, true, false).hides(false, null, new String[] {"Group A", "UEFA Youth League"}, none));
        assertTrue(types(false, false, true).hides(false, null, new String[] {"Reserve League", ""}, none));
        assertTrue(new CompetitionRules(false, false, false, true, false, null, false).hides(false, null, new String[] {"Club Friendlies"}, none));
        assertFalse(types(true, true, true).hides(false, null, new String[] {"Club Friendlies"}, none));
        assertFalse(types(false, false, true).hides(false, null, new String[] {"EURO U21 Qualification", null}, none));
        assertFalse(types(false, true, true).hides(true, null, new String[] {"Women's Super League", null}, none));
    }

    @Test
    public void ownWordsAlsoMatchTheShownName() throws Exception {
        League league = new League(1, "Club Friendlies");
        league.localizedName = "Venskabskampe";
        LiveMatches matches = live(group(league, match(1, 2, null, MatchStatus.NotStarted, NOW)));
        assertTrue(((LiveMatches) filter(matches, word("Venskab"), NO_FAVOURITES)).leagueMatches.isEmpty());
        assertTrue(((LiveMatches) filter(matches, word("Friend"), NO_FAVOURITES)).leagueMatches.isEmpty());
        assertSame(matches, filter(matches, word("Cup"), NO_FAVOURITES));
    }

    @Test
    public void favouritesStay() throws Exception {
        Match mine = match(10, 2, "female", MatchStatus.NotStarted, NOW), other = match(3, 4, "female", MatchStatus.NotStarted, NOW);
        LiveMatches matches = live(group(new League(1, "Women's Cup"), mine, other));
        assertSame(matches, filter(matches, types(true, false, false), favourites(1, null)));
        LeagueMatches kept = (LeagueMatches) ((LiveMatches) filter(matches, types(true, false, false), favourites(null, 10))).leagueMatches.get(0);
        assertEquals(Collections.<Object>singletonList(mine), kept.Matches);
        assertEquals("the group keeps its place", 7, kept.sortPriority);
        assertEquals("the app's own list is not changed", 2, ((LeagueMatches) matches.leagueMatches.get(0)).Matches.size());
    }

    @Test
    public void theLeaguesTabIsNeverEmptied() throws Exception {
        List<?> leagues = Collections.singletonList(new League(1, "Women's Cup"));
        assertSame(leagues, CountryFilter.filterLeagues(null, leagues, CountryPicks.NONE, NOTHING, types(true, false, false), NO_FAVOURITES));
    }

    @Test
    public void onlyTodaysPlayedMatchesGo() throws Exception {
        Match played = match(1, 2, null, MatchStatus.Finished, at(0, 12)), penalties = match(3, 4, null, MatchStatus.AfterPenalties, at(0, 1));
        Match yesterday = match(5, 6, null, MatchStatus.Finished, at(-1, 23)), running = match(7, 8, null, MatchStatus.FirstHalf, at(0, 17));
        Match cancelled = match(9, 10, null, MatchStatus.Cancelled, at(0, 12)), aborted = match(11, 12, null, MatchStatus.Aborted, at(0, 12));
        Match postponed = match(13, 14, null, MatchStatus.Postponed, at(0, 12)), favourite = match(99, 2, null, MatchStatus.Finished, at(0, 12));
        LeagueMatches mixed = group(new League(1, "A"), played, penalties, yesterday, running, cancelled, aborted, postponed, favourite);
        LeagueMatches over = group(new League(2, "B"), played), followed = group(new League(3, "C"), played), later = group(new League(4, "D"), running);
        CountryData.Favourites favourites = favourites(3, 99);
        LiveMatches result = (LiveMatches) filter(live(mixed, over, followed, later), FINISHED, favourites);
        assertEquals(3, result.leagueMatches.size());
        assertEquals(Arrays.<Object>asList(yesterday, running, cancelled, aborted, postponed, favourite), ((LeagueMatches) result.leagueMatches.get(0)).Matches);
        assertSame("a followed league stays whole", followed, result.leagueMatches.get(1));
        assertSame(later, result.leagueMatches.get(2));
    }

    @Test
    public void lowerLeaguesNeedTheirCountry() {
        CompetitionRules lower = new CompetitionRules(false, false, false, false, true, null, false);
        String[] none = {};
        assertTrue(lower.any());
        assertTrue(lower.hides(false, "ENG", new String[] {"Championship", null}, none));
        assertTrue(lower.hides(false, "DEN", new String[] {"1st Division", null}, none));
        assertTrue(lower.hides(false, "GER", new String[] {"2. Bundesliga", null}, none));
        assertTrue(lower.hides(false, null, new String[] {"Serie B", null}, none));
        assertFalse(lower.hides(false, "CYP", new String[] {"1st Division", null}, none));
        assertFalse(lower.hides(false, "ENG", new String[] {"Premier League", null}, none));
        assertFalse(lower.hides(false, "ENG", new String[] {"FA Cup", null}, none));
        assertFalse(lower.hides(false, "INT", new String[] {"League Two", null}, none));
        assertFalse("women's leagues have a switch", lower.hides(true, "ENG", new String[] {"Championship", null}, none));
    }

    @Test
    public void unknownMatchDataStays() {
        assertFalse(CompetitionRules.finishedToday(null, NOW, NOW));
        assertFalse(CompetitionRules.finishedToday("Finished", 0, NOW));
        assertTrue(CompetitionRules.finishedToday("AwardedWin", at(0, 0), NOW));
        assertFalse(CompetitionRules.finishedToday("Finished", at(1, 0), NOW));
        assertFalse("the same day of another year", CompetitionRules.finishedToday("Finished", at(-365, 12), NOW));
        assertEquals(new HashSet<>(Arrays.asList("Finished", "AfterExtraTime", "AfterPenalties", "AwardedWin")), CompetitionRules.PLAYED);
    }

    /** Each switch on its own: the right rule is on, and a failure is put on its account. */
    @Test
    public void everySwitchTurnsItsOwnRuleOn() {
        String[] ids = {CompetitionRules.WOMEN, CompetitionRules.YOUTH, CompetitionRules.RESERVES, CompetitionRules.FRIENDLIES,
                CompetitionRules.LOWER, CompetitionRules.FINISHED};
        try {
            for (String on : ids) {
                SettingsOn.start(null, null, on);
                CompetitionRules rules = CompetitionRules.current();
                boolean[] flags = {rules.women, rules.youth, rules.reserves, rules.friendlies, rules.lower, rules.finished};
                for (int i = 0; i < ids.length; i++) assertEquals(on + " / " + ids[i], ids[i].equals(on), flags[i]);
                assertNull(rules.words);
                rules.failNames(new IllegalStateException());
                rules.failFinished(new IllegalStateException());
                for (String id : ids) assertEquals(on + " / " + id, id.equals(on), HevalSettings.failureOf(id) != null);
            }
            SettingsOn.start(CompetitionRules.NAMES, Collections.singleton("Cup"));
            CompetitionRules words = CompetitionRules.current();
            assertTrue(words.any() && !words.finished);
            assertTrue(words.words.match("FA Cup"));
            assertFalse(words.words.match("Premier League"));
            words.failNames(new IllegalStateException());
            assertTrue(HevalSettings.failureOf(CompetitionRules.NAMES) != null);
            SettingsOn.start(null, null);
            assertSame(CompetitionRules.NONE, CompetitionRules.current());
        } finally {
            SettingsOn.reset();
        }
    }
}
