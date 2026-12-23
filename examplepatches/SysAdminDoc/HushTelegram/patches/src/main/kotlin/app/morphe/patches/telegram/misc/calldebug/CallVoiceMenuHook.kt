/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.calldebug

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefByOrNull
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CALL_VOICE_ROW = "$EXTENSION_PACKAGE/misc/CallVoiceRow;"
/** ActionBar's setter for the class that hears its taps, whose name every build keeps. */
internal const val MENU_TAPS_SETTER = "setActionBarMenuOnItemClick"
/** addSubItem(id, icon, text), whose text R8 sometimes widens to a CharSequence. */
private val SUB_ITEM_TEXTS = setOf("Ljava/lang/String;", "Ljava/lang/CharSequence;")

/**
 * The voice changer's row in the voice chat screen's menu. [build] is GroupCallActivity's
 * constructor, which fills the menu in [menu] and adds the invite link row to it with the icon in
 * [icon] through [addSubItem]. [taps] hears every tap in that menu and on the action bar.
 */
internal class CallVoiceMenuHook(
    val build: MutableMethod, val menu: Int, val icon: Int, val addSubItem: String, val taps: MutableMethod,
) {
    /** Where the invite link row is added. Read again each time, since the record buttons go into the same constructor. */
    val index get() = build.body().firstPlainRow()
    val code get() = "invoke-static {v$menu, v$icon}, $CALL_VOICE_ROW->menu(Ljava/lang/Object;I)V"
}

/** The row's hooks, or why the menu can't take one. Nothing is edited here. */
internal class CallVoiceMenuPlan(val hook: CallVoiceMenuHook?, val missing: String?)

internal fun BytecodePatchContext.resolveCallVoiceMenu(): CallVoiceMenuPlan = try {
    CallVoiceMenuPlan(callVoiceMenuHook(), null)
} catch (why: CallAudioMissing) {
    CallVoiceMenuPlan(null, why.message.orEmpty())
}

/** Adds the row and its tap, already assembled on copies. Answers whether there was a menu to take it. */
internal fun BytecodePatchContext.applyCallVoiceMenu(plan: CallVoiceMenuPlan): Boolean {
    val hook = plan.hook ?: return false
    writeRowStub(hook.addSubItem, true)
    hook.build.addInstructionsAtControlFlowLabel(hook.index, hook.code)
    hook.taps.addInstructions(0, TAPPED)
    return true
}

private const val TAPPED = "invoke-static/range {p1 .. p1}, $CALL_VOICE_ROW->tapped(I)V"

private fun BytecodePatchContext.callVoiceMenuHook(): CallVoiceMenuHook {
    val build = voiceChatConstructor()
    val body = build.body()
    val index = body.firstPlainRow()
    if (index < 0) missingCallAudio("the voice chat menu no longer adds its rows")
    val (menu, _, icon) = body[index].namedRegisters()
    if (menu > 15 || icon > 15) missingCallAudio("the voice chat menu moved to registers a hook can't reach")
    val addSubItem = body[index].controlRef()!!

    val sets = body.indices.filter { body[it].opcode == Opcode.INVOKE_VIRTUAL && body[it].call()?.let { call ->
        call.origName == MENU_TAPS_SETTER && call.origReturnType == "V" && call.parameterTypes.size == 1 } == true }
    if (sets.size != 1) missingCallAudio("the voice chat menu's taps are heard in ${sets.size} places")
    val made = body.lastWrite(sets.single(), body[sets.single()].namedRegisters()[1])
    if (made == null || body[made].opcode != Opcode.NEW_INSTANCE) missingCallAudio("the voice chat menu's taps are no longer heard by a class of its own")
    val hearing = tgMutableClassDefByOrNull(body[made].controlRef()!!)
        ?: missingCallAudio("the class that hears the voice chat menu's taps is gone")
    val taps = hearing.methods.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
        it.parameterTypes.map(CharSequence::toString) == listOf("I") && it.implementation != null }
        ?: missingCallAudio("the voice chat menu's taps are heard in more than one way")
    if (taps.jumpedOnto(0)) missingCallAudio("something jumps back to the start of the voice chat menu's taps")

    val hook = CallVoiceMenuHook(build, menu, icon, addSubItem, taps)
    try {
        requireReachable(addSubItem, false)
        writeRowStub(addSubItem, false)
        MutableMethod(ImmutableMethod.of(build)).addInstructionsAtControlFlowLabel(index, hook.code)
        MutableMethod(ImmutableMethod.of(taps)).addInstructions(0, TAPPED)
    } catch (refused: Exception) {
        missingCallAudio("the voice chat menu's row doesn't assemble: ${refused.message}")
    }
    return hook
}

/** The first row added with an icon and nothing else: the invite link's, which every voice chat and live stream can have. */
private fun List<Instruction>.firstPlainRow() = indexOfFirst { it.addsPlainRow() }

private fun Instruction.addsPlainRow() = opcode == Opcode.INVOKE_VIRTUAL && call()?.let { call ->
    val takes = call.origParameterTypes
    takes.size == 3 && takes[0] == "I" && takes[1] == "I" && takes[2] in SUB_ITEM_TEXTS && call.returnType.startsWith("L")
} == true

/** Gives the extension this build's way of adding a row to a menu. */
private fun BytecodePatchContext.writeRowStub(addSubItem: String, install: Boolean) {
    writeStub(CALL_VOICE_ROW, "addRow", 5, """
        check-cast p0, ${addSubItem.substringBefore("->")}
        invoke-virtual {p0, p1, p2, p3}, $addSubItem
        move-result-object v0
        return-object v0
    """, install)
}
