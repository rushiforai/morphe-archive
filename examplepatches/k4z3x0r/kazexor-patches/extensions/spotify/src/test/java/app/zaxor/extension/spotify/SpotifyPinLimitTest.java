/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.spotify;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SpotifyPinLimitTest {
    @Test public void raisesLowServerLimit() { assertEquals(50, SpotifyPinLimit.raise(4)); }
    @Test public void zeroIsRaised() { assertEquals(50, SpotifyPinLimit.raise(0)); }
    @Test public void keepsHigherServerLimit() { assertEquals(80, SpotifyPinLimit.raise(80)); }
    @Test public void keepsNegativeSentinel() { assertEquals(-1, SpotifyPinLimit.raise(-1)); }
}