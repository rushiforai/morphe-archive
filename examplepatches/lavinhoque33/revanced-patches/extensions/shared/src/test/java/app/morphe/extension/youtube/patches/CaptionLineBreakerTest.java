/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class CaptionLineBreakerTest {
    /** One unit per character and two for wide scripts, like a monospace font. */
    private static final CaptionLineBreaker.Measurer MONO = (text, start, end) -> {
        float width = 0;
        for (int i = start; i < end; ) {
            int cp = Character.codePointAt(text, i);
            width += isWide(cp) ? 2 : 1;
            i += Character.charCount(cp);
        }
        return width;
    };

    private static boolean isWide(int cp) {
        Character.UnicodeScript script = Character.UnicodeScript.of(cp);
        Character.UnicodeBlock block = Character.UnicodeBlock.of(cp);
        return script == Character.UnicodeScript.HANGUL
                || script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA
                || block == Character.UnicodeBlock.KATAKANA
                || block == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS;
    }

    private static double measure(String text) {
        return MONO.width(text, 0, text.length());
    }

    private static List<String> wrap(String text, int width) {
        List<CaptionLineBreaker.Break> breaks = CaptionLineBreaker.plan(text, width, MONO);
        StringBuilder broken = new StringBuilder(text);
        for (int i = breaks.size() - 1; i >= 0; i--) {
            broken.replace(breaks.get(i).start(), breaks.get(i).end(), "\n");
        }
        return List.of(broken.toString().split("\n", -1));
    }

    /** Lines of a greedy fill, the fewest that the width allows. */
    private static int greedyLineCount(String text, int width) {
        double limit = width * .995;
        int lines = 1;
        double used = -1;
        for (String word : text.split(" ")) {
            double wordWidth = measure(word);
            if (used < 0) used = wordWidth;
            else if (used + 1 + wordWidth <= limit) used += 1 + wordWidth;
            else {
                lines++;
                used = wordWidth;
            }
        }
        return lines;
    }

    @Test
    public void breaksTheIssueExampleAtTheSentenceEnd() {
        assertEquals(
                List.of("Nothing ventured, nothing gained.", "This too shall pass away."),
                wrap("Nothing ventured, nothing gained. This too shall pass away.", 40));
    }

    @Test
    public void prefersClausePunctuationToAPlainWordBreak() {
        assertEquals(
                List.of("When the rain finally stopped,", "everyone walked outside to look at the garden"),
                wrap("When the rain finally stopped, everyone walked outside to look at the garden", 50));
    }

    @Test
    public void keepsAClosingQuoteWithItsSentence() {
        String text = "He said \"Stop right there.\" Then he ran away from the scene quickly and quietly.";
        List<String> lines = wrap(text, 60);

        assertEquals("He said \"Stop right there.\"", lines.get(0));
        assertTrue(lines.get(1).startsWith("Then he ran"));
    }

    @Test
    public void breaksKoreanSentencesAtTheirPeriod() {
        assertEquals(
                List.of("아무것도 하지 않으면 아무것도 얻지 못합니다.", "이 또한 지나가리라 하였습니다."),
                wrap("아무것도 하지 않으면 아무것도 얻지 못합니다. 이 또한 지나가리라 하였습니다.", 50));
    }

    @Test
    public void breaksJapaneseTextWithoutSpacesAfterTheFullWidthPeriod() {
        assertEquals(
                List.of("今日は日本語を勉強します。", "明日は友達と学校に行きます。"),
                wrap("今日は日本語を勉強します。明日は友達と学校に行きます。", 40));
    }

    @Test
    public void neverStartsALineWithClosingPunctuationOrAProlongedSoundMark() {
        String text = "彼は、とても、静かな、ロボットのような、人だった。そして、ゆっくりと、ゆらゆらと、去っていった。";
        for (int width = 20; width <= 60; width += 2) {
            List<String> lines = wrap(text, width);
            assertEquals(text, String.join("", lines));
            for (String line : lines) {
                assertTrue(width + ": " + line, measure(line) <= width * .995);
                assertTrue(width + ": " + line, "、。ー」）".indexOf(line.charAt(0)) < 0);
            }
        }
    }

    @Test
    public void doesNotTreatAnAbbreviationAsTheEndOfASentence() {
        // A break after "Dr." would be the best balanced, so only the abbreviation check avoids it.
        assertEquals(
                List.of("We visited Dr. Smithson", "at the old clinic"),
                wrap("We visited Dr. Smithson at the old clinic", 30));
    }

    @Test
    public void avoidsAnOrphanLastWord() {
        assertEquals(
                List.of("Please remember to bring", "your tickets tomorrow"),
                wrap("Please remember to bring your tickets tomorrow", 40));
    }

    @Test
    public void addsNoBreakToACaptionThatFits() {
        assertTrue(CaptionLineBreaker.plan("Yes. No. Maybe.", 40, MONO).isEmpty());
        assertTrue(CaptionLineBreaker.plan("   ", 40, MONO).isEmpty());
        assertTrue(CaptionLineBreaker.plan("", 40, MONO).isEmpty());
    }

    @Test
    public void keepsTheLineBreaksOfTheAuthor() {
        String text = "Line one stays here.\nSecond line is much longer than the width allows for sure okay";
        List<String> lines = wrap(text, 30);

        assertEquals("Line one stays here.", lines.get(0));
        assertTrue(lines.size() >= 4);
        assertEquals(text.replace('\n', ' '), String.join(" ", lines));
        for (String line : lines) assertTrue(line, measure(line) <= 30 * .995);
    }

    @Test
    public void keepsAnAuthoredBreakThatAlreadyFits() {
        assertTrue(CaptionLineBreaker.plan("One short line.\nAnother short line.", 40, MONO).isEmpty());
    }

    @Test
    public void leavesRightToLeftAndOversizedTextToThePlatform() {
        assertTrue(CaptionLineBreaker.plan(
                "שלום עולם זהו משפט ארוך מאוד שלא נכנס בשורה אחת של הכתובית", 20, MONO).isEmpty());
        assertTrue(CaptionLineBreaker.plan(
                "The name \u0645\u062d\u0645\u062f is a long enough caption to need more than one line", 30, MONO)
                .isEmpty());
        assertTrue(CaptionLineBreaker.plan(
                "supercalifragilisticexpialidocious and more words here", 10, MONO).isEmpty());
        assertTrue(CaptionLineBreaker.plan("word ".repeat(400), 40, MONO).isEmpty());
    }

    @Test
    public void keepsAllTextAndTheMinimumLineCountAtEveryWidth() {
        List<String> texts = List.of(
                "Nothing ventured, nothing gained. This too shall pass away.",
                "When the rain finally stopped, everyone walked outside to look at the garden",
                "Please remember to bring your tickets tomorrow",
                "We visited Dr. Smithson at the old clinic, and then we went home for dinner.",
                "He said \"Stop right there.\" Then he ran away from the scene quickly.",
                "The value rose to 3.5 percent in 2024. Analysts expected 2.1 percent, not more.",
                "I can't believe it's over... but we did it, and that is what truly matters.");

        for (String text : texts) {
            for (int width = 24; width <= 90; width++) {
                List<String> lines = wrap(text, width);
                String message = width + ": " + lines;
                assertEquals(message, text, String.join(" ", lines));
                assertEquals(message, greedyLineCount(text, width), lines.size());
                for (String line : lines) {
                    assertFalse(message, line.isEmpty());
                    assertTrue(message, measure(line) <= width * .995);
                }
            }
        }
    }

    @Test
    public void koreanPredicateEndingIsAPauseWhenThereIsNoPeriod() {
        // Both breaks leave lines of similar length, so only the ending of the first line tells them apart.
        assertEquals(
                List.of("\uBE44\uAC00 \uC654\uC5B4\uC694", "\uADF8\uB798\uC11C \uC6B0\uB9AC\uB294 \uAC14\uC5B4\uC694"),
                wrap("\uBE44\uAC00 \uC654\uC5B4\uC694 \uADF8\uB798\uC11C \uC6B0\uB9AC\uB294 \uAC14\uC5B4\uC694", 26));
    }

    @Test
    public void whitespaceCannotPutDetachedClosingMarksOnTheNextLine() {
        assertEquals(List.of("done .", "Next"), wrap("done . Next", 7));
        assertEquals(List.of("done ?!", "Next"), wrap("done ?! Next", 8));
        assertEquals(List.of("말이 끝 。”", "다음 문장"), wrap("말이 끝 。” 다음 문장", 14));

        assertEquals(List.of("done.", "Next"), wrap(CaptionLineBreaker.attachClosingMarks("done . Next"), 6));
        assertEquals(List.of("done?!", "Next"), wrap(CaptionLineBreaker.attachClosingMarks("done ?! Next"), 7));
        assertEquals("말이 끝。” 다음 문장", CaptionLineBreaker.attachClosingMarks("말이 끝 。 ” 다음 문장"));
    }

    @Test
    public void weightedKoreanBudgetCountsLatinSpacesAndPunctuationAsHalf() {
        String line = "가".repeat(14) + " AB.";
        assertEquals(16f, CaptionLineBreaker.weightedWidth(line, 0, line.length()), 0);
        assertTrue(CaptionDisplayPlan.FALLBACK_FIT.fits(line + " " + line, true));
        assertFalse(CaptionDisplayPlan.FALLBACK_FIT.fits(line + " " + line + " 가", true));
    }

    @Test
    public void generatedCleanupKeepsDecimalsEllipsisAndOpeningQuotes() {
        assertEquals("… 3.5 and .5 and \"hello\"", CaptionLineBreaker.attachClosingMarks("… 3.5 and .5 and \"hello\""));
        assertEquals(0, CaptionLineBreaker.closingPrefix("... 이제"));
        assertEquals(0, CaptionLineBreaker.closingPrefix(".5"));
        assertEquals(0, CaptionLineBreaker.closingPrefix("… 이제"));
    }

    @Test
    public void recognizesTheEndOfASentence() {
        assertTrue(CaptionLineBreaker.endsSentence("It is done.", "Next"));
        assertTrue(CaptionLineBreaker.endsSentence("Really?", "and then"));
        assertTrue(CaptionLineBreaker.endsSentence("He said \"stop.\"", "Then"));
        assertTrue(CaptionLineBreaker.endsSentence("\uC218\uC5C5\uC744 \uB4E4\uC5C8\uC2B5\uB2C8\uB2E4.",
                "\uADF8\uB9AC\uACE0"));
        assertTrue(CaptionLineBreaker.endsSentence("\u4eca\u65e5\u306f\u6674\u308c\u3067\u3059\u3002", null));
        assertTrue(CaptionLineBreaker.endsSentence("Wait...", "What"));

        assertFalse(CaptionLineBreaker.endsSentence("We met Dr.", "Jones"));
        assertFalse(CaptionLineBreaker.endsSentence("the end. ", " and so on"));
        assertFalse(CaptionLineBreaker.endsSentence("I think so", "Next"));
        assertFalse(CaptionLineBreaker.endsSentence("Hello there,", "Next"));
        assertFalse(CaptionLineBreaker.endsSentence("Wait...", "and see"));
        assertFalse(CaptionLineBreaker.endsSentence("e.g.", "this"));
        assertFalse(CaptionLineBreaker.endsSentence("", "Next"));
    }

    @Test
    public void recognizesBlocksThatEndBeforeTheirPhraseDoes() {
        assertTrue(CaptionLineBreaker.endsAwkwardly("We met Dr."));
        assertTrue(CaptionLineBreaker.endsAwkwardly("Then she walked into the"));
        assertTrue(CaptionLineBreaker.endsAwkwardly("He said ("));

        assertFalse(CaptionLineBreaker.endsAwkwardly("We left."));
        assertFalse(CaptionLineBreaker.endsAwkwardly("Hello there,"));
        assertFalse(CaptionLineBreaker.endsAwkwardly("I think so"));
        assertFalse(CaptionLineBreaker.endsAwkwardly("the"));
        assertFalse(CaptionLineBreaker.endsAwkwardly("It rose by 3.5."));
        assertFalse(CaptionLineBreaker.endsAwkwardly("So do I."));
    }
}
