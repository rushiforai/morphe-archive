/*
 * Forked from https://github.com/k4z3x0r/kazexor-patches at ffe474f0 (GPL-3.0), KazeXor's
 * Disable video looping in
 * patches/src/main/kotlin/app/zaxor/patches/threads/feed/autoplay/DisableVideoLoopingPatch.kt,
 * modified for HushThreads, 2026.
 *
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * https://github.com/k4z3x0r/kazexor-patches
 *
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Changed for HushThreads: the player's setLooping is found in plain code by its two trace names
 * and its shape, the hook asks a switch that Pause and safe mode turn off, and the MediaPlayer
 * reroute is left out, since none of Threads' MediaPlayer loops plays a post's video. Read on 457
 * and 458 (2026-12-08).
 */
package app.morphe.patches.threads.feed.looping

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.parameterRegister
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Disable video looping"
internal const val VIDEO_LOOPING = "$EXTENSION_PACKAGE/feed/VideoLooping;"
internal const val LOOP = "$VIDEO_LOOPING->loop(Z)Z"

/** The trace section Instagram's video player opens in its setLooping. It's a string, so Redex keeps it. */
internal const val SET_LOOPING_TRACE = "HeroServicePlayer.setLooping"

/** The log note the same method writes beside it. */
internal const val SET_LOOPING_NOTE = "Set Looping"

/**
 * Videos play once.
 *
 * Threads plays every video, in a feed, in an opened post and in the full-screen viewer, through
 * Instagram's IgVideoPlayer, which tells its player service whether to start over at the end
 * through one setLooping. That method takes the answer as its only parameter and passes it on to
 * the player thread, so the hook asks the extension first thing and puts the reply in the same
 * register. With the switch on, a loop becomes a single play, and a video Threads already plays
 * once is never touched. Off, paused or in safe mode, Threads' own answer goes through unchanged.
 *
 * The method is found by its trace name and its log note, as an instance method taking one boolean
 * and returning nothing, and the patch refuses rather than guessing when there isn't exactly one.
 */
@Suppress("unused")
val disableVideoLoopingPatch = patch(
    name = PATCH,
    description = "Videos play once and stop at the end instead of starting over, which saves data and battery on " +
        "long ones. Starts off. Turn it on in HushThreads settings > Feed.",
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("disableVideoLooping")
        val setLooping = heroSetLooping()
        val flag = setLooping.parameterRegister(0)
        if (setLooping.parameterRegisterNumber(0) > 255) {
            throw PatchException("$PATCH: ${setLooping.signature()} keeps its flag in v${setLooping.parameterRegisterNumber(0)}, past move-result's reach")
        }
        mutableClassDefBy(setLooping.definingClass).findMutableMethodOf(setLooping).addInstructions(
            0,
            """
                invoke-static/range { $flag .. $flag }, $LOOP
                move-result $flag
            """,
        )
        enableStatus("disableVideoLooping")
    }
}

/** The video player's setLooping: the one instance method taking a boolean that holds both of its strings. */
internal fun heroSetLooping(): Method =
    classDefByStrings(SET_LOOPING_TRACE, StringComparisonType.EQUALS)
        .filterNot { it.type.startsWith(EXTENSION_ROOT) }
        .flatMap { it.methods }
        .filter {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                it.holds(SET_LOOPING_TRACE) && it.holds(SET_LOOPING_NOTE)
        }
        .distinctBy { it.signature() }
        .singleOrPatchException("$PATCH: the video player's setLooping, the method holding \"$SET_LOOPING_TRACE\" and \"$SET_LOOPING_NOTE\"")

private fun Method.holds(value: String): Boolean =
    implementation?.instructions?.any { it.getReference<StringReference>()?.string == value } == true

private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
