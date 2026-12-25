package app.morphe.patches.pvzfree

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

// Sem `name`: fix essencial oculto. Todo patch visível do PvZFree faz dependsOn nele,
// então ele é aplicado sempre (AGENTS.md, "Patch selection").
@Suppress("unused")
val pvzFreeFixNotificationPatch = bytecodePatch(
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
