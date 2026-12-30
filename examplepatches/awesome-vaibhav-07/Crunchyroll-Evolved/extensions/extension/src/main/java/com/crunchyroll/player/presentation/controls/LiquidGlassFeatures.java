package com.crunchyroll.player.presentation.controls;

/**
 * Compile-time / patch-time feature switches controlled individually by Morphe patches.
 * Each method defaults to false and is flipped to true (const/4 v0, 0x1) by its corresponding
 * single-feature patch during APK patching.
 *
 * IMPORTANT: Do NOT inline or mark these methods final/compile-time constants in a way that
 * javac folds them at call sites — keep them as simple static boolean methods.
 */
public final class LiquidGlassFeatures {
    private LiquidGlassFeatures() {}

    // ===== Video Player (16) =====
    public static boolean isPlayerControlsGlass() { return false; }
    public static boolean isPlayerDoubleTapSkip() { return false; }
    public static boolean isPlayerSeekbarEdgeFix() { return false; }
    public static boolean isPlayerRemainingTimeToggle() { return false; }
    public static boolean isPlayerPip() { return false; }
    public static boolean isPlayerNetflixSettings() { return false; }
    public static boolean isPlayerMoreOptionsMenu() { return false; }
    public static boolean isPlayerScreenLock() { return false; }
    public static boolean isPlayerPrevEpisodeFix() { return false; }
    public static boolean isPlayerSpeedControl() { return false; }
    public static boolean isPlayerHoldSwipeSpeed() { return false; }
    public static boolean isPlayerAspectRatio() { return false; }
    public static boolean isPlayerCenterDoubleTap() { return false; }
    public static boolean isPlayerBrightnessVolumeHud() { return false; }
    public static boolean isPlayerSubtitleDragResize() { return false; }
    public static boolean isPlayerSubtitleAutoLift() { return false; }

    // ===== Watch Screen (4) =====
    public static boolean isWatchEpisodeCard() { return false; }
    public static boolean isWatchContentAdvisoryCard() { return false; }
    public static boolean isWatchNextEpisodeDubSub() { return false; }
    public static boolean isWatchAllEpisodesPill() { return false; }

    // ===== Show Page & Episodes (5) =====
    public static boolean isShowAmbientBackdrop() { return false; }
    public static boolean isShowHeaderGlass() { return false; }
    public static boolean isShowEpisodeDubSubBadges() { return false; }
    public static boolean isShowSeasonPickerGlass() { return false; }
    public static boolean isShowFeaturedMusicGlass() { return false; }

    // ===== Navigation (4) =====
    public static boolean isNavFloatingBottomBar() { return false; }
    public static boolean isNavThreeButtonFix() { return false; }
    public static boolean isNavSearchToolbarGlass() { return false; }
    public static boolean isNavAccountAvatarStyle() { return false; }

    // ===== Account & Settings (6) =====
    public static boolean isAccountModGlassToggle() { return false; }
    public static boolean isAccountModPosterGlow() { return false; }
    public static boolean isAccountModShowPageBorderGlow() { return false; }
    public static boolean isAccountModSearchBorderGlow() { return false; }
    public static boolean isAccountModDownloadLocation() { return false; }
    public static boolean isAccountProfileGlass() { return false; }

    // ===== Home & Continue Watching (2) =====
    public static boolean isCwGlassMenus() { return false; }
    public static boolean isCwDismissFilter() { return false; }
}
