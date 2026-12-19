package app.template.extension.runna;

import static org.junit.Assert.assertEquals;

import app.template.extension.shared.settings.MorpheTheme;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;

/**
 * The native Morphe settings surface has to wear the same colours the user
 * picked for the app itself.
 */
public class RunnaThemePaletteTest {

    private static Map<String, String> table(String... pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return map;
    }

    @Test
    public void stockTableKeepsRunnasOwnPalette() {
        MorpheTheme theme = RunnaThemePalette.morpheTheme(Collections.<String, String>emptyMap());
        assertEquals(0xFF181B21, theme.background);
        assertEquals(0xFF252B34, theme.surface);
        assertEquals(0xFF35CCB6, theme.accent);
        assertEquals(0xFF181B21, theme.onAccent);
        assertEquals(0xFFE2E8F0, theme.textPrimary);
        assertEquals(0xFF64748B, theme.textSecondary);
    }

    @Test
    public void customTableDrivesTheSettingsSurface() {
        MorpheTheme theme = RunnaThemePalette.morpheTheme(table(
                "accent", "#FF5C8A", "bg", "#1E1A21", "card", "#2C2630",
                "text", "#F3E9EE", "muted", "#9A8794"));
        assertEquals(0xFF1E1A21, theme.background);
        assertEquals(0xFF2C2630, theme.surface);
        assertEquals(0xFFFF5C8A, theme.accent);
        assertEquals(0xFFF3E9EE, theme.textPrimary);
        assertEquals(0xFF9A8794, theme.textSecondary);
    }

    @Test
    public void unsetSlotsKeepTheirStockColour() {
        MorpheTheme theme = RunnaThemePalette.morpheTheme(table("bg", "#101010"));
        assertEquals(0xFF101010, theme.background);
        assertEquals(0xFF252B34, theme.surface);
        assertEquals(0xFF35CCB6, theme.accent);
        assertEquals(0xFFE2E8F0, theme.textPrimary);
        assertEquals(0xFF64748B, theme.textSecondary);
    }

    @Test
    public void invalidColoursAreIgnored() {
        MorpheTheme theme = RunnaThemePalette.morpheTheme(table("bg", "not-a-colour"));
        assertEquals(0xFF181B21, theme.background);
    }

    @Test
    public void onAccentKeepsContrastOnBrightAccents() {
        // A bright accent needs dark text on top of it.
        MorpheTheme bright = RunnaThemePalette.morpheTheme(table("accent", "#88C0D0"));
        assertEquals(0xFF10131A, bright.onAccent);

        // A dark accent needs light text on top of it.
        MorpheTheme dark = RunnaThemePalette.morpheTheme(table("accent", "#001122"));
        assertEquals(0xFFFFFFFF, dark.onAccent);
    }
}
