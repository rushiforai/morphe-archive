package app.yair.patches.runcam.shared

import app.morphe.patcher.patch.patch

/** Package of the Java code in extensions/runcam, as a smali type prefix. */
internal const val EXTENSION = "Lapp/yair/extension/runcam"

/**
 * Adds the patches' own Java code (extensions/runcam) to the app.
 * It has no name, so Morphe Manager doesn't list it: other patches pull it in with dependsOn().
 */
internal val sharedExtensionPatch = patch {
    extendWith("extensions/runcam.mpe")
}
