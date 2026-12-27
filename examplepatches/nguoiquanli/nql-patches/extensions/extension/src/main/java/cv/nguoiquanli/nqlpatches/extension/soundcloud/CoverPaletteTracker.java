package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.app.Notification;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.graphics.drawable.VectorDrawable;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.LruCache;
import android.view.View;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Extracts and smoothly interpolates cover art colors using WidgetPaletteExtractor.
 */
@SuppressWarnings("unused")
public final class CoverPaletteTracker {

    private static final String TAG = "LiquidGlass";
    private static final String KEY_MEDIA_ID = "android.media.metadata.MEDIA_ID";
    private static final String KEY_TITLE = "android.media.metadata.TITLE";
    private static final String KEY_ALBUM_ART = "android.media.metadata.ALBUM_ART";
    private static final String KEY_ART = "android.media.metadata.ART";
    private static final String KEY_DISPLAY_ICON = "android.media.metadata.DISPLAY_ICON";
    private static final String KEY_ALBUM_ART_URI = "android.media.metadata.ALBUM_ART_URI";
    private static final String KEY_ART_URI = "android.media.metadata.ART_URI";
    private static final String KEY_DISPLAY_ICON_URI = "android.media.metadata.DISPLAY_ICON_URI";

    private static final long FADE_MS = 500L;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "VisualizerCoverPalette");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<Integer, WidgetPaletteExtractor.PaletteColors> CACHE = new LruCache<>(24);

    private static volatile Context appContext;
    private static volatile Class<?> metaClass;
    private static volatile Field metaBundleField;
    private static volatile Field metaFwkField;

    private static volatile String currentMediaId = "";
    private static volatile String pendingUri = "";
    private static volatile String currentUri = "";
    private static volatile int pendingSourceId;
    private static volatile int currentSourceId;

    private static WidgetPaletteExtractor.PaletteColors fromPalette = WidgetPaletteExtractor.defaultPalette();
    private static volatile WidgetPaletteExtractor.PaletteColors targetPalette = WidgetPaletteExtractor.defaultPalette();
    private static WidgetPaletteExtractor.PaletteColors shownPalette = targetPalette;
    private static volatile boolean hasExtractedPalette;
    private static long changedAtMs;

    private CoverPaletteTracker() {
    }

    private static Context resolveAppContext() {
        Context ctx = appContext;
        if (ctx != null) return ctx;
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                appContext = (Context) app;
                return appContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Hooked on android.media.session.MediaSession.setMetadata(MediaMetadata). */
    public static void onSetMediaMetadata(MediaSession session, MediaMetadata metadata) {
        if (session != null) {
            session.setMetadata(metadata);
        }
        if (metadata != null) {
            handleFrameworkMetadata(metadata);
        }
    }

    /** Hooked on android.app.Notification.Builder.setLargeIcon(Bitmap). */
    public static Notification.Builder onSetLargeIcon(Notification.Builder builder, Bitmap icon) {
        Log.d(TAG, "onSetLargeIcon(Bitmap): " + (icon != null ? icon.getWidth() + "x" + icon.getHeight() : "null"));
        acceptNotificationBitmap(icon, "notifBmp");
        return builder.setLargeIcon(icon);
    }

    /** Hooked on android.app.Notification.Builder.setLargeIcon(Icon). */
    public static Notification.Builder onSetLargeIconIcon(Notification.Builder builder, Icon icon) {
        if (icon != null) {
            try {
                int t = icon.getType();
                Log.d(TAG, "onSetLargeIcon(Icon): type=" + t);
                if (t != Icon.TYPE_RESOURCE) {
                    Context ctx = resolveAppContext();
                    if (ctx != null) {
                        Drawable d = icon.loadDrawable(ctx);
                        Bitmap bmp = extractBitmapFromDrawable(d);
                        if (bmp != null) {
                            acceptNotificationBitmap(bmp, "notifIcon");
                        } else if (d != null && isRasterDrawable(d)) {
                            Bitmap snap = renderDrawableSample(d);
                            if (snap != null) {
                                final int id = System.identityHashCode(icon);
                                MAIN.post(() -> submitOwnedBitmap(snap, id, "notifIconSnap"));
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "onSetLargeIcon(Icon) failed", t);
            }
        }
        return builder.setLargeIcon(icon);
    }

    private static void acceptNotificationBitmap(Bitmap icon, String tag) {
        if (icon == null || icon.isRecycled() || icon.getWidth() < 48 || icon.getHeight() < 48) return;
        int w = icon.getWidth();
        int h = icon.getHeight();
        if (Math.max(w, h) <= Math.min(w, h) * 2) {
            final int id = System.identityHashCode(icon);
            MAIN.post(() -> submitBitmap(icon, id, tag));
        }
    }

    /** Hooked on MediaMetadataCompat handlers. */
    public static void onMediaMetadata(Object metadataObj) {
        if (metadataObj == null) return;
        if (metadataObj instanceof MediaMetadata) {
            handleFrameworkMetadata((MediaMetadata) metadataObj);
            return;
        }
        try {
            ensureMetadataFields(metadataObj.getClass());

            String id = null;
            Bitmap art = null;
            String artUri = null;

            if (metaFwkField != null) {
                Object fwk = metaFwkField.get(metadataObj);
                if (fwk instanceof MediaMetadata) {
                    MediaMetadata mm = (MediaMetadata) fwk;
                    id = firstNonEmpty(mm.getString(KEY_MEDIA_ID), mm.getString(KEY_TITLE));
                    art = readBitmapFromFramework(mm);
                    artUri = readUriFromFramework(mm);
                }
            }

            if (metaBundleField != null) {
                Object bObj = metaBundleField.get(metadataObj);
                if (bObj instanceof Bundle) {
                    Bundle b = (Bundle) bObj;
                    if (id == null) {
                        id = firstNonEmpty(b.getString(KEY_MEDIA_ID), b.getString(KEY_TITLE));
                    }
                    if (art == null) {
                        art = readBitmapFromBundle(b);
                    }
                    if (artUri == null) {
                        artUri = firstNonEmpty(
                                b.getString(KEY_ALBUM_ART_URI),
                                firstNonEmpty(b.getString(KEY_ART_URI), b.getString(KEY_DISPLAY_ICON_URI)));
                    }
                }
            }

            dispatchMetadata("compat", id, art, artUri);
        } catch (Throwable t) {
            Log.w(TAG, "onMediaMetadata failed", t);
        }
    }

    private static void handleFrameworkMetadata(MediaMetadata mm) {
        try {
            String id = firstNonEmpty(mm.getString(KEY_MEDIA_ID), mm.getString(KEY_TITLE));
            Bitmap art = readBitmapFromFramework(mm);
            String artUri = readUriFromFramework(mm);
            dispatchMetadata("session", id, art, artUri);
        } catch (Throwable ignored) {
        }
    }

    private static void dispatchMetadata(String tag, String id, Bitmap art, String artUri) {
        Log.d(TAG, "metadata (" + tag + "): id=" + id
                + " bmp=" + (art != null ? art.getWidth() + "x" + art.getHeight() : "null")
                + " uri=" + artUri);
        final String trackId = id != null ? id : "";
        MAIN.post(() -> {
            if (!trackId.isEmpty() && !trackId.equals(currentMediaId)) {
                currentMediaId = trackId;
                currentSourceId = 0;
                pendingSourceId = 0;
                currentUri = "";
                pendingUri = "";
            }
            if (art != null) {
                submitBitmap(art, System.identityHashCode(art), tag);
            } else if (artUri != null && !artUri.isEmpty()) {
                submitUri(artUri, tag + "-uri");
            }
        });
    }

    private static Bitmap readBitmapFromFramework(MediaMetadata mm) {
        Bitmap art = mm.getBitmap(KEY_ALBUM_ART);
        if (art == null) art = mm.getBitmap(KEY_ART);
        if (art == null) art = mm.getBitmap(KEY_DISPLAY_ICON);
        return art;
    }

    private static String readUriFromFramework(MediaMetadata mm) {
        return firstNonEmpty(
                mm.getString(KEY_ALBUM_ART_URI),
                firstNonEmpty(mm.getString(KEY_ART_URI), mm.getString(KEY_DISPLAY_ICON_URI)));
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && !a.isEmpty()) return a;
        if (b != null && !b.isEmpty()) return b;
        return null;
    }

    private static void ensureMetadataFields(Class<?> cls) {
        if (metaClass == cls) return;
        Field bundleF = null;
        Field fwkF = null;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                Class<?> ft = f.getType();
                if (bundleF == null && ft == Bundle.class) {
                    f.setAccessible(true);
                    bundleF = f;
                } else if (fwkF == null && (ft == MediaMetadata.class || ft == Object.class)) {
                    f.setAccessible(true);
                    fwkF = f;
                }
            }
        }
        metaBundleField = bundleF;
        metaFwkField = fwkF;
        metaClass = cls;
    }

    @SuppressWarnings("deprecation")
    private static Bitmap readBitmapFromBundle(Bundle b) {
        Object o = b.get(KEY_ALBUM_ART);
        if (o instanceof Bitmap) return (Bitmap) o;
        o = b.get(KEY_ART);
        if (o instanceof Bitmap) return (Bitmap) o;
        o = b.get(KEY_DISPLAY_ICON);
        if (o instanceof Bitmap) return (Bitmap) o;
        for (String key : b.keySet()) {
            Object val = b.get(key);
            if (val instanceof Bitmap) {
                Bitmap bmp = (Bitmap) val;
                if (!bmp.isRecycled() && bmp.getWidth() >= 32 && bmp.getHeight() >= 32) {
                    return bmp;
                }
            }
        }
        return null;
    }

    public static WidgetPaletteExtractor.PaletteColors resolveForPage(View page) {
        if (page != null && appContext == null) {
            Context ctx = page.getContext();
            if (ctx != null) appContext = ctx.getApplicationContext();
        }
        long now = SystemClock.uptimeMillis();
        long elapsed = now - changedAtMs;
        if (changedAtMs > 0L && elapsed < FADE_MS) {
            float t = Math.max(0f, Math.min(1f, (float) elapsed / FADE_MS));
            shownPalette = WidgetPaletteExtractor.lerpPalette(fromPalette, targetPalette, t);
        } else {
            shownPalette = targetPalette;
        }
        return shownPalette;
    }

    public static boolean isFading() {
        return changedAtMs > 0L && (SystemClock.uptimeMillis() - changedAtMs) < FADE_MS;
    }

    public static WidgetPaletteExtractor.PaletteColors getTargetPalette() {
        return targetPalette;
    }

    public static boolean hasExtractedPalette() {
        return hasExtractedPalette;
    }

    private static void submitUri(String uriStr, String sourceTag) {
        if (uriStr.equals(currentUri) || uriStr.equals(pendingUri)) return;
        int uriKey = uriStr.hashCode();
        WidgetPaletteExtractor.PaletteColors cached = CACHE.get(uriKey);
        if (cached != null) {
            currentUri = uriStr;
            applyPalette(cached, sourceTag + "-cache");
            return;
        }

        pendingUri = uriStr;
        final Context ctx = resolveAppContext();
        WORKER.execute(() -> {
            Bitmap loaded = loadBitmapFromUri(ctx, uriStr);
            WidgetPaletteExtractor.PaletteColors extracted = null;
            if (loaded != null) {
                try {
                    extracted = WidgetPaletteExtractor.extract(loaded);
                } catch (Throwable ignored) {
                } finally {
                    if (!loaded.isRecycled()) loaded.recycle();
                }
            }
            final WidgetPaletteExtractor.PaletteColors result = extracted;
            MAIN.post(() -> {
                if (uriStr.equals(pendingUri)) pendingUri = "";
                if (result != null) {
                    CACHE.put(uriKey, result);
                    currentUri = uriStr;
                    applyPalette(result, sourceTag);
                    LiquidGlassTabBar.wakeMiniPlayerVisualizer();
                }
            });
        });
    }

    private static Bitmap loadBitmapFromUri(Context ctx, String uriStr) {
        InputStream in = null;
        HttpURLConnection conn = null;
        try {
            if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
                conn = (HttpURLConnection) new URL(uriStr).openConnection();
                conn.setConnectTimeout(3000);
                conn.setReadTimeout(3000);
                conn.setInstanceFollowRedirects(true);
                in = conn.getInputStream();
            } else if (ctx != null) {
                ContentResolver cr = ctx.getContentResolver();
                if (cr != null) {
                    in = cr.openInputStream(Uri.parse(uriStr));
                }
            }
            if (in == null) return null;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 4;
            return BitmapFactory.decodeStream(in, null, opts);
        } catch (Throwable t) {
            Log.w(TAG, "loadBitmapFromUri failed: " + uriStr, t);
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Throwable ignored) {
            }
            if (conn != null) conn.disconnect();
        }
    }

    private static void submitBitmap(Bitmap bitmap, int sourceId, String sourceTag) {
        if (bitmap == null || bitmap.isRecycled() || bitmap.getWidth() < 32 || bitmap.getHeight() < 32) {
            return;
        }
        if (sourceId == currentSourceId || sourceId == pendingSourceId) return;

        WidgetPaletteExtractor.PaletteColors cached = CACHE.get(sourceId);
        if (cached != null) {
            currentSourceId = sourceId;
            applyPalette(cached, sourceTag + "-cache");
            return;
        }

        final Bitmap owned;
        try {
            if (bitmap.getConfig() == Bitmap.Config.HARDWARE) {
                owned = bitmap.copy(Bitmap.Config.ARGB_8888, false);
            } else {
                owned = Bitmap.createScaledBitmap(bitmap, 28, 28, true);
            }
        } catch (Throwable t) {
            return;
        }
        if (owned == null) return;
        submitOwnedBitmap(owned, sourceId, sourceTag);
    }

    private static void submitOwnedBitmap(Bitmap ownedBitmap, int sourceId, String sourceTag) {
        pendingSourceId = sourceId;
        WORKER.execute(() -> {
            WidgetPaletteExtractor.PaletteColors extracted = null;
            try {
                extracted = WidgetPaletteExtractor.extract(ownedBitmap);
            } catch (Throwable ignored) {
            } finally {
                if (!ownedBitmap.isRecycled()) {
                    ownedBitmap.recycle();
                }
            }
            final WidgetPaletteExtractor.PaletteColors result = extracted;
            MAIN.post(() -> {
                if (pendingSourceId == sourceId) pendingSourceId = 0;
                if (result != null) {
                    CACHE.put(sourceId, result);
                    currentSourceId = sourceId;
                    applyPalette(result, sourceTag);
                    LiquidGlassTabBar.wakeMiniPlayerVisualizer();
                }
            });
        });
    }

    private static void applyPalette(WidgetPaletteExtractor.PaletteColors next, String sourceTag) {
        if (next == null) return;
        boolean first = !hasExtractedPalette;
        if (!first && next.equals(targetPalette)) return;
        hasExtractedPalette = true;
        fromPalette = shownPalette != null ? shownPalette : targetPalette;
        targetPalette = next;
        changedAtMs = SystemClock.uptimeMillis();
        Log.i(TAG, "cover palette (" + sourceTag + "): primary=#"
                + Integer.toHexString(next.primaryAccent)
                + " secondary=#" + Integer.toHexString(next.secondaryAccent));
        DynamicCoverThemeManager.onPaletteChanged(next);
    }

    private static Bitmap extractBitmapFromDrawable(Drawable d) {
        if (d == null) return null;
        if (d instanceof BitmapDrawable) {
            return ((BitmapDrawable) d).getBitmap();
        }
        if (d instanceof LayerDrawable) {
            LayerDrawable ld = (LayerDrawable) d;
            for (int i = ld.getNumberOfLayers() - 1; i >= 0; i--) {
                Bitmap b = extractBitmapFromDrawable(ld.getDrawable(i));
                if (b != null) return b;
            }
        }
        if (d instanceof DrawableWrapper) {
            return extractBitmapFromDrawable(((DrawableWrapper) d).getDrawable());
        }
        try {
            Method m = d.getClass().getMethod("getBitmap");
            Object res = m.invoke(d);
            if (res instanceof Bitmap) return (Bitmap) res;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean isRasterDrawable(Drawable d) {
        if (d instanceof VectorDrawable || d instanceof ColorDrawable
                || d instanceof GradientDrawable || d instanceof StateListDrawable) {
            return false;
        }
        int iw = d.getIntrinsicWidth();
        int ih = d.getIntrinsicHeight();
        return (iw == -1 && ih == -1) || (iw >= 32 && ih >= 32);
    }

    private static Bitmap renderDrawableSample(Drawable d) {
        Rect oldBounds = d.copyBounds();
        try {
            Bitmap out = Bitmap.createBitmap(28, 28, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);
            d.setBounds(0, 0, 28, 28);
            d.draw(c);
            return out;
        } catch (Throwable ignored) {
            return null;
        } finally {
            d.setBounds(oldBounds);
        }
    }
}