package io.github.kubkain.patches.rutube.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import io.github.kubkain.patches.rutube.shared.Constants.COMPATIBILITY_RUTUBE

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Stops the bundled ad SDK from starting up, so banner ads and " +
        "pre-roll video ads never load.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RUTUBE)

    execute {
        // Bail out before the SDK kernel gets constructed. The banner APIs and the
        // VAST loader are both resolved off that kernel, so once we skip building it
        // nothing in the ad stack can be reached.
        //
        // There is already a branch in this method that returns without building
        // anything: it checks a static `isInitializeCalled` flag and exits early if
        // the SDK was started once before. That does not by itself prove skipping is
        // harmless (normally the kernel is in place by the time callers touch it), so
        // confirm this one by actually launching the app, not by the patch applying.
        AdSdkInitializeFingerprint.method.addInstruction(0, "return-void")
    }
}
