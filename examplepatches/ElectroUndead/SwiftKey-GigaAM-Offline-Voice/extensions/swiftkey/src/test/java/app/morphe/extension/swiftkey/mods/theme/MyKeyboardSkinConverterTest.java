package app.morphe.extension.swiftkey.mods.theme;

import org.json.JSONObject;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MyKeyboardSkinConverterTest {

    private static final String SAMPLE_SKIN_XML =
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                    + "<skin name=\"Coal Black\" version=\"1.0\">\n"
                    + "  <spec-version>1000</spec-version>\n"
                    + "  <background><image>back.webp</image></background>\n"
                    + "  <key-background>\n"
                    + "    <normal>normal.9.png</normal>\n"
                    + "    <pressed>normal_pressed.9.png</pressed>\n"
                    + "    <popup>normal_pop.png</popup>\n"
                    + "  </key-background>\n"
                    + "  <number-key-background>\n"
                    + "    <normal>normal.9.png</normal>\n"
                    + "    <pressed>normal_pressed.9.png</pressed>\n"
                    + "  </number-key-background>\n"
                    + "  <mod-key-background>\n"
                    + "    <normal>mod.9.png</normal>\n"
                    + "    <pressed>mod_pressed.9.png</pressed>\n"
                    + "  </mod-key-background>\n"
                    + "  <mod-key-background-optional>\n"
                    + "    <shift><normal>mod.9.png</normal><pressed>shift_bg_pressed.9.png</pressed></shift>\n"
                    + "    <space><normal>space_bg.9.png</normal><pressed>space_bg_pressed.9.png</pressed></space>\n"
                    + "  </mod-key-background-optional>\n"
                    + "  <colors>\n"
                    + "    <label>#BDBBBB</label>\n"
                    + "    <label-pressed>#ffffff</label-pressed>\n"
                    + "    <mod-label>#BDBBBB</mod-label>\n"
                    + "    <mod-label-pressed>#ffffff</mod-label-pressed>\n"
                    + "    <superior-label>#999999</superior-label>\n"
                    + "    <newsbar-label>#BDBBBB</newsbar-label>\n"
                    + "    <select-popup><label>#ffffff</label><bg>#646464</bg><bg-pressed>#424242</bg-pressed></select-popup>\n"
                    + "  </colors>\n"
                    + "  <config><key-spacing>ON</key-spacing></config>\n"
                    + "</skin>";

    @Test
    public void convertsSkinXmlToValidMergeableSwiftKeyStyle() throws Exception {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("drawable/back.webp", new byte[]{1, 2, 3, 4});
        entries.put("drawable/normal.9.png", minimalPng());
        entries.put("drawable/normal_pressed.9.png", minimalPng());
        entries.put("drawable/normal_pop.png", minimalPng());
        entries.put("drawable/mod.9.png", minimalPng());
        entries.put("drawable/mod_pressed.9.png", minimalPng());
        entries.put("drawable/shift_bg_pressed.9.png", minimalPng());
        entries.put("drawable/space_bg.9.png", minimalPng());
        entries.put("drawable/space_bg_pressed.9.png", minimalPng());

        MyKeyboardSkinConverter.ConversionResult res = MyKeyboardSkinConverter.convert(
                SAMPLE_SKIN_XML, entries, MyKeyboardSkinConverter.ImageProcessor.PASSTHROUGH);
        assertNotNull(res);
        assertEquals("Coal Black", res.themeName);
        assertTrue(ThemeStudioEngine.isValidStyleJson(res.styleJson));
        assertFalse("Overlay should omit icons so it merges with stock SwiftKey icons",
                ThemeStudioEngine.isCompleteStyleJson(res.styleJson));

        JSONObject root = new JSONObject(res.styleJson);
        assertEquals("DARK", root.getString("shade"));
        assertEquals(0xFFBDBBBB, root.getJSONObject("palette").getInt("mk_label"));
        JSONObject sliderTextStyle = root.getJSONObject("primary_layout")
                .getJSONObject("popups")
                .getJSONObject("slider")
                .getJSONObject("text_style");
        assertEquals("mk_popup_label", sliderTextStyle.getString("unpressed"));
        assertEquals("mk_popup_label_pressed", sliderTextStyle.getString("pressed"));
        assertTrue(res.assets.containsKey("mk/back.png"));
        assertTrue(res.assets.containsKey("mk/normal.9.png"));
        assertTrue(res.assets.containsKey("mk/space_bg.9.png"));

        // Verify merging over a stock light_dark_theme replaces atomic refs cleanly
        String stockBase = "{\"name\":\"Stock\",\"icons\":{\"backspace\":{\"asset\":\"ic_bs\"}},"
                + "\"palette\":{\"bg\":-1},\"assets\":{},"
                + "\"primary_layout\":{\"background\":{\"dark_color\":\"FF000000\",\"light_color\":\"FFFFFFFF\"},"
                + "\"keyboard_keys\":{\"base\":{\"background\":{\"unpressed\":{\"dark_asset\":\"old_d\",\"light_asset\":\"old_l\"}}}}}}";
        String merged = ThemeStudioEngine.mergeStyleJson(stockBase, res.styleJson);
        JSONObject mergedObj = new JSONObject(merged);
        assertTrue(mergedObj.has("icons"));
        JSONObject mergedBg = mergedObj.getJSONObject("primary_layout").getJSONObject("background");
        assertTrue(mergedBg.has("asset"));
        assertFalse(mergedBg.has("dark_color"));
        assertFalse(mergedBg.has("light_color"));

        JSONObject mergedKeyUnpressed = mergedObj.getJSONObject("primary_layout")
                .getJSONObject("keyboard_keys")
                .getJSONObject("base")
                .getJSONObject("background")
                .getJSONObject("unpressed");
        assertEquals("mk_layer_key_n", mergedKeyUnpressed.getString("asset"));
        assertFalse(mergedKeyUnpressed.has("dark_asset"));
    }

    @Test
    public void injectsValidNpTcChunkIntoPng() {
        byte[] basePng = minimalPng();
        assertFalse(NinePatchCompiler.hasNpTcChunk(basePng));
        byte[] npTc = NinePatchCompiler.buildNpTcChunk(
                new int[]{14, 58}, new int[]{20, 68}, 6, 6, 5, 9);
        assertEquals(84, npTc.length);

        byte[] compiled = NinePatchCompiler.injectNpTcChunk(basePng, npTc);
        assertTrue(NinePatchCompiler.isPng(compiled));
        assertTrue(NinePatchCompiler.hasNpTcChunk(compiled));
        assertEquals(basePng.length + 12 + npTc.length, compiled.length);
    }

    private static byte[] minimalPng() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // PNG signature
        out.write(new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}, 0, 8);
        // 13-byte IHDR chunk
        ByteBuffer ihdr = ByteBuffer.allocate(4 + 4 + 13 + 4).order(ByteOrder.BIG_ENDIAN);
        ihdr.putInt(13);
        ihdr.put(new byte[]{'I', 'H', 'D', 'R'});
        ihdr.putInt(10); // width
        ihdr.putInt(10); // height
        ihdr.put((byte) 8); // bit depth
        ihdr.put((byte) 6); // RGBA
        ihdr.put((byte) 0);
        ihdr.put((byte) 0);
        ihdr.put((byte) 0);
        ihdr.putInt(0); // dummy crc for test
        out.write(ihdr.array(), 0, ihdr.array().length);
        // 0-byte IEND chunk
        ByteBuffer iend = ByteBuffer.allocate(12).order(ByteOrder.BIG_ENDIAN);
        iend.putInt(0);
        iend.put(new byte[]{'I', 'E', 'N', 'D'});
        iend.putInt(0xAE426082);
        out.write(iend.array(), 0, iend.array().length);
        return out.toByteArray();
    }

    @Test public void concatenatedDocumentsUseFirstSkin() {
        String xml = SAMPLE_SKIN_XML + SAMPLE_SKIN_XML.replace("Coal Black", "Second");
        assertEquals("Coal Black", MyKeyboardSkinConverter.convert(xml, null, null).themeName);
    }
}
