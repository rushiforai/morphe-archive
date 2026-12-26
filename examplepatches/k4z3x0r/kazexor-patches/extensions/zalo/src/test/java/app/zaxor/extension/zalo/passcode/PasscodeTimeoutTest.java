/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.passcode;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class PasscodeTimeoutTest {
    @Test public void screenOffReceiverRequiresExactMainProcess() {
        assertTrue(PasscodeTimeout.matchesMainProcess("com.example.chat", "com.example.chat"));
        assertTrue(PasscodeTimeout.matchesMainProcess("com.example.qa", "com.example.qa"));
        assertFalse(PasscodeTimeout.matchesMainProcess("com.example.chat", "com.example.chat:push"));
        assertFalse(PasscodeTimeout.matchesMainProcess("com.example.chat", "com.example.qa"));
        assertFalse(PasscodeTimeout.matchesMainProcess("com.example.chat", null));
        assertFalse(PasscodeTimeout.matchesMainProcess("", ""));
    }
}
