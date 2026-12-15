package local.moovit.misc.user

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import local.moovit.MOOVIT_COMPATIBILITY
import local.moovit.MOOVIT_PACKAGE_NAME

@Suppress("unused")
val spoofStoreApplicationIdPatch = patch(
    name = "Spoof Moovit store application ID",
    description = "Spoofs the storeApplicationId sent in create-user requests.",
    default = true,
) {
    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        CreateUserRemoteMethod.method.apply {
            val getPackageNameIndex = instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference.toString() == "Landroid/content/Context;->getPackageName()Ljava/lang/String;"
            }
            if (getPackageNameIndex < 0) {
                throw PatchException("Could not find create-user package name lookup")
            }

            val moveResultIndex = getPackageNameIndex + 1
            val moveResultInstruction = getInstruction<OneRegisterInstruction>(moveResultIndex)

            if (moveResultInstruction.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException("Could not find create-user package name result register")
            }

            replaceInstruction(
                moveResultIndex,
                "const-string v${moveResultInstruction.registerA}, \"$MOOVIT_PACKAGE_NAME\"",
            )
        }
    }
}
