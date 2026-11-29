/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class HeaderRemoveIconTest {
    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;

    @Test public void anOpaqueFillHidesTheBase() {
        assertEquals(0xFF1F2F3F, HeaderRemoveIcon.opaque(WHITE, 0xFF1F2F3F));
    }

    @Test public void aTransparentFillLeavesTheBase() {
        assertEquals(BLACK, HeaderRemoveIcon.opaque(BLACK, 0x00FFFFFF));
    }

    @Test public void aTranslucentLightFillOnABlackBaseIsTheTonalGrey() {
        // About 10% white (alpha 26) over black, as Music's dark round header buttons.
        assertEquals(0xFF1A1A1A, HeaderRemoveIcon.opaque(BLACK, 0x1AFFFFFF));
    }

    @Test public void aTranslucentDarkFillOnAWhiteBaseIsALightGrey() {
        assertEquals(0xFFF2F2F2, HeaderRemoveIcon.opaque(WHITE, 0x0D000000));
    }

    @Test public void theResultIsAlwaysOpaque() {
        assertEquals(0xFF, HeaderRemoveIcon.opaque(0xFF336699, 0x80FFCC00) >>> 24);
    }
}
