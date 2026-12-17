/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.appearance;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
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
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Custom chat conversation wallpaper supporting solid colors, pre-rendered tiled vector doodle
 * patterns (60-120Hz smooth), and sanitized on-device gallery photos (EXIF-rotated, downscaled
 * to <= 1440px, metadata-stripped JPEG) with configurable dim scrim.
 */
public final class ChatWallpaper extends Fragment {
    private static final String TAG = "ChatWallpaper";
    private static final String FILE_NAME = "zaxor_chat_wallpaper.bin";
    private static final int PICK_WALLPAPER = 1094;
    private static final long MAX_PHOTO_BYTES = 15L * 1024L * 1024L;
    private static final int MAX_DECODE_EDGE = 1440;
    private static final int MAX_RAW_DIMENSION = 16384;
    private static final long MAX_RAW_PIXELS = 64_000_000L;
    private static final int MAX_ASPECT_RATIO = 16;

    public static final int MODE_DEFAULT = 0;
    public static final int MODE_SOLID = 1;
    public static final int MODE_DOODLE = 2;
    public static final int MODE_PHOTO = 3;

    /** 12 curated calm chat wallpaper tones (6 dark + 6 light). */
    public static final int[] PRESET_COLORS = {
        0xFF000000, // AMOLED Black
        0xFF0E1621, // Telegram Midnight
        0xFF131B26, // Deep Slate
        0xFF0F241D, // Dark Forest
        0xFF1F1629, // Royal Plum
        0xFF231815, // Espresso Mocha
        0xFFE8EEF5, // Soft Mist
        0xFFF4EFE6, // Warm Sand
        0xFFE4F4EC, // Mint Breeze
        0xFFE4F0FB, // Sky Pastel
        0xFFF9E8EE, // Blush Rose
        0xFFEEE8FA  // Lavender Fog
    };

    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, Drawable> ATTACHED_LISTS = new WeakHashMap<>();
    private static SoftReference<Bitmap> cachedPhoto;
    private static long cachedPhotoStamp = -1L;

    private Runnable onChanged;

    public static int normalizeMode(int mode) {
        if (mode == MODE_SOLID || mode == MODE_DOODLE || mode == MODE_PHOTO) return mode;
        return MODE_DEFAULT;
    }

    public static int normalizeDim(int dimPercent) {
        if (dimPercent == 25 || dimPercent == 45 || dimPercent == 65) return dimPercent;
        return 0;
    }

    public static int normalizeColor(int color) {
        return color == 0 ? 0 : (color | 0xFF000000);
    }

    public static int currentMode(Context context) {
        if (context == null) return MODE_DEFAULT;
        int mode = normalizeMode(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_WALLPAPER_MODE, MODE_DEFAULT));
        if (mode == MODE_PHOTO && !hasSavedPhoto(context)) return MODE_DEFAULT;
        return mode;
    }

    public static int currentColor(Context context) {
        if (context == null) return 0;
        return normalizeColor(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_WALLPAPER_COLOR, 0));
    }

    public static int currentDim(Context context) {
        if (context == null) return 0;
        return normalizeDim(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_WALLPAPER_DIM, 0));
    }

    public static int effectiveBaseColor(Context context, boolean darkMode) {
        int saved = currentColor(context);
        if (saved != 0) return saved;
        return darkMode ? 0xFF0E1621 : 0xFFE8EEF5;
    }

    public static String formatHex(int color) {
        if (color == 0) return "";
        return String.format(Locale.US, "#%06X", color & 0x00FFFFFF);
    }

    public static int parseHex(String raw) {
        if (raw == null) return 0;
        String clean = raw.trim();
        if (clean.startsWith("#")) clean = clean.substring(1);
        if (clean.length() != 6) return 0;
        try {
            int rgb = Integer.parseInt(clean, 16);
            return 0xFF000000 | (rgb & 0x00FFFFFF);
        } catch (NumberFormatException invalid) {
            return 0;
        }
    }

    /** Rejects decompression bombs, zero/negative sizes, and pathological aspect ratios before decode. */
    public static boolean isSafeImageDimensions(int width, int height) {
        if (width <= 0 || height <= 0) return false;
        if (width > MAX_RAW_DIMENSION || height > MAX_RAW_DIMENSION) return false;
        long pixels = (long) width * (long) height;
        if (pixels > MAX_RAW_PIXELS) return false;
        int larger = Math.max(width, height);
        int smaller = Math.min(width, height);
        return (larger / smaller) <= MAX_ASPECT_RATIO;
    }

    /** Power-of-two sample size helper guaranteeing decoded edges <= {@code maxEdge} without int overflow. */
    public static int computeInSampleSize(int width, int height, int maxEdge) {
        if (width <= 0 || height <= 0 || maxEdge <= 0) return 1;
        int edge = Math.max(width, height);
        int sample = 1;
        while (edge > maxEdge && sample < 1024) {
            edge >>>= 1;
            sample <<= 1;
        }
        return sample;
    }

    public static boolean hasSavedPhoto(Context context) {
        if (context == null) return false;
        synchronized (LOCK) {
            File f = photoFile(context);
            return f.isFile() && f.length() > 0;
        }
    }

    public static void clearPhoto(Context context) {
        if (context == null) return;
        synchronized (LOCK) {
            cachedPhoto = null;
            cachedPhotoStamp = -1L;
            File f = photoFile(context);
            if (f.exists()) f.delete();
        }
        int rawMode = normalizeMode(ZaxorPrefs.integer(context, ZaxorPrefs.CHAT_WALLPAPER_MODE, MODE_DEFAULT));
        if (rawMode == MODE_PHOTO) {
            ZaxorPrefs.of(context).edit().putInt(ZaxorPrefs.CHAT_WALLPAPER_MODE, MODE_DEFAULT).apply();
        }
        refreshAll();
    }

    /** Hooked in {@code ChatView.onViewCreated(View, Bundle)}. */
    public static void apply(View root) {
        try {
            if (root == null) return;
            Context context = root.getContext();
            if (context == null) return;
            int listId = context.getResources().getIdentifier("chatlinelist", "id", context.getPackageName());
            View target = listId == 0 ? null : root.findViewById(listId);
            if (target == null) return;

            boolean newlyTracked;
            synchronized (LOCK) {
                newlyTracked = !ATTACHED_LISTS.containsKey(target);
                if (newlyTracked) {
                    ATTACHED_LISTS.put(target, target.getBackground());
                }
            }
            if (newlyTracked) {
                // Keep view entry in WeakHashMap across detach/re-attach so the original background
                // is preserved and duplicate listeners are never registered.
                target.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) { applyToListView(v); }
                    @Override public void onViewDetachedFromWindow(View v) { }
                });
            }
            applyToListView(target);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_CHAT_WALLPAPER, TAG, "apply failed", failure);
        }
    }

    /** Re-applies the active wallpaper immediately across all open chat screens. */
    public static void refreshAll() {
        List<View> snapshot = new ArrayList<>();
        synchronized (LOCK) {
            Iterator<Map.Entry<View, Drawable>> it = ATTACHED_LISTS.entrySet().iterator();
            while (it.hasNext()) {
                View v = it.next().getKey();
                if (v == null) {
                    it.remove();
                } else {
                    snapshot.add(v);
                }
            }
        }
        if (snapshot.isEmpty()) return;
        new Handler(Looper.getMainLooper()).post(() -> {
            for (View v : snapshot) {
                applyToListView(v);
            }
        });
    }

    /** Builds the live drawable for either ChatView or the Studio preview card (null = default). */
    public static Drawable buildDrawable(Context context, boolean darkMode) {
        if (context == null) return null;
        int mode = currentMode(context);
        if (mode == MODE_DEFAULT) return null;
        int dim = currentDim(context);
        if (mode == MODE_SOLID) {
            int base = effectiveBaseColor(context, darkMode);
            return dim > 0 ? new DimmedColorDrawable(base, dim) : new ColorDrawable(base);
        }
        if (mode == MODE_DOODLE) {
            int base = effectiveBaseColor(context, darkMode);
            float density = context.getResources().getDisplayMetrics().density;
            return new DoodleDrawable(base, dim, density);
        }
        if (mode == MODE_PHOTO) {
            Bitmap bmp = loadPhotoBitmap(context);
            if (bmp != null) {
                return new PhotoWallpaperDrawable(bmp, dim);
            }
            return new ColorDrawable(effectiveBaseColor(context, darkMode));
        }
        return null;
    }

    private static void applyToListView(View listView) {
        if (listView == null) return;
        Context context = listView.getContext();
        if (context == null) return;
        boolean darkMode = ZaloUi.isDarkMode(context, listView);
        Drawable custom = buildDrawable(context, darkMode);
        if (custom != null) {
            listView.setBackground(custom);
        } else {
            Drawable orig;
            synchronized (LOCK) {
                orig = ATTACHED_LISTS.get(listView);
            }
            listView.setBackground(orig);
        }
    }

    private static File photoFile(Context context) {
        return new File(context.getFilesDir(), FILE_NAME);
    }

    private static Bitmap loadPhotoBitmap(Context context) {
        synchronized (LOCK) {
            File file = photoFile(context);
            if (!file.isFile() || file.length() <= 0) return null;
            long stamp = file.lastModified() ^ file.length();
            Bitmap existing = cachedPhoto == null ? null : cachedPhoto.get();
            if (existing != null && !existing.isRecycled() && stamp == cachedPhotoStamp) {
                return existing;
            }
            try {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
                if (!isSafeImageDimensions(bounds.outWidth, bounds.outHeight)) return null;
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DECODE_EDGE);
                opts.inPreferredConfig = Bitmap.Config.RGB_565;
                Bitmap decoded = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
                if (decoded != null) {
                    cachedPhoto = new SoftReference<>(decoded);
                    cachedPhotoStamp = stamp;
                }
                return decoded;
            } catch (OutOfMemoryError | RuntimeException failure) {
                ZaxorLog.swallowedOnce(Patch.CUSTOM_CHAT_WALLPAPER, TAG, "decode wallpaper photo failed", failure);
                return null;
            }
        }
    }

    public static boolean pickPhoto(Context context, Runnable onChanged) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;
        FragmentManager fm = activity.getFragmentManager();
        if (fm == null || fm.findFragmentByTag(TAG) != null) return false;
        ChatWallpaper fragment = new ChatWallpaper();
        fragment.onChanged = onChanged;
        fm.beginTransaction().add(fragment, TAG).commitAllowingStateLoss();
        return true;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(intent, PICK_WALLPAPER);
        } catch (ActivityNotFoundException failure) {
            ZaxorLog.w(Patch.CUSTOM_CHAT_WALLPAPER, TAG, "no document picker for wallpaper");
            Activity act = getActivity();
            if (act != null) {
                boolean vn = ZaloEnv.isVietnamese(Patch.CUSTOM_CHAT_WALLPAPER, act);
                Toast.makeText(act, vn ? "Không thể mở thư viện ảnh." : "Cannot open image picker.",
                    Toast.LENGTH_SHORT).show();
            }
            detachSelf();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_WALLPAPER) return;
        Activity act = getActivity();
        Runnable callback = onChanged;
        detachSelf();
        if (act == null || resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Context appContext = act.getApplicationContext();
        Uri uri = data.getData();
        Handler main = new Handler(Looper.getMainLooper());
        Thread worker = new Thread(() -> {
            try {
                importAndSanitizePhoto(appContext, uri);
                main.post(() -> {
                    ZaxorPrefs.of(appContext).edit().putInt(ZaxorPrefs.CHAT_WALLPAPER_MODE, MODE_PHOTO).apply();
                    refreshAll();
                    if (callback != null) callback.run();
                });
            } catch (Throwable failure) {
                ZaxorLog.w(Patch.CUSTOM_CHAT_WALLPAPER, TAG,
                    "wallpaper photo import failed (" + failure.getClass().getSimpleName() + ")");
                main.post(() -> {
                    boolean vn = ZaloEnv.isVietnamese(Patch.CUSTOM_CHAT_WALLPAPER, appContext);
                    Toast.makeText(appContext,
                        vn ? "Không thể tải ảnh nền này (hỗ trợ JPG/PNG/WebP tối đa 15 MB)."
                            : "Could not load this wallpaper image (JPG/PNG/WebP up to 15 MB).",
                        Toast.LENGTH_SHORT).show();
                });
            }
        }, "zaxor-wallpaper-import");
        worker.setDaemon(true);
        worker.start();
    }

    private void detachSelf() {
        try {
            if (getFragmentManager() != null) {
                getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
        } catch (RuntimeException ignored) { }
    }

    /**
     * Validates URI scheme/authority/MIME, reads up to 15 MB off the UI thread, checks dimensions
     * against decompression bombs, applies EXIF rotation, downscales to <= 1440px, and re-encodes
     * as a clean metadata-free JPEG before atomically swapping into {@code filesDir}.
     */
    private static void importAndSanitizePhoto(Context context, Uri uri) throws Exception {
        if (uri == null || !"content".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("Unsupported wallpaper URI scheme");
        }
        String authority = uri.getAuthority();
        String selfPkg = context.getPackageName();
        if (authority != null && selfPkg != null && authority.startsWith(selfPkg)) {
            throw new IllegalArgumentException("Self-owned authority rejected");
        }
        String mime = context.getContentResolver().getType(uri);
        if (mime != null && (!mime.toLowerCase(Locale.ROOT).startsWith("image/")
                || mime.toLowerCase(Locale.ROOT).contains("svg"))) {
            throw new IllegalArgumentException("Unsupported image MIME type");
        }

        File rawTmp = File.createTempFile("zaxor-wall-raw-", ".tmp", context.getFilesDir());
        File encodedTmp = File.createTempFile("zaxor-wall-enc-", ".tmp", context.getFilesDir());
        boolean committed = false;
        Bitmap decoded = null;
        Bitmap transformed = null;
        try {
            try (InputStream in = context.getContentResolver().openInputStream(uri);
                 FileOutputStream out = new FileOutputStream(rawTmp)) {
                if (in == null) throw new IllegalArgumentException("Empty image stream");
                byte[] buf = new byte[8192];
                long total = 0L;
                int n;
                while ((n = in.read(buf)) != -1) {
                    total += n;
                    if (total > MAX_PHOTO_BYTES) {
                        throw new IllegalArgumentException("Wallpaper photo exceeds 15 MB limit");
                    }
                    out.write(buf, 0, n);
                }
            }

            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(rawTmp.getAbsolutePath(), bounds);
            if (!isSafeImageDimensions(bounds.outWidth, bounds.outHeight)) {
                throw new IllegalArgumentException("Image dimensions outside safe bounds");
            }

            int rotationDegrees = readExifRotation(rawTmp);
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DECODE_EDGE);
            opts.inPreferredConfig = Bitmap.Config.RGB_565;
            decoded = BitmapFactory.decodeFile(rawTmp.getAbsolutePath(), opts);
            if (decoded == null || decoded.getWidth() <= 0 || decoded.getHeight() <= 0) {
                throw new IllegalArgumentException("File could not be decoded as bitmap");
            }

            transformed = normalizeOrientationAndScale(decoded, rotationDegrees, MAX_DECODE_EDGE);
            try (FileOutputStream out = new FileOutputStream(encodedTmp)) {
                if (!transformed.compress(Bitmap.CompressFormat.JPEG, 88, out)) {
                    throw new IllegalStateException("Could not encode sanitized wallpaper");
                }
            }

            synchronized (LOCK) {
                File dest = photoFile(context);
                if (!encodedTmp.renameTo(dest)) {
                    throw new IllegalStateException("Could not atomically store wallpaper file");
                }
                committed = true;
                cachedPhoto = new SoftReference<>(transformed);
                cachedPhotoStamp = dest.lastModified() ^ dest.length();
            }
        } finally {
            rawTmp.delete();
            if (!committed) {
                encodedTmp.delete();
                if (transformed != null && transformed != decoded && !transformed.isRecycled()) {
                    transformed.recycle();
                }
            }
            if (decoded != null && decoded != transformed && !decoded.isRecycled()) {
                decoded.recycle();
            }
        }
    }

    private static int readExifRotation(File file) {
        try {
            ExifInterface exif = new ExifInterface(file.getAbsolutePath());
            int orient = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            if (orient == ExifInterface.ORIENTATION_ROTATE_90) return 90;
            if (orient == ExifInterface.ORIENTATION_ROTATE_180) return 180;
            if (orient == ExifInterface.ORIENTATION_ROTATE_270) return 270;
        } catch (Throwable ignored) { }
        return 0;
    }

    private static Bitmap normalizeOrientationAndScale(Bitmap src, int rotationDegrees, int maxEdge) {
        int w = src.getWidth();
        int h = src.getHeight();
        int longest = Math.max(w, h);
        float scale = longest > maxEdge ? ((float) maxEdge / (float) longest) : 1f;
        if (rotationDegrees == 0 && scale >= 0.999f) {
            return src;
        }
        Matrix m = new Matrix();
        if (scale < 0.999f) m.postScale(scale, scale);
        if (rotationDegrees != 0) m.postRotate(rotationDegrees);
        Bitmap out = Bitmap.createBitmap(src, 0, 0, w, h, m, true);
        return out == null ? src : out;
    }

    private static final class DimmedColorDrawable extends Drawable {
        private final Paint paint = new Paint();

        DimmedColorDrawable(int baseColor, int dimPercent) {
            int alpha = Math.round(dimPercent * 2.55f);
            float factor = 1f - (alpha / 255f);
            int r = Math.round(Color.red(baseColor) * factor);
            int g = Math.round(Color.green(baseColor) * factor);
            int b = Math.round(Color.blue(baseColor) * factor);
            paint.setColor(Color.rgb(r, g, b));
        }

        @Override public void draw(Canvas canvas) { canvas.drawRect(getBounds(), paint); }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    /**
     * Pre-rendered density-scaled tiled chat doodle shader: draws in 1 GPU/Canvas pass per frame
     * for smooth 120Hz scrolling with zero per-frame loop allocations and strict bounds clipping.
     */
    private static final class DoodleDrawable extends Drawable {
        private final Paint shaderPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint dimPaint = new Paint();
        private final int dimPercent;

        DoodleDrawable(int baseColor, int dimPercent, float density) {
            this.dimPercent = dimPercent;
            float d = Math.max(1f, density);
            int cell = Math.max(48, Math.round(48f * d));
            int tileSize = cell * 4;
            Bitmap tile = Bitmap.createBitmap(tileSize, tileSize, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(tile);
            c.drawColor(baseColor);
            Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            int luma = (Color.red(baseColor) * 299 + Color.green(baseColor) * 587 + Color.blue(baseColor) * 114) / 1000;
            linePaint.setColor(luma < 128 ? 0x1AFFFFFF : 0x16000000);
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeWidth(Math.max(1.5f, 1.1f * d));
            linePaint.setStrokeCap(Paint.Cap.ROUND);
            RectF oval = new RectF();
            for (int r = 0; r < 4; r++) {
                float offsetX = (r % 2 == 0) ? 0f : cell * 0.5f;
                for (int col = 0; col < 4; col++) {
                    float cx = (col * cell + offsetX + cell * 0.35f) % tileSize;
                    float cy = r * cell + cell * 0.45f;
                    int glyph = (r * 3 + col) % 4;
                    if (glyph == 0) {
                        oval.set(cx - 7f * d, cy - 5f * d, cx + 7f * d, cy + 4f * d);
                        c.drawRoundRect(oval, 3f * d, 3f * d, linePaint);
                        c.drawLine(cx - 3f * d, cy + 4f * d, cx - 5.5f * d, cy + 7f * d, linePaint);
                    } else if (glyph == 1) {
                        c.drawLine(cx - 4.5f * d, cy, cx + 4.5f * d, cy, linePaint);
                        c.drawLine(cx, cy - 4.5f * d, cx, cy + 4.5f * d, linePaint);
                    } else if (glyph == 2) {
                        c.drawCircle(cx, cy, 4.2f * d, linePaint);
                        c.drawCircle(cx + 8f * d, cy - 5f * d, 1.2f * d, linePaint);
                    } else {
                        oval.set(cx - 6f * d, cy - 3f * d, cx + 6f * d, cy + 5f * d);
                        c.drawArc(oval, 190, 160, false, linePaint);
                    }
                }
            }
            shaderPaint.setShader(new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT));
            dimPaint.setColor(Color.argb(Math.round(dimPercent * 2.55f), 0, 0, 0));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            canvas.save();
            canvas.clipRect(b);
            canvas.drawRect(b, shaderPaint);
            if (dimPercent > 0) {
                canvas.drawRect(b, dimPaint);
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { shaderPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { shaderPaint.setColorFilter(cf); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    /** Center-cropped bitmap wallpaper with optional dark dim scrim for bubble readability. */
    private static final class PhotoWallpaperDrawable extends Drawable {
        private final Bitmap bitmap;
        private final Paint bmpPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        private final Paint dimPaint = new Paint();
        private final Rect srcRect = new Rect();
        private final int dimPercent;

        PhotoWallpaperDrawable(Bitmap bitmap, int dimPercent) {
            this.bitmap = bitmap;
            this.dimPercent = dimPercent;
            dimPaint.setColor(Color.argb(Math.round(dimPercent * 2.55f), 0, 0, 0));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect dst = getBounds();
            if (dst.isEmpty() || bitmap == null || bitmap.isRecycled()) return;
            int bw = bitmap.getWidth();
            int bh = bitmap.getHeight();
            int dw = dst.width();
            int dh = dst.height();
            if (bw <= 0 || bh <= 0 || dw <= 0 || dh <= 0) return;
            float scale = Math.max((float) dw / bw, (float) dh / bh);
            int cropW = Math.max(1, Math.min(bw, Math.round(dw / scale)));
            int cropH = Math.max(1, Math.min(bh, Math.round(dh / scale)));
            int left = (bw - cropW) / 2;
            int top = (bh - cropH) / 2;
            srcRect.set(left, top, left + cropW, top + cropH);
            canvas.save();
            canvas.clipRect(dst);
            canvas.drawBitmap(bitmap, srcRect, dst, bmpPaint);
            if (dimPercent > 0) {
                canvas.drawRect(dst, dimPaint);
            }
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { bmpPaint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { bmpPaint.setColorFilter(cf); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.OPAQUE; }
    }
}
