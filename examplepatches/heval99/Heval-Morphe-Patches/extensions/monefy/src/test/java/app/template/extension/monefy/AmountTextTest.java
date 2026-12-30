package app.template.extension.monefy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class AmountTextTest {
    private static CharSequence[] parts(CharSequence title, CharSequence separator, CharSequence amount) {
        return new CharSequence[]{title, separator, amount};
    }

    @Test
    public void hidesTheAmountAndKeepsTheTitle() {
        AmountText text = AmountText.of(parts("Balance", " ", "$1,234.56"), "Balance $1,234.56");
        assertEquals("Balance \u2022\u2022\u2022\u2022\u2022", text.text(true).toString());
        assertEquals("Balance $1,234.56", text.text(false).toString());
    }

    @Test
    public void theDotsDoNotTellTheSizeOfTheAmount() {
        CharSequence small = AmountText.of(parts("", "", "$1"), "$1").text(true);
        CharSequence large = AmountText.of(parts("", "", "-$1,000,000.00"), "-$1,000,000.00").text(true);
        assertEquals(small, large);
        assertFalse(large.toString().contains("1"));
    }

    @Test
    public void leavesATextWithoutAnAmountAlone() {
        assertNull(AmountText.of(parts("Balance", " ", ""), "Balance "));
        assertNull(AmountText.of(parts("Balance", " ", null), "Balance "));
        assertNull(AmountText.of(null, "Balance"));
    }
}
