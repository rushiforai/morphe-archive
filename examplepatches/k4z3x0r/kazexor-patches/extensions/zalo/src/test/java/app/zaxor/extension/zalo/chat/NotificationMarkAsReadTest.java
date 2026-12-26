/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class NotificationMarkAsReadTest {
    @Test public void missingOrChangedAccountDoesNotAuthorizeRead() {
        assertTrue(NotificationMarkAsRead.sameAccount("qa-one", "qa-one"));
        assertFalse(NotificationMarkAsRead.sameAccount("qa-one", "qa-two"));
        assertFalse(NotificationMarkAsRead.sameAccount("qa-one", null));
        assertFalse(NotificationMarkAsRead.sameAccount(null, "qa-one"));
        assertFalse(NotificationMarkAsRead.sameAccount("", ""));
        assertFalse(NotificationMarkAsRead.sameAccount("0", "0"));
        assertFalse(NotificationMarkAsRead.sameAccount("default", "default"));
    }
}
