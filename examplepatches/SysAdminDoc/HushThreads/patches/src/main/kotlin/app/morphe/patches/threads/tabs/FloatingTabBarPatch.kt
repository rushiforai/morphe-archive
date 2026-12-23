/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 457 (2026-12-05).
 */
package app.morphe.patches.threads.tabs

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.ads.descriptor
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.feed.swipesearch.TABS_NOTE
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.classesNoted
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.freeLocalsAt
import app.morphe.patches.threads.misc.extension.holdsNote
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.extension.writeStub
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.namedRegisters
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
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
 * In that mode Threads also draws a compose button in the screen's bottom corner, under the bar, and
 * shows it as the bar slides away. Its modifier goes through the extension with how far the bar has
 * slid away and gets a graphics layer that fades it in with the bar's slide, so it doesn't show
 * through the see-through pill, and shrinks it to nothing while none of it shows (composeButtonSites).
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
val floatingTabBarPatch = patch(
    name = FLOATING_PATCH,
    description = "Turns the tab bar at the bottom into a rounded, see-through bar that floats over your feed, with " +
        "the tab you're on highlighted. It slides away as you scroll down and comes back when you scroll up. " +
        "Starts off. Turn it on in HushThreads settings > Appearance.",
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("floatingTabBar")
        val sites = floatingTabBarSites()
        val compose = composeButtonSites(sites)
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
        // Both scales and the alpha passed, and TdsShape.none's outline left unclipped.
        writeStub(
            FLOATING_TAB_BAR, "fade", 17,
            """
                move-object/from16 v0, p0
                check-cast v0, ${sites.modifier}
                sget-object v1, ${compose.noneShape}
                move/from16 v2, p1
                move/from16 v3, p1
                move/from16 v4, p2
                const/4 v5, 0x0
                const/4 v6, 0x0
                const/4 v7, 0x0
                const/4 v8, 0x0
                const/4 v9, 0x0
                const v10, ${sites.layerMask and FADE_DEFAULTS.inv()}
                const-wide/16 v11, 0x0
                const/4 v13, 0x0
                invoke-static/range { v0 .. v13 }, ${sites.layer.descriptor()}
                move-result-object v0
                return-object v0
            """,
        )
        // Above the color and pill hooks in the same method, so it goes in after them and their indexes still hold.
        val (heldModifier, heldHidden) = compose.locals
        val button = compose.modifierRegister
        content.addInstructions(
            compose.call,
            """
                move-object/from16 v$heldModifier, v$button
                move-object/from16 v$heldHidden, v${compose.slideRegister}
                invoke-interface { v$heldHidden }, $FUNCTION_0->invoke()Ljava/lang/Object;
                move-result-object v$heldHidden
                invoke-static { v$heldModifier, v$heldHidden }, $BUTTON_HOOK
                move-result-object v$button
                check-cast v$button, ${sites.modifier}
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
internal fun floatingTabBarSites(): FloatingTabBarSites {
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

    val (screen, gate) = collapseGate(content)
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
private fun shadowLayer(clip: MethodReference, modifier: String, shape: String): Pair<MethodReference, Int> {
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
 * state's type is one the lambda [content] is made with, the overlaid bar's own, which the screen
 * makes itself or, in 460, through a lambda of its own (458 merges the screen's smaller lambdas
 * into shared classes, so their types say nothing).
 * The flag also has to reach the screen's content unchanged, where it lays the bar over the screen.
 */
private fun collapseGate(content: Method): Pair<Method, Int> {
    val screens = classesNoted(TABS_NOTE).flatMap { it.methods }.distinctBy { it.descriptor() }.filter { it.holdsNote(TABS_NOTE) }
    val gates = screens.flatMap { screen -> collapseGates(screen, content.definingClass).map { screen to it } }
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

/** The `if-eqz` instructions in the tabs [screen] that keep the bar's hiding state or leave it null. */
private fun collapseGates(screen: Method, content: String): List<Int> {
    val code = screen.code()
    val made = screen.makes()
    val makesContent = content in made ||
        made.any { type -> classDefByOrNull(type)?.methods?.any { content in it.makes() } == true }
    if (!makesContent) return emptyList()
    val states = classDefByOrNull(content)?.methods?.filter { it.name == "<init>" }.orEmpty().flatMap { it.parameters() }.toSet()
    if (states.isEmpty()) return emptyList()
    val flow = ControlFlow.of(screen)
    return (3 until code.size - 1).filter { at ->
        val test = code[at]
        val empty = code[at - 1]
        val keep = code[at + 1]
        test.opcode == Opcode.IF_EQZ && empty.opcode in CONSTANTS && (empty as NarrowLiteralInstruction).narrowLiteral == 0 &&
            keep.opcode in OBJECT_MOVES && (keep as TwoRegisterInstruction).registerA == (empty as OneRegisterInstruction).registerA &&
            code[at - 2].opcode == Opcode.MOVE_RESULT_OBJECT && (code[at - 2] as OneRegisterInstruction).registerA == keep.registerB &&
            code[at - 3].staticCall()?.returnType?.let { it in states } == true &&
            flow.normal[at].toSet() == setOf(at + 1, at + 2)
    }
}

/** The types this method makes. */
private fun Method.makes(): Set<String> =
    code().filter { it.opcode == Opcode.NEW_INSTANCE }.mapNotNull { it.getReference<TypeReference>()?.type }.toSet()

internal const val BUTTON_HOOK = "$FLOATING_TAB_BAR->button(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

/** The mask bits Compose's `graphicsLayer` defaults its first three parameters with, both scales and the alpha, each to 1. */
internal const val FADE_DEFAULTS = 0x7

/** In the graphics layer function: the horizontal and vertical scales and the alpha, as parameters, with their mask bits. */
private val FADE_PARAMETERS = listOf(2 to 0x1, 3 to 0x2, 4 to 0x4)

/** 1f, as a `const` holds it. */
private const val ONE = 0x3f800000

private const val FUNCTION_0 = "Lkotlin/jvm/functions/Function0;"

/**
 * The compose button Threads keeps under the overlaid bar, all found and checked before anything
 * changes: its call at [call] in the tabs screen's content, its modifier in [modifierRegister] and
 * the lambda answering how far the bar has slid away in [slideRegister]. The hook there borrows the
 * two locals in [locals], and the fade's layer gets TdsShape.none's outline, [noneShape].
 */
internal class ComposeButtonSites(
    val call: Int,
    val modifierRegister: Int,
    val slideRegister: Int,
    val locals: List<Int>,
    val noneShape: String,
)

/**
 * The compose button, in the screen's content before the overlaid bar is painted: the one static
 * call taking a modifier and, in place of a size, a Function0 one of whose lambdas answers the bar's
 * hiding state's one getter of a size, boxed (in a merged lambda class, in the case its key picks),
 * and that getter answers a division (how far the bar
 * has slid away, over the bar's height). Through 458 the button took that size itself; 459 hands it
 * a lambda so the button reads it as it draws. The state is what the screen's check keeps or leaves
 * null. The hook asks the lambda and takes the button's first modifier, the one Compose's convention
 * puts outside everything else. The graphics layer the fade calls has to default both scales and
 * the alpha to 1 with the mask bits Compose gives them, and the clip has to pass those bits.
 */
internal fun composeButtonSites(sites: FloatingTabBarSites): ComposeButtonSites {
    if ((sites.layerMask and FADE_DEFAULTS) != FADE_DEFAULTS) {
        throw PatchException("$FLOATING_PATCH: the clip's mask ${Integer.toHexString(sites.layerMask)} doesn't leave the scales and the alpha to their defaults")
    }
    val layer = classDefBy(sites.layer.definingClass).methods.singleOrNull { it.same(sites.layer) }
        ?: throw PatchException("$FLOATING_PATCH: ${sites.layer.descriptor()} isn't in its class")
    for ((parameter, expected) in FADE_PARAMETERS) {
        val found = layer.defaultBitTo(parameter, MASK_PARAMETER, ONE)
        if (found != expected) {
            throw PatchException("$FLOATING_PATCH: ${sites.layer.descriptor()} defaults its size ${parameter - 1} to 1 with " +
                "${found?.let { Integer.toHexString(it) }}, not ${Integer.toHexString(expected)}")
        }
    }

    val state = sites.screen.code()[sites.gate - 3].staticCall()?.returnType
        ?: throw PatchException("$FLOATING_PATCH: ${sites.screen.descriptor()} doesn't make the bar's hiding state above its check")
    val getter = classDefBy(state).methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "F"
    }.singleOrPatchException("$FLOATING_PATCH: the getter of a size on the bar's hiding state $state")
    val body = getter.code()
    val returned = body.lastOrNull()?.takeIf { it.opcode == Opcode.RETURN } as? OneRegisterInstruction
    val answer = returned?.let { last -> body.dropLast(1).lastOrNull { it.writes(last.registerA) } }
    if (body.any { it is OffsetInstruction } || (answer?.opcode != Opcode.DIV_FLOAT && answer?.opcode != Opcode.DIV_FLOAT_2ADDR)) {
        throw PatchException("$FLOATING_PATCH: ${getter.descriptor()} doesn't answer a division, how far the bar has slid away")
    }

    val content = sites.content
    val code = content.code()
    val answers = HashMap<MadeLambda, Boolean>()
    // Each candidate call and the lambdas it's handed, with whether each answers the slide, for the refusal.
    val seen = mutableListOf<String>()
    val calls = (0 until sites.background).mapNotNull { at ->
        val call = code[at].staticCall() ?: return@mapNotNull null
        val takes = call.parameters()
        if (call.returnType != "V" || sites.modifier !in takes || "F" in takes) return@mapNotNull null
        val passed = code[at].namedRegisters()
        val handed = takes.indices.filter { takes[it] == FUNCTION_0 }.map { passed[call.slotOf(it)] }.associateWith { register ->
            content.lambdasAt(at, register).associateWith { made -> answers.getOrPut(made) { answersSlide(made, getter) } }
        }
        if (handed.isNotEmpty()) {
            seen += "$at " + handed.values.flatMap { it.entries }
                .joinToString(",") { (made, answer) -> "${made.type}${made.keys.values}=$answer" }
        }
        handed.filterValues { lambdas -> lambdas.values.any { it } }.keys.singleOrNull()?.let { at to it }
    }
    if (calls.size != 1) {
        throw PatchException("$FLOATING_PATCH: the compose button, handed how far the bar has slid away: expected exactly one " +
            "match, found ${calls.size} (calls handed lambdas in ${content.descriptor()}: ${seen.joinToString("; ")})")
    }
    val (call, slideRegister) = calls.single()
    val reference = code[call].staticCall()!!
    val takes = reference.parameters()
    val passed = code[call].namedRegisters()
    val modifierRegister = passed[reference.slotOf(takes.indexOf(sites.modifier))]
    requireByteRegister(modifierRegister, "the compose button's modifier")
    content.requireStraightInto(call, "the call of the compose button")
    content.requireUnreadAfter(call, setOf(modifierRegister), "the compose button's modifier")
    val locals = content.freeLocalsAt("$FLOATING_PATCH: the compose button's call", call, 2, excluding = passed)
    return ComposeButtonSites(call, modifierRegister, slideRegister, locals, "$TDS_SHAPE->none:${sites.shape}")
}

/** Kotlin's box for a float, which a lambda answering a size returns it through. */
private const val FLOAT_BOX = "Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;"

/**
 * A lambda made by `new-instance`: its class, the constructor it was made with (null when none is
 * called on it), and the constant each of that constructor's int parameters was handed, by
 * parameter, null where it isn't one constant on every path.
 */
private data class MadeLambda(val type: String, val init: MethodReference?, val keys: Map<Int, Int?>)

/**
 * The lambdas the one in [register] at [at] can have been made as: back through its casts and
 * copies to each `new-instance`. A lambda Compose remembers comes out of the composer on one path,
 * which names no class, and is made on the other.
 */
private fun Method.lambdasAt(at: Int, register: Int, depth: Int = 0): Set<MadeLambda> {
    if (depth > 4) return emptySet()
    val code = code()
    return reaching(at, setOf(register)).writes.flatMap { write ->
        val instruction = code[write]
        when (instruction.opcode) {
            Opcode.NEW_INSTANCE -> listOfNotNull(instruction.getReference<TypeReference>()?.type?.let { madeAt(write, it) })
            Opcode.CHECK_CAST -> lambdasAt(write, register, depth + 1)
            in OBJECT_MOVES -> lambdasAt(write, (instruction as TwoRegisterInstruction).registerB, depth + 1)
            else -> emptyList()
        }
    }.toSet()
}

/** The lambda of [type] the `new-instance` at [at] makes, with its constructor's int constants. */
private fun Method.madeAt(at: Int, type: String): MadeLambda {
    val code = code()
    val made = (code[at] as OneRegisterInstruction).registerA
    val init = (at + 1 until code.size).firstOrNull { index ->
        code[index].opcode in CONSTRUCTOR_CALLS && code[index].getReference<MethodReference>()
            ?.let { it.definingClass == type && it.name == "<init>" } == true && code[index].namedRegisters().firstOrNull() == made
    } ?: return MadeLambda(type, null, emptyMap())
    val constructor = code[init].getReference<MethodReference>()!!
    val passed = code[init].namedRegisters()
    val keys = constructor.parameterTypes.indices.filter { constructor.parameterTypes[it].toString() == "I" }.associateWith { parameter ->
        // `this` is the call's first register.
        constantIn(init, passed[1 + constructor.slotOf(parameter)])
    }
    return MadeLambda(type, constructor, keys)
}

/**
 * The one int constant [register] holds at [at] on every path there, back through plain copies
 * (Redex loads a constant once into a high register and copies it down where a call needs it,
 * as 459's x86 tabs screen does for the slide lambda's key), or null.
 */
private fun Method.constantIn(at: Int, register: Int, depth: Int = 0): Int? {
    if (depth > 4) return null
    val code = code()
    val reaching = reaching(at, setOf(register))
    if (reaching.fromEntry || reaching.writes.isEmpty()) return null
    val literals = reaching.writes.map { write ->
        val instruction = code[write]
        when (instruction.opcode) {
            in CONSTANTS -> (instruction as NarrowLiteralInstruction).narrowLiteral
            in INT_MOVES -> constantIn(write, (instruction as TwoRegisterInstruction).registerB, depth + 1) ?: return null
            else -> return null
        }
    }
    return literals.distinct().singleOrNull()
}

private val INT_MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)

/**
 * Whether [made]'s no-argument invoke answers [getter]'s size, boxed straight after reading it.
 * Redex merges look-alike lambdas into one class whose invoke switches on an int field each
 * constructor stores from one of its int parameters; for one of those only the case [made]'s key
 * leads to counts, read straight from the case up to its first branch (459's slide is case 0x17 of
 * one on 288, and another case of a class merged the same way answers it for something else).
 */
private fun answersSlide(made: MadeLambda, getter: MethodReference): Boolean {
    val classDef = classDefByOrNull(made.type) ?: return false
    val invoke = classDef.methods.singleOrNull {
        it.name == "invoke" && it.parameterTypes.isEmpty() && it.returnType == JAVA_OBJECT && it.implementation != null
    } ?: return false
    val body = invoke.code()
    val keyed = body.indices.filter { body[it].opcode in SWITCHES }.mapNotNull { at -> invoke.keyField(at, made.type)?.let { at to it } }
    if (keyed.isEmpty()) return body.indices.any { body.boxesAt(it, getter) }
    val (switchAt, field) = keyed.singleOrNull() ?: return false
    val init = made.init ?: return false
    val constructor = classDef.methods.singleOrNull { it.name == "<init>" && it.same(init) } ?: return false
    val key = constructor.keyParameterOrNull(field)?.let { made.keys[it] } ?: return false
    val flow = ControlFlow.of(invoke)
    var at = invoke.caseOf(switchAt, key)
    repeat(CASE_READ) {
        if (body.boxesAt(at, getter)) return true
        at = flow.normal[at].singleOrNull() ?: return false
    }
    return false
}

/** How far into a merged lambda's case the slide's getter and its box are looked for. */
private const val CASE_READ = 16

private val SWITCHES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)
private val CONSTRUCTOR_CALLS = setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)

/** Whether [at] calls [getter], the next instruction takes its float and the one after boxes it. */
private fun List<Instruction>.boxesAt(at: Int, getter: MethodReference): Boolean {
    val result = getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT } as? OneRegisterInstruction ?: return false
    return this[at].getReference<MethodReference>()?.same(getter) == true &&
        getOrNull(at + 2)?.getReference<MethodReference>()?.toString() == FLOAT_BOX &&
        this[at + 2].namedRegisters() == listOf(result.registerA)
}

/** The int field of [type] the switch at [at] reads its key from, or null when it reads anything else. */
private fun Method.keyField(at: Int, type: String): FieldReference? {
    val body = code()
    val reaching = reaching(at, setOf((body[at] as OneRegisterInstruction).registerA))
    if (reaching.fromEntry || reaching.writes.isEmpty()) return null
    val fields = reaching.writes.map { write ->
        val field = body[write].takeIf { it.opcode == Opcode.IGET }?.getReference<FieldReference>() ?: return null
        if (field.definingClass != type || field.type != "I") return null
        "${field.name}:${field.type}" to field
    }.toMap()
    return fields.values.singleOrNull()
}

/** The declared int parameter this constructor stores in [field], untouched before the store, or null. */
private fun Method.keyParameterOrNull(field: FieldReference): Int? {
    val body = code()
    val store = body.indexOfFirst {
        it.opcode == Opcode.IPUT && it.getReference<FieldReference>()?.let { stored ->
            stored.definingClass == field.definingClass && stored.name == field.name && stored.type == field.type
        } == true
    }
    if (store < 0) return null
    val value = (body[store] as TwoRegisterInstruction).registerA
    val parameter = parameterTypes.indices.firstOrNull { parameterTypes[it].toString() == "I" && parameterRegisterNumber(it) == value }
        ?: return null
    val reaching = reaching(store, setOf(value))
    return parameter.takeIf { reaching.fromEntry && reaching.writes.isEmpty() }
}

/** Where the switch at [switchAt] goes for [key]: its case, or the instruction after it when no case lists the key. */
private fun Method.caseOf(switchAt: Int, key: Int): Int {
    val body = code()
    val addresses = body.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    fun indexAt(address: Int) = addresses.indexOf(address).also {
        if (it < 0 || it >= body.size) throw PatchException("$FLOATING_PATCH: ${descriptor()} switches at $switchAt to between instructions")
    }
    val payload = body[indexAt(addresses[switchAt] + (body[switchAt] as OffsetInstruction).codeOffset)] as SwitchPayload
    return payload.switchElements.firstOrNull { it.key == key }?.let { indexAt(addresses[switchAt] + it.offset) } ?: (switchAt + 1)
}

/**
 * The defaults mask bit that, in this `$default` function, puts parameter [parameter] back to
 * [literal]: an `and-int/lit` of the mask parameter [mask], or a plain copy of it, tested by the
 * `if` right after it, or one further on past an instruction that leaves the test alone. Either an
 * `if-eqz` jumps over [literal] loaded into the parameter or a copy of it, or an `if-nez` (the form
 * R8 gives the alpha) jumps over the parameter's copy into a register that otherwise only ever
 * holds [literal], loaded before the test. Null unless exactly one bit does.
 */
private fun Method.defaultBitTo(parameter: Int, mask: Int, literal: Int): Int? {
    val code = code()
    val source = parameterRegisterNumber(parameter)
    val held = code.copiesOf(source)
    val masks = code.copiesOf(parameterRegisterNumber(mask))
    val flow = ControlFlow.of(this)
    return code.indices.mapNotNull { at ->
        val masked = code[at]
        if (masked.opcode != Opcode.AND_INT_LIT8 && masked.opcode != Opcode.AND_INT_LIT16) return@mapNotNull null
        if ((masked as TwoRegisterInstruction).registerB !in masks) return@mapNotNull null
        val tested = masked.registerA
        val test = (at + 1..minOf(at + 2, code.size - 2)).firstOrNull { code[it].opcode in TESTS } ?: return@mapNotNull null
        val between = code.subList(at + 1, test)
        if ((code[test] as OneRegisterInstruction).registerA != tested || between.any { it is OffsetInstruction || it.writes(tested) } ||
            flow.normal[test].toSet() != setOf(test + 1, test + 2)
        ) {
            return@mapNotNull null
        }
        val skipped = code[test + 1]
        val resets = if (code[test].opcode == Opcode.IF_EQZ) {
            skipped.isConstant(literal) && (skipped as OneRegisterInstruction).registerA in held
        } else {
            val into = (skipped as? TwoRegisterInstruction)?.takeIf { skipped.opcode in MOVES && it.registerB == source }?.registerA
            val loads = into?.let { register -> code.indices.filter { it != test + 1 && code[it].writes(register) } }.orEmpty()
            loads.isNotEmpty() && loads.all { it < at && code[it].isConstant(literal) }
        }
        if (resets) (masked as NarrowLiteralInstruction).narrowLiteral else null
    }.singleOrNull()
}

private fun Instruction.isConstant(literal: Int) = opcode in CONSTANTS && (this as NarrowLiteralInstruction).narrowLiteral == literal

private val TESTS = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)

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
 * parameter has to be whether it's the tab you're on, worked out only by Kotlin's `areEqual` or,
 * as 458 does, by `Object.equals`.
 */
private fun tabLoop(bar: Method, modifier: String): TabLoop {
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
        at > 0 && code[at].opcode == Opcode.MOVE_RESULT && (code[at - 1].staticCall()?.let {
            it.name == "areEqual" && it.parameters() == listOf(JAVA_OBJECT, JAVA_OBJECT) && it.returnType == "Z"
        } == true || code[at - 1].takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.getReference<MethodReference>()
            ?.toString() == "$JAVA_OBJECT->equals($JAVA_OBJECT)Z")
    }
    if (!fromEqual) {
        throw PatchException("$FLOATING_PATCH: the tab button's selected flag v$selected in ${loop.descriptor()} isn't only an areEqual or equals")
    }
    requireByteRegister(tabModifier, "the tab's modifier")
    loop.requireStraightInto(call, "the call of the tab button")
    loop.requireUnreadAfter(call, setOf(tabModifier), "the tab's modifier")
    val locals = loop.freeLocalsAt("$FLOATING_PATCH: the tab button's call", call, 2, excluding = passed)
    return TabLoop(loop, call, tabModifier, selected, locals)
}
