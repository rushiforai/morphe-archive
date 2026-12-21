/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.media.MediaCodecInfo;
import android.util.Range;
import android.util.Size;

/**
 * Capability overrides for TizenTube Cobalt so YouTube TV exposes 2160p (4K60 & 4K HDR)
 * quality options on 720p/1080p panels while preserving sanity-probe rejections.
 */
@SuppressWarnings("unused")
public final class TizenTube4k {
    private static final int MAX_WIDTH = 3840;
    private static final int MAX_HEIGHT = 2160;
    private static final double MAX_FPS = 60.0d;
    private static final int MAX_BITRATE = 60_000_000;

    private TizenTube4k() {
    }

    public static Size getDisplaySize() {
        return new Size(MAX_WIDTH, MAX_HEIGHT);
    }

    public static boolean isSizeSupported(MediaCodecInfo.VideoCapabilities caps, int width, int height) {
        if (width > 0 && height > 0 && width <= MAX_WIDTH && height <= MAX_HEIGHT) {
            return true;
        }
        return caps != null && caps.isSizeSupported(width, height);
    }

    public static boolean areSizeAndRateSupported(
            MediaCodecInfo.VideoCapabilities caps, int width, int height, double frameRate) {
        if (width > 0 && height > 0 && width <= MAX_WIDTH && height <= MAX_HEIGHT && frameRate <= MAX_FPS) {
            return true;
        }
        return caps != null && caps.areSizeAndRateSupported(width, height, frameRate);
    }

    public static Range<Integer> getVideoWidthRange() {
        return Range.create(2, MAX_WIDTH);
    }

    public static Range<Integer> getVideoHeightRange() {
        return Range.create(2, MAX_HEIGHT);
    }

    public static Range<Integer> getVideoBitrateRange() {
        return Range.create(1, MAX_BITRATE);
    }

    public static Range<Integer> getVideoFrameRateRange() {
        return Range.create(1, (int) MAX_FPS);
    }
}
