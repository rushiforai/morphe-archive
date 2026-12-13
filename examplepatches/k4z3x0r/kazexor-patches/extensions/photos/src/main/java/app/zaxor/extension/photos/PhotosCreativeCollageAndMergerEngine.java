/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosCreativeCollageAndMergerEngine.java
// Java / Android API 26+ / Lossless Multi-Clip 4K MP4 Merger, Before/After & Geo Film-Strip Studio, and 8-Preset Film Color-Grade Lab

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMetadataRetriever;
import android.media.MediaMuxer;
import android.net.Uri;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 100% pure-Java, zero-FFmpeg offline creative &amp; video engineering suite:
 * <ul>
 *   <li><b>#5 Lossless Multi-Clip 4K MP4 Video Merger:</b> Concatenates 2–10 same-codec MP4/MOV
 *       clips directly via {@link MediaExtractor} + {@link MediaMuxer} with strictly monotonic
 *       microsecond PTS accumulation (zero re-encoding, 100% 4K/60fps HDR quality) and preserves
 *       the first clip's capture GPS &amp; capture date via {@link PhotosUniversalMetadataEngine}.</li>
 *   <li><b>#6 Before/After Split &amp; Geo Polaroid Film-Strip Studio:</b> Renders crisp side-by-side
 *       {@code BEFORE | AFTER} comparison cards or 2–4 frame Polaroid/Cinema film strips automatically
 *       captioned with real capture address, capture date &amp; camera hardware (and keeps GPS).</li>
 *   <li><b>#9 Offline 8-Preset Film Color-Grade Lab:</b> Pure {@link ColorMatrix} film looks
 *       (Kodak Portra, Fuji Classic Chrome, Leica High-Contrast B&amp;W, Cyberpunk Neon, Golden Hour,
 *       Crisp Clarity, Vivid Nature, Vintage Matte) that preserve original Capture GPS &amp; Date.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosCreativeCollageAndMergerEngine {

    public static final int REQ_PICK_MERGE_VIDEOS = 7438;
    public static final int REQ_PICK_COLLAGE_PHOTOS = 7439;
    public static final int REQ_PICK_COLOR_GRADE_PHOTO = 7440;

    public static final int COLLAGE_BEFORE_AFTER = 0;
    public static final int COLLAGE_GEO_FILM_DARK = 1;
    public static final int COLLAGE_GEO_FILM_WARM = 2;

    public static final int PRESET_KODAK_PORTRA = 0;
    public static final int PRESET_FUJI_CHROME = 1;
    public static final int PRESET_LEICA_BW = 2;
    public static final int PRESET_CYBERPUNK_NEON = 3;
    public static final int PRESET_GOLDEN_HOUR = 4;
    public static final int PRESET_CRISP_CLARITY = 5;
    public static final int PRESET_VIVID_NATURE = 6;
    public static final int PRESET_VINTAGE_MATTE = 7;

    private static final int MUX_BUF_BYTES = 1024 * 1024; // 1 MiB sample buffer for 4K keyframes

    private PhotosCreativeCollageAndMergerEngine() {
    }

    // -------------------------------------------------------------------------
    // 1. Pure Deterministic Color-Grade Matrices & Monotonic PTS Math
    // -------------------------------------------------------------------------

    /**
     * Returns the 20-element 4×5 RGBA {@link ColorMatrix} coefficient array for one of 8 curated
     * offline film presets.
     */
    public static float[] getFilmPresetMatrixCoefficients(int preset) {
        switch (preset) {
            case PRESET_KODAK_PORTRA:
                return new float[]{
                        1.08f, 0.03f, 0.00f, 0f, 8f,
                        0.01f, 1.03f, 0.01f, 0f, 4f,
                        0.00f, 0.02f, 0.93f, 0f, 2f,
                        0f, 0f, 0f, 1f, 0f
                };
            case PRESET_FUJI_CHROME:
                return new float[]{
                        1.05f, 0.00f, 0.02f, 0f, -4f,
                        0.00f, 1.02f, 0.03f, 0f, -2f,
                        0.02f, 0.05f, 1.08f, 0f, -6f,
                        0f, 0f, 0f, 1f, 0f
                };
            case PRESET_LEICA_BW:
                return new float[]{
                        0.36f, 0.72f, 0.14f, 0f, -28f,
                        0.36f, 0.72f, 0.14f, 0f, -28f,
                        0.36f, 0.72f, 0.14f, 0f, -28f,
                        0f, 0f, 0f, 1f, 0f
                };
            case PRESET_CYBERPUNK_NEON:
                return new float[]{
                        1.18f, 0.00f, 0.14f, 0f, -6f,
                        0.00f, 0.96f, 0.08f, 0f, 0f,
                        0.12f, 0.08f, 1.24f, 0f, 10f,
                        0f, 0f, 0f, 1f, 0f
                };
            case PRESET_GOLDEN_HOUR:
                return new float[]{
                        1.16f, 0.06f, 0.00f, 0f, 12f,
                        0.02f, 1.04f, 0.00f, 0f, 4f,
                        0.00f, 0.00f, 0.84f, 0f, -8f,
                        0f, 0f, 0f, 1f, 0f
                };
            case PRESET_CRISP_CLARITY:
                return new float[]{
                        1.14f, 0.00f, 0.00f, 0f, -14f,
                        0.00f, 1.14f, 0.00f, 0f, -14f,
                        0.00f, 0.00f, 1.14f, 0f, -14f,
                        0f, 0f, 0f, 1f, 0f
                };
            case PRESET_VIVID_NATURE:
                return new float[]{
                        1.15f, -0.05f, -0.05f, 0f, 0f,
                        -0.04f, 1.18f, -0.04f, 0f, 2f,
                        -0.05f, -0.05f, 1.16f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                };
            case PRESET_VINTAGE_MATTE:
            default:
                return new float[]{
                        0.96f, 0.05f, 0.03f, 0f, 18f,
                        0.02f, 0.94f, 0.04f, 0f, 16f,
                        0.03f, 0.05f, 0.88f, 0f, 22f,
                        0f, 0f, 0f, 1f, 0f
                };
        }
    }

    public static String getFilmPresetName(int preset, boolean vi) {
        switch (preset) {
            case PRESET_KODAK_PORTRA: return vi ? "Kodak Portra Ấm (Chân dung)" : "Kodak Portra Warm";
            case PRESET_FUJI_CHROME: return vi ? "Fuji Classic Chrome (Phim Nhật)" : "Fuji Classic Chrome";
            case PRESET_LEICA_BW: return vi ? "Leica Đen Trắng Tương Phản Cao" : "Leica High-Contrast B&W";
            case PRESET_CYBERPUNK_NEON: return vi ? "Cyberpunk Đêm Neon" : "Cyberpunk Neon Night";
            case PRESET_GOLDEN_HOUR: return vi ? "Hoàng Hôn Vàng Nắng" : "Golden Hour Sunset";
            case PRESET_CRISP_CLARITY: return vi ? "HDR Sắc Nét Trong Trẻo" : "Crisp HDR Clarity";
            case PRESET_VIVID_NATURE: return vi ? "Rực Rỡ Thiên Nhiên" : "Vivid Nature Pop";
            default: return vi ? "Phim Cổ Điển Matte Nhẹ" : "Vintage Matte Fade";
        }
    }

    /** Computes strictly monotonic presentation timestamp when concatenating multi-clip video tracks. */
    public static long computeNextMonotonicPtsUs(long baseOffsetUs, long rawSamplePtsUs, long lastEmittedPtsUs) {
        long candidate = Math.max(0L, baseOffsetUs + Math.max(0L, rawSamplePtsUs));
        if (lastEmittedPtsUs >= 0L && candidate <= lastEmittedPtsUs) {
            return lastEmittedPtsUs + 1000L; // +1ms guard against non-monotonic muxer rejection
        }
        return candidate;
    }

    // -------------------------------------------------------------------------
    // 2. Interactive Studio Menu
    // -------------------------------------------------------------------------

    public static void openCreativeStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] items = {
                PhotosI18n.t("1. Lossless Multi-Clip 4K MP4 Merger (Zero Re-Encode · Keeps GPS)",
                        "1. Nối Nhanh Nhiều Video 4K Không Nén Lại (Giữ 100% chất lượng & GPS)"),
                PhotosI18n.t("2. Before / After Split Comparison Card (Pick 2 Photos)",
                        "2. Ghép Ảnh Trước / Sau (BEFORE | AFTER — Chọn 2 ảnh)"),
                PhotosI18n.t("3. Geo Polaroid Film-Strip • AMOLED Dark (2–4 Photos + Real Address)",
                        "3. Dải Phim Polaroid Kèm Địa Chỉ Chụp Thật • Đen AMOLED (2–4 ảnh)"),
                PhotosI18n.t("4. Geo Polaroid Film-Strip • Warm Film Paper (2–4 Photos + Real Address)",
                        "4. Dải Phim Polaroid Kèm Địa Chỉ Chụp Thật • Giấy Phim Ấm (2–4 ảnh)"),
                PhotosI18n.t("5. Offline 8-Preset Film Color-Grade Lab (Kodak / Fuji / Leica · Keeps GPS)",
                        "5. Phòng Chỉnh Màu Phim Ngoại Tuyến (8 Preset Kodak/Fuji/Leica · Giữ GPS)")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("4K Video Merger, Collage & Film Lab", "Nối Video 4K, Ghép Phim & Màu Phim"),
                PhotosI18n.t("100% offline • zero watermarks • preserves real capture GPS & date",
                        "Xử lý ngoại tuyến 100% • không logo rác • giữ nguyên GPS & ngày chụp"),
                items, which -> {
                    if (!(activity instanceof PhotosSettingsActivity)) return;
                    PhotosSettingsActivity host = (PhotosSettingsActivity) activity;
                    if (which == 0) {
                        host.launchSafPickMergeVideos();
                    } else if (which == 1) {
                        host.launchSafPickCollagePhotos(COLLAGE_BEFORE_AFTER);
                    } else if (which == 2) {
                        host.launchSafPickCollagePhotos(COLLAGE_GEO_FILM_DARK);
                    } else if (which == 3) {
                        host.launchSafPickCollagePhotos(COLLAGE_GEO_FILM_WARM);
                    } else if (which == 4) {
                        host.launchSafPickColorGradePhoto();
                    }
                });
    }

    // -------------------------------------------------------------------------
    // 3. #5 Lossless Multi-Clip 4K MP4 Merger (MediaExtractor + MediaMuxer)
    // -------------------------------------------------------------------------

    public static void mergePickedVideosAsync(Activity activity, List<Uri> uris) {
        if (activity == null || uris == null || uris.size() < 2) {
            if (activity != null) {
                Toast.makeText(activity,
                        PhotosI18n.t("Long-press to select 2–10 MP4 clips to merge losslessly",
                                "Hãy nhấn giữ chọn từ 2–10 đoạn video MP4 để nối không suy hao"),
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        final List<Uri> clips = new ArrayList<>(uris.subList(0, Math.min(uris.size(), 10)));
        Toast.makeText(activity,
                PhotosI18n.t("Merging " + clips.size() + " clips losslessly (zero re-encode)…",
                        "Đang nối " + clips.size() + " đoạn video không nén lại…"),
                Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            File tmpMerged = new File(appCtx.getCacheDir(), "photos_x0r_merge_" + System.currentTimeMillis() + ".mp4");
            File tmpGeo = null;
            try {
                boolean ok = mergeMp4ClipsLossless(appCtx, clips, tmpMerged);
                if (!ok || !tmpMerged.isFile() || tmpMerged.length() <= 0L) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            PhotosI18n.t("Merge failed (ensure clips share same codec/camera)",
                                    "Nối video thất bại (các clip nên quay cùng máy / cùng codec H.264 hoặc HEVC)"),
                            Toast.LENGTH_LONG).show());
                    return;
                }
                File finalFile = tmpMerged;
                long dateTakenMs = 0L;
                if (PhotosSettings.isGeoPreserveOnExportEnabled()) {
                    PhotosUniversalMetadataEngine.CaptureGeoMetadata geo =
                            PhotosGeoCaptureGuardian.extractOrResolveVideoCaptureMeta(appCtx, clips.get(0));
                    if (geo != null && geo.hasValidGps()) {
                        tmpGeo = new File(appCtx.getCacheDir(), "photos_x0r_merge_geo_" + System.currentTimeMillis() + ".mp4");
                        if (PhotosUniversalMetadataEngine.injectMp4MetadataFileLossless(tmpMerged, tmpGeo, geo)) {
                            finalFile = tmpGeo;
                            dateTakenMs = geo.captureEpochMs;
                        }
                    }
                }
                String outName = "PhotosX0R_Merged_" + clips.size() + "clips_" + System.currentTimeMillis() + ".mp4";
                Uri saved = PhotosMotionPhotoEngine.saveFileToPublicMediaStore(
                        appCtx, finalFile, "video/mp4", outName, true, dateTakenMs);
                final long outSize = finalFile.length();
                PhotosHooks.recordHit("lossless_mp4_merged");
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Merged " + clips.size() + " clips losslessly ("
                                        + PhotosStorageHygieneEngine.formatBytes(outSize) + "): " + outName,
                                        "Đã nối " + clips.size() + " video 100% chất lượng gốc ("
                                                + PhotosStorageHygieneEngine.formatBytes(outSize) + "): " + outName)
                                : PhotosI18n.t("Merged video save failed", "Lưu video nối thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("Multi-clip MP4 merge failed", e);
            } finally {
                deleteQuiet(tmpMerged);
                deleteQuiet(tmpGeo);
            }
        }, "PhotosX0R-Mp4Merge").start();
    }

    /** Zero-re-encode hardware track concatenator with strictly monotonic PTS across clips. */
    public static boolean mergeMp4ClipsLossless(Context ctx, List<Uri> clips, File dstFile) {
        if (ctx == null || clips == null || clips.size() < 2 || dstFile == null) return false;
        MediaMuxer muxer = null;
        boolean started = false;
        try {
            // Probe first clip to set up output tracks & rotation
            int rotationDeg = 0;
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            try {
                mmr.setDataSource(ctx, clips.get(0));
                String rot = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);
                if (rot != null) rotationDeg = Integer.parseInt(rot.trim());
            } catch (Throwable ignored) {
            } finally {
                try {
                    mmr.release();
                } catch (Throwable ignored) {
                }
            }

            MediaExtractor probe = new MediaExtractor();
            int outVideoTrack = -1;
            int outAudioTrack = -1;
            String videoMime = null;
            String audioMime = null;
            try {
                probe.setDataSource(ctx, clips.get(0), null);
                muxer = new MediaMuxer(dstFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
                if (rotationDeg == 90 || rotationDeg == 180 || rotationDeg == 270) {
                    muxer.setOrientationHint(rotationDeg);
                }
                for (int i = 0; i < probe.getTrackCount(); i++) {
                    MediaFormat fmt = probe.getTrackFormat(i);
                    String mime = fmt.getString(MediaFormat.KEY_MIME);
                    if (mime == null) continue;
                    if (mime.startsWith("video/") && outVideoTrack < 0) {
                        outVideoTrack = muxer.addTrack(fmt);
                        videoMime = mime;
                    } else if (mime.startsWith("audio/") && outAudioTrack < 0) {
                        outAudioTrack = muxer.addTrack(fmt);
                        audioMime = mime;
                    }
                }
            } finally {
                probe.release();
            }

            if (outVideoTrack < 0) return false;
            muxer.start();
            started = true;

            ByteBuffer buf = ByteBuffer.allocate(MUX_BUF_BYTES);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            long videoOffsetUs = 0L;
            long audioOffsetUs = 0L;
            long lastVideoPts = -1L;
            long lastAudioPts = -1L;
            int totalSamples = 0;

            for (Uri clipUri : clips) {
                MediaExtractor ex = new MediaExtractor();
                try {
                    ex.setDataSource(ctx, clipUri, null);
                    int srcV = -1;
                    int srcA = -1;
                    for (int i = 0; i < ex.getTrackCount(); i++) {
                        MediaFormat f = ex.getTrackFormat(i);
                        String m = f.getString(MediaFormat.KEY_MIME);
                        if (m == null) continue;
                        if (srcV < 0 && m.equals(videoMime)) {
                            srcV = i;
                            ex.selectTrack(i);
                        } else if (srcA < 0 && audioMime != null && m.equals(audioMime)) {
                            srcA = i;
                            ex.selectTrack(i);
                        }
                    }
                    if (srcV < 0) continue;

                    long clipFirstV = -1L;
                    long clipFirstA = -1L;
                    while (true) {
                        int track = ex.getSampleTrackIndex();
                        if (track < 0) break;
                        int sz = ex.readSampleData(buf, 0);
                        if (sz < 0) break;
                        long rawPts = ex.getSampleTime();
                        info.offset = 0;
                        info.size = sz;
                        info.flags = ex.getSampleFlags();

                        if (track == srcV) {
                            if (clipFirstV < 0L) clipFirstV = Math.max(0L, rawPts);
                            long relPts = Math.max(0L, rawPts - clipFirstV);
                            long pts = computeNextMonotonicPtsUs(videoOffsetUs, relPts, lastVideoPts);
                            info.presentationTimeUs = pts;
                            muxer.writeSampleData(outVideoTrack, buf, info);
                            lastVideoPts = pts;
                            totalSamples++;
                        } else if (track == srcA && outAudioTrack >= 0) {
                            if (clipFirstA < 0L) clipFirstA = Math.max(0L, rawPts);
                            long relPts = Math.max(0L, rawPts - clipFirstA);
                            long pts = computeNextMonotonicPtsUs(audioOffsetUs, relPts, lastAudioPts);
                            info.presentationTimeUs = pts;
                            muxer.writeSampleData(outAudioTrack, buf, info);
                            lastAudioPts = pts;
                            totalSamples++;
                        }
                        ex.advance();
                    }
                    long syncFloor = Math.max(lastVideoPts, lastAudioPts) + 33_333L;
                    videoOffsetUs = syncFloor;
                    audioOffsetUs = syncFloor;
                } finally {
                    ex.release();
                }
            }
            return totalSamples > 0;
        } catch (Throwable e) {
            PhotosLogger.warn("Lossless MP4 concat failed", e);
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
        }
    }

    // -------------------------------------------------------------------------
    // 4. #6 Before/After Split & Geo Polaroid Film-Strip Studio
    // -------------------------------------------------------------------------

    public static void handlePickedCollagePhotosAsync(Activity activity, List<Uri> uris, int mode) {
        if (activity == null || uris == null || uris.size() < 2) {
            if (activity != null) {
                Toast.makeText(activity,
                        PhotosI18n.t("Long-press to pick at least 2 photos", "Hãy nhấn giữ chọn ít nhất 2 ảnh"),
                        Toast.LENGTH_LONG).show();
            }
            return;
        }
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Rendering high-res collage with capture metadata…",
                        "Đang dựng ảnh ghép sắc nét kèm thông tin chụp…"),
                Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            List<Bitmap> decoded = new ArrayList<>();
            Bitmap outBmp = null;
            try {
                int maxPhotos = (mode == COLLAGE_BEFORE_AFTER) ? 2 : Math.min(4, uris.size());
                for (int i = 0; i < maxPhotos; i++) {
                    Bitmap b = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uris.get(i), 1600);
                    if (b != null) decoded.add(b);
                }
                if (decoded.size() < 2) return;

                // Extract real capture location & camera metadata from first photo
                PhotosUniversalMetadataEngine.ExtractedMetadata srcEx =
                        PhotosGeoCaptureGuardian.inspectAnyUri(appCtx, uris.get(0));
                String locationCaption = "";
                PhotosUniversalMetadataEngine.CaptureGeoMetadata carryMeta = null;
                if (srcEx != null && srcEx.hasGps) {
                    PhotosGeoCaptureGuardian.ResolvedPlace place = PhotosGeoCaptureGuardian.reverseGeocodeOfflineSafe(
                            appCtx, srcEx.latitude, srcEx.longitude, false, 0.0, System.currentTimeMillis(), "collage");
                    locationCaption = !srcEx.placeLabel.isEmpty() ? srcEx.placeLabel
                            : (place != null ? place.summaryLine() : "");
                    String make = !srcEx.cameraMake.isEmpty() ? srcEx.cameraMake : PhotosGeoCaptureGuardian.getRealDeviceMake();
                    String model = !srcEx.cameraModel.isEmpty() ? srcEx.cameraModel : PhotosGeoCaptureGuardian.getRealDeviceModel();
                    long ts = PhotosGeoCaptureGuardian.parseVideoDateEpochMs(srcEx.captureDate);
                    if (ts <= 0L) ts = System.currentTimeMillis();
                    carryMeta = new PhotosUniversalMetadataEngine.CaptureGeoMetadata(
                            srcEx.latitude, srcEx.longitude, false, 0.0, ts,
                            PhotosUniversalMetadataEngine.currentLocalTzOffset(ts),
                            make, model, locationCaption,
                            place != null ? place.city : locationCaption,
                            place != null ? place.state : "",
                            place != null ? place.country : "",
                            place != null ? place.countryCode : "");
                }

                String dateLabel = new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
                String camLabel = (srcEx != null && !srcEx.cameraModel.isEmpty())
                        ? (srcEx.cameraMake + " " + srcEx.cameraModel).trim()
                        : (PhotosGeoCaptureGuardian.getRealDeviceMake() + " " + PhotosGeoCaptureGuardian.getRealDeviceModel());

                if (mode == COLLAGE_BEFORE_AFTER) {
                    outBmp = renderBeforeAfterCard(decoded.get(0), decoded.get(1), locationCaption);
                } else {
                    outBmp = renderGeoFilmStrip(decoded, mode == COLLAGE_GEO_FILM_DARK,
                            locationCaption, dateLabel + "  •  " + camLabel);
                }
                if (outBmp == null) return;

                ByteArrayOutputStream bos = new ByteArrayOutputStream(131072);
                outBmp.compress(Bitmap.CompressFormat.JPEG, 94, bos);
                byte[] jpg = bos.toByteArray();
                long dateTakenMs = 0L;
                if (carryMeta != null && carryMeta.hasValidGps() && PhotosSettings.isGeoPreserveOnExportEnabled()) {
                    byte[] stamped = PhotosUniversalMetadataEngine.injectJpegMetadataLossless(jpg, carryMeta);
                    if (stamped != null) {
                        jpg = stamped;
                        dateTakenMs = carryMeta.captureEpochMs;
                    }
                }
                String prefix = (mode == COLLAGE_BEFORE_AFTER) ? "PhotosX0R_BeforeAfter_" : "PhotosX0R_FilmStrip_";
                String name = prefix + System.currentTimeMillis() + ".jpg";
                Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, jpg, "image/jpeg", name, false, dateTakenMs);
                PhotosHooks.recordHit(mode == COLLAGE_BEFORE_AFTER ? "before_after_exported" : "geo_filmstrip_exported");
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved collage to Pictures/PhotosX0R: " + name,
                                        "Đã lưu ảnh ghép vào Pictures/PhotosX0R: " + name)
                                : PhotosI18n.t("Collage save failed", "Lưu ảnh ghép thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("Collage render failed", e);
            } finally {
                if (outBmp != null && !outBmp.isRecycled()) outBmp.recycle();
                for (Bitmap b : decoded) {
                    if (b != null && !b.isRecycled()) b.recycle();
                }
            }
        }, "PhotosX0R-Collage").start();
    }

    private static Bitmap renderBeforeAfterCard(Bitmap before, Bitmap after, String locationCaption) {
        int cellW = 720;
        int cellH = 960;
        int gap = 10;
        int footerH = locationCaption.isEmpty() ? 0 : 76;
        int canvasW = cellW * 2 + gap;
        int canvasH = cellH + footerH;

        Bitmap out = Bitmap.createBitmap(canvasW, canvasH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(0xFF0B0F17);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        drawCenterCrop(c, before, new Rect(0, 0, cellW, cellH), p);
        drawCenterCrop(c, after, new Rect(cellW + gap, 0, canvasW, cellH), p);

        // Crisp BEFORE / AFTER pill badges
        Paint pillBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        pillBg.setColor(0xCC0F172A);
        Paint pillTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
        pillTxt.setColor(0xFFF8FAFC);
        pillTxt.setTypeface(Typeface.DEFAULT_BOLD);
        pillTxt.setTextSize(28f);

        c.drawRoundRect(new RectF(24, 24, 196, 78), 16f, 16f, pillBg);
        c.drawText("BEFORE", 46, 61, pillTxt);

        pillBg.setColor(0xCC0284C7);
        c.drawRoundRect(new RectF(cellW + gap + 24, 24, cellW + gap + 186, 78), 16f, 16f, pillBg);
        c.drawText("AFTER", cellW + gap + 50, 61, pillTxt);

        if (footerH > 0) {
            Paint footP = new Paint(Paint.ANTI_ALIAS_FLAG);
            footP.setColor(0xFFCBD5E1);
            footP.setTextSize(24f);
            c.drawText("📍 " + locationCaption, 28, cellH + 48, footP);
        }
        return out;
    }

    private static Bitmap renderGeoFilmStrip(List<Bitmap> photos, boolean darkTheme,
            String locationCaption, String subCaption) {
        int frameW = 960;
        int frameH = 620;
        int sidePad = 64;
        int gap = 28;
        int topPad = 48;
        int footerH = 136;
        int canvasW = frameW + sidePad * 2;
        int canvasH = topPad + photos.size() * frameH + (photos.size() - 1) * gap + footerH;

        Bitmap out = Bitmap.createBitmap(canvasW, canvasH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(darkTheme ? 0xFF090B10 : 0xFFF5F1E8);

        // Subtle cinema sprocket holes along left/right film margins
        Paint sprocket = new Paint(Paint.ANTI_ALIAS_FLAG);
        sprocket.setColor(darkTheme ? 0xFF1E293B : 0xFFD6CEC0);
        for (int y = 36; y < canvasH - footerH; y += 64) {
            c.drawRoundRect(new RectF(16, y, 42, y + 32), 6f, 6f, sprocket);
            c.drawRoundRect(new RectF(canvasW - 42, y, canvasW - 16, y + 32), 6f, 6f, sprocket);
        }

        Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        int curY = topPad;
        for (Bitmap b : photos) {
            drawCenterCrop(c, b, new Rect(sidePad, curY, sidePad + frameW, curY + frameH), bmpPaint);
            curY += frameH + gap;
        }

        Paint titleP = new Paint(Paint.ANTI_ALIAS_FLAG);
        titleP.setColor(darkTheme ? 0xFFF8FAFC : 0xFF1E293B);
        titleP.setTypeface(Typeface.DEFAULT_BOLD);
        titleP.setTextSize(30f);
        String line1 = !locationCaption.isEmpty() ? ("📍 " + locationCaption) : "Photos Aurora Film Strip";
        c.drawText(line1, sidePad, canvasH - 76, titleP);

        Paint subP = new Paint(Paint.ANTI_ALIAS_FLAG);
        subP.setColor(darkTheme ? 0xFF94A3B8 : 0xFF64748B);
        subP.setTypeface(Typeface.MONOSPACE);
        subP.setTextSize(22f);
        c.drawText(subCaption, sidePad, canvasH - 36, subP);
        return out;
    }

    private static void drawCenterCrop(Canvas canvas, Bitmap src, Rect dst, Paint paint) {
        float srcRatio = (float) src.getWidth() / Math.max(1, src.getHeight());
        float dstRatio = (float) dst.width() / Math.max(1, dst.height());
        Rect srcRect;
        if (srcRatio > dstRatio) {
            int cropW = Math.round(src.getHeight() * dstRatio);
            int x = (src.getWidth() - cropW) / 2;
            srcRect = new Rect(x, 0, x + cropW, src.getHeight());
        } else {
            int cropH = Math.round(src.getWidth() / dstRatio);
            int y = (src.getHeight() - cropH) / 2;
            srcRect = new Rect(0, y, src.getWidth(), y + cropH);
        }
        canvas.drawBitmap(src, srcRect, dst, paint);
    }

    // -------------------------------------------------------------------------
    // 5. #9 Offline 8-Preset Film Color-Grade Lab (Preserves GPS & Date)
    // -------------------------------------------------------------------------

    public static void openFilmColorGradePicker(Activity activity, Uri sourceUri) {
        if (activity == null || sourceUri == null) return;
        boolean vi = PhotosI18n.isVietnamese();
        String[] labels = new String[8];
        for (int i = 0; i < 8; i++) {
            labels[i] = (i + 1) + ". " + getFilmPresetName(i, vi);
        }
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Choose Film Color Preset", "Chọn Bộ Lọc Màu Phim"),
                PhotosI18n.t("Offline ColorMatrix grading • Preserves original Capture GPS & Date",
                        "Chỉnh màu ngoại tuyến không mạng • Giữ nguyên tọa độ GPS & ngày chụp"),
                labels, which -> applyFilmPresetAndSaveAsync(activity, sourceUri, which));
    }

    private static void applyFilmPresetAndSaveAsync(Activity activity, Uri sourceUri, int preset) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Applying film grade offline…", "Đang áp dụng màu phim ngoại tuyến…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap src = null;
            Bitmap graded = null;
            try {
                src = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, sourceUri, 3840);
                if (src == null) return;
                graded = Bitmap.createBitmap(src.getWidth(), src.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(graded);
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                p.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(getFilmPresetMatrixCoefficients(preset))));
                c.drawBitmap(src, 0f, 0f, p);

                ByteArrayOutputStream bos = new ByteArrayOutputStream(131072);
                graded.compress(Bitmap.CompressFormat.JPEG, 95, bos);
                byte[] outJpg = bos.toByteArray();

                long dateTakenMs = 0L;
                if (PhotosSettings.isGeoPreserveOnExportEnabled()) {
                    PhotosUniversalMetadataEngine.ExtractedMetadata ex =
                            PhotosGeoCaptureGuardian.inspectAnyUri(appCtx, sourceUri);
                    if (ex != null && ex.hasGps) {
                        long ts = PhotosGeoCaptureGuardian.parseVideoDateEpochMs(ex.captureDate);
                        if (ts <= 0L) ts = System.currentTimeMillis();
                        PhotosUniversalMetadataEngine.CaptureGeoMetadata geo =
                                PhotosUniversalMetadataEngine.CaptureGeoMetadata.simple(
                                        ex.latitude, ex.longitude, ts,
                                        !ex.cameraMake.isEmpty() ? ex.cameraMake : PhotosGeoCaptureGuardian.getRealDeviceMake(),
                                        !ex.cameraModel.isEmpty() ? ex.cameraModel : PhotosGeoCaptureGuardian.getRealDeviceModel(),
                                        ex.placeLabel);
                        byte[] stamped = PhotosUniversalMetadataEngine.injectJpegMetadataLossless(outJpg, geo);
                        if (stamped != null) {
                            outJpg = stamped;
                            dateTakenMs = ts;
                        }
                    }
                }
                String name = "PhotosX0R_FilmP" + (preset + 1) + "_" + System.currentTimeMillis() + ".jpg";
                Uri saved = PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, outJpg, "image/jpeg", name, false, dateTakenMs);
                PhotosHooks.recordHit("film_color_grade_exported");
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved film grade (" + getFilmPresetName(preset, false) + "): " + name,
                                        "Đã lưu ảnh màu phim (" + getFilmPresetName(preset, true) + "): " + name)
                                : PhotosI18n.t("Save failed", "Lưu thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("Film grade failed", e);
            } finally {
                if (graded != null && !graded.isRecycled()) graded.recycle();
                if (src != null && !src.isRecycled()) src.recycle();
            }
        }, "PhotosX0R-FilmGrade").start();
    }

    private static void deleteQuiet(File f) {
        if (f != null) {
            try {
                f.delete();
            } catch (Throwable ignored) {
            }
        }
    }
}
