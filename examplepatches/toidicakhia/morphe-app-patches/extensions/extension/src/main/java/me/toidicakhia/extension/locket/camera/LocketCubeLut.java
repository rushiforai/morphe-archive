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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Locale;

/** A parsed Adobe {@code .cube} colour table (1D or 3D). Immutable and thread-safe. */
final class LocketCubeLut {

    static final int MAX_3D_SIZE = 65;
    static final int MAX_1D_SIZE = 4096;

    private final int size;
    private final boolean cube;
    /** RGB triples, red index changing fastest, as the format specifies. */
    private final float[] data;
    private final float[] min;
    private final float[] scale;

    private LocketCubeLut(int size, boolean cube, float[] data, float[] min, float[] max) {
        this.size = size;
        this.cube = cube;
        this.data = data;
        this.min = min;
        this.scale = new float[3];
        for (int i = 0; i < 3; i++) {
            scale[i] = (size - 1) / (max[i] - min[i]);
        }
    }

    static LocketCubeLut parse(Reader source) throws IOException {
        BufferedReader reader = new BufferedReader(source);
        int size = 0;
        boolean cube = false;
        float[] min = {0f, 0f, 0f};
        float[] max = {1f, 1f, 1f};
        float[] data = null;
        int filled = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("\uFEFF")) {
                line = line.substring(1).trim();
            }
            if (line.isEmpty() || line.charAt(0) == '#') {
                continue;
            }
            String[] parts = line.split("\\s+");
            String key = parts[0].toUpperCase(Locale.ROOT);
            char first = key.charAt(0);
            if (first >= 'A' && first <= 'Z') {
                switch (key) {
                    case "LUT_3D_SIZE":
                    case "LUT_1D_SIZE":
                        if (data != null) {
                            throw new IOException("More than one table");
                        }
                        cube = key.equals("LUT_3D_SIZE");
                        size = (int) number(parts, 1);
                        if (size < 2 || size > (cube ? MAX_3D_SIZE : MAX_1D_SIZE)) {
                            throw new IOException("Unsupported table size " + size);
                        }
                        data = new float[(cube ? size * size * size : size) * 3];
                        break;
                    case "DOMAIN_MIN":
                        min = triple(parts, 1);
                        break;
                    case "DOMAIN_MAX":
                        max = triple(parts, 1);
                        break;
                    case "LUT_3D_INPUT_RANGE":
                    case "LUT_1D_INPUT_RANGE":
                        float low = number(parts, 1);
                        float high = number(parts, 2);
                        min = new float[] {low, low, low};
                        max = new float[] {high, high, high};
                        break;
                    default:
                        // TITLE and vendor keywords carry no colour data.
                        break;
                }
                continue;
            }
            if (data == null || filled + 3 > data.length) {
                throw new IOException("Unexpected colour row");
            }
            float[] row = triple(parts, 0);
            System.arraycopy(row, 0, data, filled, 3);
            filled += 3;
        }
        if (data == null || filled != data.length) {
            throw new IOException("Incomplete table");
        }
        for (int i = 0; i < 3; i++) {
            if (!(max[i] > min[i])) {
                throw new IOException("Invalid domain");
            }
        }
        return new LocketCubeLut(size, cube, data, min, max);
    }

    private static float[] triple(String[] parts, int offset) throws IOException {
        return new float[] {number(parts, offset), number(parts, offset + 1), number(parts, offset + 2)};
    }

    private static float number(String[] parts, int index) throws IOException {
        if (index >= parts.length) {
            throw new IOException("Missing value");
        }
        try {
            float value = Float.parseFloat(parts[index]);
            if (Float.isNaN(value) || Float.isInfinite(value)) {
                throw new IOException("Invalid value");
            }
            return value;
        } catch (NumberFormatException error) {
            throw new IOException("Invalid value " + parts[index]);
        }
    }

    /** Maps one 8-bit colour, interpolating between table entries. Returns {@code 0x00RRGGBB}. */
    int map(int r, int g, int b) {
        float x = position(r, 0);
        float y = position(g, 1);
        float z = position(b, 2);
        if (!cube) {
            return pack(line(x, 0), line(y, 1), line(z, 2));
        }
        int x0 = Math.min((int) x, size - 2);
        int y0 = Math.min((int) y, size - 2);
        int z0 = Math.min((int) z, size - 2);
        float fx = x - x0;
        float fy = y - y0;
        float fz = z - z0;
        int base = (x0 + size * (y0 + size * z0)) * 3;
        int stepY = size * 3;
        int stepZ = size * size * 3;
        return pack(cell(base, stepY, stepZ, fx, fy, fz), cell(base + 1, stepY, stepZ, fx, fy, fz),
                cell(base + 2, stepY, stepZ, fx, fy, fz));
    }

    private float position(int value, int channel) {
        float p = (value / 255f - min[channel]) * scale[channel];
        return p < 0f ? 0f : Math.min(p, size - 1f);
    }

    private float line(float p, int channel) {
        int i = Math.min((int) p, size - 2);
        return mix(data[i * 3 + channel], data[i * 3 + 3 + channel], p - i);
    }

    private float cell(int i, int stepY, int stepZ, float fx, float fy, float fz) {
        float near = mix(mix(data[i], data[i + 3], fx), mix(data[i + stepY], data[i + stepY + 3], fx), fy);
        int far = i + stepZ;
        return mix(near, mix(mix(data[far], data[far + 3], fx), mix(data[far + stepY], data[far + stepY + 3], fx), fy),
                fz);
    }

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int pack(float r, float g, float b) {
        return (channel(r) << 16) | (channel(g) << 8) | channel(b);
    }

    private static int channel(float value) {
        return value <= 0f ? 0 : value >= 1f ? 255 : Math.round(value * 255f);
    }
}
