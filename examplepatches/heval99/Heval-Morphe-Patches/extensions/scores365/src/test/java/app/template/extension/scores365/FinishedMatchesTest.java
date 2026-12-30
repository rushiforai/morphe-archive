package app.template.extension.scores365;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class FinishedMatchesTest {
    /** Today at noon, so the hours around it are on the same day. */
    private static final long NOW = at(2026, Calendar.DECEMBER, 24, 12);
    private static final Date TODAY = new Date(at(2026, Calendar.DECEMBER, 24, 1));

    /** In the app a list item holds its match; without the patch gameOf answers the item itself. */
    public static final class Game {
        private final boolean finished, abnormal;
        private final Date start;
        public boolean showInHalfExpandedMode;

        Game(boolean finished, boolean abnormal, Date start) {
            this.finished = finished;
            this.abnormal = abnormal;
            this.start = start;
        }

        Game marked() {
            showInHalfExpandedMode = true;
            return this;
        }

        public boolean isFinished() {
            return finished;
        }

        public boolean isAbnormal() {
            return abnormal;
        }

        public Date getSTime() {
            return start;
        }
    }

    public static final class Competition {
        private final boolean half;
        private final int games;

        Competition(boolean half, int games) {
            this.half = half;
            this.games = games;
        }

        public boolean isHalfExpanded() {
            return half;
        }

        public int getGamesCount() {
            return games;
        }
    }

    private static long at(int year, int month, int day, int hour) {
        Calendar time = Calendar.getInstance();
        time.clear();
        time.set(year, month, day, hour, 0);
        return time.getTimeInMillis();
    }

    private static Game over() {
        return new Game(true, false, TODAY);
    }

    private static Game live() {
        return new Game(false, false, TODAY);
    }

    @Test
    public void onlyTodaysPlayedMatchesAreOver() throws Exception {
        assertTrue(FinishedMatches.finishedToday(over(), NOW));
        assertFalse(FinishedMatches.finishedToday(live(), NOW));
        assertFalse("postponed or cancelled", FinishedMatches.finishedToday(new Game(true, true, TODAY), NOW));
        assertFalse("yesterday", FinishedMatches.finishedToday(new Game(true, false, new Date(at(2026, Calendar.DECEMBER, 23, 23))), NOW));
        assertFalse("a year ago", FinishedMatches.finishedToday(new Game(true, false, new Date(at(2025, Calendar.DECEMBER, 24, 12))), NOW));
        assertFalse("no start", FinishedMatches.finishedToday(new Game(true, false, null), NOW));
        assertFalse(FinishedMatches.finishedToday(null, NOW));
    }

    @Test
    public void finishedMatchesLeaveTheList() throws Exception {
        Game live = live();
        List<?> items = Arrays.asList(over(), live, over());
        assertEquals(Collections.singletonList(live), FinishedMatches.withoutFinished(items, new Competition(false, 3), false, NOW));
        List<?> nothingOver = Arrays.asList(live(), live());
        assertSame(nothingOver, FinishedMatches.withoutFinished(nothingOver, new Competition(false, 2), false, NOW));
        assertTrue(FinishedMatches.withoutFinished(Arrays.asList(over(), over()), new Competition(false, 2), true, NOW).isEmpty());
        assertTrue(FinishedMatches.withoutFinished(Collections.singletonList(over()), null, true, NOW).isEmpty());
    }

    /** Such a competition shows its marked matches and a "show all" row; an empty list would take both away. */
    @Test
    public void aHalfExpandedCompetitionWithMoreMatchesStays() throws Exception {
        Competition half = new Competition(true, 2);
        Game later = live();
        List<?> items = Arrays.asList(over().marked(), later);
        assertSame(items, FinishedMatches.withoutFinished(items, half, true, NOW));
        assertEquals("only the popular section is half expanded", Collections.singletonList(later),
                FinishedMatches.withoutFinished(items, half, false, NOW));
        Game marked = live().marked();
        assertEquals(Collections.singletonList(marked), FinishedMatches.withoutFinished(Arrays.asList(over().marked(), marked), half, true, NOW));
        List<?> partlyLoaded = Collections.singletonList(over().marked());
        assertSame("the rest is not loaded yet", partlyLoaded, FinishedMatches.withoutFinished(partlyLoaded, half, true, NOW));
    }

    @Test
    public void withoutTheSwitchTheListIsStock() {
        List<?> items = Collections.singletonList(over());
        assertSame(items, FinishedMatches.filter(items, null, null));
    }
}
