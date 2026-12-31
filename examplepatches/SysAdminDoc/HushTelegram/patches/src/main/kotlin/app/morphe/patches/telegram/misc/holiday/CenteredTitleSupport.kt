/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.holiday

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CENTERED_TITLE = "$EXTENSION_PACKAGE/misc/CenteredTitle;"
private const val CENTERED_VIEW = "Landroid/view/View;"
private const val CENTERED_FRAME = "Landroid/widget/FrameLayout;"
private val CENTERED_RETURNS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)

/** The bar's getters each line stub reads, by the stub's name. */
private val CENTERED_LINES = linkedMapOf(
    "title" to "getTitleTextView",
    "secondTitle" to "getTitleTextView2",
    "subtitle" to "getSubtitleTextView",
    "extraSubtitle" to "getAdditionalSubtitleTextView",
)

/**
 * Centered titles (survey #81, #82, issue #14): the one exit of the top bar's layout, where
 * CenteredTitle.layOut gets the bar after Telegram placed its title, subtitle and buttons. [lines]
 * are the bar's getters for its title lines, by the stub that reads each, [overlay] its getter for
 * the line it can show over the subtitle, [centers] the flag Telegram sets when it centers the
 * title itself, and [width] how wide a title line draws its whole text.
 */
internal class CenteredTitleSite(
    val layout: MutableMethod,
    val exit: Int,
    val bar: String,
    val lines: Map<String, Method>,
    val overlay: Method,
    val centers: FieldReference,
    val width: Method,
) {
    /** The stubs built and checked, and the hook on a copy, so a refusal leaves the app untouched. */
    fun rehearse(context: BytecodePatchContext) {
        context.stubs(install = false)
        insert(MutableMethod(ImmutableMethod.of(layout)))
    }

    fun insert(target: MutableMethod = layout) {
        target.addInstructionsAtControlFlowLabel(exit, "invoke-static/range {p0 .. p0}, $CENTERED_TITLE->layOut($CENTERED_VIEW)V")
    }

    /** Writes the extension's stubs, then the hook. */
    fun apply(context: BytecodePatchContext) {
        context.stubs(install = true)
        insert()
    }

    private fun BytecodePatchContext.stubs(install: Boolean) {
        for ((stub, getter) in lines + ("overlay" to overlay)) {
            writeStub(CENTERED_TITLE, stub, 2, """
                instance-of v0, p0, $bar
                if-eqz v0, :none
                check-cast p0, $bar
                invoke-virtual {p0}, ${getter.centeredReference()}
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """, install)
        }
        writeStub(CENTERED_TITLE, "telegramCenters", 2, """
            instance-of v0, p0, $bar
            if-eqz v0, :none
            check-cast p0, $bar
            iget-boolean v0, p0, $centers
            :none
            return v0
        """, install)
        val text = width.definingClass
        writeStub(CENTERED_TITLE, "textWidth", 2, """
            instance-of v0, p0, $text
            if-eqz v0, :none
            check-cast p0, $text
            invoke-virtual {p0}, ${width.centeredReference()}
            move-result v0
            return v0
            :none
            const/4 v0, 0x0
            return v0
        """, install)
    }
}

private fun Method.centeredReference() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * Finds every target, or throws naming the first one missing, before anything is changed.
 *
 * The top bar is the class whose drawChild reads the snow flag ([sites]). Its onLayout places the
 * title and subtitle just past the back arrow, or in the middle when setCenterTitleAndGlass turned
 * on the one flag it stores, and ends at one return, where nothing has written over `this`. The
 * title lines come from the bar's own getters, all one text view class whose getExactWidth answers
 * how wide its whole text draws.
 */
internal fun BytecodePatchContext.resolveCenteredTitle(sites: HolidayLookSites): CenteredTitleSite {
    controlHook(CENTERED_TITLE, "layOut", listOf(CENTERED_VIEW), "V")
    for (stub in CENTERED_LINES.keys + "overlay") controlHook(CENTERED_TITLE, stub, listOf(CENTERED_VIEW), CENTERED_VIEW)
    controlHook(CENTERED_TITLE, "telegramCenters", listOf(CENTERED_VIEW), "I")
    controlHook(CENTERED_TITLE, "textWidth", listOf(CENTERED_VIEW), "F")

    val bar = sites.readers.filter { it.origName == "drawChild" }.map { it.definingClass }.distinct().controlSingle("top bar")
    val barClass = tgMutableClassDefBy(bar)
    controlShape(AccessFlags.PUBLIC.isSet(barClass.accessFlags) && barClass.superclass == CENTERED_FRAME,
        "the top bar is no longer a public FrameLayout")

    // The bar's layout and its one exit, reached with the bar still in its own register.
    val layout = barClass.methods.filter {
        it.name == "onLayout" && it.parameterTypes.map { p -> p.toString() } == listOf("Z", "I", "I", "I", "I") &&
            it.returnType == "V" && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.controlSingle("top bar's layout")
    val body = layout.controlBody()
    val exit = body.indices.filter { body[it].opcode in CENTERED_RETURNS }.controlSingle("top bar layout's exit")
    controlShape(body[exit].opcode == Opcode.RETURN_VOID, "the top bar's layout no longer ends in a plain return")
    try {
        layout.requireThisIntact("the top bar's layout", listOf(exit))
    } catch (spoiled: PatchException) {
        controlShape(false, spoiled.message ?: "the top bar's layout writes over the bar")
    }

    // Telegram's own centering: the one flag setCenterTitleAndGlass stores, which the layout reads.
    val setter = barClass.methods.filter {
        it.name == "setCenterTitleAndGlass" && it.parameterTypes.map { p -> p.toString() } == listOf("Z") && it.returnType == "V"
    }.controlSingle("top bar's centering switch")
    val centers = setter.controlBody().filter { it.opcode == Opcode.IPUT_BOOLEAN }.mapNotNull { it.controlField() }
        .filter { it.definingClass == bar && it.type == "Z" }.distinctBy { it.toString() }.controlSingle("top bar's centering flag")
    controlShape(body.any { it.opcode == Opcode.IGET_BOOLEAN && it.controlField()?.toString() == centers.toString() },
        "the top bar's layout no longer reads its centering flag")
    requireReachable(centers.toString(), static = false)

    // The title lines, all of the bar's one text view class, and the overlay line.
    fun getter(name: String) = barClass.methods.filter {
        it.name == name && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.controlSingle("top bar's $name").also { requireReachable(it.centeredReference(), static = false) }
    val lines = CENTERED_LINES.mapValues { (_, name) -> getter(name) }
    val text = lines.values.map { it.returnType }.distinct().controlSingle("top bar's title view class")
    val textClass = tgClassDefByOrNull(text)
    controlShape(textClass != null && AccessFlags.PUBLIC.isSet(textClass.accessFlags), "the top bar's title is no longer a public view")
    val overlay = getter("getAdditionalSubTitleOverlayContainer")
    controlShape(overlay.returnType.startsWith("L"), "the top bar's overlay line is no longer a view")
    val width = textClass!!.methods.filter {
        it.name == "getExactWidth" && it.parameterTypes.isEmpty() && it.returnType == "F" && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.controlSingle("top bar title's width")
    requireReachable(width.centeredReference(), static = false)

    return CenteredTitleSite(layout, exit, bar, lines, overlay, centers, width)
}
