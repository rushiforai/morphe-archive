package dev.jason.gboardpatches.extension.japaneseconversion;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.Test;

public final class ZenzPromptTest {
    @Test
    public void promptWrapsContextAndKatakanaReadingInZenzTags() {
        String prompt = ZenzPrompt.build("雑誌に", "のります");
        assertEquals("雑誌にノリマス", prompt);
        // The tags encode as the private-use code points U+EE00..U+EE02 (UTF-8 EE B8 80..82), as zenz expects.
        byte[] bytes = prompt.getBytes(StandardCharsets.UTF_8);
        assertEquals((byte) 0xEE, bytes[0]);
        assertEquals((byte) 0xB8, bytes[1]);
        assertEquals((byte) 0x82, bytes[2]);
    }

    @Test
    public void leftContextDropsTheCompositionAndEarlierLines() {
        assertEquals("雑誌に", ZenzPrompt.leftContext("前の行\n雑誌にのります", "のります"));
        assertEquals("", ZenzPrompt.leftContext(null, "のります"));
        assertEquals("abc", ZenzPrompt.leftContext("abc", ""));
    }

    @Test
    public void leftContextKeepsTheLastCharactersWithoutSplittingSurrogates() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < ZenzPrompt.MAX_CONTEXT; i++) {
            text.append('あ');
        }
        String longText = "😀" + text;
        String context = ZenzPrompt.leftContext(longText, "");
        assertEquals(ZenzPrompt.MAX_CONTEXT, context.length());

        String withEmojiAtCut = "x" + "😀" + text.substring(1);
        String cut = ZenzPrompt.leftContext(withEmojiAtCut, "");
        assertFalse(Character.isLowSurrogate(cut.charAt(0)));
    }

    @Test
    public void kanaConversionsAreInverse() {
        assertEquals("キョウハ", ZenzPrompt.toKatakana("きょうは"));
        assertEquals("きょうは", ZenzPrompt.toHiragana("キョウハ"));
        assertEquals("コーヒー", ZenzPrompt.toKatakana("こーひー"));
    }

    @Test
    public void onlyHiraganaCompositionsAreReadings() {
        assertTrue(ZenzPrompt.isReading("きょう"));
        assertTrue(ZenzPrompt.isReading("こーひー"));
        assertFalse(ZenzPrompt.isReading("今日"));
        assertFalse(ZenzPrompt.isReading("abc"));
        assertFalse(ZenzPrompt.isReading(""));
        assertFalse(ZenzPrompt.isReading(null));
    }
}
