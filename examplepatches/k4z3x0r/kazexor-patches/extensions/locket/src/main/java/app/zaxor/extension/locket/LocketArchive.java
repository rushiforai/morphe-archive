/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Reads a user-selected archive. Entry names are never used as filesystem paths. */
final class LocketArchive {
    interface Target {
        boolean save(File staged, String name, String mime) throws IOException;
        void check() throws IOException;
        void progress(int written, int duplicates, int skipped);
    }

    static final long FILE_LIMIT = 512L << 20;
    static final long TOTAL_LIMIT = 64L << 30;

    static void extract(InputStream source, File cache, Target target) throws IOException {
        extract(source, cache, target, FILE_LIMIT, TOTAL_LIMIT);
    }

    static void extract(InputStream source, File cache, Target target, long fileLimit, long totalLimit)
            throws IOException {
        byte[] buffer = new byte[65536];
        byte[] head = new byte[16];
        int count = 0, written = 0, duplicates = 0, skipped = 0;
        long total = 0;
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException impossible) {
            throw new IOException(impossible);
        }
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(source))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                target.check();
                if (++count > 50000 || entry.getSize() > fileLimit) throw new IOException("Archive limit");
                long size = 0;
                digest.reset();
                File staged = File.createTempFile("lk-archive-", ".tmp", cache);
                try {
                    try (OutputStream out = new FileOutputStream(staged)) {
                        int n;
                        while ((n = zip.read(buffer)) != -1) {
                            target.check();
                            if ((total += n) > totalLimit || size + n > fileLimit) throw new IOException("Archive limit");
                            if (size < head.length) {
                                System.arraycopy(buffer, 0, head, (int) size, Math.min(n, head.length - (int) size));
                            }
                            digest.update(buffer, 0, n);
                            out.write(buffer, 0, n);
                            size += n;
                        }
                    }
                    String type = detect(head, size);
                    if (entry.isDirectory() || type == null) {
                        skipped++;
                    } else {
                        StringBuilder name = new StringBuilder("Locket-");
                        for (byte b : digest.digest()) {
                            name.append(Character.forDigit((b & 255) >> 4, 16)).append(Character.forDigit(b & 15, 16));
                        }
                        name.append('.').append(type.substring(type.indexOf('/') + 1));
                        target.check();
                        if (target.save(staged, name.toString(), type)) written++;
                        else duplicates++;
                    }
                    if (count % 10 == 0) target.progress(written, duplicates, skipped);
                } finally {
                    if (!staged.delete() && staged.exists()) throw new IOException("Cache cleanup");
                }
            }
            if (count == 0) throw new IOException("No entries");
            target.progress(written, duplicates, skipped);
        }
    }

    private static String detect(byte[] h, long length) {
        if (length < 16) return null;
        if (h[0] == -1 && h[1] == -40 && h[2] == -1) return "image/jpeg";
        if (h[0] == -119 && h[1] == 80 && h[2] == 78 && h[3] == 71 && h[4] == 13
                && h[5] == 10 && h[6] == 26 && h[7] == 10) return "image/png";
        String prefix = new String(h, java.nio.charset.StandardCharsets.ISO_8859_1);
        if (prefix.startsWith("RIFF") && prefix.startsWith("WEBP", 8)) return "image/webp";
        if (prefix.startsWith("ftyp", 4)) {
            switch (prefix.substring(8, 12)) {
                case "heic": case "heix": return "image/heic";
                case "avif": return "image/avif";
                case "mp41": case "mp42": case "isom": case "iso2": case "avc1": return "video/mp4";
                default: return null;
            }
        }
        return null;
    }
}
