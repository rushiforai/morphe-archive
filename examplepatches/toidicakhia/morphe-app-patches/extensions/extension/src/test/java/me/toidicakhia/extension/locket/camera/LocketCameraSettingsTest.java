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
// Tests for the resolved camera settings hook against the 2.6.2 dc4/l62 layout.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import me.toidicakhia.extension.locket.LocketSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketCameraSettingsTest {

    /** Mirrors stock {@code l62}: the sides are a char and a short, not ints. */
    public enum FakeResolution {
        HD_16_9(1280, 720),
        FHD_16_9(1920, 1080),
        FHD_4_3(1920, 1440),
        UHD_4_3(4032, 3024);

        public final char a;
        public final short b;

        FakeResolution(int width, int height) {
            this.a = (char) width;
            this.b = (short) height;
        }
    }

    /** Mirrors stock {@code dc4} (DeviceCameraSettings); {@code g} is the photo resolution. */
    public static final class FakeCameraSettings {
        public final FakeResolution a;
        public final Object b;
        public final int c;
        public final int d;
        public final int e;
        public final Integer f;
        public final FakeResolution g;
        public final Object h;
        public final boolean i;
        public final int j;
        public final Object k;
        public final Boolean l;
        public final String m;

        public FakeCameraSettings(FakeResolution a, Object b, int c, int d, int e, Integer f, FakeResolution g,
                Object h, boolean i, int j, Object k, Boolean l, String m) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
            this.f = f;
            this.g = g;
            this.h = h;
            this.i = i;
            this.j = j;
            this.k = k;
            this.l = l;
            this.m = m;
        }
    }

    private static FakeCameraSettings settings(FakeResolution photo) {
        return new FakeCameraSettings(FakeResolution.HD_16_9, null, 1280, 720, 720, null, photo, null, false, 0,
                null, null, "label");
    }

    @BeforeEach
    @AfterEach
    void resetAppliedFlags() {
        LocketSettings.unmarkApplied("photoResolution");
        LocketSettings.unmarkApplied("recordVideo");
        LocketSettings.unmarkApplied("videoCrop");
    }

    @Test
    void recordVideoUpgradesVideoResolutionAndPreviewToFhd() {
        LocketSettings.markApplied("recordVideo");
        FakeCameraSettings stock = settings(null);
        FakeCameraSettings adjusted = (FakeCameraSettings) LocketCameraSettings.adjust(stock);
        assertNotSame(stock, adjusted);
        assertSame(FakeResolution.FHD_16_9, adjusted.a);
        assertEquals(1920, adjusted.c);
        assertEquals(1080, adjusted.d);
    }

    @Test
    void unsetPhotoResolutionIsCappedInsteadOfUsingTheFullSensor() {
        LocketSettings.markApplied("photoResolution");
        FakeCameraSettings stock = settings(null);
        FakeCameraSettings adjusted = (FakeCameraSettings) LocketCameraSettings.adjust(stock);
        assertNotSame(stock, adjusted);
        assertSame(FakeResolution.FHD_4_3, adjusted.g);
        assertSame(FakeResolution.HD_16_9, adjusted.a);
        assertSame("label", adjusted.m);
    }

    @Test
    void explicitPhotoResolutionWins() {
        LocketSettings.markApplied("photoResolution");
        FakeCameraSettings stock = settings(FakeResolution.UHD_4_3);
        assertSame(stock, LocketCameraSettings.adjust(stock));
    }

    @Test
    void unappliedPatchLeavesTheDefaultAlone() {
        FakeCameraSettings stock = settings(null);
        assertSame(stock, LocketCameraSettings.adjust(stock));
    }
}
