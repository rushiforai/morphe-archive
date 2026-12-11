package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.os.Looper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import fake.gboard.FakeJapaneseIme;

/** Zenz reordering with failing scorers, the cache, odd rows and a shown live conversion. */
@RunWith(RobolectricTestRunner.class)
public final class GboardZenzRerankerEdgeCaseTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private FakeJapaneseIme ime;

    @Before
    public void setUp() {
        settings(true, false);
        ime = new FakeJapaneseIme(context);
        ime.setComposing("のります");
        ime.G.beforeCursor = "雑誌にのります";
    }

    @After
    public void tearDown() {
        settings(false, false);
        // Clears a live conversion a test left shown.
        GboardLiveConversion.instance().onCandidates(
                new CandidateRender(ime, new Object(), new ArrayList<Object>(), null, false),
                new ArrayList<Object>());
        GboardJapaneseConversionSettings.invalidate();
    }

    @Test
    public void aScorerFailureKeepsMozcsOrder() throws Exception {
        Scorer scorer = new Scorer(null);
        scorer.fail = true;
        GboardZenzReranker reranker = reranker(scorer, 1.0f);
        List<Object> row = row("乗ります", "載ります");

        assertSame(row, reranker.transform(render(row), row));
        scorer.awaitCalls(1);
        Thread.sleep(50);
        assertEquals(row, reranker.transform(render(row), row));
    }

    @Test
    public void scoresOfTheWrongLengthAreIgnored() throws Exception {
        Scorer scorer = new Scorer(new float[] {-9f, 0f, 0f});
        GboardZenzReranker reranker = reranker(scorer, 1.0f);
        List<Object> row = row("乗ります", "載ります");

        reranker.transform(render(row), row);
        scorer.awaitCalls(1);
        Thread.sleep(50);
        assertEquals(row, reranker.transform(render(row), row));
    }

    @Test
    public void cachedScoresAreReusedWithoutScoringAgain() throws Exception {
        Scorer scorer = new Scorer(new float[] {-5f, -1f});
        GboardZenzReranker reranker = reranker(scorer, 1.0f);
        List<Object> row = row("乗ります", "載ります");

        reranker.transform(render(row), row);
        scorer.awaitCalls(1);
        Thread.sleep(50);
        for (int i = 0; i < 3; i++) {
            List<Object> result = reranker.transform(render(row), row);
            assertSame(row.get(1), result.get(0));
        }
        Thread.sleep(50);
        assertEquals(1, scorer.calls.get());
    }

    @Test
    public void anotherContextIsScoredAgain() throws Exception {
        Scorer scorer = new Scorer(new float[] {-1f, -1f});
        GboardZenzReranker reranker = reranker(scorer, 1.0f);
        List<Object> row = row("乗ります", "載ります");

        reranker.transform(render(row), row);
        scorer.awaitCalls(1);
        ime.G.beforeCursor = "車にのります";
        reranker.transform(render(row), row);
        scorer.awaitCalls(2);
        assertEquals(Arrays.asList("雑誌に", "車に"), scorer.leftContexts);
    }

    @Test
    public void rowsWithFewerThanTwoConversionsAreNotScored() throws Exception {
        Scorer scorer = new Scorer(new float[] {0f, 0f});
        GboardZenzReranker reranker = reranker(scorer, 1.0f);

        List<Object> single = row("乗ります");
        assertSame(single, reranker.transform(render(single), single));
        List<Object> withPrediction = Arrays.<Object>asList(FakeJapaneseIme.mozc("乗ります", ""),
                FakeJapaneseIme.mozc("乗りますか", "のりますか"));
        assertSame(withPrediction, reranker.transform(render(withPrediction), withPrediction));
        Thread.sleep(100);
        assertEquals(0, scorer.calls.get());
    }

    @Test
    public void nonKanaCompositionsAreNotScored() throws Exception {
        Scorer scorer = new Scorer(new float[] {0f, 0f});
        GboardZenzReranker reranker = reranker(scorer, 1.0f);
        List<Object> row = row("乗ります", "載ります");

        for (String composing : Arrays.asList("ノリマス", "norimasu", "")) {
            ime.setComposing(composing);
            assertSame(row, reranker.transform(render(row), row));
        }
        Thread.sleep(100);
        assertEquals(0, scorer.calls.get());
    }

    @Test
    public void onlyTheFirstEightConversionsAreScoredAndTheMoveStaysAmongThem() throws Exception {
        float[] scores = new float[GboardZenzReranker.MAX_CANDIDATES];
        Arrays.fill(scores, -9f);
        scores[7] = 0f;
        Scorer scorer = new Scorer(scores);
        GboardZenzReranker reranker = reranker(scorer, 1.0f);
        List<Object> row = new ArrayList<Object>();
        row.add(FakeJapaneseIme.mozc("乗りますか", "のりますか"));
        for (int i = 0; i < 10; i++) {
            row.add(FakeJapaneseIme.mozc("候補" + i, ""));
        }

        reranker.transform(render(row), row);
        scorer.awaitCalls(1);
        assertEquals(GboardZenzReranker.MAX_CANDIDATES, scorer.texts.get(0).size());
        List<Object> result = awaitChange(reranker, row);
        // The prediction keeps its place; 候補7 moves in front of the first conversion.
        assertSame(row.get(0), result.get(0));
        assertSame(row.get(8), result.get(1));
        assertSame(row.get(1), result.get(2));
        assertEquals(row.size(), result.size());
    }

    @Test
    public void scoresTheReadingBehindAShownLiveConversion() throws Exception {
        settings(true, true);
        FakeJapaneseIme.Candidate today = FakeJapaneseIme.mozc("今日", "きょう");
        FakeJapaneseIme.Candidate capital = FakeJapaneseIme.mozc("京", "きょう");
        List<Object> row = Arrays.<Object>asList(today, capital);
        ime.setComposing("きょう");
        GboardLiveConversion.instance().onCandidates(render(row), row);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300));
        assertEquals("今日", ime.composing());
        ime.G.beforeCursor = "雑誌に今日";

        Scorer scorer = new Scorer(new float[] {0f, 0f});
        reranker(scorer, 1.0f).transform(render(row), row);
        scorer.awaitCalls(1);
        assertEquals("きょう", scorer.readings.get(0));
        assertEquals("雑誌に", scorer.leftContexts.get(0));
    }

    @Test
    public void aLongCompositionKeepsTheCommittedTextAsContext() throws Exception {
        StringBuilder composing = new StringBuilder();
        for (int i = 0; i < 70; i++) {
            composing.append('あ');
        }
        ime.setComposing(composing.toString());
        ime.G.beforeCursor = "昨日、" + composing;

        Scorer scorer = new Scorer(new float[] {0f, 0f});
        List<Object> row = row("亜", "阿");
        reranker(scorer, 1.0f).transform(render(row), row);
        scorer.awaitCalls(1);
        assertEquals("昨日、", scorer.leftContexts.get(0));
    }

    private GboardZenzReranker reranker(Scorer scorer, float margin) {
        return new GboardZenzReranker(scorer, new ZenzRerankPolicy(margin));
    }

    private CandidateRender render(List<Object> candidates) {
        return new CandidateRender(ime, new Object(), candidates, null, false);
    }

    private static List<Object> row(String... texts) {
        List<Object> row = new ArrayList<Object>();
        for (String text : texts) {
            row.add(FakeJapaneseIme.mozc(text, ""));
        }
        return row;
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

    private void settings(boolean zenz, boolean liveConversion) {
        GboardPatchesSettings.preferencesOrNull(context).edit()
                .putBoolean(GboardJapaneseConversionSettings.ZENZ_ENABLED, zenz)
                .putBoolean(GboardJapaneseConversionSettings.LIVE_CONVERSION_ENABLED, liveConversion)
                .putInt(GboardJapaneseConversionSettings.LIVE_CONVERSION_DELAY_MS, 300)
                .commit();
        GboardJapaneseConversionSettings.invalidate();
    }

    private static final class Scorer implements CandidateScorer {
        private final float[] scores;
        volatile boolean fail;
        final AtomicInteger calls = new AtomicInteger();
        final List<String> leftContexts = new CopyOnWriteArrayList<>();
        final List<String> readings = new CopyOnWriteArrayList<>();
        final List<List<String>> texts = new CopyOnWriteArrayList<>();

        Scorer(float[] scores) {
            this.scores = scores;
        }

        @Override
        public float[] score(Context context, String leftContext, String reading, List<String> candidates) {
            leftContexts.add(leftContext);
            readings.add(reading);
            texts.add(new ArrayList<>(candidates));
            calls.incrementAndGet();
            if (fail) {
                throw new IllegalStateException("model missing");
            }
            return scores;
        }

        void awaitCalls(int expected) throws InterruptedException {
            long deadline = System.currentTimeMillis() + 5_000;
            while (calls.get() < expected && System.currentTimeMillis() < deadline) {
                Thread.sleep(10);
            }
            assertEquals(expected, calls.get());
        }
    }
}
