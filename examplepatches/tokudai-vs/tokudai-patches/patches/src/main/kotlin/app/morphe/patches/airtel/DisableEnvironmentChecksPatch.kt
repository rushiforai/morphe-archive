/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

private val nativeCheckTargets = setOf(
    "Lcom/nativeRootChecker/RootCheckerNative;->isFridaDetected()Z",
    "Lcom/nativeRootChecker/RootCheckerNative;->isMagiskDetected()Z",
    "Lcom/myairtelapp/utils/nativesecurity/NativeSecurity;->isRootedDeviceNative()Z",
    "Lcom/myairtelapp/utils/nativesecurity/NativeSecurity;->isDebuggerAttached()Z",
    "Lcom/myairtelapp/utils/nativesecurity/NativeSecurity;->isEmulatorDetected()Z",
    "Lcom/myairtelapp/utils/nativesecurity/NativeDeviceInfoCheck;->isRootedDeviceNative()Z",
    "Lcom/myairtelapp/utils/nativesecurity/NativeDeviceInfoCheck;->isDebuggerAttached()Z",
    "Lcom/myairtelapp/utils/nativesecurity/NativeDeviceInfoCheck;->isEmulatorDetected()Z",
)

@Suppress("unused")
val disableEnvironmentChecksPatch = patch(
    name = "Disable environment checks",
    description = "Disables Java and native root, Frida, Magisk, debugger, and emulator environment checks.",
) {
    compatibleWith(airtelCompatibility)

    execute {
        val booleanStubs = listOf(
            "Lcom/myairtelapp/utils/Z;" to "M",
            "Lin/juspay/hypersdk/data/SessionInfo;" to "isRooted",
        )

        booleanStubs.forEach { (classType, methodName) ->
            val cls = mutableClassDefBy(classType)
            val matchingMethods = cls.methods.filter { it.name == methodName && it.returnType == "Z" }
            if (matchingMethods.isEmpty()) {
                throw PatchException("Could not find boolean method $methodName in $classType")
            }

            matchingMethods.forEach { method ->
                method.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                )
            }
        }

        val callerClasses = listOf(
            "Lqm/b;",
        )

        callerClasses.forEach { callerType ->
            val callerClass = mutableClassDefBy(callerType)
            var patchedCallSites = 0

            callerClass.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                for (idx in 0 until instructions.size - 1) {
                    val insn = instructions[idx]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_STATIC) continue

                    val ref = (insn as ReferenceInstruction).reference.toString()
                    val nextInsn = instructions[idx + 1]
                    if (ref in nativeCheckTargets && nextInsn.opcode == Opcode.MOVE_RESULT) {
                        val register = (nextInsn as OneRegisterInstruction).registerA
                        method.replaceInstruction(idx, "nop")
                        method.replaceInstruction(idx + 1, "const/16 v$register, 0x0")
                        patchedCallSites++
                    }
                }
            }

            if (patchedCallSites == 0) {
                throw PatchException("No native environment check call sites found in $callerType")
            }
        }
    }
}
