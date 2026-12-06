/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.cosmetics

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.extension.syncPreferencesPatch
import app.mix.patches.reddit.sync.shared.PostParserFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/mix/extension/syncforreddit/restore/RemovalIndicator;"

// Records each parsed post/comment's removal reason by id.
internal val removalMetadataPatch = patch {
    dependsOn(sharedExtensionPatch)
    execute {
        PostParserFingerprint.method.addInstructions(
            0,
            """
            invoke-static/range {p1 .. p2}, $EXTENSION_CLASS->observe(ILorg/json/JSONObject;)V
            """,
        )
    }
}

internal val removalIndicatorPatch = patch {
    dependsOn(removalMetadataPatch, syncPreferencesPatch)
    execute {
        val builder = CommentDescriptionFingerprint.method.instructions.firstNotNullOf { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
                it.parameterTypes.isEmpty() && it.returnType.startsWith("L") && it.returnType != "Ljava/lang/Object;"
            }
        }
        val builderType = builder.returnType
        val appendStyled = classDefBy(builderType).methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Ljava/lang/String;", "[Ljava/lang/Object;")
        }.name
        mutableClassDefBy(EXTENSION_CLASS).methods.single { it.name == "appendStyled" }
            .addInstructions(0, """
                check-cast p0, $builderType
                invoke-virtual {p0, p1, p2}, $builderType->$appendStyled(Ljava/lang/String;[Ljava/lang/Object;)V
                return-void
            """.trimIndent())
        mapOf(PostDescriptionFingerprint to "decoratePost", CommentDescriptionFingerprint to "decorateComment")
            .forEach { (fingerprint, decorate) ->
                fingerprint.method.apply {
                    // The text builder Sync fills, still in v0, just before it sets the text.
                    val setText = instructions.indexOfLast { instruction ->
                        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == builder.definingClass && it.parameterTypes.isEmpty() &&
                                it.returnType == "V"
                        } == true
                    }
                    check(setText > 0) { "Missing description text set in $decorate" }
                    val setTextRef = (getInstruction(setText) as ReferenceInstruction).reference as MethodReference
                    // Replaced in place so the branches that jump to the text set run the marker too.
                    replaceInstruction(setText,
                        "invoke-static {p0, p1, v0}, $EXTENSION_CLASS->$decorate(Landroid/widget/TextView;Ljava/lang/Object;Ljava/lang/Object;)V")
                    addInstructions(setText + 1,
                        "invoke-virtual {p0}, ${setTextRef.definingClass}->${setTextRef.name}()V")
                }
            }
    }
}
