package app.template.patches.nagarik.rootbeer

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP

@Suppress("unused")
val bypassRootBeerCheckPatch = patch(
    name = "Bypass RootBeer root check",
    description = "Makes the RootBeer root check always return false.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        RootBeerRootCheckFingerprint.method.returnEarly(false)
    }
}
