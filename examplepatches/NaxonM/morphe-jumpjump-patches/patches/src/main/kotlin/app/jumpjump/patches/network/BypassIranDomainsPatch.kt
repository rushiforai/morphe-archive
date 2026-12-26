package app.jumpjump.patches.network

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.shared.methodRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private object GeoResourceAnchor

private const val VPN_HELPER_H = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/h;"
private const val XVPN_SDK_CLASS = "Lxvpnmobilesdk/Xvpnmobilesdk;"
private const val IRAN_ROUTING_REWRITER = "$EXTENSION_PACKAGE/IranRoutingRewriter;"

@Suppress("unused")
val bypassIranDomainsPatch = patch(
    name = "Bypass Iran domains & IPs",
    description = "Replaces bundled geoip.dat/geosite.dat (~27 MB -> 8.3 MB) with Chocolate4U Iran-v2ray-rules (geoip-lite + geosite) and routes Iranian domains (.ir, geosite:ir), Iranian/private IPs (geoip:ir, geoip:private) directly outside the tunnel while blocking geosite:ads (PersianBlocker + AdGuard).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Replace stock geoip.dat & geosite.dat with Chocolate4U Iran-v2ray-rules lite (~6 MB smaller APK, ~25 MB less extracted data)
        val loader = GeoResourceAnchor::class.java.classLoader
            ?: error("Unable to resolve patch class loader for geo resources")

        for (fileName in listOf("geoip.dat", "geosite.dat")) {
            val bytes = loader.getResourceAsStream("geo/$fileName")?.use { it.readBytes() }
                ?: error("Missing bundled geo resource: geo/$fileName")
            val outFile = resourceFile("assets/files/$fileName", copy = false)
            outFile.parentFile?.mkdirs()
            outFile.writeBytes(bytes)
        }

        // 2. Hook Xvpnmobilesdk.proxyConnectorStart to inject Iran direct bypass & ad-block rules
        val hClass = mutableClassDefBy(VPN_HELPER_H)
        var hooked = false

        for (method in hClass.methods) {
            val impl = method.implementation ?: continue
            val insns = impl.instructions.toList()
            for (i in insns.indices.reversed()) {
                val insn = insns[i]
                val mr = insn.methodRef() ?: continue
                if (mr.definingClass == XVPN_SDK_CLASS &&
                    mr.name == "proxyConnectorStart" &&
                    insn is FiveRegisterInstruction
                ) {
                    val optionsReg = insn.registerE
                    method.addInstructions(
                        i,
                        """
                            invoke-static {v$optionsReg}, $IRAN_ROUTING_REWRITER->rewriteConnectorOptions(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$optionsReg
                        """
                    )
                    hooked = true
                }
            }
        }

        check(hooked) { "Failed to locate Xvpnmobilesdk.proxyConnectorStart in vpn/service/h" }
    }
}
