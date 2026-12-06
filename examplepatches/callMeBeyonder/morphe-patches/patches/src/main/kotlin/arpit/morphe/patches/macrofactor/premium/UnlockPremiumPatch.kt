package arpit.morphe.patches.macrofactor.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.extension.sharedExtensionPatch
import app.morphe.patches.all.misc.fix.changepackageinstaller.changePackageInstallerPatch
import arpit.morphe.patches.macrofactor.diet.premium.BuildCustomerInfoShapeFingerprint
import arpit.morphe.patches.macrofactor.shared.Constants.COMPATIBILITY_MACROFACTOR_WORKOUTS
import arpit.morphe.patches.macrofactor.signature.signatureHashSpoofPatch
import arpit.morphe.util.requireRootMount
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS = "Larpit/morphe/extension/macrofactor/premium/UnlockPremiumPatch;"

// Extension loading only. No activity context hook: 1.5.0 renamed the Flutter activity
// (`MainActivity` extends `Lyf2;` and declares no `onCreate`), and `updateCustomerInfo`
// is context-free, so a context would be unused anyway.
// `internal` so the sibling MacroFactor (com.sbs.diet) patch can reuse the same
// extension instance instead of declaring a duplicate helper patch.
internal val extensionPatch = sharedExtensionPatch("macrofactor")

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium (Root)",
    description = "Unlocks all premium features. Requires root: the patched build must " +
        "be mounted over the genuine Play-signed install — a re-signed sideload " +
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
        // Intercepts every production CustomerInfo parse path (online, offline and
        // cached) because all of them funnel into this 5-arg overload, and rewrites
        // the subscriber JSON before the SDK reads it.
        //
        // Resolved by shape first (R8 renames RevenueCat on 1.5.0), falling back to
        // the RevenueCat name for older builds. invoke-static writes no registers, so
        // injecting at index 0 is safe either way.
        // - 1.5.0: `sf9.b(...)`, `public static`, `.registers 22`; the JSONObject body
        //   is p0 (= v17), so 35c `invoke-static { p0 }` cannot encode it and
        //   `/range` is required.
        // - 1.4.3: instance method, the JSONObject body is p1.
        val customerInfoBuilder = BuildCustomerInfoShapeFingerprint.matchOrNull()?.method
            ?: BuildCustomerInfoFingerprint.matchOrNull()?.method
            ?: throw PatchException("CustomerInfo factory method not found")

        val jsonRegister = if (AccessFlags.STATIC.isSet(customerInfoBuilder.accessFlags)) "p0" else "p1"

        customerInfoBuilder.addInstructions(
            0,
            """
                invoke-static/range { $jsonRegister .. $jsonRegister }, ${EXTENSION_CLASS}->updateCustomerInfo(Lorg/json/JSONObject;)V
            """
        )
    }
}
