package app.template.extension.scores365;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.After;
import org.junit.Test;

import com.scores365.entitys.GameObj;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.TestSettings;

/** When a marked match hides, and what is left of its tabs, scores and standings. */
public class SpoilerRulesTest {
    private static final Set<String> NONE = Collections.emptySet();
    private static final Set<String> GAME = Collections.singleton("1");
    private static final long KICKOFF = 1_000_000L;
    private static final long LATER = KICKOFF + 60_000;

    private static final GameObj BEFORE = new GameObj(false, true);
    /** Half time, extra time and penalties too: the app calls all of them started and not finished. */
    private static final GameObj LIVE = new GameObj(false, false);
    /** Also after extra time and penalties. */
    private static final GameObj OVER = new GameObj(false, false, true);
    private static final GameObj UNREADABLE = new GameObj(true, false);

    @After
    public void restore() {
        SpoilerFree.useMarks(null, null, null);
        SpoilerFailures.reset();
    }

    @Test
    public void aMarkedMatchHidesFromKickoffToFullTime() {
        SpoilerFree.useMarks(GAME, NONE, false);
        assertFalse(SpoilerFree.hidesGame(BEFORE));
        assertTrue(SpoilerFree.hidesGame(LIVE));
        assertFalse(SpoilerFree.hidesGame(OVER));
        assertTrue(SpoilerFree.hidesGame(UNREADABLE));
    }

    @Test
    public void keepFinalHidesItAfterFullTimeToo() {
        SpoilerFree.useMarks(GAME, NONE, true);
        assertFalse(SpoilerFree.hidesGame(BEFORE));
        assertTrue(SpoilerFree.hidesGame(LIVE));
        assertTrue(SpoilerFree.hidesGame(OVER));
    }

    @Test
    public void aMarkedCompetitionHidesItsMatches() {
        SpoilerFree.useMarks(NONE, Collections.singleton("2"), false);
        assertTrue(SpoilerFree.hidesGame(LIVE));
        assertFalse(SpoilerFree.hidesGame(OVER));
        SpoilerFree.useMarks(NONE, Collections.singleton("3"), false);
        assertFalse(SpoilerFree.hidesGame(LIVE));
    }

    @Test
    public void anUnmarkedMatchNeverHides() {
        SpoilerFree.useMarks(Collections.singleton("7"), NONE, true);
        for (GameObj game : new GameObj[]{BEFORE, LIVE, OVER, UNREADABLE}) assertFalse(SpoilerFree.hidesGame(game));
        assertFalse(SpoilerFree.hidesGame(null));
    }

    private static void assertAbnormal(int state, String... aliases) {
        for (String alias : aliases) assertEquals(alias, state, SpoilerFree.state(GameObj.abnormal(alias, false, false, false)));
    }

    @Test
    public void aMatchThatIsNotPlayedShowsWhy() {
        assertAbnormal(SpoilerFree.NOT_STARTED, "Postponed", "Cancelled", "Delayed");
        SpoilerFree.useMarks(GAME, NONE, true);
        assertFalse(SpoilerFree.hidesGame(GameObj.abnormal("Postponed", false, false, false)));
    }

    @Test
    public void aMatchThatEndedEarlyShowsItsResult() {
        assertAbnormal(SpoilerFree.FINISHED, "Abandoned", "Awarded", "WalkOver", "Player1Ret", "Player2Ret");
        SpoilerFree.useMarks(GAME, NONE, false);
        assertFalse(SpoilerFree.hidesGame(GameObj.abnormal("Abandoned", false, false, false)));
        SpoilerFree.useMarks(GAME, NONE, true);
        assertTrue(SpoilerFree.hidesGame(GameObj.abnormal("Abandoned", false, false, false)));
    }

    @Test
    public void aMatchThatGoesOnLaterStaysHidden() {
        assertAbnormal(SpoilerFree.LIVE, "Suspended", "Interrupted", "ToFinish");
        assertEquals("the app asks for ToFinish first too", SpoilerFree.LIVE, SpoilerFree.state(GameObj.abnormal("ToFinish", false, true, false)));
        assertEquals("a score can be known", SpoilerFree.LIVE, SpoilerFree.state(GameObj.abnormal("Suspended", true, false, false)));
    }

    @Test
    public void anUnknownAbnormalStatusStaysHidden() {
        assertAbnormal(SpoilerFree.UNKNOWN, "Something new", null);
        assertEquals(SpoilerFree.NOT_STARTED, SpoilerFree.state(GameObj.abnormal("Something new", true, false, false)));
        assertEquals("the clock runs", SpoilerFree.LIVE, SpoilerFree.state(GameObj.abnormal("Delayed", false, false, true)));
        assertEquals(SpoilerFree.FINISHED, SpoilerFree.state(GameObj.abnormal("Something new", false, true, false)));
        SpoilerFree.useMarks(GAME, NONE, false);
        assertTrue(SpoilerFree.hidesGame(GameObj.abnormal("Something new", false, false, false)));
    }

    private enum Tab { DETAILS, LINEUPS, STANDINGS, HIGHLIGHTS, PLAY_BY_PLAY, STATISTICS, PLAYER_STATISTICS, POINT_BY_POINT, NEWS, BUZZ, SENDBIRD, ODDS, HEAD_2_HEAD, TRENDS, PROPS }

    @Test
    public void onlyTheTabsThatGiveNothingAwayStay() {
        Map<String, Set<Tab>> groups = new LinkedHashMap<>();
        groups.put("match", new LinkedHashSet<>(Arrays.asList(Tab.values())));
        groups.put("social", new LinkedHashSet<>(Arrays.asList(Tab.NEWS, Tab.BUZZ)));
        SpoilerTabs.drop(groups, new MatchTabs.Reader<Enum<?>>() {
            @Override
            public Enum<?> of(Object owner) {
                return (Enum<?>) owner;
            }
        });
        assertEquals(new LinkedHashSet<>(Arrays.asList(Tab.DETAILS, Tab.ODDS, Tab.HEAD_2_HEAD, Tab.TRENDS, Tab.PROPS)), groups.get("match"));
        assertTrue(groups.get("social").isEmpty());
        for (String name : SpoilerTabs.TABS) Tab.valueOf(name);
    }

    @Test
    public void thePageStaysStockWithItsSwitchOff() {
        // Off device every switch is off.
        SpoilerFree.useMarks(GAME, NONE, false);
        assertFalse(SpoilerTabs.hides(LIVE));
        assertEquals(0, SpoilerTabs.signature(LIVE));
        assertFalse(SpoilerTabs.detailsNotStarted(false, LIVE));
        assertTrue(SpoilerTabs.detailsNotStarted(true, LIVE));
        assertFalse(SpoilerTabs.refusesLink("no page", Tab.LINEUPS));
        assertEquals("insights", SpoilerTabs.insights(LIVE, "insights"));
        Score[] real = {new Score(2), new Score(1)};
        assertSame(real, SpoilerScores.scores(LIVE, real));
        assertEquals(1, SpoilerScores.winner(LIVE, 1));
        assertNull(SpoilerScores.text(LIVE));
        int[] cards = {1, 0};
        assertSame(cards, SpoilerScores.redCards(LIVE, cards));
        assertEquals("goal", SpoilerScores.latestNotification(LIVE, "goal"));
        assertEquals("(4)", SpoilerScores.penaltyScore(LIVE, "(4)"));
        assertStockHeader(LIVE);
        ArrayList<Object> videos = new ArrayList<>();
        assertTrue(SpoilerScores.addVideo(videos, new Card(LIVE)));
        assertEquals(1, videos.size());
        ArrayList<Object> rows = new ArrayList<>(Collections.singletonList("row"));
        assertSame(rows, SpoilerTables.rows("table", rows));
    }

    /** The status and what the header shows next to the score are the app's own. */
    private static void assertStockHeader(GameObj game) {
        assertNull(SpoilerFree.statusText(game));
        assertFalse(SpoilerFree.blanksClock(game, null));
        assertEquals(2, SpoilerScores.possession(game, 2));
        assertEquals("inning", SpoilerScores.baseballStatus(game, "inning"));
        assertEquals("fouls", SpoilerScores.teamFouls(game, "fouls"));
        assertEquals("power play", SpoilerScores.hockeyStrength(game, "power play"));
        Object[] shots = {"shots"};
        assertSame(shots, SpoilerScores.headerStatistics(game, shots));
    }

    /** Runs {@code check} with match 1 marked and only {@code switches} on. */
    private static void withSwitches(Runnable check, int... switches) {
        String[] on = new String[switches.length];
        for (int i = 0; i < on.length; i++) on[i] = SpoilerFree.SURFACE_FEATURES[switches[i]];
        TestSettings.start(on, new String[0], new TestSettings.OnSave() {
            @Override
            public boolean save() {
                return false;
            }
        });
        try {
            SpoilerFree.useMarks(GAME, NONE, false);
            check.run();
        } finally {
            TestSettings.reset();
        }
    }

    @Test
    public void theHeaderHidesItsFoulsWithTheScoreAndItsClockWithTheStatus() {
        withSwitches(new Runnable() {
            @Override
            public void run() {
                assertNull("the status has its own switch", SpoilerFree.statusText(LIVE));
                assertFalse(SpoilerFree.blanksClock(LIVE, null));
                assertNull(SpoilerScores.teamFouls(LIVE, "fouls"));
                assertNull(SpoilerScores.hockeyStrength(LIVE, "power play"));
                assertNull(SpoilerScores.headerStatistics(LIVE, new Object[]{"shots"}));
                assertNull(SpoilerScores.baseballStatus(LIVE, "inning"));
                assertEquals(-1, SpoilerScores.possession(LIVE, 2));
                assertNull("the header shows red cards too", SpoilerScores.redCards(LIVE, new int[]{1, 0}));
                assertStockHeader(BEFORE);
                assertStockHeader(OVER);
            }
        }, SpoilerFree.SURFACE_MATCH_HEADER);
        withSwitches(new Runnable() {
            @Override
            public void run() {
                assertEquals(String.valueOf((char) 0xA0), String.valueOf(SpoilerFree.statusText(LIVE)));
                assertTrue(SpoilerFree.blanksClock(LIVE, null));
                assertEquals("fouls", SpoilerScores.teamFouls(LIVE, "fouls"));
                assertEquals(2, SpoilerScores.possession(LIVE, 2));
                assertStockHeader(BEFORE);
                assertStockHeader(OVER);
            }
        }, SpoilerFree.SURFACE_STATUS);
        withSwitches(new Runnable() {
            @Override
            public void run() {
                assertEquals("rows show who has the ball too", -1, SpoilerScores.possession(LIVE, 2));
                assertNull(SpoilerScores.baseballStatus(LIVE, "inning"));
                assertEquals("only the header has fouls", "fouls", SpoilerScores.teamFouls(LIVE, "fouls"));
            }
        }, SpoilerFree.SURFACE_LISTS);
    }

    @Test
    public void theAppsOwnBannerFollowsTheAlertSwitch() {
        withSwitches(new Runnable() {
            @Override
            public void run() {
                assertTrue("a marked match", SpoilerFree.blocksInAppAlert(1, 5));
                assertFalse("another match", SpoilerFree.blocksInAppAlert(7, 5));
                assertFalse("no match", SpoilerFree.blocksInAppAlert(0, 0));
                SpoilerFree.useMarks(NONE, Collections.singleton("5"), false);
                assertTrue("a marked competition", SpoilerFree.blocksInAppAlert(7, 5));
                assertFalse("another competition", SpoilerFree.blocksInAppAlert(7, 6));
            }
        }, SpoilerFree.SURFACE_NOTIFICATIONS);
        withSwitches(new Runnable() {
            @Override
            public void run() {
                assertFalse("its switch is off", SpoilerFree.blocksInAppAlert(1, 5));
            }
        }, SpoilerFree.SURFACE_LISTS, SpoilerFree.SURFACE_MATCH_HEADER);
    }

    /** What a competition page shows: the app's CompetitionObj or CompObj. */
    public static final class Entity {
        private final int id;
        private final String name;

        Entity(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getID() {
            return id;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void aMarkedCompetitionHasANameWithoutHideCompetitions() {
        assertEquals("Premier League", SpoilerFree.competitionName(7, new Entity(7, " Premier League ")));
        assertNull("another page", SpoilerFree.competitionName(7, new Entity(8, "Serie A")));
        assertNull(SpoilerFree.competitionName(7, new Entity(7, " ")));
        assertNull(SpoilerFree.competitionName(7, new Entity(7, null)));
        assertNull(SpoilerFree.competitionName(7, null));
        assertNull("not patched in", SpoilerFree.pageEntity(new Entity(7, "Premier League")));
    }

    @Test
    public void theNameHideCompetitionsKnowsComesFirst() {
        TestSettings.start(new String[0], new String[]{ListFilters.COMPETITIONS}, new TestSettings.OnSave() {
            @Override
            public boolean save() {
                return true;
            }
        });
        try {
            HevalSettings.setHidden(ListFilters.COMPETITIONS, "8", true);
            assertEquals("its number is no name", "Serie A", SpoilerFree.competitionName(8, new Entity(8, "Serie A")));
            HevalSettings.reportOptionsSeen(ListFilters.COMPETITIONS, "7", "England - Premier League");
            assertEquals("England - Premier League", SpoilerFree.competitionName(7, new Entity(7, "Premier League")));
        } finally {
            TestSettings.reset();
        }
    }

    @Test
    public void onlyACompetitionPageGetsTheToggle() {
        assertTrue(SpoilerFree.isCompetitionPage(103, 1, 1));
        assertFalse("a team", SpoilerFree.isCompetitionPage(103, 2, 1));
        assertFalse("no type", SpoilerFree.isCompetitionPage(103, -1, 1));
        assertFalse("no id", SpoilerFree.isCompetitionPage(-1, 1, 1));
        assertFalse("not patched in", SpoilerFree.isCompetitionPage(103, -1, SpoilerFree.competitionType()));
    }

    /** A video highlights card: the app's class holds its game in a field with an unknown name. */
    private static final class Card {
        final GameObj a;

        Card(GameObj game) {
            a = game;
        }
    }

    @Test
    public void aHiddenMatchGivesNothingElseAway() {
        List<String> on = new ArrayList<>(Arrays.asList(SpoilerFree.SURFACE_FEATURES));
        TestSettings.start(on.toArray(new String[0]), new String[0], new TestSettings.OnSave() {
            @Override
            public boolean save() {
                return false;
            }
        });
        try {
            SpoilerFree.useMarks(GAME, NONE, false);
            ArrayList<Object> list = new ArrayList<>(Collections.singletonList("one"));
            for (GameObj game : new GameObj[]{LIVE, UNREADABLE}) {
                assertNull(SpoilerScores.redCards(game, new int[]{1, 0}));
                assertNull(SpoilerScores.latestNotification(game, "goal"));
                assertNull(SpoilerScores.varEvents(game, list));
                assertNull(SpoilerScores.penaltyScore(game, "(4)"));
                assertTrue(SpoilerScores.extraScore(game, list).isEmpty());
                ArrayList<?> aggregated = SpoilerScores.aggregatedScore(game, list);
                assertTrue(aggregated.isEmpty());
                // Read by a screen that saw two numbers a moment before the match started.
                assertEquals(-1, ((Number) aggregated.get(1)).intValue());
                assertNull(SpoilerScores.gameSummary(game, "https://example.com"));
                assertNull(SpoilerScores.stories(game, list));
                assertTrue(SpoilerScores.majorEvents(game, list).isEmpty());
                ArrayList<Object> videos = new ArrayList<>();
                assertFalse(SpoilerScores.addVideo(videos, new Card(game)));
                assertTrue(videos.isEmpty());
            }
            int[] cards = {1, 0};
            for (GameObj game : new GameObj[]{BEFORE, OVER}) {
                assertSame(cards, SpoilerScores.redCards(game, cards));
                assertSame(list, SpoilerScores.extraScore(game, list));
                assertTrue(SpoilerScores.addVideo(new ArrayList<>(), new Card(game)));
            }
        } finally {
            TestSettings.reset();
        }
    }

    public static final class Score {
        final double value;

        public Score(double value) {
            this.value = value;
        }
    }

    @Test
    public void aHiddenScoreIsTheAppsMissingScore() throws Exception {
        Score[] masked = (Score[]) SpoilerScores.mask(new Score[]{new Score(2), new Score(1)});
        assertEquals(2, masked.length);
        for (Score score : masked) {
            assertEquals(-1d, score.value, 0);
            assertTrue(SpoilerScores.isHidden(score));
        }
        assertFalse(SpoilerScores.isHidden(new Score(-1)));
        assertFalse(SpoilerScores.isHidden(null));
        assertArrayEquals("two reads are equal to the app", masked, SpoilerScores.mask(new Score[2]));
        assertEquals(3, SpoilerScores.mask(new Score[3]).length);
        assertTrue(SpoilerScores.bothHidden(-1, -1));
        assertFalse(SpoilerScores.bothHidden(0, -1));
        assertFalse(SpoilerScores.bothHidden(0, 0));
        assertEquals("-", SpoilerScores.scoreText(-1));
        assertEquals("3", SpoilerScores.scoreText(3));
        assertEquals("-", SpoilerScores.scoreText(Integer.valueOf(-1)));
        assertEquals("0", SpoilerScores.scoreText(Integer.valueOf(0)));
        assertEquals("null", SpoilerScores.scoreText(null));
        assertEquals("- - 2", SpoilerScores.appendScore(SpoilerScores.appendScore(new StringBuilder(), -1).append(" - "), 2).toString());
    }

    /** Match 1: teams 10 and 20 in competition 2. */
    private static boolean table(int competition, int[] teams, int[] live, Set<String> marks, boolean marked, final Integer state, boolean keepFinal, long now) {
        return SpoilerTables.hides(competition, teams, live, marked, marks, new SpoilerTables.Known() {
            @Override
            public SpoilerTables.Match match(String key) {
                return "1".equals(key) ? new SpoilerTables.Match(10, 20, 2, KICKOFF) : null;
            }

            @Override
            public Integer state(String key) {
                return state;
            }
        }, keepFinal, now);
    }

    private static final int[] WITH = {30, 20}, WITHOUT = {30, 40}, QUIET = {0, 0};

    @Test
    public void aTableHidesWhileAMarkedMatchIsPlayed() {
        assertTrue("its row is live", table(2, WITH, new int[]{0, 1}, GAME, false, null, false, LATER));
        assertFalse("another match is live", table(2, WITH, new int[]{9, 0}, GAME, false, null, false, LATER));
        assertTrue("seen live", table(2, WITH, QUIET, GAME, false, SpoilerFree.LIVE, false, LATER));
        assertTrue("not readable", table(2, WITH, QUIET, GAME, false, SpoilerFree.UNKNOWN, false, LATER));
        assertTrue("unknown competition", table(0, WITH, QUIET, GAME, false, SpoilerFree.LIVE, false, LATER));
        assertFalse("another competition", table(5, WITH, QUIET, GAME, false, SpoilerFree.LIVE, false, LATER));
        assertFalse("another group", table(2, WITHOUT, QUIET, GAME, false, SpoilerFree.LIVE, false, LATER));
        assertFalse("before kickoff", table(2, WITH, QUIET, GAME, false, SpoilerFree.NOT_STARTED, false, LATER));
        assertFalse("full time", table(2, WITH, QUIET, GAME, false, SpoilerFree.FINISHED, false, LATER));
        assertFalse("its end was never shown", table(2, WITH, QUIET, GAME, false, SpoilerFree.LIVE, false, KICKOFF + SpoilerTables.LONGEST_MATCH_MS));
        assertFalse("not marked", table(2, WITH, new int[]{0, 1}, NONE, false, SpoilerFree.LIVE, true, LATER));
    }

    @Test
    public void keepFinalKeepsTheTableHidden() {
        assertTrue(table(2, WITH, QUIET, GAME, false, SpoilerFree.FINISHED, true, LATER));
        assertTrue("not seen yet, but started", table(2, WITH, QUIET, GAME, false, null, true, LATER));
        assertFalse("before kickoff", table(2, WITH, QUIET, GAME, false, null, true, KICKOFF - 1));
        assertFalse("before kickoff", table(2, WITH, QUIET, GAME, false, SpoilerFree.NOT_STARTED, true, LATER));
    }

    @Test
    public void aMarkedCompetitionHidesItsTableWhileATeamPlays() {
        assertTrue(table(2, WITHOUT, new int[]{0, 9}, NONE, true, null, false, LATER));
        assertFalse(table(2, WITHOUT, QUIET, NONE, true, null, false, LATER));
        assertTrue(table(2, WITHOUT, QUIET, NONE, true, null, true, LATER));
    }

    @Test
    public void savedMatchesSurviveARestart() {
        SpoilerTables.Match match = SpoilerTables.Match.parse(new SpoilerTables.Match(10, 20, 2, KICKOFF).toString());
        assertEquals("10,20,2,1000000", String.valueOf(match));
        for (String damaged : new String[]{null, "", "1,2,3", "a,b,c,d"}) assertNull(SpoilerTables.Match.parse(damaged));
    }

    @Test
    public void everySurfaceHasItsOwnSwitch() {
        List<String> ids = Arrays.asList(SpoilerFree.SURFACE_FEATURES);
        assertEquals(ids.size(), new HashSet<>(ids).size());
        assertEquals("scores365.spoiler_other", ids.get(SpoilerFree.SURFACE_OTHER));
        assertEquals("scores365.spoiler_standings", ids.get(SpoilerFree.SURFACE_STANDINGS));
    }
}
