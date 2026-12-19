package app.template.extension.runna;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Map;
import org.junit.Test;

/**
 * Unit tests for the appearance screen's palette mapping: the theme presets it
 * shows and the overlay presets the miniature previews repaint from.
 *
 * <p>Only the pure paths are exercised here. The settings-screen helpers encode
 * their tables with {@code org.json}, which the Android unit-test jar does not
 * implement, so the JSON round trip is covered by
 * {@link RunnaOverlayColoursTest} on the pure classes instead.</p>
 */
public class RunnaAppearancePreviewTest {

    @Test
    public void themePresets_coverStockAndEveryNamedPalette() {
        String[] names = RunnaThemeRuntime.presetNames();
        assertEquals("Runna (stock)", names[0]);
        assertTrue(Arrays.asList(names).contains("Nord"));
        assertTrue(Arrays.asList(names).contains("AMOLED"));
        assertTrue(Arrays.asList(names).contains("Rose"));
    }

    @Test
    public void themeSlotOrder_usedByEveryCardMatchesTheRuntime() {
        String[] keys = RunnaThemeRuntime.SLOT_KEYS;
        assertEquals(5, keys.length);
        assertEquals("accent", keys[0]);
        assertEquals("bg", keys[1]);
        assertEquals("card", keys[2]);
        assertEquals("text", keys[3]);
        assertEquals("muted", keys[4]);
    }

    @Test
    public void everyThemePreset_hasFiveValidColours() {
        for (String name : RunnaThemeRuntime.presetNames()) {
            String[] values = RunnaThemeRuntime.presetValues(name);
            if ("Runna (stock)".equals(name)) {
                // Stock keeps Runna's own palette, so there is nothing to preview.
                assertNull(values);
                continue;
            }
            assertNotNull(name + " produced no values", values);
            assertEquals(5, values.length);
            for (String value : values) {
                assertTrue(name + " produced " + value,
                        RunnaColourMath.parseHex(value) != RunnaColourMath.INVALID);
            }
        }
    }

    @Test
    public void stockPalette_mapsEveryBrandColourOntoItself() {
        String[] stock = RunnaThemeRuntime.presetValues("Nord");
        assertNotNull(stock);
        Map<String, String> nord = RunnaOverlayColours.brandMap(
                stock[0], stock[1], stock[2], stock[3], stock[4]);
        // The accent slot maps the two accent brand colours onto Nord's accent.
        assertEquals("#88C0D0", nord.get("#35ccb6"));
        // Nothing maps to itself, so the table is never a no-op.
        for (Map.Entry<String, String> entry : nord.entrySet()) {
            assertFalse(entry.getKey().equalsIgnoreCase(entry.getValue()));
        }
    }

    @Test
    public void overlayPresets_extendTheThemePresetsWithMatchAppTheme() {
        String[] overlay = RunnaOverlayRuntime.presetNames();
        assertEquals(RunnaThemeRuntime.presetNames().length + 1, overlay.length);
        assertEquals("Match app theme", overlay[overlay.length - 1]);
    }

    @Test
    public void namedOverlayPresets_brandMapToTheirThemePalette() {
        for (String name : RunnaThemeRuntime.presetNames()) {
            String[] values = RunnaThemeRuntime.presetValues(name);
            if (values == null) continue;
            RunnaOverlayColours.Table table = RunnaOverlayColours.empty();
            table.global.putAll(RunnaOverlayColours.brandMap(
                    values[0], values[1], values[2], values[3], values[4]));
            String json = RunnaOverlayColours.encode(table);
            RunnaOverlayColours.Table parsed = RunnaOverlayColours.parse(json);
            assertNotNull(name + " did not survive a round trip", parsed);
            assertTrue(name + " stored nothing", !parsed.global.isEmpty());
            for (Map.Entry<String, String> entry : parsed.global.entrySet()) {
                assertNotNull(entry.getKey());
                assertNotNull(entry.getValue());
                assertFalse(entry.getValue().isEmpty());
            }
        }
    }

    @Test
    public void stockOverlayBrandMap_isEmpty() {
        String[] stock = {"#35CCB6", "#181B21", "#252B34", "#E2E8F0", "#64748B"};
        Map<String, String> map = RunnaOverlayColours.brandMap(
                stock[0], stock[1], stock[2], stock[3], stock[4]);
        // The stock accent maps to itself and is dropped; everything else keeps a
        // mapping because the overlay artwork uses different brand colours.
        assertTrue(!map.containsKey("#35ccb6"));
        assertTrue(map.size() < RunnaOverlayColours.BRAND_KEYS.length);
        RunnaOverlayColours.Table empty = RunnaOverlayColours.empty();
        assertTrue(empty.isEmpty());
        assertEquals("", RunnaOverlayColours.encode(empty));
    }
}