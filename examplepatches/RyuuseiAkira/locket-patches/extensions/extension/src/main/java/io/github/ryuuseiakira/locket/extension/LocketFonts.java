// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketFonts.java
// Java / Android API 26+ / Icon-safe React Native custom system font override
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (79ee42de: React Native Typeface loader override concept)

package io.github.ryuuseiakira.locket.extension;

import android.graphics.Typeface;

import java.util.Locale;

/**
 * Replaces Locket's bundled UI text fonts with a user-selected Android system font family while
 * explicitly preserving vector icon font families ({@code Ionicons}, {@code MaterialIcons},
 * {@code FontAwesome}, {@code Feather}, {@code AntDesign}, {@code Octicons}, etc.) so icons never
 * degrade into tofu boxes.
 */
@SuppressWarnings("unused")
public final class LocketFonts {

    public static final String FAMILY_DEFAULT = "default";

    private static final String[] PROTECTED_ICON_TOKENS = {
            "ionicons",
            "material",
            "fontawesome",
            "feather",
            "antdesign",
            "octicons",
            "entypo",
            "evilicons",
            "foundation",
            "simplelineicons",
            "simple-line-icons",
            "zocial",
            "fontisto",
            "icomoon",
            "vectoricons",
            "vector-icons",
            "glyph",
            "iconfont",
            "icons"
    };

    private static final String[] ALLOWED_FAMILIES = {
            "sans-serif",
            "serif",
            "monospace",
            "sans-serif-condensed",
            "sans-serif-light",
            "sans-serif-medium",
            "cursive"
    };

    private LocketFonts() {
    }

    /**
     * Hooked at entry of React Native's {@code ReactFontManager} asset font loader
     * {@code (String fontFamilyName, int style, AssetManager) -> Typeface}.
     *
     * <p>Returns {@code null} to keep stock font loading whenever the feature is paused/disabled,
     * set to {@link #FAMILY_DEFAULT}, or when {@code fontFamilyName} belongs to an icon font.
     */
    public static Typeface override(String fontFamilyName, int style) {
        if (LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_FONT)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_FONT)) {
            return null;
        }
        if (isProtectedIconFont(fontFamilyName)) {
            return null;
        }
        String raw = LocketPatchesSettings.getOptionString(LocketPatchOption.CUSTOM_FONT_FAMILY);
        String family = normalizeFontFamily(raw);
        if (FAMILY_DEFAULT.equals(family)) {
            return null;
        }
        try {
            return Typeface.create(family, style);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /**
     * Returns {@code true} when {@code familyName} identifies a vector/glyph icon font that must
     * never be replaced by a text font.
     */
    static boolean isProtectedIconFont(String familyName) {
        if (familyName == null || familyName.trim().isEmpty()) {
            return false;
        }
        String lower = familyName.trim().toLowerCase(Locale.US);
        for (String token : PROTECTED_ICON_TOKENS) {
            if (lower.contains(token)) {
                return true;
            }
        }
        return false;
    }

    /** Normalizes any saved/imported font option into a known system family or {@code "default"}. */
    static String normalizeFontFamily(String raw) {
        if (raw == null) {
            return FAMILY_DEFAULT;
        }
        String clean = raw.trim().toLowerCase(Locale.US);
        if (clean.isEmpty() || FAMILY_DEFAULT.equals(clean) || "system".equals(clean)) {
            return FAMILY_DEFAULT;
        }
        for (String allowed : ALLOWED_FAMILIES) {
            if (allowed.equals(clean)) {
                return allowed;
            }
        }
        return FAMILY_DEFAULT;
    }
}
