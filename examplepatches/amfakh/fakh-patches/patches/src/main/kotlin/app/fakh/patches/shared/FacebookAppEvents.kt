/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

/**
 * AppEventsLoggerImpl.Companion's queueing of one App Event: every event, the app's own and the SDK's, goes through
 * it. R8 renames the SDK in some apps, so it is found by the warning it logs.
 */
private object QueueAppEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L"),
    filters = listOf(string("Please call AppEventsLogger.activateApp", StringComparisonType.CONTAINS)),
)

/**
 * Drops Facebook App Events. The manifest switches only stop the events the SDK logs by itself, not the ones the app
 * logs. Facebook login is not touched.
 */
val facebookAppEventsPatch = patch {
    execute {
        QueueAppEventFingerprint.method.addInstructions(0, "return-void")
    }
}
