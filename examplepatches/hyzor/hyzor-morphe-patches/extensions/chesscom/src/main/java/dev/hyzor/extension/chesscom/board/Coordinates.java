/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.extension.chesscom.board;

import dev.hyzor.extension.chesscom.Features;

/** Subtle algebraic coordinates (a1–h8) in the bottom-left corner of every board square. */
public final class Coordinates {
    private Coordinates() {}

    public static boolean enabled() {
        return Features.coordinatesPatched() && Features.isEnabled(Features.COORDINATES);
    }
}
