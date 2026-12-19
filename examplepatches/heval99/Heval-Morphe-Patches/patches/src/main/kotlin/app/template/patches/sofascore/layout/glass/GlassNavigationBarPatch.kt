package app.template.patches.sofascore.layout.glass

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.util.logging.Logger

/** The "Glass navigation bar" colour hook in extensions/sofascore. */
internal const val SOFASCORE_GLASS_NAVIGATION_BAR = "Lapp/template/extension/sofascore/GlassNavigationBar;"

private const val GLASS_DESCRIPTION = "Makes the bottom bar slightly see-through in dark mode."

internal val GLASS_NAVIGATION_BAR = HevalFeature(
    id = "sofascore.glass_navigation_bar",
    name = "Glass navigation bar",
    description = GLASS_DESCRIPTION,
    category = SofascoreControlsCategory.DISPLAY,
    icon = "eye",
)

/** The "Frosted glass" option's hooks in extensions/sofascore. */
internal const val SOFASCORE_FROSTED_GLASS = "Lapp/template/extension/sofascore/FrostedGlass;"

internal val FROSTED_GLASS = HevalFeature(
    id = "sofascore.glass_navigation_bar_blur",
    name = "Frosted glass",
    description = "Blurs the page behind the bottom bar (Android 12L and newer).",
    category = SofascoreControlsCategory.DISPLAY,
    default = false,
    dependencies = listOf(GLASS_NAVIGATION_BAR.id),
    icon = "eye",
)

/** Modifier.shadow$default(Modifier, elevation, Shape, clip, mask) shape: (L F L Z I)L. */
private fun MethodReference.isShadowShape(): Boolean {
    val params = paramTypes()
    return returnType.startsWith("L") && params == listOf(params.getOrNull(0), "F", params.getOrNull(2), "Z", "I") &&
        params[0].startsWith("L") && params[2].startsWith("L")
}

/** Index of the single shadow-shaped call (with a move-result-object) before the first background call. */
private fun MutableMethod.shadowIndex(label: String): Int {
    val insns = implementation!!.instructions.toList()
    val firstBackground = backgroundIndices().firstOrNull()
        ?: throw PatchException("$label: no background call")
    val shadows = insns.indices.filter { index ->
        index < firstBackground && insns[index].opcode == Opcode.INVOKE_STATIC &&
            insns[index].staticCall()?.isShadowShape() == true && insns.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    }
    if (shadows.size != 1) throw PatchException("$label: expected one shadow call before the background, found ${shadows.size}")
    val args = insns[shadows.single()] as FiveRegisterInstruction
    if (listOf(args.registerC, args.registerD, args.registerE, args.registerF, args.registerG).any { it > 15 }) {
        throw PatchException("$label: shadow call registers do not fit a 4-bit invoke")
    }
    return shadows.single()
}

/** Everything the "Frosted glass" option needs, resolved before any edit. */
private class FrostedGlassAnchors(
    val pillShadowIndex: Int,
    val buttonShadowIndex: Int,
    val shadow: MethodReference,
    val modifierType: String,
    val shapeType: String,
    val drawBehind: MethodReference,
    val drawScopeType: String,
    val scopeField: FieldReference,
    val contextField: FieldReference,
    val canvasGetter: MethodReference,
    val nativeCanvas: MethodReference,
    val setup: MutableMethod,
    val stubs: Map<String, MutableMethod>,
)

private fun Method.reference(): MethodReference = ImmutableMethodReference(definingClass, name, parameterTypes, returnType)

/**
 * Runs [step] of the optional "Frosted glass" option: any exception (a missing or ambiguous anchor) is
 * logged and gives null, so the option is left out and the tint-only "Glass navigation bar" still applies.
 */
internal inline fun <T : Any> frostedGlassOrNull(step: () -> T): T? = try {
    step()
} catch (missing: Exception) {
    Logger.getLogger("GlassNavigationBar").warning("Frosted glass left out: ${missing.message}")
    null
}

/** The extension's app-method stubs (filled here) and hooks (called from app code) the option needs. */
private val FROSTED_GLASS_STUBS = listOf("shadow", "drawBehind", "nativeCanvas")
private val FROSTED_GLASS_HOOKS = listOf("pillShadow", "buttonShadow", "attach")

/**
 * The "Frosted glass" anchors. Throws on any missing or ambiguous anchor; run it inside
 * [frostedGlassOrNull], never on the tint path.
 */
private fun BytecodePatchContext.frostedGlassAnchors(
    pill: MutableMethod,
    button: MutableMethod,
    pillLabel: String,
    buttonLabel: String,
): FrostedGlassAnchors {
    fun missing(reason: String): Nothing = throw PatchException(reason)
    val pillShadowIndex = pill.shadowIndex(pillLabel)
    val buttonShadowIndex = button.shadowIndex(buttonLabel)
    // The result cast goes in front of these instructions; a jump onto them would skip it.
    pill.requireNoBranchTargetAt(pillShadowIndex + 2, "$pillLabel shadow result")
    button.requireNoBranchTargetAt(buttonShadowIndex + 2, "$buttonLabel shadow result")
    val pillShadow = pill.implementation!!.instructions.elementAt(pillShadowIndex).staticCall()!!
    val buttonShadow = button.implementation!!.instructions.elementAt(buttonShadowIndex).staticCall()!!
    if (pillShadow != buttonShadow) missing("the pill and the button call different shadow methods")

    val drawContent = ComposeDrawContentFingerprint.methodOrNull ?: missing("drawContent not found")
    val nativeCanvas = ComposeNativeCanvasFingerprint.methodOrNull ?: missing("nativeCanvas not found")
    val node = DrawBehindNodeFingerprint.methodOrNull ?: missing("drawBehind node not found")
    val setup = SetupWithViewPagerFingerprint.methodOrNull ?: missing("setupWithViewPager not found")
    val drawScope = drawContent.definingClass
    if (node.parameterTypes.single().toString() != drawScope) missing("the drawBehind node does not draw a LayoutNodeDrawScope")
    val element = singleMethod("drawBehind element create()") { method, owner ->
        method.isDrawBehindElementCreate(node.definingClass, owner)
    }.definingClass
    val factory = singleMethod("drawBehind factory") { method, owner -> method.isDrawBehindFactory(element, owner) }
    val modifierType = pillShadow.paramTypes()[0]
    if (factory.parameterTypes[0].toString() != modifierType || factory.returnType != modifierType) {
        missing("drawBehind does not take the shadow's Modifier type")
    }
    val extension = mutableClassDefBy(SOFASCORE_FROSTED_GLASS)
    FROSTED_GLASS_HOOKS.forEach { hook ->
        if (extension.methods.none { it.name == hook }) missing("FrostedGlass.$hook not found")
    }
    val stubs = FROSTED_GLASS_STUBS.associateWith { name ->
        extension.methods.singleOrNull { it.name == name && it.implementation != null } ?: missing("FrostedGlass.$name stub not found")
    }

    // drawContent starts with this.<CanvasDrawScope>.<DrawContext>.getCanvas(): reuse that chain.
    val canvasType = nativeCanvas.parameterTypes.single().toString()
    val insns = drawContent.implementation!!.instructions.toList()
    val getterIndex = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_VIRTUAL && ((insn as ReferenceInstruction).reference as MethodReference).let {
            it.parameterTypes.isEmpty() && it.returnType == canvasType
        }
    }
    if (getterIndex < 0) missing("drawContent does not read the canvas")
    val getter = (insns[getterIndex] as ReferenceInstruction).reference as MethodReference
    val fields = insns.take(getterIndex).filter { it.opcode == Opcode.IGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
    val contextField = fields.lastOrNull { it.type == getter.definingClass } ?: missing("no DrawContext field")
    val scopeField = fields.firstOrNull { it.definingClass == drawScope && it.type == contextField.definingClass }
        ?: missing("no CanvasDrawScope field")

    return FrostedGlassAnchors(
        pillShadowIndex = pillShadowIndex,
        buttonShadowIndex = buttonShadowIndex,
        shadow = pillShadow,
        modifierType = modifierType,
        shapeType = pillShadow.paramTypes()[2],
        drawBehind = factory.reference(),
        drawScopeType = drawScope,
        scopeField = scopeField,
        contextField = contextField,
        canvasGetter = getter,
        nativeCanvas = nativeCanvas.reference(),
        setup = setup,
        stubs = stubs,
    )
}

/**
 * Routes the shadow call at [index] through [hook] (same registers) and casts its result back to Modifier.
 * The instruction there must still be the stock [shadow] call with its move-result-object (resolution
 * checked that already; this guards the index against an earlier edit).
 */
private fun MutableMethod.routeShadow(index: Int, shadow: MethodReference, hook: String, modifierType: String) {
    val original = implementation!!.instructions.elementAt(index)
    val next = implementation!!.instructions.elementAtOrNull(index + 1)
    if (original.opcode != Opcode.INVOKE_STATIC || original.staticCall() != shadow || next?.opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Frosted glass: instruction $index is not the stock shadow call")
    }
    val args = original as FiveRegisterInstruction
    val result = (next as OneRegisterInstruction).registerA
    replaceInstruction(
        index,
        "invoke-static {v${args.registerC}, v${args.registerD}, v${args.registerE}, v${args.registerF}, v${args.registerG}}, " +
            "$SOFASCORE_FROSTED_GLASS->$hook(Ljava/lang/Object;FLjava/lang/Object;ZI)Ljava/lang/Object;",
    )
    val replaced = implementation!!.instructions.elementAt(index).staticCall()
    if (replaced?.definingClass != SOFASCORE_FROSTED_GLASS || replaced.name != hook) {
        throw PatchException("Frosted glass: the shadow call at $index was not replaced")
    }
    addInstructionChecked(index + 2, "check-cast v$result, $modifierType")
}

/**
 * Fills the extension's app-method stubs (shadow, drawBehind, nativeCanvas). Touches only extension code,
 * so a failure here (guarded) leaves the app's methods stock: the hooks are only wired afterwards.
 */
private fun fillFrostedGlassStubs(anchors: FrostedGlassAnchors) {
    fun stub(name: String) = anchors.stubs.getValue(name)
    stub("shadow").addInstructionsChecked(
        0,
        """
            check-cast p0, ${anchors.modifierType}
            check-cast p2, ${anchors.shapeType}
            invoke-static {p0, p1, p2, p3, p4}, ${anchors.shadow}
            move-result-object p0
            return-object p0
        """,
    )
    stub("drawBehind").addInstructionsChecked(
        0,
        """
            check-cast p0, ${anchors.modifierType}
            invoke-static {p0, p1}, ${anchors.drawBehind}
            move-result-object p0
            return-object p0
        """,
    )
    stub("nativeCanvas").addInstructionsChecked(
        0,
        """
            check-cast p0, ${anchors.drawScopeType}
            iget-object p0, p0, ${anchors.scopeField}
            iget-object p0, p0, ${anchors.contextField}
            invoke-virtual {p0}, ${anchors.canvasGetter}
            move-result-object p0
            invoke-static {p0}, ${anchors.nativeCanvas}
            move-result-object p0
            return-object p0
        """,
    )
}

/** Wires the app code: both shadow calls go through the extension and the bar setup hands over the page. */
private fun wireFrostedGlass(anchors: FrostedGlassAnchors, pill: MutableMethod, button: MutableMethod) {
    pill.routeShadow(anchors.pillShadowIndex, anchors.shadow, "pillShadow", anchors.modifierType)
    button.routeShadow(anchors.buttonShadowIndex, anchors.shadow, "buttonShadow", anchors.modifierType)
    anchors.setup.addInstructionsChecked(
        0,
        "invoke-static/range {p0 .. p1}, $SOFASCORE_FROSTED_GLASS->attach(Landroid/view/View;Landroid/view/View;)V",
    )
}

private fun MethodReference.paramTypes() = parameterTypes.map { it.toString() }

/** Modifier.background(Modifier, long color, Shape) shape: (L J L)L. */
private fun MethodReference.isBackgroundShape(): Boolean {
    val params = paramTypes()
    return returnType.startsWith("L") && params.size == 3 && params[0].startsWith("L") && params[1] == "J" &&
        params[2].startsWith("L")
}

/** colorResource(int id, Composer) shape: (I L)J. */
private fun MethodReference.isColorResourceShape(): Boolean {
    val params = paramTypes()
    return returnType == "J" && params.size == 2 && params[0] == "I" && params[1].startsWith("L")
}

private fun Instruction.staticCall(): MethodReference? =
    if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) {
        (this as? ReferenceInstruction)?.reference as? MethodReference
    } else null

/** The register holding word [word] of an invoke-static's arguments (a long takes two words). */
private fun Instruction.argumentWord(word: Int, where: String): Int = when (this) {
    is RegisterRangeInstruction -> startRegister + word
    is FiveRegisterInstruction -> when (word) {
        0 -> registerC
        1 -> registerD
        2 -> registerE
        3 -> registerF
        4 -> registerG
        else -> throw PatchException("$where: argument word $word out of range")
    }
    else -> throw PatchException("$where: not an invoke instruction")
}

/** The word index of parameter [index] of a static [ref] (no receiver). */
private fun MethodReference.wordOf(index: Int): Int =
    paramTypes().take(index).sumOf { if (it == "J" || it == "D") 2 else 1 }

private fun MutableMethod.backgroundIndices(): List<Int> =
    implementation!!.instructions.withIndex().filter { (_, insn) -> insn.staticCall()?.isBackgroundShape() == true }.map { it.index }

private fun tintSmali(register: Int) =
    "invoke-static/range {v$register .. v${register + 1}}, $SOFASCORE_GLASS_NAVIGATION_BAR->tint(J)J\n" +
        "move-result-wide v$register"

// "Glass navigation bar" (2026-11-29, translucent tint). Sofascore's bottom bar is a Compose
// floating pill plus a round first-tab button (DynamicBottomNavigation); the page already scrolls under
// both. Only a dark grey surface colour (Sofascore dark or AMOLED black) gets 90% opacity, decided at run
// time from the colour itself; light mode, saturated (team) colours and the shadow stay stock. The
// tint call uses a /range invoke so a long pair above v15 still works. The pill composable is found by its
// "tab_bar_favorites" test tag, the button by "specialHighlight";
// inside them the instructions are located by shape, never by obfuscated names:
//   1. pill: the only colorResource-shaped call `(I,L)J` + move-result-wide (surface_P) feeding the
//      background call `(L,J,L)L`; the long is tinted right after the move-result-wide.
//   2. button: the colour reaches the FIRST background call from two paths (surface_P or the world-cup
//      override), so the long is tinted just before that call. A second background call further on paints
//      the 2dp "specialHighlight" indicator and is left alone.
//   3. "Frosted glass" option (2026-12-18, 26.12.07; emulator: blur visible and aligned within 1 px in light
//      theme, follows scrolling and page swipes; dark theme seen once): the one shadow-shaped call `(L,F,L,Z,I)L` before each background call is routed
//      through FrostedGlass (same registers, result cast back to Modifier). With the option off it calls the
//      stock shadow; on, it adds a drawBehind before the shadow (reads the surface's offset in the bar) and one
//      inside the shadow's layer (draws a blur of the ViewPager2 page clipped to the capsule, under the stock
//      background call, which then paints the translucent tint). The extension's app-method stubs get the
//      shadow call itself, drawBehind (factory of the element whose node draws `onDraw(this); drawContent()`;
//      element create() and factory must each match exactly once) and nativeCanvas (the canvas chain of
//      drawContent, found by its "Attempting to drawContent" message, plus the only static
//      `(L)Landroid/graphics/Canvas;`); DynamicBottomNavigation.setupWithViewPager (kept) hands over the bar
//      and the page. Any missing or ambiguous anchor leaves the option out (logged); the tint still applies.
@Suppress("unused")
val glassNavigationBarPatch = sofascoreControls.featurePatch(
    GLASS_NAVIGATION_BAR,
    default = false,
    description = GLASS_DESCRIPTION,
) {
    classDefBy(SOFASCORE_GLASS_NAVIGATION_BAR)

    // Validate both methods completely before the first edit.
    val pill = GlassPillFingerprint.method
    val pillLabel = "Glass navigation bar (pill)"
    val pillInstructions = pill.implementation!!.instructions.toList()
    val colorCalls = pillInstructions.withIndex().filter { (index, insn) ->
        insn.staticCall()?.isColorResourceShape() == true &&
            pillInstructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_WIDE
    }
    if (colorCalls.size != 1) {
        throw PatchException("$pillLabel: expected one colorResource call + move-result-wide, found ${colorCalls.size}")
    }
    val moveResultIndex = colorCalls.single().index + 1
    val pillColor = (pillInstructions[moveResultIndex] as OneRegisterInstruction).registerA
    val pillBackground = pillInstructions.getOrNull(moveResultIndex + 1)
    val pillBackgroundRef = pillBackground?.staticCall()
    if (pillBackground == null || pillBackgroundRef == null || !pillBackgroundRef.isBackgroundShape() ||
        pillBackground.argumentWord(pillBackgroundRef.wordOf(1), pillLabel) != pillColor
    ) {
        throw PatchException("$pillLabel: the colour is not consumed by the background call that follows it")
    }
    pill.requireNoBranchTargetAt(moveResultIndex + 1, "$pillLabel colour")

    val button = GlassButtonFingerprint.method
    val buttonLabel = "Glass navigation bar (button)"
    val backgrounds = button.backgroundIndices()
    if (backgrounds.size < 2) {
        throw PatchException("$buttonLabel: expected the button and indicator background calls, found ${backgrounds.size}")
    }
    val buttonBackground = backgrounds.first()
    val buttonInstructions = button.implementation!!.instructions.toList()
    val buttonRef = buttonInstructions[buttonBackground].staticCall()!!
    val buttonColor = buttonInstructions[buttonBackground].argumentWord(buttonRef.wordOf(1), buttonLabel)

    // 3. Frosted glass (optional): every anchor is resolved inside the guard, so a missing or ambiguous
    // one only leaves the option out. Applied after the tint edits, which sit later in both methods.
    val frosted = frostedGlassOrNull { frostedGlassAnchors(pill, button, pillLabel, buttonLabel) }

    pill.addInstructionsChecked(moveResultIndex + 1, tintSmali(pillColor))
    button.addInstructionsAtControlFlowLabelChecked(buttonBackground, tintSmali(buttonColor))

    if (frosted != null && frostedGlassOrNull { fillFrostedGlassStubs(frosted) } != null) {
        wireFrostedGlass(frosted, pill, button)
        sofascoreControls.register(FROSTED_GLASS)
    }
}
