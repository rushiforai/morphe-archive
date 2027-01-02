package dev.electroundead.gboardvoice.tts;

import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Converts one or more synthesized PCM 16-bit WAV files into a compact AAC {@code .m4a}
 * audio file using {@link MediaCodec} + {@link MediaMuxer}, and shares it via {@link TtsAudioProvider}.
 */
public final class TtsAudioExporter {
    private static final String TAG = "GboardTtsExport";
    private static final int MAX_CACHED_EXPORTS = 5;
    private static final int AAC_BITRATE = 96_000;

    private TtsAudioExporter() {}

    public static final class WavHeader {
        public final int sampleRate;
        public final int channels;
        public final int bitsPerSample;
        public final int dataOffset;
        public final int dataSize;

        public WavHeader(int sampleRate, int channels, int bitsPerSample, int dataOffset, int dataSize) {
            this.sampleRate = sampleRate;
            this.channels = channels;
            this.bitsPerSample = bitsPerSample;
            this.dataOffset = dataOffset;
            this.dataSize = dataSize;
        }
    }

    /** Parses RIFF/WAVE header chunks to locate sample rate, channels, bit depth, and PCM data. */
    public static WavHeader parseWavHeader(byte[] bytes) {
        if (bytes == null || bytes.length < 44) return null;
        if (bytes[0] != 'R' || bytes[1] != 'I' || bytes[2] != 'F' || bytes[3] != 'F') return null;
        if (bytes[8] != 'W' || bytes[9] != 'A' || bytes[10] != 'V' || bytes[11] != 'E') return null;

        ByteBuffer bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int pos = 12;
        int sampleRate = 0;
        int channels = 0;
        int bitsPerSample = 0;
        int dataOffset = -1;
        int dataSize = 0;

        while (pos + 8 <= bytes.length) {
            String chunkId = new String(bytes, pos, 4);
            int chunkSize = bb.getInt(pos + 4);
            if (chunkSize < 0) break;
            int chunkStart = pos + 8;
            if ("fmt ".equals(chunkId) && chunkStart + 16 <= bytes.length) {
                channels = bb.getShort(chunkStart + 2) & 0xFFFF;
                sampleRate = bb.getInt(chunkStart + 4);
                bitsPerSample = bb.getShort(chunkStart + 14) & 0xFFFF;
            } else if ("data".equals(chunkId)) {
                dataOffset = chunkStart;
                dataSize = Math.min(chunkSize, bytes.length - chunkStart);
                break;
            }
            pos = chunkStart + chunkSize + (chunkSize & 1);
        }
        if (sampleRate <= 0 || channels <= 0 || bitsPerSample != 16 || dataOffset < 0 || dataSize <= 0) {
            return null;
        }
        return new WavHeader(sampleRate, channels, bitsPerSample, dataOffset, dataSize);
    }

    /**
     * Encodes one or more 16-bit PCM WAV files (from {@code TextToSpeech.synthesizeToFile})
     * into a single {@code .m4a} AAC file. Returns {@code true} on success.
     */
    public static boolean encodeWavsToM4a(List<File> wavFiles, File outM4a) {
        if (wavFiles == null || wavFiles.isEmpty() || outM4a == null) return false;
        MediaCodec codec = null;
        MediaMuxer muxer = null;
        boolean muxerStarted = false;
        try {
            byte[] firstBytes = readAllBytes(wavFiles.get(0));
            WavHeader firstHeader = parseWavHeader(firstBytes);
            if (firstHeader == null) return false;

            int sampleRate = firstHeader.sampleRate;
            int channels = Math.max(1, Math.min(2, firstHeader.channels));
            int bytesPerSampleFrame = channels * 2;

            MediaFormat format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, channels);
            format.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
            format.setInteger(MediaFormat.KEY_BIT_RATE, AAC_BITRATE);
            format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384);

            codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            codec.start();

            if (outM4a.exists()) outM4a.delete();
            muxer = new MediaMuxer(outM4a.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int trackIndex = -1;

            MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
            long totalFramesFed = 0L;

            for (int fIdx = 0; fIdx < wavFiles.size(); fIdx++) {
                byte[] wavBytes = (fIdx == 0) ? firstBytes : readAllBytes(wavFiles.get(fIdx));
                WavHeader hdr = (fIdx == 0) ? firstHeader : parseWavHeader(wavBytes);
                if (hdr == null) continue;
                int offset = hdr.dataOffset;
                int end = Math.min(wavBytes.length, hdr.dataOffset + hdr.dataSize);

                while (offset < end) {
                    int inIdx = codec.dequeueInputBuffer(10_000L);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = codec.getInputBuffer(inIdx);
                        if (inBuf != null) {
                            inBuf.clear();
                            int chunk = Math.min(inBuf.remaining(), end - offset);
                            chunk -= (chunk % bytesPerSampleFrame);
                            if (chunk <= 0) break;
                            inBuf.put(wavBytes, offset, chunk);
                            long ptsUs = (totalFramesFed * 1_000_000L) / sampleRate;
                            codec.queueInputBuffer(inIdx, 0, chunk, ptsUs, 0);
                            offset += chunk;
                            totalFramesFed += (chunk / bytesPerSampleFrame);
                        }
                    }
                    int[] state = drainEncoder(codec, muxer, bufferInfo, trackIndex, muxerStarted);
                    trackIndex = state[0];
                    muxerStarted = state[1] == 1;
                }
            }

            int eosIn = codec.dequeueInputBuffer(10_000L);
            if (eosIn >= 0) {
                long ptsUs = (totalFramesFed * 1_000_000L) / sampleRate;
                codec.queueInputBuffer(eosIn, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
            }
            for (int tries = 0; tries < 200; tries++) {
                int[] state = drainEncoder(codec, muxer, bufferInfo, trackIndex, muxerStarted);
                trackIndex = state[0];
                muxerStarted = state[1] == 1;
                if (state[2] == 1) break;
            }

            return muxerStarted && outM4a.exists() && outM4a.length() > 128;
        } catch (Throwable t) {
            Log.e(TAG, "encodeWavsToM4a failed", t);
            return false;
        } finally {
            if (codec != null) {
                try { codec.stop(); } catch (Throwable ignored) {}
                try { codec.release(); } catch (Throwable ignored) {}
            }
            if (muxer != null) {
                if (muxerStarted) {
                    try { muxer.stop(); } catch (Throwable ignored) {}
                }
                try { muxer.release(); } catch (Throwable ignored) {}
            }
        }
    }

    private static int[] drainEncoder(MediaCodec codec, MediaMuxer muxer, MediaCodec.BufferInfo info,
                                      int trackIndex, boolean muxerStarted) {
        boolean sawEos = false;
        while (true) {
            int outIdx = codec.dequeueOutputBuffer(info, 5_000L);
            if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER) {
                break;
            } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (!muxerStarted) {
                    trackIndex = muxer.addTrack(codec.getOutputFormat());
                    muxer.start();
                    muxerStarted = true;
                }
            } else if (outIdx >= 0) {
                ByteBuffer outBuf = codec.getOutputBuffer(outIdx);
                if (outBuf != null && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0
                        && info.size > 0 && muxerStarted) {
                    outBuf.position(info.offset);
                    outBuf.limit(info.offset + info.size);
                    muxer.writeSampleData(trackIndex, outBuf, info);
                }
                codec.releaseOutputBuffer(outIdx, false);
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    sawEos = true;
                    break;
                }
            }
        }
        return new int[]{trackIndex, muxerStarted ? 1 : 0, sawEos ? 1 : 0};
    }

    private static byte[] readAllBytes(File file) throws IOException {
        byte[] buf = new byte[(int) file.length()];
        try (FileInputStream fis = new FileInputStream(file)) {
            int read = 0;
            while (read < buf.length) {
                int r = fis.read(buf, read, buf.length - read);
                if (r < 0) break;
                read += r;
            }
        }
        return buf;
    }

    /** Shares the exported audio file via {@link TtsAudioProvider} content URI. */
    public static boolean shareAudioFile(Context context, File audioFile) {
        if (context == null || audioFile == null || !audioFile.exists()) return false;
        try {
            Uri uri = TtsAudioProvider.uriForFile(context, audioFile);
            String mime = audioFile.getName().endsWith(".m4a") ? "audio/mp4" : "audio/wav";
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType(mime);
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.setClipData(ClipData.newRawUri(audioFile.getName(), uri));
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);

            Intent chooser = Intent.createChooser(send, "Отправить аудио озвучки");
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(chooser);
            pruneOldExports(context, audioFile);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to share TTS audio file", t);
            return false;
        }
    }

    public static void pruneOldExports(Context context, File keepFile) {
        try {
            File dir = TtsAudioProvider.getExportDir(context);
            File[] files = dir.listFiles();
            if (files == null || files.length <= MAX_CACHED_EXPORTS) return;
            Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
            for (int i = MAX_CACHED_EXPORTS; i < files.length; i++) {
                if (keepFile != null && files[i].equals(keepFile)) continue;
                files[i].delete();
            }
        } catch (Throwable ignored) {
        }
    }
}
