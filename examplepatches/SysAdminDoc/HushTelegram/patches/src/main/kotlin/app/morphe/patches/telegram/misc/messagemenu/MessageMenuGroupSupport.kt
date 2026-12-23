/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val MENU_GROUP = "$EXTENSION_PACKAGE/misc/MessageMenuGroup;"
internal const val MENU_GROUP_LISTS = "$MENU_GROUP->group(Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;)V"
internal const val MENU_GROUP_FLAGS = "$MENU_GROUP->flags(I)I"
internal const val MENU_GROUP_ROW = "$MENU_GROUP->row(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V"
internal const val MENU_POPUP = "Lorg/telegram/ui/ActionBar/ActionBarPopupWindow\$ActionBarPopupWindowLayout;"
private const val MENU_VIEW = "Landroid/view/View;"
private const val MENU_CONTEXT = "Landroid/content/Context;"
private const val MENU_OBJECT = "Ljava/lang/Object;"
private const val MENU_TEXT = "Ljava/lang/CharSequence;"
private const val MENU_ICONS = "Lorg/telegram/messenger/R\$drawable;"
private const val MENU_CLICK = "->setOnClickListener(Landroid/view/View\$OnClickListener;)V"

/** How far ahead of a row's click Telegram may add the row to the popup. */
private const val MENU_ROW_REACH = 8

/** The popup flag that gives it its pages, which the extension's `PAGES` sets. */
private const val MENU_PAGES = 1

/** Where the three hooks go in the chat screen's menu, and the registers each one reads there. */
internal class MessageMenuGroupSite(
    val menu: MutableMethod, val fillAt: Int, val lists: List<Int>, val popupAt: Int, val flags: Int, val rowAt: Int, val row: List<Int>,
) {
    /** From the last hook up, so each index still names Telegram's own instruction. */
    fun insert(target: MutableMethod) {
        // Plain inserts after a call: a path that skipped the call skips the hook as well.
        target.addInstructions(rowAt + 1, "invoke-static {${row.joinToString { "v$it" }}}, $MENU_GROUP_ROW")
        target.addInstructionsAtControlFlowLabel(popupAt, """
            invoke-static/range {v$flags .. v$flags}, $MENU_GROUP_FLAGS
            move-result v$flags
        """)
        target.addInstructions(fillAt + 1, "invoke-static {${lists.joinToString { "v$it" }}}, $MENU_GROUP_LISTS")
    }
}

/** HushTelegram's menu items under one More row (#171), or in [missing] why this build can't have it. */
internal class MessageMenuGroupPlan(val missing: String?, internal val site: MessageMenuGroupSite? = null,
    private val stubs: List<Triple<String, Int, String>> = emptyList()) {
    fun apply(context: BytecodePatchContext) {
        for ((name, registers, smali) in stubs) context.writeStub(MENU_GROUP, name, registers, smali)
        site!!.insert(site.menu)
    }
}

private fun Method.menuShape(parameters: List<String>, result: String) = AccessFlags.PUBLIC.isSet(accessFlags) &&
    !AccessFlags.STATIC.isSet(accessFlags) && parameterTypes.map { it.toString() } == parameters && returnType == result

private fun Method.menuSignature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

private fun Instruction.menuCall(): MethodReference? = if (opcode.name.startsWith("invoke")) call() else null

/**
 * Telegram's chat screen [chat] has its builder [fill] fill the menu's lists, makes the popup, then
 * makes a row for each entry and gives the row its click, all in one method. The popup takes flags,
 * and flag 1 gives it the container that slides pages in and back, which Telegram opens for who
 * read a message. Everything the extension calls is found by its shape from those calls, since R8
 * renamed the row, the gap and the container. [choose] is what a chosen row runs.
 */
internal fun BytecodePatchContext.resolveMessageMenuGroup(fill: Method, choose: Method, chat: String): MessageMenuGroupPlan = try {
    requireStatusMethod("messageMenuGroup")
    controlHook(MENU_GROUP, "group", listOf("Ljava/util/ArrayList;", "Ljava/util/ArrayList;", "Ljava/util/ArrayList;"), "V")
    controlHook(MENU_GROUP, "flags", listOf("I"), "I")
    controlHook(MENU_GROUP, "row", listOf(MENU_OBJECT, MENU_OBJECT, MENU_OBJECT, MENU_OBJECT, "I"), "V")
    val builder = fill.menuSignature()
    val chooser = choose.menuSignature()
    controlShape(AccessFlags.PUBLIC.isSet(choose.accessFlags), "the message menu's choice is inaccessible")
    val menu = tgMutableClassDefBy(chat).methods.filter { m ->
        val body = m.controlBody()
        !AccessFlags.STATIC.isSet(m.accessFlags) && body.any { it.menuCall()?.toString() == builder } &&
            body.any { it.opcode == Opcode.INVOKE_DIRECT && it.menuCall()?.let { c -> c.definingClass == MENU_POPUP && c.name == "<init>" } == true }
    }.controlSingle("the method that fills and shows the message menu")
    val body = menu.controlBody()

    val fillAt = body.indices.filter { body[it].menuCall()?.toString() == builder }.controlSingle("the message menu's own fill")
    val filled = body[fillAt].namedRegisters()
    controlShape(filled.size == 5, "the message menu's fill takes other arguments")

    // The popup, made with its background, flags, colors and context.
    val popup = tgClassDefByOrNull(MENU_POPUP)
    controlShape(popup != null && AccessFlags.PUBLIC.isSet(popup.accessFlags), "the message menu's popup is inaccessible")
    val popupAt = body.indices.filter { body[it].menuCall()?.let { c -> c.definingClass == MENU_POPUP && c.name == "<init>" } == true }
        .controlSingle("the message menu's popup")
    val made = body[popupAt].menuCall()!!.parameterTypes.map { it.toString() }
    val built = body[popupAt].namedRegisters()
    controlShape(made.size == 4 && made[0] == "I" && made[1] == "I" && made[3] == MENU_CONTEXT && built.size == 5 && popupAt > fillAt,
        "the message menu's popup takes other arguments")
    val colors = made[2]
    val constructor = popup!!.methods.single { it.name == "<init>" && it.parameterTypes.map { type -> type.toString() } == made }
    val container = popup.methods.filter { it.name == "getSwipeBack" && it.menuShape(emptyList(), it.returnType) }
        .controlSingle("the popup's pages").returnType
    val top = constructor.implementation!!.registerCount
    val setup = constructor.controlBody()
    controlShape(setup.withIndex().any { (i, it) -> it.opcode == Opcode.AND_INT_LIT8 && (it as NarrowLiteralInstruction).narrowLiteral == MENU_PAGES &&
        it.namedRegisters()[1] == top - 3 && setup.drop(i).any { later -> later.menuCall()?.let { c -> c.definingClass == container && c.name == "<init>" } == true } },
        "the popup no longer makes its pages for flag 1")
    val flags = built[2]
    val liveness = RegisterLiveness.of(menu)
    val flow = ControlFlow.of(menu)
    controlShape((flow.normal[popupAt] + flow.exceptional[popupAt] + flow.exceptional[popupAt - 1]).none { flags in liveness.liveInto(it) } &&
        built.count { it == flags } == 1, "the popup's flags are read again after it's made")

    // Each row's click, set right after the row goes into the popup.
    val rowAt = body.indices.filter { at ->
        val click = body[at].menuCall() ?: return@filter false
        val listener = body.getOrNull(at - 1)?.menuCall() ?: return@filter false
        click.toString().endsWith(MENU_CLICK) && listener.name == "<init>" &&
            listener.parameterTypes.map { it.toString() } == listOf(MENU_OBJECT, "I", MENU_OBJECT, "B") &&
            tgClassDefByOrNull(listener.definingClass)?.methods?.any { m -> m.name == "onClick" && m.controlBody().any { it.menuCall()?.toString() == chooser } } == true
    }.controlSingle("the message menu's row click")
    val (view, click) = body[rowAt].namedRegisters()
    val listener = body[rowAt - 1].namedRegisters()
    val addAt = (rowAt - 2 downTo maxOf(0, rowAt - MENU_ROW_REACH)).firstOrNull {
        body[it].menuCall()?.let { c -> c.definingClass == MENU_POPUP && c.name == "addView" && c.parameterTypes.map { p -> p.toString() } == listOf(MENU_VIEW) } == true
    } ?: throw PatchException("the message menu's row no longer goes into the popup right before its click")
    val (holder, added) = body[addAt].namedRegisters()
    val between = (addAt + 1 until rowAt).map { body[it] }
    val row = listOf(listener[1], holder, view, listener[3], listener[2])
    controlShape(addAt > popupAt && listener[0] == click && added == view && listener[1] == filled[0] && row.all { it < 16 } &&
        row.toSet().size == 5 && between.none { it.opcode.setsRegister() && it.namedRegisters().first() in row },
        "the message menu's row and its click no longer share their registers")

    // The row and the gap are what the same loop makes; the label is the row's one setter for both icon and text.
    fun madeClass(from: Int, parameters: List<String>, what: String): ClassDef {
        val type = body.subList(from, addAt).mapNotNull { it.menuCall() }.filter { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == parameters }
            .map { it.definingClass }.distinct().controlSingle(what)
        val found = tgClassDefByOrNull(type)
        controlShape(found != null && AccessFlags.PUBLIC.isSet(found.accessFlags) &&
            found.methods.any { it.name == "<init>" && it.menuShape(parameters, "V") }, "$what is inaccessible")
        return found!!
    }
    val cell = madeClass(popupAt, listOf(colors, MENU_CONTEXT, "Z", "Z"), "the message menu's row")
    val firstRow = (popupAt until addAt).first { body[it].opcode == Opcode.NEW_INSTANCE && body[it].controlRef() == cell.type }
    val gap = madeClass(firstRow, listOf(MENU_CONTEXT, colors), "the message menu's gap")
    val label = cell.methods.filter { it.menuShape(listOf("I", MENU_TEXT), "V") }.controlSingle("the message menu's row label")
    for (name in listOf("setItemHeight", "setRightIcon")) controlShape(cell.methods.count { it.name == name && it.menuShape(listOf("I"), "V") } == 1,
        "the message menu's row no longer has $name")
    val add = popup.methods.filter { it.menuShape(listOf(MENU_VIEW), "I") }.controlSingle("the popup's way to add a page")

    // Opening and closing are the container's two entries into its own slide.
    val pages = tgClassDefByOrNull(container)
    controlShape(pages != null && AccessFlags.PUBLIC.isSet(pages.accessFlags), "the popup's pages are inaccessible")
    fun slide(parameter: String, what: String) = pages!!.methods.filter { m ->
        m.menuShape(listOf(parameter), "V") && m.controlBody().any { it.menuCall()?.let { c ->
            c.definingClass == container && c.returnType == "V" && c.parameterTypes.map { p -> p.toString() } == listOf("F", "F") } == true }
    }.controlSingle(what)
    val open = slide("I", "the popup's way to open a page")
    val close = slide("Z", "the popup's way back from a page")

    val theme = generateSequence(tgClassDefByOrNull(chat)) { it.superclass?.let { up -> tgClassDefByOrNull(up) } }.take(4)
        .firstNotNullOfOrNull { cls -> cls.methods.singleOrNull { it.name == "getResourceProvider" && it.menuShape(emptyList(), colors) } }
        ?: throw PatchException("the chat screen no longer hands out its colors")
    val icons = mapOf("moreIcon" to "ic_ab_other", "backIcon" to "msg_arrow_back", "arrowIcon" to "msg_arrowright")
    for (icon in icons.values) requireReachable("$MENU_ICONS->$icon:I", true)

    val stubs = listOf(
        Triple("rowView", 6, """
            check-cast p0, $chat
            invoke-virtual {p0}, ${theme.menuSignature()}
            move-result-object v0
            new-instance v1, ${cell.type}
            invoke-direct {v1, v0, p1, p2, p3}, ${cell.type}-><init>($colors${MENU_CONTEXT}ZZ)V
            return-object v1
        """),
        Triple("rowLabel", 3, """
            check-cast p0, ${cell.type}
            invoke-virtual {p0, p1, p2}, ${label.menuSignature()}
            return-void
        """),
        Triple("rowHeight", 2, """
            check-cast p0, ${cell.type}
            invoke-virtual {p0, p1}, ${cell.type}->setItemHeight(I)V
            return-void
        """),
        Triple("rowArrow", 2, """
            check-cast p0, ${cell.type}
            invoke-virtual {p0, p1}, ${cell.type}->setRightIcon(I)V
            return-void
        """),
        Triple("gapView", 4, """
            check-cast p0, $chat
            invoke-virtual {p0}, ${theme.menuSignature()}
            move-result-object v0
            new-instance v1, ${gap.type}
            invoke-direct {v1, p1, v0}, ${gap.type}-><init>($MENU_CONTEXT$colors)V
            return-object v1
        """),
        Triple("pageAdd", 3, """
            check-cast p0, $MENU_POPUP
            invoke-virtual {p0, p1}, ${add.menuSignature()}
            move-result v0
            return v0
        """),
        Triple("pageOpen", 3, """
            check-cast p0, $MENU_POPUP
            invoke-virtual {p0}, $MENU_POPUP->getSwipeBack()$container
            move-result-object v0
            invoke-virtual {v0, p1}, ${open.menuSignature()}
            return-void
        """),
        Triple("pageClose", 3, """
            check-cast p0, $MENU_POPUP
            invoke-virtual {p0}, $MENU_POPUP->getSwipeBack()$container
            move-result-object v0
            const/4 v1, 0x1
            invoke-virtual {v0, v1}, ${close.menuSignature()}
            return-void
        """),
        Triple("pick", 2, """
            check-cast p0, $chat
            invoke-virtual {p0, p1}, $chooser
            return-void
        """),
    ) + icons.map { (name, icon) -> Triple(name, 1, """
            sget v0, $MENU_ICONS->$icon:I
            return v0
        """) }
    // Built and checked against the verifier first, and the hooks on a copy, so a refusal leaves the app untouched.
    for ((name, registers, smali) in stubs) writeStub(MENU_GROUP, name, registers, smali, install = false)
    val site = MessageMenuGroupSite(menu, fillAt, filled.drop(2), popupAt, flags, rowAt, row)
    site.insert(MutableMethod(ImmutableMethod.of(menu)))
    MessageMenuGroupPlan(null, site, stubs)
} catch (refused: PatchException) {
    MessageMenuGroupPlan(refused.message ?: "the message menu's pages can't be used")
} catch (failed: RuntimeException) {
    MessageMenuGroupPlan("the message menu's pages don't compile (${failed.javaClass.simpleName}: ${failed.message})")
}
