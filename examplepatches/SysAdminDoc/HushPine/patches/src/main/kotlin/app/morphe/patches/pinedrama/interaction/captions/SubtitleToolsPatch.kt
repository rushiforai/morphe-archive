/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.interaction.captions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.pinedrama.interaction.blockauthor.currentVideoPatch
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.cloneMutable
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Field
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CAPTIONS_EXTENSION = "Lapp/morphe/extension/pinedrama/captions/"
private const val SUBTITLE_TOOLS = "Subtitle tools"

/** The caption assem's view setup, which builds the renderer every caption line goes through. */
internal object CaptionViewFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/autocaption/refactor/CLACaptionAssemV2;",
    name = "onViewCreated", parameters = listOf("Landroid/view/View;"), returnType = "V",
)

/** The clear mode component telling a video it is entering or leaving clear display. */
internal object ClearTransitionFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/feed/platform/panel/clearmode/ClearModePanelComponent;",
    strings = listOf("triggerImmersiveClearMode   isClean: "),
    parameters = listOf("Lcom/ss/android/ugc/aweme/feed/model/Aweme;", "Z"), returnType = "V",
)

/**
 * Placing a drama's own caption (X.0FjE.LIZJ on 48.3.4), known by the line it logs. Those captions
 * have a text view class of their own, in the feed and in the episode player, and never go through
 * the renderer above.
 */
internal object DramaCaptionPlaceFingerprint : Fingerprint(
    strings = listOf("pos parentH=", "CaptionPos"), parameters = listOf(), returnType = "V",
)

/** Whether anything in this method writes over [register], as the upper half of a wide value included. */
internal fun Method.writesOver(register: Int) = implementation!!.instructions.any {
    val written = (it as? OneRegisterInstruction)?.registerA
    it.opcode.setsRegister() && written != null &&
        (written == register || (it.opcode.setsWideRegister() && written + 1 == register))
}

/** What Subtitle tools hooks in the drama caption's view class. */
internal class DramaCaptionSites<M : Method>(val style: M, val setText: M, val placeIndex: Int, val placeRegister: Int)

/**
 * The one method that styles the view from a config object, its setText, and the one
 * setTranslationY that places it, as that call's index and the register its Y is in.
 */
internal fun <M : Method> dramaCaptionSites(view: ClassDef, methods: Iterable<M>, place: Method): DramaCaptionSites<M> {
    if (view.superclass != "Landroid/widget/TextView;") {
        throw PatchException("$SUBTITLE_TOOLS: ${view.type}, which places a drama's caption, is not a TextView.")
    }
    fun Method.callsOnView(name: String) = implementation?.instructions
        ?.any { it.getReference<MethodReference>()?.name == name } == true
    val style = methods.filter {
        it.returnType == "V" && it.parameterTypes.size == 1 && it.parameterTypes[0].startsWith("L") &&
            it.callsOnView("setTextSize") && it.callsOnView("setMaxLines")
    }.singleOrNull() ?: throw PatchException("$SUBTITLE_TOOLS: ${view.type} has no single method that styles a drama's caption.")
    // That hook reads the view out of p0 at the method's returns.
    if (style.writesOver(style.implementation!!.registerCount - 2)) {
        throw PatchException("$SUBTITLE_TOOLS: ${view.type} no longer has the caption view at the end of ${style.name}.")
    }
    val setText = methods.singleOrNull {
        it.name == "setText" && it.returnType == "V" && it.parameterTypes.map(Any::toString) ==
            listOf("Ljava/lang/CharSequence;", "Landroid/widget/TextView\$BufferType;")
    } ?: throw PatchException("$SUBTITLE_TOOLS: ${view.type} has no setText of its own to hear a drama's lines from.")
    val call = place.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        instruction.getReference<MethodReference>()?.let {
            it.name == "setTranslationY" && it.parameterTypes.map(Any::toString) == listOf("F")
        } == true
    }.singleOrNull() ?: throw PatchException("$SUBTITLE_TOOLS: ${view.type} doesn't place a drama's caption with one setTranslationY.")
    // The hook names the view and the Y in one plain call, so both have to be where this one has them.
    val self = place.implementation!!.registerCount - 1
    val register = (call.value as? FiveRegisterInstruction)?.takeIf { it.registerC == self }?.registerD
        ?: throw PatchException("$SUBTITLE_TOOLS: the drama caption's setTranslationY isn't a plain call on the caption view.")
    if (place.writesOver(self)) {
        throw PatchException("$SUBTITLE_TOOLS: ${view.type} puts something else where ${place.name} had the caption view.")
    }
    return DramaCaptionSites(style, setText, call.index, register)
}

/** The drama caption view's own outline: whether it's drawn, its color and its stroke width. */
internal class DramaOutlineFields(val on: FieldReference, val color: FieldReference, val width: FieldReference)

/**
 * PineDrama's drama caption view can draw its letters stroked before filling them (#19), from three
 * fields its onDraw reads: a switch first, the width it hands setStrokeWidth, and the color it gives
 * setTextColor for that pass. Its style turns the switch off every time, and nothing turns it on.
 */
internal fun dramaOutlineFields(view: ClassDef, draw: Method): DramaOutlineFields {
    val instructions = draw.implementation!!.instructions.toList()
    fun FieldReference.own(type: String) = definingClass == view.type && this.type == type
    fun readBefore(call: String, parameter: String, type: String): FieldReference {
        val index = instructions.indexOfFirst {
            it.getReference<MethodReference>()?.let { m -> m.name == call && m.parameterTypes.map(Any::toString) == listOf(parameter) } == true
        }
        val register = (instructions.getOrNull(index) as? FiveRegisterInstruction)?.registerD
            ?: throw PatchException("$SUBTITLE_TOOLS: ${view.type}.onDraw has no $call for the caption's outline.")
        return (index - 1 downTo 0).asSequence().map { instructions[it] }
            .firstOrNull { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == register }
            ?.takeIf { it.opcode == Opcode.IGET }?.getReference<FieldReference>()?.takeIf { it.own(type) }
            ?: throw PatchException("$SUBTITLE_TOOLS: ${view.type}.onDraw's $call doesn't read a $type field of the view.")
    }
    val on = instructions.firstOrNull()?.takeIf { it.opcode == Opcode.IGET_BOOLEAN }
        ?.getReference<FieldReference>()?.takeIf { it.own("Z") }
        ?: throw PatchException("$SUBTITLE_TOOLS: ${view.type}.onDraw doesn't start by asking whether to outline the caption.")
    return DramaOutlineFields(on, readBefore("setTextColor", "I", "I"), readBefore("setStrokeWidth", "F", "F"))
}

/**
 * The renderer's constructor the assem calls: a FrameLayout first and a String last
 * (X.0dCU on 48.2.3).
 */
internal fun captionRendererConstructor(onViewCreated: Method): MethodReference =
    onViewCreated.implementation!!.instructions.mapNotNull { it.getReference<MethodReference>() }
        .filter {
            it.name == "<init>" && it.parameterTypes.size == 4 &&
                it.parameterTypes.first().toString() == "Landroid/widget/FrameLayout;" &&
                it.parameterTypes.last().toString() == "Ljava/lang/String;"
        }.distinctBy { it.toString() }.singleOrNull()
        ?: throw PatchException(
            "$SUBTITLE_TOOLS: expected one caption renderer constructor taking a FrameLayout " +
                "first and a String last, called from ${onViewCreated.name}.",
        )

/** The one FrameLayout the renderer keeps, the caption's root. */
internal fun captionRoot(renderer: ClassDef): Field =
    renderer.fields.singleOrNull { it.type == "Landroid/widget/FrameLayout;" }
        ?: throw PatchException(
            "$SUBTITLE_TOOLS: ${renderer.type} does not hold exactly one FrameLayout to read the " +
                "caption root from.",
        )

/**
 * The (String, state, String, ?)V render (LJIIIIZZ on 48.2.3). The state is an enum whose
 * EXPANDED value marks a caption on screen; the caller checks that with the class in hand.
 */
internal fun <M : Method> captionRender(renderer: ClassDef, methods: Iterable<M>): M =
    methods.singleOrNull {
        it.returnType == "V" && it.parameterTypes.size == 4 &&
            it.parameterTypes[0].toString() == "Ljava/lang/String;" &&
            it.parameterTypes[2].toString() == "Ljava/lang/String;"
    } ?: throw PatchException("$SUBTITLE_TOOLS: ${renderer.type} has no (String, ?, String, ?)V caption render.")

/**
 * The render's one setTextLayout(Layout) call, as its index and the layout's register. The
 * setter belongs to PineDrama's shared text view, so the hook goes at this call, never inside
 * the setter, which other text draws through too.
 */
internal fun captionLayoutSite(render: Method): Pair<Int, Int> {
    val calls = render.implementation!!.instructions.withIndex().filter { (_, instruction) ->
        instruction.getReference<MethodReference>()?.let {
            it.name == "setTextLayout" && it.parameterTypes.map(Any::toString) == listOf("Landroid/text/Layout;")
        } == true
    }
    val call = calls.singleOrNull() ?: throw PatchException(
        "$SUBTITLE_TOOLS: the caption render calls setTextLayout(Layout) ${calls.size} times, not once.",
    )
    val register = when (val instruction = call.value) {
        is FiveRegisterInstruction -> instruction.registerD
        is RegisterRangeInstruction -> instruction.startRegister + 1
        else -> throw PatchException("$SUBTITLE_TOOLS: the caption render's setTextLayout call has no layout register.")
    }
    return call.index to register
}

/**
 * The returns the caption hook goes in front of. The hook reads this, the id, the state and the
 * line out of p0 to p3 there, so none of the four may be written anywhere in the render (a wide
 * write into the register below p0 counts too).
 */
internal fun captionReturns(render: Method): List<Int> {
    val implementation = render.implementation!!
    val parameterRegisters = 1 + render.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val p0 = implementation.registerCount - parameterRegisters
    val kept = p0..p0 + 3
    implementation.instructions.forEach { instruction ->
        if (!instruction.opcode.setsRegister()) return@forEach
        val written = (instruction as? OneRegisterInstruction)?.registerA ?: return@forEach
        val wide = instruction.opcode.setsWideRegister()
        if (written in kept || (wide && written + 1 in kept)) {
            throw PatchException("$SUBTITLE_TOOLS: the caption render writes v$written, one of the parameters the hook reads at its returns.")
        }
    }
    return implementation.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        .ifEmpty { throw PatchException("$SUBTITLE_TOOLS: the caption render has no return-void.") }
}

@Suppress("unused")
val subtitleToolsPatch = bytecodePatch(
    name = "Subtitle tools",
    description = "Lets you make captions bigger or bolder, lift them higher, change their " +
        "background and keep them on screen in clear display. Starts off. Set it up in HushPine " +
        "settings > Feed screen.",
) {
    category("Playback")
    dependsOn(settingsPatch, sharedExtensionPatch, currentVideoPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // Everything is found and checked before the first write.
        val constructor = captionRendererConstructor(CaptionViewFingerprint.method)
        val renderer = mutableClassDefBy(constructor.definingClass)
        val root = captionRoot(renderer)
        val render = captionRender(renderer, renderer.methods)
        // The render's state parameter, which the extension is handed as the third argument.
        check(classDefBy(render.parameterTypes[1].toString()).fields.any { it.name == "EXPANDED" }) {
            "$SUBTITLE_TOOLS: ${render.parameterTypes[1]} has no EXPANDED field, so it is not the caption state."
        }
        val (layoutIndex, layoutRegister) = captionLayoutSite(render)
        captionReturns(render)
        val clearTransition = ClearTransitionFingerprint.method
        val dramaPlace = DramaCaptionPlaceFingerprint.method
        val dramaView = mutableClassDefBy(dramaPlace.definingClass)
        val drama = dramaCaptionSites(dramaView, dramaView.methods, dramaPlace)
        val dramaDraw = dramaView.methods.singleOrNull {
            it.name == "onDraw" && it.parameterTypes.map(Any::toString) == listOf("Landroid/graphics/Canvas;")
        } ?: throw PatchException("$SUBTITLE_TOOLS: ${dramaView.type} draws no caption of its own.")
        val outline = dramaOutlineFields(dramaView, dramaDraw)
        val extension = mutableClassDefBy("${CAPTIONS_EXTENSION}CaptionTools;")
        val original = extension.methods.singleOrNull { it.name == "rootOf" }
            ?: throw PatchException("$SUBTITLE_TOOLS: the extension has no rootOf to rewrite.")
        val dramaExtension = mutableClassDefBy("${CAPTIONS_EXTENSION}DramaCaption;")
        val outlineStub = dramaExtension.methods.singleOrNull { it.name == "outline" }
            ?: throw PatchException("$SUBTITLE_TOOLS: the extension has no outline to rewrite.")

        // The register is overwritten with the styled layout, which is what the view is given.
        render.addInstructionsAtControlFlowLabel(layoutIndex, """
            invoke-static/range { v$layoutRegister .. v$layoutRegister }, ${CAPTIONS_EXTENSION}CaptionStyle;->layout(Landroid/text/Layout;)Landroid/text/Layout;
            move-result-object v$layoutRegister
        """)
        // The returns are read again after that insert moved them, and hooked from the last up.
        captionReturns(render).reversed().forEach { index ->
            render.addInstructionsAtControlFlowLabel(index,
                "invoke-static/range { p0 .. p3 }, ${CAPTIONS_EXTENSION}CaptionTools;->onCaption(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V")
        }

        // A drama's captions: over PineDrama's style, before each line, and on the way to its place.
        drama.style.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }.reversed()
            .forEach { index ->
                drama.style.addInstructionsAtControlFlowLabel(index,
                    "invoke-static/range { p0 .. p0 }, ${CAPTIONS_EXTENSION}DramaCaption;->onStyle(Landroid/widget/TextView;)V")
            }
        drama.setText.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, ${CAPTIONS_EXTENSION}DramaCaption;->onText(Landroid/widget/TextView;Ljava/lang/CharSequence;)V")
        dramaPlace.addInstructionsAtControlFlowLabel(drama.placeIndex, """
            invoke-static { p0, v${drama.placeRegister} }, ${CAPTIONS_EXTENSION}DramaCaption;->place(Landroid/widget/TextView;F)F
            move-result v${drama.placeRegister}
        """)

        // The video and whether clear display is starting on it, before PineDrama acts on either.
        clearTransition.addInstruction(0,
            "invoke-static/range { p1 .. p2 }, ${CAPTIONS_EXTENSION}CaptionTools;->onClear(Ljava/lang/Object;Z)V")

        val bridge = original.cloneMutable(additionalRegisters = 1)
        extension.methods.remove(original)
        extension.methods.add(bridge)
        bridge.addInstructions(0, """
            check-cast p0, ${renderer.type}
            iget-object v0, p0, ${renderer.type}->${root.name}:${root.type}
            return-object v0
        """)

        // Caption outline writes the drama caption view's own outline fields.
        val outlineBridge = outlineStub.cloneMutable()
        dramaExtension.methods.remove(outlineStub)
        dramaExtension.methods.add(outlineBridge)
        outlineBridge.addInstructions(0, """
            check-cast p0, ${dramaView.type}
            iput-boolean p1, p0, ${outline.on.definingClass}->${outline.on.name}:Z
            iput p2, p0, ${outline.color.definingClass}->${outline.color.name}:I
            iput p3, p0, ${outline.width.definingClass}->${outline.width.name}:F
            return-void
        """)

        SettingsStatusLoadFingerprint.method.addInstruction(0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableSubtitleTools()V")
    }
}
