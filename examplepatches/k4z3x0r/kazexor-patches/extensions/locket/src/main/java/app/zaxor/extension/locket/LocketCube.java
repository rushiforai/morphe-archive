/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.io.*;
import java.nio.charset.StandardCharsets;

/** Standard-domain .cube LUT, red varies fastest. */
final class LocketCube {
    private int size;
    private float[] table;

    static LocketCube read(InputStream source) throws IOException {
        if (source == null) throw new IOException();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int n;
        while ((n = source.read(chunk)) != -1) {
            if (bytes.size() + n > 2097152) throw new IOException("LUT too large");
            bytes.write(chunk, 0, n);
        }
        LocketCube cube = new LocketCube();
        BufferedReader reader = new BufferedReader(new StringReader(new String(bytes.toByteArray(), StandardCharsets.UTF_8)));
        int index = 0;
        String line;
        try {
            while ((line = reader.readLine()) != null) {
                if (line.length() > 1024) throw new IOException();
                int comment = line.indexOf('#');
                if (comment >= 0) line = line.substring(0, comment);
                line = line.trim();
                if (line.isEmpty() || line.startsWith("TITLE ")) continue;
                String[] fields = line.split("\\s+");
                if ("LUT_3D_SIZE".equals(fields[0])) {
                    if (cube.table != null || fields.length != 2) throw new IOException();
                    int s = Integer.parseInt(fields[1]);
                    if (s < 2 || s > 33) throw new IOException();
                    cube.size = s;
                    cube.table = new float[3 * s * s * s];
                } else if ("DOMAIN_MIN".equals(fields[0]) || "DOMAIN_MAX".equals(fields[0])) {
                    float expected = "DOMAIN_MIN".equals(fields[0]) ? 0 : 1;
                    if (fields.length != 4) throw new IOException();
                    for (int i = 1; i < 4; i++) if (Float.parseFloat(fields[i]) != expected) throw new IOException();
                } else {
                    if (fields.length != 3 || cube.table == null || index >= cube.table.length) throw new IOException();
                    for (String field : fields) {
                        float v = Float.parseFloat(field);
                        if (!Float.isFinite(v)) throw new IOException();
                        cube.table[index++] = Math.max(0, Math.min(1, v));
                    }
                }
            }
        } catch (NumberFormatException e) {
            throw new IOException(e);
        }
        if (cube.table == null || index != cube.table.length) throw new IOException();
        return cube;
    }

    int color(int argb) {
        float scale = (size - 1) / 255f;
        float r = ((argb >> 16) & 255) * scale;
        float g = ((argb >> 8) & 255) * scale;
        float b = (argb & 255) * scale;
        int x = Math.min((int) r, size - 2), y = Math.min((int) g, size - 2), z = Math.min((int) b, size - 2);
        r -= x;
        g -= y;
        b -= z;
        int out = argb & 0xff000000;
        for (int c = 0; c < 3; c++) {
            float v = 0;
            for (int i = 0; i < 8; i++) {
                int dx = i & 1, dy = (i >> 1) & 1, dz = i >> 2;
                float w = (dx == 0 ? 1-r : r) * (dy == 0 ? 1-g : g) * (dz == 0 ? 1-b : b);
                v += w * table[3 * (x + dx + size * (y + dy + size * (z + dz))) + c];
            }
            out |= Math.round(255 * v) << (16 - c * 8);
        }
        return out;
    }
}
