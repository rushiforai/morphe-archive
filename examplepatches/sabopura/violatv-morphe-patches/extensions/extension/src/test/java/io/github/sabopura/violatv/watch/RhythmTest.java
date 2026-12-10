package io.github.sabopura.violatv.watch;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.json.JSONObject;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.MemoryPreferences;

/** A channel's rhythm from its past streams, and the quiet note that one usually starts soon. */
public class RhythmTest {
    private static final TimeZone TOKYO = TimeZone.getTimeZone("Asia/Tokyo");
    private static final long HOUR = 60 * 60_000L;

    /** [day] of November 2026 (the 29th is a Sunday) at [hour]:[minute] in Tokyo. */
    private static Calendar tokyo(int day, int hour, int minute) {
        Calendar at = Calendar.getInstance(TOKYO, Locale.ROOT);
        at.clear();
        at.set(2026, Calendar.NOVEMBER, day, hour, minute);
        return at;
    }

    private static String node(Calendar start, long seconds) {
        java.text.SimpleDateFormat iso = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT);
        iso.setTimeZone(TimeZone.getTimeZone("UTC"));
        return "{\"node\":{\"createdAt\":\"" + iso.format(start.getTime()) + "\",\"lengthSeconds\":" + seconds + "}}";
    }

    @Test
    public void gqlsAnswerKeepsSoundVideosAndTheLiveStart() throws Exception {
        String answer = "{\"user\":{\"stream\":{\"createdAt\":\"2026-11-29T12:00:00Z\"},\"videos\":{\"edges\":[" + node(tokyo(22, 21, 0), 3 * 3600)
                + ",null,{\"node\":null},{\"node\":{\"createdAt\":\"broken\",\"lengthSeconds\":60}},{\"node\":{\"createdAt\":\"2026-11-20T12:00:00Z\"}},"
                + "{\"node\":{\"createdAt\":\"2026-11-20T12:00:00Z\",\"lengthSeconds\":999999}}]}}}";
        Rhythm rhythm = Rhythm.read(new JSONObject(answer));
        assertEquals(Rhythm.time("2026-11-29T12:00:00Z"), rhythm.live);
        assertEquals(1, rhythm.starts.length);
        assertEquals(3 * 3600, rhythm.lengths[0]);
        assertNull(Rhythm.read(new JSONObject("{\"user\":null}")));
        Rhythm quiet = Rhythm.read(new JSONObject("{\"user\":{\"stream\":null}}"));
        assertEquals(0, quiet.live);
        assertEquals(0, quiet.starts.length);
        assertEquals(-1, Rhythm.time(null));
        assertEquals(-1, Rhythm.time("2026"));
        assertEquals(-1, Rhythm.time("2026-13-99T99:99:99Z"));
    }

    @Test
    public void theUsualLengthIsTheMiddleOfTheFinishedStreams() {
        long live = tokyo(29, 21, 0).getTimeInMillis();
        // The newest video is the live stream's own, still being recorded: it doesn't count.
        Rhythm rhythm = new Rhythm(live, new long[] {live - 5 * 60_000, live - 24 * HOUR, live - 48 * HOUR, live - 72 * HOUR},
                new int[] {600, 3 * 3600, 2 * 3600 + 50 * 60, 4 * 3600});
        assertEquals(180, rhythm.usualMinutes());
        assertEquals(" ・ いつもは 3 時間", rhythm.after(live + 130 * 60_000, true, false));
        assertEquals(" · usually 3h", rhythm.after(live + 130 * 60_000, false, false));
        assertEquals(" ・ いつもより長め", rhythm.after(live + 205 * 60_000, true, false));
        assertEquals(" · longer than usual", new Rhythm(live, new long[] {1, 2, 3}, new int[] {600, 900, 1200}).after(live + 45 * 60_000, false, false));
        assertEquals(" · usually 30m", new Rhythm(live, new long[] {1, 2, 3}, new int[] {600, 900, 1200}).after(live - 1000, false, false));
        Rhythm young = new Rhythm(live, new long[] {live - 24 * HOUR}, new int[] {3600});
        assertEquals(-1, young.usualMinutes());
        assertNull(young.after(live, true, true));
        // A narrow screen says it in fewer letters.
        assertEquals(" ・ いつも 3 時間", rhythm.after(live + 130 * 60_000, true, true));
        assertEquals(" · ~3h", rhythm.after(live + 130 * 60_000, false, true));
        assertEquals(" ・ 長め", rhythm.after(live + 205 * 60_000, true, true));
        assertEquals(" · longer", rhythm.after(live + 205 * 60_000, false, true));
        assertEquals("4.5h", Rhythm.shortSpan(270, false));
        assertEquals("30 分", Rhythm.shortSpan(30, true));
        assertEquals(30, Rhythm.roughly(5));
        assertEquals(150, Rhythm.roughly(160));
        assertEquals("2 時間 30 分", Rhythm.span(150, true));
        assertEquals("1h", Rhythm.span(60, false));
        assertEquals(240, new Rhythm(0, new long[] {1, 2, 3}, new int[] {3 * 3600, 4 * 3600, 5 * 3600}).usualMinutes());
    }

    @Test
    public void theUsualStartIsTheMiddleOfThatWeekdaysStartsWhenMostAreNearIt() {
        long[] sundays = {tokyo(22, 21, 5).getTimeInMillis(), tokyo(15, 20, 50).getTimeInMillis(), tokyo(8, 23, 30).getTimeInMillis(),
                tokyo(1, 21, 0).getTimeInMillis(), tokyo(28, 18, 0).getTimeInMillis()};
        Rhythm rhythm = new Rhythm(0, sundays, new int[5]);
        assertArrayEquals(new int[] {21 * 60, 3}, rhythm.usualStart(tokyo(29, 12, 0)));
        // Saturday has one start: no usual time.
        assertNull(rhythm.usualStart(tokyo(28, 12, 0)));
        // Starts all over the day have none either.
        Rhythm anywhere = new Rhythm(0, new long[] {tokyo(22, 9, 0).getTimeInMillis(), tokyo(15, 15, 0).getTimeInMillis(),
            tokyo(8, 21, 0).getTimeInMillis()}, new int[3]);
        assertNull(anywhere.usualStart(tokyo(29, 12, 0)));
    }

    @Test
    public void onlyADaysFirstStreamCountsAndAResumedOneIsTheLastOnes() {
        // One Sunday's stream dropped and came back 10 minutes later: one start, not two.
        Calendar first = tokyo(22, 20, 0);
        Rhythm dropped = new Rhythm(0, new long[] {tokyo(22, 21, 10).getTimeInMillis(), first.getTimeInMillis()}, new int[] {3600, 3600});
        assertNull(dropped.usualStart(tokyo(29, 12, 0)));
        assertEquals(Arrays.asList(first.getTimeInMillis()), dropped.firstStarts(tokyo(29, 12, 0)));
        // Two streams the same Sunday, hours apart: still that day's one start.
        Rhythm twice = new Rhythm(0, new long[] {tokyo(22, 23, 0).getTimeInMillis(), first.getTimeInMillis()}, new int[] {1800, 1800});
        assertNull(twice.usualStart(tokyo(29, 12, 0)));
        // A stream that ran past midnight and came back after it is Saturday's, not a Sunday start.
        Rhythm late = new Rhythm(0, new long[] {tokyo(28, 22, 0).getTimeInMillis(), tokyo(29, 0, 5).getTimeInMillis(),
            tokyo(21, 22, 0).getTimeInMillis(), tokyo(22, 0, 5).getTimeInMillis()}, new int[] {7000, 3600, 7000, 3600});
        assertNull(late.usualStart(tokyo(29, 12, 0)));
        assertArrayEquals(new int[] {22 * 60, 2}, late.usualStart(tokyo(28, 12, 0)));
    }

    @Test
    public void aStartJustPastMidnightIsToldTheEveningBeforeAndNotAgainAfterMidnight() throws Exception {
        TimeZone zone = TimeZone.getDefault();
        TimeZone.setDefault(TOKYO);
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            StringBuilder videos = new StringBuilder();
            for (int week = 1; week <= 3; week++) videos.append(week == 1 ? "" : ",").append(node(tokyo(30 - 7 * week, 0, 15), 2 * 3600));
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(
                    "{\"data\":{\"user\":{\"stream\":null,\"videos\":{\"edges\":[" + videos + "]}}}}");
            MemoryPreferences store = new MemoryPreferences();
            Calendar sunday = tokyo(29, 23, 50);
            Seen seen = new Seen(sunday.getTimeInMillis());
            List<Live> channels = Arrays.asList(new Live("nightowl", "夜ふかし", null, "", "", ""));
            List<Situations.Note> notes = Soon.find(channels, store, seen, sunday, 35, () -> false);
            assertEquals(1, notes.size());
            assertEquals("月曜はいつも 0:15 ごろに始まります（過去 3 回から）", notes.get(0).textJa);
            assertEquals("On Mondays they usually start around 0:15 (from the last 3)", notes.get(0).textEn);
            // The look after midnight knows it was told for Monday.
            assertTrue(Soon.find(channels, store, seen, tokyo(30, 0, 5), 35, () -> false).isEmpty());
            // An hour before, it is too early.
            assertTrue(Soon.find(channels, store, new Seen(sunday.getTimeInMillis()), tokyo(29, 22, 50), 35, () -> false).isEmpty());
        } finally {
            TimeZone.setDefault(zone);
        }
    }

    @Test
    public void aLookAndroidStoppedAsksNoRhythm() throws Exception {
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            MemoryPreferences store = new MemoryPreferences();
            List<Live> channels = Arrays.asList(new Live("nightowl", "夜ふかし", null, "", "", ""));
            assertTrue(Soon.find(channels, store, new Seen(1000), tokyo(29, 20, 0), 35, () -> true).isEmpty());
            gql.verifyNoInteractions();
            assertTrue(store.getAll().isEmpty());
        }
    }

    @Test
    public void aKeptRhythmComesBackAndAnUnreadableOneIsNone() throws Exception {
        Rhythm rhythm = new Rhythm(5, new long[] {10, 20}, new int[] {30, 40});
        Object[] back = Rhythm.restore(rhythm.write(99));
        assertEquals(99L, back[1]);
        Rhythm kept = (Rhythm) back[0];
        assertEquals(0, kept.live);
        assertArrayEquals(new long[] {10, 20}, kept.starts);
        assertArrayEquals(new int[] {30, 40}, kept.lengths);
        assertNull(Rhythm.restore("{}"));
    }

    @Test
    public void askingSendsTheLoginAndADeadNetworkIsNone() {
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(eq(StitchedAds.GQL), anyString(), eq(Rhythm.MOST_BYTES))).thenAnswer(call -> {
                JSONObject body = new JSONObject((String) call.getArgument(1));
                return "{\"data\":{\"user\":{\"login\":\"" + body.getJSONObject("variables").getString("login") + "\"}}}";
            });
            assertEquals(0, Rhythm.ask("nightowl").starts.length);
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenThrow(new IOException("offline"));
            assertNull(Rhythm.ask("nightowl"));
        }
    }

    @Test
    public void startsSoonTellsAnOfflineChannelNearItsUsualTimeOnceADay() throws Exception {
        TimeZone zone = TimeZone.getDefault();
        TimeZone.setDefault(TOKYO);
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            StringBuilder videos = new StringBuilder();
            for (int week = 1; week <= 3; week++) videos.append(week == 1 ? "" : ",").append(node(tokyo(29 - 7 * week, 21, 0), 3 * 3600));
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(
                    "{\"data\":{\"user\":{\"stream\":null,\"videos\":{\"edges\":[" + videos + "]}}}}");
            MemoryPreferences store = new MemoryPreferences();
            store.edit().putString(Soon.KEPT + "gone", "{}").apply();
            Calendar now = tokyo(29, 20, 40);
            Seen seen = new Seen(now.getTimeInMillis());
            List<Live> channels = Arrays.asList(new Live("nightowl", "夜ふかし", null, "", "", ""), new Live("live", "Live", "1", "", "", ""));
            List<Situations.Note> notes = Soon.find(channels, store, seen, now, 35, () -> false);
            assertEquals(1, notes.size());
            assertEquals(Situations.SOON, notes.get(0).kind);
            assertEquals("夜ふかし はもうすぐ始まりそう", notes.get(0).titleJa);
            assertEquals("日曜はいつも 21:00 ごろに始まります（過去 3 回から）", notes.get(0).textJa);
            assertEquals("On Sundays they usually start around 21:00 (from the last 3)", notes.get(0).textEn);
            assertTrue(store.getString(Soon.KEPT + "nightowl", "").contains("asked"));
            assertNull(store.getString(Soon.KEPT + "gone", null));
            // Once a day; and the kept rhythm is used without asking again.
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenThrow(new IOException("offline"));
            assertTrue(Soon.find(channels, store, seen, now, 35, () -> false).isEmpty());
            // Too early, or already past the usual time: nothing.
            Seen later = new Seen(now.getTimeInMillis());
            assertTrue(Soon.find(channels, store, later, tokyo(29, 19, 0), 35, () -> false).isEmpty());
            assertTrue(Soon.find(channels, store, later, tokyo(29, 21, 10), 35, () -> false).isEmpty());
            // A day later the kept rhythm is old, and a dead network leaves the channel without one.
            Seen tomorrow = new Seen(now.getTimeInMillis() + 25 * HOUR);
            assertTrue(Soon.find(channels, store, tomorrow, tokyo(30, 20, 40), 35, () -> false).isEmpty());
        } finally {
            TimeZone.setDefault(zone);
        }
    }

    @Test
    public void aLookAsksFiveRhythmsAtMost() throws Exception {
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn("{\"data\":{\"user\":{}}}");
            List<Live> channels = new ArrayList<>();
            for (int i = 0; i < 8; i++) channels.add(new Live("c" + i, "C" + i, null, "", "", ""));
            MemoryPreferences store = new MemoryPreferences();
            Soon.find(channels, store, new Seen(1000), tokyo(29, 20, 0), 35, () -> false);
            assertEquals(Soon.ASKS, store.getAll().size());
        }
    }
}
