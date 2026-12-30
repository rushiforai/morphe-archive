package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;

import org.junit.Test;

public class SpoilerMarksTest {

    @Test
    public void recordsRoundTripAndRejectMalformedValues() {
        SpoilerMarks.Meta meta = new SpoilerMarks.Meta("zcDLaZ3b", "tId9", "1_8bP2bXmH", SpoilerMarks.LIVE);
        SpoilerMarks.Meta back = SpoilerMarks.decode(SpoilerMarks.encode(meta));
        assertEquals("zcDLaZ3b", back.stage);
        assertEquals("tId9", back.tournament);
        assertEquals("1_8bP2bXmH", back.template);
        assertEquals(SpoilerMarks.LIVE, back.stageType);
        assertNull(SpoilerMarks.decode(null));
        assertNull(SpoilerMarks.decode("a,b,c"));
        assertNull(SpoilerMarks.decode("a,b,c,x"));
        // An out-of-range stage type is unknown, a separator inside an id empties it.
        assertEquals(SpoilerMarks.UNKNOWN, SpoilerMarks.decode("a,b,c,9").stageType);
        assertEquals("", new SpoilerMarks.Meta("a,b", null, " t ", 1).stage);
        assertEquals("t", new SpoilerMarks.Meta("a,b", null, " t ", 1).template);
    }

    @Test
    public void mergeKeepsKnownIdsAndTakesTheNewestStageType() {
        SpoilerMarks.Meta old = new SpoilerMarks.Meta("s", "t", "", SpoilerMarks.SCHEDULED);
        SpoilerMarks.Meta merged = SpoilerMarks.merge(old, "", null, "tpl", SpoilerMarks.FINISHED);
        assertEquals("s", merged.stage);
        assertEquals("t", merged.tournament);
        assertEquals("tpl", merged.template);
        assertEquals(SpoilerMarks.FINISHED, merged.stageType);
        // An unknown new stage type keeps the old one.
        assertEquals(SpoilerMarks.FINISHED, SpoilerMarks.merge(merged, "", "", "", 0).stageType);
        assertEquals(SpoilerMarks.LIVE, SpoilerMarks.merge(null, "s", "t", "x", SpoilerMarks.LIVE).stageType);
    }

    @Test
    public void stageIdDropsTheSportPrefix() {
        assertEquals("zcDLaZ3b", SpoilerMarks.stageId("1;zcDLaZ3b"));
        assertEquals("zcDLaZ3b", SpoilerMarks.stageId("zcDLaZ3b"));
        assertEquals("", SpoilerMarks.stageId(null));
    }

    @Test
    public void theMenuPromisesOnlyWhatIsHidden() {
        assertEquals("Hide score and alerts", SpoilerMarks.menuTitle(false, true));
        assertEquals("Show score", SpoilerMarks.menuTitle(true, true));
        assertEquals("Score and alerts hidden for this match", SpoilerMarks.menuResult(true, true));
        assertEquals("Score shown again", SpoilerMarks.menuResult(false, true));
        for (boolean marked : new boolean[] {true, false}) {
            for (String text : new String[] {SpoilerMarks.menuTitle(marked, false), SpoilerMarks.menuResult(marked, false)}) {
                assertFalse(text, text.toLowerCase().contains("alert") || text.toLowerCase().contains("score "));
            }
        }
    }

    @Test
    public void markedMatchesHideUntilSeenFinishedUnlessFinalScoresStayHidden() {
        assertFalse(SpoilerMarks.hides(false, SpoilerMarks.LIVE, true));
        assertTrue(SpoilerMarks.hides(true, SpoilerMarks.UNKNOWN, false));
        assertTrue(SpoilerMarks.hides(true, SpoilerMarks.SCHEDULED, false));
        assertTrue(SpoilerMarks.hides(true, SpoilerMarks.LIVE, false));
        assertFalse(SpoilerMarks.hides(true, SpoilerMarks.FINISHED, false));
        assertTrue(SpoilerMarks.hides(true, SpoilerMarks.FINISHED, true));
    }

    @Test
    public void tablesHideWhileAMarkedMatchOfTheSameStageOrSeasonIsNotOver() {
        Set<String> marked = new HashSet<>(Arrays.asList("ev1", "ev2"));
        Map<String, String> records = new HashMap<>();
        records.put("ev1", SpoilerMarks.encode(new SpoilerMarks.Meta("1;stageA", "seasonA", "tplA", SpoilerMarks.LIVE)));
        records.put("ev2", SpoilerMarks.encode(new SpoilerMarks.Meta("stageB", "seasonB", "tplB", SpoilerMarks.FINISHED)));
        records.put("ev3", SpoilerMarks.encode(new SpoilerMarks.Meta("stageC", "seasonC", "tplC", SpoilerMarks.LIVE)));

        assertTrue(SpoilerMarks.hidesTable("stageA", null, marked, records, false));
        assertTrue(SpoilerMarks.hidesTable("otherStage", "seasonA", marked, records, false));
        // Finished: shown again, unless final scores stay hidden.
        assertFalse(SpoilerMarks.hidesTable("stageB", "seasonB", marked, records, false));
        assertTrue(SpoilerMarks.hidesTable("stageB", "seasonB", marked, records, true));
        // ev3 has a record but is not marked any more.
        assertFalse(SpoilerMarks.hidesTable("stageC", "seasonC", marked, records, true));
        // No ids, no marks, a mark without a record.
        assertFalse(SpoilerMarks.hidesTable("", null, marked, records, true));
        assertFalse(SpoilerMarks.hidesTable("stageA", "seasonA", Collections.<String>emptySet(), records, true));
        assertFalse(SpoilerMarks.hidesTable("stageA", "seasonA", Collections.singleton("ev9"), records, true));
    }
}
