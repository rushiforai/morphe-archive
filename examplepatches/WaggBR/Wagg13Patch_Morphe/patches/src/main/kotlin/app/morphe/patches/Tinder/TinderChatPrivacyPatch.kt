package app.morphe.patches.tinder.settings

import app.morphe.patches.tinder.TinderCompatibility
import app.morphe.patches.tinder.signature.spoofSignaturePatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Impede o envio de indicadores de digitação (1:1 e salas).
 *
 * Descoberta dinâmica (17.44.0 + 17.46.1): casa pelo nome do método e pelo tipo do
 * parâmetro (`TypingIndicator`/`RoomTypingIndicator`, não ofuscados), sem fixar a
 * classe definidora — na 17.44.0 é `Ltut;` via `Lb60;->run()`, na 17.46.1 a única
 * chamada é `Laz40;.sendTypingIndicator(...)V` dentro de uma classe fundida pelo R8.
 * Chamadas `V` viram `nop`; chamadas `Z` viram `const/4 <resultado>, 0`. */
@Suppress("unused")
val tinderChatPrivacyPatch = bytecodePatch(
    name = "Tinder Chat Privacy",
    description = "Stops sending typing indicators (1:1 and room chats). Read receipts are " +
        "derived server-side when a chat is opened, so they cannot be suppressed client-side.",
    default = false,
) {
    compatibleWith(TinderCompatibility.TINDER_BOTH)
    dependsOn(spoofSignaturePatch)

    execute {
        fun isTypingSend(ref: MethodReference): Boolean {
            if (ref.returnType !in setOf("V", "Z")) return false
            val params = ref.parameterTypes.map(CharSequence::toString)
            return (ref.name == "sendTypingIndicator" &&
                params == listOf("Lcom/tinder/proto/keepalive/TypingIndicator;")) ||
                (ref.name == "sendRoomTypingIndicator" &&
                    params == listOf("Lcom/tinder/proto/keepalive/RoomTypingIndicator;"))
        }

        var patchedTotal = 0
        val toPatch = mutableListOf<Triple<String, String, List<CharSequence>>>()
        classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
            cls.methods.forEach { m ->
                val impl = m.implementation ?: return@forEach
                if (impl.instructions.any { insn ->
                        isTypingSend((insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false)
                    }
                ) {
                    toPatch += Triple(cls.type, m.name, m.parameterTypes)
                }
            }
        }

        check(toPatch.isNotEmpty()) { "Tinder Chat Privacy: Could not locate any typing dispatcher class" }

        for ((clsType, methodName, params) in toPatch) {
            val method = mutableClassDefBy(clsType).methods
                .first { it.name == methodName && it.parameterTypes == params }
            method.apply {
                val instructions = implementation!!.instructions.toList()
                // De trás para frente não é necessário (replace não muda índices), mas
                // coletamos primeiro para não invalidar a lista em uso.
                val hits = instructions.indices.filter { index ->
                    val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && isTypingSend(ref)
                }
                hits.forEach { index ->
                    val ref = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref?.returnType == "Z") {
                        val resultReg = (instructions[index + 1] as? OneRegisterInstruction)?.registerA
                            ?: throw PatchException(
                                "Tinder Chat Privacy: $clsType->$methodName call at $index returns Z " +
                                    "without a following move-result"
                            )
                        replaceInstruction(index, "const/4 v$resultReg, 0x0")
                    } else {
                        replaceInstruction(index, "nop")
                    }
                    patchedTotal++
                }
            }
        }

        check(patchedTotal >= 1) { "Tinder Chat Privacy: No typing send calls were patched" }
    }
}