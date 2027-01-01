/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.trakt

import app.mix.patches.trakt.shared.Constants.COMPATIBILITY_TRAKT
import app.mix.patches.trakt.shared.Constants.isSupportedVersion
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock pro",
    description = "Remove ads, add VIP badge and allow to view 'Your Month in Review'.",
) {
    compatibleWith(COMPATIBILITY_TRAKT)

    execute {
        val versionName = packageMetadata.versionName
        val versionCode = packageMetadata.versionCode.toLong()
        if (!isSupportedVersion(versionName, versionCode)) {
            throw PatchException("Unsupported Trakt version: $versionName ($versionCode)")
        }

        // Set the User members isVip, isVipEp, isVipOg as true
        val setTrueForVipInstruction = { match: Match.InstructionMatch, fingerprint: Fingerprint ->
            var instruction = match.getInstruction<TwoRegisterInstruction>()
            fingerprint.method.addInstructions(
                match.index,
                """
                    const/4 v${instruction.registerA}, 0x1
                """
            )
        }

        for (i in 3 downTo 1) {
            setTrueForVipInstruction(UserModelFingerprint.instructionMatches[i], UserModelFingerprint)
            setTrueForVipInstruction(
                UserModelSerializableFingerprint.instructionMatches[i],
                UserModelSerializableFingerprint
            )
        }
    }
}
