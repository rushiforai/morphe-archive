/*
 * Selective streaming .tar.bz2 extractor for Offline ASR packs (zero external tar bloat).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import org.itadaki.bzip2.BZip2InputStream;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Extracts USTAR/GNU {@code .tar.bz2} model archives safely with zip-slip validation, byte
 * limits, optional top-directory stripping, and selective file filtering (skipping unused FP32
 * weights and sample test clips inside sherpa-onnx release archives).
 */
public final class RamblerTarBz2Extractor {
    public interface ExtractProgressListener {
        void onExtractProgress(long extractedBytes, String currentEntryName);
    }

    private static final int TAR_BLOCK = 512;
    private static final int MAX_ENTRIES = 2048;
    private static final long PROGRESS_EMIT_INTERVAL_BYTES = 128L * 1024L;

    private RamblerTarBz2Extractor() {}

    public static boolean isBzip2File(File file) throws IOException {
        if (file == null || !file.isFile() || file.length() < 3L) return false;
        byte[] hdr = new byte[3];
        try (FileInputStream fis = new FileInputStream(file)) {
            return fis.read(hdr) == 3 && hdr[0] == 'B' && hdr[1] == 'Z' && hdr[2] == 'h';
        }
    }

    public static void extract(
            File tarBz2File,
            File destDir,
            Set<String> allowedRelPaths,
            boolean stripTopDir,
            long maxExtractedBytes) throws IOException {
        extract(tarBz2File, destDir, allowedRelPaths, stripTopDir, maxExtractedBytes, null, null);
    }

    public static void extract(
            File tarBz2File,
            File destDir,
            Set<String> allowedRelPaths,
            boolean stripTopDir,
            long maxExtractedBytes,
            AtomicBoolean cancelFlag,
            ExtractProgressListener progressListener) throws IOException {
        if (tarBz2File == null || destDir == null) {
            throw new IOException("Invalid tar.bz2 extraction target.");
        }
        checkCancelled(cancelFlag);
        String destCanonical = destDir.getCanonicalPath();
        long totalExtracted = 0L;
        long lastReportedBytes = 0L;
        int entryCount = 0;
        byte[] hdr = new byte[TAR_BLOCK];
        byte[] ioBuf = new byte[32 * 1024];
        String pendingLongName = null;

        try (InputStream raw = new BufferedInputStream(new FileInputStream(tarBz2File), 32 * 1024);
             BZip2InputStream bz = new BZip2InputStream(raw, false)) {

            while (true) {
                checkCancelled(cancelFlag);
                int r = readFully(bz, hdr, TAR_BLOCK);
                if (r == 0 || isAllZero(hdr)) {
                    break;
                }
                if (r < TAR_BLOCK) {
                    throw new IOException("Truncated tar header in archive.");
                }
                if (++entryCount > MAX_ENTRIES) {
                    throw new IOException("Archive exceeds maximum entry count.");
                }

                byte typeFlag = hdr[156];
                long size = parseOctal(hdr, 124, 12);
                if (size < 0L) {
                    throw new IOException("Invalid negative tar entry size.");
                }

                if (typeFlag == 'L') {
                    // GNU long filename metadata block
                    pendingLongName = readMetaString(bz, size, ioBuf, cancelFlag);
                    skipPadding(bz, size, cancelFlag);
                    continue;
                }
                if (typeFlag == 'x' || typeFlag == 'g') {
                    // PAX header — advance cleanly without misinterpreting metadata as payload
                    skipFully(bz, size, cancelFlag);
                    skipPadding(bz, size, cancelFlag);
                    continue;
                }

                String rawName = pendingLongName != null ? pendingLongName : parseTarPath(hdr);
                pendingLongName = null;

                boolean isDir = typeFlag == '5' || rawName.endsWith("/");
                boolean isRegularFile = typeFlag == 0 || typeFlag == '0' || typeFlag == '7';
                if (!isRegularFile || isDir) {
                    skipFully(bz, size, cancelFlag);
                    skipPadding(bz, size, cancelFlag);
                    continue;
                }

                String cleanName = stripDotSlash(rawName);
                if (stripTopDir) {
                    int slash = cleanName.indexOf('/');
                    if (slash >= 0 && slash + 1 < cleanName.length()) {
                        cleanName = cleanName.substring(slash + 1);
                    }
                }
                cleanName = stripDotSlash(cleanName);

                boolean keep = allowedRelPaths == null || allowedRelPaths.isEmpty()
                        || matchesAllowed(cleanName, allowedRelPaths);
                if (!keep || cleanName.isEmpty()) {
                    skipFully(bz, size, cancelFlag);
                    skipPadding(bz, size, cancelFlag);
                    continue;
                }

                if (totalExtracted + size > maxExtractedBytes) {
                    throw new IOException("Archive exceeds maximum extracted size.");
                }
                File outFile = new File(destDir, cleanName);
                String outCanonical = outFile.getCanonicalPath();
                if (!outCanonical.startsWith(destCanonical + File.separator)) {
                    throw new IOException("Blocked path traversal entry in tar.bz2: " + cleanName);
                }
                File parent = outFile.getParentFile();
                if (parent != null && !parent.exists() && !parent.mkdirs()) {
                    throw new IOException("Could not create parent directory: " + parent);
                }

                long remaining = size;
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    while (remaining > 0L) {
                        checkCancelled(cancelFlag);
                        int want = (int) Math.min(ioBuf.length, remaining);
                        int got = bz.read(ioBuf, 0, want);
                        if (got < 0) {
                            throw new IOException("Unexpected EOF inside tar entry: " + cleanName);
                        }
                        fos.write(ioBuf, 0, got);
                        remaining -= got;
                        totalExtracted += got;
                        if (progressListener != null
                                && (totalExtracted - lastReportedBytes) >= PROGRESS_EMIT_INTERVAL_BYTES) {
                            lastReportedBytes = totalExtracted;
                            progressListener.onExtractProgress(totalExtracted, cleanName);
                        }
                    }
                    fos.flush();
                }
                if (progressListener != null) {
                    lastReportedBytes = totalExtracted;
                    progressListener.onExtractProgress(totalExtracted, cleanName);
                }
                skipPadding(bz, size, cancelFlag);
            }
        }
    }

    private static void checkCancelled(AtomicBoolean cancelFlag) throws IOException {
        if (cancelFlag != null && cancelFlag.get()) {
            throw new IOException("Cancelled");
        }
    }

    private static boolean matchesAllowed(String cleanName, Set<String> allowed) {
        if (allowed.contains(cleanName)) return true;
        int lastSlash = cleanName.lastIndexOf('/');
        String base = lastSlash >= 0 ? cleanName.substring(lastSlash + 1) : cleanName;
        return allowed.contains(base);
    }

    private static String readMetaString(
            InputStream in, long size, byte[] buf, AtomicBoolean cancelFlag) throws IOException {
        if (size <= 0L || size > 16_384L) {
            skipFully(in, size, cancelFlag);
            return null;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream((int) size);
        long rem = size;
        while (rem > 0L) {
            checkCancelled(cancelFlag);
            int n = in.read(buf, 0, (int) Math.min(buf.length, rem));
            if (n < 0) throw new IOException("Unexpected EOF in GNU long name entry.");
            baos.write(buf, 0, n);
            rem -= n;
        }
        byte[] raw = baos.toByteArray();
        int len = raw.length;
        while (len > 0 && raw[len - 1] == 0) len--;
        return new String(raw, 0, len, StandardCharsets.UTF_8);
    }

    private static void skipPadding(InputStream in, long size, AtomicBoolean cancelFlag) throws IOException {
        long mod = size % TAR_BLOCK;
        if (mod > 0L) {
            skipFully(in, TAR_BLOCK - mod, cancelFlag);
        }
    }

    private static void skipFully(InputStream in, long bytes, AtomicBoolean cancelFlag) throws IOException {
        long rem = bytes;
        byte[] scratch = new byte[4096];
        while (rem > 0L) {
            checkCancelled(cancelFlag);
            int got = in.read(scratch, 0, (int) Math.min(scratch.length, rem));
            if (got < 0) throw new IOException("Unexpected EOF while skipping tar bytes.");
            rem -= got;
        }
    }

    private static int readFully(InputStream in, byte[] dst, int len) throws IOException {
        int off = 0;
        while (off < len) {
            int got = in.read(dst, off, len - off);
            if (got < 0) return off;
            off += got;
        }
        return off;
    }

    private static boolean isAllZero(byte[] block) {
        for (byte b : block) {
            if (b != 0) return false;
        }
        return true;
    }

    private static String parseTarPath(byte[] hdr) {
        String name = cString(hdr, 0, 100);
        String prefix = cString(hdr, 345, 155);
        if (!prefix.isEmpty()) return prefix + "/" + name;
        return name;
    }

    private static String cString(byte[] buf, int off, int maxLen) {
        int end = off;
        int limit = off + maxLen;
        while (end < limit && buf[end] != 0) end++;
        return new String(buf, off, end - off, StandardCharsets.UTF_8);
    }

    private static long parseOctal(byte[] buf, int off, int len) {
        long val = 0L;
        int end = off + len;
        int i = off;
        while (i < end && (buf[i] == 0 || buf[i] == ' ')) i++;
        for (; i < end; i++) {
            byte b = buf[i];
            if (b == 0 || b == ' ') break;
            if (b < '0' || b > '7') break;
            val = (val << 3) | (b - '0');
        }
        return val;
    }

    private static String stripDotSlash(String path) {
        if (path == null) return "";
        String p = path.replace('\\', '/').trim();
        while (p.startsWith("./")) p = p.substring(2);
        while (p.startsWith("/")) p = p.substring(1);
        return p.toLowerCase(Locale.ROOT).equals(".") ? "" : p;
    }
}
