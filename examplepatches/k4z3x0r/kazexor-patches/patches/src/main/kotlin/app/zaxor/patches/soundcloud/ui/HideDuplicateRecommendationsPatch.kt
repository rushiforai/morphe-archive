// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HideDuplicateRecommendationsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Deduplicate repeated tracks in Home SDUI views & sections
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.DUPLICATE_FILTER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSectionsFilterHooked
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.fieldRefOrNull
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val hideDuplicateRecommendationsPatch = patch(
    name = "Hide duplicate recommendations",
    description = "Filters duplicate and re-uploaded tracks across Home SDUI carousels, galleries, and Search/Home sections.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_DUPLICATE_RECOMMENDATIONS)
        ensureSectionsFilterHooked()

        val sduiViewTypes = listOf(
            "Carousel",
            "Gallery",
            "Suggestions",
            "ListPreview",
            "ContentWall",
            "Pair",
            "RepostsCarousel",
            "UpdateCarousel",
        ).map { "${SC_ROOT}sdui/components/SDUIView\$$it;" }

        for (type in sduiViewTypes) {
            mutableClassDefByOrNull(type)?.methods?.filter { it.name == "<init>" && it.implementation != null }?.forEach { ctor ->
                var reg = 1
                for (param in ctor.parameterTypes) {
                    val pName = param.toString()
                    if (pName == "Ljava/util/ArrayList;") {
                        ctor.addInstructions(
                            0,
                            "invoke-static/range { p$reg .. p$reg }, $DUPLICATE_FILTER_CLASS->filterHomeViews(Ljava/util/ArrayList;)V",
                        )
                    }
                    reg += if (pName == "J" || pName == "D") 2 else 1
                }
            }
        }

        exactMethodOrNull(
            "${SC_ROOT}sections/ui/models/SectionsViewStateKt;",
            name = "e",
            returnType = "Ljava/util/ArrayList;",
            parameters = listOf(
                "Ljava/util/List;",
                "${SC_ROOT}sections/ui/models/SearchQueryViewState;",
                "${SC_ROOT}sections/domain/TrackingLevel;",
            ),
        )?.let { method ->
            val igetIndices = method.instructions.withIndex()
                .filter { (_, insn) ->
                    insn.opcode == Opcode.IGET_OBJECT &&
                        insn.fieldRefOrNull()?.let { f ->
                            f.definingClass.startsWith("${SC_ROOT}sections/domain/Section\$") &&
                                f.type == "Ljava/util/List;"
                        } == true
                }
                .map { it.index }
                .sortedDescending()
            for (idx in igetIndices) {
                val destReg = (method.getInstruction(idx) as TwoRegisterInstruction).registerA
                method.addInstructions(
                    idx + 1,
                    """
                        invoke-static/range { v$destReg .. v$destReg }, $DUPLICATE_FILTER_CLASS->filterSectionEntities(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$destReg
                    """.trimIndent(),
                )
            }
        }
    }
}
