/*
 * KazeXor Patches - Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.spotify;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SpotifyInAppMessagesTest {
    @Test public void defaultsToBlocking() { assertTrue(SpotifyInAppMessages.decide(null)); }
    @Test public void honoursExplicitOptOut() { assertFalse(SpotifyInAppMessages.decide(Boolean.FALSE)); }
    @Test public void explicitTrueBlocks() { assertTrue(SpotifyInAppMessages.decide(Boolean.TRUE)); }
    @Test public void nullContextBlocks() { assertTrue(SpotifyInAppMessages.shouldBlock(null)); }
}