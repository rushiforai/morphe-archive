/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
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
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Regression tests for Issue #102 (popover slide-select) and Issue #117 (stale clicked item replay). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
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
    public void interleavedMenusKeepTheirOwnSlidePolicyEvenOnEarlyReturn() {
        List<Object> shortList = new ArrayList<>(Arrays.asList("a", "b", "c", "d"));
        List<Object> longList = new ArrayList<>(Arrays.asList("1", "2", "3", "4", "5", "6", "7"));
        Object expanded = new Object(), compact = new Object();
        ConversationMenuRegistry.appendAll(longList, expanded, null);
        ConversationMenuRegistry.appendAll(shortList, compact, null);
        assertFalse(ConversationMenuRegistry.shouldEnableSlideToSelect(true, expanded));
        assertTrue(ConversationMenuRegistry.shouldEnableSlideToSelect(true, compact));

        ConversationMenuRegistry.appendAll(longList, expanded, null);
        ConversationMenuRegistry.appendAll(null, expanded, null);
        assertTrue(ConversationMenuRegistry.shouldEnableSlideToSelect(true, expanded));
        ConversationMenuRegistry.appendAll(shortList, compact, null);
        assertFalse("Stock false must never be flipped to true",
                ConversationMenuRegistry.shouldEnableSlideToSelect(false, compact));
    }

    @Test
    public void handleClickClearsPendingItemSoSubsequentDismissNeverReopensPopup() {
        final int customId = 0x5A77117;
        AtomicInteger calls = new AtomicInteger(0);
        ConversationMenuRegistry.Contributor contributor = new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) { }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != customId) return false;
                calls.incrementAndGet();
                // Simulate re-entrant Y6() triggered during dialog presentation: must NOT re-fire!
                assertFalse("Re-entrant Y6() while dialog opens must be ignored",
                    handle((FakeMenuView) menuView, "account"));
                return true;
            }
        };

        FakeMenuView menu = new FakeMenuView(new FakeMenuItem(customId), new FakeConversationRow("conv_117"));
        ConversationMenuRegistry.MenuScope scope = new ConversationMenuRegistry.MenuScope(
            menu, menu.E1, "account", "conv_117");
        ConversationMenuRegistry.activateMenu(menu, scope);
        ConversationMenuRegistry.trackItem(menu.I1, scope, contributor, customId);
        assertTrue(handle(menu, "account"));
        assertNull("Consumed Zaxor click must clear I1 so MessagesView.onPause/k8 never replays it (#117)", menu.I1);
        assertEquals(1, calls.get());
        assertEquals(1, menu.dismissCount);

        // Simulate MessagesView.E5() (going to Profile) or MessagesView.k8() (background refresh) calling Y6() later.
        assertFalse(handle(menu, "account"));
        assertEquals(1, calls.get());
        assertEquals(1, menu.dismissCount);
    }

    @Test
    public void handleClickPreservesPendingItemForNativeZaloMenuRows() {
        FakeMenuItem nativeItem = new FakeMenuItem(999_001);
        FakeMenuView menu = new FakeMenuView(nativeItem, new FakeConversationRow("conv_native"));
        assertFalse(handle(menu, "account"));
        assertNotNull("Unclaimed native Zalo menu item must keep I1 intact for stock dispatch", menu.I1);
        assertEquals(0, menu.dismissCount);
    }

    @Test
    public void recycledRowOrAccountSwitchConsumesStaleCustomItemWithoutDispatch() {
        AtomicInteger calls = new AtomicInteger();
        ConversationMenuRegistry.Contributor contributor = new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menu, Context c, String id, Object row) { }

            @Override
            public boolean handleClick(int item, Object menu, Context c, String id, Object row) {
                calls.incrementAndGet();
                return true;
            }
        };
        for (boolean accountSwitch : new boolean[] {false, true}) {
            FakeMenuView menu = new FakeMenuView(new FakeMenuItem(7), new FakeConversationRow("same_id"));
            ConversationMenuRegistry.MenuScope scope = new ConversationMenuRegistry.MenuScope(
                menu, menu.E1, "account", "same_id");
            ConversationMenuRegistry.activateMenu(menu, scope);
            ConversationMenuRegistry.trackItem(menu.I1, scope, contributor, 7);
            if (!accountSwitch) menu.E1 = new FakeConversationRow("same_id");
            assertTrue(handle(menu, accountSwitch ? "replacement" : "account"));
            assertNull(menu.I1);
        }
        assertEquals(0, calls.get());
    }

    private static boolean handle(FakeMenuView menu, String account) {
        return ConversationMenuRegistry.handleClick(menu, "I1", "E1",
            ignored -> RuntimeEnvironment.getApplication(), () -> account);
    }
}
