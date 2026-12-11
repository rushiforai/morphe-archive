package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class GboardMozcCompositionTest {
    @Test
    public void eventsArePrefixedSoftmaxWeightedAndMerged() {
        Map<String, Double> events = GboardMozcComposition.compositionEvents("きょう", Arrays.asList(
                new GboardRomajiReading("あした", 0),
                new GboardRomajiReading("あいた", -1),
                new GboardRomajiReading("あした", -1),
                new GboardRomajiReading("", 5)));
        Assert.assertEquals(Arrays.asList("きょうあした", "きょうあいた"), new ArrayList<String>(events.keySet()));
        double e = Math.exp(-1);
        double total = 1 + 2 * e;
        Assert.assertEquals((1 + e) / total, events.get("きょうあした"), 1e-9);
        Assert.assertEquals(e / total, events.get("きょうあいた"), 1e-9);
    }

    @Test
    public void composableAcceptsHiraganaLongVowelAndLatinLetters() {
        Assert.assertTrue(GboardMozcComposition.isComposable("らーめん"));
        Assert.assertTrue(GboardMozcComposition.isComposable(""));
        Assert.assertTrue(GboardMozcComposition.isComposable("glide"));
        Assert.assertTrue(GboardMozcComposition.isComposable("ｇｌｉｄｅ"));
        Assert.assertFalse(GboardMozcComposition.isComposable("ラーメン"));
        Assert.assertFalse(GboardMozcComposition.isComposable("明日"));
        Assert.assertFalse(GboardMozcComposition.isComposable("a1"));
    }

    @Test
    public void latinMeansAsciiLettersOnly() {
        Assert.assertTrue(GboardMozcComposition.isLatin("glide"));
        Assert.assertTrue(GboardMozcComposition.isLatin("don't"));
        Assert.assertFalse(GboardMozcComposition.isLatin("きょう"));
        Assert.assertFalse(GboardMozcComposition.isLatin("ｇｌｉｄｅ"));
        Assert.assertFalse(GboardMozcComposition.isLatin(""));
    }

    @Test
    public void sumireRowsAreParsed() {
        GboardRomajiReading reading = GboardSumireGlideNative.parse("あした\t-2.5");
        Assert.assertEquals("あした", reading.text);
        Assert.assertEquals(-2.5, reading.score, 0);
        Assert.assertEquals(0, GboardSumireGlideNative.parse("あした").score, 0);
        Assert.assertEquals(0, GboardSumireGlideNative.parse("あした\tnan?").score, 0);
        Assert.assertNull(GboardSumireGlideNative.parse("\t1"));
        Assert.assertNull(GboardSumireGlideNative.parse(null));
    }

    @Test
    public void sendBuildsAnUpdateCompositionCommandAfterTheKanaComposition() throws Exception {
        Object ime = ime("きょう");
        Assert.assertTrue(GboardMozcComposition.send(ime, Arrays.asList(
                new GboardRomajiReading("あした", 0), new GboardRomajiReading("あいた", -1))));
        List<?> sent = (List<?>) field(field(ime, "b"), "sent");
        Assert.assertEquals(1, sent.size());
        Object input = sent.get(0);
        Assert.assertEquals(5, field(input, "c"));
        Assert.assertEquals(1 | 8, field(input, "b"));
        Object command = field(input, "f");
        Assert.assertEquals(26, field(command, "c"));
        Assert.assertEquals(1, field(command, "b"));
        List<?> events = (List<?>) field(command, "h");
        Assert.assertEquals(2, events.size());
        Assert.assertEquals("きょうあした", field(events.get(0), "c"));
        Assert.assertEquals(3, field(events.get(0), "b"));
        Assert.assertEquals("きょうあいた", field(events.get(1), "c"));
        Assert.assertTrue((Double) field(events.get(0), "d") > (Double) field(events.get(1), "d"));
        Assert.assertSame(field(ime, "h"), field(field(ime, "b"), "callback"));
    }

    @Test
    public void sendDeclinesWithoutAnImeOrOverAConvertedComposition() throws Exception {
        List<GboardRomajiReading> readings = Collections.singletonList(new GboardRomajiReading("あした", 0));
        Assert.assertFalse(GboardMozcComposition.send(null, readings));
        Object ime = ime("明日");
        Assert.assertFalse(GboardMozcComposition.send(ime, readings));
        Assert.assertTrue(((List<?>) field(field(ime, "b"), "sent")).isEmpty());
    }

    private static Object ime(String composing) throws Exception {
        return Class.forName("MozcCompositionImeFixture").getConstructor(String.class).newInstance(composing);
    }

    private static Object field(Object target, String name) throws Exception {
        Field field = target.getClass().getField(name);
        return field.get(target);
    }
}
