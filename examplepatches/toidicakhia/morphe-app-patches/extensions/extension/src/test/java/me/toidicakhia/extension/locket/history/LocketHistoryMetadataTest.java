/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
package me.toidicakhia.extension.locket.history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import android.media.ExifInterface;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.history.LocketHistoryMetadata.Kind;
import me.toidicakhia.extension.locket.history.LocketHistoryMetadata.Media;

class LocketHistoryMetadataTest {
    @Test
    void timestampConversionDoesNotOverflowForMalformedFutureDates() {
        LocketHistoryMoment moment = new LocketHistoryMoment(
                "snap", "author", "", "", "", "", "", Long.MAX_VALUE, false, false);

        assertEquals(Long.MAX_VALUE, moment.timestampMs());
    }

    @Test
    void photoLooksUpOnlyPhotoMedia() {
        Media photo = new Media(Kind.PHOTO);
        Media result = LocketHistoryMetadata.readMomentMedia(moment(false, ""), kind -> {
            assertEquals(Kind.PHOTO, kind);
            return photo;
        });
        assertSame(photo, result);
    }

    @Test
    void videoCanUseCachedMediaEvenWithoutAVideoUrl() {
        Media video = new Media(Kind.VIDEO);
        Media result = LocketHistoryMetadata.readMomentMedia(moment(true, ""), kind -> {
            assertEquals(Kind.VIDEO, kind);
            return video;
        });
        assertSame(video, result);
    }

    @Test
    void unreadableVideoFallsBackToALabeledPreview() {
        List<Kind> attempts = new ArrayList<>();
        Media preview = new Media(Kind.PREVIEW);
        Media result = LocketHistoryMetadata.readMomentMedia(moment(true, "video"), kind -> {
            attempts.add(kind);
            return kind == Kind.PREVIEW ? preview : null;
        });

        assertEquals(List.of(Kind.VIDEO, Kind.PREVIEW), attempts);
        assertSame(preview, result);
    }

    @Test
    void missingMediaReturnsNoResult() {
        assertNull(LocketHistoryMetadata.readMomentMedia(moment(true, ""), kind -> null));
        assertNull(LocketHistoryMetadata.readMomentMedia(moment(false, ""), kind -> null));
    }

    @Test
    void exifRowsKeepPresentTagsAndOmitMissingOrBlankValues() {
        Map<String, String> attributes = Map.of(
                ExifInterface.TAG_MAKE, "  Camera maker ",
                ExifInterface.TAG_MODEL, " ",
                ExifInterface.TAG_DATETIME_ORIGINAL, "2026:12:29 09:15:03",
                ExifInterface.TAG_EXPOSURE_TIME, "0.004",
                ExifInterface.TAG_ISO_SPEED_RATINGS, "100",
                ExifInterface.TAG_FOCAL_LENGTH, "41/10");

        assertEquals(Map.of(
                "metadata_camera_make", "Camera maker",
                "metadata_exif_date", "2026:12:29 09:15:03",
                "metadata_exposure", "0.004",
                "metadata_iso", "100",
                "metadata_focal_length", "41/10"), LocketHistoryMetadata.readExifTags(attributes::get));
        assertEquals(Map.of(), LocketHistoryMetadata.readExifTags(tag -> null));
    }

    private static LocketHistoryMoment moment(boolean video, String videoUrl) {
        return new LocketHistoryMoment("snap", "", "", "image", videoUrl, "", "", 0L, false, video);
    }
}
