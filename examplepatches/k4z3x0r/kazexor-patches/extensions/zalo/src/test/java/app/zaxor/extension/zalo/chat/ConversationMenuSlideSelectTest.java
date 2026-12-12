/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/** Regression tests for Issue #102 (Zalo popover menu scroll triggering held-item click). */
public final class ConversationMenuSlideSelectTest {

    @Test
    public void disablesSlideToSelectWhenExtraItemsAppendedOrListExceedsThreshold() {
        assertTrue(ConversationMenuRegistry.computeSlideToSelectAllowed(5, 5));
        assertTrue(ConversationMenuRegistry.computeSlideToSelectAllowed(6, 6));
        assertFalse(ConversationMenuRegistry.computeSlideToSelectAllowed(5, 6));
        assertFalse(ConversationMenuRegistry.computeSlideToSelectAllowed(7, 7));
        assertFalse(ConversationMenuRegistry.computeSlideToSelectAllowed(6, 15));
    }

    @Test
    public void appendAllUpdatesSlideToSelectFlagEvenOnEarlyReturn() {
        List<Object> shortList = new ArrayList<>(Arrays.asList("a", "b", "c", "d"));
        ConversationMenuRegistry.appendAll(shortList, null, null);
        assertTrue(ConversationMenuRegistry.shouldEnableSlideToSelect(true));
        assertFalse("Stock false must never be flipped to true",
                ConversationMenuRegistry.shouldEnableSlideToSelect(false));

        List<Object> longList = new ArrayList<>(Arrays.asList("1", "2", "3", "4", "5", "6", "7"));
        ConversationMenuRegistry.appendAll(longList, null, null);
        assertFalse(ConversationMenuRegistry.shouldEnableSlideToSelect(true));
        assertFalse(ConversationMenuRegistry.shouldEnableSlideToSelect(false));

        ConversationMenuRegistry.appendAll(null, null, null);
        assertTrue(ConversationMenuRegistry.shouldEnableSlideToSelect(true));
        assertFalse(ConversationMenuRegistry.shouldEnableSlideToSelect(false));
    }
}
