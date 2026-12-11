/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pure-JVM tests for ReactionControls hit-testing, mutual exclusion, and extended Unicode emoji validation.
 */
public class ReactionControlsFixTest {

    @Test
    public void pointInsideRectHonorsBoundsAndTouchSlop() {
        assertTrue(ReactionControls.isPointInsideRect(150f, 320f, 100, 300, 260, 340, 8));
        // Inside generous 8px slop just outside bottom edge
        assertTrue(ReactionControls.isPointInsideRect(150f, 347f, 100, 300, 260, 340, 8));
        // Clearly outside
        assertFalse(ReactionControls.isPointInsideRect(150f, 360f, 100, 300, 260, 340, 8));
        assertFalse(ReactionControls.isPointInsideRect(50f, 320f, 100, 300, 260, 340, 8));
    }

    @Test
    public void sanitizeSupportsFlagsSkinTonesAndZwjWhileRejectingPlainText() {
        assertEquals("🇻🇳", EmojiReactionDialog.sanitizeSingleEmoji("🇻🇳"));
        assertEquals("❤️‍🔥", EmojiReactionDialog.sanitizeSingleEmoji("❤️‍🔥"));
        assertEquals("🔥", EmojiReactionDialog.sanitizeSingleEmoji("  🔥  "));
        assertEquals("", EmojiReactionDialog.sanitizeSingleEmoji("hello"));
        assertEquals("", EmojiReactionDialog.sanitizeSingleEmoji("🔥,💀"));
        assertEquals("", EmojiReactionDialog.sanitizeSingleEmoji("\u202E🔥"));
    }

    @Test
    public void bakedDefaultsArePopulatedForStandaloneJvmTests() {
        assertEquals("m9l", ReactionControls.bakedReactionModelClass());
        assertEquals("b", ReactionControls.bakedReactionFactoryMethod());
        assertEquals("d", ReactionControls.bakedPickerSourceField());
        assertEquals("t4", ReactionControls.bakedListenerSendMethod());
        assertEquals("c2", ReactionControls.bakedListenerDismissMethod());
    }
}
