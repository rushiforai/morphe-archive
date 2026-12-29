/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (PlayServicesCredentialProviderPatch.kt).
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package com.nth.patches.shared.misc.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Disables Android framework and Play Services CredentialProvider routing so
 * androidx.credentials sign-in flows can fall back cleanly to MicroG.
 */
val playServicesCredentialProviderPatch = patch {
    execute {
        CredentialProviderFrameworkAvailabilityFingerprint.method.returnEarly(false)

        PlayServicesGetCredentialRoutingFingerprint.matchOrNull()?.let { match ->
            val (_, _, availabilityResult) = match.instructionMatches
            val register = (availabilityResult.instruction as OneRegisterInstruction).registerA
            match.method.addInstruction(availabilityResult.index + 1, "const/4 v$register, 0x0")
        }
    }
}
