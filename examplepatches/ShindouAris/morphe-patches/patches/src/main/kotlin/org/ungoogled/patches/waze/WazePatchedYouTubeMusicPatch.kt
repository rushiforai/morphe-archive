package org.ungoogled.patches.waze

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_WAZE

private const val SDK_CLASS = "com/waze/sdk/SdkConfiguration"
private const val MUSIC_APPS = "Lcom/waze/gw/PatchedMusicApps;"

/** Uses Waze's audio SDK partner registration to support compatible YouTube Music variants. */
val wazePatchedYouTubeMusicPatch = bytecodePatch(
    name = "Patched YouTube Music",
    description = "Adds installed Morphe or ReVanced YouTube Music builds that expose the Waze audio SDK.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    dependsOn(wazeModPatch)

    execute {
        findWazeMethod(SDK_CLASS, "updateAppList()V").apply {
            val body = implementation ?: throw PatchException("Waze audio partner list has no implementation")
            val code = body.instructions.toList()
            val call = code.indexOfFirst { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "L$SDK_CLASS;" && ref.name == "getPartners" &&
                    ref.parameterTypes.isEmpty() && ref.returnType == "Ljava/util/List;"
            }
            val result = code.getOrNull(call + 1)
            val contextRegister = body.registerCount - 1 // v9 is assigned later when building each app config.
            if (call < 0 || result?.opcode != Opcode.MOVE_RESULT_OBJECT || contextRegister != 9) {
                throw PatchException("Waze audio partner list has an unexpected implementation")
            }
            val partnersRegister = (result as OneRegisterInstruction).registerA
            if (partnersRegister != 2) throw PatchException("Waze audio partner list has an unexpected result register")

            addInstructions(
                call + 2,
                """
                    invoke-static {}, Lcom/waze/ls;->a()Landroid/content/Context;
                    move-result-object v$contextRegister
                    invoke-static {v$contextRegister, v$partnersRegister}, $MUSIC_APPS->addPartners(Landroid/content/Context;Ljava/util/List;)Ljava/util/List;
                    move-result-object v$partnersRegister
                """,
            )
        }

        findWazeMethod(SDK_CLASS, "getCustomizedAppIconUrl(Landroid/content/res/Resources;Ljava/lang/String;)Ljava/lang/String;")
            .addInstructions(
                0,
                """
                    invoke-static {p1}, $MUSIC_APPS->iconPackage(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p1
                """,
            )
    }
}
