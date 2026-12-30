package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.template.extension.hevalcontrols.SettingsOn;

/** The surfaces found by the audit of 2026-12-26: a marked competition's alerts, the shared text, the full-time alert. */
public class SpoilerGapsTest {
    /** The match of {@link SpoilerStandingsTest.FakeEvent}: live, of competition 17. */
    private static final String MATCH = "12436870";
    private final SpoilerStandingsTest.FakeEvent live = new SpoilerStandingsTest.FakeEvent();
    private String file = "";

    private void newProcess() {
        SpoilerStandings.resetForTests(new SpoilerStandingsTest.MapStore());
        SpoilerStandings.competitionsForTests(new EventCompetitions(new EventCompetitions.Disk() {
            @Override
            public String load() {
                return file;
            }

            @Override
            public boolean save(String text) {
                file = text;
                return true;
            }
        }, new EventCompetitions.Later() {
            @Override
            public void run(Runnable task) {
                task.run();
            }
        }));
    }

    @Before
    public void setUp() {
        newProcess();
    }

    @After
    public void tearDown() {
        SettingsOn.reset();
        file = "";
        newProcess();
    }

    private static void mark(String list, String id) {
        SettingsOn.start(list, Collections.singleton(id), SpoilerFree.FEATURE_ID, SpoilerFree.MATCH_PAGE);
    }

    private static String push(String icon) {
        return "{\"icon\":\"" + icon + "\",\"open\":{\"target\":\"details\",\"id\":" + MATCH + "}}";
    }

    private static final SpoilerFree.Marks MARKS = new SpoilerFree.Marks() {
        @Override
        public boolean isMatchMarked(String eventId) {
            return SpoilerFree.isInMarkedCompetition(eventId);
        }
    };

    @Test
    public void aMarkedCompetitionBlocksTheAlertsOfTheMatchesTheAppHasShown() {
        mark(SpoilerFree.COMPETITIONS, "17");
        assertFalse("a match never shown", SpoilerFree.blocksPush(push("football_current_score"), MARKS, false));
        SpoilerStandings.noteCompetition(live);
        newProcess(); // an alert often starts a new one
        assertTrue(SpoilerFree.blocksPush(push("football_current_score"), MARKS, false));
        assertFalse("the result may show", SpoilerFree.blocksPush(push("finish"), MARKS, false));
        assertTrue(SpoilerFree.blocksPush(push("finish"), MARKS, true));
    }

    @Test
    public void matchesShownBeforeTheMarkCountToo() {
        mark(SpoilerFree.COMPETITIONS, "8");
        SpoilerStandings.noteCompetition(live);
        assertFalse(SpoilerFree.isInMarkedCompetition(MATCH));
        mark(SpoilerFree.COMPETITIONS, "17");
        SpoilerStandings.keepCompetition("17");
        assertTrue(SpoilerFree.isInMarkedCompetition(MATCH));
        newProcess();
        assertTrue(SpoilerFree.isInMarkedCompetition(MATCH));
    }

    @Test
    public void unmarkingTheCompetitionLetsItsAlertsThrough() {
        mark(SpoilerFree.COMPETITIONS, "17");
        SpoilerStandings.noteCompetition(live);
        mark(SpoilerFree.COMPETITIONS, "8");
        assertFalse(SpoilerFree.isInMarkedCompetition(MATCH));
        SettingsOn.reset();
        assertFalse(SpoilerFree.isInMarkedCompetition(MATCH));
    }

    @Test
    public void theFullTimeAlertOfAMarkedMatchEndsItsLiveStatus() {
        mark(SpoilerFree.MATCHES, MATCH);
        SpoilerStandings.seen(MATCH, live);
        long now = System.currentTimeMillis();
        assertEquals("inprogress", SpoilerStandings.statusesForTests(now).get(MATCH));
        SpoilerFree.noteFinished(push("football_current_score"));
        assertEquals("inprogress", SpoilerStandings.statusesForTests(now).get(MATCH));
        SpoilerFree.noteFinished(push("finish"));
        assertEquals("finished", SpoilerStandings.statusesForTests(now).get(MATCH));
        // The teams stored next to the mark stay.
        assertEquals(42, SpoilerStandings.infoOf(MATCH).home);
    }

    @Test
    public void onlyTheFullTimeAlertOfAMatchCounts() {
        assertEquals(MATCH, SpoilerFree.finishedMatch(push("finish")));
        assertNull(SpoilerFree.finishedMatch(push("halftime")));
        assertNull(SpoilerFree.finishedMatch("{\"icon\":\"finish\",\"open\":{\"target\":\"team\",\"id\":1}}"));
        assertNull(SpoilerFree.finishedMatch("{\"title\":\"finish\"}"));
        assertNull(SpoilerFree.finishedMatch("finish"));
        assertNull(SpoilerFree.finishedMatch(null));
        SpoilerFree.noteFinished(push("finish")); // not marked: nothing is kept
        assertTrue(SpoilerStandings.statusesForTests(0).isEmpty());
    }

    @Test
    public void theSharedTextLeavesTheScoreOfAHiddenMatchOut() {
        assertFalse(SpoilerFree.sharesNoScore(false, live));
        assertTrue(SpoilerFree.sharesNoScore(true, live));
        assertFalse(SpoilerFree.sharesNoScore(false, null));
        mark(SpoilerFree.MATCHES, MATCH);
        assertTrue(SpoilerFree.sharesNoScore(false, live));
        mark(SpoilerFree.COMPETITIONS, "17");
        assertTrue(SpoilerFree.sharesNoScore(false, live));
        mark(SpoilerFree.MATCHES, "1");
        assertFalse(SpoilerFree.sharesNoScore(false, live));
    }

    @Test
    public void theCalendarAndTheFeedCardsLeaveTheScoreOfAHiddenMatchOut() {
        Integer score = 2;
        assertEquals(score, SpoilerFree.listScore(live, score));
        SettingsOn.start(SpoilerFree.MATCHES, Collections.singleton(MATCH), SpoilerFree.FEATURE_ID, SpoilerFree.LISTS);
        assertNull(SpoilerFree.listScore(live, score));
        assertNull(SpoilerFree.listScore(live, null));
        SettingsOn.start(SpoilerFree.COMPETITIONS, Collections.singleton("17"), SpoilerFree.FEATURE_ID, SpoilerFree.LISTS);
        assertNull(SpoilerFree.listScore(live, score));
        SettingsOn.start(SpoilerFree.MATCHES, Collections.singleton("1"), SpoilerFree.FEATURE_ID, SpoilerFree.LISTS);
        assertEquals("another match", score, SpoilerFree.listScore(live, score));
        mark(SpoilerFree.MATCHES, MATCH);
        assertEquals("the lists switch is off", score, SpoilerFree.listScore(live, score));
    }

    @Test
    public void theMatchCardIsMaskedOnceTheMatchIsPlayed() {
        for (String type : new String[] {"inprogress", "finished", "suspended", "interrupted", "willcontinue", null}) {
            assertTrue(type, SpoilerFree.cardShowsResult(type));
        }
        for (String type : new String[] {"notstarted", "postponed", "canceled"}) assertFalse(type, SpoilerFree.cardShowsResult(type));
        SpoilerFree.maskFeaturedMatch(null, live);
        SpoilerFree.maskFeaturedMatch(new Object(), live);
    }
}
