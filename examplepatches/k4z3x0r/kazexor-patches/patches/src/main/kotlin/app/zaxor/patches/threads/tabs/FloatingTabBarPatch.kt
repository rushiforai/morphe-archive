/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 457 (2026-12-05).
 */
package app.zaxor.patches.threads.tabs

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.ads.descriptor
import app.zaxor.patches.threads.feed.swipesearch.TABS_NOTE
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.classesNoted
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.freeLocalsAt
import app.zaxor.patches.threads.misc.extension.holdsNote
import app.zaxor.patches.threads.misc.extension.parameterRegisterNumber
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.extension.writeStub
import app.zaxor.patches.threads.misc.settings.EXTENSION_ROOT
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.ControlFlow
import app.zaxor.patches.threads.util.RegisterLiveness
import app.zaxor.patches.threads.util.findMutableMethodOf
import app.zaxor.patches.threads.util.getReference
import app.zaxor.patches.threads.util.namedRegisters
import app.zaxor.patches.threads.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FLOATING_PATCH = "Floating tab bar"
internal const val FLOATING_TAB_BAR = "$EXTENSION_PACKAGE/tabs/FloatingTabBar;"
internal const val OVERLAY_HOOK = "$FLOATING_TAB_BAR->overlay(I)Z"
internal const val BAR_COLOR_HOOK = "$FLOATING_TAB_BAR->barColor(J)J"
internal const val PILL_HOOK = "$FLOATING_TAB_BAR->pill(Ljava/lang/Object;)Ljava/lang/Object;"
internal const val TAB_HOOK = "$FLOATING_TAB_BAR->tab(Ljava/lang/Object;I)Ljava/lang/Object;"

/** Threads' design tokens, kept by name: its shapes, and its spacing. */
internal const val TDS_SHAPE = "Lcom/instagram/barcelona/tds/tokens/TdsShape;"
internal const val TDS_SPACING = "Lcom/instagram/barcelona/tds/tokens/TdsSpacing;"

/** The test tag Threads gives its bottom bar, held only by the function that draws it. */
internal const val BOTTOM_BAR_TAG = "tabs_bottom_bar"

/** The start of the kept names of the lambdas the tabs screen makes. */
internal const val TABS_SCREEN_LAMBDA = "Lcom/instagram/barcelona/mainactivity/tabsscreen/BarcelonaMainTabsScreenKt\$BarcelonaMainTabsScreen\$"

private const val MUTABLE_STATE = "Landroidx/compose/runtime/MutableState;"
private const val JAVA_STRING = "Ljava/lang/String;"
private const val JAVA_OBJECT = "Ljava/lang/Object;"

/**
 * The mask bit Compose's `graphicsLayer` defaults its sixth parameter, the shadow's elevation,
 * with: one bit per parameter, in the order the function declares them.
 */
internal const val SHADOW_DEFAULT = 0x20

/** In the graphics layer function: the shadow's elevation, the defaults mask and the clip flag, as parameters and as call slots. */
private const val SHADOW_PARAMETER = 7
private const val MASK_PARAMETER = 10
private const val CLIP_SLOT = 13

/**
 * Where the patch goes in, all found and checked before anything changes.
 *
 * In the tabs [screen], the `if-eqz` at [gate] on [gateRegister], Threads' flag for the bar laid
 * over the screen. In the screen's [content], the background call at [background] whose color
 * starts at [colorRegister], and the bottom bar's call at [barCall] with its modifier in
 * [barModifierRegister]. In the bar's tab [loop], the tab button's call at [buttonCall], whose
 * modifier is in [tabModifierRegister] and whose selected flag is in [selectedRegister]; the
 * hook there borrows the two locals in [tabLocals].
 */
internal class FloatingTabBarSites(
    val screen: Method,
    val gate: Int,
    val gateRegister: Int,
    val content: Method,
    val background: Int,
    val colorRegister: Int,
    val barCall: Int,
    val barModifierRegister: Int,
    val loop: Method,
    val buttonCall: Int,
    val tabModifierRegister: Int,
    val selectedRegister: Int,
    val tabLocals: List<Int>,
    val modifier: String,
    val shape: String,
    val padding: MethodReference,
    val layer: MethodReference,
    val layerMask: Int,
    val paint: MethodReference,
    val pillShape: String,
)

/**
 * Floats the bottom tab bar over the feed as a rounded pill that slides away while you scroll
 * down (#30).
 *
 * Threads already has a mode for its bar where the bar lies over the screen instead of below it.
 * The feed scrolls on underneath and its last post stops above the bar. The bar is pushed off the
 * bottom as you scroll down and comes back as you scroll up. A server flag decides who gets it,
 * read once where the tabs screen lays itself out: false, and the bar sits below the screen and
 * the bar's hiding state isn't even made. The extension is asked for that flag right before its
 * check, and answers yes while the switch is on.
 *
 * In that mode Threads paints the bar edge to edge in the theme's bar color, then hands the bar's
 * modifier to the function that draws the bar. The color goes through the extension, which keeps it
 * and answers transparent, and so does the modifier, which gets the pill added at its end: a margin,
 * a shadow, a ring and a see-through fill of the theme's color. In the bar, each tab's modifier
 * goes through the extension with whether it's the tab you're on, which gets a rounded highlight.
 *
 * Compose's functions are obfuscated, so the extension calls them through stubs the patch writes:
 * the padding the bar function uses with Threads' spacing token, the background the overlaid bar is
 * painted with, the graphics layer Threads' clip calls, and the fully rounded TdsShape. Everything
 * is found by what it is: the tabs screen by its Compose note and the bar's hiding state by the kept
 * lambda the screen hands it to; the overlaid bar's branch by TdsShape.none's clip, a background and
 * the call of the bar, the one function naming "tabs_bottom_bar"; the tab loop by its call of the
 * function carrying the tab button's note. The graphics layer has to default its sixth parameter
 * with the mask bit Compose gives the shadow's elevation. Anything else is refused before anything
 * changes.
 */
@Suppress("unused")
val floatingTabBarPatch = bytecodePatch(
    name = FLOATING_PATCH,
    description = "Turns the tab bar at the bottom into a rounded, see-through bar that floats over your feed, with " +
        "the tab you're on highlighted. It slides away as you scroll down and comes back when you scroll up. " +
        "Starts off. Turn it on in Threads X0R settings > Appearance.",
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("floatingTabBar")
        val sites = floatingTabBarSites()
        writeStub(
            FLOATING_TAB_BAR, "padding", 4,
            """
                check-cast p0, ${sites.modifier}
                invoke-static { p0, p1, p2 }, ${sites.padding.descriptor()}
                move-result-object v0
                return-object v0
            """,
        )
        writeStub(
            FLOATING_TAB_BAR, "layer", 17,
            """
                move-object/from16 v0, p0
                check-cast v0, ${sites.modifier}
                move-object/from16 v1, p1
                check-cast v1, ${sites.shape}
                const/4 v2, 0x0
                const/4 v3, 0x0
                const/4 v4, 0x0
                const/4 v5, 0x0
                const/4 v6, 0x0
                move/from16 v7, p2
                const/4 v8, 0x0
                const/4 v9, 0x0
                const v10, ${sites.layerMask}
                const-wide/16 v11, 0x0
                const/4 v13, 0x1
                invoke-static/range { v0 .. v13 }, ${sites.layer.descriptor()}
                move-result-object v0
                return-object v0
            """,
        )
        writeStub(
            FLOATING_TAB_BAR, "paint", 5,
            """
                check-cast p0, ${sites.modifier}
                check-cast p1, ${sites.shape}
                invoke-static { p0, p1, p2, p3 }, ${sites.paint.descriptor()}
                move-result-object v0
                return-object v0
            """,
        )
        writeStub(
            FLOATING_TAB_BAR, "pillShape", 1,
            """
                sget-object v0, ${sites.pillShape}
                return-object v0
            """,
        )

        val gate = sites.gateRegister
        mutableClassDefBy(sites.screen.definingClass).findMutableMethodOf(sites.screen).addInstructions(
            sites.gate,
            """
                invoke-static/range { v$gate .. v$gate }, $OVERLAY_HOOK
                move-result v$gate
            """,
        )
        // The later instruction first, so the earlier one's index still holds.
        val content = mutableClassDefBy(sites.content.definingClass).findMutableMethodOf(sites.content)
        val bar = sites.barModifierRegister
        content.addInstructions(
            sites.barCall,
            """
                invoke-static/range { v$bar .. v$bar }, $PILL_HOOK
                move-result-object v$bar
                check-cast v$bar, ${sites.modifier}
            """,
        )
        val color = sites.colorRegister
        content.addInstructions(
            sites.background,
            """
                invoke-static/range { v$color .. v${color + 1} }, $BAR_COLOR_HOOK
                move-result-wide v$color
            """,
        )
        val (held, selected) = sites.tabLocals
        val tab = sites.tabModifierRegister
        mutableClassDefBy(sites.loop.definingClass).findMutableMethodOf(sites.loop).addInstructions(
            sites.buttonCall,
            """
                move-object/from16 v$held, v$tab
                move/from16 v$selected, v${sites.selectedRegister}
                invoke-static { v$held, v$selected }, $TAB_HOOK
                move-result-object v$tab
                check-cast v$tab, ${sites.modifier}
            """,
        )
        enableStatus("floatingTabBar")
    }
}

/** The overlaid bar's branch: TdsShape.none's clip at [none], the background at [background], the bar's call at [call]. */
private class OverlayBranch(
    val content: Method,
    val none: Int,
    val clip: MethodReference,
    val background: Int,
    val paint: MethodReference,
    val call: Int,
)

/** Finds and checks everything the hooks and stubs need, changing nothing. */
internal fun BytecodePatchContext.floatingTabBarSites(): FloatingTabBarSites {
    val tagged = mutableListOf<Method>()
    val noneReaders = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions ?: return@forEach
            var tag = false
            var none = false
            for (instruction in code) {
                if (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) {
                    if (instruction.getReference<StringReference>()?.string == BOTTOM_BAR_TAG) tag = true
                } else if (instruction.opcode == Opcode.SGET_OBJECT) {
                    if (instruction.getReference<FieldReference>()?.isNoneShape() == true) none = true
                }
            }
            if (tag) tagged += method
            if (none) noneReaders += method
        }
    }
    val bar = tagged.distinctBy { it.descriptor() }
        .singleOrPatchException("$FLOATING_PATCH: the bottom bar, the method naming \"$BOTTOM_BAR_TAG\"")
    if (!AccessFlags.STATIC.isSet(bar.accessFlags)) {
        throw PatchException("$FLOATING_PATCH: the bottom bar ${bar.descriptor()} isn't a static function")
    }
    val branch = noneReaders.distinctBy { it.descriptor() }.flatMap { it.overlayBranches(bar) }
        .singleOrPatchException("$FLOATING_PATCH: the overlaid bar, TdsShape.none's clip, then one background, then the bottom bar")
    val modifier = branch.clip.returnType
    val shape = branch.clip.parameterTypes[1].toString()

    // The bar's modifier, the one parameter of the modifier type.
    val barModifier = bar.parameterTypes.withIndex().filter { it.value.toString() == modifier }.map { it.index }
        .singleOrPatchException("$FLOATING_PATCH: the bottom bar's modifier parameter")
    val content = branch.content
    val contentCode = content.code()
    val barModifierRegister = contentCode[branch.call].namedRegisters()[bar.slotOf(barModifier)]
    val colorSlots = contentCode[branch.background].namedRegisters()
    val colorRegister = colorSlots[branch.paint.slotOf(2)]
    if (colorSlots[branch.paint.slotOf(2) + 1] != colorRegister + 1) {
        throw PatchException("$FLOATING_PATCH: the overlaid bar's color isn't in a register pair")
    }
    requireByteRegister(colorRegister + 1, "the overlaid bar's color")
    requireByteRegister(barModifierRegister, "the bottom bar's modifier")
    content.requireStraightInto(branch.background, "the overlaid bar's background")
    content.requireStraightInto(branch.call, "the call of the bottom bar")
    content.requireUnreadAfter(branch.background, setOf(colorRegister, colorRegister + 1), "the overlaid bar's color")
    content.requireUnreadAfter(branch.call, setOf(barModifierRegister), "the bottom bar's modifier")

    val padding = bar.spacingPadding(modifier)
    val (layer, layerMask) = shadowLayer(branch.clip, modifier, shape)
    val full = classDefByOrNull(TDS_SHAPE)?.fields?.singleOrNull {
        it.name == "full" && it.type == shape && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("$FLOATING_PATCH: $TDS_SHAPE has no static shape named full")

    val (screen, gate) = collapseGate()
    val gateRegister = (screen.code()[gate] as OneRegisterInstruction).registerA

    val loop = tabLoop(bar, modifier)
    return FloatingTabBarSites(
        screen, gate, gateRegister,
        content, branch.background, colorRegister, branch.call, barModifierRegister,
        loop.method, loop.call, loop.modifierRegister, loop.selectedRegister, loop.locals,
        modifier, shape, padding, layer, layerMask, branch.paint,
        "$TDS_SHAPE->${full.name}:${full.type}",
    )
}

private fun FieldReference.isNoneShape() = definingClass == TDS_SHAPE && name == "none"

private fun Method.code(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

private fun Instruction.staticCall(): MethodReference? =
    if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) getReference<MethodReference>() else null

private fun MethodReference.parameters(): List<String> = parameterTypes.map { it.toString() }

private fun MethodReference.same(other: MethodReference) = descriptor() == other.descriptor()

/** Where parameter [index] of this static method starts among a call's registers, a long or double taking two. */
private fun MethodReference.slotOf(index: Int): Int = parameterTypes.take(index).sumOf { it.slots() }

private fun CharSequence.slots(): Int = if (toString() == "J" || toString() == "D") 2 else 1

/** The type in register slot [slot] of a call of this constructor, `this` in slot 0. Null past its parameters. */
private fun MethodReference.typeAtSlot(slot: Int): String? {
    if (slot == 0) return definingClass
    var at = 1
    for (type in parameterTypes) {
        if (slot < at + type.slots()) return type.toString()
        at += type.slots()
    }
    return null
}

/** Throws unless [register] fits the 8-bit operand of a `move-result` or a `check-cast`. */
private fun requireByteRegister(register: Int, what: String) {
    if (register > 255) throw PatchException("$FLOATING_PATCH: $what is in v$register, past what a move-result can name")
}

/**
 * Each branch of this method that clips a modifier to TdsShape.none, then paints it with one
 * background of a shape and a color, then hands it to [bar]: the overlaid bar's shape in Threads.
 */
private fun Method.overlayBranches(bar: MethodReference): List<OverlayBranch> {
    val code = code()
    return code.indices.mapNotNull { none ->
        if (code[none].opcode != Opcode.SGET_OBJECT || none + 1 >= code.size) return@mapNotNull null
        val field = code[none].getReference<FieldReference>()?.takeIf { it.isNoneShape() } ?: return@mapNotNull null
        val clip = code[none + 1].staticCall() ?: return@mapNotNull null
        val modifier = clip.returnType
        if (clip.parameters() != listOf(modifier, field.type) ||
            code[none + 1].namedRegisters()[1] != (code[none] as OneRegisterInstruction).registerA
        ) {
            return@mapNotNull null
        }
        val call = (none + 2 until code.size).firstOrNull { code[it].staticCall()?.same(bar) == true }
            ?: return@mapNotNull null
        val backgrounds = (none + 2 until call).filter { at ->
            code[at].staticCall()?.let { it.returnType == modifier && it.parameters() == listOf(modifier, field.type, "J") } == true
        }
        val background = backgrounds.singleOrNull() ?: return@mapNotNull null
        OverlayBranch(this, none, clip, background, code[background].staticCall()!!, call)
    }
}

/**
 * The padding the bottom bar gives its tabs: its one static call taking a modifier and two sizes,
 * the first of them read from one of Threads' TdsSpacing tokens.
 */
private fun Method.spacingPadding(modifier: String): MethodReference {
    val code = code()
    val at = code.indices.filter { index ->
        code[index].staticCall()?.let { it.returnType == modifier && it.parameters() == listOf(modifier, "F", "F") } == true
    }.singleOrPatchException("$FLOATING_PATCH: the bottom bar's padding, its one call taking a modifier and two sizes")
    val size = code[at].namedRegisters()[1]
    val source = (at - 1 downTo 0).firstOrNull { code[it].writes(size) }?.let { code[it] }
    val token = source?.takeIf { it.opcode == Opcode.SGET }?.getReference<FieldReference>()
    if (token == null || token.definingClass != TDS_SPACING || token.type != "F") {
        throw PatchException("$FLOATING_PATCH: the bottom bar's padding in ${descriptor()} isn't sized by a TdsSpacing token")
    }
    return code[at].staticCall()!!
}

/**
 * The graphics layer Threads' [clip] calls, with the defaults mask that clip passes less the
 * shadow's bit, so a call with an elevation gets a shadow and otherwise does what the clip does.
 * The layer's own body has to default its sixth size with [SHADOW_DEFAULT], the bit Compose gives
 * the shadow's elevation, and the clip has to pass that bit, a shape and true for clipping.
 */
private fun BytecodePatchContext.shadowLayer(clip: MethodReference, modifier: String, shape: String): Pair<MethodReference, Int> {
    val body = classDefBy(clip.definingClass).methods.singleOrNull { it.same(clip) }
        ?: throw PatchException("$FLOATING_PATCH: ${clip.descriptor()} isn't in its class")
    val code = body.code()
    if (code.any { it is OffsetInstruction }) {
        throw PatchException("$FLOATING_PATCH: the clip ${clip.descriptor()} branches")
    }
    val at = code.indices.filter { code[it].staticCall() != null }
        .singleOrPatchException("$FLOATING_PATCH: the call in the clip ${clip.descriptor()}")
    val layer = code[at].staticCall()!!
    val expected = listOf(modifier, shape) + List(7) { "F" } + listOf("I", "I", "J", "Z")
    if (layer.parameters() != expected || layer.returnType != modifier) {
        throw PatchException("$FLOATING_PATCH: the clip calls ${layer.descriptor()}, not a graphics layer of a shape, seven sizes and a mask")
    }
    val passed = code[at].namedRegisters()
    val mask = code.constantAt(at, passed[layer.slotOf(MASK_PARAMETER)])
    val clips = code.constantAt(at, passed[CLIP_SLOT])
    if (mask == null || clips != 1) {
        throw PatchException("$FLOATING_PATCH: the clip ${clip.descriptor()} doesn't pass a constant mask and true for clipping")
    }
    if ((mask and SHADOW_DEFAULT) == 0 || (mask and (1 shl 11)) != 0 || (mask and (1 shl 12)) != 0) {
        throw PatchException("$FLOATING_PATCH: the clip's mask ${Integer.toHexString(mask)} doesn't leave the shadow to its default")
    }
    val function = classDefBy(layer.definingClass).methods.singleOrNull { it.same(layer) }
        ?: throw PatchException("$FLOATING_PATCH: ${layer.descriptor()} isn't in its class")
    val bit = function.defaultBit(SHADOW_PARAMETER, MASK_PARAMETER)
    if (bit != SHADOW_DEFAULT) {
        throw PatchException("$FLOATING_PATCH: ${layer.descriptor()} defaults its sixth size with ${bit?.let { Integer.toHexString(it) }}, " +
            "not the shadow's ${Integer.toHexString(SHADOW_DEFAULT)}")
    }
    return layer to (mask and SHADOW_DEFAULT.inv())
}

/** The constant the last write of [register] before [at] loads, through plain moves. Null if it isn't one. */
private fun List<Instruction>.constantAt(at: Int, register: Int): Int? {
    var held = register
    for (index in at - 1 downTo 0) {
        val instruction = this[index]
        if (!instruction.writes(held)) continue
        when (instruction.opcode) {
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> return (instruction as NarrowLiteralInstruction).narrowLiteral
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16 -> held = (instruction as TwoRegisterInstruction).registerB
            else -> return null
        }
    }
    return null
}

/**
 * The defaults mask bit that, in this `$default` function, puts parameter [parameter] back to
 * zero: an `and-int/lit` of the mask parameter [mask], or a plain copy of it, tested by `if-eqz`,
 * then a zero loaded over the parameter or a copy of it. Null unless exactly one bit does.
 */
private fun Method.defaultBit(parameter: Int, mask: Int): Int? {
    val code = code()
    val held = code.copiesOf(parameterRegisterNumber(parameter))
    val masks = code.copiesOf(parameterRegisterNumber(mask))
    return (0 until code.size - 2).mapNotNull { at ->
        val masked = code[at]
        if (masked.opcode != Opcode.AND_INT_LIT8 && masked.opcode != Opcode.AND_INT_LIT16) return@mapNotNull null
        if ((masked as TwoRegisterInstruction).registerB !in masks) return@mapNotNull null
        val test = code[at + 1]
        if (test.opcode != Opcode.IF_EQZ || (test as OneRegisterInstruction).registerA != masked.registerA) return@mapNotNull null
        val reset = code[at + 2]
        if (reset !is NarrowLiteralInstruction || reset.narrowLiteral != 0 || reset.opcode !in CONSTANTS ||
            (reset as OneRegisterInstruction).registerA !in held
        ) {
            return@mapNotNull null
        }
        (masked as NarrowLiteralInstruction).narrowLiteral
    }.singleOrNull()
}

private val CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)
private val MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
private val OBJECT_MOVES = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/** [register] and every register the code copies it into with a plain move. */
private fun List<Instruction>.copiesOf(register: Int): Set<Int> =
    setOf(register) + filter { it.opcode in MOVES && (it as TwoRegisterInstruction).registerB == register }
        .map { (it as TwoRegisterInstruction).registerA }

/** Whether this instruction writes [register] (or the pair starting below it). */
private fun Instruction.writes(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val destination = (this as? OneRegisterInstruction)?.registerA ?: return false
    return destination == register || (opcode.setsWideRegister() && destination + 1 == register)
}

/** Throws unless the only way into [index] is falling from the instruction above, which doesn't branch. */
private fun Method.requireStraightInto(index: Int, what: String) {
    val flow = ControlFlow.of(this)
    val into = flow.instructions.indices.filter { from -> index in flow.normal[from] || index in flow.exceptional[from] }
    if (index == 0 || into != listOf(index - 1) || flow.instructions[index - 1] is OffsetInstruction) {
        throw PatchException("$FLOATING_PATCH: $what at instruction $index in ${descriptor()} is reached from $into, " +
            "not only by falling from the instruction above")
    }
}

/** Throws unless nothing after instruction [index] reads [registers] before writing them, so the hook may change them. */
private fun Method.requireUnreadAfter(index: Int, registers: Set<Int>, what: String) {
    val live = RegisterLiveness.of(this).liveInto(index + 1).filter { it in registers }
    if (live.isNotEmpty()) {
        throw PatchException("$FLOATING_PATCH: ${descriptor()} reads $what again after instruction $index")
    }
}

/**
 * The tabs screen's check that makes the bar's hiding state, or leaves it null: a static call
 * answering that state, a null loaded, an `if-eqz` on Threads' flag over a move of the state. The
 * state's type is the one the screen hands a kept lambda of its own, with a MutableState and a String.
 * The flag also has to reach the screen's content unchanged, where it lays the bar over the screen.
 */
private fun BytecodePatchContext.collapseGate(): Pair<Method, Int> {
    val screens = classesNoted(TABS_NOTE).flatMap { it.methods }.distinctBy { it.descriptor() }.filter { it.holdsNote(TABS_NOTE) }
    val gates = screens.flatMap { screen -> screen.collapseGates().map { screen to it } }
    val (screen, gate) = gates.singleOrPatchException("$FLOATING_PATCH: the tabs screen's check that makes the bar's hiding state")
    screen.requireStraightInto(gate, "the check of the bar's hiding state")
    val code = screen.code()
    val flag = (code[gate] as OneRegisterInstruction).registerA
    val rewritten = (gate + 1 until code.size).filter { code[it].writes(flag) }
    if (rewritten.isNotEmpty()) {
        throw PatchException("$FLOATING_PATCH: ${screen.descriptor()} writes the bar's flag v$flag again at $rewritten")
    }
    // Handed on as a boolean, so the hook's int parameter takes what the check reads.
    val handed = (gate + 1 until code.size).any { at ->
        val made = code[at].takeIf { it.opcode == Opcode.INVOKE_DIRECT_RANGE }?.getReference<MethodReference>()
        made != null && made.name == "<init>" && code[at].namedRegisters().withIndex().any { (slot, register) ->
            register == flag && made.typeAtSlot(slot) == "Z"
        }
    }
    if (!handed) throw PatchException("$FLOATING_PATCH: ${screen.descriptor()} never hands the bar's flag v$flag on as a boolean")
    return screen to gate
}

/** The `if-eqz` instructions in this tabs screen that keep the bar's hiding state or leave it null. */
private fun Method.collapseGates(): List<Int> {
    val code = code()
    val states = code.mapNotNull { instruction ->
        val made = instruction.takeIf { it.opcode == Opcode.INVOKE_DIRECT || it.opcode == Opcode.INVOKE_DIRECT_RANGE }
            ?.getReference<MethodReference>() ?: return@mapNotNull null
        val takes = made.parameters()
        if (made.name != "<init>" || !made.definingClass.startsWith(TABS_SCREEN_LAMBDA) || takes.size != 4 ||
            takes[0] != MUTABLE_STATE || takes[2] != JAVA_STRING
        ) {
            return@mapNotNull null
        }
        takes[1]
    }.toSet()
    val state = states.singleOrNull() ?: return emptyList()
    val flow = ControlFlow.of(this)
    return (3 until code.size - 1).filter { at ->
        val test = code[at]
        val empty = code[at - 1]
        val keep = code[at + 1]
        test.opcode == Opcode.IF_EQZ && empty.opcode in CONSTANTS && (empty as NarrowLiteralInstruction).narrowLiteral == 0 &&
            keep.opcode in OBJECT_MOVES && (keep as TwoRegisterInstruction).registerA == (empty as OneRegisterInstruction).registerA &&
            code[at - 2].opcode == Opcode.MOVE_RESULT_OBJECT && (code[at - 2] as OneRegisterInstruction).registerA == keep.registerB &&
            code[at - 3].staticCall()?.returnType == state &&
            flow.normal[at].toSet() == setOf(at + 1, at + 2)
    }
}

/** The bar's call of its tab button, with what the hook there reads and borrows. */
private class TabLoop(
    val method: Method,
    val call: Int,
    val modifierRegister: Int,
    val selectedRegister: Int,
    val locals: List<Int>,
)

/**
 * The tab button's call in the lambda the bottom [bar] makes for its tabs: the one call of the
 * function carrying [BDS_TAB_BAR_BUTTON] from the classes the bar makes. The button's last
 * parameter has to be whether it's the tab you're on, worked out only by Kotlin's `areEqual`.
 */
private fun BytecodePatchContext.tabLoop(bar: Method, modifier: String): TabLoop {
    val button = classesNoted(BDS_TAB_BAR_BUTTON)
        .flatMap { it.methods }
        .filter { it.holdsNote(BDS_TAB_BAR_BUTTON) }
        .distinctBy { it.descriptor() }
        .singleOrPatchException("$FLOATING_PATCH: the tab button, the method holding \"$BDS_TAB_BAR_BUTTON\"")
    val takes = button.parameters()
    if (!AccessFlags.STATIC.isSet(button.accessFlags) || takes.lastOrNull() != "Z") {
        throw PatchException("$FLOATING_PATCH: the tab button ${button.descriptor()} isn't static with its selected flag last")
    }
    val buttonModifier = takes.withIndex().filter { it.value == modifier }.map { it.index }
        .singleOrPatchException("$FLOATING_PATCH: the tab button's modifier parameter")
    val made = bar.code().filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { it.getReference<TypeReference>()?.type }.distinct()
    val calls = made.mapNotNull { classDefByOrNull(it) }.flatMap { lambda ->
        lambda.methods.flatMap { method ->
            val code = method.code()
            code.indices.filter { code[it].staticCall()?.same(button) == true }.map { method to it }
        }
    }
    val (loop, call) = calls.singleOrPatchException("$FLOATING_PATCH: the bottom bar's call of its tab button")
    val code = loop.code()
    val passed = code[call].namedRegisters()
    val tabModifier = passed[button.slotOf(buttonModifier)]
    val selected = passed[button.slotOf(takes.lastIndex)]
    val writes = code.indices.filter { code[it].writes(selected) }
    val fromEqual = writes.isNotEmpty() && writes.all { at ->
        at > 0 && code[at].opcode == Opcode.MOVE_RESULT && code[at - 1].staticCall()?.let {
            it.name == "areEqual" && it.parameters() == listOf(JAVA_OBJECT, JAVA_OBJECT) && it.returnType == "Z"
        } == true
    }
    if (!fromEqual) {
        throw PatchException("$FLOATING_PATCH: the tab button's selected flag v$selected in ${loop.descriptor()} isn't only an areEqual")
    }
    requireByteRegister(tabModifier, "the tab's modifier")
    loop.requireStraightInto(call, "the call of the tab button")
    loop.requireUnreadAfter(call, setOf(tabModifier), "the tab's modifier")
    val locals = loop.freeLocalsAt("$FLOATING_PATCH: the tab button's call", call, 2, excluding = passed)
    return TabLoop(loop, call, tabModifier, selected, locals)
}
