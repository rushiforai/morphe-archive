package app.morphe.patches.vix.misc

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import app.morphe.util.indexOfFirstStringInstruction
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BASE_VIEWS_PACKAGE_PREFIX = "Lcom/univision/descarga/ui/views/base/"

@Suppress("unused")
val bypassForcedUpdatePatch = patch(
    name = "Bypass forced app update",
    description = "Prevents SplashScreenFragment and MainScreenFragment from displaying the blocking AppUpdateDialog.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.vix())

    execute {
        val updateDialogClass = mutableClassDefBy(AppUpdateDialogFingerprint.classDef.type)
        val updateDialogType = updateDialogClass.type

        // Block AppUpdateDialog itself from committing its DialogFragment transaction (covers SplashScreenFragment, MainScreenFragment, etc.).
        val showMethod = updateDialogClass.methods.singleOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.size == 2 &&
                method.parameterTypes[1] == "Ljava/lang/String;" &&
                method.indexOfFirstStringInstruction("manager") >= 0
        } ?: throw PatchException("Could not locate AppUpdateDialog.show() in $updateDialogType")
        showMethod.returnEarly()

        // Confirm AppUpdateDialog is the call target before suppressing the splash presenter method.
        val splashMethod = SplashShowUpdateDialogFingerprint.method
        val showsUpdateDialog = splashMethod.instructions.any { insn ->
            insn.getReference<MethodReference>()?.definingClass == updateDialogType
        }
        if (!showsUpdateDialog) {
            throw PatchException("SplashScreenFragment update dialog caller does not target $updateDialogType")
        }
        splashMethod.returnEarly()

        RequireUpgradeCheckFingerprint.method.apply {
            val insns = instructions.toList()
            val storeIndex = insns.indexOfFirst { insn ->
                val ref = insn.getReference<MethodReference>() ?: return@indexOfFirst false
                ref.definingClass.startsWith(BASE_VIEWS_PACKAGE_PREFIX) &&
                    ref.returnType == "V" &&
                    ref.parameterTypes == listOf("Ljava/lang/Boolean;")
            }
            if (storeIndex < 0) {
                throw PatchException("Could not find require-upgrade setter call in $definingClass->$name")
            }
            val callInsn = insns[storeIndex] as? FiveRegisterInstruction
                ?: throw PatchException("Unexpected require-upgrade setter format in $definingClass->$name")
            val flagReg = callInsn.registerD
            addInstructions(
                storeIndex,
                """
                    const/4 v0, 0x0
                    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                    move-result-object v$flagReg
                """.trimIndent(),
            )
        }
    }
}