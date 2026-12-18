package app.morphe.patches.tinder

import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val LIKES_YOU_PIN = "Lapp/morphe/extension/tinder/patches/TinderLikesYouPin;"

/**
 * Fixa o card "Likes you" no topo da tela de matches.
 *
 * Na 17.46.1 o card é um item sintético (id `"recently-active-id"`) montado
 * junto de headers de seção num método que devolve `ArrayList` (o método que
 * contém a const-string `"recently-active-id"`). Reordenamos a lista retornada
 * (sintético primeiro, ordem dos demais preservada) nos pontos de retorno,
 * via helper de extensão por reflexão.
 */
@Suppress("unused")
val tinderPinLikesYouPatch = bytecodePatch(
    name = "Tinder Pin Likes You Card",
    description = "Keeps the 'Likes you' card pinned at the top of your matches.",
    default = true,
) {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val hits = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            cls.methods.forEach { m ->
                if (m.returnType != "Ljava/util/ArrayList;" || m.implementation == null) return@forEach
                val hasSyntheticId = m.implementation!!.instructions.any { insn ->
                    insn.opcode == Opcode.CONST_STRING &&
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                        "recently-active-id"
                }
                if (hasSyntheticId) hits += cls.type to m.name
            }
        }
        check(hits.size == 1) {
            "Tinder Pin Likes You: esperava 1 método com \"recently-active-id\", achei ${hits.size}: $hits"
        }
        val (clsType, methodName) = hits.single()
        val method = mutableClassDefBy(clsType).methods
            .first { it.name == methodName && it.returnType == "Ljava/util/ArrayList;" }

        val instructions = method.implementation!!.instructions.toList()
        val returnIndices = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
        check(returnIndices.isNotEmpty()) {
            "Tinder Pin Likes You: $clsType->$methodName sem return-object"
        }
        // O registrador retornado é lido da própria instrução return-object.
        // Inserimos de trás para frente para não invalidar os índices.
        returnIndices.sortedDescending().forEach { index ->
            val returnReg = (instructions[index] as OneRegisterInstruction).registerA
            method.addInstructions(
                index,
                """
                    invoke-static {v$returnReg}, $LIKES_YOU_PIN->sortLikesYouFirst(Ljava/util/ArrayList;)Ljava/util/ArrayList;
                    move-result-object v$returnReg
                """.trimIndent(),
            )
        }
    }
}