package dev.jason.gboardpatches.patches.gboard.features.japaneseime

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.japaneseqwertyglide.CONTINUE_LABEL
import dev.jason.gboardpatches.patches.gboard.features.japaneseqwertyglide.GboardJapaneseQwertyGlideTargets
import dev.jason.gboardpatches.patches.gboard.features.japaneseqwertyglide.JapaneseGlideHook
import dev.jason.gboardpatches.patches.gboard.features.japaneseqwertyglide.addEntryInterceptor
import dev.jason.gboardpatches.patches.gboard.features.japaneseqwertyglide.applyJapaneseGlideHook
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isFieldReference
import dev.jason.gboardpatches.patches.gboard.shared.isInvoke
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.isReference
import dev.jason.gboardpatches.patches.gboard.shared.isRegisterOperation
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * Hooks shared by the Japanese keyboard features (romaji glide, live conversion, Zenz reranking):
 * every SimpleJapaneseIme key event goes to GboardJapaneseImeEvents, and every candidate row of
 * JapanesePrimeKeyboard goes through GboardJapaneseCandidatePipeline. Each feature decides at
 * runtime whether it acts, so applying the hooks alone changes nothing.
 */
internal val gboardJapaneseImeHooksBytecodePatch = bytecodePatch(
    description = "將日文 IME 的按鍵事件與候選列交給擴充模組的共用管線（羅馬字滑行、即時變換、Zenz 重新排序）",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        JAPANESE_IME_HOOKS.forEach { hook ->
            val original = findMutableMethodOrThrow(hook.target)
            val patched = original.applyJapaneseGlideHook(hook)
            if (original !== patched) {
                hook.target.ownerClass(this).methods.apply {
                    remove(original)
                    add(patched)
                }
            }
        }
    }
}

private val EVENT_CALL = RuntimeCallId.JAPANESE_IME_HOOKS_ON_EVENT
private val CANDIDATES_CALL = RuntimeCallId.JAPANESE_IME_HOOKS_TRANSFORM_CANDIDATES

private fun abiReference(call: RuntimeCallId): String = RuntimeAbiCatalog.abi(call).reference

internal val JAPANESE_IME_HOOKS = listOf(
    JapaneseGlideHook(
        target = GboardJapaneseQwertyGlideTargets.japaneseImeEvent,
        call = EVENT_CALL,
        registerCount = 15,
        delegateRange = 0..4,
        isStockShape = { instructions ->
            instructions.firstOrNull()?.isInvoke("INVOKE_VIRTUAL", "Lojj;->g()Lqey;", 14) == true &&
                instructions[1].isRegisterOperation("MOVE_RESULT_OBJECT", 0) &&
                instructions.last().isOpcode("RETURN")
        },
        isDelegateShape = { block ->
            block[0].isInvoke("INVOKE_STATIC", abiReference(EVENT_CALL), 13, 14) &&
                block[1].isRegisterOperation("MOVE_RESULT", 0) &&
                block[2].isRegisterOperation("IF_EQZ", 0) &&
                block[3].isRegisterOperation("RETURN", 0) &&
                block[4].isOpcode("NOP")
        },
        mutate = {
            // v0 is written by the stock body's first instruction, so it is free at entry.
            // A consumed event (live conversion committed on Enter) returns true without Mozc.
            addEntryInterceptor(
                """
                    ${RuntimeCallEmitter.invoke(EVENT_CALL, "p0, p1")}
                    move-result v0
                    if-eqz v0, :$CONTINUE_LABEL
                    return v0
                """.trimIndent(),
            )
        },
    ),
    JapaneseGlideHook(
        target = GboardJapaneseQwertyGlideTargets.kanaCandidatesRender,
        call = CANDIDATES_CALL,
        registerCount = 8,
        delegateRange = 0..2,
        isStockShape = { instructions ->
            instructions.firstOrNull()?.isRegisterOperation("IGET_WIDE", 0, 4) == true &&
                instructions.first().isFieldReference("${GboardJapaneseQwertyGlideTargets.KEYBOARD}->E:J") &&
                instructions.count {
                    it.isInvoke("INVOKE_VIRTUAL", GboardJapaneseQwertyGlideTargets.CANDIDATE_VIEW_SET, 0, 5, 6, 7)
                } == 1 &&
                instructions.last().isOpcode("RETURN_VOID")
        },
        isDelegateShape = { block ->
            block[0].isInvoke("INVOKE_STATIC", abiReference(CANDIDATES_CALL), 4, 5, 6, 7) &&
                block[1].isRegisterOperation("MOVE_RESULT_OBJECT", 5) &&
                block[2].isRegisterOperation("CHECK_CAST", 5) && block[2].isReference("Ljava/util/List;")
        },
        mutate = {
            // p1 (the candidate list) is replaced by the pipeline's list (reordered, readings added).
            addInstructions(
                0,
                """
                    ${RuntimeCallEmitter.invoke(CANDIDATES_CALL, "p0, p1, p2, p3")}
                    move-result-object p1
                    check-cast p1, Ljava/util/List;
                """.trimIndent(),
            )
        },
    ),
)
