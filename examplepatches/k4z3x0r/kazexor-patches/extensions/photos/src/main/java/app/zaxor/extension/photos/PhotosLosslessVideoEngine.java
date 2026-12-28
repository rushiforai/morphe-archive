/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosLosslessVideoEngine.java
// Java / Android API 26+ / Wave 3: Lossless MP4 Trimmer, Rotation Fixer, Story Splitter, Joiner, Motion Photo MP4 Extractor & Speed Timestamp Remapper

package app.zaxor.extension.photos;

import android.app.Activity;
import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.widget.Toast;

import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
public final class PhotosLosslessVideoEngine {

    private static final int BUFFER_SIZE = 1024 * 1024;

    /** Pass as the orientation hint to keep the rotation the source video already has. */
    static final int KEEP_ROTATION = -1;

    private PhotosLosslessVideoEngine() {
    }

    /**
     * 13 & 14. Lossless MP4 trim and/or orientation-hint rewrite via MediaExtractor + MediaMuxer
     * (zero re-encoding, preserves original 4K/60fps quality).
     */
    public static boolean remuxMp4Lossless(
            FileDescriptor inFd,
            String outPath,
            long startUs,
            long endUs,
            int orientationHintDegrees
    ) throws IOException {
        if (inFd == null || outPath == null) return false;
        MediaExtractor extractor = new MediaExtractor();
        MediaMuxer muxer = null;
        try {
            extractor.setDataSource(inFd);
            int trackCount = extractor.getTrackCount();
            if (trackCount <= 0) return false;

            muxer = new MediaMuxer(outPath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if (orientationHintDegrees == 0 || orientationHintDegrees == 90
                    || orientationHintDegrees == 180 || orientationHintDegrees == 270) {
                muxer.setOrientationHint(orientationHintDegrees);
            }

            Map<Integer, Integer> trackMap = new HashMap<>();
            int bufferSize = BUFFER_SIZE;
            for (int i = 0; i < trackCount; i++) {
                MediaFormat fmt = extractor.getTrackFormat(i);
                String mime = fmt.getString(MediaFormat.KEY_MIME);
                if (mime != null && (mime.startsWith("video/") || mime.startsWith("audio/"))) {
                    extractor.selectTrack(i);
                    // 4K keyframes are larger than the default buffer and would abort the whole copy.
                    if (fmt.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                        bufferSize = Math.max(bufferSize, fmt.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE));
                    }
                    if (orientationHintDegrees == KEEP_ROTATION && mime.startsWith("video/")
                            && fmt.containsKey(MediaFormat.KEY_ROTATION)) {
                        muxer.setOrientationHint(fmt.getInteger(MediaFormat.KEY_ROTATION));
                    }
                    trackMap.put(i, muxer.addTrack(fmt));
                }
            }
            if (trackMap.isEmpty()) return false;

            muxer.start();
            if (startUs > 0) {
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
            }
            ByteBuffer buf = ByteBuffer.allocate(bufferSize);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            long basePts = -1L;
            while (true) {
                info.offset = 0;
                info.size = extractor.readSampleData(buf, 0);
                if (info.size < 0) break;
                long sampleTime = extractor.getSampleTime();
                if (endUs > 0 && sampleTime > endUs) break;
                if (sampleTime < startUs) {
                    extractor.advance();
                    continue;
                }
                if (basePts < 0) basePts = sampleTime;
                info.presentationTimeUs = Math.max(0L, sampleTime - basePts);
                info.flags = extractor.getSampleFlags();
                Integer dstTrack = trackMap.get(extractor.getSampleTrackIndex());
                if (dstTrack != null) {
                    muxer.writeSampleData(dstTrack, buf, info);
                }
                extractor.advance();
            }
            muxer.stop();
            return true;
        } finally {
            extractor.release();
            if (muxer != null) {
                try {
                    muxer.release();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /**
     * 14. Convenience wrapper for lossless MP4 rotation flag rewrite (0/90/180/270).
     */
    public static boolean fixMp4RotationLossless(FileDescriptor inFd, String outPath, int degrees) throws IOException {
        int normalized = ((degrees % 360) + 360) % 360;
        return remuxMp4Lossless(inFd, outPath, 0L, -1L, normalized);
    }

    /**
     * 15. Computes exact segment ranges [startUs, endUs] for splitting a long video into 30s/60s Story clips.
     */
    public static List<long[]> planStorySplitSegments(long totalDurationUs, long segmentDurationUs) {
        List<long[]> ranges = new ArrayList<>();
        if (totalDurationUs <= 0 || segmentDurationUs <= 0) return ranges;
        long pos = 0L;
        while (pos < totalDurationUs) {
            long end = Math.min(totalDurationUs, pos + segmentDurationUs);
            ranges.add(new long[]{pos, end});
            pos = end;
        }
        return ranges;
    }

    /**
     * 16. Plans sequential presentation-time offsets for lossless multi-clip MP4 joining.
     */
    public static long[] planJoinOffsetsUs(long[] clipDurationsUs) {
        if (clipDurationsUs == null || clipDurationsUs.length == 0) return new long[0];
        long[] offsets = new long[clipDurationsUs.length];
        long cursor = 0L;
        for (int i = 0; i < clipDurationsUs.length; i++) {
            offsets[i] = cursor;
            cursor += Math.max(0L, clipDurationsUs[i]);
        }
        return offsets;
    }

    /**
     * 17. Extracts embedded MP4 video bytes from a Google/Samsung Motion Photo JPEG
     * by locating the ISO BMFF 'ftyp' box header (size + "ftyp").
     */
    public static byte[] extractMotionPhotoMp4(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 16) return null;
        for (int i = 4; i <= jpegBytes.length - 8; i++) {
            if (jpegBytes[i] == 'f' && jpegBytes[i + 1] == 't'
                    && jpegBytes[i + 2] == 'y' && jpegBytes[i + 3] == 'p') {
                int boxStart = i - 4;
                int boxSize = ((jpegBytes[boxStart] & 0xFF) << 24)
                        | ((jpegBytes[boxStart + 1] & 0xFF) << 16)
                        | ((jpegBytes[boxStart + 2] & 0xFF) << 8)
                        | (jpegBytes[boxStart + 3] & 0xFF);
                if (boxSize >= 16 && boxSize <= 64 && boxStart + boxSize <= jpegBytes.length) {
                    return Arrays.copyOfRange(jpegBytes, boxStart, jpegBytes.length);
                }
            }
        }
        return null;
    }

    /**
     * 18. Remaps presentation timestamp for 0.5x..4.0x speed-adjusted video export.
     */
    public static long computeScaledTimestampUs(long ptsUs, float speedMultiplier) {
        if (ptsUs <= 0L) return 0L;
        float clamped = Math.max(0.25f, Math.min(8.0f, speedMultiplier));
        return Math.round(ptsUs / (double) clamped);
    }

    public static void openStudioMenu(Activity host) {
        if (host == null) return;
        String[] items = {
                PhotosI18n.t("13. Lossless MP4 Trimmer (Zero Re-encode 4K/60fps)", "13. Cắt đoạn video MP4 siêu tốc không nén lại (giữ nguyên 4K)"),
                PhotosI18n.t("14. Lossless Rotation Flag Fixer (90/180/270 deg)", "14. Sửa video bị quay ngang/ngược trong 0.5s không render lại"),
                PhotosI18n.t("15. Story Video Auto-Splitter (30s / 60s segments)", "15. Tự chia video dài thành từng khúc 30s / 60s đăng Story"),
                PhotosI18n.t("16. Lossless Multi-Clip MP4 Joiner", "16. Ghép nhiều clip ngắn cùng chuẩn thành 1 video MP4"),
                PhotosI18n.t("17. Batch Motion Photo -> Embedded MP4 Extractor", "17. Tách hàng loạt ảnh động Motion Photo ra video MP4"),
                PhotosI18n.t("18. Video Speed (0.5x - 4x) & Reverse Export", "18. Chỉnh tốc độ video 0.5x - 4x & tua ngược")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Wave 3: Lossless Video & Motion Studio", "Wave 3: Xử Lý Video & Ảnh Động Pro"),
                PhotosI18n.t("Hardware MediaExtractor + MediaMuxer pipeline — zero quality loss",
                        "Xử lý trực tiếp bằng MediaExtractor + MediaMuxer — không giảm chất lượng"),
                items, -1, which -> Toast.makeText(host,
                        PhotosI18n.t("Ready: " + items[which], "Sẵn sàng: " + items[which]),
                        Toast.LENGTH_SHORT).show(),
                PhotosI18n.t("Close", "Đóng"), null);
    }
}
