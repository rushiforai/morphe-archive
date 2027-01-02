package dev.jason.gboardpatches.extension.keyboard;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardLiveThemesSettingsFeatureTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(app);
        if (prefs != null) prefs.edit().clear().commit();
    }

    @Test public void defaultsOffAndPersistsPresetsMixAndMatchAndReset() {
        GboardLiveThemesSettingsFeature feature = new GboardLiveThemesSettingsFeature(app);
        assertTrue(feature.isAvailable(app));
        assertEquals("Live Themes & Effects", feature.getEntryTitle());
        assertTrue(feature.showRootEntryToggle());
        assertEquals(Boolean.FALSE, feature.isEntryActive(app));
        assertNull(feature.getEntryBadge(app));
        assertEquals(60, GboardLiveThemesSettingsFeature.PRESETS.length);

        GboardPatchesSettingsTestHost host = new GboardPatchesSettingsTestHost(app);
        GboardPatchesSettingsContract.Screen initial = feature.buildScreen(host);
        assertEquals(4, initial.getSections().size());
        assertEquals(1, initial.getSections().get(0).getItems().size());
        assertTrue(initial.getSections().get(0).getItems().get(0) instanceof GboardPatchesSettingsContract.CustomViewRow);
        assertEquals(3, initial.getSections().get(1).getItems().size());
        assertEquals(7, initial.getSections().get(2).getItems().size());
        assertEquals(6, initial.getSections().get(3).getItems().size());
        assertTrue(initial.getSections().get(1).getItems().get(1).isEnabled());
        assertTrue(initial.getSections().get(1).getItems().get(2).isEnabled());

        // Master toggle ON
        ((GboardPatchesSettingsContract.ToggleRow) initial.getSections().get(1).getItems().get(0)).getToggleAction().accept(true);
        assertTrue(GboardRamblerKeyboardPrefs.readLiveThemesEnabled(app));
        assertEquals("Koi", feature.getEntryBadge(app));

        // Apply Neko Tactile preset
        GboardRamblerKeyboardPrefs.applyLiveThemePresetValues(app,
                "neko_tactile", "none", "matte_3d_dark", 94, "paw_print", false, "neko_cat", "vermilion", "thock", "crisp", true);
        assertEquals("Neko", feature.getEntryBadge(app));
        assertEquals("neko_cat", GboardRamblerKeyboardPrefs.readLiveThemeBuddy(app));

        // Apply Stretch Cat preset
        GboardRamblerKeyboardPrefs.applyLiveThemePresetValues(app,
                "stretch_cat", "none", "matte_3d_light", 96, "paw_fall", false, "stretch_cat", "rose", "bubble_pop", "plip", true);
        assertEquals("Stretch Cat", feature.getEntryBadge(app));
        assertEquals("stretch_cat", GboardRamblerKeyboardPrefs.readLiveThemeBuddy(app));
        assertEquals("paw_fall", GboardRamblerKeyboardPrefs.readLiveThemeTapEffect(app));
        assertEquals("rose", GboardRamblerKeyboardPrefs.readLiveThemeAccent(app));
        assertEquals("bubble_pop", GboardRamblerKeyboardPrefs.readLiveThemeSoundPack(app));

        // Apply Sage Cat & AMOLED Chroma presets
        GboardRamblerKeyboardPrefs.applyLiveThemePresetValues(app,
                "sage_cat", "sage_pastel", "pastel_pill", 98, "paw_stamp", false, "stretch_cat", "sage", "bubble_pop", "plip", true);
        assertEquals("Sage Cat", feature.getEntryBadge(app));
        assertEquals("pastel_pill", GboardRamblerKeyboardPrefs.readLiveThemeSurface(app));
        GboardRamblerKeyboardPrefs.applyLiveThemePresetValues(app,
                "amoled_chroma", "amoled_chroma", "amoled_rim", 96, "neon_lightning", true, "none", "cyan", "creamy_linear", "crisp", true);
        assertEquals("Chroma", feature.getEntryBadge(app));
        assertEquals("amoled_rim", GboardRamblerKeyboardPrefs.readLiveThemeSurface(app));

        // Individual edit transitions preset to custom
        GboardRamblerKeyboardPrefs.writeLiveThemeScene(app, "monsoon");
        assertEquals("custom", GboardRamblerKeyboardPrefs.readLiveThemePreset(app));
        assertEquals("Custom", feature.getEntryBadge(app));

        // Surprise me action stays harmonious (win98 pairs with retro_bevel)
        GboardPatchesSettingsContract.Screen enabledScreen = feature.buildScreen(host);
        ((GboardPatchesSettingsContract.ActionRow) enabledScreen.getSections().get(1).getItems().get(2)).getAction().run();
        assertTrue(GboardRamblerKeyboardPrefs.readLiveThemesEnabled(app));
        assertEquals("custom", GboardRamblerKeyboardPrefs.readLiveThemePreset(app));
        String sScene = GboardRamblerKeyboardPrefs.readLiveThemeScene(app);
        String sSurface = GboardRamblerKeyboardPrefs.readLiveThemeSurface(app);
        boolean lightSurf = "glass_light".equals(sSurface) || "matte_3d_light".equals(sSurface) || "retro_bevel".equals(sSurface) || "pastel_pill".equals(sSurface);
        if ("win98".equals(sScene)) {
            assertEquals("retro_bevel", sSurface);
        } else {
            assertEquals("Harmony mismatch scene=" + sScene + " surface=" + sSurface,
                    GboardLiveThemesSettingsFeature.isLightScene(sScene), lightSurf);
        }

        // Borderless surface and Match Keyboard Theme accent persist cleanly
        GboardRamblerKeyboardPrefs.writeLiveThemeSurface(app, "borderless");
        assertEquals("borderless", GboardRamblerKeyboardPrefs.readLiveThemeSurface(app));
        GboardRamblerKeyboardPrefs.writeLiveThemeAccent(app, "theme");
        assertEquals("theme", GboardRamblerKeyboardPrefs.readLiveThemeAccent(app));

        // Reset action restores default OFF state
        ((GboardPatchesSettingsContract.ActionRow) enabledScreen.getSections().get(3).getItems().get(5)).getAction().run();
        assertFalse(GboardRamblerKeyboardPrefs.readLiveThemesEnabled(app));
        assertEquals("koi_glass", GboardRamblerKeyboardPrefs.readLiveThemePreset(app));
        assertNull(feature.getEntryBadge(app));
    }
}
