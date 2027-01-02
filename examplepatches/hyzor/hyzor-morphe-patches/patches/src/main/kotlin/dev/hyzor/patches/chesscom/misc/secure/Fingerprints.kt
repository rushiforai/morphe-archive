/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

@file:Suppress("ktlint:standard:filename")

package dev.hyzor.patches.chesscom.misc.secure

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import dev.hyzor.patches.chesscom.shared.Constants.FlagSecureHook

/**
 * Matches every method calling one of the FLAG_SECURE setters. The methodCall filter uses the
 * patcher's reference index instead of decoding every method.
 */
private class CallFingerprint(hook: FlagSecureHook) :
    Fingerprint(
        filters = listOf(
            methodCall(
                definingClass = hook.definingClass,
                name = hook.name,
                parameters = hook.parameters,
                returnType = "V",
            ),
        ),
    )

internal fun FlagSecureHook.fingerprint(): Fingerprint = CallFingerprint(this)
