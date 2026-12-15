package app.brokenn.patches.zee5.player

import app.brokenn.patches.zee5.shared.COMPATIBILITY_ZEE5
import app.brokenn.patches.zee5.shared.returnNull
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch

private val languageLogoFingerprint = Fingerprint(
    definingClass = "Lcom/zee5/player/controls/ControlsState;",
    name = "getLanguageLogoUrl",
    parameters = listOf(),
    returnType = "Ljava/lang/String;",
)

@Suppress("unused")
val removePlayerLogoPatch = bytecodePatch(
    name = "Remove Player Logo",
    description = "Hides the ZEE5 logo shown over the player.",
) {
    compatibleWith(COMPATIBILITY_ZEE5)

    execute {
        languageLogoFingerprint.returnNull()
    }
}
