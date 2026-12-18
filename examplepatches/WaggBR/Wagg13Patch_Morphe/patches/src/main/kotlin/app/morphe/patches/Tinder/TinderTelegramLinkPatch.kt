package app.morphe.patches.tinder

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TELEGRAM_ROW_HELPER =
    "Lapp/morphe/extension/tinder/patches/TinderTelegramRow;"

@Suppress("unused")
val tinderTelegramLinkPatch = bytecodePatch {
    compatibleWith(TinderCompatibility.TINDER_17_46_1)
    extendWith("extensions/extension.mpe")

    execute {
        // 17.46.1: `LegalSettingsFragment` foi renomeado (`Lsxo;`). Achado pelos resource ids das linhas
        // (ViewBinding: buttonTerms + linearLayoutLegal), nunca por ids fixos de uma build anterior.
        val termsRowId = resourceId(ResourceType.ID, "buttonTerms").toInt()
        val rowsContainerId = resourceId(ResourceType.ID, "linearLayoutLegal").toInt()
        requireMethodWithLiterals("Tinder Legal settings", termsRowId, rowsContainerId) { _, m ->
            m.name == "onViewCreated"
        }.apply {
            val instructions = implementation!!.instructions

            // The fragment resolves every Legal row with `fq10.d(id, root)`, so the
            // resource id right before the call tells us which row we are looking at.
            fun resolveView(resourceId: Int): Int {
                instructions.withIndex().forEach { (index, instruction) ->
                    val reference =
                        (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    // ViewBinding.findChildViewById(View, int): helper estático (View, I) -> View.
                    if (reference == null || reference.parameterTypes.map { it.toString() } !=
                        listOf("Landroid/view/View;", "I") || reference.returnType != "Landroid/view/View;"
                    ) {
                        return@forEach
                    }
                    val idRegister =
                        (instruction as? FiveRegisterInstruction)?.registerD ?: return@forEach

                    for (previous in index - 1 downTo 0) {
                        val candidate = instructions[previous]
                        if ((candidate as? OneRegisterInstruction)?.registerA != idRegister) {
                            continue
                        }
                        val literal = (candidate as? NarrowLiteralInstruction)?.narrowLiteral
                        if (literal == resourceId) {
                            // The view lands in the register of the following
                            // move-result-object.
                            val result = instructions[index + 1] as? OneRegisterInstruction
                                ?: error("Legal row lookup does not store its result")
                            return result.registerA
                        }
                        break
                    }
                }
                error("Tinder Legal resource 0x${resourceId.toString(16)} was not found")
            }

            val termsRowRegister = resolveView(termsRowId)
            val containerRegister = resolveView(rowsContainerId)

            // Insert after the rows are wired up, so Tinder's own click listeners are
            // already attached and the Telegram row is added last.
            val lastListenerIndex = instructions.indexOfLast { instruction ->
                val reference =
                    (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Landroid/view/View;" &&
                    reference.name == "setOnClickListener"
            }
            check(lastListenerIndex >= 0) { "Tinder Legal rows have no click listeners" }

            addInstructions(
                lastListenerIndex + 1,
                """
                    invoke-static {v$containerRegister, v$termsRowRegister}, $TELEGRAM_ROW_HELPER->addBelowTerms(Landroid/view/ViewGroup;Landroid/widget/TextView;)V
                """.trimIndent(),
            )
        }
    }
}
