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
package me.toidicakhia.extension.locket.captions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class LocketBatteryTagTest {

    @Test
    void replacesEveryPlaceholder() {
        assertEquals("82% left, 82%", LocketBatteryTag.fill("{battery} left, {battery}", 82));
        assertEquals("?", LocketBatteryTag.fill("{battery}", -1));
        assertEquals("plain", LocketBatteryTag.fill("plain"));
        assertNull(LocketBatteryTag.fill(null));
    }

    @Test
    void percentHandlesOddScales() {
        assertEquals(50, LocketBatteryTag.percent(100, 200));
        assertEquals(-1, LocketBatteryTag.percent(-1, 100));
        assertEquals(-1, LocketBatteryTag.percent(10, 0));
    }
}
