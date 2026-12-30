package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.TestPreferences;

public class ExpressiveLookTest {
    @Before
    public void setUp() {
        TestPreferences.install();
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    @Test
    public void untouchedLooksAsDesigned() {
        ExpressiveLook look = ExpressiveLook.PLAIN;
        assertEquals(1f, look.size, 0f);
        assertEquals(1f, look.shadow, 0f);
        assertEquals(8, look.gapDp);
        assertEquals(-1, look.shape);
        for (float damping : new float[]{0.6f, 0.75f, 0.8f}) assertEquals(damping, look.damping(damping), 1e-5f);
        assertEquals(380f, look.stiffness(380f), 0f);
        for (int kind = ExpressiveLayout.TOOLBAR; kind <= ExpressiveLayout.GLOW; kind++) {
            assertEquals(ExpressiveLayout.heightDp(kind), look.heightDp(kind), 0.5f);
        }
    }

    @Test
    public void bounceNeverStopsASpringFromSettling() {
        for (int bounce = 0; bounce <= 100; bounce++) {
            int b = bounce;
            ExpressiveLook look = new ExpressiveLook(s -> s == ExpressiveLook.BOUNCE ? b : s == ExpressiveLook.SPEED ? 100 : 0);
            float damping = look.damping(0.6f);
            assertTrue("" + damping, damping >= 0.3f && damping <= 1f);
        }
    }

    /** The code holds every setting of the garage, with its range and its default as the base. */
    @Test
    public void codesHoldEverySetting() {
        Map<String, BuildCode.Field> fields = new HashMap<>();
        for (BuildCode.Field f : BuildCode.EXPRESSIVE_FIELDS) fields.put(f.key, f);
        for (Setting setting : GarageKind.expressiveSettings()) {
            BuildCode.Field f = fields.get(setting.key);
            assertNotNull(setting.key, f);
            if (setting instanceof IntSetting) {
                assertEquals(setting.key, ((IntSetting) setting).min, f.min);
                assertEquals(setting.key, ((IntSetting) setting).max, f.max);
                assertEquals(setting.key, ((IntSetting) setting).getDefault(), f.base);
            } else if (setting instanceof ChoiceSetting) {
                assertTrue(setting.key, ((ChoiceSetting) setting).labels.length - 1 <= f.max);
                assertEquals(setting.key, ((ChoiceSetting) setting).getDefault(), f.base);
            } else {
                assertEquals(setting.key, ((BooleanSetting) setting).getDefault() ? 1 : 0, f.base);
            }
        }
        assertEquals(GarageKind.expressiveSettings().size() + 1, fields.size());
        assertTrue(LiquidGlassNavBarPatch.EXPRESSIVE_COLORS.isCustom(BuildCode.CUSTOM_COLORS));
    }

    @Test
    public void codesRoundTripAndStayApart() throws Exception {
        Random random = new Random(3);
        for (int i = 0; i < 500; i++) {
            Map<String, Integer> build = new HashMap<>();
            for (BuildCode.Field f : BuildCode.EXPRESSIVE_FIELDS) {
                if (!f.key.endsWith("_custom")) build.put(f.key, f.min + random.nextInt(f.max - f.min + 1));
            }
            if (build.get("expressive_bar_colors") == BuildCode.CUSTOM_COLORS) {
                build.put("expressive_bar_colors_custom", random.nextInt(0x1000000) | 0xFF000000);
            }
            String code = BuildCode.EXPRESSIVE.write(build);
            assertTrue(code, code.startsWith("SS21-E1-"));
            assertEquals(code, build, BuildCode.EXPRESSIVE.read("Try “It”: " + code + " now"));
            assertNull(BuildCode.find(code));
            try {
                BuildCode.decode(code);
                fail(code);
            } catch (BuildCode.BadCode e) {
                assertTrue(e.getMessage(), e.getMessage().contains("Expressive garage"));
            }
        }
    }

    @Test
    public void readyMadeLooksAreKnownAndDifferent() {
        for (GarageKind kind : new GarageKind[]{GarageKind.GLASS, GarageKind.EXPRESSIVE}) {
            Set<String> codes = new HashSet<>();
            for (String name : kind.looks.keySet()) {
                Map<String, Integer> values = kind.look(name);
                assertEquals("" + name, kind.defaults().keySet(), values.keySet());
                assertEquals(name, kind.lookMatching(values));
                assertTrue(name, codes.add(kind.codes.write(values)));
            }
        }
    }

    @Test
    public void theTwoGaragesKeepTheirSettingsApart() {
        List<Setting> glass = GarageKind.GLASS.settings();
        for (Setting setting : GarageKind.EXPRESSIVE.settings()) assertTrue(setting.key, !glass.contains(setting));
        assertTrue(glass.contains(NavbarStyle.OPACITY));
        // As many as a glass code holds, without the Custom tint's color.
        assertEquals(BuildCode.FIELDS.length - 1, glass.size());
    }

    @Test
    public void eachGarageHasRoomForItsOwn() {
        for (int i = 0; i < SavedBuilds.MAX; i++) SavedBuilds.add("Glass " + i, "SS21-G1-" + i);
        assertEquals(1, SavedBuilds.add("Shape", "SS21-E1-1").size());
        assertEquals(SavedBuilds.MAX, SavedBuilds.all(BuildCode.GLASS).size());
        assertEquals(1, SavedBuilds.all(BuildCode.EXPRESSIVE).size());
        List<SavedBuilds.Build> added = SavedBuilds.add("Glass more", "SS21-G1-more");
        assertEquals("Glass 0", added.get(1).name);
        assertEquals(1, SavedBuilds.all(BuildCode.EXPRESSIVE).size());
    }

    private static double contrast(int a, int b) {
        double x = light(a), y = light(b);
        return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
    }

    private static double light(int color) {
        double l = Tones.lch(color)[0];
        double f = (l + 16) / 116;
        return l > 8 ? f * f * f : l / 903.3;
    }

    @Test
    public void anyColorMakesReadableTones() {
        for (int hue = 0; hue < 360; hue += 10) {
            double h = Math.toRadians(hue);
            // The pairs words and icons are drawn in.
            assertTrue(contrast(Tones.tone(80, 60, h), Tones.tone(20, 60, h)) > 4.5);
            assertTrue(contrast(Tones.tone(90, 60, h), Tones.tone(30, 60, h)) > 4.5);
            assertTrue(contrast(Tones.tone(40, 60, h), 0xFFFFFFFF) > 4.5);
            assertEquals(40, Tones.lch(Tones.tone(40, 30, h))[0], 1.0);
        }
    }
}
