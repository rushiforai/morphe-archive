/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.netflix;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Unit tests for Netflix X0R v5.1 Quote Study Lab, Per-Title Memory, and 7-Day Binge Analytics. */
public final class NetflixUserDemandStudiosTest {

    @Before
    public void reset() {
        NetflixQuoteStudyLab.resetForTests();
    }

    @Test
    public void quoteStudyLabRoundTripsEscapedQuotesAndBuildsValidAnkiCsv() {
        List<NetflixQuoteStudyLab.StudyQuote> list = Arrays.asList(
                new NetflixQuoteStudyLab.StudyQuote(1L, "Dark", 92_000L, "Everything is connected", "Mọi thứ đều liên kết"),
                new NetflixQuoteStudyLab.StudyQuote(2L, "One Piece", 185_000L, "He said \"I'll be King\" | wow", "Vua hải tặc")
        );
        String serialized = NetflixQuoteStudyLab.serializeQuotes(list);
        List<NetflixQuoteStudyLab.StudyQuote> parsed = NetflixQuoteStudyLab.parseQuotes(serialized);
        assertEquals(2, parsed.size());
        assertEquals("He said \"I'll be King\" | wow", parsed.get(1).phrase);
        assertEquals("Vua hải tặc", parsed.get(1).translationNote);

        String csv = NetflixQuoteStudyLab.buildAnkiCsv(parsed);
        assertTrue(csv.startsWith("Front,Back,Show,Timestamp\n"));
        assertTrue(csv.contains("\"He said \"\"I'll be King\"\" | wow\""));
        assertTrue(csv.contains("\"03:05\""));

        long[] win = NetflixQuoteStudyLab.computeStudyLoopWindow(10_000L);
        assertEquals(8_500L, win[0]);
        assertEquals(14_500L, win[1]);
    }

    @Test
    public void perTitleMemoryEnforcesLru200AndRoundTripsCleanly() {
        LinkedHashMap<String, NetflixPerTitleMemory.TitleProfile> map = new LinkedHashMap<>();
        for (int i = 0; i < 205; i++) {
            map = NetflixPerTitleMemory.upsertLru(map,
                    new NetflixPerTitleMemory.TitleProfile("Show " + i, 125, NetflixAudioDsp.PRESET_DIALOGUE, 20));
        }
        assertEquals(NetflixPerTitleMemory.MAX_TITLES, map.size());
        assertTrue(map.containsKey("show 204"));
        assertFalse("Oldest entry must be evicted past LRU 200", map.containsKey("show 0"));

        String raw = NetflixPerTitleMemory.serialize(map);
        LinkedHashMap<String, NetflixPerTitleMemory.TitleProfile> restored = NetflixPerTitleMemory.parse(raw);
        assertEquals(NetflixPerTitleMemory.MAX_TITLES, restored.size());
        assertEquals(125, restored.get("show 204").speedX100);
        assertEquals(NetflixAudioDsp.PRESET_DIALOGUE, restored.get("show 204").dspPreset);
        assertEquals(20, restored.get("show 204").nightDimPct);
    }

    @Test
    public void bingeAnalyticsComputes7DaySparklineAndMidnightSafeBedtimeCountdown() {
        Calendar cal = Calendar.getInstance();
        long now = cal.getTimeInMillis();
        Map<String, Integer> buckets = new LinkedHashMap<>();
        buckets.put(NetflixBingeAnalytics.formatDateKey(now), 3600); // 60m today
        buckets.put(NetflixBingeAnalytics.formatDateKey(now - 86_400_000L), 1800); // 30m yesterday

        NetflixBingeAnalytics.WeeklySummary sum = NetflixBingeAnalytics.summarizeLast7Days(buckets, now);
        assertEquals(90, sum.totalMinutes7d);
        assertEquals(60, sum.peakMinutes);
        assertEquals(7, sum.sparkline.length());

        // 23:00 -> bedtime 23:30 => 30 minutes left
        assertEquals(30, NetflixBingeAnalytics.minutesUntilBedtime(23 * 60, 23 * 60 + 30));
        // 23:50 -> bedtime 00:30 => 40 minutes left across midnight
        assertEquals(40, NetflixBingeAnalytics.minutesUntilBedtime(23 * 60 + 50, 30));
        // 00:15 -> bedtime 23:30 (45m past bedtime) => 0 (bedtime reached!)
        assertEquals(0, NetflixBingeAnalytics.minutesUntilBedtime(15, 23 * 60 + 30));
    }
}
