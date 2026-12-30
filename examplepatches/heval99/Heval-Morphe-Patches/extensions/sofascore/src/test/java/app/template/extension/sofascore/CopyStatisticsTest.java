package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/** The table of Sofascore's statistics tab, on stand-ins with Sofascore's getter names. */
public class CopyStatisticsTest {
    public enum TeamSides { ORIGINAL, REVERSIBLE }

    /** Team, tournament, category and sport in one: each getter leads on to the same object. */
    public static final class Named {
        private final String name;

        Named(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public Named getCategory() {
            return this;
        }

        public Named getSport() {
            return this;
        }

        public String getSlug() {
            return name;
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
        Named tournament = new Named("football");

        public String getStatusType() {
            return "inprogress";
        }

        public Named getTournament() {
            return tournament;
        }

        public Named getHomeTeam() {
            return new Named("Arsenal");
        }

        public Named getAwayTeam() {
            return new Named("Chelsea");
        }

        public Score getHomeScore() {
            return new Score(2);
        }

        public Score getAwayScore() {
            return new Score(1);
        }
    }

    public static final class Item {
        private final String name, home, away;

        Item(String name, String home, String away) {
            this.name = name;
            this.home = home;
            this.away = away;
        }

        public String getName() {
            return name;
        }

        public String getHome(TeamSides sides) {
            return sides == TeamSides.REVERSIBLE ? away : home;
        }

        public String getAway(TeamSides sides) {
            return sides == TeamSides.REVERSIBLE ? home : away;
        }
    }

    public static final class Group {
        private final String name;
        private final List<Item> items;

        Group(String name, Item... items) {
            this.name = name;
            this.items = Arrays.asList(items);
        }

        public String getGroupName() {
            return name;
        }

        public List<Item> getStatisticsItems() {
            return items;
        }
    }

    public static final class Period {
        private final String period;
        private final List<Group> groups;

        Period(String period, Group... groups) {
            this.period = period;
            this.groups = Arrays.asList(groups);
        }

        public String getPeriod() {
            return period;
        }

        public List<Group> getGroups() {
            return groups;
        }
    }

    private static final Period FIRST_HALF = new Period("1ST",
            new Group("Match overview", new Item("Ball possession", "64%", "36%"), new Item("Big chances", "3", null)),
            new Group("Passes", new Item("Accurate passes", "412/480 (86%)", "98/151 (65%)")));

    private static String text(Event event, Period period, boolean headings) throws Exception {
        String text = CopyStatistics.table(null, event, period, headings).text();
        return text == null ? null : text.replace('\u2007', '_');
    }

    @Test
    public void theTableHasTheHomeTeamFirst() throws Exception {
        assertEquals("Arsenal 2-1 Chelsea\n1ST\n\nMatch overview\n64% | 36% | Ball possession\n__3 | -__ | Big chances\n"
                + "\nPasses\n412/480 (86%) | 98/151 (65%) | Accurate passes", text(new Event(), FIRST_HALF, true));
    }

    @Test
    public void headingsThatAreOnlyKnownInEnglishCanStayOut() throws Exception {
        assertEquals("Arsenal 2-1 Chelsea\n1ST\n\n64% | 36% | Ball possession\n__3 | -__ | Big chances\n"
                + "\n412/480 (86%) | 98/151 (65%) | Accurate passes", text(new Event(), FIRST_HALF, false));
    }

    @Test
    public void aMatchWithoutSportKeepsTheGivenNames() throws Exception {
        Event event = new Event();
        event.tournament = null;
        assertEquals("Arsenal 2-1 Chelsea\n\n1 | 2 | Aces", text(event, new Period(null, new Group(null, new Item("Aces", "1", "2"))), true));
    }

    @Test
    public void nothingLoadedIsNoText() throws Exception {
        assertNull(text(new Event(), new Period("ALL", new Group("Shots")), true));
        assertNull(text(new Event(), new Period("ALL"), true));
        assertEquals(Collections.emptyList(), new Period("ALL").getGroups());
    }
}
