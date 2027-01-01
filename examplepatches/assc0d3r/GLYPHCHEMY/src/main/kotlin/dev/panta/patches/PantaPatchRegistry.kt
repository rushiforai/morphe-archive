package dev.panta.patches

import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.resourcePatch
import dev.panta.patches.branding.pantaRebrandResourcePatch
import dev.panta.patches.offline.pantaOfflineResourcePatch
import dev.panta.patches.theme.pantaScienceThemeResourcePatch

val pantaScienceThemePatch = resourcePatch(
    name = "Panta Science Theme",
    description = "Add a built-in deep blue color theme to Gboard.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(pantaScienceThemeResourcePatch)
}

val pantaBrandingPatch = resourcePatch(
    name = "Panta Branding",
    description = "Apply Panta launcher icon and labels across settings and keyboard UI.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(pantaRebrandResourcePatch)
}

// Off unless chosen (Morphe's Expert mode): voice typing, GIF search and language packs stop
// working without the network.
val pantaOfflinePatch = resourcePatch(
    name = "Panta Offline Mode",
    description = "Remove the INTERNET permission: the keyboard cannot connect to any server. " +
        "Online voice typing, GIF and sticker search and language pack downloads stop working.",
    default = true,
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(pantaOfflineResourcePatch)
}

internal val pantaPublishedPatches: Set<Patch> = linkedSetOf(
    pantaScienceThemePatch,
    pantaBrandingPatch,
    pantaOfflinePatch,
)
