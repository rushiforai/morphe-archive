package app.tikkamasalla.stremio.creditstext;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OnnxValue;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ONNX Runtime driver for the copied det/rec port (DbPost, ImageUtil, RecPre, Ctc, RotRect).
 * Sessions come from the files dir populated by CreditsModels (download-on-first-use, pinned).
 * The Java API now rides the extension dex (implementation dep); the native pair is loaded
 * by CreditsModels with System.load(absolutePath) before the first ORT call (core first),
 * then OnnxRuntime's init steps are run by reflection so its by-name loadLibrary is never
 * reached (see CreditsModels.runNativeLoad). All ORT failures
 * are plain Exceptions: callers fail soft.
 */
public final class OrtBackend implements AutoCloseable {
    /** Decoder output size: kfprobe direct-decodes to 640x352 (multiple of 32). */
    public static final int DET_W = 640;
    public static final int DET_H = 352;
    /**
     * Boxes per frame sent to recognition (frames seen on the device had up to 22). More boxes keep
     * their place in the result with an empty string; the layout and dark-frame rules read the boxes,
     * not the strings.
     */
    public static final int MAX_REC_BOXES = 32;
    /** After a native crash the retry recognises only this many boxes per frame. */
    public static final int SAFE_REC_BOXES = 12;
    /** Largest tensor handed to ORT in bytes (the widest legal rec batch is about 8 MB). */
    public static final long MAX_TENSOR_BYTES = 32L * 1024L * 1024L;

    private final OrtEnvironment env;
    private final File dir;
    private final int threads;
    private final boolean korean;
    private final boolean is64;
    /** After a native crash: fewer boxes, narrower batches; on 32-bit also the float rec (choose). */
    private final boolean safe;
    private OrtSession det;
    private OrtSession recCh;
    private OrtSession recKo;
    // One lock per session: the warm-up thread builds the rec sessions while the scan
    // thread already uses the detector.
    private final Object detLock = new Object();
    private final Object recChLock = new Object();
    private final Object recKoLock = new Object();
    private volatile boolean closed;
    private final String[] chChars;
    private String[] koChars;
    /** File name of the verified Chinese recogniser in use (for the pre-call log line). */
    private String recChModel = "";
    private Choice choice;
    private boolean cfgLogged;

    private OrtBackend(OrtEnvironment env, File dir, int threads, boolean korean, boolean is64,
                       boolean safe, OrtSession det, OrtSession recCh, OrtSession recKo,
                       String[] chChars, String[] koChars) {
        this.env = env;
        this.safe = safe;
        this.dir = dir;
        this.threads = threads;
        this.korean = korean;
        this.is64 = is64;
        this.det = det;
        this.recCh = recCh;
        this.recKo = recKo;
        this.chChars = chChars;
        this.koChars = koChars;
    }

    /** True on a 64-bit process; PC stubs count as 32-bit so tests take the safe path. */
    static boolean is64BitProcess() {
        try {
            return android.os.Process.is64Bit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Threads/opt/model for one backend; pure, so PC tests need no native library. */
    static final class Choice {
        final int detThreads, recThreads;
        final OrtSession.SessionOptions.OptLevel detOpt, recOpt;
        final String recModel;
        Choice(int dt, OrtSession.SessionOptions.OptLevel dOpt, int rt,
               OrtSession.SessionOptions.OptLevel rOpt, String m) {
            detThreads = dt; detOpt = dOpt; recThreads = rt; recOpt = rOpt; recModel = m;
        }
    }

    /**
     * Session matrix (coordinator decision): every 32-bit crash was inside a recognition
     * run under the normal options; the only recognition run that completed on that device
     * used 1 thread + BASIC_OPT, so 32-bit recognition (recCh/recKo) uses it from the first
     * run, normal and safe alike. Detection and 64-bit keep the normal options. The Chinese
     * recognizer is the float file or none (cfg line shows which): int8Ok is ignored, the
     * INT8 file returns blank on every time step.
     */
    static Choice choose(boolean is64, boolean safe, int threads, boolean floatOk,
                         boolean int8Ok) {
        int normal = Math.max(1, Math.min(2, threads));
        OrtSession.SessionOptions.OptLevel all = OrtSession.SessionOptions.OptLevel.ALL_OPT;
        String model = floatOk ? CreditsModels.REC_CH_NAME : "";
        return new Choice(normal, all, is64 ? normal : 1,
                is64 ? all : OrtSession.SessionOptions.OptLevel.BASIC_OPT, model);
    }

    /** Exact one-time config line (see choose). */
    static String cfgLine(boolean is64, boolean safe, Choice c) {
        return "credits-text ort cfg abi32=" + !is64 + " safe=" + safe
                + " det=" + c.detThreads + "/" + c.detOpt.name()
                + " rec=" + c.recThreads + "/" + c.recOpt.name()
                + " recModel=" + c.recModel;
    }

    private synchronized Choice choice() {
        if (choice == null) {
            boolean floatOk = CreditsModels.verified(
                    new File(dir, CreditsModels.REC_CH_NAME), CreditsModels.recFloatPin());
            choice = choose(is64, safe, threads, floatOk, false);
        }
        return choice;
    }

    private synchronized void logCfgOnce() {
        if (!cfgLogged) {
            cfgLogged = true;
            logLine(cfgLine(is64, safe, choice()));
        }
    }

    /**
     * Exact ORT 1.22.0 names (javap): setIntraOpNumThreads, setInterOpNumThreads,
     * setOptimizationLevel, setCPUArenaAllocator, setMemoryPatternOptimization.
     * 32-bit disables arena + memory-pattern in every mode; inter stays 1.
     */
    static void applyOptions(OrtSession.SessionOptions o, int threads,
                             OrtSession.SessionOptions.OptLevel opt, boolean is64)
            throws Exception {
        o.setIntraOpNumThreads(Math.max(1, Math.min(2, threads)));
        o.setInterOpNumThreads(1);
        o.setOptimizationLevel(opt);
        if (!is64) {
            o.setCPUArenaAllocator(false);
            o.setMemoryPatternOptimization(false);
        }
    }

    static void applySessionOptions(OrtSession.SessionOptions o, int threads, boolean is64)
            throws Exception {
        applySessionOptions(o, threads, is64, false);
    }

    /** Detection options: the normal requested threads and full graph optimisation. */
    static void applySessionOptions(OrtSession.SessionOptions o, int threads, boolean is64,
                                    boolean safe) throws Exception {
        Choice c = choose(is64, safe, threads, false, false);
        applyOptions(o, c.detThreads, c.detOpt, is64);
    }

    public static OrtBackend open(File dir, int threads) throws Exception {
        return open(dir, threads, true);
    }

    public static OrtBackend open(File dir, int threads, boolean korean) throws Exception {
        return open(dir, threads, korean, false);
    }

    public static OrtBackend open(File dir, int threads, boolean korean, boolean safe)
            throws Exception {
        // The verified native pair first (System.load core then JNI, then the ORT init steps
        // without loadLibrary): must run BEFORE the first ai.onnxruntime call. Idempotent per process.
        CreditsModels.loadNative(dir);
        OrtEnvironment env = OrtEnvironment.getEnvironment();
        boolean is64 = is64BitProcess();
        String[] ch = readDict(new File(dir, "ch_dict.txt"));
        String[] ko = korean ? readDict(new File(dir, "ko_dict.txt")) : new String[]{" "};
        // Sessions lazy: created on first detect/recognize, closed at end of scan.
        return new OrtBackend(env, dir, threads, korean, is64, safe, null, null, null, ch, ko);
    }

    /**
     * Builds the sessions on a background thread so their creation overlaps the container
     * open and the first frame's read and decode (the first frames waited 18 s on the TV).
     * Failures are left to the first real use, which retries and throws as before.
     */
    public void warmUpAsync() {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    ensureDet();
                    ensureRecCh();
                    ensureRecKo();
                } catch (Throwable ignored) {
                    // The scan thread meets the same failure on first use.
                }
            }
        }, "credits-text-warmup");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static void logLine(String msg) {
        try {
            android.util.Log.i("credits-text", msg);
        } catch (Throwable ignored) {
            // Logging only (PC stubs).
        }
    }

    /**
     * An exact-size, native-order direct buffer holding a copy of data at position 0 (the tensor
     * never reads a heap array or a sliced view). ORT 1.22 itself copies a heap FloatBuffer into
     * such a buffer (OrtUtil.prepareBuffer, javap); doing it here makes the buffer ours and its
     * lifetime the tensor's.
     */
    static FloatBuffer directFloats(float[] data) {
        FloatBuffer fb = ByteBuffer.allocateDirect(data.length * 4).order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        fb.put(data);
        fb.rewind();
        return fb;
    }

    /** Rejects a tensor whose shape does not match its data or is empty, negative or huge, before ORT sees it. */
    static void checkShape(long[] shape, int length) throws java.io.IOException {
        if (shape == null || shape.length == 0) {
            throw new java.io.IOException("bad-shape rank");
        }
        long n = 1;
        for (long d : shape) {
            if (d <= 0 || d > Integer.MAX_VALUE) {
                throw new java.io.IOException("bad-shape dim=" + d);
            }
            n *= d;
            if (n > Integer.MAX_VALUE) {
                throw new java.io.IOException("bad-shape size");
            }
        }
        if (n != length) {
            throw new java.io.IOException("bad-shape len=" + length + " want=" + n);
        }
        if (n * 4L > MAX_TENSOR_BYTES) {
            throw new java.io.IOException("bad-shape bytes=" + n * 4L);
        }
    }

    /** The Buffer.address field, read once; null where the runtime forbids it (log only). */
    private static final java.lang.reflect.Field ADDRESS_FIELD = addressField();

    private static java.lang.reflect.Field addressField() {
        try {
            java.lang.reflect.Field f = java.nio.Buffer.class.getDeclaredField("address");
            f.setAccessible(true);
            return f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Address mod 8 of a direct buffer at its current position, or -1 when it cannot be
     * read (heap buffer, no field access, or a wrapper reporting address 0). Log only.
     */
    static long addrMod8(FloatBuffer fb) {
        if (fb == null || !fb.isDirect() || ADDRESS_FIELD == null) {
            return -1;
        }
        try {
            long a = ADDRESS_FIELD.getLong(fb);
            if (a == 0L) {
                return -1;
            }
            return (a + ((long) fb.position() << 2)) & 7L;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /**
     * One line before each native run, so one more device crash names the stage, the model
     * file, the input buffer size and its alignment: "credits-text ort stage=.. model=..
     * cap=.. capBytes=.. pos=.. direct=.. addrMod8=.. shape=..".
     */
    private static void logNativeCall(String stage, String model, FloatBuffer fb, long[] shape,
                                      int threads, String opt) {
        StringBuilder sb = new StringBuilder("credits-text ort stage=").append(stage)
                .append(" model=").append(model)
                .append(" threads=").append(threads)
                .append(" opt=").append(opt)
                .append(" cap=").append(fb.capacity())
                .append(" capBytes=").append(fb.capacity() * 4L)
                .append(" pos=").append(fb.position())
                .append(" direct=").append(fb.isDirect())
                .append(" addrMod8=").append(addrMod8(fb))
                .append(" shape=");
        for (int i = 0; i < shape.length; i++) {
            if (i > 0) {
                sb.append('x');
            }
            sb.append(shape[i]);
        }
        logLine(sb.toString());
    }

    private OnnxTensor tensorOf(float[] data, long[] shape, String stage, String model)
            throws Exception {
        checkShape(shape, data.length);
        FloatBuffer fb = directFloats(data);
        Choice c = choice();
        boolean rec = !"det".equals(stage);
        logNativeCall(stage, model, fb, shape,
                rec ? c.recThreads : c.detThreads,
                (rec ? c.recOpt : c.detOpt).name());
        return OnnxTensor.createTensor(env, fb, shape);
    }

    /** One run under the session's lock: close() waits for it instead of freeing the session under it. */
    private OrtSession.Result runLocked(Object lock, OrtSession sess, OnnxTensor t) throws Exception {
        synchronized (lock) {
            if (closed) {
                throw new java.io.IOException("closed");
            }
            return sess.run(Collections.singletonMap("x", t));
        }
    }

    private static void logSession(String what, long t0) {
        try {
            android.util.Log.i("credits-text", "credits-text session " + what + " ms="
                    + (System.nanoTime() - t0) / 1000000L);
        } catch (Throwable ignored) {
            // Logging only (PC stubs).
        }
    }

    private OrtSession ensureDet() throws Exception {
        synchronized (detLock) {
            if (closed) throw new java.io.IOException("closed");
            if (det == null) {
                long t0 = System.nanoTime();
                logCfgOnce();
                OrtSession.SessionOptions o = new OrtSession.SessionOptions();
                applyOptions(o, choice().detThreads, choice().detOpt, is64);
                det = env.createSession(new File(dir, CreditsModels.DET_NAME).getAbsolutePath(),
                        o);
                logSession("det", t0);
            }
            return det;
        }
    }

    private OrtSession ensureRecCh() throws Exception {
        synchronized (recChLock) {
            return ensureRecChLocked();
        }
    }

    private OrtSession ensureRecChLocked() throws Exception {
        if (closed) throw new java.io.IOException("closed");
        if (recCh == null) {
            long t0 = System.nanoTime();
            logCfgOnce();
            // The float file or nothing: a missing or present-but-bad file means no
            // Chinese strings (runRec returns empties), never a failed scan.
            Choice c = choice();
            if (c.recModel.isEmpty()) {
                return null;
            }
            File use = new File(dir, c.recModel);
            recChModel = use.getName();
            OrtSession.SessionOptions o = new OrtSession.SessionOptions();
            applyOptions(o, c.recThreads, c.recOpt, is64);
            recCh = env.createSession(use.getAbsolutePath(), o);
            logSession("recCh", t0);
        }
        return recCh;
    }

    private OrtSession ensureRecKo() throws Exception {
        synchronized (recKoLock) {
            if (!korean) return null;
            if (closed) throw new java.io.IOException("closed");
            if (recKo == null) {
                long t0 = System.nanoTime();
                logCfgOnce();
                OrtSession.SessionOptions o = new OrtSession.SessionOptions();
                applyOptions(o, choice().recThreads, choice().recOpt, is64);
                recKo = env.createSession(
                        new File(dir, CreditsModels.REC_KO_NAME).getAbsolutePath(), o);
                logSession("recKo", t0);
            }
            return recKo;
        }
    }

    /** splitlines semantics (no trailing empty) + one trailing ' ' (step-1 Models.readDict). */
    static String[] readDict(File p) throws Exception {
        String all = new String(java.nio.file.Files.readAllBytes(p.toPath()), "UTF-8");
        String[] raw = all.split("\r\n|\r|\n");
        List<String> out = new ArrayList<String>();
        for (String s : raw) {
            out.add(s);
        }
        out.add(" ");
        return out.toArray(new String[0]);
    }

    /** Detection on 640x352 RGB: boxes + outside-box gray stats (bench3 cache row equivalent). */
    public DetOut detect(byte[] rgb) throws Exception {
        long t0 = System.nanoTime();
        float[] chw = ImageUtil.detNormChw(rgb, DET_W, DET_H);
        float[] prob = new float[DET_W * DET_H];
        OrtSession sess = ensureDet();
        try (OnnxTensor t = tensorOf(chw, new long[]{1, 3, DET_H, DET_W}, "det",
                CreditsModels.DET_NAME);
             OrtSession.Result r = runLocked(detLock, sess, t)) {
            OnnxValue val = r.get(0);
            FloatBuffer fb = (val instanceof OnnxTensor) ? floatBufferOf(val) : null;
            if (fb != null) {
                copyProb(fb, prob);
            } else {
                float[][][][] p = (float[][][][]) val.getValue();
                for (int y = 0; y < DET_H; y++) {
                    System.arraycopy(p[0][0][y], 0, prob, y * DET_W, DET_W);
                }
            }
        }
        List<Box> boxes = DbPost.decode(prob, DET_W, DET_H, DET_W, DET_H);
        double[] ms = grayOutside(rgb, boxes);
        DetOut d = new DetOut();
        d.boxes.addAll(boxes);
        d.meanOut = ms[0];
        d.stdOut = ms[1];
        d.ms = (System.nanoTime() - t0) / 1000000L;
        return d;
    }

    public static final class DetOut {
        public final List<Box> boxes = new ArrayList<Box>();
        public double meanOut;
        public double stdOut;
        public long ms;
    }

    /** PIL-L gray mean/std outside boxes (step-1 CreditsReader.grayOutside). */
    static double[] grayOutside(byte[] rgb, List<Box> boxes) {
        int w = DET_W, h = DET_H;
        boolean[] inBox = new boolean[w * h];
        for (Box b : boxes) {
            int x0 = Math.max(0, Math.min(w, (int) Math.round(b.x0 * w)));
            int y0 = Math.max(0, Math.min(h, (int) Math.round(b.y0 * h)));
            int x1 = Math.max(0, Math.min(w, (int) Math.round(b.x1 * w)));
            int y1 = Math.max(0, Math.min(h, (int) Math.round(b.y1 * h)));
            for (int y = y0; y < y1; y++) {
                for (int x = x0; x < x1; x++) {
                    inBox[y * w + x] = true;
                }
            }
        }
        long n = 0;
        double sum = 0, sum2 = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (!inBox[y * w + x]) {
                    int p = (y * w + x) * 3;
                    int g = ImageUtil.luma(rgb[p] & 0xFF, rgb[p + 1] & 0xFF, rgb[p + 2] & 0xFF);
                    sum += g;
                    sum2 += (double) g * g;
                    n++;
                }
            }
        }
        if (n == 0) {
            for (int i = 0; i < w * h; i++) {
                int p = i * 3;
                int g = ImageUtil.luma(rgb[p] & 0xFF, rgb[p + 1] & 0xFF, rgb[p + 2] & 0xFF);
                sum += g;
                sum2 += (double) g * g;
            }
            n = (long) w * h;
        }
        double mean = sum / n;
        double var = Math.max(0, sum2 / n - mean * mean);
        return new double[]{mean, Math.sqrt(var)};
    }

    /** Recognition for one frame's boxes (streaming path: per-frame groups of 6, aspect-sorted). */
    public RecOut recognize(byte[] rgb, List<Box> boxes) throws Exception {
        long t0 = System.nanoTime();
        RecOut out = new RecOut();
        int n = boxes.size();
        int m = Math.min(n, safe ? SAFE_REC_BOXES : MAX_REC_BOXES);
        if (m < n) {
            logLine("credits-text rec capped boxes=" + n + " max=" + m);
        }
        List<byte[]> crops = new ArrayList<byte[]>(m);
        List<int[]> wh = new ArrayList<int[]>(m);
        for (Box b : boxes.subList(0, m)) {
            int xa = Math.max(0, (int) (b.x0 * DET_W) - 2);
            int ya = Math.max(0, (int) (b.y0 * DET_H) - 2);
            int xb = Math.min(DET_W, (int) (b.x1 * DET_W) + 2);
            int yb = Math.min(DET_H, (int) (b.y1 * DET_H) + 2);
            wh.add(new int[]{Math.max(0, xb - xa), Math.max(0, yb - ya)});
            crops.add(RecPre.cropBgr(b, rgb, DET_W, DET_H));
        }
        out.ch = fill(runRec(crops, wh, true), n);
        if (korean) {
            out.ko = fill(runRec(crops, wh, false), n);
        } else {
            out.ko = new ArrayList<String>(Collections.nCopies(n, ""));
        }
        out.ms = (System.nanoTime() - t0) / 1000000L;
        return out;
    }

    /** The recognised strings of the first boxes, followed by empty strings up to n (boxes past the cap). */
    static List<String> fill(List<String> got, int n) {
        List<String> out = new ArrayList<String>(got);
        while (out.size() < n) {
            out.add("");
        }
        return out;
    }

    public static final class RecOut {
        public List<String> ch = new ArrayList<String>();
        public List<String> ko = new ArrayList<String>();
        public long ms;
    }

    /**
     * Width-bucketed groups of crop indices: sort by aspect ratio w/h ascending and
     * start a new sub-batch whenever the ratio exceeds 1.8 * groupMinRatio or the
     * group already holds 6 crops. Narrow names then run at their true width
     * (~240 px) instead of being zero-padded to the widest crop (2400 px).
     * Pure, for tests and {@link #runRec}.
     */
    public static List<List<Integer>> splitRecGroups(List<int[]> wh) {
        List<Integer> all = new ArrayList<Integer>();
        for (int i = 0; i < wh.size(); i++) {
            all.add(i);
        }
        return splitIndices(all, wh);
    }

    static List<List<Integer>> splitIndices(List<Integer> valid, List<int[]> wh) {
        List<Integer> sorted = new ArrayList<Integer>(valid);
        Collections.sort(sorted, new java.util.Comparator<Integer>() {
            @Override
            public int compare(Integer a, Integer b) {
                double ra = (double) wh.get(a)[0] / Math.max(1, wh.get(a)[1]);
                double rb = (double) wh.get(b)[0] / Math.max(1, wh.get(b)[1]);
                return Double.compare(ra, rb);
            }
        });
        List<List<Integer>> groups = new ArrayList<List<Integer>>();
        List<Integer> cur = null;
        double groupMin = 0;
        for (int idx : sorted) {
            double r = (double) wh.get(idx)[0] / Math.max(1, wh.get(idx)[1]);
            if (cur == null || cur.size() >= 6 || r > 1.8 * groupMin) {
                cur = new ArrayList<Integer>();
                groups.add(cur);
                groupMin = r;
            }
            cur.add(idx);
        }
        return groups;
    }

    List<String> runRec(List<byte[]> crops, List<int[]> wh, boolean ch) throws Exception {
        if (!ch && !korean) {
            return new ArrayList<String>(Collections.nCopies(crops.size(), ""));
        }
        int n = crops.size();
        List<String> res = new ArrayList<String>(Collections.nCopies(n, ""));
        List<Integer> valid = new ArrayList<Integer>();
        for (int i = 0; i < n; i++) {
            if (wh.get(i)[0] >= 2 && wh.get(i)[1] >= 2) {
                valid.add(i);
            }
        }
        OrtSession sess = ch ? ensureRecCh() : ensureRecKo();
        if (sess == null) {
            return res;
        }
        String[] chars = ch ? chChars : koChars;
        for (List<Integer> grp : splitIndices(valid, wh)) {
            List<byte[]> bc = new ArrayList<byte[]>();
            List<int[]> bw = new ArrayList<int[]>();
            for (int i : grp) {
                bc.add(crops.get(i));
                bw.add(wh.get(i));
            }
            RecPre.Batch b = safe
                    ? RecPre.makeBatch(bc, bw, RecPre.SAFE_PAD_W, RecPre.SAFE_PAD_STEP)
                    : RecPre.makeBatch(bc, bw);
            List<String> texts;
            try (OnnxTensor t = tensorOf(b.nchw(), b.shape(), ch ? "recCh" : "recKo",
                    ch ? recChModel : CreditsModels.REC_KO_NAME);
                 OrtSession.Result r = runLocked(ch ? recChLock : recKoLock, sess, t)) {
                texts = recTexts(r.get(0), chars);
            }
            for (int k = 0; k < grp.size(); k++) {
                res.set(grp.get(b.order[k]), texts.get(k));
            }
        }
        return res;
    }

    /**
     * Recognition strings for one rec batch. Prefers the tensor's direct
     * {@link FloatBuffer} (no boxed {@code float[][][]} allocation through JNI
     * {@code getValue()} for the ~[6, steps, classes] logits); falls back to
     * {@code getValue()} when the buffer is unavailable. Greedy collapse matches
     * {@link Ctc#decode(float[][], String[])} exactly (same argmax, blank/drop
     * rules, {@code chars[best - 1]} indexing).
     */
    static List<String> recTexts(OnnxValue val, String[] chars) throws Exception {
        if (val instanceof OnnxTensor) {
            OnnxTensor tensor = (OnnxTensor) val;
            long[] shape = tensor.getInfo().getShape();
            FloatBuffer fb = floatBufferOf(val);
            if (fb != null && shape != null && shape.length == 3 && shape[0] >= 0
                    && shape[0] <= Integer.MAX_VALUE) {
                int bb = (int) shape[0];
                int steps = (int) shape[1];
                int classes = (int) shape[2];
                List<String> out = new ArrayList<String>(bb);
                for (int i = 0; i < bb; i++) {
                    out.add(ctcGreedyFromBuffer(fb, i * steps * classes, steps,
                            classes, chars));
                }
                return out;
            }
        }
        float[][][] logits = (float[][][]) val.getValue();
        List<String> out = new ArrayList<String>(logits.length);
        for (int i = 0; i < logits.length; i++) {
            out.add(Ctc.decode(logits[i], chars).text);
        }
        return out;
    }

    /** Null when the value has no direct float buffer (caller falls back). */
    static FloatBuffer floatBufferOf(OnnxValue val) {
        try {
            if (val instanceof OnnxTensor) {
                return ((OnnxTensor) val).getFloatBuffer();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Bulk tensor read into a detection plane (returns samples copied). */
    static int copyProb(FloatBuffer fb, float[] prob) {
        int n = Math.min(prob.length, fb.remaining());
        fb.get(prob, 0, n);
        return n;
    }

    /**
     * CTC greedy over a flat row-major logits view, identical to
     * {@link Ctc#decode(float[][], String[])} (strict argmax, blank class 0,
     * consecutive-duplicate drop with {@code prev = -1} start, chars[best - 1]).
     */
    static String ctcGreedyFromBuffer(FloatBuffer fb, int baseOffset, int steps,
                                      int classes, String[] chars) {
        StringBuilder sb = new StringBuilder();
        int prev = -1;
        for (int t = 0; t < steps; t++) {
            int rowOff = baseOffset + t * classes;
            int best = 0;
            float bestVal = fb.get(rowOff);
            for (int c = 1; c < classes; c++) {
                float v = fb.get(rowOff + c);
                if (v > bestVal) {
                    bestVal = v;
                    best = c;
                }
            }
            if (best == 0 || best == prev) {
                prev = best;
                continue;
            }
            prev = best;
            sb.append(chars[best - 1]);
        }
        return sb.toString();
    }

    @Override
    public void close() {
        closed = true;
        // Each lock waits out a session still being built by the warm-up thread.
        synchronized (detLock) {
            try {
                if (det != null) det.close();
            } catch (Exception ignored) {
            }
            det = null;
        }
        synchronized (recChLock) {
            try {
                if (recCh != null) recCh.close();
            } catch (Exception ignored) {
            }
            recCh = null;
        }
        synchronized (recKoLock) {
            try {
                if (recKo != null) recKo.close();
            } catch (Exception ignored) {
            }
            recKo = null;
        }
        // env is the process-wide OrtEnvironment singleton from getEnvironment()
        // (shared across scans): never close it here.
    }
}
