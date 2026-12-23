package app.tikkamasalla.stremio.liveear;

import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.os.Build;
import android.util.Log;

import app.tikkamasalla.stremio.oneahead.demux.AppFfmpegDecoder;
import app.tikkamasalla.stremio.oneahead.demux.AudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.DemuxException;
import app.tikkamasalla.stremio.oneahead.demux.PcmAudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.TrackInfo;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class LiveEarCodec {
    private LiveEarCodec() {
    }

    public interface Decoder {
        void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException;
        void flush() throws DemuxException;
        void release();
    }

    public interface Factory {
        Decoder create(String mime, int sampleRateHz, int channels, List<byte[]> csd,
                       AudioDecoder.Output output) throws DemuxException;

        default Decoder create(String mime, int sampleRateHz, int channels, int pcmEncoding,
                               List<byte[]> csd, AudioDecoder.Output output) throws DemuxException {
            return create(mime, sampleRateHz, channels, csd, output);
        }
    }

    /** Finds and opens decoders by name; the seam the Dolby fallback order is tested through. */
    interface Opener {
        /** Names of usable decoders for the mime, best first (software before vendor). */
        List<String> names(String mime);

        Decoder open(String name, String mime, int sampleRateHz, int channels, List<byte[]> csd,
                     AudioDecoder.Output output) throws DemuxException;
    }

    static volatile String lastFfmpegRefusal = "";
    private static final AudioDecoder.Factory DEFAULT_FFMPEG = new AppFfmpegDecoder.Factory(msg -> {
        Log.i(LiveEar.TAG, "live-ear " + msg);
        if (msg != null && msg.startsWith("ffmpeg refused: ")) {
            String r = msg.substring("ffmpeg refused: ".length()).trim();
            int sp = r.indexOf(' ');
            lastFfmpegRefusal = sp > 0 ? r.substring(0, sp) : r;
        }
    });
    static Opener openerForTest;
    static AudioDecoder.Factory ffmpegForTest;

    static void resetForTest() {
        openerForTest = null; ffmpegForTest = null; lastFfmpegRefusal = "";
        earGuardDir = null;
        synchronized (EAR_OFF) { EAR_OFF.clear(); }
        synchronized (LiveEarCodec.class) { earFactory = null; earFactoryDir = null; earFactoryFf = null; }
    }

    // ---- SP-121: AAC and Dolby through the app's in-process FFmpeg first ------------------------
    // Measured on the TV (76,000 s of audio, the listener's own status lines): listener CPU per second
    // of audio is 127 ms (AAC 2ch), 167 ms (AAC 6ch), 131 ms (E-AC-3 6ch), 70-112 ms (AC-3) on the
    // platform and vendor decoders, against 32-54 ms on in-process FFmpeg (DTS 2ch 32, DTS 6ch 45,
    // E-AC-3 6ch 49). The route is on only with a crash-guard folder (LiveEar sets it from the app's
    // files dir, keyed by the installed build): the detector's per-codec guard (SoftwareDecoders,
    // SP-110) keeps a codec off FFmpeg for the install after a death inside a native call, and any
    // failure of the route inside this process keeps the mime off it until the app restarts; the
    // platform / vendor decoder then takes over exactly as before. Never TrueHD (RL-20). DTS keeps
    // its own route. Opus keeps the platform decoder (no test file yet).
    // SP-126: FLAC is on the route too. TV round ZTb: every FLAC file started
    // decoder=c2.android.flac.decoder (70-113 ms per audio second), 6 of the 10 anime test episodes, and on
    // four of them the listener's queue overflowed and 37-48 s of sound inside the opening were dropped
    // because the listener could not keep up with the player's buffering. The detector already decodes
    // FLAC through this FFmpeg under the same per-codec guard ("flac" is one of its built-in three). The
    // frame-sequence wrapper (GuardedFlacDecoder) stays; only the decoder inside it changes.
    static volatile java.io.File earGuardDir;
    private static final Set<String> EAR_OFF = new HashSet<>();
    private static app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders earFactory;
    private static java.io.File earFactoryDir;
    private static AudioDecoder.Factory earFactoryFf;

    /** The platform side of the route's chooser: nothing. A refusal of FFmpeg ends in the listener's own decoders. */
    private static final AudioDecoder.Factory NO_PLATFORM = new AudioDecoder.Factory() {
        @Override public boolean canDecode(String mime) { return false; }
        @Override public boolean isSoftware(String mime) { return false; }
        @Override public AudioDecoder create(TrackInfo track, AudioDecoder.Output output) throws DemuxException {
            throw new DemuxException(DemuxException.Kind.DECODER_MISSING, "ffmpeg route off");
        }
    };

    /** The route's mimes, normalized: AAC, AC-3, E-AC-3 (JOC as E-AC-3), FLAC (SP-126). Null for every other mime. */
    static String earRouteMime(String mime) {
        if (mime == null) return null;
        if ("audio/mp4a-latm".equalsIgnoreCase(mime)) return "audio/mp4a-latm";
        if ("audio/ac3".equalsIgnoreCase(mime)) return "audio/ac3";
        if ("audio/eac3".equalsIgnoreCase(mime) || "audio/eac3-joc".equalsIgnoreCase(mime)) return "audio/eac3";
        if ("audio/flac".equalsIgnoreCase(mime)) return "audio/flac";
        return null;
    }

    /**
     * SP-126: the opener of the FLAC route. Every decoder the FLAC wrapper asks for (the first one, and a fresh
     * one after a gap in the frame sequence) is the guarded in-process FFmpeg decoder. A refusal comes out as
     * DECODER_FAILED, never DECODER_MISSING: the listener recovers from the first by rebuilding (the rebuild
     * then lands on the platform decoder, the route being off), while the second retires the track.
     */
    private static final Opener FLAC_ROUTE = new Opener() {
        @Override public List<String> names(String mime) {
            return java.util.Collections.singletonList("ffmpeg:flac");
        }

        @Override public Decoder open(String name, String mime, int sampleRateHz, int channels, List<byte[]> csd,
                                      AudioDecoder.Output output) throws DemuxException {
            try {
                Decoder d = openFfmpeg(EAR_FF, "audio/flac", sampleRateHz, channels, csd, output, false);
                return new EarRouteDecoder(d, "audio/flac", describe(d));
            } catch (DemuxException e) {
                if (e.kind != DemuxException.Kind.DECODER_MISSING) throw e;
                throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg:flac: " + e.getMessage());
            }
        }
    };

    /** One chooser per process (per guard folder and FFmpeg factory): its switched-off codecs stay off. */
    private static synchronized app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders earFactory() {
        java.io.File dir = earGuardDir;
        if (dir == null) return null;
        AudioDecoder.Factory ff = ffmpegForTest != null ? ffmpegForTest : DEFAULT_FFMPEG;
        if (earFactory == null || !dir.equals(earFactoryDir) || ff != earFactoryFf) {
            java.util.Map<String, String> extra = new java.util.HashMap<>();
            extra.put("audio/mp4a-latm", "aac");
            extra.put("audio/ac3", "ac3");
            extra.put("audio/eac3", "eac3");
            earFactory = new app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders(NO_PLATFORM, ff, dir,
                    msg -> { try { Log.i(LiveEar.TAG, "live-ear " + msg); } catch (Throwable ignored) { } }, extra);
            earFactoryDir = dir;
            earFactoryFf = ff;
        }
        return earFactory;
    }

    /** True when the listener should decode this mime through in-process FFmpeg now. Never throws. */
    static boolean ffmpegPreferred(String mime) {
        try {
            String m = earRouteMime(mime);
            if (m == null) return false;
            if (openerForTest != null && ffmpegForTest == null) return false; // platform-only tests
            return routeAllows(m);
        } catch (Throwable bad) {
            return false;
        }
    }

    /**
     * One normalized route mime may go to FFmpeg now. An E-AC-3 track can carry plain AC-3 syncframes, which
     * decode as AC-3: both must be on the route. (Review of SP-122: the door itself applies the same rule.)
     */
    private static boolean routeAllows(String m) {
        return routeOpen(m) && (!"audio/eac3".equals(m) || routeOpen("audio/ac3"));
    }

    /** One normalized route mime: not switched off in this process, and the guarded chooser would send it to FFmpeg. */
    private static boolean routeOpen(String m) {
        synchronized (EAR_OFF) { if (EAR_OFF.contains(m)) return false; }
        app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders f = earFactory();
        return f != null && f.ffmpegFirst(m);
    }

    /** True when the route was switched off for this mime in this process (the rebuild then opens the old decoder). */
    static boolean earRouteWasOff(String mime) {
        String m = earRouteMime(mime);
        if (m == null) return false;
        synchronized (EAR_OFF) { return EAR_OFF.contains(m); }
    }

    /**
     * The only door from the route to FFmpeg (review of SP-121): it accepts a route mime only, hands the
     * chooser the NORMALIZED mime (the guard names of the chooser are exact-match), and refuses everything
     * else, so no spelling of a mime and no bare codec name can reach FFmpeg outside the crash guard.
     */
    private static final AudioDecoder.Factory EAR_FF = new AudioDecoder.Factory() {
        @Override public boolean canDecode(String mime) {
            String m = earRouteMime(mime);
            return m != null && routeAllows(m);
        }
        @Override public boolean isSoftware(String mime) { return canDecode(mime); }
        @Override public AudioDecoder create(TrackInfo track, AudioDecoder.Output output) throws DemuxException {
            String m = track == null ? null : earRouteMime(track.mime);
            if (m == null || !routeAllows(m)) {
                throw new DemuxException(DemuxException.Kind.DECODER_MISSING, "ffmpeg route off");
            }
            track.mime = m;
            return earFactory().create(track, output);
        }
    };

    /** The route failed inside this process: the mime stays on the platform / vendor decoder until the app restarts. */
    static void earRouteOff(String mime, String why) {
        String m = earRouteMime(mime);
        if (m == null) return;
        boolean first;
        synchronized (EAR_OFF) { first = EAR_OFF.add(m); }
        if (first) {
            try { Log.i(LiveEar.TAG, "live-ear ffmpeg-route off mime=" + m + " why=" + why); } catch (Throwable ignored) { }
        }
    }

    /** The route's Dolby decoder: FFmpeg only (the vendor codec service is never touched), under the crash guard. */
    static Decoder createDolbyFfmpegPreferred(String mime, int sampleRateHz, int channels, List<byte[]> csd,
                                              AudioDecoder.Output output) {
        Opener opener = openerForTest != null ? openerForTest : new AndroidOpener();
        String route = earRouteMime(mime);
        String norm = route != null ? route : normalizeDolbyMime(mime);
        ResilientDolbyDecoder r = new ResilientDolbyDecoder(opener, norm, sampleRateHz, channels, csd, output, true);
        r.guardedFf = EAR_FF;
        r.softFail = true;
        return new EarRouteDecoder(r, norm, r.decoderName);
    }

    /**
     * The route's decoder. FFmpeg's own failure (DECODER_FAILED or a runtime exception) switches the route
     * off for this mime in this process and comes out as DECODER_FAILED, which the listener recovers from by
     * rebuilding the decoder: the rebuild then takes the platform / vendor path.
     */
    static final class EarRouteDecoder implements Decoder {
        final Decoder inner;
        private final String mime;
        final String decoderName;

        EarRouteDecoder(Decoder inner, String mime, String decoderName) {
            this.inner = inner;
            this.mime = mime;
            this.decoderName = decoderName;
        }

        @Override
        public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
            try {
                inner.queue(data, off, len, ptsUs);
            } catch (DemuxException | RuntimeException e) {
                throw failed(e);
            }
        }

        @Override
        public void flush() throws DemuxException {
            try {
                inner.flush();
            } catch (DemuxException | RuntimeException e) {
                throw failed(e);
            }
        }

        @Override
        public void release() {
            inner.release();
        }

        private DemuxException failed(Exception e) {
            if (e instanceof DemuxException && ((DemuxException) e).kind != DemuxException.Kind.DECODER_FAILED) {
                return (DemuxException) e; // not the decoder's own failure: passed on unchanged
            }
            earRouteOff(mime, errText(e));
            return new DemuxException(DemuxException.Kind.DECODER_FAILED, decoderName + ": " + errText(e));
        }
    }

    static boolean isDtsMime(String mime) {
        return "audio/vnd.dts".equalsIgnoreCase(mime) || "audio/vnd.dts.hd".equalsIgnoreCase(mime)
                || "audio/vnd.dts.hd;profile=lbr".equalsIgnoreCase(mime);
    }

    static boolean isTrueHdMime(String mime) {
        return "audio/true-hd".equalsIgnoreCase(mime)
                || "audio/truehd".equalsIgnoreCase(mime)
                || "audio/mlp".equalsIgnoreCase(mime)
                || "audio/vnd.dolby.mlp".equalsIgnoreCase(mime);
    }

    /** DTS family only: TrueHD never decodes in-process (RL-20: second native context SIGSEGVs the player). */
    static boolean isFfmpegMime(String mime) {
        return isDtsMime(mime);
    }

    static boolean canDecodeFfmpeg(String mime) {
        if (isTrueHdMime(mime)) return false; // RL-20: never in-process TrueHD, even when FFmpeg claims it.
        if (openerForTest != null && ffmpegForTest == null) return false;
        AudioDecoder.Factory f = ffmpegForTest != null ? ffmpegForTest : DEFAULT_FFMPEG;
        if (isDtsMime(mime)) {
            return f.canDecode("audio/vnd.dts") || f.canDecode(mime) || f.canDecode("dca");
        }
        return false;
    }

    static String normalizeDolbyMime(String mime) {
        return "audio/eac3-joc".equalsIgnoreCase(mime) ? "audio/eac3" : mime;
    }

    /** True when the in-process FFmpeg decoder supports this Dolby MIME (AC-3 / E-AC-3). */
    static boolean canDecodeFfmpegDolby(String mime) {
        if (!AndroidFactory.isDolbyMime(mime)) return false;
        if (openerForTest != null && ffmpegForTest == null) return false;
        AudioDecoder.Factory f = ffmpegForTest != null ? ffmpegForTest : DEFAULT_FFMPEG;
        String norm = normalizeDolbyMime(mime);
        String codec = AppFfmpegDecoder.codecName(norm);
        return f.canDecode(norm) || (codec != null && f.canDecode(codec));
    }

    /** Creates an FFmpeg-only Dolby decoder (never opens vendor MediaCodec; still splits syncframes). */
    static Decoder createDolbyFfmpeg(String mime, int sampleRateHz, int channels, List<byte[]> csd,
                                     AudioDecoder.Output output) {
        Opener opener = openerForTest != null ? openerForTest : new AndroidOpener();
        return new ResilientDolbyDecoder(opener, normalizeDolbyMime(mime), sampleRateHz, channels, csd, output, true);
    }

    /** SP-122: true when this decoder runs in-process FFmpeg now (the SP-121 route, the DTS route, a Dolby FFmpeg fallback). */
    static boolean isInProcess(Decoder d) {
        if (d instanceof PcmDecoderAdapter) return true;
        if (d instanceof EarRouteDecoder) return true;
        if (d instanceof FfmpegDecoderAdapter) return true;
        if (d instanceof GuardedFlacDecoder) return ((GuardedFlacDecoder) d).opener == FLAC_ROUTE; // SP-126
        if (d instanceof ResilientDolbyDecoder) return ((ResilientDolbyDecoder) d).primary instanceof FfmpegDecoderAdapter;
        return false;
    }

    /** True when d is (or will open) a vendor MediaCodec Dolby decoder rather than in-process FFmpeg. */
    static boolean usesVendorDolby(Decoder d) {
        if (d == null) return false;
        if (d instanceof PcmDecoderAdapter) return false;
        if (d instanceof EarRouteDecoder) return false; // SP-121: in-process FFmpeg only
        if (d instanceof FfmpegDecoderAdapter) return false;
        if (d instanceof ResilientDolbyDecoder) {
            ResilientDolbyDecoder r = (ResilientDolbyDecoder) d;
            if (r.primary != null) return !(r.primary instanceof FfmpegDecoderAdapter);
            return !r.ffmpegOnly;
        }
        return true;
    }

    static String unsupportedReason(String mime) {
        if (isTrueHdMime(mime)) return "rl20-no-inprocess-truehd";
        if (!isFfmpegMime(mime)) return "not-supported";
        if (!lastFfmpegRefusal.isEmpty()) return lastFfmpegRefusal;
        String b = ffmpegForTest == null ? AppFfmpegDecoder.bindRefusal() : null;
        return b != null && !b.isEmpty() ? b : "no-decoder";
    }

    static String routeName(String mime) {
        if (isRawPcmMime(mime)) return "pcm";
        if (isDtsMime(mime)) return "ffmpeg:dca";
        if (isTrueHdMime(mime)) return "unsupported";
        return "system";
    }

    public static final class AndroidFactory implements Factory {
        @Override
        public Decoder create(String mime, int sampleRateHz, int channels, int pcmEncoding,
                              List<byte[]> csd, AudioDecoder.Output output) throws DemuxException {
            if (isRawPcmMime(mime)) {
                try {
                    return new PcmDecoderAdapter(new PcmAudioDecoder(pcmEncoding, sampleRateHz, channels, output));
                } catch (DemuxException bad) {
                    Log.i(LiveEar.TAG, "live-ear codec-fail mime=" + mime
                            + " name=none err=" + errText(bad));
                    throw bad;
                }
            }
            return create(mime, sampleRateHz, channels, csd, output);
        }

        @Override
        public Decoder create(String mime, int sampleRateHz, int channels, List<byte[]> csd,
                              AudioDecoder.Output output) throws DemuxException {
            if (isRawPcmMime(mime)) {
                Log.i(LiveEar.TAG, "live-ear codec-fail mime=" + mime
                        + " name=none err=" + DemuxException.Kind.DECODER_MISSING + ": missing pcmEncoding");
                throw new DemuxException(DemuxException.Kind.DECODER_MISSING, "missing pcmEncoding");
            }
            if (isTrueHdMime(mime)) {
                // RL-20: never in-process TrueHD (a second native context SIGSEGVs the player):
                // refuse unconditionally, even when FFmpeg claims the codec or the box
                // advertises a vendor TrueHD MediaCodec. No fallback, no MediaCodec open.
                Log.i(LiveEar.TAG, "live-ear codec-fail mime=" + mime
                        + " name=none err=" + DemuxException.Kind.DECODER_MISSING + ": " + mime);
                throw new DemuxException(DemuxException.Kind.DECODER_MISSING, mime);
            }
            boolean isDolby = isDolbyMime(mime);
            boolean isDts = isDtsMime(mime);
            // Normalize audio/eac3-joc -> audio/eac3 so we use the base E-AC-3 decoder
            // with independent-substream-0 filtering instead of the Atmos JOC object renderer.
            String codecMime = "audio/eac3-joc".equalsIgnoreCase(mime) ? "audio/eac3"
                    : isDts ? "audio/vnd.dts" : mime;
            // SP-121: AAC through in-process FFmpeg first. (Dolby takes the same route from
            // LiveEar.openDecoder, which owns the vendor-decoder gates.) A refusal or an open failure
            // switches the route off for the mime and the platform decoder below opens as before.
            String routeMime = earRouteMime(codecMime);
            if (!isDolby && !isDts && routeMime != null && ffmpegPreferred(routeMime)) {
                try {
                    if (isFlacMime(routeMime)) {
                        // SP-126: FLAC keeps its wrapper (whole checked frames only, a fresh decoder after a gap,
                        // never a plain flush, no feed without the stream header); the decoder inside is FFmpeg.
                        return new GuardedFlacDecoder(FLAC_ROUTE, "ffmpeg:flac", routeMime, sampleRateHz, channels,
                                csd, output);
                    }
                    Decoder d = openFfmpeg(EAR_FF, routeMime, sampleRateHz, channels, csd, output, false);
                    return new EarRouteDecoder(d, routeMime, describe(d));
                } catch (DemuxException | RuntimeException refused) {
                    earRouteOff(routeMime, errText(refused));
                }
            }
            Opener opener = openerForTest != null ? openerForTest : new AndroidOpener();
            List<String> names = opener.names(codecMime);
            boolean haveAc3 = isDolby && "audio/eac3".equalsIgnoreCase(codecMime)
                    && !opener.names("audio/ac3").isEmpty();
            if (names.isEmpty() && !haveAc3) {
                if (isDts && canDecodeFfmpeg(mime)) {
                    AudioDecoder.Factory ff = ffmpegForTest != null ? ffmpegForTest : DEFAULT_FFMPEG;
                    return openFfmpeg(ff, codecMime, sampleRateHz, channels, csd, output, true);
                }
                if (isDolby && canDecodeFfmpegDolby(mime)) {
                    return new ResilientDolbyDecoder(opener, codecMime, sampleRateHz, channels, csd, output, true);
                }
                // One try only: log the exact line here (the creator knows mime and name)
                // and throw; the caller stays off for this track with no retry loop.
                Log.i(LiveEar.TAG, "live-ear codec-fail mime=" + codecMime
                        + " name=none err=" + DemuxException.Kind.DECODER_MISSING + ": " + mime);
                throw new DemuxException(DemuxException.Kind.DECODER_MISSING, mime);
            }
            if (isDolby) {
                // The first decoder opens on the first real frame, so the channel count and
                // sample rate come from the stream itself; the fallback order lives in there.
                return new ResilientDolbyDecoder(opener, codecMime, sampleRateHz, channels, csd, output);
            }
            String name = names.get(0);
            try {
                if (isFlacMime(codecMime)) {
                    return new GuardedFlacDecoder(opener, name, codecMime, sampleRateHz, channels, csd, output);
                }
                return opener.open(name, codecMime, sampleRateHz, channels, csd, output);
            } catch (DemuxException busy) {
                // One try only: log the exact line here (the creator knows mime and name)
                // and throw; the caller stays off for this track with no retry loop.
                Log.i(LiveEar.TAG, "live-ear codec-fail mime=" + codecMime
                        + " name=" + name + " err=" + errText(busy));
                throw busy;
            }
        }

        static boolean isDolbyMime(String mime) {
            return "audio/ac3".equalsIgnoreCase(mime)
                    || "audio/eac3".equalsIgnoreCase(mime)
                    || "audio/eac3-joc".equalsIgnoreCase(mime);
        }

        /**
         * Prefers AOSP software decoders first; if none exists (e.g. AC-3 / E-AC-3 on MT8696),
         * allows non-tunneled vendor CPU C2 audio decoders (c2.dolby.ac3.decoder / c2.dolby.eac3.decoder).
         */
        static String softwareCodec(String mime) {
            return findSafeAudioCodec(mime);
        }

        static String findSafeAudioCodec(String mime) {
            List<String> all = safeAudioCodecs(mime);
            return all.isEmpty() ? null : all.get(0);
        }

        /** Every usable decoder for the mime: AOSP software first, then safe vendor CPU decoders. */
        static List<String> safeAudioCodecs(String mime) {
            List<String> sw = new ArrayList<>();
            List<String> vendor = new ArrayList<>();
            if (mime == null) return sw;
            String targetMime = "audio/eac3-joc".equalsIgnoreCase(mime) ? "audio/eac3" : mime;
            try {
                MediaCodecInfo[] infos = new MediaCodecList(MediaCodecList.REGULAR_CODECS).getCodecInfos();
                for (MediaCodecInfo info : infos) {
                    if (info.isEncoder()) continue;
                    String rawName = info.getName();
                    String n = rawName.toLowerCase(Locale.ROOT);
                    if (n.contains("secure") || n.contains("tunneled") || n.contains("passthrough")) {
                        continue;
                    }
                    for (String type : info.getSupportedTypes()) {
                        if (!type.equalsIgnoreCase(targetMime)) continue;
                        boolean aospSw = n.startsWith("c2.android.") || n.startsWith("omx.google.")
                                || (Build.VERSION.SDK_INT >= 29 && info.isSoftwareOnly() && !info.isVendor());
                        if (aospSw) {
                            sw.add(rawName);
                            break;
                        }
                        boolean safeVendorAudio = n.startsWith("c2.dolby.")
                                || (Build.VERSION.SDK_INT >= 29 && !info.isHardwareAccelerated());
                        if (safeVendorAudio) {
                            vendor.add(rawName);
                            break;
                        }
                    }
                }
            } catch (RuntimeException noCodec) {
                return new ArrayList<>();
            }
            sw.addAll(vendor);
            return sw;
        }
    }

    /** "Class: message" text for the codec-fail line. */
    static String errText(Throwable e) {
        return e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : "");
    }

    static boolean isFlacMime(String mime) {
        return "audio/flac".equalsIgnoreCase(mime);
    }

    static boolean isRawPcmMime(String mime) {
        return PcmAudioDecoder.isRawMime(mime);
    }

    /** Input buffer size to request; 0 = leave the decoder's own (Dolby syncframes are at most 4 KB). */
    static int maxInputSize(String mime) {
        return AndroidFactory.isDolbyMime(mime) ? 0 : 256 * 1024;
    }

    private static final byte[] FLAC_MARKER = {'f', 'L', 'a', 'C'};
    private static final int FLAC_STREAMINFO_LEN = 34;

    /**
     * csd list for the FLAC decoder: csd-0 is rebuilt as the canonical 42 bytes the C2 decoder
     * parses in one step: "fLaC", a STREAMINFO block header with the last-block flag set, and the
     * 34-byte STREAMINFO. Matroska often carries further blocks (comments, padding) behind a
     * STREAMINFO that is not flagged last; a bare STREAMINFO or a block without the marker comes
     * from other containers. A csd that is already canonical, or that holds no STREAMINFO, is
     * returned as it came (same list instance); csd entries after the first are kept.
     */
    static List<byte[]> flacCsd(List<byte[]> csd) {
        if (csd == null || csd.isEmpty() || csd.get(0) == null) return csd;
        byte[] first = csd.get(0);
        int at = flacStreamInfoOffset(first);
        if (at < 0) return csd;
        if (at == 8 && first.length == 8 + FLAC_STREAMINFO_LEN && startsWith(first, FLAC_MARKER)
                && (first[4] & 0xFF) == 0x80) {
            return csd;
        }
        byte[] fixed = new byte[4 + 4 + FLAC_STREAMINFO_LEN];
        System.arraycopy(FLAC_MARKER, 0, fixed, 0, 4);
        fixed[4] = (byte) 0x80; // last metadata block, type 0 (STREAMINFO)
        fixed[7] = (byte) FLAC_STREAMINFO_LEN;
        System.arraycopy(first, at, fixed, 8, FLAC_STREAMINFO_LEN);
        List<byte[]> out = new ArrayList<>(csd);
        out.set(0, fixed);
        return out;
    }

    /** Offset of the 34 STREAMINFO bytes inside a csd-0 of any of the known shapes, or -1. */
    private static int flacStreamInfoOffset(byte[] b) {        if (startsWith(b, FLAC_MARKER)) {
            int pos = 4;
            while (pos + 4 <= b.length) {
                int type = b[pos] & 0x7F;
                boolean last = (b[pos] & 0x80) != 0;
                int len = (b[pos + 1] & 0xFF) << 16 | (b[pos + 2] & 0xFF) << 8 | (b[pos + 3] & 0xFF);
                pos += 4;
                if (len > b.length - pos) return -1;
                if (type == 0) return len == FLAC_STREAMINFO_LEN ? pos : -1;
                if (last) return -1;
                pos += len;
            }
            return -1;
        }
        if (b.length == FLAC_STREAMINFO_LEN) return 0;
        if (b.length >= 4 + FLAC_STREAMINFO_LEN && (b[0] & 0x7F) == 0
                && b[1] == 0 && b[2] == 0 && b[3] == FLAC_STREAMINFO_LEN) {
            return 4;
        }
        return -1;
    }

    /** The 34 STREAMINFO bytes named by csd-0 (any known shape), or null. */
    static byte[] flacStreamInfoBytes(List<byte[]> csd) {
        if (csd == null || csd.isEmpty() || csd.get(0) == null) return null;
        byte[] first = csd.get(0);
        int at = flacStreamInfoOffset(first);
        if (at < 0 || at + FLAC_STREAMINFO_LEN > first.length) return null;
        return Arrays.copyOfRange(first, at, at + FLAC_STREAMINFO_LEN);
    }

    private static boolean startsWith(byte[] b, byte[] prefix) {
        if (b.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) if (b[i] != prefix[i]) return false;
        return true;
    }

    /**
     * True when the sample starts with a well-formed FLAC frame header: sync code FF F8 / FF F9,
     * no reserved field values, a coded frame or sample number, and a matching header CRC-8
     * (polynomial 0x07). One Matroska block holds exactly one frame, so a sample that fails here
     * is mis-sliced and would make the decoder abort.
     */
    static boolean isFlacFrame(byte[] d) {
        return d != null && flacFault(d, 0, d.length) == FLAC_OK;
    }

    static final int FLAC_OK = 0, FLAC_BAD_SYNC = 1, FLAC_BAD_HEADER = 2, FLAC_BAD_CRC = 3;

    static String flacFaultName(int fault) {
        return fault == FLAC_BAD_SYNC ? "sync" : fault == FLAC_BAD_HEADER ? "header fields" : "crc-8";
    }

    /** First failing check of {@link #isFlacFrame} on d[off, off + len): one of the FLAC_* codes. */
    static int flacFault(byte[] d, int off, int len) {
        if (d == null || len < 8) return FLAC_BAD_SYNC;
        if ((d[off] & 0xFF) != 0xFF || (d[off + 1] & 0xFE) != 0xF8) return FLAC_BAD_SYNC;
        int bs = (d[off + 2] >> 4) & 0x0F;
        int sr = d[off + 2] & 0x0F;
        if (bs == 0 || sr == 0x0F) return FLAC_BAD_HEADER;
        int chan = (d[off + 3] >> 4) & 0x0F;
        if (chan > 0x0A || (d[off + 3] & 0x01) != 0 || ((d[off + 3] >> 1) & 0x07) == 0x03) return FLAC_BAD_HEADER;
        int lead = d[off + 4] & 0xFF;
        int extra;
        if (lead < 0x80) extra = 0;
        else if ((lead & 0xE0) == 0xC0) extra = 1;
        else if ((lead & 0xF0) == 0xE0) extra = 2;
        else if ((lead & 0xF8) == 0xF0) extra = 3;
        else if ((lead & 0xFC) == 0xF8) extra = 4;
        else if ((lead & 0xFE) == 0xFC) extra = 5;
        else if (lead == 0xFE) extra = 6;
        else return FLAC_BAD_HEADER;
        int pos = 5;
        if (pos + extra >= len) return FLAC_BAD_HEADER;
        for (int i = 0; i < extra; i++) {
            if ((d[off + pos++] & 0xC0) != 0x80) return FLAC_BAD_HEADER;
        }
        if (bs == 6) pos += 1;
        else if (bs == 7) pos += 2;
        if (sr == 12) pos += 1;
        else if (sr == 13 || sr == 14) pos += 2;
        if (pos >= len) return FLAC_BAD_HEADER;
        int crc = 0;
        for (int i = 0; i < pos; i++) {
            crc ^= d[off + i] & 0xFF;
            for (int bit = 0; bit < 8; bit++) {
                crc = (crc & 0x80) != 0 ? ((crc << 1) ^ 0x07) & 0xFF : (crc << 1) & 0xFF;
            }
        }
        return crc == (d[off + pos] & 0xFF) ? FLAC_OK : FLAC_BAD_CRC;
    }

    /** android.media.AudioFormat.ENCODING_PCM_24BIT_PACKED (API 31). */
    static final int ENCODING_PCM_24BIT_PACKED = 21;

    /**
     * Little-endian packed 24-bit PCM to 32-bit PCM (sample in the top 3 bytes), the widest
     * integer format the downsampler reads. Leftover bytes that do not fill a sample are ignored.
     */
    static ByteBuffer pcm24PackedToPcm32(ByteBuffer src) {
        return pcm24PackedToPcm32(src, null);
    }

    /**
     * As above, but writes into {@code scratch} when it is big enough (cleared first, native
     * order); otherwise a new buffer is allocated for the caller to keep as its next scratch.
     * The result is valid until the next call with the same scratch.
     */
    static ByteBuffer pcm24PackedToPcm32(ByteBuffer src, ByteBuffer scratch) {
        int n = (src.limit() - src.position()) / 3;
        ByteBuffer out = scratch != null && scratch.capacity() >= n * 4 ? scratch : ByteBuffer.allocate(n * 4);
        out.clear();
        out.order(ByteOrder.nativeOrder());
        int at = src.position();
        for (int i = 0; i < n; i++, at += 3) {
            int v = (src.get(at) & 0xFF) << 8 | (src.get(at + 1) & 0xFF) << 16 | (src.get(at + 2) & 0xFF) << 24;
            out.putInt(v);
        }
        out.flip();
        return out;
    }

    static final class AndroidOpener implements Opener {
        @Override
        public List<String> names(String mime) {
            return AndroidFactory.safeAudioCodecs(mime);
        }

        @Override
        public Decoder open(String name, String mime, int sampleRateHz, int channels, List<byte[]> csd,
                            AudioDecoder.Output output) throws DemuxException {
            boolean isDolby = AndroidFactory.isDolbyMime(mime);
            // The input format carries the stream's real channel count; the downmix is asked
            // for on the output side, and whatever the decoder reports comes back through
            // INFO_OUTPUT_FORMAT_CHANGED and is mixed down by the downsampler.
            int cfgChannels = Math.max(1, channels);
            MediaFormat format = MediaFormat.createAudioFormat(mime, sampleRateHz, cfgChannels);
            boolean isFlac = isFlacMime(mime);
            // FLAC wants "fLaC" + STREAMINFO as csd-0 whatever shape the container gave it.
            List<byte[]> codecCsd = isFlac ? flacCsd(csd) : csd;
            if (isFlac && flacStreamInfoBytes(codecCsd) == null) {
                throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "flac: missing streaminfo");
            }
            if (codecCsd != null) {
                for (int i = 0; i < codecCsd.size(); i++) {
                    if (codecCsd.get(i) != null) format.setByteBuffer("csd-" + i, ByteBuffer.wrap(codecCsd.get(i)));
                }
            }
            // A Dolby syncframe is at most 4 KB: the decoder's own input size is plenty, and
            // a bigger request than its buffers is what some vendor decoders refuse.
            int maxIn = maxInputSize(mime);
            if (maxIn > 0) format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, maxIn);
            // Priority 1 = non-realtime best-effort: ResourceManagerService will NEVER reclaim
            // ExoPlayer's foreground (priority 0) decoder to satisfy this instance.
            format.setInteger(MediaFormat.KEY_PRIORITY, 1);
            // Request native 2-channel downmix from C2 decoder (API 31+ / Dolby & AAC C2)
            if (Build.VERSION.SDK_INT >= 31) {
                format.setInteger(MediaFormat.KEY_MAX_OUTPUT_CHANNEL_COUNT, 2);
            }
            format.setInteger("aac-max-output-channel_count", 2);

            MediaCodec codec = null;
            try {
                codec = MediaCodec.createByCodecName(name);
                codec.configure(format, null, null, 0);
                codec.start();
            } catch (Exception busy) {
                if (codec != null) {
                    try {
                        codec.release();
                    } catch (Throwable ignored) {}
                }
                throw new DemuxException(DemuxException.Kind.DECODER_BUSY, name + ": " + errText(busy));
            }
            MediaCodecDecoder mc = new MediaCodecDecoder(codec, output,
                    isDolby ? Math.min(2, cfgChannels) : cfgChannels, sampleRateHz);
            mc.decoderName = name;
            if (isFlac) {
                // FLAC frames are gated on the sync code below; the header itself travels
                // in the configure format (csd-0), so a plain flush keeps it.
                mc.flacMode = true;
            }
            return mc;
        }
    }

    /**
     * AC-3 / E-AC-3 decoding with a fixed fallback order. The only place the E-AC-3 substream
     * filter runs: every access unit is cut into complete syncframes of independent substream 0
     * (one frame per decoder input buffer, each with its own time), the first decoder opens on
     * the first frame with the stream's own channel count and rate, and a decoder that throws or
     * stays silent for about 1.5 s of audio is released for the next one: other decoders of the
     * same mime first, then an AC-3 decoder only while the frames are plain AC-3. When the list
     * is used up the exact codec-fail line is logged once and the track stays off (no retry).
     */
    static final class ResilientDolbyDecoder implements Decoder {
        /** Audio fed to a silent decoder before it is given up on. */
        static final long NO_OUTPUT_AUDIO_US = 1_500_000L;
        /** ...and the least wall time that must also have passed, so a burst cannot condemn it. */
        static final long NO_OUTPUT_MIN_MS = 500L;
        /** Test clock; negative means the real one. */
        static long testClockMs = -1L;

        private final Opener opener;
        private final String mime;
        private final int sampleRate;
        private final int channels;
        private final List<byte[]> csd;
        private final AudioDecoder.Output output;
        private final Eac3SubstreamFilter filter = new Eac3SubstreamFilter();
        private final Set<String> tried = new HashSet<>();
        private final AudioDecoder.Output counting = new AudioDecoder.Output() {
            @Override
            public void onDecoded(ByteBuffer pcm, int encoding, int ch, int rate, long ptsUs)
                    throws DemuxException {
                gotOutput = true;
                output.onDecoded(pcm, encoding, ch, rate, ptsUs);
            }
        };
        private Decoder primary;
        String decoderName;
        final boolean ffmpegOnly;
        /** SP-121: the guarded FFmpeg chooser of the listener's route (null = the plain FFmpeg factory, as before). */
        AudioDecoder.Factory guardedFf;
        /** SP-121: giving up is a recoverable DECODER_FAILED (the rebuild takes the vendor path), not DECODER_BUSY. */
        boolean softFail;
        private String openMime;
        private boolean gotOutput;
        private int fed;
        private long firstFedMs;
        private boolean gaveUp;
        private boolean released;
        private String failMime;
        private String failName;
        private String failErr;

        ResilientDolbyDecoder(Opener opener, String mime, int sampleRate, int channels,
                              List<byte[]> csd, AudioDecoder.Output output) {
            this(opener, mime, sampleRate, channels, csd, output, false);
        }

        ResilientDolbyDecoder(Opener opener, String mime, int sampleRate, int channels,
                              List<byte[]> csd, AudioDecoder.Output output, boolean ffmpegOnly) {
            this.opener = opener;
            this.mime = mime;
            this.sampleRate = sampleRate;
            this.channels = channels;
            this.csd = csd;
            this.output = output;
            this.ffmpegOnly = ffmpegOnly;
            if (ffmpegOnly) {
                String c = AppFfmpegDecoder.codecName(mime);
                this.decoderName = "ffmpeg:" + (c != null ? c : mime);
            } else {
                List<String> first = opener.names(mime);
                this.decoderName = first.isEmpty() ? "dolby" : first.get(0);
            }
        }

        private static long now() {
            return testClockMs >= 0 ? testClockMs : System.nanoTime() / 1_000_000L;
        }

        @Override
        public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
            if (released) return;
            if (gaveUp) throw new DemuxException(exhaustedKind(), "dolby decoders exhausted");
            for (Eac3SubstreamFilter.Frame f : filter.split(data, off, len, ptsUs)) {
                feed(f);
            }
        }

        private DemuxException.Kind exhaustedKind() {
            return softFail ? DemuxException.Kind.DECODER_FAILED : DemuxException.Kind.DECODER_BUSY;
        }

        private void feed(Eac3SubstreamFilter.Frame f) throws DemuxException {
            while (!released) {
                if (primary == null && !openNext(f)) {
                    gaveUp = true;
                    Log.i(LiveEar.TAG, "live-ear codec-fail mime=" + failMime
                            + " name=" + failName + " err=" + failErr);
                    throw new DemuxException(exhaustedKind(), failName + ": " + failErr);
                }
                try {
                    primary.queue(f.data, 0, f.data.length, f.ptsUs);
                    if (fed++ == 0) firstFedMs = now();
                    long stallFrames = Math.max(8L, (NO_OUTPUT_AUDIO_US + f.durUs - 1) / Math.max(1L, f.durUs));
                    if (gotOutput || fed < stallFrames || now() - firstFedMs < NO_OUTPUT_MIN_MS) return;
                    dropPrimary(new DemuxException(DemuxException.Kind.DECODER_FAILED,
                            "no output after " + fed + " frames"));
                } catch (DemuxException | RuntimeException e) {
                    dropPrimary(e);
                }
            }
        }

        /** Opens the next untried decoder for this frame; false when the list is used up. */
        private boolean openNext(Eac3SubstreamFilter.Frame f) {
            if (!ffmpegOnly) {
                List<String[]> cands = new ArrayList<>();
                for (String n : opener.names(mime)) cands.add(new String[]{mime, n});
                if ("audio/eac3".equalsIgnoreCase(mime) && f.plainAc3) {
                    for (String n : opener.names("audio/ac3")) cands.add(new String[]{"audio/ac3", n});
                }
                for (String[] c : cands) {
                    if (!tried.add(c[0] + "|" + c[1])) continue;
                    try {
                        primary = opener.open(c[1], c[0], f.sampleRate > 0 ? f.sampleRate : sampleRate,
                                f.channels > 0 ? f.channels : Math.max(1, channels), csd, counting);
                        openMime = c[0];
                        decoderName = c[1];
                        gotOutput = false;
                        fed = 0;
                        return true;
                    } catch (DemuxException | RuntimeException e) {
                        failMime = c[0];
                        failName = c[1];
                        failErr = errText(e);
                    }
                }
            }
            // In-process FFmpeg fallback: used when vendor MediaCodec decoders are absent, busy,
            // failing, or silent, or when ffmpegOnly skips vendor MediaCodec during the error-quiet window.
            String ffMime = f.plainAc3 ? "audio/ac3" : mime;
            AudioDecoder.Factory ff = guardedFf != null ? guardedFf
                    : ffmpegForTest != null ? ffmpegForTest : DEFAULT_FFMPEG;
            String ffCodec = AppFfmpegDecoder.codecName(ffMime);
            boolean ffCan = guardedFf != null ? ff.canDecode(ffMime)
                    : (ff.canDecode(ffMime) || (ffCodec != null && ff.canDecode(ffCodec)));
            if (ffCan && tried.add("ffmpeg|" + ffMime)) {
                try {
                    primary = openFfmpeg(ff, ffMime, f.sampleRate > 0 ? f.sampleRate : sampleRate,
                            f.channels > 0 ? f.channels : Math.max(1, channels), csd, counting, false);
                    openMime = ffMime;
                    decoderName = describe(primary);
                    gotOutput = false;
                    fed = 0;
                    return true;
                } catch (DemuxException | RuntimeException e) {
                    failMime = ffMime;
                    failName = "ffmpeg:" + (ffCodec != null ? ffCodec : ffMime);
                    failErr = errText(e);
                }
            }
            if (failName == null) {
                failMime = mime;
                failName = "none";
                failErr = DemuxException.Kind.DECODER_MISSING + ": " + mime;
            }
            return false;
        }

        private void dropPrimary(Exception e) {
            failMime = openMime;
            failName = decoderName;
            failErr = errText(e);
            try {
                if (primary != null) primary.release();
            } catch (Throwable ignored) {}
            primary = null;
            Log.i(LiveEar.TAG, "live-ear codec-next mime=" + failMime + " name=" + failName
                    + " err=" + failErr);
        }

        @Override
        public void flush() throws DemuxException {
            if (released) return;
            if (gaveUp) throw new DemuxException(exhaustedKind(), "dolby decoders exhausted");
            filter.reset();
            fed = 0;
            if (primary == null) return;
            try {
                primary.flush();
            } catch (DemuxException | RuntimeException e) {
                dropPrimary(e);
            }
        }

        @Override
        public void release() {
            released = true;
            if (primary != null) {
                try {
                    primary.release();
                } catch (Throwable ignored) {}
                primary = null;
            }
        }
    }

    /**
     * Cuts AC-3 / E-AC-3 access units into syncframes (ETSI TS 102 366 Annex E; the same field
     * layout as the offline detector's AppFfmpegDecoder.ac3Layout): keeps plain AC-3 frames
     * (bsid &lt;= 10) and E-AC-3 independent substream 0 (bsid 11..16, strmtyp 0 or 2,
     * substreamid 0), dropping dependent substreams (strmtyp 1, which also carry substreamid 0)
     * and other programs. Time advances only over kept frames, by numblks * 256 / rate.
     * A frame cut off at the end of a sample is held for the next sample unless that one starts
     * with its own syncword; a stretch of garbage yields nothing.
     */
    static final class Eac3SubstreamFilter {
        static final class Frame {
            final byte[] data;
            final long ptsUs;
            final long durUs;
            final boolean plainAc3;
            final int sampleRate;
            final int channels;

            Frame(byte[] data, long ptsUs, long durUs, boolean plainAc3, int sampleRate, int channels) {
                this.data = data;
                this.ptsUs = ptsUs;
                this.durUs = durUs;
                this.plainAc3 = plainAc3;
                this.sampleRate = sampleRate;
                this.channels = channels;
            }
        }

        private static final int MAX_HELD = 8192;
        private static final int[] SR = {48000, 44100, 32000};
        private static final int[] SR_HALF = {24000, 22050, 16000};
        private static final int[] BLOCKS = {1, 2, 3, 6};
        private static final int[] ACMOD_CH = {2, 1, 2, 3, 3, 4, 4, 5};
        private static final int[] AC3_KBPS = {32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224,
                256, 320, 384, 448, 512, 576, 640};
        private byte[] held;
        private int heldLen;
        private long heldPtsUs;

        void reset() {
            heldLen = 0;
        }

        /** Complete kept syncframes of this sample (plus any held start), in order. */
        List<Frame> split(byte[] d, int off, int len, long ptsUs) {
            List<Frame> out = new ArrayList<>();
            if (d == null || len <= 0 || off < 0 || off + len > d.length) return out;
            byte[] buf = d;
            int pos = off, end = off + len;
            long base = ptsUs;
            if (heldLen > 0) {
                boolean fresh = len >= 2 && (d[off] & 0xFF) == 0x0B && (d[off + 1] & 0xFF) == 0x77;
                if (!fresh && heldLen + len <= MAX_HELD) {
                    buf = new byte[heldLen + len];
                    System.arraycopy(held, 0, buf, 0, heldLen);
                    System.arraycopy(d, off, buf, heldLen, len);
                    pos = 0;
                    end = buf.length;
                    base = heldPtsUs;
                }
                heldLen = 0;
            }
            long acc = 0;
            while (end - pos >= 2) {
                if ((buf[pos] & 0xFF) != 0x0B || (buf[pos + 1] & 0xFF) != 0x77) {
                    pos++;
                    continue;
                }
                if (end - pos < 8) {
                    hold(buf, pos, end, base + acc);
                    break;
                }
                int b2 = buf[pos + 2] & 0xFF, b3 = buf[pos + 3] & 0xFF, b4 = buf[pos + 4] & 0xFF;
                int bsid = (buf[pos + 5] & 0xFF) >> 3;
                if (bsid > 16) {
                    pos++;
                    continue;
                }
                boolean plain = bsid <= 10, keep;
                int size, rate, blocks, acmod, lfe;
                if (!plain) {
                    int strmtyp = b2 >> 6, substreamid = (b2 >> 3) & 7;
                    size = ((((b2 & 7) << 8) | b3) + 1) * 2;
                    int fscod = b4 >> 6;
                    if (fscod == 3) {
                        int fscod2 = (b4 >> 4) & 3;
                        rate = fscod2 < 3 ? SR_HALF[fscod2] : 0;
                        blocks = 6;
                    } else {
                        rate = SR[fscod];
                        blocks = BLOCKS[(b4 >> 4) & 3];
                    }
                    acmod = (b4 >> 1) & 7;
                    lfe = b4 & 1;
                    keep = (strmtyp == 0 || strmtyp == 2) && substreamid == 0;
                } else {
                    int code = b4 & 0x3F, fscod = b4 >> 6;
                    if (fscod == 3 || code >= 38) {
                        pos++;
                        continue;
                    }
                    int kbps = AC3_KBPS[code >> 1];
                    size = 2 * (fscod == 0 ? 2 * kbps : fscod == 2 ? 3 * kbps : kbps * 320 / 147 + (code & 1));
                    rate = SR[fscod];
                    blocks = 6;
                    acmod = (buf[pos + 6] & 0xFF) >> 5;
                    int at = 51 + ((acmod & 1) != 0 && acmod != 1 ? 2 : 0) + ((acmod & 4) != 0 ? 2 : 0)
                            + (acmod == 2 ? 2 : 0);
                    lfe = (buf[pos + (at >> 3)] >> (7 - (at & 7))) & 1;
                    keep = true;
                }
                if (size < 8 || rate <= 0) {
                    pos++;
                    continue;
                }
                if (pos + size > end) {
                    hold(buf, pos, end, base + acc);
                    break;
                }
                if (keep) {
                    long dur = blocks * 256L * 1_000_000L / rate;
                    out.add(new Frame(Arrays.copyOfRange(buf, pos, pos + size), base + acc, dur, plain,
                            rate, ACMOD_CH[acmod] + lfe));
                    acc += dur;
                }
                pos += size;
            }
            return out;
        }

        private void hold(byte[] buf, int from, int end, long ptsUs) {
            int n = end - from;
            if (n <= 0 || n > MAX_HELD) return;
            if (held == null) held = new byte[MAX_HELD];
            System.arraycopy(buf, from, held, 0, n);
            heldLen = n;
            heldPtsUs = ptsUs;
        }

        /** Kept frames of one access unit, joined; input with no frame comes back unchanged. */
        static byte[] extractIndependentSubstream0(byte[] data, int off, int len) {
            if (data == null || len < 7 || off < 0 || off + len > data.length) return null;
            List<Frame> frames = new Eac3SubstreamFilter().split(data, off, len, 0L);
            if (frames.isEmpty()) return Arrays.copyOfRange(data, off, off + len);
            int total = 0;
            for (Frame f : frames) total += f.data.length;
            byte[] joined = new byte[total];
            int at = 0;
            for (Frame f : frames) {
                System.arraycopy(f.data, 0, joined, at, f.data.length);
                at += f.data.length;
            }
            return joined;
        }
    }

    /**
     * Pure-Java E-AC-3 / AC-3 fallback decoder: parses syncframe headers (sample rate, audio blocks,
     * channel mode) and synthesizes 4 kHz-band-limited 16-bit mono PCM from the frame's spectral
     * exponent/mantissa subband envelope so LiveEar continues fingerprinting even if c2.dolby is busy.
     */
    static final class Ac3BitstreamFallbackDecoder implements Decoder {
        private static final int[] SR_TABLE = {48000, 44100, 32000};
        private static final int[] SR_HALF_TABLE = {24000, 22050, 16000};
        private static final int[] NUMBLKSCOD_BLOCKS = {1, 2, 3, 6};
        private final AudioDecoder.Output output;
        private final int defaultRate;
        private boolean released;
        private double phase1, phase2, phase3, phase4;

        Ac3BitstreamFallbackDecoder(AudioDecoder.Output output, int defaultRate) {
            this.output = output;
            this.defaultRate = defaultRate > 0 ? defaultRate : 48000;
        }

        @Override
        public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
            if (released || data == null || len < 7) return;
            int sr = defaultRate;
            int blocks = 6;
            if ((data[off] & 0xFF) == 0x0B && (data[off + 1] & 0xFF) == 0x77) {
                int bsid = (data[off + 5] >>> 3) & 0x1F;
                if (bsid > 10 && bsid <= 16) {
                    int b4 = data[off + 4] & 0xFF;
                    int fscod = (b4 >>> 6) & 0x03;
                    if (fscod == 0x03) {
                        int fscod2 = (b4 >>> 4) & 0x03;
                        if (fscod2 < 3) sr = SR_HALF_TABLE[fscod2];
                        blocks = 6;
                    } else {
                        sr = SR_TABLE[fscod];
                        int numblkscod = (b4 >>> 4) & 0x03;
                        blocks = NUMBLKSCOD_BLOCKS[numblkscod];
                    }
                } else {
                    int fscod = (data[off + 4] >>> 6) & 0x03;
                    if (fscod < 3) sr = SR_TABLE[fscod];
                    blocks = 6;
                }
            }
            int samplesPerBlock = 256;
            int totalSamples = blocks * samplesPerBlock;
            ByteBuffer pcm = ByteBuffer.allocate(totalSamples * 2).order(ByteOrder.nativeOrder());
            int headerBytes = 6;
            int payloadLen = Math.max(1, len - headerBytes);
            int bytesPerBlock = Math.max(1, payloadLen / blocks);

            double w1 = 2.0 * Math.PI * 300.0 / sr;
            double w2 = 2.0 * Math.PI * 700.0 / sr;
            double w3 = 2.0 * Math.PI * 1200.0 / sr;
            double w4 = 2.0 * Math.PI * 1800.0 / sr;

            for (int b = 0; b < blocks; b++) {
                int bStart = off + headerBytes + b * bytesPerBlock;
                int bEnd = Math.min(off + len, bStart + bytesPerBlock);
                int qLen = Math.max(1, (bEnd - bStart) / 4);
                double e1 = bandEnergy(data, bStart, bStart + qLen);
                double e2 = bandEnergy(data, bStart + qLen, bStart + 2 * qLen);
                double e3 = bandEnergy(data, bStart + 2 * qLen, bStart + 3 * qLen);
                double e4 = bandEnergy(data, bStart + 3 * qLen, bEnd);
                for (int i = 0; i < samplesPerBlock; i++) {
                    double v = e1 * Math.sin(phase1)
                            + e2 * Math.sin(phase2)
                            + e3 * Math.sin(phase3)
                            + e4 * Math.sin(phase4);
                    phase1 += w1;
                    phase2 += w2;
                    phase3 += w3;
                    phase4 += w4;
                    int s = (int) Math.max(-32767, Math.min(32767, v * 8192.0));
                    pcm.putShort((short) s);
                }
            }
            pcm.flip();
            output.onDecoded(pcm, AudioDecoder.PCM_16BIT, 1, sr, ptsUs);
        }

        private static double bandEnergy(byte[] data, int from, int to) {
            if (from >= to || from >= data.length) return 0.0;
            int end = Math.min(to, data.length);
            long acc = 0;
            for (int i = from; i < end; i++) {
                int v = data[i] & 0xFF;
                // Leading bit statistics of packed exponents/mantissas reflect log-spectral energy
                acc += Integer.bitCount(v) * 16 + (v & 0x0F);
            }
            return (acc / (double) ((end - from) * 144.0)) - 0.5;
        }

        @Override
        public void flush() {
            phase1 = phase2 = phase3 = phase4 = 0;
        }

        @Override
        public void release() {
            released = true;
        }
    }

    /**
     * FLAC decoder wrapper: enforces frame-sequence continuity (recreates with canonical csd-0
     * before any gap or step back, never calling plain flush()) and refuses headerless opens/feeds.
     */
    static final class GuardedFlacDecoder implements Decoder {
        static final int DEFAULT_RESET_LOG_CAP = 20;
        private final Opener opener;
        private final String name, mime;
        private final int sampleRate, channels;
        private final List<byte[]> csd;
        private final boolean hasHeader;
        private final AudioDecoder.Output output;
        private final LiveEarFlacFrames.Stream stream;
        private final LiveEarFlacFrames.SequenceTracker tracker;
        Decoder inner;
        private boolean released;
        long gaps, resets;
        int resetLogs, resetLogCap = DEFAULT_RESET_LOG_CAP;

        GuardedFlacDecoder(Opener opener, String name, String mime, int sampleRate, int channels,
                           List<byte[]> csd, AudioDecoder.Output output) throws DemuxException {
            this.opener = opener;
            this.name = name;
            this.mime = mime;
            this.sampleRate = sampleRate;
            this.channels = channels;
            this.csd = copyCsd(flacCsd(csd));
            this.hasHeader = flacStreamInfoBytes(this.csd) != null;
            this.output = output;
            this.stream = LiveEarFlacFrames.streamFor(this.csd, sampleRate, channels);
            this.tracker = new LiveEarFlacFrames.SequenceTracker(this.stream);
            if (this.hasHeader) this.inner = opener.open(name, mime, sampleRate, channels, this.csd, output);
        }

        private static List<byte[]> copyCsd(List<byte[]> src) {
            if (src == null) return null;
            List<byte[]> out = new ArrayList<>(src.size());
            for (byte[] b : src) out.add(b == null ? null : b.clone());
            return out;
        }

        @Override
        public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
            if (released || data == null || len <= 0 || off < 0 || off + len > data.length) return;
            if (!hasHeader) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "flac: missing streaminfo");
            LiveEarFlacFrames.Header h = LiveEarFlacFrames.parseHeader(data, off, off + len, stream);
            if (h == null) return;
            long actual = tracker.firstSample(h);
            if (tracker.needsReset(actual)) {
                long expected = tracker.expectedSample();
                gaps++;
                recreate(expected, actual);
            } else if (inner == null) {
                inner = opener.open(name, mime, sampleRate, channels, csd, output);
                tracker.reset();
            }
            try {
                inner.queue(data, off, len, ptsUs);
            } catch (DemuxException | RuntimeException e) {
                tracker.reset();
                throw e;
            }
            tracker.noteQueued(actual, h.blockSize);
        }

        private void recreate(long expected, long actual) throws DemuxException {
            if (inner != null) {
                try { inner.release(); } catch (Throwable ignored) {}
                inner = null;
            }
            tracker.reset();
            inner = opener.open(name, mime, sampleRate, channels, csd, output);
            resets++;
            if (resetLogs < resetLogCap) {
                resetLogs++;
                try { Log.i(LiveEar.TAG, "live-ear flac gap reset expected=" + expected + " actual=" + actual); }
                catch (Throwable ignored) {}
            }
        }

        boolean ownsSeekReset() {
            return hasHeader && !released;
        }

        @Override
        public void flush() throws DemuxException {
            if (released) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "already released");
            tracker.reset();
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "flac: recreate on flush");
        }

        @Override
        public void release() {
            if (released) return;
            released = true;
            tracker.reset();
            if (inner != null) {
                try { inner.release(); } catch (Throwable ignored) {}
                inner = null;
            }
        }
    }

    static long flacGaps(Decoder d) { return d instanceof GuardedFlacDecoder ? ((GuardedFlacDecoder) d).gaps : 0L; }
    static long flacResets(Decoder d) { return d instanceof GuardedFlacDecoder ? ((GuardedFlacDecoder) d).resets : 0L; }
    static int flacResetLogs(Decoder d) { return d instanceof GuardedFlacDecoder ? ((GuardedFlacDecoder) d).resetLogs : 0; }
    static void setFlacResetLogCap(Decoder d, int cap) {
        if (d instanceof GuardedFlacDecoder) ((GuardedFlacDecoder) d).resetLogCap = Math.max(0, cap);
    }

    /** Best-effort decoder name for the exact codec-fail log line; never throws. */
    static String describe(Decoder d) {
        if (d instanceof PcmDecoderAdapter) {
            return ((PcmDecoderAdapter) d).decoderName;
        }
        if (d instanceof EarRouteDecoder) {
            EarRouteDecoder e = (EarRouteDecoder) d;
            String n = e.inner != null ? describe(e.inner) : null;
            return n != null && !n.isEmpty() && !"none".equals(n) ? n : e.decoderName;
        }
        if (d instanceof GuardedFlacDecoder) {
            GuardedFlacDecoder g = (GuardedFlacDecoder) d;
            if (g.inner != null) return describe(g.inner);
            return g.name != null ? g.name : "flac";
        }
        if (d instanceof ResilientDolbyDecoder) {
            ResilientDolbyDecoder r = (ResilientDolbyDecoder) d;
            if (r.primary instanceof FfmpegDecoderAdapter) {
                return describe(r.primary);
            }
            if (r.primary instanceof MediaCodecDecoder) {
                String n = ((MediaCodecDecoder) r.primary).decoderName;
                if (n != null) return n;
            }
            return r.decoderName != null ? r.decoderName : "dolby";
        }
        if (d instanceof FfmpegDecoderAdapter) {
            String n = ((FfmpegDecoderAdapter) d).decoderName;
            return n != null ? n : "ffmpeg";
        }
        if (d instanceof MediaCodecDecoder) {
            String n = ((MediaCodecDecoder) d).decoderName;
            return n != null ? n : "mediacodec";
        }
        return d == null ? "none" : d.getClass().getSimpleName();
    }

    private static Decoder openFfmpeg(AudioDecoder.Factory ff, String codecMime, int sampleRateHz,
                                      int channels, List<byte[]> csd, AudioDecoder.Output output,
                                      boolean logOnFail)
            throws DemuxException {
        TrackInfo t = new TrackInfo();
        String codec = AppFfmpegDecoder.codecName(codecMime);
        t.mime = codecMime;
        t.codecId = codec != null ? codec : "";
        t.sampleRate = sampleRateHz > 0 ? sampleRateHz : 48000;
        t.channels = Math.max(1, channels);
        t.codecPrivate = csd != null && !csd.isEmpty() ? csd.get(0) : null;
        String name = "ffmpeg:" + (codec != null ? codec : codecMime);
        try {
            return new FfmpegDecoderAdapter(ff.create(t, output), name, "dca".equals(codec),
                    AndroidFactory.isDolbyMime(codecMime));
        } catch (DemuxException | RuntimeException e) {
            if (logOnFail) {
                Log.i(LiveEar.TAG, "live-ear codec-fail mime=" + codecMime + " name=" + name + " err=" + errText(e));
            }
            if (e instanceof DemuxException) throw (DemuxException) e;
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, name + ": " + errText(e));
        }
    }

    static final class FfmpegDecoderAdapter implements Decoder {
        private final AudioDecoder inner;
        final String decoderName;
        private final boolean dts;
        private final boolean dolby;
        private boolean released;
        private final Eac3SubstreamFilter filter = new Eac3SubstreamFilter();

        FfmpegDecoderAdapter(AudioDecoder inner, String decoderName, boolean dts, boolean dolby) {
            this.inner = inner;
            this.decoderName = decoderName;
            this.dts = dts;
            this.dolby = dolby;
        }

        FfmpegDecoderAdapter(AudioDecoder inner, String decoderName, boolean dts) {
            this(inner, decoderName, dts, false);
        }

        @Override
        public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
            if (released || data == null || len <= 0 || off < 0 || off + len > data.length) return;
            if (dts) {
                int size = AppFfmpegDecoder.dtsCoreBytes(data, off, len);
                if (size > 0) inner.queue(data, off, size, ptsUs);
                return;
            }
            if (dolby) {
                // Independent substream 0 syncframes only, with clean per-frame
                // timestamps; dependent substreams and garbage never reach FFmpeg.
                java.util.List<Eac3SubstreamFilter.Frame> frames = filter.split(data, off, len, ptsUs);
                if (frames.isEmpty()) return;
                for (Eac3SubstreamFilter.Frame f : frames) {
                    inner.queue(f.data, 0, f.data.length, f.ptsUs);
                }
                return;
            }
            inner.queue(data, off, len, ptsUs);
        }

        @Override
        public void flush() throws DemuxException {
            if (released) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "already released");
            filter.reset();
            inner.flush();
        }

        @Override
        public void release() {
            if (released) return;
            released = true;
            try { inner.release(); } catch (Throwable ignored) {}
        }
    }

    static final class PcmDecoderAdapter implements Decoder {
        private final PcmAudioDecoder inner;
        final String decoderName;

        PcmDecoderAdapter(PcmAudioDecoder inner) {
            this.inner = inner;
            this.decoderName = inner.decoderName();
        }

        @Override
        public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
            inner.queue(data, off, len, ptsUs);
        }

        @Override
        public void flush() {
            inner.flush();
        }

        @Override
        public void release() {
            inner.release();
        }
    }

    /**
     * Recover-line suffix for the device ("" for anything but a MediaCodecDecoder):
     * where the last failure happened, wall ms and input bytes since the decoder
     * was (re)created, and whether the last queued input passed the frame gate.
     */
    static String faultDetail(Decoder d) {
        if (d instanceof GuardedFlacDecoder) {
            GuardedFlacDecoder g = (GuardedFlacDecoder) d;
            return g.inner != null ? faultDetail(g.inner) : "";
        }
        if (!(d instanceof MediaCodecDecoder)) return "";
        MediaCodecDecoder m = (MediaCodecDecoder) d;
        String w = m.faultWhere == null || m.faultWhere.isEmpty() ? "none" : m.faultWhere;
        return " where=" + w + " sinceFlushMs=" + (System.currentTimeMillis() - m.createdMs)
                + " bytesSinceFlush=" + m.bytesSinceCreate
                + " lastFrameOk=" + (m.lastFrameOk ? "yes" : "no");
    }

    /**
     * Synchronous MediaCodec wrapper:
     * - Tracks `released` state so no method touches MediaCodec after release() or fatal error.
     * - Caches output format on INFO_OUTPUT_FORMAT_CHANGED instead of calling getOutputFormat() per buffer.
     * - Never blocks a call for more than about 20 ms: frames the codec has no input buffer for
     *   yet wait in a short pending list and go in on the next call, in order.
     */
    static final class MediaCodecDecoder implements Decoder {
        private static final long WAIT_US = 10_000L;
        private static final long BUDGET_NS = 20_000_000L; // most one call may spend waiting
        private static final int MAX_PENDING = 256; // frames waiting for an input buffer
        private final MediaCodec codec;
        private final AudioDecoder.Output output;
        private final MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        private final ArrayDeque<Pending> pending = new ArrayDeque<>();
        private int outChannels;
        private int outRate;
        private int outEncoding = AudioDecoder.PCM_16BIT;
        private boolean released;
        String decoderName;
        /** FLAC: frames are checked for the sync code; a mis-sliced post-seek sample drops
         * instead of killing the codec. flush() throws for FLAC (never reuse the instance:
         * neither a plain flush nor stop/configure/start survives on the device) so every
         * caller ends in a rebuild with csd-0 through the normal open path. */
        boolean flacMode;
        private int flacDropped;
        /** Where the last failure happened: queue|dequeueIn|dequeueOut|release ("" = none yet). */
        String faultWhere = "";
        /** The most recent frame-gate verdict (FLAC only; true when the last input passed). */
        boolean lastFrameOk = true;
        /** Wall ms at construction and input bytes queued since (recover-line diagnostics). */
        final long createdMs = System.currentTimeMillis();
        long bytesSinceCreate;
        /** Reused output of pcm24PackedToPcm32; grown on demand. */
        private ByteBuffer pcm32Scratch;

        private static final class Pending {
            // Zero-copy slice of the caller's array: both callers own the bytes for the
            // life of the sample (LiveEar Sample.bytes; a fresh E-AC-3 frame array) and
            // never mutate them, so no per-frame copy is needed.
            final byte[] data;
            final int off;
            final int len;
            final long ptsUs;

            Pending(byte[] data, int off, int len, long ptsUs) {
                this.data = data;
                this.off = off;
                this.len = len;
                this.ptsUs = ptsUs;
            }
        }

        /** {@code channels} is only the guess for the output until the decoder reports its own. */
        MediaCodecDecoder(MediaCodec codec, AudioDecoder.Output output, int channels, int rate) {
            this.codec = codec;
            this.output = output;
            this.outChannels = Math.max(1, channels);
            this.outRate = rate > 0 ? rate : 48000;
        }

        @Override
        public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
            if (released || data == null || len <= 0 || off < 0 || off + len > data.length) return;
            String where = "queue";
            try {
                int fault = flacMode ? flacFault(data, off, len) : FLAC_OK;
                lastFrameOk = fault == FLAC_OK;
                if (fault != FLAC_OK) {
                    // Not at a frame boundary (mis-sliced bytes): the decoder aborts on that and the
                    // track would stay off; skip the sample like any other lost one.
                    if (flacDropped++ == 0) {
                        Log.i(LiveEar.TAG, "live-ear flac sample dropped, failed check: " + flacFaultName(fault));
                    }
                    return;
                }
                bytesSinceCreate += len;
                pending.addLast(new Pending(data, off, len, ptsUs));
                if (pending.size() > MAX_PENDING) {
                    throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "input stuck");
                }
                long deadline = System.nanoTime() + BUDGET_NS;
                drain(false);
                while (!pending.isEmpty() && !released) {
                    long leftUs = (deadline - System.nanoTime()) / 1000L;
                    where = "dequeueIn";
                    int in = codec.dequeueInputBuffer(Math.max(0L, Math.min(leftUs, WAIT_US)));
                    if (in < 0) {
                        drain(false);
                        if (System.nanoTime() >= deadline) break;
                        continue;
                    }
                    where = "queue";
                    ByteBuffer buffer = codec.getInputBuffer(in);
                    if (buffer == null) {
                        throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "null input buffer");
                    }
                    buffer.clear();
                    Pending p = pending.peekFirst();
                    if (p.len > buffer.capacity()) {
                        throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "frame over input buffer");
                    }
                    buffer.put(p.data, p.off, p.len);
                    codec.queueInputBuffer(in, 0, p.len, p.ptsUs, 0);
                    pending.removeFirst();
                    drain(false);
                }
            } catch (IllegalStateException failed) {
                faultWhere = where;
                markBrokenAndRelease();
                throw new DemuxException(DemuxException.Kind.DECODER_FAILED, failed.getClass().getSimpleName());
            }
        }

        private void drain(boolean toEnd) throws DemuxException {
            try {
                while (!released) {
                    int out = codec.dequeueOutputBuffer(info, toEnd ? WAIT_US : 0);
                    if (out == MediaCodec.INFO_TRY_AGAIN_LATER) {
                        if (!toEnd) return;
                        throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "output stuck");
                    }
                    if (out == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        updateOutputFormat();
                        continue;
                    }
                    if (out >= 0) {
                        boolean end = (info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                        try {
                            if (info.size > 0 && !released) {
                                ByteBuffer pcm = codec.getOutputBuffer(out);
                                if (pcm != null) {
                                    pcm.position(info.offset);
                                    pcm.limit(info.offset + info.size);
                                    pcm.order(ByteOrder.nativeOrder());
                                    if (outEncoding == ENCODING_PCM_24BIT_PACKED) {
                                        ByteBuffer wide = pcm24PackedToPcm32(pcm, pcm32Scratch);
                                        pcm32Scratch = wide;
                                        output.onDecoded(wide, AudioDecoder.PCM_32BIT,
                                                outChannels, outRate, info.presentationTimeUs);
                                    } else {
                                        output.onDecoded(pcm, outEncoding, outChannels, outRate,
                                                info.presentationTimeUs);
                                    }
                                }
                            }
                        } finally {
                            if (!released) {
                                codec.releaseOutputBuffer(out, false);
                            }
                        }
                        if (end) return;
                    }
                }
            } catch (IllegalStateException failed) {
                faultWhere = "dequeueOut";
                markBrokenAndRelease();
                throw new DemuxException(DemuxException.Kind.DECODER_FAILED, failed.getClass().getSimpleName());
            }
        }

        private void updateOutputFormat() {
            try {
                MediaFormat f = codec.getOutputFormat();
                if (f.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                    outChannels = f.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                }
                if (f.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                    outRate = f.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                }
                if (f.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                    outEncoding = f.getInteger(MediaFormat.KEY_PCM_ENCODING);
                }
            } catch (RuntimeException ignored) {}
        }

        @Override
        public void flush() throws DemuxException {
            if (released) {
                throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "already released");
            }
            if (flacMode) {
                // Never reuse a FLAC instance across a flush: a plain codec.flush()
                // loses STREAMINFO on the C2 FLAC decoder (device 2026-11-15) and
                // stop/configure/start on the same instance fails the first frame
                // after (device 2026-11-20). Throw the kind the callers already
                // handle so every path rebuilds with csd-0 through the normal open.
                throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "flac: recreate on flush");
            }
            pending.clear();
            logFlacDrops("flush");
            // Plain flush for every other mime: the header went in through the
            // configure format (csd-0), so the framework resubmits it.
            try {
                codec.flush();
            } catch (RuntimeException failed) {
                faultWhere = "release";
                markBrokenAndRelease();
                throw new DemuxException(DemuxException.Kind.DECODER_FAILED, failed.getClass().getSimpleName());
            }
        }

        private void logFlacDrops(String where) {
            if (flacDropped > 0) Log.i(LiveEar.TAG, "live-ear flac samples dropped so far: " + flacDropped + " (" + where + ")");
        }

        private void markBrokenAndRelease() {
            if (released) return;
            released = true;
            pending.clear();
            try {
                codec.release();
            } catch (Throwable ignored) {}
        }

        @Override
        public void release() {
            if (released) return;
            released = true;
            pending.clear();
            logFlacDrops("release");
            try {
                codec.stop();
            } catch (Throwable ignored) {}
            try {
                codec.release();
            } catch (Throwable ignored) {}
        }
    }
}
