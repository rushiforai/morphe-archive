package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.shared.option.choiceOption

private const val PATCH = "Tunnel protocol picker"
private const val PROTOCOL_OPTION_KEY = "tunnelProtocol"
private const val PROTOCOL_AUTO = "auto"
private const val PROTOCOL_WIREGUARD = "wireguard"
private const val PROTOCOL_MASQUE = "masque"

private val PROTOCOL_ENUM = mapOf(
    PROTOCOL_WIREGUARD to "WIREGUARD",
    PROTOCOL_MASQUE to "MASQUE",
)

@Suppress("unused")
val tunnelProtocolPatch = patch(
    name = PATCH,
    description = "Exposes the tunnel protocol picker to every account and forces the selected protocol (WireGuard/MASQUE) in AppConfiguration.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)

    val protocol by choiceOption(
        key = PROTOCOL_OPTION_KEY,
        default = PROTOCOL_AUTO,
        values = mapOf(
            "Auto (server default)" to PROTOCOL_AUTO,
            "WireGuard" to PROTOCOL_WIREGUARD,
            "MASQUE" to PROTOCOL_MASQUE,
        ),
        title = "Tunnel protocol",
        description = "Auto leaves the server-provided protocol untouched; WireGuard or MASQUE overrides the AppConfiguration tunnelProtocol field.",
        required = true,
    )

    execute {
        val chosen = protocol
        if (chosen != PROTOCOL_AUTO) {
            val enumField = PROTOCOL_ENUM[chosen]
                ?: throw PatchException("$PATCH: unknown protocol option $chosen")
            // p22=tunnel_protocol, boxed enum WarpTunnelProtocol.
            AppConfigurationConstructorFingerprint.method.addInstructions(
                0,
                "sget-object p22, Luniffi/warp_mobile/WarpTunnelProtocol;->$enumField:Luniffi/warp_mobile/WarpTunnelProtocol;",
            )
        }

        // ConnectionOptionsViewModel.c() only exposes the protocol picker for TEAM accounts.
        // Force it to return true so the picker is always visible.
        val viewModelClass = mutableClassDefBy("Lcom/cloudflare/app/presentation/settings/ConnectionOptionsViewModel;")
        val method = viewModelClass.methods.firstOrNull {
            it.name == "c" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("$PATCH: ConnectionOptionsViewModel.c() not found")
        method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
