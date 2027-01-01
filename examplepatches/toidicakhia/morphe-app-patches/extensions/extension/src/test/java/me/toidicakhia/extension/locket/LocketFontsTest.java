/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
// Unit tests for LocketFonts normalization, Proxima Soft mapping, and custom font import guards.

package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocketFontsTest {

    @Test
    void normalizeFontFamilyHandlesDefaultSystemAndCustomFile() {
        assertEquals(LocketFonts.FAMILY_DEFAULT, LocketFonts.normalizeFontFamily(null));
        assertEquals(LocketFonts.FAMILY_DEFAULT, LocketFonts.normalizeFontFamily(""));
        assertEquals(LocketFonts.FAMILY_DEFAULT, LocketFonts.normalizeFontFamily("   "));
        assertEquals(LocketFonts.FAMILY_DEFAULT, LocketFonts.normalizeFontFamily("default"));
        assertEquals(LocketFonts.FAMILY_DEFAULT, LocketFonts.normalizeFontFamily("system"));
        assertEquals("sans-serif-medium", LocketFonts.normalizeFontFamily("  Sans-Serif-Medium "));
        assertEquals("sans-serif", LocketFonts.normalizeFontFamily("sans-serif"));
        assertEquals("serif", LocketFonts.normalizeFontFamily("SERIF"));
        assertEquals("monospace", LocketFonts.normalizeFontFamily("monospace"));
        assertEquals("sans-serif-condensed", LocketFonts.normalizeFontFamily("sans-serif-condensed"));
        assertEquals("sans-serif-light", LocketFonts.normalizeFontFamily("sans-serif-light"));
        assertEquals("cursive", LocketFonts.normalizeFontFamily("cursive"));
        assertEquals(LocketFonts.FAMILY_CUSTOM_FILE, LocketFonts.normalizeFontFamily("custom_file"));
        assertEquals(LocketFonts.FAMILY_CUSTOM_FILE, LocketFonts.normalizeFontFamily(" CUSTOM_FILE "));
        assertEquals(LocketFonts.FAMILY_DEFAULT, LocketFonts.normalizeFontFamily("unknown-font"));
    }

    @Test
    void fontResourceNameMapsWeightsToProximaSoft() {
        assertEquals(400, LocketFonts.WEIGHT_REGULAR);
        assertEquals(500, LocketFonts.WEIGHT_MEDIUM);
        assertEquals(600, LocketFonts.WEIGHT_SEMIBOLD);
        assertEquals(700, LocketFonts.WEIGHT_BOLD);

        assertEquals("proxima_soft", LocketFonts.proximaSoftResourceName(LocketFonts.WEIGHT_REGULAR));
        assertEquals("proxima_soft_medium", LocketFonts.proximaSoftResourceName(LocketFonts.WEIGHT_MEDIUM));
        assertEquals("proxima_soft_semibold", LocketFonts.proximaSoftResourceName(LocketFonts.WEIGHT_SEMIBOLD));
        assertEquals("proxima_soft_bold", LocketFonts.proximaSoftResourceName(LocketFonts.WEIGHT_BOLD));

        assertEquals("proxima_soft", LocketFonts.proximaSoftResourceName(300));
        assertEquals("proxima_soft_medium", LocketFonts.proximaSoftResourceName(550));
        assertEquals("proxima_soft_semibold", LocketFonts.proximaSoftResourceName(650));
        assertEquals("proxima_soft_bold", LocketFonts.proximaSoftResourceName(800));
    }

    @Test
    void importFontStreamEnforcesSizeCapValidationAndAtomicOverwrite(@TempDir File tempDir) throws Exception {
        File dest = new File(tempDir, LocketFonts.CUSTOM_FONT_FILENAME);
        assertFalse(LocketFonts.hasValidFontFile(dest));

        // Rejects too-small files (< 12 bytes)
        byte[] tiny = {0, 1, 0, 0, 0};
        assertFalse(LocketFonts.importFontStream(new ByteArrayInputStream(tiny), dest, f -> true));
        assertFalse(dest.exists());
        assertFalse(new File(tempDir, LocketFonts.CUSTOM_FONT_FILENAME + ".tmp").exists());

        // Rejects invalid font content (validator returns false)
        byte[] badFont = "not-a-valid-ttf-header-payload".getBytes();
        assertFalse(LocketFonts.importFontStream(new ByteArrayInputStream(badFont), dest, f -> false));
        assertFalse(dest.exists());

        // Accepts valid font and writes atomically
        byte[] goodFontV1 =
                new byte[] {0x00, 0x01, 0x00, 0x00, 0x00, 0x0c, 0x00, (byte) 0x80, 0x00, 0x03, 0x00, 0x40, 0x11, 0x22};
        assertTrue(LocketFonts.importFontStream(new ByteArrayInputStream(goodFontV1), dest, f -> true));
        assertTrue(LocketFonts.hasValidFontFile(dest));
        assertArrayEquals(goodFontV1, Files.readAllBytes(dest.toPath()));

        // Rejects > 16 MiB stream (even with valid SFNT header) without clobbering existing valid font
        InputStream oversized = new InputStream() {
            private final byte[] magic = {0x00, 0x01, 0x00, 0x00};
            private long pos = 0L;
            private final long totalLen = LocketFonts.MAX_FONT_BYTES + 64L;

            @Override
            public int read() {
                if (pos >= totalLen) {
                    return -1;
                }
                int b = pos < magic.length ? (magic[(int) pos] & 0xFF) : 0x41;
                pos++;
                return b;
            }

            @Override
            public int read(byte[] b, int off, int len) {
                if (pos >= totalLen) {
                    return -1;
                }
                int count = (int) Math.min(len, totalLen - pos);
                for (int i = 0; i < count; i++) {
                    long idx = pos + i;
                    b[off + i] = idx < magic.length ? magic[(int) idx] : 0x41;
                }
                pos += count;
                return count;
            }
        };
        assertFalse(LocketFonts.importFontStream(oversized, dest, f -> true));
        assertArrayEquals(goodFontV1, Files.readAllBytes(dest.toPath()));

        // Atomically overwrites with newer valid font
        byte[] goodFontV2 =
                new byte[] {0x4f, 0x54, 0x54, 0x4f, 0x00, 0x0a, 0x00, (byte) 0x80, 0x00, 0x03, 0x00, 0x20, 0x55, 0x66};
        assertTrue(LocketFonts.importFontStream(new ByteArrayInputStream(goodFontV2), dest, f -> true));
        assertArrayEquals(goodFontV2, Files.readAllBytes(dest.toPath()));
    }

    @Test
    void importFontStreamValidatesMagicHeadersAndRejectsNonFontsImmediately(@TempDir File tempDir) {
        byte[][] validHeaders = {
            {0x00, 0x01, 0x00, 0x00}, // TrueType
            {'O', 'T', 'T', 'O'}, // OpenType CFF
            {'t', 'r', 'u', 'e'}, // Apple TrueType
            {'t', 'y', 'p', '1'}, // PostScript Type 1 SFNT
            {'t', 't', 'c', 'f'}, // TrueType Collection
        };
        for (int i = 0; i < validHeaders.length; i++) {
            assertTrue(LocketFonts.isValidFontHeader(validHeaders[i], 4));
            byte[] payload = new byte[16];
            System.arraycopy(validHeaders[i], 0, payload, 0, 4);
            File dest = new File(tempDir, "font_" + i + ".ttf");
            assertTrue(LocketFonts.importFontStream(new ByteArrayInputStream(payload), dest, f -> true));
        }

        assertFalse(LocketFonts.isValidFontHeader(null, 4));
        assertFalse(LocketFonts.isValidFontHeader(new byte[] {0x00, 0x01, 0x00}, 3));
        assertFalse(LocketFonts.isValidFontHeader(new byte[] {(byte) 0x89, 'P', 'N', 'G'}, 4));
        assertFalse(LocketFonts.isValidFontHeader(new byte[] {'P', 'K', 0x03, 0x04}, 4));

        // Large non-font stream must abort on the first read without scanning 16 MiB or invoking validator
        AtomicLong bytesRead = new AtomicLong(0L);
        AtomicBoolean validatorCalled = new AtomicBoolean(false);
        InputStream hugeNonFont = new InputStream() {
            private long remaining = LocketFonts.MAX_FONT_BYTES + 1024L;

            @Override
            public int read() {
                if (remaining <= 0L) {
                    return -1;
                }
                remaining--;
                bytesRead.incrementAndGet();
                return 'X';
            }

            @Override
            public int read(byte[] b, int off, int len) {
                if (remaining <= 0L) {
                    return -1;
                }
                int count = (int) Math.min(len, remaining);
                for (int i = 0; i < count; i++) {
                    b[off + i] = 'X';
                }
                remaining -= count;
                bytesRead.addAndGet(count);
                return count;
            }
        };
        File dest = new File(tempDir, "rejected.ttf");
        assertFalse(LocketFonts.importFontStream(hugeNonFont, dest, f -> {
            validatorCalled.set(true);
            return true;
        }));
        assertFalse(validatorCalled.get(), "Validator must not run when magic header is invalid");
        assertTrue(bytesRead.get() <= 8192L, "Should reject on first buffer read, read=" + bytesRead.get());
        assertFalse(dest.exists());
    }

    @Test
    void activeFontSignatureAdvancesMonotonicallyAcrossSameMtimeImports(@TempDir File tempDir) {
        File dest = new File(tempDir, LocketFonts.CUSTOM_FONT_FILENAME);
        byte[] fontV1 = {0x00, 0x01, 0x00, 0x00, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        byte[] fontV2 = {'O', 'T', 'T', 'O', 0, 1, 2, 3, 4, 5, 6, 7, 8, 9};

        String sigBefore = LocketFonts.activeFontSignature();
        assertTrue(LocketFonts.importFontStream(new ByteArrayInputStream(fontV1), dest, f -> true));
        long fixedMtime = dest.lastModified();
        String sigV1 = LocketFonts.activeFontSignature();
        assertNotEquals(sigBefore, sigV1);

        assertTrue(LocketFonts.importFontStream(new ByteArrayInputStream(fontV2), dest, f -> {
            f.setLastModified(fixedMtime);
            return true;
        }));
        String sigV2 = LocketFonts.activeFontSignature();
        assertNotEquals(sigV1, sigV2, "Monotonic version must change signature even with equal mtime");

        long ver1 = Long.parseLong(sigV1.substring(sigV1.lastIndexOf(':') + 1));
        long ver2 = Long.parseLong(sigV2.substring(sigV2.lastIndexOf(':') + 1));
        assertTrue(ver2 > ver1, "Version must be strictly monotonic: " + ver1 + " -> " + ver2);
    }

    @Test
    void loadCustomImportedCacheNegativeCachesMissingAndFailingFontsUntilVersionBumps(@TempDir File tempDir)
            throws Exception {
        LocketFonts.clearCacheForTest();
        try {
            File missing = new File(tempDir, "missing.ttf");
            AtomicInteger loaderCalls = new AtomicInteger(0);
            assertNull(LocketFonts.loadCustomImportedCache(missing, f -> {
                loaderCalls.incrementAndGet();
                return null;
            }));
            assertTrue(LocketFonts.isCustomFontLoadNegativeCachedForTest());
            assertEquals(0, loaderCalls.get());

            // Subsequent render attempts short-circuit without touching disk or invoking loader
            assertNull(LocketFonts.loadCustomImportedCache(missing, f -> {
                loaderCalls.incrementAndGet();
                return null;
            }));
            assertEquals(0, loaderCalls.get());

            // Version bump invalidates negative cache so a valid-header corrupt file is tried once
            LocketFonts.bumpCustomFontVersionForTest();
            File corrupt = new File(tempDir, "corrupt.ttf");
            Files.write(corrupt.toPath(), new byte[] {0x00, 0x01, 0x00, 0x00, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
            assertNull(LocketFonts.loadCustomImportedCache(corrupt, f -> {
                loaderCalls.incrementAndGet();
                throw new RuntimeException("bad font");
            }));
            assertEquals(1, loaderCalls.get());
            assertTrue(LocketFonts.isCustomFontLoadNegativeCachedForTest());

            // Repeated call with same version does not retry loader
            assertNull(LocketFonts.loadCustomImportedCache(corrupt, f -> {
                loaderCalls.incrementAndGet();
                throw new RuntimeException("bad font");
            }));
            assertEquals(1, loaderCalls.get());
        } finally {
            LocketFonts.clearCacheForTest();
        }
    }

    @Test
    void defaultFontSettingPreservesStockProximaSoftAndActivityResultIgnoresOtherCodes() {
        assertEquals(0x4C46, LocketFonts.FONT_PICKER_REQUEST_CODE);
        assertEquals("", LocketSettings.CUSTOM_FONT.defaultValue());
        assertEquals(LocketFonts.FAMILY_DEFAULT, LocketFonts.normalizeFontFamily(LocketSettings.CUSTOM_FONT.defaultValue()));
        assertNull(LocketFonts.overrideForResource(null));
        assertNull(LocketFonts.overrideForResource(new Object()));
        assertNull(LocketFonts.override(0));
        assertNull(LocketFonts.override(1));
        assertFalse(LocketFonts.handleActivityResult(0x1234, 0, null));
        assertTrue(LocketFonts.handleActivityResult(LocketFonts.FONT_PICKER_REQUEST_CODE, 0, null));
    }

    @Test
    void resolveFontResIdTriesContextPackageFirstThenFallsBackToStockLocketPackage() {
        assertEquals("com.locket.Locket", LocketFonts.STOCK_LOCKET_PACKAGE);

        // 1. Cloned package resolves directly without querying fallback package.
        List<String> queriedDirect = new ArrayList<>();
        int directId = LocketFonts.resolveFontResId(
                (name, type, pkg) -> {
                    assertEquals("proxima_soft_bold", name);
                    assertEquals("font", type);
                    queriedDirect.add(pkg);
                    return "com.locket.Locket.morphe".equals(pkg) ? 0x7f080001 : 0;
                },
                "proxima_soft_bold",
                "com.locket.Locket.morphe");
        assertEquals(0x7f080001, directId);
        assertEquals(Arrays.asList("com.locket.Locket.morphe"), queriedDirect);

        // 2. Cloned package returning 0 falls back to com.locket.Locket.
        List<String> queriedFallback = new ArrayList<>();
        int fallbackId = LocketFonts.resolveFontResId(
                (name, type, pkg) -> {
                    queriedFallback.add(pkg);
                    return "com.locket.Locket".equals(pkg) ? 0x7f080001 : 0;
                },
                "proxima_soft_bold",
                "com.locket.Locket.morphe");
        assertEquals(0x7f080001, fallbackId);
        assertEquals(Arrays.asList("com.locket.Locket.morphe", "com.locket.Locket"), queriedFallback);

        // 3. Stock package returning 0 does not query com.locket.Locket twice.
        List<String> queriedStockMiss = new ArrayList<>();
        int missId = LocketFonts.resolveFontResId(
                (name, type, pkg) -> {
                    queriedStockMiss.add(pkg);
                    return 0;
                },
                "proxima_soft_bold",
                "com.locket.Locket");
        assertEquals(0, missId);
        assertEquals(Arrays.asList("com.locket.Locket"), queriedStockMiss);

        // 4. Null/empty package falls back to com.locket.Locket; null lookup returns 0.
        List<String> queriedEmptyPkg = new ArrayList<>();
        int emptyPkgId = LocketFonts.resolveFontResId(
                (name, type, pkg) -> {
                    queriedEmptyPkg.add(pkg);
                    return 0x7f080002;
                },
                "proxima_soft_medium",
                "");
        assertEquals(0x7f080002, emptyPkgId);
        assertEquals(Arrays.asList("com.locket.Locket"), queriedEmptyPkg);
        assertEquals(0, LocketFonts.resolveFontResId(null, "proxima_soft_bold", "com.locket.Locket"));
    }

    @Test
    void customFontCacheKeysEvictOnlyCustomEntriesOnImportAndClear(@TempDir File tempDir) throws Exception {
        LocketFonts.clearCacheForTest();
        assertEquals("cf:7:600", LocketFonts.customFontWeightCacheKey(7L, 600));

        // Seed TYPEFACE_CACHE via reflection (Android Typeface is stubbed on JVM; use Unsafe/mock or null-safe check)
        ReflectField field = Reflect.declaredField(LocketFonts.class, "TYPEFACE_CACHE");
        @SuppressWarnings("unchecked")
        java.util.concurrent.ConcurrentHashMap<String, Object> rawCache =
                (java.util.concurrent.ConcurrentHashMap<String, Object>) field.get(null);
        Object sentinel = new Object();
        rawCache.put("cf:1:400", sentinel);
        rawCache.put("cf:1:700", sentinel);
        rawCache.put("w:serif:700", sentinel);

        File dest = new File(tempDir, LocketFonts.CUSTOM_FONT_FILENAME);
        byte[] goodFont = {0x00, 0x01, 0x00, 0x00, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        assertTrue(LocketFonts.importFontStream(new ByteArrayInputStream(goodFont), dest, f -> true));

        assertFalse(LocketFonts.hasTypefaceCacheKeyForTest("cf:1:400"));
        assertFalse(LocketFonts.hasTypefaceCacheKeyForTest("cf:1:700"));
        assertTrue(LocketFonts.hasTypefaceCacheKeyForTest("w:serif:700"));

        LocketFonts.clearCacheForTest();
        assertEquals(0, LocketFonts.typefaceCacheSizeForTest());
    }
}
