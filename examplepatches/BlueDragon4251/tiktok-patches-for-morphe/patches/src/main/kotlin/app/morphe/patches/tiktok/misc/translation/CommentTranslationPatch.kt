/*
 * Adapted from: https://github.com/icysymmetra/tiktok-patches-for-morphe
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 */
package app.morphe.patches.tiktok.misc.translation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tiktok.misc.extension.sharedExtensionPatch
import app.morphe.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.util.getReference
import app.morphe.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/morphe/extension/tiktok/translation/CommentBatchTranslator;"

internal val commentCellBindingPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)
    execute {
        BaseCommentCellBindFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val candidates = instructions.withIndex().mapNotNull { (index, instruction) ->
                val field = instruction.getReference<FieldReference>()
                    ?: return@mapNotNull null
                if (instruction.opcode != Opcode.IPUT_OBJECT ||
                    field.type != "Lcom/ss/android/ugc/aweme/comment/model/Comment;" ||
                    instruction !is TwoRegisterInstruction
                ) {
                    return@mapNotNull null
                }

                val managerRegister = instruction.registerB
                // The feed also initializes an analytics object with Comment and Aweme.
                // The translation holder is the one initialized with Context and Comment.
                val previous = instructions.getOrNull(index - 1)
                val previousField = previous?.getReference<FieldReference>()
                val writesContext = previous is TwoRegisterInstruction &&
                    previous.opcode == Opcode.IPUT_OBJECT && previous.registerB == managerRegister &&
                    previousField?.definingClass == field.definingClass &&
                    previousField.type == "Landroid/content/Context;"
                var matchingWrites = 0
                var lastWriteIndex = index
                val searchEnd = (index + 6).coerceAtMost(instructions.lastIndex)
                for (candidateIndex in (index + 1)..searchEnd) {
                    val candidate = instructions[candidateIndex]
                    val candidateField = candidate.getReference<FieldReference>()
                    if (candidate.opcode == Opcode.IPUT_OBJECT &&
                        candidate is TwoRegisterInstruction &&
                        candidate.registerB == managerRegister &&
                        candidateField?.definingClass == field.definingClass
                    ) {
                        matchingWrites++
                        lastWriteIndex = candidateIndex
                    }
                }

                if (matchingWrites >= 2) Triple(lastWriteIndex, managerRegister, writesContext) else null
            }
            val (managerReadyIndex, managerRegister) = candidates.singleOrNull { it.third }
                ?: candidates.singleOrNull()
                ?: throw PatchException(
                    "Translate comments: expected one initialized native manager, found ${candidates.size} candidates.",
                )
            // This is a mid-method hook. v0 may contain the manager or another live value.
            val scratch = getFreeRegisterProvider(managerReadyIndex + 1, 1, managerRegister)
                .getFreeRegister4Bit()

            addInstructions(
                managerReadyIndex + 1,
                """
                    move-object/from16 v$scratch, p0
                    iget-object v$scratch, v$scratch, Landroidx/recyclerview/widget/RecyclerView${'$'}ViewHolder;->itemView:Landroid/view/View;
                    invoke-static {v$scratch, v$managerRegister}, $EXTENSION_CLASS_DESCRIPTOR->registerCommentCell(Landroid/view/View;Ljava/lang/Object;)V
                """,
            )
        }
    }
}

@Suppress("unused")
val commentTranslationPatch = bytecodePatch(
    name = "Translate comments",
    description = "Adds comment translation controls using TikTok's translation system, with selectable language exclusions.",
    default = true,
) {
    dependsOn(commentCellBindingPatch)

    compatibleWith(*AppCompatibilities.tiktok4643())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/tiktok/settings/SettingsStatus;->enableCommentTranslation()V",
        )

        CommentListLoadedFingerprint.method.apply {
            val responseRead = implementation!!.instructions.withIndex()
                .firstOrNull { (_, instruction) ->
                    instruction.opcode == Opcode.IGET_OBJECT &&
                        instruction.getReference<FieldReference>()?.let { reference ->
                        reference.definingClass == "Lcom/ss/android/ugc/aweme/comment/model/CommentItemList;" &&
                            reference.name == "lazySplitItemsParseTask"
                    } == true
                } ?: throw PatchException(
                "Translate comments: could not locate loaded comment list response.",
            )
            // iget-object reads its receiver from B. A is the destination and can alias B.
            val response = (responseRead.value as TwoRegisterInstruction).registerB
            addInstruction(
                responseRead.index,
                "invoke-static {v$response}, $EXTENSION_CLASS_DESCRIPTOR->onCommentListLoaded(Ljava/lang/Object;)V",
            )
        }

        MultiCommentTranslationStartFingerprint.method.apply {
            if (parameterTypes.size != 3 || parameterTypes[0].toString() != "Ljava/util/List;" ||
                !parameterTypes[1].startsWith("L") || parameterTypes[2].toString() != "Z"
            ) throw PatchException("Translate comments: invalid batch entry signature.")
            val range = if (AccessFlags.STATIC.isSet(accessFlags)) "p0 .. p2" else "p1 .. p3"
            addInstruction(
                0,
                "invoke-static/range {$range}, $EXTENSION_CLASS_DESCRIPTOR->onNativeBatchStart(Ljava/lang/Object;Ljava/lang/Object;Z)V",
            )
        }

        MultiCommentTranslationCompleteFingerprint.method.apply {
            val validRunner = if (AccessFlags.STATIC.isSet(accessFlags)) {
                parameterTypes.singleOrNull()?.startsWith("L") == true
            } else {
                name == "run" && parameterTypes.isEmpty()
            }
            if (!validRunner) throw PatchException("Translate comments: unknown batch completion signature.")
            addInstruction(
                0,
                "invoke-static/range {p0 .. p0}, $EXTENSION_CLASS_DESCRIPTOR->onNativeBatchComplete(Ljava/lang/Object;)V",
            )
        }
    }
}
