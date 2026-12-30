package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;

import app.template.extension.hevalcontrols.QuietHours;

/** The pure rules of the 2026-12-24 features: clock texts, list filters, match details and alert groups. */
public class MatchRulesTest {
    private static final int DAY = 1, MONTH = 2, YEAR = 3;

    @Test
    public void twelveHourTimeIsShortAndCoversMidnightAndNoon() {
        assertEquals("12:05 AM", ClockText.twelveHours(0, 5));
        assertEquals("9:30 AM", ClockText.twelveHours(9, 30));
        assertEquals("12:00 PM", ClockText.twelveHours(12, 0));
        assertEquals("8:45 PM", ClockText.twelveHours(20, 45));
        assertEquals("11:59 PM", ClockText.twelveHours(23, 59));
    }

    @Test
    public void datesFollowTheOrderWithAndWithoutTheYear() {
        assertEquals("31/12/2026", ClockText.ordered(DAY, 31, 12, 2026));
        assertEquals("12/31/2026", ClockText.ordered(MONTH, 31, 12, 2026));
        assertEquals("2026-12-31", ClockText.ordered(YEAR, 31, 12, 2026));
        assertEquals("01/02", ClockText.ordered(DAY, 1, 2, 0));
        assertEquals("02/01", ClockText.ordered(MONTH, 1, 2, 0));
        assertEquals("02-01", ClockText.ordered(YEAR, 1, 2, 0));
        assertNull("no option picked is stock", ClockText.ordered(0, 1, 2, 2026));
    }

    @Test
    public void onlyKnownResultsCountAsPlayed() {
        for (int stage : new int[] {3, 8, 9, 10, 11, 54}) assertTrue("stage " + stage, MatchInfo.isPlayed(3, stage));
        // Postponed, cancelled, interrupted, abandoned, after day 1, unknown.
        for (int stage : new int[] {4, 5, 36, 37, 57, 0, 999}) assertFalse("stage " + stage, MatchInfo.isPlayed(3, stage));
        assertFalse("live", MatchInfo.isPlayed(2, 3));
        assertFalse("scheduled", MatchInfo.isPlayed(1, 3));
    }

    @Test
    public void todayGoesByTheLocalDay() {
        TimeZone copenhagen = TimeZone.getTimeZone("Europe/Copenhagen");
        long now = 1798156800000L; // 2026-12-25 00:00 UTC, 01:00 in Copenhagen.
        int now32 = (int) (now / 1000);
        assertTrue(MatchInfo.sameDay(now32 - 30 * 60, now, copenhagen)); // 00:30 the same day.
        assertFalse(MatchInfo.sameDay(now32 - 2 * 3600, now, copenhagen)); // 23:00 the day before.
        assertFalse("same instant, other zone", MatchInfo.sameDay(now32 - 30 * 60, now, TimeZone.getTimeZone("UTC")));
        assertFalse("no kick-off", MatchInfo.sameDay(0, now, copenhagen));
        assertFalse("a year earlier", MatchInfo.sameDay(now32 - 365 * 86400, now, copenhagen));
    }

    private static List<Object> apply(boolean neverEmpty, int... verdicts) {
        ArrayList<Object> events = new ArrayList<>();
        byte[] bytes = new byte[verdicts.length];
        for (int i = 0; i < verdicts.length; i++) {
            events.add(i);
            bytes[i] = (byte) verdicts[i];
        }
        CompetitionFilter.apply(events, bytes, neverEmpty);
        return events;
    }

    @Test
    public void hiddenMatchesLeaveButTheMainListIsNeverEmptied() {
        int keep = CompetitionFilter.KEEP, finished = CompetitionFilter.FINISHED, hidden = CompetitionFilter.HIDDEN;
        assertEquals(Arrays.<Object>asList(0, 3), apply(true, keep, hidden, finished, keep));
        assertEquals("nothing to drop", Arrays.<Object>asList(0, 1), apply(true, keep, keep));
        assertEquals("finished matches stay when nothing else is left", Arrays.<Object>asList(0, 2), apply(true, finished, hidden, finished));
        assertEquals("all hidden, main list", Arrays.<Object>asList(0, 1), apply(true, hidden, hidden));
        assertEquals("all hidden, a match list", new ArrayList<>(), apply(false, hidden, hidden));
        assertEquals("only finished, a match list", Arrays.<Object>asList(0), apply(false, finished));
    }

    @Test
    public void aCompetitionHiddenWithItsGroupIsNotOfferedForHiding() {
        assertEquals("Hide this competition", CompetitionFilter.menuTitle(false, false));
        assertEquals("Show this competition", CompetitionFilter.menuTitle(false, true));
        for (boolean picked : new boolean[] {true, false}) assertEquals("Competition hidden with its group", CompetitionFilter.menuTitle(true, picked));
    }

    @Test
    public void matchesAtOtherTimesOnlyStayWhenNoneFits() {
        int keep = CompetitionFilter.KEEP, finished = CompetitionFilter.FINISHED, other = CompetitionFilter.OTHER_TIME, hidden = CompetitionFilter.HIDDEN;
        for (boolean neverEmpty : new boolean[] {true, false}) {
            assertEquals(Arrays.<Object>asList(1), apply(neverEmpty, other, keep, other, hidden));
            assertEquals("none fits", Arrays.<Object>asList(0, 2), apply(neverEmpty, other, hidden, other));
            assertEquals("the finished ones fit", Arrays.<Object>asList(1), apply(neverEmpty, other, finished, hidden));
        }
    }

    private static final int SCHEDULED = 1, LIVE = 2, OVER = 3;
    /** 2026-12-25 00:00 UTC. */
    private static final int MIDNIGHT = 1798156800;

    private static boolean outside(String times, int hour, int minute, String zone) {
        return MatchInfo.startsOutside(QuietHours.of(Collections.singleton(times)), SCHEDULED, 1, MIDNIGHT + hour * 3600 + minute * 60, TimeZone.getTimeZone(zone));
    }

    @Test
    public void theStartCountsAndTheEndDoesNot() {
        assertTrue(outside("18:00-23:00", 17, 59, "UTC"));
        assertFalse(outside("18:00-23:00", 18, 0, "UTC"));
        assertFalse(outside("18:00-23:00", 22, 59, "UTC"));
        assertTrue(outside("18:00-23:00", 23, 0, "UTC"));
        assertTrue("another day", outside("18:00-23:00", 24 * 40 + 9, 0, "UTC"));
        assertFalse("another day", outside("18:00-23:00", 24 * 40 + 19, 0, "UTC"));
    }

    @Test
    public void aRangeCanPassMidnight() {
        assertTrue(outside("22:00-04:00", 21, 59, "UTC"));
        assertFalse(outside("22:00-04:00", 22, 0, "UTC"));
        assertFalse(outside("22:00-04:00", 0, 0, "UTC"));
        assertFalse(outside("22:00-04:00", 3, 59, "UTC"));
        assertTrue(outside("22:00-04:00", 4, 0, "UTC"));
        assertFalse("until midnight", outside("18:00-00:00", 23, 59, "UTC"));
        assertTrue("until midnight", outside("18:00-00:00", 24, 0, "UTC"));
    }

    @Test
    public void timesFollowThePhonesZoneOnTheDayOfTheMatch() {
        assertFalse("18:30 in Copenhagen", outside("18:00-23:00", 17, 30, "Europe/Copenhagen"));
        assertTrue("23:30 in Copenhagen", outside("18:00-23:00", 22, 30, "Europe/Copenhagen"));
        assertFalse("19:00 in New York, the day before", outside("18:00-23:00", 0, 0, "America/New_York"));
        assertFalse("18:00 in Kolkata", outside("18:00-23:00", 12, 30, "Asia/Kolkata"));
        // 2027-07-01, summer time: 16:30 UTC is 18:30 in Copenhagen.
        assertFalse(outside("18:00-23:00", 24 * 188 + 16, 30, "Europe/Copenhagen"));
        assertTrue(outside("18:00-23:00", 24 * 188 + 15, 30, "Europe/Copenhagen"));
    }

    @Test
    public void onlyKnownStatesGoByTheirStart() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        int[] evening = {18 * 60, 23 * 60};
        int noon = MIDNIGHT + 12 * 3600;
        assertTrue("scheduled", MatchInfo.startsOutside(evening, SCHEDULED, 1, noon, utc));
        assertTrue("finished", MatchInfo.startsOutside(evening, OVER, 3, noon, utc));
        assertFalse("live", MatchInfo.startsOutside(evening, LIVE, 13, noon, utc));
        for (int type : new int[] {0, 4, -1}) assertFalse("state " + type, MatchInfo.startsOutside(evening, type, 3, noon, utc));
        for (int stage : new int[] {4, 5, 36, 37, 57, 0}) assertFalse("stage " + stage, MatchInfo.startsOutside(evening, OVER, stage, noon, utc));
        assertFalse("no start", MatchInfo.startsOutside(evening, SCHEDULED, 1, 0, utc));
        assertNull("no times, no rule", QuietHours.of(Collections.<String>emptySet()));
        assertNull("a broken entry", QuietHours.of(Collections.singleton("18:00-18:00")));
    }

    @Test
    public void bothTeamsMustBeOfTheHiddenType() {
        assertTrue(ListRules.hidesTeams("Denmark W", "Norway W", true, false));
        assertFalse(ListRules.hidesTeams("Denmark W", "Norway W", false, true));
        assertTrue(ListRules.hidesTeams("Denmark U19", "Norway U19", false, true));
        assertFalse(ListRules.hidesTeams("Ajax U21", "Heracles", false, true));
        assertFalse(ListRules.hidesTeams("Denmark", "Norway", true, true));
        assertFalse(ListRules.hidesTeams(null, "Norway W", true, true));
    }

    @Test
    public void scoreNeedsTwoNumbers() {
        assertEquals("2-1", MatchActions.score("2", " 1 "));
        assertNull(MatchActions.score("-", "-"));
        assertNull(MatchActions.score("", null));
        assertNull("spoiler-free mode's dash", MatchActions.score("\u2013", "\u2013"));
    }

    @Test
    public void linkAndCalendarRule() {
        assertEquals("https://flashscore.com/r/?t=1&id=Q1xbZ0M2", MatchActions.link("flashscore.com", "Q1xbZ0M2"));
        assertNull(MatchActions.link(null, "Q1xbZ0M2"));
        assertTrue(MatchActions.isAhead(2000, 1000));
        assertFalse(MatchActions.isAhead(1000, 1000));
        assertFalse("unknown start", MatchActions.isAhead(0, 1000));
    }

    @Test
    public void alertTypesHaveTheirGroup() {
        for (int id : new int[] {30, 31, 201}) assertEquals(AlertChannels.GOALS, AlertChannels.groupOf(id));
        for (int id : new int[] {32, 205}) assertEquals(AlertChannels.RED_CARDS, AlertChannels.groupOf(id));
        for (int id : new int[] {2, 6, 20, 22, 51}) assertEquals(AlertChannels.START, AlertChannels.groupOf(id));
        for (int id : new int[] {50, 60, 62}) assertEquals(AlertChannels.END, AlertChannels.groupOf(id));
        for (int id : new int[] {10, 200}) assertEquals(AlertChannels.LINEUPS, AlertChannels.groupOf(id));
        for (int id : new int[] {0, 33, 70, 202, 270}) assertEquals(AlertChannels.OTHER, AlertChannels.groupOf(id));
        assertTrue(AlertChannels.isMain("livesport-sport-channel-id") && AlertChannels.isMain("livesport-sport-channel-id-mig"));
        assertFalse(AlertChannels.isMain("livesport-sport-channel-id-tts"));
    }
}
