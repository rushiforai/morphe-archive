/*
 * Copyright 2026 lavinhoque33.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Written by lavinhoque33, 2026-12-11
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.general.autocaptions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.youtube.utils.playservice.is_20_21_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_13_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.returnEarly

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/CaptionTimingPatch;"

private const val DURATION_CLASS = "Lj\$/time/Duration;"

/**
 * The cue schedule is shifted where the cues are created, but the cache of the cues is indexed by the time
 * of the caption source, and the player takes the cues on screen at a clock from the cache at once. Both
 * get the playback clock, so the clock is mapped to the source of the cues at the start of both methods.
 * Without it a seek, which a paused video shows at once, loads and shows the cues of the unshifted clock.
 */
private fun MutableMethod.mapClockToSource(hook: String) = addInstructions(
    0,
    """
        invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->$hook(J)J
        move-result-wide p1
    """
)

/**
 * The same for a clock that is a duration. The method needs two free registers to convert the duration.
 */
private fun MutableMethod.mapDurationClockToSource(hook: String): Boolean {
    val freeRegisters = implementation!!.registerCount - parameterTypes.size - 1
    if (freeRegisters < 2) return false

    addInstructions(
        0,
        """
            invoke-virtual { p1 }, $DURATION_CLASS->toMillis()J
            move-result-wide v0
            invoke-static/range { v0 .. v1 }, $EXTENSION_CLASS->$hook(J)J
            move-result-wide v0
            invoke-static { v0, v1 }, $DURATION_CLASS->ofMillis(J)$DURATION_CLASS
            move-result-object p1
        """
    )
    return true
}

context(context: BytecodePatchContext)
private fun hookCueCacheClock() {
    val load = CaptionCueCacheLoadFingerprint.matchOrNull()?.method
    if (load == null) {
        printWarn(
            "Caption timing offset: the cue cache of the player was not found, " +
                "so a seek shows the unshifted captions."
        )
        return
    }
    load.mapClockToSource("sourceClock")

    // The immediate sampler takes milliseconds and speed, or a Duration on YouTube 21.13.
    // Look only in the matched cache: older versions can lack both overloads.
    for (method in context.mutableClassDefBy(load.definingClass).methods) {
        if (method.name != "d" || method.returnType != "V") continue
        when (method.parameterTypes) {
            listOf("J", "F") -> {
                method.mapClockToSource("sourceSampleClock")
                return
            }
            listOf(DURATION_CLASS) -> if (method.mapDurationClockToSource("sourceSampleClock")) return
        }
    }

    // The older versions have no immediate sampling, the captions of a seek come from the cue cache.
    if (is_21_13_or_greater) {
        printWarn(
            "Caption timing offset: the sampling of the captions on screen was not found, " +
                "so a paused video can show the unshifted caption after a seek."
        )
    }
}

internal val captionTimingOffsetPatch = bytecodePatch(
    description = "Shifts when caption cues are shown by a number of milliseconds.",
) {
    dependsOn(versionCheckPatch, preferredCaptionLanguagePatch)

    execute {
        val constructor = CaptionScheduledCueConstructorFingerprint.matchOrNull()?.method
            ?: return@execute printWarn("Caption timing offset is not supported in this version.")

        // The cue constructor takes the start (p1, p2) and the end (p3, p4) of the cue.
        // Every caption cue of the player is scheduled with the shifted times, with stable blocks too.
        constructor.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $EXTENSION_CLASS->shiftStart(J)J
                move-result-wide p1
                invoke-static/range { p3 .. p4 }, $EXTENSION_CLASS->shiftEnd(J)J
                move-result-wide p3
            """
        )

        hookCueCacheClock()

        // The preferred language hook reports the track selected by the player.
        if (is_20_21_or_greater) {
            Fingerprint(
                definingClass = EXTENSION_CLASS,
                name = "isTrackKindKnown",
                returnType = "Z",
                parameters = emptyList(),
            ).method.returnEarly(true)
        } else {
            printWarn(
                "Caption timing offset moves uploaded captions too before YouTube 20.21: " +
                    "the kind of the caption track is not known, so the apply to all captions option is hidden."
            )
        }
    }
}
