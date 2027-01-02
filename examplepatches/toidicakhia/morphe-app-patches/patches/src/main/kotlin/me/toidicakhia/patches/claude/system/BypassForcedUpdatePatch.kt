/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.system

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CLAUDE_XAPK_COMPATIBILITY

/**
 * The single entry point that puts the app into the server-mandated
 * update state: it stores the optional reason string, flips the
 * required-update state to true (routing then shows the blocking
 * RequiredUpdate screen) and launches the update-check coroutine.
 * No-oping it keeps that screen unreachable for this build.
 */
private object RequireUpdateFingerprint : Fingerprint(definingClass = "Lg80/b0;", name = "Q",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

@Suppress("unused")
val claudeBypassForcedUpdatePatch = patch(name = "Bypass forced updates",
    description = "Prevents the server-mandated update screen from blocking this build.", default = false) {
    compatibleWith(CLAUDE_COMPATIBILITY, CLAUDE_XAPK_COMPATIBILITY)

    execute {
        RequireUpdateFingerprint.match().method.returnEarly()
    }
}
