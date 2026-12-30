package app.template.patches.all.versioncode

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.resourcePatch

// Universal patch (no compatibleWith: applies to any app, so it is opt-in), issue #280.
//
// The Play Store only offers an update when its version code is higher than the installed one,
// so a patched app whose manifest says 2147483647 (the largest version code Android accepts) is
// never offered one and cannot be updated over by accident. Installing the next patched build
// still works when that build carries the same version code too: Android refuses only a lower
// version code, not an equal one. The versionName (what the app and Morphe show) stays as it is.
val changeVersionCodePatch = resourcePatch(
    name = "Change version code",
    description = "Raises the app's version code so the Play Store stops offering updates. Use it in every later build too, or the update will not install.",
    default = false,
) {
    // A mounted (root) install keeps the stock app installed and only puts the patched file over it: Android goes on with
    // the manifest it read from the stock app (#222, #289), version code included, so this patch would do nothing there.
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.DISABLED
    }

    val versionCode = intOption(
        key = "versionCode",
        default = Int.MAX_VALUE,
        title = "Version code",
        description = "The version code to set. The default is the highest one Android accepts.",
        required = true,
    ) { it != null && it >= 1 }

    execute {
        val code = versionCode.value ?: throw PatchException("Change version code: no version code")
        if (code < 1) throw PatchException("Change version code: the version code must be at least 1")
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            if (manifest.tagName != "manifest") throw PatchException("AndroidManifest.xml has no <manifest> root")
            manifest.setAttribute("android:versionCode", code.toString())
        }
    }
}
