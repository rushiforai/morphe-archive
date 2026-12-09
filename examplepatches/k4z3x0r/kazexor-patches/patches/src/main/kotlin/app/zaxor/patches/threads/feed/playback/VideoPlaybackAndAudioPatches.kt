/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.feed.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.parameterRegister
import app.zaxor.patches.threads.misc.extension.parameterRegisterNumber
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.extension.writeStub
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.misc.system.rerouteVirtualCalls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SPEED_PATCH = "Video playback speed"
private const val AUDIO_PATCH = "Default video audio mode"
private const val VIDEO_PLAYBACK = "$EXTENSION_PACKAGE/feed/VideoPlayback;"
private const val VIDEO_AUDIO = "$EXTENSION_PACKAGE/feed/VideoAudio;"

internal object HeroSetPlaybackSpeedInternalFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "F", "F"),
    filters = listOf(
        string("HeroServicePlayer.setPlaybackSpeedInternal"),
        string("setPlaybackSpeedInternal to: %d (x100), pitch: %d (x100)"),
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal object HeroPlayInternalFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "J"),
    filters = listOf(
        string("HeroServicePlayer.playInternal"),
        string("play_internal"),
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal object HeroManagerSetPlaybackSpeedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("F", "F", "J"),
    filters = listOf(
        string("HeroManager.setPlaybackSpeed"),
        string("id [%d]: setPlaybackSpeed(speed, pitch)"),
    ),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal object HeroSetVolumeInternalFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "F"),
    filters = listOf(
        string("HeroServicePlayer.setVolumeInternal"),
        string("setVolumeInternal to: %d (x100)"),
    ),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal object HeroSetVolumeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("F"),
    filters = listOf(
        string("HeroServicePlayer.setVolume"),
        string("Set volume"),
    ),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) },
)

@Suppress("unused")
val videoPlaybackSpeedPatch = bytecodePatch(
    name = SPEED_PATCH,
    description = "Plays videos in Threads at your preferred speed (0.5x to 2.0x) by hooking HeroServicePlayer " +
        "setPlaybackSpeedInternal, playInternal, and HeroManager.setPlaybackSpeed. Starts off in Threads X0R settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("videoPlaybackSpeed")

        val setSpeedInternal = HeroSetPlaybackSpeedInternalFingerprint.method
        val speedParamNum = setSpeedInternal.parameterRegisterNumber(1)
        if (speedParamNum > 255) {
            throw PatchException("$SPEED_PATCH: setPlaybackSpeedInternal speed register v$speedParamNum exceeds 8-bit move-result bound")
        }
        val speedReg = setSpeedInternal.parameterRegister(1)

        val playInternal = HeroPlayInternalFingerprint.method
        val playReturns = playInternal.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        if (playReturns.isEmpty()) {
            throw PatchException("$SPEED_PATCH: playInternal has no return-void")
        }
        val playerReg = playInternal.parameterRegister(0)

        val heroManagerSetSpeed = HeroManagerSetPlaybackSpeedFingerprint.method
        val mgrSpeedNum = heroManagerSetSpeed.parameterRegisterNumber(0)
        if (mgrSpeedNum > 255) {
            throw PatchException("$SPEED_PATCH: HeroManager.setPlaybackSpeed speed register v$mgrSpeedNum exceeds 8-bit move-result bound")
        }
        val mgrSpeedReg = heroManagerSetSpeed.parameterRegister(0)

        // Wire static bridge so VideoPlayback.onPlayInternal can call HeroServicePlayer.setPlaybackSpeedInternal.
        val heroType = setSpeedInternal.parameterTypes[0].toString()
        writeStub(
            VIDEO_PLAYBACK,
            "applyPlaybackSpeedInternal",
            3,
            """
                check-cast p0, $heroType
                invoke-static { p0, p1, p2 }, ${setSpeedInternal.definingClass}->${setSpeedInternal.name}(${heroType}FF)V
                return-void
            """,
        )

        setSpeedInternal.addInstructions(
            0,
            """
                invoke-static/range { $speedReg .. $speedReg }, $VIDEO_PLAYBACK->resolveSpeed(F)F
                move-result $speedReg
            """,
        )

        // Insert exit calls in reverse order before entry capture so return indices stay exact.
        // Capturing p0 at entry via a bounded per-thread stack tolerates Threads 458+ D8/Redex register reuse.
        for (retIdx in playReturns.asReversed()) {
            playInternal.replaceInstruction(
                retIdx,
                "invoke-static {}, $VIDEO_PLAYBACK->onPlayInternalExit()V",
            )
            playInternal.addInstruction(retIdx + 1, "return-void")
        }
        playInternal.addInstructions(
            0,
            "invoke-static/range { $playerReg .. $playerReg }, $VIDEO_PLAYBACK->onPlayInternalEnter(Ljava/lang/Object;)V",
        )

        heroManagerSetSpeed.addInstructions(
            0,
            """
                invoke-static/range { $mgrSpeedReg .. $mgrSpeedReg }, $VIDEO_PLAYBACK->resolveSpeed(F)F
                move-result $mgrSpeedReg
            """,
        )

        enableStatus("videoPlaybackSpeed")
    }
}

@Suppress("unused")
val defaultVideoAudioPatch = bytecodePatch(
    name = AUDIO_PATCH,
    description = "Controls default video audio state across HeroServicePlayer and MediaPlayer: Start unmuted " +
        "(tap still mutes), Always unmuted, Always muted, or Default. Starts off in Threads X0R settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("defaultVideoAudio")

        val setVolInternal = HeroSetVolumeInternalFingerprint.method
        val p0Num = setVolInternal.parameterRegisterNumber(0)
        val p1Num = setVolInternal.parameterRegisterNumber(1)
        if (p1Num != p0Num + 1 || p1Num > 255) {
            throw PatchException("$AUDIO_PATCH: setVolumeInternal registers (v$p0Num, v$p1Num) aren't consecutive 8-bit registers")
        }
        val p0Reg = setVolInternal.parameterRegister(0)
        val p1Reg = setVolInternal.parameterRegister(1)

        val setVol = HeroSetVolumeFingerprint.method
        val volNum = setVol.parameterRegisterNumber(0)
        if (volNum > 255) {
            throw PatchException("$AUDIO_PATCH: setVolume volume register v$volNum exceeds 8-bit move-result bound")
        }
        val volReg = setVol.parameterRegister(0)

        setVolInternal.addInstructions(
            0,
            """
                invoke-static/range { $p0Reg .. $p1Reg }, $VIDEO_AUDIO->resolveVolume(Ljava/lang/Object;F)F
                move-result $p1Reg
            """,
        )

        setVol.addInstructions(
            0,
            """
                invoke-static/range { p0 .. $volReg }, $VIDEO_AUDIO->resolveVolume(Ljava/lang/Object;F)F
                move-result $volReg
            """,
        )

        rerouteVirtualCalls(
            targetClass = "Landroid/media/MediaPlayer;",
            knownSubclasses = setOf("Landroid/media/MediaPlayer;"),
            replacements = mapOf(
                "setVolume(FF)V" to "$VIDEO_AUDIO->setMediaPlayerVolume(Landroid/media/MediaPlayer;FF)V",
            ),
        )

        enableStatus("defaultVideoAudio")
    }
}
