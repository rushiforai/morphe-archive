package semicoloncolonel.mobilestream.patches.shared.misc.gms

import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchBuilder
import app.morphe.patcher.patch.stringOption

// The vendor id is the start of microG's package name, permissions, intent
// actions, provider authorities, and account type.
//
// Morphe MicroG 8 changed it from app.revanced to app.morphe and installs
// beside version 7. ReVanced GmsCore still uses app.revanced. A patched app
// can only talk to the one it was patched for.
internal const val MICROG_VENDOR = "app.morphe"
private const val LEGACY_MICROG_VENDOR = "app.revanced"

/** Which microG the patched app signs in through. The value is its vendor id. */
internal fun PatchBuilder<*>.microGVersionOption(): Option<String> = stringOption(
    key = "microGVersion",
    default = MICROG_VENDOR,
    values = mapOf(
        "MicroG 8 or newer" to MICROG_VENDOR,
        "MicroG 7 or ReVanced GmsCore" to LEGACY_MICROG_VENDOR,
    ),
    title = "MicroG version",
    description = "The MicroG app installed on your phone. MicroG 8 has a new package name, so an app " +
        "patched for one version does not work with the other.",
    required = true,
) {
    it == MICROG_VENDOR || it == LEGACY_MICROG_VENDOR
}
