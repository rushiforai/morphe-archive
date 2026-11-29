package app.mrcool.patches.smartlauncher.shared

import app.morphe.patcher.patch.bytecodePatch

internal val smartLauncherExtensionPatch = bytecodePatch {
    extendWith("extensions/smartlauncher.mpe")
}
