package arpit.morphe.patches.macrofactor.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.extension.sharedExtensionPatch
import app.morphe.patches.all.misc.fix.changepackageinstaller.changePackageInstallerPatch
import arpit.morphe.patches.macrofactor.shared.Constants.COMPATIBILITY_MACROFACTOR_WORKOUTS
import arpit.morphe.patches.macrofactor.shared.injectCustomerInfoHook
import arpit.morphe.patches.macrofactor.signature.signatureHashSpoofPatch
import arpit.morphe.util.requireRootMount

private const val EXTENSION_CLASS = "Larpit/morphe/extension/macrofactor/premium/UnlockPremiumPatch;"

// Extension loading only. No activity context hook: 1.5.0 renamed the Flutter activity
// (`MainActivity` extends `Lyf2;` and declares no `onCreate`), and `updateCustomerInfo`
// is context-free, so a context would be unused anyway.
// Workouts 1.5.0 only: MacroFactor diet (com.sbs.diet) has its own patch and extension.
internal val extensionPatch = sharedExtensionPatch("macrofactor")

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium (Root)",
    description = "Unlocks all premium features. Requires root: the patched build must " +
        "be mounted over the genuine Play-signed install - a re-signed sideload " +
        "will not work.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MACROFACTOR_WORKOUTS)

    availability(requireRootMount)

    dependsOn(
        extensionPatch,
        signatureHashSpoofPatch,
        changePackageInstallerPatch()
    )

    execute {
        injectCustomerInfoHook(EXTENSION_CLASS)
    }
}
