package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PACKAGE_MANAGER = "Landroid/content/pm/PackageManager;"
private const val APP_ICON_SWITCHER = "Lapp/aqua/extension/facebook/ui/FacebookAppIconSwitcher;"

private val COMPONENT_CALL_SHAPES = mapOf(
    "setComponentEnabledSetting" to "(Landroid/content/ComponentName;II)V",
    "setComponentEnabledSettings" to "(Ljava/util/List;)V",
)

private fun Instruction.matchComponentCall(): MethodReference? {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    if (ref.definingClass != PACKAGE_MANAGER) return null
    val expected = COMPONENT_CALL_SHAPES[ref.name] ?: return null
    val actual = ref.parameterTypes.joinToString("", "(", ")") + ref.returnType
    return ref.takeIf { actual == expected }
}

private fun formatStandInInvoke(ins: Instruction, call: MethodReference): String {
    val staticSig = "$APP_ICON_SWITCHER->${call.name}" +
        COMPONENT_CALL_SHAPES.getValue(call.name).replaceFirst("(", "($PACKAGE_MANAGER")
    return if (ins is RegisterRangeInstruction) {
        val start = ins.startRegister
        val end = start + ins.registerCount - 1
        "invoke-static/range {v$start .. v$end}, $staticSig"
    } else {
        val fi = ins as FiveRegisterInstruction
        val regs = listOf(fi.registerC, fi.registerD, fi.registerE, fi.registerF, fi.registerG)
            .take(fi.registerCount)
            .joinToString(", ") { "v$it" }
        "invoke-static {$regs}, $staticSig"
    }
}

@Suppress("unused")
val facebookAppIconGuardPatch = patch(
    name = "Keep custom Facebook app icon",
    description = "Prevents Facebook's component manager from resetting a custom launcher icon alias back to the default icon.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        val targetTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith("Lapp/aqua/")) return@classDefForEach
            val hasCall = classDef.methods.any { method ->
                method.implementation?.instructions?.any { it.matchComponentCall() != null } == true
            }
            if (hasCall) targetTypes += classDef.type
        }

        for (type in targetTypes) {
            val mutableClass = mutableClassDefBy(type)
            for (method in mutableClass.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val sites = insns.withIndex().mapNotNull { (idx, ins) ->
                    ins.matchComponentCall()?.let { Triple(idx, ins, it) }
                }
                for ((idx, ins, call) in sites.asReversed()) {
                    method.replaceInstruction(idx, formatStandInInvoke(ins, call))
                }
            }
        }
    }
}
