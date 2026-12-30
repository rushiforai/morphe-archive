package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;

public class BuildCodeTest {
    private static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ";

    /** A build with every field at a random value in its range, the custom color only with the Custom tint. */
    private static Map<String, Integer> randomBuild(Random random) {
        Map<String, Integer> values = new HashMap<>();
        for (BuildCode.Field field : BuildCode.FIELDS) {
            if (field.key.equals(BuildCode.CUSTOM_COLOR_KEY)) continue;
            values.put(field.key, field.min + random.nextInt(field.max - field.min + 1));
        }
        if (random.nextBoolean()) values.put(BuildCode.TINT_KEY, BuildCode.CUSTOM_TINT);
        if (values.get(BuildCode.TINT_KEY) == BuildCode.CUSTOM_TINT) {
            values.put(BuildCode.CUSTOM_COLOR_KEY, random.nextInt(0x1000000) | 0xFF000000);
        }
        return values;
    }

    private static Map<String, Integer> baseBuild() {
        Map<String, Integer> values = new HashMap<>();
        for (BuildCode.Field field : BuildCode.FIELDS) {
            if (!field.key.equals(BuildCode.CUSTOM_COLOR_KEY)) values.put(field.key, field.base);
        }
        return values;
    }

    @Test
    public void baseBuildIsTheShortestCode() throws Exception {
        String code = BuildCode.encode(baseBuild());
        assertTrue(code, code.startsWith(BuildCode.PREFIX));
        assertEquals(baseBuild(), BuildCode.decode(code));
        // 24 presence bits and the 16-bit checksum: 40 bits, 8 letters.
        assertEquals(BuildCode.PREFIX.length() + 8 + 1, code.length());
    }

    @Test
    public void randomBuildsRoundTrip() throws Exception {
        Random random = new Random(21);
        for (int i = 0; i < 2000; i++) {
            Map<String, Integer> build = randomBuild(random);
            String code = BuildCode.encode(build);
            assertEquals(code, build, BuildCode.decode(code));
        }
    }

    @Test
    public void customColorOnlyTravelsWithTheCustomTint() throws Exception {
        Map<String, Integer> build = baseBuild();
        build.put(BuildCode.TINT_KEY, 2);
        build.put(BuildCode.CUSTOM_COLOR_KEY, 0xFF123456);
        Map<String, Integer> decoded = BuildCode.decode(BuildCode.encode(build));
        assertFalse(decoded.containsKey(BuildCode.CUSTOM_COLOR_KEY));
        assertEquals(2, (int) decoded.get(BuildCode.TINT_KEY));
    }

    @Test
    public void customTintWithTheBaseColorKeepsItsColor() throws Exception {
        Map<String, Integer> build = baseBuild();
        build.put(BuildCode.TINT_KEY, BuildCode.CUSTOM_TINT);
        build.put(BuildCode.CUSTOM_COLOR_KEY, 0xFF5E5CE6);
        String code = BuildCode.encode(build);
        assertEquals(build, BuildCode.decode(code));
        assertEquals(code, BuildCode.encode(BuildCode.decode(code)));
    }

    /** Codes shared before: they must keep reading as they did. */
    @Test
    public void readsCodesSharedBefore() throws Exception {
        assertEquals(baseBuild(), BuildCode.decode("SS21-G1-0000-1K4W"));
        Map<String, Integer> neon = baseBuild();
        neon.put("liquid_glass_tint", 2);
        neon.put("liquid_glass_vibrancy", 180);
        neon.put("liquid_glass_rim", 180);
        neon.put("liquid_glass_opacity", 75);
        neon.put("liquid_glass_refraction", 90);
        neon.put("liquid_glass_southstar21_style", 1);
        assertEquals(neon, BuildCode.decode(NEON));
        Map<String, Integer> custom = baseBuild();
        custom.put(BuildCode.TINT_KEY, BuildCode.CUSTOM_TINT);
        custom.put(BuildCode.CUSTOM_COLOR_KEY, 0xFF123456);
        assertEquals(custom, BuildCode.decode(CUSTOM));
        // The Custom tint with the base color, which the code leaves out.
        custom.put(BuildCode.CUSTOM_COLOR_KEY, 0xFF5E5CE6);
        assertEquals(custom, BuildCode.decode(CUSTOM_BASE));
    }

    private static final String NEON = "SS21-G1-Q900-1PMQ-0NM5-Q8Q";
    private static final String CUSTOM = "SS21-G1-0100-3093-8NN7-MG";
    private static final String CUSTOM_BASE = "SS21-G1-0100-11AR-8";

    @Test
    public void readsCodesWithSpacesOrWordsAfterThem() throws Exception {
        Map<String, Integer> build = randomBuild(new Random(11));
        String code = BuildCode.encode(build);
        assertEquals(build, BuildCode.decode(code.replace("-", " ")));
        assertEquals(build, BuildCode.decode("Try " + code.replace("-", " ") + " tonight, see you"));
        assertEquals(build, BuildCode.decode(code + "-enjoy"));
        assertEquals(build, BuildCode.decode(code + " enjoy"));
    }

    @Test
    public void namesWithQuotesInThemComeThrough() {
        String message = BuildCode.message("My \"neon\" look", BuildCode.encode(baseBuild()));
        assertEquals("My \"neon\" look", BuildCode.nameIn(message));
    }

    @Test
    public void lettersThatGrowInUpperCaseBeforeACodeDontMoveIt() throws Exception {
        String code = BuildCode.encode(baseBuild());
        for (String before : new String[]{"S\u00FC\u00DF ", "\u00DF\u00DF\u00DF ", "\uFB01ne ", "\u0149 "}) {
            assertEquals(code, BuildCode.find(before + code));
            assertEquals(code, BuildCode.find(before + code + " and more"));
            assertEquals(baseBuild(), BuildCode.decode(before + code.toLowerCase(Locale.ROOT)));
        }
        assertEquals("S\u00FC\u00DF", BuildCode.nameIn("\u201CS\u00FC\u00DF\u201D: " + code));
    }

    @Test
    public void aCodeWithNothingAfterItsGIsCutShort() {
        try {
            BuildCode.decode("SS21-G");
            fail("Loaded SS21-G");
        } catch (BuildCode.BadCode expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("cut short"));
        }
    }

    @Test
    public void outOfRangeValuesAreClamped() throws Exception {
        Map<String, Integer> build = baseBuild();
        build.put("liquid_glass_height", 500);
        build.put("liquid_glass_vibrancy", -3);
        Map<String, Integer> decoded = BuildCode.decode(BuildCode.encode(build));
        assertEquals(84, (int) decoded.get("liquid_glass_height"));
        assertEquals(50, (int) decoded.get("liquid_glass_vibrancy"));
    }

    @Test
    public void readsCodesTypedLooselyOrInsideAMessage() throws Exception {
        Map<String, Integer> build = randomBuild(new Random(7));
        String code = BuildCode.encode(build);
        assertEquals(build, BuildCode.decode(code.toLowerCase(Locale.ROOT)));
        assertEquals(build, BuildCode.decode(code.replace("-", "")));
        String message = BuildCode.message("Night drive", code);
        assertEquals(build, BuildCode.decode(message));
        assertEquals("Night drive", BuildCode.nameIn(message));
    }

    /**
     * Past the presence bits a mistyped letter can't shift the fields after it, so the CRC-16
     * catches every one: a changed letter is a burst of at most 5 bits.
     */
    @Test
    public void checksumCatchesEveryMistypedLetterAfterThePresenceBits() throws Exception {
        Random random = new Random(3);
        int firstSafe = (BuildCode.FIELDS.length + 4) / 5;
        for (int n = 0; n < 20; n++) {
            String body = BuildCode.encode(randomBuild(random)).substring(BuildCode.PREFIX.length()).replace("-", "");
            for (int i = firstSafe; i < body.length(); i++) {
                for (char c : ALPHABET.toCharArray()) {
                    if (c == body.charAt(i)) continue;
                    String typo = body.substring(0, i) + c + body.substring(i + 1);
                    try {
                        BuildCode.decode(BuildCode.PREFIX + typo);
                        fail("A typo at letter " + i + " got through: " + typo);
                    } catch (BuildCode.BadCode expected) {
                        // As it should.
                    }
                }
            }
        }
    }

    @Test
    public void turnsDownBadCodes() {
        String code = BuildCode.encode(randomBuild(new Random(5)));
        assertBad(code.substring(0, code.length() - 3));
        assertBad("SS21-G2-AAAA-BBBB");
        assertBad("hello");
        assertBad(null);
    }

    private static void assertBad(String text) {
        try {
            BuildCode.decode(text);
            fail("Loaded " + text);
        } catch (BuildCode.BadCode expected) {
            assertNotNull(expected.getMessage());
        }
    }

    /** Every glass setting, by key, from the classes that declare them. */
    private static Map<String, Setting> glassSettings() throws IllegalAccessException {
        Map<String, Setting> settings = new HashMap<>();
        for (Class<?> owner : new Class<?>[]{LiquidGlassNavBarPatch.class, NavbarStyle.class}) {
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
        ChoiceSetting tint = (ChoiceSetting) settings.get(BuildCode.TINT_KEY);
        assertEquals(BuildCode.CUSTOM_COLOR_KEY, tint.customKey());
        assertTrue(tint.isCustom(BuildCode.CUSTOM_TINT));
        for (BuildCode.Field field : BuildCode.FIELDS) {
            if (field.key.equals(BuildCode.CUSTOM_COLOR_KEY)) continue;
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
}
