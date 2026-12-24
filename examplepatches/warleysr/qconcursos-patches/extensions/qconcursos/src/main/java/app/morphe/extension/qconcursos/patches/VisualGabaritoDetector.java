package app.morphe.extension.qconcursos.patches;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.Log;
import android.view.PixelCopy;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Detects the resolved state and official answer (gabarito) visually from Flutter's rendered
 * SurfaceView / TextureView / Window using Android PixelCopy (API 24+).
 *
 * QConcursos displays resolved questions purely through green (correct, checkmark icon) and
 * red (wrong, X icon) alternative cards without keeping a persistent "Gabarito: X" text node
 * in the Semantics tree. This detector samples each alternative's horizontal band to identify
 * the green correct option (and red wrong option) with zero network requests.
 */
public final class VisualGabaritoDetector {

    private static final String TAG = "QconcursosBridge";
    private static final int MAX_CAPTURE_DIM = 540;
    private static final long PIXEL_COPY_TIMEOUT_MS = 1500L;
    private static final int MAX_CACHE_SIZE = 256;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile Handler copyHandler;

    private static final Map<Long, CachedResolution> CACHE =
            Collections.synchronizedMap(new LinkedHashMap<Long, CachedResolution>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Long, CachedResolution> eldest) {
                    return size() > MAX_CACHE_SIZE;
                }
            });

    public static final class CachedResolution {
        public final String gabarito;
        public final String gabaritoTexto;
        public final boolean isResolved;

        public CachedResolution(String gabarito, String gabaritoTexto, boolean isResolved) {
            this.gabarito = gabarito != null ? gabarito : "";
            this.gabaritoTexto = gabaritoTexto != null ? gabaritoTexto : "";
            this.isResolved = isResolved;
        }
    }

    private static final class CapturedFrame {
        final Bitmap bitmap;
        final int viewLocX;
        final int viewLocY;
        final int viewWidth;
        final int viewHeight;
        final String source;

        CapturedFrame(Bitmap bitmap, int viewLocX, int viewLocY, int viewWidth, int viewHeight, String source) {
            this.bitmap = bitmap;
            this.viewLocX = viewLocX;
            this.viewLocY = viewLocY;
            this.viewWidth = viewWidth;
            this.viewHeight = viewHeight;
            this.source = source;
        }

        void recycle() {
            if (bitmap != null && !bitmap.isRecycled()) {
                try {
                    bitmap.recycle();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static final class BandColorStats {
        int total;
        int strongGreen;
        int softGreen;
        int strongRed;
        int softRed;

        double strongGreenRatio() {
            return total > 0 ? (double) strongGreen / total : 0.0;
        }

        double softGreenRatio() {
            return total > 0 ? (double) softGreen / total : 0.0;
        }

        double greenScore() {
            return total > 0 ? (strongGreen * 4.0 + softGreen) / total : 0.0;
        }

        boolean isGreen() {
            return total >= 20 && (strongGreenRatio() >= 0.008
                    || (softGreenRatio() >= 0.18 && greenScore() >= 0.22));
        }

        double strongRedRatio() {
            return total > 0 ? (double) strongRed / total : 0.0;
        }

        double softRedRatio() {
            return total > 0 ? (double) softRed / total : 0.0;
        }

        double redScore() {
            return total > 0 ? (strongRed * 4.0 + softRed) / total : 0.0;
        }

        boolean isRed() {
            return total >= 20 && (strongRedRatio() >= 0.008
                    || (softRedRatio() >= 0.18 && redScore() >= 0.22));
        }
    }

    private VisualGabaritoDetector() {
    }

    public static boolean isGabaritoPending(String gabarito) {
        return gabarito == null
                || gabarito.trim().isEmpty()
                || gabarito.toLowerCase(Locale.ROOT).contains("pendente");
    }

    public static void rememberResolution(long questionId, String gabarito, String gabaritoTexto, boolean isResolved) {
        if (questionId <= 0) {
            return;
        }
        CachedResolution existing = CACHE.get(questionId);
        // Do not overwrite a known gabarito with an empty one
        if (existing != null && !isGabaritoPending(existing.gabarito) && isGabaritoPending(gabarito)) {
            return;
        }
        CACHE.put(questionId, new CachedResolution(gabarito, gabaritoTexto, isResolved));
    }

    public static boolean applyCached(SemanticsSnapshot.QuestionData data) {
        if (data == null || data.questionId <= 0) {
            return false;
        }
        CachedResolution cached = CACHE.get(data.questionId);
        if (cached == null) {
            return false;
        }
        if (cached.isResolved) {
            data.isResolved = true;
        }
        if (isGabaritoPending(data.gabarito) && !isGabaritoPending(cached.gabarito)) {
            data.gabarito = cached.gabarito;
            if ((data.gabaritoTexto == null || data.gabaritoTexto.isEmpty()) && !cached.gabaritoTexto.isEmpty()) {
                data.gabaritoTexto = cached.gabaritoTexto;
            }
            return true;
        }
        return false;
    }

    public static boolean hasCachedGabarito(long questionId) {
        if (questionId <= 0) return false;
        CachedResolution cached = CACHE.get(questionId);
        return cached != null && !isGabaritoPending(cached.gabarito);
    }

    /**
     * Captures the live rendered Flutter screen and inspects alternative cards for green/red
     * resolution highlights. MUST be called from a background thread (never the main UI thread).
     *
     * @return true if a green correct alternative (gabarito) was detected.
     */
    public static boolean detectFromScreenSync(Activity activity, SemanticsSnapshot.QuestionData data) {
        if (activity == null || data == null || activity.isFinishing()) {
            return false;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            Log.w(TAG, "VisualGabaritoDetector.detectFromScreenSync called on main thread; skipping");
            return false;
        }

        CapturedFrame frame = captureFrame(activity);
        if (frame == null) {
            Log.w(TAG, "VisualGabarito: failed to capture Flutter frame");
            return false;
        }

        try {
            return analyzeFrameForQuestion(frame, data);
        } catch (Throwable t) {
            Log.e(TAG, "VisualGabarito: error analyzing frame", t);
            return false;
        } finally {
            frame.recycle();
        }
    }

    private static boolean analyzeFrameForQuestion(CapturedFrame frame, SemanticsSnapshot.QuestionData data) {
        boolean anyRed = false;
        boolean promotedAny = false;

        // 1. Check bodyCandidates (nodes without explicit A-E badges, e.g. resolved A-E options whose
        //    letter badge was replaced by a green ✓ or red ✗ icon) and promote colored cards to alternatives.
        if (!data.bodyCandidates.isEmpty()) {
            List<SemanticsSnapshot.Node> promoted = new ArrayList<>();
            for (SemanticsSnapshot.Node cand : data.bodyCandidates) {
                if (cand.bounds.height() <= 0 || cand.text.trim().isEmpty()) {
                    continue;
                }
                if (overlapsExistingAlternative(cand.bounds, data.alternatives)) {
                    continue;
                }
                BandColorStats stats = analyzeRowBand(frame, cand.bounds, Integer.MIN_VALUE, Integer.MAX_VALUE);
                if (stats.isGreen() || stats.isRed()) {
                    Log.i(TAG, "VisualGabarito: promoted colored candidate [" + shorten(cand.text)
                            + "] green=" + stats.isGreen() + " red=" + stats.isRed()
                            + " gScore=" + fmt(stats.greenScore()) + " rScore=" + fmt(stats.redScore()));
                    promoted.add(cand);
                    String trimmed = cand.text.trim();
                    boolean isCerto = trimmed.equalsIgnoreCase("Certo");
                    boolean isErrado = trimmed.equalsIgnoreCase("Errado");
                    String letter = isCerto ? "C" : (isErrado ? "E" : "");
                    String label = isCerto ? "Certo" : (isErrado ? "Errado" : "");
                    data.alternatives.add(new SemanticsSnapshot.AlternativeItem(
                            letter,
                            label,
                            trimmed,
                            cand.bounds,
                            isCerto || isErrado,
                            isCerto || isErrado
                    ));
                    promotedAny = true;
                }
            }
            if (promotedAny) {
                for (SemanticsSnapshot.Node p : promoted) {
                    Iterator<SemanticsSnapshot.Node> it = data.enunciadoNodes.iterator();
                    while (it.hasNext()) {
                        if (it.next().id == p.id) {
                            it.remove();
                        }
                    }
                }
                SemanticsSnapshot.inferMissingLettersAndRebuild(data);
            }
        }

        // 2. Sort alternatives top-to-bottom and compute non-overlapping vertical bands for each.
        if (data.alternatives.isEmpty()) {
            Log.i(TAG, "VisualGabarito: no alternatives found on screen for " + data.displayId);
            return false;
        }

        Collections.sort(data.alternatives, new Comparator<SemanticsSnapshot.AlternativeItem>() {
            @Override
            public int compare(SemanticsSnapshot.AlternativeItem a, SemanticsSnapshot.AlternativeItem b) {
                return Integer.compare(a.bounds.top, b.bounds.top);
            }
        });

        SemanticsSnapshot.AlternativeItem bestGreen = null;
        double bestGreenScore = 0.0;

        int count = data.alternatives.size();
        for (int i = 0; i < count; i++) {
            SemanticsSnapshot.AlternativeItem alt = data.alternatives.get(i);
            int clampMinY = (i > 0)
                    ? (data.alternatives.get(i - 1).bounds.bottom + alt.bounds.top) / 2
                    : (data.metaBottom > 0 ? data.metaBottom : Integer.MIN_VALUE);
            int clampMaxY = (i + 1 < count)
                    ? (alt.bounds.bottom + data.alternatives.get(i + 1).bounds.top) / 2
                    : (data.resolverTop < Integer.MAX_VALUE ? data.resolverTop : Integer.MAX_VALUE);

            BandColorStats stats = analyzeRowBand(frame, alt.bounds, clampMinY, clampMaxY);
            Log.i(TAG, "VisualGabarito: alt[" + alt.label + "] src=" + frame.source
                    + " total=" + stats.total
                    + " sG=" + fmt(stats.strongGreenRatio()) + " softG=" + fmt(stats.softGreenRatio())
                    + " sR=" + fmt(stats.strongRedRatio()) + " softR=" + fmt(stats.softRedRatio()));

            if (stats.isRed()) {
                anyRed = true;
            }
            if (stats.isGreen() && stats.greenScore() > bestGreenScore) {
                bestGreenScore = stats.greenScore();
                bestGreen = alt;
            }
        }

        if (bestGreen != null) {
            data.isResolved = true;
            String gab = (bestGreen.label != null && !bestGreen.label.isEmpty())
                    ? bestGreen.label
                    : bestGreen.letter;
            if (gab == null || gab.isEmpty()) {
                gab = bestGreen.text;
            }
            data.gabarito = gab;
            data.gabaritoTexto = bestGreen.isTrueFalse ? "" : bestGreen.text;
            rememberResolution(data.questionId, data.gabarito, data.gabaritoTexto, true);
            Log.i(TAG, "VisualGabarito: RESOLVED " + data.displayId + " -> gabarito=" + data.gabarito);
            return true;
        }

        if (anyRed) {
            data.isResolved = true;
            rememberResolution(data.questionId, "", "", true);
            Log.i(TAG, "VisualGabarito: red card seen without visible green for " + data.displayId);
        }
        return false;
    }

    private static boolean overlapsExistingAlternative(Rect bounds, List<SemanticsSnapshot.AlternativeItem> alts) {
        int midY = (bounds.top + bounds.bottom) / 2;
        for (SemanticsSnapshot.AlternativeItem alt : alts) {
            if (midY >= alt.bounds.top - 8 && midY <= alt.bounds.bottom + 8) {
                return true;
            }
        }
        return false;
    }

    private static BandColorStats analyzeRowBand(CapturedFrame frame, Rect screenBounds, int minScreenY, int maxScreenY) {
        BandColorStats stats = new BandColorStats();
        if (frame == null || frame.bitmap == null || frame.viewWidth <= 0 || frame.viewHeight <= 0) {
            return stats;
        }

        int bmW = frame.bitmap.getWidth();
        int bmH = frame.bitmap.getHeight();
        if (bmW <= 0 || bmH <= 0) {
            return stats;
        }

        int padY = Math.min(Math.max(screenBounds.height() / 3, 6), 28);
        int sy0 = Math.max(screenBounds.top - padY, minScreenY);
        int sy1 = Math.min(screenBounds.bottom + padY, maxScreenY);
        if (sy1 <= sy0) {
            sy0 = screenBounds.top;
            sy1 = screenBounds.bottom;
        }

        int by0 = mapCoord(sy0 - frame.viewLocY, frame.viewHeight, bmH);
        int by1 = mapCoord(sy1 - frame.viewLocY, frame.viewHeight, bmH);
        if (by0 < 0) by0 = 0;
        if (by1 > bmH) by1 = bmH;
        if (by1 <= by0) {
            return stats;
        }

        int bx0 = Math.max(0, (int) (bmW * 0.04f));
        int bx1 = Math.min(bmW, (int) (bmW * 0.96f));
        if (bx1 <= bx0) {
            return stats;
        }

        int stepX = Math.max(1, (bx1 - bx0) / 140);
        int stepY = Math.max(1, (by1 - by0) / 28);

        int[] rowPixels = new int[bx1 - bx0];
        for (int y = by0; y < by1; y += stepY) {
            frame.bitmap.getPixels(rowPixels, 0, rowPixels.length, bx0, y, rowPixels.length, 1);
            for (int x = 0; x < rowPixels.length; x += stepX) {
                int px = rowPixels[x];
                int r = (px >> 16) & 0xFF;
                int g = (px >> 8) & 0xFF;
                int b = px & 0xFF;

                stats.total++;
                int gr = g - r;
                int gb = g - b;
                if (gr >= 24 && gb >= 6 && g >= 70) {
                    stats.strongGreen++;
                } else if (gr >= 12 && gb >= 3 && g >= 120) {
                    stats.softGreen++;
                }

                // Red/pink wrong-answer card has R > G and G ≈ B (whereas QConcursos orange has G >> B)
                int rg = r - g;
                int rb = r - b;
                if (rg >= 25 && rb >= 20 && gb <= 18) {
                    stats.strongRed++;
                } else if (rg >= 12 && rb >= 10 && gb <= 12) {
                    stats.softRed++;
                }
            }
        }
        return stats;
    }

    private static int mapCoord(int viewCoord, int viewSize, int bitmapSize) {
        return (int) (((long) viewCoord * bitmapSize) / viewSize);
    }

    private static CapturedFrame captureFrame(final Activity activity) {
        final AtomicReference<SurfaceView> svRef = new AtomicReference<>();
        final AtomicReference<TextureView> tvRef = new AtomicReference<>();
        final int[] svLoc = new int[2];
        final int[] svSize = new int[2];
        final int[] tvLoc = new int[2];
        final int[] tvSize = new int[2];
        final int[] winSize = new int[2];

        final CountDownLatch findLatch = new CountDownLatch(1);
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Window win = activity.getWindow();
                    View decor = win != null ? win.getDecorView() : null;
                    if (decor != null) {
                        winSize[0] = decor.getWidth();
                        winSize[1] = decor.getHeight();
                        SurfaceView sv = findLargestSurfaceView(decor);
                        if (sv != null) {
                            sv.getLocationOnScreen(svLoc);
                            svSize[0] = sv.getWidth();
                            svSize[1] = sv.getHeight();
                            svRef.set(sv);
                        }
                        TextureView tv = findLargestTextureView(decor);
                        if (tv != null) {
                            tv.getLocationOnScreen(tvLoc);
                            tvSize[0] = tv.getWidth();
                            tvSize[1] = tv.getHeight();
                            tvRef.set(tv);
                        }
                    }
                } catch (Throwable t) {
                    Log.e(TAG, "VisualGabarito: error finding render view", t);
                } finally {
                    findLatch.countDown();
                }
            }
        });

        try {
            if (!findLatch.await(1000L, TimeUnit.MILLISECONDS)) {
                return null;
            }
        } catch (InterruptedException e) {
            return null;
        }

        // 1. Primary: FlutterSurfaceView via PixelCopy.request(SurfaceView, ...) (API 24+)
        SurfaceView sv = svRef.get();
        if (sv != null && svSize[0] > 0 && svSize[1] > 0) {
            CapturedFrame frame = copyFromSurfaceView(sv, svLoc[0], svLoc[1], svSize[0], svSize[1]);
            if (frame != null) {
                return frame;
            }
        }

        // 2. Fallback: FlutterTextureView via TextureView.getBitmap(...)
        TextureView tv = tvRef.get();
        if (tv != null && tvSize[0] > 0 && tvSize[1] > 0) {
            CapturedFrame frame = copyFromTextureView(tv, tvLoc[0], tvLoc[1], tvSize[0], tvSize[1]);
            if (frame != null) {
                return frame;
            }
        }

        // 3. Fallback: Activity Window via PixelCopy.request(Window, ...) (API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && winSize[0] > 0 && winSize[1] > 0) {
            return copyFromWindow(activity, winSize[0], winSize[1]);
        }

        return null;
    }

    private static CapturedFrame copyFromSurfaceView(
            final SurfaceView sv, int locX, int locY, int viewW, int viewH) {
        int[] dims = scaledDims(viewW, viewH);
        final Bitmap bmp = Bitmap.createBitmap(dims[0], dims[1], Bitmap.Config.ARGB_8888);
        final AtomicInteger resultCode = new AtomicInteger(-1);
        final CountDownLatch latch = new CountDownLatch(1);

        try {
            final Handler handler = getCopyHandler();
            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        SurfaceHolder holder = sv.getHolder();
                        Surface surface = holder != null ? holder.getSurface() : null;
                        if (surface == null || !surface.isValid()) {
                            latch.countDown();
                            return;
                        }
                        PixelCopy.request(sv, bmp, new PixelCopy.OnPixelCopyFinishedListener() {
                            @Override
                            public void onPixelCopyFinished(int copyResult) {
                                resultCode.set(copyResult);
                                latch.countDown();
                            }
                        }, handler);
                    } catch (Throwable t) {
                        Log.w(TAG, "VisualGabarito: SurfaceView PixelCopy failed: " + t.getMessage());
                        latch.countDown();
                    }
                }
            });

            if (latch.await(PIXEL_COPY_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                    && resultCode.get() == PixelCopy.SUCCESS
                    && !isBlankBitmap(bmp)) {
                return new CapturedFrame(bmp, locX, locY, viewW, viewH, "SurfaceView");
            }
        } catch (Throwable t) {
            Log.w(TAG, "VisualGabarito: SurfaceView copy error", t);
        }

        bmp.recycle();
        return null;
    }

    private static CapturedFrame copyFromTextureView(
            final TextureView tv, int locX, int locY, int viewW, int viewH) {
        final int[] dims = scaledDims(viewW, viewH);
        final AtomicReference<Bitmap> bmpRef = new AtomicReference<>();
        final CountDownLatch latch = new CountDownLatch(1);

        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (tv.isAvailable()) {
                        bmpRef.set(tv.getBitmap(dims[0], dims[1]));
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "VisualGabarito: TextureView getBitmap failed: " + t.getMessage());
                } finally {
                    latch.countDown();
                }
            }
        });

        try {
            if (latch.await(1000L, TimeUnit.MILLISECONDS)) {
                Bitmap bmp = bmpRef.get();
                if (bmp != null && !isBlankBitmap(bmp)) {
                    return new CapturedFrame(bmp, locX, locY, viewW, viewH, "TextureView");
                }
                if (bmp != null) {
                    bmp.recycle();
                }
            }
        } catch (InterruptedException ignored) {
        }
        return null;
    }

    private static CapturedFrame copyFromWindow(final Activity activity, int winW, int winH) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return null;
        }
        int[] dims = scaledDims(winW, winH);
        final Bitmap bmp = Bitmap.createBitmap(dims[0], dims[1], Bitmap.Config.ARGB_8888);
        final AtomicInteger resultCode = new AtomicInteger(-1);
        final CountDownLatch latch = new CountDownLatch(1);

        try {
            final Handler handler = getCopyHandler();
            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Window win = activity.getWindow();
                        if (win == null) {
                            latch.countDown();
                            return;
                        }
                        PixelCopy.request(win, bmp, new PixelCopy.OnPixelCopyFinishedListener() {
                            @Override
                            public void onPixelCopyFinished(int copyResult) {
                                resultCode.set(copyResult);
                                latch.countDown();
                            }
                        }, handler);
                    } catch (Throwable t) {
                        Log.w(TAG, "VisualGabarito: Window PixelCopy failed: " + t.getMessage());
                        latch.countDown();
                    }
                }
            });

            if (latch.await(PIXEL_COPY_TIMEOUT_MS, TimeUnit.MILLISECONDS)
                    && resultCode.get() == PixelCopy.SUCCESS
                    && !isBlankBitmap(bmp)) {
                return new CapturedFrame(bmp, 0, 0, winW, winH, "Window");
            }
        } catch (Throwable t) {
            Log.w(TAG, "VisualGabarito: Window copy error", t);
        }

        bmp.recycle();
        return null;
    }

    private static boolean isBlankBitmap(Bitmap bmp) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        if (w <= 0 || h <= 0) {
            return true;
        }
        for (int iy = 1; iy <= 5; iy++) {
            int y = (h * iy) / 6;
            for (int ix = 1; ix <= 5; ix++) {
                int x = (w * ix) / 6;
                int px = bmp.getPixel(x, y);
                if ((px & 0x00FFFFFF) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int[] scaledDims(int viewW, int viewH) {
        int maxDim = Math.max(viewW, viewH);
        if (maxDim <= MAX_CAPTURE_DIM) {
            return new int[]{Math.max(1, viewW), Math.max(1, viewH)};
        }
        float scale = (float) MAX_CAPTURE_DIM / maxDim;
        return new int[]{
                Math.max(1, Math.round(viewW * scale)),
                Math.max(1, Math.round(viewH * scale))
        };
    }

    private static SurfaceView findLargestSurfaceView(View root) {
        SurfaceView best = null;
        long bestArea = 0;
        if (root instanceof SurfaceView) {
            SurfaceView sv = (SurfaceView) root;
            if (sv.getVisibility() == View.VISIBLE && sv.getWidth() > 0 && sv.getHeight() > 0) {
                SurfaceHolder holder = sv.getHolder();
                if (holder != null && holder.getSurface() != null && holder.getSurface().isValid()) {
                    return sv;
                }
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                SurfaceView cand = findLargestSurfaceView(vg.getChildAt(i));
                if (cand != null) {
                    long area = (long) cand.getWidth() * cand.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        best = cand;
                    }
                }
            }
        }
        return best;
    }

    private static TextureView findLargestTextureView(View root) {
        TextureView best = null;
        long bestArea = 0;
        if (root instanceof TextureView) {
            TextureView tv = (TextureView) root;
            if (tv.getVisibility() == View.VISIBLE && tv.isAvailable()
                    && tv.getWidth() > 0 && tv.getHeight() > 0) {
                return tv;
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                TextureView cand = findLargestTextureView(vg.getChildAt(i));
                if (cand != null) {
                    long area = (long) cand.getWidth() * cand.getHeight();
                    if (area > bestArea) {
                        bestArea = area;
                        best = cand;
                    }
                }
            }
        }
        return best;
    }

    private static Handler getCopyHandler() {
        Handler h = copyHandler;
        if (h == null) {
            synchronized (VisualGabaritoDetector.class) {
                h = copyHandler;
                if (h == null) {
                    HandlerThread thread = new HandlerThread("QConcursosPixelCopy");
                    thread.setDaemon(true);
                    thread.start();
                    h = new Handler(thread.getLooper());
                    copyHandler = h;
                }
            }
        }
        return h;
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.3f", v);
    }

    private static String shorten(String s) {
        if (s == null) return "";
        String t = s.trim().replace('\n', ' ');
        return t.length() > 30 ? t.substring(0, 30) + "..." : t;
    }
}
