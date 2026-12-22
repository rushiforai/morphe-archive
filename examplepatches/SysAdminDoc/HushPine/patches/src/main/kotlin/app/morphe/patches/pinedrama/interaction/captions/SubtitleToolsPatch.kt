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
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CAPTIONS_EXTENSION = "Lapp/morphe/extension/pinedrama/captions/"
private const val SUBTITLE_TOOLS = "Subtitle tools"

/** The caption assem's view setup, which builds the renderer every caption line goes through. */
internal object CaptionViewFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/autocaption/refactor/CLACaptionAssemV2;",
    name = "onViewCreated", parameters = listOf("Landroid/view/View;"), returnType = "V",
)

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
    description = "Lets you make captions bigger or bolder, lift them higher, and change their " +
        "background. Starts off. Set it up in HushPine settings > Feed screen.",
) {
    category("Playback")
    dependsOn(settingsPatch, sharedExtensionPatch)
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
        val extension = mutableClassDefBy("${CAPTIONS_EXTENSION}CaptionTools;")
        val original = extension.methods.singleOrNull { it.name == "rootOf" }
            ?: throw PatchException("$SUBTITLE_TOOLS: the extension has no rootOf to rewrite.")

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

        val bridge = original.cloneMutable(additionalRegisters = 1)
        extension.methods.remove(original)
        extension.methods.add(bridge)
        bridge.addInstructions(0, """
            check-cast p0, ${renderer.type}
            iget-object v0, p0, ${renderer.type}->${root.name}:${root.type}
            return-object v0
        """)

        SettingsStatusLoadFingerprint.method.addInstruction(0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableSubtitleTools()V")
    }
}
