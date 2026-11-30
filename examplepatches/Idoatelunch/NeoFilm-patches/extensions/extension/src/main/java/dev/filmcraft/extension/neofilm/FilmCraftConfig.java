package dev.filmcraft.extension.neofilm;

import java.util.ArrayList;
import java.util.List;

/**
 * Patch-time configuration metadata and default values for FilmCraft Custom Patches.
 *
 * Individual Morphe patches override their corresponding {@code is*PatchInstalled()}
 * and {@code default*()} getters via {@code returnEarly(...)} at patch time.
 * User runtime edits are stored separately in {@link NeoFilmPrefs} so patch-time
 * options act strictly as initial defaults and never overwrite user changes on launch.
 */
@SuppressWarnings("unused")
public final class FilmCraftConfig {
    public static final String FILMCRAFT_VERSION = "1.3.0";
    public static final String COMPATIBLE_NEOFILM_VERSION = "1.6.5";

    private FilmCraftConfig() {
    }

    // -------------------------------------------------------------------------
    // Patch installation flags (overridden to return true by each applied patch)
    // -------------------------------------------------------------------------

    public static boolean isSettingsPatchInstalled() {
        return false;
    }

    public static boolean isFeedbackPatchInstalled() {
        return false;
    }

    public static boolean isExportPatchInstalled() {
        return false;
    }

    public static boolean isPreferencesPatchInstalled() {
        return false;
    }

    public static boolean isCameraInfoPatchInstalled() {
        return false;
    }

    public static boolean isAnalogPatchInstalled() {
        return false;
    }

    public static boolean isColorLabPatchInstalled() {
        return false;
    }

    public static String defaultColorLabLook() {
        return "OFF";
    }

    public static int defaultColorLabStrength() {
        return 75;
    }

    public static boolean isFreeOnlyPatchInstalled() {
        return false;
    }

    // -------------------------------------------------------------------------
    // Camera feedback patch-time defaults
    // -------------------------------------------------------------------------

    public static int defaultShutterVolumePercent() {
        return 75;
    }

    public static int defaultShutterPitchPercent() {
        return 100;
    }

    public static boolean defaultDisableReloadSound() {
        return false;
    }

    public static int defaultHapticStyle() {
        return CameraFeedbackHook.HAPTIC_DEFAULT;
    }

    // -------------------------------------------------------------------------
    // Photo export patch-time defaults
    // -------------------------------------------------------------------------

    public static String defaultExportTemplate() {
        return "NeoFilm_{date}_{time}_{preset}_{seq}";
    }

    public static String defaultExportAlbum() {
        return "Pictures/NeoFilm";
    }

    public static int defaultJpegQuality() {
        return 95;
    }

    // -------------------------------------------------------------------------
    // Camera preferences patch-time defaults
    // -------------------------------------------------------------------------

    public static boolean defaultRememberZoom() {
        return true;
    }

    public static boolean defaultRememberFlash() {
        return true;
    }

    // -------------------------------------------------------------------------
    // Analog imperfections patch-time defaults
    // -------------------------------------------------------------------------

    public static boolean defaultAnalogEnabled() {
        return true;
    }

    static final int RECOMMENDED_ANALOG_INTENSITY = 50;

    public static int defaultAnalogIntensity() {
        return RECOMMENDED_ANALOG_INTENSITY;
    }

    public static boolean defaultAnalogColorDrift() {
        return true;
    }

    public static boolean defaultAnalogOrganicDust() {
        return true;
    }

    public static boolean defaultAnalogEdgePatina() {
        return true;
    }

    public static boolean defaultAnalogOpticalVignette() {
        return true;
    }

    public static boolean defaultAnalogRandomize() {
        return false;
    }

    // -------------------------------------------------------------------------
    // Free-only mode patch-time defaults
    // -------------------------------------------------------------------------

    public static boolean defaultFreeOnlyMasterEnabled() {
        return true;
    }

    public static boolean defaultHideProPopups() {
        return true;
    }

    public static boolean defaultHideUpgradeBanners() {
        return true;
    }

    public static boolean defaultHideLockedPresets() {
        return true;
    }

    public static boolean defaultHideUnavailableRecipeControls() {
        return true;
    }

    public static boolean defaultHideUnavailableDarkroomFeatures() {
        return true;
    }

    public static boolean defaultHideUpgradeButtons() {
        return true;
    }

    public static boolean defaultRemovePremiumBadges() {
        return true;
    }

    public static boolean defaultCollapseEmptySpaces() {
        return true;
    }

    // -------------------------------------------------------------------------
    // Display helpers
    // -------------------------------------------------------------------------

    public static List<String> getInstalledPatchNames() {
        List<String> names = new ArrayList<String>();
        if (isSettingsPatchInstalled()) {
            names.add("FilmCraft settings");
        }
        if (isFeedbackPatchInstalled()) {
            names.add("Customize camera feedback");
        }
        if (isExportPatchInstalled()) {
            names.add("Custom export filenames");
        }
        if (isPreferencesPatchInstalled()) {
            names.add("Remember camera preferences");
        }
        if (isCameraInfoPatchInstalled()) {
            names.add("Camera hardware info");
        }
        if (isAnalogPatchInstalled()) {
            names.add("Analog imperfections");
        }
        if (isColorLabPatchInstalled()) {
            names.add("FilmCraft Color Lab");
        }
        if (isFreeOnlyPatchInstalled()) {
            names.add("Free-only mode");
        }
        return names;
    }

    public static String getSettingsEntrySubtitle() {
        int count = getInstalledPatchNames().size();
        if (count == 1) {
            return "v" + FILMCRAFT_VERSION + " • 1 patch active • Tap to configure";
        }
        return "v" + FILMCRAFT_VERSION + " • " + count + " patches active • Tap to configure";
    }
}
