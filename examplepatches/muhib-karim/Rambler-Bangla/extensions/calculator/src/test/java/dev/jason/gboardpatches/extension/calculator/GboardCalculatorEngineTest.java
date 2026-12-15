package dev.jason.gboardpatches.extension.calculator;

import org.junit.Assert;
import org.junit.Test;

public final class GboardCalculatorEngineTest {
    @Test
    public void appliesOperatorPrecedenceParenthesesAndUnicodeOperators() {
        assertResult("2+3*4", "14");
        assertResult("(2+3)*4", "20");
        assertResult("\uff082+3\uff09/5", "1");
        assertResult("12.5\u00d72\u22125\u00f72", "22.5");
    }

    @Test
    public void supportsUnarySignsAndSixteenDigitArithmeticPrecision() {
        assertResult("-2*-3", "6");
        assertResult("-(2+3)", "-5");
        assertResult("12345678901234567+0", "12345678901234570");
    }

    @Test
    public void distinguishesIncompleteInvalidAndOversizedExpressions() {
        Assert.assertEquals(GboardCalculatorEngine.Status.INCOMPLETE,
                GboardCalculatorEngine.evaluate("2+").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.INCOMPLETE,
                GboardCalculatorEngine.evaluate("(2+3").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("2+a").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("1/0").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate(" ".repeat(128) + "1+1").getStatus());
    }

    @Test
    public void enforcesOperatorAndParenthesesBudgets() {
        assertResult("1+".repeat(63) + "1", "64");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("1+".repeat(64) + "1").getStatus());
        assertResult("(".repeat(16) + "1+1" + ")".repeat(16), "2");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate(
                        "(".repeat(17) + "1+1" + ")".repeat(17)).getStatus());
    }

    @Test
    public void handlesMaximumLengthNumbersAndUnaryPrefixesWithinFixedBudgets() {
        String left = "1" + "0".repeat(62);
        String right = "1" + "0".repeat(63);
        assertResult(left + "*" + right, "1" + "0".repeat(125));
        assertResult("-".repeat(120) + "1+1", "2");
    }

    @Test
    public void supportsPercentagePowerAndImplicitMultiplication() {
        assertResult("500+15%", "575");
        assertResult("500-10%", "450");
        assertResult("15%*500", "75");
        assertResult("500*15%", "75");
        assertResult("200%", "2");
        assertResult("100+50%+10%", "165");
        assertResult("500+(10+5)%", "575");
        assertResult("500+15%*2", "500.3");
        assertResult("100/50%", "200");

        assertResult("2^10", "1024");
        assertResult("2^3^2", "512");
        assertResult("2^-3", "0.125");
        assertResult("-2^2", "-4");
        assertResult("(-2)^2", "4");
        assertResult("2*3^2", "18");
        assertResult("9^0.5", "3");
        assertResult("0^0", "1");
        assertResult("0^5", "0");

        assertResult("2(3+4)", "14");
        assertResult("(2+3)(4+5)", "45");
        assertResult("(2+3)4", "20");
        assertResult("2(3)(4)", "24");
        assertResult("-2(3+4)", "-14");
        assertResult("15%(200)", "30");
        assertResult("2(3)^2", "18");
    }

    @Test
    public void supportsThousandsCommasAndBengaliDigits() {
        assertResult("1,500+600", "2100");
        assertResult("1,234,567+1", "1234568");
        assertResult("1,00,000+500", "100500");
        assertResult("1,500.25+0.75", "1501");
        assertResult("\u09e7\u09e8+\u09e9\u09ea", "46");
        assertResult("\u09e7,\u09eb\u09e6\u09e6+\u09ec\u09e6\u09e6", "2100");

        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("1,2+3").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("1,50+600").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("1234,567+1").getStatus());
    }

    @Test
    public void distinguishesDivideByZeroFromOverflowAndDomainErrors() {
        GboardCalculatorEngine.Evaluation divZero = GboardCalculatorEngine.evaluate("1/0");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR, divZero.getStatus());
        Assert.assertEquals("Cannot divide by zero", divZero.getMessage());

        GboardCalculatorEngine.Evaluation zeroNegPow = GboardCalculatorEngine.evaluate("0^-2");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR, zeroNegPow.getStatus());
        Assert.assertEquals("Cannot divide by zero", zeroNegPow.getMessage());

        GboardCalculatorEngine.Evaluation expOverflow = GboardCalculatorEngine.evaluate("2^1001");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR, expOverflow.getStatus());
        Assert.assertNotEquals("Cannot divide by zero", expOverflow.getMessage());

        GboardCalculatorEngine.Evaluation negExpOverflow = GboardCalculatorEngine.evaluate("2^-1001");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR, negExpOverflow.getStatus());
        Assert.assertNotEquals("Cannot divide by zero", negExpOverflow.getMessage());

        GboardCalculatorEngine.Evaluation domainErr = GboardCalculatorEngine.evaluate("(-2)^0.5");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR, domainErr.getStatus());
        Assert.assertNotEquals("Cannot divide by zero", domainErr.getMessage());

        Assert.assertEquals(GboardCalculatorEngine.Status.VALID,
                GboardCalculatorEngine.evaluate("2^1000").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.INCOMPLETE,
                GboardCalculatorEngine.evaluate("2^").getStatus());
    }

    @Test
    public void rejectsFractionalPowerUnderflowAndNonSupportedUnicodeDigits() {
        GboardCalculatorEngine.Evaluation baseUnderflow =
                GboardCalculatorEngine.evaluate("(10^-400)^0.5");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR, baseUnderflow.getStatus());
        Assert.assertEquals("Result out of range", baseUnderflow.getMessage());

        GboardCalculatorEngine.Evaluation powUnderflow =
                GboardCalculatorEngine.evaluate("(10^-200)^2.5");
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR, powUnderflow.getStatus());
        Assert.assertEquals("Result out of range", powUnderflow.getMessage());

        // Restrict digits strictly to ASCII 0-9 and Bengali 0-9; reject Arabic-Indic / Devanagari / fullwidth.
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("\u0662+\u0663").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("\u0968+\u0969").getStatus());
        Assert.assertEquals(GboardCalculatorEngine.Status.ERROR,
                GboardCalculatorEngine.evaluate("\uff12+\uff13").getStatus());
    }

    private static void assertResult(String expression, String expected) {
        GboardCalculatorEngine.Evaluation evaluation =
                GboardCalculatorEngine.evaluate(expression);
        Assert.assertEquals(GboardCalculatorEngine.Status.VALID, evaluation.getStatus());
        Assert.assertEquals(expected, evaluation.getResult());
    }
}
