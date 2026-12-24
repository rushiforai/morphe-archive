/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.crimera.patches.instagram.misc.directMessage.chatSwipe

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.poolAsks
import app.crimera.patches.instagram.utils.bytecode.pooledString
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val THREAD_ID_LABEL = ", threadId="

private const val TEXT = "Ljava/lang/String;"
private const val APPEND_TEXT = "Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;"

private fun refuseViewerChat(detail: String): Nothing = throw PatchException("Reels viewers from chats: $detail")

internal val viewerChatPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch)

    execute {
        val found = try {
            findViewerChat()
        } catch (refusal: PatchException) {
            chatSwipeLog.warning("${refusal.message}. Reels opened from a chat are read as any other viewer's.")
            return@execute
        }
        readViewerChats(found)
    }
}

internal class ViewerChatFields(val source: String, val direct: String, val thread: String)

internal fun BytecodePatchContext.findViewerChat(): ViewerChatFields {
    val config = classDefByOrNull(VIEWER_CONFIG) ?: refuseViewerChat("$VIEWER_CONFIG isn't in this build")
    fun configField(type: String): String {
        val fields = config.fields.filter { it.type == type && !AccessFlags.STATIC.isSet(it.accessFlags) }
        val field = fields.singleOrNull() ?: refuseViewerChat("$VIEWER_CONFIG holds ${fields.size} $type fields, not one")
        return "$VIEWER_CONFIG->${field.name}:$type"
    }
    val source = configField(VIEWER_SOURCE)
    val direct = configField(DIRECT_DATA)

    val data = classDefByOrNull(DIRECT_DATA) ?: refuseViewerChat("$DIRECT_DATA isn't in this build")
    val texts = data.methods.filter {
        it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == TEXT && it.implementation != null &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val text = texts.singleOrNull() ?: refuseViewerChat("$DIRECT_DATA has ${texts.size} toString methods, not one")
    val code = text.code()
    val where = "$DIRECT_DATA->toString"
    val pooled = poolAsks(code).filter { (at, number) ->
        pooledString((code[at] as ReferenceInstruction).reference as MethodReference, number) == THREAD_ID_LABEL
    }.mapNotNull { (at, _) -> (at + 1).takeIf { code.getOrNull(it)?.opcode == Opcode.MOVE_RESULT_OBJECT } }
    val labels = code.indices.filter { ((code[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == THREAD_ID_LABEL } + pooled
    val label = labels.singleOrNull() ?: refuseViewerChat("$where names \"$THREAD_ID_LABEL\" ${labels.size} times, not once")
    val appends = (label + 1 until code.size).filter { at ->
        code[at].opcode == Opcode.INVOKE_VIRTUAL && (code[at] as? ReferenceInstruction)?.reference.let { it is MethodReference && it.name == "append" }
    }
    val labelRegister = (code[label] as OneRegisterInstruction).registerA
    appends.getOrNull(0)?.takeIf { at ->
        "${(code[at] as ReferenceInstruction).reference}" == APPEND_TEXT && (code[at] as FiveRegisterInstruction).registerD == labelRegister &&
            (label + 1 until at).none { code[it].writes(labelRegister) }
    } ?: refuseViewerChat("$where doesn't append \"$THREAD_ID_LABEL\" right after loading it")
    val idAppend = appends.getOrNull(1)?.takeIf { "${(code[it] as ReferenceInstruction).reference}" == APPEND_TEXT }
        ?: refuseViewerChat("$where doesn't append a text right after \"$THREAD_ID_LABEL\"")
    val thread = readBefore(code, idAppend, (code[idAppend] as FiveRegisterInstruction).registerD)
        ?: refuseViewerChat("$where appends a text after \"$THREAD_ID_LABEL\" that isn't one of its own fields")
    val jumps = text.jumpTargets()
    if ((thread.first + 1..idAppend).any { it in jumps }) {
        refuseViewerChat("$where branches between reading the chat's id and appending it")
    }
    if (thread.second.let { it.definingClass != DIRECT_DATA || it.type != TEXT }) {
        refuseViewerChat("$where appends ${thread.second} after \"$THREAD_ID_LABEL\", not a text field of its own")
    }
    return ViewerChatFields(source, direct, "${thread.second}")
}

private fun readBefore(code: List<Instruction>, at: Int, register: Int): Pair<Int, FieldReference>? {
    var held = register
    for (index in at - 1 downTo 0) {
        val instruction = code[index]
        if (!instruction.writes(held)) continue
        when (instruction.opcode) {
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> held = (instruction as TwoRegisterInstruction).registerB
            Opcode.IGET_OBJECT -> return instruction.field()?.let { index to it }
            else -> return null
        }
    }
    return null
}

internal fun BytecodePatchContext.readViewerChats(found: ViewerChatFields) {
    val stubs = mutableClassDefBy(VIEWER_CHAT).methods
    fun bridge(name: String, returns: String) = stubs.singleOrNull {
        it.name == name && it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;") && it.returnType == returns &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuseViewerChat("the extension has no public static $name bridge reading a viewer's config")
    bridge("viewerSource", "Ljava/lang/Object;").addInstructions(
        0,
        """
            check-cast p0, $VIEWER_CONFIG
            iget-object p0, p0, ${found.source}
            return-object p0
        """,
    )
    bridge("chatThread", TEXT).addInstructionsWithLabels(
        0,
        """
            check-cast p0, $VIEWER_CONFIG
            iget-object p0, p0, ${found.direct}
            if-nez p0, :read
            const/4 p0, 0x0
            return-object p0
            :read
            iget-object p0, p0, ${found.thread}
            return-object p0
        """,
    )
}
