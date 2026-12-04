package app.template.patches.acode

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * The native provider and Cordova bridge in this target are from the released 1.13.5 APK.
 * Newer post-Cordova builds need separate verification before being added here.
 */
internal val acodeCompatibility = Compatibility(
    name = "Acode",
    packageName = "com.foxdebug.acode",
    targets = listOf(AppTarget(version = "1.13.5")),
)
