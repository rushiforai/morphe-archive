package app.aj.cubes.patches.lockmeout.premium

import app.aj.cubes.patches.shared.Constants.LOCKMEOUT_COMPATIBILITY
import app.aj.cubes.patches.shared.gms.gmsCorePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private val makeDebuggablePatch = resourcePatch(
    description = "Sets android:debuggable=\"true\" in AndroidManifest.xml."
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val applicationNode = document
                .getElementsByTagName("application")
                .item(0) as Element

            applicationNode.setAttribute("android:debuggable", "true")
        }
    }
}

@Suppress("unused")
val lockMeOutPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Dynamically injects a return-early bypass into the main license gate and enables debugging (always up to date with latest version!)",
    default = true
) {
    compatibleWith(LOCKMEOUT_COMPATIBILITY)
    dependsOn(
        makeDebuggablePatch,
        gmsCorePatch,
    )

    execute {
        IsPremiumLicenseCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}
