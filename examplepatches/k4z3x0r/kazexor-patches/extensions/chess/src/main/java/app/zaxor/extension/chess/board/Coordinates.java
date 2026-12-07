/*
 * Derived from PrathxmOp/Prathxm-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.board;

import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.arrows.Arrows;

/** Draws subtle algebraic coordinates (a1–h8) in the corner of every square for notation & blindfold training. */
public final class Coordinates {
    private Coordinates() {}

    public static boolean enabled() {
        return Features.coordinatesPatched() && Features.isEnabled(Features.COORDINATES);
    }

    public static void setEnabled(boolean on) {
        Features.setEnabled(Features.COORDINATES, on);
        Arrows.invalidateAll();
    }
}
