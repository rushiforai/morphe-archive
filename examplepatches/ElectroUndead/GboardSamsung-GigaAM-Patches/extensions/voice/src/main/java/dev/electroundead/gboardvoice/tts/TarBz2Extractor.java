package dev.electroundead.gboardvoice.tts;

import org.itadaki.bzip2.BZip2InputStream;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Lightweight streaming {@code .tar.bz2} extractor backed by {@code org.itadaki.bzip2}.
 * Strips the single top-level archive folder (e.g. {@code vits-piper-ru_RU-irina-medium-fp16/})
 * and enforces canonical-path zip-slip protection.
 */
final class TarBz2Extractor {
    private static final int TAR_BLOCK = 512;

    interface CancelCheck {
        boolean isCancelled();
    }

    private TarBz2Extractor() {}

    /**
     * Extracts {@code tarBz2File} into {@code destDir}, stripping the leading path segment
     * when {@code stripTopDir} is {@code true}. Returns the number of extracted regular files.
     */
    static int extract(File tarBz2File, File destDir, boolean stripTopDir, CancelCheck cancelCheck)
            throws IOException {
        if (tarBz2File == null || !tarBz2File.isFile()) {
            throw new IOException("Archive not found: " + tarBz2File);
        }
        if (!destDir.exists() && !destDir.mkdirs()) {
            throw new IOException("Cannot create target directory: " + destDir);
        }
        String canonicalRoot = destDir.getCanonicalPath() + File.separator;

        int extractedFiles = 0;
        byte[] header = new byte[TAR_BLOCK];
        byte[] copyBuf = new byte[16384];
        String pendingLongName = null;

        try (FileInputStream fis = new FileInputStream(tarBz2File);
             BufferedInputStream bis = new BufferedInputStream(fis, 32768);
             BZip2InputStream bzIn = new BZip2InputStream(bis, false)) {

            while (true) {
                if (cancelCheck != null && cancelCheck.isCancelled()) {
                    throw new IOException("Extraction cancelled");
                }
                int read = readFully(bzIn, header, 0, TAR_BLOCK);
                if (read <= 0 || isAllZero(header)) {
                    break;
                }
                if (read < TAR_BLOCK) {
                    throw new IOException("Truncated tar header");
                }

                byte typeFlag = header[156];
                long size = parseOctal(header, 124, 12);
                String name = pendingLongName != null ? pendingLongName : parseTarName(header);
                pendingLongName = null;

                // GNU tar long-name extension ('L')
                if (typeFlag == 'L') {
                    byte[] nameBytes = new byte[(int) Math.min(size, 65536L)];
                    readFully(bzIn, nameBytes, 0, nameBytes.length);
                    skipFully(bzIn, size - nameBytes.length);
                    skipPadding(bzIn, size);
                    int end = nameBytes.length;
                    while (end > 0 && nameBytes[end - 1] == 0) end--;
                    pendingLongName = new String(nameBytes, 0, end, StandardCharsets.UTF_8);
                    continue;
                }

                // Skip PAX extended headers ('x', 'g') cleanly
                if (typeFlag == 'x' || typeFlag == 'g') {
                    skipFully(bzIn, size);
                    skipPadding(bzIn, size);
                    continue;
                }

                String relPath = normalizeEntryPath(name, stripTopDir);
                if (relPath == null || relPath.isEmpty()) {
                    skipFully(bzIn, size);
                    skipPadding(bzIn, size);
                    continue;
                }

                File outFile = new File(destDir, relPath);
                String canonicalOut = outFile.getCanonicalPath();
                if (!canonicalOut.startsWith(canonicalRoot) && !canonicalOut.equals(destDir.getCanonicalPath())) {
                    throw new IOException("Unsafe tar entry path: " + name);
                }

                if (typeFlag == '5') {
                    outFile.mkdirs();
                    skipFully(bzIn, size);
                    skipPadding(bzIn, size);
                } else if (typeFlag == 0 || typeFlag == '0') {
                    File parent = outFile.getParentFile();
                    if (parent != null && !parent.exists()) parent.mkdirs();
                    try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(outFile), 16384)) {
                        long remaining = size;
                        while (remaining > 0) {
                            if (cancelCheck != null && cancelCheck.isCancelled()) {
                                throw new IOException("Extraction cancelled");
                            }
                            int chunk = (int) Math.min(copyBuf.length, remaining);
                            int r = bzIn.read(copyBuf, 0, chunk);
                            if (r < 0) throw new IOException("Unexpected EOF inside tar entry: " + name);
                            bos.write(copyBuf, 0, r);
                            remaining -= r;
                        }
                    }
                    skipPadding(bzIn, size);
                    extractedFiles++;
                } else {
                    // Symlinks / special entries: skip safely
                    skipFully(bzIn, size);
                    skipPadding(bzIn, size);
                }
            }
        }
        return extractedFiles;
    }

    private static String normalizeEntryPath(String rawName, boolean stripTopDir) {
        if (rawName == null) return null;
        String s = rawName.replace('\\', '/');
        while (s.startsWith("./")) s = s.substring(2);
        while (s.startsWith("/")) s = s.substring(1);
        if (stripTopDir) {
            int slash = s.indexOf('/');
            if (slash < 0) return "";
            s = s.substring(slash + 1);
        }
        if (s.isEmpty() || s.contains("..")) return null;
        return s;
    }

    private static String parseTarName(byte[] header) {
        String name = parseString(header, 0, 100);
        String prefix = parseString(header, 345, 155);
        if (!prefix.isEmpty()) {
            return prefix + "/" + name;
        }
        return name;
    }

    private static String parseString(byte[] buf, int offset, int length) {
        int end = offset;
        int limit = offset + length;
        while (end < limit && buf[end] != 0) end++;
        return new String(buf, offset, end - offset, StandardCharsets.UTF_8);
    }

    private static long parseOctal(byte[] buf, int offset, int length) {
        long val = 0L;
        int limit = offset + length;
        int i = offset;
        while (i < limit && (buf[i] == ' ' || buf[i] == 0)) i++;
        while (i < limit && buf[i] >= '0' && buf[i] <= '7') {
            val = (val << 3) + (buf[i] - '0');
            i++;
        }
        return val;
    }

    private static boolean isAllZero(byte[] buf) {
        for (byte b : buf) {
            if (b != 0) return false;
        }
        return true;
    }

    private static int readFully(InputStream in, byte[] buf, int off, int len) throws IOException {
        int total = 0;
        while (total < len) {
            int r = in.read(buf, off + total, len - total);
            if (r < 0) return total == 0 ? -1 : total;
            total += r;
        }
        return total;
    }

    private static void skipFully(InputStream in, long bytes) throws IOException {
        byte[] tmp = new byte[4096];
        long rem = bytes;
        while (rem > 0) {
            int r = in.read(tmp, 0, (int) Math.min(tmp.length, rem));
            if (r < 0) break;
            rem -= r;
        }
    }

    private static void skipPadding(InputStream in, long size) throws IOException {
        long rem = size % TAR_BLOCK;
        if (rem != 0) {
            skipFully(in, TAR_BLOCK - rem);
        }
    }
}
