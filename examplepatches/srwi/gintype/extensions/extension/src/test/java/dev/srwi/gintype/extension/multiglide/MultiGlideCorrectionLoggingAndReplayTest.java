package dev.srwi.gintype.extension.multiglide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import dev.srwi.gintype.extension.multiglide.MultiGlideCorrectionReplay.RecordedCorrection;
import dev.srwi.gintype.extension.multiglide.MultiGlideCorrectionReplay.ReplayReport;
import dev.srwi.gintype.extension.multiglide.MultiGlideCorrectionTracker.CorrectionEvent;
import dev.srwi.gintype.extension.multiglide.MultiGlideCorrectionTracker.DecodedWordRecord;
import dev.srwi.gintype.extension.multiglide.MultiGlideCorrectionTracker.Method;
import dev.srwi.gintype.extension.multiglide.MultiGlideGeometry.KeySpec;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.TouchPoint;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.WordCandidate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class MultiGlideCorrectionLoggingAndReplayTest {

    private MultiGlideGeometry geometry;
    private MultiGlideCorrectionTracker tracker;
    private List<CorrectionEvent> events;

    @Before
    public void setUp() {
        geometry = MultiGlideGeometry.createStandardLayout(1080f, 680f, true);
        tracker = new MultiGlideCorrectionTracker();
        events = new ArrayList<>();
    }

    @After
    public void tearDown() {
        GboardMultiGlideCorrectionLogger.setTraceSinkForTesting(null);
    }

    @Test
    public void logsTopBarCandidateSelection() {
        DecodedWordRecord rec = makeRecord(1000L, "mache", "", Arrays.asList("mache", "macht", "machen"));
        tracker.onWordDecoded(rec, 1000L);

        tracker.onTopBarCandidateSelected("macht", 1850L, events::add);

        assertEquals(1, events.size());
        CorrectionEvent ev = events.get(0);
        assertEquals(Method.TOPBAR_CANDIDATE, ev.method);
        assertEquals("mache", ev.original.word);
        assertEquals("macht", ev.correctedWord);
        assertEquals(2, ev.correctedRank);
        assertEquals(850L, ev.delayMs);
    }

    @Test
    public void logsTopBarHistoryWheelReplacement() {
        tracker.onWordDecoded(makeRecord(1000L, "hallo", "", Arrays.asList("hallo", "halte")), 1000L);
        tracker.onWordDecoded(makeRecord(2000L, "welt", "hallo ", Arrays.asList("welt", "wert")), 2000L);

        tracker.onTopBarHistoryWordReplaced("hallo", "halte", 3500L, events::add);

        assertEquals(1, events.size());
        CorrectionEvent ev = events.get(0);
        assertEquals(Method.TOPBAR_HISTORY_WHEEL, ev.method);
        assertEquals("hallo", ev.original.word);
        assertEquals("halte", ev.correctedWord);
        assertEquals(2, ev.correctedRank);
    }

    @Test
    public void logsTopBarSelectAndRewriteWithAnchors() {
        tracker.onWordDecoded(makeRecord(1000L, "backfill", "the ", Arrays.asList("backfill", "backspace")), 1000L);
        tracker.onWordDecoded(makeRecord(2000L, "today", "the backfill ", Arrays.asList("today")), 2000L);

        tracker.onTopBarWordSelectedForEdit("backfill", "the ", " today", 3000L);
        assertTrue(tracker.hasPendingCorrection());

        // User retypes "backspace" and taps Space/jump-to-end
        tracker.onEditorStateObserved("the backspace", " today", true, 4200L, events::add);

        assertFalse(tracker.hasPendingCorrection());
        assertEquals(1, events.size());
        CorrectionEvent ev = events.get(0);
        assertEquals(Method.TOPBAR_SELECT_REWRITE, ev.method);
        assertEquals("backfill", ev.original.word);
        assertEquals("backspace", ev.correctedWord);
        assertEquals(2, ev.correctedRank);
    }

    @Test
    public void ignoresTopBarSelectWhenWordNotChanged() {
        tracker.onWordDecoded(makeRecord(1000L, "hallo", "ich ", Arrays.asList("hallo")), 1000L);
        tracker.onTopBarWordSelectedForEdit("hallo", "ich ", " welt", 2000L);

        tracker.onEditorStateObserved("ich hallo", " welt", true, 2500L, events::add);

        assertFalse(tracker.hasPendingCorrection());
        assertTrue(events.isEmpty());
    }

    @Test
    public void logsWholeWordBackspaceViaMg21AndRepeatedDeletes() {
        // Case A: MG-21 whole-word deletion
        tracker.onWordDecoded(makeRecord(1000L, "welt", "hallo ", Arrays.asList("welt", "wert")), 1000L);
        tracker.onWholeWordBackspaceDeleted(1500L);
        assertTrue(tracker.hasPendingCorrection());
        tracker.onEditorStateObserved("hallo wert ", "", true, 2200L, events::add);

        assertEquals(1, events.size());
        assertEquals(Method.BACKSPACE_WHOLE_WORD, events.get(0).method);
        assertEquals("welt", events.get(0).original.word);
        assertEquals("wert", events.get(0).correctedWord);

        // Case B: Repeated char-by-char Backspace until empty
        events.clear();
        tracker.onWordDecoded(makeRecord(3000L, "haus", "im ", Arrays.asList("haus", "haut")), 3000L);
        tracker.onBackspaceEditorSnapshot("im hau", 3200L);
        tracker.onBackspaceEditorSnapshot("im ha", 3300L);
        tracker.onBackspaceEditorSnapshot("im ", 3400L);
        tracker.onEditorStateObserved("im baum ", "", true, 4000L, events::add);

        assertEquals(1, events.size());
        assertEquals(Method.BACKSPACE_WHOLE_WORD, events.get(0).method);
        assertEquals("haus", events.get(0).original.word);
        assertEquals("baum", events.get(0).correctedWord);
    }

    @Test
    public void logsPartialBackspaceEditLikeBackfillToBackspace() {
        // User intended "backspace", got "backfill", deleted "fill" -> "back",
        // then MultiGlided "space" to form "backspace".
        tracker.onWordDecoded(
                makeRecord(1000L, "backfill", "press ", Arrays.asList("backfill", "backfire")),
                1000L);
        tracker.onBackspaceEditorSnapshot("press backf", 1300L);
        tracker.onBackspaceEditorSnapshot("press back", 1400L);
        assertTrue(tracker.hasPendingCorrection());

        // Intermediate MultiGlide decode for "space" must not clobber the pending correction!
        tracker.onWordDecoded(
                makeRecord(1800L, "space", "press back", Arrays.asList("space")),
                1800L);
        assertTrue(tracker.hasPendingCorrection());

        tracker.onEditorStateObserved("press backspace ", "", true, 2100L, events::add);

        assertFalse(tracker.hasPendingCorrection());
        assertEquals(1, events.size());
        CorrectionEvent ev = events.get(0);
        assertEquals(Method.BACKSPACE_PARTIAL_EDIT, ev.method);
        assertEquals("backfill", ev.original.word);
        assertEquals("backspace", ev.correctedWord);
        assertEquals(-1, ev.correctedRank);
    }

    @Test
    public void doesNotLogPureCompoundAttachmentAfterSpaceDeletion() {
        // MG-13: "Seiten " -> Backspace deletes only the trailing space -> "Seiten" -> "Seitenleiste"
        tracker.onWordDecoded(makeRecord(1000L, "Seiten", "die ", Arrays.asList("Seiten")), 1000L);
        tracker.onBackspaceEditorSnapshot("die Seiten", 1300L);
        assertFalse(tracker.hasPendingCorrection());

        tracker.onEditorStateObserved("die Seitenleiste ", "", true, 1800L, events::add);
        assertTrue(events.isEmpty());
    }

    @Test
    public void expiresStalePendingCorrectionAfterTimeout() {
        tracker.onWordDecoded(makeRecord(1000L, "mache", "", Arrays.asList("mache")), 1000L);
        tracker.onWholeWordBackspaceDeleted(1500L);
        assertTrue(tracker.hasPendingCorrection());

        tracker.onEditorStateObserved("macht ", "", true, 1500L + 25_000L, events::add);
        assertFalse(tracker.hasPendingCorrection());
        assertTrue(events.isEmpty());
    }

    @Test
    public void roundTripsThroughCorrectionLoggerAndReplayHarness() {
        List<String> jsonLines = new ArrayList<>();
        GboardMultiGlideCorrectionLogger.setTraceSinkForTesting((ctx, line) -> jsonLines.add(line));

        // Build a real swipe gesture for "hallo"
        MultiGlideInputToken swipeHallo = buildSwipe("halo", 100L, 350L);
        DecodedWordRecord rec = new DecodedWordRecord(
                1000L,
                12345,
                geometry,
                true,
                1080,
                680,
                "de",
                Arrays.asList("de", "en"),
                "halten",
                false,
                "NONE",
                "wir",
                Arrays.asList("wir"),
                "wir ",
                256,
                3.75f,
                0.25f,
                0.50f,
                Collections.singletonList(swipeHallo),
                Arrays.asList(
                        new WordCandidate("halten", 0.90f, 0.20f, -1.0f, 0.1f),
                        new WordCandidate("hallo", 0.88f, 0.18f, -1.0f, 0.2f)));
        tracker.onWordDecoded(rec, 1000L);
        tracker.onTopBarCandidateSelected(
                "hallo", 1600L, ev -> GboardMultiGlideCorrectionLogger.logCorrection(null, ev));

        // Should have emitted 1 geom line + 1 correction line
        assertEquals(2, jsonLines.size());
        assertTrue(jsonLines.get(0).startsWith("{\"type\":\"geom\""));
        assertTrue(jsonLines.get(1).startsWith("{\"type\":\"correction\""));

        List<RecordedCorrection> parsed = MultiGlideCorrectionReplay.parseJsonlLines(jsonLines);
        assertEquals(1, parsed.size());
        RecordedCorrection recorded = parsed.get(0);
        assertEquals("topbar_candidate", recorded.method);
        assertEquals("halten", recorded.originalWord);
        assertEquals("hallo", recorded.correctedWord);
        assertEquals(2, recorded.recordedRank);
        assertEquals(Arrays.asList("de", "en"), recorded.activeLangs);
        assertEquals("wir", recorded.prevWord);
        assertNotNull(recorded.geometry);
        assertEquals(1, recorded.tokens.size());

        // Replay through KineticaDtwDecoder
        MultiGlideTrie trie = new MultiGlideTrie(1024);
        trie.insert("hallo", 220, "hallo", false);
        trie.insert("halten", 120, "halten", false);
        MultiGlideBigramTable bigrams = new MultiGlideBigramTable();
        bigrams.freeze();

        ReplayReport report = MultiGlideCorrectionReplay.replay(
                parsed,
                Method.TOPBAR_CANDIDATE,
                new KineticaDtwDecoder(),
                trie,
                bigrams);
        assertEquals(1, report.total);
        assertEquals(1, report.top1Hits);
        assertEquals(1, report.top3Hits);
        assertEquals(1, report.byMethod.get("topbar_candidate").top1Hits);
    }

    private DecodedWordRecord makeRecord(
            long tsMs, String word, String preWordBaseline, List<String> topWords) {
        List<WordCandidate> candidates = new ArrayList<>();
        for (int i = 0; i < topWords.size(); i++) {
            candidates.add(new WordCandidate(
                    topWords.get(i), 1.0f - i * 0.05f, 0.1f + i * 0.02f, -1.0f, 0.1f));
        }
        return new DecodedWordRecord(
                tsMs,
                1,
                geometry,
                true,
                1080,
                680,
                "de",
                Collections.singletonList("de"),
                word,
                false,
                "NONE",
                "",
                Collections.emptyList(),
                preWordBaseline,
                256,
                3.75f,
                0.25f,
                0.50f,
                Collections.singletonList(buildSwipe("abc", 0L, 100L)),
                candidates);
    }

    private MultiGlideInputToken buildSwipe(String keys, long t0, long t1) {
        List<TouchPoint> pts = new ArrayList<>();
        long step = Math.max(1L, (t1 - t0) / Math.max(1, keys.length() - 1));
        float totalLen = 0f;
        float prevX = 0f;
        float prevY = 0f;
        for (int i = 0; i < keys.length(); i++) {
            KeySpec ks = geometry.keySpec(keys.charAt(i));
            assertNotNull(ks);
            if (i > 0) {
                totalLen += (float) Math.hypot(ks.centerX - prevX, ks.centerY - prevY);
            }
            pts.add(new TouchPoint(ks.centerX, ks.centerY, t0 + i * step, 0));
            prevX = ks.centerX;
            prevY = ks.centerY;
        }
        return MultiGlideInputToken.swipe(0, pts, totalLen, t0, t1);
    }
}
