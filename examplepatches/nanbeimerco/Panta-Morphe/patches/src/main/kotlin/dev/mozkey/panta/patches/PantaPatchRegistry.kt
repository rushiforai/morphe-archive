package dev.mozkey.panta.patches

import com.akshaykadam.pixelboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import com.akshaykadam.pixelboard.patches.shared.Patch
import com.akshaykadam.pixelboard.patches.shared.resourcePatch
import com.akshaykadam.pixelboard.patches.shared.stringOption
import dev.mozkey.panta.patches.branding.pantaRebrandResourcePatch
import dev.mozkey.panta.patches.engine.mozkeyEngineBridgePatch
import dev.mozkey.panta.patches.engine.mozkeyNativeLibsResourcePatch
import dev.mozkey.panta.patches.engine.mozkeySegmentStripPatch
import dev.mozkey.panta.patches.engine.mozkeySoftCommitPatch
import dev.mozkey.panta.patches.offline.pantaOfflineResourcePatch
import dev.mozkey.panta.patches.settings.mozkeySettingsResourcePatch
import dev.mozkey.panta.patches.theme.pantaScienceThemeResourcePatch

val pantaMozkeyEnginePatch = resourcePatch(
    name = "Mozkey Japanese Engine",
    description = "Replace Gboard's Japanese IME engine with Mozkey + Zenz neural conversion, " +
        "SoftCommit, SegmentStrip, and built-in Mozkey Settings (dictionary & Zenz model downloadable in-app).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    val mozcDataPath = stringOption(
        key = "mozc_data_path",
        title = "Optional mozc.data path",
        description = "Optional local path to mozc.data to embed at patch time. " +
            "Leave empty to download or import mozc.data from Mozkey Settings after installation.",
        required = false,
    )
    val zenzModelPath = stringOption(
        key = "zenz_model_path",
        title = "Optional zenz.gguf path",
        description = "Optional local path to zenz.gguf to embed at patch time. " +
            "Leave empty to download or import zenz.gguf from Mozkey Settings after installation.",
        required = false,
    )

    dependsOn(
        mozkeyEngineBridgePatch,
        mozkeySoftCommitPatch,
        mozkeySegmentStripPatch,
        mozkeyNativeLibsResourcePatch(
            mozcDataPathProvider = { mozcDataPath.value },
            zenzModelPathProvider = { zenzModelPath.value },
        ),
        mozkeySettingsResourcePatch,
    )
}

val pantaScienceThemePatch = resourcePatch(
    name = "Panta Science Theme",
    description = "Add a built-in deep blue color theme to Gboard.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(pantaScienceThemeResourcePatch)
}

val pantaBrandingPatch = resourcePatch(
    name = "Panta Branding",
    description = "Apply Panta launcher icon and labels across settings and keyboard UI.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(pantaRebrandResourcePatch)
}

// Off unless chosen (Morphe's Expert mode): voice typing, GIF search, language packs and the
// in-app dictionary and model downloads stop working without the network.
val pantaOfflinePatch = resourcePatch(
    name = "Panta Offline Mode",
    description = "Remove the INTERNET permission: the keyboard cannot connect to any server. " +
        "Online voice typing, GIF and sticker search, language pack downloads and in-app " +
        "dictionary/model downloads stop working (import those files from storage instead).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(pantaOfflineResourcePatch)
}

internal val pantaPublishedPatches: Set<Patch<*>> = linkedSetOf(
    pantaMozkeyEnginePatch,
    pantaScienceThemePatch,
    pantaBrandingPatch,
    pantaOfflinePatch,
)
