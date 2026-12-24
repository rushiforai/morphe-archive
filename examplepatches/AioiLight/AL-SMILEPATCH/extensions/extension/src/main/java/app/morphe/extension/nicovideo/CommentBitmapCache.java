package app.morphe.extension.nicovideo;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Looper;
import android.text.Layout;
import android.util.LruCache;

/**
 * Per-line {@link Layout} ({@code StaticLayout}) LRU cache for Niconico's
 * comment draw helper ({@code he0.c(Canvas, String, float, float, Paint, Paint): float}).
 *
 * <p>Why direct {@code StaticLayout} caching instead of {@code Bitmap} or
 * {@code RenderNode} caching:
 * <ul>
 *   <li>Software {@code Bitmap} caching allocates 400–800 KiB per line, runs
 *       CPU Skia rasterization on the UI thread, uploads GPU textures, and
 *       thrashes LRU on dense danmaku.
 *   <li>{@code RenderNode} caching adds/removes dozens of child HWUI
 *       {@code RenderNode} sub-trees inside Compose's {@code Canvas} as
 *       comments enter and leave the viewport.
 *   <li>Caching the immutable {@code StaticLayout} objects built by
 *       {@code he0.c} (blur + fill, plus the stroke layout when
 *       {@code Add outline to comments} is enabled) eliminates per-frame
 *       {@code EmojiCompat.process()}, {@code new TextPaint()}, and
 *       {@code StaticLayout.Builder.obtain().build()} while replaying the exact
 *       same native {@code Layout.draw(Canvas)} calls directly onto Compose's
 *       canvas — zero bitmaps, zero child RenderNodes, works on all API levels
 *       (API 26+), and supports both plain and emoji comments.
 * </ul>
 *
 * <p>Also culls comments outside {@link Canvas#getClipBounds(Rect)} so comments
 * lingering ~1 s before entering the right edge or ~1 s after leaving the left
 * edge skip building and drawing completely.
 */
public final class CommentBitmapCache {
    /**
     * Active LRU cap. Holds ~2x the raised max comment count (100) while using
     * only a few hundred KiB of plain Java heap.
     */
    private static final int MAX_ENTRIES = 192;

    private static final Thread MAIN_THREAD = resolveMainThread();

    /** Reusable lookup key to avoid per-frame allocations on cache hits. */
    private static final CacheKey PROBE_KEY = new CacheKey();

    /** Reusable clip rect for zero-allocation off-screen culling. */
    private static final Rect CLIP_RECT = new Rect();

    private static final LruCache<CacheKey, LayoutEntry> CACHE =
            new LruCache<CacheKey, LayoutEntry>(MAX_ENTRIES);

    // ---- Field read directly by patched bytecode in he0.c ----

    /** Advance width returned on the most recent cache hit or off-screen skip. */
    public static float sLastAdvance;

    // ---- Internal pending-capture state during a cache miss (main thread only) ----

    private static CacheKey sPendingKey;
    private static float sPendingTextSize;
    private static Layout sPendingLayout0;
    private static Layout sPendingLayout1;
    private static Layout sPendingLayout2;
    private static int sPendingCount;

    private CommentBitmapCache() {
    }

    private static Thread resolveMainThread() {
        try {
            Looper main = Looper.getMainLooper();
            return main != null ? main.getThread() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void clearPending() {
        sPendingKey = null;
        sPendingLayout0 = null;
        sPendingLayout1 = null;
        sPendingLayout2 = null;
        sPendingCount = 0;
    }

    /**
     * Entry hook inserted at index 0 of {@code he0.c}.
     *
     * @return {@code true} if the line was drawn from cache or culled
     *         off-screen (caller must return {@link #sLastAdvance}), or
     *         {@code false} if the original method body should run directly on
     *         {@code target} while {@link #recordLayout(Layout)} captures the
     *         built {@code StaticLayout}s.
     */
    public static boolean tryDrawCached(
            Canvas target,
            String text,
            float x,
            float y,
            Paint fill,
            Paint back
    ) {
        if (sPendingKey != null) {
            clearPending();
        }

        if (MAIN_THREAD != null && Thread.currentThread() != MAIN_THREAD) {
            return false;
        }
        if (target == null || text == null || text.isEmpty() || fill == null || back == null) {
            return false;
        }

        float textSize = fill.getTextSize();
        if (!(textSize > 0.0f) || textSize > 512.0f) {
            return false;
        }

        boolean hasClip = target.getClipBounds(CLIP_RECT)
                && CLIP_RECT.right > CLIP_RECT.left
                && CLIP_RECT.bottom > CLIP_RECT.top;

        // Visual overhang margin for outline stroke + BlurMaskFilter(2.0f).
        float pad = textSize * 0.25f + 12.0f;

        int fillColor = fill.getColor();
        int backColor = back.getColor();
        int textSizeBits = Float.floatToRawIntBits(textSize);
        Typeface typeface = fill.getTypeface();

        PROBE_KEY.set(text, fillColor, backColor, textSizeBits, typeface);
        LayoutEntry hit = CACHE.get(PROBE_KEY);
        PROBE_KEY.text = null;
        PROBE_KEY.typeface = null;

        if (hit != null) {
            sLastAdvance = hit.advanceWidth;
            // Cull comments completely outside the visible clip rect while still
            // returning exact advanceWidth for multi-chunk long comments.
            if (hasClip) {
                if ((x + hit.advanceWidth + pad) <= (float) CLIP_RECT.left
                        || (x - pad) >= (float) CLIP_RECT.right
                        || (y + hit.below) <= (float) CLIP_RECT.top
                        || (y - hit.above) >= (float) CLIP_RECT.bottom) {
                    return true;
                }
            }
            target.save();
            target.translate(x, y + (float) hit.lineAscent);
            if (hit.layout0 != null) {
                hit.layout0.draw(target);
            }
            if (hit.layout1 != null) {
                hit.layout1.draw(target);
            }
            if (hit.layout2 != null) {
                hit.layout2.draw(target);
            }
            target.restore();
            return true;
        }

        // Skip building StaticLayouts for comments still waiting off the right edge.
        if (hasClip && (x - pad) >= (float) CLIP_RECT.right) {
            sLastAdvance = 0.0f;
            return true;
        }

        // Cache miss: let original he0.c run directly on target and capture
        // the StaticLayouts it draws via recordLayout().
        sPendingKey = new CacheKey(text, fillColor, backColor, textSizeBits, typeface);
        sPendingTextSize = textSize;
        sPendingLayout0 = null;
        sPendingLayout1 = null;
        sPendingLayout2 = null;
        sPendingCount = 0;
        return false;
    }

    /**
     * Inserted right after each {@link Layout#draw(Canvas)} call in {@code he0.c}.
     * Records the drawn {@code StaticLayout}s in draw order (stroke, blur, fill).
     */
    public static void recordLayout(Layout layout) {
        if (sPendingKey == null || layout == null) {
            return;
        }
        int idx = sPendingCount;
        if (idx == 0) {
            sPendingLayout0 = layout;
            sPendingCount = 1;
        } else if (idx == 1) {
            sPendingLayout1 = layout;
            sPendingCount = 2;
        } else if (idx == 2) {
            sPendingLayout2 = layout;
            sPendingCount = 3;
        } else {
            // More than 3 layouts is unexpected; abort caching this entry.
            clearPending();
        }
    }

    /**
     * Inserted immediately before each original {@code return} in {@code he0.c}.
     * Stores the captured {@code StaticLayout}s into the LRU cache.
     */
    public static float finishCapture(float advanceWidth) {
        CacheKey key = sPendingKey;
        if (key == null) {
            return advanceWidth;
        }

        Layout l0 = sPendingLayout0;
        Layout l1 = sPendingLayout1;
        Layout l2 = sPendingLayout2;
        int count = sPendingCount;
        float textSize = sPendingTextSize;
        clearPending();

        if (count >= 2 && advanceWidth >= 0.0f) {
            // The last layout drawn by he0.c is always the fill layout whose
            // getLineAscent(0) is used for vertical baseline alignment.
            Layout fillLayout = count == 3 ? l2 : l1;
            if (fillLayout != null) {
                int lineAscent = fillLayout.getLineAscent(0);
                float above = textSize * 1.35f + 16.0f;
                float below = textSize * 0.55f + 16.0f;
                CACHE.put(key, new LayoutEntry(l0, l1, l2, lineAscent, above, below, advanceWidth));
            }
        }
        return advanceWidth;
    }

    private static final class CacheKey {
        String text;
        int fillColor;
        int backColor;
        int textSizeBits;
        Typeface typeface;
        int hash;

        CacheKey() {
        }

        CacheKey(String text, int fillColor, int backColor, int textSizeBits, Typeface typeface) {
            set(text, fillColor, backColor, textSizeBits, typeface);
        }

        void set(String text, int fillColor, int backColor, int textSizeBits, Typeface typeface) {
            this.text = text;
            this.fillColor = fillColor;
            this.backColor = backColor;
            this.textSizeBits = textSizeBits;
            this.typeface = typeface;
            int h = text.hashCode();
            h = 31 * h + fillColor;
            h = 31 * h + backColor;
            h = 31 * h + textSizeBits;
            h = 31 * h + (typeface != null ? typeface.hashCode() : 0);
            this.hash = h;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CacheKey)) return false;
            CacheKey other = (CacheKey) o;
            if (this.hash != other.hash
                    || this.fillColor != other.fillColor
                    || this.backColor != other.backColor
                    || this.textSizeBits != other.textSizeBits) {
                return false;
            }
            if (!this.text.equals(other.text)) {
                return false;
            }
            return this.typeface == other.typeface
                    || (this.typeface != null && this.typeface.equals(other.typeface));
        }
    }

    private static final class LayoutEntry {
        final Layout layout0;
        final Layout layout1;
        final Layout layout2;
        final int lineAscent;
        final float above;
        final float below;
        final float advanceWidth;

        LayoutEntry(
                Layout layout0,
                Layout layout1,
                Layout layout2,
                int lineAscent,
                float above,
                float below,
                float advanceWidth
        ) {
            this.layout0 = layout0;
            this.layout1 = layout1;
            this.layout2 = layout2;
            this.lineAscent = lineAscent;
            this.above = above;
            this.below = below;
            this.advanceWidth = advanceWidth;
        }
    }
}
