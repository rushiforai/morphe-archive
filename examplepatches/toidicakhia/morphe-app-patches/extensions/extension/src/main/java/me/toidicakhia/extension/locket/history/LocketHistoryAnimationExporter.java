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

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** Exports the received video selected in History using Android frame extraction and gallery storage. */
final class LocketHistoryAnimationExporter {
    private static final String TAG = "LocketAnimationExport";
    private static final int MAX_EDGE = 320;
    private static final int FRAME_INTERVAL_MS = 100;
    private static final int MAX_FRAMES = 120;
    private static final int MAX_GIF_DELAY_CS = 65535;
    private static final long MAX_VIDEO_BYTES = 100L * 1024 * 1024;
    private static final long MAX_OUTPUT_BYTES = 32L * 1024 * 1024;
    private static final int REQUEST_WRITE_STORAGE = 9421;
    private static final AtomicBoolean EXPORTING = new AtomicBoolean();

    private enum Format {
        GIF("gif", "locket.animation_save_gif"),
        WEBP("webp", "locket.animation_save_webp");

        final String extension;
        final String label;

        Format(String extension, String label) {
            this.extension = extension;
            this.label = label;
        }
    }

    private LocketHistoryAnimationExporter() {}

    static boolean canExport(LocketHistoryMoment moment) {
        return moment != null && !moment.isOwn && !moment.authorUid.isEmpty()
                && LocketVipStore.isEffectiveVideo(moment);
    }

    static void showFormatPicker(Activity activity, LocketHistoryMoment moment) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || !canExport(moment)) {
            return;
        }
        if (EXPORTING.get()) {
            LocketUiKit.toast(activity, LocketStrings.t("locket.animation_export_in_progress"));
            return;
        }
        LocketUiKit.showIfAlive(activity, new AlertDialog.Builder(activity)
                .setTitle(LocketStrings.t("locket.animation_export"))
                .setItems(new String[] {LocketStrings.t(Format.GIF.label), LocketStrings.t(Format.WEBP.label)},
                        (dialog, which) -> startExport(activity, moment,
                                which == 0 ? Format.GIF : Format.WEBP))
                .setNegativeButton(LocketStrings.t("locket.cancel"), null)
                .create());
    }

    private static void startExport(Activity activity, LocketHistoryMoment moment, Format format) {
        if (Build.VERSION.SDK_INT < 29 && activity.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[] {Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_WRITE_STORAGE);
            LocketUiKit.toast(activity, LocketStrings.t("locket.grant_storage_permission_and_try_again"));
            return;
        }
        Context context = activity.getApplicationContext();
        if (!EXPORTING.compareAndSet(false, true)) {
            LocketUiKit.toast(context, LocketStrings.t("locket.animation_export_in_progress"));
            return;
        }
        LocketUiKit.toast(context, LocketStrings.t("locket.animation_export_in_progress"));
        new Thread(() -> {
            boolean saved = false;
            try {
                saved = export(context, moment, format);
            } catch (IOException | RuntimeException | OutOfMemoryError e) {
                LocketLogger.w(TAG, "Could not export history animation", e);
            } finally {
                EXPORTING.set(false);
            }
            String result = saved ? "locket.animation_export_saved" : "locket.animation_export_failed";
            new Handler(Looper.getMainLooper()).post(() -> LocketUiKit.toast(context, LocketStrings.t(result)));
        }, TAG).start();
    }

    private static boolean export(Context context, LocketHistoryMoment moment, Format format) throws IOException {
        File downloaded = null;
        File output = File.createTempFile("locket-animation-", "." + format.extension, context.getCacheDir());
        try {
            File video = findCachedVideo(context, moment);
            if (video == null) {
                downloaded = File.createTempFile("locket-animation-source-", ".mp4", context.getCacheDir());
                downloadVideo(moment.videoUrl, downloaded);
                video = downloaded;
            }
            encode(video, output, format);
            long now = System.currentTimeMillis();
            try (InputStream in = new FileInputStream(output)) {
                return LocketGallerySaver.saveStreamToRelativePath(context, in, LocketGallerySaver.DEFAULT_BASE_DIR,
                        "Locket-" + now + "." + format.extension, "image/" + format.extension, false, now,
                        MAX_OUTPUT_BYTES, TAG);
            }
        } finally {
            output.delete();
            if (downloaded != null) {
                downloaded.delete();
            }
        }
    }

    private static File findCachedVideo(Context context, LocketHistoryMoment moment) {
        for (LocketBookmarksStore.BookmarkEntry entry : LocketBookmarksStore.listBookmarks(context)) {
            if (entry.canonicalUid.equals(moment.uid)) {
                return LocketBookmarksStore.resolveLocalMediaFile(context, entry.localVideoPath);
            }
        }
        return null;
    }

    private static void downloadVideo(String url, File destination) throws IOException {
        HttpURLConnection connection = LocketVipStore.openValidatedMediaConnection(url, 10_000, 15_000);
        if (connection == null) {
            throw new IOException("Unavailable video URL");
        }
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("Video download failed");
            }
            try (InputStream in = connection.getInputStream(); OutputStream out = new FileOutputStream(destination)) {
                if (!LocketGallerySaver.copyBoundedNonEmpty(in, out, MAX_VIDEO_BYTES, true)) {
                    throw new IOException("Empty video download");
                }
            }
        } finally {
            connection.disconnect();
        }
    }

    private static void encode(File video, File output, Format format) throws IOException {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        int riffSize = 0;
        try (OutputStream out = new BufferedOutputStream(new FileOutputStream(output))) {
            retriever.setDataSource(video.getAbsolutePath());
            long durationMs = Long.parseLong(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            if (durationMs <= 0 || durationMs > MAX_FRAMES * MAX_GIF_DELAY_CS * 10L) {
                throw new IOException("Unsupported video duration");
            }
            int frameCount = (int) Math.min(MAX_FRAMES, (durationMs + FRAME_INTERVAL_MS - 1) / FRAME_INTERVAL_MS);
            int edge = Math.min(MAX_EDGE, Math.max(
                    Integer.parseInt(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)),
                    Integer.parseInt(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT))));
            Bitmap first = readFrame(retriever, 0, edge);
            int width = first.getWidth();
            int height = first.getHeight();
            try {
                if (format == Format.GIF) {
                    LocketGifWriter gif = new LocketGifWriter(out, width, height);
                    int[] pixels = new int[width * height];
                    writeFrames(retriever, first, edge, durationMs, frameCount, (frame, start, end) -> {
                        frame.getPixels(pixels, 0, width, 0, 0, width, height);
                        // Round cumulative timestamps to GIF centiseconds to avoid accumulating rounding error.
                        int delay = (int) (Math.round(end / 10.0) - Math.round(start / 10.0));
                        gif.writeFrame(pixels, Math.max(2, delay));
                    });
                    gif.finish();
                } else {
                    LocketAnimatedWebpWriter webp = new LocketAnimatedWebpWriter(out, width, height);
                    ByteArrayOutputStream encodedFrame = new ByteArrayOutputStream();
                    writeFrames(retriever, first, edge, durationMs, frameCount, (frame, start, end) -> {
                        encodedFrame.reset();
                        frame.setHasAlpha(false);
                        if (!frame.compress(lossyWebpFormat(), 82, encodedFrame)) {
                            throw new IOException("Could not compress WebP frame");
                        }
                        webp.writeFrame(encodedFrame.toByteArray(), (int) Math.max(10, end - start));
                    });
                    riffSize = webp.riffSize();
                }
            } finally {
                first.recycle();
            }
        } finally {
            retriever.release();
        }
        if (format == Format.WEBP) {
            try (RandomAccessFile file = new RandomAccessFile(output, "rw")) {
                file.seek(4);
                file.writeInt(Integer.reverseBytes(riffSize));
            }
        }
    }

    @FunctionalInterface
    private interface FrameConsumer {
        void write(Bitmap bitmap, long startMs, long endMs) throws IOException;
    }

    private static void writeFrames(MediaMetadataRetriever retriever, Bitmap first, int edge, long durationMs,
            int frameCount, FrameConsumer consumer) throws IOException {
        for (int i = 0; i < frameCount; i++) {
            long start = durationMs * i / frameCount;
            long end = durationMs * (i + 1) / frameCount;
            Bitmap frame = i == 0 ? first : readFrame(retriever, start, edge);
            try {
                if (frame.getWidth() != first.getWidth() || frame.getHeight() != first.getHeight()) {
                    throw new IOException("Video frame dimensions changed during export");
                }
                consumer.write(frame, start, end);
            } finally {
                if (frame != first) {
                    frame.recycle();
                }
            }
        }
    }

    private static Bitmap readFrame(MediaMetadataRetriever retriever, long timeMs, int edge) throws IOException {
        Bitmap frame = Build.VERSION.SDK_INT >= 27
                ? retriever.getScaledFrameAtTime(timeMs * 1000, MediaMetadataRetriever.OPTION_CLOSEST, edge, edge)
                : retriever.getFrameAtTime(timeMs * 1000, MediaMetadataRetriever.OPTION_CLOSEST);
        if (frame == null) {
            throw new IOException("Could not decode video frame");
        }
        int width = frame.getWidth();
        int height = frame.getHeight();
        int longest = Math.max(width, height);
        if (longest <= edge) {
            return frame;
        }
        try {
            return Bitmap.createScaledBitmap(frame, Math.max(1, width * edge / longest),
                    Math.max(1, height * edge / longest), true);
        } finally {
            frame.recycle();
        }
    }

    @SuppressWarnings("deprecation")
    private static Bitmap.CompressFormat lossyWebpFormat() {
        return Build.VERSION.SDK_INT >= 30 ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
    }
}
