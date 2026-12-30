package app.template.extension.sofascore;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import org.junit.Test;

/** The plain rules of Copy match details, Alerts, Lineups and PlayerSheet. */
public class MatchExtrasTest {
    public static final class Named {
        private final String name;
        private final Named inner;

        Named(String name, Named inner) {
            this.name = name;
            this.inner = inner;
        }

        public String getName() {
            return name;
        }

        public Named getStadium() {
            return inner;
        }

        public Named getUniqueTournament() {
            return inner;
        }
    }

    public static final class Score {
        private final Integer display;

        Score(Integer display) {
            this.display = display;
        }

        public Integer getDisplay() {
            return display;
        }
    }

    public static final class Event {
        String status = "finished";
        Score home = new Score(2), away = new Score(1);
        Named venue, tournament;

        public String getStatusType() {
            return status;
        }

        public Score getHomeScore() {
            return home;
        }

        public Score getAwayScore() {
            return away;
        }

        public Named getVenue() {
            return venue;
        }

        public Named getTournament() {
            return tournament;
        }
    }

    @Test
    public void theScoreIsOnlyCopiedWhenItMayBeSeen() throws Exception {
        Event event = new Event();
        assertEquals("2-1", CopyMatch.score(event, false));
        assertNull(CopyMatch.score(event, true));
        event.status = "notstarted";
        assertNull(CopyMatch.score(event, false));
        event.status = null;
        assertNull(CopyMatch.score(event, false));
        event.status = "inprogress";
        event.away = new Score(null);
        assertNull(CopyMatch.score(event, false));
        event.away = null;
        assertNull(CopyMatch.score(event, false));
    }

    @Test
    public void competitionAndStadiumFallBack() throws Exception {
        Event event = new Event();
        assertNull(CopyMatch.stadium(event));
        assertNull(CopyMatch.competition(event));
        event.venue = new Named("Arena", new Named("Emirates Stadium", null));
        event.tournament = new Named("Premier League, Round 1", new Named("Premier League", null));
        assertEquals("Emirates Stadium", CopyMatch.stadium(event));
        assertEquals("Premier League", CopyMatch.competition(event));
        event.venue = new Named("Arena", null);
        event.tournament = new Named("Friendly", new Named(" ", null));
        assertEquals("Arena", CopyMatch.stadium(event));
        assertEquals("Friendly", CopyMatch.competition(event));
    }

    @Test
    public void linksHaveOneSlash() {
        assertEquals("https://www.sofascore.com/football/match/a-b/xY#id:1", CopyMatch.link("/football/match/a-b/xY#id:1"));
        assertEquals("https://www.sofascore.com/football/match/a-b/xY#id:1", CopyMatch.link("football/match/a-b/xY#id:1"));
        assertNull(CopyMatch.link(""));
        assertNull(CopyMatch.link(null));
    }

    @Test
    public void onlyRedCardsAndPenaltiesHaveAChannel() {
        assertArrayEquals(new String[] {"heval_red_cards", "Red cards"}, Alerts.channelOf("redcard"));
        assertArrayEquals(new String[] {"heval_penalties", "Penalties"}, Alerts.channelOf("penalty"));
        for (Object other : new Object[] {"lineups", "halftime", "current_score", "", null, 5}) assertNull(Alerts.channelOf(other));
    }

    @Test
    public void lineupsAreStockWhileTheSwitchesAreOff() {
        List<String> icons = Arrays.asList("goal");
        assertTrue(Lineups.rating(true));
        assertEquals(7.5, Lineups.rating((Object) 7.5));
        assertEquals(2, Lineups.event(2));
        assertEquals("card", Lineups.event((Object) "card"));
        assertSame(icons, Lineups.icons(icons));
    }

    @Test
    public void aSheetNeverGoesEmpty() {
        List<Object> sections = Arrays.<Object>asList("a", 1, null, "b");
        String string = String.class.getName();
        assertEquals(Arrays.<Object>asList(1, null), PlayerSheet.without(sections, Collections.singleton(string)));
        assertSame(sections, PlayerSheet.without(sections, Collections.singleton("x")));
        List<Object> only = Arrays.<Object>asList("a", 1);
        assertSame(only, PlayerSheet.without(only, new HashSet<>(Arrays.asList(string, Integer.class.getName()))));
        assertSame(sections, PlayerSheet.keep(sections));
    }
}
