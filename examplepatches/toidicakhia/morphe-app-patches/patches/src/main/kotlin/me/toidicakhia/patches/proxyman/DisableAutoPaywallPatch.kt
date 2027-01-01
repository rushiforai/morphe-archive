package me.toidicakhia.patches.proxyman

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY

@Suppress("unused")
val proxymanDisableAutoPaywallPatch = patch(
    name = "Disable auto paywall",
    description = "Stops Proxyman's automatic Pro paywall and Black Friday sheet from appearing on foreground.",
    default = true,
) {
    compatibleWith(PROXYMAN_COMPATIBILITY)
    dependsOn(proxymanBypassPairIpPatch)
    extendWith("extensions/extension.mpe")

    execute {
        for (fingerprint in listOf(
            ProxymanAutoPaywallFingerprint,
            ProxymanBlackFridayFingerprint,
        )) {
            fingerprint.match().method.addInstructions(
                0,
                """
                    invoke-static {}, $PROXYMAN_RUNTIME->autoPaywallDisabled()Z
                    move-result v0
                    if-eqz v0, :proxyman_auto_paywall_continue
                    return-void
                    :proxyman_auto_paywall_continue
                """.trimIndent(),
            )
        }
    }
}
