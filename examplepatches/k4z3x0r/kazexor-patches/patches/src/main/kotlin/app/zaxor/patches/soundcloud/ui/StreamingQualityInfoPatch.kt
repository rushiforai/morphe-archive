// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/StreamingQualityInfoPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Info badge on Streaming Quality settings screen
// Inspired by Allvoid/arsound StreamingQualityHelpPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.STREAMING_QUALITY_INFO_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val streamingQualityInfoPatch = patch(
    name = "Streaming quality & Go+ info badge",
    description = "Displays a bilingual status banner on the Streaming Quality settings screen clarifying local Go+ HQ toggle state, server-side bitrate gating, and active Audio Studio DSP.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.STREAMING_QUALITY_INFO)

        exactMethodOrNull(
            "${SC_ROOT}settings/stream/quality/StreamingQualitySettingsFragment;",
            name = "w0",
            returnType = "V",
            parameters = listOf("${SC_ROOT}uniflow/LiveAndDie;"),
        )?.let { method ->
            val insns = method.implementation?.instructions?.toList() ?: emptyList()
            val pickerIdx = insns.indexOfFirst { ins ->
                ins.opcode == Opcode.INVOKE_VIRTUAL && ins.methodRefOrNull()?.let { mr ->
                    mr.definingClass == "${SC_ROOT}settings/ui/SettingsListPicker;" && mr.name == "w0"
                } == true
            }
            if (pickerIdx >= 0) {
                method.addInstruction(
                    pickerIdx + 1,
                    "invoke-static { p0, p1 }, $STREAMING_QUALITY_INFO_CLASS->attach(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            }
        }
    }
}
