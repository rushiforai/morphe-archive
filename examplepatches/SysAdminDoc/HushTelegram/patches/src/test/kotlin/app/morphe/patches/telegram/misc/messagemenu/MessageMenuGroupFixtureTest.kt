/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val LISTS = "Ljava/util/ArrayList;"
private val FILL_SHAPE = listOf("Lorg/telegram/messenger/MessageObject;", LISTS, LISTS, LISTS)

private fun Instruction.makes(type: String) = opcode == Opcode.INVOKE_DIRECT && call()?.let { it.definingClass == type && it.name == "<init>" } == true

/** The chat screen's method that fills the message menu and makes its popup. */
private fun List<ClassDef>.shownMenu(): Method = flatMap { it.methods }.single { m ->
    m.controlBody().let { body -> body.any { it.makes(MENU_POPUP) } &&
        body.any { it.call()?.let { c -> c.definingClass == m.definingClass && c.origParameterTypes == FILL_SHAPE } == true } }
}

/** What one More row needs beyond the message menu's own classes: the popup and its pages, and the menu's row, gap and row click. */
internal fun messageMenuGroupHosts(build: File, base: List<ClassDef>): List<ClassDef> {
    val have = base.map { it.type }.toSet()
    val popup = (base.filter { it.type == MENU_POPUP } + FixtureDex.classes(build, setOf(MENU_POPUP)).values).first()
    val context = "Landroid/content/Context;"
    val colors = popup.methods.first { it.name == "<init>" }.parameterTypes[2].toString()
    val shapes = setOf(listOf(colors, context, "Z", "Z"), listOf(context, colors), listOf("Ljava/lang/Object;", "I", "Ljava/lang/Object;", "B"))
    val made = base.shownMenu().controlBody().mapNotNull { it.call() }
        .filter { c -> c.name == "<init>" && c.parameterTypes.map { it.toString() } in shapes }.map { it.definingClass }
    val pages = popup.methods.single { it.name == "getSwipeBack" }.returnType
    return (listOf(popup) + FixtureDex.classes(build, made.toSet() + pages).values).filter { it.type !in have }.distinctBy { it.type }.map(ImmutableClassDef::of)
}

/** HushTelegram's menu items under one More row (#171): the menu's three hooks, and stubs that reach Telegram's own row, gap and pages. */
class MessageMenuGroupFixtureTest {
    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + MessageMenuFixtureTest().hosts(build))

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    private fun BytecodePatchContext.stub(name: String) = tgMutableClassDefBy(MENU_GROUP).methods.single { it.origName == name }.controlBody()

    private fun BytecodePatchContext.plan() = resolveMessageMenu().let { resolveMessageMenuGroup(it.fill, it.choose, it.chat) }

    private fun hooks(context: BytecodePatchContext): Int {
        var found = 0
        context.classDefForEach { cls ->
            if (cls.type.startsWith("Lapp/hushtelegram/")) return@classDefForEach
            found += cls.methods.sumOf { m -> m.controlBody().count { it.controlRef()?.startsWith("$MENU_GROUP->") == true } }
        }
        return found
    }

    private fun Instruction.shape() = listOf(if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode, namedRegisters(), controlRef(),
        (this as? NarrowLiteralInstruction)?.narrowLiteral)

    private fun into(flow: ControlFlow, at: Int) = flow.normal.indices.filter { at in flow.normal[it] }

    @Test fun `the menu's three steps ask the extension and nothing else in it moves`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.plan()
            assertEquals("$name: ${plan.missing}", null, plan.missing)
            val menu = plan.site!!.menu
            val stock = ImmutableMethod.of(menu)
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })
            val after = menu.controlBody()

            // Filled: the three lists, straight after Telegram's fill and only from it.
            val fill = after.indices.single { after[it].call()?.let { c -> c.definingClass == menu.definingClass && c.origParameterTypes == FILL_SHAPE } == true }
            assertEquals("$name: the lists' hook follows the fill", MENU_GROUP_LISTS, after[fill + 1].controlRef())
            assertEquals("$name: icons, items and options", after[fill].namedRegisters().drop(2), after[fill + 1].namedRegisters())
            val flow = ControlFlow.of(menu)
            assertEquals("$name: a menu that skips the fill skips the hook", listOf(fill), into(flow, fill + 1))

            // Made: the popup's flags go through the extension, on every path to its constructor.
            val popup = after.indices.single { after[it].makes(MENU_POPUP) }
            val flags = after[popup].namedRegisters()[2]
            assertEquals("$name: the flags' hook", MENU_GROUP_FLAGS, after[popup - 2].controlRef())
            assertEquals(listOf(flags), after[popup - 2].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, after[popup - 1].opcode)
            assertEquals("$name: the answer is the flags the popup gets", listOf(flags), after[popup - 1].namedRegisters())
            assertEquals("$name: nothing jumps past it", listOf(popup - 1), into(flow, popup))

            // Shown: the chat, the popup, the row, the options and the place in them, once the row has its click.
            val row = after.indices.single { after[it].controlRef() == MENU_GROUP_ROW }
            assertTrue("$name: the row's hook follows its click", after[row - 1].controlRef()!!.endsWith("->setOnClickListener(Landroid/view/View\$OnClickListener;)V"))
            assertEquals("$name: only from there", listOf(row - 1), into(flow, row))
            val cell = after[row - 1].namedRegisters()[0]
            val click = after[row - 2]
            assertEquals("$name: the click takes a chat, a place and the options", listOf("Ljava/lang/Object;", "I", "Ljava/lang/Object;", "B"),
                click.call()!!.parameterTypes.map { it.toString() })
            val add = (row - 1 downTo 0).first { after[it].call()?.let { c -> c.definingClass == MENU_POPUP && c.name == "addView" } == true }
            assertEquals("$name: the row just went into the popup", cell, after[add].namedRegisters()[1])
            val made = click.namedRegisters()
            assertEquals(name, listOf(made[1], after[add].namedRegisters()[0], cell, made[3], made[2]), after[row].namedRegisters())
            assertEquals("$name: the chat is the one that filled the menu", after[fill].namedRegisters()[0], made[1])

            // Telegram's own instructions, in their order. The nop before a switch table comes and goes with the length.
            val added = setOf(fill + 1, popup - 2, popup - 1, row)
            val kept = after.filterIndexed { i, it -> i !in added && it.opcode != Opcode.NOP }.map { it.shape() }
            val before = stock.controlBody().filter { it.opcode != Opcode.NOP }.map { it.shape() }
            assertEquals("$name: nothing gone", before.size, kept.size)
            for (i in before.indices) assertEquals("$name: stock $i", before[i], kept[i])
            assertEquals("$name: the three hooks", 3, hooks(context))
            assertEquals("$name: messageMenuGroup", 1L, context.flag("messageMenuGroup"))
        }
    }

    @Test fun `every stub reaches Telegram's own row, gap, pages and choice`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val site = context.resolveMessageMenu()
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })
            val menu = context.tgMutableClassDefBy(site.chat).methods.map { it.controlBody() }.single { body -> body.any { it.controlRef() == MENU_GROUP_ROW } }
            fun calls(stub: String) = context.stub(stub).mapNotNull { it.call() }

            // The row Telegram's own loop makes: rounded where the menu starts and ends.
            val cell = menu.take(menu.indexOfFirst { it.controlRef() == MENU_GROUP_ROW }).mapNotNull { it.call() }
                .last { c -> c.name == "<init>" && c.parameterTypes.map { it.toString() }.drop(1) == listOf("Landroid/content/Context;", "Z", "Z") }
            assertEquals("$name: the same row", cell.toString(), calls("rowView").last().toString())
            assertEquals("$name: in the chat's colors", "getResourceProvider", calls("rowView").first().name)
            assertEquals("$name: the row, its colors, then the stub's context, first and last", listOf(1, 0, 3, 4, 5),
                context.stub("rowView").single { it.makes(cell.definingClass) }.namedRegisters())
            assertTrue("$name: the label Telegram's own rows get", menu.any { it.call()?.toString() == calls("rowLabel").single().toString() })
            assertEquals(cell.definingClass, calls("rowLabel").single().definingClass)
            assertEquals("setItemHeight", calls("rowHeight").single().name)
            assertEquals("setRightIcon", calls("rowArrow").single().name)
            assertTrue("$name: the gap between Telegram's groups", menu.any { it.call()?.toString() == calls("gapView").last().toString() })

            // The pages: what the popup hands out, opened and closed by the container itself.
            val popup = context.tgClassDefByOrNull(MENU_POPUP)!!
            val pages = popup.methods.single { it.name == "getSwipeBack" }.returnType
            assertEquals(MENU_POPUP, calls("pageAdd").single().definingClass)
            val adder = popup.methods.single { m -> m.name == calls("pageAdd").single().name && m.returnType == "I" }
            assertTrue("$name: which the popup adds to its pages", adder.controlBody().any { it.call()?.let { c -> c.definingClass == pages || c.name == "addView" } == true })
            for (stub in listOf("pageOpen", "pageClose")) assertEquals("$name: $stub", listOf(MENU_POPUP to "getSwipeBack", pages to calls(stub).last().name),
                calls(stub).map { it.definingClass to it.name })
            assertEquals(listOf("I"), calls("pageOpen").last().parameterTypes.map { it.toString() })
            assertEquals(listOf("Z"), calls("pageClose").last().parameterTypes.map { it.toString() })
            assertEquals("$name: closing slides", 1, (context.stub("pageClose").single { it.opcode == Opcode.CONST_4 } as NarrowLiteralInstruction).narrowLiteral)
            assertEquals("$name: the choice Telegram's own rows make", "${site.chat}->${site.choose.name}(I)V", calls("pick").single().toString())
            for (icon in listOf("moreIcon" to "ic_ab_other", "backIcon" to "msg_arrow_back", "arrowIcon" to "msg_arrowright"))
                assertEquals("$name: ${icon.first}", "Lorg/telegram/messenger/R\$drawable;->${icon.second}:I", context.stub(icon.first).first().controlRef())
        }
    }

    @Test fun `a popup without pages, or flags read again, keeps Telegram's menu and the rest of the patch`() {
        val changes = listOf<Triple<String, String, BytecodePatchContext.() -> Unit>>(
            Triple("no pages", "the popup's pages") { tgMutableClassDefBy(MENU_POPUP).methods.removeIf { it.name == "getSwipeBack" } },
            Triple("flags read again", "flags are read again") {
                val site = plan().site!!
                site.menu.addInstructions(site.popupAt + 1, "invoke-static/range {v${site.flags} .. v${site.flags}}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;")
            },
        )
        for (build in Fixtures.declaredBuilds()) for ((case, why, change) in changes) {
            val name = "${build.name}, $case"
            val context = context(build)
            context.change()
            val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), why in warnings.single() && "goes on without grouping its items under More" in warnings.single())
            assertEquals("$name: no hook anywhere", 0, hooks(context))
            assertEquals("$name: the stub stays empty", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), context.stub("rowView").map { it.opcode })
            assertTrue("$name: the build flag stays off", context.flag("messageMenuGroup") != 1L)
            assertEquals("$name: the menu's own flag", 1L, context.flag("messageMenuRepeat"))
        }
    }
}
