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
package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketRemainingFeaturesTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", prefs);
        LocketSettings.setPausedForTest(false);
        LocketSettings.unmarkApplied("photoUploadSize");
        LocketSettings.unmarkApplied("videoCrop");
        LocketSettings.unmarkApplied("captionTags");
        LocketSettings.unmarkApplied("gifToVideo");
        LocketSettings.unmarkApplied("zoomWhileRecording");
        LocketSettings.unmarkApplied("nowPlaying");
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketSettings.setPausedForTest(null);
        LocketSettings.unmarkApplied("photoUploadSize");
        LocketSettings.unmarkApplied("videoCrop");
        LocketSettings.unmarkApplied("captionTags");
        LocketSettings.unmarkApplied("gifToVideo");
        LocketSettings.unmarkApplied("zoomWhileRecording");
        LocketSettings.unmarkApplied("nowPlaying");
        setStaticField("appContext", null);
        setStaticField("cachedPreferences", null);
    }

    @Test
    void videoSizeAcceptsCustomEvenSizesAndFallsBackForInvalidValues() {
        LocketSettings.VIDEO_SIZE.set(prefs, 650);
        assertEquals(650, LocketSettings.VIDEO_SIZE.get(prefs));
        LocketSettings.VIDEO_SIZE.set(prefs, 651);
        assertEquals(650, LocketSettings.VIDEO_SIZE.get(prefs));
        LocketSettings.VIDEO_SIZE.set(prefs, 0);
        assertEquals(0, LocketSettings.VIDEO_SIZE.get(prefs));
        LocketSettings.VIDEO_SIZE.set(prefs, 50);
        assertEquals(0, LocketSettings.VIDEO_SIZE.get(prefs));
        LocketSettings.VIDEO_SIZE.set(prefs, 3000);
        assertEquals(0, LocketSettings.VIDEO_SIZE.get(prefs));
    }

    @Test
    void photoUploadSizeEmitsConfigConstantsAndRespectsPause() {
        LocketSettings.markPhotoUploadSizePatchApplied();
        LocketSettings.PHOTO_UPLOAD_SIZE.set(prefs, 3840);
        LocketSettings.PHOTO_UPLOAD_QUALITY.set(prefs, 100);
        Map<String, String> values = new HashMap<>();
        LocketRuntime.addPhotoUploadSizeConfigConstants(values);
        assertEquals("false", values.get("android_upload_use_webp_thumbnail"));
        assertEquals("3840", values.get("android_upload_thumbnail_image_size"));
        assertEquals("1.00", values.get("android_upload_thumbnail_image_quality"));
        assertEquals(3840, LocketSettings.effectivePhotoUploadSize(1440));
        assertEquals(1.0, LocketSettings.effectivePhotoUploadQuality(0.92));

        LocketSettings.setPausedForTest(true);
        Map<String, String> paused = new HashMap<>();
        LocketRuntime.addPhotoUploadSizeConfigConstants(paused);
        assertTrue(paused.isEmpty());
        assertEquals(1440, LocketSettings.effectivePhotoUploadSize(1440));
        assertEquals(0.92, LocketSettings.effectivePhotoUploadQuality(0.92));
    }

    @Test
    void newFeatureSettingsDefaultAndTrackAppliedState() {
        assertTrue(LocketSettings.CAPTION_TAGS.get());
        assertTrue(LocketSettings.GIF_TO_VIDEO.get());
        assertTrue(LocketSettings.ZOOM_WHILE_RECORDING.get());
        assertFalse(LocketSettings.CAPTION_TAGS.isApplied());
        assertFalse(LocketSettings.GIF_TO_VIDEO.isApplied());
        assertFalse(LocketSettings.ZOOM_WHILE_RECORDING.isApplied());
        assertFalse(LocketSettings.PHOTO_UPLOAD_SIZE.isApplied());
        assertFalse(LocketSettings.NOW_PLAYING.get());
        assertFalse(LocketSettings.NOW_PLAYING.isApplied());

        LocketSettings.markCaptionTagsPatchApplied();
        LocketSettings.markGifToVideoPatchApplied();
        LocketSettings.markZoomWhileRecordingPatchApplied();
        LocketSettings.markPhotoUploadSizePatchApplied();
        LocketSettings.markNowPlayingPatchApplied();
        assertTrue(LocketSettings.NOW_PLAYING.isApplied());
        assertFalse(LocketSettings.NOW_PLAYING.isActive());
        assertTrue(LocketSettings.CAPTION_TAGS.isActive());
        assertTrue(LocketSettings.GIF_TO_VIDEO.isActive());
        assertTrue(LocketSettings.ZOOM_WHILE_RECORDING.isActive());
        assertTrue(LocketSettings.PHOTO_UPLOAD_SIZE.isApplied());
        assertEquals(92, LocketSettings.PHOTO_UPLOAD_QUALITY.get());
        assertEquals(1440, LocketSettings.PHOTO_UPLOAD_SIZE.get());
    }

    private static void setStaticField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }
}
