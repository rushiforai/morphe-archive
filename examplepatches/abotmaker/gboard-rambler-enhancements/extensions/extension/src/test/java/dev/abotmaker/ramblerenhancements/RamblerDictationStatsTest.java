package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerDictationStatsTest {

    private Context context;
    private boolean savedProductivityTools;
    private boolean savedPauseResume;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        savedProductivityTools = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        savedPauseResume = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
        RamblerFlagRuntime.clearForTesting();
        RamblerFlagRuntime.seedApplicationContext(context);
        RamblerDictationStats.clearForTesting();
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerPostDictationByok.clearForTesting();
        RamblerLearnedFixesTracker.clearForTesting();
    }

    @After
    public void tearDown() {
        RamblerDictationStats.clearForTesting();
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerPostDictationByok.clearForTesting();
        RamblerLearnedFixesTracker.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = savedProductivityTools;
        RamblerDynamicConfig.FEATURE_PAUSE_RESUME = savedPauseResume;
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    @Test
    public void countWordsHandlesAllMajorScriptsAndCombiningMarks() {
        // Space-delimited Latin, contractions, hyphens, numbers, times, punctuation, emoji
        assertEquals(0, RamblerDictationStats.countWords(""));
        assertEquals(0, RamblerDictationStats.countWords("   ...   "));
        assertEquals(0, RamblerDictationStats.countWords("\uD83D\uDE00\uD83D\uDC4D"));
        assertEquals(4, RamblerDictationStats.countWords("Don't stop well-known tests!"));
        assertEquals(3, RamblerDictationStats.countWords("$1,200.50 at 3:30"));

        // Indic / Brahmic scripts with combining vowel signs (matras) & halant/virama
        assertEquals(1, RamblerDictationStats.countWords("नमस्ते"));
        assertEquals(1, RamblerDictationStats.countWords("हिन्दी"));
        assertEquals(4, RamblerDictationStats.countWords("मेरा नाम राहुल है"));
        assertEquals(1, RamblerDictationStats.countWords("বাংলাদেশ"));
        assertEquals(1, RamblerDictationStats.countWords("தமிழ்"));
        assertEquals(1, RamblerDictationStats.countWords("తెలుగు"));

        // Vocalized Arabic & Hebrew, Persian ZWNJ, NFD-decomposed Latin, Ukrainian apostrophe
        assertEquals(2, RamblerDictationStats.countWords("مَرْحَبًا بِالْعَالَمِ"));
        assertEquals(2, RamblerDictationStats.countWords("שָׁלוֹם עוֹלָם"));
        assertEquals(1, RamblerDictationStats.countWords("می\u200Cخواهم"));
        assertEquals(1, RamblerDictationStats.countWords("cafe\u0301"));
        assertEquals(2, RamblerDictationStats.countWords("м'ясо сьогодні"));

        // Korean Hangul (space-delimited)
        assertEquals(2, RamblerDictationStats.countWords("안녕하세요 반갑습니다"));

        // Chinese (Han: ~2 chars/word, minimum 1)
        assertEquals(1, RamblerDictationStats.countWords("好"));
        assertEquals(1, RamblerDictationStats.countWords("你好"));
        assertEquals(3, RamblerDictationStats.countWords("今天天氣很好"));
        assertEquals(3, RamblerDictationStats.countWords("使用 API 測試"));

        // Japanese (Han ~2 chars/word, Kana ~3 chars/word, including prolonged sound mark ー)
        assertEquals(3, RamblerDictationStats.countWords("ありがとうございます"));
        assertEquals(4, RamblerDictationStats.countWords("今日はいい天気ですね"));
        assertEquals(1, RamblerDictationStats.countWords("コーヒー"));

        // Thai (non-space-delimited: ~4 base letters per word per run, ignoring tone/vowel marks)
        assertEquals(2, RamblerDictationStats.countWords("สวัสดีครับ"));
        assertEquals(5, RamblerDictationStats.countWords("สวัสดีครับวันนี้สบายดีไหม"));
        assertEquals(2, RamblerDictationStats.countWords("สวัสดี ครับ"));
    }

    @Test
    public void offlineTinyAsrRecordsRealTimingAndIgnoresStaleCloudTimestamps() {
        final long[] elapsed = {10_000L};
        final long[] wall = {1_795_600_000_000L};
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return wall[0];
            }
        });

        // Simulate a failed cloud session 2 minutes earlier — must NOT leak into TinyASR!
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 3_000L;
        RamblerDictationStats.onVoiceErrorBegin("NETWORK");
        RamblerDictationStats.onVoiceErrorFinished();
        elapsed[0] += 120_000L;

        EditorInfo ed = new EditorInfo();
        ed.packageName = "com.example.notes";
        BaseInputConnection ic = new BaseInputConnection(new View(context), true);

        // Offline dictation: 15 words in 6,000 ms (150 WPM), 400 ms finish wait.
        String text = "one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen";
        assertTrue(RamblerTextPipeline.commitFromLocalAsr(context, ic, ed, text, null, 6_000L, 400L));

        RamblerDictationStats.StatsSnapshot snap = RamblerDictationStats.readSnapshot(context);
        assertEquals(15L, snap.totalWords);
        assertEquals(1L, snap.totalSessions);
        assertEquals(150, snap.averageWpm());
        assertEquals(150, snap.bestWpm);
        assertEquals(400L, snap.averageLatencyMs());
        assertTrue(snap.speedMultiplier(40) > 3.0f);

        // Repeating the same short offline word within 1.2s must NOT be silently dropped.
        wall[0] += 500L;
        assertTrue(RamblerTextPipeline.commitFromLocalAsr(context, ic, ed, "okay", null, 500L, 100L));
        wall[0] += 500L;
        assertTrue(RamblerTextPipeline.commitFromLocalAsr(context, ic, ed, "okay", null, 500L, 100L));
        assertEquals(3L, RamblerDictationStats.readSnapshot(context).totalSessions);
        assertEquals(17L, RamblerDictationStats.readSnapshot(context).totalWords);

        // Re-transcribing in another language updates word count in place without adding a session.
        RamblerDictationStats.adjustLastCommittedText(context, "okay", "one two three four five", 0);
        RamblerDictationStats.StatsSnapshot adjusted = RamblerDictationStats.readSnapshot(context);
        assertEquals(3L, adjusted.totalSessions);
        assertEquals(21L, adjusted.totalWords);
    }

    @Test
    public void cloudPauseResumeAccumulatesSpeakingTimeAndExcludesPauseIdleFromLatency() {
        final long[] elapsed = {10_000L};
        final long[] wall = {1_795_600_000_000L};
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return wall[0];
            }
        });
        RamblerPauseResumeRuntime.setClockForTesting(() -> elapsed[0]);

        EditorInfo ed = new EditorInfo();
        ed.packageName = "com.whatsapp";
        final FakeSurroundingPcn pcn = new FakeSurroundingPcn(ed, "", "");

        final Object[] delivered = new Object[1];
        RamblerRotationRuntime.Host host = new RamblerRotationRuntime.Host() {
            @Override
            public Enum<?> ramblerRotationUiState() {
                return null;
            }

            @Override
            public boolean ramblerRotationStop() {
                RamblerDictationStats.onListeningStop();
                return true;
            }

            @Override
            public void ramblerRotationFinish(boolean delayed) {
            }

            @Override
            public String ramblerRotationText(Object result) {
                return result == null ? null : result.toString();
            }

            @Override
            public void ramblerRotationDeliver(Object result, Object mode, String extra) {
                delivered[0] = result;
                // Real Gboard calls processCommitText synchronously inside deliver.
                RamblerTextPipeline.processCommitText(pcn, result.toString());
            }
        };

        // Case 1: Speak 15 words over 6s -> Pause -> sit paused for 18s -> Finish from paused bar.
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 6_000L;
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        elapsed[0] += 300L;
        assertTrue(RamblerPauseResumeRuntime.onVoiceText(
                host,
                "one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen",
                null,
                null));
        // Sit paused for 18 seconds before tapping Finish (must NOT count as 18s cloud latency!).
        elapsed[0] += 18_000L;
        RamblerPauseResumeRuntime.finishAndCommit(context);
        assertTrue(delivered[0] != null);

        RamblerDictationStats.StatsSnapshot snap1 = RamblerDictationStats.readSnapshot(context);
        assertEquals(15L, snap1.totalWords);
        assertEquals(1L, snap1.totalSessions);
        assertEquals(6_000L, snap1.totalSpeakingMs);
        assertEquals(150, snap1.averageWpm());
        assertEquals(0L, snap1.averageLatencyMs());

        // Case 2: Speak 10 words over 4s -> Pause -> Resume -> speak 5 words over 2s -> Finish (500ms wait).
        elapsed[0] += 5_000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 4_000L;
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        elapsed[0] += 200L;
        assertTrue(RamblerPauseResumeRuntime.onVoiceText(
                host, "alpha beta gamma delta epsilon zeta eta theta iota kappa", null, null));
        elapsed[0] += 10_000L; // Idle while paused.
        assertTrue(RamblerPauseResumeRuntime.prepareResumeForExternalTrigger());
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 2_000L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 500L;
        RamblerTextPipeline.processCommitText(pcn, "lambda mu nu xi omicron");

        RamblerDictationStats.StatsSnapshot snap2 = RamblerDictationStats.readSnapshot(context);
        assertEquals(30L, snap2.totalWords);
        assertEquals(2L, snap2.totalSessions);
        // Session 2 speaking = 4s + 2s = 6s (total 12s across 30 words = 150 WPM, NOT 450 WPM!).
        assertEquals(12_000L, snap2.totalSpeakingMs);
        assertEquals(150, snap2.averageWpm());
        assertEquals(500L, snap2.averageLatencyMs());
    }

    @Test
    public void diffEditDeltaAndSnippetsDoNotInflateWordCountOrWpm() {
        final long[] elapsed = {10_000L};
        final long[] wall = {1_795_600_000_000L};
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return wall[0];
            }
        });

        // End-to-end with Append-only OFF: echoing 5 existing words + 3 new words counts only 3 words.
        RamblerEnhancementsSettings.writeAppendOnly(context, false);
        EditorInfo ed = new EditorInfo();
        ed.packageName = "com.google.android.gm";
        FakeSurroundingPcn pcn = new FakeSurroundingPcn(ed, "Dear John, how are you?", "");

        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 2_000L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 400L;
        RamblerTextPipeline.processCommitText(pcn, "Dear John, how are you? See you tomorrow.");

        RamblerDictationStats.StatsSnapshot afterDiff = RamblerDictationStats.readSnapshot(context);
        assertEquals(3L, afterDiff.totalWords);
        assertEquals(90, afterDiff.averageWpm());

        // Snippet expansion: speaking "my bio" (2 words) in 1s expanding to 20 words counts 2 spoken words.
        RamblerTextPipeline.writeSnippets(
                context,
                Collections.singletonList(new RamblerTextPipeline.SnippetRule(
                        "s1",
                        "my bio",
                        "one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen twenty",
                        true)));
        FakeSurroundingPcn emptyPcn = new FakeSurroundingPcn(ed, "", "");
        elapsed[0] += 2_000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 1_000L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 200L;
        String committed = RamblerTextPipeline.processCommitText(emptyPcn, "my bio");
        assertTrue(committed.contains("nineteen twenty"));

        RamblerDictationStats.StatsSnapshot afterSnippet = RamblerDictationStats.readSnapshot(context);
        assertEquals(5L, afterSnippet.totalWords); // 3 + 2 spoken words, NOT 3 + 20!
        assertEquals(100, afterSnippet.averageWpm()); // 5 words in 3s = 100 WPM!
    }

    private static String replaced(String committed, String before, String after) {
        return RamblerDictationDiff.compare(
                committed, before, "", after, RamblerDictationDiff.Kind.REPLACED).newWords;
    }

    private static String appended(String committed, String before) {
        return RamblerDictationDiff.compare(
                committed, before, "", "", RamblerDictationDiff.Kind.APPENDED).newWords;
    }

    private static String unknown(String committed, String before, String after) {
        return RamblerDictationDiff.compare(
                committed, before, "", after, RamblerDictationDiff.Kind.UNKNOWN).newWords;
    }

    @Test
    public void wordsGboardOnlyInsertsAllCountEvenIfTheyRepeatWhatIsThere() {
        for (String[] c : new String[][] {
                {"Thank you so much.", "Thank you so much."},
                {"I want to go home.", "I want to eat pizza."},
                {"I want to go", "I want to eat"},
                {"Please call me later today.", "I will be there later today."}}) {
            assertEquals(c[0], appended(c[0], c[1]));
        }
    }

    @Test
    public void onlyTheChangedWordsOfARewrittenTextCount() {
        assertEquals("See you tomorrow.", replaced(
                "Dear John, how are you? See you tomorrow.", "Dear John, how are you?", ""));
        assertEquals("Nice to meet you.", replaced(
                "Hello world. Nice to meet you. Goodbye friend.",
                "Hello world. ", "Goodbye friend."));
        assertEquals("Wednesday", replaced(
                "Let's meet on Wednesday at noon.", "Let's meet on Tuesday at noon.", ""));
        // Two edits far apart, with everything between them unchanged.
        assertEquals("Bob today", replaced(
                "Hi Bob the quick brown fox jumps over the lazy dog near the river today",
                "Hi Tom the quick brown fox jumps over the lazy dog near the river", ""));
        // Taking words out, or only fixing case and punctuation, adds no words.
        assertEquals("", replaced(
                "First sentence here.", "First sentence here. Second sentence here.", ""));
        assertEquals("", replaced("Hello, world!", "hello world", ""));
        // A rewrite counts what is new even if hardly anything stays.
        assertEquals("go home", replaced("I want to go home", "I want to eat pizza", ""));
        assertEquals("", replaced("   ", "Hello", ""));
        assertEquals("Hello", replaced("Hello", "", ""));
        assertEquals("Hello", replaced("Hello", null, null));
    }

    @Test
    public void changedWordsAreFoundInScriptsWithoutSpaces() {
        assertEquals("明", replaced("明天天氣很好", "今天天氣很好", ""));
        assertEquals("नमस्ते", replaced("नमस्ते राहुल", "राहुल", ""));
        String thai = "สวัสดีครับ";
        assertEquals("", replaced(thai, thai, ""));
    }

    @Test
    public void withoutGboardsAnswerOnlyAMostlyReturnedTextIsTakenForTheWholeBox() {
        assertEquals("Thank you so much.", unknown("Thank you so much.", "Thank you so much.", ""));
        assertEquals("I want to go home.", unknown("I want to go home.", "I want to eat pizza.", ""));
        assertEquals("Please call me later today.",
                unknown("Please call me later today.", "I will be there later today.", ""));
        assertEquals("See you tomorrow.", unknown(
                "Dear John, how are you? See you tomorrow.", "Dear John, how are you?", ""));
        // Only the paragraph around the cursor came back.
        assertEquals("tonight", unknown(
                "Dinner is ready at eight tonight",
                "A long first paragraph about something else.\nDinner is ready ",
                "at eight\nAnd a last paragraph."));
    }

    @Test
    public void aVeryLongRewriteIsStillCountedQuickly() {
        StringBuilder before = new StringBuilder();
        StringBuilder after = new StringBuilder();
        for (int i = 0; i < 4000; i++) {
            before.append('a').append(i).append(' ');
            after.append('b').append(i).append(' ');
        }
        assertEquals(4000, RamblerDictationStats.countWords(
                replaced("same " + after, "same " + before, "")));
    }

    @Test
    public void theHookTellsApartInsertedAndRewrittenText() {
        RamblerEnhancementsSettings.writeAppendOnly(context, false);
        EditorInfo ed = new EditorInfo();
        ed.packageName = "com.google.android.gm";
        FakeSurroundingPcn pcn = new FakeSurroundingPcn(ed, "I want to eat", "");

        RamblerTextPipeline.noteCommitKind(1);
        assertEquals("I want to go", RamblerTextPipeline.processCommitText(pcn, "I want to go"));
        assertEquals(4L, RamblerDictationStats.readSnapshot(context).totalWords);

        // The same words as a rewrite: only "go" is new.
        RamblerDictationStats.onVoiceStart();
        RamblerTextPipeline.noteCommitKind(0);
        assertEquals("I want to go", RamblerTextPipeline.processCommitText(pcn, "I want to go"));
        assertEquals(5L, RamblerDictationStats.readSnapshot(context).totalWords);

        // The answer is used once and never carries over to the next dictation.
        RamblerDictationStats.onVoiceStart();
        pcn = new FakeSurroundingPcn(ed, "I want to eat pizza", "");
        RamblerTextPipeline.processCommitText(pcn, "I want to go home");
        assertEquals(10L, RamblerDictationStats.readSnapshot(context).totalWords);
    }

    @Test
    public void aRetryInAnotherLanguageLeavesOtherDictationsAlone() {
        RamblerDictationStats.onLocalDictationCommitted(context, "one two three", "one two three", 0, 0L, 0L);
        // The last session isn't the one that is written down again, so nothing changes.
        RamblerDictationStats.adjustLastCommittedText(context, "one two three four five", "one", 0);
        assertEquals(3L, RamblerDictationStats.readSnapshot(context).totalWords);
    }

    @Test
    public void speedMultiplierIncludesWaitTimeAndImpossibleWpmOutliersAreIgnored() {
        // 4 words in 2s speaking + 2s wait = 4s total. At 60 WPM baseline typing also takes 4s -> 0s saved, 1.0x!
        RamblerDictationStats.StatsSnapshot slowWait = new RamblerDictationStats.StatsSnapshot(
                4L, 1L, 4L, 2_000L, 2_000L, 1L, 2_000L, 0, "20260501", 4L, 1L, 1_000L);
        assertEquals(0L, slowWait.estimatedTimeSavedMs(60));
        assertEquals(1.0f, slowWait.speedMultiplier(60), 0.01f);
        assertEquals(
                RamblerText.get(context, R.string.rambler_stats_badge_private_local),
                RamblerDictationStats.formatSpeedBadge(context, slowWait.speedMultiplier(60)));

        // Glitchy short timestamp (20 words in 250ms = 4,800 WPM) must not poison averageWpm().
        final long[] elapsed = {10_000L};
        final long[] wall = {1_795_600_000_000L};
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return wall[0];
            }
        });
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += 250L;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += 100L;
        RamblerDictationStats.onDictationCommitted(
                context,
                "one two three four five six seven eight nine ten eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen twenty");
        RamblerDictationStats.StatsSnapshot outlier = RamblerDictationStats.readSnapshot(context);
        assertEquals(20L, outlier.totalWords);
        assertEquals(0L, outlier.timedWords);
        assertEquals(0, outlier.averageWpm());
        assertEquals(0, outlier.bestWpm);
    }

    @Test
    public void streaksExceedFourteenDaysDoNotDropOvernightAndSurviveTimezoneTravel() {
        final long dayMs = 24L * 60L * 60L * 1000L;
        final long startWall = 1_767_268_800_000L; // 2026-01-01 12:00 UTC
        final long[] wall = {startWall};
        final long[] elapsed = {10_000L};
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return wall[0];
            }
        });

        // Dictate every day for 20 consecutive days.
        for (int d = 0; d < 20; d++) {
            wall[0] = startWall + d * dayMs;
            elapsed[0] += 10_000L;
            RamblerDictationStats.onDictationCommitted(context, "word one two");
        }
        RamblerDictationStats.StatsSnapshot day20 = RamblerDictationStats.readSnapshot(context);
        assertEquals(20, day20.activeStreakDays(startWall + 19L * dayMs));

        // On Day 21 before dictating today, streak stays 20 (must NOT drop overnight!).
        assertEquals(20, day20.activeStreakDays(startWall + 20L * dayMs));

        // Missing Day 21 breaks the streak by Day 22.
        assertEquals(0, day20.activeStreakDays(startWall + 21L * dayMs));

        // Traveling west across timezones back to Day 19 must add to Day 19's bucket (not wipe it)
        // and must NOT break the 20-day streak!
        wall[0] = startWall + 18L * dayMs;
        elapsed[0] += 10_000L;
        RamblerDictationStats.onDictationCommitted(context, "extra four words here");
        RamblerDictationStats.StatsSnapshot afterTravel = RamblerDictationStats.readSnapshot(context);
        String day19Key = RamblerDictationStats.formatDayKey(startWall + 18L * dayMs);
        assertEquals(7L, afterTravel.todayWordsFor(day19Key)); // 3 existing + 4 new = 7!
        assertEquals(20, afterTravel.activeStreakDays(startWall + 18L * dayMs));
        assertEquals(20, afterTravel.activeStreakDays(startWall + 19L * dayMs));

        // Legacy snapshot without streakDays still computes 14d streak cleanly on day 15 morning.
        Map<String, Long> legacyDaily = new LinkedHashMap<String, Long>();
        for (int d = 0; d < 14; d++) {
            legacyDaily.put(RamblerDictationStats.formatDayKey(startWall + d * dayMs), 10L);
        }
        RamblerDictationStats.StatsSnapshot legacy = new RamblerDictationStats.StatsSnapshot(
                140L, 14L, 140L, 60_000L, 0L, 0L, 0L, 140,
                RamblerDictationStats.formatDayKey(startWall + 13L * dayMs),
                10L, 1L, startWall, legacyDaily);
        assertEquals(14, legacy.activeStreakDays(startWall + 14L * dayMs));
    }

    @Test
    public void localizedFormattersAndRtlMarginsWork() {
        RamblerEnhancementsSettings.writeUiLanguage(context, "ru");
        assertTrue(RamblerDictationStats.formatWpm(context, 140).contains("слов/мин"));
        assertTrue(RamblerDictationStats.formatLatency(context, 500L).contains("мс"));
        assertTrue(RamblerDictationStats.formatTimeSaved(context, 75_000L, true).contains("мин"));
        assertTrue(RamblerDictationStats.formatShortCount(context, 1_500L).contains("тыс."));

        RamblerEnhancementsSettings.writeUiLanguage(context, "zh-Hant");
        assertTrue(RamblerDictationStats.formatWpm(context, 140).contains("字/分"));
        assertTrue(RamblerDictationStats.formatLatency(context, 1_500L).contains("秒"));
        assertTrue(RamblerDictationStats.formatTimeSaved(context, 3_660_000L, true).contains("小時"));

        RamblerEnhancementsSettings.writeUiLanguage(context, "en");
        LinearLayout card = RamblerStatsCardView.buildCard(context, false, null, null);
        LinearLayout heroBox = (LinearLayout) card.getChildAt(1);
        LinearLayout.LayoutParams heroValLp =
                (LinearLayout.LayoutParams) heroBox.getChildAt(1).getLayoutParams();
        assertTrue(heroValLp.getMarginStart() > 0);
        assertFalse(heroValLp.leftMargin > 0 && heroValLp.getMarginStart() == 0);
    }

    private static boolean edit(
            RamblerDictationDiff.Kind kind,
            String committed, String before, String selected, String after) {
        return RamblerDictationDiff.compare(committed, before, selected, after, kind).edit;
    }

    @Test
    public void changesByVoiceAreToldApartFromDictation() {
        RamblerDictationDiff.Kind replaced = RamblerDictationDiff.Kind.REPLACED;
        RamblerDictationDiff.Kind unknown = RamblerDictationDiff.Kind.UNKNOWN;
        String meeting = "Let's meet on Tuesday at noon.";
        for (RamblerDictationDiff.Kind kind : new RamblerDictationDiff.Kind[] {replaced, unknown}) {
            assertTrue(edit(kind, "Let's meet on Wednesday at noon.", meeting, "", ""));
            // Nothing is gone, but the new word isn't where the cursor is.
            assertTrue(edit(kind, "Please let's meet on Tuesday at noon.", meeting, "", ""));
            assertFalse(edit(kind, "Let's meet on Tuesday at noon, see you there!",
                    meeting, "", ""));
            assertFalse(edit(kind, "Let's meet on Tuesday or on Wednesday at noon.",
                    "Let's meet on Tuesday", "", " at noon."));
            // A long dictation in which Rambler also corrected a word nearby.
            assertFalse(edit(kind,
                    "Let's meet on Thursday at noon. I will bring the papers and some coffee for you",
                    meeting, "", ""));
        }
        // The whole text in other words, even if there is much more of it now.
        assertTrue(edit(replaced, "Dear Sir, unfortunately it is impossible for me to attend",
                "can't come", "", ""));
        assertFalse(edit(RamblerDictationDiff.Kind.APPENDED, "Tuesday", meeting, "", ""));
        assertFalse(edit(replaced, "Hello there", "", "", ""));
    }

    @Test
    public void whatGboardDidNotLookAtIsNoChange() {
        StringBuilder far = new StringBuilder();
        for (int i = 0; i < 300; i++) {
            far.append("far").append(i).append(' ');
        }
        // Gboard only gave back the text close to the cursor.
        assertFalse(edit(RamblerDictationDiff.Kind.REPLACED,
                "Hello Bob, see you soon. Bye.", far + "Hello Bob ", "", "Bye. " + far));
        assertTrue(edit(RamblerDictationDiff.Kind.REPLACED,
                "Hello Tom. Bye.", far + "Hello Bob. ", "", "Bye. " + far));
    }

    @Test
    public void selectedTextIsWhatTheUserChanges() {
        RamblerDictationDiff.Kind replaced = RamblerDictationDiff.Kind.REPLACED;
        RamblerDictationDiff.Result diff = RamblerDictationDiff.compare(
                "I like small dogs a lot", "I like ", "big dogs", " a lot", replaced);
        assertEquals("small", diff.newWords);
        assertTrue(diff.edit);
        assertTrue(edit(replaced, "Kind regards from all of us", "", "bye from us all then", ""));
        // One selected word that makes room for a real dictation.
        assertFalse(edit(replaced, "Notes: we will meet at the station and then walk home",
                "Notes: ", "todo", ""));
    }

    @Test
    public void selectedTextIsReadFromGboard() {
        EditorInfo ed = new EditorInfo();
        RamblerLearnedFixesTracker.SurroundingText text =
                RamblerLearnedFixesTracker.readSurroundingBeforeCommit(
                        new FakeSurroundingPcn(ed, new FakeSelectionPdx("I like ", "big", " dogs")), 100);
        assertEquals("I like ", text.before);
        assertEquals("big", text.selected);
        assertEquals(" dogs", text.after);
        assertEquals("", RamblerLearnedFixesTracker.readSurroundingBeforeCommit(
                new FakeSurroundingPcn(ed, new FakeSelectionPdx("I like ", "", " dogs")), 100).selected);
        // Another Gboard could print this object in its own way.
        assertEquals("", RamblerLearnedFixesTracker.readSurroundingBeforeCommit(
                new FakeSurroundingPcn(ed, "", ""), 100).selected);
    }

    /** Dictates through the hook, with Gboard's answer that it hands over the whole text. */
    private static String dictate(
            long[] elapsed, Object pcn, boolean appended, String text, long speakingMs, long waitMs) {
        elapsed[0] += 60_000L;
        RamblerDictationStats.onVoiceStart();
        elapsed[0] += speakingMs;
        RamblerDictationStats.onListeningStop();
        elapsed[0] += waitMs;
        RamblerTextPipeline.noteCommitKind(appended ? 1 : 0);
        return RamblerTextPipeline.processCommitText(pcn, text);
    }

    private static long[] useTestClock() {
        final long[] elapsed = {10_000L};
        RamblerDictationStats.setClockForTesting(new RamblerDictationStats.Clock() {
            @Override
            public long elapsedRealtime() {
                return elapsed[0];
            }

            @Override
            public long currentTimeMillis() {
                return 1_795_600_000_000L + elapsed[0];
            }
        });
        return elapsed;
    }

    @Test
    public void editsCountTheirWordsButLeaveTheSpeedAlone() {
        long[] elapsed = useTestClock();
        RamblerEnhancementsSettings.writeAppendOnly(context, false);
        EditorInfo ed = new EditorInfo();
        ed.packageName = "com.google.android.gm";

        dictate(elapsed, new FakeSurroundingPcn(ed, "", ""), true,
                "Let's meet on Tuesday at noon in the park", 3_600L, 500L);
        RamblerDictationStats.StatsSnapshot before = RamblerDictationStats.readSnapshot(context);
        assertEquals(150, before.averageWpm());

        // "Change Tuesday to Wednesday" takes four seconds and changes one word.
        dictate(elapsed,
                new FakeSurroundingPcn(ed, "Let's meet on Tuesday at noon in the park", ""), false,
                "Let's meet on Wednesday at noon in the park", 4_000L, 900L);
        RamblerDictationStats.StatsSnapshot after = RamblerDictationStats.readSnapshot(context);
        assertEquals(before.totalWords + 1L, after.totalWords);
        assertEquals(before.todayWords + 1L, after.todayWords);
        assertEquals(before.totalSessions + 1L, after.totalSessions);
        assertEquals(before.averageWpm(), after.averageWpm());
        assertEquals(before.bestWpm, after.bestWpm);
        assertEquals(before.averageLatencyMs(), after.averageLatencyMs());
        assertEquals(900L, after.lastLatencyMs);
        assertEquals(before.speedMultiplier(40), after.speedMultiplier(40), 0f);
        assertEquals(before.estimatedTimeSavedMs(40), after.estimatedTimeSavedMs(40));
    }

    @Test
    public void shortcutsSaveTheTypingOfTheirWholeText() {
        long[] elapsed = useTestClock();
        EditorInfo ed = new EditorInfo();
        ed.packageName = "com.google.android.gm";
        RamblerTextPipeline.writeSnippets(context, Collections.singletonList(
                new RamblerTextPipeline.SnippetRule("s1", "my bio",
                        "one two three four five six seven eight nine ten", true)));

        dictate(elapsed, new FakeSurroundingPcn(ed, "", ""), true, "my bio", 1_000L, 500L);
        RamblerDictationStats.StatsSnapshot stats = RamblerDictationStats.readSnapshot(context);
        assertEquals(2L, stats.totalWords);
        assertEquals(120, stats.averageWpm());
        // Typing all ten words at 40 WPM takes 15 seconds, and saying it took 1.5.
        assertEquals(13_500L, stats.estimatedTimeSavedMs(40));
        assertEquals(10f, stats.speedMultiplier(40), 0.01f);
    }

    @Test
    public void aRetryInAnotherLanguageTakesTheShortcutBack() {
        String bio = "one two three four five six seven eight nine ten";
        RamblerDictationStats.onLocalDictationCommitted(context, bio, "my bio", 8, 1_000L, 0L);
        assertEquals(14_000L, RamblerDictationStats.readSnapshot(context).estimatedTimeSavedMs(40));
        // Two words again, but in this language they are no shortcut.
        RamblerDictationStats.adjustLastCommittedText(context, "my bio", "mein bio", 0);
        assertEquals(2L, RamblerDictationStats.readSnapshot(context).totalWords);
        assertEquals(2_000L, RamblerDictationStats.readSnapshot(context).estimatedTimeSavedMs(40));
        RamblerDictationStats.adjustLastCommittedText(context, "mein bio", "my bio", 8);
        assertEquals(14_000L, RamblerDictationStats.readSnapshot(context).estimatedTimeSavedMs(40));
    }

    @Test
    public void chineseSpeedIsInTheCharactersItsUnitSays() {
        // 20 characters in 5 seconds.
        String text = "今天的天氣真的非常好我們一起去公園散步吧";
        assertEquals(20, RamblerDictationStats.countCharacters(text));
        assertEquals(10, RamblerDictationStats.countWords(text));
        assertEquals(5, RamblerDictationStats.countCharacters("我用 Gboard 打字。"));
        assertEquals(3, RamblerDictationStats.countCharacters("one two, three"));
        RamblerDictationStats.onLocalDictationCommitted(context, text, text, 0, 5_000L, 300L);

        RamblerEnhancementsSettings.writeUiLanguage(context, "zh-Hant");
        String chinese = cardText();
        assertTrue(chinese, chinese.contains("240 字/分"));
        assertTrue(chinese, chinese.contains("最高 240 字/分"));
        assertTrue(chinese, chinese.contains("平均速度"));
        assertFalse(chinese, chinese.contains("120"));

        // Everywhere else the unit is words, and so is the number.
        RamblerEnhancementsSettings.writeUiLanguage(context, "en");
        String english = cardText();
        assertTrue(english, english.contains("120 WPM"));
        assertTrue(english, english.contains("Peak 120 WPM"));
        assertFalse(english, english.contains("240"));

        // English words are the same in both.
        RamblerDictationStats.resetStats(context);
        RamblerDictationStats.onLocalDictationCommitted(
                context, "one two three four five", "one two three four five", 0, 2_000L, 0L);
        RamblerDictationStats.StatsSnapshot words = RamblerDictationStats.readSnapshot(context);
        assertEquals(150, words.averageCharactersPerMinute());
        assertEquals(150, words.peakCharactersPerMinute());
    }

    private String cardText() {
        StringBuilder out = new StringBuilder();
        collectText(RamblerStatsCardView.buildCard(context, false, null, null), out);
        return out.toString();
    }

    private static void collectText(View view, StringBuilder out) {
        if (view instanceof TextView) {
            out.append(((TextView) view).getText()).append('\n');
        }
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                collectText(((ViewGroup) view).getChildAt(i), out);
            }
        }
    }

    @Test
    public void newCountersSurviveABackupAndOldNumbersStayAsTheyWere() throws Exception {
        // From before the update, when each Chinese character was a word.
        String old = "{\"totalWords\":400,\"totalSessions\":4,\"timedWords\":400,"
                + "\"totalSpeakingMs\":100000,\"bestWpm\":260}";
        RamblerDictationStats.StatsSnapshot before = RamblerDictationStats.parseJson(old);
        assertEquals(240, before.averageWpm());
        assertEquals(240, before.averageCharactersPerMinute());
        assertEquals(260, before.peakCharactersPerMinute());
        assertEquals(500_000L, before.estimatedTimeSavedMs(40));

        RamblerDictationStats.StatsSnapshot full = new RamblerDictationStats.StatsSnapshot(
                100L, 5L, 80L, 40_000L, 1_000L, 2L, 500L, 150, "20260501", 10L, 1L, 1_000L,
                null, 1, "20260501", 7L, 30L, 60L, 280);
        assertTrue(RamblerDictationStats.restoreFromBackup(
                context, new org.json.JSONObject(RamblerDictationStats.serializeJson(full))));
        RamblerDictationStats.StatsSnapshot back = RamblerDictationStats.readSnapshot(context);
        assertEquals(7L, back.editedWords);
        assertEquals(30L, back.snippetWords);
        assertEquals(60L, back.timedExtraCharacters);
        assertEquals(280, back.peakCharactersPerMinute());
        assertEquals(full.estimatedTimeSavedMs(40), back.estimatedTimeSavedMs(40));
        assertEquals(210, back.averageCharactersPerMinute());
    }

    /** Minimal reflection-compatible fake pcn returning EditorInfo and SurroundingText. */
    @SuppressWarnings("unused")
    public static final class FakeSurroundingPcn {
        private final EditorInfo editorInfo;
        private final FakePdx pdx;

        FakeSurroundingPcn(EditorInfo editorInfo, String before, String after) {
            this(editorInfo, new FakePdx(before, after));
        }

        FakeSurroundingPcn(EditorInfo editorInfo, FakePdx pdx) {
            this.editorInfo = editorInfo;
            this.pdx = pdx;
        }

        public EditorInfo getEditorInfo() {
            return editorInfo;
        }

        public FakePdx getSurrounding(int beforeLen, int afterLen, int flags) {
            return pdx;
        }
    }

    @SuppressWarnings("unused")
    public static class FakePdx {
        private final String before;
        private final String after;

        FakePdx(String before, String after) {
            this.before = before;
            this.after = after;
        }

        public CharSequence o() {
            return before;
        }

        public CharSequence n() {
            return after;
        }
    }

    /** Prints as its whole text, as Gboard's own object does. */
    public static final class FakeSelectionPdx extends FakePdx {
        private final String whole;

        FakeSelectionPdx(String before, String selected, String after) {
            super(before, after);
            this.whole = before + selected + after;
        }

        @Override
        public String toString() {
            return whole;
        }
    }
}
