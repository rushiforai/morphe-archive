/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.junit.Test;

import static org.junit.Assert.*;

public class LocketContactMaskTest {
    @Test public void appliesOnlyToSelectedEnabledFeatureAndPreservesEmptyState() {
        LocketPatchFeature feature = LocketPatchFeature.CONTACT_MASK;
        LocketSettings.resetAllForTests();
        try {
            String phone = "+1 202 555 0100";
            String email = "demo@example.test";
            assertFalse(LocketSettings.hasLiveControl(feature));
            assertSame(phone, LocketContactMask.display(phone));
            LocketSettings.markApplied(feature.id);
            assertTrue(LocketSettings.hasLiveControl(feature));
            assertSame(phone, LocketContactMask.display(phone));
            LocketSettings.setEnabled(feature, true);
            assertEquals("••••", LocketContactMask.display(phone));
            assertEquals("••••", LocketContactMask.display(email));
            assertNull(LocketContactMask.display(null));
            assertEquals("", LocketContactMask.display(""));
            assertEquals("\u00a0\u2068\u2069", LocketContactMask.display("\u00a0\u2068\u2069"));
            LocketSettings.setMasterPaused(true);
            assertSame(email, LocketContactMask.display(email));
        } finally {
            LocketSettings.resetAllForTests();
        }
    }
}
