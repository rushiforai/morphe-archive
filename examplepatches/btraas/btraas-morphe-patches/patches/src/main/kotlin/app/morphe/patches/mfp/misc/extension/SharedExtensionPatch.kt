package app.morphe.patches.mfp.misc.extension

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.extension.activityOnCreateExtensionHook
import app.morphe.patches.all.misc.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val IDENTITY_PROVIDER_EXTENSION_CLASS = "Lapp/morphe/extension/mfp/patches/IdentityProviderPatch;"

internal val mfpApplicationOnCreateHook = activityOnCreateExtensionHook(
    activityClassType = "Lcom/myfitnesspal/app/MyFitnessPalApp;"
)

/** The sign-in data provider's authority for an app id: "io.uacf.identity.provider." + app id. */
internal object IdentityProviderAuthorityFingerprint : Fingerprint(
    definingClass = "Lio/uacf/identity/sdk/contentProvider/UacfIdentityContentProvider\$Companion;",
    name = "getAuthority",
    returnType = "Ljava/lang/String;",
)

private val mfpExtensionPatch = sharedExtensionPatch(
    listOf("mfp"),
    mfpApplicationOnCreateHook
)

val sharedExtensionPatch = bytecodePatch {
    dependsOn(mfpExtensionPatch)

    execute {
        // "Clone app" and "Allow side-by-side install" rename the sign-in data provider, but the
        // sign-in code builds its authority from the original name. Without this, signing in
        // fails with "Unable to connect to the server". Use the authority the app declares.
        IdentityProviderAuthorityFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val register = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstructions(
                returnIndex,
                """
                    invoke-static { v$register }, $IDENTITY_PROVIDER_EXTENSION_CLASS->authority(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$register
                """
            )
        }
    }
}
