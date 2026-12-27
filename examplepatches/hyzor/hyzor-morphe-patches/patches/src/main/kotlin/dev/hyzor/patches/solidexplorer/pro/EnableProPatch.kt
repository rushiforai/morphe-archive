package dev.hyzor.patches.solidexplorer.pro

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import dev.hyzor.patches.solidexplorer.shared.Constants.LICENSE_STATE
import dev.hyzor.patches.solidexplorer.shared.Constants.SOLID_EXPLORER_BETA
import dev.hyzor.patches.solidexplorer.shared.Constants.SOLID_EXPLORER_STABLE
import dev.hyzor.patches.util.addInstructionsBeforeReturn
import dev.hyzor.patches.util.enumConstantFieldName
import dev.hyzor.patches.util.fieldWrites

/**
 * Every licence check reads the state from one immutable record, `LicenseDetails`. Some compare
 * the raw field, so the patch rewrites the field in the constructor instead of a getter.
 *
 * With the state forged, the app skips `LicensingManager.initialize(...)`, and features gated on
 * its `isInitialized` flag stay hidden. The patch therefore also presets that flag.
 *
 * See docs/apps/solidexplorer.md for the states and the affected features.
 */
@Suppress("unused")
val enableProPatch = patch(
    name = "Enable Pro",
    description = "Enables the features locked behind the Pro subscription.",
    default = true,
) {
    compatibleWith(SOLID_EXPLORER_BETA, SOLID_EXPLORER_STABLE)

    execute {
        // Kotlin may add a second constructor for default arguments; only one writes the field.
        val (constructor, stateField) = LicenseDetailsToStringFingerprint.classDef.methods
            .filter { it.name == "<init>" }
            .firstNotNullOfOrNull { method -> method.licenseStateWrite()?.let { method to it } }
            ?: throw PatchException(
                "No LicenseDetails constructor writes a LicenseState field. Re-check the class " +
                    "matched by LicenseDetailsToStringFingerprint.",
            )
        constructor.forcePremiumState(
            stateField,
            subscriber = classDefBy(LICENSE_STATE).enumConstantFieldName("SUBSCRIBER"),
            premium = classDefBy(LICENSE_STATE).enumConstantFieldName("PREMIUM_PRO"),
        )

        val initialize = LicensingManagerInitializeFingerprint
        val initializedFlag = initialize.originalMethod.fieldWrites(Opcode.SPUT_BOOLEAN).singleOrNull()
            ?: throw PatchException(
                "LicensingManager.initialize() no longer writes exactly one boolean flag. Re-check " +
                    "LicensingManagerInitializeFingerprint.",
            )
        // <clinit> runs when the class loads, so the flag is set before anything can read it.
        initialize.classDef.methods.single { it.name == "<clinit>" }.addInstructionsBeforeReturn(
            """
                const/4 v0, 0x1
                sput-boolean v0, $initializedFlag
            """,
        )
    }
}

private fun Method.licenseStateWrite(): FieldReference? = fieldWrites(Opcode.IPUT_OBJECT).singleOrNull { it.type == LICENSE_STATE }

/**
 * Stores `PREMIUM_PRO` unless the state is `SUBSCRIBER`, so a real subscriber keeps their own UI.
 * The constructor may have a single local, so this reuses `p1` and `p2`, which are no longer read.
 */
private fun MutableMethod.forcePremiumState(
    stateField: FieldReference,
    subscriber: String,
    premium: String,
) = addInstructionsBeforeReturn(
    """
        iget-object p1, p0, $stateField
        sget-object p2, $LICENSE_STATE->$subscriber:$LICENSE_STATE
        if-eq p1, p2, :keep
        sget-object p1, $LICENSE_STATE->$premium:$LICENSE_STATE
        iput-object p1, p0, $stateField
        :keep
        nop
    """,
)
