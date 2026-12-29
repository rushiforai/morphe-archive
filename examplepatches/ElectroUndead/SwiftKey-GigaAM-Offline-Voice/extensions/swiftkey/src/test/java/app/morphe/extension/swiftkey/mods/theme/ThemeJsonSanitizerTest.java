package app.morphe.extension.swiftkey.mods.theme;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ThemeJsonSanitizerTest {

    @Test
    public void repairsBomCommentsAndTrailingCommas() {
        String broken = "\uFEFF{\n"
                + "  // Tufi theme header\n"
                + "  \"name\": \"Darkness, /* keep */ // keep\",\n"
                + "  /* block comment */\n"
                + "  \"palette\": {\n"
                + "    \"bg\": -16777216,\n"
                + "  },\n"
                + "  \"items\": [1, 2, ],\n"
                + "}\n";

        ThemeJsonSanitizer.SanitizeResult res = ThemeJsonSanitizer.sanitizeJson(broken);
        assertTrue("Expected sanitized JSON to parse: " + res.errorMessage, res.isOk());
        assertEquals("Darkness, /* keep */ // keep", res.parsed.optString("name"));
        assertEquals(3, res.fixes.size());
        assertTrue(res.fixes.get(0).contains("BOM"));
        assertTrue(res.fixes.get(1).contains("комментарии"));
        assertTrue(res.fixes.get(2).contains("лишние запятые"));
    }

    @Test
    public void reconcilesCaseMismatchedAssetsAndWarnsOnMissing() throws Exception {
        String style = "{\n"
                + "  \"assets\": {\n"
                + "    \"k1\": {\"resolutions\": {\"hdpi\": {\"path\": \"key_bg.9.png\"}}},\n"
                + "    \"k2\": {\"resolutions\": {\"hdpi\": {\"path\": \"missing_key.9.png\"}}}\n"
                + "  }\n"
                + "}";
        ThemeJsonSanitizer.SanitizeResult san = ThemeJsonSanitizer.sanitizeJson(style);
        assertTrue(san.isOk());

        Map<String, byte[]> zipAssets = new LinkedHashMap<>();
        zipAssets.put("Key_Bg.9.PNG", new byte[]{1, 2, 3});

        ThemeJsonSanitizer.AssetReconcileResult rec = ThemeJsonSanitizer.reconcileAssets(san.parsed, zipAssets);
        assertTrue(rec.assets.containsKey("key_bg.9.png"));
        assertEquals(1, rec.fixes.size());
        assertEquals(1, rec.warnings.size());
        assertTrue(rec.warnings.get(0).contains("missing_key.9.png"));
    }

    @Test
    public void reportsLineAndErrorOnUnrecoverableJson() {
        String broken = "{\n  \"name\": \"Broken\"\n  \"palette\": {}\n}";
        ThemeJsonSanitizer.SanitizeResult res = ThemeJsonSanitizer.sanitizeJson(broken);
        assertFalse(res.isOk());
        assertNotNull(res.errorMessage);
        String log = ThemeJsonSanitizer.formatErrorLog(res.fixes, res.errorMessage);
        assertTrue(log.contains("Не удалось разобрать JSON"));
    }
}
