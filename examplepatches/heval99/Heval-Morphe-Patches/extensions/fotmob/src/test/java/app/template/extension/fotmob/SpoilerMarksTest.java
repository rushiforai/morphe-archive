package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

// League tables of Spoiler-free mode: the live-match rule, the side record kept with each marked
// match (codec, migration of old marks by merge) and the "Keep final scores hidden" rule, plus the
// helpers' stock paths. The hidden path of the helpers needs the settings engine (Android), so it is
// checked by the smoke test's bytecode asserts.
public class SpoilerMarksTest {

    /** A LeagueTable as the unpatched FotMobModels names it (each key stands for the field of its name). */
    @SuppressWarnings("unused")
    private static final class FakeLeagueTable {
        private final int id = 47;
        private final List<Object> tables = new ArrayList<>(Collections.singletonList(new Object()));
        private final Object table1 = new Object();
        private final Object table2 = null;
    }

    @Before
    public void reset() {
        SpoilerFailures.reset();
    }

    @Test
    public void liveMarkedMatchHidesTheTableUntilFullTime() {
        assertTrue(SpoilerRules.hidesTable(true, "SecondHalf", false));
        assertTrue(SpoilerRules.hidesTable(true, "Pause", false));
        // After 90 minutes, before extra time: still live.
        assertTrue(SpoilerRules.hidesTable(true, "After90Minutes", false));
        assertFalse(SpoilerRules.hidesTable(true, "Finished", false));
        assertTrue(SpoilerRules.hidesTable(true, "Finished", true));
        assertFalse(SpoilerRules.hidesTable(false, "SecondHalf", true));
    }

    @Test
    public void tableStaysForAMatchThatHasNotKickedOff() {
        assertFalse(SpoilerRules.hidesTable(true, "NotStarted", true));
        assertFalse(SpoilerRules.hidesTable(true, "Postponed", false));
        assertFalse(SpoilerRules.hidesTable(true, "KickOffDelayed", true));
    }

    @Test
    public void unknownStatusOfARunningMatchHidesTheTable() {
        // The table lists only running matches: unknown counts as live (unlike the match page tabs).
        assertTrue(SpoilerRules.hidesTable(true, null, false));
        assertFalse(SpoilerRules.hidesTabs(true, null, false));
    }

    @Test
    public void recordRoundTripsAndRejectsMalformedValues() {
        SpoilerMarks.Meta meta = SpoilerMarks.decode(SpoilerMarks.encode(new SpoilerMarks.Meta(47, 0, 1765800000000L)));
        assertEquals(47, meta.league);
        assertEquals(0, meta.parent);
        assertEquals(1765800000000L, meta.kickoff);
        assertNull(SpoilerMarks.decode(null));
        assertNull(SpoilerMarks.decode(""));
        assertNull(SpoilerMarks.decode("47"));
        assertNull(SpoilerMarks.decode("47,x,0"));
        assertNull(SpoilerMarks.decode("1,2,3,4"));
        // Negative values are clamped to "unknown".
        assertEquals(0, SpoilerMarks.decode("-5,-1,-9").league);
    }

    @Test
    public void mergeFillsAnOldMarkAndKeepsWhatIsKnown() {
        // An old mark (no record) gets the league seen later.
        SpoilerMarks.Meta first = SpoilerMarks.merge(null, 47, 0, 0L);
        assertEquals("47,0,0", SpoilerMarks.encode(first));
        // The match page's Match adds the parent and the kickoff; a later Match without a league keeps them.
        SpoilerMarks.Meta second = SpoilerMarks.merge(first, 0, 9, 1000L);
        assertEquals("47,9,1000", SpoilerMarks.encode(second));
        assertEquals("47,9,1000", SpoilerMarks.encode(SpoilerMarks.merge(second, 0, 0, 0L)));
        // A moved kickoff (postponed) replaces the old one; a known league is not overwritten.
        assertEquals("47,9,2000", SpoilerMarks.encode(SpoilerMarks.merge(second, 55, 0, 2000L)));
    }

    @Test
    public void keepFinalHidesTheTableOfAMarkedMatchOnceItKickedOff() {
        Set<String> marked = new HashSet<>(Arrays.asList("100", "200"));
        Map<String, String> records = new HashMap<>();
        records.put("100", "47,0,5000");
        records.put("200", "77,87,0");
        assertFalse("before kickoff", SpoilerMarks.keepsTableHidden(47, marked, records, 4999L));
        assertTrue("at kickoff", SpoilerMarks.keepsTableHidden(47, marked, records, 5000L));
        assertTrue("after full time", SpoilerMarks.keepsTableHidden(47, marked, records, 99999L));
        // By the parent league too; an unknown kickoff counts as kicked off.
        assertTrue(SpoilerMarks.keepsTableHidden(87, marked, records, 0L));
        assertFalse("another league", SpoilerMarks.keepsTableHidden(42, marked, records, 99999L));
    }

    @Test
    public void keepFinalSkipsUnmarkedAndUnknownRecords() {
        Map<String, String> records = new HashMap<>();
        records.put("100", "47,0,0");
        // Un-marked in Patch settings: its stale record does not count.
        assertFalse(SpoilerMarks.keepsTableHidden(47, Collections.singleton("300"), records, 1L));
        // A marked match without a record yet (old mark) cannot be placed in a league.
        records.put("300", "garbage");
        assertFalse(SpoilerMarks.keepsTableHidden(47, Collections.singleton("300"), records, 1L));
        assertFalse(SpoilerMarks.keepsTableHidden(0, Collections.singleton("100"), records, 1L));
        assertFalse(SpoilerMarks.keepsTableHidden(47, null, records, 1L));
        assertFalse(SpoilerMarks.keepsTableHidden(47, Collections.singleton("100"), null, 1L));
    }

    @Test
    public void tableReadsPassTheStockValuesWhenNothingIsHidden() throws Exception {
        FakeLeagueTable table = new FakeLeagueTable();
        assertSame(table.tables, SpoilerFree.leagueTables(table));
        assertSame(table.table1, SpoilerFree.leagueTable1(table));
        assertNull(SpoilerFree.leagueTable2(table));
        assertFalse(SpoilerFree.hidesLeagueTable(table));
        assertFalse(SpoilerFree.hidesLeagueTable(null));
    }

    @Test
    public void tableReadOfANullLeagueTableThrowsLikeTheStockRead() throws Exception {
        try {
            SpoilerFree.leagueTables(null);
            fail("expected a NullPointerException");
        } catch (NullPointerException expected) {
            // The replaced iget-object throws the same.
        }
    }

    @Test
    public void onlyFotMobTablesHaveLiveMatches() throws Exception {
        assertTrue(SpoilerFree.liveMatches(null).isEmpty());
        assertTrue(SpoilerFree.liveMatches(new FakeLeagueTable()).isEmpty());
    }
}
