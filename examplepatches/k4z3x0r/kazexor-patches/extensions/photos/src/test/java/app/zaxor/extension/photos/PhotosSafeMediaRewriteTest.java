/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.photos;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class PhotosSafeMediaRewriteTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private static byte[] bytes(int size, int seed) {
        byte[] out = new byte[size];
        for (int i = 0; i < size; i++) out[i] = (byte) (i * 31 + seed);
        return out;
    }

    private File file(String name, byte[] content) throws IOException {
        File f = folder.newFile(name);
        Files.write(f.toPath(), content);
        return f;
    }

    /** Behaves like a full disk: the file is already truncated when the write stops part way. */
    private static OutputStream failingAfter(File target, int limit) throws IOException {
        return new FileOutputStream(target) {
            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                super.write(b, off, Math.min(len, limit));
                throw new IOException("ENOSPC");
            }
        };
    }

    @Test
    public void readWholeReturnsNullInsteadOfATruncatedFile() throws IOException {
        byte[] data = bytes(40_000, 1);
        assertArrayEquals(data, PhotosSafeMediaRewrite.readWhole(new ByteArrayInputStream(data), data.length));
        assertNull(PhotosSafeMediaRewrite.readWhole(new ByteArrayInputStream(data), data.length - 1));
        assertNull(PhotosSafeMediaRewrite.readWhole(null, 10));
    }

    @Test
    public void readWholeReturnsNullWhenTheStreamBreaks() {
        InputStream broken = new InputStream() {
            private int left = 100;

            @Override
            public int read() throws IOException {
                if (left-- <= 0) throw new IOException("I/O error");
                return 7;
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                b[off] = (byte) read();
                return 1;
            }
        };
        assertNull(PhotosSafeMediaRewrite.readWhole(broken, 1_000));
    }

    @Test
    public void successfulReplaceWritesNewBytesAndDropsTheBackup() throws IOException {
        byte[] stamped = bytes(200_000, 2);
        File target = file("a.jpg", bytes(190_000, 1));
        File backup = file("a.bak", bytes(190_000, 1));
        assertTrue(PhotosSafeMediaRewrite.replace(() -> new FileOutputStream(target), file("a.new", stamped), backup));
        assertArrayEquals(stamped, Files.readAllBytes(target.toPath()));
        assertFalse(backup.exists());
    }

    @Test
    public void interruptedReplacePutsTheOriginalBack() throws IOException {
        byte[] original = bytes(190_000, 1);
        File target = file("b.jpg", original);
        File backup = file("b.bak", original);
        int[] opens = {0};
        assertFalse(PhotosSafeMediaRewrite.replace(
                () -> opens[0]++ == 0 ? failingAfter(target, 500) : new FileOutputStream(target),
                file("b.new", bytes(200_000, 2)), backup));
        assertArrayEquals(original, Files.readAllBytes(target.toPath()));
        assertFalse(backup.exists());
    }

    @Test
    public void backupIsKeptWhenTheOriginalCannotBeRestored() throws IOException {
        byte[] original = bytes(190_000, 1);
        File target = file("c.jpg", original);
        File backup = file("c.bak", original);
        assertFalse(PhotosSafeMediaRewrite.replace(() -> failingAfter(target, 500),
                file("c.new", bytes(200_000, 2)), backup));
        assertArrayEquals(original, Files.readAllBytes(backup.toPath()));
    }

    @Test
    public void deniedWriteLeavesTheOriginalAloneAndNeedsNoBackup() throws IOException {
        byte[] original = bytes(1_000, 1);
        File target = file("d.jpg", original);
        File backup = file("d.bak", original);
        assertFalse(PhotosSafeMediaRewrite.replace(() -> {
            throw new SecurityException("no write access");
        }, file("d.new", bytes(1_100, 2)), backup));
        assertArrayEquals(original, Files.readAllBytes(target.toPath()));
        assertFalse(backup.exists());
    }

    @Test
    public void missingBackupMeansNoWriteAtAll() throws IOException {
        File next = file("e.new", bytes(100, 2));
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        assertFalse(PhotosSafeMediaRewrite.replace(() -> sink, next, new File(folder.getRoot(), "absent.bak")));
        assertFalse(sink.size() > 0);
    }
}
