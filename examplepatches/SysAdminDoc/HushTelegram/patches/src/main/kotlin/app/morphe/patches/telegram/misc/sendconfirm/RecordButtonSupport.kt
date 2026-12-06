/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendconfirm

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireLocals
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction

internal const val RECORD_BUTTON = "$EXTENSION_PACKAGE/misc/RecordButton;"
internal const val INAPP_CAMERA = "Lorg/telegram/messenger/SharedConfig;->inappCamera:Z"
private const val RECORD_ENTER_VIEW = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val RECORD_FRAME = "Landroid/widget/FrameLayout;"
private const val RECORD_CANVAS = "Landroid/graphics/Canvas;"
/** The preference key the chat bar's round video check reads a channel's last record mode from. */
private const val ROUND_MODE_CHANNEL = "currentModeVideoChannel"
private const val HIDDEN_HOOK = "$RECORD_BUTTON->hidden(Ljava/lang/Object;)Z"
private const val CAMERA_HOOK = "$RECORD_BUTTON->camera(I)I"
private const val VOICE_HOOK = "$RECORD_BUTTON->voice(I)I"
/** Telegram's check that a group or channel takes voice messages, which the chat bar keeps the answer of. */
internal const val CAN_SEND_VOICE = "Lorg/telegram/messenger/ChatObject;->canSendVoice(Lorg/telegram/tgnet/TLRPC\$Chat;)Z"

/**
 * Hide the record button (#140): the record button's own draw and its touch handler, each asking
 * the extension first thing. On yes the draw draws nothing and the touch handler says it didn't
 * take the touch. The button stays visible as far as Telegram knows, so the bar still swaps it for
 * Send as you type.
 */
internal class RecordHideSite(val draw: MutableMethod, val touch: MutableMethod) {
    fun rehearse() {
        insert(MutableMethod(ImmutableMethod.of(draw)), MutableMethod(ImmutableMethod.of(touch)))
    }

    fun apply() = insert(draw, touch)

    private fun insert(draw: MutableMethod, touch: MutableMethod) {
        draw.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p0}, $HIDDEN_HOOK
            move-result v0
            if-eqz v0, :hush_show
            return-void
        """, ExternalLabel("hush_show", draw.getInstruction(0)))
        touch.addInstructionsWithLabels(0, """
            invoke-static/range {p0 .. p0}, $HIDDEN_HOOK
            move-result v0
            if-eqz v0, :hush_show
            const/4 v0, 0x0
            return v0
        """, ExternalLabel("hush_show", touch.getInstruction(0)))
    }
}

/**
 * Record voice messages only (#140): right after the chat bar's round video check reads the in-app
 * camera switch, the extension's answer takes the register's place, so off goes down Telegram's own
 * path for a phone with that switch off.
 */
internal class VoiceOnlySite(val check: MutableMethod, val at: Int) {
    private val register get() = check.controlBody()[at].namedRegisters().single()

    fun rehearse() = insert(MutableMethod(ImmutableMethod.of(check)))

    fun apply() = insert(check)

    private fun insert(target: MutableMethod) {
        target.addInstructions(at + 1, """
            invoke-static {v$register}, $CAMERA_HOOK
            move-result v$register
        """)
    }
}

/**
 * Record round video messages only (#140): right after each read of the chat bar's own record of
 * whether the chat takes voice messages, the extension's answer takes the register's place. Off
 * goes down Telegram's path for a chat that doesn't take them: the button opens on round video, a
 * tap stays there, and a hold that would record voice shows Telegram's own restriction hint.
 */
internal class RoundOnlySite(val field: String, val reads: List<Pair<MutableMethod, Instruction>>) {
    /**
     * Where each read sits in its method now. The reads are held as the instructions themselves,
     * since the record button's touch handler also takes the round video questions first.
     */
    private fun positions() = reads.groupBy({ it.first }, { read -> read.first.controlBody().indexOfFirst { it === read.second } })

    fun rehearse() = positions().forEach { (method, at) -> insert(MutableMethod(ImmutableMethod.of(method)), at) }

    fun apply() = positions().forEach { (method, at) -> insert(method, at) }

    private fun insert(target: MutableMethod, reads: List<Int>) {
        if (reads.any { it < 0 }) throw PatchException("a read of the chat bar's voice message record moved")
        // The later one first, so the earlier one's index still holds.
        for (at in reads.sortedDescending()) {
            val register = target.controlBody()[at].namedRegisters().first()
            target.addInstructions(at + 1, """
                invoke-static {v$register}, $VOICE_HOOK
                move-result v$register
            """)
        }
    }
}

/** What the record button switches found, each with why it's missing when it isn't there. */
internal class RecordButtonSites(
    val hide: RecordHideSite?, val hideMissing: String?,
    val voiceOnly: VoiceOnlySite?, val voiceOnlyMissing: String?,
    val roundOnly: RoundOnlySite?, val roundOnlyMissing: String?,
)

/**
 * The record button's frame is the class whose touch handler [touch] sends a round video, as the
 * questions found it: a FrameLayout the chat bar keeps in a field, with its own draw. The round
 * video check is the chat bar's one method that both reads a channel's last record mode and the in-app
 * camera switch, which it reads once, testing it right away. Each part that doesn't fit leaves only
 * its own switch out.
 */
internal fun BytecodePatchContext.resolveRecordButton(touch: MutableMethod): RecordButtonSites {
    // The extension's side first: a build without it is broken, not a Telegram that changed.
    requireStatusMethod("hideRecordButton")
    requireStatusMethod("recordVoiceOnly")
    requireStatusMethod("recordRoundOnly")
    controlHook(RECORD_BUTTON, "hidden", listOf("Ljava/lang/Object;"), "Z")
    controlHook(RECORD_BUTTON, "camera", listOf("I"), "I")
    controlHook(RECORD_BUTTON, "voice", listOf("I"), "I")
    var hideMissing: String? = null
    val hide = try {
        val frame = tgMutableClassDefBy(touch.definingClass)
        recordShape(frame.superclass == RECORD_FRAME, "the record button is no longer a FrameLayout of its own")
        recordShape(tgMutableClassDefBy(RECORD_ENTER_VIEW).fields.any { it.type == frame.type && !AccessFlags.STATIC.isSet(it.accessFlags) },
            "the chat bar no longer keeps its record button")
        val draw = frame.methods.filter {
            it.name == "dispatchDraw" && it.parameterTypes.map { p -> p.toString() } == listOf(RECORD_CANVAS) && it.returnType == "V" &&
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
        }.recordSingle("the record button's draw")
        for ((method, what) in listOf(draw to "the record button's draw", touch to "the record button's touch handler")) {
            method.requireLocals(what, 1)
            val flow = ControlFlow.of(method)
            recordShape(flow.normal.none { 0 in it } && flow.exceptional.none { 0 in it }, "something jumps back to the start of $what")
        }
        RecordHideSite(draw, touch)
    } catch (unfit: PatchException) {
        hideMissing = unfit.message
        null
    }
    var voiceOnlyMissing: String? = null
    val voiceOnly = try {
        val enter = tgMutableClassDefBy(RECORD_ENTER_VIEW)
        val reads = enter.methods.filter { m ->
            m.controlBody().any { it.opcode == Opcode.SGET_BOOLEAN && it.controlRef() == INAPP_CAMERA }
        }
        val check = reads.filter { m -> m.controlBody().any { it.controlString() == ROUND_MODE_CHANNEL } }
            .recordSingle("the chat bar's round video check")
        recordShape(reads.size == 1, "the chat bar reads the in-app camera switch outside its round video check")
        val body = check.controlBody()
        val at = body.indices.filter { body[it].opcode == Opcode.SGET_BOOLEAN && body[it].controlRef() == INAPP_CAMERA }
            .recordSingle("the round video check's read of the in-app camera switch")
        val register = body[at].namedRegisters().single()
        val test = body.getOrNull(at + 1)
        recordShape(test != null && test.opcode in listOf(Opcode.IF_NEZ, Opcode.IF_EQZ) && test.namedRegisters() == listOf(register),
            "the round video check no longer tests the in-app camera switch right after reading it")
        recordShape(register < 16, "the round video check reads the in-app camera switch into a register a hook can't pass")
        val flow = ControlFlow.of(check)
        recordShape(flow.normal.indices.none { it != at && at + 1 in flow.normal[it] } && flow.exceptional.none { at + 1 in it },
            "something jumps to the round video check's test of the in-app camera switch")
        VoiceOnlySite(check, at)
    } catch (unfit: PatchException) {
        voiceOnlyMissing = unfit.message
        null
    }
    var roundOnlyMissing: String? = null
    val roundOnly = try {
        val enter = tgMutableClassDefBy(RECORD_ENTER_VIEW)
        // The round video check asks Telegram whether a group takes voice messages and keeps the answer in a field of the chat bar.
        val check = enter.methods.filter { m ->
            val body = m.controlBody()
            body.any { it.controlString() == ROUND_MODE_CHANNEL } && body.any { it.controlRef() == CAN_SEND_VOICE }
        }.recordSingle("the chat bar's round video check that asks about voice messages")
        val body = check.controlBody()
        val field = body.indices.filter { body[it].controlRef() == CAN_SEND_VOICE }.mapNotNull { at ->
            val result = body.getOrNull(at + 1)
            val store = body.getOrNull(at + 2)
            store?.controlRef().takeIf {
                result?.opcode == Opcode.MOVE_RESULT && store?.opcode == Opcode.IPUT_BOOLEAN &&
                    store.namedRegisters().first() == result.namedRegisters().single() && store.controlField()?.definingClass == enter.type
            }
        }.distinct().recordSingle("the chat bar's record of whether a chat takes voice messages")
        val reads = mutableListOf<Pair<MutableMethod, Instruction>>()
        val owners = mutableListOf<String>()
        forEachClassMentioning(Mention.reference(field)) { cls ->
            if (!cls.type.startsWith("Lapp/hushtelegram/")) owners += cls.type
        }
        for (owner in owners) for (method in tgMutableClassDefBy(owner).methods) {
            val code = method.controlBody()
            val at = code.indices.filter { code[it].opcode == Opcode.IGET_BOOLEAN && code[it].controlRef() == field }
            if (at.isEmpty()) continue
            val flow = ControlFlow.of(method)
            for (read in at) {
                recordShape(flow.normal.indices.none { it != read && read + 1 in flow.normal[it] } && flow.exceptional.none { read + 1 in it },
                    "something jumps past a read of the chat bar's voice message record")
            }
            at.forEach { reads += method to code[it] }
        }
        recordShape(reads.any { it.first.definingClass == check.definingClass && it.first.name == check.name },
            "the round video check no longer reads whether a chat takes voice messages")
        RoundOnlySite(field, reads)
    } catch (unfit: PatchException) {
        roundOnlyMissing = unfit.message
        null
    }
    return RecordButtonSites(hide, hideMissing, voiceOnly, voiceOnlyMissing, roundOnly, roundOnlyMissing)
}

/** Throws [why] as it stands, which the patch's warning quotes. */
private fun recordShape(ok: Boolean, why: String) {
    if (!ok) throw PatchException(why)
}

private fun <T> List<T>.recordSingle(why: String): T {
    recordShape(size == 1, "$why is missing or ambiguous")
    return single()
}
