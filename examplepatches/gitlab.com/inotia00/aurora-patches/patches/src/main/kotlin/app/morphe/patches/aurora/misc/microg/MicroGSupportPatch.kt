package app.morphe.patches.aurora.misc.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.aurora.shared.Constants.COMPATIBILITY_AURORA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

internal const val EXTENSION_CLASS = "Lapp/morphe/extension/aurora/patches/MicroGSupportPatch;"

 /**
 * Account type of Morphe MicroG 8.0+.
 */
private const val MICROG_ACCOUNT_TYPE = "app.morphe"

/**
 * Account type of MicroG-RE 7.6.2.
 */
private const val MICROG_LEGACY_ACCOUNT_TYPE = "app.revanced"

private const val PACKAGE_NAME_REGEX_PATTERN = "^[a-z]\\w*(\\.[a-z]\\w*)+$"

@Suppress("unused")
val microGSupportPatch = patch(
    name = "MicroG support",
    description = "Allow sign-in via Morphe MicroG."
) {
    compatibleWith(*COMPATIBILITY_AURORA)
    extendWith("extensions/extension.mpe")

    val microGAccountTypeOption by stringOption(
        key = "microGAccountType",
        default = MICROG_ACCOUNT_TYPE,
        values =
            mapOf(
                "Morphe MicroG 8+" to MICROG_ACCOUNT_TYPE,
                "MicroG-RE 7.6.2" to MICROG_LEGACY_ACCOUNT_TYPE,
            ),
        title = "MicroG account type",
        description = "The account type is a unique string token that corresponds to an authenticator and the valid domain for that account. " +
                "Do not change this option, if you do not know what you are doing.",
        required = true,
    ) { it!!.matches(Regex(PACKAGE_NAME_REGEX_PATTERN)) }

    execute {
        HasSupportedMicroGVariantFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->isRemoteAuthSupported(Landroid/content/Context;)Z
                move-result v0
                return v0
            """
        )

        val microGAccountType = microGAccountTypeOption
            ?: MICROG_ACCOUNT_TYPE

        MicroGAccountTypeFingerprint.method.returnEarly(microGAccountType)

        listOf(
            SystemGoogleAccountEmailsFingerprint,
            RequestAuthTokenFingerprint
        ).forEach { fingerprint ->
            fingerprint.let {
                val match = it.instructionMatches.first()

                it.method.replaceInstruction(
                    match.index,
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        (match.instruction as OneRegisterInstruction).registerA,
                        ImmutableStringReference(microGAccountType),
                    ),
                )
            }
        }
    }
}


