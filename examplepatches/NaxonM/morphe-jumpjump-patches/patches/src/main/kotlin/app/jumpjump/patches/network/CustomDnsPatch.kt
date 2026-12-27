package app.jumpjump.patches.network

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.shared.methodRef
import app.jumpjump.patches.shared.stringRefValue
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val V2RAY_SERVICE_CLASS = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/V2RayVpnService;"
private const val VPN_BUILDER_CLASS = "Landroid/net/VpnService\$Builder;"
private const val STATE_BRIDGE = "$EXTENSION_PACKAGE/VpnStateBridge;"
private const val DEFAULT_PRIMARY_DNS = "94.140.14.14"
private const val DEFAULT_SECONDARY_DNS = "1.1.1.1"
private val IPV4_REGEX = Regex("^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$")

@Suppress("unused")
val customDnsPatch = patch(
    name = "Custom DNS & LAN bypass",
    description = "Set two IPv4 DNS servers for the tunnel (94.140.14.14 and 1.1.1.1 by default). Mark it unmetered on Android 10+ and exclude LAN, CGNAT/Tailscale, link-local and multicast ranges on Android 13+.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    val primaryDnsOption = stringOption(
        key = "primaryDns",
        default = DEFAULT_PRIMARY_DNS,
        values = mapOf(
            "AdGuard (Default)" to "94.140.14.14",
            "Cloudflare" to "1.1.1.1",
            "Quad9" to "9.9.9.9",
            "Google" to "8.8.8.8",
        ),
        title = "Primary DNS",
        description = "Primary IPv4 DNS server used inside the VPN tunnel.",
        required = true,
    ) { value ->
        value != null && IPV4_REGEX.matches(value.trim())
    }

    val secondaryDnsOption = stringOption(
        key = "secondaryDns",
        default = DEFAULT_SECONDARY_DNS,
        values = mapOf(
            "Cloudflare (Default)" to "1.1.1.1",
            "AdGuard Secondary" to "94.140.15.15",
            "Google" to "8.8.8.8",
            "Quad9" to "9.9.9.9",
        ),
        title = "Secondary DNS",
        description = "Fallback IPv4 DNS server used inside the VPN tunnel.",
        required = true,
    ) { value ->
        value != null && IPV4_REGEX.matches(value.trim())
    }

    execute {
        val primaryDns = primaryDnsOption.value?.trim() ?: DEFAULT_PRIMARY_DNS
        val secondaryDns = secondaryDnsOption.value?.trim() ?: DEFAULT_SECONDARY_DNS
        require(IPV4_REGEX.matches(primaryDns)) { "Invalid primary DNS IPv4: $primaryDns" }
        require(IPV4_REGEX.matches(secondaryDns)) { "Invalid secondary DNS IPv4: $secondaryDns" }

        val serviceClass = mutableClassDefBy(V2RAY_SERVICE_CLASS)
        var addedDns = false
        var renamedSession = false

        for (method in serviceClass.methods) {
            val impl = method.implementation ?: continue
            val insns = impl.instructions.toList()
            for (i in insns.indices.reversed()) {
                val insn = insns[i]

                // Replace "XVPN" session label with "JumpJump MOD"
                if (insn.stringRefValue() == "XVPN" && insn is OneRegisterInstruction) {
                    val nextCall = insns.getOrNull(i + 1)?.methodRef()
                    if (nextCall?.definingClass == VPN_BUILDER_CLASS && nextCall.name == "setSession") {
                        method.replaceInstruction(i, "const-string v${insn.registerA}, \"JumpJump MOD\"")
                        renamedSession = true
                    }
                }

                // Configure custom primary/secondary DNS + unmetered/LAN builder tweaks around addDnsServer("1.1.1.1")
                val mr = insn.methodRef()
                if (mr?.definingClass == VPN_BUILDER_CLASS && mr.name == "addDnsServer" && insn is FiveRegisterInstruction) {
                    val prevStr = insns.getOrNull(i - 1)?.stringRefValue()
                    if (prevStr == "1.1.1.1") {
                        val builderReg = insn.registerC
                        val strReg = insn.registerD
                        // Insert tunnel builder tweaks right after the existing addDnsServer call
                        method.addInstructions(
                            i + 1,
                            "invoke-static {v$builderReg}, $STATE_BRIDGE->configureTunnelBuilder($VPN_BUILDER_CLASS)V"
                        )
                        if (primaryDns == secondaryDns) {
                            method.replaceInstruction(i - 1, "const-string v$strReg, \"$primaryDns\"")
                        } else {
                            method.addInstructions(
                                i,
                                """
                                    const-string v$strReg, "$primaryDns"
                                    invoke-virtual {v$builderReg, v$strReg}, $VPN_BUILDER_CLASS->addDnsServer(Ljava/lang/String;)$VPN_BUILDER_CLASS
                                    const-string v$strReg, "$secondaryDns"
                                """
                            )
                        }
                        addedDns = true
                    }
                }
            }
        }

        check(addedDns) { "Failed to locate VpnService.Builder.addDnsServer(\"1.1.1.1\") in V2RayVpnService" }
        check(renamedSession) { "Failed to locate VpnService.Builder.setSession(\"XVPN\") in V2RayVpnService" }
        recordFeature("dns")
    }
}
