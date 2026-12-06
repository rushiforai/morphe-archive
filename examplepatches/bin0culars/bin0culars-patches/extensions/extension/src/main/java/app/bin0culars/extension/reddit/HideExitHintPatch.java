package app.bin0culars.extension.reddit;

import app.bin0culars.extension.reddit.settings.BinocularsMods;

public final class HideExitHintPatch {
    private HideExitHintPatch() {}

    public static boolean hideExitHint() {
        return BinocularsMods.isEnabled("hide_exit_hint");
    }
}
