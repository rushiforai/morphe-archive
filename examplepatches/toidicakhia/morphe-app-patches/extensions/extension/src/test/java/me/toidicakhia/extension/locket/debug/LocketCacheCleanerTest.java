package me.toidicakhia.extension.locket.debug;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocketCacheCleanerTest {

    private static final long HOUR_MS = 3_600_000L;
    private static final long NOW_MS = 1_750_000_000_000L;

    @TempDir
    Path root;

    private File writeFile(Path path, int size, long lastModifiedMs) throws IOException {
        Files.createDirectories(path.getParent());
        Files.write(path, new byte[size]);
        File file = path.toFile();
        assertTrue(file.setLastModified(lastModifiedMs));
        return file;
    }

    @Test
    void pruneAppCacheEnforcesGracePeriodAndPreservesLogsAndUserData() throws Exception {
        File filesDir = root.resolve("files").toFile();
        File cacheDir = root.resolve("cache").toFile();
        File extCacheDir = root.resolve("ext_cache").toFile();

        File oldCache = writeFile(cacheDir.toPath().resolve("okhttp/old.bin"), 1000, NOW_MS - 2 * HOUR_MS);
        File freshCache = writeFile(cacheDir.toPath().resolve("okhttp/fresh.bin"), 2000, NOW_MS - 10 * 60_000L);
        File oldExtCache = writeFile(extCacheDir.toPath().resolve("exo/chunk.bin"), 1500, NOW_MS - 2 * HOUR_MS);
        File oldFilesCoil = writeFile(filesDir.toPath().resolve("coil_cache/thumb.bin"), 500, NOW_MS - 2 * HOUR_MS);
        File freshFilesCoil = writeFile(filesDir.toPath().resolve("coil_cache/new.bin"), 600, NOW_MS - 10 * 60_000L);

        // Must never be deleted by app cache clean:
        File activeLog = writeFile(filesDir.toPath().resolve("logs/locket-extra.log"), 300, NOW_MS - 48 * HOUR_MS);
        File motionCache = writeFile(cacheDir.toPath().resolve("locket_motion/m.mp4"), 400, NOW_MS - 48 * HOUR_MS);
        File pendingCapture = writeFile(cacheDir.toPath().resolve("u1/capture.pending.mp4"), 700, NOW_MS - 48 * HOUR_MS);
        File customFont = writeFile(filesDir.toPath().resolve("akira_custom_font.ttf"), 800, NOW_MS - 48 * HOUR_MS);
        File bookmark = writeFile(filesDir.toPath().resolve("locket_bookmarks/index.json"), 900, NOW_MS - 48 * HOUR_MS);

        long freed = LocketStorageCleaner.pruneAppCache(filesDir, cacheDir, extCacheDir, NOW_MS);
        assertEquals(3000L, freed);
        assertFalse(oldCache.exists());
        assertFalse(oldExtCache.exists());
        assertFalse(oldFilesCoil.exists());
        assertTrue(freshCache.exists());
        assertTrue(freshFilesCoil.exists());
        assertTrue(activeLog.exists());
        assertTrue(motionCache.exists());
        assertTrue(pendingCapture.exists());
        assertTrue(customFont.exists());
        assertTrue(bookmark.exists());
    }

    @Test
    void dirSizeAndDeleteChildrenRespectMaxDepth() throws Exception {
        Path current = root.resolve("deep");
        for (int i = 0; i <= LocketStorageCleaner.MAX_SCAN_DEPTH + 2; i++) {
            current = current.resolve("d" + i);
        }
        File deepFile = writeFile(current.resolve("beyond.bin"), 123, NOW_MS);
        File shallowFile = writeFile(root.resolve("deep/top.bin"), 45, NOW_MS);

        assertEquals(45L, LocketCacheCleaner.dirSize(root.resolve("deep").toFile()));
        LocketCacheCleaner.deleteChildren(root.resolve("deep").toFile());
        assertFalse(shallowFile.exists());
        assertTrue(deepFile.exists(), "Files beyond MAX_SCAN_DEPTH should not be traversed or deleted");
    }

    @Test
    void dirSizeAndDeleteChildrenSkipSymlinksWhenSupported() throws Exception {
        File outsideDir = root.resolve("outside").toFile();
        File outsideFile = writeFile(outsideDir.toPath().resolve("keep.bin"), 777, NOW_MS);
        File cacheDir = root.resolve("cache").toFile();
        Files.createDirectories(cacheDir.toPath());
        Path linkPath = cacheDir.toPath().resolve("link_to_outside");
        try {
            Files.createSymbolicLink(linkPath, outsideDir.toPath());
        } catch (UnsupportedOperationException | SecurityException | IOException ex) {
            Assumptions.assumeTrue(false, "Symlinks unavailable in test environment: " + ex.getMessage());
        }

        assertEquals(0L, LocketCacheCleaner.dirSize(cacheDir));
        LocketCacheCleaner.deleteChildren(cacheDir);
        assertTrue(outsideFile.exists(), "Symlink target must never be deleted");
    }
}
