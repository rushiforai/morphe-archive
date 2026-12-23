/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 458.0.0.54.164 (2026-12-12), and checked on 459.0.0.50.69 (2026-12-18).
 */
package app.morphe.patches.threads.metaai

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.classesNoted
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.freeLocalsAt
import app.morphe.patches.threads.misc.extension.holdsNote
import app.morphe.patches.threads.misc.extension.invokeStaticAt
import app.morphe.patches.threads.misc.extension.noteSites
import app.morphe.patches.threads.misc.extension.requireLocals
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Hide Meta AI"

internal const val META_AI = "$EXTENSION_PACKAGE/metaai/MetaAi;"
internal const val HIDES = "$META_AI->hides(Ljava/lang/String;)Z"
internal const val HIDES_SUGGESTION = "$META_AI->hidesSuggestion(Ljava/lang/String;)Z"
internal const val MENU_ROW = "$META_AI->menuRow(I)Z"

/** The search screen's suggestion lists, a class whose name Threads keeps. */
internal const val TYPEAHEAD_SEARCH = "Lcom/instagram/barcelona/search/typeahead/viewmodel/TypeaheadSearchUseCase;"

/** What a post says about the Meta AI bot behind it, a type whose name Threads keeps. */
internal const val META_AI_BOT_INFO = "Lcom/instagram/api/schemas/TextAppMetaAiBotInfo;"

/**
 * One Meta AI entry point drawn by a composable of its own: the note Compose keeps for it, and what
 * the extension counts it as. A note ends at the space before its source line, so the composable's
 * own lambdas (`.<anonymous>`) and longer names that start the same way don't match.
 */
internal class MetaAiSurface(val note: String, val label: String)

/** The entry points that each have a composable of their own, in every declared build. */
internal val META_AI_SURFACES = listOf(
    MetaAiSurface("com.instagram.barcelona.search.serp.ui.AskMetaAiRow (", "search results"),
    MetaAiSurface("com.instagram.barcelona.messaging.inbox.ui.AskMetaAIButton (", "empty inbox"),
    MetaAiSurface("com.instagram.barcelona.metaai.MetaAIDmPermalinkUpsell (", "post page offer"),
    MetaAiSurface("com.instagram.barcelona.metaai.MetaAIPermalinkNux (", "post page tip"),
)

/**
 * Hides the ways into Meta AI that Threads' own controls leave: Ask Meta AI on a trend's search
 * results, in search suggestions and in an empty inbox, the offer and the tip to ask it about a post
 * on the post's page, and Ask Meta AI at the top of a post's menu.
 *
 * Four of them are composables of their own, each found by the note Compose compiled into it. Each
 * asks the extension first thing, and on a yes returns before it touches the composer, so it draws
 * nothing and leaves nothing in the composition.
 *
 * Search suggestions come from the server, and Threads builds the list it shows in one loop that
 * skips an item whose key it has already seen. The loop asks the extension about each key first,
 * and skips a Meta AI suggestion the same way.
 *
 * The post menu's Ask Meta AI row is drawn inline with the menu's other rows, so its builder is
 * asked instead, where it reads whether Ask Meta AI is on in this build of Threads: a no there is
 * Threads' own way of leaving the row out. Search, the inbox, the post page and the menu's other rows
 * work as before.
 *
 * Everything is found before anything changes, and the patch refuses when a note isn't in exactly
 * one static void composable, the loop or the menu's switch isn't there once, or the code a hook goes
 * in front of is somewhere else jumps to.
 */
@Suppress("unused")
val hideMetaAiPatch = patch(
    name = PATCH,
    description = "Takes away the Ask Meta AI buttons Threads puts outside a chat. They're on a trend's search " +
        "results, in search suggestions, in an empty inbox, on a post's page (an offer and a tip) and in a post's " +
        "menu. Search and your messages work as before, and the Trending list keeps its AI summaries. Starts off. " +
        "Turn it on in HushThreads settings > Feed.",
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideMetaAi")
        val composables = META_AI_SURFACES.map { it to metaAiComposable(it) }
        val suggestions = suggestionLoop()
        val menu = askMetaAiMenu()

        composables.forEach { (surface, method) -> method.returnFirstWhenHidden(surface.label) }
        suggestions.skipMetaAiSuggestions()
        menu.askAtEachGate()
        enableStatus("hideMetaAi")
    }
}

/** The one static void composable holding [surface]'s note, checked so an early return can go in first thing. */
internal fun metaAiComposable(surface: MetaAiSurface): MutableMethod {
    val method = classesNoted(surface.note)
        .flatMap { it.methods }
        .filter { it.holdsNote(surface.note) }
        .distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes.joinToString("")}${it.returnType}" }
        .singleOrPatchException("$PATCH: the ${surface.label}, the method holding \"${surface.note}\"")
    val mutable = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
    val sites = mutable.implementation!!.instructions.noteSites(surface.note)
    if (sites.size != 1) {
        throw PatchException("$PATCH: ${method.definingClass}->${method.name} holds \"${surface.note}\" ${sites.size} times, not once")
    }
    if (!AccessFlags.STATIC.isSet(mutable.accessFlags) || mutable.returnType != "V") {
        throw PatchException("$PATCH: ${method.definingClass}->${method.name}, the ${surface.label}, isn't a static void function")
    }
    mutable.requireLocals(PATCH, 1)
    return mutable
}

/**
 * Puts the extension's question first in this composable, returning on a yes. It borrows v0, which
 * holds nothing before the method's own first instruction runs.
 */
private fun MutableMethod.returnFirstWhenHidden(label: String) {
    addInstructions(
        0,
        """
            const-string v0, "$label"
            invoke-static { v0 }, $HIDES
            move-result v0
            if-eqz v0, :draw
            return-void
        """,
        ExternalLabel("draw", getInstruction(0)),
    )
}

/**
 * The loop that builds the search suggestions Threads shows: in [method], instruction [add] adds the
 * key [key] of the item in hand to the keys seen so far, and the loop goes back to [head], its
 * iterator's hasNext, for an item whose key it has seen.
 */
internal class SuggestionLoop(val method: MutableMethod, val add: Int, val key: Int, val head: Int)

/**
 * The one loop in [TYPEAHEAD_SEARCH] that walks its items, reads each one's key and adds it to a set
 * of keys, skipping the item when the set had it: the item from the iterator's next(), cast and asked
 * for its key, a no-argument call answering a String, then add(Object) on that key, its answer
 * branched on straight back to the iterator's hasNext().
 */
internal fun suggestionLoop(): SuggestionLoop {
    val holder = classDefByOrNull(TYPEAHEAD_SEARCH)
        ?: throw PatchException("$PATCH: $TYPEAHEAD_SEARCH isn't in the app")
    val loops = holder.methods.flatMap { method ->
        val body = method.implementation?.instructions?.toList() ?: return@flatMap emptyList()
        body.indices.mapNotNull { at -> body.dedupeLoopAt(at)?.let { method to it } }
    }
    val (method, found) = loops.singleOrPatchException("$PATCH: the search suggestions' loop over their keys in $TYPEAHEAD_SEARCH")
    val mutable = mutableClassDefBy(holder.type).findMutableMethodOf(method)
    val (add, key, head) = found
    mutable.requireNotLandedOn(add, "the add of a search suggestion's key")
    return SuggestionLoop(mutable, add, key, head)
}

/** The add at [at], its key's register and the loop's head, when [at] is that loop's add. */
private fun List<Instruction>.dedupeLoopAt(at: Int): Triple<Int, Int, Int>? {
    if (at < 2 || at + 2 >= size) return null
    val add = this[at]
    val reference = add.getReference<MethodReference>() ?: return null
    if (add.opcode != Opcode.INVOKE_VIRTUAL && add.opcode != Opcode.INVOKE_INTERFACE) return null
    if (reference.name != "add" || reference.returnType != "Z" ||
        reference.parameterTypes.map { it.toString() } != listOf("Ljava/lang/Object;")
    ) return null
    val keyMove = this[at - 1]
    val keyCall = this[at - 2]
    if (keyMove.opcode != Opcode.MOVE_RESULT_OBJECT || keyCall.opcode != Opcode.INVOKE_INTERFACE) return null
    val keyReference = keyCall.getReference<MethodReference>() ?: return null
    if (keyReference.returnType != "Ljava/lang/String;" || keyReference.parameterTypes.isNotEmpty()) return null
    val key = (keyMove as OneRegisterInstruction).registerA
    val adds = add as? FiveRegisterInstruction ?: return null
    if (adds.registerCount != 2 || adds.registerD != key) return null
    val answer = this[at + 1]
    val branch = this[at + 2]
    if (answer.opcode != Opcode.MOVE_RESULT || branch.opcode != Opcode.IF_EQZ) return null
    if ((branch as OneRegisterInstruction).registerA != (answer as OneRegisterInstruction).registerA) return null
    val head = indexAtOffset(at + 2, (branch as OffsetInstruction).codeOffset) ?: return null
    val hasNext = this[head].getReference<MethodReference>()
    if (this[head].opcode != Opcode.INVOKE_INTERFACE || hasNext?.name != "hasNext" ||
        hasNext.definingClass != "Ljava/util/Iterator;"
    ) return null
    // The item in hand comes from the same iterator's next(), a few instructions up.
    val next = (maxOf(0, at - 8) until at - 2).firstOrNull {
        val call = this[it].getReference<MethodReference>()
        this[it].opcode == Opcode.INVOKE_INTERFACE && call?.name == "next" && call.definingClass == "Ljava/util/Iterator;"
    } ?: return null
    val iterator = (this[head] as? FiveRegisterInstruction)?.registerC ?: return null
    if ((this[next] as? FiveRegisterInstruction)?.registerC != iterator) return null
    return Triple(at, key, head)
}

/**
 * Asks the extension about each key before the loop adds it, and goes straight back to the loop's
 * head on a yes, as Threads does for a key it has seen: the item isn't added and the next one is
 * read. The answer goes in a local nothing reads from here or from the head on.
 */
private fun SuggestionLoop.skipMetaAiSuggestions() {
    val answer = method.freeLocalsAt(PATCH, add, 1, targets = listOf(head), highest = 255, excluding = listOf(key)).single()
    method.addInstructions(
        add,
        """
            ${method.invokeStaticAt(PATCH, add, HIDES_SUGGESTION, listOf(key))}
            move-result v$answer
            if-nez v$answer, :next
        """,
        ExternalLabel("next", method.getInstruction(head)),
    )
}

/**
 * Where the post menu's builder reads whether Ask Meta AI is on: [read], an iget-boolean into
 * [register], which the if-eqz right after branches on to leave the row out.
 */
internal class MenuGate(val read: Int, val register: Int)

internal class AskMetaAiMenu(val method: MutableMethod, val gates: List<MenuGate>)

/**
 * The post menu's builder and its Ask Meta AI gates. The builder makes the row, a new object, then
 * reads a boolean of its own and, when it's false, branches to `const/4 <row>, 0` and back, so the
 * row is null and the list it builds leaves it out. Right after, it reads the post's
 * [META_AI_BOT_INFO] for the row it builds next. Each menu (a post's and a reply's) has one such
 * gate, all on one switch; the builder is the one method outside the extension holding them.
 */
internal fun askMetaAiMenu(): AskMetaAiMenu {
    val found = mutableListOf<Pair<Method, List<MenuGate>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.forEach { method ->
            val body = method.implementation?.instructions?.toList() ?: return@forEach
            val gates = body.indices.filter { body[it].readsBotInfo() }.mapNotNull { body.gateBefore(it) }.distinctBy { it.read }
            if (gates.isNotEmpty()) found += method to gates
        }
    }
    val (method, gates) = found.singleOrPatchException("$PATCH: the post menu's builder, the method that nulls a row behind a switch before reading a post's Meta AI bot info")
    val body = method.implementation!!.instructions.toList()
    val switches = gates.map { body[it.read].getReference<FieldReference>().toString() }.distinct()
    if (switches.size != 1) {
        throw PatchException("$PATCH: ${method.definingClass}->${method.name} gates its Ask Meta AI rows on ${switches.size} switches, not one: $switches")
    }
    val mutable = mutableClassDefBy(method.definingClass).findMutableMethodOf(method)
    gates.forEach { mutable.requireNotLandedOn(it.read + 1, "the branch on the Ask Meta AI switch") }
    return AskMetaAiMenu(mutable, gates)
}

/** A no-argument call answering the post's Meta AI bot info. */
private fun Instruction.readsBotInfo(): Boolean {
    if (opcode != Opcode.INVOKE_INTERFACE && opcode != Opcode.INVOKE_VIRTUAL) return false
    val reference = getReference<MethodReference>() ?: return false
    return reference.returnType == META_AI_BOT_INFO && reference.parameterTypes.isEmpty()
}

/** The gate closest above the bot info read at [at], within a few instructions. */
private fun List<Instruction>.gateBefore(at: Int): MenuGate? {
    for (read in at - 2 downTo maxOf(1, at - 16)) {
        val load = this[read]
        val branch = this[read + 1]
        if (load.opcode != Opcode.IGET_BOOLEAN || branch.opcode != Opcode.IF_EQZ) continue
        val register = (load as TwoRegisterInstruction).registerA
        if ((branch as OneRegisterInstruction).registerA != register) continue
        val landing = indexAtOffset(read + 1, (branch as OffsetInstruction).codeOffset) ?: continue
        if (landing + 1 >= size) continue
        val nulled = this[landing]
        val back = this[landing + 1]
        if (nulled.opcode != Opcode.CONST_4 || (nulled as NarrowLiteralInstruction).narrowLiteral != 0) continue
        if (back.opcode != Opcode.GOTO && back.opcode != Opcode.GOTO_16 && back.opcode != Opcode.GOTO_32) continue
        val row = (nulled as OneRegisterInstruction).registerA
        // The row nulled there is the object made just above the read.
        val made = (read - 1 downTo maxOf(0, read - 8)).firstOrNull {
            this[it].opcode == Opcode.NEW_INSTANCE && (this[it] as OneRegisterInstruction).registerA == row
        } ?: continue
        if ((made + 1 until read).any { (this[it] as? OneRegisterInstruction)?.registerA == row && this[it].opcode.setsRegister() }) continue
        return MenuGate(read, register)
    }
    return null
}

/**
 * Hands each gate's switch to the extension right after the builder reads it, and puts the answer
 * back in the register the branch reads, so a no leaves the row out the way Threads does when its
 * switch is off.
 */
private fun AskMetaAiMenu.askAtEachGate() {
    // From the bottom up, so each index still points at its gate.
    gates.sortedByDescending { it.read }.forEach { gate ->
        method.addInstructions(
            gate.read + 1,
            """
                ${method.invokeStaticAt(PATCH, gate.read + 1, MENU_ROW, listOf(gate.register))}
                move-result v${gate.register}
            """,
        )
    }
}

/** The index of the instruction [offset] code units from the one at [from], or null. */
private fun List<Instruction>.indexAtOffset(from: Int, offset: Int): Int? {
    var address = 0
    var target = -1
    val addresses = IntArray(size)
    forEachIndexed { index, instruction ->
        addresses[index] = address
        address += instruction.codeUnits
    }
    val wanted = addresses[from] + offset
    addresses.forEachIndexed { index, it -> if (it == wanted) target = index }
    return target.takeIf { it >= 0 }
}

/** Throws unless the instruction at [index] is reached only from the one before it. */
private fun Method.requireNotLandedOn(index: Int, what: String) {
    val flow = ControlFlow.of(this)
    val from = flow.normal.indices.filter { it != index - 1 && index in flow.normal[it] }
    if (from.isNotEmpty()) {
        throw PatchException("$PATCH: $definingClass->$name jumps to $what from instruction(s) ${from.joinToString()}, so a hook there would be skipped")
    }
}
