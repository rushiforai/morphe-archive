package app.tikkamasalla.stremio.creditstext;

import android.media.Image;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.os.Debug;
import android.util.Log;

import app.tikkamasalla.stremio.oneahead.OneAheadPlanner;
import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.DemuxLog;
import app.tikkamasalla.stremio.oneahead.demux.Demuxer;
import app.tikkamasalla.stremio.oneahead.demux.Demuxers;
import app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

import java.io.File;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Device Eyes for the scan: per picked keyframe, ranged read of just that frame's bytes through
 * the existing HttpRangeSource (quotas, 4 MB/s pace, byte counters), one MediaCodec decode
 * (single instance per scan, flush() between keyframes, released at the end; background
 * priority; software preferred at or below 1080p, hardware above; one fallback to the other
 * kind, then the scan gives up with decode failure), nearest neighbour downscale to 640x352,
 * detection + recognition through the copied port (OrtBackend). Codec-specific data comes
 * from the container header (CodecPrivate avcC/hvcC) as Annex-B csd-0 (and csd-1 for AVC);
 * frame NALs are length-prefixed converted to Annex-B (Annex-B passes through); VP9/AV1
 * need none. The winning mime+decoder is cached after the first frame. Fail-soft: any frame
 * may throw and the scan logs a skip line and continues.
 */
public final class DemuxVideoEyes implements CreditsTextScan.Eyes, AutoCloseable {
    static final String TAG = "credits-text";
    static final String[] MIMES = {"video/avc", "video/hevc", "video/vp9", "video/av01"};
    static final long DECODE_DEADLINE_MS = 5000;
    /** First-frame EOS wait: abort a reused codec this fast when it holds the frame. */
    static final long EOS_FIRST_FRAME_NS = 1500L * 1000 * 1000;
    static final long MAX_FRAME_BYTES = 32L * 1024 * 1024;

    private final HttpRangeSource source;
    private final Demuxer demuxer;
    private final double durationSec;
    private final OrtBackend ort;
    private final DemuxLog log;
    private final PlaybackGuard guard;
    private final FrameBudget budget;
    private String winnerMime;
    private String winnerCodec;
    private MediaCodec sessionCodec;
    private byte[][] sessionCsd;
    private int sessionNalSize;
    private boolean sessionTriedOtherKind;
    /** True while the very first decode of the scan runs (no EOS fast-fail then: 4 s budget). */
    private boolean initialDecode;
    /** True until the first frame decodes on a freshly opened session codec. */
    private boolean firstFramePending;

    private DemuxVideoEyes(HttpRangeSource source, Demuxer demuxer, double durationSec,
                           OrtBackend ort, DemuxLog log, PlaybackGuard guard,
                           FrameBudget budget) {
        this.budget = budget;
        this.source = source;
        this.demuxer = demuxer;
        this.durationSec = durationSec;
        this.ort = ort;
        this.log = log;
        this.guard = guard;
    }

    public static DemuxVideoEyes open(String url, String userAgent, File modelsDir,
                                      ByteBudget budget, PlaybackGuard guard, DemuxLog log)
            throws Exception {
        return open(url, userAgent, modelsDir, budget, guard, log, true);
    }

    public static DemuxVideoEyes open(String url, String userAgent, File modelsDir,
                                      ByteBudget budget, PlaybackGuard guard, DemuxLog log,
                                      boolean korean)
            throws Exception {
        return open(url, userAgent, modelsDir, budget, guard, log, korean, false);
    }

    /** {@code safe}: the retry after a native crash of the text scan (see OrtBackend). */
    public static DemuxVideoEyes open(String url, String userAgent, File modelsDir,
                                      ByteBudget budget, PlaybackGuard guard, DemuxLog log,
                                      boolean korean, boolean safe)
            throws Exception {
        // The source polls a guard that adds the per-frame wall cap to the real one.
        FrameBudget frameBudget = new FrameBudget(FrameBudget.SYSTEM, FrameBudget.CAP_MS);
        HttpRangeSource source = new HttpRangeSource(url,
                frameBudget.wrap(guard == null ? PlaybackGuard.NONE : guard), budget,
                OneAheadPlanner.PACE_INTERNAL_BPS, null, userAgent);
        // Sessions build in the background while the container index is read.
        OrtBackend ort = OrtBackend.open(modelsDir, 2, korean, safe);
        ort.warmUpAsync();
        try {
            Demuxer demuxer = Demuxers.open(source, log);
            double dur = demuxer.durationSec();
            if (dur <= 0) {
                throw new DemuxException(DemuxException.Kind.MALFORMED, "no duration");
            }
            return new DemuxVideoEyes(source, demuxer, dur, ort, log, guard, frameBudget);
        } catch (Exception e) {
            ort.close();
            throw e;
        }
    }

    public double durationSec() {
        return durationSec;
    }

    public Demuxer demuxer() {
        return demuxer;
    }

    @Override
    public CreditsTextScan.Det detect(double tSec) throws Exception {
        long t0 = System.nanoTime();
        byte[] sample;
        byte[] rgb;
        long readMs;
        long decMs;
        // Lookup + read + decode share one wall cap (FrameBudget.CAP_MS); detection after it
        // is native work that cannot be cut, so the cap is lifted before ort.detect.
        budget.arm();
        try {
            long[] range = demuxer.videoKeyframeRange((long) (tSec * 1e6));
            if (range == null) {
                throw new DemuxException(DemuxException.Kind.UNSUPPORTED, "no video range");
            }
            sample = readFully(range[0], range[1]);
            readMs = (System.nanoTime() - t0) / 1000000L;
            long d0 = System.nanoTime();
            rgb = decodeToRgb(sample);
            decMs = (System.nanoTime() - d0) / 1000000L;
        } catch (DemuxException e) {
            if (e.kind == DemuxException.Kind.CANCELLED && budget.expired() && !cancelled()
                    && !String.valueOf(e.getMessage()).contains("decoder-busy")) {
                throw new DemuxException(DemuxException.Kind.IO,
                        "frame cap " + FrameBudget.CAP_MS + "ms");
            }
            throw e;
        } finally {
            budget.disarm();
        }
        if (log != null) {
            log.log("credits-text read t=" + tSec + " bytes=" + sample.length
                    + " readMs=" + readMs + " decMs=" + decMs);
        }
        OrtBackend.DetOut o = ort.detect(rgb);
        CreditsTextScan.Det d = new CreditsTextScan.Det();
        d.t = tSec;
        d.rgb = rgb;
        d.boxes.addAll(o.boxes);
        d.meanOut = o.meanOut;
        d.stdOut = o.stdOut;
        d.detMs = o.ms;
        d.decodeMs = decMs;
        return d;
    }

    @Override
    public long recognize(CreditsTextScan.Det d, CreditsRule.RecFrame out) throws Exception {
        if (d.rgb == null || d.boxes.isEmpty()) {
            return 0;
        }
        OrtBackend.RecOut r = ort.recognize(d.rgb, d.boxes);
        for (int i = 0; i < d.boxes.size(); i++) {
            out.ch.add(new CreditsRule.Rec(d.boxes.get(i), r.ch.get(i)));
            out.ko.add(new CreditsRule.Rec(d.boxes.get(i), r.ko.get(i)));
        }
        return r.ms;
    }

    @Override
    public long bytesRead() {
        return source.bytesFetched();
    }

    @Override
    public boolean cancelled() {
        try {
            return guard != null && guard.isCancelled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public long peakNativeBytes() {
        try {
            return Debug.getNativeHeapAllocatedSize();
        } catch (Throwable ignored) {
            return -1;
        }
    }

    @Override
    public void close() {
        if (sessionCodec != null) {
            try {
                sessionCodec.stop();
            } catch (Exception ignored) {
            }
            try {
                sessionCodec.release();
            } catch (Exception ignored) {
            }
            sessionCodec = null;
        }
        try {
            ort.close();
        } catch (Exception ignored) {
        }
    }

    byte[] readFully(long pos, long len) throws DemuxException {
        if (len <= 0 || len > MAX_FRAME_BYTES) {
            throw new DemuxException(DemuxException.Kind.UNSUPPORTED, "bad range " + len);
        }
        byte[] out = new byte[(int) len];
        int got = 0;
        while (got < len) {
            int n = source.read(pos + got, out, got, (int) (len - got));
            if (n <= 0) {
                break;
            }
            got += n;
        }
        if (got < len) {
            throw new DemuxException(DemuxException.Kind.IO, "short frame read");
        }
        return out;
    }

    static boolean isSoftwareName(String name) {
        return name != null && (name.startsWith("c2.android.") || name.startsWith("OMX.google."));
    }

    /**
     * Decoder names to try, in order; a null name means "by type". The scan decodes isolated
     * keyframes, so a software decoder goes first when the device lists one for the MIME, then
     * the hardware decoder once, at every size (4K HEVC has no software decoder on the
     * Streamer, and the hardware one ran next to the player's without disturbing it). A
     * failure of the hardware step ends the scan with decoder-busy (nothing stored).
     */
    static String[] decoderOrder(String softName, String hardName) {
        if (softName != null) {
            return hardName == null ? new String[]{softName} : new String[]{softName, hardName};
        }
        return new String[]{hardName};
    }

    /** "credits-text decoder name=<codec> kind=<sw|hw> size=<W>x<H>". */
    static String decoderLine(String name, int width, int height) {
        return "credits-text decoder name=" + name + " kind="
                + (isSoftwareName(name) ? "sw" : "hw") + " size=" + width + "x" + height;
    }

    /** The scan's end for a hardware decoder that cannot start or gives no first frame. */
    static DemuxException busy() {
        return new DemuxException(DemuxException.Kind.CANCELLED, "decoder-busy");
    }

    /** Legacy size heuristic (pinned by VideoConfigSelfTest); decoderOrder decides now. */
    public static boolean preferSoftware(int width, int height) {
        if (width <= 0 || height <= 0) {
            return true;
        }
        return (long) width * (long) height <= 1920L * 1080L;
    }

    /** CSD from the container header (avcC/hvcC); null when the header is missing or bad. */
    static byte[][] csdFromHeader(String mime, byte[] codecPrivate) {
        if (codecPrivate == null) {
            return null;
        }
        try {
            if ("video/avc".equals(mime)) {
                return app.tikkamasalla.stremio.oneahead.demux.VideoConfig.csdFromAvcC(codecPrivate);
            }
            if ("video/hevc".equals(mime)) {
                return app.tikkamasalla.stremio.oneahead.demux.VideoConfig.csdFromHvcC(codecPrivate);
            }
        } catch (Throwable ignored) {
            return null;
        }
        return null;
    }

    /** NAL bytes for the decoder: Annex-B (header csd built separately, frame converted). */
    static byte[] frameForDecoder(String mime, byte[] sample, int nalLengthSize) throws Exception {
        if ("video/vp9".equals(mime) || "video/av01".equals(mime)) {
            return sample;
        }
        if (app.tikkamasalla.stremio.oneahead.demux.VideoConfig.isAnnexB(sample)) {
            return sample;
        }
        int size = nalLengthSize > 0 ? nalLengthSize : 4;
        byte[] annex = app.tikkamasalla.stremio.oneahead.demux.VideoConfig.toAnnexB(sample, size);
        if (annex == null) {
            throw new IllegalStateException("decode bad nal");
        }
        return annex;
    }

    byte[] decodeToRgb(byte[] sample) throws Exception {
        if (sessionCodec != null && winnerMime != null) {
            try {
                boolean first = firstFramePending;
                boolean recreated = false;
                byte[] rgb;
                try {
                    rgb = decodeFrame(sessionCodec, winnerMime, sample, sessionNalSize);
                } catch (IllegalStateException e) {
                    if (first && firstFramePending && isNoOutput(e)) {
                        // First frame died on the reused codec after EOS: EOS may not
                        // survive flush() on this decoder. Fresh codec, same kind, once.
                        String wm = winnerMime;
                        String wc = winnerCodec;
                        closeSession();
                        openSession(wm, wc, sample);
                        try {
                            rgb = decodeFrame(sessionCodec, winnerMime, sample,
                                    sessionNalSize);
                            recreated = true;
                            logDecodeMode("recreate");
                        } catch (Exception e2) {
                            closeSession();
                            throw new IllegalStateException("decode "
                                    + e2.getClass().getSimpleName() + ": "
                                    + String.valueOf(e2.getMessage()), e2);
                        }
                    } else {
                        throw e;
                    }
                }
                firstFramePending = false;
                if (first && !recreated) {
                    logDecodeMode("reuse-eos");
                }
                return rgb;
            } catch (Exception e) {
                if (budget.expired()) {
                    // Out of time: no second decoder attempt on a spent frame budget.
                    boolean hwNoFrame = firstFramePending && !isSoftwareName(winnerCodec);
                    closeSession();
                    if (hwNoFrame) {
                        throw busy();
                    }
                    throw new IllegalStateException("decode frame cap "
                            + FrameBudget.CAP_MS + "ms", e);
                }
                if (!sessionTriedOtherKind) {
                    sessionTriedOtherKind = true;
                    String wm = winnerMime;
                    String wc = winnerCodec;
                    closeSession();
                    String other = otherKind(wm, wc);
                    try {
                        openSession(wm, other, sample);
                        return decodeFrame(sessionCodec, winnerMime, sample, sessionNalSize);
                    } catch (Exception e2) {
                        closeSession();
                        if (!isSoftwareName(other)) {
                            throw busy();
                        }
                        throw new IllegalStateException("decode " + e2.getClass().getSimpleName()
                                + ": " + String.valueOf(e2.getMessage()), e2);
                    }
                }
                closeSession();
                throw new IllegalStateException("decode " + e.getClass().getSimpleName()
                        + ": " + String.valueOf(e.getMessage()), e);
            } finally {
                try {
                    if (sessionCodec != null) {
                        sessionCodec.flush();
                    }
                } catch (Exception ignored) {
                }
            }
        }
        String headerMime = null;
        byte[] headerPrivate = null;
        int headerNal = 0, headerW = 0, headerH = 0;
        try {
            headerMime = demuxer.videoMime();
            headerPrivate = demuxer.videoCodecPrivate();
            headerNal = demuxer.videoNalLengthSize();
            headerW = demuxer.videoWidth();
            headerH = demuxer.videoHeight();
        } catch (Throwable ignored) {
        }
        if (headerMime != null) {
            Exception last = new IllegalStateException("decode no decoder for " + headerMime);
            String[] order = decoderOrder(decoderFor(headerMime, false),
                    decoderFor(headerMime, true));
            boolean hwFailed = false;
            for (int oi = 0; oi < order.length; oi++) {
                String codec = order[oi];
                if (oi > 0 && budget.armed()) {
                    budget.arm(); // The hardware step gets its own 4 s.
                }
                try {
                    initialDecode = true;
                    openSession(headerMime, codec, sample);
                    byte[] rgb = decodeFrame(sessionCodec, headerMime, sample, sessionNalSize);
                    try {
                        sessionCodec.flush();
                    } catch (Exception ignored) {
                    }
                    return rgb;
                } catch (Exception e) {
                    last = e;
                    hwFailed |= !isSoftwareName(codec);
                    closeSession();
                } finally {
                    initialDecode = false;
                }
            }
            if (hwFailed) {
                throw busy();
            }
            // Header mime failed: fall through to the MIME trial below (Annex-B fallback).
            if (sessionCodec == null && headerPrivate == null) {
                // No header and no session: trial will run.
            } else if (sessionCodec == null) {
                throw new IllegalStateException("decode " + last.getClass().getSimpleName()
                        + ": " + String.valueOf(last.getMessage()), last);
            }
        }
        Exception last = new IllegalStateException("no mime");
        for (String mime : MIMES) {
            String[] order = decoderOrder(decoderFor(mime, false), decoderFor(mime, true));
            for (String codec : order) {
                try {
                    initialDecode = true;
                    openSession(mime, codec, sample);
                    byte[] rgb = decodeFrame(sessionCodec, mime, sample, sessionNalSize);
                    try {
                        sessionCodec.flush();
                    } catch (Exception ignored) {
                    }
                    return rgb;
                } catch (Exception e) {
                    last = e;
                    closeSession();
                } finally {
                    initialDecode = false;
                }
            }
        }
        throw new IllegalStateException("decode " + last.getClass().getSimpleName()
                + ": " + String.valueOf(last.getMessage()), last);
    }

    void closeSession() {
        if (sessionCodec != null) {
            try {
                sessionCodec.stop();
            } catch (Exception ignored) {
            }
            try {
                sessionCodec.release();
            } catch (Exception ignored) {
            }
            sessionCodec = null;
        }
        winnerMime = null;
        winnerCodec = null;
        sessionCsd = null;
        sessionNalSize = 0;
    }

    static String otherKind(String mime, String codecName) {
        if (codecName == null) {
            return null;
        }
        boolean sw = codecName.startsWith("c2.android.") || codecName.startsWith("OMX.google.");
        return decoderFor(mime, sw);
    }

    void openSession(String mime, String codecName, byte[] sample) throws Exception {
        byte[][] csd = csdFromHeader(mime, demuxerVideoPrivate());
        if (csd == null) {
            csd = csdFor(mime, sample);
        }
        int nalSize = demuxerVideoNalSize();
        if (nalSize == 0 && ("video/avc".equals(mime) || "video/hevc".equals(mime))) {
            // Header parse failed but the frame scan found params: assume 4-byte lengths.
            nalSize = 4;
        }
        MediaFormat format = new MediaFormat();
        format.setString(MediaFormat.KEY_MIME, mime);
        // Video decoders need the coded size in the format; without it the device codecs
        // fall back to 320x240 and fail configure with BAD_VALUE (seen on the Streamer).
        try {
            int vw = demuxer.videoWidth();
            int vh = demuxer.videoHeight();
            if (vw > 0 && vh > 0) {
                format.setInteger(MediaFormat.KEY_WIDTH, vw);
                format.setInteger(MediaFormat.KEY_HEIGHT, vh);
            }
        } catch (Throwable ignored) {
        }
        if (csd != null) {
            for (int i = 0; i < csd.length; i++) {
                if (csd[i] != null) {
                    format.setByteBuffer("csd-" + i, java.nio.ByteBuffer.wrap(csd[i]));
                }
            }
        }
        try {
            format.setInteger(MediaFormat.KEY_PRIORITY, 1);
        } catch (Throwable ignored) {
        }
        try {
            format.setInteger(MediaFormat.KEY_COLOR_TRANSFER_REQUEST,
                    MediaFormat.COLOR_TRANSFER_SDR_VIDEO);
        } catch (Throwable ignored) {
            // Older platform without the 8-bit request key: decoder default stands.
        }
        MediaCodec codec = codecName != null
                ? MediaCodec.createByCodecName(codecName)
                : MediaCodec.createDecoderByType(mime);
        try {
            codec.configure(format, null, null, 0);
            codec.start();
        } catch (Exception e) {
            try {
                codec.release();
            } catch (Exception ignored) {
            }
            throw e;
        }
        sessionCodec = codec;
        winnerMime = mime;
        winnerCodec = codecName;
        sessionCsd = csd;
        sessionNalSize = nalSize;
        sessionTriedOtherKind = false;
        firstFramePending = true;
        if (log != null) {
            String used = codecName;
            try {
                used = codec.getName();
            } catch (Throwable ignored) {
            }
            log.log(decoderLine(used, videoW(), videoH()));
        }
    }

    private int videoW() {
        try {
            return demuxer.videoWidth();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private int videoH() {
        try {
            return demuxer.videoHeight();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Device memory for the mid-scan check: {availBytes, lowMemory 0/1}, or null. */
    public interface MemoryProbe {
        long[] deviceMemory();
    }

    private MemoryProbe memoryProbe;
    private long lastGcMs;

    public void setMemoryProbe(MemoryProbe probe) {
        this.memoryProbe = probe;
    }

    /** Re-checks the heap and device memory before a frame; null when fine. */
    @Override
    public String lowMemoryReason() {
        Runtime r = Runtime.getRuntime();
        long room = r.maxMemory() - (r.totalMemory() - r.freeMemory());
        if (room < CreditsTextGate.MID_SCAN_HEAP_FLOOR) {
            // Garbage must not stop the scan: only a reading right after a collection counts.
            long now = System.currentTimeMillis();
            if (now - lastGcMs > 10000L) {
                lastGcMs = now;
                System.gc();
                room = r.maxMemory() - (r.totalMemory() - r.freeMemory());
            }
        }
        boolean low = false;
        long avail = -1;
        try {
            long[] dm = memoryProbe == null ? null : memoryProbe.deviceMemory();
            if (dm != null && dm.length >= 2) {
                avail = dm[0];
                low = dm[1] == 1;
            }
        } catch (Throwable ignored) {
        }
        long nativeBytes = -1;
        try {
            nativeBytes = Debug.getNativeHeapAllocatedSize();
        } catch (Throwable ignored) {
        }
        return CreditsTextGate.midScanReason(room, low, avail, nativeBytes,
                OrtBackend.is64BitProcess());
    }

    byte[] demuxerVideoPrivate() {
        try {
            return demuxer.videoCodecPrivate();
        } catch (Throwable ignored) {
            return null;
        }
    }

    int demuxerVideoNalSize() {
        try {
            return demuxer.videoNalLengthSize();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** True for decode timeouts (eligible for the first-frame recreate path). */
    static boolean isNoOutput(Throwable e) {
        if (e == null) return false;
        String m = String.valueOf(e.getMessage());
        return m.contains("no output") || m.contains("no input buffer");
    }

    private void logDecodeMode(String mode) {
        try {
            Log.i(TAG, "credits-text decode mode=" + mode);
        } catch (Throwable ignored) {
        }
    }

    byte[] decodeFrame(MediaCodec codec, String mime, byte[] sample, int nalSize) throws Exception {
        byte[] annex = frameForDecoder(mime, sample, nalSize);
        long deadlineNs = System.nanoTime()
                + Math.min(DECODE_DEADLINE_MS, budget.remainingMs(DECODE_DEADLINE_MS)) * 1000000L;
        int inIdx = codec.dequeueInputBuffer(500000);
        if (inIdx < 0) {
            throw new IllegalStateException("decode no input buffer");
        }
        java.nio.ByteBuffer in = codec.getInputBuffer(inIdx);
        in.clear();
        if (in.capacity() < annex.length) {
            throw new IllegalStateException("decode input too small");
        }
        in.put(annex);
        codec.queueInputBuffer(inIdx, 0, annex.length, 0, MediaCodec.BUFFER_FLAG_KEY_FRAME);

        // Signal EOS right after the single keyframe so decoders with B-frame DPB
        // reorder depth emit the frame at once instead of holding it to the 5 s
        // deadline. The caller flush()es the reused session codec in finally.
        long eosNs = -1L;
        int eosIdx = codec.dequeueInputBuffer(500000);
        if (eosIdx >= 0) {
            codec.queueInputBuffer(eosIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
            eosNs = System.nanoTime();
        }

        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        MediaFormat outFmt = null;
        while (System.nanoTime() < deadlineNs) {
            if (eosNs < 0) {
                int nextIn = codec.dequeueInputBuffer(0);
                if (nextIn >= 0) {
                    codec.queueInputBuffer(nextIn, 0, 0, 0,
                            MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                    eosNs = System.nanoTime();
                }
            } else if (firstFramePending && !initialDecode
                    && System.nanoTime() - eosNs > EOS_FIRST_FRAME_NS) {
                // First frame of the scan: fail fast so the caller can recreate the
                // codec once and retry, instead of burning the full 5 s per frame.
                throw new IllegalStateException("decode no output (eos-first) " + mime);
            }
            int outIdx = codec.dequeueOutputBuffer(info, 100000);
            if (outIdx >= 0) {
                try {
                    if (info.size > 0) {
                        if (outFmt == null) {
                            try {
                                outFmt = codec.getOutputFormat();
                            } catch (Exception ignored) {
                            }
                        }
                        android.media.Image img = null;
                        try {
                            img = codec.getOutputImage(outIdx);
                        } catch (Exception ignored) {
                            img = null;
                        }
                        if (img != null) {
                            try {
                                return imageToRgb(img);
                            } finally {
                                try {
                                    img.close();
                                } catch (Exception ignored) {
                                }
                            }
                        }
                        java.nio.ByteBuffer buf = codec.getOutputBuffer(outIdx);
                        if (buf == null) {
                            codec.releaseOutputBuffer(outIdx, false);
                            throw new IllegalStateException(
                                    "decode null image and null buffer");
                        }
                        return bufferToRgb(buf, outFmt);
                    }
                    boolean eos = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                    if (eos) {
                        break;
                    }
                } finally {
                    codec.releaseOutputBuffer(outIdx, false);
                }
            } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                try {
                    outFmt = codec.getOutputFormat();
                } catch (Exception ignored) {
                }
            }
        }
        throw new IllegalStateException("decode no output " + mime);
    }

    /** Hardware (non-c2/android, non-OMX.google) or software decoder name for a mime, or null. */
    static String decoderFor(String mime, boolean hardware) {
        try {
            MediaCodecInfo[] infos =
                    new MediaCodecList(MediaCodecList.ALL_CODECS).getCodecInfos();
            for (MediaCodecInfo info : infos) {
                if (info.isEncoder()) {
                    continue;
                }
                boolean supports = false;
                try {
                    for (String t : info.getSupportedTypes()) {
                        if (t.equalsIgnoreCase(mime)) {
                            supports = true;
                            break;
                        }
                    }
                } catch (Exception ignored) {
                    continue;
                }
                if (!supports) {
                    continue;
                }
                String n = info.getName();
                boolean sw = n.startsWith("c2.android.") || n.startsWith("OMX.google.");
                if (hardware != sw) {
                    return n;
                }
            }
        } catch (Exception ignored) {
            // No list: caller falls back to by-type creation.
        }
        return null;
    }

    byte[] attempt(String mime, String codecName, byte[] sample) throws Exception {
        MediaFormat format = new MediaFormat();
        format.setString(MediaFormat.KEY_MIME, mime);
        byte[][] csd = csdFor(mime, sample);
        for (int i = 0; i < csd.length; i++) {
            format.setByteBuffer("csd-" + i, ByteBuffer.wrap(csd[i]));
        }
        MediaCodec codec = codecName != null
                ? MediaCodec.createByCodecName(codecName)
                : MediaCodec.createDecoderByType(mime);
        long deadlineNs = System.nanoTime() + DECODE_DEADLINE_MS * 1000000L;
        Exception lastErr = new IllegalStateException("no output");
        try {
            codec.configure(format, null, null, 0);
            codec.start();
            int inIdx = codec.dequeueInputBuffer(500000);
            if (inIdx < 0) {
                throw new IllegalStateException("no input buffer");
            }
            ByteBuffer in = codec.getInputBuffer(inIdx);
            in.clear();
            if (in.capacity() < sample.length) {
                throw new IllegalStateException("input too small");
            }
            in.put(sample);
            codec.queueInputBuffer(inIdx, 0, sample.length, 0,
                    MediaCodec.BUFFER_FLAG_KEY_FRAME);
            int eosIdx = codec.dequeueInputBuffer(500000);
            if (eosIdx >= 0) {
                codec.queueInputBuffer(eosIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
            }
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            MediaFormat outFmt = null;
            while (System.nanoTime() < deadlineNs) {
                int outIdx = codec.dequeueOutputBuffer(info, 100000);
                if (outIdx >= 0) {
                    if (info.size <= 0) {
                        boolean eos = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                        codec.releaseOutputBuffer(outIdx, false);
                        if (eos) {
                            break;
                        }
                        continue;
                    }
                    Image img = null;
                    try {
                        img = codec.getOutputImage(outIdx);
                    } catch (Exception ignored) {
                        img = null;
                    }
                    byte[] rgb;
                    if (img != null) {
                        try {
                            rgb = imageToRgb(img);
                        } finally {
                            try {
                                img.close();
                            } catch (Exception ignored) {
                            }
                        }
                    } else {
                        ByteBuffer buf = codec.getOutputBuffer(outIdx);
                        if (buf == null) {
                            codec.releaseOutputBuffer(outIdx, false);
                            throw new IllegalStateException("null image and null buffer");
                        }
                        try {
                            outFmt = codec.getOutputFormat();
                        } catch (Exception ignored) {
                        }
                        rgb = bufferToRgb(buf, outFmt);
                    }
                    codec.releaseOutputBuffer(outIdx, false);
                    return rgb;
                } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    try {
                        outFmt = codec.getOutputFormat();
                    } catch (Exception ignored) {
                    }
                }
            }
            lastErr = new IllegalStateException("no output " + mime);
        } finally {
            try {
                codec.stop();
            } catch (Exception ignored) {
            }
            try {
                codec.release();
            } catch (Exception ignored) {
            }
        }
        throw lastErr;
    }

    /**
     * Codec-specific data from the keyframe bitstream itself (length-prefixed NALs): leading
     * SPS/PPS (AVC) or VPS/SPS/PPS (HEVC) as Annex-B csd buffers. VP9/AV1 need none.
     */
    static byte[][] csdFor(String mime, byte[] sample) {
        boolean hevc = "video/hevc".equals(mime);
        if (!"video/avc".equals(mime) && !hevc) {
            return new byte[0][];
        }
        List<byte[]> nals = new ArrayList<byte[]>();
        int p = 0;
        while (p + 4 < sample.length && nals.size() < 3) {
            int len = ((sample[p] & 0xFF) << 24) | ((sample[p + 1] & 0xFF) << 16)
                    | ((sample[p + 2] & 0xFF) << 8) | (sample[p + 3] & 0xFF);
            if (len <= 0 || p + 4 + len > sample.length) {
                break;
            }
            int type = hevc ? ((sample[p + 4] & 0xFF) >> 1) & 0x3F
                    : sample[p + 4] & 0x1F;
            boolean param = hevc ? (type >= 32 && type <= 34) : (type == 7 || type == 8);
            if (!param) {
                break;
            }
            byte[] annex = new byte[len + 4];
            annex[0] = 0;
            annex[1] = 0;
            annex[2] = 0;
            annex[3] = 1;
            System.arraycopy(sample, p + 4, annex, 4, len);
            nals.add(annex);
            p += 4 + len;
        }
        return nals.toArray(new byte[nals.size()][]);
    }

    /** Nearest-neighbour YUV420 -> RGB 640x352 (BT.601, kfprobe imageToRgb). */
    static byte[] imageToRgb(Image img) {
        return imageToRgb(img, OrtBackend.DET_W, OrtBackend.DET_H);
    }

    /** Pure luma read for tests: P010 (pixel stride 2) takes the high byte. */
    public static int yForTest(java.nio.ByteBuffer yB, int yRS, int yPS, int sy, int sx) {
        if (yPS == 2) {
            return app.tikkamasalla.stremio.oneahead.demux.VideoConfig.p010ToY(
                    yB.get(sy * yRS + sx * yPS), yB.get(sy * yRS + sx * yPS + 1));
        }
        return yB.get(sy * yRS + sx * yPS) & 0xFF;
    }

    static byte[] imageToRgb(Image img, int w, int h) {
        int sw = img.getWidth();
        int sh = img.getHeight();
        Image.Plane[] planes = img.getPlanes();
        if (planes.length < 3) {
            throw new IllegalStateException("planes " + planes.length);
        }
        ByteBuffer yB = planes[0].getBuffer();
        ByteBuffer uB = planes[1].getBuffer();
        ByteBuffer vB = planes[2].getBuffer();
        int yRS = planes[0].getRowStride(), yPS = planes[0].getPixelStride();
        int uRS = planes[1].getRowStride(), uPS = planes[1].getPixelStride();
        int vRS = planes[2].getRowStride(), vPS = planes[2].getPixelStride();
        boolean p010;
        try {
            p010 = img.getFormat() == 54 || yPS == 2;
        } catch (Exception ignored) {
            p010 = yPS == 2;
        }
        return planesToRgb(yB, yRS, yPS, uB, uRS, uPS, vB, vRS, vPS, p010, sw, sh,
                w, h);
    }

    /**
     * Pure YUV420 (8-bit or P010 10-bit in 16-bit words) -> RGB. Plane reads honor
     * {@link ByteBuffer#position()} (base) and {@link ByteBuffer#limit()} (clamp):
     * P010 chroma takes the high byte (the 8 MSBs live at offset +1, not +0), and
     * out-of-range reads fall back to black/neutral instead of throwing. Synthetic
     * P010/NV12 buffers exercise this directly (Image is unavailable in unit tests).
     */
    static byte[] planesToRgb(ByteBuffer yB, int yRS, int yPS,
                              ByteBuffer uB, int uRS, int uPS,
                              ByteBuffer vB, int vRS, int vPS,
                              boolean p010, int sw, int sh, int w, int h) {
        int yBase = yB.position(), yLim = yB.limit();
        int uBase = uB.position(), uLim = uB.limit();
        int vBase = vB.position(), vLim = vB.limit();
        int uvHigh = p010 ? 1 : 0;
        byte[] rgb = new byte[w * h * 3];
        int o = 0;
        for (int dy = 0; dy < h; dy++) {
            int sy = (int) ((long) dy * sh / h);
            int hy = sy >> 1;
            int yRow = yBase + sy * yRS;
            int uRow = uBase + hy * uRS;
            int vRow = vBase + hy * vRS;
            for (int dx = 0; dx < w; dx++) {
                int sx = (int) ((long) dx * sw / w);
                int hx = sx >> 1;
                int y;
                if (p010) {
                    int yIdx = yRow + sx * yPS + 1;
                    y = (yIdx >= yBase && yIdx < yLim) ? (yB.get(yIdx) & 0xFF) : 0;
                } else {
                    int yIdx = yRow + sx * yPS;
                    y = (yIdx >= yBase && yIdx < yLim) ? (yB.get(yIdx) & 0xFF) : 0;
                }
                int u = 128;
                int v = 128;
                int uIdx = uRow + hx * uPS + uvHigh;
                int vIdx = vRow + hx * vPS + uvHigh;
                if (uIdx >= uBase && uIdx < uLim) {
                    u = uB.get(uIdx) & 0xFF;
                }
                if (vIdx >= vBase && vIdx < vLim) {
                    v = vB.get(vIdx) & 0xFF;
                }
                rgb[o++] = (byte) yuvToR(y, u, v);
                rgb[o++] = (byte) yuvToG(y, u, v);
                rgb[o++] = (byte) yuvToB(y, u, v);
            }
        }
        return rgb;
    }

    /** Grayscale fallback: luma plane to RGB 640x352 (kfprobe bufferToRgb). */
    static byte[] bufferToRgb(ByteBuffer buf, MediaFormat outFmt) {
        int w = 0, h = 0, stride = 0, slice = 0, colorFmt = 0;
        try {
            if (outFmt != null && outFmt.containsKey(MediaFormat.KEY_WIDTH)) {
                w = outFmt.getInteger(MediaFormat.KEY_WIDTH);
            }
        } catch (Exception ignored) {
        }
        try {
            if (outFmt != null && outFmt.containsKey(MediaFormat.KEY_HEIGHT)) {
                h = outFmt.getInteger(MediaFormat.KEY_HEIGHT);
            }
        } catch (Exception ignored) {
        }
        if (w <= 0 || h <= 0) {
            throw new IllegalStateException("no size for buffer path");
        }
        try {
            if (outFmt != null && outFmt.containsKey(MediaFormat.KEY_STRIDE)) {
                stride = outFmt.getInteger(MediaFormat.KEY_STRIDE);
            }
        } catch (Exception ignored) {
        }
        try {
            if (outFmt != null && outFmt.containsKey(MediaFormat.KEY_SLICE_HEIGHT)) {
                slice = outFmt.getInteger(MediaFormat.KEY_SLICE_HEIGHT);
            }
        } catch (Exception ignored) {
        }
        try {
            if (outFmt != null && outFmt.containsKey(MediaFormat.KEY_COLOR_FORMAT)) {
                colorFmt = outFmt.getInteger(MediaFormat.KEY_COLOR_FORMAT);
            }
        } catch (Exception ignored) {
        }
        return bufferToRgb(buf, w, h, stride, slice, colorFmt, OrtBackend.DET_W,
                OrtBackend.DET_H);
    }

    /**
     * Pure buffer-path luma read. Honors {@link ByteBuffer#position()} as the frame
     * base (the decoder's {@code info.offset}) and {@link ByteBuffer#limit()};
     * P010 10-bit samples (2 bytes, high byte is the 8-bit value) are detected via
     * the color format (54 = COLOR_FormatYUVP010) or a stride at least twice the
     * width. Out-of-range reads yield black instead of throwing. Grayscale is
     * enough here: the detector reduces RGB to luma internally.
     */
    static byte[] bufferToRgb(ByteBuffer buf, int w, int h, int stride, int sliceHeight,
                              int colorFmt, int dw, int dh) {
        boolean p010 = colorFmt == 54 || (w > 0 && stride >= w * 2 && stride % 2 == 0);
        if (stride <= 0) {
            stride = p010 ? w * 2 : w;
        }
        if (sliceHeight <= 0) {
            sliceHeight = h;
        }
        int bytesPerSample = p010 ? 2 : 1;
        int rowBytes = (p010 && stride < w * 2) ? stride * 2 : stride;
        int base = buf.position();
        int limit = buf.limit();
        byte[] rgb = new byte[dw * dh * 3];
        int o = 0;
        for (int dy = 0; dy < dh; dy++) {
            int sy = (int) ((long) dy * h / dh);
            if (sy >= sliceHeight) {
                sy = sliceHeight - 1;
            }
            int yRow = base + sy * rowBytes;
            for (int dx = 0; dx < dw; dx++) {
                int sx = (int) ((long) dx * w / dw);
                if (sx >= w) {
                    sx = w - 1;
                }
                int yIdx = yRow + sx * bytesPerSample + (p010 ? 1 : 0);
                int y = (yIdx >= base && yIdx < limit) ? (buf.get(yIdx) & 0xFF) : 0;
                rgb[o++] = (byte) y;
                rgb[o++] = (byte) y;
                rgb[o++] = (byte) y;
            }
        }
        return rgb;
    }

    static int yuvToR(int y, int u, int v) {
        int r = (int) (y + 1.402f * (v - 128));
        return r < 0 ? 0 : (r > 255 ? 255 : r);
    }

    static int yuvToG(int y, int u, int v) {
        int g = (int) (y - 0.344136f * (u - 128) - 0.714136f * (v - 128));
        return g < 0 ? 0 : (g > 255 ? 255 : g);
    }

    static int yuvToB(int y, int u, int v) {
        int b = (int) (y + 1.772f * (u - 128));
        return b < 0 ? 0 : (b > 255 ? 255 : b);
    }
}
