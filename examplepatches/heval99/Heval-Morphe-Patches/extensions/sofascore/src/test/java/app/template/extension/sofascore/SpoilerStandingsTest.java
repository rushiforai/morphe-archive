package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.template.extension.sofascore.SpoilerStandings.MatchInfo;
import app.template.extension.sofascore.SpoilerStandings.Table;

/** Spoiler-free standings: the stored match data (old marks included) and the table rule. */
public class SpoilerStandingsTest {
    /** A map store that can refuse writes. */
    static final class MapStore implements SpoilerStandings.Store {
        final Map<String, String> entries = new HashMap<>();
        int writes;
        boolean failing;

        @Override
        public Map<String, String> load() {
            return new HashMap<>(entries);
        }

        @Override
        public boolean save(String eventId, String value) {
            writes++;
            if (failing) return false;
            if (value == null) {
                entries.remove(eventId);
            } else {
                entries.put(eventId, value);
            }
            return true;
        }
    }

    private MapStore store;

    @Before
    public void setUp() {
        store = new MapStore();
        SpoilerStandings.resetForTests(store);
    }

    @After
    public void tearDown() {
        SpoilerStandings.resetForTests(new MapStore());
    }

    // ---- Storage ----

    @Test
    public void matchInfoRoundTrips() {
        MatchInfo info = new MatchInfo(42, 38, 17, 1765800000L);
        assertEquals("42,38,17,1765800000", info.encode());
        assertEquals(info, MatchInfo.decode(info.encode()));
    }

    @Test
    public void unreadableOrMissingDataIsAnOldMark() {
        for (String value : new String[] {null, "", "42", "42,38,17", "a,b,c,d", "0,0,17,5"}) {
            assertNull(value, MatchInfo.decode(value));
        }
        // A future field appended later still reads.
        assertEquals(new MatchInfo(1, 2, 3, 4), MatchInfo.decode("1,2,3,4,extra"));
    }

    @Test
    public void oldMarksHaveNoDataUntilSeenAndThenAreFilledIn() {
        // An old mark: only the event id list knows it, nothing is stored next to it.
        assertNull(SpoilerStandings.infoOf("100"));
        SpoilerStandings.remember("100", new MatchInfo(42, 38, 17, 500L), "notstarted", 0L);
        assertEquals("42,38,17,500", store.entries.get("100"));
        assertEquals(new MatchInfo(42, 38, 17, 500L), SpoilerStandings.infoOf("100"));
    }

    @Test
    public void storedDataIsReadBackAfterARestart() {
        store.entries.put("7", "1,2,3,4");
        store.entries.put("8", "garbage");
        SpoilerStandings.resetForTests(store);
        assertEquals(new MatchInfo(1, 2, 3, 4), SpoilerStandings.infoOf("7"));
        assertNull(SpoilerStandings.infoOf("8"));
    }

    @Test
    public void unchangedDataIsNotRewrittenChangedDataIs() {
        SpoilerStandings.remember("5", new MatchInfo(1, 2, 3, 4), "inprogress", 0L);
        SpoilerStandings.remember("5", new MatchInfo(1, 2, 3, 4), "inprogress", 1L);
        assertEquals(1, store.writes);
        // A rescheduled kickoff is written again.
        SpoilerStandings.remember("5", new MatchInfo(1, 2, 3, 9), "notstarted", 2L);
        assertEquals(2, store.writes);
        assertEquals("1,2,3,9", store.entries.get("5"));
    }

    @Test
    public void aFailedWriteIsRetriedAtTheNextSighting() {
        store.failing = true;
        SpoilerStandings.remember("5", new MatchInfo(1, 2, 3, 4), null, 0L);
        // Kept in memory for the rule even though the write failed.
        assertEquals(new MatchInfo(1, 2, 3, 4), SpoilerStandings.infoOf("5"));
        store.failing = false;
        SpoilerStandings.remember("5", new MatchInfo(1, 2, 3, 4), null, 1L);
        assertEquals("1,2,3,4", store.entries.get("5"));
    }

    @Test
    public void unmarkingForgetsTheData() {
        SpoilerStandings.remember("5", new MatchInfo(1, 2, 3, 4), "inprogress", 0L);
        SpoilerStandings.forget("5");
        assertNull(SpoilerStandings.infoOf("5"));
        assertFalse(store.entries.containsKey("5"));
        assertTrue(SpoilerStandings.statusesForTests(0L).isEmpty());
    }

    /** A stand-in for Sofascore's models: only the getters SpoilerStandings reads. */
    public static final class FakeTeam {
        private final int id;

        FakeTeam(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }
    }

    public static final class FakeUniqueTournament {
        private final int id;

        FakeUniqueTournament(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }
    }

    public static final class FakeTournament {
        private final FakeUniqueTournament unique;

        FakeTournament(FakeUniqueTournament unique) {
            this.unique = unique;
        }

        public FakeUniqueTournament getUniqueTournament() {
            return unique;
        }
    }

    public static final class FakeEvent {
        public int getId() {
            return 12436870;
        }

        public FakeTeam getHomeTeam() {
            return new FakeTeam(42);
        }

        public FakeTeam getAwayTeam() {
            return new FakeTeam(38);
        }

        public FakeTournament getTournament() {
            return new FakeTournament(new FakeUniqueTournament(17));
        }

        public long getStartTimestamp() {
            return 1765800000L;
        }

        public String getStatusType() {
            return "inprogress";
        }
    }

    public static final class FakeRow {
        private final FakeTeam team;
        private final String live;

        FakeRow(int team, String live) {
            this.team = new FakeTeam(team);
            this.live = live;
        }

        public FakeTeam getTeam() {
            return team;
        }

        public String getLiveMatchWinnerCodeColumn() {
            return live;
        }
    }

    public static final class FakeTable {
        private final FakeTournament tournament;
        private final List<FakeRow> rows;

        FakeTable(Integer competition, FakeRow... rows) {
            this.tournament = competition == null ? null : new FakeTournament(new FakeUniqueTournament(competition));
            this.rows = Arrays.asList(rows);
        }

        public FakeTournament getTournament() {
            return tournament;
        }

        public List<FakeRow> getRows() {
            return rows;
        }
    }

    @Test
    public void seenEventFillsInTheDataAndTheStatus() {
        SpoilerStandings.seen("12436870", new FakeEvent());
        assertEquals(new MatchInfo(42, 38, 17, 1765800000L), SpoilerStandings.infoOf("12436870"));
        assertEquals("inprogress", SpoilerStandings.statusesForTests(System.currentTimeMillis()).get("12436870"));
    }

    @Test
    public void tableIsReadFromTheModels() throws Exception {
        Table table = SpoilerStandings.tableOf(new FakeTable(17, new FakeRow(42, "1"), new FakeRow(38, ""), new FakeRow(5, null)));
        assertEquals(Integer.valueOf(17), table.competition);
        assertEquals(new HashSet<>(Arrays.asList(42, 38, 5)), table.teams);
        assertEquals(Collections.singleton(42), table.liveTeams);
        assertNull(SpoilerStandings.tableOf(new FakeTable(null)).competition);
    }

    // ---- The rule ----

    private static final long NOW = 1_000_000L;
    private static final Set<String> NO_COMPETITIONS = Collections.emptySet();
    private static final Map<String, MatchInfo> NO_MATCHES = Collections.emptyMap();
    private static final Map<String, String> UNKNOWN = Collections.emptyMap();

    private static Map<String, MatchInfo> marked(MatchInfo info) {
        return Collections.singletonMap("1", info);
    }

    private static Map<String, String> status(String type) {
        return Collections.singletonMap("1", type);
    }

    /** Arsenal (42) - Chelsea (38) in the Premier League (17), kickoff at NOW - 3600. */
    private static final MatchInfo STARTED = new MatchInfo(42, 38, 17, NOW - 3600);
    private static final MatchInfo LATER = new MatchInfo(42, 38, 17, NOW + 86400);

    private static Table league(boolean arsenalLive) {
        return new Table(17).row(42, arsenalLive).row(38, arsenalLive).row(5, false).row(6, false);
    }

    @Test
    public void nothingMarkedShowsEveryTable() {
        assertFalse(SpoilerStandings.hidesTable(league(true), NO_MATCHES, UNKNOWN, NO_COMPETITIONS, false, NOW));
        assertFalse(SpoilerStandings.hidesTable(league(true), NO_MATCHES, UNKNOWN, NO_COMPETITIONS, true, NOW));
    }

    @Test
    public void aLiveRowOfAMarkedMatchHidesItsTable() {
        assertTrue(SpoilerStandings.hidesTable(league(true), marked(STARTED), UNKNOWN, NO_COMPETITIONS, false, NOW));
        // Even with a stale "not started" and a kickoff thought to be later (rescheduled earlier).
        assertTrue(SpoilerStandings.hidesTable(league(true), marked(LATER), status("notstarted"), NO_COMPETITIONS, false, NOW));
        // Only one team's row may carry the live column.
        Table oneLive = new Table(17).row(42, false).row(38, true);
        assertTrue(SpoilerStandings.hidesTable(oneLive, marked(STARTED), UNKNOWN, NO_COMPETITIONS, false, NOW));
    }

    @Test
    public void aMarkedMatchSeenLiveHidesItsTableWithoutTheLiveColumn() {
        for (String type : new String[] {"inprogress", "interrupted", "willcontinue", "suspended", "delayed"}) {
            assertTrue(type, SpoilerStandings.hidesTable(league(false), marked(STARTED), status(type), NO_COMPETITIONS, false, NOW));
        }
    }

    @Test
    public void notLiveAndNotKeptFinalShowsTheTable() {
        assertFalse(SpoilerStandings.hidesTable(league(false), marked(STARTED), UNKNOWN, NO_COMPETITIONS, false, NOW));
        assertFalse(SpoilerStandings.hidesTable(league(false), marked(LATER), status("notstarted"), NO_COMPETITIONS, false, NOW));
        assertFalse(SpoilerStandings.hidesTable(league(false), marked(STARTED), status("postponed"), NO_COMPETITIONS, false, NOW));
    }

    @Test
    public void fullTimeRevealsUnlessFinalScoresStayHidden() {
        // Finished: the live column of a team's later match does not matter either.
        assertFalse(SpoilerStandings.hidesTable(league(true), marked(STARTED), status("finished"), NO_COMPETITIONS, false, NOW));
        assertTrue(SpoilerStandings.hidesTable(league(false), marked(STARTED), status("finished"), NO_COMPETITIONS, true, NOW));
    }

    @Test
    public void keptFinalHidesFromKickoffOnButNotBefore() {
        // Status unknown (not seen since a restart) after kickoff: the table may carry the result.
        assertTrue(SpoilerStandings.hidesTable(league(false), marked(STARTED), UNKNOWN, NO_COMPETITIONS, true, NOW));
        // Unknown kickoff counts as started.
        assertTrue(SpoilerStandings.hidesTable(league(false), marked(new MatchInfo(42, 38, 17, 0)), UNKNOWN, NO_COMPETITIONS, true, NOW));
        // Known not to have started yet.
        assertFalse(SpoilerStandings.hidesTable(league(false), marked(LATER), UNKNOWN, NO_COMPETITIONS, true, NOW));
        assertFalse(SpoilerStandings.hidesTable(league(false), marked(LATER), status("notstarted"), NO_COMPETITIONS, true, NOW));
    }

    @Test
    public void otherCompetitionsAndOtherTeamsAreLeftAlone() {
        // The same teams live in another competition's table: a different match.
        Table cup = new Table(7).row(42, true).row(38, true);
        assertFalse(SpoilerStandings.hidesTable(cup, marked(STARTED), status("inprogress"), NO_COMPETITIONS, true, NOW));
        // A group of the same competition without either team.
        Table otherGroup = new Table(17).row(5, true).row(6, true);
        assertFalse(SpoilerStandings.hidesTable(otherGroup, marked(STARTED), status("inprogress"), NO_COMPETITIONS, true, NOW));
    }

    @Test
    public void unknownCompetitionsAreMatchedByTeamOnly() {
        Table unknown = new Table(null).row(42, true).row(5, false);
        assertTrue(SpoilerStandings.hidesTable(unknown, marked(STARTED), UNKNOWN, NO_COMPETITIONS, false, NOW));
        Table unknownMatch = league(true);
        assertTrue(SpoilerStandings.hidesTable(unknownMatch, marked(new MatchInfo(42, 38, 0, 0)), UNKNOWN, NO_COMPETITIONS, false, NOW));
    }

    @Test
    public void aMarkedCompetitionHidesWhileAnyRowIsLive() {
        Set<String> premierLeague = Collections.singleton("17");
        assertTrue(SpoilerStandings.hidesTable(new Table(17).row(5, true).row(6, false), NO_MATCHES, UNKNOWN, premierLeague, false, NOW));
        assertFalse(SpoilerStandings.hidesTable(new Table(17).row(5, false), NO_MATCHES, UNKNOWN, premierLeague, false, NOW));
        assertFalse(SpoilerStandings.hidesTable(new Table(7).row(5, true), NO_MATCHES, UNKNOWN, premierLeague, false, NOW));
        // An unknown competition could be the marked one.
        assertTrue(SpoilerStandings.hidesTable(new Table(null).row(5, true), NO_MATCHES, UNKNOWN, premierLeague, false, NOW));
        // Final scores kept hidden: the table always carries finished results of the competition.
        assertTrue(SpoilerStandings.hidesTable(new Table(17).row(5, false), NO_MATCHES, UNKNOWN, premierLeague, true, NOW));
        assertFalse(SpoilerStandings.hidesTable(new Table(7).row(5, false), NO_MATCHES, UNKNOWN, premierLeague, true, NOW));
    }

    @Test
    public void liveObservationsGoStaleFinalOnesDoNot() {
        long hour = 3600_000L;
        SpoilerStandings.Observation live = new SpoilerStandings.Observation("inprogress", 0L);
        assertEquals("inprogress", SpoilerStandings.freshStatus(live, SpoilerStandings.LIVE_OBSERVATION_HOURS * hour));
        assertNull(SpoilerStandings.freshStatus(live, SpoilerStandings.LIVE_OBSERVATION_HOURS * hour + 1));
        SpoilerStandings.Observation finished = new SpoilerStandings.Observation("finished", 0L);
        assertEquals("finished", SpoilerStandings.freshStatus(finished, 1000 * hour));
        assertNull(SpoilerStandings.freshStatus(null, 0L));
    }

    // ---- The list filter ----

    @Test
    public void filterKeepsTheStockListWhenNothingHides() {
        List<String> tables = Arrays.asList("a", "b");
        assertSame(tables, SpoilerStandings.filter(tables, table -> false));
    }

    @Test
    public void filterDropsHiddenTablesInANewList() {
        List<String> tables = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<?> kept = SpoilerStandings.filter(tables, "b"::equals);
        assertNotSame(tables, kept);
        assertEquals(Arrays.asList("a", "c"), kept);
        assertEquals(Arrays.asList("a", "b", "c"), tables);
        assertEquals(Collections.emptyList(), SpoilerStandings.filter(tables, table -> true));
    }

    @Test
    public void standingsPassesNullAndEmptyLists() {
        assertNull(SpoilerStandings.standings(null, null));
        List<Object> empty = new ArrayList<>();
        assertSame(empty, SpoilerStandings.standings(empty, null));
        assertNull(SpoilerStandings.cupTrees(null, null));
        assertSame(empty, SpoilerStandings.cupTrees(empty, null));
    }

    // ---- Knockout trees ----

    private static SpoilerStandings.Block block(boolean live, int[] events, int... teams) {
        SpoilerStandings.Block block = new SpoilerStandings.Block();
        block.live = live;
        for (int event : events) block.events.add(event);
        for (int team : teams) block.teams.add(team);
        return block;
    }

    /** Marked match "1" (Arsenal 42 - Chelsea 38), with or without stored data and status. */
    private static SpoilerStandings.Marks matchMarks(MatchInfo info, String status, boolean keepFinal) {
        return SpoilerStandings.marksForTests(Collections.singleton("1"), info == null ? NO_MATCHES : marked(info),
            status == null ? UNKNOWN : status(status), NO_COMPETITIONS, keepFinal, NOW);
    }

    private static final Map<Integer, Integer> NO_EVENTS_SEEN = Collections.emptyMap();

    @Test
    public void aLiveTieOfAMarkedMatchHidesTheTree() {
        // Found by event id (an old mark without stored data too) and by both teams.
        List<SpoilerStandings.Block> byId = Arrays.asList(block(true, new int[] {1}, 42, 38), block(false, new int[] {9}, 5, 6));
        assertTrue(SpoilerStandings.hidesTree(byId, matchMarks(null, null, false), NO_EVENTS_SEEN));
        List<SpoilerStandings.Block> byTeams = Arrays.asList(block(true, new int[] {77}, 42, 38));
        assertTrue(SpoilerStandings.hidesTree(byTeams, matchMarks(STARTED, null, false), NO_EVENTS_SEEN));
        // Seen live, the tie not flagged yet.
        assertTrue(SpoilerStandings.hidesTree(Arrays.asList(block(false, new int[] {1}, 42, 38)), matchMarks(STARTED, "inprogress", false), NO_EVENTS_SEEN));
    }

    @Test
    public void treesWithoutTheMarkedTieAreLeftAlone() {
        // Another live tie; one team only (a different tie of Arsenal).
        List<SpoilerStandings.Block> other = Arrays.asList(block(true, new int[] {9}, 5, 6), block(true, new int[] {10}, 42, 7));
        assertFalse(SpoilerStandings.hidesTree(other, matchMarks(STARTED, "inprogress", true), NO_EVENTS_SEEN));
    }

    @Test
    public void treeFullTimeRevealsUnlessFinalScoresStayHidden() {
        List<SpoilerStandings.Block> tree = Arrays.asList(block(false, new int[] {1}, 42, 38));
        assertFalse(SpoilerStandings.hidesTree(tree, matchMarks(STARTED, "finished", false), NO_EVENTS_SEEN));
        assertTrue(SpoilerStandings.hidesTree(tree, matchMarks(STARTED, "finished", true), NO_EVENTS_SEEN));
        // Not live, not finished: shown, but with final scores kept hidden it hides from kick-off on.
        assertFalse(SpoilerStandings.hidesTree(tree, matchMarks(STARTED, null, false), NO_EVENTS_SEEN));
        assertTrue(SpoilerStandings.hidesTree(tree, matchMarks(STARTED, null, true), NO_EVENTS_SEEN));
        assertTrue(SpoilerStandings.hidesTree(tree, matchMarks(null, null, true), NO_EVENTS_SEEN));
        assertFalse(SpoilerStandings.hidesTree(tree, matchMarks(LATER, "notstarted", true), NO_EVENTS_SEEN));
    }

    @Test
    public void aMarkedCompetitionsTreeHidesWhileAnyTieIsLive() {
        Set<String> cup = Collections.singleton("17");
        SpoilerStandings.Marks marks = SpoilerStandings.marksForTests(Collections.<String>emptySet(), NO_MATCHES, UNKNOWN, cup, false, NOW);
        SpoilerStandings.Marks kept = SpoilerStandings.marksForTests(Collections.<String>emptySet(), NO_MATCHES, UNKNOWN, cup, true, NOW);
        List<SpoilerStandings.Block> live = Arrays.asList(block(true, new int[] {9}, 5, 6), block(false, new int[] {10}, 7, 8));
        List<SpoilerStandings.Block> quiet = Arrays.asList(block(false, new int[] {9}, 5, 6));
        Map<Integer, Integer> seenInCup = Collections.singletonMap(9, 17);
        Map<Integer, Integer> seenElsewhere = Collections.singletonMap(9, 7);
        assertTrue(SpoilerStandings.hidesTree(live, marks, seenInCup));
        assertFalse(SpoilerStandings.hidesTree(quiet, marks, seenInCup));
        assertFalse(SpoilerStandings.hidesTree(live, marks, seenElsewhere));
        // Competition unknown (no event of it seen): it could be the marked one.
        assertTrue(SpoilerStandings.hidesTree(live, marks, NO_EVENTS_SEEN));
        assertFalse(SpoilerStandings.hidesTree(quiet, marks, NO_EVENTS_SEEN));
        // Final scores kept hidden: always, unless the tree is known to be another competition's.
        assertTrue(SpoilerStandings.hidesTree(quiet, kept, seenInCup));
        assertTrue(SpoilerStandings.hidesTree(quiet, kept, NO_EVENTS_SEEN));
        assertFalse(SpoilerStandings.hidesTree(quiet, kept, seenElsewhere));
    }

    public static final class FakeParticipant {
        private final FakeTeam team;

        FakeParticipant(int team) {
            this.team = new FakeTeam(team);
        }

        public FakeTeam getTeam() {
            return team;
        }
    }

    public static final class FakeBlock {
        public List<Integer> getEvents() {
            return Arrays.asList(1, 2);
        }

        public List<FakeParticipant> getParticipants() {
            return Arrays.asList(new FakeParticipant(42), new FakeParticipant(38));
        }

        public boolean getEventInProgress() {
            return true;
        }
    }

    public static final class FakeRound {
        public List<FakeBlock> getBlocks() {
            return Collections.singletonList(new FakeBlock());
        }
    }

    public static final class FakeCupTree {
        public List<FakeRound> getRounds() {
            return Collections.singletonList(new FakeRound());
        }
    }

    @Test
    public void treeIsReadFromTheModels() throws Exception {
        List<SpoilerStandings.Block> blocks = SpoilerStandings.blocksOf(new FakeCupTree());
        assertEquals(1, blocks.size());
        assertEquals(new HashSet<>(Arrays.asList(1, 2)), blocks.get(0).events);
        assertEquals(new HashSet<>(Arrays.asList(42, 38)), blocks.get(0).teams);
        assertTrue(blocks.get(0).live);
    }
}
