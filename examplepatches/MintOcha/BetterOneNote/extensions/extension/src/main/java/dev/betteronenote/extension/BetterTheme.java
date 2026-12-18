package dev.betteronenote.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Centralized theme, accent color, and custom top-bar banner engine for BetterOneNote.
 * Single source of truth for Dark/Light detection, custom accent/tint color,
 * Liquid Glass mode, top-bar style, and custom banner image rendering + color extraction.
 */
public final class BetterTheme {
    public static final int DEFAULT_ACCENT = 0xFF7719AA; // OneNote Purple

    public static final int[] PRESET_COLORS = {
        0xFF7719AA, // OneNote Purple
        0xFF4F46E5, // Indigo
        0xFF007AFF, // Cobalt Blue
        0xFF0D9488, // Teal
        0xFF16A34A, // Emerald
        0xFF4D7C0F, // Sage
        0xFFD97706, // Amber
        0xFFEA580C, // Tangerine
        0xFFE11D48, // Rose
        0xFFC026D3, // Magenta
        0xFF475569, // Slate
        0xFF1C1C22  // Graphite
    };

    public static final String[] PRESET_NAMES = {
        "OneNote Purple",
        "Indigo",
        "Cobalt Blue",
        "Teal",
        "Emerald",
        "Sage",
        "Amber",
        "Tangerine",
        "Rose",
        "Magenta",
        "Slate",
        "Graphite"
    };

    public static final int DARK_HEADER = 0xFF141417;
    public static final int DARK_SIDEBAR = 0xFF141417;
    public static final int LIGHT_HEADER = 0xFFF2F2F7;
    public static final int LIGHT_SIDEBAR = 0xFFF2F2F7;

    public static final int HEADER_ADAPTIVE = 0;   // Default: Light grey (#F2F2F7) / Dark (#141417)
    public static final int HEADER_SOLID = 1;      // Custom solid color + auto-contrast icons
    public static final int HEADER_IMAGE = 2;      // Custom banner image + auto-contrast icons

    public static final String[] HEADER_STYLE_LABELS = {
        "Default",
        "Solid Color",
        "Custom Image"
    };

    private static final String BANNER_FILENAME = "better_banner.jpg";
    private static final String BANNER_SOURCE_FILENAME = "better_banner_source.jpg";

    private static volatile float lastHeaderAspect = 0f;
    private static volatile int themeVersion = 1;
    private static volatile Method cachedOnmDarkModeMethod;
    private static volatile boolean onmDarkModeLookupDone = false;

    private static volatile Bitmap cachedBanner;
    private static volatile Bitmap cachedBannerSource;
    private static volatile boolean bannerLoadAttempted = false;
    private static volatile int cachedBannerTopColor = DARK_HEADER;
    private static volatile boolean cachedBannerIsLight = false;
    private static volatile int cachedBannerVibrant = DEFAULT_ACCENT;

    private BetterTheme() {}

    public static int version() {
        return themeVersion;
    }

    /** Records the live header bounds so the crop dialog matches the real top bar aspect ratio. */
    public static void recordHeaderBounds(int w, int h) {
        if (w > 0 && h > 0 && w >= h * 2) {
            lastHeaderAspect = (float) w / (float) h;
        }
    }

    public static float headerAspect(Context ctx) {
        float a = lastHeaderAspect;
        if (a >= 2f && a <= 30f) return a;
        if (ctx != null) {
            float density = ctx.getResources().getDisplayMetrics().density;
            float wDp = ctx.getResources().getDisplayMetrics().widthPixels / Math.max(1f, density);
            a = wDp / 64f;
        }
        return Math.max(4f, Math.min(24f, a > 0f ? a : 12f));
    }

    public static void bumpVersion() {
        themeVersion++;
    }

    /**
     * Reads OneNote's own in-app Dark Mode setting first, falling back to Android UI mode.
     */
    public static boolean isDark(Context ctx) {
        try {
            if (!onmDarkModeLookupDone) {
                onmDarkModeLookupDone = true;
                ClassLoader cl = ctx != null ? ctx.getClassLoader() : BetterTheme.class.getClassLoader();
                Class<?> cls = Class.forName("com.microsoft.office.onenote.ui.utils.ONMCommonUtils", false, cl);
                cachedOnmDarkModeMethod = cls.getMethod("isDarkModeEnabled");
            }
            if (cachedOnmDarkModeMethod != null) {
                Object res = cachedOnmDarkModeMethod.invoke(null);
                if (res instanceof Boolean) {
                    return (Boolean) res;
                }
            }
        } catch (Throwable ignored) {}
        if (ctx == null) return false;
        return (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    public static int baseAccent() {
        int saved = BetterSettings.accentColor();
        return saved != 0 ? (saved | 0xFF000000) : DEFAULT_ACCENT;
    }

    public static void setBaseAccent(int argb) {
        BetterSettings.setAccentColor(argb | 0xFF000000);
        bumpVersion();
    }

    public static String describeAccent(int argb) {
        int opaque = argb | 0xFF000000;
        String hex = String.format(Locale.US, "#%06X", opaque & 0x00FFFFFF);
        for (int i = 0; i < PRESET_COLORS.length; i++) {
            if (PRESET_COLORS[i] == opaque) {
                return PRESET_NAMES[i] + " (" + hex + ")";
            }
        }
        return "Custom (" + hex + ")";
    }

    public static int accent(boolean dark) {
        int base = baseAccent();
        if (!dark) return base;
        float[] hsv = new float[3];
        Color.colorToHSV(base, hsv);
        if (hsv[2] < 0.78f) hsv[2] = 0.78f;
        if (hsv[1] > 0.72f) hsv[1] = 0.72f;
        return Color.HSVToColor(0xFF, hsv);
    }

    public static int accentBright(boolean dark) {
        int base = baseAccent();
        if (!dark) return base;
        float[] hsv = new float[3];
        Color.colorToHSV(base, hsv);
        hsv[2] = Math.max(hsv[2], 0.90f);
        hsv[1] = Math.min(hsv[1], 0.56f);
        return Color.HSVToColor(0xFF, hsv);
    }

    public static int withAlpha(int argb, int alpha) {
        return ((alpha & 0xFF) << 24) | (argb & 0x00FFFFFF);
    }

    public static int accentPillFill(boolean dark) {
        return withAlpha(accent(dark), dark ? 0xF0 : 0xF2);
    }

    public static int accentSoftFill(boolean dark) {
        return withAlpha(accent(dark), dark ? 0x3D : 0x22);
    }

    public static int accentSelectionFill(boolean dark) {
        return withAlpha(accentBright(dark), dark ? 0x26 : 0x1A);
    }

    public static int onAccent(boolean dark) {
        return isColorLight(accent(dark)) ? 0xFF141418 : Color.WHITE;
    }

    public static boolean isLiquidGlass() {
        return BetterSettings.liquidGlass();
    }

    public static void setLiquidGlass(boolean enabled) {
        BetterSettings.setLiquidGlass(enabled);
        bumpVersion();
    }

    public static int headerStyle() {
        int s = BetterSettings.headerStyle();
        return (s >= 0 && s < HEADER_STYLE_LABELS.length) ? s : HEADER_ADAPTIVE;
    }

    public static void setHeaderStyle(int style) {
        int clamped = (style >= 0 && style < HEADER_STYLE_LABELS.length) ? style : HEADER_ADAPTIVE;
        BetterSettings.setHeaderStyle(clamped);
        bumpVersion();
    }

    public static int headerSolidColor() {
        int saved = BetterSettings.headerColor();
        return saved != 0 ? (saved | 0xFF000000) : DEFAULT_ACCENT;
    }

    public static void setHeaderSolidColor(int argb) {
        BetterSettings.setHeaderColor(argb | 0xFF000000);
        bumpVersion();
    }

    public static String headerStyleLabel() {
        int s = headerStyle();
        if (s == HEADER_SOLID) {
            return "Solid · " + describeAccent(headerSolidColor());
        }
        if (s == HEADER_IMAGE) {
            return "Custom Image";
        }
        return "Default";
    }

    // --- Custom Top Bar Banner ---

    private static File bannerFile(Context ctx) {
        Context app = ctx != null ? ctx.getApplicationContext() : BetterSettings.appContext();
        if (app == null) app = ctx;
        return app != null ? new File(app.getFilesDir(), BANNER_FILENAME) : null;
    }

    private static File bannerSourceFile(Context ctx) {
        Context app = ctx != null ? ctx.getApplicationContext() : BetterSettings.appContext();
        if (app == null) app = ctx;
        return app != null ? new File(app.getFilesDir(), BANNER_SOURCE_FILENAME) : null;
    }

    public static Bitmap getCachedBannerSource() {
        Bitmap b = cachedBannerSource;
        return (b != null && !b.isRecycled()) ? b : null;
    }

    /** Full-resolution source image behind the active banner, used for non-destructive re-cropping. */
    public static Bitmap getBannerSourceBitmap(Context ctx) {
        Bitmap cached = getCachedBannerSource();
        if (cached != null) return cached;
        File f = bannerSourceFile(ctx);
        if (f != null && f.isFile()) {
            try {
                Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                if (bmp != null) {
                    cachedBannerSource = bmp;
                    return bmp;
                }
            } catch (Throwable ignored) {}
        }
        return getBannerBitmap(ctx);
    }

    public static Bitmap getBannerBitmap(Context ctx) {
        if (!BetterSettings.bannerEnabled()) return null;
        if (cachedBanner != null && !cachedBanner.isRecycled()) return cachedBanner;
        if (bannerLoadAttempted) return null;
        bannerLoadAttempted = true;
        File f = bannerFile(ctx);
        if (f == null || !f.isFile()) return null;
        try {
            Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
            if (bmp != null) {
                cachedBanner = bmp;
                analyzeBanner(bmp);
            }
            return bmp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean hasActiveBanner(Context ctx) {
        return headerStyle() == HEADER_IMAGE && getBannerBitmap(ctx) != null;
    }

    public static int bannerVibrantAccent() {
        return cachedBannerVibrant;
    }

    public static boolean saveBannerFromUri(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return false;
        try {
            // Pass 1: read image bounds without allocating full bitmap
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return false;
                BitmapFactory.decodeStream(is, null, opts);
            }
            if (opts.outWidth <= 0 || opts.outHeight <= 0) return false;

            int maxDim = 2048;
            int sample = 1;
            while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
                sample *= 2;
            }

            // Pass 2: decode downsampled bitmap
            BitmapFactory.Options decOpts = new BitmapFactory.Options();
            decOpts.inSampleSize = sample;
            decOpts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap decoded;
            try (InputStream is = ctx.getContentResolver().openInputStream(uri)) {
                if (is == null) return false;
                decoded = BitmapFactory.decodeStream(is, null, decOpts);
            }
            if (decoded == null) return false;

            File src = bannerSourceFile(ctx);
            if (src == null) return false;
            try (FileOutputStream fos = new FileOutputStream(src)) {
                decoded.compress(Bitmap.CompressFormat.JPEG, 92, fos);
            }
            File out = bannerFile(ctx);
            if (out == null) return false;
            try (FileOutputStream fos = new FileOutputStream(out)) {
                decoded.compress(Bitmap.CompressFormat.JPEG, 92, fos);
            }

            cachedBanner = decoded;
            cachedBannerSource = decoded;
            bannerLoadAttempted = true;
            BetterSettings.setBannerEnabled(true);
            BetterSettings.setHeaderStyle(HEADER_IMAGE);
            analyzeBanner(decoded);
            bumpVersion();
            return true;
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "saveBannerFromUri failed", t);
            return false;
        }
    }

    public static boolean saveBannerBitmap(Context ctx, Bitmap bmp) {
        if (ctx == null || bmp == null) return false;
        try {
            File out = bannerFile(ctx);
            if (out == null) return false;
            try (FileOutputStream fos = new FileOutputStream(out)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, 92, fos);
            }
            cachedBanner = bmp;
            bannerLoadAttempted = true;
            BetterSettings.setBannerEnabled(true);
            BetterSettings.setHeaderStyle(HEADER_IMAGE);
            analyzeBanner(bmp);
            bumpVersion();
            return true;
        } catch (Throwable t) {
            android.util.Log.w("BetterOneNote", "saveBannerBitmap failed", t);
            return false;
        }
    }

    public static void clearBanner(Context ctx) {
        File f = bannerFile(ctx);
        if (f != null && f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
        File src = bannerSourceFile(ctx);
        if (src != null && src.exists()) {
            //noinspection ResultOfMethodCallIgnored
            src.delete();
        }
        cachedBanner = null;
        cachedBannerSource = null;
        bannerLoadAttempted = true;
        BetterSettings.setBannerEnabled(false);
        if (headerStyle() == HEADER_IMAGE) {
            BetterSettings.setHeaderStyle(HEADER_ADAPTIVE);
        }
        bumpVersion();
    }

    public static void updateBannerTuning(int posY, int scrim) {
        BetterSettings.setBannerPosY(posY);
        BetterSettings.setBannerScrim(scrim);
        Bitmap bmp = cachedBanner;
        if (bmp != null && !bmp.isRecycled()) {
            analyzeBanner(bmp);
        }
        bumpVersion();
    }

    public static BannerDrawable createBannerDrawable(Context ctx) {
        Bitmap bmp = getBannerBitmap(ctx);
        if (bmp == null) return null;
        return new BannerDrawable(bmp, BetterSettings.bannerPosY(), BetterSettings.bannerScrim(), version());
    }

    private static void analyzeBanner(Bitmap bmp) {
        try {
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            if (w <= 0 || h <= 0) return;

            // Sample top-row edge color and visible banner luminance (accounting for focal point & scrim)
            int posY = BetterSettings.bannerPosY();
            float scrimF = BetterSettings.bannerScrim() / 100f;
            int stripH = Math.max(1, Math.min(h, Math.round(w / 10f)));
            int topY = Math.max(0, Math.min(h - stripH, Math.round((h - stripH) * (posY / 100f))));
            int topSampleY = Math.min(h - 1, topY + Math.max(0, stripH / 10));

            int cols = 24;
            long tr = 0, tg = 0, tb = 0;
            double lumaSum = 0;
            int count = 0;
            float bestScore = -1f;
            int bestVibrant = DEFAULT_ACCENT;
            float[] hsv = new float[3];

            for (int c = 0; c < cols; c++) {
                int x = Math.min(w - 1, (c * w) / cols);
                int topPx = bmp.getPixel(x, topSampleY);
                tr += Color.red(topPx);
                tg += Color.green(topPx);
                tb += Color.blue(topPx);

                for (int r = 0; r < 4; r++) {
                    int y = Math.min(h - 1, topY + (r * stripH) / 4);
                    int px = bmp.getPixel(x, y);
                    double rr = Color.red(px) * (1.0 - scrimF) / 255.0;
                    double gg = Color.green(px) * (1.0 - scrimF) / 255.0;
                    double bb = Color.blue(px) * (1.0 - scrimF) / 255.0;
                    lumaSum += (0.299 * rr + 0.587 * gg + 0.114 * bb);
                    count++;

                    Color.colorToHSV(px, hsv);
                    // Prefer vivid, mid-brightness hues for accent matching (like sunset coral / violet / teal)
                    float satScore = hsv[1];
                    float valScore = 1f - Math.abs(hsv[2] - 0.72f);
                    float score = satScore * 1.4f + valScore * 0.6f;
                    if (hsv[1] >= 0.25f && hsv[2] >= 0.30f && score > bestScore) {
                        bestScore = score;
                        bestVibrant = px | 0xFF000000;
                    }
                }
            }

            int rAvg = (int) Math.round((tr / (double) cols) * (1.0 - scrimF));
            int gAvg = (int) Math.round((tg / (double) cols) * (1.0 - scrimF));
            int bAvg = (int) Math.round((tb / (double) cols) * (1.0 - scrimF));
            cachedBannerTopColor = Color.rgb(
                Math.max(0, Math.min(255, rAvg)),
                Math.max(0, Math.min(255, gAvg)),
                Math.max(0, Math.min(255, bAvg))
            );
            cachedBannerIsLight = count > 0 && (lumaSum / count) > 0.62;
            cachedBannerVibrant = bestVibrant;
        } catch (Throwable ignored) {}
    }

    public static int headerBg(boolean dark) {
        if (headerStyle() == HEADER_SOLID) {
            return headerSolidColor();
        }
        return dark ? DARK_HEADER : LIGHT_HEADER;
    }

    public static int statusBarBg(Context ctx, boolean dark) {
        if (hasActiveBanner(ctx)) {
            return cachedBannerTopColor;
        }
        return headerBg(dark);
    }

    public static int sidebarBg(boolean dark) {
        return dark ? DARK_SIDEBAR : LIGHT_SIDEBAR;
    }

    /**
     * Top toolbar native icon tint derived from the active banner or header surface.
     */
    public static int toolbarIcon(Context ctx, boolean dark) {
        if (hasActiveBanner(ctx)) {
            return cachedBannerIsLight ? 0xFF141418 : Color.WHITE;
        }
        if (headerStyle() == HEADER_SOLID) {
            return isColorLight(headerSolidColor()) ? 0xFF141418 : Color.WHITE;
        }
        return dark ? 0xFFE8E8F0 : 0xFF1C1C22;
    }

    public static int toolbarIcon(boolean dark) {
        return toolbarIcon(null, dark);
    }

    public static int toolbarText(Context ctx, boolean dark) {
        if (hasActiveBanner(ctx)) {
            return cachedBannerIsLight ? 0xFF141418 : Color.WHITE;
        }
        if (headerStyle() == HEADER_SOLID) {
            return isColorLight(headerSolidColor()) ? 0xFF141418 : Color.WHITE;
        }
        return textPrimary(dark);
    }

    public static boolean lightStatusBarIcons(Context ctx, boolean dark) {
        if (hasActiveBanner(ctx)) {
            return isColorLight(cachedBannerTopColor);
        }
        return isColorLight(headerBg(dark));
    }

    public static boolean isColorLight(int argb) {
        double r = Color.red(argb) / 255.0;
        double g = Color.green(argb) / 255.0;
        double b = Color.blue(argb) / 255.0;
        return (0.299 * r + 0.587 * g + 0.114 * b) > 0.64;
    }

    public static int textPrimary(boolean dark) {
        return dark ? 0xFFF2F2F8 : 0xFF1A1A20;
    }

    public static int textSecondary(boolean dark) {
        return dark ? 0xFFA2A2B2 : 0xFF606070;
    }

    /**
     * Aspect-preserving center-crop banner drawable with adjustable vertical focal point and scrim.
     */
    public static final class BannerDrawable extends Drawable {
        final int version;
        private final Bitmap bitmap;
        private final int posY;
        private final int scrimAlpha;
        private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint scrimPaint = new Paint();
        private final Rect srcRect = new Rect();
        private final RectF dstRect = new RectF();

        BannerDrawable(Bitmap bitmap, int posY, int scrimPct, int version) {
            this.bitmap = bitmap;
            this.posY = Math.max(0, Math.min(100, posY));
            this.scrimAlpha = Math.round(Math.max(0, Math.min(65, scrimPct)) * 2.55f);
            this.version = version;
            this.scrimPaint.setColor(Color.argb(scrimAlpha, 0, 0, 0));
        }

        @Override
        public void draw(Canvas canvas) {
            if (bitmap == null || bitmap.isRecycled()) return;
            Rect b = getBounds();
            int dw = b.width();
            int dh = b.height();
            if (dw <= 0 || dh <= 0) return;

            int bw = bitmap.getWidth();
            int bh = bitmap.getHeight();
            if (bw <= 0 || bh <= 0) return;

            float dstAspect = (float) dw / (float) dh;
            float bmpAspect = (float) bw / (float) bh;

            int sx, sy, sw, sh;
            if (bmpAspect > dstAspect) {
                // Wider than target: crop horizontally centered
                sh = bh;
                sw = Math.max(1, Math.round(bh * dstAspect));
                sx = Math.max(0, (bw - sw) / 2);
                sy = 0;
            } else {
                // Taller than target: crop vertically using user's focal point (0=top, 50=center, 100=bottom)
                sw = bw;
                sh = Math.max(1, Math.min(bh, Math.round(bw / dstAspect)));
                sx = 0;
                sy = Math.max(0, Math.min(bh - sh, Math.round((bh - sh) * (posY / 100f))));
            }

            srcRect.set(sx, sy, sx + sw, sy + sh);
            dstRect.set(b.left, b.top, b.right, b.bottom);
            canvas.drawBitmap(bitmap, srcRect, dstRect, bmpPaint);
            if (scrimAlpha > 0) {
                canvas.drawRect(dstRect, scrimPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            bmpPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            bmpPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
