package app.morphe.patches.all.screenshot

// Universal patch (no compatibleWith): merges "Remove screenshot restriction" and "Prevent screenshot
// detection" from Ri-Vanced Universal Morphe Patches (GPL-3.0) into one.
//
//  1) Restriction: every Window.addFlags / Window.setFlags call goes through the extension, which clears
//     FLAG_SECURE; every store into WindowManager.LayoutParams.flags is masked; SurfaceView.setSecure is
//     forced to false.
//  2) Detection: Activity.registerScreenCaptureCallback / unregisterScreenCaptureCallback calls are
//     turned into nops, so the app never learns about a screenshot (Android 14+ callback API).
//
// Not covered: detection through a ContentObserver / FileObserver on the media store.

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_PREFIX = "Lapp/morphe/extension/all/screenshot/ScreenshotBypass"
private const val EXTENSION = "$EXTENSION_PREFIX;"

private fun Method.instrList() = implementation?.instructions?.toList().orEmpty()

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.isInvokeVirtual() =
    opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE

private fun MethodReference.paramList() = parameterTypes.map { it.toString() }

/** Window.addFlags(I) / Window.setFlags(II) / SurfaceView.setSecure(Z): replaced by an extension call. */
private fun Instruction.replacement(): String? {
    if (!isInvokeVirtual()) return null
    val ref = methodRef() ?: return null
    return when {
        ref.definingClass == "Landroid/view/Window;" && ref.returnType == "V" &&
            ref.name == "addFlags" && ref.paramList() == listOf("I") ->
            "addFlags(Landroid/view/Window;I)V"
        ref.definingClass == "Landroid/view/Window;" && ref.returnType == "V" &&
            ref.name == "setFlags" && ref.paramList() == listOf("I", "I") ->
            "setFlags(Landroid/view/Window;II)V"
        ref.definingClass == "Landroid/view/SurfaceView;" && ref.returnType == "V" &&
            ref.name == "setSecure" && ref.paramList() == listOf("Z") ->
            "setSecure(Landroid/view/SurfaceView;Z)V"
        else -> null
    }
}

private fun Instruction.isLayoutParamsFlagsPut(): Boolean {
    if (opcode != Opcode.IPUT) return false
    val ref = (this as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return ref.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
        ref.name == "flags" && ref.type == "I"
}

/** Matched by name and signature only (like the original): the receiver may be an Activity subclass. */
private fun Instruction.isScreenCaptureCallbackCall(): Boolean {
    if (!isInvokeVirtual()) return false
    val ref = methodRef() ?: return false
    return ref.returnType == "V" &&
        ((ref.name == "registerScreenCaptureCallback" &&
            ref.paramList() == listOf("Ljava/util/concurrent/Executor;", "Landroid/app/Activity\$ScreenCaptureCallback;")) ||
            (ref.name == "unregisterScreenCaptureCallback" &&
                ref.paramList() == listOf("Landroid/app/Activity\$ScreenCaptureCallback;")))
}

@Suppress("unused")
val bypassScreenshotRestrictionsPatch = bytecodePatch(
    name = "Bypass screenshot restrictions",
    description = "Lets you take screenshots and screen recordings inside apps that normally block them, and stops those apps noticing.",
    default = false,
) {
    extendWith("extensions/extension.mpe")

    execute {
        val targets = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            // The extension itself calls Window.addFlags/setFlags: never rewrite it.
            if (classDef.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            classDef.methods.forEach { method ->
                if (method.instrList().any {
                        it.replacement() != null || it.isLayoutParamsFlagsPut() || it.isScreenCaptureCallbackCall()
                    }
                ) {
                    targets += classDef.type to method
                }
            }
        }

        targets.forEach { (type, original) ->
            val mutable = mutableClassDefBy(type).methods.first {
                it.name == original.name && it.returnType == original.returnType &&
                    it.parameterTypes == original.parameterTypes
            }
            val instructions = mutable.instrList()
            // Back to front so earlier indexes stay valid after each insertion. The inserted code has
            // no branches or labels.
            for (index in instructions.indices.reversed()) {
                val instruction = instructions[index]
                val replacement = instruction.replacement()
                when {
                    replacement != null -> {
                        val call = if (instruction is RegisterRangeInstruction) {
                            val first = instruction.startRegister
                            val last = first + instruction.registerCount - 1
                            "invoke-static/range { v$first .. v$last }, $EXTENSION->$replacement"
                        } else {
                            val five = instruction as FiveRegisterInstruction
                            val registers = arrayOf(five.registerC, five.registerD, five.registerE, five.registerF, five.registerG)
                                .take(five.registerCount).joinToString(", ") { "v$it" }
                            "invoke-static { $registers }, $EXTENSION->$replacement"
                        }
                        mutable.replaceInstruction(index, call)
                    }

                    instruction.isLayoutParamsFlagsPut() -> {
                        val register = (instruction as TwoRegisterInstruction).registerA
                        mutable.addInstructions(
                            index,
                            """
                            invoke-static { v$register }, $EXTENSION->maskFlags(I)I
                            move-result v$register
                            """.trimIndent(),
                        )
                    }

                    instruction.isScreenCaptureCallbackCall() -> mutable.replaceInstruction(index, "nop")
                }
            }
        }

        check(targets.isNotEmpty()) { "No screenshot restriction or detection calls found in this app" }
    }
}
