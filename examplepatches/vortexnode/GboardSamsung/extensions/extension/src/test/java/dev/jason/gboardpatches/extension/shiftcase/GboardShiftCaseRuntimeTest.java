package dev.jason.gboardpatches.extension.shiftcase;

import org.junit.Assert;
import org.junit.Test;

import java.util.Locale;

public class GboardShiftCaseRuntimeTest {
    @Test
    public void extractsWordAtEndAndInside() {
        GboardShiftCaseRuntime.WordBounds atEnd =
                GboardShiftCaseRuntime.extractWordAroundCursor("Привет мир", "!");
        Assert.assertNotNull(atEnd);
        Assert.assertEquals("мир", atEnd.word);
        Assert.assertEquals(3, atEnd.leftLen);
        Assert.assertEquals(0, atEnd.rightLen);

        GboardShiftCaseRuntime.WordBounds inside =
                GboardShiftCaseRuntime.extractWordAroundCursor("при", "вет ");
        Assert.assertNotNull(inside);
        Assert.assertEquals("привет", inside.word);
        Assert.assertEquals(3, inside.leftLen);
        Assert.assertEquals(3, inside.rightLen);
    }

    @Test
    public void returnsNullAfterWhitespaceOrOnDigits() {
        Assert.assertNull(GboardShiftCaseRuntime.extractWordAroundCursor("привет ", "мир"));
        Assert.assertNull(GboardShiftCaseRuntime.extractWordAroundCursor("12345", ""));
        Assert.assertNull(GboardShiftCaseRuntime.extractWordAroundCursor("", "word"));
    }

    @Test
    public void cyclesCyrillicAndLatinCase() {
        Locale ru = Locale.forLanguageTag("ru");
        String step1 = GboardShiftCaseRuntime.transformWordCase("привет", GboardShiftCaseSettings.MODE_CYCLE, ru);
        Assert.assertEquals("Привет", step1);
        String step2 = GboardShiftCaseRuntime.transformWordCase(step1, GboardShiftCaseSettings.MODE_CYCLE, ru);
        Assert.assertEquals("ПРИВЕТ", step2);
        String step3 = GboardShiftCaseRuntime.transformWordCase(step2, GboardShiftCaseSettings.MODE_CYCLE, ru);
        Assert.assertEquals("привет", step3);
    }

    @Test
    public void capitalizeModeStopsAtTitleCase() {
        Locale en = Locale.ENGLISH;
        Assert.assertEquals("Hello",
                GboardShiftCaseRuntime.transformWordCase("hello", GboardShiftCaseSettings.MODE_CAPITALIZE, en));
        Assert.assertEquals("Hello",
                GboardShiftCaseRuntime.transformWordCase("Hello", GboardShiftCaseSettings.MODE_CAPITALIZE, en));
    }

    @Test
    public void respectsTurkishLocale() {
        Locale tr = Locale.forLanguageTag("tr");
        Assert.assertEquals("İstanbul",
                GboardShiftCaseRuntime.transformWordCase("istanbul", GboardShiftCaseSettings.MODE_CAPITALIZE, tr));
    }

    @Test
    public void capitalizeInsideLowercaseWordReplacesOnlyLeftPrefixWithoutMovingCursor() {
        GboardShiftCaseRuntime.WordBounds bounds =
                GboardShiftCaseRuntime.extractWordAroundCursor("пере", "ключатель");
        Assert.assertNotNull(bounds);
        String transformed = GboardShiftCaseRuntime.transformWordCase(
                bounds.word, GboardShiftCaseSettings.MODE_CAPITALIZE, Locale.forLanguageTag("ru"));
        Assert.assertEquals("Переключатель", transformed);

        GboardShiftCaseRuntime.ReplacementPlan plan =
                GboardShiftCaseRuntime.buildReplacementPlan(bounds, transformed);
        Assert.assertEquals(4, plan.deleteBefore);
        Assert.assertEquals(0, plan.deleteAfter);
        Assert.assertEquals("Пере", plan.commitText);
        Assert.assertEquals(4, plan.targetLeftOffset);
        Assert.assertEquals(0, plan.stepsBackCodePoints);
    }

    @Test
    public void fullWordCaseChangeInsideLongWordComputesExactStepsBack() {
        GboardShiftCaseRuntime.WordBounds bounds =
                GboardShiftCaseRuntime.extractWordAroundCursor("Пе", "реключатель");
        Assert.assertNotNull(bounds);
        String transformed = GboardShiftCaseRuntime.transformWordCase(
                bounds.word, GboardShiftCaseSettings.MODE_CYCLE, Locale.forLanguageTag("ru"));
        Assert.assertEquals("ПЕРЕКЛЮЧАТЕЛЬ", transformed);

        GboardShiftCaseRuntime.ReplacementPlan plan =
                GboardShiftCaseRuntime.buildReplacementPlan(bounds, transformed);
        Assert.assertEquals(2, plan.deleteBefore);
        Assert.assertEquals(11, plan.deleteAfter);
        Assert.assertEquals("ПЕРЕКЛЮЧАТЕЛЬ", plan.commitText);
        Assert.assertEquals(2, plan.targetLeftOffset);
        Assert.assertEquals(11, plan.stepsBackCodePoints);
    }
}
