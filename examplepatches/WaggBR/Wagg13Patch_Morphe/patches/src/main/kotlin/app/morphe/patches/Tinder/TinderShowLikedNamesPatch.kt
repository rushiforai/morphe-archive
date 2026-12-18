package app.morphe.patches.tinder.settings

import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * EXPERIMENTAL. A aba Likes recebe cada curtida com um
 * `FastMatchUserRec$PriorityType` (BLURRED / UNBLURRED) e o wrapper decide,
 * via um predicado `()Z`, se a UI pede o nome real ou a tarja. Forçar o
 * predicado para true faz a UI pedir o nome real; se o servidor não mandar
 * o nome/foto, o card fica vazio.
 *
 * 17.44.0: `Lnec;.b()Z` + flag `Lhr9;->g:Z` no builder de grid em dupla.
 * 17.46.1: predicado achado estruturalmente — método `()Z` que compara o
 * campo `PriorityType` com `PRIORITIZED_UNBLURRED`/`NON_PRIORITIZED_UNBLURRED`
 * (classe `Llng;` nesta build).
 */
@Suppress("unused")
val tinderShowLikedNamesPatch = bytecodePatch(
    name = "Tinder Show Liked Names",
    description = "Experimental: asks the Likes grid to render the unblurred name for every like. " +
        "Real data only appears if the server sent it; photos may stay blurred.",
    default = false,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)

    execute {
        val priorityType = "Lcom/tinder/recs/domain/model/FastMatchUserRec\$PriorityType;"
        val unblurred = setOf(
            "$priorityType.PRIORITIZED_UNBLURRED",
            "$priorityType.NON_PRIORITIZED_UNBLURRED",
        )

        // Candidatos dinâmicos: ()Z que lê sget de AMBOS os UNBLURRED do PriorityType
        val predicateHits = mutableListOf<Triple<String, String, List<CharSequence>>>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            // Wrapper guarda o PriorityType num campo de instância
            val hasPriorityField = cls.instanceFields.any { it.type == priorityType }
            if (!hasPriorityField) return@classDefForEach
            cls.methods.forEach { m ->
                if (m.returnType != "Z" || m.parameterTypes.isNotEmpty() || m.implementation == null) return@forEach
                val refs = m.implementation!!.instructions.mapNotNull { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                        "${it.definingClass}.${it.name}"
                    }
                }.toSet()
                if (unblurred.all { it in refs }) {
                    predicateHits += Triple(cls.type, m.name, m.parameterTypes)
                }
            }
        }

        // Legado só vale se Lnec for MESMO o wrapper (nome curto é reutilizado entre
        // builds!): precisa do campo PriorityType e do método b()Z com os UNBLURRED.
        val legacyWrapper = classDefByOrNull("Lnec;")?.takeIf { wrapper ->
            wrapper.instanceFields.any { it.type == priorityType } &&
                wrapper.methods.any { it.name == "b" && it.returnType == "Z" }
        }
        if (predicateHits.size == 1) {
            val (clsType, methodName, _) = predicateHits.single()
            val method = mutableClassDefBy(clsType).methods
                .first { it.name == methodName && it.returnType == "Z" && it.parameterTypes.isEmpty() }
            val impl = method.implementation
                ?: throw PatchException("Tinder Show Liked Names: $clsType->$methodName sem implementação")
            val thisSlot = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
            check(impl.registerCount - thisSlot >= 1) {
                "Tinder Show Liked Names: $clsType->$methodName sem registrador local para return-true"
            }
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        } else if (legacyWrapper != null) {
            // Caminho legado 17.44.0
            legacyWrapper.let { wrapper ->
                mutableClassDefBy(wrapper.type).methods
                    .first { it.name == "b" && it.returnType == "Z" }
                    .addInstructions(
                        0,
                        """
                            const/4 p0, 0x1
                            return p0
                        """.trimIndent(),
                    )
            }

            // O builder de cards em dupla escolhe o nome por este flag do estado.
            classDefByOrNull("Lcom/tinder/feature/fastmatch/internal/usecase/grid/a;")?.let { builder ->
                mutableClassDefBy(builder.type).methods.forEach { method ->
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    val index = instructions.indexOfFirst { instruction ->
                        (instruction as? ReferenceInstruction)?.reference?.toString() == "Lhr9;->g:Z"
                    }
                    if (index >= 0) {
                        val register = (instructions[index] as OneRegisterInstruction).registerA
                        method.replaceInstruction(index, "const/4 v$register, 0x1")
                    }
                }
            }
        } else {
            throw PatchException(
                "Tinder Show Liked Names: predicado unblurred não encontrado (dinâmico=${predicateHits.size})"
            )
        }
    }
}