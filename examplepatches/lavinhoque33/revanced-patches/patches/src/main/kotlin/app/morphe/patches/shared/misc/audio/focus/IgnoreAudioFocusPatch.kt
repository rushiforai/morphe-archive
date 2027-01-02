/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7298
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.shared.misc.audio.focus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.extension.Constants.EXTENSION_PATCH_STATUS_CLASS_DESCRIPTOR
import app.morphe.util.Utils.printWarn
import app.morphe.util.updatePatchStatus
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val IGNORE_FOCUS_TITLE = "Ignore audio focus"
internal const val IGNORE_FOCUS_SUMMARY = "Adds an option to play alongside other apps that play or record sound."
private const val EXTENSION = "Lapp/morphe/extension/shared/patches/IgnoreAudioFocusPatch;"

private object FocusListener : Fingerprint(
    name = "onAudioFocusChange",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(string("onAudioFocusChange: %d, since we are casting, abandon audio focus anyways.")),
)

private object FocusRequest : Fingerprint(
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("AudioFocus Requested")),
)

private data class CastingGuard(val method: MutableMethod, val index: Int, val register: Int, val field: FieldReference)

// Request runnables can contain many unrelated cases. Only use the guard immediately preceding the focus log.
private fun MutableMethod.castingGuard(logIndex: Int): CastingGuard? {
    val code = implementation?.instructions ?: return null
    val index = (logIndex - 1 downTo maxOf(0, logIndex - 10)).firstOrNull {
        code[it].opcode == Opcode.IGET_BOOLEAN
    } ?: return null
    val field = code[index].getReference<FieldReference>() ?: return null
    val register = (code[index] as TwoRegisterInstruction).registerA
    val branch = (index + 1 until logIndex).firstOrNull {
        code[it].opcode == Opcode.IF_EQZ || code[it].opcode == Opcode.IF_NEZ
    } ?: return null
    if ((code[branch] as OneRegisterInstruction).registerA != register) return null

    return CastingGuard(this, index + 1, register, field)
}

private fun CastingGuard.hookLoss() {
    // p1 is v17 on newer YouTube. Use /range and leave an actual Cast session entirely alone.
    method.addInstructionsWithLabels(
        index,
        """
            if-nez v$register, :native
            invoke-static/range { p1 .. p1 }, $EXTENSION->ignoreAudioFocusChange(I)Z
            move-result v$register
        """,
        ExternalLabel("native", method.getInstruction(index)),
    )
}

private fun CastingGuard.hookRequest() {
    method.addInstructions(
        index,
        """
            invoke-static { v$register }, $EXTENSION->skipAudioFocusRequest(Z)Z
            move-result v$register
        """,
    )
}

internal fun ignoreAudioFocusPatch(
    block: BytecodePatchBuilder.() -> Unit,
    prepareHandoff: BytecodePatchContext.() -> Boolean = { true },
    executeBlock: BytecodePatchContext.() -> Unit,
) = bytecodePatch(IGNORE_FOCUS_TITLE, IGNORE_FOCUS_SUMMARY) {
    block()

    execute {
        val warning = "Ignore audio focus: missing or ambiguous playback focus guards; skipping this version."
        val listener = FocusListener.matchAll(0..Int.MAX_VALUE).singleOrNull()?.let {
            it.method.castingGuard(it.instructionMatches.first().index)
        } ?: return@execute printWarn(warning)

        // Some builds have separate immediate and delayed-gain requests selected by a server flag.
        val requests = FocusRequest.matchAll(0..Int.MAX_VALUE).map {
            val guard = it.method.castingGuard(it.instructionMatches.first().index)
            if (guard == null || guard.field != listener.field) return@execute printWarn(warning)
            guard
        }
        if (requests.size !in 1..2) return@execute printWarn(warning)
        if (!prepareHandoff()) return@execute

        listener.hookLoss()
        requests.forEach { it.hookRequest() }
        updatePatchStatus(EXTENSION_PATCH_STATUS_CLASS_DESCRIPTOR, "IgnoreAudioFocus")
        executeBlock()
    }
}
