package dev.materialtidal.extension.tidal.jam;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.view.View;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;

/**
 * Shared LRU circular bitmap cache &amp; corner badge renderer for Jam participant avatars.
 * Used across {@link JamBottomSheet}, {@code ExpressivePlayQueueController}, and
 * {@code DesktopQueuePanelRenderer}.
 */
public final class JamAvatarCache {

    private static final int MAX_CACHE_ENTRIES = 36;
    private static final int TARGET_SIZE_PX = 96;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(MAX_CACHE_ENTRIES);
    private static final Map<String, List<Runnable>> IN_FLIGHT = new HashMap<>();
    private static final ExecutorService EXEC = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "JamAvatarLoader");
        t.setDaemon(true);
        return t;
    });

    private static final Paint BITMAP_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final Paint RING_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint FILL_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint TEXT_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF DEST_RECT = new RectF();

    static {
        TEXT_PAINT.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        TEXT_PAINT.setTextAlign(Paint.Align.CENTER);
    }

    private JamAvatarCache() {
    }

    public static Bitmap getOrLoad(String url, Runnable onLoaded) {
        if (url == null) {
            return null;
        }
        String key = url.trim();
        if (key.isEmpty() || (!key.startsWith("http://") && !key.startsWith("https://"))) {
            return null;
        }
        Bitmap cached = CACHE.get(key);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        boolean shouldStart;
        synchronized (IN_FLIGHT) {
            List<Runnable> waiters = IN_FLIGHT.get(key);
            if (waiters != null) {
                if (onLoaded != null && waiters.size() < 24) {
                    waiters.add(onLoaded);
                }
                shouldStart = false;
            } else {
                waiters = new ArrayList<>(4);
                if (onLoaded != null) {
                    waiters.add(onLoaded);
                }
                IN_FLIGHT.put(key, waiters);
                shouldStart = true;
            }
        }
        if (shouldStart) {
            EXEC.execute(() -> {
                Bitmap result = fetchCircularBitmap(key);
                List<Runnable> toNotify;
                synchronized (IN_FLIGHT) {
                    toNotify = IN_FLIGHT.remove(key);
                }
                if (result != null) {
                    CACHE.put(key, result);
                    if (toNotify != null && !toNotify.isEmpty()) {
                        MAIN.post(() -> {
                            for (Runnable r : toNotify) {
                                try {
                                    r.run();
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                    }
                }
            });
        }
        return null;
    }

    private static Bitmap fetchCircularBitmap(String urlStr) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }
            byte[] bytes;
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream(8192);
                byte[] buf = new byte[4096];
                int n;
                int total = 0;
                while ((n = in.read(buf)) != -1) {
                    total += n;
                    if (total > 2 * 1024 * 1024) {
                        return null;
                    }
                    out.write(buf, 0, n);
                }
                bytes = out.toByteArray();
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            int w = bounds.outWidth;
            int h = bounds.outHeight;
            if (w <= 0 || h <= 0) {
                return null;
            }
            int inSample = 1;
            int minSide = Math.min(w, h);
            while (minSide / (inSample * 2) >= TARGET_SIZE_PX) {
                inSample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = inSample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
            if (decoded == null) {
                return null;
            }
            Bitmap circular = cropToCircle(decoded, TARGET_SIZE_PX);
            if (circular != decoded) {
                decoded.recycle();
            }
            return circular;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static Bitmap cropToCircle(Bitmap src, int sizePx) {
        int sw = src.getWidth();
        int sh = src.getHeight();
        int crop = Math.min(sw, sh);
        if (crop <= 0) {
            return src;
        }
        Bitmap out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        BitmapShader shader = new BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix m = new Matrix();
        float scale = sizePx / (float) crop;
        float dx = (sw - crop) * 0.5f;
        float dy = (sh - crop) * 0.5f;
        m.setTranslate(-dx, -dy);
        m.postScale(scale, scale);
        shader.setLocalMatrix(m);
        p.setShader(shader);
        float r = sizePx * 0.5f;
        canvas.drawCircle(r, r, r, p);
        return out;
    }

    public static String monogramFor(String name) {
        if (name == null) {
            return "?";
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        int cp = trimmed.codePointAt(0);
        return new String(Character.toChars(cp)).toUpperCase(Locale.ROOT);
    }

    public static int resolveFallbackBg(String name, int defaultBg) {
        if (name == null || name.trim().isEmpty()) {
            return defaultBg;
        }
        int h = Math.abs(name.trim().toLowerCase(Locale.ROOT).hashCode());
        int bucket = h % 3;
        try {
            if (bucket == 0) {
                return MaterialYouColorEngine.getPrimaryContainer();
            } else if (bucket == 1) {
                return MaterialYouColorEngine.getSecondaryContainer();
            } else {
                return MaterialYouColorEngine.getTertiaryContainer();
            }
        } catch (Throwable ignored) {
            return defaultBg;
        }
    }

    public static int resolveFallbackFg(String name, int defaultFg) {
        if (name == null || name.trim().isEmpty()) {
            return defaultFg;
        }
        int h = Math.abs(name.trim().toLowerCase(Locale.ROOT).hashCode());
        int bucket = h % 3;
        try {
            if (bucket == 0) {
                return MaterialYouColorEngine.getOnPrimaryContainer();
            } else if (bucket == 1) {
                return MaterialYouColorEngine.getOnSecondaryContainer();
            } else {
                return MaterialYouColorEngine.getOnTertiaryContainer();
            }
        } catch (Throwable ignored) {
            return defaultFg;
        }
    }

    /**
     * Draws a crisp circular avatar badge (or monogram fallback) with an outer cutout ring
     * directly onto a Canvas (used by {@code DesktopQueuePanelRenderer}).
     */
    public static void drawCanvasBadge(
            Canvas canvas,
            float cx,
            float cy,
            float radiusPx,
            float density,
            String addedBy,
            String avatarUrl,
            int ringColor,
            int fallbackBg,
            int fallbackFg,
            float alpha,
            Runnable onLoaded
    ) {
        if (canvas == null || radiusPx <= 1f || alpha <= 0.01f) {
            return;
        }
        int a255 = Math.max(0, Math.min(255, Math.round(255f * alpha)));
        float ringPx = Math.max(1.2f, 1.75f * density);
        float innerR = Math.max(1f, radiusPx - ringPx);

        if (Color.alpha(ringColor) > 0) {
            RING_PAINT.setStyle(Paint.Style.FILL);
            RING_PAINT.setColor(withAlpha(ringColor, Math.round(Color.alpha(ringColor) * alpha)));
            canvas.drawCircle(cx, cy, radiusPx, RING_PAINT);
        }

        Bitmap bmp = getOrLoad(avatarUrl, onLoaded);
        if (bmp != null && !bmp.isRecycled()) {
            BITMAP_PAINT.setAlpha(a255);
            DEST_RECT.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR);
            canvas.drawBitmap(bmp, null, DEST_RECT, BITMAP_PAINT);
        } else {
            FILL_PAINT.setStyle(Paint.Style.FILL);
            FILL_PAINT.setColor(withAlpha(fallbackBg, a255));
            canvas.drawCircle(cx, cy, innerR, FILL_PAINT);

            String mono = monogramFor(addedBy);
            TEXT_PAINT.setColor(withAlpha(fallbackFg, a255));
            TEXT_PAINT.setTextSize(innerR * 1.15f);
            Paint.FontMetrics fm = TEXT_PAINT.getFontMetrics();
            float base = cy - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(mono, cx, base, TEXT_PAINT);
        }
    }

    /**
     * Reusable Drawable for the bottom-right cover avatar badge in Android View overlays
     * (e.g. {@code ExpressivePlayQueueController}) and circular participant avatars.
     */
    public static final class AddedByAvatarBadgeDrawable extends Drawable {
        private final float density;
        private final float ringWidthDp;
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF dest = new RectF();

        private String addedBy = "";
        private String avatarUrl = "";
        private int ringColor = 0xFF141418;
        private int fallbackBg = 0xFF28423F;
        private int fallbackFg = 0xFFB8FFF6;
        private int alpha = 255;

        public AddedByAvatarBadgeDrawable(float density) {
            this(density, 1.75f);
        }

        public AddedByAvatarBadgeDrawable(float density, float ringWidthDp) {
            this.density = density;
            this.ringWidthDp = Math.max(0f, ringWidthDp);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        public void update(
                String addedBy,
                String avatarUrl,
                int ringColor,
                int fallbackBg,
                int fallbackFg,
                View hostView
        ) {
            this.addedBy = addedBy != null ? addedBy : "";
            this.avatarUrl = avatarUrl != null ? avatarUrl.trim() : "";
            this.ringColor = ringColor;
            this.fallbackBg = fallbackBg;
            this.fallbackFg = fallbackFg;
            if (!this.avatarUrl.isEmpty() && hostView != null) {
                getOrLoad(this.avatarUrl, () -> {
                    invalidateSelf();
                    hostView.invalidate();
                });
            }
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float outerR = Math.min(b.width(), b.height()) * 0.5f;
            float ringPx = ringWidthDp > 0f ? Math.max(1f, ringWidthDp * density) : 0f;
            float innerR = Math.max(1f, outerR - ringPx);

            if (ringPx > 0f && Color.alpha(ringColor) > 0) {
                ringPaint.setStyle(Paint.Style.FILL);
                ringPaint.setColor(withAlpha(ringColor, Math.round(Color.alpha(ringColor) * (alpha / 255f))));
                canvas.drawCircle(cx, cy, outerR, ringPaint);
            }

            Bitmap bmp = !avatarUrl.isEmpty() ? getOrLoad(avatarUrl, this::invalidateSelf) : null;
            if (bmp != null && !bmp.isRecycled()) {
                bitmapPaint.setAlpha(alpha);
                dest.set(cx - innerR, cy - innerR, cx + innerR, cy + innerR);
                canvas.drawBitmap(bmp, null, dest, bitmapPaint);
            } else {
                fillPaint.setStyle(Paint.Style.FILL);
                fillPaint.setColor(withAlpha(fallbackBg, alpha));
                canvas.drawCircle(cx, cy, innerR, fillPaint);

                String mono = monogramFor(addedBy);
                textPaint.setColor(withAlpha(fallbackFg, alpha));
                textPaint.setTextSize(innerR * 1.12f);
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float base = cy - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(mono, cx, base, textPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = Math.max(0, Math.min(255, alpha));
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            bitmapPaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
            textPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static int withAlpha(int argb, int a) {
        return (argb & 0x00FFFFFF) | (Math.max(0, Math.min(255, a)) << 24);
    }
}
