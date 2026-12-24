package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val OVERFLOW_HELPER = "Lio/github/xxlc/extension/grok/OverflowActionsHelper;"

private object PostOverflowMenuFingerprint : Fingerprint(
    definingClass = GrokNames.POST_MENU,
    name = GrokNames.POST_OVERFLOW_MENU_METHOD,
    isStatic = true,
    returnType = GrokNames.OVERFLOW_CONFIG,
    parameters = listOf(GrokNames.POST_STATE),
    filters = listOf(
        methodCall(definingClass = GrokNames.OVERFLOW_SECTION, name = "<init>"),
        methodCall(definingClass = GrokNames.OVERFLOW_CONFIG, name = "<init>"),
    ),
)

@Suppress("unused")
val movePostActionsPatch = bytecodePatch(
    name = "Move post like and share to overflow menu",
    description = "Move enabled Like (Heart) and Share buttons out of the primary Imagine post action bar and into the top section of the 3-dots overflow menu.",
    default = true,
) {
    compatibleWith(grokCompatibility)
    extendWith("extensions/extension.mpe")

    val enabled by enabledOption(default = true)

    execute {
        if (enabled != true) return@execute

        // Strip only enabled Heart (v19) and Share (v24) items when completed media exists (so disabled
        // items remain visible in place and early-return incomplete posts are untouched), preserving v10,
        // p0 (v26), and the final return-object so Download all and Copy prompt stay order-independent.
        PostMenuFingerprint.method.apply {
            requireRegisterCount(27)
            val arrayIndex = indexOfReference(Opcode.FILLED_NEW_ARRAY_RANGE, "[${GrokNames.MENU_ITEM}")
            val arrayInsn = implementation!!.instructions[arrayIndex] as RegisterRangeInstruction
            check(arrayInsn.startRegister == 19 && arrayInsn.registerCount == 7) {
                "Primary post menu slot range does not match original smali: $this"
            }

            addInstructionsAtControlFlowLabel(
                arrayIndex,
                """
                    move-object/from16 v0, p0
                    invoke-static {v0}, ${GrokNames.COMPLETED_MEDIA}
                    move-result-object v0
                    if-eqz v0, :skip_move_post_actions
                    const/4 v1, 0x0
                    if-eqz v19, :extract_share
                    move-object/from16 v0, v19
                    iget-boolean v2, v0, ${GrokNames.MENU_ITEM_ENABLED}
                    if-eqz v2, :extract_share
                    iget-object v1, v0, ${GrokNames.MENU_ITEM_ACTION}
                    const/4 v0, 0x0
                    move-object/from16 v19, v0
                    :extract_share
                    const/4 v2, 0x0
                    if-eqz v24, :record_moved
                    move-object/from16 v0, v24
                    iget-boolean v3, v0, ${GrokNames.MENU_ITEM_ENABLED}
                    if-eqz v3, :record_moved
                    iget-object v2, v0, ${GrokNames.MENU_ITEM_ACTION}
                    const/4 v0, 0x0
                    move-object/from16 v24, v0
                    :record_moved
                    invoke-static {v1, v2}, $OVERFLOW_HELPER->record(Ljava/lang/Object;Ljava/lang/Object;)V
                    :skip_move_post_actions
                    nop
                """,
            )
        }

        // Rebuild moved actions fresh for every non-empty overflow menu (both non-owner and owner
        // branches of Lb80/g1;->Q) and immediately clear the ThreadLocal collector buffer.
        PostOverflowMenuFingerprint.method.apply {
            requireRegisterCount(19)
            val instructions = implementation!!.instructions
            val configBuilders = instructions.withIndex().filter { (idx, instruction) ->
                instruction.opcode == Opcode.NEW_INSTANCE &&
                    (instruction as? ReferenceInstruction)?.reference?.toString() == GrokNames.OVERFLOW_CONFIG &&
                    idx + 1 < instructions.size &&
                    instructions[idx + 1].opcode == Opcode.INVOKE_INTERFACE &&
                    (instructions[idx + 1] as? ReferenceInstruction)?.reference?.toString() ==
                    "${GrokNames.MEDIA}->f()Z"
            }
            check(configBuilders.size == 2) {
                "Overflow menu config builders do not match original smali: $this"
            }
            val nonOwnerConfigIndex = configBuilders[0].index
            val ownerConfigIndex = configBuilders[1].index
            requireRegisters(nonOwnerConfigIndex, 1)
            requireRegisters(nonOwnerConfigIndex + 1, 3)
            requireRegisters(ownerConfigIndex, 0)
            requireRegisters(ownerConfigIndex + 1, 3)

            // Apply higher index first so nonOwnerConfigIndex stays valid.
            addInstructionsAtControlFlowLabel(
                ownerConfigIndex,
                """
                    invoke-static {}, $OVERFLOW_HELPER->beginCollect()V
                    move-object/from16 v4, p0
                    invoke-static {v4}, ${GrokNames.POST_MENU}->${GrokNames.POST_MENU_METHOD}(${GrokNames.POST_STATE})Ljava/util/List;
                    invoke-static {}, $OVERFLOW_HELPER->finishCollect()Ljava/util/List;
                    move-result-object v4
                    if-eqz v4, :skip_moved_section
                    new-instance v5, ${GrokNames.OVERFLOW_SECTION}
                    const/4 v6, 0x0
                    const/4 v7, 0x6
                    invoke-direct {v5, v4, v6, v7}, ${GrokNames.NEW_OVERFLOW_SECTION}
                    invoke-virtual {v1, v6, v5}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V
                    :skip_moved_section
                    nop
                """,
            )

            // In the non-owner branch, v0 is List<Lh8/c3> while v2, v3, v4 (0), v12 (1), and p0 (v18) remain live.
            addInstructionsAtControlFlowLabel(
                nonOwnerConfigIndex,
                """
                    invoke-static {}, $OVERFLOW_HELPER->beginCollect()V
                    move-object/from16 v5, p0
                    invoke-static {v5}, ${GrokNames.POST_MENU}->${GrokNames.POST_MENU_METHOD}(${GrokNames.POST_STATE})Ljava/util/List;
                    invoke-static {}, $OVERFLOW_HELPER->finishCollect()Ljava/util/List;
                    move-result-object v5
                    if-eqz v5, :skip_non_owner_moved
                    new-instance v6, ${GrokNames.OVERFLOW_SECTION}
                    const/4 v7, 0x0
                    const/4 v8, 0x6
                    invoke-direct {v6, v5, v7, v8}, ${GrokNames.NEW_OVERFLOW_SECTION}
                    invoke-static {v0, v6}, $OVERFLOW_HELPER->prependSection(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;
                    move-result-object v0
                    :skip_non_owner_moved
                    nop
                """,
            )
        }
    }
}
