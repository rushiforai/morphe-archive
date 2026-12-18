/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.photos;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for clean-room Batch Album .ZIP Exporter (#265) and Pattern Auto-Archiver (#267).
 */
public class PhotosAlbumAndAutoArchiveTest {

    @Test
    public void matchesGlob_supportsWildcardsAndCaseInsensitivity() {
        assertTrue(PhotosAlbumAndAutoArchiveStudio.matchesGlob("Screenshot_20261217.png", "screenshot*"));
        assertTrue(PhotosAlbumAndAutoArchiveStudio.matchesGlob("IMG_2026.JPG", "img_????.jpg"));
        assertTrue(PhotosAlbumAndAutoArchiveStudio.matchesGlob("my_private_note(1).jpg", "*private*(1).*"));
        assertFalse(PhotosAlbumAndAutoArchiveStudio.matchesGlob("IMG_20260.JPG", "img_????.jpg"));
        assertFalse(PhotosAlbumAndAutoArchiveStudio.matchesGlob("vacation.jpg", "Screenshot*"));
        assertFalse(PhotosAlbumAndAutoArchiveStudio.matchesGlob(null, "*"));
    }

    @Test
    public void matchesAnyPattern_checksAllConfiguredRules() {
        Set<String> patterns = new LinkedHashSet<>(Arrays.asList("Screenshot*", "WA_*", "*receipt*"));
        assertTrue(PhotosAlbumAndAutoArchiveStudio.matchesAnyPattern("WA_20261217_001.jpg", patterns));
        assertTrue(PhotosAlbumAndAutoArchiveStudio.matchesAnyPattern("invoice_receipt_dec.png", patterns));
        assertFalse(PhotosAlbumAndAutoArchiveStudio.matchesAnyPattern("PXL_20261217_120000.jpg", patterns));
    }

    @Test
    public void sanitizeZipBaseName_handlesSpecialCharsAndBlankInput() {
        assertEquals("Album", PhotosAlbumAndAutoArchiveStudio.sanitizeZipBaseName("   "));
        assertEquals("WhatsApp_Images", PhotosAlbumAndAutoArchiveStudio.sanitizeZipBaseName("WhatsApp / Images!"));
        assertEquals("Camera_2026", PhotosAlbumAndAutoArchiveStudio.sanitizeZipBaseName("__Camera 2026__"));
    }

    @Test
    public void uniqueZipEntryName_deduplicatesCaseInsensitively() {
        Set<String> used = new HashSet<>();
        assertEquals("photo.jpg", PhotosAlbumAndAutoArchiveStudio.uniqueZipEntryName("DCIM/photo.jpg", used));
        assertEquals("PHOTO_1.JPG", PhotosAlbumAndAutoArchiveStudio.uniqueZipEntryName("PHOTO.JPG", used));
        assertEquals("photo_2.jpg", PhotosAlbumAndAutoArchiveStudio.uniqueZipEntryName("photo.jpg", used));
    }

    @Test
    public void writeEntriesToZip_producesValidReadableArchive() throws Exception {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        byte[] img1 = "fake-jpeg-bytes-1".getBytes(StandardCharsets.UTF_8);
        byte[] img2 = "fake-png-bytes-2".getBytes(StandardCharsets.UTF_8);
        entries.put("IMG_001.jpg", img1);
        entries.put("IMG_002.png", img2);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int count = PhotosAlbumAndAutoArchiveStudio.writeEntriesToZip(baos, entries);
        assertEquals(2, count);

        Map<String, byte[]> readBack = new LinkedHashMap<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            ZipEntry ze;
            while ((ze = zis.getNextEntry()) != null) {
                ByteArrayOutputStream itemOut = new ByteArrayOutputStream();
                byte[] buf = new byte[64];
                int r;
                while ((r = zis.read(buf)) != -1) itemOut.write(buf, 0, r);
                readBack.put(ze.getName(), itemOut.toByteArray());
                zis.closeEntry();
            }
        }
        assertEquals(2, readBack.size());
        assertArrayEquals(img1, readBack.get("IMG_001.jpg"));
        assertArrayEquals(img2, readBack.get("IMG_002.png"));
    }

    @Test
    public void formatActiveListSummary_truncatesCleanly() {
        Set<String> folders = new LinkedHashSet<>(Arrays.asList("Screenshots", "Zalo", "Download", "Telegram"));
        assertEquals("Screenshots, Zalo (+2)",
                PhotosAlbumAndAutoArchiveStudio.formatActiveListSummary(folders, "none", 2));
        assertEquals("none",
                PhotosAlbumAndAutoArchiveStudio.formatActiveListSummary(new LinkedHashSet<>(), "none", 2));
    }
}
