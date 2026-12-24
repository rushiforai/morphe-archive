package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal const val MARK_READ_BUTTON = "mark_read_button"
/** The chat top bar's button list builder, where the button is added. */
internal const val MARK_READ_BAR = "mark_read_bar"
/** The shared top bar listener the button's tap goes through. */
internal const val MARK_READ_CLICK = "mark_read_click"
internal const val HIDE_CALL_BUTTONS = "hide_call_buttons"
/** The same two top bar methods as [MARK_READ_BAR]. Hide call buttons works through the calls that seam makes. */
internal const val HIDE_CALL_BAR = "hide_call_bar"
internal const val MARK_READ = "Lapp/hushmessenger/extension/MarkReadButton;"
internal const val MARK_READ_ADD = "$MARK_READ->add(Ljava/util/List;Ljava/lang/Object;)V"
internal const val MARK_READ_ADD_TO = "$MARK_READ->addTo(Ljava/util/List;)Ljava/util/List;"
internal const val MARK_READ_ENTER = "$MARK_READ->enter(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val MARK_READ_BUILD = "$MARK_READ->build(Ljava/lang/Object;)Ljava/lang/Object;"
internal const val MARK_READ_BUTTON_BUILD = "$MARK_READ->button(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
/** MarkReadButton.DETAILS_TAG, the chat details button's test tag, which both top bars' details builder sets. */
internal const val MARK_READ_DETAILS_TAG = "settings_button"
/** The two everyday MarkReadButton.CALL_TAGS, which the older top bar names, so a build that renames them is refused. */
internal val MARK_READ_CALL_TAGS = listOf("audio_call_button", "video_call_button")
internal const val MARK_READ_CLICKED = "$MARK_READ->clicked(Ljava/lang/Object;Landroid/view/View;)Z"
internal const val MARK_READ_TAG = "$MARK_READ->tag(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
internal const val MARK_READ_LABEL = "$MARK_READ->label()Ljava/lang/String;"
/** MarkReadButton.MOST_BUTTONS: how many top bar buttons Messenger shows, which the extension places the button by. */
internal const val MARK_READ_MOST_BUTTONS = 3
/** MarkReadButton.VIEW_TAG, the button's test tag in the bar. */
internal const val MARK_READ_VIEW_TAG = "hush_mark_read_button"
internal const val QR_BUTTON = "Lcom/facebook/messaging/payments/plugins/core/qrscannerbutton/ThreadViewTitleBarQRScannerButtonImplementation;"
internal const val QR_BUTTON_NAME = "messaging.payments.core.qrscannerbutton.ThreadViewTitleBarQRScannerButtonImplementation"
internal const val QR_BUTTON_TAG = "thread_view_title_bar_qr_scanner_button"
internal const val CALL_REQUEST_BUTTON = "Lcom/facebook/messaging/rtc/plugins/threadviewbutton/callrequest/implementation/BICCallRequestButton;"
internal const val CALL_REQUEST_BUTTON_NAME = "messaging.rtc.threadviewbutton.callrequest.implementation.BICCallRequestButton"
internal const val CALL_REQUEST_BUTTON_TAG = "call_request_button"

/** A plugin button in the older bar whose block the Mark as read button copies: its class, plugin name and test tag. */
internal data class MarkTemplate(val type: String, val name: String, val tag: String)

/**
 * The QR scanner button until 590. 591 drops that plugin, and the call request button's block, built the same way from
 * the same classes, takes its place. The first one the bar has is used.
 */
internal val MARK_TEMPLATES = listOf(
    MarkTemplate(QR_BUTTON, QR_BUTTON_NAME, QR_BUTTON_TAG),
    MarkTemplate(CALL_REQUEST_BUTTON, CALL_REQUEST_BUTTON_NAME, CALL_REQUEST_BUTTON_TAG),
)
internal const val THREAD_SCHEME = "Lcom/facebook/messaging/threadview/scheme/interfaces/ThreadViewColorScheme;"
internal const val MIG_SCHEME = "Lcom/facebook/mig/scheme/interfaces/MigColorScheme;"
/** Messenger's own Mark as read icon, named in its icon enum's initializer. */
internal const val MARK_READ_ICON = "ENVELOPE_OPEN"
private const val COLLECTION_ADD = "Ljava/util/AbstractCollection;->add(Ljava/lang/Object;)Z"
private const val COLLECTION_ITERATOR = "Ljava/util/AbstractCollection;->iterator()Ljava/util/Iterator;"
private const val LIST_INIT = "Ljava/util/ArrayList;-><init>(I)V"
private const val SUB_LIST = "$IMMUTABLE_LIST->subList(II)$IMMUTABLE_LIST"
private const val LIST_BUILD = "Lcom/google/common/collect/ImmutableList\$Builder;->build()$IMMUTABLE_LIST"
private const val LIST_COPY = "$IMMUTABLE_LIST->copyOf(Ljava/util/Collection;)$IMMUTABLE_LIST"
/** What the newer bar's factory may declare it returns: the list it builds, or any type above it. */
private val FACTORY_RETURNS = setOf("Ljava/lang/Object;", "Ljava/lang/Iterable;", "Ljava/util/Collection;", "Ljava/util/List;", IMMUTABLE_LIST)
private const val CONTEXT = "Landroid/content/Context;"

private const val LIST_BUILDER = "Lcom/google/common/collect/ImmutableList\$Builder;"

/**
 * Where Messenger's newer chat top bar, its factory, hands back the button list its builder just built: [site] is the
 * first return the details button reaches, of [list], built by the [build] call (591: the instruction right after the
 * build). [session], [thread] and [mig] are the parameters, which the hook hands over on entry, and [scratch] three
 * low locals it moves them through there.
 */
internal data class MarkReadFactory(
    val site: Int, val list: Int, val session: Int, val thread: Int, val mig: Int, val scratch: List<Int>, val build: String,
    /** 590's further returns of the same list, cut or whole, each with the register it returns. */
    val more: List<Pair<Int, Int>> = emptyList(),
    /**
     * 591's factory has no such parameters: it reads them off the screen object its receiver holds. Then [session],
     * [thread] and [mig] are all the receiver, and this is the holder field, then its session, chat and colors fields.
     */
    val held: List<String> = emptyList(),
)

/**
 * How this build's chat top bar makes its template button (the QR scanner button, or 591's call request button),
 * which the Mark as read button copies with Messenger's own Mark as read icon and a listener that holds the
 * extension's tag. Each value is read from the build at discovery.
 * [site] is the builder's last instruction before it walks the finished list, where [list] and [socket] still hold
 * the list and the plugin socket. [factory] is the newer top bar, which calls the same details button builder.
 */
internal data class MarkReadRecipe(
    val bar: Method,
    val click: Method,
    val socketType: String,
    val session: String,
    val thread: String,
    val scheme: String,
    val mig: String,
    val builder: String,
    val builderScheme: String,
    val tagField: String,
    val listenerField: String,
    val iconSource: String,
    val iconProvider: String,
    val iconSetter: String,
    val icon: String,
    val listener: String,
    val listenerCase: Int,
    val target: String,
    val spec: String,
    val site: Int,
    val list: Int,
    val socket: Int,
    val factory: Method,
    val factorySite: MarkReadFactory,
    /** The details button's builder, which both bars call. */
    val details: String,
    /** The type the provider's Object result is cast to (590), or null where the provider returns it already. */
    val iconCast: String? = null,
    /** The bar's own static helper that cuts the button list (591), or null where the bar cuts it itself. */
    val capHelper: String? = null,
) {
    /** The top bar methods whose seam is in. Two controls share it, and whichever comes first writes it. */
    val seamWritten = mutableSetOf<String>()
}

internal var markReadRecipe: MarkReadRecipe? = null

private fun Instruction.markRef() = (this as? ReferenceInstruction)?.reference
private fun Method.markCode() = implementation?.instructions?.toList().orEmpty()
private fun Instruction.markArgs(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
private fun Instruction.markWrites(register: Int) = opcode.setsRegister() && this is OneRegisterInstruction &&
    (registerA == register || (opcode.setsWideRegister() && registerA + 1 == register))
private fun MethodReference.params() = parameterTypes.map { it.toString() }
private fun FieldReference.id() = "$definingClass->$name:$type"
private fun ClassDef.isPublic() = AccessFlags.PUBLIC.isSet(accessFlags)

/**
 * Every branch, switch case and catch handler as (source index, landing index); a handler's source is -1. Null when
 * one lands between instructions, which no shape is proved against.
 */
private fun Method.markEdges(): List<Pair<Int, Int>>? {
    val code = markCode()
    val addresses = IntArray(code.size + 1).also { a -> for (i in code.indices) a[i + 1] = a[i] + code[i].codeUnits }
    val indexAt = code.indices.associateBy { addresses[it] }
    val edges = mutableListOf<Pair<Int, Int>>()
    code.forEachIndexed { i, insn ->
        if (insn !is OffsetInstruction || insn.opcode == Opcode.FILL_ARRAY_DATA) return@forEachIndexed
        val landing = indexAt[addresses[i] + insn.codeOffset] ?: return null
        if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
            val payload = code[landing] as? SwitchPayload ?: return null
            payload.switchElements.forEach { case -> edges.add(i to (indexAt[addresses[i] + case.offset] ?: return null)) }
        } else edges.add(i to landing)
    }
    implementation!!.tryBlocks.forEach { block -> block.exceptionHandlers.forEach { h -> edges.add(-1 to (indexAt[h.handlerCodeAddress] ?: return null)) } }
    return edges
}

/**
 * The builder's seam: the one walk of the finished list, right after the socket counts its plugins to pad that list.
 * Between that count and the walk nothing writes [list] or [socket] and nothing jumps in from outside, so both still
 * hold what the walk and the count used. Null when the shape moved.
 */
internal fun Method.markReadSite(list: Int, socket: Int, socketType: String): Int? {
    val code = markCode()
    val walks = code.indices.filter { code[it].opcode == Opcode.INVOKE_VIRTUAL && code[it].markRef()?.toString() == COLLECTION_ITERATOR }
    val site = walks.singleOrNull() ?: return null
    if (code[site].markArgs() != listOf(list) || list > 15 || socket > 15) return null
    val count = (site - 1 downTo 0).firstOrNull { i ->
        val ref = code[i].markRef() as? MethodReference
        code[i].opcode == Opcode.INVOKE_STATIC && ref?.definingClass == socketType && ref.params() == listOf(socketType) && ref.returnType == "I"
    } ?: return null
    if (code[count].markArgs() != listOf(socket)) return null
    if ((count + 1 until site).any { code[it].markWrites(list) || code[it].markWrites(socket) }) return null
    val edges = markEdges() ?: return null
    // Nothing lands inside from outside, and nothing lands on the site itself, so the new call always runs first.
    if (edges.any { (from, to) -> to in count + 1..site && (from !in count until site || to == site) }) return null
    return site
}

/**
 * Messenger's top bar keeps the first [MARK_READ_MOST_BUTTONS] buttons: the one reaching definition of its one subList
 * end is that constant, handed to the cut directly or through one move. 589's armv7 bars keep it in a high register and
 * move it down before the cut; arm64's and 588's hand it over directly. 591 moved the cut into a static helper of the
 * bar's own class ([markReadCapCall]), which then holds it the same way.
 */
internal fun Method.markReadCapMatches(): Boolean {
    val code = markCode()
    val cut = code.indices.singleOrNull { code[it].markRef()?.toString() == SUB_LIST } ?: return false
    val end = code[cut].markArgs().getOrNull(2) ?: return false
    val flow = try { ReadFlow(this) } catch (_: PatchException) { return false }
    return flow.narrowConstantAt(cut, end, depth = 1) == MARK_READ_MOST_BUTTONS
}

/** The bar's one call to a static helper of its own class that takes the button list and returns it, or null. */
internal fun Method.markReadCapCall(): String? {
    val calls = markCode().mapNotNull { insn ->
        (insn.markRef() as? MethodReference)?.takeIf {
            insn.opcode == Opcode.INVOKE_STATIC && it.definingClass == definingClass && it.params() == listOf(IMMUTABLE_LIST) && it.returnType == IMMUTABLE_LIST
        }
    }
    return calls.singleOrNull()?.toString()
}

/** 591's cut: the bar has none of its own and hands the list to one helper that cuts it the way [markReadCapMatches] reads. */
private fun Method.markReadCapHelper(byType: Map<String, ClassDef>): String? {
    if (markCode().any { it.markRef()?.toString() == SUB_LIST }) return null
    val id = markReadCapCall() ?: return null
    val helper = byType[definingClass]?.methods?.singleOrNull { it.hookId() == id } ?: return null
    return id.takeIf { AccessFlags.STATIC.isSet(helper.accessFlags) && helper.implementation != null && helper.markReadCapMatches() }
}

/**
 * A call to a static helper that takes an ImmutableList builder and only builds it, null-checks the list and returns
 * it, which the factory builds its button list through.
 */
private fun Instruction.isListBuildHelper(byType: Map<String, ClassDef>): Boolean {
    val ref = markRef() as? MethodReference ?: return false
    if (opcode != Opcode.INVOKE_STATIC || ref.params() != listOf(LIST_BUILDER) || ref.returnType != IMMUTABLE_LIST) return false
    val helper = byType[ref.definingClass]?.methods?.singleOrNull { it.hookId() == ref.toString() } ?: return false
    if (!AccessFlags.STATIC.isSet(helper.accessFlags) || helper.implementation == null) return false
    val hc = helper.markCode().toMutableList()
    val built = (hc.getOrNull(1) as? OneRegisterInstruction)?.registerA
    val check = hc.getOrNull(2)?.markRef() as? MethodReference
    if (hc.size == 4 && hc[2].opcode == Opcode.INVOKE_STATIC && check != null && check.params() == listOf("Ljava/lang/Object;") &&
        check.returnType == "V" && hc[2].markArgs() == listOf(built)) hc.removeAt(2)
    return hc.size == 3 && hc[0].opcode == Opcode.INVOKE_VIRTUAL && hc[0].markRef()?.toString() == LIST_BUILD &&
        hc[0].markArgs() == listOf(helper.parameterRegister(0)) && hc[1].opcode == Opcode.MOVE_RESULT_OBJECT &&
        hc[2].opcode == Opcode.RETURN_OBJECT && built == (hc[2] as OneRegisterInstruction).registerA
}

/**
 * The newer bar's seam. The factory, static or (as in 586) an instance method, calls the [details] builder once, and
 * that call reaches exactly one return: the list an ImmutableList builder just built, directly or through a call [isBuild]
 * accepts, with nothing between that build and the return that writes the list, branches or is landed on. Returns the
 * details button never reaches, such as early lists, are left alone. The account, chat and colors are parameters
 * of their own types, each declared once. The hook hands them over on entry, since 590 reuses their registers before
 * it builds the list. 591's factory is a lambda's invoke() with no parameters, which reads them off the screen object
 * it holds ([markHeldChat]), and its returns also serve lists the details button never reaches, so its hook goes on
 * the built list right after the build. Null when the shape moved.
 */
internal fun Method.markReadFactorySite(details: String, isBuild: (Instruction) -> Boolean): MarkReadFactory? {
    if (returnType !in FACTORY_RETURNS || implementation == null) return null
    val code = markCode()
    val call = code.indices.singleOrNull { code[it].markRef()?.toString() == details } ?: return null
    val flow = try { ReadFlow(this) } catch (_: PatchException) { return null }
    fun reach(from: Int): Set<Int>? = try {
        mutableSetOf<Int>().also { reached ->
            val pending = ArrayDeque<Int>().apply { add(from) }
            while (pending.isNotEmpty()) {
                val at = pending.removeFirst()
                if (reached.add(at)) pending.addAll(flow.successors(at))
            }
        }
    } catch (_: PatchException) { null }
    val reached = reach(call) ?: return null
    val returns = reached.filter { code[it].opcode == Opcode.RETURN_OBJECT }.sorted()
    val edges = markEdges() ?: return null
    val sites: List<Pair<Int, Int>>
    val build: Int
    if (returns.size == 1) {
        val site = returns.single()
        val list = (code[site] as OneRegisterInstruction).registerA
        build = (site - 1 downTo 0).firstOrNull { code[it].markRef()?.toString() == LIST_BUILD || isBuild(code[it]) } ?: return null
        if (code[build + 1].opcode != Opcode.MOVE_RESULT_OBJECT || (code[build + 1] as OneRegisterInstruction).registerA != list) return null
        if ((build + 2 until site).any { code[it].markWrites(list) || code[it] is OffsetInstruction }) return null
        if (edges.any { (_, to) -> to in build + 1..site }) return null
        sites = listOf(site to list)
    } else {
        // 590 builds the list once, then returns it whole or cut to the buttons the bar shows. Every way on from the build
        // leads to those returns alone, nothing else lands there, and each return gets the hook.
        build = reached.filter { code[it].markRef()?.toString() == LIST_BUILD || isBuild(code[it]) }.singleOrNull() ?: return null
        val built = code.getOrNull(build + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction ?: return null
        val list = built.registerA
        val after = reach(build + 1) ?: return null
        if (build in after || after.filter { code[it].opcode == Opcode.RETURN_OBJECT }.sorted() != returns) return null
        if (after.any { it != build + 1 && code[it].markWrites(list) }) return null
        val entries = try {
            code.indices.filter { it !in after }.any { i -> flow.successors(i).any { it in after } }
        } catch (_: PatchException) { return null }
        if (entries || edges.any { (from, to) -> to in after && from !in after }) {
            // 591 inlines the factory into its caller, which hands back its other lists through the same returns. The
            // hook then takes the built list itself, ahead of its null check and cut, and every return is that list or
            // a call's cut of it. No handler lands past the build, and nothing lands on the hook.
            if (edges.any { (from, to) -> (from == -1 && to in after) || to in build + 1..build + 2 }) return null
            if (code.getOrNull(build + 2) == null) return null
            val into = after.associateWith { mutableSetOf<Int>() }
            for (i in after) for (next in flow.successors(i)) into[next]?.add(i)
            for (r in returns) {
                val out = (code[r] as OneRegisterInstruction).registerA
                if (out == list) continue
                val cut = code.markLastWrites(r, out, into).singleOrNull() ?: return null
                val ref = code[cut - 1].markRef() as? MethodReference ?: return null
                if (code[cut].opcode != Opcode.MOVE_RESULT_OBJECT || cut - 1 !in after || code[cut - 1].opcode != Opcode.INVOKE_VIRTUAL ||
                    code[cut - 1].markArgs().firstOrNull() != list || ref.returnType != IMMUTABLE_LIST) return null
            }
            sites = listOf(build + 2 to list)
        } else sites = returns.map { r ->
            val out = (code[r] as OneRegisterInstruction).registerA
            if (out != list) {
                // A cut: a virtual call on the list returning an ImmutableList, its answer moved out, then only a null check.
                val cut = (r - 1 downTo build + 2).firstOrNull { code[it].opcode == Opcode.MOVE_RESULT_OBJECT && (code[it] as OneRegisterInstruction).registerA == out }
                    ?: return null
                val ref = code[cut - 1].markRef() as? MethodReference ?: return null
                if (code[cut - 1].opcode != Opcode.INVOKE_VIRTUAL || code[cut - 1].markArgs().firstOrNull() != list || ref.returnType != IMMUTABLE_LIST) return null
                if ((cut + 1 until r).any { code[it].markWrites(out) || code[it] is OffsetInstruction } || edges.any { (_, to) -> to in cut..r }) return null
            }
            r to out
        }
    }
    val types = parameterTypes.map { it.toString() }
    val self = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    fun words(of: List<String>) = of.sumOf { if (it == "J" || it == "D") 2 else 1 }
    fun param(type: String) = types.indices.singleOrNull { types[it] == type }?.let { i -> parameterRegister(self + words(types.take(i))) }
    val chat = listOf(FB_USER_SESSION, THREAD_KEY_TYPE, MIG_SCHEME)
    val params = chat.map { param(it) }
    val held = if (params.all { it == null } && chat.none { it in types }) markHeldChat(code) ?: return null else emptyList()
    val (session, thread, mig) = if (held.isEmpty()) params.map { it ?: return null } else List(3) { parameterRegister(0) }
    // Locals only: an instance factory's receiver sits right above them.
    val locals = implementation!!.registerCount - words(types) - self
    val outs = sites.map { it.second }
    val scratch = (0 until minOf(16, locals)).filter { it !in outs }.take(3)
    if (outs.any { it > 15 } || scratch.size < 3) return null
    val (site, list) = sites.first()
    return MarkReadFactory(site, list, session, thread, mig, scratch, code[build].markRef().toString(), sites.drop(1), held)
}

/** Each write of [register] that reaches [at] with no other write between, along the flow [into] maps backwards. */
private fun List<Instruction>.markLastWrites(at: Int, register: Int, into: Map<Int, Set<Int>>): Set<Int> {
    val found = mutableSetOf<Int>()
    val seen = mutableSetOf<Int>()
    val pending = ArrayDeque(into[at].orEmpty())
    while (pending.isNotEmpty()) {
        val i = pending.removeFirst()
        if (!seen.add(i)) continue
        if (this[i].markWrites(register)) found.add(i) else pending.addAll(into[i].orEmpty())
    }
    return found
}

/**
 * 591's factory, inlined into a lambda's invoke(), reads the account, chat and colors off the screen object the lambda
 * keeps (`LX/90c;->this$0:LX/8wg;`): the one field of the factory's own class whose type the code reads exactly one
 * field of each from. The holder field, then those three, or null.
 */
private fun Method.markHeldChat(code: List<Instruction>): List<String>? {
    if (AccessFlags.STATIC.isSet(accessFlags)) return null
    val reads = code.filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.markRef() as? FieldReference }.distinctBy { it.id() }
    val chat = listOf(FB_USER_SESSION, THREAD_KEY_TYPE, MIG_SCHEME)
    fun on(holder: FieldReference) = chat.map { type -> reads.filter { it.definingClass == holder.type && it.type == type } }
    val holder = reads.filter { it.definingClass == definingClass && on(it).all { fields -> fields.size == 1 } }.singleOrNull() ?: return null
    return listOf(holder.id()) + on(holder).map { it.single().id() }
}

/**
 * The narrow constant a register holds at [target], following plain moves to the register they copy. A bar can hoist
 * the listener case into a high register and move it down at the call, so the definition is not always a literal. Null
 * unless one definition reaches each step.
 */
internal fun ReadFlow.narrowConstantAt(target: Int, register: Int, depth: Int = 4): Int? {
    if (depth < 0) return null
    val definition = definitionsAt(target, register).singleOrNull()?.takeIf { it >= 0 } ?: return null
    val instruction = code[definition]
    if (instruction is NarrowLiteralInstruction &&
        instruction.opcode in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)) return instruction.narrowLiteral
    if (instruction is TwoRegisterInstruction && instruction.opcode.toString().startsWith("MOVE") &&
        !instruction.opcode.toString().startsWith("MOVE_RESULT")) return narrowConstantAt(definition, instruction.registerB, depth - 1)
    return null
}

/** Reads the recipe from the one builder that names a [MARK_TEMPLATES] plugin and reads it from the socket, or null. */
internal fun resolveMarkReadRecipe(classes: Iterable<ClassDef>, tables: Map<String, Map<Int, String>> = activeStringTables): MarkReadRecipe? {
    val byType = classes.classesByType()
    val (bar, template) = markReadBar(classes) ?: return null
    val c = bar.markCode()
    val name = c.indices.singleOrNull { (c[it].markRef() as? StringReference)?.string == template.name } ?: return null
    val plugin = (name until c.size).firstOrNull { c[it].opcode == Opcode.IGET_OBJECT && (c[it].markRef() as? FieldReference)?.type == template.type } ?: return null
    val pluginRead = c[plugin] as TwoRegisterInstruction
    val socketType = (c[plugin].markRef() as FieldReference).definingClass
    val add = (plugin until c.size).firstOrNull { c[it].markRef()?.toString() == COLLECTION_ADD } ?: return null
    val list = c[add].markArgs().first()
    val block = (plugin..add).map { it to c[it] }
    val qr = byType[template.type] ?: return null

    // The button's builder is the one class the block constructs from a label String; the rest of the block fills it in.
    val builder = block.map { it.second }.mapNotNull { insn ->
        (insn.markRef() as? MethodReference)?.takeIf { insn.opcode == Opcode.INVOKE_DIRECT && it.name == "<init>" && it.params() == listOf("Ljava/lang/String;") }?.definingClass
    }.distinct().singleOrNull() ?: return null
    val flow = try { ReadFlow(bar) } catch (_: PatchException) { return null }
    val scan = MarkBlockScan(c, block, builder, flow, pluginRead, template)
    val iconField = scan.iconRead ?: return null
    // The plugin keeps more than one lazy of the icon's type, so the field is the one the block reads, by name.
    if (qr.fields.none { it.name == iconField.name && it.type == iconField.type && !AccessFlags.STATIC.isSet(it.accessFlags) }) return null
    val iconSource = markIconSource(classes, qr, iconField) ?: return null
    val provider = scan.iconProvider ?: return null
    val providerType = scan.iconCast ?: provider.substringAfter(')')
    val setterMethod = markIconSetter(classes, providerType, builder) ?: return null
    val setter = setterMethod.hookId()
    val iconType = setterMethod.parameterTypes[0].toString()
    val setterCode = setterMethod.markCode()
    val resolve = setterCode.getOrNull(0)?.markRef() as? MethodReference
    val store = setterCode.getOrNull(2)?.markRef() as? FieldReference
    if (resolve == null || resolve.definingClass != providerType || resolve.params() != listOf(iconType) || resolve.returnType != "I" ||
        store == null || store.definingClass != builder || store.type != "I") return null
    // The template block does the same two steps inline, so the helper is the button's own way of setting an icon.
    if (block.none { it.second.markRef()?.toString() == resolve.toString() } ||
        block.none { it.second.opcode == Opcode.IPUT && it.second.markRef()?.toString() == store.toString() }) return null
    val icon = markIconName(byType, iconType) ?: return null
    val socketClass = byType[socketType] ?: return null
    fun socketField(type: String) = socketClass.fields.filter { it.type == type && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .singleOrNull()?.takeIf { AccessFlags.FINAL.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) }?.let { "$socketType->${it.name}:${it.type}" }
    val session = socketField(FB_USER_SESSION) ?: return null
    val thread = socketField(THREAD_KEY_TYPE) ?: return null
    val scheme = socketField(THREAD_SCHEME) ?: return null
    val listenerType = scan.listener ?: return null
    val listenerClass = byType[listenerType] ?: return null
    val target = markListenerTarget(listenerClass, listenerType) ?: return null
    val click = listenerClass.methods.singleOrNull { it.name == "onClick" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;") && it.returnType == "V" }
        ?: return null
    // The tap hook writes v0 and v1 ahead of the stock body, so a listener without them gets neither hook.
    if (click.implementation == null || AccessFlags.STATIC.isSet(click.accessFlags) || click.parameterRegister(0) < 2) return null
    val builderClass = byType[builder] ?: return null
    val specType = scan.spec ?: return null
    val specClass = byType[specType] ?: return null
    if (builderClass.methods.none { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") }) return null
    // Every class the generated button names is public, since it lives in the extension's package.
    if (listOf(socketClass, builderClass, specClass, listenerClass).any { !it.isPublic() }) return null
    if (markPublicStatics(byType, listOf(iconSource, provider, setter)) != true) return null
    val site = bar.markReadSite(list, pluginRead.registerB, socketType) ?: return null
    val capHelper = if (bar.markReadCapMatches()) null else bar.markReadCapHelper(byType) ?: return null
    val tag = scan.tagField ?: return null
    // The extension leaves a full bar's call buttons in place by these tags. 587's family B looks one up in a string table.
    if (MARK_READ_CALL_TAGS.any { c.indexOfAnchor(it, tables) < 0 }) return null
    val detailsRef = markDetailsRef(byType, c, specType, tag) ?: return null
    val titleBar = markTitleBar(classes, detailsRef, bar.hookId()) ?: return null
    val titleBarSite = titleBar.markReadFactorySite(detailsRef) { it.isListBuildHelper(byType) } ?: return null
    // Its list goes back through ImmutableList.copyOf, since the bar casts what the factory returns.
    if (byType[IMMUTABLE_LIST]?.methods?.none { it.hookId() == LIST_COPY && AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) } != false) return null
    return MarkReadRecipe(bar, click, socketType, session, thread, scheme, scan.mig ?: return null, builder, scan.builderScheme ?: return null,
        tag, scan.listenerField ?: return null, iconSource, provider, setter, icon, listenerType,
        scan.listenerCase ?: return null, target, specType, site, list, pluginRead.registerB, titleBar, titleBarSite, detailsRef, scan.iconCast,
        capHelper)
}

// resolveMarkReadRecipe's scans and lookups live in the functions below. Inlined into it they made it over 8000 bytes
// of bytecode, which the JVM never compiles (ART skips methods that size too), so it ran interpreted (#148, #150).

/**
 * The one method that names a template plugin's button and reads the plugin, with that template: the first template
 * any method names, which then has to be one method.
 */
private fun markReadBar(classes: Iterable<ClassDef>): Pair<Method, MarkTemplate>? {
    val bars = markReadBars.methods(classes)
    for (template in MARK_TEMPLATES) {
        val named = bars.filter { it.namesMarkTemplate(template) }
        if (named.isNotEmpty()) return named.singleOrNull()?.let { it to template }
    }
    return null
}

private fun Method.namesMarkTemplate(template: MarkTemplate): Boolean {
    val code = markCode()
    return code.any { (it.markRef() as? StringReference)?.string == template.name } &&
        code.any { it.opcode == Opcode.IGET_OBJECT && (it.markRef() as? FieldReference)?.type == template.type }
}

internal val markReadBars = MethodCheck {
    val names = MARK_TEMPLATES.map { StringMatch(it.name) to it.type }
    val test: MethodTest = { _, m ->
        val code = m.markCode()
        names.any { (name, type) ->
            code.any { name.matches(it.markRef()) } && code.any { it.opcode == Opcode.IGET_OBJECT && (it.markRef() as? FieldReference)?.type == type }
        }
    }
    test
}

/** The public static (icon, provider, builder)V helpers of public classes, before the two types are known. */
internal val markIconSetters = methodCheck { cls, m ->
    cls.isPublic() && AccessFlags.STATIC.isSet(m.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags) && m.returnType == "V" &&
        m.implementation != null && m.parameterTypes.size == 3
}

/** What the template button's block reads and stores on its builder, in one pass over the block. */
private class MarkBlockScan(c: List<Instruction>, block: List<Pair<Int, Instruction>>, builder: String, flow: ReadFlow,
    pluginRead: TwoRegisterInstruction, template: MarkTemplate) {
    var mig: String? = null
    var builderScheme: String? = null
    var tagField: String? = null
    var listenerField: String? = null
    var iconProvider: String? = null
    var iconCast: String? = null
    var iconRead: FieldReference? = null
    var listener: String? = null
    var listenerCase: Int? = null
    var spec: String? = null

    init {
        val strings = mutableMapOf<Int, String>()
        var listenerRegister = -1
        for ((i, insn) in block) {
            val ref = insn.markRef()
            when {
                ref is StringReference && insn is OneRegisterInstruction -> strings[insn.registerA] = ref.string
                insn.opcode == Opcode.IGET_OBJECT && ref is FieldReference -> {
                    if (ref.definingClass == THREAD_SCHEME && ref.type == MIG_SCHEME) mig = ref.id()
                    if (ref.definingClass == template.type && ref.type != THREAD_SCHEME && ref.type != CONTEXT) iconRead = ref
                }
                insn.opcode == Opcode.INVOKE_STATIC && ref is MethodReference && ref.params().size == 1 && iconRead != null &&
                    ref.returnType.startsWith("L") && iconProvider == null -> {
                    // The provider takes the register the icon field was just read into. 590's takes the field's interface and
                    // returns an Object the block casts right after.
                    val read = c[i - 1] as? TwoRegisterInstruction
                    val result = c.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
                    val cast = c.getOrNull(i + 2)?.takeIf { it.opcode == Opcode.CHECK_CAST && result != null && (it as OneRegisterInstruction).registerA == result.registerA }
                        ?.markRef()?.toString()
                    if (c[i - 1].opcode == Opcode.IGET_OBJECT && c[i - 1].markRef()?.toString() == iconRead.toString() &&
                        read?.registerA == insn.markArgs().first() && (ref.params() == listOf(iconRead!!.type) || cast != null)) {
                        iconProvider = ref.toString()
                        iconCast = cast?.takeIf { it != ref.returnType }
                    }
                }
                insn.opcode == Opcode.IPUT_OBJECT && ref is FieldReference && ref.definingClass == builder -> {
                    val value = (insn as TwoRegisterInstruction).registerA
                    when {
                        ref.type == MIG_SCHEME -> builderScheme = ref.id()
                        ref.type == "Ljava/lang/String;" && strings[value] == template.tag -> tagField = ref.id()
                        value == listenerRegister -> listenerField = ref.id()
                    }
                }
                insn.opcode == Opcode.INVOKE_DIRECT && ref is MethodReference && ref.name == "<init>" -> {
                    val args = insn.markArgs()
                    if (ref.params() == listOf("Ljava/lang/Object;", "I") && args.getOrNull(1) == pluginRead.registerA) {
                        listener = ref.definingClass
                        // The case is a constant set wherever the method keeps it, so follow any plain move to the call.
                        listenerCase = flow.narrowConstantAt(i, args[2])
                        listenerRegister = args[0]
                    } else if (ref.params() == listOf(builder)) spec = ref.definingClass
                }
            }
        }
    }
}

/**
 * The template plugin's constructor fills its icon field from a no-argument static call, which the button calls itself.
 * 591's plugins have no constructor of their own: a static factory on the socket makes each one and fills its fields,
 * so then the methods that make one are read instead.
 */
private fun markIconSource(classes: Iterable<ClassDef>, qr: ClassDef, iconField: FieldReference): String? =
    (qr.methods.filter { it.name == "<init>" }.ifEmpty {
        codeReferrers(classes, types = listOf(qr.type)).map { it.second }.filter { m ->
            m.markCode().any { it.opcode == Opcode.NEW_INSTANCE && (it.markRef() as? TypeReference)?.type == qr.type }
        }
    }).flatMap { ctor ->
        val ic = ctor.markCode()
        (2 until ic.size).mapNotNull { k ->
            val store = ic[k].markRef() as? FieldReference
            val source = ic[k - 2].markRef() as? MethodReference
            if (ic[k].opcode == Opcode.IPUT_OBJECT && store?.name == iconField.name && store.definingClass == qr.type && ic[k - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                // 590's source returns a subtype of the field's lazy; the store into the field vouches for it.
                ic[k - 2].opcode == Opcode.INVOKE_STATIC && source != null && source.parameterTypes.isEmpty() && source.returnType.startsWith("L")) source.toString() else null
        }
    }.distinct().singleOrNull()

/**
 * The builder keeps its icon in an int field, which a public static helper fills from the provider's result. A build
 * can carry copies of that helper on other public classes; every copy must do the same steps, and the first is used.
 */
private fun markIconSetter(classes: Iterable<ClassDef>, providerType: String, builder: String): Method? {
    val setters = markIconSetters.methods(classes).filter { m ->
        m.parameterTypes.map(CharSequence::toString).let { it[1] == providerType && it[2] == builder }
    }.map { it to it.iconSetterSteps() }
    if (setters.isEmpty() || setters.any { it.second == null } || setters.map { it.second }.distinct().size != 1) return null
    return setters.minBy { it.first.hookId() }.first
}

/** Messenger's Mark as read icon, by its enum name. */
private fun markIconName(byType: Map<String, ClassDef>, iconType: String): String? =
    byType[iconType]?.methods?.singleOrNull { it.name == "<clinit>" }?.markCode()?.let { ic ->
        ic.indices.filter { (ic[it].markRef() as? StringReference)?.string == MARK_READ_ICON }.flatMap { k ->
            (k + 1 until minOf(ic.size, k + 8)).mapNotNull { j ->
                (ic[j].markRef() as? FieldReference)?.takeIf { ic[j].opcode == Opcode.SPUT_OBJECT && it.type == iconType && it.definingClass == iconType }?.id()
            }.take(1)
        }.distinct().singleOrNull()
    }

/** The listener keeps its Object argument in one field, which the tap hook reads back. */
private fun markListenerTarget(listenerClass: ClassDef, listenerType: String): String? =
    listenerClass.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "I") }?.let { ctor ->
        val p1 = ctor.parameterRegister(1)
        ctor.markCode().filter { it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == p1 }
            .mapNotNull { (it.markRef() as? FieldReference)?.takeIf { f -> f.definingClass == listenerType && f.type == "Ljava/lang/Object;" }?.id() }.singleOrNull()
    }

/** Null when a reference names no one method, else whether each is a public static method of a public class. */
private fun markPublicStatics(byType: Map<String, ClassDef>, refs: List<String>): Boolean? {
    for (ref in refs) {
        val owner = byType[ref.substringBefore("->")] ?: return null
        val method = owner.methods.singleOrNull { it.hookId() == ref } ?: return null
        if (!owner.isPublic() || !AccessFlags.PUBLIC.isSet(method.accessFlags) || !AccessFlags.STATIC.isSet(method.accessFlags)) return false
    }
    return true
}

/** The chat details button's builder: the bar's one call that takes the chat colors last and returns a button. */
private fun markDetailsRef(byType: Map<String, ClassDef>, c: List<Instruction>, specType: String, tag: String): String? {
    val detailsRef = c.mapNotNull { insn ->
        (insn.markRef() as? MethodReference)?.takeIf { insn.opcode == Opcode.INVOKE_VIRTUAL && it.returnType == specType && it.params().lastOrNull() == MIG_SCHEME }
    }.map { it.toString() }.distinct().singleOrNull() ?: return null
    val details = byType[detailsRef.substringBefore("->")]?.methods?.singleOrNull { it.hookId() == detailsRef } ?: return null
    // It tags the button settings_button, which is how the extension finds the details button in either bar.
    val dc = details.markCode()
    if (dc.indices.none { k ->
            val put = dc[k] as? TwoRegisterInstruction
            dc[k].opcode == Opcode.IPUT_OBJECT && (dc[k].markRef() as? FieldReference)?.id() == tag &&
                (k - 1 downTo 0).firstOrNull { dc[it].markWrites(put!!.registerA) }?.let { (dc[it].markRef() as? StringReference)?.string } == MARK_READ_DETAILS_TAG
        }) return null
    return detailsRef
}

/** The newer bar is the one other method that makes the details button. */
private fun markTitleBar(classes: Iterable<ClassDef>, detailsRef: String, barId: String): Method? {
    val detailsCall = MemberMatch(detailsRef)
    return codeReferrers(classes, methods = listOf(detailsRef)).map { it.second }
        .filter { m -> m.markCode().any { detailsCall.matches(it.markRef()) } && m.hookId() != barId }.singleOrNull()
}

/**
 * The icon setter's steps, or null when it does more: resolve the icon through the provider (its second parameter)
 * and store the int on the builder (its third), as `resolve|store`.
 */
private fun Method.iconSetterSteps(): String? {
    val code = markCode()
    if (code.map { it.opcode } != listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IPUT, Opcode.RETURN_VOID)) return null
    val p0 = parameterRegister(0)
    val put = code[2] as TwoRegisterInstruction
    if (code[0].markArgs() != listOf(p0 + 1, p0) || (code[1] as OneRegisterInstruction).registerA != put.registerA ||
        put.registerB != p0 + 2) return null
    return "${code[0].markRef()}|${code[2].markRef()}"
}

internal fun findMarkReadButton(classes: Iterable<ClassDef>): Pair<List<Method>, List<Method>> {
    markReadRecipe = resolveMarkReadRecipe(classes)
    return markReadRecipe?.let { listOf(it.bar, it.factory) to listOf(it.click) } ?: (emptyList<Method>() to emptyList())
}

private fun markReadRequire(condition: Boolean, detail: String) {
    if (!condition) throw PatchException("Messenger controls: the chat top bar changed ($detail)")
}

/** Checks either top bar method against the recipe: the older plugin bar's list walk or the newer factory's return. */
internal fun MutableMethod.validateMarkReadBar(): MarkReadRecipe {
    val recipe = markReadRecipe
    markReadRequire(recipe != null && (recipe.bar.hookId() == hookId() || recipe.factory.hookId() == hookId()), "no button recipe")
    // Written already, by the other control, so the method no longer reads as stock.
    if (hookId() in recipe!!.seamWritten) return recipe
    if (recipe.factory.hookId() == hookId()) {
        markReadRequire(markReadFactorySite(recipe.details) { it.markRef()?.toString() == recipe.factorySite.build } == recipe.factorySite,
            "button list return")
        return recipe
    }
    markReadRequire(markReadSite(recipe.list, recipe.socket, recipe.socketType) == recipe.site, "list walk")
    markReadRequire(recipe.capHelper?.let { markReadCapCall() == it && markCode().none { i -> i.markRef()?.toString() == SUB_LIST } }
        ?: markReadCapMatches(), "button limit")
    return recipe
}

internal fun MutableMethod.injectMarkReadBar() {
    val recipe = validateMarkReadBar()
    if (!recipe.seamWritten.add(hookId())) return
    if (recipe.factory.hookId() != hookId()) {
        addInstructions(recipe.site, "invoke-static {v${recipe.list}, v${recipe.socket}}, $MARK_READ_ADD")
        return
    }
    val f = recipe.factorySite
    val (a, b, c) = f.scratch
    // Later returns first, so the earlier indexes hold. 590's shared return is landed on, so its landings take the hook too.
    for ((site, list) in (listOf(f.site to f.list) + f.more).sortedByDescending { it.first }) addInstructionsAtControlFlowLabel(site, """
        invoke-static {v$list}, $MARK_READ_ADD_TO
        move-result-object v$list
        invoke-static {v$list}, $LIST_COPY
        move-result-object v$list
    """.trimIndent())
    // The account, chat and colors go over on entry, where the parameters still hold them, as 590 reuses their registers
    // before it builds the list. No local is live there yet, and a jump back to the top still lands on the stock code.
    // 591 reads them off the screen object its receiver holds, which its own first steps read too.
    addInstructions(0, if (f.held.isEmpty()) """
        move-object/from16 v$a, v${f.session}
        move-object/from16 v$b, v${f.thread}
        move-object/from16 v$c, v${f.mig}
        invoke-static {v$a, v$b, v$c}, $MARK_READ_ENTER
    """.trimIndent() else """
        move-object/from16 v$a, v${f.session}
        iget-object v$a, v$a, ${f.held[0]}
        iget-object v$b, v$a, ${f.held[2]}
        iget-object v$c, v$a, ${f.held[3]}
        iget-object v$a, v$a, ${f.held[1]}
        invoke-static {v$a, v$b, v$c}, $MARK_READ_ENTER
    """.trimIndent())
}

internal fun MutableMethod.validateMarkReadClick(): MarkReadRecipe {
    val recipe = markReadRecipe
    markReadRequire(recipe != null && recipe.click.hookId() == hookId() && !AccessFlags.STATIC.isSet(accessFlags), "no tap listener")
    // Two locals for the tag and the view, ahead of the stock body.
    markReadRequire(parameterRegister(0) >= 2, "tap listener registers")
    return recipe!!
}

/** Our tag answers the tap; anything else is one of Messenger's buttons and goes on as before. */
internal fun MutableMethod.injectMarkReadClick() {
    val recipe = validateMarkReadClick()
    addInstructionsWithLabels(0, """
        move-object/from16 v0, p0
        iget-object v0, v0, ${recipe.target}
        move-object/from16 v1, p1
        invoke-static {v0, v1}, $MARK_READ_CLICKED
        move-result v0
        if-eqz v0, :stock_click
        return-void
    """.trimIndent(), ExternalLabel("stock_click", getInstruction(0)))
}

/** One of the extension's two builder stubs as shipped: static, not private, returning null. */
internal fun MutableMethod.validateMarkReadStub(id: String) {
    val code = markCode()
    if (hookId() != id || !AccessFlags.STATIC.isSet(accessFlags) || AccessFlags.PRIVATE.isSet(accessFlags) ||
        code.map { it.opcode } != listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT) || (code[0] as? NarrowLiteralInstruction)?.narrowLiteral != 0 ||
        implementation!!.tryBlocks.isNotEmpty())
        throw PatchException("Messenger controls: the Mark as read button's extension stub changed")
}

internal fun MutableMethod.emptyCopy(registers: Int) = MutableMethod(ImmutableMethod(definingClass, name, parameters, returnType, accessFlags,
    annotations, hiddenApiRestrictions, ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList())))

/** The build(socket) stub's replacement for the older bar: reads the chat, account and colors from the socket for button(). */
internal fun markReadSocketBuilder(stub: MutableMethod, recipe: MarkReadRecipe): MutableMethod {
    stub.validateMarkReadStub(MARK_READ_BUILD)
    val built = stub.emptyCopy(4)
    built.addInstructionsWithLabels(0, """
        instance-of v0, p0, ${recipe.socketType}
        if-eqz v0, :none
        check-cast p0, ${recipe.socketType}
        iget-object v0, p0, ${recipe.session}
        iget-object v1, p0, ${recipe.thread}
        iget-object v2, p0, ${recipe.scheme}
        if-eqz v2, :none
        iget-object v2, v2, ${recipe.mig}
        invoke-static {v0, v1, v2}, $MARK_READ_BUTTON_BUILD
        move-result-object v0
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """.trimIndent())
    return built
}

/**
 * The button(session, thread, mig) stub's replacement: the template button's block with the chat's tag as the listener's
 * Object, Messenger's Mark as read icon, the extension's label and test tag. Null whenever the chat isn't known yet or
 * the colors aren't Messenger's color scheme.
 */
internal fun markReadBuilder(stub: MutableMethod, recipe: MarkReadRecipe): MutableMethod {
    stub.validateMarkReadStub(MARK_READ_BUTTON_BUILD)
    val built = stub.emptyCopy(7)
    built.addInstructionsWithLabels(0, """
        invoke-static {p0, p1}, $MARK_READ_TAG
        move-result-object v1
        if-eqz v1, :none
        instance-of v0, p2, $MIG_SCHEME
        if-eqz v0, :none
        move-object v0, p2
        check-cast v0, $MIG_SCHEME
        invoke-static {}, $MARK_READ_LABEL
        move-result-object v2
        new-instance v3, ${recipe.builder}
        invoke-direct {v3, v2}, ${recipe.builder}-><init>(Ljava/lang/String;)V
        iput-object v0, v3, ${recipe.builderScheme}
        invoke-static {}, ${recipe.iconSource}
        move-result-object v0
        invoke-static {v0}, ${recipe.iconProvider}
        move-result-object v0
        ${recipe.iconCast?.let { "check-cast v0, $it" }.orEmpty()}
        sget-object v2, ${recipe.icon}
        invoke-static {v2, v0, v3}, ${recipe.iconSetter}
        const-string v0, "$MARK_READ_VIEW_TAG"
        iput-object v0, v3, ${recipe.tagField}
        const/16 v0, ${recipe.listenerCase}
        new-instance v2, ${recipe.listener}
        invoke-direct {v2, v1, v0}, ${recipe.listener}-><init>(Ljava/lang/Object;I)V
        iput-object v2, v3, ${recipe.listenerField}
        new-instance v0, ${recipe.spec}
        invoke-direct {v0, v3}, ${recipe.spec}-><init>(${recipe.builder})V
        return-object v0
        :none
        const/4 v0, 0x0
        return-object v0
    """.trimIndent())
    return built
}
