package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Select all in Messenger's newer Delete messages (#207). Accounts that get it hold a message, tap Delete, and pick
 * messages by their circles above a Delete (n) button, so the Unsend dialog's Pick more never shows. Delete and every
 * circle tap make one call with the chat, where the count goes, the message and whether it's ticked. The first hook
 * hands the extension that call's arguments, and the second hands it each event the Delete bar gets, which says when
 * picking starts, how many are ticked, and when it ends. The extension's chip then makes the circle tap's call for
 * every message the chat has loaded, through a stub the patch fills with this build's call, and finds them by their
 * ids through a second stub.
 */
internal const val UNSEND_MORE_PICKING = "unsend_more_picking"
internal const val UNSEND_PICKING_HOST = "Lapp/hushmessenger/extension/UnsendPicking;"
internal const val UNSEND_PICKING_PICKED =
    "$UNSEND_PICKING_HOST->picked(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val UNSEND_PICKING_EVENT =
    "$UNSEND_PICKING_HOST->bulkDelete(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val UNSEND_PICKING_PICK =
    "$UNSEND_PICKING_HOST->pick(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V"
internal const val UNSEND_PICKING_ID = "$UNSEND_PICKING_HOST->pickId(Ljava/lang/Object;)Ljava/lang/String;"
/** The extension stubs the patch fills in with this build's code. */
internal val UNSEND_PICKING_STUBS = listOf(UNSEND_PICKING_PICK, UNSEND_PICKING_ID)

/** Delete and a circle tap send the first with the count ticked. Leaving picking sends the second. */
internal const val ENTER_BULK_DELETE = "Lcom/facebook/xapp/messaging/composer/replacement/event/EnterBulkDeleteEvent;"
internal const val EXIT_BULK_DELETE = "Lcom/facebook/xapp/messaging/message/multiselect/event/ExitBulkDeleteEvent;"
internal const val PICKING_COMPOSER_EVENT = "Lcom/facebook/xapp/messaging/composer/event/ComposerEvent;"
private const val PICKING_THREAD_KEY = "Lcom/facebook/messaging/model/threadkey/ThreadKey;"
private const val PICKING_ID = "getId"
private const val PICKING_STRING = "Ljava/lang/String;"

/** The two hooked methods, and the circle tap's call, whose class and middle parameters the stubs cast to. */
internal class UnsendPickingRecipe(val sites: List<Method>, val pick: String, val picker: String, val sink: String, val message: String)

internal var unsendPickingRecipe: UnsendPickingRecipe? = null

private fun Instruction.pickingRef() = (this as? ReferenceInstruction)?.reference
private fun Method.pickingCode() = implementation?.instructions?.toList() ?: emptyList()
private fun Method.pickingParams() = parameterTypes.map { it.toString() }
private fun Method.isPickingInstance() = !AccessFlags.STATIC.isSet(accessFlags) && !AccessFlags.PRIVATE.isSet(accessFlags) &&
    !AccessFlags.ABSTRACT.isSet(accessFlags) && implementation != null && returnType == "V" && name != "<init>"

/**
 * The call Delete and a circle tap make, as every 591 build writes it (LX/BBY;->A00 on 348119500): an instance method taking the chat's ThreadKey,
 * where the count goes, the message and a boolean, that reads the message's id, makes the one EnterBulkDeleteEvent and
 * hands it to its second parameter as a ComposerEvent. Nothing jumps onto its first instruction.
 */
internal fun Method.isUnsendPickSite(): Boolean {
    if (!isPickingInstance()) return false
    val params = pickingParams()
    if (params.size != 4 || params[0] != PICKING_THREAD_KEY || params[3] != "Z" || !params[1].startsWith("L") || !params[2].startsWith("L"))
        return false
    val code = pickingCode()
    val sink = implementation!!.registerCount - 3
    if (code.count { it.opcode == Opcode.NEW_INSTANCE && (it.pickingRef() as? TypeReference)?.type == ENTER_BULK_DELETE } != 1) return false
    val told = code.count { call ->
        val ref = call.pickingRef() as? MethodReference
        call.opcode == Opcode.INVOKE_INTERFACE && call is FiveRegisterInstruction && ref != null && ref.definingClass == params[1] &&
            ref.parameterTypes.map { it.toString() } == listOf(PICKING_COMPOSER_EVENT) && call.registerC == sink
    }
    val readsId = code.any { call ->
        val ref = call.pickingRef() as? MethodReference
        call.opcode == Opcode.INVOKE_INTERFACE && ref != null && ref.definingClass == params[2] && ref.name == PICKING_ID &&
            ref.parameterTypes.isEmpty() && ref.returnType == PICKING_STRING
    }
    return told == 1 && readsId && 0 !in jumpTargets()
}

/**
 * The Delete bar's event handler, as every 591 build writes it (LX/94Y;->EAQ on 348119500): an instance method whose last of four parameters is the
 * ComposerEvent, checking it against both EnterBulkDeleteEvent and ExitBulkDeleteEvent. Nothing jumps onto its start.
 */
internal fun Method.isUnsendPickingEventSite(): Boolean {
    if (!isPickingInstance()) return false
    val params = pickingParams()
    // The hook hands p0 to p4 on as five objects, so no parameter may be a primitive or take two registers.
    if (params.size != 4 || params[3] != PICKING_COMPOSER_EVENT || params.any { it.length == 1 }) return false
    val checked = pickingCode().filter { it.opcode == Opcode.INSTANCE_OF }.mapNotNull { (it.pickingRef() as? TypeReference)?.type }
    return ENTER_BULK_DELETE in checked && EXIT_BULK_DELETE in checked && 0 !in jumpTargets()
}

/** Both methods, or neither when either one isn't there exactly once. */
internal fun resolveUnsendPicking(classes: Iterable<ClassDef>): UnsendPickingRecipe? {
    val methods = classes.flatMap { it.methods }
    val pick = methods.filter { it.isUnsendPickSite() }.singleOrNull() ?: return null
    val event = methods.filter { it.isUnsendPickingEventSite() }.singleOrNull() ?: return null
    val params = pick.pickingParams()
    val call = "${pick.definingClass}->${pick.name}(${params.joinToString("")})V"
    return UnsendPickingRecipe(listOf(pick, event), call, pick.definingClass, params[1], params[2])
}

/** The circle tap's call and the Delete bar's event handler. */
internal fun findUnsendPicking(classes: Iterable<ClassDef>): List<Method> {
    unsendPickingRecipe = resolveUnsendPicking(classes)
    return unsendPickingRecipe?.sites ?: emptyList()
}

/** Whether an earlier pass already hooked this method. */
private fun Method.hasUnsendPickingHook() = pickingCode().any {
    (it.pickingRef() as? MethodReference)?.toString().let { call -> call == UNSEND_PICKING_PICKED || call == UNSEND_PICKING_EVENT }
}

internal fun MutableMethod.validateUnsendPicking() {
    if (hasUnsendPickingHook()) return
    if (!isUnsendPickSite() && !isUnsendPickingEventSite())
        throw PatchException("Messenger controls: ${hookId()} isn't Delete messages' circle tap or its Delete bar")
}

/** The extension hears each pick and each Delete bar event first, and Messenger goes on as before. A second pass changes nothing. */
internal fun MutableMethod.injectUnsendPicking() {
    validateUnsendPicking()
    if (hasUnsendPickingHook()) return
    if (isUnsendPickSite()) addInstructions(0, "invoke-static/range {p0 .. p3}, $UNSEND_PICKING_PICKED")
    else addInstructions(0, "invoke-static/range {p0 .. p4}, $UNSEND_PICKING_EVENT")
}

/** The extension's stubs as shipped: static and not private, [UNSEND_PICKING_PICK] returning at once, [UNSEND_PICKING_ID] returning null. */
internal fun MutableMethod.validateUnsendPickingStub(id: String) {
    val code = pickingCode()
    val asShipped = when (id) {
        UNSEND_PICKING_PICK -> code.map { it.opcode } == listOf(Opcode.RETURN_VOID)
        UNSEND_PICKING_ID -> code.map { it.opcode } == listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT) && (code[0] as NarrowLiteralInstruction).narrowLiteral == 0
        else -> false
    }
    if (hookId() != id || !asShipped || !AccessFlags.STATIC.isSet(accessFlags) || AccessFlags.PRIVATE.isSet(accessFlags) ||
        implementation!!.tryBlocks.isNotEmpty())
        throw PatchException("Messenger controls: the Delete messages Select all extension stub changed")
}

/**
 * The stubs' replacements. pick(picker, chat, sink, message, on) makes the circle tap's call, ticking the message when
 * on isn't 0, and pickId(value) reads the id of a picking mode message, or gives null for anything else.
 */
internal fun unsendPickingBuilders(recipe: UnsendPickingRecipe, stub: (String) -> MutableMethod?): List<Pair<MutableMethod, MutableMethod>> {
    fun shipped(id: String) = (stub(id) ?: throw PatchException("Messenger controls: the Delete messages Select all extension stub is missing"))
        .also { it.validateUnsendPickingStub(id) }
    val pick = shipped(UNSEND_PICKING_PICK)
    val id = shipped(UNSEND_PICKING_ID)
    // One local and five parameters: p0 is v1 and p4 v5, all within the four-bit forms used here. The tick is a 0 or 1
    // constant on both paths, which the call's boolean takes.
    val ticked = pick.emptyCopy(6)
    ticked.addInstructionsWithLabels(0, """
        check-cast p0, ${recipe.picker}
        check-cast p1, $PICKING_THREAD_KEY
        check-cast p2, ${recipe.sink}
        check-cast p3, ${recipe.message}
        const/4 v0, 0x0
        if-eqz p4, :untick
        const/4 v0, 0x1
        :untick
        invoke-virtual {p0, p1, p2, p3, v0}, ${recipe.pick}
        return-void
    """.trimIndent())
    val read = id.emptyCopy(2)
    read.addInstructionsWithLabels(0, """
        instance-of v0, p0, ${recipe.message}
        if-eqz v0, :not_one
        check-cast p0, ${recipe.message}
        invoke-interface {p0}, ${recipe.message}->$PICKING_ID()$PICKING_STRING
        move-result-object v0
        return-object v0
        :not_one
        const/4 v0, 0x0
        return-object v0
    """.trimIndent())
    return listOf(pick to ticked, id to read)
}
