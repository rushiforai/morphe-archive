/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.imagepostselftext

import app.mix.patches.reddit.sync.extension.syncPreferencesPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/mix/extension/syncforreddit/media/inline/ImagePostSelftextExtension;"

/** The options the expanded preview binds: full text, no ellipsis. */
private val EXPANDED_OPTIONS = listOf(1, 0, 1, 0)

/** The options the collapsed preview binds: truncated, ellipsised. */
private val COLLAPSED_OPTIONS = listOf(0, 0, 0, 1)

/**
 * The values the factory passes to the Options constructor.
 */
private fun Method.constructedValues(): List<Int>? {
    val instructions = implementation?.instructions ?: return null

    val literals = mutableMapOf<Int, Int>()
    for (instruction in instructions) {
        if (instruction is NarrowLiteralInstruction && instruction is OneRegisterInstruction) {
            literals[instruction.registerA] = instruction.narrowLiteral
        }

        if (instruction.opcode == Opcode.INVOKE_DIRECT && instruction is FiveRegisterInstruction) {
            return listOf(
                instruction.registerC,
                instruction.registerD,
                instruction.registerE,
                instruction.registerF,
                instruction.registerG,
            ).drop(1).map { literals[it] ?: return null }
        }
    }

    return null
}

/**
 * The factory building the given field values, told apart by what it passes the constructor.
 */
private fun ClassDef.factoryFor(type: String, values: List<Int>): String = methods.single { method ->
    AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.parameterTypes.isEmpty() &&
        method.returnType == type &&
        method.constructedValues() == values
}.name

@Suppress("unused")
val imagePostSelftextPatch = patch(
    name = "Fix Image Post Selftext",
    description = "Fixes selftext in image posts to properly render Markdown.",
    default = true,
) {
    dependsOn(syncPreferencesPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val refs = resolvePreviewRefs()
        hookPreviewBind(refs)
        hookExpandedOptions(refs)
        hookCollapsedOptions(refs)
    }
}

/** Native option factories and post getter shared by the two preview binds. */
private data class PreviewRefs(
    val optionsType: String, val expandedFactory: String, val collapsedFactory: String,
    val postType: String, val postTextGetter: String
)

private fun resolvePreviewRefs(): PreviewRefs {
    val fingerprints = listOf(
        CardSelftextPreviewTextViewExpandedBindFingerprint,
        SimpleSelftextPreviewTextViewExpandedBindFingerprint,
    )

    // The class the preview gets its options from, taken from the call it makes.
    val optionsType = fingerprints.first().method.let { bind ->
        val instructions = bind.implementation?.instructions?.toList() ?: emptyList()
        instructions.withIndex().mapNotNull { (index, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.takeIf {
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    it.parameterTypes.isEmpty() &&
                    it.definingClass == it.returnType &&
                    instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
            }
        }.single().definingClass
    }

    val optionsClass = classDefBy(optionsType)
    val expandedFactory = optionsClass.factoryFor(optionsType, EXPANDED_OPTIONS)
    val collapsedFactory = optionsClass.factoryFor(optionsType, COLLAPSED_OPTIONS)

    val postType = fingerprints.first().method.parameterTypes.first().toString()

    // The text getter both previews read the post with.
    val postGetter = fingerprints.map { fingerprint ->
        fingerprint.method.implementation?.instructions?.firstNotNullOfOrNull { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf {
                    it.definingClass == postType &&
                        it.parameterTypes.isEmpty() &&
                        it.returnType == "Ljava/lang/String;"
                }
        } ?: error("The preview does not read the post's text: ${fingerprint.method.definingClass}")
    }.distinct()
    check(postGetter.size == 1) {
        "The previews read the post's text with different getters: $postGetter"
    }
    val postTextGetter = postGetter.single()
    return PreviewRefs(optionsType, expandedFactory, collapsedFactory, postType, postTextGetter.name)
}

private fun hookPreviewBind(refs: PreviewRefs) {
    listOf(CardSelftextPreviewTextViewExpandedBindFingerprint,
           SimpleSelftextPreviewTextViewExpandedBindFingerprint).forEach { fingerprint ->
        fingerprint.method.apply {
            val instructions = this.implementation?.instructions?.toList() ?: emptyList()
            val optionsIndex = instructions.indexOfFirst { instruction ->
                (instruction as? ReferenceInstruction)?.reference?.let { reference ->
                    reference is MethodReference && reference.definingClass == refs.optionsType
                } == true
            }
            check(
                optionsIndex >= 0 &&
                    instructions[optionsIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT
            ) { "Could not find the options the preview binds: $definingClass" }

            val resultRegister =
                (instructions[optionsIndex + 1] as OneRegisterInstruction).registerA
            replaceInstruction(
                optionsIndex,
                "invoke-static {p0, p1}, $EXTENSION_CLASS_DESCRIPTOR->getOptions(Landroid/widget/TextView;Ljava/lang/Object;)Ljava/lang/Object;",
            )
            addInstructions(optionsIndex + 2, "check-cast v$resultRegister, ${refs.optionsType}")
        }
    }
}

private fun hookExpandedOptions(refs: PreviewRefs) {
    // The full-content flag (second constructor value): linked images and expanded links, as in a text post's body.
    val fullContent = classDefBy(refs.optionsType).methods.single { method ->
        method.name == "<init>" && method.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z", "Z", "Z")
    }.implementation!!.instructions.filter { it.opcode == Opcode.IPUT_BOOLEAN }
        .map { (it as ReferenceInstruction).reference as FieldReference }[1]
    mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR).methods.single { it.name == "expandedOptions" }
        .addInstructions(
            0,
            """
                check-cast p1, ${refs.postType}
                invoke-virtual {p1}, ${refs.postType}->${refs.postTextGetter}()Ljava/lang/String;
                move-result-object t0
                invoke-static {p0, t0}, $EXTENSION_CLASS_DESCRIPTOR->prepare(Landroid/widget/TextView;Ljava/lang/String;)V
                invoke-static {}, ${refs.optionsType}->${refs.expandedFactory}()${refs.optionsType}
                move-result-object t0
                const/4 t1, 0x1
                iput-boolean t1, t0, ${fullContent.definingClass}->${fullContent.name}:Z
                return-object t0
            """.trimIndent(),
        )
}

private fun hookCollapsedOptions(refs: PreviewRefs) {
    mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR).methods.single { it.name == "collapsedOptions" }
        .addInstructions(
            0,
            """
                invoke-static {}, ${refs.optionsType}->${refs.collapsedFactory}()${refs.optionsType}
                move-result-object t0
                return-object t0
            """.trimIndent(),
        )
}
