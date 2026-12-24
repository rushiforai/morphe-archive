/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3579
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-10-15.
 * Modified by lavin33, 2026-12-04.
 * Custom font file support inspired by Morphe's Custom font patch:
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 */

package app.morphe.extension.youtube.patches;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.fonts.FontVariationAxis;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;

import androidx.annotation.Nullable;

import java.util.Locale;

import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.shared.patches.font.CustomFontPatch;
import app.morphe.extension.shared.patches.font.CustomFontPatch.FontSource;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
public final class ForceSystemFontPatch {
    public static boolean useMarquee(boolean original) {
        return original && (!Utils.isContextSet() || !Settings.RESTORE_OLD_YOUTUBE_FONT.get());
    }


    private static final int DEFAULT_WEIGHT = 400;
    private static final int HEADLINE_WEIGHT = 700;
    private static final HeadingWeightSpan HEADING_WEIGHT_SPAN = new HeadingWeightSpan();

    private static boolean isReplacedFont(String name) {
        // Roboto is already the system font family, but a custom font file replaces it too.
        return CustomFontPatch.isBrandFontName(name)
                || (CustomFontPatch.getSource() == FontSource.CUSTOM && CustomFontPatch.isRobotoTextFontName(name));
    }

    /**
     * The font that replaces the fonts of the app: the font file of the user or the device font.
     */
    private static Typeface create(int weight, boolean italic) {
        Typeface custom = CustomFontPatch.getCustomTypeface(weight, italic);
        if (custom != null) {
            return custom;
        }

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
        if (!isReplacedFont(name)) {
            return null;
        }

        int weight = CustomFontPatch.weightFromName(name);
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
                && CustomFontPatch.isFontReplaced();
    }

    /**
     * Injection point for Marquee typography roles. Their legacy weight replaces the Marquee-specific
     * weight and axes; explicit weights and axes from other callers still go through the registry.
     */
    @Nullable
    public static Typeface getMarqueeRoleTypeface(int legacyWeight) {
        return CustomFontPatch.isFontReplaced() ? create(legacyWeight, false) : null;
    }

    /**
     * Injection point for individual Elements style runs. The condensed Marquee headline preset has
     * no legacy role token at this point. Match its axes, not the semibold weight alone.
     */
    @Nullable
    public static Typeface getElementsMarqueeHeadlineTypeface(@Nullable String family, int weight, boolean italic,
                                                              @Nullable String fontSettings) {
        if (family == null || !family.startsWith("YouTubeMarquee") || fontSettings == null
                || !fontSettings.contains("wdth") || !CustomFontPatch.isFontReplaced()) {
            return null;
        }

        FontVariationAxis[] axes = getVariationAxes(fontSettings);
        if (axes == null) {
            return null;
        }

        float width = 0;
        float opticalSize = 0;
        float axisWeight = 0;
        for (FontVariationAxis axis : axes) {
            float value = axis.getStyleValue();
            switch (axis.getTag()) {
                case "wdth" -> width = value;
                case "opsz" -> opticalSize = value;
                case "wght" -> axisWeight = value;
                case "ital", "slnt" -> italic |= value != 0;
            }
        }

        if (width != 25 || axisWeight != 600 || !isHeadlineOpticalSize(opticalSize)) {
            return null;
        }

        return create(weight <= 1000 ? Math.max(HEADLINE_WEIGHT, weight) : HEADLINE_WEIGHT, italic);
    }

    private static boolean isHeadlineOpticalSize(float size) {
        // The Headline sizes and heavy Display sizes used by the native and Elements typestacks.
        return size == 18 || size == 20 || size == 24 || size == 32 || size == 40 || size == 56;
    }

    /**
     * Injection point for heading nodes whose server-supplied text style has no legacy typography token.
     * Apply after the style runs, so hashtags and other inline spans retain their colors and click targets.
     */
    public static CharSequence restoreElementsHeadingWeight(Object context, CharSequence text) {
        if (!CustomFontPatch.isFontReplaced() || !(context instanceof ContextInterface conversionContext)
                || text == null || text.length() == 0 || !isElementsHeading(conversionContext.patch_getPathBuilder())) {
            return text;
        }

        SpannableString heading = new SpannableString(text);
        heading.setSpan(HEADING_WEIGHT_SPAN, 0, heading.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return heading;
    }

    private static boolean isElementsHeading(StringBuilder path) {
        // Page title is shared by You, channel, community and standalone playlist headers.
        return isTemplateText(path, "page_header_title.", "|ContainerType|TextType|")
                // The primary shelf text is used for History, Library, community names and description sections.
                || isTemplateText(path, "modern_type_shelf_header_content.",
                        "|ContainerType|ContainerType|ContainerType|ContainerType|ContainerType|TextType|")
                // Title (including linked hashtags), but not factoids, attribution or the description body.
                || isTemplateText(path, "video_description_header.", "|CellType|ContainerType|TextType|");
    }

    private static boolean isTemplateText(StringBuilder path, String template, String childPath) {
        int childStart = path.length() - childPath.length();
        if (childStart <= 0 || path.indexOf(childPath, childStart) != childStart) {
            return false;
        }

        int start = path.lastIndexOf(template, childStart);
        if (start < 0 || (start > 0 && path.charAt(start - 1) != '|')) {
            return false;
        }

        int end = path.indexOf("|", start);
        // Template components can include a server-supplied hash before their children.
        if (end == childStart) {
            return true;
        }
        if (end < 0 || childStart - end < 2 || childStart - end > 17) {
            return false;
        }
        for (int index = end + 1; index < childStart; index++) {
            char ch = path.charAt(index);
            if ((ch < '0' || ch > '9') && (ch < 'a' || ch > 'f')) {
                return false;
            }
        }
        return true;
    }

    private static final class HeadingWeightSpan extends MetricAffectingSpan {
        @Override
        public void updateDrawState(TextPaint paint) {
            updateMeasureState(paint);
        }

        @Override
        public void updateMeasureState(TextPaint paint) {
            Typeface face = paint.getTypeface();
            if (face == null) {
                face = Typeface.DEFAULT;
            }

            if (Utils.isSDKAbove(28)) {
                if (face.getWeight() < HEADLINE_WEIGHT) {
                    paint.setTypeface(withHeadlineWeight(face));
                }
            } else if (!face.isBold()) {
                paint.setTypeface(Typeface.create(face, face.getStyle() | Typeface.BOLD));
            }
        }

        private static Typeface withHeadlineWeight(Typeface face) {
            // A variable custom font has a real bold, so it is used instead of slanting or emboldening the face.
            Typeface custom = CustomFontPatch.deriveCustomTypeface(face, HEADLINE_WEIGHT, face.isItalic());
            return custom != null ? custom : Typeface.create(face, HEADLINE_WEIGHT, face.isItalic());
        }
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
            if (!CustomFontPatch.isFontReplaced()) {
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
            if (!CustomFontPatch.isFontReplaced()) {
                return null;
            }

            return getBundledTypeface(font.name(), style);
        } catch (Exception ex) {
            Logger.printException(() -> "getSystemTypeface failure", ex);
            return null;
        }
    }
}
