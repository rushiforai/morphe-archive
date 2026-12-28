/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.tarot.ad

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.smtgpm.patches.coinche.shared.Constants.COMPATIBILITY_COINCHE
import app.smtgpm.patches.tarot.shared.Constants.COMPATIBILITY_TAROT
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Every ad (AdMob and AppLovin MAX banners, interstitials and rewarded videos, and the UMP
 * consent form) goes through one "ads" fragment that MainActivity.onCreate adds unless the
 * package name ends with ".full", the paid app. The check is made to pass, so the app runs like
 * the paid build: the fragment is never created, `nativeWithAds()` returns false and the native
 * game asks for no ad at all.
 */
@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes banners, full-screen ads and reward videos, like the paid version.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TAROT, COMPATIBILITY_COINCHE)

    execute {
        FullVersionCheckFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches.last().index
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                addInstruction(index + 1, "const/4 v$register, 0x1")
            }
        }
    }
}
