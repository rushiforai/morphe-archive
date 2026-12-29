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
    @Test public void pageSizesStayIndependent() {
        var cfg = new ThemeStudioEngine.ThemeConfig();
        for (String d : "1234567890".split("")) {
            cfg.labelSizes.put(d, 80);
            cfg.labelSizes.put("123:" + d, 120);
            cfg.labelSizes.put("PAD:" + d, 160);
            for (int page = 0; page <= 3; ++page) {
                String target = ThemeStudioEngine.pageTarget(d, page, page == 3);
                assertEquals(page == 0 ? .8f : page == 3 ? 1.6f : 1.2f, cfg.labelScale(target), .001f);
                assertEquals(target, ThemeStudioEngine.pageTarget(target, page, page == 3));
            }
        }
    }

    @Test public void padDigitsHaveIndependentSizes() {
        var cfg = new ThemeStudioEngine.ThemeConfig();
        for (String d : "1234567890".split("")) {
            assertTrue(ThemeStudioEngine.isPadPreviewKey(d, 13));
            cfg.labelSizes.put(ThemeStudioEngine.numberPadLabel(d), 176);
            assertEquals(1.76f, cfg.labelScale("PAD:" + d), .001f);
            assertEquals(1f, cfg.labelScale(d), .001f);
            assertEquals(1f, cfg.labelScale("123:" + d), .001f);
        }
        assertFalse(ThemeStudioEngine.isPadPreviewKey("#", 13));
    }
    @Test public void numberPadOffsetsCombineWithoutChangingNumberRow() {
        ThemeStudioEngine.ThemeConfig config = new ThemeStudioEngine.ThemeConfig();
        String five = ThemeStudioEngine.numberPadLabel("5");
        String comma = ThemeStudioEngine.numberPadLabel(",");
        config.labelOffsetsX.put(ThemeStudioEngine.NUMBER_PAD_GROUP, 10);
        config.labelOffsetsY.put(ThemeStudioEngine.NUMBER_PAD_GROUP, -8);
        config.labelOffsetsX.put(five, -6);
        config.labelOffsetsY.put(comma, 21);
        config.labelOffsetsX.put("5", 3);
        config.labelSizes.put(five, 150);

        config = ThemeStudioEngine.configFromJson(ThemeStudioEngine.configToJson(config));
        assertEquals(4, config.effectiveLabelOffsetX(five));
        assertEquals(-8, config.effectiveLabelOffsetY(five));
        assertEquals(13, config.effectiveLabelOffsetY(comma));
        assertEquals(-8, config.effectiveLabelOffsetY(ThemeStudioEngine.numberPadLabel(".")));
        assertEquals(3, config.effectiveLabelOffsetX("5"));
        assertEquals(0, config.effectiveLabelOffsetY("5"));
        assertEquals(1.5f, config.labelScale(five), .001f);
        assertEquals(1f, config.labelScale("5"), .001f);
    }

    @Test public void keyOffsetsAreIndependentAndSurviveSaving() {
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.labelOffsetsY.put("En/Ru", -8);
        cfg.labelOffsetsY.put("5", 12);
        cfg.labelOffsetsY.put("123", 7);
        cfg.labelOffsetsX.put("En/Ru", 14);
        cfg.labelOffsetsX.put("123", -11);
        ThemeStudioEngine.ThemeConfig copy = cfg.copy();
        cfg.resetTypography();
        assertTrue(cfg.labelOffsetsY.isEmpty());
        assertTrue(cfg.labelOffsetsX.isEmpty());
        copy = ThemeStudioEngine.configFromJson(ThemeStudioEngine.configToJson(copy));
        assertEquals(-8, copy.labelOffsetY("En"));
        assertEquals(7, copy.labelOffsetY("?123"));
        assertEquals(12, copy.labelOffsetY("5"));
        assertEquals(0, copy.labelOffsetY("е"));
        assertEquals(14, copy.labelOffsetX("En"));
        assertEquals(-11, copy.labelOffsetX("?123"));
        assertEquals(0, copy.labelOffsetX("5"));
        assertEquals(0, ThemeStudioEngine.configFromJson("{\"labelOffsetsY\":{\"5\":12}}").labelOffsetX("5"));
        assertEquals(0, ThemeStudioEngine.configFromJson("{}").labelOffsetY("5"));
    }
    @org.junit.Test public void independentLabelSizes() {
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.labelSizes.put("En/Ru", 120);
        cfg.labelSizes.put("123", 80);
        cfg.labelSizes.put("1", 106);
        cfg.labelSizes.put("₽", 132);
        cfg.labelSizes.put("\\", 94);
        cfg.labelSizes.put("↵", 150);
        ThemeStudioEngine.ThemeConfig copy = cfg.copy();
        cfg.resetTypography();
        assertTrue(cfg.labelSizes.isEmpty());
        copy = ThemeStudioEngine.configFromJson(ThemeStudioEngine.configToJson(copy));
        assertEquals(1.2f, copy.labelScale("Ru / En"), .001f);
        assertEquals(.8f, copy.labelScale("?123"), .001f);
        assertEquals(1.06f, copy.labelScale("1"), .001f);
        assertEquals(1.32f, copy.labelScale("₽"), .001f);
        assertEquals(.94f, copy.labelScale("\\"), .001f);
        assertEquals(1.5f, copy.labelScale("Enter"), .001f);
        assertEquals(1f, copy.labelScale("е"), .001f);
    }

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
        assertFalse(restored.hideSecondary); // visibility belongs to SwiftKey, never saved as hidden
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
        assertEquals(-8684677, palette.getInt("light_secondary_characters"));
        assertEquals(-7303024, palette.getInt("dark_secondary_characters"));

        JSONObject baseKey = root.getJSONObject("primary_layout").getJSONObject("keyboard_keys").getJSONObject("base");
        assertTrue(baseKey.getBoolean("seamless"));
        assertEquals(2.0, baseKey.getJSONObject("padding").getJSONObject("unpressed").getDouble("left"), 0.01);
        assertEquals(1.5, baseKey.getJSONObject("padding").getJSONObject("pressed").getDouble("top"), 0.01);
        assertEquals("CENTER", baseKey.getJSONObject("top_text_style").getString("top_content_alignment"));
        assertEquals("Secondary Characters", baseKey.getJSONObject("top_text_style").getString("unpressed"));
        assertFalse(root.getJSONObject("text_styles").has("Studio Hidden Secondary"));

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
    public void flattenOnlyReferencedSurfaces() throws Exception {
        String json="{assets:{shared:{resolutions:{mdpi:{path:'key.9.png'}}}},primary_layout:{keyboard_keys:{base:{background:{unpressed:{asset:'shared'}}}}},icons:{enter:{asset:'shared'}}}";
        StudioStyle original=new StudioStyle(new JSONObject(json));
        assertTrue(original.hasTextures());
        assertTrue(original.supports("keyBgColor"));
        assertFalse(original.supports("toolbarBgColor"));
        ThemeStudioEngine.ThemeConfig cfg=new ThemeStudioEngine.ThemeConfig();
        cfg.enabled=true;
        cfg.keyBgColor=0xff123456;
        assertTrue(new StudioStyle(new JSONObject(ThemeStudioEngine.applyTweaks(json,cfg))).hasTextures());
        cfg.forceFlatColors=true;
        String flatJson = ThemeStudioEngine.applyTweaks(json, cfg);
        StudioStyle flat=new StudioStyle(new JSONObject(flatJson));
        assertFalse(flat.hasTextures());
        assertEquals(cfg.keyBgColor,flat.color(flat.background("base",false),false));
        String colorKey = flat.background("base", false).getString("color");
        assertTrue("Color ref must exist in root.palette to prevent SwiftKey Unknown theme color crash",
                new JSONObject(flatJson).getJSONObject("palette").has(colorKey));
        assertEquals(cfg.keyBgColor.intValue(),
                new JSONObject(flatJson).getJSONObject("palette").getInt(colorKey));
        assertTrue(flat.assets.getJSONObject("shared").has("resolutions"));
    }

    @Test
    public void inspectThemeDetectsPerSurfaceLocksDynamicColorAndFlattensSafely() throws Exception {
        String texturedDynamic = "{\n"
                + "  \"name\": \"Material Dynamic\",\n"
                + "  \"dynamic_color_theme\": true,\n"
                + "  \"palette\": {\"dark_primary_key_background\": -14000000},\n"
                + "  \"assets\": {\n"
                + "    \"D Key BG\": {\"fallback_color\": {\"color\": \"dark_primary_key_background\"}, \"resolutions\": {\"xhdpi\": {\"path\": \"default/xhdpi/key.9.png\"}}},\n"
                + "    \"D Func BG\": {\"fallback_color\": {\"color\": \"Fallback Transparency\"}, \"resolutions\": {\"xhdpi\": {\"path\": \"default/xhdpi/func.9.png\"}}},\n"
                + "    \"Enter Icon\": {\"fallback_color\": {\"color\": \"Fallback Transparency\"}, \"resolutions\": {\"xhdpi\": {\"path\": \"default/xhdpi/enter.png\"}}}\n"
                + "  }\n"
                + "}";

        ThemeStudioEngine.ThemeCapabilities caps = ThemeStudioEngine.inspectTheme(texturedDynamic);
        assertTrue(caps.styleLoaded);
        assertTrue(caps.hasNinePatchBackgrounds());
        assertEquals(2, caps.ninePatchAssetCount);
        assertEquals(1, caps.flattenableAssetCount);
        assertTrue(caps.isDynamicAdaptive);
        assertTrue(caps.hasPalette);
        assertFalse(caps.hasPrimaryLayout);
        assertTrue(caps.hasLimitations(false));
        assertTrue(caps.hasLimitations(true));

        // Light/dark "Adaptive" theme with dynamic_color_theme=false must NOT be misclassified as Material You,
        // and must pinpoint only the actual image surfaces (keys/pressed/toolbar), not background.
        String lightDarkAdaptive = "{\n"
                + "  \"name\": \"Fluent Adaptive\",\n"
                + "  \"light_dark_theme\": true,\n"
                + "  \"dynamic_color_theme\": false,\n"
                + "  \"palette\": {\"background_color\": -1, \"dark_background_color\": -16777216, \"main_text\": -16777216},\n"
                + "  \"text_styles\": {\"Base\": {\"color\": {\"color\": \"main_text\"}}},\n"
                + "  \"assets\": {\n"
                + "    \"KeyImg\": {\"resolutions\": {\"xhdpi\": {\"path\": \"key.9.png\"}}},\n"
                + "    \"PressImg\": {\"resolutions\": {\"xhdpi\": {\"path\": \"press.9.png\"}}},\n"
                + "    \"TbImg\": {\"resolutions\": {\"xhdpi\": {\"path\": \"tb.9.png\"}}}\n"
                + "  },\n"
                + "  \"toolbar\": {\"background\": {\"asset\": \"TbImg\"}},\n"
                + "  \"primary_layout\": {\n"
                + "    \"background\": {\"color\": \"background_color\"},\n"
                + "    \"keyboard_keys\": {\n"
                + "      \"base\": {\"background\": {\"unpressed\": {\"asset\": \"KeyImg\"}, \"pressed\": {\"asset\": \"PressImg\"}}, \"text_style\": {\"unpressed\": \"Base\"}},\n"
                + "      \"function\": {\"background\": {\"unpressed\": {\"asset\": \"KeyImg\"}}}\n"
                + "    }\n"
                + "  }\n"
                + "}";
        ThemeStudioEngine.ThemeCapabilities ldCaps = ThemeStudioEngine.inspectTheme(lightDarkAdaptive);
        assertTrue(ldCaps.styleLoaded);
        assertFalse(ldCaps.isDynamicAdaptive);
        assertFalse(ldCaps.bgImage);
        assertFalse(ldCaps.bgLocked());
        assertTrue(ldCaps.keyBgImage);
        assertTrue(ldCaps.funcKeyBgImage);
        assertTrue(ldCaps.pressedImage);
        assertTrue(ldCaps.toolbarImage);
        assertTrue(ldCaps.hasLimitations(false));
        assertFalse(ldCaps.hasLimitations(true));

        // Theme where ONLY background is a gradient and keys are vector: keys must NOT be flagged as locked.
        String gradientBgOnly = "{\n"
                + "  \"name\": \"AI type classic\",\n"
                + "  \"palette\": {\"background_color\": -16777216, \"key_bg\": -14000000},\n"
                + "  \"assets\": {\n"
                + "    \"GradBg\": {\"layers\": [{\"asset\": {\"shape\": \"RECTANGLE\", \"gradient\": {\"colors\": []}}}]},\n"
                + "    \"VecKey\": {\"layers\": [{\"asset\": {\"shape\": \"RECTANGLE\", \"solid\": {\"color\": \"key_bg\"}}}]}\n"
                + "  },\n"
                + "  \"primary_layout\": {\n"
                + "    \"background\": {\"asset\": \"GradBg\"},\n"
                + "    \"keyboard_keys\": {\n"
                + "      \"base\": {\"background\": {\"unpressed\": {\"asset\": \"VecKey\"}, \"pressed\": {\"asset\": \"VecKey\"}}, \"seamless\": false}\n"
                + "    }\n"
                + "  }\n"
                + "}";
        ThemeStudioEngine.ThemeCapabilities gradCaps = ThemeStudioEngine.inspectTheme(gradientBgOnly);
        assertTrue(gradCaps.styleLoaded);
        assertTrue(gradCaps.bgGradient);
        assertFalse(gradCaps.bgImage);
        assertFalse(gradCaps.keyBgLocked());
        assertFalse(gradCaps.pressedLocked());
        assertFalse(gradCaps.hasImageSurfaceLocks());
        assertTrue(gradCaps.hasGradientSurfaceLocks());
        assertTrue(gradCaps.hasPrimaryLayout);
        assertTrue(gradCaps.hasLimitations(false));
        assertFalse(gradCaps.hasLimitations(true));

        // Theme where ONLY pressed state is an image (like Black Stone): keyBgImage must stay false.
        String pressedOnlyImg = "{\n"
                + "  \"name\": \"Black Stone\",\n"
                + "  \"palette\": {\"background_color\": -16777216, \"key_bg\": -14000000},\n"
                + "  \"assets\": {\n"
                + "    \"VecKey\": {\"layers\": [{\"asset\": {\"shape\": \"RECTANGLE\", \"solid\": {\"color\": \"key_bg\"}}}]},\n"
                + "    \"PressImg\": {\"resolutions\": {\"xhdpi\": {\"path\": \"press.9.png\"}}}\n"
                + "  },\n"
                + "  \"primary_layout\": {\n"
                + "    \"background\": {\"color\": \"background_color\"},\n"
                + "    \"keyboard_keys\": {\n"
                + "      \"base\": {\"background\": {\"unpressed\": {\"asset\": \"VecKey\"}, \"pressed\": {\"asset\": \"PressImg\"}}}\n"
                + "    }\n"
                + "  }\n"
                + "}";
        ThemeStudioEngine.ThemeCapabilities pressCaps = ThemeStudioEngine.inspectTheme(pressedOnlyImg);
        assertFalse(pressCaps.bgLocked());
        assertFalse(pressCaps.keyBgImage);
        assertFalse(pressCaps.keyBgLocked());
        assertTrue(pressCaps.pressedImage);
        assertTrue(pressCaps.hasLimitations(false));
        assertFalse(pressCaps.hasLimitations(true));

        ThemeStudioEngine.ThemeCapabilities flatCaps = ThemeStudioEngine.inspectTheme(SAMPLE_STYLE);
        assertTrue(flatCaps.styleLoaded);
        assertFalse(flatCaps.hasImageSurfaceLocks());
        assertFalse(flatCaps.hasGradientSurfaceLocks());
        assertEquals(0, flatCaps.ninePatchAssetCount);
        assertFalse(flatCaps.isDynamicAdaptive);
        assertTrue(flatCaps.hasPrimaryLayout);
        assertFalse(flatCaps.hasLimitations(false));

        ThemeStudioEngine.ThemeCapabilities emptyCaps = ThemeStudioEngine.inspectTheme("");
        assertFalse(emptyCaps.styleLoaded);
        assertFalse(emptyCaps.hasPrimaryLayout);
        assertTrue(emptyCaps.hasLimitations(false));

        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.forceFlatColors = true;
        String roundTrip = ThemeStudioEngine.configToJson(cfg);
        assertTrue(ThemeStudioEngine.configFromJson(roundTrip).forceFlatColors);

        String out = ThemeStudioEngine.applyTweaks(texturedDynamic, cfg);
        JSONObject assets = new JSONObject(out).getJSONObject("assets");
        JSONObject flatKey = assets.getJSONObject("D Key BG");
        assertFalse(flatKey.has("resolutions"));
        JSONObject shape = flatKey.getJSONArray("layers").getJSONObject(0).getJSONObject("asset");
        assertEquals("RECTANGLE", shape.getString("shape"));
        assertEquals("dark_primary_key_background", shape.getJSONObject("solid").getString("color"));
        assertEquals(1, assets.getJSONObject("D Func BG").getJSONObject("resolutions").length());
        assertEquals(1, assets.getJSONObject("Enter Icon").getJSONObject("resolutions").length());
    }

    @Test
    public void globalAndThemeProfilesComposeForLivePreview() {
        ThemeStudioEngine.ThemeConfig global = new ThemeStudioEngine.ThemeConfig();
        global.enabled = true;
        global.paddingOverride = true;
        global.padH = 4f;
        global.padV = 5f;
        global.secondaryOffsetY = -12;
        global.labelOffsetsY.put("5", 10);

        ThemeStudioEngine.ThemeConfig theme = new ThemeStudioEngine.ThemeConfig();
        theme.enabled = true;
        theme.paddingOverride = true;
        theme.padH = 2f;
        theme.padV = 6f;
        theme.labelOffsetsY.put("5", 20);

        ThemeStudioEngine.ThemeConfig off = new ThemeStudioEngine.ThemeConfig();
        ThemeStudioEngine.ThemeConfig base = ThemeStudioEngine.ThemeConfig.composeConfig(global, off);
        assertTrue(base.enabled);
        assertEquals(4f, base.padH, 0.01f);
        assertEquals(-12, base.secondaryOffsetY);

        ThemeStudioEngine.ThemeConfig merged = ThemeStudioEngine.ThemeConfig.composeConfig(global, theme);
        assertTrue(merged.enabled);
        assertEquals(2f, merged.padH, 0.01f);
        assertEquals(6f, merged.padV, 0.01f);
        assertEquals(-12, merged.secondaryOffsetY);
        assertEquals(20, merged.effectiveLabelOffsetY("5"));
    }

    @Test
    public void studioStylePaddingAndSeamlessFallBackToBase() throws Exception {
        StudioStyle style = new StudioStyle(new JSONObject(SAMPLE_STYLE));
        JSONObject shiftPad = style.padding("shift");
        assertEquals(7, shiftPad.getInt("top"));
        assertEquals(4, shiftPad.getInt("bottom"));
        assertEquals(6, shiftPad.getInt("left"));
        assertEquals(6, shiftPad.getInt("right"));
        JSONObject spacePad = style.padding("spacebar");
        assertEquals(8, spacePad.getInt("top"));
        assertFalse(style.isSeamless("backspace"));

        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.seamless = ThemeStudioEngine.ON;
        StudioStyle seamlessStyle = new StudioStyle(new JSONObject(ThemeStudioEngine.applyTweaks(SAMPLE_STYLE, cfg)));
        assertTrue(seamlessStyle.isSeamless("base"));
        assertTrue(seamlessStyle.isSeamless("shift"));
    }

    @Test
    public void keyGapRoundTripClampComposeAndReset() {
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.keyGapH = 3.5f;
        cfg.keyGapV = -2.0f;
        assertTrue(cfg.hasAnyEffect());
        assertFalse(cfg.hasStyleJsonOverrides());

        ThemeStudioEngine.ThemeConfig restored = ThemeStudioEngine.configFromJson(ThemeStudioEngine.configToJson(cfg));
        assertEquals(3.5f, restored.keyGapH, 0.01f);
        assertEquals(-2.0f, restored.keyGapV, 0.01f);

        cfg.keyGapH = 99f;
        cfg.keyGapV = -99f;
        ThemeStudioEngine.ThemeConfig clamped = ThemeStudioEngine.configFromJson(ThemeStudioEngine.configToJson(cfg));
        assertEquals(12.0f, clamped.keyGapH, 0.01f);
        assertEquals(-4.0f, clamped.keyGapV, 0.01f);

        ThemeStudioEngine.ThemeConfig global = new ThemeStudioEngine.ThemeConfig();
        global.enabled = true;
        global.keyGapH = 2.0f;
        global.keyGapV = 1.5f;
        ThemeStudioEngine.ThemeConfig theme = new ThemeStudioEngine.ThemeConfig();
        theme.enabled = true;
        theme.keyGapH = 5.0f;
        ThemeStudioEngine.ThemeConfig merged = ThemeStudioEngine.ThemeConfig.composeConfig(global, theme);
        assertEquals(5.0f, merged.keyGapH, 0.01f);
        assertEquals(1.5f, merged.keyGapV, 0.01f);

        merged.resetSpacing();
        assertEquals(0.0f, merged.keyGapH, 0.01f);
        assertEquals(0.0f, merged.keyGapV, 0.01f);
    }
}
