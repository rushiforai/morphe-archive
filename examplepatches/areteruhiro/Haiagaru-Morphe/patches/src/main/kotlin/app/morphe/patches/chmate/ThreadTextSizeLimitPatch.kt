package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** Mark only the two thread display sliders when calling the shared slider helper. */
internal fun BytecodePatchContext.patchThreadTextSizeLimit(version: String) {
    if (version == "0.8.10.191 dev") {
        val method = mutableClassDefBy("Lo/MaxFullscreenAdImplcExternalSyntheticLambda2;").methods.single {
            it.name == "Ty_" && it.parameterTypes.size == 2
        }
        val code = method.implementation!!.instructions.toList()
        val index = code.indices.single { i ->
            code[i].opcode == Opcode.CONST_16 && (code[i] as? NarrowLiteralInstruction)?.narrowLiteral == 80 &&
                (code[i] as? OneRegisterInstruction)?.registerA == 4 &&
                ((code.getOrNull(i + 1) as? ReferenceInstruction)?.reference?.toString()?.contains("->setMax(I)V") == true)
        }
        method.addInstructionsWithLabels(index + 1, """
            invoke-static {v4}, Lapp/morphe/extension/chmate/ThreadTextSizeLimit;->progressMaximum(I)I
            move-result v4
        """.trimIndent())
        return
    }
    val profile = when (version) {
        "0.8.10.242 dev" -> listOf("Lo/defaultzzj;", "Lo/IAccountAccessor;", "Ljp/syoboi/a2chMate/ui/reslistsetting/ResListSettingDialogViewModel;", "f", "k")
        "0.8.10.226 dev" -> listOf("Lo/setSupportDeepLink;", "Lo/setStretchValue;", "Lo/getIsSelected;", "j", "m")
        else -> return
    }
    val caller = mutableClassDefBy(profile[0])
    val found = mutableSetOf<String>()
    for (method in caller.methods) {
        val code = method.implementation?.instructions?.toList() ?: continue
        val edits = mutableListOf<Int>()
        for (i in 0 until code.lastIndex) {
            val field = (code[i] as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (field.definingClass != profile[2] || field.type != "F" || field.name !in profile.drop(3)) continue
            val next = code[i + 1]
            if (next.opcode != Opcode.CONST_16 || (next as? NarrowLiteralInstruction)?.narrowLiteral != 0x36 ||
                (next as? OneRegisterInstruction)?.registerA != 7) continue
            found.add(field.name)
            edits.add(i + 1)
        }
        edits.asReversed().forEach { method.replaceInstruction(it, "const v7, 0x80000036") }
    }
    check(found == profile.drop(3).toSet()) { "Thread text sliders changed in $version: $found" }
    val helper = mutableClassDefBy(profile[1]).methods.single {
        it.name == "a" && it.parameterTypes.size == 7 && it.returnType == "V"
    }
    val code = helper.implementation!!.instructions.toList()
    val maximum = code.indices.single {
        code[it].opcode == Opcode.CONST_HIGH16 && (code[it] as? NarrowLiteralInstruction)?.narrowLiteral == 0x41f00000 &&
            (code[it] as? OneRegisterInstruction)?.registerA == 7
    }
    // Keep the marker in p6 until the range is created; Compose uses the copied flags earlier.
    helper.addInstructionsWithLabels(maximum + 1, """
        if-gez p6, :thread_size_unmarked
        invoke-static {v7}, Lapp/morphe/extension/chmate/ThreadTextSizeLimit;->maximum(F)F
        move-result v7
        move/16 p6, v13
        :thread_size_unmarked
        nop
    """.trimIndent())
    val flags = code.indices.first {
        code[it].opcode == Opcode.MOVE_FROM16 && (code[it] as? OneRegisterInstruction)?.registerA == 13
    }
    helper.addInstructionsWithLabels(flags + 1, """
        if-gez v13, :thread_flags_ready
        and-int/lit16 v13, v13, 0x7fff
        :thread_flags_ready
        nop
    """.trimIndent())
}
