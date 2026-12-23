package app.tikkamasalla.stremio.oneahead.demux;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * The software FFmpeg the app ships for its own player, reached by reflection: a job gets its own
 * native context on its own thread and never touches the player's. The classes differ per app
 * version and some of their Java is obfuscated, so only the JNI names, which cannot change, are
 * used, and the native methods are called directly: the decoder object is allocated without its
 * constructor, which would start a thread and need the player's Format class.
 *
 * Whatever does not fit (missing class, other signature, library that will not load) is a refusal
 * with a reason word, decided once per process. No retry, nothing thrown.
 */
public final class AppFfmpegDecoder implements AudioDecoder {
    /** Decoder class, library class, native library. Stremio 1.6 and Stremio 1.10 and later. */
    private static final String[][] BUILDS = {
            {"androidx.media3.decoder.ffmpeg.FfmpegAudioDecoder", "androidx.media3.decoder.ffmpeg.FfmpegLibrary", "ffmpegJNI"},
            {"io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegAudioDecoder",
                    "io.github.anilbeesetti.nextlib.media3ext.ffdecoder.FfmpegLibrary", "media3ext"},
    };
    private static final String OUTPUT_CLASS = "androidx.media3.decoder.SimpleDecoderOutputBuffer";
    private static final int ERROR_INVALID_DATA = -1, ERROR_OTHER = -2;
    private static final int FIRST_OUTPUT_BYTES = 64 * 1024, MAX_FRAME_BYTES = 1024 * 1024;
    private static final long NO_LAYOUT = Long.MIN_VALUE, SAME_LAYOUT = Long.MIN_VALUE + 1;
    private static final int[] AC3_KBPS = {32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 384, 448, 512, 576, 640};

    /**
     * Switch for routing AAC to the in-process FFmpeg decoder in the worker. On: AAC prefers FFmpeg
     * (MediaCodec stays the fallback when FFmpeg refuses, fails to open, or is disabled by the guard).
     */
    public static final boolean FFMPEG_FOR_AAC = true;

    /** FFmpeg's decoder for a MIME type, or null. */
    public static String codecName(String mime) {
        return codecName(mime, FFMPEG_FOR_AAC);
    }

    /** Same, with the AAC switch given (the self-test drives both positions). */
    static String codecName(String mime, boolean aacEnabled) {
        if (mime == null) return null;
        switch (mime) {
            case "audio/ac3": return "ac3";
            case "audio/eac3":
            case "audio/eac3-joc": return "eac3";
            case "audio/true-hd": return "truehd";
            case "audio/vnd.dts":
            case "audio/vnd.dts.hd":
            case "audio/vnd.dts.hd;profile=lbr": return "dca";
            case "audio/mpeg": return "mp3";
            case "audio/opus": return "opus";
            case "audio/flac": return "flac";
            case "audio/vorbis": return "vorbis";
            case "audio/mp4a-latm": return aacEnabled ? "aac" : null;
            default: return null;
        }
    }

    /** The app's classes as found on this device. */
    private static final class App {
        Class<?> decoderClass, outputClass;
        Method hasDecoder, init, decode, channelCount, sampleRate, reset, release, allocate;
        Object unsafe;
        Field outputData;
        int padding;

        Object allocate(Class<?> c) throws ReflectiveOperationException {
            return allocate.invoke(unsafe, c);
        }
    }

    private static boolean bound;
    private static App app;
    private static String bindRefusal;

    /** Reason word when one-time process binding refused FFmpeg, or null. */
    public static synchronized String bindRefusal() {
        return bindRefusal;
    }

    private static synchronized App app(DemuxLog log) {
        if (!bound) {
            bound = true;
            try {
                app = bind(log);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError | OutOfMemoryError e) {
                bindRefusal = reasonWord(e);
                log.log("ffmpeg refused: " + bindRefusal + " " + e.getClass().getSimpleName());
            }
        }
        return app;
    }

    /** A loader failure, a signature that moved, or something else that does not fit. */
    private static String reasonWord(Throwable e) {
        if (e instanceof ClassNotFoundException) return "no-class";
        if (e instanceof UnsatisfiedLinkError) return "no-library";
        if (e instanceof NoSuchMethodException || e instanceof NoSuchFieldException) return "other-shape";
        return "failed";
    }

    private static App bind(DemuxLog log) throws ReflectiveOperationException {
        ClassLoader loader = AppFfmpegDecoder.class.getClassLoader();
        ClassNotFoundException missing = null;
        for (String[] build : BUILDS) {
            Class<?> decoder, library;
            try {
                decoder = Class.forName(build[0], false, loader);
                library = Class.forName(build[1], false, loader);
            } catch (ClassNotFoundException e) {
                missing = e;
                continue;
            }
            App a = new App();
            a.decoderClass = decoder;
            a.outputClass = Class.forName(OUTPUT_CLASS, false, loader);
            a.init = nativeMethod(decoder, "ffmpegInitialize", long.class, String.class, byte[].class, boolean.class, int.class, int.class);
            a.decode = nativeMethod(decoder, "ffmpegDecode", int.class, long.class, ByteBuffer.class, int.class, a.outputClass, ByteBuffer.class, int.class);
            a.channelCount = nativeMethod(decoder, "ffmpegGetChannelCount", int.class, long.class);
            a.sampleRate = nativeMethod(decoder, "ffmpegGetSampleRate", int.class, long.class);
            a.reset = nativeMethod(decoder, "ffmpegReset", long.class, long.class, byte[].class);
            a.release = nativeMethod(decoder, "ffmpegRelease", void.class, long.class);
            a.hasDecoder = nativeMethod(library, "ffmpegHasDecoder", boolean.class, String.class);
            Method padding = nativeMethod(library, "ffmpegGetInputBufferPaddingSize", int.class);
            for (Field f : a.outputClass.getDeclaredFields()) {
                if (f.getType() == ByteBuffer.class && !Modifier.isStatic(f.getModifiers())) {
                    if (a.outputData != null) throw new NoSuchFieldException("two buffers");
                    a.outputData = f;
                }
            }
            if (a.outputData == null) throw new NoSuchFieldException("no buffer");
            a.outputData.setAccessible(true);
            Class<?> unsafe = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafe.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            a.unsafe = theUnsafe.get(null);
            a.allocate = unsafe.getMethod("allocateInstance", Class.class);
            // Already loaded by the player means nothing happens here; same class loader, same library.
            System.loadLibrary(build[2]);
            a.padding = (Integer) padding.invoke(null);
            if (a.padding < 0 || a.padding > 4096) throw new NoSuchMethodException("padding " + a.padding);
            log.log("ffmpeg found: " + build[2]);
            return a;
        }
        throw missing;
    }

    private static Method nativeMethod(Class<?> owner, String name, Class<?> returns, Class<?>... params) throws NoSuchMethodException {
        Method m = owner.getDeclaredMethod(name, params);
        if (m.getReturnType() != returns || !Modifier.isNative(m.getModifiers())) throw new NoSuchMethodException(name);
        m.setAccessible(true);
        return m;
    }

    public static final class Factory implements AudioDecoder.Factory {
        private final DemuxLog log;
        private final boolean aacCore;
        private final Map<String, Boolean> has = new HashMap<>();

        public Factory(DemuxLog log) {
            this(log, false);
        }

        /**
         * @param aacCore SP-104: true decodes HE-AAC tracks core-only (see {@link AacCore}). Only the
         *                detector's own reads ask for it (OneAheadAndroid.detectorDecoders); theme
         *                matching, chapter borrowing and the listener keep the full decode.
         */
        public Factory(DemuxLog log, boolean aacCore) {
            this.log = log;
            this.aacCore = aacCore;
        }

        DemuxLog log() {
            return log;
        }

        @Override
        public synchronized boolean canDecode(String mime) {
            String name = codecName(mime);
            if (name == null) return false;
            Boolean known = has.get(name);
            if (known != null) return known;
            boolean yes = false;
            App a = app(log);
            if (a != null) {
                try {
                    yes = (Boolean) a.hasDecoder.invoke(null, name);
                    if (!yes) log.log("ffmpeg refused: no-decoder " + name);
                } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                    log.log("ffmpeg refused: failed " + e.getClass().getSimpleName());
                }
            }
            has.put(name, yes);
            return yes;
        }

        @Override
        public boolean isSoftware(String mime) {
            return canDecode(mime);
        }

        @Override
        public AudioDecoder create(TrackInfo track, Output output) throws DemuxException {
            if (!canDecode(track.mime)) throw new DemuxException(DemuxException.Kind.DECODER_MISSING, track.mime);
            Native nat;
            try {
                nat = new AppNative(app(log));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError | OutOfMemoryError e) {
                throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg open " + e.getClass().getSimpleName());
            }
            return new AppFfmpegDecoder(nat, track, output, aacCore, log);
        }
    }

    /**
     * What one decoder needs from the app's native FFmpeg: one context at a time. The app's own
     * library sits behind it in production ({@link AppNative}); the self tests put a scripted one
     * there, so the open, refuse and fall-back paths run without a device.
     */
    interface Native {
        /** Bytes FFmpeg's readers may look past the end of a frame. */
        int padding();

        /** A new context, or 0. */
        long init(String codec, byte[] extraData, int rawRate, int rawChannels) throws ReflectiveOperationException;

        /**
         * Decodes the frame in {@code in[0, size)} into {@code out[0]}, which the native side may
         * replace by a larger buffer. Returns the bytes written, or an error code.
         */
        int decode(long context, ByteBuffer in, int size, ByteBuffer[] out) throws ReflectiveOperationException;

        int channels(long context) throws ReflectiveOperationException;

        int sampleRate(long context) throws ReflectiveOperationException;

        /** The context to go on with after a flush (the same one, or its replacement), or 0. */
        long reset(long context, byte[] extraData) throws ReflectiveOperationException;

        void release(long context) throws ReflectiveOperationException;
    }

    /** The app's FFmpeg, called through its JNI names on objects made without their constructors. */
    private static final class AppNative implements Native {
        private final App a;
        private final Object owner, outputHolder;

        AppNative(App a) throws ReflectiveOperationException {
            this.a = a;
            owner = a.allocate(a.decoderClass);
            outputHolder = a.allocate(a.outputClass);
        }

        @Override
        public int padding() {
            return a.padding;
        }

        @Override
        public long init(String codec, byte[] extraData, int rawRate, int rawChannels) throws ReflectiveOperationException {
            return (Long) a.init.invoke(owner, codec, extraData, false, rawRate, rawChannels);
        }

        @Override
        public int decode(long context, ByteBuffer in, int size, ByteBuffer[] out) throws ReflectiveOperationException {
            a.outputData.set(outputHolder, out[0]);
            int got = (Integer) a.decode.invoke(owner, context, in, size, outputHolder, out[0], out[0].capacity());
            out[0] = (ByteBuffer) a.outputData.get(outputHolder); // The native side may have grown it.
            return got;
        }

        @Override
        public int channels(long context) throws ReflectiveOperationException {
            return (Integer) a.channelCount.invoke(owner, context);
        }

        @Override
        public int sampleRate(long context) throws ReflectiveOperationException {
            return (Integer) a.sampleRate.invoke(owner, context);
        }

        @Override
        public long reset(long context, byte[] extraData) throws ReflectiveOperationException {
            return (Long) a.reset.invoke(owner, context, extraData);
        }

        @Override
        public void release(long context) throws ReflectiveOperationException {
            a.release.invoke(owner, context);
        }
    }

    /** SP-104: a frame (or a decoded buffer) kept until the core decision is made. */
    private static final class Held {
        final byte[] data;
        final long ptsUs;

        Held(byte[] data, long ptsUs) {
            this.data = data;
            this.ptsUs = ptsUs;
        }
    }

    // SP-104 states: the old decode for good; first frames, mode not settled; core-only for good.
    private static final int CORE_OFF = 0, CORE_PROBING = 1, CORE_ON = 2;
    /** Frames the old decode may swallow without output before the core is given up for this track. */
    static final int CORE_PROBE_FRAMES = 4;
    /** After this many refused core decodes in one process no further track tries it. */
    static final int CORE_MAX_REFUSALS = 2;
    private static final java.util.concurrent.atomic.AtomicInteger CORE_REFUSALS = new java.util.concurrent.atomic.AtomicInteger();

    /** Self tests only: forgets the refusals counted so far in this process. */
    static void resetCoreRefusalsForTest() {
        CORE_REFUSALS.set(0);
    }

    private final Native nat;
    private final String name;
    /** The track's own decoder config; {@link #extraData} is the one in use (this, or the core's). */
    private final byte[] fullExtra;
    private final int rawRate, rawChannels;
    private final Output output;
    private final DemuxLog log;
    private final AacCore.Plan corePlan;
    private final java.util.List<Held> held = new java.util.ArrayList<>();
    private final ByteBuffer[] outRef = new ByteBuffer[1];
    private ByteBuffer in, out;
    private byte[] extraData;
    private long context;
    private long layout = NO_LAYOUT;
    private boolean converterMade;
    private long framesFed, decodeCalls;
    private int coreState = CORE_OFF;
    /** Added to every output timestamp: 0, or the band-doubling stage's delay once the core is in use. */
    private long shiftUs;

    AppFfmpegDecoder(Native nat, TrackInfo track, Output output, boolean aacCore, DemuxLog log) throws DemuxException {
        this.nat = nat;
        this.name = codecName(track.mime);
        this.fullExtra = extraData(name, CodecConfig.csd(track));
        this.extraData = fullExtra;
        if (needsExtraData(name) && extraData == null) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg missing config " + name);
        }
        this.rawRate = track.sampleRate;
        this.rawChannels = track.channels;
        this.output = output;
        this.log = log;
        AacCore.Plan plan = aacCore && "aac".equals(name) ? AacCore.plan(fullExtra) : null;
        if (plan != null && CORE_REFUSALS.get() >= CORE_MAX_REFUSALS) {
            // SP-104b: every track that could have gone core-only and did not says why, once.
            say("sp104 aac core skipped why=refused-earlier");
            plan = null;
        }
        this.corePlan = plan;
        if (corePlan != null) coreState = CORE_PROBING;
        try {
            in = ByteBuffer.allocateDirect(16 * 1024 + nat.padding()).order(ByteOrder.nativeOrder());
            out = ByteBuffer.allocateDirect(FIRST_OUTPUT_BYTES).order(ByteOrder.nativeOrder());
            open();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError | OutOfMemoryError e) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg open " + e.getClass().getSimpleName());
        }
    }

    private void open() throws ReflectiveOperationException, DemuxException {
        context = nat.init(name, extraData, rawRate, rawChannels);
        if (context == 0) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg no context " + name);
    }

    @Override
    public void queue(byte[] data, int off, int len, long ptsUs) throws DemuxException {
        int size = "dca".equals(name) ? dtsCoreBytes(data, off, len) : len;
        if (size <= 0) return;
        if (size > MAX_FRAME_BYTES) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "frame " + size + " over limit");
        if (context == 0) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg no context");
        try {
            // The native converter keeps the channel count of the first frame, and a frame with fewer
            // channels makes it read missing planes: a crash, measured. A new context is the only reset.
            // So FFmpeg only gets a frame whose channels can be read first; only TrueHD says it now and then.
            long said = layoutOf(name, data, off, size, rawChannels);
            if (said == NO_LAYOUT) {
                if (!"truehd".equals(name)) return;
            } else if (said == SAME_LAYOUT) {
                if (!converterMade) return;
            } else if (said != layout) {
                if (converterMade) reopen();
                layout = said;
            }
            framesFed++;
            if (coreState == CORE_PROBING) {
                coreProbe(data, off, size, ptsUs);
                return;
            }
            int got = decodeOne(data, off, size);
            if (got == ERROR_OTHER) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg decode " + name);
            if (got == ERROR_INVALID_DATA || got <= 0) return; // A bad frame, or none yet: no output, like MediaCodec.
            emit(got, ptsUs + shiftUs);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError | OutOfMemoryError e) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg " + e.getClass().getSimpleName());
        }
    }

    /** One frame through the native decoder; the bytes written to {@link #out}, or an error code. */
    private int decodeOne(byte[] data, int off, int size) throws ReflectiveOperationException {
        int padding = nat.padding(), needed = size + padding;
        if (in.capacity() < needed) in = ByteBuffer.allocateDirect(needed * 2).order(ByteOrder.nativeOrder());
        in.clear();
        in.put(data, off, size);
        for (int i = 0; i < padding; i++) in.put((byte) 0); // FFmpeg's readers may look this far past the end.
        in.position(0).limit(size);
        out.position(0).limit(out.capacity());
        outRef[0] = out;
        decodeCalls++;
        int got = nat.decode(context, in, size, outRef);
        out = outRef[0];
        return got;
    }

    /** Hands the first {@code got} bytes of {@link #out} to the output, in the format the decoder reports now. */
    private void emit(int got, long ptsUs) throws ReflectiveOperationException, DemuxException {
        converterMade = true;
        int channels = nat.channels(context);
        int rate = nat.sampleRate(context);
        ByteBuffer pcm = out.duplicate().order(ByteOrder.nativeOrder());
        pcm.position(0).limit(got);
        output.onDecoded(pcm, PCM_16BIT, channels, rate, ptsUs);
    }

    /**
     * SP-104, the first frames of an AAC track whose config allows a core-only decode (see
     * {@link AacCore}). The frame is decoded the old way first: the band-doubling stage may be
     * signalled in the stream alone, so only a decode that comes out at twice the core rate
     * proves it is running. Then the decoder is opened again with the core config and the same
     * frames are decoded again. The core is kept only when it reports exactly the core rate and
     * the channels of the old decode. In every other case (no context, a decode error, another
     * rate, other channels, no output) the decoder goes back to the old config and decodes the
     * same frames once more, so the caller gets what it got before this change. Nothing is
     * handed out until the mode is settled: no buffer ever carries the rate or the time shift
     * of the other mode.
     */
    private void coreProbe(byte[] data, int off, int size, long ptsUs) throws ReflectiveOperationException, DemuxException {
        held.add(new Held(Arrays.copyOfRange(data, off, off + size), ptsUs));
        int got = decodeOne(data, off, size);
        if (got == ERROR_OTHER) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg decode " + name);
        if (got == ERROR_INVALID_DATA || got <= 0) {
            if (held.size() >= CORE_PROBE_FRAMES) {
                // The old decode gives nothing yet: stay with it, there is nothing to decode again.
                coreState = CORE_OFF;
                held.clear();
                say("sp104 aac core skipped why=no-output-in-" + CORE_PROBE_FRAMES + "-frames");
            }
            return;
        }
        int fullRate = nat.sampleRate(context), fullChannels = nat.channels(context);
        if (fullRate != 2 * corePlan.coreRate) {
            // Plain AAC at this rate: the stage is not in the stream. The old decode stands, this buffer included.
            coreState = CORE_OFF;
            held.clear();
            say("sp104 aac core skipped why=plain rate=" + fullRate);
            emit(got, ptsUs);
            return;
        }
        String refused = tryCore(fullChannels);
        if (refused == null) return;
        // Other channels is the parametric-stereo case, not a decoder that misbehaves: it is not counted.
        if (!refused.startsWith("channels-")) CORE_REFUSALS.incrementAndGet();
        say("sp104 aac core refused why=" + refused);
        long old = context;
        context = 0;
        if (old != 0) nat.release(old);
        converterMade = false;
        extraData = fullExtra;
        coreState = CORE_OFF;
        shiftUs = 0;
        open();
        java.util.List<Held> again = new java.util.ArrayList<>(held);
        held.clear();
        for (Held h : again) {
            int g = decodeOne(h.data, 0, h.data.length);
            if (g == ERROR_OTHER) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg decode " + name);
            if (g == ERROR_INVALID_DATA || g <= 0) continue;
            emit(g, h.ptsUs);
        }
    }

    /**
     * Opens the core config and decodes the held frames with it. Returns null when the core is
     * now in use (the held frames were handed out, stamped with the delay), else the reason word
     * of the refusal; then nothing was handed out and the context is the refused one, or 0.
     */
    private String tryCore(int fullChannels) throws ReflectiveOperationException, DemuxException {
        long old = context;
        context = 0;
        nat.release(old);
        converterMade = false;
        context = nat.init(name, corePlan.config, rawRate, rawChannels);
        if (context == 0) return "no-context";
        java.util.List<Held> decoded = new java.util.ArrayList<>();
        for (Held h : held) {
            int got = decodeOne(h.data, 0, h.data.length);
            if (got == ERROR_OTHER) return "decode-error";
            if (got == ERROR_INVALID_DATA || got <= 0) continue;
            int rate = nat.sampleRate(context), channels = nat.channels(context);
            if (rate != corePlan.coreRate) return "rate-" + rate;
            if (channels != fullChannels) return "channels-" + channels;
            byte[] pcm = new byte[got];
            ByteBuffer view = out.duplicate();
            view.position(0).limit(got);
            view.get(pcm);
            decoded.add(new Held(pcm, h.ptsUs));
        }
        if (decoded.isEmpty()) return "no-output";
        coreState = CORE_ON;
        extraData = corePlan.config;
        shiftUs = corePlan.shiftUs;
        converterMade = true;
        held.clear();
        say("sp104 aac core rate=" + corePlan.coreRate + " ch=" + fullChannels + " shift_us=" + shiftUs);
        for (Held d : decoded) {
            output.onDecoded(ByteBuffer.wrap(d.data).order(ByteOrder.nativeOrder()), PCM_16BIT, fullChannels,
                    corePlan.coreRate, d.ptsUs + shiftUs);
        }
        return null;
    }

    private void say(String line) {
        try {
            if (log != null) log.log(line);
        } catch (RuntimeException ignored) {
            // Logging only.
        }
    }

    private void reopen() throws ReflectiveOperationException, DemuxException {
        long old = context;
        context = 0;
        nat.release(old);
        converterMade = false;
        open();
    }

    @Override
    public String decoderName() {
        return "ffmpeg/" + name + (coreState == CORE_ON ? "-core" : "");
    }

    @Override
    public long framesFed() {
        return framesFed;
    }

    @Override
    public long ioCalls() {
        return decodeCalls;
    }

    /** These decoders hold no frames back, and the native API has no way to ask. */
    @Override
    public void drainToEnd() {
    }

    @Override
    public void flush() throws DemuxException {
        try {
            // TrueHD cannot be flushed, so the native side replaces its context: the old one is gone.
            long old = context;
            if (old == 0) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg no context");
            context = 0;
            context = nat.reset(old, extraData);
            if (context == 0) throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg reset " + name);
            if ("truehd".equals(name)) converterMade = false;
            held.clear(); // SP-104: frames from before the flush belong to another place in the file.
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            throw new DemuxException(DemuxException.Kind.DECODER_FAILED, "ffmpeg reset " + e.getClass().getSimpleName());
        }
    }

    @Override
    public void release() {
        long old = context;
        context = 0;
        if (old == 0) return;
        try {
            nat.release(old);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // Nothing more can be done from here, and the job is ending anyway.
        }
    }

    /**
     * DTS-HD keeps a complete core first and its lossless or high-rate part after it. The core is the
     * same mix at about half the work on a real 5.1 MA file, and its format and channels are the ones
     * the header says, so the rest is cut off. Anything unexpected stays whole.
     */
    public static int dtsCoreBytes(byte[] b, int off, int len) {
        if (!isDtsCore(b, off, len)) return len;
        int core = bits(b, off, 46, 14) + 1;
        int e = off + (core + 3 & ~3); // The extension starts on a 4-byte boundary, as FFmpeg looks for it.
        if (e + 4 > off + len || core < 11) return len;
        boolean extension = (b[e] & 0xFF) == 0x64 && (b[e + 1] & 0xFF) == 0x58 && (b[e + 2] & 0xFF) == 0x20 && (b[e + 3] & 0xFF) == 0x25;
        return extension ? core : len;
    }

    private static boolean isDtsCore(byte[] b, int off, int len) {
        return len >= 11 && (b[off] & 0xFF) == 0x7F && (b[off + 1] & 0xFF) == 0xFE && (b[off + 2] & 0xFF) == 0x80 && (b[off + 3] & 0xFF) == 0x01;
    }

    static boolean needsExtraData(String codec) {
        return "aac".equals(codec) || "opus".equals(codec) || "flac".equals(codec) || "vorbis".equals(codec);
    }

    /** Extra data for ffmpegInitialize from CodecConfig.csd, or null when not needed or malformed. */
    static byte[] extraData(String codec, byte[][] csd) {
        if (codec == null || csd == null || csd.length == 0 || csd[0] == null || csd[0].length == 0) return null;
        byte[] b = csd[0];
        switch (codec) {
            case "aac":
                return b.length >= 2 ? b : null;
            case "opus":
                return b.length >= 19 && b[0] == 'O' && b[1] == 'p' && b[2] == 'u' && b[3] == 's'
                        && b[4] == 'H' && b[5] == 'e' && b[6] == 'a' && b[7] == 'd' ? b : null;
            case "flac":
                if (b.length == 34) return b;
                if (b.length >= 42 && b[0] == 'f' && b[1] == 'L' && b[2] == 'a' && b[3] == 'C') return b;
                if (b.length >= 38 && (b[0] & 0x7F) == 0 && b[1] == 0 && b[2] == 0 && b[3] == 34) {
                    return Arrays.copyOfRange(b, 4, 38);
                }
                return null;
            case "vorbis":
                return vorbisExtraData(csd);
            default:
                return null;
        }
    }

    /**
     * SP-282: packs Vorbis identification (csd[0]) and setup (csd[1]) headers into the 2-byte big-endian
     * length-prefixed extradata format Media3's FfmpegAudioDecoder passes to ffmpegInitialize (with a 0-length
     * comment header slot between them). Returns null when headers are missing, truncated, or malformed.
     */
    private static byte[] vorbisExtraData(byte[][] csd) {
        if (csd == null || csd.length < 2 || csd[0] == null || csd[1] == null) return null;
        byte[] h0 = csd[0], h1 = csd[1];
        if (h0.length < 30 || h1.length < 7 || h0.length > 0xFFFF || h1.length > 0xFFFF) return null;
        if (h0[0] != 1 || h1[0] != 5 || !hasVorbisMagic(h0) || !hasVorbisMagic(h1)) return null;
        byte[] out = new byte[h0.length + h1.length + 6];
        out[0] = (byte) (h0.length >> 8);
        out[1] = (byte) (h0.length & 0xFF);
        System.arraycopy(h0, 0, out, 2, h0.length);
        out[h0.length + 2] = 0;
        out[h0.length + 3] = 0;
        out[h0.length + 4] = (byte) (h1.length >> 8);
        out[h0.length + 5] = (byte) (h1.length & 0xFF);
        System.arraycopy(h1, 0, out, h0.length + 6, h1.length);
        return out;
    }

    private static boolean hasVorbisMagic(byte[] h) {
        return h.length >= 7 && h[1] == 'v' && h[2] == 'o' && h[3] == 'r'
                && h[4] == 'b' && h[5] == 'i' && h[6] == 's';
    }

    /** A number that changes when a frame's channel layout does; NO_LAYOUT when the frame does not say. */
    static long layoutOf(String codec, byte[] b, int off, int len) {
        return layoutOf(codec, b, off, len, 0);
    }

    /** Same, with the track's channel count for codecs whose layout is fixed by the track config. */
    static long layoutOf(String codec, byte[] b, int off, int len, int trackChannels) {
        switch (codec) {
            case "ac3":
            case "eac3":
                return ac3Layout(b, off, len);
            case "truehd": // Major sync: format_info after the signature, substream counts further on.
                if (len >= 22 && (b[off + 4] & 0xFF) == 0xF8 && (b[off + 5] & 0xFF) == 0x72 && (b[off + 6] & 0xFF) == 0x6F && (b[off + 7] & 0xFF) == 0xBA) {
                    return (bits(b, off, 64, 32) & 0xFFFFFFFFL) << 16 | bits(b, off, 160, 16);
                }
                return NO_LAYOUT;
            case "dca": // AMODE, then the extension id and flag, then LFF; or coreless EXSS.
                return isDtsCore(b, off, len)
                        ? bits(b, off, 60, 6) << 7 | bits(b, off, 80, 4) << 2 | bits(b, off, 85, 2)
                        : exssLayout(b, off, len);
            case "mp3":
                return len >= 4 && (b[off] & 0xFF) == 0xFF ? (b[off + 3] & 0xC0) == 0xC0 ? 1 : 2 : NO_LAYOUT;
            case "aac":
            case "opus":
            case "flac":
            case "vorbis": // Channel layout is fixed by the track config at open; raw frames do not vary it.
                return Math.max(1, trackChannels);
            default:
                return NO_LAYOUT;
        }
    }

    private static long exssLayout(byte[] b, int off, int len) {
        if (len < 10 || (b[off] & 0xFF) != 0x64 || (b[off + 1] & 0xFF) != 0x58
                || (b[off + 2] & 0xFF) != 0x20 || (b[off + 3] & 0xFF) != 0x25) return NO_LAYOUT;
        int exssIdx = bits(b, off, 40, 2), wide = bits(b, off, 42, 1);
        int hdrBits = wide == 1 ? 12 : 8, sizeBits = wide == 1 ? 20 : 16;
        int hdrBytes = bits(b, off, 43, hdrBits) + 1;
        if (hdrBytes > len) return NO_LAYOUT;
        int endBit = hdrBytes * 8, at = 43 + hdrBits + sizeBits;
        if (at + 1 > endBit) return NO_LAYOUT;
        if (bits(b, off, at++, 1) == 0) return SAME_LAYOUT;
        at += 5;
        if (at + 1 > endBit) return NO_LAYOUT;
        if (bits(b, off, at++, 1) == 1) at += 36;
        if (at + 6 > endBit) return NO_LAYOUT;
        int presents = bits(b, off, at, 3) + 1, assets = bits(b, off, at + 3, 3) + 1;
        at += 6;
        if (at + presents * (exssIdx + 1) > endBit) return NO_LAYOUT;
        int activeMasks = 0;
        for (int i = 0; i < presents; i++, at += exssIdx + 1) {
            activeMasks += Integer.bitCount(bits(b, off, at, exssIdx + 1));
        }
        at += activeMasks * 8;
        if (at + 1 > endBit) return NO_LAYOUT;
        if (bits(b, off, at++, 1) == 1) {
            if (at + 6 > endBit) return NO_LAYOUT;
            int spkrBits = (bits(b, off, at + 2, 2) + 1) << 2;
            int mixConfigs = bits(b, off, at + 4, 2) + 1;
            at += 6 + mixConfigs * spkrBits;
        }
        at += assets * sizeBits + 12;
        if (at + 1 > endBit) return NO_LAYOUT;
        if (bits(b, off, at++, 1) == 1) at += 4;   // bAssetTypeDescrPresent -> 4 bits
        if (at + 1 > endBit) return NO_LAYOUT;
        if (bits(b, off, at++, 1) == 1) at += 24;  // bLanguageDescrPresent -> 24 bits
        if (at + 1 > endBit) return NO_LAYOUT;
        if (bits(b, off, at++, 1) == 1) {          // bInfoTextPresent -> 10-bit size + text
            if (at + 10 > endBit) return NO_LAYOUT;
            at += 10 + (bits(b, off, at, 10) + 1) * 8;
        }
        at += 9;                                   // nuBitResolution (5) + nuMaxSampleRate (4)
        if (at + 9 > endBit) return NO_LAYOUT;
        int ch = bits(b, off, at, 8) + 1, oneToOne = bits(b, off, at + 8, 1), spkrMask = 0;
        at += 9;
        if (oneToOne == 1) {
            if (ch > 2) at++;
            if (ch > 6) at++;
            if (at + 1 > endBit) return NO_LAYOUT;
            if (bits(b, off, at++, 1) == 1) {
                if (at + 2 > endBit) return NO_LAYOUT;
                int mBits = (bits(b, off, at, 2) + 1) << 2;
                at += 2;
                if (at + mBits > endBit) return NO_LAYOUT;
                spkrMask = bits(b, off, at, mBits);
            }
        }
        return (1L << 32) | ((long) ch << 17) | (oneToOne << 16) | spkrMask;
    }

    /** Walks every frame of a packet: a dependent E-AC-3 frame adds channels, after an AC-3 core too. */
    private static long ac3Layout(byte[] b, int off, int len) {
        long layout = NO_LAYOUT;
        int p = off, end = off + len;
        while (end - p >= 12 && (b[p] & 0xFF) == 0x0B && (b[p + 1] & 0xFF) == 0x77) {
            int bsid = (b[p + 5] & 0xFF) >> 3, step, acmod, lfe, map = 0;
            if (bsid > 16) break;
            if (bsid > 10) {
                step = (bits(b, p, 21, 11) + 1) * 2;
                acmod = bits(b, p, 36, 3);
                lfe = bits(b, p, 39, 1);
                map = bits(b, p, 16, 2) == 1 ? eac3ChannelMap(b, p, acmod) : 0;
            } else {
                int code = b[p + 4] & 0x3F, rate = (b[p + 4] & 0xFF) >> 6;
                if (rate == 3 || code >= 38) break;
                int kbps = AC3_KBPS[code >> 1];
                step = 2 * (rate == 0 ? 2 * kbps : rate == 2 ? 3 * kbps : kbps * 320 / 147 + (code & 1));
                acmod = bits(b, p, 48, 3);
                int at = 51 + ((acmod & 1) != 0 && acmod != 1 ? 2 : 0) + ((acmod & 4) != 0 ? 2 : 0) + (acmod == 2 ? 2 : 0);
                lfe = bits(b, p, at, 1);
            }
            layout = (layout == NO_LAYOUT ? 0 : layout * 31) + (acmod * 2 + lfe + 1) * 65537L + map;
            if (step <= 0 || step > end - p) break;
            p += step;
        }
        return layout;
    }

    /** A dependent frame's chanmap, which overrides what its acmod says: 0 when it has none. */
    private static int eac3ChannelMap(byte[] b, int p, int acmod) {
        int at = 50; // After bsid and dialnorm.
        at += bits(b, p, at, 1) == 1 ? 9 : 1;
        if (acmod == 0) {
            at += 5;
            at += bits(b, p, at, 1) == 1 ? 9 : 1;
        }
        return bits(b, p, at, 1) == 1 ? bits(b, p, at + 1, 16) : 0;
    }

    /** Big-endian bits from a bit offset, up to 32 of them. Callers check the length first. */
    private static int bits(byte[] b, int off, int bit, int count) {
        int v = 0;
        for (int i = bit; i < bit + count; i++) v = v << 1 | (b[off + (i >> 3)] >> (7 - (i & 7)) & 1);
        return v;
    }
}
