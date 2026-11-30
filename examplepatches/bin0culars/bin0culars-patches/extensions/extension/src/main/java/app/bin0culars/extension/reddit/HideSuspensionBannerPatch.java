package app.bin0culars.extension.reddit;

import app.bin0culars.extension.reddit.settings.BinocularsMods;

public final class HideSuspensionBannerPatch {

    private HideSuspensionBannerPatch() {}

    public static boolean isEnabled() {
        return BinocularsMods.isEnabled("hide_suspension_banner");
    }
}
