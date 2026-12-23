package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Typeface;

import java.util.HashMap;
import java.util.Map;

/**
 * Bundled Harpy font faces (Comfortaa, OpenSans, NotoSans, plus System fallback),
 * loaded lazily with preference-driven display and body family selection.
 */
final class Fonts {

    static final String FAMILY_COMFORTAA = "Comfortaa";
    static final String FAMILY_OPEN_SANS = "OpenSans";
    static final String FAMILY_NOTO_SANS = "NotoSans";
    static final String FAMILY_SYSTEM = "System";

    static final String[] FAMILIES = {
            FAMILY_COMFORTAA,
            FAMILY_OPEN_SANS,
            FAMILY_NOTO_SANS,
            FAMILY_SYSTEM,
    };

    private static final Map<String, Typeface> CACHE = new HashMap<>();
    private static volatile String bodyFamily = FAMILY_OPEN_SANS;
    private static volatile String displayFamily = FAMILY_COMFORTAA;

    private Fonts() {
    }

    static void setFamilies(String body, String display) {
        bodyFamily = isKnownFamily(body) ? body : FAMILY_OPEN_SANS;
        displayFamily = isKnownFamily(display) ? display : FAMILY_COMFORTAA;
    }

    static String getBodyFamily() {
        return bodyFamily;
    }

    static String getDisplayFamily() {
        return displayFamily;
    }

    private static boolean isKnownFamily(String family) {
        if (family == null) return false;
        for (String known : FAMILIES) {
            if (known.equals(family)) return true;
        }
        return false;
    }

    static Typeface comfortaa(Context context, boolean bold) {
        return forFamily(context, displayFamily, bold, false);
    }

    static Typeface comfortaaLight(Context context) {
        return forFamily(context, displayFamily, false, true);
    }

    static Typeface openSans(Context context, boolean bold) {
        return forFamily(context, bodyFamily, bold, false);
    }

    /** Resolves a specific font family for previews or active display/body roles. */
    static Typeface forFamily(Context context, String family, boolean bold, boolean light) {
        if (FAMILY_SYSTEM.equals(family)) {
            return bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
        }
        if (FAMILY_NOTO_SANS.equals(family)) {
            return load(context, bold
                    ? "harpy_fonts/NotoSans-Bold.ttf"
                    : "harpy_fonts/NotoSans-Regular.ttf", bold);
        }
        if (FAMILY_OPEN_SANS.equals(family)) {
            if (bold) return load(context, "harpy_fonts/OpenSans-Bold.ttf", true);
            if (light) return load(context, "harpy_fonts/OpenSans-Light.ttf", false);
            return load(context, "harpy_fonts/OpenSans-Regular.ttf", false);
        }
        // Default: Comfortaa.
        if (bold) return load(context, "harpy_fonts/Comfortaa-Bold.ttf", true);
        if (light) return load(context, "harpy_fonts/Comfortaa-Light.ttf", false);
        return load(context, "harpy_fonts/Comfortaa-Regular.ttf", false);
    }

    private static synchronized Typeface load(Context context, String path, boolean bold) {
        if (context == null) return bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
        Typeface cached = CACHE.get(path);
        if (cached != null) return cached;
        Typeface typeface;
        try {
            typeface = Typeface.createFromAsset(context.getAssets(), path);
        } catch (Throwable ignored) {
            typeface = bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
        }
        if (typeface == null) typeface = bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT;
        CACHE.put(path, typeface);
        return typeface;
    }
}
