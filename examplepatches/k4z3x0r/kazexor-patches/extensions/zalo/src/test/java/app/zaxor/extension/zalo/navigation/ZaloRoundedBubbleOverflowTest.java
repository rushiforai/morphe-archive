/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Regression tests for ZALO-NEW-09 (text overflow inside rounded horizontal bars & bubbles). */
public class ZaloRoundedBubbleOverflowTest {

    @Test
    public void safePillHorizontalPaddingScalesAndClampsCleanly() {
        int padSmall = ChatScreenGlass.computeSafePillHorizontalPaddingPx(0, 3.0f);
        assertEquals(30, padSmall);

        int padTall = ChatScreenGlass.computeSafePillHorizontalPaddingPx(180, 3.0f);
        assertTrue("Expected arc inset > min 10dp", padTall >= 30);
        assertTrue("Expected arc inset <= max 22dp", padTall <= 66);
    }

    @Test
    public void headerTextMaxWidthNeverExceedsTrailingRoundedArc() {
        // Narrow Mini Chat bubble: pill ends at 620px, title starts at 140px, trailing inset 36px -> 444px
        int maxW = ChatScreenGlass.computeClampedHeaderTextMaxWidthPx(620, 140, 36);
        assertEquals(444, maxW);

        // Degenerate narrow bounds clamp safely to 0 (never negative)
        assertEquals(0, ChatScreenGlass.computeClampedHeaderTextMaxWidthPx(100, 140, 36));
    }
}
