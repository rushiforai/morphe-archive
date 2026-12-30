package app.southstar21.extension.shared.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class LookCodeTest {
    private static final LookCode CODES = new LookCode('R', false);
    private static final String PREFIX = CODES.prefix;

    @Before
    public void setUp() {
        TestPreferences.install();
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    private static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

    /** A build with every field at a random value in its range, the custom color only with the Custom tint. */
    private static Map<String, Integer> randomBuild(Random random) {
        Map<String, Integer> values = new HashMap<>();
        for (LookCode.Field field : LookCode.FIELDS) {
            if (field.key.equals(LookCode.CUSTOM_COLOR_KEY)) continue;
            values.put(field.key, field.min + random.nextInt(field.max - field.min + 1));
        }
        for (LookCode.Field field : LookCode.LATER) values.put(field.key, random.nextInt(2));
        if (random.nextBoolean()) values.put(LookCode.TINT_KEY, LookCode.CUSTOM_TINT);
        if (values.get(LookCode.TINT_KEY) == LookCode.CUSTOM_TINT) {
            values.put(LookCode.CUSTOM_COLOR_KEY, random.nextInt(0x1000000) | 0xFF000000);
        }
        return values;
    }

    private static Map<String, Integer> baseBuild() {
        Map<String, Integer> values = new HashMap<>();
        for (LookCode.Field field : LookCode.FIELDS) {
            if (!field.key.equals(LookCode.CUSTOM_COLOR_KEY)) values.put(field.key, field.base);
        }
        for (LookCode.Field field : LookCode.LATER) values.put(field.key, field.base);
        return values;
    }

    @Test
    public void baseBuildIsTheShortestCode() throws Exception {
        String code = CODES.write(baseBuild());
        assertTrue(code, code.startsWith(PREFIX));
        assertEquals(baseBuild(), CODES.read(code));
        // 24 presence bits and the 16-bit checksum: 40 bits, 8 letters.
        assertEquals(PREFIX.length() + 8 + 1, code.length());
    }

    @Test
    public void randomBuildsRoundTrip() throws Exception {
        Random random = new Random(21);
        for (int i = 0; i < 2000; i++) {
            Map<String, Integer> build = randomBuild(random);
            String code = CODES.write(build);
            assertEquals(code, build, CODES.read(code));
        }
    }

    @Test
    public void customColorOnlyTravelsWithTheCustomTint() throws Exception {
        Map<String, Integer> build = baseBuild();
        build.put(LookCode.TINT_KEY, 2);
        build.put(LookCode.CUSTOM_COLOR_KEY, 0xFF123456);
        Map<String, Integer> decoded = CODES.read(CODES.write(build));
        assertFalse(decoded.containsKey(LookCode.CUSTOM_COLOR_KEY));
        assertEquals(2, (int) decoded.get(LookCode.TINT_KEY));
    }

    @Test
    public void customTintWithTheBaseColorKeepsItsColor() throws Exception {
        Map<String, Integer> build = baseBuild();
        build.put(LookCode.TINT_KEY, LookCode.CUSTOM_TINT);
        build.put(LookCode.CUSTOM_COLOR_KEY, 0xFF5E5CE6);
        String code = CODES.write(build);
        assertEquals(build, CODES.read(code));
        assertEquals(code, CODES.write(CODES.read(code)));
    }

    /** What came later is only in a code that needs it: the others are the codes they always were. */
    @Test
    public void theScreenEdgeTravelsOnlyWhenItIsNotAsItComes() throws Exception {
        String usual = CODES.write(baseBuild());
        assertEquals(PREFIX + "0000-1K4W", usual);
        Map<String, Integer> build = baseBuild();
        build.put("glass_look_edge_only", 1);
        assertTrue(CODES.write(build).length() > usual.length());
        assertEquals(build, CODES.read(CODES.write(build)));
        build.put("liquid_glass_frosted_edges", 0);
        assertEquals(build, CODES.read(CODES.write(build)));
        LookCode expressive = new LookCode('R', true);
        Map<String, Integer> read = expressive.read(expressive.write(build));
        assertEquals(0, (int) read.get("liquid_glass_frosted_edges"));
        assertEquals(1, (int) read.get("glass_look_edge_only"));
    }

    /** Codes shared before: they must keep reading as they did. */
    @Test
    public void readsCodesSharedBefore() throws Exception {
        assertEquals(baseBuild(), CODES.read("SS21-RG1-0000-1K4W"));
        Map<String, Integer> neon = baseBuild();
        neon.put("liquid_glass_tint", 2);
        neon.put("liquid_glass_vibrancy", 180);
        neon.put("liquid_glass_rim", 180);
        neon.put("liquid_glass_opacity", 75);
        neon.put("liquid_glass_refraction", 90);
        neon.put("liquid_glass_southstar21_style", 1);
        assertEquals(neon, CODES.read(NEON));
        Map<String, Integer> custom = baseBuild();
        custom.put(LookCode.TINT_KEY, LookCode.CUSTOM_TINT);
        custom.put(LookCode.CUSTOM_COLOR_KEY, 0xFF123456);
        assertEquals(custom, CODES.read(CUSTOM));
        // The Custom tint with the base color, which the code leaves out.
        custom.put(LookCode.CUSTOM_COLOR_KEY, 0xFF5E5CE6);
        assertEquals(custom, CODES.read(CUSTOM_BASE));
    }

    /** From before the southstar21 press was the default: a code that leaves it out still means the iOS one. */
    @Test
    public void codesFromBeforeKeepTheIosPress() throws Exception {
        for (String code : new String[]{"SS21-RG1-0000-1K4W", CUSTOM, CUSTOM_BASE}) {
            assertEquals(code, 0, (int) CODES.read(code).get("liquid_glass_southstar21_style"));
        }
        assertEquals("iOS", GarageKind.GLASS.nameOf(CODES.read("SS21-RG1-0000-1K4W")));
        assertEquals("SS21-RG1-0000-1K4W", CODES.write(GarageKind.GLASS.look("iOS")));
    }

    @Test
    public void anUntouchedBarsCodeReadsAsSouthstar21() throws Exception {
        String code = CODES.write(GarageKind.GLASS.stored());
        Map<String, Integer> read = CODES.read(code);
        assertEquals(1, (int) read.get("liquid_glass_southstar21_style"));
        assertEquals("southstar21", GarageKind.GLASS.nameOf(read));
        assertEquals(0, GarageKind.GLASS.changes(read, GarageKind.GLASS.defaults()));
    }

    private static final String NEON = "SS21-RG1-Q900-1PMQ-0NM5-Q8Q";
    private static final String CUSTOM = "SS21-RG1-0100-3093-8NN7-MG";
    private static final String CUSTOM_BASE = "SS21-RG1-0100-11AR-8";

    @Test
    public void readsCodesWithSpacesOrWordsAfterThem() throws Exception {
        Map<String, Integer> build = randomBuild(new Random(11));
        String code = CODES.write(build);
        assertEquals(build, CODES.read(code.replace("-", " ")));
        assertEquals(build, CODES.read("Try " + code.replace("-", " ") + " tonight, see you"));
        assertEquals(build, CODES.read(code + "-enjoy"));
        assertEquals(build, CODES.read(code + " enjoy"));
    }

    @Test
    public void namesWithQuotesInThemComeThrough() {
        String message = CODES.shareText("My \"neon\" look", CODES.write(baseBuild()));
        assertEquals("My \"neon\" look", CODES.nameFrom(message));
    }

    @Test
    public void lettersThatGrowInUpperCaseBeforeACodeDontMoveIt() throws Exception {
        String code = CODES.write(baseBuild());
        for (String before : new String[]{"S\u00FC\u00DF ", "\u00DF\u00DF\u00DF ", "\uFB01ne ", "\u0149 "}) {
            assertEquals(code, CODES.findIn(before + code));
            assertEquals(code, CODES.findIn(before + code + " and more"));
            assertEquals(baseBuild(), CODES.read(before + code.toLowerCase(Locale.ROOT)));
        }
        assertEquals("S\u00FC\u00DF", CODES.nameFrom("\u201CS\u00FC\u00DF\u201D: " + code));
    }

    @Test
    public void aCodeWithNothingAfterItsGIsCutShort() {
        try {
            CODES.read("SS21-RG");
            fail("Loaded SS21-RG");
        } catch (LookCode.BadCode expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("cut short"));
        }
    }

    @Test
    public void outOfRangeValuesAreClamped() throws Exception {
        Map<String, Integer> build = baseBuild();
        build.put("liquid_glass_height", 500);
        build.put("liquid_glass_vibrancy", -3);
        Map<String, Integer> decoded = CODES.read(CODES.write(build));
        assertEquals(84, (int) decoded.get("liquid_glass_height"));
        assertEquals(50, (int) decoded.get("liquid_glass_vibrancy"));
    }

    @Test
    public void readsCodesTypedLooselyOrInsideAMessage() throws Exception {
        Map<String, Integer> build = randomBuild(new Random(7));
        String code = CODES.write(build);
        assertEquals(build, CODES.read(code.toLowerCase(Locale.ROOT)));
        assertEquals(build, CODES.read(code.replace("-", "")));
        String message = CODES.shareText("Night drive", code);
        assertEquals(build, CODES.read(message));
        assertEquals("Night drive", CODES.nameFrom(message));
    }

    /**
     * Past the presence bits a mistyped letter can't shift the fields after it, so the CRC-16
     * catches every one: a changed letter is a burst of at most 5 bits.
     */
    @Test
    public void checksumCatchesEveryMistypedLetterAfterThePresenceBits() throws Exception {
        Random random = new Random(3);
        int firstSafe = (LookCode.FIELDS.length + 4) / 5;
        for (int n = 0; n < 20; n++) {
            String body = CODES.write(randomBuild(random)).substring(PREFIX.length()).replace("-", "");
            for (int i = firstSafe; i < body.length(); i++) {
                for (char c : ALPHABET.toCharArray()) {
                    if (c == body.charAt(i)) continue;
                    String typo = body.substring(0, i) + c + body.substring(i + 1);
                    try {
                        CODES.read(PREFIX + typo);
                        fail("A typo at letter " + i + " got through: " + typo);
                    } catch (LookCode.BadCode expected) {
                        // As it should.
                    }
                }
            }
        }
    }

    @Test
    public void turnsDownBadCodes() {
        String code = CODES.write(randomBuild(new Random(5)));
        assertBad(code.substring(0, code.length() - 3));
        assertBad("SS21-RG2-AAAA-BBBB");
        assertBad("hello");
        assertBad(null);
    }

    private static void assertBad(String text) {
        try {
            CODES.read(text);
            fail("Loaded " + text);
        } catch (LookCode.BadCode expected) {
            assertNotNull(expected.getMessage());
        }
    }

    /** Every glass setting, by key, from the classes that declare them. */
    private static Map<String, Setting> glassSettings() throws IllegalAccessException {
        Map<String, Setting> settings = new HashMap<>();
        for (Class<?> owner : new Class<?>[]{BarSettings.class, BarStyle.class}) {
            for (Field field : owner.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || !Setting.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Setting setting = (Setting) field.get(null);
                settings.put(setting.key, setting);
            }
        }
        return settings;
    }

    /** A code's fields can't hold values the settings don't allow, or miss ones they do. */
    @Test
    public void fieldsMatchTheSettingsRanges() throws Exception {
        Map<String, Setting> settings = glassSettings();
        ChoiceSetting tint = (ChoiceSetting) settings.get(LookCode.TINT_KEY);
        assertEquals(LookCode.CUSTOM_COLOR_KEY, tint.customKey());
        assertTrue(tint.isCustom(LookCode.CUSTOM_TINT));
        for (LookCode.Field field : LookCode.FIELDS) {
            if (field.key.equals(LookCode.CUSTOM_COLOR_KEY)) continue;
            Setting setting = settings.get(field.key);
            assertNotNull("No setting for " + field.key, setting);
            if (setting instanceof IntSetting) {
                IntSetting s = (IntSetting) setting;
                assertEquals(field.key + " min", s.min, field.min);
                assertEquals(field.key + " max", s.max, field.max);
            } else if (setting instanceof BooleanSetting) {
                assertEquals(field.key, 0, field.min);
                assertEquals(field.key, 1, field.max);
            } else if (setting instanceof ChoiceSetting) {
                assertEquals(field.key, 0, field.min);
                assertTrue(field.key + " has more options than the code has room for",
                        ((ChoiceSetting) setting).labels.length <= field.max + 1);
            } else {
                fail(field.key + " is a " + setting.getClass().getSimpleName());
            }
            assertTrue(field.key + " base out of range", field.base >= field.min && field.base <= field.max);
        }
    }

    private static String refused(LookCode codes, String text) {
        try {
            codes.read(text);
            throw new AssertionError("Loaded " + text);
        } catch (LookCode.BadCode e) {
            return e.getMessage();
        }
    }

    @Test
    public void everyAppHasItsOwnCodesAndTurnsDownTheOthers() throws Exception {
        String[] names = {"Reddit", "X", "YouTube", "Pinterest", "YouTube Music"};
        for (boolean expressive : new boolean[]{false, true}) {
            for (int a = 0; a < LookCode.APPS.length(); a++) {
                LookCode mine = new LookCode(LookCode.APPS.charAt(a), expressive);
                TestPreferences.install(new TestPreferences.TestApp(LookCode.APPS.charAt(a), names[a]));
                String code = mine.write(new HashMap<>());
                assertTrue(code, code.startsWith("SS21-" + LookCode.APPS.charAt(a) + (expressive ? "E1-" : "G1-")));
                assertNotNull(mine.read(code));
                assertNotNull(mine.read(mine.shareText("Night", code)));
                for (int b = 0; b < LookCode.APPS.length(); b++) {
                    if (a == b) continue;
                    for (boolean kind : new boolean[]{false, true}) {
                        String other = new LookCode(LookCode.APPS.charAt(b), kind).write(new HashMap<>());
                        assertEquals("That code is for " + names[b] + ": it only loads there, not in " + names[a] + ".",
                                refused(mine, other));
                        assertEquals(refused(mine, other), refused(mine, other.toLowerCase(Locale.ROOT).replace("-", "")));
                    }
                }
                assertTrue(refused(mine, "SS21-G1-0000-1K4W").contains("Instagram"));
                assertTrue(refused(mine, "SS21-E1-0000-1K4W").contains("Instagram"));
                assertEquals("That isn't a code. They start with " + mine.prefix.substring(0, 8) + ".", refused(mine, "hello"));
            }
        }
    }

    @Test
    public void theOtherGaragesCodeSaysWhereItGoes() {
        assertTrue(refused(CODES, new LookCode('R', true).write(new HashMap<>())).contains("Expressive garage"));
        assertTrue(refused(new LookCode('R', true), CODES.write(new HashMap<>())).contains("Glass garage"));
    }

    @Test
    public void onlyAppsThatAreKnownHaveCodes() {
        try {
            new LookCode('Z', false);
        } catch (IllegalArgumentException expected) {
            return;
        }
        fail("Z has codes");
    }

    /** A code's letters are ones that survive being read out. */
    @Test
    public void theAppsLettersAreInTheAlphabetAndDifferent() {
        for (int i = 0; i < LookCode.APPS.length(); i++) {
            char c = LookCode.APPS.charAt(i);
            assertTrue(ALPHABET.indexOf(c) > 9);
            assertEquals(i, LookCode.APPS.lastIndexOf(c));
            assertTrue(c != 'G' && c != 'E');
        }
    }
}
