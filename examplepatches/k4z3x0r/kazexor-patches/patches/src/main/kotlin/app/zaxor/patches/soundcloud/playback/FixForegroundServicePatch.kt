// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/FixForegroundServicePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Prevent Android 14-17 MediaService foreground demotion audio drops
// Derived from Allvoid/arsound TrackTransitionsPatch / MediaForegroundGuard (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.FOREGROUND_GUARD_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureProgressChangedHooked
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.fieldRefOrNull
import app.zaxor.patches.soundcloud.shared.indexOfFirstOrThrow
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val fixForegroundServicePatch = patch(
    name = "Fix Android 14+ background playback",
    description = "Guards MediaService's cached foreground flag against OS demotion on Android 14–17 by checking Service.getForegroundServiceType() and re-pinning mediaPlayback cleanly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.FIX_FOREGROUND_SERVICE)
        ensureProgressChangedHooked()

        val mediaService = "${SC_ROOT}playback/players/MediaService;"
        val notifMgr = "${SC_ROOT}playback/players/MediaNotificationManager;"
        val callback = exactMethod(
            "${SC_ROOT}playback/players/MediaNotificationManager\$mediaControllerCallback\$1;",
            returnType = "V",
            parameters = listOf("Landroid/support/v4/media/session/PlaybackStateCompat;"),
        )
        val flagReadIdx = callback.indexOfFirstOrThrow(what = "MediaService inForeground boolean read") { insn ->
            insn.opcode == Opcode.IGET_BOOLEAN && insn.fieldRefOrNull()?.definingClass == mediaService
        }
        val flagRead = callback.getInstruction(flagReadIdx) as TwoRegisterInstruction
        val startCallIdx = callback.indexOfFirstOrThrow(flagReadIdx + 1, "MediaNotificationManager.b()") { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL && insn.methodRefOrNull()?.let { ref ->
                ref.definingClass == notifMgr && ref.name == "b" && ref.parameterTypes.isEmpty()
            } == true
        }
        val mgrReg = (callback.getInstruction(startCallIdx) as FiveRegisterInstruction).registerC
        val serviceReg = flagRead.registerB
        val flagReg = flagRead.registerA
        if (mgrReg > 15 || serviceReg > 15 || flagReg > 15) {
            throw PatchException("SoundCloud MediaNotificationManager foreground guard registers exceed 4-bit range")
        }
        callback.addInstructions(
            flagReadIdx + 1,
            """
                invoke-static { v$mgrReg, v$serviceReg, v$flagReg }, $FOREGROUND_GUARD_CLASS->isActuallyInForeground(Ljava/lang/Object;Landroid/app/Service;Z)Z
                move-result v$flagReg
            """.trimIndent(),
        )
    }
}
