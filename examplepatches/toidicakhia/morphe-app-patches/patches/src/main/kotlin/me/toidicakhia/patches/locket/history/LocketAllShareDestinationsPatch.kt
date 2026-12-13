package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Offers every external share destination (WhatsApp, Telegram,
 * Messenger, Line, KakaoTalk, Zalo, Instagram and more) in History
 * share sheets and the prominent find-friends links, by publishing
 * `android_history_share_config` and
 * `prominent_find_friends_link_types`. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketAllShareDestinationsPatch = bytecodePatch(
    name = "All History share destinations",
    description = "Offers every share destination (WhatsApp, Telegram, Messenger, Line, " +
        "KakaoTalk, Zalo, Instagram and more) when sharing from History. " +
        "Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(
                1,
                "invoke-static {}, $SETTINGS->markAllShareDestinationsPatchApplied()V"
            )
        }
    }
}
