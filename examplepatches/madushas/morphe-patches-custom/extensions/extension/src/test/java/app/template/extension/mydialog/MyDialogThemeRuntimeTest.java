package app.template.extension.mydialog;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Pins the runtime theme machinery: presets are same-length value swaps over the
 * Hermes string table, apply() is count-checked and non-destructive, and a
 * failure returns null so the stock loader runs untouched.
 */
public class MyDialogThemeRuntimeTest {

    private static byte[] bytes(String... values) {
        StringBuilder sb = new StringBuilder();
        for (String v : values) sb.append('\'').append(v).append('\'');
        return sb.toString().getBytes(StandardCharsets.US_ASCII);
    }

    @Test
    public void lightPresetIsTheIdentity() {
        assertTrue(MyDialogThemeRuntime.preset("Light").isEmpty());
        assertTrue(MyDialogThemeRuntime.preset("default").isEmpty());
    }

    @Test
    public void everyPresetSwapIsSameLength() {
        for (String name : MyDialogThemeRuntime.presetNames()) {
            for (Map.Entry<String, String> entry : MyDialogThemeRuntime.preset(name).entrySet()) {
                assertEquals(name + ": " + entry.getKey(),
                        entry.getKey().length(), entry.getValue().length());
            }
        }
    }

    private static final java.util.Set<String> TEXT_TOKENS =
            new java.util.HashSet<>(java.util.Arrays.asList(
                    "#000", "#000000", "#111111", "#212121", "#272727", "#2C2C2C", "#333",
                    "#333333", "#4A4A4A", "#555555", "#5F5F5F", "#666666",
                    "#727272", "#757575", "#797979"));

    @Test
    public void darkPresetCoversTheAppSurfaceTintsAndText() {
        Map<String, String> dark = MyDialogThemeRuntime.preset("Dark");
        for (String target : new String[] {"#EFF3FF", "#FFFFFF", "#F4F4F8", "#333333", "#727272"}) {
            assertTrue("dark preset must cover " + target, dark.containsKey(target));
        }
        for (Map.Entry<String, String> entry : dark.entrySet()) {
            if (TEXT_TOKENS.contains(entry.getKey())) {
                // text becomes light on the dark surfaces
                assertTrue("text value must be light: " + entry.getValue(), !isDark(entry.getValue()));
            } else {
                assertTrue("surface value must be dark: " + entry.getValue(), isDark(entry.getValue()));
            }
        }
    }

    @Test
    public void applySwapsEveryListedTargetAndLeavesTheRest() {
        byte[] data = bytes("#F4F4F8", "#333333", "#880167");
        int changed = MyDialogThemeRuntime.apply(data, MyDialogThemeRuntime.preset("Dark"));
        assertEquals(2, changed);
        String out = new String(data, StandardCharsets.US_ASCII);
        assertTrue(out.contains(MyDialogThemeRuntime.preset("Dark").get("#F4F4F8")));
        assertTrue(out.contains(MyDialogThemeRuntime.preset("Dark").get("#333333")));
        assertTrue("the brand purple survives", out.contains("#880167"));
    }

    @Test
    public void applyReportsOnlyTheTargetsPresent() {
        byte[] data = bytes("#333333");
        int changed = MyDialogThemeRuntime.apply(data, MyDialogThemeRuntime.preset("Dark"));
        assertEquals(1, changed);
    }

    @Test
    public void applyLeavesDataUntouchedWhenThePresetIsEmpty() {
        byte[] data = bytes("#F4F4F8", "#333333");
        byte[] copy = data.clone();
        assertEquals(0, MyDialogThemeRuntime.apply(data, MyDialogThemeRuntime.preset("Light")));
        assertArrayEquals(copy, data);
    }

    @Test
    public void amoledPresetIsDarkerThanDark() {
        String darkBg = MyDialogThemeRuntime.preset("Dark").get("#F4F4F8");
        String amoledBg = MyDialogThemeRuntime.preset("AMOLED").get("#F4F4F8");
        assertNotNull(darkBg);
        assertNotNull(amoledBg);
        assertTrue("amoled is pure-black-ish", isDark(amoledBg)
                && luminance(amoledBg) <= luminance(darkBg));
    }

    @Test
    public void cacheKeyIsStableAndDistinguishesPresets() {
        String a = MyDialogThemeRuntime.cacheKey("index.android.bundle", "Dark");
        assertEquals(a, MyDialogThemeRuntime.cacheKey("index.android.bundle", "Dark"));
        assertFalse(a.equals(MyDialogThemeRuntime.cacheKey("index.android.bundle", "AMOLED")));
        assertFalse(a.equals(MyDialogThemeRuntime.cacheKey("other.bundle", "Dark")));
        assertNull(MyDialogThemeRuntime.cacheKey("index.android.bundle", "Light"));
    }

    private static int luminance(String hex) {
        String h = hex.substring(1);
        if (h.length() == 3) {
            h = "" + h.charAt(0) + h.charAt(0) + h.charAt(1) + h.charAt(1) + h.charAt(2) + h.charAt(2);
        }
        return Integer.parseInt(h.substring(0, 2), 16)
                + Integer.parseInt(h.substring(2, 4), 16)
                + Integer.parseInt(h.substring(4, 6), 16);
    }

    private static boolean isDark(String hex) {
        return luminance(hex) < 260;
    }
    @Test
    public void themePresetIsARegisteredRuntimeSetting() {
        app.template.extension.shared.settings.Setting<?> theme = null;
        for (app.template.extension.shared.settings.Setting<?> definition
                : MyDialogSettingsActivity.definitions()) {
            if (MyDialogSettings.THEME.equals(definition.key())) theme = definition;
        }
        assertNotNull("mydialog_theme must be registered for persistence", theme);
        assertEquals(String.class, theme.type());
        assertEquals("Light", theme.defaultValue());
        final Map<String, Object> saved = new java.util.LinkedHashMap<>();
        app.template.extension.shared.settings.SettingsStore store =
                new app.template.extension.shared.settings.SettingsStore() {
                    @Override
                    public Map<String, Object> snapshot() {
                        return new java.util.LinkedHashMap<>(saved);
                    }

                    @Override
                    public void replaceAll(Map<String, Object> values) {
                        saved.clear();
                        saved.putAll(values);
                    }
                };
        app.template.extension.shared.settings.RuntimeSettings runtime =
                new app.template.extension.shared.settings.RuntimeSettings(
                        store, MyDialogSettingsActivity.definitions());
        runtime.apply(java.util.Collections.emptyMap());
        runtime.apply(java.util.Collections.singletonMap(MyDialogSettings.THEME, "Dark"));
        assertEquals("Dark", runtime.get(new app.template.extension.shared.settings.Setting<>(
                MyDialogSettings.THEME, String.class, "Light", "Light", true)).effective());
        assertEquals("Dark", saved.get(MyDialogSettings.THEME));
    }

    @Test
    public void shortHexTokensDoNotMatchLongerColours() {
        byte[] data = bytes("#fff", "#ffffff", "#fff0f0", "#000", "#000000", "#000f0f");
        int changed = MyDialogThemeRuntime.apply(data, MyDialogThemeRuntime.preset("Dark"));
        assertEquals(3, changed);
        String out = new String(data, StandardCharsets.US_ASCII);
        assertTrue(out.contains(MyDialogThemeRuntime.preset("Dark").get("#fff")));
        assertTrue(out.contains(MyDialogThemeRuntime.preset("Dark").get("#000")));
        assertTrue(out.contains("#ffffff"));
        assertTrue(out.contains("#fff0f0"));
        assertTrue(out.contains("#000f0f"));
    }

    private static byte[] syntheticHermes(byte[][] entries, byte[] storage) {
        int n = entries.length;
        int smallTable = 128;
        int pos = smallTable + n * 4;
        pos = (pos + 3) & ~3;
        int storageOffset = (pos + 3) & ~3;
        byte[] data = new byte[storageOffset + storage.length];
        byte[] magic = { (byte) 0xC6, 0x1F, (byte) 0xBC, 0x03, (byte) 0xC1, 0x03, 0x19, 0x1F };
        System.arraycopy(magic, 0, data, 0, 8);
        put32(data, 8, 96); // Hermes version 96
        put32(data, 32, data.length);
        put32(data, 52, n); // stringCount
        put32(data, 60, storage.length); // stringStorageSize
        for (int i = 0; i < n; i++) {
            int word = (entries[i][0] << 1) | ((int) entries[i][1] << 24);
            put32(data, smallTable + i * 4, word);
        }
        System.arraycopy(storage, 0, data, storageOffset, storage.length);
        return data;
    }

    private static void put32(byte[] data, int off, int v) {
        data[off] = (byte) v;
        data[off + 1] = (byte) (v >>> 8);
        data[off + 2] = (byte) (v >>> 16);
        data[off + 3] = (byte) (v >>> 24);
    }

    @Test
    public void hermesStringTableRewritePreservesNeighbouringSharedSuffix() {
        // Two string-table entries share their final/initial byte (F). The
        // Dark map keeps that byte equal so the token changes and the neighbour
        // ("Failed...") is untouched instead of being corrupted by a raw replace.
        byte[] storage = "#EFF3FFailed".getBytes(StandardCharsets.US_ASCII);
        byte[] data = syntheticHermes(new byte[][] { { 0, 7 }, { 6, 6 } }, storage);
        int changed = MyDialogThemeRuntime.apply(data, MyDialogThemeRuntime.preset("Dark"));
        assertTrue("changed at least the token", changed >= 1);
        String out = new String(data, 136, storage.length, StandardCharsets.US_ASCII);
        assertTrue("token rewritten: " + out, out.startsWith("#12121F"));
        assertTrue("neighbour preserved: " + out, out.endsWith("Failed"));
    }

}