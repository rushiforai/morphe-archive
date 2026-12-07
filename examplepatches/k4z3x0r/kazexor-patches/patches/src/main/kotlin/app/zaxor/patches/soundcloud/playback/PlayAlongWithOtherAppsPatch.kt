// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/PlayAlongWithOtherAppsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Play audio alongside other apps (still pauses for calls)
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.GuardExit
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.MIX_AUDIO_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.fieldRefOrNull
import app.zaxor.patches.soundcloud.shared.indexOfFirstOrThrow
import app.zaxor.patches.soundcloud.shared.insertGuard
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

@Suppress("unused")
val playAlongWithOtherAppsPatch = patch(
    name = "Play along with other apps",
    description = "Optional runtime toggle (off by default) allowing SoundCloud to keep playing alongside videos, games, or navigation while still pausing automatically for phone/VoIP calls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.PLAY_ALONG_WITH_OTHER_APPS)

        val localPlayback = mutableClassDefBy("${SC_ROOT}playback/players/playback/local/LocalPlayback;")
        val reqFocus = localPlayback.methods.singleOrNull { m ->
            m.returnType == "Z" &&
                m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { it.methodRefOrNull()?.name == "requestAudioFocus" } == true
        } ?: throw PatchException("SoundCloud LocalPlayback.requestAudioFocus method not found")

        val fieldIdx = reqFocus.indexOfFirstOrThrow(what = "AudioFocusRequestCompat field") { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                insn.fieldRefOrNull()?.type == "Landroidx/media/AudioFocusRequestCompat;"
        }
        val requestField = (reqFocus.getInstruction(fieldIdx) as ReferenceInstruction).reference
        reqFocus.insertGuard(
            call = "invoke-static { v0 }, $MIX_AUDIO_CLASS->skipAudioFocus(Ljava/lang/Object;)Z",
            exit = GuardExit.ReturnTrue,
            prelude = "iget-object v0, p0, $requestField",
        )
    }
}
