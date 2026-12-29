package app.jumpjump.patches.network

import app.jumpjump.patches.shared.recordFeature
import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.shared.methodRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private object GeoResourceAnchor

private const val VPN_HELPER_H = "Lapp/jumpjumpvpn/jumpjumpvpn/vpn/service/h;"
private const val XVPN_SDK_CLASS = "Lxvpnmobilesdk/Xvpnmobilesdk;"
private const val IRAN_ROUTING_REWRITER = "$EXTENSION_PACKAGE/IranRoutingRewriter;"

@Suppress("unused")
val bypassIranDomainsPatch = patch(
    name = "Bypass Iran domains & IPs",
    description = "Send Iranian domains, Iranian IPs and private IPs outside the VPN. Optionally block ad domains and add custom direct or blocked rules.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    val blockAdsOption = booleanOption(
        key = "blockAds",
        default = true,
        title = "Block ad domains",
        description = "Block listed ad domains (geosite:ads & geosite:category-ads from Iran-v2ray-rules) on Xray nodes.",
    )

    val customDirectOption = stringOption(
        key = "customDirectDomains",
        default = "",
        title = "Extra direct domains",
        description = "Optional comma-separated domains/rules to send outside the VPN (e.g. example.ir, domain:mybank.com).",
        required = false,
    )

    val customBlockedOption = stringOption(
        key = "customBlockedDomains",
        default = "",
        title = "Extra blocked domains",
        description = "Optional comma-separated domains/rules to block inside the VPN (e.g. ads.example.com).",
        required = false,
    )

    execute {
        val blockAds = blockAdsOption.value ?: true
        val directLiteral = smaliEscape(customDirectOption.value?.trim().orEmpty())
        val blockedLiteral = smaliEscape(customBlockedOption.value?.trim().orEmpty())

        // 1. Replace stock geoip.dat & geosite.dat with Chocolate4U Iran-v2ray-rules (~27 MB -> 8.3 MB)
        val loader = GeoResourceAnchor::class.java.classLoader
            ?: error("Unable to resolve patch class loader for geo resources")

        for (fileName in listOf("geoip.dat", "geosite.dat")) {
            val bytes = loader.getResourceAsStream("geo/$fileName")?.use { it.readBytes() }
                ?: error("Missing bundled geo resource: geo/$fileName")
            val outFile = resourceFile("assets/files/$fileName", copy = false)
            outFile.parentFile?.mkdirs()
            outFile.writeBytes(bytes)
        }

        // 2. Apply routing options in vpn/service/h.<clinit> (runs in both main and :RunCoreLibDaemon)
        val hClass = mutableClassDefBy(VPN_HELPER_H)
        val clinit = hClass.methods.firstOrNull { it.name == "<clinit>" }
            ?: error("Failed to locate vpn/service/h.<clinit>")
        clinit.addInstructions(
            0,
            """
                const/4 v0, ${if (blockAds) "0x1" else "0x0"}
                sput-boolean v0, $IRAN_ROUTING_REWRITER->blockAds:Z
                const-string v0, "$directLiteral"
                sput-object v0, $IRAN_ROUTING_REWRITER->customDirectDomains:Ljava/lang/String;
                const-string v0, "$blockedLiteral"
                sput-object v0, $IRAN_ROUTING_REWRITER->customBlockedDomains:Ljava/lang/String;
            """
        )

        // 3. Hook Xvpnmobilesdk.proxyConnectorStart to inject Iran direct bypass & ad-block rules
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
        recordFeature("routes")
    }
}

private fun smaliEscape(value: String): String =
    value.replace("\r", "").replace("\n", ",").replace("\\", "\\\\").replace("\"", "\\\"")
