package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import com.sofascore.model.newNetwork.EventListResponse;

import org.junit.After;
import org.junit.Test;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.SettingsOn;

/** The rules of "Hide finished matches" and "Hide competition types", on stand-ins with Sofascore's getter names. */
public class MatchFilterTest {
    public enum Gender { Male, Female }

    public enum TournamentType { LEAGUE, CUP, FRIENDLY }

    public static final class Team {
        private final String name;
        private final Gender gender;

        Team(String name, Gender gender) {
            this.name = name;
            this.gender = gender;
        }

        public String getName() {
            return name;
        }

        public Gender getGender() {
            return gender;
        }

        public Boolean getNational() {
            return false;
        }
    }

    public static final class Competition {
        private final String name, slug;
        private final Gender gender;

        Competition(String name, String slug, Gender gender) {
            this.name = name;
            this.slug = slug;
            this.gender = gender;
        }

        public String getName() {
            return name;
        }

        public String getSlug() {
            return slug;
        }

        public Gender getGender() {
            return gender;
        }

        public String getCompetitionType() {
            return null;
        }
    }

    public static final class Category {
        public String getAlpha2() {
            return "EN";
        }

        public String getSlug() {
            return "england";
        }
    }

    private static final Category ENGLAND = new Category();

    public static final class Tournament {
        private final String name, slug;
        private final TournamentType type;
        private final Competition competition;

        Tournament(String name, String slug, TournamentType type, Competition competition) {
            this.name = name;
            this.slug = slug;
            this.type = type;
            this.competition = competition;
        }

        public String getName() {
            return name;
        }

        public String getSlug() {
            return slug;
        }

        public TournamentType getCompetitionType() {
            return type;
        }

        public Competition getUniqueTournament() {
            return competition;
        }

        public Category getCategory() {
            return ENGLAND;
        }
    }

    public static class Event {
        private final Tournament tournament;
        private final Team home, away;
        private final Map<String, List<String>> filters = new HashMap<>();
        private String status = "notstarted";
        private long start;

        Event(Tournament tournament, Team home, Team away) {
            this.tournament = tournament;
            this.home = home;
            this.away = away;
        }

        Event tag(String row, String... values) {
            filters.put(row, Arrays.asList(values));
            return this;
        }

        Event status(String status) {
            this.status = status;
            return this;
        }

        Event start(int hour, int minute) {
            Calendar kickoff = Calendar.getInstance();
            kickoff.set(2026, Calendar.DECEMBER, 26, hour, minute, 0);
            start = kickoff.getTimeInMillis() / 1000;
            return this;
        }

        public long getStartTimestamp() {
            return start;
        }

        public Tournament getTournament() {
            return tournament;
        }

        public Team getHomeTeam() {
            return home;
        }

        public Team getAwayTeam() {
            return away;
        }

        public Map<String, List<String>> getEventFilters() {
            return filters.isEmpty() ? null : filters;
        }

        public String getStatusType() {
            return status;
        }
    }

    /** A match whose tags cannot be read. */
    public static final class Broken extends Event {
        Broken(Tournament tournament) {
            super(tournament, null, null);
        }

        @Override
        public Map<String, List<String>> getEventFilters() {
            throw new IllegalStateException();
        }
    }

    private static final MatchFilter.Types ALL = new MatchFilter.Types(true, true, true, false);

    private static Event match(String competition, String slug) {
        return new Event(new Tournament(competition, slug, TournamentType.LEAGUE, new Competition(competition, slug, null)), new Team("A", null), new Team("B", null));
    }

    private static Event match(Gender competition, Gender home, Gender away) {
        return new Event(new Tournament("Cup", "cup", TournamentType.CUP, new Competition("Cup", "cup", competition)), new Team("A", home), new Team("B", away));
    }

    @Test
    public void womenByTagFirst() throws Exception {
        assertTrue(MatchFilter.isWomen(match("Serie A", "serie-a").tag("gender", "F")));
        // The tag wins over a name that sounds like one, and over the fields below it.
        assertFalse(MatchFilter.isWomen(match("Women's Cup", "womens-cup").tag("gender", "M")));
        assertFalse(MatchFilter.isWomen(match(Gender.Female, Gender.Female, Gender.Female).tag("gender", "M")));
    }

    @Test
    public void mixedMatchesStay() throws Exception {
        assertFalse(MatchFilter.isWomen(match("Mixed doubles", "mixed-doubles").tag("gender", "X")));
        assertFalse(MatchFilter.isWomen(match("Mixed doubles", "mixed-doubles").tag("gender", "M", "F")));
        assertFalse(MatchFilter.isWomen(match(null, Gender.Female, Gender.Male)));
    }

    @Test
    public void womenWithoutTag() throws Exception {
        assertTrue(MatchFilter.isWomen(match(Gender.Female, null, null)));
        assertFalse(MatchFilter.isWomen(match(Gender.Male, Gender.Female, Gender.Female)));
        assertTrue(MatchFilter.isWomen(match(null, Gender.Female, null)));
        assertFalse(MatchFilter.isWomen(match(null, Gender.Male, Gender.Male)));
        assertTrue(MatchFilter.isWomen(match("Women's Super League", "womens-super-league")));
        assertFalse(MatchFilter.isWomen(match("Premier League", "premier-league")));
        // An empty tag list says nothing.
        assertTrue(MatchFilter.isWomen(match(Gender.Female, null, null).tag("gender")));
    }

    @Test
    public void youthByTagThenNames() throws Exception {
        assertTrue(MatchFilter.isYouth(match("Some Cup", "some-cup").tag("level", "youth", "national")));
        assertFalse(MatchFilter.isYouth(match("NCAA", "ncaa").tag("level", "college")));
        assertTrue(MatchFilter.isYouth(match("U21 League", "u21-league").tag("level", "pro")));
        assertFalse(MatchFilter.isYouth(match("Junior League", "junior-league").tag("level", "pro")));
        assertTrue(MatchFilter.isYouth(match("U21 League", "u21-league").tag("gender", "M")));
        assertTrue(MatchFilter.isYouth(match("UEFA Youth League", "uefa-youth-league")));
        assertFalse(MatchFilter.isYouth(match("Premier League", "premier-league")));
    }

    @Test
    public void youthByTeamsOnlyWithAnAge() throws Exception {
        Tournament cup = new Tournament("Cup", "cup", TournamentType.CUP, null);
        assertTrue(MatchFilter.isYouth(new Event(cup, new Team("Spain U19", null), new Team("Italy U19", null))));
        assertFalse(MatchFilter.isYouth(new Event(cup, new Team("Spain U19", null), new Team("Italy", null))));
        assertFalse(MatchFilter.isYouth(new Event(cup, new Team("Boca Juniors", null), new Team("Argentinos Juniors", null))));
    }

    @Test
    public void friendliesByTypeThenNames() throws Exception {
        Competition none = null;
        assertTrue(MatchFilter.isFriendly(new Event(new Tournament("Emirates Cup", "emirates-cup", TournamentType.FRIENDLY, none), null, null)));
        assertTrue(MatchFilter.isFriendly(match("Club Friendly Games", "club-friendly-games")));
        assertTrue(MatchFilter.isFriendly(match("Int. Friendly Games, Women", "int-friendly-games-women")));
        assertTrue(MatchFilter.isFriendly(match("Amistosos", "x")));
        // A named pre-season cup that is filed as a cup is not caught.
        assertFalse(MatchFilter.isFriendly(new Event(new Tournament("Emirates Cup", "emirates-cup", TournamentType.CUP, none), null, null)));
        assertFalse(MatchFilter.isFriendly(match("Premier League", "premier-league")));
        assertFalse(MatchFilter.isFriendly(match("Unfriendlyville League", "unfriendlyville-league")));
        assertFalse(MatchFilter.isFriendly(new Event(null, null, null)));
    }

    @Test
    public void aWomensFriendlyGoesWithEitherSwitch() {
        Event match = match("Int. Friendly Games, Women", "int-friendly-games-women").tag("gender", "F");
        assertTrue(MatchFilter.hiddenType(match, new MatchFilter.Types(true, false, false, false)));
        assertTrue(MatchFilter.hiddenType(match, new MatchFilter.Types(false, false, true, false)));
        assertFalse(MatchFilter.hiddenType(match, new MatchFilter.Types(false, true, false, false)));
        assertFalse(MatchFilter.hiddenType(match, new MatchFilter.Types(false, false, false, false)));
    }

    @Test
    public void aRuleThatFailsHidesNothingButTheOthersStillWork() {
        Tournament friendly = new Tournament("Club Friendly Games", "club-friendly-games", TournamentType.FRIENDLY, null);
        assertTrue(MatchFilter.hiddenType(new Broken(friendly), ALL));
        assertFalse(MatchFilter.hiddenType(new Broken(friendly), new MatchFilter.Types(true, true, false, false)));
        assertFalse(MatchFilter.hiddenType("no match", ALL));
        assertFalse(MatchFilter.hiddenType(null, ALL));
    }

    @Test
    public void onlyAMatchWithAResultIsFinished() throws Exception {
        assertTrue(MatchFilter.isFinished(match("A", "a").status("finished")));
        for (String status : new String[] {"notstarted", "inprogress", "canceled", "postponed", "interrupted", null}) {
            assertFalse(MatchFilter.isFinished(match("A", "a").status(status)));
        }
    }

    @Test
    public void todayIsThePhonesDate() {
        Calendar noon = Calendar.getInstance();
        noon.set(2026, Calendar.DECEMBER, 24, 12, 0, 0);
        long now = noon.getTimeInMillis(), day = 24 * 60 * 60;
        assertTrue(MatchFilter.isToday(now / 1000 - 11 * 60 * 60, now));
        assertTrue(MatchFilter.isToday(now / 1000 + 11 * 60 * 60, now));
        assertFalse(MatchFilter.isToday(now / 1000 - day, now));
        assertFalse(MatchFilter.isToday(now / 1000 + day, now));
        assertFalse(MatchFilter.isToday(now / 1000 - 365 * day, now));
    }

    @Test
    public void everythingStaysWhileTheSwitchesAreOff() {
        Event match = match("Club Friendly Games", "club-friendly-games").tag("gender", "F").tag("level", "youth").status("finished");
        assertTrue(MatchFilter.keeps(match, System.currentTimeMillis() / 1000));
        assertTrue(MatchFilter.keeps(null, 0));
        Object marker = new Object();
        assertSame(marker, MatchFilter.filterLive(marker));
        assertNull(MatchFilter.filterLive(null));
    }

    @After
    public void settingsOff() {
        SettingsOn.reset();
    }

    private static final String[] TYPES = {MatchFilter.WOMEN, MatchFilter.YOUTH, MatchFilter.FRIENDLIES, MatchFilter.LOWER};

    /** A match of only one of the {@link #TYPES}. */
    private static Event ofType(String type) {
        switch (type) {
            case MatchFilter.WOMEN: return match("Serie A", "serie-a").tag("gender", "F");
            case MatchFilter.YOUTH: return match("Some Cup", "some-cup").tag("level", "youth");
            case MatchFilter.FRIENDLIES: return match("Club Friendly Games", "club-friendly-games");
            default: return match("Championship", "championship");
        }
    }

    @Test
    public void everySwitchHidesItsOwnTypeInBothLists() {
        long today = System.currentTimeMillis() / 1000;
        for (String on : TYPES) {
            SettingsOn.start(null, null, on);
            for (String type : TYPES) {
                Event match = ofType(type), league = match("Premier League", "premier-league");
                assertEquals(on + " / " + type, !type.equals(on), MatchFilter.keeps(match, today));
                assertTrue("a pinned league stays", MatchFilter.keepsPinned(match, today));
                EventListResponse live = new EventListResponse(Arrays.asList(league, match));
                Object answer = MatchFilter.filterLive(live);
                if (type.equals(on)) assertEquals(Arrays.asList(league), ((EventListResponse) answer).getEvents());
                else assertSame("nothing to hide: the same answer", live, answer);
                assertEquals("the app's own answer is not changed", 2, live.getEvents().size());
            }
            for (String type : TYPES) assertNull(type, HevalSettings.failureOf(type));
        }
    }

    @Test
    public void finishedMatchesOfTodayGoFromBothKindsOfList() {
        SettingsOn.start(null, null, MatchFilter.FINISHED);
        long today = System.currentTimeMillis() / 1000, dayBefore = today - 2 * 24 * 60 * 60;
        Event over = match("A", "a").status("finished"), running = match("A", "a").status("inprogress");
        assertFalse(MatchFilter.keeps(over, today));
        assertFalse(MatchFilter.keepsPinned(over, today));
        assertTrue("an earlier day is a list of results", MatchFilter.keeps(over, dayBefore) && MatchFilter.keepsPinned(over, dayBefore));
        assertTrue(MatchFilter.keeps(running, today) && MatchFilter.keepsPinned(running, today));
        EventListResponse live = new EventListResponse(Arrays.asList(over));
        assertSame("the Live tab only knows the types", live, MatchFilter.filterLive(live));
    }

    private static void hours(String range) {
        SettingsOn.start(MatchFilter.KICKOFF, Collections.singleton(range));
    }

    private static boolean kept(Event match) {
        boolean kept = MatchFilter.keeps(match, 0);
        assertEquals("a pinned league is treated the same", kept, MatchFilter.keepsPinned(match, 0));
        assertNull(HevalSettings.failureOf(MatchFilter.KICKOFF));
        return kept;
    }

    private static Event at(int hour, int minute) {
        return match("A", "a").start(hour, minute);
    }

    @Test
    public void onlyMatchesThatStartBetweenTheTwoTimesStay() {
        hours("18:00-22:30");
        assertFalse(kept(at(17, 59)));
        assertTrue("the start counts", kept(at(18, 0)));
        assertTrue(kept(at(22, 29)));
        assertFalse("the end does not", kept(at(22, 30)));
        for (String over : new String[] {"finished", "postponed", "canceled"}) assertFalse(over, kept(at(12, 0).status(over)));
    }

    @Test
    public void theTwoTimesMayCrossMidnight() {
        hours("22:00-03:00");
        assertTrue(kept(at(22, 0)) && kept(at(23, 59)) && kept(at(0, 0)) && kept(at(2, 59)));
        assertTrue(!kept(at(3, 0)) && !kept(at(12, 0)) && !kept(at(21, 59)));
    }

    @Test
    public void liveAndUnknownMatchesStayAtAnyTime() {
        hours("18:00-22:30");
        for (String status : new String[] {"inprogress", "interrupted", "willcontinue", "suspended", "delayed", "something new", null}) {
            assertTrue(String.valueOf(status), kept(at(12, 0).status(status)));
        }
        assertTrue("no start time", kept(match("A", "a")));
        EventListResponse live = new EventListResponse(Arrays.asList(at(12, 0)));
        assertSame("the Live tab does not know the rule", live, MatchFilter.filterLive(live));
    }

    @Test
    public void theTimesAreThePhones() {
        TimeZone before = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("GMT"));
            Event match = at(20, 0);
            hours("20:00-21:00");
            assertTrue(kept(match));
            TimeZone.setDefault(TimeZone.getTimeZone("GMT+02:00"));
            assertFalse(kept(match));
            hours("22:00-23:00");
            assertTrue(kept(match));
        } finally {
            TimeZone.setDefault(before);
        }
    }

    @Test
    public void withoutValidTimesEverythingStays() {
        hours("25:00-26:00");
        assertTrue(kept(at(12, 0)));
        SettingsOn.start(MatchFilter.KICKOFF, Collections.<String>emptySet());
        assertTrue(kept(at(12, 0)));
        hours("18:00-22:30");
        assertTrue(MatchFilter.keeps("no match", 0));
        assertTrue(HevalSettings.failureOf(MatchFilter.KICKOFF) != null);
    }

    @Test
    public void aFailingRuleIsReportedForItsOwnSwitch() {
        Object noMatch = "no match";
        for (String type : TYPES) {
            SettingsOn.start(null, null, type);
            assertTrue(MatchFilter.keeps(noMatch, 0));
            for (String id : TYPES) assertEquals(type + " / " + id, id.equals(type), HevalSettings.failureOf(id) != null);
        }
        SettingsOn.start(null, null, MatchFilter.FINISHED);
        assertTrue(MatchFilter.keepsPinned(noMatch, 0));
        assertTrue(HevalSettings.failureOf(MatchFilter.FINISHED) != null);
    }
}
