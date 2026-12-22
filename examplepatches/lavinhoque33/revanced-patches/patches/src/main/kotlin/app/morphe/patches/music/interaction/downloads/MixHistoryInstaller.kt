/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.patches.music.interaction.downloads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.shared.misc.spoof.accountIdentityFingerprint
import app.morphe.util.Utils.printWarn
import app.morphe.util.returnEarly

private const val MIX_HISTORY = "Lapp/morphe/extension/music/patches/downloads/MixHistory;"

/**
 * Tells the listening history of the offline mixes when the app is in incognito, from the constructor of the app's
 * account identity (id, account name, page id, incognito, ...), so no play is counted there. Optional: where the
 * constructor is not found or has another shape the history cannot be turned on, and the mixes that need no history
 * work as they are.
 */
internal fun BytecodePatchContext.installMixHistoryIdentity() {
    try {
        val account = accountIdentityFingerprint.method
        check(account.parameterTypes.take(4).map(CharSequence::toString) ==
            listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Z")) {
            "unsupported account identity constructor"
        }
        val parameterWords = account.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
        check(account.implementation!!.registerCount - parameterWords - 1 + 4 <= 15) {
            "unsupported account identity registers"
        }

        account.addInstructions(0, """
            invoke-static {p4}, $MIX_HISTORY->onIncognito(Z)V
        """)
        mutableClassDefBy(MIX_HISTORY).methods.single { it.name == "knowsIncognito" }.returnEarly(true)
    } catch (failure: Exception) {
        printWarn("The listening history of offline mixes is unavailable on Music " +
            "${packageMetadata.versionName}: ${failure.message}")
    }
}
