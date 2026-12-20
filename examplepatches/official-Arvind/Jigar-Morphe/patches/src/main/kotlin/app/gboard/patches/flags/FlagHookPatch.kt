/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gboard.patches.flags

import app.gboard.patches.shared.Constants
import app.gboard.patches.shared.FlagGroups
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Every feature Gboard hides is a Phenotype flag: a name and a compiled-in value, which Google replaces from its
 * servers for the build it signed. A patched copy never receives that replacement, so the flags keep their compiled
 * default and the features stay invisible, with no setting to notice.
 *
 * Each flag object answers questions about itself through one getter: `Object g()`, no parameters, which throws
 * "Invalid flag: " when it has no value. That string is the anchor, because a class name or a method name would move
 * on the next Gboard build. The getter is asked first and Jigar's answer wins when a switch applies; otherwise the
 * original body runs and the flag behaves exactly as it did.
 */
internal val flagGetter = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(FlagGroups.MISSING_VALUE),
    custom = { method, _ ->
        method.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(method.accessFlags)
    },
)

/** Unnamed: applied with every Jigar build of Gboard, because every switch below it reads through this getter. */
internal val gboardFlagHook = bytecodePatch {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    execute {
        val getter = flagGetter.method
        if (getter.implementation!!.registerCount < 2) {
            throw PatchException("Gboard: the flag getter has no free register")
        }
        getter.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, Lapp/jigar/extension/GboardFlags;->override(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                if-eqz v0, :jigar_real
                return-object v0
            """.trimIndent(),
            ExternalLabel("jigar_real", getter.getInstruction(0)),
        )
    }
}
