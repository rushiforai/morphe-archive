package me.toidicakhia.extension.tdtu.m3e;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;

import java.util.Locale;

/**
 * Pure-Android Material 3 Expressive tonal color system supporting dark and light variants
 * across four curated palettes (dynamic wallpaper API 31+, tdtu_expressive, botanical_sage,
 * and sunset_iris) with pure-Java WCAG contrast enforcement helpers.
 */
public final class M3eColorScheme {

    public static final String SCHEME_DYNAMIC = "dynamic";
    public static final String SCHEME_TDTU_EXPRESSIVE = "tdtu_expressive";
    public static final String SCHEME_BOTANICAL_SAGE = "botanical_sage";
    public static final String SCHEME_SUNSET_IRIS = "sunset_iris";

    public static final String MODE_FOLLOW_SYSTEM = "follow_system";
    public static final String MODE_DARK = "dark";
    public static final String MODE_LIGHT = "light";

    public static final class PaletteDescriptor {
        public final String id;
        public final String labelVi;
        public final String labelEn;
        public final int seedColor;
        public final int secondaryPreview;
        public final int tertiaryPreview;
        public final int lightSurfacePreview;
        public final int darkSurfacePreview;
        public final boolean requiresApi31;

        public PaletteDescriptor(
                String id,
                String labelVi,
                String labelEn,
                int seedColor,
                int secondaryPreview,
                int tertiaryPreview,
                int lightSurfacePreview,
                int darkSurfacePreview,
                boolean requiresApi31
        ) {
            this.id = id;
            this.labelVi = labelVi;
            this.labelEn = labelEn;
            this.seedColor = seedColor;
            this.secondaryPreview = secondaryPreview;
            this.tertiaryPreview = tertiaryPreview;
            this.lightSurfacePreview = lightSurfacePreview;
            this.darkSurfacePreview = darkSurfacePreview;
            this.requiresApi31 = requiresApi31;
        }
    }

    private static final PaletteDescriptor[] PALETTE_DESCRIPTORS = new PaletteDescriptor[]{
            new PaletteDescriptor(
                    SCHEME_DYNAMIC,
                    "Hình nền hệ thống",
                    "Dynamic wallpaper",
                    0xFF6750A4,
                    0xFF625B71,
                    0xFF7D5260,
                    0xFFF8F6FF,
                    0xFF141218,
                    true
            ),
            new PaletteDescriptor(
                    SCHEME_TDTU_EXPRESSIVE,
                    "TDTU Expressive",
                    "TDTU Expressive",
                    0xFF1A6DFF,
                    0xFF00A3B4,
                    0xFFFF6D5A,
                    0xFFF5F8FF,
                    0xFF0F131A,
                    false
            ),
            new PaletteDescriptor(
                    SCHEME_BOTANICAL_SAGE,
                    "Xanh thảo mộc",
                    "Botanical Sage",
                    0xFF2E7D5B,
                    0xFF4F7A70,
                    0xFFC86B43,
                    0xFFF4F9F5,
                    0xFF101512,
                    false
            ),
            new PaletteDescriptor(
                    SCHEME_SUNSET_IRIS,
                    "Tím hoàng hôn",
                    "Sunset Iris",
                    0xFF6F4BD8,
                    0xFFB44C7E,
                    0xFFD4882A,
                    0xFFF9F5FF,
                    0xFF14111A,
                    false
            )
    };

    public final String schemeId;
    public final boolean isDark;

    public final int background;
    public final int onBackground;

    public final int surface;
    public final int surfaceDim;
    public final int surfaceBright;
    public final int surfaceContainerLowest;
    public final int surfaceContainerLow;
    public final int surfaceContainer;
    public final int surfaceContainerHigh;
    public final int surfaceContainerHighest;

    public final int onSurface;
    public final int onSurfaceVariant;

    public final int primary;
    public final int onPrimary;
    public final int primaryContainer;
    public final int onPrimaryContainer;

    public final int secondary;
    public final int onSecondary;
    public final int secondaryContainer;
    public final int onSecondaryContainer;

    public final int tertiary;
    public final int onTertiary;
    public final int tertiaryContainer;
    public final int onTertiaryContainer;

    public final int error;
    public final int onError;
    public final int errorContainer;
    public final int onErrorContainer;

    public final int outline;
    public final int outlineVariant;

    public final int inverseSurface;
    public final int inverseOnSurface;
    public final int scrim;

    public M3eColorScheme(
            String schemeId,
            boolean isDark,
            int background,
            int onBackground,
            int surface,
            int surfaceDim,
            int surfaceBright,
            int surfaceContainerLowest,
            int surfaceContainerLow,
            int surfaceContainer,
            int surfaceContainerHigh,
            int surfaceContainerHighest,
            int onSurface,
            int onSurfaceVariant,
            int primary,
            int onPrimary,
            int primaryContainer,
            int onPrimaryContainer,
            int secondary,
            int onSecondary,
            int secondaryContainer,
            int onSecondaryContainer,
            int tertiary,
            int onTertiary,
            int tertiaryContainer,
            int onTertiaryContainer,
            int error,
            int onError,
            int errorContainer,
            int onErrorContainer,
            int outline,
            int outlineVariant,
            int inverseSurface,
            int inverseOnSurface,
            int scrim
    ) {
        this.schemeId = schemeId;
        this.isDark = isDark;
        this.background = background;
        this.onBackground = onBackground;
        this.surface = surface;
        this.surfaceDim = surfaceDim;
        this.surfaceBright = surfaceBright;
        this.surfaceContainerLowest = surfaceContainerLowest;
        this.surfaceContainerLow = surfaceContainerLow;
        this.surfaceContainer = surfaceContainer;
        this.surfaceContainerHigh = surfaceContainerHigh;
        this.surfaceContainerHighest = surfaceContainerHighest;
        this.onSurface = onSurface;
        this.onSurfaceVariant = onSurfaceVariant;
        this.primary = primary;
        this.onPrimary = onPrimary;
        this.primaryContainer = primaryContainer;
        this.onPrimaryContainer = onPrimaryContainer;
        this.secondary = secondary;
        this.onSecondary = onSecondary;
        this.secondaryContainer = secondaryContainer;
        this.onSecondaryContainer = onSecondaryContainer;
        this.tertiary = tertiary;
        this.onTertiary = onTertiary;
        this.tertiaryContainer = tertiaryContainer;
        this.onTertiaryContainer = onTertiaryContainer;
        this.error = error;
        this.onError = onError;
        this.errorContainer = errorContainer;
        this.onErrorContainer = onErrorContainer;
        this.outline = outline;
        this.outlineVariant = outlineVariant;
        this.inverseSurface = inverseSurface;
        this.inverseOnSurface = inverseOnSurface;
        this.scrim = scrim;
    }

    public static PaletteDescriptor[] getPaletteDescriptors() {
        PaletteDescriptor[] copy = new PaletteDescriptor[PALETTE_DESCRIPTORS.length];
        System.arraycopy(PALETTE_DESCRIPTORS, 0, copy, 0, PALETTE_DESCRIPTORS.length);
        return copy;
    }

    public static boolean resolveIsDark(String themeMode, boolean systemNight) {
        if (MODE_DARK.equalsIgnoreCase(themeMode)) {
            return true;
        }
        if (MODE_LIGHT.equalsIgnoreCase(themeMode)) {
            return false;
        }
        return systemNight;
    }

    public static M3eColorScheme resolve(Context ctx, String schemeId, String themeMode, boolean systemNight) {
        boolean isDark = resolveIsDark(themeMode, systemNight);
        String normalized = schemeId != null ? schemeId.trim().toLowerCase(Locale.ROOT) : SCHEME_TDTU_EXPRESSIVE;
        if (SCHEME_DYNAMIC.equals(normalized)) {
            M3eColorScheme dyn = tryResolveDynamic(ctx, isDark);
            if (dyn != null) {
                return dyn;
            }
            normalized = SCHEME_TDTU_EXPRESSIVE;
        }
        if (SCHEME_BOTANICAL_SAGE.equals(normalized)) {
            return isDark ? botanicalSageDark() : botanicalSageLight();
        }
        if (SCHEME_SUNSET_IRIS.equals(normalized)) {
            return isDark ? sunsetIrisDark() : sunsetIrisLight();
        }
        return isDark ? tdtuExpressiveDark() : tdtuExpressiveLight();
    }

    private static M3eColorScheme tryResolveDynamic(Context ctx, boolean isDark) {
        if (ctx == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return null;
        }
        try {
            Resources res = ctx.getResources();
            if (res == null) {
                return null;
            }
            int a1_100 = sysColor(res, ctx, "system_accent1_100");
            int a1_200 = sysColor(res, ctx, "system_accent1_200");
            int a1_600 = sysColor(res, ctx, "system_accent1_600");
            int a1_700 = sysColor(res, ctx, "system_accent1_700");
            int a1_800 = sysColor(res, ctx, "system_accent1_800");
            int a1_900 = sysColor(res, ctx, "system_accent1_900");

            int a2_100 = sysColor(res, ctx, "system_accent2_100");
            int a2_200 = sysColor(res, ctx, "system_accent2_200");
            int a2_600 = sysColor(res, ctx, "system_accent2_600");
            int a2_700 = sysColor(res, ctx, "system_accent2_700");
            int a2_800 = sysColor(res, ctx, "system_accent2_800");
            int a2_900 = sysColor(res, ctx, "system_accent2_900");

            int a3_100 = sysColor(res, ctx, "system_accent3_100");
            int a3_200 = sysColor(res, ctx, "system_accent3_200");
            int a3_600 = sysColor(res, ctx, "system_accent3_600");
            int a3_700 = sysColor(res, ctx, "system_accent3_700");
            int a3_800 = sysColor(res, ctx, "system_accent3_800");
            int a3_900 = sysColor(res, ctx, "system_accent3_900");

            int n1_0 = sysColor(res, ctx, "system_neutral1_0");
            int n1_10 = sysColor(res, ctx, "system_neutral1_10");
            int n1_50 = sysColor(res, ctx, "system_neutral1_50");
            int n1_100 = sysColor(res, ctx, "system_neutral1_100");
            int n1_700 = sysColor(res, ctx, "system_neutral1_700");
            int n1_800 = sysColor(res, ctx, "system_neutral1_800");
            int n1_900 = sysColor(res, ctx, "system_neutral1_900");
            int n1_1000 = sysColor(res, ctx, "system_neutral1_1000");

            int n2_200 = sysColor(res, ctx, "system_neutral2_200");
            int n2_400 = sysColor(res, ctx, "system_neutral2_400");
            int n2_500 = sysColor(res, ctx, "system_neutral2_500");
            int n2_700 = sysColor(res, ctx, "system_neutral2_700");

            if (isDark) {
                int bg = blendArgb(n1_900, n1_1000, 0.35f);
                int surface = bg;
                int sDim = blendArgb(n1_900, n1_1000, 0.45f);
                int sBright = blendArgb(n1_700, a1_200, 0.05f);
                int scLowest = n1_1000;
                int scLow = blendArgb(n1_900, n1_800, 0.14f);
                int sc = blendArgb(n1_900, n1_800, 0.34f);
                int scHigh = blendArgb(n1_800, a1_200, 0.04f);
                int scHighest = blendArgb(n1_800, n1_700, 0.55f);

                int onSurface = ensureContrast(n1_100, scHighest, 7.0);
                int onSurfaceVar = ensureContrast(n2_200, scHighest, 4.6);

                int primary = ensureContrast(a1_200, scHighest, 4.5);
                int onPrimary = ensureContrast(a1_800, primary, 4.8);
                int primaryContainer = a1_700;
                int onPrimaryContainer = ensureContrast(a1_100, primaryContainer, 4.8);

                int secondary = ensureContrast(a2_200, scHighest, 4.5);
                int onSecondary = ensureContrast(a2_800, secondary, 4.8);
                int secondaryContainer = a2_700;
                int onSecondaryContainer = ensureContrast(a2_100, secondaryContainer, 4.8);

                int tertiary = ensureContrast(a3_200, scHighest, 4.5);
                int onTertiary = ensureContrast(a3_800, tertiary, 4.8);
                int tertiaryContainer = a3_700;
                int onTertiaryContainer = ensureContrast(a3_100, tertiaryContainer, 4.8);

                int invSurface = n1_100;
                int invOnSurface = ensureContrast(n1_800, invSurface, 7.0);

                return new M3eColorScheme(
                        SCHEME_DYNAMIC, true,
                        bg, onSurface,
                        surface, sDim, sBright,
                        scLowest, scLow, sc, scHigh, scHighest,
                        onSurface, onSurfaceVar,
                        primary, onPrimary, primaryContainer, onPrimaryContainer,
                        secondary, onSecondary, secondaryContainer, onSecondaryContainer,
                        tertiary, onTertiary, tertiaryContainer, onTertiaryContainer,
                        0xFFFFB4AB, 0xFF690005, 0xFF93000A, 0xFFFFDAD6,
                        n2_400, n2_700,
                        invSurface, invOnSurface, 0x99000000
                );
            } else {
                int bg = blendArgb(n1_10, a1_100, 0.08f);
                int surface = bg;
                int sDim = blendArgb(n1_100, n2_200, 0.35f);
                int sBright = n1_0;
                int scLowest = n1_0;
                int scLow = blendArgb(n1_10, a1_100, 0.14f);
                int sc = blendArgb(n1_50, a1_100, 0.20f);
                int scHigh = blendArgb(n1_50, n1_100, 0.50f);
                int scHighest = blendArgb(n1_100, a1_100, 0.24f);

                int onSurface = ensureContrast(n1_900, scHighest, 7.0);
                int onSurfaceVar = ensureContrast(n2_700, scHighest, 4.6);

                int primary = ensureContrast(a1_600, scHighest, 4.5);
                int onPrimary = ensureContrast(0xFFFFFFFF, primary, 4.6);
                int primaryContainer = a1_100;
                int onPrimaryContainer = ensureContrast(a1_900, primaryContainer, 4.8);

                int secondary = ensureContrast(a2_600, scHighest, 4.5);
                int onSecondary = ensureContrast(0xFFFFFFFF, secondary, 4.6);
                int secondaryContainer = a2_100;
                int onSecondaryContainer = ensureContrast(a2_900, secondaryContainer, 4.8);

                int tertiary = ensureContrast(a3_600, scHighest, 4.5);
                int onTertiary = ensureContrast(0xFFFFFFFF, tertiary, 4.6);
                int tertiaryContainer = a3_100;
                int onTertiaryContainer = ensureContrast(a3_900, tertiaryContainer, 4.8);

                int invSurface = n1_800;
                int invOnSurface = ensureContrast(n1_50, invSurface, 7.0);

                return new M3eColorScheme(
                        SCHEME_DYNAMIC, false,
                        bg, onSurface,
                        surface, sDim, sBright,
                        scLowest, scLow, sc, scHigh, scHighest,
                        onSurface, onSurfaceVar,
                        primary, onPrimary, primaryContainer, onPrimaryContainer,
                        secondary, onSecondary, secondaryContainer, onSecondaryContainer,
                        tertiary, onTertiary, tertiaryContainer, onTertiaryContainer,
                        0xFFBA1A1A, 0xFFFFFFFF, 0xFFFFDAD6, 0xFF410002,
                        n2_500, n2_200,
                        invSurface, invOnSurface, 0x73000000
                );
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    @android.annotation.TargetApi(Build.VERSION_CODES.S)
    private static int sysColor(Resources res, Context ctx, String name) {
        int id = res.getIdentifier(name, "color", "android");
        if (id == 0) {
            throw new Resources.NotFoundException(name);
        }
        return ctx.getColor(id);
    }

    // --- Curated Palette: TDTU Expressive (Electric Cobalt + Cyan-Teal + Warm Coral) ---

    private static M3eColorScheme tdtuExpressiveDark() {
        return new M3eColorScheme(
                SCHEME_TDTU_EXPRESSIVE, true,
                0xFF0E1218, 0xFFE3E8F2,
                0xFF0E1218, 0xFF090C11, 0xFF333945,
                0xFF080B10, 0xFF151A22, 0xFF1B212B, 0xFF242B37, 0xFF2E3645,
                0xFFE3E8F2, 0xFFB8C3D6,
                0xFF9AC2FF, 0xFF002D6F, 0xFF0E4499, 0xFFD9E6FF,
                0xFF6DD8E4, 0xFF00363D, 0xFF0B4F5A, 0xFFC5F4FA,
                0xFFFFB4A6, 0xFF5D180E, 0xFF7D2A1D, 0xFFFFDDD6,
                0xFFFFB4AB, 0xFF690005, 0xFF93000A, 0xFFFFDAD6,
                0xFF8390A6, 0xFF3A4354,
                0xFFE3E8F2, 0xFF1A1F28, 0xA6000000
        );
    }

    private static M3eColorScheme tdtuExpressiveLight() {
        return new M3eColorScheme(
                SCHEME_TDTU_EXPRESSIVE, false,
                0xFFF5F8FF, 0xFF141B26,
                0xFFF5F8FF, 0xFFD8E0EE, 0xFFFFFFFF,
                0xFFFFFFFF, 0xFFEEF3FC, 0xFFE6ECF7, 0xFFDCE4F2, 0xFFD1DBEC,
                0xFF141B26, 0xFF3F4A5C,
                0xFF1458C4, 0xFFFFFFFF, 0xFFD6E4FF, 0xFF001A44,
                0xFF006875, 0xFFFFFFFF, 0xFFB8F0F8, 0xFF002024,
                0xFFB13B28, 0xFFFFFFFF, 0xFFFFDBD4, 0xFF3E0A03,
                0xFFBA1A1A, 0xFFFFFFFF, 0xFFFFDAD6, 0xFF410002,
                0xFF6E798C, 0xFFC2CBD9,
                0xFF28303E, 0xFFF0F4FC, 0x73000000
        );
    }

    // --- Curated Palette: Botanical Sage (Emerald-Sage + Deep Teal + Terracotta) ---

    private static M3eColorScheme botanicalSageDark() {
        return new M3eColorScheme(
                SCHEME_BOTANICAL_SAGE, true,
                0xFF0F1411, 0xFFE1E8E2,
                0xFF0F1411, 0xFF0A0F0C, 0xFF343C36,
                0xFF090D0B, 0xFF161C18, 0xFF1C241F, 0xFF252E28, 0xFF2F3A33,
                0xFFE1E8E2, 0xFFB6C6BA,
                0xFF8CD9B2, 0xFF003821, 0xFF0E5236, 0xFFC9F5DD,
                0xFF91D1C8, 0xFF003732, 0xFF124F49, 0xFFC8F3EC,
                0xFFFFB694, 0xFF562008, 0xFF743417, 0xFFFFDCCB,
                0xFFFFB4AB, 0xFF690005, 0xFF93000A, 0xFFFFDAD6,
                0xFF839488, 0xFF3A463E,
                0xFFE1E8E2, 0xFF1A211C, 0xA6000000
        );
    }

    private static M3eColorScheme botanicalSageLight() {
        return new M3eColorScheme(
                SCHEME_BOTANICAL_SAGE, false,
                0xFFF4F9F5, 0xFF151D17,
                0xFFF4F9F5, 0xFFD6E2D9, 0xFFFFFFFF,
                0xFFFFFFFF, 0xFFECF3EE, 0xFFE3ECE5, 0xFFD9E5DC, 0xFFCEE0D2,
                0xFF151D17, 0xFF3D4B41,
                0xFF196B47, 0xFFFFFFFF, 0xFFC5F2D8, 0xFF002112,
                0xFF256760, 0xFFFFFFFF, 0xFFBDEEE6, 0xFF00201C,
                0xFF9B4620, 0xFFFFFFFF, 0xFFFFDAC9, 0xFF351002,
                0xFFBA1A1A, 0xFFFFFFFF, 0xFFFFDAD6, 0xFF410002,
                0xFF6B7B6F, 0xFFBFCCC2,
                0xFF29332C, 0xFFEBF4ED, 0x73000000
        );
    }

    // --- Curated Palette: Sunset Iris (Expressive Violet + Rose + Golden Amber) ---

    private static M3eColorScheme sunsetIrisDark() {
        return new M3eColorScheme(
                SCHEME_SUNSET_IRIS, true,
                0xFF131018, 0xFFEAE3F2,
                0xFF131018, 0xFF0D0A12, 0xFF3B3445,
                0xFF0C0910, 0xFF1A1622, 0xFF211C2B, 0xFF2B2537, 0xFF362E45,
                0xFFEAE3F2, 0xFFC6BAD6,
                0xFFD1BCFF, 0xFF3A1085, 0xFF532BA3, 0xFFECE2FF,
                0xFFFFB0CE, 0xFF5E1035, 0xFF7B264D, 0xFFFFD9E6,
                0xFFFFCA78, 0xFF472A00, 0xFF653E00, 0xFFFFE5BE,
                0xFFFFB4AB, 0xFF690005, 0xFF93000A, 0xFFFFDAD6,
                0xFF9286A4, 0xFF473D57,
                0xFFEAE3F2, 0xFF201A28, 0xA6000000
        );
    }

    private static M3eColorScheme sunsetIrisLight() {
        return new M3eColorScheme(
                SCHEME_SUNSET_IRIS, false,
                0xFFFAF6FF, 0xFF1D1726,
                0xFFFAF6FF, 0xFFE0D7EB, 0xFFFFFFFF,
                0xFFFFFFFF, 0xFFF3ECFC, 0xFFECE3F8, 0xFFE3D8F2, 0xFFD9CCEC,
                0xFF1D1726, 0xFF494059,
                0xFF643EC4, 0xFFFFFFFF, 0xFFE9DEFF, 0xFF20005B,
                0xFF9E2D62, 0xFFFFFFFF, 0xFFFFD9E6, 0xFF3D001F,
                0xFF8A5500, 0xFFFFFFFF, 0xFFFFE0B0, 0xFF2B1700,
                0xFFBA1A1A, 0xFFFFFFFF, 0xFFFFDAD6, 0xFF410002,
                0xFF786E87, 0xFFCDC3DA,
                0xFF322A3E, 0xFFF4ECFE, 0x73000000
        );
    }

    // --- Pure-Java WCAG & ARGB helpers ---

    public static int withAlpha(int argb, int alpha0to255) {
        int a = Math.max(0, Math.min(255, alpha0to255));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static int blendArgb(int base, int overlay, float t) {
        float k = Math.max(0f, Math.min(1f, t));
        float inv = 1f - k;
        int a = Math.max(0, Math.min(255, Math.round(((base >>> 24) & 0xFF) * inv + ((overlay >>> 24) & 0xFF) * k)));
        int r = Math.max(0, Math.min(255, Math.round(((base >>> 16) & 0xFF) * inv + ((overlay >>> 16) & 0xFF) * k)));
        int g = Math.max(0, Math.min(255, Math.round(((base >>> 8) & 0xFF) * inv + ((overlay >>> 8) & 0xFF) * k)));
        int b = Math.max(0, Math.min(255, Math.round((base & 0xFF) * inv + (overlay & 0xFF) * k)));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static double relativeLuminance(int argb) {
        double r = linearizeChannel(((argb >>> 16) & 0xFF) / 255.0);
        double g = linearizeChannel(((argb >>> 8) & 0xFF) / 255.0);
        double b = linearizeChannel((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearizeChannel(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static double contrastRatio(int c1, int c2) {
        double l1 = relativeLuminance(c1);
        double l2 = relativeLuminance(c2);
        double hi = Math.max(l1, l2);
        double lo = Math.min(l1, l2);
        return (hi + 0.05) / (lo + 0.05);
    }

    /**
     * Adjusts {@code fg} toward white or black (whichever achieves higher contrast against
     * {@code bg}) until the WCAG contrast ratio is at least {@code minRatio}.
     */
    public static int ensureContrast(int fg, int bg, double minRatio) {
        if (contrastRatio(fg, bg) >= minRatio) {
            return fg;
        }
        int alpha = (fg >>> 24) & 0xFF;
        int opaqueFg = fg | 0xFF000000;
        int opaqueBg = bg | 0xFF000000;
        double whiteRatio = contrastRatio(0xFFFFFFFF, opaqueBg);
        double blackRatio = contrastRatio(0xFF000000, opaqueBg);
        int target = whiteRatio >= blackRatio ? 0xFFFFFFFF : 0xFF000000;
        float lo = 0f;
        float hi = 1f;
        int best = target;
        for (int i = 0; i < 14; i++) {
            float mid = (lo + hi) * 0.5f;
            int candidate = blendArgb(opaqueFg, target, mid);
            if (contrastRatio(candidate, opaqueBg) >= minRatio) {
                best = candidate;
                hi = mid;
            } else {
                lo = mid;
            }
        }
        return withAlpha(best, alpha);
    }
}
