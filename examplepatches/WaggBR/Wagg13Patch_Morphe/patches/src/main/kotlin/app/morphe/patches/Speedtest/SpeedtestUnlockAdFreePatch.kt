package app.morphe.patches.speedtest

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// O Speedtest não tem recursos premium locais além do "ad-free" (o VPN é uma assinatura validada
// no servidor e não dá para liberar daqui). `isAdFree()` verdadeiro faz a interface tratar a
// conta como ad-free e esconder as ofertas de "remover anúncios".
//
// Registradores: isAdFree() tem `.locals 4`, então v0 é livre.
private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

@Suppress("unused")
val speedtestUnlockAdFreePatch = bytecodePatch(
    name = "Speedtest Unlock Ad-Free",
    description = "Marks the account as ad-free locally, so the app stops offering the ad-free purchase.",
    default = true,
) {
    compatibleWith(SpeedtestCompatibility.SPEEDTEST)

    execute {
        PurchaseIsAdFreeFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
