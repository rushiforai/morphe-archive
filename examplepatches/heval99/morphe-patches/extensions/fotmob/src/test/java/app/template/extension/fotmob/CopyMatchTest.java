package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

/** What Copy match details writes, and the filter Hide in line-ups leaves alone. */
public class CopyMatchTest {
    private enum Filter { MATCH, TOTW }

    static final class Page {
        static String shared;
        String match;
        Integer first, second;
    }

    @Test
    public void noScoreBeforeKickOffOrWhileHidden() {
        assertEquals("2-1", CopyMatch.score("Finished", 2, 1, false));
        assertEquals("0-0", CopyMatch.score("FirstHalf", 0, 0, false));
        assertNull(CopyMatch.score("Finished", 2, 1, true));
        for (String status : new String[] {"NotStarted", "Postponed", "Cancelled", "ToBeFinished", "KickOffDelayed", null}) {
            assertNull(status, CopyMatch.score(status, 0, 0, false));
        }
        assertNull(CopyMatch.score("Finished", -1, 0, false));
        assertNull(CopyMatch.score("Finished", null, 0, false));
    }

    @Test
    public void link() {
        assertEquals("https://www.fotmob.com/match/4813374", CopyMatch.url("4813374"));
        assertNull(CopyMatch.url(" "));
        assertNull(CopyMatch.url(null));
    }

    @Test
    public void aFieldIsOnlyTakenWhenItsTypeIsUnique() {
        assertEquals("match", CopyMatch.only(Page.class, "java.lang.String").getName());
        for (String type : new String[] {"java.lang.Integer", "java.lang.Double"}) {
            try {
                CopyMatch.only(Page.class, type);
                fail(type);
            } catch (IllegalStateException expected) {
                // expected
            }
        }
    }

    @Test
    public void theTeamOfTheWeekKeepsItsRatings() {
        assertTrue(LineUps.isTeamOfTheWeek(Filter.TOTW));
        assertFalse(LineUps.isTeamOfTheWeek(Filter.MATCH));
        assertFalse(LineUps.isTeamOfTheWeek(null));
    }
}
