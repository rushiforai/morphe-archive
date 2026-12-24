package app.morphe.extension.shared.patches;

import android.content.Context;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Handler;
import android.util.LruCache;
import android.view.*;
import android.widget.TextView;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.*;

public final class StoryFontResolver {
    public static boolean isPatchIncluded() { return false; }

    private static final String TAG = "StoryFontResolver", FONTS_SUBDIR = "fonts",
            GS_BOLD = "Google_Sans_Text-Bold.ttf", GS_MED = "Google_Sans_Text-Medium.ttf", GS_REG = "Google_Sans_Text-Regular.ttf",
            CDN = "https://fonts.gstatic.com/s/a/";
    public static final String SYSTEM_FALLBACK_ROBOTO = "file:///system/fonts/Roboto-Regular.ttf",
            SYSTEM_FALLBACK_NOTO_SERIF = "file:///system/fonts/NotoSerif-Italic.ttf";

    private static final String[][] FONT_CATALOG = {
        {"google sans regular", "any", GS_REG, "f6be6c46e5e0da69aa6783a21cffc9b7430ebf267e52c9825c1eed97837e7272.ttf"},
        {"google sans medium", "any", GS_MED, "c46bd11814b10b6fa2d0d9e5ceba40726f0ac5f4ec4b9c91baac653fe7983395.ttf"},
        {"google sans bold", "any", GS_BOLD, "8563195a251e954da2f7b777134ef1475b7f309b07e06ee2422886e2ff595f09.ttf"},
        {"google sans display regular", "any", "Google_Sans_Display_Regular.ttf", "47abdc5008abb090fb80537f50f31d791281eac4aac16da34b9cd7f289ed224b.ttf"},
        {"google sans display bold", "any", "Google_Sans_Display_Bold.ttf", "f54c0f55aab7bd5423198db56b6d62c08a6546b1550f138ef331c0cf60588908.ttf"},
        {"dm serif", "italic", "DM_Serif_Display_Italic.ttf", "fe24375d0d73b90fae5e0a7785b66f8ddd2bcdcde9c158d3a18e2474a3247dfc.ttf"},
        {"dm serif", "regular", "DM_Serif_Display_Regular.ttf", "fc1fbdc15a55aed5cd062b1714e00fc5273739476643f0b1f16b567f491660ba.ttf"},
        {"biorhyme", "any", "BioRhyme_Bold.ttf", "1b4cd7dd9cf59404e36b9eec0b59f7f7fad19a0fa7fafb43a92b50b6dc5fa769.ttf"},
        {"sarina", "any", "Sarina_Regular.ttf", "ccc4eef9941094e91bef1121c17517cb37e71c58b3e06c87cc8655ed9338178d.ttf"},
        {"press start", "any", "Press_Start_2P.ttf", "8e9e854f71aebd3bb8342321d0cc92cabf68e27354dd7a90e806bce895da8dca.ttf"},
        {"caveat", "any", "Caveat.ttf", "ac665d4d97c82c756445bad1caa60e33982c9a0a4f717fc973992f57d3e8ebc8.ttf"},
        {"handlee", "any", "Handlee.ttf", "e92b00d221f9645dddf0e69149a6981b6a9520417d3a7709a9b1e705b673be86.ttf"},
        {"montserrat", "any", "Montserrat.ttf", "e3bb63f2cd246ff159b0841c2bd55d0914291a93487340cfa27574cc8d1861dd.ttf"},
        {"oswald", "any", "Oswald.ttf", "681ce58086b45449b1c6896b52a8177b593e845cc2b8651cab2cd7d061727d2b.ttf"},
        {"playfair", "any", "Playfair_Display.ttf", "b2a339c2754c92469aa3e100e4f2b97e9361f529f8be3659c7a5fca455a3d53e.ttf"}
    };

    private static final Map<String, Typeface> TYPEFACE_CACHE = new ConcurrentHashMap<>();
    private static final LruCache<String, byte[]> FONT_BYTES_CACHE = new LruCache<String, byte[]>(8 * 1024 * 1024) {
        @Override protected int sizeOf(String key, byte[] bytes) { return bytes != null ? bytes.length : 0; }
    };
    private static final Set<String> IN_FLIGHT_DOWNLOADS = ConcurrentHashMap.newKeySet();
    private static final ThreadLocal<Object> sPendingRenderTarget = new ThreadLocal<>(), sPendingFontDescriptor = new ThreadLocal<>();
    private static volatile boolean isBundledSeeded;

    // Bound at patch time via returnEarly(String); keep exact names & signatures.
    private static String getBoundRenderTargetEnumMethod() { return "b"; }
    private static String getBoundFontNameField() { return "a"; }
    private static String getBoundFontWeightField() { return "b"; }
    private static String getBoundFontItalicField() { return "c"; }

    private static volatile Class<?> sCachedTargetClass, sCachedFontDescClass;
    private static volatile Method sTargetEnumMethod;
    private static volatile Field sFontNameField, sFontWeightField, sFontItalicField;

    private StoryFontResolver() {}

    private static Context resolveCtx(Context ctx) {
        return ctx != null ? ctx : (Utils.getContext() != null ? Utils.getContext() : Utils.getActivity());
    }

    private static boolean validFile(File f) { return f != null && f.exists() && f.length() > 1000; }

    public static void applyMemoryCardFonts(View container) { applyMemoryCardFonts((Object) container); }

    public static void applyMemoryCardFonts(Object containerOrHolder) {
        if (containerOrHolder == null) return;
        try {
            if (containerOrHolder instanceof View) { applyFontsRecursively((View) containerOrHolder); return; }
            for (Class<?> c = containerOrHolder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) if (View.class.isAssignableFrom(f.getType())) try {
                    f.setAccessible(true);
                    Object val = f.get(containerOrHolder);
                    if (val instanceof View) applyFontsRecursively((View) val);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) { Logger.printDebug(() -> TAG + ": applyMemoryCardFonts error: " + t.getMessage()); }
    }

    private static void applyFontsRecursively(View v) {
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            Typeface cur = tv.getTypeface();
            boolean bold = (cur != null && cur.isBold()) || tv.getTextSize() >= 36.0f;
            Typeface tf = getOrLoadTypeface(tv.getContext(), bold ? GS_BOLD : GS_MED);
            if (tf != null) tv.setTypeface(tf);
        } else if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) applyFontsRecursively(vg.getChildAt(i));
        }
    }

    public static void setPendingRenderTarget(Object target) { sPendingRenderTarget.set(target); }
    public static void setPendingFontDescriptor(Object descriptor) { sPendingFontDescriptor.set(descriptor); }

    public static byte[] overridePendingFontBytes(byte[] cached) {
        Object target = sPendingRenderTarget.get(), descriptor = sPendingFontDescriptor.get();
        sPendingRenderTarget.remove(); sPendingFontDescriptor.remove();
        try {
            byte[] bytes = resolveFontBytesForTarget(null, descriptor, target);
            return bytes != null ? bytes : cached;
        } catch (Throwable t) { Logger.printException(() -> TAG + ": overridePendingFontBytes failure", t); return cached; }
    }

    private static boolean isGoogleSansFamily(String lower) {
        return lower.contains("google sans") || lower.contains("googlesans") || lower.contains("google-sans") || lower.contains("product sans");
    }

    private static String[] matchCatalog(String lower, boolean isItalic) {
        for (String[] entry : FONT_CATALOG) {
            if (!lower.contains(entry[0]) || ("italic".equals(entry[1]) && !isItalic) || ("regular".equals(entry[1]) && isItalic)) continue;
            return entry;
        }
        return null;
    }

    public static byte[] resolveFontBytesForTarget(Context context, Object bgwh, Object bgqv) {
        context = resolveCtx(context);
        boolean isThumb = false;
        if (bgqv != null) try {
            Class<?> tc = bgqv.getClass();
            if (sCachedTargetClass != tc || sTargetEnumMethod == null) {
                Method m = tc.getMethod(getBoundRenderTargetEnumMethod()); m.setAccessible(true);
                sTargetEnumMethod = m; sCachedTargetClass = tc;
            }
            Object targetEnum = sTargetEnumMethod.invoke(bgqv);
            isThumb = targetEnum != null && "THUMB".equals(targetEnum.toString());
        } catch (Throwable t) { Logger.printDebug(() -> TAG + ": resolveFontBytesForTarget error reading target: " + t.getMessage()); }

        File fontsDir = getFontsDir(context);
        if (context != null && !isBundledSeeded) { isBundledSeeded = true; ensureGoogleSans(context, fontsDir); }
        try {
            String fontName = null; int weight = 400; boolean isItalic = false;
            if (bgwh != null) {
                Class<?> dc = bgwh.getClass();
                if (sCachedFontDescClass != dc || sFontNameField == null) {
                    Field fn = dc.getField(getBoundFontNameField()), fw = dc.getField(getBoundFontWeightField()), fi = dc.getField(getBoundFontItalicField());
                    fn.setAccessible(true); fw.setAccessible(true); fi.setAccessible(true);
                    sFontNameField = fn; sFontWeightField = fw; sFontItalicField = fi; sCachedFontDescClass = dc;
                }
                fontName = (String) sFontNameField.get(bgwh); weight = sFontWeightField.getInt(bgwh); isItalic = sFontItalicField.getBoolean(bgwh);
            }
            String chosen = resolveTargetFilename(fontName, weight, isItalic, isThumb);
            byte[] direct = loadFontBytesFromCaches(context, fontsDir, chosen);
            if (direct != null) return direct;
            String[] cat = fontName != null ? matchCatalog(fontName.toLowerCase(Locale.ROOT), isItalic) : null;
            if (cat != null && chosen.equals(cat[2])) downloadFontAsync(new File(fontsDir, chosen), CDN + cat[3]);
            return loadFontBytesFromCaches(context, fontsDir, GS_BOLD);
        } catch (Throwable t) { Logger.printDebug(() -> TAG + ": resolveFontBytesForTarget error: " + t.getMessage()); return null; }
    }

    private static String resolveTargetFilename(String fontName, int weight, boolean isItalic, boolean isThumb) {
        if (fontName != null) {
            String lower = fontName.toLowerCase(Locale.ROOT);
            if (isGoogleSansFamily(lower)) {
                if (lower.contains("display")) return weight >= 600 ? "Google_Sans_Display_Bold.ttf" : "Google_Sans_Display_Regular.ttf";
                if (isThumb || weight >= 600) return GS_BOLD;
                return weight >= 500 ? GS_MED : GS_REG;
            }
            String[] cat = matchCatalog(lower, isItalic);
            if (cat != null) return cat[2];
            if (lower.contains("serif")) return isItalic ? "DM_Serif_Display_Italic.ttf" : "DM_Serif_Display_Regular.ttf";
        }
        return (isThumb || weight >= 600) ? GS_BOLD : GS_MED;
    }

    private static byte[] loadFontBytesFromCaches(Context context, File fontsDir, String filename) {
        byte[] cached = FONT_BYTES_CACHE.get(filename);
        if (cached != null) return cached;
        File file = new File(fontsDir, filename);
        if (validFile(file)) {
            byte[] bytes = readFileBytes(file);
            if (bytes != null && bytes.length > 0) { FONT_BYTES_CACHE.put(filename, bytes); return bytes; }
        }
        if (context != null) {
            try (InputStream is = context.getAssets().open("fonts/" + filename)) {
                byte[] asset = readStreamBytes(is);
                if (asset != null && asset.length > 1000) { ensureBundledFont(context, fontsDir, filename); FONT_BYTES_CACHE.put(filename, asset); return asset; }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    public static Typeface resolveFontResource(Context context, int resId, int style, Object fontCallback) {
        if (context == null || resId == 0) return null;
        try {
            if (!"font".equals(context.getResources().getResourceTypeName(resId))) return null;
            String entryName = context.getResources().getResourceEntryName(resId);
            String filename = resolveFilenameFromQuery(entryName.toLowerCase(Locale.ROOT), style);
            Typeface tf = getOrLoadTypeface(context, filename);
            if (tf != null) { notifyTypefaceCallback(fontCallback, null, tf); return tf; }
        } catch (Throwable t) { Logger.printInfo(() -> TAG + ": resolveFontResource error: " + t.getMessage()); }
        return null;
    }

    public static Typeface resolveFontRequest(Context context, List<?> fontRequests, int style,
                                              boolean isBlocking, int timeout, Handler handler, Object callback) {
        if (fontRequests == null || fontRequests.isEmpty()) return null;
        try {
            for (Object req : fontRequests) {
                String query = req != null ? extractQuery(req) : null;
                if (query == null) continue;
                String lower = query.toLowerCase(Locale.ROOT);
                if (lower.contains("google sans") || lower.contains("googlesans") || lower.contains("google-sans")) {
                    Typeface tf = getOrLoadTypeface(context, resolveFilenameFromQuery(lower, style));
                    if (tf != null) { notifyTypefaceCallback(callback, handler, tf); return tf; }
                }
            }
        } catch (Throwable t) { Logger.printInfo(() -> TAG + ": resolveFontRequest error: " + t.getMessage()); }
        return null;
    }

    public static Typeface resolveTypeface(String familyName, int style) {
        if (familyName != null && isGoogleSansFamily(familyName.toLowerCase(Locale.ROOT))) {
            Typeface tf = getOrLoadTypeface(null, resolveFilenameFromQuery(familyName.toLowerCase(Locale.ROOT), style));
            if (tf != null) return tf;
        }
        try { return Typeface.create(familyName, style); } catch (Throwable t) { return null; }
    }

    public static Typeface resolveTypeface(Typeface family, int style) {
        try { return Typeface.create(family, style); } catch (Throwable t) { return family; }
    }

    public static String resolveFilenameFromQuery(String queryLower, int style) {
        if (queryLower == null) return GS_MED;
        boolean bold = queryLower.contains("bold") || queryLower.contains("700") || queryLower.contains("800") || queryLower.contains("900") || style == 1 || style == 3;
        if (queryLower.contains("display")) return bold ? "Google_Sans_Display_Bold.ttf" : "Google_Sans_Display_Regular.ttf";
        if (bold) return GS_BOLD;
        if (queryLower.contains("medium") || queryLower.contains("500") || queryLower.contains("600")) return GS_MED;
        if ((queryLower.contains("google_sans") || queryLower.contains("google-sans") || queryLower.contains("googlesans")) && !queryLower.contains("regular")) return GS_BOLD;
        return GS_REG;
    }

    private static String extractQuery(Object req) {
        for (String name : new String[]{"c", "f"}) try { Object val = req.getClass().getField(name).get(req); if (val instanceof String) return (String) val; } catch (Throwable ignored) {}
        try {
            for (Field f : req.getClass().getDeclaredFields()) if (f.getType().equals(String.class)) {
                f.setAccessible(true);
                String s = (String) f.get(req);
                if (s != null && (s.contains("Google Sans") || s.contains("google-sans"))) return s;
            }
        } catch (Throwable ignored) {}
        return req.toString();
    }

    private static Typeface getOrLoadTypeface(Context context, String filename) {
        Typeface cached = TYPEFACE_CACHE.get(filename);
        if (cached != null) return cached;
        File fontsDir = getFontsDir(context), file = new File(fontsDir, filename);
        if (!validFile(file)) {
            ensureBundledFont(context, fontsDir, filename);
            ensureFontsAsync(resolveCtx(context));
            if (!validFile(file)) {
                File boldFile = new File(fontsDir, GS_BOLD);
                if (validFile(boldFile)) try {
                    Typeface fallback = Typeface.createFromFile(boldFile);
                    if (fallback != null) { TYPEFACE_CACHE.put(GS_BOLD, fallback); return fallback; }
                } catch (Throwable ignored) {}
                return null;
            }
        }
        try {
            Typeface tf = Typeface.createFromFile(file);
            if (tf != null) TYPEFACE_CACHE.put(filename, tf);
            return tf;
        } catch (Throwable t) { Logger.printInfo(() -> TAG + ": Failed creating Typeface from " + file.getAbsolutePath() + ": " + t.getMessage()); return null; }
    }

    private static void notifyTypefaceCallback(Object callback, Handler handler, Typeface typeface) {
        if (callback == null || typeface == null) return;
        Runnable task = () -> {
            try {
                for (Class<?> clz = callback.getClass(); clz != null && clz != Object.class; clz = clz.getSuperclass()) {
                    for (Method m : clz.getDeclaredMethods()) {
                        Class<?>[] params = m.getParameterTypes();
                        if (params.length == 1 && params[0].equals(Typeface.class)) { m.setAccessible(true); m.invoke(callback, typeface); return; }
                    }
                }
            } catch (Throwable t) { Logger.printInfo(() -> TAG + ": notifyCallback error: " + t.getMessage()); }
        };
        if (handler != null) handler.post(task); else task.run();
    }

    public static void notifyCallback(Object callback, Handler handler, Typeface typeface) { notifyTypefaceCallback(callback, handler, typeface); }

    public static Uri resolveFontUri(String query) {
        Context context = resolveCtx(null);
        boolean isSerif = query != null && query.toLowerCase(Locale.ROOT).contains("serif");
        if (context == null) return Uri.parse(isSerif ? SYSTEM_FALLBACK_NOTO_SERIF : SYSTEM_FALLBACK_ROBOTO);
        File fontsDir = getFontsDir(context);
        if (!isBundledSeeded) { isBundledSeeded = true; ensureGoogleSans(context, fontsDir); }
        if (query == null || query.isEmpty()) return Uri.parse(SYSTEM_FALLBACK_ROBOTO);

        String lower = query.toLowerCase(Locale.ROOT);
        boolean isItalic = lower.contains("italic") || lower.contains("italic=1") || lower.contains("i=1");
        if (isGoogleSansFamily(lower)) {
            for (String candidate : new String[]{resolveFilenameFromQuery(lower, 0), GS_BOLD, GS_MED}) {
                File f = new File(fontsDir, candidate);
                if (!validFile(f)) ensureBundledFont(context, fontsDir, candidate);
                if (validFile(f)) return Uri.fromFile(f);
            }
            return Uri.parse(SYSTEM_FALLBACK_ROBOTO);
        }
        String[] cat = matchCatalog(lower, isItalic);
        if (cat != null) {
            File f = new File(fontsDir, cat[2]);
            if (validFile(f)) return Uri.fromFile(f);
            downloadFontAsync(f, CDN + cat[3]);
            return Uri.parse(isSerif ? SYSTEM_FALLBACK_NOTO_SERIF : SYSTEM_FALLBACK_ROBOTO);
        }
        if (isSerif) {
            File dm = new File(fontsDir, isItalic ? "DM_Serif_Display_Italic.ttf" : "DM_Serif_Display_Regular.ttf");
            if (validFile(dm)) return Uri.fromFile(dm);
            return Uri.parse(SYSTEM_FALLBACK_NOTO_SERIF);
        }
        return Uri.parse(SYSTEM_FALLBACK_ROBOTO);
    }

    public static byte[] readFontBytes(Uri uri) {
        if (uri != null) {
            String scheme = uri.getScheme();
            if ("file".equalsIgnoreCase(scheme) && uri.getPath() != null) {
                byte[] data = readFileBytes(new File(uri.getPath()));
                if (data != null && data.length > 0) return data;
            } else if ("content".equalsIgnoreCase(scheme) && Utils.getContext() != null) {
                try (InputStream is = Utils.getContext().getContentResolver().openInputStream(uri)) {
                    byte[] data = is != null ? readStreamBytes(is) : null;
                    if (data != null && data.length > 0) return data;
                } catch (Throwable ignored) {}
            }
        }
        byte[] fb = readFileBytes(new File("/system/fonts/Roboto-Regular.ttf"));
        return fb != null ? fb : new byte[0];
    }

    public static void ensureFontsAsync(Context context) {
        if (context == null || isBundledSeeded) return;
        isBundledSeeded = true;
        new Thread(() -> {
            try { ensureGoogleSans(context, getFontsDir(context)); }
            catch (Throwable t) { Logger.printInfo(() -> TAG + ": ensureFontsAsync failed: " + t.getMessage()); }
        }, "StoryFontUnpacker").start();
    }

    private static void ensureGoogleSans(Context context, File fontsDir) {
        for (String fn : new String[]{GS_BOLD, GS_MED, GS_REG}) ensureBundledFont(context, fontsDir, fn);
    }

    private static void ensureBundledFont(Context context, File fontsDir, String filename) {
        context = resolveCtx(context);
        if (context == null || filename == null) return;
        File dest = new File(fontsDir, filename);
        if (validFile(dest)) return;
        try (InputStream is = context.getAssets().open("fonts/" + filename); FileOutputStream fos = new FileOutputStream(dest)) {
            byte[] buf = new byte[8192]; int len;
            while ((len = is.read(buf)) != -1) fos.write(buf, 0, len);
            dest.setReadable(true, false);
        } catch (Throwable ignored) {}
    }

    private static void downloadFontAsync(File dest, String url) {
        if (dest == null || url == null || !IN_FLIGHT_DOWNLOADS.add(dest.getName())) return;
        new Thread(() -> {
            try { CdnAssetDownloader.download(url, dest); } finally { IN_FLIGHT_DOWNLOADS.remove(dest.getName()); }
        }, "FontDownloader-" + dest.getName()).start();
    }

    private static File getFontsDir(Context context) {
        context = resolveCtx(context);
        if (context != null) {
            File dir = new File(context.getFilesDir(), FONTS_SUBDIR);
            if (!dir.exists()) dir.mkdirs();
            return dir;
        }
        File fallback = new File("/data/data/app.morphe.android.apps.photos/files/fonts");
        return fallback.exists() ? fallback : new File("/data/data/com.google.android.apps.photos/files/fonts");
    }

    private static byte[] readFileBytes(File file) {
        if (file == null || !file.exists() || !file.canRead()) return null;
        try (FileInputStream fis = new FileInputStream(file)) { return readStreamBytes(fis); } catch (Throwable ignored) { return null; }
    }

    private static byte[] readStreamBytes(InputStream is) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192]; int len;
            while ((len = is.read(buf)) != -1) baos.write(buf, 0, len);
            return baos.toByteArray();
        } catch (Throwable ignored) { return null; }
    }
}
