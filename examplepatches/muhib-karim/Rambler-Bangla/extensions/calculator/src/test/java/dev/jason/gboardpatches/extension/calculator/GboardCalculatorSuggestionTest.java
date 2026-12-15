package dev.jason.gboardpatches.extension.calculator;

import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;

public final class GboardCalculatorSuggestionTest {
    @Test
    public void exposesEquationAndAnswerWithOrWithoutTrailingEquals() {
        GboardCalculatorSuggestion.Candidate plain = candidate("1+1");
        GboardCalculatorSuggestion.Candidate equals = candidate("1+1=");
        GboardCalculatorSuggestion.Candidate fullWidthEquals = candidate("1+1\uff1d");

        Assert.assertEquals("1+1=2", plain.getEquation());
        Assert.assertEquals("2", plain.getResult());
        Assert.assertEquals("1+1=2", equals.getEquation());
        Assert.assertEquals(4, equals.getDeleteBeforeCursorCount());
        Assert.assertEquals("1+1=2", fullWidthEquals.getEquation());
    }

    @Test
    public void roundsDisplayAndUsesPortableScientificNotation() {
        Assert.assertEquals("8987+865.73883=9852.739",
                candidate("8987+865.73883").getEquation());
        Assert.assertEquals("1.54\u00d710\u00b2\u00b9",
                candidate("1540000000000*1000000000").getResult());
        Assert.assertEquals("999999999999",
                candidate("999999999999+0").getResult());
    }

    @Test
    public void acceptsSingleSpacesAndFullWidthParenthesesButRejectsInvalidWhitespace() {
        Assert.assertEquals("1 + 1=2", candidate("1 + 1 ").getEquation());
        Assert.assertEquals("\uff082+3\uff09/5=1",
                candidate("\uff082+3\uff09/5").getEquation());
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("1+1  "));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("1  +1"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("1+\t1"));
    }

    @Test
    public void lineBreaksAreHardBoundariesAndEarlierExpressionsDoNotInterfere() {
        GboardCalculatorSuggestion.Candidate candidate = candidate(
                "8.44-67755877785543678=\n\n\n"
                        + "\uff081+2\uff09\u00f71+-*\n\n\n\n1+11");
        Assert.assertEquals("1+11=12", candidate.getEquation());
        Assert.assertEquals(4, candidate.getDeleteBeforeCursorCount());
        Assert.assertEquals("2+3=5", candidate("1+\n2+3").getEquation());
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("1+11\n"));
    }

    @Test
    public void rejectsIncompleteInvalidAndTruncatedExpressions() {
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("42"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("2+"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("2+a"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor(
                "1+".repeat(70) + "1"));
    }

    @Test
    public void handlesThousandsCommasWithoutMidNumberCorruption() {
        GboardCalculatorSuggestion.Candidate grouped = candidate("1,500+600");
        Assert.assertEquals("1,500+600", grouped.getExpression());
        Assert.assertEquals("2100", grouped.getResult());
        Assert.assertEquals(9, grouped.getDeleteBeforeCursorCount());

        Assert.assertEquals("2100", candidate("Total 1,500+600").getResult());
        Assert.assertEquals("1234568", candidate("1,234,567+1").getResult());
        Assert.assertEquals("100500", candidate("1,00,000+500").getResult());
        Assert.assertEquals("3", candidate("Hello, 1+2").getResult());

        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("1,500"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("1,2+3"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("foo,500+600"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("1,50+600"));
    }

    @Test
    public void rejectsIsoDatesPhoneNumbersAndAlphanumericTokens() {
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("2026-12-05"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("2026-1-5"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("05-12-2026"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("01711-123456"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("+880-1711-123456"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("+880 1711-123456"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("800-555-0199"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("(800) 555-1234"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("v1-2"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("utf-8"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("sha256-1"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("v1.2+3"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("a.5+1"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("var_1+2"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("192.168.1.1-2"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("chapter 1 (2)"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("I am 100%"));

        // Bengali date and phone number are also rejected.
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor(
                "\u09e8\u09e6\u09e8\u09ec-\u09e7\u09e8-\u09e6\u09eb"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor(
                "\u09e6\u09e7\u09ed\u09e7\u09e7-\u09e7\u09e8\u09e9\u09ea\u09eb\u09ec"));

        // Legitimate subtractions remain unaffected.
        Assert.assertEquals("28", candidate("2026-1998").getResult());
        Assert.assertEquals("950000", candidate("1000000-50000").getResult());
        Assert.assertEquals("75", candidate("100-20-5").getResult());
    }

    @Test
    public void rejectsFourDigitYearSlashDatesWhilePreservingGeneralDivision() {
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("05/12/2026"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("2026/12/05"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("12/31/2025"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("2026/1/5"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor(
                "\u09e6\u09eb/\u09e7\u09e8/\u09e8\u09e6\u09e8\u09ec"));

        // General chained division and two-part division remain unaffected.
        Assert.assertEquals("1", candidate("10/2/5").getResult());
        Assert.assertEquals("20", candidate("1000/10/5").getResult());
        Assert.assertEquals("1013", candidate("2026/2").getResult());
        Assert.assertEquals("2", candidate("12/3/2").getResult());
    }

    @Test
    public void formatsSmallNonZeroResultsWithoutRoundingToZero() {
        Assert.assertEquals("0.0001", candidate("1/10000").getResult());
        Assert.assertEquals("-0.0001", candidate("-1/10000").getResult());
        Assert.assertEquals("0.000333", candidate("1/3000").getResult());
        Assert.assertEquals("0.00005", candidate("1/20000").getResult());
        Assert.assertEquals("1\u00d710\u207b\u2076", candidate("1/1000000").getResult());
    }

    @Test
    public void supportsNewOperatorsBengaliDigitMirroringAndLocalization() {
        Assert.assertEquals("575", candidate("500+15%").getResult());
        Assert.assertEquals("450", candidate("500-10%").getResult());
        Assert.assertEquals("75", candidate("15%*500").getResult());
        Assert.assertEquals("2", candidate("200%=").getResult());
        Assert.assertEquals("1024", candidate("2^10").getResult());
        Assert.assertEquals("14", candidate("2(3+4)").getResult());
        Assert.assertEquals("45", candidate("(2+3)(4+5)").getResult());

        GboardCalculatorSuggestion.Candidate bnSum =
                candidate("\u09e7\u09e8+\u09e9\u09ea");
        Assert.assertEquals("\u09ea\u09ec", bnSum.getResult());
        Assert.assertEquals("\u09e7\u09e8+\u09e9\u09ea=\u09ea\u09ec", bnSum.getEquation());

        Assert.assertEquals("\u09e8\u09e7\u09e6\u09e6",
                candidate("\u09e7,\u09eb\u09e6\u09e6+\u09ec\u09e6\u09e6").getResult());
        Assert.assertEquals("\u09e6.\u09e6\u09e6\u09e6\u09e7",
                candidate("\u09e7/\u09e7\u09e6\u09e6\u09e6\u09e6").getResult());
        Assert.assertEquals("\u09eb\u09ed\u09eb",
                candidate("\u09eb\u09e6\u09e6+\u09e7\u09eb%").getResult());

        Assert.assertEquals("bn-text", GboardCalculatorText.localizedFor(
                Locale.forLanguageTag("bn"), "zh-text", "bn-text", "en-text"));
        Assert.assertEquals("zh-text", GboardCalculatorText.localizedFor(
                Locale.TRADITIONAL_CHINESE, "zh-text", "bn-text", "en-text"));
        Assert.assertEquals("en-text", GboardCalculatorText.localizedFor(
                Locale.US, "zh-text", "bn-text", "en-text"));
    }

    @Test
    public void explicitTrailingEqualsBypassesDatePhoneHeuristicsAndTrimsSpaceBeforeEquals()
            throws Exception {
        // Without '=', 3-4 hyphen pattern and dates stay suppressed.
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("500-1000"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor(
                "\u09eb\u09e6\u09e6-\u09e7\u09e6\u09e6\u09e6"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("2026-12-05"));

        // With explicit trailing '=', user intent is unambiguous: evaluate cleanly.
        GboardCalculatorSuggestion.Candidate asciiSub = candidate("500-1000=");
        Assert.assertEquals("-500", asciiSub.getResult());
        Assert.assertEquals("500-1000=-500", asciiSub.getEquation());

        GboardCalculatorSuggestion.Candidate bnSub =
                candidate("\u09eb\u09e6\u09e6-\u09e7\u09e6\u09e6\u09e6=");
        Assert.assertEquals("-\u09eb\u09e6\u09e6", bnSub.getResult());
        Assert.assertEquals(
                "\u09eb\u09e6\u09e6-\u09e7\u09e6\u09e6\u09e6=-\u09eb\u09e6\u09e6",
                bnSub.getEquation());

        Assert.assertEquals("2009", candidate("2026-12-05=").getResult());

        // Single trailing space before '=' is trimmed from the equation while still deleted.
        GboardCalculatorSuggestion.Candidate spacedEq = candidate("10+20 =");
        Assert.assertEquals("10+20=30", spacedEq.getEquation());
        Assert.assertEquals("30", spacedEq.getResult());
        Assert.assertEquals(7, spacedEq.getDeleteBeforeCursorCount());
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("10+20  ="));

        // Non-ASCII, non-Bengali digits are rejected by suggestion extraction.
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("\u0662+\u0663"));
        Assert.assertNull(GboardCalculatorSuggestion.fromTextBeforeCursor("\u0968+\u0969"));

        // Suggestion bar width caps at host width on narrow displays while staying usable when unmeasured.
        Assert.assertEquals(180, GboardCalculatorSuggestionView.computeAvailableWidth(180, 240, 96));
        Assert.assertEquals(240, GboardCalculatorSuggestionView.computeAvailableWidth(300, 240, 96));
        Assert.assertEquals(304, GboardCalculatorSuggestionView.computeAvailableWidth(400, 240, 96));
        Assert.assertEquals(240, GboardCalculatorSuggestionView.computeAvailableWidth(0, 240, 96));

        // Runtime cross-thread weak references must be volatile.
        Field suggestionField = GboardCalculatorRuntime.class.getDeclaredField("activeSuggestion");
        Field displayField = GboardCalculatorRuntime.class.getDeclaredField("activeDisplay");
        Assert.assertTrue(Modifier.isVolatile(suggestionField.getModifiers()));
        Assert.assertTrue(Modifier.isVolatile(displayField.getModifiers()));
    }

    private static GboardCalculatorSuggestion.Candidate candidate(String value) {
        GboardCalculatorSuggestion.Candidate candidate =
                GboardCalculatorSuggestion.fromTextBeforeCursor(value);
        Assert.assertNotNull(candidate);
        return candidate;
    }
}
