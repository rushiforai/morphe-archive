package app.tikkamasalla.stremio.oneahead.demux;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.zip.CRC32;
import java.util.zip.GZIPInputStream;

/**
 * SPEED-2: the matcher's and the resampler's inner loops as native vector code (tools/chipdsp/chipdsp.c).
 * On the TV box (four Cortex-A55 cores, 32-bit apps) the Java loops cost about 200 clock cycles per sound
 * sample. Every native function gives the same bits as the Java loop it stands in for, and the Java loops
 * stay: a caller asks {@link #on()} and runs its own loop when that says no.
 *
 * The library is part of this class path as text ({@link ChipDspBlob}), written once to the app's code cache
 * and loaded from there, the way the credits reader loads its runtime. No text for the device's processor, a
 * load that fails, or a self check that differs: Java, with one log line that says why. Never throws.
 */
public final class ChipDsp {
    private ChipDsp() {
    }

    /** Arrays from this size on lie where the garbage collector never moves them (ART: three pages), so a native loop
     * that holds one blocks no collection. Callers keep their Java loop for smaller ones. */
    public static final int PINNED_BYTES = 12 * 1024;

    /** Must match {@code version()} of the C file. */
    static final int VERSION = 2;
    private static volatile int state; // 0 not tried, 1 native, 2 Java
    private static volatile boolean javaOnly;

    private static final java.util.concurrent.atomic.AtomicBoolean ASKED = new java.util.concurrent.atomic.AtomicBoolean();

    /**
     * True when the native loops may be called. Never waits: while the library is still loading (on its own thread,
     * started by {@link #prepare} or by the first call here) the answer is no and the caller runs its Java loop.
     */
    public static boolean on() {
        int s = state;
        if (s == 0) {
            prepare();
            s = state;
        }
        return s == 1 && !javaOnly;
    }

    /** Starts loading the library on its own thread, once per process; returns at once. Called where each process starts. */
    public static void prepare() {
        if (!ASKED.compareAndSet(false, true)) return; // no lock: a caller must never wait for the loading thread
        if (System.getProperty("chipdsp.lib") != null) { // self tests on a PC: ready before the first loop
            load();
            return;
        }
        try {
            Thread t = new Thread(ChipDsp::load, "chipdsp-load");
            t.setDaemon(true);
            t.start();
        } catch (Throwable noThread) {
            state = 2;
        }
    }

    /** Self tests and benchmarks: true runs the Java loops although the library is there. */
    public static void setJavaOnlyForTest(boolean on) {
        javaOnly = on;
    }

    /** Runs once per process ({@link #ASKED}). */
    private static void load() {
        long t0 = System.nanoTime();
        boolean checked = false;
        String reason;
        String abi = "?";
        try {
            abi = abi();
            String given = System.getProperty("chipdsp.lib"); // self tests on a PC
            if (given != null) {
                System.load(given);
                reason = check();
            } else {
                String text = ChipDspBlob.forAbi(abi);
                if (text == null) reason = "no-library-for-" + abi;
                else {
                    File lib = file(unpack(text), abi);
                    File good = new File(lib.getPath() + ".good"), trying = new File(lib.getPath() + ".trying");
                    if (good.isFile()) {
                        System.load(lib.getAbsolutePath());
                        reason = version() == VERSION ? null : "version-" + version();
                    } else if (trying.length() >= 5) {
                        reason = "died-while-checking"; // five processes never came back from the check; a killed worker alone does not add up to that
                    } else {
                        // The self check costs half a second on the TV: once per installed library, not per process.
                        FileOutputStream tries = new FileOutputStream(trying, true);
                        tries.write(1);
                        tries.close();
                        System.load(lib.getAbsolutePath());
                        reason = check();
                        if (reason == null) good.createNewFile();
                        checked = true;
                    }
                }
            }
        } catch (Throwable e) {
            reason = "load-" + e.getClass().getSimpleName();
        }
        state = reason == null ? 1 : 2;
        String line = "chipdsp " + (reason == null ? "native" : "java why=" + reason) + " abi=" + abi
                + " version=" + VERSION + " checked=" + (checked ? "now" : "before") + " ms=" + (System.nanoTime() - t0) / 1_000_000L;
        try {
            android.util.Log.i("OneAhead", line);
        } catch (Throwable notAndroid) {
            System.out.println(line);
        }
    }

    private static String abi() {
        try {
            String[] all = android.os.Process.is64Bit() ? android.os.Build.SUPPORTED_64_BIT_ABIS : android.os.Build.SUPPORTED_32_BIT_ABIS;
            return all == null || all.length == 0 ? "none" : all[0];
        } catch (Throwable notAndroid) {
            return System.getProperty("os.arch", "?");
        }
    }

    private static byte[] unpack(String text) throws java.io.IOException {
        InputStream in = new GZIPInputStream(new ByteArrayInputStream(android.util.Base64.decode(text, android.util.Base64.DEFAULT)));
        ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 16);
        byte[] buf = new byte[8192];
        for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
        return out.toByteArray();
    }

    /** The library as a file named by its checksum. Two processes may do this at once: a private name, then a rename. */
    private static File file(byte[] lib, String abi) throws Exception {
        CRC32 crc = new CRC32();
        crc.update(lib);
        android.content.Context app = (android.content.Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        File dir = new File(app.getCodeCacheDir(), "chipdsp");
        File f = new File(dir, String.format(Locale.ROOT, "libchipdsp-%s-%08x.so", abi, crc.getValue()));
        if (f.isFile() && f.length() == lib.length) return f;
        if (!dir.isDirectory() && !dir.mkdirs() && !dir.isDirectory()) throw new java.io.IOException("no dir");
        File tmp = File.createTempFile("lib", ".tmp", dir);
        FileOutputStream out = new FileOutputStream(tmp);
        try {
            out.write(lib);
        } finally {
            out.close();
        }
        if (!tmp.renameTo(f)) {
            tmp.delete();
            throw new java.io.IOException("no rename");
        }
        return f;
    }

    /** Runs the resampler and the byte sums on a made-up signal and compares with Java; null when they agree. */
    private static String check() throws DemuxException {
        if (version() != VERSION) return "version-" + version();
        String bad = MonoDownsampler.nativeDiffers();
        return bad == null ? null : "differs-" + bad;
    }

    static native int version();

    /**
     * {@code Rfft.forward} / {@code inverse} on z[0, 2h), h a power of 4 of at least 4096. rev: digit reversal; tw: the stages'
     * twiddles in groups of four columns; small: the sum order of the sizes up to 8192.
     */
    public static native void fft(float[] z, int h, int[] rev, float[] tw, float[] wr, float[] wi, boolean inverse, boolean small);

    /** cur += a * conj(b) for two packed spectra of n floats. */
    public static native void mac(float[] cur, float[] a, float[] b, int n);

    /** One block of the lag scan of {@code Correlator.topLags}; the running state stays in ip and dp. */
    public static native void scanBytes(int d, int block, int[] ip, double[] dp, byte[] a, byte[] b, float[] prev, float[] cur,
                                        int[] hist, int[] histRaw, float[] binV, float[] binRaw, int[] binK);

    public static native void scanFloats(int d, int block, int[] ip, double[] dp, float[] a, float[] b, float[] prev, float[] cur,
                                         int[] hist, int[] histRaw, float[] binV, float[] binRaw, int[] binK);

    /** out7[m] = sum over i < n of x[xo + i] * y[yo + 3 - m + i]. */
    public static native void dot7(byte[] x, int xo, byte[] y, int yo, int n, long[] out7);

    /** Windowed 512-point power spectra of {@code count} frames for {@code Landmark.feat}; out has bins floats per frame. */
    public static native void powers(float[] sig, int at, int hop, int count, float[] window, int h, int[] rev, float[] tw,
                                     float[] wr, float[] wi, int binLo, int binHi, int bins, float[] out);

    /** out[3c .. 3c+2] = sums of x*y, x*x, y*y over run c of hop samples (the last one may be short or empty). */
    public static native void hopSums(byte[] x, int xo, byte[] y, int yo, int n, int hop, int chunks, int[] out);

    /** sums[i] = sum over the shared frames of c and h at lag kfLo + i of all band products ({@code ThemeCoarse.bandNccAt}); 0 under 200 frames. */
    public static native void bandSums(float[] c, int ct, float[] h, int ht, int bands, int kfLo, int lags, double[] sums);

    static native int mixDecimate(ByteBuffer pcm, int at, int frames, int channels, float[] dec, int decLen,
                                  float[] hist, int histLen, float[] taps, int nTaps, int step);

    static native void centre(ByteBuffer pcm, int at, int frames, int channels, double[] acc);

    static native void halfBand(float[] hist, int centre, int count, float[] oddTapsAndCentre, short[] out, int at);

    static native void fir36(float[] hist, int from, int count, float[] kernel, int row, short[] out, int at);
}
