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
    public static final String FILMCRAFT_VERSION = dev.filmcraft.extension.BuildConfig.FILMCRAFT_VERSION;

    enum Target {
        SUPPORTED_165("1.6.5", 52, true),
        SUPPORTED_166("1.6.6", 53, true),
        SUPPORTED_171("1.7.1", 55, true);

        final String version;
        final int code;
        final boolean supported;

        Target(String version, int code, boolean supported) {
            this.version = version;
            this.code = code;
            this.supported = supported;
        }

        static String status(String pkg, String version, int code) {
            if ("com.zerodev.neofilm".equals(pkg)) {
                for (Target t : values()) {
                    if (t.version.equals(version) && t.code == code) {
                        return t.supported ? "Supported" : "Testing candidate";
                    }
                }
            }
            return "Unverified";
        }
    }

    // Field names rewritten from the target Play info constructor by the settings patch.
    public static String updateAvailabilityField() { return "availability"; }
    public static String updateStatusField() { return "status"; }
    public static String flexibleIntentField() { return "flexible"; }
    public static String updateStartedField() { return "started"; }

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
