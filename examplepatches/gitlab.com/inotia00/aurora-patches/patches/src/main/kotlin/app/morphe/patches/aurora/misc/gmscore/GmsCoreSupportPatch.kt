package app.morphe.patches.aurora.misc.gmscore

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

internal const val EXTENSION_CLASS = "Lapp/morphe/extension/aurora/patches/GmsCoreSupportPatch;"

internal const val GOOGLE_ACCOUNT_TYPE = "com.google"

/**
 * Old vendor id for maximum backwards compatibility.
 */
private const val GMS_CORE_VENDOR_GROUP_ID = "app.revanced"

private const val PACKAGE_NAME_REGEX_PATTERN = "^[a-z]\\w*(\\.[a-z]\\w*)+$"

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Allow sign-in via MicroG-RE."
) {
    compatibleWith(*COMPATIBILITY_AURORA)
    extendWith("extensions/extension.mpe")

    val gmsCoreVendorGroupIdOption by stringOption(
        key = "gmsCoreVendorGroupId",
        default = GMS_CORE_VENDOR_GROUP_ID,
        title = "GmsCore vendor group ID",
        description = "The vendor's group ID for GmsCore. " +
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

        val gmsCoreVendorGroupId = gmsCoreVendorGroupIdOption
            ?: GMS_CORE_VENDOR_GROUP_ID

        GmsCoreSupportFingerprint.method.returnEarly(gmsCoreVendorGroupId)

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
                        ImmutableStringReference(gmsCoreVendorGroupId),
                    ),
                )
            }
        }
    }
}


