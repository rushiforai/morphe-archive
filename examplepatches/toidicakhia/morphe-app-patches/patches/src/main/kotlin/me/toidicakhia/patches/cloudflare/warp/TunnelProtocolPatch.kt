package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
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
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)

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

            // TunnelProtocolActivity reads WarpDataStore.e() (user_forced_tunnel_protocol pref) to
            // tick the picker and AppConfigurationManager compares it against the server value.
            // The pref is never written by this patch, so fall back to the forced enum when unset;
            // otherwise the picker keeps showing Auto while connections use the forced protocol.
            val warpDataStore = mutableClassDefBy("Lcom/cloudflare/app/data/WarpDataStore;")
            val forcedGetter = warpDataStore.methods.firstOrNull {
                it.name == "e" &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "Luniffi/warp_mobile/WarpTunnelProtocol;"
            } ?: throw PatchException("$PATCH: WarpDataStore.e() not found")
            val getterInstructions = forcedGetter.implementation!!.instructions
            val returnIndex = getterInstructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            if (returnIndex < 0) {
                throw PatchException("$PATCH: WarpDataStore.e() return not found")
            }
            forcedGetter.addInstructions(
                returnIndex,
                """
                    if-nez v0, :forced_protocol
                    sget-object v0, Luniffi/warp_mobile/WarpTunnelProtocol;->$enumField:Luniffi/warp_mobile/WarpTunnelProtocol;
                """.trimIndent(),
                ExternalLabel("forced_protocol", returnIndex),
            )
        }

        // ConnectionOptionsViewModel.c() is the "hide protocol row" flag (team account only).
        // Return false so ConnectionOptionsActivity.onResume() calls f(row) instead of d(row),
        // wiring the click listener and summary for every account.
        val viewModelClass = mutableClassDefBy("Lcom/cloudflare/app/presentation/settings/ConnectionOptionsViewModel;")
        val method = viewModelClass.methods.firstOrNull {
            it.name == "c" && it.returnType == "Z" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("$PATCH: ConnectionOptionsViewModel.c() not found")
        method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
