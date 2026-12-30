/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.crimera.patches.instagram.misc.directMessage.chatSwipe

import app.crimera.patches.instagram.entity.decoder.decoderEntity
import app.crimera.patches.instagram.misc.reels.origin.pandoGetter
import app.crimera.patches.instagram.misc.roundedcorners.REBOUND_VIEW_PAGER
import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.bytecode.classesCallingInto
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.localRegisterCount
import app.crimera.patches.instagram.utils.bytecode.methodsCalling
import app.crimera.patches.instagram.utils.bytecode.parameterRegister
import app.crimera.patches.instagram.utils.bytecode.parameterRegisterNumber
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Swipe through a chat's photos and posts"
internal const val WALK_OPEN = "$MEDIA_WALK->open(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/List;I)Ljava/util/List;"
internal const val WALK_START = "$MEDIA_WALK->startIndex()I"
internal const val WALK_PAGER = "$MEDIA_WALK->pager(Ljava/lang/Object;)V"
internal const val WALK_HOLD = "$MEDIA_WALK->holdDismiss()I"
internal const val WALK_TAP = "$MEDIA_WALK->tap(Ljava/lang/Object;Ljava/lang/Object;Landroid/view/View;Ljava/lang/Object;)I"

internal const val SHARED_OPEN = "sparse_media_viewer_reply_thread_subtype"
internal const val MEDIA_VIEWER = "Lcom/instagram/direct/fragment/permanentmedia/DirectAggregatedMediaViewerController;"
internal const val DRAG_NAN = "DirectMediaViewerDragControllerDelegate.onDrag scale is NaN"
internal const val ATTACHMENT_CAST = "null cannot be cast to non-null type com.instagram.direct.model.GenericFBAttachment"
internal const val THREAD_ENTRY = "ThreadEntry not found"
internal const val MEDIA_CACHE = "Lcom/instagram/feed/media/MediaCache;"

private const val ACTIVITY = "Landroidx/fragment/app/FragmentActivity;"
private const val PREVIEW_IMAGE = "Lcom/instagram/model/mediasize/ExtendedImageUrl;"
private const val LIST = "Ljava/util/List;"
private const val INTEGER = "Ljava/lang/Integer;"
private const val LONG = "Ljava/lang/Long;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val RECT = "Landroid/graphics/RectF;"
private const val VIEW = "Landroid/view/View;"
private const val CONTEXT = "Landroid/content/Context;"

private const val PAGE_ARGUMENTS = 20
private const val COMPACT_PAGE_ARGUMENTS = 11
private const val FIRST_FIXED_FLAG = 15
private const val FIRST_COMPACT_FLAG = 9
private val PAGE_FLAGS = listOf(0, 1, 0, 0, 1)

internal class WalkStub(val name: String, val registers: Int, val body: String)

internal class MediaWalkSite(
    val open: Method,
    val key: String,
    val mode: String,
    val list: String,
    val index: String,
    val albumMode: String,
    val pagerWrite: Int,
    val pagerRegister: Int,
    val hold: Method,
    val tap: Method,
    val tapRect: String,
    val tapView: String,
    val tapIdentifier: String,
    val stubs: List<WalkStub>,
)

private fun refuse(detail: String): Nothing = throw PatchException("$PATCH: $detail")

private fun Method.types(): List<String> = parameterTypes.map(Any::toString)

private fun Method.isStatic(): Boolean = AccessFlags.STATIC.isSet(accessFlags)

private fun Instruction.called(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun FieldReference.text(): String = "$definingClass->$name:$type"

private fun MethodReference.text(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun originAt(code: List<Instruction>, before: Int, register: Int): Int {
    var wanted = register
    for (at in before - 1 downTo 0) {
        val step = code[at]
        if (!step.opcode.setsRegister()) continue
        val written = (step as? OneRegisterInstruction)?.registerA ?: continue
        if (written != wanted && !(step.opcode.setsWideRegister() && written + 1 == wanted)) continue
        when (step.opcode) {
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
                wanted = (step as TwoRegisterInstruction).registerB
            Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE -> return at - 1
            else -> return at
        }
    }
    return -1
}

private fun firstArgument(step: Instruction): Int =
    (step as? FiveRegisterInstruction)?.registerC ?: refuse("$step has no argument register")

private fun openerOf(viewer: ClassDef): Method = viewer.methods.singleOrNull { method ->
    !method.isStatic() && method.returnType == "V" && THREAD_KEY in method.types() && LIST in method.types() &&
        method.code().any { it.opcode == Opcode.IPUT_OBJECT && it.field()?.definingClass == MEDIA_VIEWER && it.field()?.type == THREAD_KEY }
} ?: refuse("$MEDIA_VIEWER has no one method taking a $THREAD_KEY and a $LIST and storing the key")

private fun Method.onlyParameter(type: String): Int =
    types().indices.singleOrNull { types()[it] == type } ?: refuse("$name takes no one $type: ${types()}")

private fun albumModeIn(open: Method, mode: Int): FieldReference {
    val code = open.code()
    val write = code.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.field()?.definingClass == MEDIA_VIEWER && it.field()?.type == INTEGER }
    if (write < 1) refuse("${open.name} writes no Integer field of the viewer")
    val value = code[write - 1]
    if (value.opcode != Opcode.SGET_OBJECT || value.field()?.type != INTEGER ||
        (value as OneRegisterInstruction).registerA != (code[write] as TwoRegisterInstruction).registerA
    ) {
        refuse("${open.name} writes its mode field from something other than a constant")
    }
    val register = open.parameterRegisterNumber(mode)
    val readsMode = code.take(write).any { step ->
        step.opcode == Opcode.MOVE_OBJECT_FROM16 && (step as TwoRegisterInstruction).registerB == register
    }
    if (!readsMode) refuse("${open.name} doesn't read its first Integer ahead of its mode field")
    return value.field()!!
}

private class PageCall(
    val builder: String,
    val message: String,
    val item: String,
    val read: Method,
    val call: MethodReference,
    val kind: FieldReference,
    val wrap: MethodReference,
    val type: MethodReference,
    val time: MethodReference,
    val sender: FieldReference,
    val firstText: MethodReference,
    val secondText: MethodReference,
    val expiring: MethodReference,
    val compact: Boolean,
)

private fun BytecodePatchContext.pageCall(viewer: ClassDef): PageCall {
    val candidates = viewer.fields.map { it.type }.filter { it.startsWith("L") }.distinct()
        .mapNotNull { classDefByOrNull(it) }
        .flatMap { held ->
            held.methods.filter { method ->
                !method.isStatic() && AccessFlags.PUBLIC.isSet(method.accessFlags) && method.types().size == 2 &&
                    method.types()[1] == LONG && method.code().any { step -> isPageCall(step, held.type) }
            }.map { held to it }
        }
    val (holder, read) = candidates.singleOrNull()
        ?: refuse("$MEDIA_VIEWER holds no one type with a method building a page: ${candidates.map { it.second.text() }}")
    val code = read.code()
    val at = code.indexOfFirst { isPageCall(it, holder.type) }
    val call = code[at].called()!!
    val start = (code[at] as RegisterRangeInstruction).startRegister
    val message = read.types()[0]
    val types = call.parameterTypes.map(Any::toString)
    val compact = types.size == COMPACT_PAGE_ARGUMENTS
    fun what(position: Int) = code.getOrNull(originAt(code, at, start + position))
    fun fieldAt(position: Int, wanted: String): FieldReference =
        what(position)?.field()?.takeIf { it.type == wanted } ?: refuse("${read.name}: argument $position isn't a field of type $wanted")
    fun callOn(position: Int, wanted: String): MethodReference =
        what(position)?.called()?.takeIf { it.definingClass == message && it.parameterTypes.isEmpty() && it.returnType == wanted }
            ?: refuse("${read.name}: argument $position isn't the message's own ()$wanted")
    fun literal(position: Int): Int =
        (what(position) as? NarrowLiteralInstruction)?.narrowLiteral ?: refuse("${read.name}: argument $position isn't a constant")

    if (!compact) {
        for (position in listOf(1, 2, 3, 12, 13)) {
            if (literal(position) != 0) refuse("${read.name}: argument $position isn't null")
        }
    }
    val flags = types.subList(if (compact) FIRST_COMPACT_FLAG else FIRST_FIXED_FLAG, types.size)
    if (flags.any { it != "Z" }) refuse("${read.name}: the builder's last arguments aren't its flags: $flags")
    val typePos = if (compact) 3 else 6
    val timePos = if (compact) 4 else 7
    val kindPos = if (compact) 2 else 5
    val senderPos = if (compact) 6 else 9
    val firstTextPos = if (compact) 7 else 10
    val secondTextPos = if (compact) 8 else 11
    val expiringPos = if (compact) 9 else 14

    val typeAt = originAt(code, at, start + typePos)
    val typeCall = code.getOrNull(typeAt)?.called()?.takeIf { it.parameterTypes.size == 1 && it.returnType == types[typePos] }
        ?: refuse("${read.name}: argument $typePos isn't made from one value")
    val wrap = code.getOrNull(originAt(code, typeAt, firstArgument(code[typeAt])))?.called()
        ?.takeIf { it.parameterTypes.map(Any::toString) == listOf(MEDIA) }
        ?: refuse("${read.name}: argument $typePos isn't read from the media")
    val boxAt = originAt(code, at, start + timePos)
    code.getOrNull(boxAt)?.called()?.takeIf { it.definingClass == LONG && it.name == "valueOf" }
        ?: refuse("${read.name}: argument $timePos isn't a boxed time")
    val time = code.getOrNull(originAt(code, boxAt, firstArgument(code[boxAt])))?.called()
        ?.takeIf { it.definingClass == message && it.parameterTypes.isEmpty() && it.returnType == "J" }
        ?: refuse("${read.name}: argument $timePos isn't the message's own time")
    return PageCall(
        builder = holder.type,
        message = message,
        item = read.returnType,
        read = read,
        call = call,
        kind = fieldAt(kindPos, types[kindPos]),
        wrap = wrap,
        type = typeCall,
        time = time,
        sender = fieldAt(senderPos, STRING),
        firstText = callOn(firstTextPos, STRING),
        secondText = callOn(secondTextPos, STRING),
        expiring = callOn(expiringPos, "Z"),
        compact = compact,
    )
}

private fun isPageCall(step: Instruction, builder: String): Boolean {
    if (step.opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val count = (step as RegisterRangeInstruction).registerCount
    val call = step.called() ?: return false
    if (call.definingClass != builder || call.parameterTypes.size != count) return false
    return (count == PAGE_ARGUMENTS && call.parameterTypes[4].toString() == MEDIA) ||
        (count == COMPACT_PAGE_ARGUMENTS && call.parameterTypes[1].toString() == MEDIA)
}

private class SharedPost(
    val attachment: MethodReference,
    val convert: MethodReference,
    val convertTakesMessage: Boolean,
    val previewId: FieldReference,
    val preview: FieldReference,
)

private fun BytecodePatchContext.sharedPost(message: String): SharedPost {
    val getters = classesLoadingString(ATTACHMENT_CAST).flatMap { it.methods }.filter { method ->
        method.isStatic() && method.types() == listOf(message) && method.returnType.startsWith("L") && method.returnType != STRING &&
            loadsString(method, ATTACHMENT_CAST)
    }
    val getter = getters.singleOrNull() ?: refuse("no one method reads a message's attachment: ${getters.map { it.text() }}")
    val attachment = getter.returnType
    val attachmentConverters = classesCallingInto(MEDIA_CACHE).flatMap { it.methods }.filter { method ->
        method.isStatic() && method.returnType == MEDIA && method.types() == listOf(USER_SESSION, attachment)
    }
    val (converter, convertTakesMessage) = if (attachmentConverters.isNotEmpty()) {
        val chosen = attachmentConverters.singleOrNull()
            ?: refuse("no one method makes media of an attachment: ${attachmentConverters.map { it.text() }}")
        chosen to false
    } else {
        // IG 458+ passes the message directly into a helper calling getter and obfuscated MediaCache.
        val messageConverters = classesCallingInto(getter.definingClass).flatMap { it.methods }.filter { method ->
            if (!method.isStatic() || method.returnType != MEDIA || method.types() != listOf(USER_SESSION, message)) {
                return@filter false
            }
            val insns = method.code()
            insns.any { it.called() == getter } &&
                insns.any { it.opcode == Opcode.IGET_WIDE && it.field()?.definingClass == attachment } &&
                insns.any { it.opcode == Opcode.IGET_OBJECT && it.field()?.definingClass == attachment && it.field()?.type == PREVIEW_IMAGE } &&
                insns.none { it.called()?.definingClass == "Landroid/net/Uri;" }
        }
        val chosen = messageConverters.singleOrNull()
            ?: refuse("no one method makes media of an attachment or message: ${messageConverters.map { it.text() }}")
        chosen to true
    }
    val code = converter.code()
    val previewId = code.firstOrNull { it.opcode == Opcode.IGET_WIDE && it.field()?.definingClass == attachment }?.field()
        ?: refuse("${converter.text()} reads no id from the attachment")
    val preview = code.firstOrNull { it.opcode == Opcode.IGET_OBJECT && it.field()?.definingClass == attachment && it.field()?.type == PREVIEW_IMAGE }?.field()
        ?: refuse("${converter.text()} reads no image from the attachment")
    return SharedPost(getter, converter, convertTakesMessage, previewId, preview)
}

private class Store(val type: String, val read: Method, val get: MethodReference)

private fun BytecodePatchContext.store(open: Method): Store {
    val readers = classesLoadingString(THREAD_ENTRY).filter { type -> type.methods.any { loadsString(it, THREAD_ENTRY) } }
        .flatMap { type ->
            val shaped = type.methods.filter { method ->
                !method.isStatic() && AccessFlags.PUBLIC.isSet(method.accessFlags) && method.returnType == LIST &&
                    method.types() == listOf(THREAD_KEY, "Z")
            }
            shaped.filter { method ->
                method.code().none { line ->
                    val called = (line as? ReferenceInstruction)?.reference as? MethodReference
                    called != null && shaped.any { it.text() == called.text() }
                }
            }
        }
    val read = readers.singleOrNull() ?: refuse("no one store method reads a chat's messages: ${readers.map { it.text() }}")
    val code = open.code()
    val gets = code.indices.filter { at ->
        code[at].opcode == Opcode.CHECK_CAST && ((code[at] as ReferenceInstruction).reference as? TypeReference)?.type == read.definingClass && at >= 2 &&
            code[at - 1].opcode == Opcode.MOVE_RESULT_OBJECT && code[at - 2].opcode == Opcode.INVOKE_STATIC &&
            code[at - 2].called()?.parameterTypes?.map(Any::toString) == listOf(USER_SESSION)
    }.map { code[it - 2].called()!! }.distinctBy { it.text() }
    val get = gets.singleOrNull() ?: refuse("${open.name} gets no one store from the session: ${gets.map { it.text() }}")
    return Store(read.definingClass, read, get)
}

private fun BytecodePatchContext.requireClassReachable(type: String) {
    val owner = classDefByOrNull(type) ?: refuse("no class $type")
    if (!AccessFlags.PUBLIC.isSet(owner.accessFlags)) refuse("$type isn't public")
}

private fun BytecodePatchContext.requireReachable(field: FieldReference) {
    requireClassReachable(field.definingClass)
    val found = classDefBy(field.definingClass).fields.singleOrNull { it.name == field.name && it.type == field.type }
        ?: refuse("${field.text()} isn't on its class")
    if (!AccessFlags.PUBLIC.isSet(found.accessFlags)) refuse("${field.text()} isn't public")
}

private fun BytecodePatchContext.requireReachable(method: MethodReference) {
    requireClassReachable(method.definingClass)
    val found = classDefBy(method.definingClass).methods.singleOrNull {
        it.name == method.name && it.returnType == method.returnType && it.types() == method.parameterTypes.map(Any::toString)
    } ?: refuse("${method.text()} isn't on its class")
    if (!AccessFlags.PUBLIC.isSet(found.accessFlags)) refuse("${method.text()} isn't public")
}

private val INSTANCE_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)

private fun receiver(step: Instruction): Int = when (step) {
    is FiveRegisterInstruction -> step.registerC
    is RegisterRangeInstruction -> step.startRegister
    else -> refuse("$step has no argument register")
}

private fun BytecodePatchContext.invokeOn(method: MethodReference): String =
    if (AccessFlags.INTERFACE.isSet(classDefBy(method.definingClass).accessFlags)) "invoke-interface" else "invoke-virtual"

private class SharedTap(
    val tap: Method,
    val identifier: Int,
    val show: Method,
    val rectMaker: Method,
    val session: FieldReference,
    val keyField: FieldReference,
    val keyGet: MethodReference,
    val store: MethodReference,
    val find: MethodReference,
    val messageId: FieldReference,
)

private fun BytecodePatchContext.sharedTap(open: Method, page: PageCall): SharedTap {
    val opener = open.types()
    val shows = methodsCalling(MEDIA_VIEWER, open.name).filter { method ->
        val types = method.types()
        !method.isStatic() && method.returnType == "V" && types.size == 7 && types[0] == VIEW && types[2] == INTEGER &&
            types[3] == LIST && types.subList(4, 7) == listOf("I", "Z", "Z") &&
            method.code().any { step -> step.called()?.let { it.definingClass == MEDIA_VIEWER && it.name == open.name && it.parameterTypes.map(Any::toString) == opener } == true }
    }.distinctBy { it.text() }
    val show = shows.singleOrNull() ?: refuse("no one tap delegate opens the viewer on a tapped photo: ${shows.map { it.text() }}")
    val owner = show.definingClass
    val code = show.code()
    val holder = show.types()[1]
    val rectMaker = classDefByOrNull(holder)?.methods?.singleOrNull { it.name == "<init>" && it.types() == listOf(RECT, "F") }
        ?: refuse("$holder has no one maker taking where a view sits and a float")
    if (code.none { it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as? TypeReference)?.type == page.item }) {
        refuse("${show.text()} reads no pages")
    }
    val session = code.firstOrNull { it.opcode == Opcode.IGET_OBJECT && it.field()?.definingClass == owner && it.field()?.type == USER_SESSION }?.field()
        ?: refuse("${show.text()} reads no session of its own")

    val keys = code.indices.filter { at ->
        at >= 3 && code[at].opcode == Opcode.CHECK_CAST && ((code[at] as ReferenceInstruction).reference as? TypeReference)?.type == THREAD_KEY &&
            code[at - 1].opcode == Opcode.MOVE_RESULT_OBJECT && code[at - 2].opcode in INSTANCE_CALLS &&
            code[at - 2].called()?.let { it.parameterTypes.isEmpty() && it.returnType == OBJECT } == true &&
            code[at - 3].opcode == Opcode.IGET_OBJECT &&
            code[at - 3].field()?.let { it.definingClass == owner && it.type == code[at - 2].called()!!.definingClass } == true &&
            receiver(code[at - 2]) == (code[at - 3] as TwoRegisterInstruction).registerA
    }.distinctBy { code[it - 3].field()!!.text() }
    val keyAt = keys.singleOrNull() ?: refuse("${show.text()} reads no one chat key off the delegate: ${keys.size}")

    val lookups = code.indices.mapNotNull { at ->
        val find = code[at].called()?.takeIf { code[at].opcode in INSTANCE_CALLS && it.parameterTypes.map(Any::toString) == listOf(THREAD_KEY, STRING) }
            ?: return@mapNotNull null
        val made = code.getOrNull(originAt(code, at, receiver(code[at])))
            ?.takeIf { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }?.called()
            ?.takeIf { it.parameterTypes.map(Any::toString) == listOf(USER_SESSION) && it.returnType == find.definingClass }
            ?: return@mapNotNull null
        made to find
    }.distinctBy { it.second.text() }
    val (store, find) = lookups.singleOrNull() ?: refuse("${show.text()} looks no one message up: ${lookups.map { it.second.text() }}")
    var answer: String? = find.returnType
    while (answer != null && answer != page.message) answer = classDefByOrNull(answer)?.superclass
    if (answer != page.message) refuse("${find.text()} answers no ${page.message}")

    val ids = methodsCalling(find.definingClass, find.name).flatMap { caller ->
        val lines = caller.code()
        lines.indices.mapNotNull { at ->
            val step = lines[at]
            if (step.called()?.text() != find.text()) return@mapNotNull null
            val id = when (step) {
                is FiveRegisterInstruction -> step.registerE
                is RegisterRangeInstruction -> step.startRegister + 2
                else -> return@mapNotNull null
            }
            lines.getOrNull(originAt(lines, at, id))?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.field()
                ?.takeIf { it.definingClass == MESSAGE_ID && it.type == STRING }
        }
    }.distinctBy { it.text() }
    val messageId = ids.singleOrNull() ?: refuse("no one id of a $MESSAGE_ID is looked up: ${ids.map { it.text() }}")

    val targets = classesLoadingString(SHARED_OPEN).flatMap { it.methods }
        .filter { it.types().take(2) == listOf(RECT, VIEW) && loadsString(it, SHARED_OPEN) }.map { it.text() }.toSet()
    val taps = classDefBy(owner).methods.filter { method ->
        val types = method.types()
        !method.isStatic() && method.returnType == "V" && types.take(2) == listOf(RECT, VIEW) && types.count { it == MESSAGE_ID } == 1 &&
            method.code().any { step ->
                step.called()?.let { it.definingClass != owner && it.name == method.name && it.parameterTypes.map(Any::toString) == types && it.text() in targets } == true
            }
    }
    val tap = taps.singleOrNull() ?: refuse("$owner hands no one tap on a shared post on: ${taps.map { it.text() }}, to ${targets.size} openers")
    if (tap.localRegisterCount() < 4) refuse("${tap.text()} has fewer than four locals for the hook")
    if (0 in tap.jumpTargets()) refuse("${tap.text()} branches to its own first instruction")

    return SharedTap(
        tap = tap,
        identifier = tap.types().indexOf(MESSAGE_ID),
        show = show,
        rectMaker = rectMaker,
        session = session,
        keyField = code[keyAt - 3].field()!!,
        keyGet = code[keyAt - 2].called()!!,
        store = store,
        find = find,
        messageId = messageId,
    )
}

internal fun BytecodePatchContext.findMediaWalk(): MediaWalkSite {
    val viewer = classDefByOrNull(MEDIA_VIEWER) ?: refuse("no $MEDIA_VIEWER")
    val pager = classDefByOrNull(REBOUND_VIEW_PAGER) ?: refuse("no $REBOUND_VIEW_PAGER")

    val open = openerOf(viewer)
    val modeAt = open.types().indexOf(INTEGER)
    if (modeAt < 0) refuse("${open.name} takes no Integer")
    val keyAt = open.onlyParameter(THREAD_KEY)
    val listAt = open.onlyParameter(LIST)
    val indexAt = open.onlyParameter("I")
    if (open.localRegisterCount() < 4) refuse("${open.name} has too few locals")
    if (0 in open.jumpTargets()) refuse("${open.name} branches to its own first instruction")
    val albumMode = albumModeIn(open, modeAt)

    val code = open.code()
    val pagerWrites = code.indices.filter { code[it].opcode == Opcode.IPUT_BOOLEAN && code[it].field()?.definingClass == REBOUND_VIEW_PAGER }
    val pagerWrite = pagerWrites.singleOrNull() ?: refuse("${open.name} sets no one flag on the pager: $pagerWrites")
    if (pagerWrite + 1 in open.jumpTargets()) refuse("${open.name} branches to right after it readies the pager")
    val pagerRegister = (code[pagerWrite] as TwoRegisterInstruction).registerB

    val page = pageCall(viewer)
    val shared = sharedPost(page.message)
    val store = store(open)

    val messageClass = classDefBy(page.message)
    val legacy = messageClass.methods.firstOrNull { method ->
        !method.isStatic() && method.returnType == MEDIA && method.parameterTypes.isEmpty() &&
            AccessFlags.PUBLIC.isSet(method.accessFlags) && method.code().any { it.opcode == Opcode.INSTANCE_OF }
    } ?: refuse("${page.message} has no reader of the media a message holds")

    val direction = pager.methods.singleOrNull { method ->
        method.name == "setScrollDirection" && method.returnType == "V" && method.parameterTypes.size == 1 && AccessFlags.PUBLIC.isSet(method.accessFlags)
    } ?: refuse("$REBOUND_VIEW_PAGER has no setScrollDirection")
    val directionType = direction.types().single()
    val directionOf = classDefByOrNull(directionType)?.methods?.singleOrNull { method ->
        method.isStatic() && method.name == "valueOf" && method.types() == listOf(STRING) && method.returnType == directionType
    } ?: refuse("$directionType has no valueOf(String)")
    requireClassReachable(directionType)
    if (!AccessFlags.PUBLIC.isSet(directionOf.accessFlags)) refuse("${directionOf.text()} isn't public")
    val reverse = pager.methods.singleOrNull { method ->
        method.name == "setReverseLayout" && method.returnType == "V" && method.types() == listOf("Z") && AccessFlags.PUBLIC.isSet(method.accessFlags)
    } ?: refuse("$REBOUND_VIEW_PAGER has no setReverseLayout")

    val drags = classesLoadingString(DRAG_NAN).flatMap { it.methods }.filter { loadsString(it, DRAG_NAN) }
    val drag = drags.singleOrNull() ?: refuse("no one method loads \"$DRAG_NAN\": ${drags.map { it.text() }}")
    val dragTypes = listOf(drag.types().firstOrNull() ?: refuse("${drag.text()} takes nothing"), "F", "F", "F")
    val hold = classDefBy(drag.definingClass).methods.singleOrNull { method ->
        !method.isStatic() && method.returnType == "Z" && method.types() == dragTypes
    } ?: refuse("${drag.definingClass} has no one method deciding on a drag")
    if (hold.localRegisterCount() < 1) refuse("${hold.text()} has no local")
    if (0 in hold.jumpTargets()) refuse("${hold.text()} branches to its own first instruction")

    val session = viewer.fields.singleOrNull { it.type == USER_SESSION && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: refuse("$MEDIA_VIEWER holds no one $USER_SESSION")
    val activity = viewer.fields.singleOrNull { it.type == ACTIVITY && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: refuse("$MEDIA_VIEWER holds no one $ACTIVITY")
    val builderOf = classDefBy(page.builder).methods.singleOrNull { method ->
        method.isStatic() && method.returnType == page.builder && method.types() == listOf(CONTEXT, USER_SESSION)
    } ?: refuse("${page.builder} has no one maker taking a context and a session")
    val itemMedia = classDefBy(page.item).fields.singleOrNull { it.type == MEDIA && !AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: refuse("${page.item} holds no one media")
    val attachmentType = shared.attachment.returnType
    // IG 458+ dispatches model fields through Media's modelValue(I) accessor, where ChatMediaWalk.mediaType falls back to Entity.
    val mediaType = try {
        pandoGetter(PATCH, MEDIA, "media_type", INTEGER)
    } catch (_: PatchException) {
        null
    }
    val tap = sharedTap(open, page)

    for (type in listOf(
        MEDIA_VIEWER, REBOUND_VIEW_PAGER, MEDIA, USER_SESSION, page.builder, page.message, page.item, attachmentType, store.type, directionType,
        tap.show.definingClass, tap.rectMaker.definingClass, tap.keyGet.definingClass, tap.store.definingClass, tap.find.definingClass, MESSAGE_ID,
    )) requireClassReachable(type)
    for (field in listOf(
        session, activity, page.kind, page.sender, shared.previewId, shared.preview, itemMedia, albumMode, tap.session, tap.keyField, tap.messageId,
    )) requireReachable(field)
    for (method in listOfNotNull(
        builderOf, page.read, page.call, page.wrap, page.type, page.time, page.firstText, page.secondText, page.expiring,
        shared.attachment, shared.convert, store.read, store.get, legacy, direction, reverse, mediaType,
        tap.show, tap.rectMaker, tap.keyGet, tap.store, tap.find,
    )) requireReachable(method)

    val declared = classDefBy(MEDIA_WALK).methods.map { it.name }.toSet()
    val stubs = stubs(page, shared, store, legacy, direction, directionOf, reverse, session, activity, builderOf, itemMedia, mediaIdRead("v0")) +
        tapStubs(tap, builderOf, albumMode, mediaType)
    for (stub in stubs) if (stub.name !in declared) refuse("$MEDIA_WALK has no ${stub.name}")

    return MediaWalkSite(
        open = open,
        key = open.parameterRegister(keyAt),
        mode = open.parameterRegister(modeAt),
        list = open.parameterRegister(listAt),
        index = open.parameterRegister(indexAt),
        albumMode = albumMode.text(),
        pagerWrite = pagerWrite,
        pagerRegister = pagerRegister,
        hold = hold,
        tap = tap.tap,
        tapRect = tap.tap.parameterRegister(0),
        tapView = tap.tap.parameterRegister(1),
        tapIdentifier = tap.tap.parameterRegister(tap.identifier),
        stubs = stubs,
    )
}

private fun BytecodePatchContext.tapStubs(
    tap: SharedTap,
    builderOf: Method,
    albumMode: FieldReference,
    mediaType: Method?,
): List<WalkStub> {
    val owner = tap.show.definingClass
    val mediaTypeStub = mediaType?.let {
        listOf(
            WalkStub("mediaType", 2, """
                check-cast p0, $MEDIA
                invoke-virtual { p0 }, ${it.text()}
                move-result-object v0
                if-nez v0, :typed
                const/4 v0, 0x0
                return v0
                :typed
                invoke-virtual { v0 }, $INTEGER->intValue()I
                move-result v0
                return v0
            """),
        )
    }.orEmpty()
    return mediaTypeStub + listOf(
        WalkStub("tapSession", 2, """
            check-cast p0, $owner
            iget-object v0, p0, ${tap.session.text()}
            return-object v0
        """),
        WalkStub("tapKey", 2, """
            check-cast p0, $owner
            iget-object v0, p0, ${tap.keyField.text()}
            ${invokeOn(tap.keyGet)} { v0 }, ${tap.keyGet.text()}
            move-result-object v0
            check-cast v0, $THREAD_KEY
            return-object v0
        """),
        WalkStub("maker", 3, """
            check-cast p0, $CONTEXT
            check-cast p1, $USER_SESSION
            invoke-static { p0, p1 }, ${builderOf.text()}
            move-result-object v0
            return-object v0
        """),
        WalkStub("lookup", 4, """
            check-cast p0, $USER_SESSION
            invoke-static { p0 }, ${tap.store.text()}
            move-result-object v0
            check-cast p1, $THREAD_KEY
            ${invokeOn(tap.find)} { v0, p1, p2 }, ${tap.find.text()}
            move-result-object v0
            return-object v0
        """),
        WalkStub("messageId", 2, """
            check-cast p0, $MESSAGE_ID
            iget-object v0, p0, ${tap.messageId.text()}
            return-object v0
        """),
        WalkStub("showPage", 12, """
            check-cast p0, $owner
            move-object v0, p0
            move-object v1, p2
            new-instance v2, ${tap.rectMaker.definingClass}
            check-cast p1, $RECT
            const/4 v3, 0x0
            invoke-direct { v2, p1, v3 }, ${tap.rectMaker.text()}
            sget-object v3, ${albumMode.text()}
            invoke-static { p3 }, Ljava/util/Collections;->singletonList($OBJECT)$LIST
            move-result-object v4
            const/4 v5, 0x0
            const/4 v6, 0x0
            const/4 v7, 0x0
            invoke-virtual/range { v0 .. v7 }, ${tap.show.text()}
            return-void
        """),
    )
}

private fun stubs(
    page: PageCall,
    shared: SharedPost,
    store: Store,
    legacy: Method,
    direction: Method,
    directionOf: Method,
    reverse: Method,
    session: FieldReference,
    activity: FieldReference,
    builderOf: Method,
    itemMedia: FieldReference,
    mediaId: String,
): List<WalkStub> {
    val message = page.message
    val builder = page.builder
    val attachment = shared.attachment.returnType
    return listOf(
        WalkStub("session", 2, """
            check-cast p0, $MEDIA_VIEWER
            iget-object v0, p0, ${session.text()}
            return-object v0
        """),
        WalkStub("factory", 3, """
            check-cast p0, $MEDIA_VIEWER
            iget-object v0, p0, ${activity.text()}
            iget-object v1, p0, ${session.text()}
            invoke-static { v0, v1 }, ${builderOf.text()}
            move-result-object v0
            return-object v0
        """),
        WalkStub("messages", 4, """
            check-cast p0, $USER_SESSION
            invoke-static { p0 }, ${store.get.text()}
            move-result-object v0
            check-cast v0, ${store.type}
            check-cast p1, $THREAD_KEY
            const/4 v1, 0x0
            invoke-virtual { v0, p1, v1 }, ${store.read.text()}
            move-result-object v0
            return-object v0
        """),
        WalkStub("kind", 2, """
            check-cast p0, $message
            iget-object v0, p0, ${page.kind.text()}
            if-nez v0, :named
            const/4 v0, 0x0
            return-object v0
            :named
            invoke-virtual { v0 }, Ljava/lang/Enum;->name()$STRING
            move-result-object v0
            return-object v0
        """),
        WalkStub("time", 3, """
            check-cast p0, $message
            invoke-virtual { p0 }, ${page.time.text()}
            move-result-wide v0
            return-wide v0
        """),
        WalkStub("expiring", 2, """
            check-cast p0, $message
            invoke-virtual { p0 }, ${page.expiring.text()}
            move-result v0
            return v0
        """),
        WalkStub("plainItem", 3, """
            check-cast p0, $builder
            check-cast p1, $message
            const/4 v0, 0x0
            invoke-virtual { p0, p1, v0 }, ${page.read.text()}
            move-result-object v0
            return-object v0
        """),
        WalkStub("legacyMedia", 2, """
            check-cast p0, $message
            invoke-virtual { p0 }, ${legacy.text()}
            move-result-object v0
            return-object v0
        """),
        WalkStub("attachment", 2, """
            check-cast p0, $message
            invoke-static { p0 }, ${shared.attachment.text()}
            move-result-object v0
            return-object v0
        """),
        WalkStub("previewId", 3, """
            check-cast p0, $attachment
            iget-wide v0, p0, ${shared.previewId.text()}
            return-wide v0
        """),
        WalkStub("preview", 2, """
            check-cast p0, $attachment
            iget-object v0, p0, ${shared.preview.text()}
            return-object v0
        """),
        if (shared.convertTakesMessage) {
            WalkStub("previewMediaFromMessage", 3, """
                check-cast p0, $USER_SESSION
                check-cast p1, $message
                invoke-static { p0, p1 }, ${shared.convert.text()}
                move-result-object v0
                return-object v0
            """)
        } else {
            WalkStub("previewMedia", 3, """
                check-cast p0, $USER_SESSION
                check-cast p1, $attachment
                invoke-static { p0, p1 }, ${shared.convert.text()}
                move-result-object v0
                return-object v0
            """)
        },
        if (page.compact) {
            WalkStub("sharedItem", 16, """
                move-object/from16 v0, p1
                check-cast v0, $message
                move-object/from16 v2, p0
                check-cast v2, $builder
                move-object/from16 v3, p2
                check-cast v3, $MEDIA
                iget-object v4, v0, ${page.kind.text()}
                invoke-static { v3 }, ${page.wrap.text()}
                move-result-object v5
                invoke-static { v5 }, ${page.type.text()}
                move-result-object v5
                invoke-virtual { v0 }, ${page.time.text()}
                move-result-wide v6
                invoke-static { v6, v7 }, Ljava/lang/Long;->valueOf(J)$LONG
                move-result-object v6
                const/4 v7, 0x0
                iget-object v8, v0, ${page.sender.text()}
                invoke-virtual { v0 }, ${page.firstText.text()}
                move-result-object v9
                invoke-virtual { v0 }, ${page.secondText.text()}
                move-result-object v10
                const/4 v11, 0x0
                const/4 v12, 0x1
                invoke-static/range { v2 .. v12 }, ${page.call.text()}
                move-result-object v0
                return-object v0
            """)
        } else {
            WalkStub("sharedItem", 25, """
                move-object/from16 v0, p1
                check-cast v0, $message
                move-object/from16 v2, p0
                check-cast v2, $builder
                const/4 v3, 0x0
                move-object v4, v3
                move-object v5, v3
                move-object/from16 v6, p2
                check-cast v6, $MEDIA
                iget-object v7, v0, ${page.kind.text()}
                invoke-static { v6 }, ${page.wrap.text()}
                move-result-object v8
                invoke-static { v8 }, ${page.type.text()}
                move-result-object v8
                invoke-virtual { v0 }, ${page.time.text()}
                move-result-wide v10
                invoke-static { v10, v11 }, Ljava/lang/Long;->valueOf(J)$LONG
                move-result-object v9
                move-object v10, v3
                iget-object v11, v0, ${page.sender.text()}
                invoke-virtual { v0 }, ${page.firstText.text()}
                move-result-object v12
                invoke-virtual { v0 }, ${page.secondText.text()}
                move-result-object v13
                move-object v14, v3
                move-object v15, v3
                const/16 v16, 0x0
                const/16 v17, ${PAGE_FLAGS[0]}
                const/16 v18, ${PAGE_FLAGS[1]}
                const/16 v19, ${PAGE_FLAGS[2]}
                const/16 v20, ${PAGE_FLAGS[3]}
                const/16 v21, ${PAGE_FLAGS[4]}
                invoke-static/range { v2 .. v21 }, ${page.call.text()}
                move-result-object v0
                return-object v0
            """)
        },
        WalkStub("itemMedia", 2, """
            check-cast p0, ${page.item}
            iget-object v0, p0, ${itemMedia.text()}
            return-object v0
        """),
        WalkStub("itemId", 2, """
            check-cast p0, ${page.item}
            iget-object v0, p0, ${itemMedia.text()}
            if-nez v0, :has
            const/4 v0, 0x0
            return-object v0
            :has
            $mediaId
            move-result-object v0
            return-object v0
        """),
        WalkStub("scroll", 3, """
            check-cast p0, $REBOUND_VIEW_PAGER
            invoke-static { p1 }, ${directionOf.text()}
            move-result-object v0
            invoke-virtual { p0, v0 }, ${direction.text()}
            return-void
        """),
        WalkStub("forward", 2, """
            check-cast p0, $REBOUND_VIEW_PAGER
            const/4 v0, 0x0
            invoke-virtual { p0, v0 }, ${reverse.text()}
            return-void
        """),
    )
}

internal fun BytecodePatchContext.applyMediaWalk(site: MediaWalkSite) {
    val walk = mutableClassDefBy(MEDIA_WALK)
    for (stub in site.stubs) {
        val old = walk.methods.single { it.name == stub.name }
        walk.methods.remove(old)
        walk.methods.add(replaced(old, stub.registers, stub.body))
    }

    val hold = mutableClassDefBy(site.hold.definingClass).methods.single {
        it.name == site.hold.name && it.parameterTypes.map(Any::toString) == site.hold.types()
    }
    hold.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $WALK_HOLD
            move-result v0
            if-eqz v0, :instagram
            const/4 v0, 0x0
            return v0
        """,
        ExternalLabel("instagram", hold.getInstruction(0)),
    )

    val tap = mutableClassDefBy(site.tap.definingClass).methods.single {
        it.name == site.tap.name && it.parameterTypes.map(Any::toString) == site.tap.types()
    }
    tap.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            move-object/from16 v1, ${site.tapRect}
            move-object/from16 v2, ${site.tapView}
            move-object/from16 v3, ${site.tapIdentifier}
            invoke-static { v0, v1, v2, v3 }, $WALK_TAP
            move-result v0
            if-eqz v0, :instagram
            return-void
        """,
        ExternalLabel("instagram", tap.getInstruction(0)),
    )

    val open = mutableClassDefBy(site.open.definingClass).methods.single {
        it.name == site.open.name && it.parameterTypes.map(Any::toString) == site.open.types()
    }
    open.addInstructions(site.pagerWrite + 1, "invoke-static/range { v${site.pagerRegister} .. v${site.pagerRegister} }, $WALK_PAGER")
    open.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v0, p0
            move-object/from16 v1, ${site.key}
            move-object/from16 v2, ${site.list}
            move/from16 v3, ${site.index}
            invoke-static { v0, v1, v2, v3 }, $WALK_OPEN
            move-result-object v0
            if-eq v0, v2, :instagram
            move-object/from16 ${site.list}, v0
            invoke-static { }, $WALK_START
            move-result v0
            move/from16 ${site.index}, v0
            sget-object v0, ${site.albumMode}
            move-object/from16 ${site.mode}, v0
        """,
        ExternalLabel("instagram", open.getInstruction(0)),
    )
}

@Suppress("unused")
val chatMediaWalkPatch = bytecodePatch(
    name = "Swipe through a chat's photos and posts",
    description = "Open a photo, video, or shared post from a chat and swipe up or down through the chat's " +
        "other media in chat order. Starts off; enable in Meloneko Settings > Messages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch, decoderEntity)

    execute {
        applyMediaWalk(findMediaWalk())
        enableSettings("chatMediaWalk")
    }
}
