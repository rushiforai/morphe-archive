package app.bin0culars.extension.reddit;

import android.R;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;
import android.util.TypedValue;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.HashMap;
import java.util.Map;

public final class DynamicColorsPatch {

    private static final int[] ACCENT_RAMP = {
        0xFFF7F8FD, 0xFFEEF0FB, 0xFFE6E9FB, 0xFFDCE2FB,
        0xFFB8C5FC, 0xFF90A9FD, 0xFF648EFC, 0xFF1870F4,
        0xFF115BCA, 0xFF0A449B, 0xFF0A2F6C, 0xFF0A1A3F,
        0xFF07102B
    };

    private static final int[] NEUTRAL_RAMP = {
        0xFFF6F8F9, 0xFFEEF1F3, 0xFFE5EBEE, 0xFFDBE4E9,
        0xFFC9D7DE, 0xFFB7CAD4, 0xFFA4BDCA, 0xFF97AFBC,
        0xFF8BA2AD, 0xFF7F949F, 0xFF748791, 0xFF667780,
        0xFF5C6C74, 0xFF536168, 0xFF48545B, 0xFF3D494E,
        0xFF333D42, 0xFF2A3236, 0xFF21272A, 0xFF181C1F,
        0xFF0E1113
    };

    private static final int[] BRAND_ORANGE = {
        0xFFD93900, 0xFFFF4500, 0xFFAE2C00, 0xFF842100,
        0xFFFF895D, 0xFFFF8864
    };

    private static final int[] SYSTEM_ACCENT1_IDS = {
        R.color.system_accent1_0,
        R.color.system_accent1_10,
        R.color.system_accent1_50,
        R.color.system_accent1_100,
        R.color.system_accent1_200,
        R.color.system_accent1_300,
        R.color.system_accent1_400,
        R.color.system_accent1_500,
        R.color.system_accent1_600,
        R.color.system_accent1_700,
        R.color.system_accent1_800,
        R.color.system_accent1_900,
        R.color.system_accent1_1000
    };

    private static final int[] SYSTEM_NEUTRAL1_IDS = {
        R.color.system_neutral1_0,
        R.color.system_neutral1_10,
        R.color.system_neutral1_50,
        R.color.system_neutral1_100,
        R.color.system_neutral1_200,
        R.color.system_neutral1_300,
        R.color.system_neutral1_400,
        R.color.system_neutral1_500,
        R.color.system_neutral1_600,
        R.color.system_neutral1_700,
        R.color.system_neutral1_800,
        R.color.system_neutral1_900,
        R.color.system_neutral1_1000
    };

    private static final double XN = 0.95047;
    private static final double YN = 1.00000;
    private static final double ZN = 1.08883;
    private static final double LAB_EPSILON = 216.0 / 24389.0;
    private static final double LAB_KAPPA = 24389.0 / 27.0;
    private static final double LAB_DELTA = 6.0 / 29.0;
    private static final double VIVID_MIX_SURFACE = 0.6;
    private static final double VIVID_MIX_WHITE = 0.2;

    private static volatile boolean initialized;
    private static volatile boolean enabled;
    private static boolean vivid;
    private static double[][] accentLab;
    private static double[][] neutralLab;
    private static int tintedWhite;
    private static final Map<Integer, Integer> LOGO_RES_CACHE = new HashMap<>();

    private DynamicColorsPatch() {
    }

    public static long color(long argb) {
        int mapped = remap((int) argb);
        return ((long) mapped & 0xFFFFFFFFL) << 32;
    }

    public static long brandColor(long packed) {
        if (!initialized) {
            ensureInitialized();
        }
        if (!enabled || (packed & 0xFFFFFFFFL) != 0L) {
            return packed;
        }
        int argb = (int) (packed >>> 32);
        if (contains(BRAND_ORANGE, argb)) {
            double targetL = GlassNavPatch.isDarkTheme() ? 80.0 : 40.0;
            double[] lab = interpolateLab(targetL, accentLab);
            int mapped = (argb & 0xFF000000) | (fromLab(lab[0], lab[1], lab[2]) & 0x00FFFFFF);
            return ((long) mapped & 0xFFFFFFFFL) << 32;
        }
        return packed;
    }

    public static long primaryColor(long packed) {
        if (!initialized) {
            ensureInitialized();
        }
        if (!enabled || !vivid || (packed & 0xFFFFFFFFL) != 0L) {
            return packed;
        }
        int argb = (int) (packed >>> 32);
        double l = toLab(argb)[0];
        double targetL;
        if (l < 25.0) {
            targetL = 40.0;
        } else if (l > 85.0) {
            targetL = 80.0;
        } else {
            return packed;
        }
        double[] lab = interpolateLab(targetL, accentLab);
        int mapped = (argb & 0xFF000000) | (fromLab(lab[0], lab[1], lab[2]) & 0x00FFFFFF);
        return ((long) mapped & 0xFFFFFFFFL) << 32;
    }

    public static int surfaceArgb(boolean dark) {
        if (!initialized) {
            ensureInitialized();
        }
        if (!enabled) {
            return 0;
        }
        return remap(dark ? 0xFF181C1F : 0xFFEEF1F3);
    }

    public static int logoRes(int original) {
        if (!initialized) {
            ensureInitialized();
        }
        if (!enabled || !BinocularsMods.isEnabled("dynamic_colors_logo")) {
            return original;
        }
        synchronized (LOGO_RES_CACHE) {
            Integer cached = LOGO_RES_CACHE.get(original);
            if (cached != null) {
                return cached;
            }
            try {
                Context context = GlassNavPatch.getApplicationContext();
                if (context == null) {
                    return original;
                }
                Resources res = context.getResources();
                String entry = res.getResourceEntryName(original);
                int mapped = res.getIdentifier("bin0_" + entry, "drawable", res.getResourcePackageName(original));
                int result = mapped != 0 ? mapped : original;
                LOGO_RES_CACHE.put(original, result);
                return result;
            } catch (Throwable ignored) {
                return original;
            }
        }
    }

    public static void applyLegacyTheme(Context ctx, int themeId) {
        if (Build.VERSION.SDK_INT < 34 || ctx == null) {
            return;
        }
        try {
            if (!initialized) {
                ensureInitialized();
            }
            if (!enabled) {
                return;
            }
            Resources res = ctx.getResources();
            String pkg = res.getResourcePackageName(themeId);
            int attr = res.getIdentifier("rdt_ds_color_canvas", "attr", pkg);
            if (attr == 0) {
                return;
            }
            Resources.Theme theme = ctx.getTheme();
            TypedValue tv = new TypedValue();
            if (!theme.resolveAttribute(attr, tv, true)) {
                return;
            }
            int canvasColor;
            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                canvasColor = tv.data;
            } else if (tv.resourceId != 0) {
                canvasColor = res.getColor(tv.resourceId, theme);
            } else {
                return;
            }
            boolean dark = Color.luminance(canvasColor) < 0.5f;
            String styleName = dark ? "Bin0WallpaperLegacyDark" : "Bin0WallpaperLegacyLight";
            int style = res.getIdentifier(styleName, "style", pkg);
            if (style != 0) {
                theme.applyStyle(style, true);
            }
        } catch (Throwable ignored) {
        }
    }

    private static int remap(int argb) {
        if (!initialized) {
            ensureInitialized();
        }
        if (!enabled) {
            return argb;
        }
        if (argb == 0xFFFFFFFF) {
            return vivid ? mapNeutralVivid(98.0, VIVID_MIX_WHITE) : tintedWhite;
        }
        if (contains(ACCENT_RAMP, argb)) {
            return mapToPalette(argb, accentLab);
        }
        if (contains(NEUTRAL_RAMP, argb)) {
            return vivid
                ? mapNeutralVivid(toLab(argb)[0], VIVID_MIX_SURFACE)
                : mapToPalette(argb, neutralLab);
        }
        return argb;
    }

    private static synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 31 && BinocularsMods.isEnabled("dynamic_colors")) {
                Context ctx = GlassNavPatch.getApplicationContext();
                Resources res = ctx != null ? ctx.getResources() : Resources.getSystem();
                accentLab = loadPaletteLab(res, SYSTEM_ACCENT1_IDS);
                neutralLab = loadPaletteLab(res, SYSTEM_NEUTRAL1_IDS);
                tintedWhite = res.getColor(R.color.system_neutral1_10, null);
                vivid = "vivid".equals(BinocularsMods.getChoice("dynamic_colors_strength"));
                enabled = true;
                if (ctx == null) {
                    return;
                }
            }
        } catch (Throwable ignored) {
            enabled = false;
            vivid = false;
            accentLab = null;
            neutralLab = null;
        }
        initialized = true;
    }

    private static double[][] loadPaletteLab(Resources resources, int[] colorIds) {
        double[][] labPalette = new double[colorIds.length][];
        for (int i = 0; i < colorIds.length; i++) {
            labPalette[i] = toLab(resources.getColor(colorIds[i], null));
        }
        return labPalette;
    }

    private static boolean contains(int[] ramp, int argb) {
        for (int value : ramp) {
            if (value == argb) {
                return true;
            }
        }
        return false;
    }

    private static int mapNeutralVivid(double targetL, double mix) {
        double[] n = interpolateLab(targetL, neutralLab);
        double[] a1 = interpolateLab(targetL, accentLab);
        return fromLab(
            targetL,
            n[1] + mix * (a1[1] - n[1]),
            n[2] + mix * (a1[2] - n[2])
        );
    }

    private static int mapToPalette(int argb, double[][] paletteLab) {
        double[] lab = interpolateLab(toLab(argb)[0], paletteLab);
        return fromLab(lab[0], lab[1], lab[2]);
    }

    private static double[] interpolateLab(double targetL, double[][] paletteLab) {
        if (targetL >= paletteLab[0][0]) {
            return paletteLab[0];
        }
        int last = paletteLab.length - 1;
        if (targetL <= paletteLab[last][0]) {
            return paletteLab[last];
        }
        for (int i = 0; i < last; i++) {
            double[] light = paletteLab[i];
            double[] dark = paletteLab[i + 1];
            if (targetL <= light[0] && targetL >= dark[0]) {
                double span = light[0] - dark[0];
                double fraction = span > 1e-6 ? (light[0] - targetL) / span : 0.0;
                return new double[] {
                    light[0] + fraction * (dark[0] - light[0]),
                    light[1] + fraction * (dark[1] - light[1]),
                    light[2] + fraction * (dark[2] - light[2])
                };
            }
        }
        int nearest = 0;
        double bestDiff = Math.abs(paletteLab[0][0] - targetL);
        for (int i = 1; i < paletteLab.length; i++) {
            double diff = Math.abs(paletteLab[i][0] - targetL);
            if (diff < bestDiff) {
                bestDiff = diff;
                nearest = i;
            }
        }
        return paletteLab[nearest];
    }

    private static double[] toLab(int argb) {
        double r = srgbToLinear((argb >> 16) & 0xFF);
        double g = srgbToLinear((argb >> 8) & 0xFF);
        double b = srgbToLinear(argb & 0xFF);

        double x = (0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / XN;
        double y = (0.2126729 * r + 0.7151522 * g + 0.0721750 * b) / YN;
        double z = (0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / ZN;

        double fx = labForward(x);
        double fy = labForward(y);
        double fz = labForward(z);

        return new double[] {
            116.0 * fy - 16.0,
            500.0 * (fx - fy),
            200.0 * (fy - fz)
        };
    }

    private static int fromLab(double l, double a, double b) {
        double fy = (l + 16.0) / 116.0;
        double fx = a / 500.0 + fy;
        double fz = fy - b / 200.0;

        double x = XN * labInverse(fx);
        double y = YN * labInverse(fy);
        double z = ZN * labInverse(fz);

        double r = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z;
        double g = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z;
        double bChan = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z;

        return 0xFF000000
            | (linearToSrgb(r) << 16)
            | (linearToSrgb(g) << 8)
            | linearToSrgb(bChan);
    }

    private static double srgbToLinear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int linearToSrgb(double linear) {
        if (linear <= 0.0) {
            return 0;
        }
        if (linear >= 1.0) {
            return 255;
        }
        double srgb = linear <= 0.0031308
            ? 12.92 * linear
            : 1.055 * Math.pow(linear, 1.0 / 2.4) - 0.055;
        int quantized = (int) Math.round(srgb * 255.0);
        return Math.max(0, Math.min(255, quantized));
    }

    private static double labForward(double t) {
        return t > LAB_EPSILON ? Math.cbrt(t) : (LAB_KAPPA * t + 16.0) / 116.0;
    }

    private static double labInverse(double t) {
        return t > LAB_DELTA
            ? t * t * t
            : 3.0 * LAB_DELTA * LAB_DELTA * (t - 4.0 / 29.0);
    }
}
