package app.morphe.patches.lawnchair.discover

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val CONNECT_ERROR_STRING = "Unable to connect to overlay service"
private const val BIND_SERVICE_METHOD =
    "Landroid/content/Context;->bindService(Landroid/content/Intent;Landroid/content/ServiceConnection;I)Z"

// Context.BIND_ALLOW_ACTIVITY_STARTS (API 34+)
private const val BIND_ALLOW_ACTIVITY_STARTS = 0x200
private const val API_UPSIDE_DOWN_CAKE = 34

@Suppress("unused")
val lawnchairAllowActivityStartsPatch = patch(
    name = "Allow Discover activity starts (Android 14-17 QPR1)",
    description = "Adds Context.BIND_ALLOW_ACTIVITY_STARTS when binding the Discover overlay service so card taps can launch activities on Android 14 through Android 17 QPR1. For Android 17 QPR2+, use a Lawnchair build with transaction 30 relay support (PR #7694).",
    default = false,
) {
    compatibleWith(
        Compatibility(packageName = "app.lawnchair", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.nightly", name = "Lawnchair Nightly"),
        Compatibility(packageName = "app.lawnchair.play", name = "Lawnchair"),
        Compatibility(packageName = "app.lawnchair.debug", name = "Lawnchair Debug"),
    )

    execute {
        val candidateClasses = classDefByStrings(CONNECT_ERROR_STRING)
        val targetClassDef = candidateClasses.firstOrNull { classDef ->
            classDef.methods.any { method ->
                val insns = method.implementation?.instructions ?: return@any false
                var hasErrorString = false
                var hasBindService = false
                for (insn in insns) {
                    if ((insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((insn as ReferenceInstruction).reference as? StringReference)?.string == CONNECT_ERROR_STRING
                    ) {
                        hasErrorString = true
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL) {
                        val ref = (insn as ReferenceInstruction).reference as? MethodReference
                        if (ref?.toString() == BIND_SERVICE_METHOD) {
                            hasBindService = true
                        }
                    }
                }
                hasErrorString && hasBindService
            }
        } ?: throw PatchException("Could not find Lawnchair BaseClientService.connect()")

        val mutableClass = mutableClassDefBy(targetClassDef)
        val connectMethod = mutableClass.methods.firstOrNull { method ->
            method.instructions.any { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as ReferenceInstruction).reference as? MethodReference)?.toString() == BIND_SERVICE_METHOD
            }
        } ?: throw PatchException("Could not locate bindService() in ${targetClassDef.type}")

        val insns = connectMethod.instructions
        val bindIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as ReferenceInstruction).reference as? MethodReference)?.toString() == BIND_SERVICE_METHOD
        }
        if (bindIdx < 0) {
            throw PatchException("Could not locate bindService() index in ${targetClassDef.type}")
        }

        val bindInsn = insns[bindIdx] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected bindService() instruction format in ${targetClassDef.type}")
        // invoke-virtual {thisCtx, intent, conn, flags}, Context->bindService(...)
        val flagsReg = bindInsn.registerF

        // Patch at the bindService() call site instead of <init> because R8 shrinks mFlags to byte.
        connectMethod.addInstructions(
            bindIdx,
            """
                sget t0, Landroid/os/Build${'$'}VERSION;->SDK_INT:I
                const/16 t1, $API_UPSIDE_DOWN_CAKE
                if-lt t0, t1, :skip_bind_allow_activity_starts
                or-int/lit16 v$flagsReg, v$flagsReg, $BIND_ALLOW_ACTIVITY_STARTS
                :skip_bind_allow_activity_starts
                nop
            """.trimIndent(),
        )
    }
}
