/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.savedownloads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.downloadspeed.LOAD_OPERATION
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

private const val RECYCLER = "Landroidx/recyclerview/widget/RecyclerView;"
private const val STRING = "Ljava/lang/String;"
private val fileTypeExtras = HashMap<String, Set<String>>()

private fun ClassDef.isSharedMedia() = listOf("getClosestTab", "getSelectedTab").all { name -> methods.any { it.origName == name && it.parameterTypes.isEmpty() } }

/**
 * The classes the file type resolver reads on [build]: Shared media with its pages, tabs, adapters
 * and search button, what its pages and lists are made of, RecyclerView with its adapter, and the
 * app's own classes over each of them.
 */
internal fun fileTypeHosts(build: File): Set<String> = synchronized(fileTypeExtras) {
    fileTypeExtras.getOrPut(build.path) {
        FixtureDex.namedBy(build) {
            val layout = FixtureDex.classesWhere(build, { dex -> dex.stringSection.any { it == "getClosestTab" } }) { it.name == "getClosestTab" }
                .single { it.isSharedMedia() }
            val fields = layout.fields.map { it.type }
            val elements = fields.filter { it.startsWith("[L") }.map { it.removePrefix("[") }.toSet()
            val adapters = fields.groupBy { it }.filterValues { it.size == 3 }.keys
            val calls = layout.methods.flatMap { it.controlBody() }.mapNotNull { it.call() }
            val buttons = calls.filter { it.origName == "getSearchField" || it.origName == "getVisibilityFactor" }.map { it.definingClass }
            val recycler = FixtureDex.classes(build, setOf(RECYCLER)).values
            val parts = FixtureDex.classes(build, elements).values.flatMap { it.fields }.map { it.type }
            val types = mutableSetOf<String>()
            var next = setOf(layout.type, RECYCLER) + elements + adapters + buttons + parts +
                recycler.flatMap { it.methods }.filter { it.origName == "getAdapter" || it.origName == "getLayoutManager" }.map { it.returnType }
            while (true) {
                val wanted = next.filter { it.startsWith("L") && it !in types && !it.startsWith("Ljava/") && (!it.startsWith("Landroid/")) }.toSet()
                if (wanted.isEmpty()) break
                types += wanted
                next = FixtureDex.classes(build, wanted).values.mapNotNull { it.superclass }.toSet()
            }
            types
        }
    }
}

/** The row of types and the search box on Shared media's Files tab, on every declared build. */
class FileTypesFixtureTest {
    private val hosts = setOf(IMAGE_LOADER, FILE_LOADER, MESSAGE_OBJECT, TL_MESSAGE, DOCUMENT, DIALOG_OBJECT, MESSAGES_CONTROLLER,
        MESSAGES_STORAGE, GALLERY_MEDIA_CONTROLLER, ANDROID_UTILITIES, LOAD_OPERATION)

    /** A build's slice with Shared media's dex name and those of its two kinds of adapter. */
    private class Slice(val context: BytecodePatchContext, val layout: String, val files: String, val results: String) {
        val types get() = listOf(layout, files, results)
    }

    private fun slice(build: File): Slice {
        val host = FixtureDex.classes(build, hosts + downloadHosts(build)).values.map(ImmutableClassDef::of)
        val layout = host.single { it.isSharedMedia() }
        val adapters = layout.fields.map { it.type }.groupBy { it }.filterValues { it.size == 3 }.keys
            .mapNotNull { type -> host.singleOrNull { it.type == type && it.fields.count { f -> f.type == "B" } == 1 && it.fields.any { f -> f.type == layout.type } } }
        val (results, files) = adapters.partition { c -> c.methods.any { it.parameterTypes.map(CharSequence::toString) == listOf(STRING, "Z") } }
        return Slice(PatchContexts.of(ExtensionDex.classes() + host), layout.type, files.single().type, results.single().type)
    }

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode
    private fun Instruction.shape() = listOf(kind(opcode), namedRegisters(), controlRef())
    private fun List<Instruction>.shapes() = filter { it.opcode != Opcode.NOP }.map { it.shape() }
    private fun MutableMethod.key() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun BytecodePatchContext.methodsOf(types: List<String>) = types.flatMap { tgMutableClassDefBy(it).methods }
        .filter { it.implementation != null }.associateBy { it.key() }

    private fun BytecodePatchContext.bodies(types: List<String>) = methodsOf(types).mapValues { (_, m) -> ImmutableMethod.of(m).controlBody() }

    private fun BytecodePatchContext.flag(name: String) = (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }
        .controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun BytecodePatchContext.stub(name: String) = tgMutableClassDefBy(FILE_TYPES).methods.single { it.origName == name }.controlBody()

    private fun Slice.method(wanted: MutableMethod.(List<Instruction>) -> Boolean) =
        context.tgMutableClassDefBy(layout).methods.single { !AccessFlags.STATIC.isSet(it.accessFlags) && it.wanted(it.controlBody()) }

    private fun Slice.room() = method { body -> origParameterTypes == listOf("I") && returnType == "I" && body.any { it.call()?.origName == "getVisibilityFactor" } }

    private fun Slice.setup() = method { body -> origParameterTypes == listOf("Z") && returnType == "V" && body.any { it.call()?.origName == "getSearchField" } }

    private fun Slice.scrollCheck() = method { body -> parameterTypes.size == 3 && returnType == "V" && body.any { it.controlRef() == "Ljava/lang/System;->currentTimeMillis()J" } &&
        body.any { it.call()?.origName == "getFastScroll" } }

    /** The instruction after the line that adds the loaded files to the ones the list starts after. */
    private fun List<Instruction>.afterCount() = (7..size).first { at ->
        this[at - 1].opcode == Opcode.ADD_INT_2ADDR && this[at - 3].controlRef() == "Ljava/util/ArrayList;->size()I" && this[at - 4].opcode == Opcode.IGET_OBJECT &&
            this[at - 5].opcode == Opcode.AGET_OBJECT && this[at - 6].opcode == Opcode.MOVE_RESULT
    }

    @Test fun `the Files tab asks the extension about its rows, its room, its paging and its search, and nothing else changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val slice = slice(build)
            val context = slice.context
            assertEquals(name, null, context.resolveFileTypes().missing)
            val stock = context.bodies(slice.types)

            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })

            val after = context.methodsOf(slice.types)
            val hooked = after.filterValues { m -> m.controlBody().any { it.controlRef()?.startsWith("$FILE_TYPES->") == true } }
            for ((key, method) in after) if (key !in hooked) assertEquals("$name: $key", stock.getValue(key).shapes(), method.controlBody().shapes())

            /** The one method of [owner] with [hook] and these parameters, whose [added] lines at [at] are the only ones that aren't Telegram's. */
            fun placed(owner: String, hook: String, parameters: Int, added: Int, at: Int = 0): Pair<List<Instruction>, List<Instruction>> {
                val (key, method) = hooked.entries.single { (_, m) -> m.definingClass == owner && m.parameterTypes.size == parameters && m.controlBody().any { it.controlRef() == hook } }
                val body = method.controlBody()
                val before = stock.getValue(key)
                assertEquals("$name: $key", hook, body[at].controlRef())
                assertEquals("$name: $key", before.shapes(), (body.take(at) + body.drop(at + added)).shapes())
                return before to body
            }

            /** Checks that [branch] goes on with Telegram's own first line. */
            fun goesOn(body: List<Instruction>, before: List<Instruction>, branch: Int, opcode: Opcode) {
                assertEquals(name, opcode, body[branch].opcode)
                val target = (body[branch] as BuilderOffsetInstruction).target.location.index
                assertEquals(name, before.shapes(), body.drop(target).shapes())
            }

            val first = { body: List<Instruction> -> body[0].namedRegisters() }
            placed(slice.layout, FileTypeHooks.HEIGHT, 1, 4).let { (before, body) ->
                // Telegram's own method is (this, tab) in its last two registers.
                assertEquals(name, listOf(1, 2), first(body))
                goesOn(body, before, 2, Opcode.IF_LEZ)
                assertEquals(name, listOf(Opcode.MOVE_RESULT, Opcode.IF_LEZ, Opcode.RETURN), body.subList(1, 4).map { it.opcode })
            }
            for ((owner, hook) in listOf(slice.files to FileTypeHooks.ROWS, slice.results to FileTypeHooks.FOUND)) {
                placed(owner, hook, 0, 4).let { (before, body) ->
                    goesOn(body, before, 2, Opcode.IF_LTZ)
                    assertEquals(name, listOf(Opcode.MOVE_RESULT, Opcode.IF_LTZ, Opcode.RETURN), body.subList(1, 4).map { it.opcode })
                }
            }
            for ((owner, hook, parameters) in listOf(Triple(slice.files, FileTypeHooks.PLACE, 1), Triple(slice.files, FileTypeHooks.PLACE, 2),
                Triple(slice.results, FileTypeHooks.FOUND_AT, 1))) {
                val (_, body) = placed(owner, hook, parameters, 2)
                // The row is the last parameter, and what comes back takes its place.
                val method = hooked.values.single { it.definingClass == owner && it.parameterTypes.size == parameters && it.controlBody().any { i -> i.controlRef() == hook } }
                val row = method.implementation!!.registerCount - 1
                assertEquals(name, "I", method.parameterTypes.last().toString())
                assertEquals(name, listOf(row - parameters, row), first(body))
                assertEquals(name, listOf(row), body[1].namedRegisters())
            }
            placed(slice.layout, FileTypeHooks.SHOWN, 2, 5).let { (before, body) ->
                goesOn(body, before, 2, Opcode.IF_EQZ)
                // The date scroller's flag on the page, the first one Telegram reads there.
                val page = first(body)[1]
                assertEquals(name, Opcode.IPUT_BOOLEAN, body[4].opcode)
                assertEquals(name, page, body[4].namedRegisters()[1])
                assertEquals(name, before.first { it.opcode == Opcode.IGET_BOOLEAN }.controlRef(), body[4].controlRef())
            }
            placed(slice.layout, FileTypeHooks.LEAVING, 1, 1)
            val site = stock.getValue(slice.scrollCheck().key()).afterCount()
            placed(slice.layout, FileTypeHooks.LOADED, 3, 2, site).let { (before, body) ->
                assertEquals(name, before[site - 1].namedRegisters()[0], body[site].namedRegisters()[2])
                assertEquals(name, listOf(before[site - 1].namedRegisters()[0]), body[site + 1].namedRegisters())
            }
            val restore = hooked.values.single { m -> m.controlBody().any { it.controlRef() == FileTypeHooks.RESTORED } }
            val scroll = restore.controlBody().indexOfFirst { it.controlRef() == FileTypeHooks.RESTORED }
            placed(slice.layout, FileTypeHooks.RESTORED, 0, 2, scroll).let { (_, body) ->
                val call = body[scroll + 2]
                assertEquals(name, listOf("I", "I"), call.call()!!.origParameterTypes)
                assertEquals(name, call.namedRegisters()[1], body[scroll].namedRegisters()[2])
                assertEquals(name, listOf(call.namedRegisters()[1]), body[scroll + 1].namedRegisters())
                // The page's list is taken by the same index the extension gets.
                assertEquals(name, body[scroll].namedRegisters()[1], body.take(scroll).last { it.opcode == Opcode.AGET_OBJECT }.namedRegisters()[2])
            }
            assertEquals(name, 10, hooked.size)

            checkStubs(name, slice)
            assertEquals(name, 1L, context.flag("fileTypes"))
            assertEquals(name, 1L, context.flag("saveDownloads"))
        }
    }

    /** The stubs read Telegram's own screen, and none of the extension's stand-ins. */
    private fun checkStubs(name: String, slice: Slice) {
        val context = slice.context
        for (stub in listOf("listTab", "listLayout", "messages", "start", "more", "document", "fileName", "mime", "pages", "pageTab", "pageList", "pageEmpty",
            "stopLoading", "notifyList", "scrollToTop", "switchMode", "finding", "setFinding", "headerSearch", "searches", "resultsTab", "resultsLayout",
            "localResults", "serverResults", "resultsPending", "runSearch")) {
            val refs = context.stub(stub).mapNotNull { it.controlRef() }
            assertTrue("$name: $stub $refs", refs.isNotEmpty() && refs.none { it.startsWith("Lapp/hushtelegram/") })
        }
        fun fields(stub: String) = context.stub(stub).mapNotNull { it.controlField() }
        for ((stub, owner) in listOf("listTab" to slice.files, "resultsTab" to slice.results)) {
            assertEquals(name, listOf(owner to "B"), fields(stub).map { it.definingClass to it.type })
        }
        for ((stub, owner) in listOf("listLayout" to slice.files, "resultsLayout" to slice.results)) {
            assertEquals(name, listOf(owner to slice.layout), fields(stub).map { it.definingClass to it.type })
        }
        val pages = fields("pages").single()
        assertEquals(name, slice.layout, pages.definingClass)
        for (stub in listOf("pageTab", "pageList", "pageEmpty")) assertEquals("$name: $stub", listOf(pages.type), fields(stub).map { "[${it.definingClass}" })
        // The local results are the list a row looks in first, and the two halves are different lists.
        val item = context.tgMutableClassDefBy(slice.results).methods.single { it.origParameterTypes == listOf("I") && it.returnType.startsWith("L") && it.controlBody().any { i -> i.controlRef() == FileTypeHooks.FOUND_AT } }
        val halves = item.controlBody().filter { it.opcode == Opcode.IGET_OBJECT }.map { it.controlRef() }.distinct()
        assertEquals(name, halves, (fields("localResults") + fields("serverResults")).map { it.toString() })
        // One search is on and typed, two flags the scroll check asks about in the same order.
        val asked = slice.scrollCheck().controlBody().filter { it.opcode == Opcode.IGET_BOOLEAN && it.controlField()!!.definingClass == slice.layout }.map { it.controlRef() }
        val flags = fields("finding").map { it.toString() }
        assertEquals(name, 2, flags.distinct().size)
        assertTrue("$name: $flags in $asked", asked.windowed(2).any { it == flags })
        assertEquals(name, flags, fields("setFinding").map { it.toString() })
        // All three search adapters, each once.
        assertEquals(name, 3, fields("searches").map { it.toString() }.distinct().size)
        assertEquals(name, setOf(slice.results), fields("searches").map { it.type }.toSet())
        // Older files are there until both halves of the chat, itself and the group it grew from, have ended.
        assertEquals(name, 2, context.stub("more").count { it.opcode == Opcode.AGET_BOOLEAN })
        assertEquals(name, listOf(DOCUMENT_NAME), context.stub("fileName").mapNotNull { it.controlRef() }.filter { "->" in it })
        assertEquals(name, slice.setup().toString(), context.stub("switchMode").mapNotNull { it.call() }.single().toString())
        // The header's search button is the one the tab setup takes its text from, and asking for its field never makes one.
        val setup = slice.setup().controlBody()
        val button = fields("headerSearch").first()
        val asks = setup.indexOfFirst { it.call()?.origName == "getSearchField" }
        assertEquals(name, setup.take(asks).last { it.opcode == Opcode.IGET_OBJECT && it.controlField()!!.type == button.type }.controlRef(), button.toString())
        assertEquals(name, emptyList<String>(), context.stub("headerSearch").mapNotNull { it.call()?.toString() })
    }

    @Test fun `a changed Shared media keeps Telegram's Files tab and Save downloaded files goes on`() {
        val build = Fixtures.declaredBuilds().first()
        val shapes = listOf<Pair<String, Slice.() -> Unit>>(
            "shared media's room over a list is missing or ambiguous" to {
                val room = room()
                room.replaceInstruction(room.controlBody().indexOfFirst { it.call()?.origName == "getVisibilityFactor" }, "nop")
            },
            "something jumps past shared media's count of loaded files" to {
                val check = scrollCheck()
                val site = check.controlBody().afterCount()
                check.addInstructionsWithLabels(0, "const/4 v0, 0x0\nif-eqz v0, :hush_skip", ExternalLabel("hush_skip", check.getInstruction(site)))
            },
            "the search results' messages is missing or ambiguous" to {
                context.tgMutableClassDefBy(results).methods.removeIf { it.origParameterTypes == listOf("I") && it.returnType.startsWith("L") }
            },
            "the file list's row count is missing or ambiguous" to {
                context.tgMutableClassDefBy(files).methods.removeIf { m ->
                    m.parameterTypes.isEmpty() && m.returnType == "I" && m.controlBody().count { it.controlRef() == "Ljava/util/ArrayList;->size()I" } > 1
                }
            },
            "something jumps back to the start of shared media's tab setup" to {
                val setup = setup()
                val end = setup.controlBody().indexOfLast { it.opcode == Opcode.RETURN_VOID }
                setup.addInstructionsWithLabels(end, "const/4 v0, 0x0\nif-eqz v0, :hush_again", ExternalLabel("hush_again", setup.getInstruction(0)))
            },
        )
        for ((why, change) in shapes) {
            val slice = slice(build)
            val context = slice.context
            slice.change()
            val untouched = context.bodies(slice.types).mapValues { it.value.shapes() }
            val warnings = PatchLogCapture.warnings { saveDownloadsPatch.execute(context) }
            assertEquals(why, listOf("Save downloaded files: Local controls: $why (before editing). The patch goes on without file types in Shared media."), warnings)
            assertEquals(why, untouched, context.methodsOf(slice.types).mapValues { it.value.controlBody().shapes() })
            assertEquals(why, 0L, context.flag("fileTypes"))
            assertEquals(why, 1L, context.flag("fileIconsShared"))
            assertEquals(why, 1L, context.flag("saveDownloads"))
        }
    }

    @Test fun `an extension without one of the file type entries stops the patch before anything changes`() {
        val build = Fixtures.declaredBuilds().first()
        for (entry in listOf("height", "rows", "place", "loaded", "shown", "leaving", "restored", "found", "foundAt", "messages", "runSearch")) {
            val context = slice(build).context
            context.tgMutableClassDefBy(FILE_TYPES).methods.removeIf { it.origName == entry }
            try {
                context.requireFileTypesRuntime()
                fail("$entry: no refusal")
            } catch (refused: PatchException) {
                assertEquals(entry, "Local controls: $entry runtime hook is missing or ambiguous (before editing)", refused.message)
            }
        }
    }
}
