package app.brokenn.patches.zee5.misc

import app.brokenn.patches.zee5.shared.COMPATIBILITY_ZEE5
import app.brokenn.patches.zee5.shared.returnBoxed
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch

// App update gate — returns false so playback is never blocked by update prompt.
@Suppress("unused")
val disableForcedUpdatePatch = bytecodePatch(
    name = "Disable Forced Update",
    description = "Stops the app from blocking playback behind a hard or soft update prompt.",
) {
    compatibleWith(COMPATIBILITY_ZEE5)

    execute {
        listOf(
            Fingerprint(
                definingClass = "Lcom/zee5/domain/appUpdate/AppUpdateModel;",
                name = "isForce",
                parameters = listOf(),
                returnType = "Ljava/lang/Boolean;",
            ),
            Fingerprint(
                definingClass = "Lcom/zee5/domain/appUpdate/AppUpdateModel;",
                name = "isSoftUpdate",
                parameters = listOf(),
                returnType = "Ljava/lang/Boolean;",
            ),
        ).forEach { it.returnBoxed(false) }
    }
}
