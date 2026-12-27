/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.actions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.pinterest.ads.feedListHoldersHooked
import app.morphe.patches.pinterest.ads.feedListHookPatch
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.localRegisterCount
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.extension.requireThisIntact
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.pinterest.ui.calls
import app.morphe.patches.pinterest.ui.fields
import app.morphe.patches.pinterest.ui.instructions
import app.morphe.patches.pinterest.ui.methodsWithString
import app.morphe.patches.pinterest.ui.mutable
import app.morphe.patches.pinterest.ui.one
import app.morphe.patches.pinterest.ui.optionalTarget
import app.morphe.patches.pinterest.ui.parameters
import app.morphe.patches.pinterest.ui.strings
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.ControlFlow
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Download board"

internal const val BOARD_DOWNLOADS = "$EXTENSION_PACKAGE/actions/BoardDownloads;"
internal const val BOARD_MENU_HOOK = "$BOARD_DOWNLOADS->menu(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
internal const val BOARD_PAGE_BOARD_HOOK = "$BOARD_DOWNLOADS->pageBoard(Ljava/lang/Object;)V"
internal const val BOARD_PAGE_MENU_HOOK = "$BOARD_DOWNLOADS->pageMenu(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
internal const val BOARD_SHUFFLE = "$EXTENSION_PACKAGE/actions/BoardShuffle;"

/** What the event that opens the board page's menu writes for itself. */
internal const val SHOW_BOARD_OPTIONS = "ShowBoardOptions(board="

/** The extra a board screen puts its board id under. Its presenter is found by holding it. */
internal const val BOARD_ID_EXTRA = "com.pinterest.EXTRA_BOARD_ID"

/** The view that shows and closes Pinterest's sheets. Its name is kept too. */
internal const val MODAL_CONTAINER = "Lcom/pinterest/component/modal/ModalContainer;"

/** Pinterest's own string resource that's nothing but "%1$s", so a row titled with it shows its substitution. */
internal const val PLAIN_TEXT = "generic_plain_text"

private const val GROUP_TEXT = "OptionGroup(label="
private const val ROW_TEXT = "OptionItem(titleRes="
private const val ROW_SUBSTITUTION = ", titleResVariableSubstitution="
private const val ROW_VARIANT = ", titleTextVariant="
private const val LIST = "Ljava/util/List;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val STRING = "Ljava/lang/String;"

/** The board menu's options, by the names Pinterest's enum keeps for them. */
private val BOARD_OPTIONS = setOf("Edit", "Merge", "Archive", "Unarchive", "PreviewBoard")

/** The extension's stubs this patch writes. */
private val STUBS = listOf("menuItems", "menuHandler", "menuCopy", "menuRow", "titleResource", "boardId", "dismissMenu", "dismissPage")

/** What Pinterest's paged list logs as it queues a change of its own. */
private const val QUEUED = "queueOperation"

/** What the paged list's move names when a position is out of range. */
private const val MOVED_FROM = "fromPosition:"
private const val MOVED_TO = "toPosition:"
private const val QUEUE = "Ljava/util/ArrayDeque;"

/** The extension's Shuffle stubs, written only when the paged list is found. */
private val SHUFFLE_STUBS = listOf("rows", "waiting", "move")

private fun FieldReference.smali() = "$definingClass->$name:$type"
private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private fun CharSequence.wide() = toString() == "J" || toString() == "D"
private val Instruction.field get() = (this as? ReferenceInstruction)?.reference as? FieldReference
private val Instruction.call get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.type get() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/**
 * Everything the board menu hook and the extension's stubs use, found by shape and checked before
 * anything changes.
 *
 * @property method the presenter's method that builds the board menu
 * @property insert where the hook goes: right after the menu is moved into [menu]
 * @property self the register holding `this` there
 * @property title the row constructor's parameter for its title resource; [index] and [text] likewise
 * @property variant the row constructor's parameter for its title's text size, stored in [variantField];
 *   null for a build whose row doesn't describe one, whose rows of ours then keep the default size
 */
internal class BoardMenu(
    val presenter: String,
    val method: Method,
    val insert: Int,
    val menu: Int,
    val self: Int,
    val group: String,
    val groupInit: Method,
    val label: FieldReference,
    val items: FieldReference,
    val handler: FieldReference,
    val row: String,
    val rowInit: Method,
    val title: Int,
    val index: Int,
    val text: Int,
    val variant: Int?,
    val variantField: FieldReference?,
    val titleResource: Field,
    val boardId: FieldReference,
    val events: Field,
    val dismiss: Method,
    val bus: String,
    val pages: List<BoardPageMenu>,
)

/**
 * The board page's own menu, the one your boards open from your profile, which no presenter builds:
 * a handler of the show-board-options event reads the board the event carries, builds the board
 * menu from it and opens the menu on its own event bus.
 *
 * @property read where the board hook goes: right after the event's board is read into [board]
 * @property insert where the menu hook goes: right after the menu is moved into [menu]
 * @property events the register holding the handler's event bus there
 */
internal class BoardPageMenu(
    val method: Method,
    val read: Int,
    val board: Int,
    val insert: Int,
    val menu: Int,
    val events: Int,
)

@Suppress("unused")
val downloadBoardPatch = patch(
    name = PATCH,
    description = "Adds Download board to a board's menu. It loads the rest of the board for you, then saves up to 5,000 of its pins " +
        "and skips ones already in Download history, so you can keep a board without picking pins one at a time. " +
        "Needs Download pins on too. Board folders, a second switch, puts each board's pins in a folder with the board's name. " +
        "Shuffle boards, a third, adds Shuffle to the same menu to mix up the pins loaded so far, and Original order puts them back. " +
        "All three start off. Turn them on in HushPinterest settings > Pin actions.",
) {
    category("Downloads")
    dependsOn(settingsPatch, pinterestExtensionPatch, feedListHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("downloadBoard")
        requireStatusMethod("boardMenu")
        requireStatusMethod("boardPins")
        requireStatusMethod("boardShuffle")
        if (feedListHoldersHooked == 0) throw PatchException("$PATCH: no list holder was hooked, so no board's pins can be kept")
        val board = boardMenu()
        val extension = mutableClassDefBy(BOARD_DOWNLOADS)
        for (name in STUBS) {
            if (extension.methods.count { it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) } != 1) {
                throw PatchException("$PATCH: missing extension stub $name")
            }
        }
        val target = mutable(board.method)
        if ((target.implementation!!.instructions[board.insert] as BuilderInstruction).location.labels.isNotEmpty()) {
            throw PatchException("$PATCH: the instruction after the board menu is built is also a branch target")
        }
        val pages = board.pages.map { page -> page to mutable(page.method) }
        for ((page, method) in pages) {
            val code = method.implementation!!.instructions
            if (listOf(page.read, page.insert).any { (code[it] as BuilderInstruction).location.labels.isNotEmpty() }) {
                throw PatchException("$PATCH: the board page's menu hooks would land on a branch target in ${page.method.definingClass}")
            }
        }

        writeStub(BOARD_DOWNLOADS, "menuItems", 2, """
            check-cast p0, ${board.group}
            iget-object v0, p0, ${board.items.smali()}
            return-object v0
        """)
        writeStub(BOARD_DOWNLOADS, "menuHandler", 2, """
            check-cast p0, ${board.group}
            iget-object v0, p0, ${board.handler.smali()}
            return-object v0
        """)
        writeStub(BOARD_DOWNLOADS, "menuCopy", 5, """
            check-cast p0, ${board.group}
            iget-object v0, p0, ${board.label.smali()}
            check-cast p2, $FUNCTION1
            new-instance v1, ${board.group}
            invoke-direct { v1, v0, p1, p2 }, ${board.groupInit.smali()}
            return-object v1
        """)
        val arguments = board.rowInit.parameterTypes.size
        val values = (0 until arguments).joinToString("\n") { at ->
            when (at) {
                board.title -> "move/from16 v${at + 1}, p1"
                board.index -> "move/from16 v${at + 1}, p2"
                board.text -> "move-object/from16 v${at + 1}, p3"
                else -> "const/16 v${at + 1}, 0x0"
            }
        }
        // A row of ours takes the title text size of the row of Pinterest's it's handed, so it isn't
        // drawn bigger than a menu whose rows all set a smaller one.
        val like = if (board.variant == null || board.variantField == null) "" else """
            instance-of v0, p0, ${board.row}
            if-eqz v0, :hush_plain_row
            check-cast p0, ${board.row}
            iget-object v${board.variant + 1}, p0, ${board.variantField.smali()}
            :hush_plain_row
        """
        writeStub(BOARD_DOWNLOADS, "menuRow", arguments + 5, """
            $values
            $like
            new-instance v0, ${board.row}
            invoke-direct/range { v0 .. v$arguments }, ${board.rowInit.smali()}
            return-object v0
        """)
        writeStub(BOARD_DOWNLOADS, "titleResource", 1, """
            sget v0, ${board.titleResource.smali()}
            return v0
        """)
        writeStub(BOARD_DOWNLOADS, "boardId", 2, """
            check-cast p0, ${board.presenter}
            iget-object v0, p0, ${board.boardId.smali()}
            return-object v0
        """)
        writeStub(BOARD_DOWNLOADS, "dismissMenu", 2, """
            check-cast p0, ${board.presenter}
            iget-object v0, p0, ${board.events.smali()}
            if-eqz v0, :hush_no_events
            invoke-static { v0 }, ${board.dismiss.smali()}
            :hush_no_events
            return-void
        """)
        writeStub(BOARD_DOWNLOADS, "dismissPage", 1, """
            check-cast p0, ${board.bus}
            invoke-static { p0 }, ${board.dismiss.smali()}
            return-void
        """)
        // The menu goes through the extension and comes back as itself or as a copy with one more row.
        // It borrows nothing: the menu's own register takes the answer, and this is only read.
        target.addInstructions(board.insert, """
            invoke-static { v${board.menu}, v${board.self} }, $BOARD_MENU_HOOK
            move-result-object v${board.menu}
            check-cast v${board.menu}, ${board.group}
        """)
        // The board page's menu goes the same way, beside its event bus, which the rows close it through.
        // The board it's for is handed over first, where the page reads it. Neither borrows a register.
        for ((page, method) in pages) {
            method.addInstructions(page.insert, """
                invoke-static { v${page.menu}, v${page.events} }, $BOARD_PAGE_MENU_HOOK
                move-result-object v${page.menu}
                check-cast v${page.menu}, ${board.group}
            """)
            method.addInstructions(page.read, """
                invoke-static/range { v${page.board} .. v${page.board} }, $BOARD_PAGE_BOARD_HOOK
            """)
        }
        enableCapability("boardMenu")
        enableCapability("boardPins")
        enableStatus("downloadBoard")

        // Shuffle rides on the same menu hook and changes nothing of Pinterest's: its stubs only read the
        // board's list and move rows through the list's own move. A build without that list keeps Download board.
        optionalTarget(PATCH, "Shuffle boards") {
            val list = pagedList()
            val extension = classDefByOrNull(BOARD_SHUFFLE) ?: throw PatchException("$PATCH: missing $BOARD_SHUFFLE")
            for (name in SHUFFLE_STUBS) {
                if (extension.methods.count { it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) } != 1) {
                    throw PatchException("$PATCH: missing extension stub $name")
                }
            }
            writeStub(BOARD_SHUFFLE, "rows", 2, """
                instance-of v0, p0, ${list.type}
                if-eqz v0, :hush_not_a_list
                check-cast p0, ${list.type}
                invoke-virtual { p0 }, ${list.rows.smali()}
                move-result-object v0
                return-object v0
                :hush_not_a_list
                const/4 v0, 0x0
                return-object v0
            """)
            writeStub(BOARD_SHUFFLE, "waiting", 2, """
                check-cast p0, ${list.type}
                iget-object v0, p0, ${list.queue.smali()}
                invoke-virtual { v0 }, $QUEUE->size()I
                move-result v0
                return v0
            """)
            writeStub(BOARD_SHUFFLE, "move", 3, """
                check-cast p0, ${list.type}
                invoke-virtual { p0, p1, p2 }, ${list.move.smali()}
                return-void
            """)
            enableCapability("boardShuffle")
        }
    }
}

/**
 * Pinterest's paged list, which the lists a board screen keeps its pins in are built on, and what
 * Shuffle boards uses of it.
 *
 * @property rows its method that answers a copy of its rows
 * @property move its method that moves one row, which a dragged pin goes through
 * @property queue the changes it still has to make, which it makes one at a time
 */
internal class PagedList(val type: String, val rows: Method, val move: Method, val queue: Field)

/** Finds and checks every part of [PagedList]. Throws naming the part that isn't there exactly once. */
internal fun pagedList(): PagedList {
    val type = methodsWithString(QUEUED).filter { !it.definingClass.startsWith(EXTENSION_ROOT) }
        .map { it.definingClass }.distinct().one("$PATCH: paged list")
    val owner = classDefByOrNull(type) ?: throw PatchException("$PATCH: no paged list class $type")
    val own = owner.methods.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null }
    val move = own.filter { method ->
        method.returnType == "V" && method.parameters() == listOf("I", "I") && method.strings().containsAll(listOf(MOVED_FROM, MOVED_TO))
    }.one("$PATCH: paged list move")
    val rows = own.filter { it.parameterTypes.isEmpty() && it.returnType == LIST }.one("$PATCH: paged list rows")
    val queue = owner.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == QUEUE }.one("$PATCH: paged list queue")
    // The rows answered and the rows moved are one list, and a move waits in the queue like any change of its own.
    val held = rows.fields().filter { it.definingClass == type && it.type == LIST }.map { it.name }.distinct()
        .one("$PATCH: paged list rows field")
    if (move.fields().none { it.definingClass == type && it.name == held && it.type == LIST }) {
        throw PatchException("$PATCH: the paged list's move isn't of the rows it answers")
    }
    val queues = move.calls().filter { it.definingClass == type }.mapNotNull { call ->
        own.firstOrNull { it.name == call.name && it.parameters() == call.parameters() }
    }.filter { method -> QUEUED in method.strings() && method.fields().any { it.definingClass == type && it.name == queue.name } }
    if (queues.isEmpty()) throw PatchException("$PATCH: the paged list's move doesn't go through its queue")
    return PagedList(type, rows, move, queue)
}

/** Finds and checks every part of [BoardMenu]. Throws naming the part that isn't there exactly once. */
internal fun boardMenu(): BoardMenu {
    // The event that opens the board page's menu carries the board, and its handlers take it by the
    // event's interface, so they're the methods taking that.
    val shown = methodsWithString(SHOW_BOARD_OPTIONS).filter { it.name == "toString" }.map { it.definingClass }.distinct()
        .one("$PATCH: board page menu event")
    val shownClass = classDefByOrNull(shown) ?: throw PatchException("$PATCH: no board page menu event class $shown")
    val carried = shownClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.one("$PATCH: board page menu event's board")
    val taken = shownClass.interfaces.map { it.toString() }.toSet() + shown
    val titles = mutableListOf<Field>()
    val posts = mutableListOf<Method>()
    val handlers = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        owner.fields.filterTo(titles) { it.name == PLAIN_TEXT && it.type == "I" && AccessFlags.STATIC.isSet(it.accessFlags) }
        owner.methods.filterTo(posts) { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && method.parameterTypes.size == 1 &&
                method.implementation?.instructions?.let { it.count() == 4 && it.first().opcode == Opcode.NEW_INSTANCE } == true
        }
        owner.methods.filterTo(handlers) { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && method.implementation != null &&
                method.parameterTypes.any { it.toString() in taken }
        }
    }
    val group = methodsWithString(GROUP_TEXT).filter { it.name == "toString" }.map { it.definingClass }.distinct()
        .one("$PATCH: option group")

    // The board screen's presenter, found by what it does rather than by the name one build gave it:
    // the one class that holds the board id extra and builds the board menu in an instance method of
    // its own. Other screens build the same menu from methods that take arguments.
    val builders = mutableMapOf<String, List<Method>>()
    val presenters = classDefByStrings(BOARD_ID_EXTRA).distinctBy { it.type }.filter { owner ->
        !owner.type.startsWith(EXTENSION_ROOT) && !AccessFlags.INTERFACE.isSet(owner.accessFlags) &&
            owner.methods.any { BOARD_ID_EXTRA in it.strings() }
    }.map { owner -> owner to menuBuilds(owner, group, builders) }.filter { (_, found) -> found.isNotEmpty() }
    val (presenter, calls) = presenters.one("$PATCH: board screen presenter")
    val (method, call) = calls.one("$PATCH: board menu builder call")
    val body = method.instructions()
    val kept = body.getOrNull(call + 1)
    if (kept?.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$PATCH: the board menu isn't kept once it's built")
    val menu = (kept as OneRegisterInstruction).registerA
    val insert = call + 2
    if (insert >= body.size) throw PatchException("$PATCH: nothing follows the board menu's build")
    val self = method.localRegisterCount()
    if (menu > 15 || self > 15 || menu == self) {
        throw PatchException("$PATCH: the board menu (v$menu) and its screen (v$self) aren't both in a call's reach")
    }
    method.requireThisIntact(PATCH, listOf(insert))

    val groupClass = classDefByOrNull(group) ?: throw PatchException("$PATCH: no option group class $group")
    val groupInit = groupClass.methods.filter { init ->
        init.name == "<init>" && init.parameterTypes.size == 3 && init.parameterTypes[1].toString() == LIST &&
            init.parameterTypes[2].toString() == FUNCTION1
    }.one("$PATCH: option group constructor")
    val stored = groupInit.stores()
    val label = stored[0]?.singleOrNull { it.type == groupInit.parameterTypes[0].toString() }
        ?: throw PatchException("$PATCH: the option group doesn't keep its label")
    val items = stored[1]?.firstOrNull { it.type == LIST } ?: throw PatchException("$PATCH: the option group doesn't keep its rows")
    val handler = stored[2]?.singleOrNull { it.type == FUNCTION1 } ?: throw PatchException("$PATCH: the option group doesn't keep its handler")

    // The row class: the one the builder makes that describes itself as an option item with a substitution.
    val row = builders.getValue(body[call].call!!.definingClass).flatMap { it.instructions() }
        .filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.type }.distinct()
        .filter { type -> classDefByOrNull(type)?.methods?.any { it.name == "toString" && ROW_TEXT in it.strings() && ROW_SUBSTITUTION in it.strings() } == true }
        .one("$PATCH: board menu row")
    val rowClass = classDefByOrNull(row)!!
    val rowInit = rowClass.methods.filter { it.name == "<init>" }.one("$PATCH: board menu row constructor")
    if (rowInit.parameterTypes.any { it.wide() } || rowInit.parameterTypes.size > 14) {
        throw PatchException("$PATCH: the board menu row's constructor takes ${rowInit.parameterTypes}")
    }
    val rowStores = rowInit.stores()
    fun parameterOf(field: FieldReference, what: String): Int = rowStores.filter { (_, fields) ->
        fields.any { it.name == field.name && it.type == field.type }
    }.keys.toList().one("$PATCH: board menu row $what parameter")
    val indexField = rowClass.methods.singleOrNull { it.name == "getIndex" && it.parameterTypes.isEmpty() && it.returnType == "I" }
        ?.instructions()?.singleOrNull { it.opcode == Opcode.IGET }?.field?.takeIf { it.definingClass == row && it.type == "I" }
        ?: throw PatchException("$PATCH: the board menu row has no index getter")
    val index = parameterOf(indexField, "index")
    val title = rowStores.filter { (at, fields) ->
        at != index && rowInit.parameterTypes[at].toString() == "I" && fields.any { it.type == "I" }
    }.keys.toList().one("$PATCH: board menu row title parameter")
    val described = rowClass.methods.single { it.name == "toString" && ROW_TEXT in it.strings() }.instructions()
    val named = described.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ROW_SUBSTITUTION }
    val textField = described.drop(named + 1).firstOrNull { it.opcode == Opcode.IGET_OBJECT }?.field
        ?.takeIf { it.definingClass == row && it.type == STRING }
        ?: throw PatchException("$PATCH: the board menu row doesn't describe its substitution")
    val text = parameterOf(textField, "substitution")
    if (setOf(title, index, text).size != 3) throw PatchException("$PATCH: the board menu row's title, index and text share a parameter")
    // Its title's text size: the one enum field it describes after naming its text variant, before
    // its next name. Optional: without it a row of ours keeps the default size.
    val varied = described.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == ROW_VARIANT }
    val variantField = if (varied < 0) null else described.drop(varied + 1)
        .takeWhile { ((it as? ReferenceInstruction)?.reference as? StringReference) == null }
        .filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.field }
        .filter { it.definingClass == row && classDefByOrNull(it.type)?.superclass == "Ljava/lang/Enum;" }
        .distinctBy { it.name }.singleOrNull()
    val variant = variantField?.let { field ->
        rowStores.filter { (_, fields) -> fields.any { it.name == field.name && it.type == field.type } }.keys.singleOrNull()
    }?.takeIf { it !in setOf(title, index, text) }

    val titleResource = titles.one("$PATCH: Pinterest's $PLAIN_TEXT string")

    // Pinterest's own way of closing the open sheet: a static helper posting a new dismiss event,
    // the ModalContainer event with a constructor taking nothing and one taking a flag.
    val container = classDefByOrNull(MODAL_CONTAINER) ?: throw PatchException("$PATCH: no $MODAL_CONTAINER")
    val event = container.methods.filter { it.parameterTypes.size == 1 && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .map { it.parameterTypes[0].toString() }.distinct().filter { type ->
            val constructors = classDefByOrNull(type)?.methods?.filter { it.name == "<init>" }.orEmpty()
            constructors.any { it.parameterTypes.isEmpty() } && constructors.any { it.parameterTypes.map(CharSequence::toString) == listOf("Z") }
        }.one("$PATCH: sheet dismiss event")
    val dismiss = posts.filter { it.postsNew(event) }.one("$PATCH: sheet dismiss helper")
    val bus = dismiss.parameterTypes[0].toString()
    val events = presenter.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == bus }
        .one("$PATCH: board screen event manager")
    val pages = handlers.mapNotNull { pageMenu(it, carried, group, bus, builders) }
    if (pages.isEmpty()) throw PatchException("$PATCH: nothing builds the board page's menu from its event's board")

    // The board the screen shows: the one id field the presenter puts under the board id extra.
    val boardId = presenter.methods.filter { BOARD_ID_EXTRA in it.strings() }.flatMap { owner ->
        owner.instructions().filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.field }
            .filter { it.definingClass == presenter.type && it.type == STRING }
    }.distinctBy { it.name }.one("$PATCH: board id field")

    val publicFields = listOfNotNull(label, items, handler, boardId, variantField.takeIf { variant != null }).map { it.definingClass to it.name } +
        listOf(titleResource, events).map { it.definingClass to it.name }
    for ((owner, name) in publicFields) {
        val declared = classDefByOrNull(owner)
        val field = declared?.fields?.singleOrNull { it.name == name }
        if (declared == null || field == null || !AccessFlags.PUBLIC.isSet(declared.accessFlags) || !AccessFlags.PUBLIC.isSet(field.accessFlags)) {
            throw PatchException("$PATCH: $owner->$name isn't public")
        }
    }
    for (callee in listOf(groupInit, rowInit, dismiss)) {
        val declared = classDefByOrNull(callee.definingClass)
        if (declared == null || !AccessFlags.PUBLIC.isSet(declared.accessFlags) || !AccessFlags.PUBLIC.isSet(callee.accessFlags)) {
            throw PatchException("$PATCH: ${callee.smali()} isn't public")
        }
    }
    if (!AccessFlags.PUBLIC.isSet(presenter.accessFlags)) throw PatchException("$PATCH: ${presenter.type} isn't public")
    if (classDefByOrNull(bus)?.let { AccessFlags.PUBLIC.isSet(it.accessFlags) } != true) throw PatchException("$PATCH: $bus isn't public")

    return BoardMenu(
        presenter.type, method, insert, menu, self, group, groupInit, label, items, handler,
        row, rowInit, title, index, text, variant, variantField.takeIf { variant != null }, titleResource, boardId, events, dismiss, bus,
        pages,
    )
}

/**
 * The board page menu [method] builds, when it reads the event's board ([carried]) and builds a
 * board menu answering [group]; null for a handler doing anything else. Throws when it does both
 * but not in the shape the hooks need: the board read once, the menu built once and kept, and the
 * handler's own event bus, of type [bus], still in the register it was read into once the menu is.
 */
private fun pageMenu(
    method: Method,
    carried: Field,
    group: String,
    bus: String,
    builders: MutableMap<String, List<Method>>,
): BoardPageMenu? {
    val body = method.instructions()
    val reads = body.indices.filter { at ->
        val field = body[at].field
        body[at].opcode == Opcode.IGET_OBJECT && field != null && field.definingClass == carried.definingClass &&
            field.name == carried.name && field.type == carried.type
    }
    val calls = body.indices.filter { at ->
        val call = body[at].call
        (body[at].opcode == Opcode.INVOKE_STATIC || body[at].opcode == Opcode.INVOKE_STATIC_RANGE) && call != null &&
            call.returnType == group && call.startsWithOptions() &&
            builders.getOrPut(call.definingClass) { boardBuilders(call.definingClass, group) }.isNotEmpty()
    }
    if (reads.isEmpty() || calls.isEmpty()) return null
    val what = "$PATCH: board page menu in ${method.definingClass}->${method.name}"
    val read = reads.one("$what: board read")
    val call = calls.one("$what: board menu build")
    val kept = body.getOrNull(call + 1)
    if (read > call || kept?.opcode != Opcode.MOVE_RESULT_OBJECT || call + 2 >= body.size) {
        throw PatchException("$what: the menu isn't built from the board and kept")
    }
    val menu = (kept as OneRegisterInstruction).registerA
    val busRead = body.indices.filter { at ->
        val field = body[at].field
        at < call && body[at].opcode == Opcode.IGET_OBJECT && field != null && field.definingClass == method.definingClass && field.type == bus
    }.one("$what: event bus")
    val events = (body[busRead] as TwoRegisterInstruction).registerA
    if (menu > 15 || events > 15 || menu == events) {
        throw PatchException("$what: the menu (v$menu) and the event bus (v$events) aren't both in a call's reach")
    }
    method.requireHeld(what, busRead, call + 2)
    return BoardPageMenu(method, read + 1, (body[read] as TwoRegisterInstruction).registerA, call + 2, menu, events)
}

/**
 * Throws naming [what] unless every path to instruction [at] carries, in its register, the value
 * instruction [write] put there: no other write to it, and no way around [write], reaches [at].
 */
private fun Method.requireHeld(what: String, write: Int, at: Int) {
    val flow = ControlFlow.of(this)
    val register = (flow.instructions[write] as OneRegisterInstruction).registerA
    val previous = Array(flow.instructions.size) { mutableListOf<Int>() }
    flow.instructions.indices.forEach { from -> (flow.normal[from] + flow.exceptional[from]).forEach { previous[it] += from } }
    val pending = ArrayDeque(previous[at])
    val seen = mutableSetOf<Int>()
    while (pending.isNotEmpty()) {
        val index = pending.removeFirst()
        if (!seen.add(index) || index == write) continue
        if (index == 0 || writesRegister(flow.instructions[index], register)) {
            throw PatchException("$what: v$register no longer holds the event bus at instruction $at")
        }
        pending.addAll(previous[index])
    }
    if (write !in seen) throw PatchException("$what: the event bus never reaches instruction $at")
}

private fun MethodReference.startsWithOptions() =
    parameterTypes.size >= 2 && parameterTypes[0].toString() == LIST && parameterTypes[1].toString() == FUNCTION1

/**
 * Where [owner] builds a board menu: each instance method taking nothing that makes a static call
 * into a class that also lists the board's options, answering an option group ([group]) for a list
 * of options and a handler, with the call's index. [builders] caches each callee class's builders.
 */
private fun menuBuilds(
    owner: ClassDef,
    group: String,
    builders: MutableMap<String, List<Method>>,
): List<Pair<Method, Int>> = owner.methods.filter { method ->
    !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.isEmpty() && method.returnType == "V" &&
        method.implementation != null
}.flatMap { method ->
    method.instructions().withIndex().filter { (_, instruction) ->
        val call = instruction.call
        (instruction.opcode == Opcode.INVOKE_STATIC || instruction.opcode == Opcode.INVOKE_STATIC_RANGE) && call != null &&
            call.returnType == group && call.startsWithOptions() &&
            builders.getOrPut(call.definingClass) { boardBuilders(call.definingClass, group) }.isNotEmpty()
    }.map { method to it.index }
}

/** The static methods of [type] that build an option group from the board's options. */
private fun boardBuilders(type: String, group: String): List<Method> {
    val owner = classDefByOrNull(type) ?: return emptyList()
    val options = mutableMapOf<String, Boolean>()
    return owner.methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == group && method.startsWithOptions() &&
            method.instructions().any { instruction ->
                val field = instruction.field
                instruction.opcode == Opcode.SGET_OBJECT && field != null && field.type == field.definingClass &&
                    options.getOrPut(field.definingClass) { isBoardOptions(field.definingClass) }
            }
    }
}

/** True for an enum with a constant for every one of [BOARD_OPTIONS]. */
private fun isBoardOptions(type: String): Boolean {
    val owner = classDefByOrNull(type) ?: return false
    if (owner.superclass != "Ljava/lang/Enum;") return false
    return owner.fields.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == type }.map { it.name }.containsAll(BOARD_OPTIONS)
}

/**
 * For a constructor taking only one-register values: each parameter, by its index, and the fields of
 * its own class it's stored in, read straight from the parameter's register.
 */
private fun Method.stores(): Map<Int, List<FieldReference>> {
    val self = localRegisterCount()
    val stored = mutableMapOf<Int, MutableList<FieldReference>>()
    for (instruction in instructions()) {
        if (instruction.opcode != Opcode.IPUT && instruction.opcode != Opcode.IPUT_OBJECT) continue
        val field = instruction.field ?: continue
        val put = instruction as TwoRegisterInstruction
        val at = put.registerA - self - 1
        if (put.registerB != self || field.definingClass != definingClass || at !in parameterTypes.indices) continue
        stored.getOrPut(at) { mutableListOf() } += field
    }
    return stored
}

/**
 * True for `static void m(Bus bus) { bus.post(new [event]()); }`, Pinterest's helper for closing the
 * sheet on top.
 */
private fun Method.postsNew(event: String): Boolean {
    val code = instructions()
    if (code.size != 4) return false
    val (create, init, post, done) = code
    val held = (create as? OneRegisterInstruction)?.registerA ?: return false
    val bus = implementation!!.registerCount - 1
    val made = init.call
    val posted = post.call
    return create.opcode == Opcode.NEW_INSTANCE && create.type == event &&
        init.opcode == Opcode.INVOKE_DIRECT && made != null && made.definingClass == event && made.name == "<init>" &&
        made.parameterTypes.isEmpty() && (init as FiveRegisterInstruction).registerCount == 1 && init.registerC == held &&
        post.opcode == Opcode.INVOKE_VIRTUAL && posted != null && posted.definingClass == parameterTypes[0].toString() &&
        posted.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;") && posted.returnType == "V" &&
        (post as FiveRegisterInstruction).registerCount == 2 && post.registerC == bus && post.registerD == held &&
        done.opcode == Opcode.RETURN_VOID
}
