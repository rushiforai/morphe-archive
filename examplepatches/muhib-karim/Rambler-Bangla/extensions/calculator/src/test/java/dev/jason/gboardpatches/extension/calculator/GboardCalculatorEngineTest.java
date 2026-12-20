package dev.jason.gboardpatches.extension.calculator;

import static org.junit.Assert.*;
import org.junit.Test;
import dev.jason.gboardpatches.extension.calculator.GboardCalculatorEngine.Evaluation;
import dev.jason.gboardpatches.extension.calculator.GboardCalculatorEngine.Status;

public final class GboardCalculatorEngineTest {
    @Test public void appliesOperatorPrecedenceParenthesesAndUnicodeOperators() {
        assertResults("2+3*4", "14", "(2+3)*4", "20", "\uff082+3\uff09/5", "1", "12.5\u00d72\u22125\u00f72", "22.5");
    }

    @Test public void supportsUnarySignsAndSixteenDigitArithmeticPrecision() {
        assertResults("-2*-3", "6", "-(2+3)", "-5", "12345678901234567+0", "12345678901234570");
    }

    @Test public void distinguishesIncompleteInvalidAndOversizedExpressions() {
        assertStatuses(Status.INCOMPLETE, "2+", "(2+3");
        assertStatuses(Status.ERROR, "2+a", "1/0", " ".repeat(128) + "1+1");
    }

    @Test public void enforcesOperatorAndParenthesesBudgets() {
        assertResult("1+".repeat(63) + "1", "64");
        assertStatuses(Status.ERROR, "1+".repeat(64) + "1");
        assertResult("(".repeat(16) + "1+1" + ")".repeat(16), "2");
        assertStatuses(Status.ERROR, "(".repeat(17) + "1+1" + ")".repeat(17));
    }

    @Test public void handlesMaximumLengthNumbersAndUnaryPrefixesWithinFixedBudgets() {
        assertResult("1" + "0".repeat(62) + "*" + "1" + "0".repeat(63), "1" + "0".repeat(125));
        assertResult("-".repeat(120) + "1+1", "2");
    }

    @Test public void supportsPercentagePowerAndImplicitMultiplication() {
        assertResults("500+15%", "575", "500-10%", "450", "15%*500", "75", "500*15%", "75", "200%", "2",
                "100+50%+10%", "165", "500+(10+5)%", "575", "500+15%*2", "500.3", "100/50%", "200",
                "2^10", "1024", "2^3^2", "512", "2^-3", "0.125", "-2^2", "-4", "(-2)^2", "4", "2*3^2", "18",
                "9^0.5", "3", "0^0", "1", "0^5", "0",
                "2(3+4)", "14", "(2+3)(4+5)", "45", "(2+3)4", "20", "2(3)(4)", "24", "-2(3+4)", "-14",
                "15%(200)", "30", "2(3)^2", "18");
    }

    @Test public void supportsThousandsCommasAndBengaliDigits() {
        assertResults("1,500+600", "2100", "1,234,567+1", "1234568", "1,00,000+500", "100500",
                "1,500.25+0.75", "1501", "\u09e7\u09e8+\u09e9\u09ea", "46", "\u09e7,\u09eb\u09e6\u09e6+\u09ec\u09e6\u09e6", "2100");
        assertStatuses(Status.ERROR, "1,2+3", "1,50+600", "1234,567+1");
    }

    @Test public void distinguishesDivideByZeroFromOverflowAndDomainErrors() {
        for (String expr : new String[]{"1/0", "0^-2"}) {
            Evaluation e = GboardCalculatorEngine.evaluate(expr);
            assertEquals(Status.ERROR, e.getStatus()); assertEquals("Cannot divide by zero", e.getMessage());
        }
        for (String expr : new String[]{"2^1001", "2^-1001", "(-2)^0.5"}) {
            Evaluation e = GboardCalculatorEngine.evaluate(expr);
            assertEquals(Status.ERROR, e.getStatus()); assertNotEquals("Cannot divide by zero", e.getMessage());
        }
        assertEquals(Status.VALID, GboardCalculatorEngine.evaluate("2^1000").getStatus());
        assertEquals(Status.INCOMPLETE, GboardCalculatorEngine.evaluate("2^").getStatus());
    }

    @Test public void rejectsFractionalPowerUnderflowAndNonSupportedUnicodeDigits() {
        for (String expr : new String[]{"(10^-400)^0.5", "(10^-200)^2.5"}) {
            Evaluation e = GboardCalculatorEngine.evaluate(expr);
            assertEquals(Status.ERROR, e.getStatus()); assertEquals("Result out of range", e.getMessage());
        }
        assertStatuses(Status.ERROR, "\u0662+\u0663", "\u0968+\u0969", "\uff12+\uff13");
    }

    private static void assertResult(String expr, String exp) {
        Evaluation e = GboardCalculatorEngine.evaluate(expr);
        assertEquals(Status.VALID, e.getStatus()); assertEquals(exp, e.getResult());
    }

    private static void assertResults(String... kv) {
        for (int i = 0; i < kv.length; i += 2) assertResult(kv[i], kv[i + 1]);
    }

    private static void assertStatuses(Status s, String... exprs) {
        for (String e : exprs) assertEquals(s, GboardCalculatorEngine.evaluate(e).getStatus());
    }
}
