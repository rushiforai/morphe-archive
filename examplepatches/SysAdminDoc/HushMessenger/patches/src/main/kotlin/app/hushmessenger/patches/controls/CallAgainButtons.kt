package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Ask before a call on the call button under a call in a chat (#310). A one-to-one call's bubble has Call again and a
 * group call's bubble has Call again or Join, each run by a handler Messenger builds for the bubble (591 MDe and MDd, the
 * one-to-one's tap `F0F` reading the call's video flag at `A05.A07`, the group's its call log at `A01` and its button's
 * action at `A05`). The handler's tap takes the view and three Litho objects and starts the call itself, so there is no call
 * button to wrap. The hook at the top of the tap hands the handler, its arguments and where the call's video flag sits
 * to the extension, which asks first and runs the tap again after Call. Join goes straight through.
 *
 * Both handlers implement Litho's generic click interface, which hundreds of other handlers share, so the hook goes on
 * these two classes' own taps and never on the interface.
 */
internal const val CALL_AGAIN_BUTTON = "call_again_button"
internal const val CALL_AGAIN_ASK =
    "Lapp/hushmessenger/extension/CallConfirm;->callAgain(Ljava/lang/Object;Landroid/view/View;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)Z"

private const val CALL_AGAIN_ONE_TAP = "tap_one_to_one_call_in_thread_view"
private const val CALL_AGAIN_ONE_HANDLER = "DefaultRtcAdminMsgActionHandler"
private const val CALL_AGAIN_GROUP = "CALL_AGAIN"
private const val CALL_AGAIN_GROUP_MISSING = "CTA not found"
private const val CALL_AGAIN_LOG = "Lcom/facebook/messaging/model/messages/MessengerCallLogProperties;"
private const val CALL_AGAIN_VIEW = "Landroid/view/View;"
/** The tap's own registers the hook borrows: the handler, the view, three objects and the video path. */
private const val CALL_AGAIN_LOCALS = 6

/** A bubble handler's tap: an instance method taking a view and three objects, answering nothing, with room for the hook. */
private fun Method.isCallAgainTap(): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V") return false
    val types = parameterTypes.map { it.toString() }
    if (types.size != 4 || types[0] != CALL_AGAIN_VIEW || types.drop(1).any { !it.startsWith("L") }) return false
    val registers = implementation?.registerCount ?: return false
    return registers - types.size - 1 >= CALL_AGAIN_LOCALS
}

private fun Method.callAgainFieldReads(): List<Pair<FieldReference, FieldReference?>> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    return code.indices.mapNotNull { at ->
        val holder = code[at]
        if (holder.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        val field = (holder as ReferenceInstruction).reference as FieldReference
        if (field.definingClass != definingClass) return@mapNotNull null
        val next = code.getOrNull(at + 1)
        val flag = if (next?.opcode == Opcode.IGET_BOOLEAN &&
            (next as TwoRegisterInstruction).registerB == (holder as TwoRegisterInstruction).registerA) {
            ((next as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == field.type }
        } else null
        field to flag
    }
}

/**
 * Where the video flag sits, as the extension reads it: the first yes or no the tap reads straight off one of the
 * handler's own fields (a one-to-one bubble's call details, `A05.A07`), else the handler's call log, whose one yes or no
 * the extension reads (a group bubble's starter reads it, `A01`). Null when the tap shows neither.
 */
internal fun Method.callAgainVideo(): String? {
    val reads = callAgainFieldReads()
    reads.firstOrNull { it.second != null }?.let { (field, flag) -> return "${field.name}.${flag!!.name}" }
    return reads.map { it.first }.firstOrNull { it.type == CALL_AGAIN_LOG }?.name
}

/** The taps of both bubbles' handlers, before the second string each one loads is checked. */
internal val callAgainTaps = MethodCheck {
    val oneToOne = loadsString(CALL_AGAIN_ONE_TAP)()
    val group = loadsString(CALL_AGAIN_GROUP)()
    val test: MethodTest = { cls, method -> method.isCallAgainTap() && (oneToOne(cls, method) || group(cls, method)) }
    test
}

/**
 * The one-to-one bubble's tap, then the group bubble's, only while exactly one method has each one's shape and strings.
 * One without the other is nothing, as a menu with only its audio row is (findProfileMenuCalls).
 */
internal fun findCallAgainButtons(classes: Iterable<ClassDef>, tables: Map<String, Map<Int, String>> = activeStringTables): List<Method> {
    val taps = callAgainTaps.methods(classes).filter { it.callAgainVideo() != null }
    fun loading(first: String, second: String) = taps.filter { method ->
        val code = method.implementation!!.instructions.toList()
        code.indexOfAnchor(first, tables) >= 0 && code.indexOfAnchor(second, tables) >= 0
    }
    val oneToOne = loading(CALL_AGAIN_ONE_TAP, CALL_AGAIN_ONE_HANDLER)
    val group = loading(CALL_AGAIN_GROUP, CALL_AGAIN_GROUP_MISSING)
    return if (oneToOne.size == 1 && group.size == 1) oneToOne + group else emptyList()
}

private fun callAgainChanged(method: Method): Nothing =
    throw PatchException("Messenger controls: the call bubble's ${method.hookId()} no longer matches the tested build")

internal fun Method.validateCallAgain() {
    if (!isCallAgainTap() || callAgainVideo() == null || 0 in jumpTargets()) callAgainChanged(this)
}

/** At the top of the tap: when the extension takes the tap, the handler starts nothing. */
internal fun MutableMethod.injectCallAgain() {
    validateCallAgain()
    val video = callAgainVideo()!!
    addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            move-object/from16 v1, p1
            move-object/from16 v2, p2
            move-object/from16 v3, p3
            move-object/from16 v4, p4
            const-string v5, "$video"
            invoke-static/range {v0 .. v5}, $CALL_AGAIN_ASK
            move-result v0
            if-eqz v0, :stock_behavior
            return-void
        """.trimIndent(),
        ExternalLabel("stock_behavior", getInstruction(0)),
    )
}
