/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.util.LinkedHashSet;
import java.util.List;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ZaloPhotosZeroMbSyncTest {
    private File tempDir;

    @Before
    public void setUp() throws Exception {
        tempDir = Files.createTempDirectory("zaxor_photos_zero_mb_test").toFile();
    }

    @After
    public void tearDown() {
        deleteRecursive(tempDir);
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    @Test
    public void magicByteSniffingClassifiesPhotosAndVideosAndFiltersSmallThumbsAndStickers() {
        byte[] jpeg = new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0, 0, 0, 0, 0 };
        byte[] png = new byte[] { (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0 };
        byte[] webp = new byte[] { 'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P' };
        byte[] mp4 = new byte[] { 0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm' };

        assertEquals(ZaloPhotosZeroMbSync.MediaKind.JPEG,
            ZaloPhotosZeroMbSync.sniffMediaKind(jpeg, jpeg.length, 48_000L, true));
        assertEquals("Small JPEG thumbnails (<24KB) must be skipped",
            ZaloPhotosZeroMbSync.MediaKind.NONE,
            ZaloPhotosZeroMbSync.sniffMediaKind(jpeg, jpeg.length, 8_000L, true));

        assertEquals(ZaloPhotosZeroMbSync.MediaKind.PNG,
            ZaloPhotosZeroMbSync.sniffMediaKind(png, png.length, 64_000L, true));

        assertEquals("Small WebP stickers (<64KB) must be skipped",
            ZaloPhotosZeroMbSync.MediaKind.NONE,
            ZaloPhotosZeroMbSync.sniffMediaKind(webp, webp.length, 32_000L, true));
        assertEquals(ZaloPhotosZeroMbSync.MediaKind.WEBP,
            ZaloPhotosZeroMbSync.sniffMediaKind(webp, webp.length, 128_000L, true));

        assertEquals(ZaloPhotosZeroMbSync.MediaKind.MP4,
            ZaloPhotosZeroMbSync.sniffMediaKind(mp4, mp4.length, 500_000L, true));
        assertEquals("Videos must be skipped when includeVideos=false",
            ZaloPhotosZeroMbSync.MediaKind.NONE,
            ZaloPhotosZeroMbSync.sniffMediaKind(mp4, mp4.length, 500_000L, false));
    }

    @Test
    public void pathFilterExcludesStickersAvatarsDatabasesAndExtensionVaults() {
        assertTrue(ZaloPhotosZeroMbSync.isExcludedPath("/cache/stickers/1234.webp"));
        assertTrue(ZaloPhotosZeroMbSync.isExcludedPath("/files/avatar_cache/u1.jpg"));
        assertTrue(ZaloPhotosZeroMbSync.isExcludedPath("/files/databases/zalo.db"));
        assertTrue(ZaloPhotosZeroMbSync.isExcludedPath("/files/zaxor_recalled_media/a.jpg"));
        assertFalse(ZaloPhotosZeroMbSync.isExcludedPath("/Android/data/com.zing.zalo/files/zalo/picture/img_9912"));
    }

    @Test
    public void candidateCollectorFindsExtensionlessMediaAndManifestDeduplicates() throws Exception {
        File picDir = new File(tempDir, "zalo/picture");
        File stickerDir = new File(tempDir, "zalo/stickers");
        assertTrue(picDir.mkdirs());
        assertTrue(stickerDir.mkdirs());

        File realPhoto = new File(picDir, "cached_img_no_ext");
        byte[] photoBytes = new byte[30_000];
        photoBytes[0] = (byte) 0xFF;
        photoBytes[1] = (byte) 0xD8;
        photoBytes[2] = (byte) 0xFF;
        photoBytes[3] = (byte) 0xE0;
        try (FileOutputStream fos = new FileOutputStream(realPhoto)) {
            fos.write(photoBytes);
        }

        File stickerFile = new File(stickerDir, "pack_01.jpg");
        try (FileOutputStream fos = new FileOutputStream(stickerFile)) {
            fos.write(photoBytes);
        }

        List<File> found = ZaloPhotosZeroMbSync.collectMediaCandidates(true, tempDir);
        assertEquals(1, found.size());
        assertEquals(realPhoto.getAbsolutePath(), found.get(0).getAbsolutePath());

        String hash = ZaloPhotosZeroMbSync.sha256Hex(realPhoto);
        assertEquals(64, hash.length());

        File manifest = new File(tempDir, "manifest.json");
        LinkedHashSet<String> hashes = new LinkedHashSet<>();
        hashes.add(hash);
        ZaloPhotosZeroMbSync.saveSyncedHashes(manifest, hashes);
        LinkedHashSet<String> reloaded = ZaloPhotosZeroMbSync.loadSyncedHashes(manifest);
        assertTrue(reloaded.contains(hash));
    }

    @Test
    public void autoSyncCadenceAndSettingsBackupKeysWorkCorrectly() {
        long now = 1_800_000_000L;
        assertFalse(ZaloPhotosZeroMbSync.isAutoSyncDue(false, false, now, 0L));
        assertFalse(ZaloPhotosZeroMbSync.isAutoSyncDue(true, true, now, 0L));
        assertFalse(ZaloPhotosZeroMbSync.isAutoSyncDue(true, false, now, now - 60_000L));
        assertTrue(ZaloPhotosZeroMbSync.isAutoSyncDue(true, false, now, now - (31L * 60L * 1000L)));
        assertFalse(ZaloPhotosZeroMbSync.isInstantPauseSyncDue(false, false, now, 0L));
        assertFalse(ZaloPhotosZeroMbSync.isInstantPauseSyncDue(true, true, now, 0L));
        assertFalse(ZaloPhotosZeroMbSync.isInstantPauseSyncDue(true, false, now, now - 5_000L));
        assertTrue(ZaloPhotosZeroMbSync.isInstantPauseSyncDue(true, false, now, now - 16_000L));

        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.PHOTOS_ZERO_MB_AUTO_SYNC));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.PHOTOS_ZERO_MB_INCLUDE_VIDEOS));
    }
}
