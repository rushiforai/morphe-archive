package app.template.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NotificationKeywordsTest {
    @Test
    public void normalizeLowercasesAndStripsDiacritics() {
        assertEquals("khuyen mai", NotificationKeywords.normalize("Khuyến Mãi"));
        assertEquals("tieng viet co dau", NotificationKeywords.normalize("TIẾNG VIỆT CÓ DẤU"));
        assertEquals("ung ho", NotificationKeywords.normalize("Ủng hộ"));
    }

    @Test
    public void normalizeMapsDStroke() {
        assertEquals("di dau do", NotificationKeywords.normalize("Đi đâu đó"));
        assertEquals("dd", NotificationKeywords.normalize("đĐ"));
    }

    @Test
    public void normalizeHandlesPrecomposedAndDecomposedAlike() {
        String precomposed = "Việt";
        String decomposed = "Việt";
        assertEquals(NotificationKeywords.normalize(precomposed), NotificationKeywords.normalize(decomposed));
    }

    @Test
    public void normalizeCollapsesWhitespace() {
        assertEquals("a b c", NotificationKeywords.normalize("  a \t\n b  c  "));
        assertEquals("", NotificationKeywords.normalize("   "));
        assertEquals("", NotificationKeywords.normalize(null));
    }

    @Test
    public void parseTrimsDropsEmptyAndShortLines() {
        NotificationKeywords keywords = NotificationKeywords.parse("  sale \n\n x\nđ\r\nmã giảm giá\r  ");
        assertEquals(2, keywords.size());
        assertEquals(1, keywords.match("Big SALE today"));
        assertEquals(5, keywords.match("Nhập MA GIAM GIA ngay"));
        assertEquals(0, keywords.match("x đ"));
    }

    @Test
    public void parseEmptyInput() {
        assertTrue(NotificationKeywords.parse(null).isEmpty());
        assertTrue(NotificationKeywords.parse("").isEmpty());
        assertTrue(NotificationKeywords.parse("\n \n a \n").isEmpty());
        assertEquals(0, NotificationKeywords.parse("").match("anything"));
    }

    @Test
    public void matchIsSubstringCaseAndAccentInsensitive() {
        NotificationKeywords keywords = NotificationKeywords.parse("khuyến mãi\nhọp  nhóm");
        assertEquals(1, keywords.match("Chương trình KHUYEN MAI lớn"));
        assertEquals(1, keywords.match("siêukhuyếnmãi khuyến mãi"));
        assertEquals(2, keywords.match("Mai\thọp\n\nNHÓM nhé"));
        assertEquals(0, keywords.match("khuyến m"));
        assertEquals(0, keywords.match(null));
        assertEquals(0, keywords.match(""));
    }

    @Test
    public void matchReturnsFirstListedKeywordLine() {
        NotificationKeywords keywords = NotificationKeywords.parse("\nabc\nbc");
        assertEquals(2, keywords.match("xxabcxx"));
        assertEquals(3, keywords.match("xxbcxx"));
    }

    @Test
    public void duplicatesAfterNormalizationKeepTheFirst() {
        NotificationKeywords keywords = NotificationKeywords.parse("Sale\nsále\nSALE");
        assertEquals(1, keywords.size());
        assertEquals(1, keywords.match("sale"));
    }

    @Test
    public void cleanKeepsSpellingOneTrimmedKeywordPerLine() {
        assertEquals("Khuyến mãi\nsale", NotificationKeywords.clean("  Khuyến mãi  \r\n\n a \nsale\r\n"));
        assertEquals("", NotificationKeywords.clean(null));
        assertEquals("", NotificationKeywords.clean(" \n đ \n"));
    }

    @Test
    public void cleanedTextParsesToTheSameKeywords() {
        String typed = " one \n\n x \n two words ";
        NotificationKeywords fromTyped = NotificationKeywords.parse(typed);
        NotificationKeywords fromCleaned = NotificationKeywords.parse(NotificationKeywords.clean(typed));
        assertEquals(fromTyped.size(), fromCleaned.size());
        assertFalse(fromCleaned.isEmpty());
        assertTrue(fromCleaned.match("TWO   WORDS here") > 0);
    }
}
