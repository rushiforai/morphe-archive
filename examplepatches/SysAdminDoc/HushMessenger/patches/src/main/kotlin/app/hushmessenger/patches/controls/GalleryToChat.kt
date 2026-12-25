package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction30t
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.PayloadInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/**
 * Puts what you pick in your gallery app into the chat's tray above the message box, the way Messenger's own gallery
 * does, instead of the editor or the Send to sheet. Nothing goes out until you tap Send (#101).
 */
internal const val GALLERY_TO_CHAT = "gallery_to_chat"

private const val MONTAGE_MODEL = "Lcom/facebook/messaging/montage/composer/model/"
internal const val EDITOR_BUILDER = "${MONTAGE_MODEL}MontageComposerFragmentParams\$Builder;"
internal const val EDITOR_PARAMS = "${MONTAGE_MODEL}MontageComposerFragmentParams;"
internal const val INSERT_PREVIEW = "Lcom/facebook/xapp/messaging/composer/attachmentpreview/events/InsertAttachmentPreviewEvent;"
internal const val INSERT_PREVIEW_INIT = "$INSERT_PREVIEW-><init>(${AUTO_REPLY_MEDIA}Ljava/util/List;)V"
internal const val GALLERY_TO_CHAT_CALL = "$SETTINGS->galleryToChat(Landroid/content/Intent;)[Landroid/content/Intent;"
internal const val GALLERY_CHAT_ITEM_CALL = "$SETTINGS->galleryChatItem(Landroid/content/Intent;Ljava/lang/Object;)Ljava/util/List;"
internal const val GALLERY_TRAY_CALL = "$SETTINGS->galleryTray(Z)Z"
internal const val GALLERY_SELECTION_EVENT = "Lcom/facebook/xapp/messaging/composer/gallery/event/SelectionChangedGalleryEvent;"
internal const val TRAY_MIRRORS_GALLERY_CALL = "$SETTINGS->trayMirrorsGallery()Z"
private const val ITEM_TYPE_CALL = "Landroid/content/Intent;->getType()Ljava/lang/String;"
private const val INVOKE_SUSPEND = "invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;"
private const val COROUTINE_STEP = "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
private val TRAY_NULLS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)
private val TRAY_COPIES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * How a pick reaches the chat's tray, read at discovery: the chat's handler for a photo from another app and the result
 * event's intent field it reads, the coroutine it starts that copies the item and opens the editor, the chat's event
 * dispatcher with the chat type it takes, and the composer's gate on building the tray at all, with the factory it's for.
 */
internal data class GalleryChatRoute(val items: String, val itemsIntent: String, val editor: String, val dispatcher: String,
    val chat: String, val tray: String, val trayFactory: String)

/** Set by [findGalleryToChat] and cleared once the controls are in. */
internal var galleryChatRoute: GalleryChatRoute? = null

private fun galleryChatChanged(detail: String): Nothing =
    throw PatchException("Messenger controls: the gallery result moved ($detail)")

private fun Instruction.endsRun() = this is OffsetInstruction || opcode in GALLERY_ENDS

/**
 * The photo handler's result event register, when the hook fits: four locals below the parameters for the result, the
 * items, the count and one item, and the event where a plain iget and iput reach it.
 */
private fun Method.galleryChatEvent(): Int? {
    val event = onlyParameter(ACTIVITY_RESULT_EVENT)?.let(::parameterRegister) ?: return null
    return event.takeIf { parameterRegister(0) >= 4 && it <= 15 }
}

/**
 * Where the coroutine opens the editor with the item it copied, and the registers the hook there uses. [jump] is the copy's
 * goto on to the builder when the copy doesn't sit right before it, or null. [chatField] is the coroutine's field the hook
 * reads the chat from again when the run reuses the chat's register (590), with [chat] then the coroutine's register.
 */
internal class GalleryChatSite(val at: Int, val intent: Int, val media: Int, val chat: Int, val chatType: String, val params: Int,
    val unit: String, val jump: Int? = null, val chatField: String? = null)

/**
 * The coroutine copies the picked item into a MediaResource and builds the editor's params with it right after:
 *
 *     invoke-static {vX}, <copy>(...)MediaResource
 *     move-result-object vMedia
 *     new-instance vParams, MontageComposerFragmentParams$Builder          <- at
 *     ...
 *     iput-object vMedia, vParams, <builder>->?:MediaResource
 *     ...
 *     invoke-static {...}, <open>(?, MontageComposerFragmentParams, NavigationTrigger, I)V
 *     sget-object vU, <Unit>
 *     return-object vU
 *
 * The copy may also be the MediaResource constructor inlined ([copiedMedia]). The run of code into it, with no branch out and none landing inside, reads the intent's type and casts the chat to
 * one of [chats], and neither register changes after. The hook at the builder uses all four registers, so each is a
 * local a plain invoke reaches, and no try covers it. A branch that lands on the builder itself skips the hook, which is
 * the coroutine's way round the copy when the result has no item.
 *
 * 588 copies inside a try, with the item's Uri checked first and a failed copy logged, and the copy's goto is what takes
 * it on to the builder. There the hook goes past the method's last instruction, clear of every try, and the goto goes to
 * it instead ([jump]), so only a copied item ever reaches the hook.
 */
internal fun Method.galleryChatSite(chats: Set<String>): GalleryChatSite? {
    val code = implementation?.instructions?.toList() ?: return null
    val at = code.indices.filter { code[it].opcode == Opcode.NEW_INSTANCE && code[it].galleryType() == EDITOR_BUILDER }.singleOrNull()
        ?: return null
    val jump = if (copiedMedia(code, at) != null) null else code.indices.singleOrNull {
        code[it].opcode in GALLERY_GOTOS && code.branchTarget(it) == at && copiedMedia(code, it) != null
    } ?: return null
    val copied = jump ?: at
    val media = copiedMedia(code, copied) ?: return null
    // The hook past the end is only reached by the goto, so nothing may fall into it from the method's own last instruction.
    if (jump != null && code.last().let { it !is PayloadInstruction && it.opcode !in GALLERY_ENDS && it.opcode !in GALLERY_GOTOS }) return null
    val params = (code[at] as OneRegisterInstruction).registerA
    fun opensEditor(i: Int) = code[i].opcode == Opcode.INVOKE_STATIC && code[i].galleryMethod()?.let { ref ->
        ref.returnType == "V" && ref.parameterTypes.map { it.toString() }.let { it.size == 4 && it[1] == EDITOR_PARAMS && it[2] == NAVIGATION_TRIGGER && it[3] == "I" }
    } == true
    // On from the builder, straight to the editor and the return after it. 590 forks on a flag between the two and reaches that
    // return through a goto; the hook at the builder skips both ways, so there the one editor call after the builder counts.
    val straight = (at + 1 until code.size).firstOrNull { opensEditor(it) || code[it].endsRun() }?.takeIf(::opensEditor)
    val open = straight ?: (at + 1 until code.size).filter(::opensEditor).singleOrNull() ?: return null
    val back = when {
        straight != null -> open + 1
        code.getOrNull(open + 1)?.opcode in GALLERY_GOTOS -> code.branchTarget(open + 1)
        else -> return null
    }
    if (back <= open || back + 1 >= code.size || code[back].opcode != Opcode.SGET_OBJECT || code[back + 1].opcode != Opcode.RETURN_OBJECT ||
        (code[back] as OneRegisterInstruction).registerA != (code[back + 1] as OneRegisterInstruction).registerA) return null
    val unit = code[back].galleryField()?.takeIf { it.type == it.definingClass } ?: return null
    if ((at + 1 until open).none { i ->
            val put = code[i] as? TwoRegisterInstruction
            code[i].opcode == Opcode.IPUT_OBJECT && put!!.registerA == media && put.registerB == params &&
                code[i].galleryField()?.let { it.definingClass == EDITOR_BUILDER && it.type == AUTO_REPLY_MEDIA } == true
        }) return null
    // Back from the copy to the last branch, return or switch. Nothing may land on the copy's goto either, since every way
    // onto it would run the hook.
    var start = copied - 2
    while (start > 0 && !code[start - 1].endsRun()) start--
    val landings = jumpTargets()
    if ((start + 1 until copied).any { it in landings } || jump != null && jump in landings) return null
    fun lastWrite(register: Int, from: Int) = (from + 1 until copied).none { code[it].galleryWrites(register) }
    val typed = (start until copied).filter { code[it].opcode == Opcode.INVOKE_VIRTUAL && code[it].galleryMethod()?.toString() == ITEM_TYPE_CALL }
        .singleOrNull() ?: return null
    val intent = (code[typed] as FiveRegisterInstruction).registerC
    val cast = (start until copied).filter { code[it].opcode == Opcode.CHECK_CAST && code[it].galleryType() in chats }.singleOrNull() ?: return null
    var chat = (code[cast] as OneRegisterInstruction).registerA
    if (!lastWrite(intent, typed)) return null
    var chatField: String? = null
    if (!lastWrite(chat, cast)) {
        // 590 casts the chat straight out of the coroutine's own field and reuses the register before the copy, so the hook
        // reads the field again through the coroutine's register, which nothing writes after.
        val read = code.getOrNull(cast - 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerA == chat }
            ?: return null
        val field = read.galleryField()?.takeIf { it.definingClass == definingClass } ?: return null
        val self = (read as TwoRegisterInstruction).registerB
        if (cast - 1 < start || !lastWrite(self, cast) || (cast until copied).any { code[it].opcode == Opcode.IPUT_OBJECT && code[it].galleryField()?.toString() == field.toString() }) return null
        chat = self
        chatField = field.toString()
    }
    val registers = listOf(intent, media, chat, params)
    if (registers.distinct().size != 4 || registers.any { it > 15 } || listOf(intent, media, params).any { it >= parameterRegister(0) }) return null
    val addresses = code.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    if (jump == null && implementation!!.tryBlocks.any { addresses[at] - it.startCodeAddress in 0 until it.codeUnitCount }) return null
    return GalleryChatSite(at, intent, media, chat, code[cast].galleryType()!!, params, unit.toString(), jump, chatField)
}

/**
 * The register holding the item's MediaResource copy right before [at], the builder or the goto on to it: a static copy with one parameter
 * and its move-result (586 arm64), or the copy's constructor inlined (586 armv7):
 *
 *     new-instance vX, MediaResource
 *     invoke-direct {vX, vY}, MediaResource-><init>(?)V
 *     move-object vMedia, vX
 */
private fun copiedMedia(code: List<Instruction>, at: Int): Int? {
    if (at < 2) return null
    val copy = code[at - 2]
    if (code[at - 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
        val copied = copy.galleryMethod() ?: return null
        if (copy.opcode != Opcode.INVOKE_STATIC && copy.opcode != Opcode.INVOKE_STATIC_RANGE) return null
        if (copied.parameterTypes.size != 1 || copied.returnType != AUTO_REPLY_MEDIA) return null
        return (code[at - 1] as OneRegisterInstruction).registerA
    }
    if (at < 3 || code[at - 1].opcode != Opcode.MOVE_OBJECT || code[at - 3].opcode != Opcode.NEW_INSTANCE ||
        code[at - 3].galleryType() != AUTO_REPLY_MEDIA || copy.opcode != Opcode.INVOKE_DIRECT) return null
    val made = copy as? FiveRegisterInstruction ?: return null
    val init = copy.galleryMethod() ?: return null
    if (made.registerCount != 2 || init.name != "<init>" || init.definingClass != AUTO_REPLY_MEDIA || init.parameterTypes.size != 1) return null
    val moved = code[at - 1] as TwoRegisterInstruction
    val built = (code[at - 3] as OneRegisterInstruction).registerA
    return moved.registerA.takeIf { made.registerC == built && moved.registerB == built }
}

/**
 * The chat's event dispatchers by the chat type they take: the public static call Messenger makes with a new tray insert
 * right after building it, as the camera's result does with `new InsertAttachmentPreviewEvent(null, items)`.
 */
private fun chatDispatchers(methods: List<Method>, byType: Map<String, ClassDef>): Map<String, Set<String>> {
    val found = mutableMapOf<String, MutableSet<String>>()
    val insertPreview = MemberMatch(INSERT_PREVIEW_INIT)
    for (method in methods) {
        val code = method.implementation?.instructions?.toList() ?: continue
        for (i in 0 until code.size - 1) {
            if (code[i].opcode != Opcode.INVOKE_DIRECT || !insertPreview.matches(code[i].galleryMethod())) continue
            val call = code[i + 1]
            val ref = call.galleryMethod() ?: continue
            if (call.opcode != Opcode.INVOKE_STATIC || ref.returnType != "V" || ref.parameterTypes.size != 2 ||
                ref.parameterTypes[1].toString() != COMPOSER_EVENT ||
                (call as FiveRegisterInstruction).registerD != (code[i] as FiveRegisterInstruction).registerC) continue
            found.getOrPut(ref.parameterTypes[0].toString()) { mutableSetOf() }.add(ref.toString())
        }
    }
    fun publicStatic(id: String): Boolean {
        val owner = byType[id.substringBefore("->")] ?: return false
        val m = owner.methods.singleOrNull { it.hookId() == id } ?: return false
        return AccessFlags.PUBLIC.isSet(owner.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) && AccessFlags.STATIC.isSet(m.accessFlags)
    }
    return found.filterValues { ids -> ids.all(::publicStatic) }
}

/** The methods that build a tray insert, the only ones [chatDispatchers] can find a dispatcher in. */
internal val trayInsertBuilders = MethodCheck {
    val insertPreview = MemberMatch(INSERT_PREVIEW_INIT)
    val test: MethodTest = { _, m ->
        m.implementation?.instructions?.any { it.opcode == Opcode.INVOKE_DIRECT && insertPreview.matches(it.galleryMethod()) } == true
    }
    test
}

/** The tray's composer plugins: the ones whose event set takes Messenger's tray insert. */
internal val trayPluginClasses = classCheck { _, m ->
    m.parameterTypes.isEmpty() && m.returnType == "Ljava/util/Set;" &&
        m.implementation?.instructions?.any { it.opcode == Opcode.CONST_CLASS && it.galleryType() == INSERT_PREVIEW } == true
}

private fun trayPlugins(classes: Iterable<ClassDef>): Set<String> = trayPluginClasses.classes(classes).map { it.type }.toSet()

/** Where the tray gate returns [factory]'s answer, when one return a branch can't skip to hands back a register an invoke reaches. */
internal fun Method.traySite(factory: String): Int? {
    if (parameterTypes.isNotEmpty() || returnType != "Z") return null
    val code = implementation?.instructions?.toList() ?: return null
    val at = code.indices.singleOrNull { code[it].opcode in GALLERY_ENDS } ?: trayDispatches()?.get(factory) ?: return null
    if (code[at].opcode != Opcode.RETURN || (code[at] as OneRegisterInstruction).registerA > 15 || at in jumpTargets()) return null
    return at
}

/**
 * Redex folds the factories' overrides of the tray gate into the base's gate, which answers for each of them in turn and
 * false for every other. 588 had only the chat's in there, 591 has another surface's after it:
 *
 *     instance-of vT, p0, <factory>
 *     if-eqz vT, :next
 *     ...                  (no branch)
 *     return vR
 *     :next
 *     ...                  (the next factory's, the same way)
 *     const/4 vR, 0x0
 *     return vR
 *
 * Each factory with the index of its branch's return, or null for any other shape.
 */
internal fun Method.trayDispatches(): Map<String, Int>? {
    if (AccessFlags.STATIC.isSet(accessFlags)) return null
    val code = implementation?.instructions?.toList() ?: return null
    val self = parameterRegister(0)
    val answers = mutableMapOf<String, Int>()
    var at = 0
    while (code.getOrNull(at)?.opcode == Opcode.INSTANCE_OF) {
        val test = code[at] as TwoRegisterInstruction
        if (test.registerB != self || test.registerA == self || code.getOrNull(at + 1)?.opcode != Opcode.IF_EQZ ||
            (code[at + 1] as OneRegisterInstruction).registerA != test.registerA) return null
        val next = code.branchTarget(at + 1)
        if (next < at + 3 || code[next - 1].opcode != Opcode.RETURN ||
            (at + 2 until next - 1).any { code[it] is OffsetInstruction || code[it].opcode in GALLERY_ENDS }) return null
        if (answers.put(code[at].galleryType() ?: return null, next - 1) != null) return null
        at = next
    }
    if (answers.isEmpty() || code.size != at + 2 || code[at].opcode != Opcode.CONST_4 || (code[at] as NarrowLiteralInstruction).narrowLiteral != 0 ||
        code[at + 1].opcode != Opcode.RETURN || (code[at + 1] as OneRegisterInstruction).registerA != (code[at] as OneRegisterInstruction).registerA) return null
    return answers
}

/**
 * The composer factory's gate on Messenger's tray above the message box, which the server turns on for some accounts
 * only. The factory builds the tray plugin past it, and a false answer takes a path that leaves the plugin null:
 *
 *     invoke-virtual {vF}, BaseXappComposerConfigurationFactory;->gate()Z
 *     move-result vR
 *     ...                  (591 saves another register here)
 *     if-eqz vR, :none
 *     ...
 *     :none
 *     const/16 vP, 0x0
 *     goto :built
 *     ...
 *     new-instance vP, <tray plugin>
 *     ...
 *     :built
 *
 * The hook is the factory's own override of the gate, so everything else that reads it sees the same answer. Only a
 * factory that overrides its gate counts: the chat composer's does, and another surface's composer builds the same
 * plugin behind a base gate it leaves alone. 588 and 591 fold that override into the base's gate behind an instance-of on
 * the factory ([trayDispatches]), so there the hook is the base's gate, on the factory's branch only. 588's null is a copy
 * of a register that holds zero down every path to it:
 *
 *     :none
 *     move-object/from16 vP, vZ
 *     goto :built
 */
private fun trayGate(classes: Iterable<ClassDef>, all: List<ClassDef>): Pair<Method, String>? {
    val trays = trayPlugins(classes)
    val base = all.singleOrNull { it.type == COMPOSER_FACTORY }
    val gates = mutableSetOf<Pair<String, String>>()
    fun Instruction.zero() = opcode in TRAY_NULLS && (this as NarrowLiteralInstruction).narrowLiteral == 0
    for (factory in all) {
        if (factory.superclass != COMPOSER_FACTORY) continue
        for (method in factory.methods) {
            val code = method.implementation?.instructions?.toList() ?: continue
            for (built in code.indices) {
                if (code[built].opcode != Opcode.NEW_INSTANCE || code[built].galleryType() !in trays) continue
                val plugin = (code[built] as OneRegisterInstruction).registerA
                for (none in 0 until code.size - 1) {
                    val zero = code[none]
                    if ((zero as? OneRegisterInstruction)?.registerA != plugin || code[none + 1].opcode !in GALLERY_GOTOS ||
                        code.branchTarget(none + 1) <= built) continue
                    val copied = (zero as? TwoRegisterInstruction)?.registerB?.takeIf { zero.opcode in TRAY_COPIES }
                    val defs = copied?.let { runCatching { ReadFlow(method).definitionsAt(none, it) }.getOrNull() }.orEmpty()
                    if (!zero.zero() && (defs.isEmpty() || defs.any { it < 0 || !code[it].zero() })) continue
                    for (guard in 2 until code.size) {
                        if (code[guard].opcode != Opcode.IF_EQZ || code.branchTarget(guard) != none) continue
                        val tested = (code[guard] as OneRegisterInstruction).registerA
                        val answer = runCatching { ReadFlow(method).definitionsAt(guard, tested) }.getOrNull()?.singleOrNull() ?: continue
                        val asked = code.getOrNull(answer - 1)?.galleryMethod()
                        if (answer < 1 || code[answer].opcode != Opcode.MOVE_RESULT ||
                            code[answer - 1].opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) || asked == null ||
                            asked.definingClass != COMPOSER_FACTORY || asked.parameterTypes.isNotEmpty() || asked.returnType != "Z") continue
                        fun Method.isGate() = name == asked.name && parameterTypes.isEmpty() && returnType == "Z"
                        if (factory.methods.any { it.isGate() }) gates += "${factory.type}->${asked.name}()Z" to factory.type
                        else if (base?.methods?.singleOrNull { it.isGate() }?.trayDispatches()?.containsKey(factory.type) == true)
                            gates += "$COMPOSER_FACTORY->${asked.name}()Z" to factory.type
                    }
                }
            }
        }
    }
    val (id, factory) = gates.singleOrNull() ?: return null
    val gate = all.flatMap { it.methods }.singleOrNull { it.hookId() == id } ?: return null
    return if (gate.traySite(factory) != null) gate to factory else null
}

/** Set with the other discoveries and cleared once the controls are in. Null when this build has no such helper. */
internal var trayMirror: Method? = null

/**
 * #280: what copies a pick in Messenger's own gallery into the tray, the one static helper a tray plugin hands a
 * selection change. The tray sends those copies with View once only on accounts the server set the tray up for, so a
 * tray HushMessenger added has to leave them alone, and the gallery then sends its own picks as it does without a tray.
 * Null when there isn't exactly one such helper, or its start is jumped to or has no local to answer in.
 */
internal fun findTrayMirror(classes: Iterable<ClassDef>): Method? {
    val all = classes.toList()
    val plugins = trayPlugins(all)
    val id = all.filter { it.type in plugins }.flatMap { it.methods }.flatMap { handler ->
        handler.implementation?.instructions?.mapNotNull { insn ->
            insn.takeIf { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }?.galleryMethod()
                ?.takeIf { ref -> ref.returnType == "V" && ref.parameterTypes.any { it.toString() == GALLERY_SELECTION_EVENT } }?.toString()
        } ?: emptyList()
    }.distinct().singleOrNull() ?: return null
    val mirror = all.singleOrNull { it.type == id.substringBefore("->") }?.methods?.singleOrNull { it.hookId() == id } ?: return null
    return mirror.takeIf { AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null && 0 !in it.jumpTargets() && it.parameterRegister(0) > 0 }
}

/** Messenger's gallery copies a pick into the tray only when the extension says the tray is the server's own. */
internal fun MutableMethod.injectTrayMirror() {
    addInstructionsWithLabels(0, """
        invoke-static {}, $TRAY_MIRRORS_GALLERY_CALL
        move-result v0
        if-nez v0, :mirror
        return-void
    """.trimIndent(), ExternalLabel("mirror", getInstruction(0)))
}

/**
 * The coroutine's resume and the static helpers of its own class it hands this and the result to. 587's armv7 build
 * merges coroutines into one class whose resume switches to each one's helper:
 *
 *     invoke-static {p0, p1}, <class>->A03(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
 *
 * 589's armv7 builds do the same, but the resume copies the result into a low register first and hands that on.
 */
private fun Method.coroutineSteps(byType: Map<String, ClassDef>): List<Method> {
    val self = parameterRegister(0)
    val result = parameterRegister(1)
    val code = implementation!!.instructions.toList()
    val flow = try { ReadFlow(this) } catch (_: PatchException) { null }
    val handed = code.indices.filter { at ->
        val call = code[at]
        call.opcode == Opcode.INVOKE_STATIC && (call as FiveRegisterInstruction).registerCount == 2 &&
            flow?.holdsParameter(code, at, call.registerC, self) == true && flow.holdsParameter(code, at, call.registerD, result)
    }.mapNotNull { code[it].galleryMethod()?.toString() }.toSet()
    return listOf(this) + byType.getValue(definingClass).methods.filter {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.hookId().endsWith(COROUTINE_STEP) && it.hookId() in handed
    }
}

private val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/**
 * Whether [register] holds parameter [param] at [at]: the parameter's own register, never written before, or the one
 * move-object copy of it that reaches there, made while the parameter was still untouched.
 */
private fun ReadFlow.holdsParameter(code: List<Instruction>, at: Int, register: Int, param: Int): Boolean {
    val definitions = definitionsAt(at, register)
    if (register == param) return definitions == setOf(-1)
    val copy = definitions.singleOrNull()?.takeIf { it >= 0 } ?: return false
    return code[copy].opcode in OBJECT_MOVES && (code[copy] as TwoRegisterInstruction).registerB == param &&
        definitionsAt(copy, param) == setOf(-1)
}

/**
 * The chat's handler for a photo from another app, the coroutine it starts and the composer's tray gate, or none. The
 * handler opens one item in Messenger's editor, so the hook at its start hands it the pick one item at a time, and the
 * hook in the coroutine puts each copied item in the chat's tray instead of opening the editor. The gate's hook makes sure
 * there is a tray. That needs the handler exactly as Open your gallery app finds it, with the result event's intent field
 * one it can write, one coroutine it starts, the editor site there, one public dispatcher for the chat type the coroutine
 * casts to, and one gate.
 */
internal fun findGalleryToChat(classes: Iterable<ClassDef>): List<Method> {
    galleryChatRoute = null
    val all = classes.toList()
    val methods = all.flatMap { it.methods }
    val byType = classes.classesByType()
    val (items, itemsIntent) = methods.mapNotNull { method -> method.galleryItemsIntent(byType)?.let { method to it } }.singleOrNull()
        ?: return emptyList()
    if (items.galleryChatEvent() == null) return emptyList()
    val field = byType[ACTIVITY_RESULT_EVENT]!!.fields
        .single { it.name == itemsIntent.name && it.type == itemsIntent.type && !AccessFlags.STATIC.isSet(it.accessFlags) }
    if (!AccessFlags.PUBLIC.isSet(field.accessFlags) || AccessFlags.FINAL.isSet(field.accessFlags)) return emptyList()
    val started = items.implementation!!.instructions.filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.galleryType() }
        .distinct().mapNotNull { byType[it] }
        .mapNotNull { cls -> cls.methods.singleOrNull { it.hookId().substringAfter("->") == INVOKE_SUSPEND } }
    val resume = started.singleOrNull() ?: return emptyList()
    val insert = byType[INSERT_PREVIEW] ?: return emptyList()
    if (!AccessFlags.PUBLIC.isSet(insert.accessFlags) ||
        insert.methods.none { it.hookId() == INSERT_PREVIEW_INIT && AccessFlags.PUBLIC.isSet(it.accessFlags) }) return emptyList()
    val dispatchers = chatDispatchers(trayInsertBuilders.methods(classes), byType).filterValues { it.size == 1 }
    val editor = resume.coroutineSteps(byType).singleOrNull { it.galleryChatSite(dispatchers.keys) != null } ?: return emptyList()
    val site = editor.galleryChatSite(dispatchers.keys)!!
    val (tray, trayFactory) = trayGate(classes, all) ?: return emptyList()
    galleryChatRoute = GalleryChatRoute(items.hookId(), itemsIntent.toString(), editor.hookId(),
        dispatchers.getValue(site.chatType).single(), site.chatType, tray.hookId(), trayFactory)
    return listOf(items, editor, tray)
}

internal fun MutableMethod.validateGalleryToChat(): Int {
    val route = galleryChatRoute ?: galleryChatChanged("no route")
    return when (hookId()) {
        route.items -> galleryChatEvent()?.let { 0 } ?: galleryChatChanged("the photo result handler's registers")
        route.editor -> (galleryChatSite(setOf(route.chat)) ?: galleryChatChanged("the editor")).at
        route.tray -> traySite(route.trayFactory) ?: galleryChatChanged("the tray gate")
        else -> throw PatchException("Messenger controls: unexpected gallery hook ${hookId()}")
    }
}

/**
 * With the switch on, a pick from the pick screen comes back as one result per item, and the handler runs once for each,
 * the event's intent swapped for that item and put back after. Each run copies its item as Messenger always does, and
 * the coroutine hands it to the chat's tray where it would open the editor. Off, Pause, safe mode, or a result that isn't
 * the pick screen's get Messenger's own handling, and so does any item the extension doesn't mark. The tray gate answers
 * yes while the switch is on, for an account the server left without the tray.
 */
internal fun MutableMethod.injectGalleryToChat() {
    val at = validateGalleryToChat()
    val route = galleryChatRoute!!
    if (hookId() == route.tray) {
        val answer = "v${getInstruction<OneRegisterInstruction>(at).registerA}"
        addInstructions(at, """
            invoke-static {$answer}, $GALLERY_TRAY_CALL
            move-result $answer
        """.trimIndent())
        return
    }
    if (hookId() == route.items) {
        val event = galleryChatEvent()!!
        val last = implementation!!.registerCount - parameterRegister(0) - 1
        addInstructionsWithLabels(at, """
            iget-object v0, v$event, ${route.itemsIntent}
            invoke-static {v0}, $GALLERY_TO_CHAT_CALL
            move-result-object v1
            if-eqz v1, :stock_chat
            const/4 v2, 0x0
            :each
            array-length v3, v1
            if-ge v2, v3, :sent
            aget-object v3, v1, v2
            iput-object v3, v$event, ${route.itemsIntent}
            invoke-static/range {p0 .. p$last}, ${route.items}
            add-int/lit8 v2, v2, 0x1
            goto :each
            :sent
            iput-object v0, v$event, ${route.itemsIntent}
            return-void
        """.trimIndent(), ExternalLabel("stock_chat", getInstruction(at)))
        return
    }
    val site = galleryChatSite(setOf(route.chat))!!
    val intent = "v${site.intent}"
    val media = "v${site.media}"
    val list = "v${site.params}"
    // With the chat's register reused, the chat comes back out of the coroutine's field into the free media register.
    val chat = if (site.chatField == null) "v${site.chat}" else media
    val reread = site.chatField?.let { listOf("iget-object $media, v${site.chat}, $it", "check-cast $media, ${site.chatType}") }.orEmpty()
    val hook = (listOf(
        "invoke-static {$intent, $media}, $GALLERY_CHAT_ITEM_CALL",
        "move-result-object $list",
        "if-eqz $list, :editor",
        "new-instance $intent, $INSERT_PREVIEW",
        "const/4 $media, 0x0",
        "invoke-direct {$intent, $media, $list}, $INSERT_PREVIEW_INIT",
    ) + reread + listOf(
        "invoke-static {$chat, $intent}, ${route.dispatcher}",
        "sget-object $intent, ${site.unit}",
        "return-object $intent",
    )).joinToString("\n")
    val jump = site.jump
    if (jump == null) {
        addInstructionsWithLabels(at, hook, ExternalLabel("editor", getInstruction(at)))
        return
    }
    // Past the last instruction, then the copy's goto goes there instead of to the builder. "No" goes on to the builder.
    val end = implementation!!.instructions.size
    addInstructionsWithLabels(end, hook, ExternalLabel("editor", getInstruction(at)))
    replaceInstruction(jump, BuilderInstruction30t(Opcode.GOTO_32, implementation!!.newLabelForIndex(end)))
}
