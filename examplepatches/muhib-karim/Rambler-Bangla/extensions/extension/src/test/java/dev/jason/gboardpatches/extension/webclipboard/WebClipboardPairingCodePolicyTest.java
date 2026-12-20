package dev.jason.gboardpatches.extension.webclipboard;
import org.junit.*;
import java.security.SecureRandom;
import static org.junit.Assert.*;
public final class WebClipboardPairingCodePolicyTest {
    @Test public void acceptsFourToTwentyAsciiLettersOrDigits() {
        assertTrue(WebClipboardPairingCodePolicy.isValid("0000")); assertTrue(WebClipboardPairingCodePolicy.isValid("aZ09"));
        assertTrue(WebClipboardPairingCodePolicy.isValid("A".repeat(20)));
    }
    @Test public void rejectsCodesOutsideTheLengthRange() {
        assertFalse(WebClipboardPairingCodePolicy.isValid(null)); assertFalse(WebClipboardPairingCodePolicy.isValid(""));
        assertFalse(WebClipboardPairingCodePolicy.isValid("123")); assertFalse(WebClipboardPairingCodePolicy.isValid("A".repeat(21)));
    }
    @Test public void rejectsAnythingThatIsNotAnAsciiLetterOrDigit() {
        assertFalse(WebClipboardPairingCodePolicy.isValid("12 34")); assertFalse(WebClipboardPairingCodePolicy.isValid(" 1234"));
        assertFalse(WebClipboardPairingCodePolicy.isValid("12-34")); assertFalse(WebClipboardPairingCodePolicy.isValid("abc_"));
        assertFalse(WebClipboardPairingCodePolicy.isValid("12\n34")); assertFalse(WebClipboardPairingCodePolicy.isValid("12é34"));
        // Full-width and other non-ASCII digits are not accepted as digits.
        assertFalse(WebClipboardPairingCodePolicy.isValid("１２３４")); assertFalse(WebClipboardPairingCodePolicy.isValid("١٢٣٤"));
    }
    @Test public void generatedCodesAreFourDigits() {
        SecureRandom random = new SecureRandom();
        for (int index = 0; index < 500; index++) {
            String code = WebClipboardPairingCodePolicy.generate(random);
            assertTrue(code, code.matches("[0-9]{4}"));
            assertTrue(WebClipboardPairingCodePolicy.isGeneratedFormat(code));
        }
        assertTrue(WebClipboardPairingCodePolicy.generate(null).matches("[0-9]{4}"));
    }
    @Test public void onlyGeneratedFormatCodesAdvertiseTheirLength() {
        assertEquals(4, WebClipboardPairingCodePolicy.advertisedLength("0042")); assertEquals(0, WebClipboardPairingCodePolicy.advertisedLength("12345"));
        assertEquals(0, WebClipboardPairingCodePolicy.advertisedLength("12a4"));
        assertEquals(0, WebClipboardPairingCodePolicy.advertisedLength("abcdefgh")); assertEquals(0, WebClipboardPairingCodePolicy.advertisedLength(""));
        assertEquals(0, WebClipboardPairingCodePolicy.advertisedLength(null));
    }
    @Test public void matchingIsExactAndCaseSensitive() {
        assertTrue(WebClipboardPairingCodePolicy.matches("AbCd12", "AbCd12")); assertFalse(WebClipboardPairingCodePolicy.matches("AbCd12", "abcd12"));
        assertFalse(WebClipboardPairingCodePolicy.matches("1234", "12345")); assertFalse(WebClipboardPairingCodePolicy.matches("12345", "1234"));
    }
    @Test public void suppliedCodeIsNeverReducedToItsDigitsOrItsLastCharacters() {
        // Lenient matching would let these through when the code is 1234.
        assertFalse(WebClipboardPairingCodePolicy.matches("1234", "99991234")); assertFalse(WebClipboardPairingCodePolicy.matches("1234", "a1b2c3d4"));
        assertFalse(WebClipboardPairingCodePolicy.matches("1234", "12-34"));
        // A value with no digits must not fall back to an all-zero code.
        assertFalse(WebClipboardPairingCodePolicy.matches("0000", "abc")); assertFalse(WebClipboardPairingCodePolicy.matches("0000", ""));
        assertFalse(WebClipboardPairingCodePolicy.matches("0000", null));
    }
    @Test public void malformedExpectedCodeMatchesNothing() {
        assertFalse(WebClipboardPairingCodePolicy.matches("", "")); assertFalse(WebClipboardPairingCodePolicy.matches(null, null));
        assertFalse(WebClipboardPairingCodePolicy.matches("12", "12")); assertFalse(WebClipboardPairingCodePolicy.matches("12 34", "12 34"));
    }
    @Test public void attemptIdentityIsBoundedForOversizedValues() {
        assertEquals("", WebClipboardPairingCodePolicy.attemptIdentity(null)); assertEquals("9999", WebClipboardPairingCodePolicy.attemptIdentity("9999"));
        String first = WebClipboardPairingCodePolicy.attemptIdentity("9".repeat(21));
        String second = WebClipboardPairingCodePolicy.attemptIdentity("8".repeat(100_000)); assertEquals(first, second);
        assertTrue(first.length() <= WebClipboardPairingCodePolicy.MAX_LENGTH);
        // The shared identity can never be confused with a real code.
        assertFalse(WebClipboardPairingCodePolicy.isValid(first));
    }
}
