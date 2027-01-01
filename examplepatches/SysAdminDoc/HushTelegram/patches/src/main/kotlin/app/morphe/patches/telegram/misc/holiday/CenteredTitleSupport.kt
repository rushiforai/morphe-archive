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
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CENTERED_TITLE = "$EXTENSION_PACKAGE/misc/CenteredTitle;"
private const val CENTERED_VIEW = "Landroid/view/View;"
private const val CENTERED_FRAME = "Landroid/widget/FrameLayout;"
private const val CENTERED_TEXT = "Ljava/lang/CharSequence;"
private const val CENTERED_PAINT = "Landroid/text/TextPaint;"
private const val CENTERED_DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val CENTERED_SLOTS = "[$CENTERED_DRAWABLE"
private val CENTERED_RETURNS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)

/** The title view's getters each icon stub reads, by the stub's name. */
private val CENTERED_ICONS = linkedMapOf(
    "leftDrawable" to "getLeftDrawable",
    "rightDrawable" to "getRightDrawable",
    "secondRightDrawable" to "getRightDrawable2",
)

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
 * title itself, [width] how wide a title line's letters and icons measure, and [text] and [paint]
 * the line's text and the paint it measures with, so a picture spanned over the letters (the chat
 * list's wordmark) counts at the width it draws. [icons] are the title view's getters for the
 * icons beside its text, by the stub that reads each, [iconWidth] how much of [width] the icon
 * after the text takes, and [status] and [slots] the chat list's emoji status slot class and the
 * field holding what it shows, first, so a slot with nothing in it doesn't count.
 */
internal class CenteredTitleSite(
    val layout: MutableMethod,
    val exit: Int,
    val bar: String,
    val lines: Map<String, Method>,
    val overlay: Method,
    val centers: FieldReference,
    val width: Method,
    val text: Method,
    val paint: Method,
    val icons: Map<String, Method>,
    val iconWidth: Method,
    val status: String,
    val slots: String,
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
        val view = width.definingClass
        for ((stub, getter) in listOf("textWidth" to width, "rightDrawableWidth" to iconWidth)) {
            writeStub(CENTERED_TITLE, stub, 2, """
                instance-of v0, p0, $view
                if-eqz v0, :none
                check-cast p0, $view
                invoke-virtual {p0}, ${getter.centeredReference()}
                move-result v0
                return v0
                :none
                const/4 v0, 0x0
                return v0
            """, install)
        }
        // The slot shows what its first place holds; with nothing there it draws nothing.
        writeStub(CENTERED_TITLE, "noStatus", 3, """
            instance-of v0, p0, $status
            if-eqz v0, :held
            check-cast p0, $status
            iget-object v1, p0, $slots
            const/4 v0, 0x0
            aget-object v1, v1, v0
            if-nez v1, :held
            const/4 v0, 0x1
            :held
            return v0
        """, install)
        for ((stub, getter) in listOf("text" to text, "textPaint" to paint) + icons.toList()) {
            writeStub(CENTERED_TITLE, stub, 2, """
                instance-of v0, p0, $view
                if-eqz v0, :none
                check-cast p0, $view
                invoke-virtual {p0}, ${getter.centeredReference()}
                move-result-object v0
                return-object v0
                :none
                const/4 v0, 0x0
                return-object v0
            """, install)
        }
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
    controlHook(CENTERED_TITLE, "text", listOf(CENTERED_VIEW), CENTERED_TEXT)
    controlHook(CENTERED_TITLE, "textPaint", listOf(CENTERED_VIEW), CENTERED_PAINT)
    for (stub in CENTERED_ICONS.keys) controlHook(CENTERED_TITLE, stub, listOf(CENTERED_VIEW), CENTERED_DRAWABLE)
    controlHook(CENTERED_TITLE, "rightDrawableWidth", listOf(CENTERED_VIEW), "I")
    controlHook(CENTERED_TITLE, "noStatus", listOf(CENTERED_DRAWABLE), "I")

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
    // Its letters and icons as getExactWidth measures them, and the text and paint it measures, so a
    // picture spanned over letters counts at its own width.
    fun textGetter(name: String, type: String, what: String) = textClass!!.methods.filter {
        it.name == name && it.parameterTypes.isEmpty() && it.returnType == type && !AccessFlags.STATIC.isSet(it.accessFlags)
    }.controlSingle(what).also { requireReachable(it.centeredReference(), static = false) }
    val width = textGetter("getExactWidth", "F", "top bar title's width")
    val shown = textGetter("getText", CENTERED_TEXT, "top bar title's text")
    val paint = textGetter("getPaint", CENTERED_PAINT, "top bar title's paint")
    // The icons beside the title's text, which getExactWidth counts, and the icon after it's share.
    val icons = CENTERED_ICONS.mapValues { (_, name) -> textGetter(name, CENTERED_DRAWABLE, "top bar title's $name") }
    val iconWidth = textGetter("getRightDrawableWidth", "I", "top bar title's icon width")
    val (status, slots) = resolveEmojiStatusSlot(barClass, textClass!!, icons.getValue("rightDrawable"))

    return CenteredTitleSite(layout, exit, bar, lines, overlay, centers, width, shown, paint, icons, iconWidth, status, slots)
}

/**
 * The chat list's emoji status slot and the field holding what it shows, as a field reference.
 * The bar's one title setter that takes a drawable class of Telegram's own beside the text hands
 * it to the title as the icon after its text (the field [rightIcon] reads). That class keeps what
 * it shows in its one drawable array, the first place what it draws now, which stays empty for an
 * account with no emoji status and no Premium star; its draw reads the array.
 */
private fun BytecodePatchContext.resolveEmojiStatusSlot(barClass: ClassDef, textClass: ClassDef, rightIcon: Method): Pair<String, String> {
    val setter = barClass.methods.filter {
        it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == CENTERED_TEXT && it.returnType == "V" &&
            !AccessFlags.STATIC.isSet(it.accessFlags) &&
            tgClassDefByOrNull(it.parameterTypes[1].toString())?.superclass == CENTERED_DRAWABLE
    }.controlSingle("top bar's title setter with an emoji status")
    val status = setter.parameterTypes[1].toString()
    val icon = rightIcon.controlBody().filter { it.opcode == Opcode.IGET_OBJECT }.mapNotNull { it.controlField() }
        .controlSingle("top bar title's icon after the text")
    // The setter passes its slot, untouched, to the title's setter for that icon.
    val slot = setter.implementation!!.registerCount - 1
    val body = setter.controlBody()
    val call = body.indexOfFirst { instruction ->
        val called = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_VIRTUAL && called != null && called.definingClass == textClass.type &&
            called.parameterTypes.map { it.toString() } == listOf(CENTERED_DRAWABLE) && called.returnType == "V" &&
            (instruction as FiveRegisterInstruction).registerD == slot &&
            textClass.methods.any { it.name == called.name && it.parameterTypes.map { p -> p.toString() } == listOf(CENTERED_DRAWABLE) &&
                it.controlBody().any { stored -> stored.opcode == Opcode.IPUT_OBJECT && stored.controlField()?.toString() == icon.toString() } }
    }
    controlShape(call >= 0 && body.take(call).none { it.opcode.setsRegister() && it.namedRegisters().firstOrNull() == slot },
        "the top bar's title setter no longer hands its emoji status to the title")
    val statusClass = tgClassDefByOrNull(status)
    controlShape(statusClass != null && AccessFlags.PUBLIC.isSet(statusClass.accessFlags), "the emoji status slot is no longer a public class")
    val slots = statusClass!!.fields.filter { it.type == CENTERED_SLOTS && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .controlSingle("emoji status slot's drawables")
    val reference = "$status->${slots.name}:${slots.type}"
    val draw = statusClass.methods.filter { it.name == "draw" && it.parameterTypes.map { p -> p.toString() } == listOf("Landroid/graphics/Canvas;") }
        .controlSingle("emoji status slot's draw")
    controlShape(draw.controlBody().any { it.opcode == Opcode.IGET_OBJECT && it.controlField()?.toString() == reference },
        "the emoji status slot no longer draws from its drawables")
    requireReachable(reference, static = false)
    return status to reference
}
