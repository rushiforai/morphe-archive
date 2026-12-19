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
                    "#111111", "#212121", "#272727", "#2C2C2C",
                    "#333333", "#4A4A4A", "#666666", "#727272", "#757575"));

    @Test
    public void darkPresetCoversTheAppSurfaceTintsAndText() {
        Map<String, String> dark = MyDialogThemeRuntime.preset("Dark");
        for (String target : new String[] {"#F4F4F8", "#333333", "#757575", "#727272"}) {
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
        return Integer.parseInt(hex.substring(1, 3), 16)
                + Integer.parseInt(hex.substring(3, 5), 16)
                + Integer.parseInt(hex.substring(5, 7), 16);
    }

    private static boolean isDark(String hex) {
        return luminance(hex) < 260;
    }
}