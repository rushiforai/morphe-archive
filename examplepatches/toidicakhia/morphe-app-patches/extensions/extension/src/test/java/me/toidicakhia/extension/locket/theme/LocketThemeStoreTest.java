/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 */
package me.toidicakhia.extension.locket.theme;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.util.List;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocketThemeStoreTest {
    private static final String KEY_STATE = "custom_theme_studio_state_v1";

    @Test
    void defaultsAreOffAndDoNotRepresentLegacyPlatformPolicy() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketThemeStore.State initial = new LocketThemeStore(prefs).getState();
        assertFalse(initial.enabled);
        assertEquals(LocketThemePalette.stock(), initial.palette);
        assertTrue(initial.palettes.isEmpty());
        assertNull(initial.selectedPaletteId);
        assertNull(initial.getSelectedPalette());
        assertTrue(prefs.getAll().isEmpty());
    }

    @Test
    void everyNativeSettingAndSwitchSurvivesReopenWithoutLosingSavedValues() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketThemeStore store = new LocketThemeStore(prefs);
        LocketThemePalette palette = LocketThemePalette.solid(0xff010203, 0xff112233,
                        0xffddeeff, 0xff445566, 0xffabcdef)
                .withBackgroundFade(false).withSurfaceFade(false)
                .withAccentSurfaceAlpha(.40f).withAccentBorderAlpha(.60f)
                .withGradient(true, 0xff654321, 270);
        store.setEnabled(true);
        store.setPalette(palette);
        assertEquals(0, prefs.getInt("theme_type", 0));
        assertFalse(prefs.getBoolean("theme_use_colors", false));

        LocketThemeStore.State loaded = new LocketThemeStore(prefs).getState();
        assertTrue(loaded.enabled);
        assertEquals(palette, loaded.palette);
        store.setEnabled(false);
        LocketThemeStore.State off = new LocketThemeStore(prefs).getState();
        assertFalse(off.enabled);
        assertEquals(palette, off.palette, "OFF must not discard the selected editable palette");
        assertFalse(off.palette.isBackgroundFadeEnabled());
        assertEquals(270, off.palette.getGradientAngle());
    }

    @Test
    void namedAddRenameSelectAndDeleteKeepSnapshotsAndStableIds() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketThemeStore store = new LocketThemeStore(prefs);
        store.setPalette(LocketThemePalette.solid(0xff102030, 0xff203040, 0xffffffff,
                0xff8090a0, 0xfff0e0d0));
        store.savePalette(" Evening ");
        String firstId = store.getState().palettes.get(0).id;
        store.setPalette(LocketThemePalette.solid(0xff242424, 0xff363636, 0xffffffff,
                0xffff00ff, 0xff00ff00));
        store.savePalette("Second");
        assertEquals(2, store.getState().palettes.size());
        assertNotEquals(firstId, store.getState().palettes.get(1).id);
        assertNull(store.getState().selectedPaletteId,
                "Saving a snapshot must not silently change the editor's selected palette");

        store.renamePalette(firstId, " Night ");
        store.selectPalette(firstId);
        LocketThemeStore.State selected = store.getState();
        assertEquals("Night", selected.getSelectedPalette().name);
        assertEquals(firstId, selected.selectedPaletteId);
        assertEquals(0xff102030, selected.palette.getBackgroundColor());
        store.setPalette(selected.palette.withAccentColor(0xff111111));
        assertEquals(0xff8090a0, store.getState().getSelectedPalette().palette.getAccentColor(),
                "Saved palette is an immutable snapshot, not a live alias");

        store.deletePalette(firstId);
        LocketThemeStore.State deleted = new LocketThemeStore(prefs).getState();
        assertEquals(1, deleted.palettes.size());
        assertNull(deleted.selectedPaletteId);
        assertEquals(0xff111111, deleted.palette.getAccentColor(),
                "Deleting a selected snapshot cannot destroy current editor colors");
        assertThrows(UnsupportedOperationException.class, () -> deleted.palettes.clear());
        assertThrows(UnsupportedOperationException.class,
                () -> store.getState().palettes.add(null));
    }

    @Test
    void savedPaletteNamesAreBoundedTrimmedAndUnique() {
        LocketThemeStore store = new LocketThemeStore(new InMemorySharedPreferences());
        store.savePalette("Default");
        String original = store.getState().palettes.get(0).name;
        String id = store.getState().palettes.get(0).id;
        for (String invalid : new String[]{null, "", "  ", "bad\nname", "x".repeat(33)}) {
            assertThrows(IllegalArgumentException.class, () -> store.savePalette(invalid));
            assertThrows(IllegalArgumentException.class, () -> store.renamePalette(id, invalid));
        }
        assertThrows(IllegalArgumentException.class, () -> store.savePalette("default"));
        store.renamePalette(id, "default");
        assertEquals(original.toLowerCase(), store.getState().palettes.get(0).name);
        for (int i = 0; i < LocketThemeStore.MAX_SAVED_PALETTES - 1; i++) {
            store.savePalette("Palette " + i);
        }
        assertEquals(LocketThemeStore.MAX_SAVED_PALETTES, store.getState().palettes.size());
        assertThrows(IllegalStateException.class, () -> store.savePalette("Too many"));
        assertEquals(LocketThemeStore.MAX_SAVED_PALETTES, store.getState().palettes.size());
    }

    @Test
    void unicodeNamesUseTheSameComparisonOnSaveRenameAndReload() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketThemeStore store = new LocketThemeStore(prefs);
        store.savePalette("İ");
        store.savePalette("i\u0307"); // Distinct under equalsIgnoreCase, despite identical ROOT lowercase.
        store.savePalette("Σ");
        String firstId = store.getState().palettes.get(0).id;
        store.selectPalette(firstId);
        store.setEnabled(true);

        LocketThemeStore reloaded = new LocketThemeStore(prefs);
        assertTrue(reloaded.getState().enabled);
        assertEquals(3, reloaded.getState().palettes.size());
        assertEquals("İ", reloaded.getState().getSelectedPalette().name);
        assertThrows(IllegalArgumentException.class, () -> reloaded.savePalette("ς"));
        assertThrows(IllegalArgumentException.class, () -> reloaded.renamePalette(firstId, "σ"));
        reloaded.renamePalette(firstId, "i");
        assertEquals("i", new LocketThemeStore(prefs).getState().getSelectedPalette().name);
    }

    @Test
    void invalidSelectionDoesNotClearPaletteAndContextUsesApplicationPrefs() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        Context context = new DirectPrefsContext(prefs);
        LocketThemeStore store = new LocketThemeStore(context);
        assertNotNull(LocketPreferences.get());
        assertThrows(IllegalArgumentException.class, () -> store.selectPalette(null));
        assertThrows(IllegalArgumentException.class, () -> store.deletePalette("anything"));
        store.setPalette(LocketThemePalette.stock().withTextColor(0xffabcdef));
        assertEquals(0xffabcdef, store.getState().palette.getTextColor());
    }

    @Test
    void corruptOrUnsupportedDataFallsBackToSafeDisabledState() throws Exception {
        for (String invalid : new String[]{"not json", "null", "{}", "[]", "{not}",
                "{\"version\":2,\"enabled\":true}", "{\"version\":1}"}) {
            InMemorySharedPreferences prefs = new InMemorySharedPreferences();
            prefs.edit().putString(KEY_STATE, invalid).apply();
            LocketThemeStore.State state = new LocketThemeStore(prefs).getState();
            assertFalse(state.enabled, invalid);
            assertEquals(LocketThemePalette.stock(), state.palette, invalid);
            assertTrue(state.palettes.isEmpty(), invalid);
        }
        InMemorySharedPreferences prefs = savedPreferences();
        JSONObject state = new JSONObject(prefs.getString(KEY_STATE, null));
        state.getJSONObject("palette").put("accentSurfaceAlpha", "NaN");
        prefs.edit().putString(KEY_STATE, state.toString()).apply();
        assertEquals(LocketThemePalette.stock(), new LocketThemeStore(prefs).getState().palette);

        state.getJSONObject("palette").put("accentSurfaceAlpha", .40f);
        state.getJSONObject("palette").put("gradientAngle", 361);
        prefs.edit().putString(KEY_STATE, state.toString()).apply();
        assertEquals(LocketThemePalette.stock(), new LocketThemeStore(prefs).getState().palette);

        state.getJSONObject("palette").put("gradientAngle", 90);
        state.getJSONObject("palette").put("background", "#00171717");
        prefs.edit().putString(KEY_STATE, state.toString()).apply();
        assertFalse(new LocketThemeStore(prefs).getState().enabled);
        assertEquals(LocketThemePalette.stock(), new LocketThemeStore(prefs).getState().palette);

        state.getJSONObject("palette").put("background", "#ff171717");
        state.put("savedPalettes", new org.json.JSONArray().put(new JSONObject()
                .put("name", "bad\nname").put("id", "not-an-id")
                .put("palette", state.getJSONObject("palette"))));
        prefs.edit().putString(KEY_STATE, state.toString()).apply();
        assertTrue(new LocketThemeStore(prefs).getState().palettes.isEmpty());
    }

    @Test
    void staleSelectionIsIgnoredButUnrelatedPalettesRemainRoundTrippable() throws Exception {
        InMemorySharedPreferences prefs = savedPreferences();
        JSONObject state = new JSONObject(prefs.getString(KEY_STATE, null));
        String id = state.getJSONArray("savedPalettes").getJSONObject(0).getString("id");
        assertEquals(36, id.length());
        state.put("selectedPaletteId", "does-not-exist");
        prefs.edit().putString(KEY_STATE, state.toString()).apply();
        LocketThemeStore.State loaded = new LocketThemeStore(prefs).getState();
        assertNull(loaded.selectedPaletteId);
        assertEquals(1, loaded.palettes.size());
    }

    private static InMemorySharedPreferences savedPreferences() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketThemeStore store = new LocketThemeStore(prefs);
        store.savePalette("Saved");
        store.setEnabled(true);
        store.selectPalette(store.getState().palettes.get(0).id);
        return prefs;
    }

    private static final class DirectPrefsContext extends ContextWrapper {
        private final SharedPreferences prefs;
        DirectPrefsContext(SharedPreferences prefs) { super(null); this.prefs = prefs; }
        @Override public Context getApplicationContext() { return null; }
        @Override public SharedPreferences getSharedPreferences(String name, int mode) {
            return "morphe_extra".equals(name) ? prefs : null;
        }
    }
}
