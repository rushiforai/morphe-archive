package app.bin0culars.extension.reddit;

import app.bin0culars.extension.reddit.settings.BinocularsMods;

public final class SkipMaturePostDialogPatch {

    private SkipMaturePostDialogPatch() {}

    public static boolean skipDialog(boolean shown) {
        return shown || BinocularsMods.isEnabled("skip_mature_post_dialog");
    }
}
