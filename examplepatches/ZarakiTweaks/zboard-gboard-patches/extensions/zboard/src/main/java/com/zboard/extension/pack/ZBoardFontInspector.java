package com.zboard.extension.pack;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Pure-Java OpenType/TrueType format inspector & zip-slip-safe Magisk .zip extractor.
 */
public final class ZBoardFontInspector {
    public enum FormatStatus {
        COLOR_ANDROID_OK,
        SBIX_WARNING,
        STANDARD_FONT,
        TTC_UNSUPPORTED,
        INVALID
    }

    private static final long MAX_UNCOMPRESSED_BYTES = 80L * 1024L * 1024L;
    private static final int MAX_ZIP_ENTRIES = 200;

    private ZBoardFontInspector() {}

    public static FormatStatus inspectMagicAndTables(File file) {
        if (file == null || !file.exists() || file.length() < 12) return FormatStatus.INVALID;
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            byte[] header = new byte[4];
            raf.readFully(header);
            if (isTtcHeader(header)) return FormatStatus.TTC_UNSUPPORTED;
            if (!isSupportedFontMagic(header)) return FormatStatus.INVALID;

            int numTables = raf.readUnsignedShort();
            raf.skipBytes(6); // searchRange, entrySelector, rangeShift
            boolean hasCbdt = false;
            boolean hasCblc = false;
            boolean hasColr = false;
            boolean hasSbix = false;

            int safeCount = Math.min(numTables, 128);
            byte[] tag = new byte[4];
            for (int i = 0; i < safeCount; i++) {
                if (raf.getFilePointer() + 16 > file.length()) break;
                raf.readFully(tag);
                raf.skipBytes(12); // checkSum, offset, length
                String t = new String(tag);
                if ("CBDT".equals(t)) hasCbdt = true;
                else if ("CBLC".equals(t)) hasCblc = true;
                else if ("COLR".equals(t)) hasColr = true;
                else if ("sbix".equals(t)) hasSbix = true;
            }
            if ((hasCbdt && hasCblc) || hasColr) return FormatStatus.COLOR_ANDROID_OK;
            if (hasSbix) return FormatStatus.SBIX_WARNING;
            return FormatStatus.STANDARD_FONT;
        } catch (IOException e) {
            return FormatStatus.INVALID;
        }
    }

    public static boolean isTtcHeader(byte[] h) {
        return h != null && h.length >= 4
                && h[0] == 't' && h[1] == 't' && h[2] == 'c' && h[3] == 'f';
    }

    public static boolean isZipHeader(byte[] h) {
        return h != null && h.length >= 4
                && h[0] == 0x50 && h[1] == 0x4B && h[2] == 0x03 && h[3] == 0x04;
    }

    public static boolean isSupportedFontMagic(byte[] h) {
        if (h == null || h.length < 4) return false;
        if (h[0] == 0x00 && h[1] == 0x01 && h[2] == 0x00 && h[3] == 0x00) return true;
        if (h[0] == 'O' && h[1] == 'T' && h[2] == 'T' && h[3] == 'O') return true;
        if (h[0] == 't' && h[1] == 'r' && h[2] == 'u' && h[3] == 'e') return true;
        if (h[0] == 't' && h[1] == 'y' && h[2] == 'p' && h[3] == '1') return true;
        return false;
    }

    /**
     * Extracts the best .ttf / .otf font from a .zip (including Magisk modules) with strict
     * zip-slip protection and uncompressed size limits.
     */
    public static File extractFontFromZip(File zipFile, File tempDir, boolean preferEmoji) throws IOException {
        if (!tempDir.exists() && !tempDir.mkdirs()) {
            throw new IOException("Cannot create temp dir");
        }
        String canonicalBase = tempDir.getCanonicalPath() + File.separator;
        File best = null;
        int bestScore = -1;
        long totalBytes = 0;
        int entries = 0;

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            byte[] buf = new byte[8192];
            while ((entry = zis.getNextEntry()) != null) {
                if (++entries > MAX_ZIP_ENTRIES) {
                    throw new IOException("Too many entries in zip");
                }
                String name = entry.getName();
                if (name.contains("..") || name.startsWith("/") || name.startsWith("\\")) {
                    throw new IOException("Zip-slip entry rejected: " + name);
                }
                if (entry.isDirectory()) continue;
                String lower = name.toLowerCase();
                if (!lower.endsWith(".ttf") && !lower.endsWith(".otf")) continue;

                File outFile = new File(tempDir, "entry_" + entries + (lower.endsWith(".otf") ? ".otf" : ".ttf"));
                if (!outFile.getCanonicalPath().startsWith(canonicalBase)) {
                    throw new IOException("Zip-slip path escaped target dir");
                }
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    int n;
                    while ((n = zis.read(buf)) != -1) {
                        totalBytes += n;
                        if (totalBytes > MAX_UNCOMPRESSED_BYTES) {
                            outFile.delete();
                            throw new IOException("Zip exceeds 80 MB uncompressed limit");
                        }
                        fos.write(buf, 0, n);
                    }
                }
                int score = scoreEntry(lower, outFile.length(), preferEmoji);
                if (score > bestScore) {
                    if (best != null) best.delete();
                    best = outFile;
                    bestScore = score;
                } else {
                    outFile.delete();
                }
            }
        }
        return best;
    }

    private static int scoreEntry(String lowerName, long size, boolean preferEmoji) {
        int score = (int) Math.min(1000, size / 1024);
        if (preferEmoji) {
            if (lowerName.contains("notocoloremoji")) score += 10000;
            else if (lowerName.contains("emoji")) score += 5000;
        } else {
            if (lowerName.contains("regular")) score += 5000;
            if (lowerName.contains("mono")) score -= 2000;
        }
        return score;
    }
}
