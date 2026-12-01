package app.bin0culars.patches.reddit.layout.navbareditor

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MAX_4BIT_REGISTER = 15
private const val STRING_TYPE = "Ljava/lang/String;"
private const val CONTEXT_TYPE = "Landroid/content/Context;"

private val IGNORED_CLASS_PREFIXES = listOf(
    "Lapp/bin0culars/",
    "Ljava/",
    "Ljavax/",
    "Landroid/",
    "Landroidx/",
    "Lkotlin/",
    "Lkotlinx/",
    "Lcom/google/",
)

private data class LabelHookSite(
    val insertIndex: Int,
    val stringReg: Int,
    val resIdReg: Int,
)

private data class MethodLabelSites(
    val classDef: ClassDef,
    val methodName: String,
    val paramTypes: List<String>,
    val returnType: String,
    val sites: List<LabelHookSite>,
)

private fun labelFieldGetRegister(inst: Instruction, labelFieldSmali: String): Int? {
    val ref = if (inst.opcode == Opcode.IGET) {
        (inst as? ReferenceInstruction)?.reference as? FieldReference
    } else {
        null
    }
    val refSmali = ref?.let { "${it.definingClass}->${it.name}:${it.type}" }
    return if (refSmali == labelFieldSmali) {
        (inst as? OneRegisterInstruction)?.registerA
    } else {
        null
    }
}

private fun isStringResourceCall(inst: Instruction, resIdReg: Int): Boolean {
    val ref = if (inst.opcode == Opcode.INVOKE_STATIC) {
        (inst as? ReferenceInstruction)?.reference as? MethodReference
    } else {
        null
    } ?: return false
    val params = ref.parameterTypes
    val matchesHeader = ref.returnType == STRING_TYPE && params.size == 2
    val matchesArgTypes = matchesHeader && params[0].toString().startsWith("L")
    val matchesResArg = matchesArgTypes && params[1].toString() == "I"
    return matchesResArg && inst.registersUsed.getOrNull(1) == resIdReg
}

private fun isContextGetStringCall(inst: Instruction, resIdReg: Int): Boolean {
    val ref = if (inst.opcode == Opcode.INVOKE_VIRTUAL) {
        (inst as? ReferenceInstruction)?.reference as? MethodReference
    } else {
        null
    } ?: return false
    val matchesTarget = ref.definingClass == CONTEXT_TYPE && ref.name == "getString"
    val matchesSig = matchesTarget && ref.returnType == STRING_TYPE
    val matchesParam = matchesSig && ref.parameterTypes.singleOrNull()?.toString() == "I"
    return matchesParam && inst.registersUsed.getOrNull(1) == resIdReg
}

private fun buildSite(insertIndex: Int, resIdReg: Int, moveInst: Instruction): LabelHookSite? {
    val stringReg = if (moveInst.opcode == Opcode.MOVE_RESULT_OBJECT) {
        (moveInst as? OneRegisterInstruction)?.registerA
    } else {
        null
    }
    return stringReg
        ?.takeIf { it != resIdReg && it <= MAX_4BIT_REGISTER }
        ?.takeIf { resIdReg <= MAX_4BIT_REGISTER }
        ?.let { LabelHookSite(insertIndex, it, resIdReg) }
}

private fun findLabelSites(
    instructions: Iterable<Instruction>,
    labelFieldSmali: String,
    matchesCall: (Instruction, Int) -> Boolean,
): List<LabelHookSite> {
    var prev2: Instruction? = null
    var prev1: Instruction? = null
    var index = 0
    val sites = mutableListOf<LabelHookSite>()
    for (curr in instructions) {
        val resIdReg = prev2?.let { labelFieldGetRegister(it, labelFieldSmali) }
        if (resIdReg != null && prev1 != null && matchesCall(prev1, resIdReg)) {
            buildSite(index + 1, resIdReg, curr)?.let(sites::add)
        }
        prev2 = prev1
        prev1 = curr
        index++
    }
    return sites
}

private fun applyLabelHooks(method: MutableMethod, sites: List<LabelHookSite>) {
    for (site in sites.asReversed()) {
        val targetInst = method.implementation?.instructions?.getOrNull(site.insertIndex)
        if (targetInst != null && targetInst.location.labels.isEmpty()) {
            method.addInstructions(
                site.insertIndex,
                """
                    invoke-static { v${site.stringReg}, v${site.resIdReg} }, $EXTENSION_SHORTCUTS_CLASS->barLabel(Ljava/lang/String;I)Ljava/lang/String;
                    move-result-object v${site.stringReg}
                """.trimIndent(),
            )
        }
    }
}

private fun hookDrawnBarLabels(labelFieldSmali: String) {
    val method = BarLabelFingerprint.matchOrNull()?.method ?: return
    val sites = findLabelSites(method.instructions, labelFieldSmali, ::isStringResourceCall)
    if (sites.isNotEmpty()) {
        applyLabelHooks(method, sites)
    }
}

private fun collectClassLabelSites(
    classDef: ClassDef,
    labelFieldSmali: String,
    collected: MutableList<MethodLabelSites>,
) {
    for (method in classDef.methods) {
        val instructions = method.implementation?.instructions ?: continue
        val sites = findLabelSites(instructions, labelFieldSmali, ::isContextGetStringCall)
        if (sites.isNotEmpty()) {
            collected += MethodLabelSites(
                classDef = classDef,
                methodName = method.name,
                paramTypes = method.parameterTypes.map { it.toString() },
                returnType = method.returnType,
                sites = sites,
            )
        }
    }
}

private fun hookMeasuredBarLabels(labelFieldSmali: String) {
    val collected = mutableListOf<MethodLabelSites>()
    classDefForEach { classDef ->
        if (IGNORED_CLASS_PREFIXES.none { classDef.type.startsWith(it) }) {
            collectClassLabelSites(classDef, labelFieldSmali, collected)
        }
    }
    for (entry in collected) {
        mutableClassDefBy(entry.classDef).methods.firstOrNull { method ->
            method.name == entry.methodName &&
                method.returnType == entry.returnType &&
                method.parameterTypes.map { it.toString() } == entry.paramTypes
        }?.let { applyLabelHooks(it, entry.sites) }
    }
}

internal fun hookShortcutBarLabels(labelField: FieldReference) {
    val labelFieldSmali = "${labelField.definingClass}->${labelField.name}:${labelField.type}"
    hookDrawnBarLabels(labelFieldSmali)
    hookMeasuredBarLabels(labelFieldSmali)
}
