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

import me.toidicakhia.extension.locket.LocketSettings;
import org.junit.jupiter.api.Test;

final class LocketFrontFlashColorTest {

    /** Lzs2;->d(0xffffffff) in Compose: ARGB shifted into the upper half, sRGB id 0. */
    private static final long STOCK_WHITE = 0xFFFFFFFF00000000L;

    @Test
    void offByDefaultKeepsTheStockColor() {
        assertFalse(LocketSettings.FRONT_FLASH_COLOR_ENABLED.defaultValue());
        assertEquals(LocketFrontFlashColor.WHITE, (int) LocketSettings.FRONT_FLASH_COLOR.defaultValue());
        assertEquals(STOCK_WHITE, LocketFrontFlashColor.overlay(STOCK_WHITE));
    }

    @Test
    void packsLikeCompose() {
        assertEquals(STOCK_WHITE, LocketFrontFlashColor.pack(LocketFrontFlashColor.WHITE));
        assertEquals(0xFFFF8040L << 32, LocketFrontFlashColor.pack(0xFFFF8040));
        assertEquals(0xFFFF8040L << 32, LocketFrontFlashColor.pack(0x00FF8040), "the light is never see-through");
    }
}
