package dev.jason.gboardpatches.extension.calculator;

import static org.junit.Assert.*;
import org.junit.Test;
import java.lang.reflect.Modifier;
import java.util.Locale;
import dev.jason.gboardpatches.extension.calculator.GboardCalculatorSuggestion.Candidate;

public final class GboardCalculatorSuggestionTest {
    @Test public void exposesEquationAndAnswerWithOrWithoutTrailingEquals() {
        Candidate plain = cand("1+1"), eq = cand("1+1="), fw = cand("1+1\uff1d");
        assertEquals("1+1=2", plain.getEquation()); assertEquals("2", plain.getResult());
        assertEquals("1+1=2", eq.getEquation()); assertEquals(4, eq.getDeleteBeforeCursorCount());
        assertEquals("1+1=2", fw.getEquation());
    }

    @Test public void roundsDisplayAndUsesPortableScientificNotation() {
        assertEquals("8987+865.73883=9852.739", cand("8987+865.73883").getEquation());
        assertEquals("1.54\u00d710\u00b2\u00b9", cand("1540000000000*1000000000").getResult());
        assertEquals("999999999999", cand("999999999999+0").getResult());
    }

    @Test public void acceptsSingleSpacesAndFullWidthParenthesesButRejectsInvalidWhitespace() {
        assertEquals("1 + 1=2", cand("1 + 1 ").getEquation());
        assertEquals("\uff082+3\uff09/5=1", cand("\uff082+3\uff09/5").getEquation());
        assertAllNull("1+1  ", "1  +1", "1+\t1");
    }

    @Test public void lineBreaksAreHardBoundariesAndEarlierExpressionsDoNotInterfere() {
        Candidate c = cand("8.44-67755877785543678=\n\n\n\uff081+2\uff09\u00f71+-*\n\n\n\n1+11");
        assertEquals("1+11=12", c.getEquation()); assertEquals(4, c.getDeleteBeforeCursorCount());
        assertEquals("2+3=5", cand("1+\n2+3").getEquation());
        assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("1+11\n"));
    }

    @Test public void rejectsIncompleteInvalidAndTruncatedExpressions() {
        assertAllNull("42", "2+", "2+a", "1+".repeat(70) + "1");
    }

    @Test public void handlesThousandsCommasWithoutMidNumberCorruption() {
        Candidate grouped = cand("1,500+600");
        assertEquals("1,500+600", grouped.getExpression()); assertEquals("2100", grouped.getResult());
        assertEquals(9, grouped.getDeleteBeforeCursorCount());
        assertEquals("2100", cand("Total 1,500+600").getResult());
        assertEquals("1234568", cand("1,234,567+1").getResult());
        assertEquals("100500", cand("1,00,000+500").getResult());
        assertEquals("3", cand("Hello, 1+2").getResult());
        assertAllNull("1,500", "1,2+3", "foo,500+600", "1,50+600");
    }

    @Test public void rejectsIsoDatesPhoneNumbersAndAlphanumericTokens() {
        assertAllNull("2026-12-05", "2026-1-5", "05-12-2026", "01711-123456", "+880-1711-123456", "+880 1711-123456",
                "800-555-0199", "(800) 555-1234", "v1-2", "utf-8", "sha256-1", "v1.2+3", "a.5+1", "var_1+2",
                "192.168.1.1-2", "chapter 1 (2)", "I am 100%",
                "\u09e8\u09e6\u09e8\u09ec-\u09e7\u09e8-\u09e6\u09eb",
                "\u09e6\u09e7\u09ed\u09e7\u09e7-\u09e7\u09e8\u09e9\u09ea\u09eb\u09ec");
        assertEquals("28", cand("2026-1998").getResult());
        assertEquals("950000", cand("1000000-50000").getResult());
        assertEquals("75", cand("100-20-5").getResult());
    }

    @Test public void rejectsFourDigitYearSlashDatesWhilePreservingGeneralDivision() {
        assertAllNull("05/12/2026", "2026/12/05", "12/31/2025", "2026/1/5", "\u09e6\u09eb/\u09e7\u09e8/\u09e8\u09e6\u09e8\u09ec");
        assertEquals("1", cand("10/2/5").getResult()); assertEquals("20", cand("1000/10/5").getResult());
        assertEquals("1013", cand("2026/2").getResult()); assertEquals("2", cand("12/3/2").getResult());
    }

    @Test public void formatsSmallNonZeroResultsWithoutRoundingToZero() {
        assertEquals("0.0001", cand("1/10000").getResult()); assertEquals("-0.0001", cand("-1/10000").getResult());
        assertEquals("0.000333", cand("1/3000").getResult()); assertEquals("0.00005", cand("1/20000").getResult());
        assertEquals("1\u00d710\u207b\u2076", cand("1/1000000").getResult());
    }

    @Test public void supportsNewOperatorsBengaliDigitMirroringAndLocalization() {
        assertEquals("575", cand("500+15%").getResult()); assertEquals("450", cand("500-10%").getResult());
        assertEquals("75", cand("15%*500").getResult()); assertEquals("2", cand("200%=").getResult());
        assertEquals("1024", cand("2^10").getResult()); assertEquals("14", cand("2(3+4)").getResult());
        assertEquals("45", cand("(2+3)(4+5)").getResult());
        Candidate bnSum = cand("\u09e7\u09e8+\u09e9\u09ea");
        assertEquals("\u09ea\u09ec", bnSum.getResult()); assertEquals("\u09e7\u09e8+\u09e9\u09ea=\u09ea\u09ec", bnSum.getEquation());
        assertEquals("\u09e8\u09e7\u09e6\u09e6", cand("\u09e7,\u09eb\u09e6\u09e6+\u09ec\u09e6\u09e6").getResult());
        assertEquals("\u09e6.\u09e6\u09e6\u09e6\u09e7", cand("\u09e7/\u09e7\u09e6\u09e6\u09e6\u09e6").getResult());
        assertEquals("\u09eb\u09ed\u09eb", cand("\u09eb\u09e6\u09e6+\u09e7\u09eb%").getResult());
        assertEquals("bn-text", GboardCalculatorText.localizedFor(Locale.forLanguageTag("bn"), "zh-text", "bn-text", "en-text"));
        assertEquals("zh-text", GboardCalculatorText.localizedFor(Locale.TRADITIONAL_CHINESE, "zh-text", "bn-text", "en-text"));
        assertEquals("en-text", GboardCalculatorText.localizedFor(Locale.US, "zh-text", "bn-text", "en-text"));
    }

    @Test public void explicitTrailingEqualsBypassesDatePhoneHeuristicsAndTrimsSpaceBeforeEquals() throws Exception {
        assertAllNull("500-1000", "\u09eb\u09e6\u09e6-\u09e7\u09e6\u09e6\u09e6", "2026-12-05");
        Candidate asciiSub = cand("500-1000=");
        assertEquals("-500", asciiSub.getResult()); assertEquals("500-1000=-500", asciiSub.getEquation());
        Candidate bnSub = cand("\u09eb\u09e6\u09e6-\u09e7\u09e6\u09e6\u09e6=");
        assertEquals("-\u09eb\u09e6\u09e6", bnSub.getResult());
        assertEquals("\u09eb\u09e6\u09e6-\u09e7\u09e6\u09e6\u09e6=-\u09eb\u09e6\u09e6", bnSub.getEquation());
        assertEquals("2009", cand("2026-12-05=").getResult());
        Candidate spacedEq = cand("10+20 =");
        assertEquals("10+20=30", spacedEq.getEquation()); assertEquals("30", spacedEq.getResult());
        assertEquals(7, spacedEq.getDeleteBeforeCursorCount());
        assertAllNull("10+20  =", "\u0662+\u0663", "\u0968+\u0969");
        assertEquals(180, GboardCalculatorSuggestionView.computeAvailableWidth(180, 240, 96));
        assertEquals(240, GboardCalculatorSuggestionView.computeAvailableWidth(300, 240, 96));
        assertEquals(304, GboardCalculatorSuggestionView.computeAvailableWidth(400, 240, 96));
        assertEquals(240, GboardCalculatorSuggestionView.computeAvailableWidth(0, 240, 96));
        assertTrue(Modifier.isVolatile(GboardCalculatorRuntime.class.getDeclaredField("activeSuggestion").getModifiers()));
        assertTrue(Modifier.isVolatile(GboardCalculatorRuntime.class.getDeclaredField("activeDisplay").getModifiers()));
    }

    private static Candidate cand(String value) {
        Candidate c = GboardCalculatorSuggestion.fromTextBeforeCursor(value);
        assertNotNull(c);
        return c;
    }

    private static void assertAllNull(String... inputs) {
        for (String s : inputs) assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor(s));
    }
}
