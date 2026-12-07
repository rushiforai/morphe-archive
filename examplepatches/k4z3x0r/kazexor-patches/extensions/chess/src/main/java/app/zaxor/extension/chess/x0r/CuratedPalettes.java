package app.zaxor.extension.chess.x0r;

import android.content.SharedPreferences;

import app.zaxor.extension.chess.ChessI18n;
import app.zaxor.extension.chess.Features;

/**
 * Curated dark theme palettes extending AMOLED recoloring with 6 hand-tuned schemes.
 */
public final class CuratedPalettes {
    public static final String PREF_PALETTE = "x0r_dark_palette";

    public static final class Palette {
        public final String id;
        public final String nameEn;
        public final String nameVi;
        public final int background;
        public final int surface;
        public final int card;
        public final int elevated;
        public final int accentHint;

        Palette(String id, String nameEn, String nameVi, int background, int surface, int card, int elevated, int accentHint) {
            this.id = id;
            this.nameEn = nameEn;
            this.nameVi = nameVi;
            this.background = background;
            this.surface = surface;
            this.card = card;
            this.elevated = elevated;
            this.accentHint = accentHint;
        }

        public String name() {
            return ChessI18n.t(nameVi, nameEn);
        }
    }

    public static final Palette[] PALETTES = {
        new Palette("amoled", "AMOLED Pitch Black", "Đen tuyền AMOLED",
            0xFF000000, 0xFF0A0A0A, 0xFF121212, 0xFF1A1A1A, 0xFF81B64C),
        new Palette("catppuccin", "Catppuccin Mocha", "Catppuccin Mocha",
            0xFF11111B, 0xFF181825, 0xFF1E1E2E, 0xFF313244, 0xFFA6E3A1),
        new Palette("nord", "Nord Polar Night", "Nord Bắc Cực",
            0xFF242933, 0xFF2E3440, 0xFF3B4252, 0xFF434C5E, 0xFF88C0D0),
        new Palette("dracula", "Dracula Midnight", "Dracula Huyền bí",
            0xFF1E1F29, 0xFF282A36, 0xFF313442, 0xFF44475A, 0xFFBD93F9),
        new Palette("tokyo", "Tokyo Night", "Tokyo Night",
            0xFF16161E, 0xFF1A1B26, 0xFF24283B, 0xFF2F3549, 0xFF7AA2F7),
        new Palette("forest", "Grandmaster Forest", "Rừng Đại Kiện Tướng",
            0xFF0D1410, 0xFF131D17, 0xFF1B2820, 0xFF24352B, 0xFF81B64C),
    };

    private CuratedPalettes() {}

    public static String selectedId() {
        SharedPreferences p = Features.preferences();
        return p == null ? "amoled" : p.getString(PREF_PALETTE, "amoled");
    }

    public static void setSelectedId(String id) {
        SharedPreferences p = Features.preferences();
        if (p == null) return;
        for (Palette pal : PALETTES) {
            if (pal.id.equals(id)) {
                p.edit().putString(PREF_PALETTE, id).apply();
                return;
            }
        }
        p.edit().putString(PREF_PALETTE, "amoled").apply();
    }

    public static Palette current() {
        String id = selectedId();
        for (Palette pal : PALETTES) {
            if (pal.id.equals(id)) return pal;
        }
        return PALETTES[0];
    }

    /** Maps a stock Chess.com dark surface color to the active palette's corresponding tone. */
    public static int mapDarkSurface(int originalArgb) {
        Palette pal = current();
        int alpha = (originalArgb >>> 24) & 0xFF;
        if (alpha == 0) return originalArgb;
        int r = (originalArgb >>> 16) & 0xFF;
        int g = (originalArgb >>> 8) & 0xFF;
        int b = originalArgb & 0xFF;
        int luma = (r * 299 + g * 587 + b * 114) / 1000;
        int target;
        if (luma <= 38) target = pal.background;
        else if (luma <= 52) target = pal.surface;
        else if (luma <= 66) target = pal.card;
        else target = pal.elevated;
        return (alpha << 24) | (target & 0x00FFFFFF);
    }
}
