package app.template.extension.truecaller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import org.junit.After;
import org.junit.Test;

import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.SettingsOn;

public class BlockPatternsTest {
    /** A phone in a country with this calling code and trunk prefix; 0 and null when unknown. */
    private static boolean blocks(String number, int code, String trunk, String... words) {
        return BlockPatterns.matches(BlockPatterns.compile(Arrays.asList(words)), number, code, trunk);
    }

    private static boolean french(String number, String... words) {
        return blocks(number, 33, "0", words);
    }

    private static List<String> compile(String... words) {
        return BlockPatterns.compile(Arrays.asList(words));
    }

    @Test
    public void hashIsExactlyOneDigit() {
        assertTrue(blocks("+18005551234", 1, "1", "+1800555####"));
        assertFalse(blocks("+1800555123", 1, "1", "+1800555####"));
        assertFalse(blocks("+180055512345", 1, "1", "+1800555####"));
        assertFalse(blocks("+18005561234", 1, "1", "+1800555####"));
    }

    @Test
    public void starIsAnyDigitsAlsoNone() {
        assertTrue(french("+33140123456", "+33140*"));
        assertTrue(french("+33140", "+33140*"));
        assertTrue(french("+33140123456", "+33*3456"));
        assertTrue(french("+33140123456", "*0123*"));
        assertFalse(french("+33140123456", "+33141*"));
        assertFalse(french("+33140123456", "+33*3457"));
    }

    @Test
    public void entryWithoutWildcardIsAnExactNumber() {
        assertTrue(french("+33140123456", "+33140123456"));
        assertFalse(french("+331401234567", "+33140123456"));
    }

    @Test
    public void nationalPatternMatchesTheOwnCountryOnly() {
        assertTrue(french("+33140123456", "0140*"));
        assertTrue(french("0140123456", "0140*"));
        assertTrue(french("0033140123456", "0140*"));
        assertTrue(french("+33140123456", "140*"));
        // The same digits from another country, and the same number on a phone from another country.
        assertFalse(french("+44140123456", "0140*"));
        assertFalse(blocks("+33140123456", 44, "0", "0140*"));
        // A national pattern is never read as a country code.
        assertFalse(french("+49301234567", "4930*"));
    }

    @Test
    public void internationalPatternMatchesANationalNumber() {
        assertTrue(french("0140123456", "+33140*"));
        assertTrue(french("0140123456", "0033140*"));
        assertFalse(french("0140123456", "+44140*"));
    }

    @Test
    public void trunkPrefixesOfOtherCountries() {
        assertTrue(blocks("8005551234", 1, "1", "+1800555####"));
        assertTrue(blocks("18005551234", 1, "1", "+1800555####"));
        assertTrue(blocks("+18005551234", 1, "1", "800555*"));
        assertTrue(blocks("+18005551234", 1, "1", "1800555*"));
        assertTrue(blocks("+3612345678", 36, "06", "061234*"));
        // Italy and Denmark have no trunk prefix; the Italian 0 belongs to the number.
        assertTrue(blocks("+390612345678", 39, null, "06123*"));
        assertTrue(blocks("+4570123456", 45, null, "7012*"));
        assertFalse(blocks("+4570123456", 45, null, "07012*"));
    }

    @Test
    public void unknownCountryOnlyComparesTheNumberAsItArrived() {
        assertTrue(blocks("0140123456", 0, null, "0140*"));
        assertTrue(blocks("+33140123456", 0, null, "+33140*"));
        assertFalse(blocks("+33140123456", 0, null, "0140*"));
        assertFalse(blocks("0140123456", 0, null, "+33140*"));
    }

    @Test
    public void shortNumbersStayAsTheyArrived() {
        assertTrue(french("36179", "361##"));
        assertFalse(french("36179", "+33361*"));
        assertFalse(blocks("112", 45, null, "+45112*"));
        assertTrue(blocks("112", 45, null, "112"));
    }

    @Test
    public void separatorsAndOtherDigitsAreRead() {
        assertTrue(french("+33 1 40 12 34 56", "+33 (1) 40-*"));
        assertTrue(french("01.40.12.34.56", "01 40 *"));
        assertTrue(french("\u202a+33 1\u00a040\u201112\u202c 34 56", "0140*"));
        assertTrue(french("+33140123456", "\u0660\u0661\u0664\u0660*"));
    }

    @Test
    public void unusableEntriesAreSkipped() {
        assertEquals(Collections.emptyList(),
                compile("", " ", "*", "+*", "####", "12*", "+12*", "00*", "0012*", "0140x", "call*", "01+40*", "++33140*", "^0140.*$", "0140[1-3]*"));
        assertEquals(Collections.emptyList(), compile(String.join("", Collections.nCopies(41, "1"))));
        assertEquals(Arrays.asList("0140*", "+33162*"), compile("*", "0140*", "nope", "0 140 *", "0033 162*"));
        assertNull(BlockPatterns.clean(null, true));
    }

    @Test
    public void anUnusableEntryDoesNotStopTheOthers() {
        assertTrue(french("+33140123456", "*", "abc", "0140*"));
        assertFalse(french("+33612345678", "*", "abc", "0140*"));
    }

    @Test
    public void atMostFiftyPatterns() {
        List<String> words = new ArrayList<>();
        for (int i = 0; i < 80; i++) words.add("+45" + (1000 + i) + "*");
        List<String> patterns = BlockPatterns.compile(words);
        assertEquals(50, patterns.size());
        assertTrue(BlockPatterns.matches(patterns, "+4510491234", 45, null));
        assertFalse(BlockPatterns.matches(patterns, "+4510501234", 45, null));
    }

    @Test
    public void hiddenAndOddCallersNeverMatch() {
        for (String number : new String[] {null, "", " ", "+", "unknown", "Bank", "*100#", "sip:33140@example.com",
                String.join("", Collections.nCopies(33, "1"))}) {
            assertFalse(String.valueOf(number), french(number, "111*", "100*", "*140*"));
        }
    }

    @Test
    public void noPatternsNoMatch() {
        assertFalse(french("+33140123456"));
    }

    @Test(timeout = 2000)
    public void manyStarsStayFast() {
        List<String> words = new ArrayList<>();
        for (int i = 0; i < 50; i++) words.add("*1*1*1*1*1*1*1*1*1*1*1*1*1*1*1*1*" + (200 + i));
        List<String> patterns = BlockPatterns.compile(words);
        assertEquals(50, patterns.size());
        String number = String.join("", Collections.nCopies(32, "1"));
        for (int i = 0; i < 1000; i++) assertFalse(BlockPatterns.matches(patterns, number, 45, null));
    }

    @After
    public void settingsOff() {
        SettingsOn.reset();
    }

    private static void saved(String... words) {
        SettingsOn.start(BlockPatterns.FEATURE, new HashSet<>(Arrays.asList(words)));
    }

    /** What the hook in Truecaller asks, off Android: no SIM, so numbers are compared as they arrived. */
    @Test
    public void theHookReadsTheSavedPatterns() {
        assertFalse("not in the app", BlockPatterns.blocks(null, "+4511223344", ""));
        saved();
        assertFalse("nothing saved", BlockPatterns.blocks(null, "+4511223344", ""));
        saved("*", "+45");
        assertFalse("nothing usable", BlockPatterns.blocks(null, "+4511223344", ""));
        saved("+4511*");
        assertTrue(BlockPatterns.blocks(null, "+4511223344", ""));
        assertTrue("the second form", BlockPatterns.blocks(null, "", "+4511223344"));
        assertFalse(BlockPatterns.blocks(null, "+4522334455", null));
        assertFalse(BlockPatterns.blocks(null, null, null));
        saved("+4522*");
        assertTrue("a change counts at once", BlockPatterns.blocks(null, "+4522334455", ""));
        assertFalse(BlockPatterns.blocks(null, "+4511223344", ""));
        saved("112*");
        assertTrue(BlockPatterns.blocks(null, "1123", ""));
        assertFalse("an emergency number", BlockPatterns.blocks(null, "112", ""));
        assertFalse("an emergency number as the second form", BlockPatterns.blocks(null, "1123", "911"));
        assertNull(HevalSettings.failureOf(BlockPatterns.FEATURE));
    }
}
