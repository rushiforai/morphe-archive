// extensions/capcut/src/test/java/app/zaxor/extension/capcut/CapCutWaveVEngineTest.java
// Java / JUnit 4 / ON/OFF verification tests for all 14 CapCut Wave V first-class editor & draft features

package app.zaxor.extension.capcut;

import android.content.ComponentCallbacks2;
import android.view.KeyEvent;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class CapCutWaveVEngineTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Before
    public void setUp() {
        CapCutSettings.clearForTests();
        CapCutLogger.clearForTests();
        CapCutWaveVEngine.clearForTests();
    }

    @After
    public void tearDown() {
        CapCutWaveVEngine.clearForTests();
        CapCutSettings.clearForTests();
        CapCutLogger.clearForTests();
    }

    private static void enableFeature(CapCutPatchFeature f) {
        CapCutSettings.markApplied(f.id);
        CapCutSettings.setFeatureToggled(f, true);
    }

    private static void writeBytes(File f, byte[] data) throws Exception {
        File parent = f.getParentFile();
        if (parent != null && !parent.isDirectory()) {
            assertTrue(parent.mkdirs());
        }
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(data);
        }
    }

    @Test
    public void timelinePrecisionScrub_onAndOff() {
        // OFF: pass-through 1.0x
        assertEquals(1.0f, CapCutWaveVEngine.getScrubMultiplier(), 0.001f);
        assertEquals(100.0f, CapCutWaveVEngine.scaleScrubDelta(100.0f), 0.001f);

        // ON: applies configured multiplier
        enableFeature(CapCutPatchFeature.TIMELINE_PRECISION_SCRUB);
        CapCutSettings.setScrubMultiplierPct(25);
        assertEquals(0.25f, CapCutWaveVEngine.getScrubMultiplier(), 0.001f);
        assertEquals(25.0f, CapCutWaveVEngine.scaleScrubDelta(100.0f), 0.001f);

        // Toggled OFF: cleanly restores 1.0x
        CapCutSettings.setFeatureToggled(CapCutPatchFeature.TIMELINE_PRECISION_SCRUB, false);
        assertEquals(1.0f, CapCutWaveVEngine.getScrubMultiplier(), 0.001f);
        assertEquals(100.0f, CapCutWaveVEngine.scaleScrubDelta(100.0f), 0.001f);
    }

    @Test
    public void compactMultitrackDensity_onAndOff() {
        assertEquals(20, CapCutWaveVEngine.computeCompactPadding(20));

        enableFeature(CapCutPatchFeature.COMPACT_MULTITRACK_DENSITY);
        CapCutSettings.setCompactDensityPct(50);
        assertEquals(10, CapCutWaveVEngine.computeCompactPadding(20));

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.COMPACT_MULTITRACK_DENSITY, false);
        assertEquals(20, CapCutWaveVEngine.computeCompactPadding(20));
    }

    @Test
    public void previewSpeedPresets_onAndOff() {
        assertEquals(1.0f, CapCutWaveVEngine.getPreviewSpeed(), 0.001f);
        assertEquals(1.25f, CapCutWaveVEngine.resolvePreviewSpeed(1.25f), 0.001f);
        assertEquals(1.0f, CapCutWaveVEngine.cyclePreviewSpeed(), 0.001f);

        enableFeature(CapCutPatchFeature.PREVIEW_SPEED_PRESETS);
        assertEquals(1.0f, CapCutWaveVEngine.getPreviewSpeed(), 0.001f);
        assertEquals(1.5f, CapCutWaveVEngine.cyclePreviewSpeed(), 0.001f);
        assertEquals(2.0f, CapCutWaveVEngine.cyclePreviewSpeed(), 0.001f);
        assertEquals(4.0f, CapCutWaveVEngine.cyclePreviewSpeed(), 0.001f);
        assertEquals(0.25f, CapCutWaveVEngine.cyclePreviewSpeed(), 0.001f);
        assertEquals(0.25f, CapCutWaveVEngine.resolvePreviewSpeed(1.0f), 0.001f);

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.PREVIEW_SPEED_PRESETS, false);
        assertEquals(1.0f, CapCutWaveVEngine.getPreviewSpeed(), 0.001f);
        assertEquals(1.25f, CapCutWaveVEngine.resolvePreviewSpeed(1.25f), 0.001f);
    }

    @Test
    public void previewAbLoopRegion_onAndOff() {
        assertFalse(CapCutWaveVEngine.setAbLoopInMs(2000L));
        assertFalse(CapCutWaveVEngine.isAbLoopConfigured());
        assertEquals(9000L, CapCutWaveVEngine.evaluateAbLoopPosition(9000L));

        enableFeature(CapCutPatchFeature.PREVIEW_AB_LOOP_REGION);
        assertTrue(CapCutWaveVEngine.setAbLoopInMs(2000L));
        assertFalse("Out must be > In", CapCutWaveVEngine.setAbLoopOutMs(1500L));
        assertTrue(CapCutWaveVEngine.setAbLoopOutMs(7000L));
        assertTrue(CapCutWaveVEngine.isAbLoopConfigured());
        assertEquals(4500L, CapCutWaveVEngine.evaluateAbLoopPosition(4500L));
        assertEquals(2000L, CapCutWaveVEngine.evaluateAbLoopPosition(7000L));
        assertEquals(2000L, CapCutWaveVEngine.evaluateAbLoopPosition(500L));
        assertEquals("00:02.00", CapCutWaveVEngine.formatTimecodeMs(2000L));
        assertEquals(2000, CapCutWaveVEngine.clampPreviewSeekMs(8500));
        assertEquals(3500, CapCutWaveVEngine.clampPreviewSeekMs(3500));

        // Playhead Mark A / Mark B / Clear Loop round-trip
        CapCutWaveVEngine.clearAbLoop();
        CapCutWaveVEngine.updatePreviewPositionMs(1250L);
        assertTrue(CapCutWaveVEngine.markAbLoopAFromPlayhead());
        CapCutWaveVEngine.updatePreviewPositionMs(6250L);
        assertTrue(CapCutWaveVEngine.markAbLoopBFromPlayhead());
        assertEquals(1250L, CapCutWaveVEngine.getAbLoopInMs());
        assertEquals(6250L, CapCutWaveVEngine.getAbLoopOutMs());
        assertEquals(1250L, CapCutWaveVEngine.evaluateAbLoopPosition(7000L));

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.PREVIEW_AB_LOOP_REGION, false);
        assertFalse(CapCutWaveVEngine.isAbLoopConfigured());
        assertEquals(9000L, CapCutWaveVEngine.evaluateAbLoopPosition(9000L));
        assertEquals(9000, CapCutWaveVEngine.clampPreviewSeekMs(9000));
    }

    @Test
    public void colorblindWaveformPalette_onAndOff() {
        int stockGrid = 0x6600E5FF;
        int stockAlert = 0xFFFF3B30;
        assertEquals(stockGrid, CapCutWaveVEngine.resolveMarkerColor(CapCutWaveVEngine.ROLE_GRID, stockGrid));

        enableFeature(CapCutPatchFeature.COLORBLIND_WAVEFORM_PALETTE);
        int cbGrid = CapCutWaveVEngine.resolveMarkerColor(CapCutWaveVEngine.ROLE_GRID, stockGrid);
        assertEquals(0x6656B4E9, cbGrid);
        int cbAlert = CapCutWaveVEngine.resolveMarkerColor(CapCutWaveVEngine.ROLE_CLIP_ALERT, stockAlert);
        assertEquals(CapCutWaveVEngine.OKABE_VERMILION, cbAlert);

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.COLORBLIND_WAVEFORM_PALETTE, false);
        assertEquals(stockGrid, CapCutWaveVEngine.resolveMarkerColor(CapCutWaveVEngine.ROLE_GRID, stockGrid));
    }

    @Test
    public void highContrastTimelineA11y_onAndOff() {
        int stockFg = 0xFF888888;
        assertEquals(stockFg, CapCutWaveVEngine.resolveHighContrastForeground(0xFF101010, stockFg));
        assertEquals(1.0f, CapCutWaveVEngine.getTimelineStrokeWidthPx(1.0f), 0.001f);

        enableFeature(CapCutPatchFeature.HIGH_CONTRAST_TIMELINE_A11Y);
        int fgOnDark = CapCutWaveVEngine.resolveHighContrastForeground(0xFF101010, stockFg);
        assertEquals(0xFFFFFFFF, fgOnDark);
        assertTrue(CapCutWaveVEngine.computeContrastRatio(fgOnDark, 0xFF101010) >= 7.0);
        int fgOnLight = CapCutWaveVEngine.resolveHighContrastForeground(0xFFF5F5F5, stockFg);
        assertEquals(0xFF000000, fgOnLight);
        assertTrue(CapCutWaveVEngine.computeContrastRatio(fgOnLight, 0xFFF5F5F5) >= 7.0);
        assertTrue(CapCutWaveVEngine.getTimelineStrokeWidthPx(1.0f) >= 2.5f);

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.HIGH_CONTRAST_TIMELINE_A11Y, false);
        assertEquals(stockFg, CapCutWaveVEngine.resolveHighContrastForeground(0xFF101010, stockFg));
        assertEquals(1.0f, CapCutWaveVEngine.getTimelineStrokeWidthPx(1.0f), 0.001f);
    }

    @Test
    public void keyboardStylusShortcuts_onAndOff() {
        assertEquals(CapCutWaveVEngine.ACTION_NONE, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_SPACE, false));

        enableFeature(CapCutPatchFeature.KEYBOARD_STYLUS_SHORTCUTS);
        assertEquals(CapCutWaveVEngine.ACTION_PLAY_PAUSE, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_SPACE, false));
        assertEquals(CapCutWaveVEngine.ACTION_SHUTTLE_BACK, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_J, false));
        assertEquals(CapCutWaveVEngine.ACTION_PAUSE, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_K, false));
        assertEquals(CapCutWaveVEngine.ACTION_SHUTTLE_FWD, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_L, false));
        assertEquals(CapCutWaveVEngine.ACTION_STEP_PREV, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_DPAD_LEFT, false));
        assertEquals(CapCutWaveVEngine.ACTION_STEP_NEXT, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_DPAD_RIGHT, false));
        assertEquals(CapCutWaveVEngine.ACTION_NONE, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_SPACE, true));

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.KEYBOARD_STYLUS_SHORTCUTS, false);
        assertEquals(CapCutWaveVEngine.ACTION_NONE, CapCutWaveVEngine.mapShortcutAction(KeyEvent.KEYCODE_SPACE, false));
    }

    @Test
    public void projectFolderTags_onAndOff() {
        List<CapCutDraftManager.DraftSummary> drafts = Arrays.asList(
                new CapCutDraftManager.DraftSummary("Vlog_Tokyo", 1024L, 4, true),
                new CapCutDraftManager.DraftSummary("Client_Reel", 2048L, 8, true)
        );
        assertFalse(CapCutWaveVEngine.assignProjectFolderAndTag("Vlog_Tokyo", "Travel", "4K"));
        assertEquals(2, CapCutWaveVEngine.filterDraftsByTag(drafts, "Travel").size());

        enableFeature(CapCutPatchFeature.PROJECT_FOLDER_TAGS);
        assertTrue(CapCutWaveVEngine.assignProjectFolderAndTag("Vlog_Tokyo", "Travel", "4K"));
        assertTrue(CapCutWaveVEngine.assignProjectFolderAndTag("Vlog_Tokyo", "Travel", "LUT"));
        assertEquals("Travel", CapCutWaveVEngine.getProjectFolder("Vlog_Tokyo"));
        assertEquals(Arrays.asList("4K", "LUT"), CapCutWaveVEngine.getProjectTags("Vlog_Tokyo"));
        assertEquals(1, CapCutWaveVEngine.filterDraftsByTag(drafts, "Travel").size());
        assertEquals("Vlog_Tokyo", CapCutWaveVEngine.filterDraftsByTag(drafts, "LUT").get(0).name);
        assertEquals(Arrays.asList("Vlog_Tokyo"), CapCutWaveVEngine.listAllTaggedDraftNames());
        assertTrue(CapCutWaveVEngine.listAllFoldersAndTags().contains("Travel"));
        assertTrue(CapCutWaveVEngine.listAllFoldersAndTags().contains("LUT"));
        assertTrue(CapCutWaveVEngine.removeProjectTag("Vlog_Tokyo", "LUT"));
        assertEquals(1, CapCutWaveVEngine.getProjectTags("Vlog_Tokyo").size());

        String exported = CapCutWaveVEngine.exportProjectTagsJson();
        assertTrue(exported.contains("Vlog_Tokyo"));
        assertEquals(1, CapCutWaveVEngine.importProjectTagsJson(exported));

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.PROJECT_FOLDER_TAGS, false);
        assertEquals("", CapCutWaveVEngine.getProjectFolder("Vlog_Tokyo"));
        assertEquals(2, CapCutWaveVEngine.filterDraftsByTag(drafts, "Travel").size());
    }

    @Test
    public void duplicateClipDetector_onAndOff() throws Exception {
        File mediaRoot = tmp.newFolder("media_bin");
        byte[] dupPayload = new byte[12_000];
        Arrays.fill(dupPayload, (byte) 0x5A);
        byte[] sameSizeDifferent = new byte[12_000];
        Arrays.fill(sameSizeDifferent, (byte) 0x33);

        writeBytes(new File(mediaRoot, "clip_a.mp4"), dupPayload);
        writeBytes(new File(mediaRoot, "sub/clip_a_copy.mp4"), dupPayload);
        writeBytes(new File(mediaRoot, "clip_other.mp4"), sameSizeDifferent);
        writeBytes(new File(mediaRoot, "tiny.mp4"), "unique".getBytes(StandardCharsets.UTF_8));

        // OFF returns empty
        assertTrue(CapCutWaveVEngine.scanDuplicateClips(mediaRoot).isEmpty());

        // ON detects only the exact duplicate pair
        enableFeature(CapCutPatchFeature.DUPLICATE_CLIP_DETECTOR);
        List<CapCutWaveVEngine.DuplicateGroup> groups = CapCutWaveVEngine.scanDuplicateClips(mediaRoot);
        assertEquals(1, groups.size());
        assertEquals(2, groups.get(0).files.size());
        assertEquals(12_000L, CapCutWaveVEngine.totalWastedBytes(groups));

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.DUPLICATE_CLIP_DETECTOR, false);
        assertTrue(CapCutWaveVEngine.scanDuplicateClips(mediaRoot).isEmpty());
    }

    @Test
    public void thumbnailCacheBudget_evictsOldestAndProtectsDrafts_onAndOff() throws Exception {
        File cacheDir = tmp.newFolder("thumb_cache");
        File oldThumb = new File(cacheDir, "old.jpg");
        File midThumb = new File(cacheDir, "mid.jpg");
        File newThumb = new File(cacheDir, "new.jpg");
        File noMedia = new File(cacheDir, ".nomedia");
        File protectedProj = new File(cacheDir, "Projects/draft_meta_info.json");

        writeBytes(oldThumb, new byte[400]);
        writeBytes(midThumb, new byte[400]);
        writeBytes(newThumb, new byte[400]);
        writeBytes(noMedia, new byte[0]);
        writeBytes(protectedProj, new byte[500]);
        assertTrue(oldThumb.setLastModified(1_000_000L));
        assertTrue(midThumb.setLastModified(2_000_000L));
        assertTrue(newThumb.setLastModified(3_000_000L));

        // OFF evicts nothing
        assertEquals(0L, CapCutWaveVEngine.enforceThumbnailCacheBudget(cacheDir, 500L));
        assertTrue(oldThumb.exists());

        // ON evicts oldest two thumbs (800B) to stay <= 500B while protecting Projects/ and .nomedia
        enableFeature(CapCutPatchFeature.THUMBNAIL_CACHE_BUDGET);
        long freed = CapCutWaveVEngine.enforceThumbnailCacheBudget(cacheDir, 500L);
        assertEquals(800L, freed);
        assertFalse(oldThumb.exists());
        assertFalse(midThumb.exists());
        assertTrue(newThumb.exists());
        assertTrue(noMedia.exists());
        assertTrue("Projects/ must NEVER be evicted", protectedProj.exists());
    }

    @Test
    public void lowMemRenderOomShield_onAndOff() {
        CapCutWaveVEngine.setExportActive(true);
        CapCutWaveVEngine.trackTransientCacheEntry("bitmap_ref_1");

        // OFF does not flush
        assertFalse(CapCutWaveVEngine.handleTrimMemory(null, ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE));
        assertEquals(1, CapCutWaveVEngine.getTransientCacheSize());
        assertEquals(0, CapCutWaveVEngine.getOomShieldTriggerCount());

        // ON flushes non-essential UI cache during active export and on RUNNING_LOW/RUNNING_CRITICAL
        CapCutWaveVEngine.clearForTests();
        CapCutWaveVEngine.setExportActive(true);
        CapCutWaveVEngine.trackTransientCacheEntry("bitmap_ref_1");
        enableFeature(CapCutPatchFeature.LOW_MEM_RENDER_OOM_SHIELD);
        assertTrue(CapCutWaveVEngine.handleTrimMemory(null, ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE));
        assertEquals(0, CapCutWaveVEngine.getTransientCacheSize());
        assertEquals(1, CapCutWaveVEngine.getOomShieldTriggerCount());
        assertFalse(CapCutWaveVEngine.isDiskTrimInFlight());

        CapCutWaveVEngine.setExportActive(false);
        CapCutWaveVEngine.trackTransientCacheEntry("overlay_pill_1");
        assertTrue(CapCutWaveVEngine.handleTrimMemory(null, ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW));
        assertEquals(0, CapCutWaveVEngine.getTransientCacheSize());
        assertEquals(2, CapCutWaveVEngine.getOomShieldTriggerCount());

        // OFF stops triggering
        CapCutSettings.setFeatureToggled(CapCutPatchFeature.LOW_MEM_RENDER_OOM_SHIELD, false);
        assertFalse(CapCutWaveVEngine.handleTrimMemory(null, ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL));
        assertEquals(2, CapCutWaveVEngine.getOomShieldTriggerCount());
    }

    @Test
    public void exportBitrateCalculator_onAndOff() {
        assertNull(CapCutWaveVEngine.estimateExportSize(1920, 1080, 30, 60, false, 192));

        enableFeature(CapCutPatchFeature.EXPORT_BITRATE_CALCULATOR);
        CapCutWaveVEngine.ExportBitrateEstimate h264 = CapCutWaveVEngine.estimateExportSize(1920, 1080, 30, 60, false, 192);
        CapCutWaveVEngine.ExportBitrateEstimate hevc = CapCutWaveVEngine.estimateExportSize(1920, 1080, 30, 60, true, 192);
        assertNotNull(h264);
        assertNotNull(hevc);
        assertTrue(h264.videoBitrateKbps > hevc.videoBitrateKbps);
        assertTrue(h264.estimatedBytes > hevc.estimatedBytes);
        assertTrue(h264.summary.contains("1920x1080@30fps H.264"));
        assertTrue(hevc.summary.contains("HEVC"));

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.EXPORT_BITRATE_CALCULATOR, false);
        assertNull(CapCutWaveVEngine.estimateExportSize(1920, 1080, 30, 60, false, 192));
    }

    @Test
    public void audioPeakHeadroomMeter_onAndOff() {
        CapCutWaveVEngine.AudioHeadroomReading off = CapCutWaveVEngine.evaluateAudioHeadroom(0.95f, 1.0f);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.DISABLED, off.level);

        enableFeature(CapCutPatchFeature.AUDIO_PEAK_HEADROOM_METER);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.SAFE,
                CapCutWaveVEngine.evaluateAudioHeadroom(0.4f, 0.8f).level);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.CAUTION,
                CapCutWaveVEngine.evaluateAudioHeadroom(0.75f, 0.9f).level);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.CLIPPING_RISK,
                CapCutWaveVEngine.evaluateAudioHeadroom(0.98f, 1.0f).level);

        // Integrates cleanly with Okabe-Ito colorblind palette
        enableFeature(CapCutPatchFeature.COLORBLIND_WAVEFORM_PALETTE);
        assertEquals(CapCutWaveVEngine.OKABE_VERMILION,
                CapCutWaveVEngine.evaluateAudioHeadroom(0.98f, 1.0f).indicatorColor);

        // Live AudioManager headroom sampler (idle vs active multi-stream + volume + loudness boost)
        CapCutWaveVEngine.AudioHeadroomReading idle = CapCutWaveVEngine.sampleLiveAudioHeadroom(12, 15, 0, 0);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.SAFE, idle.level);
        assertTrue(CapCutWaveVEngine.formatHeadroomBadge(idle, 0).startsWith("IDLE "));

        CapCutWaveVEngine.AudioHeadroomReading activeSafe = CapCutWaveVEngine.sampleLiveAudioHeadroom(8, 15, 1, 0);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.SAFE, activeSafe.level);
        assertTrue(CapCutWaveVEngine.formatHeadroomBadge(activeSafe, 1).contains("(1)"));

        CapCutWaveVEngine.AudioHeadroomReading activeClip = CapCutWaveVEngine.sampleLiveAudioHeadroom(15, 15, 3, 600);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.CLIPPING_RISK, activeClip.level);
        assertTrue(CapCutWaveVEngine.formatHeadroomBadge(activeClip, 3).startsWith("CLIP!"));

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.AUDIO_PEAK_HEADROOM_METER, false);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.DISABLED,
                CapCutWaveVEngine.evaluateAudioHeadroom(0.98f, 1.0f).level);
        assertEquals(CapCutWaveVEngine.HeadroomLevel.DISABLED,
                CapCutWaveVEngine.sampleLiveAudioHeadroom(15, 15, 2, 0).level);
    }

    @Test
    public void preExportAutoCheckpoint_onAndOff() throws Exception {
        File projRoot = tmp.newFolder("Projects");
        File cpRoot = tmp.newFolder("checkpoints");
        writeBytes(new File(projRoot, "MyEdit/draft_meta_info.json"),
                "{\"draft_id\":\"abc\",\"duration\":12000}".getBytes(StandardCharsets.UTF_8));

        // OFF writes nothing
        assertNull(CapCutWaveVEngine.createPreExportCheckpoint(null, projRoot, cpRoot));

        // ON creates valid checkpoint manifest and enforces rolling max 5 checkpoints
        enableFeature(CapCutPatchFeature.PRE_EXPORT_AUTO_CHECKPOINT);
        File cp = CapCutWaveVEngine.createPreExportCheckpoint(null, projRoot, cpRoot);
        assertNotNull(cp);
        assertTrue(cp.isFile());
        assertTrue(cp.length() > 20L);

        CapCutSettings.setFeatureToggled(CapCutPatchFeature.PRE_EXPORT_AUTO_CHECKPOINT, false);
        assertNull(CapCutWaveVEngine.createPreExportCheckpoint(null, projRoot, cpRoot));
    }
}
