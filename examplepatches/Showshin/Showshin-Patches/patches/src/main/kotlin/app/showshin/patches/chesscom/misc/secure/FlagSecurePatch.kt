package app.showshin.patches.chesscom.misc.secure

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FLAG_SECURE = "${Constants.EXTENSION_PACKAGE}/misc/FlagSecure;"

private data class HookTarget(
    val definingClass: String,
    val name: String,
    val params: List<String>,
    val replacement: String,
)

private val HOOKS = listOf(
    HookTarget(
        definingClass = "Landroid/view/Window;",
        name = "setFlags",
        params = listOf("I", "I"),
        replacement = "$FLAG_SECURE->setFlags(Landroid/view/Window;II)V",
    ),
    HookTarget(
        definingClass = "Landroid/view/Window;",
        name = "addFlags",
        params = listOf("I"),
        replacement = "$FLAG_SECURE->addFlags(Landroid/view/Window;I)V",
    ),
    HookTarget(
        definingClass = "Landroid/view/SurfaceView;",
        name = "setSecure",
        params = listOf("Z"),
        replacement = "$FLAG_SECURE->setSecure(Landroid/view/SurfaceView;Z)V",
    ),
)

private fun Instruction.matchingHook(): HookTarget? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return HOOKS.firstOrNull { hook ->
        ref.definingClass == hook.definingClass &&
            ref.name == hook.name &&
            ref.returnType == "V" &&
            ref.parameterTypes.map { it.toString() } == hook.params
    }
}

private fun Method.hasFlagSecureInvoke(): Boolean =
    implementation?.instructions?.any { it.matchingHook() != null } == true

private fun Instruction.toStaticCall(target: String): String = when (this) {
    is RegisterRangeInstruction -> {
        val start = startRegister
        val end = start + registerCount - 1
        "invoke-static/range { v$start .. v$end }, $target"
    }
    is FiveRegisterInstruction -> {
        val regs = listOf(registerC, registerD, registerE, registerF, registerG)
            .take(registerCount)
            .joinToString(", ") { "v$it" }
        "invoke-static { $regs }, $target"
    }
    else -> error("Unsupported invoke instruction: $opcode")
}

@Suppress("unused")
val flagSecurePatch = bytecodePatch(
    name = "Disable FLAG_SECURE",
    description = "Allows screenshots, screen recording and screen sharing across the app. " +
        "Switch it on or off in Showshin's Patches.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("flagSecurePatched")

        val targets = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/showshin/extension/")) return@classDefForEach
            if (classDef.methods.any { it.hasFlagSecureInvoke() }) {
                targets.add(classDef)
            }
        }

        for (target in targets) {
            val mutableClass = mutableClassDefBy(target)
            for (method in mutableClass.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                instructions.forEachIndexed { index, instruction ->
                    val hook = instruction.matchingHook() ?: return@forEachIndexed
                    method.replaceInstruction(index, instruction.toStaticCall(hook.replacement))
                }
            }
        }
    }
}
