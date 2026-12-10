/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVideoAudioMixer.java
// Java / Android API 26+ / Video Voice FX Pitch Resolver + Local AAC/M4A/MP3 BGM Track Muxer

package app.zaxor.extension.locket;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Locale;

/**
 * Provides live Voice FX pitch profiles hooked directly into Media3's {@code SonicAudioProcessor}
 * via {@link LocketVideoHelper} AND an offline pure-Android {@link MediaExtractor} + {@link MediaMuxer}
 * (+ MP3-&gt;AAC hardware {@link MediaCodec} transcode fallback) BGM audio replacer exporting MP4
 * files cleanly into {@code Movies/Locket}.
 */
@SuppressWarnings("unused")
public final class LocketVideoAudioMixer {

    public static final String VOICE_FX_OFF = "off";
    public static final String VOICE_FX_CHIPMUNK = "chipmunk";
    public static final String VOICE_FX_DEEP_BASS = "deep_bass";
    public static final String VOICE_FX_HELIUM = "helium";
    public static final String VOICE_FX_NIGHTCORE = "nightcore";

    public static final String[] VOICE_FX_MODES = {
            VOICE_FX_OFF,
            VOICE_FX_CHIPMUNK,
            VOICE_FX_DEEP_BASS,
            VOICE_FX_HELIUM,
            VOICE_FX_NIGHTCORE,
    };

    private LocketVideoAudioMixer() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_BGM_VOICE_FX)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VIDEO_BGM_VOICE_FX);
    }

    public static String normalizeVoiceFx(String raw) {
        if (raw == null) return VOICE_FX_OFF;
        String s = raw.trim().toLowerCase(Locale.US);
        for (String m : VOICE_FX_MODES) {
            if (m.equals(s)) return m;
        }
        return VOICE_FX_OFF;
    }

    public static boolean isVoiceFxActive() {
        if (!isFeatureActive()) return false;
        return !VOICE_FX_OFF.equals(
                normalizeVoiceFx(LocketPatchesSettings.getOptionString(LocketPatchOption.VIDEO_VOICE_FX_PRESET)));
    }

    /** Returns target pitch multiplier ({@code 1.0f} when neutral) for Media3 {@code SonicAudioProcessor}. */
    public static float resolveVoiceFxPitch(String rawMode) {
        switch (normalizeVoiceFx(rawMode)) {
            case VOICE_FX_CHIPMUNK:
                return 1.45f;
            case VOICE_FX_DEEP_BASS:
                return 0.70f;
            case VOICE_FX_HELIUM:
                return 1.72f;
            case VOICE_FX_NIGHTCORE:
                return 1.24f;
            case VOICE_FX_OFF:
            default:
                return 1.0f;
        }
    }

    public static float getActiveVoiceFxPitch() {
        if (!isFeatureActive()) return 1.0f;
        return resolveVoiceFxPitch(LocketPatchesSettings.getOptionString(LocketPatchOption.VIDEO_VOICE_FX_PRESET));
    }

    /**
     * Replaces a video clip's audio track with a local M4A/AAC/MP3 BGM file starting at {@code bgmOffsetSec}
     * and exports a ready-to-upload MP4 to {@code Movies/Locket}.
     */
    public static String muxVideoWithCustomBgm(
            Context context,
            Uri videoUri,
            Uri audioUri,
            int bgmOffsetSec
    ) throws IOException {
        if (context == null || videoUri == null || audioUri == null) {
            throw new IOException("Select both a video and an audio file");
        }
        int safeOffsetSec = Math.max(0, Math.min(600, bgmOffsetSec));
        long offsetUs = safeOffsetSec * 1_000_000L;

        MediaExtractor videoExt = new MediaExtractor();
        MediaExtractor audioExt = new MediaExtractor();
        MediaMuxer muxer = null;
        boolean muxerStarted = false;
        File tmpOut = new File(context.getCacheDir(), "zaxor_bgm_" + System.currentTimeMillis() + ".mp4");
        try {
            videoExt.setDataSource(context, videoUri, null);
            int vIdx = findTrackByPrefix(videoExt, "video/");
            if (vIdx < 0) {
                throw new IOException("Selected file has no video track");
            }
            videoExt.selectTrack(vIdx);
            MediaFormat vFmt = videoExt.getTrackFormat(vIdx);
            long videoDurationUs = vFmt.containsKey(MediaFormat.KEY_DURATION)
                    ? vFmt.getLong(MediaFormat.KEY_DURATION)
                    : 15_000_000L;
            if (videoDurationUs <= 0L) videoDurationUs = 15_000_000L;

            audioExt.setDataSource(context, audioUri, null);
            int aIdx = findTrackByPrefix(audioExt, "audio/");
            if (aIdx < 0) {
                throw new IOException("Selected audio file has no audio track");
            }
            audioExt.selectTrack(aIdx);
            MediaFormat aFmt = audioExt.getTrackFormat(aIdx);
            String audioMime = aFmt.getString(MediaFormat.KEY_MIME);
            boolean isDirectMuxAudio = MediaFormat.MIMETYPE_AUDIO_AAC.equalsIgnoreCase(audioMime);

            muxer = new MediaMuxer(tmpOut.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if (vFmt.containsKey(MediaFormat.KEY_ROTATION)) {
                muxer.setOrientationHint(vFmt.getInteger(MediaFormat.KEY_ROTATION));
            }
            int outVideoTrack = muxer.addTrack(vFmt);

            if (isDirectMuxAudio) {
                int outAudioTrack = muxer.addTrack(aFmt);
                muxer.start();
                muxerStarted = true;
                long actualVideoDurUs = copyVideoSamples(videoExt, vFmt, muxer, outVideoTrack);
                long targetAudioUs = actualVideoDurUs > 0L ? actualVideoDurUs : videoDurationUs;
                copyTrimmedAudioSamples(audioExt, muxer, outAudioTrack, offsetUs, Math.min(targetAudioUs, 60_000_000L));
            } else {
                // Transcode MP3 / OGG / WAV to AAC cleanly into muxer via MediaCodec
                muxerStarted = transcodeAndMuxAudioWithVideo(
                        videoExt, vFmt, audioExt, aFmt, muxer, outVideoTrack, offsetUs, Math.min(videoDurationUs, 60_000_000L));
            }

            if (!muxerStarted) {
                throw new IOException("Audio track produced no output at selected start offset");
            }
            muxer.stop();
            muxerStarted = false;
            muxer.release();
            muxer = null;

            return LocketReelEncoder.exportMp4ToMovies(context, tmpOut, "Locket_BGM_");
        } finally {
            try { videoExt.release(); } catch (Throwable ignored) {}
            try { audioExt.release(); } catch (Throwable ignored) {}
            if (muxer != null) {
                if (muxerStarted) {
                    try { muxer.stop(); } catch (Throwable ignored) {}
                }
                try { muxer.release(); } catch (Throwable ignored) {}
            }
            //noinspection ResultOfMethodCallIgnored
            tmpOut.delete();
        }
    }

    private static int findTrackByPrefix(MediaExtractor ext, String prefix) {
        int count = ext.getTrackCount();
        for (int i = 0; i < count; i++) {
            String mime = ext.getTrackFormat(i).getString(MediaFormat.KEY_MIME);
            if (mime != null && mime.startsWith(prefix)) {
                return i;
            }
        }
        return -1;
    }

    private static long copyVideoSamples(MediaExtractor ext, MediaFormat vFmt, MediaMuxer muxer, int outTrack) throws IOException {
        int maxInput = 2 * 1024 * 1024;
        if (vFmt != null && vFmt.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
            maxInput = Math.max(maxInput, vFmt.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE));
        }
        maxInput = Math.min(maxInput, 8 * 1024 * 1024);
        ByteBuffer buf = ByteBuffer.allocate(maxInput);
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long maxPts = 0L;
        long totalBytes = 0L;
        final long maxDurUs = 60_000_000L;
        final long maxOutBytes = 50L * 1024L * 1024L;
        while (true) {
            int size = ext.readSampleData(buf, 0);
            if (size < 0) break;
            long pts = Math.max(0L, ext.getSampleTime());
            if (pts > maxDurUs) break;
            totalBytes += size;
            if (totalBytes > maxOutBytes) {
                throw new IOException("Video exceeds 50 MB mux safety limit");
            }
            info.offset = 0;
            info.size = size;
            info.presentationTimeUs = pts;
            info.flags = mapExtractorFlags(ext.getSampleFlags());
            if (pts > maxPts) maxPts = pts;
            muxer.writeSampleData(outTrack, buf, info);
            ext.advance();
        }
        return maxPts;
    }

    private static void copyTrimmedAudioSamples(
            MediaExtractor ext,
            MediaMuxer muxer,
            int outTrack,
            long offsetUs,
            long maxDurationUs
    ) {
        if (offsetUs > 0L) {
            ext.seekTo(offsetUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC);
        }
        ByteBuffer buf = ByteBuffer.allocate(256 * 1024);
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long basePts = -1L;
        while (true) {
            int size = ext.readSampleData(buf, 0);
            if (size < 0) break;
            long samplePts = ext.getSampleTime();
            if (basePts < 0L) basePts = samplePts;
            long relPts = Math.max(0L, samplePts - basePts);
            if (relPts > maxDurationUs) break;
            info.offset = 0;
            info.size = size;
            info.presentationTimeUs = relPts;
            info.flags = mapExtractorFlags(ext.getSampleFlags());
            muxer.writeSampleData(outTrack, buf, info);
            ext.advance();
        }
    }

    private static MediaCodec startAacEncoder(int sampleRate, int channels) throws IOException {
        int safeRate = Math.max(8000, Math.min(48000, sampleRate > 0 ? sampleRate : 44100));
        int safeCh = Math.max(1, Math.min(2, channels > 0 ? channels : 2));
        MediaFormat encFmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, safeRate, safeCh);
        encFmt.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
        encFmt.setInteger(MediaFormat.KEY_BIT_RATE, 128_000);
        MediaCodec enc = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
        enc.configure(encFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
        enc.start();
        return enc;
    }

    private static boolean transcodeAndMuxAudioWithVideo(
            MediaExtractor videoExt,
            MediaFormat vFmt,
            MediaExtractor audioExt,
            MediaFormat aFmt,
            MediaMuxer muxer,
            int outVideoTrack,
            long offsetUs,
            long videoDurUs
    ) throws IOException {
        String inMime = aFmt.getString(MediaFormat.KEY_MIME);
        int fallbackRate = aFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)
                ? aFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
        int fallbackCh = aFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
                ? aFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;

        MediaCodec dec = null;
        MediaCodec enc = null;
        boolean started = false;
        int outAudioTrack = -1;
        try {
            dec = MediaCodec.createDecoderByType(inMime);
            dec.configure(aFmt, null, null, 0);
            dec.start();

            if (offsetUs > 0L) {
                audioExt.seekTo(offsetUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC);
            }
            MediaCodec.BufferInfo decInfo = new MediaCodec.BufferInfo();
            MediaCodec.BufferInfo encInfo = new MediaCodec.BufferInfo();
            long basePts = -1L;
            boolean inDone = false;
            boolean decDone = false;
            boolean encEosSent = false;
            boolean encDone = false;

            // Pending decoded PCM buffer retained across iterations so large decoded frames are
            // NEVER truncated and EOS is NEVER lost when enc.dequeueInputBuffer returns -1.
            byte[] pendingPcm = null;
            int pendingOff = 0;
            int pendingLen = 0;
            long pendingPts = 0L;
            boolean pendingEos = false;

            final long deadlineMs = System.currentTimeMillis() + 30_000L;
            while (!encDone) {
                if (System.currentTimeMillis() > deadlineMs) {
                    throw new IOException("Audio transcode timed out after 30s");
                }
                if (!inDone) {
                    int inIdx = dec.dequeueInputBuffer(5000L);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = dec.getInputBuffer(inIdx);
                        int n = inBuf != null ? audioExt.readSampleData(inBuf, 0) : -1;
                        long pts = audioExt.getSampleTime();
                        if (n >= 0 && basePts < 0L) basePts = pts;
                        long rel = basePts >= 0L ? Math.max(0L, pts - basePts) : 0L;
                        if (n < 0 || rel > videoDurUs) {
                            dec.queueInputBuffer(inIdx, 0, 0, rel, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inDone = true;
                        } else {
                            dec.queueInputBuffer(inIdx, 0, n, rel, 0);
                            audioExt.advance();
                        }
                    }
                }

                // Pull next decoded PCM chunk only when previous pending chunk has been fully fed to encoder.
                if (!decDone && pendingLen == 0 && !pendingEos) {
                    int decOut = dec.dequeueOutputBuffer(decInfo, 5000L);
                    if (decOut == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (enc == null) {
                            MediaFormat actualPcm = dec.getOutputFormat();
                            int r = actualPcm.containsKey(MediaFormat.KEY_SAMPLE_RATE)
                                    ? actualPcm.getInteger(MediaFormat.KEY_SAMPLE_RATE) : fallbackRate;
                            int c = actualPcm.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
                                    ? actualPcm.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : fallbackCh;
                            enc = startAacEncoder(r, c);
                        }
                    } else if (decOut >= 0) {
                        if (enc == null) {
                            enc = startAacEncoder(fallbackRate, fallbackCh);
                        }
                        ByteBuffer pcm = dec.getOutputBuffer(decOut);
                        if (pcm != null && decInfo.size > 0) {
                            if (pendingPcm == null || pendingPcm.length < decInfo.size) {
                                pendingPcm = new byte[decInfo.size];
                            }
                            pcm.position(decInfo.offset);
                            pcm.limit(decInfo.offset + decInfo.size);
                            pcm.get(pendingPcm, 0, decInfo.size);
                            pendingOff = 0;
                            pendingLen = decInfo.size;
                            pendingPts = Math.max(0L, decInfo.presentationTimeUs);
                        }
                        if ((decInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            pendingEos = true;
                            decDone = true;
                        }
                        dec.releaseOutputBuffer(decOut, false);
                    }
                }

                // Feed pending PCM slices and EOS into AAC encoder without losing bytes or EOS.
                if (enc != null && !encEosSent && (pendingLen > 0 || pendingEos)) {
                    int encIn = enc.dequeueInputBuffer(5000L);
                    if (encIn >= 0) {
                        ByteBuffer dst = enc.getInputBuffer(encIn);
                        if (pendingLen > 0 && dst != null) {
                            int chunk = Math.min(dst.remaining(), pendingLen);
                            dst.put(pendingPcm, pendingOff, chunk);
                            pendingOff += chunk;
                            pendingLen -= chunk;
                            boolean sendEosNow = (pendingLen == 0 && pendingEos);
                            enc.queueInputBuffer(encIn, 0, chunk, pendingPts,
                                    sendEosNow ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0);
                            if (sendEosNow) {
                                pendingEos = false;
                                encEosSent = true;
                            }
                        } else if (pendingEos) {
                            enc.queueInputBuffer(encIn, 0, 0, pendingPts, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            pendingEos = false;
                            encEosSent = true;
                        }
                    }
                } else if (decDone && enc == null) {
                    // Decoder produced zero audio samples (e.g. offset past EOF).
                    return false;
                }

                // Drain AAC encoder outputs continuously so input queues never stall.
                if (enc != null) {
                    for (int d = 0; d < 8; d++) {
                        int encOut = enc.dequeueOutputBuffer(encInfo, 2000L);
                        if (encOut == MediaCodec.INFO_TRY_AGAIN_LATER) {
                            break;
                        } else if (encOut == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED && !started) {
                            outAudioTrack = muxer.addTrack(enc.getOutputFormat());
                            muxer.start();
                            started = true;
                            copyVideoSamples(videoExt, vFmt, muxer, outVideoTrack);
                        } else if (encOut >= 0) {
                            ByteBuffer aac = enc.getOutputBuffer(encOut);
                            if (aac != null && started && outAudioTrack >= 0
                                    && (encInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && encInfo.size > 0) {
                                aac.position(encInfo.offset);
                                aac.limit(encInfo.offset + encInfo.size);
                                muxer.writeSampleData(outAudioTrack, aac, encInfo);
                            }
                            enc.releaseOutputBuffer(encOut, false);
                            if ((encInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                encDone = true;
                                break;
                            }
                        }
                    }
                }
            }
            return started;
        } finally {
            if (dec != null) { try { dec.stop(); } catch (Throwable ignored) {} try { dec.release(); } catch (Throwable ignored) {} }
            if (enc != null) { try { enc.stop(); } catch (Throwable ignored) {} try { enc.release(); } catch (Throwable ignored) {} }
        }
    }

    private static int mapExtractorFlags(int extractorFlags) {
        int out = 0;
        if ((extractorFlags & MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
            out |= MediaCodec.BUFFER_FLAG_KEY_FRAME;
        }
        return out;
    }
}
