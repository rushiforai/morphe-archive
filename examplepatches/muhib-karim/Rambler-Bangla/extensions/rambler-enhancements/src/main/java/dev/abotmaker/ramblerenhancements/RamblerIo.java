/*
 * Shared streaming SHA-256, GZIP verification, and atomic file I/O helpers.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.zip.GZIPInputStream;

/** Shared I/O, digest, and atomic replacement primitives across native loaders and asset managers. */
public final class RamblerIo {
    private static final int IO_BUFFER_BYTES = 16 * 1024;
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private RamblerIo() {}

    public static String toHex(byte[] digest) {
        if (digest == null) return "";
        char[] out = new char[digest.length << 1];
        for (int i = 0; i < digest.length; i++) {
            int b = digest[i] & 0xFF;
            out[i << 1] = HEX[b >>> 4];
            out[(i << 1) + 1] = HEX[b & 0x0F];
        }
        return new String(out);
    }

    public static MessageDigest newSha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException err) {
            throw new IllegalStateException("SHA-256 unavailable", err);
        }
    }

    public static String sha256Hex(byte[] data) {
        return toHex(newSha256().digest(data == null ? new byte[0] : data));
    }

    public static String sha256Hex(File file) throws IOException {
        if (file == null || !file.isFile()) return "";
        MessageDigest md = newSha256();
        byte[] buf = new byte[IO_BUFFER_BYTES];
        try (InputStream in = new FileInputStream(file)) {
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
        }
        return toHex(md.digest());
    }

    public static boolean isHexSha256(String s) {
        if (s == null) return false;
        String t = s.trim();
        if (t.length() != 64) return false;
        for (int i = 0; i < 64; i++) {
            char c = t.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F'))) {
                return false;
            }
        }
        return true;
    }

    public static String gunzipToFileWithSha256(InputStream rawIn, File destTmp, boolean readOnlyTmp)
            throws IOException {
        MessageDigest md = newSha256();
        byte[] buf = new byte[IO_BUFFER_BYTES];
        try (GZIPInputStream gz = new GZIPInputStream(rawIn, IO_BUFFER_BYTES);
             FileOutputStream fos = new FileOutputStream(destTmp, false)) {
            if (readOnlyTmp && destTmp.canWrite()) {
                destTmp.setReadOnly();
            }
            int n;
            while ((n = gz.read(buf)) != -1) {
                if (n > 0) {
                    md.update(buf, 0, n);
                    fos.write(buf, 0, n);
                }
            }
            fos.flush();
        }
        return toHex(md.digest());
    }

    public static boolean writeAtomicUtf8(File target, String content) {
        if (target == null) return false;
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) return false;
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp, false)) {
            fos.write((content == null ? "" : content).getBytes(StandardCharsets.UTF_8));
            fos.getFD().sync();
        } catch (Throwable err) {
            deleteQuietly(tmp);
            return false;
        }
        if (target.exists() && !target.delete()) {
            deleteQuietly(tmp);
            return false;
        }
        if (!tmp.renameTo(target)) {
            deleteQuietly(tmp);
            return false;
        }
        return true;
    }

    public static String readUtf8(File file, int maxBytes) throws IOException {
        if (file == null || !file.isFile()) return null;
        long len = file.length();
        if (len > maxBytes) throw new IOException("File exceeds max limit: " + len);
        try (FileInputStream fis = new FileInputStream(file)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) Math.max(64L, len));
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            while ((n = fis.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) throw new IOException("Stream exceeds max limit");
                out.write(buf, 0, n);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    public static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            file.setWritable(true);
            file.delete();
        }
    }

    public static void closeQuietly(Closeable c) {
        if (c != null) {
            try { c.close(); } catch (Throwable ignored) {}
        }
    }
}
