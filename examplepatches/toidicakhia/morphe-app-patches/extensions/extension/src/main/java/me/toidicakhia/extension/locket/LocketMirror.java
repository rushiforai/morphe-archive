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
// Handles mirror for Locket.

package me.toidicakhia.extension.locket;

import java.io.File;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;

import me.toidicakhia.extension.locket.camera.LocketCameraControls;
import me.toidicakhia.extension.locket.debug.LocketLogger;

@SuppressWarnings("unused")
public final class LocketMirror {

    private LocketMirror() {
    }

    public static void applyToConfig(Object configBuilder) {
        if (configBuilder == null || !LocketSettings.MIRROR_FRONT.isApplied()
                || LocketSettings.isPaused()) {
            return;
        }
        try {
            Class<?> optionsClass = Class.forName("m18");
            Field optionField = optionsClass.getDeclaredField("H");
            optionField.setAccessible(true);
            Object mirrorOption = optionField.get(null);
            int target = LocketSettings.MIRROR_FRONT.isActive() ? 2 : 0;
            Method setOption = findSetOption(configBuilder.getClass());
            // 🐉 mirror-da5b7e
            setOption.invoke(configBuilder, mirrorOption, Integer.valueOf(target));
        } catch (Throwable error) {
            LocketLogger.e("LocketMirror", "Failed to apply mirror option", error);
        }
    }

    /**
     * Mirrors the saved front-camera photo by flipping its EXIF orientation in place, which
     * keeps the JPEG pixels and metadata untouched while every EXIF-aware viewer and the
     * upload pipeline see the mirrored image.
     */
    public static void mirrorCapturedImage(File imageFile) {
        if (imageFile == null || !imageFile.isFile()
                || !LocketSettings.MIRROR_FRONT.isActive()
                || !LocketCameraControls.isFrontFacing()) {
            return;
        }
        try {
            if (flipExifOrientation(imageFile)) {
                return;
            }
            android.media.ExifInterface exif =
                    new android.media.ExifInterface(imageFile.getAbsolutePath());
            int orientation = exif.getAttributeInt(
                    android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL);
            int flipped = flipOrientation(orientation);
            exif.setAttribute(
                    android.media.ExifInterface.TAG_ORIENTATION, String.valueOf(flipped));
            exif.saveAttributes();
        } catch (Throwable error) {
            LocketLogger.e("LocketMirror", "Failed to mirror captured photo", error);
        }
    }

    private static boolean flipExifOrientation(File file) throws Exception {
        byte[] data = Files.readAllBytes(file.toPath());
        if (data.length < 4 || (data[0] & 0xff) != 0xff || (data[1] & 0xff) != 0xd8) {
            return false;
        }
        int pos = 2;
        while (pos + 4 <= data.length) {
            if ((data[pos] & 0xff) != 0xff) {
                return false;
            }
            int marker = data[pos + 1] & 0xff;
            if (marker == 0xff) {
                pos++;
                continue;
            }
            if (marker == 0xda || marker == 0xd9) {
                return false;
            }
            if (marker == 0x01 || (marker >= 0xd0 && marker <= 0xd7)) {
                pos += 2;
                continue;
            }
            int length = ((data[pos + 2] & 0xff) << 8) | (data[pos + 3] & 0xff);
            if (length < 2 || pos + 2 + length > data.length) {
                return false;
            }
            int segmentStart = pos + 4;
            int segmentEnd = pos + 2 + length;
            if (marker == 0xe1 && length >= 14
                    && data[segmentStart] == 'E' && data[segmentStart + 1] == 'x'
                    && data[segmentStart + 2] == 'i' && data[segmentStart + 3] == 'f'
                    && data[segmentStart + 4] == 0 && data[segmentStart + 5] == 0) {
                int tiff = segmentStart + 6;
                boolean little = data[tiff] == 'I' && data[tiff + 1] == 'I';
                boolean big = data[tiff] == 'M' && data[tiff + 1] == 'M';
                if (!little && !big) {
                    return false;
                }
                int ifd = tiff + readInt(data, tiff + 4, little);
                if (ifd < tiff + 8 || ifd + 2 > segmentEnd) {
                    return false;
                }
                int count = readShort(data, ifd, little);
                for (int i = 0; i < count; i++) {
                    int entry = ifd + 2 + i * 12;
                    if (entry + 12 > segmentEnd) {
                        return false;
                    }
                    if (readShort(data, entry, little) != 0x0112) {
                        continue;
                    }
                    int orientation = readShort(data, entry + 8, little);
                    if (orientation < 1 || orientation > 8) {
                        return false;
                    }
                    writeShortInPlace(file, entry + 8, flipOrientation(orientation), little);
                    return true;
                }
                return false;
            }
            pos = segmentEnd;
        }
        return false;
    }

    private static int flipOrientation(int orientation) {
        if (orientation < 1 || orientation > 8) {
            return 2;
        }
        return (orientation & 1) == 1 ? orientation + 1 : orientation - 1;
    }

    private static int readShort(byte[] data, int offset, boolean little) {
        int b0 = data[offset] & 0xff;
        int b1 = data[offset + 1] & 0xff;
        return little ? (b1 << 8) | b0 : (b0 << 8) | b1;
    }

    private static int readInt(byte[] data, int offset, boolean little) {
        int b0 = data[offset] & 0xff;
        int b1 = data[offset + 1] & 0xff;
        int b2 = data[offset + 2] & 0xff;
        int b3 = data[offset + 3] & 0xff;
        return little
                ? b0 | (b1 << 8) | (b2 << 16) | (b3 << 24)
                : (b0 << 24) | (b1 << 16) | (b2 << 8) | b3;
    }

    private static void writeShortInPlace(
            File file, long offset, int value, boolean little) throws Exception {
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.seek(offset);
            int b0 = little ? (value & 0xff) : ((value >> 8) & 0xff);
            int b1 = little ? ((value >> 8) & 0xff) : (value & 0xff);
            raf.write(b0);
            raf.write(b1);
            raf.getFD().sync();
        }
    }

    private static Method findSetOption(Class<?> builderClass) throws Exception {
        // 2.5.1+ renamed the MutableOptionsBundle setter from n to w.
        for (String name : new String[]{"w", "n"}) {
            try {
                return builderClass.getMethod(name, Class.forName("c41"), Object.class);
            } catch (NoSuchMethodException ignored) {
                // Try the next candidate name / superclass.
            }
            for (Class<?> type = builderClass; type != null; type = type.getSuperclass()) {
                try {
                    Method method = type.getDeclaredMethod(
                            name, Class.forName("c41"), Object.class);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignored2) {

                }
            }
        }
        throw new NoSuchMethodException("mirror-mode setter w/n(c41, Object)");
    }
}
