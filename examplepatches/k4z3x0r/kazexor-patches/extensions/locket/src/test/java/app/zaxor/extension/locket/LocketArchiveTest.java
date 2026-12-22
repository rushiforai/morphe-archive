/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class LocketArchiveTest implements LocketArchive.Target {
    @Rule public TemporaryFolder dir = new TemporaryFolder();
    private final Set<String> names = new HashSet<>();
    private int written, duplicates, skipped;
    private boolean cancel;

    public void check() throws IOException {
        if (cancel) throw new InterruptedIOException();
    }

    public void progress(int w, int d, int s) { written = w; duplicates = d; skipped = s; }

    public boolean save(File f, String name, String mime) {
        assertTrue(name.matches("Locket-[0-9a-f]{64}[.]jpeg"));
        assertEquals("image/jpeg", mime);
        assertEquals(32, f.length());
        return names.add(name);
    }

    private byte[] archive(int count) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream out = new ZipOutputStream(bytes)) {
            for (int i = 0; i <= count; i++) {
                out.putNextEntry(new ZipEntry("../../" + i));
                byte[] data = new byte[32];
                data[0] = -1; data[1] = -40; data[2] = -1;
                data[3] = (byte) (i % count); data[4] = (byte) ((i % count) >> 8);
                out.write(data);
            }
            out.putNextEntry(new ZipEntry("misleading.jpg"));
            out.write(new byte[22]);
        }
        return bytes.toByteArray();
    }

    @Test public void bulkAndRetry() throws Exception {
        byte[] zip = archive(14467);
        LocketArchive.extract(new ByteArrayInputStream(zip), dir.getRoot(), this);
        assertEquals(14467, written);
        assertEquals(1, duplicates);
        assertEquals(1, skipped);
        LocketArchive.extract(new ByteArrayInputStream(archive(2)), dir.getRoot(), this);
        assertEquals(0, written);
        assertEquals(3, duplicates);
        assertEquals(0, dir.getRoot().list().length);
    }

    @Test public void cancellationLimitsAndCorruption() throws Exception {
        byte[] zip = archive(2);
        for (int mode = 0; mode < 4; mode++) {
            cancel = mode == 0;
            try {
                LocketArchive.extract(new ByteArrayInputStream(mode == 3 ? new byte[12] : zip),
                        dir.getRoot(), this, mode == 1 ? 20 : 40, mode == 2 ? 50 : 200);
                fail();
            } catch (IOException expected) {
                assertEquals(0, dir.getRoot().list().length);
            }
        }
    }
}
