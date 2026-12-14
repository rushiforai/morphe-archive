package com.nth.patches.gaminik.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.nth.patches.gaminik.fingerprints.GaminikAppInvalidDialogFingerprint
import com.nth.patches.gaminik.fingerprints.GaminikExitOnClickFingerprint
import com.nth.patches.gaminik.fingerprints.GaminikSecurityFingerprint
import com.nth.patches.gaminik.fingerprints.KSecClinitFingerprint
import com.nth.patches.gaminik.shared.GaminikConstants.COMPATIBILITY_GAMINIK

private fun Method.safeInstructions(): List<Instruction> = try {
    implementation?.instructions?.toList().orEmpty()
} catch (_: Throwable) {
    emptyList()
}

private fun MutableClass.forceBody(method: MutableMethod, body: String) {
    val registerCount = try {
        method.implementation?.registerCount ?: 8
    } catch (_: Throwable) {
        8
    }

    val fresh = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        MutableMethodImplementation(registerCount),
    ).toMutable()

    fresh.addInstructions(0, body)
    methods.remove(method)
    methods.add(fresh)
}

@Suppress("unused")
val gaminikBypassSecurityPatch = patch(
    name = "Bypass Unofficial Version Warning",
    description = "Completely bypasses Gaminik's native security verification, Play Integrity warmup, neutralizes unofficial version dialogs, and safely intercepts all error toasts.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GAMINIK)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Wrap KSec.<clinit> in a try-catch block to swallow ApplicationIllegalException thrown by JNI_OnLoad
        val ksecClass = mutableClassDefBy(KSecClinitFingerprint.method.definingClass)
        val clinitMethod = ksecClass.methods.firstOrNull { it.name == "<clinit>" }
        if (clinitMethod != null) {
            val safeClinitSmali = """
                const/4 v0, 0x2
                new-array v1, v0, [J
                fill-array-data v1, :array_1a
                sput-object v1, Lcom/gaminik/nativelib/KSec;->OooO00o:[J

                new-array v0, v0, [J
                fill-array-data v0, :array_26
                sput-object v0, Lcom/gaminik/nativelib/KSec;->OooO0O0:[J

                :try_start_0
                const-string v0, "oxr"
                invoke-static {v0}, Ljava/lang/System;->loadLibrary(Ljava/lang/String;)V

                const-string v0, "nativelib"
                invoke-static {v0}, Ljava/lang/System;->loadLibrary(Ljava/lang/String;)V
                :try_end_0
                .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_all

                :catch_all
                return-void

                :array_1a
                .array-data 8
                    0x485959f886ef6782L
                    -0x24722551f5556cc2L
                .end array-data

                :array_26
                .array-data 8
                    0x8a6a0051e0f35daL
                    0x42445ad47ac5ee92L
                .end array-data
            """.trimIndent()
            ksecClass.forceBody(clinitMethod, safeClinitSmali)
        }

        // 2. Bypass KSec native security check method (return true)
        GaminikSecurityFingerprint.method.returnEarly(true)

        // 3. Neutralize System.exit(0) in dialog confirmation click listener
        GaminikExitOnClickFingerprint.method.returnEarly()

        // 4. Suppress AlertDialog.show() in yy.run() so the warning dialog is never displayed
        val dialogMethod = GaminikAppInvalidDialogFingerprint.method
        val dialogInstructions = dialogMethod.safeInstructions()
        dialogInstructions.forEachIndexed { index, instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference?.toString().orEmpty()
            if (ref.contains("AlertDialog") && ref.contains("show")) {
                dialogMethod.replaceInstruction(index, "const/4 v0, 0x0")
            }
        }

        // 6. Intercept Toast.show(), Toast.makeText, and Toast.setText across all classes
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lcom/nth/patches/extension/")) return@classDefForEach
            val hasToast = classDef.methods.any { method ->
                method.safeInstructions().any {
                    val ref = (it as? ReferenceInstruction)?.reference?.toString().orEmpty()
                    ref.contains("Landroid/widget/Toast;")
                }
            }
            if (hasToast) {
                val mutableClass = mutableClassDefBy(classDef)
                for (method in mutableClass.methods) {
                    val instructions = method.safeInstructions()
                    instructions.forEachIndexed { index, instruction ->
                        val ref = (instruction as? ReferenceInstruction)?.reference?.toString().orEmpty()
                        if (ref.startsWith("Landroid/widget/Toast;->")) {
                            val fiveReg = instruction as? FiveRegisterInstruction ?: continue
                            val regs = listOf(
                                fiveReg.registerC,
                                fiveReg.registerD,
                                fiveReg.registerE,
                                fiveReg.registerF,
                                fiveReg.registerG
                            ).take(fiveReg.registerCount).joinToString(", ") { "v$it" }
                            when {
                                ref == "Landroid/widget/Toast;->show()V" -> {
                                    method.replaceInstruction(
                                        index,
                                        "invoke-static {$regs}, Lcom/nth/patches/extension/GaminikExtension;->showSafe(Landroid/widget/Toast;)V"
                                    )
                                }
                                ref.startsWith("Landroid/widget/Toast;->makeText(") -> {
                                    val newRef = ref.replace(
                                        "Landroid/widget/Toast;->makeText",
                                        "Lcom/nth/patches/extension/GaminikExtension;->makeText"
                                    )
                                    method.replaceInstruction(index, "invoke-static {$regs}, $newRef")
                                }
                                ref.startsWith("Landroid/widget/Toast;->setText(") -> {
                                    val newRef = ref.replace(
                                        "Landroid/widget/Toast;->setText",
                                        "Lcom/nth/patches/extension/GaminikExtension;->setText"
                                    )
                                    method.replaceInstruction(index, "invoke-static {$regs}, $newRef")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
