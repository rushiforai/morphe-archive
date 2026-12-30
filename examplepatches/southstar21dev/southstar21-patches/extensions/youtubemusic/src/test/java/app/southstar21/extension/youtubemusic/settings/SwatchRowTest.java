package app.southstar21.extension.youtubemusic.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SwatchRowTest {
    /** The row on a phone 411 dp wide, and a name's width with 5.7 dp a letter at the full size. */
    private static final float ROOM = 354f, BESIDE = 3f, SWATCH = 46f;

    private static float[] widths(String... names) {
        float[] widths = new float[names.length];
        for (int i = 0; i < names.length; i++) widths[i] = SwatchRow.widest(names[i].split(" "), t -> t.length() * 5.7f);
        return widths;
    }

    private static void fits(float[] widths) {
        float size = SwatchRow.size(widths, BESIDE, SWATCH, ROOM, 9f), all = 0f;
        float[] columns = SwatchRow.columns(widths, BESIDE, SWATCH, ROOM, size);
        for (int i = 0; i < widths.length; i++) {
            assertTrue("color " + i, columns[i] >= SWATCH);
            assertTrue("name " + i, widths[i] * size / 12f + BESIDE <= columns[i] + 0.01f);
            all += columns[i];
        }
        assertEquals(ROOM, all, 0.1f);
    }

    @Test
    public void shortNamesKeepTheirSizeAndEqualColumns() {
        float[] widths = widths("Default", "Red", "Orange", "Green", "Blue", "Purple", "Custom");
        assertEquals(12f, SwatchRow.size(widths, BESIDE, SWATCH, ROOM, 9f), 0f);
        for (float column : SwatchRow.columns(widths, BESIDE, SWATCH, ROOM, 12f)) assertEquals(ROOM / 7f, column, 0.01f);
    }

    @Test
    public void longWordsFitInOnePiece() {
        fits(widths("Alapértelmezett", "Piros", "Narancs", "Zöld", "Kék", "Lila", "Egyedi"));
        fits(widths("Predeterminado", "Rojo", "Naranja", "Verde", "Azul", "Morado", "Personalizado"));
        fits(widths("Domyślny", "Czerwony", "Pomarańczowy", "Zielony", "Niebieski", "Fioletowy", "Własny"));
    }

    @Test
    public void twoWordsGoUnderEachOther() {
        assertEquals(12 * 5.7f, SwatchRow.widest("По подразбиране".split(" "), t -> t.length() * 5.7f), 0.01f);
    }

    @Test
    public void theFirstSentenceIsCutInEveryScript() {
        assertEquals("Navbar w stylu iOS 26.", SettingsMenu.shortDescription("Navbar w stylu iOS 26. Miniodtwarzacz dokuje."));
        assertEquals("प्लेयर।", SettingsMenu.shortDescription("प्लेयर। मिनी प्लेयर"));
        assertEquals("նվագարկիչ:", SettingsMenu.shortDescription("նվագարկիչ: Մինի նվագարկիչը"));
        assertEquals("Two things: one and two.", SettingsMenu.shortDescription("Two things: one and two."));
    }
}
