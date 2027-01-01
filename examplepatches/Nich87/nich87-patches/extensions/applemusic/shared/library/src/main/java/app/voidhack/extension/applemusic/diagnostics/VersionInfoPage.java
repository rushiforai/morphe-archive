package app.voidhack.extension.applemusic.diagnostics;

import android.app.Activity;

import static app.voidhack.extension.applemusic.settings.PatchSettings.label;

final class VersionInfoPage extends LogViewerPage {
    VersionInfoPage(Activity activity) {
        super(activity, "version_info", () -> BuildInfo.load(activity).report(label(activity, "applied_patches")));
    }
}
