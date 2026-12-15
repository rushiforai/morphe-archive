package app.template.extension.zalo.document;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfRenderer;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.OverScroller;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * Pages of a PDF stacked vertically, fitted to the width, with pinch and double-tap zoom.
 * Pages render lazily on one worker thread (PdfRenderer allows one open page at a time) and a few
 * stay cached; zoom past 1.5x re-renders at 2x, further zoom only scales the bitmap.
 */
@SuppressLint("ViewConstructor")
final class PdfPageView extends View {
    interface PageListener {
        void onPage(int index, int count);
    }

    private static final float MAX_ZOOM = 4f;
    private static final float DOUBLE_TAP_ZOOM = 2.5f;
    /** Rendered pages kept, by pixel bytes (native memory on API 26+); always at least the newest page. */
    private static final long CACHE_BYTES = 96L * 1024 * 1024;

    private final PdfRenderer renderer;
    private final float[] pageWidth;
    private final float[] pageHeight;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Map<Integer, Bitmap> cache = new LinkedHashMap<>(16, 0.75f, true);
    private final Map<Integer, Integer> cacheScale = new LinkedHashMap<>();
    private final Set<Integer> pending = new HashSet<>();
    /** Pages whose render threw: drawn blank instead of retried on every frame. */
    private final Set<Integer> failed = new HashSet<>();
    private final Paint pagePaint = new Paint();
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF dest = new RectF();
    private final OverScroller scroller;
    private final GestureDetector gestures;
    private final ScaleGestureDetector scaleGestures;
    private final int gap;
    private final PageListener listener;

    /** Page tops and heights in "fit" pixels (zoom 1), computed for the current width. */
    private float[] top = new float[0];
    private float[] height = new float[0];
    private float fit;
    private float documentHeight;
    private float zoom = 1f;
    private float scrollX;
    private float scrollY;
    private int shownPage = -1;
    private boolean closed;

    PdfPageView(Context context, PdfRenderer renderer, int background, PageListener listener) {
        super(context);
        this.renderer = renderer;
        this.listener = listener;
        int count = renderer.getPageCount();
        pageWidth = new float[count];
        pageHeight = new float[count];
        for (int i = 0; i < count; i++) {
            try (PdfRenderer.Page page = renderer.openPage(i)) {
                pageWidth[i] = page.getWidth();
                pageHeight[i] = page.getHeight();
            }
        }
        gap = Math.round(8 * context.getResources().getDisplayMetrics().density);
        setBackgroundColor(background);
        pagePaint.setColor(Color.WHITE);
        scroller = new OverScroller(context);
        gestures = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent event) {
                scroller.forceFinished(true);
                return true;
            }

            @Override
            public boolean onScroll(MotionEvent first, MotionEvent event, float dx, float dy) {
                moveTo(scrollX + dx, scrollY + dy);
                return true;
            }

            @Override
            public boolean onFling(MotionEvent first, MotionEvent event, float vx, float vy) {
                scroller.fling(Math.round(scrollX), Math.round(scrollY), -Math.round(vx), -Math.round(vy),
                    0, Math.round(maxScrollX()), 0, Math.round(maxScrollY()));
                postInvalidateOnAnimation();
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent event) {
                zoomAround(zoom > 1.01f ? 1f : DOUBLE_TAP_ZOOM, event.getX(), event.getY());
                return true;
            }
        });
        scaleGestures = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                zoomAround(zoom * detector.getScaleFactor(), detector.getFocusX(), detector.getFocusY());
                return true;
            }
        });
        setContentDescription("PDF, " + count + " trang");
    }

    /** Stops rendering and closes the renderer (after any page render in flight). */
    void close() {
        closed = true;
        worker.execute(renderer::close);
        worker.shutdown();
        cache.clear();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        float anchor = documentHeight > 0 ? (scrollY + height / 2f) / (documentHeight * zoom) : 0;
        layoutPages(width);
        moveTo(scrollX, anchor * documentHeight * zoom - height / 2f);
    }

    private void layoutPages(int width) {
        int count = pageWidth.length;
        float widest = 1;
        for (float value : pageWidth) widest = Math.max(widest, value);
        fit = Math.max(1, width - 2 * gap) / widest;
        top = new float[count];
        height = new float[count];
        float y = gap;
        for (int i = 0; i < count; i++) {
            top[i] = y;
            height[i] = pageHeight[i] * fit;
            y += height[i] + gap;
        }
        documentHeight = y;
        cache.clear();
        cacheScale.clear();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleGestures.onTouchEvent(event);
        if (!scaleGestures.isInProgress()) gestures.onTouchEvent(event);
        return true;
    }

    @Override
    public void computeScroll() {
        if (scroller.computeScrollOffset()) {
            moveTo(scroller.getCurrX(), scroller.getCurrY());
            postInvalidateOnAnimation();
        }
    }

    private float maxScrollX() {
        return Math.max(0, getWidth() * zoom - getWidth());
    }

    private float maxScrollY() {
        return Math.max(0, documentHeight * zoom - getHeight());
    }

    private void moveTo(float x, float y) {
        scrollX = Math.max(0, Math.min(x, maxScrollX()));
        scrollY = Math.max(0, Math.min(y, maxScrollY()));
        invalidate();
    }

    private void zoomAround(float target, float focusX, float focusY) {
        float next = Math.max(1f, Math.min(target, MAX_ZOOM));
        float documentX = (scrollX + focusX) / zoom;
        float documentY = (scrollY + focusY) / zoom;
        zoom = next;
        moveTo(documentX * zoom - focusX, documentY * zoom - focusY);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (top.length == 0 || closed) return;
        int wanted = zoom > 1.5f ? 2 : 1;
        float viewTop = scrollY / zoom;
        float viewBottom = (scrollY + getHeight()) / zoom;
        float middle = (viewTop + viewBottom) / 2;
        int current = 0;
        for (int i = 0; i < top.length; i++) {
            if (top[i] <= middle) current = i;
            if (top[i] + height[i] < viewTop) continue;
            if (top[i] > viewBottom) break;
            float left = (getWidth() - pageWidth[i] * fit) / 2;
            dest.set(left * zoom - scrollX, top[i] * zoom - scrollY,
                (left + pageWidth[i] * fit) * zoom - scrollX, (top[i] + height[i]) * zoom - scrollY);
            canvas.drawRect(dest, pagePaint);
            Bitmap bitmap = cache.get(i);
            Integer scale = cacheScale.get(i);
            if (bitmap != null) canvas.drawBitmap(bitmap, null, dest, bitmapPaint);
            if ((bitmap == null || scale == null || scale != wanted) && !failed.contains(i)) render(i, wanted);
        }
        if (current != shownPage) {
            shownPage = current;
            listener.onPage(current, top.length);
        }
    }

    private void render(int index, int scale) {
        if (!pending.add(index)) return;
        int width = Math.max(1, Math.round(pageWidth[index] * fit * scale));
        int bitmapHeight = Math.max(1, Math.round(pageHeight[index] * fit * scale));
        worker.execute(() -> {
            Bitmap bitmap = null;
            try {
                if (closed) return;
                bitmap = Bitmap.createBitmap(width, bitmapHeight, Bitmap.Config.ARGB_8888);
                bitmap.eraseColor(Color.WHITE);
                try (PdfRenderer.Page page = renderer.openPage(index)) {
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                }
            } catch (RuntimeException | OutOfMemoryError failure) {
                NezumiLog.swallowedOnce(Patch.OPEN_DOCUMENTS_IN_APP, "PdfPageView", "page render failed", failure);
                bitmap = null;
            }
            Bitmap rendered = bitmap;
            main.post(() -> {
                pending.remove(index);
                if (closed) return;
                if (rendered == null) {
                    failed.add(index);
                    return;
                }
                cache.put(index, rendered);
                cacheScale.put(index, scale);
                long bytes = 0;
                for (Bitmap cached : cache.values()) bytes += cached.getAllocationByteCount();
                while (bytes > CACHE_BYTES && cache.size() > 1) {
                    Integer eldest = cache.keySet().iterator().next();
                    bytes -= cache.remove(eldest).getAllocationByteCount();
                    cacheScale.remove(eldest);
                }
                invalidate();
            });
        });
    }
}
