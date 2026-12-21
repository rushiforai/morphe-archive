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
}
