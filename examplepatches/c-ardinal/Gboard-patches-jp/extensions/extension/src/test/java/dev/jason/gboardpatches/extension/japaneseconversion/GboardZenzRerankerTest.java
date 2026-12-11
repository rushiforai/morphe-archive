package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import fake.gboard.FakeJapaneseIme;

@RunWith(RobolectricTestRunner.class)
public final class GboardZenzRerankerTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final RecordingScorer scorer = new RecordingScorer();
    private FakeJapaneseIme ime;

    @Before
    public void setUp() {
        GboardPatchesSettings.preferencesOrNull(context).edit()
                .putBoolean(GboardJapaneseConversionSettings.ZENZ_ENABLED, true).commit();
        GboardJapaneseConversionSettings.invalidate();
        ime = new FakeJapaneseIme(context);
        ime.setComposing("のります");
        ime.G.beforeCursor = "前の行\n雑誌にのります";
    }

    @After
    public void tearDown() {
        GboardJapaneseConversionSettings.invalidate();
    }

    @Test
    public void movesTheCandidateZenzClearlyPrefersToTheFront() throws Exception {
        FakeJapaneseIme.Candidate ride = FakeJapaneseIme.mozc("乗ります", "");
        FakeJapaneseIme.Candidate publish = FakeJapaneseIme.mozc("載ります", "");
        FakeJapaneseIme.Candidate seaweed = FakeJapaneseIme.mozc("海苔ます", "");
        scorer.scores = new float[] {-3.2f, -0.1f, -10f};
        GboardZenzReranker reranker = new GboardZenzReranker(scorer, new ZenzRerankPolicy(1.0f));
        List<Object> candidates = Arrays.<Object>asList(ride, publish, seaweed);

        // The first render returns Mozc's order and starts scoring in the background.
        assertEquals(candidates, reranker.transform(render(candidates), candidates));
        List<Object> reordered = awaitChange(reranker, candidates);

        assertEquals(Arrays.<Object>asList(publish, ride, seaweed), reordered);
        assertEquals("雑誌に", scorer.leftContexts.get(0));
        assertEquals("のります", scorer.readings.get(0));
        assertEquals(Arrays.asList("乗ります", "載ります", "海苔ます"), scorer.candidates.get(0));
    }

    @Test
    public void keepsMozcsOrderWhenTheLeadIsSmall() throws Exception {
        scorer.scores = new float[] {-1.0f, -0.5f};
        GboardZenzReranker reranker = new GboardZenzReranker(scorer, new ZenzRerankPolicy(1.0f));
        List<Object> candidates = Arrays.<Object>asList(
                FakeJapaneseIme.mozc("乗ります", ""), FakeJapaneseIme.mozc("載ります", ""));

        reranker.transform(render(candidates), candidates);
        awaitScored();
        assertEquals(candidates, reranker.transform(render(candidates), candidates));
    }

    @Test
    public void scoresOnlyMozcConversionsOfTheReading() throws Exception {
        scorer.scores = new float[] {0f, 0f};
        GboardZenzReranker reranker = new GboardZenzReranker(scorer, new ZenzRerankPolicy(1.0f));
        FakeJapaneseIme.Candidate prediction = FakeJapaneseIme.mozc("乗りますか", "のりますか");
        List<Object> candidates = Arrays.<Object>asList(prediction,
                FakeJapaneseIme.mozc("乗ります", ""), FakeJapaneseIme.mozc("載ります", ""));

        reranker.transform(render(candidates), candidates);
        awaitScored();
        assertEquals(Arrays.asList("乗ります", "載ります"), scorer.candidates.get(0));
    }

    @Test
    public void doesNothingWhenZenzIsOff() {
        GboardPatchesSettings.preferencesOrNull(context).edit()
                .putBoolean(GboardJapaneseConversionSettings.ZENZ_ENABLED, false).commit();
        GboardJapaneseConversionSettings.invalidate();
        GboardZenzReranker reranker = new GboardZenzReranker(scorer, new ZenzRerankPolicy(1.0f));
        List<Object> candidates = Arrays.<Object>asList(
                FakeJapaneseIme.mozc("乗ります", ""), FakeJapaneseIme.mozc("載ります", ""));

        assertSame(candidates, reranker.transform(render(candidates), candidates));
        assertEquals(0, scorer.calls());
    }

    private CandidateRender render(List<Object> candidates) {
        return new CandidateRender(ime, new Object(), candidates, null, false);
    }

    private List<Object> awaitChange(GboardZenzReranker reranker, List<Object> candidates)
            throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5_000;
        while (System.currentTimeMillis() < deadline) {
            List<Object> result = reranker.transform(render(candidates), candidates);
            if (!result.equals(candidates)) {
                return result;
            }
            Thread.sleep(10);
        }
        throw new AssertionError("zenz never reordered the row");
    }

    private void awaitScored() throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5_000;
        while (scorer.calls() == 0 && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        // The result is cached right after the scorer returns.
        Thread.sleep(50);
        assertEquals(1, scorer.calls());
    }

    private static final class RecordingScorer implements CandidateScorer {
        volatile float[] scores;
        final List<String> leftContexts = new CopyOnWriteArrayList<>();
        final List<String> readings = new CopyOnWriteArrayList<>();
        final List<List<String>> candidates = new CopyOnWriteArrayList<>();

        @Override
        public float[] score(Context context, String leftContext, String reading, List<String> texts) {
            leftContexts.add(leftContext);
            readings.add(reading);
            candidates.add(new ArrayList<>(texts));
            return scores;
        }

        int calls() {
            return candidates.size();
        }
    }
}
