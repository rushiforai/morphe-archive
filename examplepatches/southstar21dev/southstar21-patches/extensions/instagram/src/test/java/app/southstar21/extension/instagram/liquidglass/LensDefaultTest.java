package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.southstar21.extension.instagram.settings.TestPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;

/** The southstar21 style is on by default for new installs, and nobody else's bar changes. */
public class LensDefaultTest {
    private static final String KEY = "liquid_glass_southstar21_style";
    private static final String DECIDED = "liquid_glass_southstar21_default";
    private TestPreferences settings;

    @Before
    public void setUp() {
        settings = TestPreferences.install();
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    private static boolean lens() {
        return LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE.get();
    }

    private static void decided(boolean fresh) {
        TestPreferences.state().putRaw(DECIDED, fresh);
    }

    private static String untouchedLook() {
        return GarageKind.GLASS.lookMatching(GarageKind.GLASS.stored());
    }

    @Test
    public void offAndNothingStoredWhileItCantBeDecided() {
        assertFalse(lens());
        assertFalse(TestPreferences.state().contains(DECIDED));
    }

    @Test
    public void aNewInstallHasIt() {
        decided(true);
        assertTrue(lens());
        assertFalse(settings.contains(KEY));
        assertEquals("southstar21", untouchedLook());
    }

    @Test
    public void anUpdatedInstallStaysAsItWas() {
        decided(false);
        assertFalse(lens());
        assertEquals("iOS", untouchedLook());
    }

    @Test
    public void aStoredValueWins() {
        for (boolean fresh : new boolean[]{true, false}) {
            decided(fresh);
            for (boolean stored : new boolean[]{true, false}) {
                settings.putRaw(KEY, stored);
                assertEquals(stored, lens());
            }
        }
    }

    @Test
    public void resetGoesBackToEachOnesOwnDefault() {
        for (boolean fresh : new boolean[]{true, false}) {
            decided(fresh);
            LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE.set(!fresh);
            LiquidGlassNavBarPatch.SOUTHSTAR21_STYLE.reset();
            assertEquals(fresh, lens());
        }
    }

    @Test
    public void readyMadeLooksFollowTheDefaultUnlessTheyNameAStyle() {
        for (boolean fresh : new boolean[]{true, false}) {
            decided(fresh);
            int own = fresh ? 1 : 0;
            for (String name : new String[]{"Clear", "Frosted", "Bold", "Minimal"}) {
                assertEquals(name, own, (int) GarageKind.GLASS.look(name).get(KEY));
            }
            assertEquals(1, (int) GarageKind.GLASS.look("southstar21").get(KEY));
            assertEquals(1, (int) GarageKind.GLASS.look("Neon").get(KEY));
            assertEquals(0, (int) GarageKind.GLASS.look("iOS").get(KEY));
            for (String name : GarageKind.GLASS.looks.keySet()) {
                assertEquals(name, GarageKind.GLASS.lookMatching(GarageKind.GLASS.look(name)));
            }
        }
        assertEquals("southstar21", GarageKind.GLASS.looks.keySet().iterator().next());
    }

    @Test
    public void codesSharedBeforeGiveTheSameBar() throws Exception {
        for (boolean fresh : new boolean[]{true, false}) {
            decided(fresh);
            Map<String, Integer> plain = BuildCode.decode("SS21-G1-0000-1K4W");
            assertEquals(0, (int) plain.get(KEY));
            GarageKind.GLASS.store(plain);
            assertFalse(lens());
            assertEquals("iOS", untouchedLook());
            settings.edit().clear().apply();
        }
    }
}
