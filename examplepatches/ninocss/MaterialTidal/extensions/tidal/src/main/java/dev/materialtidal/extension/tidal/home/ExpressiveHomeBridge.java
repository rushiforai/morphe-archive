package dev.materialtidal.extension.tidal.home;

import java.util.Calendar;
import java.util.Locale;

import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Pure Android-SDK-only bridge for Material 3 Expressive Homepage customization.
 * Provides geometry constants, Monet tonal colors, native Compose color longs,
 * pull-to-refresh enablement, homepage declutter toggles, and patch-populated
 * Compose modifier/chrome helpers supporting both Expressive and Clean M3 presets.
 */
@SuppressWarnings("unused")
public final class ExpressiveHomeBridge {

    private ExpressiveHomeBridge() {
    }

    /**
     * Converts a standard 32-bit Android ARGB color int to Compose's packed 64-bit
     * {@code Color.value} representation ({@code ColorKt.Color(int)} shifts left by 32).
     */
    public static long argbToComposeColor(int argb) {
        return ((long) argb) << 32;
    }

    // ---- Shortcut Cards (2-column quick access row at top of Home) ----

    public static float getShortcutCardHeightDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 60f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 68f : 64f;
    }

    public static float getShortcutCardCornerRadiusDp() {
        return MaterialYouConfig.isExpressiveHomeEnabled()
                ? MaterialYouConfig.getHomeShortcutCornerRadiusDp()
                : 8f;
    }

    public static float getShortcutArtworkCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 4f;
        }
        return Math.max(8f, MaterialYouConfig.getHomeShortcutCornerRadiusDp() - 6f);
    }

    public static long getShortcutCardBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeShortcutCardBg());
    }

    public static long getShortcutCardBorderCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeCardBorder());
    }

    // ---- Grid & Carousel Album / Playlist / Mix Artwork Corners ----

    public static float getGridCoverCornerRadiusDp() {
        return MaterialYouConfig.isExpressiveHomeEnabled()
                ? MaterialYouConfig.getHomeCoverCornerRadiusDp()
                : 2f;
    }

    public static float getHeroCardCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 16f;
        }
        float base = MaterialYouConfig.getHomeCoverCornerRadiusDp();
        return MaterialYouConfig.isHomeExpressivePreset()
                ? Math.max(24f, base + 6f)
                : Math.max(18f, base + 2f);
    }

    public static float getMixCardWidthDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 236f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 248f : 236f;
    }

    public static float getMixCardHeightDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 328f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 332f : 324f;
    }

    // ---- Vibe Picker Filter Chips ----

    public static long getVibeChipSelectedBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeVibeSelectedBg());
    }

    public static int getVibeChipSelectedTextArgb() {
        return MaterialYouColorEngine.getHomeVibeSelectedText();
    }

    public static long getVibeChipUnselectedBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeVibeUnselectedBg());
    }

    public static int getVibeChipUnselectedTextArgb() {
        return MaterialYouColorEngine.getHomeVibeUnselectedText();
    }

    public static float getVibeChipCornerRadiusDp(boolean isSelected) {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 68f;
        }
        if (isSelected) {
            return 24f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 12f : 16f;
    }

    public static boolean shouldDrawVibeChipBorder(boolean isSelected) {
        return MaterialYouConfig.isExpressiveHomeEnabled() && !isSelected;
    }

    public static long getVibeChipBorderCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeCardBorder());
    }

    // ---- Homepage Top App Bar & Ambient Glow ----

    public static String resolveHomeTopBarTitle(String original) {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()
                || MaterialYouConfig.getEffectiveHomeHeaderStyle() != MaterialYouConfig.HOME_HEADER_GREETING) {
            return original;
        }
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean de = Locale.getDefault().getLanguage().startsWith("de");
        if (hour >= 5 && hour <= 10) {
            return de ? "Guten Morgen" : "Good morning";
        }
        if (hour >= 11 && hour <= 16) {
            return de ? "Guten Tag" : "Good afternoon";
        }
        if (hour >= 17 && hour <= 21) {
            return de ? "Guten Abend" : "Good evening";
        }
        return de ? "Gute Nacht" : "Late night";
    }

    public static boolean shouldStyleAppBarIcons() {
        return MaterialYouConfig.isExpressiveHomeEnabled()
                && MaterialYouConfig.getEffectiveHomeHeaderStyle() != MaterialYouConfig.HOME_HEADER_MINIMAL;
    }

    public static long getHomeAppBarIconBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeAppBarIconBg());
    }

    public static long getHomeAppBarIconBorderCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeAppBarIconBorder());
    }

    public static float getHomeAppBarIconCornerRadiusDp() {
        return MaterialYouConfig.isHomeExpressivePreset() ? 14f : 100f;
    }

    public static boolean isHomeAmbientGlowEnabled() {
        return MaterialYouConfig.isExpressiveHomeEnabled()
                && MaterialYouConfig.getEffectiveHomeAmbientGlow() != MaterialYouConfig.HOME_GLOW_OFF;
    }

    public static long getHomeAmbientGlowTopCompose() {
        int glowMode = MaterialYouConfig.getEffectiveHomeAmbientGlow();
        return argbToComposeColor(MaterialYouColorEngine.getHomeAmbientGlowTopColor(glowMode));
    }

    public static long getHomeTopBarBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeTopBarBg());
    }

    public static long getHomeTopBarUnscrolledBgCompose() {
        return isHomeAmbientGlowEnabled()
                ? getHomeAmbientGlowTopCompose()
                : getHomeTopBarBgCompose();
    }

    public static long getHomeTopBarScrolledBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeTopBarScrolledBg());
    }

    public static long getHomeFeedLazyColumnBgCompose() {
        return getHomeTopBarBgCompose();
    }

    public static long getHomeTopBarContentCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeTopBarContent());
    }

    // ---- Section Headers, Quick-Play, VerticalListCard & Artists ----

    public static long getViewAllPillBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeViewAllPillBg());
    }

    public static int getViewAllPillTextArgb() {
        return MaterialYouColorEngine.getHomeViewAllPillText();
    }

    public static long getQuickPlayBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeQuickPlayBg());
    }

    public static long getQuickPlayIconTintCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeQuickPlayIconTint());
    }

    public static float getQuickPlayCornerRadiusDp() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return 100f;
        }
        return MaterialYouConfig.isHomeExpressivePreset() ? 14f : 100f;
    }

    public static long getVerticalListCardBgCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeVerticalListCardBg());
    }

    public static long getCardBorderCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeCardBorder());
    }

    public static int getEffectiveHomeArtistShape() {
        if (!MaterialYouConfig.isExpressiveHomeEnabled()) {
            return MaterialYouConfig.HOME_ARTIST_SHAPE_CIRCLE_PLAIN;
        }
        return MaterialYouConfig.getEffectiveHomeArtistShape();
    }

    public static long getArtistRingColorCompose() {
        return argbToComposeColor(MaterialYouColorEngine.getHomeArtistRingColor());
    }

    public static float getArtistRingWidthDp() {
        return MaterialYouConfig.isHomeExpressivePreset() ? 1.5f : 1.25f;
    }

    // ---- Native Pull-to-Refresh & Homepage Decluttering ----

    public static boolean isPullToRefreshEnabled() {
        return MaterialYouConfig.isHomePullToRefreshEnabled();
    }

    public static boolean shouldHideHeadlinersBanner() {
        return MaterialYouConfig.isHideHomeHeadlinersBanner();
    }

    public static boolean shouldHidePromoModules() {
        return MaterialYouConfig.isHideHomePromoModules();
    }

    public static boolean shouldHideMerchModules() {
        return MaterialYouConfig.isHideHomeMerchModules();
    }

    // ---- Patch-Populated Compose Helpers (bodies replaced at patch time) ----

    public static Object applyHomeRootBackground(Object modifier) {
        return modifier;
    }

    public static Object applyHomeAppBarIconOuter(Object modifier, float originalPaddingDp) {
        return modifier;
    }

    public static Object applyHomeAppBarIconInnerPadding(Object modifier) {
        return modifier;
    }

    public static Object applyViewAllPillBackground(Object modifier) {
        return modifier;
    }

    public static Object applyViewAllPillPadding(Object modifier) {
        return modifier;
    }

    public static Object applyVibeChipBorder(Object modifier, Object shape, boolean isSelected) {
        return modifier;
    }

    public static Object applyShortcutCardBorder(Object modifier, Object shape) {
        return modifier;
    }

    /** Replaces BorderKt.border(modifier, width, color, shape): returns the modifier without a border. */
    public static Object stripBorder(Object modifier, float widthDp, long colorCompose, Object shape) {
        return modifier;
    }

    public static Object applyQuickPlayIconColorFilter() {
        return null;
    }

    public static Object applyArtistArtworkShapeAndRing(Object modifier) {
        return modifier;
    }

    public static Object applyArtistGridCardOuterModifier(
            Object modifier, float widthDp, long colorCompose, Object shape) {
        return modifier;
    }
}
