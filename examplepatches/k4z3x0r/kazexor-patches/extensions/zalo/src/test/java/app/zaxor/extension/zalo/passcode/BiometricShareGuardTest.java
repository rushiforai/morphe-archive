/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.passcode;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class BiometricShareGuardTest {
    @Test
    public void lockedTargetsLeaveTheListAndHeadersStay() {
        List<Object> rows = new ArrayList<>(Arrays.asList("-1", "111", "222", null));
        assertTrue(BiometricLock.removeLocked(rows, Collections.singleton("111"), row -> (String) row));
        assertEquals(Arrays.asList("-1", "222", null), rows);
    }

    @Test
    public void noLocksLeavesListUntouched() {
        List<Object> rows = new ArrayList<>(Arrays.asList("111"));
        assertFalse(BiometricLock.removeLocked(rows, Collections.emptySet(), row -> (String) row));
        assertEquals(Arrays.asList("111"), rows);
    }
}
