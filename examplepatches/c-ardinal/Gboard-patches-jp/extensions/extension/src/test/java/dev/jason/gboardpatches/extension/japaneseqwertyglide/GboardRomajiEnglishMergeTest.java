package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class GboardRomajiEnglishMergeTest {
    private static final List<GboardRomajiReading> JAPANESE = Arrays.asList(
            new GboardRomajiReading("まけ", -1), new GboardRomajiReading("まえ", -3));

    @Test
    public void nonRomajiEnglishWordLeadsTheJapaneseReadings() {
        List<GboardRomajiReading> merged = GboardRomajiEnglishMerge.merge(JAPANESE,
                Arrays.asList("glide", "make", "made"));
        Assert.assertEquals(Arrays.asList("glide", "まけ", "まえ", "make"), texts(merged));
        Assert.assertTrue(merged.get(0).score > merged.get(1).score);
        Assert.assertTrue(merged.get(3).score < merged.get(2).score);
    }

    @Test
    public void romajiReadableEnglishWordsFollowTheJapaneseReadings() {
        List<GboardRomajiReading> merged = GboardRomajiEnglishMerge.merge(JAPANESE,
                Arrays.asList("make", "Make", "mate"));
        Assert.assertEquals(Arrays.asList("まけ", "まえ", "make", "mate"), texts(merged));
    }

    @Test
    public void englishAloneFillsAnEmptyJapaneseResultAndShortWordsAreDropped() {
        Assert.assertEquals(Arrays.asList("glide", "slide"), texts(GboardRomajiEnglishMerge.merge(
                Collections.<GboardRomajiReading>emptyList(), Arrays.asList("a", "glide", "slide", "guide"))));
        Assert.assertEquals(Arrays.asList("まけ", "まえ"), texts(GboardRomajiEnglishMerge.merge(JAPANESE, null)));
    }

    @Test
    public void englishWordLeadsOnlyWhenItStartsAndEndsOnTheStrokeEndpoints() {
        List<GboardRomajiReading> japanese = Arrays.asList(
                new GboardRomajiReading("だいじょうぶ", -1), new GboardRomajiReading("だいじょぶ", -2));
        Assert.assertEquals(Arrays.asList("だいじょうぶ", "だいじょぶ", "fashionista"),
                texts(GboardRomajiEnglishMerge.merge(japanese, Arrays.asList("fashionista"), "ds", "uy")));
        Assert.assertEquals(Arrays.asList("glide", "まけ", "まえ"),
                texts(GboardRomajiEnglishMerge.merge(JAPANESE, Arrays.asList("glide"), "gh", "ew")));
        Assert.assertEquals(Arrays.asList("まけ", "まえ", "lupus"),
                texts(GboardRomajiEnglishMerge.merge(JAPANESE, Arrays.asList("lupus"), "kj", "uy")));
        Assert.assertTrue(GboardRomajiEnglishMerge.matchesEndpoints("Glide", "gf", "er"));
        Assert.assertFalse(GboardRomajiEnglishMerge.matchesEndpoints("glide", "fd", "er"));
    }

    @Test
    public void romajiDetectionFollowsTheKanaTable() {
        Assert.assertTrue(GboardRomajiEnglishMerge.isRomaji("make"));
        Assert.assertTrue(GboardRomajiEnglishMerge.isRomaji("home"));
        Assert.assertTrue(GboardRomajiEnglishMerge.isRomaji("ramen"));
        Assert.assertFalse(GboardRomajiEnglishMerge.isRomaji("glide"));
        Assert.assertFalse(GboardRomajiEnglishMerge.isRomaji("keyboard"));
    }

    private static List<String> texts(List<GboardRomajiReading> readings) {
        List<String> texts = new ArrayList<String>();
        for (GboardRomajiReading reading : readings) {
            texts.add(reading.text);
        }
        return texts;
    }
}
