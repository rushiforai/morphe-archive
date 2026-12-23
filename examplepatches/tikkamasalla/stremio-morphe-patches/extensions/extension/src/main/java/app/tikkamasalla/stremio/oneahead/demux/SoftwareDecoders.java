package app.tikkamasalla.stremio.oneahead.demux;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Software decoders only (never a vendor decoder): Opus, FLAC and AAC prefer the app's in-process
 * FFmpeg when available and allowed by the per-codec crash guard (falling back to MediaCodec on
 * refusal, open failure, or after a prior crash or decode error); every other codec keeps MediaCodec
 * first, then FFmpeg.
 *
 * <p>The crash guard, per codec (SP-110). Until the codec's first frame has decoded (the "ok"
 * file), a "trying" file is on disk only WHILE one of FFmpeg's native calls for that codec is
 * running: open, decode, flush, drain, release. A process that dies inside such a call leaves the
 * file, and every later start keeps that codec off FFmpeg ("crashed-before"). A process that is
 * killed while a decoder only waits (bytes from the network, a decode slot) leaves nothing. The
 * file used to stay from the open to the first frame, seconds on a busy TV, so one force-stop in
 * that span switched Opus off for a whole install (round ZM: every Opus file through the platform
 * decoder at 7.6 times the decode time, and the one neighbour that carried the match dropped).
 *
 * <p>When the file cannot be written, an unproven codec does not go into FFmpeg: the open falls
 * back to the platform decoder, and a later decode, flush or drain fails with DECODER_FAILED and
 * takes the codec off FFmpeg for the process. The one exception is release, which always runs (an
 * open native decoder is not left unreleased). The first decoded frame removes the file only when
 * "ok" is really on disk.
 *
 * <p>Inside one process (SP-110b) a codec leaves FFmpeg only for FFmpeg's own failure: it refuses
 * the open, or a call fails with DECODER_FAILED or a runtime exception. An abort raised by whoever
 * consumes the sound (the read cost check, the byte budget, a cancel) travels through queue() as
 * well and says nothing about the decoder. Such an abort used to switch the codec to the platform
 * decoder for the rest of the process (AAC, in 7 of the 20 past TV episodes with a cost-check
 * abort).
 */
public final class SoftwareDecoders implements AudioDecoder.Factory {
    private static final String[] GUARDED_CODECS = {"opus", "flac", "aac", "vorbis"};
    private static volatile File defaultGuardDir;
    /** "trying" file path -> native calls of this process that are inside FFmpeg for it right now. */
    private static final Map<String, Integer> IN_NATIVE = new HashMap<>();

    private final AudioDecoder.Factory mediaCodec, ffmpeg;
    private final File guardDir;
    private final DemuxLog log;
    private final Set<String> disabled = new HashSet<>();
    /**
     * SP-121: further mime -> codec pairs that THIS instance guards and sends to FFmpeg first (the
     * listener's route for AC-3 / E-AC-3). Empty for the detector: its behaviour is unchanged.
     */
    private final Map<String, String> extraGuarded;

    /** Sets the directory used by the per-codec crash guard for factories built in this process. */
    public static void setGuardDir(File dir) {
        defaultGuardDir = dir;
    }

    public SoftwareDecoders(AudioDecoder.Factory softwareMediaCodec, AudioDecoder.Factory ffmpeg) {
        this(softwareMediaCodec, ffmpeg, defaultGuardDir,
                ffmpeg instanceof AppFfmpegDecoder.Factory ? ((AppFfmpegDecoder.Factory) ffmpeg).log() : null);
    }

    public SoftwareDecoders(AudioDecoder.Factory softwareMediaCodec, AudioDecoder.Factory ffmpeg,
                            File guardDir, DemuxLog log) {
        this(softwareMediaCodec, ffmpeg, guardDir, log, null);
    }

    /** SP-121: as above, plus extra mime -> codec pairs under the same guard and FFmpeg-first rule (null = none). */
    public SoftwareDecoders(AudioDecoder.Factory softwareMediaCodec, AudioDecoder.Factory ffmpeg,
                            File guardDir, DemuxLog log, Map<String, String> extraGuarded) {
        this.mediaCodec = softwareMediaCodec;
        this.ffmpeg = ffmpeg;
        this.guardDir = guardDir;
        this.log = log;
        this.extraGuarded = extraGuarded == null ? new HashMap<String, String>() : new HashMap<>(extraGuarded);
        checkCrashedBefore();
    }

    private void checkCrashedBefore() {
        if (guardDir == null) return;
        Set<String> codecs = new java.util.LinkedHashSet<>(java.util.Arrays.asList(GUARDED_CODECS));
        codecs.addAll(extraGuarded.values());
        for (String codec : codecs) {
            if (marker(codec, "trying").isFile() && !marker(codec, "ok").isFile()) {
                disabled.add(codec);
                if (log != null) log.log("ffmpeg disabled codec=" + codec + " why=crashed-before");
            }
        }
    }

    /** The guard name of a mime for this instance: the built-in three, then this instance's extra pairs. */
    private String guarded(String mime) {
        String codec = guardedCodec(mime);
        if (codec == null && mime != null && !extraGuarded.isEmpty()) {
            codec = extraGuarded.get(mime.toLowerCase(java.util.Locale.ROOT));
        }
        return codec;
    }

    /** SP-121: true when this instance would send the mime to FFmpeg now (guarded, FFmpeg has it, not switched off). */
    public boolean ffmpegFirst(String mime) {
        String codec = guarded(mime);
        return codec != null && !isDisabled(codec) && ffmpeg.canDecode(mime);
    }

    private File marker(String codec, String kind) {
        return new File(guardDir, "ffmpeg-" + codec + "." + kind);
    }

    private static String guardedCodec(String mime) {
        if (mime == null) return null;
        switch (mime) {
            case "audio/opus": return "opus";
            case "audio/flac": return "flac";
            case "audio/vorbis": return "vorbis";
            case "audio/mp4a-latm": return AppFfmpegDecoder.FFMPEG_FOR_AAC ? "aac" : null;
            default: return null;
        }
    }

    private synchronized boolean isDisabled(String codec) {
        return disabled.contains(codec);
    }

    private synchronized void disableInProcess(String codec) {
        disabled.add(codec);
    }

    /** The answers of {@link #beginNative}. */
    private static final int NOT_NEEDED = 0, ON_DISK = 1, CANNOT_WRITE = -1;

    /**
     * A native call for a codec begins. ON_DISK: the codec's first frame has not decoded yet and
     * the "trying" file is on disk from here to {@link #endNative} (several decoders of the process
     * can be inside at once; the file goes with the last one out). NOT_NEEDED: the codec is proven,
     * or there is no guard folder. CANNOT_WRITE: the codec is unproven and the file cannot be
     * written, so the call must not run. endNative follows only an ON_DISK.
     */
    private int beginNative(String codec) {
        if (guardDir == null) return NOT_NEEDED;
        File trying = marker(codec, "trying");
        synchronized (IN_NATIVE) {
            if (marker(codec, "ok").isFile()) return NOT_NEEDED;
            Integer inside = IN_NATIVE.get(trying.getPath());
            boolean first = inside == null || inside <= 0;
            if (first && !writeMarker(trying)) return CANNOT_WRITE;
            IN_NATIVE.put(trying.getPath(), first ? 1 : inside + 1);
            return ON_DISK;
        }
    }

    /** The native call that {@link #beginNative} answered ON_DISK for is back. */
    private void endNative(String codec) {
        File trying = marker(codec, "trying");
        synchronized (IN_NATIVE) {
            Integer inside = IN_NATIVE.get(trying.getPath());
            if (inside == null || inside <= 1) {
                IN_NATIVE.remove(trying.getPath());
                trying.delete();
            } else {
                IN_NATIVE.put(trying.getPath(), inside - 1);
            }
        }
    }

    /**
     * The first frame decoded: the codec is proven. True when "ok" is on disk; only then the
     * "trying" file goes. Without "ok" another decoder that is inside a native call still needs it,
     * and this decoder stays guarded. Under the lock of the count, like every other change of the file.
     */
    private boolean markOk(String codec) {
        if (guardDir == null) return false;
        synchronized (IN_NATIVE) {
            if (!writeMarker(marker(codec, "ok"))) return false;
            marker(codec, "trying").delete();
            return true;
        }
    }

    private boolean writeMarker(File file) {
        try {
            File dir = file.getParentFile();
            if (dir != null) dir.mkdirs();
            try (FileOutputStream out = new FileOutputStream(file)) {
                out.write("1\n".getBytes(StandardCharsets.US_ASCII));
                out.flush();
            }
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    @Override
    public boolean canDecode(String mime) {
        if (PcmAudioDecoder.isRawMime(mime)) return true;
        String codec = guarded(mime);
        if (codec != null && isDisabled(codec)) return mediaCodec.canDecode(mime);
        return mediaCodec.canDecode(mime) || ffmpeg.canDecode(mime);
    }

    @Override
    public boolean isSoftware(String mime) {
        return canDecode(mime);
    }

    @Override
    public AudioDecoder create(TrackInfo track, AudioDecoder.Output output) throws DemuxException {
        if (track != null && PcmAudioDecoder.isRawMime(track.mime)) {
            return new PcmAudioDecoder(track.pcmEncoding, track.sampleRate, track.channels, output);
        }
        String codec = track == null ? null : guarded(track.mime);
        if (codec != null) {
            if (!isDisabled(codec) && ffmpeg.canDecode(track.mime)) {
                int guard = beginNative(codec); // ON_DISK: the "trying" file is on disk while the open runs
                if (guard != CANNOT_WRITE) {
                    try {
                        AudioDecoder dec = ffmpeg.create(track, output);
                        return new GuardedDecoder(dec, codec, guard == ON_DISK);
                    } catch (DemuxException | RuntimeException refused) {
                        disableInProcess(codec);
                        if (!mediaCodec.canDecode(track.mime)) {
                            if (refused instanceof DemuxException) throw (DemuxException) refused;
                            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, refused.getClass().getSimpleName());
                        }
                    } finally {
                        if (guard == ON_DISK) endNative(codec); // the open is back: a decoder that only waits leaves nothing on disk
                    }
                } else {
                    disableInProcess(codec); // the guard file cannot be written: no unguarded first try, as before
                }
            }
            return mediaCodec.create(track, output);
        }
        return (mediaCodec.canDecode(track.mime) ? mediaCodec : ffmpeg).create(track, output);
    }

    /**
     * An FFmpeg decoder under the crash guard. While the codec is unproven every native call runs
     * between beginNative and endNative, and the first decoded frame proves the codec. FFmpeg's
     * own failure keeps the codec off FFmpeg for the rest of the process.
     */
    private final class GuardedDecoder implements AudioDecoder {
        private final AudioDecoder inner;
        private final String codec;
        /** The codec had no "ok" file when this decoder was opened. */
        private final boolean unproven;
        private boolean markedOk, released;

        GuardedDecoder(AudioDecoder inner, String codec, boolean unproven) {
            this.inner = inner;
            this.codec = codec;
            this.unproven = unproven;
        }

        /** The answer of beginNative for this call; NOT_NEEDED once this decoder's first frame proved the codec. Hand it to {@link #leave}. */
        private int enter() {
            return unproven && !markedOk ? beginNative(codec) : NOT_NEEDED;
        }

        private void leave(int entered) {
            if (entered == ON_DISK) endNative(codec);
        }

        /** As at the open: no native call of an unproven codec without the "trying" file on disk. */
        private void refuse() throws DemuxException {
            disableInProcess(codec);
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg guard file cannot be written");
        }

        private void onError(Throwable e) {
            // The consumer's aborts (RATE_GATE, BUDGET, CANCELLED, ...) come through the same calls: not FFmpeg's failure.
            if (e instanceof DemuxException && ((DemuxException) e).kind != DemuxException.Kind.DECODER_FAILED) return;
            disableInProcess(codec);
        }

        @Override
        public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
            int entered = enter();
            if (entered == CANNOT_WRITE) refuse();
            try {
                inner.queue(data, off, len, ptsUs);
                if (unproven && !markedOk && len > 0) markedOk = markOk(codec);
            } catch (DemuxException | RuntimeException e) {
                onError(e);
                throw e;
            } finally {
                leave(entered);
            }
        }

        @Override
        public void flush() throws DemuxException {
            int entered = enter();
            if (entered == CANNOT_WRITE) refuse();
            try {
                inner.flush();
            } catch (DemuxException | RuntimeException e) {
                onError(e);
                throw e;
            } finally {
                leave(entered);
            }
        }

        @Override
        public void drainToEnd() throws DemuxException {
            int entered = enter();
            if (entered == CANNOT_WRITE) refuse();
            try {
                inner.drainToEnd();
            } catch (DemuxException | RuntimeException e) {
                onError(e);
                throw e;
            } finally {
                leave(entered);
            }
        }

        @Override
        public void release() {
            if (released) return;
            released = true;
            int entered = enter();
            // The one call that runs even when the file cannot be written: an open native decoder is always released.
            if (entered == CANNOT_WRITE) disableInProcess(codec);
            try {
                inner.release();
            } finally {
                leave(entered);
            }
        }

        @Override
        public String decoderName() {
            return inner.decoderName();
        }

        @Override
        public long waitInMs() {
            return inner.waitInMs();
        }

        @Override
        public long waitOutMs() {
            return inner.waitOutMs();
        }

        @Override
        public long framesFed() {
            return inner.framesFed();
        }

        @Override
        public long ioCalls() {
            return inner.ioCalls();
        }
    }
}
