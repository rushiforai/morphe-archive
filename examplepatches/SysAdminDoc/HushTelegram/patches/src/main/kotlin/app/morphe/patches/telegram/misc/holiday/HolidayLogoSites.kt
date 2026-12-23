/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.holiday

import app.morphe.util.names.origRef
import app.morphe.util.names.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.smali.toInstructions
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull

private const val CANVAS = "Landroid/graphics/Canvas;"
private const val VIEW = "Landroid/view/View;"
private const val TEXT = "Ljava/lang/CharSequence;"
private const val SPAN = "Landroid/text/style/ImageSpan;"
private const val BUILDER = "Landroid/text/SpannableStringBuilder;"
private const val LOGO = "Lorg/telegram/messenger/R\$drawable;->telegram_logo_2:I"
private const val APP_NAME = "Lorg/telegram/messenger/R\$string;->AppName:I"
private const val FONT_METRICS = "Landroid/graphics/Paint\$FontMetricsInt;"
private const val PORTER_MODE = "Landroid/graphics/PorterDuff\$Mode;"
private const val REGISTER = "$HOLIDAY_LOOK->registerLogoSpan($SPAN)V"
private const val GATE = "$HOLIDAY_LOOK->isLogoTitle($TEXT)Z"
private const val BRIDGE = "$HOLIDAY_LOOK->drawLogoHat($CANVAS$VIEW$DRAWABLE$VIEW)V"
private const val DRAW = "$HOLIDAY_LOOK->drawLogoHatAt($CANVAS$TEXT${DRAWABLE}IIIIIII)V"
internal const val TITLE_EMOJI = "$EXTENSION_PACKAGE/misc/TitleEmoji;"
private const val DECORATE = "$TITLE_EMOJI->decorate($BUILDER)V"

/**
 * The additive logo path. Its stock String block, span ownership and caller are all preflighted.
 * [emojiAt] is the chat list title's next instruction after Telegram spans its logo, where the
 * title's builder, still in v3, goes to TitleEmoji before the action bar gets it. [span] is the
 * register holding the logo's ImageSpan at [registerAt].
 */
internal class HolidayLogoSites(
    val bar: MutableMethod,
    val gate: Int,
    val afterHat: Int,
    val create: MutableMethod,
    val registerAt: Int,
    val emojiAt: Int,
    val span: Int,
    private val overlay: FieldReference,
    private val titleType: String,
    private val themeType: String,
    private val stub: MutableMethod,
) {
    private lateinit var bridge: MutableMethod

    fun prepare() {
        try {
            insertBar(MutableMethod(ImmutableMethod.of(bar)))
            insertTitle(MutableMethod(ImmutableMethod.of(create)))
            bridge = MutableMethod(ImmutableMethod(stub.definingClass, stub.name, stub.parameters,
                stub.returnType, stub.accessFlags, stub.annotations, stub.hiddenApiRestrictions, MutableMethodImplementation(16)))
            bridge.addInstructions(0, """
                move-object v0, p0
                check-cast p1, $titleType
                invoke-virtual {p1}, $titleType->getText()$TEXT
                move-result-object v1
                move-object v2, p2
                invoke-virtual {p1}, $titleType->getTextStartX()I
                move-result v3
                invoke-virtual {p1}, $titleType->getTextStartY()I
                move-result v4
                invoke-virtual {p1}, $titleType->getTextHeight()I
                move-result v5
                sget v6, $themeType->D1:I
                sget v7, $themeType->E1:I
                const/high16 v8, 0x41000000
                invoke-static {v8}, Lorg/telegram/messenger/AndroidUtilities;->dp(F)I
                move-result v8
                int-to-float v8, v8
                invoke-virtual {p3}, $VIEW->getScaleY()F
                move-result v9
                const/high16 v10, 0x3f800000
                sub-float v9, v10, v9
                mul-float/2addr v8, v9
                float-to-int v8, v8
                invoke-virtual {p3}, $VIEW->getAlpha()F
                move-result v9
                const/high16 v10, 0x437f0000
                mul-float/2addr v9, v10
                invoke-virtual {p1}, $VIEW->getAlpha()F
                move-result v10
                mul-float/2addr v9, v10
                float-to-int v9, v9
                invoke-static/range {v0 .. v9}, $DRAW
                return-void
            """.trimIndent())
        } catch (changed: PatchException) {
            refuse("logo bridge cannot be inserted: ${changed.message}")
        }
    }

    fun apply(context: BytecodePatchContext) {
        insertBar(bar)
        insertTitle(create)
        val runtime = context.tgMutableClassDefBy(HOLIDAY_LOOK)
        runtime.methods.remove(stub)
        runtime.methods.add(bridge)
    }

    private fun insertBar(method: MutableMethod) {
        val scratch = method.freeLocalsAt("Holiday logo hat", gate, 1, targets = listOf(afterHat)).single()
        method.addInstructionsAtControlFlowLabel(gate, """
            invoke-static {v13}, $GATE
            move-result v$scratch
            if-eqz v$scratch, :hush_plain_title
            iget-object v$scratch, v0, $overlay
            invoke-static {v1, v8, v9, v$scratch}, $BRIDGE
            const/high16 v23, 0x437f0000
            const/high16 v24, 0x3f800000
            goto :hush_after_hat
            :hush_plain_title
            nop
        """.trimIndent(), ExternalLabel("hush_after_hat", method.getInstruction(afterHat)))
    }

    /** The emoji first: it sits after the registration, so inserting it first leaves [registerAt] in place. */
    private fun insertTitle(method: MutableMethod) {
        method.addInstructionsAtControlFlowLabel(emojiAt, "invoke-static {v3}, $DECORATE")
        method.addInstructionsAtControlFlowLabel(registerAt, "invoke-static {v$span}, $REGISTER")
    }
}

internal fun BytecodePatchContext.resolveHolidayLogoSites(holiday: HolidayLookSites): HolidayLogoSites {
    val stub = runtimeMethod("drawLogoHat", listOf(CANVAS, VIEW, DRAWABLE, VIEW), "V")
    runtimeMethod("registerLogoSpan", listOf(SPAN), "V")
    runtimeMethod("isLogoTitle", listOf(TEXT), "Z")
    runtimeMethod("drawLogoHatAt", listOf(CANVAS, TEXT, DRAWABLE) + List(7) { "I" }, "V")
    runtimeMethod("decorate", listOf(BUILDER), "V", TITLE_EMOJI)

    val originalBar = holiday.readers.single { it.origName == "drawChild" }
    val bar = tgMutableClassDefBy(originalBar.definingClass).methods.single { it.origName == "drawChild" &&
        it.parameterTypes.map(CharSequence::toString) == listOf(CANVAS, VIEW, "J") && it.origReturnType == "Z" }
    val body = bar.body()
    val asks = body.indices.filter { body[it].call()?.toString() == "${holiday.check.definingClass}->${holiday.check.name}()$DRAWABLE" }
    shape(asks.size == 1 && body.size > asks.single() + 96, "the bar no longer has one bounded holiday draw")
    val ask = asks.single()
    val at = ask + 10
    shape(body.count { it.opcode == Opcode.INSTANCE_OF && it.reference() == "Ljava/lang/String;" } == 1,
        "the bar no longer has one String gate")
    shape(bar.implementation!!.tryBlocks.isEmpty(), "the top bar gained a handler around its title")
    val titleType = body[at + 4].call()?.definingClass ?: refuse("the title has no text getter")
    val overlay = ownField(bar, body[ask + 3], null)
    val metrics = ownField(bar, body[at + 10], "Landroid/graphics/Paint\$FontMetricsInt;")
    val rect = ownField(bar, body[at + 15], "Landroid/graphics/Rect;")
    val animate = ownField(bar, body[at + 79], "Z")
    val theme = holiday.check.definingClass
    // 13.1 to 13.3 carry the drawn result to the shared end from a skip block inside the selection,
    // just before the ask. 13.4 moved that block past the draw, so its selection starts three later.
    val inline = body.getOrNull(ask - 2)?.opcode == Opcode.MOVE_FROM16
    val first = ask - if (inline) 18 else 15
    shape(first >= 0, "the holiday drawable or supported title selection changed")
    val supportFlag = ownField(bar, body[first], "Z")
    val searchFlag = ownField(bar, body[first + 2], "Z")
    val titleViews = ownField(bar, body[first + 6], "[$titleType")
    val overlayFlag = ownField(bar, body[first + 13], "Z")
    val supports = tgClassDefByOrNull(bar.definingClass)!!.methods.filter { it.origName == "setSupportsHolidayImage" }
    shape(supports.size == 1 && supports.single().parameterTypes.map(CharSequence::toString) == listOf("Z") &&
        supports.single().origReturnType == "V" && AccessFlags.PUBLIC.isSet(supports.single().accessFlags) &&
        !AccessFlags.STATIC.isSet(supports.single().accessFlags) && !AccessFlags.ABSTRACT.isSet(supports.single().accessFlags) &&
        !AccessFlags.NATIVE.isSet(supports.single().accessFlags),
        "the holiday support flag no longer guards the title draw")
    window(MutableMethod(ImmutableMethod.of(supports.single())), 0, """
        iput-boolean p1, p0, $supportFlag
        if-eqz p1, :done
        new-instance p1, $FONT_METRICS
        invoke-direct {p1}, $FONT_METRICS-><init>()V
        iput-object p1, p0, $metrics
        new-instance p1, Landroid/graphics/Rect;
        invoke-direct {p1}, Landroid/graphics/Rect;-><init>()V
        iput-object p1, p0, $rect
        :done
        invoke-virtual {p0}, $VIEW->invalidate()V
        return-void
        nop
    """.trimIndent(), "holiday support and bounds ownership")
    val barFlow = ControlFlow.of(bar)
    // The skip carries the drawn result to the shared end: v17 from v3 in 13.1, v23 from v7 in 13.2.
    // 13.4 keeps it after the draw, where the selection's first check goes when it fails.
    val skip = if (inline) ask - 2 else barFlow.normal[first + 1].singleOrNull { it != first + 2 } ?: -1
    val carried = body.getOrNull(skip)?.takeIf { it.opcode == Opcode.MOVE_FROM16 }?.namedRegisters()
    shape(carried != null && carried.size == 2 && carried[0] > 15 && carried[1] <= 15, "the holiday title selection no longer carries the drawn result")
    val (stash, drawn) = carried!!
    val selection = """
        iget-boolean v8, v0, $supportFlag
        if-eqz v8, :skip
        iget-boolean v8, v0, $searchFlag
        if-nez v8, :skip
        sget-boolean v8, Lorg/telegram/messenger/LocaleController;->isRTL:Z
        if-nez v8, :skip
        iget-object v8, v0, $titleViews
        aget-object v9, v8, v6
        if-eq v2, v9, :ask
        aget-object v9, v8, v4
        if-eq v2, v9, :ask
        iget-object v9, v0, $overlay
        if-ne v2, v9, :skip
        iget-boolean v9, v0, $overlayFlag
        if-eqz v9, :skip
    """.trimIndent()
    val carry = """
        :skip
        move/from16 v$stash, v$drawn
        goto/16 :end
    """.trimIndent()
    val choice = """
        :ask
        invoke-static {}, ${holiday.check.definingClass}->${holiday.check.name}()$DRAWABLE
        move-result-object v9
        if-eqz v9, :skip
        iget-object v10, v0, $overlay
        if-ne v2, v10, :child
        aget-object v8, v8, v6
        goto :title
        :child
        move-object v8, v2
        check-cast v8, $titleType
        :title
        const/4 v12, 0x2
    """.trimIndent()
    val end = """
        :end
        nop
    """.trimIndent()
    val parts = if (inline) listOf(selection, "goto :ask", carry, choice, end) else listOf(selection, choice, carry, end)
    val prefix = parts.joinToString(separator = "\n").toInstructions(bar).toList()
    val stock = body.subList(first, at) + if (inline) emptyList() else body.subList(skip, minOf(skip + 2, body.size))
    shape(stock.map(::operation) == prefix.dropLast(1).map(::operation),
        "the holiday drawable or supported title selection changed")
    // Each check goes on or leaves for the skip; a title view match goes straight to the ask.
    val branches = mutableMapOf(first + 1 to listOf(first + 2, skip), first + 3 to listOf(first + 4, skip),
        first + 5 to listOf(first + 6, skip), first + 8 to listOf(first + 9, ask), first + 10 to listOf(first + 11, ask),
        first + 12 to listOf(first + 13, skip), first + 14 to listOf(first + 15, skip),
        ask + 2 to listOf(ask + 3, skip), ask + 4 to listOf(ask + 5, ask + 7), ask + 6 to listOf(ask + 9))
    if (inline) branches[ask - 3] = listOf(ask)
    branches.forEach { (source, targets) -> shape(barFlow.normal[source].toSet() == targets.toSet(),
        "the holiday title selection changed a branch") }
    // 13.2 checks a new menu overlay before the draw, so the zero comes later than 13.1's index 21.
    val zero = body.indices.firstOrNull { body[it].writes(6) } ?: refuse("the title array or first-letter bounds operands changed")
    shape(body[13].opcode == Opcode.CONST_4 && body[13].namedRegisters() == listOf(4) && body[13].literal() == 1L &&
        body[zero].opcode == Opcode.CONST_4 && body[zero].namedRegisters() == listOf(6) && body[zero].literal() == 0L &&
        barFlow.preservesValue(13, first + 9, 4) && barFlow.preservesValue(zero, first + 7, 6) &&
        barFlow.preservesValue(zero, at + 16, 6), "the title array or first-letter bounds operands changed")
    shape(body[ask + 8].reference() == titleType && body[ask + 8].opcode == Opcode.CHECK_CAST,
        "the holiday title no longer has its original type")
    val titleClass = tgClassDefByOrNull(titleType)
    shape(titleClass != null && AccessFlags.PUBLIC.isSet(titleClass.accessFlags), "the title class is no longer public")
    for ((name, result) in listOf("getText" to TEXT, "getTextStartX" to "I", "getTextStartY" to "I", "getTextHeight" to "I")) {
        shape(titleClass!!.methods.count { it.origName == name && it.parameterTypes.isEmpty() && it.origReturnType == result &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            !AccessFlags.ABSTRACT.isSet(it.accessFlags) && !AccessFlags.NATIVE.isSet(it.accessFlags) && it.body().isNotEmpty() } == 1,
            "the title's $name is no longer callable")
    }
    val geometryTitle = tgMutableClassDefBy(titleType)
    val height = geometryTitle.methods.single { it.origName == "getTextHeight" && it.parameterTypes.isEmpty() }
    val startX = geometryTitle.methods.single { it.origName == "getTextStartX" && it.parameterTypes.isEmpty() }
    val startY = geometryTitle.methods.single { it.origName == "getTextStartY" && it.parameterTypes.isEmpty() }
    // These two complete field layouts belong to the declared web and Play fixtures. Keep them
    // coherent: accepting any same-typed field would also accept a width as the line height.
    val heightField = ownField(height, height.body().first(), "I")
    val (padding, rightInside, offset) = when (heightField.origName) {
        "f0" -> Triple("H", "E", "b0")
        "i0" -> Triple("J", "G", "d0")
        else -> refuse("the title geometry field layout changed")
    }
    val (leftDrawable, rightDrawable) = if (heightField.origName == "f0") "w" to "C" else "w" to "E"
    // 13.4's R8 reuses this's register in the getters: the line height reads straight into it (one
    // register, not two), and the horizontal offset and the vertical start land in it. It also types
    // the right drawable as the one Drawable subclass Telegram stores there.
    for ((getter, registers, count) in listOf(Triple(height, setOf(1, 2), 2), Triple(startX, setOf(5), 33), Triple(startY, setOf(2), 8))) {
        shape(getter.implementation!!.registerCount in registers && getter.body().size == count &&
            getter.implementation!!.tryBlocks.isEmpty(), "the title's ${getter.name} geometry shape changed")
        getter.body().filter { it.field() != null }.forEach { ownField(getter, it, null) }
    }
    val rightType = startX.body()[14].field()?.type
    shape(rightType == DRAWABLE || rightType != null && tgClassDefByOrNull(rightType)?.superclass == DRAWABLE,
        "the title's right drawable is no longer a drawable")
    val shift = startX.body()[29].namedRegisters().firstOrNull()
    shape(shift == 2 || shift == startX.implementation!!.registerCount - 1, "the title's horizontal offset changed registers")
    val y = startY.body()[2].namedRegisters().firstOrNull()
    shape(y == 0 || y == startY.implementation!!.registerCount - 1, "the title's vertical start changed registers")
    window(height, 0, """
        iget v0, p0, $heightField
        return v0
        nop
    """.trimIndent(), "title line height")
    window(startX, 0, """
        iget-object v0, p0, $titleType->c:Landroid/text/StaticLayout;
        const/4 v1, 0x0
        if-nez v0, :layout
        return v1
        :layout
        iget-object v0, p0, $titleType->$leftDrawable:$DRAWABLE
        const/4 v2, 0x3
        if-eqz v0, :right
        iget v3, p0, $titleType->n:I
        and-int/lit8 v3, v3, 0x7
        if-ne v3, v2, :right
        iget v1, p0, $titleType->$padding:I
        invoke-virtual {v0}, $DRAWABLE->getIntrinsicWidth()I
        move-result v0
        add-int/2addr v1, v0
        :right
        iget-object v0, p0, $titleType->$rightDrawable:$rightType
        if-eqz v0, :position
        iget v3, p0, $titleType->$rightInside:I
        if-gez v3, :position
        iget v3, p0, $titleType->n:I
        and-int/lit8 v3, v3, 0x7
        if-ne v3, v2, :position
        iget v2, p0, $titleType->$padding:I
        invoke-virtual {v0}, $DRAWABLE->getIntrinsicWidth()I
        move-result v0
        add-int/2addr v0, v2
        add-int/2addr v1, v0
        :position
        invoke-virtual {p0}, $VIEW->getX()F
        move-result v0
        float-to-int v0, v0
        iget v$shift, p0, $titleType->$offset:I
        add-int/2addr v0, v$shift
        add-int/2addr v0, v1
        return v0
        nop
    """.trimIndent(), "title horizontal placement")
    window(startY, 0, """
        iget-object v0, p0, $titleType->c:Landroid/text/StaticLayout;
        if-nez v0, :layout
        const/4 v$y, 0x0
        return v$y
        :layout
        invoke-virtual {p0}, $VIEW->getY()F
        move-result v$y
        float-to-int v$y, v$y
        return v$y
        nop
    """.trimIndent(), "title vertical placement")
    for (offset in listOf("D1", "E1")) {
        shape(tgClassDefByOrNull(theme)?.fields?.count { it.origName == offset && it.origType == "I" &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags) } == 1,
            "the holiday $offset offset is no longer public static")
    }
    window(bar, at, """
        if-eqz v8, :no_hat
        invoke-virtual {v8}, $VIEW->getVisibility()I
        move-result v13
        if-nez v13, :no_hat
        invoke-virtual {v8}, $titleType->getText()$TEXT
        move-result-object v13
        instance-of v13, v13, Ljava/lang/String;
        if-eqz v13, :no_hat
        invoke-virtual {v8}, $titleType->getTextPaint()Landroid/text/TextPaint;
        move-result-object v13
        iget-object v14, v0, $metrics
        invoke-virtual {v13, v14}, Landroid/graphics/Paint;->getFontMetricsInt($FONT_METRICS)I
        invoke-virtual {v8}, $titleType->getText()$TEXT
        move-result-object v14
        check-cast v14, Ljava/lang/String;
        iget-object v15, v0, $rect
        invoke-virtual {v13, v14, v6, v4, v15}, Landroid/graphics/Paint;->getTextBounds(Ljava/lang/String;IILandroid/graphics/Rect;)V
        invoke-virtual {v8}, $titleType->getTextStartX()I
        move-result v13
        sget v14, $theme->D1:I
        add-int/2addr v13, v14
        iget-object v14, v0, $rect
        invoke-virtual {v14}, Landroid/graphics/Rect;->width()I
        move-result v14
        invoke-virtual {v9}, $DRAWABLE->getIntrinsicWidth()I
        move-result v15
        sget v16, $theme->D1:I
        add-int v15, v15, v16
        sub-int/2addr v14, v15
        div-int/2addr v14, v12
        add-int/2addr v14, v13
        invoke-virtual {v8}, $titleType->getTextStartY()I
        move-result v13
        sget v15, $theme->E1:I
        add-int/2addr v13, v15
        invoke-virtual {v8}, $titleType->getTextHeight()I
        move-result v15
        const/high16 v23, 0x437f0000
        iget-object v10, v0, $rect
        invoke-virtual {v10}, Landroid/graphics/Rect;->height()I
        move-result v10
        sub-int/2addr v15, v10
        int-to-float v10, v15
        const/high16 v15, 0x40000000
        div-float/2addr v10, v15
        const/high16 v24, 0x3f800000
        float-to-double v11, v10
        invoke-static {v11, v12}, Ljava/lang/Math;->ceil(D)D
        move-result-wide v10
        double-to-int v10, v10
        add-int/2addr v13, v10
        const/high16 v10, 0x41000000
        invoke-static {v10}, Lorg/telegram/messenger/AndroidUtilities;->dp(F)I
        move-result v10
        int-to-float v10, v10
        iget-object v11, v0, $overlay
        invoke-virtual {v11}, $VIEW->getScaleY()F
        move-result v11
        sub-float v11, v24, v11
        mul-float/2addr v11, v10
        float-to-int v10, v11
        add-int/2addr v13, v10
        invoke-virtual {v9}, $DRAWABLE->getIntrinsicHeight()I
        move-result v10
        sub-int v10, v13, v10
        invoke-virtual {v9}, $DRAWABLE->getIntrinsicWidth()I
        move-result v11
        add-int/2addr v11, v14
        invoke-virtual {v9, v14, v10, v11, v13}, $DRAWABLE->setBounds(IIII)V
        iget-object v10, v0, $overlay
        invoke-virtual {v10}, $VIEW->getAlpha()F
        move-result v10
        mul-float v10, v10, v23
        invoke-virtual {v8}, $VIEW->getAlpha()F
        move-result v8
        mul-float/2addr v8, v10
        float-to-int v8, v8
        invoke-virtual {v9, v8}, $DRAWABLE->setAlpha(I)V
        invoke-virtual {v9, v1}, $DRAWABLE->draw($CANVAS)V
        iget-boolean v8, v0, $animate
        if-eqz v8, :snow
        invoke-virtual {v2}, $VIEW->invalidate()V
        invoke-virtual {v0}, $VIEW->invalidate()V
        goto :snow
        :no_hat
        const/high16 v23, 0x437f0000
        const/high16 v24, 0x3f800000
        :snow
        nop
    """.trimIndent(), "String gate and holiday placement math")

    val screens = holidayScreens(bar)
    shape(screens.size == 1 && screens.single().origName == "createView", "the holiday image no longer belongs to one chat list screen")
    val originalCreate = screens.single()
    val create = tgMutableClassDefBy(originalCreate.definingClass).methods.single { it.origName == "createView" &&
        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") && it.origReturnType == VIEW }
    val title = create.body()
    val logoReads = title.indices.filter { title[it].reference() == LOGO }
    shape(logoReads.size == 1 && logoReads.single() > 59 && title.size > logoReads.single() + 50,
        "the chat list no longer has one bounded logo title")
    val logo = logoReads.single()
    // 13.2 loads the logo through a static helper and keeps the tinted color in a field of its own.
    val start = logo
    val logoField = ownField(create, title[logo + 3], DRAWABLE)
    val titleSetter = title[logo + 37].call() ?: refuse("no logo title setter")
    val actionBar = title[logo + 35].field() ?: refuse("no logo action bar")
    val decoration = ownField(create, title[logo + 36], null)
    val color = title[logo + 18].field() ?: refuse("no logo theme color")
    val colorGetter = title[logo + 19].call() ?: refuse("no logo color getter")
    val colorStore = ownField(create, title[logo + 21], "I")
    val loader = title[logo + 1].call() ?: refuse("no logo loader")
    requireLogoLoader(loader)
    shape(title[logo + 25].reference() == APP_NAME, "the logo title no longer starts from the app name")
    // The window's registers, read once from the stock code and then pinned by it.
    val half = title[logo + 4].namedRegisters().singleOrNull() ?: refuse("no logo inset register")
    val left = title[logo + 6].namedRegisters().singleOrNull() ?: refuse("no logo left edge register")
    // v10 in 13.2.1 Play, v9 in 13.2.1 web.
    val width = title[logo + 7].namedRegisters().firstOrNull() ?: refuse("no logo width register")
    val bottom = title[logo + 12].namedRegisters().firstOrNull() ?: refuse("no logo bottom edge register")
    val spanSet = title[logo + 34].namedRegisters()
    shape(spanSet.size == 5, "the logo span call changed")
    val span = spanSet[1]
    val flagsRegister = spanSet[4]
    val stockHigh = { at: Int -> if (title[at].opcode == Opcode.CONST_HIGH16) "const/high16" else "const" }
    // R8 renames the setter between builds (I in beta 71159, G in beta 71179). Its call site is
    // fixed above and requireTitleStorage proves its body, so the name itself is not pinned.
    shape(actionBar.origName == "actionBar" && actionBar.origType == bar.origDefiningClass && titleSetter.origDefiningClass == bar.origDefiningClass &&
        titleSetter.origReturnType == "V" &&
        titleSetter.parameterTypes.map(CharSequence::toString) == listOf(TEXT, decoration.type) &&
        color.origDefiningClass == theme && color.origType == "I" && colorGetter.origName == "getThemedColor",
        "the logo is no longer the chat list's action bar title")
    requireTitleStorage(titleSetter, titleType, titleViews)
    // 13.4 deals the roles out to other registers (the logo loads into v4, the color and the app name
    // go to v4, the span's drawable to v5), so each role comes from the stock instruction that first
    // fills it. The builder stays v3, where the emoji hook reads it.
    val loaded = title[logo].namedRegisters().singleOrNull() ?: refuse("no logo register")
    val tinted = title[logo + 17].namedRegisters().firstOrNull() ?: refuse("no logo tint register")
    val tint = title[logo + 18].namedRegisters().singleOrNull() ?: refuse("no logo color register")
    val porter = title[logo + 22].namedRegisters().singleOrNull() ?: refuse("no logo blend register")
    val appName = title[logo + 25].namedRegisters().singleOrNull() ?: refuse("no logo app name register")
    val spanDrawable = title[logo + 30].namedRegisters().firstOrNull() ?: refuse("no logo span drawable register")
    val spanEnd = title[logo + 33].namedRegisters().singleOrNull() ?: refuse("no logo span end register")
    val barHolder = title[logo + 35].namedRegisters().firstOrNull() ?: refuse("no logo action bar register")
    val decorationHolder = title[logo + 36].namedRegisters().firstOrNull() ?: refuse("no logo decoration register")
    fun apart(vararg registers: Int) = registers.toSet().size == registers.size && registers.all { it in 0..15 && it != 1 }
    shape(apart(loaded, half, left, width, bottom, 2, 11) && apart(tinted, tint, porter) && apart(3, appName) &&
        apart(3, span, spanDrawable, 11) && apart(3, span, spanEnd, flagsRegister, 11) && apart(3, barHolder, decorationHolder),
        "the logo title's registers changed roles")
    window(create, start, """
        const v$loaded, 0x${Integer.toHexString((title[logo] as WideLiteralInstruction).wideLiteral.toInt())}
        invoke-static {v2, v$loaded}, $loader
        move-result-object v$loaded
        iput-object v$loaded, v1, $logoField
        const/high16 v$half, 0x40000000
        invoke-static {v$half}, Lorg/telegram/messenger/AndroidUtilities;->dp(F)I
        move-result v$left
        iget-object v$width, v1, $logoField
        invoke-virtual {v$width}, $DRAWABLE->getIntrinsicWidth()I
        move-result v$width
        invoke-static {v$half}, Lorg/telegram/messenger/AndroidUtilities;->dp(F)I
        move-result v$half
        iget-object v$bottom, v1, $logoField
        invoke-virtual {v$bottom}, $DRAWABLE->getIntrinsicHeight()I
        move-result v$bottom
        add-int/2addr v$bottom, v$half
        invoke-virtual {v$loaded, v11, v$left, v$width, v$bottom}, $DRAWABLE->setBounds(IIII)V
        iget-object v$tinted, v1, $logoField
        sget v$tint, $color
        invoke-virtual {v1, v$tint}, $colorGetter
        move-result v$tint
        iput v$tint, v1, $colorStore
        sget-object v$porter, $PORTER_MODE->MULTIPLY:$PORTER_MODE
        invoke-virtual {v$tinted, v$tint, v$porter}, $DRAWABLE->setColorFilter(I$PORTER_MODE)V
        new-instance v3, $BUILDER
        ${stockHigh(logo + 25)} v$appName, 0x${Integer.toHexString((title[logo + 25] as WideLiteralInstruction).wideLiteral.toInt())}
        invoke-static {v$appName}, Lorg/telegram/messenger/LocaleController;->getString(I)Ljava/lang/String;
        move-result-object v$appName
        invoke-direct {v3, v$appName}, $BUILDER-><init>($TEXT)V
        new-instance v$span, $SPAN
        iget-object v$spanDrawable, v1, $logoField
        invoke-direct {v$span, v$spanDrawable}, $SPAN-><init>($DRAWABLE)V
        invoke-virtual {v3}, $BUILDER->length()I
        move-result v$spanEnd
        invoke-virtual {v3, v$span, v11, v$spanEnd, v$flagsRegister}, $BUILDER->setSpan(Ljava/lang/Object;III)V
        iget-object v$barHolder, v1, $actionBar
        iget-object v$decorationHolder, v1, $decoration
        invoke-virtual {v$barHolder, v3, v$decorationHolder}, $titleSetter
        nop
    """.trimIndent(), "logo bounds, ImageSpan ownership and title placement")
    val flow = ControlFlow.of(create)
    shape(create.implementation!!.tryBlocks.isEmpty(), "the logo title gained a handler")
    shape(flow.preservesValue(2, logo + 16, 11) && flow.preservesValue(2, logo + 34, 11) &&
        title[2].opcode == Opcode.CONST_4 && title[2].namedRegisters() == listOf(11) && title[2].literal() == 0L,
        "the logo no longer starts its bounds and span at zero")
    val flags = (0 until start).lastOrNull { title[it].writes(flagsRegister) } ?: refuse("no logo span flags")
    shape(title[flags].opcode == Opcode.CONST_16 && title[flags].literal() == 33L &&
        flow.preservesValue(flags, logo + 34, flagsRegister), "the logo's span flags changed or can be overwritten")
    val support = title.indices.singleOrNull { title[it].call()?.origName == "setSupportsHolidayImage" }
        ?: refuse("no unique holiday support call")
    val mode = title[support - 3].field() ?: refuse("no chat list mode gate")
    // The true handed to the bar: v5 from index 64 in 13.3, v13 from index 17 in 13.4.
    val yes = title[support].namedRegisters().getOrNull(1) ?: -1
    val yesAt = (0 until support).lastOrNull { title[it].writes(yes) } ?: -1
    shape(mode.origDefiningClass == create.origDefiningClass && mode.origType == "I" &&
        title[support - 2].opcode == Opcode.IF_NEZ && title[support - 2].namedRegisters() == listOf(3) &&
        flow.normal[support - 2].toSet() == setOf(support - 1, support + 1) &&
        title[support].namedRegisters() == listOf(3, yes) && yesAt >= 0 &&
        flow.preservesValue(yesAt, support, yes) && title[yesAt].opcode == Opcode.CONST_4 && title[yesAt].literal() == 1L,
        "holiday support no longer belongs only to the main chat list")
    val modeRead = start - 57
    // 13.4 reads the mode into v4 here, 13.3 into v3.
    val modeHolder = title[modeRead].namedRegisters().firstOrNull()
    shape(title[modeRead].opcode == Opcode.IGET && title[modeRead].field()?.toString() == mode.toString() &&
        title[modeRead].namedRegisters() == listOf(modeHolder, 1) && title[modeRead + 1].opcode == Opcode.IF_EQZ &&
        title[modeRead + 1].namedRegisters() == listOf(modeHolder) &&
        flow.normal[modeRead + 1].toSet() == setOf(modeRead + 2, modeRead + 8) &&
        flow.normal[modeRead + 7] == listOf(support - 3) && flow.dominates(modeRead + 1, start),
        "the logo is no longer confined to chat list mode zero")
    return HolidayLogoSites(bar, at + 6, at + 79, create, logo + 32, logo + 35, span, overlay, titleType, theme, stub)
}

/** Every method that tells the top bar [bar] draws in that it may wear the hat. */
private fun BytecodePatchContext.holidayScreens(bar: Method): List<Method> {
    val screens = mutableListOf<Method>()
    forEachClassMentioning(Mention.member(bar.definingClass, "setSupportsHolidayImage")) { owner -> if (!owner.origType.startsWith("Lapp/hushtelegram/extension/")) {
        owner.methods.filterTo(screens) { method -> method.body().any { it.setsHolidayImage(bar) } }
    } }
    return screens
}

private fun Instruction.setsHolidayImage(bar: Method) = call()?.let { call ->
    call.origDefiningClass == bar.origDefiningClass && call.origName == "setSupportsHolidayImage" &&
        call.parameterTypes.map(CharSequence::toString) == listOf("Z") && call.origReturnType == "V" } == true

/**
 * True for a build whose chat list writes its title as plain text, which is Plus Messenger: it makes
 * Telegram's title without the logo in it, then puts the open folder's name, or the name picked in
 * Plus's settings, over it before the bar is told it may wear the hat. Telegram's own block draws the
 * hat over any text title, so that build needs the holiday check and no logo bridge. It has no logo
 * title either, so the title emoji and a title of one's own stay out of it.
 */
internal fun BytecodePatchContext.chatListTitleIsText(holiday: HolidayLookSites): Boolean {
    val bar = holiday.readers.single { it.origName == "drawChild" }
    val create = holidayScreens(bar).singleOrNull()?.takeIf { it.origName == "createView" } ?: return false
    val body = create.body()
    if (body.any { it.opcode == Opcode.NEW_INSTANCE && it.reference() == SPAN }) return false
    val support = body.indices.filter { body[it].setsHolidayImage(bar) }.singleOrNull() ?: return false
    // The last title the bar gets before that, with the drawable beside it.
    val set = (0 until support).lastOrNull { at -> body[at].call()?.let { call -> call.origDefiningClass == bar.origDefiningClass &&
        call.parameterTypes.size == 2 && call.parameterTypes[0].toString() == TEXT && call.origReturnType == "V" } == true } ?: return false
    val writes = ControlFlow.of(create).writesReaching(set, body[set].namedRegisters()[1])
    if (writes.isEmpty() || writes.any { at -> at < 1 || body[at].opcode != Opcode.MOVE_RESULT_OBJECT ||
            body[at - 1].call()?.origReturnType != "Ljava/lang/String;" }) return false
    // The stock block: asked for the hat, the bar checks for a text title once and draws the hat over it.
    val drawn = bar.body()
    val ask = drawn.indexOfFirst { it.call()?.toString() == "${holiday.check.definingClass}->${holiday.check.name}()$DRAWABLE" }
    val gate = drawn.indices.filter { drawn[it].opcode == Opcode.INSTANCE_OF && drawn[it].reference() == "Ljava/lang/String;" }.singleOrNull() ?: return false
    val hat = drawn.indexOfFirst { it.call()?.toString() == "$DRAWABLE->draw($CANVAS)V" }
    return ask in 0 until gate && gate < hat
}

/** 13.2's logo loader must be Context.getResources().getDrawable(id).mutate() and nothing else. */
private fun requireLogoLoader(loader: MethodReference) {
    val method = app.morphe.patcher.patch.classDefByOrNull(loader.definingClass)?.methods?.singleOrNull { it.name == loader.name &&
        it.parameterTypes.map(CharSequence::toString) == loader.parameterTypes.map(CharSequence::toString) && it.returnType == loader.returnType }
    shape(method != null && AccessFlags.STATIC.isSet(method.accessFlags) &&
        loader.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I") && loader.returnType == DRAWABLE,
        "the logo loader is no longer a static drawable helper")
    val body = method!!.body()
    shape(body.map { it.opcode } == listOf(Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL,
            Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT) &&
        body[0].reference() == "Landroid/content/Context;->getResources()Landroid/content/res/Resources;" &&
        body[2].reference() == "Landroid/content/res/Resources;->getDrawable(I)$DRAWABLE" &&
        body[4].reference() == "$DRAWABLE->mutate()$DRAWABLE" &&
        body[0].namedRegisters() == listOf(0) && body[2].namedRegisters() == listOf(0, 1) && body[4].namedRegisters() == listOf(0) &&
        listOf(1, 3, 5, 6).all { body[it].namedRegisters() == listOf(0) } && method.implementation!!.registerCount == 2 &&
        method.implementation!!.tryBlocks.isEmpty(),
        "the logo loader no longer loads and mutates the drawable it is given")
}

/** The owned ImageSpan must reach the exact field getText reads, without a String conversion. */
private fun BytecodePatchContext.requireTitleStorage(setter: MethodReference, titleType: String, titleViews: FieldReference) {
    fun method(reference: MethodReference): MutableMethod {
        val methods = tgMutableClassDefBy(reference.definingClass).methods.filter { it.origName == reference.origName &&
            it.parameterTypes.map(CharSequence::toString) == reference.parameterTypes.map(CharSequence::toString) &&
            it.origReturnType == reference.origReturnType }
        shape(methods.size == 1 && AccessFlags.PUBLIC.isSet(methods.single().accessFlags) &&
            !AccessFlags.STATIC.isSet(methods.single().accessFlags) && !AccessFlags.NATIVE.isSet(methods.single().accessFlags) &&
            !AccessFlags.ABSTRACT.isSet(methods.single().accessFlags) && methods.single().body().isNotEmpty(),
            "the logo title forwarding method is no longer callable")
        return methods.single()
    }
    val actionBarSetter = method(setter)
    val body = actionBarSetter.body()
    shape(body.size > 17 && actionBarSetter.implementation!!.registerCount == 7 &&
        actionBarSetter.implementation!!.tryBlocks.isEmpty() && body[0].opcode == Opcode.IGET_OBJECT &&
        body[0].field()?.toString() == titleViews.toString() && body[0].namedRegisters() == listOf(0, 4) &&
        body[1].opcode == Opcode.CONST_4 && body[1].namedRegisters() == listOf(1) && body[1].literal() == 0L &&
        body[15].opcode == Opcode.AGET_OBJECT && body[15].namedRegisters() == listOf(2, 0, 1) &&
        body[16].opcode == Opcode.IPUT_OBJECT && body[16].namedRegisters() == listOf(5, 4) &&
        body[17].opcode == Opcode.INVOKE_VIRTUAL && body[17].namedRegisters() == listOf(2, 5),
        "the logo title no longer forwards unchanged to its first title view")
    ownField(actionBarSetter, body[16], TEXT)
    val flow = ControlFlow.of(actionBarSetter)
    val hidden = ownField(actionBarSetter, body[9], "Z")
    val storedTitle = body[16].field()!!
    val createTitle = body[5].call() ?: refuse("no title view creation")
    shape(createTitle.origDefiningClass == setter.origDefiningClass && createTitle.parameterTypes.map(CharSequence::toString) == listOf("I") &&
        createTitle.origReturnType == "V", "the logo's title view creation changed")
    // Telegram 13.0 copies VISIBLE (0) from v1, the title index it loaded first.
    val forwardingPrefix = """
        iget-object v0, p0, $titleViews
        const/4 v1, 0x0
        if-eqz p1, :title_view
        aget-object v2, v0, v1
        if-nez v2, :title_view
        invoke-virtual {p0, v1}, $createTitle
        :title_view
        aget-object v2, v0, v1
        if-eqz v2, :no_title
        if-eqz p1, :invisible
        iget-boolean v3, p0, $hidden
        if-nez v3, :invisible
        move v3, v1
        goto :visibility
        :invisible
        const/4 v3, 0x4
        :visibility
        invoke-virtual {v2, v3}, $VIEW->setVisibility(I)V
        aget-object v2, v0, v1
        iput-object p1, p0, $storedTitle
        invoke-virtual {v2, p1}, ${body[17].call()}
        :no_title
        nop
    """.trimIndent().toInstructions(actionBarSetter).toList().dropLast(1)
    shape(body.take(18).map(::operation) == forwardingPrefix.map(::operation), "the logo's visible title forwarding changed")
    for ((source, targets) in mapOf(2 to listOf(3, 6), 4 to listOf(5, 6), 7 to listOf(8, 40),
        8 to listOf(9, 13), 10 to listOf(11, 13), 12 to listOf(14))) {
        shape(flow.normal[source].toSet() == targets.toSet(), "the logo title forwarding changed a branch")
    }
    shape(flow.preservesValue(0, 15, 0) && flow.preservesValue(1, 11, 1) && flow.preservesValue(1, 15, 1) && flow.preservesParameter(17, 5) &&
        flow.normal[15] == listOf(16) && flow.normal[16] == listOf(17) && flow.dominates(15, 17),
        "the logo title or its destination can be overwritten before forwarding")
    val forward = body[17].call() ?: refuse("no logo title forwarding call")
    shape(forward.origDefiningClass == titleType && forward.parameterTypes.map(CharSequence::toString) == listOf(TEXT) &&
        forward.origReturnType == "Z", "the logo title no longer reaches the text view as a CharSequence")
    val wrapper = method(forward)
    val nested = wrapper.body().getOrNull(1)?.call() ?: refuse("no logo title storage call")
    shape(nested.origDefiningClass == titleType && nested.parameterTypes.map(CharSequence::toString) == listOf(TEXT, "Z") &&
        nested.origReturnType == "Z", "the logo title storage signature changed")
    val forwarded = answerParameter(wrapper, 2)
    window(wrapper, 0, """
        const/4 v0, 0x0
        invoke-virtual {p0, p1, v0}, $nested
        move-result $forwarded
        return $forwarded
        nop
    """.trimIndent(), "logo title forwarding")
    val storage = method(nested)
    shape(storage.body().size == 16 && storage.implementation!!.tryBlocks.isEmpty(), "the logo text storage shape changed")
    val textField = ownField(storage, storage.body()[0], TEXT)
    val refreshField = ownField(storage, storage.body()[12], "I")
    val refresh = storage.body()[13].call() ?: refuse("no title layout refresh")
    shape(refresh.origDefiningClass == titleType && refresh.parameterTypes.isEmpty() && refresh.origReturnType == "Z",
        "the logo text layout refresh changed")
    val same = answerParameter(storage, 8)
    val updated = answerParameter(storage, 14)
    window(storage, 0, """
        iget-object v0, p0, $textField
        if-nez v0, :existing
        if-eqz p1, :same
        :existing
        if-nez p2, :update
        if-eqz v0, :update
        invoke-virtual {v0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z
        move-result p2
        if-eqz p2, :update
        :same
        const/4 $same, 0x0
        return $same
        :update
        iput-object p1, p0, $textField
        const/16 p1, 0x1f4
        iput p1, p0, $refreshField
        invoke-virtual {p0}, $refresh
        const/4 $updated, 0x1
        return $updated
        nop
    """.trimIndent(), "owned logo CharSequence storage")
    val getter = tgMutableClassDefBy(titleType).methods.single { it.origName == "getText" && it.parameterTypes.isEmpty() }
    window(getter, 0, """
        iget-object v0, p0, $textField
        if-nez v0, :done
        const-string v0, ""
        :done
        return-object v0
        nop
    """.trimIndent(), "owned logo text getter")
}

private fun BytecodePatchContext.runtimeMethod(name: String, parameters: List<String>, result: String,
                                               type: String = HOLIDAY_LOOK): MutableMethod {
    val owner = tgMutableClassDefByOrNull(type) ?: refuse("no logo runtime $type")
    val methods = owner.methods.filter { it.origName == name }
    shape(AccessFlags.PUBLIC.isSet(owner.accessFlags) && methods.size == 1, "no unique public logo runtime $name")
    val method = methods.single()
    shape(method.parameterTypes.map(CharSequence::toString) == parameters && method.origReturnType == result &&
        AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.STATIC.isSet(method.accessFlags) &&
        !AccessFlags.NATIVE.isSet(method.accessFlags) && !AccessFlags.ABSTRACT.isSet(method.accessFlags) && method.body().isNotEmpty(),
        "no callable public static logo runtime $name")
    return method
}

private fun BytecodePatchContext.ownField(method: Method, instruction: Instruction, type: String?): FieldReference {
    val field = instruction.field() ?: refuse("a title field disappeared")
    shape(field.origDefiningClass == method.origDefiningClass && (type == null || field.origType == type) &&
        tgClassDefByOrNull(field.definingClass)?.fields?.count { it.origName == field.origName && it.origType == field.origType &&
            !AccessFlags.STATIC.isSet(it.accessFlags) } == 1, "a title field no longer belongs to its host")
    return field
}

/** Pin every operand and edge, including unused arithmetic results, before adding the alternate path. */
private fun window(method: MutableMethod, start: Int, smali: String, what: String) {
    val expected = smali.toInstructions(method).toList()
    val size = expected.size - 1 // The final nop stands in for the stock instruction just after the window.
    val body = method.body()
    shape(start >= 0 && start + size <= body.size &&
        body.subList(start, start + size).map(::operation) == expected.take(size).map(::operation), "$what changed")
    val trial = MutableMethod(ImmutableMethod(method.definingClass, method.name, method.parameters, method.returnType,
        method.accessFlags, null, null, MutableMethodImplementation(method.implementation!!.registerCount)))
    trial.addInstructions(0, smali)
    val stock = ControlFlow.of(method)
    val pinned = ControlFlow.of(trial)
    for (i in 0 until size) shape(stock.normal[start + i] == pinned.normal[i].map { it + start }, "$what changed a branch")
    for (i in body.indices) if (i !in start until start + size) {
        shape(stock.normal[i].none { it in start + 1 until start + size }, "$what gained an outside entry")
    }
}

/**
 * "p0" when [method]'s instruction at [at] writes this's register, else "p1": 13.4's R8 takes the title
 * view's answers into this, where 13.3 took them into the text. A window pinned with it still pins the rest.
 */
private fun answerParameter(method: MutableMethod, at: Int): String {
    val self = method.implementation!!.registerCount - method.parameterTypes.size - 1
    return if (method.body().getOrNull(at)?.namedRegisters()?.firstOrNull() == self) "p0" else "p1"
}

private fun ControlFlow.dominates(source: Int, use: Int): Boolean {
    val pending = ArrayDeque<Int>()
    val visited = mutableSetOf<Int>()
    pending += 0
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (at == source || !visited.add(at)) continue
        if (at == use) return false
        pending.addAll(normal[at] + exceptional[at])
    }
    return true
}

private fun ControlFlow.preservesParameter(use: Int, register: Int): Boolean {
    val pending = ArrayDeque<Pair<Int, Boolean>>()
    val visited = mutableSetOf<Pair<Int, Boolean>>()
    var reached = false
    pending += 0 to false
    while (pending.isNotEmpty()) {
        val state = pending.removeFirst()
        if (!visited.add(state)) continue
        val (at, changed) = state
        if (at == use) {
            if (changed) return false
            reached = true
        }
        normal[at].forEach { pending += it to (changed || instructions[at].writes(register)) }
        exceptional[at].forEach { pending += it to changed }
    }
    return reached
}

private fun ControlFlow.preservesValue(source: Int, use: Int, register: Int): Boolean {
    if (!dominates(source, use)) return false
    val predecessors = Array(instructions.size) { mutableListOf<Int>() }
    instructions.indices.forEach { at -> (normal[at] + exceptional[at]).forEach { predecessors[it] += at } }
    val pending = ArrayDeque<Int>()
    val reachesUse = mutableSetOf<Int>()
    pending += use
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (at == source || !reachesUse.add(at)) continue
        pending.addAll(predecessors[at])
    }
    val visited = mutableSetOf<Int>()
    pending.addAll(normal[source])
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (at == source || !visited.add(at)) continue
        if (at in reachesUse && instructions[at].writes(register)) return false
        pending.addAll(normal[at] + exceptional[at])
    }
    return use in visited
}

private fun Instruction.writes(register: Int): Boolean {
    val destination = namedRegisters().firstOrNull() ?: return false
    return opcode.setsRegister() && (destination == register || opcode.setsWideRegister() && destination + 1 == register)
}
private fun operation(instruction: Instruction) = listOf(instruction.opcode, instruction.namedRegisters(), instruction.reference(), instruction.literal())
private fun Instruction.literal() = (this as? WideLiteralInstruction)?.wideLiteral
private fun Instruction.reference() = origRef()
private fun Instruction.field() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Method.body() = implementation?.instructions?.toList().orEmpty()
private fun shape(valid: Boolean, reason: String) { if (!valid) refuse(reason) }
private fun refuse(reason: String): Nothing = throw PatchException("Holiday look all year: $reason (before editing)")
