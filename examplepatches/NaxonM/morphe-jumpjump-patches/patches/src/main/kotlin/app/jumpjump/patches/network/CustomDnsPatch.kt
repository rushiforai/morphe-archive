package app.jumpjump.patches.network

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.methodRef
import app.jumpjump.patches.shared.stringRefValue
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val V2RAY_SERVICE_CLASS = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/V2RayVpnService;"
private const val VPN_BUILDER_CLASS = "Landroid/net/VpnService\$Builder;"

@Suppress("unused")
val customDnsPatch = patch(
    name = "Custom DNS (AdGuard + Cloudflare)",
    description = "Sets AdGuard DNS (94.140.14.14) ahead of Cloudflare (1.1.1.1) inside the VPN tunnel and labels the active session \"JumpJump MOD\".",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    execute {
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

                // Insert AdGuard DNS (94.140.14.14) immediately before addDnsServer("1.1.1.1")
                val mr = insn.methodRef()
                if (mr?.definingClass == VPN_BUILDER_CLASS && mr.name == "addDnsServer" && insn is FiveRegisterInstruction) {
                    val prevStr = insns.getOrNull(i - 1)?.stringRefValue()
                    if (prevStr == "1.1.1.1") {
                        val builderReg = insn.registerC
                        val strReg = insn.registerD
                        method.addInstructions(
                            i,
                            """
                                const-string v$strReg, "94.140.14.14"
                                invoke-virtual {v$builderReg, v$strReg}, $VPN_BUILDER_CLASS->addDnsServer(Ljava/lang/String;)$VPN_BUILDER_CLASS
                                const-string v$strReg, "1.1.1.1"
                            """
                        )
                        addedDns = true
                    }
                }
            }
        }

        check(addedDns) { "Failed to locate VpnService.Builder.addDnsServer(\"1.1.1.1\") in V2RayVpnService" }
        check(renamedSession) { "Failed to locate VpnService.Builder.setSession(\"XVPN\") in V2RayVpnService" }
    }
}
