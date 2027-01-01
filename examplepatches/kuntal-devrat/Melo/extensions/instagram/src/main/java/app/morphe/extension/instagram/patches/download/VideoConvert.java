/*
 * Copyright (C) 2026 Meloneko
 * Adapted from HushGram's VideoConvert (https://github.com/SysAdminDoc/HushGram), GPL-3.0.
 *
 * On-device hardware transcoder converting VP9/AV1 DASH video tracks to BT.709 SDR H.264 MP4
 * using only Android SDK MediaExtractor / MediaCodec / Surface / MediaMuxer (no FFmpeg).
 */
package app.morphe.extension.instagram.patches.download;

import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Build;
import android.os.Bundle;
import android.view.Surface;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntPredicate;

import app.morphe.extension.instagram.entity.DashVideoData;
import app.morphe.extension.shared.Logger;

final class VideoConvert {
    private static final String AVC = MediaFormat.MIMETYPE_VIDEO_AVC;
    private static final String VP9 = MediaFormat.MIMETYPE_VIDEO_VP9;
    private static final String AV1 = "video/av01";

    static final long MAX_LENGTH_US = 3L * 60L * 1_000_000L;
    static final int MIN_BITRATE = 2_000_000;
    static final int MAX_BITRATE = 12_000_000;
    private static final int DEFAULT_FRAME_RATE = 30;
    private static final int KEY_FRAME_EVERY_S = 1;
    private static final long WAIT_US = 10_000L;
    private static final long STALL_MS = 15_000L;

    private static final Map<String, String[]> CODEC_CACHE = new ConcurrentHashMap<>();
    private static final String[] NONE = new String[0];
    private static volatile boolean keepsHdr;

    private VideoConvert() {
    }

    static boolean toneMaps() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !keepsHdr;
    }

    static boolean needsConversion(String rawCodecs) {
        if (rawCodecs == null) return false;
        String lower = rawCodecs.toLowerCase(Locale.US);
        return lower.startsWith("vp09") || lower.startsWith("av01");
    }

    static boolean canConvert(DashVideoData track) {
        if (track == null || !needsConversion(track.getRawCodecs())) return false;
        if (track.isHdr() && !toneMaps()) return false;
        Integer w = track.getWidth();
        Integer h = track.getHeight();
        if (w == null || h == null || w <= 0 || h <= 0) return false;
        String mime = track.getRawCodecs().toLowerCase(Locale.US).startsWith("vp09") ? VP9 : AV1;
        return findCodecs(mime, w, h) != null;
    }

    static int bitrate(long sourceBps, int width, int height, int frameRate) {
        long wanted = sourceBps > 0 ? sourceBps * 2L : (long) width * height * frameRate / 10L;
        return (int) Math.max(MIN_BITRATE, Math.min(MAX_BITRATE, wanted));
    }

    static int bitrateMode(IntPredicate supports) {
        if (supports.test(MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_VBR)) {
            return MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_VBR;
        }
        if (supports.test(MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CBR)) {
            return MediaCodecInfo.EncoderCapabilities.BITRATE_MODE_CBR;
        }
        return -1;
    }

    static long achievedKbps(long bytes, long lastUs, long durationUs) {
        long us = durationUs > 0 ? durationUs : lastUs;
        return us <= 0 ? 0 : bytes * 8L * 1000L / us;
    }

    static MediaFormat encoderFormat(int width, int height, int bitrate, int mode, int frameRate) {
        MediaFormat format = MediaFormat.createVideoFormat(AVC, width, height);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
        format.setInteger(MediaFormat.KEY_BIT_RATE, bitrate);
        if (mode >= 0) format.setInteger(MediaFormat.KEY_BITRATE_MODE, mode);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, frameRate);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, KEY_FRAME_EVERY_S);
        format.setInteger(MediaFormat.KEY_COLOR_STANDARD, MediaFormat.COLOR_STANDARD_BT709);
        format.setInteger(MediaFormat.KEY_COLOR_RANGE, MediaFormat.COLOR_RANGE_LIMITED);
        format.setInteger(MediaFormat.KEY_COLOR_TRANSFER, MediaFormat.COLOR_TRANSFER_SDR_VIDEO);
        return format;
    }

    static String refusal(MediaFormat format, boolean hdr, boolean toneMaps) {
        if (format == null) return "the file holds no picture";
        Integer width = integer(format, MediaFormat.KEY_WIDTH);
        Integer height = integer(format, MediaFormat.KEY_HEIGHT);
        if (width == null || height == null || width <= 0 || height <= 0) return "the picture has no size";
        if (duration(format) > MAX_LENGTH_US) {
            return "video is longer than " + (MAX_LENGTH_US / 1_000_000L) + " s";
        }
        boolean named = isHdrFormat(format);
        if (named && !toneMaps) return "video is HDR and device cannot tone-map";
        if (hdr && !named) return "video is HDR without transfer metadata";
        return null;
    }

    static boolean convert(File in, File out, long sourceBps, boolean hdr) {
        try {
            transcode(in, out, sourceBps, hdr);
            return out.exists() && out.length() > 0;
        } catch (Throwable t) {
            Logger.printException(() -> "H.264 conversion failed", t);
            if (out.exists()) //noinspection ResultOfMethodCallIgnored
                out.delete();
            return false;
        }
    }

    private static void transcode(File in, File out, long sourceBps, boolean hdr) throws IOException {
        MediaExtractor extractor = null;
        MediaCodec decoder = null;
        MediaCodec encoder = null;
        Surface surface = null;
        MediaMuxer muxer = null;
        boolean decoding = false;
        boolean encoding = false;
        boolean muxing = false;
        Throwable failure = null;

        try {
            extractor = new MediaExtractor();
            extractor.setDataSource(in.getPath());
            MediaFormat source = selectTrack(extractor, "video/");
            String refused = refusal(source, hdr, toneMaps());
            if (refused != null) throw new IOException(refused);

            boolean toneMap = isHdrFormat(source);
            String type = source.getString(MediaFormat.KEY_MIME);
            int width = source.getInteger(MediaFormat.KEY_WIDTH);
            int height = source.getInteger(MediaFormat.KEY_HEIGHT);
            String[] names = type == null ? null : findCodecs(type, width, height);
            if (names == null) {
                throw new IOException("No decoder/encoder pair for " + type + " " + width + "x" + height);
            }

            long durationUs = duration(source);
            Integer rate = integer(source, MediaFormat.KEY_FRAME_RATE);
            int frameRate = rate == null || rate <= 0 ? DEFAULT_FRAME_RATE : rate;
            Integer rotation = integer(source, MediaFormat.KEY_ROTATION);
            source.setInteger(MediaFormat.KEY_ROTATION, 0);
            if (extractor.getSampleTime() < 0) throw new IOException("Video starts before zero");

            encoder = MediaCodec.createByCodecName(names[1]);
            MediaCodecInfo.CodecCapabilities avc = encoder.getCodecInfo().getCapabilitiesForType(AVC);
            int bitrate = avc.getVideoCapabilities().getBitrateRange()
                    .clamp(bitrate(sourceBps, width, height, frameRate));
            MediaCodecInfo.EncoderCapabilities encCaps = avc.getEncoderCapabilities();
            int mode = encCaps == null ? -1 : bitrateMode(encCaps::isBitrateModeSupported);
            try {
                encoder.configure(encoderFormat(width, height, bitrate, mode, frameRate),
                        null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            } catch (IllegalArgumentException | MediaCodec.CodecException e) {
                if (mode < 0) throw e;
                encoder.reset();
                mode = -1;
                encoder.configure(encoderFormat(width, height, bitrate, mode, frameRate),
                        null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            }
            surface = encoder.createInputSurface();
            encoder.start();
            encoding = true;
            Bundle rateNow = new Bundle();
            rateNow.putInt(MediaCodec.PARAMETER_KEY_VIDEO_BITRATE, bitrate);
            encoder.setParameters(rateNow);

            decoder = MediaCodec.createByCodecName(names[0]);
            if (toneMap && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                source.setInteger(MediaFormat.KEY_COLOR_TRANSFER_REQUEST, MediaFormat.COLOR_TRANSFER_SDR_VIDEO);
            }
            try {
                decoder.configure(source, surface, null, 0);
            } catch (IllegalArgumentException | MediaCodec.CodecException e) {
                if (toneMap) keepsHdr = true;
                throw e;
            }
            if (toneMap && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    && !Integer.valueOf(MediaFormat.COLOR_TRANSFER_SDR_VIDEO).equals(
                            integer(decoder.getInputFormat(), MediaFormat.KEY_COLOR_TRANSFER_REQUEST))) {
                keepsHdr = true;
                throw new IOException("Decoder refused SDR tone-mapping");
            }
            decoder.start();
            decoding = true;

            muxer = new MediaMuxer(out.getPath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if (rotation != null && rotation != 0) muxer.setOrientationHint(rotation);

            MediaCodec.BufferInfo decoded = new MediaCodec.BufferInfo();
            MediaCodec.BufferInfo encoded = new MediaCodec.BufferInfo();
            MediaCodec.BufferInfo frame = new MediaCodec.BufferInfo();
            boolean inputDone = false;
            boolean decoderDone = false;
            int track = -1;
            int written = 0;
            long bytes = 0L;
            long lastUs = 0L;
            long answered = System.currentTimeMillis();

            while (true) {
                if (!inputDone) {
                    int at = decoder.dequeueInputBuffer(WAIT_US);
                    if (at >= 0) {
                        ByteBuffer buffer = decoder.getInputBuffer(at);
                        if (buffer == null) throw new IOException("Null decoder input buffer");
                        int size = extractor.readSampleData(buffer, 0);
                        if (size < 0) {
                            decoder.queueInputBuffer(at, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputDone = true;
                        } else {
                            decoder.queueInputBuffer(at, 0, size, extractor.getSampleTime(), 0);
                            extractor.advance();
                        }
                        answered = System.currentTimeMillis();
                    }
                }

                if (!decoderDone) {
                    int at = decoder.dequeueOutputBuffer(decoded, WAIT_US);
                    if (at >= 0) {
                        decoder.releaseOutputBuffer(at, decoded.size > 0);
                        if ((decoded.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            encoder.signalEndOfInputStream();
                            decoderDone = true;
                        }
                        answered = System.currentTimeMillis();
                    }
                }

                int ready = encoder.dequeueOutputBuffer(encoded, WAIT_US);
                if (ready == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    if (muxing) throw new IOException("Encoder format changed mid-stream");
                    track = muxer.addTrack(encoder.getOutputFormat());
                    muxer.start();
                    muxing = true;
                    answered = System.currentTimeMillis();
                } else if (ready >= 0) {
                    ByteBuffer data = encoder.getOutputBuffer(ready);
                    boolean setup = (encoded.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0;
                    if (!setup && encoded.size > 0 && data != null) {
                        if (!muxing) throw new IOException("Encoder emitted frame before format");
                        long time = encoded.presentationTimeUs;
                        if (time > MAX_LENGTH_US) {
                            throw new IOException("Video exceeded " + (MAX_LENGTH_US / 1_000_000L) + " s");
                        }
                        data.position(encoded.offset);
                        data.limit(encoded.offset + encoded.size);
                        frame.set(encoded.offset, encoded.size, time, encoded.flags & MediaCodec.BUFFER_FLAG_KEY_FRAME);
                        muxer.writeSampleData(track, data, frame);
                        written++;
                        bytes += encoded.size;
                        lastUs = Math.max(lastUs, time);
                    }
                    encoder.releaseOutputBuffer(ready, false);
                    answered = System.currentTimeMillis();
                    if ((encoded.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break;
                }
                if (System.currentTimeMillis() - answered > STALL_MS) {
                    throw new IOException("Codec stalled for " + STALL_MS + " ms");
                }
            }
            if (written == 0) throw new IOException("Encoder wrote no frames");
            final int finalWritten = written;
            final long finalKbps = achievedKbps(bytes, lastUs, durationUs);
            Logger.printDebug(() -> "VideoConvert wrote " + finalWritten + " frames at " + finalKbps + " kbps");
        } catch (Throwable t) {
            failure = t;
            throw t;
        } finally {
            Throwable closing = failure;
            if (decoder != null) {
                if (decoding) closing = attempt(closing, decoder::stop);
                closing = attempt(closing, decoder::release);
            }
            if (encoder != null) {
                if (encoding) closing = attempt(closing, encoder::stop);
                closing = attempt(closing, encoder::release);
            }
            if (surface != null) closing = attempt(closing, surface::release);
            if (muxer != null) {
                if (muxing) closing = attempt(closing, muxer::stop);
                closing = attempt(closing, muxer::release);
            }
            if (extractor != null) closing = attempt(closing, extractor::release);
            if (failure == null && closing != null) {
                throw new IOException("Failed to finish converted file", closing);
            }
        }
    }

    static MediaFormat selectTrack(MediaExtractor extractor, String mimePrefix) throws IOException {
        for (int i = 0; i < extractor.getTrackCount(); i++) {
            MediaFormat format = extractor.getTrackFormat(i);
            String mime = format.getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith(mimePrefix)) {
                extractor.selectTrack(i);
                return format;
            }
        }
        return null;
    }

    private static String[] findCodecs(String type, int width, int height) {
        String[] cached = CODEC_CACHE.computeIfAbsent(type + " " + width + "x" + height, key -> {
            String decoder = null;
            String encoder = null;
            try {
                for (MediaCodecInfo codec : new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos()) {
                    String wanted = codec.isEncoder() ? AVC : type;
                    if ((codec.isEncoder() ? encoder : decoder) != null) continue;
                    for (String supported : codec.getSupportedTypes()) {
                        if (!supported.equalsIgnoreCase(wanted)) continue;
                        MediaCodecInfo.VideoCapabilities caps =
                                codec.getCapabilitiesForType(supported).getVideoCapabilities();
                        if (caps == null || !caps.isSizeSupported(width, height)) continue;
                        if (codec.isEncoder()) encoder = codec.getName();
                        else decoder = codec.getName();
                    }
                }
            } catch (Throwable ignored) {
            }
            return decoder == null || encoder == null ? NONE : new String[]{decoder, encoder};
        });
        return cached.length == 0 ? null : cached;
    }

    private static boolean isHdrFormat(MediaFormat format) {
        Integer transfer = integer(format, MediaFormat.KEY_COLOR_TRANSFER);
        return transfer != null
                && (transfer == MediaFormat.COLOR_TRANSFER_ST2084 || transfer == MediaFormat.COLOR_TRANSFER_HLG);
    }

    private static long duration(MediaFormat format) {
        try {
            return format.containsKey(MediaFormat.KEY_DURATION) ? format.getLong(MediaFormat.KEY_DURATION) : -1L;
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    private static Integer integer(MediaFormat format, String key) {
        try {
            return format.containsKey(key) ? format.getInteger(key) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static Throwable attempt(Throwable prior, ThrowingAction action) {
        try {
            action.run();
            return prior;
        } catch (Throwable t) {
            return prior != null ? prior : t;
        }
    }

    interface ThrowingAction {
        void run() throws Exception;
    }
}
