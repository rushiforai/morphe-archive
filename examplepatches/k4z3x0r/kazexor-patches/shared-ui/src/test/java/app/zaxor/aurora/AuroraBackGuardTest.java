/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.aurora;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public final class AuroraBackGuardTest {

    @Test
    public void handlesNullActivitySafely() {
        assertFalse(AuroraBackGuard.hasActiveBackHandlers(null));
        assertNull(AuroraBackGuard.registerPredictiveBack(
                null, AuroraBackGuard.PRIORITY_OVERLAY, "TestProxy", () -> {}));
        AuroraBackGuard.unregisterPredictiveBack(null, null);
    }
}
