package app.purepatches.pure.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.purepatches.pure.settings.patchesSettingsPatch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import app.purepatches.pure.shared.PREFS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags

private const val ACCESS_TYPE = "Lapp/pure/core/accessManager/model/AccessType;"

internal object FeatureAccessTypeFingerprint : Fingerprint(
    returnType = ACCESS_TYPE,
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(definingClass = ACCESS_TYPE, type = ACCESS_TYPE, name = "f")
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) }
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Treats your account as fully subscribed inside the app. Features the server " +
        "checks again on its side may still stay limited.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    dependsOn(patchesSettingsPatch)

    execute {
        FeatureAccessTypeFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->premium()Z
                move-result t0
                if-eqz t0, :vs_off
                sget-object p0, $ACCESS_TYPE->f:$ACCESS_TYPE
                return-object p0
                :vs_off
            """
        )
    }
}
