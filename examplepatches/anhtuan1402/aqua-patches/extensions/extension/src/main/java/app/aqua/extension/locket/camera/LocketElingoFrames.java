package app.aqua.extension.locket.camera;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * On-demand cached catalog & exact-cell Photobooth compositor for the 323 Elingo WebP frames
 * across 9 Vietnamese categories (1-shot overlays + 2/3/4-shot WebP Photobooth frames).
 *
 * Metadata index (frames.json) is bundled locally (~53 KB), while individual WebP files are
 * downloaded lazily from the repository's locket-frames branch only when opened/selected
 * and cached permanently on device storage for offline reuse.
 */
@SuppressWarnings("unused")
public final class LocketElingoFrames {

    public static final String PREFIX = "elingo:";
    public static final String ASSET_DIR = "aqua_elingo";
    private static final String CACHE_DIR_NAME = "aqua_elingo_cache";
    private static final String INDEX_FILE = "frames.json";

    private static final String REMOTE_PRIMARY =
        "https://cdn.jsdelivr.net/gh/anhtuan1402/aqua-patches@locket-frames/";
    private static final String REMOTE_FALLBACK =
        "https://raw.githubusercontent.com/anhtuan1402/aqua-patches/locket-frames/";

    public static final String[] CATEGORIES = {
        "Locket & tối giản",
        "Hoạt hình",
        "Tình yêu & bạn bè",
        "Film & Polaroid",
        "Idol, game & thể thao",
        "Thú cưng & vui nhộn",
        "Nghệ thuật & thiên nhiên",
        "Lễ hội & sinh nhật",
        "Học đường",
    };

    public static final class ElingoItem {
        public final String id;
        public final String file;
        public final String name;
        public final String category;
        public final float[][] cells; // normalized [x, y, w, h] in 0..1

        ElingoItem(String file, String name, String category, float[][] cells) {
            this.file = file;
            this.id = PREFIX + file;
            this.name = name;
            this.category = category;
            this.cells = cells != null ? cells : new float[0][];
        }

        public boolean isSingleShot() {
            return cells.length == 0;
        }

        public int shotCount() {
            return cells.length == 0 ? 1 : cells.length;
        }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService IO_EXEC = Executors.newFixedThreadPool(4);
    private static final ConcurrentHashMap<String, Object> FILE_LOCKS = new ConcurrentHashMap<>();

    private static final Object CATALOG_LOCK = new Object();
    private static volatile List<ElingoItem> cachedCatalog;
    private static volatile Map<String, ElingoItem> cachedById;

    private static final Object FULL_LOCK = new Object();
    private static String cachedFullId;
    private static Bitmap cachedFullBitmap;

    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<>(96);

    private LocketElingoFrames() { }

    public static boolean isElingoId(String id) {
        return id != null && id.startsWith(PREFIX) && id.length() > PREFIX.length();
    }

    public static String fileNameFromId(String id) {
        if (!isElingoId(id)) return null;
        return id.substring(PREFIX.length());
    }

    public static List<ElingoItem> getCatalog(Context ctx) {
        List<ElingoItem> existing = cachedCatalog;
        if (existing != null) return existing;
        if (ctx == null) return Collections.emptyList();
        synchronized (CATALOG_LOCK) {
            if (cachedCatalog != null) return cachedCatalog;
            List<ElingoItem> list = new ArrayList<>(330);
            Map<String, ElingoItem> map = new HashMap<>(400);
            try (InputStream is = ctx.getAssets().open(ASSET_DIR + "/" + INDEX_FILE)) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream(65536);
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) {
                    baos.write(buf, 0, n);
                }
                String json = new String(baos.toByteArray(), StandardCharsets.UTF_8);
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    if (obj == null) continue;
                    String file = obj.optString("file", "");
                    if (file.isEmpty()) continue;
                    String name = obj.optString("name", file);
                    String category = obj.optString("category", "Locket & tối giản");
                    JSONArray cellsArr = obj.optJSONArray("cells");
                    float[][] cells = parseCells(cellsArr);
                    ElingoItem item = new ElingoItem(file, name, category, cells);
                    list.add(item);
                    map.put(item.id, item);
                }
            } catch (Throwable ignored) {
            }
            cachedCatalog = Collections.unmodifiableList(list);
            cachedById = Collections.unmodifiableMap(map);
            return cachedCatalog;
        }
    }

    private static float[][] parseCells(JSONArray arr) {
        if (arr == null || arr.length() == 0) return new float[0][];
        float[][] out = new float[arr.length()][4];
        for (int i = 0; i < arr.length(); i++) {
            JSONArray c = arr.optJSONArray(i);
            if (c != null && c.length() >= 4) {
                out[i][0] = (float) c.optDouble(0, 0.0);
                out[i][1] = (float) c.optDouble(1, 0.0);
                out[i][2] = (float) c.optDouble(2, 0.5);
                out[i][3] = (float) c.optDouble(3, 0.5);
            }
        }
        return out;
    }

    public static ElingoItem findById(Context ctx, String id) {
        if (!isElingoId(id)) return null;
        if (cachedById == null) {
            getCatalog(ctx);
        }
        Map<String, ElingoItem> map = cachedById;
        return map != null ? map.get(id) : null;
    }

    public static String labelFor(Context ctx, String id) {
        ElingoItem item = findById(ctx, id);
        return item != null ? item.name : "Khung WebP";
    }

    /**
     * Filters the 323-frame catalog by optional category name and optional shot count
     * (shotFilter: 0 = all, 1 = single-shot overlay, 2/3/4 = multi-shot Photobooth).
     */
    public static List<ElingoItem> filter(Context ctx, String categoryOrNull, int shotFilter) {
        List<ElingoItem> all = getCatalog(ctx);
        List<ElingoItem> result = new ArrayList<>();
        for (ElingoItem item : all) {
            if (categoryOrNull != null && !categoryOrNull.isEmpty()
                    && !categoryOrNull.equals(item.category)) {
                continue;
            }
            if (shotFilter > 0 && item.shotCount() != shotFilter) {
                continue;
            }
            result.add(item);
        }
        return result;
    }

    private static File cacheFileFor(Context ctx, String fileName) {
        File dir = new File(ctx.getFilesDir(), CACHE_DIR_NAME);
        return new File(dir, fileName);
    }

    /**
     * Shared atomic downloader with per-file deduplication and jsDelivr -> raw.githubusercontent fallback.
     * Must only be called on a background thread.
     */
    static boolean downloadToCache(File destFile, String relativeRemotePath) {
        if (destFile == null || relativeRemotePath == null || relativeRemotePath.isEmpty()) {
            return false;
        }
        if (destFile.isFile() && destFile.length() > 64) {
            return true;
        }
        String lockKey = destFile.getAbsolutePath();
        Object newLock = new Object();
        Object existingLock = FILE_LOCKS.putIfAbsent(lockKey, newLock);
        Object lock = existingLock != null ? existingLock : newLock;
        synchronized (lock) {
            if (destFile.isFile() && destFile.length() > 64) {
                return true;
            }
            File parent = destFile.getParentFile();
            if (parent != null && !parent.exists()) {
                //noinspection ResultOfMethodCallIgnored
                parent.mkdirs();
            }
            String[] urls = {
                REMOTE_PRIMARY + relativeRemotePath,
                REMOTE_FALLBACK + relativeRemotePath
            };
            for (String urlStr : urls) {
                if (fetchUrlToFile(urlStr, destFile)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static boolean fetchUrlToFile(String urlStr, File destFile) {
        HttpURLConnection conn = null;
        File tmpFile = new File(destFile.getAbsolutePath() + ".tmp");
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(9000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("User-Agent", "AquaPatches/1.0");
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return false;
            }
            try (InputStream is = conn.getInputStream();
                 FileOutputStream fos = new FileOutputStream(tmpFile)) {
                byte[] buf = new byte[8192];
                int n;
                int total = 0;
                while ((n = is.read(buf)) > 0) {
                    fos.write(buf, 0, n);
                    total += n;
                }
                fos.flush();
                if (total <= 64) {
                    //noinspection ResultOfMethodCallIgnored
                    tmpFile.delete();
                    return false;
                }
            }
            if (tmpFile.renameTo(destFile)) {
                return true;
            }
            if (destFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                destFile.delete();
            }
            return tmpFile.renameTo(destFile);
        } catch (Throwable ignored) {
            if (tmpFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                tmpFile.delete();
            }
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /**
     * Loads full-resolution frame. On the UI thread this ONLY reads memory/disk cache
     * (zero network I/O on main thread); on background threads (capture/Photobooth) it
     * fetches on-demand from CDN and caches permanently on disk.
     */
    public static Bitmap loadFullBitmap(Context ctx, String id) {
        if (ctx == null || !isElingoId(id)) return null;
        synchronized (FULL_LOCK) {
            if (id.equals(cachedFullId) && cachedFullBitmap != null && !cachedFullBitmap.isRecycled()) {
                return cachedFullBitmap;
            }
        }
        boolean allowNetwork = Looper.myLooper() != Looper.getMainLooper();
        Bitmap bmp = decodeFrame(ctx, fileNameFromId(id), 1, allowNetwork);
        if (bmp != null) {
            synchronized (FULL_LOCK) {
                cachedFullId = id;
                cachedFullBitmap = bmp;
            }
        }
        return bmp;
    }

    /**
     * Downloads and caches a frame off the UI thread, then invokes onReady on the main thread.
     */
    public static void loadFullBitmapAsync(Context ctx, String id, Runnable onReady) {
        if (ctx == null || !isElingoId(id)) return;
        Context appCtx = ctx.getApplicationContext();
        IO_EXEC.execute(() -> {
            Bitmap bmp = loadFullBitmap(appCtx, id);
            if (bmp != null && onReady != null) {
                MAIN.post(onReady);
            }
        });
    }

    /**
     * Prefetches a frame in the background (e.g. while user is taking Photobooth shots).
     */
    public static void prefetchAsync(Context ctx, String id) {
        if (ctx == null || !isElingoId(id)) return;
        Context appCtx = ctx.getApplicationContext();
        String fileName = fileNameFromId(id);
        IO_EXEC.execute(() -> {
            File cacheFile = cacheFileFor(appCtx, fileName);
            downloadToCache(cacheFile, "elingo/" + fileName);
        });
    }

    public static void bindThumbnail(Context ctx, String id, ImageView target) {
        if (ctx == null || target == null || !isElingoId(id)) return;
        Bitmap cached = THUMB_CACHE.get(id);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }
        target.setTag(id);
        target.setImageDrawable(null);
        Context appCtx = ctx.getApplicationContext();
        String fileName = fileNameFromId(id);
        IO_EXEC.execute(() -> {
            Bitmap bmp = decodeFrame(appCtx, fileName, 4, true);
            if (bmp != null) {
                THUMB_CACHE.put(id, bmp);
                MAIN.post(() -> {
                    if (id.equals(target.getTag())) {
                        target.setImageBitmap(bmp);
                    }
                });
            }
        });
    }

    private static Bitmap decodeFrame(Context ctx, String fileName, int sampleSize, boolean allowNetwork) {
        if (ctx == null || fileName == null || fileName.isEmpty()) return null;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = Math.max(1, sampleSize);
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;

        // 1. Permanent local disk cache
        File cacheFile = cacheFileFor(ctx, fileName);
        if (cacheFile.isFile() && cacheFile.length() > 64) {
            try {
                Bitmap bmp = BitmapFactory.decodeFile(cacheFile.getAbsolutePath(), opts);
                if (bmp != null) return bmp;
            } catch (Throwable ignored) {
            }
        }

        // 2. Fallback to bundled APK assets if present
        try (InputStream is = ctx.getAssets().open(ASSET_DIR + "/" + fileName)) {
            Bitmap bmp = BitmapFactory.decodeStream(is, null, opts);
            if (bmp != null) return bmp;
        } catch (Throwable ignored) {
        }

        // 3. On-demand download from locket-frames branch & permanent cache (background threads only)
        if (allowNetwork && downloadToCache(cacheFile, "elingo/" + fileName)) {
            try {
                return BitmapFactory.decodeFile(cacheFile.getAbsolutePath(), opts);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    /**
     * Composes a multi-shot Photobooth image using an Elingo WebP frame's exact normalized
     * cell coordinates [x, y, w, h]. Every photo is aspect-ratio center-cropped (never stretched)
     * into its transparent cutout, then the crisp WebP frame is drawn on top.
     */
    public static Bitmap composePhotobooth(Context ctx, String id, List<Bitmap> shots) {
        if (ctx == null || shots == null || shots.isEmpty() || !isElingoId(id)) {
            return null;
        }
        ElingoItem item = findById(ctx, id);
        if (item == null || item.cells.length == 0) {
            return null;
        }
        Bitmap frameOverlay = loadFullBitmap(ctx, id);
        if (frameOverlay == null || frameOverlay.isRecycled()) {
            return null;
        }

        int outW = 1080;
        int outH = Math.max(1080, Math.round(1080f * frameOverlay.getHeight() / Math.max(1, frameOverlay.getWidth())));
        Bitmap out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawColor(0xFF101014);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        int cellCount = item.cells.length;
        for (int i = 0; i < cellCount; i++) {
            Bitmap src = shots.get(Math.min(i, shots.size() - 1));
            if (src == null || src.isRecycled() || src.getWidth() <= 0 || src.getHeight() <= 0) {
                continue;
            }
            float[] c = item.cells[i];
            float pad = 3f; // tiny bleed under frame edge to prevent 1px seams
            float left = Math.max(0f, c[0] * outW - pad);
            float top = Math.max(0f, c[1] * outH - pad);
            float right = Math.min(outW, (c[0] + c[2]) * outW + pad);
            float bottom = Math.min(outH, (c[1] + c[3]) * outH + pad);
            float dstW = right - left;
            float dstH = bottom - top;
            if (dstW <= 2f || dstH <= 2f) continue;

            float dstAspect = dstW / dstH;
            float srcAspect = (float) src.getWidth() / src.getHeight();
            int sx;
            int sy;
            int sw;
            int sh;
            if (srcAspect > dstAspect) {
                sh = src.getHeight();
                sw = Math.max(1, Math.round(sh * dstAspect));
                sx = (src.getWidth() - sw) / 2;
                sy = 0;
            } else {
                sw = src.getWidth();
                sh = Math.max(1, Math.round(sw / dstAspect));
                sx = 0;
                sy = (src.getHeight() - sh) / 2;
            }
            Rect srcRect = new Rect(sx, sy, sx + sw, sy + sh);
            RectF dstRect = new RectF(left, top, right, bottom);
            canvas.drawBitmap(src, srcRect, dstRect, paint);
        }

        canvas.drawBitmap(frameOverlay, null, new Rect(0, 0, outW, outH), paint);
        return out;
    }

    /**
     * Compact rounded square thumbnail tile for the 323-frame browser grid.
     */
    public static View createThumbTile(Context ctx, ElingoItem item, boolean selected) {
        FrameLayout tile = new FrameLayout(ctx);
        int radiusPx = dp(ctx, 12);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1F1F26);
        bg.setCornerRadius(radiusPx);
        bg.setStroke(dp(ctx, selected ? 2 : 1), selected ? 0xFFFFB000 : 0x33FFFFFF);
        tile.setBackground(bg);

        ImageView iv = new ImageView(ctx);
        iv.setScaleType(ImageView.ScaleType.FIT_XY);
        iv.setClipToOutline(true);
        iv.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
            }
        });
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        int inset = dp(ctx, 2);
        ivLp.setMargins(inset, inset, inset, inset);
        tile.addView(iv, ivLp);
        bindThumbnail(ctx, item.id, iv);

        // Shot count mini badge (1ô / 2ô / 3ô / 4ô)
        TextView badge = new TextView(ctx);
        int shots = item.shotCount();
        badge.setText(shots + "ô");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(shots > 1 ? 0xFF111113 : 0xFFF5F5F7);
        badge.setPadding(dp(ctx, 4), dp(ctx, 1), dp(ctx, 4), dp(ctx, 1));
        GradientDrawable bBg = new GradientDrawable();
        bBg.setColor(shots > 1 ? 0xDDFFB000 : 0xAA18181D);
        bBg.setCornerRadius(dp(ctx, 6));
        badge.setBackground(bBg);
        FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.gravity = Gravity.TOP | Gravity.END;
        bLp.topMargin = dp(ctx, 4);
        bLp.rightMargin = dp(ctx, 4);
        tile.addView(badge, bLp);

        return tile;
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
