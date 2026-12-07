/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.feed.autoplay

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.misc.system.rerouteVirtualCalls

private const val PATCH = "Disable video looping"
private const val LOOP_HOOK = "$EXTENSION_PACKAGE/feed/VideoLooping;"

internal object HeroSetLoopingFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("HeroServicePlayer.setLooping"),
        string("Set Looping"),
    ),
)

@Suppress("unused")
val disableVideoLoopingPatch = bytecodePatch(
    name = PATCH,
    description = "Prevents videos in Threads from looping endlessly after playback finishes. Starts off. Turn it on in Threads X0R settings > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("disableVideoLooping")

        val method = HeroSetLoopingFingerprint.method
        val flagNum = method.parameterRegisterNumber(0)
        if (flagNum > 255) {
            throw PatchException("$PATCH: setLooping boolean parameter (v$flagNum) exceeds 8-bit move-result bound")
        }
        val flag = method.parameterRegister(0)
        method.addInstructions(
            0,
            """
                invoke-static/range { $flag .. $flag }, $LOOP_HOOK->shouldLoop(Z)Z
                move-result $flag
            """,
        )

        // Also gate Android MediaPlayer.setLooping(Z)V fallback playback paths.
        rerouteVirtualCalls(
            targetClass = "Landroid/media/MediaPlayer;",
            knownSubclasses = setOf("Landroid/media/MediaPlayer;"),
            replacements = mapOf(
                "setLooping(Z)V" to "$LOOP_HOOK->setMediaPlayerLooping(Landroid/media/MediaPlayer;Z)V",
            ),
        )

        enableStatus("disableVideoLooping")
    }
}
