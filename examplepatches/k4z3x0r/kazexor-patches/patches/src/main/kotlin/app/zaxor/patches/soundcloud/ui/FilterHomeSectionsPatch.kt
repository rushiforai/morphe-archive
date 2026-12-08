// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/FilterHomeSectionsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-toggleable SoundCloud Home SDUI Section Filter
// Adapted from hoo-dles/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val filterHomeSectionsPatch = patch(
    name = "Filter home sections",
    description = "Filters promotional, upsell, buzzing, and algorithmic recommendation carousels out of the SoundCloud Home feed (live toggle in Settings).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        val apiSduiDesc = "${SC_ROOT}sdui/data/apidata/ApiSDUIData;"
        val sduiPrefix = "${SC_ROOT}sdui/"
        val skipClasses = setOf(apiSduiDesc)
        val matchedClasses = mutableListOf<String>()

        classDefForEach { cd ->
            if (!cd.type.startsWith(sduiPrefix) || cd.type in skipClasses) return@classDefForEach
            val hasRead = cd.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.IGET_OBJECT &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                            it.definingClass == apiSduiDesc && it.type == "Ljava/util/List;"
                        } == true
                } == true
            }
            if (hasRead) matchedClasses += cd.type
        }

        var patched = 0
        for (classType in matchedClasses) {
            val mut = mutableClassDefBy(classType)
            for (method in mut.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val indices = insns.indices.filter { i ->
                    insns[i].opcode == Opcode.IGET_OBJECT &&
                        ((insns[i] as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                            it.definingClass == apiSduiDesc && it.type == "Ljava/util/List;"
                        } == true
                }.sortedDescending()
                for (matchIdx in indices) {
                    val listReg = (method.getInstruction(matchIdx) as TwoRegisterInstruction).registerA
                    method.addInstructions(
                        matchIdx + 1,
                        """
                            invoke-static/range { v$listReg .. v$listReg }, $RUNTIME_CLASS->filterHomeSections(Ljava/util/List;)Ljava/util/List;
                            move-result-object v$listReg
                        """.trimIndent(),
                    )
                    patched++
                }
            }
        }
        if (patched == 0) {
            throw PatchException("SoundCloud Filter Home Sections: no ApiSDUIData List reads found under $sduiPrefix")
        }
        markSoundCloudFeatureApplied(SoundCloudFeatureId.FILTER_HOME_SECTIONS)
    }
}
