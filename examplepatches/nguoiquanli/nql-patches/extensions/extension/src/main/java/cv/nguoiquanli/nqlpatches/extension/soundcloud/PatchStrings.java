package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;
import android.content.res.Resources;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Resolves localized patch UI strings from Android resources (values-ru, values-vi, values-ja, ...)
 * while keeping English defaults directly in Java code and caching lookups per active locale.
 */
public final class PatchStrings {

    private static volatile Context fallbackAppContext;
    private static final Object CACHE_LOCK = new Object();
    private static final Map<String, String> CACHE = new HashMap<>();
    private static String cachedLang = "";

    private PatchStrings() {
    }

    public static void init(Context context) {
        if (context != null) {
            fallbackAppContext = context.getApplicationContext();
        }
    }

    public static Context resolveContext(Context context) {
        if (context != null) return context;
        Context app = fallbackAppContext;
        if (app != null) return app;
        try {
            Object current = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (current instanceof Context) {
                fallbackAppContext = (Context) current;
                return fallbackAppContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static Locale getActiveLocale(Context context) {
        Context ctx = resolveContext(context);
        if (ctx != null) {
            try {
                Locale loc = ctx.getResources().getConfiguration().getLocales().get(0);
                if (loc != null) return loc;
            } catch (Throwable ignored) {
            }
        }
        return Locale.getDefault();
    }

    public static String getLanguage(Context context) {
        Locale loc = getActiveLocale(context);
        String lang = loc != null ? loc.getLanguage() : "en";
        return lang != null ? lang.toLowerCase(Locale.ROOT) : "en";
    }

    public static String get(Context context, String resName, String englishDefault) {
        String lang = getLanguage(context);
        if ("en".equals(lang)) {
            return englishDefault;
        }
        if (resName == null || resName.isEmpty()) {
            return englishDefault;
        }

        synchronized (CACHE_LOCK) {
            if (!lang.equals(cachedLang)) {
                CACHE.clear();
                cachedLang = lang;
            } else {
                String hit = CACHE.get(resName);
                if (hit != null) return hit;
            }
        }

        String resolved = englishDefault;
        Context ctx = resolveContext(context);
        if (ctx != null) {
            try {
                Resources res = ctx.getResources();
                int id = res.getIdentifier(resName, "string", ctx.getPackageName());
                if (id != 0) {
                    String val = res.getString(id);
                    if (val != null && !val.isEmpty()) {
                        resolved = val;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        synchronized (CACHE_LOCK) {
            if (lang.equals(cachedLang)) {
                CACHE.put(resName, resolved);
            }
        }
        return resolved;
    }

    public static String fmt(Context context, String resName, String englishFormat, Object... args) {
        String pattern = get(context, resName, englishFormat);
        Locale loc = getActiveLocale(context);
        try {
            return String.format(loc != null ? loc : Locale.ROOT, pattern, args);
        } catch (Throwable ignored) {
            try {
                return String.format(Locale.ROOT, englishFormat, args);
            } catch (Throwable ignored2) {
                return englishFormat;
            }
        }
    }
}