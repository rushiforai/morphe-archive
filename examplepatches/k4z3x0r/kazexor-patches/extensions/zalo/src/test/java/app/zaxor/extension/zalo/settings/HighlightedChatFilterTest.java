/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public final class HighlightedChatFilterTest {
    @Test
    public void keepsUnknownRowsAndStockOrderWhenFilteringKnownChats() {
        List<String> stock = Arrays.asList("notice", "group_42", "direct_12", "locked", "footer");
        List<String> shown = ConversationTools.selectRows(stock, "account-a",
            Collections.singleton(ConversationTools.token("account-a", "group_42")),
            row -> row.startsWith("group_") || row.startsWith("direct_") ? row : null);
        assertEquals(Arrays.asList("notice", "group_42", "locked", "footer"), shown);
    }

    @Test
    public void noMarksReturnsTheOriginalListWithoutClassifyingRows() {
        List<String> stock = Collections.singletonList("group_42");
        assertSame(stock, ConversationTools.selectRows(stock, "account-b", Collections.emptySet(), row -> {
            throw new AssertionError("an empty group should not classify rows");
        }));
    }
}
