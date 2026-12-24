package fr.josselinonduty.snapchat.tools;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * BC44 non-destructive image editor operations. Every operation returns a new Bitmap and never
 * mutates the source; Session keeps the original plus an undo stack, and reset()/close() recycle
 * only derived copies. Cancel/reset always leaves the original pixels and file unchanged.
 */
public final class ImageEditor {
    private ImageEditor() {}

    public static final class Session {
        private final Bitmap original;
        private Bitmap current;
        private final Deque<Bitmap> history = new ArrayDeque<>();
        private final List<Bitmap> derived = new ArrayList<>();

        public Session(Bitmap original) {
            this.original = original;
            this.current = original;
        }

        public Bitmap original() { return original; }
        public Bitmap current() { return current; }
        public int undoDepth() { return history.size(); }
        public boolean canUndo() { return !history.isEmpty(); }

        public void apply(Bitmap next) {
            if (next == null || next == current || next == original) return;
            history.push(current);
            derived.add(next);
            current = next;
        }

        public Bitmap undo() {
            if (history.isEmpty()) return current;
            current = history.pop();
            return current;
        }

        public void reset() {
            history.clear();
            current = original;
            for (Bitmap b : derived) {
                try { if (b != null && b != original && !b.isRecycled()) b.recycle(); } catch (Throwable ignored) {}
            }
            derived.clear();
        }

        public void close() { reset(); }
    }

    public static Bitmap rotate90(Bitmap src, boolean clockwise) {
        if (src == null) return null;
        Matrix m = new Matrix();
        m.postRotate(clockwise ? 90f : -90f);
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
    }

    public static Bitmap cropRect(Bitmap src, float l, float t, float r, float b) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        int x0 = clamp(Math.round(l * w), 0, w - 1);
        int y0 = clamp(Math.round(t * h), 0, h - 1);
        int x1 = clamp(Math.round(r * w), x0 + 1, w);
        int y1 = clamp(Math.round(b * h), y0 + 1, h);
        int cw = Math.max(1, x1 - x0), ch = Math.max(1, y1 - y0);
        if (cw == w && ch == h) return src.copy(Bitmap.Config.ARGB_8888, true);
        return Bitmap.createBitmap(src, x0, y0, cw, ch);
    }

    /** Largest centered crop with the requested aspect ratio. */
    public static Bitmap cropCenter(Bitmap src, int aw, int ah) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        if (aw <= 0 || ah <= 0) return src.copy(Bitmap.Config.ARGB_8888, true);
        int cw, ch;
        if ((long) w * ah > (long) h * aw) {
            ch = h;
            cw = Math.max(1, Math.round(h * (float) aw / (float) ah));
        } else {
            cw = w;
            ch = Math.max(1, Math.round(w * (float) ah / (float) aw));
        }
        int x = Math.max(0, (w - cw) / 2), y = Math.max(0, (h - ch) / 2);
        if (cw == w && ch == h) return src.copy(Bitmap.Config.ARGB_8888, true);
        return Bitmap.createBitmap(src, x, y, cw, ch);
    }

    public static Bitmap addText(Bitmap src, String text, float xFrac, float yFrac, int color, float sizeFrac) {
        if (src == null) return null;
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        if (out == null) return null;
        Canvas canvas = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(Math.max(12f, out.getHeight() * Math.max(0.03f, sizeFrac)));
        p.setFakeBoldText(true);
        p.setTextAlign(Paint.Align.CENTER);
        p.setShadowLayer(Math.max(3f, out.getWidth() * 0.006f), 0f, 2f, 0xCC000000);
        canvas.drawText(text == null ? "" : text, out.getWidth() * xFrac, out.getHeight() * yFrac, p);
        return out;
    }

    public static Bitmap addShape(Bitmap src, boolean ellipse, RectF normalized, int color, float strokeFrac) {
        if (src == null) return null;
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        if (out == null) return null;
        Canvas canvas = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(3f, out.getWidth() * Math.max(0.004f, strokeFrac)));
        RectF r = normalizedRect(out, normalized);
        if (ellipse) canvas.drawOval(r, p);
        else canvas.drawRect(r, p);
        return out;
    }

    /** Mosaic pixelation over the normalized region; pixels outside stay untouched. */
    public static Bitmap mosaicBlur(Bitmap src, RectF normalized, int blockSize) {
        if (src == null) return null;
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        if (out == null) return null;
        RectF r = normalizedRect(out, normalized);
        int x0 = clamp((int) Math.floor(r.left), 0, out.getWidth() - 1);
        int y0 = clamp((int) Math.floor(r.top), 0, out.getHeight() - 1);
        int x1 = clamp((int) Math.ceil(r.right), x0 + 1, out.getWidth());
        int y1 = clamp((int) Math.ceil(r.bottom), y0 + 1, out.getHeight());
        int rw = x1 - x0, rh = y1 - y0;
        if (rw <= 0 || rh <= 0) return out;
        int[] px = new int[rw * rh];
        out.getPixels(px, 0, rw, x0, y0, rw, rh);
        int block = Math.max(2, blockSize);
        for (int by = 0; by < rh; by += block) {
            int ex = Math.min(rw, 0 + rw);
            for (int bx = 0; bx < rw; bx += block) {
                int bw = Math.min(block, ex - bx), bh = Math.min(block, rh - by);
                long a = 0, rr = 0, gg = 0, bb = 0;
                int count = bw * bh;
                for (int y = 0; y < bh; y++) {
                    int row = (by + y) * rw + bx;
                    for (int x = 0; x < bw; x++) {
                        int c = px[row + x];
                        a += Color.alpha(c);
                        rr += Color.red(c);
                        gg += Color.green(c);
                        bb += Color.blue(c);
                    }
                }
                int avg = Color.argb((int) (a / count), (int) (rr / count), (int) (gg / count), (int) (bb / count));
                for (int y = 0; y < bh; y++) {
                    int row = (by + y) * rw + bx;
                    for (int x = 0; x < bw; x++) px[row + x] = avg;
                }
            }
        }
        out.setPixels(px, 0, rw, x0, y0, rw, rh);
        return out;
    }

    private static RectF normalizedRect(Bitmap bmp, RectF n) {
        float l = n == null ? 0.1f : n.left, t = n == null ? 0.1f : n.top;
        float r = n == null ? 0.9f : n.right, b = n == null ? 0.9f : n.bottom;
        l = Math.max(0f, Math.min(1f, l));
        t = Math.max(0f, Math.min(1f, t));
        r = Math.max(0f, Math.min(1f, r));
        b = Math.max(0f, Math.min(1f, b));
        if (r <= l) r = Math.min(1f, l + 0.01f);
        if (b <= t) b = Math.min(1f, t + 0.01f);
        float w = bmp.getWidth(), h = bmp.getHeight();
        return new RectF(l * w, t * h, r * w, b * h);
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static long checksum(Bitmap bmp) {
        if (bmp == null) return 0L;
        int w = bmp.getWidth(), h = bmp.getHeight();
        int[] px = new int[w * h];
        bmp.getPixels(px, 0, w, 0, 0, w, h);
        long sum = 1469598103934665603L;
        for (int c : px) {
            sum ^= (c & 0xffffffffL);
            sum *= 1099511628211L;
        }
        return sum;
    }

    private static int countDifferent(Bitmap a, Bitmap b) {
        if (a == null || b == null || a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) return -1;
        int w = a.getWidth(), h = a.getHeight();
        int[] pa = new int[w * h], pb = new int[w * h];
        a.getPixels(pa, 0, w, 0, 0, w, h);
        b.getPixels(pb, 0, w, 0, 0, w, h);
        int n = 0;
        for (int i = 0; i < pa.length; i++) if (pa[i] != pb[i]) n++;
        return n;
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        Bitmap src = null;
        Session session = null;
        List<Bitmap> extras = new ArrayList<>();
        try {
            src = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888);
            int[] half = new int[64 * 32];
            for (int y = 0; y < 32; y++) for (int x = 0; x < 64; x++) half[y * 64 + x] = x < 32 ? 0xFFFF0000 : 0xFF0000FF;
            src.setPixels(half, 0, 64, 0, 0, 64, 32);
            long originalSum = checksum(src);

            Bitmap rot = rotate90(src, true);
            extras.add(rot);
            boolean rotOk = rot != null && rot.getWidth() == 32 && rot.getHeight() == 64
                    && rot.getPixel(0, 0) == 0xFFFF0000 && rot.getPixel(31, 63) == 0xFF0000FF;
            sb.append((rotOk ? "PASS " : "FAIL ") + "rotate_90_dimensions_pixels\n");
            if (rotOk) pass++; else fail++;

            Bitmap sq = cropCenter(src, 1, 1);
            extras.add(sq);
            Bitmap wide = cropCenter(src, 4, 3);
            extras.add(wide);
            Bitmap rect = cropRect(src, 0.5f, 0f, 1f, 1f);
            extras.add(rect);
            boolean cropOk = sq != null && sq.getWidth() == 32 && sq.getHeight() == 32
                    && sq.getPixel(0, 0) == 0xFFFF0000 && sq.getPixel(31, 0) == 0xFF0000FF
                    && wide != null && wide.getWidth() == 43 && wide.getHeight() == 32
                    && rect != null && rect.getWidth() == 32 && rect.getHeight() == 32
                    && rect.getPixel(0, 0) == 0xFF0000FF;
            sb.append((cropOk ? "PASS " : "FAIL ") + "crop_square_ratio_rect\n");
            if (cropOk) pass++; else fail++;

            Bitmap text = addText(src, "Hi", 0.5f, 0.6f, 0xFFFFFFFF, 0.4f);
            extras.add(text);
            Bitmap shapeRect = addShape(src, false, new RectF(0.1f, 0.1f, 0.5f, 0.5f), 0xFFFFFF00, 0.05f);
            extras.add(shapeRect);
            Bitmap shapeOval = addShape(src, true, new RectF(0.55f, 0.55f, 0.9f, 0.9f), 0xFFFF00FF, 0.05f);
            extras.add(shapeOval);
            boolean drawOk = text != null && countDifferent(src, text) > 0
                    && shapeRect != null && countDifferent(src, shapeRect) > 0
                    && shapeOval != null && countDifferent(src, shapeOval) > 0
                    && checksum(src) == originalSum;
            sb.append((drawOk ? "PASS " : "FAIL ") + "text_and_shapes_change_copy_only\n");
            if (drawOk) pass++; else fail++;

            // Noisy 32x32 bitmap for mosaic uniformity inside one block, untouched outside region.
            Bitmap noise = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888);
            int[] np = new int[32 * 32];
            for (int i = 0; i < np.length; i++) np[i] = 0xFF000000 | ((i * 37) & 0x00FFFFFF);
            noise.setPixels(np, 0, 32, 0, 0, 32, 32);
            extras.add(noise);
            Bitmap mosaic = mosaicBlur(noise, new RectF(0f, 0f, 0.5f, 0.5f), 4);
            extras.add(mosaic);
            boolean uniform = true;
            int first = mosaic.getPixel(0, 0);
            for (int y = 0; y < 4 && uniform; y++) for (int x = 0; x < 4; x++) if (mosaic.getPixel(x, y) != first) { uniform = false; break; }
            boolean outside = mosaic.getPixel(16, 16) == noise.getPixel(16, 16) && mosaic.getPixel(31, 31) == noise.getPixel(31, 31);
            boolean mosaicOk = uniform && outside && countDifferent(noise, mosaic) > 0;
            sb.append((mosaicOk ? "PASS " : "FAIL ") + "mosaic_block_uniform_outside_kept\n");
            if (mosaicOk) pass++; else fail++;

            session = new Session(src);
            session.apply(rotate90(src, true));
            session.apply(addShape(session.current(), false, new RectF(0.1f, 0.1f, 0.5f, 0.5f), 0xFFFFFF00, 0.05f));
            boolean depth = session.undoDepth() == 2 && session.current().getWidth() == 32 && session.current().getHeight() == 64;
            Bitmap afterUndo = session.undo();
            boolean undo1 = afterUndo.getWidth() == 32 && afterUndo.getHeight() == 64 && session.undoDepth() == 1;
            Bitmap afterUndo2 = session.undo();
            boolean undo2 = afterUndo2 == src && session.undoDepth() == 0 && !session.canUndo();
            session.apply(rotate90(src, false));
            session.reset();
            boolean resetOk = session.current() == src && session.undoDepth() == 0 && checksum(src) == originalSum;
            boolean undoOk = depth && undo1 && undo2 && resetOk;
            sb.append((undoOk ? "PASS " : "FAIL ") + "undo_chain_reset_preserves_original\n");
            if (undoOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL image_editor_selftest_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        } finally {
            try { if (session != null) session.close(); } catch (Throwable ignored) {}
            try { if (src != null && !src.isRecycled()) src.recycle(); } catch (Throwable ignored) {}
            for (Bitmap b : extras) {
                try { if (b != null && b != src && !b.isRecycled()) b.recycle(); } catch (Throwable ignored) {}
            }
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
