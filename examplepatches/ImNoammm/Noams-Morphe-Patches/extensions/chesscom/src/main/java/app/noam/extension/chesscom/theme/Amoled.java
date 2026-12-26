package app.noam.extension.chesscom.theme;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;

import app.noam.extension.chesscom.Features;

/**
 * The newer screens go black through the dark scheme's background colors and the theme
 * background; the older ones get a black window and lose their dark grays as they appear.
 */
public final class Amoled {
    /** Roles of the scheme's background colors (see the patch). */
    public static final int BASE = 0, RAISED = 1, TERTIARY = 2, QUATERNARY = 3, PANEL = 4, BOARD_OVERLAY = 5;

    /** chess.com's dark grays: gray800, windowBackground, dark_grey_4, gray900. */
    private static final int[] DARK_GRAYS = {0xFF312E2B, 0xFF302D2B, 0xFF272522, 0xFF262421};

    private Amoled() {}

    public static boolean enabled() {
        return Features.amoledPatched() && Features.isEnabled(Features.AMOLED);
    }

    /** A background color of the dark scheme, as a Compose color (ARGB in the upper half). */
    public static long color(long original, int role) {
        if (!enabled()) return original;
        switch (role) {
            case BASE: return compose(0xFF000000);
            // Cards and raised surfaces: a faint white over black instead of a dark overlay.
            case RAISED: return compose(0x10FFFFFF);
            case TERTIARY: return compose(0x0AFFFFFF);
            case QUATERNARY: return compose(0x0DFFFFFF);
            case PANEL: return compose(0xBF000000);
            case BOARD_OVERLAY: return compose(0xA6000000);
            default: return original;
        }
    }

    private static long compose(int argb) {
        return ((long) argb & 0xFFFFFFFFL) << 32;
    }

    /** A color of the redesign's background shade: transparent, so it leaves no gray haze over black. */
    public static long shade(long original) {
        return enabled() ? compose(Color.TRANSPARENT) : original;
    }

    /** The bottom bar's color (chess.com's gray900, which the app then makes slightly see-through): black. */
    public static long bar(long original) {
        return enabled() ? compose(Color.BLACK) : original;
    }

    /** The theme background (a picture or color behind the app's screens): black instead. */
    public static Drawable background(Drawable background) {
        return enabled() ? new ColorDrawable(Color.BLACK) : background;
    }

    /**
     * The file of an animation: the signup one's box, a solid color (37) in gray at 82 %, becomes black, and so
     * does the gray fade under it (38, full to clear), which only shows on small screens, where the board is off.
     */
    public static void animation(byte[] file) {
        if (!enabled()) return;
        for (int i = 0; i < file.length - 4; i++) {
            if (file[i + 1] != 0x22 || file[i + 2] != 0x24 || file[i + 3] != 0x26) continue;
            boolean box = file[i] == 37 && file[i + 4] == (byte) 0xD1;
            boolean fade = file[i] == 38 && (file[i + 4] == (byte) 0xFF || file[i + 4] == 0);
            if (box || fade) file[i + 1] = file[i + 2] = file[i + 3] = 0;
        }
    }

    /** An older screen's color: chess.com's dark grays become black. */
    static int legacy(int color) {
        for (int gray : DARK_GRAYS) if (color == gray) return Color.BLACK;
        return color;
    }
}
