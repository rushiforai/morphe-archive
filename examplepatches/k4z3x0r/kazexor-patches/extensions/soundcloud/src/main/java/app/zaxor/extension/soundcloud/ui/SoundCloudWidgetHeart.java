// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudWidgetHeart.java
// Java / Android API 26+ / Dynamic contrast-fitted album-art heart tint for SoundCloud home screen widget
// Derived from Allvoid/arsound WidgetHeart (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.widget.RemoteViews;

import java.lang.reflect.Field;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudWidgetHeart {

    private static final String HEART_ID = "btn_like";
    private static final ThreadLocal<Integer> CHOSEN = new ThreadLocal<>();
    private static volatile int cachedHeartId;
    private static volatile Field cachedCoverField;

    private SoundCloudWidgetHeart() {
    }

    /** Injection point at start of PlayerWidgetRemoteViewsBuilder build method. */
    public static void begin(Object builder, Context context) {
        CHOSEN.remove();
        try {
            if (!SoundCloudSettings.isActive("widget_heart_tint") || builder == null) {
                CHOSEN.set(Color.TRANSPARENT);
                return;
            }
            boolean night = context != null
                    && (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
            Bitmap cover = coverOf(builder);
            int color = extractContrastFittedAccent(cover, night);
            CHOSEN.set(color != 0 ? color : Color.TRANSPARENT);
        } catch (Throwable t) {
            SoundCloudLogger.warn("WidgetHeart.begin failed", t);
        }
    }

    /** Injection point before PlayerWidgetRemoteViewsBuilder returns RemoteViews. */
    public static void tint(RemoteViews views) {
        Integer color = CHOSEN.get();
        CHOSEN.remove();
        if (views == null) return;
        try {
            int heart = heartId();
            if (heart == 0) return;
            views.setInt(heart, "setColorFilter", color == null ? Color.TRANSPARENT : color);
        } catch (Throwable t) {
            SoundCloudLogger.warn("WidgetHeart.tint failed", t);
        }
    }

    /** Pure color math helper (unit-tested on JVM): returns contrast-fitted ARGB or 0 for monochrome/empty. */
    public static int fitAccentRgb(int r, int g, int b, boolean night) {
        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float delta = max - min;
        float sat = max == 0f ? 0f : delta / max;
        if (sat < 0.16f || max < 0.10f) return 0; // Monochrome / nearly black cover -> keep stock

        float hue;
        if (delta == 0f) {
            hue = 0f;
        } else if (max == rf) {
            hue = 60f * (((gf - bf) / delta) % 6f);
        } else if (max == gf) {
            hue = 60f * (((bf - rf) / delta) + 2f);
        } else {
            hue = 60f * (((rf - gf) / delta) + 4f);
        }
        if (hue < 0f) hue += 360f;

        // Clamp saturation and brightness so the heart always pops crisply on dark or light widget surfaces
        float fittedSat = Math.max(0.45f, Math.min(0.88f, sat));
        float fittedVal = night
                ? Math.max(0.74f, Math.min(0.96f, max))
                : Math.max(0.42f, Math.min(0.70f, max));
        return hsvToArgb(hue, fittedSat, fittedVal);
    }

    private static int hsvToArgb(float h, float s, float v) {
        float c = v * s;
        float x = c * (1f - Math.abs(((h / 60f) % 2f) - 1f));
        float m = v - c;
        float r1, g1, b1;
        if (h < 60f) { r1 = c; g1 = x; b1 = 0; }
        else if (h < 120f) { r1 = x; g1 = c; b1 = 0; }
        else if (h < 180f) { r1 = 0; g1 = c; b1 = x; }
        else if (h < 240f) { r1 = 0; g1 = x; b1 = c; }
        else if (h < 300f) { r1 = x; g1 = 0; b1 = c; }
        else { r1 = c; g1 = 0; b1 = x; }
        int ri = Math.max(0, Math.min(255, Math.round((r1 + m) * 255f)));
        int gi = Math.max(0, Math.min(255, Math.round((g1 + m) * 255f)));
        int bi = Math.max(0, Math.min(255, Math.round((b1 + m) * 255f)));
        return 0xFF000000 | (ri << 16) | (gi << 8) | bi;
    }

    private static int extractContrastFittedAccent(Bitmap bitmap, boolean night) {
        if (bitmap == null || bitmap.isRecycled()) return 0;
        Bitmap readable = bitmap;
        boolean copied = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && bitmap.getConfig() == Bitmap.Config.HARDWARE) {
            readable = bitmap.copy(Bitmap.Config.ARGB_8888, false);
            if (readable == null) return 0;
            copied = true;
        }
        try {
            int w = readable.getWidth();
            int h = readable.getHeight();
            if (w <= 0 || h <= 0) return 0;
            int stepX = Math.max(1, w / 16);
            int stepY = Math.max(1, h / 16);
            double bestScore = -1.0;
            int bestR = 0, bestG = 0, bestB = 0;
            for (int y = stepY / 2; y < h; y += stepY) {
                for (int x = stepX / 2; x < w; x += stepX) {
                    int px = readable.getPixel(x, y);
                    int r = (px >> 16) & 0xFF;
                    int g = (px >> 8) & 0xFF;
                    int b = px & 0xFF;
                    int max = Math.max(r, Math.max(g, b));
                    int min = Math.min(r, Math.min(g, b));
                    if (max < 30) continue;
                    double sat = (max - min) / (double) max;
                    double lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                    double score = sat * sat * (1.0 - Math.abs(lum - 0.55));
                    if (score > bestScore) {
                        bestScore = score;
                        bestR = r;
                        bestG = g;
                        bestB = b;
                    }
                }
            }
            return bestScore > 0.04 ? fitAccentRgb(bestR, bestG, bestB, night) : 0;
        } finally {
            if (copied && !readable.isRecycled()) {
                readable.recycle();
            }
        }
    }

    private static Bitmap coverOf(Object builder) throws Exception {
        Field f = cachedCoverField;
        if (f == null || f.getDeclaringClass() != builder.getClass()) {
            for (Field cand : builder.getClass().getDeclaredFields()) {
                if (cand.getType() == Bitmap.class) {
                    cand.setAccessible(true);
                    cachedCoverField = cand;
                    f = cand;
                    break;
                }
            }
        }
        return f == null ? null : (Bitmap) f.get(builder);
    }

    private static int heartId() {
        int id = cachedHeartId;
        if (id != 0) return id;
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx == null) return 0;
        id = ctx.getResources().getIdentifier(HEART_ID, "id", ctx.getPackageName());
        cachedHeartId = id;
        return id;
    }
}
