/*
 * Selective streaming .tar.bz2 extractor for Offline ASR packs (zero external tar bloat).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import org.itadaki.bzip2.BZip2InputStream;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Extracts USTAR/GNU {@code .tar.bz2} model archives safely with zip-slip validation and byte limits. */
public final class RamblerTarBz2Extractor {
    public interface ExtractProgressListener { void onExtractProgress(long extractedBytes, String currentEntryName); }

    private static final int TAR_BLOCK = 512, MAX_ENTRIES = 2048;
    private static final long PROGRESS_EMIT_INTERVAL_BYTES = 128L * 1024L;

    private RamblerTarBz2Extractor() {}

    public static boolean isBzip2File(File file) throws IOException {
        if (file == null || !file.isFile() || file.length() < 3L) return false;
        byte[] hdr = new byte[3];
        try (FileInputStream fis = new FileInputStream(file)) { return fis.read(hdr) == 3 && hdr[0] == 'B' && hdr[1] == 'Z' && hdr[2] == 'h'; }
    }

    public static void extract(File tarBz2, File destDir, Set<String> allowed, boolean stripTopDir, long maxBytes) throws IOException {
        extract(tarBz2, destDir, allowed, stripTopDir, maxBytes, null, null);
    }

    public static void extract(File tarBz2, File destDir, Set<String> allowed, boolean stripTopDir,
            long maxExtractedBytes, AtomicBoolean cancelFlag, ExtractProgressListener listener) throws IOException {
        if (tarBz2 == null || destDir == null) throw new IOException("Invalid tar.bz2 extraction target.");
        checkCancelled(cancelFlag);
        String destCanon = destDir.getCanonicalPath(), pendingLongName = null;
        long total = 0L, lastEmit = 0L; int entries = 0;
        byte[] hdr = new byte[TAR_BLOCK], buf = new byte[32 * 1024];

        try (InputStream raw = new BufferedInputStream(new FileInputStream(tarBz2), 32 * 1024); BZip2InputStream bz = new BZip2InputStream(raw, false)) {
            for (;;) {
                checkCancelled(cancelFlag);
                int r = readFully(bz, hdr, TAR_BLOCK);
                if (r == 0 || isAllZero(hdr)) break;
                if (r < TAR_BLOCK) throw new IOException("Truncated tar header in archive.");
                if (++entries > MAX_ENTRIES) throw new IOException("Archive exceeds maximum entry count.");
                byte type = hdr[156]; long size = parseOctal(hdr, 124, 12);
                if (size < 0L) throw new IOException("Invalid negative tar entry size.");
                if (type == 'L') { pendingLongName = readMetaString(bz, size, buf, cancelFlag); skipPadding(bz, size, buf, cancelFlag); continue; }
                if (type == 'x' || type == 'g') { skipEntry(bz, size, buf, cancelFlag); continue; }

                String rawName = pendingLongName != null ? pendingLongName : parseTarPath(hdr); pendingLongName = null;
                boolean reg = type == 0 || type == '0' || type == '7';
                if (!reg || type == '5' || rawName.endsWith("/")) { skipEntry(bz, size, buf, cancelFlag); continue; }

                String clean = normalizeEntryName(rawName, stripTopDir);
                boolean keep = allowed == null || allowed.isEmpty() || matchesAllowed(clean, allowed);
                if (!keep || clean.isEmpty()) { skipEntry(bz, size, buf, cancelFlag); continue; }
                if (total + size > maxExtractedBytes) throw new IOException("Archive exceeds maximum extracted size.");

                File out = new File(destDir, clean);
                if (!out.getCanonicalPath().startsWith(destCanon + File.separator)) throw new IOException("Blocked path traversal entry in tar.bz2: " + clean);
                File parent = out.getParentFile();
                if (parent != null && !parent.exists() && !parent.mkdirs()) throw new IOException("Could not create parent directory: " + parent);

                try (FileOutputStream fos = new FileOutputStream(out)) {
                    for (long rem = size; rem > 0L; ) {
                        checkCancelled(cancelFlag);
                        int got = bz.read(buf, 0, (int) Math.min(buf.length, rem));
                        if (got < 0) throw new IOException("Unexpected EOF inside tar entry: " + clean);
                        fos.write(buf, 0, got); rem -= got; total += got;
                        if (listener != null && total - lastEmit >= PROGRESS_EMIT_INTERVAL_BYTES) { lastEmit = total; listener.onExtractProgress(total, clean); }
                    }
                    fos.flush();
                }
                if (listener != null) { lastEmit = total; listener.onExtractProgress(total, clean); }
                skipPadding(bz, size, buf, cancelFlag);
            }
        }
    }

    private static String normalizeEntryName(String raw, boolean stripTop) {
        String c = stripDotSlash(raw);
        if (stripTop) { int s = c.indexOf('/'); if (s >= 0 && s + 1 < c.length()) c = c.substring(s + 1); }
        return stripDotSlash(c);
    }

    private static void checkCancelled(AtomicBoolean cf) throws IOException { if (cf != null && cf.get()) throw new IOException("Cancelled"); }

    private static boolean matchesAllowed(String clean, Set<String> allowed) {
        if (allowed.contains(clean)) return true;
        int sl = clean.lastIndexOf('/'); return allowed.contains(sl >= 0 ? clean.substring(sl + 1) : clean);
    }

    private static String readMetaString(InputStream in, long sz, byte[] buf, AtomicBoolean cf) throws IOException {
        if (sz <= 0L || sz > 16_384L) { skipFully(in, sz, buf, cf); return null; }
        ByteArrayOutputStream baos = new ByteArrayOutputStream((int) sz);
        for (long r = sz; r > 0L; ) {
            checkCancelled(cf); int n = in.read(buf, 0, (int) Math.min(buf.length, r));
            if (n < 0) throw new IOException("Unexpected EOF in GNU long name entry.");
            baos.write(buf, 0, n); r -= n;
        }
        byte[] raw = baos.toByteArray(); int len = raw.length; while (len > 0 && raw[len - 1] == 0) len--;
        return new String(raw, 0, len, StandardCharsets.UTF_8);
    }

    private static void skipEntry(InputStream in, long sz, byte[] buf, AtomicBoolean cf) throws IOException { skipFully(in, sz, buf, cf); skipPadding(in, sz, buf, cf); }
    private static void skipPadding(InputStream in, long sz, byte[] buf, AtomicBoolean cf) throws IOException { long m = sz % TAR_BLOCK; if (m > 0L) skipFully(in, TAR_BLOCK - m, buf, cf); }
    private static void skipFully(InputStream in, long bytes, byte[] buf, AtomicBoolean cf) throws IOException {
        for (long r = bytes; r > 0L; ) {
            checkCancelled(cf); int n = in.read(buf, 0, (int) Math.min(buf.length, r));
            if (n < 0) throw new IOException("Unexpected EOF while skipping tar bytes.");
            r -= n;
        }
    }

    private static int readFully(InputStream in, byte[] dst, int len) throws IOException {
        int off = 0; while (off < len) { int n = in.read(dst, off, len - off); if (n < 0) return off; off += n; } return off;
    }
    private static boolean isAllZero(byte[] block) { for (byte b : block) if (b != 0) return false; return true; }
    private static String parseTarPath(byte[] hdr) {
        String n = cString(hdr, 0, 100), p = cString(hdr, 345, 155); return p.isEmpty() ? n : (p + "/" + n);
    }
    private static String cString(byte[] buf, int off, int max) {
        int e = off, lim = off + max; while (e < lim && buf[e] != 0) e++; return new String(buf, off, e - off, StandardCharsets.UTF_8);
    }
    private static long parseOctal(byte[] buf, int off, int len) {
        long val = 0L; int end = off + len, i = off; while (i < end && (buf[i] == 0 || buf[i] == ' ')) i++;
        for (; i < end; i++) { byte b = buf[i]; if (b < '0' || b > '7') break; val = (val << 3) | (b - '0'); } return val;
    }
    private static String stripDotSlash(String path) {
        if (path == null) return ""; String p = path.replace('\\', '/').trim();
        while (p.startsWith("./")) p = p.substring(2); while (p.startsWith("/")) p = p.substring(1);
        return ".".equals(p.toLowerCase(Locale.ROOT)) ? "" : p;
    }
}
