/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.theme

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.requireParameterIntact
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origName
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val LIST_BACKGROUND = "$EXTENSION_PACKAGE/misc/ListBackground;"
internal const val ACTION_BAR_LAYOUT = "Lorg/telegram/ui/ActionBar/ActionBarLayout;"
private const val CONTEXT = "Landroid/content/Context;"
private const val FRAME_LAYOUT = "Landroid/widget/FrameLayout;"
private const val OBJECT = "Ljava/lang/Object;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val LINEAR_GRADIENT = "Landroid/graphics/LinearGradient;"

/**
 * The picture behind the lists (#88): where Telegram works out the colors in use from the theme's
 * own, where getColor answers a key from them, where a page layout makes the holders it slides its
 * screens in, and what the extension's stubs reach.
 */
internal class ListBackgroundSite(
    val refresh: MutableMethod,
    val colors: MutableMethod,
    val colorReturn: Int,
    val colorKey: Int,
    val colorResult: Int,
    val holders: MutableMethod,
    val holderReturn: Int,
    val table: FieldReference,
    val pages: List<FieldReference>,
    val rebuild: Method,
) {
    /** The three hooks, on a copy of each method first so a refusal leaves the app untouched. */
    fun rehearse() = insert(MutableMethod(ImmutableMethod.of(refresh)), MutableMethod(ImmutableMethod.of(colors)),
        MutableMethod(ImmutableMethod.of(holders)))

    fun insert(refreshTarget: MutableMethod = refresh, colorsTarget: MutableMethod = colors, holdersTarget: MutableMethod = holders) {
        refreshTarget.addInstructions(0, "invoke-static {}, $LIST_BACKGROUND->refreshing()V")
        colorsTarget.addInstructionsAtControlFlowLabel(colorReturn, """
            invoke-static {v$colorKey, v$colorResult}, $LIST_BACKGROUND->mark(II)I
            move-result v$colorResult
        """)
        holdersTarget.addInstructionsAtControlFlowLabel(holderReturn, "invoke-static {p0}, $LIST_BACKGROUND->laidOut($OBJECT)V")
    }

    /** Writes the extension's stubs, then the three hooks. */
    fun apply(context: BytecodePatchContext) = with(context) {
        // Colors only: the chat wallpaper stays loaded, as Telegram's own call with messages true leaves it.
        writeStub(LIST_BACKGROUND, "recolor", 2, """
            const/4 v0, 0x0
            const/4 v1, 0x1
            invoke-static {v0, v1}, ${refresh.reference()}
            return-void
        """)
        writeStub(LIST_BACKGROUND, "pages", 4, """
            instance-of v0, p0, $ACTION_BAR_LAYOUT
            if-eqz v0, :none
            check-cast p0, $ACTION_BAR_LAYOUT
            const/4 v0, 0x2
            new-array v0, v0, [Landroid/view/View;
            iget-object v1, p0, ${pages[0]}
            const/4 v2, 0x0
            aput-object v1, v0, v2
            iget-object v1, p0, ${pages[1]}
            const/4 v2, 0x1
            aput-object v1, v0, v2
            return-object v0
            :none
            const/4 v0, 0x0
            return-object v0
        """)
        // Every screen in the stack, the one on top too, then the top one shown again.
        writeStub(LIST_BACKGROUND, "rebuild", 2, """
            instance-of v0, p0, $ACTION_BAR_LAYOUT
            if-eqz v0, :skip
            check-cast p0, $ACTION_BAR_LAYOUT
            const/4 v0, 0x1
            invoke-virtual {p0, v0, v0}, ${rebuild.reference()}
            :skip
            return-void
        """)
        insert()
    }
}

private fun MethodReference.reference() ="$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** A solid bar fade's draw, where it has read its color source's color, and the register holding it. */
internal class BarFadeSite(val draw: MutableMethod, val at: Int, val color: Int) {
    /** The hook, on a copy first so a refusal leaves the app untouched. */
    fun rehearse() = insert(MutableMethod(ImmutableMethod.of(draw)))

    fun insert(target: MutableMethod = draw) {
        val self = target.implementation!!.registerCount - 2
        target.addInstructions(at, """
            invoke-static {v$self, v$color}, $LIST_BACKGROUND->fade(${OBJECT}I)I
            move-result v$color
        """)
    }
}

/**
 * Telegram's solid bar fade (BlurredBackgroundWithFadeDrawable): a Drawable with one static
 * (int, boolean) gradient builder whose alpha steps divide by 285. Its draw takes a fast way for a
 * plain color source: the first instance-of in it checks for one, then casts it and reads its color
 * into the register the builder is handed.
 */
internal fun BytecodePatchContext.resolveBarFade(): BarFadeSite {
    controlHook(LIST_BACKGROUND, "fade", listOf(OBJECT, "I"), "I")
    val found = mutableListOf<Pair<MutableMethod, MethodReference>>()
    forEachClassMentioning(Mention.literal(FADE_DIVISOR) and Mention.reference(LINEAR_GRADIENT)) { cls ->
        if (cls.superclass != DRAWABLE) return@forEachClassMentioning
        val builders = cls.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == LINEAR_GRADIENT &&
                method.parameterTypes.map { it.toString() } == listOf("I", "Z") &&
                method.controlBody().any { it.opcode == Opcode.DIV_INT_LIT16 && (it as WideLiteralInstruction).wideLiteral == FADE_DIVISOR.toLong() }
        }
        if (builders.size != 1) return@forEachClassMentioning
        tgMutableClassDefBy(cls.type).methods.filter { method ->
            method.name == "draw" && !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
                method.parameterTypes.map { it.toString() } == listOf("Landroid/graphics/Canvas;")
        }.forEach { found += it to builders.single() }
    }
    val (draw, builder) = found.controlSingle("bar fade")
    val body = draw.controlBody()
    val check = body.indexOfFirst { it.opcode == Opcode.INSTANCE_OF }
    controlShape(check >= 0 && check + 4 < body.size, "the bar fade no longer checks for a plain color source")
    val tested = (body[check] as TwoRegisterInstruction)
    val source = tested.registerB
    val sourceType = (body[check] as ReferenceInstruction).reference.toString()
    // 13.4 hoists the draw's matrix reads between the check and its test.
    val branch = (check + 1 until body.size).first { body[it].opcode != Opcode.IGET_OBJECT ||
        (body[it] as TwoRegisterInstruction).registerA in setOf(tested.registerA, source) }
    controlShape(branch + 3 < body.size, "the bar fade no longer checks for a plain color source")
    val read = body[branch + 2]
    val readField = read.controlField()
    controlShape(body[branch].opcode == Opcode.IF_EQZ && body[branch].namedRegisters() == listOf(tested.registerA) &&
        body[branch + 1].opcode == Opcode.CHECK_CAST && body[branch + 1].namedRegisters() == listOf(source) &&
        (body[branch + 1] as ReferenceInstruction).reference.toString() == sourceType &&
        read.opcode == Opcode.IGET && (read as TwoRegisterInstruction).registerB == source &&
        readField != null && readField.definingClass == sourceType && readField.type == "I",
        "the bar fade no longer reads its plain color source's color")
    val color = (read as TwoRegisterInstruction).registerA
    val at = branch + 3
    // The color goes to the gradient builder as it was read.
    val built = (at until body.size).firstOrNull { body[it].call()?.reference() == builder.reference() }
    controlShape(built != null && body[built].opcode == Opcode.INVOKE_STATIC && body[built].namedRegisters().first() == color &&
        (at until built).none { i -> body[i].opcode.setsRegister() && (body[i] as? OneRegisterInstruction)?.registerA == color },
        "the bar fade no longer builds its gradient from its source's color")
    val self = draw.implementation!!.registerCount - 2
    controlShape(color < 16 && self < 16 && color != self, "the bar fade's registers don't fit the hook")
    val flow = ControlFlow.of(draw)
    controlShape(flow.normal.withIndex().none { (i, next) -> i != at - 1 && at in next } && flow.exceptional.none { at in it },
        "something jumps into the bar fade's color read")
    draw.requireThisIntact("AMOLED black", listOf(at))
    return BarFadeSite(draw, at, color)
}

/** What the bar fade's gradient builder divides each alpha step by. */
private const val FADE_DIVISOR = 285

/**
 * Where a screen's header has asked whether chat blur is on, before it draws: the register holding
 * the answer, and the ones holding the header itself and the paint it lays over the blur.
 */
internal class GlassHeaderSite(val draw: MutableMethod, val at: Int, val enabled: Int, val header: Int, val over: Int) {
    /** The hook, on a copy first so a refusal leaves the app untouched. */
    fun rehearse() = insert(MutableMethod(ImmutableMethod.of(draw)))

    fun insert(target: MutableMethod = draw) = target.addInstructions(at, """
        invoke-static {v$header, v$over, v$enabled}, $GLASS_HOOK
        move-result v$enabled
    """)
}

internal const val GLASS_HOOK = "$LIST_BACKGROUND->glass($OBJECT" + "Landroid/graphics/Paint;I)Z"

/** drawBlurRect(canvas, y, bounds, scrim), which Plus Messenger gives a flag or two more. */
internal val GLASS_HEADER = listOf("Landroid/graphics/Canvas;", "F", "Landroid/graphics/Rect;", "Landroid/graphics/Paint;")
private const val GLASS_HEADER_PAINT = 3
internal const val CHAT_BLUR_ENABLED = "Lorg/telegram/messenger/SharedConfig;->chatBlurEnabled()Z"

/** Whether [method] draws a header over a blurred copy of what's under it: it takes a bar's bounds and paint and asks about chat blur. */
internal fun drawsGlassHeader(method: Method) = !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" &&
    method.parameterTypes.map { it.toString() }.take(GLASS_HEADER.size) == GLASS_HEADER &&
    method.controlBody().any { it.controlRef() == CHAT_BLUR_ENABLED }

/**
 * Every place Telegram draws a header over its own blurred copy of the rows: the chat list, topics
 * and, on Plus Messenger, the frame every screen shares. Each asks once whether chat blur is on
 * and paints the plain color when it isn't.
 */
internal fun BytecodePatchContext.resolveGlassHeaders(): List<GlassHeaderSite> {
    controlHook(LIST_BACKGROUND, "glass", listOf(OBJECT, "Landroid/graphics/Paint;", "I"), "Z")
    val draws = mutableListOf<MutableMethod>()
    forEachClassMentioning(Mention.member("Lorg/telegram/messenger/SharedConfig;", "chatBlurEnabled")) { cls ->
        if (cls.methods.any(::drawsGlassHeader)) draws += tgMutableClassDefBy(cls.type).methods.filter(::drawsGlassHeader)
    }
    controlShape(draws.isNotEmpty(), "no header asks about chat blur")
    return draws.map { draw ->
        val body = draw.controlBody()
        val asked = body.indices.filter { body[it].controlRef() == CHAT_BLUR_ENABLED }.controlSingle("header's blur check")
        val at = asked + 2
        controlShape(at < body.size && body[asked + 1].opcode == Opcode.MOVE_RESULT, "a header no longer reads its blur check")
        val enabled = body[asked + 1].namedRegisters().single()
        controlShape(body[at].opcode in setOf(Opcode.IF_EQZ, Opcode.IF_NEZ) && body[at].namedRegisters() == listOf(enabled) && enabled < 16,
            "a header no longer acts on its blur check")
        val flow = ControlFlow.of(draw)
        controlShape(flow.normal.withIndex().none { (i, next) -> i != at - 1 && at in next } && flow.exceptional.none { at in it },
            "something jumps past a header's blur check")
        GlassHeaderSite(draw, at, enabled, draw.lowRegisterAt(at, null, flow), draw.lowRegisterAt(at, GLASS_HEADER_PAINT, flow))
    }
}

/**
 * A register below v16 holding [parameter], or `this` for null, at [at]: its own when it's that low,
 * otherwise the one a method with many locals copies it down to first.
 */
private fun Method.lowRegisterAt(at: Int, parameter: Int?, flow: ControlFlow): Int {
    fun intactAt(index: Int) = if (parameter == null) requireThisIntact("AMOLED black", listOf(index))
        else requireParameterIntact("AMOLED black", parameter, listOf(index))
    val own = if (parameter == null) localRegisterCount() else parameterRegisterNumber(parameter)
    if (own < 16) return own.also { intactAt(at) }
    val body = controlBody()
    val copy = (0 until at).filter { i ->
        body[i].opcode in setOf(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) && body[i].namedRegisters()[1] == own &&
            body[i].namedRegisters()[0].let { it < 16 && flow.writesReaching(at, it) == setOf(i) }
    }.controlSingle("header's own copy of its ${if (parameter == null) "view" else "paint"}")
    intactAt(copy)
    return body[copy].namedRegisters()[0]
}

/**
 * Finds every target, or throws naming the first one missing, before anything is changed.
 *
 * Telegram keeps the theme's own colors in one static set, which its theme file reader's result
 * goes into, and copies them into the colors in use in one method that starts by reading that set:
 * refreshThemeColors(background, messages), the only (ZZ)V that does. getColor(key, flags, ...) ends
 * by asking the theme's one (SparseIntArray, int, boolean[]) lookup about the colors in use, a set
 * refreshThemeColors writes, and returning its answer. A page layout makes its holders in
 * setFragmentStack: two page holders, then the sheet holder, each the same FrameLayout built from
 * the context and the layout. rebuildAllFragmentViews is its one (ZZ)V that clears each screen's views.
 */
internal fun BytecodePatchContext.resolveListBackground(reader: Method): ListBackgroundSite {
    requireStatusMethod("listBackground")
    controlHook(LIST_BACKGROUND, "refreshing", emptyList(), "V")
    controlHook(LIST_BACKGROUND, "mark", listOf("I", "I"), "I")
    controlHook(LIST_BACKGROUND, "laidOut", listOf(OBJECT), "V")
    controlHook(LIST_BACKGROUND, "recolor", emptyList(), "V")
    controlHook(LIST_BACKGROUND, "pages", listOf(OBJECT), "[Landroid/view/View;")
    controlHook(LIST_BACKGROUND, "rebuild", listOf(OBJECT), "V")

    val theme = tgMutableClassDefBy(reader.definingClass)
    val readerCall = "${reader.definingClass}->${reader.name}("

    // The theme's own set: what the reader's result is stored in.
    val stored = theme.methods.flatMap { method ->
        val body = method.controlBody()
        body.indices.mapNotNull { i ->
            val call = body[i].call()?.takeIf { body[i].opcode == Opcode.INVOKE_STATIC && it.toString().startsWith(readerCall) }
            val result = body.getOrNull(i + 1)?.takeIf { call != null && it.opcode == Opcode.MOVE_RESULT_OBJECT }?.namedRegisters()?.single()
            body.getOrNull(i + 2)?.takeIf { result != null && it.opcode == Opcode.SPUT_OBJECT && it.namedRegisters() == listOf(result) }?.controlField()
        }
    }
    val table = stored.distinctBy { it.toString() }.controlSingle("theme's own color set")
    controlShape(table.type == SPARSE_INT_ARRAY && table.definingClass == theme.type, "the theme's own color set moved")
    requireReachable(table.toString(), static = true)

    // refreshThemeColors starts by copying that set, and nothing jumps back to its start.
    val refresh = theme.methods.filter { method ->
        val body = method.controlBody()
        AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.map { it.toString() } == listOf("Z", "Z") &&
            method.returnType == "V" && body.size > 2 && body[0].opcode == Opcode.SGET_OBJECT &&
            body[0].controlField()?.toString() == table.toString() &&
            body[1].call()?.let { it.name == "clone" && it.definingClass == SPARSE_INT_ARRAY } == true &&
            body[1].namedRegisters() == body[0].namedRegisters()
    }.controlSingle("theme color refresh")
    controlShape(AccessFlags.PUBLIC.isSet(refresh.accessFlags) && AccessFlags.PUBLIC.isSet(theme.accessFlags),
        "the theme color refresh can't be called from outside Telegram's theme code")
    controlShape(ControlFlow.of(refresh).normal.none { 0 in it }, "something jumps back to the start of the theme color refresh")

    // getColor's last step: the lookup about the colors in use, whose answer it returns.
    val lookup = theme.methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "I" &&
            method.parameterTypes.map { it.toString() } == listOf(SPARSE_INT_ARRAY, "I", "[Z")
    }.controlSingle("theme color lookup").reference()
    val written = refresh.controlBody().filter { it.opcode == Opcode.SPUT_OBJECT }.mapNotNull { it.controlField()?.toString() }.toSet()
    val answers = theme.methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "I" &&
            method.parameterTypes.map { it.toString() }.sorted() == listOf("I", "Z", "[Z")
    }.flatMap { method ->
        val body = method.controlBody()
        body.indices.mapNotNull { i ->
            val inUse = body[i].takeIf { it.opcode == Opcode.SGET_OBJECT }?.controlField() ?: return@mapNotNull null
            val asked = body.getOrNull(i + 1)?.takeIf { it.opcode == Opcode.INVOKE_STATIC && it.call()?.reference() == lookup }
                ?.namedRegisters() ?: return@mapNotNull null
            val result = body.getOrNull(i + 2)?.takeIf { it.opcode == Opcode.MOVE_RESULT }?.namedRegisters()?.single() ?: return@mapNotNull null
            if (body.getOrNull(i + 3)?.takeIf { it.opcode == Opcode.RETURN }?.namedRegisters() != listOf(result)) return@mapNotNull null
            if (inUse.toString() !in written || inUse.toString() == table.toString() || asked.first() != body[i].namedRegisters().single()) null
            else Triple(method, i + 3, asked[1] to result)
        }
    }
    val (colorMethod, colorReturn, colorRegisters) = answers.controlSingle("theme getColor")
    val (colorKey, colorResult) = colorRegisters
    val colorParameters = colorMethod.parameterTypes.map { it.toString() }
    val keyParameter = colorMethod.implementation!!.registerCount - colorParameters.size + colorParameters.indexOf("I")
    controlShape(colorKey == keyParameter && colorKey != colorResult && colorKey < 16 && colorResult < 16,
        "the theme getColor no longer asks about its own key")
    val colorFlow = ControlFlow.of(colorMethod)
    controlShape(colorFlow.normal.withIndex().none { (at, next) -> at != colorReturn - 1 && colorReturn in next } &&
        colorFlow.exceptional.none { colorReturn in it }, "something jumps to the theme getColor's return")

    // The page layout and the holders it makes.
    val layout = tgMutableClassDefByOrNull(ACTION_BAR_LAYOUT)
    controlShape(layout != null && AccessFlags.PUBLIC.isSet(layout.accessFlags), "the page layout is missing")
    val holders = layout!!.methods.filter { it.origName == "setFragmentStack" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/util/List;") }
        .controlSingle("page layout's holder setup")
    val body = holders.controlBody()
    val made = body.indices.mapNotNull { i ->
        val type = body[i].takeIf { it.opcode == Opcode.NEW_INSTANCE }?.let { (it as ReferenceInstruction).reference.toString() }
            ?: return@mapNotNull null
        val built = body.getOrNull(i + 1)?.call()
        val kept = body.getOrNull(i + 2)?.controlField()
        if (built == null || kept == null || body[i + 1].opcode != Opcode.INVOKE_DIRECT || built.definingClass != type || built.name != "<init>" ||
            built.parameterTypes.map { it.toString() } != listOf(CONTEXT, ACTION_BAR_LAYOUT) ||
            body[i + 2].opcode != Opcode.IPUT_OBJECT || kept.definingClass != ACTION_BAR_LAYOUT || kept.type != type ||
            body[i + 2].namedRegisters().first() != body[i].namedRegisters().single()) null
        else kept
    }
    // The bottom tabs bar is built the same way when the layout has one; the holders are the one type built three times.
    val trios = made.groupBy { it.type }.values.filter { it.size == 3 }
    controlShape(made.size <= 4 && trios.size == 1 && trios[0].map { it.name }.distinct().size == 3,
        "the page layout no longer makes two page holders and a sheet holder")
    val holderFields = trios[0]
    controlShape(tgClassDefByOrNull(holderFields[0].type)?.superclass == FRAME_LAYOUT, "the page holders are no longer FrameLayouts")
    val pages = holderFields.take(2)
    pages.forEach { requireReachable(it.toString(), static = false) }
    val returns = body.indices.filter { body[it].opcode == Opcode.RETURN_VOID }
    val holderReturn = returns.controlSingle("page layout's holder setup's return")
    holders.requireThisIntact("AMOLED black", listOf(holderReturn))

    // rebuildAllFragmentViews.
    val rebuild = layout.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.map { it.toString() } == listOf("Z", "Z") && method.returnType == "V" &&
            method.controlBody().any { it.opcode == Opcode.INVOKE_VIRTUAL && it.call()?.let { c -> c.name == "clearViews" && c.parameterTypes.isEmpty() } == true }
    }.controlSingle("page layout rebuild")
    controlShape(AccessFlags.PUBLIC.isSet(rebuild.accessFlags) && !AccessFlags.ABSTRACT.isSet(rebuild.accessFlags),
        "the page layout rebuild can't be called from outside it")

    return ListBackgroundSite(refresh, colorMethod, colorReturn, colorKey, colorResult, holders, holderReturn, table, pages, rebuild)
}
