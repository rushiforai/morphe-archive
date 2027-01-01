package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.shared.option.textOption

private const val PATCH = "Custom DNS resolver host"
private const val DOH_HOST_KEY = "dohResolverHost"
private const val DOT_HOST_KEY = "dotResolverHost"
private const val DEFAULT_DOT_HOST = "cloudflare-dns.com"

private fun parseHostname(value: String?): String? {
    val host = value?.trim()?.lowercase() ?: return null
    if (host.isEmpty() || host.length > 253) return null
    val labels = host.split('.')
    if (labels.any { label ->
            label.isEmpty() ||
                label.length > 63 ||
                label.first() == '-' ||
                label.last() == '-' ||
                label.any { ch -> ch !in 'a'..'z' && ch !in '0'..'9' && ch != '-' }
        }
    ) {
        return null
    }
    return host
}

@Suppress("unused")
val customDnsResolverPatch = patch(
    name = PATCH,
    description = "Routes DoH and DoT queries to custom resolver hostnames instead of the Cloudflare resolver address provider.",
    default = false,
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)
    extendWith("extensions/extension.mpe")

    val dohResolverHost by textOption(
        key = DOH_HOST_KEY,
        default = "",
        title = "DoH resolver hostname",
        description = "Hostname used as the HTTPS DNS endpoint (https://<host>/dns-query). Blank keeps the built-in resolver address.",
        fallback = "",
        validator = { it == null || it.isBlank() || parseHostname(it) != null },
    )
    val dotResolverHost by textOption(
        key = DOT_HOST_KEY,
        default = DEFAULT_DOT_HOST,
        title = "DoT resolver hostname",
        description = "Hostname used for DNS-over-TLS resolution and TLS hostname verification.",
        fallback = DEFAULT_DOT_HOST,
        validator = { it == null || it.isBlank() || parseHostname(it) != null },
    )

    execute {
        val dohHost = dohResolverHost.trim()
        val dotHost = dotResolverHost.trim().ifEmpty { DEFAULT_DOT_HOST }
        val normalizedDot = parseHostname(dotHost)
            ?: throw PatchException("$PATCH: invalid DoT hostname")

        if (dohHost.isNotEmpty()) {
            val normalizedDoh = parseHostname(dohHost)
                ?: throw PatchException("$PATCH: invalid DoH hostname")

            val dohClass = mutableClassDefBy(
                "Lcom/cloudflare/app/vpnservice/resolvers/overhttps/HttpsCallHandler\$dnsCall\$1;",
            )
            val dohMethod = dohClass.methods.firstOrNull { it.name == "invoke" }
                ?: throw PatchException("$PATCH: HttpsCallHandler\$dnsCall\$1.invoke not found")
            val instructions = dohMethod.implementation!!.instructions
            val schemeIndex = instructions.indexOfFirst { instruction ->
                instruction is ReferenceInstruction &&
                    (instruction.reference as? StringReference)?.string == "https://"
            }
            if (schemeIndex < 0) {
                throw PatchException("$PATCH: DoH URL builder not found")
            }
            val register = (instructions[schemeIndex] as OneRegisterInstruction).registerA
            val fullUrl = "https://$normalizedDoh/dns-query"
            dohMethod.replaceInstruction(schemeIndex, "const-string v$register, \"$fullUrl\"")
            // Drop the address append and the "/dns-query" suffix append; the full URL is already in the builder.
            for (offset in listOf(4, 3, 2)) {
                dohMethod.replaceInstruction(schemeIndex + offset, "nop")
            }
        }

        val dotClass = mutableClassDefBy(
            "Lcom/cloudflare/app/vpnservice/resolvers/overtls/TlsSocketCallHandler;",
        )
        val dotMethod = dotClass.methods.firstOrNull {
            it.name == "d" && it.returnType == "Ljava/io/Closeable;" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("$PATCH: TlsSocketCallHandler.d() not found")
        val dotInstructions = dotMethod.implementation!!.instructions

        // Resolve the DoT hostname through the non-VPN underlying network.
        dotMethod.replaceInstruction(0, "const-string v0, \"$normalizedDot\"")
        dotMethod.replaceInstruction(
            1,
            "invoke-static {v0}, Lme/toidicakhia/extension/warp/WarpDnsResolver;->resolveOne(Ljava/lang/String;)Ljava/net/InetAddress;",
        )
        dotMethod.replaceInstruction(2, "move-result-object v0")
        // Keep the check-cast at index 3; it still casts InetAddress to InetAddress.

        val verifyIndex = dotInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? StringReference)?.string == "cloudflare-dns.com"
        }
        if (verifyIndex < 0) {
            throw PatchException("$PATCH: DoT hostname verification literal not found")
        }
        val verifyRegister = (dotInstructions[verifyIndex] as OneRegisterInstruction).registerA
        dotMethod.replaceInstruction(verifyIndex, "const-string v$verifyRegister, \"$normalizedDot\"")

        // Store the application context so the resolver helper can find an underlying network.
        val appClass = mutableClassDefBy("Lcom/cloudflare/app/App;")
        val appOnCreate = appClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("$PATCH: App.onCreate() not found")
        val appInstructions = appOnCreate.implementation!!.instructions
        val superIndex = appInstructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        if (superIndex < 0) {
            throw PatchException("$PATCH: App.onCreate() super call not found")
        }
        appOnCreate.addInstructions(
            superIndex + 1,
            "invoke-static {p0}, Lme/toidicakhia/extension/warp/WarpDnsResolver;->attach(Landroid/content/Context;)V",
        )

        // The OkHttp Dns.lookup fallback used Dns.SYSTEM, which recurses into this app's
        // own VPN DNS while connected. Resolve unknown hostnames through the underlying
        // non-VPN network instead, keeping the original system-DNS path as a fallback.
        val lookupClass = mutableClassDefBy(
            "Lcom/cloudflare/app/vpnservice/resolvers/overhttps/HttpsResolverOkHttpClientProvider\$client\$1;",
        )
        val lookupMethod = lookupClass.methods.firstOrNull {
            it.name == "lookup" && it.returnType == "Ljava/util/List;" && it.parameterTypes.size == 1
        } ?: throw PatchException("$PATCH: custom OkHttp Dns.lookup not found")
        val lookupInstructions = lookupMethod.implementation!!.instructions
        val systemDnsIndex = lookupInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("Lokhttp3/Dns;->SYSTEM")
        }
        if (systemDnsIndex < 0 || systemDnsIndex + 3 >= lookupInstructions.size) {
            throw PatchException("$PATCH: Dns.SYSTEM fallback block not found")
        }
        val fallbackLookup = lookupInstructions[systemDnsIndex + 1]
        if (fallbackLookup !is ReferenceInstruction ||
            !fallbackLookup.reference.toString().contains("Lokhttp3/Dns;->lookup(")
        ) {
            throw PatchException("$PATCH: unexpected Dns.SYSTEM fallback layout")
        }
        lookupMethod.replaceInstruction(
            systemDnsIndex,
            "invoke-static {p1}, Lme/toidicakhia/extension/warp/WarpDnsResolver;->resolve(Ljava/lang/String;)Ljava/util/List;",
        )
        lookupMethod.replaceInstruction(systemDnsIndex + 1, "move-result-object v0")
        lookupMethod.replaceInstruction(systemDnsIndex + 2, "nop")
        lookupMethod.replaceInstruction(systemDnsIndex + 3, "return-object v0")
    }
}
