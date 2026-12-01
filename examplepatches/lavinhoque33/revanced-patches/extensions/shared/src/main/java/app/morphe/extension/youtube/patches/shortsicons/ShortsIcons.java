/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3287
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-11-30
 */

package app.morphe.extension.youtube.patches.shortsicons;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Picks the Shorts action button icon for the selected style, a suffix on the base name such as
 * {@code morphe_shorts_heart_fluent}. A missing variant falls back to the icon of the app.
 */
public final class ShortsIcons {

    public enum Style {
        /**
         * Cairo icons for the buttons that always had them, the app's own icons everywhere else.
         */
        AUTO(null, false, false),
        /**
         * The icons of the app as they are.
         */
        ORIGINAL(null, false, false),
        // The bitmap styles carry their own shadow, and the ones with a bold top bar replace its icons too.
        CAIRO("_cairo", true, false),
        OUTLINE("_outline", true, true),
        OUTLINE_CIRCLE("_outlinecircle", true, true),
        ROUND("_round", true, true),
        YOUTUBE_OUTLINE("_youtubeoutline", true, true),
        FLUENT("_fluent", false, false),
        PHOSPHOR("_phosphor", false, false),
        PHOSPHOR_LIGHT("_phosphor_light", false, false),
        PHOSPHOR_DUOTONE("_phosphor_duotone", false, false),
        IONICONS("_ionicons", false, false),
        SHARP("_sharp", false, false);

        @Nullable
        public final String suffix;

        /**
         * The style icons are bitmaps that already have the shadow the app draws under its icons.
         */
        public final boolean bitmap;

        /**
         * The style replaces the camera, search and more icons above the Shorts player too.
         */
        public final boolean boldTopBar;

        Style(@Nullable String suffix, boolean bitmap, boolean boldTopBar) {
            this.suffix = suffix;
            this.bitmap = bitmap;
            this.boldTopBar = boldTopBar;
        }
    }

    // Buttons keep the drawable they were created with, so a style change only applies after a restart.
    private static final Style STYLE = Settings.SHORTS_ICON_STYLE.get();

    private ShortsIcons() {
    }

    /**
     * @param legacy The icon is one the Shorts player showed before 21.21, and not one of the yt_delhi icons.
     * @return The style that supplies the icons, which is never {@link Style#AUTO}.
     */
    public static Style effectiveStyle(boolean legacy) {
        return effectiveStyle(STYLE, legacy);
    }

    public static Style effectiveStyle(Style style, boolean legacy) {
        if (style != Style.AUTO) return style;

        return legacy ? Style.CAIRO : Style.ORIGINAL;
    }

    /**
     * @param baseName       Base name of the vector variants of the icon.
     * @param bitmapBaseName Base name of the bitmap variants of the icon, which can differ for some sizes.
     * @return Drawable name of the variant of the style, or {@code appName}.
     */
    public static String resolve(Style style, String baseName, String bitmapBaseName, String appName) {
        if (style.suffix == null) return appName;

        String styled = (style.bitmap ? bitmapBaseName : baseName) + style.suffix;
        return exists(styled) ? styled : appName;
    }

    public static String resolve(Style style, String baseName, String appName) {
        return resolve(style, baseName, baseName, appName);
    }

    /**
     * @return Drawable name of the icon above the Shorts player, which only some styles replace.
     */
    public static String resolveTopBar(String topBarName, String appName) {
        Style style = effectiveStyle(true);
        if (!style.boldTopBar) return appName;

        return exists(topBarName) ? topBarName : appName;
    }

    public static boolean exists(String drawableName) {
        return ResourceUtils.getIdentifier(ResourceType.DRAWABLE, drawableName) != 0;
    }
}
