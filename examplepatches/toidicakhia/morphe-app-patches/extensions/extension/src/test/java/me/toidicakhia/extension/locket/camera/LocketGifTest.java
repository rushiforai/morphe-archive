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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class LocketGifTest {

    @Test
    void recognizesGifNamesAndHeaders() {
        assertTrue(LocketGif.isGifName("dance.GIF"));
        assertTrue(LocketGif.isGifName("a.gif"));
        assertFalse(LocketGif.isGifName("photo.jpg"));
        assertFalse(LocketGif.isGifName(null));
        assertTrue(LocketGif.isGifHeader("GIF89a".getBytes(StandardCharsets.US_ASCII)));
        assertTrue(LocketGif.isGifHeader("GIF87a".getBytes(StandardCharsets.US_ASCII)));
        assertFalse(LocketGif.isGifHeader("GIF89".getBytes(StandardCharsets.US_ASCII)));
        assertFalse(LocketGif.isGifHeader("PNG".getBytes(StandardCharsets.US_ASCII)));
    }

    @Test
    void scalesGifToEvenBoundedDimensions() {
        assertArrayEquals(new int[] {720, 720}, LocketGif.scaledSize(1000, 1000, 720));
        assertArrayEquals(new int[] {720, 480}, LocketGif.scaledSize(1200, 800, 720));
        assertArrayEquals(new int[] {480, 720}, LocketGif.scaledSize(600, 900, 720));
        assertArrayEquals(new int[] {640, 480}, LocketGif.scaledSize(640, 480, 720));
        assertArrayEquals(new int[] {0, 0}, LocketGif.scaledSize(0, 100, 720));
    }
}
