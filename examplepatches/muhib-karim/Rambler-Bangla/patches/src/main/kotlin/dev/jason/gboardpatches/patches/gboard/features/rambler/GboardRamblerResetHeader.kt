package dev.jason.gboardpatches.patches.gboard.features.rambler

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.*
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.jason.gboardpatches.patches.gboard.shared.gboardStructuralFingerprint
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings

internal fun MutableMethod.preservePendingRamblerResetCleanup(classes: List<ClassDef>) {
    check(GboardVersionBindings.targetVersion == "18.5.4")
    check(definingClass == "Lflb;" && name == "i" && parameterTypes == listOf("Z") && returnType == "V")
    val byType = classes.associateBy { it.type }
    listOf(
        Triple("Lflb;", "i(Z)V", "2fe7951077c3d00faf4bef22695e5fabc30aa7a69641a99170494ec370594f71"),
        Triple("Lfkl;", "d()V", "a07dea355b07d3c30aa2467e2f9ba6dd0352ba4af303b15fbcb563d0925c2e6a"),
        Triple("Lfkm;", "c(Lfkm;)V", "b4acc7601c5844d0e039c8d10cec8c142ad42b9087a88481c0f631599f05d1a1"),
        Triple("Les;", "<init>(Lflb;Lfkl;Landroid/view/ViewGroup;Landroid/view/View;I)V", "5c19aea02bc987e2408a94975116693bb73277f825be55823130a7ba8b520a29"),
        Triple("Les;", "run()V", "efef0e8d3e9f9d5bed35a25fcb1adc3dd395bf20ff6825d343bd85a7af71c153"),
    ).forEach { (owner, sig, expected) ->
        val m = byType.getValue(owner).methods.single { "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == sig }
        check(m.toMutable().gboardStructuralFingerprint() == expected) { "Unexpected 18.5.4 Rambler cleanup shape: $owner->$sig" }
    }
    listOf(
        Triple("Lflb;", "f", "Lfkl;"), Triple("Lfkl;", "e", "Lfkm;"), Triple("Lfkm;", "p", "Ljava/lang/Runnable;"),
        Triple("Les;", "b", "Ljava/lang/Object;"), Triple("Les;", "c", "Ljava/lang/Object;"),
    ).forEach { (owner, fieldName, type) ->
        val field = byType.getValue(owner).fields.single { it.name == fieldName && it.type == type }
        check(field.accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.STATIC.value) == 0) { "Inaccessible Rambler cleanup field: $owner->$fieldName" }
    }
    val writers = classes.flatMap { owner ->
        owner.methods.flatMap { method ->
            method.implementation?.instructions?.toList().orEmpty().filter {
                it.opcode == Opcode.IPUT_OBJECT && (it as? ReferenceInstruction)?.reference?.toString() == "Lfkm;->p:Ljava/lang/Runnable;"
            }.map { "${owner.type}->${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}" }
        }
    }.groupingBy { it }.eachCount()
    check(writers == mapOf("Lflb;->i(Z)V" to 2, "Lfkl;->d()V" to 1, "Lfkm;->c(Lfkm;)V" to 1)) { "Unknown Rambler pending callback writer" }
    val insns = checkNotNull(implementation).instructions.toList()
    val index = insns.indices.single { i ->
        val regs = insns[i] as? TwoRegisterInstruction
        insns[i].opcode == Opcode.IGET_OBJECT && regs?.registerA == 14 && regs.registerB == 4 &&
            (insns[i] as? ReferenceInstruction)?.reference?.toString() == "Lflb;->f:Lfkl;" && insns.getOrNull(i - 1)?.opcode == Opcode.MOVE_OBJECT
    }
    addInstructionsWithLabels(
        index,
        """
            iget-object v0, v4, Lflb;->f:Lfkl;
            if-eqz v0, :morphe_reset_fallback
            iget-object v3, v0, Lfkl;->e:Lfkm;
            iget-object v5, v3, Lfkm;->p:Ljava/lang/Runnable;
            instance-of v6, v5, Les;
            if-eqz v6, :morphe_reset_fallback
            check-cast v5, Les;
            iget-object v6, v5, Les;->b:Ljava/lang/Object;
            if-ne v6, v4, :morphe_reset_fallback
            iget-object v6, v5, Les;->c:Ljava/lang/Object;
            if-ne v6, v0, :morphe_reset_fallback
            iput-object v2, v3, Lfkm;->p:Ljava/lang/Runnable;
            invoke-virtual {v5}, Les;->run()V
        """.trimIndent(),
        ExternalLabel("morphe_reset_fallback", insns[index]),
    )
}

internal fun MutableMethod.clearRamblerResetHeaderWithoutShowing() {
    check(definingClass == "Lflz;" && name == "J" && parameterTypes.isEmpty() && returnType == "V")
    val insns = checkNotNull(implementation).instructions.toList()
    val index = insns.indices.single { (insns[it] as? ReferenceInstruction)?.reference?.toString() == "Lkaf;->e(Ljava/lang/CharSequence;Lpsx;)V" }
    val call = insns[index] as FiveRegisterInstruction; val label = insns.getOrNull(index - 2) as? ReferenceInstruction
    check(call.opcode == Opcode.INVOKE_VIRTUAL && call.registerCount == 3 &&
        (label?.reference as? StringReference)?.string == "" && (label as? OneRegisterInstruction)?.registerA == call.registerD &&
        (insns.getOrNull(index - 1) as? ReferenceInstruction)?.reference?.toString() == "Lpsx;->a:Lpsx;" &&
        (insns.getOrNull(index - 1) as? OneRegisterInstruction)?.registerA == call.registerE) { "Unexpected Rambler reset header call" }
    replaceInstruction(index, "invoke-virtual {v${call.registerC}, v${call.registerD}}, Lkaf;->h(Ljava/lang/CharSequence;)V")
}
