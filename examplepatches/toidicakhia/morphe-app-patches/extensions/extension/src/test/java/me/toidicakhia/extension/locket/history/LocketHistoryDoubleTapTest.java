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
package me.toidicakhia.extension.locket.history;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class LocketHistoryDoubleTapTest {

    private static LocketHistoryMoment moment(String uid, boolean own) {
        return new LocketHistoryMoment(uid, "author", "", "", "", "", "", 1L, own, false);
    }

    @Test
    void onlyFriendsLocketsGetAHeart() {
        assertTrue(LocketHistoryDoubleTap.canReact(moment("m1", false)));
        assertFalse(LocketHistoryDoubleTap.canReact(moment("m1", true)));
        assertFalse(LocketHistoryDoubleTap.canReact(moment("", false)));
        assertFalse(LocketHistoryDoubleTap.canReact(null));
    }

    @Test
    void aBurstOfTapsSendsOneHeart() {
        assertTrue(LocketHistoryDoubleTap.accept("m2", 10_000L));
        assertFalse(LocketHistoryDoubleTap.accept("m2", 10_500L));
        assertTrue(LocketHistoryDoubleTap.accept("m3", 10_600L));
        assertTrue(LocketHistoryDoubleTap.accept("m3", 10_600L + LocketHistoryDoubleTap.REPEAT_MS));
    }

    @Test
    void withoutThePatchThePhotoIsLeftAlone() {
        Object modifier = new Object();
        assertSame(modifier, LocketHistoryDoubleTap.photo(modifier, new Object()));
    }
}
