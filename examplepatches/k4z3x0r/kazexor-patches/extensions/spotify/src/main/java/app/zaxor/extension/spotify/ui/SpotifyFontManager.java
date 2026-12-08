// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyFontManager.java
// Java / Android API 26+ / Custom App Font Studio (6 built-in styles + zero-permission SAF .ttf/.otf import + UI font scale)

package app.zaxor.extension.spotify.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyFontManager {

    private static final String CUSTOM_FONT_FILE = "zaxor_spotify_custom_font.ttf";
    private static final long MAX_FONT_BYTES = 12L * 1024L * 1024L;

    public static final String[] STYLE_NAMES_EN = {
            "Stock Spotify",
            "Clean Sans-Serif",
            "Rounded Light",
            "Editorial Serif",
            "Studio Monospace",
            "Bold Condensed",
            "Custom SAF (.ttf/.otf)"
    };

    public static final String[] STYLE_NAMES_VI = {
            "Mặc định Spotify",
            "Sans-Serif Sạch",
            "Tròn thanh mảnh",
            "Serif Cổ điển",
            "Monospace Phòng thu",
            "Đậm gọn (Condensed)",
            "Phông riêng SAF (.ttf/.otf)"
    };

    private static volatile Typeface cachedCustomTypeface;
    private static volatile float capturedSystemFontScale = -1f;
    private static volatile boolean appliedFontScaleByUs;
    private static final long ICON_FLAG_TTL_NANOS = 2_000_000_000L;
    private static final ThreadLocal<Long> THREAD_LOADING_ICON_FONT_NS = new ThreadLocal<>();

    /** Validates TTF/OTF/TTC 4-byte font magic headers before handing files to native Typeface. */
    public static boolean isValidFontMagic(byte[] header) {
        if (header == null || header.length < 4) return false;
        int b0 = header[0] & 0xFF;
        int b1 = header[1] & 0xFF;
        int b2 = header[2] & 0xFF;
        int b3 = header[3] & 0xFF;
        // TrueType (00 01 00 00)
        if (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00) return true;
        // OpenType CFF ("OTTO")
        if (b0 == 'O' && b1 == 'T' && b2 == 'T' && b3 == 'O') return true;
        // Apple TrueType ("true")
        if (b0 == 't' && b1 == 'r' && b2 == 'u' && b3 == 'e') return true;
        // TrueType Collection ("ttcf")
        return b0 == 't' && b1 == 't' && b2 == 'c' && b3 == 'f';
    }

    private SpotifyFontManager() {
    }

    public static Typeface resolveTypeface(Context context) {
        if (!SpotifySettings.isActive("custom_font_studio")) return null;
        int style = SpotifySettings.getFontStyleIndex();
        switch (style) {
            case 1:
                return Typeface.SANS_SERIF;
            case 2:
                return Typeface.create("sans-serif-light", Typeface.NORMAL);
            case 3:
                return Typeface.SERIF;
            case 4:
                return Typeface.MONOSPACE;
            case 5:
                return Typeface.create("sans-serif-condensed", Typeface.BOLD);
            case 6:
                return loadCustomTypeface(context);
            default:
                return null;
        }
    }

    /** Excludes icon/symbol/glyph/emoji fonts so vector icons never render as tofu boxes. */
    public static boolean isIconOrSymbolFontName(String name) {
        if (name == null || name.isEmpty()) return false;
        String lower = name.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("spoticon")
                || lower.contains("icon")
                || lower.contains("glyph")
                || lower.contains("symbol")
                || lower.contains("emoji");
    }

    /**
     * Called right after Font.Builder(Resources, int) to flag icon/glyph @font resources like spoticon.ttf.
     * Flag is sticky per builder cycle (cleared on buildCustomFallback/buildTypeface or 2s TTL) so
     * multi-font FontFamily builds mixing an icon font with a fallback font never clobber icon glyphs.
     */
    public static void onFontResourceId(Resources res, int id) {
        if (res == null) return;
        try {
            onFontName(res.getResourceEntryName(id));
        } catch (Throwable ignored) {
        }
    }

    /** Called right after Font.Builder / Typeface.Builder asset/path constructors to flag icon/glyph fonts. */
    public static void onFontName(String name) {
        if (isIconOrSymbolFontName(name)) {
            THREAD_LOADING_ICON_FONT_NS.set(System.nanoTime());
        }
    }

    /** Called right after Font.Builder(File) / Typeface.Builder(File) constructors to flag icon/glyph fonts. */
    public static void onFontFile(File file) {
        if (file != null) {
            onFontName(file.getPath());
        }
    }

    /** Exposed for unit tests to verify icon-font thread tracking. */
    public static boolean isThreadLoadingIconFont() {
        Long ts = THREAD_LOADING_ICON_FONT_NS.get();
        if (ts == null) return false;
        if (System.nanoTime() - ts > ICON_FLAG_TTL_NANOS) {
            THREAD_LOADING_ICON_FONT_NS.remove();
            return false;
        }
        return true;
    }

    public static void clearThreadIconFontFlag() {
        THREAD_LOADING_ICON_FONT_NS.remove();
    }

    private static Typeface applyWeightAndStyle(Typeface custom, Typeface stock) {
        if (custom == null || stock == null) return custom;
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                return Api28Helper.applyWeightAndStyle(custom, stock);
            }
            int style = stock.getStyle();
            return style != Typeface.NORMAL ? Typeface.create(custom, style) : custom;
        } catch (Throwable ignored) {
            return custom;
        }
    }

    /**
     * Direct replacement for Typeface.CustomFallbackBuilder.build() (API 29+, AndroidX/Compose SpotifyMix loader).
     * Accepts Object so SpotifyFontManager stays 100% API 26 verifier-clean.
     */
    public static Typeface buildCustomFallback(Object builder) {
        boolean isIcon = isThreadLoadingIconFont();
        THREAD_LOADING_ICON_FONT_NS.remove();
        Typeface stock = (Build.VERSION.SDK_INT >= 29 && builder != null)
                ? Api29Helper.buildCustomFallback(builder)
                : null;
        if (!isIcon && stock != null) {
            Typeface custom = resolveTypeface(SpotifySettings.getAppContext());
            if (custom != null) {
                return applyWeightAndStyle(custom, stock);
            }
        }
        return stock;
    }

    /** Direct replacement for Typeface.Builder.build() (API 26–28 SpotifyMix/Encore loader). */
    public static Typeface buildTypeface(Typeface.Builder builder) {
        boolean isIcon = isThreadLoadingIconFont();
        THREAD_LOADING_ICON_FONT_NS.remove();
        Typeface stock = builder != null ? builder.build() : null;
        if (!isIcon && stock != null) {
            Typeface custom = resolveTypeface(SpotifySettings.getAppContext());
            if (custom != null) {
                return applyWeightAndStyle(custom, stock);
            }
        }
        return stock;
    }

    /** Direct replacement for Typeface.createFromFile(File). */
    public static Typeface createFromFile(File file) {
        String name = file != null ? file.getPath() : null;
        if (!isIconOrSymbolFontName(name)) {
            Typeface custom = resolveTypeface(SpotifySettings.getAppContext());
            if (custom != null) return custom;
        }
        return Typeface.createFromFile(file);
    }

    /** Direct replacement for Typeface.createFromFile(String). */
    public static Typeface createFromFile(String path) {
        if (!isIconOrSymbolFontName(path)) {
            Typeface custom = resolveTypeface(SpotifySettings.getAppContext());
            if (custom != null) return custom;
        }
        return Typeface.createFromFile(path);
    }

    private static final class Api28Helper {
        @SuppressLint("NewApi")
        static Typeface applyWeightAndStyle(Typeface custom, Typeface stock) {
            int weight = stock.getWeight();
            if (weight > 0) {
                return Typeface.create(custom, weight, stock.isItalic());
            }
            int style = stock.getStyle();
            return style != Typeface.NORMAL ? Typeface.create(custom, style) : custom;
        }
    }

    private static final class Api29Helper {
        @SuppressLint("NewApi")
        static Typeface buildCustomFallback(Object builder) {
            return ((Typeface.CustomFallbackBuilder) builder).build();
        }
    }

    /** Direct 1-instruction replacement for Typeface.createFromAsset(AssetManager, String). */
    public static Typeface createFromAsset(AssetManager mgr, String path) {
        if (!isIconOrSymbolFontName(path)) {
            Typeface custom = resolveTypeface(SpotifySettings.getAppContext());
            if (custom != null) return custom;
        }
        return Typeface.createFromAsset(mgr, path);
    }

    /** Direct 1-instruction replacement for Resources.getFont(int) (API 26+). */
    public static Typeface getFont(Resources res, int id) {
        String entryName = null;
        if (res != null) {
            try {
                entryName = res.getResourceEntryName(id);
            } catch (Throwable ignored) {
            }
        }
        if (!isIconOrSymbolFontName(entryName)) {
            Typeface custom = resolveTypeface(SpotifySettings.getAppContext());
            if (custom != null) return custom;
        }
        return res.getFont(id);
    }

    public static boolean hasImportedCustomFont(Context context) {
        if (context == null) return false;
        File f = new File(context.getApplicationContext().getFilesDir(), CUSTOM_FONT_FILE);
        return f.isFile() && f.length() > 100L;
    }

    /** Copies a user-selected SAF .ttf/.otf font safely into app-private storage (zero storage permissions). */
    public static boolean importFontFromUri(Context context, Uri uri) {
        if (context == null || uri == null) return false;
        File out = new File(context.getApplicationContext().getFilesDir(), CUSTOM_FONT_FILE);
        File tmp = new File(context.getApplicationContext().getFilesDir(), CUSTOM_FONT_FILE + ".tmp");
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             FileOutputStream fos = new FileOutputStream(tmp)) {
            if (in == null) return false;
            byte[] buf = new byte[16384];
            byte[] header = new byte[4];
            int headerFilled = 0;
            long total = 0L;
            int n;
            while ((n = in.read(buf)) > 0) {
                if (headerFilled < 4) {
                    int take = Math.min(4 - headerFilled, n);
                    System.arraycopy(buf, 0, header, headerFilled, take);
                    headerFilled += take;
                }
                total += n;
                if (total > MAX_FONT_BYTES) {
                    tmp.delete();
                    return false;
                }
                fos.write(buf, 0, n);
            }
            if (total < 100L || headerFilled < 4 || !isValidFontMagic(header)) {
                tmp.delete();
                return false;
            }
        } catch (Throwable e) {
            tmp.delete();
            SpotifyLogger.warn("Custom font SAF import I/O error", e);
            return false;
        }
        try {
            Typeface test = Typeface.createFromFile(tmp);
            if (test == null) {
                tmp.delete();
                return false;
            }
            File bak = new File(context.getApplicationContext().getFilesDir(), CUSTOM_FONT_FILE + ".bak");
            boolean hadOld = out.exists();
            if (hadOld) {
                if (bak.exists()) bak.delete();
                out.renameTo(bak);
            }
            if (!tmp.renameTo(out)) {
                tmp.delete();
                if (hadOld && bak.exists()) bak.renameTo(out);
                return false;
            }
            if (bak.exists()) bak.delete();
            cachedCustomTypeface = Typeface.createFromFile(out);
            SpotifySettings.setFontStyleIndex(6);
            SpotifyLogger.info("Imported custom SAF font (" + out.length() + " B)");
            return true;
        } catch (Throwable e) {
            tmp.delete();
            SpotifyLogger.warn("Custom font validation failed", e);
            return false;
        }
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null) return;
        try {
            boolean active = SpotifySettings.isActive("custom_font_studio");
            Configuration cfg = activity.getResources().getConfiguration();
            if (!active) {
                if (appliedFontScaleByUs && capturedSystemFontScale > 0f
                        && Math.abs(cfg.fontScale - capturedSystemFontScale) > 0.01f) {
                    cfg.fontScale = capturedSystemFontScale;
                    activity.getResources().updateConfiguration(cfg, activity.getResources().getDisplayMetrics());
                }
                appliedFontScaleByUs = false;
                return;
            }
            if (capturedSystemFontScale <= 0f) {
                capturedSystemFontScale = cfg.fontScale > 0f ? cfg.fontScale : 1.0f;
            }
            int pct = SpotifySettings.getFontScalePercent();
            if (pct != 100) {
                float desiredScale = pct / 100f;
                if (Math.abs(cfg.fontScale - desiredScale) > 0.01f) {
                    cfg.fontScale = desiredScale;
                    activity.getResources().updateConfiguration(cfg, activity.getResources().getDisplayMetrics());
                }
                appliedFontScaleByUs = true;
            } else if (appliedFontScaleByUs && Math.abs(cfg.fontScale - capturedSystemFontScale) > 0.01f) {
                cfg.fontScale = capturedSystemFontScale;
                activity.getResources().updateConfiguration(cfg, activity.getResources().getDisplayMetrics());
                appliedFontScaleByUs = false;
            }
            Typeface tf = resolveTypeface(activity);
            if (tf != null && activity.getWindow() != null) {
                View decor = activity.getWindow().getDecorView();
                if (decor != null) {
                    decor.post(() -> applyRecursive(decor, tf));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyRecursive(View view, Typeface tf) {
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            Typeface old = tv.getTypeface();
            int style = old != null ? old.getStyle() : Typeface.NORMAL;
            tv.setTypeface(tf, style);
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                applyRecursive(vg.getChildAt(i), tf);
            }
        }
    }

    private static Typeface loadCustomTypeface(Context context) {
        Typeface cached = cachedCustomTypeface;
        if (cached != null) return cached;
        if (context == null) return null;
        synchronized (SpotifyFontManager.class) {
            if (cachedCustomTypeface != null) return cachedCustomTypeface;
            try {
                File f = new File(context.getApplicationContext().getFilesDir(), CUSTOM_FONT_FILE);
                if (f.isFile() && f.length() > 100L) {
                    cachedCustomTypeface = Typeface.createFromFile(f);
                    return cachedCustomTypeface;
                }
            } catch (Throwable ignored) {
            }
            return null;
        }
    }
}
