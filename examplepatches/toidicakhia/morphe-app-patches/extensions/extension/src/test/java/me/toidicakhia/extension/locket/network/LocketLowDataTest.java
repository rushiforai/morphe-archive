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
package me.toidicakhia.extension.locket.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketLowDataTest {
    @Test
    void videoStartsNormallyWhenTheModeIsOff() {
        assertFalse(LocketLowData.hold(new Object(), null));
    }

    @Test
    void buttonIsCenteredAndHiddenForANeighbouringPage() {
        assertEquals(310f, LocketLowData.centered(0, 720, 100), 0f);
        assertTrue(LocketLowData.isOnScreen(310, 100, 720));
        assertFalse(LocketLowData.isOnScreen(820, 80, 720));
        assertFalse(LocketLowData.isOnScreen(-200, 80, 720));
    }
}
