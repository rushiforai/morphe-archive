package app.southstar21.extension.instagram;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.southstar21.extension.instagram.ads.HideAdsPatch;
import app.southstar21.extension.instagram.consciousgate.ConsciousGatePatch;
import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.look.LookPatch;
import app.southstar21.extension.instagram.mascot.MascotPatch;
import app.southstar21.extension.instagram.navbuttons.HideNavigationButtonsPatch;
import app.southstar21.extension.instagram.profilepicture.ViewProfilePicturePatch;
import app.southstar21.extension.instagram.reels.DisableReelsPatch;
import app.southstar21.extension.instagram.settings.PatchSettings;

/**
 * Every patch with settings. Kept here, above the patches, so the settings model they all use
 * doesn't depend on any of them.
 */
public final class PatchRegistry {
    private PatchRegistry() {
    }

    /**
     * Every patch with settings, in menu order. Add new patches here.
     * A method rather than a field so patch classes load only when the menu needs them.
     */
    private static List<PatchSettings> all() {
        return Arrays.asList(
                LiquidGlassNavBarPatch.SETTINGS,
                LiquidGlassNavBarPatch.EFFECTS,
                LookPatch.SETTINGS,
                HideNavigationButtonsPatch.SETTINGS,
                DisableReelsPatch.SETTINGS,
                HideAdsPatch.SETTINGS,
                ConsciousGatePatch.SETTINGS,
                MascotPatch.SETTINGS,
                ViewProfilePicturePatch.SETTINGS
        );
    }

    /** Patches that were selected in Morphe Manager when patching. */
    public static List<PatchSettings> includedPatches() {
        List<PatchSettings> included = new ArrayList<>();
        for (PatchSettings patch : all()) {
            if (patch.isIncluded()) included.add(patch);
        }
        return included;
    }
}
