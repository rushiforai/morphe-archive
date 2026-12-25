package app.morphe.patches.google.microg

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.google.common.VersionHookRegistry

// Resolve the option at patch time. Both providers may be installed in the same profile.
val microgProviderPatch = rawResourcePatch(
    name = "MicroG Provider",
    description = "Select the same provider for Google and Gemini. Switching providers requires signing in again.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility(
        "com.google.android.googlequicksearchbox", "com.google.android.apps.bard"
    ))
    stringOption(
        key = "microgProvider", title = "MicroG version", required = true,
        description = "Use MicroG RE for 7.x or Morphe MicroG for 8.x.",
        default = "auto",
        values = linkedMapOf("Automatic (installed microG)" to "auto", "MicroG RE (7.x)" to "app.revanced", "Morphe MicroG (8.x)" to "app.morphe")
    )
    execute { microgVendor() }
}

internal fun microgVendor(): String = when (val vendor = microgProviderPatch.options["microgProvider"]?.value) {
    "app.revanced", "app.morphe" -> vendor.toString()
    "auto" -> "app.revanced"
    else -> error("Unsupported MicroG provider: $vendor")
}

internal fun microgAuto() = microgProviderPatch.options["microgProvider"].value == "auto"

internal fun microgPackage() = "${microgVendor()}.android.gms"

internal fun microgExtension(file: String): String =
    when {
        microgAuto() -> "extensions/auto/$file"
        microgVendor() == "app.morphe" -> "extensions/morphe8/$file"
        else -> "extensions/$file"
    }
