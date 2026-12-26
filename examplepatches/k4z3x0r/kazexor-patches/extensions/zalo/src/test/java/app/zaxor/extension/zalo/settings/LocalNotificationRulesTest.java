/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class LocalNotificationRulesTest {
    @Test
    public void rejectsMissingAccountSelfGroupsAndUnknownIds() {
        Set<String> rules = new HashSet<>(Arrays.asList("20", "21", "group_23"));
        assertTrue(LocalNotificationRules.explicitlyBlocked(rules, "20", "21"));
        assertFalse(LocalNotificationRules.explicitlyBlocked(rules, "20", "20"));
        assertFalse(LocalNotificationRules.explicitlyBlocked(rules, "20", "group_23"));
        assertFalse(LocalNotificationRules.explicitlyBlocked(rules, "20", "24"));
        assertFalse(LocalNotificationRules.explicitlyBlocked(rules, null, "21"));
    }

    @Test
    public void expiryIsStrictAndRejectsOutOfRangeDeadlines() {
        long now = 5_000;
        assertTrue(Studio.quiet(now + 1, now));
        assertFalse(Studio.quiet(now, now));
        assertFalse(Studio.quiet(now - 1, now));
        assertFalse(Studio.quiet(now + 7L * 86400000 + 1, now));
    }
}
