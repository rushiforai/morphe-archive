/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public class AutoMuteCoreTest {
    private static final long SINCE = 1_800_000_000_000L;

    private static Set<String> set(String... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    @Test
    public void onlyGroupsJoinedAfterEnabling() {
        assertTrue(AutoMuteCore.isNewGroup(SINCE, "" + (SINCE + 1)));
        assertTrue("seconds", AutoMuteCore.isNewGroup(SINCE, "" + (SINCE / 1000 + 5)));
        assertFalse(AutoMuteCore.isNewGroup(SINCE, "" + (SINCE - 1)));
        for (String unknown : new String[] { null, "", "0", "x" }) {
            assertFalse(AutoMuteCore.isNewGroup(SINCE, unknown));
        }
        assertFalse("switch off", AutoMuteCore.isNewGroup(0, "" + SINCE));
    }

    @Test
    public void onlyFriendsAddedAfterEnabling() {
        assertTrue(AutoMuteCore.isNewFriend("3", set("1", "2"), set("1", "2", "3")));
        assertFalse("old friend", AutoMuteCore.isNewFriend("1", set("1"), set("1")));
        assertFalse("stranger", AutoMuteCore.isNewFriend("9", set("1"), set("1")));
        assertFalse("no snapshot", AutoMuteCore.isNewFriend("3", Collections.emptySet(), set("3")));
    }
}
