package at.libmatti.morphe.patches.tiny_apps

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_TINYAPPS;

@Suppress("unused")
val isProUserPatch = patch(name = "Enable Pro", description = "Enables the Pro plan for the user", default = true) {
    compatibleWith(COMPATIBILITY_TINYAPPS)
    // extendWith("extensions/tiny_apps/enable_pro.mpe")
    execute {
        PreferencesIsProUserFingerprint.method.returnEarly(true);
    }
}