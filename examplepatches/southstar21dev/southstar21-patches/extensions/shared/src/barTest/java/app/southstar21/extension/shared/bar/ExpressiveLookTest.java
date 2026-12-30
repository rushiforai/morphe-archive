package app.southstar21.extension.shared.bar;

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
        Map<String, LookCode.Field> fields = new HashMap<>();
        for (LookCode.Field f : LookCode.EXPRESSIVE_FIELDS) fields.put(f.key, f);
        for (LookCode.Field f : LookCode.LATER) fields.put(f.key, f);
        for (Setting setting : GarageKind.expressiveSettings()) {
            LookCode.Field f = fields.get(setting.key);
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
        assertTrue(BarSettings.EXPRESSIVE_COLORS.isCustom(LookCode.CUSTOM_COLORS));
    }

    @Test
    public void codesRoundTripAndStayApart() throws Exception {
        Random random = new Random(3);
        for (int i = 0; i < 500; i++) {
            Map<String, Integer> build = new HashMap<>();
            for (LookCode.Field f : LookCode.EXPRESSIVE_FIELDS) {
                if (!f.key.endsWith("_custom")) build.put(f.key, f.min + random.nextInt(f.max - f.min + 1));
            }
            for (LookCode.Field f : LookCode.LATER) build.put(f.key, random.nextInt(2));
            if (build.get("expressive_bar_colors") == LookCode.CUSTOM_COLORS) {
                build.put("expressive_bar_colors_custom", random.nextInt(0x1000000) | 0xFF000000);
            }
            String code = LookCode.expressive().write(build);
            assertTrue(code, code.startsWith("SS21-RE1-"));
            assertEquals(code, build, LookCode.expressive().read("Try “It”: " + code + " now"));
            assertNull(LookCode.glass().findIn(code));
            try {
                LookCode.glass().read(code);
                fail(code);
            } catch (LookCode.BadCode e) {
                assertTrue(e.getMessage(), e.getMessage().contains("Expressive garage"));
            }
        }
    }

    @Test
    public void readyMadeLooksAreKnownAndDifferent() {
        for (GarageKind kind : new GarageKind[]{GarageKind.GLASS, GarageKind.EXPRESSIVE}) {
            Set<String> codes = new HashSet<>();
            for (String name : kind.looks().keySet()) {
                Map<String, Integer> values = kind.look(name);
                Set<String> keys = new HashSet<>(kind.defaults().keySet());
                for (Setting setting : BarSettings.edge()) assertTrue(keys.remove(setting.key));
                assertEquals("" + name, keys, values.keySet());
                assertEquals(name, kind.lookMatching(values));
                assertTrue(name, codes.add(kind.codes().write(values)));
            }
        }
    }

    @Test
    public void theTwoGaragesKeepTheirSettingsApart() {
        List<Setting> glass = GarageKind.GLASS.settings();
        for (Setting setting : GarageKind.EXPRESSIVE.settings()) {
            // Only the screen's edge is the same for both.
            assertEquals(setting.key, BarSettings.edge().contains(setting), glass.contains(setting));
        }
        assertTrue(glass.contains(BarStyle.OPACITY));
        // As many as a glass code holds, without the Custom tint's color.
        assertEquals(LookCode.FIELDS.length - 1 + LookCode.LATER.length, glass.size());
    }

    @Test
    public void eachGarageHasRoomForItsOwn() {
        for (int i = 0; i < SavedLooks.MAX; i++) SavedLooks.add("Glass " + i, "SS21-RG1-" + i);
        assertEquals(1, SavedLooks.add("Shape", "SS21-RE1-1").size());
        assertEquals(SavedLooks.MAX, SavedLooks.all(LookCode.glass()).size());
        assertEquals(1, SavedLooks.all(LookCode.expressive()).size());
        List<SavedLooks.Build> added = SavedLooks.add("Glass more", "SS21-RG1-more");
        assertEquals("Glass 0", added.get(1).name);
        assertEquals(1, SavedLooks.all(LookCode.expressive()).size());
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
