package dev.mozkey.bridge;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Glide (swipe) input on the Japanese romaji QWERTY keys, decoded by Sumire
 * (KazumaProject/JapaneseKeyboard, MIT): libsumire.so and its models in assets/mozkey/glide/.
 *
 * A touch that starts on a letter key goes to Gboard as usual; once it travels far enough it is
 * taken back from Gboard (a cancel) and becomes a glide. While it moves, the strip shows, faint,
 * the reading a release would type (the model reads the whole path again and again; what it
 * settles on often differs from the keys crossed, rightly). On release the reading is typed into
 * Gboard once, as romaji key taps, so the sentence, live conversion and candidates are Gboard's
 * and Mozkey's own. Resting a beat on Backspace deletes the preview's last character and the
 * glide goes on; released off the keyboard, nothing is typed.
 */
final class Glide {
    private static final String TAG = "MozkeyBridge";
    private static final String ASSET_LIB = "mozkey/libsumire.so";
    private static final String ASSET_SGM = "mozkey/glide/sumire_glide_v1.sgm";
    private static final String ASSET_SLM = "mozkey/glide/sumire_kana_v1.slm";
    private static final long DECODE_EVERY_MS = 90;
    private static final long BS_FIRST_MS = 450;
    private static final long BS_REPEAT_MS = 380;
    private static final long TRAIL_MS = 300;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();

    private static native long nativeCreate(byte[] sgm, byte[] slm);
    private static native void nativeSetLayout(long handle, float[] coords, byte[] mask);
    private static native String[] nativeDecode(long handle, float[] packed, int topK);

    private static volatile long handle;
    private static volatile boolean loading, failed;

    private static Frame frame;
    private static View gboard;
    private static Overlay overlay;

    // ---- keys (wrapper coordinates: the key views, which reach past the key as drawn)
    private static final Map<Character, RectF> keys = new HashMap<>();
    private static RectF backspace;
    private static final RectF letters = new RectF();
    private static String layoutKey = "";
    private static String lastKeysTrace = "";
    private static View sampleKey;                       // a letter key view, to measure the drawn key
    private static final RectF drawnInset = new RectF();  // view edge to drawn key, per side
    private static float drawnRadius = -1;
    private static String measuredFor = "";

    // ---- touch
    private static final int IDLE = 0, TRACK = 1, GLIDE = 2, SWALLOW = 3;
    /**
     * Shorter than this from touch to release is a tap whose finger slid, not a glide (recorded:
     * slid taps took 72 to 93 ms, the shortest real glide 219 ms). A second finger within this time
     * is typing with two fingers.
     */
    private static final long SHORT_GLIDE_MS = 150;
    private static int state = IDLE;
    private static float downX, downY;
    private static long tBase;              // event times are kept relative to the touch's start
    private static boolean injecting;

    // ---- glide
    private static final List<float[]> seg = new ArrayList<>();      // {x, y, t} of this part
    private static final List<float[]> trail = new ArrayList<>();
    private static String committed = "";   // the reading of parts before Backspace rests
    private static String live = "";        // this part's reading, as a release would type it
    private static boolean decodeBusy;
    private static long lastDecodeAt;
    private static int generation;
    private static boolean inBs, cancelZone;
    private static long bsEnterAt, bsNextAt;
    private static String bsBase;           // the reading before the finger went for Backspace
    private static boolean bsTouched;       // Backspace deleted something in this rest
    private static boolean waitLetter;      // after a rest on Backspace: a new part starts on a letter
    private static int bsCount;             // Backspace rests in this glide (records: its parts)
    private static float[] lastCoords = new float[27 * 2];  // the layout Sumire has (records)
    private static byte[] lastMask = new byte[27];

    private Glide() {}

    // ------------------------------------------------------------------ hooks

    /** The wrapper over Gboard's view: hands touches to the glide first. */
    static final class Frame extends FrameLayout {
        Frame(Context c) {
            super(c);
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            TutorialNotice.window(visibility == VISIBLE);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            if (injecting) return super.dispatchTouchEvent(ev);
            GlassLayer.touch(ev);
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN && !SegmentStrip.onStrip(ev.getX(), ev.getY())) {
                TutorialNotice.typed();
            }
            return FitKeyboard.active() ? FitKeyboard.onTouch(ev) : pass(ev);
        }

        /** A touch on Gboard's own keys: Enter swipe, long presses and glides first, then Gboard. */
        boolean pass(MotionEvent ev) {
            boolean swiped;
            try {
                swiped = EnterSwipe.onTouch(ev);
            } catch (Throwable t) {
                Log.e(TAG, "enter swipe touch", t);
                swiped = false;
            }
            if (swiped) return true;
            boolean held;
            try {
                held = LongPress.onTouch(ev);
            } catch (Throwable t) {
                Log.e(TAG, "long press touch", t);
                held = false;
            }
            if (held) return true;
            boolean mine;
            try {
                mine = onTouch(ev);
            } catch (Throwable t) {
                Log.e(TAG, "glide touch", t);
                state = IDLE;
                mine = false;
            }
            return mine || super.dispatchTouchEvent(ev);
        }

        boolean toGboard(MotionEvent ev) {
            return super.dispatchTouchEvent(ev);
        }
    }

    /** Called when the strip wraps Gboard's view. */
    static void attach(Frame f, View gboardView) {
        frame = f;
        gboard = gboardView;
        EnterSwipe.attach(f, gboardView);
        LongPress.attach(f, gboardView);
        if (InputMode.simple()) return;  // it types through Mozkey
        if (!DataAssets.hasAsset(f.getContext(), ASSET_SGM)) return;  // built without glide
        if (overlay == null || overlay.getContext() != f.getContext()) overlay = new Overlay(f.getContext());
        if (overlay.getParent() instanceof ViewGroup) ((ViewGroup) overlay.getParent()).removeView(overlay);
        f.addView(overlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        load(f.getContext().getApplicationContext() != null ? f.getContext().getApplicationContext() : f.getContext());
        showIdle();
    }

    /** A long-press popup took this touch: a glide may not start from it. */
    static void dropTouch() {
        if (state == TRACK) state = IDLE;
    }

    /** Settings changed: the prompt shows or goes. */
    static void onSettingsChanged() {
        main.post(() -> {
            pairStep = 0;
            lastGlide = null;
            if (frame != null && state == IDLE) showIdle();
        });
    }

    /** Between glides: the prompt in prompt mode, else the sentence. */
    private static void showIdle() {
        if (frame != null && GlideLog.promptMode(frame.getContext())) {
            Context ctx = frame.getContext();
            String text = promptReading(ctx);
            if (GlideLog.pairMode(ctx)) {
                String[] parts = GlideLog.pairParts(GlideLog.prompt(ctx));
                text = pairStep == 0 ? "［" + parts[0] + "］" + parts[1] : parts[0] + "［" + parts[1] + "］";
            }
            SegmentStrip.glidePreview("お題 " + GlideLog.promptNumber(ctx) + "/" + GlideLog.promptCount(ctx)
                + "　" + text);
        } else {
            SegmentStrip.glidePreview(null);
        }
    }

    private static String promptReading(Context ctx) {
        String p = GlideLog.prompt(ctx);
        if (GlideLog.pairMode(ctx)) return GlideLog.pairParts(p)[pairStep];
        return p.substring(p.indexOf(':') + 1);
    }

    private static void load(Context ctx) {
        if (handle != 0 || loading || failed) return;
        loading = true;
        worker.execute(() -> {
            try {
                if (DataAssets.hasAsset(ctx, ASSET_LIB)) {
                    // Local test builds carry the library as an asset.
                    File lib = DataAssets.extractAsset(ctx, ASSET_LIB, new File(DataAssets.dataDir(ctx), "libsumire.so"));
                    System.load(lib.getAbsolutePath());
                } else {
                    System.loadLibrary("sumire");  // lib/arm64-v8a/ (MozkeyNativeLibsResourcePatch)
                }
                long h = nativeCreate(readAsset(ctx, ASSET_SGM), readAsset(ctx, ASSET_SLM));
                if (h == 0) throw new IllegalStateException("nativeCreate failed");
                handle = h;
                MozkeyBridge.trace("glide engine loaded");
            } catch (Throwable t) {
                failed = true;
                Log.e(TAG, "glide engine", t);
                MozkeyBridge.trace("glide engine failed " + t);
            } finally {
                loading = false;
            }
        });
    }

    private static byte[] readAsset(Context ctx, String path) throws Exception {
        try (InputStream in = ctx.getAssets().open(path)) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(1 << 20);
            byte[] b = new byte[1 << 16];
            int n;
            while ((n = in.read(b)) > 0) out.write(b, 0, n);
            return out.toByteArray();
        }
    }

    // ------------------------------------------------------------------ touch

    private static boolean onTouch(MotionEvent ev) {
        if (overlay == null) return false;
        int action = ev.getActionMasked();
        float x = ev.getX(), y = ev.getY();
        long t = ev.getEventTime();
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                state = IDLE;
                // Docked only for now: floating keys can sit in a window of their own.
                if (handle == 0 || SegmentStrip.keyboardTop() < 0
                    || !gboardPref(GBOARD_GLIDE)
                    || !japanese() || !scanKeys() || !romaji()) return false;
                if (letterAt(x, y) == 0) return false;
                state = TRACK;
                downX = x;
                downY = y;
                tBase = t;
                seg.clear();
                trail.clear();
                seg.add(new float[] {x, y, 0});
                return false;
            }
            case MotionEvent.ACTION_MOVE:
                if (state == SWALLOW) return true;
                if (state == TRACK) {
                    seg.add(new float[] {x, y, t - tBase});
                    if (Math.hypot(x - downX, y - downY) < keyWidth() * 0.6f) return false;
                    startGlide(ev);
                    return true;
                }
                if (state == GLIDE) {
                    for (int i = 0; i < ev.getHistorySize(); i++) {
                        move(ev.getHistoricalX(i), ev.getHistoricalY(i), ev.getHistoricalEventTime(i));
                    }
                    move(x, y, t);
                    return true;
                }
                return false;
            case MotionEvent.ACTION_POINTER_DOWN:
                if (state == TRACK) state = IDLE;
                if (state == GLIDE && t - tBase < SHORT_GLIDE_MS && bsCount == 0) {
                    // Typing with two fingers, not a glide: the first finger's key, then this one's.
                    int i = ev.getActionIndex();
                    asTaps(new float[] {downX, downY}, new float[] {ev.getX(i), ev.getY(i)}, "second finger");
                    state = SWALLOW;  // the rest of this touch is spent
                    return true;
                }
                return state == GLIDE || state == SWALLOW;
            case MotionEvent.ACTION_POINTER_UP:
                return state == GLIDE || state == SWALLOW;
            case MotionEvent.ACTION_UP: {
                int s = state;
                state = IDLE;
                if (s == GLIDE && t - tBase < SHORT_GLIDE_MS && bsCount == 0) {
                    // Too short for a glide: a tap whose finger slid. The key it went down on.
                    asTaps(new float[] {downX, downY}, null, "short");
                    return true;
                }
                if (s == GLIDE) {
                    finish(false);
                    return true;
                }
                return s == SWALLOW;
            }
            case MotionEvent.ACTION_CANCEL: {
                int s = state;
                state = IDLE;
                if (s == GLIDE) finish(true);
                return s == GLIDE || s == SWALLOW;
            }
            default:
                return state == GLIDE || state == SWALLOW;
        }
    }

    /**
     * Not a glide after all: drops it (Gboard had its touch cancelled) and taps the keys under
     * [first] and [second] (null: none) instead.
     */
    private static void asTaps(float[] first, float[] second, String why) {
        main.removeCallbacks(TICK);
        ++generation;
        MozkeyBridge.trace("glide -> taps (" + why + ")");
        reset();
        List<RectF> taps = new ArrayList<>();
        taps.add(new RectF(first[0], first[1], first[0], first[1]));
        if (second != null) taps.add(new RectF(second[0], second[1], second[0], second[1]));
        main.post(() -> tapAll(taps));
    }

    private static void startGlide(MotionEvent ev) {
        MotionEvent c = MotionEvent.obtain(ev);
        c.setAction(MotionEvent.ACTION_CANCEL);
        frame.toGboard(c);
        c.recycle();
        state = GLIDE;
        generation++;
        committed = "";
        live = "";
        bsBase = null;
        inBs = cancelZone = waitLetter = false;
        bsCount = 0;
        decodeBusy = false;
        lastDecodeAt = 0;
        for (float[] p : seg) trail.add(p);
        showPreview();
        overlay.invalidate();
        requestDecode();
        main.removeCallbacks(TICK);
        main.post(TICK);
    }

    private static void showPreview() {
        if (frame != null && GlideLog.promptMode(frame.getContext())) {
            SegmentStrip.glidePreview(promptReading(frame.getContext()) + " ← " + committed + live);
            return;
        }
        SegmentStrip.glidePreview(committed + live);
    }

    private static void move(float x, float y, long t) {
        trail.add(new float[] {x, y, t - tBase});
        boolean out = y < letters.top - keyHeight() * 1.3f || y > frame.getHeight() + keyHeight()
            || x < letters.left - keyWidth() || x > letters.right + keyWidth();
        if (out != cancelZone) {
            cancelZone = out;
            overlay.invalidate();
        }
        boolean bs = backspace != null && backspace.contains(x, y);
        if (bs && !inBs) enterBs(t);
        else if (!bs && inBs) leaveBs();
        if (inBs) {
            checkBs(t);
            return;
        }
        if (waitLetter) {
            if (letterAt(x, y) == 0) return;
            waitLetter = false;
            seg.clear();
            live = "";
        }
        seg.add(new float[] {x, y, t - tBase});
        if (t - lastDecodeAt >= DECODE_EVERY_MS) requestDecode();
    }

    /**
     * The finger reached Backspace: read the path again up to where it turned for Backspace,
     * so keys only crossed on the way are not part of what gets deleted from.
     */
    private static void enterBs(long t) {
        bsCount++;
        inBs = true;
        bsTouched = false;
        bsEnterAt = t;
        bsNextAt = t + BS_FIRST_MS;
        bsBase = null;
        overlay.invalidate();
        final String before = committed;
        if (waitLetter) {  // nothing glided since the last rest
            bsBase = before;
            return;
        }
        List<float[]> part = new ArrayList<>(seg.subList(0, cutBeforeBs()));
        if (part.size() < 2) {
            bsBase = part.isEmpty() ? before : before + live;
            return;
        }
        final int gen = generation;
        final float[] packed = pack(part);
        worker.execute(() -> {
            String[] rows = decode(packed, 1);
            main.post(() -> {
                if (gen != generation || !inBs) return;
                bsBase = before + best(rows);
                committed = before;
                live = best(rows);
                showPreview();
            });
        });
    }

    /** Where the path turned last before it went straight for Backspace. */
    private static int cutBeforeBs() {
        int n = seg.size();
        if (n < 4) return n;
        float[] e = seg.get(n - 1);
        double heading = Math.atan2(e[1] - seg.get(n - 3)[1], e[0] - seg.get(n - 3)[0]);
        for (int i = n - 3; i >= 1; i--) {
            float[] a = seg.get(i - 1), b = seg.get(i);
            if (Math.hypot(b[0] - a[0], b[1] - a[1]) < 1) continue;
            double h = Math.atan2(b[1] - a[1], b[0] - a[0]);
            double d = Math.abs(Math.atan2(Math.sin(h - heading), Math.cos(h - heading)));
            if (d > Math.toRadians(40)) return i + 1;
        }
        return n;
    }

    /**
     * A beat on Backspace: the preview's last character goes. With nothing in the preview, the
     * sentence's last character goes instead (a Backspace tap).
     */
    private static void checkBs(long t) {
        if (!inBs || t < bsNextAt || bsBase == null) return;
        bsNextAt = t + BS_REPEAT_MS;
        if (bsBase.isEmpty()) {
            tapBackspace(1);
        } else {
            bsBase = bsBase.substring(0, bsBase.offsetByCodePoints(bsBase.length(), -1));
        }
        committed = bsBase;
        live = "";
        seg.clear();
        bsTouched = true;
        waitLetter = true;
        showPreview();
        overlay.bsPulse(SystemClock.uptimeMillis());
        overlay.invalidate();
    }

    private static void leaveBs() {
        inBs = false;
        overlay.invalidate();
    }

    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            if (state != GLIDE) return;
            if (inBs) checkBs(SystemClock.uptimeMillis());
            overlay.invalidate();
            main.postDelayed(this, 16);
        }
    };

    // ------------------------------------------------------------------ decoding

    /** While the finger moves: the whole read, as a release would make it, for the preview. */
    private static void requestDecode() {
        if (decodeBusy || seg.size() < 2 || handle == 0) return;
        decodeBusy = true;
        lastDecodeAt = SystemClock.uptimeMillis();
        final int gen = generation;
        final float[] packed = pack(seg);
        worker.execute(() -> {
            long t0 = SystemClock.uptimeMillis();
            String[] rows = decode(packed, 1);
            final long took = SystemClock.uptimeMillis() - t0;
            main.post(() -> {
                decodeBusy = false;
                if (took > slowest) {
                    slowest = took;
                    MozkeyBridge.trace("glide decode " + took + " ms, " + packed.length / 3 + " points");
                }
                if (gen != generation || state != GLIDE || inBs || waitLetter) return;
                live = best(rows);
                showPreview();
            });
        });
    }

    private static long slowest;

    private static String[] decode(float[] packed, int topK) {
        long h = handle;
        if (h == 0 || packed.length < 6) return new String[0];
        synchronized (Glide.class) {
            return nativeDecode(h, packed, topK);
        }
    }

    /** Sumire's best readings reranked with Mozc (tuned on recorded glides: glide_eval.py rerank). */
    private static final int RERANK_TOP = 8;
    private static final double RERANK_LM = 0.5;      // weight of Sumire's kana LM (its CTC score keeps 1)
    private static final double RERANK_MOZC = 1e-3;   // per unit of Mozc conversion cost
    private static final double RERANK_UNCONVERTED = 30;

    /**
     * The reading to type: the best of Sumire's rows by ctc + a*lm - b*mozc, where mozc is the cost
     * Mozc adds converting the reading after [context]. Runs on the worker; Sumire's own best when
     * Mozc cannot answer.
     */
    private static String rerank(String[] rows, String context) {
        List<String> readings = new ArrayList<>();
        List<double[]> scores = new ArrayList<>();
        for (String r : rows) {
            if (r.startsWith("#")) continue;
            String[] f = r.split("\t");
            if (f.length < 4 || f[0].isEmpty()) continue;
            try {
                scores.add(new double[] {Double.parseDouble(f[2]), Double.parseDouble(f[3])});
            } catch (NumberFormatException e) {
                continue;
            }
            readings.add(f[0]);
        }
        if (readings.size() < 2) return best(rows);
        long t0 = System.nanoTime();
        String[] lines = MozkeyBridge.readingCosts(context, readings).split("\n");
        if (lines.length < readings.size() + 1) return best(rows);
        long base = costOf(lines[0]);
        int pick = 0;
        double top = -Double.MAX_VALUE;
        for (int i = 0; i < readings.size(); i++) {
            long c = costOf(lines[i + 1]);
            double mozc = c >= 0 && base >= 0 ? (c - base) * RERANK_MOZC : RERANK_UNCONVERTED;
            double s = scores.get(i)[0] + RERANK_LM * scores.get(i)[1] - mozc;
            if (s > top) {
                top = s;
                pick = i;
            }
        }
        MozkeyBridge.trace("glide rerank " + (System.nanoTime() - t0) / 1000000 + " ms, pick " + pick);
        return readings.get(pick);
    }

    private static long costOf(String line) {
        int tab = line.indexOf('\t');
        try {
            return Long.parseLong(tab < 0 ? line : line.substring(0, tab));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String best(String[] rows) {
        for (String r : rows) {
            if (r.startsWith("#")) continue;
            int tab = r.indexOf('\t');
            String k = tab >= 0 ? r.substring(0, tab) : r;
            if (!k.isEmpty()) return k;
        }
        return "";
    }

    /** Points as Sumire wants them: [x, y, dt] normalized to the letter keys' bounds. */
    private static float[] pack(List<float[]> pts) {
        float w = Math.max(1f, letters.width()), h = Math.max(1f, letters.height());
        float[] out = new float[pts.size() * 3];
        float prev = pts.isEmpty() ? 0 : pts.get(0)[2];
        for (int i = 0; i < pts.size(); i++) {
            float[] p = pts.get(i);
            out[i * 3] = clamp((p[0] - letters.left) / w, -0.15f, 1.15f);
            out[i * 3 + 1] = clamp((p[1] - letters.top) / h, -0.15f, 1.15f);
            out[i * 3 + 2] = i == 0 ? 0 : clamp(p[2] - prev, 0, 500);
            prev = p[2];
        }
        return out;
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    // ------------------------------------------------------------------ release

    /** Released: the reading goes into the sentence, once; off the keyboard, nothing does. */
    private static void finish(boolean cancelled) {
        main.removeCallbacks(TICK);
        final int gen = ++generation;
        if (cancelled || cancelZone) {
            MozkeyBridge.trace("glide cancelled");
            reset();
            return;
        }
        final String before = committed;
        final float[] packed = !waitLetter && seg.size() >= 2 ? pack(seg) : null;
        inBs = false;
        final boolean logging = GlideLog.on();
        final Context ctx = frame.getContext();
        final boolean prompt = GlideLog.promptMode(ctx);
        final String label = prompt ? promptReading(ctx) : null;
        final boolean pairSecond = prompt && GlideLog.pairMode(ctx) && pairStep == 1;
        // The previous glide, when it is still the end of the sentence: this one may correct it.
        final Last last = lastGlide;
        lastGlide = null;
        final boolean rerankOn = Settings.bool(ctx, Settings.GLIDE_RERANK, true);
        // Two-part prompts measure the joint reading whatever the setting says.
        final boolean jointOn = Settings.bool(ctx, Settings.GLIDE_JOINT, false) || pairSecond;
        final String context = prompt ? (pairSecond && last != null ? last.ctx + last.typed : "")
            : SegmentStrip.currentReading();
        final boolean canJoin = jointOn && last != null && before.isEmpty() && packed != null
            && context.equals(last.ctx + last.typed);
        final float[] coords = lastCoords.clone();
        final byte[] mask = lastMask.clone();
        final int parts = bsCount + 1;
        worker.execute(() -> {
            String[] rows = packed != null ? decode(packed, RERANK_TOP) : new String[0];
            final String pick = packed == null ? "" : rerankOn ? rerank(rows, context + before) : best(rows);
            final String[] joined = canJoin ? joint(last.ctx, last.rows, last.typed, rows, pick) : null;
            main.post(() -> {
                if (gen != generation) return;
                String prev = joined != null ? joined[0] : null;
                String next = joined != null ? joined[1] : pick;
                String reading = before + next;
                MozkeyBridge.trace("glide -> " + reading.length() + " chars"
                    + (joined != null ? ", joint " + (prev.equals(last.typed) ? "kept" : "fixed") : ""));
                int id = 0;
                if (logging && packed != null) {
                    id = GlideLog.glide(prompt ? "prompt" : "natural", label, context, coords, mask, packed, rows,
                        reading, parts);
                    if (joined != null) GlideLog.joint(last.id, id, last.ctx, last.typed, prev, pick, next);
                }
                String ctxAfter = (canJoin ? last.ctx + prev : context);
                if (packed != null && before.isEmpty()) lastGlide = new Last(ctxAfter, next, rows, id);
                if (prompt) {
                    // Nothing goes into the editor: the result shows, then the next prompt.
                    reset();
                    if (GlideLog.pairMode(ctx) && pairStep == 0) {
                        pairStep = 1;
                        boolean ok = reading.equals(label);
                        SegmentStrip.glidePreview((ok ? "○ " : "× ") + reading + "　→ 続けて後半");
                        final int shown = generation;
                        main.postDelayed(() -> {
                            if (shown == generation && state == IDLE) showIdle();
                        }, 600);
                        return;
                    }
                    String shownText;
                    boolean ok;
                    if (pairSecond) {
                        String[] want = GlideLog.pairParts(GlideLog.prompt(ctx));
                        String p1 = prev != null ? prev : last != null ? last.typed : "";
                        ok = p1.equals(want[0]) && reading.equals(want[1]);
                        shownText = p1 + "｜" + reading + (ok ? "" : "　→ " + want[0] + "｜" + want[1])
                            + (prev != null && !prev.equals(last.typed) ? "（前半を修正）" : "");
                        pairStep = 0;
                        lastGlide = null;
                    } else {
                        ok = reading.equals(label);
                        shownText = reading + (ok ? "" : "　→ " + label);
                        lastGlide = null;
                    }
                    SegmentStrip.glidePreview((ok ? "○ " : "× ") + shownText);
                    GlideLog.nextPrompt(ctx);
                    final int shown = generation;
                    main.postDelayed(() -> {
                        if (shown == generation && state == IDLE) showIdle();
                    }, ok ? 700 : 1800);
                    return;
                }
                reset();  // the strip shows the sentence again; the reading follows as typed
                if (prev != null && !prev.equals(last.typed)) {
                    // The previous glide read better another way with this one after it: retype it.
                    tapBackspace(last.typed.length());
                    type(prev + reading);
                } else if (!reading.isEmpty()) {
                    type(reading);
                }
            });
        });
    }

    // ------------------------------------------------------------------ the glide before

    /** A glide typed at the end of the sentence: [ctx] before it, its reading and Sumire's rows. */
    private static final class Last {
        final String ctx, typed;
        final String[] rows;
        final int id;

        Last(String ctx, String typed, String[] rows, int id) {
            this.ctx = ctx;
            this.typed = typed;
            this.rows = rows;
            this.id = id;
        }
    }

    private static Last lastGlide;
    private static int pairStep;  // prompt mode, two-part prompts: 0 the first part, 1 the second

    static final int JOINT_PREV = 3;
    static final int JOINT_NEXT = 3;
    static final double JOINT_VARIANT = 2.0;  // Sumire gives no evidence for an added or dropped small tsu

    /**
     * The previous glide and this one read together: their best few readings (the previous one's
     * also with a small tsu added or dropped) scored as Sumire's two scores plus Mozc's cost of
     * converting both after [ctx]. Returns {previous, this} or null when Mozc cannot answer.
     */
    static String[] joint(String ctx, String[] prevRows, String prevTyped, String[] rows, String pick) {
        Map<String, Double> prev = topScores(prevRows, JOINT_PREV, prevTyped);
        Map<String, Double> next = topScores(rows, JOINT_NEXT, pick);
        if (!prev.containsKey(prevTyped) || !next.containsKey(pick)) return null;
        double typedScore = prev.get(prevTyped);
        for (String v : sokuonVariants(prevTyped)) {
            if (!prev.containsKey(v)) prev.put(v, typedScore - JOINT_VARIANT);
        }
        List<String> ps = new ArrayList<>(), ns = new ArrayList<>(), combos = new ArrayList<>();
        for (String p : prev.keySet()) {
            for (String n : next.keySet()) {
                ps.add(p);
                ns.add(n);
                combos.add(p + n);
            }
        }
        long t0 = System.nanoTime();
        String[] lines = MozkeyBridge.readingCosts(ctx, combos).split("\n");
        if (lines.length < combos.size() + 1) return null;
        int best = -1;
        double top = -Double.MAX_VALUE;
        for (int i = 0; i < combos.size(); i++) {
            long c = costOf(lines[i + 1]);
            double mozc = c >= 0 ? c * RERANK_MOZC : 1000;
            double s = prev.get(ps.get(i)) + next.get(ns.get(i)) - mozc;
            if (s > top) {
                top = s;
                best = i;
            }
        }
        MozkeyBridge.trace("glide joint " + combos.size() + " in " + (System.nanoTime() - t0) / 1000000 + " ms");
        return best < 0 ? null : new String[] {ps.get(best), ns.get(best)};
    }

    /** Sumire's score (ctc + a*lm) of the best [k] rows, and of [keep] whatever its rank. */
    private static Map<String, Double> topScores(String[] rows, int k, String keep) {
        List<String> rs = new ArrayList<>();
        List<Double> sc = new ArrayList<>();
        for (String r : rows) {
            if (r.startsWith("#")) continue;
            String[] f = r.split("\t");
            if (f.length < 4 || f[0].isEmpty() || rs.contains(f[0])) continue;
            try {
                sc.add(Double.parseDouble(f[2]) + RERANK_LM * Double.parseDouble(f[3]));
            } catch (NumberFormatException e) {
                continue;
            }
            rs.add(f[0]);
        }
        Integer[] order = new Integer[rs.size()];
        for (int i = 0; i < order.length; i++) order[i] = i;
        java.util.Arrays.sort(order, (x, y) -> Double.compare(sc.get(y), sc.get(x)));
        Map<String, Double> out = new java.util.LinkedHashMap<>();
        for (int i = 0; i < order.length && out.size() < k; i++) out.put(rs.get(order[i]), sc.get(order[i]));
        int j = rs.indexOf(keep);
        if (j >= 0) out.put(keep, sc.get(j));
        return out;
    }

    /** [r] with one small tsu added (before a k/s/t/p kana) or dropped. */
    static List<String> sokuonVariants(String r) {
        List<String> out = new ArrayList<>();
        for (int i = 1; i < r.length(); i++) {
            char before = r.charAt(i - 1);
            String roma = INPUT.get((int) r.charAt(i));
            if (before == 'っ' || before == 'ん' || before == 'ー' || roma == null) continue;
            if ("kstp".indexOf(roma.charAt(0)) >= 0) out.add(r.substring(0, i) + "っ" + r.substring(i));
        }
        for (int i = 0; i < r.length(); i++) {
            if (r.charAt(i) == 'っ') out.add(r.substring(0, i) + r.substring(i + 1));
        }
        return out;
    }

    private static void reset() {
        seg.clear();
        committed = "";
        live = "";
        bsBase = null;
        inBs = cancelZone = waitLetter = false;
        bsCount = 0;
        showIdle();
        if (overlay != null) overlay.invalidate();
    }

    // ------------------------------------------------------------------ typing into Gboard

    /** Types [kana] on Gboard as romaji key taps (each kana its own keys). */
    private static void type(String kana) {
        StringBuilder r = new StringBuilder();
        for (int i = 0; i < kana.length(); ) {
            int cp = kana.codePointAt(i);
            i += Character.charCount(cp);
            String s = INPUT.get(cp);
            if (s != null) r.append(s);
        }
        List<RectF> taps = new ArrayList<>();
        for (int i = 0; i < r.length(); i++) {
            RectF k = keys.get(r.charAt(i));
            if (k == null) {
                MozkeyBridge.trace("glide no key for '" + r.charAt(i) + "'");
                return;
            }
            taps.add(k);
        }
        tapAll(taps);
    }

    private static final long DEMO_MS = 55;

    /**
     * The tutorial's sentence typed key by key, to be seen; [done] after the last one, unless
     * [go] says no in between. False when this is no Japanese QWERTY (nothing is typed).
     */
    static boolean demo(String kana, java.util.function.BooleanSupplier go, Runnable done) {
        if (frame == null || SegmentStrip.keyboardTop() < 0 || !japanese() || !scanKeys() || !romaji()) return false;
        final StringBuilder r = new StringBuilder();
        for (int i = 0; i < kana.length(); i++) {
            String s = INPUT.get((int) kana.charAt(i));
            if (s == null) return false;
            r.append(s);
        }
        for (int i = 0; i < r.length(); i++) if (!keys.containsKey(r.charAt(i))) return false;
        MozkeyBridge.trace("tutorial types " + r);
        main.post(new Runnable() {
            int at;

            @Override public void run() {
                if (!go.getAsBoolean()) return;
                RectF k = at < r.length() ? keys.get(r.charAt(at++)) : null;
                if (k == null) {
                    done.run();
                    return;
                }
                tapAll(java.util.Collections.singletonList(k));
                main.postDelayed(this, DEMO_MS);
            }
        });
        return true;
    }

    private static void tapBackspace(int n) {
        if (backspace == null || n <= 0) return;
        List<RectF> taps = new ArrayList<>();
        for (int i = 0; i < n; i++) taps.add(backspace);
        tapAll(taps);
    }

    private static void tapAll(List<RectF> taps) {
        if (frame == null || taps.isEmpty()) return;
        injecting = true;
        try {
            for (RectF k : taps) {
                long down = SystemClock.uptimeMillis();
                MotionEvent d = MotionEvent.obtain(down, down, MotionEvent.ACTION_DOWN, k.centerX(), k.centerY(), 0);
                frame.dispatchTouchEvent(d);
                d.recycle();
                MotionEvent u = MotionEvent.obtain(down, down + 8, MotionEvent.ACTION_UP, k.centerX(), k.centerY(), 0);
                frame.dispatchTouchEvent(u);
                u.recycle();
            }
        } finally {
            injecting = false;
        }
    }

    /** Romaji typed for each kana (small kana with x, ん as nn: each kana its own keys). */
    private static final Map<Integer, String> INPUT = new HashMap<>();

    static {
        String[] rows = {
            "あa", "いi", "うu", "えe", "おo", "かka", "きki", "くku", "けke", "こko",
            "さsa", "しsi", "すsu", "せse", "そso", "たta", "ちti", "つtu", "てte", "とto",
            "なna", "にni", "ぬnu", "ねne", "のno", "はha", "ひhi", "ふhu", "へhe", "ほho",
            "まma", "みmi", "むmu", "めme", "もmo", "やya", "ゆyu", "よyo",
            "らra", "りri", "るru", "れre", "ろro", "わwa", "をwo", "んnn",
            "がga", "ぎgi", "ぐgu", "げge", "ごgo", "ざza", "じzi", "ずzu", "ぜze", "ぞzo",
            "だda", "ぢdi", "づdu", "でde", "どdo", "ばba", "びbi", "ぶbu", "べbe", "ぼbo",
            "ぱpa", "ぴpi", "ぷpu", "ぺpe", "ぽpo", "ぁxa", "ぃxi", "ぅxu", "ぇxe", "ぉxo",
            "ゃxya", "ゅxyu", "ょxyo", "っxtu", "ゎxwa", "ゔvu", "ー-",
        };
        for (String s : rows) {
            int cp = s.codePointAt(0);
            INPUT.put(cp, s.substring(Character.charCount(cp)));
        }
    }

    // ------------------------------------------------------------------ the keyboard

    private static String lastSubtype = "";

    // Gboard's own settings: "Glide typing" and "Glide trail" (both on unless turned off).
    private static final String GBOARD_GLIDE = "enable_gesture_input";
    private static final String GBOARD_TRAIL = "pref_gesture_preview_trail";
    private static boolean trailOn = true;
    private static String lastPrefs = "";

    /**
     * Reads one of Gboard's settings; also refreshes the trail setting for this glide. Gboard keeps
     * its default preferences in device-protected storage (readable before the first unlock), not
     * in the app's usual data directory: read them there, falling back to the usual file.
     */
    private static boolean gboardPref(String key) {
        try {
            Context ctx = frame.getContext();
            String name = ctx.getPackageName() + "_preferences";
            Context de = ctx.createDeviceProtectedStorageContext();
            java.util.Map<String, ?> all = de.getSharedPreferences(name, Context.MODE_PRIVATE).getAll();
            java.util.Map<String, ?> ce = ctx.getSharedPreferences(name, Context.MODE_PRIVATE).getAll();
            Object glide = pick(all, ce, GBOARD_GLIDE), trail = pick(all, ce, GBOARD_TRAIL);
            trailOn = trail == null || !"false".equals(trail.toString());
            String seen = glide + "/" + trail + " de=" + all.get(GBOARD_GLIDE) + "/" + all.get(GBOARD_TRAIL)
                + " ce=" + ce.get(GBOARD_GLIDE) + "/" + ce.get(GBOARD_TRAIL) + " de keys=" + all.size();
            if (!seen.equals(lastPrefs)) {
                lastPrefs = seen;
                MozkeyBridge.trace("glide gboard prefs glide=" + seen);
            }
            Object v = pick(all, ce, key);
            return v == null || !"false".equals(v.toString());
        } catch (Throwable t) {
            return true;
        }
    }

    private static Object pick(java.util.Map<String, ?> de, java.util.Map<String, ?> ce, String key) {
        Object v = de.get(key);
        return v != null ? v : ce.get(key);
    }

    /** Gboard's current language is Japanese (its QWERTY then types romaji into Mozkey). */
    private static boolean japanese() {
        InputMethodSubtype st = null;
        try {
            InputMethodManager imm = (InputMethodManager) frame.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            st = imm != null ? imm.getCurrentInputMethodSubtype() : null;
        } catch (Throwable ignored) {}
        String tag = st == null ? "" : (st.getLanguageTag() + "/" + st.getLocale() + "/" + st.getMode());
        if (!tag.equals(lastSubtype)) {
            lastSubtype = tag;
            MozkeyBridge.trace("glide subtype " + tag);
        }
        if (st == null) return true;
        String lang = st.getLanguageTag();
        if (lang == null || lang.isEmpty()) lang = st.getLocale();
        return lang == null || lang.isEmpty() || lang.startsWith("ja");
    }

    /** The page's key that goes to the other letters, by its name: 'a' to English, 'k' to kana, or 0. */
    private static char pageKey;
    private static String lastRomaji = "";

    /**
     * The letters type romaji now, after scanKeys(): not the English page (あa), Shift-English, a
     * password, or a field of Gboard's own (its translation, its emoji search).
     */
    private static boolean romaji() {
        int mode = pageKey == 0 ? MozkeyBridge.inputMode() : -1;
        String not = SegmentStrip.shiftEnglish() ? "Shift-English"
            : SoftCommit.inPasswordField() ? "a password"
            : SegmentStrip.isInlineEditorActive() ? "Gboard's own field"
            : pageKey == 'k' || mode == HALF_ASCII || mode == FULL_ASCII ? "the English page" : "";
        if (!not.equals(lastRomaji)) {
            lastRomaji = not;
            MozkeyBridge.trace("glide " + (not.isEmpty() ? "on" : "off: " + not));
        }
        return not.isEmpty();
    }

    private static final int HALF_ASCII = 3, FULL_ASCII = 4;  // commands.proto CompositionMode

    private static float keyWidth() {
        RectF q = keys.get('q');
        return q != null ? q.width() : dp(30);
    }

    private static float keyHeight() {
        RectF q = keys.get('q');
        return q != null ? q.height() : dp(44);
    }

    private static char letterAt(float x, float y) {
        for (Map.Entry<Character, RectF> e : keys.entrySet()) {
            if (e.getKey() >= 'a' && e.getKey() <= 'z' && e.getValue().contains(x, y)) return e.getKey();
        }
        return 0;
    }

    /**
     * Whether Gboard shows letter or kana keys now (false on its symbol and number keys): at
     * least ten keys labelled with one Latin letter or kana.
     */
    static boolean lettersShowing() {
        if (gboard == null || !gboard.isAttachedToWindow()) return true;
        int n = 0;
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(gboard);
        while (!todo.isEmpty() && n < 10) {
            View v = todo.poll();
            if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0) continue;
            if (v.getClass().getSimpleName().equals("SoftKeyView")) {
                String l = label(v).trim();
                if (l.length() == 1) {
                    char c = Character.toLowerCase(l.charAt(0));
                    if ((c >= 'a' && c <= 'z') || (c >= 0x3041 && c <= 0x30FF)) n++;
                }
                continue;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        return n >= 10;
    }

    /** Finds the letter keys (and Backspace) in Gboard's view; false when this is no QWERTY. */
    private static boolean scanKeys() {
        if (gboard == null || frame == null || !gboard.isAttachedToWindow()) return false;
        int[] f = new int[2], p = new int[2];
        frame.getLocationInWindow(f);
        List<View> found = new ArrayList<>();
        java.util.ArrayDeque<View> todo = new java.util.ArrayDeque<>();
        todo.add(gboard);
        float minW = dp(20), maxW = frame.getWidth() * 0.2f, minH = dp(30), maxH = dp(90);
        while (!todo.isEmpty()) {
            View v = todo.poll();
            if (v.getVisibility() != View.VISIBLE || v.getWidth() <= 0 || v.getHeight() <= 0) continue;
            String name = v.getClass().getSimpleName();
            if (name.equals("SoftKeyView") || (name.contains("Key") && !(v instanceof ViewGroup)
                    && v.getWidth() >= minW && v.getWidth() <= maxW && v.getHeight() >= minH && v.getHeight() <= maxH)) {
                found.add(v);
                continue;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) todo.add(g.getChildAt(i));
            }
        }
        Map<Character, RectF> map = new HashMap<>();
        RectF bs = null;
        List<RectF> rects = new ArrayList<>();
        Map<RectF, String> names = new java.util.IdentityHashMap<>();
        pageKey = 0;
        StringBuilder trace = new StringBuilder("glide keys");
        for (View v : found) {
            v.getLocationInWindow(p);
            RectF r = new RectF(p[0] - f[0], p[1] - f[1], p[0] - f[0] + v.getWidth(), p[1] - f[1] + v.getHeight());
            String l = label(v).trim().toLowerCase(java.util.Locale.ROOT);
            if (l.equals("アルファベット入力キーボード")) pageKey = 'a';
            else if (l.equals("かな入力キーボード") && pageKey == 0) pageKey = 'k';
            if (r.width() < minW || r.width() > maxW || r.height() < minH || r.height() > maxH) continue;
            rects.add(r);
            names.put(r, l);
            boolean letter = l.length() == 1 && l.charAt(0) >= 'a' && l.charAt(0) <= 'z';
            if (letter || l.equals("削除")) {  // only the keys themselves: never the candidates typed
                trace.append(' ').append(l).append('@').append(Math.round(r.left)).append(',').append(Math.round(r.top));
            }
            if (letter) map.put(l.charAt(0), r);
            if (letter && l.charAt(0) == 'g') sampleKey = v;
            else if (l.equals("ー") || l.equals("-") || l.contains("長音")) map.put('-', r);
            else if (l.contains("削除") || l.contains("delete") || l.contains("backspace")) bs = r;
        }
        if (map.size() < 26) {
            geometry(rects, map);
            if (!mayBeLetters(map, names)) map.clear();  // a page of symbols laid out alike
        }
        if (bs == null) bs = rowEnd(rects, map.get('m'));
        String t = trace.toString();
        if (!t.equals(lastKeysTrace)) {
            lastKeysTrace = t;
            MozkeyBridge.trace(t);
            MozkeyBridge.trace("glide letters=" + map.size() + " bs=" + bs);
        }
        if (map.size() < 26) {
            keys.clear();
            return false;
        }
        keys.clear();
        keys.putAll(map);
        backspace = bs;
        measureDrawnKey();
        letters.set(Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE);
        for (Map.Entry<Character, RectF> e : keys.entrySet()) letters.union(e.getValue());
        float[] coords = new float[27 * 2];
        byte[] mask = new byte[27];
        StringBuilder sig = new StringBuilder();
        for (Map.Entry<Character, RectF> e : keys.entrySet()) {
            char c = e.getKey();
            int i = c == '-' ? 26 : c - 'a';
            RectF r = e.getValue();
            coords[i * 2] = clamp((r.centerX() - letters.left) / letters.width(), 0, 1);
            coords[i * 2 + 1] = clamp((r.centerY() - letters.top) / letters.height(), 0, 1);
            mask[i] = 1;
        }
        lastCoords = coords;
        lastMask = mask;
        for (float c : coords) sig.append(Math.round(c * 1000)).append(',');
        String s = sig.toString();
        if (!s.equals(layoutKey) && handle != 0) {
            layoutKey = s;
            synchronized (Glide.class) {
                nativeSetLayout(handle, coords, mask);
            }
        }
        return true;
    }

    private static String label(View v) {
        CharSequence cd = v.getContentDescription();
        if (cd != null && cd.length() > 0) return cd.toString();
        if (v instanceof TextView) return String.valueOf(((TextView) v).getText());
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                String s = label(g.getChildAt(i));
                if (!s.isEmpty()) return s;
            }
        }
        return "";
    }

    /** Without labels: QWERTY rows by place (10 keys, 9 or 10, then shift + 7 + backspace). */
    private static void geometry(List<RectF> rects, Map<Character, RectF> map) {
        List<List<RectF>> rows = new ArrayList<>();
        List<RectF> sorted = new ArrayList<>(rects);
        sorted.sort((a, b) -> a.centerY() != b.centerY() ? Float.compare(a.centerY(), b.centerY()) : Float.compare(a.left, b.left));
        for (RectF r : sorted) {
            List<RectF> row = rows.isEmpty() ? null : rows.get(rows.size() - 1);
            if (row == null || Math.abs(row.get(0).centerY() - r.centerY()) > r.height() / 2) {
                row = new ArrayList<>();
                rows.add(row);
            }
            row.add(r);
        }
        for (List<RectF> row : rows) row.sort((a, b) -> Float.compare(a.left, b.left));
        for (int i = 0; i + 2 < rows.size(); i++) {
            List<RectF> a = rows.get(i), b = rows.get(i + 1), c = rows.get(i + 2);
            if (a.size() != 10 || (b.size() != 9 && b.size() != 10) || c.size() != 9) continue;
            map.clear();
            String r1 = "qwertyuiop", r2 = "asdfghjkl", r3 = "zxcvbnm";
            for (int k = 0; k < 10; k++) map.put(r1.charAt(k), a.get(k));
            for (int k = 0; k < 9; k++) map.put(r2.charAt(k), b.get(k));
            if (b.size() == 10) map.put('-', b.get(9));
            for (int k = 0; k < 7; k++) map.put(r3.charAt(k), c.get(k + 1));
            return;
        }
    }

    /** Keys taken for letters by their place alone: not when ten of them have other names. */
    static boolean mayBeLetters(Map<Character, RectF> map, Map<RectF, String> names) {
        int others = 0;
        for (Map.Entry<Character, RectF> e : map.entrySet()) {
            char c = e.getKey();
            String n = names.get(e.getValue());
            if (c >= 'a' && c <= 'z' && n != null && !n.isEmpty() && n.charAt(n.length() - 1) != c) others++;
        }
        return others < 10;
    }

    private static RectF rowEnd(List<RectF> rects, RectF m) {
        if (m == null) return null;
        RectF best = null;
        for (RectF r : rects) {
            if (Math.abs(r.centerY() - m.centerY()) < m.height() / 2 && r.left > m.right
                    && (best == null || r.left > best.left)) best = r;
        }
        return best;
    }

    private static float dp(float v) {
        Context c = frame != null ? frame.getContext() : null;
        return c == null ? v * 3 : TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    /**
     * Gboard's key views reach past the key as drawn (the gaps between keys are theirs): draws a
     * letter key once and finds where it is painted and how round its corners are.
     */
    private static void measureDrawnKey() {
        View v = sampleKey;
        if (v == null || v.getWidth() <= 0 || v.getHeight() <= 0) return;
        String sig = v.getWidth() + "x" + v.getHeight();
        if (sig.equals(measuredFor)) return;
        measuredFor = sig;
        int w = v.getWidth(), h = v.getHeight();
        Bitmap b = null;
        try {
            b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            v.draw(new Canvas(b));
            int l = w, t = h, r = -1, bo = -1;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    if ((b.getPixel(x, y) >>> 24) < 0x80) continue;
                    if (x < l) l = x;
                    if (x > r) r = x;
                    if (y < t) t = y;
                    if (y > bo) bo = y;
                }
            }
            if (r - l < w * 0.5f || bo - t < h * 0.4f) {  // the key is painted by someone else
                drawnInset.set(w * 0.08f, h * 0.01f, w * 0.08f, h * 0.20f);
                drawnRadius = -1;
                MozkeyBridge.trace("glide key shape not found, default insets");
                return;
            }
            drawnInset.set(l, t, w - 1 - r, h - 1 - bo);
            int d = 0;  // along the corner's diagonal to the paint: r = d / (1 - 1/sqrt 2)
            while (d < Math.min(r - l, bo - t) / 2 && (b.getPixel(l + d, t + d) >>> 24) < 0x80) d++;
            drawnRadius = d / 0.2929f;
            MozkeyBridge.trace("glide key drawn inset=" + drawnInset + " radius=" + drawnRadius);
        } catch (Throwable e) {
            MozkeyBridge.trace("glide key measure failed " + e);
        } finally {
            if (b != null) b.recycle();
        }
    }

    // ------------------------------------------------------------------ drawing

    /** The trail, and Backspace's rest (Material 3 Expressive motion). */
    static final class Overlay extends View {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private long bsPulseAt;

        Overlay(Context c) {
            super(c);
            setWillNotDraw(false);
            setClickable(false);
            setFocusable(false);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            fill.setStyle(Paint.Style.FILL);
        }

        void bsPulse(long now) {
            bsPulseAt = now;
        }

        private float d(float v) {
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
        }

        private static int alpha(int color, float a) {
            return (Math.round(255 * Math.max(0f, Math.min(1f, a))) << 24) | (color & 0xFFFFFF);
        }

        /** M3 Expressive spatial spring, approximated (a little overshoot). */
        private static float spring(float t) {
            t = Math.max(0f, Math.min(1f, t));
            return (float) (1 - Math.exp(-6 * t) * Math.cos(9 * t));
        }

        /** The key as drawn inside its view's bounds [r]. */
        private static RectF drawn(RectF r) {
            return new RectF(r.left + drawnInset.left, r.top + drawnInset.top,
                r.right - drawnInset.right, r.bottom - drawnInset.bottom);
        }

        @Override
        protected void onDraw(Canvas c) {
            int accent = SegmentStrip.colors(getContext())[5];
            long now = SystemClock.uptimeMillis();
            boolean animating = false;
            float radius = drawnRadius > 0 ? drawnRadius : d(10);

            // trail (red while a release would cancel)
            if (state == GLIDE) {
                while (!trail.isEmpty() && now - tBase - trail.get(0)[2] > TRAIL_MS) trail.remove(0);
                // Gboard's "Glide trail" off: only the red warning that a release would cancel.
                if (trail.size() > 1 && (cancelZone || trailOn)) {
                    path.reset();
                    path.moveTo(trail.get(0)[0], trail.get(0)[1]);
                    for (int i = 1; i < trail.size(); i++) path.lineTo(trail.get(i)[0], trail.get(i)[1]);
                    stroke.setStrokeWidth(d(6));
                    stroke.setColor(alpha(cancelZone ? 0xFFB3261E : accent, 0.35f));
                    c.drawPath(path, stroke);
                }
                animating = true;
            }

            stroke.setStrokeWidth(d(2));
            // Backspace: fills from the left while the finger rests; morphs rounder, pulses on delete
            if (state == GLIDE && inBs && backspace != null) {
                float p = Math.min(1f, (now - (bsTouched ? bsNextAt - BS_REPEAT_MS : bsEnterAt))
                    / (float) (bsTouched ? BS_REPEAT_MS : BS_FIRST_MS));
                float pulse = now - bsPulseAt < 300 ? (float) Math.sin((now - bsPulseAt) / 300f * Math.PI) : 0f;
                RectF b = drawn(backspace);
                float sh = 1f - 0.08f * pulse;
                float cx = b.centerX(), cy = b.centerY();
                b.set(cx - b.width() / 2 * sh, cy - b.height() / 2 * sh, cx + b.width() / 2 * sh, cy + b.height() / 2 * sh);
                float br = radius + (b.height() / 2 - radius) * spring(Math.min(1f, (now - bsEnterAt) / 340f));
                c.save();
                Path clip = new Path();
                clip.addRoundRect(b, br, br, Path.Direction.CW);
                c.clipPath(clip);
                fill.setColor(alpha(accent, 0.28f));
                c.drawRect(b.left, b.top, b.left + b.width() * p, b.bottom, fill);
                c.restore();
                stroke.setColor(alpha(accent, 0.9f));
                c.drawRoundRect(b, br, br, stroke);
                animating = true;
            }
            if (animating) postInvalidateOnAnimation();
        }
    }
}
