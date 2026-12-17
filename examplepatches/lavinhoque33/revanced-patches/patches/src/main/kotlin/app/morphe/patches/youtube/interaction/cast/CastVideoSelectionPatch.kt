/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.interaction.cast

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.feature.booleanFeatureResult
import app.morphe.patches.youtube.utils.feature.overrideBooleanDecision
import app.morphe.util.Utils.printWarn

internal const val DISCONNECT_ON_VIDEO_CHANGE = 45693138L
internal const val CAST_EXTENSION = "Lapp/morphe/extension/youtube/patches/CastingPatch;"
private const val QUEUE_EXTENSION = "Lapp/morphe/extension/youtube/patches/queue/CastPlayQueuePatch;"

internal object CastRemoteWatchFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Lj\$/util/Optional;"),
    strings = listOf("showRemoteWatchDialogFragment called while paused."),
)

private var castingEnabled = false
private var queueEnabled = false

internal fun BytecodePatchContext.enableCastingVideoSelection(): Boolean {
    castingEnabled = findCastVideoSelectionMethod() != null
    return castingEnabled
}

internal fun enableQueueCastVideoSelection() {
    queueEnabled = true
}

private fun BytecodePatchContext.findCastVideoSelectionMethod(): MutableMethod? =
    CastRemoteWatchFingerprint.matchOrNull()?.method?.takeIf {
        it.booleanFeatureResult(DISCONNECT_ON_VIDEO_CHANGE) != null
    } ?: CastDisconnectOnVideoSelectFeatureFlagFingerprint.matchOrNull()?.method

/** Installs a single override when either or both independently selectable patches need it. */
internal val castVideoSelectionPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        castingEnabled = false
        queueEnabled = false
    }

    finalize {
        val casting = if (castingEnabled) findCastVideoSelectionMethod() else null
        val queue = if (queueEnabled) CastRemoteWatchFingerprint.matchOrNull()?.method else null

        if (casting != null && casting == queue) {
            casting.hookVideoSelection("$QUEUE_EXTENSION->disconnectOnVideoSelect(Z)Z")
        } else {
            casting?.hookVideoSelection("$CAST_EXTENSION->disconnectCastOnVideoSelect(Z)Z")
            queue?.hookVideoSelection("$QUEUE_EXTENSION->useStockCastRestriction(Z)Z")
        }
    }
}

private fun MutableMethod.hookVideoSelection(extensionMethod: String) {
    val index = booleanFeatureResult(DISCONNECT_ON_VIDEO_CHANGE)
    if (index == null) {
        printWarn("Casting: the native Cast disconnect decision was not found.")
        return
    }

    overrideBooleanDecision(index, extensionMethod)
}
