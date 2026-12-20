/*
 * Copyright (C) 2026 toidicakhia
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
// Unit tests for LocketStorageCleaner.

package me.toidicakhia.extension.locket.debug;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocketStorageCleanerTest {

    private static final long HOUR_MS = 3_600_000L;
    private static final long NOW_MS = 1_750_000_000_000L;

    @TempDir
    Path root;

    private File writeFile(Path path, int size, long lastModifiedMs) throws IOException {
        Files.createDirectories(path.getParent());
        byte[] data = new byte[size];
        Files.write(path, data);
        File file = path.toFile();
        assertTrue(file.setLastModified(lastModifiedMs));
        return file;
    }

    @Test
    void prunesExpiredLogsAndPreservesFreshLogsAndUnrelatedDownloads() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();
        File extDownloads = root.resolve("ext_downloads").toFile();

        File activeOld = writeFile(filesDir.toPath().resolve("logs/locket-extra.log"), 120, NOW_MS - 48 * HOUR_MS);
        File exportedOld = writeFile(filesDir.toPath().resolve("logs/locket-extra-20260101-120000.log"), 200, NOW_MS - 48 * HOUR_MS);
        File exportedFresh = writeFile(filesDir.toPath().resolve("logs/locket-extra-20260102-120000.log"), 300, NOW_MS - 2 * HOUR_MS);
        File logTmpOld = writeFile(filesDir.toPath().resolve("logs/partial.tmp"), 50, NOW_MS - 48 * HOUR_MS);
        File extExportOld = writeFile(extDownloads.toPath().resolve("locket-extra-20260101-010101.log"), 400, NOW_MS - 48 * HOUR_MS);
        File unrelatedDownload = writeFile(extDownloads.toPath().resolve("user-file.pdf"), 500, NOW_MS - 200 * HOUR_MS);

        LocketStorageCleaner.Policy policy = new LocketStorageCleaner.Policy(24, 0, 0, false);
        LocketStorageCleaner.CleanupResult result = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, null, extDownloads, policy, NOW_MS);

        assertEquals(4, result.deletedLogFiles);
        assertEquals(120 + 200 + 50 + 400, result.freedLogBytes);
        assertFalse(activeOld.exists());
        assertFalse(exportedOld.exists());
        assertFalse(logTmpOld.exists());
        assertFalse(extExportOld.exists());
        assertTrue(exportedFresh.exists(), "Fresh log must not be deleted");
        assertTrue(unrelatedDownload.exists(), "Unrelated file in downloads must never be deleted");
    }

    @Test
    void prunesExtensionCachesAndOrphanDraftTmpWithoutTouchingIndexedDrafts() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();

        File oldMotion = writeFile(cacheDir.toPath().resolve("locket_motion/motion_1.mp4"), 1024, NOW_MS - 30 * HOUR_MS);
        File freshMotion = writeFile(cacheDir.toPath().resolve("locket_motion/motion_2.mp4"), 2048, NOW_MS - 30 * 60_000L);
        File oldNoCrop = writeFile(cacheDir.toPath().resolve("locket_nocrop/nocrop_1.jpg"), 512, NOW_MS - 30 * HOUR_MS);
        File oldScrubCache = writeFile(cacheDir.toPath().resolve(".locket_scrub_123.tmp"), 256, NOW_MS - 30 * HOUR_MS);
        File oldScrubFiles = writeFile(filesDir.toPath().resolve(".locket_scrub_456.tmp"), 128, NOW_MS - 30 * HOUR_MS);
        File orphanDraftTmp = writeFile(filesDir.toPath().resolve("locket_drafts/draft_1.jpg.tmp"), 64, NOW_MS - 30 * HOUR_MS);
        File stalePendingFile = writeFile(filesDir.toPath().resolve("drafts/uuid-1/capture.pending.raw.mp4"), 4096, NOW_MS - 30 * HOUR_MS);
        File freshPendingFile = writeFile(cacheDir.toPath().resolve("uuid-2/capture.pending.mp4"), 2048, NOW_MS - 20 * 60_000L);

        // Protected user drafts: NEVER deleted by cache pruning
        File draftsIndex = writeFile(filesDir.toPath().resolve("locket_drafts/drafts.json"), 300, NOW_MS - 500 * HOUR_MS);
        File draftPhoto = writeFile(filesDir.toPath().resolve("locket_drafts/d_1.jpg"), 8000, NOW_MS - 500 * HOUR_MS);
        File draftVideo = writeFile(filesDir.toPath().resolve("locket_drafts/d_1.mp4"), 16000, NOW_MS - 500 * HOUR_MS);

        LocketStorageCleaner.Policy policy = new LocketStorageCleaner.Policy(0, 24, 0, false);
        LocketStorageCleaner.CleanupResult result = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, null, null, policy, NOW_MS);

        assertEquals(6, result.deletedCacheFiles);
        assertEquals(1024 + 512 + 256 + 128 + 64 + 4096, result.freedCacheBytes);
        assertFalse(oldMotion.exists());
        assertTrue(freshMotion.exists(), "Files modified < 1h ago must be protected");
        assertFalse(oldNoCrop.exists());
        assertFalse(oldScrubCache.exists());
        assertFalse(oldScrubFiles.exists());
        assertFalse(orphanDraftTmp.exists());
        assertFalse(stalePendingFile.exists());
        assertFalse(stalePendingFile.getParentFile().exists(), "Empty UUID dir should be cleaned after pending file removed");
        assertTrue(freshPendingFile.exists(), "Recent pending capture must be protected");

        assertTrue(draftsIndex.exists(), "drafts.json must never be deleted");
        assertTrue(draftPhoto.exists(), "Indexed draft photo must never be deleted");
        assertTrue(draftVideo.exists(), "Indexed draft video must never be deleted");
    }

    @Test
    void protectsCustomFontsBookmarksAndVipStoreWhileSupportingFilesAppCacheSubdirs() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();

        // User-owned files introduced on main: MUST NEVER be deleted even on manual clean + includeAppCache
        File customFont = writeFile(filesDir.toPath().resolve("akira_custom_font.ttf"), 12_000, NOW_MS - 500 * HOUR_MS);
        File bookmarkIndex = writeFile(filesDir.toPath().resolve("locket_bookmarks/index.json"), 600, NOW_MS - 500 * HOUR_MS);
        File bookmarkMedia = writeFile(filesDir.toPath().resolve("locket_bookmarks/media/bm_1.jpg"), 9_000, NOW_MS - 500 * HOUR_MS);
        File bookmarkScrubLookalike = writeFile(filesDir.toPath().resolve("locket_bookmarks/.locket_scrub_fake.tmp"), 100, NOW_MS - 500 * HOUR_MS);
        File vipFriends = writeFile(filesDir.toPath().resolve("locket_vip_friends.json"), 400, NOW_MS - 500 * HOUR_MS);
        File vipLedger = writeFile(filesDir.toPath().resolve("locket_vip_saved_ledger.txt"), 500, NOW_MS - 500 * HOUR_MS);
        File vipTmp = writeFile(filesDir.toPath().resolve("locket_vip_friends.json.tmp"), 400, NOW_MS - 500 * HOUR_MS);

        // Host app thumbnail/media caches under filesDir (from LocketCacheCleaner) -> APP_CACHE (opt-in + 1h grace)
        File oldFilesCoil = writeFile(filesDir.toPath().resolve("coil_cache/thumb_old.bin"), 1_000, NOW_MS - 48 * HOUR_MS);
        File freshFilesCoil = writeFile(filesDir.toPath().resolve("coil_cache/thumb_new.bin"), 2_000, NOW_MS - 20 * 60_000L);

        // Usage must exclude all protected user data and count filesDir/coil_cache under appCacheBytes
        LocketStorageCleaner.UsageStats stats = LocketStorageCleaner.measureUsage(filesDir, cacheDir, null, null);
        assertEquals(0L, stats.logBytes);
        assertEquals(0L, stats.extensionCacheBytes);
        assertEquals(3_000L, stats.appCacheBytes);

        // Manual clean with includeAppCache=false leaves filesDir/coil_cache and all user data untouched
        LocketStorageCleaner.CleanupResult noAppCache = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, null, null, LocketStorageCleaner.Policy.forManualClean(false), NOW_MS);
        assertEquals(0, noAppCache.totalDeletedFiles());
        assertTrue(oldFilesCoil.exists());

        // Manual clean with includeAppCache=true prunes only old filesDir/coil_cache, preserving fresh & user data
        LocketStorageCleaner.CleanupResult withAppCache = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, null, null, LocketStorageCleaner.Policy.forManualClean(true), NOW_MS);
        assertEquals(1, withAppCache.deletedAppCacheFiles);
        assertEquals(1_000L, withAppCache.freedAppCacheBytes);
        assertFalse(oldFilesCoil.exists());
        assertTrue(freshFilesCoil.exists(), "Recent filesDir app cache < 1h old must survive");

        assertTrue(customFont.exists(), "Imported custom font must never be deleted");
        assertTrue(bookmarkIndex.exists(), "Bookmarks index must never be deleted");
        assertTrue(bookmarkMedia.exists(), "Bookmarks media must never be deleted");
        assertTrue(bookmarkScrubLookalike.exists(), "Cleaner must not descend into locket_bookmarks");
        assertTrue(vipFriends.exists(), "VIP friends store must never be deleted");
        assertTrue(vipLedger.exists(), "VIP ledger must never be deleted");
        assertTrue(vipTmp.exists(), "VIP atomic write tmp must never be deleted");
    }

    @Test
    void optInAppCacheRespectsToggleAndOneHourSafetyGrace() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();
        File extCacheDir = root.resolve("ext_cache").toFile();

        File oldHostCache = writeFile(cacheDir.toPath().resolve("coil_cache/img_old.bin"), 1000, NOW_MS - 48 * HOUR_MS);
        File recentHostCache = writeFile(cacheDir.toPath().resolve("coil_cache/img_recent.bin"), 2000, NOW_MS - 30 * 60_000L);
        File oldExtCache = writeFile(extCacheDir.toPath().resolve("exo/chunk_old.bin"), 1500, NOW_MS - 48 * HOUR_MS);

        // With includeAppCache = false, host caches remain untouched
        LocketStorageCleaner.Policy offPolicy = new LocketStorageCleaner.Policy(0, 24, 0, false);
        LocketStorageCleaner.CleanupResult offResult = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, extCacheDir, null, offPolicy, NOW_MS);
        assertEquals(0, offResult.deletedAppCacheFiles);
        assertTrue(oldHostCache.exists());
        assertTrue(oldExtCache.exists());

        // With includeAppCache = true, old host cache files are deleted, recent (< 1h) preserved
        LocketStorageCleaner.Policy onPolicy = new LocketStorageCleaner.Policy(0, 24, 0, true);
        LocketStorageCleaner.CleanupResult onResult = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, extCacheDir, null, onPolicy, NOW_MS);
        assertEquals(2, onResult.deletedAppCacheFiles);
        assertEquals(2500, onResult.freedAppCacheBytes);
        assertFalse(oldHostCache.exists());
        assertFalse(oldExtCache.exists());
        assertTrue(recentHostCache.exists(), "Host cache modified < 1h ago must never be deleted");
        assertTrue(cacheDir.exists(), "Root cacheDir must never be deleted");
        assertTrue(extCacheDir.exists(), "Root externalCacheDir must never be deleted");
    }

    @Test
    void manualCleanClearsLogsAndExtTempsImmediatelyWhileGuardingRecentAppCacheAndPending() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();

        File freshLog = writeFile(filesDir.toPath().resolve("logs/locket-extra.log"), 222, NOW_MS - 1_000L);
        File freshMotion = writeFile(cacheDir.toPath().resolve("locket_motion/motion_new.mp4"), 333, NOW_MS - 1_000L);
        File recentPending = writeFile(filesDir.toPath().resolve("drafts/u1/capture.pending.mp4"), 444, NOW_MS - 10 * 60_000L);
        File recentAppCache = writeFile(cacheDir.toPath().resolve("okhttp/entry_new"), 555, NOW_MS - 10 * 60_000L);
        File oldAppCache = writeFile(cacheDir.toPath().resolve("okhttp/entry_old"), 666, NOW_MS - 2 * HOUR_MS);

        LocketStorageCleaner.Policy manual = LocketStorageCleaner.Policy.forManualClean(true);
        LocketStorageCleaner.CleanupResult result = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, null, null, manual, NOW_MS);

        assertEquals(1, result.deletedLogFiles);
        assertEquals(222, result.freedLogBytes);
        assertEquals(1, result.deletedCacheFiles);
        assertEquals(333, result.freedCacheBytes);
        assertEquals(1, result.deletedAppCacheFiles);
        assertEquals(666, result.freedAppCacheBytes);
        assertFalse(freshLog.exists());
        assertFalse(freshMotion.exists());
        assertTrue(recentPending.exists(), "In-flight pending capture < 1h old must survive manual clean");
        assertTrue(recentAppCache.exists(), "Recent host app cache < 1h old must survive manual clean");
        assertFalse(oldAppCache.exists());
    }

    @Test
    void measureUsageSeparatesCategoriesWithoutDoubleCounting() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();
        File extCacheDir = root.resolve("ext_cache").toFile();
        File extDownloads = root.resolve("ext_downloads").toFile();

        writeFile(filesDir.toPath().resolve("logs/locket-extra.log"), 100, NOW_MS);
        writeFile(extDownloads.toPath().resolve("locket-extra-20260101-000000.log"), 200, NOW_MS);
        writeFile(cacheDir.toPath().resolve("locket_motion/m.mp4"), 300, NOW_MS);
        writeFile(cacheDir.toPath().resolve("locket_nocrop/n.jpg"), 400, NOW_MS);
        writeFile(cacheDir.toPath().resolve(".locket_scrub_1.tmp"), 50, NOW_MS);
        writeFile(filesDir.toPath().resolve("locket_drafts/orphan.tmp"), 60, NOW_MS);
        writeFile(filesDir.toPath().resolve("locket_drafts/d_1.jpg"), 9999, NOW_MS); // excluded
        writeFile(cacheDir.toPath().resolve("coil/a.bin"), 700, NOW_MS);
        writeFile(extCacheDir.toPath().resolve("exo/b.bin"), 800, NOW_MS);

        LocketStorageCleaner.UsageStats stats = LocketStorageCleaner.measureUsage(
                filesDir, cacheDir, extCacheDir, extDownloads);

        assertEquals(300, stats.logBytes);
        assertEquals(300 + 400 + 50 + 60, stats.extensionCacheBytes);
        assertEquals(700 + 800, stats.appCacheBytes);
        assertEquals(300 + 810, stats.totalBytes(false));
        assertEquals(300 + 810 + 1500, stats.totalBytes(true));
    }

    @Test
    void midWindowFilesSurviveScheduledExtAndAppCachePruning() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();
        File extCacheDir = root.resolve("ext_cache").toFile();

        // 6h old files under a 24h policy: older than 1h grace, newer than 24h cutoff -> MUST survive
        long sixHoursAgo = NOW_MS - 6 * HOUR_MS;
        long thirtyHoursAgo = NOW_MS - 30 * HOUR_MS;

        File midMotion = writeFile(cacheDir.toPath().resolve("locket_motion/mid.mp4"), 400, sixHoursAgo);
        File midNoCrop = writeFile(cacheDir.toPath().resolve("locket_nocrop/mid.jpg"), 400, sixHoursAgo);
        File midScrub = writeFile(cacheDir.toPath().resolve(".locket_scrub_mid.tmp"), 100, sixHoursAgo);
        File midDraftTmp = writeFile(filesDir.toPath().resolve("locket_drafts/mid.tmp"), 100, sixHoursAgo);
        File midPending = writeFile(filesDir.toPath().resolve("drafts/u1/capture.pending.mid.mp4"), 200, sixHoursAgo);
        File midAppCache = writeFile(cacheDir.toPath().resolve("coil_cache/mid.bin"), 500, sixHoursAgo);
        File midExtAppCache = writeFile(extCacheDir.toPath().resolve("exo/mid.bin"), 600, sixHoursAgo);

        File expiredMotion = writeFile(cacheDir.toPath().resolve("locket_motion/old.mp4"), 300, thirtyHoursAgo);
        File expiredAppCache = writeFile(cacheDir.toPath().resolve("coil_cache/old.bin"), 700, thirtyHoursAgo);

        LocketStorageCleaner.Policy policy = new LocketStorageCleaner.Policy(0, 24, 0, true);
        LocketStorageCleaner.CleanupResult result = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, extCacheDir, null, policy, NOW_MS);

        assertEquals(1, result.deletedCacheFiles);
        assertEquals(300, result.freedCacheBytes);
        assertEquals(1, result.deletedAppCacheFiles);
        assertEquals(700, result.freedAppCacheBytes);

        assertTrue(midMotion.exists(), "6h-old extension cache file must survive 24h schedule");
        assertTrue(midNoCrop.exists(), "6h-old nocrop file must survive 24h schedule");
        assertTrue(midScrub.exists(), "6h-old scrub temp must survive 24h schedule");
        assertTrue(midDraftTmp.exists(), "6h-old draft tmp must survive 24h schedule");
        assertTrue(midPending.exists(), "6h-old pending capture must survive 24h schedule");
        assertTrue(midAppCache.exists(), "6h-old host app cache must survive 24h schedule");
        assertTrue(midExtAppCache.exists(), "6h-old external app cache must survive 24h schedule");
        assertFalse(expiredMotion.exists());
        assertFalse(expiredAppCache.exists());
    }

    @Test
    void pendingCaptureDirectoryWithMixedAgesAndEmptyExtDirsSurviveIncludeAppCache() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();

        // Pending capture directory in cacheDir with 1 old (30h) + 1 fresh (10m) file
        File mixedDir = cacheDir.toPath().resolve("capture.pending.mixed").toFile();
        File mixedOld = writeFile(mixedDir.toPath().resolve("part_old.bin"), 500, NOW_MS - 30 * HOUR_MS);
        File mixedFresh = writeFile(mixedDir.toPath().resolve("part_fresh.bin"), 700, NOW_MS - 10 * 60_000L);

        // Completely expired pending capture directory in cacheDir -> should be deleted as EXT_CACHE, not APP_CACHE
        File expiredDir = cacheDir.toPath().resolve("capture.pending.expired").toFile();
        File expiredPart = writeFile(expiredDir.toPath().resolve("part.bin"), 300, NOW_MS - 30 * HOUR_MS);
        assertTrue(expiredDir.setLastModified(NOW_MS - 30 * HOUR_MS));

        // Empty extension cache directories
        File motionDir = cacheDir.toPath().resolve("locket_motion").toFile();
        File nocropDir = cacheDir.toPath().resolve("locket_nocrop").toFile();
        assertTrue(motionDir.mkdirs());
        assertTrue(nocropDir.mkdirs());

        // Ordinary old app cache file
        File oldAppFile = writeFile(cacheDir.toPath().resolve("okhttp/stale.bin"), 900, NOW_MS - 30 * HOUR_MS);

        // Measurement must classify pending dirs as extensionCacheBytes, NOT appCacheBytes
        LocketStorageCleaner.UsageStats before = LocketStorageCleaner.measureUsage(filesDir, cacheDir, null, null);
        assertEquals(500 + 700 + 300, before.extensionCacheBytes);
        assertEquals(900, before.appCacheBytes);

        // Scheduled prune with includeAppCache = true
        LocketStorageCleaner.Policy policy = new LocketStorageCleaner.Policy(0, 24, 0, true);
        LocketStorageCleaner.CleanupResult result = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, null, null, policy, NOW_MS);

        assertEquals(1, result.deletedCacheFiles);
        assertEquals(300, result.freedCacheBytes);
        assertEquals(1, result.deletedAppCacheFiles);
        assertEquals(900, result.freedAppCacheBytes);

        assertTrue(mixedDir.isDirectory(), "Mixed-age capture.pending.* dir must survive includeAppCache");
        assertTrue(mixedOld.exists(), "Old file inside mixed-age capture.pending.* dir must NOT be deleted by appCache pass");
        assertTrue(mixedFresh.exists(), "Fresh file inside mixed-age capture.pending.* dir must survive");
        assertFalse(expiredPart.exists());
        assertFalse(expiredDir.exists());
        assertFalse(oldAppFile.exists());
        assertTrue(motionDir.isDirectory(), "Empty locket_motion dir must survive includeAppCache");
        assertTrue(nocropDir.isDirectory(), "Empty locket_nocrop dir must survive includeAppCache");

        // Manual clean with includeAppCache = true must ALSO preserve empty ext dirs & mixed pending dir
        LocketStorageCleaner.CleanupResult manual = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, null, null, LocketStorageCleaner.Policy.forManualClean(true), NOW_MS);
        assertEquals(0, manual.totalDeletedFiles());
        assertTrue(mixedDir.isDirectory());
        assertTrue(mixedOld.exists());
        assertTrue(mixedFresh.exists());
        assertTrue(motionDir.isDirectory());
        assertTrue(nocropDir.isDirectory());
    }

    @Test
    void manualCleanGuardsRecentDraftAndScrubTempsAndAlwaysClearsActiveLog() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();

        // Notice: NO locket-extra.log file exists on disk!
        File freshDraftTmp = writeFile(filesDir.toPath().resolve("locket_drafts/drafts.json.tmp"), 111, NOW_MS - 10 * 60_000L);
        File staleDraftTmp = writeFile(filesDir.toPath().resolve("locket_drafts/old.jpg.tmp"), 222, NOW_MS - 2 * HOUR_MS);
        File freshScrubCache = writeFile(cacheDir.toPath().resolve(".locket_scrub_fresh.tmp"), 333, NOW_MS - 5 * 60_000L);
        File staleScrubFiles = writeFile(filesDir.toPath().resolve(".locket_scrub_old.tmp"), 444, NOW_MS - 2 * HOUR_MS);
        File protectedDraft = writeFile(filesDir.toPath().resolve("locket_drafts/drafts.json"), 555, NOW_MS - 200 * HOUR_MS);

        AtomicInteger clearCalls = new AtomicInteger();
        LocketStorageCleaner.Policy manual = LocketStorageCleaner.Policy.forManualClean(true);
        LocketStorageCleaner.CleanupResult result = LocketStorageCleaner.pruneStorageInternal(
                filesDir, cacheDir, null, null, manual, NOW_MS, clearCalls::incrementAndGet);

        assertEquals(1, clearCalls.get(),
                "manualClean must invoke clearActiveLogAction unconditionally even without locket-extra.log on disk");
        assertEquals(2, result.deletedCacheFiles);
        assertEquals(222 + 444, result.freedCacheBytes);
        assertEquals(0, result.deletedAppCacheFiles);

        assertTrue(freshDraftTmp.exists(), "In-flight locket_drafts/*.tmp < 1h old must survive manualClean");
        assertFalse(staleDraftTmp.exists(), "Stale locket_drafts/*.tmp >= 1h old should be deleted");
        assertTrue(freshScrubCache.exists(), "In-flight .locket_scrub_*.tmp < 1h old must survive manualClean");
        assertFalse(staleScrubFiles.exists(), "Stale .locket_scrub_*.tmp >= 1h old should be deleted");
        assertTrue(protectedDraft.exists(), "drafts.json must never be deleted");
    }

    @Test
    void symlinksAreSkippedByMeasurementAndPruning() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();
        File outsideTarget = writeFile(root.resolve("outside_secret.bin"), 1024, NOW_MS - 48 * HOUR_MS);
        File motionDir = cacheDir.toPath().resolve("locket_motion").toFile();
        assertTrue(motionDir.mkdirs());

        Path linkPath = motionDir.toPath().resolve("evil_link.mp4");
        try {
            Files.createSymbolicLink(linkPath, outsideTarget.toPath());
        } catch (UnsupportedOperationException | IOException | SecurityException e) {
            Assumptions.assumeTrue(false, "OS/user does not permit creating symlinks: " + e.getMessage());
            return;
        }

        assertTrue(LocketStorageCleaner.isSymlink(linkPath.toFile()));
        assertTrue(LocketStorageCleaner.isSymlinkByCanonicalPath(linkPath.toFile()));
        assertFalse(LocketStorageCleaner.isSymlinkByCanonicalPath(outsideTarget));

        LocketStorageCleaner.UsageStats stats = LocketStorageCleaner.measureUsage(filesDir, cacheDir, null, null);
        assertEquals(0L, stats.extensionCacheBytes, "Symlink must not be counted in usage");

        LocketStorageCleaner.CleanupResult result = LocketStorageCleaner.pruneStorage(
                filesDir, cacheDir, null, null, LocketStorageCleaner.Policy.forManualClean(true), NOW_MS);
        assertEquals(0, result.totalDeletedFiles());
        assertTrue(Files.isSymbolicLink(linkPath), "Symlink must not be deleted");
        assertTrue(outsideTarget.exists(), "Symlink target outside cache must never be touched");
    }

    @Test
    void symlinkChecksHandleRegularFilesAndFailClosedOnInvalidPaths() throws Exception {
        File regular = writeFile(root.resolve("regular.txt"), 16, NOW_MS);
        assertFalse(LocketStorageCleaner.isSymlink(null));
        assertFalse(LocketStorageCleaner.isSymlink(regular));
        assertFalse(LocketStorageCleaner.isSymlinkByCanonicalPath(regular));

        // Embedded NUL byte triggers InvalidPathException / IOException -> must fail closed (true)
        File invalid = new File(root.toFile(), "bad\0name");
        assertTrue(LocketStorageCleaner.isSymlink(invalid),
                "isSymlink must fail closed on InvalidPathException");
        assertTrue(LocketStorageCleaner.isSymlinkByCanonicalPath(invalid),
                "isSymlinkByCanonicalPath must fail closed on IOException");
    }

    @Test
    void scheduledCleanupThrottlingRespectsOneHourWindowAndPolicyWork() {
        LocketStorageCleaner.Policy disabled = new LocketStorageCleaner.Policy(0, 0, 0, false);
        LocketStorageCleaner.Policy enabled = new LocketStorageCleaner.Policy(24, 0, 0, false);

        assertFalse(LocketStorageCleaner.shouldRunScheduledCleanup(null, NOW_MS, 0L));
        assertFalse(LocketStorageCleaner.shouldRunScheduledCleanup(disabled, NOW_MS, 0L));
        assertTrue(LocketStorageCleaner.shouldRunScheduledCleanup(enabled, NOW_MS, 0L));
        assertFalse(LocketStorageCleaner.shouldRunScheduledCleanup(enabled, NOW_MS, NOW_MS - 30 * 60_000L));
        assertFalse(LocketStorageCleaner.shouldRunScheduledCleanup(enabled, NOW_MS, NOW_MS - HOUR_MS + 1L));
        assertTrue(LocketStorageCleaner.shouldRunScheduledCleanup(enabled, NOW_MS, NOW_MS - HOUR_MS));
    }
}
