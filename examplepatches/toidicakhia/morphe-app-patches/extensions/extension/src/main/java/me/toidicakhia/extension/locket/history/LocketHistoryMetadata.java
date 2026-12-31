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

import android.content.Context;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/** Reads the media that History has available for a snap. */
final class LocketHistoryMetadata {
    private static final long MAX_PHOTO_BYTES = 25L * 1024 * 1024;
    private static final long MAX_VIDEO_BYTES = 100L * 1024 * 1024;

    enum Kind { PHOTO, VIDEO, PREVIEW }

    static final class Media {
        final Kind kind;
        final Map<String, String> details = new LinkedHashMap<>();
        final Map<String, String> exif = new LinkedHashMap<>();
        long fileSizeBytes;

        Media(Kind kind) {
            this.kind = kind;
        }
    }

    interface MediaReader {
        Media read(Kind kind);
    }

    private LocketHistoryMetadata() {}

    static Media read(Context context, LocketHistoryMoment moment) {
        File image = null;
        File video = null;
        if (!moment.uid.isEmpty()) {
            for (LocketBookmarksStore.BookmarkEntry entry : LocketBookmarksStore.listBookmarks(context)) {
                if (moment.uid.equals(entry.canonicalUid)) {
                    image = LocketBookmarksStore.resolveLocalMediaFile(context, entry.localImagePath);
                    video = LocketBookmarksStore.resolveLocalMediaFile(context, entry.localVideoPath);
                    break;
                }
            }
        }
        File cachedImage = image;
        File cachedVideo = video;
        return readMomentMedia(moment, kind -> kind == Kind.VIDEO
                ? readSource(context, kind, cachedVideo, moment.videoUrl, MAX_VIDEO_BYTES)
                : readSource(context, kind, cachedImage, moment.thumbnailUrl, MAX_PHOTO_BYTES));
    }

    static Media readMomentMedia(LocketHistoryMoment moment, MediaReader reader) {
        if (!moment.isVideo) {
            return reader.read(Kind.PHOTO);
        }
        Media video = reader.read(Kind.VIDEO);
        return video == null && !Thread.currentThread().isInterrupted() ? reader.read(Kind.PREVIEW) : video;
    }

    private static Media readSource(Context context, Kind kind, File cached, String url, long maxBytes) {
        if (Thread.currentThread().isInterrupted()) {
            return null;
        }
        if (cached != null) {
            Media media = readFile(cached, kind, maxBytes);
            if (media != null) {
                return media;
            }
        }
        if (Thread.currentThread().isInterrupted() || !LocketVipStore.isAllowedMediaUrl(url)) {
            return null;
        }
        File temporary = null;
        try {
            temporary = File.createTempFile("locket-metadata-", ".tmp", context.getCacheDir());
            HttpURLConnection connection = LocketVipStore.openValidatedMediaConnection(url, 5_000, 8_000);
            if (connection == null) {
                return null;
            }
            try {
                if (connection.getResponseCode() != HttpURLConnection.HTTP_OK
                        || connection.getContentLength() > maxBytes) {
                    return null;
                }
                try (InputStream input = new FilterInputStream(connection.getInputStream()) {
                         @Override
                         public int read(byte[] buffer, int offset, int length) throws IOException {
                             if (Thread.currentThread().isInterrupted()) {
                                 throw new InterruptedIOException();
                             }
                             return super.read(buffer, offset, length);
                         }
                     };
                     FileOutputStream output = new FileOutputStream(temporary)) {
                    LocketGallerySaver.copyBoundedNonEmpty(input, output, maxBytes, true);
                }
            } finally {
                connection.disconnect();
            }
            return Thread.currentThread().isInterrupted() ? null : readFile(temporary, kind, maxBytes);
        } catch (IOException | RuntimeException ignored) {
            return null;
        } finally {
            if (temporary != null) {
                temporary.delete();
            }
        }
    }

    private static Media readFile(File file, Kind kind, long maxBytes) {
        try {
            long size = file.length();
            if (size <= 0 || size > maxBytes) {
                return null;
            }
            Media result = kind == Kind.VIDEO ? readVideo(file) : readImage(file, kind);
            if (result != null) {
                result.fileSizeBytes = size;
            }
            return result;
        } catch (IOException | RuntimeException ignored) {
            return null;
        }
    }

    private static Media readImage(File file, Kind kind) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        Media result = new Media(kind);
        result.details.put("metadata_dimensions", bounds.outWidth + " × " + bounds.outHeight);
        put(result.details, "metadata_format", bounds.outMimeType);
        try {
            ExifInterface exif = new ExifInterface(file.getPath());
            result.exif.putAll(readExifTags(exif::getAttribute));
            float[] location = new float[2];
            if (exif.getLatLong(location)) {
                result.exif.put("metadata_coordinates",
                        String.format(Locale.ROOT, "%.6f, %.6f", location[0], location[1]));
            }
        } catch (IOException | RuntimeException ignored) {
            // Image bounds and file size are still useful when embedded EXIF cannot be read.
        }
        return result;
    }

    static Map<String, String> readExifTags(Function<String, String> attribute) {
        Map<String, String> exif = new LinkedHashMap<>();
        put(exif, "metadata_camera_make", attribute.apply(ExifInterface.TAG_MAKE));
        put(exif, "metadata_camera_model", attribute.apply(ExifInterface.TAG_MODEL));
        put(exif, "metadata_exif_date", attribute.apply(ExifInterface.TAG_DATETIME_ORIGINAL));
        put(exif, "metadata_exposure", attribute.apply(ExifInterface.TAG_EXPOSURE_TIME));
        put(exif, "metadata_aperture", attribute.apply(ExifInterface.TAG_F_NUMBER));
        put(exif, "metadata_iso", attribute.apply(ExifInterface.TAG_ISO_SPEED_RATINGS));
        put(exif, "metadata_focal_length", attribute.apply(ExifInterface.TAG_FOCAL_LENGTH));
        return exif;
    }

    private static Media readVideo(File file) throws IOException {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(file.getPath());
            if (!"yes".equals(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO))) {
                return null;
            }
            Media result = new Media(Kind.VIDEO);
            String width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
            String height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
            if (width != null && height != null) {
                result.details.put("metadata_dimensions", width + " × " + height);
            }
            put(result.details, "metadata_format",
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE));
            String duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (duration != null) {
                long millis = Long.parseLong(duration);
                if (millis >= 0) {
                    result.details.put("metadata_duration",
                            String.format(Locale.ROOT, "%d:%02d.%03d", millis / 60_000, millis / 1_000 % 60,
                                    millis % 1_000));
                }
            }
            return result;
        } finally {
            retriever.release();
        }
    }

    private static void put(Map<String, String> rows, String key, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        String trimmed = value.trim();
        rows.put(key, trimmed.length() > 200 ? trimmed.substring(0, 200) + "…" : trimmed);
    }
}
