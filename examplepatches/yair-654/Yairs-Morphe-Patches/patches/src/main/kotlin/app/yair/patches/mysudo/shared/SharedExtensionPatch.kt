package app.yair.patches.mysudo.shared

import app.morphe.patcher.patch.patch

/** Package of the Java code in extensions/mysudo, as a smali type prefix. */
internal const val EXTENSION = "Lapp/yair/extension/mysudo"

/**
 * Adds the patches' own Java code (extensions/mysudo) to the app.
 * It has no name, so Morphe Manager doesn't list it: other patches pull it in with dependsOn().
 */
internal val sharedExtensionPatch = patch {
    extendWith("extensions/mysudo.mpe")
}
