package app.morphe.patches.pvzfree

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.returnEarly

@Suppress("unused")
val pvzFreeFixNotificationPatch = bytecodePatch(
    name = "Fix notification registration",
    description = "Stops the game crashing on startup on phones that don't have Google's old notification service.",
    default = true,
) {
    compatibleWith(PVZ_FREE_COMPATIBILITY)

    execute {
        // O registro C2DM legado e opcional para o jogo. Sem servico, o metodo original
        // chama get(0) em uma lista vazia e aborta a GLThread.
        NotificationRegistrationFingerprint.method.returnEarly()
    }
}
