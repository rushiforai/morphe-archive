/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.savedownloads

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.patches.telegram.misc.messagemenu.SharedMediaLists
import app.morphe.patches.telegram.misc.messagemenu.resolveSharedMediaLists
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val FILE_TYPES = "$EXTENSION_PACKAGE/misc/FileTypes;"
private const val TYPES_OBJECT = "Ljava/lang/Object;"
private const val TYPES_STRING = "Ljava/lang/String;"
private const val TYPES_LIST = "Ljava/util/ArrayList;"
private const val TYPES_LIST_SIZE = "$TYPES_LIST->size()I"
private const val TYPES_VIEW = "Landroid/view/View;"
private const val TYPES_SEARCH_FIELD = "getSearchField"

/** The calls the patch places, each with its descriptor. */
internal object FileTypeHooks {
    const val HEIGHT = "$FILE_TYPES->height(${TYPES_OBJECT}I)I"
    const val ROWS = "$FILE_TYPES->rows($TYPES_OBJECT)I"
    const val PLACE = "$FILE_TYPES->place(${TYPES_OBJECT}I)I"
    const val LOADED = "$FILE_TYPES->loaded($TYPES_OBJECT${TYPES_OBJECT}I)I"
    const val SHOWN = "$FILE_TYPES->shown($TYPES_OBJECT$TYPES_OBJECT)I"
    const val LEAVING = "$FILE_TYPES->leaving(${TYPES_OBJECT}I)V"
    const val RESTORED = "$FILE_TYPES->restored(${TYPES_OBJECT}II)I"
    const val FOUND = "$FILE_TYPES->found($TYPES_OBJECT)I"
    const val FOUND_AT = "$FILE_TYPES->foundAt(${TYPES_OBJECT}I)I"
}

/** Every entry the patch calls and every stub it writes, as this build of the extension declares them. */
internal fun BytecodePatchContext.requireFileTypesRuntime() {
    val one = listOf(TYPES_OBJECT)
    val tab = listOf(TYPES_OBJECT, "I")
    for ((name, parameters, result) in listOf(
        Triple("height", tab, "I"), Triple("rows", one, "I"), Triple("place", tab, "I"),
        Triple("loaded", listOf(TYPES_OBJECT, TYPES_OBJECT, "I"), "I"), Triple("shown", listOf(TYPES_OBJECT, TYPES_OBJECT), "I"),
        Triple("leaving", tab, "V"), Triple("restored", listOf(TYPES_OBJECT, "I", "I"), "I"), Triple("found", one, "I"),
        Triple("foundAt", tab, "I"),
        Triple("listTab", one, "I"), Triple("listLayout", one, TYPES_OBJECT), Triple("messages", tab, TYPES_LIST),
        Triple("start", tab, "I"), Triple("more", tab, "Z"), Triple("document", one, TYPES_OBJECT), Triple("fileName", one, TYPES_STRING),
        Triple("mime", one, TYPES_STRING), Triple("pages", one, "[$TYPES_OBJECT"), Triple("pageTab", one, "I"),
        Triple("pageList", one, TYPES_VIEW), Triple("pageEmpty", one, TYPES_VIEW), Triple("stopLoading", one, "V"),
        Triple("notifyList", one, "V"), Triple("scrollToTop", one, "V"), Triple("switchMode", one, "V"), Triple("finding", one, "Z"),
        Triple("setFinding", listOf(TYPES_OBJECT, "I", "I"), "V"), Triple("headerSearch", one, TYPES_VIEW),
        Triple("searches", one, "[$TYPES_OBJECT"), Triple("resultsTab", one, "I"), Triple("resultsLayout", one, TYPES_OBJECT),
        Triple("localResults", one, TYPES_LIST), Triple("serverResults", one, TYPES_LIST), Triple("resultsPending", one, "I"),
        Triple("runSearch", listOf(TYPES_OBJECT, TYPES_STRING), "V"),
    )) {
        controlHook(FILE_TYPES, name, parameters, result)
    }
}

/** One of Telegram's methods and the lines that go into it. */
internal class FileTypesEdit(val method: MutableMethod, val edit: MutableMethod.() -> Unit)

/**
 * Where Shared media's Files tab takes the row of types and the search box, or [missing], why this
 * build's can't: Telegram's [edits] and the [stubs] that read its screen.
 */
internal class FileTypesSites(
    val missing: String?,
    private val edits: List<FileTypesEdit> = emptyList(),
    private val stubs: List<FileIconStub> = emptyList(),
) {
    /** Everything on copies, the stubs through Android's verifier rules too, so a problem refuses before the app is touched. */
    fun rehearse(context: BytecodePatchContext) {
        for (edit in edits) edit.edit(MutableMethod(ImmutableMethod.of(edit.method)))
        for (stub in stubs) context.writeStub(FILE_TYPES, stub.name, stub.registers, stub.smali, install = false)
    }

    fun apply(context: BytecodePatchContext) {
        for (stub in stubs) context.writeStub(FILE_TYPES, stub.name, stub.registers, stub.smali)
        for (edit in edits) edit.edit(edit.method)
    }
}

internal fun BytecodePatchContext.resolveFileTypes(): FileTypesSites = try {
    fileTypes().also { it.rehearse(this) }
} catch (refused: PatchException) {
    FileTypesSites(refused.message ?: "Shared media's file list can't be read")
} catch (failed: RuntimeException) {
    FileTypesSites("Shared media's file list doesn't compile (${failed.javaClass.simpleName}: ${failed.message})")
}

private fun Method.typesInstance() = AccessFlags.PUBLIC.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags)

private fun Instruction.typesVirtualCall() = opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE

private fun Instruction.typesWrites(register: Int) = opcode.setsRegister() &&
    namedRegisters().firstOrNull().let { it == register || opcode.setsWideRegister() && it != null && it + 1 == register }

private fun FieldReference.typesText() = "$definingClass->$name:$type"

/** Whether the start of the method is free for lines of our own: a local to work in and nothing jumping back to it. */
private fun Method.requireFreeStart(what: String, locals: Int = 1) {
    controlShape(controlBody().isNotEmpty() && localRegisterCount() >= locals, "$what has no room at its start")
    val flow = typesFlow(what)
    controlShape(flow.normal.none { 0 in it } && flow.exceptional.none { 0 in it }, "something jumps back to the start of $what")
}

private fun Method.typesFlow(what: String): ControlFlow = try {
    ControlFlow.of(this)
} catch (failed: IllegalArgumentException) {
    throw PatchException("$what can't be read (${failed.message})")
}

/** [smali] at the start, going on with Telegram's own first line at the label hush_stock. */
private fun MutableMethod.typesAtStart(smali: String) =
    addInstructionsWithLabels(0, smali, ExternalLabel("hush_stock", getInstruction(0)))

/** Answers with [hook]'s count unless it says -1. */
private fun MutableMethod.typesCount(hook: String) = typesAtStart("""
    invoke-static { p0 }, $hook
    move-result v0
    if-ltz v0, :hush_stock
    return v0
""")

/** Puts [hook]'s place in the list in place of the row in p[position]. */
private fun MutableMethod.typesPlace(hook: String, position: Int) = addInstructions(0, """
    invoke-static { p0, p$position }, $hook
    move-result p$position
""")

/**
 * Shared media keeps two pages, the tab on screen and the one that slides in, and one adapter per
 * tab. The adapter for files, voice messages and music is the class with three copies on the
 * layout that knows its tab by a byte, and the one for their search results is the other class like
 * it, which also has the search itself, (String, boolean).
 *
 * The row needs room over the list, which the layout already keeps for its strip of story albums
 * and gives through one (int)int method that asks that strip how far it's out. The list then shows
 * its adapter's rows, so its count and the places its rows are asked for go through the extension.
 * The scroll check (page, list, layout manager) loads the next page of a tab once the last row on
 * screen comes near the number it has loaded, so that number becomes the matches. Setting a page up
 * for its tab is the one (boolean) method that reads the header's search field, and it asks another
 * method, (page, boolean), whether the date scroller shows.
 */
private fun BytecodePatchContext.fileTypes(): FileTypesSites {
    val lists = resolveSharedMediaLists()
    val layout = lists.layout
    val layoutClass = tgMutableClassDefBy(layout)
    val page = lists.pagesField.substringAfterLast(':').removePrefix("[")
    val data = lists.dataField.substringAfterLast(':').removePrefix("[")
    val held = TypesFields(this)

    // The scroll check, and the count of loaded files it compares the last visible row with.
    val paging = layoutClass.methods.filter { m ->
        m.typesInstance() && m.parameterTypes.size == 3 && m.parameterTypes[0].toString() == page && m.origReturnType == "V" &&
            m.controlBody().any { it.call()?.let { c -> c.definingClass == data && c.parameterTypes.isEmpty() && c.returnType == "I" } == true }
    }.controlSingle("shared media's scroll check")
    val manager = paging.parameterTypes[2].toString()
    val pagingBody = paging.controlBody()
    val counted = (0..pagingBody.size - 8).filter { i ->
        val shape = pagingBody.subList(i, i + 7)
        shape[0].typesVirtualCall() && shape[0].call()!!.let { it.definingClass == data && it.parameterTypes.isEmpty() && it.returnType == "I" } &&
            shape[1].opcode == Opcode.MOVE_RESULT && shape[2].opcode == Opcode.AGET_OBJECT &&
            shape[3].opcode == Opcode.IGET_OBJECT && shape[3].controlField()?.let { it.definingClass == data && it.origType == TYPES_LIST } == true &&
            shape[4].typesVirtualCall() && shape[4].controlRef() == TYPES_LIST_SIZE && shape[5].opcode == Opcode.MOVE_RESULT &&
            shape[6].opcode == Opcode.ADD_INT_2ADDR &&
            shape[6].namedRegisters() == listOf(shape[1].namedRegisters()[0], shape[5].namedRegisters()[0])
    }.controlSingle("shared media's count of loaded files")
    val startGetter = pagingBody[counted].call()!!
    val live = pagingBody[counted + 3].controlField()!!.typesText()
    val total = pagingBody[counted + 1].namedRegisters()[0]
    val site = counted + 7
    val pageTabs = pagingBody.filter { it.opcode == Opcode.IGET && it.controlField()?.let { f -> f.definingClass == page && f.type == "I" } == true }
        .map { it.controlField()!!.typesText() }.distinct()
    val pageTab = held.of(pageTabs.controlSingle("a shared media page's tab"), "a shared media page's tab")
    val dataRead = (counted - 1 downTo 0).firstOrNull { pagingBody[it].opcode == Opcode.IGET_OBJECT && pagingBody[it].controlField()?.typesText() == lists.dataField }
    val tabRead = (counted - 1 downTo 0).firstOrNull { pagingBody[it].opcode == Opcode.IGET && pagingBody[it].controlField()?.typesText() == pageTab }
    controlShape(dataRead != null && tabRead != null, "shared media's scroll check no longer reads its tab's list")
    val self = pagingBody[dataRead!!].namedRegisters()[1]
    val shownPage = pagingBody[tabRead!!].namedRegisters()[1]
    controlShape((minOf(dataRead, tabRead) until site).none { pagingBody[it].typesWrites(self) || pagingBody[it].typesWrites(shownPage) } &&
        total != self && total != shownPage && listOf(self, shownPage, total).all { it <= 15 },
        "shared media's scroll check moved its page")
    val pagingFlow = paging.typesFlow("shared media's scroll check")
    controlShape(pagingFlow.normal.withIndex().none { (from, to) -> from != site - 1 && site in to } && pagingFlow.exceptional.none { site in it },
        "something jumps past shared media's count of loaded files")
    val count = pagingBody.mapNotNull { it.call() }.filter { it.definingClass == lists.adapter && it.parameterTypes.isEmpty() && it.returnType == "I" }
        .map { it.name }.distinct().controlSingle("a list's row count")

    // The adapters: three of each kind on the layout, told apart by the search.
    val kinds = layoutClass.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type.startsWith("L") }.groupBy { it.type }
        .filterValues { it.size == 3 }.mapNotNull { (type, fields) ->
            val owner = tgClassDefByOrNull(type) ?: return@mapNotNull null
            if (!extendsType(owner, lists.adapter) || owner.typesOwn("B").size != 1 || owner.typesOwn(layout).size != 1) null else owner to fields
        }
    fun ClassDef.searches() = methods.filter { it.typesInstance() && it.origParameterTypes == listOf(TYPES_STRING, "Z") && it.origReturnType == "V" }
    val files = tgMutableClassDefBy(kinds.filter { (owner, _) -> owner.searches().isEmpty() }.controlSingle("shared media's file adapter").first.type)
    val (resultsOwner, resultsFields) = kinds.filter { (owner, _) -> owner.searches().isNotEmpty() }.controlSingle("shared media's search adapter")
    val results = tgMutableClassDefBy(resultsOwner.type)
    for (adapter in listOf(files, results)) controlShape(AccessFlags.PUBLIC.isSet(adapter.accessFlags), "shared media's adapters are inaccessible")
    fun ClassDef.own(type: String, what: String) = held.of("${this.type}->${typesOwn(type).single().name}:$type", what)
    val listTab = files.own("B", "a file adapter's tab")
    val listLayout = files.own(layout, "a file adapter's layout")
    val resultsTab = results.own("B", "a search adapter's tab")
    val resultsLayout = results.own(layout, "a search adapter's layout")

    val listCount = files.methods.filter { it.typesInstance() && it.name == count && it.parameterTypes.isEmpty() && it.returnType == "I" }
        .controlSingle("the file list's row count")
    val listKind = files.methods.filter { it.typesInstance() && it.origParameterTypes == listOf("I") && it.origReturnType == "I" }
        .controlSingle("the file list's row kind")
    val listBind = files.methods.filter { m ->
        m.typesInstance() && m.parameterTypes.size == 2 && m.parameterTypes[0].startsWith("L") && m.origParameterTypes[1] == "I" && m.origReturnType == "V" &&
            m.controlBody().any { it.controlField()?.typesText() == live }
    }.controlSingle("the file list's row binding")
    controlShape(listCount.controlBody().any { it.call()?.toString() == lists.messages }, "the file list no longer counts its tab's messages")

    // The search: its results, what's still out, and the page's loading animation.
    val search = results.searches().controlSingle("shared media's search")
    val searchBody = search.controlBody()
    val foundCount = results.methods.filter { it.typesInstance() && it.name == count && it.parameterTypes.isEmpty() && it.returnType == "I" }
        .controlSingle("the search results' row count")
    val foundItem = results.methods.filter { it.typesInstance() && it.origParameterTypes == listOf("I") && it.origReturnType == MESSAGE_OBJECT }
        .controlSingle("the search results' messages")
    val found = foundItem.controlBody().filter { it.opcode == Opcode.IGET_OBJECT && it.controlField()?.definingClass == results.type }
        .map { it.controlField()!!.typesText() }.distinct()
    controlShape(found.size == 2 && found.all { it.endsWith(":$TYPES_LIST") }, "shared media's search no longer has two lists of results")
    val local = held.of(found[0], "the search's local results")
    val server = held.of(found[1], "the search's server results")
    val pendings = (0..searchBody.size - 3).filter { i ->
        searchBody[i].opcode == Opcode.IGET && searchBody[i + 1].opcode == Opcode.SUB_INT_2ADDR && searchBody[i + 2].opcode == Opcode.IPUT &&
            searchBody[i].controlField().toString() == searchBody[i + 2].controlField().toString() &&
            searchBody[i].controlField()!!.definingClass == results.type
    }.map { searchBody[it].controlField()!!.typesText() }.distinct()
    val pending = held.of(pendings.controlSingle("the search's open requests"), "the search's open requests")
    val progress = (0 until searchBody.size - 1).filter { i ->
        searchBody[i].opcode == Opcode.IGET_OBJECT && searchBody[i].controlField()?.definingClass == page && searchBody[i + 1].typesVirtualCall() &&
            searchBody[i + 1].call()!!.let { it.origParameterTypes == listOf("Z", "Z") && it.origReturnType == "V" } &&
            searchBody[i + 1].namedRegisters().first() == searchBody[i].namedRegisters().first()
    }.controlSingle("shared media's loading animation")
    val empty = held.of(searchBody[progress].controlField()!!.typesText(), "a shared media page's empty view")
    val animate = searchBody[progress + 1].call()!!

    // Setting a page up for its tab, and the two flags that say a search is on.
    val switching = layoutClass.methods.filter { m ->
        m.typesInstance() && m.origParameterTypes == listOf("Z") && m.origReturnType == "V" && m.controlBody().any { it.call()?.origName == TYPES_SEARCH_FIELD }
    }.controlSingle("shared media's tab setup")
    val switchBody = switching.controlBody()
    val flags = switchBody.filter { it.opcode == Opcode.IGET_BOOLEAN && it.controlField()?.definingClass == layout }.map { it.controlField()!!.typesText() }.distinct()
    controlShape(flags.size >= 2, "shared media's tab setup no longer asks about a search")
    val pagingFlags = pagingBody.take(counted).filter { it.opcode == Opcode.IGET_BOOLEAN && it.controlField()?.definingClass == layout }.map { it.controlField()!!.typesText() }
    controlShape(pagingFlags.windowed(2).any { it == flags.take(2) }, "shared media's search flags changed")
    val open = held.of(flags[0], "shared media's open search")
    val typed = held.of(flags[1], "shared media's typed search")

    // The header's search field, read where its getter does so nothing makes one early.
    val fieldAt = switchBody.indexOfFirst { it.call()?.origName == TYPES_SEARCH_FIELD }
    val fieldCall = switchBody[fieldAt].call()!!
    val button = switchBody[fieldAt].namedRegisters().first()
    val itemRead = switchBody.take(fieldAt).lastOrNull { it.typesWrites(button) }
    controlShape(itemRead != null && itemRead.opcode == Opcode.IGET_OBJECT && itemRead.controlField()?.let { it.definingClass == layout && it.type == fieldCall.definingClass } == true,
        "shared media's search button changed")
    val item = held.of(itemRead!!.controlField()!!.typesText(), "shared media's search button")
    val fieldGetter = tgClassDefByOrNull(fieldCall.definingClass)?.methods?.singleOrNull { it.name == fieldCall.name && it.parameterTypes.isEmpty() }
    val fieldRead = fieldGetter?.controlBody()?.lastOrNull { it.opcode == Opcode.IGET_OBJECT }?.controlField()
    controlShape(fieldRead != null && fieldRead.definingClass == fieldCall.definingClass, "the header's search field changed")
    val searchField = held.of(fieldRead!!.typesText(), "the header's search field")

    // The date scroller's own switch on the page, and the list it belongs to.
    val scroller = layoutClass.methods.filter { m ->
        m.typesInstance() && m.parameterTypes.map { it.toString() } == listOf(page, "Z") && m.origReturnType == "V" &&
            m.controlBody().any { it.call()?.origName == "getFastScroll" }
    }.controlSingle("shared media's date scroller")
    val scrollerBody = scroller.controlBody()
    val dates = held.of(scrollerBody.filter { it.opcode == Opcode.IGET_BOOLEAN && it.controlField()?.definingClass == page }
        .map { it.controlField()!!.typesText() }.distinct().controlSingle("a page's date scroller"), "a page's date scroller")
    val listRead = (1 until scrollerBody.size).firstOrNull { scrollerBody[it].call()?.origName == "getFastScroll" }?.let { scrollerBody[it - 1] }
    controlShape(listRead != null && listRead.opcode == Opcode.IGET_OBJECT && listRead.controlField()?.definingClass == page, "a page's list changed")
    val list = held.of(listRead!!.controlField()!!.typesText(), "a page's list")

    // The room over a list, and the messages put back in place once new ones came in.
    val room = layoutClass.methods.filter { m ->
        m.typesInstance() && m.origParameterTypes == listOf("I") && m.origReturnType == "I" && m.controlBody().any { it.call()?.origName == "getVisibilityFactor" }
    }.controlSingle("shared media's room over a list")
    fun Instruction.scrolls() = typesVirtualCall() && call()!!.let { it.definingClass == manager && it.origParameterTypes == listOf("I", "I") && it.origReturnType == "V" }
    val restore = layoutClass.methods.filter { m ->
        m.typesInstance() && m.parameterTypes.isEmpty() && m.origReturnType == "V" && m.controlBody().any { it.scrolls() } &&
            m.controlBody().any { it.controlField()?.typesText() == lists.dataField } && m.controlBody().any { it.call()?.origName == "getLayoutManager" }
    }.controlSingle("shared media's scroll restoring")
    val restoreBody = restore.controlBody()
    val scroll = restoreBody.indexOfFirst { it.scrolls() }
    val scrollTo = restoreBody[scroll].call()!!
    val (_, row, _) = restoreBody[scroll].namedRegisters()
    val managerRead = (scroll - 1 downTo 0).firstOrNull { restoreBody[it].call()?.origName == "getLayoutManager" }
    controlShape(managerRead != null && restoreBody[managerRead + 1].opcode == Opcode.MOVE_RESULT_OBJECT && restoreBody[managerRead + 2].opcode == Opcode.CHECK_CAST &&
        restoreBody[managerRead + 3].opcode == Opcode.AGET_OBJECT, "shared media's scroll restoring changed")
    val getManager = restoreBody[managerRead!!].call()!!
    val index = restoreBody[managerRead + 3].namedRegisters()[2]
    val restoreSelf = restore.localRegisterCount()
    val restoreFlow = restore.typesFlow("shared media's scroll restoring")
    controlShape(restoreFlow.normal.withIndex().none { (from, to) -> from != scroll - 1 && scroll in to } && restoreFlow.exceptional.none { scroll in it } &&
        (managerRead + 3 until scroll).none { restoreBody[it].typesWrites(index) } && restoreBody.none { it.typesWrites(restoreSelf) } &&
        listOf(restoreSelf, index, row).let { it.distinct().size == 3 && it.all { r -> r <= 15 } },
        "shared media's scroll restoring moved its page")

    room.requireFreeStart("shared media's room over a list")
    listCount.requireFreeStart("the file list's row count")
    foundCount.requireFreeStart("the search results' row count")
    scroller.requireFreeStart("shared media's date scroller")
    listKind.requireFreeStart("the file list's row kind", 0)
    listBind.requireFreeStart("the file list's row binding", 0)
    foundItem.requireFreeStart("the search results' messages", 0)
    switching.requireFreeStart("shared media's tab setup", 0)
    for (method in listOf(room, listCount, foundCount, scroller, listKind, listBind, foundItem)) {
        controlShape(method.implementation!!.registerCount <= 16, "${method.name} grew past the registers its hook can name")
    }
    val ended = held.of("$data->${tgClassDefByOrNull(data)!!.typesOwn("[Z").controlSingle("a tab's end marks").name}:[Z", "a tab's end marks")
    for (reference in listOf<MethodReference>(startGetter, search, animate, switching, getManager, scrollTo)) requireReachable(reference.toString(), false)
    for (reference in listOf(GET_DOCUMENT, ICONS_MIME)) requireReachable(reference, false)
    requireReachable(DOCUMENT_NAME, true)

    val edits = listOf(
        FileTypesEdit(room) {
            typesAtStart("""
                invoke-static { p0, p1 }, ${FileTypeHooks.HEIGHT}
                move-result v0
                if-lez v0, :hush_stock
                return v0
            """)
        },
        FileTypesEdit(listCount) { typesCount(FileTypeHooks.ROWS) },
        FileTypesEdit(listKind) { typesPlace(FileTypeHooks.PLACE, 1) },
        FileTypesEdit(listBind) { typesPlace(FileTypeHooks.PLACE, 2) },
        FileTypesEdit(foundCount) { typesCount(FileTypeHooks.FOUND) },
        FileTypesEdit(foundItem) { typesPlace(FileTypeHooks.FOUND_AT, 1) },
        FileTypesEdit(paging) {
            addInstructions(site, """
                invoke-static { v$self, v$shownPage, v$total }, ${FileTypeHooks.LOADED}
                move-result v$total
            """)
        },
        FileTypesEdit(scroller) {
            typesAtStart("""
                invoke-static { p0, p1 }, ${FileTypeHooks.SHOWN}
                move-result v0
                if-eqz v0, :hush_stock
                const/4 v0, 0x0
                iput-boolean v0, p1, $dates
            """)
        },
        FileTypesEdit(switching) { addInstructions(0, "invoke-static/range { p0 .. p1 }, ${FileTypeHooks.LEAVING}") },
        FileTypesEdit(restore) {
            addInstructions(scroll, """
                invoke-static { p0, v$index, v$row }, ${FileTypeHooks.RESTORED}
                move-result v$row
            """)
        },
    )

    val stubs = fileIconCommonStubs().filter { it.name in setOf("document", "fileName", "mime") } + listOf(
        typesNumber("listTab", files.type, "iget-byte", listTab),
        typesObject("listLayout", files.type, listLayout),
        FileIconStub("messages", 4, typesTab(lists, """
            invoke-virtual { v0 }, ${lists.messages}
            move-result-object v0
            return-object v0
        """, "return-object v0")),
        FileIconStub("start", 4, typesTab(lists, """
            invoke-virtual { v0 }, $startGetter
            move-result v0
            return v0
        """, "return v0")),
        FileIconStub("more", 5, typesTab(lists, """
            iget-object v0, v0, $ended
            const/4 v1, 0x0
            aget-boolean v1, v0, v1
            const/4 v2, 0x1
            if-eqz v1, :hush_more
            aget-boolean v1, v0, v2
            if-nez v1, :hush_none
            :hush_more
            return v2
        """, "return v0")),
        typesObject("pages", layout, lists.pagesField),
        typesNumber("pageTab", page, "iget", pageTab),
        typesObject("pageList", page, list),
        typesObject("pageEmpty", page, empty),
        FileIconStub("stopLoading", 3, """
            check-cast p0, ${animate.definingClass}
            const/4 v0, 0x0
            const/4 v1, 0x1
            invoke-virtual { p0, v0, v1 }, $animate
            return-void
        """),
        FileIconStub("notifyList", 2, lists.redraw()),
        FileIconStub("scrollToTop", 3, """
            check-cast p0, ${getManager.definingClass}
            invoke-virtual { p0 }, $getManager
            move-result-object v0
            instance-of v1, v0, $manager
            if-eqz v1, :hush_none
            check-cast v0, $manager
            const/4 v1, 0x0
            invoke-virtual { v0, v1, v1 }, $scrollTo
            :hush_none
            return-void
        """),
        FileIconStub("switchMode", 2, """
            check-cast p0, $layout
            const/4 v0, 0x0
            invoke-virtual { p0, v0 }, $switching
            return-void
        """),
        FileIconStub("finding", 2, """
            check-cast p0, $layout
            iget-boolean v0, p0, $open
            if-eqz v0, :hush_none
            iget-boolean v0, p0, $typed
            :hush_none
            return v0
        """),
        FileIconStub("setFinding", 4, """
            check-cast p0, $layout
            const/4 v0, 0x0
            if-eqz p1, :hush_open
            const/4 v0, 0x1
            :hush_open
            iput-boolean v0, p0, $open
            const/4 v0, 0x0
            if-eqz p2, :hush_typed
            const/4 v0, 0x1
            :hush_typed
            iput-boolean v0, p0, $typed
            return-void
        """),
        FileIconStub("headerSearch", 2, """
            check-cast p0, $layout
            iget-object p0, p0, $item
            const/4 v0, 0x0
            if-eqz p0, :hush_none
            iget-object v0, p0, $searchField
            :hush_none
            return-object v0
        """),
        FileIconStub("searches", 4, "check-cast p0, $layout\nconst/4 v0, 0x3\nnew-array v0, v0, [$TYPES_OBJECT\n" +
            resultsFields.withIndex().joinToString("\n") { (at, adapter) ->
                "iget-object v1, p0, ${held.of("$layout->${adapter.name}:${adapter.type}", "a search adapter")}\nconst/4 v2, 0x$at\naput-object v1, v0, v2"
            } + "\nreturn-object v0"),
        typesNumber("resultsTab", results.type, "iget-byte", resultsTab),
        typesObject("resultsLayout", results.type, resultsLayout),
        typesObject("localResults", results.type, local),
        typesObject("serverResults", results.type, server),
        typesNumber("resultsPending", results.type, "iget", pending),
        FileIconStub("runSearch", 3, """
            check-cast p0, ${results.type}
            const/4 v0, 0x1
            invoke-virtual { p0, p1, v0 }, $search
            return-void
        """),
    )
    return FileTypesSites(null, edits, stubs)
}

/** Whether [type] is [base] or comes from it. */
private fun BytecodePatchContext.extendsType(type: ClassDef, base: String): Boolean {
    var at: ClassDef? = type
    while (at != null) {
        if (at.type == base) return true
        at = at.superclass?.let { tgClassDefByOrNull(it) }
    }
    return false
}

private fun ClassDef.typesOwn(type: String): List<Field> = fields.filter { it.type == type && !AccessFlags.STATIC.isSet(it.accessFlags) }

/** Fields the stubs read, each public on a public class. */
private class TypesFields(private val context: BytecodePatchContext) {
    fun of(field: String, what: String): String {
        val owner = context.tgClassDefByOrNull(field.substringBefore("->"))
        controlShape(owner != null && AccessFlags.PUBLIC.isSet(owner.accessFlags), "$what's class is inaccessible")
        val own = owner!!.fields.filter { "${owner.type}->${it.name}:${it.type}" == field && !AccessFlags.STATIC.isSet(it.accessFlags) }.controlSingle(what)
        controlShape(AccessFlags.PUBLIC.isSet(own.accessFlags), "$what is inaccessible")
        return field
    }
}

private fun typesObject(name: String, owner: String, field: String) = FileIconStub(name, 2, """
    check-cast p0, $owner
    iget-object v0, p0, $field
    return-object v0
""")

private fun typesNumber(name: String, owner: String, read: String, field: String) = FileIconStub(name, 2, """
    check-cast p0, $owner
    $read v0, p0, $field
    return v0
""")

/** [body] with one tab's messages in v0, or [none] with 0 there when the screen has no such tab. */
private fun typesTab(lists: SharedMediaLists, body: String, none: String) = """
    check-cast p0, ${lists.layout}
    iget-object v0, p0, ${lists.dataField}
    if-eqz v0, :hush_none
    if-ltz p1, :hush_none
    array-length v1, v0
    if-ge p1, v1, :hush_none
    aget-object v0, v0, p1
    if-eqz v0, :hush_none
    $body
    :hush_none
    const/4 v0, 0x0
    $none
"""
