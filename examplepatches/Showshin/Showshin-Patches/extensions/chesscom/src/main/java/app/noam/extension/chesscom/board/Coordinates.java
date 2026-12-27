package app.noam.extension.chesscom.board;

import app.noam.extension.chesscom.Features;

/** Subtle algebraic coordinates (a1–h8) in the bottom-left corner of every board square. */
public final class Coordinates {
    private Coordinates() {}

    public static boolean enabled() {
        return Features.coordinatesPatched() && Features.isEnabled(Features.COORDINATES);
    }
}
