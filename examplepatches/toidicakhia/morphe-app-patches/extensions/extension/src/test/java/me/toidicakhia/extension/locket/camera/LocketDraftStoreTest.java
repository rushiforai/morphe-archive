package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

class LocketDraftStoreTest {

    @AfterEach
    void tearDown() throws Exception {
        LocketDraftStore.initDir(null);
        LocketDraftController.resetForTest();
        resetSettingsState(null, false);
    }

    @Test
    void testSavePhotoAndVideoDraftPersistsAcrossReload(@TempDir Path tempDir) throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        byte[] photoBytes = "fake-jpeg-photo-payload".getBytes(StandardCharsets.UTF_8);
        byte[] posterBytes = "fake-jpeg-poster-payload".getBytes(StandardCharsets.UTF_8);
        byte[] videoBytes = "fake-mp4-video-payload-123456".getBytes(StandardCharsets.UTF_8);

        File srcPhoto = writeBytes(new File(srcDir, "photo.jpg"), photoBytes);
        File srcPoster = writeBytes(new File(srcDir, "poster.jpg"), posterBytes);
        File srcVideo = writeBytes(new File(srcDir, "clip.mp4"), videoBytes);

        LocketDraftStore.initDir(storeDir);

        LocketDraftStore.DraftRecord photoDraft =
                LocketDraftStore.saveFilesSync(srcPhoto, null, 0L, "morning coffee");
        assertNotNull(photoDraft);
        assertFalse(photoDraft.isVideo());
        assertEquals(0L, photoDraft.durationMs);
        assertEquals("morning coffee", photoDraft.caption);

        LocketDraftStore.DraftRecord videoDraft =
                LocketDraftStore.saveFilesSync(srcPoster, srcVideo, 4321L, "sunset clip");
        assertNotNull(videoDraft);
        assertTrue(videoDraft.isVideo());
        assertEquals(4321L, videoDraft.durationMs);
        assertEquals("sunset clip", videoDraft.caption);

        assertEquals(2, LocketDraftStore.getDraftCount());
        assertEquals(2, LocketDraftStore.getDraftCountFast());

        // Re-initialize store on same directory to verify persistence across process reload.
        LocketDraftStore.initDir(storeDir);
        List<LocketDraftStore.DraftRecord> reloaded = LocketDraftStore.listDrafts();
        assertEquals(2, reloaded.size());
        assertEquals(2, LocketDraftStore.getDraftCountFast());

        // Newest-first ordering: videoDraft first, photoDraft second.
        LocketDraftStore.DraftRecord first = reloaded.get(0);
        assertEquals(videoDraft.id, first.id);
        assertTrue(first.isVideo());
        assertEquals(4321L, first.durationMs);
        assertEquals("sunset clip", first.caption);
        File storedPoster = LocketDraftStore.getImageFile(first);
        File storedVideo = LocketDraftStore.getVideoFile(first);
        assertNotNull(storedPoster);
        assertNotNull(storedVideo);
        assertTrue(storedPoster.isFile());
        assertTrue(storedVideo.isFile());
        assertArrayEquals(posterBytes, Files.readAllBytes(storedPoster.toPath()));
        assertArrayEquals(videoBytes, Files.readAllBytes(storedVideo.toPath()));

        LocketDraftStore.DraftRecord second = reloaded.get(1);
        assertEquals(photoDraft.id, second.id);
        assertFalse(second.isVideo());
        assertEquals(0L, second.durationMs);
        assertEquals("morning coffee", second.caption);
        File storedPhoto = LocketDraftStore.getImageFile(second);
        assertNotNull(storedPhoto);
        assertTrue(storedPhoto.isFile());
        assertNull(LocketDraftStore.getVideoFile(second));
        assertArrayEquals(photoBytes, Files.readAllBytes(storedPhoto.toPath()));
    }

    @Test
    void testEvictsOldestBeyondMaxDrafts(@TempDir Path tempDir) throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        LocketDraftStore.initDir(storeDir);

        File firstEvictedImg = null;
        File firstEvictedVid = null;
        File secondEvictedImg = null;
        LocketDraftStore.DraftRecord newest = null;

        for (int i = 0; i < LocketDraftStore.MAX_DRAFTS + 2; i++) {
            File img = writeBytes(
                    new File(srcDir, "img_" + i + ".jpg"),
                    ("photo-" + i).getBytes(StandardCharsets.UTF_8));
            File vid = (i == 0)
                    ? writeBytes(
                    new File(srcDir, "vid_" + i + ".mp4"),
                    ("video-" + i).getBytes(StandardCharsets.UTF_8))
                    : null;
            LocketDraftStore.DraftRecord rec =
                    LocketDraftStore.saveFilesSync(img, vid, vid != null ? 1500L : 0L, "cap-" + i);
            assertNotNull(rec);
            if (i == 0) {
                firstEvictedImg = LocketDraftStore.getImageFile(rec);
                firstEvictedVid = LocketDraftStore.getVideoFile(rec);
            } else if (i == 1) {
                secondEvictedImg = LocketDraftStore.getImageFile(rec);
            }
            newest = rec;
        }

        assertEquals(LocketDraftStore.MAX_DRAFTS, LocketDraftStore.getDraftCount());
        assertEquals(LocketDraftStore.MAX_DRAFTS, LocketDraftStore.getDraftCountFast());
        List<LocketDraftStore.DraftRecord> drafts = LocketDraftStore.listDrafts();
        assertEquals(LocketDraftStore.MAX_DRAFTS, drafts.size());
        assertEquals(newest.id, drafts.get(0).id);

        assertNotNull(firstEvictedImg);
        assertNotNull(firstEvictedVid);
        assertNotNull(secondEvictedImg);
        assertFalse(firstEvictedImg.exists(), "Oldest evicted image must be deleted on disk");
        assertFalse(firstEvictedVid.exists(), "Oldest evicted video must be deleted on disk");
        assertFalse(secondEvictedImg.exists(), "Second oldest evicted image must be deleted on disk");
    }

    @Test
    void testRejectsOversizedOrEmptyFilesAndTraversalNames(@TempDir Path tempDir) throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        LocketDraftStore.initDir(storeDir);

        File emptyFile = new File(srcDir, "empty.jpg");
        assertTrue(emptyFile.createNewFile());
        assertNull(LocketDraftStore.saveFilesSync(emptyFile, null, 0L, "empty"));

        File oversizedFile = new File(srcDir, "huge.jpg");
        try (RandomAccessFile raf = new RandomAccessFile(oversizedFile, "rw")) {
            raf.setLength(LocketDraftStore.MAX_MEDIA_BYTES + 1L);
        }
        assertNull(LocketDraftStore.saveFilesSync(oversizedFile, null, 0L, "huge"));

        File validImg = writeBytes(
                new File(srcDir, "valid.jpg"),
                "valid-jpeg".getBytes(StandardCharsets.UTF_8));
        assertNull(LocketDraftStore.saveFilesSync(validImg, emptyFile, 1000L, "empty-video"));
        assertNull(LocketDraftStore.saveFilesSync(validImg, oversizedFile, 1000L, "huge-video"));
        assertEquals(0, LocketDraftStore.getDraftCount());

        assertFalse(LocketDraftStore.isSafeFileName("../evil.jpg"));
        assertFalse(LocketDraftStore.isSafeFileName("a/b.jpg"));
        assertFalse(LocketDraftStore.isSafeFileName("a\\b.jpg"));
        assertFalse(LocketDraftStore.isSafeFileName("evil\0.jpg"));
        assertFalse(LocketDraftStore.isSafeFileName("."));
        assertFalse(LocketDraftStore.isSafeFileName("drafts.json"));
        assertFalse(LocketDraftStore.isSafeFileName("drafts.json.tmp"));
        assertFalse(LocketDraftStore.isSafeFileName(""));
        assertFalse(LocketDraftStore.isSafeFileName(null));
        assertTrue(LocketDraftStore.isSafeFileName("d_1_1.jpg"));
    }

    @Test
    void testUpdateCaptionDeleteAndClearAll(@TempDir Path tempDir) throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        LocketDraftStore.initDir(storeDir);

        File img1 = writeBytes(new File(srcDir, "1.jpg"), "one".getBytes(StandardCharsets.UTF_8));
        File img2 = writeBytes(new File(srcDir, "2.jpg"), "two".getBytes(StandardCharsets.UTF_8));
        File vid2 = writeBytes(new File(srcDir, "2.mp4"), "two-mp4".getBytes(StandardCharsets.UTF_8));
        File img3 = writeBytes(new File(srcDir, "3.jpg"), "three".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.DraftRecord d1 = LocketDraftStore.saveFilesSync(img1, null, 0L, "initial");
        LocketDraftStore.DraftRecord d2 = LocketDraftStore.saveFilesSync(img2, vid2, 2000L, "clip");
        LocketDraftStore.DraftRecord d3 = LocketDraftStore.saveFilesSync(img3, null, 0L, "third");
        assertNotNull(d1);
        assertNotNull(d2);
        assertNotNull(d3);

        String originalImageFileName = d1.imageFileName;
        assertTrue(LocketDraftStore.updateCaption(d1.id, "updated caption"));
        assertFalse(LocketDraftStore.updateCaption("nonexistent-id", "ignored"));

        // Verify caption updated in-place without changing imageFileName across reload.
        LocketDraftStore.initDir(storeDir);
        LocketDraftStore.DraftRecord reloadedD1 = LocketDraftStore.listDrafts().stream()
                .filter(r -> d1.id.equals(r.id))
                .findFirst()
                .orElse(null);
        assertNotNull(reloadedD1);
        assertEquals("updated caption", reloadedD1.caption);
        assertEquals(originalImageFileName, reloadedD1.imageFileName);

        // Delete single video draft and verify both image + video files are removed on disk.
        File d2Img = LocketDraftStore.getImageFile(d2);
        File d2Vid = LocketDraftStore.getVideoFile(d2);
        assertNotNull(d2Img);
        assertNotNull(d2Vid);
        assertTrue(d2Img.isFile());
        assertTrue(d2Vid.isFile());
        assertTrue(LocketDraftStore.deleteDraft(d2.id));
        assertFalse(LocketDraftStore.deleteDraft(d2.id));
        assertFalse(d2Img.exists());
        assertFalse(d2Vid.exists());
        assertEquals(2, LocketDraftStore.getDraftCount());

        // clearAll removes index and all remaining media files.
        LocketDraftStore.clearAll();
        assertEquals(0, LocketDraftStore.getDraftCount());
        assertEquals(0, LocketDraftStore.getDraftCountFast());
        assertTrue(LocketDraftStore.listDrafts().isEmpty());
        File[] remaining = storeDir.listFiles();
        assertEquals(0, remaining == null ? 0 : remaining.length);
    }

    @Test
    void testPersistenceFailureRollsBackAndKeepsEvictedFiles(@TempDir Path tempDir)
            throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        LocketDraftStore.initDir(storeDir);

        LocketDraftStore.DraftRecord oldest = null;
        for (int i = 0; i < LocketDraftStore.MAX_DRAFTS; i++) {
            File img = writeBytes(
                    new File(srcDir, "img_" + i + ".jpg"),
                    ("draft-" + i).getBytes(StandardCharsets.UTF_8));
            LocketDraftStore.DraftRecord rec =
                    LocketDraftStore.saveFilesSync(img, null, 0L, "c-" + i);
            assertNotNull(rec);
            if (i == 0) {
                oldest = rec;
            }
        }
        assertNotNull(oldest);
        File oldestFile = LocketDraftStore.getImageFile(oldest);
        assertNotNull(oldestFile);
        assertTrue(oldestFile.isFile());

        // Block drafts.json.tmp with a non-empty directory so writeAtomicUtf8 fails deterministically.
        File tmpBlocker = new File(storeDir, "drafts.json.tmp");
        assertTrue(tmpBlocker.mkdir());
        File blockerLock = writeBytes(
                new File(tmpBlocker, "lock"), "x".getBytes(StandardCharsets.UTF_8));
        assertTrue(blockerLock.isFile());

        File extraImg = writeBytes(
                new File(srcDir, "extra.jpg"),
                "draft-26".getBytes(StandardCharsets.UTF_8));
        assertNull(LocketDraftStore.saveFilesSync(extraImg, null, 0L, "should-fail"));

        assertEquals(LocketDraftStore.MAX_DRAFTS, LocketDraftStore.getDraftCount());
        assertEquals(LocketDraftStore.MAX_DRAFTS, LocketDraftStore.getDraftCountFast());
        assertTrue(oldestFile.isFile(), "Evicted file must NOT be deleted when drafts.json fails");
        List<LocketDraftStore.DraftRecord> afterFail = LocketDraftStore.listDrafts();
        assertEquals(oldest.id, afterFail.get(afterFail.size() - 1).id);

        // Verify no orphaned 26th .jpg file remained on disk.
        File[] jpgFiles = storeDir.listFiles((d, name) -> name.endsWith(".jpg"));
        assertNotNull(jpgFiles);
        assertEquals(LocketDraftStore.MAX_DRAFTS, jpgFiles.length);

        // Remove blocker and verify on-disk drafts.json reloads all 25 original drafts cleanly.
        assertTrue(blockerLock.delete());
        assertTrue(tmpBlocker.delete());
        LocketDraftStore.initDir(storeDir);
        List<LocketDraftStore.DraftRecord> reloaded = LocketDraftStore.listDrafts();
        assertEquals(LocketDraftStore.MAX_DRAFTS, reloaded.size());
        assertEquals(oldest.id, reloaded.get(reloaded.size() - 1).id);
    }

    @Test
    void testConcurrentSaveAndClearAllLeavesConsistentState(@TempDir Path tempDir)
            throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        File srcPhoto = writeBytes(
                new File(srcDir, "photo.jpg"),
                "concurrent-photo-payload".getBytes(StandardCharsets.UTF_8));
        File srcVideo = writeBytes(
                new File(srcDir, "video.mp4"),
                "concurrent-video-payload".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CountDownLatch startGate = new CountDownLatch(1);
            Future<?> saver = pool.submit(() -> {
                awaitQuietly(startGate);
                for (int i = 0; i < 20; i++) {
                    LocketDraftStore.saveFilesSync(
                            srcPhoto, (i % 2 == 0) ? srcVideo : null, 1200L, "race-" + i);
                }
            });
            Future<?> clearer = pool.submit(() -> {
                awaitQuietly(startGate);
                for (int i = 0; i < 20; i++) {
                    LocketDraftStore.clearAll();
                }
            });

            startGate.countDown();
            saver.get(15, TimeUnit.SECONDS);
            clearer.get(15, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }

        List<LocketDraftStore.DraftRecord> snapshot = LocketDraftStore.listDrafts();
        for (LocketDraftStore.DraftRecord rec : snapshot) {
            File img = LocketDraftStore.getImageFile(rec);
            assertNotNull(img);
            assertTrue(img.isFile(), "Every indexed draft image must exist on disk");
            if (rec.isVideo()) {
                File vid = LocketDraftStore.getVideoFile(rec);
                assertNotNull(vid);
                assertTrue(vid.isFile(), "Every indexed draft video must exist on disk");
            }
        }

        // Reload from disk and verify drafts.json matches the in-memory snapshot exactly.
        List<String> expectedIds = new ArrayList<>();
        for (LocketDraftStore.DraftRecord rec : snapshot) {
            expectedIds.add(rec.id);
        }
        LocketDraftStore.initDir(storeDir);
        List<LocketDraftStore.DraftRecord> reloaded = LocketDraftStore.listDrafts();
        List<String> reloadedIds = new ArrayList<>();
        for (LocketDraftStore.DraftRecord rec : reloaded) {
            reloadedIds.add(rec.id);
        }
        assertEquals(expectedIds, reloadedIds);
    }

    @Test
    void testControllerRespectsPatchAppliedPauseAndEnabledGuards() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        resetSettingsState(prefs, false);
        LocketDraftController.resetForTest();

        AtomicInteger listenerCalls = new AtomicInteger(0);
        LocketDraftController.setStateChangeListener(listenerCalls::incrementAndGet);

        FakeCaptureState withDraft = new FakeCaptureState(new Object());
        FakeCaptureState withoutDraft = new FakeCaptureState(null);
        Object fakeVm = new Object();

        // 1. Patch not yet applied: hooks skip reflection/listener, VM ref still retained.
        LocketDraftController.onCaptureViewModelCreated(fakeVm);
        assertSame(fakeVm, LocketDraftController.getCaptureViewModelForTest());
        LocketDraftController.onCaptureStateUpdated(withDraft);
        assertFalse(LocketDraftController.hasActiveComposerDraft());
        assertEquals(0, listenerCalls.get());

        // 2. Patch applied & active: state transitions update flag and notify listener.
        LocketSettings.markMomentDraftsPatchApplied();
        LocketDraftController.onCaptureStateUpdated(withDraft);
        assertTrue(LocketDraftController.hasActiveComposerDraft());
        assertEquals(1, listenerCalls.get());

        LocketDraftController.onCaptureStateUpdated(withoutDraft);
        assertFalse(LocketDraftController.hasActiveComposerDraft());
        assertEquals(2, listenerCalls.get());

        LocketDraftController.onCaptureStateUpdated(withDraft);
        assertTrue(LocketDraftController.hasActiveComposerDraft());
        assertEquals(3, listenerCalls.get());

        // 3. Global pause enabled: hasActiveComposerDraft() is false & updates are ignored.
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        assertFalse(LocketDraftController.hasActiveComposerDraft());
        LocketDraftController.onCaptureStateUpdated(withoutDraft);
        assertEquals(3, listenerCalls.get());

        // 4. Unpaused but Moment drafts toggle disabled: still inactive & ignored.
        prefs.edit()
                .putBoolean(LocketSettings.PAUSED.key(), false)
                .putBoolean(LocketSettings.MOMENT_DRAFTS.key(), false)
                .apply();
        assertFalse(LocketDraftController.hasActiveComposerDraft());
        LocketDraftController.onCaptureStateUpdated(withoutDraft);
        assertEquals(3, listenerCalls.get());

        // 5. Re-enabled: active again and VM reference preserved.
        prefs.edit().putBoolean(LocketSettings.MOMENT_DRAFTS.key(), true).apply();
        assertTrue(LocketDraftController.hasActiveComposerDraft());
        assertSame(fakeVm, LocketDraftController.getCaptureViewModelForTest());
    }

    @Test
    void testSyncFromViewModelRefreshesStaleComposerDraftAfterToggle() throws Exception {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        resetSettingsState(prefs, true);
        LocketDraftController.resetForTest();

        FakeStateFlow stateFlow = new FakeStateFlow(new FakeCaptureState(new Object()));
        FakeCaptureViewModel vm = new FakeCaptureViewModel(stateFlow);

        LocketDraftController.onCaptureViewModelCreated(vm);
        assertTrue(LocketDraftController.hasActiveComposerDraft());

        // Toggle Moment drafts off; composer transitions to empty while hooks are bypassed.
        prefs.edit().putBoolean(LocketSettings.MOMENT_DRAFTS.key(), false).apply();
        stateFlow.value = new FakeCaptureState(null);
        LocketDraftController.onCaptureStateUpdated(stateFlow.value);
        // syncFromViewModel is a no-op while inactive.
        LocketDraftController.syncFromViewModel();
        assertFalse(LocketDraftController.hasActiveComposerDraft());

        // Toggle Moment drafts back on; stale cached flag would still be true until resynced.
        prefs.edit().putBoolean(LocketSettings.MOMENT_DRAFTS.key(), true).apply();
        assertTrue(LocketDraftController.hasActiveComposerDraft());

        LocketDraftController.syncFromViewModel();
        assertFalse(LocketDraftController.hasActiveComposerDraft());

        // Transition back to a live draft while paused, then unpause and resync.
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        stateFlow.value = new FakeCaptureState(new Object());
        LocketDraftController.syncFromViewModel();
        assertFalse(LocketDraftController.hasActiveComposerDraft());

        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), false).apply();
        LocketDraftController.syncFromViewModel();
        assertTrue(LocketDraftController.hasActiveComposerDraft());
    }

    @Test
    void testDraftDialogFormattingHelpers() {
        assertEquals("0:00", LocketDraftDialog.formatDuration(0L));
        assertEquals("0:05", LocketDraftDialog.formatDuration(5_000L));
        assertEquals("1:05", LocketDraftDialog.formatDuration(65_000L));

        long now = 1_700_000_000_000L;
        assertEquals("Saved", LocketDraftDialog.formatRelativeTime(0L, now));
        assertEquals("Just now", LocketDraftDialog.formatRelativeTime(now - 20_000L, now));
        assertEquals("5m ago", LocketDraftDialog.formatRelativeTime(now - 5L * 60_000L, now));
        assertEquals("3h ago", LocketDraftDialog.formatRelativeTime(now - 3L * 3_600_000L, now));
        assertEquals("2d ago", LocketDraftDialog.formatRelativeTime(now - 2L * 86_400_000L, now));

        assertEquals("0 B", LocketDraftDialog.formatFileSize(-10L));
        assertEquals("512 B", LocketDraftDialog.formatFileSize(512L));
        assertEquals("2 KB", LocketDraftDialog.formatFileSize(2048L));
        assertEquals("1.5 MB", LocketDraftDialog.formatFileSize(1536L * 1024L));
    }

    @Test
    void testExecuteIoRunsOnDraftsIoThread() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> threadName = new AtomicReference<>();
        LocketDraftStore.executeIo(() -> {
            threadName.set(Thread.currentThread().getName());
            latch.countDown();
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS), "executeIo task did not complete");
        assertEquals("LocketDraftsIO", threadName.get());
    }

    @Test
    void testSweepsOrphanMediaAndTempFilesOnLoad(@TempDir Path tempDir) throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        File srcPhoto = writeBytes(
                new File(srcDir, "photo.jpg"),
                "valid-photo".getBytes(StandardCharsets.UTF_8));
        File srcPoster = writeBytes(
                new File(srcDir, "poster.jpg"),
                "valid-poster".getBytes(StandardCharsets.UTF_8));
        File srcVideo = writeBytes(
                new File(srcDir, "clip.mp4"),
                "valid-video".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        LocketDraftStore.DraftRecord photoDraft =
                LocketDraftStore.saveFilesSync(srcPhoto, null, 0L, "keep photo");
        LocketDraftStore.DraftRecord videoDraft =
                LocketDraftStore.saveFilesSync(srcPoster, srcVideo, 2500L, "keep video");
        assertNotNull(photoDraft);
        assertNotNull(videoDraft);

        File orphanJpg = writeBytes(new File(storeDir, "orphan.jpg"), "x".getBytes(StandardCharsets.UTF_8));
        File orphanMp4 = writeBytes(new File(storeDir, "orphan.mp4"), "y".getBytes(StandardCharsets.UTF_8));
        File orphanTmp = writeBytes(new File(storeDir, "d_999.jpg.tmp"), "z".getBytes(StandardCharsets.UTF_8));
        File indexTmp = writeBytes(new File(storeDir, "drafts.json.tmp"), "w".getBytes(StandardCharsets.UTF_8));
        File keepOther = writeBytes(new File(storeDir, "notes.txt"), "keep".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        List<LocketDraftStore.DraftRecord> reloaded = LocketDraftStore.listDrafts();
        assertEquals(2, reloaded.size());

        File keptPhoto = LocketDraftStore.getImageFile(photoDraft);
        File keptPoster = LocketDraftStore.getImageFile(videoDraft);
        File keptVideo = LocketDraftStore.getVideoFile(videoDraft);
        assertNotNull(keptPhoto);
        assertNotNull(keptPoster);
        assertNotNull(keptVideo);
        assertTrue(keptPhoto.isFile());
        assertTrue(keptPoster.isFile());
        assertTrue(keptVideo.isFile());
        assertTrue(new File(storeDir, "drafts.json").isFile());
        assertTrue(keepOther.isFile());

        assertFalse(orphanJpg.exists(), "Orphan .jpg must be swept on load");
        assertFalse(orphanMp4.exists(), "Orphan .mp4 must be swept on load");
        assertFalse(orphanTmp.exists(), "Orphan .tmp must be swept on load");
        assertFalse(indexTmp.exists(), "Orphan drafts.json.tmp must be swept on load");
    }

    @Test
    void testPruneOlderThanDeletesExpiredDraftsAndPersistsIndex(@TempDir Path tempDir)
            throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        File img1 = writeBytes(new File(srcDir, "1.jpg"), "one".getBytes(StandardCharsets.UTF_8));
        File img2 = writeBytes(new File(srcDir, "2.jpg"), "two".getBytes(StandardCharsets.UTF_8));
        File vid2 = writeBytes(new File(srcDir, "2.mp4"), "two-mp4".getBytes(StandardCharsets.UTF_8));
        File img3 = writeBytes(new File(srcDir, "3.jpg"), "three".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        LocketDraftStore.DraftRecord oldPhoto = LocketDraftStore.saveFilesSync(img1, null, 0L, "old-1");
        LocketDraftStore.DraftRecord oldVideo = LocketDraftStore.saveFilesSync(img2, vid2, 3000L, "old-2");
        LocketDraftStore.DraftRecord freshPhoto = LocketDraftStore.saveFilesSync(img3, null, 0L, "fresh");
        assertNotNull(oldPhoto);
        assertNotNull(oldVideo);
        assertNotNull(freshPhoto);

        long nowMs = 1_750_000_000_000L;
        long dayMs = 24L * 60L * 60L * 1000L;
        File indexFile = new File(storeDir, "drafts.json");
        String json = new String(Files.readAllBytes(indexFile.toPath()), StandardCharsets.UTF_8);
        org.json.JSONArray arr = new org.json.JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            org.json.JSONObject item = arr.getJSONObject(i);
            String id = item.getString("id");
            if (oldPhoto.id.equals(id) || oldVideo.id.equals(id)) {
                item.put("createdAtMs", nowMs - 10L * dayMs);
                item.put("updatedAtMs", nowMs - 10L * dayMs);
            } else {
                item.put("createdAtMs", nowMs - 1L * dayMs);
                item.put("updatedAtMs", nowMs - 1L * dayMs);
            }
        }
        Files.write(indexFile.toPath(), arr.toString().getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        assertEquals(0, LocketDraftStore.pruneOlderThan((android.content.Context) null, dayMs));
        assertEquals(0, LocketDraftStore.pruneOlderThan(nowMs, 0L));
        assertEquals(0, LocketDraftStore.pruneOlderThan(nowMs, -100L));

        int pruned = LocketDraftStore.pruneOlderThan(nowMs, 7L * dayMs);
        assertEquals(2, pruned);
        assertEquals(1, LocketDraftStore.getDraftCount());
        assertEquals(1, LocketDraftStore.getDraftCountFast());

        assertFalse(LocketDraftStore.getImageFile(oldPhoto).exists());
        assertFalse(LocketDraftStore.getImageFile(oldVideo).exists());
        assertFalse(LocketDraftStore.getVideoFile(oldVideo).exists());
        assertTrue(LocketDraftStore.getImageFile(freshPhoto).isFile());

        // Reload to verify persisted drafts.json reflects pruning.
        LocketDraftStore.initDir(storeDir);
        List<LocketDraftStore.DraftRecord> remaining = LocketDraftStore.listDrafts();
        assertEquals(1, remaining.size());
        assertEquals(freshPhoto.id, remaining.get(0).id);

        // Prune remaining draft as well.
        assertEquals(1, LocketDraftStore.pruneOlderThan(nowMs + 2L * dayMs, dayMs));
        assertEquals(0, LocketDraftStore.getDraftCount());
        assertFalse(LocketDraftStore.getImageFile(freshPhoto).exists());
        assertFalse(indexFile.exists());
    }

    @Test
    void interruptedIndexReplacementRestoresLastCommittedDraft(@TempDir Path tempDir) throws Exception {
        Path store = tempDir.resolve("store");
        LocketDraftStore.initDir(store.toFile());
        File source = writeBytes(tempDir.resolve("photo.jpg").toFile(), new byte[] {1});
        LocketDraftStore.DraftRecord draft = LocketDraftStore.saveFilesSync(source, null, 0L, "keep");
        assertNotNull(draft);
        Files.move(store.resolve("drafts.json"), store.resolve("drafts.json.bak"));
        Files.write(store.resolve("drafts.json.tmp"), "[]".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(store.toFile());
        assertEquals(draft.id, LocketDraftStore.listDrafts().get(0).id);
        assertTrue(LocketDraftStore.getImageFile(draft).isFile());
        assertTrue(Files.isRegularFile(store.resolve("drafts.json")));
    }

    @Test
    void incompleteIndexMustNotSweepRecoverableMedia(@TempDir Path tempDir) throws Exception {
        Path photo = Files.write(tempDir.resolve("draft.jpg"), new byte[] {1});
        for (String index : new String[] {"", "[{}]"}) {
            Files.write(tempDir.resolve("drafts.json"), index.getBytes(StandardCharsets.UTF_8));
            LocketDraftStore.initDir(tempDir.toFile());
            assertTrue(LocketDraftStore.listDrafts().isEmpty());
            assertTrue(Files.isRegularFile(photo));
        }
    }

    @Test
    void incompleteVideoRecordsKeepSurvivingMediaAfterSaveAndRestart(@TempDir Path tempDir)
            throws Exception {
        Path store = Files.createDirectory(tempDir.resolve("store"));
        File source = Files.write(tempDir.resolve("photo.jpg"), new byte[] {1}).toFile();
        Path poster = Files.write(store.resolve("surviving-poster.jpg"), new byte[] {2});
        Path video = Files.write(store.resolve("surviving-video.mp4"), new byte[] {3});
        String incomplete = "[{\"id\":\"no-video\",\"mediaType\":\"video\","
                + "\"imageFileName\":\"surviving-poster.jpg\",\"videoFileName\":\"missing.mp4\"},"
                + "{\"id\":\"no-poster\",\"mediaType\":\"video\","
                + "\"imageFileName\":\"missing.jpg\",\"videoFileName\":\"surviving-video.mp4\"}]";
        Files.write(store.resolve("drafts.json"), incomplete.getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(store.toFile());
        assertNotNull(LocketDraftStore.saveFilesSync(source, null, 0L, "new draft"));
        LocketDraftStore.initDir(store.toFile());
        assertEquals(1, LocketDraftStore.listDrafts().size());
        assertTrue(Files.isRegularFile(poster));
        assertTrue(Files.isRegularFile(video));
    }

    @Test
    void failedRecoveryCopyLeavesOriginalIndexAndCanBeRetried(@TempDir Path tempDir)
            throws Exception {
        Path store = Files.createDirectory(tempDir.resolve("store"));
        File source = Files.write(tempDir.resolve("photo.jpg"), new byte[] {1}).toFile();
        byte[] original = "{incomplete".getBytes(StandardCharsets.UTF_8);
        Path index = Files.write(store.resolve("drafts.json"), original);
        Path blockedBackup = Files.createDirectory(store.resolve("drafts.json.broken"));
        Path blocker = Files.write(blockedBackup.resolve("blocker"), new byte[] {2});

        LocketDraftStore.initDir(store.toFile());
        assertNull(LocketDraftStore.saveFilesSync(source, null, 0L, "new draft"));
        assertArrayEquals(original, Files.readAllBytes(index));
        assertTrue(LocketDraftStore.listDrafts().isEmpty());

        Files.delete(blocker);
        Files.delete(blockedBackup);
        LocketDraftStore.DraftRecord saved = LocketDraftStore.saveFilesSync(source, null, 0L, "new draft");
        assertNotNull(saved);
        LocketDraftStore.initDir(store.toFile());
        assertEquals(saved.id, LocketDraftStore.listDrafts().get(0).id);
    }

    @Test
    void testCorruptIndexPreservesExistingMediaFiles(@TempDir Path tempDir) throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        File srcPhoto = writeBytes(
                new File(srcDir, "photo.jpg"),
                "corrupt-keep-photo".getBytes(StandardCharsets.UTF_8));
        File srcPoster = writeBytes(
                new File(srcDir, "poster.jpg"),
                "corrupt-keep-poster".getBytes(StandardCharsets.UTF_8));
        File srcVideo = writeBytes(
                new File(srcDir, "clip.mp4"),
                "corrupt-keep-video".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        LocketDraftStore.DraftRecord photoDraft =
                LocketDraftStore.saveFilesSync(srcPhoto, null, 0L, "keep-photo");
        LocketDraftStore.DraftRecord videoDraft =
                LocketDraftStore.saveFilesSync(srcPoster, srcVideo, 2000L, "keep-video");
        assertNotNull(photoDraft);
        assertNotNull(videoDraft);

        File storedPhoto = LocketDraftStore.getImageFile(photoDraft);
        File storedPoster = LocketDraftStore.getImageFile(videoDraft);
        File storedVideo = LocketDraftStore.getVideoFile(videoDraft);
        assertNotNull(storedPhoto);
        assertNotNull(storedPoster);
        assertNotNull(storedVideo);

        File indexFile = new File(storeDir, "drafts.json");
        Files.write(indexFile.toPath(), "{not valid json".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        assertTrue(LocketDraftStore.listDrafts().isEmpty());
        // A new save writes a valid index; the older media must survive the start after it.
        assertNotNull(LocketDraftStore.saveFilesSync(srcPhoto, null, 0L, "after-corruption"));
        LocketDraftStore.initDir(storeDir);
        assertEquals(1, LocketDraftStore.listDrafts().size());
        assertTrue(storedPhoto.isFile(), "Corrupt drafts.json must not wipe existing .jpg media");
        assertTrue(storedPoster.isFile(), "Corrupt drafts.json must not wipe existing poster .jpg");
        assertTrue(storedVideo.isFile(), "Corrupt drafts.json must not wipe existing .mp4 media");
    }

    @Test
    void testOversizedIndexPreservesExistingMediaFiles(@TempDir Path tempDir) throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        File srcPhoto = writeBytes(
                new File(srcDir, "photo.jpg"),
                "oversized-keep-photo".getBytes(StandardCharsets.UTF_8));
        File srcPoster = writeBytes(
                new File(srcDir, "poster.jpg"),
                "oversized-keep-poster".getBytes(StandardCharsets.UTF_8));
        File srcVideo = writeBytes(
                new File(srcDir, "clip.mp4"),
                "oversized-keep-video".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        LocketDraftStore.DraftRecord photoDraft =
                LocketDraftStore.saveFilesSync(srcPhoto, null, 0L, "keep-photo");
        LocketDraftStore.DraftRecord videoDraft =
                LocketDraftStore.saveFilesSync(srcPoster, srcVideo, 2000L, "keep-video");
        assertNotNull(photoDraft);
        assertNotNull(videoDraft);

        File storedPhoto = LocketDraftStore.getImageFile(photoDraft);
        File storedPoster = LocketDraftStore.getImageFile(videoDraft);
        File storedVideo = LocketDraftStore.getVideoFile(videoDraft);
        assertNotNull(storedPhoto);
        assertNotNull(storedPoster);
        assertNotNull(storedVideo);

        File indexFile = new File(storeDir, "drafts.json");
        try (RandomAccessFile raf = new RandomAccessFile(indexFile, "rw")) {
            raf.setLength(4L * 1024L * 1024L + 1L);
        }

        LocketDraftStore.initDir(storeDir);
        assertTrue(LocketDraftStore.listDrafts().isEmpty());
        assertTrue(storedPhoto.isFile(), "Oversized drafts.json must not wipe existing .jpg media");
        assertTrue(storedPoster.isFile(), "Oversized drafts.json must not wipe existing poster .jpg");
        assertTrue(storedVideo.isFile(), "Oversized drafts.json must not wipe existing .mp4 media");
    }

    @Test
    void testPruneOlderThanCutoffBoundaryAndCreatedVsUpdated(@TempDir Path tempDir)
            throws Exception {
        File storeDir = tempDir.resolve("store").toFile();
        File srcDir = tempDir.resolve("src").toFile();
        assertTrue(srcDir.mkdirs());

        File img1 = writeBytes(new File(srcDir, "1.jpg"), "exact-cutoff".getBytes(StandardCharsets.UTF_8));
        File img2 = writeBytes(new File(srcDir, "2.jpg"), "before-cutoff".getBytes(StandardCharsets.UTF_8));
        File img3 = writeBytes(new File(srcDir, "3.jpg"), "after-cutoff".getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        LocketDraftStore.DraftRecord exactCutoff =
                LocketDraftStore.saveFilesSync(img1, null, 0L, "exact");
        LocketDraftStore.DraftRecord beforeCutoff =
                LocketDraftStore.saveFilesSync(img2, null, 0L, "before");
        LocketDraftStore.DraftRecord afterCutoff =
                LocketDraftStore.saveFilesSync(img3, null, 0L, "after");
        assertNotNull(exactCutoff);
        assertNotNull(beforeCutoff);
        assertNotNull(afterCutoff);

        long nowMs = 1_750_000_000_000L;
        long maxAgeMs = 7L * 24L * 60L * 60L * 1000L;
        long cutoffMs = nowMs - maxAgeMs;

        File indexFile = new File(storeDir, "drafts.json");
        String json = new String(Files.readAllBytes(indexFile.toPath()), StandardCharsets.UTF_8);
        org.json.JSONArray arr = new org.json.JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            org.json.JSONObject item = arr.getJSONObject(i);
            String id = item.getString("id");
            if (exactCutoff.id.equals(id)) {
                item.put("createdAtMs", cutoffMs);
                item.put("updatedAtMs", cutoffMs - 5_000L);
            } else if (beforeCutoff.id.equals(id)) {
                item.put("createdAtMs", cutoffMs - 1L);
                item.put("updatedAtMs", nowMs);
            } else {
                item.put("createdAtMs", cutoffMs + 1L);
                item.put("updatedAtMs", cutoffMs - 10_000L);
            }
        }
        Files.write(indexFile.toPath(), arr.toString().getBytes(StandardCharsets.UTF_8));

        LocketDraftStore.initDir(storeDir);
        assertEquals(0, LocketDraftStore.pruneOlderThan(nowMs, nowMs));
        assertEquals(0, LocketDraftStore.pruneOlderThan(nowMs, Long.MAX_VALUE));

        int pruned = LocketDraftStore.pruneOlderThan(nowMs, maxAgeMs);
        assertEquals(1, pruned, "Only createdAtMs < cutoffMs should be pruned");

        List<LocketDraftStore.DraftRecord> remaining = LocketDraftStore.listDrafts();
        assertEquals(2, remaining.size());
        Set<String> remainingIds = new HashSet<>();
        for (LocketDraftStore.DraftRecord rec : remaining) {
            remainingIds.add(rec.id);
        }
        assertTrue(remainingIds.contains(exactCutoff.id),
                "Draft with createdAtMs == cutoffMs must be kept even if updatedAtMs < cutoffMs");
        assertTrue(remainingIds.contains(afterCutoff.id),
                "Draft with createdAtMs > cutoffMs must be kept even if updatedAtMs < cutoffMs");
        assertFalse(remainingIds.contains(beforeCutoff.id),
                "Draft with createdAtMs < cutoffMs must be pruned even if updatedAtMs == nowMs");
        assertFalse(LocketDraftStore.getImageFile(beforeCutoff).exists());
        assertTrue(LocketDraftStore.getImageFile(exactCutoff).isFile());
        assertTrue(LocketDraftStore.getImageFile(afterCutoff).isFile());
    }

    @Test
    void testComputePreviewSampleSizeCapsAtMaxEdge() {
        assertEquals(1, LocketDraftController.computePreviewSampleSize(1080, 1080, 1080));
        assertEquals(1, LocketDraftController.computePreviewSampleSize(720, 960, 1080));
        assertEquals(2, LocketDraftController.computePreviewSampleSize(1440, 1080, 1080));
        assertEquals(2, LocketDraftController.computePreviewSampleSize(1920, 1440, 1080));
        assertEquals(4, LocketDraftController.computePreviewSampleSize(4032, 3024, 1080));
        assertEquals(1, LocketDraftController.computePreviewSampleSize(0, 0, 1080));
    }

    @Test
    void testDraftOverlayDialogAndCaptionsPerformanceGuards() throws Exception {
        String overlaySrc = new String(
                Files.readAllBytes(Paths.get(
                        "src/main/java/me/toidicakhia/extension/locket/camera/LocketDraftOverlay.java")),
                StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertTrue(
                overlaySrc.contains("content.removeView(pill);"),
                "LocketDraftOverlay must detach pill when disabled so OnGlobalLayoutListener stops firing");
        int watcherStart = overlaySrc.indexOf("visibilityWatcher = () -> {");
        int watcherEnd = overlaySrc.indexOf("};", watcherStart);
        assertTrue(watcherStart >= 0 && watcherEnd > watcherStart, "Could not locate visibilityWatcher");
        String watcherBody = overlaySrc.substring(watcherStart, watcherEnd);
        assertTrue(
                watcherBody.contains("!LocketSettings.MOMENT_DRAFTS.isActive()"),
                "visibilityWatcher must early-return when Moment drafts is disabled");
        assertFalse(
                watcherBody.contains("LocketCameraControls.findPreviewHost("),
                "visibilityWatcher must use cached resolvePreviewMounted() instead of raw DFS walks");
        assertTrue(
                overlaySrc.contains("private static boolean resolvePreviewMounted(ViewGroup root)"),
                "LocketDraftOverlay must deduplicate findPreviewHost DFS walks via resolvePreviewMounted");

        String dialogSrc = new String(
                Files.readAllBytes(Paths.get(
                        "src/main/java/me/toidicakhia/extension/locket/camera/LocketDraftDialog.java")),
                StandardCharsets.UTF_8).replace("\r\n", "\n");
        int refreshStart = dialogSrc.indexOf("private void refreshListAsync()");
        int refreshEnd = dialogSrc.indexOf("private void renderDrafts(", refreshStart);
        assertTrue(refreshStart >= 0 && refreshEnd > refreshStart);
        String refreshBody = dialogSrc.substring(refreshStart, refreshEnd);
        assertTrue(
                refreshBody.contains("LocketDraftStore.executeIo("),
                "refreshListAsync() must run listDrafts() on LocketDraftStore IO executor");
        assertFalse(
                refreshBody.contains("THUMB_EXECUTOR"),
                "refreshListAsync() must not run listDrafts() on THUMB_EXECUTOR");

        int editStart = dialogSrc.indexOf("private void promptEditNote(");
        int editEnd = dialogSrc.indexOf("private void deleteDraftAsync(", editStart);
        assertTrue(editStart >= 0 && editEnd > editStart);
        String editBody = dialogSrc.substring(editStart, editEnd);
        assertTrue(
                editBody.contains("LocketDraftStore.executeIo("),
                "promptEditNote() must run updateCaption() on LocketDraftStore IO executor");
        assertFalse(
                editBody.contains("THUMB_EXECUTOR"),
                "promptEditNote() must not run updateCaption() on THUMB_EXECUTOR");

        int openStart = dialogSrc.indexOf("private void openDraft(");
        int openEnd = dialogSrc.indexOf("private void promptEditNote(", openStart);
        assertTrue(openStart >= 0 && openEnd > openStart);
        String openBody = dialogSrc.substring(openStart, openEnd);
        assertFalse(
                openBody.contains(".isFile()"),
                "openDraft() must not perform synchronous File.isFile() checks on the UI thread");

        String captionsSrc = new String(
                Files.readAllBytes(Paths.get(
                        "src/main/java/me/toidicakhia/extension/locket/captions/LocketCustomCaptionsDialog.java")),
                StandardCharsets.UTF_8).replace("\r\n", "\n");
        int pickStart = captionsSrc.indexOf("private void onColorPicked(int color)");
        int pickEnd = captionsSrc.indexOf("private void refreshPresetChips()", pickStart);
        assertTrue(pickStart >= 0 && pickEnd > pickStart);
        String pickBody = captionsSrc.substring(pickStart, pickEnd);
        assertTrue(
                pickBody.contains("selectedPresetIndex != previousPreset")
                        && pickBody.contains("presetsPanel.getVisibility() == View.VISIBLE"),
                "onColorPicked() must skip refreshPresetChips() when preset unchanged or presetsPanel is not VISIBLE");
    }

    public static final class FakeCaptureState {
        public final Object d;

        FakeCaptureState(Object draft) {
            this.d = draft;
        }
    }

    public static final class FakeStateFlow {
        public Object value;

        FakeStateFlow(Object initial) {
            this.value = initial;
        }

        public Object getValue() {
            return value;
        }
    }

    public static final class FakeCaptureViewModel {
        public final FakeStateFlow m;

        FakeCaptureViewModel(FakeStateFlow flow) {
            this.m = flow;
        }
    }

    private static void resetSettingsState(SharedPreferences prefs, boolean applied)
            throws Exception {
        ReflectField prefsField = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        prefsField.set(null, prefs);

        if (applied) {
            LocketSettings.markApplied("momentDrafts");
        } else {
            LocketSettings.unmarkApplied("momentDrafts");
        }
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static File writeBytes(File file, byte[] bytes) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(bytes);
        }
        return file;
    }
}
