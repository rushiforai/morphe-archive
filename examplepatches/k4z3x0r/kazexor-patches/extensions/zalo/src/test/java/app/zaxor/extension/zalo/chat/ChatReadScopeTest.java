/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChatReadScopeTest {
    @Test public void requiresTheSameKnownAccount() {
        assertTrue(ChatReadScope.matchesAccount("account-a", "account-a"));
        assertFalse(ChatReadScope.matchesAccount("account-a", "account-b"));
        assertFalse(ChatReadScope.matchesAccount("account-a", null));
        assertFalse(ChatReadScope.matchesAccount(null, null));
        assertFalse(ChatReadScope.matchesAccount(" ", " "));
    }
}
