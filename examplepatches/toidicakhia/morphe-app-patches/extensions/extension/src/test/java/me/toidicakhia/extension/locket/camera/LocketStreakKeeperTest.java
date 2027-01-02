/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.privacy.LocketPrivateUpload;
import org.junit.jupiter.api.Test;

final class LocketStreakKeeperTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 3, 1);
    private static final LocalDate YESTERDAY = LocalDate.of(2026, 2, 28);

    @Test
    void isOffByDefault() {
        assertFalse(LocketSettings.STREAK_KEEPER.defaultValue());
    }

    @Test
    void sendsOnlyWhenTheStreakWouldEndToday() {
        assertTrue(LocketStreakKeeper.isNeeded("", "me", TODAY, 12L, YESTERDAY));
        assertFalse(LocketStreakKeeper.isNeeded("", "me", TODAY, 12L, TODAY));
        assertFalse(LocketStreakKeeper.isNeeded("", "me", TODAY, 12L, YESTERDAY.minusDays(1)));
        assertFalse(LocketStreakKeeper.isNeeded("", "me", TODAY, 0L, YESTERDAY));
        assertFalse(LocketStreakKeeper.isNeeded("", "me", TODAY, null, null), "streak not loaded");
    }

    @Test
    void sendsOncePerDayAndAccount() {
        assertFalse(LocketStreakKeeper.isNeeded("me|2026-03-01|sent", "me", TODAY, 12L, YESTERDAY));
        assertFalse(LocketStreakKeeper.isNeeded("me|2026-03-01|draft1", "me", TODAY, 12L, YESTERDAY));
        assertTrue(LocketStreakKeeper.isNeeded("me|2026-02-28|sent", "me", TODAY, 12L, YESTERDAY));
        assertTrue(LocketStreakKeeper.isNeeded("other|2026-03-01|sent", "me", TODAY, 12L, YESTERDAY));
        assertEquals("draft1", LocketStreakKeeper.queuedId("me|2026-03-01|draft1", "me", TODAY));
        assertEquals("", LocketStreakKeeper.queuedId("me|2026-03-01|sent", "me", TODAY));
    }

    @Test
    void refusesAnythingButASelfOnlyPost() {
        List<String> placeholder = Collections.singletonList(LocketPrivateUpload.ONLY_ME);
        List<?> recipients = LocketPrivateUpload.recipients(placeholder);
        boolean selfOnly = LocketPrivateUpload.selfOnly(placeholder, false);
        assertTrue(LocketStreakKeeper.isPrivate(recipients, selfOnly,
                LocketPrivateUpload.sentToAll(placeholder, selfOnly, true)));
        assertFalse(LocketStreakKeeper.isPrivate(placeholder, true, false));
        assertFalse(LocketStreakKeeper.isPrivate(Collections.singletonList("friend"), true, false));
        assertFalse(LocketStreakKeeper.isPrivate(Collections.emptyList(), false, false));
        assertFalse(LocketStreakKeeper.isPrivate(Collections.emptyList(), true, true));
        assertFalse(LocketStreakKeeper.isPrivate(null, true, false));
    }
}
