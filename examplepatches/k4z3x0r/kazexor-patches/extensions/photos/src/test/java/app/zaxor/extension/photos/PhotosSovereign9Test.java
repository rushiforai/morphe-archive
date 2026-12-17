/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosSovereign9Test.java

package app.zaxor.extension.photos;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PhotosSovereign9Test {

    @Test
    public void externalVolumeBridge_filtersMediaAndFormatsReport() {
        assertTrue(PhotosExternalVolumeBridge.isSupportedMediaMime("image/jpeg", "a.bin"));
        assertTrue(PhotosExternalVolumeBridge.isSupportedMediaMime("video/mp4", "b.bin"));
        assertTrue(PhotosExternalVolumeBridge.isSupportedMediaMime(null, "IMG_001.DNG"));
        assertFalse(PhotosExternalVolumeBridge.isSupportedMediaMime("application/pdf", "doc.pdf"));
        assertTrue(PhotosExternalVolumeBridge.isVideoEntry("video/quicktime", "clip.mov"));
        assertFalse(PhotosExternalVolumeBridge.isVideoEntry("image/webp", "pic.webp"));

        PhotosExternalVolumeBridge.VolumeScanSummary sum = new PhotosExternalVolumeBridge.VolumeScanSummary(
                4, 120, 15, 200L * 1024 * 1024, Collections.emptyList());
        assertTrue(sum.formatReport(true).contains("120"));
        assertTrue(sum.formatReport(false).contains("200.0 MB"));
        PhotosSettings.markApplied(PhotosPatchFeature.EXTERNAL_USB_OTG_BRIDGE.id);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("x0r_usb_bridge"));
    }

    @Test
    public void exportQueueOnlyCountsCommittedJpegCheckpoints() throws Exception {
        java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("kx-queue");
        java.nio.file.Path complete = dir.resolve("PhotosX0R_Pad_1x1_123.jpg");
        java.nio.file.Path partial = dir.resolve("kx-123.part");
        java.nio.file.Path unrelated = dir.resolve("unmanaged.jpg");
        try {
            java.nio.file.Files.write(complete, new byte[]{1, 2, 3});
            java.nio.file.Files.write(partial, new byte[]{4});
            java.nio.file.Files.write(unrelated, new byte[]{5});
            PhotosCheckpointExportQueue.QueueSnapshot queue = PhotosCheckpointExportQueue.summarize(
                    PhotosCheckpointExportQueue.pendingFiles(dir.toFile()));
            assertEquals(1, queue.pending);
            assertEquals(3L, queue.remainingBytes);
        } finally {
            java.nio.file.Files.deleteIfExists(complete);
            java.nio.file.Files.deleteIfExists(partial);
            java.nio.file.Files.deleteIfExists(unrelated);
            java.nio.file.Files.deleteIfExists(dir);
        }
    }

    @Test
    public void offloadNeverAcceptsAnEmptyDedupKey() {
        List<PhotosCheckpointExportQueue.QueueItem> items = Arrays.asList(
                new PhotosCheckpointExportQueue.QueueItem(null, "empty", 1, null),
                new PhotosCheckpointExportQueue.QueueItem("  ", "blank", 1, null));
        assertTrue(PhotosCheckpointExportQueue.selectCloudVerifiedOffloadCandidates(items,
                new HashSet<>(Arrays.asList("", "  "))).isEmpty());
    }

    @Test
    public void checkpointExportQueue_roundTripsJsonAndVerifiesCloudOffload() throws Exception {
        List<PhotosCheckpointExportQueue.QueueItem> list = Arrays.asList(
                new PhotosCheckpointExportQueue.QueueItem("dedup_1", "a.jpg", 4_000_000L, PhotosCheckpointExportQueue.STATE_DONE),
                new PhotosCheckpointExportQueue.QueueItem("dedup_2", "b.mp4", 20_000_000L, PhotosCheckpointExportQueue.STATE_PENDING),
                new PhotosCheckpointExportQueue.QueueItem("dedup_3", "c.jpg", 2_000_000L, PhotosCheckpointExportQueue.STATE_FAILED)
        );
        String json = PhotosCheckpointExportQueue.serializeQueue(list);
        List<PhotosCheckpointExportQueue.QueueItem> restored = PhotosCheckpointExportQueue.deserializeQueue(json);
        assertEquals(3, restored.size());
        assertEquals("dedup_2", restored.get(1).id);

        PhotosCheckpointExportQueue.QueueSnapshot snap = PhotosCheckpointExportQueue.summarize(restored);
        assertEquals(3, snap.total);
        assertEquals(1, snap.completed);
        assertEquals(1, snap.pending);
        assertEquals(1, snap.failed);
        assertEquals(22_000_000L, snap.remainingBytes);

        Set<String> cloudKeys = new HashSet<>(Arrays.asList("dedup_1", "dedup_3"));
        List<PhotosCheckpointExportQueue.QueueItem> safe =
                PhotosCheckpointExportQueue.selectCloudVerifiedOffloadCandidates(restored, cloudKeys);
        assertEquals(2, safe.size());
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("x0r_export_offload"));
    }

    @Test
    public void aiModelGuardian_detectsModelsAndSpace() {
        assertTrue(PhotosAiModelGuardian.isAiModelFilename("magic_eraser_v3.tflite"));
        assertTrue(PhotosAiModelGuardian.isAiModelFilename("mdd_unblur_g6.pb"));
        assertFalse(PhotosAiModelGuardian.isAiModelFilename("thumbnail.jpg"));

        PhotosAiModelGuardian.ModelReadinessReport ok = new PhotosAiModelGuardian.ModelReadinessReport(6, 128L * 1024 * 1024, 2048L);
        assertTrue(ok.hasSufficientSpace);
        assertTrue(ok.formatReport(true).contains("6 tệp"));

        PhotosAiModelGuardian.ModelReadinessReport low = new PhotosAiModelGuardian.ModelReadinessReport(0, 0L, 128L);
        assertFalse(low.hasSufficientSpace);
        PhotosSettings.markApplied(PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH.id);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("x0r_ai_guardian"));
    }

    @Test
    public void exynosMediaCodecGuard_detectsSamsungExynos() {
        assertTrue(PhotosDeviceProfileEngine.isExynosHardware("exynos2400", "s5e9945"));
        assertTrue(PhotosDeviceProfileEngine.isExynosHardware("samsungexynos9820", "universal9820"));
        assertFalse(PhotosDeviceProfileEngine.isExynosHardware("qcom", "kalama"));

        assertTrue(PhotosDeviceProfileEngine.shouldKeepRealCodecIdentity(
                "exynos2200", "s5e9925", "android.media.MediaCodecList"));
        assertFalse(PhotosDeviceProfileEngine.shouldKeepRealCodecIdentity(
                "exynos2200", "s5e9925", "com.google.android.apps.photos.backup.BackupService"));
        assertFalse(PhotosDeviceProfileEngine.shouldKeepRealCodecIdentity(
                "qcom", "pineapple", "android.media.MediaCodecList"));
    }

    @Test
    public void localCloudDeltaAndDockTypography_workCleanly() {
        PhotosBackupHealthMonitor.LocalCloudDeltaReport delta =
                new PhotosBackupHealthMonitor.LocalCloudDeltaReport(1500, 1320);
        assertEquals(180, delta.estimatedUnbacked);
        assertTrue(delta.formatDeltaLine(true).contains("~180 chưa sao lưu"));
        assertTrue(delta.formatDeltaLine(false).contains("~180 pending"));

        assertEquals(android.graphics.Typeface.SANS_SERIF, PhotosWindowController.resolveStoryTypeface("clean_sans"));
        assertEquals(android.graphics.Typeface.SERIF, PhotosWindowController.resolveStoryTypeface("editorial_serif"));
        assertEquals(android.graphics.Typeface.MONOSPACE, PhotosWindowController.resolveStoryTypeface("mono_tech"));
        PhotosSettings.markApplied(PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY.id);
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("x0r_dock_typo"));
    }
}
