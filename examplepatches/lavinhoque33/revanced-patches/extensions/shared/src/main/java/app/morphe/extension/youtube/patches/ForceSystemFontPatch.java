/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3579
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-10-15.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.fonts.FontVariationAxis;

import androidx.annotation.Nullable;

import java.util.Locale;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
public final class ForceSystemFontPatch {

    private static final int DEFAULT_WEIGHT = 400;

    /**
     * Brand fonts bundled in the app. Roboto and the Material font families are already the
     * system font family, and monospace, icon and emoji fonts must keep their look.
     */
    private static boolean isBundledBrandFont(String name) {
        return name.startsWith("youtube_sans")
                || name.startsWith("ytsans")
                || name.startsWith("youtubemarquee")
                || name.startsWith("google_sans")
                || name.startsWith("gm3_ref_typeface")
                || name.startsWith("yt_ref_typography");
    }

    private static int weightFromName(String name) {
        if (name.contains("extrabold")) return 800;
        if (name.contains("semibold")) return 600;
        if (name.contains("black") || name.contains("heavy")) return 900;
        if (name.contains("bold")) return 700;
        if (name.contains("medium")) return 500;
        if (name.contains("light")) return 300;
        if (name.contains("thin")) return 100;
        return DEFAULT_WEIGHT;
    }

    private static Typeface create(int weight, boolean italic) {
        if (Utils.isSDKAbove(28)) {
            return Typeface.create(Typeface.DEFAULT, weight, italic);
        }

        // Before Android 9, a weight can only be selected using the font family name.
        final String family;
        int legacyStyle = italic ? Typeface.ITALIC : Typeface.NORMAL;
        if (weight >= 900) {
            family = "sans-serif-black";
        } else if (weight >= 600) {
            family = "sans-serif";
            legacyStyle |= Typeface.BOLD;
        } else if (weight >= 500) {
            family = "sans-serif-medium";
        } else if (weight >= 400) {
            family = "sans-serif";
        } else if (weight >= 300) {
            family = "sans-serif-light";
        } else {
            family = "sans-serif-thin";
        }
        return Typeface.create(family, legacyStyle);
    }

    private static boolean hasStyle(int style, int flag) {
        // A negative style means unspecified, not bold italic.
        return style >= 0 && (style & flag) != 0;
    }

    @Nullable
    private static Typeface getBundledTypeface(String name, int style) {
        name = name.toLowerCase(Locale.ENGLISH);
        if (!isBundledBrandFont(name)) {
            return null;
        }

        int weight = weightFromName(name);
        if (hasStyle(style, Typeface.BOLD)) {
            weight = Math.max(weight, 700);
        }
        return create(weight, name.contains("italic") || hasStyle(style, Typeface.ITALIC));
    }

    /**
     * Injection point: the system font is ready even when YouTube's bundled provider is still warming up.
     */
    public static boolean isRegistryTypefaceAvailable(@Nullable String family) {
        return ("youtube-marquee".equals(family) || "youtube_sans".equals(family))
                && Settings.FORCE_SYSTEM_FONT.get();
    }

    /**
     * Injection point for Marquee typography roles. Their legacy weight replaces the Marquee-specific
     * weight and axes; explicit weights and axes from other callers still go through the registry.
     */
    @Nullable
    public static Typeface getMarqueeRoleTypeface(int legacyWeight) {
        return Settings.FORCE_SYSTEM_FONT.get() ? create(legacyWeight, false) : null;
    }

    /**
     * Injection point: resolve brand fonts before the registry can return a fallback or enqueue a font load.
     * The family identifies the provider; variation settings may contain only axes, not a family name.
     */
    @Nullable
    public static Typeface getRegistryTypeface(@Nullable String family, int weight, int style,
                                               @Nullable String fontSettings) {
        if (!isRegistryTypefaceAvailable(family)) {
            return null;
        }

        // The weighted resolver sets the BOLD bit even for semibold. Use it only if no weight was supplied.
        if (weight < 1 || weight > 1000) {
            weight = hasStyle(style, Typeface.BOLD) ? 700 : DEFAULT_WEIGHT;
        }

        boolean italic = hasStyle(style, Typeface.ITALIC);
        FontVariationAxis[] axes = getVariationAxes(fontSettings);
        if (axes != null) {
            for (FontVariationAxis axis : axes) {
                float value = axis.getStyleValue();
                switch (axis.getTag()) {
                    case "wght":
                        if (value >= 1 && value <= 1000) {
                            weight = Math.round(value);
                        }
                        break;
                    case "ital":
                    case "slnt":
                        italic |= value != 0;
                        break;
                }
            }
        }

        return create(weight, italic);
    }

    @Nullable
    private static FontVariationAxis[] getVariationAxes(@Nullable String settings) {
        if (settings == null || !(settings.contains("wght") || settings.contains("ital") || settings.contains("slnt"))) {
            return null;
        }
        try {
            return FontVariationAxis.fromFontVariationSettings(settings);
        } catch (IllegalArgumentException ignored) {
            // An invalid variation string should not discard the requested weight and style.
            return null;
        }
    }

    /**
     * Injection point.
     */
    @Nullable
    public static Typeface getSystemTypeface(Context context, int fontResourceId, int style) {
        try {
            if (!Settings.FORCE_SYSTEM_FONT.get()) {
                return null;
            }

            return getBundledTypeface(context.getResources().getResourceEntryName(fontResourceId), style);
        } catch (Resources.NotFoundException ex) {
            Logger.printDebug(() -> "Font resource not found: 0x" + Integer.toHexString(fontResourceId));
            return null;
        } catch (Exception ex) {
            Logger.printException(() -> "getSystemTypeface failure", ex);
            return null;
        }
    }

    /**
     * Injection point.
     * Roboto fonts are already the system font family.
     */
    @Nullable
    public static Typeface getSystemTypeface(Enum<?> font, int style) {
        try {
            if (!Settings.FORCE_SYSTEM_FONT.get()) {
                return null;
            }

            return getBundledTypeface(font.name(), style);
        } catch (Exception ex) {
            Logger.printException(() -> "getSystemTypeface failure", ex);
            return null;
        }
    }
}
