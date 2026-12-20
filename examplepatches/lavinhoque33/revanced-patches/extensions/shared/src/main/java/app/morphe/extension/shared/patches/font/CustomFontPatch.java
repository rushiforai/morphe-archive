/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3579
 * https://github.com/MorpheApp/morphe-patches/pull/3673
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Ported to RVX by lavinhoque33, 2026-12-19.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches.font;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.io.InputStream;
import java.util.Locale;
import java.util.Set;

import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * The font that the app shows: its own font, the device font or a font file that the user picked.
 * <p>
 * The choice is applied when the app starts. A change of the setting needs a restart of the app.
 */
@SuppressWarnings("unused")
public final class CustomFontPatch {

    public enum FontSource {
        /** The fonts of the app. */
        DEFAULT,
        /** The device font. */
        SYSTEM,
        /** The font file that the user picked. */
        CUSTOM
    }

    private static final int BOLD_WEIGHT = 700;

    /**
     * The font file loaded at app start, or null if it is not used.
     */
    @Nullable
    private static volatile CustomFontTypefaces customFont;

    /**
     * The source that the app started with, or null before the app started.
     */
    @Nullable
    private static volatile FontSource activeSource;

    /**
     * Font families of the system before they are replaced, or null if they are not known.
     */
    @Nullable
    private static volatile Set<String> systemFamilies;

    private CustomFontPatch() {
    }

    /**
     * @return The source that the app shows. A custom font that could not be loaded is not used.
     */
    public static FontSource getSource() {
        FontSource active = activeSource;
        if (active != null) {
            return active;
        }

        FontSource chosen = SharedYouTubeSettings.FONT_SOURCE.get();
        return chosen == FontSource.CUSTOM ? FontSource.DEFAULT : chosen;
    }

    /**
     * @return If the font replaces the fonts of the app.
     */
    public static boolean isFontReplaced() {
        return getSource() != FontSource.DEFAULT;
    }

    /**
     * Injection point. Called while the app starts, before any view is created.
     */
    public static void initialize(Context context) {
        try {
            FontSource chosen = SharedYouTubeSettings.FONT_SOURCE.get();
            if (chosen != FontSource.CUSTOM) {
                activeSource = chosen;
                return;
            }

            CustomFontTypefaces loaded = CustomFontTypefaces.load(CustomFontFile.getStoredFile(context.getFilesDir()));
            if (loaded == null) {
                fallBackToDefault(context);
                return;
            }

            customFont = loaded;
            activeSource = FontSource.CUSTOM;
            systemFamilies = PlatformTypefaces.replaceAll(loaded::get);
        } catch (Exception ex) {
            Logger.printException(() -> "initialize failure", ex);
        }
    }

    /**
     * The stored font is gone or damaged, for example if the settings were imported from another device.
     */
    private static void fallBackToDefault(Context context) {
        Logger.printInfo(() -> "Custom font could not be loaded, using the default font");
        activeSource = FontSource.DEFAULT;
        resetFont(context);
        Utils.showToastLong(str("revanced_custom_font_failed_to_load"));
    }

    /**
     * Copies a picked font file to the app files, so the font is still there when the file is moved.
     *
     * @return If the file is a TrueType or OpenType font that can be used.
     */
    public static boolean importFontFile(Context context, Uri uri) {
        try (InputStream picked = context.getContentResolver().openInputStream(uri)) {
            return picked != null
                    && CustomFontFile.importFont(picked, context.getFilesDir(), CustomFontTypefaces::canLoad);
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not import the picked font file: " + uri, ex);
            return false;
        }
    }

    /**
     * Forgets the picked font file and shows the fonts of the app again after the next start.
     */
    public static void resetFont(Context context) {
        CustomFontFile.deleteStoredFile(context.getFilesDir());
        SharedYouTubeSettings.CUSTOM_FONT_FILE.resetToDefault();
        SharedYouTubeSettings.FONT_SOURCE.resetToDefault();
    }

    /**
     * @return The font of the user in the weight, or null if no font file is used.
     */
    @Nullable
    public static Typeface getCustomTypeface(int weight, boolean italic) {
        CustomFontTypefaces font = customFont;
        return font == null ? null : font.get(weight, italic);
    }

    /**
     * @return The weight of the font of the user for a typeface that came from it, or null for any other typeface.
     */
    @Nullable
    public static Typeface deriveCustomTypeface(Typeface typeface, int weight, boolean italic) {
        CustomFontTypefaces font = customFont;
        return font != null && font.owns(typeface) ? font.get(weight, italic) : null;
    }

    /**
     * Brand fonts bundled in the app. Material font families and monospace, icon and emoji fonts
     * keep their look.
     */
    public static boolean isBrandFontName(String lowerCaseName) {
        return lowerCaseName.startsWith("youtube_sans")
                || lowerCaseName.startsWith("ytsans")
                || lowerCaseName.startsWith("youtubemarquee")
                || lowerCaseName.startsWith("google_sans")
                || lowerCaseName.startsWith("gm3_ref_typeface")
                || lowerCaseName.startsWith("yt_ref_typography");
    }

    /**
     * Roboto is the system font family, but it is replaced by the custom font file too.
     */
    public static boolean isRobotoTextFontName(String lowerCaseName) {
        return lowerCaseName.startsWith("roboto")
                && !lowerCaseName.contains("mono")
                && !lowerCaseName.contains("icon")
                && !lowerCaseName.contains("emoji")
                && !lowerCaseName.contains("symbol");
    }

    /**
     * Injection point for the font resources of the app, used where the device font is not offered.
     *
     * @return The custom font for a bundled font that it replaces, or null to keep the bundled font.
     */
    @Nullable
    public static Typeface getResourceTypeface(Context context, int fontResourceId, int style) {
        try {
            if (customFont == null) {
                return null;
            }

            return getBundledTypeface(context.getResources().getResourceEntryName(fontResourceId), style);
        } catch (Resources.NotFoundException ex) {
            Logger.printDebug(() -> "Font resource not found: 0x" + Integer.toHexString(fontResourceId));
            return null;
        } catch (Exception ex) {
            Logger.printException(() -> "getResourceTypeface failure", ex);
            return null;
        }
    }

    /**
     * Injection point for the font enum of the app, used where the device font is not offered.
     */
    @Nullable
    public static Typeface getEnumTypeface(Enum<?> font, int style) {
        try {
            return customFont == null ? null : getBundledTypeface(font.name(), style);
        } catch (Exception ex) {
            Logger.printException(() -> "getEnumTypeface failure", ex);
            return null;
        }
    }

    @Nullable
    private static Typeface getBundledTypeface(String name, int style) {
        String lowerCaseName = name.toLowerCase(Locale.ENGLISH);
        if (!isBrandFontName(lowerCaseName) && !isRobotoTextFontName(lowerCaseName)) {
            return null;
        }

        return getCustomTypeface(weightFromName(lowerCaseName), style, lowerCaseName.contains("italic"));
    }

    private static Typeface customOr(Typeface original, int weight) {
        CustomFontTypefaces font = customFont;
        return font == null ? original : font.get(weight, false);
    }

    /**
     * Injection point.
     * Replaces the reads of {@link Typeface#DEFAULT}, as the field is final and cannot be replaced.
     * Text without a font of its own uses it, such as some texts of the lists.
     */
    public static Typeface getDefaultTypeface() {
        return customOr(Typeface.DEFAULT, CustomFontTypefaces.DEFAULT_WEIGHT);
    }

    /**
     * Injection point.
     * Replaces the reads of {@link Typeface#DEFAULT_BOLD}, as the field is final and cannot be replaced.
     */
    public static Typeface getDefaultBoldTypeface() {
        return customOr(Typeface.DEFAULT_BOLD, BOLD_WEIGHT);
    }

    /**
     * Injection point.
     * Replaces the reads of {@link Typeface#SANS_SERIF}, as the field is final and cannot be replaced.
     */
    public static Typeface getSansSerifTypeface() {
        return customOr(Typeface.SANS_SERIF, CustomFontTypefaces.DEFAULT_WEIGHT);
    }

    /**
     * Injection point.
     * Replaces {@link Typeface#create(String, int)}. The system uses its default typeface for a font
     * family that it does not have, such as sans-serif-regular, which is not the custom font.
     */
    public static Typeface createTypeface(@Nullable String family, int style) {
        try {
            Typeface custom = createFamilyTypeface(family, style);
            if (custom != null) {
                return custom;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "createTypeface failure", ex);
        }
        return Typeface.create(family, style);
    }

    @Nullable
    private static Typeface createFamilyTypeface(@Nullable String family, int style) {
        if (customFont == null) {
            return null;
        }

        if (family == null) {
            return getCustomTypeface(CustomFontTypefaces.DEFAULT_WEIGHT, style, false);
        }

        String lowerCaseFamily = family.toLowerCase(Locale.ENGLISH);
        int weight = PlatformTypefaces.getSansSerifWeight(lowerCaseFamily);
        if (weight > 0) {
            return getCustomTypeface(weight, style, false);
        }

        // Serif, monospace and the other families of the system keep their look.
        Set<String> families = systemFamilies;
        if (families == null || families.contains(family)) {
            return null;
        }

        return getCustomTypeface(weightFromName(lowerCaseFamily), style, false);
    }

    @Nullable
    private static Typeface getCustomTypeface(int weight, int style, boolean italicFont) {
        // A negative style means the caller did not ask for one, which must not read as bold italic.
        final boolean bold = style >= 0 && (style & Typeface.BOLD) != 0;
        final boolean italic = italicFont || (style >= 0 && (style & Typeface.ITALIC) != 0);
        return getCustomTypeface(bold ? Math.max(weight, BOLD_WEIGHT) : weight, italic);
    }

    /**
     * @return The weight that the name of a font or font family asks for.
     */
    public static int weightFromName(String lowerCaseName) {
        if (lowerCaseName.contains("extrabold")) return 800;
        if (lowerCaseName.contains("semibold")) return 600;
        if (lowerCaseName.contains("black") || lowerCaseName.contains("heavy")) return 900;
        if (lowerCaseName.contains("bold")) return BOLD_WEIGHT;
        if (lowerCaseName.contains("medium")) return 500;
        if (lowerCaseName.contains("light")) return 300;
        if (lowerCaseName.contains("thin")) return 100;
        return CustomFontTypefaces.DEFAULT_WEIGHT;
    }
}
