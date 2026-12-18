package app.morphe.patches.lightroom

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction

// ============================================================================
// UNLOCK PREMIUM (visível ao usuário)
// Força o estado da conta como "Premium": getAccountStatus() -> Subscription
// e os getters derivados do status REAL da conta (lidos de k0.D0().R() /
// entitlements) alinhados para a mesma semântica:
//   b() -> true  (assinatura ativa), g() -> false (nao e freemium),
//   s()/t() -> true (entitlements LR Mobile / Oz storage habilitados).
// Sem s()/t()/g(), a UI do editor mantem as ferramentas como bloqueadas e
// continua disparando o paywall mesmo com getAccountStatus forçado.
// Depende do strip do PairIP (interno) para poder rodar re-assinado.
//
// NOTE: "Recommended Presets" tab shows "Service unavailable" because
// Adobe's server detects the modified app and returns empty list.
// Morphe patches cannot strip libpairipcore.so like regular mod APKs.

@Suppress("unused")
val lightroomEnablePremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks premium features so paid tools and filters are available for free.\n\nNOTE: \"Recommended Presets\" tab shows \"Service unavailable\" because Adobe's server detects the modified app and returns empty list. Morphe patches cannot strip libpairipcore.so like regular mod APKs.",
    default = true,
) {
    dependsOn(lightroomPairipStripPatch)
    compatibleWith(LightroomCompatibility.LIGHTROOM_12_0_11)

    execute {
        val method = this.mutableClassDefBy("Lkh/b;")?.methods?.find { it.name == "getAccountStatus" }
            ?: throw RuntimeException("Lightroom: getAccountStatus não encontrado")
        // Retornar null (estrategia antiga) quebra kh.b.j(): ele faz
        // getAccountStatus().ordinal() no switch map. O proprio mod forca
        // Subscription, que e o estado premium real do enum p2$c.
        method.replaceInstruction(
            0,
            "sget-object v0, Lcom/adobe/lrmobile/thfoundation/library/p2\$c;->Subscription:Lcom/adobe/lrmobile/thfoundation/library/p2\$c;",
        )
        method.replaceInstruction(1, "return-object v0")

        val khb = this.mutableClassDefBy("Lkh/b;")
            ?: throw RuntimeException("Lightroom: kh/b nao encontrado")

        fun forceBoolean(name: String, value: Int) {
            val m = khb.methods.firstOrNull {
                it.name == name && it.returnType == "Z" && it.parameterTypes.isEmpty()
            } ?: throw RuntimeException("Lightroom: kh/b->$name nao encontrado")
            m.replaceInstruction(0, "const/4 v0, 0x$value")
            m.replaceInstruction(1, "return v0")
        }

        forceBoolean("b", 1)
        forceBoolean("s", 1)
        forceBoolean("t", 1)
        forceBoolean("g", 0)
    }
}
