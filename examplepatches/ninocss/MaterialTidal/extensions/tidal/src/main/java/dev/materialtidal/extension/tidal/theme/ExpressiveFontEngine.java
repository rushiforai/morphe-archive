package dev.materialtidal.extension.tidal.theme;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.fonts.Font;
import android.graphics.fonts.FontFamily;
import android.graphics.fonts.FontStyle;
import android.os.Build;
import android.util.SparseArray;
import android.widget.TextView;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Pure Android SDK font override engine for the {@code Custom & system font} patch.
 *
 * <p>Intercepts Jetpack Compose {@code FontFamilyResolverImpl}, AndroidX
 * {@code ResourcesCompat.loadFont}, and {@code AppCompatTextHelper.updateTypefaceAndStyle}
 * to swap TIDAL's bundled Nationale typography for the bundled Google Sans Rounded variable font,
 * the system font, Roboto sans-serif, serif, monospace, or a user-provided {@code .ttf}/{@code .otf} file.
 *
 * <p>The {@code native*} methods below are replaced with Compose bytecode in
 * {@code CustomFontPatch.kt} so zero Compose/AndroidX classes leak into {@code tidal.mpe}.
 */
@SuppressWarnings("unused")
public final class ExpressiveFontEngine {

    public static final String BUNDLED_ROUNDED_ASSET_PATH = "fonts/google_sans_rounded.ttf";
    private static final int GOOGLE_SANS_GRADE = 25;

    private static final int TAG_APPLIED_FONT_KEY = 0x7A4D54F1;

    private static final Object LOCK = new Object();
    private static final SparseArray<String> RES_NAME_CACHE = new SparseArray<>();
    private static final Map<String, Typeface> TYPEFACE_CACHE = new HashMap<>();
    private static final Map<String, Object> COMPOSE_CUSTOM_FAMILY_CACHE = new HashMap<>();
    private static final SparseArray<Object> COMPOSE_ROUNDED_FAMILY_CACHE = new SparseArray<>();
    private static final Map<String, Typeface> CUSTOM_BASE_CACHE = new HashMap<>();

    private static volatile AssetManager cachedAssets;
    private static volatile Field helperViewField;
    private static volatile Field helperTypefaceField;
    private static volatile Field helperWeightField;
    private static volatile Field helperStyleField;
    private static volatile boolean helperFieldsResolved;

    private ExpressiveFontEngine() {
    }

    // ---- Native Compose FontFamily Stubs (replaced by CustomFontPatch.kt) ----

    private static Object nativeGetComposeDefault() {
        return null;
    }

    private static Object nativeGetComposeSansSerif() {
        return null;
    }

    private static Object nativeGetComposeSerif() {
        return null;
    }

    private static Object nativeGetComposeMonospace() {
        return null;
    }

    private static Object nativeCreateComposeFontFamily(Typeface typeface) {
        return null;
    }

    private static int nativeGetComposeFontWeight(Object fontWeight) {
        return 400;
    }

    // ---- Asset Resolution ----

    private static void captureAssets(Resources res) {
        if (cachedAssets != null || res == null) {
            return;
        }
        try {
            AssetManager am = res.getAssets();
            if (am != null) {
                cachedAssets = am;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void captureAssets(Context ctx) {
        if (cachedAssets != null || ctx == null) {
            return;
        }
        try {
            AssetManager am = ctx.getAssets();
            if (am != null) {
                cachedAssets = am;
            }
        } catch (Throwable ignored) {
        }
    }

    private static AssetManager resolveAssets() {
        AssetManager am = cachedAssets;
        if (am != null) {
            return am;
        }
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Method currentApp = at.getDeclaredMethod("currentApplication");
            Object app = currentApp.invoke(null);
            if (app instanceof Context) {
                am = ((Context) app).getAssets();
                if (am != null) {
                    cachedAssets = am;
                    return am;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Typeface loadBundledRoundedTypeface(int clampedWeight, boolean italic) {
        AssetManager am = resolveAssets();
        if (am == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                String variation = italic
                        ? ("'wght' " + clampedWeight + ", 'GRAD' " + GOOGLE_SANS_GRADE + ", 'slnt' -10")
                        : ("'wght' " + clampedWeight + ", 'GRAD' " + GOOGLE_SANS_GRADE);
                Font font = new Font.Builder(am, BUNDLED_ROUNDED_ASSET_PATH)
                        .setWeight(clampedWeight)
                        .setSlant(italic ? FontStyle.FONT_SLANT_ITALIC : FontStyle.FONT_SLANT_UPRIGHT)
                        .setFontVariationSettings(variation)
                        .build();
                FontFamily family = new FontFamily.Builder(font).build();
                Typeface tf = new Typeface.CustomFallbackBuilder(family)
                        .setSystemFallback("sans-serif")
                        .build();
                if (tf != null) {
                    return tf;
                }
            } catch (Throwable ignored) {
            }
        }
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                String variation = italic
                        ? ("'wght' " + clampedWeight + ", 'GRAD' " + GOOGLE_SANS_GRADE + ", 'slnt' -10")
                        : ("'wght' " + clampedWeight + ", 'GRAD' " + GOOGLE_SANS_GRADE);
                Typeface tf = new Typeface.Builder(am, BUNDLED_ROUNDED_ASSET_PATH)
                        .setWeight(clampedWeight)
                        .setItalic(italic)
                        .setFontVariationSettings(variation)
                        .build();
                if (tf != null) {
                    return tf;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            Typeface base = Typeface.createFromAsset(am, BUNDLED_ROUNDED_ASSET_PATH);
            if (base != null) {
                if (Build.VERSION.SDK_INT >= 28) {
                    return Typeface.create(base, clampedWeight, italic);
                }
                int style = (clampedWeight >= 600 ? Typeface.BOLD : Typeface.NORMAL) | (italic ? Typeface.ITALIC : 0);
                return Typeface.create(base, style);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // ---- Public Status & Resolution Helpers ----

    public static boolean isOverrideActive() {
        return MaterialYouConfig.isCustomFontPatchInstalled()
                && MaterialYouConfig.getFontFamily() != MaterialYouConfig.FONT_TIDAL_DEFAULT;
    }

    public static boolean isCustomFontPathValid(String path) {
        if (path == null) {
            return false;
        }
        String trimmed = path.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        try {
            File f = new File(trimmed);
            return f.isFile() && f.canRead();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Typeface loadCustomBaseTypeface(String path) {
        if (path == null) {
            return null;
        }
        String trimmed = path.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        synchronized (LOCK) {
            if (CUSTOM_BASE_CACHE.containsKey(trimmed)) {
                return CUSTOM_BASE_CACHE.get(trimmed);
            }
        }
        Typeface loaded = null;
        try {
            File f = new File(trimmed);
            if (f.isFile() && f.canRead()) {
                loaded = Typeface.createFromFile(f);
            }
        } catch (Throwable ignored) {
            loaded = null;
        }
        synchronized (LOCK) {
            CUSTOM_BASE_CACHE.put(trimmed, loaded);
        }
        return loaded;
    }

    public static void clearCaches() {
        synchronized (LOCK) {
            TYPEFACE_CACHE.clear();
            COMPOSE_CUSTOM_FAMILY_CACHE.clear();
            COMPOSE_ROUNDED_FAMILY_CACHE.clear();
            CUSTOM_BASE_CACHE.clear();
        }
    }

    public static Typeface resolveTypeface(int weight, boolean italic) {
        int mode = MaterialYouConfig.getFontFamily();
        if (mode == MaterialYouConfig.FONT_TIDAL_DEFAULT || !MaterialYouConfig.isCustomFontPatchInstalled()) {
            int style = (weight >= 600 ? Typeface.BOLD : Typeface.NORMAL) | (italic ? Typeface.ITALIC : 0);
            return Typeface.create(Typeface.DEFAULT, style);
        }
        String path = (mode == MaterialYouConfig.FONT_CUSTOM_FILE)
                ? MaterialYouConfig.getCustomFontPath()
                : "";
        if (path == null) {
            path = "";
        }
        int clampedWeight = Math.max(100, Math.min(900, ((weight + 50) / 100) * 100));
        String key = mode + "|" + clampedWeight + "|" + (italic ? 1 : 0) + "|" + path;
        synchronized (LOCK) {
            Typeface cached = TYPEFACE_CACHE.get(key);
            if (cached != null) {
                return cached;
            }
        }

        Typeface created = null;
        if (mode == MaterialYouConfig.FONT_GOOGLE_SANS_ROUNDED) {
            created = loadBundledRoundedTypeface(clampedWeight, italic);
        }
        if (created == null) {
            Typeface base = resolveBaseTypeface(mode, path);
            if (Build.VERSION.SDK_INT >= 28) {
                created = Typeface.create(base, clampedWeight, italic);
            } else {
                int style = (clampedWeight >= 600 ? Typeface.BOLD : Typeface.NORMAL) | (italic ? Typeface.ITALIC : 0);
                created = Typeface.create(base, style);
            }
            if (created == null) {
                created = base;
            }
        }
        synchronized (LOCK) {
            TYPEFACE_CACHE.put(key, created);
        }
        return created;
    }

    private static Typeface resolveBaseTypeface(int mode, String customPath) {
        switch (mode) {
            case MaterialYouConfig.FONT_GOOGLE_SANS_ROUNDED:
            case MaterialYouConfig.FONT_SYSTEM:
                return Typeface.DEFAULT;
            case MaterialYouConfig.FONT_SANS_SERIF:
                return Typeface.SANS_SERIF;
            case MaterialYouConfig.FONT_SERIF:
                return Typeface.SERIF;
            case MaterialYouConfig.FONT_MONOSPACE:
                return Typeface.MONOSPACE;
            case MaterialYouConfig.FONT_CUSTOM_FILE: {
                Typeface custom = loadCustomBaseTypeface(customPath);
                return custom != null ? custom : Typeface.DEFAULT;
            }
            default:
                return Typeface.DEFAULT;
        }
    }

    // ---- Hook 1: Jetpack Compose FontFamilyResolverImpl.resolve-DPcqOEQ ----

    public static Object interceptComposeFontFamily(Object fontFamily) {
        return interceptComposeFontFamily(fontFamily, null, 0);
    }

    public static Object interceptComposeFontFamily(Object fontFamily, Object fontWeight, int fontStyle) {
        if (!isOverrideActive()) {
            return fontFamily;
        }
        try {
            int mode = MaterialYouConfig.getFontFamily();
            if (MaterialYouConfig.isFontPreserveMonospace()
                    && mode != MaterialYouConfig.FONT_MONOSPACE
                    && fontFamily != null) {
                Object mono = nativeGetComposeMonospace();
                if (mono != null && fontFamily.equals(mono)) {
                    return fontFamily;
                }
            }

            Object replacement = null;
            switch (mode) {
                case MaterialYouConfig.FONT_GOOGLE_SANS_ROUNDED: {
                    int rawWeight = (fontWeight != null) ? nativeGetComposeFontWeight(fontWeight) : 400;
                    int clampedWeight = Math.max(100, Math.min(900, ((rawWeight + 50) / 100) * 100));
                    boolean italic = fontStyle != 0;
                    int cacheKey = clampedWeight + (italic ? 1000 : 0);
                    synchronized (LOCK) {
                        replacement = COMPOSE_ROUNDED_FAMILY_CACHE.get(cacheKey);
                    }
                    if (replacement == null) {
                        Typeface tf = loadBundledRoundedTypeface(clampedWeight, italic);
                        if (tf != null) {
                            replacement = nativeCreateComposeFontFamily(tf);
                            if (replacement != null) {
                                synchronized (LOCK) {
                                    COMPOSE_ROUNDED_FAMILY_CACHE.put(cacheKey, replacement);
                                }
                            }
                        }
                    }
                    if (replacement == null) {
                        replacement = nativeGetComposeDefault();
                    }
                    break;
                }
                case MaterialYouConfig.FONT_SYSTEM:
                    replacement = nativeGetComposeDefault();
                    break;
                case MaterialYouConfig.FONT_SANS_SERIF:
                    replacement = nativeGetComposeSansSerif();
                    break;
                case MaterialYouConfig.FONT_SERIF:
                    replacement = nativeGetComposeSerif();
                    break;
                case MaterialYouConfig.FONT_MONOSPACE:
                    replacement = nativeGetComposeMonospace();
                    break;
                case MaterialYouConfig.FONT_CUSTOM_FILE: {
                    String path = MaterialYouConfig.getCustomFontPath();
                    if (path == null) {
                        path = "";
                    }
                    synchronized (LOCK) {
                        replacement = COMPOSE_CUSTOM_FAMILY_CACHE.get(path);
                    }
                    if (replacement == null) {
                        Typeface customBase = loadCustomBaseTypeface(path);
                        if (customBase != null) {
                            replacement = nativeCreateComposeFontFamily(customBase);
                            if (replacement != null) {
                                synchronized (LOCK) {
                                    COMPOSE_CUSTOM_FAMILY_CACHE.put(path, replacement);
                                }
                            }
                        }
                    }
                    if (replacement == null) {
                        replacement = nativeGetComposeDefault();
                    }
                    break;
                }
                default:
                    return fontFamily;
            }
            return replacement != null ? replacement : fontFamily;
        } catch (Throwable ignored) {
            return fontFamily;
        }
    }

    // ---- Hook 2: AndroidX ResourcesCompat.loadFont ----

    public static Typeface interceptResourceFont(Resources res, int id, int style) {
        captureAssets(res);
        if (!isOverrideActive() || res == null || id == 0) {
            return null;
        }
        try {
            String name = getResourceEntryNameCached(res, id);
            if (name != null) {
                String lower = name.toLowerCase(Locale.ROOT);
                // Never override icon or emoji fonts (e.g. fontawesome-webfont.ttf)
                if (lower.contains("fontawesome") || lower.contains("icon") || lower.contains("emoji")) {
                    return null;
                }
                int mode = MaterialYouConfig.getFontFamily();
                if (MaterialYouConfig.isFontPreserveMonospace()
                        && mode != MaterialYouConfig.FONT_MONOSPACE
                        && lower.contains("mono")) {
                    return null;
                }
                int weight = inferWeightFromName(lower, style);
                boolean italic = lower.contains("italic") || (style & Typeface.ITALIC) != 0;
                return resolveTypeface(weight, italic);
            }
            int weight = (style & Typeface.BOLD) != 0 ? 700 : 400;
            boolean italic = (style & Typeface.ITALIC) != 0;
            return resolveTypeface(weight, italic);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String getResourceEntryNameCached(Resources res, int id) {
        synchronized (LOCK) {
            String cached = RES_NAME_CACHE.get(id);
            if (cached != null) {
                return cached;
            }
        }
        String entry = null;
        try {
            entry = res.getResourceEntryName(id);
        } catch (Throwable ignored) {
        }
        if (entry != null) {
            synchronized (LOCK) {
                RES_NAME_CACHE.put(id, entry);
            }
        }
        return entry;
    }

    private static int inferWeightFromName(String lower, int style) {
        if (lower.contains("black") || lower.contains("heavy")) {
            return 900;
        }
        if (lower.contains("extrabold") || lower.contains("extra_bold")) {
            return 800;
        }
        if (lower.contains("semibold") || lower.contains("semi_bold")
                || lower.contains("demibold") || lower.contains("demi_bold")) {
            return 600;
        }
        if (lower.contains("bold")) {
            return 700;
        }
        if (lower.contains("medium")) {
            return 500;
        }
        if (lower.contains("extralight") || lower.contains("extra_light")) {
            return 200;
        }
        if (lower.contains("thin")) {
            return 200;
        }
        if (lower.contains("light")) {
            return 300;
        }
        return (style & Typeface.BOLD) != 0 ? 700 : 400;
    }

    // ---- Hook 3: AppCompatTextHelper.updateTypefaceAndStyle ----

    public static void onAppCompatTextHelperUpdated(Object helper) {
        if (!isOverrideActive() || helper == null) {
            return;
        }
        try {
            ensureHelperFields(helper.getClass());
            if (helperViewField == null) {
                return;
            }
            Object viewObj = helperViewField.get(helper);
            if (!(viewObj instanceof TextView)) {
                return;
            }
            TextView tv = (TextView) viewObj;
            captureAssets(tv.getContext());
            Typeface curTf = (helperTypefaceField != null)
                    ? (Typeface) helperTypefaceField.get(helper)
                    : tv.getTypeface();
            int mode = MaterialYouConfig.getFontFamily();
            if (MaterialYouConfig.isFontPreserveMonospace()
                    && mode != MaterialYouConfig.FONT_MONOSPACE
                    && curTf != null
                    && curTf.equals(Typeface.MONOSPACE)) {
                return;
            }

            int style = (helperStyleField != null) ? helperStyleField.getInt(helper) : 0;
            int explicitWeight = (helperWeightField != null) ? helperWeightField.getInt(helper) : -1;
            int weight;
            if (explicitWeight > 0) {
                weight = explicitWeight;
            } else if (Build.VERSION.SDK_INT >= 28 && curTf != null) {
                weight = curTf.getWeight();
            } else if (curTf != null && curTf.isBold()) {
                weight = 700;
            } else {
                weight = (style & Typeface.BOLD) != 0 ? 700 : 400;
            }
            boolean italic = (curTf != null && curTf.isItalic()) || (style & Typeface.ITALIC) != 0;

            Typeface resolved = resolveTypeface(weight, italic);
            if (helperTypefaceField != null) {
                helperTypefaceField.set(helper, resolved);
            }
            tv.setTypeface(resolved);
        } catch (Throwable ignored) {
        }
    }

    private static void ensureHelperFields(Class<?> cls) {
        if (helperFieldsResolved) {
            return;
        }
        helperFieldsResolved = true;
        helperViewField = findField(cls, "mView");
        helperTypefaceField = findField(cls, "mFontTypeface");
        helperWeightField = findField(cls, "mFontWeight");
        helperStyleField = findField(cls, "mStyle");
    }

    private static Field findField(Class<?> cls, String name) {
        Class<?> c = cls;
        while (c != null && c != Object.class) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    // ---- Hook 4: Direct TextView Helper (called by extension stylers) ----

    public static void applyToTextView(TextView tv) {
        if (tv == null) {
            return;
        }
        captureAssets(tv.getContext());
        if (!isOverrideActive()) {
            return;
        }
        try {
            int mode = MaterialYouConfig.getFontFamily();
            String path = (mode == MaterialYouConfig.FONT_CUSTOM_FILE)
                    ? MaterialYouConfig.getCustomFontPath()
                    : "";
            int sig = mode * 31 + (path != null ? path.hashCode() : 0)
                    + (MaterialYouConfig.isFontPreserveMonospace() ? 7 : 0);
            Object prev = tv.getTag(TAG_APPLIED_FONT_KEY);
            if (prev instanceof Integer && ((Integer) prev) == sig) {
                return;
            }
            Typeface cur = tv.getTypeface();
            if (MaterialYouConfig.isFontPreserveMonospace()
                    && mode != MaterialYouConfig.FONT_MONOSPACE
                    && cur != null
                    && cur.equals(Typeface.MONOSPACE)) {
                tv.setTag(TAG_APPLIED_FONT_KEY, sig);
                return;
            }
            int weight;
            if (Build.VERSION.SDK_INT >= 28 && cur != null) {
                weight = cur.getWeight();
            } else {
                weight = (cur != null && cur.isBold()) ? 700 : 400;
            }
            boolean italic = cur != null && cur.isItalic();
            tv.setTypeface(resolveTypeface(weight, italic));
            tv.setTag(TAG_APPLIED_FONT_KEY, sig);
        } catch (Throwable ignored) {
        }
    }
}
