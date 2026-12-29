package app.voidhack.extension.applemusic.library;

import org.junit.Test;

import java.util.List;

import static app.voidhack.extension.applemusic.library.SmartPlaylistCoverPalette.*;
import static org.junit.Assert.*;

public class SmartPlaylistCoverPaletteTest {
    @Test public void expressionUsesFourthRecipeColorWithoutHash() {
        assertEquals("2e1065", expressionAccent(PRESETS.get(4).colors));
        assertEquals("990006", expressionAccent(DEFAULT_COLORS));
        assertEquals("00abef", expressionAccent(List.of("#000000", "#000000", "#000000", "#00aBeF")));
        assertThrows(IllegalArgumentException.class,
                () -> expressionAccent(List.of("#000000", "#000000", "#000000", "#aa00zz")));
    }

    @Test public void vividPhotoIgnoresNeutralBordersAndTransparency() {
        int[] photo = {0xffffffff, 0xff010101, 0xff0080e0, 0xff0282e2, 0xfffffeff, 0x00ff3300};
        assertEquals("0181e1", extractAccentFromPixels(photo, 3, 2));
        assertNull(extractAccentFromPixels(new int[4], 2, 2));
        assertNull(extractAccentFromPixels(photo, 4, 2));
    }

    @Test public void collageChoosesAColorFromOneTile() {
        int[] tiles = {0xffcc8877, 0xff0088ff, 0xff739973, 0xff111111};
        assertEquals("0088ff", extractAccentFromPixels(tiles, 2, 2));
    }

    @Test public void monochromeUsesAverageAndIgnoresIsolatedNoise() {
        int[] photo = new int[400];
        java.util.Arrays.fill(photo, 0xff888888);
        photo[0] = 0xff0088ff;
        assertEquals("878888", extractAccentFromPixels(photo, 20, 20));
        assertEquals("7f7f7f", extractAccentFromPixels(new int[]{0xff000000, 0xffffffff}, 1, 2));
    }

    @Test public void expressionOrderAndTextContrast() {
        assertArrayEquals(new int[]{9, 1, 2, 3, 4, 5, 6, 7, 8}, EXPRESSION_ORDER);
        for (int id : EXPRESSION_ORDER) {
            assertTrue(isValidExpression(id));
            assertEquals(List.of(1, 3, 5, 7).contains(id), usesDarkText(id));
        }
        assertFalse(isValidExpression(0));
        assertFalse(isValidExpression(10));
    }

    @Test public void presetsAreCompleteAndOpaque() {
        List<String> ids = List.of("apple", "ocean", "emerald", "sunset", "violet", "gold", "rose", "mono");
        assertEquals(ids.size(), PRESETS.size());
        for (int i = 0; i < ids.size(); i++) {
            Preset preset = PRESETS.get(i);
            assertEquals(ids.get(i), preset.id);
            assertTrue(preset.labelKey.endsWith(preset.id));
            assertEquals(4, preset.colors.size());
            for (int color : parseArgb(preset.colors)) assertEquals(255, color >>> 24);
        }
        assertEquals(List.of("#F5F5F5", "#FF33BF", "#FA233B", "#990006"), PRESETS.get(0).colors);
    }

    @Test public void acceptsOnlySixDigitRgb() {
        assertEquals("#01ABEF", normalizeHex("#01aBeF"));
        assertEquals(0xff01abef, parseArgb("#01aBeF"));
        assertFalse(isValidHexColor(null));
        for (String bad : List.of("", "123456", "#123", "#12345678", "#zz0000", "#123456\n", "#+12345")) {
            assertFalse(isValidHexColor(bad));
            assertThrows(IllegalArgumentException.class, () -> parseArgb(bad));
        }
        assertThrows(IllegalArgumentException.class, () -> parseArgb(List.of("#FFFFFF")));
    }

    @Test public void incompleteMetadataUsesAppleDefaults() {
        assertEquals(DEFAULT_COLORS, fromArtworkColors(null, new int[3]));
        assertEquals(DEFAULT_COLORS, fromArtworkColors(0, null));
        assertEquals(DEFAULT_COLORS, fromArtworkColors(0, new int[2]));
    }

    @Test public void sortsAllHuesByValueAndPreservesTies() {
        assertEquals(List.of("#9D9DF2", "#40FF40", "#B30000", "#404000"),
                fromArtworkColors(0x808000, new int[]{0xff0000ff, 0x00ff00, 0xcc0000, 0xffffff}));
    }

    @Test public void chromaticThresholdsIncludeMidtoneExceptionAndDarkCutoff() {
        List<String> grey = List.of("#EDEDED", "#BABABA", "#3B3B3B", "#121212");
        assertEquals(grey, fromArtworkColors(0, new int[]{0xffffff, 0xdccccc, 0x0f0000}));
        assertEquals(grey, fromArtworkColors(0x646161, new int[]{0, 0, 0}));
        assertNotEquals(grey, fromArtworkColors(0x646060, new int[]{0, 0, 0}));
        assertNotEquals(grey, fromArtworkColors(0x100000, new int[]{0, 0, 0}));
    }

    @Test public void roundsHueBeforeApplyingTheCurve() {
        assertEquals(List.of("#F29D9F", "#FF4043", "#B30003", "#400001"),
                fromArtworkColors(0xff0004, new int[]{0xff0004, 0xff0004, 0xff0004}));
    }
}
