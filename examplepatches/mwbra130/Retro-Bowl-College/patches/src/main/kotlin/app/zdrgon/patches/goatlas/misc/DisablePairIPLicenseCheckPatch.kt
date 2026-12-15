package app.zdrgon.patches.goatlas.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.goatlas.shared.Constants.COMPATIBILITY_GOATLAS
import app.zdrgon.patches.goatlas.shared.Strings
import com.android.tools.smali.dexlib2.AccessFlags
import java.util.logging.Logger

private object InitializeLicenseCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf(
        Strings.DISABLE_PAIRIP_LICENSE_CLIENT_STRING,
        Strings.DISABLE_PAIRIP_NULL_CONTEXT_STRING,
        Strings.DISABLE_PAIRIP_ISOLATED_PROCESS_STRING,
    ),
)

@Suppress("unused")
val disablePairIPLicenseCheckPatch = bytecodePatch(
    name = Strings.DISABLE_PAIRIP_NAME,
    description = Strings.DISABLE_PAIRIP_DESCRIPTION,
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOATLAS)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        InitializeLicenseCheckFingerprint.method.addInstructions(0, "return-void")
        logger.info(Strings.DISABLE_PAIRIP_LOG_DISABLED)
    }
}
