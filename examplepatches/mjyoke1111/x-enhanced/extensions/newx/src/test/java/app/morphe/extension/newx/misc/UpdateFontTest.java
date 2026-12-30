package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class UpdateFontTest {

    @Test
    public void recognizesTextDefaultEmojiModifierBasesWithSkinTones() {
        // ✌🏽 (U+270C + U+1F3FD)
        String victoryMedium = "\u270C\uD83C\uDFFD";
        assertTrue(UpdateFont.isEmojiStart(victoryMedium, Character.codePointAt(victoryMedium, 0), 1));
        assertEquals(victoryMedium.length(), UpdateFont.findEmojiEnd(victoryMedium, 0));

        // ☝🏿 (U+261D + U+1F3FF)
        String indexUpDark = "\u261D\uD83C\uDFFF";
        assertTrue(UpdateFont.isEmojiStart(indexUpDark, Character.codePointAt(indexUpDark, 0), 1));
        assertEquals(indexUpDark.length(), UpdateFont.findEmojiEnd(indexUpDark, 0));

        // ✍🏻 (U+270D + U+1F3FB)
        String writingLight = "\u270D\uD83C\uDFFB";
        assertTrue(UpdateFont.isEmojiStart(writingLight, Character.codePointAt(writingLight, 0), 1));
        assertEquals(writingLight.length(), UpdateFont.findEmojiEnd(writingLight, 0));

        // ⛹🏾 (U+26F9 + U+1F3FE)
        String bouncingMediumDark = "\u26F9\uD83C\uDFFE";
        assertTrue(UpdateFont.isEmojiStart(
                bouncingMediumDark,
                Character.codePointAt(bouncingMediumDark, 0),
                1
        ));
        assertEquals(bouncingMediumDark.length(), UpdateFont.findEmojiEnd(bouncingMediumDark, 0));

        // 🏋🏽‍♀️ (U+1F3CB + U+1F3FD + ZWJ + U+2640 + FE0F)
        String liftingWoman = "\uD83C\uDFCB\uD83C\uDFFD\u200D\u2640\uFE0F";
        assertTrue(UpdateFont.isEmojiStart(liftingWoman, Character.codePointAt(liftingWoman, 0), 2));
        assertEquals(liftingWoman.length(), UpdateFont.findEmojiEnd(liftingWoman, 0));
    }

    @Test
    public void bareTextDefaultSymbolsWithoutEmojiSelectorOrSkinToneStayText() {
        String bareVictory = "\u270C";
        assertFalse(UpdateFont.isEmojiStart(bareVictory, Character.codePointAt(bareVictory, 0), 1));
        assertEquals(0, UpdateFont.findEmojiEnd(bareVictory, 0));

        String victoryBeforeSpace = "\u270C hello";
        assertFalse(UpdateFont.isEmojiStart(
                victoryBeforeSpace,
                Character.codePointAt(victoryBeforeSpace, 0),
                1
        ));
        assertEquals(0, UpdateFont.findEmojiEnd(victoryBeforeSpace, 0));

        // ✌️ (U+270C + U+FE0F) explicitly selects emoji presentation.
        String victoryEmoji = "\u270C\uFE0F";
        assertTrue(UpdateFont.isEmojiStart(victoryEmoji, Character.codePointAt(victoryEmoji, 0), 1));
        assertEquals(victoryEmoji.length(), UpdateFont.findEmojiEnd(victoryEmoji, 0));
    }

    @Test
    public void consumesZwjFamiliesFlagsAndKeycapsAsSingleRuns() {
        // 👨‍👩‍👧‍👦
        String family = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67\u200D\uD83D\uDC66";
        assertTrue(UpdateFont.isEmojiStart(family, Character.codePointAt(family, 0), 2));
        assertEquals(family.length(), UpdateFont.findEmojiEnd(family, 0));

        // 🇺🇸
        String usFlag = "\uD83C\uDDFA\uD83C\uDDF8";
        assertTrue(UpdateFont.isEmojiStart(usFlag, Character.codePointAt(usFlag, 0), 2));
        assertEquals(usFlag.length(), UpdateFont.findEmojiEnd(usFlag, 0));

        // 2️⃣
        String keycapTwo = "2\uFE0F\u20E3";
        assertTrue(UpdateFont.isEmojiStart(keycapTwo, Character.codePointAt(keycapTwo, 0), 1));
        assertEquals(keycapTwo.length(), UpdateFont.findEmojiEnd(keycapTwo, 0));
    }

    @Test
    public void plainAsciiTextIsNotTreatedAsEmoji() {
        String plain = "Hello 123";
        assertFalse(UpdateFont.isEmojiStart(plain, Character.codePointAt(plain, 0), 1));
        assertEquals(0, UpdateFont.findEmojiEnd(plain, 0));
        assertFalse(UpdateFont.isEmojiStart(plain, Character.codePointAt(plain, 6), 7));
        assertEquals(6, UpdateFont.findEmojiEnd(plain, 6));
    }
}
