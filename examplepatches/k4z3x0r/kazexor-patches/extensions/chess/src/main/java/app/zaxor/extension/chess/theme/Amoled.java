/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0),
 * expanded with Curated Dark Theme Palettes for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.theme;

import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;

import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.x0r.CuratedPalettes;

/**
 * Applies true AMOLED pitch black (#000000) or any of the 5 curated dark theme palettes
 * (Catppuccin Mocha, Nord, Dracula, Tokyo Night, Grandmaster Forest) across Compose & legacy views.
 */
public final class Amoled {
    public static final int BASE = 0, RAISED = 1, TERTIARY = 2, QUATERNARY = 3, PANEL = 4, BOARD_OVERLAY = 5;

    /** chess.com's dark greys: gray800, windowBackground, dark_grey_4, gray900. */
    private static final int[] DARK_GREYS = {0xFF312E2B, 0xFF302D2B, 0xFF272522, 0xFF262421};

    private Amoled() {}

    public static boolean enabled() {
        return Features.amoledPatched() && Features.isEnabled(Features.AMOLED);
    }

    /** A background colour of the dark scheme, as a Compose colour (ARGB in the upper half). */
    public static long color(long original, int role) {
        if (!enabled()) return original;
        CuratedPalettes.Palette pal = Features.curatedPalettesPatched()
            ? CuratedPalettes.current()
            : CuratedPalettes.PALETTES[0];
        boolean isPureBlack = "amoled".equals(pal.id);
        switch (role) {
            case BASE: return compose(pal.background);
            case RAISED: return compose(isPureBlack ? 0x10FFFFFF : pal.card);
            case TERTIARY: return compose(isPureBlack ? 0x0AFFFFFF : pal.surface);
            case QUATERNARY: return compose(isPureBlack ? 0x0DFFFFFF : pal.elevated);
            case PANEL: return compose(0xBF000000 | (pal.background & 0x00FFFFFF));
            case BOARD_OVERLAY: return compose(0xA6000000 | (pal.background & 0x00FFFFFF));
            default: return original;
        }
    }

    private static long compose(int argb) {
        return ((long) argb & 0xFFFFFFFFL) << 32;
    }

    public static Drawable background(Drawable background) {
        if (background == null) return null;
        if (!enabled()) return background;
        CuratedPalettes.Palette pal = Features.curatedPalettesPatched()
            ? CuratedPalettes.current()
            : CuratedPalettes.PALETTES[0];
        return new ColorDrawable(pal.background);
    }

    static int legacy(int color) {
        for (int grey : DARK_GREYS) {
            if (color == grey) {
                if (Features.curatedPalettesPatched()) {
                    return CuratedPalettes.mapDarkSurface(color);
                }
                return 0xFF000000;
            }
        }
        return color;
    }
}
