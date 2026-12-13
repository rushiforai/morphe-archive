/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;

/** Regression tests for Issue #102 (popover slide-select) and Issue #117 (stale clicked item replay). */
public final class ConversationMenuSlideSelectTest {

    public static final class FakeMenuItem {
        private final int id;
        FakeMenuItem(int id) { this.id = id; }
        public int getId() { return id; }
    }

    public static final class FakeConversationRow {
        private final String convId;
        FakeConversationRow(String convId) { this.convId = convId; }
        public String e() { return convId; }
    }

    public static final class FakeMenuView {
        public Object I1;
        public Object E1;
        public int dismissCount;

        FakeMenuView(Object clicked, Object row) {
            this.I1 = clicked;
            this.E1 = row;
        }

        public void K4() {
            dismissCount++;
        }
    }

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

    @Test
    public void handleClickClearsPendingItemSoSubsequentDismissNeverReopensPopup() {
        final int customId = 0x5A77117;
        AtomicInteger calls = new AtomicInteger(0);
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) { }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != customId) return false;
                calls.incrementAndGet();
                // Simulate re-entrant Y6() triggered during dialog presentation: must NOT re-fire!
                assertFalse("Re-entrant Y6() while dialog opens must be ignored",
                    ConversationMenuRegistry.handleClick(menuView));
                return true;
            }
        });

        FakeMenuView menu = new FakeMenuView(new FakeMenuItem(customId), new FakeConversationRow("conv_117"));
        assertTrue(ConversationMenuRegistry.handleClick(menu));
        assertNull("Consumed Zaxor click must clear I1 so MessagesView.onPause/k8 never replays it (#117)", menu.I1);
        assertEquals(1, calls.get());
        assertEquals(1, menu.dismissCount);

        // Simulate MessagesView.E5() (going to Profile) or MessagesView.k8() (background refresh) calling Y6() later.
        assertFalse(ConversationMenuRegistry.handleClick(menu));
        assertEquals(1, calls.get());
        assertEquals(1, menu.dismissCount);
    }

    @Test
    public void handleClickPreservesPendingItemForNativeZaloMenuRows() {
        FakeMenuItem nativeItem = new FakeMenuItem(999_001);
        FakeMenuView menu = new FakeMenuView(nativeItem, new FakeConversationRow("conv_native"));
        assertFalse(ConversationMenuRegistry.handleClick(menu));
        assertNotNull("Unclaimed native Zalo menu item must keep I1 intact for stock dispatch", menu.I1);
        assertEquals(0, menu.dismissCount);
    }
}
