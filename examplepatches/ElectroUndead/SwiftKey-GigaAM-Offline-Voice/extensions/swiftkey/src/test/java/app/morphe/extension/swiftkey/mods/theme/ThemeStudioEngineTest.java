package app.morphe.extension.swiftkey.mods.theme;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ThemeStudioEngineTest {

    private static final String SAMPLE_STYLE = "{\n"
            + "  \"name\": \"Duo Light\",\n"
            + "  \"palette\": {\n"
            + "    \"background_color\": -394759,\n"
            + "    \"dark_background_color\": -16777216,\n"
            + "    \"light_primary_key_background\": -1,\n"
            + "    \"dark_primary_key_background\": -14606047,\n"
            + "    \"light_secondary_key_background\": -394759,\n"
            + "    \"dark_secondary_key_background\": -16777216,\n"
            + "    \"light_primary_keypress\": -1842205,\n"
            + "    \"dark_primary_keypress\": -15592942,\n"
            + "    \"main_text\": -16777216,\n"
            + "    \"dark_main_text\": -1,\n"
            + "    \"light_secondary_characters\": -8684677,\n"
            + "    \"dark_secondary_characters\": -7303024,\n"
            + "    \"accent_color\": -15766529,\n"
            + "    \"dark_accent_color\": -7090181\n"
            + "  },\n"
            + "  \"text_styles\": {\n"
            + "    \"Base Key Text\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"main_text\"}},\n"
            + "    \"Secondary Characters\": {\"bold\": false, \"italic\": false, \"light\": false, \"color\": {\"color\": \"light_secondary_characters\"}}\n"
            + "  },\n"
            + "  \"primary_layout\": {\n"
            + "    \"keyboard_keys\": {\n"
            + "      \"base\": {\n"
            + "        \"padding\": {\"unpressed\": {\"top\": 7, \"bottom\": 4, \"left\": 6, \"right\": 6}, \"pressed\": {\"top\": 7, \"bottom\": 4, \"left\": 6, \"right\": 6}},\n"
            + "        \"seamless\": false,\n"
            + "        \"top_text_style\": {\"unpressed\": \"Secondary Characters\", \"pressed\": \"Secondary Characters\", \"top_content_alignment\": \"RIGHT\"}\n"
            + "      },\n"
            + "      \"spacebar\": {\n"
            + "        \"padding\": {\"unpressed\": {\"top\": 8, \"bottom\": 8, \"left\": 8, \"right\": 8}, \"pressed\": {\"top\": 8, \"bottom\": 8, \"left\": 8, \"right\": 8}},\n"
            + "        \"should_brand\": true\n"
            + "      }\n"
            + "    }\n"
            + "  }\n"
            + "}";

    @Test
    public void configRoundtripPreservesAllFields() {
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.fontScalePercent = 122;
        cfg.mainOffsetX = -8;
        cfg.mainOffsetY = 6;
        cfg.bold = ThemeStudioEngine.ON;
        cfg.italic = ThemeStudioEngine.OFF;
        cfg.light = ThemeStudioEngine.DEFAULT_MODE;
        cfg.paddingOverride = true;
        cfg.padH = 2.5f;
        cfg.padV = 3.5f;
        cfg.seamless = ThemeStudioEngine.ON;
        cfg.backgroundColor = 0xFF000000;
        cfg.keyBgColor = 0xFF1A1A1A;
        cfg.accentColor = 0xFF00BFA5;
        cfg.hideSecondary = true;
        cfg.secondaryFontScalePercent = 135;
        cfg.secondaryAlign = "CENTER";
        cfg.secondaryOffsetX = 12;
        cfg.secondaryOffsetY = -5;
        cfg.secondaryOpacityPercent = 40;
        cfg.showSpacebarBrand = ThemeStudioEngine.OFF;

        String json = ThemeStudioEngine.configToJson(cfg);
        ThemeStudioEngine.ThemeConfig restored = ThemeStudioEngine.configFromJson(json);

        assertTrue(restored.enabled);
        assertEquals(122, restored.fontScalePercent);
        assertEquals(-8, restored.mainOffsetX);
        assertEquals(6, restored.mainOffsetY);
        assertEquals(ThemeStudioEngine.ON, restored.bold);
        assertEquals(ThemeStudioEngine.OFF, restored.italic);
        assertEquals(ThemeStudioEngine.DEFAULT_MODE, restored.light);
        assertTrue(restored.paddingOverride);
        assertEquals(2.5f, restored.padH, 0.001f);
        assertEquals(3.5f, restored.padV, 0.001f);
        assertEquals(ThemeStudioEngine.ON, restored.seamless);
        assertEquals(Integer.valueOf(0xFF000000), restored.backgroundColor);
        assertEquals(Integer.valueOf(0xFF1A1A1A), restored.keyBgColor);
        assertEquals(Integer.valueOf(0xFF00BFA5), restored.accentColor);
        assertTrue(restored.hideSecondary);
        assertEquals(135, restored.secondaryFontScalePercent);
        assertEquals("CENTER", restored.secondaryAlign);
        assertEquals(12, restored.secondaryOffsetX);
        assertEquals(-5, restored.secondaryOffsetY);
        assertEquals(40, restored.secondaryOpacityPercent);
        assertEquals(ThemeStudioEngine.OFF, restored.showSpacebarBrand);
    }

    @Test
    public void applyTweaksModifiesFontSpacingColorsAndHints() throws Exception {
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.bold = ThemeStudioEngine.ON;
        cfg.italic = ThemeStudioEngine.ON;
        cfg.paddingOverride = true;
        cfg.padH = 2.0f;
        cfg.padV = 1.5f;
        cfg.seamless = ThemeStudioEngine.ON;
        cfg.backgroundColor = 0xFF000000;
        cfg.accentColor = 0xFFE91E63;
        cfg.hideSecondary = true;
        cfg.secondaryFontScalePercent = 135;
        cfg.secondaryAlign = "CENTER";
        cfg.showSpacebarBrand = ThemeStudioEngine.OFF;

        String out = ThemeStudioEngine.applyTweaks(SAMPLE_STYLE, cfg);
        JSONObject root = new JSONObject(out);

        JSONObject baseText = root.getJSONObject("text_styles").getJSONObject("Base Key Text");
        assertTrue(baseText.getBoolean("bold"));
        assertTrue(baseText.getBoolean("italic"));

        JSONObject palette = root.getJSONObject("palette");
        assertEquals(0xFF000000, palette.getInt("background_color"));
        assertEquals(0xFF000000, palette.getInt("dark_background_color"));
        assertEquals(0xFFE91E63, palette.getInt("accent_color"));
        assertEquals(0, palette.getInt("light_secondary_characters"));
        assertEquals(0, palette.getInt("dark_secondary_characters"));

        JSONObject baseKey = root.getJSONObject("primary_layout").getJSONObject("keyboard_keys").getJSONObject("base");
        assertTrue(baseKey.getBoolean("seamless"));
        assertEquals(2.0, baseKey.getJSONObject("padding").getJSONObject("unpressed").getDouble("left"), 0.01);
        assertEquals(1.5, baseKey.getJSONObject("padding").getJSONObject("pressed").getDouble("top"), 0.01);
        assertEquals("CENTER", baseKey.getJSONObject("top_text_style").getString("top_content_alignment"));
        assertEquals("Studio Hidden Secondary", baseKey.getJSONObject("top_text_style").getString("unpressed"));

        JSONObject space = root.getJSONObject("primary_layout").getJSONObject("keyboard_keys").getJSONObject("spacebar");
        assertFalse(space.getBoolean("should_brand"));
    }

    @Test
    public void disabledConfigReturnsOriginalJson() {
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = false;
        cfg.bold = ThemeStudioEngine.ON;
        String out = ThemeStudioEngine.applyTweaks(SAMPLE_STYLE, cfg);
        assertEquals(SAMPLE_STYLE, out);
    }

    @Test
    public void hexParsingAndValidation() {
        assertEquals(Integer.valueOf(0xFFFF6D00), ThemeStudioEngine.parseHexColor("#FF6D00"));
        assertEquals(Integer.valueOf(0x80FF6D00), ThemeStudioEngine.parseHexColor("#80ff6d00"));
        assertNull(ThemeStudioEngine.parseHexColor("#12345"));
        assertNull(ThemeStudioEngine.parseHexColor("not-a-color"));

        assertEquals("#FF6D00", ThemeStudioEngine.formatHex(0xFFFF6D00));
        assertEquals("#80FF6D00", ThemeStudioEngine.formatHex(0x80FF6D00));

        assertTrue(ThemeStudioEngine.isValidStyleJson(SAMPLE_STYLE));
        assertFalse(ThemeStudioEngine.isValidStyleJson("{\"hello\":\"world\"}"));
        assertFalse(ThemeStudioEngine.isValidStyleJson("not json"));
        assertEquals("Duo Light", ThemeStudioEngine.extractThemeName(SAMPLE_STYLE, "Fallback"));
        assertNotNull(ThemeStudioEngine.extractThemeName("{}", "Fallback"));
    }

    @Test
    public void mergeStyleJsonPreservesRequiredSectionsForPartialTheme() throws Exception {
        String completeBase = "{\n"
                + "  \"name\": \"Base Theme\",\n"
                + "  \"assets\": {\"Key BG\": {\"shape\": \"RECTANGLE\"}},\n"
                + "  \"icons\": {\"backspace\": \"icon\"},\n"
                + "  \"palette\": {\"background_color\": -1, \"main_text\": -16777216},\n"
                + "  \"primary_layout\": {\"background\": {\"color\": \"background_color\"}, \"keyboard_keys\": {\"base\": {\"seamless\": false}}}\n"
                + "}";
        String partialOverlay = "{\n"
                + "  \"name\": \"Navy Amber\",\n"
                + "  \"palette\": {\"background_color\": -16051413}\n"
                + "}";

        assertTrue(ThemeStudioEngine.isCompleteStyleJson(completeBase));
        assertFalse(ThemeStudioEngine.isCompleteStyleJson(partialOverlay));

        String merged = ThemeStudioEngine.mergeStyleJson(completeBase, partialOverlay);
        JSONObject root = new JSONObject(merged);
        assertEquals("Navy Amber", root.getString("name"));
        assertTrue(root.has("assets"));
        assertTrue(root.has("icons"));
        assertTrue(root.getJSONObject("primary_layout").has("background"));
        assertEquals(-16051413, root.getJSONObject("palette").getInt("background_color"));
        assertEquals(-16777216, root.getJSONObject("palette").getInt("main_text"));
    }

    @Test
    public void inspectThemeDetectsNinePatchAndAdaptiveAndFlattensSafely() throws Exception {
        String textured = "{\n"
                + "  \"name\": \"Fluent Adaptive\",\n"
                + "  \"palette\": {\"dark_primary_key_background\": -14000000},\n"
                + "  \"assets\": {\n"
                + "    \"D Key BG\": {\"fallback_color\": {\"color\": \"dark_primary_key_background\"}, \"resolutions\": {\"xhdpi\": {\"path\": \"default/xhdpi/key.9.png\"}}},\n"
                + "    \"D Func BG\": {\"fallback_color\": {\"color\": \"Fallback Transparency\"}, \"resolutions\": {\"xhdpi\": {\"path\": \"default/xhdpi/func.9.png\"}}},\n"
                + "    \"Enter Icon\": {\"fallback_color\": {\"color\": \"Fallback Transparency\"}, \"resolutions\": {\"xhdpi\": {\"path\": \"default/xhdpi/enter.png\"}}}\n"
                + "  }\n"
                + "}";

        ThemeStudioEngine.ThemeCapabilities caps = ThemeStudioEngine.inspectTheme(textured);
        assertTrue(caps.hasNinePatchBackgrounds());
        assertEquals(2, caps.ninePatchAssetCount);
        assertEquals(1, caps.flattenableAssetCount);
        assertTrue(caps.isDynamicAdaptive);
        assertTrue(caps.hasPalette);

        ThemeStudioEngine.ThemeCapabilities flatCaps = ThemeStudioEngine.inspectTheme(SAMPLE_STYLE);
        assertFalse(flatCaps.hasNinePatchBackgrounds());
        assertEquals(0, flatCaps.ninePatchAssetCount);
        assertFalse(flatCaps.isDynamicAdaptive);

        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.forceFlatColors = true;
        String roundTrip = ThemeStudioEngine.configToJson(cfg);
        assertTrue(ThemeStudioEngine.configFromJson(roundTrip).forceFlatColors);

        String out = ThemeStudioEngine.applyTweaks(textured, cfg);
        JSONObject assets = new JSONObject(out).getJSONObject("assets");
        JSONObject flatKey = assets.getJSONObject("D Key BG");
        assertFalse(flatKey.has("resolutions"));
        JSONObject shape = flatKey.getJSONArray("layers").getJSONObject(0).getJSONObject("asset");
        assertEquals("RECTANGLE", shape.getString("shape"));
        assertEquals("dark_primary_key_background", shape.getJSONObject("solid").getString("color"));
        assertEquals(1, assets.getJSONObject("D Func BG").getJSONObject("resolutions").length());
        assertEquals(1, assets.getJSONObject("Enter Icon").getJSONObject("resolutions").length());
    }
}
