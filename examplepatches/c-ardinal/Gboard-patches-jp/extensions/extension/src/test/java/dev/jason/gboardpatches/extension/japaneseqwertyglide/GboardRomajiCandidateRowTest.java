package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
public final class GboardRomajiCandidateRowTest {
    /** Any object of the app class loader: the row resolves the candidate builder through it. */
    private static final Object KEYBOARD = new Object() {
    };
    private static final List<GboardRomajiReading> READINGS = Arrays.asList(
            new GboardRomajiReading("きょう", 0),
            new GboardRomajiReading("きよう", -1),
            new GboardRomajiReading("きょう", -2),
            new GboardRomajiReading("lupus", -3));

    @After
    public void tearDown() {
        GboardRomajiCandidateRow.clear();
    }

    @Test
    public void alternativesAreTheOtherDistinctReadingsWhileTheCompositionMatches() {
        Assert.assertEquals(Arrays.asList("きよう", "lupus"),
                texts(GboardRomajiCandidateRow.alternatives("あ", READINGS, "あきょう")));
        Assert.assertEquals(Arrays.asList("きょう", "lupus"),
                texts(GboardRomajiCandidateRow.alternatives("あ", READINGS, "あきよう")));
        Assert.assertTrue(GboardRomajiCandidateRow.alternatives("あ", READINGS, "あきょうは").isEmpty());
        Assert.assertTrue(GboardRomajiCandidateRow.alternatives("あ", READINGS, "きょう").isEmpty());
        Assert.assertTrue(GboardRomajiCandidateRow.alternatives("", READINGS, "").isEmpty());
    }

    @Test
    public void malformedAndFarBehindKanaReadingsAreDropped() {
        List<GboardRomajiReading> readings = Arrays.asList(
                new GboardRomajiReading("きょう", -1),
                new GboardRomajiReading("ょう", -1.5),
                new GboardRomajiReading("ーきょ", -2),
                new GboardRomajiReading("きよう", -3),
                new GboardRomajiReading("きょうう", -1 - GboardRomajiCandidateRow.MAX_SCORE_GAP - 0.1),
                new GboardRomajiReading("lupus", -100));
        Assert.assertEquals(Arrays.asList("きよう", "lupus"),
                texts(GboardRomajiCandidateRow.alternatives("", readings, "きょう")));
    }

    @Test
    public void alternativesAreCapped() {
        List<GboardRomajiReading> many = new ArrayList<GboardRomajiReading>();
        for (int i = 0; i < 10; i++) {
            many.add(new GboardRomajiReading("r" + i, -i));
        }
        Assert.assertEquals(GboardRomajiCandidateRow.MAX_ALTERNATIVES,
                GboardRomajiCandidateRow.alternatives("", many, "r0").size());
    }

    @Test
    public void augmentInsertsAlternativesAfterTheFirstCandidateAndSkipsShownOnes() {
        observe("きょう");
        GboardRomajiCandidateRow.remember("", READINGS, new Object(), new RecordingDelivery());
        List<Object> stock = Arrays.<Object>asList(candidate("今日", null), candidate("lupus", null), candidate("京", null));
        List<?> result = (List<?>) GboardRomajiCandidateRow.augmentCandidates(KEYBOARD, stock);
        Assert.assertEquals(Arrays.asList("今日", GboardRomajiCandidateRow.MARKER + "きよう", "lupus", "京"), candidateTexts(result));
        Assert.assertTrue(field(result.get(1), "m") instanceof GboardRomajiCandidateRow.Alternative);
    }

    @Test
    public void augmentKeepsTheStockListWhenTheCompositionChanged() {
        observe("きょうは");
        GboardRomajiCandidateRow.remember("", READINGS, new Object(), new RecordingDelivery());
        List<Object> stock = Collections.<Object>singletonList(candidate("今日は", null));
        Assert.assertSame(stock, GboardRomajiCandidateRow.augmentCandidates(KEYBOARD, stock));
    }

    @Test
    public void augmentKeepsTheStockListWithoutAGlide() {
        observe("きょう");
        List<Object> stock = Collections.<Object>singletonList(candidate("今日", null));
        Assert.assertSame(stock, GboardRomajiCandidateRow.augmentCandidates(KEYBOARD, stock));
    }

    @Test
    public void selectingAnAlternativeReplacesTheComposition() {
        Object ime = observe("あきょう");
        Object context = new Object();
        RecordingDelivery delivery = new RecordingDelivery();
        GboardRomajiCandidateRow.remember("あ", READINGS, context, delivery);
        List<?> result = (List<?>) GboardRomajiCandidateRow.augmentCandidates(KEYBOARD,
                Collections.<Object>singletonList(candidate("明日", null)));
        Object alternative = result.get(1);

        Assert.assertTrue(GboardRomajiCandidateRow.selectCandidate(ime, alternative, false));
        Assert.assertTrue(delivery.calls.isEmpty());
        Assert.assertTrue(GboardRomajiCandidateRow.selectCandidate(ime, alternative, true));
        Assert.assertEquals(Collections.singletonList("あ+きよう"), delivery.calls);
        Assert.assertSame(context, delivery.context);
    }

    @Test
    public void stockCandidatesAreLeftToMozc() {
        Assert.assertFalse(GboardRomajiCandidateRow.selectCandidate(new Object(), candidate("今日", new Object()), true));
        Assert.assertFalse(GboardRomajiCandidateRow.selectCandidate(new Object(), null, true));
    }

    private static Object observe(String composing) {
        Object ime;
        try {
            ime = Class.forName("MozcCompositionImeFixture").getConstructor(String.class).newInstance(composing);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
        GboardJapaneseRomajiGlide.observeIme(ime);
        return ime;
    }

    private static Object candidate(String text, Object data) {
        try {
            return Class.forName("ozm").getConstructor(CharSequence.class, Object.class).newInstance(text, data);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    private static Object field(Object target, String name) {
        try {
            return target.getClass().getField(name).get(target);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    private static List<String> texts(List<GboardRomajiReading> readings) {
        List<String> texts = new ArrayList<String>();
        for (GboardRomajiReading reading : readings) {
            texts.add(reading.text);
        }
        return texts;
    }

    private static List<String> candidateTexts(List<?> candidates) {
        List<String> texts = new ArrayList<String>();
        for (Object candidate : candidates) {
            texts.add(field(candidate, "a").toString());
        }
        return texts;
    }

    private static final class RecordingDelivery implements GboardRomajiCandidateRow.Delivery {
        final List<String> calls = new ArrayList<String>();
        Object context;

        @Override
        public void replace(Object ime, Object context, String prefix, GboardRomajiReading reading) {
            calls.add(prefix + "+" + reading.text);
            this.context = context;
        }
    }
}
