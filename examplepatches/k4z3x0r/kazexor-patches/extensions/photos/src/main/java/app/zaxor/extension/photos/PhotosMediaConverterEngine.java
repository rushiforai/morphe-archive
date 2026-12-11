/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosMediaConverterEngine.java
// Java / Android API 26+ / Clean-room HEIC/AVIF/WEBP->JPEG Converter & Lossless Hardware MediaExtractor/MediaMuxer Video Trimmer

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Pure Android Media Framework converter &amp; lossless remux studio (zero FFmpeg binary bloat):
 * <ul>
 *   <li><b>Universal Image Converter:</b> Decodes HEIC / HEIF / AVIF / WEBP / PNG via outlined
 *       API 28+ {@link ImageDecoder} (with API 26-27 {@link BitmapFactory} fallback) into clean
 *       EXIF/GPS-free JPEG at user-selected quality (80% / 90% / 95%).</li>
 *   <li><b>Lossless Keyframe Video Trimmer:</b> Uses {@link MediaExtractor} + {@link MediaMuxer}
 *       to trim MP4/MKV/MOV clips at I/O speed with zero re-encoding while preserving 4K HDR
 *       streams, audio sync, and display orientation hints.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosMediaConverterEngine {

    public static final int QUALITY_COMPACT = 80;
    public static final int QUALITY_BALANCED = 90;
    public static final int QUALITY_STUDIO = 95;
    public static final int TRACKS_BOTH = 0;
    public static final int TRACKS_VIDEO_ONLY = 1;
    public static final int TRACKS_AUDIO_ONLY = 2;
    private static final int MUXER_BUFFER_BYTES = 1024 * 1024; // 1 MiB sample buffer (safe for 4K IDR frames)

    public static final class VideoProbe {
        public final int width;
        public final int height;
        public final long durationMs;
        public final int bitrateBps;
        public final int rotationDeg;
        public final String mime;

        public VideoProbe(int width, int height, long durationMs, int bitrateBps, int rotationDeg, String mime) {
            this.width = width;
            this.height = height;
            this.durationMs = Math.max(0L, durationMs);
            this.bitrateBps = Math.max(0, bitrateBps);
            this.rotationDeg = rotationDeg;
            this.mime = mime != null ? mime : "video/mp4";
        }
    }

    private PhotosMediaConverterEngine() {
    }

    /**
     * Pure deterministic trim-window normalizer: clamps {@code [startMs, endMs]} to
     * {@code [0, durationMs]} and guarantees at least 500ms duration when valid.
     */
    public static long[] normalizeTrimWindow(long durationMs, long startMs, long endMs) {
        if (durationMs <= 0L) return new long[]{0L, 0L};
        long s = Math.max(0L, Math.min(startMs, durationMs));
        long e = endMs <= 0L ? durationMs : Math.max(s, Math.min(endMs, durationMs));
        if (e - s < 500L) {
            e = Math.min(durationMs, s + 500L);
            if (e - s < 500L) {
                s = Math.max(0L, e - 500L);
            }
        }
        return new long[]{s, e};
    }

    /**
     * Pure quality clamp for JPEG conversion (50..100).
     */
    public static int clampJpegQuality(int raw) {
        return Math.max(50, Math.min(100, raw));
    }

    /**
     * Deterministic H.264/HEVC target bitrate advisor for video telemetry summaries.
     */
    public static int recommendBitrateBps(int heightPx, boolean compactTier) {
        if (heightPx >= 2160) return compactTier ? 16_000_000 : 28_000_000;
        if (heightPx >= 1080) return compactTier ? 5_000_000 : 8_500_000;
        if (heightPx >= 720) return compactTier ? 2_500_000 : 4_500_000;
        return compactTier ? 1_200_000 : 2_000_000;
    }

    /**
     * Pure frame-nudge helper advancing or rewinding a video timestamp by {@code frameDelta}
     * (~33ms per 30fps frame) clamped strictly inside {@code [0, durationMs]}.
     */
    public static long nudgeFrameTimestampMs(long currentMs, long durationMs, int frameDelta) {
        if (durationMs <= 0L) return 0L;
        long next = currentMs + (frameDelta * 33L);
        return Math.max(0L, Math.min(durationMs, next));
    }

    /**
     * Pure track-selection predicate for lossless remux (Both / Mute Video-Only / Extract Audio-Only).
     */
    public static boolean shouldIncludeTrackMime(String mime, int trackMode) {
        if (mime == null) return false;
        if (trackMode == TRACKS_VIDEO_ONLY) return mime.startsWith("video/");
        if (trackMode == TRACKS_AUDIO_ONLY) return mime.startsWith("audio/");
        return mime.startsWith("video/") || mime.startsWith("audio/");
    }

    public static VideoProbe probeVideo(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return null;
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(ctx, uri);
            int w = parseIntSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            int h = parseIntSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            long dur = parseLongSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));
            int br = parseIntSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE));
            int rot = parseIntSafe(mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION));
            String mime = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE);
            return new VideoProbe(w, h, dur, br, rot, mime);
        } catch (Throwable e) {
            PhotosLogger.warn("Video probe failed", e);
            return null;
        } finally {
            try {
                mmr.release();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void openConverterStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] items = {
                PhotosI18n.t("1. Convert HEIC / AVIF / WEBP / PNG \u2192 Clean JPEG (92%)",
                        "1. Chuyển ảnh HEIC / AVIF / WEBP / PNG \u2192 JPEG sạch (92%)"),
                PhotosI18n.t("2. Convert & Compress Image \u2192 Compact JPEG (80%)",
                        "2. Nén nhẹ ảnh gửi nhanh \u2192 JPEG gọn (80%)"),
                PhotosI18n.t("3. Lossless Video Trim, Mute Audio & Extract .m4a",
                        "3. Cắt video, tắt tiếng & tách nhạc .m4a (không suy hao)"),
                PhotosI18n.t("4. Exact 4K Video Frame Grabber (-1f / +1f Still)",
                        "4. Bắt ảnh tĩnh 4K từng khung hình (-1f / +1f sạch EXIF)"),
                PhotosI18n.t("5. Video \u2192 Animated GIF89a (Pure-Java LZW Loop)",
                        "5. Xuất Video sang Ảnh Động GIF89a (Nén LZW thuần Java)"),
                PhotosI18n.t("6. Video Storyboard Contact Sheet (3\u00d73 / 4\u00d74 Grid)",
                        "6. Tạo bảng lưới khung hình Video (Lưới 3\u00d73 / 4\u00d74 kèm giây)"),
                PhotosI18n.t("7. Hardware Target-MB Video Compressor (<15/25/50 MB + Keep GPS)",
                        "7. Nén Video Phần Cứng Mục Tiêu (<15/25/50 MB + Giữ Nguyên GPS)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Media Converter, GIF & 4K Frame Studio", "Đổi định dạng, GIF & Bắt khung 4K"),
                PhotosI18n.t("Offline lossless remux, GIF89a & storyboard sheet", "Xử lý ngoại tuyến không suy hao, xuất GIF & bảng lưới"),
                items, which -> {
                    if (!(activity instanceof PhotosSettingsActivity)) return;
                    PhotosSettingsActivity host = (PhotosSettingsActivity) activity;
                    if (which == 0) {
                        host.launchSafPickConvertImage(92);
                    } else if (which == 1) {
                        host.launchSafPickConvertImage(QUALITY_COMPACT);
                    } else if (which == 2) {
                        host.launchSafPickTrimVideo();
                    } else if (which == 3) {
                        host.launchSafPickFrameVideo();
                    } else if (which == 4) {
                        host.launchSafPickGifVideo();
                    } else if (which == 5) {
                        host.launchSafPickContactSheetVideo();
                    } else if (which == 6) {
                        host.launchSafPickCompressVideo();
                    }
                });
    }

    public static void convertImageUriToCleanJpegAsync(Activity activity, Uri sourceUri, int quality) {
        if (activity == null || sourceUri == null) return;
        final int cleanQuality = clampJpegQuality(quality);
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Converting to clean EXIF-free JPEG (" + cleanQuality + "%)…",
                        "Đang chuyển sang JPEG sạch EXIF (" + cleanQuality + "%)…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap bmp = null;
            try {
                bmp = decodeAnyImage(appCtx, sourceUri);
                if (bmp == null) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            PhotosI18n.t("Unable to decode image format", "Không giải mã được định dạng ảnh này"),
                            Toast.LENGTH_LONG).show());
                    return;
                }
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, cleanQuality, bos);
                byte[] outBytes = bos.toByteArray();
                String outName = "PhotosX0R_Conv_Q" + cleanQuality + "_" + System.currentTimeMillis() + ".jpg";
                Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(
                        appCtx, outBytes, "image/jpeg", outName, false);
                PhotosHooks.recordHit("media_converter_image_jpeg");
                activity.runOnUiThread(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        Toast.makeText(activity,
                                saved != null
                                        ? PhotosI18n.t("Saved Clean JPEG (" + PhotosStorageHygieneEngine.formatBytes(outBytes.length) + ")",
                                                "Đã lưu JPEG sạch (" + PhotosStorageHygieneEngine.formatBytes(outBytes.length) + ")")
                                        : PhotosI18n.t("Save failed", "Lưu ảnh thất bại"),
                                Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Throwable e) {
                PhotosLogger.warn("Image convert failed", e);
            } finally {
                if (bmp != null) bmp.recycle();
            }
        }, "PhotosX0R-ImgConvert").start();
    }

    public static void inspectAndTrimVideoUri(Activity activity, Uri videoUri) {
        if (activity == null || videoUri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            VideoProbe probe = probeVideo(appCtx, videoUri);
            activity.runOnUiThread(() -> showTrimPresetDialog(activity, videoUri, probe));
        }, "PhotosX0R-VideoProbe").start();
    }

    private static void showTrimPresetDialog(Activity activity, Uri videoUri, VideoProbe probe) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (probe == null || probe.durationMs < 1000L) {
            Toast.makeText(activity,
                    PhotosI18n.t("Cannot read video stream metadata", "Không đọc được thông số luồng video"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        long dur = probe.durationMs;
        String[] presets = {
                PhotosI18n.t("1. First 15s (Lossless Keyframe Cut)", "1. Cắt 15 giây đầu (Không nén lại)"),
                PhotosI18n.t("2. First 30s (Lossless Keyframe Cut)", "2. Cắt 30 giây đầu (Không nén lại)"),
                PhotosI18n.t("3. First Half (0% \u2013 50%)", "3. Cắt nửa đầu (0% \u2013 50%)"),
                PhotosI18n.t("4. Second Half (50% \u2013 100%)", "4. Cắt nửa sau (50% \u2013 100%)"),
                PhotosI18n.t("5. Mute Video Losslessly (Strip Audio Track)",
                        "5. Tắt tiếng video không nén lại (Giữ 100% chất lượng)"),
                PhotosI18n.t("6. Extract Original Audio Track (.m4a Lossless)",
                        "6. Tách âm thanh gốc từ video (.m4a không suy hao)"),
                PhotosI18n.t("7. Exact 4K Still Frame Grabber (-1f / +1f)",
                        "7. Bắt ảnh tĩnh 4K từng khung hình (-1f / +1f)"),
                PhotosI18n.t("8. Fast Clean Remux (Full Duration, Strip Junk)",
                        "8. Đóng gói lại sạch MP4 (Giữ 100% chất lượng)")
        };
        String title = String.format(Locale.US, "%dx%d \u2022 %s",
                probe.width, probe.height, PhotosStorageHygieneEngine.formatDuration(dur));
        PhotosAuroraModal.showActions(activity, title,
                PhotosI18n.t("Zero re-encode lossless video tools", "Công cụ xử lý video không suy hao"),
                presets, which -> {
                    long startMs = 0L;
                    long endMs = dur;
                    if (which == 0) endMs = Math.min(dur, 15_000L);
                    else if (which == 1) endMs = Math.min(dur, 30_000L);
                    else if (which == 2) endMs = dur / 2L;
                    else if (which == 3) startMs = dur / 2L;
                    else if (which == 4) {
                        runLosslessVideoRemuxAsync(activity, videoUri, probe, 0L, dur, TRACKS_VIDEO_ONLY);
                        return;
                    } else if (which == 5) {
                        runLosslessVideoRemuxAsync(activity, videoUri, probe, 0L, dur, TRACKS_AUDIO_ONLY);
                        return;
                    } else if (which == 6) {
                        openExactFrameGrabberDialog(activity, videoUri, probe);
                        return;
                    }
                    runLosslessVideoRemuxAsync(activity, videoUri, probe, startMs, endMs, TRACKS_BOTH);
                });
    }

    public static void inspectAndOpenFrameGrabber(Activity activity, Uri videoUri) {
        if (activity == null || videoUri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            VideoProbe probe = probeVideo(appCtx, videoUri);
            activity.runOnUiThread(() -> openExactFrameGrabberDialog(activity, videoUri, probe));
        }, "PhotosX0R-FrameProbe").start();
    }

    public static void openExactFrameGrabberDialog(Activity activity, Uri videoUri, VideoProbe probe) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (probe == null || probe.durationMs <= 0L) {
            Toast.makeText(activity, PhotosI18n.t("Cannot read video frames", "Không đọc được khung hình video"),
                    Toast.LENGTH_LONG).show();
            return;
        }
        final long durMs = probe.durationMs;
        final long[] posMs = {Math.min(durMs / 2L, durMs)};
        android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int pad = Math.round(12 * dm.density);

        android.widget.LinearLayout root = new android.widget.LinearLayout(activity);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        final android.widget.TextView timeTv = new android.widget.TextView(activity);
        timeTv.setText(String.format(Locale.US, "%dx%d · %.2fs / %.2fs",
                probe.width, probe.height, posMs[0] / 1000.0, durMs / 1000.0));
        timeTv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f);
        timeTv.setPadding(0, 0, 0, Math.round(8 * dm.density));
        root.addView(timeTv);

        final android.widget.SeekBar seek = new android.widget.SeekBar(activity);
        seek.setMax(1000);
        seek.setProgress(500);
        seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(android.widget.SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    posMs[0] = (durMs * progress) / 1000L;
                    timeTv.setText(String.format(Locale.US, "%dx%d · %.2fs / %.2fs",
                            probe.width, probe.height, posMs[0] / 1000.0, durMs / 1000.0));
                }
            }
            @Override public void onStartTrackingTouch(android.widget.SeekBar bar) {}
            @Override public void onStopTrackingTouch(android.widget.SeekBar bar) {}
        });
        root.addView(seek);

        android.widget.LinearLayout nudgeRow = new android.widget.LinearLayout(activity);
        nudgeRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        nudgeRow.setPadding(0, Math.round(10 * dm.density), 0, 0);
        String[] labels = {"-1s", "-1f (-33ms)", "+1f (+33ms)", "+1s"};
        int[] deltas = {-30, -1, 1, 30};
        for (int i = 0; i < labels.length; i++) {
            final int delta = deltas[i];
            android.widget.TextView b = new android.widget.TextView(activity);
            b.setText(labels[i]);
            b.setGravity(android.view.Gravity.CENTER);
            b.setPadding(Math.round(4 * dm.density), Math.round(8 * dm.density),
                    Math.round(4 * dm.density), Math.round(8 * dm.density));
            b.setBackgroundColor(0xFF334155);
            b.setTextColor(android.graphics.Color.WHITE);
            b.setOnClickListener(v -> {
                posMs[0] = nudgeFrameTimestampMs(posMs[0], durMs, delta);
                seek.setProgress((int) Math.min(1000L, (posMs[0] * 1000L) / Math.max(1L, durMs)));
                timeTv.setText(String.format(Locale.US, "%dx%d · %.3fs / %.2fs",
                        probe.width, probe.height, posMs[0] / 1000.0, durMs / 1000.0));
            });
            android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                    0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Math.round(3 * dm.density), 0, Math.round(3 * dm.density), 0);
            nudgeRow.addView(b, lp);
        }
        root.addView(nudgeRow);

        PhotosAuroraModal.showCustomView(activity,
                PhotosI18n.t("Exact 4K Frame Grabber", "Bắt ảnh tĩnh 4K từng khung"),
                String.format(Locale.US, "%dx%d \u2022 %s", probe.width, probe.height, PhotosStorageHygieneEngine.formatDuration(durMs)),
                root,
                PhotosI18n.t("Export Still JPEG", "Xuất ảnh sạch EXIF"),
                () -> extractExactFrameAsync(activity, videoUri, posMs[0]),
                PhotosI18n.t("Cancel", "Hủy"), null, null, null);
    }

    private static void extractExactFrameAsync(Activity activity, Uri videoUri, long timestampMs) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Extracting exact native video frame…", "Đang trích xuất khung hình gốc…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            Bitmap frame = null;
            try {
                mmr.setDataSource(appCtx, videoUri);
                frame = mmr.getFrameAtTime(timestampMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST);
                if (frame == null) {
                    frame = mmr.getFrameAtTime(timestampMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                }
                if (frame == null) return;
                byte[] clean = PhotosPrivacyStudioEngine.compressAndScrubCleanJpeg(frame, 96);
                long dateTakenMs = 0L;
                if (clean != null && PhotosSettings.isGeoPreserveOnExportEnabled()) {
                    PhotosUniversalMetadataEngine.CaptureGeoMetadata geo =
                            PhotosGeoCaptureGuardian.extractOrResolveVideoCaptureMeta(appCtx, videoUri);
                    if (geo != null && geo.hasValidGps()) {
                        byte[] withGeo = PhotosUniversalMetadataEngine.injectJpegMetadataLossless(clean, geo);
                        if (withGeo != null) {
                            clean = withGeo;
                            dateTakenMs = geo.captureEpochMs;
                        }
                    }
                }
                String name = "PhotosX0R_Frame_" + timestampMs + "ms_" + System.currentTimeMillis() + ".jpg";
                Uri saved = clean != null
                        ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, clean, "image/jpeg", name, false, dateTakenMs)
                        : null;
                PhotosHooks.recordHit("media_converter_frame_grab");
                final int fw = frame.getWidth();
                final int fh = frame.getHeight();
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved exact frame (" + fw + "×" + fh + "): " + name,
                                        "Đã lưu ảnh tĩnh (" + fw + "×" + fh + "): " + name)
                                : PhotosI18n.t("Frame save failed", "Lưu khung hình thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("Exact video frame grab failed", e);
            } finally {
                if (frame != null && !frame.isRecycled()) frame.recycle();
                try {
                    mmr.release();
                } catch (Throwable ignored) {
                }
            }
        }, "PhotosX0R-FrameGrab").start();
    }

    private static void runLosslessVideoRemuxAsync(
            Activity activity,
            Uri videoUri,
            VideoProbe probe,
            long startMs,
            long endMs,
            int trackMode
    ) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        long[] win = normalizeTrimWindow(probe.durationMs, startMs, endMs);
        final long startUs = win[0] * 1000L;
        final long endUs = win[1] * 1000L;
        Toast.makeText(activity,
                PhotosI18n.t("Remuxing video losslessly…", "Đang xử lý luồng video/âm thanh không suy hao…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            String ext = (trackMode == TRACKS_AUDIO_ONLY) ? ".m4a" : ".mp4";
            File tmpOut = new File(appCtx.getCacheDir(), "photos_x0r_remux_" + System.currentTimeMillis() + ext);
            boolean ok = losslessRemuxTrim(appCtx, videoUri, tmpOut, startUs, endUs, probe.rotationDeg, trackMode);
            Uri saved = null;
            long outSize = 0L;
            if (ok && tmpOut.isFile() && tmpOut.length() > 0L) {
                if (trackMode == TRACKS_AUDIO_ONLY) {
                    outSize = tmpOut.length();
                    byte[] bytes = readFileBytesBounded(tmpOut, 128 * 1024 * 1024);
                    if (bytes != null) {
                        String outName = "PhotosX0R_Audio_" + System.currentTimeMillis() + ".m4a";
                        saved = PhotosDocumentPdfEngine.saveDocumentToDownloads(appCtx, bytes, "audio/mp4", outName);
                        PhotosHooks.recordHit("media_converter_audio_extract");
                    }
                } else {
                    File finalVideo = tmpOut;
                    File tmpGeo = null;
                    long dateTakenMs = 0L;
                    if (PhotosSettings.isGeoPreserveOnExportEnabled()) {
                        PhotosUniversalMetadataEngine.CaptureGeoMetadata geo =
                                PhotosGeoCaptureGuardian.extractOrResolveVideoCaptureMeta(appCtx, videoUri);
                        if (geo != null && geo.hasValidGps()) {
                            tmpGeo = new File(appCtx.getCacheDir(), "photos_x0r_remux_geo_" + System.currentTimeMillis() + ".mp4");
                            if (PhotosUniversalMetadataEngine.injectMp4MetadataFileLossless(tmpOut, tmpGeo, geo)) {
                                finalVideo = tmpGeo;
                                dateTakenMs = geo.captureEpochMs;
                            }
                        }
                    }
                    outSize = finalVideo.length();
                    String prefix = (trackMode == TRACKS_VIDEO_ONLY) ? "PhotosX0R_Muted_" : "PhotosX0R_Trim_";
                    String outName = prefix + System.currentTimeMillis() + ".mp4";
                    saved = PhotosMotionPhotoEngine.saveFileToPublicMediaStore(
                            appCtx, finalVideo, "video/mp4", outName, true, dateTakenMs);
                    if (tmpGeo != null) {
                        try {
                            tmpGeo.delete();
                        } catch (Throwable ignored) {
                        }
                    }
                    PhotosHooks.recordHit(trackMode == TRACKS_VIDEO_ONLY
                            ? "media_converter_video_mute"
                            : "media_converter_video_trim");
                }
            }
            try {
                tmpOut.delete();
            } catch (Throwable ignored) {
            }
            final Uri finalSaved = saved;
            final long finalSize = outSize;
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    String okMsg;
                    if (trackMode == TRACKS_AUDIO_ONLY) {
                        okMsg = PhotosI18n.t("Extracted lossless audio to Downloads/PhotosX0R (" + PhotosStorageHygieneEngine.formatBytes(finalSize) + ")",
                                "Đã tách âm thanh .m4a gốc vào Downloads/PhotosX0R (" + PhotosStorageHygieneEngine.formatBytes(finalSize) + ")");
                    } else if (trackMode == TRACKS_VIDEO_ONLY) {
                        okMsg = PhotosI18n.t("Saved muted lossless MP4 (" + PhotosStorageHygieneEngine.formatBytes(finalSize) + ")",
                                "Đã lưu video tắt tiếng 100% chất lượng gốc (" + PhotosStorageHygieneEngine.formatBytes(finalSize) + ")");
                    } else {
                        okMsg = PhotosI18n.t("Saved lossless MP4 (" + PhotosStorageHygieneEngine.formatBytes(finalSize) + ")",
                                "Đã lưu video MP4 gốc (" + PhotosStorageHygieneEngine.formatBytes(finalSize) + ")");
                    }
                    Toast.makeText(activity,
                            finalSaved != null
                                    ? okMsg
                                    : PhotosI18n.t("Remux failed (no compatible track found)",
                                            "Xử lý thất bại (không tìm thấy luồng codec tương thích)"),
                            Toast.LENGTH_LONG).show();
                }
            });
        }, "PhotosX0R-VideoTrim").start();
    }

    /**
     * Zero-re-encode hardware stream remuxer copying selected video/audio tracks in {@code [startUs, endUs]}.
     */
    private static boolean losslessRemuxTrim(
            Context ctx,
            Uri srcUri,
            File dstFile,
            long startUs,
            long endUs,
            int rotationDeg,
            int trackMode
    ) {
        MediaExtractor extractor = new MediaExtractor();
        MediaMuxer muxer = null;
        boolean started = false;
        try {
            extractor.setDataSource(ctx, srcUri, null);
            int trackCount = extractor.getTrackCount();
            if (trackCount <= 0) return false;

            muxer = new MediaMuxer(dstFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if (trackMode != TRACKS_AUDIO_ONLY && (rotationDeg == 90 || rotationDeg == 180 || rotationDeg == 270)) {
                muxer.setOrientationHint(rotationDeg);
            }

            Map<Integer, Integer> trackIndexMap = new HashMap<>();
            for (int i = 0; i < trackCount; i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                String mime = format.getString(MediaFormat.KEY_MIME);
                if (shouldIncludeTrackMime(mime, trackMode)) {
                    extractor.selectTrack(i);
                    int dstIdx = muxer.addTrack(format);
                    trackIndexMap.put(i, dstIdx);
                }
            }
            if (trackIndexMap.isEmpty()) return false;

            muxer.start();
            started = true;
            if (startUs > 0L) {
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
            }

            ByteBuffer buf = ByteBuffer.allocate(MUXER_BUFFER_BYTES);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            long basePtsUs = -1L;

            while (true) {
                info.offset = 0;
                info.size = extractor.readSampleData(buf, 0);
                if (info.size < 0) break;
                long sampleTimeUs = extractor.getSampleTime();
                if (endUs > 0L && sampleTimeUs > endUs) {
                    break;
                }
                int srcTrack = extractor.getSampleTrackIndex();
                Integer dstTrack = trackIndexMap.get(srcTrack);
                if (dstTrack != null) {
                    if (basePtsUs < 0L) basePtsUs = sampleTimeUs;
                    info.presentationTimeUs = Math.max(0L, sampleTimeUs - basePtsUs);
                    int flags = 0;
                    if ((extractor.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                        flags |= MediaCodec.BUFFER_FLAG_KEY_FRAME;
                    }
                    info.flags = flags;
                    muxer.writeSampleData(dstTrack, buf, info);
                }
                if (!extractor.advance()) break;
            }
            return true;
        } catch (Throwable e) {
            PhotosLogger.warn("Lossless MP4 remux failed", e);
            return false;
        } finally {
            if (muxer != null) {
                try {
                    if (started) muxer.stop();
                } catch (Throwable ignored) {
                }
                try {
                    muxer.release();
                } catch (Throwable ignored) {
                }
            }
            try {
                extractor.release();
            } catch (Throwable ignored) {
            }
        }
    }

    private static Bitmap decodeAnyImage(Context ctx, Uri uri) {
        if (Build.VERSION.SDK_INT >= 28) {
            Bitmap b = Api28ImageDecoder.decode(ctx.getContentResolver(), uri);
            if (b != null) return b;
        }
        try (InputStream in = ctx.getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            return BitmapFactory.decodeStream(in);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class Api28ImageDecoder {
        static Bitmap decode(ContentResolver cr, Uri uri) {
            try {
                ImageDecoder.Source src = ImageDecoder.createSource(cr, uri);
                return ImageDecoder.decodeBitmap(src, (decoder, info, source) -> {
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                });
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static byte[] readFileBytesBounded(File f, int maxBytes) {
        if (f == null || !f.isFile() || f.length() > maxBytes) return null;
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream bos = new ByteArrayOutputStream((int) f.length())) {
            byte[] buf = new byte[32768];
            int n;
            while ((n = fis.read(buf)) != -1) bos.write(buf, 0, n);
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int parseIntSafe(String raw) {
        if (raw == null) return 0;
        try {
            return Integer.parseInt(raw.trim());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static long parseLongSafe(String raw) {
        if (raw == null) return 0L;
        try {
            return Long.parseLong(raw.trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }
}
