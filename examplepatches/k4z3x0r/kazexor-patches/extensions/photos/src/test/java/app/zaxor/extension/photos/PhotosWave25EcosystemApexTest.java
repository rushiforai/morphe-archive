/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosWave25EcosystemApexTest.java
// Java / JUnit 4 / Unit tests for Wave 25 Ecosystem Apex Google Photos features

package app.zaxor.extension.photos;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PhotosWave25EcosystemApexTest {

    private SharedPreferences mockPrefs;

    @Before
    public void resetState() {
        mockPrefs = new SimpleMemPrefs();
        PhotosSettings.resetForTesting(mockPrefs);
    }

    @After
    public void tearDown() {
        PhotosSettings.resetForTesting(null);
    }

    @Test
    public void creationsArchiveClassifierHandlesAllCategories() {
        assertEquals("Collage", PhotosCreationsArchiveEngine.classifyCreationFilename("PXL_2026_COLLAGE.jpg", "Pictures/"));
        assertEquals("Animation", PhotosCreationsArchiveEngine.classifyCreationFilename("holiday_trip.gif", "DCIM/"));
        assertEquals("Cinematic", PhotosCreationsArchiveEngine.classifyCreationFilename("IMG_cinematic_01.mp4", "DCIM/"));
        assertEquals("Movie", PhotosCreationsArchiveEngine.classifyCreationFilename("highlight_video_2026.mp4", "Movies/"));
        assertEquals("Made-for-You", PhotosCreationsArchiveEngine.classifyCreationFilename("stylized_sunset.jpg", "Pictures/"));
        assertNull(PhotosCreationsArchiveEngine.classifyCreationFilename("PXL_20261214_050000.jpg", "DCIM/Camera/"));
    }

    @Test
    public void wave25FeaturesDefaultOffAndRespectLiveToggles() {
        PhotosPatchFeature[] wave25 = {
                PhotosPatchFeature.RESTORE_MADE_FOR_YOU_CREATIONS,
                PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH,
                PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY,
                PhotosPatchFeature.EXTERNAL_USB_OTG_BRIDGE,
                PhotosPatchFeature.PRO_VIDEO_BOOST_RELIGHTING,
                PhotosPatchFeature.LOCAL_FACE_CLUSTERING_FILTERS,
                PhotosPatchFeature.RAW_RETENTION_LOCKED_FOLDER_GUARD
        };
        for (PhotosPatchFeature f : wave25) {
            assertFalse("Smart Recommended Default must be OFF in-app: " + f.id, f.defaultEnabled);
            assertTrue("Must be live-toggleable: " + f.id, f.liveToggle);
            assertFalse("Inactive when not applied: " + f.id, PhotosSettings.isFeatureActive(f));
        }
    }

    @Test
    public void booleanSuppliersAndStorageVolumeHookFireCleanlyWhenAppliedAndEnabled() {
        PhotosSettings.markApplied(PhotosPatchFeature.RESTORE_MADE_FOR_YOU_CREATIONS.id);
        PhotosSettings.markApplied(PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH.id);
        PhotosSettings.markApplied(PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY.id);
        PhotosSettings.markApplied(PhotosPatchFeature.EXTERNAL_USB_OTG_BRIDGE.id);
        PhotosSettings.markApplied(PhotosPatchFeature.PRO_VIDEO_BOOST_RELIGHTING.id);
        PhotosSettings.markApplied(PhotosPatchFeature.LOCAL_FACE_CLUSTERING_FILTERS.id);
        PhotosSettings.markApplied(PhotosPatchFeature.RAW_RETENTION_LOCKED_FOLDER_GUARD.id);

        // Default OFF -> suppliers return safe stock defaults
        assertFalse(PhotosHooks.RESTORE_MFY_CREATIONS_SUPPLIER.getAsBoolean());
        assertFalse(PhotosHooks.PROACTIVE_AI_PREFETCH_ON_SUPPLIER.getAsBoolean());
        assertTrue(PhotosHooks.PROACTIVE_AI_PREFETCH_OFF_SUPPLIER.getAsBoolean());
        assertFalse(PhotosHooks.STORY_TYPOGRAPHY_ON_SUPPLIER.getAsBoolean());
        assertFalse(PhotosHooks.PRO_VIDEO_BOOST_SUPPLIER.getAsBoolean());
        assertFalse(PhotosHooks.LOCAL_FACE_CLUSTERING_SUPPLIER.getAsBoolean());
        assertFalse(PhotosHooks.RAW_LOCKED_FOLDER_ON_SUPPLIER.getAsBoolean());
        assertTrue(PhotosHooks.RAW_LOCKED_FOLDER_OFF_SUPPLIER.getAsBoolean());
        assertTrue(PhotosHooks.onStorageVolumeRemovableCheck(true));

        int hitsBeforeMfy = PhotosHooks.getHitCount("restore_mfy_creations");
        int hitsBeforeAi = PhotosHooks.getHitCount("proactive_ai_prefetch");
        int hitsBeforeStory = PhotosHooks.getHitCount("story_typography");
        int hitsBeforeUsb = PhotosHooks.getHitCount("external_usb_otg_bridge");

        // Enable live via SharedPreferences toggle
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.RESTORE_MADE_FOR_YOU_CREATIONS, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.EXTERNAL_USB_OTG_BRIDGE, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.PRO_VIDEO_BOOST_RELIGHTING, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.LOCAL_FACE_CLUSTERING_FILTERS, true);
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.RAW_RETENTION_LOCKED_FOLDER_GUARD, true);

        assertTrue(PhotosHooks.RESTORE_MFY_CREATIONS_SUPPLIER.getAsBoolean());
        assertTrue(PhotosHooks.PROACTIVE_AI_PREFETCH_ON_SUPPLIER.getAsBoolean());
        assertFalse(PhotosHooks.PROACTIVE_AI_PREFETCH_OFF_SUPPLIER.getAsBoolean());
        assertTrue(PhotosHooks.STORY_TYPOGRAPHY_ON_SUPPLIER.getAsBoolean());
        assertTrue(PhotosHooks.PRO_VIDEO_BOOST_SUPPLIER.getAsBoolean());
        assertTrue(PhotosHooks.LOCAL_FACE_CLUSTERING_SUPPLIER.getAsBoolean());
        assertTrue(PhotosHooks.RAW_LOCKED_FOLDER_ON_SUPPLIER.getAsBoolean());
        assertFalse(PhotosHooks.RAW_LOCKED_FOLDER_OFF_SUPPLIER.getAsBoolean());
        assertFalse(PhotosHooks.onStorageVolumeRemovableCheck(true));
        assertFalse(PhotosHooks.onStorageVolumeRemovableCheck(false));

        assertTrue(PhotosHooks.getHitCount("restore_mfy_creations") > hitsBeforeMfy);
        assertTrue(PhotosHooks.getHitCount("proactive_ai_prefetch") >= hitsBeforeAi + 2);
        assertTrue(PhotosHooks.getHitCount("story_typography") > hitsBeforeStory);
        assertTrue(PhotosHooks.getHitCount("external_usb_otg_bridge") > hitsBeforeUsb);
    }

    @Test
    public void hubStudioTilesRespectZeroDeadControlsGating() {
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("x0r_creations_archive"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("x0r_ai_guardian"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("x0r_dock_typo"));
        assertFalse(PhotosSettingsDialog.isQuickStudioVisible("x0r_usb_bridge"));

        PhotosSettings.markApplied(PhotosPatchFeature.RESTORE_MADE_FOR_YOU_CREATIONS.id);
        PhotosSettings.markApplied(PhotosPatchFeature.PROACTIVE_AI_MODEL_PREFETCH.id);
        PhotosSettings.markApplied(PhotosPatchFeature.FLOATING_DOCK_STORY_TYPOGRAPHY.id);
        PhotosSettings.markApplied(PhotosPatchFeature.EXTERNAL_USB_OTG_BRIDGE.id);

        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("x0r_creations_archive"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("x0r_ai_guardian"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("x0r_dock_typo"));
        assertTrue(PhotosSettingsDialog.isQuickStudioVisible("x0r_usb_bridge"));
    }

    @Test
    public void aiModelGuardianReportReflectsLivePrefetchStatus() {
        PhotosAiModelGuardian.ModelReadinessReport rep =
                new PhotosAiModelGuardian.ModelReadinessReport(7, 42L * 1024L * 1024L, 2048L);
        String en = rep.formatReport(false);
        String vi = rep.formatReport(true);
        assertTrue(en.contains("7 files"));
        assertTrue(en.contains("Proactive AI & MDD Prefetcher"));
        assertTrue(vi.contains("7 tệp"));
        assertTrue(vi.contains("Tự động tải trước AI & MDD"));
    }

    private static final class SimpleMemPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return data; }
        @Override public String getString(String k, String d) { Object v = data.get(k); return v instanceof String ? (String) v : d; }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String k, Set<String> d) { Object v = data.get(k); return v instanceof Set ? (Set<String>) v : d; }
        @Override public int getInt(String k, int d) { Object v = data.get(k); return v instanceof Integer ? (Integer) v : d; }
        @Override public long getLong(String k, long d) { Object v = data.get(k); return v instanceof Long ? (Long) v : d; }
        @Override public float getFloat(String k, float d) { Object v = data.get(k); return v instanceof Float ? (Float) v : d; }
        @Override public boolean getBoolean(String k, boolean d) { Object v = data.get(k); return v instanceof Boolean ? (Boolean) v : d; }
        @Override public boolean contains(String k) { return data.containsKey(k); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                @Override public Editor putString(String k, String v) { data.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { data.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { data.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { data.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { data.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { data.put(k, v); return this; }
                @Override public Editor remove(String k) { data.remove(k); return this; }
                @Override public Editor clear() { data.clear(); return this; }
                @Override public boolean commit() { return true; }
                @Override public void apply() {}
            };
        }
    }
}
