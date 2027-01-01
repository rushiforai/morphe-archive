package me.toidicakhia.extension.locket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.Test;

class LocketUiDensityTest {
    @Test
    void compactScalesAndRoundsTheCurrentSystemDensity() {
        assertEquals(136, LocketUiDensity.resolveOverrideDpi(LocketUiDensity.COMPACT, 160));
        assertEquals(334, LocketUiDensity.resolveOverrideDpi(LocketUiDensity.COMPACT, 393));
        assertEquals(0, LocketUiDensity.resolveOverrideDpi(LocketUiDensity.COMPACT, 0));
    }

    @Test
    void appliesCustomEndpointsAndIgnoresInvalidOverrides() {
        assertEquals(120, LocketUiDensity.resolveOverrideDpi(120, 480));
        assertEquals(640, LocketUiDensity.resolveOverrideDpi(640, 480));
        for (int invalid : new int[] {Integer.MIN_VALUE, 0, 119, 641, Integer.MAX_VALUE}) {
            assertEquals(0, LocketUiDensity.resolveOverrideDpi(invalid, 480));
        }
    }

    @Test
    void customDpiRemainsExplicitWhenItMatchesTheDisplayDensity() {
        assertEquals(480, LocketUiDensity.resolveOverrideDpi(480, 480));
        assertEquals(480, LocketUiDensity.resolveOverrideDpi(480, 420));
    }

    @Test
    void readsSavedChoicesAndFallsBackToSystemAfterResetOrInvalidStorage() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        ReflectField cache = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        Object previous = cache.get(null);
        cache.set(null, prefs);
        try {
            assertEquals(LocketUiDensity.SYSTEM, LocketUiDensity.savedChoice());

            LocketSettings.UI_DENSITY.set(prefs, LocketUiDensity.COMPACT);
            assertEquals(LocketUiDensity.COMPACT, LocketUiDensity.savedChoice());

            LocketSettings.UI_DENSITY.set(prefs, 360);
            assertEquals(360, LocketUiDensity.savedChoice());

            LocketSettings.UI_DENSITY.set(prefs, 641);
            assertEquals(LocketUiDensity.SYSTEM, LocketUiDensity.savedChoice());

            prefs.edit().putString(LocketSettings.UI_DENSITY.key(), "360").apply();
            assertEquals(LocketUiDensity.SYSTEM, LocketUiDensity.savedChoice());

            prefs.edit().remove(LocketSettings.UI_DENSITY.key()).apply();
            assertEquals(LocketUiDensity.SYSTEM, LocketUiDensity.savedChoice());
        } finally {
            cache.set(null, previous);
        }
    }

    @Test
    void normalizesInvalidChoicesWhenTheyArePersisted() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();

        LocketSettings.UI_DENSITY.set(prefs, 641);

        assertEquals(LocketUiDensity.SYSTEM, LocketSettings.UI_DENSITY.get(prefs));
        assertEquals(LocketUiDensity.SYSTEM, prefs.getInt(LocketSettings.UI_DENSITY.key(), 99));
    }

    @Test
    void pauseUsesSystemDensityAndKeepsTheSavedChoice() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        ReflectField cache = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        Object previous = cache.get(null);
        cache.set(null, prefs);
        try {
            LocketSettings.UI_DENSITY.set(prefs, LocketUiDensity.COMPACT);
            assertEquals(LocketUiDensity.COMPACT, LocketUiDensity.activeChoice());

            LocketSettings.PAUSED.set(prefs, true);
            assertEquals(LocketUiDensity.SYSTEM, LocketUiDensity.activeChoice());
            assertEquals(LocketUiDensity.COMPACT, LocketUiDensity.savedChoice());

            LocketSettings.PAUSED.set(prefs, false);
            assertEquals(LocketUiDensity.COMPACT, LocketUiDensity.activeChoice());
        } finally {
            cache.set(null, previous);
        }
    }
}
